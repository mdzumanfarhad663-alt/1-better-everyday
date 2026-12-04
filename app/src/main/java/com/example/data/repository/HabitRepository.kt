package com.example.data.repository

import com.example.data.local.CompletionEntity
import com.example.data.local.HabitDao
import com.example.data.local.HabitEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

data class CheckInResult(
    val updatedHabit: HabitEntity,
    val hitMilestone: Int? // 7, 14, 30, 50, 100 or null
)

/** Everything needed to undo a "start over" reset. */
data class ResetSnapshot(
    val habitId: Long,
    val habitName: String,
    val createdAt: Long,
    val completions: List<CompletionEntity>
)

class HabitRepository(private val habitDao: HabitDao) {

    private val today = MutableStateFlow(getTodayEpochDay())

    /**
     * Habits with progress fields derived from the completions log:
     * - [HabitEntity.streak]: consecutive completed days ending today (or yesterday if today is
     *   not done yet); a missed day breaks it.
     * - [HabitEntity.lastCheckedEpochDay]: most recent completed day, or -1.
     * - [HabitEntity.historyDays]: the [HISTORY_DAYS] days before today, oldest first.
     */
    val allHabits: Flow<List<HabitEntity>> = combine(
        habitDao.getAllHabits(),
        habitDao.getAllCompletions(),
        today
    ) { habits, completions, todayEpoch ->
        val byHabit = completions.groupBy({ it.habitId }, { it.epochDay })
            .mapValues { it.value.toSet() }
        habits.map { habit -> deriveProgress(habit, byHabit[habit.id].orEmpty(), todayEpoch) }
    }

    /** Call when the app returns to the foreground so "today" rolls over after midnight. */
    fun refreshToday() {
        today.value = getTodayEpochDay()
    }

    suspend fun seedDemoDataIfEmpty() {
        if (habitDao.getHabitCount() != 0) return
        val todayEpoch = getTodayEpochDay()
        val now = System.currentTimeMillis()
        val demo = listOf(
            Triple("Read 20 pages", 12, todayEpoch - 1),
            Triple("Cold shower", 5, todayEpoch - 1),
            Triple("No phone after 10pm", 21, todayEpoch)
        )
        demo.forEachIndexed { index, (name, streak, last) ->
            val id = habitDao.insertHabit(
                HabitEntity(name = name, createdAt = now - (streak + 3L) * 86_400_000L - index)
            )
            habitDao.insertCompletions((0 until streak).map { CompletionEntity(id, last - it) })
        }
    }

    suspend fun addHabit(name: String): Long {
        return habitDao.insertHabit(HabitEntity(name = name.trim()))
    }

    suspend fun renameHabit(id: Long, name: String) {
        habitDao.renameHabit(id, name.trim())
    }

    suspend fun toggleCheckIn(habit: HabitEntity): CheckInResult {
        val todayEpoch = getTodayEpochDay()
        today.value = todayEpoch
        val days = habitDao.completionDays(habit.id).toSet()
        val wasChecked = todayEpoch in days
        val newDays = if (wasChecked) {
            habitDao.deleteCompletion(habit.id, todayEpoch)
            days - todayEpoch
        } else {
            habitDao.insertCompletion(CompletionEntity(habit.id, todayEpoch))
            days + todayEpoch
        }
        val updated = deriveProgress(habit, newDays, todayEpoch)
        val milestone = if (!wasChecked && updated.streak in MILESTONES) updated.streak else null
        return CheckInResult(updated, milestone)
    }

    /** Clears all progress for a habit and restarts it from today. Name is kept. */
    suspend fun resetHabit(id: Long): ResetSnapshot? {
        val habit = habitDao.getHabit(id) ?: return null
        val snapshot = ResetSnapshot(id, habit.name, habit.createdAt, habitDao.completionsFor(id))
        habitDao.resetHabit(id, System.currentTimeMillis())
        return snapshot
    }

    suspend fun undoReset(snapshot: ResetSnapshot) {
        habitDao.restoreHabit(snapshot.habitId, snapshot.createdAt, snapshot.completions)
    }

    suspend fun deleteHabitById(id: Long) {
        habitDao.deleteHabitAndHistory(id)
    }

    companion object {
        const val HISTORY_DAYS = 27
        val MILESTONES = listOf(7, 14, 30, 50, 100)

        fun getTodayEpochDay(): Long {
            val calendar = Calendar.getInstance(TimeZone.getDefault())
            val timeInMillis = calendar.timeInMillis
            val offset = calendar.timeZone.getOffset(timeInMillis)
            return Math.floorDiv(timeInMillis + offset, 86_400_000L)
        }

        fun computeStreak(days: Set<Long>, todayEpoch: Long): Int {
            var day = if (todayEpoch in days) todayEpoch else todayEpoch - 1
            var streak = 0
            while (day in days) {
                streak++
                day--
            }
            return streak
        }

        fun deriveProgress(habit: HabitEntity, days: Set<Long>, todayEpoch: Long): HabitEntity =
            habit.copy(
                streak = computeStreak(days, todayEpoch),
                lastCheckedEpochDay = days.filter { it <= todayEpoch }.maxOrNull() ?: -1L,
                historyDays = (HISTORY_DAYS downTo 1).map { (todayEpoch - it) in days }
            )

        fun isCheckedToday(habit: HabitEntity): Boolean {
            return habit.lastCheckedEpochDay == getTodayEpochDay()
        }

        /** The previous days (oldest first) padded on the left with "not done". */
        private fun previousDays(habit: HabitEntity, count: Int): List<Boolean> {
            val history = habit.historyDays.takeLast(count)
            return List(count - history.size) { false } + history
        }

        /** 28 cells for the 4-week grid: the last 27 days plus today (last cell). */
        fun getMonthGridCells(habit: HabitEntity): List<Boolean> =
            previousDays(habit, 27) + isCheckedToday(habit)

        /** 7 cells for the last 7 days, today last. */
        fun getWeekCells(habit: HabitEntity): List<Boolean> =
            previousDays(habit, 6) + isCheckedToday(habit)

        /** Single-letter weekday labels for the last 7 days, today last. */
        fun lastSevenDayLabels(): List<String> {
            val cal = Calendar.getInstance()
            cal.add(Calendar.DAY_OF_YEAR, -6)
            return (0 until 7).map {
                val label = cal.getDisplayName(Calendar.DAY_OF_WEEK, Calendar.SHORT, Locale.getDefault())
                    ?.take(1) ?: ""
                cal.add(Calendar.DAY_OF_YEAR, 1)
                label
            }
        }
    }
}
