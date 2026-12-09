package com.example.ui.components

import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.withFrameNanos

/**
 * Real-time 120fps one-shot timeline (0f -> 1f) driven directly by Choreographer vsync
 * ([withFrameNanos]) and wall-clock nanoseconds.
 *
 * Unlike Compose [Animatable.animateTo], this ignores Android's system
 * `ANIMATOR_DURATION_SCALE = 0f` ("Remove animations" / Battery Saver), ensuring theatrical
 * launch intros, energy blasts, and impact screen shake ALWAYS play smoothly on every device.
 *
 * Read `.value` strictly inside `DrawScope` or `Modifier.graphicsLayer` for zero recompositions.
 */
@Composable
fun rememberRealtimeProgress(
    triggerKey: Any?,
    durationMs: Long,
    isActive: Boolean,
    onFinished: (() -> Unit)? = null
): State<Float> {
    val progress = remember { mutableFloatStateOf(0f) }

    LaunchedEffect(triggerKey, isActive, durationMs) {
        if (!isActive || durationMs <= 0L) {
            progress.floatValue = 0f
            return@LaunchedEffect
        }
        progress.floatValue = 0f
        val durationNanos = durationMs * 1_000_000L
        var startNanos = -1L

        while (true) {
            val fraction = withFrameNanos { frameNanos ->
                if (startNanos < 0L) startNanos = frameNanos
                val elapsed = (frameNanos - startNanos).coerceAtLeast(0L)
                (elapsed.toDouble() / durationNanos.toDouble()).toFloat().coerceIn(0f, 1f)
            }
            progress.floatValue = fraction
            if (fraction >= 1f) break
        }
        onFinished?.invoke()
    }

    return progress
}

/**
 * Real-time 120fps continuous phase clock driven directly by [withFrameNanos].
 * Works identically even when Android's "Remove animations" or Battery Saver sets
 * `ANIMATOR_DURATION_SCALE` to 0x.
 *
 * Returns a [State] producing values in [initialValue]..[targetValue].
 * Read `.value` inside `Canvas` or `Modifier.graphicsLayer` for zero recompositions per frame.
 */
@Composable
fun rememberRealtimeCycle(
    periodMs: Long,
    isActive: Boolean = true,
    initialValue: Float = 0f,
    targetValue: Float = 1f,
    reverse: Boolean = false,
    easing: Easing = LinearEasing
): State<Float> {
    val state = remember { mutableFloatStateOf(initialValue) }

    LaunchedEffect(periodMs, isActive, initialValue, targetValue, reverse, easing) {
        if (!isActive || periodMs <= 0L) {
            state.floatValue = initialValue
            return@LaunchedEffect
        }
        val periodNanos = periodMs * 1_000_000L
        val fullCycleNanos = if (reverse) periodNanos * 2L else periodNanos
        var startNanos = -1L

        while (true) {
            val value = withFrameNanos { frameNanos ->
                if (startNanos < 0L) startNanos = frameNanos
                val elapsed = (frameNanos - startNanos).coerceAtLeast(0L)
                val cyclePos = elapsed % fullCycleNanos
                val rawFraction = if (reverse) {
                    if (cyclePos <= periodNanos) {
                        cyclePos.toFloat() / periodNanos.toFloat()
                    } else {
                        1f - ((cyclePos - periodNanos).toFloat() / periodNanos.toFloat())
                    }
                } else {
                    cyclePos.toFloat() / periodNanos.toFloat()
                }
                val eased = easing.transform(rawFraction.coerceIn(0f, 1f))
                initialValue + (targetValue - initialValue) * eased
            }
            state.floatValue = value
        }
    }

    return state
}

/**
 * Single shared Choreographer vsync elapsed-millisecond clock.
 * Use this instead of multiple [rememberRealtimeCycle] calls in the same composable so
 * multi-layer animations (aura + breath + eye glow + sparks) share ONE frame callback.
 */
@Composable
fun rememberRealtimeElapsedMs(
    isActive: Boolean = true
): State<Long> {
    val elapsedMs = remember { androidx.compose.runtime.mutableLongStateOf(0L) }

    LaunchedEffect(isActive) {
        if (!isActive) return@LaunchedEffect
        var startNanos = -1L
        val resumeOffsetMs = elapsedMs.longValue
        while (true) {
            val ms = withFrameNanos { frameNanos ->
                if (startNanos < 0L) startNanos = frameNanos
                resumeOffsetMs + ((frameNanos - startNanos).coerceAtLeast(0L) / 1_000_000L)
            }
            elapsedMs.longValue = ms
        }
    }

    return elapsedMs
}
