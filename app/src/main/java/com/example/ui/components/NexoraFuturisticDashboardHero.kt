package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Smartphone
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.SpaceGroteskFontFamily
import com.example.ui.theme.SwissAmber
import com.example.ui.theme.SwissBackground
import com.example.ui.theme.SwissBlueWash
import com.example.ui.theme.SwissBorder
import com.example.ui.theme.SwissCoral
import com.example.ui.theme.SwissDeepNavyTop
import com.example.ui.theme.SwissEmerald
import com.example.ui.theme.SwissPrimaryBlue
import com.example.ui.theme.SwissPrimaryBlueDark
import com.example.ui.theme.SwissPrimaryBlueLight
import com.example.ui.theme.SwissSkyAccent
import com.example.ui.theme.SwissSurface
import com.example.ui.theme.SwissTextMuted
import com.example.ui.theme.SwissTextPrimary
import com.example.ui.theme.SwissTextSecondary
import com.example.ui.theme.SwissViolet
import java.util.Calendar

/**
 * Neo-Swiss Futurism Greeting Header ("Good morning, Alex! / Your AI workspace is ready.")
 * paired with the sleek white-and-blue cybernetic AI companion silhouette.
 */
@Composable
fun NexoraCosmicBrandHeader(
    modifier: Modifier = Modifier,
    userName: String? = null
) {
    val greeting = remember {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        when {
            hour < 12 -> "Good morning"
            hour < 17 -> "Good afternoon"
            else -> "Good evening"
        }
    }
    val displayFirstName = remember(userName) {
        userName?.trim()?.substringBefore(" ")?.takeIf { it.isNotBlank() } ?: "Creator"
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .testTag("nexora_cosmic_brand_header"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "$greeting,\n$displayFirstName!",
                fontFamily = SpaceGroteskFontFamily,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = SwissTextPrimary,
                lineHeight = 33.sp
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Your AI workspace is ready.",
                fontFamily = InterFontFamily,
                fontSize = 14.5.sp,
                color = SwissTextSecondary
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        NexoraRobotMascotView(size = 96.dp)
    }
}

/**
 * Neo-Swiss porcelain-and-sapphire AI assistant avatar with subtle blue telemetry glow.
 */
@Composable
fun NexoraRobotMascotView(
    modifier: Modifier = Modifier,
    size: Dp = 96.dp
) {
    val infiniteTransition = rememberInfiniteTransition(label = "swiss_bot")
    val floatOffset by infiniteTransition.animateFloat(
        initialValue = -2.5f,
        targetValue = 2.5f,
        animationSpec = infiniteRepeatable(
            animation = tween(2400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bot_float"
    )

    Box(
        modifier = modifier
            .size(size)
            .testTag("nexora_robot_mascot"),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawSwissAssistantAvatar(floatY = floatOffset)
        }
    }
}

private fun DrawScope.drawSwissAssistantAvatar(floatY: Float) {
    val w = size.width
    val h = size.height

    // Soft cool-blue atmospheric halo
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                SwissPrimaryBlue.copy(alpha = 0.22f),
                SwissSkyAccent.copy(alpha = 0.10f),
                Color.Transparent
            ),
            center = Offset(w * 0.52f, h * 0.50f + floatY),
            radius = w * 0.50f
        ),
        radius = w * 0.48f,
        center = Offset(w * 0.52f, h * 0.50f + floatY)
    )

    // Subtle orbital ring
    drawOval(
        brush = Brush.sweepGradient(
            listOf(
                SwissPrimaryBlue.copy(alpha = 0.45f),
                SwissSkyAccent.copy(alpha = 0.25f),
                SwissPrimaryBlue.copy(alpha = 0.45f)
            )
        ),
        topLeft = Offset(w * 0.08f, h * 0.34f + floatY),
        size = Size(w * 0.84f, h * 0.34f),
        style = Stroke(width = 1.8f)
    )

    // White porcelain shoulders
    val bodyCenter = Offset(w * 0.52f, h * 0.74f + floatY)
    drawRoundRect(
        brush = Brush.verticalGradient(listOf(Color.White, Color(0xFFDCE5F5))),
        topLeft = Offset(bodyCenter.x - w * 0.22f, bodyCenter.y - h * 0.11f),
        size = Size(w * 0.44f, h * 0.22f),
        cornerRadius = CornerRadius(18f, 18f)
    )

    // Sculpted ceramic head
    val headCenter = Offset(w * 0.52f, h * 0.42f + floatY)
    val headW = w * 0.46f
    val headH = h * 0.40f
    drawRoundRect(
        brush = Brush.linearGradient(
            colors = listOf(Color.White, Color(0xFFE6EEFA), Color(0xFFCAD8F5)),
            start = Offset(headCenter.x - headW * 0.5f, headCenter.y - headH * 0.5f),
            end = Offset(headCenter.x + headW * 0.5f, headCenter.y + headH * 0.5f)
        ),
        topLeft = Offset(headCenter.x - headW * 0.5f, headCenter.y - headH * 0.5f),
        size = Size(headW, headH),
        cornerRadius = CornerRadius(headW * 0.42f, headW * 0.42f)
    )

    // Sapphire ear nodes
    drawRoundRect(
        color = SwissPrimaryBlue,
        topLeft = Offset(headCenter.x - headW * 0.55f, headCenter.y - headH * 0.16f),
        size = Size(headW * 0.11f, headH * 0.34f),
        cornerRadius = CornerRadius(6f, 6f)
    )
    drawRoundRect(
        color = SwissPrimaryBlue,
        topLeft = Offset(headCenter.x + headW * 0.44f, headCenter.y - headH * 0.16f),
        size = Size(headW * 0.11f, headH * 0.34f),
        cornerRadius = CornerRadius(6f, 6f)
    )

    // Deep sapphire glass visor
    val visorW = headW * 0.78f
    val visorH = headH * 0.62f
    drawRoundRect(
        brush = Brush.linearGradient(listOf(SwissDeepNavyTop, SwissPrimaryBlueDark)),
        topLeft = Offset(headCenter.x - visorW * 0.5f, headCenter.y - visorH * 0.5f + 2f),
        size = Size(visorW, visorH),
        cornerRadius = CornerRadius(visorW * 0.34f, visorW * 0.34f)
    )

    // Glowing sky-blue friendly eyes
    val eyeY = headCenter.y + 1f
    val leftEye = Path().apply {
        moveTo(headCenter.x - visorW * 0.28f, eyeY + 2f)
        cubicTo(
            headCenter.x - visorW * 0.22f, eyeY - 5f,
            headCenter.x - visorW * 0.13f, eyeY - 5f,
            headCenter.x - visorW * 0.07f, eyeY + 2f
        )
    }
    drawPath(path = leftEye, color = SwissSkyAccent, style = Stroke(width = 2.8f, cap = StrokeCap.Round))

    val rightEye = Path().apply {
        moveTo(headCenter.x + visorW * 0.07f, eyeY + 2f)
        cubicTo(
            headCenter.x + visorW * 0.13f, eyeY - 5f,
            headCenter.x + visorW * 0.22f, eyeY - 5f,
            headCenter.x + visorW * 0.28f, eyeY + 2f
        )
    }
    drawPath(path = rightEye, color = SwissSkyAccent, style = Stroke(width = 2.8f, cap = StrokeCap.Round))
}

/**
 * Clean Neo-Swiss Quick Prompt Capsule Bar.
 */
@Composable
fun NexoraFuturisticHeroBanner(
    promptText: String,
    onPromptChange: (String) -> Unit,
    onSubmitPrompt: (String) -> Unit,
    onNavigate: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var isPromptFocused by remember { mutableStateOf(false) }
    val capsuleBorderColor by animateColorAsState(
        targetValue = if (isPromptFocused) SwissPrimaryBlue else SwissBorder,
        animationSpec = tween(200),
        label = "swiss_hero_border"
    )

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("nexora_futuristic_hero_banner"),
        shape = RoundedCornerShape(18.dp),
        color = SwissSurface,
        border = BorderStroke(1.dp, capsuleBorderColor),
        shadowElevation = 2.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 56.dp)
                .padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Search,
                contentDescription = "Ask NEXORA",
                tint = if (isPromptFocused) SwissPrimaryBlue else SwissTextMuted,
                modifier = Modifier.size(20.dp)
            )

            Spacer(modifier = Modifier.width(10.dp))

            BasicTextField(
                value = promptText,
                onValueChange = onPromptChange,
                textStyle = TextStyle(
                    fontFamily = InterFontFamily,
                    color = SwissTextPrimary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium
                ),
                cursorBrush = SolidColor(SwissPrimaryBlue),
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Go),
                keyboardActions = KeyboardActions(onGo = {
                    if (promptText.isNotBlank()) onSubmitPrompt(promptText)
                }),
                modifier = Modifier
                    .weight(1f)
                    .onFocusChanged { isPromptFocused = it.isFocused }
                    .testTag("futuristic_prompt_input"),
                decorationBox = { innerTextField ->
                    if (promptText.isEmpty()) {
                        Text(
                            text = "Ask NEXORA anything or start creating...",
                            fontFamily = InterFontFamily,
                            fontSize = 13.5.sp,
                            color = SwissTextMuted
                        )
                    }
                    innerTextField()
                }
            )

            Spacer(modifier = Modifier.width(8.dp))

            Surface(
                shape = RoundedCornerShape(999.dp),
                color = SwissPrimaryBlue,
                modifier = Modifier
                    .defaultMinSize(minHeight = 40.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .clickable {
                        if (promptText.isNotBlank()) {
                            onSubmitPrompt(promptText)
                        } else {
                            onNavigate("chat")
                        }
                    }
                    .testTag("get_started_hero_button")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Go",
                        fontFamily = InterFontFamily,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }
    }
}

data class FuturisticStudioCard(
    val title: String,
    val subtitle: String,
    val route: String,
    val icon: ImageVector,
    val gradientColors: List<Color>,
    val iconContainerColor: Color,
    val isVip: Boolean = false
)

val FUTURISTIC_STUDIO_CARDS = listOf(
    FuturisticStudioCard(
        title = "Chat with AI",
        subtitle = "Instant reasoning, memory & smart answers",
        route = "chat",
        icon = Icons.Default.ChatBubble,
        gradientColors = listOf(SwissViolet, SwissPrimaryBlue),
        iconContainerColor = SwissViolet
    ),
    FuturisticStudioCard(
        title = "Flashcard Decks",
        subtitle = "Turn chat concepts into 3D active-recall cards",
        route = "flashcards",
        icon = Icons.Default.Style,
        gradientColors = listOf(SwissEmerald, SwissPrimaryBlue),
        iconContainerColor = SwissEmerald
    ),
    FuturisticStudioCard(
        title = "PDF & Office Suite",
        subtitle = "Generate PDF, Word (.docx) & spreadsheets",
        route = "office_tools",
        icon = Icons.Default.Description,
        gradientColors = listOf(SwissCoral, SwissPrimaryBlue),
        iconContainerColor = SwissCoral
    ),
    FuturisticStudioCard(
        title = "Web & App Builder",
        subtitle = "Design websites & mobile apps from prompts",
        route = "app_web_studio",
        icon = Icons.Default.Code,
        gradientColors = listOf(SwissAmber, SwissPrimaryBlue),
        iconContainerColor = SwissAmber,
        isVip = true
    ),
    FuturisticStudioCard(
        title = "Code Studio",
        subtitle = "Full-stack code generation, IDE & terminal",
        route = "code_studio",
        icon = Icons.Default.Terminal,
        gradientColors = listOf(SwissPrimaryBlue, SwissPrimaryBlueDark),
        iconContainerColor = SwissPrimaryBlue,
        isVip = true
    ),
    FuturisticStudioCard(
        title = "Project Workspace",
        subtitle = "Organize multi-file projects & saved assets",
        route = "project_workspace",
        icon = Icons.Default.Folder,
        gradientColors = listOf(SwissPrimaryBlueLight, SwissPrimaryBlue),
        iconContainerColor = SwissPrimaryBlue,
        isVip = true
    ),
    FuturisticStudioCard(
        title = "Automation Studio",
        subtitle = "Automate device workflows & app actions",
        route = "automation_studio",
        icon = Icons.Default.AutoAwesome,
        gradientColors = listOf(SwissEmerald, SwissSkyAccent),
        iconContainerColor = SwissEmerald
    ),
    FuturisticStudioCard(
        title = "Device Control",
        subtitle = "Camera, flashlight, volume, apps & sensors",
        route = "device_control",
        icon = Icons.Default.Smartphone,
        gradientColors = listOf(SwissSkyAccent, SwissPrimaryBlue),
        iconContainerColor = SwissSkyAccent
    ),
    FuturisticStudioCard(
        title = "Image Generator",
        subtitle = "Turn ideas into crisp visual artwork",
        route = "image_studio",
        icon = Icons.Default.Image,
        gradientColors = listOf(SwissViolet, SwissPrimaryBlue),
        iconContainerColor = SwissViolet
    ),
    FuturisticStudioCard(
        title = "Video Generator",
        subtitle = "Create motion scenes from text or images",
        route = "video_studio",
        icon = Icons.Default.PlayArrow,
        gradientColors = listOf(SwissPrimaryBlue, SwissViolet),
        iconContainerColor = SwissPrimaryBlueLight
    ),
    FuturisticStudioCard(
        title = "Music Generator",
        subtitle = "Compose instrumentals & tracks with AI",
        route = "music_studio",
        icon = Icons.Default.MusicNote,
        gradientColors = listOf(SwissEmerald, SwissPrimaryBlue),
        iconContainerColor = SwissEmerald
    ),
    FuturisticStudioCard(
        title = "All AI Tools",
        subtitle = "Access specialized agents in one place",
        route = "agent_mode",
        icon = Icons.Default.GridView,
        gradientColors = listOf(SwissPrimaryBlue, SwissSkyAccent),
        iconContainerColor = SwissPrimaryBlue
    )
)

@Composable
fun NexoraStudioCardsSection(
    onNavigate: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        QuantumSectionHeader(
            index = "02",
            title = "Creative Studios",
            trailing = "${FUTURISTIC_STUDIO_CARDS.size} modules",
            modifier = Modifier.padding(bottom = 10.dp)
        )

        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(
                items = FUTURISTIC_STUDIO_CARDS,
                key = { "${it.route}_${it.title}" }
            ) { card ->
                FuturisticStudioCardItem(
                    card = card,
                    onClick = { onNavigate(card.route) },
                    modifier = Modifier.width(170.dp)
                )
            }
        }
    }
}

@Composable
fun FuturisticStudioCardItem(
    card: FuturisticStudioCard,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .height(142.dp)
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .testTag("futuristic_card_${card.title.replace(" ", "_").lowercase()}"),
        shape = RoundedCornerShape(18.dp),
        color = SwissSurface,
        border = BorderStroke(1.dp, SwissBorder),
        shadowElevation = 2.dp
    ) {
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
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(11.dp))
                        .background(card.iconContainerColor.copy(alpha = 0.12f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = card.icon,
                        contentDescription = card.title,
                        tint = card.iconContainerColor,
                        modifier = Modifier.size(20.dp)
                    )
                }

                if (card.isVip) {
                    QuantumTagPill(
                        text = "PRO",
                        accentColor = SwissPrimaryBlue,
                        backgroundColor = SwissBlueWash
                    )
                } else {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        tint = SwissTextMuted,
                        modifier = Modifier.size(15.dp)
                    )
                }
            }

            Column {
                Text(
                    text = card.title,
                    fontFamily = SpaceGroteskFontFamily,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = SwissTextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = card.subtitle,
                    fontFamily = InterFontFamily,
                    fontSize = 11.5.sp,
                    color = SwissTextSecondary,
                    lineHeight = 15.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun NexoraBottomSloganBar(
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        shape = RoundedCornerShape(16.dp),
        color = SwissSurface,
        border = BorderStroke(1.dp, SwissBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(SwissPrimaryBlue)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "NEXORA — Intelligent. Minimal. Powerful.",
                    fontFamily = InterFontFamily,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = SwissTextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.width(10.dp))

            QuantumTagPill(
                text = "S.K AI TECH",
                accentColor = SwissPrimaryBlue,
                backgroundColor = SwissBlueWash
            )
        }
    }
}
