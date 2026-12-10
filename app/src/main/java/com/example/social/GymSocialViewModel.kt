package com.example.social

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ui.GoalWithProgress
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface SocialUiState<out T> {
    data object Loading : SocialUiState<Nothing>
    data class Success<T>(val data: T) : SocialUiState<T>
    data class Error(val message: String) : SocialUiState<Nothing>
}

sealed interface AccountGateState {
    data object Loading : AccountGateState
    data class NeedsRegistration(val suggestedDisplayName: String) : AccountGateState
    data class NeedsUnlock(val expectedUsername: String, val profile: GymProfile) : AccountGateState
    data class Unlocked(val profile: GymProfile) : AccountGateState
    data class Error(val message: String) : AccountGateState
}

enum class UsernameCheckStatus {
    IDLE,
    CHECKING,
    AVAILABLE,
    TAKEN,
    INVALID
}

data class GymCommunityUiFeedback(
    val message: String? = null,
    val isError: Boolean = false
)

/**
 * Per-user scoped ViewModel managing Warrior Credentials (unique @username + salted password vault)
 * and the real-time Firestore Gym Squad & Follow community.
 *
 * Instantiate ONLY when signed in via `viewModel(key = currentUserId, factory = viewModelFactory { ... })`.
 */
class GymSocialViewModel(
    private val repository: GymSocialRepository,
    val currentUserId: String,
    private val googleDisplayName: String,
    private val sessionPrefs: WarriorSessionPrefs
) : ViewModel() {

    private val initialUnlockedProfile: GymProfile? = sessionPrefs.loadUnlockedProfile(currentUserId)

    private val _gateState = MutableStateFlow<AccountGateState>(
        if (initialUnlockedProfile != null) {
            AccountGateState.Unlocked(initialUnlockedProfile)
        } else {
            AccountGateState.Loading
        }
    )
    val gateState: StateFlow<AccountGateState> = _gateState.asStateFlow()

    private val _isAuthActionBusy = MutableStateFlow(false)
    val isAuthActionBusy: StateFlow<Boolean> = _isAuthActionBusy.asStateFlow()

    private val _authFormError = MutableStateFlow<String?>(null)
    val authFormError: StateFlow<String?> = _authFormError.asStateFlow()

    private val _usernameCheckStatus = MutableStateFlow(UsernameCheckStatus.IDLE)
    val usernameCheckStatus: StateFlow<UsernameCheckStatus> = _usernameCheckStatus.asStateFlow()

    private val _pendingFollowUids = MutableStateFlow<Set<String>>(emptySet())
    val pendingFollowUids: StateFlow<Set<String>> = _pendingFollowUids.asStateFlow()

    private val _exactSearchResult = MutableStateFlow<GymProfile?>(null)
    val exactSearchResult: StateFlow<GymProfile?> = _exactSearchResult.asStateFlow()

    private val _isSearchingUsername = MutableStateFlow(false)
    val isSearchingUsername: StateFlow<Boolean> = _isSearchingUsername.asStateFlow()

    private val _feedback = MutableStateFlow(GymCommunityUiFeedback())
    val feedback: StateFlow<GymCommunityUiFeedback> = _feedback.asStateFlow()

    private val _isDeletingAccount = MutableStateFlow(false)
    val isDeletingAccount: StateFlow<Boolean> = _isDeletingAccount.asStateFlow()

    private val _deleteAccountError = MutableStateFlow<String?>(null)
    val deleteAccountError: StateFlow<String?> = _deleteAccountError.asStateFlow()

    private val _isSuperAdmin = MutableStateFlow(false)
    val isSuperAdmin: StateFlow<Boolean> = _isSuperAdmin.asStateFlow()

    private val _adminConsoleOpen = MutableStateFlow(false)
    val adminConsoleOpen: StateFlow<Boolean> = _adminConsoleOpen.asStateFlow()

    private val _adminUsersState = MutableStateFlow<SocialUiState<List<GymProfile>>>(SocialUiState.Loading)
    val adminUsersState: StateFlow<SocialUiState<List<GymProfile>>> = _adminUsersState.asStateFlow()

    private val _isAdminActionBusy = MutableStateFlow(false)
    val isAdminActionBusy: StateFlow<Boolean> = _isAdminActionBusy.asStateFlow()

    private val _adminActionError = MutableStateFlow<String?>(null)
    val adminActionError: StateFlow<String?> = _adminActionError.asStateFlow()

    private val _viewingFriendTarget = MutableStateFlow<FriendGoalsTarget?>(null)
    val viewingFriendTarget: StateFlow<FriendGoalsTarget?> = _viewingFriendTarget.asStateFlow()

    private val _friendGoalsState = MutableStateFlow<SocialUiState<SharedGoalsSnapshot?>>(SocialUiState.Loading)
    val friendGoalsState: StateFlow<SocialUiState<SharedGoalsSnapshot?>> = _friendGoalsState.asStateFlow()

    private var adminUsersJob: Job? = null
    private var friendGoalsJob: Job? = null
    private var lastSyncedFitnessScore: Long = -1L
    private var lastSyncedGoalsSignature: Int = Int.MIN_VALUE

    val myProfileState: StateFlow<SocialUiState<GymProfile?>> =
        repository.observeMyProfile(currentUserId)
            .map<GymProfile?, SocialUiState<GymProfile?>> { SocialUiState.Success(it) }
            .catch { error ->
                val firestoreError = unwrapFirestoreError(error)
                if (firestoreError == null && error is CancellationException) throw error
                val root = firestoreError ?: error
                Log.w(TAG, "Error observing my gym profile", root)
                emit(SocialUiState.Error(root.message ?: "Unable to sync your warrior profile"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = SocialUiState.Loading
            )

    val communityProfilesState: StateFlow<SocialUiState<List<GymProfile>>> =
        repository.observeCommunityProfiles()
            .map<List<GymProfile>, SocialUiState<List<GymProfile>>> { profiles ->
                val sorted = profiles.sortedByDescending { it.updatedAt ?: it.createdAt ?: Timestamp(0, 0) }
                SocialUiState.Success(sorted)
            }
            .catch { error ->
                val firestoreError = unwrapFirestoreError(error)
                if (firestoreError == null && error is CancellationException) throw error
                val root = firestoreError ?: error
                Log.w(TAG, "Error observing community profiles", root)
                emit(SocialUiState.Error(root.message ?: "Unable to load Gym Squad"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = SocialUiState.Loading
            )

    val followingState: StateFlow<SocialUiState<List<GymFollow>>> =
        repository.observeFollowing(currentUserId)
            .map<List<GymFollow>, SocialUiState<List<GymFollow>>> { follows ->
                val sorted = follows.sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                SocialUiState.Success(sorted)
            }
            .catch { error ->
                val firestoreError = unwrapFirestoreError(error)
                if (firestoreError == null && error is CancellationException) throw error
                val root = firestoreError ?: error
                Log.w(TAG, "Error observing following list", root)
                emit(SocialUiState.Error(root.message ?: "Unable to load following list"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = SocialUiState.Loading
            )

    val followersState: StateFlow<SocialUiState<List<GymFollow>>> =
        repository.observeFollowers(currentUserId)
            .map<List<GymFollow>, SocialUiState<List<GymFollow>>> { follows ->
                val sorted = follows.sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                SocialUiState.Success(sorted)
            }
            .catch { error ->
                val firestoreError = unwrapFirestoreError(error)
                if (firestoreError == null && error is CancellationException) throw error
                val root = firestoreError ?: error
                Log.w(TAG, "Error observing followers list", root)
                emit(SocialUiState.Error(root.message ?: "Unable to load followers list"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = SocialUiState.Loading
            )

    init {
        viewModelScope.launch {
            _isSuperAdmin.value = repository.checkIsSuperAdmin()
        }
        if (initialUnlockedProfile != null) {
            refreshUnlockedProfileSilently()
        } else {
            bootstrapAccount()
        }
    }

    private fun refreshUnlockedProfileSilently() {
        viewModelScope.launch {
            repository.loadAccountBootstrap(currentUserId)
                .onSuccess { bootstrap ->
                    val profile = bootstrap.profile
                    val creds = bootstrap.credentials
                    if (profile != null && creds != null) {
                        sessionPrefs.markUnlocked(profile)
                        if (_gateState.value is AccountGateState.Unlocked) {
                            _gateState.value = AccountGateState.Unlocked(profile)
                        }
                    } else {
                        // Account record was deleted remotely; return cleanly to registration
                        sessionPrefs.clear()
                        val suggested = googleDisplayName.trim().ifBlank { "Titan Warrior" }
                        _gateState.value = AccountGateState.NeedsRegistration(suggestedDisplayName = suggested)
                    }
                }
            // On transient offline error, keep the cached unlocked session active so the user isn't kicked out
        }
    }

    fun bootstrapAccount() {
        viewModelScope.launch {
            _gateState.value = AccountGateState.Loading
            _authFormError.value = null
            repository.loadAccountBootstrap(currentUserId)
                .onSuccess { bootstrap ->
                    val profile = bootstrap.profile
                    val creds = bootstrap.credentials
                    if (profile != null && creds != null) {
                        if (sessionPrefs.loadUnlockedProfile(currentUserId) != null) {
                            sessionPrefs.markUnlocked(profile)
                            _gateState.value = AccountGateState.Unlocked(profile)
                        } else {
                            _gateState.value = AccountGateState.NeedsUnlock(
                                expectedUsername = creds.username,
                                profile = profile
                            )
                        }
                    } else {
                        val suggested = googleDisplayName.trim().ifBlank { "Titan Warrior" }
                        _gateState.value = AccountGateState.NeedsRegistration(suggestedDisplayName = suggested)
                    }
                }
                .onFailure { err ->
                    _gateState.value = AccountGateState.Error(
                        err.localizedMessage ?: "Could not connect to database. Check your internet and retry."
                    )
                }
        }
    }

    fun checkUsernameAvailability(rawUsername: String) {
        val normalized = PasswordVaultCrypto.normalizeUsername(rawUsername)
        if (normalized.isEmpty()) {
            _usernameCheckStatus.value = UsernameCheckStatus.IDLE
            return
        }
        if (!PasswordVaultCrypto.isValidUsername(normalized)) {
            _usernameCheckStatus.value = UsernameCheckStatus.INVALID
            return
        }
        viewModelScope.launch {
            _usernameCheckStatus.value = UsernameCheckStatus.CHECKING
            repository.checkUsernameAvailable(normalized)
                .onSuccess { available ->
                    _usernameCheckStatus.value = if (available) {
                        UsernameCheckStatus.AVAILABLE
                    } else {
                        UsernameCheckStatus.TAKEN
                    }
                }
                .onFailure {
                    _usernameCheckStatus.value = UsernameCheckStatus.IDLE
                }
        }
    }

    fun registerAccount(
        rawUsername: String,
        password: String,
        confirmPassword: String,
        displayName: String,
        bio: String,
        favoriteWarriorId: String,
        initialFitnessScore: Long
    ) {
        val normalized = PasswordVaultCrypto.normalizeUsername(rawUsername)
        when {
            !PasswordVaultCrypto.isValidUsername(normalized) -> {
                _authFormError.value = "Username must be 3–20 lowercase letters, numbers, or underscores."
                return
            }
            password.length < 6 -> {
                _authFormError.value = "Password must be at least 6 characters."
                return
            }
            password != confirmPassword -> {
                _authFormError.value = "Passwords do not match."
                return
            }
            displayName.trim().isEmpty() -> {
                _authFormError.value = "Enter a warrior display name."
                return
            }
        }

        viewModelScope.launch {
            _isAuthActionBusy.value = true
            _authFormError.value = null
            repository.registerWarriorAccount(
                rawUsername = normalized,
                password = password,
                displayName = displayName,
                bio = bio,
                favoriteWarriorId = favoriteWarriorId,
                fitnessScore = initialFitnessScore
            ).onSuccess { profile ->
                _isAuthActionBusy.value = false
                sessionPrefs.markUnlocked(profile)
                _gateState.value = AccountGateState.Unlocked(profile)
            }.onFailure { err ->
                _isAuthActionBusy.value = false
                _authFormError.value = err.localizedMessage ?: "Failed to create warrior account."
            }
        }
    }

    fun unlockWithCredentials(enteredUsername: String, enteredPassword: String) {
        val current = _gateState.value
        if (current !is AccountGateState.NeedsUnlock) return

        val normalized = PasswordVaultCrypto.normalizeUsername(enteredUsername)
        if (normalized.isEmpty() || enteredPassword.isEmpty()) {
            _authFormError.value = "Enter your unique @username and password."
            return
        }

        viewModelScope.launch {
            _isAuthActionBusy.value = true
            _authFormError.value = null
            repository.verifyVaultCredentials(currentUserId, normalized, enteredPassword)
                .onSuccess { ok ->
                    _isAuthActionBusy.value = false
                    if (ok) {
                        sessionPrefs.markUnlocked(current.profile)
                        _gateState.value = AccountGateState.Unlocked(current.profile)
                    } else {
                        _authFormError.value = "Invalid username or password."
                    }
                }
                .onFailure { err ->
                    _isAuthActionBusy.value = false
                    _authFormError.value = err.localizedMessage ?: "Verification failed."
                }
        }
    }

    fun resetVaultPassword(newPassword: String, confirmPassword: String) {
        if (newPassword.length < 6) {
            _authFormError.value = "New password must be at least 6 characters."
            return
        }
        if (newPassword != confirmPassword) {
            _authFormError.value = "Passwords do not match."
            return
        }

        val current = _gateState.value
        viewModelScope.launch {
            _isAuthActionBusy.value = true
            _authFormError.value = null
            repository.resetVaultPassword(currentUserId, newPassword)
                .onSuccess {
                    _isAuthActionBusy.value = false
                    if (current is AccountGateState.NeedsUnlock) {
                        sessionPrefs.markUnlocked(current.profile)
                        _gateState.value = AccountGateState.Unlocked(current.profile)
                    }
                    _feedback.value = GymCommunityUiFeedback("Vault password updated")
                }
                .onFailure { err ->
                    _isAuthActionBusy.value = false
                    _authFormError.value = err.localizedMessage ?: "Failed to update password."
                }
        }
    }

    fun lockVault() {
        sessionPrefs.clear()
        val liveProfile = (myProfileState.value as? SocialUiState.Success)?.data
            ?: (_gateState.value as? AccountGateState.Unlocked)?.profile
        if (liveProfile != null) {
            _authFormError.value = null
            _gateState.value = AccountGateState.NeedsUnlock(
                expectedUsername = liveProfile.username,
                profile = liveProfile
            )
        }
    }

    fun clearAuthFormError() {
        _authFormError.value = null
    }

    fun updateMyProfile(
        displayName: String,
        bio: String,
        favoriteWarriorId: String,
        publicProfile: Boolean
    ) {
        val currentProfile = currentUnlockedProfile() ?: return
        viewModelScope.launch {
            repository.updateProfile(
                userId = currentUserId,
                displayName = displayName,
                bio = bio,
                favoriteWarriorId = favoriteWarriorId,
                fitnessScore = currentProfile.fitnessScore,
                publicProfile = publicProfile
            ).onSuccess {
                sessionPrefs.markUnlocked(
                    currentProfile.copy(
                        displayName = displayName.trim().take(40),
                        bio = bio.trim().take(180),
                        favoriteWarriorId = favoriteWarriorId.trim().lowercase().ifBlank { "avatar_bolt" }.take(30),
                        publicProfile = publicProfile
                    )
                )
                _feedback.value = GymCommunityUiFeedback("Warrior profile updated")
            }.onFailure { err ->
                _feedback.value = GymCommunityUiFeedback(
                    err.localizedMessage ?: "Could not update profile",
                    isError = true
                )
            }
        }
    }

    fun syncFitnessScoreIfChanged(computedFitnessScore: Long) {
        val safeScore = computedFitnessScore.coerceIn(0L, 1_000_000L)
        if (safeScore == lastSyncedFitnessScore) return
        val profile = currentUnlockedProfile() ?: return
        if (profile.fitnessScore == safeScore) {
            lastSyncedFitnessScore = safeScore
            return
        }
        lastSyncedFitnessScore = safeScore
        viewModelScope.launch {
            repository.updateProfile(
                userId = currentUserId,
                displayName = profile.displayName,
                bio = profile.bio,
                favoriteWarriorId = profile.favoriteWarriorId,
                fitnessScore = safeScore,
                publicProfile = profile.publicProfile
            )
        }
    }

    fun searchExactUsername(rawQuery: String) {
        val normalized = PasswordVaultCrypto.normalizeUsername(rawQuery)
        if (normalized.isEmpty()) {
            _exactSearchResult.value = null
            return
        }
        if (!PasswordVaultCrypto.isValidUsername(normalized)) {
            _feedback.value = GymCommunityUiFeedback("Use 3–20 lowercase letters, digits, or _", isError = true)
            return
        }
        viewModelScope.launch {
            _isSearchingUsername.value = true
            repository.findProfileByUsername(normalized)
                .onSuccess { profile ->
                    _isSearchingUsername.value = false
                    _exactSearchResult.value = profile
                    if (profile == null) {
                        _feedback.value = GymCommunityUiFeedback("No warrior found for @$normalized")
                    }
                }
                .onFailure { err ->
                    _isSearchingUsername.value = false
                    _feedback.value = GymCommunityUiFeedback(
                        err.localizedMessage ?: "Search failed",
                        isError = true
                    )
                }
        }
    }

    fun clearExactSearch() {
        _exactSearchResult.value = null
    }

    fun syncSharedGoalsIfChanged(goalsWithProgress: List<GoalWithProgress>) {
        if (currentUnlockedProfile() == null) return
        val signature = goalsWithProgress.map { item ->
            listOf(
                item.goal.id,
                item.goal.name,
                item.goal.priority,
                item.goal.isSingular,
                item.goal.isWeightTracker,
                item.completedDays.size,
                item.totalDays,
                (item.progressPercentage * 100f).toInt(),
                item.weightEntries.lastOrNull()?.weight
            )
        }.hashCode()
        if (signature == lastSyncedGoalsSignature) return
        lastSyncedGoalsSignature = signature
        viewModelScope.launch {
            repository.syncMySharedGoals(currentUserId, goalsWithProgress)
                .onFailure {
                    // Reset signature so next change or reconnect can retry
                    lastSyncedGoalsSignature = Int.MIN_VALUE
                }
        }
    }

    fun toggleFollow(target: GymProfile, hasExistingEdge: Boolean, wasAccepted: Boolean = false) {
        val myProfile = currentUnlockedProfile() ?: return
        if (target.userId == currentUserId) return
        if (target.userId in _pendingFollowUids.value) return

        viewModelScope.launch {
            _pendingFollowUids.value = _pendingFollowUids.value + target.userId
            val result = if (hasExistingEdge) {
                repository.unfollowWarrior(target.userId)
            } else {
                repository.followWarrior(myProfile, target)
            }
            _pendingFollowUids.value = _pendingFollowUids.value - target.userId

            result.onSuccess {
                val msg = when {
                    hasExistingEdge && wasAccepted -> "Unfollowed @${target.username}"
                    hasExistingEdge -> "Cancelled request to @${target.username}"
                    else -> "Follow request sent to @${target.username}"
                }
                _feedback.value = GymCommunityUiFeedback(msg)
            }.onFailure { err ->
                _feedback.value = GymCommunityUiFeedback(
                    err.localizedMessage ?: "Follow update failed",
                    isError = true
                )
            }
        }
    }

    fun unfollowByUid(targetUid: String, targetUsername: String, wasPending: Boolean = false) {
        if (targetUid in _pendingFollowUids.value) return
        viewModelScope.launch {
            _pendingFollowUids.value = _pendingFollowUids.value + targetUid
            repository.unfollowWarrior(targetUid)
                .onSuccess {
                    val msg = if (wasPending) {
                        "Cancelled request to @$targetUsername"
                    } else {
                        "Unfollowed @$targetUsername"
                    }
                    _feedback.value = GymCommunityUiFeedback(msg)
                }
                .onFailure { err ->
                    _feedback.value = GymCommunityUiFeedback(
                        err.localizedMessage ?: "Could not update follow status",
                        isError = true
                    )
                }
            _pendingFollowUids.value = _pendingFollowUids.value - targetUid
        }
    }

    fun acceptFollowRequest(followerUid: String, followerUsername: String) {
        if (followerUid in _pendingFollowUids.value) return
        viewModelScope.launch {
            _pendingFollowUids.value = _pendingFollowUids.value + followerUid
            repository.acceptFollowRequest(followerUid)
                .onSuccess {
                    _feedback.value = GymCommunityUiFeedback("Accepted @$followerUsername — they can now view your goals & progress")
                }
                .onFailure { err ->
                    _feedback.value = GymCommunityUiFeedback(
                        err.localizedMessage ?: "Could not approve request",
                        isError = true
                    )
                }
            _pendingFollowUids.value = _pendingFollowUids.value - followerUid
        }
    }

    fun declineOrRemoveFollower(followerUid: String, followerUsername: String, wasPending: Boolean) {
        if (followerUid in _pendingFollowUids.value) return
        viewModelScope.launch {
            _pendingFollowUids.value = _pendingFollowUids.value + followerUid
            repository.declineOrRemoveFollower(followerUid)
                .onSuccess {
                    val msg = if (wasPending) {
                        "Declined follow request from @$followerUsername"
                    } else {
                        "Removed @$followerUsername from your followers"
                    }
                    _feedback.value = GymCommunityUiFeedback(msg)
                }
                .onFailure { err ->
                    _feedback.value = GymCommunityUiFeedback(
                        err.localizedMessage ?: "Could not update follower",
                        isError = true
                    )
                }
            _pendingFollowUids.value = _pendingFollowUids.value - followerUid
        }
    }

    fun openFriendGoals(target: FriendGoalsTarget) {
        _viewingFriendTarget.value = target
        _friendGoalsState.value = SocialUiState.Loading
        friendGoalsJob?.cancel()
        friendGoalsJob = viewModelScope.launch {
            repository.fetchFriendSharedGoals(target.userId)
                .onSuccess { snapshot ->
                    _friendGoalsState.value = SocialUiState.Success(snapshot)
                }
                .onFailure { err ->
                    val msg = err.localizedMessage
                        ?: "Unable to load goals. Your follow request must be approved first."
                    _friendGoalsState.value = SocialUiState.Error(msg)
                }
        }
    }

    fun closeFriendGoals() {
        friendGoalsJob?.cancel()
        friendGoalsJob = null
        _viewingFriendTarget.value = null
    }

    fun clearFeedback() {
        _feedback.value = GymCommunityUiFeedback()
    }

    fun clearDeleteAccountError() {
        _deleteAccountError.value = null
    }

    fun deleteAccount(password: String, onFirestoreDeleted: () -> Unit) {
        if (_isDeletingAccount.value) return
        if (password.isEmpty()) {
            _deleteAccountError.value = "Enter your warrior password to confirm deletion."
            return
        }
        viewModelScope.launch {
            _isDeletingAccount.value = true
            _deleteAccountError.value = null
            repository.deleteWarriorAccount(currentUserId, password)
                .onSuccess {
                    sessionPrefs.clear()
                    _isDeletingAccount.value = false
                    onFirestoreDeleted()
                }
                .onFailure { err ->
                    _isDeletingAccount.value = false
                    _deleteAccountError.value = err.localizedMessage ?: "Failed to delete account."
                }
        }
    }

    fun openAdminConsole() {
        if (!_isSuperAdmin.value) return
        _adminActionError.value = null
        _adminConsoleOpen.value = true
        if (adminUsersJob?.isActive == true) return
        _adminUsersState.value = SocialUiState.Loading
        adminUsersJob = viewModelScope.launch {
            repository.observeAllProfilesForAdmin()
                .catch { error ->
                    val firestoreError = unwrapFirestoreError(error)
                    if (firestoreError == null && error is CancellationException) throw error
                    val root = firestoreError ?: error
                    Log.w(TAG, "Admin users observer failed", root)
                    _adminUsersState.value = SocialUiState.Error(
                        root.localizedMessage ?: "Unable to load users directory."
                    )
                }
                .collect { profiles ->
                    val sorted = profiles.sortedByDescending { it.updatedAt ?: it.createdAt ?: Timestamp(0, 0) }
                    _adminUsersState.value = SocialUiState.Success(sorted)
                }
        }
    }

    fun closeAdminConsole() {
        adminUsersJob?.cancel()
        adminUsersJob = null
        _adminActionError.value = null
        _adminConsoleOpen.value = false
    }

    fun clearAdminActionError() {
        _adminActionError.value = null
    }

    fun adminEditUser(
        targetUserId: String,
        targetUsername: String,
        displayName: String,
        bio: String,
        favoriteWarriorId: String,
        fitnessScore: Long,
        publicProfile: Boolean,
        newPassword: String?,
        onSuccess: () -> Unit
    ) {
        if (!_isSuperAdmin.value || _isAdminActionBusy.value) return
        viewModelScope.launch {
            _isAdminActionBusy.value = true
            _adminActionError.value = null
            repository.adminUpdateUserProfile(
                targetUserId = targetUserId,
                displayName = displayName,
                bio = bio,
                favoriteWarriorId = favoriteWarriorId,
                fitnessScore = fitnessScore,
                publicProfile = publicProfile,
                newPassword = newPassword
            ).onSuccess {
                _isAdminActionBusy.value = false
                val suffix = if (!newPassword.isNullOrBlank()) " & password reset" else ""
                _feedback.value = GymCommunityUiFeedback("Updated @$targetUsername$suffix")
                onSuccess()
            }.onFailure { err ->
                _isAdminActionBusy.value = false
                _adminActionError.value = err.localizedMessage ?: "Could not update user."
            }
        }
    }

    fun adminDeleteUser(target: GymProfile, onSuccess: () -> Unit) {
        if (!_isSuperAdmin.value || _isAdminActionBusy.value) return
        viewModelScope.launch {
            _isAdminActionBusy.value = true
            _adminActionError.value = null
            repository.adminDeleteUser(target.userId, target.username)
                .onSuccess {
                    _isAdminActionBusy.value = false
                    _feedback.value = GymCommunityUiFeedback("Deleted user @${target.username}")
                    onSuccess()
                }
                .onFailure { err ->
                    _isAdminActionBusy.value = false
                    _adminActionError.value = err.localizedMessage ?: "Could not delete user."
                }
        }
    }

    private fun currentUnlockedProfile(): GymProfile? {
        val live = (myProfileState.value as? SocialUiState.Success)?.data
        if (live != null) return live
        return (_gateState.value as? AccountGateState.Unlocked)?.profile
    }

    private fun unwrapFirestoreError(error: Throwable): FirebaseFirestoreException? {
        return generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
    }

    private companion object {
        const val TAG = "GymSocialVM"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}
