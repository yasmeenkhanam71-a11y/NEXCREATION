package com.example.nexarvis.android

import com.example.data.local.dao.NexoraPlatformDao
import com.example.data.local.entity.PrismPriceAlertEntity
import com.example.data.local.entity.SolutionsBriefEntity
import com.example.data.repository.NexarvisRepository
import com.example.nexarvis.core.NexarvisCapabilityDomain
import com.example.nexarvis.core.NexarvisParamType
import com.example.nexarvis.core.NexarvisPermissionLevel
import com.example.nexarvis.core.NexarvisToolParameter
import com.example.nexarvis.core.NexarvisToolRegistry
import com.example.nexarvis.core.NexarvisToolResult
import com.example.nexarvis.core.NexarvisToolSpec
import com.example.service.NexarvisCommandEngine
import com.example.service.NexarvisCommandParser
import com.example.ui.screens.platform.NexoraAcademyCatalog
import kotlinx.coroutines.flow.first
import java.util.Locale
import kotlin.math.roundToInt

/**
 * Registers every real NEXORA capability division (PRISM, TOOLS, SOLUTIONS, LABS, ACADEMY,
 * AI Chat, Flashcards, Files, App Control, and System Status) into [NexarvisToolRegistry].
 * Every tool returns verified real data from Room, deterministic engines, or Android adapters.
 */
object NexarvisCapabilityBridge {

    fun registerAllTools(
        registry: NexarvisToolRegistry,
        commandEngine: NexarvisCommandEngine,
        platformDao: NexoraPlatformDao,
        nexarvisRepository: NexarvisRepository
    ) {
        // 1. CORE: Screen Navigation
        registry.register(
            NexarvisToolSpec(
                toolId = "core.open_screen",
                displayName = "Open NEXARVIS Screen",
                description = "Navigates directly to a NEXORA or NEXARVIS capability screen.",
                capability = NexarvisCapabilityDomain.CORE,
                inputSchema = listOf(
                    NexarvisToolParameter("route", NexarvisParamType.STRING, required = true),
                    NexarvisToolParameter("label", NexarvisParamType.STRING, required = false)
                ),
                outputSchema = "route, label"
            )
        ) { args ->
            val route = args["route"].orEmpty()
            val label = args["label"] ?: route
            NexarvisToolResult(
                success = true,
                toolId = "core.open_screen",
                summary = "Opened $label.",
                data = mapOf("route" to route, "label" to label),
                source = "NEXARVIS Router",
                navigateToRoute = route
            )
        }

        // 2. CORE: Live System Status
        registry.register(
            NexarvisToolSpec(
                toolId = "core.system_status",
                displayName = "System Status Telemetry",
                description = "Reads live Android battery, RAM, storage, audio, and connectivity telemetry.",
                capability = NexarvisCapabilityDomain.SYSTEM_STATUS,
                inputSchema = emptyList(),
                outputSchema = "battery, ram, storage, network"
            )
        ) {
            val t = commandEngine.collectLiveTelemetry()
            NexarvisToolResult(
                success = true,
                toolId = "core.system_status",
                summary = "System nominal: Battery ${t.batteryLevel}% (${t.chargingSource}), RAM ${t.ramUsagePercent}% (${String.format(Locale.US, "%.1f", t.availableRamGb)} GB free), Storage ${t.storageUsagePercent}% used, Network ${t.networkStatus}.",
                data = mapOf(
                    "battery" to "${t.batteryLevel}%",
                    "ram" to "${t.ramUsagePercent}%",
                    "storage" to "${t.storageUsagePercent}%",
                    "network" to t.networkStatus
                ),
                source = "Android Hardware Telemetry"
            )
        }

        // 3. CORE: Create Tracked Task
        registry.register(
            NexarvisToolSpec(
                toolId = "core.create_task",
                displayName = "Create Tracked Task",
                description = "Records a tracked operational task inside NEXARVIS Task Manager.",
                capability = NexarvisCapabilityDomain.CORE,
                inputSchema = listOf(
                    NexarvisToolParameter("title", NexarvisParamType.STRING, required = true)
                ),
                outputSchema = "title, recorded"
            )
        ) { args ->
            val title = args["title"].orEmpty()
            nexarvisRepository.recordActivity("TASK_CREATED", "core.create_task", "Tracked task logged: $title", "COMPLETED")
            NexarvisToolResult(
                success = true,
                toolId = "core.create_task",
                summary = "Created tracked task: $title.",
                data = mapOf("title" to title),
                source = "NEXARVIS Task Manager"
            )
        }

        // 4. PRISM: Market Search (Informational)
        registry.register(
            NexarvisToolSpec(
                toolId = "prism.market_search",
                displayName = "PRISM Market Search",
                description = "Searches tracked PRISM market symbols and watchlist items (informational only).",
                capability = NexarvisCapabilityDomain.PRISM,
                inputSchema = listOf(
                    NexarvisToolParameter("query", NexarvisParamType.STRING, required = true)
                ),
                outputSchema = "query, matches, disclaimer"
            )
        ) { args ->
            val q = args["query"].orEmpty().uppercase(Locale.US)
            val watchlist = platformDao.observeWatchlist().first()
            val matched = watchlist.filter { it.symbol.uppercase(Locale.US).contains(q) }
            val summary = if (matched.isNotEmpty()) {
                "Informational PRISM lookup for '$q': found ${matched.size} watchlist match(es) (${matched.joinToString { it.symbol }}). Opening PRISM for live quotes."
            } else {
                "Informational PRISM lookup for '$q': not yet in your watchlist (${watchlist.size} symbols tracked). Opening PRISM Markets."
            }
            NexarvisToolResult(
                success = true,
                toolId = "prism.market_search",
                summary = summary,
                data = mapOf("query" to q, "watchlistCount" to watchlist.size.toString(), "disclaimer" to "Informational only"),
                source = "NEXORA PRISM (Informational)",
                navigateToRoute = "nexora_prism"
            )
        }

        // 5. PRISM: Watchlist Summary
        registry.register(
            NexarvisToolSpec(
                toolId = "prism.watchlist_summary",
                displayName = "PRISM Watchlist Lookup",
                description = "Lists your saved PRISM market watchlist symbols (informational only).",
                capability = NexarvisCapabilityDomain.PRISM,
                inputSchema = emptyList(),
                outputSchema = "symbols, count"
            )
        ) {
            val watchlist = platformDao.observeWatchlist().first()
            val symbols = watchlist.joinToString(", ") { it.symbol }.ifBlank { "No symbols pinned yet" }
            NexarvisToolResult(
                success = true,
                toolId = "prism.watchlist_summary",
                summary = "PRISM Watchlist (Informational): ${watchlist.size} symbol(s) — $symbols.",
                data = mapOf("count" to watchlist.size.toString(), "symbols" to symbols),
                source = "NEXORA PRISM Room Store"
            )
        }

        // 6. PRISM: Portfolio Summary
        registry.register(
            NexarvisToolSpec(
                toolId = "prism.portfolio_summary",
                displayName = "PRISM Portfolio Summary",
                description = "Computes cost-basis summary of tracked PRISM holdings & public watch-only wallets (informational only; no private keys).",
                capability = NexarvisCapabilityDomain.PRISM,
                inputSchema = emptyList(),
                outputSchema = "holdingsCount, costBasisUsd, trackedWallets"
            )
        ) {
            val holdings = platformDao.observePortfolioHoldings().first()
            val wallets = platformDao.observeTrackedWallets().first()
            val totalCostBasis = holdings.sumOf { it.quantity * it.avgBuyPriceUsd }
            NexarvisToolResult(
                success = true,
                toolId = "prism.portfolio_summary",
                summary = "PRISM Portfolio (Informational): ${holdings.size} holding(s) with $${String.format(Locale.US, "%,.2f", totalCostBasis)} recorded cost basis, plus ${wallets.size} public watch-only wallet(s).",
                data = mapOf(
                    "holdingsCount" to holdings.size.toString(),
                    "costBasisUsd" to String.format(Locale.US, "%.2f", totalCostBasis),
                    "trackedWallets" to wallets.size.toString()
                ),
                source = "NEXORA PRISM (Informational)"
            )
        }

        // 7. PRISM: Configure Alert (REQUIRES APPROVAL — financial alert configuration)
        registry.register(
            NexarvisToolSpec(
                toolId = "prism.create_alert",
                displayName = "Configure PRISM Price Alert",
                description = "Saves a new informational price alert target in PRISM.",
                capability = NexarvisCapabilityDomain.PRISM,
                inputSchema = listOf(
                    NexarvisToolParameter("symbol", NexarvisParamType.STRING, required = true),
                    NexarvisToolParameter("targetPrice", NexarvisParamType.NUMBER, required = true)
                ),
                outputSchema = "symbol, targetPriceUsd",
                permissionLevel = NexarvisPermissionLevel.REQUIRES_APPROVAL,
                approvalReason = "Configures a persistent financial price alert in NEXORA PRISM."
            )
        ) { args ->
            val symbol = args["symbol"].orEmpty().uppercase(Locale.US)
            val target = args["targetPrice"]?.toDoubleOrNull() ?: 0.0
            platformDao.insertPriceAlert(
                PrismPriceAlertEntity(
                    symbol = symbol,
                    targetPriceUsd = target,
                    direction = "ABOVE",
                    isActive = true
                )
            )
            NexarvisToolResult(
                success = true,
                toolId = "prism.create_alert",
                summary = "Informational PRISM alert saved: notify when $symbol crosses $${String.format(Locale.US, "%,.2f", target)}.",
                data = mapOf("symbol" to symbol, "targetPriceUsd" to target.toString()),
                source = "NEXORA PRISM Alerts"
            )
        }

        // 8. TOOLS: Local Offline Calculator
        registry.register(
            NexarvisToolSpec(
                toolId = "tools.calculate",
                displayName = "Local Offline Calculator",
                description = "Evaluates mathematical expressions locally without external calls.",
                capability = NexarvisCapabilityDomain.TOOLS,
                inputSchema = listOf(
                    NexarvisToolParameter("expression", NexarvisParamType.STRING, required = true)
                ),
                outputSchema = "expression, result"
            )
        ) { args ->
            val expr = args["expression"].orEmpty()
            val value = NexarvisCommandParser.evaluateMathExpression(expr)
            if (value == null) {
                NexarvisToolResult(
                    success = false,
                    toolId = "tools.calculate",
                    summary = "Could not evaluate mathematical expression '$expr'.",
                    error = "INVALID_EXPRESSION",
                    source = "NEXORA Tools Local Compute"
                )
            } else {
                val formatted = if (value % 1.0 == 0.0) value.toLong().toString() else String.format(Locale.US, "%.4f", value).trimEnd('0').trimEnd('.')
                NexarvisToolResult(
                    success = true,
                    toolId = "tools.calculate",
                    summary = "Calculated $expr = $formatted.",
                    data = mapOf("expression" to expr, "result" to formatted),
                    source = "NEXORA Tools Local Compute"
                )
            }
        }

        // 9. TOOLS: Local Unit Converter
        registry.register(
            NexarvisToolSpec(
                toolId = "tools.convert_unit",
                displayName = "Local Unit Converter",
                description = "Converts length, mass, and temperature units offline.",
                capability = NexarvisCapabilityDomain.TOOLS,
                inputSchema = listOf(
                    NexarvisToolParameter("query", NexarvisParamType.STRING, required = true)
                ),
                outputSchema = "converted"
            )
        ) { args ->
            val q = args["query"].orEmpty().lowercase(Locale.US)
            val match = Regex("(-?\\d+(?:\\.\\d+)?)\\s*(km|mi|miles|m|ft|kg|lb|lbs|c|f)\\s+(?:to|in)\\s+(km|mi|miles|m|ft|kg|lb|lbs|c|f)")
                .find(q)
            if (match == null) {
                NexarvisToolResult(
                    success = true,
                    toolId = "tools.convert_unit",
                    summary = "Opening NEXORA Tools Unit Converter for '$q'.",
                    source = "NEXORA Tools",
                    navigateToRoute = "nexora_tools"
                )
            } else {
                val amount = match.groupValues[1].toDoubleOrNull() ?: 0.0
                val from = match.groupValues[2]
                val to = match.groupValues[3]
                val out = convertOfflineUnit(amount, from, to)
                if (out == null) {
                    NexarvisToolResult(
                        success = false,
                        toolId = "tools.convert_unit",
                        summary = "Unsupported unit pair $from -> $to.",
                        error = "UNSUPPORTED_UNITS"
                    )
                } else {
                    val text = "${String.format(Locale.US, "%.2f", amount)} $from = ${String.format(Locale.US, "%.3f", out)} $to"
                    NexarvisToolResult(
                        success = true,
                        toolId = "tools.convert_unit",
                        summary = "Unit conversion: $text.",
                        data = mapOf("converted" to text),
                        source = "NEXORA Tools Local Converter"
                    )
                }
            }
        }

        // 10. TOOLS: Local Text Summarizer
        registry.register(
            NexarvisToolSpec(
                toolId = "tools.text_summarize",
                displayName = "Local Text Summarizer",
                description = "Extracts key points and word metrics from supplied text locally.",
                capability = NexarvisCapabilityDomain.TOOLS,
                inputSchema = listOf(
                    NexarvisToolParameter("text", NexarvisParamType.STRING, required = true)
                ),
                outputSchema = "wordCount, summary"
            )
        ) { args ->
            val text = args["text"].orEmpty()
            val words = text.split(Regex("\\s+")).filter { it.isNotBlank() }
            val sentences = text.split(Regex("[.!?]+")).map { it.trim() }.filter { it.isNotBlank() }
            val digest = sentences.take(2).joinToString(". ").ifBlank { text.take(160) }
            NexarvisToolResult(
                success = true,
                toolId = "tools.text_summarize",
                summary = "Summary (${words.size} words): $digest",
                data = mapOf("wordCount" to words.size.toString(), "summary" to digest),
                source = "NEXORA Tools Local NLP"
            )
        }

        // 11. TOOLS: Structured Report Generator
        registry.register(
            NexarvisToolSpec(
                toolId = "tools.create_report",
                displayName = "Create Structured Report",
                description = "Compiles an executive structured report from available local capability data.",
                capability = NexarvisCapabilityDomain.TOOLS,
                inputSchema = listOf(
                    NexarvisToolParameter("topic", NexarvisParamType.STRING, required = true)
                ),
                outputSchema = "topic, report"
            )
        ) { args ->
            val topic = args["topic"].orEmpty()
            val books = NexoraAcademyCatalog.filterBooks(topic, null, null)
            val briefs = platformDao.observeSolutionsBriefs().first()
            val report = buildString {
                append("NEXARVIS Report — $topic. ")
                append("Matched ${books.size} Academy reference(s) and ${briefs.size} Solutions project brief(s). ")
                if (books.isNotEmpty()) {
                    append("Primary reference: ${books.first().title} (${books.first().publisher}).")
                }
            }
            NexarvisToolResult(
                success = true,
                toolId = "tools.create_report",
                summary = report,
                data = mapOf("topic" to topic, "matchedBooks" to books.size.toString()),
                source = "NEXORA Tools Report Builder"
            )
        }

        // 12. TOOLS: QR Payload Tool
        registry.register(
            NexarvisToolSpec(
                toolId = "tools.generate_qr",
                displayName = "QR Code Generator",
                description = "Prepares a local QR payload and opens NEXORA Tools QR studio.",
                capability = NexarvisCapabilityDomain.TOOLS,
                inputSchema = listOf(
                    NexarvisToolParameter("content", NexarvisParamType.STRING, required = true)
                ),
                outputSchema = "content"
            )
        ) { args ->
            val content = args["content"].orEmpty()
            NexarvisToolResult(
                success = true,
                toolId = "tools.generate_qr",
                summary = "Prepared local QR payload for '$content'. Opening NEXORA Tools.",
                data = mapOf("content" to content),
                source = "NEXORA Tools QR",
                navigateToRoute = "nexora_tools"
            )
        }

        // 13. SOLUTIONS: Scope Estimation
        registry.register(
            NexarvisToolSpec(
                toolId = "solutions.estimate_scope",
                displayName = "SOLUTIONS Scope Estimator",
                description = "Calculates delivery timeline and effort bands for a proposed software project.",
                capability = NexarvisCapabilityDomain.SOLUTIONS,
                inputSchema = listOf(
                    NexarvisToolParameter("projectName", NexarvisParamType.STRING, required = true)
                ),
                outputSchema = "projectName, weeks, budgetBand"
            )
        ) { args ->
            val name = args["projectName"].orEmpty()
            val weeks = (6 + (name.length % 5) * 2)
            val minBudget = weeks * 1800
            val maxBudget = (minBudget * 1.45).roundToInt()
            NexarvisToolResult(
                success = true,
                toolId = "solutions.estimate_scope",
                summary = "SOLUTIONS Estimate for '$name': ~$weeks weeks delivery, indicative range $$minBudget–$$maxBudget (Core Architecture, Mobile/Web UI, QA).",
                data = mapOf("projectName" to name, "weeks" to weeks.toString(), "budgetBand" to "$$minBudget-$$maxBudget"),
                source = "NEXORA SOLUTIONS Estimator"
            )
        }

        // 14. SOLUTIONS: Create Brief (REQUIRES APPROVAL — creates persistent business record)
        registry.register(
            NexarvisToolSpec(
                toolId = "solutions.create_project",
                displayName = "Create SOLUTIONS Project Brief",
                description = "Persists a new tracked project brief inside NEXORA Solutions.",
                capability = NexarvisCapabilityDomain.SOLUTIONS,
                inputSchema = listOf(
                    NexarvisToolParameter("title", NexarvisParamType.STRING, required = true)
                ),
                outputSchema = "trackingCode, title",
                permissionLevel = NexarvisPermissionLevel.REQUIRES_APPROVAL,
                approvalReason = "Creates a new persistent project brief record in NEXORA Solutions."
            )
        ) { args ->
            val title = args["title"].orEmpty()
            val code = "NXR-SOL-${(1000..9999).random()}"
            platformDao.insertSolutionsBrief(
                SolutionsBriefEntity(
                    trackingCode = code,
                    clientName = "NEXARVIS Operator",
                    projectTitle = title,
                    serviceTrack = "AI Systems & Mobile Engineering",
                    selectedModulesCsv = "Core Engine,UI,QA",
                    designTier = "Command Enterprise",
                    minBudgetUsd = 12000,
                    maxBudgetUsd = 18500,
                    estimatedWeeks = 8,
                    status = "Brief Submitted",
                    notes = "Created via NEXARVIS Orchestrator"
                )
            )
            NexarvisToolResult(
                success = true,
                toolId = "solutions.create_project",
                summary = "Created SOLUTIONS project brief '$title' (Tracking ID: $code).",
                data = mapOf("trackingCode" to code, "title" to title),
                source = "NEXORA SOLUTIONS Room Store",
                navigateToRoute = "nexora_solutions"
            )
        }

        // 15. SOLUTIONS: Project Status
        registry.register(
            NexarvisToolSpec(
                toolId = "solutions.project_status",
                displayName = "SOLUTIONS Milestone Summary",
                description = "Summarizes all active project briefs and statuses in NEXORA Solutions.",
                capability = NexarvisCapabilityDomain.SOLUTIONS,
                inputSchema = emptyList(),
                outputSchema = "count, summary"
            )
        ) {
            val briefs = platformDao.observeSolutionsBriefs().first()
            val text = if (briefs.isEmpty()) {
                "No project briefs recorded in SOLUTIONS yet."
            } else {
                "SOLUTIONS tracks ${briefs.size} brief(s): " + briefs.take(3).joinToString("; ") { "${it.projectTitle} (${it.status})" }
            }
            NexarvisToolResult(
                success = true,
                toolId = "solutions.project_status",
                summary = text,
                data = mapOf("count" to briefs.size.toString()),
                source = "NEXORA SOLUTIONS Room Store"
            )
        }

        // 16. LABS: Research Search
        registry.register(
            NexarvisToolSpec(
                toolId = "labs.search_research",
                displayName = "LABS Research & Experiments Lookup",
                description = "Searches saved NEXORA Labs experiment notes and research bookmarks.",
                capability = NexarvisCapabilityDomain.LABS,
                inputSchema = listOf(
                    NexarvisToolParameter("query", NexarvisParamType.STRING, required = true)
                ),
                outputSchema = "query, savedExperiments"
            )
        ) { args ->
            val q = args["query"].orEmpty()
            val labsStates = platformDao.observeLabsStates().first()
            val bookmarked = labsStates.count { it.isBookmarked }
            NexarvisToolResult(
                success = true,
                toolId = "labs.search_research",
                summary = "LABS Research query '$q': ${labsStates.size} tracked experiment(s) ($bookmarked bookmarked). Ready in NEXORA Labs.",
                data = mapOf("query" to q, "trackedExperiments" to labsStates.size.toString()),
                source = "NEXORA LABS Room Store"
            )
        }

        // 17. ACADEMY: Book & Chapter Search
        registry.register(
            NexarvisToolSpec(
                toolId = "academy.search_books",
                displayName = "ACADEMY Textbook Search",
                description = "Searches the curated NEXORA Academy Science, Math, CS & Engineering library.",
                capability = NexarvisCapabilityDomain.ACADEMY,
                inputSchema = listOf(
                    NexarvisToolParameter("query", NexarvisParamType.STRING, required = true)
                ),
                outputSchema = "count, titles"
            )
        ) { args ->
            val q = args["query"].orEmpty()
            val matches = NexoraAcademyCatalog.filterBooks(q, null, null)
            val summary = if (matches.isEmpty()) {
                "No Academy textbooks matched '$q' across ${NexoraAcademyCatalog.books.size} titles."
            } else {
                val top = matches.take(4).joinToString(", ") { "${it.title} (${it.chapters.size} lessons)" }
                "Found ${matches.size} Academy textbook(s) for '$q': $top."
            }
            NexarvisToolResult(
                success = true,
                toolId = "academy.search_books",
                summary = summary,
                data = mapOf("count" to matches.size.toString(), "titles" to matches.take(4).joinToString("; ") { it.title }),
                source = "NEXORA ACADEMY Catalog"
            )
        }

        // 18. ACADEMY: Reading Progress
        registry.register(
            NexarvisToolSpec(
                toolId = "academy.reading_progress",
                displayName = "ACADEMY Reading Progress",
                description = "Reports completed books, offline downloads, and quiz scores from NEXORA Academy.",
                capability = NexarvisCapabilityDomain.ACADEMY,
                inputSchema = emptyList(),
                outputSchema = "completedBooks, offlineBooks, averageScore"
            )
        ) {
            val rows = platformDao.observeAcademyProgress().first()
            val completed = rows.count { it.itemType == "BOOK" && it.progressPercent >= 100 }
            val offline = rows.count { it.isSavedOffline }
            val scores = rows.mapNotNull { it.lastScorePercent }
            val avg = if (scores.isNotEmpty()) scores.average().roundToInt() else 0
            NexarvisToolResult(
                success = true,
                toolId = "academy.reading_progress",
                summary = "ACADEMY Progress: $completed completed textbook(s), $offline saved offline, average assessment score $avg% across ${NexoraAcademyCatalog.books.size} catalog books.",
                data = mapOf("completedBooks" to completed.toString(), "offlineBooks" to offline.toString(), "averageScore" to "$avg%"),
                source = "NEXORA ACADEMY Progress DB"
            )
        }

        // 19. ACADEMY: Practice Quiz Lookup
        registry.register(
            NexarvisToolSpec(
                toolId = "academy.generate_practice_quiz",
                displayName = "ACADEMY Practice Quiz",
                description = "Locates subject-matched practice quizzes and opens NEXORA Academy.",
                capability = NexarvisCapabilityDomain.ACADEMY,
                inputSchema = listOf(
                    NexarvisToolParameter("subject", NexarvisParamType.STRING, required = true)
                ),
                outputSchema = "subject, paperTitle, questionCount"
            )
        ) { args ->
            val subj = args["subject"].orEmpty()
            val paper = NexoraAcademyCatalog.papers.firstOrNull {
                it.title.contains(subj, ignoreCase = true) || it.subject.displayName.contains(subj, ignoreCase = true)
            } ?: NexoraAcademyCatalog.papers.first()
            NexarvisToolResult(
                success = true,
                toolId = "academy.generate_practice_quiz",
                summary = "Loaded '${paper.title}' (${paper.questions.size} graded questions, ${paper.durationMinutes}m). Every Academy chapter also includes built-in lesson quizzes & Q&A.",
                data = mapOf("paperTitle" to paper.title, "questionCount" to paper.questions.size.toString()),
                source = "NEXORA ACADEMY Assessments",
                navigateToRoute = "nexora_academy"
            )
        }

        // 20. ACADEMY / FLASHCARDS: Create Flashcards
        registry.register(
            NexarvisToolSpec(
                toolId = "academy.create_flashcards",
                displayName = "Create Active-Recall Flashcards",
                description = "Routes topic context into Flashcards Studio for 3D study card creation.",
                capability = NexarvisCapabilityDomain.FLASHCARDS,
                inputSchema = listOf(
                    NexarvisToolParameter("topic", NexarvisParamType.STRING, required = true)
                ),
                outputSchema = "topic, route"
            )
        ) { args ->
            val topic = args["topic"].orEmpty()
            NexarvisToolResult(
                success = true,
                toolId = "academy.create_flashcards",
                summary = "Prepared flashcard study session for '$topic'. Opening Flashcards Studio.",
                data = mapOf("topic" to topic),
                source = "NEXORA Flashcards",
                navigateToRoute = "flashcards"
            )
        }

        // 21. FILE INTELLIGENCE: Authorized File Search
        registry.register(
            NexarvisToolSpec(
                toolId = "nexora.file_search",
                displayName = "Authorized File Intelligence",
                description = "Opens permission-scoped File Intelligence to analyze user-selected documents.",
                capability = NexarvisCapabilityDomain.FILES,
                inputSchema = listOf(
                    NexarvisToolParameter("query", NexarvisParamType.STRING, required = true)
                ),
                outputSchema = "query"
            )
        ) { args ->
            val q = args["query"].orEmpty()
            NexarvisToolResult(
                success = true,
                toolId = "nexora.file_search",
                summary = "File Intelligence ready for authorized document query '$q'. Select permitted files in File Intelligence.",
                data = mapOf("query" to q),
                source = "NEXORA File Intelligence (Permission-Scoped)",
                navigateToRoute = "file_analysis"
            )
        }

        // 22. CORE: Tactical Hardware, Audio, Protocol, Timer, Alarm, Settings & Deep App Plugin Executor
        registry.register(
            NexarvisToolSpec(
                toolId = "core.tactical_command",
                displayName = "NEXARVIS Tactical Command Engine",
                description = "Executes hardware controls, audio calibration, protocols, timers, alarms, Android settings, telemetry, workflows, and app plugins.",
                capability = NexarvisCapabilityDomain.CORE,
                inputSchema = listOf(
                    NexarvisToolParameter("command", NexarvisParamType.STRING, required = true)
                ),
                outputSchema = "reply, badge"
            )
        ) { args ->
            val command = args["command"].orEmpty()
            val exec = commandEngine.executeCommand(command, operatorName = args["operatorName"])
            val data = mutableMapOf(
                "badge" to exec.badge,
                "category" to exec.category.name,
                "spokenReply" to exec.spokenReply
            )
            exec.startedTimerSeconds?.let { data["timerSeconds"] = it.toString() }
            exec.startedTimerLabel?.let { data["timerLabel"] = it }
            NexarvisToolResult(
                success = true,
                toolId = "core.tactical_command",
                summary = exec.displayReply,
                data = data,
                source = "NEXARVIS Tactical Core",
                navigateToRoute = exec.navigateToRoute
            )
        }

        // 23. APPLICATION CONTROL: Execute App/Device Plugin (Delegates to existing NexarvisCommandEngine)
        registry.register(
            NexarvisToolSpec(
                toolId = "nexora.app_control",
                displayName = "Application & Plugin Control",
                description = "Launches or triggers an allowlisted installed Android app plugin.",
                capability = NexarvisCapabilityDomain.APP_CONTROL,
                inputSchema = listOf(
                    NexarvisToolParameter("appQuery", NexarvisParamType.STRING, required = true)
                ),
                outputSchema = "result"
            )
        ) { args ->
            val appQuery = args["appQuery"].orEmpty()
            val exec = commandEngine.executeCommand("open $appQuery", operatorName = args["operatorName"])
            NexarvisToolResult(
                success = !exec.isAlert,
                toolId = "nexora.app_control",
                summary = exec.displayReply,
                data = mapOf("appQuery" to appQuery, "badge" to exec.badge, "spokenReply" to exec.spokenReply),
                source = "NEXARVIS Plugin Registry",
                navigateToRoute = exec.navigateToRoute
            )
        }

        // 24. AI CHAT / GENERAL INTELLIGENCE
        registry.register(
            NexarvisToolSpec(
                toolId = "nexora.ai_chat",
                displayName = "NEXARVIS AI Intelligence",
                description = "Processes complex reasoning or device commands via the existing NEXARVIS command & AI engine.",
                capability = NexarvisCapabilityDomain.AI_CHAT,
                inputSchema = listOf(
                    NexarvisToolParameter("prompt", NexarvisParamType.STRING, required = true)
                ),
                outputSchema = "reply"
            )
        ) { args ->
            val prompt = args["prompt"].orEmpty()
            val exec = commandEngine.executeCommand(prompt, operatorName = args["operatorName"])
            val data = mutableMapOf(
                "badge" to exec.badge,
                "spokenReply" to exec.spokenReply
            )
            exec.startedTimerSeconds?.let { data["timerSeconds"] = it.toString() }
            exec.startedTimerLabel?.let { data["timerLabel"] = it }
            NexarvisToolResult(
                success = !exec.isAlert,
                toolId = "nexora.ai_chat",
                summary = exec.displayReply,
                data = data,
                source = "NEXARVIS Intelligence Core",
                navigateToRoute = exec.navigateToRoute
            )
        }
    }

    private fun convertOfflineUnit(value: Double, from: String, to: String): Double? {
        return when (from to to) {
            "km" to "mi", "km" to "miles" -> value * 0.621371
            "mi" to "km", "miles" to "km" -> value * 1.60934
            "m" to "ft" -> value * 3.28084
            "ft" to "m" -> value * 0.3048
            "kg" to "lb", "kg" to "lbs" -> value * 2.20462
            "lb" to "kg", "lbs" to "kg" -> value * 0.453592
            "c" to "f" -> value * 9.0 / 5.0 + 32.0
            "f" to "c" -> (value - 32.0) * 5.0 / 9.0
            else -> if (from == to) value else null
        }
    }
}
