package com.example.data.model

import com.squareup.moshi.JsonClass

enum class FlashcardMastery {
    NEW,
    LEARNING,
    MASTERED
}

@JsonClass(generateAdapter = true)
data class FlashcardItem(
    val id: Int = 1,
    val front: String = "",
    val back: String = "",
    val hint: String = "",
    val concept: String = "",
    val difficulty: String = "Medium", // Easy, Medium, Hard
    val mastery: String = FlashcardMastery.NEW.name // NEW, LEARNING, MASTERED
) {
    val masteryState: FlashcardMastery
        get() = try {
            FlashcardMastery.valueOf(mastery.uppercase())
        } catch (_: Exception) {
            FlashcardMastery.NEW
        }
}

@JsonClass(generateAdapter = true)
data class FlashcardDeckPayload(
    val title: String = "Study Flashcards",
    val summary: String = "",
    val cards: List<FlashcardItem> = emptyList()
)

data class FlashcardDeck(
    val localId: Long = 0L,
    val userId: Long = 1L,
    val conversationId: Long? = null,
    val title: String,
    val summary: String,
    val focusLevel: String = "Balanced",
    val cards: List<FlashcardItem>,
    val masteredCount: Int = cards.count { it.masteryState == FlashcardMastery.MASTERED },
    val totalCards: Int = cards.size,
    val studySessionsCount: Int = 0,
    val createdAt: Long = System.currentTimeMillis(),
    val lastStudiedAt: Long = System.currentTimeMillis()
) {
    val masteryProgress: Float
        get() = if (cards.isEmpty()) 0f else cards.count { it.masteryState == FlashcardMastery.MASTERED }.toFloat() / cards.size.toFloat()

    val isFullyMastered: Boolean
        get() = cards.isNotEmpty() && cards.all { it.masteryState == FlashcardMastery.MASTERED }
}
