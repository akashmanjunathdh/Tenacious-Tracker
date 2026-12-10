package com.example.ai

import android.app.Application
import android.content.Context
import androidx.compose.runtime.Immutable
import androidx.lifecycle.AndroidViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

private const val QUOTE_PREFS_NAME = "offline_daily_quote_prefs"
private const val KEY_LAST_QUOTE_ID = "last_quote_id"

@Immutable
data class OfflineQuoteUiState(
    val quote: String,
    val indexInVault: Int,
    val totalInVault: Int
)

/**
 * 100% offline built-in motivational quotes ViewModel.
 * Cycles smoothly through [OfflineCoachDialogues.allQuotes] with zero network dependency.
 */
class CoachQuoteViewModel(application: Application) : AndroidViewModel(application) {

    private val deck = ArrayDeque<BuiltInQuote>()
    private var lastQuote: BuiltInQuote? = null

    private val prefs by lazy {
        getApplication<Application>().getSharedPreferences(QUOTE_PREFS_NAME, Context.MODE_PRIVATE)
    }

    private val _quoteState = MutableStateFlow(loadInitialQuote())
    val quoteState: StateFlow<OfflineQuoteUiState> = _quoteState.asStateFlow()

    private fun loadInitialQuote(): OfflineQuoteUiState {
        val savedId = prefs.getString(KEY_LAST_QUOTE_ID, null)
        val initial = savedId?.let { OfflineCoachDialogues.findById(it) } ?: drawNextQuote()
        lastQuote = initial
        return buildUiState(initial)
    }

    fun nextOfflineQuote() {
        val quote = drawNextQuote()
        lastQuote = quote
        prefs.edit().putString(KEY_LAST_QUOTE_ID, quote.id).apply()
        _quoteState.value = buildUiState(quote)
    }

    private fun buildUiState(quote: BuiltInQuote): OfflineQuoteUiState {
        val all = OfflineCoachDialogues.allQuotes
        val index = (all.indexOfFirst { it.id == quote.id }.takeIf { it >= 0 } ?: 0) + 1
        return OfflineQuoteUiState(
            quote = quote.text,
            indexInVault = index,
            totalInVault = all.size.coerceAtLeast(1)
        )
    }

    private fun drawNextQuote(): BuiltInQuote {
        if (deck.isEmpty()) {
            val shuffled = OfflineCoachDialogues.allQuotes.shuffled().toMutableList()
            if (shuffled.size > 1 && shuffled.first().id == lastQuote?.id) {
                val first = shuffled.removeAt(0)
                shuffled.add(first)
            }
            deck.addAll(shuffled)
        }
        return deck.removeFirst()
    }
}
