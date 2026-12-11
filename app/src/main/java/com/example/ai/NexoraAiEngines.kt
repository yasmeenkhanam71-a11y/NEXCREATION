package com.example.ai

import com.example.data.api.NexoraAiClient
import com.example.data.api.NexoraAiContent
import com.example.data.api.NexoraAiGenerationConfig
import com.example.data.api.NexoraAiInlineData
import com.example.data.api.NexoraAiPart
import com.example.data.api.NexoraAiRequest
import com.example.data.api.NexoraAiTool
import com.example.data.local.entity.ChatConversationEntity
import com.example.data.local.entity.ChatMessageEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

/**
 * Builds strictly alternating user <-> model conversation contexts while stripping
 * transient placeholders, internal tags, and duplicate tail user messages.
 */
object ContextManager {

    private const val MAX_CONTEXT_MESSAGES = 12
    private const val MAX_HISTORY_MSG_CHARS = 2200

    fun buildContext(
        history: List<ChatMessageEntity>,
        currentUserMessage: String,
        currentImageBase64: String? = null
    ): List<NexoraAiContent> {
        val cleaned = history
            .filter { it.status != "SENDING" && (it.content.isNotBlank() || !it.imageBase64.isNullOrBlank()) }
            .takeLast(MAX_CONTEXT_MESSAGES)
            .toMutableList()

        if (cleaned.lastOrNull()?.role == "user" &&
            cleaned.last().content.trim() == currentUserMessage.trim()
        ) {
            cleaned.removeAt(cleaned.lastIndex)
        }

        val contents = mutableListOf<NexoraAiContent>()
        for (msg in cleaned) {
            val role = if (msg.role == "user") "user" else "model"
            val parts = mutableListOf<NexoraAiPart>()
            if (!msg.imageBase64.isNullOrBlank()) {
                val b64 = msg.imageBase64.substringAfter("base64,", msg.imageBase64)
                parts.add(NexoraAiPart(inlineData = NexoraAiInlineData(mimeType = "image/jpeg", data = b64)))
            }
            val cleanText = msg.content
                .replace(Regex("""<think>[\s\S]*?</think>"""), "")
                .substringBefore("[OFFICE_DOC:")
                .trim()
                .let { if (it.length > MAX_HISTORY_MSG_CHARS) it.take(MAX_HISTORY_MSG_CHARS) + "…" else it }
            if (cleanText.isNotBlank()) {
                parts.add(NexoraAiPart(text = cleanText))
            }
            if (parts.isEmpty()) continue

            val prev = contents.lastOrNull()
            if (prev != null && prev.role == role) {
                contents[contents.lastIndex] = prev.copy(parts = prev.parts + parts)
            } else {
                contents.add(NexoraAiContent(role = role, parts = parts))
            }
        }

        val currentParts = mutableListOf<NexoraAiPart>()
        if (!currentImageBase64.isNullOrBlank()) {
            val b64 = currentImageBase64.substringAfter("base64,", currentImageBase64)
            currentParts.add(NexoraAiPart(inlineData = NexoraAiInlineData(mimeType = "image/jpeg", data = b64)))
        }
        if (currentUserMessage.isNotBlank()) {
            currentParts.add(NexoraAiPart(text = currentUserMessage.trim()))
        }
        if (currentParts.isNotEmpty()) {
            val prev = contents.lastOrNull()
            if (prev != null && prev.role == "user") {
                contents[contents.lastIndex] = prev.copy(parts = prev.parts + currentParts)
            } else {
                contents.add(NexoraAiContent(role = "user", parts = currentParts))
            }
        }

        return contents
    }
}

/**
 * Manages active streaming coroutine lifecycles with clean cancellation support.
 */
class StreamingManager {
    private var activeJob: Job? = null

    val isActive: Boolean
        get() = activeJob?.isActive == true

    fun launchStream(scope: CoroutineScope, block: suspend CoroutineScope.() -> Unit): Job {
        activeJob?.cancel()
        val job = scope.launch(block = block)
        activeJob = job
        return job
    }

    fun cancel() {
        activeJob?.cancel()
        activeJob = null
    }
}

/**
 * Conversational AI Chat execution engine.
 */
class ChatEngine {
    fun buildRequest(
        modelConfig: NexoraModelConfig,
        history: List<ChatMessageEntity>,
        userPrompt: String,
        imageBase64: String? = null,
        subject: String = "General",
        enableWebSearch: Boolean = false,
        enableMaps: Boolean = false,
        customSystemPrompt: String? = null
    ): NexoraAiRequest {
        val systemText = customSystemPrompt ?: PromptManager.buildSystemPrompt(
            mode = NexoraIntelligenceMode.AI_CHAT,
            userPrompt = userPrompt,
            subject = subject,
            modelConfig = modelConfig
        )
        val tools = buildList {
            if (enableWebSearch) add(NexoraAiTool(googleSearch = emptyMap()))
            if (enableMaps) add(NexoraAiTool(googleMaps = emptyMap()))
        }
        return NexoraAiRequest(
            contents = ContextManager.buildContext(history, userPrompt, imageBase64),
            systemInstruction = NexoraAiContent(parts = listOf(NexoraAiPart(text = systemText))),
            tools = tools.ifEmpty { null },
            generationConfig = NexoraAiGenerationConfig(
                temperature = 0.55f,
                topP = 0.92f,
                topK = 40,
                maxOutputTokens = 4096,
                thinkingConfig = com.example.data.api.NexoraAiThinkingConfig(
                    includeThoughts = false,
                    thinkingBudget = 0
                )
            )
        )
    }

    fun stream(
        modelConfig: NexoraModelConfig,
        history: List<ChatMessageEntity>,
        userPrompt: String,
        imageBase64: String? = null,
        subject: String = "General",
        enableWebSearch: Boolean = false,
        enableMaps: Boolean = false,
        customSystemPrompt: String? = null
    ): Flow<String> {
        val req = buildRequest(
            modelConfig = modelConfig,
            history = history,
            userPrompt = userPrompt,
            imageBase64 = imageBase64,
            subject = subject,
            enableWebSearch = enableWebSearch,
            enableMaps = enableMaps,
            customSystemPrompt = customSystemPrompt
        )
        return NexoraAiClient.streamGenerate(req, model = modelConfig.endpointModel)
    }
}

/**
 * Structured AI Reasoning execution engine for complex multi-step analysis,
 * math/logic proofs, comparative decisions, debugging, and project planning.
 */
class ReasoningEngine {
    fun buildRequest(
        modelConfig: NexoraModelConfig,
        history: List<ChatMessageEntity>,
        userPrompt: String,
        imageBase64: String? = null,
        subject: String = "General",
        enableWebSearch: Boolean = false,
        enableMaps: Boolean = false,
        customSystemPrompt: String? = null
    ): NexoraAiRequest {
        val reasoningPrompt = PromptManager.buildSystemPrompt(
            mode = NexoraIntelligenceMode.AI_REASONING,
            userPrompt = userPrompt,
            subject = subject,
            modelConfig = modelConfig
        )
        val systemText = if (!customSystemPrompt.isNullOrBlank()) {
            "$customSystemPrompt\n\n$reasoningPrompt"
        } else {
            reasoningPrompt
        }
        val tools = buildList {
            if (enableWebSearch) add(NexoraAiTool(googleSearch = emptyMap()))
            if (enableMaps) add(NexoraAiTool(googleMaps = emptyMap()))
        }
        return NexoraAiRequest(
            contents = ContextManager.buildContext(history, userPrompt, imageBase64),
            systemInstruction = NexoraAiContent(parts = listOf(NexoraAiPart(text = systemText))),
            tools = tools.ifEmpty { null },
            generationConfig = NexoraAiGenerationConfig(
                temperature = 0.30f,
                topP = 0.90f,
                topK = 40,
                maxOutputTokens = 8192,
                thinkingConfig = com.example.data.api.NexoraAiThinkingConfig(
                    includeThoughts = false,
                    thinkingBudget = 1024
                )
            )
        )
    }

    fun stream(
        modelConfig: NexoraModelConfig,
        history: List<ChatMessageEntity>,
        userPrompt: String,
        imageBase64: String? = null,
        subject: String = "General",
        enableWebSearch: Boolean = false,
        enableMaps: Boolean = false,
        customSystemPrompt: String? = null
    ): Flow<String> {
        val req = buildRequest(
            modelConfig = modelConfig,
            history = history,
            userPrompt = userPrompt,
            imageBase64 = imageBase64,
            subject = subject,
            enableWebSearch = enableWebSearch,
            enableMaps = enableMaps,
            customSystemPrompt = customSystemPrompt
        )
        return NexoraAiClient.streamGenerate(req, model = modelConfig.endpointModel)
    }
}

/**
 * Primary [AIService] orchestrator coordinating [ChatEngine], [ReasoningEngine],
 * [ModelManager], and [StreamingManager].
 */
class NexoraAIService(
    private val chatEngine: ChatEngine = ChatEngine(),
    private val reasoningEngine: ReasoningEngine = ReasoningEngine(),
    val streamingManager: StreamingManager = StreamingManager()
) : AIService {

    override fun streamResponse(
        mode: NexoraIntelligenceMode,
        modelId: String,
        history: List<ChatMessageEntity>,
        userPrompt: String,
        imageBase64: String?,
        subject: String,
        enableWebSearch: Boolean,
        enableMaps: Boolean,
        customSystemPrompt: String?
    ): Flow<String> {
        val config = activeModelConfig(modelId)
        return when (mode) {
            NexoraIntelligenceMode.AI_CHAT -> chatEngine.stream(
                modelConfig = config,
                history = history,
                userPrompt = userPrompt,
                imageBase64 = imageBase64,
                subject = subject,
                enableWebSearch = enableWebSearch,
                enableMaps = enableMaps,
                customSystemPrompt = customSystemPrompt
            )
            NexoraIntelligenceMode.AI_REASONING -> reasoningEngine.stream(
                modelConfig = config,
                history = history,
                userPrompt = userPrompt,
                imageBase64 = imageBase64,
                subject = subject,
                enableWebSearch = enableWebSearch,
                enableMaps = enableMaps,
                customSystemPrompt = customSystemPrompt
            )
        }
    }

    override fun cancelActiveStream() {
        streamingManager.cancel()
    }

    override fun activeModelConfig(modelId: String): NexoraModelConfig = ModelManager.resolve(modelId)
}

/**
 * Pure business-logic helper for conversation search, sorting (pinned first),
 * mode preservation, and renaming across Android & Desktop targets.
 */
object ConversationManager {

    fun filterAndSort(
        conversations: List<ChatConversationEntity>,
        query: String = "",
        modeFilter: String? = null,
        pinnedOnly: Boolean = false
    ): List<ChatConversationEntity> {
        val q = query.trim()
        return conversations
            .filter { conv ->
                val matchesPin = !pinnedOnly || conv.isFavorite
                val matchesMode = modeFilter.isNullOrBlank() || conv.mode.equals(modeFilter, ignoreCase = true)
                val matchesQuery = q.isBlank() ||
                    conv.title.contains(q, ignoreCase = true) ||
                    conv.subject.contains(q, ignoreCase = true) ||
                    conv.mode.contains(q, ignoreCase = true)
                matchesPin && matchesMode && matchesQuery
            }
            .sortedWith(
                compareByDescending<ChatConversationEntity> { it.isFavorite }
                    .thenByDescending { it.updatedAt }
            )
    }

    fun sanitizeTitle(rawTitle: String, fallback: String = "NEXORA Chat"): String {
        val cleaned = rawTitle.replace(Regex("""\s+"""), " ").trim()
        return if (cleaned.isBlank()) fallback else cleaned.take(60)
    }

    fun deriveTitleFromPrompt(prompt: String, mode: NexoraIntelligenceMode): String {
        val cleaned = prompt.replace(Regex("""\s+"""), " ").trim()
        if (cleaned.isBlank()) {
            return if (mode == NexoraIntelligenceMode.AI_REASONING) "NEXORA Reasoning" else "NEXORA Chat"
        }
        return if (cleaned.length <= 36) cleaned else cleaned.take(36).trimEnd() + "…"
    }
}
