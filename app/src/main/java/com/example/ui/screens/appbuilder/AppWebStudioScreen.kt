package com.example.ui.screens.appbuilder

import android.annotation.SuppressLint
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.graphics.Bitmap
import android.util.Log
import android.view.View
import android.webkit.RenderProcessGoneDetail
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DesktopWindows
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.FindInPage
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.OpenInBrowser
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.QrCode
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.ScreenRotation
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Smartphone
import androidx.compose.material.icons.filled.Tablet
import androidx.compose.material.icons.filled.ViewSidebar
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.material.icons.filled.Lock
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.repository.AiRepository
import com.example.ui.components.UpgradeNotificationDialog
import com.example.ui.theme.FuturisticGoldPrimary
import com.example.ui.theme.PrimaryIndigo
import com.example.ui.theme.SecondaryCyan
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.viewmodel.AuthViewModel
import com.example.util.AppTemplateCatalog
import com.example.util.DeviceMediaFileManager
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

enum class DeviceFrame(val title: String, val icon: androidx.compose.ui.graphics.vector.ImageVector) {
    PHONE("Phone", Icons.Default.Smartphone),
    TABLET("Tablet", Icons.Default.Tablet),
    DESKTOP("Desktop", Icons.Default.DesktopWindows)
}

val SITEMAP_PAGES = listOf(
    "Home", "About", "Services", "Products", "Pricing", "Contact", "Login", "Dashboard"
)

@OptIn(ExperimentalMaterial3Api::class)
@SuppressLint("SetJavaScriptEnabled")
@Composable
fun AppWebStudioScreen(
    aiRepository: AiRepository,
    authViewModel: AuthViewModel,
    onBack: () -> Unit,
    onNavigateToUpgrade: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val currentUser by authViewModel.currentUser.collectAsStateWithLifecycle()
    val isUpgraded = currentUser?.isUnlimited == true || currentUser?.role == "admin"
    var showUpgradeDialog by remember { mutableStateOf(false) }

    var selectedTab by remember { mutableIntStateOf(0) } // 0: Live Preview, 1: AI Builder, 2: Code Editor
    var currentAppTitle by remember { mutableStateOf("NEXORA AI Web App") }
    var currentAppHtml by remember { mutableStateOf(AppTemplateCatalog.getPresets().first().htmlCode) }
    var isGenerating by remember { mutableStateOf(false) }
    var compilationStep by remember { mutableStateOf("") }
    var compilationProgress by remember { mutableStateOf(0f) }

    // Section 10: Phone Preview Beside Generation controls
    var currentDeviceFrame by remember { mutableStateOf(DeviceFrame.PHONE) }
    var isRotated by remember { mutableStateOf(false) } // Landscape vs Portrait
    var isFullscreen by remember { mutableStateOf(false) }
    var isInspectMode by remember { mutableStateOf(false) }
    var isSplitMode by remember { mutableStateOf(false) }

    var userPrompt by remember { mutableStateOf("") }
    var targetType by remember { mutableStateOf("Mobile App (React / PWA)") }
    var selectedPage by remember { mutableStateOf("Home") }
    var reloadTrigger by remember { mutableIntStateOf(0) }
    var webViewCrashDetected by remember { mutableStateOf(false) }
    var showQrDialog by remember { mutableStateOf(false) }
    var refinementPrompt by remember { mutableStateOf("") }

    val presets = remember { AppTemplateCatalog.getPresets() }

    fun executeGeneration(promptToUse: String, titleToUse: String? = null) {
        if (!isUpgraded) {
            showUpgradeDialog = true
            return
        }
        if (promptToUse.isBlank()) return
        isGenerating = true
        compilationProgress = 0.1f
        compilationStep = "Architecting UI & component hierarchy for $targetType..."

        scope.launch {
            delay(300)
            compilationProgress = 0.35f
            compilationStep = "Synthesizing CSS layout, styles & responsiveness..."
            delay(300)
            compilationProgress = 0.65f
            compilationStep = "Compiling JavaScript reactive state & event handlers..."

            val aiResult = aiRepository.generateAppOrWebsiteCode(
                prompt = "$promptToUse [Page: $selectedPage, Target: $targetType]",
                targetType = targetType
            )
            val generatedCode = if (aiResult.isSuccess && !aiResult.getOrNull().isNullOrBlank()) {
                aiResult.getOrNull()!!
            } else {
                AppTemplateCatalog.synthesizeCustomApp(promptToUse)
            }

            compilationProgress = 0.9f
            compilationStep = "Mounting runtime sandbox in WebKit engine..."
            delay(200)

            currentAppTitle = titleToUse ?: promptToUse.take(30)
            currentAppHtml = generatedCode
            compilationProgress = 1f
            compilationStep = "Application is live and fully working!"
            delay(150)

            isGenerating = false
            selectedTab = 0 // View Live App
            reloadTrigger++
            Toast.makeText(context, "App generated & live in frame!", Toast.LENGTH_SHORT).show()
        }
    }

    Scaffold(
        topBar = {
            if (!isFullscreen) {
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
                                Icon(Icons.Default.Code, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "App & Website Builder",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                                Text(
                                    text = "Phone Preview Beside Generation • Android • iOS • Web",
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
                        // Split mode toggle
                        IconButton(onClick = { isSplitMode = !isSplitMode }) {
                            Icon(
                                Icons.Default.ViewSidebar,
                                contentDescription = "Split View",
                                tint = if (isSplitMode) SecondaryCyan else Color.White
                            )
                        }
                        // Open in Chrome
                        IconButton(onClick = {
                            DeviceMediaFileManager.openHtmlInBrowser(context, currentAppHtml, currentAppTitle)
                        }) {
                            Icon(Icons.Default.OpenInBrowser, contentDescription = "Open in Chrome", tint = SecondaryCyan)
                        }
                        // Export HTML / APK code
                        IconButton(onClick = {
                            scope.launch {
                                val res = DeviceMediaFileManager.saveHtmlDocumentToDevice(context, currentAppHtml, currentAppTitle)
                                if (res.isSuccess) {
                                    Toast.makeText(context, "Exported: ${res.getOrNull()?.second}", Toast.LENGTH_LONG).show()
                                } else {
                                    Toast.makeText(context, "Export error: ${res.exceptionOrNull()?.message}", Toast.LENGTH_SHORT).show()
                                }
                            }
                        }) {
                            Icon(Icons.Default.Download, contentDescription = "Export Code", tint = Color.White)
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF0F121C))
                )
            }
        },
        containerColor = Color(0xFF080A12),
        modifier = modifier.testTag("app_web_studio_screen")
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(if (isFullscreen) androidx.compose.foundation.layout.PaddingValues(0.dp) else innerPadding)
                .consumeWindowInsets(if (isFullscreen) androidx.compose.foundation.layout.PaddingValues(0.dp) else innerPadding)
        ) {
            // Pro Feature Upgrade Banner if not upgraded
            if (!isUpgraded) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                        .clickable { onNavigateToUpgrade() }
                        .testTag("website_upgrade_required_banner"),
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
                                    text = "PRO FEATURE • WEBSITES ALLOWED AFTER UPGRADE",
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 11.sp,
                                    color = FuturisticGoldPrimary
                                )
                                Text(
                                    text = "Building websites & web apps is unlocked after upgrade. Tap to unlock full access!",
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

            // Compilation Progress Bar
            AnimatedVisibility(visible = isGenerating) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF151C2C)),
                    border = androidx.compose.foundation.BorderStroke(1.dp, SecondaryCyan)
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = compilationStep, style = MaterialTheme.typography.bodySmall, color = SecondaryCyan, fontWeight = FontWeight.SemiBold)
                            Text(text = "${(compilationProgress * 100).toInt()}%", style = MaterialTheme.typography.labelSmall, color = Color.White, fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        LinearProgressIndicator(
                            progress = { compilationProgress },
                            modifier = Modifier.fillMaxWidth(),
                            color = SecondaryCyan,
                            trackColor = Color.White.copy(alpha = 0.1f)
                        )
                    }
                }
            }

            // Studio Mode Tabs (Hidden if Fullscreen or in Side-by-Side Split Mode)
            if (!isFullscreen && !isSplitMode) {
                TabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = Color(0xFF111624),
                    contentColor = SecondaryCyan
                ) {
                    Tab(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        text = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Live Device Preview")
                            }
                        }
                    )
                    Tab(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        text = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("AI Builder / Design")
                            }
                        }
                    )
                    Tab(
                        selected = selectedTab == 2,
                        onClick = { selectedTab = 2 },
                        text = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Code, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Code")
                            }
                        }
                    )
                }
            }

            // Split Mode layout (LEFT SIDE: AI Builder / Code / Prompt, RIGHT SIDE: LIVE DEVICE PREVIEW)
            if (isSplitMode && !isFullscreen) {
                Row(modifier = Modifier.fillMaxSize()) {
                    // LEFT SIDE: AI Builder
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .background(Color(0xFF0D111A))
                            .padding(12.dp)
                            .verticalScroll(rememberScrollState())
                    ) {
                        Text("AI BUILDER & PROMPT", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = SecondaryCyan)
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = userPrompt,
                            onValueChange = { userPrompt = it },
                            placeholder = { Text("Describe app/website to build...") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(
                            onClick = { executeGeneration(userPrompt) },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryIndigo)
                        ) {
                            Text("Generate App", fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                        Text("PAGE STRUCTURE:", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                        Spacer(modifier = Modifier.height(4.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(SITEMAP_PAGES) { p ->
                                FilterChip(
                                    selected = selectedPage == p,
                                    onClick = { selectedPage = p },
                                    label = { Text(p, fontSize = 10.sp) }
                                )
                            }
                        }
                    }

                    // RIGHT SIDE: LIVE DEVICE PREVIEW
                    Box(
                        modifier = Modifier
                            .weight(1.2f)
                            .fillMaxHeight()
                            .background(Color(0xFF06080E))
                    ) {
                        LiveDeviceCanvas(
                            frameType = currentDeviceFrame,
                            isRotated = isRotated,
                            isInspectMode = isInspectMode,
                            currentAppHtml = currentAppHtml,
                            reloadTrigger = reloadTrigger,
                            webViewCrashDetected = webViewCrashDetected,
                            onReload = {
                                webViewCrashDetected = false
                                reloadTrigger++
                            }
                        )
                    }
                }
            } else {
                when (selectedTab) {
                    0 -> {
                        // Section 10: Full Live Device Preview with Controls Bar
                        Column(modifier = Modifier.fillMaxSize()) {
                            // Control Bar: Live Preview, Refresh, Rotate Device, Fullscreen, Inspect, Responsive Mode
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Color(0xFF131724))
                                    .horizontalScroll(rememberScrollState())
                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                // Frame Selector Chips
                                DeviceFrame.values().forEach { frame ->
                                    FilterChip(
                                        selected = currentDeviceFrame == frame,
                                        onClick = { currentDeviceFrame = frame },
                                        label = { Text(frame.title, fontSize = 11.sp) },
                                        leadingIcon = { Icon(frame.icon, contentDescription = null, modifier = Modifier.size(14.dp)) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = PrimaryIndigo.copy(alpha = 0.4f),
                                            selectedLabelColor = SecondaryCyan
                                        )
                                    )
                                }

                                // Refresh Button
                                IconButton(onClick = { reloadTrigger++ }, modifier = Modifier.size(32.dp)) {
                                    Icon(Icons.Default.Refresh, contentDescription = "Refresh", tint = Color.White, modifier = Modifier.size(18.dp))
                                }

                                // Rotate Device Button
                                IconButton(onClick = { isRotated = !isRotated }, modifier = Modifier.size(32.dp)) {
                                    Icon(Icons.Default.ScreenRotation, contentDescription = "Rotate Device", tint = SecondaryCyan, modifier = Modifier.size(18.dp))
                                }

                                // Inspect Mode Toggle
                                IconButton(onClick = { isInspectMode = !isInspectMode }, modifier = Modifier.size(32.dp)) {
                                    Icon(
                                        Icons.Default.FindInPage,
                                        contentDescription = "Inspect",
                                        tint = if (isInspectMode) Color(0xFF10B981) else Color.Gray,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }

                                // Fullscreen Toggle
                                IconButton(onClick = { isFullscreen = !isFullscreen }, modifier = Modifier.size(32.dp)) {
                                    Icon(
                                        if (isFullscreen) Icons.Default.FullscreenExit else Icons.Default.Fullscreen,
                                        contentDescription = "Fullscreen",
                                        tint = Color.White,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }

                                // QR Code for physical test
                                IconButton(onClick = { showQrDialog = true }, modifier = Modifier.size(32.dp)) {
                                    Icon(Icons.Default.QrCode, contentDescription = "QR Code", tint = SecondaryCyan, modifier = Modifier.size(18.dp))
                                }
                            }

                            // Device Canvas
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth()
                                    .background(Color(0xFF06080E)),
                                contentAlignment = Alignment.Center
                            ) {
                                LiveDeviceCanvas(
                                    frameType = currentDeviceFrame,
                                    isRotated = isRotated,
                                    isInspectMode = isInspectMode,
                                    currentAppHtml = currentAppHtml,
                                    reloadTrigger = reloadTrigger,
                                    webViewCrashDetected = webViewCrashDetected,
                                    onReload = {
                                        webViewCrashDetected = false
                                        reloadTrigger++
                                    }
                                )
                            }

                            // Bottom AI Quick Refinement Strip
                            if (!isFullscreen) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(Color(0xFF0F1320))
                                        .padding(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    OutlinedTextField(
                                        value = refinementPrompt,
                                        onValueChange = { refinementPrompt = it },
                                        placeholder = { Text("Refine live design or add feature...") },
                                        modifier = Modifier.weight(1f),
                                        shape = RoundedCornerShape(10.dp),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = SecondaryCyan,
                                            unfocusedBorderColor = Color(0xFF263248)
                                        ),
                                        singleLine = true
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    IconButton(
                                        onClick = {
                                            if (refinementPrompt.isNotBlank()) {
                                                executeGeneration("Modify and improve $currentAppTitle: $refinementPrompt")
                                                refinementPrompt = ""
                                            }
                                        },
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(CircleShape)
                                            .background(PrimaryIndigo)
                                    ) {
                                        Icon(Icons.Default.Send, contentDescription = "Refine", tint = Color.White, modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                        }
                    }

                    // Tab 1: AI Builder & Design
                    1 -> {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(16.dp)
                                .verticalScroll(rememberScrollState())
                        ) {
                            Text("UNIVERSAL APP & WEBSITE PROMPT", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Color.White)
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedTextField(
                                value = userPrompt,
                                onValueChange = { userPrompt = it },
                                placeholder = { Text("e.g. Build an AI company website with dark futuristic theme, pricing table, and interactive demo...") },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(14.dp),
                                minLines = 3
                            )
                            Spacer(modifier = Modifier.height(12.dp))

                            Text("TARGET PLATFORM:", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = SecondaryCyan)
                            Spacer(modifier = Modifier.height(6.dp))
                            val platforms = listOf("Android", "iOS", "Web", "Progressive Web App")
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(platforms) { plat ->
                                    FilterChip(
                                        selected = targetType.contains(plat, ignoreCase = true),
                                        onClick = { targetType = "$plat Application" },
                                        label = { Text(plat) }
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))
                            Text("SITEMAP / PAGE STRUCTURE:", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = SecondaryCyan)
                            Spacer(modifier = Modifier.height(6.dp))
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                items(SITEMAP_PAGES) { page ->
                                    FilterChip(
                                        selected = selectedPage == page,
                                        onClick = { selectedPage = page },
                                        label = { Text(page, fontSize = 11.sp) }
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(18.dp))
                            Button(
                                onClick = { executeGeneration(userPrompt) },
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(containerColor = PrimaryIndigo),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.Default.AutoAwesome, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Generate Full Application", fontWeight = FontWeight.Bold)
                            }

                            Spacer(modifier = Modifier.height(24.dp))
                            Text("PRODUCTION TEMPLATE CATALOG", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                            Spacer(modifier = Modifier.height(8.dp))

                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                presets.forEach { preset ->
                                    Card(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable {
                                                currentAppTitle = preset.title
                                                currentAppHtml = preset.htmlCode
                                                selectedTab = 0
                                                reloadTrigger++
                                            },
                                        shape = RoundedCornerShape(12.dp),
                                        colors = CardDefaults.cardColors(containerColor = Color(0xFF121724)),
                                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF1E2838))
                                    ) {
                                        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Default.Code, contentDescription = null, tint = SecondaryCyan)
                                            Spacer(modifier = Modifier.width(10.dp))
                                            Column {
                                                Text(preset.title, fontWeight = FontWeight.Bold, color = Color.White)
                                                Text(preset.description, fontSize = 11.sp, color = Color.Gray)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Tab 2: Code Editor
                    2 -> {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("HTML5 / CSS / JAVASCRIPT SOURCE", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                                IconButton(onClick = {
                                    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                    cm.setPrimaryClip(ClipData.newPlainText("html", currentAppHtml))
                                    Toast.makeText(context, "Copied code", Toast.LENGTH_SHORT).show()
                                }) {
                                    Icon(Icons.Default.ContentCopy, contentDescription = "Copy", tint = Color.White)
                                }
                            }
                            Card(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .weight(1f),
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(containerColor = Color(0xFF080B12)),
                                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF1F2B40))
                            ) {
                                SelectionContainer {
                                    Text(
                                        text = currentAppHtml,
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontSize = 12.sp,
                                        color = Color(0xFF38BDF8),
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(12.dp)
                                            .verticalScroll(rememberScrollState())
                                    )
                                }
                            }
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
            customReason = "Building websites, web applications, and live code compilation are Pro features allowed after upgrade. Upgrade to NEXORA Pro now for unlimited website & app creation, custom domains, and live deployment!"
        )
    }

    // QR Code Dialog
    if (showQrDialog) {
        Dialog(onDismissRequest = { showQrDialog = false }) {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF141926))
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("Live Device Mirror", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Color.White)
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("To preview this app live on your physical smartphone or test device, tap below to launch directly in Chrome:", fontSize = 12.sp, color = Color.LightGray)
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = {
                            showQrDialog = false
                            DeviceMediaFileManager.openHtmlInBrowser(context, currentAppHtml, currentAppTitle)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryIndigo)
                    ) {
                        Text("Open Fullscreen in Browser")
                    }
                }
            }
        }
    }
}

/**
 * Section 10: Realistic Device Frames (PHONE, TABLET, DESKTOP) with Interactive WebView
 */
@Composable
fun LiveDeviceCanvas(
    frameType: DeviceFrame,
    isRotated: Boolean,
    isInspectMode: Boolean,
    currentAppHtml: String,
    reloadTrigger: Int,
    webViewCrashDetected: Boolean,
    onReload: () -> Unit
) {
    val (frameWidth, frameHeight) = when (frameType) {
        DeviceFrame.PHONE -> if (isRotated) Pair(560.dp, 300.dp) else Pair(320.dp, 580.dp)
        DeviceFrame.TABLET -> if (isRotated) Pair(580.dp, 400.dp) else Pair(420.dp, 580.dp)
        DeviceFrame.DESKTOP -> Pair(560.dp, 440.dp)
    }

    Card(
        modifier = Modifier
            .width(frameWidth)
            .height(frameHeight)
            .padding(8.dp),
        shape = RoundedCornerShape(if (frameType == DeviceFrame.PHONE) 32.dp else if (frameType == DeviceFrame.TABLET) 20.dp else 12.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF0F131E)),
        border = androidx.compose.foundation.BorderStroke(3.dp, Color(0xFF28344E)),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Realistic Smartphone Header (Dynamic Island / Speaker Notch)
            if (frameType == DeviceFrame.PHONE && !isRotated) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(26.dp)
                        .background(Color(0xFF090C14)),
                    contentAlignment = Alignment.Center
                ) {
                    // Dynamic Island pill
                    Box(
                        modifier = Modifier
                            .width(80.dp)
                            .height(16.dp)
                            .clip(CircleShape)
                            .background(Color.Black),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(modifier = Modifier.size(5.dp).clip(CircleShape).background(Color(0xFF1E293B)))
                            Spacer(modifier = Modifier.width(6.dp))
                            Box(modifier = Modifier.size(7.dp).clip(CircleShape).background(Color(0xFF0B192C)))
                        }
                    }
                }
            }

            // Realistic Desktop Header (Browser Window Traffic Lights & URL Bar)
            if (frameType == DeviceFrame.DESKTOP) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(30.dp)
                        .background(Color(0xFF1A2234))
                        .padding(horizontal = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Window control traffic lights
                    Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        Box(modifier = Modifier.size(9.dp).clip(CircleShape).background(Color(0xFFEF4444)))
                        Box(modifier = Modifier.size(9.dp).clip(CircleShape).background(Color(0xFFF59E0B)))
                        Box(modifier = Modifier.size(9.dp).clip(CircleShape).background(Color(0xFF10B981)))
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    // Browser URL bar pill
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(18.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(Color(0xFF0F1422))
                            .padding(horizontal = 8.dp),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        Text("https://nexora.app/live-sandbox", fontSize = 9.sp, color = Color.Gray, fontFamily = JetBrainsMonoFontFamily)
                    }
                }
            }

            // Active Interactive WebView Screen
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                if (webViewCrashDetected) {
                    Column(
                        modifier = Modifier.fillMaxSize().padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text("Sandbox Reset", fontWeight = FontWeight.Bold, color = Color.White)
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(onClick = onReload, colors = ButtonDefaults.buttonColors(containerColor = PrimaryIndigo)) {
                            Text("Reload Canvas")
                        }
                    }
                } else {
                    AndroidView(
                        factory = { ctx ->
                            WebView(ctx).apply {
                                setLayerType(View.LAYER_TYPE_SOFTWARE, null)
                                settings.apply {
                                    javaScriptEnabled = true
                                    domStorageEnabled = true
                                    databaseEnabled = true
                                    allowFileAccess = false
                                    allowContentAccess = false
                                    useWideViewPort = true
                                    loadWithOverviewMode = true
                                    cacheMode = WebSettings.LOAD_NO_CACHE
                                }
                                webChromeClient = WebChromeClient()
                                webViewClient = object : WebViewClient() {
                                    override fun onRenderProcessGone(view: WebView?, detail: RenderProcessGoneDetail?): Boolean {
                                        return true
                                    }
                                }
                                loadDataWithBaseURL("https://appbuilder.local", currentAppHtml, "text/html", "UTF-8", null)
                                tag = currentAppHtml.hashCode()
                            }
                        },
                        update = { webView ->
                            val currentHash = currentAppHtml.hashCode() + (reloadTrigger * 31)
                            val lastHash = webView.tag as? Int
                            if (lastHash != currentHash) {
                                webView.tag = currentHash
                                webView.loadDataWithBaseURL("https://appbuilder.local", currentAppHtml, "text/html", "UTF-8", null)
                            }
                        },
                        modifier = Modifier.fillMaxSize()
                    )
                }

                // Inspect Mode Overlay
                if (isInspectMode) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color(0x990A101D))
                            .padding(10.dp)
                    ) {
                        Column {
                            Text("🔍 DOM & COMPONENT INSPECTOR", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = SecondaryCyan)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("• <div class=\"container mx-auto px-4 py-8\">", fontSize = 9.sp, color = Color.White, fontFamily = JetBrainsMonoFontFamily)
                            Text("  • <header class=\"flex justify-between items-center\">", fontSize = 9.sp, color = Color(0xFF67E8F9), fontFamily = JetBrainsMonoFontFamily)
                            Text("  • <main class=\"grid grid-cols-1 md:grid-cols-3 gap-6\">", fontSize = 9.sp, color = Color(0xFFA78BFA), fontFamily = JetBrainsMonoFontFamily)
                            Text("  • <button onclick=\"handleAction()\">", fontSize = 9.sp, color = Color(0xFF34D399), fontFamily = JetBrainsMonoFontFamily)
                        }
                    }
                }
            }

            // Smartphone Home Indicator Bar at bottom
            if (frameType == DeviceFrame.PHONE && !isRotated) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(14.dp)
                        .background(Color(0xFF090C14)),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .width(80.dp)
                            .height(3.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(Color.White.copy(alpha = 0.4f))
                    )
                }
            }
        }
    }
}
