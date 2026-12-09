package com.example.ui

import android.app.Application
import androidx.compose.runtime.Immutable
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.Goal
import com.example.data.GoalRepository
import com.example.data.WeekdaySchedule
import com.example.data.WeightEntry
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import kotlin.math.abs

@Immutable
data class GoalWithProgress(
    val goal: Goal,
    val totalDays: Int,
    val completedDays: Set<Int>,
    val progressPercentage: Float,
    val weightEntries: List<WeightEntry> = emptyList(),
    val scheduledDayIndices: List<Int> = emptyList()
)

class GoalViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: GoalRepository

    init {
        val database = AppDatabase.getDatabase(application)
        repository = GoalRepository(database.goalDao())
    }

    val goalsWithProgress: StateFlow<List<GoalWithProgress>> = combine(
        repository.allGoals,
        repository.allProgress,
        repository.allWeightEntries
    ) { goals, progress, weightEntries ->
        val progressMap = progress.groupBy { it.goalId }
        val weightMap = weightEntries.groupBy { it.goalId }

        goals.map { goal ->
            if (goal.isWeightTracker) {
                val entries = (weightMap[goal.id] ?: emptyList()).sortedBy { it.date }
                val pct = calculateWeightProgress(entries, goal.targetWeight)
                GoalWithProgress(
                    goal = goal,
                    totalDays = entries.size.coerceAtLeast(1),
                    completedDays = entries.indices.toSet(),
                    progressPercentage = pct,
                    weightEntries = entries
                )
            } else if (goal.isSingular) {
                val completed = progressMap[goal.id]
                    ?.filter { it.isCompleted && it.dayIndex == 0 }
                    ?.map { it.dayIndex }
                    ?.toSet() ?: emptySet()
                val pct = if (completed.contains(0)) 1f else 0f
                GoalWithProgress(
                    goal = goal,
                    totalDays = 1,
                    completedDays = completed,
                    progressPercentage = pct,
                    scheduledDayIndices = listOf(0)
                )
            } else {
                val scheduled = WeekdaySchedule.scheduledDayIndices(
                    startDateStr = goal.startDate,
                    endDateStr = goal.endDate,
                    activeDaysMask = goal.activeDaysMask
                )
                val scheduledSet = scheduled.toSet()
                val total = scheduled.size
                val completed = progressMap[goal.id]
                    ?.filter { it.isCompleted && it.dayIndex in scheduledSet }
                    ?.map { it.dayIndex }
                    ?.toSet() ?: emptySet()

                val pct = if (total > 0) completed.size.toFloat() / total.toFloat() else 0f
                GoalWithProgress(
                    goal = goal,
                    totalDays = total,
                    completedDays = completed,
                    progressPercentage = pct,
                    scheduledDayIndices = scheduled
                )
            }
        }
    }.flowOn(Dispatchers.Default).stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    fun addGoal(
        name: String,
        startDate: String,
        endDate: String,
        colorIndex: Int,
        isSingular: Boolean = false,
        priority: Int = 2,
        lockToCurrentDate: Boolean = true,
        activeDaysMask: Int = WeekdaySchedule.ALL_DAYS_MASK
    ) {
        viewModelScope.launch {
            val nextOrder = (goalsWithProgress.value.maxOfOrNull { it.goal.sortOrder } ?: 0) + 1
            repository.insertGoal(
                Goal(
                    name = name,
                    startDate = startDate,
                    endDate = endDate,
                    colorIndex = colorIndex,
                    isSingular = isSingular,
                    priority = priority.coerceIn(1, 4),
                    sortOrder = nextOrder,
                    lockToCurrentDate = lockToCurrentDate,
                    activeDaysMask = if (isSingular) WeekdaySchedule.ALL_DAYS_MASK else activeDaysMask
                )
            )
        }
    }

    fun addWeightTracker(
        name: String,
        weightUnit: String,
        startWeight: Float?,
        targetWeight: Float?,
        colorIndex: Int,
        priority: Int = 2
    ) {
        viewModelScope.launch {
            val today = LocalDate.now().toString()
            val nextOrder = (goalsWithProgress.value.maxOfOrNull { it.goal.sortOrder } ?: 0) + 1
            val insertedId = repository.insertGoal(
                Goal(
                    name = name,
                    startDate = today,
                    endDate = today,
                    colorIndex = colorIndex,
                    isSingular = false,
                    priority = priority.coerceIn(1, 4),
                    sortOrder = nextOrder,
                    isWeightTracker = true,
                    targetWeight = targetWeight,
                    weightUnit = weightUnit
                )
            )
            if (startWeight != null && startWeight > 0f) {
                repository.upsertWeightEntry(insertedId, today, startWeight)
            }
        }
    }

    fun logWeight(goalId: Long, weight: Float) {
        if (weight <= 0f) return
        val today = LocalDate.now().toString()
        viewModelScope.launch {
            repository.upsertWeightEntry(goalId, today, weight)
        }
    }

    fun updateGoalPriority(goalId: Long, newPriority: Int) {
        viewModelScope.launch {
            repository.updateGoalPriority(goalId, newPriority.coerceIn(1, 4))
        }
    }

    fun moveGoal(goalId: Long, moveUp: Boolean) {
        viewModelScope.launch {
            val currentList = goalsWithProgress.value.map { it.goal }.toMutableList()
            val index = currentList.indexOfFirst { it.id == goalId }
            if (index == -1) return@launch

            val targetIndex = if (moveUp) index - 1 else index + 1
            if (targetIndex !in currentList.indices) return@launch

            val moving = currentList[index]
            val neighbor = currentList[targetIndex]

            val updatedMoving = moving.copy(priority = neighbor.priority)
            currentList[index] = neighbor
            currentList[targetIndex] = updatedMoving

            currentList.forEachIndexed { orderIdx, goal ->
                repository.updateGoalOrder(
                    goalId = goal.id,
                    priority = goal.priority,
                    sortOrder = orderIdx
                )
            }
        }
    }

    fun updateGoalDateLock(goalId: Long, locked: Boolean) {
        viewModelScope.launch {
            repository.updateGoalDateLock(goalId, locked)
        }
    }

    fun toggleDay(goalId: Long, dayIndex: Int, isCompleted: Boolean) {
        val goalWithProgress = goalsWithProgress.value.find { it.goal.id == goalId }
        val goal = goalWithProgress?.goal
        if (goal != null && !goal.isSingular && !goal.isWeightTracker) {
            if (dayIndex !in goalWithProgress.scheduledDayIndices) return
            if (goal.lockToCurrentDate && !isDayEditableToday(goal.startDate, dayIndex)) return
        }
        viewModelScope.launch {
            if (isCompleted) {
                repository.insertProgress(goalId, dayIndex)
            } else {
                repository.deleteProgress(goalId, dayIndex)
            }
        }
    }

    fun deleteGoal(goalId: Long) {
        viewModelScope.launch {
            repository.deleteGoal(goalId)
        }
    }

    companion object {
        fun calculateTotalDays(startDateStr: String, endDateStr: String): Int {
            return try {
                val start = LocalDate.parse(startDateStr)
                val end = LocalDate.parse(endDateStr)
                if (end.isBefore(start)) {
                    1
                } else {
                    (ChronoUnit.DAYS.between(start, end) + 1).toInt().coerceAtLeast(1)
                }
            } catch (e: Exception) {
                1
            }
        }

        fun isDayEditableToday(startDateStr: String, dayIndex: Int): Boolean {
            return try {
                val targetDate = LocalDate.parse(startDateStr).plusDays(dayIndex.toLong())
                targetDate == LocalDate.now()
            } catch (_: Exception) {
                false
            }
        }

        fun calculateWeightProgress(entries: List<WeightEntry>, targetWeight: Float?): Float {
            if (entries.isEmpty()) return 0f
            if (targetWeight == null) return 1f
            val start = entries.first().weight
            val current = entries.last().weight
            val totalDelta = abs(targetWeight - start)
            if (totalDelta < 0.05f) {
                return if (abs(current - targetWeight) < 0.05f) 1f else 0f
            }
            val remaining = abs(targetWeight - current)
            // Works cleanly for both cutting (target < start) and bulking (target > start)
            val movedTowardGoal = if (targetWeight < start) {
                (start - current).coerceAtLeast(0f)
            } else {
                (current - start).coerceAtLeast(0f)
            }
            return if (remaining < 0.05f) 1f else (movedTowardGoal / totalDelta).coerceIn(0f, 1f)
        }
    }
}
