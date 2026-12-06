package com.example.shevchenko_pr7.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.shevchenko_pr7.data.AppDatabase
import com.example.shevchenko_pr7.data.FlashcardsRepository
import com.example.shevchenko_pr7.data.WordEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

data class TrainingUiState(
    val cards: List<WordEntity> = emptyList(),
    val currentIndex: Int = 0,
    val isLoaded: Boolean = false
) {
    val currentCard: WordEntity? get() = cards.getOrNull(currentIndex)
}

class TrainingViewModel(app: Application) : AndroidViewModel(app) {

    private val repository = FlashcardsRepository(AppDatabase.get(app).flashcardsDao())

    private val _state = MutableStateFlow(TrainingUiState())
    val state: StateFlow<TrainingUiState> = _state

    private var loadedDeckId: Long = -1L

    fun loadDeck(deckId: Long) {
        if (loadedDeckId == deckId && _state.value.isLoaded) return
        loadedDeckId = deckId
        viewModelScope.launch(Dispatchers.IO) {
            val words = repository.getWordsByDeck(deckId)
            _state.value = TrainingUiState(cards = words, currentIndex = 0, isLoaded = true)
        }
    }

    fun nextCard() {
        val current = _state.value
        if (current.cards.isEmpty()) return
        val nextIndex = (current.currentIndex + 1) % current.cards.size
        _state.value = current.copy(currentIndex = nextIndex)
    }

    fun shuffleCards() {
        val current = _state.value
        if (current.cards.size <= 1) return
        _state.value = current.copy(cards = current.cards.shuffled(), currentIndex = 0)
    }

    fun setCurrentLearned(learned: Boolean) {
        val current = _state.value
        val card = current.currentCard ?: return
        if (card.learned == learned) return

        val updatedCards = current.cards.toMutableList().apply {
            this[current.currentIndex] = card.copy(learned = learned)
        }
        _state.value = current.copy(cards = updatedCards)

        viewModelScope.launch(Dispatchers.IO) {
            repository.setLearned(card.id, learned)
        }
    }
}