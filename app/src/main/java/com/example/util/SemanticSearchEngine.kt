package com.example.util

import com.example.data.local.entity.ChatMessageEntity
import com.example.ui.screens.files.AnalyzedFile
import kotlin.math.sqrt

data class SemanticSearchResult(
    val id: String,
    val title: String,
    val snippet: String,
    val fullContent: String,
    val sourceType: String, // "CHAT_HISTORY" or "ANALYZED_FILE"
    val fileType: String = "",
    val similarityPercent: Int,
    val timestamp: Long = System.currentTimeMillis()
)

object SemanticSearchEngine {
    private const val VECTOR_DIM = 384

    fun embed(text: String): FloatArray {
        val clean = text.lowercase().trim()
        val words = Regex("\\b[a-z0-9_]{2,}\\b").findAll(clean).map { it.value }.toList()
        val vector = FloatArray(VECTOR_DIM)
        if (words.isEmpty()) return vector

        for ((i, word) in words.withIndex()) {
            val posWeight = 1.0f + (1.0f / (i + 1))
            val h1 = Math.floorMod(word.hashCode(), VECTOR_DIM)
            val h2 = Math.floorMod((word + "_2").hashCode(), VECTOR_DIM)
            val h3 = Math.floorMod(word.take(3).hashCode(), VECTOR_DIM)

            vector[h1] += 1.5f * posWeight
            vector[h2] += 0.8f * posWeight
            vector[h3] += 0.5f * posWeight

            if (i > 0) {
                val bigram = "${words[i - 1]}_$word"
                val bgHash = Math.floorMod(bigram.hashCode(), VECTOR_DIM)
                vector[bgHash] += 2.0f
            }
        }

        // L2 Normalize
        var sumSq = 0.0f
        for (v in vector) sumSq += v * v
        val norm = sqrt(sumSq)
        if (norm > 0.0f) {
            for (i in vector.indices) {
                vector[i] /= norm
            }
        }
        return vector
    }

    fun cosineSimilarity(v1: FloatArray, v2: FloatArray): Float {
        if (v1.size != v2.size) return 0.0f
        var dot = 0.0f
        var n1 = 0.0f
        var n2 = 0.0f
        for (i in v1.indices) {
            dot += v1[i] * v2[i]
            n1 += v1[i] * v1[i]
            n2 += v2[i] * v2[i]
        }
        val denom = sqrt(n1) * sqrt(n2)
        if (denom == 0.0f) return 0.0f
        return (dot / denom).coerceIn(0.0f, 1.0f)
    }

    fun search(
        query: String,
        messages: List<ChatMessageEntity>,
        files: List<AnalyzedFile>,
        filterSource: String = "ALL", // "ALL", "CHAT", "FILES"
        limit: Int = 15
    ): List<SemanticSearchResult> {
        val trimmed = query.trim()
        if (trimmed.isBlank()) return emptyList()

        val qVec = embed(trimmed)
        val queryKeywords = Regex("\\b[a-zA-Z0-9_]{3,}\\b").findAll(trimmed.lowercase()).map { it.value }.toSet()
        val candidates = mutableListOf<Pair<Float, SemanticSearchResult>>()

        // Search Chat Messages
        if (filterSource == "ALL" || filterSource == "CHAT") {
            for (msg in messages) {
                if (msg.content.isBlank()) continue
                val msgVec = embed(msg.content)
                val sim = cosineSimilarity(qVec, msgVec)
                if (sim >= 0.15f) {
                    val snippet = extractSnippet(msg.content, queryKeywords)
                    val result = SemanticSearchResult(
                        id = "msg_${msg.id}",
                        title = if (msg.role == "user") "Your Question" else "AI Answer",
                        snippet = snippet,
                        fullContent = msg.content,
                        sourceType = "CHAT_HISTORY",
                        similarityPercent = (sim * 100).toInt(),
                        timestamp = msg.timestamp
                    )
                    candidates.add(sim to result)
                }
            }
        }

        // Search Analyzed Files
        if (filterSource == "ALL" || filterSource == "FILES") {
            for (file in files) {
                val fullText = "${file.name} ${file.type} ${file.extractedSummary}"
                val fileVec = embed(fullText)
                val sim = cosineSimilarity(qVec, fileVec)
                if (sim >= 0.15f) {
                    val snippet = extractSnippet(file.extractedSummary, queryKeywords)
                    val result = SemanticSearchResult(
                        id = "file_${file.name.hashCode()}",
                        title = file.name,
                        snippet = snippet,
                        fullContent = file.extractedSummary,
                        sourceType = "ANALYZED_FILE",
                        fileType = file.type,
                        similarityPercent = (sim * 100).toInt(),
                        timestamp = System.currentTimeMillis()
                    )
                    candidates.add(sim to result)
                }
            }
        }

        candidates.sortByDescending { it.first }
        return candidates.take(limit).map { it.second }
    }

    private fun extractSnippet(content: String, keywords: Set<String>, maxChars: Int = 180): String {
        val sentences = content.split(Regex("(?<=[.!?\\n])\\s+"))
        var bestSentence = sentences.firstOrNull() ?: content
        var maxHits = -1

        for (sent in sentences) {
            val lower = sent.lowercase()
            val hits = keywords.count { it in lower }
            if (hits > maxHits) {
                maxHits = hits
                bestSentence = sent
            }
        }

        val clean = bestSentence.trim().replace("\n", " ")
        return if (clean.length > maxChars) clean.take(maxChars) + "..." else clean
    }
}
