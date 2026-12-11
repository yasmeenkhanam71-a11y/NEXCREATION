package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Forum
import androidx.compose.material.icons.outlined.GraphicEq
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.Movie
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material.icons.outlined.RecordVoiceOver
import androidx.compose.material.icons.outlined.SmartToy
import androidx.compose.material.icons.outlined.Terminal
import androidx.compose.material.icons.outlined.Web
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.AuralisBorder
import com.example.ui.theme.AuralisCard
import com.example.ui.theme.AuralisInk
import com.example.ui.theme.AuralisMuted
import com.example.ui.theme.AuralisOrbBlue
import com.example.ui.theme.AuralisOrbEmerald
import com.example.ui.theme.AuralisOrbIndigo
import com.example.ui.theme.AuralisOrbPeach
import com.example.ui.theme.AuralisOrbPurple
import com.example.ui.theme.AuralisOrbRose
import com.example.ui.theme.AuralisOrbSky
import com.example.ui.theme.AuralisOrbTeal
import com.example.ui.theme.AuralisPanel
import com.example.ui.theme.GeistFontFamily
import com.example.ui.theme.Nexarvis3DPrimaryGradient
import com.example.ui.theme.NexarvisCyan
import com.example.ui.theme.NexarvisPrimaryBlue
import com.example.ui.theme.NexarvisViolet
import com.example.ui.theme.NexoraBurgundy
import com.example.ui.theme.NexoraEmerald
import com.example.ui.theme.NexoraEmeraldContainer
import com.example.ui.theme.NexoraEmeraldOnContainer
import com.example.ui.theme.NexoraInk
import com.example.ui.theme.NexoraInkSecondary
import com.example.ui.theme.NexoraOceanBlue
import com.example.ui.theme.NexoraOceanContainer
import com.example.ui.theme.NexoraOceanOnContainer
import com.example.ui.theme.NexoraStudioBorder
import com.example.ui.theme.NexoraStudioSurfaceLow
import com.example.ui.theme.NexoraStudioSurfaceLowest
import com.example.ui.theme.SpaceGroteskFontFamily
import com.example.ui.theme.SpaceMonoFontFamily
import kotlin.math.cos
import kotlin.math.sin

/**
 * Iconic 4-point star Nexora AI Studio brand mark rendered in the classic
 * electric-blue to violet gradient with a subtle ambient star pulse.
 */
@Composable
fun NexoraFourPointStarMark(
    size: Dp = 32.dp,
    circular: Boolean = false,
    containerColor: Color = NexoraBurgundy,
    starColor: Color = Color.White,
    modifier: Modifier = Modifier
) {
    val shape = if (circular) CircleShape else RoundedCornerShape(size * 0.25f)
    val pulseTransition = rememberInfiniteTransition(label = "nexora_star_pulse")
    val starScale by pulseTransition.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "star_scale"
    )
    val gradientBrush = Brush.linearGradient(
        colors = listOf(containerColor, NexarvisViolet)
    )

    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(gradientBrush)
            .border(1.dp, NexarvisCyan.copy(alpha = 0.45f), shape),
        contentAlignment = Alignment.Center
    ) {
        Canvas(
            modifier = Modifier
                .size(size * 0.56f)
                .graphicsLayer {
                    scaleX = starScale
                    scaleY = starScale
                }
        ) {
            val w = this.size.width
            val h = this.size.height
            val cx = w / 2f
            val cy = h / 2f
            val inner = w * 0.14f
            val starPath = Path().apply {
                moveTo(cx, 0f)
                quadraticTo(cx, cy - inner, w, cy)
                quadraticTo(cx, cy + inner, cx, h)
                quadraticTo(cx, cy + inner, 0f, cy)
                quadraticTo(cx, cy - inner, cx, 0f)
                close()
            }
            drawPath(path = starPath, color = starColor)
        }
    }
}

/**
 * Breathing live-status indicator dot with expanding emerald sonar halo.
 */
@Composable
private fun PulsingStatusDot(
    color: Color = NexoraEmerald,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "live_status_dot")
    val haloScale by transition.animateFloat(
        initialValue = 1f,
        targetValue = 2.3f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1700, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "halo_scale"
    )
    val haloAlpha by transition.animateFloat(
        initialValue = 0.65f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1700, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "halo_alpha"
    )

    Box(
        modifier = modifier.size(12.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .graphicsLayer {
                    scaleX = haloScale
                    scaleY = haloScale
                    alpha = haloAlpha
                }
                .clip(CircleShape)
                .background(color)
        )
        Box(
            modifier = Modifier
                .size(7.dp)
                .clip(CircleShape)
                .background(color)
        )
    }
}

/**
 * Luminous Multi-Orb Aurora & Rotating Orbital Neural Canvas in classic NEXORA
 * electric blue, cyan, violet, and emerald glow tones.
 */
@Composable
fun NexoraPastelOrbCanvas(
    modifier: Modifier = Modifier,
    intensity: Float = 1f
) {
    val infiniteTransition = rememberInfiniteTransition(label = "nexora_aurora_orbs")
    val drift by infiniteTransition.animateFloat(
        initialValue = -0.07f,
        targetValue = 0.07f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "orb_drift"
    )
    val orbitAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 16000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "orbit_angle"
    )
    val ringBreath by infiniteTransition.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "ring_breath"
    )

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w / 2f
        val cy = h / 2f
        val baseR = size.minDimension * (0.50f * intensity.coerceIn(0.8f, 1.35f))

        // Top-left Electric Blue -> Cyan aurora orb
        val c1 = Offset(w * (0.26f + drift), h * (0.34f - drift * 0.6f))
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(AuralisOrbRose.copy(alpha = 0.44f), AuralisOrbPeach.copy(alpha = 0.22f), Color.Transparent),
                center = c1,
                radius = baseR * 1.22f
            ),
            radius = baseR * 1.22f,
            center = c1
        )

        // Bottom-right Violet -> Indigo aurora orb
        val c2 = Offset(w * (0.74f - drift), h * (0.66f + drift * 0.7f))
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(AuralisOrbPurple.copy(alpha = 0.44f), AuralisOrbIndigo.copy(alpha = 0.22f), Color.Transparent),
                center = c2,
                radius = baseR * 1.26f
            ),
            radius = baseR * 1.26f,
            center = c2
        )

        // Top-right Emerald -> Teal pulse orb
        val c3 = Offset(w * (0.78f + drift * 0.8f), h * (0.28f + drift * 0.5f))
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(AuralisOrbEmerald.copy(alpha = 0.30f), AuralisOrbTeal.copy(alpha = 0.14f), Color.Transparent),
                center = c3,
                radius = baseR * 0.95f
            ),
            radius = baseR * 0.95f,
            center = c3
        )

        // Bottom-left Sky Cyan -> Blue orb
        val c4 = Offset(w * (0.22f - drift * 0.7f), h * (0.74f - drift * 0.5f))
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(AuralisOrbSky.copy(alpha = 0.36f), AuralisOrbBlue.copy(alpha = 0.18f), Color.Transparent),
                center = c4,
                radius = baseR * 1.08f
            ),
            radius = baseR * 1.08f,
            center = c4
        )

        // Rotating futuristic neural orbital ring + glowing orbiting nodes
        val ringR = size.minDimension * 0.37f * ringBreath
        rotate(degrees = orbitAngle, pivot = Offset(cx, cy)) {
            drawCircle(
                brush = Brush.sweepGradient(
                    colors = listOf(
                        NexarvisCyan.copy(alpha = 0.55f),
                        NexarvisPrimaryBlue.copy(alpha = 0.15f),
                        NexarvisViolet.copy(alpha = 0.55f),
                        Color.Transparent,
                        NexarvisCyan.copy(alpha = 0.55f)
                    ),
                    center = Offset(cx, cy)
                ),
                radius = ringR,
                center = Offset(cx, cy),
                style = Stroke(width = 1.6.dp.toPx())
            )
            // Two orbiting light particles on opposite sides of the ring
            val rad1 = Math.toRadians(0.0)
            val rad2 = Math.toRadians(180.0)
            drawCircle(
                color = NexarvisCyan.copy(alpha = 0.9f),
                radius = 3.2.dp.toPx(),
                center = Offset(cx + (ringR * cos(rad1)).toFloat(), cy + (ringR * sin(rad1)).toFloat())
            )
            drawCircle(
                color = NexarvisViolet.copy(alpha = 0.9f),
                radius = 3.dp.toPx(),
                center = Offset(cx + (ringR * cos(rad2)).toFloat(), cy + (ringR * sin(rad2)).toFloat())
            )
        }
    }
}

/**
 * Front Visual keeping all 4 sections identical in structure and order,
 * styled with the restored NEXORA dark blue/cyan/violet palette and smooth motion.
 */
@Composable
fun NexoraEditorialHeroFrontVisual(
    userName: String?,
    onOpenChat: () -> Unit,
    onOpenVoice: () -> Unit,
    onNavigate: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var activeHeroTab by remember { mutableIntStateOf(0) } // 0=Studio, 1=Agents, 2=Multimodal
    val heroTabs = remember { listOf("Studio", "Agents", "Multimodal") }

    var entered by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { entered = true }

    val entryAlpha by animateFloatAsState(
        targetValue = if (entered) 1f else 0f,
        animationSpec = tween(durationMillis = 480, easing = FastOutSlowInEasing),
        label = "hero_entry_alpha"
    )
    val entryTranslateY by animateFloatAsState(
        targetValue = if (entered) 0f else 22f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessLow),
        label = "hero_entry_ty"
    )

    val orbMotion = rememberInfiniteTransition(label = "hero_orb_motion")
    val centerOrbScale by orbMotion.animateFloat(
        initialValue = 0.97f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "center_orb_scale"
    )
    val glowPulse by orbMotion.animateFloat(
        initialValue = 0.45f,
        targetValue = 0.85f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "card_glow_pulse"
    )

    val displayFirstName = remember(userName) {
        userName?.trim()?.substringBefore(" ")?.takeIf { it.isNotBlank() } ?: "Creator"
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer {
                alpha = entryAlpha
                translationY = entryTranslateY
            }
            .testTag("nexora_editorial_front_visual"),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // 1. Hero Header (Preserved Section 1)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Live Multimodal Status Pill with breathing emerald pulse
            Surface(
                shape = RoundedCornerShape(50),
                color = NexoraStudioSurfaceLow,
                border = BorderStroke(1.dp, NexarvisPrimaryBlue.copy(alpha = 0.45f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    PulsingStatusDot(color = NexoraEmerald)
                    Text(
                        text = "NEXORA AI STUDIO  •  MULTIMODAL & VOICE",
                        fontFamily = SpaceMonoFontFamily,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Medium,
                        color = NexarvisCyan,
                        letterSpacing = 0.6.sp
                    )
                }
            }

            Text(
                text = buildAnnotatedString {
                    withStyle(SpanStyle(color = NexarvisCyan, fontWeight = FontWeight.Bold)) {
                        append("NEX")
                    }
                    withStyle(SpanStyle(color = Color(0xFFC4B5FD), fontWeight = FontWeight.Bold)) {
                        append("ORA")
                    }
                    append(" — Where the Next Nexus meets a luminous New Era")
                },
                fontFamily = SpaceGroteskFontFamily,
                fontSize = 28.sp,
                lineHeight = 34.sp,
                fontWeight = FontWeight.SemiBold,
                color = AuralisInk,
                letterSpacing = (-0.6).sp,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .padding(horizontal = 6.dp)
                    .testTag("nexora_meaning_hero_headline")
            )

            Text(
                text = buildAnnotatedString {
                    withStyle(SpanStyle(fontStyle = FontStyle.Italic, color = AuralisInk.copy(alpha = 0.9f))) {
                        append("“NEX (connection to what’s next) + ORA (light & aura of a new era) — where every thought sparks tomorrow’s intelligence.”")
                    }
                    append("\nWelcome back, $displayFirstName.")
                },
                fontFamily = GeistFontFamily,
                fontSize = 13.5.sp,
                lineHeight = 20.sp,
                color = AuralisMuted,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 12.dp)
            )

            // Primary + Secondary Pill CTAs
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(top = 4.dp)
            ) {
                Button(
                    onClick = onOpenChat,
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = NexarvisPrimaryBlue,
                        contentColor = Color.White
                    ),
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("front_visual_open_chat_cta")
                ) {
                    Text(
                        text = "Open AI Studio",
                        fontFamily = GeistFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.5.sp
                    )
                }

                OutlinedButton(
                    onClick = onOpenVoice,
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, NexarvisCyan.copy(alpha = 0.55f)),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = NexoraStudioSurfaceLowest,
                        contentColor = AuralisInk
                    ),
                    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 12.dp),
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("front_visual_live_voice_cta")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.GraphicEq,
                        contentDescription = null,
                        tint = NexoraOceanBlue,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "NexLive Voice",
                        fontFamily = GeistFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 13.5.sp
                    )
                }
            }
        }

        // 2. Hero Product Panel (Preserved Section 2 with classic dark glass & orbital motion)
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("auralis_hero_product_panel"),
            shape = RoundedCornerShape(24.dp),
            color = AuralisPanel,
            border = BorderStroke(
                width = 1.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        NexarvisPrimaryBlue.copy(alpha = 0.55f),
                        AuralisBorder,
                        NexarvisViolet.copy(alpha = 0.50f)
                    )
                )
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Panel Top Controls: [Studio | Agents | Multimodal] + Live Status Pill
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(Color(0xFF0A1020))
                            .border(1.dp, AuralisBorder, RoundedCornerShape(50))
                            .padding(3.dp),
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        heroTabs.forEachIndexed { index, label ->
                            val selected = activeHeroTab == index
                            val tabBg by animateColorAsState(
                                targetValue = if (selected) NexarvisPrimaryBlue else Color.Transparent,
                                animationSpec = tween(220),
                                label = "hero_tab_bg_$index"
                            )
                            val tabText by animateColorAsState(
                                targetValue = if (selected) Color.White else AuralisMuted,
                                animationSpec = tween(220),
                                label = "hero_tab_txt_$index"
                            )
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(tabBg)
                                    .clickable { activeHeroTab = index }
                                    .padding(horizontal = 11.dp, vertical = 5.dp)
                                    .testTag("hero_panel_tab_${label.lowercase()}"),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = label,
                                    fontFamily = GeistFontFamily,
                                    fontSize = 11.5.sp,
                                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                                    color = tabText
                                )
                            }
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color(0xFF0A1020),
                        border = BorderStroke(1.dp, AuralisBorder)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            PulsingStatusDot(color = NexoraEmerald)
                            Text(
                                text = when (activeHeroTab) {
                                    0 -> "NexLive Voice"
                                    1 -> "Agents Live"
                                    else -> "Vision + Audio"
                                },
                                fontFamily = SpaceMonoFontFamily,
                                fontSize = 10.sp,
                                color = NexoraInkSecondary
                            )
                        }
                    }
                }

                // Centerpiece Aurora Orbital Canvas + Breathing Floating Action Button
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(196.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color(0xFF0A1122))
                        .border(1.dp, NexarvisPrimaryBlue.copy(alpha = 0.35f), RoundedCornerShape(20.dp))
                        .clickable {
                            when (activeHeroTab) {
                                0 -> onOpenVoice()
                                1 -> onNavigate("agent_mode")
                                else -> onOpenChat()
                            }
                        }
                        .testTag("hero_pastel_orb_stage"),
                    contentAlignment = Alignment.Center
                ) {
                    NexoraPastelOrbCanvas(modifier = Modifier.fillMaxSize())

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.graphicsLayer {
                                scaleX = centerOrbScale
                                scaleY = centerOrbScale
                            }
                        ) {
                            // Subtle outer neon halo ring
                            Box(
                                modifier = Modifier
                                    .size(84.dp)
                                    .clip(CircleShape)
                                    .background(
                                        Brush.radialGradient(
                                            colors = listOf(
                                                NexarvisCyan.copy(alpha = 0.28f * glowPulse),
                                                Color.Transparent
                                            )
                                        )
                                    )
                            )
                            Surface(
                                shape = CircleShape,
                                color = Color(0xFF15223B),
                                border = BorderStroke(1.5.dp, Nexarvis3DPrimaryGradient),
                                shadowElevation = 10.dp,
                                modifier = Modifier
                                    .size(72.dp)
                                    .testTag("hero_orb_center_button")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    AnimatedContent(
                                        targetState = activeHeroTab,
                                        transitionSpec = {
                                            (fadeIn(tween(220)) + scaleIn(initialScale = 0.85f)) togetherWith fadeOut(tween(150))
                                        },
                                        label = "hero_orb_icon_transition"
                                    ) { tab ->
                                        Icon(
                                            imageVector = when (tab) {
                                                0 -> Icons.Outlined.PlayArrow
                                                1 -> Icons.Outlined.SmartToy
                                                else -> Icons.Outlined.AutoAwesome
                                            },
                                            contentDescription = when (tab) {
                                                0 -> "Launch NexLive Voice"
                                                1 -> "Launch AI Agents"
                                                else -> "Launch Multimodal Chat"
                                            },
                                            tint = when (tab) {
                                                0 -> NexarvisCyan
                                                1 -> NexarvisViolet
                                                else -> Color.White
                                            },
                                            modifier = Modifier.size(32.dp)
                                        )
                                    }
                                }
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Color(0xFF0E172B).copy(alpha = 0.90f),
                            border = BorderStroke(1.dp, NexarvisPrimaryBlue.copy(alpha = 0.40f))
                        ) {
                            AnimatedContent(
                                targetState = activeHeroTab,
                                transitionSpec = { fadeIn(tween(220)) togetherWith fadeOut(tween(150)) },
                                label = "hero_orb_caption_transition"
                            ) { tab ->
                                Text(
                                    text = when (tab) {
                                        0 -> "Tap to speak with NEXORA Voice"
                                        1 -> "Launch autonomous NEXORA Agents"
                                        else -> "Start Vision, Code & Reasoning thread"
                                    },
                                    fontFamily = GeistFontFamily,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = NexoraInk,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }

                // Bottom Capability Dock
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = AuralisCard.copy(alpha = 0.94f),
                    border = BorderStroke(1.dp, AuralisBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(horizontal = 8.dp, vertical = 7.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        StudioDockPill(
                            label = "AI Voice",
                            icon = Icons.Outlined.Mic,
                            active = activeHeroTab == 0,
                            onClick = onOpenVoice
                        )
                        StudioDockPill(
                            label = "Reasoning",
                            icon = Icons.Outlined.Psychology,
                            active = false,
                            onClick = onOpenChat
                        )
                        StudioDockPill(
                            label = "Vision",
                            icon = Icons.Outlined.PhotoCamera,
                            active = false,
                            onClick = { onNavigate("camera_vision") }
                        )
                        StudioDockPill(
                            label = "Prompts",
                            icon = Icons.Outlined.AutoAwesome,
                            active = false,
                            onClick = { onNavigate("prompt_generator") }
                        )
                        StudioDockPill(
                            label = "Date Planner",
                            icon = Icons.Outlined.CalendarMonth,
                            active = false,
                            onClick = { onNavigate("date_planner") }
                        )
                    }
                }
            }
        }

        // 3. Modular Intelligence 2-Card Showcase (Preserved Section 3 with breathing glow)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            EditorialCapabilityHighlightCard(
                badge = "Nexora Studio",
                title = "Voice, Prompts & App Builder",
                subtitle = "Natural voice synthesis, prompt architecture, vision & live app building.",
                icon = Icons.Outlined.Mic,
                accentGlow = NexarvisPrimaryBlue,
                glowPulse = glowPulse,
                badgeContainer = NexoraOceanContainer,
                badgeTextColor = NexoraOceanOnContainer,
                onClick = onOpenVoice,
                testTag = "editorial_card_studio",
                modifier = Modifier.weight(1f)
            )
            EditorialCapabilityHighlightCard(
                badge = "Nexora Agents",
                title = "Deep Reasoning & Autonomous Tasks",
                subtitle = "Step-by-step problem solving, workflows & command execution.",
                icon = Icons.Outlined.Forum,
                accentGlow = NexarvisViolet,
                glowPulse = 1.25f - glowPulse * 0.45f,
                badgeContainer = NexoraEmeraldContainer,
                badgeTextColor = NexoraEmeraldOnContainer,
                onClick = onOpenChat,
                testTag = "editorial_card_agents",
                modifier = Modifier.weight(1f)
            )
        }

        // 4. Compact 4-Tile Studio Strip (Preserved Section 4)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            CompactStudioMiniTile(
                icon = Icons.Outlined.AutoAwesome,
                label = "Prompts",
                accent = NexarvisCyan,
                onClick = { onNavigate("prompt_generator") },
                modifier = Modifier.weight(1f)
            )
            CompactStudioMiniTile(
                icon = Icons.Outlined.RecordVoiceOver,
                label = "Voices",
                accent = NexarvisPrimaryBlue,
                onClick = onOpenVoice,
                modifier = Modifier.weight(1f)
            )
            CompactStudioMiniTile(
                icon = Icons.Outlined.Terminal,
                label = "Code",
                accent = NexarvisViolet,
                onClick = { onNavigate("code_studio") },
                modifier = Modifier.weight(1f)
            )
            CompactStudioMiniTile(
                icon = Icons.Outlined.Web,
                label = "Builder",
                accent = NexoraEmerald,
                onClick = { onNavigate("app_web_studio") },
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun StudioDockPill(
    label: String,
    icon: ImageVector,
    active: Boolean,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = if (active) NexarvisPrimaryBlue else NexoraStudioSurfaceLow,
        border = if (active) null else BorderStroke(1.dp, NexoraStudioBorder),
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (active) Color.White else NexarvisCyan,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = label,
                fontFamily = GeistFontFamily,
                fontSize = 11.5.sp,
                fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium,
                color = if (active) Color.White else NexoraInk,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun EditorialCapabilityHighlightCard(
    badge: String,
    title: String,
    subtitle: String,
    icon: ImageVector,
    accentGlow: Color,
    glowPulse: Float,
    badgeContainer: Color,
    badgeTextColor: Color,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .height(176.dp)
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .testTag(testTag),
        shape = RoundedCornerShape(20.dp),
        color = AuralisCard,
        border = BorderStroke(1.dp, accentGlow.copy(alpha = 0.32f))
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            // Subtle breathing dark-mode neon radial glow
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(accentGlow.copy(alpha = 0.28f * glowPulse), Color.Transparent),
                        center = Offset(size.width * 0.92f, size.height * 0.92f),
                        radius = size.minDimension * 0.85f
                    ),
                    radius = size.minDimension * 0.85f,
                    center = Offset(size.width * 0.92f, size.height * 0.92f)
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(14.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = badgeContainer,
                        border = BorderStroke(1.dp, badgeTextColor.copy(alpha = 0.30f))
                    ) {
                        Text(
                            text = badge,
                            fontFamily = SpaceMonoFontFamily,
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.Medium,
                            color = badgeTextColor,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                    Surface(
                        shape = CircleShape,
                        color = NexoraStudioSurfaceLow,
                        border = BorderStroke(1.dp, accentGlow.copy(alpha = 0.45f)),
                        modifier = Modifier.size(30.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = icon,
                                contentDescription = badge,
                                tint = accentGlow,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = title,
                        fontFamily = SpaceGroteskFontFamily,
                        fontSize = 14.5.sp,
                        lineHeight = 18.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = AuralisInk,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = subtitle,
                        fontFamily = GeistFontFamily,
                        fontSize = 11.5.sp,
                        lineHeight = 15.5.sp,
                        color = AuralisMuted,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun CompactStudioMiniTile(
    icon: ImageVector,
    label: String,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = AuralisPanel,
        border = BorderStroke(1.dp, AuralisBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.Start,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = accent,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = label,
                fontFamily = GeistFontFamily,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = AuralisInk,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
