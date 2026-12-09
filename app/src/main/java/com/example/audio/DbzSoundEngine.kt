package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.media.MediaPlayer
import android.util.Log
import androidx.compose.ui.graphics.Color
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.withContext
import java.io.File
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.tanh
import kotlin.random.Random

private const val TAG = "DbzSoundEngine"

/**
 * Distinct DBZ-inspired energy charge techniques cycled by the Home thunder icon.
 * Each attack carries its own DSP synthesis recipe and subtle app-wide light aura palette.
 */
enum class EnergyAttack(
    val displayName: String,
    val primaryGlow: Color,
    val secondaryGlow: Color,
    val durationMs: Long,
    val blastStartFraction: Float
) {
    KAMEHAMEHA(
        displayName = "KAMEHAMEHA",
        primaryGlow = Color(0xFF00E5FF),
        secondaryGlow = Color(0xFF1D6BFF),
        durationMs = 3350L,
        blastStartFraction = 0.54f
    ),
    HAKAI(
        displayName = "HAKAI",
        primaryGlow = Color(0xFFB517FF),
        secondaryGlow = Color(0xFFFF1E38),
        durationMs = 3300L,
        blastStartFraction = 0.54f
    ),
    SOLAR_FLARE(
        displayName = "SOLAR FLARE",
        primaryGlow = Color(0xFFFFD54F),
        secondaryGlow = Color(0xFFFFF8E1),
        durationMs = 3000L,
        blastStartFraction = 0.40f
    ),
    FINAL_FLASH(
        displayName = "FINAL FLASH",
        primaryGlow = Color(0xFFFFC107),
        secondaryGlow = Color(0xFF00E5FF),
        durationMs = 3400L,
        blastStartFraction = 0.54f
    ),
    SPIRIT_BOMB(
        displayName = "SPIRIT BOMB",
        primaryGlow = Color(0xFF2979FF),
        secondaryGlow = Color(0xFF64FFDA),
        durationMs = 3450L,
        blastStartFraction = 0.52f
    ),
    GALICK_GUN(
        displayName = "GALICK GUN",
        primaryGlow = Color(0xFF9D4EDD),
        secondaryGlow = Color(0xFFFF1E38),
        durationMs = 3250L,
        blastStartFraction = 0.53f
    );

    fun next(): EnergyAttack {
        val list = entries
        return list[(ordinal + 1) % list.size]
    }
}

/**
 * Pure-Kotlin PCM audio synthesizer and voice playback engine.
 * - Distinct Shenron/Saiyan awakening audio for app launch.
 * - 6 unique DBZ energy attack charge sound designs (authentic Kamehameha warble,
 *   Hakai void erasure, Solar Flare blinding chime, Final Flash voltage roar,
 *   Spirit Bomb celestial gathering, Galick Gun violet plasma surge).
 * - Reliable real-device PCM/WAV/MP3 voice playback with low-shelf bass boost
 *   and clean hardware buffer draining.
 */
class DbzSoundEngine {
    @Volatile
    private var activeAudioTrack: AudioTrack? = null

    @Volatile
    private var activeMediaPlayer: MediaPlayer? = null

    private val isStopped = AtomicBoolean(false)

    /**
     * Dedicated App Launch awakening sound — completely distinct from Kamehameha.
     * Features a deep Shenron dragon gong/thunder swell, emerald wind rush, and
     * twin Saiyan aura ignition resonance (~2.8s).
     */
    suspend fun playAppLaunchAuraSound() = withContext(Dispatchers.IO) {
        stop()
        isStopped.set(false)

        val sampleRate = 44_100
        val durationSeconds = 2.85
        val totalSamples = (sampleRate * durationSeconds).toInt()
        val pcmBuffer = ShortArray(totalSamples)

        val rng = Random(4207)
        var phaseSub = 0.0
        var phaseFifth = 0.0
        var phaseChoir = 0.0
        var phaseShimmer = 0.0
        var windNoise = 0.0
        var rumbleNoise = 0.0

        for (i in 0 until totalSamples) {
            val t = i.toDouble() / sampleRate

            // Low seismic Shenron arrival thunder
            val white = rng.nextDouble() * 2.0 - 1.0
            rumbleNoise = rumbleNoise * 0.965 + white * 0.035
            windNoise = windNoise * 0.84 + white * 0.16

            val sample = when {
                // Phase 1 (0.0s - 1.7s): Deep celestial dragon awakening + ascending harmonic chord
                t < 1.70 -> {
                    val p = t / 1.70
                    val subFreq = 46.0 + 36.0 * p.pow(1.4)
                    val fifthFreq = subFreq * 1.5
                    val choirFreq = 220.0 + 110.0 * p.pow(1.2)
                    val shimmerFreq = 660.0 + 440.0 * p.pow(1.8)

                    phaseSub += 2.0 * PI * subFreq / sampleRate
                    phaseFifth += 2.0 * PI * fifthFreq / sampleRate
                    phaseChoir += 2.0 * PI * choirFreq / sampleRate
                    phaseShimmer += 2.0 * PI * shimmerFreq / sampleRate

                    val auraBreath = 0.78 + 0.22 * sin(2.0 * PI * (4.5 + 5.0 * p) * t)
                    val env = (t / 0.28).coerceIn(0.0, 1.0) * (0.4 + 0.6 * p)

                    val mix = sin(phaseSub) * 0.44 +
                        sin(phaseFifth) * 0.22 +
                        sin(phaseChoir) * (0.16 * p) +
                        sin(phaseShimmer) * (0.09 * p * p) +
                        rumbleNoise * 1.25 +
                        windNoise * (0.20 * p)
                    tanh(mix * 1.15) * auraBreath * env
                }

                // Phase 2 (1.70s - 2.85s): Twin Saiyan Golden/Blue Ignition Shockwave
                else -> {
                    val dt = t - 1.70
                    val p = (dt / 1.15).coerceIn(0.0, 1.0)
                    val decay = exp(-2.55 * p)

                    val impactSub = 96.0 * exp(-2.2 * p) + 42.0
                    val brassChord = 196.0 + 48.0 * exp(-3.5 * p)
                    val airRing = 784.0 * exp(-1.6 * p) + 290.0

                    phaseSub += 2.0 * PI * impactSub / sampleRate
                    phaseFifth += 2.0 * PI * brassChord / sampleRate
                    phaseShimmer += 2.0 * PI * airRing / sampleRate

                    val crackle = if (rng.nextDouble() > 0.992) (rng.nextDouble() * 2.0 - 1.0) * 0.4 * decay else 0.0
                    val wave = sin(phaseSub) * 0.56 +
                        sin(phaseFifth) * 0.24 +
                        sin(phaseShimmer) * 0.14 +
                        windNoise * 0.45 +
                        rumbleNoise * 0.9 +
                        crackle
                    tanh(wave * 1.35) * decay * 0.92
                }
            }

            pcmBuffer[i] = (sample.coerceIn(-0.98, 0.98) * Short.MAX_VALUE).toInt().toShort()
        }

        playShortPcmBuffer(pcmBuffer, sampleRate)
    }

    /**
     * Dispatches the unique DSP charge synthesis for the selected DBZ energy technique.
     */
    suspend fun playEnergyAttackSound(attack: EnergyAttack) {
        when (attack) {
            EnergyAttack.KAMEHAMEHA -> playKamehamehaChargeSound()
            EnergyAttack.HAKAI -> playHakaiChargeSound()
            EnergyAttack.SOLAR_FLARE -> playSolarFlareSound()
            EnergyAttack.FINAL_FLASH -> playFinalFlashChargeSound()
            EnergyAttack.SPIRIT_BOMB -> playSpiritBombChargeSound()
            EnergyAttack.GALICK_GUN -> playGalickGunChargeSound()
        }
    }

    /**
     * 1. Authentic Kamehameha Charge & Beam Fire (~3.35s):
     * Stage 1 (0.0s - 1.66s): Cupped-hands ki ping -> iconic DBZ high-pitched sinusoidal warble
     *   climbing in intensity with shimmering ring-mod harmonics and plasma sparks.
     * Stage 2 (1.66s - 1.81s): White-hot focal compression chirp locking energy to launch.
     * Stage 3 (1.81s - 3.35s): FULL KAMEHAMEHA BEAM ATTACK! Explosive plasma jet roar,
     *   soaring bright beam harmonics (rising & sustained, zero pitch droop), crackling ki arcs,
     *   and a clean shimmering high-energy plasma trail.
     */
    suspend fun playKamehamehaChargeSound() = withContext(Dispatchers.IO) {
        stop()
        isStopped.set(false)

        val sampleRate = 44_100
        val durationSeconds = 3.35
        val totalSamples = (sampleRate * durationSeconds).toInt()
        val pcmBuffer = ShortArray(totalSamples)

        val rng = Random(9001)
        var phaseCore = 0.0
        var phaseTwin = 0.0
        var phaseRing = 0.0
        var phaseOvertone = 0.0
        var phaseSub = 0.0
        var phasePing = 0.0
        var plasmaNoise = 0.0
        var jetLp = 0.0
        var jetHp = 0.0

        for (i in 0 until totalSamples) {
            val t = i.toDouble() / sampleRate
            val white = rng.nextDouble() * 2.0 - 1.0
            plasmaNoise = plasmaNoise * 0.74 + white * 0.26
            // Band-shaped roaring plasma beam air-rush noise (bright, intense, never muddy)
            jetLp = jetLp * 0.62 + white * 0.38
            jetHp = jetLp - (jetHp * 0.92 + jetLp * 0.08)

            val sample = when {
                // Initial cupped-hands ki orb spark ping (0.0s - 0.18s)
                t < 0.18 -> {
                    val p = t / 0.18
                    val pingFreq = 1920.0 - 540.0 * p
                    phasePing += 2.0 * PI * pingFreq / sampleRate
                    phaseCore += 2.0 * PI * (520.0 + 130.0 * p) / sampleRate
                    phaseSub += 2.0 * PI * 82.0 / sampleRate

                    val pingEnv = exp(-13.0 * t)
                    val swell = p.pow(1.15)
                    sin(phasePing) * 0.44 * pingEnv +
                        sin(phaseCore) * 0.34 * swell +
                        sin(phaseSub) * 0.22 * swell +
                        plasmaNoise * 0.16 * swell
                }

                // Iconic rising Kamehameha warbling energy sphere (0.18s - 1.66s)
                t < 1.66 -> {
                    val p = (t - 0.18) / 1.48
                    val curve = p.pow(1.45)

                    val baseFreq = 560.0 + 1080.0 * curve
                    val warbleRate = 14.0 + 19.0 * p
                    val warbleSin = sin(2.0 * PI * warbleRate * t)
                    val fmSwing = warbleSin * (72.0 + 135.0 * p)

                    phaseCore += 2.0 * PI * (baseFreq + fmSwing) / sampleRate
                    phaseTwin += 2.0 * PI * (baseFreq * 1.503 - fmSwing * 0.6) / sampleRate
                    phaseRing += 2.0 * PI * (warbleRate * 2.0) / sampleRate
                    phaseOvertone += 2.0 * PI * (baseFreq * 2.01 + fmSwing * 1.35) / sampleRate
                    phaseSub += 2.0 * PI * (74.0 + 48.0 * p) / sampleRate

                    val shimmerAmp = 0.72 + 0.28 * sin(phaseRing)
                    val arc = if (rng.nextDouble() > 0.993 - 0.005 * p) {
                        (rng.nextDouble() * 2.0 - 1.0) * (0.38 + 0.32 * p)
                    } else 0.0

                    val env = 0.48 + 0.52 * p
                    val orb = (
                        sin(phaseCore) * 0.44 +
                            sin(phaseTwin) * 0.26 +
                            sin(phaseOvertone) * (0.15 + 0.13 * curve) +
                            sin(phaseSub) * (0.22 + 0.12 * p) +
                            plasmaNoise * (0.14 + 0.22 * p) +
                            arc
                        ) * shimmerAmp * env
                    tanh(orb * 1.25)
                }

                // Split-second focal convergence compression snap right before firing (1.66s - 1.81s)
                t < 1.81 -> {
                    val p = (t - 1.66) / 0.15
                    val lockFreq = 1640.0 + 580.0 * p
                    phaseCore += 2.0 * PI * lockFreq / sampleRate
                    phaseOvertone += 2.0 * PI * (lockFreq * 1.5) / sampleRate
                    val pinch = 0.55 + 0.45 * p
                    tanh((sin(phaseCore) * 0.48 + sin(phaseOvertone) * 0.28 + jetHp * 0.35) * 1.35) * pinch
                }

                // FULL KAMEHAMEHA BEAM ATTACK LAUNCH & SUSTAINED PLASMA ROAR (1.81s - 3.35s)
                else -> {
                    val dt = t - 1.81
                    val p = (dt / 1.54).coerceIn(0.0, 1.0)

                    // Initial explosive shock punch + fierce sustained beam + clean shimmering tail
                    val blastPunch = exp(-14.0 * dt)
                    val beamEnv = when {
                        p < 0.06 -> 0.85 + 0.15 * (p / 0.06)
                        p < 0.68 -> 1.0 - 0.10 * ((p - 0.06) / 0.62)
                        else -> 0.90 * (1.0 - (p - 0.68) / 0.32).pow(1.45)
                    }

                    // Soaring high-energy beam chord — climbs gently, NEVER drops to a sad low tone!
                    val beamBase = 880.0 + 210.0 * p
                    val flutter = sin(2.0 * PI * (26.0 + 10.0 * p) * dt) * 42.0
                    phaseCore += 2.0 * PI * (beamBase + flutter) / sampleRate
                    phaseTwin += 2.0 * PI * (beamBase * 1.498 - flutter * 0.5) / sampleRate
                    phaseOvertone += 2.0 * PI * (beamBase * 2.02 + flutter) / sampleRate
                    // Tight punchy energy core foundation (steady 92 -> 108 Hz)
                    phaseSub += 2.0 * PI * (92.0 + 16.0 * p) / sampleRate

                    val crackle = if (rng.nextDouble() > 0.985) {
                        (rng.nextDouble() * 2.0 - 1.0) * 0.55
                    } else 0.0

                    val beamMix = sin(phaseCore) * 0.32 +
                        sin(phaseTwin) * 0.24 +
                        sin(phaseOvertone) * 0.18 +
                        sin(phaseSub) * (0.28 + 0.22 * blastPunch) +
                        jetHp * (0.68 + 0.38 * blastPunch) +
                        plasmaNoise * 0.24 +
                        crackle
                    tanh(beamMix * 1.48) * beamEnv * 0.95
                }
            }

            pcmBuffer[i] = (sample.coerceIn(-0.98, 0.98) * Short.MAX_VALUE).toInt().toShort()
        }

        playShortPcmBuffer(pcmBuffer, sampleRate)
    }

    /**
     * 2. Hakai (God of Destruction) Charge & Reality Erasure Shatter (~3.30s):
     * Stage 1 (0.0s - 1.65s): Ominous purple destruction sphere condensing with eerie tritone resonance.
     * Stage 2 (1.65s - 1.80s): Tense vacuum pinch right before erasure.
     * Stage 3 (1.80s - 3.30s): HAKAI ERASURE ATTACK! Piercing cosmic shatter blast, rising
     *   crystalline disintegration shimmer storm, and roaring void shockwave (no low-tone drop).
     */
    suspend fun playHakaiChargeSound() = withContext(Dispatchers.IO) {
        stop()
        isStopped.set(false)

        val sampleRate = 44_100
        val durationSeconds = 3.30
        val totalSamples = (sampleRate * durationSeconds).toInt()
        val pcmBuffer = ShortArray(totalSamples)

        val rng = Random(6661)
        var phaseVoid = 0.0
        var phaseTritone = 0.0
        var phaseGlass = 0.0
        var phaseSpark = 0.0
        var phaseSub = 0.0
        var darkNoise = 0.0
        var shatterNoise = 0.0

        for (i in 0 until totalSamples) {
            val t = i.toDouble() / sampleRate
            val white = rng.nextDouble() * 2.0 - 1.0
            darkNoise = darkNoise * 0.90 + white * 0.10
            shatterNoise = shatterNoise * 0.35 + white * 0.65

            val sample = when {
                // Ominous destruction sphere condensing (0.0s - 1.65s)
                t < 1.65 -> {
                    val p = t / 1.65
                    val subFreq = 64.0 + 26.0 * p
                    val voidFreq = 128.0 + 62.0 * p + 22.0 * sin(2.0 * PI * 3.2 * t)
                    val tritoneFreq = voidFreq * 1.4142
                    val glassFreq = 980.0 + 1480.0 * p.pow(1.8)

                    phaseSub += 2.0 * PI * subFreq / sampleRate
                    phaseVoid += 2.0 * PI * voidFreq / sampleRate
                    phaseTritone += 2.0 * PI * tritoneFreq / sampleRate
                    phaseGlass += 2.0 * PI * glassFreq / sampleRate

                    val throb = 0.68 + 0.32 * cos(2.0 * PI * (4.0 + 10.0 * p) * t)
                    val erasureTick = if (rng.nextDouble() > 0.991 - 0.006 * p) {
                        sin(2.0 * PI * (2400.0 + rng.nextDouble() * 2000.0) * t) * 0.48
                    } else 0.0

                    val env = (t / 0.20).coerceIn(0.0, 1.0) * (0.45 + 0.55 * p)
                    val raw = sin(phaseSub) * 0.44 +
                        tanh(sin(phaseVoid) * 2.1) * 0.24 +
                        sin(phaseTritone) * 0.20 +
                        sin(phaseGlass) * (0.16 * p) +
                        darkNoise * 0.62 +
                        erasureTick
                    tanh(raw * 1.3) * throb * env
                }

                // Vacuum pinch snap before Hakai unleash (1.65s - 1.80s)
                t < 1.80 -> {
                    val p = (t - 1.65) / 0.15
                    phaseGlass += 2.0 * PI * (2460.0 + 950.0 * p) / sampleRate
                    val pinchEnv = 0.35 + 0.65 * p
                    tanh((sin(phaseGlass) * 0.42 + shatterNoise * 0.25) * 1.25) * pinchEnv
                }

                // HAKAI REALITY SHATTER & COSMIC DISINTEGRATION ATTACK (1.80s - 3.30s)
                else -> {
                    val dt = t - 1.80
                    val p = (dt / 1.50).coerceIn(0.0, 1.0)
                    val impact = exp(-12.0 * dt)
                    val env = when {
                        p < 0.05 -> 0.88 + 0.12 * (p / 0.05)
                        p < 0.62 -> 1.0 - 0.14 * ((p - 0.05) / 0.57)
                        else -> 0.86 * (1.0 - (p - 0.62) / 0.38).pow(1.4)
                    }

                    // Rising cosmic disintegration shimmer + fierce resonant purple energy roar
                    val shimmerFreq = 1950.0 + 1350.0 * p
                    val ringFreq = 620.0 + 180.0 * p
                    phaseGlass += 2.0 * PI * shimmerFreq / sampleRate
                    phaseTritone += 2.0 * PI * (ringFreq * 1.4142) / sampleRate
                    phaseVoid += 2.0 * PI * ringFreq / sampleRate
                    phaseSub += 2.0 * PI * (88.0 + 14.0 * p) / sampleRate

                    val dustSparkle = if (rng.nextDouble() > 0.968) {
                        phaseSpark += 2.0 * PI * (2800.0 + rng.nextDouble() * 2800.0) / sampleRate
                        sin(phaseSpark) * 0.55
                    } else 0.0

                    val blast = sin(phaseSub) * (0.34 + 0.28 * impact) +
                        tanh(sin(phaseVoid) * 2.0) * 0.24 +
                        sin(phaseTritone) * 0.22 +
                        sin(phaseGlass) * 0.24 +
                        shatterNoise * (0.58 + 0.36 * impact) +
                        dustSparkle
                    tanh(blast * 1.52) * env * 0.95
                }
            }

            pcmBuffer[i] = (sample.coerceIn(-0.98, 0.98) * Short.MAX_VALUE).toInt().toShort()
        }

        playShortPcmBuffer(pcmBuffer, sampleRate)
    }

    /**
     * 3. Solar Flare (Taiyoken) Charge & Blinding Flash Attack (~3.00s):
     * Stage 1 (0.0s - 1.20s): Rapid rising golden solar chime focus.
     * Stage 2 (1.20s - 3.00s): SEARING SOLAR FLARE DETONATION! Explosive white-gold blinding crack,
     *   radiant ascending crystalline major-9th halo, and shimmering luminous air blast.
     */
    suspend fun playSolarFlareSound() = withContext(Dispatchers.IO) {
        stop()
        isStopped.set(false)

        val sampleRate = 44_100
        val durationSeconds = 3.00
        val totalSamples = (sampleRate * durationSeconds).toInt()
        val pcmBuffer = ShortArray(totalSamples)

        val rng = Random(7777)
        var p1 = 0.0
        var p2 = 0.0
        var p3 = 0.0
        var p4 = 0.0
        var brightNoise = 0.0

        for (i in 0 until totalSamples) {
            val t = i.toDouble() / sampleRate
            val white = rng.nextDouble() * 2.0 - 1.0
            brightNoise = brightNoise * 0.35 + white * 0.65

            val sample = when {
                // Phase 1 (0.0s - 1.20s): Rapid rising solar chime focus
                t < 1.20 -> {
                    val p = t / 1.20
                    val f1 = 760.0 + 1840.0 * p.pow(1.65)
                    val f2 = f1 * 1.498
                    val f3 = f1 * 2.25
                    val shimmer = 0.78 + 0.22 * sin(2.0 * PI * (18.0 + 26.0 * p) * t)

                    p1 += 2.0 * PI * f1 / sampleRate
                    p2 += 2.0 * PI * f2 / sampleRate
                    p3 += 2.0 * PI * f3 / sampleRate

                    val env = (t / 0.12).coerceIn(0.0, 1.0) * (0.35 + 0.65 * p)
                    val mix = sin(p1) * 0.42 + sin(p2) * 0.26 + sin(p3) * 0.18 + brightNoise * (0.16 * p)
                    tanh(mix * 1.18) * shimmer * env
                }

                // Phase 2 (1.20s - 3.00s): BLINDING SOLAR FLARE DETONATION & RADIANT CHORUS BLAST
                else -> {
                    val dt = t - 1.20
                    val p = (dt / 1.80).coerceIn(0.0, 1.0)
                    val crack = exp(-14.0 * dt)
                    val flashEnv = when {
                        p < 0.05 -> 0.92 + 0.08 * (p / 0.05)
                        p < 0.60 -> 1.0 - 0.15 * ((p - 0.05) / 0.55)
                        else -> 0.85 * (1.0 - (p - 0.60) / 0.40).pow(1.5)
                    }

                    // Radiant soaring major-9th crystalline halo (holds & climbs brightly — zero droop!)
                    val chorus = sin(2.0 * PI * 14.0 * dt) * 24.0
                    p1 += 2.0 * PI * (2480.0 + 240.0 * p + chorus) / sampleRate
                    p2 += 2.0 * PI * (3120.0 + 300.0 * p - chorus) / sampleRate
                    p3 += 2.0 * PI * (1860.0 + 180.0 * p) / sampleRate
                    p4 += 2.0 * PI * (148.0 + 24.0 * p) / sampleRate

                    val ring = sin(p1) * 0.28 +
                        sin(p2) * 0.22 +
                        sin(p3) * 0.24 +
                        sin(p4) * (0.24 + 0.20 * crack) +
                        brightNoise * (0.48 + 0.42 * crack)
                    tanh(ring * 1.38) * flashEnv * 0.94
                }
            }

            pcmBuffer[i] = (sample.coerceIn(-0.98, 0.98) * Short.MAX_VALUE).toInt().toShort()
        }

        playShortPcmBuffer(pcmBuffer, sampleRate)
    }

    /**
     * 4. Final Flash Charge & Colossal Golden Cannon Blast (~3.40s):
     * Stage 1 (0.0s - 1.70s): Vegeta's roaring golden lightning turbine climb & Super Saiyan arcs.
     * Stage 2 (1.70s - 1.84s): Twin-palm high-voltage arc convergence surge.
     * Stage 3 (1.84s - 3.40s): FINAL FLASH GOLDEN CANNON BLAST! Massive scorching saw-harmonic
     *   beam eruption, fierce thunderbolt whips, and relentless plasma turbine roar.
     */
    suspend fun playFinalFlashChargeSound() = withContext(Dispatchers.IO) {
        stop()
        isStopped.set(false)

        val sampleRate = 44_100
        val durationSeconds = 3.40
        val totalSamples = (sampleRate * durationSeconds).toInt()
        val pcmBuffer = ShortArray(totalSamples)

        val rng = Random(31415)
        var phaseSaw = 0.0
        var phaseHarm = 0.0
        var phaseHigh = 0.0
        var phaseSub = 0.0
        var phaseZap = 0.0
        var stormNoise = 0.0
        var jetBright = 0.0

        for (i in 0 until totalSamples) {
            val t = i.toDouble() / sampleRate
            val white = rng.nextDouble() * 2.0 - 1.0
            stormNoise = stormNoise * 0.68 + white * 0.32
            jetBright = jetBright * 0.42 + white * 0.58

            val sample = when {
                // Stage 1: Roaring golden lightning charge-up (0.0s - 1.70s)
                t < 1.70 -> {
                    val p = t / 1.70
                    val curve = p.pow(1.35)
                    val baseFreq = 180.0 + 520.0 * curve
                    val subFreq = 62.0 + 48.0 * p

                    val tremor = sin(2.0 * PI * (12.0 + 28.0 * p) * t)
                    phaseSaw += 2.0 * PI * (baseFreq + tremor * 38.0) / sampleRate
                    phaseHarm += 2.0 * PI * (baseFreq * 2.02) / sampleRate
                    phaseSub += 2.0 * PI * subFreq / sampleRate

                    val gritty = tanh((sin(phaseSaw) + 0.52 * sin(phaseHarm)) * 2.0)

                    val boltBurst = if (rng.nextDouble() > 0.986 - 0.008 * p) {
                        phaseZap += 2.0 * PI * (2700.0 + rng.nextDouble() * 2300.0) / sampleRate
                        (sin(phaseZap) * 0.5 + (rng.nextDouble() * 2.0 - 1.0) * 0.5) * 0.55
                    } else 0.0

                    val env = (t / 0.14).coerceIn(0.0, 1.0) * (0.44 + 0.56 * p)
                    val mix = gritty * 0.36 +
                        sin(phaseSub) * 0.38 +
                        stormNoise * (0.20 + 0.26 * p) +
                        boltBurst
                    tanh(mix * 1.32) * env
                }

                // Stage 2: Twin-palm high-voltage arc convergence snap (1.70s - 1.84s)
                t < 1.84 -> {
                    val p = (t - 1.70) / 0.14
                    phaseHigh += 2.0 * PI * (1480.0 + 820.0 * p) / sampleRate
                    val snap = 0.50 + 0.50 * p
                    tanh((sin(phaseHigh) * 0.45 + jetBright * 0.38) * 1.35) * snap
                }

                // Stage 3: COLOSSAL FINAL FLASH CANNON BLAST (1.84s - 3.40s)
                else -> {
                    val dt = t - 1.84
                    val p = (dt / 1.56).coerceIn(0.0, 1.0)
                    val impact = exp(-12.0 * dt)
                    val env = when {
                        p < 0.05 -> 0.88 + 0.12 * (p / 0.05)
                        p < 0.68 -> 1.0 - 0.10 * ((p - 0.05) / 0.63)
                        else -> 0.90 * (1.0 - (p - 0.68) / 0.32).pow(1.45)
                    }

                    // Fierce rising golden beam sawtooth harmonics + electric lightning roar
                    val beamFreq = 520.0 + 180.0 * p
                    phaseSaw += 2.0 * PI * beamFreq / sampleRate
                    phaseHarm += 2.0 * PI * (beamFreq * 2.01) / sampleRate
                    phaseHigh += 2.0 * PI * (beamFreq * 3.03) / sampleRate
                    phaseSub += 2.0 * PI * (96.0 + 18.0 * p) / sampleRate

                    val lightningWhip = if (rng.nextDouble() > 0.978) {
                        phaseZap += 2.0 * PI * (3100.0 + rng.nextDouble() * 2400.0) / sampleRate
                        sin(phaseZap) * 0.62
                    } else 0.0

                    val scorching = tanh((sin(phaseSaw) + 0.55 * sin(phaseHarm) + 0.35 * sin(phaseHigh)) * 1.9)
                    val blast = scorching * 0.36 +
                        sin(phaseSub) * (0.30 + 0.25 * impact) +
                        jetBright * (0.62 + 0.36 * impact) +
                        stormNoise * 0.22 +
                        lightningWhip
                    tanh(blast * 1.50) * env * 0.96
                }
            }

            pcmBuffer[i] = (sample.coerceIn(-0.98, 0.98) * Short.MAX_VALUE).toInt().toShort()
        }

        playShortPcmBuffer(pcmBuffer, sampleRate)
    }

    /**
     * 5. Spirit Bomb (Genki Dama) Gathering & Supernova Attack (~3.45s):
     * Stage 1 (0.0s - 1.78s): Sweeping celestial energy gathering into a colossal radiant sphere.
     * Stage 2 (1.78s - 3.45s): SPIRIT BOMB LAUNCH & RADIANT SUPERNOVA DETONATION!
     *   Soaring heavenly energy beam release erupting into a shimmering cosmic shockwave.
     */
    suspend fun playSpiritBombChargeSound() = withContext(Dispatchers.IO) {
        stop()
        isStopped.set(false)

        val sampleRate = 44_100
        val durationSeconds = 3.45
        val totalSamples = (sampleRate * durationSeconds).toInt()
        val pcmBuffer = ShortArray(totalSamples)

        val rng = Random(8008)
        var pRoot = 0.0
        var pFifth = 0.0
        var pOct = 0.0
        var pHigh = 0.0
        var pSub = 0.0
        var airNoise = 0.0
        var novaNoise = 0.0

        for (i in 0 until totalSamples) {
            val t = i.toDouble() / sampleRate
            val white = rng.nextDouble() * 2.0 - 1.0
            airNoise = airNoise * 0.85 + white * 0.15
            novaNoise = novaNoise * 0.48 + white * 0.52

            val sample = when {
                // Stage 1: Celestial gathering chord rising skyward (0.0s - 1.78s)
                t < 1.78 -> {
                    val p = t / 1.78
                    val env = (t / 0.24).coerceIn(0.0, 1.0) * (0.42 + 0.58 * p)
                    val lift = 1.0 + 0.55 * p.pow(1.3)
                    val fRoot = 293.66 * lift
                    val fFifth = 440.0 * lift
                    val fOct = 587.33 * lift
                    val fHigh = 1174.66 * (1.0 + 0.65 * p)
                    val fSub = 73.42 * (1.0 + 0.25 * p)

                    val pulse = 0.72 + 0.28 * sin(2.0 * PI * (3.5 + 7.5 * p) * t)

                    pRoot += 2.0 * PI * fRoot / sampleRate
                    pFifth += 2.0 * PI * fFifth / sampleRate
                    pOct += 2.0 * PI * fOct / sampleRate
                    pHigh += 2.0 * PI * fHigh / sampleRate
                    pSub += 2.0 * PI * fSub / sampleRate

                    val orb = (
                        sin(pSub) * 0.30 +
                            sin(pRoot) * 0.26 +
                            sin(pFifth) * 0.22 +
                            sin(pOct) * 0.18 +
                            sin(pHigh) * (0.14 * p) +
                            airNoise * (0.14 + 0.18 * p)
                        ) * pulse * env
                    tanh(orb * 1.24)
                }

                // Stage 2: SPIRIT BOMB SUPERNOVA RELEASE & COSMIC IMPACT BLAST (1.78s - 3.45s)
                else -> {
                    val dt = t - 1.78
                    val p = (dt / 1.67).coerceIn(0.0, 1.0)
                    val impact = exp(-10.0 * dt)
                    val env = when {
                        p < 0.06 -> 0.85 + 0.15 * (p / 0.06)
                        p < 0.65 -> 1.0 - 0.12 * ((p - 0.06) / 0.59)
                        else -> 0.88 * (1.0 - (p - 0.65) / 0.35).pow(1.4)
                    }

                    // Majestic soaring celestial supernova chord + shimmering starlight roar
                    val soar = 1.0 + 0.22 * p
                    pRoot += 2.0 * PI * (587.33 * soar) / sampleRate
                    pFifth += 2.0 * PI * (880.0 * soar) / sampleRate
                    pOct += 2.0 * PI * (1174.66 * soar) / sampleRate
                    pHigh += 2.0 * PI * (2349.32 * soar) / sampleRate
                    pSub += 2.0 * PI * (98.0 + 16.0 * p) / sampleRate

                    val starSpark = if (rng.nextDouble() > 0.982) {
                        sin(2.0 * PI * (2600.0 + rng.nextDouble() * 2000.0) * t) * 0.45
                    } else 0.0

                    val nova = sin(pSub) * (0.30 + 0.26 * impact) +
                        sin(pRoot) * 0.22 +
                        sin(pFifth) * 0.20 +
                        sin(pOct) * 0.18 +
                        sin(pHigh) * 0.14 +
                        novaNoise * (0.56 + 0.36 * impact) +
                        starSpark
                    tanh(nova * 1.46) * env * 0.95
                }
            }

            pcmBuffer[i] = (sample.coerceIn(-0.98, 0.98) * Short.MAX_VALUE).toInt().toShort()
        }

        playShortPcmBuffer(pcmBuffer, sampleRate)
    }

    /**
     * 6. Galick Gun Charge & Blazing Violet Laser Attack (~3.25s):
     * Stage 1 (0.0s - 1.58s): Sharp aggressive Saiyan purple-crimson FM pulse climb.
     * Stage 2 (1.58s - 1.72s): Piercing razor laser lock-in spike.
     * Stage 3 (1.72s - 3.25s): BLAZING GALICK GUN BEAM ATTACK! Scorching high-frequency FM
     *   violet plasma laser launch, roaring fiery thrust, and crisp crackling energy trail.
     */
    suspend fun playGalickGunChargeSound() = withContext(Dispatchers.IO) {
        stop()
        isStopped.set(false)

        val sampleRate = 44_100
        val durationSeconds = 3.25
        val totalSamples = (sampleRate * durationSeconds).toInt()
        val pcmBuffer = ShortArray(totalSamples)

        val rng = Random(24000)
        var pCarrier = 0.0
        var pMod = 0.0
        var pEdge = 0.0
        var pSub = 0.0
        var hiss = 0.0
        var jetRoar = 0.0

        for (i in 0 until totalSamples) {
            val t = i.toDouble() / sampleRate
            val white = rng.nextDouble() * 2.0 - 1.0
            hiss = hiss * 0.65 + white * 0.35
            jetRoar = jetRoar * 0.40 + white * 0.60

            val sample = when {
                // Stage 1: Aggressive pulsing violet-crimson FM whine (0.0s - 1.58s)
                t < 1.58 -> {
                    val p = t / 1.58
                    val curve = p.pow(1.32)
                    val carrierFreq = 280.0 + 820.0 * curve
                    val modFreq = carrierFreq * 0.5
                    val subFreq = 68.0 + 52.0 * p

                    pMod += 2.0 * PI * modFreq / sampleRate
                    val fmIndex = 100.0 + 220.0 * p
                    pCarrier += 2.0 * PI * (carrierFreq + sin(pMod) * fmIndex) / sampleRate
                    pSub += 2.0 * PI * subFreq / sampleRate

                    val staccato = 0.65 + 0.35 * abs(sin(2.0 * PI * (7.0 + 13.0 * p) * t))
                    val env = (t / 0.13).coerceIn(0.0, 1.0) * (0.45 + 0.55 * p)
                    val raw = sin(pCarrier) * 0.44 +
                        sin(pSub) * 0.34 +
                        hiss * (0.20 + 0.24 * p)
                    tanh(raw * 1.44) * staccato * env
                }

                // Stage 2: Razor laser lock-in spike (1.58s - 1.72s)
                t < 1.72 -> {
                    val p = (t - 1.58) / 0.14
                    pEdge += 2.0 * PI * (1350.0 + 920.0 * p) / sampleRate
                    tanh((sin(pEdge) * 0.46 + jetRoar * 0.34) * 1.38) * (0.52 + 0.48 * p)
                }

                // Stage 3: BLAZING GALICK GUN VIOLET LASER BEAM LAUNCH (1.72s - 3.25s)
                else -> {
                    val dt = t - 1.72
                    val p = (dt / 1.53).coerceIn(0.0, 1.0)
                    val impact = exp(-13.0 * dt)
                    val env = when {
                        p < 0.05 -> 0.88 + 0.12 * (p / 0.05)
                        p < 0.68 -> 1.0 - 0.10 * ((p - 0.05) / 0.63)
                        else -> 0.90 * (1.0 - (p - 0.68) / 0.32).pow(1.45)
                    }

                    // Scorching rising violet FM laser thrust — relentless bright attack power!
                    val laserFreq = 780.0 + 240.0 * p
                    pMod += 2.0 * PI * (laserFreq * 0.5) / sampleRate
                    pCarrier += 2.0 * PI * (laserFreq + sin(pMod) * 165.0) / sampleRate
                    pEdge += 2.0 * PI * (laserFreq * 2.01) / sampleRate
                    pSub += 2.0 * PI * (94.0 + 18.0 * p) / sampleRate

                    val crackle = if (rng.nextDouble() > 0.980) {
                        (rng.nextDouble() * 2.0 - 1.0) * 0.58
                    } else 0.0

                    val blast = sin(pCarrier) * 0.36 +
                        sin(pEdge) * 0.22 +
                        sin(pSub) * (0.28 + 0.24 * impact) +
                        jetRoar * (0.64 + 0.36 * impact) +
                        crackle
                    tanh(blast * 1.50) * env * 0.96
                }
            }

            pcmBuffer[i] = (sample.coerceIn(-0.98, 0.98) * Short.MAX_VALUE).toInt().toShort()
        }

        playShortPcmBuffer(pcmBuffer, sampleRate)
    }

    /**
     * Plays raw 16-bit signed little-endian mono PCM audio returned by Gemini TTS
     * (or automatically handles RIFF/WAV files if wrapped in a WAV header) through our
     * studio vocal mastering chain (formant deepening + multi-band biquad bass EQ +
     * warm chest harmonic enhancer + broadcast compressor) with clean hardware draining.
     */
    suspend fun playPcmAudio(
        pcmBytes: ByteArray,
        sampleRate: Int = 24_000,
        mastering: com.example.ai.VocalMasteringProfile = DEFAULT_VOCAL_MASTERING
    ) = withContext(Dispatchers.IO) {
        stop()
        isStopped.set(false)
        if (pcmBytes.isEmpty()) return@withContext

        // Auto-strip WAV header if present so we can master the raw 16-bit PCM cleanly
        val (rawPcm, resolvedRate) = extractPcmIfWav(pcmBytes, sampleRate)
        if (rawPcm.isEmpty()) return@withContext

        var track: AudioTrack? = null
        var completedNormally = false
        try {
            val minBuf = AudioTrack.getMinBufferSize(
                resolvedRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            ).coerceAtLeast(4096)

            val audioAttributes = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_MEDIA)
                .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                .build()

            val format = AudioFormat.Builder()
                .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                .setSampleRate(resolvedRate)
                .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                .build()

            track = AudioTrack.Builder()
                .setAudioAttributes(audioAttributes)
                .setAudioFormat(format)
                .setBufferSizeInBytes(minBuf * 2)
                .setTransferMode(AudioTrack.MODE_STREAM)
                .build()

            val masteredPcm = applyStudioDeepVoiceMastering(rawPcm, resolvedRate, mastering)
            val totalFrames = masteredPcm.size / 2

            activeAudioTrack = track
            track.play()

            val chunkSize = 4096
            var offset = 0
            while (offset < masteredPcm.size && !isStopped.get() && currentCoroutineContext().isActive) {
                val len = minOf(chunkSize, masteredPcm.size - offset)
                val written = track.write(masteredPcm, offset, len)
                if (written < 0) break
                offset += len
            }

            // Wait cleanly for the hardware buffer to finish draining before stopping
            if (!isStopped.get() && currentCoroutineContext().isActive) {
                val tailSilence = ByteArray((resolvedRate / 4) * 2) // 250ms silence tail
                track.write(tailSilence, 0, tailSilence.size)
                waitForTrackDrain(track, totalFrames, resolvedRate)
                completedNormally = true
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Throwable) {
            Log.w(TAG, "AudioTrack PCM playback unavailable or interrupted: ${e.message}")
        } finally {
            safeReleaseTrack(track, flushImmediately = !completedNormally)
        }
    }

    /**
     * Plays a WAV file (such as from on-device TTS synthesizeToFile) through our exact same
     * studio deep-bass vocal mastering pipeline so fallback voices sound warm, realistic, and deep.
     */
    suspend fun playWavFileWithBassBoost(
        wavFile: File,
        mastering: com.example.ai.VocalMasteringProfile = DEFAULT_VOCAL_MASTERING
    ) {
        if (!wavFile.exists() || wavFile.length() < 44L) return
        val bytes = withContext(Dispatchers.IO) { wavFile.readBytes() }
        playPcmAudio(bytes, sampleRate = 22_050, mastering = mastering)
    }

    /**
     * Studio-grade vocal mastering chain for hyper-realistic, deep-bass character voices:
     * 1. Catmull-Rom 4-point cubic resampling (pitchScale < 1.0) to naturally lower vocal
     *    fundamental & vocal-tract formants with zero metallic phase-vocoder artifacts.
     * 2. 42 Hz 2nd-order High-Pass Filter to eliminate sub-audible rumble/DC offset.
     * 3. 145 Hz 2nd-order RBJ Low-Shelf boost (+5.5 to +12 dB) for rich, booming chest bass.
     * 4. Warm analog chest harmonic + sub-octave body exciter so deep bass translates
     *    powerfully even on compact smartphone speakers.
     * 5. 390 Hz Peaking EQ cut (-2.8 dB) to remove boxy/muddy phone-speaker resonance.
     * 6. 3300 Hz Studio Presence Peaking EQ boost (+2.1 to +2.8 dB) to bring out realistic
     *    human breath, vocal grit, and crisp articulation over the deep bass foundation.
     * 7. Smooth broadcast vocal dynamics compressor + soft analog saturation limiter.
     */
    private fun applyStudioDeepVoiceMastering(
        pcmBytes: ByteArray,
        sampleRate: Int,
        profile: com.example.ai.VocalMasteringProfile
    ): ByteArray {
        val rawCount = pcmBytes.size / 2
        if (rawCount < 4) return pcmBytes

        // Decode 16-bit LE PCM to normalized Double buffer
        val rawSamples = DoubleArray(rawCount)
        for (i in 0 until rawCount) {
            val lo = pcmBytes[i * 2].toInt() and 0xFF
            val hi = pcmBytes[i * 2 + 1].toInt()
            rawSamples[i] = ((hi shl 8) or lo).toShort().toDouble() / 32768.0
        }

        // Step 1: Smooth Catmull-Rom cubic pitch/formant deepening
        val pitchScale = profile.pitchScale.coerceIn(0.84, 1.0)
        val working = if (pitchScale < 0.995) {
            resampleCubic(rawSamples, pitchScale)
        } else {
            rawSamples
        }

        // Step 2: Configure RBJ biquad studio EQ & bass-exciter filters
        val sr = sampleRate.toDouble()
        val dcHpf = BiquadFilter.highPass(sr, freqHz = 42.0, q = 0.707)
        val bassShelf = BiquadFilter.lowShelf(
            sr,
            freqHz = 145.0,
            gainDb = profile.bassBoostDb.coerceIn(0.0, 13.0),
            slope = 0.72
        )
        val mudCut = BiquadFilter.peakingEq(sr, freqHz = 390.0, gainDb = -2.8, q = 1.15)
        val presenceBoost = BiquadFilter.peakingEq(
            sr,
            freqHz = 3300.0,
            gainDb = profile.presenceDb.coerceIn(0.0, 4.5),
            q = 0.85
        )
        // Warm sub-harmonic chest-bass extractor (band-limited <= 160 Hz, sub body <= 95 Hz)
        val lowBandLpf = BiquadFilter.lowPass(sr, freqHz = 160.0, q = 0.707)
        val subSmoothLpf = BiquadFilter.lowPass(sr, freqHz = 95.0, q = 0.707)

        val subMix = profile.subHarmonicMix.coerceIn(0.0, 0.45)
        val attackCoeff = exp(-1.0 / (0.006 * sr))   // 6 ms compressor attack
        val releaseCoeff = exp(-1.0 / (0.085 * sr))  // 85 ms compressor release
        val threshold = 0.22                         // ~ -13 dBFS
        val ratio = 2.6

        var prevLow = 0.0
        var subPolarity = 1.0
        var envDetector = 0.0
        var peakAbs = 0.0

        val mastered = DoubleArray(working.size)
        for (i in working.indices) {
            val clean = dcHpf.process(working[i])

            // Extract low vocal chest energy for psychoacoustic bass + warm tube harmonics
            val lowBand = lowBandLpf.process(clean)
            if (prevLow <= 0.0 && lowBand > 0.0) {
                subPolarity = -subPolarity
            }
            prevLow = lowBand

            val lowAbs = abs(lowBand)
            // Silky sub-octave chest body + warm 2nd harmonic saturation (cuts cleanly on phone speakers)
            val subBody = subSmoothLpf.process(subPolarity * lowAbs)
            val warmTube = tanh(lowBand * 2.2) - lowBand * 0.35
            val bassExcitement = (subBody * 0.52 + warmTube * 0.48) * subMix

            // Multi-band studio vocal EQ: deep chest shelf -> clear boxy mud -> crisp breath/grit
            var shaped = bassShelf.process(clean)
            shaped += bassExcitement
            shaped = mudCut.process(shaped)
            shaped = presenceBoost.process(shaped)

            // Smooth broadcast vocal compressor (lifts gritty breaths & controls loud peaks)
            val level = abs(shaped)
            val envCoeff = if (level > envDetector) attackCoeff else releaseCoeff
            envDetector = envCoeff * envDetector + (1.0 - envCoeff) * level

            val compGain = if (envDetector > threshold) {
                val over = envDetector / threshold
                over.pow((1.0 / ratio) - 1.0)
            } else {
                1.0
            }

            // Gentle makeup gain + soft analog limiter
            val output = tanh(shaped * compGain * 1.18)
            mastered[i] = output
            val absOut = abs(output)
            if (absOut > peakAbs) peakAbs = absOut
        }

        // Gentle peak normalization to keep every character loud, rich, and balanced
        val normScale = if (peakAbs > 0.02) (0.94 / peakAbs).coerceAtMost(1.35) else 1.0
        val out = ByteArray(mastered.size * 2)
        for (i in mastered.indices) {
            val finalSample = (mastered[i] * normScale).coerceIn(-0.98, 0.98)
            val outShort = (finalSample * Short.MAX_VALUE).toInt().toShort()
            out[i * 2] = (outShort.toInt() and 0xFF).toByte()
            out[i * 2 + 1] = ((outShort.toInt() shr 8) and 0xFF).toByte()
        }
        return out
    }

    /**
     * 4-point Catmull-Rom cubic interpolation resampler for natural vocal pitch & formant deepening.
     */
    private fun resampleCubic(input: DoubleArray, pitchScale: Double): DoubleArray {
        val outLen = (input.size / pitchScale).toInt().coerceAtLeast(1)
        val out = DoubleArray(outLen)
        val lastIdx = input.size - 1
        for (i in 0 until outLen) {
            val srcPos = i * pitchScale
            val idx = srcPos.toInt()
            val frac = srcPos - idx
            val y0 = input[(idx - 1).coerceIn(0, lastIdx)]
            val y1 = input[idx.coerceIn(0, lastIdx)]
            val y2 = input[(idx + 1).coerceIn(0, lastIdx)]
            val y3 = input[(idx + 2).coerceIn(0, lastIdx)]

            val a0 = -0.5 * y0 + 1.5 * y1 - 1.5 * y2 + 0.5 * y3
            val a1 = y0 - 2.5 * y1 + 2.0 * y2 - 0.5 * y3
            val a2 = -0.5 * y0 + 0.5 * y2
            val a3 = y1
            out[i] = ((a0 * frac + a1) * frac + a2) * frac + a3
        }
        return out
    }

    /**
     * Standard RBJ Audio EQ Cookbook 2nd-order IIR Biquad filter (Direct Form II Transposed).
     */
    private class BiquadFilter(
        private val b0: Double,
        private val b1: Double,
        private val b2: Double,
        private val a1: Double,
        private val a2: Double
    ) {
        private var z1 = 0.0
        private var z2 = 0.0

        fun process(x: Double): Double {
            val y = b0 * x + z1
            z1 = b1 * x - a1 * y + z2
            z2 = b2 * x - a2 * y
            return y
        }

        companion object {
            fun highPass(sampleRate: Double, freqHz: Double, q: Double): BiquadFilter {
                val w0 = 2.0 * PI * freqHz / sampleRate
                val cosW0 = cos(w0)
                val alpha = sin(w0) / (2.0 * q)
                val a0 = 1.0 + alpha
                return BiquadFilter(
                    b0 = ((1.0 + cosW0) * 0.5) / a0,
                    b1 = -(1.0 + cosW0) / a0,
                    b2 = ((1.0 + cosW0) * 0.5) / a0,
                    a1 = (-2.0 * cosW0) / a0,
                    a2 = (1.0 - alpha) / a0
                )
            }

            fun lowPass(sampleRate: Double, freqHz: Double, q: Double): BiquadFilter {
                val w0 = 2.0 * PI * freqHz / sampleRate
                val cosW0 = cos(w0)
                val alpha = sin(w0) / (2.0 * q)
                val a0 = 1.0 + alpha
                return BiquadFilter(
                    b0 = ((1.0 - cosW0) * 0.5) / a0,
                    b1 = (1.0 - cosW0) / a0,
                    b2 = ((1.0 - cosW0) * 0.5) / a0,
                    a1 = (-2.0 * cosW0) / a0,
                    a2 = (1.0 - alpha) / a0
                )
            }

            fun lowShelf(
                sampleRate: Double,
                freqHz: Double,
                gainDb: Double,
                slope: Double
            ): BiquadFilter {
                val amp = 10.0.pow(gainDb / 40.0)
                val w0 = 2.0 * PI * freqHz / sampleRate
                val cosW0 = cos(w0)
                val sinW0 = sin(w0)
                val alpha = sinW0 * 0.5 * kotlin.math.sqrt((amp + 1.0 / amp) * (1.0 / slope - 1.0) + 2.0)
                val twoSqrtAAlpha = 2.0 * kotlin.math.sqrt(amp) * alpha

                val a0 = (amp + 1.0) + (amp - 1.0) * cosW0 + twoSqrtAAlpha
                return BiquadFilter(
                    b0 = (amp * ((amp + 1.0) - (amp - 1.0) * cosW0 + twoSqrtAAlpha)) / a0,
                    b1 = (2.0 * amp * ((amp - 1.0) - (amp + 1.0) * cosW0)) / a0,
                    b2 = (amp * ((amp + 1.0) - (amp - 1.0) * cosW0 - twoSqrtAAlpha)) / a0,
                    a1 = (-2.0 * ((amp - 1.0) + (amp + 1.0) * cosW0)) / a0,
                    a2 = ((amp + 1.0) + (amp - 1.0) * cosW0 - twoSqrtAAlpha) / a0
                )
            }

            fun peakingEq(
                sampleRate: Double,
                freqHz: Double,
                gainDb: Double,
                q: Double
            ): BiquadFilter {
                val amp = 10.0.pow(gainDb / 40.0)
                val w0 = 2.0 * PI * freqHz / sampleRate
                val cosW0 = cos(w0)
                val alpha = sin(w0) / (2.0 * q)
                val a0 = 1.0 + alpha / amp
                return BiquadFilter(
                    b0 = (1.0 + alpha * amp) / a0,
                    b1 = (-2.0 * cosW0) / a0,
                    b2 = (1.0 - alpha * amp) / a0,
                    a1 = (-2.0 * cosW0) / a0,
                    a2 = (1.0 - alpha / amp) / a0
                )
            }
        }
    }

    /**
     * Extracts raw 16-bit mono PCM payload and sample rate if [bytes] has a standard RIFF/WAVE header.
     */
    private fun extractPcmIfWav(bytes: ByteArray, fallbackSampleRate: Int): Pair<ByteArray, Int> {
        if (bytes.size < 44) return bytes to fallbackSampleRate
        val isRiff = bytes[0] == 'R'.code.toByte() &&
            bytes[1] == 'I'.code.toByte() &&
            bytes[2] == 'F'.code.toByte() &&
            bytes[3] == 'F'.code.toByte() &&
            bytes[8] == 'W'.code.toByte() &&
            bytes[9] == 'A'.code.toByte() &&
            bytes[10] == 'V'.code.toByte() &&
            bytes[11] == 'E'.code.toByte()
        if (!isRiff) return bytes to fallbackSampleRate

        val channels = ((bytes[23].toInt() and 0xFF) shl 8) or (bytes[22].toInt() and 0xFF)
        val parsedRate = (bytes[24].toInt() and 0xFF) or
            ((bytes[25].toInt() and 0xFF) shl 8) or
            ((bytes[26].toInt() and 0xFF) shl 16) or
            ((bytes[27].toInt() and 0xFF) shl 24)
        val bitsPerSample = ((bytes[35].toInt() and 0xFF) shl 8) or (bytes[34].toInt() and 0xFF)

        if (channels != 1 || bitsPerSample != 16 || parsedRate !in 8000..96000) {
            return bytes to fallbackSampleRate
        }

        // Locate the "data" subchunk safely (handles extended WAV headers)
        var pos = 12
        while (pos + 8 <= bytes.size) {
            val id0 = bytes[pos]
            val id1 = bytes[pos + 1]
            val id2 = bytes[pos + 2]
            val id3 = bytes[pos + 3]
            val chunkSize = (bytes[pos + 4].toInt() and 0xFF) or
                ((bytes[pos + 5].toInt() and 0xFF) shl 8) or
                ((bytes[pos + 6].toInt() and 0xFF) shl 16) or
                ((bytes[pos + 7].toInt() and 0xFF) shl 24)
            if (id0 == 'd'.code.toByte() && id1 == 'a'.code.toByte() &&
                id2 == 't'.code.toByte() && id3 == 'a'.code.toByte()
            ) {
                val dataStart = pos + 8
                val dataEnd = (dataStart + chunkSize).coerceAtMost(bytes.size)
                if (dataEnd > dataStart) {
                    return bytes.copyOfRange(dataStart, dataEnd) to parsedRate
                }
                break
            }
            if (chunkSize <= 0) break
            pos += 8 + chunkSize + (chunkSize and 1)
        }
        return bytes.copyOfRange(44, bytes.size) to parsedRate
    }

    /**
     * Plays container-encoded audio (WAV/MP3/OGG) returned by Gemini TTS via MediaPlayer,
     * routing WAV through our studio deep-bass PCM pipeline and attaching hardware BassBoost
     * for compressed containers.
     */
    suspend fun playEncodedAudio(
        context: Context,
        audioBytes: ByteArray,
        mimeType: String,
        mastering: com.example.ai.VocalMasteringProfile = DEFAULT_VOCAL_MASTERING
    ) = withContext(Dispatchers.IO) {
        stop()
        isStopped.set(false)
        if (audioBytes.isEmpty()) return@withContext

        // If it's a 16-bit mono WAV, route through our studio deep-bass AudioTrack pipeline!
        if (mimeType.contains("wav", ignoreCase = true)) {
            val (pcm, rate) = extractPcmIfWav(audioBytes, 24_000)
            if (pcm !== audioBytes) {
                playPcmAudio(pcm, rate, mastering)
                return@withContext
            }
        }

        val ext = when {
            mimeType.contains("wav", ignoreCase = true) -> "wav"
            mimeType.contains("ogg", ignoreCase = true) -> "ogg"
            else -> "mp3"
        }
        val tempFile = File(context.cacheDir, "vegeta_voice_${System.currentTimeMillis()}.$ext")
        var player: MediaPlayer? = null
        var hwBassBoost: android.media.audiofx.BassBoost? = null

        try {
            tempFile.writeBytes(audioBytes)
            player = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .build()
                )
                setDataSource(tempFile.absolutePath)
                prepare()
            }
            // Attach hardware BassBoost as fallback for compressed audio containers
            try {
                val strength = ((mastering.bassBoostDb / 12.0) * 950.0).toInt().coerceIn(300, 1000).toShort()
                hwBassBoost = android.media.audiofx.BassBoost(0, player.audioSessionId).apply {
                    if (strengthSupported) setStrength(strength)
                    enabled = true
                }
            } catch (_: Throwable) {
            }
            activeMediaPlayer = player
            player.start()

            while (!isStopped.get() && currentCoroutineContext().isActive && player.isPlaying) {
                delay(50)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Throwable) {
            Log.w(TAG, "MediaPlayer playback failed: ${e.message}")
        } finally {
            try {
                hwBassBoost?.enabled = false
                hwBassBoost?.release()
            } catch (_: Throwable) {
            }
            try {
                if (player?.isPlaying == true) player.stop()
                player?.release()
            } catch (_: Throwable) {
            }
            if (activeMediaPlayer === player) activeMediaPlayer = null
            tempFile.delete()
        }
    }

    private suspend fun playShortPcmBuffer(samples: ShortArray, sampleRate: Int) {
        var track: AudioTrack? = null
        var completedNormally = false
        try {
            val minBuf = AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            ).coerceAtLeast(4096)

            val audioAttributes = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_MEDIA)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()

            val format = AudioFormat.Builder()
                .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                .setSampleRate(sampleRate)
                .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                .build()

            track = AudioTrack.Builder()
                .setAudioAttributes(audioAttributes)
                .setAudioFormat(format)
                .setBufferSizeInBytes(minBuf * 2)
                .setTransferMode(AudioTrack.MODE_STREAM)
                .build()

            activeAudioTrack = track
            track.play()

            val chunkSize = 2048
            var offset = 0
            while (offset < samples.size && !isStopped.get() && currentCoroutineContext().isActive) {
                val len = minOf(chunkSize, samples.size - offset)
                val written = track.write(samples, offset, len)
                if (written < 0) break
                offset += len
            }

            if (!isStopped.get() && currentCoroutineContext().isActive) {
                waitForTrackDrain(track, samples.size, sampleRate)
                completedNormally = true
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Throwable) {
            Log.w(TAG, "Sound synthesis skipped (no audio hardware): ${e.message}")
        } finally {
            safeReleaseTrack(track, flushImmediately = !completedNormally)
        }
    }

    private suspend fun waitForTrackDrain(
        track: AudioTrack,
        targetFrames: Int,
        sampleRate: Int
    ) {
        val maxWaitMs = ((targetFrames.toLong() * 1000L) / sampleRate).coerceAtMost(2000L) + 300L
        val start = System.currentTimeMillis()
        while (!isStopped.get() && currentCoroutineContext().isActive) {
            val played = try {
                track.playbackHeadPosition
            } catch (_: Throwable) {
                break
            }
            if (played >= targetFrames) break
            if (System.currentTimeMillis() - start > maxWaitMs) break
            delay(35)
        }
    }

    fun stop() {
        isStopped.set(true)
        safeReleaseTrack(activeAudioTrack, flushImmediately = true)
        activeAudioTrack = null
        try {
            activeMediaPlayer?.let {
                if (it.isPlaying) it.stop()
                it.release()
            }
        } catch (_: Throwable) {
        }
        activeMediaPlayer = null
    }

    private fun safeReleaseTrack(track: AudioTrack?, flushImmediately: Boolean) {
        if (track == null) return
        try {
            if (track.playState == AudioTrack.PLAYSTATE_PLAYING) {
                if (flushImmediately) {
                    track.pause()
                    track.flush()
                }
                track.stop()
            }
            track.release()
        } catch (_: Throwable) {
        }
        if (activeAudioTrack === track) {
            activeAudioTrack = null
        }
    }

    companion object {
        val DEFAULT_VOCAL_MASTERING = com.example.ai.VocalMasteringProfile(
            bassBoostDb = 9.0,
            pitchScale = 0.92,
            subHarmonicMix = 0.26,
            presenceDb = 2.4
        )

        fun parsePcmSampleRate(mimeType: String): Int {
            val match = Regex("rate=(\\d+)").find(mimeType)
            return match?.groupValues?.getOrNull(1)?.toIntOrNull() ?: 24_000
        }
    }
}
