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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.ai.CoachQuoteViewModel
import com.example.audio.CombatUiSfx
import com.example.audio.UiCombatSfxPlayer
import com.example.social.AccountGateState
import com.example.social.GymSocialRepository
import com.example.social.GymSocialViewModel
import com.example.social.SocialUiState
import com.example.social.WarriorSessionPrefs
import com.example.social.authStateFlow
import com.example.social.deleteAuthUserAndSignOut
import com.example.social.signOutGoogleAccount
import com.example.ui.FoodViewModel
import com.example.ui.GoalViewModel
import com.example.ui.GoalWithProgress
import com.example.ui.components.RgbLaserStrip
import com.example.ui.screens.CreateTrackerScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.FoodScreen
import com.example.ui.screens.GoogleSignInScreen
import com.example.ui.screens.GymCommunityContent
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LaunchSplashScreen
import com.example.ui.screens.SuperAdminConsoleDialog
import com.example.ui.screens.TitanGymScreen
import com.example.ui.screens.WarriorCredentialsGateScreen
import com.example.ui.screens.prewarmGymAssets
import com.example.ui.theme.ApexGold
import com.example.ui.theme.BackgroundDark
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.NeonRed
import com.example.ui.theme.OnBackgroundMuted
import com.example.ui.theme.SurfaceDark
import com.example.ui.theme.TitanEmerald
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch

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
    FOOD(
        labelRes = R.string.nav_food,
        selectedIcon = Icons.Filled.Restaurant,
        unselectedIcon = Icons.Outlined.Restaurant,
        accent = TitanEmerald,
        testTagName = "nav_tab_food"
    ),
    GYM(
        labelRes = R.string.nav_gym,
        selectedIcon = Icons.Filled.FitnessCenter,
        unselectedIcon = Icons.Outlined.FitnessCenter,
        accent = ApexGold,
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
fun TenaciousTrackerRoot() {
    var showLaunchSplash by remember { mutableStateOf(true) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundDark)
    ) {
        // Core app launches straight into offline-ready mode — no mandatory sign-in gate
        OfflineFirstTrackerHost(
            isSplashVisible = showLaunchSplash
        )

        // Minimal silent dark-theme logo launch transition with diagonal light sweep
        AnimatedVisibility(
            visible = showLaunchSplash,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            LaunchSplashScreen(
                onFinished = { showLaunchSplash = false }
            )
        }
    }
}

@Composable
private fun rememberScopedSocialViewModel(
    currentUserId: String,
    googleDisplayName: String
): GymSocialViewModel {
    return viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                GymSocialViewModel(
                    repository = GymSocialRepository(db),
                    currentUserId = currentUserId,
                    googleDisplayName = googleDisplayName,
                    sessionPrefs = WarriorSessionPrefs(app)
                )
            }
        }
    )
}

@Composable
private fun OfflineFirstTrackerHost(
    isSplashVisible: Boolean,
    goalViewModel: GoalViewModel = viewModel(),
    quoteViewModel: CoachQuoteViewModel = viewModel(),
    foodViewModel: FoodViewModel = viewModel()
) {
    val auth = remember { Firebase.auth }
    val currentUser by auth.authStateFlow().collectAsStateWithLifecycle(initialValue = auth.currentUser)

    val goalsWithProgress by goalViewModel.goalsWithProgress.collectAsStateWithLifecycle()
    val quoteState by quoteViewModel.quoteState.collectAsStateWithLifecycle()
    val foodUiState by foodViewModel.uiState.collectAsStateWithLifecycle()

    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    val computedFitnessScore = remember(goalsWithProgress) {
        100L + goalsWithProgress.sumOf { it.completedDays.size }.toLong() * 75L
    }

    var currentTab by remember { mutableStateOf(AppTab.HOME) }
    var visitedTabs by remember { mutableStateOf(setOf(AppTab.HOME)) }

    var socialBadgeText by remember(currentUser?.uid) { mutableStateOf<String?>(null) }
    var pendingRequestsCount by remember(currentUser?.uid) { mutableIntStateOf(0) }

    // Background pre-warmer: pre-decodes downsampled Gym thumbnails & initial posters off the main thread
    LaunchedEffect(isSplashVisible) {
        if (!isSplashVisible) {
            UiCombatSfxPlayer.prewarmAll()
            launch {
                prewarmGymAssets(context)
            }
        }
    }

    // Back button from secondary tabs returns cleanly to Home
    BackHandler(enabled = !isSplashVisible && currentTab != AppTab.HOME) {
        currentTab = AppTab.HOME
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundDark)
    ) {
        Scaffold(
            modifier = Modifier
                .fillMaxSize()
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
                                    quoteState = quoteState,
                                    onRefreshQuote = { quoteViewModel.nextOfflineQuote() },
                                    onToggleDay = { goalId, dayIndex, isChecked ->
                                        if (isChecked) {
                                            UiCombatSfxPlayer.play(CombatUiSfx.AURA_LOCK_IMPACT)
                                        }
                                        goalViewModel.toggleDay(goalId, dayIndex, isChecked)
                                    },
                                    onLogWeight = { goalId, weight ->
                                        UiCombatSfxPlayer.play(CombatUiSfx.POWER_FORGE_HIT)
                                        goalViewModel.logWeight(goalId, weight)
                                        scope.launch {
                                            snackbarHostState.showSnackbar("Weight logged")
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
                                        UiCombatSfxPlayer.play(CombatUiSfx.POWER_FORGE_HIT)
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
                                            snackbarHostState.showSnackbar("Tracker created: $name")
                                        }
                                    },
                                    onCreateWeightTracker = { name, unit, startWeight, targetWeight, colorIndex, priority ->
                                        UiCombatSfxPlayer.play(CombatUiSfx.POWER_FORGE_HIT)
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
                                            snackbarHostState.showSnackbar("Weight tracker created: $name")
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

                                AppTab.FOOD -> FoodScreen(
                                    uiState = foodUiState,
                                    onPreviousDay = { foodViewModel.previousDay() },
                                    onNextDay = { foodViewModel.nextDay() },
                                    onJumpToday = { foodViewModel.jumpToToday() },
                                    onSelectDate = { date -> foodViewModel.selectDate(date) },
                                    onLogPreSavedFood = { food, qty, mealId ->
                                        UiCombatSfxPlayer.play(CombatUiSfx.POWER_FORGE_HIT)
                                        foodViewModel.logPreSavedFood(food, qty, mealId)
                                        scope.launch {
                                            snackbarHostState.showSnackbar("Logged ${food.name}")
                                        }
                                    },
                                    onLogCustomFood = { name, qty, unit, p, c, f, mealId ->
                                        UiCombatSfxPlayer.play(CombatUiSfx.POWER_FORGE_HIT)
                                        foodViewModel.logCustomFood(name, qty, unit, p, c, f, mealId)
                                        scope.launch {
                                            snackbarHostState.showSnackbar("Logged $name")
                                        }
                                    },
                                    onUpdateEntry = { entry, newQty, newMealId ->
                                        foodViewModel.updateEntryQuantity(entry, newQty, newMealId)
                                        scope.launch {
                                            snackbarHostState.showSnackbar("Updated ${entry.foodName}")
                                        }
                                    },
                                    onDeleteLog = { id ->
                                        foodViewModel.deleteLog(id)
                                    },
                                    onAddMeal = { mealName ->
                                        val added = foodViewModel.addMeal(mealName)
                                        if (added != null) {
                                            scope.launch {
                                                snackbarHostState.showSnackbar("Added meal: ${added.name}")
                                            }
                                        }
                                    },
                                    onDeleteMeal = { mealId ->
                                        val label = foodUiState.meals.firstOrNull { it.id == mealId }?.name ?: "Meal"
                                        foodViewModel.deleteMeal(mealId)
                                        scope.launch {
                                            snackbarHostState.showSnackbar("Deleted $label")
                                        }
                                    },
                                    onRestoreDefaultMeals = {
                                        foodViewModel.restoreDefaultMeals()
                                        scope.launch {
                                            snackbarHostState.showSnackbar("Default meals restored")
                                        }
                                    },
                                    onUpdateTargets = { p, c, f ->
                                        foodViewModel.updateTargets(p, c, f)
                                        scope.launch {
                                            snackbarHostState.showSnackbar("Daily macro targets updated")
                                        }
                                    }
                                )

                                AppTab.GYM -> TitanGymScreen(
                                    isTabActive = isSelected && !isSplashVisible,
                                    socialBadgeText = socialBadgeText,
                                    pendingRequestsCount = pendingRequestsCount,
                                    socialHubContent = { slotModifier ->
                                        val signedInUser = currentUser
                                        if (signedInUser == null) {
                                            GoogleSignInScreen(
                                                onAuthSuccess = { /* AuthStateListener updates currentUser reactively */ },
                                                embeddedInTab = true,
                                                modifier = slotModifier
                                            )
                                        } else {
                                            key(signedInUser.uid) {
                                                AuthenticatedSocialHubSlot(
                                                    currentUserId = signedInUser.uid,
                                                    googleDisplayName = signedInUser.displayName ?: "",
                                                    computedFitnessScore = computedFitnessScore,
                                                    modifier = slotModifier
                                                )
                                            }
                                        }
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }

        // Only runs when signed in with Google; syncs shared goals for approved followers,
        // forwards Social Hub snackbars, updates pending-request badge, and hosts Super Admin Console.
        val signedInUser = currentUser
        if (signedInUser != null) {
            key(signedInUser.uid) {
                AuthenticatedSocialSyncAndAdmin(
                    currentUserId = signedInUser.uid,
                    googleDisplayName = signedInUser.displayName ?: "",
                    adminEmail = signedInUser.email.orEmpty(),
                    goalsWithProgress = goalsWithProgress,
                    computedFitnessScore = computedFitnessScore,
                    snackbarHostState = snackbarHostState,
                    onBadgeUpdate = { badge, pendingCount ->
                        socialBadgeText = badge
                        pendingRequestsCount = pendingCount
                    }
                )
            }
        }
    }
}

@Composable
private fun AuthenticatedSocialSyncAndAdmin(
    currentUserId: String,
    googleDisplayName: String,
    adminEmail: String,
    goalsWithProgress: List<GoalWithProgress>,
    computedFitnessScore: Long,
    snackbarHostState: SnackbarHostState,
    onBadgeUpdate: (badgeText: String?, pendingCount: Int) -> Unit
) {
    val socialViewModel = rememberScopedSocialViewModel(
        currentUserId = currentUserId,
        googleDisplayName = googleDisplayName
    )

    val gateState by socialViewModel.gateState.collectAsStateWithLifecycle()
    val followingState by socialViewModel.followingState.collectAsStateWithLifecycle()
    val followersState by socialViewModel.followersState.collectAsStateWithLifecycle()
    val socialFeedback by socialViewModel.feedback.collectAsStateWithLifecycle()
    val isSuperAdmin by socialViewModel.isSuperAdmin.collectAsStateWithLifecycle()
    val adminConsoleOpen by socialViewModel.adminConsoleOpen.collectAsStateWithLifecycle()
    val adminUsersState by socialViewModel.adminUsersState.collectAsStateWithLifecycle()
    val isAdminActionBusy by socialViewModel.isAdminActionBusy.collectAsStateWithLifecycle()
    val adminActionError by socialViewModel.adminActionError.collectAsStateWithLifecycle()

    val isUnlocked = gateState is AccountGateState.Unlocked

    LaunchedEffect(isUnlocked, followingState, followersState) {
        if (!isUnlocked) {
            onBadgeUpdate(null, 0)
        } else {
            val following = (followingState as? SocialUiState.Success)?.data.orEmpty()
            val followers = (followersState as? SocialUiState.Success)?.data.orEmpty()
            val acceptedFollowing = following.count { it.isAccepted }
            val acceptedFollowers = followers.count { it.isAccepted }
            val pendingIncoming = followers.count { it.isPending }
            val badge = if (acceptedFollowing + acceptedFollowers > 0) {
                "$acceptedFollowing/$acceptedFollowers"
            } else {
                null
            }
            onBadgeUpdate(badge, pendingIncoming)
        }
    }

    LaunchedEffect(isUnlocked, computedFitnessScore) {
        if (isUnlocked) {
            socialViewModel.syncFitnessScoreIfChanged(computedFitnessScore)
        }
    }

    LaunchedEffect(isUnlocked, goalsWithProgress) {
        if (isUnlocked) {
            socialViewModel.syncSharedGoalsIfChanged(goalsWithProgress)
        }
    }

    LaunchedEffect(socialFeedback.message) {
        val msg = socialFeedback.message
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            socialViewModel.clearFeedback()
        }
    }

    if (isUnlocked && isSuperAdmin && adminConsoleOpen) {
        SuperAdminConsoleDialog(
            currentAdminUid = currentUserId,
            adminEmail = adminEmail,
            usersState = adminUsersState,
            isBusy = isAdminActionBusy,
            errorMessage = adminActionError,
            onClearError = { socialViewModel.clearAdminActionError() },
            onEditUser = { uid, username, displayName, bio, warriorId, fitnessScore, publicProfile, newPass, onDone ->
                socialViewModel.adminEditUser(
                    targetUserId = uid,
                    targetUsername = username,
                    displayName = displayName,
                    bio = bio,
                    favoriteWarriorId = warriorId,
                    fitnessScore = fitnessScore,
                    publicProfile = publicProfile,
                    newPassword = newPass,
                    onSuccess = onDone
                )
            },
            onDeleteUser = { target, onDone ->
                socialViewModel.adminDeleteUser(target, onSuccess = onDone)
            },
            onDismiss = { socialViewModel.closeAdminConsole() }
        )
    }
}

@Composable
private fun AuthenticatedSocialHubSlot(
    currentUserId: String,
    googleDisplayName: String,
    computedFitnessScore: Long,
    modifier: Modifier = Modifier
) {
    val socialViewModel = rememberScopedSocialViewModel(
        currentUserId = currentUserId,
        googleDisplayName = googleDisplayName
    )

    val context = LocalContext.current
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val sessionPrefs = remember(context) { WarriorSessionPrefs(context) }
    val scope = rememberCoroutineScope()

    val handleSignOut: () -> Unit = {
        sessionPrefs.clear()
        signOutGoogleAccount(
            credentialManager = credentialManager,
            scope = scope
        )
    }

    val gateState by socialViewModel.gateState.collectAsStateWithLifecycle()
    val isAuthActionBusy by socialViewModel.isAuthActionBusy.collectAsStateWithLifecycle()
    val authFormError by socialViewModel.authFormError.collectAsStateWithLifecycle()
    val usernameCheckStatus by socialViewModel.usernameCheckStatus.collectAsStateWithLifecycle()

    if (gateState !is AccountGateState.Unlocked) {
        WarriorCredentialsGateScreen(
            gateState = gateState,
            isBusy = isAuthActionBusy,
            errorMessage = authFormError,
            usernameCheckStatus = usernameCheckStatus,
            initialFitnessScore = computedFitnessScore,
            onCheckUsername = { socialViewModel.checkUsernameAvailability(it) },
            onRegister = { username, pass, confirm, display, bio, warriorId, score ->
                socialViewModel.registerAccount(username, pass, confirm, display, bio, warriorId, score)
            },
            onUnlock = { username, pass ->
                socialViewModel.unlockWithCredentials(username, pass)
            },
            onResetPassword = { newPass, confirm ->
                socialViewModel.resetVaultPassword(newPass, confirm)
            },
            onRetryBootstrap = { socialViewModel.bootstrapAccount() },
            onClearError = { socialViewModel.clearAuthFormError() },
            onSignOut = handleSignOut,
            embeddedInTab = true,
            modifier = modifier
        )
        return
    }

    val myProfileState by socialViewModel.myProfileState.collectAsStateWithLifecycle()
    val communityState by socialViewModel.communityProfilesState.collectAsStateWithLifecycle()
    val followingState by socialViewModel.followingState.collectAsStateWithLifecycle()
    val followersState by socialViewModel.followersState.collectAsStateWithLifecycle()
    val pendingFollowUids by socialViewModel.pendingFollowUids.collectAsStateWithLifecycle()
    val exactSearchResult by socialViewModel.exactSearchResult.collectAsStateWithLifecycle()
    val isSearchingUsername by socialViewModel.isSearchingUsername.collectAsStateWithLifecycle()
    val viewingFriendTarget by socialViewModel.viewingFriendTarget.collectAsStateWithLifecycle()
    val friendGoalsState by socialViewModel.friendGoalsState.collectAsStateWithLifecycle()
    val isDeletingAccount by socialViewModel.isDeletingAccount.collectAsStateWithLifecycle()
    val deleteAccountError by socialViewModel.deleteAccountError.collectAsStateWithLifecycle()
    val isSuperAdmin by socialViewModel.isSuperAdmin.collectAsStateWithLifecycle()

    val myProfile = (myProfileState as? SocialUiState.Success)?.data
        ?: (gateState as? AccountGateState.Unlocked)?.profile

    GymCommunityContent(
        currentUserId = currentUserId,
        myProfile = myProfile,
        communityState = communityState,
        followingState = followingState,
        followersState = followersState,
        pendingFollowUids = pendingFollowUids,
        exactSearchResult = exactSearchResult,
        isSearchingUsername = isSearchingUsername,
        viewingFriendTarget = viewingFriendTarget,
        friendGoalsState = friendGoalsState,
        onSearchExactUsername = { socialViewModel.searchExactUsername(it) },
        onClearExactSearch = { socialViewModel.clearExactSearch() },
        onToggleFollow = { target, hasExistingEdge, wasAccepted ->
            socialViewModel.toggleFollow(target, hasExistingEdge, wasAccepted)
        },
        onUnfollowByUid = { uid, username, wasPending ->
            socialViewModel.unfollowByUid(uid, username, wasPending)
        },
        onAcceptFollowRequest = { followerUid, followerUsername ->
            socialViewModel.acceptFollowRequest(followerUid, followerUsername)
        },
        onDeclineOrRemoveFollower = { followerUid, followerUsername, wasPending ->
            socialViewModel.declineOrRemoveFollower(followerUid, followerUsername, wasPending)
        },
        onViewFriendGoals = { target ->
            socialViewModel.openFriendGoals(target)
        },
        onCloseFriendGoals = {
            socialViewModel.closeFriendGoals()
        },
        onUpdateProfile = { name, bio, warriorId, publicProfile ->
            socialViewModel.updateMyProfile(name, bio, warriorId, publicProfile)
        },
        onLockVault = { socialViewModel.lockVault() },
        onSignOut = handleSignOut,
        isDeletingAccount = isDeletingAccount,
        deleteAccountError = deleteAccountError,
        onClearDeleteError = { socialViewModel.clearDeleteAccountError() },
        onDeleteAccount = { password ->
            socialViewModel.deleteAccount(password) {
                deleteAuthUserAndSignOut(
                    credentialManager = credentialManager,
                    scope = scope
                )
            }
        },
        isSuperAdmin = isSuperAdmin,
        onOpenAdminConsole = { socialViewModel.openAdminConsole() },
        modifier = modifier
    )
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
