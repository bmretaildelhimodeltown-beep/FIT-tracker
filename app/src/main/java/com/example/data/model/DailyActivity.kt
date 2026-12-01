package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "daily_activities")
data class DailyActivity(
    @PrimaryKey
    val date: String, // YYYY-MM-DD
    val steps: Int = 0,
    val distanceKm: Float = 0f,
    val activeMinutes: Int = 0,
    val caloriesBurned: Int = 0,
    val waterMl: Int = 0,
    val standHours: Int = 8,
    val lastUpdated: Long = System.currentTimeMillis()
)

data class HourlyActivity(
    val hour: Int, // 0..23
    val steps: Int,
    val calories: Int
)

data class ActivityBadge(
    val id: String,
    val title: String,
    val description: String,
    val iconName: String,
    val isUnlocked: Boolean,
    val progress: Float
)
