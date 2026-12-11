package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.ui.theme.NexarvisBg
import com.example.ui.theme.NexarvisCyan
import com.example.ui.theme.NexarvisPrimaryBlue
import com.example.ui.theme.NexarvisViolet

/**
 * NEXORA AI 3D Volumetric Dark Command-Centre Canvas:
 * Combines deep obsidian navy (#080D19), continuous floating 3D light spheres,
 * and a subtle receding 3D perspective floor grid so every screen carries true 3D depth.
 */
@Composable
fun NexoraBrandedBackground(
    modifier: Modifier = Modifier,
    showWatermark: Boolean = false,
    content: @Composable BoxScope.() -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "nexora_3d_ambient_stage")
    val driftX by infiniteTransition.animateFloat(
        initialValue = -0.06f,
        targetValue = 0.06f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 7200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "aurora_drift_x"
    )
    val driftY by infiniteTransition.animateFloat(
        initialValue = -0.04f,
        targetValue = 0.04f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 9000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "aurora_drift_y"
    )
    val glowBreath by infiniteTransition.animateFloat(
        initialValue = 0.88f,
        targetValue = 1.14f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 5000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "aurora_breath"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(NexarvisBg)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val baseRadius = w.coerceAtLeast(h)

            // 1. Volumetric 3D Overhead Key Light (Electric Blue)
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(
                        NexarvisPrimaryBlue.copy(alpha = 0.24f * glowBreath),
                        NexarvisPrimaryBlue.copy(alpha = 0.07f),
                        Color.Transparent
                    ),
                    center = Offset(w * (0.14f + driftX), h * (0.07f + driftY)),
                    radius = baseRadius * 0.58f
                )
            )

            // 2. Volumetric 3D Rim Light (Electric Cyan)
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(
                        NexarvisCyan.copy(alpha = 0.19f * glowBreath),
                        NexarvisCyan.copy(alpha = 0.05f),
                        Color.Transparent
                    ),
                    center = Offset(w * (0.88f - driftX * 0.8f), h * (0.22f - driftY)),
                    radius = baseRadius * 0.48f
                )
            )

            // 3. Bottom-center 3D Violet Floor Reflection
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(
                        NexarvisViolet.copy(alpha = 0.20f),
                        NexarvisPrimaryBlue.copy(alpha = 0.06f),
                        Color.Transparent
                    ),
                    center = Offset(w * (0.50f + driftX * 0.5f), h * (0.94f - driftY * 0.5f)),
                    radius = baseRadius * 0.54f
                )
            )

            // 4. Subtle Receding 3D Perspective Floor Grid (gives unmistakable 3D spatial depth)
            val horizonY = h * 0.72f
            val vanishX = w * 0.5f + w * driftX * 0.35f
            val gridStroke = 0.85.dp.toPx()
            val horizontalLines = 6
            for (i in 1..horizontalLines) {
                val t = (i.toFloat() / horizontalLines.toFloat())
                val curvedT = t * t
                val y = horizonY + (h - horizonY) * curvedT
                drawLine(
                    brush = Brush.horizontalGradient(
                        listOf(
                            Color.Transparent,
                            NexarvisCyan.copy(alpha = 0.05f + 0.08f * curvedT),
                            NexarvisPrimaryBlue.copy(alpha = 0.06f + 0.08f * curvedT),
                            Color.Transparent
                        )
                    ),
                    start = Offset(0f, y),
                    end = Offset(w, y),
                    strokeWidth = gridStroke
                )
            }
            val verticalRays = 8
            for (i in -verticalRays / 2..verticalRays / 2) {
                val spreadBottomX = vanishX + i * (w * 0.24f)
                drawLine(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color.Transparent, NexarvisCyan.copy(alpha = 0.09f)),
                        startY = horizonY,
                        endY = h
                    ),
                    start = Offset(vanishX + i * (w * 0.03f), horizonY),
                    end = Offset(spreadBottomX, h),
                    strokeWidth = gridStroke
                )
            }
        }
        content()
    }
}
