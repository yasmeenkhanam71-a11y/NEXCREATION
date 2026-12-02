package com.example.data.model

import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class QuizQuestion(
    val id: Int = 1,
    val question: String = "",
    val options: List<String> = emptyList(),
    val correctIndex: Int = 0,
    val explanation: String = "",
    val concept: String = "",
    val difficulty: String = "Medium" // Easy, Medium, Hard, Mastery
)

@JsonClass(generateAdapter = true)
data class QuizPayload(
    val title: String = "Knowledge Check",
    val summary: String = "",
    val questions: List<QuizQuestion> = emptyList()
)

data class GeneratedQuiz(
    val localId: Long = 0L,
    val conversationId: Long? = null,
    val title: String,
    val summary: String,
    val questions: List<QuizQuestion>,
    val createdAt: Long = System.currentTimeMillis(),
    val bestScore: Int = 0,
    val totalQuestions: Int = questions.size,
    val attemptCount: Int = 0
)

data class QuizEvaluation(
    val score: Int,
    val total: Int,
    val percentage: Int,
    val correctQuestionIds: Set<Int>,
    val userAnswers: Map<Int, Int>, // question index or ID -> selected option index
    val timeSpentSeconds: Int,
    val feedback: String,
    val completedAt: Long = System.currentTimeMillis()
)
