package com.example.ui.components

import android.media.AudioManager
import android.media.ToneGenerator
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AllInclusive
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Coffee
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.filled.Waves
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.DarkBackground
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.DarkSurfaceVariant
import com.example.ui.theme.FuturisticCyanAccent
import com.example.ui.theme.FuturisticGoldDark
import com.example.ui.theme.FuturisticGoldLight
import com.example.ui.theme.FuturisticGoldPrimary
import com.example.ui.theme.PrimaryIndigo
import com.example.ui.theme.SecondaryCyan
import com.example.ui.theme.JetBrainsMonoFontFamily
import kotlinx.coroutines.delay

enum class PomodoroPhase(val title: String, val defaultMinutes: Int, val emoji: String) {
    FOCUS("Focus Session", 25, "🧠"),
    SHORT_BREAK("Short Rest", 5, "☕"),
    LONG_BREAK("Deep Rejuvenation", 15, "🌿")
}

data class AmbientSoundTrack(
    val id: String,
    val name: String,
    val description: String,
    val iconEmoji: String,
    val color: Color
)

@Composable
fun PomodoroFocusTimerCard(
    activeSubject: String = "Mathematics",
    onLaunchStudySession: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedPhase by remember { mutableStateOf(PomodoroPhase.FOCUS) }
    var focusDurationMinutes by remember { mutableIntStateOf(25) }
    var shortBreakDurationMinutes by remember { mutableIntStateOf(5) }
    var longBreakDurationMinutes by remember { mutableIntStateOf(15) }

    val totalDurationSeconds = when (selectedPhase) {
        PomodoroPhase.FOCUS -> focusDurationMinutes * 60
        PomodoroPhase.SHORT_BREAK -> shortBreakDurationMinutes * 60
        PomodoroPhase.LONG_BREAK -> longBreakDurationMinutes * 60
    }

    var remainingSeconds by remember { mutableIntStateOf(totalDurationSeconds) }
    var isRunning by remember { mutableStateOf(false) }
    var completedPomodorosCount by remember { mutableIntStateOf(0) }
    var totalFocusSecondsAccumulated by remember { mutableIntStateOf(0) }
    var showAmbientAudioPanel by remember { mutableStateOf(false) }
    var selectedAmbientSound by remember { mutableStateOf<String?>("binaural_alpha") }
    var isAudioPlaying by remember { mutableStateOf(false) }
    var showBreakAdvice by remember { mutableStateOf(false) }

    // Ambient sound tracks for focus
    val ambientTracks = remember {
        listOf(
            AmbientSoundTrack("binaural_alpha", "Alpha Waves", "10Hz Flow State Frequency", "🧘", Color(0xFF6366F1)),
            AmbientSoundTrack("rain_storm", "Deep Rain", "Gentle Hydro-Acoustic Rain", "🌧️", Color(0xFF06B6D4)),
            AmbientSoundTrack("cyber_lofi", "Cyber Lo-Fi", "Calm Synthwave Study Beat", "🎧", Color(0xFFEAB308)),
            AmbientSoundTrack("white_noise", "Pure White Noise", "Brownian Sound Masking", "🌊", Color(0xFF10B981))
        )
    }

    // Audio chime helper on interval finish
    fun playCompletionChime() {
        try {
            val toneGen = ToneGenerator(AudioManager.STREAM_NOTIFICATION, 90)
            toneGen.startTone(ToneGenerator.TONE_PROP_BEEP, 350)
        } catch (_: Exception) {
            // Graceful fallback if device tone generator is restricted
        }
    }

    // Timer Countdown Engine
    LaunchedEffect(isRunning, remainingSeconds, selectedPhase) {
        if (isRunning && remainingSeconds > 0) {
            delay(1000)
            remainingSeconds--
            if (selectedPhase == PomodoroPhase.FOCUS) {
                totalFocusSecondsAccumulated++
            }
        } else if (isRunning && remainingSeconds == 0) {
            // Phase Finished
            isRunning = false
            playCompletionChime()

            if (selectedPhase == PomodoroPhase.FOCUS) {
                completedPomodorosCount++
                showBreakAdvice = true
                // Check if long break or short break
                if (completedPomodorosCount % 4 == 0) {
                    selectedPhase = PomodoroPhase.LONG_BREAK
                    remainingSeconds = longBreakDurationMinutes * 60
                } else {
                    selectedPhase = PomodoroPhase.SHORT_BREAK
                    remainingSeconds = shortBreakDurationMinutes * 60
                }
            } else {
                // Break ended -> Return to focus
                selectedPhase = PomodoroPhase.FOCUS
                remainingSeconds = focusDurationMinutes * 60
                showBreakAdvice = false
            }
        }
    }

    // Update remaining time when duration or phase changes while paused
    fun switchPhase(newPhase: PomodoroPhase) {
        selectedPhase = newPhase
        isRunning = false
        remainingSeconds = when (newPhase) {
            PomodoroPhase.FOCUS -> focusDurationMinutes * 60
            PomodoroPhase.SHORT_BREAK -> shortBreakDurationMinutes * 60
            PomodoroPhase.LONG_BREAK -> longBreakDurationMinutes * 60
        }
    }

    // Colors according to phase
    val phasePrimaryColor by animateColorAsState(
        targetValue = when (selectedPhase) {
            PomodoroPhase.FOCUS -> FuturisticGoldPrimary
            PomodoroPhase.SHORT_BREAK -> Color(0xFF38BDF8)
            PomodoroPhase.LONG_BREAK -> Color(0xFF34D399)
        },
        label = "phaseColor"
    )

    val progressFraction = if (totalDurationSeconds > 0) {
        (totalDurationSeconds - remainingSeconds).toFloat() / totalDurationSeconds.toFloat()
    } else 0f

    val animatedProgress by animateFloatAsState(
        targetValue = progressFraction,
        animationSpec = tween(durationMillis = 500, easing = LinearEasing),
        label = "progress"
    )

    // Pulsing animation when running
    val infiniteTransition = rememberInfiniteTransition(label = "timerPulse")
    val pulseGlow by infiniteTransition.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow"
    )

    val minutes = remainingSeconds / 60
    val seconds = remainingSeconds % 60
    val timeFormatted = String.format("%02d:%02d", minutes, seconds)

    val totalHoursFocused = totalFocusSecondsAccumulated / 3600
    val totalMinsFocused = (totalFocusSecondsAccumulated % 3600) / 60

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("pomodoro_focus_timer_card"),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = DarkSurface),
        border = BorderStroke(1.5.dp, phasePrimaryColor.copy(alpha = 0.45f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp)
        ) {
            // Header Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                Brush.linearGradient(
                                    listOf(phasePrimaryColor, phasePrimaryColor.copy(alpha = 0.5f))
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Timer,
                            contentDescription = "Pomodoro Timer",
                            tint = Color.Black,
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "Pomodoro Focus Engine",
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = Color.White
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = phasePrimaryColor.copy(alpha = 0.2f)
                            ) {
                                Text(
                                    text = if (isRunning) "ACTIVE" else "STANDBY",
                                    color = phasePrimaryColor,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 9.sp,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Text(
                            text = "Target Subject: $activeSubject • $totalMinsFocused min focused",
                            fontSize = 11.5.sp,
                            color = Color.LightGray
                        )
                    }
                }

                // Ambient Audio Toggle Button
                IconButton(
                    onClick = {
                        showAmbientAudioPanel = !showAmbientAudioPanel
                    },
                    modifier = Modifier.testTag("toggle_ambient_audio")
                ) {
                    Icon(
                        imageVector = if (isAudioPlaying) Icons.Default.GraphicEq else Icons.Default.Headphones,
                        contentDescription = "Ambient Sounds",
                        tint = if (isAudioPlaying) FuturisticGoldPrimary else Color.LightGray,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Phase Selection Tabs (Focus, Short Break, Long Break)
            TabRow(
                selectedTabIndex = selectedPhase.ordinal,
                containerColor = DarkBackground,
                contentColor = phasePrimaryColor,
                indicator = { tabPositions ->
                    TabRowDefaults.SecondaryIndicator(
                        Modifier.tabIndicatorOffset(tabPositions[selectedPhase.ordinal]),
                        color = phasePrimaryColor,
                        height = 3.dp
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
            ) {
                PomodoroPhase.entries.forEach { phase ->
                    val isSelected = selectedPhase == phase
                    Tab(
                        selected = isSelected,
                        onClick = { switchPhase(phase) },
                        text = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(phase.emoji, fontSize = 13.sp)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = when (phase) {
                                        PomodoroPhase.FOCUS -> "Focus"
                                        PomodoroPhase.SHORT_BREAK -> "Short Break"
                                        PomodoroPhase.LONG_BREAK -> "Long Break"
                                    },
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                    fontSize = 12.sp,
                                    color = if (isSelected) phasePrimaryColor else Color.Gray
                                )
                            }
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Central Circular Progress & Timer Ring
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(210.dp),
                contentAlignment = Alignment.Center
            ) {
                // Canvas Drawing of Glowing Radial Countdown Ring
                Canvas(
                    modifier = Modifier
                        .size(190.dp)
                        .scale(if (isRunning) pulseGlow.coerceIn(0.97f, 1.03f) else 1f)
                ) {
                    val strokeWidth = 12.dp.toPx()
                    val arcSize = size.width - strokeWidth
                    val topLeft = Offset(strokeWidth / 2, strokeWidth / 2)

                    // Background Inactive Track
                    drawArc(
                        color = Color(0xFF1E2333),
                        startAngle = -90f,
                        sweepAngle = 360f,
                        useCenter = false,
                        topLeft = topLeft,
                        size = Size(arcSize, arcSize),
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )

                    // Active Glowing Progress Sweep Arc
                    drawArc(
                        brush = Brush.sweepGradient(
                            listOf(
                                phasePrimaryColor.copy(alpha = 0.6f),
                                phasePrimaryColor,
                                phasePrimaryColor.copy(alpha = 0.9f)
                            )
                        ),
                        startAngle = -90f,
                        sweepAngle = animatedProgress * 360f,
                        useCenter = false,
                        topLeft = topLeft,
                        size = Size(arcSize, arcSize),
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )
                }

                // Inner Timer Information
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = selectedPhase.title.uppercase(),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = phasePrimaryColor,
                        letterSpacing = 1.sp
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = timeFormatted,
                        fontSize = 42.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White,
                        fontFamily = JetBrainsMonoFontFamily
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    // Cycle Streak Dots (🍅 4 Pomodoros Cycle)
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        for (i in 1..4) {
                            val isCompleted = completedPomodorosCount >= i
                            val isCurrent = (completedPomodorosCount % 4) + 1 == i && isRunning && selectedPhase == PomodoroPhase.FOCUS

                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .clip(CircleShape)
                                    .background(
                                        when {
                                            isCompleted -> FuturisticGoldPrimary
                                            isCurrent -> FuturisticGoldPrimary.copy(alpha = 0.5f)
                                            else -> Color.DarkGray
                                        }
                                    )
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Interval ${((completedPomodorosCount) % 4) + 1} of 4",
                        fontSize = 10.sp,
                        color = Color.Gray
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Quick Interval Preset Chips (15m, 25m, 45m, 60m)
            if (!isRunning) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val presets = when (selectedPhase) {
                        PomodoroPhase.FOCUS -> listOf(15, 25, 45, 60)
                        PomodoroPhase.SHORT_BREAK -> listOf(3, 5, 10)
                        PomodoroPhase.LONG_BREAK -> listOf(15, 20, 30)
                    }

                    presets.forEach { mins ->
                        val isPresetActive = when (selectedPhase) {
                            PomodoroPhase.FOCUS -> focusDurationMinutes == mins
                            PomodoroPhase.SHORT_BREAK -> shortBreakDurationMinutes == mins
                            PomodoroPhase.LONG_BREAK -> longBreakDurationMinutes == mins
                        }

                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (isPresetActive) phasePrimaryColor.copy(alpha = 0.25f) else Color(0xFF1E2333),
                            border = BorderStroke(1.dp, if (isPresetActive) phasePrimaryColor else Color.Transparent),
                            modifier = Modifier
                                .padding(horizontal = 4.dp)
                                .clickable {
                                    when (selectedPhase) {
                                        PomodoroPhase.FOCUS -> {
                                            focusDurationMinutes = mins
                                            remainingSeconds = mins * 60
                                        }
                                        PomodoroPhase.SHORT_BREAK -> {
                                            shortBreakDurationMinutes = mins
                                            remainingSeconds = mins * 60
                                        }
                                        PomodoroPhase.LONG_BREAK -> {
                                            longBreakDurationMinutes = mins
                                            remainingSeconds = mins * 60
                                        }
                                    }
                                }
                        ) {
                            Text(
                                text = "${mins}m",
                                fontSize = 11.sp,
                                fontWeight = if (isPresetActive) FontWeight.Bold else FontWeight.Normal,
                                color = if (isPresetActive) phasePrimaryColor else Color.LightGray,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
            }

            // Primary Control Action Buttons (Play / Pause, Reset, Skip)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Reset Button
                OutlinedButton(
                    onClick = {
                        isRunning = false
                        remainingSeconds = totalDurationSeconds
                    },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                    border = BorderStroke(1.dp, Color.DarkGray),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("pomodoro_reset_button")
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = "Reset", modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Reset", fontSize = 13.sp)
                }

                // Main Play / Pause Button
                Button(
                    onClick = {
                        isRunning = !isRunning
                        if (isRunning && isAudioPlaying.not() && selectedAmbientSound != null) {
                            isAudioPlaying = true
                        }
                    },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = phasePrimaryColor,
                        contentColor = Color.Black
                    ),
                    modifier = Modifier
                        .weight(1.4f)
                        .height(48.dp)
                        .testTag("pomodoro_start_pause_button")
                ) {
                    Icon(
                        imageVector = if (isRunning) Icons.Default.Pause else Icons.Default.PlayArrow,
                        contentDescription = if (isRunning) "Pause" else "Start",
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isRunning) "Pause" else "Start Focus",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }

                // Skip to Next Phase Button
                OutlinedButton(
                    onClick = {
                        isRunning = false
                        if (selectedPhase == PomodoroPhase.FOCUS) {
                            completedPomodorosCount++
                            if (completedPomodorosCount % 4 == 0) {
                                switchPhase(PomodoroPhase.LONG_BREAK)
                            } else {
                                switchPhase(PomodoroPhase.SHORT_BREAK)
                            }
                        } else {
                            switchPhase(PomodoroPhase.FOCUS)
                        }
                    },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                    border = BorderStroke(1.dp, Color.DarkGray),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("pomodoro_skip_button")
                ) {
                    Icon(Icons.Default.SkipNext, contentDescription = "Skip", modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Skip", fontSize = 13.sp)
                }
            }

            // Expandable Ambient Soundscapes Panel
            AnimatedVisibility(
                visible = showAmbientAudioPanel,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 14.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color(0xFF0F1422),
                        border = BorderStroke(1.dp, FuturisticGoldPrimary.copy(alpha = 0.3f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.Headphones,
                                        contentDescription = null,
                                        tint = FuturisticGoldPrimary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Ambient Soundscapes & Masking",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        color = Color.White
                                    )
                                }

                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = if (isAudioPlaying) Color(0xFF10B981).copy(alpha = 0.2f) else Color.DarkGray.copy(alpha = 0.3f),
                                    modifier = Modifier.clickable { isAudioPlaying = !isAudioPlaying }
                                ) {
                                    Text(
                                        text = if (isAudioPlaying) "🔊 PLAYING" else "🔇 MUTED",
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isAudioPlaying) Color(0xFF34D399) else Color.Gray,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            // Ambient Track Selector Cards
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                ambientTracks.forEach { track ->
                                    val isTrackSelected = selectedAmbientSound == track.id
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = if (isTrackSelected) track.color.copy(alpha = 0.15f) else Color(0xFF181D2D),
                                        border = BorderStroke(
                                            1.dp,
                                            if (isTrackSelected) track.color.copy(alpha = 0.6f) else Color.Transparent
                                        ),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable {
                                                selectedAmbientSound = track.id
                                                isAudioPlaying = true
                                            }
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 12.dp, vertical = 8.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Text(track.iconEmoji, fontSize = 16.sp)
                                                Spacer(modifier = Modifier.width(10.dp))
                                                Column {
                                                    Text(
                                                        text = track.name,
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 12.5.sp,
                                                        color = if (isTrackSelected) track.color else Color.White
                                                    )
                                                    Text(
                                                        text = track.description,
                                                        fontSize = 10.5.sp,
                                                        color = Color.LightGray
                                                    )
                                                }
                                            }

                                            if (isTrackSelected && isAudioPlaying) {
                                                Icon(
                                                    imageVector = Icons.Default.GraphicEq,
                                                    contentDescription = null,
                                                    tint = track.color,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Quick Advice / Break Suggestions
            AnimatedVisibility(visible = showBreakAdvice || selectedPhase != PomodoroPhase.FOCUS) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFF10B981).copy(alpha = 0.12f),
                        border = BorderStroke(1.dp, Color(0xFF10B981).copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.SelfImprovement,
                                contentDescription = null,
                                tint = Color(0xFF34D399),
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "Restorative Break Reminder",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.5.sp,
                                    color = Color(0xFF34D399)
                                )
                                Text(
                                    text = "Follow the 20-20-20 rule: Look 20 feet away for 20 seconds, hydrate, and stretch your spine before the next focus block.",
                                    fontSize = 11.sp,
                                    color = Color.LightGray
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Fast Bridge to AI Study Chat with Timer Running
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Color(0xFF181D2D),
                border = BorderStroke(1.dp, Color.DarkGray.copy(alpha = 0.5f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onLaunchStudySession() }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = null,
                            tint = FuturisticGoldPrimary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Launch Active Study Chat for $activeSubject",
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.sp,
                            color = Color.White
                        )
                    }

                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        tint = FuturisticGoldLight,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}
