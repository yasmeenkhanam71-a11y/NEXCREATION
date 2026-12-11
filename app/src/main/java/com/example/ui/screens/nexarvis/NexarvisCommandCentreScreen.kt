package com.example.ui.screens.nexarvis

import android.Manifest
import android.app.Activity
import android.content.pm.PackageManager
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.ShowChart
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.service.MasterDeviceMode
import com.example.service.NexarvisAppPlugin
import com.example.service.NexarvisPluginAction
import com.example.service.NexarvisPluginCategory
import com.example.service.NexarvisTelemetry
import com.example.ui.components.NexarvisApprovalDialog
import com.example.ui.components.NexarvisAssistantOrb
import com.example.ui.components.NexarvisCommandBar
import com.example.ui.components.NexarvisNavSection
import com.example.ui.components.NexarvisSidebar
import com.example.ui.components.NexarvisStatusIndicator
import com.example.ui.components.NexarvisTaskCard
import com.example.ui.components.NexoraBrandedBackground
import com.example.ui.components.QuantumSectionHeader
import com.example.ui.components.QuantumTagPill
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.Nexarvis3DBevelBorderGradient
import com.example.ui.theme.Nexarvis3DCardSurfaceGradient
import com.example.ui.theme.NexarvisBg
import com.example.ui.theme.NexarvisBorder
import com.example.ui.theme.NexarvisCyan
import com.example.ui.theme.NexarvisError
import com.example.ui.theme.NexarvisMutedText
import com.example.ui.theme.NexarvisPrimaryBlue
import com.example.ui.theme.NexarvisSecondaryText
import com.example.ui.theme.NexarvisSuccess
import com.example.ui.theme.NexarvisSurface
import com.example.ui.theme.NexarvisSurfaceElevated
import com.example.ui.theme.NexarvisViolet
import com.example.ui.theme.NexarvisWarning
import com.example.ui.theme.NexarvisWhiteText
import com.example.ui.theme.SpaceGroteskFontFamily
import com.example.ui.viewmodel.NexarvisCoreState
import com.example.ui.viewmodel.NexarvisLogEntry
import com.example.ui.viewmodel.NexarvisViewModel

private val QUICK_COMMAND_SHORTCUTS = listOf(
    "System status" to "System status",
    "Flashlight" to "Toggle flashlight",
    "Time & Battery" to "What time is it and battery status",
    "Open NexLive" to "Open NexLive",
    "Academy Calculus" to "Search academy books for Calculus",
    "Compute 256*18" to "Calculate 256 * 18 + sqrt(144)",
    "PRISM Watchlist" to "Check PRISM watchlist",
    "BTC Alert (Approval)" to "Set PRISM price alert BTC 120000"
)

@Composable
fun NexarvisCommandCentreScreen(
    viewModel: NexarvisViewModel,
    operatorName: String?,
    onNavigate: (String) -> Unit,
    onBack: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val plugins by viewModel.plugins.collectAsStateWithLifecycle()
    val bgStatus by viewModel.backgroundStatus.collectAsStateWithLifecycle()
    val memories by viewModel.memories.collectAsStateWithLifecycle()
    val workflows by viewModel.workflows.collectAsStateWithLifecycle()
    val activities by viewModel.activities.collectAsStateWithLifecycle()

    val context = LocalContext.current
    val keyboardController = LocalSoftwareKeyboardController.current

    var selectedSection by rememberSaveable { mutableStateOf(NexarvisNavSection.COMMAND_CENTRE) }
    var commandText by rememberSaveable { mutableStateOf("") }
    var pluginSearch by rememberSaveable { mutableStateOf("") }
    var pluginCategory by remember { mutableStateOf<NexarvisPluginCategory?>(null) }
    var pendingPluginAction by remember { mutableStateOf<Pair<NexarvisAppPlugin, NexarvisPluginAction>?>(null) }

    // Sync live speech transcript into the command bar so the user can review/edit before or during submission
    LaunchedEffect(state.liveTranscript) {
        if (state.liveTranscript.isNotBlank()) {
            commandText = state.liveTranscript
        }
    }

    BackHandler { onBack() }

    val voiceSheetFallbackLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            viewModel.handleRecognizerIntentResult(result.data)
        }
    }

    fun launchSystemVoiceSheet() {
        try {
            voiceSheetFallbackLauncher.launch(viewModel.createVoiceFallbackIntent())
        } catch (_: Throwable) {
            viewModel.reportVoiceError("Voice service unavailable on this device — type any command below and press Send.")
        }
    }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            if (!viewModel.isSpeechRecognizerAvailable() || !viewModel.toggleVoiceListening()) {
                launchSystemVoiceSheet()
            }
        } else {
            viewModel.reportVoiceError("Microphone permission denied — typed command input remains ready.")
            Toast.makeText(context, "Microphone permission needed for voice commands", Toast.LENGTH_SHORT).show()
        }
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) viewModel.startBackgroundDaemon()
        else Toast.makeText(context, "Notification permission required for background relay", Toast.LENGTH_SHORT).show()
    }

    fun requestMicAndListen() {
        val hasMic = ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
        if (hasMic) {
            if (viewModel.isSpeechRecognizerAvailable()) {
                val started = viewModel.toggleVoiceListening()
                if (!started) launchSystemVoiceSheet()
            } else {
                launchSystemVoiceSheet()
            }
        } else {
            micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    fun requestStartDaemon() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val hasNotif = ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
            if (hasNotif) viewModel.startBackgroundDaemon()
            else notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            viewModel.startBackgroundDaemon()
        }
    }

    DisposableEffect(operatorName) {
        viewModel.onScreenActivated(operatorName)
        onDispose { viewModel.onScreenDeactivated() }
    }

    LaunchedEffect(state.pendingNavigationRoute) {
        val target = state.pendingNavigationRoute
        if (target != null) {
            viewModel.consumePendingNavigation()
            onNavigate(target)
        }
    }

    // Explicit Approval Gate Dialog (blocks consequential tools until approved)
    state.pendingApproval?.let { req ->
        NexarvisApprovalDialog(
            request = req,
            onApprove = { viewModel.approvePendingTask() },
            onDeny = { viewModel.denyPendingTask() }
        )
    }

    pendingPluginAction?.let { (plugin, action) ->
        NexarvisPluginActionDialog(
            plugin = plugin,
            action = action,
            onDismiss = { pendingPluginAction = null },
            onExecute = { params ->
                pendingPluginAction = null
                viewModel.executePluginAction(plugin, action, params)
            }
        )
    }

    NexoraBrandedBackground {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
                .testTag("nexarvis_command_centre_screen")
        ) {
            val isWide = maxWidth >= 820.dp

            Row(modifier = Modifier.fillMaxSize()) {
                // Wide/Tablet/Desktop-style Expandable Sidebar
                if (isWide) {
                    NexarvisSidebar(
                        selectedSection = selectedSection,
                        onSelectSection = { selectedSection = it }
                    )
                }

                // Main Command Workspace
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                ) {
                    NexarvisTopCommandBar(
                        coreState = state.coreState,
                        statusBanner = state.statusBanner,
                        voiceReplyEnabled = state.voiceReplyEnabled,
                        onBack = onBack,
                        onToggleVoice = { viewModel.toggleVoiceReplyEnabled() },
                        onRefresh = { viewModel.refreshTelemetry() },
                        onOpenProfile = { onNavigate("profile") },
                        onOpenActivity = { selectedSection = NexarvisNavSection.ACTIVITY }
                    )

                    // Compact phone navigation bar across all 7 NEXARVIS sections
                    if (!isWide) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(NexarvisSurface)
                                .horizontalScroll(rememberScrollState())
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            NexarvisNavSection.entries.forEach { sec ->
                                val selected = sec == selectedSection
                                Surface(
                                    shape = RoundedCornerShape(11.dp),
                                    color = if (selected) NexarvisPrimaryBlue else NexarvisSurfaceElevated,
                                    border = BorderStroke(1.dp, if (selected) NexarvisCyan else NexarvisBorder),
                                    modifier = Modifier
                                        .clickable { selectedSection = sec }
                                        .testTag("nexarvis_tab_${sec.name.lowercase()}")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = sec.icon,
                                            contentDescription = sec.label,
                                            tint = if (selected) Color.White else NexarvisCyan,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = sec.label,
                                            fontFamily = InterFontFamily,
                                            fontSize = 12.sp,
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                            color = if (selected) Color.White else NexarvisSecondaryText
                                        )
                                    }
                                }
                            }
                        }
                        HorizontalDivider(thickness = 1.dp, color = NexarvisBorder)
                    }

                    // Active Section Scrollable Content
                    LazyColumn(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        when (selectedSection) {
                            NexarvisNavSection.COMMAND_CENTRE -> {
                                // 1. Central 3D Holographic Orb + Honest Voice Status
                                item(key = "orb_hero") {
                                    Surface(
                                        shape = RoundedCornerShape(20.dp),
                                        color = NexarvisSurface,
                                        border = BorderStroke(1.2.dp, Nexarvis3DBevelBorderGradient),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .shadow(12.dp, RoundedCornerShape(20.dp), spotColor = NexarvisPrimaryBlue)
                                    ) {
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .background(Nexarvis3DCardSurfaceGradient)
                                                .padding(18.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(12.dp)
                                        ) {
                                            NexarvisStatusIndicator(
                                                coreState = state.coreState,
                                                label = state.statusBanner
                                            )

                                            NexarvisAssistantOrb(
                                                coreState = state.coreState,
                                                audioRms = state.audioRms,
                                                handsFreeActive = state.handsFreeEnabled,
                                                onCoreTap = { requestMicAndListen() },
                                                coreSize = 188.dp
                                            )

                                            state.lastVoiceError?.let { err ->
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                ) {
                                                    Text(
                                                        text = err,
                                                        fontFamily = InterFontFamily,
                                                        fontSize = 12.sp,
                                                        color = NexarvisWarning,
                                                        modifier = Modifier.weight(1f, fill = false)
                                                    )
                                                    Surface(
                                                        shape = RoundedCornerShape(8.dp),
                                                        color = NexarvisPrimaryBlue.copy(alpha = 0.22f),
                                                        border = BorderStroke(1.dp, NexarvisCyan.copy(alpha = 0.55f)),
                                                        modifier = Modifier
                                                            .clip(RoundedCornerShape(8.dp))
                                                            .clickable { launchSystemVoiceSheet() }
                                                            .testTag("nexarvis_voice_sheet_fallback_btn")
                                                    ) {
                                                        Text(
                                                            text = "Voice Sheet",
                                                            fontSize = 11.sp,
                                                            fontWeight = FontWeight.Bold,
                                                            color = NexarvisCyan,
                                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                                        )
                                                    }
                                                }
                                            }

                                            // Live Hardware Telemetry Strip
                                            TelemetryStripRow(telemetry = state.telemetry)
                                        }
                                    }
                                }

                                // 2. Quick Command & Automation Shortcuts
                                item(key = "quick_shortcuts") {
                                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        QuantumSectionHeader(index = "01", title = "Quick Directives & Shortcuts", trailing = "Tap to execute")
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .horizontalScroll(rememberScrollState()),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            QUICK_COMMAND_SHORTCUTS.forEach { (label, cmd) ->
                                                Surface(
                                                    shape = RoundedCornerShape(12.dp),
                                                    color = NexarvisSurfaceElevated,
                                                    border = BorderStroke(1.dp, NexarvisBorder),
                                                    modifier = Modifier
                                                        .clickable { viewModel.submitCommand(cmd) }
                                                        .testTag("nexarvis_quick_${label.lowercase().replace(" ", "_")}")
                                                ) {
                                                    Row(
                                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                    ) {
                                                        Icon(Icons.Rounded.Bolt, contentDescription = null, tint = NexarvisCyan, modifier = Modifier.size(15.dp))
                                                        Text(label, fontFamily = InterFontFamily, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = NexarvisWhiteText)
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }

                                // 3. Active Task Monitor (Compact Preview on Command Centre)
                                if (state.activeTasks.isNotEmpty()) {
                                    item(key = "active_task_preview") {
                                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                            QuantumSectionHeader(
                                                index = "02",
                                                title = "Active Task Monitor",
                                                trailing = "${state.activeTasks.size} total"
                                            )
                                            state.activeTasks.take(2).forEach { task ->
                                                NexarvisTaskCard(
                                                    task = task,
                                                    onApprove = { viewModel.approveTaskById(task.taskId) },
                                                    onCancel = { viewModel.cancelTask(task.taskId) },
                                                    onRetry = { viewModel.retryTask(task.taskId) }
                                                )
                                            }
                                        }
                                    }
                                }

                                // 4. Quick Capability Launchers
                                item(key = "connected_caps_strip") {
                                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        QuantumSectionHeader(index = "03", title = "Connected Capabilities", trailing = "${viewModel.registeredTools.size} tools")
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            QuickCapabilityTile(
                                                title = "ACADEMY",
                                                subtitle = "Science & Math",
                                                icon = Icons.Rounded.School,
                                                accent = NexarvisWarning,
                                                onClick = { onNavigate("nexora_academy") },
                                                modifier = Modifier.weight(1f)
                                            )
                                            QuickCapabilityTile(
                                                title = "PRISM",
                                                subtitle = "Markets",
                                                icon = Icons.Rounded.ShowChart,
                                                accent = NexarvisCyan,
                                                onClick = { onNavigate("nexora_prism") },
                                                modifier = Modifier.weight(1f)
                                            )
                                            QuickCapabilityTile(
                                                title = "Flows",
                                                subtitle = "${workflows.size} ready",
                                                icon = Icons.Rounded.PlayArrow,
                                                accent = NexarvisSuccess,
                                                onClick = { selectedSection = NexarvisNavSection.AUTOMATIONS },
                                                modifier = Modifier.weight(1f)
                                            )
                                        }
                                    }
                                }

                                // 5. Assistant Response & Recent Command History
                                item(key = "command_history") {
                                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            QuantumSectionHeader(
                                                index = "04",
                                                title = "Assistant Response & History",
                                                trailing = "${state.commandLog.size} entries",
                                                modifier = Modifier.weight(1f)
                                            )
                                            if (state.commandLog.isNotEmpty()) {
                                                IconButton(onClick = { viewModel.clearCommandLog() }) {
                                                    Icon(Icons.Rounded.DeleteSweep, contentDescription = "Clear Log", tint = NexarvisSecondaryText, modifier = Modifier.size(18.dp))
                                                }
                                            }
                                        }

                                        state.commandLog.take(8).forEach { entry ->
                                            NexarvisResponseCard(
                                                entry = entry,
                                                onSpeak = { viewModel.replayEntrySpeech(entry) },
                                                onOpenRoute = { route -> onNavigate(route) }
                                            )
                                        }
                                    }
                                }

                                // 6. Background Daemon & Installed App Plugins
                                item(key = "daemon_plugins") {
                                    NexarvisBackgroundDaemonCard(
                                        status = bgStatus,
                                        onStartDaemon = { requestStartDaemon() },
                                        onStopDaemon = { viewModel.stopBackgroundDaemon() },
                                        onToggleAutoBoot = { viewModel.setAutoStartOnBoot(it) },
                                        onToggleBgVoiceReply = { viewModel.setBackgroundVoiceReply(it) }
                                    )
                                }
                            }

                            NexarvisNavSection.TASKS -> {
                                item(key = "tasks_tab") {
                                    NexarvisTasksSection(
                                        tasks = state.activeTasks,
                                        onApprove = { viewModel.approveTaskById(it) },
                                        onCancel = { viewModel.cancelTask(it) },
                                        onRetry = { viewModel.retryTask(it) }
                                    )
                                }
                            }

                            NexarvisNavSection.AUTOMATIONS -> {
                                item(key = "automations_tab") {
                                    NexarvisAutomationsSection(
                                        workflows = workflows,
                                        onRunWorkflow = { viewModel.runWorkflow(it) },
                                        onCreateWorkflow = { n, d, t, k, v -> viewModel.createCustomWorkflow(n, d, t, k, v) },
                                        onDeleteWorkflow = { viewModel.deleteWorkflow(it) }
                                    )
                                }
                            }

                            NexarvisNavSection.CAPABILITIES -> {
                                item(key = "capabilities_tab") {
                                    NexarvisCapabilitiesSection(
                                        tools = viewModel.registeredTools,
                                        onNavigate = onNavigate,
                                        onQuickCommand = {
                                            selectedSection = NexarvisNavSection.COMMAND_CENTRE
                                            viewModel.submitCommand(it)
                                        }
                                    )
                                }
                                item(key = "plugins_subpanel") {
                                    val filteredPlugins = remember(plugins, pluginSearch, pluginCategory) {
                                        val q = pluginSearch.trim().lowercase()
                                        plugins.filter { p ->
                                            val matchCat = pluginCategory == null || p.category == pluginCategory
                                            val matchQuery = q.isEmpty() ||
                                                p.name.lowercase().contains(q) ||
                                                p.description.lowercase().contains(q)
                                            matchCat && matchQuery
                                        }
                                    }
                                    NexarvisPluginDirectorySection(
                                        plugins = filteredPlugins,
                                        totalCount = plugins.size,
                                        enabledCount = plugins.count { it.isEnabled },
                                        searchQuery = pluginSearch,
                                        onSearchChange = { pluginSearch = it },
                                        selectedCategory = pluginCategory,
                                        onSelectCategory = { pluginCategory = it },
                                        onRescanApps = { viewModel.refreshPlugins() },
                                        onToggleEnabled = { id, enabled -> viewModel.togglePlugin(id, enabled) },
                                        onRunAction = { plugin, action ->
                                            if (action.params.isEmpty()) {
                                                viewModel.executePluginAction(plugin, action)
                                            } else {
                                                pendingPluginAction = plugin to action
                                            }
                                        }
                                    )
                                }
                            }

                            NexarvisNavSection.MEMORY -> {
                                item(key = "memory_tab") {
                                    NexarvisMemorySection(
                                        memoryEnabled = state.memoryEnabled,
                                        memories = memories,
                                        onToggleGlobalMemory = { viewModel.setMemoryEnabled(it) },
                                        onSaveMemory = { cat, t, c, id, ver -> viewModel.saveMemory(cat, t, c, id, ver) },
                                        onToggleMemory = { rec, en -> viewModel.toggleMemoryItem(rec, en) },
                                        onDeleteMemory = { viewModel.deleteMemory(it) },
                                        onClearCategory = { viewModel.clearMemoryCategory(it) }
                                    )
                                }
                            }

                            NexarvisNavSection.ACTIVITY -> {
                                item(key = "activity_tab") {
                                    NexarvisActivitySection(
                                        activities = activities,
                                        onClearActivity = { viewModel.clearActivityHistory() }
                                    )
                                }
                            }

                            NexarvisNavSection.SETTINGS -> {
                                item(key = "settings_tab") {
                                    NexarvisSettingsSection(
                                        voiceReplyEnabled = state.voiceReplyEnabled,
                                        handsFreeEnabled = state.handsFreeEnabled,
                                        reviewTranscriptBeforeSend = state.reviewTranscriptBeforeSend,
                                        memoryEnabled = state.memoryEnabled,
                                        onToggleVoiceReply = { viewModel.toggleVoiceReplyEnabled() },
                                        onToggleHandsFree = { viewModel.toggleHandsFreeMode() },
                                        onToggleReviewTranscript = { viewModel.setReviewTranscriptBeforeSend(it) },
                                        onToggleMemory = { viewModel.setMemoryEnabled(it) }
                                    )
                                }
                            }
                        }
                    }

                    // Persistent Bottom Command Bar (Typed + Push-to-Talk + Stop Speaking)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(NexarvisBg)
                            .padding(horizontal = 12.dp, vertical = 10.dp)
                    ) {
                        NexarvisCommandBar(
                            commandText = commandText,
                            onCommandChange = {
                                commandText = it
                                viewModel.updateLiveTranscript(it)
                            },
                            onSubmit = {
                                if (commandText.isNotBlank()) {
                                    val cmd = commandText
                                    commandText = ""
                                    keyboardController?.hide()
                                    viewModel.submitCommand(cmd)
                                }
                            },
                            isListening = state.coreState == NexarvisCoreState.LISTENING,
                            isSpeaking = state.coreState == NexarvisCoreState.SPEAKING,
                            onVoiceTap = { requestMicAndListen() },
                            onStopSpeaking = { viewModel.stopSpeaking() }
                        )
                    }
                }

                // Wide-Screen Right-Side Live Task Inspector
                if (isWide) {
                    VerticalDivider(thickness = 1.dp, color = NexarvisBorder)
                    Column(
                        modifier = Modifier
                            .width(300.dp)
                            .fillMaxHeight()
                            .background(NexarvisSurface)
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        QuantumSectionHeader(index = "LIVE", title = "Task Inspector", trailing = "${state.activeTasks.size}")
                        if (state.activeTasks.isEmpty()) {
                            Text(
                                text = "No active tasks. Run a command or automation to inspect live step verification.",
                                fontFamily = InterFontFamily,
                                fontSize = 12.5.sp,
                                color = NexarvisSecondaryText
                            )
                        } else {
                            state.activeTasks.take(4).forEach { task ->
                                NexarvisTaskCard(
                                    task = task,
                                    onApprove = { viewModel.approveTaskById(task.taskId) },
                                    onCancel = { viewModel.cancelTask(task.taskId) },
                                    onRetry = { viewModel.retryTask(task.taskId) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun NexarvisTopCommandBar(
    coreState: NexarvisCoreState,
    statusBanner: String,
    voiceReplyEnabled: Boolean,
    onBack: () -> Unit,
    onToggleVoice: () -> Unit,
    onRefresh: () -> Unit,
    onOpenProfile: () -> Unit,
    onOpenActivity: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(NexarvisSurface)
            .padding(horizontal = 8.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onBack, modifier = Modifier.size(44.dp)) {
            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = NexarvisWhiteText)
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "NEXARVIS",
                fontFamily = SpaceGroteskFontFamily,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.2.sp,
                color = NexarvisWhiteText
            )
            Text(
                text = statusBanner,
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 10.sp,
                color = NexarvisCyan,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        IconButton(onClick = onToggleVoice, modifier = Modifier.size(42.dp)) {
            Icon(
                imageVector = if (voiceReplyEnabled) Icons.AutoMirrored.Rounded.VolumeUp else Icons.AutoMirrored.Rounded.VolumeOff,
                contentDescription = "Toggle Speech Output",
                tint = if (voiceReplyEnabled) NexarvisCyan else NexarvisMutedText,
                modifier = Modifier.size(20.dp)
            )
        }
        IconButton(onClick = onOpenActivity, modifier = Modifier.size(42.dp)) {
            Icon(Icons.Rounded.Notifications, contentDescription = "Activity Alerts", tint = NexarvisWhiteText, modifier = Modifier.size(20.dp))
        }
        IconButton(onClick = onRefresh, modifier = Modifier.size(42.dp)) {
            Icon(Icons.Rounded.Refresh, contentDescription = "Refresh Telemetry", tint = NexarvisWhiteText, modifier = Modifier.size(20.dp))
        }
        IconButton(onClick = onOpenProfile, modifier = Modifier.size(42.dp)) {
            Icon(Icons.Rounded.Person, contentDescription = "Profile", tint = NexarvisWhiteText, modifier = Modifier.size(20.dp))
        }
    }
    HorizontalDivider(thickness = 1.dp, color = NexarvisBorder)
}

@Composable
private fun TelemetryStripRow(telemetry: NexarvisTelemetry) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        TelemetryMiniChip(Icons.Rounded.BatteryChargingFull, "PWR", "${telemetry.batteryLevel}%", NexarvisSuccess, Modifier.weight(1f))
        TelemetryMiniChip(Icons.Rounded.Memory, "RAM", "${telemetry.ramUsagePercent}%", NexarvisCyan, Modifier.weight(1f))
        TelemetryMiniChip(Icons.Rounded.Speed, "STOR", "${telemetry.storageUsagePercent}%", NexarvisViolet, Modifier.weight(1f))
        TelemetryMiniChip(Icons.Rounded.Wifi, "NET", telemetry.networkStatus.take(6), NexarvisPrimaryBlue, Modifier.weight(1f))
    }
}

@Composable
private fun TelemetryMiniChip(
    icon: ImageVector,
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = NexarvisBg,
        border = BorderStroke(1.dp, NexarvisBorder)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Icon(icon, contentDescription = label, tint = accent, modifier = Modifier.size(16.dp))
            Text(value, fontFamily = JetBrainsMonoFontFamily, fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = NexarvisWhiteText, maxLines = 1)
            Text(label, fontFamily = JetBrainsMonoFontFamily, fontSize = 9.5.sp, color = NexarvisMutedText)
        }
    }
}

@Composable
private fun QuickCapabilityTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .shadow(6.dp, RoundedCornerShape(14.dp), spotColor = accent.copy(alpha = 0.35f))
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = NexarvisSurface,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.45f))
    ) {
        Column(
            modifier = Modifier
                .background(Nexarvis3DCardSurfaceGradient)
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(icon, contentDescription = title, tint = accent, modifier = Modifier.size(20.dp))
            Text(title, fontFamily = SpaceGroteskFontFamily, fontSize = 13.5.sp, fontWeight = FontWeight.Bold, color = NexarvisWhiteText)
            Text(subtitle, fontFamily = InterFontFamily, fontSize = 11.sp, color = NexarvisSecondaryText)
        }
    }
}

@Composable
private fun NexarvisResponseCard(
    entry: NexarvisLogEntry,
    onSpeak: () -> Unit,
    onOpenRoute: (String) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = NexarvisSurface,
        border = BorderStroke(1.dp, if (entry.isAlert) NexarvisError.copy(alpha = 0.6f) else NexarvisBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                QuantumTagPill(
                    text = entry.badge,
                    accentColor = if (entry.isAlert) NexarvisError else NexarvisCyan
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(entry.timestamp, fontFamily = JetBrainsMonoFontFamily, fontSize = 10.5.sp, color = NexarvisMutedText)
                    IconButton(onClick = onSpeak, modifier = Modifier.size(34.dp)) {
                        Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = "Speak Response", tint = NexarvisCyan, modifier = Modifier.size(16.dp))
                    }
                }
            }
            Text(
                text = "> ${entry.operatorCommand}",
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 11.5.sp,
                color = NexarvisSecondaryText
            )
            Text(
                text = entry.responseText,
                fontFamily = InterFontFamily,
                fontSize = 13.5.sp,
                color = NexarvisWhiteText,
                lineHeight = 20.sp
            )
            if (entry.navigateToRoute != null) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { onOpenRoute(entry.navigateToRoute) }
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, tint = NexarvisCyan, modifier = Modifier.size(14.dp))
                    Text("Open module", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = NexarvisCyan)
                }
            }
        }
    }
}
