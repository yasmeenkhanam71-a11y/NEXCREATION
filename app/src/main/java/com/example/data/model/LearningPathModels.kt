package com.example.data.model

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class LearningTask(
    @Json(name = "id") val id: String,
    @Json(name = "title") val title: String,
    @Json(name = "description") val description: String,
    @Json(name = "estimatedMinutes") val estimatedMinutes: Int = 15,
    @Json(name = "isCompleted") val isCompleted: Boolean = false,
    @Json(name = "actionType") val actionType: String = "READ", // "READ", "SOLVE", "PRACTICE", "QUIZ", "CODE"
    @Json(name = "keyConcepts") val keyConcepts: List<String> = emptyList()
)

@JsonClass(generateAdapter = true)
data class LearningMilestone(
    @Json(name = "id") val id: String,
    @Json(name = "order") val order: Int,
    @Json(name = "title") val title: String,
    @Json(name = "description") val description: String,
    @Json(name = "tasks") val tasks: List<LearningTask>,
    @Json(name = "isUnlocked") val isUnlocked: Boolean = false,
    @Json(name = "isCompleted") val isCompleted: Boolean = false,
    @Json(name = "milestoneQuizConcept") val milestoneQuizConcept: String? = null
)

@JsonClass(generateAdapter = true)
data class LearningPath(
    val localId: Long = 0,
    val userId: Long = 1,
    val subject: String,
    val topic: String,
    val targetLevel: String,
    val summary: String,
    val milestones: List<LearningMilestone>,
    val totalMilestones: Int = milestones.size,
    val completedMilestones: Int = milestones.count { it.isCompleted },
    val totalTasks: Int = milestones.sumOf { it.tasks.size },
    val completedTasks: Int = milestones.sumOf { m -> m.tasks.count { it.isCompleted } },
    val progressPercentage: Int = if (milestones.sumOf { it.tasks.size } > 0) {
        (milestones.sumOf { m -> m.tasks.count { it.isCompleted } } * 100) / milestones.sumOf { it.tasks.size }
    } else 0,
    val isCompleted: Boolean = milestones.isNotEmpty() && milestones.all { it.isCompleted },
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@JsonClass(generateAdapter = true)
data class LearningPathPayload(
    @Json(name = "topic") val topic: String? = null,
    @Json(name = "subject") val subject: String? = null,
    @Json(name = "targetLevel") val targetLevel: String? = null,
    @Json(name = "summary") val summary: String? = null,
    @Json(name = "milestones") val milestones: List<LearningMilestone>? = null
)
