package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(entities = [HabitEntity::class, CompletionEntity::class], version = 2, exportSchema = false)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun habitDao(): HabitDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        /**
         * v1 -> v2: adds the completions log. Each habit's existing streak is back-filled as
         * consecutive completed days ending at its last check-in, so users keep their streak.
         */
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `completions` (`habitId` INTEGER NOT NULL, " +
                        "`epochDay` INTEGER NOT NULL, PRIMARY KEY(`habitId`, `epochDay`))"
                )
                db.query("SELECT id, streak, lastCheckedEpochDay FROM habits").use { cursor ->
                    while (cursor.moveToNext()) {
                        val id = cursor.getLong(0)
                        val streak = cursor.getInt(1)
                        val last = cursor.getLong(2)
                        if (last < 0) continue
                        val count = streak.coerceIn(1, 3650)
                        for (i in 0 until count) {
                            db.execSQL(
                                "INSERT OR IGNORE INTO completions (habitId, epochDay) VALUES (?, ?)",
                                arrayOf<Any>(id, last - i)
                            )
                        }
                    }
                }
            }
        }

        const val DATABASE_NAME = "one_percent_better.db"

        /** Builds a database with all migrations. Tests use this with their own file name. */
        fun build(context: Context, name: String): AppDatabase =
            Room.databaseBuilder(context.applicationContext, AppDatabase::class.java, name)
                .addMigrations(MIGRATION_1_2)
                .build()

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: build(context, DATABASE_NAME).also { INSTANCE = it }
            }
        }
    }
}
