package com.example.data.model

import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class CachedStudyMaterial(
    val localId: Long = 0,
    val userId: Long = 1,
    val conversationId: Long? = null,
    val title: String,
    val subject: String,
    val topic: String,
    val materialType: String, // "TUTOR_RESPONSE", "STEP_BY_STEP_DERIVATION", "SUMMARY_SHEET", "FORMULA_CHEAT_SHEET", "PRACTICE_SET"
    val contentMarkdown: String,
    val sourcePrompt: String,
    val isFavorite: Boolean = false,
    val tags: List<String> = emptyList(),
    val timestamp: Long = System.currentTimeMillis()
)
