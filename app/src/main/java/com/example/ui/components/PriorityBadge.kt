package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.NeonRed
import com.example.ui.theme.OnBackgroundMuted

enum class PriorityLevel(
    val value: Int,
    val shortCode: String,
    val label: String,
    val color: Color
) {
    CRITICAL(1, "P1", "CRITICAL", NeonRed),
    HIGH(2, "P2", "HIGH", Color(0xFFFF9500)),
    MEDIUM(3, "P3", "MEDIUM", ElectricBlue),
    LOW(4, "P4", "LOW", OnBackgroundMuted);

    companion object {
        fun fromInt(value: Int): PriorityLevel =
            entries.firstOrNull { it.value == value } ?: HIGH
    }
}

@Composable
fun PriorityBadge(
    priority: Int,
    modifier: Modifier = Modifier
) {
    val level = PriorityLevel.fromInt(priority)
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(level.color.copy(alpha = 0.16f))
            .border(1.dp, level.color.copy(alpha = 0.65f), RoundedCornerShape(8.dp))
            .padding(horizontal = 8.dp, vertical = 3.dp)
    ) {
        Text(
            text = "${level.shortCode} · ${level.label}",
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
            color = level.color
        )
    }
}
