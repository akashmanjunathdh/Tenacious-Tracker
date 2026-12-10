package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.MountainLogo
import com.example.ui.theme.BackgroundDark
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.ElectricBlue
import kotlin.math.PI
import kotlin.math.sin

/**
 * Minimal, silent dark-theme launch transition:
 * Clean logo pop-up followed by a crisp diagonal light sweep passing across the emblem.
 */
@Composable
fun LaunchSplashScreen(
    onFinished: () -> Unit
) {
    val timeline = remember { mutableFloatStateOf(0f) }

    LaunchedEffect(Unit) {
        val durationNanos = 1_550L * 1_000_000L
        var startNanos = -1L
        while (true) {
            val fraction = withFrameNanos { frameNanos ->
                if (startNanos < 0L) startNanos = frameNanos
                val elapsed = (frameNanos - startNanos).coerceAtLeast(0L)
                (elapsed.toDouble() / durationNanos.toDouble()).toFloat().coerceIn(0f, 1f)
            }
            timeline.floatValue = fraction
            if (fraction >= 1f) break
        }
        onFinished()
    }

    val t = timeline.floatValue

    // Phase 1 (0.00 -> 0.32): Crisp logo pop-up with subtle overshoot settle
    val popRaw = (t / 0.32f).coerceIn(0f, 1f)
    val popEase = FastOutSlowInEasing.transform(popRaw)
    val overshoot = sin(popRaw * PI.toFloat()) * 0.045f * (1f - popRaw * 0.45f)
    val logoScale = 0.76f + 0.24f * popEase + overshoot
    val logoAlpha = (t / 0.22f).coerceIn(0f, 1f)

    // Phase 2 (0.28 -> 0.80): Smooth diagonal light beam sweeping top-left -> bottom-right
    val sweepRaw = ((t - 0.28f) / 0.52f).coerceIn(0f, 1f)
    val sweepEase = FastOutSlowInEasing.transform(sweepRaw)
    val isSweeping = t in 0.27f..0.82f

    // Subtle wordmark fade-in right behind logo pop
    val wordmarkAlpha = ((t - 0.14f) / 0.22f).coerceIn(0f, 1f)

    // Phase 3 (0.82 -> 1.00): Clean fade into app
    val exitAlpha = if (t > 0.82f) {
        1f - FastOutSlowInEasing.transform(((t - 0.82f) / 0.18f).coerceIn(0f, 1f))
    } else {
        1f
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundDark)
            .alpha(exitAlpha)
            .testTag("launch_splash_screen"),
        contentAlignment = Alignment.Center
    ) {
        // Ultra-subtle ambient radial depth behind the centered logo
        Canvas(modifier = Modifier.fillMaxSize()) {
            val glowRadius = size.minDimension * 0.42f
            val sweepBoost = if (isSweeping) sin(sweepRaw * PI.toFloat()) * 0.07f else 0f
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        ElectricBlue.copy(alpha = (0.10f + sweepBoost) * logoAlpha),
                        Color.Transparent
                    ),
                    center = center,
                    radius = glowRadius
                ),
                radius = glowRadius,
                center = center
            )
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Pop-up Emblem + Clipped Diagonal Light Sweep Overlay
            Box(
                modifier = Modifier
                    .size(116.dp)
                    .graphicsLayer {
                        scaleX = logoScale
                        scaleY = logoScale
                        alpha = logoAlpha
                        translationY = (1f - popEase) * 14.dp.toPx()
                    }
                    .clip(CircleShape),
                contentAlignment = Alignment.Center
            ) {
                MountainLogo(
                    modifier = Modifier.fillMaxSize(),
                    accentColor = CyberCyan
                )

                // Diagonal light beam passing smoothly across the logo surface
                if (isSweeping) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val w = size.width
                        val h = size.height
                        val beamEnvelope = sin(sweepRaw * PI.toFloat()).coerceIn(0f, 1f)

                        // Sweep center travels diagonally from off top-left to off bottom-right
                        val travel = -0.55f + sweepEase * 2.10f
                        val cx = w * travel
                        val cy = h * travel

                        // Diagonal band normal vector (45 degrees)
                        val bandHalf = w * 0.34f
                        val start = Offset(cx - bandHalf, cy - bandHalf)
                        val end = Offset(cx + bandHalf, cy + bandHalf)

                        // Soft wide specular sheen
                        drawRect(
                            brush = Brush.linearGradient(
                                colorStops = arrayOf(
                                    0.00f to Color.Transparent,
                                    0.28f to CyberCyan.copy(alpha = 0.22f * beamEnvelope),
                                    0.46f to Color.White.copy(alpha = 0.58f * beamEnvelope),
                                    0.50f to Color.White.copy(alpha = 0.82f * beamEnvelope),
                                    0.54f to Color.White.copy(alpha = 0.58f * beamEnvelope),
                                    0.72f to ElectricBlue.copy(alpha = 0.20f * beamEnvelope),
                                    1.00f to Color.Transparent
                                ),
                                start = start,
                                end = end
                            ),
                            blendMode = BlendMode.Plus
                        )

                        // Tight razor-crisp tilted highlight ribbon
                        val ribbonW = w * 0.14f
                        val diag = w * 1.4f
                        val path = Path().apply {
                            moveTo(cx - diag - ribbonW, cy + diag - ribbonW)
                            lineTo(cx + diag - ribbonW, cy - diag - ribbonW)
                            lineTo(cx + diag + ribbonW, cy - diag + ribbonW)
                            lineTo(cx - diag + ribbonW, cy + diag + ribbonW)
                            close()
                        }
                        drawPath(
                            path = path,
                            brush = Brush.linearGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    Color.White.copy(alpha = 0.34f * beamEnvelope),
                                    Color.Transparent
                                ),
                                start = Offset(cx - ribbonW, cy - ribbonW),
                                end = Offset(cx + ribbonW, cy + ribbonW)
                            ),
                            blendMode = BlendMode.Plus
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Clean minimal wordmark
            Text(
                text = "TENACIOUS TRACKER",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 3.2.sp
                ),
                color = Color.White,
                modifier = Modifier.graphicsLayer {
                    alpha = wordmarkAlpha
                    translationY = (1f - wordmarkAlpha) * 6.dp.toPx()
                }
            )
        }
    }
}
