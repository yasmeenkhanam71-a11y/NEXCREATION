package com.example.ui.screens.project

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material.icons.filled.Smartphone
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
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.material.icons.filled.Lock
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.window.Dialog
import com.example.ui.components.StudioUpgradeGateBanner
import com.example.ui.components.UpgradeNotificationDialog
import com.example.ui.theme.FuturisticGoldPrimary
import com.example.ui.theme.PrimaryIndigo
import com.example.ui.theme.SecondaryCyan
import com.example.ui.viewmodel.AuthViewModel

data class ProjectAsset(
    val id: String,
    val name: String,
    val type: String, // "Website", "Mobile App", "Code", "Chat", "Image", "Video", "Music", "Agent", "Document"
    val description: String,
    val lastUpdated: String
)

data class NexoraProject(
    val id: String,
    val title: String,
    val description: String,
    val color: Color,
    val assets: List<ProjectAsset>
)

val SAMPLE_PROJECTS = listOf(
    NexoraProject(
        id = "startup_ai",
        title = "My AI Startup",
        description = "Full product ecosystem: landing page, mobile client, brand art, promotional video & pitch deck.",
        color = Color(0xFF6366F1),
        assets = listOf(
            ProjectAsset("1", "SaaS Landing Page", "Website", "Next.js / Tailwind interactive responsive portal", "Just now"),
            ProjectAsset("2", "Android Companion App", "Mobile App", "Compose multiplatform UI with auth & payments", "2 hours ago"),
            ProjectAsset("3", "Cyberpunk Logo & Mascot", "Image", "4K resolution vector & 3D emblem", "Yesterday"),
            ProjectAsset("4", "Cinematic Teaser Trailer", "Video", "1080p 16:9 cinematic storyboard video", "2 days ago"),
            ProjectAsset("5", "Electronic Synth Anthem", "Music", "Upbeat futuristic 128 BPM soundtrack", "3 days ago"),
            ProjectAsset("6", "API Gateway & Router", "Code", "FastAPI Python backend with JWT validation", "4 days ago"),
            ProjectAsset("7", "Growth Marketing Agent", "Agent", "Autonomous social post & SEO copy generator", "5 days ago"),
            ProjectAsset("8", "Investor Pitch Deck", "Document", "Executive financial summary & market sizing", "1 week ago")
        )
    ),
    NexoraProject(
        id = "student_suite",
        title = "STEM Study Hub",
        description = "Automated physics tutor, formula solvers, study playlists & exam flashcard decks.",
        color = Color(0xFF06B6D4),
        assets = listOf(
            ProjectAsset("10", "Calculus & Mechanics Tutor", "Agent", "Socratic problem decomposition with proofs", "Today"),
            ProjectAsset("11", "Lo-Fi Deep Focus Beats", "Music", "Chill ambient study session 30 min", "Yesterday"),
            ProjectAsset("12", "Flashcard Web App", "Website", "Reactive spaced-repetition study cards", "3 days ago")
        )
    ),
    NexoraProject(
        id = "drone_vision",
        title = "Autonomous Drone Vision",
        description = "Spatial object tracking, camera vision pipeline, neural telemetry & control app.",
        color = Color(0xFF10B981),
        assets = listOf(
            ProjectAsset("20", "Computer Vision Pipeline", "Code", "OpenCV + CameraX neural frame detector", "Today"),
            ProjectAsset("21", "Pilot Telemetry HUD", "Mobile App", "Low-latency HUD with altitude & battery overlay", "Yesterday")
        )
    )
)

fun getAssetIcon(type: String): ImageVector {
    return when (type) {
        "Website" -> Icons.Default.Language
        "Mobile App" -> Icons.Default.Smartphone
        "Code" -> Icons.Default.Code
        "Chat" -> Icons.Default.Chat
        "Image" -> Icons.Default.Image
        "Video" -> Icons.Default.Movie
        "Music" -> Icons.Default.MusicNote
        "Agent" -> Icons.Default.SmartToy
        else -> Icons.Default.Description
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProjectWorkspaceScreen(
    authViewModel: AuthViewModel,
    onNavigate: (String) -> Unit,
    onBack: () -> Unit,
    onNavigateToUpgrade: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val currentUser by authViewModel.currentUser.collectAsStateWithLifecycle()
    val isUpgraded = currentUser?.isUnlimited == true || currentUser?.role == "admin"
    var showUpgradeDialog by remember { mutableStateOf(false) }

    var projects by remember { mutableStateOf(SAMPLE_PROJECTS) }
    var selectedProjectIndex by remember { mutableIntStateOf(0) }
    var selectedFilterType by remember { mutableStateOf("All") }
    var showNewProjectDialog by remember { mutableStateOf(false) }
    var newProjectTitle by remember { mutableStateOf("") }
    var newProjectDesc by remember { mutableStateOf("") }

    val activeProject = projects.getOrNull(selectedProjectIndex) ?: projects.first()

    val filteredAssets = activeProject.assets.filter { asset ->
        selectedFilterType == "All" || asset.type.equals(selectedFilterType, ignoreCase = true)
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
                            Icon(Icons.Default.Folder, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                "NEXORA Projects",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Text(
                                "${projects.size} Projects • ${activeProject.assets.size} Assets in Active Workspace",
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
                    IconButton(onClick = {
                        Toast.makeText(context, "Exporting ${activeProject.title} project bundle...", Toast.LENGTH_SHORT).show()
                    }) {
                        Icon(Icons.Default.Download, contentDescription = "Export Project", tint = Color.White)
                    }
                    IconButton(onClick = {
                        if (!isUpgraded) {
                            showUpgradeDialog = true
                        } else {
                            showNewProjectDialog = true
                        }
                    }) {
                        Icon(Icons.Default.Add, contentDescription = "New Project", tint = SecondaryCyan)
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
            // Pro Feature Upgrade Banner if not upgraded
            if (!isUpgraded) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                        .clickable { onNavigateToUpgrade() }
                        .testTag("workspace_upgrade_required_banner"),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF16192E)),
                    border = BorderStroke(1.2.dp, Brush.horizontalGradient(listOf(FuturisticGoldPrimary, SecondaryCyan)))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(FuturisticGoldPrimary.copy(alpha = 0.2f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Lock,
                                    contentDescription = null,
                                    tint = FuturisticGoldPrimary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "PRO FEATURE • WORKSPACE ALLOWED AFTER UPGRADE",
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 11.sp,
                                    color = FuturisticGoldPrimary
                                )
                                Text(
                                    text = "Creating and managing project workspaces is unlocked after upgrade. Tap to unlock full access!",
                                    fontSize = 10.5.sp,
                                    color = Color.LightGray
                                )
                            }
                        }
                        Button(
                            onClick = onNavigateToUpgrade,
                            colors = ButtonDefaults.buttonColors(containerColor = FuturisticGoldPrimary),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                        ) {
                            Text("Upgrade", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                        }
                    }
                }
            }

            // Project Selector Carousel
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp, horizontal = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(projects.size) { idx ->
                    val proj = projects[idx]
                    val isSelected = idx == selectedProjectIndex
                    Card(
                        modifier = Modifier
                            .width(220.dp)
                            .clickable { selectedProjectIndex = idx },
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSelected) Color(0xFF1E283E) else Color(0xFF111624)
                        ),
                        border = if (isSelected) androidx.compose.foundation.BorderStroke(1.5.dp, SecondaryCyan) else null
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .clip(CircleShape)
                                        .background(proj.color)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = proj.title,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    fontSize = 14.sp,
                                    maxLines = 1
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "${proj.assets.size} integrated assets",
                                fontSize = 11.sp,
                                color = SecondaryCyan
                            )
                        }
                    }
                }
            }

            // Active Project Overview Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF131A29)),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF1F2B40))
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = activeProject.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Button(
                            onClick = { onNavigate("app_web_studio") },
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryIndigo),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text("Open in Studio", fontSize = 11.sp)
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = activeProject.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.LightGray,
                        fontSize = 12.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Asset Type Filter
            val assetFilterTypes = listOf("All", "Website", "Mobile App", "Code", "Image", "Video", "Music", "Agent", "Document")
            ScrollableTabRow(
                selectedTabIndex = assetFilterTypes.indexOf(selectedFilterType).coerceAtLeast(0),
                containerColor = Color(0xFF0F1420),
                contentColor = SecondaryCyan,
                edgePadding = 12.dp
            ) {
                assetFilterTypes.forEach { type ->
                    Tab(
                        selected = selectedFilterType == type,
                        onClick = { selectedFilterType = type },
                        text = {
                            Text(
                                text = type,
                                fontSize = 12.sp,
                                fontWeight = if (selectedFilterType == type) FontWeight.Bold else FontWeight.Normal,
                                color = if (selectedFilterType == type) SecondaryCyan else Color.Gray
                            )
                        }
                    )
                }
            }

            // Assets List
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(filteredAssets) { asset ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                when (asset.type) {
                                    "Website", "Mobile App" -> onNavigate("app_web_studio")
                                    "Code" -> onNavigate("code_studio")
                                    "Image" -> onNavigate("image_studio")
                                    "Video" -> onNavigate("video_studio")
                                    "Music" -> onNavigate("music_studio")
                                    "Agent" -> onNavigate("agent_mode")
                                    else -> onNavigate("chat")
                                }
                            },
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF101624)),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF1F2B40))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(PrimaryIndigo.copy(alpha = 0.2f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = getAssetIcon(asset.type),
                                    contentDescription = null,
                                    tint = SecondaryCyan,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = asset.name,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(Color(0xFF1F293D))
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text(text = asset.type, fontSize = 9.sp, color = SecondaryCyan)
                                    }
                                }
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = asset.description,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.Gray,
                                    fontSize = 11.sp,
                                    maxLines = 1
                                )
                            }
                            Text(text = asset.lastUpdated, fontSize = 10.sp, color = Color.Gray)
                        }
                    }
                }
            }
        }
    }

    // New Project Dialog
    if (showNewProjectDialog) {
        Dialog(onDismissRequest = { showNewProjectDialog = false }) {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF161C2C))
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text("Create New NEXORA Project", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Color.White)
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = newProjectTitle,
                        onValueChange = { newProjectTitle = it },
                        placeholder = { Text("e.g. NextGen Web App") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = newProjectDesc,
                        onValueChange = { newProjectDesc = it },
                        placeholder = { Text("Description & project scope...") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        Button(
                            onClick = { showNewProjectDialog = false },
                            colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent)
                        ) {
                            Text("Cancel", color = Color.Gray)
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = {
                                if (newProjectTitle.isNotBlank()) {
                                    val newProj = NexoraProject(
                                        id = "proj_${System.currentTimeMillis()}",
                                        title = newProjectTitle.trim(),
                                        description = newProjectDesc.ifBlank { "Multi-asset AI workspace" },
                                        color = SecondaryCyan,
                                        assets = listOf(
                                            ProjectAsset("init", "Project Workspace Note", "Document", "Initial project brief & requirements", "Just now")
                                        )
                                    )
                                    projects = projects + newProj
                                    selectedProjectIndex = projects.size - 1
                                    newProjectTitle = ""
                                    newProjectDesc = ""
                                    showNewProjectDialog = false
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryIndigo)
                        ) {
                            Text("Create")
                        }
                    }
                }
            }
        }
    }

    // Upgrade Required Notification Dialog
    if (showUpgradeDialog) {
        UpgradeNotificationDialog(
            onDismiss = { showUpgradeDialog = false },
            onUpgrade = {
                showUpgradeDialog = false
                onNavigateToUpgrade()
            },
            currentCredits = currentUser?.credits ?: 0,
            maxCredits = 150,
            customReason = "Project Workspace is a Pro feature allowed after upgrade. Upgrade to NEXORA Pro now for unlimited project creation, multi-modal asset management, and cloud synchronization!"
        )
    }
}
