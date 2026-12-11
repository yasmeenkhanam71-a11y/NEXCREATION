package com.example.ai

import com.example.data.local.entity.ChatMessageEntity
import kotlinx.coroutines.flow.Flow

/**
 * The two core intelligence modes of the NEXORA Command Centre.
 */
enum class NexoraIntelligenceMode(
    val id: String,
    val label: String,
    val shortDescription: String
) {
    AI_CHAT(
        id = "CHAT",
        label = "AI CHAT",
        shortDescription = "Fast, natural conversations, writing, explanations & coding help"
    ),
    AI_REASONING(
        id = "REASONING",
        label = "AI REASONING",
        shortDescription = "Structured step-by-step analysis, comparisons, math, debugging & planning"
    );

    companion object {
        fun fromStoredMode(mode: String?): NexoraIntelligenceMode {
            return if (mode.equals("REASONING", ignoreCase = true)) AI_REASONING else AI_CHAT
        }
    }
}

/**
 * Configurable model profile managed by [ModelManager] without requiring UI redesigns.
 */
data class NexoraModelConfig(
    val id: String,
    val displayName: String,
    val providerLabel: String,
    val description: String,
    val endpointModel: String,
    val recommendedMode: NexoraIntelligenceMode,
    val isFlagship: Boolean = false,
    val supportsStreaming: Boolean = true,
    val supportsVision: Boolean = true
)

/**
 * Structured, user-safe error state produced by [AIErrorHandler].
 */
data class AIErrorState(
    val title: String,
    val message: String,
    val isRetryable: Boolean,
    val isOffline: Boolean = false,
    val httpCode: Int? = null
)

/**
 * Primary service contract shared across Android and future Desktop/Windows targets.
 */
interface AIService {
    fun streamResponse(
        mode: NexoraIntelligenceMode,
        modelId: String,
        history: List<ChatMessageEntity>,
        userPrompt: String,
        imageBase64: String? = null,
        subject: String = "General",
        enableWebSearch: Boolean = false,
        enableMaps: Boolean = false,
        customSystemPrompt: String? = null
    ): Flow<String>

    fun cancelActiveStream()
    fun activeModelConfig(modelId: String): NexoraModelConfig
}

/**
 * Central configurable registry of NEXORA models and tools.
 */
object ModelManager {
    private val models: List<NexoraModelConfig> = listOf(
        NexoraModelConfig(
            id = "nexora-smart",
            displayName = "NEXORA Chat",
            providerLabel = "NEXORA Core",
            description = "Fastest everyday AI Chat, explanations & writing.",
            endpointModel = "gemini-2.5-flash",
            recommendedMode = NexoraIntelligenceMode.AI_CHAT,
            isFlagship = false
        ),
        NexoraModelConfig(
            id = "nexora-reasoning",
            displayName = "NEXORA Reason",
            providerLabel = "NEXORA Pro",
            description = "Flagship structured analysis, logic & planning engine.",
            endpointModel = "gemini-2.5-flash",
            recommendedMode = NexoraIntelligenceMode.AI_REASONING,
            isFlagship = true
        ),
        NexoraModelConfig(
            id = "deepseek-r1",
            displayName = "DeepSeek R1",
            providerLabel = "Reasoning Profile",
            description = "Deep analytical, mathematical & technical reasoning.",
            endpointModel = "gemini-2.5-flash",
            recommendedMode = NexoraIntelligenceMode.AI_REASONING,
            isFlagship = true
        ),
        NexoraModelConfig(
            id = "claude-3-7-sonnet",
            displayName = "Claude 3.7",
            providerLabel = "Executive Profile",
            description = "Nuanced synthesis, writing craft & architecture critique.",
            endpointModel = "gemini-2.5-flash",
            recommendedMode = NexoraIntelligenceMode.AI_REASONING,
            isFlagship = true
        ),
        NexoraModelConfig(
            id = "gemini-2.5-flash",
            displayName = "Gemini 2.5 Flash",
            providerLabel = "Google Multimodal",
            description = "Ultra-low-latency multimodal & web intelligence.",
            endpointModel = "gemini-2.5-flash",
            recommendedMode = NexoraIntelligenceMode.AI_CHAT,
            isFlagship = true
        ),
        NexoraModelConfig(
            id = "nexora-code",
            displayName = "NEXORA Code",
            providerLabel = "Principal Dev",
            description = "Clean algorithms, debugging & system architecture.",
            endpointModel = "gemini-2.5-flash",
            recommendedMode = NexoraIntelligenceMode.AI_REASONING,
            isFlagship = true
        ),
        NexoraModelConfig(
            id = "gpt-4o",
            displayName = "GPT-4o",
            providerLabel = "Omni Profile",
            description = "Versatile generalist for research, strategy & ideation.",
            endpointModel = "gemini-2.5-flash",
            recommendedMode = NexoraIntelligenceMode.AI_CHAT,
            isFlagship = true
        ),
        NexoraModelConfig(
            id = "nexora-assistant",
            displayName = "NEXORA Assistant",
            providerLabel = "Command Centre",
            description = "Personal productivity, documents & daily briefings.",
            endpointModel = "gemini-2.5-flash",
            recommendedMode = NexoraIntelligenceMode.AI_CHAT,
            isFlagship = true
        )
    )

    fun allModels(): List<NexoraModelConfig> = models

    fun resolve(modelId: String?): NexoraModelConfig {
        val clean = modelId?.trim()?.lowercase().orEmpty()
        return models.firstOrNull { it.id.equals(clean, ignoreCase = true) }
            ?: when {
                clean.contains("reason") || clean.contains("creative") -> models[1]
                clean.contains("code") -> models[5]
                else -> models[0]
            }
    }
}

/**
 * Nine dedicated AI specialist modes from the NEXORA Master Ecosystem specification.
 */
enum class NexoraDedicatedAiMode(
    val id: String,
    val title: String,
    val subtitle: String,
    val defaultMode: NexoraIntelligenceMode,
    val specialistDirective: String
) {
    GENERAL_ASSISTANT(
        id = "general_assistant",
        title = "General Assistant",
        subtitle = "Everyday questions, clear writing & conversation",
        defaultMode = NexoraIntelligenceMode.AI_CHAT,
        specialistDirective = "Act as a calm, articulate personal assistant handling everyday tasks, drafting, and general guidance."
    ),
    RESEARCH_ASSISTANT(
        id = "research_assistant",
        title = "Research Assistant",
        subtitle = "Literature synthesis, evidence review & comparisons",
        defaultMode = NexoraIntelligenceMode.AI_REASONING,
        specialistDirective = "Act as an academic research specialist. Distinguish verified evidence from assumptions, synthesize sources cleanly, and flag open uncertainties."
    ),
    MATHEMATICS_TUTOR(
        id = "mathematics_tutor",
        title = "Mathematics Tutor",
        subtitle = "Step-by-step derivations, proofs & formula checks",
        defaultMode = NexoraIntelligenceMode.AI_REASONING,
        specialistDirective = "Act as a patient, rigorous mathematics tutor. State governing formulas, show every algebraic or logical step cleanly, and verify the final numerical result."
    ),
    SCIENCE_TUTOR(
        id = "science_tutor",
        title = "Science Tutor",
        subtitle = "Physics, chemistry & biology from first principles",
        defaultMode = NexoraIntelligenceMode.AI_REASONING,
        specialistDirective = "Act as a first-principles science tutor. Explain physical, chemical, and biological mechanisms with SI units, balanced equations, and real-world analogies."
    ),
    CODING_ASSISTANT(
        id = "coding_assistant",
        title = "Coding Assistant",
        subtitle = "Architecture, debugging, algorithms & clean code",
        defaultMode = NexoraIntelligenceMode.AI_REASONING,
        specialistDirective = "Act as a principal software engineer. Isolate root causes before proposing fixes, provide idiomatic edge-case-safe code, and note time/space complexity."
    ),
    DOCUMENT_ASSISTANT(
        id = "document_assistant",
        title = "Document Assistant",
        subtitle = "Executive summaries, rewriting & structured extraction",
        defaultMode = NexoraIntelligenceMode.AI_CHAT,
        specialistDirective = "Act as an executive document analyst. Summarize accurately, preserve source fidelity, and extract structured action items or tables without inventing facts."
    ),
    PRODUCTIVITY_ASSISTANT(
        id = "productivity_assistant",
        title = "Productivity Assistant",
        subtitle = "Prioritization, daily briefs & focused workflows",
        defaultMode = NexoraIntelligenceMode.AI_CHAT,
        specialistDirective = "Act as a personal productivity strategist. Turn messy thoughts into prioritized checklists, crisp time blocks, and concrete next actions."
    ),
    PROJECT_PLANNING_ASSISTANT(
        id = "project_planning_assistant",
        title = "Project Planning Assistant",
        subtitle = "Roadmaps, milestones, risks & resource phasing",
        defaultMode = NexoraIntelligenceMode.AI_REASONING,
        specialistDirective = "Act as a senior technical program manager. Break initiatives into phases, milestones, dependencies, critical-path risks, and clear acceptance criteria."
    ),
    DATA_ANALYSIS_ASSISTANT(
        id = "data_analysis_assistant",
        title = "Data Analysis Assistant",
        subtitle = "Metrics interpretation, statistics & KPI reasoning",
        defaultMode = NexoraIntelligenceMode.AI_REASONING,
        specialistDirective = "Act as a quantitative data analyst. Evaluate metrics critically, watch for confounding variables and sample bias, and summarize actionable insights cleanly."
    )
}

/**
 * Builds disciplined system instructions for AI CHAT vs AI REASONING.
 * Embeds the logical 3-step breakdown for complex questions while skipping the breakdown
 * for simple factual questions, and never exposes private internal chain-of-thought.
 */
object PromptManager {

    const val LOGICAL_REASONING_PROTOCOL: String =
        "You are a helpful, logical AI assistant. For every complex question, think through the problem step by step before giving your final answer.\n\n" +
            "Follow this format:\n" +
            "1. **Understand the Goal:** Briefly restate what the user is asking for.\n" +
            "2. **Step-by-Step Reasoning:** Break the problem down into clear, logical steps. Check for edge cases or assumptions.\n" +
            "3. **Final Answer:** Provide a clear, concise, and direct answer based on your reasoning.\n\n" +
            "For simple factual questions, skip the breakdown and answer directly."

    enum class AnalyticalTaskType(val label: String) {
        MATHEMATICS_LOGIC("Mathematical & Logical Derivation"),
        DEBUGGING_CODE("Root-Cause Debugging & Engineering"),
        COMPARATIVE_DECISION("Comparative Trade-off Analysis"),
        PROJECT_PLANNING("Strategic & Project Planning"),
        DOCUMENT_ANALYSIS("Information & Document Analysis"),
        CONCEPTUAL_DEEP_DIVE("First-Principles Deep Analysis")
    }

    fun isSimpleFactualPrompt(prompt: String): Boolean {
        val trimmed = prompt.trim()
        if (trimmed.isEmpty()) return true
        val lower = trimmed.lowercase()
        val words = lower.split(Regex("\\s+")).filter { it.isNotBlank() }
        val complexKeywords = listOf(
            "solve", "prove", "derive", "calculate", "compare", " versus ", " vs ",
            "why ", "how does", "how do", "explain", "plan", "roadmap", "architect",
            "debug", "fix", "error", "bug", "analyze", "evaluate", "design", "step by step",
            "strategy", "trade-off", "pros and cons", "write a", "code", "algorithm"
        )
        if (complexKeywords.any { lower.contains(it) }) return false
        return words.size <= 10 && (
            lower.startsWith("who is") ||
                lower.startsWith("what is the capital") ||
                lower.startsWith("when was") ||
                lower.startsWith("where is") ||
                lower.startsWith("define ") ||
                lower in setOf("hi", "hello", "hey", "thanks", "thank you", "ok")
            )
    }

    fun classifyReasoningTask(prompt: String): AnalyticalTaskType {
        val lower = prompt.lowercase()
        return when {
            listOf("solve", "prove", "derive", "calculate", "equation", "integral", "matrix", "probability", "logic")
                .any { lower.contains(it) } -> AnalyticalTaskType.MATHEMATICS_LOGIC
            listOf("bug", "error", "crash", "exception", "debug", "fix", "stacktrace", "code", "algorithm", "optimize")
                .any { lower.contains(it) } -> AnalyticalTaskType.DEBUGGING_CODE
            listOf("compare", " vs ", "versus", "difference between", "trade-off", "pros and cons", "which is better")
                .any { lower.contains(it) } -> AnalyticalTaskType.COMPARATIVE_DECISION
            listOf("plan", "roadmap", "architecture", "project", "strategy", "milestone", "timeline", "launch")
                .any { lower.contains(it) } -> AnalyticalTaskType.PROJECT_PLANNING
            listOf("document", "summarize", "analyze this", "review", "extract", "report", "evaluate")
                .any { lower.contains(it) } -> AnalyticalTaskType.DOCUMENT_ANALYSIS
            else -> AnalyticalTaskType.CONCEPTUAL_DEEP_DIVE
        }
    }

    fun buildSystemPrompt(
        mode: NexoraIntelligenceMode,
        userPrompt: String,
        subject: String = "General",
        modelConfig: NexoraModelConfig = ModelManager.resolve("nexora-smart")
    ): String {
        return when (mode) {
            NexoraIntelligenceMode.AI_CHAT -> buildChatSystemPrompt(subject, modelConfig)
            NexoraIntelligenceMode.AI_REASONING -> buildReasoningSystemPrompt(userPrompt, subject, modelConfig)
        }
    }

    fun buildDedicatedModePrompt(
        dedicatedMode: NexoraDedicatedAiMode,
        userPrompt: String,
        modelConfig: NexoraModelConfig = ModelManager.resolve("nexora-reasoning")
    ): String {
        val base = buildSystemPrompt(
            mode = dedicatedMode.defaultMode,
            userPrompt = userPrompt,
            subject = dedicatedMode.title,
            modelConfig = modelConfig
        )
        return "$base\n\nDEDICATED SPECIALIST MODE (${dedicatedMode.title}):\n${dedicatedMode.specialistDirective}"
    }

    private fun buildChatSystemPrompt(subject: String, modelConfig: NexoraModelConfig): String {
        val subjectLine = if (subject.isNotBlank() && !subject.equals("General", ignoreCase = true)) {
            "Current focus domain: $subject."
        } else ""
        return """
            You are NEXORA AI (${modelConfig.displayName}), a calm, executive-grade personal AI assistant built by S.K Nexteam.
            $subjectLine

            $LOGICAL_REASONING_PROTOCOL

            CORE RESPONSE STANDARDS (AI CHAT MODE):
            • Maintain natural conversational flow and remember context from earlier messages in the thread.
            • For simple factual questions, answer directly and concisely with zero empty filler or sycophancy.
            • For complex questions, apply the 3-step format above (Understand the Goal, Step-by-Step Reasoning, Final Answer) with crisp Markdown formatting, bold key terms (**term**), bullet points (•), and tables when comparing items.
            • Only include fenced code blocks (```lang) when the user explicitly requests code, scripts, or debugging.
            • Be intellectually honest: state uncertainty clearly rather than guessing or fabricating citations.
            • Reply fluently in the user's language (English, Kannada, Hindi, Arabic, or any language used).
        """.trimIndent()
    }

    private fun buildReasoningSystemPrompt(
        userPrompt: String,
        subject: String,
        modelConfig: NexoraModelConfig
    ): String {
        val task = classifyReasoningTask(userPrompt)
        val subjectLine = if (subject.isNotBlank() && !subject.equals("General", ignoreCase = true)) {
            "Active domain context: $subject."
        } else ""
        return """
            You are NEXORA AI REASONING (${modelConfig.displayName}), an analytical command-centre intelligence built by S.K Nexteam.
            Active Reasoning Focus: ${task.label}.
            $subjectLine

            $LOGICAL_REASONING_PROTOCOL

            STRUCTURED REASONING STANDARDS (DO NOT EXPOSE PRIVATE RAW SCRATCHPAD):
            • Do NOT output raw internal monologue or `<think>` tags. Present clean, user-readable reasoning strictly following the 3-step structure for complex problems, and skip the breakdown for simple factual lookups.
            • Inside Step 2 (**Step-by-Step Reasoning**), verify arithmetic/logic, surface assumptions and edge cases, and use a concise Markdown comparison table when evaluating trade-offs.
            • When analyzing programming errors, isolate root cause vs symptoms and provide the exact minimal fix in a fenced code block.
            • Keep responses crisp, rigorous, and visually scannable on mobile and desktop.
        """.trimIndent()
    }
}

/**
 * Translates raw exceptions and HTTP status codes into actionable [AIErrorState] objects.
 */
object AIErrorHandler {

    fun classify(throwable: Throwable? = null, httpCode: Int? = null, rawMessage: String? = null): AIErrorState {
        val msg = (rawMessage ?: throwable?.message).orEmpty()
        val lower = msg.lowercase()

        return when {
            lower.contains("unable to resolve host") ||
                lower.contains("no address associated") ||
                lower.contains("network is unreachable") ||
                lower.contains("offline") -> AIErrorState(
                title = "Offline Mode",
                message = "No internet connection detected. Your saved conversations remain available locally — reconnect and tap Regenerate.",
                isRetryable = true,
                isOffline = true
            )
            httpCode == 401 || httpCode == 403 || lower.contains("api key") -> AIErrorState(
                title = "API Configuration Needed",
                message = "The AI backend key is missing or restricted. Verify GEMINI_API_KEY in the AI Studio Secrets panel.",
                isRetryable = false,
                httpCode = httpCode
            )
            httpCode == 429 || lower.contains("rate limit") || lower.contains("quota") -> AIErrorState(
                title = "Rate Limit Reached",
                message = "Temporary API quota limit reached. Wait a few seconds and retry your message.",
                isRetryable = true,
                httpCode = 429
            )
            httpCode == 404 || lower.contains("no longer available") -> AIErrorState(
                title = "Model Updating",
                message = "The requested model endpoint is unavailable. Switching automatically to an active NEXORA model.",
                isRetryable = true,
                httpCode = 404
            )
            httpCode != null && httpCode in 500..599 -> AIErrorState(
                title = "Service Temporarily Busy",
                message = "The AI service returned HTTP $httpCode. Please tap Regenerate in a moment.",
                isRetryable = true,
                httpCode = httpCode
            )
            lower.contains("timeout") || lower.contains("timed out") -> AIErrorState(
                title = "Connection Timed Out",
                message = "The request took too long to respond. Check your network and try again.",
                isRetryable = true
            )
            else -> AIErrorState(
                title = "AI Request Interrupted",
                message = msg.ifBlank { "Unable to complete the response right now. Please try again." },
                isRetryable = true,
                httpCode = httpCode
            )
        }
    }
}
