package com.example

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.data.local.AppDatabase
import com.example.data.repository.HabitRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

/** Opens a database written by app version 1 and checks the v1 -> v2 migration keeps streaks. */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [36])
class MigrationTest {

    @Test
    fun `migration 1 to 2 keeps existing streaks`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val name = "migration-test.db"
        context.deleteDatabase(name)
        val today = HabitRepository.getTodayEpochDay()

        // Schema exactly as Room generated it for version 1.
        SQLiteDatabase.openOrCreateDatabase(context.getDatabasePath(name), null).use { db ->
            db.execSQL(
                "CREATE TABLE IF NOT EXISTS `habits` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                    "`name` TEXT NOT NULL, `streak` INTEGER NOT NULL, `lastCheckedEpochDay` INTEGER NOT NULL, " +
                    "`historyDays` TEXT NOT NULL, `createdAt` INTEGER NOT NULL)"
            )
            db.execSQL("INSERT INTO habits VALUES (1, 'Checked today', 4, $today, 'true,true', 0)")
            db.execSQL("INSERT INTO habits VALUES (2, 'Checked yesterday', 3, ${today - 1}, '', 0)")
            db.execSQL("INSERT INTO habits VALUES (3, 'Lapsed', 9, ${today - 5}, '', 0)")
            db.execSQL("INSERT INTO habits VALUES (4, 'Never', 0, -1, '', 0)")
            db.version = 1
        }

        val migrated = AppDatabase.build(context, name)
        try {
            val habits = HabitRepository(migrated.habitDao()).allHabits.first().associateBy { it.id }
            assertEquals(4, habits.size)
            assertEquals(4, habits.getValue(1).streak)
            assertEquals(today, habits.getValue(1).lastCheckedEpochDay)
            assertEquals(3, habits.getValue(2).streak) // still alive until today ends
            assertEquals(0, habits.getValue(3).streak) // missed days break it
            assertEquals(today - 5, habits.getValue(3).lastCheckedEpochDay)
            assertEquals(0, habits.getValue(4).streak)
            assertEquals(-1L, habits.getValue(4).lastCheckedEpochDay)
        } finally {
            migrated.close()
            context.deleteDatabase(name)
        }
    }
}
