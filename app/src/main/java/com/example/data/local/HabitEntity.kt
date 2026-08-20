package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "habits")
data class HabitEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val streak: Int = 0,
    val lastCheckedEpochDay: Long = -1L,
    val historyDays: List<Boolean> = listOf(false, false, false, false, false, false),
    val createdAt: Long = System.currentTimeMillis()
)
