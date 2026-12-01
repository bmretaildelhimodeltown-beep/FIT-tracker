package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class WorkoutType(val displayName: String, val baseCalorieRatePerMin: Float) {
    RUNNING("Running", 11.5f),
    WEIGHTLIFTING("Weightlifting", 6.8f),
    HIIT("HIIT Cardio", 12.0f),
    CYCLING("Cycling", 9.0f),
    WALKING("Brisk Walk", 4.5f),
    SWIMMING("Swimming", 10.0f),
    YOGA("Yoga & Mobility", 4.0f),
    ROWING("Rowing Machine", 9.5f)
}

data class ExerciseSet(
    val setNumber: Int,
    val reps: Int,
    val weightKg: Float,
    val isCompleted: Boolean = true
)

data class WorkoutExercise(
    val name: String,
    val sets: List<ExerciseSet> = emptyList(),
    val notes: String = ""
)

@Entity(tableName = "workout_sessions")
data class WorkoutSession(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val date: String, // YYYY-MM-DD
    val title: String,
    val workoutType: WorkoutType,
    val durationSeconds: Long,
    val caloriesBurned: Int,
    val avgHeartRate: Int,
    val maxHeartRate: Int,
    val exercisesSummary: String = "", // Comma separated or json summary
    val notes: String = "",
    val timestamp: Long = System.currentTimeMillis()
)

data class WorkoutTemplate(
    val title: String,
    val type: WorkoutType,
    val estimatedMinutes: Int,
    val estimatedCalories: Int,
    val exercises: List<String>
)
