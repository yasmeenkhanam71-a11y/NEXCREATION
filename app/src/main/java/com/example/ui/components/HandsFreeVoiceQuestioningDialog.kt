package com.example.ui.components

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.speech.RecognizerIntent
import android.widget.Toast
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
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.QuestionAnswer
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.service.VoiceManager
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.DarkSurfaceVariant
import com.example.ui.theme.FuturisticCyanAccent
import com.example.ui.theme.FuturisticGoldDark
import com.example.ui.theme.FuturisticGoldLight
import com.example.ui.theme.FuturisticGoldPrimary
import com.example.ui.theme.PrimaryIndigo
import com.example.ui.theme.SecondaryCyan
import com.example.ui.viewmodel.ChatViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

data class VoiceQuestionDialogue(
    val speaker: String, // "You", "AI Assistant"
    val text: String,
    val timestamp: Long = System.currentTimeMillis()
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HandsFreeVoiceQuestioningDialog(
    chatViewModel: ChatViewModel,
    initialPrompt: String = "Ask Nexora AI anything (Hands-Free Voice)...",
    contextTitle: String = "Nexora AI Assistant",
    onDismiss: () -> Unit,
    onDirectSendQuestion: (String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val isListening by chatViewModel.voiceManager.isListening.collectAsStateWithLifecycle()
    val isSpeaking by chatViewModel.voiceManager.isSpeaking.collectAsStateWithLifecycle()
    val recognizedLiveText by chatViewModel.voiceManager.recognizedText.collectAsStateWithLifecycle()
    val audioRmsLevel by chatViewModel.voiceManager.audioRmsLevel.collectAsStateWithLifecycle()
    val uiState by chatViewModel.uiState.collectAsStateWithLifecycle()

    var autoSend by remember { mutableStateOf(true) }
    var autoSpeakAnswer by remember { mutableStateOf(true) }
    var continuousHandsFree by remember { mutableStateOf(true) }
    var selectedLanguageCode by remember { mutableStateOf(chatViewModel.voiceManager.getCurrentLanguageCode()) }
    var showLanguageDropdown by remember { mutableStateOf(false) }

    var lastRecognizedQuestion by remember { mutableStateOf("") }
    var candidatePhrases by remember { mutableStateOf<List<String>>(emptyList()) }
    var statusMessage by remember { mutableStateOf("Tap the microphone or start speaking your question") }

    val recentExchanges = remember { mutableStateListOf<VoiceQuestionDialogue>() }
    val listState = rememberLazyListState()

    // Permission checker
    var hasAudioPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.RECORD_AUDIO
            ) == PackageManager.PERMISSION_GRANTED
        )
    }

    // STT RecognizerIntent launcher
    val speechRecognizerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK && result.data != null) {
            val matches = chatViewModel.voiceManager.parseRecognizerResults(result.data)
            if (matches.isNotEmpty()) {
                val primarySpoken = matches[0].trim()
                candidatePhrases = matches
                lastRecognizedQuestion = primarySpoken
                statusMessage = "Question captured: \"$primarySpoken\""

                recentExchanges.add(VoiceQuestionDialogue("You", primarySpoken))

                if (autoSend) {
                    onDirectSendQuestion(primarySpoken)
                    if (autoSpeakAnswer) {
                        statusMessage = "AI is thinking & responding aloud..."
                    }
                }
            } else {
                statusMessage = "No speech recognized. Please try speaking again."
            }
        } else {
            statusMessage = "Voice questioning cancelled or timed out."
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        hasAudioPermission = isGranted
        if (isGranted) {
            try {
                val intent = chatViewModel.voiceManager.createRecognizerIntent(
                    prompt = initialPrompt,
                    languageCode = selectedLanguageCode
                )
                speechRecognizerLauncher.launch(intent)
            } catch (e: Exception) {
                Toast.makeText(context, "Speech recognition unavailable: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        } else {
            Toast.makeText(context, "Microphone permission required for speech questioning", Toast.LENGTH_LONG).show()
        }
    }

    fun launchVoiceRecognition() {
        if (!hasAudioPermission) {
            permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
            return
        }

        try {
            val intent = chatViewModel.voiceManager.createRecognizerIntent(
                prompt = initialPrompt,
                languageCode = selectedLanguageCode
            )
            speechRecognizerLauncher.launch(intent)
        } catch (e: Exception) {
            // Fallback to in-app SpeechRecognizer
            chatViewModel.voiceManager.startListening(selectedLanguageCode)
        }
    }

    // Auto-launch recognition immediately when opening dialog for genuine hands-free speed
    LaunchedEffect(Unit) {
        delay(350)
        launchVoiceRecognition()
    }

    // Keep voice manager in sync when spoken answers finish and continuous mode is active
    DisposableEffect(Unit) {
        val originalSpeakingFinished = chatViewModel.voiceManager.onSpeakingFinished
        chatViewModel.voiceManager.onSpeakingFinished = {
            originalSpeakingFinished?.invoke()
            if (continuousHandsFree) {
                scope.launch {
                    delay(800)
                    statusMessage = "Listening for your next question..."
                    launchVoiceRecognition()
                }
            }
        }

        onDispose {
            chatViewModel.voiceManager.onSpeakingFinished = originalSpeakingFinished
            chatViewModel.voiceManager.stopListening()
            chatViewModel.voiceManager.stopSpeaking()
        }
    }

    // Watch for AI responses to auto-speak
    LaunchedEffect(uiState.isStreaming, uiState.streamingChunk) {
        if (!uiState.isStreaming && uiState.streamingChunk.isNotBlank() && autoSpeakAnswer) {
            val aiResponse = uiState.streamingChunk
            recentExchanges.add(VoiceQuestionDialogue("AI Assistant", aiResponse))
            chatViewModel.speakText(aiResponse)
        }
    }

    // Pulse animations for listening state
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_scale"
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("hands_free_voice_dialog"),
        shape = RoundedCornerShape(24.dp),
        containerColor = DarkSurface,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(Brush.linearGradient(listOf(FuturisticGoldPrimary, FuturisticGoldDark))),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.RecordVoiceOver,
                            contentDescription = null,
                            tint = Color.Black,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "Hands-Free Voice AI",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = Color.White
                        )
                        Text(
                            text = "Android RecognizerIntent STT",
                            fontSize = 11.sp,
                            color = FuturisticGoldLight
                        )
                    }
                }

                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.Gray)
                }
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                // Center Pulsing Voice Orb Button
                Box(
                    modifier = Modifier
                        .size(100.dp)
                        .scale(if (isListening || isSpeaking) pulseScale else 1f)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                listOf(
                                    when {
                                        isListening -> Color(0xFFF43F5E).copy(alpha = 0.4f)
                                        isSpeaking -> SecondaryCyan.copy(alpha = 0.4f)
                                        else -> FuturisticGoldPrimary.copy(alpha = 0.25f)
                                    },
                                    Color.Transparent
                                )
                            )
                        )
                        .clickable {
                            if (isSpeaking) {
                                chatViewModel.stopSpeaking()
                            } else {
                                launchVoiceRecognition()
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Surface(
                        shape = CircleShape,
                        color = when {
                            isListening -> Color(0xFFF43F5E)
                            isSpeaking -> SecondaryCyan
                            else -> FuturisticGoldPrimary
                        },
                        modifier = Modifier.size(68.dp),
                        shadowElevation = 6.dp
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = when {
                                    isListening -> Icons.Default.GraphicEq
                                    isSpeaking -> Icons.Default.VolumeUp
                                    else -> Icons.Default.Mic
                                },
                                contentDescription = "Voice Action",
                                tint = Color.Black,
                                modifier = Modifier.size(32.dp)
                            )
                        }
                    }
                }

                // Dynamic Status Pill
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFF131826),
                    border = BorderStroke(
                        1.dp,
                        when {
                            isListening -> Color(0xFFF43F5E).copy(alpha = 0.6f)
                            isSpeaking -> SecondaryCyan.copy(alpha = 0.6f)
                            else -> FuturisticGoldPrimary.copy(alpha = 0.4f)
                        }
                    )
                ) {
                    Text(
                        text = when {
                            isListening -> "🎤 Listening to your voice... (Speak now)"
                            isSpeaking -> "🔊 AI is vocalizing answer..."
                            lastRecognizedQuestion.isNotBlank() -> "Captured: \"$lastRecognizedQuestion\""
                            else -> statusMessage
                        },
                        fontSize = 12.sp,
                        color = when {
                            isListening -> Color(0xFFFDA4AF)
                            isSpeaking -> SecondaryCyan
                            else -> Color.White
                        },
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        textAlign = TextAlign.Center
                    )
                }

                // Spoken Transcript / Candidate Chips
                if (candidatePhrases.isNotEmpty()) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "Recognized Question Candidates:",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.LightGray
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            candidatePhrases.forEach { candidate ->
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = if (candidate == lastRecognizedQuestion) FuturisticGoldPrimary.copy(alpha = 0.25f) else Color(0xFF1E2538),
                                    border = BorderStroke(1.dp, if (candidate == lastRecognizedQuestion) FuturisticGoldPrimary else Color.DarkGray),
                                    modifier = Modifier.clickable {
                                        lastRecognizedQuestion = candidate
                                        onDirectSendQuestion(candidate)
                                    }
                                ) {
                                    Text(
                                        text = candidate,
                                        fontSize = 11.sp,
                                        color = if (candidate == lastRecognizedQuestion) FuturisticGoldLight else Color.White,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // Controls: Language & Hands-free Toggles
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color(0xFF181E2E),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Language Selector Row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Language, contentDescription = null, tint = SecondaryCyan, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Speech Language:", fontSize = 12.sp, color = Color.White, fontWeight = FontWeight.SemiBold)
                            }

                            Box {
                                val currentLang = VoiceManager.SUPPORTED_VOICE_LANGUAGES.find { it.code == selectedLanguageCode }
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = Color(0xFF242C42),
                                    border = BorderStroke(1.dp, SecondaryCyan.copy(alpha = 0.4f)),
                                    modifier = Modifier.clickable { showLanguageDropdown = true }
                                ) {
                                    Text(
                                        text = "${currentLang?.flag ?: "🌐"} ${currentLang?.displayName ?: selectedLanguageCode}",
                                        fontSize = 11.5.sp,
                                        color = SecondaryCyan,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }

                                DropdownMenu(
                                    expanded = showLanguageDropdown,
                                    onDismissRequest = { showLanguageDropdown = false },
                                    modifier = Modifier.background(DarkSurface)
                                ) {
                                    VoiceManager.SUPPORTED_VOICE_LANGUAGES.forEach { lang ->
                                        DropdownMenuItem(
                                            text = { Text("${lang.flag} ${lang.displayName}", color = Color.White, fontSize = 12.sp) },
                                            onClick = {
                                                selectedLanguageCode = lang.code
                                                chatViewModel.voiceManager.setCurrentLanguageCode(lang.code)
                                                showLanguageDropdown = false
                                            }
                                        )
                                    }
                                }
                            }
                        }

                        // Auto-Send Question Switch
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("Auto-Send Spoken Question", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
                                Text("Instantly asks AI without tapping Send", fontSize = 10.5.sp, color = Color.Gray)
                            }
                            Switch(
                                checked = autoSend,
                                onCheckedChange = { autoSend = it },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Color.Black,
                                    checkedTrackColor = FuturisticGoldPrimary
                                )
                            )
                        }

                        // Auto-Speak AI Answer Switch
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("Vocalize AI Answer (TTS)", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
                                Text("Reads response aloud via Text-to-Speech", fontSize = 10.5.sp, color = Color.Gray)
                            }
                            Switch(
                                checked = autoSpeakAnswer,
                                onCheckedChange = { autoSpeakAnswer = it },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Color.Black,
                                    checkedTrackColor = SecondaryCyan
                                )
                            )
                        }

                        // Continuous Hands-Free Loop Switch
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("Continuous Voice Loop", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
                                Text("Automatically prompts for follow-up questions", fontSize = 10.5.sp, color = Color.Gray)
                            }
                            Switch(
                                checked = continuousHandsFree,
                                onCheckedChange = { continuousHandsFree = it },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Color.Black,
                                    checkedTrackColor = FuturisticGoldPrimary
                                )
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { launchVoiceRecognition() },
                colors = ButtonDefaults.buttonColors(
                    containerColor = FuturisticGoldPrimary,
                    contentColor = Color.Black
                ),
                shape = RoundedCornerShape(10.dp)
            ) {
                Icon(Icons.Default.Mic, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Ask Question", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Done", color = Color.LightGray)
            }
        }
    )
}
