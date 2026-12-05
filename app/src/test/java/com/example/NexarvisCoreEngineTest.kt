package com.example

import com.example.nexarvis.core.NexarvisCapabilityDomain
import com.example.nexarvis.core.NexarvisIntelligenceOrchestrator
import com.example.nexarvis.core.NexarvisMemoryCategory
import com.example.nexarvis.core.NexarvisMemoryRecord
import com.example.nexarvis.core.NexarvisParamType
import com.example.nexarvis.core.NexarvisPermissionLevel
import com.example.nexarvis.core.NexarvisSyncConflictPolicy
import com.example.nexarvis.core.NexarvisTaskStatus
import com.example.nexarvis.core.NexarvisToolParameter
import com.example.nexarvis.core.NexarvisToolRegistry
import com.example.nexarvis.core.NexarvisToolResult
import com.example.nexarvis.core.NexarvisToolSpec
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class NexarvisCoreEngineTest {

    private fun createTestRegistry(onExec: (String) -> Unit = {}): NexarvisToolRegistry {
        val registry = NexarvisToolRegistry()
        registry.register(
            NexarvisToolSpec(
                toolId = "tools.calculate",
                displayName = "Calculator",
                description = "Evaluate math",
                capability = NexarvisCapabilityDomain.TOOLS,
                inputSchema = listOf(NexarvisToolParameter("expression", NexarvisParamType.STRING, required = true)),
                outputSchema = "result"
            )
        ) { args ->
            onExec("tools.calculate")
            NexarvisToolResult(true, "tools.calculate", "Computed ${args["expression"]} = 96")
        }

        registry.register(
            NexarvisToolSpec(
                toolId = "core.open_screen",
                displayName = "Open Screen",
                description = "Navigate to screen",
                capability = NexarvisCapabilityDomain.CORE,
                inputSchema = listOf(
                    NexarvisToolParameter("route", NexarvisParamType.STRING, required = true),
                    NexarvisToolParameter("label", NexarvisParamType.STRING, required = false)
                ),
                outputSchema = "route"
            )
        ) { args ->
            onExec("core.open_screen")
            NexarvisToolResult(true, "core.open_screen", "Opened ${args["label"]}", navigateToRoute = args["route"])
        }

        registry.register(
            NexarvisToolSpec(
                toolId = "prism.create_alert",
                displayName = "Create Price Alert",
                description = "Save price alert",
                capability = NexarvisCapabilityDomain.PRISM,
                inputSchema = listOf(
                    NexarvisToolParameter("symbol", NexarvisParamType.STRING, required = true),
                    NexarvisToolParameter("targetPrice", NexarvisParamType.NUMBER, required = true)
                ),
                outputSchema = "symbol, targetPrice",
                permissionLevel = NexarvisPermissionLevel.REQUIRES_APPROVAL,
                approvalReason = "Financial alert requires operator approval."
            )
        ) { args ->
            onExec("prism.create_alert")
            NexarvisToolResult(true, "prism.create_alert", "Alert set for ${args["symbol"]} at ${args["targetPrice"]}")
        }

        registry.register(
            NexarvisToolSpec(
                toolId = "academy.search_books",
                displayName = "Search Academy",
                description = "Search textbooks",
                capability = NexarvisCapabilityDomain.ACADEMY,
                inputSchema = listOf(NexarvisToolParameter("query", NexarvisParamType.STRING, required = true)),
                outputSchema = "titles"
            )
        ) { args ->
            onExec("academy.search_books")
            NexarvisToolResult(true, "academy.search_books", "Found Calculus books for ${args["query"]}")
        }

        registry.register(
            NexarvisToolSpec(
                toolId = "academy.create_flashcards",
                displayName = "Create Flashcards",
                description = "Open Flashcards Studio",
                capability = NexarvisCapabilityDomain.FLASHCARDS,
                inputSchema = listOf(NexarvisToolParameter("topic", NexarvisParamType.STRING, required = true)),
                outputSchema = "topic"
            )
        ) { args ->
            onExec("academy.create_flashcards")
            NexarvisToolResult(true, "academy.create_flashcards", "Flashcards ready for ${args["topic"]}", navigateToRoute = "flashcards")
        }

        return registry
    }

    @Test
    fun registryBlocksUnregisteredToolsAndUnsafeShellPayloads() = runBlocking {
        val registry = createTestRegistry()

        val unknown = registry.invoke("os.exec_shell", mapOf("cmd" to "ls"), isApproved = true)
        assertFalse(unknown.success)
        assertEquals("Tool not registered", unknown.error)

        val shellInjection = registry.validateArguments("tools.calculate", mapOf("expression" to "2+2; rm -rf /"))
        assertFalse(shellInjection.valid)

        val invalidNumber = registry.validateArguments("prism.create_alert", mapOf("symbol" to "BTC", "targetPrice" to "not_a_number"))
        assertFalse(invalidNumber.valid)

        val missingReq = registry.validateArguments("tools.calculate", emptyMap())
        assertFalse(missingReq.valid)
    }

    @Test
    fun orchestratorPlansAndExecutesMultiStepRequestsInOrder() = runBlocking {
        val executedOrder = mutableListOf<String>()
        val registry = createTestRegistry { executedOrder += it }
        val orchestrator = NexarvisIntelligenceOrchestrator(registry)

        val task = orchestrator.planCommand("Calculate 12 * 8 and open prism")
        assertEquals(2, task.steps.size)
        assertEquals("tools.calculate", task.steps[0].toolId)
        assertEquals("core.open_screen", task.steps[1].toolId)

        val completed = orchestrator.executeTask(task)
        assertEquals(NexarvisTaskStatus.COMPLETED, completed.status)
        assertEquals(listOf("tools.calculate", "core.open_screen"), executedOrder)
        assertEquals("nexora_prism", completed.navigateToRoute)
        assertTrue(completed.resultSummary.contains("96"))
    }

    @Test
    fun orchestratorEnforcesApprovalGateBeforeConsequentialToolAndResumesOnApproval() = runBlocking {
        val executedOrder = mutableListOf<String>()
        val registry = createTestRegistry { executedOrder += it }
        val orchestrator = NexarvisIntelligenceOrchestrator(registry)

        val task = orchestrator.planCommand("Set PRISM price alert BTC 125000")
        assertTrue(task.approvalRequired)

        // First run MUST pause at AWAITING_APPROVAL without executing the tool
        val paused = orchestrator.executeTask(task)
        assertEquals(NexarvisTaskStatus.AWAITING_APPROVAL, paused.status)
        assertTrue("Consequential tool must not run before approval", executedOrder.isEmpty())

        val approvalReq = orchestrator.buildApprovalRequest(paused)
        assertNotNull(approvalReq)
        assertEquals("prism.create_alert", approvalReq!!.toolId)

        // After explicit approval, execution completes and verifies result
        val resumed = orchestrator.executeTask(paused.copy(approved = true))
        assertEquals(NexarvisTaskStatus.COMPLETED, resumed.status)
        assertEquals(listOf("prism.create_alert"), executedOrder)
        assertTrue(resumed.resultSummary.contains("BTC"))
    }

    @Test
    fun idempotencyKeyPreventsDuplicateExecutionAndCancelStopsPendingSteps() = runBlocking {
        var runCount = 0
        val registry = createTestRegistry { runCount++ }
        val orchestrator = NexarvisIntelligenceOrchestrator(registry)

        val task = orchestrator.planCommand("Search academy books for Calculus", idempotencyKey = "idem-123")
        val first = orchestrator.executeTask(task)
        val second = orchestrator.executeTask(task)
        assertEquals(NexarvisTaskStatus.COMPLETED, first.status)
        assertEquals(first.taskId, second.taskId)
        assertEquals("Idempotency key must prevent double execution", 1, runCount)

        val pending = orchestrator.planCommand("Set PRISM price alert ETH 5000")
        val paused = orchestrator.executeTask(pending)
        val cancelled = orchestrator.cancelTask(paused)
        assertEquals(NexarvisTaskStatus.CANCELLED, cancelled.status)
        assertTrue(cancelled.steps.all { it.status == NexarvisTaskStatus.CANCELLED })
    }

    @Test
    fun syncConflictPolicyNeverSilentlyOverwritesNewerRevisionWithStaleLocalData() {
        val staleLocal = NexarvisMemoryRecord(
            id = "mem_1",
            category = NexarvisMemoryCategory.PROJECT_CONTEXT,
            title = "NEXARVIS Architecture",
            content = "Old draft",
            updatedAt = 2000L,
            syncVersion = 2L,
            deviceOrigin = "android"
        )
        val newerRemote = NexarvisMemoryRecord(
            id = "mem_1",
            category = NexarvisMemoryCategory.PROJECT_CONTEXT,
            title = "NEXARVIS Architecture",
            content = "Updated on desktop",
            updatedAt = 1900L,
            syncVersion = 5L,
            deviceOrigin = "windows"
        )

        val resolution = NexarvisSyncConflictPolicy.resolveMemoryConflict(staleLocal, newerRemote)
        assertEquals(newerRemote.content, resolution.winner.content)
        assertEquals(5L, resolution.winner.syncVersion)
        assertTrue(resolution.conflictDetected)
    }
}
