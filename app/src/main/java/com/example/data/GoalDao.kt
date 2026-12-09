package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface GoalDao {
    @Query("SELECT * FROM goals ORDER BY priority ASC, sortOrder ASC, id DESC")
    fun getAllGoals(): Flow<List<Goal>>

    @Query("SELECT * FROM goal_progress")
    fun getAllProgress(): Flow<List<GoalProgress>>

    @Query("SELECT * FROM weight_entries ORDER BY date ASC")
    fun getAllWeightEntries(): Flow<List<WeightEntry>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGoal(goal: Goal): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProgress(progress: GoalProgress)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertWeightEntry(entry: WeightEntry)

    @Query("UPDATE goals SET priority = :priority WHERE id = :goalId")
    suspend fun updateGoalPriority(goalId: Long, priority: Int)

    @Query("UPDATE goals SET priority = :priority, sortOrder = :sortOrder WHERE id = :goalId")
    suspend fun updateGoalOrder(goalId: Long, priority: Int, sortOrder: Int)

    @Query("UPDATE goals SET lockToCurrentDate = :locked WHERE id = :goalId")
    suspend fun updateGoalDateLock(goalId: Long, locked: Boolean)

    @Query("DELETE FROM goal_progress WHERE goalId = :goalId AND dayIndex = :dayIndex")
    suspend fun deleteProgress(goalId: Long, dayIndex: Int)

    @Query("DELETE FROM goals WHERE id = :goalId")
    suspend fun deleteGoal(goalId: Long)

    @Query("DELETE FROM goal_progress WHERE goalId = :goalId")
    suspend fun deleteProgressForGoal(goalId: Long)

    @Query("DELETE FROM weight_entries WHERE goalId = :goalId")
    suspend fun deleteWeightEntriesForGoal(goalId: Long)
}
