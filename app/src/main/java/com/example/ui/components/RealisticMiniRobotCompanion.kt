package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlin.math.sin

/**
 * Robot emotional states and interactive expressions
 */
enum class MiniRobotMood(val label: String, val badgeColor: Color) {
    HAPPY("Friendly ^_^", Color(0xFF38BDF8)),
    CURIOUS("Curious O_o", Color(0xFFA855F7)),
    CREATIVE("Creative 🎨", Color(0xFFEC4899)),
    SCANNING("Analyzing ⚡", Color(0xFF10B981))
}

/**
 * Realistic Interactive Mini Robot Companion Card for the Dashboard
 */
@Composable
fun RealisticMiniRobotCard(
    onQuickPromptSelected: (String) -> Unit,
    onNavigate: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var moodIndex by remember { mutableIntStateOf(0) }
    val moods = MiniRobotMood.values()
    val currentMood = moods[moodIndex % moods.size]

    val robotQuotes = remember {
        listOf(
            "“Hi! I'm CreatorBot Mini. Try asking me: 'Create an image of a futuristic robot in Mumbai at sunset'!”",
            "“My Nexora Smart AI Image engine is tuned and ready for ultra-detailed 1K visuals.”",
            "“Tap me anytime to switch my creative mode or brainstorm starter concepts!”",
            "“Need an app, Python script, or synthwave beat? Just tap Quick Prompt!”",
            "“System telemetry: 100% operational • Inference latency: 14ms • All systems nominal.”"
        )
    }
    var quoteIndex by remember { mutableIntStateOf(0) }
    var interactionCount by remember { mutableIntStateOf(0) }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("realistic_mini_robot_card"),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF0D1224)),
        border = BorderStroke(
            1.2.dp,
            Brush.horizontalGradient(
                listOf(
                    Color(0xFF38BDF8).copy(alpha = 0.6f),
                    Color(0xFF818CF8).copy(alpha = 0.7f),
                    Color(0xFFEC4899).copy(alpha = 0.4f)
                )
            )
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // Top HUD Telemetry Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(9.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF10B981))
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "CREATORBOT MINI • AUTONOMOUS AGENT",
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF38BDF8),
                        letterSpacing = 0.6.sp
                    )
                }

                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = currentMood.badgeColor.copy(alpha = 0.15f),
                    border = BorderStroke(1.dp, currentMood.badgeColor.copy(alpha = 0.4f))
                ) {
                    Text(
                        text = currentMood.label,
                        color = currentMood.badgeColor,
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Main Interactive Row: Mini Robot (Canvas) + Live Dialog Bubble
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Interactive Mini Robot View (Tap to change mood & trigger animation)
                Box(
                    modifier = Modifier
                        .size(118.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xFF090D1A))
                        .border(1.dp, Color(0xFF1E293B), RoundedCornerShape(16.dp))
                        .clickable {
                            moodIndex = (moodIndex + 1) % moods.size
                            quoteIndex = (quoteIndex + 1) % robotQuotes.size
                            interactionCount++
                        }
                        .testTag("interactive_mini_robot_view"),
                    contentAlignment = Alignment.Center
                ) {
                    RealisticMiniRobotView(
                        mood = currentMood,
                        interactionPulse = interactionCount,
                        size = 110.dp
                    )

                    // Small "Tap Me" badge at bottom
                    Surface(
                        shape = RoundedCornerShape(4.dp),
                        color = Color.Black.copy(alpha = 0.65f),
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 4.dp)
                    ) {
                        Text(
                            text = "Tap Mini Bot",
                            color = Color(0xFF94A3B8),
                            fontSize = 8.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(14.dp))

                // Speech Bubble & Personality Box
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "Byte",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "(CreatorBot Companion)",
                            fontSize = 11.sp,
                            color = Color(0xFFA5B4FC)
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    // Speech Bubble with realistic quote
                    Surface(
                        shape = RoundedCornerShape(topStart = 4.dp, topEnd = 12.dp, bottomEnd = 12.dp, bottomStart = 12.dp),
                        color = Color(0xFF151C33),
                        border = BorderStroke(1.dp, Color(0xFF263352)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                quoteIndex = (quoteIndex + 1) % robotQuotes.size
                            }
                    ) {
                        Text(
                            text = robotQuotes[quoteIndex % robotQuotes.size],
                            fontSize = 11.5.sp,
                            color = Color(0xFFE2E8F0),
                            lineHeight = 16.sp,
                            modifier = Modifier.padding(10.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Realistic hardware status tags
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RealisticStatusChip(label = "GPU: 14ms", icon = Icons.Default.Speed, color = Color(0xFF38BDF8))
                        RealisticStatusChip(label = "Sync: 100%", icon = Icons.Default.Wifi, color = Color(0xFF10B981))
                        RealisticStatusChip(label = "Model: Nexora Image", icon = Icons.Default.Memory, color = Color(0xFFA855F7))
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Quick Action Buttons Strip
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = Color(0xFF18223D),
                    border = BorderStroke(1.dp, Color(0xFF38BDF8).copy(alpha = 0.5f)),
                    modifier = Modifier
                        .weight(1f)
                        .clickable {
                            onQuickPromptSelected("Create an image of a futuristic robot in Mumbai at sunset")
                        }
                        .testTag("mini_robot_prompt_btn")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            Icons.Default.AutoAwesome,
                            contentDescription = null,
                            tint = Color(0xFF38BDF8),
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = "Robot in Mumbai",
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = Color(0xFF18223D),
                    border = BorderStroke(1.dp, Color(0xFFEC4899).copy(alpha = 0.5f)),
                    modifier = Modifier
                        .weight(1f)
                        .clickable {
                            onQuickPromptSelected("A modern 3D logo for an AI company named CreatorBot")
                        }
                        .testTag("mini_robot_logo_btn")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            Icons.Default.Image,
                            contentDescription = null,
                            tint = Color(0xFFEC4899),
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = "CreatorBot Logo",
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = Color(0xFF6366F1),
                    modifier = Modifier
                        .clickable { onNavigate("chat") }
                        .testTag("mini_robot_chat_btn")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            Icons.Default.Chat,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Chat",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RealisticStatusChip(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: Color
) {
    Surface(
        shape = RoundedCornerShape(6.dp),
        color = Color(0xFF0F1528),
        border = BorderStroke(0.8.dp, color.copy(alpha = 0.35f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = color, modifier = Modifier.size(10.dp))
            Spacer(modifier = Modifier.width(3.dp))
            Text(text = label, color = Color(0xFFCBD5E1), fontSize = 9.sp, fontWeight = FontWeight.Medium)
        }
    }
}

/**
 * High-definition Canvas rendering of the 3D-realistic Mini Robot
 * Complete with floating anti-gravity physics, metallic lighting,
 * curved OLED face visor, glowing expressive eyes, antenna beacon, and ion thruster
 */
@Composable
fun RealisticMiniRobotView(
    modifier: Modifier = Modifier,
    mood: MiniRobotMood = MiniRobotMood.HAPPY,
    interactionPulse: Int = 0,
    size: Dp = 110.dp
) {
    val infiniteTransition = rememberInfiniteTransition(label = "mini_robot_physics")

    // Smooth hover float
    val floatOffset by infiniteTransition.animateFloat(
        initialValue = -4.5f,
        targetValue = 4.5f,
        animationSpec = infiniteRepeatable(
            animation = tween(1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "hover_float"
    )

    // Glowing core reactor pulse
    val coreGlow by infiniteTransition.animateFloat(
        initialValue = 0.65f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "core_pulse"
    )

    // Antenna beacon blinking pulse
    val beaconPulse by infiniteTransition.animateFloat(
        initialValue = 0.4f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(700, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "antenna_pulse"
    )

    // Subtle eye blink cycle
    var isBlinking by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(3200)
            isBlinking = true
            delay(160)
            isBlinking = false
        }
    }

    Box(
        modifier = modifier
            .size(size)
            .testTag("canvas_mini_robot"),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawRealisticMiniRobot(
                floatY = floatOffset,
                coreGlow = coreGlow,
                beaconPulse = beaconPulse,
                isBlinking = isBlinking,
                mood = mood
            )
        }
    }
}

private fun DrawScope.drawRealisticMiniRobot(
    floatY: Float,
    coreGlow: Float,
    beaconPulse: Float,
    isBlinking: Boolean,
    mood: MiniRobotMood
) {
    val w = size.width
    val h = size.height

    val cx = w * 0.5f
    val cy = h * 0.48f + floatY

    // 1. Anti-Gravity Ground Shadow & Ion Glow
    val groundY = h * 0.88f
    val shadowW = (w * 0.48f) - (floatY * 1.5f)
    val shadowH = (h * 0.10f) - (floatY * 0.5f)

    // Ambient blue ground ring
    drawOval(
        brush = Brush.radialGradient(
            colors = listOf(
                Color(0xFF38BDF8).copy(alpha = 0.35f * coreGlow),
                Color(0xFF6366F1).copy(alpha = 0.15f),
                Color.Transparent
            ),
            center = Offset(cx, groundY),
            radius = shadowW * 0.9f
        ),
        topLeft = Offset(cx - shadowW * 0.5f, groundY - shadowH * 0.5f),
        size = Size(shadowW, shadowH)
    )

    // Soft dark contact shadow
    drawOval(
        color = Color(0xFF04060C).copy(alpha = 0.7f),
        topLeft = Offset(cx - shadowW * 0.35f, groundY - shadowH * 0.35f),
        size = Size(shadowW * 0.7f, shadowH * 0.7f)
    )

    // 2. Ion Thruster Jet beneath robot body
    val thrusterTop = cy + h * 0.28f
    val thrusterPath = Path().apply {
        moveTo(cx - w * 0.08f, thrusterTop)
        lineTo(cx + w * 0.08f, thrusterTop)
        lineTo(cx, thrusterTop + h * 0.12f * coreGlow)
        close()
    }
    drawPath(
        path = thrusterPath,
        brush = Brush.verticalGradient(
            listOf(
                Color(0xFF38BDF8).copy(alpha = 0.9f * coreGlow),
                Color(0xFF818CF8).copy(alpha = 0.5f * coreGlow),
                Color.Transparent
            ),
            startY = thrusterTop,
            endY = thrusterTop + h * 0.14f
        )
    )

    // 3. Mini Robot Torso & Chest Arc Reactor
    val bodyW = w * 0.44f
    val bodyH = h * 0.32f
    val bodyTop = cy + h * 0.02f

    // Torso chassis with glossy white ceramic gradient
    drawRoundRect(
        brush = Brush.linearGradient(
            colors = listOf(
                Color(0xFFFFFFFF),
                Color(0xFFE2E8F0),
                Color(0xFF94A3B8)
            ),
            start = Offset(cx - bodyW * 0.5f, bodyTop),
            end = Offset(cx + bodyW * 0.5f, bodyTop + bodyH)
        ),
        topLeft = Offset(cx - bodyW * 0.5f, bodyTop),
        size = Size(bodyW, bodyH),
        cornerRadius = CornerRadius(bodyW * 0.32f, bodyW * 0.32f)
    )

    // Metallic rim highlight on Torso
    drawRoundRect(
        color = Color.White.copy(alpha = 0.8f),
        topLeft = Offset(cx - bodyW * 0.48f, bodyTop + 1.5f),
        size = Size(bodyW * 0.96f, bodyH * 0.25f),
        cornerRadius = CornerRadius(bodyW * 0.28f, bodyW * 0.28f),
        style = Stroke(width = 1.2f)
    )

    // Chest Glowing Arc Reactor Core
    val coreCenter = Offset(cx, bodyTop + bodyH * 0.48f)
    val coreRadius = w * 0.085f
    // Core radial glow
    drawCircle(
        brush = Brush.radialGradient(
            listOf(
                Color(0xFF38BDF8).copy(alpha = 0.9f * coreGlow),
                Color(0xFF6366F1).copy(alpha = 0.4f * coreGlow),
                Color.Transparent
            ),
            center = coreCenter,
            radius = coreRadius * 1.8f
        ),
        radius = coreRadius * 1.8f,
        center = coreCenter
    )
    // Core solid metallic socket
    drawCircle(
        brush = Brush.linearGradient(listOf(Color(0xFF0F172A), Color(0xFF1E293B))),
        radius = coreRadius,
        center = coreCenter
    )
    // Core glowing cyan power circle
    drawCircle(
        brush = Brush.radialGradient(
            listOf(Color.White, Color(0xFF38BDF8), Color(0xFF0284C7)),
            center = coreCenter,
            radius = coreRadius * 0.7f
        ),
        radius = coreRadius * 0.7f,
        center = coreCenter
    )
    // Tiny power core ring
    drawCircle(
        color = Color.White.copy(alpha = 0.9f),
        radius = coreRadius * 0.32f,
        center = coreCenter
    )

    // 4. Mini Floating Hands (Sphere repulsors)
    val handRadius = w * 0.055f
    // Left hand
    val leftHandCenter = Offset(cx - bodyW * 0.62f, cy + h * 0.14f)
    drawCircle(
        brush = Brush.radialGradient(listOf(Color.White, Color(0xFFCBD5E1), Color(0xFF64748B))),
        radius = handRadius,
        center = leftHandCenter
    )
    drawCircle(
        color = Color(0xFF38BDF8).copy(alpha = coreGlow),
        radius = handRadius * 0.35f,
        center = leftHandCenter
    )
    // Right hand
    val rightHandCenter = Offset(cx + bodyW * 0.62f, cy + h * 0.14f)
    drawCircle(
        brush = Brush.radialGradient(listOf(Color.White, Color(0xFFCBD5E1), Color(0xFF64748B))),
        radius = handRadius,
        center = rightHandCenter
    )
    drawCircle(
        color = Color(0xFF38BDF8).copy(alpha = coreGlow),
        radius = handRadius * 0.35f,
        center = rightHandCenter
    )

    // 5. Neck Link
    drawRoundRect(
        color = Color(0xFF1E293B),
        topLeft = Offset(cx - w * 0.08f, cy - h * 0.04f),
        size = Size(w * 0.16f, h * 0.08f),
        cornerRadius = CornerRadius(4f, 4f)
    )

    // 6. Antenna on top of head
    val antennaBaseY = cy - h * 0.32f
    val antennaTipY = cy - h * 0.44f
    // Rod
    drawLine(
        color = Color(0xFF94A3B8),
        start = Offset(cx, antennaBaseY),
        end = Offset(cx, antennaTipY),
        strokeWidth = 3f,
        cap = StrokeCap.Round
    )
    // Antenna glowing beacon ball
    drawCircle(
        brush = Brush.radialGradient(
            listOf(
                Color(0xFF38BDF8).copy(alpha = beaconPulse),
                Color(0xFFA855F7).copy(alpha = 0.4f * beaconPulse),
                Color.Transparent
            ),
            center = Offset(cx, antennaTipY),
            radius = w * 0.08f
        ),
        radius = w * 0.08f,
        center = Offset(cx, antennaTipY)
    )
    drawCircle(
        color = Color(0xFF38BDF8),
        radius = w * 0.035f,
        center = Offset(cx, antennaTipY)
    )
    drawCircle(
        color = Color.White,
        radius = w * 0.018f,
        center = Offset(cx, antennaTipY)
    )

    // 7. Mini Robot Head Dome
    val headW = w * 0.58f
    val headH = h * 0.42f
    val headTop = cy - h * 0.34f

    // Outer White Shell with realistic 3D lighting gradient
    drawRoundRect(
        brush = Brush.linearGradient(
            colors = listOf(
                Color(0xFFFFFFFF),
                Color(0xFFF1F5F9),
                Color(0xFFCBD5E1),
                Color(0xFF64748B)
            ),
            start = Offset(cx - headW * 0.5f, headTop),
            end = Offset(cx + headW * 0.5f, headTop + headH)
        ),
        topLeft = Offset(cx - headW * 0.5f, headTop),
        size = Size(headW, headH),
        cornerRadius = CornerRadius(headW * 0.45f, headW * 0.45f)
    )

    // Head specular glossy highlight
    drawRoundRect(
        color = Color.White.copy(alpha = 0.85f),
        topLeft = Offset(cx - headW * 0.38f, headTop + 2.5f),
        size = Size(headW * 0.76f, headH * 0.22f),
        cornerRadius = CornerRadius(headW * 0.35f, headW * 0.35f),
        style = Stroke(width = 1.4f)
    )

    // 8. Cyber Audio Receivers (Side Earcups)
    val earW = headW * 0.09f
    val earH = headH * 0.42f
    val earY = headTop + headH * 0.30f
    // Left ear
    drawRoundRect(
        brush = Brush.verticalGradient(listOf(Color(0xFF38BDF8), Color(0xFF0284C7))),
        topLeft = Offset(cx - headW * 0.54f, earY),
        size = Size(earW, earH),
        cornerRadius = CornerRadius(6f, 6f)
    )
    // Right ear
    drawRoundRect(
        brush = Brush.verticalGradient(listOf(Color(0xFF38BDF8), Color(0xFF0284C7))),
        topLeft = Offset(cx + headW * 0.45f, earY),
        size = Size(earW, earH),
        cornerRadius = CornerRadius(6f, 6f)
    )

    // 9. Dark Curved Obsidian Visor Face Screen
    val visorW = headW * 0.78f
    val visorH = headH * 0.68f
    val visorTop = headTop + headH * 0.18f

    drawRoundRect(
        brush = Brush.verticalGradient(
            listOf(
                Color(0xFF070B16),
                Color(0xFF0D1527),
                Color(0xFF050811)
            )
        ),
        topLeft = Offset(cx - visorW * 0.5f, visorTop),
        size = Size(visorW, visorH),
        cornerRadius = CornerRadius(visorW * 0.35f, visorW * 0.35f)
    )

    // Visor edge subtle glow
    drawRoundRect(
        color = Color(0xFF38BDF8).copy(alpha = 0.35f),
        topLeft = Offset(cx - visorW * 0.5f, visorTop),
        size = Size(visorW, visorH),
        cornerRadius = CornerRadius(visorW * 0.35f, visorW * 0.35f),
        style = Stroke(width = 1f)
    )

    // Visor top glass reflection curve (Photorealistic gloss)
    val glossPath = Path().apply {
        moveTo(cx - visorW * 0.42f, visorTop + 4f)
        cubicTo(
            cx - visorW * 0.2f, visorTop + 14f,
            cx + visorW * 0.2f, visorTop + 14f,
            cx + visorW * 0.42f, visorTop + 4f
        )
    }
    drawPath(
        path = glossPath,
        color = Color.White.copy(alpha = 0.35f),
        style = Stroke(width = 2.5f, cap = StrokeCap.Round)
    )

    // 10. Expressive Glowing Eyes inside Visor
    val eyeY = visorTop + visorH * 0.52f
    val eyeColor = mood.badgeColor

    if (isBlinking) {
        // Blinking line
        drawLine(
            color = eyeColor,
            start = Offset(cx - visorW * 0.30f, eyeY),
            end = Offset(cx - visorW * 0.10f, eyeY),
            strokeWidth = 3f,
            cap = StrokeCap.Round
        )
        drawLine(
            color = eyeColor,
            start = Offset(cx + visorW * 0.10f, eyeY),
            end = Offset(cx + visorW * 0.30f, eyeY),
            strokeWidth = 3f,
            cap = StrokeCap.Round
        )
    } else {
        when (mood) {
            MiniRobotMood.HAPPY -> {
                // Cute happy arches (^_^)
                val leftHappy = Path().apply {
                    moveTo(cx - visorW * 0.30f, eyeY + 4f)
                    cubicTo(
                        cx - visorW * 0.26f, eyeY - 7f,
                        cx - visorW * 0.14f, eyeY - 7f,
                        cx - visorW * 0.10f, eyeY + 4f
                    )
                }
                drawPath(path = leftHappy, color = eyeColor, style = Stroke(width = 3.6f, cap = StrokeCap.Round))

                val rightHappy = Path().apply {
                    moveTo(cx + visorW * 0.10f, eyeY + 4f)
                    cubicTo(
                        cx + visorW * 0.14f, eyeY - 7f,
                        cx + visorW * 0.26f, eyeY - 7f,
                        cx + visorW * 0.30f, eyeY + 4f
                    )
                }
                drawPath(path = rightHappy, color = eyeColor, style = Stroke(width = 3.6f, cap = StrokeCap.Round))
            }
            MiniRobotMood.CURIOUS -> {
                // Big curious left eye, small curious right eye
                drawCircle(color = eyeColor, radius = 7f, center = Offset(cx - visorW * 0.20f, eyeY))
                drawCircle(color = Color.White, radius = 2.5f, center = Offset(cx - visorW * 0.22f, eyeY - 2f))

                drawCircle(color = eyeColor, radius = 4.5f, center = Offset(cx + visorW * 0.20f, eyeY))
                drawCircle(color = Color.White, radius = 1.5f, center = Offset(cx + visorW * 0.19f, eyeY - 1f))
            }
            MiniRobotMood.CREATIVE -> {
                // Starry / Sparkle Creative eyes
                drawCreativeEye(Offset(cx - visorW * 0.20f, eyeY), eyeColor)
                drawCreativeEye(Offset(cx + visorW * 0.20f, eyeY), eyeColor)
            }
            MiniRobotMood.SCANNING -> {
                // Scanning laser horizontal beam
                drawLine(
                    brush = Brush.horizontalGradient(
                        listOf(Color.Transparent, eyeColor, Color.White, eyeColor, Color.Transparent),
                        startX = cx - visorW * 0.36f,
                        endX = cx + visorW * 0.36f
                    ),
                    start = Offset(cx - visorW * 0.36f, eyeY),
                    end = Offset(cx + visorW * 0.36f, eyeY),
                    strokeWidth = 3.8f,
                    cap = StrokeCap.Round
                )
            }
        }
    }
}

private fun DrawScope.drawCreativeEye(center: Offset, color: Color) {
    val r = 6f
    val star = Path().apply {
        moveTo(center.x, center.y - r)
        lineTo(center.x + r * 0.35f, center.y - r * 0.35f)
        lineTo(center.x + r, center.y)
        lineTo(center.x + r * 0.35f, center.y + r * 0.35f)
        lineTo(center.x, center.y + r)
        lineTo(center.x - r * 0.35f, center.y + r * 0.35f)
        lineTo(center.x - r, center.y)
        lineTo(center.x - r * 0.35f, center.y - r * 0.35f)
        close()
    }
    drawPath(path = star, color = color, style = Fill)
    drawCircle(color = Color.White, radius = 2f, center = center)
}

/**
 * Realistic Live AI Telemetry HUD section for the dashboard
 */
@Composable
fun RealisticLiveTelemetryHUD(
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("realistic_telemetry_hud"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF0A0F1E)),
        border = BorderStroke(1.dp, Color(0xFF1E293B))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.Tune,
                        contentDescription = null,
                        tint = Color(0xFF38BDF8),
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "LIVE SYSTEM TELEMETRY & HARDWARE HUD",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        letterSpacing = 0.5.sp
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF10B981))
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Realtime 60FPS",
                        fontSize = 10.sp,
                        color = Color(0xFF10B981),
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // 4-Card Telemetry Grid
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                HUDMetricBox(
                    title = "AI Model",
                    value = "Nexora Image",
                    sub = "1K Multimodal",
                    color = Color(0xFF818CF8),
                    modifier = Modifier.weight(1f)
                )
                HUDMetricBox(
                    title = "Inference",
                    value = "14 ms",
                    sub = "Ultra-Fast",
                    color = Color(0xFF38BDF8),
                    modifier = Modifier.weight(1f)
                )
                HUDMetricBox(
                    title = "GPU / NPU",
                    value = "Active",
                    sub = "Vulkan V2.2",
                    color = Color(0xFF10B981),
                    modifier = Modifier.weight(1f)
                )
                HUDMetricBox(
                    title = "Memory",
                    value = "98%",
                    sub = "Cache Clean",
                    color = Color(0xFFF59E0B),
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun HUDMetricBox(
    title: String,
    value: String,
    sub: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = Color(0xFF10172A),
        border = BorderStroke(0.8.dp, color.copy(alpha = 0.25f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp)
        ) {
            Text(text = title, fontSize = 9.sp, color = Color(0xFF94A3B8), fontWeight = FontWeight.Medium)
            Spacer(modifier = Modifier.height(2.dp))
            Text(text = value, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, color = color)
            Text(text = sub, fontSize = 8.5.sp, color = Color(0xFF64748B))
        }
    }
}

/**
 * Realistic Recent Generations & AI Studio Creations Showcase
 */
@Composable
fun RealisticRecentCreationsShowcase(
    onNavigate: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("realistic_recent_creations_showcase"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF0C1121)),
        border = BorderStroke(1.dp, Color(0xFF1E293B))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.Image,
                        contentDescription = null,
                        tint = Color(0xFFEC4899),
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "RECENT CREATIONS & GENERATIONS",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        letterSpacing = 0.5.sp
                    )
                }

                Text(
                    text = "View Studio ➔",
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF38BDF8),
                    modifier = Modifier.clickable { onNavigate("image_studio") }
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            val sampleCreations = listOf(
                CreationItem(
                    title = "Futuristic Robot in Mumbai at Sunset",
                    tag = "Nexora Image",
                    badge = "1K PNG",
                    time = "Just now",
                    gradient = listOf(Color(0xFF312E81), Color(0xFF1E1B4B), Color(0xFF0F172A)),
                    route = "image_studio"
                ),
                CreationItem(
                    title = "CreatorBot Modern 3D Logo & Brand",
                    tag = "Vector Logo",
                    badge = "SVG / 4K",
                    time = "10m ago",
                    gradient = listOf(Color(0xFF831843), Color(0xFF4C0519), Color(0xFF0F172A)),
                    route = "image_studio"
                ),
                CreationItem(
                    title = "Floating Cloud Fantasy Castle",
                    tag = "Nexora Image",
                    badge = "Photo 1K",
                    time = "1h ago",
                    gradient = listOf(Color(0xFF064E3B), Color(0xFF022C22), Color(0xFF0F172A)),
                    route = "image_studio"
                ),
                CreationItem(
                    title = "Autonomous Web Application Code",
                    tag = "App Builder",
                    badge = "React & Kotlin",
                    time = "3h ago",
                    gradient = listOf(Color(0xFF78350F), Color(0xFF451A03), Color(0xFF0F172A)),
                    route = "app_web_studio"
                )
            )

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                sampleCreations.forEach { item ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFF11172A),
                        border = BorderStroke(0.8.dp, Color(0xFF1E293B)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onNavigate(item.route) }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Mini artwork preview box with gradient
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Brush.linearGradient(item.gradient)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Default.SmartToy,
                                    contentDescription = null,
                                    tint = Color.White.copy(alpha = 0.85f),
                                    modifier = Modifier.size(20.dp)
                                )
                            }

                            Spacer(modifier = Modifier.width(10.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.title,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(text = item.tag, fontSize = 9.5.sp, color = Color(0xFF38BDF8))
                                    Text(text = " • ", fontSize = 9.5.sp, color = Color.Gray)
                                    Text(text = item.time, fontSize = 9.5.sp, color = Color(0xFF94A3B8))
                                }
                            }

                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = Color(0xFF1E293B)
                            ) {
                                Text(
                                    text = item.badge,
                                    color = Color(0xFFA5B4FC),
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private data class CreationItem(
    val title: String,
    val tag: String,
    val badge: String,
    val time: String,
    val gradient: List<Color>,
    val route: String
)
