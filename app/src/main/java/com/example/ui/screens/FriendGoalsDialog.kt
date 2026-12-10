package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.MonitorWeight
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.social.FriendGoalsTarget
import com.example.social.SharedGoalItem
import com.example.social.SharedGoalsSnapshot
import com.example.social.SocialUiState
import com.example.ui.components.ProfileAvatarBadge
import com.example.ui.components.ProfileAvatarPresets
import com.example.ui.components.RgbNeonCard
import com.example.ui.theme.ApexGold
import com.example.ui.theme.BackgroundDark
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.NeonRed
import com.example.ui.theme.OnBackgroundMuted
import com.example.ui.theme.SurfaceDark
import com.example.ui.theme.SurfaceLighter
import com.example.ui.theme.TitanEmerald

@Composable
fun FriendGoalsProgressDialog(
    target: FriendGoalsTarget,
    goalsState: SocialUiState<SharedGoalsSnapshot?>,
    onDismiss: () -> Unit
) {
    val avatarOption = remember(target.warriorId) {
        ProfileAvatarPresets.resolve(target.warriorId)
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 24.dp)
                .testTag("friend_goals_dialog")
        ) {
            RgbNeonCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 22.dp,
                borderWidth = 1.8.dp,
                accentHint = avatarOption.accentColor
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 260.dp, max = 620.dp)
                        .background(SurfaceDark)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Header
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            ProfileAvatarBadge(
                                avatarId = target.warriorId,
                                size = 48.dp,
                                contentDescription = target.displayName,
                                borderWidth = 2.dp
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = target.displayName,
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "@${target.username} · GOALS & PROGRESS",
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                    color = CyberCyan,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(SurfaceLighter)
                                .testTag("close_friend_goals_dialog")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Close friend goals",
                                tint = Color.White
                            )
                        }
                    }

                    when (goalsState) {
                        SocialUiState.Loading -> {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 36.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                CircularProgressIndicator(color = CyberCyan, strokeWidth = 2.5.dp)
                                Text(
                                    text = "Loading @${target.username}'s goals...",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = OnBackgroundMuted
                                )
                            }
                        }

                        is SocialUiState.Error -> {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(NeonRed.copy(alpha = 0.12f))
                                    .border(1.dp, NeonRed.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                                    .padding(16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ErrorOutline,
                                    contentDescription = null,
                                    tint = NeonRed,
                                    modifier = Modifier.size(28.dp)
                                )
                                Text(
                                    text = "Goals Unavailable",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = Color.White
                                )
                                Text(
                                    text = goalsState.message,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = OnBackgroundMuted,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }

                        is SocialUiState.Success -> {
                            val snapshot = goalsState.data
                            if (snapshot == null || snapshot.goals.isEmpty()) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(BackgroundDark)
                                        .border(1.dp, SurfaceLighter, RoundedCornerShape(14.dp))
                                        .padding(22.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Flag,
                                        contentDescription = null,
                                        tint = CyberCyan,
                                        modifier = Modifier.size(28.dp)
                                    )
                                    Text(
                                        text = "No goals shared yet",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = Color.White
                                    )
                                    Text(
                                        text = "@${target.username}'s active goals and progress will appear here automatically once they track goals online.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = OnBackgroundMuted,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            } else {
                                // Summary KPI Row
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(
                                            Brush.horizontalGradient(
                                                listOf(
                                                    ElectricBlue.copy(alpha = 0.16f),
                                                    BackgroundDark,
                                                    TitanEmerald.copy(alpha = 0.14f)
                                                )
                                            )
                                        )
                                        .border(1.dp, SurfaceLighter, RoundedCornerShape(14.dp))
                                        .padding(vertical = 12.dp, horizontal = 8.dp),
                                    horizontalArrangement = Arrangement.SpaceEvenly
                                ) {
                                    FriendGoalStatCell(
                                        label = "GOALS",
                                        value = snapshot.totalGoals.toString(),
                                        color = CyberCyan
                                    )
                                    FriendGoalStatCell(
                                        label = "OVERALL",
                                        value = "${snapshot.overallProgressPct}%",
                                        color = TitanEmerald
                                    )
                                    FriendGoalStatCell(
                                        label = "CHECK-INS",
                                        value = snapshot.totalCompletedDays.toString(),
                                        color = ApexGold
                                    )
                                }

                                // Scrollable Goal Items
                                LazyColumn(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .weight(1f, fill = false),
                                    contentPadding = PaddingValues(bottom = 4.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    items(snapshot.goals) { goal ->
                                        FriendGoalProgressCard(goal = goal)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FriendGoalStatCell(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
            color = color
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
            color = OnBackgroundMuted
        )
    }
}

@Composable
private fun FriendGoalProgressCard(goal: SharedGoalItem) {
    val accent = when {
        goal.progressPct >= 80 -> TitanEmerald
        goal.progressPct >= 40 -> CyberCyan
        else -> ApexGold
    }
    val priorityColor = when (goal.priority.uppercase()) {
        "HIGH" -> NeonRed
        "LOW" -> CyberCyan
        else -> ApexGold
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(BackgroundDark)
            .border(1.dp, SurfaceLighter, RoundedCornerShape(14.dp))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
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
                    imageVector = when {
                        goal.isWeightTracker -> Icons.Default.MonitorWeight
                        goal.isSingular -> Icons.Default.CheckCircle
                        else -> Icons.Default.Flag
                    },
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = goal.name,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(priorityColor.copy(alpha = 0.16f))
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            ) {
                Text(
                    text = goal.priority.uppercase(),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 8.5.sp,
                        fontWeight = FontWeight.Black
                    ),
                    color = priorityColor
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            val subtitle = when {
                goal.isWeightTracker && goal.latestWeightLabel.isNotBlank() -> goal.latestWeightLabel
                goal.isSingular -> if (goal.progressPct >= 100) "Milestone completed" else "In progress"
                else -> "${goal.completedDays} / ${goal.totalDays} days completed"
            }
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = OnBackgroundMuted
            )
            Text(
                text = "${goal.progressPct}%",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Black),
                color = accent
            )
        }

        LinearProgressIndicator(
            progress = { (goal.progressPct / 100f).coerceIn(0f, 1f) },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(4.dp)),
            color = accent,
            trackColor = SurfaceLighter
        )
    }
}
