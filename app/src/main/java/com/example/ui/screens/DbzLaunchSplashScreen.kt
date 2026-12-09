package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.withFrameNanos
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.audio.DbzSoundEngine
import com.example.ui.components.MountainLogo
import com.example.ui.theme.BackgroundDark
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.RgbSpectrumColors
import com.example.ui.theme.SaiyanGold
import com.example.ui.theme.ShenronEmerald
import com.example.ui.theme.UltraViolet
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Full-screen DBZ-inspired aesthetic launch animation featuring the Shenron / Goku / Vegeta
 * dark energy artwork, Kamehameha ki-charge particle convergence, lightning arcs, shockwave
 * surge, RGB aura title reveal, and synthesized Kamehameha charge audio.
 */
@Composable
fun DbzLaunchSplashScreen(
    onFinished: () -> Unit
) {
    val soundEngine = remember { DbzSoundEngine() }
    val timeline = remember { mutableFloatStateOf(0f) }

    DisposableEffect(Unit) {
        onDispose {
            soundEngine.stop()
        }
    }

    LaunchedEffect(Unit) {
        // Launch distinct Shenron/Saiyan awakening audio in parallel with real-time visual timeline
        val soundJob = launch {
            soundEngine.playAppLaunchAuraSound()
        }
        // Drive 3.1s timeline via real-time Choreographer vsync so Android's "Remove animations"
        // or Battery Saver (ANIMATOR_DURATION_SCALE = 0x) can NEVER skip the launch animation.
        val durationNanos = 3100L * 1_000_000L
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
        soundJob.cancel()
        soundEngine.stop()
        onFinished()
    }

    val t = timeline.floatValue
    // Phase curves
    val chargeProgress = (t / 0.62f).coerceIn(0f, 1f)
    val releaseProgress = ((t - 0.62f) / 0.25f).coerceIn(0f, 1f)
    val exitFade = if (t > 0.86f) {
        1f - ((t - 0.86f) / 0.14f).coerceIn(0f, 1f)
    } else {
        1f
    }

    val titleAlpha = ((t - 0.22f) / 0.24f).coerceIn(0f, 1f)
    val titleScale = 0.82f + 0.18f * FastOutSlowInEasing.transform(titleAlpha)
    val bgZoom = 1.0f + 0.12f * t

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundDark)
            .alpha(exitFade)
            .testTag("dbz_launch_splash")
    ) {
        // Epic Shenron + twin Goku/Vegeta energy aura artwork with cinematic Ken Burns zoom
        Image(
            painter = painterResource(id = R.drawable.img_dbz_splash_1796661394254),
            contentDescription = stringResource(R.string.cd_splash_art),
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .scale(bgZoom)
                .alpha(0.72f + 0.22f * chargeProgress)
        )

        // Dark radial vignette for high-contrast kinetic HUD clarity
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Black.copy(alpha = 0.55f),
                            Color.Black.copy(alpha = 0.28f),
                            Color.Black.copy(alpha = 0.85f)
                        )
                    )
                )
        )

        // Live Kamehameha Ki-Charge, Lightning Arcs & Shockwave Canvas
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cx = size.width * 0.5f
            val cy = size.height * 0.52f
            val minDim = minOf(size.width, size.height)

            // 1. Shenron emerald top atmospheric pulse
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        ShenronEmerald.copy(alpha = 0.22f * chargeProgress),
                        Color.Transparent
                    ),
                    center = Offset(cx, size.height * 0.25f),
                    radius = minDim * 0.72f
                ),
                radius = minDim * 0.72f,
                center = Offset(cx, size.height * 0.25f)
            )

            // 2. Converging Ki Particles spiraling into center core during charge phase
            val particleCount = 26
            val maxOrbit = minDim * 0.48f
            for (i in 0 until particleCount) {
                val baseAngle = (i.toFloat() / particleCount) * (2f * PI.toFloat())
                val spiralPhase = ((chargeProgress * 1.9f) + (i * 0.09f)) % 1f
                val dist = maxOrbit * (1f - spiralPhase)
                val angle = baseAngle + spiralPhase * 3.8f
                val px = cx + cos(angle) * dist
                val py = cy + sin(angle) * dist
                val particleColor = when (i % 3) {
                    0 -> CyberCyan
                    1 -> SaiyanGold
                    else -> UltraViolet
                }
                val radius = (2.5.dp.toPx() + 3.dp.toPx() * (1f - spiralPhase)) * (1f - releaseProgress * 0.8f)
                if (radius > 0.5f) {
                    drawCircle(
                        color = particleColor.copy(alpha = (0.35f + 0.65f * spiralPhase) * (1f - releaseProgress)),
                        radius = radius,
                        center = Offset(px, py)
                    )
                }
            }

            // 3. Central Kamehameha Energy Core (pulsing & growing during charge)
            val pulse = 1f + 0.14f * sin(t * 48f)
            val coreRadius = minDim * (0.04f + 0.14f * chargeProgress) * pulse
            if (releaseProgress < 0.85f) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.92f * chargeProgress),
                            CyberCyan.copy(alpha = 0.65f * chargeProgress),
                            UltraViolet.copy(alpha = 0.22f * chargeProgress),
                            Color.Transparent
                        ),
                        center = Offset(cx, cy),
                        radius = coreRadius * 2.4f
                    ),
                    radius = coreRadius * 2.4f,
                    center = Offset(cx, cy)
                )
            }

            // 4. Jagged Electric Ki Lightning Bolts crackling around the core
            val boltSeeds = 6
            val boltTick = (t * 22f).toInt()
            for (b in 0 until boltSeeds) {
                val angle = (b * 60f + boltTick * 37f) * (PI / 180.0)
                val boltLen = minDim * (0.20f + 0.18f * chargeProgress)
                val boltPath = Path().apply {
                    moveTo(cx, cy)
                    val segments = 5
                    for (s in 1..segments) {
                        val frac = s.toFloat() / segments
                        val jitter = sin((boltTick * 13 + b * 7 + s * 19).toDouble()).toFloat() * 18.dp.toPx()
                        val nx = cx + cos(angle).toFloat() * boltLen * frac - sin(angle).toFloat() * jitter
                        val ny = cy + sin(angle).toFloat() * boltLen * frac + cos(angle).toFloat() * jitter
                        lineTo(nx, ny)
                    }
                }
                val boltColor = if (b % 2 == 0) CyberCyan else SaiyanGold
                drawPath(
                    path = boltPath,
                    color = boltColor.copy(alpha = (0.45f + 0.45f * chargeProgress) * (1f - releaseProgress)),
                    style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
                )
            }

            // 5. Phase 3: Expanding RGB Shockwave Rings & Kamehameha Beam Flash!
            if (releaseProgress > 0f) {
                val shockRadius = minDim * (0.12f + 1.15f * releaseProgress)
                val shockAlpha = (1f - releaseProgress).coerceIn(0f, 1f)

                drawCircle(
                    brush = Brush.sweepGradient(
                        colors = RgbSpectrumColors.map { it.copy(alpha = shockAlpha * 0.9f) },
                        center = Offset(cx, cy)
                    ),
                    radius = shockRadius,
                    center = Offset(cx, cy),
                    style = Stroke(width = (8.dp.toPx() * shockAlpha).coerceAtLeast(1f))
                )

                // Horizontal Kamehameha plasma beam flash
                val beamHeight = size.height * 0.14f * sin(releaseProgress * PI.toFloat()).coerceAtLeast(0f)
                if (beamHeight > 2f) {
                    drawRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color.Transparent,
                                CyberCyan.copy(alpha = 0.7f * shockAlpha),
                                Color.White.copy(alpha = 0.92f * shockAlpha),
                                CyberCyan.copy(alpha = 0.7f * shockAlpha),
                                Color.Transparent
                            ),
                            startY = cy - beamHeight,
                            endY = cy + beamHeight
                        ),
                        topLeft = Offset(0f, cy - beamHeight),
                        size = androidx.compose.ui.geometry.Size(size.width, beamHeight * 2f)
                    )
                }
            }
        }

        // Centered Brand Crest & Kinetic Title
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .scale(titleScale)
                .alpha(titleAlpha)
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            MountainLogo(
                modifier = Modifier.size(84.dp),
                accentColor = CyberCyan
            )
            Spacer(modifier = Modifier.height(18.dp))
            Text(
                text = "TENACIOUS",
                style = MaterialTheme.typography.displaySmall.copy(
                    fontWeight = FontWeight.Black,
                    letterSpacing = 5.sp
                ),
                color = Color.White,
                textAlign = TextAlign.Center
            )
            Text(
                text = "TRACKER",
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 8.sp
                ),
                color = CyberCyan,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "SHATTER YOUR LIMITS",
                style = MaterialTheme.typography.labelSmall.copy(
                    letterSpacing = 3.sp
                ),
                color = SaiyanGold,
                textAlign = TextAlign.Center
            )
        }

        // Tap-to-Skip Pill in top-right safe area
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .statusBarsPadding()
                .padding(16.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(Color.Black.copy(alpha = 0.55f))
                .border(
                    width = 1.dp,
                    brush = Brush.horizontalGradient(listOf(Color(0xFFFF1E38), CyberCyan)),
                    shape = RoundedCornerShape(20.dp)
                )
                .clickable {
                    soundEngine.stop()
                    onFinished()
                }
                .padding(horizontal = 16.dp, vertical = 10.dp)
                .testTag("skip_launch_button")
        ) {
            Text(
                text = stringResource(R.string.action_skip_intro),
                style = MaterialTheme.typography.labelSmall,
                color = Color.White
            )
        }
    }
}
