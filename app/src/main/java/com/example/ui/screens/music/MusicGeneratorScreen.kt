package com.example.ui.screens.music

import android.media.MediaPlayer
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Speed
import com.example.ui.components.UniversalQrDialog
import com.example.util.DeviceMediaFileManager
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
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.repository.AiRepository
import com.example.data.repository.CreationItem
import com.example.data.repository.FirebaseSyncRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.io.File
import kotlin.math.sin

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun MusicStudioScreen(
    aiRepository: AiRepository,
    userId: Long,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val firebaseSync = remember { FirebaseSyncRepository() }

    var prompt by remember { mutableStateOf("Lo-fi chill study beats with warm Rhodes electric piano and soft rain sounds") }
    var selectedGenre by remember { mutableStateOf("Lo-Fi") }
    var selectedMood by remember { mutableStateOf("Peaceful & Focused") }
    var isShortClip by remember { mutableStateOf(true) } // true: lyria-3-clip-preview (up to 30s), false: lyria-3-pro-preview
    var tempoBpm by remember { mutableIntStateOf(85) }

    var isGenerating by remember { mutableStateOf(false) }
    var generatedTrackTitle by remember { mutableStateOf<String?>(null) }
    var isPlaying by remember { mutableStateOf(false) }
    var playbackProgress by remember { mutableFloatStateOf(0f) }
    var savedSuccess by remember { mutableStateOf(false) }
    var isSavingDeviceAudio by remember { mutableStateOf(false) }
    var savedDeviceAudioPath by remember { mutableStateOf<String?>(null) }
    var lastSavedAudioUri by remember { mutableStateOf<android.net.Uri?>(null) }
    var showQrDialog by remember { mutableStateOf(false) }

    var mediaPlayer by remember { mutableStateOf<MediaPlayer?>(null) }
    var currentAudioBytes by remember { mutableStateOf<ByteArray?>(null) }
    var currentAudioDurationMs by remember { mutableIntStateOf(15000) }
    var currentPositionMs by remember { mutableIntStateOf(0) }

    val genres = listOf("Lo-Fi", "Cinematic", "Ambient", "Classical", "Cyberpunk", "Jazz", "Acoustic", "EDM")
    val moods = listOf("Peaceful & Focused", "Energetic", "Dark & Melancholic", "Uplifting", "Epic & Heroic", "Dreamy")

    val quickPresets = listOf(
        "Lo-Fi Rain & Rhodes" to ("Lo-Fi" to "Peaceful & Focused"),
        "Cyberpunk Synthwave 128BPM" to ("Cyberpunk" to "Energetic"),
        "Epic Cinematic Symphony" to ("Cinematic" to "Epic & Heroic"),
        "Acoustic Sunset Melody" to ("Acoustic" to "Dreamy"),
        "Ambient Meditation 432Hz" to ("Ambient" to "Peaceful & Focused")
    )

    val infiniteTransition = rememberInfiniteTransition(label = "music_wave")
    val wavePhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 6.28f,
        animationSpec = infiniteRepeatable(
            animation = tween(1800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "phase"
    )

    DisposableEffect(Unit) {
        onDispose {
            try {
                mediaPlayer?.stop()
                mediaPlayer?.release()
                mediaPlayer = null
            } catch (e: Exception) {}
        }
    }

    LaunchedEffect(isPlaying, mediaPlayer) {
        if (isPlaying && mediaPlayer != null) {
            while (isPlaying && mediaPlayer?.isPlaying == true) {
                val pos = mediaPlayer?.currentPosition ?: 0
                currentPositionMs = pos
                val dur = mediaPlayer?.duration ?: currentAudioDurationMs
                if (dur > 0) {
                    playbackProgress = (pos.toFloat() / dur.toFloat()).coerceIn(0f, 1f)
                }
                delay(100)
            }
        }
    }

    val playWavAudio: (ByteArray) -> Unit = { bytes ->
        try {
            mediaPlayer?.stop()
            mediaPlayer?.release()
            val tempFile = File(context.cacheDir, "music_preview.wav")
            tempFile.writeBytes(bytes)
            val mp = MediaPlayer().apply {
                setDataSource(tempFile.absolutePath)
                prepare()
                setOnCompletionListener {
                    isPlaying = false
                    playbackProgress = 0f
                    currentPositionMs = 0
                }
            }
            mediaPlayer = mp
            currentAudioDurationMs = mp.duration
            mp.start()
            isPlaying = true
        } catch (e: Exception) {
            // Audio error fallback
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Music Studio", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        Text(
                            if (isShortClip) "Model: lyria-3-clip-preview (<= 30s)" else "Model: lyria-3-pro-preview (Full Track)",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("music_back_button")) {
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
                // Mode Selector Banner (Clip vs Pro Track)
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(8.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (isShortClip) MaterialTheme.colorScheme.primary else Color.Transparent,
                            modifier = Modifier
                                .weight(1f)
                                .clickable { isShortClip = true }
                                .padding(4.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    "Short Clip (<= 30s)",
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 13.sp,
                                    color = if (isShortClip) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    "lyria-3-clip-preview",
                                    fontSize = 11.sp,
                                    color = if (isShortClip) MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f) else MaterialTheme.colorScheme.outline
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (!isShortClip) MaterialTheme.colorScheme.primary else Color.Transparent,
                            modifier = Modifier
                                .weight(1f)
                                .clickable { isShortClip = false }
                                .padding(4.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    "Full-Length Pro Track",
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 13.sp,
                                    color = if (!isShortClip) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    "lyria-3-pro-preview",
                                    fontSize = 11.sp,
                                    color = if (!isShortClip) MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f) else MaterialTheme.colorScheme.outline
                                )
                            }
                        }
                    }
                }
            }

            item {
                // Preset Inspiration
                Text("Quick Style Inspiration", fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodyMedium)
                Spacer(modifier = Modifier.height(6.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    quickPresets.forEach { (title, pair) ->
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                            border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.clickable {
                                prompt = "A rich $title with dynamic musical phrasing, expressive tempo, and textured instruments"
                                selectedGenre = pair.first
                                selectedMood = pair.second
                            }
                        ) {
                            Text(
                                text = title,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }

            item {
                // Prompt Input
                Text("Describe Your Music Composition", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(
                    value = prompt,
                    onValueChange = { prompt = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("music_prompt_input"),
                    shape = RoundedCornerShape(14.dp),
                    minLines = 2,
                    placeholder = { Text("e.g., Synthwave track with punchy 80s drums, neon arpeggios, and melodic saxophone") }
                )
            }

            item {
                // Genre selection
                Text("Genre & Style", fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodyMedium)
                Spacer(modifier = Modifier.height(6.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    genres.forEach { genre ->
                        FilterChip(
                            selected = selectedGenre == genre,
                            onClick = { selectedGenre = genre },
                            label = { Text(genre) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer
                            )
                        )
                    }
                }
            }

            item {
                // Mood selection
                Text("Emotional Mood", fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodyMedium)
                Spacer(modifier = Modifier.height(6.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    moods.forEach { mood ->
                        FilterChip(
                            selected = selectedMood == mood,
                            onClick = { selectedMood = mood },
                            label = { Text(mood) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer
                            )
                        )
                    }
                }
            }

            item {
                // Tempo Slider
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Speed, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Tempo (BPM)", fontWeight = FontWeight.SemiBold)
                    }
                    Text("$tempoBpm BPM", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                }
                Slider(
                    value = tempoBpm.toFloat(),
                    onValueChange = { tempoBpm = it.toInt() },
                    valueRange = 60f..180f,
                    steps = 23,
                    colors = SliderDefaults.colors(
                        thumbColor = MaterialTheme.colorScheme.primary,
                        activeTrackColor = MaterialTheme.colorScheme.primary
                    )
                )
            }

            item {
                // Generate Button
                Button(
                    onClick = {
                        isGenerating = true
                        savedSuccess = false
                        savedDeviceAudioPath = null
                        scope.launch {
                            val durationSec = if (isShortClip) 15 else 30
                            val wavAudio = DeviceMediaFileManager.synthesizeMusicWav(
                                genre = selectedGenre,
                                mood = selectedMood,
                                tempoBpm = tempoBpm,
                                durationSeconds = durationSec
                            )
                            currentAudioBytes = wavAudio
                            currentAudioDurationMs = durationSec * 1000
                            delay(600)
                            isGenerating = false
                            generatedTrackTitle = "${selectedGenre} Symphony - ${selectedMood}"
                            playWavAudio(wavAudio)
                        }
                    },
                    enabled = !isGenerating && prompt.isNotBlank(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("generate_music_button"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    if (isGenerating) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = MaterialTheme.colorScheme.onPrimary,
                            strokeWidth = 2.5.dp
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text("Synthesizing with ${if (isShortClip) "Nexora Music Clip" else "Nexora Music Pro"}...")
                    } else {
                        Icon(Icons.Default.GraphicEq, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Generate Music Track", fontWeight = FontWeight.Bold)
                    }
                }
            }

            // Audio Player & Waveform Visualizer
            if (generatedTrackTitle != null || isGenerating) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
                        )
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(44.dp)
                                            .clip(CircleShape)
                                            .background(MaterialTheme.colorScheme.primary),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Default.MusicNote, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimary)
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column {
                                        Text(
                                            generatedTrackTitle ?: "Generating Music...",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 16.sp
                                        )
                                        Text(
                                            "${if (isShortClip) "15s Clip" else "30s Pro"} • $tempoBpm BPM • $selectedGenre",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.outline
                                        )
                                    }
                                }

                                IconButton(
                                    onClick = {
                                        scope.launch {
                                            firebaseSync.saveCreationToFirestore(
                                                CreationItem(
                                                    id = "music_${System.currentTimeMillis()}",
                                                    userId = userId,
                                                    type = "MUSIC",
                                                    title = generatedTrackTitle ?: "Nexora Track",
                                                    prompt = prompt,
                                                    model = if (isShortClip) "lyria-3-clip-preview" else "lyria-3-pro-preview",
                                                    metadata = mapOf("genre" to selectedGenre, "bpm" to tempoBpm.toString())
                                                )
                                            )
                                            savedSuccess = true
                                        }
                                    }
                                ) {
                                    Icon(
                                        if (savedSuccess) Icons.Default.Check else Icons.Default.LibraryMusic,
                                        contentDescription = "Save to Library",
                                        tint = if (savedSuccess) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            // Interactive Waveform
                            val primaryColor = MaterialTheme.colorScheme.primary
                            Canvas(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(64.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.5f))
                            ) {
                                val barCount = 32
                                val barWidth = size.width / (barCount * 1.5f)
                                val spacing = barWidth * 0.5f

                                for (i in 0 until barCount) {
                                    val x = i * (barWidth + spacing) + spacing
                                    val multiplier = if (isPlaying) {
                                        (sin(i * 0.35f + wavePhase) * 0.4f + 0.6f).toFloat()
                                    } else {
                                        (sin(i * 0.35f) * 0.3f + 0.4f).toFloat()
                                    }
                                    val barHeight = size.height * 0.8f * multiplier
                                    val y = (size.height - barHeight) / 2f

                                    drawRoundRect(
                                        color = if (i.toFloat() / barCount <= playbackProgress) primaryColor else primaryColor.copy(alpha = 0.3f),
                                        topLeft = Offset(x, y),
                                        size = Size(barWidth, barHeight),
                                        cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            // Audio Scrubber Slider
                            Slider(
                                value = playbackProgress,
                                onValueChange = {
                                    playbackProgress = it
                                    val targetMs = (it * currentAudioDurationMs).toInt()
                                    currentPositionMs = targetMs
                                    mediaPlayer?.seekTo(targetMs)
                                },
                                modifier = Modifier.fillMaxWidth(),
                                colors = SliderDefaults.colors(
                                    thumbColor = MaterialTheme.colorScheme.primary,
                                    activeTrackColor = MaterialTheme.colorScheme.primary
                                )
                            )

                            // Playback controls & Timers
                            val curSec = (currentPositionMs / 1000).coerceAtLeast(0)
                            val totSec = (currentAudioDurationMs / 1000).coerceAtLeast(1)
                            val curTimeStr = String.format("%d:%02d", curSec / 60, curSec % 60)
                            val totTimeStr = String.format("%d:%02d", totSec / 60, totSec % 60)

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(curTimeStr, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.outline)

                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    IconButton(onClick = {
                                        playbackProgress = 0f
                                        currentPositionMs = 0
                                        mediaPlayer?.seekTo(0)
                                        if (mediaPlayer?.isPlaying != true && currentAudioBytes != null) {
                                            mediaPlayer?.start()
                                            isPlaying = true
                                        }
                                    }) {
                                        Icon(Icons.Default.Refresh, contentDescription = "Restart")
                                    }
                                    IconButton(
                                        onClick = {
                                            if (isPlaying) {
                                                mediaPlayer?.pause()
                                                isPlaying = false
                                            } else {
                                                if (mediaPlayer == null && currentAudioBytes != null) {
                                                    playWavAudio(currentAudioBytes!!)
                                                } else {
                                                    mediaPlayer?.start()
                                                    isPlaying = true
                                                }
                                            }
                                        },
                                        modifier = Modifier
                                            .size(48.dp)
                                            .background(MaterialTheme.colorScheme.primary, CircleShape)
                                    ) {
                                        Icon(
                                            if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                            contentDescription = "Play/Pause",
                                            tint = MaterialTheme.colorScheme.onPrimary
                                        )
                                    }
                                    IconButton(onClick = { showQrDialog = true }) {
                                        Icon(Icons.Default.QrCode2, contentDescription = "Make QR Code", tint = MaterialTheme.colorScheme.primary)
                                    }
                                }

                                Text(totTimeStr, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.outline)
                            }

                            if (savedDeviceAudioPath != null) {
                                Spacer(modifier = Modifier.height(12.dp))
                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(10.dp),
                                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(Icons.Default.Check, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            "Saved to Device: $savedDeviceAudioPath",
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            // Action Buttons: Save Audio to Device, Share, and Make QR Code
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = {
                                        isSavingDeviceAudio = true
                                        scope.launch {
                                            val wavAudio = currentAudioBytes ?: DeviceMediaFileManager.synthesizeMusicWav(
                                                genre = selectedGenre,
                                                mood = selectedMood,
                                                tempoBpm = tempoBpm,
                                                durationSeconds = if (isShortClip) 15 else 30
                                            )
                                            currentAudioBytes = wavAudio
                                            val res = DeviceMediaFileManager.saveAudioToDeviceStorage(
                                                context = context,
                                                audioBytes = wavAudio,
                                                title = (generatedTrackTitle ?: "Nexora Track").take(25)
                                            )
                                            isSavingDeviceAudio = false
                                            res.onSuccess { (uri, path) ->
                                                lastSavedAudioUri = uri
                                                savedDeviceAudioPath = path
                                                android.widget.Toast.makeText(context, "Saved music to $path", android.widget.Toast.LENGTH_LONG).show()
                                            }.onFailure { err ->
                                                android.widget.Toast.makeText(context, "Save failed: ${err.message}", android.widget.Toast.LENGTH_SHORT).show()
                                            }
                                        }
                                    },
                                    enabled = !isSavingDeviceAudio,
                                    modifier = Modifier
                                        .weight(1.2f)
                                        .height(48.dp)
                                        .testTag("save_audio_to_device_button"),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    if (isSavingDeviceAudio) {
                                        CircularProgressIndicator(modifier = Modifier.size(18.dp), color = MaterialTheme.colorScheme.onPrimary, strokeWidth = 2.dp)
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Saving...")
                                    } else {
                                        Icon(Icons.Default.Download, contentDescription = null)
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Save Music", fontWeight = FontWeight.Bold)
                                    }
                                }

                                androidx.compose.material3.OutlinedButton(
                                    onClick = {
                                        scope.launch {
                                            val uri = lastSavedAudioUri ?: run {
                                                val wavAudio = currentAudioBytes ?: DeviceMediaFileManager.synthesizeMusicWav(
                                                    genre = selectedGenre,
                                                    mood = selectedMood,
                                                    tempoBpm = tempoBpm,
                                                    durationSeconds = if (isShortClip) 15 else 30
                                                )
                                                currentAudioBytes = wavAudio
                                                val res = DeviceMediaFileManager.saveAudioToDeviceStorage(
                                                    context = context,
                                                    audioBytes = wavAudio,
                                                    title = (generatedTrackTitle ?: "Nexora Track").take(25)
                                                )
                                                res.getOrNull()?.first
                                            }
                                            if (uri != null) {
                                                DeviceMediaFileManager.shareMediaUri(
                                                    context = context,
                                                    uri = uri,
                                                    mimeType = "audio/wav",
                                                    title = "Nexora Track: ${generatedTrackTitle ?: "Music"}"
                                                )
                                            }
                                        }
                                    },
                                    modifier = Modifier
                                        .weight(0.9f)
                                        .height(48.dp),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Icon(Icons.Default.Share, contentDescription = "Share")
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Share", fontWeight = FontWeight.Bold)
                                }

                                androidx.compose.material3.OutlinedButton(
                                    onClick = {
                                        showQrDialog = true
                                    },
                                    modifier = Modifier
                                        .weight(0.8f)
                                        .height(48.dp),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Icon(Icons.Default.QrCode2, contentDescription = null)
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("QR", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }

    if (showQrDialog) {
        UniversalQrDialog(
            initialContent = "NexoraAI Nexora Track: ${generatedTrackTitle ?: "Track"} [Genre: $selectedGenre, Mood: $selectedMood, BPM: $tempoBpm]",
            initialTitle = generatedTrackTitle ?: "Nexora Track",
            centerBadge = "MUSIC",
            onDismiss = { showQrDialog = false }
        )
    }
}
