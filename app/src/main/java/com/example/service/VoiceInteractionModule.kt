package com.example.service

import android.content.Context
import android.os.Handler
import android.os.Looper
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale

/**
 * State of the hands-free voice tutoring conversational loop.
 */
enum class VoiceInteractionState {
    IDLE,        // Standing by, ready for student interaction
    LISTENING,   // Android SpeechRecognizer actively listening for student's voice
    PROCESSING,  // Student finished speaking; AI formulating educational response
    SPEAKING,    // Android TextToSpeech vocalizing the tutor's explanation
    PAUSED,      // Hands-free continuous loop paused by user
    ERROR        // Recoverable error state
}

/**
 * Detected voice command types for hands-free control.
 */
enum class VoiceCommandType {
    REPEAT,          // "Repeat that", "Say that again", "ಪುನರಾವರ್ತಿಸಿ", "फिर से बताएं"
    QUIZ,            // "Quiz me", "Test me on this", "ಕ್ವಿಜ್ ಮಾಡಿ", "प्रश्नोत्तरी"
    SIMPLER,         // "Explain simpler", "Make it simple", "सरल भाषा में"
    NEXT_STEP,       // "Next step", "Continue", "ಮುಂದಿನ ಹಂತ"
    PAUSE,           // "Pause", "Hold on", "Wait"
    RESUME,          // "Resume", "Start listening"
    SLOWER,          // "Speak slower"
    FASTER,          // "Speak faster"
    NONE             // Standard study question
}

/**
 * Voice Interaction Module for Android.
 * Coordinates Android's SpeechRecognizer and TextToSpeech for seamless, hands-free
 * Q&A conversational loops in the Nexora AI tutoring feature.
 */
class VoiceInteractionModule(
    private val context: Context,
    val voiceManager: VoiceManager
) {
    private val mainHandler = Handler(Looper.getMainLooper())

    private val _interactionState = MutableStateFlow(VoiceInteractionState.IDLE)
    val interactionState: StateFlow<VoiceInteractionState> = _interactionState.asStateFlow()

    private val _liveSpokenDraft = MutableStateFlow("")
    val liveSpokenDraft: StateFlow<String> = _liveSpokenDraft.asStateFlow()

    private val _lastAiExplanation = MutableStateFlow("")
    val lastAiExplanation: StateFlow<String> = _lastAiExplanation.asStateFlow()

    private val _lastDetectedCommand = MutableStateFlow(VoiceCommandType.NONE)
    val lastDetectedCommand: StateFlow<VoiceCommandType> = _lastDetectedCommand.asStateFlow()

    private val _turnCount = MutableStateFlow(0)
    val turnCount: StateFlow<Int> = _turnCount.asStateFlow()

    private var activeLanguageCode: String = "en-US"
    private var isHandsFreeActive: Boolean = false
    private var onQuestionSubmittedListener: ((String) -> Unit)? = null
    private var onQuizRequestedListener: (() -> Unit)? = null
    private var onSimplerExplanationRequestedListener: (() -> Unit)? = null

    init {
        // Wire callbacks from the underlying VoiceManager
        voiceManager.onSpeechPartialResult = { partial ->
            if (_interactionState.value == VoiceInteractionState.LISTENING) {
                _liveSpokenDraft.value = partial
            }
        }

        voiceManager.onSpeechFinalResult = { finalSpeech ->
            handleRecognizedSpeech(finalSpeech)
        }

        voiceManager.onSpeakingFinished = {
            handleSpeakingFinished()
        }
    }

    /**
     * Starts a continuous hands-free voice tutoring session.
     * Android's SpeechRecognizer will continuously listen, auto-submit student queries,
     * wait for the AI answer to be vocalized, and automatically re-arm for follow-up questions.
     */
    fun startHandsFreeSession(
        languageCode: String = "en-US",
        onQuestionSubmitted: (String) -> Unit,
        onQuizRequested: (() -> Unit)? = null,
        onSimplerRequested: (() -> Unit)? = null
    ) {
        activeLanguageCode = languageCode
        isHandsFreeActive = true
        onQuestionSubmittedListener = onQuestionSubmitted
        onQuizRequestedListener = onQuizRequested
        onSimplerExplanationRequestedListener = onSimplerRequested

        _liveSpokenDraft.value = ""
        _lastDetectedCommand.value = VoiceCommandType.NONE
        _interactionState.value = VoiceInteractionState.LISTENING

        voiceManager.setCurrentLanguageCode(languageCode)
        voiceManager.startListening(languageCode)
    }

    /**
     * Stops the continuous hands-free session and resets hardware states.
     */
    fun stopHandsFreeSession() {
        isHandsFreeActive = false
        _interactionState.value = VoiceInteractionState.IDLE
        mainHandler.removeCallbacksAndMessages(null)
        voiceManager.stopListening()
        voiceManager.stopSpeaking()
    }

    /**
     * Pauses the hands-free loop (e.g., student is writing down an equation).
     */
    fun pauseSession() {
        if (!isHandsFreeActive) return
        _interactionState.value = VoiceInteractionState.PAUSED
        mainHandler.removeCallbacksAndMessages(null)
        voiceManager.stopListening()
        voiceManager.stopSpeaking()
    }

    /**
     * Resumes the hands-free loop from paused state.
     */
    fun resumeSession() {
        if (!isHandsFreeActive) return
        _interactionState.value = VoiceInteractionState.LISTENING
        voiceManager.startListening(activeLanguageCode)
    }

    /**
     * Notifies the voice module that the AI tutor has begun thinking / streaming.
     * Safely halts SpeechRecognizer so that ambient noise or typing does not interrupt generation.
     */
    fun notifyAiThinkingStarted() {
        _interactionState.value = VoiceInteractionState.PROCESSING
        voiceManager.stopListening()
    }

    /**
     * Vocalizes the tutor's answer via Android TextToSpeech.
     * When speaking finishes, the module will automatically rearm SpeechRecognizer.
     */
    fun speakTutorAnswer(
        text: String,
        pitch: Float = 1.0f,
        speed: Float = 1.0f
    ) {
        _lastAiExplanation.value = text
        _interactionState.value = VoiceInteractionState.SPEAKING
        voiceManager.speak(text, pitch, speed)
    }

    /**
     * Replays the last spoken explanation without requiring a network/Nexora Smart AI roundtrip.
     */
    fun repeatLastExplanation(pitch: Float = 1.0f, speed: Float = 1.0f) {
        val lastText = _lastAiExplanation.value
        if (lastText.isNotBlank()) {
            speakTutorAnswer(lastText, pitch, speed)
        }
    }

    /**
     * Analyzes recognized speech for hands-free voice commands or standard questions.
     */
    private fun handleRecognizedSpeech(rawSpeech: String) {
        val text = rawSpeech.trim()
        if (text.isBlank()) return

        _liveSpokenDraft.value = text
        val command = parseVoiceCommand(text)
        _lastDetectedCommand.value = command

        when (command) {
            VoiceCommandType.REPEAT -> {
                repeatLastExplanation()
            }
            VoiceCommandType.QUIZ -> {
                _interactionState.value = VoiceInteractionState.PROCESSING
                onQuizRequestedListener?.invoke() ?: onQuestionSubmittedListener?.invoke("Quiz me on this topic with a multiple choice question.")
            }
            VoiceCommandType.SIMPLER -> {
                _interactionState.value = VoiceInteractionState.PROCESSING
                onSimplerExplanationRequestedListener?.invoke() ?: onQuestionSubmittedListener?.invoke("Can you explain that in much simpler terms with an everyday analogy?")
            }
            VoiceCommandType.PAUSE -> {
                pauseSession()
            }
            VoiceCommandType.RESUME -> {
                resumeSession()
            }
            VoiceCommandType.SLOWER -> {
                voiceManager.speak("Speaking slower now.", speed = 0.85f)
            }
            VoiceCommandType.FASTER -> {
                voiceManager.speak("Speaking faster now.", speed = 1.15f)
            }
            VoiceCommandType.NEXT_STEP, VoiceCommandType.NONE -> {
                _turnCount.value += 1
                _interactionState.value = VoiceInteractionState.PROCESSING
                // Stop speech recognition while AI tutor generates answer
                voiceManager.stopListening()
                onQuestionSubmittedListener?.invoke(text)
            }
        }
    }

    /**
     * Called automatically when Android TTS finishes speaking the tutor's answer.
     * If hands-free mode is active, automatically schedules SpeechRecognizer to re-arm.
     */
    private fun handleSpeakingFinished() {
        if (!isHandsFreeActive || _interactionState.value == VoiceInteractionState.PAUSED) {
            _interactionState.value = VoiceInteractionState.IDLE
            return
        }

        // Natural conversational pause (500ms) before opening microphone for student
        mainHandler.postDelayed({
            if (isHandsFreeActive && _interactionState.value != VoiceInteractionState.PAUSED && !_interactionState.value.equals(VoiceInteractionState.PROCESSING)) {
                _liveSpokenDraft.value = ""
                _interactionState.value = VoiceInteractionState.LISTENING
                voiceManager.startListening(activeLanguageCode)
            }
        }, 500L)
    }

    /**
     * Multilingual voice command recognition for hands-free tutoring control.
     */
    fun parseVoiceCommand(text: String): VoiceCommandType {
        val lower = text.lowercase(Locale.ROOT)

        return when {
            // Repeat commands
            lower in listOf("repeat", "repeat that", "say that again", "say again", "can you repeat that", "repeat please") ||
            lower.contains("ಪುನರಾವರ್ತಿಸಿ") || lower.contains("ಮತ್ತೆ ಹೇಳಿ") ||
            lower.contains("दोहराएं") || lower.contains("फिर से बताएं") ||
            lower.contains("أعد") || lower.contains("كرر") ||
            lower.contains("repita") || lower.contains("répétez") -> VoiceCommandType.REPEAT

            // Quiz commands
            lower in listOf("quiz me", "test me", "give me a quiz", "ask me a question", "practice problem", "practice question") ||
            lower.contains("ಕ್ವಿಜ್ ಮಾಡಿ") || lower.contains("ಪ್ರಶ್ನೆ ಕೇಳಿ") ||
            lower.contains("प्रश्नोत्तरी") || lower.contains("मुझसे सवाल पूछो") ||
            lower.contains("اختبرني") || lower.contains("امتحني") ||
            lower.contains("faça um quiz") || lower.contains("fais-moi un quiz") -> VoiceCommandType.QUIZ

            // Simpler explanation commands
            lower in listOf("explain simpler", "make it simple", "explain like i am five", "eli5", "simplify this", "too hard") ||
            lower.contains("ಸರಳವಾಗಿ ವಿವರಿಸಿ") || lower.contains("ಸುಲಭವಾಗಿ ಹೇಳಿ") ||
            lower.contains("सरल बनाइए") || lower.contains("आसान भाषा में") ||
            lower.contains("بسط الشرح") || lower.contains("اشرح ببساطة") -> VoiceCommandType.SIMPLER

            // Next step / continue
            lower in listOf("next step", "what is next", "continue", "go on", "proceed") ||
            lower.contains("ಮುಂದಿನ ಹಂತ") || lower.contains("ಮುಂದೆ ಹೋಗಿ") ||
            lower.contains("अगला कदम") || lower.contains("आगे बढ़ें") ||
            lower.contains("الخطوة التالية") || lower.contains("تابع") -> VoiceCommandType.NEXT_STEP

            // Pause commands
            lower in listOf("pause", "hold on", "wait a minute", "pause listening", "stop listening") ||
            lower.contains("ನಿಲ್ಲಿಸಿ") || lower.contains("ತಡೆಯಿರಿ") ||
            lower.contains("विराम") || lower.contains("रुकें") ||
            lower.contains("توقف") || lower.contains("انتظر") -> VoiceCommandType.PAUSE

            // Resume commands
            lower in listOf("resume", "continue listening", "start listening", "i am ready", "let's continue") ||
            lower.contains("ಪ್ರಾರಂಭಿಸಿ") || lower.contains("ಮುಂದುವರಿಸಿ") ||
            lower.contains("फिर शुरू करें") || lower.contains("जारी रखें") ||
            lower.contains("استأنف") || lower.contains("واصل") -> VoiceCommandType.RESUME

            // Slower / Faster
            lower in listOf("slower", "speak slower", "talk slower") -> VoiceCommandType.SLOWER
            lower in listOf("faster", "speak faster", "talk faster") -> VoiceCommandType.FASTER

            else -> VoiceCommandType.NONE
        }
    }
}
