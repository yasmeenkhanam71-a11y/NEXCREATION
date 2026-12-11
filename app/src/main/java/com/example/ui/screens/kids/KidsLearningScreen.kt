package com.example.ui.screens.kids

import android.media.MediaPlayer
import android.speech.tts.TextToSpeech
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kids.KidsProgressSnapshot
import com.example.kids.KidsRhyme
import com.example.kids.NexoraKidsHabitStorage
import com.example.kids.NexoraKidsLearningEngine
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.util.Locale

private enum class KidsHubTab(val label: String, val icon: ImageVector, val testTag: String) {
    RHYMES("Rhymes", Icons.Default.MusicNote, "kids_tab_rhymes"),
    GAMES("50 Games", Icons.Default.Extension, "kids_tab_games"),
    DISCIPLINE("Discipline", Icons.Default.Favorite, "kids_tab_discipline")
}

@Composable
fun KidsLearningScreen(
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val storage = remember(context) { NexoraKidsHabitStorage(context) }

    var activeTab by remember { mutableStateOf(KidsHubTab.RHYMES) }
    var progress by remember { mutableStateOf(storage.loadProgress()) }

    // Rhymes audio player state (offline WAV melody + Android TextToSpeech read-along)
    var selectedRhyme by remember { mutableStateOf(NexoraKidsLearningEngine.rhymes.first()) }
    var isMelodyPlaying by remember { mutableStateOf(false) }
    var isVoiceReading by remember { mutableStateOf(false) }
    var melodyProgress by remember { mutableFloatStateOf(0f) }
    var activeLineIndex by remember { mutableIntStateOf(0) }
    var audioStatusText by remember { mutableStateOf("Tap Play Melody or Read Aloud to start!") }
    var mediaPlayer by remember { mutableStateOf<MediaPlayer?>(null) }
    var ttsReady by remember { mutableStateOf(false) }
    var ttsEngine by remember { mutableStateOf<TextToSpeech?>(null) }

    // Initialize TextToSpeech cleanly
    DisposableEffect(context) {
        var engine: TextToSpeech? = null
        engine = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                engine?.language = Locale.US
                engine?.setSpeechRate(0.86f)
                engine?.setPitch(1.12f)
                ttsReady = true
            }
        }
        ttsEngine = engine
        onDispose {
            try {
                mediaPlayer?.stop()
                mediaPlayer?.release()
            } catch (_: Exception) {
            }
            mediaPlayer = null
            try {
                engine?.stop()
                engine?.shutdown()
            } catch (_: Exception) {
            }
            ttsEngine = null
        }
    }

    fun stopAllAudio() {
        try {
            mediaPlayer?.stop()
            mediaPlayer?.release()
        } catch (_: Exception) {
        }
        mediaPlayer = null
        isMelodyPlaying = false
        melodyProgress = 0f
        try {
            ttsEngine?.stop()
        } catch (_: Exception) {
        }
        isVoiceReading = false
    }

    fun speakKidFriendly(text: String) {
        if (!ttsReady) return
        try {
            ttsEngine?.stop()
            ttsEngine?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "kids_tts_${System.currentTimeMillis()}")
        } catch (_: Exception) {
        }
    }

    fun playRhymeMelody(rhyme: KidsRhyme, alsoReadLyrics: Boolean) {
        stopAllAudio()
        selectedRhyme = rhyme
        activeLineIndex = 0
        audioStatusText = if (alsoReadLyrics) "Singing melody & reading lyrics..." else "Playing musical melody..."

        scope.launch {
            val wavFile = withContext(Dispatchers.IO) {
                val file = File(context.cacheDir, "nexora_kids_rhyme_${rhyme.id}.wav")
                if (!file.exists() || file.length() < 100L) {
                    val bytes = NexoraKidsLearningEngine.synthesizeRhymeMelodyWav(rhyme.melodyNotes)
                    file.writeBytes(bytes)
                }
                file
            }
            try {
                val player = MediaPlayer().apply {
                    setDataSource(wavFile.absolutePath)
                    setOnCompletionListener {
                        isMelodyPlaying = false
                        melodyProgress = 1f
                        audioStatusText = "Great job singing! Tap Play to sing again."
                    }
                    prepare()
                    start()
                }
                mediaPlayer = player
                isMelodyPlaying = true
                progress = storage.recordRhymePlayed(rewardStars = 2)

                if (alsoReadLyrics && ttsReady) {
                    isVoiceReading = true
                    ttsEngine?.speak(
                        "${rhyme.title}. ${rhyme.lines.joinToString(". ")}",
                        TextToSpeech.QUEUE_FLUSH,
                        null,
                        "rhyme_voice_${rhyme.id}"
                    )
                }
            } catch (e: Exception) {
                isMelodyPlaying = false
                audioStatusText = "Audio playback paused: ${e.localizedMessage ?: "Try Read Aloud"}"
            }
        }
    }

    fun readRhymeAloudOnly(rhyme: KidsRhyme) {
        stopAllAudio()
        selectedRhyme = rhyme
        activeLineIndex = 0
        if (!ttsReady) {
            audioStatusText = "Voice reader is warming up — tap Play Melody or try again in a second."
            return
        }
        isVoiceReading = true
        audioStatusText = "Reading ${rhyme.title} aloud..."
        progress = storage.recordRhymePlayed(rewardStars = 2)
        ttsEngine?.speak(
            "${rhyme.title}. ${rhyme.lines.joinToString(". ")}",
            TextToSpeech.QUEUE_FLUSH,
            null,
            "rhyme_read_${rhyme.id}"
        )
    }

    // Track MediaPlayer playback progress & highlight active lyric line smoothly
    LaunchedEffect(isMelodyPlaying, selectedRhyme.id) {
        while (isActive && isMelodyPlaying) {
            val player = mediaPlayer
            if (player != null) {
                try {
                    if (player.isPlaying) {
                        val duration = player.duration.coerceAtLeast(1)
                        val pos = player.currentPosition.coerceIn(0, duration)
                        val ratio = pos.toFloat() / duration.toFloat()
                        melodyProgress = ratio
                        val lineCount = selectedRhyme.lines.size.coerceAtLeast(1)
                        activeLineIndex = (ratio * lineCount).toInt().coerceIn(0, lineCount - 1)
                    } else {
                        isMelodyPlaying = false
                    }
                } catch (_: Exception) {
                    isMelodyPlaying = false
                }
            }
            delay(120L)
        }
    }

    // Advance highlighted lyric line gently during voice-only reading
    LaunchedEffect(isVoiceReading, isMelodyPlaying, selectedRhyme.id) {
        if (isVoiceReading && !isMelodyPlaying) {
            for (idx in selectedRhyme.lines.indices) {
                if (!isVoiceReading) break
                activeLineIndex = idx
                melodyProgress = (idx + 1).toFloat() / selectedRhyme.lines.size.coerceAtLeast(1).toFloat()
                delay(2400L)
            }
            if (isVoiceReading) {
                isVoiceReading = false
                audioStatusText = "Finished reading! Try another rhyme or play a game."
            }
        }
    }

    val bgBrush = Brush.verticalGradient(
        listOf(Color(0xFF0A1024), Color(0xFF101936), Color(0xFF0A0F1F))
    )

    Scaffold(
        containerColor = Color(0xFF0A1024),
        topBar = {
            KidsHubTopBar(
                totalStars = progress.totalStars,
                onBack = {
                    stopAllAudio()
                    onBack()
                }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(bgBrush)
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 820.dp)
            ) {
                // Mode Switcher Tabs
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    KidsHubTab.entries.forEach { tab ->
                        val selected = activeTab == tab
                        val tabAccent = when (tab) {
                            KidsHubTab.RHYMES -> Color(0xFF38BDF8)
                            KidsHubTab.GAMES -> Color(0xFFA855F7)
                            KidsHubTab.DISCIPLINE -> Color(0xFF34D399)
                        }
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag(tab.testTag)
                                .clickable {
                                    if (tab != KidsHubTab.RHYMES) stopAllAudio()
                                    activeTab = tab
                                },
                            shape = RoundedCornerShape(16.dp),
                            color = if (selected) tabAccent.copy(alpha = 0.22f) else Color(0xFF151E38),
                            border = BorderStroke(
                                width = if (selected) 1.5.dp else 1.dp,
                                color = if (selected) tabAccent else Color.White.copy(alpha = 0.1f)
                            )
                        ) {
                            Row(
                                modifier = Modifier.fillMaxSize(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = tab.icon,
                                    contentDescription = tab.label,
                                    tint = if (selected) tabAccent else Color(0xFF94A3B8),
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = tab.label,
                                    color = if (selected) Color.White else Color(0xFFCBD5E1),
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    fontSize = 13.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }

                // Active Tab Content
                when (activeTab) {
                    KidsHubTab.RHYMES -> {
                        KidsRhymesTab(
                            selectedRhyme = selectedRhyme,
                            isMelodyPlaying = isMelodyPlaying,
                            isVoiceReading = isVoiceReading,
                            melodyProgress = melodyProgress,
                            activeLineIndex = activeLineIndex,
                            audioStatusText = audioStatusText,
                            onSelectRhyme = { rhyme ->
                                stopAllAudio()
                                selectedRhyme = rhyme
                                activeLineIndex = 0
                                audioStatusText = "Ready to sing ${rhyme.title}!"
                            },
                            onPlayMelody = { playRhymeMelody(selectedRhyme, alsoReadLyrics = false) },
                            onSingAlong = { playRhymeMelody(selectedRhyme, alsoReadLyrics = true) },
                            onReadAloud = { readRhymeAloudOnly(selectedRhyme) },
                            onStop = {
                                stopAllAudio()
                                audioStatusText = "Audio stopped. Pick any rhyme to play!"
                            }
                        )
                    }

                    KidsHubTab.GAMES -> {
                        KidsGamesTab(
                            progress = progress,
                            onSpeak = ::speakKidFriendly,
                            onGameWin = { stars ->
                                progress = storage.recordGameWin(rewardStars = stars)
                            }
                        )
                    }

                    KidsHubTab.DISCIPLINE -> {
                        KidsDisciplineTab(
                            progress = progress,
                            onSpeak = ::speakKidFriendly,
                            onToggleHabit = { habit ->
                                progress = storage.toggleHabit(habit)
                            },
                            onScenarioCompleted = { scenarioId ->
                                progress = storage.recordScenarioCompleted(scenarioId, rewardStars = 5)
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun KidsHubTopBar(
    totalStars: Int,
    onBack: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(
            onClick = onBack,
            modifier = Modifier
                .size(48.dp)
                .testTag("kids_back_button")
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Back",
                tint = Color.White
            )
        }
        Spacer(modifier = Modifier.width(6.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "Nexora Kids Learning",
                color = Color.White,
                fontSize = 19.sp,
                fontWeight = FontWeight.ExtraBold
            )
            Text(
                text = "Rhymes Audio • 50+ Games • Good Habits",
                color = Color(0xFF93C5FD),
                fontSize = 12.sp
            )
        }
        Surface(
            shape = RoundedCornerShape(999.dp),
            color = Color(0xFFF59E0B).copy(alpha = 0.2f),
            border = BorderStroke(1.dp, Color(0xFFFBBF24).copy(alpha = 0.6f))
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Star,
                    contentDescription = "Stars earned",
                    tint = Color(0xFFFBBF24),
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "$totalStars",
                    color = Color(0xFFFEF3C7),
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
            }
        }
    }
}

@Composable
private fun KidsRhymesTab(
    selectedRhyme: KidsRhyme,
    isMelodyPlaying: Boolean,
    isVoiceReading: Boolean,
    melodyProgress: Float,
    activeLineIndex: Int,
    audioStatusText: String,
    onSelectRhyme: (KidsRhyme) -> Unit,
    onPlayMelody: () -> Unit,
    onSingAlong: () -> Unit,
    onReadAloud: () -> Unit,
    onStop: () -> Unit
) {
    val accent = Color(selectedRhyme.accentHex)
    val isPlayingAny = isMelodyPlaying || isVoiceReading
    val infinite = rememberInfiniteTransition(label = "rhyme_wave")
    val wavePhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(900, easing = LinearEasing), RepeatMode.Reverse),
        label = "wave_phase"
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Horizontal Rhyme Picker Strip
        item {
            Text(
                text = "Pick a Nursery Rhyme (${NexoraKidsLearningEngine.rhymes.size} Songs)",
                color = Color(0xFFE2E8F0),
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp
            )
            Spacer(modifier = Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(NexoraKidsLearningEngine.rhymes, key = { it.id }) { rhyme ->
                    val isSelected = rhyme.id == selectedRhyme.id
                    val cardAccent = Color(rhyme.accentHex)
                    Surface(
                        modifier = Modifier
                            .width(156.dp)
                            .testTag("rhyme_card_${rhyme.id}")
                            .clickable { onSelectRhyme(rhyme) },
                        shape = RoundedCornerShape(18.dp),
                        color = if (isSelected) cardAccent.copy(alpha = 0.24f) else Color(0xFF131D38),
                        border = BorderStroke(
                            width = if (isSelected) 1.5.dp else 1.dp,
                            color = if (isSelected) cardAccent else Color.White.copy(alpha = 0.08f)
                        )
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(text = rhyme.emoji, fontSize = 26.sp)
                                Text(
                                    text = rhyme.ageTag,
                                    color = cardAccent,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = rhyme.title,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        // Featured Rhyme Audio Player Card
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                color = Color(0xFF131D38),
                border = BorderStroke(1.5.dp, accent.copy(alpha = 0.55f))
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(58.dp)
                                .clip(CircleShape)
                                .background(accent.copy(alpha = 0.22f))
                                .border(1.5.dp, accent, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = selectedRhyme.emoji, fontSize = 30.sp)
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = selectedRhyme.title,
                                color = Color.White,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                text = audioStatusText,
                                color = accent,
                                fontSize = 12.sp
                            )
                        }
                        // Animated equalizer bars when playing
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(3.dp),
                            verticalAlignment = Alignment.Bottom,
                            modifier = Modifier.height(26.dp)
                        ) {
                            listOf(0.4f, 0.9f, 0.6f, 1.0f).forEachIndexed { idx, base ->
                                val barHeight = if (isPlayingAny) {
                                    val osc = if (idx % 2 == 0) wavePhase else (1f - wavePhase)
                                    (8f + 18f * base * osc).dp
                                } else {
                                    6.dp
                                }
                                Box(
                                    modifier = Modifier
                                        .width(4.dp)
                                        .height(barHeight)
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(if (isPlayingAny) accent else Color.White.copy(alpha = 0.2f))
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    LinearProgressIndicator(
                        progress = { melodyProgress.coerceIn(0f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(7.dp)
                            .clip(RoundedCornerShape(999.dp)),
                        color = accent,
                        trackColor = Color.White.copy(alpha = 0.12f)
                    )

                    Spacer(modifier = Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = if (isMelodyPlaying) onStop else onPlayMelody,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("kids_play_melody_btn"),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = accent)
                        ) {
                            Icon(
                                imageVector = if (isMelodyPlaying) Icons.Default.Stop else Icons.Default.PlayArrow,
                                contentDescription = if (isMelodyPlaying) "Stop Melody" else "Play Melody",
                                tint = Color(0xFF0A1024),
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isMelodyPlaying) "Stop" else "Play Melody",
                                color = Color(0xFF0A1024),
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                        }

                        OutlinedButton(
                            onClick = onSingAlong,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("kids_sing_along_btn"),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.2.dp, accent.copy(alpha = 0.7f))
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                contentDescription = "Melody and Voice",
                                tint = accent,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Sing Along",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = if (isVoiceReading && !isMelodyPlaying) onStop else onReadAloud,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("kids_read_aloud_btn"),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.22f))
                    ) {
                        Icon(
                            imageVector = if (isVoiceReading && !isMelodyPlaying) Icons.Default.Pause else Icons.Default.RecordVoiceOver,
                            contentDescription = "Read Rhyme Aloud",
                            tint = Color(0xFF93C5FD),
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isVoiceReading && !isMelodyPlaying) "Stop Voice Reader" else "Read Lyrics Slowly (Voice Only)",
                            color = Color(0xFFE2E8F0),
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp
                        )
                    }
                }
            }
        }

        // Synchronized Sing-Along Lyrics Card
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                color = Color(0xFF111A31),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.1f))
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        text = "Sing-Along Lyrics",
                        color = Color(0xFF93C5FD),
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    selectedRhyme.lines.forEachIndexed { index, line ->
                        val isHighlighted = isPlayingAny && index == activeLineIndex
                        val bgColor by animateColorAsState(
                            targetValue = if (isHighlighted) accent.copy(alpha = 0.22f) else Color.Transparent,
                            label = "lyric_highlight"
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(bgColor)
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = line,
                                color = if (isHighlighted) Color.White else Color(0xFFCBD5E1),
                                fontSize = if (isHighlighted) 17.sp else 15.sp,
                                fontWeight = if (isHighlighted) FontWeight.ExtraBold else FontWeight.Medium,
                                lineHeight = 23.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color(0xFF1E293B)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = "💡", fontSize = 20.sp)
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "Lesson: ${selectedRhyme.moral}",
                                color = Color(0xFFE2E8F0),
                                fontSize = 13.sp,
                                lineHeight = 18.sp
                            )
                        }
                    }
                }
            }
        }
    }
}
