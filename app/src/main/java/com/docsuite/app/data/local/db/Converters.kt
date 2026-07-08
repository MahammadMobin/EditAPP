package com.docsuite.app.data.local.db

import androidx.room.TypeConverter

/**
 * Room TypeConverters for custom types used across entities.
 * Currently minimal since we store most complex data as primitives/strings.
 */
class Converters {

    @TypeConverter
    fun fromStringList(value: List<String>?): String? {
        return value?.joinToString(separator = "|||")
    }

    @TypeConverter
    fun toStringList(value: String?): List<String>? {
        return value?.split("|||")?.filter { it.isNotEmpty() }
    }
}
