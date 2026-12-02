package com.example.ui.screens.create

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
        id = "gen_image",
        title = "Generate Image",
        subtitle = "Text-to-image, inpainting, style transfer & 4K upscaling",
        route = "image_studio",
        icon = Icons.Default.Image,
        badge = "Nexora Image",
        gradient = listOf(Color(0xFF6366F1), Color(0xFF818CF8))
    ),
    CreateWorkflowItem(
        id = "gen_video",
        title = "Generate Video",
        subtitle = "Text & image to 1080p 60fps cinematic video, camera pans & dolly",
        route = "video_studio",
        icon = Icons.Default.Movie,
        badge = "Nexora Video",
        gradient = listOf(Color(0xFF8B5CF6), Color(0xFFA78BFA))
    ),
    CreateWorkflowItem(
        id = "gen_music",
        title = "Generate Music",
        subtitle = "Full songs, lo-fi beats, synthwave, background stems & lyrics",
        route = "music_studio",
        icon = Icons.Default.MusicNote,
        badge = "Nexora Music Studio",
        gradient = listOf(Color(0xFFEC4899), Color(0xFFF472B6))
    ),
    CreateWorkflowItem(
        id = "gen_voice",
        title = "Generate Voice",
        subtitle = "Text-to-speech, real-time voice conversation & audio transcription",
        route = "voice_conversation",
        icon = Icons.Default.Mic,
        badge = "Multi-Voice",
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
                                .clip(RoundedCornerShape(8.dp))
                                .background(Brush.linearGradient(listOf(PrimaryIndigo, SecondaryCyan))),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                "NEXORA Create Center",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Text(
                                "Start Any Generative Workflow • 10 Creation Engines",
                                style = MaterialTheme.typography.bodySmall,
                                fontSize = 11.sp,
                                color = SecondaryCyan
                            )
                        }
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF0C101A))
            )
        },
        containerColor = Color(0xFF07090F),
        modifier = modifier
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .consumeWindowInsets(padding)
                .padding(16.dp)
        ) {
            Text(
                text = "WHAT WOULD YOU LIKE TO CREATE TODAY?",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                letterSpacing = 0.5.sp
            )
            Spacer(modifier = Modifier.height(12.dp))

            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 160.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(CREATE_CENTER_ITEMS) { item ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(160.dp)
                            .clickable { onNavigate(item.route) }
                            .testTag("create_item_${item.id}"),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF101625)),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF1E283E))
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
                                        .background(Color(0xFF1A2338))
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = item.badge,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = SecondaryCyan
                                    )
                                }
                            }

                            Column {
                                Text(
                                    text = item.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                                Spacer(modifier = Modifier.height(3.dp))
                                Text(
                                    text = item.subtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    fontSize = 11.sp,
                                    color = Color(0xFF94A3B8),
                                    maxLines = 2
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
