package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.FuturisticCyanAccent
import com.example.ui.theme.FuturisticGoldDark
import com.example.ui.theme.FuturisticGoldLight
import com.example.ui.theme.FuturisticGoldPrimary
import com.example.ui.theme.FuturisticPurpleAccent

/**
 * High-definition Canvas rendering of the NEXORA AI Logo as provided in the design asset:
 * - Glowing circular speech-bubble ring with corner tail
 * - Futuristic ribbon 3D 'N' with cyan-blue to purple gradient
 * - Digital cyber pixel particle matrix emitting from top right
 * - Radiant Gold & Cyber ambient lighting
 */
@Composable
fun NexoraLogoBadge(
    modifier: Modifier = Modifier,
    size: Dp = 100.dp,
    showGlow: Boolean = true
) {
    val infiniteTransition = rememberInfiniteTransition(label = "nexora_pulse")
    val glowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.35f,
        targetValue = 0.85f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow_alpha"
    )

    Box(
        modifier = modifier
            .size(size)
            .testTag("nexora_logo_badge"),
        contentAlignment = Alignment.Center
    ) {
        // Ambient Gold & Cyber Glow
        if (showGlow) {
            Box(
                modifier = Modifier
                    .size(size * 0.9f)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            listOf(
                                FuturisticGoldPrimary.copy(alpha = glowAlpha * 0.45f),
                                FuturisticCyanAccent.copy(alpha = glowAlpha * 0.3f),
                                Color.Transparent
                            )
                        )
                    )
            )
        }

        // Exact Logo Vector Rendering
        Canvas(modifier = Modifier.size(size)) {
            val w = this.size.width
            val h = this.size.height

            val cx = w * 0.48f
            val cy = h * 0.50f
            val radius = w * 0.36f

            // 1. Draw Circular Speech Bubble Ring
            val ringBrush = Brush.sweepGradient(
                colors = listOf(
                    Color(0xFF38BDF8),
                    Color(0xFF818CF8),
                    Color(0xFFA855F7),
                    Color(0xFFFFD700),
                    Color(0xFF38BDF8)
                ),
                center = Offset(cx, cy)
            )

            val bubblePath = Path().apply {
                // Speech bubble circle with tail at bottom-left
                arcTo(
                    rect = androidx.compose.ui.geometry.Rect(
                        cx - radius,
                        cy - radius,
                        cx + radius,
                        cy + radius
                    ),
                    startAngleDegrees = 135f,
                    sweepAngleDegrees = 330f,
                    forceMoveTo = false
                )
                // Speech bubble tail
                lineTo(cx - radius * 0.85f, cy + radius * 1.15f)
                lineTo(cx - radius * 0.45f, cy + radius * 0.88f)
                close()
            }

            drawPath(
                path = bubblePath,
                brush = ringBrush,
                style = Stroke(
                    width = w * 0.038f,
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round
                )
            )

            // 2. Top-Right Cyber Matrix Pixels
            val pixelSize = w * 0.048f
            val pixelSpacing = w * 0.015f
            val pxOriginX = cx + radius * 0.65f
            val pxOriginY = cy - radius * 0.95f

            val pixelColors = listOf(
                Color(0xFF38BDF8), Color(0xFF00E5FF), Color(0xFF818CF8),
                Color(0xFFA855F7), Color(0xFFC084FC), Color(0xFFFFD700)
            )

            val matrixOffsets = listOf(
                Offset(0f, 0f),
                Offset(pixelSize + pixelSpacing, -pixelSize * 0.5f),
                Offset(0f, pixelSize + pixelSpacing),
                Offset(pixelSize + pixelSpacing, pixelSize * 0.5f + pixelSpacing),
                Offset((pixelSize + pixelSpacing) * 2f, pixelSize * 0.3f),
                Offset((pixelSize + pixelSpacing) * 2f, -pixelSize * 0.7f),
                Offset(pixelSize + pixelSpacing, (pixelSize + pixelSpacing) * 2f)
            )

            matrixOffsets.forEachIndexed { idx, offset ->
                val col = pixelColors[idx % pixelColors.size]
                drawRoundRect(
                    color = col,
                    topLeft = Offset(pxOriginX + offset.x, pxOriginY + offset.y),
                    size = Size(pixelSize, pixelSize),
                    cornerRadius = CornerRadius(w * 0.008f, w * 0.008f)
                )
            }

            // 3. Central 3D Ribbon 'N'
            // Left Ribbon Column
            val leftColBrush = Brush.verticalGradient(
                colors = listOf(
                    Color(0xFF38BDF8),
                    Color(0xFF6366F1),
                    Color(0xFFA855F7)
                ),
                startY = cy - radius * 0.65f,
                endY = cy + radius * 0.65f
            )

            val nLeftCol = Path().apply {
                moveTo(cx - radius * 0.52f, cy - radius * 0.35f)
                cubicTo(
                    cx - radius * 0.52f, cy - radius * 0.65f,
                    cx - radius * 0.32f, cy - radius * 0.65f,
                    cx - radius * 0.18f, cy - radius * 0.40f
                )
                lineTo(cx - radius * 0.18f, cy + radius * 0.60f)
                cubicTo(
                    cx - radius * 0.18f, cy + radius * 0.68f,
                    cx - radius * 0.35f, cy + radius * 0.68f,
                    cx - radius * 0.52f, cy + radius * 0.60f
                )
                close()
            }
            drawPath(path = nLeftCol, brush = leftColBrush, style = Fill)

            // Main Diagonal Ribbon of N with Gradient
            val diagBrush = Brush.linearGradient(
                colors = listOf(
                    Color(0xFF00E5FF),
                    Color(0xFF3B82F6),
                    Color(0xFF8B5CF6),
                    Color(0xFFEC4899),
                    Color(0xFFFFD700)
                ),
                start = Offset(cx - radius * 0.35f, cy - radius * 0.65f),
                end = Offset(cx + radius * 0.55f, cy + radius * 0.65f)
            )

            val nDiag = Path().apply {
                moveTo(cx - radius * 0.28f, cy - radius * 0.58f)
                cubicTo(
                    cx - radius * 0.15f, cy - radius * 0.68f,
                    cx + radius * 0.05f, cy - radius * 0.45f,
                    cx + radius * 0.15f, cy - radius * 0.25f
                )
                lineTo(cx + radius * 0.52f, cy + radius * 0.45f)
                lineTo(cx + radius * 0.52f, cy + radius * 0.65f)
                cubicTo(
                    cx + radius * 0.52f, cy + radius * 0.72f,
                    cx + radius * 0.35f, cy + radius * 0.72f,
                    cx + radius * 0.22f, cy + radius * 0.55f
                )
                lineTo(cx - radius * 0.32f, cy - radius * 0.38f)
                close()
            }
            drawPath(path = nDiag, brush = diagBrush, style = Fill)

            // Right Column of N
            val rightColBrush = Brush.verticalGradient(
                colors = listOf(
                    Color(0xFF38BDF8),
                    Color(0xFF60A5FA),
                    Color(0xFF818CF8)
                ),
                startY = cy - radius * 0.65f,
                endY = cy + radius * 0.65f
            )

            val nRightCol = Path().apply {
                moveTo(cx + radius * 0.28f, cy - radius * 0.30f)
                lineTo(cx + radius * 0.28f, cy - radius * 0.50f)
                cubicTo(
                    cx + radius * 0.28f, cy - radius * 0.65f,
                    cx + radius * 0.45f, cy - radius * 0.65f,
                    cx + radius * 0.55f, cy - radius * 0.48f
                )
                lineTo(cx + radius * 0.55f, cy + radius * 0.55f)
                cubicTo(
                    cx + radius * 0.55f, cy + radius * 0.68f,
                    cx + radius * 0.38f, cy + radius * 0.68f,
                    cx + radius * 0.28f, cy + radius * 0.52f
                )
                close()
            }
            drawPath(path = nRightCol, brush = rightColBrush, style = Fill)
        }
    }
}

/**
 * Complete NEXORA AI Brand Hero component with logo, futuristic typography, and tagline
 */
@Composable
fun NexoraLogoHeader(
    modifier: Modifier = Modifier,
    badgeSize: Dp = 105.dp,
    showTagline: Boolean = true
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("nexora_logo_header"),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Logo Badge
        NexoraLogoBadge(size = badgeSize)

        Spacer(modifier = Modifier.height(14.dp))

        // Brand Title "N E X O R A"
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Text(
                text = "NEXORA",
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontWeight = FontWeight.Black,
                    letterSpacing = 4.5.sp,
                    fontSize = 28.sp
                ),
                color = FuturisticGoldPrimary
            )
            Spacer(modifier = Modifier.width(6.dp))
            Surface(
                shape = RoundedCornerShape(6.dp),
                color = FuturisticGoldDark
            ) {
                Text(
                    text = "AI",
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.sp,
                        color = Color.Black
                    )
                )
            }
        }

        if (showTagline) {
            Spacer(modifier = Modifier.height(8.dp))

            // Glowing gold accent line with center node
            Box(
                modifier = Modifier
                    .width(220.dp)
                    .height(2.dp)
                    .background(
                        Brush.horizontalGradient(
                            listOf(
                                Color.Transparent,
                                FuturisticGoldPrimary.copy(alpha = 0.8f),
                                Color(0xFF38BDF8),
                                FuturisticGoldPrimary.copy(alpha = 0.8f),
                                Color.Transparent
                            )
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(FuturisticGoldPrimary)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "AI CHATBOT  •  SMART ASSISTANT  •  LIMITLESS POSSIBILITIES",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 8.5.sp,
                    letterSpacing = 1.2.sp
                ),
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.85f),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(6.dp))

            Surface(
                shape = RoundedCornerShape(20.dp),
                color = FuturisticGoldPrimary.copy(alpha = 0.15f),
                border = androidx.compose.foundation.BorderStroke(1.dp, FuturisticGoldPrimary.copy(alpha = 0.5f))
            ) {
                Text(
                    text = "NEXORA AI BY S.K AI TECH",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 9.sp,
                        letterSpacing = 1.3.sp,
                        color = FuturisticGoldLight
                    ),
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                )
            }
        }
    }
}
