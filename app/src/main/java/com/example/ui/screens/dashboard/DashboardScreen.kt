package com.example.ui.screens.dashboard

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AltRoute
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Engineering
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Functions
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShowChart
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.components.NexoraBottomSloganBar
import com.example.ui.components.NexoraCosmicBrandHeader
import com.example.ui.components.NexoraDrawerSheetContent
import com.example.ui.components.NexoraFoldedNMark
import com.example.ui.components.NexoraFuturisticAuthDashboardCard
import com.example.ui.components.NexoraFuturisticHeroBanner
import com.example.ui.components.NexoraStudioCardsSection
import com.example.ui.components.QuantumBottomNavBar
import com.example.ui.components.QuantumNavigationRail
import com.example.ui.components.QuantumSectionHeader
import com.example.ui.components.QuantumWindowSize
import com.example.ui.components.quantumWindowSizeForWidth
import com.example.ui.screens.search.GlobalSearchDialog
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.SpaceGroteskFontFamily
import com.example.ui.theme.SwissAmber
import com.example.ui.theme.SwissBackground
import com.example.ui.theme.SwissBlueWash
import com.example.ui.theme.SwissBorder
import com.example.ui.theme.SwissCoral
import com.example.ui.theme.SwissEmerald
import com.example.ui.theme.SwissPrimaryBlue
import com.example.ui.theme.SwissSkyAccent
import com.example.ui.theme.SwissSurface
import com.example.ui.theme.SwissSurfaceSubtle
import com.example.ui.theme.SwissTextMuted
import com.example.ui.theme.SwissTextPrimary
import com.example.ui.theme.SwissTextSecondary
import com.example.ui.theme.SwissViolet
import com.example.ui.viewmodel.AuthViewModel
import com.example.ui.viewmodel.ChatViewModel
import com.example.ui.viewmodel.DashboardViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

val NAV_ITEMS = listOf(
    Pair("Home", "dashboard"),
    Pair("AI Chat", "chat"),
    Pair("Flashcards", "flashcards"),
    Pair("Device Control", "device_control"),
    Pair("Automation Studio", "automation_studio"),
    Pair("Create", "app_web_studio"),
    Pair("Video", "video_studio"),
    Pair("Images", "image_studio"),
    Pair("Music", "music_studio"),
    Pair("Voice", "voice_conversation"),
    Pair("Code", "code_studio"),
    Pair("Office Suite", "office_tools"),
    Pair("App Builder", "app_web_studio"),
    Pair("Website Builder", "app_web_studio"),
    Pair("AI Agents", "agent_mode"),
    Pair("Plugins", "plugin_hub"),
    Pair("Projects", "project_workspace"),
    Pair("Files", "file_analysis"),
    Pair("Settings", "profile")
)

private val DASHBOARD_PIPELINE_STEPS = listOf(
    "UNDERSTANDING REQUEST",
    "SELECTING AI ENGINE",
    "PLANNING",
    "GENERATING",
    "QUALITY CHECK",
    "FINAL RESULT"
)

private data class WorkspaceTileSpec(
    val title: String,
    val subtitle: String,
    val route: String,
    val icon: ImageVector,
    val accentColor: Color
)

private val CORE_WORKSPACE_TILES = listOf(
    WorkspaceTileSpec("AI Chat", "Start chatting", "chat", Icons.Default.ChatBubble, SwissViolet),
    WorkspaceTileSpec("Flashcards", "Study smarter", "flashcards", Icons.Default.Style, SwissEmerald),
    WorkspaceTileSpec("Image Studio", "Create images", "image_studio", Icons.Default.Image, SwissPrimaryBlue),
    WorkspaceTileSpec("Study Hub", "Learn & improve", "study_mode", Icons.Default.School, SwissSkyAccent),
    WorkspaceTileSpec("Projects", "Manage projects", "project_workspace", Icons.Default.Folder, SwissPrimaryBlue),
    WorkspaceTileSpec("NEXORA Tools", "Local utilities", "nexora_tools", Icons.Default.Build, SwissEmerald)
)

private val NEXORA_PLATFORM_DIVISIONS = listOf(
    WorkspaceTileSpec("NEXORA Prism", "Crypto research & alerts", "nexora_prism", Icons.Default.ShowChart, SwissPrimaryBlue),
    WorkspaceTileSpec("NEXORA Tools", "Zero-upload local suite", "nexora_tools", Icons.Default.Build, SwissEmerald),
    WorkspaceTileSpec("NEXORA Solutions", "Custom builds & briefs", "nexora_solutions", Icons.Default.Engineering, SwissViolet),
    WorkspaceTileSpec("NEXORA Labs", "Prism reports & sandbox", "nexora_labs", Icons.Default.Science, SwissAmber),
    WorkspaceTileSpec("NEXORA Academy", "Free science & math", "nexora_academy", Icons.Default.School, SwissSkyAccent),
    WorkspaceTileSpec("All Modules", "Browse full menu", "__all_tools__", Icons.Default.GridView, SwissPrimaryBlue)
)

private val DASHBOARD_QUICK_ACTIONS = listOf(
    Triple("Device Control", Icons.Default.Tune, "device_control"),
    Triple("Automation Studio", Icons.Default.AltRoute, "automation_studio"),
    Triple("Office Suite", Icons.Default.Description, "office_tools"),
    Triple("Create Video", Icons.Default.Movie, "video_studio"),
    Triple("Create Music", Icons.Default.MusicNote, "music_studio"),
    Triple("Build Website", Icons.Default.Language, "app_web_studio"),
    Triple("Python Studio", Icons.Default.Functions, "python_system"),
    Triple("Write Code", Icons.Default.Code, "code_studio"),
    Triple("Analyze File", Icons.Default.Folder, "file_analysis"),
    Triple("Create AI Agent", Icons.Default.SmartToy, "agent_mode")
)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun DashboardScreen(
    authViewModel: AuthViewModel,
    dashboardViewModel: DashboardViewModel,
    chatViewModel: ChatViewModel,
    onNavigate: (String) -> Unit
) {
    val context = LocalContext.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val focusManager = LocalFocusManager.current
    val scope = rememberCoroutineScope()
    val currentUser by authViewModel.currentUser.collectAsStateWithLifecycle()
    val totalChats by dashboardViewModel.totalConversations.collectAsStateWithLifecycle()
    val recentChats by dashboardViewModel.recentConversations.collectAsStateWithLifecycle()
    val favoriteChats by dashboardViewModel.favoriteConversations.collectAsStateWithLifecycle()
    val savedFlashcardDecks by chatViewModel.savedFlashcardDecks.collectAsStateWithLifecycle()

    var universalPromptText by rememberSaveable { mutableStateOf("") }
    var isPromptBoxFocused by remember { mutableStateOf(false) }
    var isProcessingPrompt by remember { mutableStateOf(false) }
    var pipelineStepIndex by remember { mutableIntStateOf(0) }
    var showGlobalSearch by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(currentUser?.id) {
        dashboardViewModel.setUserId(currentUser?.id)
    }

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            Toast.makeText(context, "Image attached. Routing to Multimodal Vision.", Toast.LENGTH_SHORT).show()
            onNavigate("camera_vision")
        }
    }

    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            Toast.makeText(context, "Document selected. Routing to File Analysis.", Toast.LENGTH_SHORT).show()
            onNavigate("file_analysis")
        }
    }

    fun handleUniversalPromptSubmit(prompt: String) {
        if (prompt.isBlank()) return
        keyboardController?.hide()
        focusManager.clearFocus()
        val lower = prompt.lowercase()

        isProcessingPrompt = true
        pipelineStepIndex = 0

        scope.launch {
            for (step in 0..4) {
                pipelineStepIndex = step
                delay(160)
            }
            pipelineStepIndex = 5
            delay(120)
            isProcessingPrompt = false

            when {
                lower.contains("prism") || lower.contains("crypto") || lower.contains("wallet") || lower.contains("sentinel") -> onNavigate("nexora_prism")
                lower.contains("solution") || lower.contains("quote") || lower.contains("scope") || lower.contains("brief") -> onNavigate("nexora_solutions")
                lower.contains("academy") || lower.contains("textbook") || lower.contains("assessment paper") -> onNavigate("nexora_academy")
                lower.contains("labs") || lower.contains("regex") || lower.contains("drawdown") -> onNavigate("nexora_labs")
                lower.contains("convert") || lower.contains("emi") || lower.contains("password") || lower.contains("gwei") -> onNavigate("nexora_tools")
                lower.contains("flashcard") || lower.contains("study deck") -> onNavigate("flashcards")
                lower.contains("website") || lower.contains("landing page") || lower.contains("web app") -> onNavigate("app_web_studio")
                lower.contains("video") || lower.contains("cinematic") || lower.contains("animation") -> onNavigate("video_studio")
                lower.contains("app") || lower.contains("android") || lower.contains("ios") -> onNavigate("app_web_studio")
                lower.contains("song") || lower.contains("music") || lower.contains("beats") || lower.contains("lofi") -> onNavigate("music_studio")
                lower.contains("image") || lower.contains("picture") || lower.contains("photo") || lower.contains("logo") -> onNavigate("image_studio")
                lower.contains("python") -> onNavigate("python_system")
                lower.contains("code") || lower.contains("kotlin") || lower.contains("script") || lower.contains("debug") -> onNavigate("code_studio")
                lower.contains("pdf") || lower.contains("excel") || lower.contains("word") || lower.contains("sheet") || lower.contains("resume") || lower.contains("office") -> onNavigate("office_tools")
                lower.contains("file") || lower.contains("document") -> onNavigate("file_analysis")
                lower.contains("agent") || lower.contains("bot") || lower.contains("workflow") -> onNavigate("agent_mode")
                lower.contains("project") || lower.contains("workspace") -> onNavigate("project_workspace")
                else -> {
                    chatViewModel.startNewChat("CHAT", "General")
                    chatViewModel.sendMessage(prompt)
                    onNavigate("chat")
                }
            }
        }
    }

    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val promptBorderColor by animateColorAsState(
        targetValue = if (isPromptBoxFocused) SwissPrimaryBlue else SwissBorder,
        animationSpec = tween(200),
        label = "swiss_prompt_border"
    )

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            NexoraDrawerSheetContent(
                currentRoute = "dashboard",
                userName = currentUser?.name ?: "Guest",
                userEmail = currentUser?.email ?: "Not signed in",
                onNavigate = { route ->
                    if (route != "dashboard") {
                        onNavigate(route)
                    }
                },
                onClose = {
                    scope.launch { drawerState.close() }
                }
            )
        }
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .background(SwissBackground)
        ) {
            val windowSize = quantumWindowSizeForWidth(maxWidth)
            val isCompact = windowSize == QuantumWindowSize.COMPACT
            val isExpanded = windowSize == QuantumWindowSize.EXPANDED

            val workspaceColumns = if (isCompact) 2 else 3
            val workspaceRows = remember(workspaceColumns) {
                CORE_WORKSPACE_TILES.chunked(workspaceColumns)
            }
            val divisionRows = remember(workspaceColumns) {
                NEXORA_PLATFORM_DIVISIONS.chunked(workspaceColumns)
            }
            val quickActionColumns = when (windowSize) {
                QuantumWindowSize.COMPACT -> 2
                QuantumWindowSize.MEDIUM -> 3
                QuantumWindowSize.EXPANDED -> 4
            }
            val quickActionRows = remember(quickActionColumns) {
                DASHBOARD_QUICK_ACTIONS.chunked(quickActionColumns)
            }
            val recentPreview = remember(recentChats) { recentChats.take(4) }
            val userInitials = remember(currentUser?.name) {
                currentUser?.name
                    ?.trim()
                    ?.split(" ")
                    ?.filter { it.isNotBlank() }
                    ?.take(2)
                    ?.joinToString("") { it.first().uppercase() }
                    ?.ifBlank { "NX" } ?: "NX"
            }

            Row(modifier = Modifier.fillMaxSize()) {
                if (!isCompact) {
                    QuantumNavigationRail(
                        currentRoute = "dashboard",
                        onNavigate = onNavigate,
                        onOpenAllTools = { scope.launch { drawerState.open() } }
                    )
                }

                Scaffold(
                    modifier = Modifier.weight(1f),
                    containerColor = Color.Transparent,
                    topBar = {
                        CenterAlignedTopAppBar(
                            navigationIcon = {
                                if (isCompact) {
                                    IconButton(
                                        onClick = { scope.launch { drawerState.open() } },
                                        modifier = Modifier
                                            .size(48.dp)
                                            .testTag("open_nav_drawer_button")
                                    ) {
                                        Icon(
                                            Icons.Default.Menu,
                                            contentDescription = "Open Navigation Drawer",
                                            tint = SwissTextPrimary,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                }
                            },
                            title = {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    NexoraFoldedNMark(size = 24.dp)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "NEXORA",
                                        fontFamily = SpaceGroteskFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 18.sp,
                                        color = SwissTextPrimary,
                                        letterSpacing = 1.6.sp
                                    )
                                }
                            },
                            actions = {
                                IconButton(
                                    onClick = { showGlobalSearch = true },
                                    modifier = Modifier
                                        .size(48.dp)
                                        .testTag("global_search_button")
                                ) {
                                    Icon(
                                        Icons.Default.Search,
                                        contentDescription = "Global Search",
                                        tint = SwissTextPrimary,
                                        modifier = Modifier.size(21.dp)
                                    )
                                }

                                Box(
                                    modifier = Modifier
                                        .padding(end = 12.dp)
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(SwissBlueWash)
                                        .border(1.2.dp, SwissPrimaryBlue.copy(alpha = 0.35f), CircleShape)
                                        .clickable { onNavigate("profile") }
                                        .testTag("profile_icon_button"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = userInitials,
                                        fontFamily = SpaceGroteskFontFamily,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = SwissPrimaryBlue
                                    )
                                }
                            },
                            colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                                containerColor = SwissBackground
                            )
                        )
                    },
                    bottomBar = {
                        if (isCompact) {
                            QuantumBottomNavBar(
                                currentRoute = "dashboard",
                                onNavigate = onNavigate
                            )
                        }
                    }
                ) { padding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(padding)
                            .consumeWindowInsets(padding)
                            .imePadding(),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxSize()
                                .widthIn(max = if (isCompact) 760.dp else 1080.dp)
                                .testTag("dashboard_lazy_list"),
                            contentPadding = PaddingValues(
                                horizontal = if (isCompact) 18.dp else 28.dp,
                                vertical = 10.dp
                            ),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            // 1 & 2. Greeting Hero + Credits Card (Side-by-side on Expanded tablets)
                            if (isExpanded) {
                                item(key = "expanded_hero_credits") {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        NexoraCosmicBrandHeader(
                                            userName = currentUser?.name,
                                            modifier = Modifier.weight(1.1f)
                                        )
                                        NexoraFuturisticAuthDashboardCard(
                                            userName = currentUser?.name,
                                            userEmail = currentUser?.email,
                                            isUnlimited = currentUser?.isUnlimited == true,
                                            credits = currentUser?.credits ?: 150,
                                            onNavigateToAuthLogin = { onNavigate("auth") },
                                            onNavigateToAuthSignUp = { onNavigate("auth") },
                                            onNavigateToUpgrade = { onNavigate("upgrade") },
                                            modifier = Modifier.weight(0.9f)
                                        )
                                    }
                                }
                            } else {
                                item(key = "greeting_hero") {
                                    NexoraCosmicBrandHeader(
                                        userName = currentUser?.name,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                                item(key = "credits_card") {
                                    NexoraFuturisticAuthDashboardCard(
                                        userName = currentUser?.name,
                                        userEmail = currentUser?.email,
                                        isUnlimited = currentUser?.isUnlimited == true,
                                        credits = currentUser?.credits ?: 150,
                                        onNavigateToAuthLogin = { onNavigate("auth") },
                                        onNavigateToAuthSignUp = { onNavigate("auth") },
                                        onNavigateToUpgrade = { onNavigate("upgrade") },
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }

                            // 3. AI Workspace 2x3 (or 3x2 tablet) Core Grid matching the Neo-Swiss mockup
                            item(key = "workspace_header") {
                                Text(
                                    text = "AI Workspace",
                                    fontFamily = SpaceGroteskFontFamily,
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = SwissTextPrimary,
                                    modifier = Modifier.padding(top = 4.dp)
                                )
                            }

                            items(
                                items = workspaceRows,
                                key = { row -> "ws_row_${row.first().title}" }
                            ) { rowSpecs ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    rowSpecs.forEach { tile ->
                                        SwissWorkspaceCard(
                                            spec = tile,
                                            modifier = Modifier.weight(1f),
                                            onClick = {
                                                if (tile.route == "__all_tools__") {
                                                    scope.launch { drawerState.open() }
                                                } else {
                                                    onNavigate(tile.route)
                                                }
                                            }
                                        )
                                    }
                                    repeat(workspaceColumns - rowSpecs.size) {
                                        Spacer(modifier = Modifier.weight(1f))
                                    }
                                }
                            }

                            // 3B. NEXORA Platform Divisions (Prism, Tools, Solutions, Labs, Academy)
                            item(key = "nexora_divisions_header") {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 6.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "NEXORA Platform",
                                        fontFamily = SpaceGroteskFontFamily,
                                        fontSize = 17.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = SwissTextPrimary
                                    )
                                    Text(
                                        text = "5 DIVISIONS",
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = SwissPrimaryBlue
                                    )
                                }
                            }

                            items(
                                items = divisionRows,
                                key = { row -> "div_row_${row.first().title}" }
                            ) { rowSpecs ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    rowSpecs.forEach { tile ->
                                        SwissWorkspaceCard(
                                            spec = tile,
                                            modifier = Modifier.weight(1f),
                                            onClick = {
                                                if (tile.route == "__all_tools__") {
                                                    scope.launch { drawerState.open() }
                                                } else {
                                                    onNavigate(tile.route)
                                                }
                                            }
                                        )
                                    }
                                    repeat(workspaceColumns - rowSpecs.size) {
                                        Spacer(modifier = Modifier.weight(1f))
                                    }
                                }
                            }

                            // 4. Recent Activity Section (Real Room Chats + Saved Flashcard Decks)
                            item(key = "recent_activity_header") {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 4.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Recent Activity",
                                        fontFamily = SpaceGroteskFontFamily,
                                        fontSize = 17.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = SwissTextPrimary
                                    )
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .clickable { onNavigate("chat") }
                                            .padding(horizontal = 6.dp, vertical = 4.dp)
                                    ) {
                                        Text(
                                            text = "See all",
                                            fontFamily = InterFontFamily,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = SwissPrimaryBlue
                                        )
                                        Spacer(modifier = Modifier.width(3.dp))
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                            contentDescription = null,
                                            tint = SwissPrimaryBlue,
                                            modifier = Modifier.size(14.dp)
                                        )
                                    }
                                }
                            }

                            if (recentPreview.isEmpty() && savedFlashcardDecks.isEmpty()) {
                                item(key = "recent_empty") {
                                    Surface(
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(16.dp),
                                        color = SwissSurface,
                                        border = BorderStroke(1.dp, SwissBorder)
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(16.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(38.dp)
                                                    .clip(RoundedCornerShape(10.dp))
                                                    .background(SwissBlueWash),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    Icons.Default.ChatBubble,
                                                    contentDescription = null,
                                                    tint = SwissPrimaryBlue,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                            Spacer(modifier = Modifier.width(12.dp))
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = "Start your first AI session",
                                                    fontFamily = InterFontFamily,
                                                    fontSize = 14.sp,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = SwissTextPrimary
                                                )
                                                Text(
                                                    text = "Chats and flashcard decks you create will appear here.",
                                                    fontFamily = InterFontFamily,
                                                    fontSize = 12.sp,
                                                    color = SwissTextSecondary
                                                )
                                            }
                                        }
                                    }
                                }
                            } else {
                                items(
                                    items = recentPreview.take(3),
                                    key = { chat -> "recent_chat_${chat.id}" }
                                ) { chat ->
                                    SwissRecentActivityRow(
                                        title = chat.title,
                                        meta = "${chat.mode} · ${chat.subject}",
                                        icon = Icons.Default.ChatBubble,
                                        accentColor = SwissPrimaryBlue,
                                        onClick = {
                                            chatViewModel.selectConversation(chat.id)
                                            onNavigate("chat")
                                        }
                                    )
                                }

                                savedFlashcardDecks.firstOrNull()?.let { latestDeck ->
                                    item(key = "recent_deck_${latestDeck.localId}") {
                                        SwissRecentActivityRow(
                                            title = latestDeck.title,
                                            meta = "${latestDeck.cards.size} cards · ${(latestDeck.masteryProgress * 100f).toInt()}% mastered",
                                            icon = Icons.Default.Style,
                                            accentColor = SwissViolet,
                                            onClick = { onNavigate("flashcards") }
                                        )
                                    }
                                }
                            }

                            // 5. Quick Prompt Bar
                            item(key = "quick_prompt_bar") {
                                NexoraFuturisticHeroBanner(
                                    promptText = universalPromptText,
                                    onPromptChange = { universalPromptText = it },
                                    onSubmitPrompt = { handleUniversalPromptSubmit(it) },
                                    onNavigate = onNavigate,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }

                            // 6. Creative Studios Carousel (LazyRow)
                            item(key = "studio_cards_section") {
                                NexoraStudioCardsSection(
                                    onNavigate = onNavigate,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }

                            // 7. Prompt Router & Multimodal Composer
                            item(key = "prompt_router_composer") {
                                Column {
                                    QuantumSectionHeader(
                                        index = "03",
                                        title = "Prompt Studio",
                                        trailing = "Auto-dispatch",
                                        modifier = Modifier.padding(bottom = 8.dp)
                                    )
                                    Surface(
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(18.dp),
                                        color = SwissSurface,
                                        border = BorderStroke(1.dp, promptBorderColor),
                                        shadowElevation = 2.dp
                                    ) {
                                        Column(modifier = Modifier.padding(14.dp)) {
                                            OutlinedTextField(
                                                value = universalPromptText,
                                                onValueChange = { universalPromptText = it },
                                                placeholder = {
                                                    Text(
                                                        text = "Describe a website, study deck, document, or code task...",
                                                        fontFamily = InterFontFamily,
                                                        fontSize = 13.5.sp,
                                                        color = SwissTextMuted
                                                    )
                                                },
                                                textStyle = TextStyle(
                                                    fontFamily = InterFontFamily,
                                                    color = SwissTextPrimary,
                                                    fontSize = 14.sp
                                                ),
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .onFocusChanged { isPromptBoxFocused = it.isFocused },
                                                minLines = 2,
                                                maxLines = 5,
                                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                                                keyboardActions = KeyboardActions(
                                                    onDone = { handleUniversalPromptSubmit(universalPromptText) }
                                                ),
                                                shape = RoundedCornerShape(12.dp),
                                                colors = OutlinedTextFieldDefaults.colors(
                                                    focusedBorderColor = SwissPrimaryBlue,
                                                    unfocusedBorderColor = SwissBorder,
                                                    focusedContainerColor = SwissBackground,
                                                    unfocusedContainerColor = SwissBackground,
                                                    cursorColor = SwissPrimaryBlue
                                                )
                                            )

                                            Spacer(modifier = Modifier.height(10.dp))

                                            FlowRow(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                verticalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                Surface(
                                                    shape = RoundedCornerShape(999.dp),
                                                    color = SwissPrimaryBlue,
                                                    modifier = Modifier
                                                        .defaultMinSize(minHeight = 40.dp)
                                                        .clip(RoundedCornerShape(999.dp))
                                                        .clickable { handleUniversalPromptSubmit(universalPromptText) }
                                                ) {
                                                    Row(
                                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        Icon(
                                                            Icons.Default.AutoAwesome,
                                                            contentDescription = null,
                                                            tint = Color.White,
                                                            modifier = Modifier.size(15.dp)
                                                        )
                                                        Spacer(modifier = Modifier.width(6.dp))
                                                        Text(
                                                            text = "Generate",
                                                            fontFamily = InterFontFamily,
                                                            fontWeight = FontWeight.SemiBold,
                                                            fontSize = 12.5.sp,
                                                            color = Color.White
                                                        )
                                                    }
                                                }

                                                SwissComposerChip(
                                                    label = "Attach File",
                                                    icon = Icons.Default.AttachFile,
                                                    iconTint = SwissPrimaryBlue,
                                                    onClick = { filePickerLauncher.launch("*/*") }
                                                )
                                                SwissComposerChip(
                                                    label = "Photo",
                                                    icon = Icons.Default.Image,
                                                    iconTint = SwissViolet,
                                                    onClick = {
                                                        imagePickerLauncher.launch(
                                                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                                        )
                                                    }
                                                )
                                                SwissComposerChip(
                                                    label = "Voice",
                                                    icon = Icons.Default.Mic,
                                                    iconTint = SwissCoral,
                                                    onClick = { onNavigate("voice_conversation") }
                                                )
                                                SwissComposerChip(
                                                    label = "Web Search",
                                                    icon = Icons.Default.Public,
                                                    iconTint = SwissEmerald,
                                                    onClick = {
                                                        handleUniversalPromptSubmit(
                                                            universalPromptText.ifBlank { "Search the latest AI breakthroughs" }
                                                        )
                                                    }
                                                )
                                                SwissComposerChip(
                                                    label = "Deep Reason",
                                                    icon = Icons.Default.Psychology,
                                                    iconTint = SwissPrimaryBlue,
                                                    onClick = {
                                                        chatViewModel.selectModel("nexora-reasoning")
                                                        handleUniversalPromptSubmit(
                                                            universalPromptText.ifBlank { "Perform deep research and architectural analysis" }
                                                        )
                                                    }
                                                )
                                            }
                                        }
                                    }

                                    AnimatedVisibility(visible = isProcessingPrompt) {
                                        Surface(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(top = 10.dp),
                                            shape = RoundedCornerShape(16.dp),
                                            color = SwissSurface,
                                            border = BorderStroke(1.dp, SwissPrimaryBlue.copy(alpha = 0.35f))
                                        ) {
                                            Column(modifier = Modifier.padding(14.dp)) {
                                                Text(
                                                    text = "ROUTING PIPELINE",
                                                    fontFamily = JetBrainsMonoFontFamily,
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = SwissPrimaryBlue,
                                                    letterSpacing = 1.sp
                                                )
                                                Spacer(modifier = Modifier.height(8.dp))
                                                DASHBOARD_PIPELINE_STEPS.forEachIndexed { idx, step ->
                                                    val isDone = idx < pipelineStepIndex
                                                    val isCurrent = idx == pipelineStepIndex
                                                    Row(
                                                        modifier = Modifier.padding(vertical = 2.dp),
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        when {
                                                            isDone -> Icon(
                                                                Icons.Default.CheckCircle,
                                                                contentDescription = null,
                                                                tint = SwissEmerald,
                                                                modifier = Modifier.size(15.dp)
                                                            )
                                                            isCurrent -> CircularProgressIndicator(
                                                                modifier = Modifier.size(14.dp),
                                                                strokeWidth = 2.dp,
                                                                color = SwissPrimaryBlue
                                                            )
                                                            else -> Box(
                                                                modifier = Modifier
                                                                    .size(11.dp)
                                                                    .clip(CircleShape)
                                                                    .background(SwissBorder)
                                                            )
                                                        }
                                                        Spacer(modifier = Modifier.width(8.dp))
                                                        Text(
                                                            text = step,
                                                            fontFamily = JetBrainsMonoFontFamily,
                                                            fontSize = 10.5.sp,
                                                            color = when {
                                                                isDone -> SwissEmerald
                                                                isCurrent -> SwissTextPrimary
                                                                else -> SwissTextMuted
                                                            }
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            // 8. More Quick Actions (Adaptive 2/3/4 columns)
                            item(key = "quick_actions_header") {
                                QuantumSectionHeader(
                                    index = "04",
                                    title = "Specialized Tools",
                                    trailing = "${DASHBOARD_QUICK_ACTIONS.size} shortcuts"
                                )
                            }

                            items(
                                items = quickActionRows,
                                key = { row -> "qa_row_${row.first().first}" }
                            ) { rowItems ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    rowItems.forEach { action ->
                                        QuickActionTile(
                                            title = action.first,
                                            icon = action.second,
                                            modifier = Modifier.weight(1f),
                                            onClick = { onNavigate(action.third) }
                                        )
                                    }
                                    repeat(quickActionColumns - rowItems.size) {
                                        Spacer(modifier = Modifier.weight(1f))
                                    }
                                }
                            }

                            // 9. Workspace Metrics Row
                            item(key = "workspace_metrics") {
                                Column {
                                    QuantumSectionHeader(
                                        index = "05",
                                        title = "Workspace Overview",
                                        trailing = "Live stats",
                                        modifier = Modifier.padding(bottom = 8.dp)
                                    )
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        MetricStatTile(
                                            title = "Total Chats",
                                            value = totalChats.toString(),
                                            icon = Icons.Default.Chat,
                                            color = SwissPrimaryBlue,
                                            modifier = Modifier.weight(1f)
                                        )
                                        MetricStatTile(
                                            title = "Flashcard Decks",
                                            value = savedFlashcardDecks.size.toString(),
                                            icon = Icons.Default.Style,
                                            color = SwissEmerald,
                                            modifier = Modifier.weight(1f)
                                        )
                                        MetricStatTile(
                                            title = "Favorites",
                                            value = favoriteChats.size.toString(),
                                            icon = Icons.Default.Star,
                                            color = SwissAmber,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }
                            }

                            item(key = "bottom_slogan") {
                                NexoraBottomSloganBar(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 4.dp, bottom = 12.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showGlobalSearch) {
        GlobalSearchDialog(
            onNavigate = { route -> onNavigate(route) },
            onDismiss = { showGlobalSearch = false }
        )
    }
}

@Composable
private fun SwissWorkspaceCard(
    spec: WorkspaceTileSpec,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .height(104.dp)
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .testTag("workspace_tile_${spec.title.replace(" ", "_").lowercase()}"),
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
                        .size(34.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(spec.accentColor.copy(alpha = 0.12f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = spec.icon,
                        contentDescription = spec.title,
                        tint = spec.accentColor,
                        modifier = Modifier.size(18.dp)
                    )
                }

                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    tint = SwissPrimaryBlue.copy(alpha = 0.7f),
                    modifier = Modifier.size(16.dp)
                )
            }

            Column {
                Text(
                    text = spec.title,
                    fontFamily = SpaceGroteskFontFamily,
                    fontSize = 14.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = SwissTextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = spec.subtitle,
                    fontFamily = InterFontFamily,
                    fontSize = 11.5.sp,
                    color = SwissTextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun SwissRecentActivityRow(
    title: String,
    meta: String,
    icon: ImageVector,
    accentColor: Color,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = SwissSurface,
        border = BorderStroke(1.dp, SwissBorder),
        shadowElevation = 1.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(accentColor.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontFamily = InterFontFamily,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = SwissTextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = meta,
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 10.5.sp,
                    color = SwissTextMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = SwissTextMuted,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun SwissComposerChip(
    label: String,
    icon: ImageVector,
    iconTint: Color,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(999.dp),
        color = SwissSurfaceSubtle,
        border = BorderStroke(1.dp, SwissBorder),
        modifier = Modifier
            .defaultMinSize(minHeight = 40.dp)
            .clip(RoundedCornerShape(999.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(15.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                fontFamily = InterFontFamily,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = SwissTextPrimary
            )
        }
    }
}

@Composable
fun QuickActionTile(
    title: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier
            .height(68.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag("quick_action_${title.replace(" ", "_").lowercase()}"),
        shape = RoundedCornerShape(16.dp),
        color = SwissSurface,
        border = BorderStroke(1.dp, SwissBorder),
        shadowElevation = 1.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(SwissBlueWash),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = SwissPrimaryBlue,
                    modifier = Modifier.size(18.dp)
                )
            }

            Spacer(modifier = Modifier.width(10.dp))

            Text(
                text = title,
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 12.5.sp,
                color = SwissTextPrimary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun MetricStatTile(
    title: String,
    value: String,
    icon: ImageVector,
    color: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = SwissSurface,
        border = BorderStroke(1.dp, SwissBorder),
        shadowElevation = 1.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(13.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = color,
                    modifier = Modifier.size(17.dp)
                )
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(color)
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = value,
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = SwissTextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = title,
                fontFamily = InterFontFamily,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                color = SwissTextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun MetricMiniCard(
    title: String,
    value: String,
    icon: ImageVector,
    color: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = SwissSurface,
        border = BorderStroke(1.dp, SwissBorder),
        shadowElevation = 1.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(color.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = color,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(
                    text = value,
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 14.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = SwissTextPrimary
                )
                Text(
                    text = title,
                    fontFamily = InterFontFamily,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    color = SwissTextSecondary
                )
            }
        }
    }
}
