package com.example.data

import androidx.compose.runtime.Immutable
import androidx.room.Entity

@Immutable
@Entity(
    tableName = "weight_entries",
    primaryKeys = ["goalId", "date"]
)
data class WeightEntry(
    val goalId: Long,
    val date: String, // YYYY-MM-DD
    val weight: Float,
    val timestamp: Long = System.currentTimeMillis()
)
