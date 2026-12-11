package com.example.ui.components

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MicOff
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.service.VoiceManager
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.Nexarvis3DBevelBorderGradient
import com.example.ui.theme.Nexarvis3DCardSurfaceGradient
import com.example.ui.theme.NexarvisBg
import com.example.ui.theme.NexarvisBorder
import com.example.ui.theme.NexarvisCyan
import com.example.ui.theme.NexarvisError
import com.example.ui.theme.NexarvisPrimaryBlue
import com.example.ui.theme.NexarvisSecondaryText
import com.example.ui.theme.NexarvisSuccess
import com.example.ui.theme.NexarvisSurface
import com.example.ui.theme.NexarvisSurfaceElevated
import com.example.ui.theme.NexarvisWhiteText
import com.example.ui.theme.SpaceGroteskFontFamily

/**
 * Snapshot of the currently active quiz question for Voice-Controlled Quiz Mode.
 */
data class VoiceQuizQuestionSnapshot(
    val questionIndex: Int,
    val totalQuestions: Int,
    val prompt: String,
    val options: List<String>,
    val expectsNumeric: Boolean = false,
    val numericUnit: String = ""
)

/**
 * Result returned by the hosting quiz screen after applying a spoken answer or command.
 */
data class VoiceQuizFeedback(
    val statusText: String,
    val spokenFeedback: String,
    val isPositive: Boolean? = null,
    val autoAdvanceAfterSpeech: Boolean = false
)

/**
 * Hands-free Voice-Controlled Quiz Mode bar that reads questions aloud via TextToSpeech,
 * listens via Android SpeechRecognizer for spoken answers ("Option A", "Option B", numeric values,
 * "Next", "Repeat", "Submit"), grades immediately, speaks feedback, and advances without tapping.
 */
@Composable
fun VoiceQuizControlBar(
    activeQuestion: VoiceQuizQuestionSnapshot?,
    isQuizSubmitted: Boolean,
    isVoiceModeEnabled: Boolean,
    onToggleVoiceMode: (Boolean) -> Unit,
    onVoiceCommand: (VoiceQuizCommand) -> VoiceQuizFeedback,
    onAutoAdvance: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val voiceManager = remember(context) { VoiceManager(context.applicationContext) }
    val isListening by voiceManager.isListening.collectAsStateWithLifecycle()
    val isSpeaking by voiceManager.isSpeaking.collectAsStateWithLifecycle()
    val partialSpeech by voiceManager.partialSpeechText.collectAsStateWithLifecycle()
    val audioRms by voiceManager.audioRmsLevel.collectAsStateWithLifecycle()

    var statusBanner by remember { mutableStateOf("Say \"Option A\", \"Option B\", \"Next\", or \"Submit\"") }
    var lastHeardTranscript by remember { mutableStateOf("") }
    var lastFeedbackPositive by remember { mutableStateOf<Boolean?>(null) }
    var permissionDeniedMessage by remember { mutableStateOf<String?>(null) }
    var pendingAutoAdvance by remember { mutableStateOf(false) }

    val latestQuestion by rememberUpdatedState(activeQuestion)
    val latestVoiceEnabled by rememberUpdatedState(isVoiceModeEnabled)
    val latestOnVoiceCommand by rememberUpdatedState(onVoiceCommand)
    val latestOnAutoAdvance by rememberUpdatedState(onAutoAdvance)
    val latestOnToggleVoiceMode by rememberUpdatedState(onToggleVoiceMode)

    val audioPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            permissionDeniedMessage = null
            latestOnToggleVoiceMode(true)
        } else {
            permissionDeniedMessage = "Microphone permission is needed for hands-free voice grading."
            latestOnToggleVoiceMode(false)
        }
    }

    fun requestVoiceMode(enable: Boolean) {
        if (!enable) {
            pendingAutoAdvance = false
            voiceManager.stopContinuousListening()
            voiceManager.stopSpeaking()
            onToggleVoiceMode(false)
            return
        }
        val granted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
        if (granted) {
            permissionDeniedMessage = null
            onToggleVoiceMode(true)
        } else {
            audioPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    fun speakQuestion(q: VoiceQuizQuestionSnapshot) {
        val script = VoiceQuizCommandParser.buildQuestionSpeechPrompt(
            questionNumber = q.questionIndex + 1,
            totalQuestions = q.totalQuestions,
            prompt = q.prompt,
            options = q.options,
            expectsNumeric = q.expectsNumeric,
            numericUnit = q.numericUnit
        )
        statusBanner = "Reading Question ${q.questionIndex + 1} of ${q.totalQuestions}…"
        voiceManager.speak(script)
    }

    // Wire recognition and TTS completion callbacks
    DisposableEffect(voiceManager) {
        voiceManager.onSpeechFinalResult = { spokenText ->
            if (latestVoiceEnabled) {
                lastHeardTranscript = spokenText
                val q = latestQuestion
                val parsed = VoiceQuizCommandParser.parse(
                    transcript = spokenText,
                    options = q?.options.orEmpty(),
                    expectsNumeric = q?.expectsNumeric == true
                )
                when (parsed) {
                    is VoiceQuizCommand.StopVoiceMode -> {
                        pendingAutoAdvance = false
                        voiceManager.stopContinuousListening()
                        voiceManager.stopSpeaking()
                        statusBanner = "Voice Quiz Mode paused."
                        lastFeedbackPositive = null
                        latestOnToggleVoiceMode(false)
                    }
                    is VoiceQuizCommand.RepeatQuestion -> {
                        if (q != null) {
                            lastFeedbackPositive = null
                            speakQuestion(q)
                        }
                    }
                    is VoiceQuizCommand.Unrecognized -> {
                        statusBanner = "Heard \"$spokenText\" — try \"Option A\", \"Option B\", \"Next\", or \"Submit\"."
                        lastFeedbackPositive = false
                        voiceManager.speak("I heard $spokenText. Please say Option A, B, C, or D.")
                    }
                    else -> {
                        val feedback = latestOnVoiceCommand(parsed)
                        statusBanner = feedback.statusText
                        lastFeedbackPositive = feedback.isPositive
                        pendingAutoAdvance = feedback.autoAdvanceAfterSpeech
                        if (feedback.spokenFeedback.isNotBlank()) {
                            voiceManager.speak(feedback.spokenFeedback)
                        } else if (feedback.autoAdvanceAfterSpeech) {
                            pendingAutoAdvance = false
                            latestOnAutoAdvance()
                        }
                    }
                }
            }
        }

        voiceManager.onSpeakingFinished = {
            if (latestVoiceEnabled) {
                if (pendingAutoAdvance) {
                    pendingAutoAdvance = false
                    latestOnAutoAdvance()
                } else if (!voiceManager.isListening.value) {
                    statusBanner = "Listening… say \"Option A\", \"Option B\", \"Repeat\", or \"Submit\""
                    voiceManager.startContinuousListening()
                }
            }
        }

        onDispose {
            voiceManager.onSpeechFinalResult = null
            voiceManager.onSpeakingFinished = null
            voiceManager.destroy()
        }
    }

    // Read the focused question whenever voice mode turns on or advances to a new question
    LaunchedEffect(isVoiceModeEnabled, activeQuestion?.questionIndex, activeQuestion?.prompt, isQuizSubmitted) {
        if (!isVoiceModeEnabled) {
            pendingAutoAdvance = false
            voiceManager.stopContinuousListening()
            voiceManager.stopSpeaking()
            return@LaunchedEffect
        }
        if (isQuizSubmitted) {
            voiceManager.startContinuousListening()
            statusBanner = "Quiz graded! Say \"Retry\" to play again or \"Stop voice\"."
            return@LaunchedEffect
        }
        val q = activeQuestion
        if (q != null) {
            voiceManager.startContinuousListening()
            speakQuestion(q)
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "voice_quiz_pulse")
    val pulse by infiniteTransition.animateFloat(
        initialValue = 0.55f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 850, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "mic_pulse"
    )

    val statusAccent = when {
        permissionDeniedMessage != null -> NexarvisError
        lastFeedbackPositive == true -> NexarvisSuccess
        lastFeedbackPositive == false -> NexarvisError
        isListening -> NexarvisCyan
        isSpeaking -> NexarvisPrimaryBlue
        else -> NexarvisSecondaryText
    }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = NexarvisSurface,
        border = BorderStroke(
            width = if (isVoiceModeEnabled) 1.4.dp else 1.dp,
            brush = if (isVoiceModeEnabled) {
                Nexarvis3DBevelBorderGradient
            } else {
                Brush.horizontalGradient(listOf(NexarvisBorder, NexarvisBorder))
            }
        ),
        modifier = modifier
            .fillMaxWidth()
            .testTag("voice_quiz_control_bar")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Nexarvis3DCardSurfaceGradient)
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Top Row: Mode Title + Hands-Free Switch
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(
                                if (isVoiceModeEnabled) {
                                    Brush.radialGradient(
                                        listOf(
                                            NexarvisCyan.copy(alpha = 0.35f * pulse),
                                            NexarvisPrimaryBlue.copy(alpha = 0.25f)
                                        )
                                    )
                                } else {
                                    Brush.radialGradient(listOf(NexarvisSurfaceElevated, NexarvisBg))
                                }
                            )
                            .clickable { requestVoiceMode(!isVoiceModeEnabled) }
                            .testTag("voice_quiz_mic_btn"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = when {
                                !isVoiceModeEnabled -> Icons.Rounded.MicOff
                                isSpeaking -> Icons.AutoMirrored.Rounded.VolumeUp
                                isListening -> Icons.Rounded.GraphicEq
                                else -> Icons.Rounded.Mic
                            },
                            contentDescription = if (isVoiceModeEnabled) "Stop Voice Quiz Mode" else "Start Voice Quiz Mode",
                            tint = if (isVoiceModeEnabled) NexarvisCyan else NexarvisSecondaryText,
                            modifier = Modifier.size(21.dp)
                        )
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "Voice-Controlled Quiz",
                                fontFamily = SpaceGroteskFontFamily,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = NexarvisWhiteText
                            )
                            if (isVoiceModeEnabled) {
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = (if (isListening) NexarvisSuccess else NexarvisPrimaryBlue).copy(alpha = 0.22f),
                                    border = BorderStroke(
                                        1.dp,
                                        if (isListening) NexarvisSuccess else NexarvisCyan
                                    )
                                ) {
                                    Text(
                                        text = when {
                                            isSpeaking -> "SPEAKING"
                                            isListening -> "LISTENING"
                                            else -> "HANDS-FREE"
                                        },
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isListening) NexarvisSuccess else NexarvisCyan,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                        Text(
                            text = if (isVoiceModeEnabled) {
                                "Speak \"Option A–D\", \"Next\", \"Repeat\", or \"Submit\""
                            } else {
                                "Hands-free grading — speak your answers without tapping"
                            },
                            fontFamily = InterFontFamily,
                            fontSize = 11.5.sp,
                            color = NexarvisSecondaryText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Switch(
                    checked = isVoiceModeEnabled,
                    onCheckedChange = { requestVoiceMode(it) },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = NexarvisPrimaryBlue,
                        uncheckedThumbColor = NexarvisSecondaryText,
                        uncheckedTrackColor = NexarvisBg
                    ),
                    modifier = Modifier.testTag("voice_quiz_mode_toggle")
                )
            }

            if (permissionDeniedMessage != null) {
                Text(
                    text = permissionDeniedMessage.orEmpty(),
                    fontFamily = InterFontFamily,
                    fontSize = 12.sp,
                    color = NexarvisError
                )
            }

            // Expanded Live Voice Feedback + Waveform + Action Pills
            AnimatedVisibility(
                visible = isVoiceModeEnabled,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    // Live RMS Audio Bars + Status Feedback
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = NexarvisBg,
                        border = BorderStroke(1.dp, statusAccent.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = statusBanner,
                                    fontFamily = InterFontFamily,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = NexarvisWhiteText,
                                    modifier = Modifier.weight(1f)
                                )
                                if (isListening) {
                                    Spacer(modifier = Modifier.width(8.dp))
                                    VoiceRmsMiniWaveform(audioRms = audioRms, pulse = pulse)
                                }
                            }

                            val transcriptDisplay = partialSpeech.ifBlank { lastHeardTranscript }
                            if (transcriptDisplay.isNotBlank()) {
                                Text(
                                    text = "Heard: \"$transcriptDisplay\"",
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 11.sp,
                                    color = statusAccent,
                                    modifier = Modifier.testTag("voice_quiz_heard_transcript")
                                )
                            }
                        }
                    }

                    // Quick Voice Controls (Read Aloud / Listen Now / Stop)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = NexarvisSurfaceElevated,
                            border = BorderStroke(1.dp, NexarvisBorder),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable(enabled = activeQuestion != null && !isQuizSubmitted) {
                                    activeQuestion?.let { speakQuestion(it) }
                                }
                                .testTag("voice_quiz_read_btn")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.RecordVoiceOver,
                                    contentDescription = "Read Question Aloud",
                                    tint = NexarvisCyan,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Read Q${(activeQuestion?.questionIndex ?: 0) + 1}",
                                    fontFamily = InterFontFamily,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = NexarvisWhiteText
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (isListening) NexarvisPrimaryBlue else NexarvisSurfaceElevated,
                            border = BorderStroke(1.dp, if (isListening) NexarvisCyan else NexarvisBorder),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable {
                                    if (isSpeaking) {
                                        voiceManager.stopSpeaking()
                                    }
                                    if (isListening) {
                                        voiceManager.stopListening()
                                        statusBanner = "Mic paused — tap Listen to speak your answer."
                                    } else {
                                        statusBanner = "Listening… say \"Option A\", \"Option B\", or \"Submit\""
                                        voiceManager.startContinuousListening()
                                    }
                                }
                                .testTag("voice_quiz_listen_toggle_btn")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = if (isListening) Icons.Rounded.Stop else Icons.Rounded.Mic,
                                    contentDescription = if (isListening) "Pause Microphone" else "Listen for Answer",
                                    tint = if (isListening) Color.White else NexarvisCyan,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (isListening) "Listening…" else "Speak Answer",
                                    fontFamily = InterFontFamily,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color.White
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun VoiceRmsMiniWaveform(audioRms: Float, pulse: Float) {
    val norm = (audioRms / 10f).coerceIn(0.15f, 1f)
    Row(
        horizontalArrangement = Arrangement.spacedBy(3.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        val weights = listOf(0.55f, 0.95f, 0.72f, 1.0f, 0.6f)
        weights.forEachIndexed { idx, w ->
            val h = (6f + (14f * norm * w * (if (idx % 2 == 0) pulse else (1.35f - pulse * 0.35f)))).coerceIn(5f, 20f)
            Box(
                modifier = Modifier
                    .width(3.dp)
                    .height(h.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(NexarvisCyan)
            )
        }
    }
}
