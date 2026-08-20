package com.example.data.repository

import com.example.data.local.HabitDao
import com.example.data.local.HabitEntity
import kotlinx.coroutines.flow.Flow
import java.util.Calendar
import java.util.TimeZone

data class CheckInResult(
    val updatedHabit: HabitEntity,
    val hitMilestone: Int? // 7, 14, 30, 50, 100 or null
)

class HabitRepository(private val habitDao: HabitDao) {

    val allHabits: Flow<List<HabitEntity>> = habitDao.getAllHabits()

    fun getHabitById(id: Long): Flow<HabitEntity?> = habitDao.getHabitById(id)

    suspend fun checkAndSeedInitialData() {
        val count = habitDao.getHabitCount()
        if (count == 0) {
            val todayEpoch = getTodayEpochDay()
            val initialHabits = listOf(
                HabitEntity(
                    id = 1,
                    name = "Read 20 pages",
                    streak = 12,
                    lastCheckedEpochDay = todayEpoch - 1, // Checked yesterday, ready for today
                    historyDays = listOf(true, true, false, true, true, true),
                    createdAt = System.currentTimeMillis() - 25 * 86400000L
                ),
                HabitEntity(
                    id = 2,
                    name = "Cold shower",
                    streak = 5,
                    lastCheckedEpochDay = todayEpoch - 1,
                    historyDays = listOf(true, true, true, true, false, true),
                    createdAt = System.currentTimeMillis() - 15 * 86400000L
                ),
                HabitEntity(
                    id = 3,
                    name = "No phone after 10pm",
                    streak = 21,
                    lastCheckedEpochDay = todayEpoch, // Already checked in today
                    historyDays = listOf(true, true, true, true, true, true),
                    createdAt = System.currentTimeMillis() - 30 * 86400000L
                )
            )
            habitDao.insertAll(initialHabits)
        }
    }

    suspend fun addHabit(name: String): Long {
        val todayEpoch = getTodayEpochDay()
        val newHabit = HabitEntity(
            name = name.trim(),
            streak = 0,
            lastCheckedEpochDay = -1L,
            historyDays = listOf(false, false, false, false, false, false),
            createdAt = System.currentTimeMillis()
        )
        return habitDao.insertHabit(newHabit)
    }

    suspend fun toggleCheckIn(habit: HabitEntity): CheckInResult {
        val todayEpoch = getTodayEpochDay()
        val isCurrentlyCheckedToday = habit.lastCheckedEpochDay == todayEpoch
        val milestones = listOf(7, 14, 30, 50, 100)

        val updatedHabit = if (isCurrentlyCheckedToday) {
            // Uncheck today
            val newStreak = (habit.streak - 1).coerceAtLeast(0)
            habit.copy(
                streak = newStreak,
                lastCheckedEpochDay = todayEpoch - 1 // revert to yesterday
            )
        } else {
            // Check in today
            val newStreak = habit.streak + 1
            habit.copy(
                streak = newStreak,
                lastCheckedEpochDay = todayEpoch
            )
        }

        habitDao.updateHabit(updatedHabit)

        val hitMilestone = if (!isCurrentlyCheckedToday && milestones.contains(updatedHabit.streak)) {
            updatedHabit.streak
        } else {
            null
        }

        return CheckInResult(updatedHabit, hitMilestone)
    }

    suspend fun deleteHabitById(id: Long) {
        habitDao.deleteHabitById(id)
    }

    companion object {
        fun getTodayEpochDay(): Long {
            val calendar = Calendar.getInstance(TimeZone.getDefault())
            val timeInMillis = calendar.timeInMillis
            val offset = calendar.timeZone.getOffset(timeInMillis)
            return (timeInMillis + offset) / 86400000L
        }

        fun isCheckedToday(habit: HabitEntity): Boolean {
            return habit.lastCheckedEpochDay == getTodayEpochDay()
        }

        /**
         * Returns 28 boolean values for the 4-week heatmap grid.
         */
        fun getMonthGridCells(habit: HabitEntity): List<Boolean> {
            val checkedToday = isCheckedToday(habit)
            var seed = habit.id * 9301L + 49297L
            val cells = mutableListOf<Boolean>()
            for (i in 0 until 28) {
                seed = (seed * 9301L + 49297L) % 233280L
                val rnd = seed.toDouble() / 233280.0
                val done = when {
                    i == 27 -> checkedToday
                    i >= 21 -> {
                        val histIndex = i - 21
                        if (histIndex < habit.historyDays.size) habit.historyDays[histIndex] else false
                    }
                    else -> rnd > 0.35
                }
                cells.add(done)
            }
            return cells
        }

        /**
         * Returns 7 boolean values for the current week (M, T, W, T, F, S, S / Today).
         */
        fun getWeekCells(habit: HabitEntity): List<Boolean> {
            val checkedToday = isCheckedToday(habit)
            val list = habit.historyDays.take(6).toMutableList()
            while (list.size < 6) {
                list.add(false)
            }
            list.add(checkedToday)
            return list
        }
    }
}
