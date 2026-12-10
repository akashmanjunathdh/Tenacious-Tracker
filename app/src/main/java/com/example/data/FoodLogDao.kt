package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface FoodLogDao {
    @Query("SELECT * FROM food_logs WHERE date = :date ORDER BY timestamp DESC")
    fun getLogsForDate(date: String): Flow<List<FoodLogEntry>>

    @Query("SELECT * FROM food_logs WHERE date >= :startDate AND date <= :endDate ORDER BY date ASC, timestamp ASC")
    fun getLogsInRange(startDate: String, endDate: String): Flow<List<FoodLogEntry>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLog(entry: FoodLogEntry): Long

    @Update
    suspend fun updateLog(entry: FoodLogEntry)

    @Query("DELETE FROM food_logs WHERE id = :id")
    suspend fun deleteLogById(id: Long)

    @Query("DELETE FROM food_logs WHERE date = :date AND mealType = :mealType")
    suspend fun deleteLogsForDateAndMeal(date: String, mealType: String)
}
