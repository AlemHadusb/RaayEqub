package com.example.data.local

import androidx.room.TypeConverter
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory

class EqubConverters {
    private val moshi: Moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val mapType = Types.newParameterizedType(
        Map::class.java,
        String::class.java,
        Long::class.javaObjectType
    )
    private val adapter = moshi.adapter<Map<String, Long>>(mapType)

    @TypeConverter
    fun fromDaysMap(days: Map<Int, Long>?): String {
        if (days.isNullOrEmpty()) return "{}"
        val stringMap = days
            .filter { it.key in 1..180 && it.value > 0L }
            .mapKeys { it.key.toString() }
        return adapter.toJson(stringMap) ?: "{}"
    }

    @TypeConverter
    fun toDaysMap(json: String?): Map<Int, Long> {
        if (json.isNullOrBlank()) return emptyMap()
        return try {
            val raw = adapter.fromJson(json) ?: return emptyMap()
            raw.mapNotNull { (key, value) ->
                val day = key.toIntOrNull()
                if (day != null && day in 1..180 && value > 0L) day to value else null
            }.toMap()
        } catch (_: Exception) {
            emptyMap()
        }
    }
}
