package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.HabitEntity
import com.example.data.repository.HabitRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `read string from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("1% Better", appName)
    }

    @Test
    fun `test week cells generation`() {
        val habit = HabitEntity(
            id = 1,
            name = "Test Habit",
            streak = 5,
            lastCheckedEpochDay = HabitRepository.getTodayEpochDay(),
            historyDays = listOf(true, false, true, true, false, true)
        )
        val cells = HabitRepository.getWeekCells(habit)
        assertEquals(7, cells.size)
        assertTrue(cells[0])
        assertFalse(cells[1])
        assertTrue(cells[6]) // Checked today
    }

    @Test
    fun `test month grid generation`() {
        val habit = HabitEntity(
            id = 1,
            name = "Test Habit",
            streak = 10,
            lastCheckedEpochDay = HabitRepository.getTodayEpochDay(),
            historyDays = listOf(true, true, true, true, true, true)
        )
        val monthCells = HabitRepository.getMonthGridCells(habit)
        assertEquals(28, monthCells.size)
        assertTrue(monthCells[27]) // Today
    }
}
