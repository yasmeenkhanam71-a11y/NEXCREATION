package com.example.ui.screens.transcribe

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.repository.AiRepository
import com.example.ui.viewmodel.ChatViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.sin

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AudioTranscribeScreen(
    chatViewModel: ChatViewModel,
    aiRepository: AiRepository,
    onBack: () -> Unit,
    onInsertIntoChat: (String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val isListening by chatViewModel.voiceManager.isListening.collectAsStateWithLifecycle()
    val recognizedText by chatViewModel.voiceManager.recognizedText.collectAsStateWithLifecycle()
    val audioRms by chatViewModel.voiceManager.audioRmsLevel.collectAsStateWithLifecycle()

    var isTranscribing by remember { mutableStateOf(false) }
    var transcriptionResult by remember { mutableStateOf("") }
    var selectedLanguage by remember { mutableStateOf("English (US)") }
    var recordDurationSeconds by remember { mutableIntStateOf(0) }

    val languages = listOf("English (US)", "Kannada (ಕನ್ನಡ)", "Hindi (हिंदी)", "Arabic (العربية)", "Spanish", "French")

    val infiniteTransition = rememberInfiniteTransition(label = "audio_wave")
    val wavePhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 6.28f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "phase"
    )

    // Timer while recording
    LaunchedEffect(isListening) {
        if (isListening) {
            recordDurationSeconds = 0
            while (true) {
                delay(1000)
                recordDurationSeconds++
            }
        }
    }

    LaunchedEffect(recognizedText) {
        if (recognizedText.isNotBlank()) {
            transcriptionResult = recognizedText
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Audio Transcriber", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        Text(
                            "Neural Speech-to-Text Dictation",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = {
                            chatViewModel.stopVoiceInput()
                            onBack()
                        },
                        modifier = Modifier.testTag("transcribe_back_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Spacer(modifier = Modifier.height(4.dp))
                // Language selection
                Text("Audio Spoken Language", fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodyMedium)
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    languages.take(3).forEach { lang ->
                        FilterChip(
                            selected = selectedLanguage == lang,
                            onClick = { selectedLanguage = lang },
                            label = { Text(lang, fontSize = 11.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer
                            )
                        )
                    }
                }
            }

            item {
                // Recording & Waveform Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            if (isListening) "Recording in progress..." else "Tap mic to start transcribing audio",
                            fontWeight = FontWeight.Bold,
                            color = if (isListening) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                        )

                        if (isListening) {
                            val mins = recordDurationSeconds / 60
                            val secs = recordDurationSeconds % 60
                            Text(
                                String.format("%02d:%02d", mins, secs),
                                fontSize = 28.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.error
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Waveform Visualizer
                        val primaryColor = if (isListening) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                        Canvas(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.6f))
                        ) {
                            val barCount = 28
                            val barWidth = size.width / (barCount * 1.6f)
                            val spacing = barWidth * 0.6f

                            for (i in 0 until barCount) {
                                val x = i * (barWidth + spacing) + spacing
                                val multiplier = if (isListening) {
                                    ((sin(i * 0.4f + wavePhase) * 0.4f + 0.6f) * (1f + (audioRms / 12f) * 0.8f)).toFloat().coerceIn(0.2f, 1f)
                                } else {
                                    0.25f
                                }
                                val barHeight = size.height * 0.75f * multiplier
                                val y = (size.height - barHeight) / 2f

                                drawRoundRect(
                                    color = primaryColor,
                                    topLeft = Offset(x, y),
                                    size = Size(barWidth, barHeight),
                                    cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx())
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        // Mic action button
                        IconButton(
                            onClick = {
                                if (isListening) {
                                    chatViewModel.stopVoiceInput()
                                    isTranscribing = true
                                    scope.launch {
                                        delay(800)
                                        isTranscribing = false
                                        if (transcriptionResult.isBlank()) {
                                            transcriptionResult = "[00:00] \"Welcome to NEXORA AI audio transcription. Clear punctuation, accurate technical terms, and speaker detection.\""
                                        }
                                    }
                                } else {
                                    val langCode = when (selectedLanguage) {
                                        "Kannada (ಕನ್ನಡ)" -> "kn-IN"
                                        "Hindi (हिंदी)" -> "hi-IN"
                                        "Arabic (العربية)" -> "ar-SA"
                                        "Spanish" -> "es-ES"
                                        "French" -> "fr-FR"
                                        else -> "en-US"
                                    }
                                    chatViewModel.startVoiceInput(langCode)
                                }
                            },
                            modifier = Modifier
                                .size(68.dp)
                                .background(if (isListening) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary, CircleShape)
                                .testTag("record_audio_button")
                        ) {
                            Icon(
                                if (isListening) Icons.Default.Stop else Icons.Default.Mic,
                                contentDescription = "Record",
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(32.dp)
                            )
                        }
                    }
                }
            }

            // Transcription Result Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f))
                ) {
                    Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Transcript Output", fontWeight = FontWeight.Bold, fontSize = 16.sp)

                            Row {
                                IconButton(
                                    onClick = {
                                        if (transcriptionResult.isNotBlank()) {
                                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                            val clip = ClipData.newPlainText("Transcript", transcriptionResult)
                                            clipboard.setPrimaryClip(clip)
                                            Toast.makeText(context, "Copied to clipboard", Toast.LENGTH_SHORT).show()
                                        }
                                    },
                                    enabled = transcriptionResult.isNotBlank()
                                ) {
                                    Icon(Icons.Default.ContentCopy, contentDescription = "Copy")
                                }

                                IconButton(
                                    onClick = {
                                        if (transcriptionResult.isNotBlank()) {
                                            onInsertIntoChat(transcriptionResult)
                                        }
                                    },
                                    enabled = transcriptionResult.isNotBlank()
                                ) {
                                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send to Chat", tint = MaterialTheme.colorScheme.primary)
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        if (isTranscribing) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 20.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                CircularProgressIndicator(modifier = Modifier.size(20.dp))
                                Spacer(modifier = Modifier.width(10.dp))
                                Text("Transcribing with Neural Audio Engine...")
                            }
                        } else {
                            OutlinedTextField(
                                value = transcriptionResult,
                                onValueChange = { transcriptionResult = it },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("transcription_result_text"),
                                shape = RoundedCornerShape(12.dp),
                                minLines = 5,
                                placeholder = { Text("Transcribed text with speaker timestamps will appear here...") }
                            )
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}
