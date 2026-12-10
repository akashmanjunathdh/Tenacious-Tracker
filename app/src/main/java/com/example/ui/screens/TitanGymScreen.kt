package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.OpenInFull
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.lerp
import com.example.audio.CombatUiSfx
import com.example.audio.UiCombatSfxPlayer
import com.example.ui.components.FastBitmapVault
import com.example.ui.components.FastDrawableImage
import com.example.ui.components.RgbNeonCard
import com.example.ui.components.rememberRealtimeElapsedMs
import com.example.ui.theme.ApexGold
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.NeonRed
import com.example.ui.theme.OnBackgroundMuted
import com.example.ui.theme.SurfaceDark
import com.example.ui.theme.SurfaceLighter
import com.example.ui.theme.TitanEmerald
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.absoluteValue
import kotlin.math.sin

private enum class GymPageSection {
    WARRIORS,
    SQUAD
}

@Composable
fun TitanGymScreen(
    isTabActive: Boolean = true,
    socialBadgeText: String? = null,
    pendingRequestsCount: Int = 0,
    socialHubContent: @Composable (Modifier) -> Unit,
    modifier: Modifier = Modifier
) {
    val roster = FITNESS_GYM_ROSTER
    val pagerState = rememberPagerState(initialPage = 0, pageCount = { roster.size })
    val gymListState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current

    var activeSection by remember { mutableStateOf(GymPageSection.WARRIORS) }
    var selectedWorkoutMode by remember { mutableStateOf(WorkoutMode.GYM) }
    var completedExerciseIds by remember { mutableStateOf(emptySet<String>()) }
    var expandedModalWarrior by remember { mutableStateOf<FitnessArchetype?>(null) }
    var demoExercise by remember { mutableStateOf<WorkoutExercise?>(null) }

    val activeWarrior = roster[pagerState.currentPage]
    val activeWorkouts = if (selectedWorkoutMode == WorkoutMode.GYM) {
        activeWarrior.gymWorkouts
    } else {
        activeWarrior.homeWorkouts
    }
    val completedInActivePlan = activeWorkouts.count { it.id in completedExerciseIds }

    val activeAccent by animateColorAsState(
        targetValue = activeWarrior.primaryColor,
        label = "gym_active_accent"
    )
    val workoutModeAccent by animateColorAsState(
        targetValue = if (selectedWorkoutMode == WorkoutMode.GYM) ElectricBlue else NeonRed,
        label = "inline_workout_mode_accent"
    )

    var lastSoundPage by remember { mutableIntStateOf(pagerState.currentPage) }

    // Fire directional slide SFX + pre-decode nearby posters on swipe
    LaunchedEffect(pagerState.currentPage) {
        val current = pagerState.currentPage
        if (current != lastSoundPage) {
            val isForward = current > lastSoundPage
            lastSoundPage = current
            if (isTabActive) {
                UiCombatSfxPlayer.playWarriorSlide(isForward = isForward)
            }
        }
        val nearbyIds = buildList {
            for (delta in -1..1) {
                val idx = current + delta
                if (idx in roster.indices) add(roster[idx].imageRes)
            }
        }
        FastBitmapVault.prewarm(context, nearbyIds, maxPx = 760, opaque = true)
    }

    // Shared 120fps vsync clock (pauses automatically when off-tab or modal is open)
    val gymElapsedMs = rememberRealtimeElapsedMs(
        isActive = isTabActive &&
            activeSection == GymPageSection.WARRIORS &&
            expandedModalWarrior == null &&
            demoExercise == null
    )
    val zoomValueProvider = remember(gymElapsedMs) {
        {
            val period = 6800L
            val pos = gymElapsedMs.value % (period * 2L)
            val raw = if (pos <= period) pos.toFloat() / period else 1f - ((pos - period).toFloat() / period)
            1.0f + 0.055f * FastOutSlowInEasing.transform(raw.coerceIn(0f, 1f))
        }
    }
    val emberPhaseProvider = remember(gymElapsedMs) {
        { (gymElapsedMs.value % 2600L).toFloat() / 2600f }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .testTag("titan_gym_screen")
    ) {
        // Top Mode Switcher: WARRIORS vs SQUAD · FOLLOW
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(SurfaceDark)
                .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(14.dp))
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            val warriorsSelected = activeSection == GymPageSection.WARRIORS
            Row(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (warriorsSelected) ElectricBlue.copy(alpha = 0.24f) else Color.Transparent)
                    .border(
                        width = if (warriorsSelected) 1.dp else 0.dp,
                        color = if (warriorsSelected) ElectricBlue else Color.Transparent,
                        shape = RoundedCornerShape(10.dp)
                    )
                    .clickable { activeSection = GymPageSection.WARRIORS }
                    .padding(vertical = 10.dp)
                    .testTag("gym_section_warriors"),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.FitnessCenter,
                    contentDescription = null,
                    tint = if (warriorsSelected) ElectricBlue else OnBackgroundMuted,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "WARRIORS",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Black
                    ),
                    color = if (warriorsSelected) Color.White else OnBackgroundMuted
                )
            }

            val squadSelected = activeSection == GymPageSection.SQUAD
            Row(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (squadSelected) NeonRed.copy(alpha = 0.22f) else Color.Transparent)
                    .border(
                        width = if (squadSelected) 1.dp else 0.dp,
                        color = if (squadSelected) NeonRed else Color.Transparent,
                        shape = RoundedCornerShape(10.dp)
                    )
                    .clickable { activeSection = GymPageSection.SQUAD }
                    .padding(vertical = 10.dp)
                    .testTag("gym_section_squad"),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Group,
                    contentDescription = null,
                    tint = if (squadSelected) NeonRed else OnBackgroundMuted,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "SQUAD · FOLLOW",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Black
                    ),
                    color = if (squadSelected) Color.White else OnBackgroundMuted
                )
                if (pendingRequestsCount > 0) {
                    Spacer(modifier = Modifier.width(6.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(ApexGold.copy(alpha = 0.24f))
                            .border(1.dp, ApexGold.copy(alpha = 0.85f), RoundedCornerShape(999.dp))
                            .padding(horizontal = 6.dp, vertical = 1.dp)
                    ) {
                        Text(
                            text = "+$pendingRequestsCount",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 8.5.sp,
                                fontWeight = FontWeight.Black
                            ),
                            color = ApexGold
                        )
                    }
                } else if (!socialBadgeText.isNullOrBlank()) {
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = socialBadgeText,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                        color = TitanEmerald
                    )
                }
            }
        }

        if (activeSection == GymPageSection.SQUAD) {
            socialHubContent(Modifier.weight(1f))
        } else {
            // Single smooth vertical scroll containing the 5-Warrior Carousel AND all Exercises below
            LazyColumn(
                state = gymListState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .testTag("gym_warriors_scrollable_list"),
                contentPadding = PaddingValues(top = 6.dp, bottom = 36.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // 0: Clean Compact Header
                item(key = "gym_header", contentType = "header") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.FitnessCenter,
                                    contentDescription = null,
                                    tint = ApexGold,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = "TITAN GYM",
                                    style = MaterialTheme.typography.headlineMedium.copy(
                                        fontSize = 19.sp,
                                        fontWeight = FontWeight.Black,
                                        letterSpacing = 1.4.sp
                                    ),
                                    color = Color.White
                                )
                            }
                            Text(
                                text = "SWIPE WARRIOR · SCROLL DOWN FOR EXERCISES",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.8.sp),
                                color = activeAccent
                            )
                        }

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(SurfaceDark)
                                .border(1.dp, activeAccent.copy(alpha = 0.55f), RoundedCornerShape(10.dp))
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = "${pagerState.currentPage + 1} / ${roster.size}",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Black,
                                    fontSize = 10.sp
                                ),
                                color = Color.White
                            )
                        }
                    }
                }

                // 1: 5-Warrior Specialist Jump Chips
                item(key = "gym_specialist_chips", contentType = "chips") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        roster.forEachIndexed { index, warrior ->
                            val isSelected = index == pagerState.currentPage
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(
                                        if (isSelected) warrior.primaryColor.copy(alpha = 0.24f)
                                        else SurfaceDark
                                    )
                                    .border(
                                        width = if (isSelected) 1.3.dp else 1.dp,
                                        color = if (isSelected) warrior.primaryColor else Color.White.copy(alpha = 0.12f),
                                        shape = RoundedCornerShape(10.dp)
                                    )
                                    .clickable {
                                        scope.launch { pagerState.animateScrollToPage(index) }
                                    }
                                    .padding(vertical = 9.dp, horizontal = 2.dp)
                                    .testTag("gym_warrior_${warrior.id}"),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = warrior.shortTag,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = 8.5.sp,
                                        fontWeight = FontWeight.Black
                                    ),
                                    color = if (isSelected) Color.White else OnBackgroundMuted,
                                    maxLines = 1,
                                    overflow = TextOverflow.Clip
                                )
                            }
                        }
                    }
                }

                // 2: 5-Card Warrior Carousel (tapping scrolls straight down to the exercise list)
                item(key = "gym_physique_carousel", contentType = "carousel") {
                    HorizontalPager(
                        state = pagerState,
                        contentPadding = PaddingValues(horizontal = 32.dp),
                        pageSpacing = 14.dp,
                        beyondViewportPageCount = 1,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("gym_physique_carousel")
                    ) { page ->
                        val warrior = roster[page]
                        val isCurrentPage = page == pagerState.currentPage

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .graphicsLayer {
                                    val pageOffset = (
                                        (pagerState.currentPage - page) +
                                            pagerState.currentPageOffsetFraction
                                        ).absoluteValue.coerceIn(0f, 1f)
                                    val scale = lerp(0.92f, 1.0f, 1f - pageOffset)
                                    scaleX = scale
                                    scaleY = scale
                                    alpha = lerp(0.58f, 1.0f, 1f - pageOffset)
                                }
                        ) {
                            ArchetypePosterCard(
                                warrior = warrior,
                                isCurrentPage = isCurrentPage,
                                isTabActive = isTabActive && expandedModalWarrior == null && demoExercise == null,
                                zoomValueProvider = zoomValueProvider,
                                emberPhaseProvider = emberPhaseProvider,
                                onCardClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    UiCombatSfxPlayer.play(CombatUiSfx.AURA_LOCK_IMPACT)
                                    scope.launch {
                                        // Smoothly scroll straight to the inline workout section below
                                        gymListState.animateScrollToItem(index = 3)
                                    }
                                }
                            )
                        }
                    }
                }

                // 3: Inline Workout Plan Section Header + Gym Mode / Home Mode Switcher
                item(key = "gym_inline_workout_header", contentType = "workout_header") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Bolt,
                                    contentDescription = null,
                                    tint = workoutModeAccent,
                                    modifier = Modifier.size(18.dp)
                                )
                                Column {
                                    Text(
                                        text = "${activeWarrior.name.uppercase()} WORKOUT",
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontWeight = FontWeight.Black,
                                            fontSize = 14.sp,
                                            letterSpacing = 0.6.sp
                                        ),
                                        color = Color.White,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${activeWarrior.muscleSummary} · ~${activeWarrior.estimatedMinutes} min",
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                        color = OnBackgroundMuted
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(SurfaceDark)
                                    .border(1.dp, Color.White.copy(alpha = 0.18f), RoundedCornerShape(10.dp))
                                    .clickable {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        expandedModalWarrior = activeWarrior
                                    }
                                    .padding(horizontal = 10.dp, vertical = 7.dp)
                                    .testTag("expand_workout_fullscreen_button"),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.OpenInFull,
                                    contentDescription = "Open full screen workout",
                                    tint = CyberCyan,
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = "FULL VIEW",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Black
                                    ),
                                    color = Color.White
                                )
                            }
                        }

                        WorkoutModeSwitcher(
                            selectedMode = selectedWorkoutMode,
                            onSelectMode = { mode ->
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                UiCombatSfxPlayer.play(CombatUiSfx.WARRIOR_WHOOSH_SNAP)
                                selectedWorkoutMode = mode
                            }
                        )

                        WorkoutProgressBanner(
                            warrior = activeWarrior,
                            selectedMode = selectedWorkoutMode,
                            completedCount = completedInActivePlan,
                            totalCount = activeWorkouts.size,
                            onReset = {
                                completedExerciseIds = completedExerciseIds - activeWorkouts.map { it.id }.toSet()
                            }
                        )
                    }
                }

                // 4+: All Basic Exercises Rendered Inline & Smoothly Scrollable Directly in the Gym Tab
                itemsIndexed(
                    items = activeWorkouts,
                    key = { _, exercise -> "${selectedWorkoutMode.name}_${exercise.id}" },
                    contentType = { _, _ -> "exercise_card" }
                ) { index, exercise ->
                    val isDone = exercise.id in completedExerciseIds
                    ExerciseWorkoutCard(
                        index = index + 1,
                        exercise = exercise,
                        accent = workoutModeAccent,
                        isDone = isDone,
                        onToggleDone = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            if (isDone) {
                                completedExerciseIds = completedExerciseIds - exercise.id
                            } else {
                                UiCombatSfxPlayer.play(CombatUiSfx.AURA_LOCK_IMPACT)
                                completedExerciseIds = completedExerciseIds + exercise.id
                            }
                        },
                        onInfoClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            UiCombatSfxPlayer.play(CombatUiSfx.WARRIOR_WHOOSH_SNAP)
                            demoExercise = exercise
                        },
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }

                item(key = "gym_bottom_spacer", contentType = "spacer") {
                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        }
    }

    // Optional Full-Screen Focus Modal (shares the exact same live completion state)
    expandedModalWarrior?.let { warrior ->
        WarriorWorkoutDialog(
            warrior = warrior,
            initialMode = selectedWorkoutMode,
            completedIds = completedExerciseIds,
            onToggleCompleted = { id ->
                completedExerciseIds = if (id in completedExerciseIds) {
                    completedExerciseIds - id
                } else {
                    completedExerciseIds + id
                }
            },
            onResetMode = { ids ->
                completedExerciseIds = completedExerciseIds - ids
            },
            onDismiss = { expandedModalWarrior = null }
        )
    }

    // Interactive Muscled Mannequin Exercise Demo Modal
    demoExercise?.let { exercise ->
        ExerciseDemoDialog(
            exercise = exercise,
            accent = workoutModeAccent,
            onDismiss = { demoExercise = null }
        )
    }
}

@Composable
private fun ArchetypePosterCard(
    warrior: FitnessArchetype,
    isCurrentPage: Boolean,
    isTabActive: Boolean,
    zoomValueProvider: () -> Float,
    emberPhaseProvider: () -> Float,
    onCardClick: () -> Unit
) {
    RgbNeonCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("gym_poster_${warrior.id}"),
        cornerRadius = 22.dp,
        borderWidth = 2.dp,
        accentHint = warrior.primaryColor
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(4f / 4.7f)
                .background(SurfaceLighter)
                .clickable { onCardClick() }
        ) {
            FastDrawableImage(
                resId = warrior.imageRes,
                contentDescription = "${warrior.name} ${warrior.formTitle} workout warrior",
                maxPx = 760,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        if (isTabActive && isCurrentPage) {
                            val z = zoomValueProvider()
                            scaleX = z
                            scaleY = z
                        }
                    }
            )

            // Subtle floating red/blue rim embers on active warrior card
            if (isTabActive && isCurrentPage) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val phase = emberPhaseProvider()
                    for (i in 0 until 10) {
                        val rise = (phase + i * 0.173f) % 1f
                        val x = size.width * (((i * 0.293f) % 0.88f) + 0.06f) +
                            sin((rise * 2.0 * PI + i)).toFloat() * 8.dp.toPx()
                        val y = size.height * (1.02f - rise * 1.04f)
                        val alpha = sin(rise * PI).toFloat().coerceIn(0f, 1f) * 0.50f
                        val color = if (i % 2 == 0) ElectricBlue else NeonRed
                        drawCircle(
                            color = color.copy(alpha = alpha),
                            radius = (1.5f + (i % 3) * 0.7f).dp.toPx(),
                            center = Offset(x, y),
                            blendMode = BlendMode.Plus
                        )
                    }
                }
            }

            // Top Muscle Specialization Pill
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(14.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color.Black.copy(alpha = 0.72f))
                    .border(
                        width = 1.dp,
                        color = warrior.primaryColor.copy(alpha = 0.80f),
                        shape = RoundedCornerShape(10.dp)
                    )
                    .padding(horizontal = 10.dp, vertical = 5.dp)
            ) {
                Text(
                    text = warrior.formTitle,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 0.6.sp
                    ),
                    color = warrior.primaryColor
                )
            }

            // Bottom Scrim with Warrior Name, Quote & Jump-to-Exercises Cue
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color.Transparent,
                                Color.Black.copy(alpha = 0.72f),
                                Color.Black.copy(alpha = 0.94f)
                            )
                        )
                    )
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Text(
                    text = warrior.name.uppercase(),
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontSize = 21.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.2.sp
                    ),
                    color = Color.White
                )
                Text(
                    text = "“${warrior.motivationQuote}”",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.Medium,
                        fontStyle = FontStyle.Italic,
                        fontSize = 12.sp,
                        lineHeight = 17.sp
                    ),
                    color = Color.White.copy(alpha = 0.88f),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(warrior.primaryColor.copy(alpha = 0.24f))
                        .border(1.dp, warrior.primaryColor.copy(alpha = 0.85f), RoundedCornerShape(10.dp))
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "VIEW ${warrior.gymWorkouts.size} EXERCISES BELOW",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 0.5.sp
                        ),
                        color = Color.White
                    )
                    Icon(
                        imageVector = Icons.Default.KeyboardArrowDown,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}
