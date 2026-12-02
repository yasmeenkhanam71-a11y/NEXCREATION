package com.example.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "flashcard_decks",
    indices = [
        Index(value = ["userId"]),
        Index(value = ["userId", "lastStudiedAt"]),
        Index(value = ["conversationId"])
    ]
)
data class FlashcardDeckEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: Long,
    val conversationId: Long? = null,
    val title: String,
    val summary: String,
    val focusLevel: String = "Balanced",
    val cardsJson: String,
    val totalCards: Int = 0,
    val masteredCount: Int = 0,
    val studySessionsCount: Int = 0,
    val createdAt: Long = System.currentTimeMillis(),
    val lastStudiedAt: Long = System.currentTimeMillis()
)
