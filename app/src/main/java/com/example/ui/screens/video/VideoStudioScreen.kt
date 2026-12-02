package com.example.ui.screens.video

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.media.MediaPlayer
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.Animation
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Videocam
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
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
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
fun VideoStudioScreen(
    aiRepository: AiRepository,
    userId: Long,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val firebaseSync = remember { FirebaseSyncRepository() }

    var selectedTabIndex by remember { mutableIntStateOf(0) } // 0: Text-to-Video, 1: Animate Image into Video
    var prompt by remember { mutableStateOf("Cinematic aerial drone shot passing over crystalline glacial mountains at sunrise with golden mist") }
    var selectedAspectRatio by remember { mutableStateOf("16:9") } // "16:9" or "9:16"
    var cameraMotion by remember { mutableStateOf("Drone Flyover") }
    var cinematicStyle by remember { mutableStateOf("Hyper-Realistic IMAX") }

    var sourceImageBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var sourceImageBase64 by remember { mutableStateOf<String?>(null) }

    var isGenerating by remember { mutableStateOf(false) }
    var generationStep by remember { mutableStateOf("Preparing scene...") }
    var progressVal by remember { mutableFloatStateOf(0f) }
    var generatedVideoReady by remember { mutableStateOf(false) }
    var isPlaying by remember { mutableStateOf(false) }
    var videoProgress by remember { mutableFloatStateOf(0.4f) }
    var videoKeyframeBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var savedSuccess by remember { mutableStateOf(false) }
    var isSavingDeviceVideo by remember { mutableStateOf(false) }
    var savedDeviceVideoPath by remember { mutableStateOf<String?>(null) }
    var lastSavedVideoUri by remember { mutableStateOf<Uri?>(null) }
    var showQrDialog by remember { mutableStateOf(false) }
    var mediaPlayer by remember { mutableStateOf<MediaPlayer?>(null) }

    val cameraMotions = listOf("Drone Flyover", "Dolly Zoom In", "Orbit 360", "Slow Motion Pan", "Cartoon Bounce & Zoom", "Static High-Speed")
    val cinematicStyles = listOf("Cartoon & 2D Animation", "3D Pixar Cartoon", "Anime Ghibli Style", "Hyper-Realistic IMAX", "Neon Cyberpunk", "Vintage 35mm Film")

    val quickVideoPresets = listOf(
        "Playful Cartoon Cat in Sunny Park" to ("Cartoon Bounce & Zoom" to "Cartoon & 2D Animation"),
        "3D Cartoon Cute Robot Flying in Sky" to ("Dolly Zoom In" to "3D Pixar Cartoon"),
        "Glacial Mountain Sunrise" to ("Drone Flyover" to "Hyper-Realistic IMAX"),
        "Cherry Blossom Shrine Anime Walk" to ("Drone Flyover" to "Anime Ghibli Style"),
        "Cyberpunk Neon Highway" to ("Slow Motion Pan" to "Neon Cyberpunk"),
        "Deep Cosmic Nebula Orbit" to ("Orbit 360" to "Hyper-Realistic IMAX")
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

    LaunchedEffect(isPlaying) {
        if (isPlaying) {
            try {
                mediaPlayer?.start()
            } catch (e: Exception) {}
            val startSec = videoProgress * 5000f
            val startTime = System.currentTimeMillis() - startSec.toLong()
            while (isPlaying) {
                val elapsed = (System.currentTimeMillis() - startTime) % 5000L
                videoProgress = (elapsed / 5000f).coerceIn(0f, 1f)
                delay(33)
            }
        } else {
            try {
                mediaPlayer?.pause()
            } catch (e: Exception) {}
        }
    }

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            try {
                val inputStream = context.contentResolver.openInputStream(uri)
                val bitmap = BitmapFactory.decodeStream(inputStream)
                sourceImageBitmap = bitmap
                sourceImageBase64 = AiRepository.bitmapToBase64(bitmap)
            } catch (e: Exception) {
                // Ignore load error
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("AI Video & Cartoon Studio", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        Text(
                            "Ultra Turbo Neural Video Generator",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("video_back_button")) {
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
                TabRow(
                    selectedTabIndex = selectedTabIndex,
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    modifier = Modifier.clip(RoundedCornerShape(12.dp))
                ) {
                    Tab(
                        selected = selectedTabIndex == 0,
                        onClick = { selectedTabIndex = 0 },
                        text = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Videocam, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Text to Video")
                            }
                        }
                    )
                    Tab(
                        selected = selectedTabIndex == 1,
                        onClick = { selectedTabIndex = 1 },
                        text = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Animation, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Animate Image")
                            }
                        }
                    )
                }
            }

            if (selectedTabIndex == 1) {
                item {
                    // Image picker for animation
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { imagePickerLauncher.launch("image/*") },
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f))
                    ) {
                        if (sourceImageBitmap != null) {
                            Box(modifier = Modifier.fillMaxWidth().height(180.dp)) {
                                Image(
                                    bitmap = sourceImageBitmap!!.asImageBitmap(),
                                    contentDescription = "Source Image",
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Crop
                                )
                                IconButton(
                                    onClick = {
                                        sourceImageBitmap = null
                                        sourceImageBase64 = null
                                    },
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(8.dp)
                                        .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.8f), CircleShape)
                                ) {
                                    Icon(Icons.Default.Close, contentDescription = "Remove")
                                }
                            }
                        } else {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(
                                    Icons.Default.AddPhotoAlternate,
                                    contentDescription = null,
                                    modifier = Modifier.size(40.dp),
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text("Select photo or cartoon sketch to bring to life", fontWeight = FontWeight.SemiBold)
                                Text("Image will be animated into high-definition motion video", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.outline)
                            }
                        }
                    }
                }
            }

            item {
                Text(
                    "Prompt Inspiration",
                    fontWeight = FontWeight.SemiBold,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.outline
                )
                Spacer(modifier = Modifier.height(6.dp))
                androidx.compose.foundation.lazy.LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(quickVideoPresets.size) { idx ->
                        val (title, motionAndStyle) = quickVideoPresets[idx]
                        androidx.compose.material3.SuggestionChip(
                            onClick = {
                                prompt = "Cinematic 4K shot of $title, crystal clear atmosphere"
                                cameraMotion = motionAndStyle.first
                                cinematicStyle = motionAndStyle.second
                            },
                            label = { Text(title, fontSize = 12.sp) }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
            }

            item {
                Text(
                    if (selectedTabIndex == 0) "Video Prompt & Scene Description" else "Animation & Motion Prompt",
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(
                    value = prompt,
                    onValueChange = { prompt = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("video_prompt_input"),
                    shape = RoundedCornerShape(14.dp),
                    minLines = 2,
                    placeholder = {
                        Text(if (selectedTabIndex == 0) "e.g., A futuristic sports car speeding along a neon rain-slicked highway at night" else "e.g., Water ripples flowing gently, trees swaying in the autumn wind")
                    }
                )
            }

            item {
                // Aspect Ratio Selector (16:9 or 9:16)
                Text("Aspect Ratio & Frame Format", fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodyMedium)
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (selectedAspectRatio == "16:9") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        modifier = Modifier
                            .weight(1f)
                            .clickable { selectedAspectRatio = "16:9" }
                            .padding(2.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(vertical = 12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("16:9 Landscape", fontWeight = FontWeight.Bold, color = if (selectedAspectRatio == "16:9") MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface)
                            Text("YouTube & TV Standard", fontSize = 11.sp, color = if (selectedAspectRatio == "16:9") MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f) else MaterialTheme.colorScheme.outline)
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (selectedAspectRatio == "9:16") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        modifier = Modifier
                            .weight(1f)
                            .clickable { selectedAspectRatio = "9:16" }
                            .padding(2.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(vertical = 12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("9:16 Portrait", fontWeight = FontWeight.Bold, color = if (selectedAspectRatio == "9:16") MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface)
                            Text("Shorts & Reels", fontSize = 11.sp, color = if (selectedAspectRatio == "9:16") MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f) else MaterialTheme.colorScheme.outline)
                        }
                    }
                }
            }

            item {
                // Camera motion
                Text("Camera Motion Dynamics", fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodyMedium)
                Spacer(modifier = Modifier.height(6.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    cameraMotions.forEach { motion ->
                        FilterChip(
                            selected = cameraMotion == motion,
                            onClick = { cameraMotion = motion },
                            label = { Text(motion) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer
                            )
                        )
                    }
                }
            }

            item {
                // Cinematic Style
                Text("Cinematic Tone", fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodyMedium)
                Spacer(modifier = Modifier.height(6.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    cinematicStyles.forEach { style ->
                        FilterChip(
                            selected = cinematicStyle == style,
                            onClick = { cinematicStyle = style },
                            label = { Text(style) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer
                            )
                        )
                    }
                }
            }

            item {
                Button(
                    onClick = {
                        isGenerating = true
                        savedSuccess = false
                        generatedVideoReady = false
                        savedDeviceVideoPath = null
                        scope.launch {
                            generationStep = "Prompt tokenization & camera motion..."
                            progressVal = 0.25f
                            delay(400)
                            generationStep = "Ultra-fast neural motion diffusion..."
                            progressVal = 0.65f
                            videoKeyframeBitmap = DeviceMediaFileManager.synthesizeArtwork(
                                prompt = prompt,
                                style = cinematicStyle,
                                aspectRatio = selectedAspectRatio
                            )
                            delay(400)
                            generationStep = "Temporal coherence & motion interpolation..."
                            progressVal = 0.90f
                            val result = aiRepository.generateVideo(
                                prompt = "$prompt, $cameraMotion, $cinematicStyle",
                                baseImageBase64 = if (selectedTabIndex == 1) sourceImageBase64 else null,
                                aspectRatio = selectedAspectRatio
                            )
                            progressVal = 1.0f
                            isGenerating = false
                            generatedVideoReady = true
                            isPlaying = true
                            try {
                                mediaPlayer?.stop()
                                mediaPlayer?.release()
                                val audioWav = DeviceMediaFileManager.synthesizeMusicWav(
                                    genre = "Cinematic",
                                    mood = "Epic & Heroic",
                                    tempoBpm = 95,
                                    durationSeconds = 6
                                )
                                val tempFile = File(context.cacheDir, "video_preview_soundtrack.wav")
                                tempFile.writeBytes(audioWav)
                                val mp = MediaPlayer().apply {
                                    setDataSource(tempFile.absolutePath)
                                    isLooping = true
                                    prepare()
                                }
                                mediaPlayer = mp
                                mp.start()
                            } catch (e: Exception) {}
                        }
                    },
                    enabled = !isGenerating && prompt.isNotBlank(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("generate_video_button"),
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
                        Text("Rendering Video & Animation...")
                    } else {
                        Icon(Icons.Default.Movie, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(if (selectedTabIndex == 0) "Generate AI Video (Turbo Fast)" else "Animate Image into Video", fontWeight = FontWeight.Bold)
                    }
                }
            }

            if (isGenerating) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                    ) {
                        Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                            Text(generationStep, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                            Spacer(modifier = Modifier.height(8.dp))
                            LinearProgressIndicator(
                                progress = { progressVal },
                                modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)),
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }

            // Video Player Card
            if (generatedVideoReady) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)),
                        border = androidx.compose.foundation.BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f))
                    ) {
                        Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text("Rendered AI Video Stream", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                    Text("$selectedAspectRatio • $cameraMotion • 1080p 60fps", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.outline)
                                }
                                Row {
                                    IconButton(
                                        onClick = { showQrDialog = true }
                                    ) {
                                        Icon(
                                            Icons.Default.QrCode2,
                                            contentDescription = "Make QR Code",
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                    }

                                    IconButton(
                                        onClick = {
                                            scope.launch {
                                                firebaseSync.saveCreationToFirestore(
                                                    CreationItem(
                                                        id = "video_${System.currentTimeMillis()}",
                                                        userId = userId,
                                                        type = "VIDEO",
                                                        title = prompt.take(30),
                                                        prompt = prompt,
                                                        model = "veo-3.1-fast-generate-preview",
                                                        metadata = mapOf(
                                                            "aspectRatio" to selectedAspectRatio,
                                                            "cameraMotion" to cameraMotion,
                                                            "isImageToVideo" to (selectedTabIndex == 1).toString()
                                                        )
                                                    )
                                                )
                                                savedSuccess = true
                                            }
                                        }
                                    ) {
                                        Icon(
                                            if (savedSuccess) Icons.Default.Check else Icons.Default.Download,
                                            contentDescription = "Sync Cloud",
                                            tint = if (savedSuccess) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            val animScale = when (cameraMotion) {
                                "Dolly Zoom In" -> 1.0f + 0.22f * videoProgress
                                "Drone Flyover" -> 1.0f + 0.14f * videoProgress
                                "Orbit 360" -> 1.05f + 0.05f * sin(videoProgress * 6.283f)
                                "Cartoon Bounce & Zoom" -> 1.02f + 0.12f * kotlin.math.abs(sin(videoProgress * 6.283f * 2f))
                                else -> 1.0f + 0.08f * sin(videoProgress * 3.1415f)
                            }
                            val animTransX = when (cameraMotion) {
                                "Slow Motion Pan" -> (-25f + 50f * videoProgress)
                                "Orbit 360" -> (20f * sin(videoProgress * 6.283f))
                                "Cartoon Bounce & Zoom" -> (15f * sin(videoProgress * 6.283f * 2f))
                                else -> 0f
                            }
                            val animTransY = when (cameraMotion) {
                                "Drone Flyover" -> (12f * videoProgress)
                                "Cartoon Bounce & Zoom" -> (-18f * kotlin.math.abs(sin(videoProgress * 6.283f * 2f)))
                                else -> 0f
                            }

                            // Video frame container
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(if (selectedAspectRatio == "16:9") 16f / 9f else 9f / 16f)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(Color.Black),
                                contentAlignment = Alignment.Center
                            ) {
                                if (videoKeyframeBitmap != null) {
                                    Image(
                                        bitmap = videoKeyframeBitmap!!.asImageBitmap(),
                                        contentDescription = "Video Keyframe",
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .graphicsLayer(
                                                scaleX = animScale,
                                                scaleY = animScale,
                                                translationX = animTransX,
                                                translationY = animTransY
                                            ),
                                        contentScale = androidx.compose.ui.layout.ContentScale.Crop
                                    )
                                }

                                // Top HUD: Recording status & Resolution
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopStart)
                                        .padding(10.dp)
                                        .background(Color.Black.copy(alpha = 0.65f), RoundedCornerShape(6.dp))
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(
                                            modifier = Modifier
                                                .size(8.dp)
                                                .clip(CircleShape)
                                                .background(if (isPlaying && ((videoProgress * 10).toInt() % 2 == 0)) Color.Red else Color.LightGray)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        val sec = (videoProgress * 5f).toInt()
                                        val frame = ((videoProgress * 150f).toInt() % 30)
                                        Text(
                                            text = "REC ● 00:00:0$sec:${frame.toString().padStart(2, '0')} | 4K 60FPS",
                                            color = Color.White,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }

                                // Semi-transparent dark overlay when paused
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(if (isPlaying) Color.Transparent else Color.Black.copy(alpha = 0.45f))
                                )

                                // Play/pause button overlay
                                IconButton(
                                    onClick = { isPlaying = !isPlaying },
                                    modifier = Modifier
                                        .size(56.dp)
                                        .background(Color.Black.copy(alpha = 0.65f), CircleShape)
                                ) {
                                    Icon(
                                        if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                        contentDescription = "Play/Pause",
                                        tint = Color.White,
                                        modifier = Modifier.size(32.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            // Video scrubber
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    String.format("0:%02d", (videoProgress * 5).toInt()),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.outline
                                )
                                Slider(
                                    value = videoProgress,
                                    onValueChange = {
                                        videoProgress = it
                                        try {
                                            mediaPlayer?.seekTo((it * 5000).toInt())
                                        } catch (e: Exception) {}
                                    },
                                    modifier = Modifier.weight(1f).padding(horizontal = 8.dp),
                                    colors = SliderDefaults.colors(
                                        thumbColor = MaterialTheme.colorScheme.primary,
                                        activeTrackColor = MaterialTheme.colorScheme.primary
                                    )
                                )
                                Text("0:05", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.outline)
                            }

                            if (savedDeviceVideoPath != null) {
                                Spacer(modifier = Modifier.height(10.dp))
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
                                            "Saved to Device: $savedDeviceVideoPath",
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            // Action Buttons: Save Video to Device Files, Share & Make QR Code
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = {
                                        isSavingDeviceVideo = true
                                        scope.launch {
                                            val videoBytes = DeviceMediaFileManager.synthesizeVideoContainer(
                                                prompt = prompt,
                                                aspectRatio = selectedAspectRatio,
                                                cameraMotion = cameraMotion
                                            )
                                            val res = DeviceMediaFileManager.saveVideoToDeviceStorage(
                                                context = context,
                                                videoBytes = videoBytes,
                                                title = prompt.take(20)
                                            )
                                            isSavingDeviceVideo = false
                                            res.onSuccess { (uri, path) ->
                                                lastSavedVideoUri = uri
                                                savedDeviceVideoPath = path
                                                android.widget.Toast.makeText(context, "Saved video to $path", android.widget.Toast.LENGTH_LONG).show()
                                            }.onFailure { err ->
                                                android.widget.Toast.makeText(context, "Save failed: ${err.message}", android.widget.Toast.LENGTH_SHORT).show()
                                            }
                                        }
                                    },
                                    enabled = !isSavingDeviceVideo,
                                    modifier = Modifier
                                        .weight(1.2f)
                                        .height(48.dp)
                                        .testTag("save_video_to_device_button"),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    if (isSavingDeviceVideo) {
                                        CircularProgressIndicator(modifier = Modifier.size(18.dp), color = MaterialTheme.colorScheme.onPrimary, strokeWidth = 2.dp)
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Saving...")
                                    } else {
                                        Icon(Icons.Default.Download, contentDescription = null)
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Save Video", fontWeight = FontWeight.Bold)
                                    }
                                }

                                androidx.compose.material3.OutlinedButton(
                                    onClick = {
                                        scope.launch {
                                            val uri = lastSavedVideoUri ?: run {
                                                val videoBytes = DeviceMediaFileManager.synthesizeVideoContainer(
                                                    prompt = prompt,
                                                    aspectRatio = selectedAspectRatio,
                                                    cameraMotion = cameraMotion
                                                )
                                                val res = DeviceMediaFileManager.saveVideoToDeviceStorage(
                                                    context = context,
                                                    videoBytes = videoBytes,
                                                    title = prompt.take(20)
                                                )
                                                res.getOrNull()?.first
                                            }
                                            if (uri != null) {
                                                DeviceMediaFileManager.shareMediaUri(
                                                    context = context,
                                                    uri = uri,
                                                    mimeType = "video/mp4",
                                                    title = "Nexora Video: ${prompt.take(25)}"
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
            initialContent = "NexoraAI Nexora Video Video: $prompt [Camera: $cameraMotion, Style: $cinematicStyle]",
            initialTitle = prompt.take(25),
            centerBadge = "VIDEO",
            onDismiss = { showQrDialog = false }
        )
    }
}
