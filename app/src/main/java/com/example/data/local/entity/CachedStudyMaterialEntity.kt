package com.example.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "cached_study_materials",
    indices = [
        Index(value = ["userId"]),
        Index(value = ["subject"]),
        Index(value = ["materialType"]),
        Index(value = ["timestamp"])
    ]
)
data class CachedStudyMaterialEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: Long,
    val conversationId: Long? = null,
    val title: String,
    val subject: String,
    val topic: String,
    val materialType: String, // "TUTOR_RESPONSE", "STEP_BY_STEP_DERIVATION", "SUMMARY_SHEET", "FORMULA_CHEAT_SHEET", "PRACTICE_SET"
    val contentMarkdown: String,
    val sourcePrompt: String,
    val isFavorite: Boolean = false,
    val tagsJson: String = "[]",
    val timestamp: Long = System.currentTimeMillis()
)
