package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin

/**
 * Live 120fps Oozaru Great Ape emblem with:
 * - Roaring DBZ power-up flame aura, counter-rotating ki rings, rising sparks & snapping lightning
 * - Subtle primal breathing motion via GPU graphicsLayer
 * - Dramatic ON/OFF glowing crimson-red eyes locked precisely onto the Oozaru's eye sockets
 *
 * All per-frame values are read strictly inside DrawScope & graphicsLayer (zero recompositions).
 */
@Composable
fun LiveOozaruAvatar(
    primaryGlow: Color,
    secondaryGlow: Color,
    isSpeaking: Boolean,
    isReadyForReload: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isLive: Boolean = true,
    badgeSize: Dp = 58.dp,
    auraCanvasSize: Dp = 78.dp
) {
    // Single shared 120fps vsync clock (4x fewer frame callbacks than separate clocks)
    // Automatically pauses when Home tab is not visible or splash is showing.
    val elapsedMsState = rememberRealtimeElapsedMs(isActive = isLive)
    val auraPeriod = if (isSpeaking) 900L else 1350L
    val breathPeriod = if (isSpeaking) 750L else 1900L
    val eyePeriod = if (isSpeaking) 950L else 1700L

    val flamePath = remember { Path() }
    val boltPath = remember { Path() }
    val borderBrush = remember(primaryGlow, secondaryGlow) {
        Brush.linearGradient(listOf(primaryGlow, secondaryGlow))
    }

    Box(
        modifier = modifier
            .size(auraCanvasSize)
            .clickable(onClick = onClick)
            .testTag("oozaru_voice_logo"),
        contentAlignment = Alignment.Center
    ) {
        // Layer 1: Outer Roaring DBZ Power-Up Ki Aura (behind & extending past circular badge)
        Canvas(modifier = Modifier.fillMaxSize()) {
            val ms = elapsedMsState.value
            val phase = (ms % auraPeriod).toFloat() / auraPeriod.toFloat()
            val breathPos = ms % (breathPeriod * 2L)
            val rawBreath = if (breathPos <= breathPeriod) {
                breathPos.toFloat() / breathPeriod.toFloat()
            } else {
                1f - ((breathPos - breathPeriod).toFloat() / breathPeriod.toFloat())
            }
            val breath = FastOutSlowInEasing.transform(rawBreath.coerceIn(0f, 1f))
            val boltTick = (ms % 480L).toFloat() / 480f
            val intensity = if (isSpeaking) 1.32f else if (isReadyForReload) 1.15f else 1.0f

            val cx = size.width / 2f
            val cy = size.height / 2f
            val center = Offset(cx, cy)
            val badgeRadius = (badgeSize.toPx() / 2f)
            val maxR = size.minDimension / 2f

            // 1) Radiant breathing power-up halo bloom
            val haloR = badgeRadius + (maxR - badgeRadius) * (0.88f + 0.16f * breath)
            drawCircle(
                brush = Brush.radialGradient(
                    colorStops = arrayOf(
                        0.0f to primaryGlow.copy(alpha = (0.36f * intensity).coerceAtMost(0.65f)),
                        0.55f to primaryGlow.copy(alpha = (0.48f * intensity).coerceAtMost(0.75f)),
                        0.78f to secondaryGlow.copy(alpha = (0.28f * intensity).coerceAtMost(0.5f)),
                        1.0f to Color.Transparent
                    ),
                    center = center,
                    radius = haloR
                ),
                radius = haloR,
                center = center,
                blendMode = BlendMode.Plus
            )

            // 2) Blazing DBZ spiky flame aura crown licking upward & outward around the logo
            val flameCount = 16
            flamePath.reset()
            for (i in 0..flameCount) {
                val frac = i.toFloat() / flameCount
                val angle = (frac * 2.0 * PI) - PI / 2.0
                val isTopHalf = sin(angle) < 0.25
                val wave1 = sin((phase * 2.0 * PI * 2.0) + i * 1.45).toFloat()
                val wave2 = cos((phase * 2.0 * PI * 3.0) - i * 2.1).toFloat()
                val spike = if (i % 2 == 0) {
                    val upwardBoost = if (isTopHalf) 1.25f else 0.85f
                    badgeRadius + (maxR - badgeRadius) * (0.58f + 0.36f * (wave1 * 0.5f + 0.5f)) * upwardBoost * intensity.coerceAtMost(1.15f)
                } else {
                    badgeRadius + (maxR - badgeRadius) * (0.16f + 0.14f * (wave2 * 0.5f + 0.5f))
                }
                val r = spike.coerceAtMost(maxR * 1.04f)
                val px = cx + cos(angle).toFloat() * r
                // Slight upward lift like rising DBZ Saiyan fire
                val py = cy + sin(angle).toFloat() * r - (if (isTopHalf) 1.5.dp.toPx() else 0f)
                if (i == 0) flamePath.moveTo(px, py) else flamePath.lineTo(px, py)
            }
            flamePath.close()

            drawPath(
                path = flamePath,
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.55f),
                        primaryGlow.copy(alpha = (0.62f * intensity).coerceAtMost(0.88f)),
                        secondaryGlow.copy(alpha = 0.32f),
                        Color.Transparent
                    ),
                    center = center,
                    radius = maxR
                ),
                blendMode = BlendMode.Plus
            )
            drawPath(
                path = flamePath,
                color = primaryGlow.copy(alpha = (0.72f * intensity).coerceAtMost(0.95f)),
                style = Stroke(width = 1.4.dp.toPx(), cap = StrokeCap.Round),
                blendMode = BlendMode.Plus
            )

            // 3) Counter-rotating high-voltage power-up energy arcs hugging the rim
            val ringR = badgeRadius + 2.2.dp.toPx()
            rotate(degrees = phase * 360f, pivot = center) {
                drawArc(
                    color = primaryGlow.copy(alpha = 0.85f),
                    startAngle = 0f,
                    sweepAngle = 115f,
                    useCenter = false,
                    topLeft = Offset(cx - ringR, cy - ringR),
                    size = Size(ringR * 2f, ringR * 2f),
                    style = Stroke(width = 2.0.dp.toPx(), cap = StrokeCap.Round),
                    blendMode = BlendMode.Plus
                )
                drawArc(
                    color = Color.White.copy(alpha = 0.65f),
                    startAngle = 185f,
                    sweepAngle = 70f,
                    useCenter = false,
                    topLeft = Offset(cx - ringR, cy - ringR),
                    size = Size(ringR * 2f, ringR * 2f),
                    style = Stroke(width = 1.4.dp.toPx(), cap = StrokeCap.Round),
                    blendMode = BlendMode.Plus
                )
            }
            val outerRingR = badgeRadius + 4.8.dp.toPx()
            rotate(degrees = -phase * 270f, pivot = center) {
                drawArc(
                    color = secondaryGlow.copy(alpha = 0.72f),
                    startAngle = 40f,
                    sweepAngle = 95f,
                    useCenter = false,
                    topLeft = Offset(cx - outerRingR, cy - outerRingR),
                    size = Size(outerRingR * 2f, outerRingR * 2f),
                    style = Stroke(width = 1.5.dp.toPx(), cap = StrokeCap.Round),
                    blendMode = BlendMode.Plus
                )
            }

            // 4) Snapping DBZ Bio-Electric Lightning Crackles around the rim
            val boltSeed = (boltTick * 6f).toInt()
            val numBolts = if (isSpeaking) 4 else 2
            for (b in 0 until numBolts) {
                val baseAngle = ((boltSeed * 73 + b * 147) % 360) * (PI / 180.0)
                val arcSpan = 0.58
                boltPath.reset()
                val segs = 4
                for (s in 0..segs) {
                    val f = s.toFloat() / segs
                    val ang = baseAngle + f * arcSpan
                    val jag = if (s == 0 || s == segs) 0f else {
                        ((if ((s + b + boltSeed) % 2 == 0) 1f else -1f) * 3.2.dp.toPx())
                    }
                    val r = badgeRadius + 3.8.dp.toPx() + jag
                    val bx = cx + cos(ang).toFloat() * r
                    val by = cy + sin(ang).toFloat() * r
                    if (s == 0) boltPath.moveTo(bx, by) else boltPath.lineTo(bx, by)
                }
                drawPath(
                    path = boltPath,
                    color = secondaryGlow.copy(alpha = 0.85f),
                    style = Stroke(width = 2.0.dp.toPx(), cap = StrokeCap.Round),
                    blendMode = BlendMode.Plus
                )
                drawPath(
                    path = boltPath,
                    color = Color.White.copy(alpha = 0.90f),
                    style = Stroke(width = 0.9.dp.toPx(), cap = StrokeCap.Round),
                    blendMode = BlendMode.Plus
                )
            }

            // 5) Rising DBZ Ki Sparks streaming upward from the logo
            for (p in 0 until 8) {
                val rise = (phase + p * 0.125f) % 1f
                val spreadX = sin((p * 1.9 + rise * 4.0)).toFloat() * (badgeRadius * 0.92f)
                val px = cx + spreadX
                val py = cy + badgeRadius * 0.65f - rise * (maxR * 1.65f)
                val sparkAlpha = sin(rise * PI).toFloat().coerceIn(0f, 1f) * 0.88f
                drawCircle(
                    color = (if (p % 2 == 0) primaryGlow else Color.White).copy(alpha = sparkAlpha),
                    radius = (1.1f + (p % 3) * 0.55f).dp.toPx(),
                    center = Offset(px, py),
                    blendMode = BlendMode.Plus
                )
            }
        }

        // Layer 2: Circular Oozaru Portrait with Primal Breathing & Red ON/OFF Glowing Eyes
        Box(
            modifier = Modifier
                .size(badgeSize)
                .clip(CircleShape)
                .border(
                    width = if (isSpeaking || isReadyForReload) 2.2.dp else 1.7.dp,
                    brush = borderBrush,
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            // Shared GPU transform keeps the portrait AND the glowing red eyes 100% locked together
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        val ms = elapsedMsState.value
                        val breathPos = ms % (breathPeriod * 2L)
                        val rawBreath = if (breathPos <= breathPeriod) {
                            breathPos.toFloat() / breathPeriod.toFloat()
                        } else {
                            1f - ((breathPos - breathPeriod).toFloat() / breathPeriod.toFloat())
                        }
                        val b = FastOutSlowInEasing.transform(rawBreath.coerceIn(0f, 1f))
                        val liveScale = 1.11f + b * 0.055f + (if (isSpeaking) 0.045f else 0f)
                        scaleX = liveScale
                        scaleY = liveScale
                        if (isSpeaking) {
                            val aPhase = (ms % auraPeriod).toFloat() / auraPeriod.toFloat()
                            translationX = sin(aPhase * 2f * PI * 7f).toFloat() * 1.1f
                            translationY = cos(aPhase * 2f * PI * 5f).toFloat() * 0.9f
                        }
                    }
            ) {
                FastDrawableImage(
                    resId = R.drawable.img_oozaru_logo_1796662927071,
                    contentDescription = stringResource(R.string.cd_speak_quote),
                    maxPx = 180,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )

                // Red Glowing ON/OFF Eyes Overlay precisely anchored to Oozaru's eyes
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val eyePhase = (elapsedMsState.value % eyePeriod).toFloat() / eyePeriod.toFloat()
                    val rawWave = (sin((eyePhase * 2.0 * PI) - PI / 2.0).toFloat() * 0.5f + 0.5f)
                    // Distinct OFF beat (dimmed dark) -> fierce blazing crimson ON surge!
                    val eyeOnIntensity = rawWave.toDouble().pow(1.45).toFloat().coerceIn(0f, 1f)

                    val leftEye = Offset(size.width * 0.422f, size.height * 0.424f)
                    val rightEye = Offset(size.width * 0.578f, size.height * 0.424f)
                    val eyeW = size.width * 0.095f
                    val eyeH = size.height * 0.048f

                    drawOozaruGlowingEye(
                        center = leftEye,
                        eyeWidth = eyeW,
                        eyeHeight = eyeH,
                        tiltDegrees = 19f,
                        glowIntensity = eyeOnIntensity
                    )
                    drawOozaruGlowingEye(
                        center = rightEye,
                        eyeWidth = eyeW,
                        eyeHeight = eyeH,
                        tiltDegrees = -19f,
                        glowIntensity = eyeOnIntensity
                    )
                }
            }
        }
    }
}

private fun DrawScope.drawOozaruGlowingEye(
    center: Offset,
    eyeWidth: Float,
    eyeHeight: Float,
    tiltDegrees: Float,
    glowIntensity: Float
) {
    // 1) OFF phase darkening mask so the red eyes visibly extinguish/dim off between pulses
    val offDarkAlpha = ((0.42f - glowIntensity) / 0.42f).coerceIn(0f, 1f) * 0.84f
    if (offDarkAlpha > 0.01f) {
        rotate(degrees = tiltDegrees, pivot = center) {
            drawOval(
                color = Color(0xFF0C0A12).copy(alpha = offDarkAlpha),
                topLeft = Offset(center.x - eyeWidth * 0.72f, center.y - eyeHeight * 0.85f),
                size = Size(eyeWidth * 1.44f, eyeHeight * 1.70f)
            )
        }
    }

    // 2) ON phase blazing crimson-red glow + radiant eye flare!
    if (glowIntensity > 0.08f) {
        val bloomR = eyeWidth * (1.7f + glowIntensity * 1.55f)
        drawCircle(
            brush = Brush.radialGradient(
                colorStops = arrayOf(
                    0.0f to Color(0xFFFF1744).copy(alpha = (0.95f * glowIntensity).coerceAtMost(1f)),
                    0.38f to Color(0xFFFF002B).copy(alpha = (0.72f * glowIntensity).coerceAtMost(0.9f)),
                    0.72f to Color(0xFFD50000).copy(alpha = (0.30f * glowIntensity).coerceAtMost(0.45f)),
                    1.0f to Color.Transparent
                ),
                center = center,
                radius = bloomR
            ),
            radius = bloomR,
            center = center,
            blendMode = BlendMode.Plus
        )

        // Bright slanted crimson eye core
        rotate(degrees = tiltDegrees, pivot = center) {
            drawOval(
                color = Color(0xFFFF1E38).copy(alpha = (0.95f * glowIntensity).coerceAtMost(1f)),
                topLeft = Offset(center.x - eyeWidth * 0.58f, center.y - eyeHeight * 0.62f),
                size = Size(eyeWidth * 1.16f, eyeHeight * 1.24f),
                blendMode = BlendMode.Plus
            )
            // Incandescent hot core at peak ON glow
            if (glowIntensity > 0.45f) {
                val hotAlpha = ((glowIntensity - 0.45f) / 0.55f).coerceIn(0f, 1f)
                drawOval(
                    color = Color(0xFFFFD8DE).copy(alpha = hotAlpha * 0.92f),
                    topLeft = Offset(center.x - eyeWidth * 0.30f, center.y - eyeHeight * 0.30f),
                    size = Size(eyeWidth * 0.60f, eyeHeight * 0.60f),
                    blendMode = BlendMode.Plus
                )
            }
        }

        // Sharp anime red laser eye-gleam streak at high intensity
        if (glowIntensity > 0.62f) {
            val glintAlpha = ((glowIntensity - 0.62f) / 0.38f).coerceIn(0f, 1f)
            val streakHalf = eyeWidth * (1.25f + glintAlpha * 1.35f)
            drawLine(
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        Color.Transparent,
                        Color(0xFFFF1744).copy(alpha = glintAlpha * 0.85f),
                        Color(0xFFFFE5EA).copy(alpha = glintAlpha * 0.95f),
                        Color(0xFFFF1744).copy(alpha = glintAlpha * 0.85f),
                        Color.Transparent
                    ),
                    startX = center.x - streakHalf,
                    endX = center.x + streakHalf
                ),
                start = Offset(center.x - streakHalf, center.y),
                end = Offset(center.x + streakHalf, center.y),
                strokeWidth = 1.4.dp.toPx(),
                cap = StrokeCap.Round,
                blendMode = BlendMode.Plus
            )
        }
    }
}
