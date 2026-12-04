package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface HabitDao {
    @Query("SELECT * FROM habits ORDER BY id ASC")
    fun getAllHabits(): Flow<List<HabitEntity>>

    @Query("SELECT * FROM completions")
    fun getAllCompletions(): Flow<List<CompletionEntity>>

    @Query("SELECT * FROM habits WHERE id = :id LIMIT 1")
    suspend fun getHabit(id: Long): HabitEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHabit(habit: HabitEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(habits: List<HabitEntity>)

    @Query("UPDATE habits SET name = :name WHERE id = :id")
    suspend fun renameHabit(id: Long, name: String)

    @Query("UPDATE habits SET createdAt = :createdAt WHERE id = :id")
    suspend fun setCreatedAt(id: Long, createdAt: Long)

    @Query("DELETE FROM habits WHERE id = :id")
    suspend fun deleteHabitRow(id: Long)

    @Query("SELECT COUNT(*) FROM habits")
    suspend fun getHabitCount(): Int

    @Query("SELECT epochDay FROM completions WHERE habitId = :habitId")
    suspend fun completionDays(habitId: Long): List<Long>

    @Query("SELECT * FROM completions WHERE habitId = :habitId")
    suspend fun completionsFor(habitId: Long): List<CompletionEntity>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertCompletion(completion: CompletionEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertCompletions(completions: List<CompletionEntity>)

    @Query("DELETE FROM completions WHERE habitId = :habitId AND epochDay = :epochDay")
    suspend fun deleteCompletion(habitId: Long, epochDay: Long)

    @Query("DELETE FROM completions WHERE habitId = :habitId")
    suspend fun deleteCompletionsFor(habitId: Long)

    /** Habits that have no completion recorded for [epochDay]. Used by the reminder. */
    @Query("SELECT * FROM habits WHERE id NOT IN (SELECT habitId FROM completions WHERE epochDay = :epochDay) ORDER BY id ASC")
    suspend fun habitsNotDoneOn(epochDay: Long): List<HabitEntity>

    @Transaction
    suspend fun deleteHabitAndHistory(id: Long) {
        deleteCompletionsFor(id)
        deleteHabitRow(id)
    }

    @Transaction
    suspend fun resetHabit(id: Long, createdAt: Long) {
        deleteCompletionsFor(id)
        setCreatedAt(id, createdAt)
    }

    @Transaction
    suspend fun restoreHabit(id: Long, createdAt: Long, completions: List<CompletionEntity>) {
        deleteCompletionsFor(id)
        insertCompletions(completions)
        setCreatedAt(id, createdAt)
    }
}
