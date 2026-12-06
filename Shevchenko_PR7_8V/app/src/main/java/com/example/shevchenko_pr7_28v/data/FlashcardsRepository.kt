package com.example.shevchenko_pr7.data

import kotlinx.coroutines.flow.Flow

class FlashcardsRepository(private val dao: FlashcardsDao) {

    fun observeDecks(): Flow<List<DeckWithStats>> = dao.observeDecksWithStats()

    suspend fun ensureDefaultData() {
        if (dao.getDecksCount() == 0) {
            val deckId = dao.insertDeck(DeckEntity(title = "Базовый английский"))
            dao.insertWords(
                listOf(
                    WordEntity(deckId = deckId, original = "developer", translation = "разработчик"),
                    WordEntity(deckId = deckId, original = "database", translation = "база данных"),
                    WordEntity(deckId = deckId, original = "screen", translation = "экран"),
                    WordEntity(deckId = deckId, original = "memory", translation = "память")
                )
            )
        }
    }

    suspend fun createDeck(title: String): Long =
        dao.insertDeck(DeckEntity(title = title.trim()))

    suspend fun getWordsByDeck(deckId: Long): List<WordEntity> =
        dao.getWordsByDeck(deckId)

    suspend fun addWord(deckId: Long, original: String, translation: String) {
        dao.insertWord(
            WordEntity(
                deckId = deckId,
                original = original.trim(),
                translation = translation.trim()
            )
        )
    }

    suspend fun setLearned(wordId: Long, learned: Boolean) {
        dao.setWordLearned(wordId, learned)
    }

    suspend fun importWordsFromLines(deckId: Long, rawText: String): Int {
        val parsed = rawText.lineSequence()
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .mapNotNull { line ->
                val parts = when {
                    line.contains(" - ") -> line.split(" - ", limit = 2)
                    line.contains(";") -> line.split(";", limit = 2)
                    line.contains("=") -> line.split("=", limit = 2)
                    else -> emptyList()
                }
                if (parts.size == 2 && parts[0].isNotBlank() && parts[1].isNotBlank()) {
                    WordEntity(
                        deckId = deckId,
                        original = parts[0].trim(),
                        translation = parts[1].trim()
                    )
                } else {
                    null
                }
            }
            .toList()

        if (parsed.isNotEmpty()) {
            dao.insertWords(parsed)
        }
        return parsed.size
    }
}