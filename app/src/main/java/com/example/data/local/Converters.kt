package com.example.data.local

import androidx.room.TypeConverter

class Converters {
    @TypeConverter
    fun fromBooleanList(list: List<Boolean>?): String {
        return list?.joinToString(",") { it.toString() } ?: ""
    }

    @TypeConverter
    fun toBooleanList(data: String?): List<Boolean> {
        if (data.isNullOrEmpty()) return emptyList()
        return data.split(",").map { it.trim().toBoolean() }
    }
}
