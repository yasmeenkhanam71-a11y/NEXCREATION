package com.example.service

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import com.example.voice.NexLiveVoiceEngine
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale

class VoiceManager(private val context: Context) : TextToSpeech.OnInitListener {

    private data class PendingSpeech(
        val text: String,
        val pitch: Float,
        val speed: Float,
        val languageTag: String?
    )

    private var textToSpeech: TextToSpeech? = null
    @Volatile
    private var isTtsReady = false
    @Volatile
    private var ttsInitFailed = false
    private var pendingSpeech: PendingSpeech? = null

    private var speechRecognizer: SpeechRecognizer? = null
    private val mainHandler = Handler(Looper.getMainLooper())
    private var pendingRestartRunnable: Runnable? = null
    private var pendingFallbackDoneRunnable: Runnable? = null
    private var speakingWatchdogRunnable: Runnable? = null

    private val _isListening = MutableStateFlow(false)
    val isListening: StateFlow<Boolean> = _isListening.asStateFlow()

    private val _isSpeaking = MutableStateFlow(false)
    val isSpeaking: StateFlow<Boolean> = _isSpeaking.asStateFlow()

    private val _isContinuousActive = MutableStateFlow(false)
    val isContinuousActive: StateFlow<Boolean> = _isContinuousActive.asStateFlow()

    private val _isAiThinking = MutableStateFlow(false)
    val isAiThinking: StateFlow<Boolean> = _isAiThinking.asStateFlow()

    private val _isHandsFreeQuestioningActive = MutableStateFlow(false)
    val isHandsFreeQuestioningActive: StateFlow<Boolean> = _isHandsFreeQuestioningActive.asStateFlow()

    private val _handsFreeAutoSend = MutableStateFlow(true)
    val handsFreeAutoSend: StateFlow<Boolean> = _handsFreeAutoSend.asStateFlow()

    private val _handsFreeAutoSpeak = MutableStateFlow(true)
    val handsFreeAutoSpeak: StateFlow<Boolean> = _handsFreeAutoSpeak.asStateFlow()

    private val _recognizedText = MutableStateFlow("")
    val recognizedText: StateFlow<String> = _recognizedText.asStateFlow()

    private val _partialSpeechText = MutableStateFlow("")
    val partialSpeechText: StateFlow<String> = _partialSpeechText.asStateFlow()

    private val _audioRmsLevel = MutableStateFlow(0f)
    val audioRmsLevel: StateFlow<Float> = _audioRmsLevel.asStateFlow()

    val interactionModule: VoiceInteractionModule by lazy {
        VoiceInteractionModule(context, this)
    }

    private var currentLanguageCode: String = "en-US"
    private var isRestartingRecognition = false
    private var lastPartialText: String = ""
    private var resultDeliveredForSession = false
    private var consecutiveErrorCount = 0

    var onSpeechFinalResult: ((String) -> Unit)? = null
    var onSpeechPartialResult: ((String) -> Unit)? = null
    var onSpeechError: ((Int, String) -> Unit)? = null
    var onSpeakingFinished: (() -> Unit)? = null
    var onHandsFreeReadyForNextQuestion: (() -> Unit)? = null

    companion object {
        const val ERROR_RECOGNIZER_UNAVAILABLE = -100

        data class VoiceLanguage(val code: String, val displayName: String, val flag: String)

        val SUPPORTED_VOICE_LANGUAGES = listOf(
            VoiceLanguage("en-US", "English (US)", "🇺🇸"),
            VoiceLanguage("en-GB", "English (UK)", "🇬🇧"),
            VoiceLanguage("es-ES", "Spanish (Español)", "🇪🇸"),
            VoiceLanguage("fr-FR", "French (Français)", "🇫🇷"),
            VoiceLanguage("de-DE", "German (Deutsch)", "🇩🇪"),
            VoiceLanguage("hi-IN", "Hindi (हिन्दी)", "🇮🇳"),
            VoiceLanguage("kn-IN", "Kannada (ಕನ್ನಡ)", "🇮🇳"),
            VoiceLanguage("ja-JP", "Japanese (日本語)", "🇯🇵"),
            VoiceLanguage("zh-CN", "Chinese (Mandarin)", "🇨🇳"),
            VoiceLanguage("ar-SA", "Arabic (العربية)", "🇸🇦"),
            VoiceLanguage("pt-BR", "Portuguese (Brasil)", "🇧🇷"),
            VoiceLanguage("it-IT", "Italian (Italiano)", "🇮🇹"),
            VoiceLanguage("ko-KR", "Korean (한국어)", "🇰🇷")
        )

        fun describeSpeechError(errorCode: Int): String = when (errorCode) {
            ERROR_RECOGNIZER_UNAVAILABLE -> "On-device speech service unavailable — using voice sheet or typed input."
            SpeechRecognizer.ERROR_AUDIO -> "Microphone audio error — tap mic to retry or type your command."
            SpeechRecognizer.ERROR_CLIENT -> "Voice recognizer reset — ready to listen again."
            SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "Microphone permission is required for voice commands."
            SpeechRecognizer.ERROR_NETWORK, SpeechRecognizer.ERROR_NETWORK_TIMEOUT -> "Network issue reaching speech service — tap mic or type your command."
            SpeechRecognizer.ERROR_NO_MATCH -> "Didn't catch that clearly — speak again or type your command."
            SpeechRecognizer.ERROR_RECOGNIZER_BUSY -> "Voice recognizer busy — resetting mic."
            SpeechRecognizer.ERROR_SERVER -> "Speech server unavailable — tap mic to try voice sheet or type below."
            SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> "No speech heard — tap mic or speak clearly."
            else -> "Voice recognition interrupted (code $errorCode) — tap mic or type below."
        }
    }

    init {
        try {
            textToSpeech = TextToSpeech(context.applicationContext, this)
        } catch (_: Throwable) {
            ttsInitFailed = true
        }
        mainHandler.post { ensureSpeechRecognizerOnMainThread(recreate = false) }
    }

    fun isSpeechRecognizerAvailable(): Boolean {
        return try {
            SpeechRecognizer.isRecognitionAvailable(context)
        } catch (_: Throwable) {
            false
        }
    }

    /**
     * Must be invoked on the main looper so [speechRecognizer] is immediately non-null before calling startListening.
     */
    private fun ensureSpeechRecognizerOnMainThread(recreate: Boolean): Boolean {
        if (!isSpeechRecognizerAvailable()) {
            speechRecognizer = null
            return false
        }
        if (speechRecognizer != null && !recreate) {
            return true
        }
        try {
            speechRecognizer?.destroy()
        } catch (_: Throwable) {}
        speechRecognizer = null

        return try {
            speechRecognizer = SpeechRecognizer.createSpeechRecognizer(context).apply {
                setRecognitionListener(createRecognitionListener())
            }
            true
        } catch (_: Throwable) {
            speechRecognizer = null
            false
        }
    }

    private fun createRecognitionListener(): RecognitionListener = object : RecognitionListener {
        override fun onReadyForSpeech(params: Bundle?) {
            _isListening.value = true
            isRestartingRecognition = false
            resultDeliveredForSession = false
            lastPartialText = ""
        }

        override fun onBeginningOfSpeech() {
            _isListening.value = true
            consecutiveErrorCount = 0
        }

        override fun onRmsChanged(rmsdB: Float) {
            _audioRmsLevel.value = rmsdB.coerceIn(0f, 12f)
        }

        override fun onBufferReceived(buffer: ByteArray?) {}

        override fun onEndOfSpeech() {
            _isListening.value = false
            _audioRmsLevel.value = 0f
        }

        override fun onError(error: Int) {
            _isListening.value = false
            _audioRmsLevel.value = 0f

            // Recover partial transcript if user actually spoke before a timeout / no-match error
            val recoverable = lastPartialText.trim()
            if (!resultDeliveredForSession &&
                recoverable.length >= 2 &&
                (error == SpeechRecognizer.ERROR_NO_MATCH ||
                    error == SpeechRecognizer.ERROR_SPEECH_TIMEOUT ||
                    error == SpeechRecognizer.ERROR_CLIENT)
            ) {
                deliverFinalSpeech(recoverable)
                return
            }

            val isSilenceError = error == SpeechRecognizer.ERROR_NO_MATCH ||
                error == SpeechRecognizer.ERROR_SPEECH_TIMEOUT
            val isFatalError = error == SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS ||
                error == SpeechRecognizer.ERROR_AUDIO

            if (!isSilenceError) {
                consecutiveErrorCount++
            }

            // Always surface meaningful errors when not in silent continuous idle polling
            if (!_isContinuousActive.value || !isSilenceError || consecutiveErrorCount >= 3) {
                onSpeechError?.invoke(error, describeSpeechError(error))
            }

            if (isFatalError) {
                _isContinuousActive.value = false
                return
            }

            // In continuous hands-free mode, gracefully restart listening after brief pause
            if (_isContinuousActive.value && !_isSpeaking.value && !_isAiThinking.value) {
                if (error == SpeechRecognizer.ERROR_RECOGNIZER_BUSY || error == SpeechRecognizer.ERROR_CLIENT) {
                    ensureSpeechRecognizerOnMainThread(recreate = true)
                    scheduleContinuousRestart(currentLanguageCode, delayMs = 350L)
                } else if (consecutiveErrorCount < 4) {
                    scheduleContinuousRestart(currentLanguageCode, delayMs = if (isSilenceError) 350L else 900L)
                } else {
                    // Too many consecutive non-silence recognizer failures — stop spinning and notify UI
                    _isContinuousActive.value = false
                }
            }
        }

        override fun onResults(results: Bundle?) {
            val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
            val recognized = matches
                ?.firstOrNull { it.isNotBlank() }
                ?.trim()
                ?: lastPartialText.trim()
            _isListening.value = false
            _audioRmsLevel.value = 0f

            if (recognized.isNotBlank()) {
                consecutiveErrorCount = 0
                deliverFinalSpeech(recognized)
            } else if (_isContinuousActive.value && !_isSpeaking.value && !_isAiThinking.value) {
                scheduleContinuousRestart(currentLanguageCode, delayMs = 400L)
            }
        }

        override fun onPartialResults(partialResults: Bundle?) {
            val matches = partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
            val partial = matches?.firstOrNull { it.isNotBlank() }?.trim().orEmpty()
            if (partial.isNotBlank()) {
                lastPartialText = partial
                _recognizedText.value = partial
                _partialSpeechText.value = partial
                onSpeechPartialResult?.invoke(partial)
            }
        }

        override fun onEvent(eventType: Int, params: Bundle?) {}
    }

    private fun deliverFinalSpeech(recognized: String) {
        if (resultDeliveredForSession) return
        resultDeliveredForSession = true
        lastPartialText = ""
        _recognizedText.value = recognized
        _partialSpeechText.value = ""
        onSpeechFinalResult?.invoke(recognized)
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            isTtsReady = true
            ttsInitFailed = false
            try {
                textToSpeech?.language = Locale.getDefault()
            } catch (_: Throwable) {}
            textToSpeech?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                override fun onStart(utteranceId: String?) {
                    _isSpeaking.value = true
                    if (_isListening.value) {
                        mainHandler.post { stopListening() }
                    }
                }

                override fun onDone(utteranceId: String?) {
                    handleSpeechPlaybackEnded()
                }

                @Deprecated("Deprecated in Java")
                override fun onError(utteranceId: String?) {
                    handleSpeechPlaybackEnded()
                }

                override fun onError(utteranceId: String?, errorCode: Int) {
                    handleSpeechPlaybackEnded()
                }
            })

            // Flush any utterance queued while TTS engine was initializing
            val queued = pendingSpeech
            pendingSpeech = null
            if (queued != null) {
                mainHandler.post {
                    speak(queued.text, queued.pitch, queued.speed, queued.languageTag)
                }
            }
        } else {
            ttsInitFailed = true
            isTtsReady = false
            val queued = pendingSpeech
            pendingSpeech = null
            if (queued != null) {
                scheduleFallbackSpeechCompletion()
            }
        }
    }

    private fun handleSpeechPlaybackEnded() {
        cancelSpeakingWatchdog()
        _isSpeaking.value = false
        mainHandler.post {
            onSpeakingFinished?.invoke()
            if (_isContinuousActive.value && !_isAiThinking.value) {
                scheduleContinuousRestart(currentLanguageCode, delayMs = 350L)
            }
        }
    }

    private fun scheduleFallbackSpeechCompletion() {
        cancelFallbackDone()
        val runnable = Runnable {
            _isSpeaking.value = false
            onSpeakingFinished?.invoke()
            if (_isContinuousActive.value && !_isAiThinking.value) {
                scheduleContinuousRestart(currentLanguageCode, delayMs = 450L)
            }
        }
        pendingFallbackDoneRunnable = runnable
        mainHandler.postDelayed(runnable, 500L)
    }

    fun startListening(languageCode: String = currentLanguageCode): Boolean {
        currentLanguageCode = languageCode
        if (!isSpeechRecognizerAvailable()) {
            _isListening.value = false
            onSpeechError?.invoke(
                ERROR_RECOGNIZER_UNAVAILABLE,
                describeSpeechError(ERROR_RECOGNIZER_UNAVAILABLE)
            )
            return false
        }
        mainHandler.post {
            if (_isSpeaking.value || _isAiThinking.value) return@post
            cancelPendingRestart()

            if (!ensureSpeechRecognizerOnMainThread(recreate = false)) {
                _isListening.value = false
                onSpeechError?.invoke(
                    ERROR_RECOGNIZER_UNAVAILABLE,
                    describeSpeechError(ERROR_RECOGNIZER_UNAVAILABLE)
                )
                return@post
            }

            resultDeliveredForSession = false
            lastPartialText = ""
            _partialSpeechText.value = ""

            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, languageCode)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, languageCode)
                putExtra(RecognizerIntent.EXTRA_CALLING_PACKAGE, context.packageName)
                putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
                putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 3)
                putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_MINIMUM_LENGTH_MILLIS, 1200L)
                putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_COMPLETE_SILENCE_LENGTH_MILLIS, 1300L)
                putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_POSSIBLY_COMPLETE_SILENCE_LENGTH_MILLIS, 1000L)
            }
            try {
                if (_isListening.value) {
                    speechRecognizer?.cancel()
                }
                speechRecognizer?.startListening(intent)
                _isListening.value = true
            } catch (_: Throwable) {
                // Retry once after recreating recognizer cleanly
                if (ensureSpeechRecognizerOnMainThread(recreate = true)) {
                    try {
                        speechRecognizer?.startListening(intent)
                        _isListening.value = true
                    } catch (_: Throwable) {
                        _isListening.value = false
                        onSpeechError?.invoke(
                            SpeechRecognizer.ERROR_CLIENT,
                            describeSpeechError(SpeechRecognizer.ERROR_CLIENT)
                        )
                    }
                } else {
                    _isListening.value = false
                    onSpeechError?.invoke(
                        ERROR_RECOGNIZER_UNAVAILABLE,
                        describeSpeechError(ERROR_RECOGNIZER_UNAVAILABLE)
                    )
                }
            }
        }
        return true
    }

    fun startContinuousListening(languageCode: String = currentLanguageCode): Boolean {
        consecutiveErrorCount = 0
        _isContinuousActive.value = true
        currentLanguageCode = languageCode
        return startListening(languageCode)
    }

    fun stopContinuousListening() {
        _isContinuousActive.value = false
        cancelPendingRestart()
        cancelFallbackDone()
        stopListening()
    }

    /**
     * Instant Barge-In: Immediately stops current AI TTS output and starts listening smoothly.
     */
    fun interruptAndListen(languageCode: String = currentLanguageCode, continuous: Boolean = true): Boolean {
        stopSpeaking()
        _isAiThinking.value = false
        consecutiveErrorCount = 0
        currentLanguageCode = languageCode
        if (continuous) {
            _isContinuousActive.value = true
        }
        return startListening(languageCode)
    }

    fun notifyAiThinkingStarted() {
        _isAiThinking.value = true
        cancelPendingRestart()
        stopListening()
    }

    fun notifyAiThinkingFinished() {
        _isAiThinking.value = false
    }

    private fun cancelPendingRestart() {
        pendingRestartRunnable?.let { mainHandler.removeCallbacks(it) }
        pendingRestartRunnable = null
        isRestartingRecognition = false
    }

    private fun cancelFallbackDone() {
        pendingFallbackDoneRunnable?.let { mainHandler.removeCallbacks(it) }
        pendingFallbackDoneRunnable = null
    }

    private fun cancelSpeakingWatchdog() {
        speakingWatchdogRunnable?.let { mainHandler.removeCallbacks(it) }
        speakingWatchdogRunnable = null
    }

    private fun scheduleContinuousRestart(languageCode: String, delayMs: Long = 350L) {
        if (!_isContinuousActive.value || isRestartingRecognition || _isAiThinking.value) return
        if (!isSpeechRecognizerAvailable()) return
        isRestartingRecognition = true
        cancelPendingRestart()
        isRestartingRecognition = true
        val runnable = Runnable {
            isRestartingRecognition = false
            pendingRestartRunnable = null
            if (_isContinuousActive.value && !_isSpeaking.value && !_isAiThinking.value) {
                startListening(languageCode)
            }
        }
        pendingRestartRunnable = runnable
        mainHandler.postDelayed(runnable, delayMs)
    }

    fun stopListening() {
        mainHandler.post {
            try {
                speechRecognizer?.stopListening()
            } catch (_: Throwable) {
                // Ignore
            }
            _isListening.value = false
            _audioRmsLevel.value = 0f
        }
    }

    fun speak(
        text: String,
        pitch: Float = 1.0f,
        speed: Float = 1.0f,
        languageTag: String? = null
    ) {
        val cleanedText = NexLiveVoiceEngine.sanitizeForSpeech(text)
        if (cleanedText.isBlank()) {
            scheduleFallbackSpeechCompletion()
            return
        }

        if (ttsInitFailed) {
            scheduleFallbackSpeechCompletion()
            return
        }

        if (!isTtsReady || textToSpeech == null) {
            // Queue until TextToSpeech finishes async initialization, with a safety resume if init takes too long
            pendingSpeech = PendingSpeech(cleanedText, pitch, speed, languageTag)
            scheduleFallbackSpeechCompletion()
            return
        }

        cancelFallbackDone()
        stopSpeaking()
        if (!languageTag.isNullOrBlank()) {
            try {
                val targetLocale = Locale.forLanguageTag(languageTag)
                val availability = textToSpeech?.isLanguageAvailable(targetLocale) ?: TextToSpeech.LANG_NOT_SUPPORTED
                if (availability >= TextToSpeech.LANG_AVAILABLE) {
                    textToSpeech?.language = targetLocale
                }
            } catch (_: Throwable) {}
        }
        textToSpeech?.setPitch(pitch.coerceIn(0.6f, 1.5f))
        textToSpeech?.setSpeechRate(speed.coerceIn(0.7f, 1.5f))

        val utteranceId = "nexlive_${System.currentTimeMillis()}"
        val status = try {
            textToSpeech?.speak(cleanedText, TextToSpeech.QUEUE_FLUSH, null, utteranceId)
                ?: TextToSpeech.ERROR
        } catch (_: Throwable) {
            TextToSpeech.ERROR
        }

        if (status == TextToSpeech.ERROR) {
            scheduleFallbackSpeechCompletion()
        } else {
            // Guard against TTS engines that drop UtteranceProgressListener.onDone
            val estimatedMs = ((cleanedText.length * 75L) / speed.coerceAtLeast(0.7f)).toLong().coerceIn(5000L, 45000L)
            cancelSpeakingWatchdog()
            val watchdog = Runnable {
                if (_isSpeaking.value) {
                    handleSpeechPlaybackEnded()
                }
            }
            speakingWatchdogRunnable = watchdog
            mainHandler.postDelayed(watchdog, estimatedMs)
        }
    }

    fun stopSpeaking() {
        pendingSpeech = null
        cancelSpeakingWatchdog()
        cancelFallbackDone()
        if (isTtsReady) {
            try {
                textToSpeech?.stop()
            } catch (_: Throwable) {}
        }
        _isSpeaking.value = false
    }

    fun clearRecognizedText() {
        _recognizedText.value = ""
        _partialSpeechText.value = ""
        lastPartialText = ""
    }

    fun setRecognizedText(text: String) {
        _recognizedText.value = text
    }

    fun getCurrentLanguageCode(): String = currentLanguageCode

    fun setCurrentLanguageCode(code: String) {
        currentLanguageCode = code
    }

    fun setHandsFreeAutoSend(enabled: Boolean) {
        _handsFreeAutoSend.value = enabled
    }

    fun setHandsFreeAutoSpeak(enabled: Boolean) {
        _handsFreeAutoSpeak.value = enabled
    }

    fun setHandsFreeQuestioningActive(active: Boolean) {
        _isHandsFreeQuestioningActive.value = active
    }

    /**
     * Builds standard Android RecognizerIntent for hands-free voice questioning or system sheet fallback.
     */
    fun createRecognizerIntent(
        prompt: String = "Speak a command or ask Nexora AI...",
        languageCode: String = currentLanguageCode
    ): Intent {
        return Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, languageCode)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, languageCode)
            putExtra(RecognizerIntent.EXTRA_ONLY_RETURN_LANGUAGE_PREFERENCE, false)
            putExtra(RecognizerIntent.EXTRA_PROMPT, prompt)
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 5)
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
            putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_MINIMUM_LENGTH_MILLIS, 1500L)
            putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_COMPLETE_SILENCE_LENGTH_MILLIS, 1400L)
            putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_POSSIBLY_COMPLETE_SILENCE_LENGTH_MILLIS, 1200L)
        }
    }

    /**
     * Extracts recognized candidate text list from RecognizerIntent activity result.
     */
    fun parseRecognizerResults(data: Intent?): List<String> {
        return data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS) ?: emptyList()
    }

    fun destroy() {
        try {
            _isContinuousActive.value = false
            pendingSpeech = null
            cancelPendingRestart()
            cancelFallbackDone()
            cancelSpeakingWatchdog()
            speechRecognizer?.destroy()
            textToSpeech?.stop()
            textToSpeech?.shutdown()
        } catch (_: Throwable) {
            // Ignore
        }
    }
}
