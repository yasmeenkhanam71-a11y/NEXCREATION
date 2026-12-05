package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.ui.theme.NexarvisBg
import com.example.ui.theme.NexarvisCyan
import com.example.ui.theme.NexarvisPrimaryBlue
import com.example.ui.theme.NexarvisViolet

@Composable
fun NexoraBrandedBackground(
    modifier: Modifier = Modifier,
    showWatermark: Boolean = false,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(NexarvisBg)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(
                        NexarvisPrimaryBlue.copy(alpha = 0.16f),
                        NexarvisPrimaryBlue.copy(alpha = 0.04f),
                        Color.Transparent
                    ),
                    center = Offset(w * 0.15f, h * 0.08f),
                    radius = w.coerceAtLeast(h) * 0.65f
                )
            )
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(
                        NexarvisCyan.copy(alpha = 0.10f),
                        Color.Transparent
                    ),
                    center = Offset(w * 0.92f, h * 0.32f),
                    radius = w.coerceAtLeast(h) * 0.50f
                )
            )
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(
                        NexarvisViolet.copy(alpha = 0.10f),
                        Color.Transparent
                    ),
                    center = Offset(w * 0.50f, h * 0.92f),
                    radius = w.coerceAtLeast(h) * 0.55f
                )
            )

            val step = 44.dp.toPx()
            val gridColor = Color(0xFF4778FF).copy(alpha = 0.045f)
            var x = 0f
            while (x < w) {
                drawLine(color = gridColor, start = Offset(x, 0f), end = Offset(x, h), strokeWidth = 1f)
                x += step
            }
            var y = 0f
            while (y < h) {
                drawLine(color = gridColor, start = Offset(0f, y), end = Offset(w, y), strokeWidth = 1f)
                y += step
            }
        }
        content()
    }
}
