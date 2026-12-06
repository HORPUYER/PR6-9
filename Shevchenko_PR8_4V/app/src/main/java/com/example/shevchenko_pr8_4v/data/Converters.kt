package com.example.shevchenko_room_v4.data

import androidx.room.TypeConverter
import java.time.LocalDate

enum class AppointmentStatus {
    PLANNED,
    COMPLETED,
    CANCELLED
}

class Converters {
    @TypeConverter
    fun fromLocalDate(date: LocalDate?): Long? = date?.toEpochDay()

    @TypeConverter
    fun toLocalDate(epochDay: Long?): LocalDate? = epochDay?.let { LocalDate.ofEpochDay(it) }

    @TypeConverter
    fun fromStatus(status: AppointmentStatus?): String? = status?.name

    @TypeConverter
    fun toStatus(value: String?): AppointmentStatus? =
        value?.let { AppointmentStatus.valueOf(it) }
}