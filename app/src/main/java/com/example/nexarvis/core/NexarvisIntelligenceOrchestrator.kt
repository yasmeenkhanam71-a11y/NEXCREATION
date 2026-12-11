package com.example.nexarvis.core

import java.util.Locale
import java.util.UUID

/**
 * NEXARVIS Central Intelligence Orchestrator (Pure Kotlin).
 * Implements the full auditable command pipeline:
 * Input -> Intent Understanding -> Context Retrieval -> Multi-Step Planning
 * -> Permission Check -> Tool Execution -> Result Verification -> Verified Response.
 */
class NexarvisIntelligenceOrchestrator(
    private val toolRegistry: NexarvisToolRegistry
) {

    private val completedIdempotencyResults = mutableMapOf<String, NexarvisTask>()

    /**
     * Plans an ordered multi-step [NexarvisTask] from natural language input + optional active memories.
     * Supports single-step and compound multi-step commands joined by "and" / "then".
     */
    fun planCommand(
        rawInput: String,
        activeMemories: List<NexarvisMemoryRecord> = emptyList(),
        idempotencyKey: String = UUID.randomUUID().toString()
    ): NexarvisTask {
        val now = System.currentTimeMillis()
        val taskId = "task_${now}_${(1000..9999).random()}"
        val cleaned = rawInput.trim()

        // Split compound multi-step instructions cleanly without breaking math expressions or "and" inside book titles
        val clauses = splitCompoundClauses(cleaned)
        val steps = mutableListOf<NexarvisTaskStep>()

        clauses.forEachIndexed { idx, clause ->
            val mapped = mapClauseToToolStep(
                clause = clause,
                stepIndex = idx,
                taskId = taskId,
                memories = activeMemories
            )
            if (mapped != null) {
                steps += mapped
            }
        }

        val finalSteps = if (steps.isEmpty()) {
            listOf(
                NexarvisTaskStep(
                    stepId = "${taskId}_s0",
                    index = 0,
                    toolId = "nexora.ai_chat",
                    title = "Analyze directive with AI intelligence",
                    arguments = mapOf("prompt" to cleaned),
                    permissionLevel = toolRegistry.getSpec("nexora.ai_chat")?.permissionLevel
                        ?: NexarvisPermissionLevel.AUTO_APPROVED
                )
            )
        } else {
            steps
        }

        val approvalStep = finalSteps.firstOrNull { it.permissionLevel == NexarvisPermissionLevel.REQUIRES_APPROVAL }
        val planSummary = finalSteps.joinToString(" -> ") { it.title }

        return NexarvisTask(
            taskId = taskId,
            request = cleaned,
            planSummary = planSummary,
            steps = finalSteps,
            currentStepIndex = 0,
            status = NexarvisTaskStatus.PLANNING,
            approvalRequired = approvalStep != null,
            approvalReason = approvalStep?.approvalReason,
            approved = approvalStep == null,
            idempotencyKey = idempotencyKey,
            createdAt = now,
            updatedAt = now
        )
    }

    /**
     * Executes a planned [NexarvisTask].
     * - Pauses in [NexarvisTaskStatus.AWAITING_APPROVAL] before any consequential step unless [task.approved] is true.
     * - Prevents duplicate execution for identical idempotency keys.
     * - Verifies every tool returned `success == true` before marking [NexarvisTaskStatus.COMPLETED].
     */
    suspend fun executeTask(
        task: NexarvisTask,
        onTaskUpdated: (NexarvisTask) -> Unit = {}
    ): NexarvisTask {
        completedIdempotencyResults[task.idempotencyKey]?.let { existing ->
            return existing
        }

        if (task.status == NexarvisTaskStatus.CANCELLED) {
            return task
        }

        var current = task.copy(updatedAt = System.currentTimeMillis())

        // Enforce explicit approval gate BEFORE executing consequential steps
        val pendingApprovalIdx = current.steps.indexOfFirst {
            it.permissionLevel == NexarvisPermissionLevel.REQUIRES_APPROVAL &&
                it.status != NexarvisTaskStatus.COMPLETED &&
                !current.approved
        }
        if (pendingApprovalIdx >= 0) {
            val gateStep = current.steps[pendingApprovalIdx]
            val updatedSteps = current.steps.toMutableList()
            updatedSteps[pendingApprovalIdx] = gateStep.copy(status = NexarvisTaskStatus.AWAITING_APPROVAL)
            current = current.copy(
                steps = updatedSteps,
                currentStepIndex = pendingApprovalIdx,
                status = NexarvisTaskStatus.AWAITING_APPROVAL,
                approvalRequired = true,
                approvalReason = gateStep.approvalReason ?: "Consequential tool requires explicit operator approval.",
                resultSummary = "Awaiting approval for: ${gateStep.title}",
                updatedAt = System.currentTimeMillis()
            )
            onTaskUpdated(current)
            return current
        }

        current = current.copy(status = NexarvisTaskStatus.RUNNING, updatedAt = System.currentTimeMillis())
        onTaskUpdated(current)

        val mutableSteps = current.steps.toMutableList()
        val summaries = mutableListOf<String>()
        var navRoute: String? = null

        for (i in mutableSteps.indices) {
            val step = mutableSteps[i]
            if (step.status == NexarvisTaskStatus.COMPLETED) {
                step.resultSummary?.let { summaries += it }
                continue
            }

            mutableSteps[i] = step.copy(status = NexarvisTaskStatus.RUNNING, timestampMs = System.currentTimeMillis())
            current = current.copy(
                steps = mutableSteps.toList(),
                currentStepIndex = i,
                updatedAt = System.currentTimeMillis()
            )
            onTaskUpdated(current)

            val result = toolRegistry.invoke(
                toolId = step.toolId,
                arguments = step.arguments,
                isApproved = current.approved
            )

            if (!result.success) {
                mutableSteps[i] = step.copy(
                    status = NexarvisTaskStatus.FAILED,
                    error = result.error ?: result.summary,
                    resultSummary = result.summary,
                    timestampMs = System.currentTimeMillis()
                )
                current = current.copy(
                    steps = mutableSteps.toList(),
                    status = NexarvisTaskStatus.FAILED,
                    error = result.error ?: result.summary,
                    resultSummary = "Step ${i + 1} failed (${step.title}): ${result.summary}",
                    updatedAt = System.currentTimeMillis()
                )
                onTaskUpdated(current)
                return current
            }

            if (result.navigateToRoute != null) {
                navRoute = result.navigateToRoute
            }
            summaries += result.summary
            mutableSteps[i] = step.copy(
                status = NexarvisTaskStatus.COMPLETED,
                resultSummary = result.summary,
                timestampMs = System.currentTimeMillis()
            )
            current = current.copy(
                steps = mutableSteps.toList(),
                currentStepIndex = i,
                updatedAt = System.currentTimeMillis()
            )
            onTaskUpdated(current)
        }

        val verifiedSummary = summaries.joinToString("\n")
        current = current.copy(
            steps = mutableSteps.toList(),
            status = NexarvisTaskStatus.COMPLETED,
            resultSummary = verifiedSummary,
            navigateToRoute = navRoute,
            updatedAt = System.currentTimeMillis()
        )
        completedIdempotencyResults[current.idempotencyKey] = current
        onTaskUpdated(current)
        return current
    }

    fun cancelTask(task: NexarvisTask): NexarvisTask {
        val updatedSteps = task.steps.map { step ->
            if (step.status == NexarvisTaskStatus.QUEUED ||
                step.status == NexarvisTaskStatus.RUNNING ||
                step.status == NexarvisTaskStatus.AWAITING_APPROVAL
            ) {
                step.copy(status = NexarvisTaskStatus.CANCELLED)
            } else {
                step
            }
        }
        return task.copy(
            steps = updatedSteps,
            status = NexarvisTaskStatus.CANCELLED,
            resultSummary = "Task cancelled by operator.",
            updatedAt = System.currentTimeMillis()
        )
    }

    fun buildApprovalRequest(task: NexarvisTask): NexarvisApprovalRequest? {
        if (task.status != NexarvisTaskStatus.AWAITING_APPROVAL) return null
        val step = task.steps.firstOrNull { it.status == NexarvisTaskStatus.AWAITING_APPROVAL }
            ?: task.steps.getOrNull(task.currentStepIndex)
            ?: return null
        val spec = toolRegistry.getSpec(step.toolId)
        return NexarvisApprovalRequest(
            taskId = task.taskId,
            stepId = step.stepId,
            toolId = step.toolId,
            toolDisplayName = spec?.displayName ?: step.toolId,
            actionSummary = step.title,
            arguments = step.arguments,
            reason = step.approvalReason ?: spec?.approvalReason
                ?: "This action modifies external state or settings and requires your explicit approval."
        )
    }

    private fun splitCompoundClauses(input: String): List<String> {
        val lower = input.lowercase(Locale.US)
        val hasMultiVerb = listOf(" and then ", " then ", "; ").any { lower.contains(it) } ||
            Regex("\\s+and\\s+(open|create|calculate|search|summarize|generate|run|show|check|convert|estimate|set|turn|switch|toggle|mute|unmute|launch|go|start)\\b")
                .containsMatchIn(lower)
        if (!hasMultiVerb) return listOf(input)
        return input
            .split(Regex("\\s+(?:and\\s+then|then)\\s+|;\\s*|\\s+and\\s+(?=(?:open|create|calculate|search|summarize|generate|run|show|check|convert|estimate|set|turn|switch|toggle|mute|unmute|launch|go|start)\\b)", RegexOption.IGNORE_CASE))
            .map { it.trim() }
            .filter { it.isNotBlank() }
    }

    private fun mapClauseToToolStep(
        clause: String,
        stepIndex: Int,
        taskId: String,
        memories: List<NexarvisMemoryRecord>
    ): NexarvisTaskStep? {
        val normalized = com.example.service.NexarvisCommandParser.stripWakePhrase(clause).ifBlank { clause.trim() }
        val lower = normalized.lowercase(Locale.US)
        val stepId = "${taskId}_s$stepIndex"

        fun makeStep(toolId: String, title: String, args: Map<String, String>): NexarvisTaskStep {
            val spec = toolRegistry.getSpec(toolId)
            return NexarvisTaskStep(
                stepId = stepId,
                index = stepIndex,
                toolId = toolId,
                title = title,
                arguments = args,
                permissionLevel = spec?.permissionLevel ?: NexarvisPermissionLevel.AUTO_APPROVED,
                approvalReason = spec?.approvalReason
            )
        }

        fun makeTacticalStep(title: String): NexarvisTaskStep {
            val targetTool = if (toolRegistry.getSpec("core.tactical_command") != null) {
                "core.tactical_command"
            } else {
                "nexora.ai_chat"
            }
            val argKey = if (targetTool == "core.tactical_command") "command" else "prompt"
            return makeStep(targetTool, title, mapOf(argKey to normalized))
        }

        // 1. PRISM Market Intelligence Tools
        if (lower.contains("watchlist") || (lower.contains("prism") && lower.contains("watch"))) {
            return makeStep("prism.watchlist_summary", "Fetch PRISM watchlist summary", emptyMap())
        }
        if (lower.contains("portfolio") || (lower.contains("prism") && lower.contains("holding"))) {
            return makeStep("prism.portfolio_summary", "Fetch PRISM portfolio summary", emptyMap())
        }
        if (lower.contains("price alert") || (lower.contains("alert") && (lower.contains("btc") || lower.contains("eth") || lower.contains("sol") || lower.contains("prism")))) {
            val symbol = Regex("\\b(BTC|ETH|SOL|BNB|ADA|XRP|AAPL|NVDA|MSFT)\\b", RegexOption.IGNORE_CASE)
                .find(normalized)?.value?.uppercase(Locale.US) ?: "BTC"
            val price = Regex("(\\d+(?:\\.\\d+)?)").find(normalized)?.value ?: "100000"
            return makeStep(
                "prism.create_alert",
                "Configure PRISM price alert for $symbol",
                mapOf("symbol" to symbol, "targetPrice" to price)
            )
        }
        if (lower.contains("market") && (lower.contains("search") || lower.contains("check") || lower.contains("price") || lower.contains("prism"))) {
            val query = normalized.replace(Regex("(?i)(search|check|market|prism|price|for|of)"), "").trim().ifBlank { "BTC" }
            return makeStep("prism.market_search", "Search PRISM markets for $query", mapOf("query" to query))
        }

        // 2. ACADEMY Library, Chapter Lookup, Quizzes & Flashcards
        if (lower.contains("flashcard") || lower.contains("study card")) {
            val topic = normalized.replace(Regex("(?i)(create|generate|make|build|open|flashcards?|study\\s+cards?|from|about|for|on)"), "").trim()
                .ifBlank { memories.firstOrNull { it.category == NexarvisMemoryCategory.SAVED_REFERENCES }?.title ?: "Calculus & Physics" }
            return makeStep("academy.create_flashcards", "Create study flashcards for $topic", mapOf("topic" to topic))
        }
        if (lower.contains("academy") && (lower.contains("progress") || lower.contains("reading"))) {
            return makeStep("academy.reading_progress", "Check ACADEMY reading progress", emptyMap())
        }
        if ((lower.contains("academy") || lower.contains("book") || lower.contains("textbook")) &&
            (lower.contains("search") || lower.contains("find") || lower.contains("chapter") || lower.contains("physics") || lower.contains("math") || lower.contains("calculus") || lower.contains("chemistry") || lower.contains("biology") || lower.contains("astronomy"))
        ) {
            val query = normalized.replace(Regex("(?i)(search|find|lookup|look\\s+up|academy|books?|textbooks?|chapters?|for|in|about|on)"), "").trim()
                .ifBlank { "Calculus" }
            return makeStep("academy.search_books", "Search ACADEMY catalog for $query", mapOf("query" to query))
        }
        if (lower.contains("practice quiz") || (lower.contains("quiz") && (lower.contains("generate") || lower.contains("academy") || lower.contains("physics") || lower.contains("math") || lower.contains("biology") || lower.contains("chemistry")))) {
            val subject = normalized.replace(Regex("(?i)(generate|create|start|practice|quiz|academy|for|on|about)"), "").trim().ifBlank { "Mathematics" }
            return makeStep("academy.generate_practice_quiz", "Generate practice quiz on $subject", mapOf("subject" to subject))
        }

        // 3. SOLUTIONS Project Scoping & Briefs
        if ((lower.contains("estimate") && lower.contains("project")) || lower.contains("scope estimate")) {
            val project = normalized.replace(Regex("(?i)(calculate|estimate|project|scope|for|a|an)"), "").trim().ifBlank { "NEXORA Platform Module" }
            return makeStep("solutions.estimate_scope", "Estimate scope for $project", mapOf("projectName" to project))
        }
        if (lower.contains("create brief") || lower.contains("project brief") || lower.contains("create project")) {
            val title = normalized.replace(Regex("(?i)(create|new|generate|project|brief|solutions|for|called|named)"), "").trim().ifBlank { "NEXARVIS Initiative" }
            return makeStep("solutions.create_project", "Create SOLUTIONS brief: $title", mapOf("title" to title))
        }
        if (lower.contains("project status") || lower.contains("milestone")) {
            return makeStep("solutions.project_status", "Summarize SOLUTIONS project milestones", emptyMap())
        }

        // 4. LABS Research & Experiments
        if (lower.contains("research") || (lower.contains("labs") && (lower.contains("search") || lower.contains("experiment") || lower.contains("report")))) {
            val topic = normalized.replace(Regex("(?i)(research|search|labs|experiment|report|on|about|for)"), "").trim().ifBlank { "AI Systems" }
            return makeStep("labs.search_research", "Search LABS research on $topic", mapOf("query" to topic))
        }

        // 5. TOOLS Local Offline Utilities (Calculate, Convert, Summarize, Report, QR)
        if (lower.startsWith("calculate ") || lower.startsWith("compute ") || lower.startsWith("solve ") || lower.contains("evaluate ")) {
            val expr = normalized.replace(Regex("(?i)^(calculate|compute|solve|evaluate)\\s+"), "").trim()
            if (com.example.service.NexarvisCommandParser.evaluateMathExpression(expr) != null) {
                return makeStep("tools.calculate", "Calculate $expr", mapOf("expression" to expr))
            }
        }
        if (lower.startsWith("convert ") || Regex("\\d+\\s*(km|mi|kg|lb|c|f|m|ft)\\s+to\\s+").containsMatchIn(lower)) {
            return makeStep("tools.convert_unit", "Convert units: $normalized", mapOf("query" to normalized))
        }
        if (lower.contains("create report") || lower.contains("prepare a report") || lower.contains("generate report")) {
            val topic = normalized.replace(Regex("(?i)(create|prepare|generate|a|an|report|about|on|for)"), "").trim()
                .ifBlank { memories.firstOrNull { it.category == NexarvisMemoryCategory.PROJECT_CONTEXT }?.title ?: "Operations Summary" }
            return makeStep("tools.create_report", "Create structured report on $topic", mapOf("topic" to topic))
        }
        if (lower.startsWith("summarize ") || lower.contains("summarize ")) {
            val text = normalized.replace(Regex("(?i).*summarize\\s+"), "").trim().ifBlank { normalized }
            return makeStep("tools.text_summarize", "Summarize supplied text", mapOf("text" to text))
        }
        if (lower.contains("qr code") || lower.contains("generate qr")) {
            val payload = normalized.replace(Regex("(?i)(generate|create|make|a|qr|code|for)"), "").trim().ifBlank { "https://nexora.academy" }
            return makeStep("tools.generate_qr", "Generate QR payload", mapOf("content" to payload))
        }

        // 6. Files, System Status, Tasks
        if (lower.contains("search files") || lower.contains("project files") || lower.contains("file intelligence")) {
            val q = normalized.replace(Regex("(?i)(search|find|authorized|project|files|file\\s+intelligence|for)"), "").trim().ifBlank { "all" }
            return makeStep("nexora.file_search", "Search authorized files: $q", mapOf("query" to q))
        }
        if (lower.contains("system status") || lower.contains("status report") || lower.contains("diagnostics") || lower.contains("telemetry")) {
            return makeStep("core.system_status", "Inspect live device & NEXARVIS system status", emptyMap())
        }
        if (lower.startsWith("create task ") || lower.startsWith("add task ")) {
            val desc = normalized.replace(Regex("(?i)^(create|add)\\s+task\\s+"), "").trim()
            return makeStep("core.create_task", "Create tracked task: $desc", mapOf("title" to desc))
        }

        // 7. Full Tactical Hardware, Protocols, Audio, Timer, Alarm, Settings, Telemetry & Deep App Plugins
        val parsedIntent = com.example.service.NexarvisCommandParser.parse(normalized)
        when (parsedIntent) {
            is com.example.service.NexarvisIntent.SetFlashlight ->
                return makeTacticalStep(if (parsedIntent.enabled) "Engage flashlight" else "Disengage flashlight")
            is com.example.service.NexarvisIntent.ToggleFlashlight ->
                return makeTacticalStep("Toggle flashlight")
            is com.example.service.NexarvisIntent.SetStrobe ->
                return makeTacticalStep(if (parsedIntent.enabled) "Engage strobe beacon" else "Stop strobe beacon")
            is com.example.service.NexarvisIntent.SetVolumePercent ->
                return makeTacticalStep("Set media volume to ${parsedIntent.percent}%")
            is com.example.service.NexarvisIntent.AdjustVolume ->
                return makeTacticalStep(if (parsedIntent.deltaPercent > 0) "Increase volume" else "Decrease volume")
            is com.example.service.NexarvisIntent.MuteAudio ->
                return makeTacticalStep("Mute device audio")
            is com.example.service.NexarvisIntent.MaxAudio ->
                return makeTacticalStep("Maximize device audio")
            is com.example.service.NexarvisIntent.OptimizeMemory ->
                return makeTacticalStep("Optimize RAM & clear cache")
            is com.example.service.NexarvisIntent.SetWakeLock ->
                return makeTacticalStep(if (parsedIntent.enabled) "Keep screen awake" else "Restore screen sleep")
            is com.example.service.NexarvisIntent.ApplyProtocol ->
                return makeTacticalStep("Activate Protocol ${parsedIntent.callsign}")
            is com.example.service.NexarvisIntent.SetTimer ->
                return makeTacticalStep("Set timer (${parsedIntent.label})")
            is com.example.service.NexarvisIntent.SetAlarm ->
                return makeTacticalStep("Set alarm (${parsedIntent.hour24}:${String.format(Locale.US, "%02d", parsedIntent.minute)})")
            is com.example.service.NexarvisIntent.OpenSettings ->
                return makeTacticalStep("Open Android ${parsedIntent.target} settings")
            is com.example.service.NexarvisIntent.SetBackgroundDaemon ->
                return makeTacticalStep(if (parsedIntent.enabled) "Start background daemon" else "Stop background daemon")
            is com.example.service.NexarvisIntent.BatteryStatus ->
                return makeTacticalStep("Inspect battery telemetry")
            is com.example.service.NexarvisIntent.MemoryStatus ->
                return makeTacticalStep("Inspect RAM & storage telemetry")
            is com.example.service.NexarvisIntent.TimeAndDate ->
                return makeTacticalStep("Check local time & date")
            is com.example.service.NexarvisIntent.HelpManifest ->
                return makeTacticalStep("Display NEXARVIS command manifest")
            is com.example.service.NexarvisIntent.ListPlugins,
            is com.example.service.NexarvisIntent.TogglePlugin,
            is com.example.service.NexarvisIntent.ExecutePlugin ->
                return makeTacticalStep("Execute plugin action: $normalized")
            is com.example.service.NexarvisIntent.ListWorkflows,
            is com.example.service.NexarvisIntent.RunWorkflow ->
                return makeTacticalStep("Automation command: $normalized")
            is com.example.service.NexarvisIntent.CalculateExpression ->
                return makeStep("tools.calculate", "Calculate ${parsedIntent.expression}", mapOf("expression" to parsedIntent.expression))
            is com.example.service.NexarvisIntent.OpenModule ->
                return makeStep(
                    "core.open_screen",
                    "Open ${parsedIntent.moduleName}",
                    mapOf("route" to parsedIntent.route, "label" to parsedIntent.moduleName)
                )
            else -> Unit
        }

        // 8. Screen Navigation & Installed App Control fallback
        if (lower.startsWith("open ") || lower.startsWith("go to ") || lower.startsWith("launch ") ||
            lower.startsWith("navigate to ") || lower.startsWith("switch to ") || lower.startsWith("take me to ")
        ) {
            val target = normalized.replace(Regex("(?i)^(open|go\\s+to|launch|navigate\\s+to|switch\\s+to|take\\s+me\\s+to)\\s+"), "").trim()
            val mappedRoute = resolveScreenRoute(target)
            if (mappedRoute != null) {
                return makeStep("core.open_screen", "Open ${mappedRoute.second}", mapOf("route" to mappedRoute.first, "label" to mappedRoute.second))
            }
            return makeStep("nexora.app_control", "Invoke application control for $target", mapOf("appQuery" to target))
        }

        return null
    }

    private fun resolveScreenRoute(target: String): Pair<String, String>? {
        val t = target.lowercase(Locale.US)
        if (t.contains("wifi") || t.contains("wi-fi") || t.contains("bluetooth") ||
            t.contains("display") || t.contains("sound") || t.contains("battery") || t.contains("notification")
        ) {
            return null
        }
        return when {
            t.contains("nexlive") || t.contains("live voice") || t.contains("voice mode") -> "voice_conversation" to "NexLive Voice"
            t.contains("code academy") || t.contains("coding") -> "code_academy" to "Code Academy"
            t.contains("prism") || t.contains("market") || t.contains("crypto") -> "nexora_prism" to "PRISM Markets"
            t.contains("academy") || t.contains("library") || t.contains("books") -> "nexora_academy" to "ACADEMY Library"
            t.contains("solution") -> "nexora_solutions" to "SOLUTIONS Projects"
            t.contains("lab") -> "nexora_labs" to "LABS Research"
            t.contains("tool") -> "nexora_tools" to "TOOLS Offline Suite"
            t.contains("prompt generator") || t.contains("prompt studio") -> "prompt_generator" to "Prompt Generator"
            t.contains("app builder") || t.contains("website builder") -> "app_web_studio" to "App & Website Builder"
            t.contains("studio") || t.contains("create center") -> "create_center" to "NEXORA Studio"
            t.contains("camera") || t.contains("vision") -> "camera_vision" to "Camera Vision"
            t.contains("flashcard") -> "flashcards" to "Flashcards Studio"
            t.contains("study") -> "study_mode" to "Study Hub"
            t.contains("voice tutor") -> "voice_tutor" to "Voice Tutor"
            t.contains("transcribe") -> "audio_transcribe" to "Audio Transcribe"
            t.contains("date planner") -> "date_planner" to "Date Planner"
            t.contains("agent") -> "agent_mode" to "AI Agents"
            t.contains("chat") -> "chat" to "AI Chat"
            t.contains("file") -> "file_analysis" to "File Intelligence"
            t.contains("device") -> "device_control" to "Application & Device Control"
            t.contains("automation") -> "automation_studio" to "Automation Studio"
            t.contains("dashboard") || t.contains("home") -> "dashboard" to "NEXORA Dashboard"
            t.contains("profile") || t.contains("account") || t == "settings" -> "profile" to "Settings & Profile"
            else -> null
        }
    }
}
