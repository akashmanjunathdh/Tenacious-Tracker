package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.FoodCatalogItem
import com.example.data.FoodLogEntry
import com.example.data.MealDefaults
import com.example.data.MealSlot
import com.example.data.PreSavedFoods
import com.example.ui.DailyFoodUiState
import com.example.ui.components.RgbNeonCard
import com.example.ui.theme.ApexGold
import com.example.ui.theme.BackgroundDark
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.NeonRed
import com.example.ui.theme.OnBackgroundMuted
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.SurfaceDark
import com.example.ui.theme.SurfaceLighter
import com.example.ui.theme.TitanEmerald
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun FoodScreen(
    uiState: DailyFoodUiState,
    onPreviousDay: () -> Unit,
    onNextDay: () -> Unit,
    onJumpToday: () -> Unit,
    onSelectDate: (LocalDate) -> Unit,
    onLogPreSavedFood: (FoodCatalogItem, Float, String) -> Unit,
    onLogCustomFood: (String, Float, String, Float, Float, Float, String) -> Unit,
    onUpdateEntry: (FoodLogEntry, Float, String) -> Unit,
    onDeleteLog: (Long) -> Unit,
    onAddMeal: (String) -> Unit,
    onDeleteMeal: (String) -> Unit,
    onRestoreDefaultMeals: () -> Unit,
    onUpdateTargets: (Float, Float, Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    var showPicker by remember { mutableStateOf(false) }
    var pickerMealId by remember { mutableStateOf(MealDefaults.BREAKFAST_ID) }
    var pickerPreselectedFood by remember { mutableStateOf<FoodCatalogItem?>(null) }
    var editingEntry by remember { mutableStateOf<FoodLogEntry?>(null) }
    var showTargetsDialog by remember { mutableStateOf(false) }
    var showAddMealDialog by remember { mutableStateOf(false) }
    var mealPendingDelete by remember { mutableStateOf<MealSlot?>(null) }

    val quickFoods = remember {
        PreSavedFoods.quickStarterIds.mapNotNull { PreSavedFoods.findById(it) }
    }

    val isToday = uiState.selectedDate == LocalDate.now()
    val dateLabel = remember(uiState.selectedDate) {
        val today = LocalDate.now()
        val fmt = DateTimeFormatter.ofPattern("MMM dd", Locale.getDefault())
        when (uiState.selectedDate) {
            today -> "TODAY · ${uiState.selectedDate.format(fmt).uppercase()}"
            today.minusDays(1) -> "YESTERDAY · ${uiState.selectedDate.format(fmt).uppercase()}"
            else -> uiState.selectedDate.format(DateTimeFormatter.ofPattern("EEE · MMM dd", Locale.getDefault())).uppercase()
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("food_screen"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header Row
        item(key = "food_header") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "FUEL & MACROS",
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 1.2.sp
                        ),
                        color = Color.White
                    )
                    Text(
                        text = "${PreSavedFoods.items.size} PRE-SAVED OFFLINE FOODS",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                        color = TitanEmerald
                    )
                }

                Row(
                    modifier = Modifier
                        .heightIn(min = 44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(SurfaceDark)
                        .border(1.dp, CyberCyan.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                        .clickable { showTargetsDialog = true }
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                        .testTag("edit_macro_targets_button"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Tune,
                        contentDescription = stringResource(R.string.cd_macro_targets),
                        tint = CyberCyan,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "TARGETS",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = CyberCyan
                    )
                }
            }
        }

        // Date Switcher Bar
        item(key = "food_date_bar") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(SurfaceDark)
                    .border(1.dp, SurfaceLighter, RoundedCornerShape(14.dp))
                    .padding(horizontal = 6.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onPreviousDay()
                    },
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("food_prev_day_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                        contentDescription = stringResource(R.string.cd_prev_day),
                        tint = Color.White
                    )
                }

                Text(
                    text = dateLabel,
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.8.sp
                    ),
                    color = if (isToday) CyberCyan else Color.White,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(enabled = !isToday) { onJumpToday() }
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                )

                IconButton(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onNextDay()
                    },
                    enabled = !isToday,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("food_next_day_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = stringResource(R.string.cd_next_day),
                        tint = if (isToday) OnBackgroundMuted.copy(alpha = 0.35f) else Color.White
                    )
                }
            }
        }

        // Hero Daily Macro Power Card
        item(key = "food_macro_summary") {
            DailyMacroSummaryCard(uiState = uiState)
        }

        // Primary Add Food Button + Quick Staples Strip
        item(key = "food_quick_actions") {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        pickerMealId = suggestCurrentMealId(uiState.meals)
                        pickerPreselectedFood = null
                        editingEntry = null
                        showPicker = true
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("add_food_button"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = TitanEmerald)
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = stringResource(R.string.cd_add_food),
                        tint = Color.Black,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "LOG FOOD & CALCULATE MACROS",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = FontWeight.Black,
                            letterSpacing = 0.8.sp
                        ),
                        color = Color.Black
                    )
                }

                // Quick Gym Staples Row
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "QUICK GYM STAPLES",
                        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.9.sp),
                        color = OnBackgroundMuted
                    )
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(quickFoods, key = { it.id }) { food ->
                            val preview = food.calculateMacros(food.defaultQuantity)
                            Column(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(SurfaceDark)
                                    .border(1.dp, ElectricBlue.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                                    .clickable {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        pickerMealId = suggestCurrentMealId(uiState.meals)
                                        pickerPreselectedFood = food
                                        editingEntry = null
                                        showPicker = true
                                    }
                                    .padding(horizontal = 12.dp, vertical = 9.dp)
                                    .testTag("quick_food_${food.id}"),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = "+ ${food.name.substringBefore(" (")}",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = Color.White,
                                    maxLines = 1
                                )
                                Text(
                                    text = "${formatQty(food.defaultQuantity)}${food.unitLabel} · ${formatGram(preview.protein)} P · ${formatGram(preview.carbs)} C",
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                    color = CyberCyan
                                )
                            }
                        }
                    }
                }
            }
        }

        // Meals Section Header + Add Meal Button
        item(key = "meals_section_header") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "MEALS (${uiState.meals.size})",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Black,
                            letterSpacing = 0.9.sp
                        ),
                        color = Color.White
                    )
                    Text(
                        text = "Add custom meals or remove any meal slot",
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                        color = OnBackgroundMuted
                    )
                }

                Row(
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(ElectricBlue.copy(alpha = 0.18f))
                        .border(1.dp, ElectricBlue.copy(alpha = 0.65f), RoundedCornerShape(12.dp))
                        .clickable {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            showAddMealDialog = true
                        }
                        .padding(horizontal = 12.dp, vertical = 10.dp)
                        .testTag("add_meal_button"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = stringResource(R.string.cd_add_meal),
                        tint = CyberCyan,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "ADD MEAL",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black),
                        color = Color.White
                    )
                }
            }
        }

        // Customizable Meal Sections
        if (uiState.meals.isEmpty()) {
            item(key = "meals_empty_card") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(SurfaceDark)
                        .border(1.dp, SurfaceLighter, RoundedCornerShape(16.dp))
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Restaurant,
                        contentDescription = null,
                        tint = CyberCyan,
                        modifier = Modifier.size(28.dp)
                    )
                    Text(
                        text = "No meal slots configured",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = Color.White
                    )
                    Text(
                        text = "Create your own meal schedule or restore the standard 4 meals.",
                        style = MaterialTheme.typography.bodySmall,
                        color = OnBackgroundMuted
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = { showAddMealDialog = true },
                            colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue)
                        ) {
                            Text("ADD MEAL", fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(
                            onClick = onRestoreDefaultMeals,
                            modifier = Modifier.testTag("restore_default_meals_button")
                        ) {
                            Text("RESTORE DEFAULTS", color = CyberCyan, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        } else {
            items(uiState.meals, key = { "meal_${it.id}" }) { meal ->
                val mealLogs = uiState.logsByMealId[meal.id].orEmpty()
                MealSectionCard(
                    meal = meal,
                    entries = mealLogs,
                    onAddToMeal = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        pickerMealId = meal.id
                        pickerPreselectedFood = null
                        editingEntry = null
                        showPicker = true
                    },
                    onDeleteMeal = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        mealPendingDelete = meal
                    },
                    onEditEntry = { entry ->
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        editingEntry = entry
                        pickerPreselectedFood = null
                        showPicker = true
                    },
                    onDeleteEntry = { id ->
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onDeleteLog(id)
                    }
                )
            }

            // Quick bottom Add Another Meal CTA
            item(key = "add_another_meal_cta") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(SurfaceDark.copy(alpha = 0.7f))
                        .border(1.dp, CyberCyan.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
                        .clickable {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            showAddMealDialog = true
                        }
                        .padding(vertical = 12.dp, horizontal = 14.dp)
                        .testTag("add_another_meal_button"),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = stringResource(R.string.cd_add_meal),
                        tint = CyberCyan,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "ADD ANOTHER MEAL",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Black,
                            letterSpacing = 0.7.sp
                        ),
                        color = CyberCyan
                    )
                }
            }
        }

        // Archived / Previously Deleted Meals That Have Logs on This Selected Date
        val activeIds = uiState.meals.map { it.id }.toSet()
        val extraMealIds = uiState.logsByMealId.keys.filter { it !in activeIds }
        if (extraMealIds.isNotEmpty()) {
            items(extraMealIds, key = { "archived_meal_$it" }) { archivedId ->
                val entries = uiState.logsByMealId[archivedId].orEmpty()
                if (entries.isNotEmpty()) {
                    val label = MealDefaults.resolveLabel(archivedId, uiState.meals, uiState.mealNameHistory)
                    MealSectionCard(
                        meal = MealSlot(id = archivedId, name = "$label (Archived)"),
                        entries = entries,
                        onAddToMeal = null,
                        onDeleteMeal = null,
                        onEditEntry = { entry ->
                            editingEntry = entry
                            pickerPreselectedFood = null
                            showPicker = true
                        },
                        onDeleteEntry = { id ->
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onDeleteLog(id)
                        }
                    )
                }
            }
        }

        // Separate Food Macro Dashboard & Daily Food Intake Data Section
        item(key = "food_macro_dashboard") {
            FoodMacroDashboardSection(
                uiState = uiState,
                onSelectDate = onSelectDate
            )
        }

        item(key = "food_bottom_spacer") { Spacer(modifier = Modifier.height(14.dp)) }
    }

    if (showPicker) {
        FoodPickerSheetDialog(
            meals = uiState.meals,
            mealNameHistory = uiState.mealNameHistory,
            initialMealId = pickerMealId,
            preselectedFood = pickerPreselectedFood,
            editingEntry = editingEntry,
            onDismiss = {
                showPicker = false
                pickerPreselectedFood = null
                editingEntry = null
            },
            onConfirmPreSaved = { food, qty, mealId ->
                onLogPreSavedFood(food, qty, mealId)
                showPicker = false
                pickerPreselectedFood = null
            },
            onConfirmCustom = { name, qty, unit, p, c, f, mealId ->
                onLogCustomFood(name, qty, unit, p, c, f, mealId)
                showPicker = false
            },
            onConfirmEdit = { entry, newQty, newMealId ->
                onUpdateEntry(entry, newQty, newMealId)
                showPicker = false
                editingEntry = null
            }
        )
    }

    if (showTargetsDialog) {
        MacroTargetsDialog(
            currentTargets = uiState.targets,
            onDismiss = { showTargetsDialog = false },
            onSave = { p, c, f ->
                onUpdateTargets(p, c, f)
                showTargetsDialog = false
            }
        )
    }

    if (showAddMealDialog) {
        AddMealDialog(
            onDismiss = { showAddMealDialog = false },
            onConfirm = { name ->
                onAddMeal(name)
                showAddMealDialog = false
            }
        )
    }

    mealPendingDelete?.let { targetMeal ->
        val itemsCount = uiState.logsByMealId[targetMeal.id]?.size ?: 0
        AlertDialog(
            onDismissRequest = { mealPendingDelete = null },
            containerColor = SurfaceDark,
            title = {
                Text(
                    text = "DELETE ${targetMeal.name.uppercase()}?",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                    color = Color.White
                )
            },
            text = {
                Text(
                    text = if (itemsCount > 0) {
                        "This removes the \"${targetMeal.name}\" meal slot and clears its $itemsCount logged food item(s) for this day."
                    } else {
                        "Remove \"${targetMeal.name}\" from your meal list? You can always add a new meal anytime."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = OnBackgroundMuted
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onDeleteMeal(targetMeal.id)
                        mealPendingDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = NeonRed),
                    modifier = Modifier.testTag("confirm_delete_meal_button")
                ) {
                    Text("DELETE", fontWeight = FontWeight.Black, color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { mealPendingDelete = null }) {
                    Text("CANCEL", color = OnBackgroundMuted)
                }
            }
        )
    }
}

@Composable
private fun DailyMacroSummaryCard(uiState: DailyFoodUiState) {
    val targetKcal = uiState.targets.calories.coerceAtLeast(1f)
    val remainingKcal = (targetKcal - uiState.totalCalories).toInt()
    val kcalProgress by animateFloatAsState(
        targetValue = (uiState.totalCalories / targetKcal).coerceIn(0f, 1f),
        animationSpec = tween(260),
        label = "kcal_progress"
    )

    val pKcal = uiState.totalProtein * 4f
    val cKcal = uiState.totalCarbs * 4f
    val fKcal = uiState.totalFat * 9f
    val macroTotalKcal = (pKcal + cKcal + fKcal).coerceAtLeast(1f)

    RgbNeonCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("daily_macro_summary_card"),
        cornerRadius = 18.dp,
        borderWidth = 1.8.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        listOf(
                            NeonRed.copy(alpha = 0.12f),
                            SurfaceDark,
                            RoyalBlue.copy(alpha = 0.16f)
                        )
                    )
                )
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Calories Header Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Column {
                    Text(
                        text = "DAILY ENERGY",
                        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.sp),
                        color = OnBackgroundMuted
                    )
                    Row(
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Text(
                            text = "${uiState.totalCalories.toInt()}",
                            style = MaterialTheme.typography.headlineLarge.copy(
                                fontSize = 30.sp,
                                fontWeight = FontWeight.Black
                            ),
                            color = Color.White
                        )
                        Text(
                            text = "/ ${targetKcal.toInt()} kcal",
                            style = MaterialTheme.typography.bodyMedium,
                            color = OnBackgroundMuted,
                            modifier = Modifier.padding(bottom = 4.dp)
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(
                            if (remainingKcal >= 0) TitanEmerald.copy(alpha = 0.15f)
                            else NeonRed.copy(alpha = 0.18f)
                        )
                        .border(
                            width = 1.dp,
                            color = if (remainingKcal >= 0) TitanEmerald.copy(alpha = 0.5f)
                            else NeonRed.copy(alpha = 0.6f),
                            shape = RoundedCornerShape(10.dp)
                        )
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                ) {
                    Text(
                        text = if (remainingKcal >= 0) "$remainingKcal kcal left" else "${-remainingKcal} kcal over",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = if (remainingKcal >= 0) TitanEmerald else NeonRed
                    )
                }
            }

            // Overall Calorie Progress Bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(BackgroundDark)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(kcalProgress)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(6.dp))
                        .background(
                            Brush.horizontalGradient(listOf(ElectricBlue, CyberCyan, TitanEmerald))
                        )
                )
            }

            // Protein, Carbs, Fat Progress Bars
            MacroProgressRow(
                label = "PROTEIN",
                consumed = uiState.totalProtein,
                target = uiState.targets.proteinGrams,
                accent = CyberCyan
            )
            MacroProgressRow(
                label = "CARBS",
                consumed = uiState.totalCarbs,
                target = uiState.targets.carbsGrams,
                accent = ApexGold
            )
            MacroProgressRow(
                label = "FAT",
                consumed = uiState.totalFat,
                target = uiState.targets.fatGrams,
                accent = NeonRed
            )

            // Calorie Split Ratio Strip
            if (uiState.totalCalories > 0f) {
                val pPct = ((pKcal / macroTotalKcal) * 100).toInt()
                val cPct = ((cKcal / macroTotalKcal) * 100).toInt()
                val fPct = (100 - pPct - cPct).coerceAtLeast(0)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(BackgroundDark.copy(alpha = 0.7f))
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "MACRO SPLIT",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                        color = OnBackgroundMuted
                    )
                    Text(
                        text = "P $pPct% · C $cPct% · F $fPct%",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = Color.White
                    )
                }
            }
        }
    }
}

@Composable
private fun MacroProgressRow(
    label: String,
    consumed: Float,
    target: Float,
    accent: Color
) {
    val safeTarget = target.coerceAtLeast(1f)
    val ratio by animateFloatAsState(
        targetValue = (consumed / safeTarget).coerceIn(0f, 1f),
        animationSpec = tween(240),
        label = "macro_$label"
    )
    val pct = ((consumed / safeTarget) * 100f).toInt()
    val remaining = (safeTarget - consumed).toInt()

    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(accent)
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = Color.White
                )
                Text(
                    text = "$pct%",
                    style = MaterialTheme.typography.labelSmall,
                    color = accent
                )
            }

            Text(
                text = "${formatGram(consumed)} / ${target.toInt()}g" +
                    if (remaining > 0) " (${remaining}g left)" else " (Goal hit!)",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = if (remaining <= 0) TitanEmerald else OnBackgroundMuted
            )
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(BackgroundDark)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(ratio)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(4.dp))
                    .background(accent)
            )
        }
    }
}

@Composable
private fun MealSectionCard(
    meal: MealSlot,
    entries: List<FoodLogEntry>,
    onAddToMeal: (() -> Unit)?,
    onDeleteMeal: (() -> Unit)?,
    onEditEntry: (FoodLogEntry) -> Unit,
    onDeleteEntry: (Long) -> Unit
) {
    val mealProtein = entries.sumOf { it.proteinGrams.toDouble() }.toFloat()
    val mealCarbs = entries.sumOf { it.carbsGrams.toDouble() }.toFloat()
    val mealCalories = entries.sumOf { it.calories.toDouble() }.toFloat()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(SurfaceDark)
            .border(1.dp, SurfaceLighter, RoundedCornerShape(16.dp))
            .padding(14.dp)
            .testTag("meal_section_${meal.id.lowercase()}"),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = meal.name.uppercase(),
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Black,
                        letterSpacing = 0.8.sp
                    ),
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = if (entries.isEmpty()) {
                        "No items logged yet"
                    } else {
                        "${mealCalories.toInt()} kcal · ${formatGram(mealProtein)} P · ${formatGram(mealCarbs)} C"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = if (entries.isEmpty()) OnBackgroundMuted else CyberCyan
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (onDeleteMeal != null) {
                    IconButton(
                        onClick = onDeleteMeal,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(NeonRed.copy(alpha = 0.10f))
                            .border(1.dp, NeonRed.copy(alpha = 0.35f), CircleShape)
                            .testTag("delete_meal_${meal.id.lowercase()}")
                    ) {
                        Icon(
                            imageVector = Icons.Default.DeleteOutline,
                            contentDescription = stringResource(R.string.cd_delete_meal),
                            tint = NeonRed.copy(alpha = 0.9f),
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }

                if (onAddToMeal != null) {
                    IconButton(
                        onClick = onAddToMeal,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(ElectricBlue.copy(alpha = 0.16f))
                            .border(1.dp, ElectricBlue.copy(alpha = 0.55f), CircleShape)
                            .testTag("add_meal_${meal.id.lowercase()}")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = stringResource(R.string.cd_add_food),
                            tint = CyberCyan,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }

        if (entries.isNotEmpty()) {
            entries.forEach { entry ->
                LoggedFoodRow(
                    entry = entry,
                    onClick = { onEditEntry(entry) },
                    onDelete = { onDeleteEntry(entry.id) }
                )
            }
        }
    }
}

@Composable
private fun AddMealDialog(
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var mealName by remember { mutableStateOf("") }
    val suggestions = remember {
        listOf("Pre-Workout", "Post-Workout", "Mid-Morning", "Evening Snack", "Late Night", "Brunch")
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SurfaceDark,
        title = {
            Text(
                text = "ADD NEW MEAL",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Black,
                    letterSpacing = 0.8.sp
                ),
                color = Color.White
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("add_meal_dialog"),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Name your meal slot (e.g. Pre-Workout, Meal 5, Late Night).",
                    style = MaterialTheme.typography.bodySmall,
                    color = OnBackgroundMuted
                )

                OutlinedTextField(
                    value = mealName,
                    onValueChange = { mealName = it.take(28) },
                    label = { Text("Meal Name") },
                    placeholder = { Text("e.g. Post-Workout Shake") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CyberCyan,
                        unfocusedBorderColor = SurfaceLighter,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedContainerColor = BackgroundDark,
                        unfocusedContainerColor = BackgroundDark
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("add_meal_name_input")
                )

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "QUICK IDEAS",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                        color = CyberCyan
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(suggestions) { idea ->
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(BackgroundDark)
                                    .border(1.dp, ElectricBlue.copy(alpha = 0.45f), RoundedCornerShape(8.dp))
                                    .clickable { mealName = idea }
                                    .padding(horizontal = 10.dp, vertical = 7.dp)
                            ) {
                                Text(
                                    text = idea,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(mealName.trim()) },
                enabled = mealName.trim().isNotEmpty(),
                colors = ButtonDefaults.buttonColors(containerColor = TitanEmerald),
                modifier = Modifier.testTag("confirm_add_meal_button")
            ) {
                Text("ADD MEAL", fontWeight = FontWeight.Black, color = Color.Black)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("CANCEL", color = OnBackgroundMuted)
            }
        }
    )
}

@Composable
private fun LoggedFoodRow(
    entry: FoodLogEntry,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(BackgroundDark.copy(alpha = 0.72f))
            .border(1.dp, SurfaceLighter.copy(alpha = 0.8f), RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(start = 12.dp, end = 4.dp, top = 8.dp, bottom = 8.dp)
            .testTag("food_log_item_${entry.id}"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = entry.foodName,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )
                Text(
                    text = "${formatQty(entry.quantity)} ${entry.unitLabel}",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = ApexGold
                )
            }
            Text(
                text = "${formatGram(entry.proteinGrams)} P · ${formatGram(entry.carbsGrams)} C · ${formatGram(entry.fatGrams)} F · ${entry.calories.toInt()} kcal",
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.5.sp),
                color = OnBackgroundMuted
            )
        }

        IconButton(
            onClick = onDelete,
            modifier = Modifier
                .size(48.dp)
                .testTag("delete_food_log_${entry.id}")
        ) {
            Icon(
                imageVector = Icons.Default.DeleteOutline,
                contentDescription = stringResource(R.string.cd_delete_food_log),
                tint = NeonRed.copy(alpha = 0.85f),
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

private fun suggestCurrentMealId(meals: List<MealSlot>): String {
    if (meals.isEmpty()) return MealDefaults.BREAKFAST_ID
    val preferred = when (java.time.LocalTime.now().hour) {
        in 5..10 -> MealDefaults.BREAKFAST_ID
        in 11..15 -> MealDefaults.LUNCH_ID
        in 16..18 -> MealDefaults.SNACK_ID
        else -> MealDefaults.DINNER_ID
    }
    return meals.firstOrNull { it.id == preferred }?.id ?: meals.first().id
}
