package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.NeonRed
import com.example.ui.theme.SurfaceDark
import kotlin.math.PI
import kotlin.math.sin

private val StaticBorderColors = listOf(NeonRed, ElectricBlue, CyberCyan)
private val StaticGlowColors = listOf(
    NeonRed.copy(alpha = 0.28f),
    ElectricBlue.copy(alpha = 0.28f),
    CyberCyan.copy(alpha = 0.22f)
)
private val LaserStripColors = listOf(NeonRed, ElectricBlue, CyberCyan, NeonRed)
private val WaveformBarColors = listOf(NeonRed, Color(0xFFFF4D6D), ElectricBlue, CyberCyan, NeonRed)

/**
 * Static Red & Blue neon border card with GPU-cached gradients & strokes via [drawWithCache]
 * for zero-allocation 120fps scrolling.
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
                val strokePx = borderWidth.toPx()
                val glowPx = (borderWidth * 3.4f).toPx()
                val radiusPx = cornerRadius.toPx()
                val glowBrush = Brush.linearGradient(
                    colors = StaticGlowColors,
                    start = Offset.Zero,
                    end = Offset(size.width, size.height)
                )
                val borderBrush = Brush.linearGradient(
                    colors = StaticBorderColors,
                    start = Offset.Zero,
                    end = Offset(size.width, size.height)
                )
                val glowTopLeft = Offset(-strokePx, -strokePx)
                val glowSize = Size(size.width + strokePx * 2f, size.height + strokePx * 2f)
                val glowCorner = CornerRadius(radiusPx + strokePx, radiusPx + strokePx)
                val glowStroke = Stroke(width = glowPx)

                val borderTopLeft = Offset(strokePx / 2f, strokePx / 2f)
                val borderSize = Size(size.width - strokePx, size.height - strokePx)
                val borderCorner = CornerRadius(radiusPx, radiusPx)
                val borderStroke = Stroke(width = strokePx)

                onDrawWithContent {
                    // Static outer Red & Blue neon glow
                    drawRoundRect(
                        brush = glowBrush,
                        topLeft = glowTopLeft,
                        size = glowSize,
                        cornerRadius = glowCorner,
                        style = glowStroke
                    )

                    drawContent()

                    // Crisp static Red & Blue neon border stroke
                    drawRoundRect(
                        brush = borderBrush,
                        topLeft = borderTopLeft,
                        size = borderSize,
                        cornerRadius = borderCorner,
                        style = borderStroke
                    )
                }
            }
            .clip(shape)
            .background(containerColor),
        content = content
    )
}

/**
 * Static Red & Blue neon laser strip for navbar dividers and section accents (cached gradient).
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
                val brush = Brush.horizontalGradient(colors = LaserStripColors)
                onDrawBehind {
                    drawRect(brush = brush, size = size)
                }
            }
    )
}

/**
 * Dark obsidian mountain emblem framed by a static Red & Blue neon border ring.
 * Uses [drawWithCache] so vector paths and brushes are allocated once per size.
 */
@Composable
fun MountainLogo(
    modifier: Modifier = Modifier,
    accentColor: Color = NeonRed
) {
    Box(
        modifier = modifier.drawWithCache {
            val width = size.width
            val height = size.height

            val bgPath = Path().apply {
                moveTo(width * 0.24f, height * 0.74f)
                lineTo(width * 0.58f, height * 0.40f)
                lineTo(width * 0.86f, height * 0.74f)
                close()
            }
            val fgPath = Path().apply {
                moveTo(width * 0.14f, height * 0.78f)
                lineTo(width * 0.45f, height * 0.30f)
                lineTo(width * 0.76f, height * 0.78f)
                close()
            }
            val ridgePath = Path().apply {
                moveTo(width * 0.45f, height * 0.30f)
                lineTo(width * 0.45f, height * 0.78f)
                lineTo(width * 0.76f, height * 0.78f)
                close()
            }
            val ringBrush = Brush.linearGradient(
                colors = StaticBorderColors,
                start = Offset.Zero,
                end = Offset(width, height)
            )
            val ringRadius = width / 2f - 1.5.dp.toPx()
            val ringStroke = Stroke(width = 2.4.dp.toPx())
            val auraCenter = Offset(width * 0.5f, height * 0.48f)
            val sunCenter = Offset(width * 0.52f, height * 0.44f)

            onDrawBehind {
                drawCircle(color = Color(0xFF101117), radius = width / 2f)
                drawCircle(color = NeonRed.copy(alpha = 0.28f), radius = width * 0.32f, center = auraCenter)
                drawCircle(color = NeonRed.copy(alpha = 0.9f), radius = width * 0.13f, center = sunCenter)
                drawPath(path = bgPath, color = Color(0xFF232634))
                drawPath(path = fgPath, color = Color(0xFF0A0B10))
                drawPath(path = ridgePath, color = ElectricBlue.copy(alpha = 0.32f))
                drawCircle(brush = ringBrush, radius = ringRadius, style = ringStroke)
            }
        }
    )
}

/**
 * Draw-phase-only 120fps Red & Blue energy equalizer bars displayed while voice is speaking.
 * Reads animation state inside DrawScope so zero recompositions or relayouts occur per frame.
 */
@Composable
fun VoiceWaveformBars(
    isActive: Boolean,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "voice_wave")
    val phaseState = infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 700, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "wave_phase"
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
