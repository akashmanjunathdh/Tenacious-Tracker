package com.example.ui.screens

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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Edit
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.social.GymProfile
import com.example.social.GymSocialRepository
import com.example.social.SocialUiState
import com.example.ui.components.ProfileAvatarBadge
import com.example.ui.components.ProfileAvatarPickerRow
import com.example.ui.components.ProfileAvatarPresets
import com.example.ui.components.RgbNeonCard
import com.example.ui.theme.ApexGold
import com.example.ui.theme.BackgroundDark
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.NeonRed
import com.example.ui.theme.OnBackgroundMuted
import com.example.ui.theme.SurfaceDark
import com.example.ui.theme.TitanEmerald

/**
 * Full-screen Super Admin Backend Console restricted to the verified developer Google account.
 * All reads, edits, password resets, and deletions are enforced server-side by firestore.rules.
 */
@Composable
fun SuperAdminConsoleDialog(
    currentAdminUid: String,
    adminEmail: String,
    usersState: SocialUiState<List<GymProfile>>,
    isBusy: Boolean,
    errorMessage: String?,
    onClearError: () -> Unit,
    onEditUser: (
        targetUserId: String,
        targetUsername: String,
        displayName: String,
        bio: String,
        warriorId: String,
        fitnessScore: Long,
        publicProfile: Boolean,
        newPassword: String?,
        onDone: () -> Unit
    ) -> Unit,
    onDeleteUser: (target: GymProfile, onDone: () -> Unit) -> Unit,
    onDismiss: () -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var editingUser by remember { mutableStateOf<GymProfile?>(null) }
    var deletingUser by remember { mutableStateOf<GymProfile?>(null) }

    val allUsers = (usersState as? SocialUiState.Success)?.data.orEmpty()
    val publicCount = remember(allUsers) { allUsers.count { it.publicProfile } }
    val privateCount = allUsers.size - publicCount
    val queryNorm = searchQuery.trim().lowercase().removePrefix("@")

    val filteredUsers = remember(allUsers, queryNorm) {
        if (queryNorm.isEmpty()) {
            allUsers
        } else {
            allUsers.filter {
                it.username.contains(queryNorm, ignoreCase = true) ||
                    it.displayName.contains(queryNorm, ignoreCase = true) ||
                    it.userId.contains(queryNorm, ignoreCase = true)
            }
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(BackgroundDark)
                .statusBarsPadding()
                .testTag("super_admin_console")
        ) {
            // Top Super Admin Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.horizontalGradient(
                            listOf(
                                ApexGold.copy(alpha = 0.20f),
                                SurfaceDark,
                                NeonRed.copy(alpha = 0.16f)
                            )
                        )
                    )
                    .border(1.dp, ApexGold.copy(alpha = 0.35f))
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(ApexGold.copy(alpha = 0.18f))
                        .border(1.5.dp, ApexGold, RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.AdminPanelSettings,
                        contentDescription = null,
                        tint = ApexGold,
                        modifier = Modifier.size(24.dp)
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "SUPER ADMIN BACKEND",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Black,
                            letterSpacing = 1.sp
                        ),
                        color = ApexGold
                    )
                    Text(
                        text = adminEmail.ifBlank { GymSocialRepository.BOOTSTRAPPED_SUPER_ADMIN_EMAIL },
                        style = MaterialTheme.typography.labelSmall,
                        color = CyberCyan,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("close_super_admin_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close Super Admin Console",
                        tint = Color.White
                    )
                }
            }

            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Live Directory Stats
                item(key = "admin_stats_row") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        AdminStatTile(
                            label = "TOTAL USERS",
                            value = allUsers.size.toString(),
                            accent = ApexGold,
                            modifier = Modifier.weight(1f)
                        )
                        AdminStatTile(
                            label = "PUBLIC",
                            value = publicCount.toString(),
                            accent = TitanEmerald,
                            modifier = Modifier.weight(1f)
                        )
                        AdminStatTile(
                            label = "HIDDEN",
                            value = privateCount.toString(),
                            accent = ElectricBlue,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // Filter Users Input
                item(key = "admin_search_bar") {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Filter by @username, name, or UID...", fontSize = 13.sp) },
                        leadingIcon = {
                            Icon(Icons.Default.Search, contentDescription = null, tint = ApexGold)
                        },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { searchQuery = "" }) {
                                    Icon(Icons.Default.Close, contentDescription = "Clear filter", tint = OnBackgroundMuted)
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ApexGold,
                            unfocusedBorderColor = Color.White.copy(alpha = 0.22f),
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedContainerColor = SurfaceDark,
                            unfocusedContainerColor = SurfaceDark
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_user_search_input")
                    )
                }

                // Users Directory List
                when (usersState) {
                    SocialUiState.Loading -> {
                        item(key = "admin_loading") {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 32.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(22.dp),
                                    color = ApexGold,
                                    strokeWidth = 2.dp
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text("Loading all database users...", color = OnBackgroundMuted)
                            }
                        }
                    }

                    is SocialUiState.Error -> {
                        item(key = "admin_error") {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(NeonRed.copy(alpha = 0.16f))
                                    .border(1.dp, NeonRed.copy(alpha = 0.6f), RoundedCornerShape(14.dp))
                                    .padding(14.dp)
                            ) {
                                Text(usersState.message, color = Color.White, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }

                    is SocialUiState.Success -> {
                        if (filteredUsers.isEmpty()) {
                            item(key = "admin_empty") {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(SurfaceDark)
                                        .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(14.dp))
                                        .padding(24.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = if (queryNorm.isNotEmpty()) {
                                            "No users matching \"$queryNorm\""
                                        } else {
                                            "No registered users found yet."
                                        },
                                        color = OnBackgroundMuted
                                    )
                                }
                            }
                        } else {
                            items(filteredUsers, key = { it.userId }) { userProfile ->
                                val isSelf = userProfile.userId == currentAdminUid
                                AdminUserRecordCard(
                                    profile = userProfile,
                                    isSelf = isSelf,
                                    onEditClick = {
                                        onClearError()
                                        editingUser = userProfile
                                    },
                                    onDeleteClick = {
                                        onClearError()
                                        deletingUser = userProfile
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    editingUser?.let { target ->
        AdminEditUserDialog(
            profile = target,
            isBusy = isBusy,
            errorMessage = errorMessage,
            onClearError = onClearError,
            onDismiss = {
                if (!isBusy) {
                    onClearError()
                    editingUser = null
                }
            },
            onSave = { displayName, bio, warriorId, fitnessScore, publicProfile, newPassword ->
                onEditUser(
                    target.userId,
                    target.username,
                    displayName,
                    bio,
                    warriorId,
                    fitnessScore,
                    publicProfile,
                    newPassword
                ) {
                    editingUser = null
                }
            }
        )
    }

    deletingUser?.let { target ->
        AdminDeleteUserDialog(
            profile = target,
            isBusy = isBusy,
            errorMessage = errorMessage,
            onClearError = onClearError,
            onDismiss = {
                if (!isBusy) {
                    onClearError()
                    deletingUser = null
                }
            },
            onConfirmDelete = {
                onDeleteUser(target) {
                    deletingUser = null
                }
            }
        )
    }
}

@Composable
private fun AdminStatTile(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(SurfaceDark)
            .border(1.dp, accent.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
            .padding(vertical = 10.dp, horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black),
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
private fun AdminUserRecordCard(
    profile: GymProfile,
    isSelf: Boolean,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    val avatarOption = remember(profile.favoriteWarriorId) {
        ProfileAvatarPresets.resolve(profile.favoriteWarriorId)
    }

    RgbNeonCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("admin_user_card_${profile.username}"),
        cornerRadius = 16.dp,
        borderWidth = 1.2.dp,
        accentHint = if (isSelf) ApexGold else avatarOption.accentColor
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(SurfaceDark)
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ProfileAvatarBadge(
                    avatarId = profile.favoriteWarriorId,
                    size = 48.dp,
                    contentDescription = profile.displayName,
                    borderWidth = 1.8.dp
                )

                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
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
                        if (isSelf) {
                            Text(
                                text = "ADMIN",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.Black
                                ),
                                color = ApexGold,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(ApexGold.copy(alpha = 0.2f))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                        Text(
                            text = if (profile.publicProfile) "PUBLIC" else "HIDDEN",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Black
                            ),
                            color = if (profile.publicProfile) TitanEmerald else ElectricBlue,
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(
                                    (if (profile.publicProfile) TitanEmerald else ElectricBlue).copy(alpha = 0.16f)
                                )
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }

                    Text(
                        text = "@${profile.username} · UID ${profile.userId.take(10)}…",
                        style = MaterialTheme.typography.labelSmall,
                        color = CyberCyan,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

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
                            text = "AURA ${profile.fitnessScore}",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                            color = ApexGold
                        )
                        if (profile.bio.isNotBlank()) {
                            Text(
                                text = " · ${profile.bio}",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                                color = OnBackgroundMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onEditClick,
                    border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.6f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = CyberCyan),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(42.dp)
                        .testTag("admin_edit_user_${profile.username}")
                ) {
                    Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("EDIT USER", fontWeight = FontWeight.Black, fontSize = 11.sp)
                }

                if (!isSelf) {
                    Button(
                        onClick = onDeleteClick,
                        colors = ButtonDefaults.buttonColors(containerColor = NeonRed),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(42.dp)
                            .testTag("admin_delete_user_${profile.username}")
                    ) {
                        Icon(Icons.Default.DeleteForever, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("DELETE USER", fontWeight = FontWeight.Black, fontSize = 11.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminEditUserDialog(
    profile: GymProfile,
    isBusy: Boolean,
    errorMessage: String?,
    onClearError: () -> Unit,
    onDismiss: () -> Unit,
    onSave: (
        displayName: String,
        bio: String,
        warriorId: String,
        fitnessScore: Long,
        publicProfile: Boolean,
        newPassword: String?
    ) -> Unit
) {
    var displayName by remember(profile) { mutableStateOf(profile.displayName) }
    var bio by remember(profile) { mutableStateOf(profile.bio) }
    var scoreText by remember(profile) { mutableStateOf(profile.fitnessScore.toString()) }
    var warriorId by remember(profile) { mutableStateOf(profile.favoriteWarriorId) }
    var publicProfile by remember(profile) { mutableStateOf(profile.publicProfile) }
    var resetPassword by remember(profile) { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }

    val parsedScore = scoreText.toLongOrNull()?.coerceIn(0L, 1_000_000L)

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SurfaceDark,
        title = {
            Column {
                Text(
                    text = "ADMIN EDIT · @${profile.username}",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Black),
                    color = ApexGold
                )
                Text(
                    text = "UID: ${profile.userId}",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                    color = OnBackgroundMuted
                )
            }
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = displayName,
                    onValueChange = {
                        displayName = it.take(40)
                        if (errorMessage != null) onClearError()
                    },
                    label = { Text("Display Name") },
                    singleLine = true,
                    enabled = !isBusy,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_edit_display_name")
                )

                OutlinedTextField(
                    value = bio,
                    onValueChange = {
                        bio = it.take(180)
                        if (errorMessage != null) onClearError()
                    },
                    label = { Text("Gym Bio") },
                    maxLines = 2,
                    enabled = !isBusy,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = scoreText,
                    onValueChange = { raw ->
                        scoreText = raw.filter { it.isDigit() }.take(7)
                        if (errorMessage != null) onClearError()
                    },
                    label = { Text("Fitness Score (0–1,000,000)") },
                    singleLine = true,
                    enabled = !isBusy,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_edit_fitness_score")
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Public in Gym Squad", color = Color.White, fontSize = 13.sp)
                        Text(
                            "Turn off to hide this user from discovery",
                            color = OnBackgroundMuted,
                            fontSize = 11.sp
                        )
                    }
                    Switch(
                        checked = publicProfile,
                        onCheckedChange = { publicProfile = it },
                        enabled = !isBusy,
                        colors = SwitchDefaults.colors(checkedThumbColor = TitanEmerald)
                    )
                }

                Text(
                    text = "PROFILE PICTURE",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    color = CyberCyan
                )
                ProfileAvatarPickerRow(
                    selectedAvatarId = warriorId,
                    onSelectAvatar = { warriorId = it },
                    enabled = !isBusy,
                    showLabels = true,
                    itemSize = 44.dp
                )

                OutlinedTextField(
                    value = resetPassword,
                    onValueChange = {
                        resetPassword = it
                        if (errorMessage != null) onClearError()
                    },
                    label = { Text("Reset Warrior Password (Optional)") },
                    placeholder = { Text("Leave blank to keep current", fontSize = 12.sp) },
                    singleLine = true,
                    enabled = !isBusy,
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
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_reset_password_input")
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
                        Text(errorMessage, color = Color.White, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        displayName,
                        bio,
                        warriorId,
                        parsedScore ?: profile.fitnessScore,
                        publicProfile,
                        resetPassword.takeIf { it.isNotEmpty() }
                    )
                },
                enabled = !isBusy && displayName.trim().isNotEmpty() && parsedScore != null,
                colors = ButtonDefaults.buttonColors(containerColor = ApexGold, contentColor = Color.Black),
                modifier = Modifier.testTag("admin_save_user_button")
            ) {
                if (isBusy) {
                    CircularProgressIndicator(modifier = Modifier.size(16.dp), color = Color.Black, strokeWidth = 2.dp)
                    Spacer(modifier = Modifier.width(6.dp))
                }
                Text("SAVE CHANGES", fontWeight = FontWeight.Black)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !isBusy) {
                Text("CANCEL", color = OnBackgroundMuted)
            }
        }
    )
}

@Composable
private fun AdminDeleteUserDialog(
    profile: GymProfile,
    isBusy: Boolean,
    errorMessage: String?,
    onClearError: () -> Unit,
    onDismiss: () -> Unit,
    onConfirmDelete: () -> Unit
) {
    var typedUsername by remember(profile) { mutableStateOf("") }
    val matchesUsername = typedUsername.trim().lowercase().removePrefix("@") == profile.username.lowercase()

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
                text = "DELETE @${profile.username}?",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                color = NeonRed
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Permanently deletes ${profile.displayName} (@${profile.username}) from the database — removing their profile, password vault, all follows, and releasing @${profile.username}.",
                    style = MaterialTheme.typography.bodySmall,
                    color = OnBackgroundMuted
                )

                OutlinedTextField(
                    value = typedUsername,
                    onValueChange = {
                        typedUsername = it
                        if (errorMessage != null) onClearError()
                    },
                    label = { Text("Type ${profile.username} to confirm") },
                    singleLine = true,
                    enabled = !isBusy,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = NeonRed,
                        unfocusedBorderColor = Color.White.copy(alpha = 0.25f),
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_confirm_delete_username_input")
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
                        Text(errorMessage, color = Color.White, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onConfirmDelete,
                enabled = matchesUsername && !isBusy,
                colors = ButtonDefaults.buttonColors(containerColor = NeonRed),
                modifier = Modifier.testTag("admin_confirm_delete_button")
            ) {
                if (isBusy) {
                    CircularProgressIndicator(modifier = Modifier.size(16.dp), color = Color.White, strokeWidth = 2.dp)
                    Spacer(modifier = Modifier.width(6.dp))
                }
                Text(if (isBusy) "DELETING..." else "DELETE USER", fontWeight = FontWeight.Black)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !isBusy) {
                Text("CANCEL", color = OnBackgroundMuted)
            }
        }
    )
}
