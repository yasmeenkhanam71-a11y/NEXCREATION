package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

val QuantumShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

private val NexarvisCommandDarkScheme = darkColorScheme(
    primary = NexarvisPrimaryBlue,
    onPrimary = Color.White,
    primaryContainer = NexarvisSurfaceElevated,
    onPrimaryContainer = NexarvisWhiteText,
    secondary = NexarvisCyan,
    onSecondary = NexarvisBg,
    secondaryContainer = Color(0xFF122742),
    onSecondaryContainer = NexarvisWhiteText,
    tertiary = NexarvisViolet,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFF1F1B44),
    onTertiaryContainer = NexarvisWhiteText,
    background = NexarvisBg,
    onBackground = NexarvisWhiteText,
    surface = NexarvisSurface,
    onSurface = NexarvisWhiteText,
    surfaceVariant = NexarvisSurfaceElevated,
    onSurfaceVariant = NexarvisSecondaryText,
    surfaceContainer = NexarvisSurface,
    surfaceContainerHigh = NexarvisSurfaceElevated,
    surfaceContainerHighest = NexarvisSurfaceHigh,
    outline = NexarvisBorder,
    outlineVariant = NexarvisBorderBright,
    error = NexarvisError,
    onError = Color.White
)

@Composable
fun NexoraAiTheme(
    darkTheme: Boolean = true,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        else -> NexarvisCommandDarkScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = QuantumShapes,
        content = content
    )
}

@Composable
fun VisionAiTheme(
    darkTheme: Boolean = true,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) = NexoraAiTheme(darkTheme, dynamicColor, content)
