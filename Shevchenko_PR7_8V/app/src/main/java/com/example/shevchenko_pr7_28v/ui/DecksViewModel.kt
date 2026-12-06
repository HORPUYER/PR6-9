package com.example.shevchenko_pr7.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.shevchenko_pr7.data.AppDatabase
import com.example.shevchenko_pr7.data.DeckWithStats
import com.example.shevchenko_pr7.data.FlashcardsRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class DecksViewModel(app: Application) : AndroidViewModel(app) {

    private val repository = FlashcardsRepository(AppDatabase.get(app).flashcardsDao())

    val decks: StateFlow<List<DeckWithStats>> = repository.observeDecks()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _importResult = MutableSharedFlow<Int>()
    val importResult: SharedFlow<Int> = _importResult

    init {
        viewModelScope.launch(Dispatchers.IO) {
            repository.ensureDefaultData()
        }
    }

    fun createDeck(title: String) {
        if (title.isBlank()) return
        viewModelScope.launch(Dispatchers.IO) {
            repository.createDeck(title)
        }
    }

    fun importWords(deckId: Long, fileContent: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val count = repository.importWordsFromLines(deckId, fileContent)
            _importResult.emit(count)
        }
    }
}