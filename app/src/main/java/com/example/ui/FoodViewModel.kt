package com.example.ui

import android.app.Application
import android.content.Context
import androidx.compose.runtime.Immutable
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.FoodCatalogItem
import com.example.data.FoodLogEntry
import com.example.data.FoodRepository
import com.example.data.MealType
import com.example.data.PreSavedFoods
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

private const val MACRO_PREFS_NAME = "macro_targets_prefs"
private const val KEY_TARGET_PROTEIN = "target_protein_g"
private const val KEY_TARGET_CARBS = "target_carbs_g"
private const val KEY_TARGET_FAT = "target_fat_g"

@Immutable
data class MacroTargets(
    val proteinGrams: Float = 150f,
    val carbsGrams: Float = 250f,
    val fatGrams: Float = 65f
) {
    val calories: Float
        get() = (proteinGrams * 4f) + (carbsGrams * 4f) + (fatGrams * 9f)
}

@Immutable
data class DailyMacroDayPoint(
    val date: LocalDate,
    val dayShort: String,
    val proteinGrams: Float,
    val carbsGrams: Float,
    val calories: Float,
    val proteinRatio: Float
)

@Immutable
data class DailyFoodUiState(
    val selectedDate: LocalDate = LocalDate.now(),
    val logs: List<FoodLogEntry> = emptyList(),
    val logsByMeal: Map<MealType, List<FoodLogEntry>> = emptyMap(),
    val totalProtein: Float = 0f,
    val totalCarbs: Float = 0f,
    val totalFat: Float = 0f,
    val totalCalories: Float = 0f,
    val targets: MacroTargets = MacroTargets(),
    val weeklyPoints: List<DailyMacroDayPoint> = emptyList()
)

@OptIn(ExperimentalCoroutinesApi::class)
class FoodViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: FoodRepository =
        FoodRepository(AppDatabase.getDatabase(application).foodLogDao())

    private val prefs by lazy {
        getApplication<Application>().getSharedPreferences(MACRO_PREFS_NAME, Context.MODE_PRIVATE)
    }

    private val _selectedDate = MutableStateFlow(LocalDate.now())
    val selectedDate: StateFlow<LocalDate> = _selectedDate.asStateFlow()

    private val _targets = MutableStateFlow(loadTargets())

    private val dayLogsFlow = _selectedDate.flatMapLatest { date ->
        repository.getLogsForDate(date.toString())
    }

    private val weeklyLogsFlow = _selectedDate.flatMapLatest { endDate ->
        val startDate = endDate.minusDays(6)
        repository.getLogsInRange(startDate.toString(), endDate.toString())
    }

    val uiState: StateFlow<DailyFoodUiState> = combine(
        _selectedDate,
        dayLogsFlow,
        weeklyLogsFlow,
        _targets
    ) { date, dayLogs, weekLogs, targets ->
        val grouped = MealType.entries.associateWith { meal ->
            dayLogs.filter { MealType.fromStored(it.mealType) == meal }
        }
        val totalProtein = dayLogs.sumOf { it.proteinGrams.toDouble() }.toFloat()
        val totalCarbs = dayLogs.sumOf { it.carbsGrams.toDouble() }.toFloat()
        val totalFat = dayLogs.sumOf { it.fatGrams.toDouble() }.toFloat()
        val totalCalories = dayLogs.sumOf { it.calories.toDouble() }.toFloat()

        val logsByDate = weekLogs.groupBy { it.date }
        val dayFormatter = DateTimeFormatter.ofPattern("EEE", Locale.getDefault())
        val targetProteinSafe = targets.proteinGrams.coerceAtLeast(1f)
        val weekPoints = (6 downTo 0).map { offset ->
            val d = date.minusDays(offset.toLong())
            val entries = logsByDate[d.toString()].orEmpty()
            val p = entries.sumOf { it.proteinGrams.toDouble() }.toFloat()
            val c = entries.sumOf { it.carbsGrams.toDouble() }.toFloat()
            val cal = entries.sumOf { it.calories.toDouble() }.toFloat()
            DailyMacroDayPoint(
                date = d,
                dayShort = d.format(dayFormatter).take(2).uppercase(),
                proteinGrams = p,
                carbsGrams = c,
                calories = cal,
                proteinRatio = (p / targetProteinSafe).coerceIn(0f, 1.15f)
            )
        }

        DailyFoodUiState(
            selectedDate = date,
            logs = dayLogs,
            logsByMeal = grouped,
            totalProtein = totalProtein,
            totalCarbs = totalCarbs,
            totalFat = totalFat,
            totalCalories = totalCalories,
            targets = targets,
            weeklyPoints = weekPoints
        )
    }
        .flowOn(Dispatchers.Default)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = DailyFoodUiState(targets = _targets.value)
        )

    private fun loadTargets(): MacroTargets {
        val protein = prefs.getFloat(KEY_TARGET_PROTEIN, 150f).coerceIn(30f, 400f)
        val carbs = prefs.getFloat(KEY_TARGET_CARBS, 250f).coerceIn(20f, 800f)
        val fat = prefs.getFloat(KEY_TARGET_FAT, 65f).coerceIn(15f, 250f)
        return MacroTargets(proteinGrams = protein, carbsGrams = carbs, fatGrams = fat)
    }

    fun updateTargets(proteinGrams: Float, carbsGrams: Float, fatGrams: Float) {
        val cleaned = MacroTargets(
            proteinGrams = proteinGrams.coerceIn(30f, 400f),
            carbsGrams = carbsGrams.coerceIn(20f, 800f),
            fatGrams = fatGrams.coerceIn(15f, 250f)
        )
        _targets.value = cleaned
        prefs.edit()
            .putFloat(KEY_TARGET_PROTEIN, cleaned.proteinGrams)
            .putFloat(KEY_TARGET_CARBS, cleaned.carbsGrams)
            .putFloat(KEY_TARGET_FAT, cleaned.fatGrams)
            .apply()
    }

    fun previousDay() {
        _selectedDate.value = _selectedDate.value.minusDays(1)
    }

    fun nextDay() {
        val today = LocalDate.now()
        val candidate = _selectedDate.value.plusDays(1)
        if (!candidate.isAfter(today)) {
            _selectedDate.value = candidate
        }
    }

    fun jumpToToday() {
        _selectedDate.value = LocalDate.now()
    }

    fun logPreSavedFood(
        food: FoodCatalogItem,
        quantity: Float,
        mealType: MealType
    ) {
        if (quantity <= 0f) return
        val macros = food.calculateMacros(quantity)
        val dateStr = _selectedDate.value.toString()
        viewModelScope.launch {
            repository.insertLog(
                FoodLogEntry(
                    date = dateStr,
                    mealType = mealType.name,
                    foodId = food.id,
                    foodName = food.name,
                    quantity = quantity,
                    unitLabel = food.unitLabel,
                    proteinGrams = macros.protein,
                    carbsGrams = macros.carbs,
                    fatGrams = macros.fat,
                    calories = macros.calories
                )
            )
        }
    }

    fun logCustomFood(
        name: String,
        quantity: Float,
        unitLabel: String,
        proteinGrams: Float,
        carbsGrams: Float,
        fatGrams: Float,
        mealType: MealType
    ) {
        val trimmed = name.trim()
        if (trimmed.isEmpty() || quantity <= 0f) return
        val p = proteinGrams.coerceAtLeast(0f)
        val c = carbsGrams.coerceAtLeast(0f)
        val f = fatGrams.coerceAtLeast(0f)
        val kcal = (p * 4f) + (c * 4f) + (f * 9f)
        val dateStr = _selectedDate.value.toString()
        viewModelScope.launch {
            repository.insertLog(
                FoodLogEntry(
                    date = dateStr,
                    mealType = mealType.name,
                    foodId = "custom",
                    foodName = trimmed,
                    quantity = quantity,
                    unitLabel = unitLabel.trim().ifEmpty { "serving" },
                    proteinGrams = p,
                    carbsGrams = c,
                    fatGrams = f,
                    calories = kcal
                )
            )
        }
    }

    fun updateEntryQuantity(entry: FoodLogEntry, newQuantity: Float, newMealType: MealType) {
        if (newQuantity <= 0f) return
        val catalogItem = PreSavedFoods.findById(entry.foodId)
        val updated = if (catalogItem != null) {
            val macros = catalogItem.calculateMacros(newQuantity)
            entry.copy(
                mealType = newMealType.name,
                quantity = newQuantity,
                proteinGrams = macros.protein,
                carbsGrams = macros.carbs,
                fatGrams = macros.fat,
                calories = macros.calories
            )
        } else {
            val ratio = if (entry.quantity > 0f) newQuantity / entry.quantity else 1f
            entry.copy(
                mealType = newMealType.name,
                quantity = newQuantity,
                proteinGrams = entry.proteinGrams * ratio,
                carbsGrams = entry.carbsGrams * ratio,
                fatGrams = entry.fatGrams * ratio,
                calories = entry.calories * ratio
            )
        }
        viewModelScope.launch {
            repository.updateLog(updated)
        }
    }

    fun deleteLog(id: Long) {
        viewModelScope.launch {
            repository.deleteLogById(id)
        }
    }
}
