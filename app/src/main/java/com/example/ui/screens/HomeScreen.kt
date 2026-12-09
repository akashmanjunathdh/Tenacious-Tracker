package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MonitorWeight
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ai.DbzCharacter
import com.example.ai.QuoteUiState
import com.example.ai.VoicePlaybackState
import com.example.audio.EnergyAttack
import com.example.ui.GoalWithProgress
import com.example.ui.components.LiveOozaruAvatar
import com.example.ui.components.MountainLogo
import com.example.ui.components.PriorityBadge
import com.example.ui.components.RgbNeonCard
import com.example.ui.components.VoiceWaveformBars
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.HabitColors
import com.example.ui.theme.NeonRed
import com.example.ui.theme.OnBackgroundMuted
import com.example.ui.theme.SaiyanGold
import com.example.ui.theme.SurfaceDark
import com.example.ui.theme.SurfaceLighter
import com.example.ui.theme.UltraViolet
import com.example.ui.theme.VegetaRoyalBlue
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun HomeScreen(
    goalsWithProgress: List<GoalWithProgress>,
    activeCharacter: DbzCharacter,
    quoteState: QuoteUiState,
    voiceState: VoicePlaybackState,
    activeEnergyAttack: EnergyAttack?,
    isAttackUnleashing: Boolean,
    onCycleCharacter: () -> Unit,
    onRefreshQuote: () -> Unit,
    onSpeakQuote: () -> Unit,
    onToggleDay: (Long, Int, Boolean) -> Unit,
    onLogWeight: (Long, Float) -> Unit,
    onTriggerEnergyAttack: () -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("home_screen"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // Brand Header with Mountain Logo + Cycling Energy Attack Trigger
        item(key = "home_header", contentType = "header") {
            HeaderSection(
                activeEnergyAttack = activeEnergyAttack,
                isAttackUnleashing = isAttackUnleashing,
                onTriggerEnergyAttack = onTriggerEnergyAttack
            )
        }

        // AI-Generated DBZ Character Quote Card with Oozaru Great Ape Character Switcher
        item(key = "home_quote", contentType = "quote") {
            VegetaQuoteCard(
                activeCharacter = activeCharacter,
                quoteState = quoteState,
                voiceState = voiceState,
                onTapOozaruLogo = onCycleCharacter,
                onTapSpeak = onSpeakQuote,
                onRefresh = onRefreshQuote
            )
        }

        // Active Trackers Header Row
        item(key = "home_section_title", contentType = "section_title") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "ACTIVE TRACKERS",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(CyberCyan.copy(alpha = 0.16f))
                        .border(1.dp, CyberCyan.copy(alpha = 0.5f), RoundedCornerShape(10.dp))
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "${goalsWithProgress.size}",
                        style = MaterialTheme.typography.labelSmall,
                        color = CyberCyan
                    )
                }
            }
        }

        // Goals & Habits List
        if (goalsWithProgress.isEmpty()) {
            item(key = "home_empty", contentType = "empty") {
                HomeEmptyStateCard()
            }
        } else {
            items(
                items = goalsWithProgress,
                key = { it.goal.id },
                contentType = {
                    when {
                        it.goal.isWeightTracker -> "weight_card"
                        it.goal.isSingular -> "singular_card"
                        else -> "habit_card"
                    }
                }
            ) { goalWithProgress ->
                GoalCard(
                    goalWithProgress = goalWithProgress,
                    onToggleDay = { dayIndex, isChecked ->
                        onToggleDay(goalWithProgress.goal.id, dayIndex, isChecked)
                    },
                    onLogWeight = { weight ->
                        onLogWeight(goalWithProgress.goal.id, weight)
                    }
                )
            }
        }

        item(key = "home_bottom_spacer", contentType = "spacer") { Spacer(modifier = Modifier.height(12.dp)) }
    }
}

@Composable
fun HeaderSection(
    activeEnergyAttack: EnergyAttack?,
    isAttackUnleashing: Boolean,
    onTriggerEnergyAttack: () -> Unit
) {
    val isCharging = activeEnergyAttack != null
    val activeGlow = activeEnergyAttack?.primaryGlow ?: Color(0xFFFF1E38)

    val pulseScale by animateFloatAsState(
        targetValue = when {
            isAttackUnleashing -> 1.18f
            isCharging -> 1.10f
            else -> 1.0f
        },
        animationSpec = spring(dampingRatio = 0.45f),
        label = "thunder_pulse_scale"
    )
    val boltTint by animateColorAsState(
        targetValue = activeGlow,
        label = "thunder_bolt_tint"
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.weight(1f)
        ) {
            MountainLogo(
                modifier = Modifier.size(48.dp),
                accentColor = if (isCharging) activeGlow else CyberCyan
            )
            Column {
                Text(
                    text = "TENACIOUS TRACKER",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.2.sp
                    ),
                    color = Color.White
                )
                Text(
                    text = activeEnergyAttack?.let {
                        if (isAttackUnleashing) "${it.displayName}!!" else "CHARGING ${it.displayName}..."
                    } ?: "NO LIMITS",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                    color = if (isCharging) activeGlow else CyberCyan
                )
            }
        }

        // Top-right Thunder Logo: Cycles through unique DBZ energy attack charge sounds
        IconButton(
            onClick = onTriggerEnergyAttack,
            modifier = Modifier
                .scale(pulseScale)
                .size(48.dp)
                .clip(CircleShape)
                .background(
                    if (isCharging) activeGlow.copy(alpha = 0.24f)
                    else Color(0xFFFF1E38).copy(alpha = 0.16f)
                )
                .border(
                    width = if (isCharging) 1.8.dp else 1.dp,
                    color = if (isCharging) activeGlow else Color(0xFFFF1E38).copy(alpha = 0.6f),
                    shape = CircleShape
                )
                .testTag("replay_intro_button")
        ) {
            Icon(
                imageVector = Icons.Default.Bolt,
                contentDescription = stringResource(R.string.cd_replay_intro),
                tint = boltTint,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

@Composable
fun VegetaQuoteCard(
    activeCharacter: DbzCharacter,
    quoteState: QuoteUiState,
    voiceState: VoicePlaybackState,
    onTapOozaruLogo: () -> Unit,
    onTapSpeak: () -> Unit,
    onRefresh: () -> Unit
) {
    val isSpeaking = voiceState is VoicePlaybackState.Playing
    val isSynthesizing = voiceState is VoicePlaybackState.Synthesizing
    val isReadyForReload = quoteState is QuoteUiState.ReadyForReload
    val hasSpeakableQuote = quoteState is QuoteUiState.Success || quoteState is QuoteUiState.Streaming

    RgbNeonCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("vegeta_quote_card"),
        cornerRadius = 18.dp,
        borderWidth = if (isSpeaking) 2.4.dp else 1.8.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            Color(0xFFFF1E38).copy(alpha = 0.14f),
                            SurfaceDark,
                            VegetaRoyalBlue.copy(alpha = 0.18f)
                        )
                    )
                )
                .clickable(enabled = hasSpeakableQuote) { onTapSpeak() }
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Top Header Row: Live Oozaru Great Ape Logo (power-up aura + red glowing ON/OFF eyes) + Active Speaker + Reload
            val reloadGlow by animateColorAsState(
                targetValue = if (isReadyForReload) activeCharacter.primaryGlow else CyberCyan,
                label = "reload_icon_glow"
            )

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
                    // Live Oozaru Great Saiyan Ape Logo — blazing DBZ power-up aura & red glowing ON/OFF eyes
                    LiveOozaruAvatar(
                        primaryGlow = activeCharacter.primaryGlow,
                        secondaryGlow = activeCharacter.secondaryGlow,
                        isSpeaking = isSpeaking,
                        isReadyForReload = isReadyForReload,
                        onClick = onTapOozaruLogo
                    )

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "OOZARU",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFFFF1E38)
                        )
                        Text(
                            text = when (voiceState) {
                                is VoicePlaybackState.Synthesizing -> "${activeCharacter.displayName} · Preparing voice..."
                                is VoicePlaybackState.Playing -> "${activeCharacter.displayName} · Speaking..."
                                is VoicePlaybackState.Error -> voiceState.message
                                VoicePlaybackState.Idle -> activeCharacter.displayName
                            },
                            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp, fontWeight = FontWeight.SemiBold),
                            color = when (voiceState) {
                                is VoicePlaybackState.Error -> MaterialTheme.colorScheme.error
                                is VoicePlaybackState.Playing -> activeCharacter.primaryGlow
                                else -> activeCharacter.primaryGlow
                            }
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    if (isSpeaking) {
                        VoiceWaveformBars(isActive = true)
                        Spacer(modifier = Modifier.width(4.dp))
                    } else if (isSynthesizing) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = activeCharacter.primaryGlow
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                    }

                    IconButton(
                        onClick = onRefresh,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(
                                if (isReadyForReload) activeCharacter.primaryGlow.copy(alpha = 0.22f)
                                else Color.Transparent
                            )
                            .border(
                                width = if (isReadyForReload) 1.4.dp else 0.dp,
                                color = if (isReadyForReload) activeCharacter.primaryGlow else Color.Transparent,
                                shape = CircleShape
                            )
                            .testTag("refresh_quote_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = stringResource(R.string.cd_refresh_quote),
                            tint = reloadGlow,
                            modifier = Modifier.size(21.dp)
                        )
                    }
                }
            }

            // Quote Content Area
            when (quoteState) {
                is QuoteUiState.ReadyForReload -> {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .width(3.5.dp)
                                .height(34.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(
                                    Brush.verticalGradient(
                                        listOf(activeCharacter.primaryGlow, activeCharacter.secondaryGlow)
                                    )
                                )
                        )
                        Text(
                            text = "${quoteState.characterName} selected — press reload for quote",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontStyle = FontStyle.Italic,
                                fontWeight = FontWeight.Medium
                            ),
                            color = OnBackgroundMuted
                        )
                    }
                }

                is QuoteUiState.Idle, is QuoteUiState.Loading -> {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.padding(vertical = 6.dp)
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = activeCharacter.primaryGlow
                        )
                        Text(
                            text = "Summoning ${activeCharacter.displayName}...",
                            style = MaterialTheme.typography.bodyMedium.copy(fontStyle = FontStyle.Italic),
                            color = OnBackgroundMuted
                        )
                    }
                }

                is QuoteUiState.Streaming -> {
                    QuoteTextBlock(quote = quoteState.quote, isSpeaking = isSpeaking)
                }

                is QuoteUiState.Success -> {
                    QuoteTextBlock(quote = quoteState.quote, isSpeaking = isSpeaking)
                }

                is QuoteUiState.Error -> {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = quoteState.message,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.error
                        )
                        TextButton(
                            onClick = onRefresh,
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                        ) {
                            Text("Retry AI Quote", color = CyberCyan)
                        }
                    }
                }
            }

            // Active stop pill only while voice is actively playing (never shows tap-to-play hint)
            if (isSpeaking) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0xFFFF1E38).copy(alpha = 0.22f))
                            .border(
                                width = 1.dp,
                                color = Color(0xFFFF1E38),
                                shape = RoundedCornerShape(10.dp)
                            )
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Stop,
                                contentDescription = null,
                                tint = Color(0xFFFF1E38),
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "STOP",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                color = Color(0xFFFF1E38)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun QuoteTextBlock(
    quote: String,
    isSpeaking: Boolean
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .width(3.5.dp)
                .height(48.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(
                    Brush.verticalGradient(
                        if (isSpeaking) listOf(Color(0xFFFF1E38), CyberCyan)
                        else listOf(CyberCyan, Color(0xFFFF1E38))
                    )
                )
        )
        Text(
            text = "“$quote”",
            style = MaterialTheme.typography.bodyLarge.copy(
                fontWeight = FontWeight.SemiBold,
                fontStyle = FontStyle.Italic,
                lineHeight = 23.sp
            ),
            color = Color.White,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
fun HomeEmptyStateCard() {
    RgbNeonCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("empty_state_card"),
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
                imageVector = Icons.Default.Bolt,
                contentDescription = null,
                tint = Color(0xFFFF1E38),
                modifier = Modifier.size(44.dp)
            )
            Text(
                text = "NO ACTIVE TRACKERS YET",
                style = MaterialTheme.typography.titleMedium,
                color = Color.White,
                textAlign = TextAlign.Center
            )
            Text(
                text = "Open the Create tab in the navigation bar below to forge a daily habit or singular milestone.",
                style = MaterialTheme.typography.bodyMedium,
                color = OnBackgroundMuted,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun GoalCard(
    goalWithProgress: GoalWithProgress,
    onToggleDay: (Int, Boolean) -> Unit,
    onLogWeight: (Float) -> Unit
) {
    val goal = goalWithProgress.goal
    val accentColor = HabitColors.getOrElse(goal.colorIndex) { HabitColors[0] }

    RgbNeonCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("goal_card_${goal.id}"),
        cornerRadius = 18.dp,
        borderWidth = 1.7.dp,
        accentHint = accentColor
    ) {
        if (goal.isWeightTracker) {
            WeightTrackerCardContent(
                goalWithProgress = goalWithProgress,
                accentColor = accentColor,
                onLogWeight = onLogWeight
            )
        } else if (goal.isSingular) {
            val isCompleted = goalWithProgress.completedDays.contains(0)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onToggleDay(0, !isCompleted) }
                    .padding(18.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        PriorityBadge(priority = goal.priority)
                        Text(
                            text = if (isCompleted) "MILESTONE CONQUERED" else "SINGULAR MISSION",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                            color = if (isCompleted) accentColor else OnBackgroundMuted
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = goal.name,
                        style = MaterialTheme.typography.titleLarge.copy(
                            textDecoration = if (isCompleted) TextDecoration.LineThrough else null
                        ),
                        color = if (isCompleted) OnBackgroundMuted else Color.White
                    )
                }

                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (isCompleted) accentColor else MaterialTheme.colorScheme.surfaceVariant)
                        .border(
                            width = if (isCompleted) 0.dp else 1.5.dp,
                            color = if (isCompleted) Color.Transparent else accentColor.copy(alpha = 0.65f),
                            shape = RoundedCornerShape(12.dp)
                        )
                        .clickable { onToggleDay(0, !isCompleted) },
                    contentAlignment = Alignment.Center
                ) {
                    if (isCompleted) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = "Completed",
                            tint = Color.Black,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Card Title Row with Priority Badge
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = goal.name,
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        PriorityBadge(priority = goal.priority)
                    }
                    val dateRangeSubtitle = remember(goal.startDate, goal.endDate, goalWithProgress.totalDays) {
                        "${formatDateLabel(goal.startDate)} — ${formatDateLabel(goal.endDate)} (${goalWithProgress.totalDays} Days)"
                    }
                    Text(
                        text = dateRangeSubtitle,
                        style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                        color = OnBackgroundMuted
                    )
                }

                // Linear Progress Bar
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${goalWithProgress.completedDays.size} / ${goalWithProgress.totalDays} days conquered",
                            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                            color = OnBackgroundMuted
                        )
                        Text(
                            text = "${(goalWithProgress.progressPercentage * 100).toInt()}%",
                            style = MaterialTheme.typography.labelLarge,
                            color = accentColor
                        )
                    }
                    LinearProgressIndicator(
                        progress = { goalWithProgress.progressPercentage },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(7.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = accentColor,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                }

                // Horizontal Scrollable Checkboxes Row (Date Lock vs Flexible per habit)
                val today = LocalDate.now()
                val isDateLocked = goal.lockToCurrentDate
                val parsedStart = remember(goal.startDate) {
                    try {
                        LocalDate.parse(goal.startDate)
                    } catch (_: Exception) {
                        null
                    }
                }
                val todayIndex = remember(parsedStart, goalWithProgress.totalDays, today) {
                    if (parsedStart != null) {
                        val diff = java.time.temporal.ChronoUnit.DAYS.between(parsedStart, today).toInt()
                        if (diff in 0 until goalWithProgress.totalDays) diff else -1
                    } else {
                        -1
                    }
                }
                val checklistState = rememberLazyListState()
                LaunchedEffect(goal.id, todayIndex) {
                    if (todayIndex > 0) {
                        checklistState.scrollToItem((todayIndex - 1).coerceAtLeast(0))
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "DAILY CHECKLIST",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                            color = OnBackgroundMuted
                        )
                        Text(
                            text = if (isDateLocked) "TODAY ONLY" else "ANY DATE",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp),
                            color = if (isDateLocked) CyberCyan.copy(alpha = 0.9f) else accentColor.copy(alpha = 0.85f)
                        )
                    }

                    LazyRow(
                        state = checklistState,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(
                            count = goalWithProgress.totalDays,
                            key = { it },
                            contentType = { "day_checkbox" }
                        ) { dayIndex ->
                            val isChecked = goalWithProgress.completedDays.contains(dayIndex)
                            val dayLabel = remember(goal.startDate, dayIndex) {
                                getDayLabel(goal.startDate, dayIndex)
                            }
                            val isToday = parsedStart?.plusDays(dayIndex.toLong()) == today
                            val isEditable = !isDateLocked || isToday

                            DayCheckboxItem(
                                dayIndex = dayIndex,
                                label = dayLabel,
                                isChecked = isChecked,
                                isToday = isToday,
                                isEditable = isEditable,
                                accentColor = accentColor,
                                onToggle = {
                                    if (isEditable) {
                                        onToggleDay(dayIndex, !isChecked)
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WeightTrackerCardContent(
    goalWithProgress: GoalWithProgress,
    accentColor: Color,
    onLogWeight: (Float) -> Unit
) {
    val goal = goalWithProgress.goal
    val entries = goalWithProgress.weightEntries
    val latest = entries.lastOrNull()
    val first = entries.firstOrNull()
    val unit = goal.weightUnit
    var weightInput by remember(goal.id) { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Title Row + Priority Badge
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
                    tint = accentColor,
                    modifier = Modifier.size(22.dp)
                )
                Text(
                    text = goal.name,
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            PriorityBadge(priority = goal.priority)
        }

        // Current Weight, Change & Target KPI Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(SurfaceLighter)
                .padding(horizontal = 14.dp, vertical = 12.dp),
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
                    style = MaterialTheme.typography.headlineMedium.copy(fontSize = 20.sp),
                    color = Color.White
                )
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "CHANGE",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                    color = OnBackgroundMuted
                )
                val deltaText = if (latest != null && first != null && entries.size > 1) {
                    val diff = latest.weight - first.weight
                    val sign = if (diff > 0f) "+" else ""
                    String.format(Locale.US, "%s%.1f %s", sign, diff, unit)
                } else {
                    "Start"
                }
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
                    color = accentColor
                )
            }
        }

        // Target Progress Bar (when a target weight is configured)
        if (goal.targetWeight != null) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Goal Weight Progress",
                        style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                        color = OnBackgroundMuted
                    )
                    Text(
                        text = "${(goalWithProgress.progressPercentage * 100).toInt()}%",
                        style = MaterialTheme.typography.labelLarge,
                        color = accentColor
                    )
                }
                LinearProgressIndicator(
                    progress = { goalWithProgress.progressPercentage },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(7.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = accentColor,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )
            }
        }

        // Inline Today's Weigh-In Input
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = weightInput,
                onValueChange = { input ->
                    if (input.isEmpty() || input.matches(Regex("^\\d*\\.?\\d{0,1}$"))) {
                        weightInput = input
                    }
                },
                placeholder = {
                    Text(
                        text = "Log today's weight ($unit)",
                        fontSize = 13.sp,
                        color = OnBackgroundMuted
                    )
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                modifier = Modifier
                    .weight(1f)
                    .testTag("weight_log_input_${goal.id}"),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = accentColor,
                    unfocusedBorderColor = Color.White.copy(alpha = 0.16f),
                    cursorColor = accentColor,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White
                ),
                shape = RoundedCornerShape(12.dp)
            )

            Button(
                onClick = {
                    val parsed = weightInput.toFloatOrNull()
                    if (parsed != null && parsed > 0f) {
                        onLogWeight(parsed)
                        weightInput = ""
                    }
                },
                enabled = (weightInput.toFloatOrNull() ?: 0f) > 0f,
                colors = ButtonDefaults.buttonColors(
                    containerColor = accentColor,
                    contentColor = Color.Black
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .height(54.dp)
                    .testTag("weight_log_button_${goal.id}")
            ) {
                Text(
                    text = "LOG",
                    fontWeight = FontWeight.Black,
                    letterSpacing = 0.8.sp
                )
            }
        }

        // Recent Weigh-In Pills
        if (entries.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "RECENT WEIGH-INS",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                    color = OnBackgroundMuted
                )
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(entries.reversed().take(10), key = { "${it.goalId}_${it.date}" }) { entry ->
                        val isToday = entry.date == LocalDate.now().toString()
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (isToday) accentColor.copy(alpha = 0.2f) else SurfaceLighter)
                                .border(
                                    width = 1.dp,
                                    color = if (isToday) accentColor else Color.White.copy(alpha = 0.08f),
                                    shape = RoundedCornerShape(10.dp)
                                )
                                .padding(horizontal = 10.dp, vertical = 7.dp)
                        ) {
                            Text(
                                text = if (isToday) "TODAY" else formatDateLabel(entry.date).uppercase(),
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp),
                                color = if (isToday) accentColor else OnBackgroundMuted
                            )
                            Text(
                                text = String.format(Locale.US, "%.1f %s", entry.weight, unit),
                                style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp),
                                color = Color.White
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DayCheckboxItem(
    dayIndex: Int,
    label: String,
    isChecked: Boolean,
    isToday: Boolean,
    isEditable: Boolean,
    accentColor: Color,
    onToggle: () -> Unit
) {
    val scale by animateFloatAsState(
        targetValue = if (isChecked && isEditable) 1.05f else 1.0f,
        animationSpec = spring(dampingRatio = 0.6f),
        label = "checkbox_scale"
    )

    val containerBg by animateColorAsState(
        targetValue = if (isChecked) accentColor else MaterialTheme.colorScheme.surfaceVariant,
        label = "checkbox_bg"
    )

    val textColor by animateColorAsState(
        targetValue = when {
            isChecked -> Color.Black
            isToday -> Color.White
            else -> MaterialTheme.colorScheme.onSurfaceVariant
        },
        label = "checkbox_text"
    )

    val itemAlpha = when {
        isEditable -> 1f
        isChecked -> 0.65f
        else -> 0.40f
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier
            .scale(scale)
            .alpha(itemAlpha)
            .clip(RoundedCornerShape(12.dp))
            .background(containerBg)
            .border(
                width = if (isToday) 1.6.dp else 1.dp,
                color = when {
                    isToday && isChecked -> Color.White.copy(alpha = 0.85f)
                    isToday -> accentColor
                    isChecked -> Color.White.copy(alpha = 0.45f)
                    isEditable -> accentColor.copy(alpha = 0.25f)
                    else -> Color.White.copy(alpha = 0.12f)
                },
                shape = RoundedCornerShape(12.dp)
            )
            .then(
                if (isEditable) Modifier.clickable { onToggle() } else Modifier
            )
            .padding(horizontal = 12.dp, vertical = 10.dp)
            .widthIn(min = 52.dp)
            .testTag("day_item_${dayIndex}_checked_$isChecked")
    ) {
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = if (isToday) FontWeight.Bold else FontWeight.SemiBold,
            color = textColor,
            textAlign = TextAlign.Center
        )

        Box(
            modifier = Modifier
                .size(18.dp)
                .clip(CircleShape)
                .background(
                    if (isChecked) Color.Black.copy(alpha = 0.16f)
                    else SurfaceDark.copy(alpha = 0.65f)
                )
        ) {
            when {
                isChecked -> {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = null,
                        tint = Color.Black,
                        modifier = Modifier
                            .size(12.dp)
                            .align(Alignment.Center)
                    )
                }

                !isEditable -> {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = "Locked date",
                        tint = OnBackgroundMuted,
                        modifier = Modifier
                            .size(10.dp)
                            .align(Alignment.Center)
                    )
                }
            }
        }
    }
}

fun formatDateLabel(dateStr: String): String {
    return try {
        val date = LocalDate.parse(dateStr)
        val formatter = DateTimeFormatter.ofPattern("MMM dd")
        date.format(formatter)
    } catch (e: Exception) {
        dateStr
    }
}

fun getDayLabel(startDateStr: String, dayIndex: Int): String {
    return try {
        val start = LocalDate.parse(startDateStr)
        val currentDay = start.plusDays(dayIndex.toLong())
        val dayOfWeek = currentDay.dayOfWeek.name.take(3)
        val dayOfMonth = currentDay.dayOfMonth
        "$dayOfWeek\n$dayOfMonth"
    } catch (e: Exception) {
        "Day\n${dayIndex + 1}"
    }
}
