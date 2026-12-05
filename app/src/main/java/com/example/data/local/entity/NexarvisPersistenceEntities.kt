package com.example.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "nexarvis_memories")
data class NexarvisMemoryEntity(
    @PrimaryKey val id: String,
    val category: String,
    val title: String,
    val content: String,
    val usedByToolsCsv: String = "",
    val enabled: Boolean = true,
    val updatedAt: Long = System.currentTimeMillis(),
    val syncVersion: Long = 1L,
    val deviceOrigin: String = "android"
)

@Entity(tableName = "nexarvis_tasks")
data class NexarvisTaskEntity(
    @PrimaryKey val taskId: String,
    val request: String,
    val planSummary: String,
    val status: String,
    val currentStepIndex: Int = 0,
    val stepsSummary: String = "",
    val approvalRequired: Boolean = false,
    val approvalReason: String? = null,
    val approved: Boolean = false,
    val resultSummary: String = "",
    val error: String? = null,
    val navigateToRoute: String? = null,
    val idempotencyKey: String,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "nexarvis_workflows")
data class NexarvisWorkflowEntity(
    @PrimaryKey val workflowId: String,
    val name: String,
    val description: String,
    val triggerLabel: String,
    val stepsPayload: String,
    val requiresApproval: Boolean = false,
    val lastRunStatus: String = "NEVER_RUN",
    val lastRunAt: Long = 0L,
    val runCount: Int = 0
)

@Entity(tableName = "nexarvis_activity_log")
data class NexarvisActivityEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val timestampMs: Long = System.currentTimeMillis(),
    val actionType: String,
    val toolId: String,
    val summary: String,
    val status: String,
    val deviceOrigin: String = "android"
)
