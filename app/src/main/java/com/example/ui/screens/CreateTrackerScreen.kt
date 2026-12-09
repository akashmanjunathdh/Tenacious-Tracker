package com.example.ui.screens

import android.app.DatePickerDialog
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.MonitorWeight
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.WeekdaySchedule
import com.example.ui.GoalWithProgress
import com.example.ui.components.PriorityLevel
import com.example.ui.components.RgbNeonCard
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.HabitColors
import com.example.ui.theme.NeonRed
import com.example.ui.theme.OnBackgroundMuted
import com.example.ui.theme.SurfaceDark
import com.example.ui.theme.SurfaceLighter
import java.time.LocalDate
import java.util.Calendar
import java.util.Locale

private enum class TrackerMode(val label: String, val tag: String) {
    HABIT("Habit", "mode_multi_day_habit"),
    SINGULAR("Goal", "mode_singular_goal"),
    WEIGHT("Weight", "mode_weight_tracker")
}

@Composable
fun CreateTrackerScreen(
    goalsWithProgress: List<GoalWithProgress>,
    onCreateGoal: (name: String, startDate: String, endDate: String, colorIndex: Int, isSingular: Boolean, priority: Int, lockToCurrentDate: Boolean, activeDaysMask: Int) -> Unit,
    onCreateWeightTracker: (name: String, unit: String, startWeight: Float?, targetWeight: Float?, colorIndex: Int, priority: Int) -> Unit,
    onUpdatePriority: (Long, Int) -> Unit,
    onUpdateDateLock: (Long, Boolean) -> Unit,
    onMoveGoal: (Long, Boolean) -> Unit,
    onDeleteGoal: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    var name by remember { mutableStateOf("") }
    var startDate by remember { mutableStateOf(LocalDate.now().toString()) }
    var endDate by remember { mutableStateOf(LocalDate.now().plusDays(6).toString()) }
    var colorIndex by remember { mutableIntStateOf(4) } // Cobalt Blue default
    var trackerMode by remember { mutableStateOf(TrackerMode.HABIT) }
    var lockToCurrentDate by remember { mutableStateOf(true) }
    var activeDaysMask by remember { mutableIntStateOf(WeekdaySchedule.ALL_DAYS_MASK) }
    var weightUnit by remember { mutableStateOf("kg") }
    var startWeightText by remember { mutableStateOf("") }
    var targetWeightText by remember { mutableStateOf("") }
    var selectedPriority by remember { mutableIntStateOf(PriorityLevel.HIGH.value) }
    var goalToDelete by remember { mutableStateOf<GoalWithProgress?>(null) }

    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val activeAccent = HabitColors.getOrElse(colorIndex) { HabitColors[0] }
    val scheduledActiveDaysCount = remember(startDate, endDate, activeDaysMask) {
        WeekdaySchedule.scheduledDayIndices(startDate, endDate, activeDaysMask).size
    }

    fun showDatePicker(initialDateStr: String, onDateSet: (String) -> Unit) {
        val calendar = Calendar.getInstance()
        try {
            val parsed = LocalDate.parse(initialDateStr)
            calendar.set(Calendar.YEAR, parsed.year)
            calendar.set(Calendar.MONTH, parsed.monthValue - 1)
            calendar.set(Calendar.DAY_OF_MONTH, parsed.dayOfMonth)
        } catch (_: Exception) {
        }

        DatePickerDialog(
            context,
            { _, year, month, dayOfMonth ->
                val selected = LocalDate.of(year, month + 1, dayOfMonth)
                onDateSet(selected.toString())
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("create_tracker_screen"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "FORGE NEW TRACKER",
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color.White
                )
                Text(
                    text = "Create habits, goals, or body weight trackers, and control priority order.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = OnBackgroundMuted
                )
            }
        }

        item {
            RgbNeonCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("creator_form_card"),
                cornerRadius = 20.dp,
                borderWidth = 2.dp,
                accentHint = activeAccent
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(18.dp)
                ) {
                    // 3-Way Segmented Tracker Mode Selector: Habit | Goal | Weight
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(12.dp))
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        TrackerMode.entries.forEach { mode ->
                            val isSelected = trackerMode == mode
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (isSelected) activeAccent else Color.Transparent)
                                    .clickable {
                                        trackerMode = mode
                                        if (mode == TrackerMode.WEIGHT && name.isBlank()) {
                                            name = "Body Weight"
                                        }
                                    }
                                    .padding(vertical = 12.dp)
                                    .testTag(mode.tag),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = mode.label,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) Color.Black else OnBackgroundMuted
                                )
                            }
                        }
                    }

                    // Tracker Name Input
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = {
                            Text(
                                when (trackerMode) {
                                    TrackerMode.HABIT -> "Habit Name"
                                    TrackerMode.SINGULAR -> "Singular Goal / Milestone Name"
                                    TrackerMode.WEIGHT -> "Weight Tracker Name"
                                }
                            )
                        },
                        placeholder = {
                            Text(
                                when (trackerMode) {
                                    TrackerMode.HABIT -> "e.g. Train 45 mins, Read 20 pages"
                                    TrackerMode.SINGULAR -> "e.g. Launch app, Complete 10K run"
                                    TrackerMode.WEIGHT -> "e.g. Body Weight, Lean Cut"
                                }
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("goal_name_input"),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = activeAccent,
                            cursorColor = activeAccent,
                            focusedLabelColor = activeAccent,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        ),
                        shape = RoundedCornerShape(12.dp)
                    )

                    when (trackerMode) {
                        TrackerMode.HABIT -> {
                            // Start & End Date Pickers
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(12.dp))
                                        .border(
                                            1.dp,
                                            activeAccent.copy(alpha = 0.4f),
                                            RoundedCornerShape(12.dp)
                                        )
                                        .clickable { showDatePicker(startDate) { startDate = it } }
                                        .padding(horizontal = 14.dp, vertical = 14.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.CalendarToday,
                                            contentDescription = null,
                                            tint = activeAccent,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Column {
                                            Text(
                                                text = "Start Date",
                                                fontSize = 11.sp,
                                                color = OnBackgroundMuted
                                            )
                                            Text(
                                                text = formatDateLabel(startDate),
                                                fontSize = 14.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = Color.White
                                            )
                                        }
                                    }
                                }

                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(12.dp))
                                        .border(
                                            1.dp,
                                            activeAccent.copy(alpha = 0.4f),
                                            RoundedCornerShape(12.dp)
                                        )
                                        .clickable { showDatePicker(endDate) { endDate = it } }
                                        .padding(horizontal = 14.dp, vertical = 14.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Flag,
                                            contentDescription = null,
                                            tint = activeAccent,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Column {
                                            Text(
                                                text = "End Date",
                                                fontSize = 11.sp,
                                                color = OnBackgroundMuted
                                            )
                                            Text(
                                                text = formatDateLabel(endDate),
                                                fontSize = 14.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = Color.White
                                            )
                                        }
                                    }
                                }
                            }

                            // Quick Duration Presets
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                listOf(7, 14, 30).forEach { days ->
                                    AssistChip(
                                        onClick = {
                                            val start = LocalDate.now()
                                            val end = start.plusDays((days - 1).toLong())
                                            startDate = start.toString()
                                            endDate = end.toString()
                                        },
                                        label = { Text("$days Days") },
                                        colors = AssistChipDefaults.assistChipColors(
                                            labelColor = Color.White
                                        ),
                                        border = BorderStroke(1.dp, activeAccent.copy(alpha = 0.4f)),
                                        shape = RoundedCornerShape(10.dp)
                                    )
                                }
                            }

                            // Active Days of Week Selector (Su Mo Tu We Th Fr Sa) — unselected days are Rest Days
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "ACTIVE DAYS OF WEEK",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = OnBackgroundMuted
                                    )
                                    val restSummary = WeekdaySchedule.formatRestSummary(activeDaysMask)
                                    Text(
                                        text = if (restSummary != null) {
                                            "$scheduledActiveDaysCount active · $restSummary"
                                        } else {
                                            "$scheduledActiveDaysCount active · Every day"
                                        },
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                                        color = if (scheduledActiveDaysCount > 0) activeAccent else NeonRed
                                    )
                                }

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("weekday_selector_row"),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    WeekdaySchedule.ORDERED_SLOTS.forEach { slot ->
                                        val isActiveDay = (activeDaysMask and slot.bit) != 0
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(48.dp)
                                                .clip(RoundedCornerShape(11.dp))
                                                .background(
                                                    if (isActiveDay) activeAccent
                                                    else SurfaceLighter
                                                )
                                                .border(
                                                    width = if (isActiveDay) 1.5.dp else 1.dp,
                                                    color = if (isActiveDay) Color.White.copy(alpha = 0.6f)
                                                    else Color.White.copy(alpha = 0.12f),
                                                    shape = RoundedCornerShape(11.dp)
                                                )
                                                .clickable {
                                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                    activeDaysMask = WeekdaySchedule.toggleBit(activeDaysMask, slot.bit)
                                                }
                                                .testTag("weekday_chip_${slot.shortLabel.lowercase(Locale.US)}"),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = slot.shortLabel,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Black,
                                                color = if (isActiveDay) Color.Black else OnBackgroundMuted
                                            )
                                        }
                                    }
                                }

                                // Quick Schedule Presets (Every Day | Mon–Sat | Weekdays)
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    listOf(
                                        "Every Day" to WeekdaySchedule.ALL_DAYS_MASK,
                                        "Mon–Sat" to WeekdaySchedule.MON_TO_SAT_MASK,
                                        "Weekdays" to WeekdaySchedule.WEEKDAYS_MASK
                                    ).forEach { (label, presetMask) ->
                                        val isPresetActive = activeDaysMask == presetMask
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .clip(RoundedCornerShape(9.dp))
                                                .background(
                                                    if (isPresetActive) activeAccent.copy(alpha = 0.18f)
                                                    else Color.Transparent
                                                )
                                                .border(
                                                    width = 1.dp,
                                                    color = if (isPresetActive) activeAccent.copy(alpha = 0.75f)
                                                    else Color.White.copy(alpha = 0.12f),
                                                    shape = RoundedCornerShape(9.dp)
                                                )
                                                .clickable {
                                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                    activeDaysMask = presetMask
                                                }
                                                .padding(vertical = 7.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = label,
                                                fontSize = 11.sp,
                                                fontWeight = if (isPresetActive) FontWeight.Bold else FontWeight.Medium,
                                                color = if (isPresetActive) activeAccent else OnBackgroundMuted
                                            )
                                        }
                                    }
                                }

                                if (scheduledActiveDaysCount == 0) {
                                    Text(
                                        text = "No selected weekdays fall between Start Date and End Date — select a matching day or widen the date range.",
                                        style = MaterialTheme.typography.bodyMedium.copy(fontSize = 11.sp),
                                        color = NeonRed
                                    )
                                }
                            }

                            // Date Lock Option: Today Only vs Any Date (Flexible)
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    text = "DATE CHECK-IN MODE",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = OnBackgroundMuted
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    // Option 1: Date Lock (Today Only)
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(
                                                if (lockToCurrentDate) activeAccent.copy(alpha = 0.22f)
                                                else SurfaceLighter
                                            )
                                            .border(
                                                width = if (lockToCurrentDate) 1.6.dp else 1.dp,
                                                color = if (lockToCurrentDate) activeAccent else Color.White.copy(alpha = 0.1f),
                                                shape = RoundedCornerShape(12.dp)
                                            )
                                            .clickable { lockToCurrentDate = true }
                                            .padding(horizontal = 10.dp, vertical = 12.dp)
                                            .testTag("date_lock_today_only"),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Lock,
                                                    contentDescription = null,
                                                    tint = if (lockToCurrentDate) activeAccent else OnBackgroundMuted,
                                                    modifier = Modifier.size(14.dp)
                                                )
                                                Text(
                                                    text = "Date Lock",
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = if (lockToCurrentDate) activeAccent else Color.White
                                                )
                                            }
                                            Text(
                                                text = "Today only",
                                                fontSize = 10.sp,
                                                color = OnBackgroundMuted
                                            )
                                        }
                                    }

                                    // Option 2: Flexible (Any Date)
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(
                                                if (!lockToCurrentDate) activeAccent.copy(alpha = 0.22f)
                                                else SurfaceLighter
                                            )
                                            .border(
                                                width = if (!lockToCurrentDate) 1.6.dp else 1.dp,
                                                color = if (!lockToCurrentDate) activeAccent else Color.White.copy(alpha = 0.1f),
                                                shape = RoundedCornerShape(12.dp)
                                            )
                                            .clickable { lockToCurrentDate = false }
                                            .padding(horizontal = 10.dp, vertical = 12.dp)
                                            .testTag("date_lock_any_date"),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.LockOpen,
                                                    contentDescription = null,
                                                    tint = if (!lockToCurrentDate) activeAccent else OnBackgroundMuted,
                                                    modifier = Modifier.size(14.dp)
                                                )
                                                Text(
                                                    text = "Flexible",
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = if (!lockToCurrentDate) activeAccent else Color.White
                                                )
                                            }
                                            Text(
                                                text = "Past & future editable",
                                                fontSize = 10.sp,
                                                color = OnBackgroundMuted
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        TrackerMode.WEIGHT -> {
                            // Unit Toggle (KG / LBS)
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    text = "WEIGHT UNIT",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = OnBackgroundMuted
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    listOf("kg" to "Kilograms (kg)", "lbs" to "Pounds (lbs)").forEach { (unit, label) ->
                                        val selected = weightUnit == unit
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(if (selected) activeAccent.copy(alpha = 0.22f) else SurfaceLighter)
                                                .border(
                                                    width = if (selected) 1.5.dp else 1.dp,
                                                    color = if (selected) activeAccent else Color.White.copy(alpha = 0.1f),
                                                    shape = RoundedCornerShape(10.dp)
                                                )
                                                .clickable { weightUnit = unit }
                                                .padding(vertical = 12.dp)
                                                .testTag("weight_unit_$unit"),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = label,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (selected) activeAccent else OnBackgroundMuted
                                            )
                                        }
                                    }
                                }
                            }

                            // Starting Weight & Target Weight Fields
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                OutlinedTextField(
                                    value = startWeightText,
                                    onValueChange = { input ->
                                        if (input.isEmpty() || input.matches(Regex("^\\d*\\.?\\d{0,1}$"))) {
                                            startWeightText = input
                                        }
                                    },
                                    label = { Text("Current ($weightUnit)") },
                                    placeholder = { Text(if (weightUnit == "kg") "78.5" else "172.0") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    singleLine = true,
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("start_weight_input"),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = activeAccent,
                                        cursorColor = activeAccent,
                                        focusedLabelColor = activeAccent,
                                        focusedTextColor = Color.White,
                                        unfocusedTextColor = Color.White
                                    ),
                                    shape = RoundedCornerShape(12.dp)
                                )

                                OutlinedTextField(
                                    value = targetWeightText,
                                    onValueChange = { input ->
                                        if (input.isEmpty() || input.matches(Regex("^\\d*\\.?\\d{0,1}$"))) {
                                            targetWeightText = input
                                        }
                                    },
                                    label = { Text("Target ($weightUnit)") },
                                    placeholder = { Text(if (weightUnit == "kg") "72.0" else "160.0") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    singleLine = true,
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("target_weight_input"),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = activeAccent,
                                        cursorColor = activeAccent,
                                        focusedLabelColor = activeAccent,
                                        focusedTextColor = Color.White,
                                        unfocusedTextColor = Color.White
                                    ),
                                    shape = RoundedCornerShape(12.dp)
                                )
                            }
                        }

                        TrackerMode.SINGULAR -> Unit
                    }

                    // Priority Level Selector (P1 Critical -> P4 Low)
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = "PRIORITY ORDER",
                            style = MaterialTheme.typography.labelSmall,
                            color = OnBackgroundMuted
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            PriorityLevel.entries.forEach { level ->
                                val isSelected = selectedPriority == level.value
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(
                                            if (isSelected) level.color.copy(alpha = 0.24f)
                                            else SurfaceLighter
                                        )
                                        .border(
                                            width = if (isSelected) 1.6.dp else 1.dp,
                                            color = if (isSelected) level.color else level.color.copy(alpha = 0.25f),
                                            shape = RoundedCornerShape(10.dp)
                                        )
                                        .clickable { selectedPriority = level.value }
                                        .padding(vertical = 10.dp)
                                        .testTag("create_priority_${level.value}"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        Text(
                                            text = level.shortCode,
                                            style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp),
                                            color = if (isSelected) level.color else Color.White
                                        )
                                        Text(
                                            text = level.label,
                                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp),
                                            color = if (isSelected) Color.White else OnBackgroundMuted
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Diverse Neon Accent Color Picker
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = "AURA ACCENT COLOR",
                            style = MaterialTheme.typography.labelSmall,
                            color = OnBackgroundMuted
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            HabitColors.forEachIndexed { index, color ->
                                val isSelected = index == colorIndex
                                val borderStroke = if (isSelected) {
                                    BorderStroke(2.5.dp, Color.White)
                                } else {
                                    BorderStroke(1.dp, color.copy(alpha = 0.4f))
                                }
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(CircleShape)
                                        .clickable { colorIndex = index }
                                        .padding(4.dp)
                                        .clip(CircleShape)
                                        .background(color)
                                        .border(borderStroke, CircleShape)
                                        .testTag("color_swatch_$index")
                                ) {
                                    if (isSelected) {
                                        Icon(
                                            imageVector = Icons.Default.Check,
                                            contentDescription = "Selected accent color",
                                            tint = Color.Black,
                                            modifier = Modifier
                                                .size(20.dp)
                                                .align(Alignment.Center)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    // Primary Create Button
                    Button(
                        onClick = {
                            if (name.isNotBlank()) {
                                when (trackerMode) {
                                    TrackerMode.WEIGHT -> {
                                        onCreateWeightTracker(
                                            name.trim(),
                                            weightUnit,
                                            startWeightText.toFloatOrNull(),
                                            targetWeightText.toFloatOrNull(),
                                            colorIndex,
                                            selectedPriority
                                        )
                                        name = ""
                                        startWeightText = ""
                                        targetWeightText = ""
                                    }

                                    TrackerMode.HABIT, TrackerMode.SINGULAR -> {
                                        onCreateGoal(
                                            name.trim(),
                                            startDate,
                                            endDate,
                                            colorIndex,
                                            trackerMode == TrackerMode.SINGULAR,
                                            selectedPriority,
                                            lockToCurrentDate,
                                            activeDaysMask
                                        )
                                        name = ""
                                    }
                                }
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("add_goal_button"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = activeAccent,
                            contentColor = Color.Black
                        ),
                        shape = RoundedCornerShape(14.dp),
                        enabled = name.isNotBlank() && (trackerMode != TrackerMode.HABIT || scheduledActiveDaysCount > 0)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = if (trackerMode == TrackerMode.WEIGHT) {
                                    Icons.Default.MonitorWeight
                                } else {
                                    Icons.Default.Add
                                },
                                contentDescription = null,
                                modifier = Modifier.size(22.dp)
                            )
                            Text(
                                text = when (trackerMode) {
                                    TrackerMode.HABIT -> "CREATE HABIT TRACKER"
                                    TrackerMode.SINGULAR -> "CREATE SINGULAR GOAL"
                                    TrackerMode.WEIGHT -> "CREATE WEIGHT TRACKER"
                                },
                                fontWeight = FontWeight.Black,
                                letterSpacing = 0.8.sp,
                                fontSize = 14.sp
                            )
                        }
                    }
                }
            }
        }

        // Priority Order, Reorder & Delete Activities Section (Create Tab Only)
        if (goalsWithProgress.isNotEmpty()) {
            item {
                Column(
                    modifier = Modifier.padding(top = 4.dp, start = 4.dp, end = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = "PRIORITY ORDER & MANAGE",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White
                    )
                    Text(
                        text = "Change priority or move tasks up/down — Home updates in this exact order.",
                        style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                        color = OnBackgroundMuted
                    )
                }
            }

            itemsIndexed(goalsWithProgress, key = { _, item -> "manage_${item.goal.id}" }) { index, item ->
                val accent = HabitColors.getOrElse(item.goal.colorIndex) { HabitColors[0] }
                val isFirst = index == 0
                val isLast = index == goalsWithProgress.lastIndex

                RgbNeonCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("manage_goal_row_${item.goal.id}"),
                    cornerRadius = 16.dp,
                    borderWidth = 1.5.dp
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(30.dp)
                                        .clip(CircleShape)
                                        .background(accent.copy(alpha = 0.18f))
                                        .border(1.dp, accent.copy(alpha = 0.65f), CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "#${index + 1}",
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                        color = accent
                                    )
                                }

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = item.goal.name,
                                        style = MaterialTheme.typography.titleLarge.copy(fontSize = 15.sp),
                                        color = Color.White,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    val subtitle = when {
                                        item.goal.isWeightTracker -> {
                                            val latest = item.weightEntries.lastOrNull()?.weight
                                            val latestStr = latest?.let {
                                                String.format(Locale.US, "%.1f %s", it, item.goal.weightUnit)
                                            } ?: "No logs yet"
                                            "Weight Tracker · $latestStr · ${item.weightEntries.size} logs"
                                        }
                                        item.goal.isSingular -> {
                                            "Singular Goal · ${if (item.completedDays.contains(0)) "Completed" else "Pending"}"
                                        }
                                        else -> {
                                            val scheduleTag = WeekdaySchedule.formatSummary(item.goal.activeDaysMask)
                                            "${formatDateLabel(item.goal.startDate)} — ${formatDateLabel(item.goal.endDate)} · $scheduleTag · ${(item.progressPercentage * 100).toInt()}%"
                                        }
                                    }
                                    Text(
                                        text = subtitle,
                                        style = MaterialTheme.typography.bodyMedium.copy(fontSize = 11.sp),
                                        color = OnBackgroundMuted
                                    )
                                }
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                IconButton(
                                    onClick = { onMoveGoal(item.goal.id, true) },
                                    enabled = !isFirst,
                                    modifier = Modifier
                                        .size(44.dp)
                                        .testTag("move_up_goal_${item.goal.id}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.ArrowUpward,
                                        contentDescription = "Move activity up",
                                        tint = if (!isFirst) CyberCyan else OnBackgroundMuted.copy(alpha = 0.3f),
                                        modifier = Modifier.size(20.dp)
                                    )
                                }

                                IconButton(
                                    onClick = { onMoveGoal(item.goal.id, false) },
                                    enabled = !isLast,
                                    modifier = Modifier
                                        .size(44.dp)
                                        .testTag("move_down_goal_${item.goal.id}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.ArrowDownward,
                                        contentDescription = "Move activity down",
                                        tint = if (!isLast) CyberCyan else OnBackgroundMuted.copy(alpha = 0.3f),
                                        modifier = Modifier.size(20.dp)
                                    )
                                }

                                IconButton(
                                    onClick = { goalToDelete = item },
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(CircleShape)
                                        .background(NeonRed.copy(alpha = 0.14f))
                                        .testTag("delete_goal_button_${item.goal.id}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Delete,
                                        contentDescription = stringResource(R.string.cd_delete_goal),
                                        tint = NeonRed,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }

                        // Inline Priority Pills (P1 Critical -> P4 Low)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            PriorityLevel.entries.forEach { level ->
                                val isCurrent = item.goal.priority == level.value
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(
                                            if (isCurrent) level.color.copy(alpha = 0.25f)
                                            else SurfaceLighter
                                        )
                                        .border(
                                            width = if (isCurrent) 1.4.dp else 1.dp,
                                            color = if (isCurrent) level.color else Color.White.copy(alpha = 0.08f),
                                            shape = RoundedCornerShape(8.dp)
                                        )
                                        .clickable { onUpdatePriority(item.goal.id, level.value) }
                                        .padding(vertical = 8.dp)
                                        .testTag("goal_${item.goal.id}_priority_${level.value}"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "${level.shortCode} ${level.label}",
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp),
                                        color = if (isCurrent) level.color else OnBackgroundMuted,
                                        maxLines = 1
                                    )
                                }
                            }
                        }

                        // Inline Date Lock Toggle for Multi-Day Habits (Today Only vs Any Date)
                        if (!item.goal.isSingular && !item.goal.isWeightTracker) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                val isLocked = item.goal.lockToCurrentDate
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (isLocked) CyberCyan.copy(alpha = 0.20f) else SurfaceLighter)
                                        .border(
                                            width = if (isLocked) 1.3.dp else 1.dp,
                                            color = if (isLocked) CyberCyan else Color.White.copy(alpha = 0.08f),
                                            shape = RoundedCornerShape(8.dp)
                                        )
                                        .clickable { onUpdateDateLock(item.goal.id, true) }
                                        .padding(vertical = 8.dp)
                                        .testTag("goal_${item.goal.id}_lock_true"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Lock,
                                            contentDescription = null,
                                            tint = if (isLocked) CyberCyan else OnBackgroundMuted,
                                            modifier = Modifier.size(12.dp)
                                        )
                                        Text(
                                            text = "DATE LOCK (TODAY)",
                                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp),
                                            color = if (isLocked) CyberCyan else OnBackgroundMuted
                                        )
                                    }
                                }

                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (!isLocked) accent.copy(alpha = 0.20f) else SurfaceLighter)
                                        .border(
                                            width = if (!isLocked) 1.3.dp else 1.dp,
                                            color = if (!isLocked) accent else Color.White.copy(alpha = 0.08f),
                                            shape = RoundedCornerShape(8.dp)
                                        )
                                        .clickable { onUpdateDateLock(item.goal.id, false) }
                                        .padding(vertical = 8.dp)
                                        .testTag("goal_${item.goal.id}_lock_false"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.LockOpen,
                                            contentDescription = null,
                                            tint = if (!isLocked) accent else OnBackgroundMuted,
                                            modifier = Modifier.size(12.dp)
                                        )
                                        Text(
                                            text = "FLEXIBLE (ANY DATE)",
                                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp),
                                            color = if (!isLocked) accent else OnBackgroundMuted
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(12.dp)) }
    }

    goalToDelete?.let { target ->
        AlertDialog(
            onDismissRequest = { goalToDelete = null },
            title = { Text(text = "Delete Activity", style = MaterialTheme.typography.titleMedium) },
            text = {
                Text(
                    text = "Are you sure you want to delete \"${target.goal.name}\" and all of its logged progress? This cannot be undone.",
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeleteGoal(target.goal.id)
                        goalToDelete = null
                    }
                ) {
                    Text(text = "Delete", color = NeonRed, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { goalToDelete = null }) {
                    Text(text = "Cancel", color = Color.White)
                }
            },
            shape = RoundedCornerShape(18.dp),
            containerColor = SurfaceDark
        )
    }
}
