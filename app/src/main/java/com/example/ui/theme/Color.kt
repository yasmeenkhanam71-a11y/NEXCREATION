package com.example.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// =========================================================================
// NEXORA AI — Classic Futuristic Dark Command-Centre Color System
// Restored signature dark obsidian navy, electric blue, cyan & violet palette
//
// Background: #080D19 | Main Surface: #111A2B | Secondary Surface: #19243A
// Elevated High: #22314F | Border: #253554 | Bright Border: #364D78
// Primary Blue: #4778FF | Cyan Accent: #28C5F5 | Violet Accent: #7565FF
// Main Text: #F5F7FF | Secondary Text: #929DB4 | Muted Text: #667594
// Success: #00D6A0 | Warning: #FFB547 | Error: #FF647C
// =========================================================================

// Core Classic NEXORA Dark Command-Centre Palette
val NexoraStudioSurface = Color(0xFF080D19)
val NexoraStudioSurfaceLowest = Color(0xFF111A2B)
val NexoraStudioSurfaceLow = Color(0xFF142036)
val NexoraStudioSurfaceContainer = Color(0xFF19243A)
val NexoraStudioSurfaceHigh = Color(0xFF22314F)
val NexoraStudioBorder = Color(0xFF253554)
val NexoraStudioOutline = Color(0xFF3A4F7A)

// Primary Electric Blue (Mapped to preserved token names so every section adopts old colour)
val NexoraBurgundy = Color(0xFF4778FF)
val NexoraBurgundyContainer = Color(0xFF7565FF)
val NexoraBurgundyTint = Color(0xFF18294D)

// Cyan Accent
val NexoraOceanBlue = Color(0xFF28C5F5)
val NexoraOceanContainer = Color(0xFF102A40)
val NexoraOceanOnContainer = Color(0xFF8BE4FF)

// Emerald Success
val NexoraEmerald = Color(0xFF00D6A0)
val NexoraEmeraldContainer = Color(0xFF0E2F2C)
val NexoraEmeraldOnContainer = Color(0xFF69F2CC)

// Crisp Ice-White & Cool Slate Typography
val NexoraInk = Color(0xFFF5F7FF)
val NexoraInkSecondary = Color(0xFF929DB4)
val NexoraInkMuted = Color(0xFF667594)

val NexoraEditorialSuccess = Color(0xFF00D6A0)
val NexoraEditorialWarning = Color(0xFFFFB547)
val NexoraEditorialError = Color(0xFFFF647C)
val NexoraEditorialAccent = Color(0xFF28C5F5)

// Core Nexora Dark Surface Tokens
val NexoraDarkSurface = Color(0xFF080D19)
val NexoraDarkSurfaceContainer = Color(0xFF111A2B)
val NexoraDarkSurfaceHigh = Color(0xFF19243A)
val NexoraDarkPrimary = Color(0xFF4778FF)
val NexoraDarkOnPrimary = Color(0xFFFFFFFF)
val NexoraDarkSecondary = Color(0xFF28C5F5)
val NexoraDarkTertiary = Color(0xFF7565FF)
val NexoraDarkInk = Color(0xFFF5F7FF)
val NexoraDarkInkSecondary = Color(0xFF929DB4)
val NexoraDarkBorder = Color(0xFF253554)

// Hero / Voice Studio Dark Surfaces (Preserving all sections with restored dark palette)
val AuralisBg = Color(0xFF080D19)
val AuralisPanel = Color(0xFF111A2B)
val AuralisCard = Color(0xFF162136)
val AuralisBorder = Color(0xFF263859)
val AuralisInk = Color(0xFFF5F7FF)
val AuralisMuted = Color(0xFF929DB4)

// Luminous Aurora Gradient Orbs (Electric Blue, Cyan, Violet, Emerald glow on dark navy)
val AuralisOrbRose = Color(0xFF4778FF)
val AuralisOrbPeach = Color(0xFF28C5F5)
val AuralisOrbIndigo = Color(0xFF4F5BFF)
val AuralisOrbPurple = Color(0xFF7565FF)
val AuralisOrbEmerald = Color(0xFF00D6A0)
val AuralisOrbTeal = Color(0xFF14B8A6)
val AuralisOrbSky = Color(0xFF28C5F5)
val AuralisOrbBlue = Color(0xFF4778FF)

// =========================================================================
// Unified App-Wide Semantic Aliases (Restored Old Futuristic Dark System)
// =========================================================================
val NexarvisBg = Color(0xFF080D19)
val NexarvisSurface = Color(0xFF111A2B)
val NexarvisSurfaceElevated = Color(0xFF19243A)
val NexarvisSurfaceHigh = Color(0xFF22314F)
val NexarvisPrimaryBlue = Color(0xFF4778FF)
val NexarvisPrimaryBlueLight = Color(0xFF6B94FF)
val NexarvisPrimaryBlueDark = Color(0xFF2B55D9)
val NexarvisCyan = Color(0xFF28C5F5)
val NexarvisViolet = Color(0xFF7565FF)
val NexarvisWhiteText = Color(0xFFF5F7FF)
val NexarvisSecondaryText = Color(0xFF929DB4)
val NexarvisMutedText = Color(0xFF667594)
val NexarvisBorder = Color(0xFF253554)
val NexarvisBorderBright = Color(0xFF3A5282)
val NexarvisSuccess = Color(0xFF00D6A0)
val NexarvisWarning = Color(0xFFFFB547)
val NexarvisError = Color(0xFFFF647C)

// Futuristic 3D Sculpted Surface & Specular Bevel Brushes
val Nexarvis3DPrimaryGradient: Brush = Brush.linearGradient(
    colors = listOf(Color(0xFF5A8BFF), Color(0xFF4778FF), Color(0xFF28C5F5))
)
val Nexarvis3DVioletBlueGradient: Brush = Brush.linearGradient(
    colors = listOf(Color(0xFF5A8BFF), Color(0xFF7565FF), Color(0xFF28C5F5))
)
val Nexarvis3DCardSurfaceGradient: Brush = Brush.verticalGradient(
    colors = listOf(Color(0xFF1D2C4A), Color(0xFF131E33), Color(0xFF0D1526))
)
val Nexarvis3DElevatedSurfaceGradient: Brush = Brush.verticalGradient(
    colors = listOf(Color(0xFF25375C), Color(0xFF17243D), Color(0xFF10192C))
)
val Nexarvis3DBevelBorderGradient: Brush = Brush.linearGradient(
    colors = listOf(
        Color.White.copy(alpha = 0.34f),
        Color(0xFF28C5F5).copy(alpha = 0.55f),
        Color(0xFF4778FF).copy(alpha = 0.45f),
        Color(0xFF7565FF).copy(alpha = 0.38f),
        Color(0xFF1A2844)
    )
)
val Nexarvis3DWhiteGlowHighlight: Brush = Brush.verticalGradient(
    colors = listOf(
        Color.White.copy(alpha = 0.22f),
        Color(0xFF28C5F5).copy(alpha = 0.06f),
        Color.Transparent
    )
)

// Unified Surface Tokens (Mapped cleanly to Dark Navy)
val SwissBackground = Color(0xFF080D19)
val SwissSurface = Color(0xFF111A2B)
val SwissSurfaceSubtle = Color(0xFF19243A)
val SwissBlueWash = Color(0xFF14274A)
val SwissBlueWashBorder = Color(0xFF385EAB)

val SwissPrimaryBlue = Color(0xFF4778FF)
val SwissPrimaryBlueLight = Color(0xFF6B94FF)
val SwissPrimaryBlueDark = Color(0xFF2B55D9)
val SwissSkyAccent = Color(0xFF28C5F5)

val SwissDeepNavyTop = Color(0xFF111A2B)
val SwissDeepNavyMid = Color(0xFF0D1424)
val SwissDeepNavyBottom = Color(0xFF080D19)

val SwissTextPrimary = Color(0xFFF5F7FF)
val SwissTextSecondary = Color(0xFF929DB4)
val SwissTextMuted = Color(0xFF667594)
val SwissBorder = Color(0xFF253554)
val SwissBorderStrong = Color(0xFF3A5282)

// Functional Status Accents & Dark Luminous Tinted Washes
val SwissEmerald = Color(0xFF00D6A0)
val SwissEmeraldWash = Color(0xFF0E2F2C)
val SwissCoral = Color(0xFFFF647C)
val SwissCoralWash = Color(0xFF3A1826)
val SwissAmber = Color(0xFFFFB547)
val SwissAmberWash = Color(0xFF362814)
val SwissViolet = Color(0xFF7565FF)
val SwissVioletWash = Color(0xFF221E4A)

val SwissPrimaryButtonGradient: Brush = Nexarvis3DPrimaryGradient
val SwissCreditsBannerGradient: Brush = Nexarvis3DElevatedSurfaceGradient
val SwissDeepCardGradient: Brush = Nexarvis3DCardSurfaceGradient
val SwissDeepCardBackGradient: Brush = Brush.verticalGradient(
    colors = listOf(Color(0xFF19243A), Color(0xFF111A2B))
)

// Preserved Semantic Aliases
val QuantumPurple = Color(0xFF7565FF)
val QuantumPurpleLight = Color(0xFF988BFF)
val QuantumPurpleDark = Color(0xFF5243D9)
val QuantumPurpleWash = Color(0xFF221E4A)
val QuantumPurpleSubtle = Color(0xFF171A33)

val QuantumCyan = Color(0xFF28C5F5)
val QuantumCyanLight = Color(0xFF66DCFF)
val QuantumCyanDark = Color(0xFF0D96C2)
val QuantumCyanWash = Color(0xFF102A40)

val QuantumViolet = Color(0xFF7565FF)
val QuantumEmerald = Color(0xFF00D6A0)
val QuantumRose = Color(0xFFFF647C)
val QuantumAmber = Color(0xFFFFB547)

val QuantumBg = Color(0xFF080D19)
val QuantumSurface = Color(0xFF111A2B)
val QuantumSurfaceElevated = Color(0xFF19243A)
val QuantumSurfaceHigh = Color(0xFF22314F)
val QuantumHairline = Color(0xFF253554)
val QuantumHairlineFocus = Color(0xFF4778FF)

val FuturisticGoldPrimary = Color(0xFF4778FF)
val FuturisticGoldLight = Color(0xFF28C5F5)
val FuturisticGoldDark = Color(0xFF2B55D9)
val FuturisticGoldMetallic = Color(0xFFF5F7FF)
val FuturisticGoldMuted = Color(0xFF929DB4)

val FuturisticGoldSecondary = Color(0xFF28C5F5)
val FuturisticGoldSecondaryLight = Color(0xFF66DCFF)
val FuturisticGoldSecondaryDark = Color(0xFF0D96C2)

val FuturisticCyanAccent = Color(0xFF28C5F5)
val FuturisticPurpleAccent = Color(0xFF7565FF)
val FuturisticEmerald = Color(0xFF00D6A0)
val FuturisticRose = Color(0xFFFF647C)

val PrimaryIndigo = Color(0xFF4778FF)
val PrimaryIndigoDark = Color(0xFF2B55D9)
val PrimaryIndigoLight = Color(0xFF6B94FF)
val SecondaryCyan = Color(0xFF28C5F5)
val SecondaryCyanLight = Color(0xFF66DCFF)
val SecondaryCyanDark = Color(0xFF0D96C2)
val AccentViolet = Color(0xFF7565FF)
val AccentVioletLight = Color(0xFF988BFF)
val AccentEmerald = Color(0xFF00D6A0)
val AccentRose = Color(0xFFFF647C)
val AccentAmber = Color(0xFFFFB547)

val DarkBackground = Color(0xFF080D19)
val DarkSurface = Color(0xFF111A2B)
val DarkSurfaceVariant = Color(0xFF19243A)
val DarkSurfaceElevated = Color(0xFF22314F)
val DarkBorder = Color(0xFF253554)
val DarkBorderGlow = Color(0xFF4778FF)
val DarkTextPrimary = Color(0xFFF5F7FF)
val DarkTextSecondary = Color(0xFF929DB4)
val DarkTextMuted = Color(0xFF667594)

val LightBackground = Color(0xFF080D19)
val LightSurface = Color(0xFF111A2B)
val LightSurfaceVariant = Color(0xFF19243A)
val LightSurfaceElevated = Color(0xFF22314F)
val LightBorder = Color(0xFF253554)
val LightTextPrimary = Color(0xFFF5F7FF)
val LightTextSecondary = Color(0xFF929DB4)
val LightTextMuted = Color(0xFF667594)

val DarkUserBubble = Color(0xFF1A2947)
val DarkAiBubble = Color(0xFF111A2B)
val LightUserBubble = Color(0xFF1A2947)
val LightAiBubble = Color(0xFF111A2B)

val QuantumPurpleSurfaceGradient: Brush = Nexarvis3DCardSurfaceGradient
val QuantumSubtleGlowGradient: Brush = Nexarvis3DElevatedSurfaceGradient
val QuantumBorderGradient: Brush = Nexarvis3DBevelBorderGradient

val GoldLinearGradient: Brush = Nexarvis3DPrimaryGradient
val GoldCyanLinearGradient: Brush = Nexarvis3DPrimaryGradient
val NexoraCyberGradient: Brush = Brush.linearGradient(
    colors = listOf(Color(0xFF4778FF), Color(0xFF28C5F5), Color(0xFF7565FF))
)
