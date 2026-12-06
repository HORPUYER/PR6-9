package com.example.shevchenko_pr7.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface FlashcardsDao {

    @Query(
        """
        SELECT d.id, d.title,
               COUNT(w.id) AS totalWords,
               COALESCE(SUM(CASE WHEN w.learned = 1 THEN 1 ELSE 0 END), 0) AS learnedWords
        FROM decks d
        LEFT JOIN words w ON d.id = w.deck_id
        GROUP BY d.id
        ORDER BY d.id DESC
        """
    )
    fun observeDecksWithStats(): Flow<List<DeckWithStats>>

    @Query("SELECT COUNT(*) FROM decks")
    suspend fun getDecksCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDeck(deck: DeckEntity): Long

    @Query("SELECT * FROM words WHERE deck_id = :deckId ORDER BY id ASC")
    suspend fun getWordsByDeck(deckId: Long): List<WordEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWord(word: WordEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWords(words: List<WordEntity>)

    @Query("UPDATE words SET learned = :learned WHERE id = :wordId")
    suspend fun setWordLearned(wordId: Long, learned: Boolean)
}