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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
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
import com.example.data.MealType
import com.example.data.PreSavedFoods
import com.example.ui.DailyFoodUiState
import com.example.ui.DailyMacroDayPoint
import com.example.ui.components.RgbNeonCard
import com.example.ui.theme.BackgroundDark
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.NeonRed
import com.example.ui.theme.OnBackgroundMuted
import com.example.ui.theme.SaiyanGold
import com.example.ui.theme.ShenronEmerald
import com.example.ui.theme.SurfaceDark
import com.example.ui.theme.SurfaceLighter
import com.example.ui.theme.VegetaRoyalBlue
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun FoodScreen(
    uiState: DailyFoodUiState,
    onPreviousDay: () -> Unit,
    onNextDay: () -> Unit,
    onJumpToday: () -> Unit,
    onLogPreSavedFood: (FoodCatalogItem, Float, MealType) -> Unit,
    onLogCustomFood: (String, Float, String, Float, Float, Float, MealType) -> Unit,
    onUpdateEntry: (FoodLogEntry, Float, MealType) -> Unit,
    onDeleteLog: (Long) -> Unit,
    onUpdateTargets: (Float, Float, Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    var showPicker by remember { mutableStateOf(false) }
    var pickerMealType by remember { mutableStateOf(MealType.BREAKFAST) }
    var pickerPreselectedFood by remember { mutableStateOf<FoodCatalogItem?>(null) }
    var editingEntry by remember { mutableStateOf<FoodLogEntry?>(null) }
    var showTargetsDialog by remember { mutableStateOf(false) }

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
                        color = ShenronEmerald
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
                        pickerMealType = suggestCurrentMeal()
                        pickerPreselectedFood = null
                        editingEntry = null
                        showPicker = true
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("add_food_button"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = ShenronEmerald)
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
                                        pickerMealType = suggestCurrentMeal()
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

        // Meal Sections
        items(MealType.entries, key = { "meal_${it.name}" }) { meal ->
            val mealLogs = uiState.logsByMeal[meal].orEmpty()
            MealSectionCard(
                mealType = meal,
                entries = mealLogs,
                onAddToMeal = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    pickerMealType = meal
                    pickerPreselectedFood = null
                    editingEntry = null
                    showPicker = true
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

        // 7-Day Protein Consistency Mini Chart
        item(key = "food_weekly_protein") {
            WeeklyProteinConsistencyCard(
                points = uiState.weeklyPoints,
                targetProtein = uiState.targets.proteinGrams
            )
        }

        item(key = "food_bottom_spacer") { Spacer(modifier = Modifier.height(14.dp)) }
    }

    if (showPicker) {
        FoodPickerSheetDialog(
            initialMealType = pickerMealType,
            preselectedFood = pickerPreselectedFood,
            editingEntry = editingEntry,
            onDismiss = {
                showPicker = false
                pickerPreselectedFood = null
                editingEntry = null
            },
            onConfirmPreSaved = { food, qty, meal ->
                onLogPreSavedFood(food, qty, meal)
                showPicker = false
                pickerPreselectedFood = null
            },
            onConfirmCustom = { name, qty, unit, p, c, f, meal ->
                onLogCustomFood(name, qty, unit, p, c, f, meal)
                showPicker = false
            },
            onConfirmEdit = { entry, newQty, newMeal ->
                onUpdateEntry(entry, newQty, newMeal)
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
                            VegetaRoyalBlue.copy(alpha = 0.16f)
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
                            if (remainingKcal >= 0) ShenronEmerald.copy(alpha = 0.15f)
                            else NeonRed.copy(alpha = 0.18f)
                        )
                        .border(
                            width = 1.dp,
                            color = if (remainingKcal >= 0) ShenronEmerald.copy(alpha = 0.5f)
                            else NeonRed.copy(alpha = 0.6f),
                            shape = RoundedCornerShape(10.dp)
                        )
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                ) {
                    Text(
                        text = if (remainingKcal >= 0) "$remainingKcal kcal left" else "${-remainingKcal} kcal over",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = if (remainingKcal >= 0) ShenronEmerald else NeonRed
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
                            Brush.horizontalGradient(listOf(ElectricBlue, CyberCyan, ShenronEmerald))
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
                accent = SaiyanGold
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
                color = if (remaining <= 0) ShenronEmerald else OnBackgroundMuted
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
    mealType: MealType,
    entries: List<FoodLogEntry>,
    onAddToMeal: () -> Unit,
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
            .testTag("meal_section_${mealType.name.lowercase()}"),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = mealType.label.uppercase(),
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Black,
                        letterSpacing = 0.8.sp
                    ),
                    color = Color.White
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

            IconButton(
                onClick = onAddToMeal,
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(ElectricBlue.copy(alpha = 0.16f))
                    .border(1.dp, ElectricBlue.copy(alpha = 0.55f), CircleShape)
                    .testTag("add_meal_${mealType.name.lowercase()}")
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = stringResource(R.string.cd_add_food),
                    tint = CyberCyan,
                    modifier = Modifier.size(20.dp)
                )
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
                    color = SaiyanGold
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
                .size(44.dp)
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

@Composable
private fun WeeklyProteinConsistencyCard(
    points: List<DailyMacroDayPoint>,
    targetProtein: Float
) {
    if (points.isEmpty()) return

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(SurfaceDark)
            .border(1.dp, SurfaceLighter, RoundedCornerShape(16.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Restaurant,
                    contentDescription = null,
                    tint = CyberCyan,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = "7-DAY PROTEIN INTAKE",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = Color.White
                )
            }
            Text(
                text = "GOAL ${targetProtein.toInt()}g",
                style = MaterialTheme.typography.labelSmall,
                color = CyberCyan
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(92.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.Bottom
        ) {
            points.forEach { pt ->
                val barHeightFraction = pt.proteinRatio.coerceIn(0.04f, 1f)
                val hitGoal = pt.proteinGrams >= targetProtein
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Bottom
                ) {
                    Text(
                        text = if (pt.proteinGrams > 0f) "${pt.proteinGrams.toInt()}g" else "–",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                        color = if (hitGoal) ShenronEmerald else OnBackgroundMuted,
                        maxLines = 1
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp),
                        contentAlignment = Alignment.BottomCenter
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(0.68f)
                                .fillMaxHeight(if (pt.proteinGrams > 0f) barHeightFraction else 0.08f)
                                .clip(RoundedCornerShape(topStart = 5.dp, topEnd = 5.dp))
                                .background(
                                    when {
                                        pt.proteinGrams <= 0f -> SurfaceLighter
                                        hitGoal -> ShenronEmerald
                                        else -> CyberCyan
                                    }
                                )
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = pt.dayShort,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                        color = Color.White
                    )
                }
            }
        }
    }
}

private fun suggestCurrentMeal(): MealType {
    val hour = java.time.LocalTime.now().hour
    return when (hour) {
        in 5..10 -> MealType.BREAKFAST
        in 11..15 -> MealType.LUNCH
        in 16..18 -> MealType.SNACK
        else -> MealType.DINNER
    }
}
