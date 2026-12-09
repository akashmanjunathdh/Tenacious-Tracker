package com.example.data

import androidx.compose.runtime.Immutable
import androidx.room.Entity
import androidx.room.PrimaryKey

@Immutable
@Entity(tableName = "goals")
data class Goal(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val startDate: String, // YYYY-MM-DD
    val endDate: String,   // YYYY-MM-DD
    val colorIndex: Int = 0, // Used to select from a predefined list of vibrant colors
    val isSingular: Boolean = false,
    val priority: Int = 2, // 1 = Critical, 2 = High, 3 = Medium, 4 = Low
    val sortOrder: Int = 0, // Secondary deterministic ordering within/across priorities
    val isWeightTracker: Boolean = false,
    val targetWeight: Float? = null,
    val weightUnit: String = "kg",
    val lockToCurrentDate: Boolean = true,
    val activeDaysMask: Int = WeekdaySchedule.ALL_DAYS_MASK
)
