package com.example.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// =========================================================================
// NEXARVIS / NEXORA — Dark Blue & White Futuristic 3D Command-Centre Theme
// Background: #080D19 | Surface: #111A2B | Elevated: #19243A
// Primary Blue: #4778FF | Cyan: #28C5F5 | Violet: #7565FF
// Text Primary: #F5F7FF | Text Secondary: #929DB4
// Success: #00D6A0 | Warning: #FFB547 | Error: #FF647C
// =========================================================================

val NexarvisBg = Color(0xFF080D19)
val NexarvisSurface = Color(0xFF111A2B)
val NexarvisSurfaceElevated = Color(0xFF19243A)
val NexarvisSurfaceHigh = Color(0xFF21304D)
val NexarvisPrimaryBlue = Color(0xFF4778FF)
val NexarvisPrimaryBlueLight = Color(0xFF6B94FF)
val NexarvisPrimaryBlueDark = Color(0xFF254EDB)
val NexarvisCyan = Color(0xFF28C5F5)
val NexarvisViolet = Color(0xFF7565FF)
val NexarvisWhiteText = Color(0xFFF5F7FF)
val NexarvisSecondaryText = Color(0xFF929DB4)
val NexarvisMutedText = Color(0xFF647493)
val NexarvisBorder = Color(0xFF243454)
val NexarvisBorderBright = Color(0xFF3E5B94)
val NexarvisSuccess = Color(0xFF00D6A0)
val NexarvisWarning = Color(0xFFFFB547)
val NexarvisError = Color(0xFFFF647C)

// 3D Metallic Bevel & Glass Highlight Brushes
val Nexarvis3DPrimaryGradient: Brush = Brush.linearGradient(
    colors = listOf(NexarvisPrimaryBlue, NexarvisCyan)
)
val Nexarvis3DVioletBlueGradient: Brush = Brush.linearGradient(
    colors = listOf(NexarvisPrimaryBlue, NexarvisViolet)
)
val Nexarvis3DCardSurfaceGradient: Brush = Brush.verticalGradient(
    colors = listOf(Color(0xFF1A2742), Color(0xFF111A2B), Color(0xFF0C1424))
)
val Nexarvis3DElevatedSurfaceGradient: Brush = Brush.verticalGradient(
    colors = listOf(Color(0xFF233456), Color(0xFF19243A), Color(0xFF121C30))
)
val Nexarvis3DBevelBorderGradient: Brush = Brush.linearGradient(
    colors = listOf(
        Color(0xFF6CA4FF).copy(alpha = 0.65f),
        Color(0xFF28C5F5).copy(alpha = 0.45f),
        Color(0xFF7565FF).copy(alpha = 0.40f),
        Color(0xFF243454).copy(alpha = 0.85f)
    )
)
val Nexarvis3DWhiteGlowHighlight: Brush = Brush.verticalGradient(
    colors = listOf(
        Color.White.copy(alpha = 0.14f),
        Color.White.copy(alpha = 0.02f),
        Color.Transparent
    )
)

// Unified App-Wide Tokens (Dark Blue & Crisp White Across All Screens)
val SwissBackground = NexarvisBg
val SwissSurface = NexarvisSurface
val SwissSurfaceSubtle = NexarvisSurfaceElevated
val SwissBlueWash = Color(0xFF132240)
val SwissBlueWashBorder = Color(0xFF2E4A80)

val SwissPrimaryBlue = NexarvisPrimaryBlue
val SwissPrimaryBlueLight = NexarvisPrimaryBlueLight
val SwissPrimaryBlueDark = NexarvisPrimaryBlueDark
val SwissSkyAccent = NexarvisCyan

val SwissDeepNavyTop = Color(0xFF172542)
val SwissDeepNavyMid = Color(0xFF111A2B)
val SwissDeepNavyBottom = Color(0xFF080D19)

val SwissTextPrimary = NexarvisWhiteText
val SwissTextSecondary = NexarvisSecondaryText
val SwissTextMuted = NexarvisMutedText
val SwissBorder = NexarvisBorder
val SwissBorderStrong = NexarvisBorderBright

// Functional Status Accents & High-Contrast Dark-Blue Tinted Washes
val SwissEmerald = NexarvisSuccess
val SwissEmeraldWash = Color(0xFF0A2B2B)
val SwissCoral = NexarvisError
val SwissCoralWash = Color(0xFF2E1422)
val SwissAmber = NexarvisWarning
val SwissAmberWash = Color(0xFF2E2212)
val SwissViolet = NexarvisViolet
val SwissVioletWash = Color(0xFF1D1A3D)

val SwissPrimaryButtonGradient: Brush = Nexarvis3DPrimaryGradient
val SwissCreditsBannerGradient: Brush = Nexarvis3DElevatedSurfaceGradient
val SwissDeepCardGradient: Brush = Nexarvis3DCardSurfaceGradient
val SwissDeepCardBackGradient: Brush = Brush.verticalGradient(
    colors = listOf(Color(0xFF14213B), Color(0xFF090F1D))
)

// Preserved Semantic Aliases
val QuantumPurple = NexarvisViolet
val QuantumPurpleLight = Color(0xFF988CFF)
val QuantumPurpleDark = Color(0xFF5344CC)
val QuantumPurpleWash = SwissVioletWash
val QuantumPurpleSubtle = NexarvisSurfaceElevated

val QuantumCyan = NexarvisCyan
val QuantumCyanLight = Color(0xFF67D9FA)
val QuantumCyanDark = Color(0xFF0F94C4)
val QuantumCyanWash = Color(0xFF0E293D)

val QuantumViolet = NexarvisViolet
val QuantumEmerald = NexarvisSuccess
val QuantumRose = NexarvisError
val QuantumAmber = NexarvisWarning

val QuantumBg = NexarvisBg
val QuantumSurface = NexarvisSurface
val QuantumSurfaceElevated = NexarvisSurfaceElevated
val QuantumSurfaceHigh = NexarvisSurfaceHigh
val QuantumHairline = NexarvisBorder
val QuantumHairlineFocus = NexarvisPrimaryBlue

val FuturisticGoldPrimary = NexarvisCyan
val FuturisticGoldLight = Color(0xFF7BE2FF)
val FuturisticGoldDark = NexarvisPrimaryBlue
val FuturisticGoldMetallic = NexarvisWhiteText
val FuturisticGoldMuted = NexarvisSecondaryText

val FuturisticGoldSecondary = NexarvisPrimaryBlue
val FuturisticGoldSecondaryLight = NexarvisCyan
val FuturisticGoldSecondaryDark = NexarvisPrimaryBlueDark

val FuturisticCyanAccent = NexarvisCyan
val FuturisticPurpleAccent = NexarvisViolet
val FuturisticEmerald = NexarvisSuccess
val FuturisticRose = NexarvisError

val PrimaryIndigo = NexarvisPrimaryBlue
val PrimaryIndigoDark = NexarvisPrimaryBlueDark
val PrimaryIndigoLight = NexarvisPrimaryBlueLight
val SecondaryCyan = NexarvisCyan
val SecondaryCyanLight = Color(0xFF74DBFA)
val SecondaryCyanDark = Color(0xFF1292BE)
val AccentViolet = NexarvisViolet
val AccentVioletLight = Color(0xFF9C90FF)
val AccentEmerald = NexarvisSuccess
val AccentRose = NexarvisError
val AccentAmber = NexarvisWarning

val DarkBackground = NexarvisBg
val DarkSurface = NexarvisSurface
val DarkSurfaceVariant = NexarvisSurfaceElevated
val DarkSurfaceElevated = NexarvisSurfaceHigh
val DarkBorder = NexarvisBorder
val DarkBorderGlow = NexarvisPrimaryBlue
val DarkTextPrimary = NexarvisWhiteText
val DarkTextSecondary = NexarvisSecondaryText
val DarkTextMuted = NexarvisMutedText

val LightBackground = NexarvisBg
val LightSurface = NexarvisSurface
val LightSurfaceVariant = NexarvisSurfaceElevated
val LightSurfaceElevated = NexarvisSurfaceHigh
val LightBorder = NexarvisBorder
val LightTextPrimary = NexarvisWhiteText
val LightTextSecondary = NexarvisSecondaryText
val LightTextMuted = NexarvisMutedText

val DarkUserBubble = Color(0xFF1B2E59)
val DarkAiBubble = NexarvisSurface
val LightUserBubble = Color(0xFF1B2E59)
val LightAiBubble = NexarvisSurface

val QuantumPurpleSurfaceGradient: Brush = Nexarvis3DCardSurfaceGradient
val QuantumSubtleGlowGradient: Brush = Nexarvis3DElevatedSurfaceGradient
val QuantumBorderGradient: Brush = Nexarvis3DBevelBorderGradient

val GoldLinearGradient: Brush = Nexarvis3DPrimaryGradient
val GoldCyanLinearGradient: Brush = Nexarvis3DPrimaryGradient
val NexoraCyberGradient: Brush = Brush.linearGradient(
    colors = listOf(NexarvisPrimaryBlue, NexarvisCyan, NexarvisViolet)
)
