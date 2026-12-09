package com.example.data

import androidx.room.Entity

@Entity(
    tableName = "goal_progress",
    primaryKeys = ["goalId", "dayIndex"]
)
data class GoalProgress(
    val goalId: Long,
    val dayIndex: Int,
    val isCompleted: Boolean = true
)
