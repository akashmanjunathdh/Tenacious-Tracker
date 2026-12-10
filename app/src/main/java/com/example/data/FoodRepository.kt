package com.example.data

import kotlinx.coroutines.flow.Flow

class FoodRepository(private val foodLogDao: FoodLogDao) {

    fun getLogsForDate(date: String): Flow<List<FoodLogEntry>> =
        foodLogDao.getLogsForDate(date)

    fun getLogsInRange(startDate: String, endDate: String): Flow<List<FoodLogEntry>> =
        foodLogDao.getLogsInRange(startDate, endDate)

    suspend fun insertLog(entry: FoodLogEntry): Long =
        foodLogDao.insertLog(entry)

    suspend fun updateLog(entry: FoodLogEntry) =
        foodLogDao.updateLog(entry)

    suspend fun deleteLogById(id: Long) =
        foodLogDao.deleteLogById(id)

    suspend fun deleteLogsForDateAndMeal(date: String, mealType: String) =
        foodLogDao.deleteLogsForDateAndMeal(date, mealType)
}
