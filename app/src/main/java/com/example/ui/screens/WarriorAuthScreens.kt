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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AlternateEmail
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import com.example.audio.CombatUiSfx
import com.example.audio.UiCombatSfxPlayer
import com.example.social.AccountGateState
import com.example.social.PasswordVaultCrypto
import com.example.social.UsernameCheckStatus
import com.example.social.attemptAutoSignIn
import com.example.social.onGoogleSignInClicked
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
import kotlinx.coroutines.delay

@Composable
fun GoogleSignInScreen(
    onAuthSuccess: () -> Unit,
    embeddedInTab: Boolean = false,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var isLoading by remember { mutableStateOf(false) }
    var isCheckingSilent by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        attemptAutoSignIn(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = {
                isCheckingSilent = false
                onAuthSuccess()
            },
            onUnauthenticated = {
                isCheckingSilent = false
            },
            scope = scope
        )
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color(0xFF0A0610),
                        BackgroundDark,
                        Color(0xFF050B16)
                    )
                )
            )
            .then(if (!embeddedInTab) Modifier.statusBarsPadding() else Modifier)
            .padding(20.dp)
            .testTag("google_sign_in_screen"),
        contentAlignment = Alignment.Center
    ) {
        RgbNeonCard(
            modifier = Modifier.fillMaxWidth(),
            cornerRadius = 24.dp,
            borderWidth = 2.dp,
            accentHint = ElectricBlue
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(SurfaceDark)
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(68.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                listOf(NeonRed.copy(alpha = 0.35f), ElectricBlue.copy(alpha = 0.16f))
                            )
                        )
                        .border(2.dp, NeonRed.copy(alpha = 0.85f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Shield,
                        contentDescription = "Social Hub Sign-In",
                        tint = ApexGold,
                        modifier = Modifier.size(32.dp)
                    )
                }

                Text(
                    text = if (embeddedInTab) "SOCIAL HUB SIGN-IN" else "TENACIOUS TRACKER",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontWeight = FontWeight.Black,
                        fontSize = 20.sp,
                        letterSpacing = 1.4.sp
                    ),
                    color = Color.White,
                    textAlign = TextAlign.Center
                )

                Text(
                    text = "Your habits, meals, dashboard, and gym workouts work 100% offline. Sign in with Google only when you want to use the online Social Hub, approve follow requests, and view friends' goals & progress.",
                    style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 20.sp),
                    color = OnBackgroundMuted,
                    textAlign = TextAlign.Center
                )

                if (errorMessage != null) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(NeonRed.copy(alpha = 0.14f))
                            .border(1.dp, NeonRed.copy(alpha = 0.55f), RoundedCornerShape(12.dp))
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.ErrorOutline,
                            contentDescription = null,
                            tint = NeonRed,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = errorMessage ?: "",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                Button(
                    onClick = {
                        errorMessage = null
                        isLoading = true
                        onGoogleSignInClicked(
                            context = context,
                            credentialManager = credentialManager,
                            onAuthSuccess = {
                                isLoading = false
                                UiCombatSfxPlayer.play(CombatUiSfx.POWER_FORGE_HIT)
                                onAuthSuccess()
                            },
                            onAuthError = { msg ->
                                isLoading = false
                                errorMessage = msg
                            },
                            scope = scope,
                            onAuthCancelled = {
                                isLoading = false
                            }
                        )
                    },
                    enabled = !isLoading && !isCheckingSilent,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ElectricBlue,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("google_sign_in_button")
                ) {
                    if (isLoading || isCheckingSilent) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(22.dp),
                            color = Color.White,
                            strokeWidth = 2.5.dp
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = if (isCheckingSilent) "CHECKING SESSION..." else "SIGNING IN...",
                            fontWeight = FontWeight.Black,
                            letterSpacing = 1.sp
                        )
                    } else {
                        Text(
                            text = "SIGN IN WITH GOOGLE",
                            fontWeight = FontWeight.Black,
                            letterSpacing = 1.2.sp
                        )
                    }
                }

                Text(
                    text = "Powered by free-tier Cloud Firestore · Zero-trust private credentials",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    color = CyberCyan.copy(alpha = 0.85f),
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
fun WarriorCredentialsGateScreen(
    gateState: AccountGateState,
    isBusy: Boolean,
    errorMessage: String?,
    usernameCheckStatus: UsernameCheckStatus,
    initialFitnessScore: Long,
    onCheckUsername: (String) -> Unit,
    onRegister: (
        username: String,
        password: String,
        confirmPassword: String,
        displayName: String,
        bio: String,
        favoriteWarriorId: String,
        fitnessScore: Long
    ) -> Unit,
    onUnlock: (username: String, password: String) -> Unit,
    onResetPassword: (newPassword: String, confirmPassword: String) -> Unit,
    onRetryBootstrap: () -> Unit,
    onClearError: () -> Unit,
    onSignOut: () -> Unit,
    embeddedInTab: Boolean = false,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(BackgroundDark)
            .then(if (!embeddedInTab) Modifier.statusBarsPadding() else Modifier)
            .padding(18.dp),
        contentAlignment = Alignment.Center
    ) {
        when (gateState) {
            AccountGateState.Loading -> {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    CircularProgressIndicator(color = ElectricBlue)
                    Text(
                        text = "LOADING WARRIOR VAULT...",
                        style = MaterialTheme.typography.labelMedium,
                        color = CyberCyan
                    )
                }
            }

            is AccountGateState.Error -> {
                RgbNeonCard(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 20.dp,
                    accentHint = NeonRed
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(SurfaceDark)
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.ErrorOutline,
                            contentDescription = null,
                            tint = NeonRed,
                            modifier = Modifier.size(34.dp)
                        )
                        Text(
                            text = "DATABASE CONNECTION ISSUE",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                            color = Color.White
                        )
                        Text(
                            text = gateState.message,
                            style = MaterialTheme.typography.bodySmall,
                            color = OnBackgroundMuted,
                            textAlign = TextAlign.Center
                        )
                        Button(
                            onClick = onRetryBootstrap,
                            colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("retry_bootstrap_button")
                        ) {
                            Text("RETRY CONNECTION", fontWeight = FontWeight.Bold)
                        }
                        TextButton(onClick = onSignOut) {
                            Text("SIGN OUT", color = NeonRed)
                        }
                    }
                }
            }

            is AccountGateState.NeedsRegistration -> {
                WarriorRegistrationCard(
                    suggestedDisplayName = gateState.suggestedDisplayName,
                    isBusy = isBusy,
                    errorMessage = errorMessage,
                    usernameCheckStatus = usernameCheckStatus,
                    initialFitnessScore = initialFitnessScore,
                    onCheckUsername = onCheckUsername,
                    onRegister = onRegister,
                    onClearError = onClearError,
                    onSignOut = onSignOut
                )
            }

            is AccountGateState.NeedsUnlock -> {
                WarriorVaultUnlockCard(
                    expectedUsername = gateState.expectedUsername,
                    displayName = gateState.profile.displayName,
                    warriorId = gateState.profile.favoriteWarriorId,
                    isBusy = isBusy,
                    errorMessage = errorMessage,
                    onUnlock = onUnlock,
                    onResetPassword = onResetPassword,
                    onClearError = onClearError,
                    onSignOut = onSignOut
                )
            }

            is AccountGateState.Unlocked -> Unit
        }
    }
}

@Composable
private fun WarriorRegistrationCard(
    suggestedDisplayName: String,
    isBusy: Boolean,
    errorMessage: String?,
    usernameCheckStatus: UsernameCheckStatus,
    initialFitnessScore: Long,
    onCheckUsername: (String) -> Unit,
    onRegister: (String, String, String, String, String, String, Long) -> Unit,
    onClearError: () -> Unit,
    onSignOut: () -> Unit
) {
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var displayName by remember { mutableStateOf(suggestedDisplayName) }
    var bio by remember { mutableStateOf("Forging discipline every day.") }
    var selectedAvatarId by remember { mutableStateOf(ProfileAvatarPresets.DEFAULT_ID) }
    var showPassword by remember { mutableStateOf(false) }

    // Auto-check username availability after brief debounce
    LaunchedEffect(username) {
        val cleaned = PasswordVaultCrypto.normalizeUsername(username)
        if (cleaned.length >= 3) {
            delay(380L)
            onCheckUsername(cleaned)
        } else {
            onCheckUsername("")
        }
    }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = ElectricBlue,
        unfocusedBorderColor = Color.White.copy(alpha = 0.22f),
        focusedTextColor = Color.White,
        unfocusedTextColor = Color.White,
        focusedLabelColor = CyberCyan,
        unfocusedLabelColor = OnBackgroundMuted,
        cursorColor = CyberCyan
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.Center
    ) {
        RgbNeonCard(
            modifier = Modifier.fillMaxWidth(),
            cornerRadius = 22.dp,
            borderWidth = 1.8.dp,
            accentHint = ElectricBlue
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(SurfaceDark)
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.FitnessCenter,
                        contentDescription = null,
                        tint = ApexGold,
                        modifier = Modifier.size(22.dp)
                    )
                    Text(
                        text = "CREATE WARRIOR CREDENTIALS",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Black,
                            letterSpacing = 1.sp
                        ),
                        color = Color.White
                    )
                }

                Text(
                    text = "Claim your unique @username and password to lock your account and connect with others in the Gym Squad.",
                    style = MaterialTheme.typography.bodySmall,
                    color = OnBackgroundMuted
                )

                // Unique Username Field
                OutlinedTextField(
                    value = username,
                    onValueChange = {
                        onClearError()
                        username = it.lowercase().filter { ch -> ch in 'a'..'z' || ch in '0'..'9' || ch == '_' }.take(20)
                    },
                    label = { Text("Unique Username (3–20 chars)") },
                    leadingIcon = {
                        Icon(Icons.Default.AlternateEmail, contentDescription = null, tint = CyberCyan)
                    },
                    trailingIcon = {
                        when (usernameCheckStatus) {
                            UsernameCheckStatus.CHECKING -> CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                color = CyberCyan,
                                strokeWidth = 2.dp
                            )
                            UsernameCheckStatus.AVAILABLE -> Icon(
                                Icons.Default.CheckCircle,
                                contentDescription = "Username available",
                                tint = TitanEmerald
                            )
                            UsernameCheckStatus.TAKEN, UsernameCheckStatus.INVALID -> Icon(
                                Icons.Default.ErrorOutline,
                                contentDescription = "Username unavailable",
                                tint = NeonRed
                            )
                            UsernameCheckStatus.IDLE -> Unit
                        }
                    },
                    supportingText = {
                        val (text, color) = when (usernameCheckStatus) {
                            UsernameCheckStatus.AVAILABLE -> "@$username is available!" to TitanEmerald
                            UsernameCheckStatus.TAKEN -> "@$username is already taken. Try another." to NeonRed
                            UsernameCheckStatus.INVALID -> "Use lowercase letters, numbers, or underscores." to NeonRed
                            UsernameCheckStatus.CHECKING -> "Checking availability..." to CyberCyan
                            UsernameCheckStatus.IDLE -> "Example: titan_01 (permanent unique handle)" to OnBackgroundMuted
                        }
                        Text(text, color = color, fontSize = 11.sp)
                    },
                    singleLine = true,
                    colors = fieldColors,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("register_username_input")
                )

                // Password Field
                OutlinedTextField(
                    value = password,
                    onValueChange = {
                        onClearError()
                        password = it.take(64)
                    },
                    label = { Text("Account Password (min 6 chars)") },
                    leadingIcon = {
                        Icon(Icons.Default.Lock, contentDescription = null, tint = ElectricBlue)
                    },
                    trailingIcon = {
                        IconButton(onClick = { showPassword = !showPassword }) {
                            Icon(
                                imageVector = if (showPassword) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                contentDescription = "Toggle password visibility",
                                tint = OnBackgroundMuted
                            )
                        }
                    },
                    visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    singleLine = true,
                    colors = fieldColors,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("register_password_input")
                )

                // Confirm Password Field
                OutlinedTextField(
                    value = confirmPassword,
                    onValueChange = {
                        onClearError()
                        confirmPassword = it.take(64)
                    },
                    label = { Text("Confirm Password") },
                    leadingIcon = {
                        Icon(Icons.Default.Lock, contentDescription = null, tint = ElectricBlue)
                    },
                    visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    singleLine = true,
                    colors = fieldColors,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("register_confirm_password_input")
                )

                // Display Name
                OutlinedTextField(
                    value = displayName,
                    onValueChange = {
                        onClearError()
                        displayName = it.take(40)
                    },
                    label = { Text("Warrior Display Name") },
                    leadingIcon = {
                        Icon(Icons.Default.Person, contentDescription = null, tint = ApexGold)
                    },
                    singleLine = true,
                    colors = fieldColors,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("register_display_name_input")
                )

                // Bio
                OutlinedTextField(
                    value = bio,
                    onValueChange = { bio = it.take(180) },
                    label = { Text("Gym Motto / Bio") },
                    maxLines = 2,
                    colors = fieldColors,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("register_bio_input")
                )

                // Built-in Profile Picture Picker
                Text(
                    text = "CHOOSE PROFILE PICTURE",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    color = CyberCyan
                )
                ProfileAvatarPickerRow(
                    selectedAvatarId = selectedAvatarId,
                    onSelectAvatar = { selectedAvatarId = it },
                    enabled = !isBusy,
                    showLabels = true,
                    itemSize = 52.dp
                )

                if (errorMessage != null) {
                    Text(
                        text = errorMessage,
                        style = MaterialTheme.typography.bodySmall,
                        color = NeonRed,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Button(
                    onClick = {
                        UiCombatSfxPlayer.play(CombatUiSfx.POWER_FORGE_HIT)
                        onRegister(
                            username,
                            password,
                            confirmPassword,
                            displayName,
                            bio,
                            selectedAvatarId,
                            initialFitnessScore
                        )
                    },
                    enabled = !isBusy && usernameCheckStatus != UsernameCheckStatus.TAKEN,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ElectricBlue,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("create_warrior_account_button")
                ) {
                    if (isBusy) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = Color.White,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text(
                            text = "FORGE WARRIOR ACCOUNT",
                            fontWeight = FontWeight.Black,
                            letterSpacing = 1.sp
                        )
                    }
                }

                TextButton(
                    onClick = onSignOut,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                ) {
                    Text("Switch Google Account", color = OnBackgroundMuted)
                }
            }
        }
    }
}

@Composable
private fun WarriorVaultUnlockCard(
    expectedUsername: String,
    displayName: String,
    warriorId: String,
    isBusy: Boolean,
    errorMessage: String?,
    onUnlock: (String, String) -> Unit,
    onResetPassword: (String, String) -> Unit,
    onClearError: () -> Unit,
    onSignOut: () -> Unit
) {
    var username by remember(expectedUsername) { mutableStateOf(expectedUsername) }
    var password by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }
    var showResetMode by remember { mutableStateOf(false) }
    var newPassword by remember { mutableStateOf("") }
    var confirmNewPassword by remember { mutableStateOf("") }

    val avatarOption = remember(warriorId) {
        ProfileAvatarPresets.resolve(warriorId)
    }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = ElectricBlue,
        unfocusedBorderColor = Color.White.copy(alpha = 0.22f),
        focusedTextColor = Color.White,
        unfocusedTextColor = Color.White,
        focusedLabelColor = CyberCyan,
        unfocusedLabelColor = OnBackgroundMuted,
        cursorColor = CyberCyan
    )

    RgbNeonCard(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 22.dp,
        borderWidth = 2.dp,
        accentHint = avatarOption.accentColor
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(SurfaceDark)
                .padding(22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ProfileAvatarBadge(
                avatarId = warriorId,
                size = 72.dp,
                contentDescription = displayName,
                borderWidth = 2.dp
            )

            Text(
                text = if (showResetMode) "RESET VAULT PASSWORD" else "WARRIOR LOGIN",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Black,
                    letterSpacing = 1.2.sp
                ),
                color = Color.White
            )

            Text(
                text = "Welcome back, $displayName (@$expectedUsername)",
                style = MaterialTheme.typography.bodySmall,
                color = CyberCyan
            )

            if (!showResetMode) {
                OutlinedTextField(
                    value = username,
                    onValueChange = {
                        onClearError()
                        username = it.lowercase().filter { ch -> ch in 'a'..'z' || ch in '0'..'9' || ch == '_' }.take(20)
                    },
                    label = { Text("Unique Username") },
                    leadingIcon = {
                        Icon(Icons.Default.AlternateEmail, contentDescription = null, tint = CyberCyan)
                    },
                    singleLine = true,
                    colors = fieldColors,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("vault_username_input")
                )

                OutlinedTextField(
                    value = password,
                    onValueChange = {
                        onClearError()
                        password = it.take(64)
                    },
                    label = { Text("Password") },
                    leadingIcon = {
                        Icon(Icons.Default.Lock, contentDescription = null, tint = ElectricBlue)
                    },
                    trailingIcon = {
                        IconButton(onClick = { showPassword = !showPassword }) {
                            Icon(
                                imageVector = if (showPassword) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                contentDescription = "Toggle password visibility",
                                tint = OnBackgroundMuted
                            )
                        }
                    },
                    visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    singleLine = true,
                    colors = fieldColors,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("vault_password_input")
                )

                if (errorMessage != null) {
                    Text(
                        text = errorMessage,
                        style = MaterialTheme.typography.bodySmall,
                        color = NeonRed,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Button(
                    onClick = {
                        UiCombatSfxPlayer.play(CombatUiSfx.AURA_LOCK_IMPACT)
                        onUnlock(username, password)
                    },
                    enabled = !isBusy,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("unlock_vault_button")
                ) {
                    if (isBusy) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = Color.White,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Icon(Icons.Default.LockOpen, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("LOGIN & UNLOCK", fontWeight = FontWeight.Black, letterSpacing = 1.sp)
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    TextButton(
                        onClick = {
                            onClearError()
                            showResetMode = true
                        }
                    ) {
                        Text("Reset Password", color = CyberCyan, fontSize = 12.sp)
                    }
                    TextButton(onClick = onSignOut) {
                        Text("Sign Out", color = NeonRed, fontSize = 12.sp)
                    }
                }
            } else {
                OutlinedTextField(
                    value = newPassword,
                    onValueChange = {
                        onClearError()
                        newPassword = it.take(64)
                    },
                    label = { Text("New Password (min 6 chars)") },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    singleLine = true,
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = confirmNewPassword,
                    onValueChange = {
                        onClearError()
                        confirmNewPassword = it.take(64)
                    },
                    label = { Text("Confirm New Password") },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    singleLine = true,
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )

                if (errorMessage != null) {
                    Text(
                        text = errorMessage,
                        style = MaterialTheme.typography.bodySmall,
                        color = NeonRed,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Button(
                    onClick = { onResetPassword(newPassword, confirmNewPassword) },
                    enabled = !isBusy,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = TitanEmerald),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                ) {
                    Text("SAVE NEW PASSWORD", fontWeight = FontWeight.Black, color = Color.Black)
                }

                OutlinedButton(
                    onClick = {
                        onClearError()
                        showResetMode = false
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Back to Login", color = Color.White)
                }
            }
        }
    }
}
