package com.example.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "chat_quizzes",
    indices = [
        Index(value = ["userId"]),
        Index(value = ["userId", "createdAt"]),
        Index(value = ["conversationId"])
    ]
)
data class QuizEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: Long,
    val conversationId: Long? = null,
    val title: String,
    val summary: String,
    val questionsJson: String,
    val totalQuestions: Int = 5,
    val bestScore: Int = 0,
    val lastScore: Int? = null,
    val attemptCount: Int = 0,
    val createdAt: Long = System.currentTimeMillis()
)
