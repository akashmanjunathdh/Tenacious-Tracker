package com.example

import android.os.Build
import android.os.Bundle
import android.view.Display
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.outlined.AddCircleOutline
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Insights
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ai.VegetaQuoteViewModel
import com.example.audio.DbzSoundEngine
import com.example.audio.EnergyAttack
import com.example.ui.FoodViewModel
import com.example.ui.GoalViewModel
import com.example.ui.components.EnergyAuraLightOverlay
import com.example.ui.components.RgbLaserStrip
import com.example.ui.components.rememberRealtimeProgress
import com.example.ui.screens.CreateTrackerScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.DbzLaunchSplashScreen
import com.example.ui.screens.FoodScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.SaiyanGymScreen
import com.example.ui.screens.prewarmGymAssets
import com.example.ui.theme.BackgroundDark
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.NeonRed
import com.example.ui.theme.OnBackgroundMuted
import com.example.ui.theme.SaiyanGold
import com.example.ui.theme.ShenronEmerald
import com.example.ui.theme.SurfaceDark
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin

enum class AppTab(
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val accent: Color,
    val testTagName: String
) {
    HOME(
        labelRes = R.string.nav_home,
        selectedIcon = Icons.Filled.Home,
        unselectedIcon = Icons.Outlined.Home,
        accent = ElectricBlue,
        testTagName = "nav_tab_home"
    ),
    FOOD(
        labelRes = R.string.nav_food,
        selectedIcon = Icons.Filled.Restaurant,
        unselectedIcon = Icons.Outlined.Restaurant,
        accent = ShenronEmerald,
        testTagName = "nav_tab_food"
    ),
    DASHBOARD(
        labelRes = R.string.nav_dashboard,
        selectedIcon = Icons.Filled.Insights,
        unselectedIcon = Icons.Outlined.Insights,
        accent = NeonRed,
        testTagName = "nav_tab_dashboard"
    ),
    CREATE(
        labelRes = R.string.nav_create,
        selectedIcon = Icons.Filled.AddCircle,
        unselectedIcon = Icons.Outlined.AddCircleOutline,
        accent = CyberCyan,
        testTagName = "nav_tab_create"
    ),
    GYM(
        labelRes = R.string.nav_gym,
        selectedIcon = Icons.Filled.FitnessCenter,
        unselectedIcon = Icons.Outlined.FitnessCenter,
        accent = SaiyanGold,
        testTagName = "nav_tab_gym"
    )
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Request highest supported display refresh rate (120fps on 120Hz displays)
        enableHighRefreshRate()

        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                TenaciousTrackerRoot()
            }
        }
    }

    override fun onResume() {
        super.onResume()
        enableHighRefreshRate()
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) {
            enableHighRefreshRate()
        }
    }

    private fun enableHighRefreshRate() {
        try {
            val activeDisplay: Display? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                display
            } else {
                @Suppress("DEPRECATION")
                windowManager.defaultDisplay
            }
            val currentMode = activeDisplay?.mode ?: return
            val bestMode = activeDisplay.supportedModes
                .filter {
                    it.physicalWidth == currentMode.physicalWidth &&
                        it.physicalHeight == currentMode.physicalHeight
                }
                .maxByOrNull { it.refreshRate }
                ?: return

            val params = window.attributes
            if (params.preferredDisplayModeId != bestMode.modeId ||
                params.preferredRefreshRate != bestMode.refreshRate
            ) {
                params.preferredDisplayModeId = bestMode.modeId
                params.preferredRefreshRate = bestMode.refreshRate
                window.attributes = params
            }
        } catch (_: Throwable) {
            // Gracefully fall back to system default refresh rate on restricted devices/emulators
        }
    }
}

@Composable
fun TenaciousTrackerRoot(
    goalViewModel: GoalViewModel = viewModel(),
    quoteViewModel: VegetaQuoteViewModel = viewModel(),
    foodViewModel: FoodViewModel = viewModel()
) {
    val goalsWithProgress by goalViewModel.goalsWithProgress.collectAsStateWithLifecycle()
    val activeCharacter by quoteViewModel.activeCharacter.collectAsStateWithLifecycle()
    val quoteState by quoteViewModel.quoteState.collectAsStateWithLifecycle()
    val foodUiState by foodViewModel.uiState.collectAsStateWithLifecycle()

    var currentTab by remember { mutableStateOf(AppTab.HOME) }
    var visitedTabs by remember { mutableStateOf(setOf(AppTab.HOME)) }
    var showLaunchSplash by remember { mutableStateOf(true) }
    var activeEnergyAttack by remember { mutableStateOf<EnergyAttack?>(null) }
    var isAttackUnleashing by remember { mutableStateOf(false) }
    var attackEventId by remember { mutableStateOf(0) }
    var nextAttackIndex by remember { mutableStateOf(0) }

    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val energySoundEngine = remember { DbzSoundEngine() }
    var energySoundJob by remember { mutableStateOf<Job?>(null) }
    var attackPhaseJob by remember { mutableStateOf<Job?>(null) }

    DisposableEffect(Unit) {
        onDispose {
            attackPhaseJob?.cancel()
            energySoundJob?.cancel()
            energySoundEngine.stop()
        }
    }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    // Background pre-warmer after launch splash: pre-synthesizes next energy attack audio (<2ms tap)
    // and pre-decodes downsampled Gym thumbnails & initial posters off the main thread (0ms Gym tab)
    LaunchedEffect(showLaunchSplash) {
        if (!showLaunchSplash) {
            launch {
                val firstAttack = EnergyAttack.entries[nextAttackIndex % EnergyAttack.entries.size]
                energySoundEngine.prewarmEnergyAttack(firstAttack)
            }
            launch {
                prewarmGymAssets(context)
            }
        }
    }

    // Back button from secondary tabs returns cleanly to Home
    BackHandler(enabled = !showLaunchSplash && currentTab != AppTab.HOME) {
        currentTab = AppTab.HOME
    }

    // Real-time 120fps GPU-only impact screen shake synchronized to each DBZ attack's timing
    // (immune to Android "Remove animations" / Battery Saver ANIMATOR_DURATION_SCALE = 0x)
    val shakeProgress = rememberRealtimeProgress(
        triggerKey = attackEventId,
        durationMs = activeEnergyAttack?.durationMs ?: 0L,
        isActive = activeEnergyAttack != null
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundDark)
    ) {
        Scaffold(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    val attack = activeEnergyAttack
                    val p = shakeProgress.value
                    if (attack != null && p > 0f && p < 1f) {
                        val blastStart = attack.blastStartFraction
                        val ampDp = when (attack) {
                            EnergyAttack.KAMEHAMEHA -> {
                                if (p >= blastStart) {
                                    val bp = ((p - blastStart) / (1f - blastStart)).coerceIn(0f, 1f)
                                    7.5f * (1f - bp).toDouble().pow(0.75).toFloat()
                                } else {
                                    val cp = (p / blastStart).coerceIn(0f, 1f)
                                    1.6f * cp * cp
                                }
                            }
                            EnergyAttack.FINAL_FLASH -> {
                                if (p >= blastStart) {
                                    val bp = ((p - blastStart) / (1f - blastStart)).coerceIn(0f, 1f)
                                    10.5f * (1f - bp).toDouble().pow(0.65).toFloat()
                                } else {
                                    val cp = (p / blastStart).coerceIn(0f, 1f)
                                    2.6f * cp * cp
                                }
                            }
                            EnergyAttack.SPIRIT_BOMB -> {
                                if (p >= blastStart) {
                                    val bp = ((p - blastStart) / (1f - blastStart)).coerceIn(0f, 1f)
                                    if (bp >= 0.42f) {
                                        val imp = ((bp - 0.42f) / 0.58f).coerceIn(0f, 1f)
                                        11.5f * (1f - imp).toDouble().pow(1.25).toFloat()
                                    } else {
                                        2.8f * (bp / 0.42f)
                                    }
                                } else {
                                    0.7f * (p / blastStart)
                                }
                            }
                            EnergyAttack.GALICK_GUN -> {
                                if (p >= blastStart) {
                                    val bp = ((p - blastStart) / (1f - blastStart)).coerceIn(0f, 1f)
                                    8.0f * (1f - bp).toDouble().pow(0.8).toFloat()
                                } else {
                                    val cp = (p / blastStart).coerceIn(0f, 1f)
                                    1.8f * cp * cp
                                }
                            }
                            EnergyAttack.SOLAR_FLARE -> {
                                if (p >= blastStart) {
                                    val bp = ((p - blastStart) / (1f - blastStart)).coerceIn(0f, 1f)
                                    5.5f * (1f - bp).toDouble().pow(2.4).toFloat()
                                } else 0f
                            }
                            EnergyAttack.HAKAI -> {
                                if (p >= blastStart) {
                                    val bp = ((p - blastStart) / (1f - blastStart)).coerceIn(0f, 1f)
                                    5.0f * (1f - bp).toDouble().pow(1.4).toFloat()
                                } else {
                                    1.2f * (p / blastStart)
                                }
                            }
                        }
                        if (ampDp > 0.05f) {
                            val ampPx = ampDp * density
                            val freqX = if (attack == EnergyAttack.GALICK_GUN) 58.0 else 44.0
                            val freqY = if (attack == EnergyAttack.FINAL_FLASH) 52.0 else 37.0
                            translationX = (sin(p * 2.0 * PI * freqX) * ampPx).toFloat()
                            translationY = (cos(p * 2.0 * PI * freqY) * ampPx * 0.78f).toFloat()
                        }
                    }
                }
                .testTag("main_scaffold"),
            containerColor = BackgroundDark,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                RgbBottomNavBar(
                    currentTab = currentTab,
                    onSelectTab = { selected ->
                        if (selected != currentTab) {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            visitedTabs = visitedTabs + selected
                            currentTab = selected
                        }
                    }
                )
            }
        ) { innerPadding ->
            // Zero-Jank Keep-Alive Lazy Tab Host:
            // Lazily mounts each tab on first visit, then preserves scroll & carousel states in
            // memory for instant 0ms tab switches while pausing background tab animations.
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                AppTab.entries.forEach { tab ->
                    if (tab in visitedTabs) {
                        val isSelected = tab == currentTab
                        val tabAlpha by animateFloatAsState(
                            targetValue = if (isSelected) 1f else 0f,
                            animationSpec = tween(durationMillis = 110),
                            label = "tab_alpha_${tab.name}"
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .zIndex(if (isSelected) 1f else 0f)
                                .graphicsLayer {
                                    alpha = tabAlpha
                                }
                                .background(BackgroundDark)
                        ) {
                            when (tab) {
                                AppTab.HOME -> HomeScreen(
                                    goalsWithProgress = goalsWithProgress,
                                    activeCharacter = activeCharacter,
                                    quoteState = quoteState,
                                    activeEnergyAttack = activeEnergyAttack,
                                    isAttackUnleashing = isAttackUnleashing,
                                    isTabActive = isSelected && !showLaunchSplash,
                                    onCycleCharacter = {
                                        attackPhaseJob?.cancel()
                                        energySoundJob?.cancel()
                                        energySoundEngine.stop()
                                        activeEnergyAttack = null
                                        isAttackUnleashing = false
                                        val totalDone = goalsWithProgress.sumOf { it.completedDays.size }
                                        val totalPossible = goalsWithProgress.sumOf { it.totalDays }
                                        val pct = if (totalPossible > 0) (totalDone * 100) / totalPossible else 0
                                        quoteViewModel.cycleCharacter(overallProgressPct = pct)
                                    },
                                    onRefreshQuote = {
                                        attackPhaseJob?.cancel()
                                        energySoundJob?.cancel()
                                        energySoundEngine.stop()
                                        activeEnergyAttack = null
                                        isAttackUnleashing = false
                                        val totalDone = goalsWithProgress.sumOf { it.completedDays.size }
                                        val totalPossible = goalsWithProgress.sumOf { it.totalDays }
                                        val pct = if (totalPossible > 0) (totalDone * 100) / totalPossible else 0
                                        quoteViewModel.nextOfflineQuote(overallProgressPct = pct)
                                    },
                                    onToggleDay = { goalId, dayIndex, isChecked ->
                                        goalViewModel.toggleDay(goalId, dayIndex, isChecked)
                                    },
                                    onLogWeight = { goalId, weight ->
                                        goalViewModel.logWeight(goalId, weight)
                                        scope.launch {
                                            snackbarHostState.showSnackbar("Weight logged")
                                        }
                                    },
                                    onTriggerEnergyAttack = {
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        attackPhaseJob?.cancel()
                                        energySoundJob?.cancel()
                                        energySoundEngine.stop()
                                        val attacks = EnergyAttack.entries
                                        val chosenAttack = attacks[nextAttackIndex % attacks.size]
                                        val upcomingAttack = attacks[(nextAttackIndex + 1) % attacks.size]
                                        nextAttackIndex = (nextAttackIndex + 1) % attacks.size
                                        attackEventId += 1
                                        isAttackUnleashing = false

                                        // Launch pre-warmed DBZ energy sound in parallel (<2ms start)
                                        energySoundJob = scope.launch {
                                            energySoundEngine.playEnergyAttackSound(chosenAttack)
                                        }
                                        // Quietly pre-warm the NEXT queued attack in the background
                                        scope.launch {
                                            delay(250L)
                                            energySoundEngine.prewarmEnergyAttack(upcomingAttack)
                                        }

                                        // Visual attack timer independently owns activeEnergyAttack for its full duration
                                        attackPhaseJob = scope.launch {
                                            activeEnergyAttack = chosenAttack
                                            try {
                                                val blastDelayMs = (chosenAttack.durationMs * chosenAttack.blastStartFraction).toLong()
                                                delay(blastDelayMs)
                                                if (activeEnergyAttack == chosenAttack) {
                                                    isAttackUnleashing = true
                                                }
                                                val remainingMs = (chosenAttack.durationMs - blastDelayMs).coerceAtLeast(250L)
                                                delay(remainingMs)
                                            } finally {
                                                if (activeEnergyAttack == chosenAttack) {
                                                    activeEnergyAttack = null
                                                    isAttackUnleashing = false
                                                }
                                            }
                                        }
                                    }
                                )

                                AppTab.FOOD -> FoodScreen(
                                    uiState = foodUiState,
                                    onPreviousDay = { foodViewModel.previousDay() },
                                    onNextDay = { foodViewModel.nextDay() },
                                    onJumpToday = { foodViewModel.jumpToToday() },
                                    onLogPreSavedFood = { food, qty, meal ->
                                        foodViewModel.logPreSavedFood(food, qty, meal)
                                        scope.launch {
                                            snackbarHostState.showSnackbar("Logged ${food.name}")
                                        }
                                    },
                                    onLogCustomFood = { name, qty, unit, p, c, f, meal ->
                                        foodViewModel.logCustomFood(name, qty, unit, p, c, f, meal)
                                        scope.launch {
                                            snackbarHostState.showSnackbar("Logged $name")
                                        }
                                    },
                                    onUpdateEntry = { entry, newQty, newMeal ->
                                        foodViewModel.updateEntryQuantity(entry, newQty, newMeal)
                                        scope.launch {
                                            snackbarHostState.showSnackbar("Updated ${entry.foodName}")
                                        }
                                    },
                                    onDeleteLog = { id ->
                                        foodViewModel.deleteLog(id)
                                    },
                                    onUpdateTargets = { p, c, f ->
                                        foodViewModel.updateTargets(p, c, f)
                                        scope.launch {
                                            snackbarHostState.showSnackbar("Daily macro targets updated")
                                        }
                                    }
                                )

                                AppTab.DASHBOARD -> DashboardScreen(
                                    goalsWithProgress = goalsWithProgress,
                                    onNavigateToCreate = {
                                        visitedTabs = visitedTabs + AppTab.CREATE
                                        currentTab = AppTab.CREATE
                                    }
                                )

                                AppTab.CREATE -> CreateTrackerScreen(
                                    goalsWithProgress = goalsWithProgress,
                                    onCreateGoal = { name, startDate, endDate, colorIndex, isSingular, priority, lockToCurrentDate, activeDaysMask ->
                                        goalViewModel.addGoal(
                                            name = name,
                                            startDate = startDate,
                                            endDate = endDate,
                                            colorIndex = colorIndex,
                                            isSingular = isSingular,
                                            priority = priority,
                                            lockToCurrentDate = lockToCurrentDate,
                                            activeDaysMask = activeDaysMask
                                        )
                                        currentTab = AppTab.HOME
                                        scope.launch {
                                            snackbarHostState.showSnackbar("Tracker forged: $name")
                                        }
                                    },
                                    onCreateWeightTracker = { name, unit, startWeight, targetWeight, colorIndex, priority ->
                                        goalViewModel.addWeightTracker(
                                            name = name,
                                            weightUnit = unit,
                                            startWeight = startWeight,
                                            targetWeight = targetWeight,
                                            colorIndex = colorIndex,
                                            priority = priority
                                        )
                                        currentTab = AppTab.HOME
                                        scope.launch {
                                            snackbarHostState.showSnackbar("Weight tracker forged: $name")
                                        }
                                    },
                                    onUpdatePriority = { goalId, newPriority ->
                                        goalViewModel.updateGoalPriority(goalId, newPriority)
                                    },
                                    onUpdateDateLock = { goalId, locked ->
                                        goalViewModel.updateGoalDateLock(goalId, locked)
                                    },
                                    onMoveGoal = { goalId, moveUp ->
                                        goalViewModel.moveGoal(goalId, moveUp)
                                    },
                                    onDeleteGoal = { goalId ->
                                        goalViewModel.deleteGoal(goalId)
                                        scope.launch {
                                            snackbarHostState.showSnackbar("Activity deleted")
                                        }
                                    }
                                )

                                AppTab.GYM -> SaiyanGymScreen(
                                    isTabActive = isSelected && !showLaunchSplash
                                )
                            }
                        }
                    }
                }
            }
        }

        // Realistic App-Wide Energy Charge/Attack Aura Overlay
        val auraActive = !showLaunchSplash && activeEnergyAttack != null
        val auraPrimary = activeEnergyAttack?.primaryGlow ?: activeCharacter.primaryGlow
        val auraSecondary = activeEnergyAttack?.secondaryGlow ?: activeCharacter.secondaryGlow
        EnergyAuraLightOverlay(
            isActive = auraActive,
            primaryColor = auraPrimary,
            secondaryColor = auraSecondary,
            activeEnergyAttack = activeEnergyAttack,
            attackEventId = attackEventId
        )

        // DBZ-Inspired Aesthetic Launch Animation Overlay + Distinct Launch Awakening Audio
        AnimatedVisibility(
            visible = showLaunchSplash,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            DbzLaunchSplashScreen(
                onFinished = { showLaunchSplash = false }
            )
        }
    }
}

@Composable
fun RgbBottomNavBar(
    currentTab: AppTab,
    onSelectTab: (AppTab) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(SurfaceDark.copy(alpha = 0.98f))
            .windowInsetsPadding(WindowInsets.navigationBars)
            .testTag("rgb_bottom_nav")
    ) {
        // Flowing animated RGB neon laser strip along top edge of navbar
        RgbLaserStrip(height = 2.dp)

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            AppTab.entries.forEach { tab ->
                val isSelected = tab == currentTab
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 2.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .then(
                            if (isSelected) {
                                Modifier
                                    .background(
                                        Brush.verticalGradient(
                                            listOf(
                                                tab.accent.copy(alpha = 0.22f),
                                                tab.accent.copy(alpha = 0.06f)
                                            )
                                        )
                                    )
                                    .border(
                                        width = 1.2.dp,
                                        color = tab.accent.copy(alpha = 0.75f),
                                        shape = RoundedCornerShape(14.dp)
                                    )
                            } else {
                                Modifier
                            }
                        )
                        .clickable { onSelectTab(tab) }
                        .padding(vertical = 8.dp)
                        .testTag(tab.testTagName),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Icon(
                            imageVector = if (isSelected) tab.selectedIcon else tab.unselectedIcon,
                            contentDescription = stringResource(tab.labelRes),
                            tint = if (isSelected) tab.accent else OnBackgroundMuted,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = stringResource(tab.labelRes).uppercase(),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 7.6.sp,
                                letterSpacing = 0.2.sp
                            ),
                            color = if (isSelected) Color.White else OnBackgroundMuted,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }
        }
    }
}
