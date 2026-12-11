package com.example.ui.screens.voice

import android.Manifest
import android.app.Activity
import android.content.pm.PackageManager
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.CallEnd
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ClosedCaption
import androidx.compose.material.icons.filled.ClosedCaptionDisabled
import androidx.compose.material.icons.filled.DocumentScanner
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.service.NexarvisCommandEngine
import com.example.ui.theme.NexarvisBg
import com.example.ui.theme.NexarvisBorder
import com.example.ui.theme.NexarvisCyan
import com.example.ui.theme.NexarvisError
import com.example.ui.theme.NexarvisMutedText
import com.example.ui.theme.NexarvisPrimaryBlue
import com.example.ui.theme.NexarvisSecondaryText
import com.example.ui.theme.NexarvisSuccess
import com.example.ui.theme.NexarvisSurface
import com.example.ui.theme.NexarvisSurfaceElevated
import com.example.ui.theme.NexarvisViolet
import com.example.ui.theme.NexarvisWarning
import com.example.ui.theme.NexarvisWhiteText
import com.example.ui.viewmodel.ChatViewModel
import com.example.voice.HomeworkSolutionSession
import com.example.voice.HomeworkTutorMode
import com.example.voice.NexLiveBridge
import com.example.voice.NexLiveCommand
import com.example.voice.NexLiveLanguageMode
import com.example.voice.NexLiveOrbState
import com.example.voice.NexLiveTranscriptEntry
import com.example.voice.NexLiveVoiceEngine
import com.example.voice.NexLiveVoicePersona
import kotlinx.coroutines.launch
import java.util.Locale
import java.util.UUID

/**
 * Full-screen dark glassmorphism NexLive Voice experience:
 * - Real-time hands-free VAD listening + instant barge-in interrupt
 * - 4 Animated Orb states (Listening, Thinking, Speaking, Paused/Muted)
 * - 4 Voice Personas (Nova, Atlas, Spark, Sage) + 0.85x–1.25x speed + Multilingual EN/HI/KN
 * - Universal Q&A + Nexora Academy & Nexora Prism live context handoff
 * - Camera Vision Q&A + Camera Homework Solver ("Scan Problem") with on-screen step cards
 * - Slide-up Live Transcript Drawer with "Save to Nexora Chat"
 */
@Composable
fun LiveVoiceScreen(
    chatViewModel: ChatViewModel,
    onBack: () -> Unit,
    onSaveToChat: ((title: String, transcript: String) -> Unit)? = null,
    onNavigate: (String) -> Unit = {},
    nexarvisCommandEngine: NexarvisCommandEngine? = null
) {
    val context = LocalContext.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val scope = rememberCoroutineScope()

    val isListening by chatViewModel.voiceManager.isListening.collectAsStateWithLifecycle()
    val isSpeaking by chatViewModel.voiceManager.isSpeaking.collectAsStateWithLifecycle()
    val audioRms by chatViewModel.voiceManager.audioRmsLevel.collectAsStateWithLifecycle()
    val recognizedText by chatViewModel.voiceManager.recognizedText.collectAsStateWithLifecycle()

    // Consume any Academy or cross-tab context handed off to NexLive Voice
    val initialBridgeContext = remember { NexLiveBridge.consumeContext() }
    var pinnedContextTitle by remember { mutableStateOf(initialBridgeContext.first) }
    var pinnedContextBody by remember { mutableStateOf(initialBridgeContext.second) }

    var selectedPersona by remember { mutableStateOf(NexLiveVoicePersona.NOVA) }
    var speechSpeed by remember { mutableFloatStateOf(1.0f) }
    var languageMode by remember { mutableStateOf(NexLiveLanguageMode.AUTO) }

    var isThinking by remember { mutableStateOf(false) }
    var isPausedOrMuted by remember { mutableStateOf(false) }
    var showLiveCaptions by remember { mutableStateOf(true) }
    var showVoiceSettings by remember { mutableStateOf(false) }
    var showTranscriptDrawer by remember { mutableStateOf(false) }
    var showHomeworkScanner by remember { mutableStateOf(false) }
    var showEndCallSavePrompt by remember { mutableStateOf(false) }
    var permissionWarning by remember { mutableStateOf<String?>(null) }
    var typedCommand by remember { mutableStateOf("") }

    // Camera Homework Solver active session state
    var homeworkSession by remember { mutableStateOf<HomeworkSolutionSession?>(null) }
    var homeworkStepIndex by remember { mutableIntStateOf(0) }
    var lastTutorMode by remember { mutableStateOf(HomeworkTutorMode.WALK_ME_THROUGH) }

    val transcripts = remember {
        mutableStateListOf(
            NexLiveTranscriptEntry(
                id = UUID.randomUUID().toString(),
                speaker = "NexLive (${NexLiveVoicePersona.NOVA.displayName})",
                text = if (!pinnedContextTitle.isNullOrBlank()) {
                    "NexLive Voice is ready with your chapter: $pinnedContextTitle. Ask me anything aloud or tap Scan Problem!"
                } else {
                    "Hey! I'm NexLive Voice. Speak or type any question or command — like \"Flashlight on\", \"Open Academy\", \"Switch to Atlas\", or ask me anything."
                },
                isUser = false
            )
        )
    }

    val activeOrbState = when {
        isThinking -> NexLiveOrbState.THINKING
        isSpeaking -> NexLiveOrbState.SPEAKING
        isPausedOrMuted -> NexLiveOrbState.PAUSED_MUTED
        isListening -> NexLiveOrbState.LISTENING
        else -> NexLiveOrbState.PAUSED_MUTED
    }

    fun speakWithPersona(
        text: String,
        detectedLang: NexLiveLanguageMode = languageMode,
        forceSpeak: Boolean = false
    ) {
        if (isPausedOrMuted && !forceSpeak) return
        val localeTag = detectedLang.ttsLocaleTag
        chatViewModel.speakText(
            text = text,
            pitch = selectedPersona.ttsPitch,
            speed = speechSpeed,
            languageTag = localeTag
        )
    }

    fun addNexLiveReply(reply: String, detectedLang: NexLiveLanguageMode = languageMode, forceSpeak: Boolean = false) {
        val cleaned = NexLiveVoiceEngine.sanitizeForSpeech(reply).ifBlank { "Done!" }
        transcripts.add(
            NexLiveTranscriptEntry(
                id = UUID.randomUUID().toString(),
                speaker = "NexLive (${selectedPersona.displayName})",
                text = cleaned,
                isUser = false
            )
        )
        speakWithPersona(cleaned, detectedLang, forceSpeak = forceSpeak)
    }

    lateinit var processSpokenPrompt: (String, Boolean) -> Unit

    val voiceSheetLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { res ->
        if (res.resultCode == Activity.RESULT_OK) {
            val captured = chatViewModel.voiceManager.parseRecognizerResults(res.data)
                .firstOrNull { it.isNotBlank() }
                ?.trim()
            if (!captured.isNullOrBlank()) {
                permissionWarning = null
                processSpokenPrompt(captured, true)
            }
        }
    }

    fun launchVoiceSheetFallback() {
        try {
            voiceSheetLauncher.launch(
                chatViewModel.voiceManager.createRecognizerIntent(
                    prompt = "Speak to NexLive Voice (ask anything or say a command)...",
                    languageCode = languageMode.code
                )
            )
        } catch (_: Throwable) {
            permissionWarning = "Speech service unavailable here — type your command or question below."
        }
    }

    fun startHandsFreeListening(interruptCurrentAudio: Boolean = false) {
        val hasMic = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
        if (!hasMic) {
            permissionWarning = "Microphone access is needed for hands-free NexLive Voice."
            return
        }
        permissionWarning = null
        isPausedOrMuted = false
        if (!chatViewModel.voiceManager.isSpeechRecognizerAvailable()) {
            permissionWarning = "Live mic recognizer unavailable — opening Voice Sheet (or type below)."
            launchVoiceSheetFallback()
            return
        }
        val started = if (interruptCurrentAudio || isSpeaking) {
            chatViewModel.voiceManager.interruptAndListen(languageMode.code, continuous = true)
        } else {
            chatViewModel.voiceManager.startContinuousListening(languageMode.code)
        }
        if (!started) {
            launchVoiceSheetFallback()
        }
    }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            permissionWarning = null
            startHandsFreeListening(interruptCurrentAudio = true)
        } else {
            isPausedOrMuted = true
            permissionWarning = "Microphone permission denied. Type a command below or tap any quick chip."
        }
    }

    processSpokenPrompt = { rawPrompt: String, forceSpeak: Boolean ->
        val cleanInput = rawPrompt.trim()
        if (cleanInput.isNotBlank() && !isThinking) {
            permissionWarning = null

            // 1. Hands-free voice commands during Camera Homework Tutor Mode
            val activeHw = homeworkSession
            var handledLocally = false
            if (activeHw != null && activeHw.tutorMode == HomeworkTutorMode.WALK_ME_THROUGH) {
                val lower = cleanInput.lowercase(Locale.US)
                if (lower in setOf("next", "next step", "continue", "yes", "got it", "understood", "go on")) {
                    if (homeworkStepIndex < activeHw.steps.lastIndex) {
                        homeworkStepIndex++
                        val narration = NexLiveVoiceEngine.formatHomeworkSpokenNarration(activeHw, homeworkStepIndex)
                        transcripts.add(NexLiveTranscriptEntry(UUID.randomUUID().toString(), "You", cleanInput, true))
                        addNexLiveReply(narration, NexLiveLanguageMode.ENGLISH, forceSpeak = forceSpeak)
                        handledLocally = true
                    }
                } else if (lower in setOf("repeat", "repeat step", "say that again", "again")) {
                    val narration = NexLiveVoiceEngine.formatHomeworkSpokenNarration(activeHw, homeworkStepIndex)
                    speakWithPersona(narration, NexLiveLanguageMode.ENGLISH, forceSpeak = forceSpeak)
                    handledLocally = true
                }
            }

            // 2. Native NexLive Voice Controls, App Navigation & Device/Tactical Commands
            if (!handledLocally) {
                val parsedCmd = NexLiveVoiceEngine.parseCommand(cleanInput, speechSpeed)
                if (parsedCmd != null) {
                    transcripts.add(NexLiveTranscriptEntry(UUID.randomUUID().toString(), "You", cleanInput, true))
                    when (parsedCmd) {
                        is NexLiveCommand.SwitchPersona -> {
                            selectedPersona = parsedCmd.persona
                            speechSpeed = parsedCmd.persona.defaultSpeed
                            addNexLiveReply("Switched to ${parsedCmd.persona.displayName}, ${parsedCmd.persona.tagline}. Ready when you are!", forceSpeak = forceSpeak)
                            handledLocally = true
                        }
                        is NexLiveCommand.SetSpeed -> {
                            speechSpeed = parsedCmd.speed
                            addNexLiveReply(parsedCmd.description, forceSpeak = forceSpeak)
                            handledLocally = true
                        }
                        is NexLiveCommand.SetLanguage -> {
                            languageMode = parsedCmd.language
                            chatViewModel.voiceManager.setCurrentLanguageCode(parsedCmd.language.code)
                            addNexLiveReply("Language switched to ${parsedCmd.language.label}.", parsedCmd.language, forceSpeak = forceSpeak)
                            handledLocally = true
                        }
                        is NexLiveCommand.ToggleCaptions -> {
                            showLiveCaptions = parsedCmd.enabled
                            addNexLiveReply(if (parsedCmd.enabled) "Live captions turned on." else "Live captions hidden.", forceSpeak = forceSpeak)
                            handledLocally = true
                        }
                        NexLiveCommand.OpenHomeworkScanner -> {
                            showHomeworkScanner = true
                            addNexLiveReply("Opening Camera Homework Solver now.", forceSpeak = forceSpeak)
                            handledLocally = true
                        }
                        NexLiveCommand.SaveTranscript -> {
                            val formatted = NexLiveVoiceEngine.formatTranscriptForChatSave(transcripts, homeworkSession)
                            chatViewModel.appendTranscriptToChat("NexLive Voice Session", formatted)
                            addNexLiveReply("Saved this NexLive transcript to Nexora Chat.", forceSpeak = forceSpeak)
                            handledLocally = true
                        }
                        NexLiveCommand.PauseOrMute -> {
                            isPausedOrMuted = true
                            chatViewModel.stopContinuousVoiceStudy()
                            chatViewModel.stopSpeaking()
                            transcripts.add(
                                NexLiveTranscriptEntry(
                                    UUID.randomUUID().toString(),
                                    "NexLive (${selectedPersona.displayName})",
                                    "Listening paused. Tap the orb or mic anytime to resume.",
                                    false
                                )
                            )
                            handledLocally = true
                        }
                        NexLiveCommand.EndSession -> {
                            chatViewModel.stopContinuousVoiceStudy()
                            chatViewModel.stopSpeaking()
                            onBack()
                            handledLocally = true
                        }
                        is NexLiveCommand.NavigateToModule -> {
                            addNexLiveReply("Opening ${parsedCmd.label}.", forceSpeak = forceSpeak)
                            chatViewModel.stopContinuousVoiceStudy()
                            onNavigate(parsedCmd.route)
                            handledLocally = true
                        }
                        is NexLiveCommand.DelegateTacticalCommand -> {
                            if (nexarvisCommandEngine != null) {
                                isThinking = true
                                chatViewModel.voiceManager.notifyAiThinkingStarted()
                                scope.launch {
                                    try {
                                        val exec = nexarvisCommandEngine.executeCommand(parsedCmd.rawCommand, operatorName = null)
                                        val reply = NexLiveVoiceEngine.sanitizeForSpeech(exec.spokenReply)
                                            .ifBlank { exec.displayReply }
                                        transcripts.add(
                                            NexLiveTranscriptEntry(
                                                id = UUID.randomUUID().toString(),
                                                speaker = "NexLive • ${exec.badge}",
                                                text = reply,
                                                isUser = false
                                            )
                                        )
                                        speakWithPersona(reply, languageMode, forceSpeak = forceSpeak)
                                        exec.navigateToRoute?.let { route ->
                                            chatViewModel.stopContinuousVoiceStudy()
                                            onNavigate(route)
                                        }
                                    } catch (e: Exception) {
                                        addNexLiveReply("I ran into a quick issue running that command: ${e.message?.take(60) ?: "please try again"}.", forceSpeak = forceSpeak)
                                    } finally {
                                        isThinking = false
                                        chatViewModel.voiceManager.notifyAiThinkingFinished()
                                    }
                                }
                                handledLocally = true
                            }
                        }
                    }
                }
            }

            // 3. Universal Fast Conversational AI Response (Gemini 2.5 Flash, thinkingBudget = 0)
            if (!handledLocally) {
                transcripts.add(NexLiveTranscriptEntry(UUID.randomUUID().toString(), "You", cleanInput, true))
                isThinking = true
                chatViewModel.voiceManager.notifyAiThinkingStarted()

                scope.launch {
                    try {
                        val detectedLang = NexLiveVoiceEngine.detectSpokenLanguage(cleanInput, languageMode)
                        val ecoContext = NexLiveVoiceEngine.buildEcosystemContext(
                            query = cleanInput,
                            pinnedContextTitle = pinnedContextTitle,
                            pinnedContextBody = pinnedContextBody
                        )
                        val recentHistory = transcripts
                            .takeLast(6)
                            .dropLast(1)
                            .joinToString("\n") { "${it.speaker}: ${it.text}" }

                        val sysInstruction = NexLiveVoiceEngine.buildConversationalSystemInstruction(
                            persona = selectedPersona,
                            detectedLanguage = detectedLang,
                            ecosystemContext = ecoContext
                        )
                        val fullPrompt = if (recentHistory.isNotBlank()) {
                            "Recent live voice conversation:\n$recentHistory\n\nUser now says: $cleanInput"
                        } else cleanInput

                        val result = chatViewModel.aiRepository.generateTextOnce(
                            prompt = fullPrompt,
                            systemInstruction = sysInstruction,
                            model = "nexora-smart",
                            maxOutputTokens = 320,
                            fastMode = true
                        )
                        val rawReply = result.getOrElse { err ->
                            "I couldn't reach Nexora cloud right now (${err.message?.take(60) ?: "offline"}). Local voice commands like Flashlight, Battery status, and Open Academy still work anytime!"
                        }
                        val spokenReply = NexLiveVoiceEngine.sanitizeForSpeech(rawReply)
                            .ifBlank { "I'm here and listening — try asking that again!" }

                        transcripts.add(
                            NexLiveTranscriptEntry(
                                id = UUID.randomUUID().toString(),
                                speaker = "NexLive (${selectedPersona.displayName})",
                                text = spokenReply,
                                isUser = false
                            )
                        )
                        speakWithPersona(spokenReply, detectedLang, forceSpeak = forceSpeak)
                    } catch (e: Exception) {
                        addNexLiveReply("Something interrupted that reply. Try asking again!", forceSpeak = forceSpeak)
                    } finally {
                        isThinking = false
                        chatViewModel.voiceManager.notifyAiThinkingFinished()
                    }
                }
            }
        }
    }

    fun solveHomeworkImage(base64Jpeg: String, mode: HomeworkTutorMode) {
        lastTutorMode = mode
        showHomeworkScanner = false
        isThinking = true
        chatViewModel.voiceManager.stopSpeaking()
        chatViewModel.voiceManager.notifyAiThinkingStarted()

        transcripts.add(
            NexLiveTranscriptEntry(
                id = UUID.randomUUID().toString(),
                speaker = "You",
                text = "[Scanned Homework Image • ${mode.label}]",
                isUser = true
            )
        )

        scope.launch {
            val visionPrompt = NexLiveVoiceEngine.buildHomeworkVisionPrompt(mode)
            val aiRes = chatViewModel.aiRepository.analyzeImageOnce(
                imageBase64 = base64Jpeg,
                prompt = visionPrompt,
                systemInstruction = "You are NexLive Voice Camera Homework Solver. Be clear, encouraging, accurate, and spoken-friendly."
            )
            val raw = aiRes.getOrElse { err ->
                "PROBLEM: Handwritten math or science problem\n" +
                    "STEP 1: Connection Check | I could not reach Nexora Vision right now (${err.message?.take(50) ?: "offline"}). Please check your connection and tap Scan Problem again.\n" +
                    "FINAL ANSWER: Retry when online"
            }
            val parsed = NexLiveVoiceEngine.parseHomeworkVisionResponse(raw, mode)
            homeworkSession = parsed
            homeworkStepIndex = 0

            val narration = NexLiveVoiceEngine.formatHomeworkSpokenNarration(parsed, 0)
            transcripts.add(
                NexLiveTranscriptEntry(
                    id = UUID.randomUUID().toString(),
                    speaker = "NexLive (${selectedPersona.displayName})",
                    text = narration,
                    isUser = false
                )
            )
            isThinking = false
            chatViewModel.voiceManager.notifyAiThinkingFinished()
            speakWithPersona(narration, NexLiveLanguageMode.ENGLISH)
        }
    }

    // Quick Camera/Vision photo picker ("What is this?" visual Q&A)
    val quickVisionPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            val base64 = encodeHomeworkUriToBase64(context, uri)
            if (base64 != null) {
                isThinking = true
                chatViewModel.voiceManager.stopSpeaking()
                chatViewModel.voiceManager.notifyAiThinkingStarted()
                transcripts.add(NexLiveTranscriptEntry(UUID.randomUUID().toString(), "You", "[Shared Vision Photo] What is this?", true))
                scope.launch {
                    val res = chatViewModel.aiRepository.analyzeImageOnce(
                        imageBase64 = base64,
                        prompt = "Identify what is in this photo and explain it clearly in 2 to 3 warm, natural spoken sentences with zero markdown symbols.",
                        systemInstruction = "You are NexLive Voice multimodal vision assistant."
                    )
                    val reply = NexLiveVoiceEngine.sanitizeForSpeech(
                        res.getOrElse { "I couldn't analyze that image right now. Please try again in a moment." }
                    )
                    transcripts.add(NexLiveTranscriptEntry(UUID.randomUUID().toString(), "NexLive (${selectedPersona.displayName})", reply, false))
                    isThinking = false
                    chatViewModel.voiceManager.notifyAiThinkingFinished()
                    speakWithPersona(reply, languageMode)
                }
            }
        }
    }

    fun saveSessionToNexoraChat(navigateAfterSave: Boolean = false) {
        val formatted = NexLiveVoiceEngine.formatTranscriptForChatSave(transcripts, homeworkSession)
        val title = homeworkSession?.let { "NexLive Homework: ${it.recognizedProblem.take(26)}" }
            ?: pinnedContextTitle?.let { "NexLive Voice: ${it.take(26)}" }
            ?: "NexLive Voice Session"

        if (onSaveToChat != null && navigateAfterSave) {
            chatViewModel.stopContinuousVoiceStudy()
            chatViewModel.stopSpeaking()
            onSaveToChat(title, formatted)
        } else {
            chatViewModel.appendTranscriptToChat(title, formatted)
            Toast.makeText(context, "Saved to Nexora Chat!", Toast.LENGTH_SHORT).show()
        }
    }

    fun exitCallImmediate() {
        chatViewModel.stopContinuousVoiceStudy()
        chatViewModel.stopSpeaking()
        onBack()
    }

    fun handleEndCallRequest() {
        if (transcripts.size > 1 || homeworkSession != null) {
            chatViewModel.stopContinuousVoiceStudy()
            chatViewModel.stopSpeaking()
            showEndCallSavePrompt = true
        } else {
            exitCallImmediate()
        }
    }

    BackHandler { handleEndCallRequest() }

    // Auto-start hands-free continuous listening on launch if mic permission is already granted
    LaunchedEffect(Unit) {
        val hasMic = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
        if (hasMic) {
            if (chatViewModel.voiceManager.isSpeechRecognizerAvailable()) {
                chatViewModel.voiceManager.startContinuousListening(languageMode.code)
            } else {
                isPausedOrMuted = true
                permissionWarning = "On-device live mic unavailable — tap Mic for Voice Sheet or type below."
            }
        } else {
            micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    LaunchedEffect(selectedPersona, speechSpeed, languageMode, isPausedOrMuted, homeworkSession, homeworkStepIndex) {
        chatViewModel.voiceManager.onSpeechFinalResult = { spoken ->
            if (!isPausedOrMuted) {
                processSpokenPrompt(spoken, false)
            }
        }
        chatViewModel.voiceManager.onSpeechError = { _, msg ->
            permissionWarning = msg
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            chatViewModel.voiceManager.onSpeechFinalResult = null
            chatViewModel.voiceManager.onSpeechError = null
            chatViewModel.stopContinuousVoiceStudy()
            chatViewModel.stopSpeaking()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF060B16), NexarvisBg, Color(0xFF0A1226))
                )
            )
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
            .testTag("nexlive_voice_screen")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // 1. Top Glass Header Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = { handleEndCallRequest() },
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(NexarvisSurface)
                        .border(1.dp, NexarvisBorder, CircleShape)
                        .testTag("live_voice_back_button")
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = NexarvisWhiteText)
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                    Text(
                        text = "NexLive Voice",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = NexarvisWhiteText,
                        letterSpacing = 0.4.sp
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        val dotColor = when (activeOrbState) {
                            NexLiveOrbState.LISTENING -> NexarvisCyan
                            NexLiveOrbState.THINKING -> NexarvisViolet
                            NexLiveOrbState.SPEAKING -> NexarvisSuccess
                            NexLiveOrbState.PAUSED_MUTED -> NexarvisMutedText
                        }
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(dotColor)
                        )
                        Text(
                            text = "${activeOrbState.statusLabel} • ${selectedPersona.displayName} (${speechSpeed}x)",
                            fontSize = 10.5.sp,
                            color = dotColor,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    IconButton(
                        onClick = { showVoiceSettings = !showVoiceSettings },
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(if (showVoiceSettings) NexarvisPrimaryBlue else NexarvisSurface)
                            .border(1.dp, if (showVoiceSettings) NexarvisCyan else NexarvisBorder, CircleShape)
                            .testTag("nexlive_persona_settings_btn")
                    ) {
                        Icon(Icons.Default.Tune, contentDescription = "Voice Persona & Speed", tint = Color.White, modifier = Modifier.size(20.dp))
                    }

                    IconButton(
                        onClick = { showTranscriptDrawer = true },
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(NexarvisSurface)
                            .border(1.dp, NexarvisBorder, CircleShape)
                            .testTag("nexlive_transcript_drawer_btn")
                    ) {
                        Icon(Icons.Default.Forum, contentDescription = "Open Live Transcript", tint = NexarvisCyan, modifier = Modifier.size(20.dp))
                    }
                }
            }

            // Optional Active Ecosystem Context Pill (e.g. from Nexora Academy)
            pinnedContextTitle?.let { ctxTitle ->
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = NexarvisPrimaryBlue.copy(alpha = 0.18f),
                    border = BorderStroke(1.dp, NexarvisCyan.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Context: $ctxTitle",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = NexarvisCyan,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(
                            onClick = {
                                pinnedContextTitle = null
                                pinnedContextBody = null
                            },
                            modifier = Modifier.size(28.dp)
                        ) {
                            Icon(Icons.Default.Close, contentDescription = "Clear context", tint = NexarvisMutedText, modifier = Modifier.size(14.dp))
                        }
                    }
                }
            }

            // Expandable Voice Persona, Speed (0.85x–1.25x) & Multilingual Picker
            AnimatedVisibility(visible = showVoiceSettings) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    shape = RoundedCornerShape(16.dp),
                    color = NexarvisSurface,
                    border = BorderStroke(1.dp, NexarvisViolet.copy(alpha = 0.45f))
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("VOICE PERSONA", fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, color = NexarvisCyan)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            NexLiveVoicePersona.entries.forEach { persona ->
                                val selected = selectedPersona == persona
                                Surface(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable {
                                            selectedPersona = persona
                                            speechSpeed = persona.defaultSpeed
                                        }
                                        .testTag("nexlive_persona_${persona.id}"),
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (selected) NexarvisPrimaryBlue else NexarvisSurfaceElevated,
                                    border = BorderStroke(1.dp, if (selected) NexarvisCyan else NexarvisBorder)
                                ) {
                                    Column(modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp)) {
                                        Text(persona.displayName, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                        Text(persona.tagline, fontSize = 9.5.sp, color = if (selected) Color.White.copy(alpha = 0.85f) else NexarvisSecondaryText)
                                    }
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("SPEED", fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, color = NexarvisMutedText)
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                NexLiveVoiceEngine.SPEED_PRESETS.forEach { spd ->
                                    val selected = speechSpeed == spd
                                    Surface(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .clickable { speechSpeed = spd },
                                        shape = RoundedCornerShape(8.dp),
                                        color = if (selected) NexarvisViolet else NexarvisBg,
                                        border = BorderStroke(1.dp, if (selected) NexarvisViolet else NexarvisBorder)
                                    ) {
                                        Text(
                                            text = "${spd}x",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (selected) Color.White else NexarvisSecondaryText,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                                        )
                                    }
                                }
                            }
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("LANG:", fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, color = NexarvisMutedText)
                            NexLiveLanguageMode.entries.forEach { lang ->
                                val selected = languageMode == lang
                                Surface(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable {
                                            languageMode = lang
                                            if (!isPausedOrMuted && !isSpeaking && !isThinking) {
                                                startHandsFreeListening(interruptCurrentAudio = false)
                                            }
                                        },
                                    shape = RoundedCornerShape(8.dp),
                                    color = if (selected) NexarvisCyan.copy(alpha = 0.22f) else NexarvisBg,
                                    border = BorderStroke(1.dp, if (selected) NexarvisCyan else NexarvisBorder)
                                ) {
                                    Text(
                                        text = lang.label,
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (selected) NexarvisCyan else NexarvisSecondaryText,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 2. Center Scrollable Stage: Animated Orb + Captions + Homework Card + Starter Chips
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                NexLiveOrbCanvas(
                    orbState = activeOrbState,
                    audioRms = audioRms,
                    onTapOrb = {
                        if (isSpeaking) {
                            // Instant Barge-In / Interrupt!
                            startHandsFreeListening(interruptCurrentAudio = true)
                        } else if (isListening) {
                            isPausedOrMuted = true
                            chatViewModel.stopContinuousVoiceStudy()
                        } else {
                            startHandsFreeListening(interruptCurrentAudio = false)
                        }
                    }
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = when (activeOrbState) {
                        NexLiveOrbState.LISTENING -> if (recognizedText.isNotBlank()) "\"$recognizedText\"" else "Hands-free listening — speak naturally..."
                        NexLiveOrbState.THINKING -> "Thinking through your question..."
                        NexLiveOrbState.SPEAKING -> "Speaking — tap orb or mic anytime to interrupt"
                        NexLiveOrbState.PAUSED_MUTED -> "Paused / Muted — tap orb or mic to resume"
                    },
                    fontSize = 12.5.sp,
                    color = if (activeOrbState == NexLiveOrbState.LISTENING && recognizedText.isNotBlank()) NexarvisCyan else NexarvisSecondaryText,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 12.dp)
                )

                permissionWarning?.let { warn ->
                    Spacer(modifier = Modifier.height(8.dp))
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = NexarvisWarning.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, NexarvisWarning.copy(alpha = 0.45f))
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = warn,
                                fontSize = 11.sp,
                                color = NexarvisWarning,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = NexarvisPrimaryBlue.copy(alpha = 0.3f),
                                border = BorderStroke(1.dp, NexarvisCyan.copy(alpha = 0.6f)),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { launchVoiceSheetFallback() }
                                    .testTag("nexlive_voice_sheet_btn")
                            ) {
                                Text(
                                    text = "Voice Sheet",
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = NexarvisCyan,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }

                // On-Screen Camera Homework Solver Step Card
                homeworkSession?.let { hw ->
                    Spacer(modifier = Modifier.height(10.dp))
                    NexLiveHomeworkStepOverlayCard(
                        session = hw,
                        currentStepIndex = homeworkStepIndex,
                        onRepeatStep = {
                            val narration = NexLiveVoiceEngine.formatHomeworkSpokenNarration(hw, homeworkStepIndex)
                            speakWithPersona(narration, NexLiveLanguageMode.ENGLISH)
                        },
                        onNextStep = {
                            if (homeworkStepIndex < hw.steps.lastIndex) {
                                homeworkStepIndex++
                                val narration = NexLiveVoiceEngine.formatHomeworkSpokenNarration(hw, homeworkStepIndex)
                                transcripts.add(NexLiveTranscriptEntry(UUID.randomUUID().toString(), "NexLive (${selectedPersona.displayName})", narration, false))
                                speakWithPersona(narration, NexLiveLanguageMode.ENGLISH)
                            }
                        },
                        onSaveToChat = { saveSessionToNexoraChat(navigateAfterSave = true) },
                        onDismiss = { homeworkSession = null }
                    )
                }

                // Live Captions Glass Card
                AnimatedVisibility(visible = showLiveCaptions && homeworkSession == null) {
                    val latest = transcripts.lastOrNull()
                    if (latest != null) {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 12.dp),
                            shape = RoundedCornerShape(16.dp),
                            color = NexarvisSurface.copy(alpha = 0.88f),
                            border = BorderStroke(1.dp, NexarvisBorder)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text(
                                    text = latest.speaker.uppercase(),
                                    fontSize = 9.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (latest.isUser) NexarvisCyan else NexarvisViolet
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = latest.text,
                                    fontSize = 13.5.sp,
                                    color = NexarvisWhiteText,
                                    lineHeight = 20.sp
                                )
                            }
                        }
                    }
                }

                // Quick Voice Starter Chips (when idle / early in session)
                if (!isThinking && homeworkSession == null) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        NexLiveVoiceEngine.QUICK_STARTER_CHIPS.forEach { (chipLabel, prompt) ->
                            Surface(
                                modifier = Modifier
                                    .heightIn(min = 42.dp)
                                    .clip(RoundedCornerShape(999.dp))
                                    .clickable {
                                        chatViewModel.stopSpeaking()
                                        processSpokenPrompt(prompt, true)
                                    }
                                    .testTag("nexlive_starter_${chipLabel.lowercase().replace(" ", "_")}"),
                                shape = RoundedCornerShape(999.dp),
                                color = NexarvisSurfaceElevated,
                                border = BorderStroke(1.dp, NexarvisCyan.copy(alpha = 0.4f))
                            ) {
                                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 13.dp, vertical = 8.dp)) {
                                    Text(chipLabel, fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold, color = NexarvisWhiteText)
                                }
                            }
                        }
                    }
                }
            }

            // 3. Compact Typed Command / Ask Bar (Always works even if live mic is muted/unavailable)
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                shape = RoundedCornerShape(16.dp),
                color = NexarvisSurface.copy(alpha = 0.92f),
                border = BorderStroke(1.dp, NexarvisCyan.copy(alpha = 0.35f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    OutlinedTextField(
                        value = typedCommand,
                        onValueChange = { typedCommand = it },
                        placeholder = {
                            Text(
                                text = "Ask or command NexLive (e.g. Flashlight on, Open Academy)…",
                                fontSize = 12.sp,
                                color = NexarvisMutedText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                        keyboardActions = KeyboardActions(
                            onSend = {
                                if (typedCommand.isNotBlank()) {
                                    val cmd = typedCommand.trim()
                                    typedCommand = ""
                                    keyboardController?.hide()
                                    chatViewModel.stopSpeaking()
                                    processSpokenPrompt(cmd, true)
                                }
                            }
                        ),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color.Transparent,
                            unfocusedBorderColor = Color.Transparent,
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent,
                            focusedTextColor = NexarvisWhiteText,
                            unfocusedTextColor = NexarvisWhiteText,
                            cursorColor = NexarvisCyan
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("nexlive_command_input")
                    )

                    IconButton(
                        onClick = {
                            if (typedCommand.isNotBlank()) {
                                val cmd = typedCommand.trim()
                                typedCommand = ""
                                keyboardController?.hide()
                                chatViewModel.stopSpeaking()
                                processSpokenPrompt(cmd, true)
                            } else {
                                launchVoiceSheetFallback()
                            }
                        },
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(if (typedCommand.isNotBlank()) NexarvisPrimaryBlue else NexarvisSurfaceElevated)
                            .border(1.dp, NexarvisCyan.copy(alpha = 0.6f), CircleShape)
                            .testTag("nexlive_command_send_btn")
                    ) {
                        Icon(
                            imageVector = if (typedCommand.isNotBlank()) Icons.AutoMirrored.Filled.Send else Icons.Default.Mic,
                            contentDescription = if (typedCommand.isNotBlank()) "Send Command to NexLive" else "Voice Sheet Input",
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            // 4. Scan Problem Quick Pill + Bottom Control Dock
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                horizontalArrangement = Arrangement.Center
            ) {
                Surface(
                    modifier = Modifier
                        .heightIn(min = 44.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .clickable { showHomeworkScanner = true }
                        .testTag("nexlive_scan_problem_button"),
                    shape = RoundedCornerShape(999.dp),
                    color = NexarvisViolet.copy(alpha = 0.22f),
                    border = BorderStroke(1.dp, NexarvisViolet.copy(alpha = 0.7f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        Icon(Icons.Default.DocumentScanner, contentDescription = null, tint = NexarvisCyan, modifier = Modifier.size(18.dp))
                        Text(
                            text = "Scan Problem • Camera Homework Solver",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = NexarvisWhiteText
                        )
                    }
                }
            }

            // Bottom Control Dock: Mic, Camera/Vision, Live Captions, Pause/Hold, End Call
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                color = NexarvisSurface.copy(alpha = 0.94f),
                border = BorderStroke(1.dp, NexarvisBorder)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // 1. Mic Mute/Unmute (Instant Barge-In)
                    IconButton(
                        onClick = {
                            if (isListening && !isSpeaking) {
                                isPausedOrMuted = true
                                chatViewModel.stopContinuousVoiceStudy()
                            } else {
                                startHandsFreeListening(interruptCurrentAudio = true)
                            }
                        },
                        modifier = Modifier
                            .size(52.dp)
                            .clip(CircleShape)
                            .background(if (!isPausedOrMuted) NexarvisPrimaryBlue else NexarvisSurfaceElevated)
                            .border(1.dp, if (!isPausedOrMuted) NexarvisCyan else NexarvisBorder, CircleShape)
                            .testTag("live_mic_toggle")
                    ) {
                        Icon(
                            imageVector = if (isPausedOrMuted) Icons.Default.MicOff else Icons.Default.Mic,
                            contentDescription = if (isPausedOrMuted) "Unmute Microphone" else "Mute Microphone",
                            tint = Color.White
                        )
                    }

                    // 2. Camera / Vision Toggle
                    IconButton(
                        onClick = {
                            quickVisionPicker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        modifier = Modifier
                            .size(50.dp)
                            .clip(CircleShape)
                            .background(NexarvisSurfaceElevated)
                            .border(1.dp, NexarvisCyan.copy(alpha = 0.45f), CircleShape)
                            .testTag("nexlive_camera_vision_btn")
                    ) {
                        Icon(Icons.Default.PhotoCamera, contentDescription = "Vision Photo Q&A", tint = NexarvisCyan)
                    }

                    // 3. Live Captions Toggle
                    IconButton(
                        onClick = { showLiveCaptions = !showLiveCaptions },
                        modifier = Modifier
                            .size(50.dp)
                            .clip(CircleShape)
                            .background(if (showLiveCaptions) NexarvisViolet.copy(alpha = 0.28f) else NexarvisSurfaceElevated)
                            .border(1.dp, if (showLiveCaptions) NexarvisViolet else NexarvisBorder, CircleShape)
                            .testTag("nexlive_captions_toggle_btn")
                    ) {
                        Icon(
                            imageVector = if (showLiveCaptions) Icons.Default.ClosedCaption else Icons.Default.ClosedCaptionDisabled,
                            contentDescription = "Toggle Live Captions",
                            tint = if (showLiveCaptions) NexarvisWhiteText else NexarvisMutedText
                        )
                    }

                    // 4. Pause / Hold
                    IconButton(
                        onClick = {
                            if (isPausedOrMuted) {
                                startHandsFreeListening(interruptCurrentAudio = false)
                            } else {
                                isPausedOrMuted = true
                                chatViewModel.stopContinuousVoiceStudy()
                                chatViewModel.stopSpeaking()
                            }
                        },
                        modifier = Modifier
                            .size(50.dp)
                            .clip(CircleShape)
                            .background(NexarvisSurfaceElevated)
                            .border(1.dp, if (isPausedOrMuted) NexarvisWarning else NexarvisBorder, CircleShape)
                            .testTag("nexlive_pause_hold_btn")
                    ) {
                        Icon(
                            imageVector = if (isPausedOrMuted) Icons.Default.PlayArrow else Icons.Default.Pause,
                            contentDescription = if (isPausedOrMuted) "Resume Call" else "Pause or Hold",
                            tint = if (isPausedOrMuted) NexarvisWarning else NexarvisWhiteText
                        )
                    }

                    // 5. End Call (Red button)
                    IconButton(
                        onClick = { handleEndCallRequest() },
                        modifier = Modifier
                            .size(52.dp)
                            .clip(CircleShape)
                            .background(NexarvisError)
                            .testTag("live_voice_end_button")
                    ) {
                        Icon(Icons.Default.CallEnd, contentDescription = "End NexLive Call", tint = Color.White)
                    }
                }
            }
        }
    }

    if (showHomeworkScanner) {
        NexLiveHomeworkScannerDialog(
            initialMode = lastTutorMode,
            onDismiss = { showHomeworkScanner = false },
            onSolveCapturedBase64 = { base64, mode -> solveHomeworkImage(base64, mode) }
        )
    }

    if (showTranscriptDrawer) {
        NexLiveTranscriptDrawerDialog(
            entries = transcripts,
            onSaveToChat = {
                showTranscriptDrawer = false
                saveSessionToNexoraChat(navigateAfterSave = true)
            },
            onDismiss = { showTranscriptDrawer = false }
        )
    }

    if (showEndCallSavePrompt) {
        AlertDialog(
            onDismissRequest = { showEndCallSavePrompt = false },
            containerColor = NexarvisSurface,
            title = { Text("End NexLive Voice Call?", color = NexarvisWhiteText, fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "Would you like to save your spoken transcript and any homework solution to Nexora Chat before leaving?",
                    color = NexarvisSecondaryText,
                    fontSize = 13.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showEndCallSavePrompt = false
                        saveSessionToNexoraChat(navigateAfterSave = true)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = NexarvisSuccess)
                ) {
                    Icon(Icons.Default.BookmarkAdd, contentDescription = null, tint = NexarvisBg, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Save to Nexora Chat", color = NexarvisBg, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showEndCallSavePrompt = false
                        exitCallImmediate()
                    }
                ) {
                    Text("Leave Without Saving", color = NexarvisError)
                }
            }
        )
    }
}
