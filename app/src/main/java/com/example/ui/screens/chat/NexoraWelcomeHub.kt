package com.example.ui.screens.chat

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.NorthEast
import androidx.compose.material.icons.filled.NotificationsNone
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ai.NexoraIntelligenceMode
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.NexarvisBg
import com.example.ui.theme.NexarvisBorder
import com.example.ui.theme.NexarvisCyan
import com.example.ui.theme.NexarvisPrimaryBlue
import com.example.ui.theme.NexarvisPrimaryBlueDark
import com.example.ui.theme.NexarvisSecondaryText
import com.example.ui.theme.NexarvisSuccess
import com.example.ui.theme.NexarvisSurface
import com.example.ui.theme.NexarvisSurfaceElevated
import com.example.ui.theme.NexarvisViolet
import com.example.ui.theme.NexarvisWarning
import com.example.ui.theme.NexarvisWhiteText
import com.example.ui.theme.SpaceGroteskFontFamily

/**
 * Observes live device network connectivity so NEXORA displays an honest Online/Offline status.
 */
@Composable
fun rememberNetworkOnlineState(context: Context): State<Boolean> {
    val state = remember {
        mutableStateOf(checkNetworkAvailable(context))
    }
    DisposableEffect(context) {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
        if (cm == null) {
            onDispose {}
        } else {
            val callback = object : ConnectivityManager.NetworkCallback() {
                override fun onAvailable(network: Network) {
                    state.value = true
                }

                override fun onLost(network: Network) {
                    state.value = checkNetworkAvailable(context)
                }
            }
            try {
                cm.registerDefaultNetworkCallback(callback)
            } catch (_: Exception) {
                state.value = checkNetworkAvailable(context)
            }
            onDispose {
                try {
                    cm.unregisterNetworkCallback(callback)
                } catch (_: Exception) {
                }
            }
        }
    }
    return state
}

private fun checkNetworkAvailable(context: Context): Boolean {
    return try {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return true
        val active = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(active) ?: return false
        caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    } catch (_: Exception) {
        true
    }
}

/**
 * Segmented [ AI CHAT ] [ AI REASONING ] mode selector placed directly above the message composer.
 */
@Composable
fun NexoraModeSelectorBar(
    activeMode: NexoraIntelligenceMode,
    onSelectMode: (NexoraIntelligenceMode) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("nexora_mode_selector"),
        shape = RoundedCornerShape(50),
        color = com.example.ui.theme.NexoraStudioSurfaceLow,
        border = BorderStroke(1.dp, com.example.ui.theme.NexoraStudioBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(3.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val isChat = activeMode == NexoraIntelligenceMode.AI_CHAT
            val isReasoning = activeMode == NexoraIntelligenceMode.AI_REASONING

            // [ AI CHAT ] Segment
            Box(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 36.dp)
                    .clip(RoundedCornerShape(50))
                    .background(
                        if (isChat) com.example.ui.theme.NexoraStudioSurfaceLowest else Color.Transparent
                    )
                    .border(
                        width = if (isChat) 1.dp else 0.dp,
                        color = if (isChat) com.example.ui.theme.NexoraStudioBorder else Color.Transparent,
                        shape = RoundedCornerShape(50)
                    )
                    .clickable { onSelectMode(NexoraIntelligenceMode.AI_CHAT) }
                    .testTag("mode_ai_chat_btn"),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = "AI Chat Mode",
                        tint = if (isChat) com.example.ui.theme.NexoraBurgundy else com.example.ui.theme.NexoraInkMuted,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "AI CHAT",
                        fontFamily = com.example.ui.theme.SpaceMonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        letterSpacing = 0.6.sp,
                        color = if (isChat) com.example.ui.theme.NexoraInk else com.example.ui.theme.NexoraInkMuted
                    )
                }
            }

            // [ AI REASONING ] Segment
            Box(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 36.dp)
                    .clip(RoundedCornerShape(50))
                    .background(
                        if (isReasoning) com.example.ui.theme.NexoraStudioSurfaceLowest else Color.Transparent
                    )
                    .border(
                        width = if (isReasoning) 1.dp else 0.dp,
                        color = if (isReasoning) com.example.ui.theme.NexoraOceanBlue.copy(alpha = 0.45f) else Color.Transparent,
                        shape = RoundedCornerShape(50)
                    )
                    .clickable { onSelectMode(NexoraIntelligenceMode.AI_REASONING) }
                    .testTag("mode_ai_reasoning_btn"),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Psychology,
                        contentDescription = "AI Reasoning Mode",
                        tint = if (isReasoning) com.example.ui.theme.NexoraOceanBlue else com.example.ui.theme.NexoraInkMuted,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "AI REASONING",
                        fontFamily = com.example.ui.theme.SpaceMonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        letterSpacing = 0.6.sp,
                        color = if (isReasoning) com.example.ui.theme.NexoraInk else com.example.ui.theme.NexoraInkMuted
                    )
                }
            }
        }
    }
}

private data class NexoraPopularBot(
    val title: String,
    val subtitle: String,
    val prompt: String,
    val icon: ImageVector,
    val accent: Color,
    val mode: NexoraIntelligenceMode
)

/**
 * NEXORA Command Centre Welcome Hub matching the attached futuristic dark obsidian-blue design:
 * Greeting header, NEXORA Pro mascot banner, asymmetric "Suggest for you" bento cards,
 * "Popular bots" grid, and glowing "Start New Chat" CTA.
 */
@Composable
fun NexoraWelcomeHub(
    userName: String?,
    isOnline: Boolean,
    onUpgradeClick: () -> Unit,
    onOpenModels: () -> Unit,
    onStartReasoningPrompt: (String) -> Unit,
    onStartChatPrompt: (String) -> Unit,
    onSearchByImage: () -> Unit,
    onStartFreshChat: () -> Unit,
    onOpenDrawer: () -> Unit,
    modifier: Modifier = Modifier
) {
    val displayFirstName = remember(userName) {
        userName?.trim()?.substringBefore(" ")?.takeIf { it.isNotBlank() } ?: "Explorer"
    }

    val popularBots = remember {
        listOf(
            NexoraPopularBot(
                title = "Prompt Expert",
                subtitle = "Craft precision prompts & structured workflows with NEXORA.",
                prompt = "Act as a Prompt Expert. Help me design a high-precision structured prompt for a complex research and coding task.",
                icon = Icons.Default.AutoAwesome,
                accent = NexarvisCyan,
                mode = NexoraIntelligenceMode.AI_CHAT
            ),
            NexoraPopularBot(
                title = "Idea Sparta",
                subtitle = "Strategic brainstormer for product, startup & architecture ideas.",
                prompt = "Act as Idea Sparta. Compare 3 high-leverage startup or app product concepts with trade-offs and a 30-day execution roadmap.",
                icon = Icons.Default.Lightbulb,
                accent = NexarvisViolet,
                mode = NexoraIntelligenceMode.AI_REASONING
            ),
            NexoraPopularBot(
                title = "NEXORA Analyst",
                subtitle = "Deep first-principles analysis, math & decision verification.",
                prompt = "Analyze the key trade-offs between monolithic and microservices architectures for a fast-growing mobile platform.",
                icon = Icons.Default.Psychology,
                accent = NexarvisPrimaryBlue,
                mode = NexoraIntelligenceMode.AI_REASONING
            ),
            NexoraPopularBot(
                title = "Code Architect",
                subtitle = "Debug errors, optimize algorithms & build clean systems.",
                prompt = "Design a clean, resilient offline-first repository pattern in Kotlin with coroutines and explain potential edge cases.",
                icon = Icons.Default.Code,
                accent = NexarvisSuccess,
                mode = NexoraIntelligenceMode.AI_REASONING
            )
        )
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(NexarvisBg)
    ) {
        // Ambient cobalt/cyan aura glow matching the reference aesthetic
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(NexarvisPrimaryBlue.copy(alpha = 0.14f), Color.Transparent),
                    center = Offset(size.width * 0.18f, size.height * 0.08f),
                    radius = size.width * 0.72f
                ),
                radius = size.width * 0.72f,
                center = Offset(size.width * 0.18f, size.height * 0.08f)
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(NexarvisCyan.copy(alpha = 0.10f), Color.Transparent),
                    center = Offset(size.width * 0.88f, size.height * 0.78f),
                    radius = size.width * 0.65f
                ),
                radius = size.width * 0.65f,
                center = Offset(size.width * 0.88f, size.height * 0.78f)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // 1. Greeting Header Row ("Hello <Name>" + status + circular notification icon)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.linearGradient(
                                        listOf(NexarvisPrimaryBlue, NexarvisCyan)
                                    )
                                )
                                .border(1.5.dp, Color.White.copy(alpha = 0.25f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Person,
                                contentDescription = "User Avatar",
                                tint = Color.White,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Hello $displayFirstName",
                                fontFamily = SpaceGroteskFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 19.sp,
                                color = NexarvisWhiteText
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(7.dp)
                                        .clip(CircleShape)
                                        .background(if (isOnline) NexarvisSuccess else NexarvisWarning)
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = if (isOnline) "NEXORA Command Centre • Online" else "NEXORA • Offline Mode",
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 10.sp,
                                    color = NexarvisSecondaryText
                                )
                            }
                        }
                    }

                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(NexarvisSurface)
                            .border(1.dp, NexarvisBorder, CircleShape)
                            .clickable { onOpenDrawer() }
                            .testTag("hub_notifications_btn"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.NotificationsNone,
                            contentDescription = "Open NEXORA History",
                            tint = NexarvisWhiteText,
                            modifier = Modifier.size(21.dp)
                        )
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(top = 10.dp, end = 11.dp)
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFFF647C))
                        )
                    }
                }

                // 2. NEXORA Pro Hero Banner with 3D Robot Mascot
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 148.dp)
                        .testTag("nexora_pro_hero_card"),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = NexarvisSurface),
                    border = BorderStroke(
                        1.dp,
                        Brush.linearGradient(
                            listOf(
                                NexarvisPrimaryBlue.copy(alpha = 0.55f),
                                NexarvisCyan.copy(alpha = 0.35f),
                                NexarvisBorder
                            )
                        )
                    )
                ) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        // Subtle flowing cyan wave accent along card floor
                        Canvas(
                            modifier = Modifier
                                .matchParentSize()
                        ) {
                            val wavePath = Path().apply {
                                moveTo(0f, size.height * 0.78f)
                                cubicTo(
                                    size.width * 0.28f, size.height * 0.58f,
                                    size.width * 0.62f, size.height * 1.02f,
                                    size.width, size.height * 0.72f
                                )
                                lineTo(size.width, size.height)
                                lineTo(0f, size.height)
                                close()
                            }
                            drawPath(
                                path = wavePath,
                                brush = Brush.horizontalGradient(
                                    listOf(
                                        NexarvisPrimaryBlue.copy(alpha = 0.24f),
                                        NexarvisCyan.copy(alpha = 0.26f),
                                        NexarvisViolet.copy(alpha = 0.18f)
                                    )
                                )
                            )
                            val strokePath = Path().apply {
                                moveTo(0f, size.height * 0.78f)
                                cubicTo(
                                    size.width * 0.28f, size.height * 0.58f,
                                    size.width * 0.62f, size.height * 1.02f,
                                    size.width, size.height * 0.72f
                                )
                            }
                            drawPath(
                                path = strokePath,
                                brush = Brush.horizontalGradient(
                                    listOf(NexarvisPrimaryBlue, NexarvisCyan)
                                ),
                                style = Stroke(width = 2.dp.toPx())
                            )
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 18.dp, top = 18.dp, bottom = 18.dp, end = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "NEXORA Pro",
                                    fontFamily = SpaceGroteskFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 19.sp,
                                    color = NexarvisWhiteText
                                )
                                Text(
                                    text = "Unlock NEXORA AI Chat, Deep Reasoning & all frontier tools",
                                    fontFamily = InterFontFamily,
                                    fontSize = 12.sp,
                                    lineHeight = 17.sp,
                                    color = NexarvisSecondaryText
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Button(
                                    onClick = onUpgradeClick,
                                    shape = RoundedCornerShape(50),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = NexarvisPrimaryBlue,
                                        contentColor = Color.White
                                    ),
                                    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 9.dp),
                                    modifier = Modifier
                                        .heightIn(min = 38.dp)
                                        .testTag("nexora_pro_upgrade_btn")
                                ) {
                                    Text(
                                        text = "Upgrade plan",
                                        fontFamily = InterFontFamily,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 12.5.sp
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.width(8.dp))

                            Image(
                                painter = painterResource(id = R.drawable.img_nexora_mascot),
                                contentDescription = "NEXORA AI Mascot",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(116.dp)
                                    .clip(RoundedCornerShape(20.dp))
                                    .border(1.dp, NexarvisCyan.copy(alpha = 0.25f), RoundedCornerShape(20.dp))
                            )
                        }
                    }
                }

                // 3. "Suggest for you" Asymmetric Bento Grid
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Suggest for you",
                        fontFamily = SpaceGroteskFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp,
                        color = NexarvisWhiteText
                    )
                    Text(
                        text = "See All",
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 12.5.sp,
                        color = NexarvisSecondaryText,
                        modifier = Modifier
                            .clickable { onOpenModels() }
                            .padding(horizontal = 6.dp, vertical = 4.dp)
                            .testTag("hub_see_all_suggestions")
                    )
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Min),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Left Tall Deep Burgundy Editorial Feature Card
                    Box(
                        modifier = Modifier
                            .weight(1.06f)
                            .fillMaxHeight()
                            .heightIn(min = 204.dp)
                            .clip(RoundedCornerShape(22.dp))
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(
                                        com.example.ui.theme.NexoraBurgundy,
                                        com.example.ui.theme.NexoraBurgundyContainer
                                    )
                                )
                            )
                            .border(
                                1.dp,
                                com.example.ui.theme.NexoraBurgundyTint.copy(alpha = 0.35f),
                                RoundedCornerShape(22.dp)
                            )
                            .clickable {
                                onStartReasoningPrompt(
                                    "Design and explain an optimal algorithm for a real-world high-throughput problem, including complexity analysis and clean implementation."
                                )
                            }
                            .padding(16.dp)
                            .testTag("hub_featured_reasoning_card")
                    ) {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.18f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Psychology,
                                    contentDescription = "AI Reasoning",
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                            }

                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Text(
                                    text = "Generate complex algorithms and clean code with ease.",
                                    fontFamily = InterFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 13.5.sp,
                                    lineHeight = 19.sp,
                                    color = Color.White
                                )
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = Color.White.copy(alpha = 0.22f),
                                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.28f))
                                ) {
                                    Text(
                                        text = "Start now",
                                        fontFamily = InterFontFamily,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 12.sp,
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp)
                                    )
                                }
                            }
                        }
                    }

                    // Right Stacked Action Cards ("Search by image" + "Start new chat")
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        NexoraQuickBentoCard(
                            icon = Icons.Default.Image,
                            title = "Search by\nimage",
                            testTag = "hub_search_by_image_card",
                            onClick = onSearchByImage,
                            modifier = Modifier.weight(1f)
                        )
                        NexoraQuickBentoCard(
                            icon = Icons.Default.ChatBubbleOutline,
                            title = "Start new\nchat",
                            testTag = "hub_start_new_chat_card",
                            onClick = onStartFreshChat,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // 4. "Popular bots" 2-Column Section
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Popular bots",
                        fontFamily = SpaceGroteskFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp,
                        color = NexarvisWhiteText
                    )
                    Text(
                        text = "See All",
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 12.5.sp,
                        color = NexarvisSecondaryText,
                        modifier = Modifier
                            .clickable { onOpenModels() }
                            .padding(horizontal = 6.dp, vertical = 4.dp)
                    )
                }

                popularBots.chunked(2).forEach { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        pair.forEach { bot ->
                            Card(
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable {
                                        if (bot.mode == NexoraIntelligenceMode.AI_REASONING) {
                                            onStartReasoningPrompt(bot.prompt)
                                        } else {
                                            onStartChatPrompt(bot.prompt)
                                        }
                                    }
                                    .testTag("popular_bot_${bot.title.lowercase().replace(" ", "_")}"),
                                shape = RoundedCornerShape(20.dp),
                                colors = CardDefaults.cardColors(containerColor = NexarvisSurface),
                                border = BorderStroke(1.dp, NexarvisBorder)
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .clip(CircleShape)
                                            .background(NexarvisSurfaceElevated)
                                            .border(1.dp, bot.accent.copy(alpha = 0.4f), CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = bot.icon,
                                            contentDescription = bot.title,
                                            tint = bot.accent,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                    Text(
                                        text = bot.title,
                                        fontFamily = SpaceGroteskFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.5.sp,
                                        color = NexarvisWhiteText,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = bot.subtitle,
                                        fontFamily = InterFontFamily,
                                        fontSize = 11.5.sp,
                                        lineHeight = 16.sp,
                                        color = NexarvisSecondaryText,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }

                // 5. Full-width Deep Burgundy Editorial CTA Pill ("Start New Thread →")
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .clip(RoundedCornerShape(50))
                        .background(com.example.ui.theme.NexoraBurgundy)
                        .clickable { onStartFreshChat() }
                        .testTag("hub_primary_start_chat_cta"),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "Start New Chat",
                            fontFamily = SpaceGroteskFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = "Start New Chat",
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))
            }
        }
    }
}

@Composable
private fun NexoraQuickBentoCard(
    icon: ImageVector,
    title: String,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 96.dp)
            .clickable { onClick() }
            .testTag(testTag),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = NexarvisSurface),
        border = BorderStroke(1.dp, NexarvisBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(NexarvisSurfaceElevated),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = NexarvisWhiteText,
                    modifier = Modifier.size(17.dp)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Text(
                    text = title,
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.5.sp,
                    lineHeight = 18.sp,
                    color = NexarvisWhiteText
                )
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(NexarvisPrimaryBlue),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.NorthEast,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(15.dp)
                    )
                }
            }
        }
    }
}
