package com.example.pr8fitnessroom.data

import androidx.room.TypeConverter
import java.time.LocalDate

class Converters {
    @TypeConverter
    fun fromLocalDate(value: LocalDate?): String? = value?.toString()

    @TypeConverter
    fun toLocalDate(value: String?): LocalDate? = value?.let { LocalDate.parse(it) }

    @TypeConverter
    fun fromLevel(value: TrainerLevel?): String? = value?.name

    @TypeConverter
    fun toLevel(value: String?): TrainerLevel? = value?.let { TrainerLevel.valueOf(it) }
}
