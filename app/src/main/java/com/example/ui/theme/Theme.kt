package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

val QuantumShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

private val LightColorScheme = lightColorScheme(
    primary = SwissPrimaryBlue,
    onPrimary = Color.White,
    primaryContainer = SwissBlueWash,
    onPrimaryContainer = SwissPrimaryBlueDark,
    secondary = SwissSkyAccent,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE6F4FE),
    onSecondaryContainer = SwissDeepNavyTop,
    tertiary = SwissViolet,
    onTertiary = Color.White,
    tertiaryContainer = SwissVioletWash,
    onTertiaryContainer = Color(0xFF342899),
    background = SwissBackground,
    onBackground = SwissTextPrimary,
    surface = SwissSurface,
    onSurface = SwissTextPrimary,
    surfaceVariant = SwissSurfaceSubtle,
    onSurfaceVariant = SwissTextSecondary,
    surfaceContainer = SwissSurface,
    surfaceContainerHigh = SwissSurfaceSubtle,
    outline = SwissBorder,
    outlineVariant = Color(0xFFEDF1F7),
    error = SwissCoral,
    onError = Color.White
)

private val DarkColorScheme = darkColorScheme(
    primary = SwissPrimaryBlueLight,
    onPrimary = Color.White,
    primaryContainer = Color(0xFF1A2A5C),
    onPrimaryContainer = Color(0xFFDAE4FF),
    secondary = SwissSkyAccent,
    onSecondary = Color(0xFF041923),
    secondaryContainer = Color(0xFF0F2A3E),
    onSecondaryContainer = Color(0xFFD6F2FE),
    tertiary = SwissViolet,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFF262052),
    onTertiaryContainer = Color(0xFFECE9FF),
    background = QuantumBg,
    onBackground = DarkTextPrimary,
    surface = QuantumSurface,
    onSurface = DarkTextPrimary,
    surfaceVariant = QuantumSurfaceElevated,
    onSurfaceVariant = DarkTextSecondary,
    surfaceContainer = QuantumSurfaceHigh,
    outline = QuantumHairline,
    outlineVariant = Color(0xFF2E3A59),
    error = SwissCoral,
    onError = Color.White
)

@Composable
fun NexoraAiTheme(
    darkTheme: Boolean = false,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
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
    darkTheme: Boolean = false,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) = NexoraAiTheme(darkTheme, dynamicColor, content)
