package com.example.data.local

import androidx.room.Entity

/** One row per habit per local day on which the habit was completed. */
@Entity(tableName = "completions", primaryKeys = ["habitId", "epochDay"])
data class CompletionEntity(
    val habitId: Long,
    val epochDay: Long
)
