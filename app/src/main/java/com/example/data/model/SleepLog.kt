package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class SleepRating(val title: String, val colorHex: Long) {
    EXCELLENT("Optimal Rest", 0xFF10B981),
    GOOD("Good Recovery", 0xFF00E5FF),
    FAIR("Fair Rest", 0xFFF59E0B),
    POOR("Restless", 0xFFEF4444)
}

@Entity(tableName = "sleep_logs")
data class SleepLog(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val date: String, // YYYY-MM-DD (typically date of waking up)
    val bedtimeFormatted: String, // e.g. "11:15 PM"
    val wakeTimeFormatted: String, // e.g. "07:30 AM"
    val totalMinutes: Int, // e.g. 495 mins (8h 15m)
    val deepMinutes: Int, // Deep sleep
    val remMinutes: Int, // REM sleep
    val lightMinutes: Int, // Light sleep
    val awakeMinutes: Int, // Awake during night
    val qualityScore: Int, // 0..100
    val rating: SleepRating = SleepRating.GOOD,
    val heartRateAvg: Int = 58,
    val notes: String = "",
    val timestamp: Long = System.currentTimeMillis()
)

data class SleepStageSegment(
    val stage: String, // "Deep", "REM", "Light", "Awake"
    val startMinuteOffset: Int,
    val durationMinutes: Int,
    val stageType: Int // 0: Awake, 1: REM, 2: Light, 3: Deep
)
