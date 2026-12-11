package com.example.ui.screens.create

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material.icons.filled.Smartphone
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.lazy.grid.GridItemSpan
import com.example.data.repository.AiRepository
import com.example.ui.theme.NexarvisBg
import com.example.ui.theme.NexarvisBorder
import com.example.ui.theme.NexarvisCyan
import com.example.ui.theme.NexarvisPrimaryBlue
import com.example.ui.theme.NexarvisSecondaryText
import com.example.ui.theme.NexarvisSurface
import com.example.ui.theme.NexarvisSurfaceElevated
import com.example.ui.theme.NexarvisWhiteText
import com.example.ui.theme.PrimaryIndigo
import com.example.ui.theme.SecondaryCyan

data class CreateWorkflowItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val route: String,
    val icon: ImageVector,
    val badge: String,
    val gradient: List<Color>
)

val CREATE_CENTER_ITEMS = listOf(
    CreateWorkflowItem(
        id = "prompt_generator",
        title = "AI Prompt Generator",
        subtitle = "Craft pro prompts for Image, Video, Code, Music, Chat & Study",
        route = "prompt_generator",
        icon = Icons.Default.AutoAwesome,
        badge = "Prompt Pro",
        gradient = listOf(Color(0xFF4778FF), Color(0xFF28C5F5))
    ),
    CreateWorkflowItem(
        id = "kids_learning",
        title = "Kids Learning Hub",
        subtitle = "Playable nursery rhymes audio, kids brain games & discipline habits",
        route = "kids_learning",
        icon = Icons.Default.MusicNote,
        badge = "Kids & Audio",
        gradient = listOf(Color(0xFFEC4899), Color(0xFFA855F7))
    ),
    CreateWorkflowItem(
        id = "gen_voice",
        title = "NexLive Voice",
        subtitle = "Hands-free live AI voice, personas & Camera Homework Solver",
        route = "voice_conversation",
        icon = Icons.Default.Mic,
        badge = "Live Voice",
        gradient = listOf(Color(0xFFEF4444), Color(0xFFF87171))
    ),
    CreateWorkflowItem(
        id = "build_website",
        title = "Build Website",
        subtitle = "Full-stack responsive landing pages, e-commerce, sitemaps & Tailwind",
        route = "app_web_studio",
        icon = Icons.Default.Language,
        badge = "Full-Stack",
        gradient = listOf(Color(0xFF06B6D4), Color(0xFF22D3EE))
    ),
    CreateWorkflowItem(
        id = "build_app",
        title = "Build App",
        subtitle = "Mobile Android/iOS/PWA applications with realistic phone preview",
        route = "app_web_studio",
        icon = Icons.Default.Smartphone,
        badge = "Phone Preview",
        gradient = listOf(Color(0xFF10B981), Color(0xFF34D399))
    ),
    CreateWorkflowItem(
        id = "write_code",
        title = "Write Code",
        subtitle = "Cloud IDE for React, Python, Kotlin, Rust, debug, tests & refactor",
        route = "code_studio",
        icon = Icons.Default.Code,
        badge = "Sandboxed IDE",
        gradient = listOf(Color(0xFF3B82F6), Color(0xFF60A5FA))
    ),
    CreateWorkflowItem(
        id = "create_agent",
        title = "Create Agent",
        subtitle = "Autonomous agents: Study, Coding, Research, Support & Marketing",
        route = "agent_mode",
        icon = Icons.Default.SmartToy,
        badge = "Autonomous",
        gradient = listOf(Color(0xFFF59E0B), Color(0xFFFBBF24))
    ),
    CreateWorkflowItem(
        id = "analyze_file",
        title = "Analyze File",
        subtitle = "PDF, DOCX, PPTX, XLSX, CSV, audio & code summaries and Q&A",
        route = "file_analysis",
        icon = Icons.Default.Description,
        badge = "Multimodal",
        gradient = listOf(Color(0xFF14B8A6), Color(0xFF2DD4BF))
    ),
    CreateWorkflowItem(
        id = "deep_research",
        title = "Deep Research",
        subtitle = "Autonomous multi-source research report with live web grounding",
        route = "chat",
        icon = Icons.Default.Psychology,
        badge = "Frontier",
        gradient = listOf(Color(0xFF7C3AED), Color(0xFFC084FC))
    )
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateCenterScreen(
    onNavigate: (String) -> Unit,
    onBack: () -> Unit,
    aiRepository: AiRepository? = null,
    modifier: Modifier = Modifier
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(Brush.linearGradient(listOf(NexarvisPrimaryBlue, NexarvisCyan))),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                "NEXORA AI Studio",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = NexarvisWhiteText
                            )
                            Text(
                                "Quick Tools • Teacher Mode • 10 AI Engines",
                                style = MaterialTheme.typography.bodySmall,
                                fontSize = 11.sp,
                                color = NexarvisCyan
                            )
                        }
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = NexarvisWhiteText)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = NexarvisSurface)
            )
        },
        containerColor = NexarvisBg,
        modifier = modifier
    ) { padding ->
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 156.dp),
            contentPadding = PaddingValues(start = 16.dp, top = 14.dp, end = 16.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .consumeWindowInsets(padding)
        ) {
            // 1. New 100% Local Quick Tools Section
            item(span = { GridItemSpan(maxLineSpan) }) {
                StudioQuickToolsSection()
            }

            // 2. Teacher Mode Studio (Question Paper Generator & AI Answer Sheet Grader)
            item(span = { GridItemSpan(maxLineSpan) }) {
                StudioTeacherModeSection(aiRepository = aiRepository)
            }

            // 2. Existing Generative AI Tools Section Header
            item(span = { GridItemSpan(maxLineSpan) }) {
                Column(modifier = Modifier.padding(top = 8.dp, bottom = 2.dp)) {
                    Text(
                        text = "GENERATIVE AI STUDIO",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = NexarvisCyan,
                        letterSpacing = 0.8.sp
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "What would you like to create today?",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = NexarvisWhiteText
                    )
                }
            }

            // 3. All 10 Existing Generative AI Workflow Cards (Preserved Intact)
            items(CREATE_CENTER_ITEMS) { item ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(160.dp)
                        .clickable { onNavigate(item.route) }
                        .testTag("create_item_${item.id}"),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = NexarvisSurface),
                    border = BorderStroke(1.dp, NexarvisBorder)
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
                            verticalAlignment = Alignment.Top
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Brush.linearGradient(item.gradient)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(item.icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(22.dp))
                            }

                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(NexarvisSurfaceElevated)
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = item.badge,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = NexarvisCyan
                                )
                            }
                        }

                        Column {
                            Text(
                                text = item.title,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = NexarvisWhiteText
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = item.subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                fontSize = 11.sp,
                                color = NexarvisSecondaryText,
                                maxLines = 2
                            )
                        }
                    }
                }
            }
        }
    }
}

