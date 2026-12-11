package com.example.ui.screens.dashboard

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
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
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.AltRoute
import androidx.compose.material.icons.outlined.AttachFile
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Engineering
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.Functions
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.Menu
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.Movie
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.Science
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Sensors
import androidx.compose.material.icons.outlined.ShowChart
import androidx.compose.material.icons.outlined.SmartToy
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material.icons.outlined.Style
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.VerticalDivider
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
import com.example.service.NexarvisRuntimeBridge
import com.example.ui.components.NexoraBottomSloganBar
import com.example.ui.components.NexoraCosmicBrandHeader
import com.example.ui.components.NexoraDrawerSheetContent
import com.example.ui.components.NexoraEditorialHeroFrontVisual
import com.example.ui.components.NexoraFoldedNMark
import com.example.ui.components.NexoraFourPointStarMark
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
import com.example.ui.theme.SwissBackground
import com.example.ui.theme.SwissBorder
import com.example.ui.theme.SwissEmerald
import com.example.ui.theme.SwissEmeraldWash
import com.example.ui.theme.SwissPrimaryBlue
import com.example.ui.theme.SwissSurface
import com.example.ui.theme.SwissSurfaceSubtle
import com.example.ui.theme.SwissTextMuted
import com.example.ui.theme.SwissTextPrimary
import com.example.ui.theme.SwissTextSecondary
import com.example.ui.viewmodel.AuthViewModel
import com.example.ui.viewmodel.ChatViewModel
import com.example.ui.viewmodel.DashboardViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

val NAV_ITEMS = listOf(
    Pair("Home", "dashboard"),
    Pair("NEXARVIS", "nexarvis"),
    Pair("AI Chat", "chat"),
    Pair("Flashcards", "flashcards"),
    Pair("Device Control", "device_control"),
    Pair("Automation Studio", "automation_studio"),
    Pair("App & Web Builder", "app_web_studio"),
    Pair("Prompt Generator", "prompt_generator"),
    Pair("Kids Learning Hub", "kids_learning"),
    Pair("NexLive Voice", "voice_conversation"),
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
    "Understanding request",
    "Selecting engine",
    "Planning",
    "Generating",
    "Quality check",
    "Complete"
)

private data class WorkspaceTileSpec(
    val title: String,
    val subtitle: String,
    val route: String,
    val icon: ImageVector
)

private val CORE_WORKSPACE_TILES = listOf(
    WorkspaceTileSpec("AI Chat", "Start chatting", "chat", Icons.Outlined.ChatBubbleOutline),
    WorkspaceTileSpec("Flashcards", "Active recall", "flashcards", Icons.Outlined.Style),
    WorkspaceTileSpec("Prompt Generator", "Craft AI prompts", "prompt_generator", Icons.Outlined.AutoAwesome),
    WorkspaceTileSpec("Study Hub", "Courses & notes", "study_mode", Icons.Outlined.School),
    WorkspaceTileSpec("Projects", "Manage files", "project_workspace", Icons.Outlined.Folder),
    WorkspaceTileSpec("NEXORA Tools", "Local utilities", "nexora_tools", Icons.Outlined.Build)
)

private val NEXORA_PLATFORM_DIVISIONS = listOf(
    WorkspaceTileSpec("NEXORA Code Academy", "20 langs, Python IDE & Cyber Labs", "code_academy", Icons.Outlined.Code),
    WorkspaceTileSpec("NEXORA Prism", "Market research & alerts", "nexora_prism", Icons.Outlined.ShowChart),
    WorkspaceTileSpec("NEXORA Tools", "Zero-upload local suite", "nexora_tools", Icons.Outlined.Build),
    WorkspaceTileSpec("NEXORA Solutions", "Custom builds & briefs", "nexora_solutions", Icons.Outlined.Engineering),
    WorkspaceTileSpec("NEXORA Labs", "Reports & sandbox", "nexora_labs", Icons.Outlined.Science),
    WorkspaceTileSpec("NEXORA Academy", "Science & math library", "nexora_academy", Icons.Outlined.School),
    WorkspaceTileSpec("Kids Learning Hub", "Rhymes audio, games & discipline", "kids_learning", Icons.Outlined.MusicNote),
    WorkspaceTileSpec("All Modules", "Browse full menu", "__all_tools__", Icons.Outlined.GridView)
)

private val DASHBOARD_QUICK_ACTIONS = listOf(
    Triple("Code Academy", Icons.Outlined.Code, "code_academy"),
    Triple("Kids Learning", Icons.Outlined.MusicNote, "kids_learning"),
    Triple("Date Planner", Icons.Outlined.CalendarMonth, "date_planner"),
    Triple("NEXARVIS", Icons.Outlined.Sensors, "nexarvis"),
    Triple("Device Control", Icons.Outlined.Tune, "device_control"),
    Triple("Automation", Icons.Outlined.AltRoute, "automation_studio"),
    Triple("Office Suite", Icons.Outlined.Description, "office_tools"),
    Triple("Prompt Generator", Icons.Outlined.AutoAwesome, "prompt_generator"),
    Triple("App & Web Builder", Icons.Outlined.Language, "app_web_studio"),
    Triple("Python Studio", Icons.Outlined.Functions, "python_system"),
    Triple("Code Studio", Icons.Outlined.Code, "code_studio"),
    Triple("Analyze File", Icons.Outlined.Folder, "file_analysis"),
    Triple("AI Agents", Icons.Outlined.SmartToy, "agent_mode")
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
    val nexarvisBgStatus by NexarvisRuntimeBridge.status.collectAsStateWithLifecycle()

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
            Toast.makeText(context, "Image attached. Opening Vision.", Toast.LENGTH_SHORT).show()
            onNavigate("camera_vision")
        }
    }

    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            Toast.makeText(context, "Document selected. Opening File Analysis.", Toast.LENGTH_SHORT).show()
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
                delay(150)
            }
            pipelineStepIndex = 5
            delay(100)
            isProcessingPrompt = false

            when {
                lower.contains("date planner") || lower.startsWith("schedule ") || lower.startsWith("remind me") || lower.contains("schedule reminder") -> {
                    if (!lower.equals("date planner", ignoreCase = true) && !lower.equals("open date planner", ignoreCase = true)) {
                        com.example.planner.DatePlannerLocalStore(context.applicationContext).scheduleFromCommand(prompt)
                    }
                    onNavigate("date_planner")
                }
                lower.contains("kids") || lower.contains("rhyme") || lower.contains("rhymes") || lower.contains("discipline") || lower.contains("good habit") || lower.contains("manners") -> onNavigate("kids_learning")
                lower.contains("code academy") || lower.contains("learn python") || lower.contains("learn coding") || lower.contains("ethical hacking") || lower.contains("cybersecurity") || lower.contains("coding challenge") -> onNavigate("code_academy")
                lower.contains("nexarvis") || lower.contains("jarvis") || lower.contains("command centre") || lower.contains("command center") || lower.contains("whatsapp") || lower.contains("plugin") -> onNavigate("nexarvis")
                lower.contains("prism") || lower.contains("crypto") || lower.contains("wallet") || lower.contains("sentinel") -> onNavigate("nexora_prism")
                lower.contains("solution") || lower.contains("quote") || lower.contains("scope") || lower.contains("brief") -> onNavigate("nexora_solutions")
                lower.contains("academy") || lower.contains("textbook") || lower.contains("assessment paper") -> onNavigate("nexora_academy")
                lower.contains("labs") || lower.contains("regex") || lower.contains("drawdown") -> onNavigate("nexora_labs")
                lower.contains("convert") || lower.contains("emi") || lower.contains("password") || lower.contains("gwei") -> onNavigate("nexora_tools")
                lower.contains("flashcard") || lower.contains("study deck") -> onNavigate("flashcards")
                lower.contains("website") || lower.contains("landing page") || lower.contains("web app") -> onNavigate("app_web_studio")
                lower.contains("prompt") || lower.contains("video") || lower.contains("image") || lower.contains("music") -> onNavigate("prompt_generator")
                lower.contains("app") || lower.contains("android") || lower.contains("ios") -> onNavigate("app_web_studio")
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
        animationSpec = tween(durationMillis = 180, easing = FastOutSlowInEasing),
        label = "prompt_border"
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
            val recentPreview = remember(recentChats) { recentChats.take(3) }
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
                        Column(modifier = Modifier.background(SwissSurface)) {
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
                                                imageVector = Icons.Outlined.Menu,
                                                contentDescription = "Open Navigation Drawer",
                                                tint = SwissTextPrimary,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    }
                                },
                                title = {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(9.dp)
                                    ) {
                                        NexoraFourPointStarMark(size = 28.dp)
                                        Column {
                                            Text(
                                                text = "Nexora AI",
                                                fontFamily = SpaceGroteskFontFamily,
                                                fontWeight = FontWeight.SemiBold,
                                                fontSize = 16.5.sp,
                                                color = SwissTextPrimary,
                                                letterSpacing = (-0.2).sp
                                            )
                                            Text(
                                                text = "AI STUDIO",
                                                fontFamily = JetBrainsMonoFontFamily,
                                                fontWeight = FontWeight.Medium,
                                                fontSize = 9.sp,
                                                color = SwissTextMuted,
                                                letterSpacing = 0.8.sp
                                            )
                                        }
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
                                            imageVector = Icons.Outlined.Search,
                                            contentDescription = "Global Search",
                                            tint = SwissTextPrimary,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }

                                    Box(
                                        modifier = Modifier
                                            .padding(end = 12.dp)
                                            .size(36.dp)
                                            .clip(CircleShape)
                                            .background(SwissBackground)
                                            .border(1.dp, SwissBorder, CircleShape)
                                            .clickable { onNavigate("profile") }
                                            .testTag("profile_icon_button"),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = userInitials,
                                            fontFamily = InterFontFamily,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = SwissTextPrimary
                                        )
                                    }
                                },
                                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                                    containerColor = SwissSurface
                                )
                            )
                            HorizontalDivider(thickness = 1.dp, color = SwissBorder)
                        }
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
                        // Sections separated by 24.dp (Rule 5)
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxSize()
                                .widthIn(max = if (isCompact) 760.dp else 1080.dp)
                                .testTag("dashboard_lazy_list"),
                            contentPadding = PaddingValues(
                                horizontal = if (isCompact) 16.dp else 28.dp,
                                vertical = 20.dp
                            ),
                            verticalArrangement = Arrangement.spacedBy(24.dp)
                        ) {
                            // 1. Primary Editorial & Auralis Front Visual + Credits + NEXARVIS Launch
                            item(key = "hero_and_status") {
                                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                                    NexoraEditorialHeroFrontVisual(
                                        userName = currentUser?.name,
                                        onOpenChat = { onNavigate("chat") },
                                        onOpenVoice = { onNavigate("voice_conversation") },
                                        onNavigate = onNavigate
                                    )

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

                                    // NEXARVIS Command Centre & Background Service Row (Single surface, actionable status)
                                    Surface(
                                        shape = RoundedCornerShape(16.dp),
                                        color = SwissSurface,
                                        border = BorderStroke(1.dp, SwissBorder),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(16.dp))
                                            .clickable { onNavigate("nexarvis") }
                                            .testTag("dashboard_nexarvis_banner")
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 16.dp, vertical = 14.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(40.dp)
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(SwissPrimaryBlue),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Outlined.Sensors,
                                                    contentDescription = "Launch NEXARVIS",
                                                    tint = Color.White,
                                                    modifier = Modifier.size(20.dp)
                                                )
                                            }
                                            Spacer(modifier = Modifier.width(12.dp))
                                            Column(
                                                modifier = Modifier.weight(1f),
                                                verticalArrangement = Arrangement.spacedBy(2.dp)
                                            ) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                ) {
                                                    Text(
                                                        text = "NEXARVIS",
                                                        fontFamily = SpaceGroteskFontFamily,
                                                        fontSize = 15.sp,
                                                        fontWeight = FontWeight.SemiBold,
                                                        color = SwissTextPrimary
                                                    )
                                                    Row(
                                                        modifier = Modifier
                                                            .clip(RoundedCornerShape(6.dp))
                                                            .background(
                                                                if (nexarvisBgStatus.isRunning) SwissEmeraldWash else SwissBackground
                                                            )
                                                            .padding(horizontal = 6.dp, vertical = 2.dp),
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                                    ) {
                                                        Box(
                                                            modifier = Modifier
                                                                .size(6.dp)
                                                                .clip(CircleShape)
                                                                .background(
                                                                    if (nexarvisBgStatus.isRunning) SwissEmerald else SwissPrimaryBlue
                                                                )
                                                        )
                                                        Text(
                                                            text = if (nexarvisBgStatus.isRunning) "Background live" else "Ready",
                                                            fontFamily = InterFontFamily,
                                                            fontSize = 11.sp,
                                                            fontWeight = FontWeight.Medium,
                                                            color = if (nexarvisBgStatus.isRunning) SwissEmerald else SwissTextSecondary
                                                        )
                                                    }
                                                }
                                                Text(
                                                    text = "Voice commands, background service & app plugins",
                                                    fontFamily = InterFontFamily,
                                                    fontSize = 12.5.sp,
                                                    color = SwissTextSecondary,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Outlined.ArrowForward,
                                                contentDescription = "Open NEXARVIS",
                                                tint = SwissTextSecondary,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                }
                            }

                            // 2. AI Workspace (One surface per section, separated by 1.dp dividers)
                            item(key = "workspace_section") {
                                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                    QuantumSectionHeader(
                                        index = "01",
                                        title = "Workspace",
                                        trailing = ""
                                    )
                                    GroupedTileGridSurface(
                                        rows = workspaceRows,
                                        columns = workspaceColumns,
                                        onTileClick = { route ->
                                            if (route == "__all_tools__") {
                                                scope.launch { drawerState.open() }
                                            } else {
                                                onNavigate(route)
                                            }
                                        }
                                    )
                                }
                            }

                            // 3. NEXORA Platform Divisions (One surface per section)
                            item(key = "divisions_section") {
                                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                    QuantumSectionHeader(
                                        index = "02",
                                        title = "Platform",
                                        trailing = ""
                                    )
                                    GroupedTileGridSurface(
                                        rows = divisionRows,
                                        columns = workspaceColumns,
                                        onTileClick = { route ->
                                            if (route == "__all_tools__") {
                                                scope.launch { drawerState.open() }
                                            } else {
                                                onNavigate(route)
                                            }
                                        }
                                    )
                                }
                            }

                            // 4. Recent Activity (Single surface with 1.dp row dividers)
                            item(key = "recent_activity_section") {
                                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "Recent activity",
                                            fontFamily = SpaceGroteskFontFamily,
                                            fontSize = 16.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = SwissTextPrimary
                                        )
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(8.dp))
                                                .clickable { onNavigate("chat") }
                                                .padding(horizontal = 6.dp, vertical = 4.dp),
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Text(
                                                text = "See all",
                                                fontFamily = InterFontFamily,
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Medium,
                                                color = SwissTextSecondary
                                            )
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Outlined.ArrowForward,
                                                contentDescription = null,
                                                tint = SwissTextSecondary,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }

                                    Surface(
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(16.dp),
                                        color = SwissSurface,
                                        border = BorderStroke(1.dp, SwissBorder)
                                    ) {
                                        if (recentPreview.isEmpty() && savedFlashcardDecks.isEmpty()) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(16.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(36.dp)
                                                        .clip(RoundedCornerShape(8.dp))
                                                        .background(SwissBackground),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Outlined.ChatBubbleOutline,
                                                        contentDescription = null,
                                                        tint = SwissPrimaryBlue,
                                                        modifier = Modifier.size(18.dp)
                                                    )
                                                }
                                                Column(
                                                    modifier = Modifier.weight(1f),
                                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                                ) {
                                                    Text(
                                                        text = "Start your first session",
                                                        fontFamily = InterFontFamily,
                                                        fontSize = 14.sp,
                                                        fontWeight = FontWeight.Medium,
                                                        color = SwissTextPrimary
                                                    )
                                                    Text(
                                                        text = "Chats and flashcard decks will appear here.",
                                                        fontFamily = InterFontFamily,
                                                        fontSize = 12.5.sp,
                                                        color = SwissTextSecondary
                                                    )
                                                }
                                            }
                                        } else {
                                            Column(modifier = Modifier.fillMaxWidth()) {
                                                recentPreview.forEachIndexed { idx, chat ->
                                                    RecentActivityListRow(
                                                        title = chat.title,
                                                        meta = "${chat.mode} · ${chat.subject}",
                                                        icon = Icons.Outlined.ChatBubbleOutline,
                                                        onClick = {
                                                            chatViewModel.selectConversation(chat.id)
                                                            onNavigate("chat")
                                                        }
                                                    )
                                                    if (idx < recentPreview.lastIndex || savedFlashcardDecks.isNotEmpty()) {
                                                        HorizontalDivider(thickness = 1.dp, color = SwissBorder)
                                                    }
                                                }
                                                savedFlashcardDecks.firstOrNull()?.let { latestDeck ->
                                                    RecentActivityListRow(
                                                        title = latestDeck.title,
                                                        meta = "${latestDeck.cards.size} cards · ${(latestDeck.masteryProgress * 100f).toInt()}% mastered",
                                                        icon = Icons.Outlined.Style,
                                                        onClick = { onNavigate("flashcards") }
                                                    )
                                                }
                                            }
                                        }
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

                            // 6. Creative Studios Carousel
                            item(key = "studio_cards_section") {
                                NexoraStudioCardsSection(
                                    onNavigate = onNavigate,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }

                            // 7. Prompt Studio (Single surface, nested 8.dp elements)
                            item(key = "prompt_router_composer") {
                                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                    QuantumSectionHeader(
                                        index = "03",
                                        title = "Prompt studio",
                                        trailing = ""
                                    )
                                    Surface(
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(16.dp),
                                        color = SwissSurface,
                                        border = BorderStroke(1.dp, promptBorderColor)
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(12.dp),
                                            verticalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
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
                                                shape = RoundedCornerShape(8.dp),
                                                colors = OutlinedTextFieldDefaults.colors(
                                                    focusedBorderColor = SwissPrimaryBlue,
                                                    unfocusedBorderColor = SwissBorder,
                                                    focusedContainerColor = SwissBackground,
                                                    unfocusedContainerColor = SwissBackground,
                                                    cursorColor = SwissPrimaryBlue
                                                )
                                            )

                                            FlowRow(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                verticalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .defaultMinSize(minHeight = 40.dp)
                                                        .clip(RoundedCornerShape(8.dp))
                                                        .background(SwissPrimaryBlue)
                                                        .clickable { handleUniversalPromptSubmit(universalPromptText) }
                                                        .padding(horizontal = 14.dp, vertical = 10.dp),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Row(
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                    ) {
                                                        Icon(
                                                            imageVector = Icons.Outlined.AutoAwesome,
                                                            contentDescription = null,
                                                            tint = Color.White,
                                                            modifier = Modifier.size(16.dp)
                                                        )
                                                        Text(
                                                            text = "Generate",
                                                            fontFamily = InterFontFamily,
                                                            fontWeight = FontWeight.SemiBold,
                                                            fontSize = 13.sp,
                                                            color = Color.White
                                                        )
                                                    }
                                                }

                                                SwissComposerChip(
                                                    label = "Attach file",
                                                    icon = Icons.Outlined.AttachFile,
                                                    onClick = { filePickerLauncher.launch("*/*") }
                                                )
                                                SwissComposerChip(
                                                    label = "Photo",
                                                    icon = Icons.Outlined.Image,
                                                    onClick = {
                                                        imagePickerLauncher.launch(
                                                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                                        )
                                                    }
                                                )
                                                SwissComposerChip(
                                                    label = "NexLive Voice",
                                                    icon = Icons.Outlined.Mic,
                                                    onClick = { onNavigate("voice_conversation") }
                                                )
                                                SwissComposerChip(
                                                    label = "Web search",
                                                    icon = Icons.Outlined.Public,
                                                    onClick = {
                                                        handleUniversalPromptSubmit(
                                                            universalPromptText.ifBlank { "Search the latest AI breakthroughs" }
                                                        )
                                                    }
                                                )
                                                SwissComposerChip(
                                                    label = "Deep reason",
                                                    icon = Icons.Outlined.Psychology,
                                                    onClick = {
                                                        chatViewModel.selectModel("nexora-reasoning")
                                                        handleUniversalPromptSubmit(
                                                            universalPromptText.ifBlank { "Perform deep research and architectural analysis" }
                                                        )
                                                    }
                                                )
                                            }

                                            AnimatedVisibility(visible = isProcessingPrompt) {
                                                Column(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .padding(top = 6.dp),
                                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                                ) {
                                                    HorizontalDivider(thickness = 1.dp, color = SwissBorder)
                                                    Spacer(modifier = Modifier.height(2.dp))
                                                    DASHBOARD_PIPELINE_STEPS.forEachIndexed { idx, step ->
                                                        val isDone = idx < pipelineStepIndex
                                                        val isCurrent = idx == pipelineStepIndex
                                                        Row(
                                                            verticalAlignment = Alignment.CenterVertically,
                                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                        ) {
                                                            when {
                                                                isDone -> Icon(
                                                                    imageVector = Icons.Outlined.CheckCircle,
                                                                    contentDescription = null,
                                                                    tint = SwissEmerald,
                                                                    modifier = Modifier.size(16.dp)
                                                                )
                                                                isCurrent -> CircularProgressIndicator(
                                                                    modifier = Modifier.size(14.dp),
                                                                    strokeWidth = 1.75.dp,
                                                                    color = SwissPrimaryBlue
                                                                )
                                                                else -> Box(
                                                                    modifier = Modifier
                                                                        .size(8.dp)
                                                                        .clip(CircleShape)
                                                                        .background(SwissBorder)
                                                                )
                                                            }
                                                            Text(
                                                                text = step,
                                                                fontFamily = InterFontFamily,
                                                                fontSize = 12.5.sp,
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
                            }

                            // 8. Specialized Tools (Single surface grid with 1.dp dividers)
                            item(key = "quick_actions_section") {
                                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                    QuantumSectionHeader(
                                        index = "04",
                                        title = "Specialized tools",
                                        trailing = "${DASHBOARD_QUICK_ACTIONS.size} shortcuts"
                                    )
                                    Surface(
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(16.dp),
                                        color = SwissSurface,
                                        border = BorderStroke(1.dp, SwissBorder)
                                    ) {
                                        Column(modifier = Modifier.fillMaxWidth()) {
                                            quickActionRows.forEachIndexed { rowIndex, rowItems ->
                                                Row(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .height(IntrinsicSize.Min)
                                                ) {
                                                    rowItems.forEachIndexed { colIndex, action ->
                                                        Row(
                                                            modifier = Modifier
                                                                .weight(1f)
                                                                .defaultMinSize(minHeight = 56.dp)
                                                                .clickable { onNavigate(action.third) }
                                                                .padding(horizontal = 14.dp, vertical = 12.dp)
                                                                .testTag("quick_action_${action.first.replace(" ", "_").lowercase()}"),
                                                            verticalAlignment = Alignment.CenterVertically,
                                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                                        ) {
                                                            Icon(
                                                                imageVector = action.second,
                                                                contentDescription = null,
                                                                tint = SwissPrimaryBlue,
                                                                modifier = Modifier.size(18.dp)
                                                            )
                                                            Text(
                                                                text = action.first,
                                                                fontFamily = InterFontFamily,
                                                                fontWeight = FontWeight.Medium,
                                                                fontSize = 13.sp,
                                                                color = SwissTextPrimary,
                                                                maxLines = 1,
                                                                overflow = TextOverflow.Ellipsis
                                                            )
                                                        }
                                                        if (colIndex < quickActionColumns - 1) {
                                                            VerticalDivider(
                                                                thickness = 1.dp,
                                                                color = SwissBorder,
                                                                modifier = Modifier.fillMaxHeight()
                                                            )
                                                        }
                                                    }
                                                    repeat(quickActionColumns - rowItems.size) { emptyIdx ->
                                                        Spacer(modifier = Modifier.weight(1f))
                                                        if (rowItems.size + emptyIdx < quickActionColumns - 1) {
                                                            VerticalDivider(
                                                                thickness = 1.dp,
                                                                color = SwissBorder,
                                                                modifier = Modifier.fillMaxHeight()
                                                            )
                                                        }
                                                    }
                                                }
                                                if (rowIndex < quickActionRows.lastIndex) {
                                                    HorizontalDivider(thickness = 1.dp, color = SwissBorder)
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            // 9. Workspace Overview (Single surface with 3 columns separated by 1.dp vertical dividers)
                            item(key = "workspace_metrics") {
                                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                    QuantumSectionHeader(
                                        index = "05",
                                        title = "Overview",
                                        trailing = ""
                                    )
                                    Surface(
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(16.dp),
                                        color = SwissSurface,
                                        border = BorderStroke(1.dp, SwissBorder)
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(IntrinsicSize.Min)
                                        ) {
                                            OverviewMetricCell(
                                                title = "Chats",
                                                value = totalChats.toString(),
                                                icon = Icons.Outlined.ChatBubbleOutline,
                                                modifier = Modifier.weight(1f)
                                            )
                                            VerticalDivider(
                                                thickness = 1.dp,
                                                color = SwissBorder,
                                                modifier = Modifier.fillMaxHeight()
                                            )
                                            OverviewMetricCell(
                                                title = "Decks",
                                                value = savedFlashcardDecks.size.toString(),
                                                icon = Icons.Outlined.Style,
                                                modifier = Modifier.weight(1f)
                                            )
                                            VerticalDivider(
                                                thickness = 1.dp,
                                                color = SwissBorder,
                                                modifier = Modifier.fillMaxHeight()
                                            )
                                            OverviewMetricCell(
                                                title = "Favorites",
                                                value = favoriteChats.size.toString(),
                                                icon = Icons.Outlined.StarOutline,
                                                modifier = Modifier.weight(1f)
                                            )
                                        }
                                    }
                                }
                            }

                            item(key = "bottom_slogan") {
                                NexoraBottomSloganBar(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(bottom = 8.dp)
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
private fun GroupedTileGridSurface(
    rows: List<List<WorkspaceTileSpec>>,
    columns: Int,
    onTileClick: (String) -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = SwissSurface,
        border = BorderStroke(1.dp, SwissBorder)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            rows.forEachIndexed { rowIdx, rowSpecs ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Min)
                ) {
                    rowSpecs.forEachIndexed { colIdx, spec ->
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 92.dp)
                                .clickable { onTileClick(spec.route) }
                                .padding(14.dp)
                                .testTag("workspace_tile_${spec.title.replace(" ", "_").lowercase()}"),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = spec.icon,
                                    contentDescription = spec.title,
                                    tint = SwissPrimaryBlue,
                                    modifier = Modifier.size(18.dp)
                                )
                                Icon(
                                    imageVector = Icons.AutoMirrored.Outlined.ArrowForward,
                                    contentDescription = null,
                                    tint = SwissTextMuted,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = spec.title,
                                    fontFamily = SpaceGroteskFontFamily,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = SwissTextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = spec.subtitle,
                                    fontFamily = InterFontFamily,
                                    fontSize = 12.sp,
                                    color = SwissTextSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        if (colIdx < columns - 1) {
                            VerticalDivider(
                                thickness = 1.dp,
                                color = SwissBorder,
                                modifier = Modifier.fillMaxHeight()
                            )
                        }
                    }
                    repeat(columns - rowSpecs.size) { emptyIdx ->
                        Spacer(modifier = Modifier.weight(1f))
                        if (rowSpecs.size + emptyIdx < columns - 1) {
                            VerticalDivider(
                                thickness = 1.dp,
                                color = SwissBorder,
                                modifier = Modifier.fillMaxHeight()
                            )
                        }
                    }
                }
                if (rowIdx < rows.lastIndex) {
                    HorizontalDivider(thickness = 1.dp, color = SwissBorder)
                }
            }
        }
    }
}

@Composable
private fun RecentActivityListRow(
    title: String,
    meta: String,
    icon: ImageVector,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 56.dp)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = SwissTextSecondary,
            modifier = Modifier.size(18.dp)
        )
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = title,
                fontFamily = InterFontFamily,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = SwissTextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = meta,
                fontFamily = InterFontFamily,
                fontSize = 12.sp,
                color = SwissTextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Icon(
            imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
            contentDescription = null,
            tint = SwissTextMuted,
            modifier = Modifier.size(18.dp)
        )
    }
}

@Composable
private fun SwissComposerChip(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .defaultMinSize(minHeight = 40.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(SwissBackground)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = SwissTextSecondary,
            modifier = Modifier.size(16.dp)
        )
        Text(
            text = label,
            fontFamily = InterFontFamily,
            fontSize = 12.5.sp,
            fontWeight = FontWeight.Medium,
            color = SwissTextPrimary
        )
    }
}

@Composable
private fun OverviewMetricCell(
    title: String,
    value: String,
    icon: ImageVector,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = SwissTextSecondary,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = value,
            fontFamily = JetBrainsMonoFontFamily,
            fontSize = 18.sp,
            fontWeight = FontWeight.SemiBold,
            color = SwissTextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = title,
            fontFamily = InterFontFamily,
            fontSize = 12.sp,
            color = SwissTextSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

// Preserved public helper components (used by secondary screens)
@Composable
fun QuickActionTile(
    title: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier
            .height(60.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag("quick_action_${title.replace(" ", "_").lowercase()}"),
        shape = RoundedCornerShape(16.dp),
        color = SwissSurface,
        border = BorderStroke(1.dp, SwissBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = SwissPrimaryBlue,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = title,
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 13.sp,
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
        border = BorderStroke(1.dp, SwissBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = SwissTextSecondary,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = value,
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 17.sp,
                fontWeight = FontWeight.SemiBold,
                color = SwissTextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = title,
                fontFamily = InterFontFamily,
                fontSize = 12.sp,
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
        shape = RoundedCornerShape(16.dp),
        color = SwissSurface,
        border = BorderStroke(1.dp, SwissBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = SwissTextSecondary,
                modifier = Modifier.size(18.dp)
            )
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = value,
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 14.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = SwissTextPrimary
                )
                Text(
                    text = title,
                    fontFamily = InterFontFamily,
                    fontSize = 11.5.sp,
                    color = SwissTextSecondary
                )
            }
        }
    }
}
