package com.example.ui.screens.automation

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AltRoute
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BatteryAlert
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Devices
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Launch
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.ActionField
import com.example.data.model.AppPlugDefinition
import com.example.data.model.AutomationExecutionLog
import com.example.data.model.AutomationStep
import com.example.data.model.AutomationTrigger
import com.example.data.model.AutomationWorkflow
import com.example.data.model.PlugActionDefinition
import com.example.data.model.TriggerType
import com.example.service.AutomationWorkStudioEngine
import com.example.ui.theme.FuturisticGoldPrimary
import com.example.ui.theme.PrimaryIndigo
import com.example.ui.theme.SecondaryCyan
import com.example.ui.theme.JetBrainsMonoFontFamily

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AutomationWorkStudioScreen(
    automationEngine: AutomationWorkStudioEngine,
    onBack: () -> Unit,
    onNavigateToDeviceControl: () -> Unit
) {
    BackHandler { onBack() }
    val context = LocalContext.current

    val workflows by automationEngine.workflows.collectAsStateWithLifecycle()
    val executionLogs by automationEngine.executionLogs.collectAsStateWithLifecycle()
    val isExecuting by automationEngine.isExecuting.collectAsStateWithLifecycle()
    val liveLogs by automationEngine.liveExecutionProgress.collectAsStateWithLifecycle()

    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("My Workflows", "Pluggable Apps Hub", "Ready Recipes", "Execution Terminal")

    var showEditDialog by remember { mutableStateOf(false) }
    var workflowToEdit by remember { mutableStateOf<AutomationWorkflow?>(null) }
    var showLiveConsoleDialog by remember { mutableStateOf(false) }

    // Plugs overview selection
    var selectedPlugForTesting by remember { mutableStateOf<AppPlugDefinition?>(null) }

    Scaffold(
        containerColor = Color(0xFF090D16),
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "AUTOMATION WORK STUDIO",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White,
                                letterSpacing = 1.sp
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(Color(0xFF8B5CF6).copy(alpha = 0.3f))
                                    .border(0.8.dp, Color(0xFF8B5CF6), RoundedCornerShape(4.dp))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "PLUG ALL APPS",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFC4B5FD)
                                )
                            }
                        }
                        Text(
                            text = "Chain cross-app triggers, devices, AI, and system macros",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.Gray,
                            fontSize = 10.sp
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("automation_back_btn")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                actions = {
                    OutlinedButton(
                        onClick = onNavigateToDeviceControl,
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = SecondaryCyan),
                        border = BorderStroke(1.dp, SecondaryCyan),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        modifier = Modifier.padding(end = 8.dp).testTag("automation_goto_device_btn")
                    ) {
                        Icon(Icons.Default.Tune, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Device Hub", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF0D1322))
            )
        },
        floatingActionButton = {
            if (selectedTab == 0) {
                FloatingActionButton(
                    onClick = {
                        workflowToEdit = null
                        showEditDialog = true
                    },
                    containerColor = PrimaryIndigo,
                    contentColor = Color.White,
                    modifier = Modifier.testTag("automation_create_workflow_fab")
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Create Workflow")
                }
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Execution Status Notification Banner
            if (isExecuting) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF8B5CF6).copy(alpha = 0.25f))
                        .clickable { showLiveConsoleDialog = true }
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Terminal, contentDescription = null, tint = SecondaryCyan, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Workflow Executing... Tap for live terminal logs", fontSize = 11.sp, color = Color.White, fontWeight = FontWeight.Bold)
                        }
                        Text("VIEW", fontSize = 11.sp, color = SecondaryCyan, fontWeight = FontWeight.ExtraBold)
                    }
                }
            }

            // Tabs
            ScrollableTabRow(
                selectedTabIndex = selectedTab,
                containerColor = Color(0xFF0B101E),
                contentColor = SecondaryCyan,
                edgePadding = 12.dp,
                indicator = { tabPositions ->
                    TabRowDefaults.SecondaryIndicator(
                        Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                        color = SecondaryCyan
                    )
                }
            ) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        text = {
                            Text(
                                text = title,
                                fontSize = 12.sp,
                                fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Normal,
                                color = if (selectedTab == index) SecondaryCyan else Color.Gray
                            )
                        }
                    )
                }
            }

            // Tab View
            Box(modifier = Modifier.fillMaxSize().padding(14.dp)) {
                when (selectedTab) {
                    0 -> MyWorkflowsTab(
                        workflows = workflows,
                        onRun = { wf ->
                            automationEngine.executeWorkflow(wf)
                            showLiveConsoleDialog = true
                        },
                        onToggle = { id, enabled -> automationEngine.toggleWorkflow(id, enabled) },
                        onEdit = { wf ->
                            workflowToEdit = wf
                            showEditDialog = true
                        },
                        onDuplicate = { id ->
                            automationEngine.duplicateWorkflow(id)
                            Toast.makeText(context, "Workflow duplicated", Toast.LENGTH_SHORT).show()
                        },
                        onDelete = { id ->
                            automationEngine.deleteWorkflow(id)
                            Toast.makeText(context, "Workflow removed", Toast.LENGTH_SHORT).show()
                        },
                        onCreateNew = {
                            workflowToEdit = null
                            showEditDialog = true
                        }
                    )
                    1 -> PluggableAppsHubTab(
                        plugs = automationEngine.availablePlugs,
                        onTestPlug = { plug -> selectedPlugForTesting = plug }
                    )
                    2 -> ReadyRecipesTab(
                        onImportRecipe = { recipe ->
                            automationEngine.saveWorkflow(recipe)
                            Toast.makeText(context, "Imported '${recipe.title}'!", Toast.LENGTH_SHORT).show()
                            selectedTab = 0
                        }
                    )
                    3 -> ExecutionTerminalTab(
                        logs = executionLogs,
                        onClearLogs = {
                            automationEngine.clearExecutionLogs()
                            Toast.makeText(context, "Cleared logs", Toast.LENGTH_SHORT).show()
                        }
                    )
                }
            }
        }
    }

    // Edit or Create Workflow Dialog
    if (showEditDialog) {
        WorkflowBuilderDialog(
            initialWorkflow = workflowToEdit,
            availablePlugs = automationEngine.availablePlugs,
            onDismiss = { showEditDialog = false },
            onSave = { wf ->
                automationEngine.saveWorkflow(wf)
                showEditDialog = false
                Toast.makeText(context, "Saved '${wf.title}'", Toast.LENGTH_SHORT).show()
            }
        )
    }

    // Live Console Terminal Dialog
    if (showLiveConsoleDialog) {
        LiveTerminalDialog(
            logs = liveLogs,
            isExecuting = isExecuting,
            onDismiss = { showLiveConsoleDialog = false }
        )
    }

    // Plug quick test dialog
    if (selectedPlugForTesting != null) {
        val plug = selectedPlugForTesting!!
        Dialog(onDismissRequest = { selectedPlugForTesting = null }) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF111827)),
                border = BorderStroke(1.dp, Color(0xFF1F2937))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("PLUG: ${plug.name.uppercase()}", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        IconButton(onClick = { selectedPlugForTesting = null }) {
                            Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.Gray)
                        }
                    }
                    Text(plug.description, fontSize = 11.sp, color = Color.Gray)
                    Spacer(modifier = Modifier.height(14.dp))
                    Text("SUPPORTED ACTIONS:", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = SecondaryCyan)
                    Spacer(modifier = Modifier.height(6.dp))

                    plug.actions.forEach { action ->
                        Card(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                            shape = RoundedCornerShape(8.dp),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFF1A2338))
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text(action.label, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                Text(action.description, fontSize = 10.sp, color = Color.LightGray)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = {
                            selectedPlugForTesting = null
                            workflowToEdit = AutomationWorkflow(
                                title = "Custom ${plug.name} Automation",
                                description = "Automates ${plug.name} with custom action chain",
                                steps = listOf(
                                    AutomationStep(
                                        plugId = plug.id,
                                        plugName = plug.name,
                                        actionId = plug.actions.firstOrNull()?.id ?: "action",
                                        actionLabel = plug.actions.firstOrNull()?.label ?: "Action",
                                        parameters = plug.actions.firstOrNull()?.fields?.associate { it.key to (it.defaultValue.ifEmpty { "value" }) } ?: emptyMap()
                                    )
                                )
                            )
                            showEditDialog = true
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryIndigo),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Build Automation With This Plug", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun MyWorkflowsTab(
    workflows: List<AutomationWorkflow>,
    onRun: (AutomationWorkflow) -> Unit,
    onToggle: (String, Boolean) -> Unit,
    onEdit: (AutomationWorkflow) -> Unit,
    onDuplicate: (String) -> Unit,
    onDelete: (String) -> Unit,
    onCreateNew: () -> Unit
) {
    if (workflows.isEmpty()) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(Icons.Default.AltRoute, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(48.dp))
            Spacer(modifier = Modifier.height(12.dp))
            Text("No Automations Configured", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
            Spacer(modifier = Modifier.height(6.dp))
            Text("Create a new workflow or pick one from 'Ready Recipes'", fontSize = 12.sp, color = Color.Gray)
            Spacer(modifier = Modifier.height(16.dp))
            Button(onClick = onCreateNew, colors = ButtonDefaults.buttonColors(containerColor = PrimaryIndigo)) {
                Text("Create First Automation", fontSize = 12.sp)
            }
        }
    } else {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(workflows) { wf ->
                WorkflowCard(
                    workflow = wf,
                    onRun = { onRun(wf) },
                    onToggle = { onToggle(wf.id, it) },
                    onEdit = { onEdit(wf) },
                    onDuplicate = { onDuplicate(wf.id) },
                    onDelete = { onDelete(wf.id) }
                )
            }
        }
    }
}

@Composable
private fun WorkflowCard(
    workflow: AutomationWorkflow,
    onRun: () -> Unit,
    onToggle: (Boolean) -> Unit,
    onEdit: () -> Unit,
    onDuplicate: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF111827)),
        border = BorderStroke(1.dp, Color(0xFF1F2937))
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            // Header Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(PrimaryIndigo.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.AltRoute, contentDescription = null, tint = SecondaryCyan, modifier = Modifier.size(18.dp))
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(workflow.title, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(3.dp))
                                    .background(Color(0xFF1F2937))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(workflow.trigger.type.displayName, fontSize = 9.sp, color = SecondaryCyan)
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("• ${workflow.steps.size} Plugs", fontSize = 10.sp, color = Color.Gray)
                        }
                    }
                }

                Switch(
                    checked = workflow.isEnabled,
                    onCheckedChange = onToggle,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = SecondaryCyan,
                        checkedTrackColor = SecondaryCyan.copy(alpha = 0.4f)
                    )
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
            Text(workflow.description, fontSize = 11.sp, color = Color.LightGray)

            Spacer(modifier = Modifier.height(10.dp))
            // Plugs chain preview
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                workflow.steps.forEachIndexed { index, step ->
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(Color(0xFF1E283D))
                            .border(0.6.dp, Color(0xFF334155), RoundedCornerShape(6.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text("${index + 1}. ${step.plugName}", fontSize = 10.sp, color = Color.White)
                    }
                    if (index < workflow.steps.size - 1) {
                        Text("→", fontSize = 10.sp, color = Color.Gray)
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            // Actions Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    IconButton(onClick = onEdit, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Default.Edit, contentDescription = "Edit", tint = Color.Gray, modifier = Modifier.size(16.dp))
                    }
                    IconButton(onClick = onDuplicate, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Default.ContentCopy, contentDescription = "Duplicate", tint = Color.Gray, modifier = Modifier.size(16.dp))
                    }
                    IconButton(onClick = onDelete, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color(0xFFEF4444), modifier = Modifier.size(16.dp))
                    }
                }

                Button(
                    onClick = onRun,
                    enabled = workflow.isEnabled,
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryIndigo),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Run Now", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun PluggableAppsHubTab(
    plugs: List<AppPlugDefinition>,
    onTestPlug: (AppPlugDefinition) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        Text("PLUGGABLE APP ECOSYSTEM (10 CONNECTORS)", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
        Spacer(modifier = Modifier.height(8.dp))

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(plugs) { plug ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF111827)),
                    border = BorderStroke(1.dp, Color(0xFF1F2937))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(plug.name, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                Spacer(modifier = Modifier.width(8.dp))
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(Color(0xFF10B981).copy(alpha = 0.2f))
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text("PLUGGED", fontSize = 8.sp, fontWeight = FontWeight.Bold, color = Color(0xFF10B981))
                                }
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(plug.description, fontSize = 11.sp, color = Color.Gray)
                            Spacer(modifier = Modifier.height(6.dp))
                            Text("${plug.actions.size} Actions available", fontSize = 10.sp, color = SecondaryCyan)
                        }

                        Button(
                            onClick = { onTestPlug(plug) },
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E283D)),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text("Configure", fontSize = 11.sp, color = Color.White)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ReadyRecipesTab(
    onImportRecipe: (AutomationWorkflow) -> Unit
) {
    val recipes = listOf(
        AutomationWorkflow(
            title = "🌅 Executive Morning Rise",
            description = "AI creates daily priorities -> Media volume 50% -> Dispatches WhatsApp greeting -> Starts Spotify Morning playlist.",
            steps = listOf(
                AutomationStep(plugId = "ai_brain", plugName = "NEXORA AI Brain", actionId = "generate_content", actionLabel = "Generate Briefing"),
                AutomationStep(plugId = "device_controller", plugName = "Whole Device Controller", actionId = "set_volume", actionLabel = "Set Volume 50%"),
                AutomationStep(plugId = "spotify", plugName = "Spotify", actionId = "play_search", actionLabel = "Play Morning Acoustic")
            )
        ),
        AutomationWorkflow(
            title = "💼 Full Deep Focus Lockdown",
            description = "Mute all notifications -> Keep screen awake -> Haptic trigger -> Launch YouTube coding lofi stream.",
            steps = listOf(
                AutomationStep(plugId = "device_controller", plugName = "Whole Device Controller", actionId = "set_volume", actionLabel = "Mute All"),
                AutomationStep(plugId = "device_controller", plugName = "Whole Device Controller", actionId = "keep_screen_awake", actionLabel = "Keep Screen Awake"),
                AutomationStep(plugId = "youtube", plugName = "YouTube", actionId = "search_video", actionLabel = "Search Lofi")
            )
        ),
        AutomationWorkflow(
            title = "🚗 Commute & Drive Routine",
            description = "Volume to 85% -> Open Maps Turn-by-Turn GPS navigation -> Resume Spotify Road Trip playlist.",
            steps = listOf(
                AutomationStep(plugId = "device_controller", plugName = "Whole Device Controller", actionId = "set_volume", actionLabel = "Volume 85%"),
                AutomationStep(plugId = "maps", plugName = "Maps", actionId = "navigate_to", actionLabel = "Navigate Home"),
                AutomationStep(plugId = "spotify", plugName = "Spotify", actionId = "play_search", actionLabel = "Play Driving Hits")
            )
        ),
        AutomationWorkflow(
            title = "🔋 Extreme Low Battery Protocol",
            description = "Volume down to 10% -> Screen awake off -> Tactile warning strum -> Flashlight beacon pulse.",
            steps = listOf(
                AutomationStep(plugId = "device_controller", plugName = "Whole Device Controller", actionId = "set_volume", actionLabel = "Volume 10%"),
                AutomationStep(plugId = "device_controller", plugName = "Whole Device Controller", actionId = "haptic_vibration", actionLabel = "Warning Strum")
            )
        ),
        AutomationWorkflow(
            title = "📢 Cross-Platform Social Broadcast",
            description = "Copies release announcement to clipboard -> Launches Telegram broadcast -> Dispatches Webhook to Slack channel.",
            steps = listOf(
                AutomationStep(plugId = "custom_app", plugName = "Custom App", actionId = "copy_to_clipboard", actionLabel = "Copy Text"),
                AutomationStep(plugId = "telegram", plugName = "Telegram", actionId = "share_telegram", actionLabel = "Share to Telegram")
            )
        )
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(recipes) { recipe ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF111827)),
                border = BorderStroke(1.dp, Color(0xFF1F2937))
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(recipe.title, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        Button(
                            onClick = { onImportRecipe(recipe) },
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryIndigo),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                        ) {
                            Text("1-Tap Import", fontSize = 11.sp)
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(recipe.description, fontSize = 11.sp, color = Color.LightGray)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        recipe.steps.forEach { s ->
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(Color(0xFF1E283D))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(s.plugName, fontSize = 9.sp, color = SecondaryCyan)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ExecutionTerminalTab(
    logs: List<AutomationExecutionLog>,
    onClearLogs: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("AUTOMATION AUDIT LOGS (${logs.size})", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
            if (logs.isNotEmpty()) {
                IconButton(onClick = onClearLogs) {
                    Icon(Icons.Default.Delete, contentDescription = "Clear", tint = Color.Gray, modifier = Modifier.size(16.dp))
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        if (logs.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("No execution records found yet.", color = Color.Gray, fontSize = 12.sp)
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(logs) { log ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF0C1220)),
                        border = BorderStroke(1.dp, Color(0xFF1E293B))
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(log.workflowTitle, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                Text(
                                    text = if (log.isSuccess) "✓ SUCCESS (${log.durationMs}ms)" else "❌ FAILED (${log.durationMs}ms)",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (log.isSuccess) Color(0xFF10B981) else Color(0xFFEF4444)
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            val dateStr = java.text.SimpleDateFormat("MMM dd, HH:mm:ss", java.util.Locale.getDefault()).format(java.util.Date(log.timestamp))
                            Text(dateStr, fontSize = 10.sp, color = Color.Gray)

                            Spacer(modifier = Modifier.height(8.dp))
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(Color(0xFF060A12))
                                    .padding(8.dp)
                            ) {
                                log.stepLogs.take(8).forEach { stepLine ->
                                    Text(stepLine, fontSize = 10.sp, fontFamily = JetBrainsMonoFontFamily, color = Color(0xFFA7F3D0))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun WorkflowBuilderDialog(
    initialWorkflow: AutomationWorkflow?,
    availablePlugs: List<AppPlugDefinition>,
    onDismiss: () -> Unit,
    onSave: (AutomationWorkflow) -> Unit
) {
    var title by remember { mutableStateOf(initialWorkflow?.title ?: "New Automated Workflow") }
    var description by remember { mutableStateOf(initialWorkflow?.description ?: "Automated cross-app pipeline") }
    var selectedTriggerType by remember { mutableStateOf(initialWorkflow?.trigger?.type ?: TriggerType.MANUAL_TAP) }
    var steps by remember { mutableStateOf<List<AutomationStep>>(initialWorkflow?.steps ?: emptyList()) }

    var showAddStepSheet by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(600.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF111827)),
            border = BorderStroke(1.dp, Color(0xFF1F2937))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(if (initialWorkflow == null) "BUILD AUTOMATION" else "EDIT WORKFLOW", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.Gray)
                    }
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Workflow Title") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = SecondaryCyan,
                            unfocusedBorderColor = Color(0xFF2D3748)
                        )
                    )

                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = it },
                        label = { Text("Description") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = SecondaryCyan,
                            unfocusedBorderColor = Color(0xFF2D3748)
                        )
                    )

                    Spacer(modifier = Modifier.height(4.dp))
                    Text("TRIGGER EVENT:", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = SecondaryCyan)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        TriggerType.values().forEach { trig ->
                            FilterChip(
                                selected = selectedTriggerType == trig,
                                onClick = { selectedTriggerType = trig },
                                label = { Text(trig.displayName, fontSize = 10.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = PrimaryIndigo,
                                    selectedLabelColor = Color.White
                                )
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("CHAINED APP PLUGS (${steps.size})", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = SecondaryCyan)
                        Button(
                            onClick = { showAddStepSheet = true },
                            shape = RoundedCornerShape(6.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryIndigo),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(12.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Plug App", fontSize = 10.sp)
                        }
                    }

                    if (steps.isEmpty()) {
                        Text("No apps plugged yet. Tap '+ Plug App' above.", fontSize = 11.sp, color = Color.Gray)
                    } else {
                        steps.forEachIndexed { idx, st ->
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(8.dp),
                                colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B))
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("${idx + 1}. [${st.plugName}]", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                        Text(st.actionLabel, fontSize = 10.sp, color = Color.LightGray)
                                    }
                                    IconButton(
                                        onClick = {
                                            val updated = steps.toMutableList()
                                            updated.removeAt(idx)
                                            steps = updated.toList()
                                        }
                                    ) {
                                        Icon(Icons.Default.Delete, contentDescription = "Remove", tint = Color(0xFFEF4444), modifier = Modifier.size(16.dp))
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                Button(
                    onClick = {
                        val newWf = AutomationWorkflow(
                            id = initialWorkflow?.id ?: java.util.UUID.randomUUID().toString(),
                            title = title,
                            description = description,
                            trigger = AutomationTrigger(selectedTriggerType),
                            steps = steps,
                            isEnabled = initialWorkflow?.isEnabled ?: true
                        )
                        onSave(newWf)
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryIndigo),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("Save & Activate Automation", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }

    if (showAddStepSheet) {
        Dialog(onDismissRequest = { showAddStepSheet = false }) {
            Card(
                modifier = Modifier.fillMaxWidth().height(480.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF111827)),
                border = BorderStroke(1.dp, Color(0xFF1F2937))
            ) {
                Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                    Text("SELECT APP TO PLUG", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    Spacer(modifier = Modifier.height(10.dp))

                    LazyColumn(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(availablePlugs) { plug ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        val firstAct = plug.actions.firstOrNull()
                                        if (firstAct != null) {
                                            val step = AutomationStep(
                                                plugId = plug.id,
                                                plugName = plug.name,
                                                actionId = firstAct.id,
                                                actionLabel = firstAct.label,
                                                parameters = firstAct.fields.associate { it.key to it.defaultValue }
                                            )
                                            steps = steps + step
                                        }
                                        showAddStepSheet = false
                                    },
                                shape = RoundedCornerShape(8.dp),
                                colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B))
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text(plug.name, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                    Text(plug.description, fontSize = 10.sp, color = Color.Gray)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LiveTerminalDialog(
    logs: List<String>,
    isExecuting: Boolean,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier.fillMaxWidth().height(500.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF070B14)),
            border = BorderStroke(1.dp, Color(0xFF1E293B))
        ) {
            Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(if (isExecuting) Color(0xFF10B981) else Color(0xFF6366F1))
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isExecuting) "LIVE AUTOMATION CONSOLE" else "EXECUTION SUMMARY",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }

                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.Gray)
                    }
                }

                if (isExecuting) {
                    Spacer(modifier = Modifier.height(8.dp))
                    LinearProgressIndicator(
                        modifier = Modifier.fillMaxWidth().height(4.dp),
                        color = SecondaryCyan,
                        trackColor = Color(0xFF1E283B)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFF03070E))
                        .padding(10.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    if (logs.isEmpty()) {
                        Text("Awaiting log stream...", fontSize = 11.sp, color = Color.Gray, fontFamily = JetBrainsMonoFontFamily)
                    } else {
                        logs.forEach { line ->
                            val color = when {
                                line.contains("✓") || line.contains("SUCCESS") -> Color(0xFF34D399)
                                line.contains("❌") || line.contains("failed") -> Color(0xFFF87171)
                                line.contains("⚠️") -> Color(0xFFFBBF24)
                                line.contains("INITIATING") -> SecondaryCyan
                                else -> Color(0xFFE2E8F0)
                            }
                            Text(line, fontSize = 10.sp, color = color, fontFamily = JetBrainsMonoFontFamily)
                        }
                    }
                }
            }
        }
    }
}
