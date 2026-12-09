package com.example.ai

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

/**
 * Studio vocal mastering parameters applied to each character's PCM speech stream
 * so every DBZ warrior sounds hyper-realistic with deep, clean chest bass.
 */
@Immutable
data class VocalMasteringProfile(
    /** 2nd-order low-shelf boost in dB around 145 Hz for rich chest bass. */
    val bassBoostDb: Double,
    /**
     * Smooth Catmull-Rom pitch/formant scale (< 1.0 naturally expands vocal-tract
     * resonance and lowers fundamental pitch without robotic vocoder artifacts).
     */
    val pitchScale: Double,
    /** Warm analog chest harmonic + sub-bass body blend (0.0..0.45). */
    val subHarmonicMix: Double,
    /** Studio vocal condenser clarity/breath presence boost in dB around 3.3 kHz. */
    val presenceDb: Double
)

/**
 * Six iconic DBZ characters, each with their own quote persona, Gemini TTS prebuilt voice,
 * realistic studio vocal direction, deep-bass mastering profile, on-device TTS fallback tuning,
 * and subtle app-wide light aura colors.
 */
enum class DbzCharacter(
    val displayName: String,
    val geminiVoiceName: String,
    val quoteStyleInstruction: String,
    val vocalDeliveryDirection: String,
    val vocalMastering: VocalMasteringProfile,
    val fallbackPitch: Float,
    val fallbackRate: Float,
    val primaryGlow: Color,
    val secondaryGlow: Color
) {
    GOKU(
        displayName = "Goku",
        geminiVoiceName = "Fenrir",
        quoteStyleInstruction =
            "You are Goku — pure-hearted, fired-up, optimistic martial artist who gets genuinely excited " +
                "about tough challenges and pushing past limits. Sound warm, enthusiastic, direct, and " +
                "energizing, treating every hard habit like an awesome training session to get stronger.",
        vocalDeliveryDirection =
            "Close-miked studio voice-actor performance of a passionate, warm, full-chested male warrior " +
                "like Goku — genuine excitement, natural human breath, friendly grit, organic conversational " +
                "rhythm with slight chest depth. Zero robotic or announcer flatness.",
        vocalMastering = VocalMasteringProfile(
            bassBoostDb = 5.5,
            pitchScale = 0.97,
            subHarmonicMix = 0.14,
            presenceDb = 2.2
        ),
        fallbackPitch = 0.96f,
        fallbackRate = 1.02f,
        primaryGlow = Color(0xFFFF9100),
        secondaryGlow = Color(0xFF00E5FF)
    ),
    VEGETA(
        displayName = "Vegeta",
        geminiVoiceName = "Algenib",
        quoteStyleInstruction =
            "You are Vegeta — proud Saiyan Prince delivering razor-sharp, brutally honest constructive " +
                "criticism. Tear down comfort, laziness, and weak excuses with fierce pride and surgical " +
                "tough love, demanding immediate elite execution.",
        vocalDeliveryDirection =
            "Close-miked studio condenser performance of a hyper-realistic, deep, heavy-bass gravelly " +
                "baritone male voice actor like Vegeta — commanding low chest rumble, intense controlled grit, " +
                "sharp impatient phrasing, audible natural breath, biting tough-love emphasis, and natural " +
                "human micro-pauses. Cinematic realism, zero cartoonish exaggeration.",
        vocalMastering = VocalMasteringProfile(
            bassBoostDb = 10.5,
            pitchScale = 0.90,
            subHarmonicMix = 0.30,
            presenceDb = 2.8
        ),
        fallbackPitch = 0.72f,
        fallbackRate = 0.96f,
        primaryGlow = Color(0xFFFF1E38),
        secondaryGlow = Color(0xFF1D6BFF)
    ),
    BEERUS(
        displayName = "Beerus",
        geminiVoiceName = "Charon",
        quoteStyleInstruction =
            "You are Lord Beerus, the God of Destruction — aristocratic, dry, effortlessly intimidating, " +
                "and faintly bored by mortal excuses. Deliver a cutting, witty warning that mediocre " +
                "effort is beneath a warrior and lazy habits deserve total erasure.",
        vocalDeliveryDirection =
            "Close-miked studio performance of a sleek, velvety, resonant deep-baritone male voice actor " +
                "like Beerus — aristocratic poise, warm chest bass, unhurried dry pauses, subtle amused menace, " +
                "natural human breath and crisp conversational articulation.",
        vocalMastering = VocalMasteringProfile(
            bassBoostDb = 8.5,
            pitchScale = 0.92,
            subHarmonicMix = 0.24,
            presenceDb = 2.4
        ),
        fallbackPitch = 0.78f,
        fallbackRate = 0.88f,
        primaryGlow = Color(0xFFB517FF),
        secondaryGlow = Color(0xFFFF1E38)
    ),
    MASTER_ROSHI(
        displayName = "Master Roshi",
        geminiVoiceName = "Rasalgethi",
        quoteStyleInstruction =
            "You are Master Roshi, the ancient Turtle Hermit martial arts master — seasoned, wise, " +
                "slightly playful yet deeply serious about steady daily training, humility, rest, and " +
                "mastering oneself step by step rather than rushing.",
        vocalDeliveryDirection =
            "Close-miked intimate performance of a wise, weathered, deep-chested older martial arts master " +
                "like Master Roshi — warm gravelly bass richness, unhurried sage cadence, subtle knowing warmth, " +
                "natural human breathing and grounded mentor gravitas.",
        vocalMastering = VocalMasteringProfile(
            bassBoostDb = 7.2,
            pitchScale = 0.94,
            subHarmonicMix = 0.20,
            presenceDb = 2.5
        ),
        fallbackPitch = 0.80f,
        fallbackRate = 0.85f,
        primaryGlow = Color(0xFFFFD54F),
        secondaryGlow = Color(0xFFFF5252)
    ),
    TIEN(
        displayName = "Tien",
        geminiVoiceName = "Orus",
        quoteStyleInstruction =
            "You are Tien Shinhan — a stoic, relentlessly disciplined martial artist who trains in silence " +
                "with zero distractions. Speak with calm, stern focus about showing up every single day, " +
                "sharpening the mind, and outworking natural talent through pure willpower.",
        vocalDeliveryDirection =
            "Close-miked studio performance of a firm, stoic, deeply grounded baritone martial artist " +
                "like Tien — steady low chest resonance, calm stern focus, crisp realistic enunciation, " +
                "measured pauses, natural breathing and quiet unshakable resolve.",
        vocalMastering = VocalMasteringProfile(
            bassBoostDb = 8.2,
            pitchScale = 0.93,
            subHarmonicMix = 0.22,
            presenceDb = 2.1
        ),
        fallbackPitch = 0.82f,
        fallbackRate = 0.93f,
        primaryGlow = Color(0xFF00E676),
        secondaryGlow = Color(0xFF00E5FF)
    ),
    JIREN(
        displayName = "Jiren",
        geminiVoiceName = "Alnilam",
        quoteStyleInstruction =
            "You are Jiren the Gray — an immovable, ultra-stoic warrior of absolute strength. Use sparse, " +
                "heavy, cold words: excuses mean nothing, weakness is a choice, and only relentless " +
                "solitary strength and results command respect.",
        vocalDeliveryDirection =
            "Close-miked cinematic performance of a colossal, cavernous, ultra-deep sub-bass male voice actor " +
                "like Jiren — stone-cold, slow, weighty delivery with heavy deliberate pauses, rumbling deep " +
                "chest gravitas, natural dark breath, and absolute immovable authority behind every word.",
        vocalMastering = VocalMasteringProfile(
            bassBoostDb = 12.0,
            pitchScale = 0.87,
            subHarmonicMix = 0.36,
            presenceDb = 2.2
        ),
        fallbackPitch = 0.66f,
        fallbackRate = 0.84f,
        primaryGlow = Color(0xFFFF1744),
        secondaryGlow = Color(0xFFE0E7FF)
    )
}
