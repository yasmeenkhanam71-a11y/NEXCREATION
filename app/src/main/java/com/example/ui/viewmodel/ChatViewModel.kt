package com.example.ui.viewmodel

import android.graphics.Bitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.AIErrorHandler
import com.example.ai.ConversationManager
import com.example.ai.ModelManager
import com.example.ai.NexoraAIService
import com.example.ai.NexoraIntelligenceMode
import com.example.ai.PromptManager
import com.example.data.api.IntelligentAiEngine
import com.example.data.local.entity.ChatConversationEntity
import com.example.data.local.entity.ChatMessageEntity
import com.example.data.model.CachedStudyMaterial
import com.example.data.model.CognitivePerspective
import com.example.data.model.ConsensusReport
import com.example.data.model.FlashcardDeck
import com.example.data.model.FlashcardItem
import com.example.data.model.FlashcardMastery
import com.example.data.model.GeneratedQuiz
import com.example.data.model.LearningPath
import com.example.data.model.MindGraphNode
import com.example.data.repository.AiRepository
import com.example.data.repository.AuthRepository
import com.example.data.repository.ChatRepository
import com.example.data.repository.ChatbotRole
import com.example.data.repository.FlashcardRepository
import com.example.data.repository.LearningPathRepository
import com.example.data.repository.QuizRepository
import com.example.data.repository.StudyMaterialRepository
import com.example.service.VoiceManager
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import com.example.util.ImagePromptExpander

data class AutoOption(
    val title: String,
    val command: String,
    val icon: String
)

data class ChatUiState(
    val currentConversationId: Long? = null,
    val conversationTitle: String = "NEXORA AI",
    val mode: String = "CHAT", // "CHAT", "STUDY", "AGENT", "VOICE_TUTOR"
    val subject: String = "General",
    val studyLevel: String = "High School",
    val studyMethod: String = "STEP_BY_STEP", // "STEP_BY_STEP", "SOCRATIC", "QUIZ", "EXAM_PREP", "FEYNMAN", "ESSAY_FEEDBACK", "LANGUAGE_IMMERSION"
    val customStudyGoal: String = "",
    val unlimitedCreditEnabled: Boolean = true,
    val isStreaming: Boolean = false,
    val streamingChunk: String = "",
    val attachedImageBitmap: Bitmap? = null,
    val attachedImageBase64: String? = null,
    val attachedFileName: String? = null,
    val searchQuery: String = "",
    val editingMessageId: Long? = null,
    val editingText: String = "",
    val errorBanner: String? = null,
    
    // Model Selection & Tools
    val selectedModel: String = "nexora-smart", // Fast-first default; switch to "nexora-reasoning" anytime for deep reasoning
    val enableGoogleSearch: Boolean = false,
    val enableGoogleMaps: Boolean = false,
    val selectedRole: ChatbotRole? = null,

    // Voice-to-Voice & Hands-Free Continuous Tutoring configuration
    val voiceTutorAutoSpeak: Boolean = true,
    val voiceTutorHandsFree: Boolean = true,
    val voiceTutorLanguage: String = "en-US",
    val voiceTutorPitch: Float = 1.0f,
    val voiceTutorSpeed: Float = 1.0f,
    val voiceTutorPersona: String = "Prof. Nova (STEM & Reasoning)",

    // AI Quiz Generator from Chat History
    val isGeneratingQuiz: Boolean = false,
    val activeQuiz: GeneratedQuiz? = null,
    val showQuizDialog: Boolean = false,

    // AI Interactive Flashcards from Chat History
    val isGeneratingFlashcards: Boolean = false,
    val activeFlashcardDeck: FlashcardDeck? = null,
    val showFlashcardsDialog: Boolean = false,
    val flashcardError: String? = null,
    val selectedFlashcardCount: Int = 10,
    val selectedFlashcardFocus: String = "Balanced",

    // Step-by-Step Learning Path Generator
    val isGeneratingLearningPath: Boolean = false,
    val activeLearningPath: LearningPath? = null,
    val learningPathSubjectFilter: String = "All",

    // Offline Study Material Caching & Vault
    val cachedMaterialsSearchQuery: String = "",
    val selectedCachedSubject: String = "All",
    val selectedStudyMaterial: CachedStudyMaterial? = null,

    // Automatic Context-Aware Suggested Options
    val autoSuggestedOptions: List<AutoOption> = listOf(
        AutoOption("🔬 Explain Quantum Physics", "Explain quantum physics and superposition in simple terms", "🔬"),
        AutoOption("💡 In-Depth Concept Breakdown", "Provide an in-depth, clear explanation of the fundamental laws of energy", "💡"),
        AutoOption("🎨 Generate Cyberpunk Image", "Generate an image of a futuristic neon cyberpunk metropolis", "🎨"),
        AutoOption("🎵 Compose Lo-Fi Music", "Generate lo-fi chill study beats with warm Rhodes piano", "🎵"),
        AutoOption("🧠 Quiz Me on History", "Quiz me on world history with 3 multiple choice questions", "🧠")
    ),

    // World's Best Cognitive Thinking Engine & Groundbreaking Features
    val deepThinkingEnabled: Boolean = false,
    val isThinking: Boolean = false,
    val currentThinkingStep: String = "",
    val activeMindGraphNodes: List<MindGraphNode>? = null,
    val activeMindGraphTopic: String? = null,
    val showMindGraphDialog: Boolean = false,
    val activeConsensusReport: ConsensusReport? = null,
    val showConsensusDialog: Boolean = false,
    val activePerspective: CognitivePerspective = CognitivePerspective.BALANCED,
    val isTransformingPerspective: Boolean = false,
    val showUpgradeDialog: Boolean = false,
    val upgradeReason: String? = null,
    val chatCycleProgress: Int = 0,
    val creditNotice: String? = null,
    val inputMode: String = "CHAT", // "CHAT" or "IMAGE"
    val intelligenceMode: NexoraIntelligenceMode = NexoraIntelligenceMode.AI_CHAT
)

class ChatViewModel(
    private val chatRepository: ChatRepository,
    val aiRepository: AiRepository,
    val voiceManager: VoiceManager,
    val quizRepository: QuizRepository? = null,
    val learningPathRepository: LearningPathRepository? = null,
    val studyMaterialRepository: StudyMaterialRepository? = null,
    val authRepository: AuthRepository? = null,
    val flashcardRepository: FlashcardRepository? = null
) : ViewModel() {

    private val _currentUserId = MutableStateFlow<Long?>(null)

    private val _uiState = MutableStateFlow(ChatUiState())
    val uiState: StateFlow<ChatUiState> = _uiState.asStateFlow()

    private var streamingJob: Job? = null
    private val nexoraAIService: NexoraAIService = NexoraAIService()

    // Conversations Flow for current user
    val conversations: StateFlow<List<ChatConversationEntity>> = _currentUserId
        .flatMapLatest { userId ->
            if (userId != null) chatRepository.getConversations(userId) else flowOf(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Favorite Conversations Flow
    val favoriteConversations: StateFlow<List<ChatConversationEntity>> = _currentUserId
        .flatMapLatest { userId ->
            if (userId != null) chatRepository.getFavoriteConversations(userId) else flowOf(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Messages Flow for current conversation
    private val _currentConversationIdFlow = MutableStateFlow<Long?>(null)
    val currentMessages: StateFlow<List<ChatMessageEntity>> = _currentConversationIdFlow
        .flatMapLatest { convId ->
            if (convId != null) chatRepository.getMessages(convId) else flowOf(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Saved Quizzes Flow for current user
    val savedQuizzes: StateFlow<List<GeneratedQuiz>> = _currentUserId
        .flatMapLatest { userId ->
            if (userId != null && quizRepository != null) {
                quizRepository.getQuizzesForUser(userId)
            } else {
                flowOf(emptyList())
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Saved Flashcard Decks Flow for current user
    val savedFlashcardDecks: StateFlow<List<FlashcardDeck>> = _currentUserId
        .flatMapLatest { userId ->
            if (userId != null && flashcardRepository != null) {
                flashcardRepository.getDecksForUser(userId)
            } else {
                flowOf(emptyList())
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Saved Learning Paths Flow for current user
    val userLearningPaths: StateFlow<List<LearningPath>> = _currentUserId
        .flatMapLatest { userId ->
            if (userId != null && learningPathRepository != null) {
                learningPathRepository.getLearningPathsForUser(userId)
            } else {
                flowOf(emptyList())
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Cached Offline Study Materials Flow for current user
    val cachedStudyMaterials: StateFlow<List<CachedStudyMaterial>> = _currentUserId
        .flatMapLatest { userId ->
            if (userId != null && studyMaterialRepository != null) {
                studyMaterialRepository.getAllCachedMaterials(userId)
            } else {
                flowOf(emptyList())
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Favorite Study Materials Flow
    val favoriteStudyMaterials: StateFlow<List<CachedStudyMaterial>> = _currentUserId
        .flatMapLatest { userId ->
            if (userId != null && studyMaterialRepository != null) {
                studyMaterialRepository.getFavoriteMaterials(userId)
            } else {
                flowOf(emptyList())
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        viewModelScope.launch {
            authRepository?.currentUser?.collect { user ->
                if (user != null && _currentUserId.value != user.id) {
                    setUserId(user.id)
                }
            }
        }
        viewModelScope.launch {
            authRepository?.chatMessageCountInCycle?.collect { count ->
                _uiState.update { it.copy(chatCycleProgress = count) }
            }
        }
        // Collect voice recognized speech to update chat input
        viewModelScope.launch {
            voiceManager.recognizedText.collect { text ->
                if (text.isNotBlank()) {
                    _uiState.update { it.copy(editingText = text) }
                }
            }
        }
    }

    fun dismissCreditNotice() {
        _uiState.update { it.copy(creditNotice = null) }
    }

    fun dismissUpgradeDialog() {
        _uiState.update { it.copy(showUpgradeDialog = false) }
    }

    fun showUpgradeNotification(reason: String? = null) {
        _uiState.update {
            it.copy(
                showUpgradeDialog = true,
                upgradeReason = reason
            )
        }
    }

    fun setUserId(userId: Long?) {
        if (_currentUserId.value != userId) {
            _currentUserId.value = userId
            _uiState.value = _uiState.value.copy(currentConversationId = null)
            _currentConversationIdFlow.value = null
        }
    }

    fun selectModel(model: String) {
        val cfg = ModelManager.resolve(model)
        _uiState.value = _uiState.value.copy(
            selectedModel = model,
            intelligenceMode = if (_uiState.value.mode == "CHAT" || _uiState.value.mode == "REASONING") {
                cfg.recommendedMode
            } else {
                _uiState.value.intelligenceMode
            },
            deepThinkingEnabled = cfg.recommendedMode == NexoraIntelligenceMode.AI_REASONING
        )
    }

    fun selectIntelligenceMode(mode: NexoraIntelligenceMode) {
        val prevState = _uiState.value
        val nextStoredMode = if (prevState.mode == "STUDY" || prevState.mode == "AGENT") {
            prevState.mode
        } else {
            mode.id
        }
        _uiState.value = prevState.copy(
            intelligenceMode = mode,
            mode = nextStoredMode,
            deepThinkingEnabled = mode == NexoraIntelligenceMode.AI_REASONING,
            inputMode = "CHAT"
        )
        val convId = prevState.currentConversationId
        val userId = _currentUserId.value
        if (convId != null && userId != null && (nextStoredMode == "CHAT" || nextStoredMode == "REASONING")) {
            viewModelScope.launch {
                chatRepository.updateConversationMode(convId, userId, nextStoredMode)
            }
        }
    }

    fun renameConversation(conversationId: Long, newTitle: String) {
        val userId = _currentUserId.value ?: return
        val sanitized = ConversationManager.sanitizeTitle(newTitle)
        viewModelScope.launch {
            chatRepository.updateConversationTitle(conversationId, userId, sanitized)
            if (_uiState.value.currentConversationId == conversationId) {
                _uiState.update { it.copy(conversationTitle = sanitized) }
            }
        }
    }

    fun clearCurrentConversation() {
        val convId = _uiState.value.currentConversationId ?: return
        stopStreaming()
        viewModelScope.launch {
            chatRepository.clearConversationMessages(convId)
            _uiState.update { it.copy(errorBanner = null, streamingChunk = "") }
        }
    }

    fun setInputMode(mode: String) {
        _uiState.update { it.copy(inputMode = mode) }
    }

    fun toggleGoogleSearch() {
        _uiState.value = _uiState.value.copy(enableGoogleSearch = !_uiState.value.enableGoogleSearch)
    }

    fun toggleGoogleMaps() {
        _uiState.value = _uiState.value.copy(enableGoogleMaps = !_uiState.value.enableGoogleMaps)
    }

    fun selectChatbotRole(role: ChatbotRole?) {
        _uiState.value = _uiState.value.copy(selectedRole = role)
    }

    fun selectConversation(conversationId: Long) {
        val userId = _currentUserId.value ?: return
        viewModelScope.launch {
            val conv = chatRepository.getConversation(conversationId, userId)
            if (conv != null) {
                val restoredIntelligenceMode = NexoraIntelligenceMode.fromStoredMode(conv.mode)
                _uiState.value = _uiState.value.copy(
                    currentConversationId = conv.id,
                    conversationTitle = conv.title,
                    mode = conv.mode,
                    intelligenceMode = restoredIntelligenceMode,
                    deepThinkingEnabled = restoredIntelligenceMode == NexoraIntelligenceMode.AI_REASONING,
                    subject = conv.subject,
                    errorBanner = null
                )
                _currentConversationIdFlow.value = conv.id
            }
        }
    }

    fun startNewChat(mode: String = _uiState.value.intelligenceMode.id, subject: String = "General") {
        val userId = _currentUserId.value ?: return
        viewModelScope.launch {
            val resolvedIntelligenceMode = NexoraIntelligenceMode.fromStoredMode(mode)
            val title = when (mode) {
                "STUDY" -> "$subject Tutor"
                "AGENT" -> "AI Agent Workflow"
                "REASONING" -> "NEXORA Reasoning"
                else -> "NEXORA Chat"
            }
            val id = chatRepository.createConversation(userId, title, mode, subject)
            _uiState.value = _uiState.value.copy(
                currentConversationId = id,
                conversationTitle = title,
                mode = mode,
                intelligenceMode = resolvedIntelligenceMode,
                deepThinkingEnabled = resolvedIntelligenceMode == NexoraIntelligenceMode.AI_REASONING,
                subject = subject,
                attachedImageBitmap = null,
                attachedImageBase64 = null,
                attachedFileName = null,
                editingMessageId = null,
                editingText = "",
                errorBanner = null
            )
            _currentConversationIdFlow.value = id
        }
    }

    fun setMode(mode: String, subject: String = "General") {
        val intelligence = NexoraIntelligenceMode.fromStoredMode(mode)
        _uiState.value = _uiState.value.copy(
            mode = mode,
            subject = subject,
            intelligenceMode = intelligence,
            deepThinkingEnabled = intelligence == NexoraIntelligenceMode.AI_REASONING
        )
    }

    fun setStudyLevel(level: String) {
        _uiState.value = _uiState.value.copy(studyLevel = level)
    }

    fun setStudyMethod(method: String) {
        _uiState.value = _uiState.value.copy(studyMethod = method)
    }

    fun setCustomStudyGoal(goal: String) {
        _uiState.value = _uiState.value.copy(customStudyGoal = goal)
    }

    fun toggleUnlimitedCredits(enabled: Boolean? = null) {
        val current = _uiState.value.unlimitedCreditEnabled
        _uiState.value = _uiState.value.copy(unlimitedCreditEnabled = enabled ?: !current)
    }

    fun configureStudySession(
        subject: String,
        level: String,
        method: String = "STEP_BY_STEP",
        goal: String = ""
    ) {
        _uiState.value = _uiState.value.copy(
            mode = "STUDY",
            subject = subject,
            studyLevel = level,
            studyMethod = method,
            customStudyGoal = goal
        )
    }

    fun attachImage(bitmap: Bitmap, base64: String, fileName: String = "image.jpg") {
        _uiState.value = _uiState.value.copy(
            attachedImageBitmap = bitmap,
            attachedImageBase64 = base64,
            attachedFileName = fileName
        )
    }

    fun removeAttachment() {
        _uiState.value = _uiState.value.copy(
            attachedImageBitmap = null,
            attachedImageBase64 = null,
            attachedFileName = null
        )
    }

    fun sendMessage(text: String) {
        val trimmed = text.trim()
        val imageBase64 = _uiState.value.attachedImageBase64
        val fileName = _uiState.value.attachedFileName
        val userId = _currentUserId.value ?: return

        if (trimmed.isBlank() && imageBase64 == null) return

        // Credit check: 150 limit for all regular accounts, unlimited for secret admin
        if (authRepository != null && !authRepository.hasAvailableCredits()) {
            _uiState.value = _uiState.value.copy(
                showUpgradeDialog = true,
                upgradeReason = "You have reached your 150 credits quota. Upgrade to NEXORA Pro to unlock unlimited deep reasoning, office document generators, and frontier models!"
            )
            return
        }

        // 5 chats 1 credit loose (deduct 1 credit every 5 chats)
        viewModelScope.launch {
            val result = authRepository?.recordChatMessageAndDeductCredit()
            if (result != null) {
                val (_, creditDeducted, count) = result
                _uiState.value = _uiState.value.copy(chatCycleProgress = count)
                if (creditDeducted) {
                    val remaining = authRepository.currentUser.value?.credits ?: 0
                    _uiState.value = _uiState.value.copy(
                        creditNotice = "1 credit loose (5 chats completed). Remaining credits: $remaining"
                    )
                }
            }
        }

        viewModelScope.launch {
            var convId = _uiState.value.currentConversationId
            if (convId == null) {
                val initialTitle = if (trimmed.isNotBlank()) trimmed.take(28) + "..." else "Image Analysis"
                convId = chatRepository.createConversation(
                    userId = userId,
                    title = initialTitle,
                    mode = _uiState.value.mode,
                    subject = _uiState.value.subject
                )
                _uiState.value = _uiState.value.copy(
                    currentConversationId = convId,
                    conversationTitle = initialTitle
                )
                _currentConversationIdFlow.value = convId
            } else if (currentMessages.value.isEmpty() && trimmed.isNotBlank()) {
                val newTitle = trimmed.take(28) + "..."
                chatRepository.updateConversationTitle(convId, userId, newTitle)
                _uiState.value = _uiState.value.copy(conversationTitle = newTitle)
            }

            // Insert User Message
            val userMsg = ChatMessageEntity(
                conversationId = convId,
                role = "user",
                content = trimmed,
                imageBase64 = imageBase64,
                fileName = fileName,
                status = "SUCCESS"
            )
            chatRepository.addMessage(userMsg)

            // Clear input attachment
            removeAttachment()
            voiceManager.clearRecognizedText()

            // Start AI Streaming
            executeAiStream(convId, userId, trimmed, imageBase64)
        }
    }

    private fun executeAiStream(convId: Long, userId: Long, userPrompt: String, imageBase64: String?) {
        streamingJob?.cancel()
        streamingJob = viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isStreaming = true, streamingChunk = "", errorBanner = null)
            val history = chatRepository.getMessagesSync(convId)

            // Media generation studios removed — handle all chat requests via Nexora Smart AI text/prompt reasoning
            val wantsImage = false
            val isMusicRequest = false
            val isVideoRequest = false

            val aiMessage = ChatMessageEntity(
                conversationId = convId,
                role = "model",
                content = "",
                status = "SENDING"
            )
            val aiMsgId = chatRepository.addMessage(aiMessage)
            val fullAccumulated = StringBuilder()

            try {
                if (wantsImage) {
                    val expanded = ImagePromptExpander.expand(userPrompt)

                    // If request is unclear, ask one short clarifying question before generating
                    if (expanded.isUnclear) {
                        val clarifying = expanded.clarifyingQuestion ?: "What subject or theme would you like me to design for your ${expanded.outputType}?"
                        chatRepository.updateMessage(
                            aiMessage.copy(
                                id = aiMsgId,
                                content = "🤔 **Quick Clarification:**\n\n$clarifying",
                                status = "SUCCESS"
                            )
                        )
                        _uiState.update {
                            it.copy(
                                isStreaming = false,
                                autoSuggestedOptions = listOf(
                                    AutoOption("Nexora AI Logo", "Design a modern 3D logo for an AI company named Nexora AI", "✨"),
                                    AutoOption("Robot in Mumbai", "Create a photo of a futuristic robot in Mumbai at sunset", "🎨"),
                                    AutoOption("Cloud Castle", "Draw a fantasy castle floating above clouds, ultra detailed", "🏰")
                                )
                            )
                        }
                        return@launch
                    }

                    // Generate image with the expanded 8-dimension prompt via Nexora Smart AI Image
                    val result = aiRepository.generateImageWithOutput(
                        prompt = expanded.fullExpandedPrompt,
                        aspectRatio = "1:1",
                        imageSize = "1K",
                        offlineSubject = userPrompt
                    )
                    val output = result.getOrNull()
                    if (output != null) {
                        val report = ImagePromptExpander.formatExpansionReport(expanded, output.model)
                        val extraText = if (!output.text.isNullOrBlank() && !output.text.contains("🎨")) "\n\n${output.text}" else ""
                        val finalMsg = "$report$extraText"

                        chatRepository.updateMessage(
                            aiMessage.copy(
                                id = aiMsgId,
                                content = finalMsg,
                                imageBase64 = output.dataUrl,
                                status = "SUCCESS"
                            )
                        )
                    } else {
                        val err = result.exceptionOrNull()?.localizedMessage ?: "Failed to generate image. Please verify your GEMINI_API_KEY in the Secrets panel."
                        chatRepository.updateMessage(
                            aiMessage.copy(
                                id = aiMsgId,
                                content = "⚠️ **Error generating image:** $err",
                                status = "ERROR"
                            )
                        )
                    }
                    _uiState.update {
                        it.copy(
                            isStreaming = false,
                            autoSuggestedOptions = computeAutomaticOptions(userPrompt, "Generated image")
                        )
                    }
                    return@launch
                }

                if (isMusicRequest) {
                    val promptText = userPrompt.replace(Regex("(?i)^(generate music for|create music for|generate music|create music|compose song|create a beat)"), "").trim().ifBlank { userPrompt }
                    val result = aiRepository.generateMusic(prompt = promptText, isShortClip = true)
                    val musicOk = result.isSuccess
                    val finalMsg = if (musicOk) {
                        "🎵 **Music generated (Nexora Music)**\n\n**Track theme:** *$promptText*\n\nOpen the Music Studio to play, save or share the track."
                    } else {
                        "⚠️ **Music generation failed**\n\n${result.exceptionOrNull()?.message ?: "Unknown error"}"
                    }
                    chatRepository.updateMessage(
                        aiMessage.copy(
                            id = aiMsgId,
                            content = finalMsg,
                            status = if (musicOk) "SUCCESS" else "ERROR"
                        )
                    )
                    _uiState.value = _uiState.value.copy(
                        autoSuggestedOptions = computeAutomaticOptions(userPrompt, finalMsg)
                    )
                    return@launch
                }

                if (isVideoRequest) {
                    val promptText = userPrompt.replace(Regex("(?i)^(generate video of|create video of|generate video|create video|animate this)"), "").trim().ifBlank { userPrompt }
                    val result = aiRepository.generateVideo(prompt = promptText)
                    val videoOk = result.isSuccess
                    val finalMsg = result.fold(
                        onSuccess = { path ->
                            "🎬 **Video generated (Nexora Video)**\n\n**Prompt:** *$promptText*\n\n• Saved to: `$path`"
                        },
                        onFailure = { err ->
                            "⚠️ **Video generation failed**\n\n${err.message ?: "Unknown error"}"
                        }
                    )
                    chatRepository.updateMessage(
                        aiMessage.copy(
                            id = aiMsgId,
                            content = finalMsg,
                            status = if (videoOk) "SUCCESS" else "ERROR"
                        )
                    )
                    _uiState.value = _uiState.value.copy(
                        autoSuggestedOptions = computeAutomaticOptions(userPrompt, finalMsg)
                    )
                    return@launch
                }

                // Office Document Suite Flow — ONLY trigger when user explicitly asks to create/export a downloadable file (PDF, DOCX, Excel, PPTX, etc.)
                val lower = userPrompt.lowercase()
                val hasFileExportVerb = Regex("(?i)\\b(generate|create|make|export|download|build|prepare|draft)\\b").containsMatchIn(userPrompt)
                val isBothPdfAndWord = (lower.contains("pdf") && (lower.contains("word") || lower.contains("docx") || lower.contains("doc"))) ||
                        lower.contains("pdf and word") || lower.contains("word and pdf")

                val isPdfRequest = (hasFileExportVerb && Regex("(?i)\\b(pdf|pdf file|pdf report|pdf document)\\b").containsMatchIn(userPrompt)) ||
                        lower.contains("as pdf") || lower.contains("in pdf")

                val isWordRequest = (hasFileExportVerb && Regex("(?i)\\b(word doc|word file|docx|word report|word document|ms word)\\b").containsMatchIn(userPrompt)) ||
                        lower.contains("as word") || lower.contains("as docx")

                val isExcelRequest = hasFileExportVerb && Regex("(?i)\\b(excel|spreadsheet|xlsx|csv)\\b").containsMatchIn(userPrompt)

                val isPptRequest = hasFileExportVerb && Regex("(?i)\\b(powerpoint|pptx|ppt|slide deck)\\b").containsMatchIn(userPrompt)

                val isInvoiceRequest = hasFileExportVerb && Regex("(?i)\\b(invoice|tax invoice|receipt)\\b").containsMatchIn(userPrompt)
                val isResumeRequest = hasFileExportVerb && Regex("(?i)\\b(resume|cv|curriculum vitae)\\b").containsMatchIn(userPrompt)
                val isContractRequest = hasFileExportVerb && Regex("(?i)\\b(nda|legal agreement|contract document)\\b").containsMatchIn(userPrompt)

                val isOfficeRequest = isBothPdfAndWord || isPdfRequest || isWordRequest || isExcelRequest || isPptRequest ||
                        isInvoiceRequest || isResumeRequest || isContractRequest ||
                        lower.contains("office tool") || lower.contains("office document")

                if (isOfficeRequest) {
                    val preferredDocType = when {
                        isInvoiceRequest -> com.example.service.OfficeDocType.INVOICE
                        isResumeRequest -> com.example.service.OfficeDocType.RESUME
                        isContractRequest -> com.example.service.OfficeDocType.CONTRACT
                        isExcelRequest -> com.example.service.OfficeDocType.EXCEL
                        isPptRequest -> com.example.service.OfficeDocType.POWERPOINT
                        isWordRequest && !isPdfRequest -> com.example.service.OfficeDocType.WORD
                        else -> com.example.service.OfficeDocType.PDF
                    }

                    _uiState.value = _uiState.value.copy(
                        isThinking = true,
                        currentThinkingStep = "📄 Synthesizing comprehensive ${preferredDocType.displayName} & Word suite..."
                    )

                    val suiteResult = com.example.service.OfficeDocumentGenerator.generateComprehensiveOfficeSuite(
                        aiRepository = aiRepository,
                        prompt = userPrompt,
                        preferredType = preferredDocType
                    )

                    _uiState.value = _uiState.value.copy(isThinking = false, currentThinkingStep = "")

                    chatRepository.updateMessage(
                        aiMessage.copy(
                            id = aiMsgId,
                            content = suiteResult.formattedMessage,
                            fileName = suiteResult.primaryArtifact.fileName,
                            status = "SUCCESS"
                        )
                    )

                    _uiState.value = _uiState.value.copy(
                        autoSuggestedOptions = listOf(
                            AutoOption("📄 Download PDF Document", "Download verified PDF document for this generation", "📄"),
                            AutoOption("📝 Open in Microsoft Word", "Export formatted Word (.docx) file", "📝"),
                            AutoOption("📊 Convert to Spreadsheet", "Generate an Excel table with metrics from this document", "📊"),
                            AutoOption("🔍 Detailed Deep-Dive", "Provide an exhaustive breakdown of the implementation roadmap", "🔍")
                        )
                    )
                    return@launch
                }

                // General Universal Q&A (AI CHAT) and Structured Reasoning (AI REASONING) Flow
                val customPrompt = _uiState.value.selectedRole?.systemInstruction
                val activeIntelligenceMode = _uiState.value.intelligenceMode
                val isReasoningMode = activeIntelligenceMode == NexoraIntelligenceMode.AI_REASONING || _uiState.value.deepThinkingEnabled
                val effectiveModel = if (isReasoningMode && (_uiState.value.selectedModel == "nexora-smart" || _uiState.value.selectedModel == "nexora-fast")) {
                    "nexora-reasoning"
                } else {
                    _uiState.value.selectedModel
                }

                if (isReasoningMode) {
                    val taskLabel = PromptManager.classifyReasoningTask(userPrompt).label
                    _uiState.value = _uiState.value.copy(
                        isThinking = true,
                        currentThinkingStep = "$taskLabel — structuring key steps & verification…"
                    )
                }

                var receivedFirstChunk = false
                val cleanHistory = history.filter { it.id != aiMsgId && it.status != "SENDING" }
                val streamFlow = if (_uiState.value.mode == "STUDY" || _uiState.value.mode == "AGENT") {
                    aiRepository.streamAiResponse(
                        userId = userId,
                        conversationMode = _uiState.value.mode,
                        subject = _uiState.value.subject,
                        studyLevel = _uiState.value.studyLevel,
                        history = cleanHistory,
                        userMessage = userPrompt,
                        imageBase64 = imageBase64,
                        selectedModel = effectiveModel,
                        enableGoogleSearch = _uiState.value.enableGoogleSearch,
                        enableGoogleMaps = _uiState.value.enableGoogleMaps,
                        customSystemPrompt = customPrompt,
                        studyMethod = _uiState.value.studyMethod,
                        customStudyGoal = _uiState.value.customStudyGoal,
                        unlimitedCreditEnabled = _uiState.value.unlimitedCreditEnabled,
                        deepThinkingEnabled = isReasoningMode
                    )
                } else {
                    nexoraAIService.streamResponse(
                        mode = if (isReasoningMode) NexoraIntelligenceMode.AI_REASONING else NexoraIntelligenceMode.AI_CHAT,
                        modelId = effectiveModel,
                        history = cleanHistory,
                        userPrompt = userPrompt,
                        imageBase64 = imageBase64,
                        subject = _uiState.value.subject,
                        enableWebSearch = _uiState.value.enableGoogleSearch,
                        enableMaps = _uiState.value.enableGoogleMaps,
                        customSystemPrompt = customPrompt
                    )
                }

                var lastUiEmitMs = 0L
                var lastDbFlushMs = 0L
                streamFlow.collect { chunk ->
                    val now = System.currentTimeMillis()
                    if (!receivedFirstChunk) {
                        receivedFirstChunk = true
                        _uiState.value = _uiState.value.copy(isThinking = false, currentThinkingStep = "")
                    }
                    fullAccumulated.append(chunk)
                    val currentText = fullAccumulated.toString()
                    if (now - lastUiEmitMs >= 35L || currentText.length <= 48) {
                        lastUiEmitMs = now
                        _uiState.value = _uiState.value.copy(streamingChunk = currentText)
                    }
                    // Batch SQLite disk writes (~450ms) instead of blocking on every single token chunk
                    if (now - lastDbFlushMs >= 450L) {
                        lastDbFlushMs = now
                        chatRepository.updateMessage(
                            aiMessage.copy(
                                id = aiMsgId,
                                content = currentText,
                                status = "SENDING"
                            )
                        )
                    }
                }
                _uiState.value = _uiState.value.copy(streamingChunk = fullAccumulated.toString())

                val finalContent = fullAccumulated.toString().ifBlank {
                    "⚠️ No response received. Please check your connection and tap Regenerate."
                }
                chatRepository.updateMessage(
                    aiMessage.copy(
                        id = aiMsgId,
                        content = finalContent,
                        status = if (finalContent.trimStart().startsWith("⚠️")) "ERROR" else "SUCCESS"
                    )
                )

                // Update auto-suggested options based on user prompt and AI response
                _uiState.value = _uiState.value.copy(
                    autoSuggestedOptions = computeAutomaticOptions(userPrompt, finalContent)
                )

                // Basic caching of recent tutor responses and study materials into Room
                if ((_uiState.value.mode == "STUDY" || _uiState.value.mode == "VOICE_TUTOR") && studyMaterialRepository != null) {
                    val materialTitle = if (userPrompt.isNotBlank()) userPrompt.take(40) else "${_uiState.value.subject} Study Session"
                    studyMaterialRepository.cacheStudyMaterial(
                        userId = userId,
                        conversationId = convId,
                        title = materialTitle,
                        subject = _uiState.value.subject,
                        topic = _uiState.value.customStudyGoal.ifBlank { _uiState.value.subject },
                        materialType = if (_uiState.value.studyMethod == "STEP_BY_STEP") "STEP_BY_STEP_DERIVATION" else "TUTOR_RESPONSE",
                        contentMarkdown = finalContent,
                        sourcePrompt = userPrompt,
                        tags = listOf(_uiState.value.subject, _uiState.value.studyLevel, _uiState.value.studyMethod)
                    )
                }
            } catch (e: kotlinx.coroutines.CancellationException) {
                // User pressed stop: keep whatever was generated so far
                if (fullAccumulated.isNotEmpty()) {
                    chatRepository.updateMessage(
                        aiMessage.copy(id = aiMsgId, content = fullAccumulated.toString(), status = "SUCCESS")
                    )
                }
                throw e
            } catch (e: Exception) {
                val partial = fullAccumulated.toString()
                val classified = AIErrorHandler.classify(throwable = e)
                val errorText = "⚠️ ${classified.title}: ${classified.message}"
                _uiState.update { it.copy(errorBanner = classified.message) }
                chatRepository.updateMessage(
                    aiMessage.copy(
                        id = aiMsgId,
                        content = if (partial.isBlank()) errorText else partial + "\n\n" + errorText,
                        status = "ERROR"
                    )
                )
            } finally {
                _uiState.value = _uiState.value.copy(
                    isStreaming = false,
                    streamingChunk = "",
                    isThinking = false,
                    currentThinkingStep = ""
                )
            }
        }
    }

    private fun computeAutomaticOptions(userPrompt: String, aiResponse: String): List<AutoOption> {
        val lowerPrompt = userPrompt.lowercase()
        val lowerResponse = aiResponse.lowercase()
        val options = mutableListOf<AutoOption>()

        val isNegativeCode = (lowerPrompt.contains("don't") || lowerPrompt.contains("dont") || lowerPrompt.contains("no ") || lowerPrompt.contains("without")) &&
                (lowerPrompt.contains("code") || lowerPrompt.contains("coding") || lowerPrompt.contains("python"))

        if (!isNegativeCode && (lowerResponse.contains("```") || lowerPrompt.contains("write code") || lowerPrompt.contains("sample code"))) {
            options.add(AutoOption("💡 Explain Concept", "Explain the concepts and logic behind this step-by-step", "📖"))
            options.add(AutoOption("⚡ Real-World Analogy", "Explain this with a real-life everyday analogy", "💡"))
            options.add(AutoOption("📋 Key Takeaways", "Give me 3 practical takeaways from this", "📋"))
            options.add(AutoOption("🧠 Quiz Me", "Quiz me on this concept with 3 multiple-choice questions", "🧠"))
        } else if (lowerResponse.contains("$$") || lowerPrompt.contains("solve") || lowerPrompt.contains("calculate") || lowerPrompt.contains("math")) {
            options.add(AutoOption("📐 Step-by-Step Logic", "Explain the reasoning and logic behind this solution step by step", "📐"))
            options.add(AutoOption("🧠 Quiz Me on This", "Quiz me on this mathematical concept with 3 multiple-choice questions", "🧠"))
            options.add(AutoOption("💡 Explain Simpler", "Explain this mathematical concept in simple everyday terms", "💡"))
            options.add(AutoOption("📝 Practice Problems", "Give me 3 practice problems with step-by-step answers on this concept", "📝"))
        } else {
            val topic = userPrompt.take(25).ifBlank { "this topic" }
            options.add(AutoOption("💡 In-Depth Analysis", "Give me an in-depth, thorough analysis of $topic", "💡"))
            options.add(AutoOption("📋 Key Actionable Points", "Give me the top 3 actionable points and insights for $topic", "📋"))
            options.add(AutoOption("🧠 Quiz Me", "Quiz me on $topic to test my understanding", "🧠"))
            options.add(AutoOption("✨ Craft Master Prompt", "Write a detailed, reusable AI prompt to explore $topic further", "✨"))
        }

        return options
    }

    fun stopStreaming() {
        streamingJob?.cancel()
        streamingJob = null
        _uiState.update {
            it.copy(
                isStreaming = false,
                isThinking = false,
                currentThinkingStep = "",
                streamingChunk = ""
            )
        }
    }

    fun regenerateLastResponse() {
        val convId = _uiState.value.currentConversationId ?: return
        val userId = _currentUserId.value ?: return
        viewModelScope.launch {
            val msgs = chatRepository.getMessagesSync(convId)
            val lastUserMsg = msgs.lastOrNull { it.role == "user" } ?: return@launch

            if (msgs.lastOrNull()?.role == "model") {
                chatRepository.deleteMessage(msgs.last().id)
            }

            executeAiStream(convId, userId, lastUserMsg.content, lastUserMsg.imageBase64)
        }
    }

    fun editAndResend(messageId: Long, newText: String) {
        val convId = _uiState.value.currentConversationId ?: return
        val userId = _currentUserId.value ?: return
        viewModelScope.launch {
            chatRepository.deleteMessagesFrom(convId, messageId)
            sendMessage(newText)
        }
    }

    fun deleteMessage(messageId: Long) {
        viewModelScope.launch {
            chatRepository.deleteMessage(messageId)
        }
    }

    fun toggleFavorite(conversationId: Long, isFavorite: Boolean) {
        val userId = _currentUserId.value ?: return
        viewModelScope.launch {
            chatRepository.toggleFavorite(conversationId, userId, isFavorite)
        }
    }

    fun deleteConversation(conversationId: Long) {
        val userId = _currentUserId.value ?: return
        viewModelScope.launch {
            chatRepository.deleteConversation(conversationId, userId)
            if (_uiState.value.currentConversationId == conversationId) {
                _uiState.value = _uiState.value.copy(currentConversationId = null)
                _currentConversationIdFlow.value = null
            }
        }
    }

    fun startVoiceTutorSession(subject: String = "Mathematics", level: String = "High School", persona: String = "Prof. Nova (STEM & Reasoning)") {
        val userId = _currentUserId.value ?: return
        viewModelScope.launch {
            val title = "🎙️ $subject Voice Tutor"
            val id = chatRepository.createConversation(userId, title, "VOICE_TUTOR", subject)
            _uiState.value = _uiState.value.copy(
                currentConversationId = id,
                conversationTitle = title,
                mode = "VOICE_TUTOR",
                subject = subject,
                studyLevel = level,
                voiceTutorPersona = persona,
                errorBanner = null
            )
            _currentConversationIdFlow.value = id
        }
    }

    fun setVoiceTutorAutoSpeak(enabled: Boolean) {
        _uiState.value = _uiState.value.copy(voiceTutorAutoSpeak = enabled)
    }

    fun setVoiceTutorHandsFree(enabled: Boolean) {
        _uiState.value = _uiState.value.copy(voiceTutorHandsFree = enabled)
    }

    fun setVoiceTutorLanguage(languageCode: String) {
        _uiState.value = _uiState.value.copy(voiceTutorLanguage = languageCode)
    }

    fun setVoiceTutorPitch(pitch: Float) {
        _uiState.value = _uiState.value.copy(voiceTutorPitch = pitch)
    }

    fun setVoiceTutorSpeed(speed: Float) {
        _uiState.value = _uiState.value.copy(voiceTutorSpeed = speed)
    }

    fun setVoiceTutorPersona(persona: String) {
        _uiState.value = _uiState.value.copy(voiceTutorPersona = persona)
    }

    fun sendVoiceTutorMessage(speechText: String) {
        val trimmed = speechText.trim()
        val userId = _currentUserId.value ?: return
        if (trimmed.isBlank()) return

        viewModelScope.launch {
            var convId = _uiState.value.currentConversationId
            if (convId == null) {
                val initialTitle = "🎙️ Voice: ${trimmed.take(24)}..."
                convId = chatRepository.createConversation(
                    userId = userId,
                    title = initialTitle,
                    mode = "VOICE_TUTOR",
                    subject = _uiState.value.subject
                )
                _uiState.value = _uiState.value.copy(
                    currentConversationId = convId,
                    conversationTitle = initialTitle,
                    mode = "VOICE_TUTOR"
                )
                _currentConversationIdFlow.value = convId
            }

            val userMsg = ChatMessageEntity(
                conversationId = convId,
                role = "user",
                content = trimmed,
                status = "SUCCESS"
            )
            chatRepository.addMessage(userMsg)
            voiceManager.clearRecognizedText()

            executeVoiceTutorStream(convId, userId, trimmed)
        }
    }

    private fun executeVoiceTutorStream(convId: Long, userId: Long, userPrompt: String) {
        streamingJob?.cancel()
        streamingJob = viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isStreaming = true, streamingChunk = "", errorBanner = null)
            val history = chatRepository.getMessagesSync(convId)

            val fullAccumulated = StringBuilder()
            val aiMessage = ChatMessageEntity(
                conversationId = convId,
                role = "model",
                content = "",
                status = "SENDING"
            )
            val aiMsgId = chatRepository.addMessage(aiMessage)

            try {
                voiceManager.notifyAiThinkingStarted()
                aiRepository.streamAiResponse(
                    userId = userId,
                    conversationMode = "VOICE_TUTOR",
                    subject = _uiState.value.subject,
                    studyLevel = _uiState.value.studyLevel,
                    history = history,
                    userMessage = userPrompt,
                    imageBase64 = null,
                    selectedModel = "gemini-3.1-flash-live-preview"
                ).collect { chunk ->
                    fullAccumulated.append(chunk)
                    _uiState.value = _uiState.value.copy(streamingChunk = fullAccumulated.toString())
                    chatRepository.updateMessage(
                        aiMessage.copy(
                            id = aiMsgId,
                            content = fullAccumulated.toString(),
                            status = "SENDING"
                        )
                    )
                }

                val finalContent = fullAccumulated.toString().ifBlank { "I understood your question. How can I help you explore further?" }
                chatRepository.updateMessage(
                    aiMessage.copy(
                        id = aiMsgId,
                        content = finalContent,
                        status = "SUCCESS"
                    )
                )

                if (_uiState.value.voiceTutorAutoSpeak) {
                    voiceManager.speak(
                        text = finalContent,
                        pitch = _uiState.value.voiceTutorPitch,
                        speed = _uiState.value.voiceTutorSpeed
                    )
                }
            } catch (e: Exception) {
                val errorMsg = "⚠️ Voice tutor response error: ${e.message}"
                chatRepository.updateMessage(
                    aiMessage.copy(
                        id = aiMsgId,
                        content = errorMsg,
                        status = "ERROR"
                    )
                )
                _uiState.value = _uiState.value.copy(errorBanner = errorMsg)
            } finally {
                voiceManager.notifyAiThinkingFinished()
                _uiState.value = _uiState.value.copy(isStreaming = false, streamingChunk = "")
            }
        }
    }

    fun speakText(text: String, pitch: Float = 1.0f, speed: Float = 1.0f, languageTag: String? = null) {
        voiceManager.speak(text, pitch, speed, languageTag)
    }

    fun stopSpeaking() {
        voiceManager.stopSpeaking()
    }

    fun startContinuousVoiceStudy(languageCode: String = _uiState.value.voiceTutorLanguage) {
        _uiState.value = _uiState.value.copy(voiceTutorHandsFree = true, voiceTutorLanguage = languageCode)
        voiceManager.startContinuousListening(languageCode)
    }

    fun stopContinuousVoiceStudy() {
        voiceManager.stopContinuousListening()
    }

    fun toggleContinuousVoiceStudy(languageCode: String = _uiState.value.voiceTutorLanguage) {
        if (voiceManager.isContinuousActive.value) {
            stopContinuousVoiceStudy()
        } else {
            startContinuousVoiceStudy(languageCode)
        }
    }

    fun startVoiceInput(languageCode: String = "en-US") {
        voiceManager.startListening(languageCode)
    }

    fun stopVoiceInput() {
        voiceManager.stopListening()
    }

    fun dismissErrorBanner() {
        _uiState.value = _uiState.value.copy(errorBanner = null)
    }

    // --- AI Quiz Generator from Chat History ---

    fun openQuizDialog() {
        _uiState.value = _uiState.value.copy(showQuizDialog = true)
        if (_uiState.value.activeQuiz == null) {
            generateQuizFromCurrentChat()
        }
    }

    fun closeQuizDialog() {
        _uiState.value = _uiState.value.copy(showQuizDialog = false)
    }

    fun selectSavedQuiz(quiz: GeneratedQuiz) {
        _uiState.value = _uiState.value.copy(
            activeQuiz = quiz,
            showQuizDialog = true
        )
    }

    fun generateQuizFromCurrentChat(difficulty: String = "Adaptive") {
        val userId = _currentUserId.value ?: 1L
        val currentConvId = _uiState.value.currentConversationId
        val convTitle = _uiState.value.conversationTitle
        val messages = currentMessages.value

        _uiState.value = _uiState.value.copy(
            isGeneratingQuiz = true,
            showQuizDialog = true
        )

        viewModelScope.launch {
            if (quizRepository != null) {
                val result = quizRepository.generateQuizFromChatHistory(
                    userId = userId,
                    conversationId = currentConvId,
                    conversationTitle = convTitle,
                    messages = messages,
                    questionCount = 5,
                    difficulty = difficulty
                )
                if (result.isSuccess) {
                    _uiState.value = _uiState.value.copy(
                        isGeneratingQuiz = false,
                        activeQuiz = result.getOrNull()
                    )
                } else {
                    _uiState.value = _uiState.value.copy(
                        isGeneratingQuiz = false,
                        errorBanner = "Could not generate quiz: ${result.exceptionOrNull()?.message}"
                    )
                }
            } else {
                _uiState.value = _uiState.value.copy(isGeneratingQuiz = false)
            }
        }
    }

    fun recordQuizResult(quizId: Long, score: Int, total: Int) {
        viewModelScope.launch {
            quizRepository?.recordQuizAttempt(quizId, score, total)
        }
    }

    // --- AI Interactive Flashcards from Chat History ---

    fun openFlashcardsDialog() {
        val currentConvId = _uiState.value.currentConversationId
        val matchingDeck = if (currentConvId != null) {
            savedFlashcardDecks.value.firstOrNull { it.conversationId == currentConvId }
        } else {
            null
        }
        _uiState.update {
            it.copy(
                showFlashcardsDialog = true,
                flashcardError = null,
                activeFlashcardDeck = matchingDeck ?: it.activeFlashcardDeck
            )
        }
    }

    fun closeFlashcardsDialog() {
        voiceManager.stopSpeaking()
        _uiState.update { it.copy(showFlashcardsDialog = false, flashcardError = null) }
    }

    fun selectFlashcardDeck(deck: FlashcardDeck, openDialog: Boolean = true) {
        _uiState.update {
            it.copy(
                activeFlashcardDeck = deck,
                flashcardError = null,
                showFlashcardsDialog = if (openDialog) true else it.showFlashcardsDialog
            )
        }
    }

    fun clearActiveFlashcardDeck() {
        voiceManager.stopSpeaking()
        _uiState.update { it.copy(activeFlashcardDeck = null, flashcardError = null) }
    }

    fun clearFlashcardError() {
        _uiState.update { it.copy(flashcardError = null) }
    }

    fun generateFlashcardsFromCurrentChat(
        cardCount: Int = _uiState.value.selectedFlashcardCount,
        focusLevel: String = _uiState.value.selectedFlashcardFocus
    ) {
        val userId = _currentUserId.value ?: 1L
        val currentConvId = _uiState.value.currentConversationId
        val convTitle = _uiState.value.conversationTitle
        val messages = currentMessages.value

        _uiState.update {
            it.copy(
                isGeneratingFlashcards = true,
                flashcardError = null,
                selectedFlashcardCount = cardCount,
                selectedFlashcardFocus = focusLevel,
                showFlashcardsDialog = true
            )
        }

        viewModelScope.launch {
            val repo = flashcardRepository
            if (repo == null) {
                _uiState.update {
                    it.copy(
                        isGeneratingFlashcards = false,
                        flashcardError = "Flashcard storage is unavailable."
                    )
                }
                return@launch
            }

            val result = repo.generateFlashcardsFromChatHistory(
                userId = userId,
                conversationId = currentConvId,
                conversationTitle = convTitle,
                messages = messages,
                cardCount = cardCount,
                focusLevel = focusLevel
            )
            result.fold(
                onSuccess = { deck ->
                    _uiState.update {
                        it.copy(
                            isGeneratingFlashcards = false,
                            activeFlashcardDeck = deck,
                            flashcardError = null
                        )
                    }
                },
                onFailure = { error ->
                    _uiState.update {
                        it.copy(
                            isGeneratingFlashcards = false,
                            flashcardError = error.message ?: "Failed to generate flashcards from this chat."
                        )
                    }
                }
            )
        }
    }

    fun markFlashcardMastery(deckId: Long, cardId: Int, mastery: FlashcardMastery) {
        viewModelScope.launch {
            val updated = flashcardRepository?.updateCardMastery(deckId, cardId, mastery)
            if (updated != null) {
                _uiState.update { state ->
                    if (state.activeFlashcardDeck?.localId == deckId) {
                        state.copy(activeFlashcardDeck = updated)
                    } else state
                }
            }
        }
    }

    fun upsertFlashcardInDeck(deckId: Long, card: FlashcardItem) {
        viewModelScope.launch {
            val updated = flashcardRepository?.upsertCard(deckId, card)
            if (updated != null) {
                _uiState.update { state ->
                    if (state.activeFlashcardDeck?.localId == deckId) {
                        state.copy(activeFlashcardDeck = updated)
                    } else state
                }
            }
        }
    }

    fun deleteFlashcardFromDeck(deckId: Long, cardId: Int) {
        viewModelScope.launch {
            val updated = flashcardRepository?.deleteCard(deckId, cardId)
            if (updated != null) {
                _uiState.update { state ->
                    if (state.activeFlashcardDeck?.localId == deckId) {
                        state.copy(activeFlashcardDeck = updated)
                    } else state
                }
            }
        }
    }

    fun resetFlashcardDeckMastery(deckId: Long) {
        viewModelScope.launch {
            val updated = flashcardRepository?.resetDeckMastery(deckId)
            if (updated != null) {
                _uiState.update { state ->
                    if (state.activeFlashcardDeck?.localId == deckId) {
                        state.copy(activeFlashcardDeck = updated)
                    } else state
                }
            }
        }
    }

    fun recordFlashcardSessionComplete(deckId: Long) {
        viewModelScope.launch {
            val updated = flashcardRepository?.recordStudySessionCompleted(deckId)
            if (updated != null) {
                _uiState.update { state ->
                    if (state.activeFlashcardDeck?.localId == deckId) {
                        state.copy(activeFlashcardDeck = updated)
                    } else state
                }
            }
        }
    }

    fun deleteFlashcardDeck(deckId: Long) {
        viewModelScope.launch {
            flashcardRepository?.deleteDeck(deckId)
            _uiState.update { state ->
                if (state.activeFlashcardDeck?.localId == deckId) {
                    state.copy(activeFlashcardDeck = null)
                } else state
            }
        }
    }

    fun speakFlashcardText(text: String) {
        if (text.isNotBlank()) {
            voiceManager.speak(text)
        }
    }

    fun stopFlashcardSpeech() {
        voiceManager.stopSpeaking()
    }

    // --- Step-by-Step Learning Path Generator Methods ---

    fun selectLearningPath(path: LearningPath?) {
        _uiState.value = _uiState.value.copy(activeLearningPath = path)
    }

    fun generateLearningPath(
        subject: String = _uiState.value.subject,
        topic: String,
        level: String = _uiState.value.studyLevel,
        goal: String = _uiState.value.customStudyGoal
    ) {
        val userId = _currentUserId.value ?: 1L
        _uiState.value = _uiState.value.copy(isGeneratingLearningPath = true)

        viewModelScope.launch {
            if (learningPathRepository != null) {
                val result = learningPathRepository.generateLearningPath(
                    userId = userId,
                    subject = subject,
                    topic = topic,
                    level = level,
                    goal = goal
                )
                if (result.isSuccess) {
                    val path = result.getOrNull()
                    _uiState.value = _uiState.value.copy(
                        isGeneratingLearningPath = false,
                        activeLearningPath = path
                    )
                } else {
                    _uiState.value = _uiState.value.copy(
                        isGeneratingLearningPath = false,
                        errorBanner = "Could not generate learning path: ${result.exceptionOrNull()?.message}"
                    )
                }
            } else {
                _uiState.value = _uiState.value.copy(isGeneratingLearningPath = false)
            }
        }
    }

    fun toggleLearningTask(
        pathId: Long,
        milestoneId: String,
        taskId: String,
        isCompleted: Boolean
    ) {
        viewModelScope.launch {
            if (learningPathRepository != null) {
                val updatedPath = learningPathRepository.toggleTaskCompletion(
                    pathId = pathId,
                    milestoneId = milestoneId,
                    taskId = taskId,
                    isCompleted = isCompleted
                )
                if (updatedPath != null && _uiState.value.activeLearningPath?.localId == pathId) {
                    _uiState.value = _uiState.value.copy(activeLearningPath = updatedPath)
                }
            }
        }
    }

    fun deleteLearningPath(pathId: Long) {
        viewModelScope.launch {
            learningPathRepository?.deleteLearningPath(pathId)
            if (_uiState.value.activeLearningPath?.localId == pathId) {
                _uiState.value = _uiState.value.copy(activeLearningPath = null)
            }
        }
    }

    // --- Offline Study Material Caching & Vault Methods ---

    fun cacheCustomStudyMaterial(
        title: String,
        subject: String,
        topic: String,
        materialType: String,
        contentMarkdown: String,
        sourcePrompt: String,
        tags: List<String> = emptyList()
    ) {
        val userId = _currentUserId.value ?: 1L
        viewModelScope.launch {
            studyMaterialRepository?.cacheStudyMaterial(
                userId = userId,
                conversationId = _uiState.value.currentConversationId,
                title = title,
                subject = subject,
                topic = topic,
                materialType = materialType,
                contentMarkdown = contentMarkdown,
                sourcePrompt = sourcePrompt,
                tags = tags
            )
        }
    }

    fun toggleFavoriteMaterial(id: Long, isFavorite: Boolean) {
        viewModelScope.launch {
            studyMaterialRepository?.toggleFavorite(id, isFavorite)
        }
    }

    fun deleteStudyMaterial(id: Long) {
        viewModelScope.launch {
            studyMaterialRepository?.deleteMaterial(id)
            if (_uiState.value.selectedStudyMaterial?.localId == id) {
                _uiState.value = _uiState.value.copy(selectedStudyMaterial = null)
            }
        }
    }

    fun selectStudyMaterial(material: CachedStudyMaterial?) {
        _uiState.value = _uiState.value.copy(selectedStudyMaterial = material)
    }

    fun setCachedMaterialsSearchQuery(query: String) {
        _uiState.value = _uiState.value.copy(cachedMaterialsSearchQuery = query)
    }

    fun setSelectedCachedSubject(subject: String) {
        _uiState.value = _uiState.value.copy(selectedCachedSubject = subject)
    }

    // --- World's Best Omni-Cognitive Reasoning & Groundbreaking Features ---

    fun toggleDeepThinking(enabled: Boolean) {
        _uiState.value = _uiState.value.copy(deepThinkingEnabled = enabled)
    }

    fun openMindGraph(prompt: String, answer: String) {
        val nodes = IntelligentAiEngine.generateMindGraph(prompt, answer)
        _uiState.value = _uiState.value.copy(
            activeMindGraphNodes = nodes,
            activeMindGraphTopic = prompt.take(45).ifBlank { "Omni Knowledge Matrix" },
            showMindGraphDialog = true
        )
    }

    fun closeMindGraph() {
        _uiState.value = _uiState.value.copy(showMindGraphDialog = false)
    }

    fun openConsensusArena(prompt: String) {
        val report = IntelligentAiEngine.generateConsensusReport(prompt)
        _uiState.value = _uiState.value.copy(
            activeConsensusReport = report,
            showConsensusDialog = true
        )
    }

    fun closeConsensusArena() {
        _uiState.value = _uiState.value.copy(showConsensusDialog = false)
    }

    fun applyPerspectiveLens(message: ChatMessageEntity, perspective: CognitivePerspective) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isTransformingPerspective = true, activePerspective = perspective)
            val transformed = IntelligentAiEngine.transformPerspective(message.content, perspective)
            chatRepository.updateMessage(message.copy(content = transformed))
            _uiState.value = _uiState.value.copy(isTransformingPerspective = false)
        }
    }

    fun branchConversation(fromMessage: ChatMessageEntity) {
        val userId = _currentUserId.value ?: return
        viewModelScope.launch {
            val newTitle = "🌿 Branch: ${fromMessage.content.take(25)}"
            val newConvId = chatRepository.createConversation(
                userId = userId,
                title = newTitle,
                mode = _uiState.value.mode,
                subject = _uiState.value.subject
            )
            chatRepository.addMessage(
                ChatMessageEntity(
                    conversationId = newConvId,
                    role = fromMessage.role,
                    content = fromMessage.content,
                    status = "SUCCESS"
                )
            )
            selectConversation(newConvId)
        }
    }

    fun appendTranscriptToChat(title: String, transcriptBody: String) {
        val userId = _currentUserId.value ?: 1L
        val cleanBody = transcriptBody.trim()
        if (cleanBody.isBlank()) return
        viewModelScope.launch {
            val convId = _currentConversationIdFlow.value ?: chatRepository.createConversation(
                userId = userId,
                title = title.take(36),
                mode = _uiState.value.mode,
                subject = _uiState.value.subject
            ).also { selectConversation(it) }

            chatRepository.addMessage(
                ChatMessageEntity(
                    conversationId = convId,
                    role = "assistant",
                    content = "**$title**\n\n$cleanBody",
                    status = "SUCCESS"
                )
            )
        }
    }

    override fun onCleared() {
        super.onCleared()
        voiceManager.destroy()
    }
}
