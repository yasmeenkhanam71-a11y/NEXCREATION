package com.example.nexarvis.core

/**
 * Pure Kotlin shared domain contracts for NEXARVIS Core.
 * Zero Android SDK imports so this package can be extracted directly into a KMP shared module
 * for both Android and Windows Desktop companions.
 */

enum class NexarvisTaskStatus {
    QUEUED,
    PLANNING,
    AWAITING_APPROVAL,
    RUNNING,
    COMPLETED,
    FAILED,
    CANCELLED
}

enum class NexarvisPermissionLevel {
    AUTO_APPROVED,
    REQUIRES_APPROVAL
}

enum class NexarvisCapabilityDomain(val displayName: String, val route: String) {
    CORE("Command Core", "nexarvis"),
    PRISM("PRISM Markets", "nexora_prism"),
    TOOLS("TOOLS Offline Suite", "nexora_tools"),
    SOLUTIONS("SOLUTIONS Projects", "nexora_solutions"),
    LABS("LABS Research", "nexora_labs"),
    ACADEMY("ACADEMY Library", "nexora_academy"),
    AI_CHAT("AI Chat", "chat"),
    FLASHCARDS("Flashcards Studio", "flashcards"),
    FILES("File Intelligence", "file_analysis"),
    APP_CONTROL("Application Control", "device_control"),
    SYSTEM_STATUS("System Status", "nexarvis")
}

enum class NexarvisMemoryCategory(val displayName: String, val description: String) {
    PREFERENCES("Preferences", "Voice settings, response style, units, and UI preferences"),
    PROJECT_CONTEXT("Project Context", "Active engineering briefs, architecture goals, and milestones"),
    APPROVED_KNOWLEDGE("Approved Knowledge", "Explicitly approved facts, formulas, and study notes"),
    SAVED_REFERENCES("Saved References", "Pinned textbooks, research reports, and market symbols"),
    WORKFLOW_CONTEXT("Workflow Context", "Reusable parameters for multi-step automations"),
    RECENT_ACTIVITY("Recent Activity", "Short-horizon operational context from recent tool runs")
}

enum class NexarvisParamType {
    STRING,
    NUMBER,
    BOOLEAN,
    ENUM
}

data class NexarvisToolParameter(
    val name: String,
    val type: NexarvisParamType,
    val required: Boolean = true,
    val description: String = "",
    val allowedValues: Set<String> = emptySet(),
    val maxLength: Int = 500
)

data class NexarvisToolSpec(
    val toolId: String,
    val displayName: String,
    val description: String,
    val capability: NexarvisCapabilityDomain,
    val inputSchema: List<NexarvisToolParameter>,
    val outputSchema: String,
    val permissionLevel: NexarvisPermissionLevel = NexarvisPermissionLevel.AUTO_APPROVED,
    val approvalReason: String? = null,
    val timeoutMs: Long = 10_000L
)

data class NexarvisToolResult(
    val success: Boolean,
    val toolId: String,
    val summary: String,
    val data: Map<String, String> = emptyMap(),
    val source: String = "NEXARVIS Core",
    val error: String? = null,
    val navigateToRoute: String? = null
)

data class NexarvisTaskStep(
    val stepId: String,
    val index: Int,
    val toolId: String,
    val title: String,
    val arguments: Map<String, String>,
    val status: NexarvisTaskStatus = NexarvisTaskStatus.QUEUED,
    val permissionLevel: NexarvisPermissionLevel = NexarvisPermissionLevel.AUTO_APPROVED,
    val approvalReason: String? = null,
    val resultSummary: String? = null,
    val error: String? = null,
    val timestampMs: Long = System.currentTimeMillis()
)

data class NexarvisTask(
    val taskId: String,
    val request: String,
    val planSummary: String,
    val steps: List<NexarvisTaskStep>,
    val currentStepIndex: Int = 0,
    val status: NexarvisTaskStatus = NexarvisTaskStatus.QUEUED,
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

data class NexarvisApprovalRequest(
    val taskId: String,
    val stepId: String,
    val toolId: String,
    val toolDisplayName: String,
    val actionSummary: String,
    val arguments: Map<String, String>,
    val reason: String
)

data class NexarvisMemoryRecord(
    val id: String,
    val category: NexarvisMemoryCategory,
    val title: String,
    val content: String,
    val usedByTools: List<String> = emptyList(),
    val enabled: Boolean = true,
    val updatedAt: Long = System.currentTimeMillis(),
    val syncVersion: Long = 1L,
    val deviceOrigin: String = "android"
)

data class NexarvisWorkflowStepSpec(
    val order: Int,
    val toolId: String,
    val title: String,
    val arguments: Map<String, String>,
    val requiresApproval: Boolean = false
)

data class NexarvisWorkflowSpec(
    val workflowId: String,
    val name: String,
    val description: String,
    val triggerLabel: String,
    val steps: List<NexarvisWorkflowStepSpec>,
    val requiresApproval: Boolean = false,
    val lastRunStatus: String = "NEVER_RUN",
    val lastRunAt: Long = 0L,
    val runCount: Int = 0
)

data class NexarvisActivityItemModel(
    val id: Long,
    val timestampMs: Long,
    val actionType: String,
    val toolId: String,
    val summary: String,
    val status: String,
    val deviceOrigin: String = "android"
)

data class NexarvisSyncResolution<T>(
    val winner: T,
    val conflictDetected: Boolean,
    val resolutionNote: String
)

/**
 * Conflict-safe synchronization resolver.
 * Never silently overwrites newer synchronized state with stale device data.
 */
object NexarvisSyncConflictPolicy {
    fun resolveMemoryConflict(
        local: NexarvisMemoryRecord,
        remote: NexarvisMemoryRecord
    ): NexarvisSyncResolution<NexarvisMemoryRecord> {
        if (local.syncVersion == remote.syncVersion && local.content == remote.content && local.title == remote.title) {
            return NexarvisSyncResolution(local, conflictDetected = false, resolutionNote = "In sync")
        }
        return when {
            remote.syncVersion > local.syncVersion -> NexarvisSyncResolution(
                winner = remote,
                conflictDetected = local.updatedAt > remote.updatedAt,
                resolutionNote = "Preserved newer synchronized revision v${remote.syncVersion} over local v${local.syncVersion}"
            )
            local.syncVersion > remote.syncVersion -> NexarvisSyncResolution(
                winner = local,
                conflictDetected = remote.updatedAt > local.updatedAt,
                resolutionNote = "Kept higher local revision v${local.syncVersion} over remote v${remote.syncVersion}"
            )
            remote.updatedAt >= local.updatedAt -> NexarvisSyncResolution(
                winner = remote,
                conflictDetected = true,
                resolutionNote = "Timestamp tie-break selected newer remote memory update"
            )
            else -> NexarvisSyncResolution(
                winner = local,
                conflictDetected = true,
                resolutionNote = "Timestamp tie-break selected newer local memory update"
            )
        }
    }
}
