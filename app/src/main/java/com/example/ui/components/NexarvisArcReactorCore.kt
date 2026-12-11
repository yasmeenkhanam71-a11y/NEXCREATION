package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Sensors
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.NexarvisBg
import com.example.ui.theme.NexarvisBorder
import com.example.ui.theme.NexarvisBorderBright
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
import com.example.ui.theme.SpaceGroteskFontFamily
import com.example.ui.viewmodel.NexarvisCoreState
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

val NexarvisObsidianBg = NexarvisBg
val NexarvisHudPanel = NexarvisSurface
val NexarvisHudPanelElevated = NexarvisSurfaceElevated
val NexarvisHudBorder = NexarvisBorder
val NexarvisArcCyan = NexarvisCyan
val NexarvisIceCyan = NexarvisWhiteText
val NexarvisElectricBlue = NexarvisPrimaryBlue
val NexarvisIndigoCore = NexarvisViolet
val NexarvisEmeraldOk = NexarvisSuccess
val NexarvisAmberWarn = NexarvisWarning
val NexarvisCrimsonAlert = NexarvisError
val NexarvisTextPrimary = NexarvisWhiteText
val NexarvisTextSecondary = NexarvisSecondaryText
val NexarvisTextMuted = NexarvisMutedText

@Composable
fun NexarvisAssistantOrb(
    coreState: NexarvisCoreState,
    audioRms: Float,
    handsFreeActive: Boolean,
    onCoreTap: () -> Unit,
    modifier: Modifier = Modifier,
    coreSize: Dp = 212.dp
) {
    val isListening = coreState == NexarvisCoreState.LISTENING
    val infinite = rememberInfiniteTransition(label = "nexarvis_3d_orb_motion")
    val wavePhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1650, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "orb_wave_phase"
    )
    val orbitAngle by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 6800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "orb_3d_orbit"
    )
    val rippleProgress by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "orb_acoustic_ripple"
    )

    val activeAccent by animateColorAsState(
        targetValue = when (coreState) {
            NexarvisCoreState.ALERT -> NexarvisError
            NexarvisCoreState.SPEAKING -> NexarvisSuccess
            NexarvisCoreState.LISTENING -> NexarvisCyan
            NexarvisCoreState.PROCESSING, NexarvisCoreState.EXECUTING -> NexarvisViolet
            NexarvisCoreState.STANDBY -> NexarvisPrimaryBlue
        },
        animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing),
        label = "nexarvis_orb_accent"
    )

    val normalizedRms by animateFloatAsState(
        targetValue = when (coreState) {
            NexarvisCoreState.LISTENING -> (audioRms / 10f).coerceIn(0.28f, 1f)
            NexarvisCoreState.SPEAKING -> 0.58f
            NexarvisCoreState.PROCESSING, NexarvisCoreState.EXECUTING -> 0.42f
            else -> 0f
        },
        animationSpec = tween(durationMillis = 120, easing = FastOutSlowInEasing),
        label = "nexarvis_orb_rms"
    )

    val listeningBlend by animateFloatAsState(
        targetValue = if (isListening) 1f else 0f,
        animationSpec = tween(durationMillis = 260, easing = FastOutSlowInEasing),
        label = "nexarvis_listening_blend"
    )

    val progressSweep by animateFloatAsState(
        targetValue = when (coreState) {
            NexarvisCoreState.STANDBY -> if (handsFreeActive) 360f else 135f
            NexarvisCoreState.LISTENING -> 260f + normalizedRms * 100f
            NexarvisCoreState.PROCESSING -> 220f
            NexarvisCoreState.EXECUTING -> 300f
            NexarvisCoreState.SPEAKING -> 360f
            NexarvisCoreState.ALERT -> 360f
        },
        animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing),
        label = "nexarvis_orb_sweep"
    )

    val stateLabel = when (coreState) {
        NexarvisCoreState.STANDBY -> if (handsFreeActive) "HANDS-FREE" else "STANDBY • TAP"
        NexarvisCoreState.LISTENING -> "LISTENING"
        NexarvisCoreState.PROCESSING -> "PLANNING"
        NexarvisCoreState.EXECUTING -> "EXECUTING"
        NexarvisCoreState.SPEAKING -> "SPEAKING"
        NexarvisCoreState.ALERT -> "ALERT"
    }

    val coreIcon = when (coreState) {
        NexarvisCoreState.LISTENING -> Icons.Rounded.Mic
        NexarvisCoreState.SPEAKING -> Icons.Rounded.GraphicEq
        NexarvisCoreState.PROCESSING, NexarvisCoreState.EXECUTING -> Icons.Rounded.Psychology
        NexarvisCoreState.ALERT -> Icons.Rounded.WarningAmber
        NexarvisCoreState.STANDBY -> Icons.Rounded.Sensors
    }

    Box(
        modifier = modifier
            .size(coreSize)
            .clip(CircleShape)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(bounded = true, color = NexarvisCyan),
                role = Role.Button,
                onClick = onCoreTap
            )
            .testTag("nexarvis_core_button"),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cx = size.width / 2f
            val cy = size.height / 2f
            val maxRadius = size.minDimension / 2f

            // Volumetric 3D ambient aura glow
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        activeAccent.copy(alpha = 0.34f + normalizedRms * 0.20f),
                        NexarvisPrimaryBlue.copy(alpha = 0.14f),
                        Color.Transparent
                    ),
                    center = Offset(cx, cy),
                    radius = maxRadius
                ),
                radius = maxRadius,
                center = Offset(cx, cy)
            )

            // Concentric expanding acoustic sonar ripples when voice listening is active
            if (listeningBlend > 0.02f) {
                for (ringIdx in 0..1) {
                    val t = (rippleProgress + ringIdx * 0.5f) % 1f
                    val r = maxRadius * (0.64f + t * 0.34f)
                    val alpha = (1f - t) * 0.50f * listeningBlend
                    drawCircle(
                        color = NexarvisCyan.copy(alpha = alpha),
                        radius = r,
                        center = Offset(cx, cy),
                        style = Stroke(width = (2.2f - t * 1.2f).dp.toPx())
                    )
                }

                // Continuous fluid 360-degree closed radial audio waveform ring around the 3D orb
                val wavePath = Path()
                val sampleCount = 72
                val baseWaveR = maxRadius * 0.78f
                for (s in 0..sampleCount) {
                    val angle = (s.toFloat() / sampleCount) * (2f * PI.toFloat())
                    val harmonic1 = sin(angle * 4f + wavePhase * 2.2f)
                    val harmonic2 = sin(angle * 7f - wavePhase * 3.1f) * 0.55f
                    val harmonic3 = cos(angle * 11f + wavePhase * 1.7f) * 0.3f
                    val amp = ((harmonic1 + harmonic2 + harmonic3) / 1.85f) *
                        maxRadius * (0.045f + normalizedRms * 0.085f) * listeningBlend
                    val r = (baseWaveR + amp).coerceIn(maxRadius * 0.65f, maxRadius * 0.96f)
                    val x = cx + cos(angle) * r
                    val y = cy + sin(angle) * r
                    if (s == 0) wavePath.moveTo(x, y) else wavePath.lineTo(x, y)
                }
                wavePath.close()
                drawPath(
                    path = wavePath,
                    brush = Brush.sweepGradient(
                        listOf(
                            NexarvisCyan.copy(alpha = 0.9f * listeningBlend),
                            NexarvisPrimaryBlue.copy(alpha = 0.85f * listeningBlend),
                            NexarvisViolet.copy(alpha = 0.9f * listeningBlend),
                            NexarvisCyan.copy(alpha = 0.9f * listeningBlend)
                        )
                    ),
                    style = Stroke(width = 2.4.dp.toPx(), cap = StrokeCap.Round)
                )
            }

            // 48-bar 360-degree animated radial audio spectrum visualizer around the 3D orb
            val barCount = 48
            val barBaseInner = maxRadius * 0.77f
            for (i in 0 until barCount) {
                val angleRad = (i * (360.0 / barCount) - 90.0) * PI / 180.0
                val isMajor = i % 4 == 0
                val dynamicWave = if (isListening || normalizedRms > 0f) {
                    val h1 = abs(sin(angleRad * 3.0 + wavePhase * 2.4))
                    val h2 = abs(cos(angleRad * 6.0 - wavePhase * 3.2))
                    val h3 = (sin(angleRad * 9.0 + wavePhase * 1.6) + 1.0) * 0.5
                    val energy = (0.45 * h1 + 0.35 * h2 + 0.20 * h3).toFloat()
                    val boost = if (isListening) 0.17f else 0.08f
                    maxRadius * boost * (0.28f + 0.72f * energy) * (0.55f + 0.65f * normalizedRms)
                } else {
                    0f
                }

                val rIn = barBaseInner - dynamicWave * 0.18f
                val rOut = (if (isMajor) maxRadius * 0.85f else maxRadius * 0.82f) + dynamicWave
                val barColor = when {
                    isListening -> if (i % 3 == 0) NexarvisCyan else if (i % 3 == 1) NexarvisPrimaryBlue else NexarvisViolet
                    normalizedRms > 0f -> activeAccent.copy(alpha = if (isMajor) 0.92f else 0.58f)
                    isMajor -> NexarvisBorderBright
                    else -> NexarvisBorder
                }
                drawLine(
                    color = barColor.copy(alpha = if (isListening) (0.70f + 0.30f * normalizedRms).coerceAtMost(1f) else 0.75f),
                    start = Offset(cx + (cos(angleRad) * rIn).toFloat(), cy + (sin(angleRad) * rIn).toFloat()),
                    end = Offset(cx + (cos(angleRad) * rOut.coerceAtMost(maxRadius * 0.98f)).toFloat(), cy + (sin(angleRad) * rOut.coerceAtMost(maxRadius * 0.98f)).toFloat()),
                    strokeWidth = if (isListening) 2.4.dp.toPx() else if (isMajor) 2.0.dp.toPx() else 1.2.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }

            // 3D tilted holographic orbital rings (depth illusion)
            val orbitRadius = maxRadius * 0.70f
            rotate(degrees = orbitAngle, pivot = Offset(cx, cy)) {
                drawOval(
                    brush = Brush.linearGradient(
                        listOf(activeAccent.copy(alpha = 0.65f), Color.Transparent, NexarvisViolet.copy(alpha = 0.55f))
                    ),
                    topLeft = Offset(cx - orbitRadius, cy - orbitRadius * 0.42f),
                    size = Size(orbitRadius * 2f, orbitRadius * 0.84f),
                    style = Stroke(width = 1.6.dp.toPx())
                )
            }
            rotate(degrees = -orbitAngle * 0.75f + 60f, pivot = Offset(cx, cy)) {
                drawOval(
                    brush = Brush.linearGradient(
                        listOf(NexarvisCyan.copy(alpha = 0.45f), Color.Transparent, NexarvisPrimaryBlue.copy(alpha = 0.5f))
                    ),
                    topLeft = Offset(cx - orbitRadius * 0.94f, cy - orbitRadius * 0.36f),
                    size = Size(orbitRadius * 1.88f, orbitRadius * 0.72f),
                    style = Stroke(width = 1.2.dp.toPx())
                )
            }

            // Recessed orbital status track
            val trackRadius = maxRadius * 0.69f
            drawCircle(
                color = Color(0xFF1D2D4F),
                radius = trackRadius,
                center = Offset(cx, cy),
                style = Stroke(width = 2.6.dp.toPx())
            )
            drawArc(
                brush = Brush.sweepGradient(listOf(NexarvisPrimaryBlue, activeAccent, NexarvisWhiteText, activeAccent, NexarvisPrimaryBlue)),
                startAngle = -90f,
                sweepAngle = progressSweep,
                useCenter = false,
                topLeft = Offset(cx - trackRadius, cy - trackRadius),
                size = Size(trackRadius * 2f, trackRadius * 2f),
                style = Stroke(width = 3.2.dp.toPx(), cap = StrokeCap.Round)
            )

            // Sculpted 3D Glass-Metal Core Sphere (Directional Key Light + Deep Ambient Occlusion + Rim Light)
            val innerRadius = maxRadius * (0.56f + normalizedRms * 0.032f)
            // Soft drop shadow beneath 3D sphere
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color.Black.copy(alpha = 0.55f), Color.Transparent),
                    center = Offset(cx + innerRadius * 0.08f, cy + innerRadius * 0.16f),
                    radius = innerRadius * 1.15f
                ),
                radius = innerRadius * 1.12f,
                center = Offset(cx + innerRadius * 0.06f, cy + innerRadius * 0.12f)
            )
            // 3D sphere body shading
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFF4C7BE8),
                        Color(0xFF213C7A),
                        Color(0xFF0E1B36),
                        Color(0xFF070D1D)
                    ),
                    center = Offset(cx - innerRadius * 0.32f, cy - innerRadius * 0.34f),
                    radius = innerRadius * 1.42f
                ),
                radius = innerRadius,
                center = Offset(cx, cy)
            )
            // Bottom cyan rim bounce light (gives realistic 3D orb depth)
            drawArc(
                brush = Brush.horizontalGradient(listOf(Color.Transparent, activeAccent.copy(alpha = 0.65f), Color.Transparent)),
                startAngle = 30f,
                sweepAngle = 120f,
                useCenter = false,
                topLeft = Offset(cx - innerRadius * 0.90f, cy - innerRadius * 0.90f),
                size = Size(innerRadius * 1.80f, innerRadius * 1.80f),
                style = Stroke(width = 2.4.dp.toPx(), cap = StrokeCap.Round)
            )
            // Specular glass top highlight crescent
            drawArc(
                brush = Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.65f), Color.Transparent)),
                startAngle = 205f,
                sweepAngle = 130f,
                useCenter = false,
                topLeft = Offset(cx - innerRadius * 0.85f, cy - innerRadius * 0.85f),
                size = Size(innerRadius * 1.70f, innerRadius * 1.70f),
                style = Stroke(width = 2.6.dp.toPx(), cap = StrokeCap.Round)
            )
            // Crisp specular light orb dot
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color.White.copy(alpha = 0.55f), Color.Transparent),
                    center = Offset(cx - innerRadius * 0.34f, cy - innerRadius * 0.36f),
                    radius = innerRadius * 0.28f
                ),
                radius = innerRadius * 0.28f,
                center = Offset(cx - innerRadius * 0.34f, cy - innerRadius * 0.36f)
            )
            drawCircle(
                color = activeAccent.copy(alpha = 0.88f),
                radius = innerRadius,
                center = Offset(cx, cy),
                style = Stroke(width = 1.6.dp.toPx())
            )
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(imageVector = coreIcon, contentDescription = "NEXARVIS Voice Core", tint = NexarvisWhiteText, modifier = Modifier.size(24.dp))
            Spacer(modifier = Modifier.height(4.dp))
            Text("NEXARVIS", fontFamily = SpaceGroteskFontFamily, fontSize = 12.5.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp, color = NexarvisWhiteText)
            Spacer(modifier = Modifier.height(2.dp))
            Text(stateLabel, fontFamily = JetBrainsMonoFontFamily, fontSize = 9.5.sp, fontWeight = FontWeight.SemiBold, color = activeAccent)
        }
    }
}

@Composable
fun NexarvisArcReactorCore(
    coreState: NexarvisCoreState,
    audioRms: Float,
    handsFreeActive: Boolean,
    onCoreTap: () -> Unit,
    modifier: Modifier = Modifier,
    coreSize: Dp = 212.dp
) = NexarvisAssistantOrb(coreState, audioRms, handsFreeActive, onCoreTap, modifier, coreSize)
