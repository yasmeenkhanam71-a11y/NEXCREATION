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
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale

class VoiceManager(private val context: Context) : TextToSpeech.OnInitListener {

    private var textToSpeech: TextToSpeech? = null
    private var isTtsReady = false

    private var speechRecognizer: SpeechRecognizer? = null
    private val mainHandler = Handler(Looper.getMainLooper())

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

    var onSpeechFinalResult: ((String) -> Unit)? = null
    var onSpeechPartialResult: ((String) -> Unit)? = null
    var onSpeakingFinished: (() -> Unit)? = null
    var onHandsFreeReadyForNextQuestion: (() -> Unit)? = null

    companion object {
        data class VoiceLanguage(val code: String, val displayName: String, val flag: String)

        val SUPPORTED_VOICE_LANGUAGES = listOf(
            VoiceLanguage("en-US", "English (US)", "🇺🇸"),
            VoiceLanguage("en-GB", "English (UK)", "🇬🇧"),
            VoiceLanguage("es-ES", "Spanish (Español)", "🇪🇸"),
            VoiceLanguage("fr-FR", "French (Français)", "🇫🇷"),
            VoiceLanguage("de-DE", "German (Deutsch)", "🇩🇪"),
            VoiceLanguage("hi-IN", "Hindi (हिन्दी)", "🇮🇳"),
            VoiceLanguage("ja-JP", "Japanese (日本語)", "🇯🇵"),
            VoiceLanguage("zh-CN", "Chinese (Mandarin)", "🇨🇳"),
            VoiceLanguage("ar-SA", "Arabic (العربية)", "🇸🇦"),
            VoiceLanguage("pt-BR", "Portuguese (Brasil)", "🇧🇷"),
            VoiceLanguage("it-IT", "Italian (Italiano)", "🇮🇹"),
            VoiceLanguage("ko-KR", "Korean (한국어)", "🇰🇷")
        )
    }

    init {
        textToSpeech = TextToSpeech(context.applicationContext, this)
        initSpeechRecognizer()
    }

    private fun initSpeechRecognizer() {
        mainHandler.post {
            try {
                speechRecognizer?.destroy()
            } catch (_: Exception) {}

            if (SpeechRecognizer.isRecognitionAvailable(context)) {
                speechRecognizer = SpeechRecognizer.createSpeechRecognizer(context).apply {
                    setRecognitionListener(object : RecognitionListener {
                        override fun onReadyForSpeech(params: Bundle?) {
                            _isListening.value = true
                            isRestartingRecognition = false
                        }

                        override fun onBeginningOfSpeech() {
                            _isListening.value = true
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
                            
                            // In continuous hands-free mode, gracefully restart listening on non-fatal silence timeouts or client busy
                            if (_isContinuousActive.value && !_isSpeaking.value && !_isAiThinking.value) {
                                if (error == SpeechRecognizer.ERROR_RECOGNIZER_BUSY || error == SpeechRecognizer.ERROR_CLIENT) {
                                    mainHandler.postDelayed({
                                        initSpeechRecognizer()
                                        scheduleContinuousRestart(currentLanguageCode, delayMs = 350)
                                    }, 200)
                                } else {
                                    scheduleContinuousRestart(currentLanguageCode, delayMs = 400)
                                }
                            }
                        }

                        override fun onResults(results: Bundle?) {
                            val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                            if (!matches.isNullOrEmpty()) {
                                val recognized = matches[0].trim()
                                if (recognized.isNotBlank()) {
                                    _recognizedText.value = recognized
                                    _partialSpeechText.value = ""
                                    onSpeechFinalResult?.invoke(recognized)
                                }
                            }
                            _isListening.value = false
                            _audioRmsLevel.value = 0f
                        }

                        override fun onPartialResults(partialResults: Bundle?) {
                            val matches = partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                            if (!matches.isNullOrEmpty()) {
                                val partial = matches[0]
                                _recognizedText.value = partial
                                _partialSpeechText.value = partial
                                onSpeechPartialResult?.invoke(partial)
                            }
                        }

                        override fun onEvent(eventType: Int, params: Bundle?) {}
                    })
                }
            }
        }
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            isTtsReady = true
            textToSpeech?.language = Locale.getDefault()
            textToSpeech?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                override fun onStart(utteranceId: String?) {
                    _isSpeaking.value = true
                    // Pause speech recognition while tutor is vocalizing
                    if (_isListening.value) {
                        mainHandler.post { stopListening() }
                    }
                }

                override fun onDone(utteranceId: String?) {
                    _isSpeaking.value = false
                    mainHandler.post {
                        onSpeakingFinished?.invoke()
                        // Automatically rearm continuous listening for student's follow-up question
                        if (_isContinuousActive.value && !_isAiThinking.value) {
                            scheduleContinuousRestart(currentLanguageCode, delayMs = 450)
                        }
                    }
                }

                @Deprecated("Deprecated in Java")
                override fun onError(utteranceId: String?) {
                    _isSpeaking.value = false
                    mainHandler.post {
                        onSpeakingFinished?.invoke()
                        if (_isContinuousActive.value && !_isAiThinking.value) {
                            scheduleContinuousRestart(currentLanguageCode, delayMs = 450)
                        }
                    }
                }
            })
        }
    }

    fun startListening(languageCode: String = "en-US") {
        currentLanguageCode = languageCode
        mainHandler.post {
            if (_isSpeaking.value || _isAiThinking.value) return@post
            if (speechRecognizer == null) {
                initSpeechRecognizer()
            }
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, languageCode)
                putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
                putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_MINIMUM_LENGTH_MILLIS, 1500L)
                putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_COMPLETE_SILENCE_LENGTH_MILLIS, 1500L)
                putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_POSSIBLY_COMPLETE_SILENCE_LENGTH_MILLIS, 1200L)
            }
            try {
                speechRecognizer?.startListening(intent)
                _isListening.value = true
            } catch (e: Exception) {
                _isListening.value = false
            }
        }
    }

    fun startContinuousListening(languageCode: String = "en-US") {
        _isContinuousActive.value = true
        currentLanguageCode = languageCode
        startListening(languageCode)
    }

    fun stopContinuousListening() {
        _isContinuousActive.value = false
        mainHandler.removeCallbacksAndMessages(null)
        stopListening()
    }

    fun notifyAiThinkingStarted() {
        _isAiThinking.value = true
        mainHandler.removeCallbacksAndMessages(null)
        stopListening()
    }

    fun notifyAiThinkingFinished() {
        _isAiThinking.value = false
    }

    private fun scheduleContinuousRestart(languageCode: String, delayMs: Long = 400) {
        if (!_isContinuousActive.value || isRestartingRecognition || _isAiThinking.value) return
        isRestartingRecognition = true
        mainHandler.postDelayed({
            if (_isContinuousActive.value && !_isSpeaking.value && !_isAiThinking.value) {
                try {
                    startListening(languageCode)
                } catch (_: Exception) {
                    initSpeechRecognizer()
                    startListening(languageCode)
                }
            }
            isRestartingRecognition = false
        }, delayMs)
    }

    fun stopListening() {
        mainHandler.post {
            try {
                speechRecognizer?.stopListening()
            } catch (e: Exception) {
                // Ignore
            }
            _isListening.value = false
            _audioRmsLevel.value = 0f
        }
    }

    fun speak(text: String, pitch: Float = 1.0f, speed: Float = 1.0f) {
        if (!isTtsReady || textToSpeech == null) return
        stopSpeaking()
        textToSpeech?.setPitch(pitch)
        textToSpeech?.setSpeechRate(speed)
        // Clean markdown symbols for natural TTS speech
        val cleanedText = text
            .replace(Regex("\\*\\*(.*?)\\*\\*"), "$1")
            .replace(Regex("#+\\s"), "")
            .replace(Regex("`{1,3}.*?`{1,3}"), "code block")
            .replace("$$", "")
            .replace(Regex("[_~]"), "")

        val utteranceId = "intellia_${System.currentTimeMillis()}"
        textToSpeech?.speak(cleanedText, TextToSpeech.QUEUE_FLUSH, null, utteranceId)
    }

    fun stopSpeaking() {
        if (isTtsReady) {
            textToSpeech?.stop()
            _isSpeaking.value = false
        }
    }

    fun clearRecognizedText() {
        _recognizedText.value = ""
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
     * Builds standard Android RecognizerIntent for hands-free voice questioning
     */
    fun createRecognizerIntent(
        prompt: String = "Ask Nexora AI anything (Hands-Free Voice)...",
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
            putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_MINIMUM_LENGTH_MILLIS, 2000L)
            putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_COMPLETE_SILENCE_LENGTH_MILLIS, 1500L)
            putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_POSSIBLY_COMPLETE_SILENCE_LENGTH_MILLIS, 1500L)
        }
    }

    /**
     * Extracts recognized candidate text list from RecognizerIntent activity result
     */
    fun parseRecognizerResults(data: Intent?): List<String> {
        return data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS) ?: emptyList()
    }

    fun destroy() {
        try {
            _isContinuousActive.value = false
            mainHandler.removeCallbacksAndMessages(null)
            speechRecognizer?.destroy()
            textToSpeech?.stop()
            textToSpeech?.shutdown()
        } catch (e: Exception) {
            // Ignore
        }
    }
}
