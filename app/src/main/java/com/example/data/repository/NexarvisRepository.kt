package com.example.data.repository

import com.example.data.local.dao.NexarvisDao
import com.example.data.local.entity.NexarvisActivityEntity
import com.example.data.local.entity.NexarvisMemoryEntity
import com.example.data.local.entity.NexarvisTaskEntity
import com.example.data.local.entity.NexarvisWorkflowEntity
import com.example.nexarvis.core.NexarvisActivityItemModel
import com.example.nexarvis.core.NexarvisMemoryCategory
import com.example.nexarvis.core.NexarvisMemoryRecord
import com.example.nexarvis.core.NexarvisTask
import com.example.nexarvis.core.NexarvisTaskStatus
import com.example.nexarvis.core.NexarvisWorkflowSpec
import com.example.nexarvis.core.NexarvisWorkflowStepSpec
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.UUID

class NexarvisRepository(
    private val dao: NexarvisDao
) {

    val memories: Flow<List<NexarvisMemoryRecord>> = dao.observeMemories().map { list ->
        list.map { it.toDomain() }
    }

    val tasks: Flow<List<NexarvisTaskEntity>> = dao.observeTasks()

    val workflows: Flow<List<NexarvisWorkflowSpec>> = dao.observeWorkflows().map { list ->
        list.map { it.toDomain() }
    }

    val activities: Flow<List<NexarvisActivityItemModel>> = dao.observeActivity().map { list ->
        list.map {
            NexarvisActivityItemModel(
                id = it.id,
                timestampMs = it.timestampMs,
                actionType = it.actionType,
                toolId = it.toolId,
                summary = it.summary,
                status = it.status,
                deviceOrigin = it.deviceOrigin
            )
        }
    }

    suspend fun ensureDefaultWorkflowTemplates() {
        if (dao.countWorkflows() > 0) return
        val defaults = listOf(
            NexarvisWorkflowSpec(
                workflowId = "wf_research_report",
                name = "Research & Report Pipeline",
                description = "Searches NEXORA Labs research papers on a topic and prepares a structured summary report.",
                triggerLabel = "Manual / Voice",
                steps = listOf(
                    NexarvisWorkflowStepSpec(1, "labs.search_research", "Search Labs research", mapOf("query" to "AI Architecture")),
                    NexarvisWorkflowStepSpec(2, "tools.create_report", "Prepare structured report", mapOf("topic" to "AI Architecture Research Brief"))
                ),
                requiresApproval = false
            ),
            NexarvisWorkflowSpec(
                workflowId = "wf_files_summary",
                name = "Project Files Summary",
                description = "Searches authorized workspace files and compiles a concise executive summary.",
                triggerLabel = "Manual / Voice",
                steps = listOf(
                    NexarvisWorkflowStepSpec(1, "nexora.file_search", "Search authorized project files", mapOf("query" to "project")),
                    NexarvisWorkflowStepSpec(2, "tools.text_summarize", "Summarize workspace findings", mapOf("text" to "Authorized workspace files scan summary"))
                ),
                requiresApproval = false
            ),
            NexarvisWorkflowSpec(
                workflowId = "wf_project_estimate_brief",
                name = "Scope Estimate & Solutions Brief",
                description = "Calculates an engineering effort estimate and creates a tracked NEXORA Solutions project brief.",
                triggerLabel = "Manual (Approval Required)",
                steps = listOf(
                    NexarvisWorkflowStepSpec(1, "solutions.estimate_scope", "Estimate engineering scope", mapOf("projectName" to "NEXARVIS Expansion")),
                    NexarvisWorkflowStepSpec(2, "solutions.create_project", "Create Solutions project brief", mapOf("title" to "NEXARVIS Expansion"), requiresApproval = true)
                ),
                requiresApproval = true
            ),
            NexarvisWorkflowSpec(
                workflowId = "wf_academy_flashcards",
                name = "Academy Study to Flashcards",
                description = "Looks up flagship Science & Mathematics textbooks and launches Flashcards Studio for active recall.",
                triggerLabel = "Manual / Study",
                steps = listOf(
                    NexarvisWorkflowStepSpec(1, "academy.search_books", "Lookup Academy Calculus & Physics", mapOf("query" to "Calculus")),
                    NexarvisWorkflowStepSpec(2, "academy.create_flashcards", "Generate study flashcards", mapOf("topic" to "Calculus, Volume 1"))
                ),
                requiresApproval = false
            ),
            NexarvisWorkflowSpec(
                workflowId = "wf_local_calculations",
                name = "Local Math & Unit Sequence",
                description = "Runs a deterministic offline calculation and unit conversion sequence with zero external calls.",
                triggerLabel = "Offline Utility",
                steps = listOf(
                    NexarvisWorkflowStepSpec(1, "tools.calculate", "Compute (128 * 24) + sqrt(144)", mapOf("expression" to "128 * 24 + sqrt(144)")),
                    NexarvisWorkflowStepSpec(2, "tools.convert_unit", "Convert 42 km to miles", mapOf("query" to "42 km to mi"))
                ),
                requiresApproval = false
            )
        )
        defaults.forEach { dao.upsertWorkflow(it.toEntity()) }
    }

    suspend fun getEnabledMemories(): List<NexarvisMemoryRecord> =
        dao.getEnabledMemoriesOnce().map { it.toDomain() }

    suspend fun saveMemory(
        category: NexarvisMemoryCategory,
        title: String,
        content: String,
        usedByTools: List<String> = listOf("core.plan", "nexora.ai_chat"),
        existingId: String? = null,
        existingVersion: Long = 0L
    ): NexarvisMemoryRecord {
        val record = NexarvisMemoryRecord(
            id = existingId ?: "mem_${UUID.randomUUID().toString().take(8)}",
            category = category,
            title = title.trim(),
            content = content.trim(),
            usedByTools = usedByTools,
            enabled = true,
            updatedAt = System.currentTimeMillis(),
            syncVersion = existingVersion + 1L,
            deviceOrigin = "android"
        )
        dao.upsertMemory(record.toEntity())
        recordActivity("MEMORY_SAVE", "memory.store", "Saved ${category.displayName} memory: ${record.title}", "COMPLETED")
        return record
    }

    suspend fun toggleMemoryEnabled(record: NexarvisMemoryRecord, enabled: Boolean) {
        dao.upsertMemory(record.copy(enabled = enabled, updatedAt = System.currentTimeMillis()).toEntity())
    }

    suspend fun deleteMemory(id: String) {
        dao.deleteMemoryById(id)
        recordActivity("MEMORY_DELETE", "memory.delete", "Deleted memory record $id", "COMPLETED")
    }

    suspend fun clearMemoryCategory(category: NexarvisMemoryCategory) {
        dao.clearCategory(category.name)
        recordActivity("MEMORY_CLEAR", "memory.clear", "Cleared category ${category.displayName}", "COMPLETED")
    }

    suspend fun persistTask(task: NexarvisTask) {
        val stepsSummary = task.steps.joinToString(" | ") { s ->
            "${s.index + 1}.${s.toolId}[${s.status.name}]:${s.title}"
        }
        dao.upsertTask(
            NexarvisTaskEntity(
                taskId = task.taskId,
                request = task.request,
                planSummary = task.planSummary,
                status = task.status.name,
                currentStepIndex = task.currentStepIndex,
                stepsSummary = stepsSummary,
                approvalRequired = task.approvalRequired,
                approvalReason = task.approvalReason,
                approved = task.approved,
                resultSummary = task.resultSummary,
                error = task.error,
                navigateToRoute = task.navigateToRoute,
                idempotencyKey = task.idempotencyKey,
                createdAt = task.createdAt,
                updatedAt = task.updatedAt
            )
        )
    }

    suspend fun saveWorkflow(workflow: NexarvisWorkflowSpec) {
        dao.upsertWorkflow(workflow.toEntity())
        recordActivity("WORKFLOW_SAVE", "automation.save", "Saved workflow '${workflow.name}'", "COMPLETED")
    }

    suspend fun updateWorkflowRunResult(workflow: NexarvisWorkflowSpec, status: String) {
        val updated = workflow.copy(
            lastRunStatus = status,
            lastRunAt = System.currentTimeMillis(),
            runCount = workflow.runCount + 1
        )
        dao.upsertWorkflow(updated.toEntity())
    }

    suspend fun deleteWorkflow(workflowId: String) {
        dao.deleteWorkflow(workflowId)
    }

    suspend fun recordActivity(
        actionType: String,
        toolId: String,
        summary: String,
        status: String
    ) {
        dao.insertActivity(
            NexarvisActivityEntity(
                timestampMs = System.currentTimeMillis(),
                actionType = actionType,
                toolId = toolId,
                summary = summary,
                status = status,
                deviceOrigin = "android"
            )
        )
    }

    suspend fun clearActivity() {
        dao.clearActivity()
    }

    private fun NexarvisMemoryEntity.toDomain(): NexarvisMemoryRecord {
        val cat = runCatching { NexarvisMemoryCategory.valueOf(category) }
            .getOrDefault(NexarvisMemoryCategory.APPROVED_KNOWLEDGE)
        return NexarvisMemoryRecord(
            id = id,
            category = cat,
            title = title,
            content = content,
            usedByTools = usedByToolsCsv.split(",").map { it.trim() }.filter { it.isNotBlank() },
            enabled = enabled,
            updatedAt = updatedAt,
            syncVersion = syncVersion,
            deviceOrigin = deviceOrigin
        )
    }

    private fun NexarvisMemoryRecord.toEntity(): NexarvisMemoryEntity = NexarvisMemoryEntity(
        id = id,
        category = category.name,
        title = title,
        content = content,
        usedByToolsCsv = usedByTools.joinToString(","),
        enabled = enabled,
        updatedAt = updatedAt,
        syncVersion = syncVersion,
        deviceOrigin = deviceOrigin
    )

    private fun NexarvisWorkflowSpec.toEntity(): NexarvisWorkflowEntity {
        // Lightweight deterministic delimiter encoding (no reflection needed)
        val encoded = steps.joinToString("\n") { step ->
            val argsStr = step.arguments.entries.joinToString("&") { (k, v) ->
                "${k.replace("=", "")}=${v.replace("\n", " ").replace("||", " ").replace("&", " ")}"
            }
            "${step.order}||${step.toolId}||${step.title.replace("||", " ")}||${step.requiresApproval}||$argsStr"
        }
        return NexarvisWorkflowEntity(
            workflowId = workflowId,
            name = name,
            description = description,
            triggerLabel = triggerLabel,
            stepsPayload = encoded,
            requiresApproval = requiresApproval,
            lastRunStatus = lastRunStatus,
            lastRunAt = lastRunAt,
            runCount = runCount
        )
    }

    private fun NexarvisWorkflowEntity.toDomain(): NexarvisWorkflowSpec {
        val parsedSteps = stepsPayload.lines().filter { it.isNotBlank() }.mapIndexed { idx, line ->
            val parts = line.split("||")
            val order = parts.getOrNull(0)?.toIntOrNull() ?: (idx + 1)
            val toolId = parts.getOrNull(1) ?: "core.system_status"
            val title = parts.getOrNull(2) ?: toolId
            val reqApproval = parts.getOrNull(3)?.toBooleanStrictOrNull() ?: false
            val rawArgs = parts.getOrNull(4).orEmpty()
            val args = rawArgs.split("&")
                .mapNotNull { kv ->
                    val eq = kv.indexOf('=')
                    if (eq > 0) kv.substring(0, eq) to kv.substring(eq + 1) else null
                }
                .toMap()
            NexarvisWorkflowStepSpec(order, toolId, title, args, reqApproval)
        }
        return NexarvisWorkflowSpec(
            workflowId = workflowId,
            name = name,
            description = description,
            triggerLabel = triggerLabel,
            steps = parsedSteps,
            requiresApproval = requiresApproval,
            lastRunStatus = lastRunStatus,
            lastRunAt = lastRunAt,
            runCount = runCount
        )
    }
}
