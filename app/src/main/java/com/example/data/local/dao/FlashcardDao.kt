package com.example.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.local.entity.FlashcardDeckEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface FlashcardDao {

    @Query("SELECT * FROM flashcard_decks WHERE userId = :userId ORDER BY lastStudiedAt DESC, createdAt DESC")
    fun getDecksForUser(userId: Long): Flow<List<FlashcardDeckEntity>>

    @Query("SELECT * FROM flashcard_decks WHERE conversationId = :conversationId ORDER BY lastStudiedAt DESC")
    fun getDecksForConversation(conversationId: Long): Flow<List<FlashcardDeckEntity>>

    @Query("SELECT * FROM flashcard_decks WHERE id = :deckId LIMIT 1")
    suspend fun getDeckById(deckId: Long): FlashcardDeckEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDeck(deck: FlashcardDeckEntity): Long

    @Update
    suspend fun updateDeck(deck: FlashcardDeckEntity)

    @Query("DELETE FROM flashcard_decks WHERE id = :deckId")
    suspend fun deleteDeck(deckId: Long)

    @Query("SELECT COUNT(*) FROM flashcard_decks WHERE userId = :userId")
    fun getDeckCountForUser(userId: Long): Flow<Int>
}
