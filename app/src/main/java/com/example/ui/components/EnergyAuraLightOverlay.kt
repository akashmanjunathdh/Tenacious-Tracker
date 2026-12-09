package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.dp
import com.example.audio.EnergyAttack
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Non-touch-blocking 120fps app-wide energy overlay:
 * - For DBZ Energy Attacks: delegates to [drawDistinctEnergyAttack] driven by a real-time
 *   Choreographer vsync clock ([rememberRealtimeProgress]) so every attack plays its full
 *   3.0–3.45s choreography even on phones with "Remove animations" or Battery Saver active.
 * - For DBZ Character Voices: softly illuminates the viewport perimeter with breathing character
 *   aura light and floating luminous embers using [rememberRealtimeCycle].
 *
 * Defers all animation state reads into Canvas DrawScope for locked 120fps performance
 * with zero per-frame Composable recompositions or layout passes.
 */
@Composable
fun EnergyAuraLightOverlay(
    isActive: Boolean,
    primaryColor: Color,
    secondaryColor: Color,
    activeEnergyAttack: EnergyAttack? = null,
    attackEventId: Int = 0,
    modifier: Modifier = Modifier
) {
    val visibilityAlphaState = animateFloatAsState(
        targetValue = if (isActive) 1f else 0f,
        animationSpec = tween(durationMillis = if (isActive) 180 else 420),
        label = "energy_aura_alpha"
    )
    val shouldRender by remember(activeEnergyAttack) {
        derivedStateOf { activeEnergyAttack != null || visibilityAlphaState.value > 0.005f }
    }

    // Real-time 120fps vsync timeline (0f..1f) — immune to Android ANIMATOR_DURATION_SCALE = 0x
    val attackProgress = rememberRealtimeProgress(
        triggerKey = attackEventId,
        durationMs = activeEnergyAttack?.durationMs ?: 0L,
        isActive = activeEnergyAttack != null
    )

    if (!shouldRender) return

    val animatedPrimaryState = animateColorAsState(
        targetValue = primaryColor,
        animationSpec = tween(durationMillis = 220),
        label = "energy_aura_primary"
    )
    val animatedSecondaryState = animateColorAsState(
        targetValue = secondaryColor,
        animationSpec = tween(durationMillis = 220),
        label = "energy_aura_secondary"
    )

    val phaseState = rememberRealtimeCycle(
        periodMs = 1500L,
        isActive = activeEnergyAttack == null && shouldRender
    )
    val breathState = rememberRealtimeCycle(
        periodMs = 480L,
        isActive = activeEnergyAttack == null && shouldRender,
        initialValue = 0.74f,
        targetValue = 1.0f,
        reverse = true
    )

    val reusablePath = remember { Path() }

    Canvas(modifier = modifier.fillMaxSize()) {
        val primary = animatedPrimaryState.value
        val secondary = animatedSecondaryState.value

        if (activeEnergyAttack != null) {
            val progress = attackProgress.value
            // Crisp real-time fade-in on initial charge frames so attack is visible immediately
            val attackVis = ((progress / 0.04f).coerceIn(0f, 1f)).coerceAtLeast(0.25f)
            drawDistinctEnergyAttack(
                attack = activeEnergyAttack,
                progress = progress,
                visibilityAlpha = attackVis,
                reusablePath = reusablePath
            )
        } else {
            drawVoiceAmbientAura(
                visibilityAlpha = visibilityAlphaState.value,
                primary = primary,
                secondary = secondary,
                phase = phaseState.value,
                breath = breathState.value
            )
        }
    }
}

private fun DrawScope.drawVoiceAmbientAura(
    visibilityAlpha: Float,
    primary: Color,
    secondary: Color,
    phase: Float,
    breath: Float
) {
    val w = size.width
    val h = size.height
    val intensity = visibilityAlpha * breath

    drawPerimeterGlow(
        primary = primary,
        secondary = secondary,
        intensity = intensity * 0.82f,
        edgeDepth = 24.dp.toPx()
    )

    // Soft diagonal light shimmer sweeping smoothly across the screen
    val sweepY = -h * 0.25f + (h * 1.5f) * phase
    val bandRadius = h * 0.26f
    drawRect(
        brush = Brush.linearGradient(
            colors = listOf(
                Color.Transparent,
                primary.copy(alpha = 0.08f * intensity),
                secondary.copy(alpha = 0.10f * intensity),
                Color.Transparent
            ),
            start = Offset(0f, sweepY - bandRadius),
            end = Offset(w, sweepY + bandRadius)
        ),
        size = size
    )

    // Gentle rising luminous ki embers
    val moteCount = 12
    for (i in 0 until moteCount) {
        val seed = i * 0.137f
        val rise = (phase + seed) % 1f
        val xNorm = ((i * 0.293f) % 0.88f) + 0.06f
        val sway = sin((rise * 2f * PI + i).toDouble()).toFloat() * 14.dp.toPx()
        val mx = w * xNorm + sway
        val my = h * (1.02f - rise * 1.04f)
        val moteAlpha = sin((rise * PI).toDouble()).toFloat().coerceIn(0f, 1f) * 0.38f * visibilityAlpha
        val moteColor = if (i % 2 == 0) primary else secondary
        val moteRadius = (1.6f + (i % 3) * 0.7f).dp.toPx()
        drawCircle(
            color = moteColor.copy(alpha = moteAlpha),
            radius = moteRadius,
            center = Offset(mx, my),
            blendMode = BlendMode.Plus
        )
        if (i % 3 == 0) {
            val haloPhase = cos((phase * 2f * PI + i).toDouble()).toFloat() * 0.2f + 0.8f
            drawCircle(
                color = moteColor.copy(alpha = moteAlpha * 0.32f * haloPhase),
                radius = moteRadius * 3.0f,
                center = Offset(mx, my),
                blendMode = BlendMode.Plus
            )
        }
    }
}
