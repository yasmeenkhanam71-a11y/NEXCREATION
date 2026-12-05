package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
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
    coreSize: Dp = 196.dp
) {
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
            NexarvisCoreState.LISTENING -> (audioRms / 10f).coerceIn(0.15f, 1f)
            NexarvisCoreState.SPEAKING -> 0.55f
            NexarvisCoreState.PROCESSING, NexarvisCoreState.EXECUTING -> 0.40f
            else -> 0f
        },
        animationSpec = tween(durationMillis = 160, easing = FastOutSlowInEasing),
        label = "nexarvis_orb_rms"
    )

    val progressSweep by animateFloatAsState(
        targetValue = when (coreState) {
            NexarvisCoreState.STANDBY -> if (handsFreeActive) 360f else 120f
            NexarvisCoreState.LISTENING -> 240f + normalizedRms * 120f
            NexarvisCoreState.PROCESSING -> 210f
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

            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        activeAccent.copy(alpha = 0.28f + normalizedRms * 0.16f),
                        NexarvisPrimaryBlue.copy(alpha = 0.10f),
                        Color.Transparent
                    ),
                    center = Offset(cx, cy),
                    radius = maxRadius
                ),
                radius = maxRadius,
                center = Offset(cx, cy)
            )

            val tickOuterBase = maxRadius * 0.94f
            val tickInnerBase = maxRadius * 0.86f
            for (i in 0 until 32) {
                val angleRad = (i * (360.0 / 32.0) - 90.0) * PI / 180.0
                val isMajor = i % 4 == 0
                val waveBoost = if (normalizedRms > 0f) {
                    val harmonic = ((sin(i * 0.9) + 1.0) * 0.5).toFloat()
                    normalizedRms * maxRadius * 0.08f * (0.4f + 0.6f * harmonic)
                } else 0f
                val rIn = tickInnerBase - waveBoost * 0.4f
                val rOut = (if (isMajor) tickOuterBase else maxRadius * 0.91f) + waveBoost * 0.5f
                drawLine(
                    color = when {
                        normalizedRms > 0f -> activeAccent.copy(alpha = if (isMajor) 0.95f else 0.65f)
                        isMajor -> NexarvisBorderBright
                        else -> NexarvisBorder
                    },
                    start = Offset(cx + (cos(angleRad) * rIn).toFloat(), cy + (sin(angleRad) * rIn).toFloat()),
                    end = Offset(cx + (cos(angleRad) * rOut).toFloat(), cy + (sin(angleRad) * rOut).toFloat()),
                    strokeWidth = if (isMajor) 2.2.dp.toPx() else 1.4.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }

            val trackRadius = maxRadius * 0.77f
            drawCircle(color = Color(0xFF1D2D4F), radius = trackRadius, center = Offset(cx, cy), style = Stroke(width = 3.dp.toPx()))

            val arcTopLeft = Offset(cx - trackRadius, cy - trackRadius)
            val arcSize = Size(trackRadius * 2f, trackRadius * 2f)
            drawArc(
                brush = Brush.sweepGradient(listOf(NexarvisPrimaryBlue, activeAccent, NexarvisWhiteText, activeAccent, NexarvisPrimaryBlue)),
                startAngle = -90f,
                sweepAngle = progressSweep,
                useCenter = false,
                topLeft = arcTopLeft,
                size = arcSize,
                style = Stroke(width = 3.5.dp.toPx(), cap = StrokeCap.Round)
            )

            val innerRadius = maxRadius * (0.61f + normalizedRms * 0.035f)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFF2B4B8C), Color(0xFF132240), Color(0xFF0A1224)),
                    center = Offset(cx - innerRadius * 0.28f, cy - innerRadius * 0.30f),
                    radius = innerRadius * 1.35f
                ),
                radius = innerRadius,
                center = Offset(cx, cy)
            )
            drawArc(
                brush = Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.45f), Color.Transparent)),
                startAngle = 200f,
                sweepAngle = 140f,
                useCenter = false,
                topLeft = Offset(cx - innerRadius * 0.86f, cy - innerRadius * 0.86f),
                size = Size(innerRadius * 1.72f, innerRadius * 1.72f),
                style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
            )
            drawCircle(color = activeAccent.copy(alpha = 0.85f), radius = innerRadius, center = Offset(cx, cy), style = Stroke(width = 1.6.dp.toPx()))
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(imageVector = coreIcon, contentDescription = "NEXARVIS Voice Core", tint = NexarvisWhiteText, modifier = Modifier.size(24.dp))
            Spacer(modifier = Modifier.height(5.dp))
            Text("NEXARVIS", fontFamily = SpaceGroteskFontFamily, fontSize = 13.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp, color = NexarvisWhiteText)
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
    coreSize: Dp = 196.dp
) = NexarvisAssistantOrb(coreState, audioRms, handsFreeActive, onCoreTap, modifier, coreSize)
