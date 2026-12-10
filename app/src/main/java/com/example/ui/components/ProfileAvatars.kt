package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DirectionsRun
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.MonitorHeart
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.Terrain
import androidx.compose.material.icons.filled.TrackChanges
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.ApexGold
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.NeonRed
import com.example.ui.theme.OnBackgroundMuted
import com.example.ui.theme.TitanEmerald

@Immutable
data class ProfileAvatarOption(
    val id: String,
    val label: String,
    val icon: ImageVector,
    val startColor: Color,
    val endColor: Color,
    val accentColor: Color
)

/**
 * Built-in profile picture presets for Social Hub accounts.
 * Replaces gym character portraits with clean, selectable emblem avatars.
 */
object ProfileAvatarPresets {
    const val DEFAULT_ID: String = "avatar_bolt"

    val options: List<ProfileAvatarOption> = listOf(
        ProfileAvatarOption(
            id = "avatar_bolt",
            label = "Spark",
            icon = Icons.Default.Bolt,
            startColor = Color(0xFF0A4BFF),
            endColor = Color(0xFF00D4FF),
            accentColor = ElectricBlue
        ),
        ProfileAvatarOption(
            id = "avatar_flame",
            label = "Blaze",
            icon = Icons.Default.LocalFireDepartment,
            startColor = Color(0xFFD91A3C),
            endColor = Color(0xFFFF8A00),
            accentColor = NeonRed
        ),
        ProfileAvatarOption(
            id = "avatar_peak",
            label = "Summit",
            icon = Icons.Default.Terrain,
            startColor = Color(0xFF0093B8),
            endColor = Color(0xFF1D4ED8),
            accentColor = CyberCyan
        ),
        ProfileAvatarOption(
            id = "avatar_iron",
            label = "Iron",
            icon = Icons.Default.FitnessCenter,
            startColor = Color(0xFF334155),
            endColor = Color(0xFF0EA5E9),
            accentColor = Color(0xFF38BDF8)
        ),
        ProfileAvatarOption(
            id = "avatar_shield",
            label = "Guard",
            icon = Icons.Default.Shield,
            startColor = Color(0xFF047857),
            endColor = Color(0xFF10B981),
            accentColor = TitanEmerald
        ),
        ProfileAvatarOption(
            id = "avatar_crown",
            label = "Trophy",
            icon = Icons.Default.EmojiEvents,
            startColor = Color(0xFFB45309),
            endColor = Color(0xFFFACC15),
            accentColor = ApexGold
        ),
        ProfileAvatarOption(
            id = "avatar_pulse",
            label = "Pulse",
            icon = Icons.Default.MonitorHeart,
            startColor = Color(0xFFBE185D),
            endColor = Color(0xFFFF3366),
            accentColor = Color(0xFFFF4D8D)
        ),
        ProfileAvatarOption(
            id = "avatar_target",
            label = "Focus",
            icon = Icons.Default.TrackChanges,
            startColor = Color(0xFF0F766E),
            endColor = Color(0xFF22D3EE),
            accentColor = CyberCyan
        ),
        ProfileAvatarOption(
            id = "avatar_stride",
            label = "Stride",
            icon = Icons.Default.DirectionsRun,
            startColor = Color(0xFF5B21B6),
            endColor = Color(0xFF3B82F6),
            accentColor = Color(0xFF818CF8)
        ),
        ProfileAvatarOption(
            id = "avatar_nova",
            label = "Nova",
            icon = Icons.Default.AutoAwesome,
            startColor = Color(0xFF7C2D12),
            endColor = Color(0xFFF59E0B),
            accentColor = ApexGold
        ),
        ProfileAvatarOption(
            id = "avatar_north",
            label = "North",
            icon = Icons.Default.Explore,
            startColor = Color(0xFF1E3A8A),
            endColor = Color(0xFF06B6D4),
            accentColor = ElectricBlue
        ),
        ProfileAvatarOption(
            id = "avatar_vital",
            label = "Vital",
            icon = Icons.Default.Spa,
            startColor = Color(0xFF15803D),
            endColor = Color(0xFF84CC16),
            accentColor = TitanEmerald
        )
    )

    private val byId: Map<String, ProfileAvatarOption> = options.associateBy { it.id }

    // Graceful fallback mapping for accounts created earlier with legacy character IDs
    private val legacyMapping: Map<String, String> = mapOf(
        "warrior_01" to "avatar_bolt",
        "warrior_02" to "avatar_flame",
        "warrior_03" to "avatar_peak",
        "warrior_04" to "avatar_iron",
        "warrior_05" to "avatar_crown"
    )

    fun resolve(rawId: String?): ProfileAvatarOption {
        val normalized = rawId?.trim()?.lowercase().orEmpty()
        byId[normalized]?.let { return it }
        legacyMapping[normalized]?.let { mapped -> byId[mapped]?.let { return it } }
        return options.first()
    }
}

@Composable
fun ProfileAvatarBadge(
    avatarId: String?,
    size: Dp,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    borderWidth: Dp = 2.dp
) {
    val option = remember(avatarId) { ProfileAvatarPresets.resolve(avatarId) }

    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(
                Brush.linearGradient(
                    colors = listOf(option.startColor, option.endColor)
                )
            )
            .border(borderWidth, option.accentColor.copy(alpha = 0.9f), CircleShape)
            .padding(borderWidth + 1.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.22f),
                            Color.Transparent
                        )
                    )
                )
                .border(0.8.dp, Color.White.copy(alpha = 0.28f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = option.icon,
                contentDescription = contentDescription,
                tint = Color.White,
                modifier = Modifier.size(size * 0.48f)
            )
        }
    }
}

@Composable
fun ProfileAvatarPickerRow(
    selectedAvatarId: String?,
    onSelectAvatar: (String) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    showLabels: Boolean = true,
    itemSize: Dp = 50.dp
) {
    val resolvedSelectedId = remember(selectedAvatarId) {
        ProfileAvatarPresets.resolve(selectedAvatarId).id
    }

    LazyRow(
        modifier = modifier.testTag("profile_avatar_picker"),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(vertical = 4.dp)
    ) {
        items(ProfileAvatarPresets.options, key = { it.id }) { option ->
            val selected = option.id == resolvedSelectedId
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier
                    .width(if (showLabels) itemSize + 10.dp else itemSize + 4.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(
                        if (selected) option.accentColor.copy(alpha = 0.14f) else Color.Transparent
                    )
                    .clickable(enabled = enabled) { onSelectAvatar(option.id) }
                    .padding(vertical = 4.dp)
                    .testTag("avatar_option_${option.id}")
            ) {
                Box(contentAlignment = Alignment.BottomEnd) {
                    ProfileAvatarBadge(
                        avatarId = option.id,
                        size = itemSize,
                        contentDescription = option.label,
                        borderWidth = if (selected) 2.4.dp else 1.2.dp
                    )
                    if (selected) {
                        Box(
                            modifier = Modifier
                                .size(18.dp)
                                .clip(CircleShape)
                                .background(TitanEmerald)
                                .border(1.5.dp, Color.Black, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = null,
                                tint = Color.Black,
                                modifier = Modifier.size(11.dp)
                            )
                        }
                    }
                }
                if (showLabels) {
                    Text(
                        text = option.label.uppercase(),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 8.sp,
                            fontWeight = if (selected) FontWeight.Black else FontWeight.SemiBold
                        ),
                        color = if (selected) option.accentColor else OnBackgroundMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}
