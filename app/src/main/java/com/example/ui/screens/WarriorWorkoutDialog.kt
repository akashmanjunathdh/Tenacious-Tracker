package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.audio.CombatUiSfx
import com.example.audio.UiCombatSfxPlayer
import com.example.ui.components.FastDrawableImage
import com.example.ui.components.RgbNeonCard
import com.example.ui.theme.BackgroundDark
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.NeonRed
import com.example.ui.theme.OnBackgroundMuted
import com.example.ui.theme.SurfaceDark
import com.example.ui.theme.TitanEmerald

/**
 * Reusable Gym Mode (Equipment) vs Home Mode (Floor Only) segmented switcher.
 */
@Composable
fun WorkoutModeSwitcher(
    selectedMode: WorkoutMode,
    onSelectMode: (WorkoutMode) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(SurfaceDark)
            .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(16.dp))
            .padding(5.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        WorkoutMode.entries.forEach { mode ->
            val isSelected = mode == selectedMode
            val accent = if (mode == WorkoutMode.GYM) ElectricBlue else NeonRed
            Row(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (isSelected) accent.copy(alpha = 0.24f) else Color.Transparent)
                    .border(
                        width = if (isSelected) 1.4.dp else 0.dp,
                        color = if (isSelected) accent else Color.Transparent,
                        shape = RoundedCornerShape(12.dp)
                    )
                    .clickable {
                        if (selectedMode != mode) {
                            onSelectMode(mode)
                        }
                    }
                    .padding(vertical = 11.dp, horizontal = 8.dp)
                    .testTag("workout_mode_${mode.name.lowercase()}"),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = if (mode == WorkoutMode.GYM) {
                        Icons.Default.FitnessCenter
                    } else {
                        Icons.Default.Home
                    },
                    contentDescription = null,
                    tint = if (isSelected) accent else OnBackgroundMuted,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = mode.label,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Black
                        ),
                        color = if (isSelected) Color.White else OnBackgroundMuted
                    )
                    Text(
                        text = mode.subtitle,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                        color = if (isSelected) accent else OnBackgroundMuted.copy(alpha = 0.75f)
                    )
                }
            }
        }
    }
}

/**
 * Reusable equipment context + session completion progress header.
 */
@Composable
fun WorkoutProgressBanner(
    warrior: FitnessArchetype,
    selectedMode: WorkoutMode,
    completedCount: Int,
    totalCount: Int,
    onReset: () -> Unit,
    modifier: Modifier = Modifier
) {
    val modeAccent by animateColorAsState(
        targetValue = if (selectedMode == WorkoutMode.GYM) ElectricBlue else NeonRed,
        label = "workout_progress_accent"
    )
    val progressFraction = if (totalCount > 0) completedCount.toFloat() / totalCount.toFloat() else 0f

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (selectedMode == WorkoutMode.GYM) {
                    "EQUIPMENT: ${warrior.gymEquipmentSummary}"
                } else {
                    "SETUP: ${warrior.homeEquipmentSummary}"
                },
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 9.5.sp,
                    fontWeight = FontWeight.Bold
                ),
                color = CyberCyan,
                modifier = Modifier.weight(1f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "$completedCount / $totalCount DONE",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Black
                    ),
                    color = if (completedCount == totalCount && totalCount > 0) TitanEmerald else Color.White
                )
                if (completedCount > 0) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color.White.copy(alpha = 0.08f))
                            .clickable { onReset() }
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                            .testTag("reset_workout_progress"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Reset checked exercises",
                            tint = OnBackgroundMuted,
                            modifier = Modifier.size(12.dp)
                        )
                        Text(
                            text = "RESET",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.5.sp),
                            color = OnBackgroundMuted
                        )
                    }
                }
            }
        }

        LinearProgressIndicator(
            progress = { progressFraction },
            color = if (completedCount == totalCount && totalCount > 0) TitanEmerald else modeAccent,
            trackColor = Color.White.copy(alpha = 0.10f),
            modifier = Modifier
                .fillMaxWidth()
                .height(5.dp)
                .clip(RoundedCornerShape(4.dp))
        )
    }
}

/**
 * Interactive checkable exercise card used both inline in TitanGymScreen and in WarriorWorkoutDialog.
 */
@Composable
fun ExerciseWorkoutCard(
    index: Int,
    exercise: WorkoutExercise,
    accent: Color,
    isDone: Boolean,
    onToggleDone: () -> Unit,
    onInfoClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    RgbNeonCard(
        modifier = modifier
            .fillMaxWidth()
            .testTag("workout_exercise_${exercise.id}"),
        cornerRadius = 16.dp,
        borderWidth = if (isDone) 1.6.dp else 1.2.dp,
        accentHint = accent
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    if (isDone) TitanEmerald.copy(alpha = 0.08f) else SurfaceDark
                )
                .clickable { onToggleDone() }
                .padding(start = 14.dp, top = 12.dp, bottom = 12.dp, end = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.Top
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(
                        if (isDone) TitanEmerald else accent.copy(alpha = 0.16f)
                    )
                    .border(
                        width = 1.5.dp,
                        color = if (isDone) TitanEmerald else accent.copy(alpha = 0.75f),
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (isDone) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = "Completed ${exercise.name}",
                        tint = Color.Black,
                        modifier = Modifier.size(20.dp)
                    )
                } else {
                    Text(
                        text = "$index",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Black),
                        color = Color.White
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = exercise.name,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Black,
                        fontSize = 15.sp,
                        textDecoration = if (isDone) TextDecoration.LineThrough else TextDecoration.None
                    ),
                    color = if (isDone) OnBackgroundMuted else Color.White
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    WorkoutMetaChip(
                        text = exercise.setsReps,
                        color = accent,
                        filled = true
                    )
                    WorkoutMetaChip(
                        text = exercise.targetMuscle,
                        color = CyberCyan,
                        filled = false
                    )
                    WorkoutMetaChip(
                        text = exercise.restLabel,
                        color = OnBackgroundMuted,
                        filled = false
                    )
                }

                Text(
                    text = exercise.cue,
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontSize = 12.sp,
                        lineHeight = 17.sp
                    ),
                    color = OnBackgroundMuted
                )
            }

            IconButton(
                onClick = onInfoClick,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("exercise_info_${exercise.id}")
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(CyberCyan.copy(alpha = 0.14f))
                        .border(1.1.dp, CyberCyan.copy(alpha = 0.65f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Info,
                        contentDescription = "How to perform ${exercise.name}",
                        tint = CyberCyan,
                        modifier = Modifier.size(19.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun WorkoutMetaChip(
    text: String,
    color: Color,
    filled: Boolean
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(color.copy(alpha = if (filled) 0.22f else 0.10f))
            .border(
                width = 1.dp,
                color = color.copy(alpha = if (filled) 0.70f else 0.30f),
                shape = RoundedCornerShape(8.dp)
            )
            .padding(horizontal = 8.dp, vertical = 3.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 9.5.sp,
                fontWeight = if (filled) FontWeight.Black else FontWeight.SemiBold
            ),
            color = if (filled) Color.White else color,
            maxLines = 1
        )
    }
}

/**
 * Full-screen scrollable workout modal (single unified LazyColumn so header + switcher + all exercises scroll freely).
 */
@Composable
fun WarriorWorkoutDialog(
    warrior: FitnessArchetype,
    initialMode: WorkoutMode = WorkoutMode.GYM,
    completedIds: Set<String>,
    onToggleCompleted: (String) -> Unit,
    onResetMode: (Set<String>) -> Unit,
    onDismiss: () -> Unit
) {
    var selectedMode by remember(warrior.id, initialMode) { mutableStateOf(initialMode) }
    var demoExercise by remember { mutableStateOf<WorkoutExercise?>(null) }
    val haptic = LocalHapticFeedback.current

    val activeWorkouts = if (selectedMode == WorkoutMode.GYM) {
        warrior.gymWorkouts
    } else {
        warrior.homeWorkouts
    }
    val completedCount = activeWorkouts.count { it.id in completedIds }
    val modeAccent by animateColorAsState(
        targetValue = if (selectedMode == WorkoutMode.GYM) ElectricBlue else NeonRed,
        label = "dialog_mode_accent"
    )

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(BackgroundDark)
                .statusBarsPadding()
                .navigationBarsPadding()
                .testTag("warrior_workout_dialog")
        ) {
            // Compact Sticky Top Bar with Close button
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.horizontalGradient(
                            listOf(
                                ElectricBlue.copy(alpha = 0.20f),
                                SurfaceDark,
                                NeonRed.copy(alpha = 0.16f)
                            )
                        )
                    )
                    .border(1.dp, modeAccent.copy(alpha = 0.40f))
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .border(1.6.dp, modeAccent, RoundedCornerShape(12.dp))
                ) {
                    FastDrawableImage(
                        resId = warrior.imageRes,
                        contentDescription = warrior.name,
                        maxPx = 160,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = warrior.formTitle,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Black
                        ),
                        color = modeAccent,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = warrior.name.uppercase(),
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Black,
                            fontSize = 17.sp
                        ),
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Timer,
                            contentDescription = null,
                            tint = OnBackgroundMuted,
                            modifier = Modifier.size(12.dp)
                        )
                        Text(
                            text = "~${warrior.estimatedMinutes} min · ${activeWorkouts.size} Exercises",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = OnBackgroundMuted
                        )
                    }
                }

                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.08f))
                        .testTag("close_warrior_workout_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close workout plan",
                        tint = Color.White
                    )
                }
            }

            // Single Unified Smooth Scrollable LazyColumn for Mode Toggle + Progress + All Exercises
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .testTag("workout_exercise_list_${selectedMode.name.lowercase()}"),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item(key = "dialog_mode_switcher") {
                    WorkoutModeSwitcher(
                        selectedMode = selectedMode,
                        onSelectMode = { mode ->
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            UiCombatSfxPlayer.play(CombatUiSfx.WARRIOR_WHOOSH_SNAP)
                            selectedMode = mode
                        }
                    )
                }

                item(key = "dialog_progress_banner") {
                    WorkoutProgressBanner(
                        warrior = warrior,
                        selectedMode = selectedMode,
                        completedCount = completedCount,
                        totalCount = activeWorkouts.size,
                        onReset = { onResetMode(activeWorkouts.map { it.id }.toSet()) }
                    )
                }

                itemsIndexed(
                    items = activeWorkouts,
                    key = { _, item -> item.id }
                ) { index, exercise ->
                    ExerciseWorkoutCard(
                        index = index + 1,
                        exercise = exercise,
                        accent = modeAccent,
                        isDone = exercise.id in completedIds,
                        onToggleDone = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            if (exercise.id !in completedIds) {
                                UiCombatSfxPlayer.play(CombatUiSfx.AURA_LOCK_IMPACT)
                            }
                            onToggleCompleted(exercise.id)
                        },
                        onInfoClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            UiCombatSfxPlayer.play(CombatUiSfx.WARRIOR_WHOOSH_SNAP)
                            demoExercise = exercise
                        }
                    )
                }

                item(key = "dialog_bottom_spacer") {
                    Spacer(modifier = Modifier.height(32.dp))
                }
            }
        }
    }

    demoExercise?.let { exercise ->
        ExerciseDemoDialog(
            exercise = exercise,
            accent = modeAccent,
            onDismiss = { demoExercise = null }
        )
    }
}
