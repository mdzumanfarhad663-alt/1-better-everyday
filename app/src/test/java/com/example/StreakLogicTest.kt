package com.example

import com.example.data.local.HabitEntity
import com.example.data.repository.HabitRepository
import com.example.reminders.ReminderScheduler
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar

class StreakLogicTest {
    private val today = 20_000L

    @Test
    fun `streak counts consecutive days ending today`() {
        assertEquals(3, HabitRepository.computeStreak(setOf(today, today - 1, today - 2), today))
    }

    @Test
    fun `streak stays alive until today ends`() {
        assertEquals(2, HabitRepository.computeStreak(setOf(today - 1, today - 2), today))
    }

    @Test
    fun `missed day breaks the streak`() {
        assertEquals(0, HabitRepository.computeStreak(setOf(today - 2, today - 3), today))
        assertEquals(1, HabitRepository.computeStreak(setOf(today, today - 2, today - 3), today))
    }

    @Test
    fun `derived history covers the 27 days before today`() {
        val habit = HabitEntity(id = 1, name = "x")
        val derived = HabitRepository.deriveProgress(habit, setOf(today - 1, today - 27, today - 28), today)
        assertEquals(27, derived.historyDays.size)
        assertTrue(derived.historyDays.first())   // today - 27
        assertTrue(derived.historyDays.last())    // yesterday
        assertEquals(today - 1, derived.lastCheckedEpochDay)
        assertEquals(1, derived.streak)
    }

    @Test
    fun `reset leaves no progress`() {
        val derived = HabitRepository.deriveProgress(HabitEntity(id = 1, name = "x"), emptySet(), today)
        assertEquals(0, derived.streak)
        assertEquals(-1L, derived.lastCheckedEpochDay)
        assertFalse(derived.historyDays.any { it })
    }

    @Test
    fun `next reminder is later today or tomorrow`() {
        val now = Calendar.getInstance().apply {
            set(2026, Calendar.MARCH, 10, 9, 30, 0); set(Calendar.MILLISECOND, 0)
        }
        val later = Calendar.getInstance().apply { timeInMillis = ReminderScheduler.nextTriggerMillis(20, 0, now) }
        assertEquals(10, later.get(Calendar.DAY_OF_MONTH))
        assertEquals(20, later.get(Calendar.HOUR_OF_DAY))
        val tomorrow = Calendar.getInstance().apply { timeInMillis = ReminderScheduler.nextTriggerMillis(8, 0, now) }
        assertEquals(11, tomorrow.get(Calendar.DAY_OF_MONTH))
        assertEquals(8, tomorrow.get(Calendar.HOUR_OF_DAY))
    }
}
