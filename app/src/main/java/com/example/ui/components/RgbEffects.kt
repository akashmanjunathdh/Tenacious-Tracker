package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.CrimsonPulse
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.NeonRed
import com.example.ui.theme.SurfaceDark
import com.example.ui.theme.RoyalBlue
import kotlin.math.PI
import kotlin.math.sin

// Precision pure Red & pure Blue border palette (zero pink/magenta/purple blending)
private val TitaniumFrame = Color(0xFF262C3D)
private val HotRedCore = Color(0xFFFF453A)
private val HotBlueCore = Color(0xFF40A9FF)

private val LogoRingColorStops = arrayOf(
    0.00f to NeonRed,
    0.42f to CrimsonPulse,
    0.50f to TitaniumFrame,
    0.58f to ElectricBlue,
    1.00f to RoyalBlue
)

private val WaveformBarColors = listOf(NeonRed, CrimsonPulse, ElectricBlue, RoyalBlue, NeonRed)

/**
 * High-craft obsidian-titanium card framed by dual independent Crimson Red (top-left) and
 * Electric Blue (bottom-right) plasma borders with inner glass bevel and zero pink/purple tint.
 * GPU-cached via [drawWithCache] for zero-allocation 120fps scrolling.
 */
@Composable
fun RgbNeonCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 18.dp,
    borderWidth: Dp = 1.8.dp,
    accentHint: Color? = null,
    durationMillis: Int = 4800,
    containerColor: Color = SurfaceDark,
    content: @Composable BoxScope.() -> Unit
) {
    val shape = remember(cornerRadius) { RoundedCornerShape(cornerRadius) }

    Box(
        modifier = modifier
            .drawWithCache {
                val w = size.width
                val h = size.height
                val strokePx = borderWidth.toPx()
                val glowStrokePx = (borderWidth * 2.8f).toPx()
                val coreHighlightPx = (borderWidth * 0.55f).toPx()
                val frameStrokePx = 1.dp.toPx()
                val innerBevelPx = 0.8.dp.toPx()
                val radiusPx = cornerRadius.toPx()

                // Independent Red-only gradient anchored at top-left (fades to transparent, never blends into pink)
                val redBorderBrush = Brush.linearGradient(
                    colorStops = arrayOf(
                        0.00f to HotRedCore,
                        0.18f to NeonRed,
                        0.42f to CrimsonPulse.copy(alpha = 0.72f),
                        0.56f to Color.Transparent
                    ),
                    start = Offset.Zero,
                    end = Offset(w, h)
                )
                val redGlowBrush = Brush.linearGradient(
                    colorStops = arrayOf(
                        0.00f to NeonRed.copy(alpha = 0.34f),
                        0.26f to CrimsonPulse.copy(alpha = 0.16f),
                        0.50f to Color.Transparent
                    ),
                    start = Offset.Zero,
                    end = Offset(w, h)
                )
                val redCornerHighlightBrush = Brush.linearGradient(
                    colorStops = arrayOf(
                        0.00f to Color(0xFFFF8A80).copy(alpha = 0.85f),
                        0.16f to NeonRed.copy(alpha = 0.45f),
                        0.30f to Color.Transparent
                    ),
                    start = Offset.Zero,
                    end = Offset(w, h)
                )

                // Independent Blue-only gradient anchored at bottom-right (fades to transparent, never blends into purple)
                val blueBorderBrush = Brush.linearGradient(
                    colorStops = arrayOf(
                        0.00f to HotBlueCore,
                        0.18f to ElectricBlue,
                        0.42f to RoyalBlue.copy(alpha = 0.72f),
                        0.56f to Color.Transparent
                    ),
                    start = Offset(w, h),
                    end = Offset.Zero
                )
                val blueGlowBrush = Brush.linearGradient(
                    colorStops = arrayOf(
                        0.00f to ElectricBlue.copy(alpha = 0.34f),
                        0.26f to RoyalBlue.copy(alpha = 0.16f),
                        0.50f to Color.Transparent
                    ),
                    start = Offset(w, h),
                    end = Offset.Zero
                )
                val blueCornerHighlightBrush = Brush.linearGradient(
                    colorStops = arrayOf(
                        0.00f to Color(0xFF90D5FF).copy(alpha = 0.85f),
                        0.16f to ElectricBlue.copy(alpha = 0.45f),
                        0.30f to Color.Transparent
                    ),
                    start = Offset(w, h),
                    end = Offset.Zero
                )

                // Subtle top-down machined glass rim highlight
                val innerBevelBrush = Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.11f),
                        Color.White.copy(alpha = 0.02f),
                        Color.Transparent
                    )
                )

                val outerGlowTopLeft = Offset(-strokePx * 0.5f, -strokePx * 0.5f)
                val outerGlowSize = Size(w + strokePx, h + strokePx)
                val outerGlowCorner = CornerRadius(radiusPx + strokePx * 0.5f, radiusPx + strokePx * 0.5f)

                val borderTopLeft = Offset(strokePx / 2f, strokePx / 2f)
                val borderSize = Size(w - strokePx, h - strokePx)
                val borderCorner = CornerRadius(radiusPx, radiusPx)

                val innerInset = strokePx + innerBevelPx
                val innerTopLeft = Offset(innerInset, innerInset)
                val innerSize = Size((w - innerInset * 2f).coerceAtLeast(0f), (h - innerInset * 2f).coerceAtLeast(0f))
                val innerCorner = CornerRadius((radiusPx - strokePx).coerceAtLeast(2f), (radiusPx - strokePx).coerceAtLeast(2f))

                val glowStroke = Stroke(width = glowStrokePx)
                val frameStroke = Stroke(width = frameStrokePx)
                val mainStroke = Stroke(width = strokePx)
                val highlightStroke = Stroke(width = coreHighlightPx)
                val bevelStroke = Stroke(width = innerBevelPx)

                onDrawWithContent {
                    // 1. Subtle outer Red (top-left) & Blue (bottom-right) neon aura halos
                    drawRoundRect(
                        brush = redGlowBrush,
                        topLeft = outerGlowTopLeft,
                        size = outerGlowSize,
                        cornerRadius = outerGlowCorner,
                        style = glowStroke
                    )
                    drawRoundRect(
                        brush = blueGlowBrush,
                        topLeft = outerGlowTopLeft,
                        size = outerGlowSize,
                        cornerRadius = outerGlowCorner,
                        style = glowStroke
                    )

                    drawContent()

                    // 2. Crisp dark titanium chassis base frame all around
                    drawRoundRect(
                        color = TitaniumFrame,
                        topLeft = borderTopLeft,
                        size = borderSize,
                        cornerRadius = borderCorner,
                        style = frameStroke
                    )

                    // 3. Subtle machined obsidian inner glass bevel
                    drawRoundRect(
                        brush = innerBevelBrush,
                        topLeft = innerTopLeft,
                        size = innerSize,
                        cornerRadius = innerCorner,
                        style = bevelStroke
                    )

                    // 4. Independent pure Crimson Red (top-left) & Electric Blue (bottom-right) energy borders
                    drawRoundRect(
                        brush = redBorderBrush,
                        topLeft = borderTopLeft,
                        size = borderSize,
                        cornerRadius = borderCorner,
                        style = mainStroke
                    )
                    drawRoundRect(
                        brush = blueBorderBrush,
                        topLeft = borderTopLeft,
                        size = borderSize,
                        cornerRadius = borderCorner,
                        style = mainStroke
                    )

                    // 5. Razor-sharp hot plasma specular edge right at the opposing corners
                    drawRoundRect(
                        brush = redCornerHighlightBrush,
                        topLeft = borderTopLeft,
                        size = borderSize,
                        cornerRadius = borderCorner,
                        style = highlightStroke
                    )
                    drawRoundRect(
                        brush = blueCornerHighlightBrush,
                        topLeft = borderTopLeft,
                        size = borderSize,
                        cornerRadius = borderCorner,
                        style = highlightStroke
                    )
                }
            }
            .clip(shape)
            .background(containerColor),
        content = content
    )
}

/**
 * Split pure Red (left) & Electric Blue (right) neon laser divider with zero pink midpoint blending.
 */
@Composable
fun RgbLaserStrip(
    modifier: Modifier = Modifier,
    height: Dp = 2.dp
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .drawWithCache {
                val redHalfBrush = Brush.horizontalGradient(
                    colorStops = arrayOf(
                        0.00f to NeonRed,
                        0.36f to CrimsonPulse,
                        0.50f to Color.Transparent
                    )
                )
                val blueHalfBrush = Brush.horizontalGradient(
                    colorStops = arrayOf(
                        0.50f to Color.Transparent,
                        0.64f to ElectricBlue,
                        1.00f to RoyalBlue
                    )
                )
                onDrawBehind {
                    drawRect(color = TitaniumFrame, size = size)
                    drawRect(brush = redHalfBrush, size = size)
                    drawRect(brush = blueHalfBrush, size = size)
                }
            }
    )
}

/**
 * Dark-theme summit crest framed by a pure Red & Blue neon border ring.
 */
@Composable
fun MountainLogo(
    modifier: Modifier = Modifier,
    accentColor: Color = NeonRed
) {
    val ringBrush = remember { Brush.linearGradient(colorStops = LogoRingColorStops) }
    Box(
        modifier = modifier
            .clip(CircleShape)
            .background(Color(0xFF070912))
            .border(
                width = 2.dp,
                brush = ringBrush,
                shape = CircleShape
            ),
        contentAlignment = Alignment.Center
    ) {
        FastDrawableImage(
            resId = R.drawable.app_logo_mark,
            contentDescription = "App emblem logo",
            maxPx = 180,
            contentScale = ContentScale.Crop,
            placeholderColor = Color(0xFF070912),
            modifier = Modifier
                .fillMaxSize()
                .clip(CircleShape)
        )
    }
}

/**
 * Draw-phase-only 120fps Red & Blue energy equalizer bars displayed while voice is speaking.
 * Uses real-time Choreographer vsync clock so it works even with system animations disabled.
 */
@Composable
fun VoiceWaveformBars(
    isActive: Boolean,
    modifier: Modifier = Modifier
) {
    val phaseState = rememberRealtimeCycle(
        periodMs = 700L,
        isActive = isActive,
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat()
    )

    Canvas(
        modifier = modifier
            .width(27.dp)
            .height(20.dp)
    ) {
        val phase = phaseState.value
        val barWidth = 3.dp.toPx()
        val gap = 3.dp.toPx()
        val maxH = 18.dp.toPx()
        val corner = CornerRadius(2.dp.toPx(), 2.dp.toPx())

        for (idx in WaveformBarColors.indices) {
            val wave = if (isActive) {
                0.28f + 0.72f * ((sin(phase + idx * 1.15f) + 1f) / 2f)
            } else {
                0.25f
            }
            val barH = maxH * wave
            val x = idx * (barWidth + gap)
            val y = (size.height - barH) / 2f
            drawRoundRect(
                color = WaveformBarColors[idx],
                topLeft = Offset(x, y),
                size = Size(barWidth, barH),
                cornerRadius = corner
            )
        }
    }
}
