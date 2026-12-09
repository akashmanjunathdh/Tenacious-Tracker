package com.example.ui.components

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
import androidx.compose.ui.unit.dp
import com.example.audio.EnergyAttack
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.pow
import kotlin.math.sin

/**
 * Dispatches each DBZ energy technique to its own massive, theatrical, canon-accurate
 * 120fps GPU choreography — each completely distinct in scale, geometry, trajectory,
 * atmospheric contrast, and climax behavior.
 */
internal fun DrawScope.drawDistinctEnergyAttack(
    attack: EnergyAttack,
    progress: Float,
    visibilityAlpha: Float,
    reusablePath: Path
) {
    when (attack) {
        EnergyAttack.KAMEHAMEHA -> drawKamehamehaSequence(progress, attack.blastStartFraction, visibilityAlpha)
        EnergyAttack.HAKAI -> drawHakaiSequence(progress, attack.blastStartFraction, visibilityAlpha)
        EnergyAttack.SOLAR_FLARE -> drawSolarFlareSequence(progress, attack.blastStartFraction, visibilityAlpha, reusablePath)
        EnergyAttack.FINAL_FLASH -> drawFinalFlashSequence(progress, attack.blastStartFraction, visibilityAlpha)
        EnergyAttack.SPIRIT_BOMB -> drawSpiritBombSequence(progress, attack.blastStartFraction, visibilityAlpha)
        EnergyAttack.GALICK_GUN -> drawGalickGunSequence(progress, attack.blastStartFraction, visibilityAlpha)
    }
}

/**
 * 1. KAMEHAMEHA:
 * - Atmospheric midnight-blue dim so electric cyan blazes like cinema neon.
 * - Charge: Giant lower-right cupped-hip plasma sphere with 6 spiraling energy ribbons,
 *   3 tilted spinning compression rings, and long crackling lightning tendrils.
 * - Release: MASSIVE 145dp cylindrical plasma wave blasting diagonally up-left with a domed
 *   blast-front wave, 8 bold trailing recoil shock-rings, 22 anime action speed-lines, and
 *   a huge multi-ring spherical detonation at impact!
 */
private fun DrawScope.drawKamehamehaSequence(
    progress: Float,
    blastStart: Float,
    visibilityAlpha: Float
) {
    val w = size.width
    val h = size.height
    val maxDim = hypot(w, h)
    val cyan = Color(0xFF00E5FF)
    val electricBlue = Color(0xFF0077FF)
    val deepNavy = Color(0xFF020B1F)
    val origin = Offset(w * 0.88f, h * 0.78f)
    val target = Offset(w * 0.10f, h * 0.14f)

    if (progress < blastStart) {
        val p = (progress / blastStart).coerceIn(0f, 1f)
        val flicker = 0.85f + 0.15f * sin((progress * 48f * PI).toDouble()).toFloat()

        // Dramatic atmospheric darkening for high-contrast anime lighting
        drawRect(color = deepNavy.copy(alpha = (0.18f + 0.34f * p) * visibilityAlpha), size = size)
        drawPerimeterGlow(cyan, electricBlue, (0.40f + 0.80f * p) * visibilityAlpha, (28f + 26f * p).dp.toPx())

        // 6 Bold Spiraling Energy Ribbons whipping inward into the cupped-hands sphere
        for (arm in 0 until 6) {
            val baseAngle = arm * (2.0 * PI / 6.0) + progress * 9.5
            var prevPt: Offset? = null
            val steps = 10
            for (s in 0..steps) {
                val frac = s.toFloat() / steps
                val dist = (220f * (1f - frac.pow(0.85f)) + 10f).dp.toPx() * (0.55f + 0.55f * p)
                val angle = baseAngle + frac * 2.4
                val pt = Offset(origin.x + cos(angle).toFloat() * dist, origin.y + sin(angle).toFloat() * dist)
                prevPt?.let { prev ->
                    val segAlpha = (0.15f + 0.75f * frac) * (0.35f + 0.65f * p) * visibilityAlpha
                    drawLine(
                        color = (if (arm % 2 == 0) cyan else electricBlue).copy(alpha = segAlpha),
                        start = prev,
                        end = pt,
                        strokeWidth = (2.5f + 6.5f * frac * p).dp.toPx(),
                        cap = StrokeCap.Round,
                        blendMode = BlendMode.Plus
                    )
                }
                prevPt = pt
            }
        }

        // 3 Tilted Spinning Compression Rings around the cupped-hands orb
        for (r in 0..2) {
            val deg = progress * (if (r % 2 == 0) 420f else -340f) + r * 55f
            val ringW = (76f + 74f * p - r * 14f).dp.toPx()
            val ringH = ringW * 0.34f
            rotate(degrees = deg, pivot = origin) {
                drawOval(
                    color = (if (r == 0) Color.White else cyan).copy(alpha = (0.45f + 0.45f * p) * visibilityAlpha),
                    topLeft = Offset(origin.x - ringW / 2f, origin.y - ringH / 2f),
                    size = Size(ringW, ringH),
                    style = Stroke(width = (2.6f + 2.0f * p).dp.toPx()),
                    blendMode = BlendMode.Plus
                )
            }
        }

        // Giant blazing blue-white Kamehameha sphere
        val outerR = (68f + 98f * p * flicker).dp.toPx()
        val coreR = (20f + 36f * p * flicker).dp.toPx()
        drawCircle(
            brush = Brush.radialGradient(
                listOf(
                    Color.White.copy(alpha = (0.85f + 0.15f * p) * visibilityAlpha),
                    cyan.copy(alpha = (0.68f + 0.28f * p) * visibilityAlpha),
                    electricBlue.copy(alpha = (0.38f + 0.28f * p) * visibilityAlpha),
                    Color.Transparent
                ),
                center = origin,
                radius = outerR
            ),
            radius = outerR,
            center = origin,
            blendMode = BlendMode.Plus
        )
        drawCircle(
            color = Color.White.copy(alpha = (0.78f + 0.22f * p) * visibilityAlpha),
            radius = coreR,
            center = origin,
            blendMode = BlendMode.Plus
        )

        // Long crackling electric static bolts snapping far out from the sphere
        val seedStep = (progress * 32f).toInt()
        for (b in 0 until 6) {
            val angle = ((seedStep * 83 + b * 61) % 360) * (PI / 180.0)
            drawJaggedArc(
                start = origin,
                angleRad = angle,
                lengthPx = (75f + 135f * p).dp.toPx(),
                seed = seedStep * 19 + b * 29,
                glowColor = cyan,
                coreColor = Color.White,
                alpha = (0.50f + 0.48f * p) * visibilityAlpha,
                thicknessScale = 1.35f
            )
        }
    } else {
        // RELEASE: MASSIVE 145dp Cylindrical Kamehameha Wave + Speed-Lines + Impact Explosion!
        val bp = ((progress - blastStart) / (1f - blastStart).coerceAtLeast(0.01f)).coerceIn(0f, 1f)
        val env = blastFadeEnvelope(bp) * visibilityAlpha
        val reach = (bp / 0.17f).coerceIn(0f, 1f)
        val tip = Offset(origin.x + (target.x - origin.x) * reach, origin.y + (target.y - origin.y) * reach)
        val dx = target.x - origin.x
        val dy = target.y - origin.y
        val len = hypot(dx, dy).coerceAtLeast(1f)
        val dirX = dx / len
        val dirY = dy / len
        val perpX = -dirY
        val perpY = dirX
        val beamAngleDeg = Math.toDegrees(atan2(dy.toDouble(), dx.toDouble())).toFloat()
        val pulse = 0.86f + 0.14f * sin((bp * 44f * PI).toDouble()).toFloat()

        // Dramatic dark-blue contrast veil + blazing cyan edge glow
        drawRect(color = deepNavy.copy(alpha = 0.44f * env), size = size)
        drawPerimeterGlow(cyan, electricBlue, env * 1.4f, 44.dp.toPx())

        // 22 Iconic Anime Diagonal Action Speed-Lines screaming parallel to the beam across the whole screen
        for (i in 0 until 22) {
            val offsetLat = (((i.toFloat() / 21f) - 0.5f) * maxDim * 0.92f)
            val cycle = (bp * (3.2f + (i % 4) * 0.6f) + i * 0.173f) % 1f
            val basePt = Offset(w * 0.5f + perpX * offsetLat, h * 0.5f + perpY * offsetLat)
            val lineStart = Offset(basePt.x - dirX * maxDim * (0.55f - cycle * 0.9f), basePt.y - dirY * maxDim * (0.55f - cycle * 0.9f))
            val lineLen = (65f + (i % 4) * 38f).dp.toPx()
            val lineEnd = Offset(lineStart.x + dirX * lineLen, lineStart.y + dirY * lineLen)
            val sAlpha = sin((cycle * PI).toDouble()).toFloat().coerceIn(0f, 1f) * 0.42f * env
            drawLine(
                color = (if (i % 3 == 0) Color.White else cyan).copy(alpha = sAlpha),
                start = lineStart,
                end = lineEnd,
                strokeWidth = (1.5f + (i % 3) * 0.9f).dp.toPx(),
                cap = StrokeCap.Round,
                blendMode = BlendMode.Plus
            )
        }

        // MASSIVE 4-layer cylindrical plasma column (148dp outer sheath -> blinding white 44dp core!)
        val outerW = (148f * pulse * (0.55f + 0.45f * env)).dp.toPx()
        drawLine(
            brush = Brush.linearGradient(
                listOf(electricBlue.copy(alpha = 0.68f * env), cyan.copy(alpha = 0.56f * env), electricBlue.copy(alpha = 0.35f * env)),
                start = origin,
                end = tip
            ),
            start = origin,
            end = tip,
            strokeWidth = outerW,
            cap = StrokeCap.Round,
            blendMode = BlendMode.Plus
        )
        drawLine(
            color = cyan.copy(alpha = 0.85f * env),
            start = origin,
            end = tip,
            strokeWidth = outerW * 0.62f,
            cap = StrokeCap.Round,
            blendMode = BlendMode.Plus
        )
        drawLine(
            color = Color.White.copy(alpha = 0.95f * env),
            start = origin,
            end = tip,
            strokeWidth = outerW * 0.30f,
            cap = StrokeCap.Round,
            blendMode = BlendMode.Plus
        )

        // 8 Bold Elliptical Recoil Shock-Rings blasting sequentially down the beam column!
        for (ring in 0 until 8) {
            val tAlong = (bp * 3.0f + ring * 0.125f) % 1f
            if (tAlong <= reach) {
                val center = Offset(origin.x + dx * tAlong, origin.y + dy * tAlong)
                val ringMajor = (128f + 44f * tAlong).dp.toPx() * (0.65f + 0.35f * env)
                val ringMinor = ringMajor * 0.30f
                val ringAlpha = sin((tAlong * PI).toDouble()).toFloat().coerceIn(0f, 1f) * 0.85f * env
                rotate(degrees = beamAngleDeg + 90f, pivot = center) {
                    drawOval(
                        color = cyan.copy(alpha = ringAlpha),
                        topLeft = Offset(center.x - ringMajor / 2f, center.y - ringMinor / 2f),
                        size = Size(ringMajor, ringMinor),
                        style = Stroke(width = 4.2.dp.toPx()),
                        blendMode = BlendMode.Plus
                    )
                    drawOval(
                        color = Color.White.copy(alpha = ringAlpha * 0.8f),
                        topLeft = Offset(center.x - ringMajor / 2f, center.y - ringMinor / 2f),
                        size = Size(ringMajor, ringMinor),
                        style = Stroke(width = 1.6.dp.toPx()),
                        blendMode = BlendMode.Plus
                    )
                }
            }
        }

        // Blazing domed muzzle flare at origin
        val muzzleR = (108f * pulse).dp.toPx()
        drawCircle(
            brush = Brush.radialGradient(
                listOf(Color.White.copy(alpha = 0.95f * env), cyan.copy(alpha = 0.72f * env), electricBlue.copy(alpha = 0.32f * env), Color.Transparent),
                center = origin,
                radius = muzzleR
            ),
            radius = muzzleR,
            center = origin,
            blendMode = BlendMode.Plus
        )

        // GIANT Spherical Impact Detonation at top-left target!
        if (bp > 0.18f) {
            val impactP = ((bp - 0.18f) / 0.82f).coerceIn(0f, 1f)
            val impactR = (75f + 220f * impactP.pow(0.55f)).dp.toPx()
            val impactAlpha = (1f - impactP.pow(1.65f)) * 0.95f * visibilityAlpha
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(
                        Color.White.copy(alpha = impactAlpha),
                        cyan.copy(alpha = impactAlpha * 0.78f),
                        electricBlue.copy(alpha = impactAlpha * 0.40f),
                        Color.Transparent
                    ),
                    center = target,
                    radius = impactR
                ),
                radius = impactR,
                center = target,
                blendMode = BlendMode.Plus
            )
            // Triple expanding impact shockwaves
            for (wIdx in 0..2) {
                val wr = impactR * (0.95f - wIdx * 0.22f)
                drawCircle(
                    color = (if (wIdx == 0) Color.White else cyan).copy(alpha = impactAlpha * (0.85f - wIdx * 0.2f)),
                    radius = wr,
                    center = target,
                    style = Stroke(width = (7.5f * (1f - impactP) + 1.8f).dp.toPx()),
                    blendMode = BlendMode.Plus
                )
            }
        }
    }
}

/**
 * 2. HAKAI (Lord Beerus — God of Destruction):
 * - ZERO beam, ZERO concussive explosion — pure eerie void erasure!
 * - Charge: World darkens into abyssal purple-black void; massive swirling Black-Hole Destruction
 *   Sphere manifests dead-center with pitch-black core, blazing stark-white & ultraviolet-magenta
 *   outline, gravitational lensing rings, and jagged purple-white REALITY FRACTURE CRACKS spider-webbing outward!
 * - Erasure: Black hole snaps to a razor pinpoint -> thick Entropic Erasure Wave sweeps edge-to-edge ->
 *   12 blazing reality shatter cracks split the screen and 110 glowing purple/magenta/white geometric
 *   diamond/pixel Hakai dust shards break free across the ENTIRE screen and float serenely UPWARD!
 */
private fun DrawScope.drawHakaiSequence(
    progress: Float,
    blastStart: Float,
    visibilityAlpha: Float
) {
    val w = size.width
    val h = size.height
    val maxDim = hypot(w, h)
    val violet = Color(0xFFB517FF)
    val hotMagenta = Color(0xFFFF1E8A)
    val deepAbyss = Color(0xFF0A0016)
    val palmCenter = Offset(w * 0.50f, h * 0.44f)

    if (progress < blastStart) {
        val p = (progress / blastStart).coerceIn(0f, 1f)
        val breathe = 0.88f + 0.12f * sin((progress * 14f * PI).toDouble()).toFloat()

        // Heavy ominous abyssal void dimming so purple-black erasure feels chilling & theatrical
        drawRect(color = deepAbyss.copy(alpha = (0.24f + 0.42f * p) * visibilityAlpha), size = size)
        drawPerimeterGlow(violet, hotMagenta, (0.35f + 0.85f * p) * visibilityAlpha, (30f + 24f * p).dp.toPx())

        // 8 Jagged Glowing Purple-White Reality Fracture Cracks growing slowly outward from center
        if (p > 0.22f) {
            val crackP = ((p - 0.22f) / 0.78f).coerceIn(0f, 1f)
            for (c in 0 until 8) {
                val angle = c * (2.0 * PI / 8.0) + 0.35
                val crackLen = maxDim * 0.58f * crackP.pow(0.85f) * (0.70f + (c % 3) * 0.16f)
                drawJaggedArc(
                    start = palmCenter,
                    angleRad = angle,
                    lengthPx = crackLen,
                    seed = 700 + c * 43,
                    glowColor = violet,
                    coreColor = Color.White,
                    alpha = (0.30f + 0.65f * crackP) * visibilityAlpha,
                    thicknessScale = 1.4f
                )
            }
        }

        // Counter-rotating warped gravitational lensing rings around the Hakai black hole
        for (r in 0..2) {
            val deg = progress * (if (r % 2 == 0) 210f else -165f) + r * 60f
            val rw = (82f + 72f * p).dp.toPx()
            val rh = rw * (0.38f + r * 0.12f)
            rotate(degrees = deg, pivot = palmCenter) {
                drawOval(
                    color = (if (r == 0) hotMagenta else violet).copy(alpha = (0.45f + 0.45f * p) * visibilityAlpha),
                    topLeft = Offset(palmCenter.x - rw / 2f, palmCenter.y - rh / 2f),
                    size = Size(rw, rh),
                    style = Stroke(width = (3.0f + 1.8f * p).dp.toPx()),
                    blendMode = BlendMode.Plus
                )
            }
        }

        // Massive glowing ultraviolet outer halo around pitch-black void sphere
        val outerR = (76f + 86f * p * breathe).dp.toPx()
        val coreR = (26f + 34f * p).dp.toPx()
        drawCircle(
            brush = Brush.radialGradient(
                listOf(
                    violet.copy(alpha = (0.75f + 0.25f * p) * visibilityAlpha),
                    hotMagenta.copy(alpha = (0.42f + 0.32f * p) * visibilityAlpha),
                    Color.Transparent
                ),
                center = palmCenter,
                radius = outerR
            ),
            radius = outerR,
            center = palmCenter,
            blendMode = BlendMode.Plus
        )
        // Pitch-black void core (regular blend mode eats the light behind it!)
        drawCircle(
            color = Color(0xFF05000A).copy(alpha = (0.92f + 0.08f * p) * visibilityAlpha),
            radius = coreR,
            center = palmCenter
        )
        // Blazing stark-white & magenta event-horizon contour ring
        drawCircle(
            color = Color.White.copy(alpha = (0.75f + 0.25f * p) * visibilityAlpha),
            radius = coreR * 1.05f,
            center = palmCenter,
            style = Stroke(width = (2.8f + 1.8f * p).dp.toPx()),
            blendMode = BlendMode.Plus
        )
        drawCircle(
            color = hotMagenta.copy(alpha = (0.65f + 0.35f * p) * visibilityAlpha),
            radius = coreR * 1.24f,
            center = palmCenter,
            style = Stroke(width = 4.2.dp.toPx()),
            blendMode = BlendMode.Plus
        )
    } else {
        // RELEASE: Reality Shatters + Entropic Erasure Wave + 110 Glowing Geometric Hakai Dust Tiles Drifting UP!
        val bp = ((progress - blastStart) / (1f - blastStart).coerceAtLeast(0.01f)).coerceIn(0f, 1f)
        val env = (1f - bp.pow(1.7f)).coerceIn(0f, 1f) * visibilityAlpha

        // Deep eerie void screen atmosphere
        drawRect(color = deepAbyss.copy(alpha = 0.56f * env), size = size)
        drawPerimeterGlow(violet, hotMagenta, env * 1.45f, 48.dp.toPx())

        // 12 Full-screen jagged purple-white reality shatter cracks flashing & dissolving!
        if (bp < 0.65f) {
            val crackFade = (1f - bp / 0.65f).pow(1.2f) * visibilityAlpha
            for (c in 0 until 12) {
                val angle = c * (2.0 * PI / 12.0) + 0.18
                drawJaggedArc(
                    start = palmCenter,
                    angleRad = angle,
                    lengthPx = maxDim * 0.92f * (0.65f + 0.35f * bp),
                    seed = 900 + c * 53,
                    glowColor = if (c % 2 == 0) violet else hotMagenta,
                    coreColor = Color.White,
                    alpha = 0.88f * crackFade,
                    thicknessScale = 1.65f
                )
            }
        }

        // Thick expanding entropic erasure shock-ring (stark white razor leading edge + wide purple void wake)
        val waveR = maxDim * 0.98f * bp.pow(0.72f)
        drawCircle(
            color = violet.copy(alpha = 0.72f * env),
            radius = waveR,
            center = palmCenter,
            style = Stroke(width = (32f * (1f - bp * 0.45f)).dp.toPx()),
            blendMode = BlendMode.Plus
        )
        drawCircle(
            color = hotMagenta.copy(alpha = 0.60f * env),
            radius = waveR * 0.96f,
            center = palmCenter,
            style = Stroke(width = 10.dp.toPx()),
            blendMode = BlendMode.Plus
        )
        drawCircle(
            color = Color.White.copy(alpha = 0.95f * env),
            radius = waveR,
            center = palmCenter,
            style = Stroke(width = 3.5.dp.toPx()),
            blendMode = BlendMode.Plus
        )

        // Central black hole imploding cleanly into pinpoint erasure
        if (bp < 0.36f) {
            val collapse = 1f - (bp / 0.36f)
            val r = 64.dp.toPx() * collapse
            drawCircle(color = Color(0xFF040008).copy(alpha = 0.96f * collapse * visibilityAlpha), radius = r, center = palmCenter)
            drawCircle(
                color = Color.White.copy(alpha = 0.95f * collapse * visibilityAlpha),
                radius = r * 1.08f,
                center = palmCenter,
                style = Stroke(width = 3.2.dp.toPx()),
                blendMode = BlendMode.Plus
            )
        }

        // 110 Iconic Glowing Geometric Hakai Disintegration Dust Tiles breaking free & floating UPWARD!
        val particleCount = 110
        for (i in 0 until particleCount) {
            val baseX = (((i * 0.371f + 0.05f) % 0.92f) + 0.04f) * w
            val baseY = (((i * 0.619f + 0.08f) % 0.86f) + 0.08f) * h
            val distFromPalm = hypot(baseX - palmCenter.x, baseY - palmCenter.y)
            val waveReachedAt = (distFromPalm / (maxDim * 0.98f)).coerceIn(0f, 0.65f)

            if (bp > waveReachedAt) {
                val life = ((bp - waveReachedAt) / (1f - waveReachedAt).coerceAtLeast(0.18f)).coerceIn(0f, 1f)
                val risePx = life.pow(1.05f) * (110f + (i % 6) * 32f).dp.toPx()
                val driftX = sin((life * 4.2f + i).toDouble()).toFloat() * 18.dp.toPx()
                val px = baseX + driftX
                val py = baseY - risePx

                val twinkle = 0.50f + 0.50f * sin((bp * 32f + i * 1.9f).toDouble()).toFloat()
                val pAlpha = sin((life * PI).toDouble()).toFloat().coerceIn(0f, 1f) * twinkle * visibilityAlpha
                val pSize = (4.8f + (i % 5) * 2.4f).dp.toPx() * (1f - life * 0.50f)
                val pColor = when (i % 3) {
                    0 -> violet
                    1 -> hotMagenta
                    else -> Color.White
                }

                rotate(degrees = 45f + life * 120f * (if (i % 2 == 0) 1f else -1f), pivot = Offset(px, py)) {
                    drawRect(
                        color = pColor.copy(alpha = pAlpha),
                        topLeft = Offset(px - pSize / 2f, py - pSize / 2f),
                        size = Size(pSize, pSize),
                        blendMode = BlendMode.Plus
                    )
                }
                if (i % 2 == 0) {
                    drawCircle(
                        color = violet.copy(alpha = pAlpha * 0.45f),
                        radius = pSize * 2.2f,
                        center = Offset(px, py),
                        blendMode = BlendMode.Plus
                    )
                }
            }
        }
    }
}

/**
 * 3. SOLAR FLARE / TAIYOKEN (Tien / Goku):
 * - NO projectile beam — pure blinding spherical light warfare!
 * - Charge: Two blazing 8-point golden temple stars race inward from left & right into the forehead
 *   leaving glowing golden trails and locking into an incandescent diamond star.
 * - Release: INSTANTANEOUS FULL-SCREEN BLINDING WHITE-OUT SUPERNOVA + 24 bold tapered sunburst
 *   god-rays spinning 360° across the entire viewport + blinding horizontal anamorphic solar flare
 *   bar + prismatic rainbow lens-flare bokeh rings!
 */
private fun DrawScope.drawSolarFlareSequence(
    progress: Float,
    blastStart: Float,
    visibilityAlpha: Float,
    reusablePath: Path
) {
    val w = size.width
    val h = size.height
    val maxDim = hypot(w, h)
    val solarGold = Color(0xFFFFD54F)
    val amber = Color(0xFFFFAB00)
    val warmWhite = Color(0xFFFFFDE7)
    val center = Offset(w * 0.50f, h * 0.28f)

    if (progress < blastStart) {
        val p = (progress / blastStart).coerceIn(0f, 1f)
        val spread = w * 0.34f * (1f - p.pow(1.45f))
        val leftStar = Offset(center.x - spread, center.y)
        val rightStar = Offset(center.x + spread, center.y)

        drawPerimeterGlow(solarGold, warmWhite, (0.35f + 0.75f * p) * visibilityAlpha, 30.dp.toPx())

        // Glowing golden convergence trails behind each temple star
        drawLine(
            brush = Brush.horizontalGradient(listOf(Color.Transparent, solarGold.copy(alpha = 0.75f * p * visibilityAlpha)), startX = 0f, endX = leftStar.x),
            start = Offset(0f, center.y),
            end = leftStar,
            strokeWidth = (4f + 4f * p).dp.toPx(),
            blendMode = BlendMode.Plus
        )
        drawLine(
            brush = Brush.horizontalGradient(listOf(solarGold.copy(alpha = 0.75f * p * visibilityAlpha), Color.Transparent), startX = rightStar.x, endX = w),
            start = rightStar,
            end = Offset(w, center.y),
            strokeWidth = (4f + 4f * p).dp.toPx(),
            blendMode = BlendMode.Plus
        )

        // Blazing 8-point golden temple star glints
        for (star in listOf(leftStar, rightStar)) {
            val r = (34f + 56f * p).dp.toPx()
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(Color.White.copy(alpha = (0.85f + 0.15f * p) * visibilityAlpha), solarGold.copy(alpha = 0.72f * visibilityAlpha), Color.Transparent),
                    center = star,
                    radius = r
                ),
                radius = r,
                center = star,
                blendMode = BlendMode.Plus
            )
            val needle = (52f + 84f * p).dp.toPx()
            for (k in 0..3) {
                val a = k * (PI / 4.0) + p * 0.6
                val len = if (k % 2 == 0) needle else needle * 0.58f
                val dx = cos(a).toFloat() * len
                val dy = sin(a).toFloat() * len
                drawLine(
                    color = Color.White.copy(alpha = (0.75f + 0.25f * p) * visibilityAlpha),
                    start = Offset(star.x - dx, star.y - dy),
                    end = Offset(star.x + dx, star.y + dy),
                    strokeWidth = (if (k % 2 == 0) 3.4f else 2.0f).dp.toPx(),
                    cap = StrokeCap.Round,
                    blendMode = BlendMode.Plus
                )
            }
        }
    } else {
        // RELEASE: INSTANTANEOUS FULL-SCREEN BLINDING WHITE-OUT + 24 TAPERED SUNBURST GOD-RAYS + PRISMATIC LENS FLARES!
        val bp = ((progress - blastStart) / (1f - blastStart).coerceAtLeast(0.01f)).coerceIn(0f, 1f)
        val whiteoutAlpha = (1f - (bp / 0.30f).coerceIn(0f, 1f)).pow(1.25f) * 0.94f * visibilityAlpha
        val glowEnv = (1f - bp.pow(1.30f)).coerceIn(0f, 1f) * visibilityAlpha

        // 1. 24 Bold Tapered Triangular Sunburst God-Rays spinning 360° across the ENTIRE screen!
        val rayCount = 24
        val rayRadius = maxDim * (0.65f + 0.55f * bp.pow(0.4f))
        for (i in 0 until rayCount) {
            val baseAngle = (i.toFloat() / rayCount) * (2f * PI.toFloat()) + bp * 0.65f
            val halfSpread = if (i % 2 == 0) 0.068f else 0.036f
            val rLen = if (i % 2 == 0) rayRadius else rayRadius * 0.78f
            val p1 = Offset(center.x + cos(baseAngle - halfSpread) * rLen, center.y + sin(baseAngle - halfSpread) * rLen)
            val p2 = Offset(center.x + cos(baseAngle + halfSpread) * rLen, center.y + sin(baseAngle + halfSpread) * rLen)

            reusablePath.reset()
            reusablePath.moveTo(center.x, center.y)
            reusablePath.lineTo(p1.x, p1.y)
            reusablePath.lineTo(p2.x, p2.y)
            reusablePath.close()

            val rayAlpha = (if (i % 2 == 0) 0.62f else 0.38f) * glowEnv
            drawPath(
                path = reusablePath,
                brush = Brush.radialGradient(
                    listOf(Color.White.copy(alpha = rayAlpha * 1.3f), solarGold.copy(alpha = rayAlpha * 0.72f), Color.Transparent),
                    center = center,
                    radius = rLen
                ),
                blendMode = BlendMode.Plus
            )
        }

        // 2. Blinding full-screen white-out flash (regular alpha so it genuinely flashes white like the anime!)
        if (whiteoutAlpha > 0.01f) {
            drawRect(
                color = warmWhite.copy(alpha = whiteoutAlpha),
                size = size
            )
        }

        // 3. Radiant golden-white blinding core halo
        drawCircle(
            brush = Brush.radialGradient(
                listOf(
                    Color.White.copy(alpha = 0.98f * glowEnv),
                    warmWhite.copy(alpha = 0.78f * glowEnv),
                    solarGold.copy(alpha = 0.45f * glowEnv),
                    Color.Transparent
                ),
                center = center,
                radius = maxDim * 0.62f
            ),
            radius = maxDim * 0.62f,
            center = center,
            blendMode = BlendMode.Plus
        )

        // 4. Blazing horizontal anamorphic solar flare bar cutting edge-to-edge
        drawLine(
            brush = Brush.horizontalGradient(
                listOf(
                    Color.Transparent,
                    amber.copy(alpha = 0.78f * glowEnv),
                    Color.White.copy(alpha = 0.98f * glowEnv),
                    amber.copy(alpha = 0.78f * glowEnv),
                    Color.Transparent
                )
            ),
            start = Offset(0f, center.y),
            end = Offset(w, center.y),
            strokeWidth = (24f * glowEnv + 3f).dp.toPx(),
            blendMode = BlendMode.Plus
        )

        // 5. Prismatic rainbow-gold lens-flare bokeh rings drifting diagonally as retinal flash clears
        val flareColors = listOf(Color(0xFFFFF59D), Color(0xFF80DEEA), Color(0xFFFFAB91), Color(0xFFFFD54F))
        for (f in flareColors.indices) {
            val tFlare = 0.25f + f * 0.24f + bp * 0.14f
            val fx = center.x + (w * 0.36f) * (tFlare - 0.3f) * (if (f % 2 == 0) 1f else -0.8f)
            val fy = center.y + h * 0.62f * tFlare
            val fr = (24f + f * 16f).dp.toPx()
            drawCircle(
                color = flareColors[f].copy(alpha = 0.42f * glowEnv),
                radius = fr,
                center = Offset(fx, fy),
                style = Stroke(width = 4.dp.toPx()),
                blendMode = BlendMode.Plus
            )
            drawCircle(
                color = flareColors[f].copy(alpha = 0.16f * glowEnv),
                radius = fr * 0.85f,
                center = Offset(fx, fy),
                blendMode = BlendMode.Plus
            )
        }

        // 6. Dual blinding spherical shockwaves expanding edge-to-edge
        for (ring in 0..1) {
            val rp = ((bp - ring * 0.12f) / 0.76f).coerceIn(0f, 1f)
            if (rp > 0f && rp < 1f) {
                val r = maxDim * 0.98f * rp.pow(0.60f)
                val a = (1f - rp).pow(1.3f) * 0.85f * visibilityAlpha
                drawCircle(
                    color = (if (ring == 0) Color.White else solarGold).copy(alpha = a),
                    radius = r,
                    center = center,
                    style = Stroke(width = (12f * (1f - rp) + 2f).dp.toPx()),
                    blendMode = BlendMode.Plus
                )
            }
        }
    }
}

/**
 * 4. FINAL FLASH (Vegeta):
 * - Charge: Storm-dark atmosphere with TWO COLOSSAL golden suns stretched wide apart on the far-left &
 *   far-right screen edges, chained together by 6 violent Super Saiyan electric blue & gold lightning bolts
 *   snapping across the ENTIRE screen width, then SLAMMING violently together at bottom-center!
 * - Release: APOCALYPTIC SCREEN-WIDE VERTICAL GOLDEN-NEON TORRENT (75% of screen width!) tearing straight
 *   UPWARD from bottom to top, flanked by furious electric blue & gold Super Saiyan lightning snakes!
 */
private fun DrawScope.drawFinalFlashSequence(
    progress: Float,
    blastStart: Float,
    visibilityAlpha: Float
) {
    val w = size.width
    val h = size.height
    val gold = Color(0xFFFFD600)
    val neonYellow = Color(0xFFEEFF41)
    val ssjBlue = Color(0xFF00E5FF)
    val stormDark = Color(0xFF0E0B02)

    if (progress < blastStart) {
        val p = (progress / blastStart).coerceIn(0f, 1f)
        // Stay wide apart charging massively, then slam violently together in final 18%!
        val converge = ((p - 0.82f) / 0.18f).coerceIn(0f, 1f).pow(2.2f)
        val palmY = h * (0.48f + 0.36f * converge)
        val leftPalm = Offset(w * (0.06f + 0.44f * converge), palmY)
        val rightPalm = Offset(w * (0.94f - 0.44f * converge), palmY)
        val flicker = 0.84f + 0.16f * sin((progress * 52f * PI).toDouble()).toFloat()

        // Stormy sky darken + occasional bright lightning flash strobe!
        val strobe = if (sin((progress * 68f).toDouble()) > 0.88) 0.18f * p else 0f
        drawRect(color = stormDark.copy(alpha = (0.20f + 0.34f * p) * visibilityAlpha), size = size)
        if (strobe > 0f) {
            drawRect(color = gold.copy(alpha = strobe * visibilityAlpha), size = size, blendMode = BlendMode.Plus)
        }
        drawPerimeterGlow(gold, ssjBlue, (0.45f + 0.85f * p) * visibilityAlpha, (30f + 26f * p).dp.toPx())

        // TWO COLOSSAL Golden Palm Energy Suns on left & right edges
        val orbR = (58f + 78f * p * flicker).dp.toPx()
        for (palm in listOf(leftPalm, rightPalm)) {
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(
                        Color.White.copy(alpha = (0.85f + 0.15f * p) * visibilityAlpha),
                        neonYellow.copy(alpha = (0.72f + 0.24f * p) * visibilityAlpha),
                        gold.copy(alpha = (0.55f + 0.30f * p) * visibilityAlpha),
                        Color.Transparent
                    ),
                    center = palm,
                    radius = orbR
                ),
                radius = orbR,
                center = palm,
                blendMode = BlendMode.Plus
            )
            // Golden orbiting plasma rings on each palm
            drawCircle(
                color = gold.copy(alpha = (0.55f + 0.40f * p) * visibilityAlpha),
                radius = orbR * 0.68f,
                center = palm,
                style = Stroke(width = 3.2.dp.toPx()),
                blendMode = BlendMode.Plus
            )
        }

        // 5 Violent Super Saiyan Electric Blue & Gold Lightning Bolts chaining across the ENTIRE screen!
        val boltSeed = (progress * 36f).toInt()
        for (chain in 0 until 5) {
            val isBlue = chain % 2 == 1
            drawConnectingLightning(
                start = leftPalm,
                end = rightPalm,
                segments = 9,
                jitterPx = (28f + chain * 14f + 20f * p).dp.toPx(),
                seed = boltSeed * (17 + chain * 6) + chain * 31,
                glowColor = if (isBlue) ssjBlue else gold,
                coreColor = Color.White,
                alpha = (0.52f + 0.46f * p) * visibilityAlpha,
                thicknessScale = 1.45f
            )
        }

        // Impact cross-flare the exact instant the two palms slam together!
        if (converge > 0.65f) {
            val clash = ((converge - 0.65f) / 0.35f).coerceIn(0f, 1f)
            val center = Offset(w * 0.5f, palmY)
            drawLine(
                color = Color.White.copy(alpha = 0.95f * clash * visibilityAlpha),
                start = Offset(0f, center.y),
                end = Offset(w, center.y),
                strokeWidth = (18f * clash).dp.toPx(),
                blendMode = BlendMode.Plus
            )
        }
    } else {
        // RELEASE: APOCALYPTIC 75%-SCREEN-WIDE VERTICAL GOLDEN-NEON TORRENT BLASTING STRAIGHT UP!
        val bp = ((progress - blastStart) / (1f - blastStart).coerceAtLeast(0.01f)).coerceIn(0f, 1f)
        val env = blastFadeEnvelope(bp) * visibilityAlpha
        val reach = (bp / 0.14f).coerceIn(0f, 1f)
        val launchBase = Offset(w * 0.50f, h * 0.94f)
        val topY = h * (0.94f - 1.04f * reach)
        val tremble = 0.88f + 0.12f * sin((bp * 54f * PI).toDouble()).toFloat()

        drawRect(color = stormDark.copy(alpha = 0.48f * env), size = size)
        drawPerimeterGlow(gold, ssjBlue, env * 1.45f, 48.dp.toPx())

        // Colossal widening golden-yellow torrent occupying ~75% of screen width!
        val torrentW = w * (0.64f + 0.20f * bp) * tremble * (0.60f + 0.40f * env)
        val torrentH = (launchBase.y - topY).coerceAtLeast(1f)

        // Outer roaring golden-yellow plasma walls
        drawRect(
            brush = Brush.horizontalGradient(
                colors = listOf(
                    Color.Transparent,
                    gold.copy(alpha = 0.65f * env),
                    neonYellow.copy(alpha = 0.82f * env),
                    Color.White.copy(alpha = 0.95f * env),
                    neonYellow.copy(alpha = 0.82f * env),
                    gold.copy(alpha = 0.65f * env),
                    Color.Transparent
                ),
                startX = launchBase.x - torrentW * 0.65f,
                endX = launchBase.x + torrentW * 0.65f
            ),
            topLeft = Offset(launchBase.x - torrentW * 0.65f, topY),
            size = Size(torrentW * 1.30f, torrentH),
            blendMode = BlendMode.Plus
        )

        // Blinding pure white-gold central energy pillar
        drawRect(
            brush = Brush.horizontalGradient(
                colors = listOf(
                    Color.Transparent,
                    Color.White.copy(alpha = 0.92f * env),
                    Color.White.copy(alpha = 0.98f * env),
                    Color.White.copy(alpha = 0.92f * env),
                    Color.Transparent
                ),
                startX = launchBase.x - torrentW * 0.28f,
                endX = launchBase.x + torrentW * 0.28f
            ),
            topLeft = Offset(launchBase.x - torrentW * 0.28f, topY),
            size = Size(torrentW * 0.56f, torrentH),
            blendMode = BlendMode.Plus
        )

        // 18 Furious Upward-Blasting Golden & White Speed Streaks ripping vertically across screen!
        for (i in 0 until 18) {
            val sx = w * (((i * 0.193f + 0.04f) % 0.92f) + 0.04f)
            val cycle = (bp * (3.6f + (i % 3) * 0.7f) + i * 0.137f) % 1f
            val yStart = h * (1.05f - cycle * 1.15f)
            val yEnd = yStart - (80f + (i % 4) * 35f).dp.toPx()
            val sAlpha = sin((cycle * PI).toDouble()).toFloat().coerceIn(0f, 1f) * 0.72f * env
            drawLine(
                color = (if (i % 3 == 0) Color.White else if (i % 3 == 1) neonYellow else ssjBlue).copy(alpha = sAlpha),
                start = Offset(sx, yStart),
                end = Offset(sx, yEnd),
                strokeWidth = (2.2f + (i % 3) * 1.4f).dp.toPx(),
                cap = StrokeCap.Round,
                blendMode = BlendMode.Plus
            )
        }

        // Violent Super Saiyan Electric Blue & Golden Lightning Snakes whipping up both sides of the torrent!
        val boltSeed = (bp * 40f).toInt()
        for (side in listOf(-1f, 1f)) {
            val edgeX = launchBase.x + side * torrentW * 0.36f
            drawConnectingLightning(
                start = Offset(edgeX, launchBase.y),
                end = Offset(edgeX + side * 34.dp.toPx(), topY),
                segments = 10,
                jitterPx = 30.dp.toPx(),
                seed = boltSeed * 19 + if (side > 0) 5 else 11,
                glowColor = ssjBlue,
                coreColor = Color.White,
                alpha = 0.92f * env,
                thicknessScale = 1.6f
            )
            drawConnectingLightning(
                start = Offset(edgeX - side * 18.dp.toPx(), launchBase.y),
                end = Offset(edgeX - side * 12.dp.toPx(), topY),
                segments = 9,
                jitterPx = 24.dp.toPx(),
                seed = boltSeed * 29 + if (side > 0) 13 else 23,
                glowColor = gold,
                coreColor = Color.White,
                alpha = 0.85f * env,
                thicknessScale = 1.4f
            )
        }

        // Blazing bottom-center launch flare dome
        val baseFlareR = (155f * tremble).dp.toPx()
        drawCircle(
            brush = Brush.radialGradient(
                listOf(Color.White.copy(alpha = 0.98f * env), neonYellow.copy(alpha = 0.78f * env), gold.copy(alpha = 0.45f * env), Color.Transparent),
                center = launchBase,
                radius = baseFlareR
            ),
            radius = baseFlareR,
            center = launchBase,
            blendMode = BlendMode.Plus
        )
    }
}

/**
 * 5. SPIRIT BOMB / GENKI DAMA (Goku):
 * - Charge: Twilight-indigo sky dim as 68 shimmering pastel-blue, aqua, and starlight life-energy
 *   wisps & light ribbons stream UPWARD from across the entire bottom of the screen into a COLOSSAL
 *   heartbeat-pulsing overhead azure celestial sphere filling the upper screen!
 * - Release: The massive celestial orb DESCENDS heavily down the screen trailing a bright sky-blue
 *   aurora wake and crushing wind arcs -> erupts into a FULL-SCREEN IRIDESCENT PURIFYING SUPERNOVA!
 */
private fun DrawScope.drawSpiritBombSequence(
    progress: Float,
    blastStart: Float,
    visibilityAlpha: Float
) {
    val w = size.width
    val h = size.height
    val maxDim = hypot(w, h)
    val azure = Color(0xFF2979FF)
    val skyBlue = Color(0xFF80D8FF)
    val pastelAqua = Color(0xFF64FFDA)
    val twilightIndigo = Color(0xFF040A1E)
    val skyOrigin = Offset(w * 0.50f, h * 0.19f)

    if (progress < blastStart) {
        val p = (progress / blastStart).coerceIn(0f, 1f)
        val heartbeat = 0.90f + 0.10f * sin((progress * 11f * PI).toDouble()).toFloat()

        drawRect(color = twilightIndigo.copy(alpha = (0.20f + 0.32f * p) * visibilityAlpha), size = size)
        drawPerimeterGlow(azure, pastelAqua, (0.32f + 0.72f * p) * visibilityAlpha, (26f + 22f * p).dp.toPx())

        // 68 shimmering life-energy wisps & rising light streaks flowing from the bottom Earth up into the Spirit Bomb!
        val wispCount = 68
        for (i in 0 until wispCount) {
            val cycle = (progress * (1.6f + (i % 5) * 0.25f) + i * 0.097f) % 1f
            val startX = (((i * 0.279f) % 0.94f) + 0.03f) * w
            val startY = h * (1.02f - (i % 4) * 0.10f)
            val ease = cycle.pow(1.30f)
            val prevEase = (cycle - 0.055f).coerceAtLeast(0f).pow(1.30f)
            val swayAmp = ((i % 2 * 2 - 1) * (28f + (i % 3) * 18f)).dp.toPx()

            val wx = startX + (skyOrigin.x - startX) * ease + sin((cycle * PI).toDouble()).toFloat() * swayAmp
            val wy = startY + (skyOrigin.y - startY) * ease
            val prevX = startX + (skyOrigin.x - startX) * prevEase + sin(((cycle - 0.055f).coerceAtLeast(0f) * PI).toDouble()).toFloat() * swayAmp
            val prevY = startY + (skyOrigin.y - startY) * prevEase

            val wAlpha = sin((cycle * PI).toDouble()).toFloat().coerceIn(0f, 1f) * (0.55f + 0.45f * p) * visibilityAlpha
            val wColor = when (i % 3) {
                0 -> pastelAqua
                1 -> skyBlue
                else -> Color.White
            }
            val r = (2.4f + (i % 3) * 1.2f).dp.toPx()

            // Glowing rising ribbon tail
            drawLine(
                color = wColor.copy(alpha = wAlpha * 0.65f),
                start = Offset(prevX, prevY),
                end = Offset(wx, wy),
                strokeWidth = r * 1.2f,
                cap = StrokeCap.Round,
                blendMode = BlendMode.Plus
            )
            drawCircle(color = Color.White.copy(alpha = wAlpha), radius = r, center = Offset(wx, wy), blendMode = BlendMode.Plus)
        }

        // COLOSSAL swelling overhead Spirit Bomb sphere (up to 160dp!)
        val bombRPx = (48f + 112f * p.pow(1.05f)).dp.toPx() * heartbeat
        drawCircle(
            brush = Brush.radialGradient(
                listOf(
                    Color.White.copy(alpha = (0.88f + 0.12f * p) * visibilityAlpha),
                    skyBlue.copy(alpha = (0.76f + 0.20f * p) * visibilityAlpha),
                    azure.copy(alpha = (0.52f + 0.25f * p) * visibilityAlpha),
                    pastelAqua.copy(alpha = 0.22f * visibilityAlpha),
                    Color.Transparent
                ),
                center = skyOrigin,
                radius = bombRPx * 1.48f
            ),
            radius = bombRPx * 1.48f,
            center = skyOrigin,
            blendMode = BlendMode.Plus
        )
        drawCircle(
            color = Color.White.copy(alpha = (0.75f + 0.22f * p) * visibilityAlpha),
            radius = bombRPx * 0.56f,
            center = skyOrigin,
            blendMode = BlendMode.Plus
        )
        // Twin swirling celestial energy meridians around the orb
        for (m in 0..1) {
            rotate(degrees = progress * (if (m == 0) 140f else -110f) + m * 60f, pivot = skyOrigin) {
                drawOval(
                    color = pastelAqua.copy(alpha = (0.45f + 0.40f * p) * visibilityAlpha),
                    topLeft = Offset(skyOrigin.x - bombRPx * 0.92f, skyOrigin.y - bombRPx * 0.34f),
                    size = Size(bombRPx * 1.84f, bombRPx * 0.68f),
                    style = Stroke(width = 3.2.dp.toPx()),
                    blendMode = BlendMode.Plus
                )
            }
        }
    } else {
        // RELEASE: Colossal Orb DESCENDS heavily -> Purifying Full-Screen Iridescent Supernova!
        val bp = ((progress - blastStart) / (1f - blastStart).coerceAtLeast(0.01f)).coerceIn(0f, 1f)
        val impactPoint = Offset(w * 0.50f, h * 0.64f)

        if (bp < 0.42f) {
            // Heavy crushing descent phase
            val dp = (bp / 0.42f).coerceIn(0f, 1f)
            val orbCenter = Offset(w * 0.50f, skyOrigin.y + (impactPoint.y - skyOrigin.y) * dp.pow(1.45f))
            val orbRPx = (158f + 18f * sin((dp * 14f * PI).toDouble()).toFloat()).dp.toPx()

            drawRect(color = twilightIndigo.copy(alpha = 0.45f * visibilityAlpha), size = size)
            drawPerimeterGlow(azure, pastelAqua, (0.95f + 0.35f * dp) * visibilityAlpha, 42.dp.toPx())

            // Broad celestial aurora trail behind the falling Spirit Bomb
            drawLine(
                brush = Brush.verticalGradient(
                    listOf(Color.Transparent, azure.copy(alpha = 0.48f * visibilityAlpha), skyBlue.copy(alpha = 0.68f * visibilityAlpha)),
                    startY = 0f,
                    endY = orbCenter.y
                ),
                start = Offset(w * 0.50f, 0f),
                end = orbCenter,
                strokeWidth = orbRPx * 1.25f,
                cap = StrokeCap.Round,
                blendMode = BlendMode.Plus
            )

            // Colossal descending glowing sphere
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(
                        Color.White.copy(alpha = 0.98f * visibilityAlpha),
                        skyBlue.copy(alpha = 0.85f * visibilityAlpha),
                        azure.copy(alpha = 0.55f * visibilityAlpha),
                        Color.Transparent
                    ),
                    center = orbCenter,
                    radius = orbRPx * 1.45f
                ),
                radius = orbRPx * 1.45f,
                center = orbCenter,
                blendMode = BlendMode.Plus
            )
            // Crushing atmospheric bow-shockwave arcs curling beneath the falling sphere!
            for (arc in 0..1) {
                val aw = orbRPx * (1.85f + arc * 0.35f)
                val ah = orbRPx * (0.72f + arc * 0.16f)
                drawArc(
                    color = (if (arc == 0) Color.White else pastelAqua).copy(alpha = 0.78f * visibilityAlpha),
                    startAngle = 18f,
                    sweepAngle = 144f,
                    useCenter = false,
                    topLeft = Offset(orbCenter.x - aw / 2f, orbCenter.y + orbRPx * 0.38f - ah / 2f),
                    size = Size(aw, ah),
                    style = Stroke(width = (5.5f - arc * 2f).dp.toPx(), cap = StrokeCap.Round),
                    blendMode = BlendMode.Plus
                )
            }
        } else {
            // CATACLYSMIC FULL-SCREEN IRIDESCENT PURIFYING SUPERNOVA!
            val np = ((bp - 0.42f) / 0.58f).coerceIn(0f, 1f)
            val novaEnv = (1f - np.pow(1.45f)).coerceIn(0f, 1f) * visibilityAlpha
            val novaR = 140.dp.toPx() + maxDim * 1.05f * np.pow(0.62f)

            // Brief blinding azure-white peak flash right at impact
            if (np < 0.22f) {
                val f = (1f - np / 0.22f).pow(1.3f) * 0.72f * visibilityAlpha
                drawRect(color = Color(0xFFE1F5FE).copy(alpha = f), size = size)
            }
            drawPerimeterGlow(azure, pastelAqua, novaEnv * 1.45f, 48.dp.toPx())

            drawCircle(
                brush = Brush.radialGradient(
                    listOf(
                        Color.White.copy(alpha = 0.98f * novaEnv),
                        pastelAqua.copy(alpha = 0.78f * novaEnv),
                        skyBlue.copy(alpha = 0.56f * novaEnv),
                        azure.copy(alpha = 0.32f * novaEnv),
                        Color.Transparent
                    ),
                    center = impactPoint,
                    radius = novaR
                ),
                radius = novaR,
                center = impactPoint,
                blendMode = BlendMode.Plus
            )

            // 4 Giant Concentric Iridescent Shockwave Rings sweeping across the entire viewport
            for (ring in 0..3) {
                val rr = novaR * (0.98f - ring * 0.18f)
                val ringColor = when (ring % 3) {
                    0 -> Color.White
                    1 -> pastelAqua
                    else -> skyBlue
                }
                drawCircle(
                    color = ringColor.copy(alpha = (0.85f - ring * 0.14f) * novaEnv),
                    radius = rr,
                    center = impactPoint,
                    style = Stroke(width = (10f * (1f - np) + 2f).dp.toPx()),
                    blendMode = BlendMode.Plus
                )
            }

            // 56 Sparkling Starlight Flares radiating outward across the entire screen
            for (i in 0 until 56) {
                val angle = (i.toFloat() / 56f) * (2f * PI.toFloat()) + np * 0.45f
                val dist = maxDim * (0.12f + 0.90f * np.pow(0.70f)) * (0.55f + (i % 5) * 0.12f)
                val sx = impactPoint.x + cos(angle) * dist
                val sy = impactPoint.y + sin(angle) * dist
                val twinkle = 0.45f + 0.55f * sin((np * 28f + i * 2.1f).toDouble()).toFloat()
                val r = (2.8f + (i % 3) * 1.6f).dp.toPx()
                drawCircle(
                    color = (if (i % 2 == 0) Color.White else pastelAqua).copy(alpha = 0.95f * novaEnv * twinkle),
                    radius = r,
                    center = Offset(sx, sy),
                    blendMode = BlendMode.Plus
                )
                if (i % 4 == 0) {
                    drawCircle(
                        color = skyBlue.copy(alpha = 0.42f * novaEnv * twinkle),
                        radius = r * 3.0f,
                        center = Offset(sx, sy),
                        blendMode = BlendMode.Plus
                    )
                }
            }
        }
    }
}

/**
 * 6. GALICK GUN (Vegeta):
 * - Charge: Deep crimson-violet storm dim; aggressive staccato pulsing magenta & blood-crimson vortex
 *   at the FAR-LEFT crouched stance firing radial pressure rings and crimson-pink lightning spikes.
 * - Release: Blazing 115dp horizontal magenta-violet & crimson-core laser blasting straight across to
 *   the right, corkscrewed by TWO GIANT BOLD INTERTWINED PLASMA HELIX RIBBONS, colliding in an ICONIC
 *   DBZ BEAM-STRUGGLE CLASH SPHERE blazing with emerald-green, crimson & stark-white clash lightning!
 */
private fun DrawScope.drawGalickGunSequence(
    progress: Float,
    blastStart: Float,
    visibilityAlpha: Float
) {
    val w = size.width
    val h = size.height
    val violet = Color(0xFF9D4EDD)
    val hotPink = Color(0xFFFF2A9D)
    val crimson = Color(0xFFFF1744)
    val clashEmerald = Color(0xFF00E676)
    val deepPlum = Color(0xFF1A0018)
    val origin = Offset(w * 0.08f, h * 0.56f)
    val target = Offset(w * 0.86f, h * 0.36f)

    if (progress < blastStart) {
        val p = (progress / blastStart).coerceIn(0f, 1f)
        val staccato = 0.72f + 0.28f * abs(sin((progress * 28f * PI).toDouble())).toFloat()

        drawRect(color = deepPlum.copy(alpha = (0.22f + 0.34f * p) * visibilityAlpha), size = size)
        drawPerimeterGlow(violet, crimson, (0.40f + 0.85f * p) * staccato * visibilityAlpha, (28f + 22f * p).dp.toPx())

        // Staccato radial shock-pulses radiating off Vegeta's crouched left-side fingertips
        for (pulseIdx in 0..2) {
            val cycle = (progress * 3.2f + pulseIdx * 0.333f) % 1f
            val r = (180f * (1f - cycle.pow(1.25f)) + 18f).dp.toPx()
            val a = sin((cycle * PI).toDouble()).toFloat().coerceIn(0f, 1f) * (0.45f + 0.45f * p) * visibilityAlpha
            drawCircle(
                color = (if (pulseIdx % 2 == 0) hotPink else violet).copy(alpha = a),
                radius = r,
                center = origin,
                style = Stroke(width = (3.4f + 2.0f * p).dp.toPx()),
                blendMode = BlendMode.Plus
            )
        }

        // Giant volatile magenta-crimson sphere
        val orbR = (58f + 86f * p * staccato).dp.toPx()
        drawCircle(
            brush = Brush.radialGradient(
                listOf(
                    Color.White.copy(alpha = (0.85f + 0.15f * p) * visibilityAlpha),
                    hotPink.copy(alpha = (0.72f + 0.25f * p) * visibilityAlpha),
                    violet.copy(alpha = (0.50f + 0.28f * p) * visibilityAlpha),
                    crimson.copy(alpha = 0.25f * visibilityAlpha),
                    Color.Transparent
                ),
                center = origin,
                radius = orbR
            ),
            radius = orbR,
            center = origin,
            blendMode = BlendMode.Plus
        )

        // Fierce crimson-violet jagged lightning needles whipping far across screen
        val seedStep = (progress * 34f).toInt()
        for (b in 0 until 7) {
            val a = ((seedStep * 79 + b * 53) % 360) * (PI / 180.0)
            drawJaggedArc(
                start = origin,
                angleRad = a,
                lengthPx = (78f + 130f * p).dp.toPx(),
                seed = seedStep * 17 + b * 23,
                glowColor = if (b % 2 == 0) hotPink else crimson,
                coreColor = Color.White,
                alpha = (0.52f + 0.46f * p) * visibilityAlpha,
                thicknessScale = 1.4f
            )
        }
    } else {
        // RELEASE: Blazing 118dp Magenta-Crimson Laser + GIANT Double-Helix Plasma Ribbons + Beam-Struggle Clash!
        val bp = ((progress - blastStart) / (1f - blastStart).coerceAtLeast(0.01f)).coerceIn(0f, 1f)
        val env = blastFadeEnvelope(bp) * visibilityAlpha
        val reach = (bp / 0.16f).coerceIn(0f, 1f)
        // Beam struggle clash sphere vibrates aggressively back and forth!
        val struggleShift = if (bp > 0.18f) sin((bp * 36f * PI).toDouble()).toFloat() * 14.dp.toPx() else 0f
        val clashCenter = Offset(target.x + struggleShift, target.y - struggleShift * 0.25f)
        val tip = Offset(origin.x + (clashCenter.x - origin.x) * reach, origin.y + (clashCenter.y - origin.y) * reach)

        val dx = clashCenter.x - origin.x
        val dy = clashCenter.y - origin.y
        val len = hypot(dx, dy).coerceAtLeast(1f)
        val perpX = -dy / len
        val perpY = dx / len
        val pulse = 0.85f + 0.15f * sin((bp * 46f * PI).toDouble()).toFloat()

        drawRect(color = deepPlum.copy(alpha = 0.46f * env), size = size)
        drawPerimeterGlow(violet, hotPink, env * 1.45f, 44.dp.toPx())

        // Massive 3-layer magenta-crimson Galick Gun beam (118dp wide!)
        val outerW = (118f * pulse * (0.55f + 0.45f * env)).dp.toPx()
        drawLine(
            brush = Brush.linearGradient(
                listOf(violet.copy(alpha = 0.78f * env), hotPink.copy(alpha = 0.68f * env), violet.copy(alpha = 0.50f * env)),
                start = origin,
                end = tip
            ),
            start = origin,
            end = tip,
            strokeWidth = outerW,
            cap = StrokeCap.Round,
            blendMode = BlendMode.Plus
        )
        drawLine(
            brush = Brush.linearGradient(
                listOf(crimson.copy(alpha = 0.88f * env), hotPink.copy(alpha = 0.86f * env), Color.White.copy(alpha = 0.78f * env)),
                start = origin,
                end = tip
            ),
            start = origin,
            end = tip,
            strokeWidth = outerW * 0.56f,
            cap = StrokeCap.Round,
            blendMode = BlendMode.Plus
        )
        drawLine(
            color = Color.White.copy(alpha = 0.96f * env),
            start = origin,
            end = tip,
            strokeWidth = outerW * 0.24f,
            cap = StrokeCap.Round,
            blendMode = BlendMode.Plus
        )

        // TWO GIANT BOLD INTERTWINED SPIRALING PLASMA HELIX RIBBONS corkscrewing down the beam!
        val helixSteps = 22
        for (strand in 0..1) {
            val phaseShift = if (strand == 0) 0.0 else PI
            val glowColor = if (strand == 0) hotPink else violet
            var prevPt: Offset? = null
            for (s in 0..helixSteps) {
                val frac = (s.toFloat() / helixSteps) * reach
                val wave = sin(frac * 15.0 - bp * 32.0 + phaseShift).toFloat()
                val amp = (42f + 22f * frac).dp.toPx() * (0.55f + 0.45f * env)
                val pt = Offset(
                    x = origin.x + dx * frac + perpX * wave * amp,
                    y = origin.y + dy * frac + perpY * wave * amp
                )
                prevPt?.let { prev ->
                    drawLine(
                        color = glowColor.copy(alpha = 0.72f * env),
                        start = prev,
                        end = pt,
                        strokeWidth = 14.dp.toPx(),
                        cap = StrokeCap.Round,
                        blendMode = BlendMode.Plus
                    )
                    drawLine(
                        color = Color.White.copy(alpha = 0.90f * env),
                        start = prev,
                        end = pt,
                        strokeWidth = 4.2.dp.toPx(),
                        cap = StrokeCap.Round,
                        blendMode = BlendMode.Plus
                    )
                }
                prevPt = pt
            }
        }

        // ICONIC DBZ BEAM-STRUGGLE FOCAL CLASH SPHERE (Emerald-Green + Crimson + White Lightning!)
        if (bp > 0.16f) {
            val clashP = ((bp - 0.16f) / 0.84f).coerceIn(0f, 1f)
            val clashEnv = (1f - clashP.pow(1.65f)) * visibilityAlpha
            val clashR = (84f + 86f * sin((clashP * PI).toDouble()).toFloat() * pulse).dp.toPx()
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(
                        Color.White.copy(alpha = 0.98f * clashEnv),
                        hotPink.copy(alpha = 0.82f * clashEnv),
                        clashEmerald.copy(alpha = 0.45f * clashEnv),
                        violet.copy(alpha = 0.32f * clashEnv),
                        Color.Transparent
                    ),
                    center = clashCenter,
                    radius = clashR
                ),
                radius = clashR,
                center = clashCenter,
                blendMode = BlendMode.Plus
            )
            // Expanding beam-struggle clash rings
            drawCircle(
                color = clashEmerald.copy(alpha = 0.82f * clashEnv),
                radius = clashR * 0.75f,
                center = clashCenter,
                style = Stroke(width = 4.5.dp.toPx()),
                blendMode = BlendMode.Plus
            )
            // 7 Violent Emerald-Green & Hot-Pink Beam-Struggle Clash Lightning Bolts!
            val clashSeed = (bp * 38f).toInt()
            for (b in 0 until 7) {
                val angle = ((clashSeed * 89 + b * 53) % 360) * (PI / 180.0)
                val boltColor = if (b % 2 == 0) clashEmerald else hotPink
                drawJaggedArc(
                    start = clashCenter,
                    angleRad = angle,
                    lengthPx = (105f + (b % 3) * 48f).dp.toPx(),
                    seed = clashSeed * 21 + b * 37,
                    glowColor = boltColor,
                    coreColor = Color.White,
                    alpha = 0.94f * clashEnv,
                    thicknessScale = 1.6f
                )
            }
        }
    }
}

private fun blastFadeEnvelope(blastP: Float): Float = when {
    blastP < 0.07f -> 0.86f + 0.14f * (blastP / 0.07f)
    blastP < 0.68f -> 1.0f - 0.12f * ((blastP - 0.07f) / 0.61f)
    else -> 0.88f * (1f - (blastP - 0.68f) / 0.32f).pow(1.45f)
}

internal fun DrawScope.drawPerimeterGlow(
    primary: Color,
    secondary: Color,
    intensity: Float,
    edgeDepth: Float
) {
    val w = size.width
    val h = size.height
    val clamped = intensity.coerceIn(0f, 1.5f)
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(primary.copy(alpha = (0.34f * clamped).coerceAtMost(0.68f)), Color.Transparent),
            startY = 0f,
            endY = edgeDepth * 2.4f
        ),
        topLeft = Offset.Zero,
        size = Size(w, edgeDepth * 2.4f)
    )
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(Color.Transparent, secondary.copy(alpha = (0.30f * clamped).coerceAtMost(0.62f))),
            startY = h - edgeDepth * 2.4f,
            endY = h
        ),
        topLeft = Offset(0f, h - edgeDepth * 2.4f),
        size = Size(w, edgeDepth * 2.4f)
    )
    drawRect(
        brush = Brush.horizontalGradient(
            colors = listOf(primary.copy(alpha = (0.28f * clamped).coerceAtMost(0.58f)), Color.Transparent),
            startX = 0f,
            endX = edgeDepth * 1.6f
        ),
        topLeft = Offset.Zero,
        size = Size(edgeDepth * 1.6f, h)
    )
    drawRect(
        brush = Brush.horizontalGradient(
            colors = listOf(Color.Transparent, secondary.copy(alpha = (0.28f * clamped).coerceAtMost(0.58f))),
            startX = w - edgeDepth * 1.6f,
            endX = w
        ),
        topLeft = Offset(w - edgeDepth * 1.6f, 0f),
        size = Size(edgeDepth * 1.6f, h)
    )
}

/**
 * Zero-allocation procedural jagged lightning bolt radiating outward from [start].
 */
private fun DrawScope.drawJaggedArc(
    start: Offset,
    angleRad: Double,
    lengthPx: Float,
    seed: Int,
    glowColor: Color,
    coreColor: Color,
    alpha: Float,
    thicknessScale: Float = 1f
) {
    val segments = 6
    val cosA = cos(angleRad).toFloat()
    val sinA = sin(angleRad).toFloat()
    val perpX = -sinA
    val perpY = cosA

    var prev = start
    val jitterScale = 15.dp.toPx()
    val glowStroke = (4.6f * thicknessScale).dp.toPx()
    val coreStroke = (1.6f * thicknessScale).dp.toPx()

    for (s in 1..segments) {
        val frac = s.toFloat() / segments
        val pseudo = sin((seed * 12.9898 + s * 78.233)).toFloat()
        val jitter = if (s == segments) 0f else pseudo * jitterScale * (1f - frac * 0.30f)
        val next = Offset(
            x = start.x + cosA * lengthPx * frac + perpX * jitter,
            y = start.y + sinA * lengthPx * frac + perpY * jitter
        )
        drawLine(
            color = glowColor.copy(alpha = alpha * 0.56f),
            start = prev,
            end = next,
            strokeWidth = glowStroke,
            cap = StrokeCap.Round,
            blendMode = BlendMode.Plus
        )
        drawLine(
            color = coreColor.copy(alpha = alpha * 0.96f),
            start = prev,
            end = next,
            strokeWidth = coreStroke,
            cap = StrokeCap.Round,
            blendMode = BlendMode.Plus
        )
        prev = next
    }
}

/**
 * Zero-allocation procedural jagged lightning bolt connecting two screen anchor points ([start] -> [end]).
 */
private fun DrawScope.drawConnectingLightning(
    start: Offset,
    end: Offset,
    segments: Int,
    jitterPx: Float,
    seed: Int,
    glowColor: Color,
    coreColor: Color,
    alpha: Float,
    thicknessScale: Float = 1f
) {
    val dx = end.x - start.x
    val dy = end.y - start.y
    val len = hypot(dx, dy).coerceAtLeast(1f)
    val perpX = -dy / len
    val perpY = dx / len

    var prev = start
    val glowStroke = (5.2f * thicknessScale).dp.toPx()
    val coreStroke = (1.9f * thicknessScale).dp.toPx()

    for (s in 1..segments) {
        val frac = s.toFloat() / segments
        val pseudo = sin((seed * 17.31 + s * 63.77)).toFloat()
        val taper = sin((frac * PI).toDouble()).toFloat()
        val jitter = if (s == segments) 0f else pseudo * jitterPx * taper
        val next = Offset(
            x = start.x + dx * frac + perpX * jitter,
            y = start.y + dy * frac + perpY * jitter
        )
        drawLine(
            color = glowColor.copy(alpha = alpha * 0.62f),
            start = prev,
            end = next,
            strokeWidth = glowStroke,
            cap = StrokeCap.Round,
            blendMode = BlendMode.Plus
        )
        drawLine(
            color = coreColor.copy(alpha = alpha * 0.96f),
            start = prev,
            end = next,
            strokeWidth = coreStroke,
            cap = StrokeCap.Round,
            blendMode = BlendMode.Plus
        )
        prev = next
    }
}
