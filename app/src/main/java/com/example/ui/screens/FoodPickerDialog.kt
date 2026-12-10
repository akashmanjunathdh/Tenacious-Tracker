package com.example.ui.screens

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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.data.FoodCatalogItem
import com.example.data.FoodCategory
import com.example.data.FoodLogEntry
import com.example.data.MealDefaults
import com.example.data.MealSlot
import com.example.data.PreSavedFoods
import com.example.ui.MacroTargets
import com.example.ui.components.RgbNeonCard
import com.example.ui.theme.ApexGold
import com.example.ui.theme.BackgroundDark
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.NeonRed
import com.example.ui.theme.OnBackgroundMuted
import com.example.ui.theme.SurfaceDark
import com.example.ui.theme.SurfaceLighter
import com.example.ui.theme.TitanEmerald
import java.util.Locale

@Composable
fun FoodPickerSheetDialog(
    meals: List<MealSlot>,
    mealNameHistory: Map<String, String>,
    initialMealId: String,
    preselectedFood: FoodCatalogItem? = null,
    editingEntry: FoodLogEntry? = null,
    onDismiss: () -> Unit,
    onConfirmPreSaved: (FoodCatalogItem, Float, String) -> Unit,
    onConfirmCustom: (String, Float, String, Float, Float, Float, String) -> Unit,
    onConfirmEdit: (FoodLogEntry, Float, String) -> Unit
) {
    val haptic = LocalHapticFeedback.current
    var isCustomTab by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf(FoodCategory.ALL) }
    val selectableMeals = remember(meals, editingEntry, mealNameHistory) {
        val base = meals.ifEmpty { MealDefaults.defaultSlots }
        val entryMealId = editingEntry?.mealType
        if (entryMealId != null && base.none { it.id == entryMealId }) {
            listOf(
                MealSlot(
                    id = entryMealId,
                    name = MealDefaults.resolveLabel(entryMealId, base, mealNameHistory)
                )
            ) + base
        } else {
            base
        }
    }
    var selectedMealId by remember {
        mutableStateOf(
            editingEntry?.mealType
                ?: initialMealId.takeIf { id -> selectableMeals.any { it.id == id } }
                ?: selectableMeals.first().id
        )
    }
    var chosenFood by remember { mutableStateOf(preselectedFood) }

    val filteredFoods = remember(searchQuery, selectedCategory) {
        PreSavedFoods.search(searchQuery, selectedCategory)
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(BackgroundDark)
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
                .testTag("food_picker_dialog")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Header Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        if (chosenFood != null && preselectedFood == null && editingEntry == null) {
                            IconButton(
                                onClick = { chosenFood = null },
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(SurfaceLighter)
                                    .testTag("food_picker_back")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = stringResource(R.string.cd_close_food_picker),
                                    tint = Color.White
                                )
                            }
                        }
                        Column {
                            Text(
                                text = when {
                                    editingEntry != null -> "EDIT QUANTITY"
                                    chosenFood != null -> "SET QUANTITY"
                                    isCustomTab -> "CUSTOM FOOD"
                                    else -> "LOG FOOD ITEM"
                                },
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Black,
                                    letterSpacing = 1.sp
                                ),
                                color = Color.White
                            )
                            Text(
                                text = when {
                                    editingEntry != null -> editingEntry.foodName
                                    chosenFood != null -> "Adjust quantity to auto-calculate macros"
                                    else -> "${PreSavedFoods.items.size} pre-saved offline basic foods"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = CyberCyan,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(SurfaceLighter)
                            .testTag("close_food_picker_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = stringResource(R.string.cd_close_food_picker),
                            tint = Color.White
                        )
                    }
                }

                when {
                    editingEntry != null -> {
                        EditEntryQuantityPanel(
                            entry = editingEntry,
                            meals = selectableMeals,
                            selectedMealId = selectedMealId,
                            onSelectMeal = { selectedMealId = it },
                            onSave = { qty ->
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                onConfirmEdit(editingEntry, qty, selectedMealId)
                            }
                        )
                    }

                    chosenFood != null -> {
                        val activeFood = chosenFood!!
                        QuantityCalculatorPanel(
                            food = activeFood,
                            meals = selectableMeals,
                            selectedMealId = selectedMealId,
                            onSelectMeal = { selectedMealId = it },
                            onConfirm = { qty ->
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                onConfirmPreSaved(activeFood, qty, selectedMealId)
                            }
                        )
                    }

                    else -> {
                        // Mode Switcher: Pre-Saved Catalog vs Custom Food
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(SurfaceDark)
                                .border(1.dp, SurfaceLighter, RoundedCornerShape(12.dp))
                                .padding(4.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            ModeTogglePill(
                                label = "PRE-SAVED (${PreSavedFoods.items.size})",
                                isSelected = !isCustomTab,
                                accent = CyberCyan,
                                onClick = { isCustomTab = false },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("food_mode_presaved")
                            )
                            ModeTogglePill(
                                label = "+ CUSTOM FOOD",
                                isSelected = isCustomTab,
                                accent = ApexGold,
                                onClick = { isCustomTab = true },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("food_mode_custom")
                            )
                        }

                        if (isCustomTab) {
                            CustomFoodEntryForm(
                                meals = selectableMeals,
                                selectedMealId = selectedMealId,
                                onSelectMeal = { selectedMealId = it },
                                onConfirm = { name, qty, unit, p, c, f ->
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    onConfirmCustom(name, qty, unit, p, c, f, selectedMealId)
                                }
                            )
                        } else {
                            // Search Field
                            OutlinedTextField(
                                value = searchQuery,
                                onValueChange = { searchQuery = it },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("food_search_input"),
                                placeholder = {
                                    Text(
                                        text = "Search soya, rice, egg, milk, whey, roti...",
                                        color = OnBackgroundMuted
                                    )
                                },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Default.Search,
                                        contentDescription = null,
                                        tint = CyberCyan
                                    )
                                },
                                trailingIcon = {
                                    if (searchQuery.isNotEmpty()) {
                                        IconButton(onClick = { searchQuery = "" }) {
                                            Icon(
                                                imageVector = Icons.Default.Close,
                                                contentDescription = stringResource(R.string.cd_clear_search),
                                                tint = OnBackgroundMuted
                                            )
                                        }
                                    }
                                },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = CyberCyan,
                                    unfocusedBorderColor = SurfaceLighter,
                                    focusedTextColor = Color.White,
                                    unfocusedTextColor = Color.White,
                                    focusedContainerColor = SurfaceDark,
                                    unfocusedContainerColor = SurfaceDark
                                )
                            )

                            // Category Filter Chips
                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                contentPadding = PaddingValues(vertical = 2.dp)
                            ) {
                                items(FoodCategory.entries, key = { it.name }) { cat ->
                                    val active = cat == selectedCategory
                                    Box(
                                        modifier = Modifier
                                            .heightIn(min = 38.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(
                                                if (active) ElectricBlue.copy(alpha = 0.22f)
                                                else SurfaceDark
                                            )
                                            .border(
                                                width = if (active) 1.2.dp else 1.dp,
                                                color = if (active) ElectricBlue else SurfaceLighter,
                                                shape = RoundedCornerShape(10.dp)
                                            )
                                            .clickable { selectedCategory = cat }
                                            .padding(horizontal = 12.dp, vertical = 8.dp)
                                            .testTag("food_cat_${cat.name.lowercase()}"),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = cat.label,
                                            style = MaterialTheme.typography.labelMedium.copy(
                                                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium
                                            ),
                                            color = if (active) Color.White else OnBackgroundMuted
                                        )
                                    }
                                }
                            }

                            // Filtered Pre-Saved Foods List
                            if (filteredFoods.isEmpty()) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .weight(1f),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Text(
                                            text = "No matching pre-saved food",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = Color.White
                                        )
                                        Text(
                                            text = "Try a simpler word or add it under + Custom Food",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = OnBackgroundMuted
                                        )
                                        Button(
                                            onClick = { isCustomTab = true },
                                            colors = ButtonDefaults.buttonColors(containerColor = ApexGold)
                                        ) {
                                            Text("ADD CUSTOM FOOD", color = Color.Black, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            } else {
                                LazyColumn(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .weight(1f)
                                        .testTag("food_catalog_list"),
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                    contentPadding = PaddingValues(bottom = 16.dp)
                                ) {
                                    items(filteredFoods, key = { it.id }) { item ->
                                        FoodCatalogRow(
                                            item = item,
                                            onSelect = {
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                chosenFood = item
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FoodCatalogRow(
    item: FoodCatalogItem,
    onSelect: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(SurfaceDark)
            .border(1.dp, SurfaceLighter, RoundedCornerShape(14.dp))
            .clickable(onClick = onSelect)
            .padding(horizontal = 14.dp, vertical = 12.dp)
            .testTag("catalog_food_${item.id}"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Text(
                text = item.name,
                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "Per ${item.formatBaseLabel()} · ${formatGram(item.proteinPerBase)}P · ${formatGram(item.carbsPerBase)}C · ${formatGram(item.fatPerBase)}F",
                style = MaterialTheme.typography.bodySmall,
                color = OnBackgroundMuted
            )
        }

        Column(
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(2.dp),
            modifier = Modifier.padding(start = 10.dp)
        ) {
            Text(
                text = "${item.caloriesPerBase.toInt()} kcal",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = ApexGold
            )
            Text(
                text = "${formatGram(item.proteinPerBase)} PRO",
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                color = CyberCyan
            )
        }
    }
}

@Composable
private fun QuantityCalculatorPanel(
    food: FoodCatalogItem,
    meals: List<MealSlot>,
    selectedMealId: String,
    onSelectMeal: (String) -> Unit,
    onConfirm: (Float) -> Unit
) {
    val selectedMealLabel = remember(meals, selectedMealId) {
        MealDefaults.resolveShortLabel(selectedMealId, meals, emptyMap())
    }
    var quantityText by remember(food.id) { mutableStateOf(formatQty(food.defaultQuantity)) }
    val parsedQty = quantityText.toFloatOrNull()?.coerceAtLeast(0f) ?: 0f
    val calculated = remember(food.id, parsedQty) { food.calculateMacros(parsedQty) }
    val stepDelta = remember(food.id) {
        if (food.baseAmount >= 100f) 25f else 0.5f
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        RgbNeonCard(
            modifier = Modifier.fillMaxWidth(),
            cornerRadius = 16.dp,
            borderWidth = 1.5.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(SurfaceDark)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = food.name,
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black),
                    color = Color.White
                )
                Text(
                    text = "Reference (${food.formatBaseLabel()}): ${formatGram(food.proteinPerBase)} Protein · ${formatGram(food.carbsPerBase)} Carbs · ${formatGram(food.fatPerBase)} Fat · ${food.caloriesPerBase.toInt()} kcal",
                    style = MaterialTheme.typography.bodySmall,
                    color = OnBackgroundMuted
                )

                // Live Calculated Macro Strip
                LiveMacroReadoutRow(
                    protein = calculated.protein,
                    carbs = calculated.carbs,
                    fat = calculated.fat,
                    calories = calculated.calories
                )
            }
        }

        // Meal Selector
        MealSlotSelectorRow(
            meals = meals,
            selectedMealId = selectedMealId,
            onSelectMeal = onSelectMeal
        )

        // Quantity Input + Stepper Controls
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "ENTER QUANTITY (${food.unitLabel.uppercase()})",
                style = MaterialTheme.typography.labelMedium,
                color = CyberCyan
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                IconButton(
                    onClick = {
                        val next = (parsedQty - stepDelta).coerceAtLeast(if (food.baseAmount >= 100f) 5f else 0.5f)
                        quantityText = formatQty(next)
                    },
                    modifier = Modifier
                        .size(50.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(SurfaceLighter)
                        .testTag("qty_decrease_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Remove,
                        contentDescription = stringResource(R.string.cd_decrease_qty),
                        tint = Color.White
                    )
                }

                OutlinedTextField(
                    value = quantityText,
                    onValueChange = { input ->
                        if (input.isEmpty() || input.matches(Regex("^\\d*\\.?\\d{0,2}$"))) {
                            quantityText = input
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("food_quantity_input"),
                    singleLine = true,
                    suffix = { Text(food.unitLabel, color = CyberCyan, fontWeight = FontWeight.Bold) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CyberCyan,
                        unfocusedBorderColor = SurfaceLighter,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedContainerColor = SurfaceDark,
                        unfocusedContainerColor = SurfaceDark
                    )
                )

                IconButton(
                    onClick = {
                        quantityText = formatQty(parsedQty + stepDelta)
                    },
                    modifier = Modifier
                        .size(50.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(SurfaceLighter)
                        .testTag("qty_increase_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = stringResource(R.string.cd_increase_qty),
                        tint = Color.White
                    )
                }
            }

            // Quick Quantity Pills
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                food.quickSteps.forEach { step ->
                    val isSelected = kotlin.math.abs(parsedQty - step) < 0.01f
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 42.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                if (isSelected) ElectricBlue.copy(alpha = 0.25f)
                                else SurfaceDark
                            )
                            .border(
                                width = if (isSelected) 1.4.dp else 1.dp,
                                color = if (isSelected) ElectricBlue else SurfaceLighter,
                                shape = RoundedCornerShape(10.dp)
                            )
                            .clickable { quantityText = formatQty(step) },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "${formatQty(step)} ${food.unitLabel}",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = if (isSelected) Color.White else OnBackgroundMuted,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        Button(
            onClick = { onConfirm(parsedQty) },
            enabled = parsedQty > 0f,
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .testTag("confirm_add_food_button"),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = TitanEmerald,
                disabledContainerColor = SurfaceLighter
            )
        ) {
            Text(
                text = "ADD TO ${selectedMealLabel.uppercase()} (${calculated.calories.toInt()} KCAL)",
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = FontWeight.Black,
                    letterSpacing = 0.8.sp
                ),
                color = if (parsedQty > 0f) Color.Black else OnBackgroundMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun EditEntryQuantityPanel(
    entry: FoodLogEntry,
    meals: List<MealSlot>,
    selectedMealId: String,
    onSelectMeal: (String) -> Unit,
    onSave: (Float) -> Unit
) {
    val catalogFood = remember(entry.foodId) { PreSavedFoods.findById(entry.foodId) }
    var quantityText by remember(entry.id) { mutableStateOf(formatQty(entry.quantity)) }
    val parsedQty = quantityText.toFloatOrNull()?.coerceAtLeast(0f) ?: 0f

    val previewProtein: Float
    val previewCarbs: Float
    val previewFat: Float
    val previewCalories: Float
    if (catalogFood != null) {
        val calc = catalogFood.calculateMacros(parsedQty)
        previewProtein = calc.protein
        previewCarbs = calc.carbs
        previewFat = calc.fat
        previewCalories = calc.calories
    } else {
        val ratio = if (entry.quantity > 0f) parsedQty / entry.quantity else 1f
        previewProtein = entry.proteinGrams * ratio
        previewCarbs = entry.carbsGrams * ratio
        previewFat = entry.fatGrams * ratio
        previewCalories = entry.calories * ratio
    }

    val stepDelta = if (entry.unitLabel == "g" || entry.unitLabel == "ml") 25f else 0.5f

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        RgbNeonCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 16.dp, borderWidth = 1.5.dp) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(SurfaceDark)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = entry.foodName,
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black),
                    color = Color.White
                )
                LiveMacroReadoutRow(
                    protein = previewProtein,
                    carbs = previewCarbs,
                    fat = previewFat,
                    calories = previewCalories
                )
            }
        }

        MealSlotSelectorRow(
            meals = meals,
            selectedMealId = selectedMealId,
            onSelectMeal = onSelectMeal
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            IconButton(
                onClick = {
                    val next = (parsedQty - stepDelta).coerceAtLeast(0.5f)
                    quantityText = formatQty(next)
                },
                modifier = Modifier
                    .size(50.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(SurfaceLighter)
            ) {
                Icon(Icons.Default.Remove, contentDescription = stringResource(R.string.cd_decrease_qty), tint = Color.White)
            }
            OutlinedTextField(
                value = quantityText,
                onValueChange = { input ->
                    if (input.isEmpty() || input.matches(Regex("^\\d*\\.?\\d{0,2}$"))) {
                        quantityText = input
                    }
                },
                modifier = Modifier.weight(1f),
                singleLine = true,
                suffix = { Text(entry.unitLabel, color = CyberCyan, fontWeight = FontWeight.Bold) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = CyberCyan,
                    unfocusedBorderColor = SurfaceLighter,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedContainerColor = SurfaceDark,
                    unfocusedContainerColor = SurfaceDark
                )
            )
            IconButton(
                onClick = { quantityText = formatQty(parsedQty + stepDelta) },
                modifier = Modifier
                    .size(50.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(SurfaceLighter)
            ) {
                Icon(Icons.Default.Add, contentDescription = stringResource(R.string.cd_increase_qty), tint = Color.White)
            }
        }

        Button(
            onClick = { onSave(parsedQty) },
            enabled = parsedQty > 0f,
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .testTag("save_edited_food_button"),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue)
        ) {
            Text(
                text = "UPDATE ENTRY",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Black),
                color = Color.White
            )
        }
    }
}

@Composable
private fun CustomFoodEntryForm(
    meals: List<MealSlot>,
    selectedMealId: String,
    onSelectMeal: (String) -> Unit,
    onConfirm: (String, Float, String, Float, Float, Float) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var qtyText by remember { mutableStateOf("1") }
    var unit by remember { mutableStateOf("serving") }
    var proteinText by remember { mutableStateOf("") }
    var carbsText by remember { mutableStateOf("") }
    var fatText by remember { mutableStateOf("") }

    val p = proteinText.toFloatOrNull()?.coerceAtLeast(0f) ?: 0f
    val c = carbsText.toFloatOrNull()?.coerceAtLeast(0f) ?: 0f
    val f = fatText.toFloatOrNull()?.coerceAtLeast(0f) ?: 0f
    val qty = qtyText.toFloatOrNull()?.coerceAtLeast(0f) ?: 0f
    val kcal = (p * 4f) + (c * 4f) + (f * 9f)
    val canSubmit = name.isNotBlank() && qty > 0f && (p > 0f || c > 0f || f > 0f)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        MealSlotSelectorRow(
            meals = meals,
            selectedMealId = selectedMealId,
            onSelectMeal = onSelectMeal
        )

        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Food Name (e.g. Homemade Dal Khichdi)") },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("custom_food_name_input"),
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = ApexGold,
                unfocusedBorderColor = SurfaceLighter,
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White,
                focusedContainerColor = SurfaceDark,
                unfocusedContainerColor = SurfaceDark
            )
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedTextField(
                value = qtyText,
                onValueChange = { if (it.isEmpty() || it.matches(Regex("^\\d*\\.?\\d{0,2}$"))) qtyText = it },
                label = { Text("Qty") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = CyberCyan,
                    unfocusedBorderColor = SurfaceLighter,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedContainerColor = SurfaceDark,
                    unfocusedContainerColor = SurfaceDark
                )
            )
            OutlinedTextField(
                value = unit,
                onValueChange = { unit = it },
                label = { Text("Unit (g, bowl, scoop)") },
                singleLine = true,
                modifier = Modifier.weight(1.4f),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = CyberCyan,
                    unfocusedBorderColor = SurfaceLighter,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedContainerColor = SurfaceDark,
                    unfocusedContainerColor = SurfaceDark
                )
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            MacroNumberField(
                label = "Protein (g)",
                value = proteinText,
                onValueChange = { proteinText = it },
                accent = CyberCyan,
                modifier = Modifier.weight(1f)
            )
            MacroNumberField(
                label = "Carbs (g)",
                value = carbsText,
                onValueChange = { carbsText = it },
                accent = ApexGold,
                modifier = Modifier.weight(1f)
            )
            MacroNumberField(
                label = "Fat (g)",
                value = fatText,
                onValueChange = { fatText = it },
                accent = NeonRed,
                modifier = Modifier.weight(1f)
            )
        }

        LiveMacroReadoutRow(protein = p, carbs = c, fat = f, calories = kcal)

        Button(
            onClick = { onConfirm(name, qty, unit, p, c, f) },
            enabled = canSubmit,
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .testTag("confirm_custom_food_button"),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = ApexGold,
                disabledContainerColor = SurfaceLighter
            )
        ) {
            Text(
                text = "SAVE CUSTOM FOOD (${kcal.toInt()} KCAL)",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Black),
                color = if (canSubmit) Color.Black else OnBackgroundMuted
            )
        }
    }
}

@Composable
fun MacroTargetsDialog(
    currentTargets: MacroTargets,
    onDismiss: () -> Unit,
    onSave: (Float, Float, Float) -> Unit
) {
    var proteinText by remember { mutableStateOf(currentTargets.proteinGrams.toInt().toString()) }
    var carbsText by remember { mutableStateOf(currentTargets.carbsGrams.toInt().toString()) }
    var fatText by remember { mutableStateOf(currentTargets.fatGrams.toInt().toString()) }

    val p = proteinText.toFloatOrNull()?.coerceAtLeast(30f) ?: currentTargets.proteinGrams
    val c = carbsText.toFloatOrNull()?.coerceAtLeast(20f) ?: currentTargets.carbsGrams
    val f = fatText.toFloatOrNull()?.coerceAtLeast(15f) ?: currentTargets.fatGrams
    val totalKcal = ((p * 4f) + (c * 4f) + (f * 9f)).toInt()

    Dialog(onDismissRequest = onDismiss) {
        RgbNeonCard(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("macro_targets_dialog"),
            cornerRadius = 18.dp,
            borderWidth = 1.8.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(SurfaceDark)
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "DAILY MACRO TARGETS",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                            color = Color.White
                        )
                        Text(
                            text = "Auto-calculated: $totalKcal kcal / day",
                            style = MaterialTheme.typography.bodySmall,
                            color = ApexGold
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = stringResource(R.string.cd_close_food_picker), tint = OnBackgroundMuted)
                    }
                }

                // Quick Gym Presets
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TargetPresetChip("FAT LOSS", "160", "160", "55", Modifier.weight(1f)) { np, nc, nf ->
                        proteinText = np; carbsText = nc; fatText = nf
                    }
                    TargetPresetChip("MAINTAIN", "150", "250", "65", Modifier.weight(1f)) { np, nc, nf ->
                        proteinText = np; carbsText = nc; fatText = nf
                    }
                    TargetPresetChip("LEAN BULK", "175", "320", "75", Modifier.weight(1f)) { np, nc, nf ->
                        proteinText = np; carbsText = nc; fatText = nf
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MacroNumberField(
                        label = "Protein (g)",
                        value = proteinText,
                        onValueChange = { proteinText = it },
                        accent = CyberCyan,
                        modifier = Modifier.weight(1f)
                    )
                    MacroNumberField(
                        label = "Carbs (g)",
                        value = carbsText,
                        onValueChange = { carbsText = it },
                        accent = ApexGold,
                        modifier = Modifier.weight(1f)
                    )
                    MacroNumberField(
                        label = "Fat (g)",
                        value = fatText,
                        onValueChange = { fatText = it },
                        accent = NeonRed,
                        modifier = Modifier.weight(1f)
                    )
                }

                Button(
                    onClick = { onSave(p, c, f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("save_macro_targets_button"),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue)
                ) {
                    Text(
                        text = "SAVE DAILY TARGETS",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Black),
                        color = Color.White
                    )
                }
            }
        }
    }
}

@Composable
private fun TargetPresetChip(
    label: String,
    p: String,
    c: String,
    f: String,
    modifier: Modifier = Modifier,
    onApply: (String, String, String) -> Unit
) {
    Box(
        modifier = modifier
            .heightIn(min = 38.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(SurfaceLighter)
            .border(1.dp, CyberCyan.copy(alpha = 0.35f), RoundedCornerShape(10.dp))
            .clickable { onApply(p, c, f) }
            .padding(horizontal = 6.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp, fontWeight = FontWeight.Bold),
            color = CyberCyan,
            maxLines = 1
        )
    }
}

@Composable
private fun MealSlotSelectorRow(
    meals: List<MealSlot>,
    selectedMealId: String,
    onSelectMeal: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = "MEAL SLOT",
            style = MaterialTheme.typography.labelMedium,
            color = OnBackgroundMuted
        )
        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(meals, key = { it.id }) { meal ->
                val isSelected = meal.id == selectedMealId
                Box(
                    modifier = Modifier
                        .heightIn(min = 44.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(
                            if (isSelected) ElectricBlue.copy(alpha = 0.24f)
                            else SurfaceDark
                        )
                        .border(
                            width = if (isSelected) 1.3.dp else 1.dp,
                            color = if (isSelected) ElectricBlue else SurfaceLighter,
                            shape = RoundedCornerShape(10.dp)
                        )
                        .clickable { onSelectMeal(meal.id) }
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                        .testTag("picker_meal_${meal.id}"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = meal.shortLabel.uppercase(),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 10.sp,
                            fontWeight = if (isSelected) FontWeight.Black else FontWeight.Medium
                        ),
                        color = if (isSelected) Color.White else OnBackgroundMuted,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
private fun ModeTogglePill(
    label: String,
    isSelected: Boolean,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .heightIn(min = 42.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(if (isSelected) accent.copy(alpha = 0.2f) else Color.Transparent)
            .border(
                width = if (isSelected) 1.2.dp else 0.dp,
                color = if (isSelected) accent else Color.Transparent,
                shape = RoundedCornerShape(10.dp)
            )
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
            color = if (isSelected) Color.White else OnBackgroundMuted,
            maxLines = 1
        )
    }
}

@Composable
private fun MacroNumberField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    accent: Color,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = value,
        onValueChange = { input ->
            if (input.isEmpty() || input.matches(Regex("^\\d*\\.?\\d{0,1}$"))) {
                onValueChange(input)
            }
        },
        label = { Text(label, fontSize = 11.sp, maxLines = 1) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = accent,
            unfocusedBorderColor = SurfaceLighter,
            focusedLabelColor = accent,
            focusedTextColor = Color.White,
            unfocusedTextColor = Color.White,
            focusedContainerColor = BackgroundDark,
            unfocusedContainerColor = BackgroundDark
        )
    )
}

@Composable
private fun LiveMacroReadoutRow(
    protein: Float,
    carbs: Float,
    fat: Float,
    calories: Float
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(
                Brush.horizontalGradient(
                    listOf(
                        ElectricBlue.copy(alpha = 0.14f),
                        SurfaceLighter,
                        NeonRed.copy(alpha = 0.12f)
                    )
                )
            )
            .padding(vertical = 10.dp, horizontal = 8.dp),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        MacroStatCell("PROTEIN", formatGram(protein), CyberCyan)
        MacroStatCell("CARBS", formatGram(carbs), ApexGold)
        MacroStatCell("FAT", formatGram(fat), NeonRed)
        MacroStatCell("KCAL", "${calories.toInt()}", TitanEmerald)
    }
}

@Composable
private fun MacroStatCell(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Black),
            color = color
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
            color = OnBackgroundMuted
        )
    }
}

internal fun formatGram(value: Float): String {
    return if (value >= 100f || kotlin.math.abs(value - value.toInt()) < 0.05f) {
        "${value.toInt()}g"
    } else {
        String.format(Locale.US, "%.1fg", value)
    }
}

internal fun formatQty(value: Float): String {
    return if (kotlin.math.abs(value - value.toInt()) < 0.01f) {
        value.toInt().toString()
    } else {
        String.format(Locale.US, "%.1f", value)
    }
}
