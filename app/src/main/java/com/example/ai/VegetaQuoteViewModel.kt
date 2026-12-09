package com.example.ai

import android.app.Application
import android.content.Context
import androidx.compose.runtime.Immutable
import androidx.lifecycle.AndroidViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

private const val QUOTE_PREFS_NAME = "oozaru_offline_quote_prefs"
private const val KEY_LAST_CHARACTER = "last_character_name"
private const val KEY_LAST_DIALOGUE_ID = "last_dialogue_id"

@Immutable
data class OfflineQuoteUiState(
    val quote: String,
    val indexInVault: Int,
    val totalInVault: Int
)

/**
 * 100% Offline Pre-Existing Oozaru Quote ViewModel.
 * Draws instantaneously from the 96 pre-saved DBZ warrior quotes in [OfflineDbzDialogues] using
 * non-repeating shuffled decks per warrior. Zero AI generation, zero network calls, zero errors.
 */
class VegetaQuoteViewModel(application: Application) : AndroidViewModel(application) {

    private val dialogueDecks = mutableMapOf<DbzCharacter, ArrayDeque<OfflineDbzDialogue>>()
    private val lastDialogueByCharacter = mutableMapOf<DbzCharacter, OfflineDbzDialogue>()

    private val prefs by lazy {
        getApplication<Application>().getSharedPreferences(QUOTE_PREFS_NAME, Context.MODE_PRIVATE)
    }

    private val _activeCharacter = MutableStateFlow(loadInitialCharacter())
    val activeCharacter: StateFlow<DbzCharacter> = _activeCharacter.asStateFlow()

    private val _quoteState = MutableStateFlow(loadInitialQuote(_activeCharacter.value))
    val quoteState: StateFlow<OfflineQuoteUiState> = _quoteState.asStateFlow()

    private fun loadInitialCharacter(): DbzCharacter {
        val savedName = prefs.getString(KEY_LAST_CHARACTER, null)
        return DbzCharacter.entries.firstOrNull { it.name == savedName } ?: DbzCharacter.VEGETA
    }

    private fun loadInitialQuote(character: DbzCharacter): OfflineQuoteUiState {
        val savedId = prefs.getString(KEY_LAST_DIALOGUE_ID, null)
        val initialDialogue = savedId?.let { OfflineDbzDialogues.findById(character, it) }
            ?: nextDialogueFor(character, overallProgressPct = 0)
        lastDialogueByCharacter[character] = initialDialogue
        return buildUiState(character, initialDialogue)
    }

    /**
     * Triggered when the user taps the live Oozaru Great Ape emblem:
     * Immediately switches to the next DBZ warrior and displays a pre-saved offline quote from
     * that warrior's vault right away (zero loading, zero AI).
     */
    fun cycleCharacter(overallProgressPct: Int = 0) {
        val all = DbzCharacter.entries
        val next = all[(_activeCharacter.value.ordinal + 1) % all.size]
        _activeCharacter.value = next
        val dialogue = nextDialogueFor(next, overallProgressPct)
        lastDialogueByCharacter[next] = dialogue
        persistSelection(next, dialogue)
        _quoteState.value = buildUiState(next, dialogue)
    }

    /**
     * Immediately cycles to the next pre-saved offline quote for the active warrior.
     */
    fun nextOfflineQuote(overallProgressPct: Int = 0) {
        val chosenCharacter = _activeCharacter.value
        val dialogue = nextDialogueFor(chosenCharacter, overallProgressPct)
        lastDialogueByCharacter[chosenCharacter] = dialogue
        persistSelection(chosenCharacter, dialogue)
        _quoteState.value = buildUiState(chosenCharacter, dialogue)
    }

    private fun persistSelection(character: DbzCharacter, dialogue: OfflineDbzDialogue) {
        prefs.edit()
            .putString(KEY_LAST_CHARACTER, character.name)
            .putString(KEY_LAST_DIALOGUE_ID, dialogue.id)
            .apply()
    }

    private fun buildUiState(
        character: DbzCharacter,
        dialogue: OfflineDbzDialogue
    ): OfflineQuoteUiState {
        val vault = OfflineDbzDialogues.allFor(character)
        val index = (vault.indexOfFirst { it.id == dialogue.id }.takeIf { it >= 0 } ?: 0) + 1
        return OfflineQuoteUiState(
            quote = dialogue.text,
            indexInVault = index,
            totalInVault = vault.size.coerceAtLeast(1)
        )
    }

    private fun nextDialogueFor(
        character: DbzCharacter,
        overallProgressPct: Int
    ): OfflineDbzDialogue {
        val deck = dialogueDecks.getOrPut(character) { ArrayDeque() }
        if (deck.isEmpty()) {
            val all = OfflineDbzDialogues.allFor(character)
            val preferredTier = if (overallProgressPct >= 50) DialogueTier.MOMENTUM else DialogueTier.IGNITE
            val priorityPool = all.filter { it.tier == preferredTier || it.tier == DialogueTier.CORE }.shuffled()
            val secondaryPool = all.filter { it.tier != preferredTier && it.tier != DialogueTier.CORE }.shuffled()
            val combined = (priorityPool + secondaryPool).toMutableList()

            val lastShown = lastDialogueByCharacter[character]
            if (combined.size > 1 && combined.first().id == lastShown?.id) {
                val first = combined.removeAt(0)
                combined.add(first)
            }
            deck.addAll(combined)
        }
        return deck.removeFirst()
    }
}
