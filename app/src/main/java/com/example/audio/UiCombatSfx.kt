package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.tanh
import kotlin.random.Random

private const val SFX_TAG = "UiCombatSfx"

/**
 * Short, cinema-grade athletic impact sound effects for interactive UI animations.
 * Pre-synthesized in memory for <1ms zero-jank playback without blocking the UI thread.
 */
enum class CombatUiSfx {
    /** Crisp metallic impact + electric spark when completing a habit day */
    AURA_LOCK_IMPACT,
    /** Deep resonant sub-growl + crimson surge on Titan crest logo tap */
    TITAN_AURA_SURGE,
    /** Signature aerodynamic dash whoosh + crisp focus-lock snap */
    WARRIOR_WHOOSH_SNAP,
    /** Forward Gym carousel slide: heavy cast-iron 45lb weight plates clanging together with metallic rebound clink */
    WARRIOR_SLIDE_NEXT,
    /** Backward Gym carousel slide: deeper cast-iron gym weight plate clash with sleeve rattle */
    WARRIOR_SLIDE_PREV,
    /** Heavy anvil power slam when creating a tracker, logging weight, or logging fuel */
    POWER_FORGE_HIT
}

object UiCombatSfxPlayer {
    private const val SAMPLE_RATE = 44_100
    private val cache = ConcurrentHashMap<CombatUiSfx, ShortArray>()
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    @Volatile
    private var lastPlayMs = 0L

    @Volatile
    private var activeSlideTrack: AudioTrack? = null

    fun prewarmAll() {
        scope.launch {
            CombatUiSfx.entries.forEach { synthesize(it) }
        }
    }

    fun play(sfx: CombatUiSfx) {
        val now = System.currentTimeMillis()
        if (now - lastPlayMs < 55L) return
        lastPlayMs = now

        scope.launch {
            val samples = synthesize(sfx)
            playStaticSamples(samples, interruptSlide = false)
        }
    }

    /**
     * Plays a crisp, directional fighter-select carousel slide sound in the Gym roster.
     * Interrupts any in-flight previous slide cleanly so fast swipes sound ultra-responsive
     * with zero muddy overlapping noise.
     */
    fun playWarriorSlide(isForward: Boolean) {
        val now = System.currentTimeMillis()
        if (now - lastPlayMs < 42L) return
        lastPlayMs = now

        val sfx = if (isForward) CombatUiSfx.WARRIOR_SLIDE_NEXT else CombatUiSfx.WARRIOR_SLIDE_PREV
        scope.launch {
            val samples = synthesize(sfx)
            playStaticSamples(samples, interruptSlide = true, volume = 0.56f)
        }
    }

    private fun synthesize(sfx: CombatUiSfx): ShortArray {
        cache[sfx]?.let { return it }
        val mastered = when (sfx) {
            CombatUiSfx.AURA_LOCK_IMPACT -> normalizeAndPunch(synthAuraLockImpact())
            CombatUiSfx.TITAN_AURA_SURGE -> normalizeAndPunch(synthTitanAuraSurge())
            CombatUiSfx.WARRIOR_WHOOSH_SNAP -> normalizeAndPunch(synthWarriorCarouselSlide(isForward = true, seed = 3307))
            CombatUiSfx.WARRIOR_SLIDE_NEXT -> normalizeClean(synthIronPlateClang(isForward = true, seed = 6601), targetPeak = 0.82)
            CombatUiSfx.WARRIOR_SLIDE_PREV -> normalizeClean(synthIronPlateClang(isForward = false, seed = 6619), targetPeak = 0.82)
            CombatUiSfx.POWER_FORGE_HIT -> normalizeAndPunch(synthPowerForgeHit())
        }
        cache[sfx] = mastered
        return mastered
    }

    private fun synthAuraLockImpact(): DoubleArray {
        val duration = 0.17
        val n = (SAMPLE_RATE * duration).toInt()
        val out = DoubleArray(n)
        val rng = Random(1101)
        var pSub = 0.0
        var pSpark = 0.0
        var pHarm = 0.0
        var lp = 0.0

        for (i in 0 until n) {
            val t = i.toDouble() / SAMPLE_RATE
            val p = t / duration
            val white = rng.nextDouble() * 2.0 - 1.0
            lp = lp * 0.72 + white * 0.28
            val hp = white - lp

            pSub += 2.0 * PI * (48.0 + 165.0 * exp(-36.0 * t)) / SAMPLE_RATE
            pSpark += 2.0 * PI * (1180.0 + 1420.0 * p.pow(0.7)) / SAMPLE_RATE
            pHarm += 2.0 * PI * (1770.0 + 2130.0 * p.pow(0.7)) / SAMPLE_RATE

            val punch = tanh(sin(pSub) * 2.1) * exp(-22.0 * t) * 1.15
            val snap = hp * exp(-48.0 * t) * 1.25
            val lockRing = tanh((sin(pSpark) * 0.6 + sin(pHarm) * 0.4) * 1.7) * exp(-16.0 * t) * 0.65
            out[i] = punch + snap + lockRing
        }
        return out
    }

    private fun synthTitanAuraSurge(): DoubleArray {
        val duration = 0.29
        val n = (SAMPLE_RATE * duration).toInt()
        val out = DoubleArray(n)
        val rng = Random(2209)
        var pGrowl1 = 0.0
        var pGrowl2 = 0.0
        var pSub = 0.0
        var pEye = 0.0
        var windLp = 0.0

        for (i in 0 until n) {
            val t = i.toDouble() / SAMPLE_RATE
            val p = t / duration
            val white = rng.nextDouble() * 2.0 - 1.0
            windLp = windLp * 0.84 + white * 0.16
            val crack = white - windLp

            val fGrowl = 64.0 + 48.0 * sin(PI * p) + 18.0 * sin(2.0 * PI * 32.0 * t)
            pGrowl1 += 2.0 * PI * fGrowl / SAMPLE_RATE
            pGrowl2 += 2.0 * PI * (fGrowl * 1.498) / SAMPLE_RATE
            pSub += 2.0 * PI * (44.0 + 95.0 * exp(-20.0 * t)) / SAMPLE_RATE
            pEye += 2.0 * PI * (920.0 + 1650.0 * p.pow(1.2)) / SAMPLE_RATE

            val env = (t / 0.015).coerceIn(0.0, 1.0) * (1.0 - p).pow(0.85)
            val saw1 = ((pGrowl1 / (2.0 * PI)) % 1.0) * 2.0 - 1.0
            val saw2 = ((pGrowl2 / (2.0 * PI)) % 1.0) * 2.0 - 1.0
            val beastRoar = tanh((saw1 * 0.65 + saw2 * 0.48 + windLp * 1.35) * 2.4)
            val subSlam = tanh(sin(pSub) * 1.9) * exp(-13.0 * t) * 1.05
            val redEyeBurst = tanh(sin(pEye) * 1.8) * exp(-11.0 * t) * 0.48 + crack * exp(-28.0 * t) * 0.85
            out[i] = (beastRoar * 0.72 + redEyeBurst) * env + subSlam
        }
        return out
    }

    /**
     * Roster Character Select Slide SFX (~235ms):
     * 1) Smooth Doppler-swept resonant pink-noise aerodynamic dash whoosh
     * 2) Tight punchy 145Hz -> 52Hz chest-lock thump as the new card snaps into focus
     * 3) Crisp metallic harmonic lock chime (rising fifth for forward, warm fourth for back)
     * 4) Subtle studio air reflection tail so swiping rapidly through the roster feels crisp
     */
    private fun synthWarriorCarouselSlide(isForward: Boolean, seed: Int): DoubleArray {
        val duration = 0.235
        val n = (SAMPLE_RATE * duration).toInt()
        val out = DoubleArray(n)
        val rng = Random(seed)

        // Paul Kellet pink noise state for velvety, cinematic air-whoosh texture
        var b0 = 0.0
        var b1 = 0.0
        var b2 = 0.0

        // 2-pole State Variable Filter for smooth resonant Doppler air sweep
        var svfLow = 0.0
        var svfBand = 0.0

        // Short metallic air-sheen comb delay (~2.2ms)
        val delayLen = (SAMPLE_RATE * 0.0022).toInt().coerceAtLeast(16)
        val combBuf = DoubleArray(delayLen)
        var combIdx = 0

        // Short warm room tail (~19ms)
        val revLen = (SAMPLE_RATE * 0.019).toInt()
        val revBuf = DoubleArray(revLen)
        var revIdx = 0

        var pSub = 0.0
        var pTone1 = 0.0
        var pTone2 = 0.0
        var pAirGlint = 0.0

        val snapTime = 0.068 // Exact moment card locks into center focus

        for (i in 0 until n) {
            val t = i.toDouble() / SAMPLE_RATE
            val p = t / duration
            val white = rng.nextDouble() * 2.0 - 1.0

            // Pink noise shaping (much warmer & sleeker than harsh raw white noise)
            b0 = 0.99765 * b0 + white * 0.0990460
            b1 = 0.96300 * b1 + white * 0.2965164
            b2 = 0.57000 * b2 + white * 1.0526913
            val pink = (b0 + b1 + b2 + white * 0.1848) * 0.24

            // 1) Silky Doppler-swept aerodynamic dash whoosh
            val dopplerCurve = sin(PI * p.pow(0.82))
            val sweepHz = if (isForward) {
                340.0 + 2850.0 * dopplerCurve.pow(1.25)
            } else {
                2600.0 * (1.0 - 0.72 * p) + 420.0 * dopplerCurve
            }
            val f = (2.0 * sin(PI * sweepHz.coerceIn(120.0, 9000.0) / SAMPLE_RATE)).coerceIn(0.01, 0.85)
            val high = pink - svfLow - 0.42 * svfBand
            svfBand += f * high
            svfLow += f * svfBand
            val whooshEnv = sin(PI * p.pow(0.75)).pow(1.1) * exp(-3.6 * p)
            val rawWhoosh = svfBand * whooshEnv * 1.65

            // Subtle jet-sheen comb flange on the whoosh
            val delayedComb = combBuf[combIdx]
            combBuf[combIdx] = (rawWhoosh + delayedComb * 0.34).coerceIn(-3.0, 3.0)
            combIdx = (combIdx + 1) % delayLen
            val silkyWhoosh = rawWhoosh * 0.68 + delayedComb * 0.45

            // 2) Tactile low-end fighter-lock thump right at t = snapTime
            val snapLayer = if (t >= snapTime) {
                val dt = t - snapTime
                val subHz = if (isForward) {
                    54.0 + 130.0 * exp(-42.0 * dt)
                } else {
                    48.0 + 115.0 * exp(-40.0 * dt)
                }
                pSub += 2.0 * PI * subHz / SAMPLE_RATE
                val lockPunch = tanh(sin(pSub) * 1.95) * exp(-24.0 * dt) * 0.92

                // 3) Sleek harmonic lock chime (crystal-clean card select ping)
                val f1 = if (isForward) 587.33 + 120.0 * exp(-32.0 * dt) else 523.25 - 65.0 * (1.0 - exp(-24.0 * dt))
                val f2 = if (isForward) f1 * 1.498 else f1 * 1.334 // Perfect 5th forward / warm 4th back
                pTone1 += 2.0 * PI * f1 / SAMPLE_RATE
                pTone2 += 2.0 * PI * f2 / SAMPLE_RATE
                val chimeEnv = (dt / 0.004).coerceIn(0.0, 1.0) * exp(-17.5 * dt)
                val lockChime = (sin(pTone1) * 0.58 + sin(pTone2) * 0.42) * chimeEnv * 0.48

                // Ultra-crisp micro-transient mechanical click on lock-in
                val click = white * exp(-140.0 * dt) * 0.42
                lockPunch + lockChime + click
            } else {
                // Subtle leading aerodynamic blade-glint rising into the snap
                val leadP = t / snapTime
                val glintHz = if (isForward) 900.0 + 1150.0 * leadP else 1750.0 - 750.0 * leadP
                pAirGlint += 2.0 * PI * glintHz / SAMPLE_RATE
                sin(pAirGlint) * sin(PI * leadP) * 0.14
            }

            val dry = silkyWhoosh + snapLayer
            val revOut = revBuf[revIdx]
            revBuf[revIdx] = dry + revOut * 0.28
            revIdx = (revIdx + 1) % revLen

            out[i] = dry + revOut * 0.22
        }
        return out
    }

    /**
     * Crisp, Realistic Bare Cast-Iron / Steel Gym Plates Clinging SFX (~275ms):
     * Models two raw iron Olympic plates clinking together on a steel barbell sleeve —
     * bright, dry, unmistakably metallic "CLING-tink!" with zero rubbery bass thud:
     * 1) Razor-sharp 0.15ms steel-on-iron impact transient (high-passed contact spark)
     * 2) Dual-plate inharmonic circular-disc metal eigenmodes (760Hz – 6.8kHz) with realistic beating
     * 3) Brief nonlinear contact FM metallic shimmer on impact
     * 4) Crisp secondary rim-rebound "tink" (~34ms later) as the plates settle against the sleeve
     * 5) High-pass clarity filter (removes muddy/rubbery sub-bass) + subtle dry gym reflection
     */
    private fun synthIronPlateClang(isForward: Boolean, seed: Int): DoubleArray {
        val duration = 0.275
        val n = (SAMPLE_RATE * duration).toInt()
        val out = DoubleArray(n)
        val rng = Random(seed)

        // Authentic raw iron/steel circular plate Bessel modal ratios (rich metallic cling spectrum)
        val modeRatios = doubleArrayOf(1.00, 1.46, 2.13, 2.71, 3.49, 4.28, 5.31, 6.47, 7.83)
        val modeAmps = doubleArrayOf(0.52, 0.78, 1.00, 0.94, 0.86, 0.74, 0.60, 0.44, 0.30)
        val modeDecays = doubleArrayOf(14.0, 11.5, 9.8, 12.2, 13.5, 16.0, 19.5, 23.0, 28.0)

        val baseHz = if (isForward) 795.0 else 725.0
        val plateBDetune = if (isForward) 1.043 else 0.958
        val fmModHz = if (isForward) 1860.0 else 1690.0

        val phasesA = DoubleArray(modeRatios.size)
        val phasesB = DoubleArray(modeRatios.size)
        val bouncePhasesA = DoubleArray(modeRatios.size)
        val bouncePhasesB = DoubleArray(modeRatios.size)

        var pFm = 0.0
        var pBodyTap = 0.0
        var hpState = 0.0
        var prevSample = 0.0
        var noiseLp = 0.0
        var sparkleLp = 0.0

        // Short crisp gym reflection (~9.5ms)
        val tapLen = (SAMPLE_RATE * 0.0095).toInt()
        val tapBuf = DoubleArray(tapLen)
        var tapIdx = 0

        val hit1Time = 0.003
        val hit2Time = if (isForward) 0.036 else 0.040

        for (i in 0 until n) {
            val t = i.toDouble() / SAMPLE_RATE
            val white = rng.nextDouble() * 2.0 - 1.0

            // High-frequency steel-contact transient (keeps 2.4kHz–11kHz bright metal snap)
            noiseLp = noiseLp * 0.76 + white * 0.24
            val highMetalNoise = white - noiseLp
            sparkleLp = sparkleLp * 0.22 + highMetalNoise * 0.78

            // 1) Primary raw iron-on-iron plate cling
            var hit1 = 0.0
            if (t >= hit1Time) {
                val dt = t - hit1Time
                val attack = (dt / 0.00018).coerceIn(0.0, 1.0)

                // Tiny crisp cast-iron body tap (tight mid-low weight, zero rubber boom)
                pBodyTap += 2.0 * PI * (if (isForward) 245.0 else 215.0) / SAMPLE_RATE
                val ironTap = sin(pBodyTap) * exp(-110.0 * dt) * 0.14

                // Razor-sharp metal edge-impact clack (first ~3ms)
                val edgeClack = sparkleLp * exp(-420.0 * dt) * 1.15

                // Brief nonlinear metal-contact FM modulation right at collision
                pFm += 2.0 * PI * fmModHz / SAMPLE_RATE
                val fmSweep = 0.65 * exp(-135.0 * dt) * sin(pFm)

                // Dual colliding iron plates ringing with natural beating shimmer
                var ring = 0.0
                for (m in modeRatios.indices) {
                    val fA = baseHz * modeRatios[m]
                    val fB = fA * plateBDetune
                    phasesA[m] += 2.0 * PI * fA / SAMPLE_RATE
                    phasesB[m] += 2.0 * PI * fB / SAMPLE_RATE
                    val env = exp(-modeDecays[m] * dt)
                    val mod = if (m in 1..4) fmSweep else 0.0
                    ring += (sin(phasesA[m] + mod) * 0.54 + sin(phasesB[m] - mod * 0.6) * 0.46) *
                        modeAmps[m] * env
                }
                val metallicCling = ring * 0.26
                hit1 = (ironTap + edgeClack + metallicCling) * attack
            }

            // 2) Secondary bright iron rim-rebound "tink" on the steel sleeve
            var hit2 = 0.0
            if (t >= hit2Time) {
                val dt2 = t - hit2Time
                val attack2 = (dt2 / 0.00020).coerceIn(0.0, 1.0)

                val edgeTink = sparkleLp * exp(-520.0 * dt2) * 0.48

                var bounceRing = 0.0
                for (m in 1 until modeRatios.size) {
                    val fA = baseHz * 1.16 * modeRatios[m]
                    val fB = fA * 1.031
                    bouncePhasesA[m] += 2.0 * PI * fA / SAMPLE_RATE
                    bouncePhasesB[m] += 2.0 * PI * fB / SAMPLE_RATE
                    val env2 = exp(-(modeDecays[m] * 1.35) * dt2)
                    bounceRing += (sin(bouncePhasesA[m]) * 0.55 + sin(bouncePhasesB[m]) * 0.45) *
                        modeAmps[m] * env2
                }
                hit2 = (edgeTink + bounceRing * 0.125) * attack2
            }

            val dry = hit1 + hit2

            // Subtle crisp hard-room early reflection
            val refl = tapBuf[tapIdx]
            tapBuf[tapIdx] = dry + refl * 0.14
            tapIdx = (tapIdx + 1) % tapLen
            val mixed = dry + refl * 0.12

            // 1-pole high-pass (~240Hz) guarantees clean steel ring with zero rubbery mud
            val hpAlpha = 0.966
            val hpOut = hpAlpha * (hpState + mixed - prevSample)
            hpState = hpOut
            prevSample = mixed

            val fadeOut = ((duration - t) / 0.025).coerceIn(0.0, 1.0)
            out[i] = hpOut * fadeOut
        }
        return out
    }

    private fun synthPowerForgeHit(): DoubleArray {
        val duration = 0.22
        val n = (SAMPLE_RATE * duration).toInt()
        val out = DoubleArray(n)
        val rng = Random(4419)
        var pSub = 0.0
        var pMetal1 = 0.0
        var pMetal2 = 0.0
        var lp = 0.0

        for (i in 0 until n) {
            val t = i.toDouble() / SAMPLE_RATE
            val white = rng.nextDouble() * 2.0 - 1.0
            lp = lp * 0.78 + white * 0.22
            val hp = white - lp

            pSub += 2.0 * PI * (42.0 + 185.0 * exp(-30.0 * t)) / SAMPLE_RATE
            pMetal1 += 2.0 * PI * 640.0 / SAMPLE_RATE
            pMetal2 += 2.0 * PI * 1490.0 / SAMPLE_RATE

            val subDrop = tanh(sin(pSub) * 2.15) * exp(-16.0 * t) * 1.20
            val crack = hp * exp(-42.0 * t) * 1.30
            val anvil = tanh((sin(pMetal1) * 0.55 + sin(pMetal2) * 0.45) * 1.8) * exp(-14.0 * t) * 0.62
            out[i] = subDrop + crack + anvil
        }
        return out
    }

    private fun normalizeClean(samples: DoubleArray, targetPeak: Double): ShortArray {
        var peak = 0.0
        for (i in samples.indices) {
            val a = abs(samples[i])
            if (a > peak) peak = a
        }
        val scale = if (peak > 0.005) (targetPeak / peak).coerceAtMost(2.0) else 1.0
        return ShortArray(samples.size) { idx ->
            val v = (samples[idx] * scale).coerceIn(-0.96, 0.96)
            (v * Short.MAX_VALUE).toInt().toShort()
        }
    }

    private fun normalizeAndPunch(samples: DoubleArray): ShortArray {
        var peak = 0.0
        val driven = DoubleArray(samples.size)
        for (i in samples.indices) {
            val s = tanh(samples[i] * 1.55)
            driven[i] = s
            val a = abs(s)
            if (a > peak) peak = a
        }
        val scale = if (peak > 0.01) (0.88 / peak).coerceAtMost(1.85) else 1.0
        return ShortArray(samples.size) { idx ->
            val v = (driven[idx] * scale).coerceIn(-0.96, 0.96)
            (v * Short.MAX_VALUE).toInt().toShort()
        }
    }

    private fun playStaticSamples(
        samples: ShortArray,
        interruptSlide: Boolean,
        volume: Float = 0.85f
    ) {
        var track: AudioTrack? = null
        try {
            if (interruptSlide) {
                activeSlideTrack?.let { prev ->
                    try {
                        if (prev.playState == AudioTrack.PLAYSTATE_PLAYING) prev.stop()
                    } catch (_: Throwable) {
                    }
                }
            }

            val byteCount = samples.size * 2
            val attrs = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
            val format = AudioFormat.Builder()
                .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                .setSampleRate(SAMPLE_RATE)
                .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                .build()

            track = AudioTrack.Builder()
                .setAudioAttributes(attrs)
                .setAudioFormat(format)
                .setBufferSizeInBytes(byteCount)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()

            track.setVolume(volume.coerceIn(0.05f, 1.0f))
            if (interruptSlide) activeSlideTrack = track

            track.write(samples, 0, samples.size)
            track.play()

            val sleepMs = ((samples.size.toLong() * 1000L) / SAMPLE_RATE) + 55L
            Thread.sleep(sleepMs)
        } catch (t: Throwable) {
            Log.w(SFX_TAG, "UI combat SFX skipped: ${t.message}")
        } finally {
            try {
                track?.let {
                    if (it.playState == AudioTrack.PLAYSTATE_PLAYING) it.stop()
                    it.release()
                }
                if (interruptSlide && activeSlideTrack === track) {
                    activeSlideTrack = null
                }
            } catch (_: Throwable) {
            }
        }
    }
}
