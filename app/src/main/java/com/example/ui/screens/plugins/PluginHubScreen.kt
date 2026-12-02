package com.example.ui.screens.plugins

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Power
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.QuestionAnswer
import androidx.compose.material.icons.filled.Route
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.ui.theme.PrimaryIndigo
import com.example.ui.theme.SecondaryCyan

data class NexoraPlugin(
    val id: String,
    val name: String,
    val category: String,
    val description: String,
    val provider: String,
    val icon: ImageVector,
    val capabilities: List<String>,
    val permissions: List<String>,
    var isConnected: Boolean,
    val endpointStatus: String = "ACTIVE"
)

val PLUGIN_CATEGORIES = listOf(
    "All", "AI Models", "Image AI", "Video AI", "Music AI", "Voice AI",
    "Coding AI", "Search", "Research", "Education", "Productivity",
    "Design", "Automation", "Storage", "Communication", "Developer Tools"
)

val INITIAL_PLUGINS = listOf(
    NexoraPlugin(
        id = "gemini_nano_banana",
        name = "Nexora Smart AI Image",
        category = "Image AI",
        description = "Photorealistic 1K rendering, sharp typography, HDR lighting & prompt-aligned visual concepts.",
        provider = "Nexora Smart AI",
        icon = Icons.Default.Image,
        capabilities = listOf("Text-to-Image", "1:1 Aspect Ratio", "1K Resolution", "Multimodal Text+Image"),
        permissions = listOf("Generate Images", "Internet Access"),
        isConnected = true
    ),
    NexoraPlugin(
        id = "veo_2",
        name = "Nexora Cinematic Video",
        category = "Video AI",
        description = "High-definition 1080p 60fps video generation with cinematic camera pan and dolly controls.",
        provider = "Nexora Video Foundation",
        icon = Icons.Default.Movie,
        capabilities = listOf("Text-to-Video", "Image-to-Video", "Cinematic Motion", "Subtitles"),
        permissions = listOf("Generate Video", "Internet Access", "Write Files"),
        isConnected = true
    ),
    NexoraPlugin(
        id = "lyria_music",
        name = "Nexora Neural Audio",
        category = "Music AI",
        description = "Generates studio-grade instrumental tracks, lo-fi beats, synthwave and ambient soundscapes.",
        provider = "Nexora Audio Lab",
        icon = Icons.Default.MusicNote,
        capabilities = listOf("Text-to-Music", "Lyrics Generation", "Lo-Fi Beats", "WAV Render"),
        permissions = listOf("Generate Audio", "Write Files"),
        isConnected = true
    ),
    NexoraPlugin(
        id = "claude_adapter",
        name = "Anthropic Claude Adapter",
        category = "AI Models",
        description = "Connects Claude 3.7 Sonnet & Opus for complex code refactoring and hybrid reasoning.",
        provider = "Anthropic PBC",
        icon = Icons.Default.Psychology,
        capabilities = listOf("Thinking Budget", "Extended 200K Context", "Artifacts"),
        permissions = listOf("Read Files", "Write Files", "External API Access"),
        isConnected = true
    ),
    NexoraPlugin(
        id = "code_sandbox_v8",
        name = "V8 Cloud Code Sandbox",
        category = "Coding AI",
        description = "Safe, isolated cloud execution environment for Node.js, Python 3.12, TypeScript and Rust.",
        provider = "NEXORA Runtime",
        icon = Icons.Default.Code,
        capabilities = listOf("Cloud Shell", "AST Validation", "Unit Testing", "Linting"),
        permissions = listOf("Execute Code", "Read Files"),
        isConnected = true
    ),
    NexoraPlugin(
        id = "google_grounding",
        name = "Nexora Real-Time Search",
        category = "Search",
        description = "Grounds chat responses with live web search results, verifiable sources and citations.",
        provider = "Nexora Search Index",
        icon = Icons.Default.Search,
        capabilities = listOf("Real-Time Facts", "Source Attribution", "URL Deep Links"),
        permissions = listOf("Internet Access"),
        isConnected = true
    ),
    NexoraPlugin(
        id = "deep_research",
        name = "Autonomous Deep Research",
        category = "Research",
        description = "Multi-step academic and scientific investigation pipeline generating 20-page structured reports.",
        provider = "NEXORA Research Engine",
        icon = Icons.Default.Description,
        capabilities = listOf("Multi-Source Synthesis", "Fact Verification", "PDF Report Export"),
        permissions = listOf("Internet Access", "Write Files", "Access Project"),
        isConnected = true
    ),
    NexoraPlugin(
        id = "stem_socratic",
        name = "STEM Socratic Tutor",
        category = "Education",
        description = "Guided learning assistant providing step-by-step mathematical proofs and interactive quizzes.",
        provider = "NEXORA Education",
        icon = Icons.Default.School,
        capabilities = listOf("Formula Solver", "Quiz Generation", "Flashcards", "Concept Maps"),
        permissions = listOf("Read Files", "Access Project"),
        isConnected = true
    ),
    NexoraPlugin(
        id = "cloud_vault_storage",
        name = "Encrypted Vault Storage",
        category = "Storage",
        description = "Zero-knowledge end-to-end encrypted storage for code artifacts, media generations and notes.",
        provider = "NEXORA Cloud",
        icon = Icons.Default.Storage,
        capabilities = listOf("AES-256 GCM", "Cloud Sync", "Offline Caching"),
        permissions = listOf("Read Files", "Write Files"),
        isConnected = true
    ),
    NexoraPlugin(
        id = "webhook_automation",
        name = "Zapier / Webhook Dispatcher",
        category = "Automation",
        description = "Trigger webhooks, send Slack/Discord notifications, or deploy code to GitHub automatically.",
        provider = "NEXORA Integrations",
        icon = Icons.Default.Extension,
        capabilities = listOf("REST Webhooks", "GitHub Commits", "Event Listeners"),
        permissions = listOf("Internet Access", "External API Access"),
        isConnected = false
    )
)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun PluginHubScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var plugins by remember { mutableStateOf(INITIAL_PLUGINS) }
    var selectedCategory by remember { mutableStateOf("All") }
    var searchQuery by remember { mutableStateOf("") }
    var selectedPluginForDetails by remember { mutableStateOf<NexoraPlugin?>(null) }
    var showRouterTab by remember { mutableStateOf(false) }

    val filteredPlugins = plugins.filter { p ->
        (selectedCategory == "All" || p.category.equals(selectedCategory, ignoreCase = true)) &&
                (searchQuery.isBlank() || p.name.contains(searchQuery, ignoreCase = true) || p.description.contains(searchQuery, ignoreCase = true))
    }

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
                            Icon(Icons.Default.Extension, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                "NEXORA Plugin Hub",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Text(
                                "${plugins.count { it.isConnected }} Active Plugins • Model Router Connected",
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
                actions = {
                    IconButton(onClick = { showRouterTab = !showRouterTab }) {
                        Icon(
                            Icons.Default.Route,
                            contentDescription = "Model Router",
                            tint = if (showRouterTab) SecondaryCyan else Color.White
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF0D111A))
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(Color(0xFF080B12))
        ) {
            // Intelligent Model Router Banner if toggled
            AnimatedVisibility(visible = showRouterTab) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF111827)),
                    border = androidx.compose.foundation.BorderStroke(1.dp, SecondaryCyan.copy(alpha = 0.5f))
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Route, contentDescription = null, tint = SecondaryCyan, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                "INTELLIGENT MODEL ROUTER",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = SecondaryCyan
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            "NEXORA analyzes incoming user requests dynamically and automatically routes to the best engine:\n" +
                                    "• Image Prompts → Nexora Smart AI Image\n" +
                                    "• Video Requests → Nexora Cinematic Video (Fallback: Animated Canvas)\n" +
                                    "• Coding Inquiries → NEXORA Code IDE & Claude Adapter\n" +
                                    "• Web Research → Nexora Web Grounding & Deep Research",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.LightGray,
                            fontSize = 11.sp,
                            lineHeight = 16.sp
                        )
                    }
                }
            }

            // Search bar
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search plugins, providers or capabilities...") },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                shape = RoundedCornerShape(12.dp),
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = Color.Gray) },
                colors = androidx.compose.material3.OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = SecondaryCyan,
                    unfocusedBorderColor = Color(0xFF263044)
                ),
                singleLine = true
            )

            // Category Filter Strip
            ScrollableTabRow(
                selectedTabIndex = PLUGIN_CATEGORIES.indexOf(selectedCategory).coerceAtLeast(0),
                containerColor = Color(0xFF0F1420),
                contentColor = SecondaryCyan,
                edgePadding = 12.dp
            ) {
                PLUGIN_CATEGORIES.forEach { category ->
                    Tab(
                        selected = selectedCategory == category,
                        onClick = { selectedCategory = category },
                        text = {
                            Text(
                                text = category,
                                fontSize = 12.sp,
                                fontWeight = if (selectedCategory == category) FontWeight.Bold else FontWeight.Normal,
                                color = if (selectedCategory == category) SecondaryCyan else Color.Gray
                            )
                        }
                    )
                }
            }

            // Plugin List
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(filteredPlugins) { plugin ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { selectedPluginForDetails = plugin },
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF101624)),
                        border = androidx.compose.foundation.BorderStroke(
                            1.dp,
                            if (plugin.isConnected) SecondaryCyan.copy(alpha = 0.35f) else Color(0xFF1E2838)
                        )
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(42.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (plugin.isConnected) SecondaryCyan.copy(alpha = 0.15f) else Color(0xFF1F2937)
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = plugin.icon,
                                        contentDescription = null,
                                        tint = if (plugin.isConnected) SecondaryCyan else Color.Gray,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = plugin.name,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(4.dp))
                                                .background(
                                                    if (plugin.isConnected) Color(0xFF065F46) else Color(0xFF374151)
                                                )
                                                .padding(horizontal = 6.dp, vertical = 2.dp)
                                        ) {
                                            Text(
                                                text = if (plugin.isConnected) "ACTIVE" else "STANDBY",
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (plugin.isConnected) Color(0xFF34D399) else Color.LightGray
                                            )
                                        }
                                    }
                                    Text(
                                        text = "${plugin.provider} • ${plugin.category}",
                                        style = MaterialTheme.typography.bodySmall,
                                        fontSize = 11.sp,
                                        color = Color.Gray
                                    )
                                }

                                // Connect / Disconnect button
                                Button(
                                    onClick = {
                                        val idx = plugins.indexOfFirst { it.id == plugin.id }
                                        if (idx != -1) {
                                            val updated = plugins.toMutableList()
                                            updated[idx] = updated[idx].copy(isConnected = !updated[idx].isConnected)
                                            plugins = updated
                                            Toast.makeText(
                                                context,
                                                if (updated[idx].isConnected) "Connected ${plugin.name}" else "Disconnected ${plugin.name}",
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (plugin.isConnected) Color(0xFF1E293B) else PrimaryIndigo
                                    ),
                                    shape = RoundedCornerShape(8.dp),
                                    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                                ) {
                                    Text(
                                        text = if (plugin.isConnected) "Disconnect" else "Connect",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (plugin.isConnected) Color.LightGray else Color.White
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            Text(
                                text = plugin.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFF94A3B8),
                                fontSize = 12.sp
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            // Capabilities chips
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                plugin.capabilities.forEach { cap ->
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(Color(0xFF172033))
                                            .padding(horizontal = 8.dp, vertical = 4.dp)
                                    ) {
                                        Text(text = cap, fontSize = 10.sp, color = SecondaryCyan, fontWeight = FontWeight.Medium)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Plugin Detail & Permissions Dialog
    selectedPluginForDetails?.let { plugin ->
        Dialog(onDismissRequest = { selectedPluginForDetails = null }) {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF121826)),
                border = androidx.compose.foundation.BorderStroke(1.dp, SecondaryCyan.copy(alpha = 0.5f))
            ) {
                Column(
                    modifier = Modifier
                        .padding(20.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(SecondaryCyan.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(plugin.icon, contentDescription = null, tint = SecondaryCyan)
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(plugin.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Color.White)
                            Text(plugin.provider, style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    Text(plugin.description, style = MaterialTheme.typography.bodyMedium, color = Color.LightGray)

                    Spacer(modifier = Modifier.height(16.dp))
                    Text("SECURE PERMISSIONS GRANTED:", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = SecondaryCyan)
                    Spacer(modifier = Modifier.height(8.dp))

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        plugin.permissions.forEach { perm ->
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Security, contentDescription = null, tint = Color(0xFF10B981), modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(perm, fontSize = 12.sp, color = Color.White)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Zero private keys exposed to client. Credentials managed securely on backend.", fontSize = 10.sp, color = Color.Gray)

                    Spacer(modifier = Modifier.height(20.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        Button(
                            onClick = { selectedPluginForDetails = null },
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryIndigo),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("Done")
                        }
                    }
                }
            }
        }
    }
}
