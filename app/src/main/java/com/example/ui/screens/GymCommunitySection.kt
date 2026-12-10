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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.CombatUiSfx
import com.example.audio.UiCombatSfxPlayer
import com.example.social.FriendGoalsTarget
import com.example.social.GymFollow
import com.example.social.GymProfile
import com.example.social.SharedGoalsSnapshot
import com.example.social.SocialUiState
import com.example.ui.components.ProfileAvatarBadge
import com.example.ui.components.ProfileAvatarPickerRow
import com.example.ui.components.ProfileAvatarPresets
import com.example.ui.components.RgbNeonCard
import com.example.ui.theme.ApexGold
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.NeonRed
import com.example.ui.theme.OnBackgroundMuted
import com.example.ui.theme.SurfaceDark
import com.example.ui.theme.TitanEmerald

private enum class SquadSubTab(val label: String) {
    DISCOVER("DISCOVER"),
    FOLLOWING("FOLLOWING"),
    FOLLOWERS("FOLLOWERS")
}

@Composable
fun GymCommunityContent(
    currentUserId: String,
    myProfile: GymProfile?,
    communityState: SocialUiState<List<GymProfile>>,
    followingState: SocialUiState<List<GymFollow>>,
    followersState: SocialUiState<List<GymFollow>>,
    pendingFollowUids: Set<String>,
    exactSearchResult: GymProfile?,
    isSearchingUsername: Boolean,
    viewingFriendTarget: FriendGoalsTarget? = null,
    friendGoalsState: SocialUiState<SharedGoalsSnapshot?> = SocialUiState.Loading,
    onSearchExactUsername: (String) -> Unit,
    onClearExactSearch: () -> Unit,
    onToggleFollow: (target: GymProfile, hasExistingEdge: Boolean, wasAccepted: Boolean) -> Unit,
    onUnfollowByUid: (targetUid: String, targetUsername: String, wasPending: Boolean) -> Unit,
    onAcceptFollowRequest: (followerUid: String, followerUsername: String) -> Unit,
    onDeclineOrRemoveFollower: (followerUid: String, followerUsername: String, wasPending: Boolean) -> Unit,
    onViewFriendGoals: (FriendGoalsTarget) -> Unit,
    onCloseFriendGoals: () -> Unit,
    onUpdateProfile: (displayName: String, bio: String, warriorId: String, publicProfile: Boolean) -> Unit,
    onLockVault: () -> Unit,
    onSignOut: () -> Unit,
    isDeletingAccount: Boolean = false,
    deleteAccountError: String? = null,
    onClearDeleteError: () -> Unit = {},
    onDeleteAccount: (password: String) -> Unit = {},
    isSuperAdmin: Boolean = false,
    onOpenAdminConsole: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    var activeSubTab by remember { mutableStateOf(SquadSubTab.DISCOVER) }
    var searchQuery by remember { mutableStateOf("") }
    var showEditProfileDialog by remember { mutableStateOf(false) }
    var showDeleteAccountDialog by remember { mutableStateOf(false) }

    val followingList = (followingState as? SocialUiState.Success)?.data.orEmpty()
    val followersList = (followersState as? SocialUiState.Success)?.data.orEmpty()

    val followingByUid = remember(followingList) { followingList.associateBy { it.followingUid } }
    val acceptedFollowingList = remember(followingList) { followingList.filter { it.isAccepted } }
    val pendingOutgoingList = remember(followingList) { followingList.filter { it.isPending } }

    val pendingIncomingRequests = remember(followersList) { followersList.filter { it.isPending } }
    val acceptedFollowersList = remember(followersList) { followersList.filter { it.isAccepted } }
    val acceptedFollowerUidSet = remember(acceptedFollowersList) { acceptedFollowersList.map { it.followerUid }.toSet() }

    val communityProfiles = (communityState as? SocialUiState.Success)?.data.orEmpty()
    val normalizedQuery = searchQuery.trim().lowercase().removePrefix("@")

    val discoverFiltered = remember(communityProfiles, normalizedQuery, currentUserId, exactSearchResult) {
        val base = communityProfiles.filter { it.userId != currentUserId }
        val combined = if (exactSearchResult != null &&
            exactSearchResult.userId != currentUserId &&
            base.none { it.userId == exactSearchResult.userId }
        ) {
            listOf(exactSearchResult) + base
        } else {
            base
        }
        if (normalizedQuery.isEmpty()) {
            combined
        } else {
            combined.filter {
                it.username.contains(normalizedQuery, ignoreCase = true) ||
                    it.displayName.contains(normalizedQuery, ignoreCase = true)
            }
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("gym_community_section"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. My Profile Card with Accepted Following / Followers counts
        item(key = "my_warrior_profile_card") {
            MyWarriorSquadCard(
                myProfile = myProfile,
                followingCount = acceptedFollowingList.size,
                followersCount = acceptedFollowersList.size,
                onEditClick = { showEditProfileDialog = true },
                onLockVault = onLockVault,
                onSignOut = onSignOut,
                onDeleteAccountClick = {
                    onClearDeleteError()
                    showDeleteAccountDialog = true
                },
                isSuperAdmin = isSuperAdmin,
                onOpenAdminConsole = onOpenAdminConsole
            )
        }

        // 1b. Incoming Follow Requests Banner (Approve / Decline)
        if (pendingIncomingRequests.isNotEmpty()) {
            item(key = "pending_requests_header") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(ApexGold.copy(alpha = 0.08f))
                        .border(1.2.dp, ApexGold.copy(alpha = 0.55f), RoundedCornerShape(16.dp))
                        .padding(12.dp)
                        .testTag("incoming_follow_requests_card"),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "FOLLOW REQUESTS (${pendingIncomingRequests.size})",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.Black,
                                letterSpacing = 0.8.sp
                            ),
                            color = ApexGold
                        )
                        Text(
                            text = "Approve to share goals",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = OnBackgroundMuted
                        )
                    }

                    pendingIncomingRequests.forEach { request ->
                        IncomingFollowRequestRow(
                            request = request,
                            isBusy = request.followerUid in pendingFollowUids,
                            onAccept = {
                                UiCombatSfxPlayer.play(CombatUiSfx.AURA_LOCK_IMPACT)
                                onAcceptFollowRequest(request.followerUid, request.followerUsername)
                            },
                            onDecline = {
                                UiCombatSfxPlayer.play(CombatUiSfx.WARRIOR_WHOOSH_SNAP)
                                onDeclineOrRemoveFollower(request.followerUid, request.followerUsername, true)
                            }
                        )
                    }
                }
            }
        }

        // 2. Search Warriors by Unique @username
        item(key = "gym_squad_search") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = {
                        searchQuery = it
                        if (it.isBlank()) onClearExactSearch()
                    },
                    placeholder = { Text("Search by @username or name...", fontSize = 13.sp) },
                    leadingIcon = {
                        Icon(Icons.Default.Search, contentDescription = null, tint = CyberCyan)
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(
                                onClick = {
                                    searchQuery = ""
                                    onClearExactSearch()
                                }
                            ) {
                                Icon(Icons.Default.Close, contentDescription = "Clear search", tint = OnBackgroundMuted)
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ElectricBlue,
                        unfocusedBorderColor = Color.White.copy(alpha = 0.2f),
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedPlaceholderColor = OnBackgroundMuted,
                        unfocusedPlaceholderColor = OnBackgroundMuted,
                        focusedContainerColor = SurfaceDark,
                        unfocusedContainerColor = SurfaceDark
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("gym_squad_search_input")
                )

                Button(
                    onClick = { onSearchExactUsername(searchQuery) },
                    enabled = searchQuery.trim().length >= 3 && !isSearchingUsername,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue),
                    contentPadding = PaddingValues(horizontal = 14.dp),
                    modifier = Modifier
                        .height(54.dp)
                        .testTag("gym_squad_lookup_button")
                ) {
                    if (isSearchingUsername) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            color = Color.White,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text("FIND", fontWeight = FontWeight.Black, fontSize = 12.sp)
                    }
                }
            }
        }

        // 3. Sub-Tabs: DISCOVER / FOLLOWING / FOLLOWERS
        item(key = "gym_squad_tabs") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(SurfaceDark)
                    .border(1.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(14.dp))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                SquadSubTab.entries.forEach { tab ->
                    val selected = tab == activeSubTab
                    val countSuffix = when (tab) {
                        SquadSubTab.DISCOVER -> " (${discoverFiltered.size})"
                        SquadSubTab.FOLLOWING -> " (${acceptedFollowingList.size})"
                        SquadSubTab.FOLLOWERS -> {
                            val reqTag = if (pendingIncomingRequests.isNotEmpty()) "+${pendingIncomingRequests.size}" else ""
                            " (${acceptedFollowersList.size}$reqTag)"
                        }
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                if (selected) ElectricBlue.copy(alpha = 0.25f) else Color.Transparent
                            )
                            .border(
                                width = if (selected) 1.dp else 0.dp,
                                color = if (selected) ElectricBlue else Color.Transparent,
                                shape = RoundedCornerShape(10.dp)
                            )
                            .clickable { activeSubTab = tab }
                            .padding(vertical = 10.dp)
                            .testTag("gym_squad_tab_${tab.name.lowercase()}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "${tab.label}$countSuffix",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.Black
                            ),
                            color = if (selected) Color.White else OnBackgroundMuted,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        // 4. Active Tab List Content
        when (activeSubTab) {
            SquadSubTab.DISCOVER -> {
                when (communityState) {
                    SocialUiState.Loading -> {
                        item(key = "discover_loading") {
                            LoadingStateRow("Scanning Social Hub members...")
                        }
                    }
                    is SocialUiState.Error -> {
                        item(key = "discover_error") {
                            ErrorStateCard(communityState.message)
                        }
                    }
                    is SocialUiState.Success -> {
                        if (discoverFiltered.isEmpty()) {
                            item(key = "discover_empty") {
                                EmptySquadCard(
                                    title = if (normalizedQuery.isNotEmpty()) {
                                        "No members match @$normalizedQuery"
                                    } else {
                                        "You're the first member here!"
                                    },
                                    subtitle = "Invite gym partners to create their unique @username so you can send follow requests and share progress."
                                )
                            }
                        } else {
                            items(discoverFiltered, key = { it.userId }) { warriorProfile ->
                                val outgoingEdge = followingByUid[warriorProfile.userId]
                                val isAcceptedFollowing = outgoingEdge?.isAccepted == true
                                val isPendingOutgoing = outgoingEdge?.isPending == true
                                val followsMe = warriorProfile.userId in acceptedFollowerUidSet
                                WarriorCommunityRow(
                                    profile = warriorProfile,
                                    isAcceptedFollowing = isAcceptedFollowing,
                                    isPendingRequest = isPendingOutgoing,
                                    isMutual = isAcceptedFollowing && followsMe,
                                    followsYou = followsMe,
                                    isBusy = warriorProfile.userId in pendingFollowUids,
                                    onViewGoalsClick = {
                                        onViewFriendGoals(
                                            FriendGoalsTarget(
                                                userId = warriorProfile.userId,
                                                username = warriorProfile.username,
                                                displayName = warriorProfile.displayName,
                                                warriorId = warriorProfile.favoriteWarriorId
                                            )
                                        )
                                    },
                                    onFollowClick = {
                                        UiCombatSfxPlayer.play(
                                            if (outgoingEdge != null) CombatUiSfx.WARRIOR_WHOOSH_SNAP
                                            else CombatUiSfx.AURA_LOCK_IMPACT
                                        )
                                        onToggleFollow(
                                            warriorProfile,
                                            outgoingEdge != null,
                                            isAcceptedFollowing
                                        )
                                    }
                                )
                            }
                        }
                    }
                }
            }

            SquadSubTab.FOLLOWING -> {
                when (followingState) {
                    SocialUiState.Loading -> {
                        item(key = "following_loading") {
                            LoadingStateRow("Loading people you follow...")
                        }
                    }
                    is SocialUiState.Error -> {
                        item(key = "following_error") {
                            ErrorStateCard(followingState.message)
                        }
                    }
                    is SocialUiState.Success -> {
                        if (acceptedFollowingList.isEmpty() && pendingOutgoingList.isEmpty()) {
                            item(key = "following_empty") {
                                EmptySquadCard(
                                    title = "Not following anyone yet",
                                    subtitle = "Open DISCOVER or search by @username to send a follow request. Once approved, you can view their goals & progress."
                                )
                            }
                        } else {
                            if (acceptedFollowingList.isNotEmpty()) {
                                items(acceptedFollowingList, key = { "acc_${it.id.ifBlank { it.followingUid }}" }) { edge ->
                                    val isMutual = edge.followingUid in acceptedFollowerUidSet
                                    val target = FriendGoalsTarget(
                                        userId = edge.followingUid,
                                        username = edge.followingUsername,
                                        displayName = edge.followingDisplayName,
                                        warriorId = edge.followingWarriorId
                                    )
                                    FollowEdgeRow(
                                        uid = edge.followingUid,
                                        username = edge.followingUsername,
                                        displayName = edge.followingDisplayName,
                                        warriorId = edge.followingWarriorId,
                                        badgeText = if (isMutual) "MUTUAL · APPROVED" else "APPROVED · TAP TO VIEW GOALS",
                                        actionLabel = "UNFOLLOW",
                                        isPrimaryAction = false,
                                        isBusy = edge.followingUid in pendingFollowUids,
                                        onViewGoalsClick = { onViewFriendGoals(target) },
                                        onActionClick = {
                                            UiCombatSfxPlayer.play(CombatUiSfx.WARRIOR_WHOOSH_SNAP)
                                            onUnfollowByUid(edge.followingUid, edge.followingUsername, false)
                                        }
                                    )
                                }
                            }

                            if (pendingOutgoingList.isNotEmpty()) {
                                item(key = "pending_outgoing_header") {
                                    Text(
                                        text = "PENDING REQUESTS (${pendingOutgoingList.size})",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = FontWeight.Black,
                                            letterSpacing = 0.8.sp
                                        ),
                                        color = ApexGold,
                                        modifier = Modifier.padding(top = 6.dp, start = 4.dp)
                                    )
                                }
                                items(pendingOutgoingList, key = { "pend_${it.id.ifBlank { it.followingUid }}" }) { edge ->
                                    FollowEdgeRow(
                                        uid = edge.followingUid,
                                        username = edge.followingUsername,
                                        displayName = edge.followingDisplayName,
                                        warriorId = edge.followingWarriorId,
                                        badgeText = "AWAITING APPROVAL",
                                        actionLabel = "CANCEL",
                                        isPrimaryAction = false,
                                        isBusy = edge.followingUid in pendingFollowUids,
                                        onViewGoalsClick = null,
                                        onActionClick = {
                                            UiCombatSfxPlayer.play(CombatUiSfx.WARRIOR_WHOOSH_SNAP)
                                            onUnfollowByUid(edge.followingUid, edge.followingUsername, true)
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            SquadSubTab.FOLLOWERS -> {
                when (followersState) {
                    SocialUiState.Loading -> {
                        item(key = "followers_loading") {
                            LoadingStateRow("Loading your followers...")
                        }
                    }
                    is SocialUiState.Error -> {
                        item(key = "followers_error") {
                            ErrorStateCard(followersState.message)
                        }
                    }
                    is SocialUiState.Success -> {
                        if (acceptedFollowersList.isEmpty() && pendingIncomingRequests.isEmpty()) {
                            item(key = "followers_empty") {
                                EmptySquadCard(
                                    title = "No followers yet",
                                    subtitle = "Share your handle @${myProfile?.username ?: "username"} with friends. You approve every follow request before they can see your goals."
                                )
                            }
                        } else {
                            if (acceptedFollowersList.isNotEmpty()) {
                                items(acceptedFollowersList, key = { it.id.ifBlank { it.followerUid } }) { edge ->
                                    val outgoing = followingByUid[edge.followerUid]
                                    val isAcceptedBack = outgoing?.isAccepted == true
                                    val isPendingBack = outgoing?.isPending == true
                                    val targetProfile = GymProfile(
                                        id = edge.followerUid,
                                        userId = edge.followerUid,
                                        username = edge.followerUsername,
                                        displayName = edge.followerDisplayName,
                                        favoriteWarriorId = edge.followerWarriorId
                                    )
                                    FollowEdgeRow(
                                        uid = edge.followerUid,
                                        username = edge.followerUsername,
                                        displayName = edge.followerDisplayName,
                                        warriorId = edge.followerWarriorId,
                                        badgeText = when {
                                            isAcceptedBack -> "MUTUAL · CAN VIEW YOUR GOALS"
                                            isPendingBack -> "FOLLOWS YOU · REQUEST SENT"
                                            else -> "APPROVED FOLLOWER"
                                        },
                                        actionLabel = when {
                                            isAcceptedBack -> "FOLLOWING"
                                            isPendingBack -> "REQUESTED"
                                            else -> "REQUEST BACK"
                                        },
                                        isPrimaryAction = outgoing == null,
                                        isBusy = edge.followerUid in pendingFollowUids,
                                        onViewGoalsClick = if (isAcceptedBack) {
                                            {
                                                onViewFriendGoals(
                                                    FriendGoalsTarget(
                                                        userId = edge.followerUid,
                                                        username = edge.followerUsername,
                                                        displayName = edge.followerDisplayName,
                                                        warriorId = edge.followerWarriorId
                                                    )
                                                )
                                            }
                                        } else null,
                                        onSecondaryRemoveClick = {
                                            UiCombatSfxPlayer.play(CombatUiSfx.WARRIOR_WHOOSH_SNAP)
                                            onDeclineOrRemoveFollower(edge.followerUid, edge.followerUsername, false)
                                        },
                                        onActionClick = {
                                            UiCombatSfxPlayer.play(
                                                if (outgoing != null) CombatUiSfx.WARRIOR_WHOOSH_SNAP
                                                else CombatUiSfx.AURA_LOCK_IMPACT
                                            )
                                            onToggleFollow(targetProfile, outgoing != null, isAcceptedBack)
                                        }
                                    )
                                }
                            } else {
                                item(key = "only_pending_hint") {
                                    EmptySquadCard(
                                        title = "Pending requests waiting above",
                                        subtitle = "Accept a request in the card above to let them view your goals & progress."
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        item(key = "community_bottom_spacer") {
            Spacer(modifier = Modifier.height(16.dp))
        }
    }

    if (viewingFriendTarget != null) {
        FriendGoalsProgressDialog(
            target = viewingFriendTarget,
            goalsState = friendGoalsState,
            onDismiss = onCloseFriendGoals
        )
    }

    if (showEditProfileDialog && myProfile != null) {
        EditWarriorProfileDialog(
            profile = myProfile,
            onDismiss = { showEditProfileDialog = false },
            onSave = { name, bio, warriorId, publicProfile ->
                showEditProfileDialog = false
                UiCombatSfxPlayer.play(CombatUiSfx.POWER_FORGE_HIT)
                onUpdateProfile(name, bio, warriorId, publicProfile)
            },
            onRequestDeleteAccount = {
                showEditProfileDialog = false
                onClearDeleteError()
                showDeleteAccountDialog = true
            }
        )
    }

    if (showDeleteAccountDialog) {
        DeleteWarriorAccountDialog(
            username = myProfile?.username ?: "warrior",
            isDeleting = isDeletingAccount,
            errorMessage = deleteAccountError,
            onClearError = onClearDeleteError,
            onDismiss = {
                if (!isDeletingAccount) {
                    onClearDeleteError()
                    showDeleteAccountDialog = false
                }
            },
            onConfirmDelete = { password ->
                onDeleteAccount(password)
            }
        )
    }
}

@Composable
private fun MyWarriorSquadCard(
    myProfile: GymProfile?,
    followingCount: Int,
    followersCount: Int,
    onEditClick: () -> Unit,
    onLockVault: () -> Unit,
    onSignOut: () -> Unit,
    onDeleteAccountClick: () -> Unit,
    isSuperAdmin: Boolean,
    onOpenAdminConsole: () -> Unit
) {
    val avatarOption = remember(myProfile?.favoriteWarriorId) {
        ProfileAvatarPresets.resolve(myProfile?.favoriteWarriorId)
    }

    RgbNeonCard(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 18.dp,
        borderWidth = 1.6.dp,
        accentHint = avatarOption.accentColor
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        listOf(
                            avatarOption.accentColor.copy(alpha = 0.14f),
                            SurfaceDark,
                            ElectricBlue.copy(alpha = 0.10f)
                        )
                    )
                )
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ProfileAvatarBadge(
                    avatarId = myProfile?.favoriteWarriorId,
                    size = 56.dp,
                    contentDescription = myProfile?.displayName ?: "Profile picture",
                    borderWidth = 2.dp
                )

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = myProfile?.displayName ?: "Member",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "@${myProfile?.username ?: "warrior"}",
                        style = MaterialTheme.typography.labelMedium,
                        color = CyberCyan
                    )
                    if (!myProfile?.bio.isNullOrBlank()) {
                        Text(
                            text = myProfile?.bio ?: "",
                            style = MaterialTheme.typography.bodySmall,
                            color = OnBackgroundMuted,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    IconButton(
                        onClick = onEditClick,
                        modifier = Modifier
                            .size(40.dp)
                            .testTag("edit_warrior_profile_button")
                    ) {
                        Icon(Icons.Default.Edit, contentDescription = "Edit profile", tint = CyberCyan)
                    }
                    IconButton(
                        onClick = onLockVault,
                        modifier = Modifier
                            .size(40.dp)
                            .testTag("lock_vault_button")
                    ) {
                        Icon(Icons.Default.Lock, contentDescription = "Lock warrior vault", tint = ApexGold)
                    }
                    IconButton(
                        onClick = onSignOut,
                        modifier = Modifier
                            .size(40.dp)
                            .testTag("sign_out_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = "Sign out", tint = NeonRed)
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                SquadMetricPill(
                    label = "FOLLOWING",
                    value = followingCount.toString(),
                    accent = ElectricBlue
                )
                SquadMetricPill(
                    label = "FOLLOWERS",
                    value = followersCount.toString(),
                    accent = TitanEmerald
                )
                SquadMetricPill(
                    label = "AURA",
                    value = (myProfile?.fitnessScore ?: 100L).toString(),
                    accent = ApexGold
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = if (isSuperAdmin) Arrangement.SpaceBetween else Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (isSuperAdmin) {
                    OutlinedButton(
                        onClick = onOpenAdminConsole,
                        border = androidx.compose.foundation.BorderStroke(1.2.dp, ApexGold.copy(alpha = 0.75f)),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = ApexGold.copy(alpha = 0.14f),
                            contentColor = ApexGold
                        ),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier.testTag("open_super_admin_console_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.AdminPanelSettings,
                            contentDescription = null,
                            tint = ApexGold,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "SUPER ADMIN",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Black
                            ),
                            color = ApexGold
                        )
                    }
                }

                TextButton(
                    onClick = onDeleteAccountClick,
                    modifier = Modifier.testTag("delete_account_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.DeleteForever,
                        contentDescription = null,
                        tint = NeonRed,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "DELETE ACCOUNT",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Black
                        ),
                        color = NeonRed
                    )
                }
            }
        }
    }
}

@Composable
private fun SquadMetricPill(label: String, value: String, accent: Color) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(Color.Black.copy(alpha = 0.35f))
            .border(1.dp, accent.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
            color = accent
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.5.sp),
            color = OnBackgroundMuted
        )
    }
}

@Composable
private fun IncomingFollowRequestRow(
    request: GymFollow,
    isBusy: Boolean,
    onAccept: () -> Unit,
    onDecline: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(SurfaceDark)
            .border(1.dp, Color.White.copy(alpha = 0.10f), RoundedCornerShape(12.dp))
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        ProfileAvatarBadge(
            avatarId = request.followerWarriorId,
            size = 42.dp,
            contentDescription = request.followerDisplayName,
            borderWidth = 1.5.dp
        )

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = request.followerDisplayName,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "@${request.followerUsername}",
                style = MaterialTheme.typography.labelSmall,
                color = CyberCyan
            )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            OutlinedButton(
                onClick = onDecline,
                enabled = !isBusy,
                shape = RoundedCornerShape(10.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, NeonRed.copy(alpha = 0.6f)),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                modifier = Modifier
                    .height(40.dp)
                    .testTag("decline_follow_${request.followerUid}")
            ) {
                Text("DECLINE", color = NeonRed, fontSize = 9.5.sp, fontWeight = FontWeight.Black)
            }

            Button(
                onClick = onAccept,
                enabled = !isBusy,
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = TitanEmerald),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                modifier = Modifier
                    .height(40.dp)
                    .testTag("accept_follow_${request.followerUid}")
            ) {
                if (isBusy) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(14.dp),
                        color = Color.Black,
                        strokeWidth = 2.dp
                    )
                } else {
                    Text("ACCEPT", color = Color.Black, fontSize = 9.5.sp, fontWeight = FontWeight.Black)
                }
            }
        }
    }
}

@Composable
private fun WarriorCommunityRow(
    profile: GymProfile,
    isAcceptedFollowing: Boolean,
    isPendingRequest: Boolean,
    isMutual: Boolean,
    followsYou: Boolean,
    isBusy: Boolean,
    onViewGoalsClick: () -> Unit,
    onFollowClick: () -> Unit
) {
    val avatarOption = remember(profile.favoriteWarriorId) {
        ProfileAvatarPresets.resolve(profile.favoriteWarriorId)
    }

    RgbNeonCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("warrior_profile_card_${profile.username}"),
        cornerRadius = 16.dp,
        borderWidth = 1.2.dp,
        accentHint = avatarOption.accentColor
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(SurfaceDark)
                .then(
                    if (isAcceptedFollowing) Modifier.clickable(onClick = onViewGoalsClick) else Modifier
                )
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ProfileAvatarBadge(
                    avatarId = profile.favoriteWarriorId,
                    size = 50.dp,
                    contentDescription = profile.displayName,
                    borderWidth = 1.8.dp
                )

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = profile.displayName,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Black),
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (isMutual || followsYou) {
                            Text(
                                text = if (isMutual) "MUTUAL" else "FOLLOWS YOU",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.Black
                                ),
                                color = if (isMutual) TitanEmerald else ApexGold,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(
                                        (if (isMutual) TitanEmerald else ApexGold).copy(alpha = 0.16f)
                                    )
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                    Text(
                        text = "@${profile.username}",
                        style = MaterialTheme.typography.labelSmall,
                        color = CyberCyan
                    )
                    if (profile.bio.isNotBlank()) {
                        Text(
                            text = profile.bio,
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.5.sp),
                            color = OnBackgroundMuted,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Bolt,
                            contentDescription = null,
                            tint = ApexGold,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = "SCORE ${profile.fitnessScore}",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                            color = ApexGold
                        )
                    }
                }

                Button(
                    onClick = onFollowClick,
                    enabled = !isBusy,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = when {
                            isAcceptedFollowing -> Color.White.copy(alpha = 0.10f)
                            isPendingRequest -> ApexGold.copy(alpha = 0.18f)
                            else -> ElectricBlue
                        },
                        contentColor = if (isPendingRequest) ApexGold else Color.White
                    ),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    modifier = Modifier
                        .height(44.dp)
                        .testTag("follow_button_${profile.username}")
                ) {
                    if (isBusy) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            color = Color.White,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Icon(
                            imageVector = when {
                                isAcceptedFollowing -> Icons.Default.Check
                                isPendingRequest -> Icons.Default.HourglassTop
                                else -> Icons.Default.PersonAdd
                            },
                            contentDescription = null,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = when {
                                isAcceptedFollowing -> "FOLLOWING"
                                isPendingRequest -> "REQUESTED"
                                else -> "REQUEST"
                            },
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Black
                        )
                    }
                }
            }

            if (isAcceptedFollowing) {
                OutlinedButton(
                    onClick = onViewGoalsClick,
                    shape = RoundedCornerShape(10.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, TitanEmerald.copy(alpha = 0.65f)),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = TitanEmerald.copy(alpha = 0.12f),
                        contentColor = TitanEmerald
                    ),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(42.dp)
                        .testTag("view_goals_${profile.username}")
                ) {
                    Icon(
                        imageVector = Icons.Default.Flag,
                        contentDescription = null,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "VIEW GOALS & PROGRESS",
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Black
                    )
                }
            }
        }
    }
}

@Composable
private fun FollowEdgeRow(
    uid: String,
    username: String,
    displayName: String,
    warriorId: String,
    badgeText: String,
    actionLabel: String,
    isPrimaryAction: Boolean,
    isBusy: Boolean,
    onViewGoalsClick: (() -> Unit)? = null,
    onSecondaryRemoveClick: (() -> Unit)? = null,
    onActionClick: () -> Unit
) {
    val avatarOption = remember(warriorId) {
        ProfileAvatarPresets.resolve(warriorId)
    }

    RgbNeonCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("follow_edge_card_$uid"),
        cornerRadius = 16.dp,
        borderWidth = 1.2.dp,
        accentHint = avatarOption.accentColor
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(SurfaceDark)
                .then(
                    if (onViewGoalsClick != null) Modifier.clickable(onClick = onViewGoalsClick) else Modifier
                )
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ProfileAvatarBadge(
                    avatarId = warriorId,
                    size = 46.dp,
                    contentDescription = displayName,
                    borderWidth = 1.6.dp
                )

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = displayName,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Black),
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "@$username",
                        style = MaterialTheme.typography.labelSmall,
                        color = CyberCyan
                    )
                    Text(
                        text = badgeText,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                        color = if (badgeText.contains("APPROVED") || badgeText.contains("MUTUAL")) TitanEmerald else ApexGold
                    )
                }

                Button(
                    onClick = onActionClick,
                    enabled = !isBusy,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isPrimaryAction) ElectricBlue else Color.White.copy(alpha = 0.12f),
                        contentColor = Color.White
                    ),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    modifier = Modifier.height(42.dp)
                ) {
                    if (isBusy) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(15.dp),
                            color = Color.White,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text(actionLabel, fontSize = 10.sp, fontWeight = FontWeight.Black)
                    }
                }
            }

            if (onViewGoalsClick != null || onSecondaryRemoveClick != null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (onViewGoalsClick != null) {
                        OutlinedButton(
                            onClick = onViewGoalsClick,
                            shape = RoundedCornerShape(10.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, TitanEmerald.copy(alpha = 0.65f)),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = TitanEmerald.copy(alpha = 0.12f),
                                contentColor = TitanEmerald
                            ),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(40.dp)
                                .testTag("following_view_goals_$uid")
                        ) {
                            Icon(Icons.Default.Flag, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(5.dp))
                            Text("VIEW GOALS & PROGRESS", fontSize = 9.5.sp, fontWeight = FontWeight.Black)
                        }
                    }

                    if (onSecondaryRemoveClick != null) {
                        OutlinedButton(
                            onClick = onSecondaryRemoveClick,
                            enabled = !isBusy,
                            shape = RoundedCornerShape(10.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, NeonRed.copy(alpha = 0.45f)),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                            modifier = Modifier.height(40.dp)
                        ) {
                            Text("REMOVE", color = NeonRed, fontSize = 9.5.sp, fontWeight = FontWeight.Black)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LoadingStateRow(message: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 24.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        CircularProgressIndicator(modifier = Modifier.size(20.dp), color = CyberCyan, strokeWidth = 2.dp)
        Spacer(modifier = Modifier.width(10.dp))
        Text(message, style = MaterialTheme.typography.bodySmall, color = OnBackgroundMuted)
    }
}

@Composable
private fun ErrorStateCard(message: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(NeonRed.copy(alpha = 0.14f))
            .border(1.dp, NeonRed.copy(alpha = 0.5f), RoundedCornerShape(14.dp))
            .padding(14.dp)
    ) {
        Text(text = message, style = MaterialTheme.typography.bodySmall, color = Color.White)
    }
}

@Composable
private fun EmptySquadCard(title: String, subtitle: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(SurfaceDark)
            .border(1.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(16.dp))
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            imageVector = Icons.Default.Group,
            contentDescription = null,
            tint = CyberCyan,
            modifier = Modifier.size(30.dp)
        )
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Black),
            color = Color.White
        )
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = OnBackgroundMuted
        )
    }
}

@Composable
private fun EditWarriorProfileDialog(
    profile: GymProfile,
    onDismiss: () -> Unit,
    onSave: (displayName: String, bio: String, warriorId: String, publicProfile: Boolean) -> Unit,
    onRequestDeleteAccount: () -> Unit
) {
    var displayName by remember(profile) { mutableStateOf(profile.displayName) }
    var bio by remember(profile) { mutableStateOf(profile.bio) }
    var avatarId by remember(profile) { mutableStateOf(ProfileAvatarPresets.resolve(profile.favoriteWarriorId).id) }
    var publicProfile by remember(profile) { mutableStateOf(profile.publicProfile) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SurfaceDark,
        title = {
            Text(
                text = "EDIT PROFILE (@${profile.username})",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Black),
                color = Color.White
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = displayName,
                    onValueChange = { displayName = it.take(40) },
                    label = { Text("Display Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = bio,
                    onValueChange = { bio = it.take(180) },
                    label = { Text("Bio") },
                    maxLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Discoverable in Social Hub", color = Color.White, fontSize = 13.sp)
                        Text(
                            "Allow others to find and request to follow you",
                            color = OnBackgroundMuted,
                            fontSize = 11.sp
                        )
                    }
                    Switch(
                        checked = publicProfile,
                        onCheckedChange = { publicProfile = it },
                        colors = SwitchDefaults.colors(checkedThumbColor = TitanEmerald)
                    )
                }
                Text(
                    text = "PROFILE PICTURE",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    color = CyberCyan
                )
                ProfileAvatarPickerRow(
                    selectedAvatarId = avatarId,
                    onSelectAvatar = { avatarId = it },
                    showLabels = true,
                    itemSize = 46.dp
                )
                OutlinedButton(
                    onClick = onRequestDeleteAccount,
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = NeonRed),
                    border = androidx.compose.foundation.BorderStroke(1.dp, NeonRed.copy(alpha = 0.55f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("edit_dialog_delete_account_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.DeleteForever,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("DELETE ACCOUNT", fontWeight = FontWeight.Black, fontSize = 11.sp)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(displayName, bio, avatarId, publicProfile) },
                enabled = displayName.trim().isNotEmpty(),
                colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue)
            ) {
                Text("SAVE", fontWeight = FontWeight.Black)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("CANCEL", color = OnBackgroundMuted)
            }
        }
    )
}

@Composable
private fun DeleteWarriorAccountDialog(
    username: String,
    isDeleting: Boolean,
    errorMessage: String?,
    onClearError: () -> Unit,
    onDismiss: () -> Unit,
    onConfirmDelete: (password: String) -> Unit
) {
    var password by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SurfaceDark,
        icon = {
            Icon(
                imageVector = Icons.Default.DeleteForever,
                contentDescription = null,
                tint = NeonRed,
                modifier = Modifier.size(30.dp)
            )
        },
        title = {
            Text(
                text = "DELETE ACCOUNT?",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                color = NeonRed
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "This permanently deletes @$username, your Gym Squad profile, password vault, and all following/follower connections. Your @$username handle will become available to others.",
                    style = MaterialTheme.typography.bodySmall,
                    color = OnBackgroundMuted
                )

                OutlinedTextField(
                    value = password,
                    onValueChange = {
                        password = it
                        if (errorMessage != null) onClearError()
                    },
                    label = { Text("Enter Warrior Password") },
                    singleLine = true,
                    enabled = !isDeleting,
                    visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                    trailingIcon = {
                        IconButton(onClick = { showPassword = !showPassword }) {
                            Icon(
                                imageVector = if (showPassword) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                contentDescription = if (showPassword) "Hide password" else "Show password",
                                tint = OnBackgroundMuted
                            )
                        }
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = NeonRed,
                        unfocusedBorderColor = Color.White.copy(alpha = 0.25f),
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("delete_account_password_input")
                )

                if (!errorMessage.isNullOrBlank()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(NeonRed.copy(alpha = 0.16f))
                            .border(1.dp, NeonRed.copy(alpha = 0.6f), RoundedCornerShape(10.dp))
                            .padding(10.dp)
                    ) {
                        Text(
                            text = errorMessage,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirmDelete(password) },
                enabled = password.isNotEmpty() && !isDeleting,
                colors = ButtonDefaults.buttonColors(containerColor = NeonRed),
                modifier = Modifier.testTag("confirm_delete_account_button")
            ) {
                if (isDeleting) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        color = Color.White,
                        strokeWidth = 2.dp
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                }
                Text(
                    text = if (isDeleting) "DELETING..." else "DELETE FOREVER",
                    fontWeight = FontWeight.Black
                )
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                enabled = !isDeleting
            ) {
                Text("CANCEL", color = OnBackgroundMuted)
            }
        }
    )
}
