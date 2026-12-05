package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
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
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AccountTree
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Devices
import androidx.compose.material.icons.rounded.FolderSpecial
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.MovieCreation
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Sensors
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material.icons.rounded.Web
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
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
import com.example.ui.theme.Nexarvis3DBevelBorderGradient
import com.example.ui.theme.Nexarvis3DCardSurfaceGradient
import com.example.ui.theme.Nexarvis3DPrimaryGradient
import com.example.ui.theme.Nexarvis3DWhiteGlowHighlight
import com.example.ui.theme.NexarvisCyan
import com.example.ui.theme.NexarvisMutedText
import com.example.ui.theme.NexarvisPrimaryBlue
import com.example.ui.theme.NexarvisSecondaryText
import com.example.ui.theme.NexarvisSuccess
import com.example.ui.theme.NexarvisSurface
import com.example.ui.theme.NexarvisViolet
import com.example.ui.theme.NexarvisWarning
import com.example.ui.theme.NexarvisWhiteText
import com.example.ui.theme.SpaceGroteskFontFamily
import java.util.Calendar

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
        userName?.trim()?.substringBefore(" ")?.takeIf { it.isNotBlank() } ?: "Commander"
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .testTag("nexora_cosmic_brand_header"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = "NEXORA • CREATED BY S.K NEXTEAM",
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 10.5.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 1.2.sp,
                color = NexarvisCyan,
                modifier = Modifier.testTag("nexora_creator_credit_dashboard")
            )
            Text(
                text = "$greeting, $displayFirstName",
                fontFamily = SpaceGroteskFontFamily,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = NexarvisWhiteText,
                lineHeight = 30.sp
            )
            Text(
                text = "Dark-blue 3D AI command centre ready for voice & tool execution.",
                fontFamily = InterFontFamily,
                fontSize = 13.sp,
                color = NexarvisSecondaryText
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        NexoraRobotMascotView(size = 62.dp)
    }
}

@Composable
fun NexoraRobotMascotView(
    modifier: Modifier = Modifier,
    size: Dp = 62.dp
) {
    Box(
        modifier = modifier
            .size(size)
            .shadow(elevation = 12.dp, shape = RoundedCornerShape(16.dp), ambientColor = NexarvisPrimaryBlue, spotColor = NexarvisCyan)
            .clip(RoundedCornerShape(16.dp))
            .background(Nexarvis3DCardSurfaceGradient)
            .border(1.2.dp, Nexarvis3DBevelBorderGradient, RoundedCornerShape(16.dp))
            .testTag("nexora_robot_mascot"),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = this.size.width
            val h = this.size.height

            drawRoundRect(
                brush = Brush.verticalGradient(
                    colors = listOf(Color.White.copy(alpha = 0.22f), Color.Transparent),
                    startY = 0f,
                    endY = h * 0.45f
                ),
                cornerRadius = CornerRadius(14.dp.toPx(), 14.dp.toPx())
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(NexarvisCyan.copy(alpha = 0.35f), Color.Transparent),
                    center = Offset(w / 2f, h * 0.54f),
                    radius = w * 0.45f
                )
            )

            val headW = w * 0.62f
            val headH = h * 0.48f
            val left = (w - headW) / 2f
            val top = (h - headH) / 2f + h * 0.06f

            drawRoundRect(
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFF2B457A), Color(0xFF132240)),
                    startY = top,
                    endY = top + headH
                ),
                topLeft = Offset(left, top),
                size = Size(headW, headH),
                cornerRadius = CornerRadius(headH * 0.38f, headH * 0.38f)
            )
            drawRoundRect(
                brush = Brush.linearGradient(listOf(NexarvisWhiteText.copy(alpha = 0.7f), NexarvisCyan)),
                topLeft = Offset(left, top),
                size = Size(headW, headH),
                cornerRadius = CornerRadius(headH * 0.38f, headH * 0.38f),
                style = Stroke(width = 1.5.dp.toPx())
            )

            val visorW = headW * 0.74f
            val visorH = headH * 0.44f
            val visorL = (w - visorW) / 2f
            val visorT = top + (headH - visorH) / 2f
            drawRoundRect(
                color = Color(0xFF060C1A),
                topLeft = Offset(visorL, visorT),
                size = Size(visorW, visorH),
                cornerRadius = CornerRadius(visorH * 0.5f, visorH * 0.5f)
            )

            drawLine(
                color = NexarvisCyan,
                start = Offset(w / 2f, top),
                end = Offset(w / 2f, top - h * 0.14f),
                strokeWidth = 2.dp.toPx(),
                cap = StrokeCap.Round
            )
            drawCircle(color = NexarvisWhiteText, radius = 3.dp.toPx(), center = Offset(w / 2f, top - h * 0.16f))

            val eyeY = visorT + visorH * 0.5f
            drawCircle(color = NexarvisCyan, radius = 3.2.dp.toPx(), center = Offset(visorL + visorW * 0.30f, eyeY))
            drawCircle(color = NexarvisWhiteText, radius = 1.3.dp.toPx(), center = Offset(visorL + visorW * 0.30f, eyeY))
            drawCircle(color = NexarvisCyan, radius = 3.2.dp.toPx(), center = Offset(visorL + visorW * 0.70f, eyeY))
            drawCircle(color = NexarvisWhiteText, radius = 1.3.dp.toPx(), center = Offset(visorL + visorW * 0.70f, eyeY))
        }
    }
}

@Composable
fun NexoraFuturisticHeroBanner(
    promptText: String,
    onPromptChange: (String) -> Unit,
    onSubmitPrompt: (String) -> Unit,
    onNavigate: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var isPromptFocused by remember { mutableStateOf(false) }
    val borderColor by animateColorAsState(
        targetValue = if (isPromptFocused) NexarvisCyan else NexarvisPrimaryBlue.copy(alpha = 0.55f),
        animationSpec = tween(durationMillis = 180, easing = FastOutSlowInEasing),
        label = "prompt_border"
    )

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = if (isPromptFocused) 14.dp else 8.dp,
                shape = RoundedCornerShape(18.dp),
                ambientColor = NexarvisPrimaryBlue,
                spotColor = NexarvisCyan
            )
            .testTag("nexora_futuristic_hero_banner"),
        shape = RoundedCornerShape(18.dp),
        color = NexarvisSurface,
        border = BorderStroke(1.2.dp, borderColor)
    ) {
        Box(modifier = Modifier.fillMaxWidth().background(Nexarvis3DCardSurfaceGradient)) {
            Box(modifier = Modifier.fillMaxWidth().height(22.dp).background(Nexarvis3DWhiteGlowHighlight))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 58.dp)
                    .padding(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Spacer(modifier = Modifier.width(6.dp))
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = "Ask NEXARVIS",
                    tint = if (isPromptFocused) NexarvisCyan else NexarvisPrimaryBlue,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                BasicTextField(
                    value = promptText,
                    onValueChange = onPromptChange,
                    textStyle = TextStyle(
                        fontFamily = InterFontFamily,
                        color = NexarvisWhiteText,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium
                    ),
                    cursorBrush = SolidColor(NexarvisCyan),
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
                                text = "Issue a NEXARVIS command or ask AI...",
                                fontFamily = InterFontFamily,
                                fontSize = 14.sp,
                                color = NexarvisMutedText
                            )
                        }
                        innerTextField()
                    }
                )
                Spacer(modifier = Modifier.width(8.dp))
                Box(
                    modifier = Modifier
                        .defaultMinSize(minHeight = 42.dp)
                        .shadow(6.dp, RoundedCornerShape(11.dp), spotColor = NexarvisCyan)
                        .clip(RoundedCornerShape(11.dp))
                        .background(Nexarvis3DPrimaryGradient)
                        .border(1.dp, Color.White.copy(alpha = 0.35f), RoundedCornerShape(11.dp))
                        .clickable {
                            if (promptText.isNotBlank()) onSubmitPrompt(promptText) else onNavigate("nexarvis")
                        }
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                        .testTag("get_started_hero_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Text("Run", fontFamily = SpaceGroteskFontFamily, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                    }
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
    FuturisticStudioCard("NEXARVIS Core", "Voice command centre, AI tools, memory & automations", "nexarvis", Icons.Rounded.Sensors, listOf(NexarvisPrimaryBlue, NexarvisCyan), NexarvisCyan),
    FuturisticStudioCard("Chat with AI", "Instant reasoning, memory & answers", "chat", Icons.Rounded.Forum, listOf(NexarvisPrimaryBlue, NexarvisViolet), NexarvisPrimaryBlue),
    FuturisticStudioCard("Flashcard Decks", "Turn notes into active-recall 3D study cards", "flashcards", Icons.Rounded.Style, listOf(NexarvisCyan, NexarvisSuccess), NexarvisCyan),
    FuturisticStudioCard("PDF & Office Suite", "Generate PDF, Word (.docx) & spreadsheets", "office_tools", Icons.Rounded.Description, listOf(NexarvisPrimaryBlue, Color(0xFF3B82F6)), NexarvisPrimaryBlue),
    FuturisticStudioCard("Web & App Builder", "Design websites & mobile apps from prompts", "app_web_studio", Icons.Rounded.Web, listOf(NexarvisViolet, NexarvisPrimaryBlue), NexarvisViolet, isVip = true),
    FuturisticStudioCard("Code Studio", "Full-stack code generation & sandbox", "code_studio", Icons.Rounded.Terminal, listOf(NexarvisCyan, NexarvisPrimaryBlue), NexarvisCyan, isVip = true),
    FuturisticStudioCard("Project Workspace", "Organize multi-file projects & saved assets", "project_workspace", Icons.Rounded.FolderSpecial, listOf(NexarvisPrimaryBlue, NexarvisViolet), NexarvisViolet, isVip = true),
    FuturisticStudioCard("Automation Studio", "Automate device workflows & app actions", "automation_studio", Icons.Rounded.AccountTree, listOf(NexarvisSuccess, NexarvisCyan), NexarvisSuccess),
    FuturisticStudioCard("Device Control", "Camera, flashlight, volume, apps & sensors", "device_control", Icons.Rounded.Devices, listOf(NexarvisWarning, NexarvisPrimaryBlue), NexarvisWarning),
    FuturisticStudioCard("Image Generator", "Create artwork from text prompts", "image_studio", Icons.Rounded.Image, listOf(NexarvisViolet, NexarvisCyan), NexarvisViolet),
    FuturisticStudioCard("Video Generator", "Create motion scenes from text or images", "video_studio", Icons.Rounded.MovieCreation, listOf(NexarvisPrimaryBlue, NexarvisCyan), NexarvisPrimaryBlue),
    FuturisticStudioCard("Music Generator", "Compose instrumentals & tracks", "music_studio", Icons.Rounded.LibraryMusic, listOf(NexarvisCyan, NexarvisViolet), NexarvisCyan),
    FuturisticStudioCard("All Modules", "Access specialized agents in one place", "agent_mode", Icons.Rounded.Apps, listOf(NexarvisPrimaryBlue, NexarvisCyan), NexarvisPrimaryBlue)
)

@Composable
fun NexoraStudioCardsSection(
    onNavigate: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        QuantumSectionHeader(index = "02", title = "Command Modules & Studios", trailing = "${FUTURISTIC_STUDIO_CARDS.size} active")
        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(items = FUTURISTIC_STUDIO_CARDS, key = { "${it.route}_${it.title}" }) { card ->
                FuturisticStudioCardItem(card = card, onClick = { onNavigate(card.route) }, modifier = Modifier.width(182.dp))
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
    val iconBrush = Brush.linearGradient(card.gradientColors)
    Surface(
        modifier = modifier
            .height(136.dp)
            .shadow(10.dp, RoundedCornerShape(18.dp), ambientColor = card.iconContainerColor, spotColor = NexarvisPrimaryBlue)
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .testTag("futuristic_card_${card.title.replace(" ", "_").lowercase()}"),
        shape = RoundedCornerShape(18.dp),
        color = NexarvisSurface,
        border = BorderStroke(1.1.dp, Nexarvis3DBevelBorderGradient)
    ) {
        Box(modifier = Modifier.fillMaxSize().background(Nexarvis3DCardSurfaceGradient)) {
            Box(modifier = Modifier.fillMaxWidth().height(34.dp).background(Nexarvis3DWhiteGlowHighlight))
            Column(
                modifier = Modifier.fillMaxSize().padding(14.dp),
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
                            .shadow(6.dp, RoundedCornerShape(11.dp), spotColor = card.iconContainerColor)
                            .clip(RoundedCornerShape(11.dp))
                            .background(iconBrush)
                            .border(1.dp, Color.White.copy(alpha = 0.35f), RoundedCornerShape(11.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(imageVector = card.icon, contentDescription = card.title, tint = Color.White, modifier = Modifier.size(20.dp))
                    }
                    Icon(imageVector = Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, tint = NexarvisCyan, modifier = Modifier.size(18.dp))
                }
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(card.title, fontFamily = SpaceGroteskFontFamily, fontSize = 14.5.sp, fontWeight = FontWeight.Bold, color = NexarvisWhiteText, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(card.subtitle, fontFamily = InterFontFamily, fontSize = 11.5.sp, color = NexarvisSecondaryText, lineHeight = 15.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                }
            }
        }
    }
}

@Composable
fun NexoraBottomSloganBar(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.fillMaxWidth().padding(vertical = 10.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "NEXARVIS // PERSONAL AI COMMAND CENTRE",
            fontFamily = JetBrainsMonoFontFamily,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            letterSpacing = 1.sp,
            color = NexarvisMutedText
        )
    }
}
