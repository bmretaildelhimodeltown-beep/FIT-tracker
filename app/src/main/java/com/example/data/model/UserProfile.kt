package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_profiles")
data class UserProfile(
    @PrimaryKey
    val id: Int = 1,
    val name: String = "Alex Rivera",
    val age: Int = 27,
    val weightKg: Float = 72.5f,
    val heightCm: Float = 178f,
    val targetCalories: Int = 2250,
    val targetProteinGrams: Float = 140f,
    val targetCarbsGrams: Float = 250f,
    val targetFatGrams: Float = 65f,
    val targetSteps: Int = 10000,
    val targetWaterMl: Int = 2500,
    val targetActiveMinutes: Int = 45,
    val targetSleepHours: Float = 8.0f
)
