package com.example.data.local

import androidx.room.TypeConverter
import com.example.data.model.MealType
import com.example.data.model.SleepRating
import com.example.data.model.WorkoutType

class Converters {
    @TypeConverter
    fun fromMealType(value: MealType): String = value.name

    @TypeConverter
    fun toMealType(value: String): MealType = try {
        MealType.valueOf(value)
    } catch (e: Exception) {
        MealType.SNACK
    }

    @TypeConverter
    fun fromWorkoutType(value: WorkoutType): String = value.name

    @TypeConverter
    fun toWorkoutType(value: String): WorkoutType = try {
        WorkoutType.valueOf(value)
    } catch (e: Exception) {
        WorkoutType.WEIGHTLIFTING
    }

    @TypeConverter
    fun fromSleepRating(value: SleepRating): String = value.name

    @TypeConverter
    fun toSleepRating(value: String): SleepRating = try {
        SleepRating.valueOf(value)
    } catch (e: Exception) {
        SleepRating.GOOD
    }
}
