package com.example.data.repository

import com.example.data.api.NexoraAiClient
import com.example.data.api.NexoraAiContent
import com.example.data.api.NexoraAiGenerationConfig
import com.example.data.api.NexoraAiPart
import com.example.data.api.NexoraAiRequest
import com.example.data.api.textOrNull
import com.example.data.local.dao.FlashcardDao
import com.example.data.local.entity.ChatMessageEntity
import com.example.data.local.entity.FlashcardDeckEntity
import com.example.data.model.FlashcardDeck
import com.example.data.model.FlashcardDeckPayload
import com.example.data.model.FlashcardItem
import com.example.data.model.FlashcardMastery
import com.squareup.moshi.Types
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

class FlashcardRepository(
    private val flashcardDao: FlashcardDao
) {
    private val cardListType = Types.newParameterizedType(List::class.java, FlashcardItem::class.java)
    private val cardListAdapter = NexoraAiClient.moshi.adapter<List<FlashcardItem>>(cardListType)
    private val payloadAdapter = NexoraAiClient.moshi.adapter(FlashcardDeckPayload::class.java)

    fun getDecksForUser(userId: Long): Flow<List<FlashcardDeck>> {
        return flashcardDao.getDecksForUser(userId).map { entities ->
            entities.map { it.toFlashcardDeck() }
        }
    }

    fun getDecksForConversation(conversationId: Long): Flow<List<FlashcardDeck>> {
        return flashcardDao.getDecksForConversation(conversationId).map { entities ->
            entities.map { it.toFlashcardDeck() }
        }
    }

    suspend fun getDeckById(deckId: Long): FlashcardDeck? = withContext(Dispatchers.IO) {
        flashcardDao.getDeckById(deckId)?.toFlashcardDeck()
    }

    suspend fun saveDeck(userId: Long, deck: FlashcardDeck): FlashcardDeck = withContext(Dispatchers.IO) {
        val masteredCount = deck.cards.count { it.masteryState == FlashcardMastery.MASTERED }
        val now = System.currentTimeMillis()
        val entity = FlashcardDeckEntity(
            id = deck.localId,
            userId = userId,
            conversationId = deck.conversationId,
            title = deck.title,
            summary = deck.summary,
            focusLevel = deck.focusLevel,
            cardsJson = cardListAdapter.toJson(deck.cards),
            totalCards = deck.cards.size,
            masteredCount = masteredCount,
            studySessionsCount = deck.studySessionsCount,
            createdAt = if (deck.localId == 0L) now else deck.createdAt,
            lastStudiedAt = now
        )
        val id = flashcardDao.insertDeck(entity)
        deck.copy(
            localId = if (deck.localId == 0L) id else deck.localId,
            userId = userId,
            totalCards = deck.cards.size,
            masteredCount = masteredCount,
            lastStudiedAt = now
        )
    }

    suspend fun updateCardMastery(
        deckId: Long,
        cardId: Int,
        mastery: FlashcardMastery
    ): FlashcardDeck? = withContext(Dispatchers.IO) {
        val existing = flashcardDao.getDeckById(deckId) ?: return@withContext null
        val deck = existing.toFlashcardDeck()
        val updatedCards = deck.cards.map { card ->
            if (card.id == cardId) card.copy(mastery = mastery.name) else card
        }
        val masteredCount = updatedCards.count { it.masteryState == FlashcardMastery.MASTERED }
        val now = System.currentTimeMillis()
        val updatedEntity = existing.copy(
            cardsJson = cardListAdapter.toJson(updatedCards),
            totalCards = updatedCards.size,
            masteredCount = masteredCount,
            lastStudiedAt = now
        )
        flashcardDao.updateDeck(updatedEntity)
        updatedEntity.toFlashcardDeck()
    }

    suspend fun upsertCard(
        deckId: Long,
        card: FlashcardItem
    ): FlashcardDeck? = withContext(Dispatchers.IO) {
        val existing = flashcardDao.getDeckById(deckId) ?: return@withContext null
        val deck = existing.toFlashcardDeck()
        val hasCard = deck.cards.any { it.id == card.id && card.id > 0 }
        val updatedCards = if (hasCard) {
            deck.cards.map { if (it.id == card.id) card else it }
        } else {
            val nextId = (deck.cards.maxOfOrNull { it.id } ?: 0) + 1
            deck.cards + card.copy(id = nextId)
        }
        val masteredCount = updatedCards.count { it.masteryState == FlashcardMastery.MASTERED }
        val now = System.currentTimeMillis()
        val updatedEntity = existing.copy(
            cardsJson = cardListAdapter.toJson(updatedCards),
            totalCards = updatedCards.size,
            masteredCount = masteredCount,
            lastStudiedAt = now
        )
        flashcardDao.updateDeck(updatedEntity)
        updatedEntity.toFlashcardDeck()
    }

    suspend fun deleteCard(
        deckId: Long,
        cardId: Int
    ): FlashcardDeck? = withContext(Dispatchers.IO) {
        val existing = flashcardDao.getDeckById(deckId) ?: return@withContext null
        val deck = existing.toFlashcardDeck()
        val updatedCards = deck.cards.filterNot { it.id == cardId }
        val masteredCount = updatedCards.count { it.masteryState == FlashcardMastery.MASTERED }
        val now = System.currentTimeMillis()
        val updatedEntity = existing.copy(
            cardsJson = cardListAdapter.toJson(updatedCards),
            totalCards = updatedCards.size,
            masteredCount = masteredCount,
            lastStudiedAt = now
        )
        flashcardDao.updateDeck(updatedEntity)
        updatedEntity.toFlashcardDeck()
    }

    suspend fun recordStudySessionCompleted(deckId: Long): FlashcardDeck? = withContext(Dispatchers.IO) {
        val existing = flashcardDao.getDeckById(deckId) ?: return@withContext null
        val updatedEntity = existing.copy(
            studySessionsCount = existing.studySessionsCount + 1,
            lastStudiedAt = System.currentTimeMillis()
        )
        flashcardDao.updateDeck(updatedEntity)
        updatedEntity.toFlashcardDeck()
    }

    suspend fun resetDeckMastery(deckId: Long): FlashcardDeck? = withContext(Dispatchers.IO) {
        val existing = flashcardDao.getDeckById(deckId) ?: return@withContext null
        val deck = existing.toFlashcardDeck()
        val resetCards = deck.cards.map { it.copy(mastery = FlashcardMastery.NEW.name) }
        val updatedEntity = existing.copy(
            cardsJson = cardListAdapter.toJson(resetCards),
            masteredCount = 0,
            lastStudiedAt = System.currentTimeMillis()
        )
        flashcardDao.updateDeck(updatedEntity)
        updatedEntity.toFlashcardDeck()
    }

    suspend fun deleteDeck(deckId: Long) = withContext(Dispatchers.IO) {
        flashcardDao.deleteDeck(deckId)
    }

    /**
     * Extracts key concepts from a chat session into structured interactive flashcards via NexoraAiClient.
     */
    suspend fun generateFlashcardsFromChatHistory(
        userId: Long,
        conversationId: Long?,
        conversationTitle: String,
        messages: List<ChatMessageEntity>,
        cardCount: Int = 10,
        focusLevel: String = "Balanced"
    ): Result<FlashcardDeck> = withContext(Dispatchers.IO) {
        val relevantMessages = if (messages.size > 25) messages.takeLast(25) else messages
        val transcript = buildString {
            for (msg in relevantMessages) {
                val roleLabel = if (msg.role == "user") "Learner" else "Assistant"
                val cleanText = msg.content.trim().take(900).replace("\n", " ")
                if (cleanText.isNotBlank()) {
                    appendLine("$roleLabel: $cleanText")
                }
            }
        }.trim()

        if (transcript.isBlank()) {
            return@withContext Result.failure(
                IllegalStateException("This chat has no messages yet. Send a few questions or study notes first, then generate flashcards.")
            )
        }

        val focusGuidance = when (focusLevel) {
            "Foundations" -> "Focus on clear core definitions, essential terminology, and intuitive explanations suitable for quick recall."
            "Deep Mastery" -> "Focus on edge cases, comparisons, cause-and-effect reasoning, formulas, and practical application scenarios."
            else -> "Balance core definitions, key principles, formulas/code patterns, and applied recall questions."
        }

        val safeTitle = conversationTitle.ifBlank { "Chat Study Session" }
        val prompt = """
            You are an expert study-deck designer.
            Distill the key concepts from the chat transcript below into exactly $cardCount high-yield digital flashcards for active-recall studying.

            Session Title: "$safeTitle"
            Focus Level: $focusLevel — $focusGuidance

            --- CHAT TRANSCRIPT ---
            $transcript
            --- END TRANSCRIPT ---

            Rules:
            - Every card must come directly from concepts, facts, formulas, code, or ideas discussed in the transcript.
            - Keep each "front" concise and specific (a clear question, prompt, or concept term).
            - Keep each "back" crisp, accurate, and memorable (2–4 sentences or bullet-style takeaway).
            - Include a short helpful "hint" (1 sentence clue that doesn't give away the full answer).
            - Include a short "concept" tag (2–4 words) and "difficulty" ("Easy", "Medium", or "Hard").

            Return ONLY valid raw JSON (no markdown fences, no commentary) matching this exact schema:
            {
              "title": "Concise deck title",
              "summary": "1-sentence overview of what this deck helps you master",
              "cards": [
                {
                  "id": 1,
                  "front": "Clear active-recall question or term",
                  "back": "Direct, accurate explanation and takeaway",
                  "hint": "Short memory cue",
                  "concept": "Topic Tag",
                  "difficulty": "Medium"
                }
              ]
            }
        """.trimIndent()

        val request = NexoraAiRequest(
            contents = listOf(
                NexoraAiContent(
                    role = "user",
                    parts = listOf(NexoraAiPart(text = prompt))
                )
            ),
            systemInstruction = NexoraAiContent(
                parts = listOf(
                    NexoraAiPart(
                        text = "You convert conversations into accurate active-recall study flashcards. Output strictly valid JSON matching the requested schema with no markdown code blocks."
                    )
                )
            ),
            generationConfig = NexoraAiGenerationConfig(
                temperature = 0.35f,
                topP = 0.9f,
                maxOutputTokens = 4096
            )
        )

        val apiResult = NexoraAiClient.generate(request, model = "gemini-3.5-flash")
        val response = apiResult.getOrElse { error ->
            return@withContext Result.failure(
                IllegalStateException(error.message ?: "Failed to connect to AI service while generating flashcards.")
            )
        }

        val rawText = response.textOrNull()?.trim().orEmpty()
        if (rawText.isBlank()) {
            return@withContext Result.failure(
                IllegalStateException("The AI returned an empty response. Please try generating flashcards again.")
            )
        }

        val parsedDeck = parseFlashcardDeckJson(
            rawText = rawText,
            fallbackTitle = safeTitle,
            focusLevel = focusLevel,
            conversationId = conversationId,
            userId = userId
        ) ?: return@withContext Result.failure(
            IllegalStateException("Could not parse structured flashcards from the AI response. Please tap Retry.")
        )

        val savedDeck = saveDeck(userId, parsedDeck)
        Result.success(savedDeck)
    }

    private fun parseFlashcardDeckJson(
        rawText: String,
        fallbackTitle: String,
        focusLevel: String,
        conversationId: Long?,
        userId: Long
    ): FlashcardDeck? {
        var cleaned = rawText.trim()
        if (cleaned.startsWith("```json", ignoreCase = true)) {
            cleaned = cleaned.removePrefix("```json").removePrefix("```JSON").trim()
        } else if (cleaned.startsWith("```")) {
            cleaned = cleaned.removePrefix("```").trim()
        }
        if (cleaned.endsWith("```")) {
            cleaned = cleaned.removeSuffix("```").trim()
        }

        val jsonStart = cleaned.indexOf('{')
        val jsonEnd = cleaned.lastIndexOf('}')
        val candidateJson = if (jsonStart >= 0 && jsonEnd > jsonStart) {
            cleaned.substring(jsonStart, jsonEnd + 1)
        } else {
            cleaned
        }

        // Primary parse via Moshi
        try {
            val payload = payloadAdapter.fromJson(candidateJson)
            if (payload != null && payload.cards.isNotEmpty()) {
                val normalizedCards = payload.cards
                    .filter { it.front.isNotBlank() && it.back.isNotBlank() }
                    .mapIndexed { idx, card ->
                        card.copy(
                            id = idx + 1,
                            front = card.front.trim(),
                            back = card.back.trim(),
                            hint = card.hint.trim(),
                            concept = card.concept.trim().ifBlank { "Concept ${idx + 1}" },
                            difficulty = normalizeDifficulty(card.difficulty),
                            mastery = FlashcardMastery.NEW.name
                        )
                    }
                if (normalizedCards.isNotEmpty()) {
                    return FlashcardDeck(
                        userId = userId,
                        conversationId = conversationId,
                        title = payload.title.trim().ifBlank { "Flashcards: $fallbackTitle" },
                        summary = payload.summary.trim().ifBlank { "Key concepts extracted from $fallbackTitle." },
                        focusLevel = focusLevel,
                        cards = normalizedCards
                    )
                }
            }
        } catch (_: Exception) {
            // Fall through to resilient org.json extraction
        }

        // Secondary resilient parse via JSONObject
        try {
            val jsonObj = JSONObject(candidateJson)
            val title = jsonObj.optString("title", "Flashcards: $fallbackTitle").trim()
                .ifBlank { "Flashcards: $fallbackTitle" }
            val summary = jsonObj.optString("summary", "Key concepts extracted from $fallbackTitle.").trim()
            val cardsArray = jsonObj.optJSONArray("cards") ?: JSONArray()
            val cards = mutableListOf<FlashcardItem>()

            for (i in 0 until cardsArray.length()) {
                val itemObj = cardsArray.optJSONObject(i) ?: continue
                val front = itemObj.optString("front", "").trim()
                val back = itemObj.optString("back", "").trim()
                if (front.isBlank() || back.isBlank()) continue

                cards.add(
                    FlashcardItem(
                        id = cards.size + 1,
                        front = front,
                        back = back,
                        hint = itemObj.optString("hint", "").trim(),
                        concept = itemObj.optString("concept", "Concept ${cards.size + 1}").trim()
                            .ifBlank { "Concept ${cards.size + 1}" },
                        difficulty = normalizeDifficulty(itemObj.optString("difficulty", "Medium")),
                        mastery = FlashcardMastery.NEW.name
                    )
                )
            }

            if (cards.isNotEmpty()) {
                return FlashcardDeck(
                    userId = userId,
                    conversationId = conversationId,
                    title = title,
                    summary = summary.ifBlank { "Key concepts extracted from $fallbackTitle." },
                    focusLevel = focusLevel,
                    cards = cards
                )
            }
        } catch (_: Exception) {
            return null
        }

        return null
    }

    private fun normalizeDifficulty(raw: String): String {
        return when (raw.trim().lowercase()) {
            "easy", "beginner", "basic" -> "Easy"
            "hard", "advanced", "mastery" -> "Hard"
            else -> "Medium"
        }
    }

    private fun FlashcardDeckEntity.toFlashcardDeck(): FlashcardDeck {
        val parsedCards = try {
            cardListAdapter.fromJson(cardsJson) ?: emptyList()
        } catch (_: Exception) {
            emptyList()
        }
        return FlashcardDeck(
            localId = id,
            userId = userId,
            conversationId = conversationId,
            title = title,
            summary = summary,
            focusLevel = focusLevel,
            cards = parsedCards,
            masteredCount = parsedCards.count { it.masteryState == FlashcardMastery.MASTERED },
            totalCards = parsedCards.size,
            studySessionsCount = studySessionsCount,
            createdAt = createdAt,
            lastStudiedAt = lastStudiedAt
        )
    }
}
