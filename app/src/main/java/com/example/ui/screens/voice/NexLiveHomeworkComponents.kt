package com.example.ui.screens.voice

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.net.Uri
import android.util.Base64
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.Cameraswitch
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DocumentScanner
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.ui.theme.NexarvisBg
import com.example.ui.theme.NexarvisBorder
import com.example.ui.theme.NexarvisCyan
import com.example.ui.theme.NexarvisError
import com.example.ui.theme.NexarvisMutedText
import com.example.ui.theme.NexarvisPrimaryBlue
import com.example.ui.theme.NexarvisSecondaryText
import com.example.ui.theme.NexarvisSuccess
import com.example.ui.theme.NexarvisSurface
import com.example.ui.theme.NexarvisSurfaceElevated
import com.example.ui.theme.NexarvisViolet
import com.example.ui.theme.NexarvisWarning
import com.example.ui.theme.NexarvisWhiteText
import com.example.voice.HomeworkSolutionSession
import com.example.voice.HomeworkTutorMode
import com.example.voice.NexLiveOrbState
import com.example.voice.NexLiveTranscriptEntry
import java.io.ByteArrayOutputStream
import java.util.concurrent.Executors
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Dynamic Animated Voice Orb & Waveform reacting smoothly to all 4 NexLive Voice states:
 * - LISTENING: Pulsing cyan glow + live audio RMS radial waveform
 * - THINKING: Rotating violet/blue orbital arcs
 * - SPEAKING: Fluid multi-layered audio sine waves
 * - PAUSED_MUTED: Calm dimmed dark glass orb
 */
@Composable
fun NexLiveOrbCanvas(
    orbState: NexLiveOrbState,
    audioRms: Float,
    onTapOrb: () -> Unit,
    modifier: Modifier = Modifier
) {
    val infinite = rememberInfiniteTransition(label = "nexlive_orb_anim")
    val phase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "orb_phase"
    )
    val pulse by infinite.animateFloat(
        initialValue = 0.92f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "orb_pulse"
    )

    val rippleProgress by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1350, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "orb_ripple_progress"
    )

    val normalizedRms = (audioRms.coerceIn(0f, 12f) / 12f)

    Box(
        modifier = modifier
            .size(236.dp)
            .clip(CircleShape)
            .clickable(onClick = onTapOrb)
            .testTag("nexlive_animated_orb"),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2f, size.height / 2f)
            val baseRadius = size.minDimension * 0.28f

            when (orbState) {
                NexLiveOrbState.LISTENING -> {
                    val dynamicR = baseRadius * (pulse + normalizedRms * 0.14f)
                    // Ambient volumetric 3D halo
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                NexarvisCyan.copy(alpha = 0.42f),
                                NexarvisPrimaryBlue.copy(alpha = 0.16f),
                                Color.Transparent
                            ),
                            center = center,
                            radius = size.minDimension * 0.50f
                        ),
                        radius = size.minDimension * 0.50f,
                        center = center
                    )

                    // Expanding acoustic pulse rings around the 3D orb
                    for (ringIdx in 0..1) {
                        val t = (rippleProgress + ringIdx * 0.5f) % 1f
                        val ringR = dynamicR * (1.12f + t * 0.62f)
                        drawCircle(
                            color = NexarvisCyan.copy(alpha = (1f - t) * 0.48f),
                            radius = ringR,
                            center = center,
                            style = Stroke(width = (2.4f - t * 1.4f).dp.toPx())
                        )
                    }

                    // Continuous 360-degree closed radial audio waveform ring
                    val radialWave = Path()
                    val waveSamples = 80
                    val waveBaseR = dynamicR * 1.24f
                    for (s in 0..waveSamples) {
                        val a = (s.toFloat() / waveSamples) * (2f * PI.toFloat())
                        val h1 = sin(a * 4f + phase * 2.4f)
                        val h2 = sin(a * 8f - phase * 3.1f) * 0.5f
                        val h3 = cos(a * 12f + phase * 1.8f) * 0.28f
                        val disp = ((h1 + h2 + h3) / 1.78f) * (10f + 22f * (0.35f + normalizedRms))
                        val r = (waveBaseR + disp).coerceAtMost(size.minDimension * 0.48f)
                        val px = center.x + cos(a) * r
                        val py = center.y + sin(a) * r
                        if (s == 0) radialWave.moveTo(px, py) else radialWave.lineTo(px, py)
                    }
                    radialWave.close()
                    drawPath(
                        path = radialWave,
                        brush = Brush.sweepGradient(listOf(NexarvisCyan, NexarvisPrimaryBlue, NexarvisViolet, NexarvisCyan)),
                        style = Stroke(width = 2.6.dp.toPx(), cap = StrokeCap.Round)
                    )

                    // 48-bar animated 360-degree audio spectrum equalizer around the 3D orb
                    val barCount = 48
                    for (i in 0 until barCount) {
                        val angle = (i * (2f * PI / barCount)).toFloat() + phase * 0.18f
                        val h1 = kotlin.math.abs(sin(angle * 3f + phase * 2.6f))
                        val h2 = kotlin.math.abs(cos(angle * 6f - phase * 3.4f))
                        val energy = (0.55f * h1 + 0.45f * h2) * (0.42f + 0.78f * normalizedRms)
                        val inner = dynamicR * 1.07f
                        val outer = (inner + 8f + 34f * energy).coerceAtMost(size.minDimension * 0.49f)
                        val barColor = when (i % 3) {
                            0 -> NexarvisCyan
                            1 -> NexarvisPrimaryBlue
                            else -> NexarvisViolet
                        }
                        drawLine(
                            color = barColor.copy(alpha = 0.88f),
                            start = Offset(center.x + cos(angle) * inner, center.y + sin(angle) * inner),
                            end = Offset(center.x + cos(angle) * outer, center.y + sin(angle) * outer),
                            strokeWidth = 2.6.dp.toPx(),
                            cap = StrokeCap.Round
                        )
                    }

                    // 3D Sculpted Core Sphere (Directional Key Light + Deep Shadow + Specular Crescent)
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color.Black.copy(alpha = 0.50f), Color.Transparent),
                            center = Offset(center.x + dynamicR * 0.10f, center.y + dynamicR * 0.16f),
                            radius = dynamicR * 1.14f
                        ),
                        radius = dynamicR * 1.12f,
                        center = Offset(center.x + dynamicR * 0.08f, center.y + dynamicR * 0.14f)
                    )
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                Color(0xFF7BE8FF),
                                NexarvisCyan,
                                NexarvisPrimaryBlue,
                                Color(0xFF0D1A38)
                            ),
                            center = Offset(center.x - dynamicR * 0.32f, center.y - dynamicR * 0.34f),
                            radius = dynamicR * 1.38f
                        ),
                        radius = dynamicR,
                        center = center
                    )
                    // Specular glass highlight
                    drawArc(
                        brush = Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.72f), Color.Transparent)),
                        startAngle = 205f,
                        sweepAngle = 128f,
                        useCenter = false,
                        topLeft = Offset(center.x - dynamicR * 0.84f, center.y - dynamicR * 0.84f),
                        size = androidx.compose.ui.geometry.Size(dynamicR * 1.68f, dynamicR * 1.68f),
                        style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                    )
                    // Bottom violet rim bounce light
                    drawArc(
                        brush = Brush.horizontalGradient(listOf(Color.Transparent, NexarvisViolet.copy(alpha = 0.75f), Color.Transparent)),
                        startAngle = 28f,
                        sweepAngle = 124f,
                        useCenter = false,
                        topLeft = Offset(center.x - dynamicR * 0.88f, center.y - dynamicR * 0.88f),
                        size = androidx.compose.ui.geometry.Size(dynamicR * 1.76f, dynamicR * 1.76f),
                        style = Stroke(width = 2.4.dp.toPx(), cap = StrokeCap.Round)
                    )
                }

                NexLiveOrbState.THINKING -> {
                    val rotDeg = (phase / (2f * PI).toFloat()) * 360f
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(NexarvisViolet.copy(alpha = 0.42f), Color.Transparent),
                            center = center,
                            radius = baseRadius * 1.75f
                        ),
                        radius = baseRadius * 1.75f,
                        center = center
                    )
                    drawArc(
                        color = NexarvisViolet,
                        startAngle = rotDeg,
                        sweepAngle = 115f,
                        useCenter = false,
                        topLeft = Offset(center.x - baseRadius * 1.32f, center.y - baseRadius * 1.32f),
                        size = androidx.compose.ui.geometry.Size(baseRadius * 2.64f, baseRadius * 2.64f),
                        style = Stroke(width = 4.5.dp.toPx(), cap = StrokeCap.Round)
                    )
                    drawArc(
                        color = NexarvisCyan,
                        startAngle = -rotDeg * 1.3f,
                        sweepAngle = 95f,
                        useCenter = false,
                        topLeft = Offset(center.x - baseRadius * 1.14f, center.y - baseRadius * 1.14f),
                        size = androidx.compose.ui.geometry.Size(baseRadius * 2.28f, baseRadius * 2.28f),
                        style = Stroke(width = 3.5.dp.toPx(), cap = StrokeCap.Round)
                    )
                    val thinkR = baseRadius * pulse
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color(0xFFA799FF), NexarvisViolet, NexarvisPrimaryBlue, Color(0xFF101736)),
                            center = Offset(center.x - thinkR * 0.30f, center.y - thinkR * 0.32f),
                            radius = thinkR * 1.4f
                        ),
                        radius = thinkR,
                        center = center
                    )
                    drawArc(
                        brush = Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.60f), Color.Transparent)),
                        startAngle = 205f,
                        sweepAngle = 125f,
                        useCenter = false,
                        topLeft = Offset(center.x - thinkR * 0.84f, center.y - thinkR * 0.84f),
                        size = androidx.compose.ui.geometry.Size(thinkR * 1.68f, thinkR * 1.68f),
                        style = Stroke(width = 2.6.dp.toPx(), cap = StrokeCap.Round)
                    )
                }

                NexLiveOrbState.SPEAKING -> {
                    val speakR = baseRadius * (0.98f + (pulse - 0.92f) * 1.1f)
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                NexarvisPrimaryBlue.copy(alpha = 0.42f),
                                NexarvisViolet.copy(alpha = 0.24f),
                                Color.Transparent
                            ),
                            center = center,
                            radius = speakR * 1.7f
                        ),
                        radius = speakR * 1.7f,
                        center = center
                    )
                    drawCircle(
                        brush = Brush.linearGradient(
                            colors = listOf(NexarvisCyan, NexarvisPrimaryBlue, NexarvisViolet)
                        ),
                        radius = speakR,
                        center = center
                    )
                    // Fluid dual sine audio wave across the orb
                    val path1 = Path()
                    val path2 = Path()
                    val left = center.x - speakR * 0.85f
                    val widthSpan = speakR * 1.7f
                    val steps = 36
                    for (i in 0..steps) {
                        val t = i.toFloat() / steps
                        val x = left + widthSpan * t
                        val env = sin(t * PI).toFloat()
                        val y1 = center.y + sin(t * 4f * PI.toFloat() + phase * 2.4f) * (20f * env)
                        val y2 = center.y + cos(t * 3f * PI.toFloat() - phase * 1.9f) * (15f * env)
                        if (i == 0) {
                            path1.moveTo(x, y1)
                            path2.moveTo(x, y2)
                        } else {
                            path1.lineTo(x, y1)
                            path2.lineTo(x, y2)
                        }
                    }
                    drawPath(path1, Color.White.copy(alpha = 0.92f), style = Stroke(width = 4f, cap = StrokeCap.Round))
                    drawPath(path2, NexarvisCyan.copy(alpha = 0.85f), style = Stroke(width = 3f, cap = StrokeCap.Round))
                }

                NexLiveOrbState.PAUSED_MUTED -> {
                    drawCircle(
                        color = NexarvisSurfaceElevated,
                        radius = baseRadius * 1.15f,
                        center = center,
                        style = Stroke(width = 2.5f)
                    )
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(NexarvisSurfaceElevated, NexarvisSurface),
                            center = center,
                            radius = baseRadius
                        ),
                        radius = baseRadius,
                        center = center
                    )
                }
            }
        }

        // Center State Icon
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(CircleShape)
                .background(NexarvisBg.copy(alpha = if (orbState == NexLiveOrbState.SPEAKING) 0.25f else 0.42f)),
            contentAlignment = Alignment.Center
        ) {
            when (orbState) {
                NexLiveOrbState.LISTENING -> Icon(
                    Icons.Default.Mic,
                    contentDescription = "Listening",
                    tint = Color.White,
                    modifier = Modifier.size(28.dp)
                )
                NexLiveOrbState.THINKING -> CircularProgressIndicator(
                    modifier = Modifier.size(26.dp),
                    color = Color.White,
                    strokeWidth = 2.6.dp
                )
                NexLiveOrbState.SPEAKING -> Icon(
                    Icons.Default.VolumeUp,
                    contentDescription = "Speaking — tap to interrupt",
                    tint = Color.White,
                    modifier = Modifier.size(28.dp)
                )
                NexLiveOrbState.PAUSED_MUTED -> Icon(
                    Icons.Default.MicOff,
                    contentDescription = "Paused or Muted",
                    tint = NexarvisMutedText,
                    modifier = Modifier.size(26.dp)
                )
            }
        }
    }
}

/**
 * On-Screen Glassmorphism Step Card shown while NexLive Voice explains a scanned homework problem.
 */
@Composable
fun NexLiveHomeworkStepOverlayCard(
    session: HomeworkSolutionSession,
    currentStepIndex: Int,
    onRepeatStep: () -> Unit,
    onNextStep: () -> Unit,
    onSaveToChat: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val activeStep = session.steps.getOrElse(currentStepIndex) { session.steps.last() }
    val hasNext = currentStepIndex < session.steps.lastIndex

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("nexlive_homework_step_card"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = NexarvisSurface.copy(alpha = 0.96f)),
        border = BorderStroke(1.dp, NexarvisCyan.copy(alpha = 0.55f))
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.School, contentDescription = null, tint = NexarvisCyan, modifier = Modifier.size(16.dp))
                    Text(
                        text = if (session.tutorMode == HomeworkTutorMode.WALK_ME_THROUGH) {
                            "TUTOR STEP ${currentStepIndex + 1} OF ${session.steps.size}"
                        } else {
                            "HOMEWORK SOLUTION • ${session.steps.size} STEPS"
                        },
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = NexarvisCyan,
                        letterSpacing = 0.6.sp
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(Icons.Default.Close, contentDescription = "Close homework card", tint = NexarvisMutedText, modifier = Modifier.size(16.dp))
                }
            }

            // Recognized Problem Banner
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = NexarvisBg,
                border = BorderStroke(1.dp, NexarvisBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    Text(
                        text = "RECOGNIZED PROBLEM",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = NexarvisMutedText
                    )
                    Text(
                        text = session.recognizedProblem,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        color = NexarvisWhiteText
                    )
                }
            }

            // Active Step Content
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = NexarvisSurfaceElevated,
                border = BorderStroke(1.dp, NexarvisViolet.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(11.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "Step ${activeStep.stepNumber}: ${activeStep.title}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = NexarvisViolet
                    )
                    Text(
                        text = activeStep.writtenExplanation,
                        fontSize = 12.5.sp,
                        color = NexarvisWhiteText,
                        lineHeight = 18.sp
                    )
                    if (!hasNext || session.tutorMode == HomeworkTutorMode.FULL_SOLUTION) {
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Final Answer: ${session.finalAnswer}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = NexarvisSuccess
                        )
                    }
                }
            }

            // Action Row: Repeat Step, Next Step, Save to Nexora Chat
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                OutlinedButton(
                    onClick = onRepeatStep,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("homework_repeat_step_btn"),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, NexarvisCyan.copy(alpha = 0.55f))
                ) {
                    Icon(Icons.Default.Replay, contentDescription = null, tint = NexarvisCyan, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Repeat", fontSize = 11.sp, color = NexarvisCyan, fontWeight = FontWeight.Bold, maxLines = 1)
                }

                Button(
                    onClick = onNextStep,
                    enabled = hasNext,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("homework_next_step_btn"),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = NexarvisPrimaryBlue,
                        disabledContainerColor = NexarvisSurfaceElevated
                    )
                ) {
                    Text(if (hasNext) "Next Step" else "Done", fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                    if (hasNext) {
                        Spacer(modifier = Modifier.width(3.dp))
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(15.dp))
                    }
                }

                OutlinedButton(
                    onClick = onSaveToChat,
                    modifier = Modifier
                        .weight(1.1f)
                        .heightIn(min = 48.dp)
                        .testTag("homework_save_chat_btn"),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, NexarvisSuccess.copy(alpha = 0.6f))
                ) {
                    Icon(Icons.Default.BookmarkAdd, contentDescription = null, tint = NexarvisSuccess, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Save Chat", fontSize = 11.sp, color = NexarvisSuccess, fontWeight = FontWeight.Bold, maxLines = 1)
                }
            }
        }
    }
}

/**
 * Camera Homework Solver Modal inside NexLive Voice:
 * Live CameraX preview + Front/Rear camera switch + Zero-permission "Upload Photo" fallback +
 * Tutor Mode vs Full Solution toggle + "Capture & Solve".
 */
@Composable
fun NexLiveHomeworkScannerDialog(
    initialMode: HomeworkTutorMode,
    onDismiss: () -> Unit,
    onSolveCapturedBase64: (base64Jpeg: String, mode: HomeworkTutorMode) -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var tutorMode by remember { mutableStateOf(initialMode) }
    var lensFacing by remember { mutableIntStateOf(CameraSelector.LENS_FACING_BACK) }
    var isCapturing by remember { mutableStateOf(false) }
    var cameraError by remember { mutableStateOf<String?>(null) }

    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
        )
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasCameraPermission = granted
        if (!granted) {
            cameraError = "Camera permission denied — you can still use Upload Photo below."
        }
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            val encoded = encodeHomeworkUriToBase64(context, uri)
            if (encoded != null) {
                onSolveCapturedBase64(encoded, tutorMode)
            } else {
                cameraError = "Could not read selected image. Please try another photo."
            }
        }
    }

    val cameraExecutor = remember { Executors.newSingleThreadExecutor() }
    val imageCapture = remember {
        ImageCapture.Builder()
            .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
            .build()
    }

    DisposableEffect(Unit) {
        onDispose {
            cameraExecutor.shutdown()
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            shape = RoundedCornerShape(24.dp),
            color = NexarvisBg,
            border = BorderStroke(1.dp, NexarvisCyan.copy(alpha = 0.5f))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Default.DocumentScanner, contentDescription = null, tint = NexarvisCyan, modifier = Modifier.size(22.dp))
                        Column {
                            Text("Camera Homework Solver", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = NexarvisWhiteText)
                            Text("Point at math/science problem or upload photo", fontSize = 10.5.sp, color = NexarvisSecondaryText)
                        }
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("homework_scanner_close")
                    ) {
                        Icon(Icons.Default.Close, contentDescription = "Close scanner", tint = NexarvisWhiteText)
                    }
                }

                // Tutor Mode vs Full Solution Toggle
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(NexarvisSurface)
                        .border(1.dp, NexarvisBorder, RoundedCornerShape(12.dp))
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    HomeworkTutorMode.entries.forEach { mode ->
                        val selected = tutorMode == mode
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 44.dp)
                                .clip(RoundedCornerShape(9.dp))
                                .clickable { tutorMode = mode }
                                .testTag("homework_mode_${mode.name.lowercase()}"),
                            shape = RoundedCornerShape(9.dp),
                            color = if (selected) NexarvisPrimaryBlue else Color.Transparent
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)) {
                                Text(
                                    text = if (mode == HomeworkTutorMode.WALK_ME_THROUGH) "Walk Me Through" else "Full Solution",
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (selected) Color.White else NexarvisSecondaryText,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }

                // CameraX Live Preview Area (or Permission/Desktop Fallback)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .clip(RoundedCornerShape(18.dp))
                        .background(NexarvisSurface)
                        .border(1.dp, NexarvisBorder, RoundedCornerShape(18.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    if (hasCameraPermission) {
                        AndroidView(
                            modifier = Modifier
                                .fillMaxSize()
                                .testTag("homework_camerax_preview"),
                            factory = { ctx -> PreviewView(ctx) },
                            update = { previewView ->
                                val providerFuture = ProcessCameraProvider.getInstance(context)
                                providerFuture.addListener({
                                    try {
                                        val provider = providerFuture.get()
                                        val preview = Preview.Builder().build().also {
                                            it.surfaceProvider = previewView.surfaceProvider
                                        }
                                        val selector = CameraSelector.Builder()
                                            .requireLensFacing(lensFacing)
                                            .build()
                                        provider.unbindAll()
                                        provider.bindToLifecycle(lifecycleOwner, selector, preview, imageCapture)
                                        cameraError = null
                                    } catch (e: Exception) {
                                        cameraError = "Live camera unavailable on this device — use Upload Photo below."
                                    }
                                }, ContextCompat.getMainExecutor(context))
                            }
                        )

                        // Scanning guide reticle + front/rear switch button
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(0.84f)
                                .height(160.dp)
                                .border(2.dp, NexarvisCyan.copy(alpha = 0.75f), RoundedCornerShape(14.dp))
                        )

                        IconButton(
                            onClick = {
                                lensFacing = if (lensFacing == CameraSelector.LENS_FACING_BACK) {
                                    CameraSelector.LENS_FACING_FRONT
                                } else {
                                    CameraSelector.LENS_FACING_BACK
                                }
                            },
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(10.dp)
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(NexarvisBg.copy(alpha = 0.78f))
                                .border(1.dp, NexarvisCyan.copy(alpha = 0.5f), CircleShape)
                                .testTag("homework_camera_switch_lens")
                        ) {
                            Icon(Icons.Default.Cameraswitch, contentDescription = "Switch Front/Rear Camera", tint = NexarvisCyan)
                        }
                    } else {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(Icons.Default.DocumentScanner, contentDescription = null, tint = NexarvisCyan, modifier = Modifier.size(44.dp))
                            Text(
                                text = "Grant Camera permission to scan handwritten homework live, or upload a photo directly.",
                                fontSize = 12.5.sp,
                                color = NexarvisSecondaryText,
                                textAlign = TextAlign.Center
                            )
                            Button(
                                onClick = { cameraPermissionLauncher.launch(Manifest.permission.CAMERA) },
                                colors = ButtonDefaults.buttonColors(containerColor = NexarvisPrimaryBlue),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.heightIn(min = 48.dp)
                            ) {
                                Text("Enable Live Camera", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                cameraError?.let { err ->
                    Text(err, fontSize = 11.sp, color = NexarvisWarning, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                }

                // Bottom Controls: Upload Photo Fallback + Capture & Solve CTA
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 50.dp)
                            .testTag("homework_upload_photo_btn"),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, NexarvisCyan.copy(alpha = 0.65f))
                    ) {
                        Icon(Icons.Default.PhotoLibrary, contentDescription = null, tint = NexarvisCyan, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Upload Photo", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = NexarvisCyan)
                    }

                    Button(
                        onClick = {
                            if (!hasCameraPermission) {
                                cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                                return@Button
                            }
                            if (isCapturing) return@Button
                            isCapturing = true
                            imageCapture.takePicture(
                                ContextCompat.getMainExecutor(context),
                                object : ImageCapture.OnImageCapturedCallback() {
                                    override fun onCaptureSuccess(image: ImageProxy) {
                                        val encoded = encodeImageProxyToBase64(image)
                                        image.close()
                                        isCapturing = false
                                        if (encoded != null) {
                                            onSolveCapturedBase64(encoded, tutorMode)
                                        } else {
                                            cameraError = "Capture failed — please try Upload Photo."
                                        }
                                    }

                                    override fun onError(exception: ImageCaptureException) {
                                        isCapturing = false
                                        cameraError = "Camera capture error: ${exception.message ?: "use Upload Photo"}"
                                    }
                                }
                            )
                        },
                        enabled = !isCapturing,
                        modifier = Modifier
                            .weight(1.25f)
                            .heightIn(min = 50.dp)
                            .testTag("homework_capture_and_solve_btn"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = NexarvisViolet)
                    ) {
                        if (isCapturing) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), color = Color.White, strokeWidth = 2.dp)
                        } else {
                            Icon(Icons.Default.DocumentScanner, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Capture & Solve", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

/**
 * Slide-Up Live Transcript Drawer with "Save to Nexora Chat".
 */
@Composable
fun NexLiveTranscriptDrawerDialog(
    entries: List<NexLiveTranscriptEntry>,
    onSaveToChat: () -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.55f)),
            contentAlignment = Alignment.BottomCenter
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(0.76f),
                shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                color = NexarvisBg,
                border = BorderStroke(1.dp, NexarvisCyan.copy(alpha = 0.45f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Default.GraphicEq, contentDescription = null, tint = NexarvisCyan, modifier = Modifier.size(20.dp))
                            Column {
                                Text("Live Transcript", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = NexarvisWhiteText)
                                Text("${entries.size} spoken messages", fontSize = 11.sp, color = NexarvisSecondaryText)
                            }
                        }
                        IconButton(onClick = onDismiss) {
                            Icon(Icons.Default.Close, contentDescription = "Close transcript", tint = NexarvisWhiteText)
                        }
                    }

                    HorizontalDivider(color = NexarvisBorder)

                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(entries, key = { it.id }) { item ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = if (item.isUser) Arrangement.End else Arrangement.Start
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (item.isUser) NexarvisPrimaryBlue.copy(alpha = 0.24f) else NexarvisSurface,
                                    border = BorderStroke(1.dp, if (item.isUser) NexarvisPrimaryBlue else NexarvisBorder)
                                ) {
                                    Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)) {
                                        Text(
                                            text = item.speaker.uppercase(),
                                            fontSize = 9.5.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = if (item.isUser) NexarvisCyan else NexarvisViolet
                                        )
                                        Spacer(modifier = Modifier.height(3.dp))
                                        Text(
                                            text = item.text,
                                            fontSize = 12.5.sp,
                                            color = NexarvisWhiteText,
                                            lineHeight = 18.sp
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Button(
                        onClick = onSaveToChat,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("nexlive_drawer_save_to_chat_btn"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = NexarvisSuccess)
                    ) {
                        Icon(Icons.Default.BookmarkAdd, contentDescription = null, tint = NexarvisBg, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Save to Nexora Chat", fontWeight = FontWeight.Bold, color = NexarvisBg)
                    }
                }
            }
        }
    }
}

fun encodeHomeworkUriToBase64(context: Context, uri: Uri): String? {
    return try {
        val raw = context.contentResolver.openInputStream(uri)?.use { it.readBytes() } ?: return null
        val bmp = BitmapFactory.decodeByteArray(raw, 0, raw.size) ?: return null
        compressBitmapToJpegBase64(bmp)
    } catch (_: Exception) {
        null
    }
}

private fun encodeImageProxyToBase64(image: ImageProxy): String? {
    return try {
        val buffer = image.planes[0].buffer
        val bytes = ByteArray(buffer.remaining())
        buffer.get(bytes)
        val rawBmp = BitmapFactory.decodeByteArray(bytes, 0, bytes.size) ?: return null
        val rotation = image.imageInfo.rotationDegrees
        val rotated = if (rotation != 0) {
            val matrix = Matrix().apply { postRotate(rotation.toFloat()) }
            Bitmap.createBitmap(rawBmp, 0, 0, rawBmp.width, rawBmp.height, matrix, true).also {
                if (it !== rawBmp) rawBmp.recycle()
            }
        } else rawBmp
        compressBitmapToJpegBase64(rotated)
    } catch (_: Exception) {
        null
    }
}

private fun compressBitmapToJpegBase64(bmp: Bitmap): String {
    val scaled = if (bmp.width > 1024) {
        val h = (bmp.height * (1024.0 / bmp.width)).roundToInt().coerceAtLeast(1)
        Bitmap.createScaledBitmap(bmp, 1024, h, true)
    } else bmp
    val bytes = ByteArrayOutputStream().use { out ->
        scaled.compress(Bitmap.CompressFormat.JPEG, 82, out)
        out.toByteArray()
    }
    if (scaled !== bmp) scaled.recycle()
    bmp.recycle()
    return Base64.encodeToString(bytes, Base64.NO_WRAP)
}
