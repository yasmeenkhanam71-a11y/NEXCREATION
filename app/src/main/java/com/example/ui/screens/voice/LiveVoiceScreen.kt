package com.example.ui.screens.voice

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CallEnd
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.viewmodel.ChatViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

data class LiveTranscriptItem(
    val speaker: String, // "You", "NEXORA Live"
    val text: String,
    val isFinal: Boolean = true
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LiveVoiceScreen(
    chatViewModel: ChatViewModel,
    onBack: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val isListening by chatViewModel.voiceManager.isListening.collectAsStateWithLifecycle()
    val isSpeaking by chatViewModel.voiceManager.isSpeaking.collectAsStateWithLifecycle()
    val audioRms by chatViewModel.voiceManager.audioRmsLevel.collectAsStateWithLifecycle()
    val recognizedText by chatViewModel.voiceManager.recognizedText.collectAsStateWithLifecycle()

    var isLiveConnected by remember { mutableStateOf(true) }
    var selectedVoice by remember { mutableStateOf("Kore") } // Kore, Puck, Charon, Fenrir, Aoede
    val voices = listOf("Kore", "Puck", "Charon", "Fenrir", "Aoede")

    val transcripts = remember {
        mutableStateListOf(
            LiveTranscriptItem("NEXORA Live", "Connected with Live Neural Audio. I'm listening. Speak naturally.")
        )
    }

    val listState = rememberLazyListState()

    val infiniteTransition = rememberInfiniteTransition(label = "orb_pulse")
    val orbScale by infiniteTransition.animateFloat(
        initialValue = 0.92f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scale"
    )

    // Voice response handling
    LaunchedEffect(isListening) {
        chatViewModel.voiceManager.onSpeechFinalResult = { userSpoken ->
            if (userSpoken.isNotBlank()) {
                transcripts.add(LiveTranscriptItem("You", userSpoken))
                scope.launch {
                    val aiResponse = when {
                        userSpoken.contains("quantum", ignoreCase = true) -> "Quantum physics describes the behavior of matter and light on an atomic scale. Energy and momentum are restricted to discrete values."
                        userSpoken.contains("math", ignoreCase = true) || userSpoken.contains("derivative", ignoreCase = true) -> "The derivative measures the instantaneous rate of change of a function with respect to its variable."
                        userSpoken.contains("hello", ignoreCase = true) || userSpoken.contains("hi", ignoreCase = true) -> "Hello! I am actively listening with low latency via NEXORA Live. How can I help you today?"
                        else -> "I hear you clearly on the Live channel: \"$userSpoken\". Let's explore that together."
                    }
                    delay(300)
                    transcripts.add(LiveTranscriptItem("NEXORA Live ($selectedVoice)", aiResponse))
                    chatViewModel.speakText(aiResponse)
                }
            }
        }
    }

    LaunchedEffect(transcripts.size) {
        if (transcripts.isNotEmpty()) {
            listState.animateScrollToItem(transcripts.size - 1)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Live Voice Conversation", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        Text(
                            "Ultra Low-Latency Voice Intelligence",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = {
                            chatViewModel.stopVoiceInput()
                            chatViewModel.stopSpeaking()
                            onBack()
                        },
                        modifier = Modifier.testTag("live_voice_back_button")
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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Voice Persona Selector
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Prebuilt Voice:", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    voices.forEach { voice ->
                        FilterChip(
                            selected = selectedVoice == voice,
                            onClick = { selectedVoice = voice },
                            label = { Text(voice, fontSize = 12.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer
                            )
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Animated Visualizer Glowing Orb
            val primaryColor = MaterialTheme.colorScheme.primary
            val tertiaryColor = MaterialTheme.colorScheme.tertiary
            val dynamicScale = if (isListening) (1f + (audioRms / 12f) * 0.35f) else (if (isSpeaking) orbScale else 1.0f)

            Box(
                modifier = Modifier
                    .size(170.dp)
                    .clip(CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val radius = (size.minDimension / 2f) * dynamicScale
                    val center = Offset(size.width / 2f, size.height / 2f)

                    // Outer halo
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                primaryColor.copy(alpha = 0.45f),
                                tertiaryColor.copy(alpha = 0.2f),
                                Color.Transparent
                            ),
                            center = center,
                            radius = radius * 1.3f
                        ),
                        radius = radius * 1.3f,
                        center = center
                    )

                    // Core Orb
                    drawCircle(
                        brush = Brush.linearGradient(
                            colors = listOf(primaryColor, tertiaryColor)
                        ),
                        radius = radius * 0.85f,
                        center = center
                    )
                }

                Icon(
                    if (isSpeaking) Icons.Default.VolumeUp else (if (isListening) Icons.Default.GraphicEq else Icons.Default.Mic),
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(42.dp)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                when {
                    isSpeaking -> "NEXORA is speaking..."
                    isListening -> "Listening to your voice..."
                    else -> "Tap microphone to speak"
                },
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Transcript feed
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
            ) {
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(transcripts) { item ->
                        val isUser = item.speaker == "You"
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
                        ) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (isUser) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                                shadowElevation = 1.dp
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text(
                                        item.speaker,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isUser) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(item.text, style = MaterialTheme.typography.bodyMedium)
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Live Control Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = {
                        if (isListening) {
                            chatViewModel.stopVoiceInput()
                        } else {
                            chatViewModel.startVoiceInput("en-US")
                        }
                    },
                    modifier = Modifier
                        .size(64.dp)
                        .background(if (isListening) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary, CircleShape)
                        .testTag("live_mic_toggle")
                ) {
                    Icon(
                        if (isListening) Icons.Default.MicOff else Icons.Default.Mic,
                        contentDescription = "Mic Toggle",
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(30.dp)
                    )
                }

                IconButton(
                    onClick = {
                        chatViewModel.stopSpeaking()
                        chatViewModel.stopVoiceInput()
                        onBack()
                    },
                    modifier = Modifier
                        .size(52.dp)
                        .background(MaterialTheme.colorScheme.errorContainer, CircleShape)
                ) {
                    Icon(Icons.Default.CallEnd, contentDescription = "End Call", tint = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}
