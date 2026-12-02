package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import com.example.ui.theme.SwissPrimaryBlue
import com.example.ui.theme.SwissSkyAccent

/**
 * Neo-Swiss Futurism Backdrop:
 * Clean #F7F8FC porcelain canvas with subtle translucent blue geometric ribbon accents
 * along the upper-right and lower-right corners.
 */
@Composable
fun NexoraBrandedBackground(
    modifier: Modifier = Modifier,
    showWatermark: Boolean = true,
    content: @Composable BoxScope.() -> Unit
) {
    val bg = MaterialTheme.colorScheme.background
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(bg)
    ) {
        if (showWatermark) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height

                // Soft upper-right blue wave ribbon
                val topWave = Path().apply {
                    moveTo(w * 0.62f, 0f)
                    cubicTo(w * 0.72f, h * 0.14f, w * 0.88f, h * 0.20f, w, h * 0.25f)
                    lineTo(w, 0f)
                    close()
                }
                drawPath(
                    path = topWave,
                    brush = Brush.linearGradient(
                        colors = listOf(
                            SwissSkyAccent.copy(alpha = 0.12f),
                            SwissPrimaryBlue.copy(alpha = 0.16f)
                        ),
                        start = Offset(w * 0.62f, 0f),
                        end = Offset(w, h * 0.25f)
                    )
                )

                // Delicate lower-right translucent wave
                val bottomWave = Path().apply {
                    moveTo(w * 0.45f, h)
                    cubicTo(w * 0.68f, h * 0.90f, w * 0.86f, h * 0.84f, w, h * 0.78f)
                    lineTo(w, h)
                    close()
                }
                drawPath(
                    path = bottomWave,
                    brush = Brush.linearGradient(
                        colors = listOf(
                            SwissPrimaryBlue.copy(alpha = 0.06f),
                            SwissSkyAccent.copy(alpha = 0.11f)
                        ),
                        start = Offset(w * 0.45f, h),
                        end = Offset(w, h * 0.78f)
                    )
                )
            }
        }

        content()
    }
}
