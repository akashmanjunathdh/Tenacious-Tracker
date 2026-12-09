package com.example.data

import androidx.compose.runtime.Immutable
import androidx.room.Entity
import androidx.room.PrimaryKey

@Immutable
@Entity(tableName = "food_logs")
data class FoodLogEntry(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val date: String,           // yyyy-MM-dd
    val mealType: String,       // MealType.name
    val foodId: String,         // PreSavedFoods id or "custom"
    val foodName: String,
    val quantity: Float,
    val unitLabel: String,
    val proteinGrams: Float,
    val carbsGrams: Float,
    val fatGrams: Float,
    val calories: Float,
    val timestamp: Long = System.currentTimeMillis()
)
