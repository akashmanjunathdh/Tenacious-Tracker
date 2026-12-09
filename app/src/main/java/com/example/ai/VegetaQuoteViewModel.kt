package com.example.ai

import android.app.Application
import android.content.Context
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.DbzSoundEngine
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.InlineDataPart
import com.google.firebase.ai.type.PublicPreviewAPI
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ResponseModality
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.SpeechConfig
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.Voice
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import java.io.File
import java.util.Locale
import java.util.UUID
import kotlin.coroutines.resume

private const val TAG = "VegetaQuoteViewModel"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L
private const val TTS_TIMEOUT_MS = 30_000L
private const val QUOTE_PREFS_NAME = "oozaru_quote_cache"
private const val KEY_LAST_AI_QUOTE = "last_ai_quote"
private const val KEY_LAST_CHARACTER = "last_character_name"

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

sealed interface QuoteUiState {
    data object Idle : QuoteUiState
    data class ReadyForReload(val characterName: String) : QuoteUiState
    data object Loading : QuoteUiState
    data class Streaming(val quote: String) : QuoteUiState
    data class Success(val quote: String) : QuoteUiState
    data class Error(val message: String) : QuoteUiState
}

sealed interface VoicePlaybackState {
    data object Idle : VoicePlaybackState
    data object Synthesizing : VoicePlaybackState
    data object Playing : VoicePlaybackState
    data class Error(val message: String) : VoicePlaybackState
}

class VegetaQuoteViewModel(application: Application) : AndroidViewModel(application) {

    private val soundEngine = DbzSoundEngine()
    private var quoteJob: Job? = null
    private var voiceJob: Job? = null
    private var hasSpokenCurrentQuote = false

    @Volatile
    private var localTts: TextToSpeech? = null

    // Shuffled deck of all 6 DBZ characters so every refresh/voice-over cycles cleanly without back-to-back repeats
    private val characterDeck = ArrayDeque<DbzCharacter>()
    private var lastPickedCharacter: DbzCharacter? = null

    // In-memory cache of generated voice audio bytes keyed by "(character, quote)"
    private val audioCache = mutableMapOf<String, Pair<ByteArray, String>>()

    // Lazy cache of per-character Gemini TTS models with each character's unique prebuilt voice
    private val ttsModelsByCharacter = mutableMapOf<DbzCharacter, GenerativeModel>()

    private val quotePrefs by lazy {
        getApplication<Application>().getSharedPreferences(QUOTE_PREFS_NAME, Context.MODE_PRIVATE)
    }

    private val sharedQuoteSystemInstruction = content {
        text(
            "You write ultra-authentic, punchy, character-accurate Dragon Ball Z warrior quotes " +
                "tailored to the exact character persona requested in the prompt. Stay 100% true to " +
                "that character's distinctive personality, cadence, and worldview while pushing the user " +
                "to crush their daily habits. Write ONE natural, hard-hitting spoken line (1 to 2 sharp " +
                "sentences, maximum 30 words) using natural spoken contractions and rhythmic punctuation " +
                "so it sounds like real cinema voice-acting when read aloud. Output ONLY the raw spoken " +
                "quote — no quotation marks, no character name prefix, no attribution, no markdown, no " +
                "emojis, no stage directions."
        )
    }

    private fun createQuoteModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            systemInstruction = sharedQuoteSystemInstruction,
            generationConfig = generationConfig {
                temperature = 0.95f
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            }
        )

    private val primaryQuoteModel by lazy {
        createQuoteModel(modelName = "gemini-4-hydrogen", level = ThinkingLevel.LOW)
    }

    private val fallbackQuoteModel by lazy {
        createQuoteModel(modelName = "gemini-3.5-flash-lite", level = ThinkingLevel.MINIMAL)
    }

    @OptIn(PublicPreviewAPI::class)
    private fun getTtsModelFor(character: DbzCharacter): GenerativeModel {
        return ttsModelsByCharacter.getOrPut(character) {
            Firebase.ai.generativeModel(
                modelName = "gemini-3.1-flash-tts-preview",
                generationConfig = generationConfig {
                    responseModalities = listOf(ResponseModality.AUDIO)
                    speechConfig = SpeechConfig(voice = Voice(character.geminiVoiceName))
                }
            )
        }
    }

    private val _activeCharacter = MutableStateFlow(DbzCharacter.VEGETA)
    val activeCharacter: StateFlow<DbzCharacter> = _activeCharacter.asStateFlow()

    private val _quoteState = MutableStateFlow<QuoteUiState>(QuoteUiState.Idle)
    val quoteState: StateFlow<QuoteUiState> = _quoteState.asStateFlow()

    private val _voiceState = MutableStateFlow<VoicePlaybackState>(VoicePlaybackState.Idle)
    val voiceState: StateFlow<VoicePlaybackState> = _voiceState.asStateFlow()

    /**
     * Triggered when the user taps the Oozaru Great Ape logo:
     * Immediately switches to the next DBZ character (Goku -> Vegeta -> Beerus -> Master Roshi ->
     * Tien -> Jiren), stops any previous playback, and waits for the user to tap the Reload button
     * to summon that selected character's quote and voice.
     */
    fun cycleCharacterOnly() {
        stopVoice()
        quoteJob?.cancel()
        quoteJob = null
        hasSpokenCurrentQuote = false

        val all = DbzCharacter.entries
        val next = all[(_activeCharacter.value.ordinal + 1) % all.size]
        _activeCharacter.value = next
        _quoteState.value = QuoteUiState.ReadyForReload(next.displayName)
    }

    private fun nextCharacterFromDeck(): DbzCharacter {
        if (characterDeck.isEmpty()) {
            val shuffled = DbzCharacter.entries.shuffled().toMutableList()
            // Avoid repeating the same character across deck boundaries
            if (shuffled.size > 1 && shuffled.first() == lastPickedCharacter) {
                val first = shuffled.removeAt(0)
                shuffled.add(first)
            }
            characterDeck.addAll(shuffled)
        }
        val next = characterDeck.removeFirst()
        lastPickedCharacter = next
        return next
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryQuoteModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary quote model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary quote model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackQuoteModel) }
    }

    fun generateQuote(
        activeGoalNames: List<String>,
        overallProgressPct: Int,
        advanceCharacter: Boolean = true,
        autoSpeakAfter: Boolean = false
    ) {
        stopVoice()
        quoteJob?.cancel()

        val chosenCharacter = if (advanceCharacter) {
            nextCharacterFromDeck().also { _activeCharacter.value = it }
        } else {
            _activeCharacter.value
        }
        hasSpokenCurrentQuote = false

        quoteJob = viewModelScope.launch {
            _quoteState.value = QuoteUiState.Loading
            val prompt = buildString {
                append(chosenCharacter.quoteStyleInstruction)
                append(" Deliver a fresh quote in ${chosenCharacter.displayName}'s exact style right now. ")
                if (activeGoalNames.isNotEmpty()) {
                    val sample = activeGoalNames.take(3).joinToString(", ")
                    append("The user's current trackers are: $sample (completion: $overallProgressPct%). ")
                    if (overallProgressPct < 50) {
                        append("Push them in ${chosenCharacter.displayName}'s signature way to stop slacking and raise their consistency today. ")
                    } else {
                        append("Acknowledge their momentum in ${chosenCharacter.displayName}'s signature way while challenging them to push even higher. ")
                    }
                } else {
                    append("Challenge them in ${chosenCharacter.displayName}'s signature way to stop waiting and begin training their habits today. ")
                }
                append("Variation seed: ${System.currentTimeMillis() % 9973}.")
            }

            try {
                val fullText = runWithFallback { model ->
                    _quoteState.value = QuoteUiState.Loading
                    val accumulated = StringBuilder()
                    model.generateContentStream(prompt).collect { chunk ->
                        val delta = chunk.text
                        if (!delta.isNullOrEmpty()) {
                            accumulated.append(delta)
                            _quoteState.value = QuoteUiState.Streaming(accumulated.toString().trim())
                        }
                    }
                    accumulated.toString().trim().trim('"', '“', '”')
                }

                if (fullText.isNotBlank()) {
                    quotePrefs.edit()
                        .putString(KEY_LAST_AI_QUOTE, fullText)
                        .putString(KEY_LAST_CHARACTER, chosenCharacter.name)
                        .apply()
                    _quoteState.value = QuoteUiState.Success(fullText)
                    if (autoSpeakAfter) {
                        speakQuoteForCharacter(fullText, chosenCharacter)
                    }
                } else {
                    restoreCachedQuoteOrShowError("AI returned an empty quote. Tap refresh to try again.")
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Quote generation timed out after fallback", e)
                restoreCachedQuoteOrShowError("Quote generation timed out. Tap refresh to retry.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Quote generation failed", e)
                restoreCachedQuoteOrShowError(
                    e.localizedMessage ?: "Failed to generate motivational quote."
                )
            }
        }
    }

    private fun restoreCachedQuoteOrShowError(errorMessage: String) {
        val cachedQuote = quotePrefs.getString(KEY_LAST_AI_QUOTE, null)?.trim()
        if (!cachedQuote.isNullOrBlank()) {
            val cachedCharName = quotePrefs.getString(KEY_LAST_CHARACTER, null)
            val cachedChar = DbzCharacter.entries.firstOrNull { it.name == cachedCharName }
            if (cachedChar != null) {
                _activeCharacter.value = cachedChar
            }
            _quoteState.value = QuoteUiState.Success(cachedQuote)
        } else {
            _quoteState.value = QuoteUiState.Error(errorMessage)
        }
    }

    /**
     * Plays or stops the currently displayed quote in the active DBZ character's voice.
     * Character switching is handled explicitly by tapping the Oozaru logo ([cycleCharacterOnly]).
     */
    fun toggleSpeakCurrentQuote() {
        if (_voiceState.value is VoicePlaybackState.Playing ||
            _voiceState.value is VoicePlaybackState.Synthesizing
        ) {
            stopVoice()
            return
        }

        val currentQuote = when (val state = _quoteState.value) {
            is QuoteUiState.Success -> state.quote
            is QuoteUiState.Streaming -> state.quote
            else -> return
        }
        if (currentQuote.isBlank()) return

        speakQuoteForCharacter(currentQuote, _activeCharacter.value)
    }

    private fun speakQuoteForCharacter(quote: String, character: DbzCharacter) {
        voiceJob?.cancel()
        voiceJob = viewModelScope.launch {
            try {
                val cacheKey = "${character.name}::$quote"
                val cached = audioCache[cacheKey]
                val cloudAudio = if (cached != null) {
                    cached
                } else {
                    _voiceState.value = VoicePlaybackState.Synthesizing
                    trySynthesizeCharacterVoice(quote, character)?.also { pair ->
                        audioCache[cacheKey] = pair
                    }
                }

                hasSpokenCurrentQuote = true
                if (cloudAudio != null) {
                    val (audioBytes, mimeType) = cloudAudio
                    _voiceState.value = VoicePlaybackState.Playing
                    if (mimeType.startsWith("audio/L16", ignoreCase = true) ||
                        mimeType.startsWith("audio/pcm", ignoreCase = true)
                    ) {
                        val sampleRate = DbzSoundEngine.parsePcmSampleRate(mimeType)
                        soundEngine.playPcmAudio(audioBytes, sampleRate, character.vocalMastering)
                    } else {
                        soundEngine.playEncodedAudio(
                            getApplication(),
                            audioBytes,
                            mimeType,
                            character.vocalMastering
                        )
                    }
                    _voiceState.value = VoicePlaybackState.Idle
                } else {
                    // Resilience fallback for devices where cloud TTS is temporarily unavailable
                    // or offline: synthesize via Android's on-device TTS tuned to this character.
                    _voiceState.value = VoicePlaybackState.Playing
                    val spoken = speakWithCharacterOnDeviceTts(quote, character)
                    if (spoken) {
                        _voiceState.value = VoicePlaybackState.Idle
                    } else {
                        _voiceState.value = VoicePlaybackState.Error("Voice playback unavailable on this device.")
                    }
                }
            } catch (e: CancellationException) {
                stopLocalTts()
                soundEngine.stop()
                _voiceState.value = VoicePlaybackState.Idle
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "${character.displayName} voice playback failed", e)
                _voiceState.value = VoicePlaybackState.Error(
                    e.localizedMessage ?: "Voice playback failed."
                )
            }
        }
    }

    private suspend fun trySynthesizeCharacterVoice(
        quote: String,
        character: DbzCharacter
    ): Pair<ByteArray, String>? {
        return try {
            val ttsPrompt = buildString {
                append("Studio Voice Direction (do NOT speak these notes aloud): ")
                append(character.vocalDeliveryDirection)
                append(" Record as an intimate, close-mic cinema studio take with deep chest resonance, ")
                append("authentic human breath, natural pacing, and emotional weight — never robotic or flat.\n")
                append("Speak ONLY the exact transcript below verbatim:\n")
                append(quote)
            }

            val response = withTimeout(TTS_TIMEOUT_MS) {
                getTtsModelFor(character).generateContent(ttsPrompt)
            }

            val audioPart = response.candidates
                .firstOrNull()
                ?.content
                ?.parts
                ?.filterIsInstance<InlineDataPart>()
                ?.firstOrNull()

            if (audioPart != null && audioPart.inlineData.isNotEmpty()) {
                audioPart.inlineData to audioPart.mimeType
            } else {
                Log.w(TAG, "Gemini TTS returned empty payload for ${character.displayName}; trying device TTS fallback.")
                null
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Gemini TTS failed for ${character.displayName} (${e.message}); falling back to device TTS.", e)
            null
        }
    }

    /**
     * Synthesizes [text] using Android's system TTS tuned to [character]'s pitch, speaking rate,
     * and low-shelf bass weight via [DbzSoundEngine.playWavFileWithBassBoost].
     */
    private suspend fun speakWithCharacterOnDeviceTts(
        text: String,
        character: DbzCharacter
    ): Boolean = withContext(Dispatchers.IO) {
        val context = getApplication<Application>()
        val tts = initOrGetLocalTts(context) ?: return@withContext false

        tts.setPitch(character.fallbackPitch)
        tts.setSpeechRate(character.fallbackRate)
        selectEnglishVoiceForCharacter(tts, character)

        val wavFile = File(context.cacheDir, "oozaru_local_${System.currentTimeMillis()}.wav")
        try {
            val synthesized = synthesizeToWavFile(tts, text, wavFile)
            if (synthesized && wavFile.exists() && wavFile.length() > 44L) {
                soundEngine.playWavFileWithBassBoost(wavFile, character.vocalMastering)
                return@withContext true
            }
            return@withContext speakDirectViaTts(tts, text)
        } finally {
            wavFile.delete()
        }
    }

    private suspend fun initOrGetLocalTts(context: Context): TextToSpeech? {
        localTts?.let { return it }
        return try {
            withTimeout(5_000L) {
                suspendCancellableCoroutine { cont ->
                    var engine: TextToSpeech? = null
                    engine = TextToSpeech(context) { status ->
                        if (status == TextToSpeech.SUCCESS) {
                            engine?.language = Locale.US
                            localTts = engine
                            if (cont.isActive) cont.resume(engine)
                        } else {
                            Log.w(TAG, "On-device TextToSpeech init failed with status=$status")
                            engine?.shutdown()
                            if (cont.isActive) cont.resume(null)
                        }
                    }
                    cont.invokeOnCancellation {
                        if (localTts == null) {
                            engine?.shutdown()
                        }
                    }
                }
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(TAG, "On-device TextToSpeech init timed out or errored: ${e.message}")
            null
        }
    }

    private fun selectEnglishVoiceForCharacter(tts: TextToSpeech, character: DbzCharacter) {
        try {
            val voices = tts.voices ?: return
            val englishVoices = voices.filter {
                it.locale?.language.equals("en", ignoreCase = true) && !it.isNetworkConnectionRequired
            }
            if (englishVoices.isEmpty()) return

            // Prioritize highest-quality offline male voices for the most natural, realistic timbre
            val highQualityPool = englishVoices
                .filter { it.quality >= android.speech.tts.Voice.QUALITY_NORMAL }
                .sortedByDescending { it.quality }
                .ifEmpty { englishVoices }

            val malePreferredPool = highQualityPool.filter { voice ->
                val name = voice.name.lowercase(Locale.US)
                "male" in name || "iol" in name || "tpd" in name || "gba" in name ||
                    "rjs" in name || "iom" in name || "sfg" in name || "wavenet-d" in name ||
                    "wavenet-b" in name
            }.ifEmpty { highQualityPool }

            tts.voice = malePreferredPool[character.ordinal % malePreferredPool.size]
        } catch (_: Throwable) {
        }
    }

    private suspend fun synthesizeToWavFile(
        tts: TextToSpeech,
        text: String,
        outputFile: File
    ): Boolean {
        val utteranceId = "oozaru_wav_${UUID.randomUUID()}"
        return try {
            withTimeout(12_000L) {
                suspendCancellableCoroutine { cont ->
                    tts.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                        override fun onStart(id: String?) {}
                        override fun onDone(id: String?) {
                            if (id == utteranceId && cont.isActive) cont.resume(true)
                        }

                        @Deprecated("Deprecated in Java")
                        override fun onError(id: String?) {
                            if (id == utteranceId && cont.isActive) cont.resume(false)
                        }

                        override fun onError(id: String?, errorCode: Int) {
                            if (id == utteranceId && cont.isActive) cont.resume(false)
                        }
                    })
                    val result = tts.synthesizeToFile(text, Bundle(), outputFile, utteranceId)
                    if (result != TextToSpeech.SUCCESS && cont.isActive) {
                        cont.resume(false)
                    }
                    cont.invokeOnCancellation {
                        tts.stop()
                    }
                }
            }
        } catch (e: CancellationException) {
            throw e
        } catch (_: Throwable) {
            false
        }
    }

    private suspend fun speakDirectViaTts(tts: TextToSpeech, text: String): Boolean {
        val utteranceId = "oozaru_speak_${UUID.randomUUID()}"
        return try {
            withTimeout(18_000L) {
                suspendCancellableCoroutine { cont ->
                    tts.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                        override fun onStart(id: String?) {}
                        override fun onDone(id: String?) {
                            if (id == utteranceId && cont.isActive) cont.resume(true)
                        }

                        @Deprecated("Deprecated in Java")
                        override fun onError(id: String?) {
                            if (id == utteranceId && cont.isActive) cont.resume(false)
                        }

                        override fun onError(id: String?, errorCode: Int) {
                            if (id == utteranceId && cont.isActive) cont.resume(false)
                        }
                    })
                    val result = tts.speak(text, TextToSpeech.QUEUE_FLUSH, Bundle(), utteranceId)
                    if (result != TextToSpeech.SUCCESS && cont.isActive) {
                        cont.resume(false)
                    }
                    cont.invokeOnCancellation {
                        tts.stop()
                    }
                }
            }
        } catch (e: CancellationException) {
            throw e
        } catch (_: Throwable) {
            false
        }
    }

    private fun stopLocalTts() {
        try {
            localTts?.stop()
        } catch (_: Throwable) {
        }
    }

    fun stopVoice() {
        voiceJob?.cancel()
        voiceJob = null
        stopLocalTts()
        soundEngine.stop()
        _voiceState.value = VoicePlaybackState.Idle
    }

    override fun onCleared() {
        super.onCleared()
        stopLocalTts()
        try {
            localTts?.shutdown()
        } catch (_: Throwable) {
        }
        localTts = null
        soundEngine.stop()
    }
}
