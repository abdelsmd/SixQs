package com.barakah354.sixqs.data.database

import androidx.room.TypeConverter
import kotlinx.datetime.LocalTime
import kotlinx.serialization.json.Json

class DataConverter {

    @TypeConverter
    fun fromLocalTime(value: LocalTime?): String? = value?.toString()

    @TypeConverter
    fun toLocalTime(value: String?): LocalTime? = value?.let { LocalTime.parse(it) }

    @TypeConverter
    fun fromMap(value: Map<String, String?>?): String? = value?.let { Json.encodeToString(it) }

    @TypeConverter
    fun toMap(value: String?): Map<String, String?>? = value?.let { Json.decodeFromString(it) }

}