package com.example.audio

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.tanh
import kotlin.random.Random

/**
 * Cinema-grade anime DSP synthesizer for all 6 DBZ Energy Attacks.
 *
 * Uses sample-accurate sweeping State Variable Filters (SVF), resonant Plasma Comb Flangers,
 * multi-millisecond enveloped Lightning Whip bursts, chest-thumping cannon sub-drop transients,
 * 4-tap Battlefield Early-Reflections Reverb, and phone-speaker punch mastering so every attack
 * sounds massive, visceral, and unmistakably distinct.
 */
internal object EnergyAttackSoundSynth {

    const val SAMPLE_RATE = 44_100

    private val cache = java.util.concurrent.ConcurrentHashMap<EnergyAttack, ShortArray>()

    fun prewarm(attack: EnergyAttack) {
        synthesize(attack)
    }

    fun synthesize(attack: EnergyAttack): ShortArray {
        cache[attack]?.let { return it }
        val raw = when (attack) {
            EnergyAttack.KAMEHAMEHA -> synthKamehameha(attack.durationMs / 1000.0)
            EnergyAttack.HAKAI -> synthHakai(attack.durationMs / 1000.0)
            EnergyAttack.SOLAR_FLARE -> synthSolarFlare(attack.durationMs / 1000.0)
            EnergyAttack.FINAL_FLASH -> synthFinalFlash(attack.durationMs / 1000.0)
            EnergyAttack.SPIRIT_BOMB -> synthSpiritBomb(attack.durationMs / 1000.0)
            EnergyAttack.GALICK_GUN -> synthGalickGun(attack.durationMs / 1000.0)
        }
        val mastered = masterCinemaSfx(raw)
        cache[attack] = mastered
        return mastered
    }

    /**
     * 1. KAMEHAMEHA (~3.35s):
     * - 0.00–0.20s: Cupped-hands crystalline ki spark chime + intake whoosh
     * - 0.20–1.64s: Authentic flanged DBZ pulsing plasma orb ("wee-woo" comb-resonated warble)
     * - 1.64–1.81s: Vacuum air-suck compression inhale + high focal lock ping
     * - 1.81–3.35s: Massive chest-thumping cannon boom + Mach-10 flanged plasma jet beam + lightning
     */
    private fun synthKamehameha(durationSec: Double): DoubleArray {
        val n = (SAMPLE_RATE * durationSec).toInt()
        val out = DoubleArray(n)
        val rng = Random(90011)

        val jetSvf = StateVariableFilter(SAMPLE_RATE.toDouble())
        val airSvf = StateVariableFilter(SAMPLE_RATE.toDouble())
        val comb = PlasmaCombFlanger(SAMPLE_RATE, maxDelayMs = 14.0)
        val bolts = LightningBurstEngine(SAMPLE_RATE, rng)
        val reverb = BattlefieldReverb(SAMPLE_RATE)

        var pCore = 0.0
        var pFifth = 0.0
        var pOct = 0.0
        var pSub = 0.0
        var pPing = 0.0
        var pBoom = 0.0

        for (i in 0 until n) {
            val t = i.toDouble() / SAMPLE_RATE
            val white = rng.nextDouble() * 2.0 - 1.0

            val dry = when {
                // Initial cupped-hands ki spark ignition (0.00 - 0.20s)
                t < 0.20 -> {
                    val p = t / 0.20
                    pPing += 2.0 * PI * (2450.0 - 720.0 * p) / SAMPLE_RATE
                    pCore += 2.0 * PI * (480.0 + 180.0 * p) / SAMPLE_RATE
                    pSub += 2.0 * PI * 76.0 / SAMPLE_RATE

                    val air = airSvf.processBandPass(white, 450.0 + 1600.0 * p, 0.45)
                    val pingEnv = exp(-15.0 * t)
                    val swell = p.pow(1.1)
                    sin(pPing) * 0.55 * pingEnv +
                        sin(pCore) * 0.34 * swell +
                        sin(pSub) * 0.24 * swell +
                        air * 0.65 * swell
                }

                // Iconic rising flanged DBZ Kamehameha plasma sphere (0.20 - 1.64s)
                t < 1.64 -> {
                    val p = (t - 0.20) / 1.44
                    val curve = p.pow(1.42)
                    val warbleRate = 12.5 + 21.0 * p
                    val warble = sin(2.0 * PI * warbleRate * t)

                    val baseHz = 520.0 + 1060.0 * curve
                    val fm = warble * (78.0 + 165.0 * p)

                    pCore += 2.0 * PI * (baseHz + fm) / SAMPLE_RATE
                    pFifth += 2.0 * PI * (baseHz * 1.498 - fm * 0.55) / SAMPLE_RATE
                    pOct += 2.0 * PI * (baseHz * 2.01 + fm * 1.25) / SAMPLE_RATE
                    pSub += 2.0 * PI * (68.0 + 54.0 * p) / SAMPLE_RATE

                    // Swirling wind-turbine plasma rush around cupped hands
                    val swirl = airSvf.processBandPass(white, 600.0 + 2800.0 * curve, 0.38)
                    val rawOrb = sin(pCore) * 0.40 +
                        sin(pFifth) * 0.25 +
                        sin(pOct) * (0.14 + 0.14 * curve) +
                        swirl * (0.55 + 0.65 * p)

                    // Iconic shimmering metallic DBZ flange sweep!
                    val combDelayMs = 2.6 + 1.8 * sin(2.0 * PI * (warbleRate * 0.5) * t) - 1.1 * p
                    val flangedOrb = comb.process(rawOrb, combDelayMs.coerceAtLeast(0.9), feedback = 0.62)

                    if (rng.nextDouble() < (0.00018 + 0.00055 * p)) {
                        bolts.trigger(intensity = 0.55 + 0.45 * p, brightHz = 2800.0 + rng.nextDouble() * 2400.0)
                    }
                    val boltSig = bolts.nextSample()

                    val pulseAmp = 0.72 + 0.28 * warble
                    val env = 0.46 + 0.54 * p
                    (flangedOrb * 0.68 + sin(pSub) * (0.28 + 0.16 * p) + boltSig * 0.52) * pulseAmp * env
                }

                // Dramatic vacuum air-suck inhale + sharp focal compression lock (1.64 - 1.81s)
                t < 1.81 -> {
                    val p = (t - 1.64) / 0.17
                    val suckAir = airSvf.processBandPass(white, 320.0 + 4800.0 * p.pow(1.8), 0.28)
                    pPing += 2.0 * PI * (1750.0 + 1150.0 * p) / SAMPLE_RATE
                    val env = 0.32 + 0.68 * p.pow(1.4)
                    (suckAir * 0.85 + sin(pPing) * 0.45) * env
                }

                // COLOSSAL KAMEHAMEHA BEAM CANNON FIRE! (1.81 - 3.35s)
                else -> {
                    val dt = t - 1.81
                    val p = (dt / (durationSec - 1.81)).coerceIn(0.0, 1.0)

                    // Massive chest-thumping cannon ignition boom (165 Hz -> 44 Hz in 110ms)
                    val boomEnv = exp(-14.5 * dt)
                    val boomHz = 44.0 + 125.0 * exp(-28.0 * dt)
                    pBoom += 2.0 * PI * boomHz / SAMPLE_RATE
                    val cannonPunch = sin(pBoom) * boomEnv * 1.15

                    val beamEnv = when {
                        p < 0.04 -> 0.85 + 0.15 * (p / 0.04)
                        p < 0.72 -> 1.0 - 0.08 * ((p - 0.04) / 0.68)
                        else -> 0.92 * (1.0 - (p - 0.72) / 0.28).pow(1.55)
                    }

                    // Dual-band roaring Mach-10 plasma jet (low body roar + screaming bright plasma air)
                    val lowRoar = jetSvf.processLowPass(white, 720.0 + 580.0 * exp(-4.0 * dt) + 250.0 * p, 0.52)
                    val highPlasma = airSvf.processBandPass(white, 1650.0 + 1900.0 * p + 420.0 * sin(2.0 * PI * 19.0 * dt), 0.36)

                    // Soaring bright beam chord (gently rises — ZERO downward droop!)
                    val beamHz = 740.0 + 240.0 * p
                    val flutter = sin(2.0 * PI * (24.0 + 12.0 * p) * dt) * 48.0
                    pCore += 2.0 * PI * (beamHz + flutter) / SAMPLE_RATE
                    pFifth += 2.0 * PI * (beamHz * 1.498 - flutter * 0.4) / SAMPLE_RATE
                    pOct += 2.0 * PI * (beamHz * 2.02 + flutter) / SAMPLE_RATE
                    pSub += 2.0 * PI * (86.0 + 22.0 * p) / SAMPLE_RATE

                    val rawBeam = sin(pCore) * 0.30 +
                        sin(pFifth) * 0.22 +
                        sin(pOct) * 0.16 +
                        highPlasma * 0.92

                    val flangedBeam = comb.process(
                        rawBeam,
                        delayMs = (1.9 + 0.95 * sin(2.0 * PI * 9.5 * dt)).coerceAtLeast(0.8),
                        feedback = 0.58
                    )

                    if (rng.nextDouble() < 0.00075 * (1.0 - 0.5 * p)) {
                        bolts.trigger(intensity = 0.95, brightHz = 3200.0 + rng.nextDouble() * 2800.0)
                    }
                    val boltSig = bolts.nextSample()

                    (cannonPunch +
                        sin(pSub) * 0.34 +
                        lowRoar * 0.78 +
                        flangedBeam * 0.72 +
                        boltSig * 0.65) * beamEnv
                }
            }

            out[i] = dry + reverb.process(dry) * 0.24
        }
        return out
    }

    /**
     * 2. HAKAI (God of Destruction, ~3.30s):
     * - 0.00–1.60s: Abyssal black-hole sub-bass gravity drone + eerie tritone choir + metallic groan
     * - 1.60–1.78s: Eerie vacuum hush -> razor-sharp dimensional glass fracture snap!
     * - 1.78–3.30s: Seismic void implosion boom + cascading crystalline Hakai dust-erasure storm!
     */
    private fun synthHakai(durationSec: Double): DoubleArray {
        val n = (SAMPLE_RATE * durationSec).toInt()
        val out = DoubleArray(n)
        val rng = Random(66619)

        val voidSvf = StateVariableFilter(SAMPLE_RATE.toDouble())
        val crystalSvf = StateVariableFilter(SAMPLE_RATE.toDouble())
        val comb = PlasmaCombFlanger(SAMPLE_RATE, maxDelayMs = 18.0)
        val reverb = BattlefieldReverb(SAMPLE_RATE)

        var pSub = 0.0
        var pVoid = 0.0
        var pTritone = 0.0
        var pBoom = 0.0

        // Pool of 6 concurrent sparkling crystalline erasure chimes
        val chimePhases = DoubleArray(6)
        val chimeFreqs = DoubleArray(6) { 2200.0 }
        val chimeEnvs = DoubleArray(6)

        for (i in 0 until n) {
            val t = i.toDouble() / SAMPLE_RATE
            val white = rng.nextDouble() * 2.0 - 1.0

            var chimeSum = 0.0
            for (c in 0 until 6) {
                if (chimeEnvs[c] > 0.002) {
                    chimePhases[c] += 2.0 * PI * chimeFreqs[c] / SAMPLE_RATE
                    chimeSum += (sin(chimePhases[c]) + 0.45 * sin(chimePhases[c] * 2.756)) * chimeEnvs[c]
                    chimeEnvs[c] *= 0.99935
                }
            }

            val dry = when {
                // Abyssal black-hole condensation (0.00 - 1.60s)
                t < 1.60 -> {
                    val p = t / 1.60
                    val subHz = 52.0 + 30.0 * p
                    val voidHz = 110.0 + 68.0 * p + 18.0 * sin(2.0 * PI * 2.8 * t)
                    pSub += 2.0 * PI * subHz / SAMPLE_RATE
                    pVoid += 2.0 * PI * voidHz / SAMPLE_RATE
                    pTritone += 2.0 * PI * (voidHz * 1.4142) / SAMPLE_RATE

                    val darkWind = voidSvf.processBandPass(white, 180.0 + 900.0 * p.pow(1.6), 0.34)
                    val eerieComb = comb.process(
                        tanh(sin(pVoid) * 2.2) * 0.28 + sin(pTritone) * 0.24 + darkWind * 0.65,
                        delayMs = 8.5 - 4.8 * p + 0.9 * sin(2.0 * PI * 3.5 * t),
                        feedback = 0.68
                    )

                    if (rng.nextDouble() < 0.00035 * p) {
                        val slot = rng.nextInt(6)
                        chimeFreqs[slot] = 1800.0 + rng.nextDouble() * 3400.0
                        chimeEnvs[slot] = 0.24 + 0.25 * p
                    }

                    val throb = 0.68 + 0.32 * cos(2.0 * PI * (3.5 + 9.0 * p) * t)
                    val env = (t / 0.22).coerceIn(0.0, 1.0) * (0.45 + 0.55 * p)
                    (sin(pSub) * 0.52 + eerieComb * 0.66 + chimeSum * 0.30) * throb * env
                }

                // Eerie dead-air vacuum drop-out -> sharp glass fracture crack (1.60 - 1.78s)
                t < 1.78 -> {
                    val dt = t - 1.60
                    if (dt < 0.075) {
                        // Chilling breath-hold vacuum drop
                        val drop = 1.0 - (dt / 0.075)
                        voidSvf.processLowPass(white, 220.0, 0.5) * 0.15 * drop
                    } else {
                        // Razor-sharp reality fracture snap!
                        val snapP = (dt - 0.075) / 0.105
                        val crack = crystalSvf.processBandPass(white, 2600.0 + 3400.0 * snapP, 0.26)
                        if (rng.nextDouble() < 0.004) {
                            val slot = rng.nextInt(6)
                            chimeFreqs[slot] = 2800.0 + rng.nextDouble() * 3800.0
                            chimeEnvs[slot] = 0.45
                        }
                        (crack * 0.95 + chimeSum * 0.45) * (0.45 + 0.55 * snapP)
                    }
                }

                // REALITY ERASURE IMPLOSION & COSMIC DUST SHATTER (1.78 - 3.30s)
                else -> {
                    val dt = t - 1.78
                    val p = (dt / (durationSec - 1.78)).coerceIn(0.0, 1.0)

                    // Huge seismic bass-drop implosion wave (150 Hz -> 38 Hz)
                    val boomEnv = exp(-8.5 * dt)
                    pBoom += 2.0 * PI * (38.0 + 115.0 * exp(-22.0 * dt)) / SAMPLE_RATE
                    val voidDrop = sin(pBoom) * boomEnv * 1.25

                    val env = when {
                        p < 0.05 -> 0.90 + 0.10 * (p / 0.05)
                        p < 0.65 -> 1.0 - 0.14 * ((p - 0.05) / 0.60)
                        else -> 0.86 * (1.0 - (p - 0.65) / 0.35).pow(1.45)
                    }

                    // Swirling storm of sparkling purple destruction dust chimes!
                    if (rng.nextDouble() < 0.0028 * (1.0 - 0.45 * p)) {
                        val slot = rng.nextInt(6)
                        chimeFreqs[slot] = 2100.0 + rng.nextDouble() * 4400.0
                        chimeEnvs[slot] = 0.38 + rng.nextDouble() * 0.34
                    }

                    val shatterAir = crystalSvf.processBandPass(white, 2400.0 + 2600.0 * p, 0.32)
                    val deepVoid = voidSvf.processLowPass(white, 560.0 + 300.0 * exp(-4.0 * dt), 0.5)
                    val ringHz = 540.0 + 210.0 * p
                    pVoid += 2.0 * PI * ringHz / SAMPLE_RATE
                    pTritone += 2.0 * PI * (ringHz * 1.4142) / SAMPLE_RATE

                    val combStorm = comb.process(
                        shatterAir * 0.85 + sin(pVoid) * 0.22 + sin(pTritone) * 0.22 + chimeSum * 0.65,
                        delayMs = 3.2 - 1.6 * p + 0.6 * sin(2.0 * PI * 7.0 * dt),
                        feedback = 0.64
                    )

                    (voidDrop + deepVoid * 0.62 + combStorm * 0.78 + chimeSum * 0.50) * env
                }
            }

            out[i] = dry + reverb.process(dry) * 0.36
        }
        return out
    }

    /**
     * 3. SOLAR FLARE (Taiyoken, ~3.00s):
     * - 0.00–1.20s: Rapid twin temple solar chime convergence spinning upward with luminous air
     * - 1.20–3.00s: Explosive flashbang thunderclap crack -> blinding angelic major-9th bell choir!
     */
    private fun synthSolarFlare(durationSec: Double): DoubleArray {
        val n = (SAMPLE_RATE * durationSec).toInt()
        val out = DoubleArray(n)
        val rng = Random(77773)

        val airSvf = StateVariableFilter(SAMPLE_RATE.toDouble())
        val flashSvf = StateVariableFilter(SAMPLE_RATE.toDouble())
        val comb = PlasmaCombFlanger(SAMPLE_RATE, maxDelayMs = 10.0)
        val reverb = BattlefieldReverb(SAMPLE_RATE)

        var p1 = 0.0
        var p2 = 0.0
        var p3 = 0.0
        var p4 = 0.0
        var pSub = 0.0

        for (i in 0 until n) {
            val t = i.toDouble() / SAMPLE_RATE
            val white = rng.nextDouble() * 2.0 - 1.0

            val dry = when {
                // Twin temple solar energy stars racing inward (0.00 - 1.20s)
                t < 1.20 -> {
                    val p = t / 1.20
                    val f1 = 720.0 + 2100.0 * p.pow(1.7)
                    val f2 = f1 * 1.498
                    val f3 = f1 * 2.005
                    p1 += 2.0 * PI * f1 / SAMPLE_RATE
                    p2 += 2.0 * PI * f2 / SAMPLE_RATE
                    p3 += 2.0 * PI * f3 / SAMPLE_RATE

                    val solarWind = airSvf.processBandPass(white, 900.0 + 3800.0 * p.pow(1.5), 0.32)
                    val spinMod = 0.72 + 0.28 * sin(2.0 * PI * (16.0 + 32.0 * p) * t)
                    val env = (t / 0.10).coerceIn(0.0, 1.0) * (0.35 + 0.65 * p)
                    val raw = sin(p1) * 0.38 + sin(p2) * 0.24 + sin(p3) * 0.16 + solarWind * 0.78
                    comb.process(raw, delayMs = 2.8 - 1.7 * p, feedback = 0.52) * spinMod * env
                }

                // BLINDING SOLAR FLARE FLASHBANG DETONATION & ANGELIC BELL HALO (1.20 - 3.00s)
                else -> {
                    val dt = t - 1.20
                    val p = (dt / (durationSec - 1.20)).coerceIn(0.0, 1.0)

                    // Instant crisp flashbang thunderclap + chest thump
                    val crackEnv = exp(-28.0 * dt)
                    val crackNoise = flashSvf.processBandPass(white, 3200.0, 0.45) * crackEnv * 1.65
                    pSub += 2.0 * PI * (56.0 + 110.0 * exp(-25.0 * dt)) / SAMPLE_RATE
                    val subImpact = sin(pSub) * exp(-10.0 * dt) * 0.95

                    val haloEnv = when {
                        p < 0.04 -> 0.88 + 0.12 * (p / 0.04)
                        p < 0.62 -> 1.0 - 0.14 * ((p - 0.04) / 0.58)
                        else -> 0.86 * (1.0 - (p - 0.62) / 0.38).pow(1.5)
                    }

                    // Lush radiant major-9th crystalline choir + bright rushing sunburst wind
                    val chorus = sin(2.0 * PI * 9.5 * dt) * 18.0
                    p1 += 2.0 * PI * (1046.5 * (1.0 + 0.08 * p) + chorus) / SAMPLE_RATE   // C6
                    p2 += 2.0 * PI * (1567.98 * (1.0 + 0.08 * p) - chorus) / SAMPLE_RATE  // G6
                    p3 += 2.0 * PI * (1975.53 * (1.0 + 0.10 * p)) / SAMPLE_RATE           // B6
                    p4 += 2.0 * PI * (2349.32 * (1.0 + 0.12 * p) + chorus) / SAMPLE_RATE  // D7

                    val sunWind = airSvf.processBandPass(white, 2400.0 + 2200.0 * p, 0.38)
                    val choir = (sin(p1) * 0.28 + sin(p2) * 0.24 + sin(p3) * 0.20 + sin(p4) * 0.18 + sunWind * 0.72)
                    val shimmer = comb.process(choir, delayMs = 1.6 + 0.6 * sin(2.0 * PI * 6.0 * dt), feedback = 0.56)

                    crackNoise + subImpact + shimmer * 0.82 * haloEnv
                }
            }

            out[i] = dry + reverb.process(dry) * 0.38
        }
        return out
    }

    /**
     * 4. FINAL FLASH (Vegeta's Golden Cannon, ~3.40s):
     * - 0.00–1.68s: Roaring Super Saiyan hurricane storm + snarling supersaw turbine + loud thunderbolts
     * - 1.68–1.84s: Colossal dual-palm lightning clap slam + razor high-voltage arc scream
     * - 1.84–3.40s: Earth-shattering seismic thunderclap -> apocalyptic vertical golden plasma jet!
     */
    private fun synthFinalFlash(durationSec: Double): DoubleArray {
        val n = (SAMPLE_RATE * durationSec).toInt()
        val out = DoubleArray(n)
        val rng = Random(314159)

        val stormSvf = StateVariableFilter(SAMPLE_RATE.toDouble())
        val jetSvf = StateVariableFilter(SAMPLE_RATE.toDouble())
        val comb = PlasmaCombFlanger(SAMPLE_RATE, maxDelayMs = 14.0)
        val bolts = LightningBurstEngine(SAMPLE_RATE, rng)
        val reverb = BattlefieldReverb(SAMPLE_RATE)

        var pSaw1 = 0.0
        var pSaw2 = 0.0
        var pSaw3 = 0.0
        var pSub = 0.0
        var pBoom = 0.0

        for (i in 0 until n) {
            val t = i.toDouble() / SAMPLE_RATE
            val white = rng.nextDouble() * 2.0 - 1.0

            val dry = when {
                // Stage 1: Violent golden thunderstorm + climbing supersaw turbine (0.00 - 1.68s)
                t < 1.68 -> {
                    val p = t / 1.68
                    val curve = p.pow(1.38)
                    val baseHz = 145.0 + 460.0 * curve
                    val tremor = sin(2.0 * PI * (14.0 + 26.0 * p) * t) * 32.0

                    pSaw1 += 2.0 * PI * (baseHz + tremor) / SAMPLE_RATE
                    pSaw2 += 2.0 * PI * (baseHz * 1.009 - tremor * 0.5) / SAMPLE_RATE
                    pSaw3 += 2.0 * PI * (baseHz * 2.01) / SAMPLE_RATE
                    pSub += 2.0 * PI * (56.0 + 48.0 * p) / SAMPLE_RATE

                    val supersaw = tanh((sawWave(pSaw1) + sawWave(pSaw2) + 0.55 * sawWave(pSaw3)) * 0.95)
                    val gale = stormSvf.processBandPass(white, 340.0 + 2400.0 * curve, 0.34)

                    if (rng.nextDouble() < (0.00038 + 0.00095 * p)) {
                        bolts.trigger(intensity = 0.75 + 0.45 * p, brightHz = 2400.0 + rng.nextDouble() * 3200.0)
                    }
                    val boltSig = bolts.nextSample()

                    val env = (t / 0.14).coerceIn(0.0, 1.0) * (0.45 + 0.55 * p)
                    val flanged = comb.process(supersaw * 0.42 + gale * 0.72, delayMs = 3.8 - 2.2 * p, feedback = 0.55)
                    (flanged * 0.76 + sin(pSub) * 0.40 + boltSig * 0.82) * env
                }

                // Stage 2: Twin golden palms slamming together with blinding thunderclap (1.68 - 1.84s)
                t < 1.84 -> {
                    val dt = t - 1.68
                    val p = dt / 0.16
                    if (i == (1.68 * SAMPLE_RATE).toInt()) {
                        bolts.trigger(intensity = 1.35, brightHz = 3600.0)
                    }
                    pSaw3 += 2.0 * PI * (1280.0 + 1100.0 * p) / SAMPLE_RATE
                    val clap = stormSvf.processBandPass(white, 1400.0 + 3600.0 * p, 0.32)
                    (clap * 0.95 + sin(pSaw3) * 0.44 + bolts.nextSample() * 0.95) * (0.55 + 0.45 * p)
                }

                // Stage 3: APOCALYPTIC FINAL FLASH GOLDEN CANNON BLAST (1.84 - 3.40s)
                else -> {
                    val dt = t - 1.84
                    val p = (dt / (durationSec - 1.84)).coerceIn(0.0, 1.0)

                    // Massive seismic thunderclap detonation (180 Hz -> 40 Hz)
                    val boomEnv = exp(-10.5 * dt)
                    pBoom += 2.0 * PI * (40.0 + 145.0 * exp(-24.0 * dt)) / SAMPLE_RATE
                    val seismicBoom = sin(pBoom) * boomEnv * 1.32

                    val env = when {
                        p < 0.04 -> 0.90 + 0.10 * (p / 0.04)
                        p < 0.72 -> 1.0 - 0.08 * ((p - 0.04) / 0.68)
                        else -> 0.92 * (1.0 - (p - 0.72) / 0.28).pow(1.48)
                    }

                    val beamHz = 440.0 + 210.0 * p
                    pSaw1 += 2.0 * PI * beamHz / SAMPLE_RATE
                    pSaw2 += 2.0 * PI * (beamHz * 1.012) / SAMPLE_RATE
                    pSaw3 += 2.0 * PI * (beamHz * 2.008) / SAMPLE_RATE
                    pSub += 2.0 * PI * (84.0 + 22.0 * p) / SAMPLE_RATE

                    val scorching = tanh((sawWave(pSaw1) + sawWave(pSaw2) + 0.6 * sawWave(pSaw3)) * 1.05)
                    val quakeRoar = jetSvf.processLowPass(white, 680.0 + 540.0 * exp(-3.5 * dt), 0.55)
                    val plasmaTear = stormSvf.processBandPass(white, 1750.0 + 2100.0 * p, 0.34)

                    val flangedCannon = comb.process(
                        scorching * 0.46 + plasmaTear * 0.92,
                        delayMs = (2.1 + 0.8 * sin(2.0 * PI * 11.0 * dt)).coerceAtLeast(0.85),
                        feedback = 0.60
                    )

                    if (rng.nextDouble() < 0.0011 * (1.0 - 0.4 * p)) {
                        bolts.trigger(intensity = 1.05, brightHz = 2800.0 + rng.nextDouble() * 3000.0)
                    }
                    val boltSig = bolts.nextSample()

                    (seismicBoom +
                        sin(pSub) * 0.38 +
                        quakeRoar * 0.85 +
                        flangedCannon * 0.76 +
                        boltSig * 0.85) * env
                }
            }

            out[i] = dry + reverb.process(dry) * 0.28
        }
        return out
    }

    /**
     * 5. SPIRIT BOMB (Genki Dama, ~3.45s):
     * - 0.00–1.79s: Majestic celestial choir + twinkling starlight cascades + deep cosmic heartbeat
     * - 1.79–2.49s: Heavy crushing meteor descent roar (atmospheric entry jet whoosh!)
     * - 2.49–3.45s: TITANIC PURIFYING SUPERNOVA DETONATION (exact sync with visual bp = 0.42!)
     */
    private fun synthSpiritBomb(durationSec: Double): DoubleArray {
        val n = (SAMPLE_RATE * durationSec).toInt()
        val out = DoubleArray(n)
        val rng = Random(80085)

        val windSvf = StateVariableFilter(SAMPLE_RATE.toDouble())
        val novaSvf = StateVariableFilter(SAMPLE_RATE.toDouble())
        val comb = PlasmaCombFlanger(SAMPLE_RATE, maxDelayMs = 15.0)
        val reverb = BattlefieldReverb(SAMPLE_RATE)

        var pRoot = 0.0
        var pFifth = 0.0
        var pOct = 0.0
        var pHigh = 0.0
        var pSub = 0.0
        var pBoom = 0.0

        val starPhases = DoubleArray(5)
        val starFreqs = DoubleArray(5) { 2000.0 }
        val starEnvs = DoubleArray(5)

        val launchSec = 1.79
        val impactSec = launchSec + (durationSec - launchSec) * 0.42 // Exact sync with visual supernova!

        for (i in 0 until n) {
            val t = i.toDouble() / SAMPLE_RATE
            val white = rng.nextDouble() * 2.0 - 1.0

            var stars = 0.0
            for (s in 0 until 5) {
                if (starEnvs[s] > 0.002) {
                    starPhases[s] += 2.0 * PI * starFreqs[s] / SAMPLE_RATE
                    stars += sin(starPhases[s]) * starEnvs[s]
                    starEnvs[s] *= 0.99945
                }
            }

            val dry = when {
                // Stage 1: Celestial energy gathering from sky & earth (0.00 - 1.79s)
                t < launchSec -> {
                    val p = t / launchSec
                    val lift = 1.0 + 0.50 * p.pow(1.25)
                    pRoot += 2.0 * PI * (293.66 * lift) / SAMPLE_RATE
                    pFifth += 2.0 * PI * (440.0 * lift) / SAMPLE_RATE
                    pOct += 2.0 * PI * (587.33 * lift) / SAMPLE_RATE
                    pHigh += 2.0 * PI * (1174.66 * (1.0 + 0.60 * p)) / SAMPLE_RATE
                    pSub += 2.0 * PI * (62.0 + 22.0 * p) / SAMPLE_RATE

                    // Cosmic heartbeat throb inside the massive overhead orb
                    val beatPhase = (t * (1.7 + 1.4 * p)) % 1.0
                    val heartbeat = exp(-14.0 * beatPhase) * 0.45 + 0.65

                    if (rng.nextDouble() < (0.0005 + 0.0012 * p)) {
                        val slot = rng.nextInt(5)
                        val notes = doubleArrayOf(1174.66, 1479.98, 1760.0, 2349.32, 2959.96)
                        starFreqs[slot] = notes[rng.nextInt(notes.size)]
                        starEnvs[slot] = 0.25 + 0.25 * p
                    }

                    val skyWind = windSvf.processBandPass(white, 420.0 + 1850.0 * p, 0.36)
                    val choir = sin(pRoot) * 0.24 + sin(pFifth) * 0.20 + sin(pOct) * 0.16 + sin(pHigh) * (0.14 * p)
                    val env = (t / 0.25).coerceIn(0.0, 1.0) * (0.42 + 0.58 * p)

                    (sin(pSub) * 0.38 * heartbeat +
                        comb.process(choir + skyWind * 0.62, delayMs = 4.6 - 2.0 * p, feedback = 0.48) * 0.72 +
                        stars * 0.42) * env
                }

                // Stage 2: Heavy crushing meteor descent roar (1.79 - 2.49s)
                t < impactSec -> {
                    val p = ((t - launchSec) / (impactSec - launchSec)).coerceIn(0.0, 1.0)
                    val whoosh = windSvf.processBandPass(white, 1900.0 - 1100.0 * p + 600.0 * p * p, 0.30)
                    val rumble = novaSvf.processLowPass(white, 340.0 + 480.0 * p, 0.52)
                    pSub += 2.0 * PI * (88.0 - 26.0 * p + 40.0 * p * p) / SAMPLE_RATE
                    pOct += 2.0 * PI * (880.0 + 420.0 * p) / SAMPLE_RATE

                    val pressure = 0.65 + 0.45 * p
                    (sin(pSub) * 0.48 + sin(pOct) * 0.22 + whoosh * 0.88 + rumble * 0.75) * pressure
                }

                // Stage 3: COLOSSAL PURIFYING SUPERNOVA DETONATION! (2.49 - 3.45s)
                else -> {
                    val dt = t - impactSec
                    val p = (dt / (durationSec - impactSec)).coerceIn(0.0, 1.0)

                    // Titanic planetary impact sub-boom (155 Hz -> 36 Hz)
                    val boomEnv = exp(-7.2 * dt)
                    pBoom += 2.0 * PI * (36.0 + 120.0 * exp(-18.0 * dt)) / SAMPLE_RATE
                    val titanBoom = sin(pBoom) * boomEnv * 1.40

                    val env = when {
                        p < 0.06 -> 0.92 + 0.08 * (p / 0.06)
                        p < 0.58 -> 1.0 - 0.12 * ((p - 0.06) / 0.52)
                        else -> 0.88 * (1.0 - (p - 0.58) / 0.42).pow(1.45)
                    }

                    val soar = 1.0 + 0.20 * p
                    pRoot += 2.0 * PI * (587.33 * soar) / SAMPLE_RATE
                    pFifth += 2.0 * PI * (880.0 * soar) / SAMPLE_RATE
                    pOct += 2.0 * PI * (1174.66 * soar) / SAMPLE_RATE
                    pHigh += 2.0 * PI * (2349.32 * soar) / SAMPLE_RATE

                    if (rng.nextDouble() < 0.0022 * (1.0 - 0.5 * p)) {
                        val slot = rng.nextInt(5)
                        starFreqs[slot] = 1760.0 + rng.nextDouble() * 3200.0
                        starEnvs[slot] = 0.40
                    }

                    val novaLow = novaSvf.processLowPass(white, 750.0 + 500.0 * exp(-4.0 * dt), 0.52)
                    val novaHigh = windSvf.processBandPass(white, 1900.0 + 2400.0 * p, 0.35)
                    val heavenly = sin(pRoot) * 0.24 + sin(pFifth) * 0.22 + sin(pOct) * 0.20 + sin(pHigh) * 0.16

                    val flangedNova = comb.process(
                        heavenly + novaHigh * 0.88 + stars * 0.55,
                        delayMs = 2.0 + 0.7 * sin(2.0 * PI * 8.0 * dt),
                        feedback = 0.58
                    )

                    (titanBoom + novaLow * 0.86 + flangedNova * 0.78) * env
                }
            }

            out[i] = dry + reverb.process(dry) * 0.34
        }
        return out
    }

    /**
     * 6. GALICK GUN (Vegeta's Violet Helix Laser + Beam Clash, ~3.25s):
     * - 0.00–1.56s: Snarling volatile staccato crimson-violet FM turbine + plasma sparks
     * - 1.56–1.72s: Razor-sharp high-voltage railgun lock-in chirp
     * - 1.72–3.25s: Blistering flanged corkscrew laser + furious DBZ beam-struggle clash lightning!
     */
    private fun synthGalickGun(durationSec: Double): DoubleArray {
        val n = (SAMPLE_RATE * durationSec).toInt()
        val out = DoubleArray(n)
        val rng = Random(24001)

        val laserSvf = StateVariableFilter(SAMPLE_RATE.toDouble())
        val jetSvf = StateVariableFilter(SAMPLE_RATE.toDouble())
        val comb = PlasmaCombFlanger(SAMPLE_RATE, maxDelayMs = 12.0)
        val bolts = LightningBurstEngine(SAMPLE_RATE, rng)
        val reverb = BattlefieldReverb(SAMPLE_RATE)

        var pCarrier = 0.0
        var pMod = 0.0
        var pEdge = 0.0
        var pSub = 0.0
        var pBoom = 0.0

        for (i in 0 until n) {
            val t = i.toDouble() / SAMPLE_RATE
            val white = rng.nextDouble() * 2.0 - 1.0

            val dry = when {
                // Stage 1: Aggressive pulsing violet-crimson FM vortex (0.00 - 1.56s)
                t < 1.56 -> {
                    val p = t / 1.56
                    val curve = p.pow(1.34)
                    val carrierHz = 260.0 + 860.0 * curve
                    pMod += 2.0 * PI * (carrierHz * 0.5) / SAMPLE_RATE
                    pCarrier += 2.0 * PI * (carrierHz + sin(pMod) * (120.0 + 260.0 * p)) / SAMPLE_RATE
                    pSub += 2.0 * PI * (64.0 + 56.0 * p) / SAMPLE_RATE

                    val plasmaHiss = laserSvf.processBandPass(white, 750.0 + 3100.0 * curve, 0.34)
                    val staccato = 0.64 + 0.36 * abs(sin(2.0 * PI * (7.5 + 14.0 * p) * t))

                    if (rng.nextDouble() < (0.00028 + 0.00072 * p)) {
                        bolts.trigger(intensity = 0.65 + 0.45 * p, brightHz = 3000.0 + rng.nextDouble() * 2600.0)
                    }

                    val flanged = comb.process(
                        sin(pCarrier) * 0.44 + plasmaHiss * 0.72,
                        delayMs = 3.4 - 1.9 * p,
                        feedback = 0.60
                    )
                    val env = (t / 0.12).coerceIn(0.0, 1.0) * (0.45 + 0.55 * p)
                    (flanged * 0.74 + sin(pSub) * 0.38 + bolts.nextSample() * 0.65) * staccato * env
                }

                // Stage 2: Razor laser lock-in spike (1.56 - 1.72s)
                t < 1.72 -> {
                    val p = (t - 1.56) / 0.16
                    pEdge += 2.0 * PI * (1450.0 + 1350.0 * p) / SAMPLE_RATE
                    val hiss = laserSvf.processBandPass(white, 2200.0 + 3200.0 * p, 0.28)
                    (sin(pEdge) * 0.48 + hiss * 0.90) * (0.48 + 0.52 * p)
                }

                // Stage 3: BLAZING HELIX LASER & DBZ BEAM-STRUGGLE CLASH! (1.72 - 3.25s)
                else -> {
                    val dt = t - 1.72
                    val p = (dt / (durationSec - 1.72)).coerceIn(0.0, 1.0)

                    // Sharp punchy railgun cannon kick (175 Hz -> 46 Hz)
                    val boomEnv = exp(-15.0 * dt)
                    pBoom += 2.0 * PI * (46.0 + 135.0 * exp(-30.0 * dt)) / SAMPLE_RATE
                    val railKick = sin(pBoom) * boomEnv * 1.18

                    val env = when {
                        p < 0.04 -> 0.88 + 0.12 * (p / 0.04)
                        p < 0.70 -> 1.0 - 0.08 * ((p - 0.04) / 0.66)
                        else -> 0.92 * (1.0 - (p - 0.70) / 0.30).pow(1.48)
                    }

                    // Blistering corkscrew FM laser + metallic beam-struggle friction!
                    val laserHz = 720.0 + 280.0 * p
                    val corkscrew = sin(2.0 * PI * 18.0 * dt)
                    pMod += 2.0 * PI * (laserHz * 0.5) / SAMPLE_RATE
                    pCarrier += 2.0 * PI * (laserHz + sin(pMod) * 190.0 + corkscrew * 55.0) / SAMPLE_RATE
                    pEdge += 2.0 * PI * (laserHz * 2.015) / SAMPLE_RATE
                    pSub += 2.0 * PI * (90.0 + 22.0 * p) / SAMPLE_RATE

                    val thrustLow = jetSvf.processLowPass(white, 700.0 + 480.0 * exp(-4.5 * dt), 0.54)
                    val clashScreech = laserSvf.processBandPass(white, 2100.0 + 2200.0 * p + 550.0 * corkscrew, 0.30)

                    // Chaotic beam-struggle clash lightning bolts cracking furiously!
                    if (rng.nextDouble() < 0.00125 * (1.0 - 0.35 * p)) {
                        bolts.trigger(intensity = 1.0, brightHz = 3400.0 + rng.nextDouble() * 3200.0)
                    }
                    val clashBolts = bolts.nextSample()

                    val flangedLaser = comb.process(
                        sin(pCarrier) * 0.38 + sin(pEdge) * 0.22 + clashScreech * 0.90,
                        delayMs = (1.65 + 0.85 * corkscrew).coerceAtLeast(0.75),
                        feedback = 0.64
                    )

                    (railKick +
                        sin(pSub) * 0.34 +
                        thrustLow * 0.76 +
                        flangedLaser * 0.78 +
                        clashBolts * 0.88) * env
                }
            }

            out[i] = dry + reverb.process(dry) * 0.26
        }
        return out
    }

    /**
     * Final cinema SFX mastering: DC high-pass, punchy phone-speaker bass body + presence edge,
     * warm analog overdrive limiting, and clean peak normalization to 0.97 full scale.
     */
    private fun masterCinemaSfx(samples: DoubleArray): ShortArray {
        val sr = SAMPLE_RATE.toDouble()
        val dcHpf = SimpleBiquad.highPass(sr, freqHz = 36.0, q = 0.707)
        val punchBass = SimpleBiquad.lowShelf(sr, freqHz = 115.0, gainDb = 6.2, slope = 0.75)
        val presence = SimpleBiquad.peakingEq(sr, freqHz = 2900.0, gainDb = 3.4, q = 0.85)

        val shaped = DoubleArray(samples.size)
        var peak = 0.0
        for (i in samples.indices) {
            var s = dcHpf.process(samples[i])
            s = punchBass.process(s)
            s = presence.process(s)
            s = tanh(s * 1.42)
            shaped[i] = s
            val a = abs(s)
            if (a > peak) peak = a
        }

        val norm = if (peak > 0.01) (0.97 / peak).coerceAtMost(1.8) else 1.0
        val pcm = ShortArray(samples.size)
        for (i in shaped.indices) {
            val v = (shaped[i] * norm).coerceIn(-0.985, 0.985)
            pcm[i] = (v * Short.MAX_VALUE).toInt().toShort()
        }
        return pcm
    }

    private fun sawWave(phaseRad: Double): Double {
        val norm = (phaseRad / (2.0 * PI)) % 1.0
        val wrapped = if (norm < 0.0) norm + 1.0 else norm
        return wrapped * 2.0 - 1.0
    }

    /**
     * Chamberlin State Variable Filter — safe for sample-by-sample resonant frequency sweeps.
     */
    private class StateVariableFilter(private val sampleRate: Double) {
        private var low = 0.0
        private var band = 0.0

        fun processBandPass(input: Double, cutoffHz: Double, damping: Double): Double {
            step(input, cutoffHz, damping)
            return band
        }

        fun processLowPass(input: Double, cutoffHz: Double, damping: Double): Double {
            step(input, cutoffHz, damping)
            return low
        }

        private fun step(input: Double, cutoffHz: Double, damping: Double) {
            val clampedHz = cutoffHz.coerceIn(40.0, sampleRate * 0.24)
            val f = (2.0 * sin(PI * clampedHz / sampleRate)).coerceIn(0.002, 0.92)
            val q = damping.coerceIn(0.18, 1.4)
            val high = input - low - q * band
            band += f * high
            low += f * band
            // Soft safety clamp to prevent resonant blowup
            band = band.coerceIn(-4.0, 4.0)
            low = low.coerceIn(-4.0, 4.0)
        }
    }

    /**
     * Sweeping delay-line comb flanger — gives DBZ energy blasts their iconic shimmering plasma scream.
     */
    private class PlasmaCombFlanger(private val sampleRate: Int, maxDelayMs: Double) {
        private val bufSize = ((sampleRate * maxDelayMs) / 1000.0).toInt().coerceAtLeast(64) + 8
        private val buffer = DoubleArray(bufSize)
        private var writeIdx = 0

        fun process(input: Double, delayMs: Double, feedback: Double): Double {
            val delaySamples = ((delayMs * sampleRate) / 1000.0).coerceIn(2.0, (bufSize - 3).toDouble())
            val readPos = writeIdx - delaySamples
            val wrapped = if (readPos < 0.0) readPos + bufSize else readPos
            val i0 = wrapped.toInt() % bufSize
            val i1 = (i0 + 1) % bufSize
            val frac = wrapped - wrapped.toInt()
            val delayed = buffer[i0] * (1.0 - frac) + buffer[i1] * frac

            val fb = feedback.coerceIn(-0.85, 0.85)
            buffer[writeIdx] = (input + delayed * fb).coerceIn(-3.0, 3.0)
            writeIdx = (writeIdx + 1) % bufSize
            return input * 0.58 + delayed * 0.62
        }
    }

    /**
     * Multi-millisecond realistic DBZ electric lightning whip burst generator.
     */
    private class LightningBurstEngine(
        private val sampleRate: Int,
        private val rng: Random
    ) {
        private val svf = StateVariableFilter(sampleRate.toDouble())
        private var env = 0.0
        private var freq = 3000.0
        private var phase = 0.0

        fun trigger(intensity: Double, brightHz: Double) {
            if (intensity > env * 0.7) {
                env = intensity.coerceIn(0.2, 1.5)
                freq = brightHz.coerceIn(1600.0, 6800.0)
            }
        }

        fun nextSample(): Double {
            if (env < 0.005) return 0.0
            val white = rng.nextDouble() * 2.0 - 1.0
            phase += 2.0 * PI * freq / sampleRate
            val crackle = svf.processBandPass(white, freq, 0.24)
            val s = (crackle * 0.80 + sin(phase) * 0.32) * env
            env *= 0.9962 // ~20-35ms crisp electric whip burst!
            freq = (freq * 0.9994).coerceAtLeast(1100.0)
            return s
        }
    }

    /**
     * Lightweight 4-tap prime-delay Battlefield Early-Reflections Reverb for cinema arena scale.
     */
    private class BattlefieldReverb(sampleRate: Int) {
        private val d1 = DoubleArray((sampleRate * 0.029).toInt())
        private val d2 = DoubleArray((sampleRate * 0.043).toInt())
        private val d3 = DoubleArray((sampleRate * 0.067).toInt())
        private val d4 = DoubleArray((sampleRate * 0.097).toInt())
        private var i1 = 0
        private var i2 = 0
        private var i3 = 0
        private var i4 = 0
        private var lp = 0.0

        fun process(input: Double): Double {
            val o1 = d1[i1]
            val o2 = d2[i2]
            val o3 = d3[i3]
            val o4 = d4[i4]

            val mixed = (o1 + o2 + o3 + o4) * 0.25
            lp = lp * 0.68 + mixed * 0.32

            d1[i1] = input + o1 * 0.42
            d2[i2] = input + o2 * 0.39
            d3[i3] = input + o3 * 0.36
            d4[i4] = input + o4 * 0.33

            i1 = (i1 + 1) % d1.size
            i2 = (i2 + 1) % d2.size
            i3 = (i3 + 1) % d3.size
            i4 = (i4 + 1) % d4.size
            return lp
        }
    }

    private class SimpleBiquad(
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
            fun highPass(sampleRate: Double, freqHz: Double, q: Double): SimpleBiquad {
                val w0 = 2.0 * PI * freqHz / sampleRate
                val cosW0 = cos(w0)
                val alpha = sin(w0) / (2.0 * q)
                val a0 = 1.0 + alpha
                return SimpleBiquad(
                    b0 = ((1.0 + cosW0) * 0.5) / a0,
                    b1 = -(1.0 + cosW0) / a0,
                    b2 = ((1.0 + cosW0) * 0.5) / a0,
                    a1 = (-2.0 * cosW0) / a0,
                    a2 = (1.0 - alpha) / a0
                )
            }

            fun lowShelf(sampleRate: Double, freqHz: Double, gainDb: Double, slope: Double): SimpleBiquad {
                val amp = 10.0.pow(gainDb / 40.0)
                val w0 = 2.0 * PI * freqHz / sampleRate
                val cosW0 = cos(w0)
                val sinW0 = sin(w0)
                val alpha = sinW0 * 0.5 * kotlin.math.sqrt((amp + 1.0 / amp) * (1.0 / slope - 1.0) + 2.0)
                val twoSqrtAAlpha = 2.0 * kotlin.math.sqrt(amp) * alpha
                val a0 = (amp + 1.0) + (amp - 1.0) * cosW0 + twoSqrtAAlpha
                return SimpleBiquad(
                    b0 = (amp * ((amp + 1.0) - (amp - 1.0) * cosW0 + twoSqrtAAlpha)) / a0,
                    b1 = (2.0 * amp * ((amp - 1.0) - (amp + 1.0) * cosW0)) / a0,
                    b2 = (amp * ((amp + 1.0) - (amp - 1.0) * cosW0 - twoSqrtAAlpha)) / a0,
                    a1 = (-2.0 * ((amp - 1.0) + (amp + 1.0) * cosW0)) / a0,
                    a2 = ((amp + 1.0) + (amp - 1.0) * cosW0 - twoSqrtAAlpha) / a0
                )
            }

            fun peakingEq(sampleRate: Double, freqHz: Double, gainDb: Double, q: Double): SimpleBiquad {
                val amp = 10.0.pow(gainDb / 40.0)
                val w0 = 2.0 * PI * freqHz / sampleRate
                val cosW0 = cos(w0)
                val alpha = sin(w0) / (2.0 * q)
                val a0 = 1.0 + alpha / amp
                return SimpleBiquad(
                    b0 = (1.0 + alpha * amp) / a0,
                    b1 = (-2.0 * cosW0) / a0,
                    b2 = (1.0 - alpha * amp) / a0,
                    a1 = (-2.0 * cosW0) / a0,
                    a2 = (1.0 - alpha / amp) / a0
                )
            }
        }
    }
}
