package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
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
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.MealDefaults
import com.example.ui.DailyFoodUiState
import com.example.ui.DailyIntakeHistoryDay
import com.example.ui.DailyMacroDayPoint
import com.example.ui.FoodDashboardAnalytics
import com.example.ui.MacroTargets
import com.example.ui.components.RgbLaserStrip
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

private enum class DashboardMacroMetric(
    val label: String,
    val unit: String,
    val accent: Color
) {
    PROTEIN("PROTEIN", "g", CyberCyan),
    CARBS("CARBS", "g", ApexGold),
    CALORIES("KCAL", "", TitanEmerald),
    FAT("FAT", "g", NeonRed)
}

@Composable
fun FoodMacroDashboardSection(
    uiState: DailyFoodUiState,
    onSelectDate: (LocalDate) -> Unit
) {
    var selectedMetric by remember { mutableStateOf(DashboardMacroMetric.PROTEIN) }
    var expandedDayKey by remember(uiState.selectedDate) {
        mutableStateOf<String?>(uiState.selectedDate.toString())
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("food_macro_dashboard_section"),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Distinct Dashboard Section Divider & Banner
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 6.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            RgbLaserStrip(height = 2.dp)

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
                        imageVector = Icons.Default.Insights,
                        contentDescription = null,
                        tint = NeonRed,
                        modifier = Modifier.size(20.dp)
                    )
                    Column {
                        Text(
                            text = "FOOD MACRO DASHBOARD",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Black,
                                letterSpacing = 1.sp
                            ),
                            color = Color.White
                        )
                        Text(
                            text = "7-DAY MACRO ANALYTICS & DAILY INTAKE DATA",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                            color = CyberCyan
                        )
                    }
                }
            }
        }

        // 1. 7-Day Averages & Goal Hit KPI Grid
        MacroKpiGridCard(
            analytics = uiState.analytics,
            targets = uiState.targets
        )

        // 2. Interactive 7-Day Multi-Macro Trend Chart (Protein / Carbs / Calories / Fat)
        Interactive7DayMacroChartCard(
            points = uiState.weeklyPoints,
            selectedDate = uiState.selectedDate,
            targets = uiState.targets,
            selectedMetric = selectedMetric,
            onSelectMetric = { selectedMetric = it }
        )

        // 3. Today's Meal-Wise Breakdown & Top Contributors
        MealMacroBreakdownCard(uiState = uiState)

        // 4. Today's Structured Daily Food Intake Data Table
        TodayIntakeDataTableCard(uiState = uiState)

        // 5. Recent Daily Food Intake History (Expandable Per-Day Records)
        DailyIntakeHistoryLedger(
            historyDays = uiState.recentDailyHistory,
            selectedDate = uiState.selectedDate,
            expandedDayKey = expandedDayKey,
            onToggleExpand = { key ->
                expandedDayKey = if (expandedDayKey == key) null else key
            },
            onJumpToDate = onSelectDate
        )
    }
}

@Composable
private fun MacroKpiGridCard(
    analytics: FoodDashboardAnalytics,
    targets: MacroTargets
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            MacroKpiTile(
                title = "AVG PROTEIN",
                value = if (analytics.loggedDaysLast7 > 0) "${analytics.avgProtein.toInt()}g" else "—",
                subtitle = "Goal ${targets.proteinGrams.toInt()}g / day",
                accent = CyberCyan,
                modifier = Modifier.weight(1f)
            )
            MacroKpiTile(
                title = "AVG CARBS",
                value = if (analytics.loggedDaysLast7 > 0) "${analytics.avgCarbs.toInt()}g" else "—",
                subtitle = "Goal ${targets.carbsGrams.toInt()}g / day",
                accent = ApexGold,
                modifier = Modifier.weight(1f)
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            MacroKpiTile(
                title = "AVG CALORIES",
                value = if (analytics.loggedDaysLast7 > 0) "${analytics.avgCalories.toInt()}" else "—",
                subtitle = "Target ${targets.calories.toInt()} kcal",
                accent = TitanEmerald,
                modifier = Modifier.weight(1f)
            )
            MacroKpiTile(
                title = "PROTEIN GOALS HIT",
                value = "${analytics.proteinGoalHitDaysLast7}/${analytics.loggedDaysLast7.coerceAtLeast(7)}",
                subtitle = "${analytics.loggedDaysLast7} of 7 days logged",
                accent = NeonRed,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun MacroKpiTile(
    title: String,
    value: String,
    subtitle: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(SurfaceDark)
            .border(1.dp, accent.copy(alpha = 0.4f), RoundedCornerShape(14.dp))
            .padding(horizontal = 12.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, letterSpacing = 0.6.sp),
            color = OnBackgroundMuted
        )
        Text(
            text = value,
            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Black),
            color = accent
        )
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.5.sp),
            color = OnBackgroundMuted,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun Interactive7DayMacroChartCard(
    points: List<DailyMacroDayPoint>,
    selectedDate: LocalDate,
    targets: MacroTargets,
    selectedMetric: DashboardMacroMetric,
    onSelectMetric: (DashboardMacroMetric) -> Unit
) {
    if (points.isEmpty()) return

    val targetValue = when (selectedMetric) {
        DashboardMacroMetric.PROTEIN -> targets.proteinGrams
        DashboardMacroMetric.CARBS -> targets.carbsGrams
        DashboardMacroMetric.CALORIES -> targets.calories
        DashboardMacroMetric.FAT -> targets.fatGrams
    }.coerceAtLeast(1f)

    val rawValues = remember(points, selectedMetric) {
        points.map { pt ->
            when (selectedMetric) {
                DashboardMacroMetric.PROTEIN -> pt.proteinGrams
                DashboardMacroMetric.CARBS -> pt.carbsGrams
                DashboardMacroMetric.CALORIES -> pt.calories
                DashboardMacroMetric.FAT -> pt.fatGrams
            }
        }
    }
    val chartMax = remember(rawValues, targetValue) {
        maxOf(targetValue * 1.15f, (rawValues.maxOrNull() ?: 0f) * 1.12f, 10f)
    }

    RgbNeonCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("food_7day_macro_chart_card"),
        cornerRadius = 18.dp,
        borderWidth = 1.6.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        listOf(
                            RoyalBlue.copy(alpha = 0.14f),
                            SurfaceDark,
                            NeonRed.copy(alpha = 0.10f)
                        )
                    )
                )
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.BarChart,
                        contentDescription = null,
                        tint = selectedMetric.accent,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "7-DAY ${selectedMetric.label} TREND",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Black),
                        color = Color.White
                    )
                }
                Text(
                    text = "GOAL ${targetValue.toInt()}${selectedMetric.unit}",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = selectedMetric.accent
                )
            }

            // Metric Switcher Tabs
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                DashboardMacroMetric.entries.forEach { metric ->
                    val active = metric == selectedMetric
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 38.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (active) metric.accent.copy(alpha = 0.22f) else BackgroundDark)
                            .border(
                                width = if (active) 1.2.dp else 1.dp,
                                color = if (active) metric.accent else SurfaceLighter,
                                shape = RoundedCornerShape(10.dp)
                            )
                            .clickable { onSelectMetric(metric) }
                            .padding(vertical = 7.dp)
                            .testTag("chart_metric_${metric.name.lowercase()}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = metric.label,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 9.5.sp,
                                fontWeight = if (active) FontWeight.Black else FontWeight.Medium
                            ),
                            color = if (active) Color.White else OnBackgroundMuted,
                            maxLines = 1
                        )
                    }
                }
            }

            // Value labels above bars
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                points.forEachIndexed { idx, _ ->
                    val v = rawValues[idx]
                    val hit = v >= targetValue
                    Text(
                        text = if (v > 0f) "${v.toInt()}${selectedMetric.unit}" else "—",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 9.sp,
                            fontWeight = if (hit) FontWeight.Bold else FontWeight.Medium
                        ),
                        color = if (hit) TitanEmerald else if (v > 0f) Color.White else OnBackgroundMuted,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // GPU-cached Canvas Bar Chart with Dashed Target Line
            val barAccent = selectedMetric.accent
            Spacer(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(104.dp)
                    .drawWithCache {
                        val dashEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f), 0f)
                        val targetY = size.height * (1f - (targetValue / chartMax).coerceIn(0.05f, 0.96f))
                        val barCount = rawValues.size.coerceAtLeast(1)
                        val slotWidth = size.width / barCount
                        val barWidth = (slotWidth * 0.56f).coerceAtMost(36.dp.toPx())
                        val radius = CornerRadius(6.dp.toPx(), 6.dp.toPx())

                        onDrawBehind {
                            // Baseline
                            drawLine(
                                color = SurfaceLighter,
                                start = Offset(0f, size.height - 1f),
                                end = Offset(size.width, size.height - 1f),
                                strokeWidth = 1.dp.toPx()
                            )

                            // Dashed Goal Line
                            drawLine(
                                color = barAccent.copy(alpha = 0.65f),
                                start = Offset(0f, targetY),
                                end = Offset(size.width, targetY),
                                strokeWidth = 1.4.dp.toPx(),
                                pathEffect = dashEffect
                            )

                            // Bars
                            rawValues.forEachIndexed { i, value ->
                                val left = (i * slotWidth) + (slotWidth - barWidth) / 2f
                                val ratio = (value / chartMax).coerceIn(0f, 1f)
                                val barHeight = if (value > 0f) {
                                    (size.height * ratio).coerceAtLeast(6.dp.toPx())
                                } else {
                                    4.dp.toPx()
                                }
                                val top = size.height - barHeight
                                val isSelectedDay = points[i].date == selectedDate
                                val fillColor = when {
                                    value <= 0f -> SurfaceLighter.copy(alpha = 0.7f)
                                    value >= targetValue -> TitanEmerald
                                    isSelectedDay -> barAccent
                                    else -> barAccent.copy(alpha = 0.72f)
                                }

                                drawRoundRect(
                                    color = fillColor,
                                    topLeft = Offset(left, top),
                                    size = Size(barWidth, barHeight),
                                    cornerRadius = radius
                                )
                            }
                        }
                    }
            )

            // Day labels below bars
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                points.forEach { pt ->
                    val isSelected = pt.date == selectedDate
                    Text(
                        text = pt.dayShort,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 10.sp,
                            fontWeight = if (isSelected) FontWeight.Black else FontWeight.Medium
                        ),
                        color = if (isSelected) selectedMetric.accent else OnBackgroundMuted,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun MealMacroBreakdownCard(uiState: DailyFoodUiState) {
    val totalKcalSafe = uiState.totalCalories.coerceAtLeast(1f)
    val topProteinFoods = remember(uiState.logs) {
        uiState.logs
            .sortedByDescending { it.proteinGrams }
            .take(3)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(SurfaceDark)
            .border(1.dp, SurfaceLighter, RoundedCornerShape(16.dp))
            .padding(14.dp)
            .testTag("meal_macro_breakdown_card"),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Default.LocalFireDepartment,
                contentDescription = null,
                tint = ApexGold,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = "MEAL-WISE MACRO DISTRIBUTION",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Black),
                color = Color.White
            )
        }

        val mealPalette = listOf(CyberCyan, TitanEmerald, ApexGold, NeonRed, ElectricBlue)
        val displayMealIds = remember(uiState.meals, uiState.logsByMealId) {
            buildList {
                uiState.meals.forEach { add(it.id) }
                uiState.logsByMealId.keys.forEach { key ->
                    if (none { it == key }) add(key)
                }
            }
        }

        displayMealIds.forEachIndexed { idx, mealId ->
            val items = uiState.logsByMealId[mealId].orEmpty()
            val p = items.sumOf { it.proteinGrams.toDouble() }.toFloat()
            val c = items.sumOf { it.carbsGrams.toDouble() }.toFloat()
            val f = items.sumOf { it.fatGrams.toDouble() }.toFloat()
            val kcal = items.sumOf { it.calories.toDouble() }.toFloat()
            val share = if (uiState.totalCalories > 0f) (kcal / totalKcalSafe).coerceIn(0f, 1f) else 0f
            val accent = mealPalette[idx % mealPalette.size]
            val shortLabel = MealDefaults.resolveShortLabel(mealId, uiState.meals, uiState.mealNameHistory)

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.weight(1f, fill = false)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(accent)
                        )
                        Text(
                            text = shortLabel.uppercase(),
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${(share * 100).toInt()}%",
                            style = MaterialTheme.typography.labelSmall,
                            color = accent
                        )
                    }
                    Text(
                        text = "${formatGram(p)} P · ${formatGram(c)} C · ${formatGram(f)} F · ${kcal.toInt()} kcal",
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.5.sp),
                        color = OnBackgroundMuted
                    )
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(5.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(BackgroundDark)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(share)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(4.dp))
                            .background(accent)
                    )
                }
            }
        }

        if (topProteinFoods.isNotEmpty()) {
            HorizontalDivider(color = SurfaceLighter)
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "TOP PROTEIN SOURCES TODAY",
                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.7.sp),
                    color = CyberCyan
                )
                topProteinFoods.forEachIndexed { idx, entry ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${idx + 1}. ${entry.foodName} (${formatQty(entry.quantity)} ${entry.unitLabel})",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = "${formatGram(entry.proteinGrams)} P · ${formatGram(entry.carbsGrams)} C",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = CyberCyan,
                            modifier = Modifier.padding(start = 8.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TodayIntakeDataTableCard(uiState: DailyFoodUiState) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(SurfaceDark)
            .border(1.dp, ElectricBlue.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
            .padding(14.dp)
            .testTag("today_food_intake_table"),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "SELECTED DAY INTAKE DATA",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Black),
                color = Color.White
            )
            Text(
                text = "${uiState.logs.size} ITEMS",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = CyberCyan
            )
        }

        if (uiState.logs.isEmpty()) {
            Text(
                text = "Log foods above to populate your detailed protein, carb, fat, and calorie intake table.",
                style = MaterialTheme.typography.bodySmall,
                color = OnBackgroundMuted
            )
        } else {
            // Table Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(BackgroundDark)
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("FOOD / QTY", style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp), color = OnBackgroundMuted, modifier = Modifier.weight(2.1f))
                Text("PRO", style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp), color = CyberCyan, textAlign = TextAlign.End, modifier = Modifier.weight(0.75f))
                Text("CARB", style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp), color = ApexGold, textAlign = TextAlign.End, modifier = Modifier.weight(0.75f))
                Text("FAT", style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp), color = NeonRed, textAlign = TextAlign.End, modifier = Modifier.weight(0.65f))
                Text("KCAL", style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp), color = TitanEmerald, textAlign = TextAlign.End, modifier = Modifier.weight(0.8f))
            }

            // Table Rows
            uiState.logs.forEach { entry ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 6.dp, vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(2.1f)) {
                        Text(
                            text = entry.foodName,
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${formatQty(entry.quantity)} ${entry.unitLabel} · ${MealDefaults.resolveShortLabel(entry.mealType, uiState.meals, uiState.mealNameHistory)}",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                            color = OnBackgroundMuted
                        )
                    }
                    Text(formatGram(entry.proteinGrams), style = MaterialTheme.typography.labelSmall, color = CyberCyan, textAlign = TextAlign.End, modifier = Modifier.weight(0.75f))
                    Text(formatGram(entry.carbsGrams), style = MaterialTheme.typography.labelSmall, color = ApexGold, textAlign = TextAlign.End, modifier = Modifier.weight(0.75f))
                    Text(formatGram(entry.fatGrams), style = MaterialTheme.typography.labelSmall, color = NeonRed, textAlign = TextAlign.End, modifier = Modifier.weight(0.65f))
                    Text("${entry.calories.toInt()}", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = Color.White, textAlign = TextAlign.End, modifier = Modifier.weight(0.8f))
                }
                HorizontalDivider(color = SurfaceLighter.copy(alpha = 0.55f))
            }

            // Total Footer Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(ElectricBlue.copy(alpha = 0.14f))
                    .padding(horizontal = 8.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "DAILY TOTAL",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black),
                    color = Color.White,
                    modifier = Modifier.weight(2.1f)
                )
                Text(formatGram(uiState.totalProtein), style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black), color = CyberCyan, textAlign = TextAlign.End, modifier = Modifier.weight(0.75f))
                Text(formatGram(uiState.totalCarbs), style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black), color = ApexGold, textAlign = TextAlign.End, modifier = Modifier.weight(0.75f))
                Text(formatGram(uiState.totalFat), style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black), color = NeonRed, textAlign = TextAlign.End, modifier = Modifier.weight(0.65f))
                Text("${uiState.totalCalories.toInt()}", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black), color = TitanEmerald, textAlign = TextAlign.End, modifier = Modifier.weight(0.8f))
            }
        }
    }
}

@Composable
private fun DailyIntakeHistoryLedger(
    historyDays: List<DailyIntakeHistoryDay>,
    selectedDate: LocalDate,
    expandedDayKey: String?,
    onToggleExpand: (String) -> Unit,
    onJumpToDate: (LocalDate) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("daily_intake_history_ledger"),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Default.CalendarMonth,
                contentDescription = null,
                tint = TitanEmerald,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = "DAILY FOOD INTAKE HISTORY (LAST 14 DAYS)",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Black),
                color = Color.White
            )
        }

        historyDays.forEach { day ->
            val key = day.date.toString()
            val isExpanded = expandedDayKey == key
            val isCurrentSelected = day.date == selectedDate

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(SurfaceDark)
                    .border(
                        width = if (isCurrentSelected) 1.3.dp else 1.dp,
                        color = if (isCurrentSelected) CyberCyan.copy(alpha = 0.65f) else SurfaceLighter,
                        shape = RoundedCornerShape(14.dp)
                    )
                    .clickable { onToggleExpand(key) }
                    .padding(12.dp)
                    .testTag("history_day_$key"),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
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
                                text = day.titleLabel,
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = if (isCurrentSelected) CyberCyan else Color.White
                            )
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(
                                        if (day.isProteinGoalHit) TitanEmerald.copy(alpha = 0.16f)
                                        else SurfaceLighter
                                    )
                                    .padding(horizontal = 6.dp, vertical = 1.dp)
                            ) {
                                Text(
                                    text = if (day.isProteinGoalHit) "PRO HIT" else "${day.proteinGoalPct}% PRO",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = 8.5.sp,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = if (day.isProteinGoalHit) TitanEmerald else OnBackgroundMuted
                                )
                            }
                        }

                        Text(
                            text = "${day.totalCalories.toInt()} kcal · ${formatGram(day.totalProtein)} P · ${formatGram(day.totalCarbs)} C · ${formatGram(day.totalFat)} F",
                            style = MaterialTheme.typography.bodySmall,
                            color = OnBackgroundMuted
                        )
                    }

                    Icon(
                        imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                        contentDescription = null,
                        tint = OnBackgroundMuted
                    )
                }

                AnimatedVisibility(visible = isExpanded) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        HorizontalDivider(color = SurfaceLighter)
                        if (day.entries.isEmpty()) {
                            Text(
                                text = "No foods recorded on this date.",
                                style = MaterialTheme.typography.bodySmall,
                                color = OnBackgroundMuted
                            )
                        } else {
                            day.entries.forEach { entry ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${entry.foodName} (${formatQty(entry.quantity)} ${entry.unitLabel})",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color.White,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Text(
                                        text = "${formatGram(entry.proteinGrams)}P · ${formatGram(entry.carbsGrams)}C · ${entry.calories.toInt()}k",
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                        color = CyberCyan,
                                        modifier = Modifier.padding(start = 8.dp)
                                    )
                                }
                            }
                        }

                        if (!isCurrentSelected) {
                            Box(
                                modifier = Modifier
                                    .padding(top = 4.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(ElectricBlue.copy(alpha = 0.2f))
                                    .border(1.dp, ElectricBlue.copy(alpha = 0.6f), RoundedCornerShape(8.dp))
                                    .clickable { onJumpToDate(day.date) }
                                    .padding(horizontal = 12.dp, vertical = 7.dp)
                            ) {
                                Text(
                                    text = "OPEN THIS DAY IN LOGGER",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = Color.White
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
