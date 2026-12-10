package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.MonitorWeight
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.WeekdaySchedule
import com.example.ui.GoalWithProgress
import com.example.ui.components.RgbNeonCard
import com.example.ui.theme.ApexGold
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.HabitColors
import com.example.ui.theme.NeonRed
import com.example.ui.theme.OnBackgroundMuted
import com.example.ui.theme.RgbSpectrumColors
import com.example.ui.theme.SurfaceLighter
import com.example.ui.theme.TitanEmerald
import com.example.ui.theme.UltraViolet
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private data class DailyMomentumPoint(
    val label: String,
    val completed: Int,
    val scheduled: Int,
    val scorePct: Float,
    val isRestDay: Boolean
)

@Composable
fun DashboardScreen(
    goalsWithProgress: List<GoalWithProgress>,
    onNavigateToCreate: () -> Unit,
    modifier: Modifier = Modifier
) {
    val totalCheckIns = remember(goalsWithProgress) {
        goalsWithProgress.sumOf { it.completedDays.size }
    }
    val totalPossible = remember(goalsWithProgress) {
        goalsWithProgress.sumOf { it.totalDays }
    }
    val overallProgress = remember(totalCheckIns, totalPossible) {
        if (totalPossible > 0) totalCheckIns.toFloat() / totalPossible.toFloat() else 0f
    }
    val completedGoalsCount = remember(goalsWithProgress) {
        goalsWithProgress.count { it.progressPercentage >= 0.999f }
    }
    val bestStreak = remember(goalsWithProgress) {
        goalsWithProgress.maxOfOrNull { computeLongestScheduledStreak(it) } ?: 0
    }
    val last7Days = remember(goalsWithProgress) {
        computeLast7DaysMomentum(goalsWithProgress)
    }

    val multiDayGoals = remember(goalsWithProgress) {
        goalsWithProgress.filter { !it.goal.isSingular && !it.goal.isWeightTracker }
    }
    val singularGoals = remember(goalsWithProgress) {
        goalsWithProgress.filter { it.goal.isSingular && !it.goal.isWeightTracker }
    }
    val weightTrackers = remember(goalsWithProgress) {
        goalsWithProgress.filter { it.goal.isWeightTracker }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("dashboard_screen"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // Screen Header
        item(key = "dash_header", contentType = "header") {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "MASTERY DASHBOARD",
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color.White
                )
                Text(
                    text = "Real-time telemetry of your goal mastery, weight trend, and daily consistency.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = OnBackgroundMuted
                )
            }
        }

        // Hero Mastery Circular Gauge Card
        item(key = "dash_hero", contentType = "hero") {
            MasteryHeroCard(
                overallProgress = overallProgress,
                totalCheckIns = totalCheckIns,
                activeCount = goalsWithProgress.size,
                completedCount = completedGoalsCount,
                bestStreak = bestStreak
            )
        }

        if (goalsWithProgress.isEmpty()) {
            item(key = "dash_empty", contentType = "empty") {
                DashboardEmptyGraphCard(onNavigateToCreate = onNavigateToCreate)
            }
        } else {
            // Body Weight Trend Graphs (reflected directly on Dashboard!)
            weightTrackers.forEach { weightTracker ->
                item(key = "weight_graph_${weightTracker.goal.id}", contentType = "weight_graph") {
                    BodyWeightTrendCard(weightTracker = weightTracker)
                }
            }

            // Goal Progress Comparison Bar Graph Card
            item(key = "dash_bar_graph", contentType = "bar_graph") {
                GoalProgressBarGraphCard(goalsWithProgress = goalsWithProgress)
            }

            // 7-Day Activity Momentum Line/Area Chart Card
            item(key = "dash_momentum", contentType = "momentum_chart") {
                WeeklyMomentumChartCard(points = last7Days)
            }

            // Category Breakdown Cards
            item(key = "dash_categories", contentType = "categories") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    val multiAvg = if (multiDayGoals.isNotEmpty()) {
                        (multiDayGoals.map { it.progressPercentage }.average() * 100).toInt()
                    } else 0
                    val singularDone = singularGoals.count { it.progressPercentage >= 0.999f }

                    RgbNeonCard(
                        modifier = Modifier.weight(1f),
                        accentHint = CyberCyan,
                        borderWidth = 1.5.dp
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Timeline,
                                contentDescription = null,
                                tint = CyberCyan,
                                modifier = Modifier.size(22.dp)
                            )
                            Text(
                                text = "DAILY HABITS",
                                style = MaterialTheme.typography.labelSmall,
                                color = OnBackgroundMuted
                            )
                            Text(
                                text = "$multiAvg%",
                                style = MaterialTheme.typography.headlineMedium,
                                color = CyberCyan
                            )
                            Text(
                                text = "${multiDayGoals.size} active",
                                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                                color = OnBackgroundMuted
                            )
                        }
                    }

                    RgbNeonCard(
                        modifier = Modifier.weight(1f),
                        accentHint = ApexGold,
                        borderWidth = 1.5.dp
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.EmojiEvents,
                                contentDescription = null,
                                tint = ApexGold,
                                modifier = Modifier.size(22.dp)
                            )
                            Text(
                                text = "MILESTONES",
                                style = MaterialTheme.typography.labelSmall,
                                color = OnBackgroundMuted
                            )
                            Text(
                                text = "$singularDone / ${singularGoals.size}",
                                style = MaterialTheme.typography.headlineMedium,
                                color = ApexGold
                            )
                            Text(
                                text = "conquered",
                                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                                color = OnBackgroundMuted
                            )
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(12.dp)) }
    }
}

@Composable
private fun MasteryHeroCard(
    overallProgress: Float,
    totalCheckIns: Int,
    activeCount: Int,
    completedCount: Int,
    bestStreak: Int
) {
    val animatedSweep by animateFloatAsState(
        targetValue = overallProgress.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 520, easing = FastOutSlowInEasing),
        label = "mastery_gauge_sweep"
    )
    val pct = (animatedSweep * 100).toInt()
    val rankLabel = when {
        pct >= 90 -> "ZENITH MODE"
        pct >= 70 -> "APEX TITAN"
        pct >= 40 -> "ELITE WARRIOR"
        pct > 0 -> "IRON GRIND"
        else -> "READY TO RISE"
    }

    RgbNeonCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("mastery_hero_card"),
        cornerRadius = 20.dp,
        borderWidth = 2.dp,
        durationMillis = 4200
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // Circular RGB Power Gauge (cached brushes & strokes)
            Box(
                modifier = Modifier.size(134.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .drawWithCache {
                            val stroke = 12.dp.toPx()
                            val strokeStyle = Stroke(width = stroke, cap = StrokeCap.Round)
                            val inset = stroke / 2f + 4.dp.toPx()
                            val arcSize = Size(size.width - inset * 2, size.height - inset * 2)
                            val topLeft = Offset(inset, inset)
                            val tipRadius = 4.dp.toPx()
                            val arcBrush = Brush.linearGradient(colors = RgbSpectrumColors)

                            onDrawBehind {
                                drawArc(
                                    color = SurfaceLighter,
                                    startAngle = 135f,
                                    sweepAngle = 270f,
                                    useCenter = false,
                                    topLeft = topLeft,
                                    size = arcSize,
                                    style = strokeStyle
                                )

                                val sweepDeg = 270f * animatedSweep
                                if (sweepDeg > 0.5f) {
                                    drawArc(
                                        brush = arcBrush,
                                        startAngle = 135f,
                                        sweepAngle = sweepDeg,
                                        useCenter = false,
                                        topLeft = topLeft,
                                        size = arcSize,
                                        style = strokeStyle
                                    )

                                    val rad = (135f + sweepDeg) * (PI / 180.0)
                                    val r = arcSize.width / 2f
                                    val tipX = center.x + (r * cos(rad)).toFloat()
                                    val tipY = center.y + (r * sin(rad)).toFloat()
                                    drawCircle(
                                        color = Color.White,
                                        radius = tipRadius,
                                        center = Offset(tipX, tipY)
                                    )
                                }
                            }
                        }
                )

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "$pct%",
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontSize = 26.sp,
                            fontWeight = FontWeight.Black
                        ),
                        color = Color.White
                    )
                    Text(
                        text = "MASTERY",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                        color = CyberCyan
                    )
                }
            }

            // Stats Stack
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Bolt,
                        contentDescription = null,
                        tint = ApexGold,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = rankLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = ApexGold
                    )
                }

                StatLine(label = "Check-Ins Logged", value = "$totalCheckIns", accent = CyberCyan)
                StatLine(label = "Best Streak", value = "$bestStreak days", accent = TitanEmerald)
                StatLine(label = "Goals Mastered", value = "$completedCount / $activeCount", accent = UltraViolet)
            }
        }
    }
}

@Composable
private fun StatLine(
    label: String,
    value: String,
    accent: Color
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
            color = OnBackgroundMuted
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelLarge,
            color = accent
        )
    }
}

@Composable
private fun GoalProgressBarGraphCard(
    goalsWithProgress: List<GoalWithProgress>
) {
    RgbNeonCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("goal_progress_bar_graph"),
        cornerRadius = 18.dp,
        borderWidth = 1.7.dp,
        accentHint = UltraViolet
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "GOAL PROGRESS GRAPH",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White
                    )
                    Text(
                        text = "Completion % across each active tracker",
                        style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                        color = OnBackgroundMuted
                    )
                }
                Icon(
                    imageVector = Icons.Default.LocalFireDepartment,
                    contentDescription = null,
                    tint = ApexGold,
                    modifier = Modifier.size(22.dp)
                )
            }

            // Horizontally Scrollable Vertical Neon Column Bar Chart with Consistent Sizing
            val chartListState = rememberLazyListState()
            val canScrollHorizontally by remember(chartListState) {
                derivedStateOf {
                    chartListState.canScrollForward || chartListState.canScrollBackward
                }
            }
            val canScrollForward by remember(chartListState) {
                derivedStateOf { chartListState.canScrollForward }
            }

            if (canScrollHorizontally) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${goalsWithProgress.size} trackers",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                        color = OnBackgroundMuted
                    )
                    Text(
                        text = "SWIPE LEFT / RIGHT ↔",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = CyberCyan
                    )
                }
            }

            val chartHeight = 148.dp
            val slotWidth = 68.dp
            val barWidth = 28.dp

            Box(modifier = Modifier.fillMaxWidth()) {
                // Full-width stationary horizontal dashed gridlines behind scrollable bars
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(chartHeight)
                        .drawWithCache {
                            val h = size.height
                            val w = size.width
                            val gridDash = PathEffect.dashPathEffect(floatArrayOf(8f, 8f))
                            val gridStroke = 1.dp.toPx()
                            val levels = floatArrayOf(0.25f, 0.5f, 0.75f, 1f)
                            onDrawBehind {
                                for (level in levels) {
                                    val y = h * (1f - level)
                                    drawLine(
                                        color = Color.White.copy(alpha = 0.08f),
                                        start = Offset(0f, y),
                                        end = Offset(w, y),
                                        strokeWidth = gridStroke,
                                        pathEffect = gridDash
                                    )
                                }
                            }
                        }
                )

                // Consistent-width bars scrollable left-to-right for any number of goals
                LazyRow(
                    state = chartListState,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("goal_progress_bar_scroll"),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(horizontal = 4.dp)
                ) {
                    items(
                        items = goalsWithProgress,
                        key = { it.goal.id }
                    ) { item ->
                        val accent = HabitColors.getOrElse(item.goal.colorIndex) { HabitColors[0] }
                        val pct = item.progressPercentage.coerceIn(0f, 1f)
                        val animatedPct by animateFloatAsState(
                            targetValue = pct,
                            animationSpec = tween(durationMillis = 520, easing = FastOutSlowInEasing),
                            label = "vertical_bar_${item.goal.id}"
                        )

                        Column(
                            modifier = Modifier.width(slotWidth),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(barWidth)
                                    .height(chartHeight)
                                    .drawWithCache {
                                        val h = size.height
                                        val w = size.width
                                        val corner = CornerRadius(8.dp.toPx(), 8.dp.toPx())
                                        val minBarH = 6.dp.toPx()
                                        onDrawBehind {
                                            val barHeight = (h * animatedPct).coerceAtLeast(minBarH)
                                            val brush = Brush.verticalGradient(
                                                colors = listOf(accent, accent.copy(alpha = 0.45f)),
                                                startY = h - barHeight,
                                                endY = h
                                            )
                                            drawRoundRect(
                                                color = SurfaceLighter,
                                                topLeft = Offset.Zero,
                                                size = Size(w, h),
                                                cornerRadius = corner
                                            )
                                            drawRoundRect(
                                                brush = brush,
                                                topLeft = Offset(0f, h - barHeight),
                                                size = Size(w, barHeight),
                                                cornerRadius = corner
                                            )
                                        }
                                    }
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            Text(
                                text = "${(pct * 100).toInt()}%",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                color = accent,
                                maxLines = 1
                            )
                            Text(
                                text = item.goal.name,
                                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 10.sp),
                                color = OnBackgroundMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(horizontal = 2.dp)
                            )
                        }
                    }
                }

                // Subtle right-edge scroll fade indicator when more bars are off-screen
                if (canScrollForward) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.CenterEnd)
                            .width(20.dp)
                            .height(chartHeight + 36.dp)
                            .background(
                                Brush.horizontalGradient(
                                    listOf(Color.Transparent, Color.Black.copy(alpha = 0.45f))
                                )
                            )
                    )
                }
            }

            // Detailed Horizontal Progress Breakdown Rows for all goals
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                goalsWithProgress.forEach { item ->
                    val accent = HabitColors.getOrElse(item.goal.colorIndex) { HabitColors[0] }
                    val animatedPct by animateFloatAsState(
                        targetValue = item.progressPercentage.coerceIn(0f, 1f),
                        animationSpec = tween(700),
                        label = "goal_bar_${item.goal.id}"
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(accent)
                                )
                                Text(
                                    text = item.goal.name,
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Text(
                                text = "${item.completedDays.size}/${item.totalDays} · ${(item.progressPercentage * 100).toInt()}%",
                                style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp),
                                color = accent
                            )
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(SurfaceLighter)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(animatedPct.coerceAtLeast(0.02f))
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(
                                        Brush.horizontalGradient(
                                            listOf(accent.copy(alpha = 0.7f), accent)
                                        )
                                    )
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WeeklyMomentumChartCard(
    points: List<DailyMomentumPoint>
) {
    RgbNeonCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("weekly_momentum_chart"),
        cornerRadius = 18.dp,
        borderWidth = 1.7.dp,
        accentHint = CyberCyan
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Column {
                Text(
                    text = "7-DAY MOMENTUM CURVE",
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White
                )
                Text(
                    text = "Daily consistency across scheduled active days (rest days protected)",
                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                    color = OnBackgroundMuted
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
                    .drawWithCache {
                        val w = size.width
                        val h = size.height
                        val topPad = 14.dp.toPx()
                        val bottomPad = 8.dp.toPx()
                        val chartH = h - topPad - bottomPad
                        val gridStroke = 1.dp.toPx()
                        val lineStroke = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                        val restRingStroke = Stroke(width = 2.dp.toPx())
                        val haloR = 7.dp.toPx()
                        val coreR = 3.5.dp.toPx()

                        val coords = if (points.size >= 2) {
                            val stepX = w / (points.size - 1).toFloat()
                            points.mapIndexed { i, pt ->
                                val x = i * stepX
                                val frac = pt.scorePct.coerceIn(0f, 1f)
                                val y = topPad + chartH * (1f - frac)
                                Offset(x, y)
                            }
                        } else emptyList()

                        val linePath = if (coords.size >= 2) {
                            Path().apply {
                                moveTo(coords.first().x, coords.first().y)
                                for (i in 0 until coords.size - 1) {
                                    val p0 = coords[i]
                                    val p1 = coords[i + 1]
                                    val midX = (p0.x + p1.x) / 2f
                                    cubicTo(midX, p0.y, midX, p1.y, p1.x, p1.y)
                                }
                            }
                        } else null

                        val fillPath = if (linePath != null) {
                            Path().apply {
                                addPath(linePath)
                                lineTo(coords.last().x, topPad + chartH)
                                lineTo(coords.first().x, topPad + chartH)
                                close()
                            }
                        } else null

                        val areaBrush = Brush.verticalGradient(
                            colors = listOf(
                                CyberCyan.copy(alpha = 0.28f),
                                NeonRed.copy(alpha = 0.14f),
                                Color.Transparent
                            ),
                            startY = topPad,
                            endY = topPad + chartH
                        )
                        val strokeBrush = Brush.horizontalGradient(listOf(NeonRed, CyberCyan))

                        onDrawBehind {
                            for (g in 0..3) {
                                val y = topPad + chartH * (g / 3f)
                                drawLine(
                                    color = Color.White.copy(alpha = 0.08f),
                                    start = Offset(0f, y),
                                    end = Offset(w, y),
                                    strokeWidth = gridStroke
                                )
                            }
                            if (fillPath != null && linePath != null) {
                                drawPath(path = fillPath, brush = areaBrush)
                                drawPath(path = linePath, brush = strokeBrush, style = lineStroke)
                                coords.forEachIndexed { idx, pt ->
                                    val dayPoint = points[idx]
                                    if (dayPoint.isRestDay) {
                                        drawCircle(color = ApexGold.copy(alpha = 0.24f), radius = haloR, center = pt)
                                        drawCircle(color = SurfaceLighter, radius = coreR, center = pt)
                                        drawCircle(color = ApexGold, radius = coreR, center = pt, style = restRingStroke)
                                    } else {
                                        val nodeColor = if (idx == coords.lastIndex) ApexGold else CyberCyan
                                        drawCircle(color = nodeColor.copy(alpha = 0.35f), radius = haloR, center = pt)
                                        drawCircle(color = Color.White, radius = coreR, center = pt)
                                    }
                                }
                            }
                        }
                    }
            )

            // Day labels + scheduled consistency % (or REST on protected rest days)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                points.forEachIndexed { idx, pt ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        val valueText = when {
                            pt.isRestDay -> "REST"
                            pt.scheduled == 0 -> "—"
                            else -> "${(pt.scorePct * 100).toInt()}%"
                        }
                        Text(
                            text = valueText,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                            color = when {
                                pt.isRestDay -> ApexGold
                                idx == points.lastIndex -> ApexGold
                                else -> CyberCyan
                            }
                        )
                        Text(
                            text = pt.label,
                            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 10.sp),
                            color = if (idx == points.lastIndex) Color.White else OnBackgroundMuted
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DashboardEmptyGraphCard(
    onNavigateToCreate: () -> Unit
) {
    RgbNeonCard(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 18.dp,
        borderWidth = 1.6.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Timeline,
                contentDescription = null,
                tint = CyberCyan,
                modifier = Modifier.size(44.dp)
            )
            Text(
                text = "GRAPHS READY FOR DATA",
                style = MaterialTheme.typography.titleMedium,
                color = Color.White,
                textAlign = TextAlign.Center
            )
            Text(
                text = "Create your first habit or goal tracker and check off days to illuminate your progress graphs and 7-day momentum curve.",
                style = MaterialTheme.typography.bodyMedium,
                color = OnBackgroundMuted,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(4.dp))
            Button(
                onClick = onNavigateToCreate,
                colors = ButtonDefaults.buttonColors(
                    containerColor = CyberCyan,
                    contentColor = Color.Black
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.height(48.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Create Tracker", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun BodyWeightTrendCard(
    weightTracker: GoalWithProgress
) {
    val goal = weightTracker.goal
    val entries = weightTracker.weightEntries
    val displayed = entries.takeLast(8)
    val unit = goal.weightUnit
    val accent = HabitColors.getOrElse(goal.colorIndex) { CyberCyan }
    val latest = entries.lastOrNull()
    val first = entries.firstOrNull()
    val delta = if (latest != null && first != null && entries.size > 1) {
        latest.weight - first.weight
    } else null

    RgbNeonCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("body_weight_trend_card_${goal.id}"),
        cornerRadius = 18.dp,
        borderWidth = 1.8.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Default.MonitorWeight,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(22.dp)
                    )
                    Column {
                        Text(
                            text = "${goal.name.uppercase()} TREND",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${entries.size} weigh-in${if (entries.size == 1) "" else "s"} logged",
                            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                            color = OnBackgroundMuted
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(accent.copy(alpha = 0.16f))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = unit.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = accent
                    )
                }
            }

            // Summary KPI Row (Current / Change / Target)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(SurfaceLighter)
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "CURRENT",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                        color = OnBackgroundMuted
                    )
                    Text(
                        text = latest?.let { String.format(Locale.US, "%.1f %s", it.weight, unit) } ?: "-- $unit",
                        style = MaterialTheme.typography.titleLarge.copy(fontSize = 17.sp),
                        color = Color.White
                    )
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "CHANGE",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                        color = OnBackgroundMuted
                    )
                    val deltaText = delta?.let {
                        val sign = if (it > 0f) "+" else ""
                        String.format(Locale.US, "%s%.1f %s", sign, it, unit)
                    } ?: "—"
                    Text(
                        text = deltaText,
                        style = MaterialTheme.typography.labelLarge,
                        color = CyberCyan
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "TARGET",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                        color = OnBackgroundMuted
                    )
                    Text(
                        text = goal.targetWeight?.let { String.format(Locale.US, "%.1f %s", it, unit) } ?: "Open",
                        style = MaterialTheme.typography.labelLarge,
                        color = NeonRed
                    )
                }
            }

            if (displayed.isEmpty()) {
                Text(
                    text = "Log your first weigh-in on Home to plot your body weight trajectory here.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = OnBackgroundMuted,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp)
                )
            } else {
                val allValues = buildList {
                    displayed.forEach { add(it.weight) }
                    goal.targetWeight?.let { add(it) }
                }
                val rawMin = allValues.minOrNull() ?: 0f
                val rawMax = allValues.maxOrNull() ?: 100f
                val span = (rawMax - rawMin).coerceAtLeast(2f)
                val minVal = rawMin - span * 0.18f
                val maxVal = rawMax + span * 0.18f

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = String.format(Locale.US, "Max: %.1f %s", rawMax, unit),
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                        color = OnBackgroundMuted
                    )
                    goal.targetWeight?.let { target ->
                        Text(
                            text = String.format(Locale.US, "— — Target: %.1f %s", target, unit),
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                            color = NeonRed
                        )
                    }
                    Text(
                        text = String.format(Locale.US, "Min: %.1f %s", rawMin, unit),
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                        color = OnBackgroundMuted
                    )
                }

                // Weight Trajectory Line & Area Canvas (GPU-cached paths & gradients)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(150.dp)
                        .drawWithCache {
                            val w = size.width
                            val h = size.height
                            val topPad = 12.dp.toPx()
                            val bottomPad = 10.dp.toPx()
                            val chartH = h - topPad - bottomPad
                            val gridStroke = 1.dp.toPx()
                            val targetDash = PathEffect.dashPathEffect(floatArrayOf(12f, 8f))
                            val targetStroke = 1.6.dp.toPx()
                            val lineStroke = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                            val haloR = 7.dp.toPx()
                            val coreR = 3.5.dp.toPx()

                            fun yForWeight(weightVal: Float): Float {
                                val frac = ((weightVal - minVal) / (maxVal - minVal)).coerceIn(0f, 1f)
                                return topPad + chartH * (1f - frac)
                            }

                            val targetY = goal.targetWeight?.let { yForWeight(it) }
                            val coords = if (displayed.size == 1) {
                                listOf(Offset(w / 2f, yForWeight(displayed[0].weight)))
                            } else {
                                val stepX = w / (displayed.size - 1).toFloat()
                                displayed.mapIndexed { idx, entry ->
                                    Offset(idx * stepX, yForWeight(entry.weight))
                                }
                            }

                            val linePath = if (coords.size >= 2) {
                                Path().apply {
                                    moveTo(coords.first().x, coords.first().y)
                                    for (i in 0 until coords.size - 1) {
                                        val p0 = coords[i]
                                        val p1 = coords[i + 1]
                                        val midX = (p0.x + p1.x) / 2f
                                        cubicTo(midX, p0.y, midX, p1.y, p1.x, p1.y)
                                    }
                                }
                            } else null

                            val fillPath = if (linePath != null) {
                                Path().apply {
                                    addPath(linePath)
                                    lineTo(coords.last().x, topPad + chartH)
                                    lineTo(coords.first().x, topPad + chartH)
                                    close()
                                }
                            } else null

                            val areaBrush = Brush.verticalGradient(
                                colors = listOf(
                                    CyberCyan.copy(alpha = 0.3f),
                                    NeonRed.copy(alpha = 0.12f),
                                    Color.Transparent
                                ),
                                startY = topPad,
                                endY = topPad + chartH
                            )
                            val strokeBrush = Brush.horizontalGradient(listOf(NeonRed, CyberCyan))

                            onDrawBehind {
                                for (g in 0..3) {
                                    val y = topPad + chartH * (g / 3f)
                                    drawLine(
                                        color = Color.White.copy(alpha = 0.08f),
                                        start = Offset(0f, y),
                                        end = Offset(w, y),
                                        strokeWidth = gridStroke
                                    )
                                }
                                if (targetY != null) {
                                    drawLine(
                                        color = NeonRed.copy(alpha = 0.75f),
                                        start = Offset(0f, targetY),
                                        end = Offset(w, targetY),
                                        strokeWidth = targetStroke,
                                        pathEffect = targetDash
                                    )
                                }
                                if (fillPath != null && linePath != null) {
                                    drawPath(path = fillPath, brush = areaBrush)
                                    drawPath(path = linePath, brush = strokeBrush, style = lineStroke)
                                }
                                coords.forEachIndexed { idx, pt ->
                                    val glowColor = if (idx == coords.lastIndex) NeonRed else CyberCyan
                                    drawCircle(color = glowColor.copy(alpha = 0.35f), radius = haloR, center = pt)
                                    drawCircle(color = Color.White, radius = coreR, center = pt)
                                }
                            }
                        }
                )

                // X-axis weight + date labels
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = if (displayed.size == 1) {
                        Arrangement.Center
                    } else {
                        Arrangement.SpaceBetween
                    }
                ) {
                    displayed.forEachIndexed { idx, entry ->
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = String.format(Locale.US, "%.1f", entry.weight),
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                color = if (idx == displayed.lastIndex) NeonRed else CyberCyan
                            )
                            Text(
                                text = formatDateLabel(entry.date),
                                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 9.sp),
                                color = if (idx == displayed.lastIndex) Color.White else OnBackgroundMuted
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Computes the longest consecutive streak of completed SCHEDULED active days for a tracker.
 * Planned Rest Days (e.g., Sundays off) sit cleanly between scheduled workout days and NEVER
 * break an unbroken streak!
 */
private fun computeLongestScheduledStreak(item: GoalWithProgress): Int {
    if (item.completedDays.isEmpty()) return 0
    if (item.goal.isWeightTracker || item.goal.isSingular || item.scheduledDayIndices.isEmpty()) {
        val sorted = item.completedDays.sorted()
        var best = 1
        var current = 1
        for (i in 1 until sorted.size) {
            if (sorted[i] == sorted[i - 1] + 1) {
                current++
                if (current > best) best = current
            } else {
                current = 1
            }
        }
        return best
    }

    var best = 0
    var current = 0
    for (scheduledIdx in item.scheduledDayIndices) {
        if (scheduledIdx in item.completedDays) {
            current++
            if (current > best) best = current
        } else {
            current = 0
        }
    }
    return best
}

/**
 * Computes 7-day scheduled consistency % so planned Rest Days (e.g., Sundays off from Gym)
 * NEVER cause an artificial dip to 0% on the Dashboard momentum curve:
 * - On days with scheduled habits: `completed / scheduled` (100% if all scheduled habits are hit).
 * - On pure Rest Days (active habits exist across this date, but all of them have today marked
 *   as a Rest Day): smoothly bridges across the surrounding active consistency and displays "REST".
 */
private fun computeLast7DaysMomentum(goalsWithProgress: List<GoalWithProgress>): List<DailyMomentumPoint> {
    val today = LocalDate.now()
    val dates = (6 downTo 0).map { daysAgo -> today.minusDays(daysAgo.toLong()) }

    val rawPoints = dates.mapIndexed { idx, d ->
        var scheduled = 0
        var completed = 0
        var hasHabitInRangeResting = false

        for (item in goalsWithProgress) {
            val goal = item.goal
            if (goal.isWeightTracker) {
                if (item.weightEntries.any { it.date == d.toString() }) {
                    scheduled++
                    completed++
                }
            } else if (goal.isSingular) {
                val start = try { LocalDate.parse(goal.startDate) } catch (_: Exception) { null }
                if (start == d && 0 in item.completedDays) {
                    scheduled++
                    completed++
                }
            } else {
                val start = try { LocalDate.parse(goal.startDate) } catch (_: Exception) { null }
                val end = try { LocalDate.parse(goal.endDate) } catch (_: Exception) { null }
                if (start != null && end != null && !d.isBefore(start) && !d.isAfter(end)) {
                    if (WeekdaySchedule.isActive(goal.activeDaysMask, d.dayOfWeek)) {
                        scheduled++
                        val dayIdx = ChronoUnit.DAYS.between(start, d).toInt()
                        if (dayIdx in item.completedDays) {
                            completed++
                        }
                    } else {
                        hasHabitInRangeResting = true
                    }
                }
            }
        }

        val isRestDay = scheduled == 0 && hasHabitInRangeResting
        val rawScore = if (scheduled > 0) (completed.toFloat() / scheduled.toFloat()).coerceIn(0f, 1f) else 0f
        val label = if (idx == dates.lastIndex) "TODAY" else d.dayOfWeek.name.take(3)
        DailyMomentumPoint(
            label = label,
            completed = completed,
            scheduled = scheduled,
            scorePct = rawScore,
            isRestDay = isRestDay
        )
    }

    // Smoothly bridge pure Rest Days so taking a planned Sunday rest never creates a false dip
    return rawPoints.mapIndexed { idx, pt ->
        if (!pt.isRestDay) {
            pt
        } else {
            val prevActive = rawPoints.take(idx).lastOrNull { it.scheduled > 0 }?.scorePct
            val nextActive = rawPoints.drop(idx + 1).firstOrNull { it.scheduled > 0 }?.scorePct
            val bridgedScore = when {
                prevActive != null && nextActive != null -> (prevActive + nextActive) * 0.5f
                prevActive != null -> prevActive
                nextActive != null -> nextActive
                else -> 1f
            }
            pt.copy(scorePct = bridgedScore)
        }
    }
}
