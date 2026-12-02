package com.example.ui.screens.study

import android.Manifest
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.pm.PackageManager
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Translate
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.service.VoiceInteractionState
import com.example.service.VoiceCommandType
import com.example.ui.theme.FuturisticGoldPrimary
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.ui.theme.PrimaryIndigo
import com.example.ui.theme.SecondaryCyan
import com.example.ui.viewmodel.ChatViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.cos
import kotlin.math.sin

data class TutorLanguage(val name: String, val code: String, val flag: String)
data class TutorPersona(val name: String, val role: String, val pitch: Float, val speed: Float)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VoiceTutorScreen(
    chatViewModel: ChatViewModel,
    onBack: () -> Unit,
    onOpenInChat: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val uiState by chatViewModel.uiState.collectAsState()
    val currentMessages by chatViewModel.currentMessages.collectAsState()

    val isListening by chatViewModel.voiceManager.isListening.collectAsState()
    val isSpeaking by chatViewModel.voiceManager.isSpeaking.collectAsState()
    val recognizedText by chatViewModel.voiceManager.recognizedText.collectAsState()
    val audioRmsLevel by chatViewModel.voiceManager.audioRmsLevel.collectAsState()
    val partialSpeechText by chatViewModel.voiceManager.partialSpeechText.collectAsStateWithLifecycle()

    val interactionModule = remember { chatViewModel.voiceManager.interactionModule }
    val interactionState by interactionModule.interactionState.collectAsStateWithLifecycle()
    val liveSpokenDraft by interactionModule.liveSpokenDraft.collectAsStateWithLifecycle()
    val lastDetectedCommand by interactionModule.lastDetectedCommand.collectAsStateWithLifecycle()

    var showSettingsSheet by remember { mutableStateOf(false) }
    var hasRecordPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasRecordPermission = granted
        if (granted) {
            chatViewModel.startVoiceInput(uiState.voiceTutorLanguage)
        } else {
            Toast.makeText(context, "Microphone permission is required for voice tutoring", Toast.LENGTH_LONG).show()
        }
    }

    val languages = listOf(
        TutorLanguage("English (US)", "en-US", "🇺🇸"),
        TutorLanguage("Kannada (ಕನ್ನಡ)", "kn-IN", "🇮🇳"),
        TutorLanguage("Hindi (हिंदी)", "hi-IN", "🇮🇳"),
        TutorLanguage("Arabic (العربية)", "ar-SA", "🇸🇦"),
        TutorLanguage("English (UK)", "en-GB", "🇬🇧")
    )

    val personas = listOf(
        TutorPersona("Prof. Nova", "STEM & Calculus Specialist", 1.0f, 1.0f),
        TutorPersona("Dr. Anand", "Bilingual Explanations & Science", 0.95f, 0.95f),
        TutorPersona("Madam Clara", "Literature, Languages & History", 1.15f, 1.0f),
        TutorPersona("Coach Aria", "Fast-Paced Socratic Motivator", 1.05f, 1.15f)
    )

    val subjects = listOf("Mathematics", "Science", "Kannada", "Hindi", "English", "Social Science", "Arabic")

    val quickQuestions = when (uiState.subject.lowercase()) {
        "mathematics", "math" -> listOf(
            "Explain the Pythagorean theorem with a real example",
            "How do I solve quadratic equations step by step?",
            "What is the intuitive meaning of a derivative?",
            "Quiz me on trigonometry fundamentals"
        )
        "science" -> listOf(
            "Explain Newton's three laws of motion simply",
            "How does photosynthesis convert sunlight to energy?",
            "What is the difference between speed and velocity?",
            "Explain the atomic structure of carbon"
        )
        "kannada" -> listOf(
            "ಕನ್ನಡ ವ್ಯಾಕರಣದ ಸಂಧಿಗಳನ್ನು ವಿವರಿಸಿ",
            "ಕನ್ನಡದ ಪ್ರಮುಖ ಕವಿಗಳ ಬಗ್ಗೆ ತಿಳಿಸಿ",
            "ಗಾದೆ ಮಾತಿನ ಅರ್ಥ ಮತ್ತು ವಿವರಣೆ ನೀಡಿ",
            "ಪರೀಕ್ಷೆಗೆ ಪ್ರಬಂಧ ಬರೆಯುವ ಸೂತ್ರಗಳು"
        )
        "hindi" -> listOf(
            "हिंदी में संज्ञा और सर्वनाम के भेद बताएं",
            "कबीर के दोहों का सरल भावार्थ समझाइए",
            "निबंध लेखन के मुख्य चरण क्या हैं?",
            "उपसर्ग और प्रत्यय में क्या अंतर है?"
        )
        "arabic" -> listOf(
            "اشرح قواعد المبتدأ والخبر بالتفصيل",
            "ما هي علامات الإعراب الأصلية والفرعية؟",
            "كيف أفرق بين النعت والحال في الجملة؟",
            "قدم لي ملخصاً لقواعد كان وأخواتها"
        )
        else -> listOf(
            "Explain this topic in simple terms",
            "Walk me through a step-by-step example",
            "Quiz me on key concepts",
            "Summarize the 3 most important points"
        )
    }

    // Set up voice interaction module for continuous hands-free dialogue
    DisposableEffect(uiState.voiceTutorHandsFree, uiState.voiceTutorLanguage, hasRecordPermission) {
        if (uiState.voiceTutorHandsFree && hasRecordPermission) {
            interactionModule.startHandsFreeSession(
                languageCode = uiState.voiceTutorLanguage,
                onQuestionSubmitted = { finalSpeech ->
                    if (finalSpeech.isNotBlank()) {
                        chatViewModel.sendVoiceTutorMessage(finalSpeech)
                    }
                },
                onQuizRequested = {
                    chatViewModel.sendVoiceTutorMessage("Quiz me on ${uiState.subject} with a diagnostic question.")
                },
                onSimplerRequested = {
                    chatViewModel.sendVoiceTutorMessage("Can you explain that again in much simpler terms with an everyday analogy?")
                }
            )
        } else {
            chatViewModel.voiceManager.onSpeechFinalResult = { finalSpeech ->
                if (finalSpeech.isNotBlank()) {
                    chatViewModel.sendVoiceTutorMessage(finalSpeech)
                }
            }
        }

        onDispose {
            interactionModule.stopHandsFreeSession()
        }
    }

    val listState = rememberLazyListState()
    LaunchedEffect(currentMessages.size, uiState.isStreaming) {
        if (currentMessages.isNotEmpty()) {
            listState.animateScrollToItem(currentMessages.size - 1)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(Brush.linearGradient(listOf(Color(0xFF6366F1), SecondaryCyan))),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Psychology, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "${uiState.subject} Voice Tutor",
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(
                                            when {
                                                interactionState == VoiceInteractionState.SPEAKING || isSpeaking -> Color(0xFF10B981)
                                                interactionState == VoiceInteractionState.LISTENING || isListening -> Color(0xFFEF4444)
                                                interactionState == VoiceInteractionState.PROCESSING || uiState.isStreaming -> PrimaryIndigo
                                                interactionState == VoiceInteractionState.PAUSED -> Color(0xFFF59E0B)
                                                uiState.voiceTutorHandsFree -> PrimaryIndigo.copy(alpha = 0.85f)
                                                else -> Color(0xFF6366F1).copy(alpha = 0.2f)
                                            }
                                        )
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = when {
                                            interactionState == VoiceInteractionState.SPEAKING || isSpeaking -> "SPEAKING"
                                            interactionState == VoiceInteractionState.LISTENING || isListening -> "LISTENING"
                                            interactionState == VoiceInteractionState.PROCESSING || uiState.isStreaming -> "THINKING"
                                            interactionState == VoiceInteractionState.PAUSED -> "PAUSED"
                                            uiState.voiceTutorHandsFree -> "HANDS-FREE"
                                            else -> "READY"
                                        },
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                }
                            }
                            Text(
                                text = "${uiState.voiceTutorPersona.substringBefore(" (")} • ${uiState.studyLevel}",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                },
                navigationIcon = {
                    IconButton(onClick = {
                        chatViewModel.voiceManager.stopListening()
                        chatViewModel.voiceManager.stopSpeaking()
                        onBack()
                    }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(
                        onClick = { showSettingsSheet = true },
                        modifier = Modifier.testTag("voice_tutor_settings_button")
                    ) {
                        Icon(Icons.Default.Settings, contentDescription = "Settings", tint = MaterialTheme.colorScheme.onSurface)
                    }
                    IconButton(
                        onClick = {
                            chatViewModel.voiceManager.stopListening()
                            chatViewModel.voiceManager.stopSpeaking()
                            onOpenInChat()
                        },
                        modifier = Modifier.testTag("view_in_chat_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = "Open in Chat", tint = PrimaryIndigo)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            // Subject & Language Quick Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                LazyRow(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(subjects) { subj ->
                        val isSelected = uiState.subject.equals(subj, ignoreCase = true)
                        FilterChip(
                            selected = isSelected,
                            onClick = {
                                chatViewModel.setMode("VOICE_TUTOR", subj)
                                chatViewModel.startVoiceTutorSession(subj, uiState.studyLevel, uiState.voiceTutorPersona)
                            },
                            label = { Text(subj, fontSize = 11.5.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = PrimaryIndigo,
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                }
            }

            // Central Voice Orb & Visualizer
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(210.dp)
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                VoiceTutorOrbVisualizer(
                    isListening = interactionState == VoiceInteractionState.LISTENING || isListening,
                    isSpeaking = interactionState == VoiceInteractionState.SPEAKING || isSpeaking,
                    isThinking = interactionState == VoiceInteractionState.PROCESSING || uiState.isStreaming,
                    audioLevel = audioRmsLevel,
                    onOrbClicked = {
                        if (interactionState == VoiceInteractionState.SPEAKING || isSpeaking) {
                            chatViewModel.voiceManager.stopSpeaking()
                        } else if (interactionState == VoiceInteractionState.LISTENING || isListening) {
                            if (uiState.voiceTutorHandsFree) {
                                interactionModule.pauseSession()
                            } else {
                                chatViewModel.voiceManager.stopListening()
                            }
                        } else if (interactionState == VoiceInteractionState.PAUSED) {
                            interactionModule.resumeSession()
                        } else {
                            if (hasRecordPermission) {
                                if (uiState.voiceTutorHandsFree) {
                                    interactionModule.startHandsFreeSession(
                                        languageCode = uiState.voiceTutorLanguage,
                                        onQuestionSubmitted = { chatViewModel.sendVoiceTutorMessage(it) }
                                    )
                                } else {
                                    chatViewModel.startVoiceInput(uiState.voiceTutorLanguage)
                                }
                            } else {
                                permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                            }
                        }
                    }
                )
            }

            // Real-time speech preview banner or active status
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 2.dp),
                contentAlignment = Alignment.Center
            ) {
                val currentSpoken = partialSpeechText.ifBlank { liveSpokenDraft.ifBlank { recognizedText } }
                if ((interactionState == VoiceInteractionState.LISTENING || isListening) && currentSpoken.isNotBlank()) {
                    Card(
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Mic, contentDescription = null, tint = Color(0xFFEF4444), modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "“$currentSpoken”",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                } else {
                    Text(
                        text = when {
                            interactionState == VoiceInteractionState.SPEAKING || isSpeaking -> "🎙️ Tutor is answering... Tap orb to mute"
                            interactionState == VoiceInteractionState.PROCESSING || uiState.isStreaming -> "✨ Formulating step-by-step spoken answer..."
                            interactionState == VoiceInteractionState.PAUSED -> "⏸️ Hands-free Q&A paused • Tap orb or resume to continue"
                            interactionState == VoiceInteractionState.LISTENING || isListening -> "👂 Listening hands-free... Ask your question or command"
                            uiState.voiceTutorHandsFree -> "💬 Hands-Free Mode Active — Waiting for voice"
                            else -> "👉 Tap the microphone orb to ask a question"
                        },
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.Medium,
                        textAlign = TextAlign.Center
                    )
                }
            }

            // Quick Voice Command Shortcuts for Hands-Free Tutoring
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp)
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHighest,
                    border = BorderStroke(1.dp, PrimaryIndigo.copy(alpha = 0.4f)),
                    modifier = Modifier.clickable {
                        interactionModule.repeatLastExplanation()
                    }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("🔁", fontSize = 12.sp)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Repeat (Say \"Repeat that\")", fontSize = 11.sp, fontWeight = FontWeight.Medium)
                    }
                }

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHighest,
                    border = BorderStroke(1.dp, SecondaryCyan.copy(alpha = 0.4f)),
                    modifier = Modifier.clickable {
                        chatViewModel.sendVoiceTutorMessage("Quiz me on this concept with a diagnostic question.")
                    }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("📝", fontSize = 12.sp)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Quiz (Say \"Quiz me\")", fontSize = 11.sp, fontWeight = FontWeight.Medium)
                    }
                }

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHighest,
                    border = BorderStroke(1.dp, FuturisticGoldPrimary.copy(alpha = 0.4f)),
                    modifier = Modifier.clickable {
                        chatViewModel.sendVoiceTutorMessage("Can you explain that in simpler terms with an everyday analogy?")
                    }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("💡", fontSize = 12.sp)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Simpler (Say \"Explain simpler\")", fontSize = 11.sp, fontWeight = FontWeight.Medium)
                    }
                }

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHighest,
                    border = BorderStroke(1.dp, Color(0xFF10B981).copy(alpha = 0.4f)),
                    modifier = Modifier.clickable {
                        chatViewModel.sendVoiceTutorMessage("What is the next step to solve this?")
                    }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("📐", fontSize = 12.sp)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Next Step (Say \"Next step\")", fontSize = 11.sp, fontWeight = FontWeight.Medium)
                    }
                }

                if (uiState.voiceTutorHandsFree) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerHighest,
                        border = BorderStroke(1.dp, if (interactionState == VoiceInteractionState.PAUSED) Color(0xFF10B981) else Color(0xFFF59E0B)),
                        modifier = Modifier.clickable {
                            if (interactionState == VoiceInteractionState.PAUSED) {
                                interactionModule.resumeSession()
                            } else {
                                interactionModule.pauseSession()
                            }
                        }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(if (interactionState == VoiceInteractionState.PAUSED) "▶️" else "⏸️", fontSize = 12.sp)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (interactionState == VoiceInteractionState.PAUSED) "Resume" else "Pause (Say \"Pause\")",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Live Spoken Dialogue Stream (Conversation History)
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(horizontal = 16.dp),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                if (currentMessages.isEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(20.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .clip(CircleShape)
                                .background(PrimaryIndigo.copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = PrimaryIndigo, modifier = Modifier.size(28.dp))
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Speak Directly to Your ${uiState.subject} Tutor",
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleSmall,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Ask any homework problem, concept clarification, or exam question. The AI tutor will speak back in real-time.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            fontSize = 12.sp
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        // Quick Spoken Suggestions
                        Text(
                            text = "QUICK STUDY PROMPTS",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            quickQuestions.take(3).forEach { question ->
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            chatViewModel.sendVoiceTutorMessage(question)
                                        },
                                    shape = RoundedCornerShape(10.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(Icons.Default.Mic, contentDescription = null, tint = PrimaryIndigo, modifier = Modifier.size(14.dp))
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(text = question, fontSize = 11.5.sp, color = MaterialTheme.colorScheme.onSurface)
                                    }
                                }
                            }
                        }
                    }
                } else {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(currentMessages) { message ->
                            VoiceDialogueBubble(
                                isUser = message.role == "user",
                                content = message.content,
                                onReplaySpeech = {
                                    chatViewModel.voiceManager.speak(
                                        text = message.content,
                                        pitch = uiState.voiceTutorPitch,
                                        speed = uiState.voiceTutorSpeed
                                    )
                                },
                                onCopyText = {
                                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                    clipboard.setPrimaryClip(ClipData.newPlainText("Voice Tutor Transcript", message.content))
                                    Toast.makeText(context, "Copied to clipboard", Toast.LENGTH_SHORT).show()
                                }
                            )
                        }

                        if (uiState.isStreaming && uiState.streamingChunk.isNotBlank()) {
                            item {
                                VoiceDialogueBubble(
                                    isUser = false,
                                    content = uiState.streamingChunk,
                                    isStreaming = true,
                                    onReplaySpeech = {},
                                    onCopyText = {}
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Bottom Controller Bar
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 4.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Mute / Stop Talking button
                    IconButton(
                        onClick = {
                            if (isSpeaking) {
                                chatViewModel.voiceManager.stopSpeaking()
                            } else {
                                val lastAiMessage = currentMessages.lastOrNull { it.role == "model" }
                                if (lastAiMessage != null) {
                                    chatViewModel.voiceManager.speak(
                                        text = lastAiMessage.content,
                                        pitch = uiState.voiceTutorPitch,
                                        speed = uiState.voiceTutorSpeed
                                    )
                                }
                            }
                        },
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceContainerHighest)
                            .testTag("toggle_tts_playback_button")
                    ) {
                        Icon(
                            imageVector = if (isSpeaking) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
                            contentDescription = if (isSpeaking) "Mute AI" else "Replay AI",
                            tint = if (isSpeaking) Color(0xFFEF4444) else PrimaryIndigo,
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    // Main Voice Action Button
                    Button(
                        onClick = {
                            if (interactionState == VoiceInteractionState.SPEAKING || isSpeaking) {
                                chatViewModel.voiceManager.stopSpeaking()
                            } else if (interactionState == VoiceInteractionState.LISTENING || isListening) {
                                if (uiState.voiceTutorHandsFree) {
                                    interactionModule.pauseSession()
                                } else {
                                    chatViewModel.voiceManager.stopListening()
                                }
                            } else if (interactionState == VoiceInteractionState.PAUSED) {
                                interactionModule.resumeSession()
                            } else {
                                if (hasRecordPermission) {
                                    if (uiState.voiceTutorHandsFree) {
                                        interactionModule.startHandsFreeSession(
                                            languageCode = uiState.voiceTutorLanguage,
                                            onQuestionSubmitted = { chatViewModel.sendVoiceTutorMessage(it) }
                                        )
                                    } else {
                                        chatViewModel.startVoiceInput(uiState.voiceTutorLanguage)
                                    }
                                } else {
                                    permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                }
                            }
                        },
                        modifier = Modifier
                            .height(48.dp)
                            .weight(1f)
                            .padding(horizontal = 12.dp)
                            .testTag("voice_tutor_mic_action_button"),
                        shape = RoundedCornerShape(24.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = when {
                                interactionState == VoiceInteractionState.LISTENING || isListening -> Color(0xFFEF4444)
                                interactionState == VoiceInteractionState.PAUSED -> Color(0xFFF59E0B)
                                else -> PrimaryIndigo
                            }
                        )
                    ) {
                        Icon(
                            imageVector = when {
                                interactionState == VoiceInteractionState.LISTENING || isListening -> Icons.Default.Stop
                                interactionState == VoiceInteractionState.PAUSED -> Icons.Default.PlayArrow
                                else -> Icons.Default.Mic
                            },
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = when {
                                interactionState == VoiceInteractionState.LISTENING || isListening -> "Listening... Tap to Pause"
                                interactionState == VoiceInteractionState.PAUSED -> "Resume Hands-Free"
                                uiState.voiceTutorHandsFree -> "Start Hands-Free Q&A"
                                else -> "Tap to Speak Question"
                            },
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    }

                    // Hands-Free Toggle
                    IconButton(
                        onClick = {
                            val newMode = !uiState.voiceTutorHandsFree
                            chatViewModel.setVoiceTutorHandsFree(newMode)
                            Toast.makeText(
                                context,
                                if (newMode) "Hands-Free continuous mode enabled" else "Push-to-talk mode enabled",
                                Toast.LENGTH_SHORT
                            ).show()
                        },
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(
                                if (uiState.voiceTutorHandsFree) PrimaryIndigo.copy(alpha = 0.15f) else MaterialTheme.colorScheme.surfaceContainerHighest
                            )
                            .testTag("hands_free_toggle_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = "Hands-Free Continuous Mode",
                            tint = if (uiState.voiceTutorHandsFree) PrimaryIndigo else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }

    // Settings Bottom Sheet (Languages, Personas, Pitch, Speed, Auto-Speak)
    if (showSettingsSheet) {
        ModalBottomSheet(
            onDismissRequest = { showSettingsSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp)
                    .padding(bottom = 32.dp)
            ) {
                Text(
                    text = "🎙️ Voice Tutor Configuration",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(16.dp))

                // Tutor Persona Selector
                Text(
                    text = "TUTOR PERSONA & TEACHING STYLE",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(6.dp))
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    personas.forEach { persona ->
                        val isSelected = uiState.voiceTutorPersona.startsWith(persona.name)
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    chatViewModel.setVoiceTutorPersona("${persona.name} (${persona.role})")
                                    chatViewModel.setVoiceTutorPitch(persona.pitch)
                                    chatViewModel.setVoiceTutorSpeed(persona.speed)
                                },
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (isSelected) PrimaryIndigo.copy(alpha = 0.15f) else MaterialTheme.colorScheme.surfaceContainer
                            ),
                            border = if (isSelected) androidx.compose.foundation.BorderStroke(1.5.dp, PrimaryIndigo) else null
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(PrimaryIndigo.copy(alpha = 0.2f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Default.School, contentDescription = null, tint = PrimaryIndigo, modifier = Modifier.size(18.dp))
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(persona.name, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                    Text(persona.role, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                if (isSelected) {
                                    Icon(Icons.Default.Check, contentDescription = null, tint = PrimaryIndigo, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Spoken Language Selector
                Text(
                    text = "SPEECH RECOGNITION & SPOKEN LANGUAGE",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(6.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(languages) { lang ->
                        FilterChip(
                            selected = uiState.voiceTutorLanguage == lang.code,
                            onClick = {
                                chatViewModel.setVoiceTutorLanguage(lang.code)
                            },
                            label = { Text("${lang.flag} ${lang.name}", fontSize = 12.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = PrimaryIndigo,
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Hands-Free and Auto-Speak Switches
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Hands-Free Continuous Mode", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Text("Automatically listens when the tutor finishes speaking", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Switch(
                        checked = uiState.voiceTutorHandsFree,
                        onCheckedChange = { chatViewModel.setVoiceTutorHandsFree(it) },
                        colors = SwitchDefaults.colors(checkedThumbColor = PrimaryIndigo)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Auto-Speak AI Responses", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Text("Read tutor answers aloud using text-to-speech", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Switch(
                        checked = uiState.voiceTutorAutoSpeak,
                        onCheckedChange = { chatViewModel.setVoiceTutorAutoSpeak(it) },
                        colors = SwitchDefaults.colors(checkedThumbColor = PrimaryIndigo)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Speed & Pitch Sliders
                Text("SPEECH RATE (${String.format("%.2fx", uiState.voiceTutorSpeed)})", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                Slider(
                    value = uiState.voiceTutorSpeed,
                    onValueChange = { chatViewModel.setVoiceTutorSpeed(it) },
                    valueRange = 0.75f..1.5f,
                    colors = SliderDefaults.colors(thumbColor = PrimaryIndigo, activeTrackColor = PrimaryIndigo)
                )

                Spacer(modifier = Modifier.height(8.dp))

                Button(
                    onClick = { showSettingsSheet = false },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryIndigo)
                ) {
                    Text("Save & Resume Tutoring", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun VoiceDialogueBubble(
    isUser: Boolean,
    content: String,
    isStreaming: Boolean = false,
    onReplaySpeech: () -> Unit,
    onCopyText: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
    ) {
        if (!isUser) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(Brush.linearGradient(listOf(Color(0xFF6366F1), SecondaryCyan))),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.School, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
            }
            Spacer(modifier = Modifier.width(8.dp))
        }

        Card(
            modifier = Modifier.fillMaxWidth(0.85f),
            shape = RoundedCornerShape(
                topStart = 16.dp,
                topEnd = 16.dp,
                bottomStart = if (isUser) 16.dp else 4.dp,
                bottomEnd = if (isUser) 4.dp else 16.dp
            ),
            colors = CardDefaults.cardColors(
                containerColor = if (isUser) PrimaryIndigo else MaterialTheme.colorScheme.surface
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isUser) "You (Spoken)" else "Tutor Response",
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isUser) Color.White.copy(alpha = 0.8f) else PrimaryIndigo
                    )

                    if (!isUser && !isStreaming) {
                        Row {
                            IconButton(onClick = onReplaySpeech, modifier = Modifier.size(24.dp)) {
                                Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = "Replay", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(14.dp))
                            }
                            IconButton(onClick = onCopyText, modifier = Modifier.size(24.dp)) {
                                Icon(Icons.Default.ContentCopy, contentDescription = "Copy", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(14.dp))
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = content,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (isUser) Color.White else MaterialTheme.colorScheme.onSurface,
                    fontSize = 13.sp
                )
            }
        }
    }
}

@Composable
private fun VoiceTutorOrbVisualizer(
    isListening: Boolean,
    isSpeaking: Boolean,
    isThinking: Boolean,
    audioLevel: Float,
    onOrbClicked: () -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "orb_pulse")

    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 0.92f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_scale"
    )

    val rotationAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rotation_angle"
    )

    val dynamicAudioScale by animateFloatAsState(
        targetValue = if (isListening) (1f + (audioLevel / 12f) * 0.45f).coerceIn(1f, 1.5f) else 1f,
        animationSpec = tween(durationMillis = 120),
        label = "audio_scale"
    )

    val orbColorPrimary by animateColorAsState(
        targetValue = when {
            isListening -> Color(0xFFEF4444)
            isSpeaking -> Color(0xFF10B981)
            isThinking -> Color(0xFFA855F7)
            else -> Color(0xFF6366F1)
        },
        animationSpec = tween(400),
        label = "orb_color"
    )

    val orbColorSecondary by animateColorAsState(
        targetValue = when {
            isListening -> Color(0xFFF97316)
            isSpeaking -> Color(0xFF06B6D4)
            isThinking -> Color(0xFFEC4899)
            else -> SecondaryCyan
        },
        animationSpec = tween(400),
        label = "orb_color_sec"
    )

    Box(
        modifier = Modifier
            .size(190.dp)
            .clickable { onOrbClicked() },
        contentAlignment = Alignment.Center
    ) {
        // Outer animated Canvas Waves
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2, size.height / 2)
            val baseRadius = 55.dp.toPx()

            // Outer glow rings
            if (isListening || isSpeaking || isThinking) {
                drawCircle(
                    color = orbColorPrimary.copy(alpha = 0.12f),
                    radius = baseRadius * 1.55f * dynamicAudioScale,
                    center = center
                )
                drawCircle(
                    color = orbColorSecondary.copy(alpha = 0.2f),
                    radius = baseRadius * 1.3f * pulseScale,
                    center = center
                )
            }

            // Rotating dashed orbit ring when thinking or active
            if (isThinking) {
                val ringRadius = baseRadius * 1.25f
                for (i in 0 until 12) {
                    val angle = Math.toRadians((rotationAngle + i * 30).toDouble())
                    val x = center.x + (ringRadius * cos(angle)).toFloat()
                    val y = center.y + (ringRadius * sin(angle)).toFloat()
                    drawCircle(
                        color = Color.White.copy(alpha = 0.6f),
                        radius = 2.5.dp.toPx(),
                        center = Offset(x, y)
                    )
                }
            }
        }

        // Inner glowing gradient Orb
        Box(
            modifier = Modifier
                .size(110.dp)
                .scale(if (isListening) dynamicAudioScale else pulseScale)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            orbColorSecondary,
                            orbColorPrimary,
                            Color(0xFF0F172A)
                        )
                    )
                )
                .border(2.dp, Brush.linearGradient(listOf(Color.White.copy(alpha = 0.7f), orbColorSecondary)), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = when {
                    isSpeaking -> Icons.AutoMirrored.Filled.VolumeUp
                    isListening -> Icons.Default.Mic
                    isThinking -> Icons.Default.AutoAwesome
                    else -> Icons.Default.Mic
                },
                contentDescription = "Voice Orb",
                tint = Color.White,
                modifier = Modifier.size(44.dp)
            )
        }
    }
}
