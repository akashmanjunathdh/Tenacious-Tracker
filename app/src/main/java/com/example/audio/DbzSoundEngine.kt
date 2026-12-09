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
     * Synthesizes and plays the cinema-grade anime DSP sound effect for the selected DBZ attack
     * (sweeping SVF plasma jets, flanged Ki warbles, multi-ms lightning whips, chest-thumping
     * cannon sub-drops, and battlefield early-reflection reverb).
     */
    suspend fun playEnergyAttackSound(attack: EnergyAttack) = withContext(Dispatchers.IO) {
        stop()
        isStopped.set(false)
        val pcmBuffer = EnergyAttackSoundSynth.synthesize(attack)
        if (!isStopped.get() && currentCoroutineContext().isActive) {
            playShortPcmBuffer(pcmBuffer, EnergyAttackSoundSynth.SAMPLE_RATE)
        }
    }

    /**
     * Quietly pre-synthesizes the next queued [EnergyAttack] on a background worker so tapping
     * the Thunder trigger starts cinema DSP audio in <2ms, frame-locked with the visual blast.
     */
    suspend fun prewarmEnergyAttack(attack: EnergyAttack) = withContext(Dispatchers.Default) {
        EnergyAttackSoundSynth.prewarm(attack)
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
     * studio deep-bass vocal mastering pipeline so offline voices sound warm, realistic, and deep.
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
     * Runs the studio deep-bass vocal mastering chain once on a local WAV file and returns
     * `(masteredPcm16LeBytes, sampleRate)` so the mastered voice can be pre-saved permanently
     * on device storage for instant 0ms offline replay.
     */
    fun masterWavToRawPcm(
        wavBytes: ByteArray,
        mastering: com.example.ai.VocalMasteringProfile = DEFAULT_VOCAL_MASTERING
    ): Pair<ByteArray, Int>? {
        if (wavBytes.size < 44) return null
        val (rawPcm, resolvedRate) = extractPcmIfWav(wavBytes, fallbackSampleRate = 22_050)
        if (rawPcm.size < 8) return null
        val mastered = applyStudioDeepVoiceMastering(rawPcm, resolvedRate, mastering)
        return mastered to resolvedRate
    }

    /**
     * Streams an already-mastered 16-bit mono PCM voice clip directly from the offline voice vault
     * with zero extra DSP overhead and clean hardware buffer draining.
     */
    suspend fun playPreMasteredPcm(
        masteredPcm: ByteArray,
        sampleRate: Int = 22_050
    ) = withContext(Dispatchers.IO) {
        stop()
        isStopped.set(false)
        if (masteredPcm.isEmpty()) return@withContext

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
                .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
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

            if (!isStopped.get() && currentCoroutineContext().isActive) {
                val tailSilence = ByteArray((sampleRate / 5) * 2) // 200ms clean drain tail
                track.write(tailSilence, 0, tailSilence.size)
                waitForTrackDrain(track, totalFrames, sampleRate)
                completedNormally = true
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Throwable) {
            Log.w(TAG, "Pre-mastered offline PCM playback interrupted: ${e.message}")
        } finally {
            safeReleaseTrack(track, flushImmediately = !completedNormally)
        }
    }

    /**
     * Offline Ki aura resonance cue used only if an Android device has zero system TTS engines
     * installed, guaranteeing responsive offline audio without ever showing an error state.
     */
    suspend fun playCharacterCueFallback(character: com.example.ai.DbzCharacter) =
        withContext(Dispatchers.IO) {
            stop()
            isStopped.set(false)

            val sampleRate = 44_100
            val durationSec = 0.72
            val totalSamples = (sampleRate * durationSec).toInt()
            val pcm = ShortArray(totalSamples)
            val baseHz = when (character) {
                com.example.ai.DbzCharacter.GOKU -> 110.0
                com.example.ai.DbzCharacter.VEGETA -> 82.0
                com.example.ai.DbzCharacter.BEERUS -> 92.0
                com.example.ai.DbzCharacter.MASTER_ROSHI -> 98.0
                com.example.ai.DbzCharacter.TIEN -> 104.0
                com.example.ai.DbzCharacter.JIREN -> 64.0
            }
            var ph1 = 0.0
            var ph2 = 0.0
            var ph3 = 0.0
            for (i in 0 until totalSamples) {
                val t = i.toDouble() / sampleRate
                val p = t / durationSec
                val env = (t / 0.06).coerceIn(0.0, 1.0) * exp(-3.0 * p)
                val f1 = baseHz * (1.0 + 0.18 * p)
                ph1 += 2.0 * PI * f1 / sampleRate
                ph2 += 2.0 * PI * (f1 * 1.5) / sampleRate
                ph3 += 2.0 * PI * (f1 * 3.0) / sampleRate
                val s = tanh((sin(ph1) * 0.58 + sin(ph2) * 0.28 + sin(ph3) * 0.14) * 1.3) * env * 0.75
                pcm[i] = (s.coerceIn(-0.98, 0.98) * Short.MAX_VALUE).toInt().toShort()
            }
            playShortPcmBuffer(pcm, sampleRate)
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
