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
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

private val NexoraClassicDarkScheme = darkColorScheme(
    primary = NexarvisPrimaryBlue,
    onPrimary = Color.White,
    primaryContainer = Color(0xFF1C3266),
    onPrimaryContainer = Color(0xFFDCE7FF),
    secondary = NexarvisCyan,
    onSecondary = Color(0xFF041C29),
    secondaryContainer = NexoraOceanContainer,
    onSecondaryContainer = NexoraOceanOnContainer,
    tertiary = NexarvisViolet,
    onTertiary = Color.White,
    tertiaryContainer = QuantumPurpleWash,
    onTertiaryContainer = Color(0xFFE2DDFF),
    background = NexarvisBg,
    onBackground = NexarvisWhiteText,
    surface = NexarvisSurface,
    onSurface = NexarvisWhiteText,
    surfaceVariant = NexarvisSurfaceElevated,
    onSurfaceVariant = NexarvisSecondaryText,
    surfaceContainerLowest = Color(0xFF0A1020),
    surfaceContainerLow = NexarvisSurface,
    surfaceContainer = NexarvisSurfaceElevated,
    surfaceContainerHigh = NexarvisSurfaceHigh,
    surfaceContainerHighest = Color(0xFF2B3D61),
    outline = NexoraStudioOutline,
    outlineVariant = NexarvisBorder,
    error = NexarvisError,
    onError = Color.White,
    errorContainer = SwissCoralWash,
    onErrorContainer = Color(0xFFFFD6DD)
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
        else -> NexoraClassicDarkScheme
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
