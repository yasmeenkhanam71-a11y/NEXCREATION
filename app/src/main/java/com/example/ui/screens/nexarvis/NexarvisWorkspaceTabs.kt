package com.example.ui.screens.nexarvis

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountTree
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Devices
import androidx.compose.material.icons.rounded.Engineering
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.ShowChart
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.nexarvis.core.NexarvisActivityItemModel
import com.example.nexarvis.core.NexarvisCapabilityDomain
import com.example.nexarvis.core.NexarvisMemoryCategory
import com.example.nexarvis.core.NexarvisMemoryRecord
import com.example.nexarvis.core.NexarvisTask
import com.example.nexarvis.core.NexarvisTaskStatus
import com.example.nexarvis.core.NexarvisToolSpec
import com.example.nexarvis.core.NexarvisWorkflowSpec
import com.example.ui.components.NexarvisActivityItem
import com.example.ui.components.NexarvisCapabilityCard
import com.example.ui.components.NexarvisTaskCard
import com.example.ui.components.QuantumSectionHeader
import com.example.ui.components.QuantumTagPill
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.JetBrainsMonoFontFamily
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

@Composable
fun NexarvisTasksSection(
    tasks: List<NexarvisTask>,
    onApprove: (String) -> Unit,
    onCancel: (String) -> Unit,
    onRetry: (String) -> Unit
) {
    var statusFilter by remember { mutableStateOf<NexarvisTaskStatus?>(null) }
    var search by remember { mutableStateOf("") }

    val filtered = remember(tasks, statusFilter, search) {
        val q = search.trim().lowercase()
        tasks.filter { t ->
            (statusFilter == null || t.status == statusFilter) &&
                (q.isEmpty() || t.request.lowercase().contains(q) || t.planSummary.lowercase().contains(q))
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        QuantumSectionHeader(index = "TASKS", title = "Active & Recent Task Monitor", trailing = "${filtered.size} tracked")

        OutlinedTextField(
            value = search,
            onValueChange = { search = it },
            placeholder = { Text("Search tasks or tool plans…", color = NexarvisMutedText, fontSize = 13.sp) },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = NexarvisCyan,
                unfocusedBorderColor = NexarvisBorder,
                focusedContainerColor = NexarvisSurface,
                unfocusedContainerColor = NexarvisSurface,
                focusedTextColor = NexarvisWhiteText,
                unfocusedTextColor = NexarvisWhiteText
            ),
            modifier = Modifier.fillMaxWidth()
        )

        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterPill("All", statusFilter == null) { statusFilter = null }
            listOf(
                NexarvisTaskStatus.AWAITING_APPROVAL,
                NexarvisTaskStatus.RUNNING,
                NexarvisTaskStatus.COMPLETED,
                NexarvisTaskStatus.FAILED,
                NexarvisTaskStatus.CANCELLED
            ).forEach { st ->
                FilterPill(st.name.replace('_', ' '), statusFilter == st) { statusFilter = st }
            }
        }

        if (filtered.isEmpty()) {
            EmptyDarkPanel("No tasks yet. Issue a command or run an automation workflow to track multi-step execution here.")
        } else {
            filtered.forEach { task ->
                NexarvisTaskCard(
                    task = task,
                    onApprove = { onApprove(task.taskId) },
                    onCancel = { onCancel(task.taskId) },
                    onRetry = { onRetry(task.taskId) }
                )
            }
        }
    }
}

@Composable
fun NexarvisAutomationsSection(
    workflows: List<NexarvisWorkflowSpec>,
    onRunWorkflow: (NexarvisWorkflowSpec) -> Unit,
    onCreateWorkflow: (name: String, desc: String, toolId: String, argKey: String, argVal: String) -> Unit,
    onDeleteWorkflow: (String) -> Unit
) {
    var showBuilder by remember { mutableStateOf(false) }
    var newName by remember { mutableStateOf("") }
    var newDesc by remember { mutableStateOf("") }
    var selectedTool by remember { mutableStateOf("tools.create_report") }
    var argVal by remember { mutableStateOf("Weekly STEM Progress") }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            QuantumSectionHeader(
                index = "FLOW",
                title = "Safe Automation Engine",
                trailing = "${workflows.size} templates",
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Button(
                onClick = { showBuilder = !showBuilder },
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = NexarvisPrimaryBlue, contentColor = Color.White),
                modifier = Modifier.heightIn(min = 42.dp)
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(if (showBuilder) "Close" else "New", fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }

        if (showBuilder) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = NexarvisSurface,
                border = BorderStroke(1.dp, NexarvisCyan.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("Create Registered-Tool Workflow", fontFamily = SpaceGroteskFontFamily, fontWeight = FontWeight.Bold, color = NexarvisWhiteText)
                    OutlinedTextField(
                        value = newName,
                        onValueChange = { newName = it },
                        label = { Text("Workflow Name", color = NexarvisSecondaryText) },
                        singleLine = true,
                        colors = darkFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = newDesc,
                        onValueChange = { newDesc = it },
                        label = { Text("Description", color = NexarvisSecondaryText) },
                        singleLine = true,
                        colors = darkFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(
                            "tools.create_report" to "Report",
                            "academy.search_books" to "Academy Search",
                            "solutions.estimate_scope" to "Scope Estimate",
                            "prism.watchlist_summary" to "PRISM Watchlist"
                        ).forEach { (id, lbl) ->
                            FilterPill(lbl, selectedTool == id) { selectedTool = id }
                        }
                    }
                    OutlinedTextField(
                        value = argVal,
                        onValueChange = { argVal = it },
                        label = { Text("Input Parameter", color = NexarvisSecondaryText) },
                        singleLine = true,
                        colors = darkFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(
                        onClick = {
                            val argKey = when (selectedTool) {
                                "tools.create_report" -> "topic"
                                "academy.search_books" -> "query"
                                "solutions.estimate_scope" -> "projectName"
                                else -> ""
                            }
                            onCreateWorkflow(newName, newDesc, selectedTool, argKey, argVal)
                            newName = ""
                            newDesc = ""
                            showBuilder = false
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = NexarvisPrimaryBlue, contentColor = Color.White),
                        modifier = Modifier.fillMaxWidth().heightIn(min = 46.dp)
                    ) {
                        Text("Save Workflow Template", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        workflows.forEach { wf ->
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = NexarvisSurface,
                border = BorderStroke(1.dp, NexarvisBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Nexarvis3DCardSurfaceGradient)
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.AccountTree, contentDescription = null, tint = NexarvisCyan, modifier = Modifier.size(18.dp))
                            Text(wf.name, fontFamily = SpaceGroteskFontFamily, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = NexarvisWhiteText)
                        }
                        if (wf.requiresApproval) {
                            QuantumTagPill("APPROVAL", accentColor = NexarvisWarning)
                        }
                    }
                    Text(wf.description, fontFamily = InterFontFamily, fontSize = 12.5.sp, color = NexarvisSecondaryText)
                    wf.steps.forEach { st ->
                        Text(
                            text = "Step ${st.order}: ${st.title} (${st.toolId})",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 11.sp,
                            color = NexarvisCyan
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Runs: ${wf.runCount} · Last: ${wf.lastRunStatus}",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 11.sp,
                            color = NexarvisMutedText
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            IconButton(onClick = { onDeleteWorkflow(wf.workflowId) }) {
                                Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete Workflow", tint = NexarvisError, modifier = Modifier.size(18.dp))
                            }
                            Button(
                                onClick = { onRunWorkflow(wf) },
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = NexarvisPrimaryBlue, contentColor = Color.White),
                                modifier = Modifier.heightIn(min = 42.dp)
                            ) {
                                Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Run", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun NexarvisCapabilitiesSection(
    tools: List<NexarvisToolSpec>,
    onNavigate: (String) -> Unit,
    onQuickCommand: (String) -> Unit
) {
    val cards = listOf(
        Triple("PRISM Markets", "Informational market search, watchlist, portfolio & price alerts", Icons.Rounded.ShowChart) to Triple(NexarvisCapabilityDomain.PRISM, NexarvisCyan, "nexora_prism"),
        Triple("TOOLS Offline Suite", "Local calculator, unit converter, text summary, reports & QR", Icons.Rounded.Build) to Triple(NexarvisCapabilityDomain.TOOLS, NexarvisPrimaryBlue, "nexora_tools"),
        Triple("SOLUTIONS Projects", "Project scoping, delivery estimates, milestones & briefs", Icons.Rounded.Engineering) to Triple(NexarvisCapabilityDomain.SOLUTIONS, NexarvisViolet, "nexora_solutions"),
        Triple("LABS Research", "Research search, experiment tracking & report summaries", Icons.Rounded.Science) to Triple(NexarvisCapabilityDomain.LABS, NexarvisSuccess, "nexora_labs"),
        Triple("ACADEMY Library", "Curated Science & Math textbooks, lesson quizzes, Q&A & progress", Icons.Rounded.School) to Triple(NexarvisCapabilityDomain.ACADEMY, NexarvisWarning, "nexora_academy"),
        Triple("AI Chat", "Multi-turn reasoning & contextual tool synthesis", Icons.Rounded.Forum) to Triple(NexarvisCapabilityDomain.AI_CHAT, NexarvisPrimaryBlue, "chat"),
        Triple("Flashcards Studio", "3D active-recall study decks & Anki CSV export", Icons.Rounded.Style) to Triple(NexarvisCapabilityDomain.FLASHCARDS, NexarvisCyan, "flashcards"),
        Triple("File Intelligence", "Permission-scoped document analysis & summaries", Icons.Rounded.FolderOpen) to Triple(NexarvisCapabilityDomain.FILES, NexarvisViolet, "file_analysis"),
        Triple("Application Control", "Allowlisted installed Android app plugins & hardware toggles", Icons.Rounded.Devices) to Triple(NexarvisCapabilityDomain.APP_CONTROL, NexarvisSuccess, "device_control")
    )

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        QuantumSectionHeader(index = "CAPS", title = "Connected NEXARVIS Capabilities", trailing = "${tools.size} typed tools")
        cards.forEach { (meta, cfg) ->
            val count = tools.count { it.capability == cfg.first }
            NexarvisCapabilityCard(
                title = meta.first,
                subtitle = meta.second,
                icon = meta.third,
                accentColor = cfg.second,
                toolCount = count,
                onClick = { onNavigate(cfg.third) }
            )
        }
        OutlinedButton(
            onClick = { onQuickCommand("Check academy reading progress and check system status") },
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, NexarvisCyan),
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
        ) {
            Text("Run Multi-Capability Check via NEXARVIS Core", color = NexarvisCyan, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
fun NexarvisMemorySection(
    memoryEnabled: Boolean,
    memories: List<NexarvisMemoryRecord>,
    onToggleGlobalMemory: (Boolean) -> Unit,
    onSaveMemory: (NexarvisMemoryCategory, String, String, String?, Long) -> Unit,
    onToggleMemory: (NexarvisMemoryRecord, Boolean) -> Unit,
    onDeleteMemory: (String) -> Unit,
    onClearCategory: (NexarvisMemoryCategory) -> Unit
) {
    var selectedCategory by remember { mutableStateOf(NexarvisMemoryCategory.PREFERENCES) }
    var title by remember { mutableStateOf("") }
    var content by remember { mutableStateOf("") }

    val visible = remember(memories, selectedCategory) {
        memories.filter { it.category == selectedCategory }
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = NexarvisSurface,
            border = BorderStroke(1.dp, NexarvisBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Persistent Memory Engine", fontFamily = SpaceGroteskFontFamily, fontWeight = FontWeight.Bold, color = NexarvisWhiteText)
                    Text("Explicit opt-in memory only. Chats are never auto-saved permanently.", fontSize = 12.sp, color = NexarvisSecondaryText)
                }
                Switch(
                    checked = memoryEnabled,
                    onCheckedChange = onToggleGlobalMemory,
                    colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = NexarvisPrimaryBlue)
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            NexarvisMemoryCategory.entries.forEach { cat ->
                FilterPill(cat.displayName, selectedCategory == cat) { selectedCategory = cat }
            }
        }

        Surface(
            shape = RoundedCornerShape(16.dp),
            color = NexarvisSurface,
            border = BorderStroke(1.dp, NexarvisBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Add to ${selectedCategory.displayName}", fontFamily = SpaceGroteskFontFamily, fontWeight = FontWeight.Bold, color = NexarvisWhiteText)
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Title", color = NexarvisSecondaryText) },
                    singleLine = true,
                    colors = darkFieldColors(),
                    modifier = Modifier.fillMaxWidth().testTag("nexarvis_memory_title_input")
                )
                OutlinedTextField(
                    value = content,
                    onValueChange = { content = it },
                    label = { Text("Approved Context / Preference", color = NexarvisSecondaryText) },
                    colors = darkFieldColors(),
                    modifier = Modifier.fillMaxWidth().testTag("nexarvis_memory_content_input")
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = {
                            if (title.isNotBlank() && content.isNotBlank()) {
                                onSaveMemory(selectedCategory, title, content, null, 0L)
                                title = ""
                                content = ""
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = NexarvisPrimaryBlue, contentColor = Color.White),
                        modifier = Modifier.weight(1f).heightIn(min = 44.dp).testTag("nexarvis_memory_save_btn")
                    ) {
                        Text("Save Memory", fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = { onClearCategory(selectedCategory) },
                        border = BorderStroke(1.dp, NexarvisError.copy(alpha = 0.6f)),
                        modifier = Modifier.heightIn(min = 44.dp)
                    ) {
                        Text("Clear Category", color = NexarvisError, fontSize = 12.sp)
                    }
                }
            }
        }

        if (visible.isEmpty()) {
            EmptyDarkPanel("No stored memories in ${selectedCategory.displayName}.")
        } else {
            visible.forEach { rec ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = NexarvisSurface,
                    border = BorderStroke(1.dp, NexarvisBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(rec.title, fontFamily = SpaceGroteskFontFamily, fontWeight = FontWeight.Bold, color = NexarvisWhiteText, modifier = Modifier.weight(1f))
                            Switch(
                                checked = rec.enabled,
                                onCheckedChange = { onToggleMemory(rec, it) },
                                colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = NexarvisSuccess)
                            )
                            IconButton(onClick = { onDeleteMemory(rec.id) }) {
                                Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete Memory", tint = NexarvisError, modifier = Modifier.size(18.dp))
                            }
                        }
                        Text(rec.content, fontSize = 13.sp, color = NexarvisSecondaryText)
                        Text(
                            text = "Tools: ${rec.usedByTools.joinToString(", ")} · Rev v${rec.syncVersion}",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 10.5.sp,
                            color = NexarvisCyan
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun NexarvisActivitySection(
    activities: List<NexarvisActivityItemModel>,
    onClearActivity: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            QuantumSectionHeader(index = "AUDIT", title = "Auditable Activity History", trailing = "${activities.size} events", modifier = Modifier.weight(1f))
            if (activities.isNotEmpty()) {
                Spacer(modifier = Modifier.width(8.dp))
                OutlinedButton(
                    onClick = onClearActivity,
                    border = BorderStroke(1.dp, NexarvisBorder)
                ) {
                    Text("Clear", color = NexarvisSecondaryText, fontSize = 12.sp)
                }
            }
        }
        if (activities.isEmpty()) {
            EmptyDarkPanel("All tool invocations, approvals, workflow runs, and memory changes will be logged here.")
        } else {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = NexarvisSurface,
                border = BorderStroke(1.dp, NexarvisBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    activities.forEachIndexed { idx, item ->
                        NexarvisActivityItem(item = item)
                        if (idx < activities.lastIndex) {
                            HorizontalDivider(thickness = 1.dp, color = NexarvisBorder)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun NexarvisSettingsSection(
    voiceReplyEnabled: Boolean,
    handsFreeEnabled: Boolean,
    reviewTranscriptBeforeSend: Boolean,
    memoryEnabled: Boolean,
    onToggleVoiceReply: () -> Unit,
    onToggleHandsFree: () -> Unit,
    onToggleReviewTranscript: (Boolean) -> Unit,
    onToggleMemory: (Boolean) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        QuantumSectionHeader(index = "CONF", title = "Voice, Privacy & Security Controls", trailing = "Zero-Trust")
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = NexarvisSurface,
            border = BorderStroke(1.dp, NexarvisBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                SettingToggleRow("Spoken TTS Responses", "Speak verified tool outcomes via Android TextToSpeech", voiceReplyEnabled) { onToggleVoiceReply() }
                HorizontalDivider(color = NexarvisBorder)
                SettingToggleRow("Review Transcript Before Send", "Hold recognized speech in the command bar so you can edit before executing", reviewTranscriptBeforeSend, onToggleReviewTranscript)
                HorizontalDivider(color = NexarvisBorder)
                SettingToggleRow("Hands-Free Voice Mode", "Only active while visibly enabled on screen (no silent background mic)", handsFreeEnabled) { onToggleHandsFree() }
                HorizontalDivider(color = NexarvisBorder)
                SettingToggleRow("Persistent Memory Engine", "Supply explicitly approved memories to NEXARVIS planning", memoryEnabled, onToggleMemory)
            }
        }

        Surface(
            shape = RoundedCornerShape(16.dp),
            color = NexarvisSurfaceElevated,
            border = BorderStroke(1.dp, NexarvisSuccess.copy(alpha = 0.45f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.Top
            ) {
                Icon(Icons.Rounded.Security, contentDescription = null, tint = NexarvisSuccess, modifier = Modifier.size(20.dp))
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Security Guarantees Active", fontFamily = SpaceGroteskFontFamily, fontWeight = FontWeight.Bold, color = NexarvisWhiteText)
                    Text(
                        text = "• No unrestricted OS shell execution — registered tools only\n• Strict schema & injection validation on every argument\n• Explicit approval dialog before consequential actions\n• PBKDF2 password hashing & non-destructive Room v8 migrations preserved",
                        fontSize = 12.sp,
                        color = NexarvisSecondaryText,
                        lineHeight = 18.sp
                    )
                }
            }
        }

        Surface(
            shape = RoundedCornerShape(14.dp),
            color = NexarvisSurface,
            border = BorderStroke(1.dp, NexarvisBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = "NEXORA • Created by S.K Nexteam",
                    fontFamily = SpaceGroteskFontFamily,
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = NexarvisCyan
                )
                Text(
                    text = "NEXARVIS Personal AI Command Centre & NEXORA Platform Ecosystem",
                    fontFamily = InterFontFamily,
                    fontSize = 12.sp,
                    color = NexarvisSecondaryText
                )
            }
        }
    }
}

@Composable
private fun SettingToggleRow(title: String, subtitle: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(title, fontFamily = SpaceGroteskFontFamily, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = NexarvisWhiteText)
            Text(subtitle, fontSize = 12.sp, color = NexarvisSecondaryText)
        }
        Spacer(modifier = Modifier.width(10.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = NexarvisPrimaryBlue)
        )
    }
}

@Composable
private fun FilterPill(label: String, selected: Boolean, onClick: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = if (selected) NexarvisPrimaryBlue else NexarvisSurfaceElevated,
        border = BorderStroke(1.dp, if (selected) NexarvisCyan else NexarvisBorder),
        modifier = Modifier.clickable(onClick = onClick)
    ) {
        Text(
            text = label,
            fontFamily = InterFontFamily,
            fontSize = 12.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = if (selected) Color.White else NexarvisSecondaryText,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
        )
    }
}

@Composable
private fun EmptyDarkPanel(message: String) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = NexarvisSurface,
        border = BorderStroke(1.dp, NexarvisBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = message,
            fontFamily = InterFontFamily,
            fontSize = 13.sp,
            color = NexarvisSecondaryText,
            modifier = Modifier.padding(16.dp)
        )
    }
}

@Composable
private fun darkFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = NexarvisCyan,
    unfocusedBorderColor = NexarvisBorder,
    focusedContainerColor = NexarvisBg,
    unfocusedContainerColor = NexarvisBg,
    focusedTextColor = NexarvisWhiteText,
    unfocusedTextColor = NexarvisWhiteText
)
