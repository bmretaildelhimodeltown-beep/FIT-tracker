package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class MealType(val displayName: String) {
    BREAKFAST("Breakfast"),
    LUNCH("Lunch"),
    DINNER("Dinner"),
    SNACK("Snack")
}

@Entity(tableName = "meal_entries")
data class MealEntry(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val date: String, // YYYY-MM-DD
    val mealType: MealType,
    val foodName: String,
    val calories: Int,
    val proteinGrams: Float,
    val carbsGrams: Float,
    val fatGrams: Float,
    val portion: String = "1 serving",
    val timestamp: Long = System.currentTimeMillis()
)

data class FoodTemplate(
    val name: String,
    val category: MealType,
    val defaultServing: String,
    val calories: Int,
    val protein: Float,
    val carbs: Float,
    val fat: Float
)
