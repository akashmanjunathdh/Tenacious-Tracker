package com.example.data

import kotlinx.coroutines.flow.Flow

class GoalRepository(private val goalDao: GoalDao) {
    val allGoals: Flow<List<Goal>> = goalDao.getAllGoals()
    val allProgress: Flow<List<GoalProgress>> = goalDao.getAllProgress()
    val allWeightEntries: Flow<List<WeightEntry>> = goalDao.getAllWeightEntries()

    suspend fun insertGoal(goal: Goal): Long {
        return goalDao.insertGoal(goal)
    }

    suspend fun insertProgress(goalId: Long, dayIndex: Int) {
        goalDao.insertProgress(GoalProgress(goalId, dayIndex, true))
    }

    suspend fun deleteProgress(goalId: Long, dayIndex: Int) {
        goalDao.deleteProgress(goalId, dayIndex)
    }

    suspend fun upsertWeightEntry(goalId: Long, date: String, weight: Float) {
        goalDao.upsertWeightEntry(WeightEntry(goalId = goalId, date = date, weight = weight))
    }

    suspend fun updateGoalPriority(goalId: Long, priority: Int) {
        goalDao.updateGoalPriority(goalId, priority)
    }

    suspend fun updateGoalOrder(goalId: Long, priority: Int, sortOrder: Int) {
        goalDao.updateGoalOrder(goalId, priority, sortOrder)
    }

    suspend fun updateGoalDateLock(goalId: Long, locked: Boolean) {
        goalDao.updateGoalDateLock(goalId, locked)
    }

    suspend fun deleteGoal(goalId: Long) {
        goalDao.deleteGoal(goalId)
        goalDao.deleteProgressForGoal(goalId)
        goalDao.deleteWeightEntriesForGoal(goalId)
    }
}
