package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Official 4-color Google G Icon rendered with precision vector paths in Jetpack Compose
 */
@Composable
fun GoogleGLogo(
    modifier: Modifier = Modifier,
    size: Dp = 22.dp
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val cx = w / 2f
        val cy = h / 2f
        val r = w * 0.45f

        // Blue (#4285F4), Green (#34A853), Yellow (#FBBC05), Red (#EA4335)
        val blue = Color(0xFF4285F4)
        val green = Color(0xFF34A853)
        val yellow = Color(0xFFFBBC05)
        val red = Color(0xFFEA4335)

        // Draw Blue (Horizontal bar and right arc)
        val bluePath = Path().apply {
            moveTo(cx, cy - r * 0.22f)
            lineTo(cx + r * 0.95f, cy - r * 0.22f)
            cubicTo(
                cx + r * 0.98f, cy + r * 0.2f,
                cx + r * 0.75f, cy + r * 0.75f,
                cx + r * 0.45f, cy + r * 0.92f
            )
            lineTo(cx, cy)
            lineTo(cx, cy + r * 0.22f)
            lineTo(cx + r * 0.5f, cy + r * 0.22f)
            lineTo(cx, cy - r * 0.22f)
            close()
        }
        drawPath(bluePath, blue, style = Fill)

        // Draw 4 color arcs
        // 1. Red (Top)
        val redPath = Path().apply {
            arcTo(
                rect = Rect(cx - r, cy - r, cx + r, cy + r),
                startAngleDegrees = 200f,
                sweepAngleDegrees = 110f,
                forceMoveTo = true
            )
            arcTo(
                rect = Rect(cx - r * 0.55f, cy - r * 0.55f, cx + r * 0.55f, cy + r * 0.55f),
                startAngleDegrees = 310f,
                sweepAngleDegrees = -110f,
                forceMoveTo = false
            )
            close()
        }
        drawPath(redPath, red, style = Fill)

        // 2. Yellow (Left-top to left-bottom)
        val yellowPath = Path().apply {
            arcTo(
                rect = Rect(cx - r, cy - r, cx + r, cy + r),
                startAngleDegrees = 140f,
                sweepAngleDegrees = 65f,
                forceMoveTo = true
            )
            arcTo(
                rect = Rect(cx - r * 0.55f, cy - r * 0.55f, cx + r * 0.55f, cy + r * 0.55f),
                startAngleDegrees = 205f,
                sweepAngleDegrees = -65f,
                forceMoveTo = false
            )
            close()
        }
        drawPath(yellowPath, yellow, style = Fill)

        // 3. Green (Bottom)
        val greenPath = Path().apply {
            arcTo(
                rect = Rect(cx - r, cy - r, cx + r, cy + r),
                startAngleDegrees = 40f,
                sweepAngleDegrees = 100f,
                forceMoveTo = true
            )
            arcTo(
                rect = Rect(cx - r * 0.55f, cy - r * 0.55f, cx + r * 0.55f, cy + r * 0.55f),
                startAngleDegrees = 140f,
                sweepAngleDegrees = -100f,
                forceMoveTo = false
            )
            close()
        }
        drawPath(greenPath, green, style = Fill)

        // 4. Blue right arc completion
        val blueRightPath = Path().apply {
            arcTo(
                rect = Rect(cx - r, cy - r, cx + r, cy + r),
                startAngleDegrees = 315f,
                sweepAngleDegrees = 85f,
                forceMoveTo = true
            )
            lineTo(cx, cy)
            lineTo(cx + r * 0.95f, cy)
            arcTo(
                rect = Rect(cx - r * 0.55f, cy - r * 0.55f, cx + r * 0.55f, cy + r * 0.55f),
                startAngleDegrees = 40f,
                sweepAngleDegrees = -85f,
                forceMoveTo = false
            )
            close()
        }
        drawPath(blueRightPath, blue, style = Fill)
    }
}

/**
 * Official Apple silhouette logo rendered with precision vector paths in Jetpack Compose
 */
@Composable
fun AppleLogo(
    modifier: Modifier = Modifier,
    size: Dp = 22.dp,
    tint: Color = Color.White
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height

        // Apple Leaf
        val leaf = Path().apply {
            moveTo(w * 0.52f, h * 0.23f)
            cubicTo(w * 0.53f, h * 0.13f, w * 0.62f, h * 0.04f, w * 0.72f, h * 0.03f)
            cubicTo(w * 0.73f, h * 0.13f, w * 0.64f, h * 0.22f, w * 0.52f, h * 0.23f)
            close()
        }
        drawPath(leaf, tint, style = Fill)

        // Apple Body with bite on the right
        val body = Path().apply {
            // Start at top center dip
            moveTo(w * 0.50f, h * 0.32f)
            // Left shoulder
            cubicTo(w * 0.44f, h * 0.32f, w * 0.37f, h * 0.28f, w * 0.29f, h * 0.28f)
            cubicTo(w * 0.16f, h * 0.28f, w * 0.04f, h * 0.40f, w * 0.04f, h * 0.60f)
            // Left flank to bottom
            cubicTo(w * 0.04f, h * 0.75f, w * 0.12f, h * 0.91f, w * 0.20f, h * 0.98f)
            cubicTo(w * 0.26f, h * 1.03f, w * 0.33f, h * 1.03f, w * 0.40f, h * 0.98f)
            // Bottom indentation
            cubicTo(w * 0.46f, h * 0.94f, w * 0.53f, h * 0.94f, w * 0.59f, h * 0.98f)
            cubicTo(w * 0.66f, h * 1.03f, w * 0.73f, h * 1.03f, w * 0.79f, h * 0.98f)
            cubicTo(w * 0.86f, h * 0.91f, w * 0.93f, h * 0.78f, w * 0.96f, h * 0.70f)
            // Apple bite on the right
            cubicTo(w * 0.84f, h * 0.66f, w * 0.78f, h * 0.55f, w * 0.78f, h * 0.45f)
            cubicTo(w * 0.78f, h * 0.36f, w * 0.84f, h * 0.28f, w * 0.93f, h * 0.23f)
            // Right shoulder back to top center
            cubicTo(w * 0.87f, h * 0.19f, w * 0.78f, h * 0.28f, w * 0.70f, h * 0.28f)
            cubicTo(w * 0.62f, h * 0.28f, w * 0.56f, h * 0.32f, w * 0.50f, h * 0.32f)
            close()
        }
        drawPath(body, tint, style = Fill)
    }
}

