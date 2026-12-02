package com.example.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// =========================================================================
// NEXORA — Neo-Swiss Futurism Design System
// Clean white surfaces (#FFFFFF), cool porcelain canvas (#F7F8FC),
// precision royal blue accents (#315BDB), deep navy ink (#141B2D),
// and restrained semantic highlights.
// =========================================================================

// Core Neo-Swiss Futurism Palette
val SwissBackground = Color(0xFFF7F8FC)
val SwissSurface = Color(0xFFFFFFFF)
val SwissSurfaceSubtle = Color(0xFFF0F4FA)
val SwissBlueWash = Color(0xFFEEF4FF)
val SwissBlueWashBorder = Color(0xFFD6E4FF)

val SwissPrimaryBlue = Color(0xFF315BDB)
val SwissPrimaryBlueLight = Color(0xFF4C76F7)
val SwissPrimaryBlueDark = Color(0xFF1E3FA8)
val SwissSkyAccent = Color(0xFF28A9F5)

val SwissDeepNavyTop = Color(0xFF0E2C7B)
val SwissDeepNavyMid = Color(0xFF1446B5)
val SwissDeepNavyBottom = Color(0xFF071333)

val SwissTextPrimary = Color(0xFF141B2D)
val SwissTextSecondary = Color(0xFF59647A)
val SwissTextMuted = Color(0xFF8B95AA)
val SwissBorder = Color(0xFFE3E8F2)
val SwissBorderStrong = Color(0xFFCBD5E8)

// Semantic Accents (Bottom Palette Strip)
val SwissEmerald = Color(0xFF12B886)
val SwissEmeraldWash = Color(0xFFE6F8F2)
val SwissCoral = Color(0xFFF03E5A)
val SwissCoralWash = Color(0xFFFFECEF)
val SwissAmber = Color(0xFFF59F00)
val SwissAmberWash = Color(0xFFFFF6E5)
val SwissViolet = Color(0xFF6C5CE7)
val SwissVioletWash = Color(0xFFF1EFFF)

// Neo-Swiss Gradients
val SwissPrimaryButtonGradient = Brush.horizontalGradient(
    listOf(Color(0xFF2962FF), Color(0xFF315BDB), Color(0xFF2347C5))
)

val SwissCreditsBannerGradient = Brush.horizontalGradient(
    listOf(Color(0xFFEAF1FF), Color(0xFFF3F7FF))
)

val SwissDeepCardGradient = Brush.linearGradient(
    listOf(Color(0xFF1348B8), Color(0xFF0B256B), Color(0xFF061233))
)

val SwissDeepCardBackGradient = Brush.linearGradient(
    listOf(Color(0xFF0D337A), Color(0xFF0A2457), Color(0xFF071636))
)

// =========================================================================
// Preserved Semantic Aliases (Seamless Compatibility Across Existing Screens)
// =========================================================================
val QuantumPurple = SwissPrimaryBlue
val QuantumPurpleLight = SwissPrimaryBlueLight
val QuantumPurpleDark = SwissPrimaryBlueDark
val QuantumPurpleWash = SwissBlueWash
val QuantumPurpleSubtle = SwissBlueWash

val QuantumCyan = SwissSkyAccent
val QuantumCyanLight = Color(0xFF63C5FA)
val QuantumCyanDark = SwissPrimaryBlueDark
val QuantumCyanWash = Color(0xFFE8F6FE)

val QuantumViolet = SwissViolet
val QuantumEmerald = SwissEmerald
val QuantumRose = SwissCoral
val QuantumAmber = SwissAmber

// Dark fallback tokens (when user explicitly enables dark theme in Profile)
val QuantumBg = Color(0xFF090D18)
val QuantumSurface = Color(0xFF111827)
val QuantumSurfaceElevated = Color(0xFF192236)
val QuantumSurfaceHigh = Color(0xFF222D45)
val QuantumHairline = Color(0xFF27334F)
val QuantumHairlineFocus = SwissPrimaryBlueLight

val FuturisticGoldPrimary = SwissPrimaryBlue
val FuturisticGoldLight = SwissPrimaryBlueLight
val FuturisticGoldDark = SwissPrimaryBlueDark
val FuturisticGoldMetallic = SwissSkyAccent
val FuturisticGoldMuted = SwissPrimaryBlueDark

val FuturisticGoldSecondary = SwissSkyAccent
val FuturisticGoldSecondaryLight = Color(0xFF63C5FA)
val FuturisticGoldSecondaryDark = SwissPrimaryBlueDark

val FuturisticCyanAccent = SwissSkyAccent
val FuturisticPurpleAccent = SwissViolet
val FuturisticEmerald = SwissEmerald
val FuturisticRose = SwissCoral

val PrimaryIndigo = SwissPrimaryBlue
val PrimaryIndigoDark = SwissPrimaryBlueDark
val PrimaryIndigoLight = SwissPrimaryBlueLight
val SecondaryCyan = SwissSkyAccent
val SecondaryCyanLight = Color(0xFF63C5FA)
val SecondaryCyanDark = SwissPrimaryBlueDark
val AccentViolet = SwissViolet
val AccentVioletLight = Color(0xFF9C90F5)
val AccentEmerald = SwissEmerald
val AccentRose = SwissCoral
val AccentAmber = SwissAmber

val DarkBackground = QuantumBg
val DarkSurface = QuantumSurface
val DarkSurfaceVariant = QuantumSurfaceElevated
val DarkSurfaceElevated = QuantumSurfaceHigh
val DarkBorder = QuantumHairline
val DarkBorderGlow = SwissPrimaryBlue
val DarkTextPrimary = Color(0xFFF4F6FB)
val DarkTextSecondary = Color(0xFF9AA3BC)
val DarkTextMuted = Color(0xFF69728C)

val LightBackground = SwissBackground
val LightSurface = SwissSurface
val LightSurfaceVariant = SwissSurfaceSubtle
val LightSurfaceElevated = SwissBlueWash
val LightBorder = SwissBorder
val LightTextPrimary = SwissTextPrimary
val LightTextSecondary = SwissTextSecondary
val LightTextMuted = SwissTextMuted

val DarkUserBubble = Color(0xFF1D3478)
val DarkAiBubble = Color(0xFF131B2E)
val LightUserBubble = SwissBlueWash
val LightAiBubble = SwissSurface

val QuantumPurpleSurfaceGradient = Brush.verticalGradient(
    listOf(SwissSurface, SwissBackground)
)

val QuantumSubtleGlowGradient = Brush.linearGradient(
    listOf(SwissPrimaryBlue.copy(alpha = 0.10f), SwissSkyAccent.copy(alpha = 0.06f))
)

val QuantumBorderGradient = Brush.linearGradient(
    listOf(SwissPrimaryBlue.copy(alpha = 0.35f), SwissSkyAccent.copy(alpha = 0.28f))
)

val GoldLinearGradient = SwissPrimaryButtonGradient
val GoldCyanLinearGradient = SwissPrimaryButtonGradient
val NexoraCyberGradient = Brush.linearGradient(
    listOf(SwissPrimaryBlue, SwissPrimaryBlueLight, SwissSkyAccent)
)
