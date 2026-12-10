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
import com.example.data.MealDefaults
import com.example.data.MealSlot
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
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

private const val MACRO_PREFS_NAME = "macro_targets_prefs"
private const val KEY_TARGET_PROTEIN = "target_protein_g"
private const val KEY_TARGET_CARBS = "target_carbs_g"
private const val KEY_TARGET_FAT = "target_fat_g"
private const val KEY_CUSTOM_MEAL_SLOTS = "custom_meal_slots_v1"
private const val KEY_MEAL_NAME_HISTORY = "meal_name_history_v1"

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
    val fatGrams: Float,
    val calories: Float,
    val proteinRatio: Float,
    val carbsRatio: Float,
    val fatRatio: Float,
    val caloriesRatio: Float,
    val itemCount: Int
)

@Immutable
data class DailyIntakeHistoryDay(
    val date: LocalDate,
    val titleLabel: String,
    val entries: List<FoodLogEntry>,
    val totalProtein: Float,
    val totalCarbs: Float,
    val totalFat: Float,
    val totalCalories: Float,
    val proteinGoalPct: Int,
    val isProteinGoalHit: Boolean
)

@Immutable
data class FoodDashboardAnalytics(
    val avgProtein: Float = 0f,
    val avgCarbs: Float = 0f,
    val avgFat: Float = 0f,
    val avgCalories: Float = 0f,
    val loggedDaysLast7: Int = 0,
    val proteinGoalHitDaysLast7: Int = 0
)

@Immutable
data class DailyFoodUiState(
    val selectedDate: LocalDate = LocalDate.now(),
    val meals: List<MealSlot> = MealDefaults.defaultSlots,
    val mealNameHistory: Map<String, String> = emptyMap(),
    val logs: List<FoodLogEntry> = emptyList(),
    val logsByMealId: Map<String, List<FoodLogEntry>> = emptyMap(),
    val totalProtein: Float = 0f,
    val totalCarbs: Float = 0f,
    val totalFat: Float = 0f,
    val totalCalories: Float = 0f,
    val targets: MacroTargets = MacroTargets(),
    val weeklyPoints: List<DailyMacroDayPoint> = emptyList(),
    val analytics: FoodDashboardAnalytics = FoodDashboardAnalytics(),
    val recentDailyHistory: List<DailyIntakeHistoryDay> = emptyList()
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
    private val _meals = MutableStateFlow(loadMeals())
    private val _mealNameHistory = MutableStateFlow(loadMealNameHistory())

    private val dayLogsFlow = _selectedDate.flatMapLatest { date ->
        repository.getLogsForDate(date.toString())
    }

    // Fetch 14 days ending on selectedDate so both 7-day trend charts & daily food intake history stay reactive
    private val recentLogsFlow = _selectedDate.flatMapLatest { endDate ->
        val startDate = endDate.minusDays(13)
        repository.getLogsInRange(startDate.toString(), endDate.toString())
    }

    private val mealConfigFlow = combine(_meals, _mealNameHistory) { meals, history ->
        meals to history
    }

    val uiState: StateFlow<DailyFoodUiState> = combine(
        _selectedDate,
        dayLogsFlow,
        recentLogsFlow,
        _targets,
        mealConfigFlow
    ) { date, dayLogs, recentLogs, targets, mealConfig ->
        val (meals, mealNameHistory) = mealConfig

        val grouped = buildMap<String, List<FoodLogEntry>> {
            meals.forEach { slot ->
                put(slot.id, dayLogs.filter { it.mealType == slot.id })
            }
            // Keep any logs belonging to previously deleted meals accessible for historical views
            dayLogs.groupBy { it.mealType }.forEach { (mealId, entries) ->
                if (!containsKey(mealId)) {
                    put(mealId, entries)
                }
            }
        }

        val totalProtein = dayLogs.sumOf { it.proteinGrams.toDouble() }.toFloat()
        val totalCarbs = dayLogs.sumOf { it.carbsGrams.toDouble() }.toFloat()
        val totalFat = dayLogs.sumOf { it.fatGrams.toDouble() }.toFloat()
        val totalCalories = dayLogs.sumOf { it.calories.toDouble() }.toFloat()

        val logsByDate = recentLogs.groupBy { it.date }
        val dayShortFormatter = DateTimeFormatter.ofPattern("EEE", Locale.getDefault())
        val fullDateFormatter = DateTimeFormatter.ofPattern("EEE, MMM dd", Locale.getDefault())
        val shortMonthDayFormatter = DateTimeFormatter.ofPattern("MMM dd", Locale.getDefault())
        val today = LocalDate.now()

        val targetProteinSafe = targets.proteinGrams.coerceAtLeast(1f)
        val targetCarbsSafe = targets.carbsGrams.coerceAtLeast(1f)
        val targetFatSafe = targets.fatGrams.coerceAtLeast(1f)
        val targetKcalSafe = targets.calories.coerceAtLeast(1f)

        val weekPoints = (6 downTo 0).map { offset ->
            val d = date.minusDays(offset.toLong())
            val entries = logsByDate[d.toString()].orEmpty()
            val p = entries.sumOf { it.proteinGrams.toDouble() }.toFloat()
            val c = entries.sumOf { it.carbsGrams.toDouble() }.toFloat()
            val f = entries.sumOf { it.fatGrams.toDouble() }.toFloat()
            val cal = entries.sumOf { it.calories.toDouble() }.toFloat()
            DailyMacroDayPoint(
                date = d,
                dayShort = d.format(dayShortFormatter).take(2).uppercase(),
                proteinGrams = p,
                carbsGrams = c,
                fatGrams = f,
                calories = cal,
                proteinRatio = (p / targetProteinSafe).coerceIn(0f, 1.25f),
                carbsRatio = (c / targetCarbsSafe).coerceIn(0f, 1.25f),
                fatRatio = (f / targetFatSafe).coerceIn(0f, 1.25f),
                caloriesRatio = (cal / targetKcalSafe).coerceIn(0f, 1.25f),
                itemCount = entries.size
            )
        }

        val loggedWeekDays = weekPoints.filter { it.itemCount > 0 }
        val loggedCount = loggedWeekDays.size
        val analytics = if (loggedCount > 0) {
            FoodDashboardAnalytics(
                avgProtein = loggedWeekDays.sumOf { it.proteinGrams.toDouble() }.toFloat() / loggedCount,
                avgCarbs = loggedWeekDays.sumOf { it.carbsGrams.toDouble() }.toFloat() / loggedCount,
                avgFat = loggedWeekDays.sumOf { it.fatGrams.toDouble() }.toFloat() / loggedCount,
                avgCalories = loggedWeekDays.sumOf { it.calories.toDouble() }.toFloat() / loggedCount,
                loggedDaysLast7 = loggedCount,
                proteinGoalHitDaysLast7 = loggedWeekDays.count { it.proteinGrams >= targets.proteinGrams }
            )
        } else {
            FoodDashboardAnalytics()
        }

        // Build daily intake history (most recent first) for all logged days in the 14-day window (plus selectedDate)
        val recentHistory = (0..13).mapNotNull { offset ->
            val d = date.minusDays(offset.toLong())
            val entries = logsByDate[d.toString()].orEmpty().sortedByDescending { it.timestamp }
            if (entries.isEmpty() && d != date) return@mapNotNull null
            val p = entries.sumOf { it.proteinGrams.toDouble() }.toFloat()
            val c = entries.sumOf { it.carbsGrams.toDouble() }.toFloat()
            val f = entries.sumOf { it.fatGrams.toDouble() }.toFloat()
            val cal = entries.sumOf { it.calories.toDouble() }.toFloat()
            val label = when (d) {
                today -> "TODAY · ${d.format(shortMonthDayFormatter).uppercase()}"
                today.minusDays(1) -> "YESTERDAY · ${d.format(shortMonthDayFormatter).uppercase()}"
                else -> d.format(fullDateFormatter).uppercase()
            }
            val pct = ((p / targetProteinSafe) * 100f).toInt()
            DailyIntakeHistoryDay(
                date = d,
                titleLabel = label,
                entries = entries,
                totalProtein = p,
                totalCarbs = c,
                totalFat = f,
                totalCalories = cal,
                proteinGoalPct = pct,
                isProteinGoalHit = p >= targets.proteinGrams
            )
        }

        DailyFoodUiState(
            selectedDate = date,
            meals = meals,
            mealNameHistory = mealNameHistory,
            logs = dayLogs,
            logsByMealId = grouped,
            totalProtein = totalProtein,
            totalCarbs = totalCarbs,
            totalFat = totalFat,
            totalCalories = totalCalories,
            targets = targets,
            weeklyPoints = weekPoints,
            analytics = analytics,
            recentDailyHistory = recentHistory
        )
    }
        .flowOn(Dispatchers.Default)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = DailyFoodUiState(
                meals = _meals.value,
                mealNameHistory = _mealNameHistory.value,
                targets = _targets.value
            )
        )

    private fun loadTargets(): MacroTargets {
        val protein = prefs.getFloat(KEY_TARGET_PROTEIN, 150f).coerceIn(30f, 400f)
        val carbs = prefs.getFloat(KEY_TARGET_CARBS, 250f).coerceIn(20f, 800f)
        val fat = prefs.getFloat(KEY_TARGET_FAT, 65f).coerceIn(15f, 250f)
        return MacroTargets(proteinGrams = protein, carbsGrams = carbs, fatGrams = fat)
    }

    private fun loadMeals(): List<MealSlot> {
        val raw = prefs.getString(KEY_CUSTOM_MEAL_SLOTS, null) ?: return MealDefaults.defaultSlots
        return try {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    val id = obj.optString("id").trim()
                    val name = obj.optString("name").trim()
                    if (id.isNotEmpty() && name.isNotEmpty()) {
                        add(MealSlot(id = id, name = name))
                    }
                }
            }
        } catch (_: Throwable) {
            MealDefaults.defaultSlots
        }
    }

    private fun saveMeals(meals: List<MealSlot>) {
        val arr = JSONArray()
        meals.forEach { slot ->
            arr.put(
                JSONObject().apply {
                    put("id", slot.id)
                    put("name", slot.name)
                }
            )
        }
        prefs.edit().putString(KEY_CUSTOM_MEAL_SLOTS, arr.toString()).apply()
    }

    private fun loadMealNameHistory(): Map<String, String> {
        val raw = prefs.getString(KEY_MEAL_NAME_HISTORY, null) ?: return emptyMap()
        return try {
            val obj = JSONObject(raw)
            buildMap {
                val keys = obj.keys()
                while (keys.hasNext()) {
                    val key = keys.next()
                    val value = obj.optString(key).trim()
                    if (key.isNotEmpty() && value.isNotEmpty()) {
                        put(key, value)
                    }
                }
            }
        } catch (_: Throwable) {
            emptyMap()
        }
    }

    private fun saveMealNameHistory(history: Map<String, String>) {
        val obj = JSONObject()
        history.forEach { (id, name) -> obj.put(id, name) }
        prefs.edit().putString(KEY_MEAL_NAME_HISTORY, obj.toString()).apply()
    }

    fun addMeal(rawName: String): MealSlot? {
        val trimmed = rawName.trim().take(32)
        if (trimmed.isEmpty()) return null

        val newSlot = MealSlot(
            id = "MEAL_${System.currentTimeMillis()}",
            name = trimmed
        )
        val updatedMeals = _meals.value + newSlot
        _meals.value = updatedMeals
        saveMeals(updatedMeals)

        val updatedHistory = _mealNameHistory.value + (newSlot.id to newSlot.name)
        _mealNameHistory.value = updatedHistory
        saveMealNameHistory(updatedHistory)
        return newSlot
    }

    fun deleteMeal(mealId: String) {
        val current = _meals.value
        val target = current.firstOrNull { it.id == mealId } ?: return

        val updatedHistory = _mealNameHistory.value + (target.id to target.name)
        _mealNameHistory.value = updatedHistory
        saveMealNameHistory(updatedHistory)

        val updatedMeals = current.filterNot { it.id == mealId }
        _meals.value = updatedMeals
        saveMeals(updatedMeals)

        // Clean up any items logged under this meal on the currently selected day
        val dateStr = _selectedDate.value.toString()
        viewModelScope.launch {
            repository.deleteLogsForDateAndMeal(dateStr, mealId)
        }
    }

    fun restoreDefaultMeals() {
        val defaults = MealDefaults.defaultSlots
        _meals.value = defaults
        saveMeals(defaults)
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

    fun selectDate(date: LocalDate) {
        val today = LocalDate.now()
        _selectedDate.value = if (date.isAfter(today)) today else date
    }

    fun logPreSavedFood(
        food: FoodCatalogItem,
        quantity: Float,
        mealId: String
    ) {
        if (quantity <= 0f) return
        val macros = food.calculateMacros(quantity)
        val dateStr = _selectedDate.value.toString()
        val resolvedMealId = mealId.ifBlank { _meals.value.firstOrNull()?.id ?: "SNACK" }
        viewModelScope.launch {
            repository.insertLog(
                FoodLogEntry(
                    date = dateStr,
                    mealType = resolvedMealId,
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
        mealId: String
    ) {
        val trimmed = name.trim()
        if (trimmed.isEmpty() || quantity <= 0f) return
        val p = proteinGrams.coerceAtLeast(0f)
        val c = carbsGrams.coerceAtLeast(0f)
        val f = fatGrams.coerceAtLeast(0f)
        val kcal = (p * 4f) + (c * 4f) + (f * 9f)
        val dateStr = _selectedDate.value.toString()
        val resolvedMealId = mealId.ifBlank { _meals.value.firstOrNull()?.id ?: "SNACK" }
        viewModelScope.launch {
            repository.insertLog(
                FoodLogEntry(
                    date = dateStr,
                    mealType = resolvedMealId,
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

    fun updateEntryQuantity(entry: FoodLogEntry, newQuantity: Float, newMealId: String) {
        if (newQuantity <= 0f) return
        val resolvedMealId = newMealId.ifBlank { entry.mealType }
        val catalogItem = PreSavedFoods.findById(entry.foodId)
        val updated = if (catalogItem != null) {
            val macros = catalogItem.calculateMacros(newQuantity)
            entry.copy(
                mealType = resolvedMealId,
                quantity = newQuantity,
                proteinGrams = macros.protein,
                carbsGrams = macros.carbs,
                fatGrams = macros.fat,
                calories = macros.calories
            )
        } else {
            val ratio = if (entry.quantity > 0f) newQuantity / entry.quantity else 1f
            entry.copy(
                mealType = resolvedMealId,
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
