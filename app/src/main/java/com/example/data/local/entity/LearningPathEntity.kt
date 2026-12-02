package com.example.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "learning_paths",
    indices = [
        Index(value = ["userId"]),
        Index(value = ["subject"]),
        Index(value = ["updatedAt"])
    ]
)
data class LearningPathEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: Long,
    val subject: String,
    val topic: String,
    val targetLevel: String,
    val summary: String,
    val totalMilestones: Int,
    val completedMilestones: Int,
    val totalTasks: Int,
    val completedTasks: Int,
    val progressPercentage: Int, // 0 - 100
    val isCompleted: Boolean,
    val milestonesJson: String, // JSON array of LearningMilestone
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)
