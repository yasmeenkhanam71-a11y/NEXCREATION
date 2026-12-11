package com.example.ui.screens.appbuilder

import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.speech.RecognizerIntent
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Redo
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.AddBox
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FolderCopy
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.builder.BuildPlanStep
import com.example.builder.BuildStepStatus
import com.example.builder.BuilderChatMessage
import com.example.builder.BuilderCheckpoint
import com.example.builder.BuilderFile
import com.example.builder.BuilderProject
import com.example.builder.BuilderWorkspaceTab
import com.example.builder.ConsoleLogEntry
import com.example.builder.ConsoleSeverity
import com.example.builder.NexoraAppBuilderBundler
import com.example.builder.NexoraAppBuilderStorage
import com.example.builder.NexoraAppBuilderTemplates
import com.example.builder.ViewportPreset
import com.example.data.repository.AiRepository
import com.example.ui.components.NexoraBrandedBackground
import com.example.ui.theme.Nexarvis3DPrimaryGradient
import com.example.ui.theme.NexarvisBg
import com.example.ui.theme.NexarvisBorder
import com.example.ui.theme.NexarvisCyan
import com.example.ui.theme.NexarvisPrimaryBlue
import com.example.ui.theme.NexarvisSecondaryText
import com.example.ui.theme.NexarvisSurface
import com.example.ui.theme.NexarvisSurfaceElevated
import com.example.ui.theme.NexarvisWhiteText
import com.example.ui.viewmodel.AuthViewModel
import com.example.util.DeviceMediaFileManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun AppWebStudioScreen(
    aiRepository: AiRepository,
    authViewModel: AuthViewModel,
    onBack: () -> Unit,
    onNavigateToUpgrade: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val storage = remember { NexoraAppBuilderStorage(context) }

    // Load persisted projects or seed default SaaS Dashboard project
    val savedProjects = remember {
        mutableStateListOf<BuilderProject>().apply {
            val loaded = storage.loadAllProjects()
            if (loaded.isNotEmpty()) {
                addAll(loaded)
            } else {
                val starter = NexoraAppBuilderTemplates.createProjectFromTemplate("saas")
                add(starter)
                storage.saveAllProjects(listOf(starter))
                storage.saveActiveProjectId(starter.id)
            }
        }
    }

    var activeProjectId by remember {
        mutableStateOf(
            storage.loadActiveProjectId()
                ?.takeIf { id -> savedProjects.any { it.id == id } }
                ?: savedProjects.first().id
        )
    }

    val activeProject = savedProjects.firstOrNull { it.id == activeProjectId } ?: savedProjects.first()

    fun persistActiveProject(updated: BuilderProject) {
        val idx = savedProjects.indexOfFirst { it.id == updated.id }
        if (idx >= 0) {
            savedProjects[idx] = updated
        } else {
            savedProjects.add(0, updated)
        }
        storage.saveAllProjects(savedProjects.toList())
        storage.saveActiveProjectId(updated.id)
    }

    // Workspace Navigation & Adaptive Layout State
    var mobileTab by remember { mutableStateOf(BuilderWorkspaceTab.CHAT) }
    var desktopShowCode by remember { mutableStateOf(false) }
    var splitFraction by remember { mutableFloatStateOf(0.35f) }

    // Preview & Code State
    var viewportPreset by remember { mutableStateOf(ViewportPreset.DESKTOP) }
    var isLandscape by remember { mutableStateOf(false) }
    var reloadNonce by remember { mutableIntStateOf(0) }
    var showFullscreenPreview by remember { mutableStateOf(false) }

    var selectedFileName by remember(activeProject.id) {
        mutableStateOf(activeProject.files.firstOrNull()?.name ?: "index.html")
    }
    var draftFileContent by remember(activeProject.id, selectedFileName, activeProject.activeCheckpointIndex) {
        mutableStateOf(activeProject.files.firstOrNull { it.name == selectedFileName }?.content ?: "")
    }

    // Chat, Execution & Attachment State
    var promptInput by remember { mutableStateOf("") }
    var attachedBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var attachedLabel by remember { mutableStateOf<String?>(null) }
    var isBuilding by remember { mutableStateOf(false) }
    var liveElapsedSeconds by remember { mutableIntStateOf(0) }
    var liveBuildSteps by remember { mutableStateOf<List<BuildPlanStep>>(emptyList()) }

    // Console & Modals State
    val consoleLogs = remember(activeProject.id) { mutableStateListOf<ConsoleLogEntry>() }
    var showConsoleDrawer by remember { mutableStateOf(false) }
    var showProjectsMenu by remember { mutableStateOf(false) }
    var showNewRemixMenu by remember { mutableStateOf(false) }
    var showExportMenu by remember { mutableStateOf(false) }
    var showRenameDialog by remember { mutableStateOf(false) }
    var renameDraft by remember { mutableStateOf(activeProject.name) }
    var diffCheckpointPair by remember { mutableStateOf<Pair<BuilderCheckpoint, BuilderCheckpoint?>?>(null) }

    val assembledHtml = remember(activeProject.files) {
        NexoraAppBuilderBundler.assembleHtmlDocument(activeProject.files, includeConsoleBridge = true)
    }

    // Live elapsed timer while building
    LaunchedEffect(isBuilding) {
        if (isBuilding) {
            liveElapsedSeconds = 0
            while (isBuilding) {
                delay(1000)
                liveElapsedSeconds += 1
            }
        }
    }

    // Zero-permission Photo Picker for attaching UI screenshots
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                val bmp = withContext(Dispatchers.IO) {
                    runCatching {
                        context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it) }
                    }.getOrNull()
                }
                if (bmp != null) {
                    attachedBitmap = bmp
                    attachedLabel = "UI Reference (${bmp.width}×${bmp.height})"
                }
            }
        }
    }

    // Voice Dictation Launcher
    val voiceLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val spoken = result.data
                ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                ?.firstOrNull()
            if (!spoken.isNullOrBlank()) {
                promptInput = if (promptInput.isBlank()) spoken else "$promptInput $spoken"
            }
        }
    }

    fun appendConsoleLog(severity: ConsoleSeverity, message: String, source: String) {
        if (message.isBlank()) return
        val entry = ConsoleLogEntry(
            id = "log_${System.nanoTime()}",
            severity = severity,
            message = message,
            source = source,
            timestampLabel = SimpleDateFormat("HH:mm:ss", Locale.US).format(Date())
        )
        scope.launch(Dispatchers.Main) {
            consoleLogs.add(entry)
            if (consoleLogs.size > 100) {
                consoleLogs.removeAt(0)
            }
        }
    }

    fun executeAiBuild(rawPromptText: String) {
        val cleaned = rawPromptText.trim()
        if (cleaned.isBlank() || isBuilding) return

        val now = System.currentTimeMillis()
        val timeLabel = SimpleDateFormat("HH:mm", Locale.US).format(Date(now))
        val imageRefLabel = attachedLabel

        val userMsg = BuilderChatMessage(
            id = "msg_u_$now",
            isUser = true,
            text = cleaned,
            timestampLabel = timeLabel,
            attachedImageName = imageRefLabel
        )
        val projectWithUserMsg = activeProject.copy(
            messages = activeProject.messages + userMsg,
            updatedAtMs = now
        )
        persistActiveProject(projectWithUserMsg)
        promptInput = ""
        attachedBitmap = null
        attachedLabel = null

        val initialSteps = NexoraAppBuilderTemplates.DEFAULT_BUILD_PLAN.mapIndexed { idx, title ->
            BuildPlanStep(
                index = idx + 1,
                title = title,
                status = if (idx == 0) BuildStepStatus.RUNNING.name else BuildStepStatus.PENDING.name
            )
        }
        liveBuildSteps = initialSteps
        isBuilding = true

        scope.launch {
            val startMs = System.currentTimeMillis()

            // Advance step 1 -> 2 while Gemini runs
            val geminiDeferred = launch { }
            delay(280)
            liveBuildSteps = initialSteps.mapIndexed { i, s ->
                when (i) {
                    0 -> s.copy(status = BuildStepStatus.DONE.name)
                    1 -> s.copy(status = BuildStepStatus.RUNNING.name)
                    else -> s
                }
            }

            val geminiRequest = NexoraAppBuilderTemplates.buildGeminiCodePrompt(
                userPrompt = cleaned,
                currentFiles = projectWithUserMsg.files,
                attachedImageLabel = imageRefLabel
            )
            val geminiRes = aiRepository.generateTextOnce(
                prompt = geminiRequest,
                systemInstruction = NexoraAppBuilderTemplates.GEMINI_BUILDER_SYSTEM_INSTRUCTION,
                maxOutputTokens = 3200,
                fastMode = true
            )

            val parsed = NexoraAppBuilderTemplates.parseGeminiBuildResponse(
                rawText = geminiRes.getOrNull(),
                existingFiles = projectWithUserMsg.files
            ) ?: NexoraAppBuilderTemplates.synthesizeLocalFallbackBuild(
                userPrompt = cleaned,
                existingFiles = projectWithUserMsg.files
            )

            // Animate remaining structured plan steps crisply
            val finalPlanTitles = parsed.planSteps
            for (stepIdx in finalPlanTitles.indices) {
                liveBuildSteps = finalPlanTitles.mapIndexed { i, title ->
                    val status = when {
                        i < stepIdx -> BuildStepStatus.DONE
                        i == stepIdx -> BuildStepStatus.RUNNING
                        else -> BuildStepStatus.PENDING
                    }
                    BuildPlanStep(i + 1, title, status.name)
                }
                delay(150)
            }
            val completedSteps = finalPlanTitles.mapIndexed { i, title ->
                BuildPlanStep(i + 1, title, BuildStepStatus.DONE.name)
            }
            liveBuildSteps = completedSteps

            val elapsedSec = ((System.currentTimeMillis() - startMs) / 1000L).toInt().coerceAtLeast(1)
            val truncatedCheckpoints = projectWithUserMsg.checkpoints
                .take(projectWithUserMsg.activeCheckpointIndex + 1)
            val prevCheckpointId = truncatedCheckpoints.lastOrNull()?.id
            val nextVersionNum = (truncatedCheckpoints.lastOrNull()?.versionNumber ?: 0) + 1
            val newCheckpointId = "ckpt_${System.currentTimeMillis()}_$nextVersionNum"
            val newCheckpoint = BuilderCheckpoint(
                id = newCheckpointId,
                versionNumber = nextVersionNum,
                label = cleaned.take(36),
                timestampLabel = SimpleDateFormat("HH:mm", Locale.US).format(Date()),
                files = parsed.files
            )

            val aiMsg = BuilderChatMessage(
                id = "msg_ai_${System.currentTimeMillis()}",
                isUser = false,
                text = parsed.summary,
                timestampLabel = SimpleDateFormat("HH:mm", Locale.US).format(Date()),
                buildSteps = completedSteps,
                elapsedSeconds = elapsedSec,
                modifiedFiles = parsed.modifiedFileNames,
                checkpointId = newCheckpointId,
                previousCheckpointId = prevCheckpointId
            )

            val updatedProject = projectWithUserMsg.copy(
                updatedAtMs = System.currentTimeMillis(),
                files = parsed.files,
                messages = projectWithUserMsg.messages + aiMsg,
                checkpoints = truncatedCheckpoints + newCheckpoint,
                activeCheckpointIndex = truncatedCheckpoints.size
            )
            persistActiveProject(updatedProject)
            consoleLogs.clear()
            reloadNonce += 1
            isBuilding = false
            // On mobile, briefly toast so user knows live preview hot-reloaded
            Toast.makeText(context, "v$nextVersionNum ready — Live Preview updated", Toast.LENGTH_SHORT).show()
        }
    }

    fun applyCheckpointIndex(targetIndex: Int, toastMessage: String) {
        val clamped = targetIndex.coerceIn(0, activeProject.checkpoints.lastIndex)
        val checkpoint = activeProject.checkpoints[clamped]
        val updated = activeProject.copy(
            files = checkpoint.files,
            activeCheckpointIndex = clamped,
            updatedAtMs = System.currentTimeMillis()
        )
        persistActiveProject(updated)
        reloadNonce += 1
        Toast.makeText(context, toastMessage, Toast.LENGTH_SHORT).show()
    }

    fun applyManualCodeEdit() {
        val updatedFiles = activeProject.files.map { f ->
            if (f.name == selectedFileName) f.copy(content = draftFileContent) else f
        }
        val truncated = activeProject.checkpoints.take(activeProject.activeCheckpointIndex + 1)
        val nextVer = (truncated.lastOrNull()?.versionNumber ?: 0) + 1
        val newCkpt = BuilderCheckpoint(
            id = "ckpt_manual_${System.currentTimeMillis()}",
            versionNumber = nextVer,
            label = "Manual edit: $selectedFileName",
            timestampLabel = SimpleDateFormat("HH:mm", Locale.US).format(Date()),
            files = updatedFiles
        )
        val updated = activeProject.copy(
            files = updatedFiles,
            checkpoints = truncated + newCkpt,
            activeCheckpointIndex = truncated.size,
            updatedAtMs = System.currentTimeMillis()
        )
        persistActiveProject(updated)
        consoleLogs.clear()
        reloadNonce += 1
        desktopShowCode = false
        mobileTab = BuilderWorkspaceTab.PREVIEW
        Toast.makeText(context, "Applied $selectedFileName & hot-reloaded preview", Toast.LENGTH_SHORT).show()
    }

    NexoraBrandedBackground {
        Scaffold(
            modifier = modifier.fillMaxSize().testTag("app_web_studio_screen"),
            containerColor = Color.Transparent,
            topBar = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(NexarvisBg.copy(alpha = 0.94f))
                        .border(0.5.dp, NexarvisBorder)
                ) {
                    // Top Action Bar: Back, Editable Project Name + Switcher, New/Remix, Undo/Redo, Share, Export
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 6.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier.testTag("builder_back_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = NexarvisWhiteText
                            )
                        }

                        // Editable Project Name + Saved Projects Switcher
                        Box(modifier = Modifier.weight(1f)) {
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(NexarvisSurfaceElevated)
                                    .border(1.dp, NexarvisBorder, RoundedCornerShape(10.dp))
                                    .clickable { showProjectsMenu = true }
                                    .padding(horizontal = 10.dp, vertical = 7.dp)
                                    .testTag("builder_project_switcher"),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = activeProject.name,
                                    color = NexarvisWhiteText,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "v${activeProject.checkpoints.getOrNull(activeProject.activeCheckpointIndex)?.versionNumber ?: 1}",
                                    color = NexarvisCyan,
                                    fontSize = 10.sp,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold
                                )
                                Icon(
                                    imageVector = Icons.Default.KeyboardArrowDown,
                                    contentDescription = "Switch project",
                                    tint = NexarvisCyan,
                                    modifier = Modifier.size(16.dp)
                                )
                            }

                            DropdownMenu(
                                expanded = showProjectsMenu,
                                onDismissRequest = { showProjectsMenu = false }
                            ) {
                                DropdownMenuItem(
                                    text = { Text("Rename \"${activeProject.name}\"") },
                                    leadingIcon = { Icon(Icons.Default.Edit, contentDescription = null) },
                                    onClick = {
                                        showProjectsMenu = false
                                        renameDraft = activeProject.name
                                        showRenameDialog = true
                                    }
                                )
                                savedProjects.forEach { proj ->
                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                text = if (proj.id == activeProject.id) "● ${proj.name}" else proj.name,
                                                fontWeight = if (proj.id == activeProject.id) FontWeight.Bold else FontWeight.Normal
                                            )
                                        },
                                        leadingIcon = { Icon(Icons.Default.FolderCopy, contentDescription = null) },
                                        onClick = {
                                            showProjectsMenu = false
                                            activeProjectId = proj.id
                                            storage.saveActiveProjectId(proj.id)
                                            reloadNonce += 1
                                        }
                                    )
                                }
                            }
                        }

                        // Horizontal Action Controls
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Undo Checkpoint
                            val canUndo = activeProject.activeCheckpointIndex > 0
                            IconButton(
                                onClick = {
                                    applyCheckpointIndex(
                                        activeProject.activeCheckpointIndex - 1,
                                        "Reverted to v${activeProject.checkpoints[activeProject.activeCheckpointIndex - 1].versionNumber}"
                                    )
                                },
                                enabled = canUndo,
                                modifier = Modifier.testTag("builder_undo_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.Undo,
                                    contentDescription = "Undo version checkpoint",
                                    tint = if (canUndo) NexarvisWhiteText else NexarvisSecondaryText.copy(alpha = 0.4f)
                                )
                            }

                            // Redo Checkpoint
                            val canRedo = activeProject.activeCheckpointIndex < activeProject.checkpoints.lastIndex
                            IconButton(
                                onClick = {
                                    applyCheckpointIndex(
                                        activeProject.activeCheckpointIndex + 1,
                                        "Restored v${activeProject.checkpoints[activeProject.activeCheckpointIndex + 1].versionNumber}"
                                    )
                                },
                                enabled = canRedo,
                                modifier = Modifier.testTag("builder_redo_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.Redo,
                                    contentDescription = "Redo version checkpoint",
                                    tint = if (canRedo) NexarvisWhiteText else NexarvisSecondaryText.copy(alpha = 0.4f)
                                )
                            }

                            // New App / Remix Menu
                            Box {
                                IconButton(
                                    onClick = { showNewRemixMenu = true },
                                    modifier = Modifier.testTag("builder_new_remix_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.AddBox,
                                        contentDescription = "New App or Remix",
                                        tint = NexarvisCyan
                                    )
                                }
                                DropdownMenu(
                                    expanded = showNewRemixMenu,
                                    onDismissRequest = { showNewRemixMenu = false }
                                ) {
                                    DropdownMenuItem(
                                        text = { Text("Remix Current App") },
                                        onClick = {
                                            showNewRemixMenu = false
                                            val remixed = activeProject.copy(
                                                id = "proj_${System.currentTimeMillis()}",
                                                name = "${activeProject.name} Remix",
                                                updatedAtMs = System.currentTimeMillis()
                                            )
                                            savedProjects.add(0, remixed)
                                            activeProjectId = remixed.id
                                            storage.saveAllProjects(savedProjects.toList())
                                            storage.saveActiveProjectId(remixed.id)
                                            Toast.makeText(context, "Created ${remixed.name}", Toast.LENGTH_SHORT).show()
                                        }
                                    )
                                    NexoraAppBuilderTemplates.STARTER_TEMPLATES.forEach { tpl ->
                                        DropdownMenuItem(
                                            text = { Text("New ${tpl.title}") },
                                            onClick = {
                                                showNewRemixMenu = false
                                                val created = NexoraAppBuilderTemplates.createProjectFromTemplate(tpl.key)
                                                savedProjects.add(0, created)
                                                activeProjectId = created.id
                                                storage.saveAllProjects(savedProjects.toList())
                                                storage.saveActiveProjectId(created.id)
                                                reloadNonce += 1
                                            }
                                        )
                                    }
                                }
                            }

                            // Share / Copy Link
                            IconButton(
                                onClick = {
                                    val shareLink = "https://nexora.ai/apps/${activeProject.id}?name=${Uri.encode(activeProject.name)}"
                                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                    clipboard.setPrimaryClip(ClipData.newPlainText("Nexora App Link", shareLink))
                                    Toast.makeText(context, "Copied share link: $shareLink", Toast.LENGTH_SHORT).show()
                                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(Intent.EXTRA_SUBJECT, "Nexora App: ${activeProject.name}")
                                        putExtra(Intent.EXTRA_TEXT, "Check out ${activeProject.name} built in Nexora AI App Builder:\n$shareLink")
                                    }
                                    context.startActivity(Intent.createChooser(shareIntent, "Share App Link"))
                                },
                                modifier = Modifier.testTag("builder_share_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Share,
                                    contentDescription = "Share or Copy Link",
                                    tint = NexarvisWhiteText
                                )
                            }

                            // Export ZIP / Download HTML Menu
                            Box {
                                IconButton(
                                    onClick = { showExportMenu = true },
                                    modifier = Modifier.testTag("builder_export_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Download,
                                        contentDescription = "Export ZIP or Download HTML",
                                        tint = NexarvisCyan
                                    )
                                }
                                DropdownMenu(
                                    expanded = showExportMenu,
                                    onDismissRequest = { showExportMenu = false }
                                ) {
                                    DropdownMenuItem(
                                        text = { Text("Export Full Project (.ZIP)") },
                                        onClick = {
                                            showExportMenu = false
                                            scope.launch {
                                                val zipBytes = withContext(Dispatchers.Default) {
                                                    NexoraAppBuilderBundler.exportProjectAsZipBytes(activeProject)
                                                }
                                                val res = DeviceMediaFileManager.saveDocumentToDeviceStorage(
                                                    context = context,
                                                    documentBytes = zipBytes,
                                                    title = activeProject.name,
                                                    extension = "zip",
                                                    mimeType = "application/zip"
                                                )
                                                res.onSuccess { (_, path) ->
                                                    Toast.makeText(context, "Exported ZIP to $path", Toast.LENGTH_LONG).show()
                                                }.onFailure { err ->
                                                    Toast.makeText(context, "ZIP export failed: ${err.message}", Toast.LENGTH_SHORT).show()
                                                }
                                            }
                                        }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("Download Standalone (.HTML)") },
                                        onClick = {
                                            showExportMenu = false
                                            scope.launch {
                                                val htmlDoc = NexoraAppBuilderBundler.assembleHtmlDocument(
                                                    activeProject.files,
                                                    includeConsoleBridge = false
                                                )
                                                val res = DeviceMediaFileManager.saveHtmlDocumentToDevice(
                                                    context = context,
                                                    htmlContent = htmlDoc,
                                                    title = activeProject.name
                                                )
                                                res.onSuccess { (_, path) ->
                                                    Toast.makeText(context, "Saved HTML to $path", Toast.LENGTH_LONG).show()
                                                }.onFailure { err ->
                                                    Toast.makeText(context, "HTML save failed: ${err.message}", Toast.LENGTH_SHORT).show()
                                                }
                                            }
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        ) { padding ->
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            ) {
                val isWideDesktop = maxWidth >= 760.dp
                val totalWidthPx = with(LocalDensity.current) { maxWidth.toPx().coerceAtLeast(1f) }

                if (isWideDesktop) {
                    // DESKTOP / TABLET SPLIT-SCREEN (35% Left Chat | Draggable Divider | 65% Right Preview/Code)
                    Row(modifier = Modifier.fillMaxSize()) {
                        BuilderChatPanel(
                            messages = activeProject.messages,
                            isBuilding = isBuilding,
                            liveBuildSteps = liveBuildSteps,
                            liveElapsedSeconds = liveElapsedSeconds,
                            promptInput = promptInput,
                            attachedImageBitmap = attachedBitmap,
                            attachedImageLabel = attachedLabel,
                            onPromptChange = { promptInput = it },
                            onSendPrompt = { executeAiBuild(promptInput) },
                            onSelectTemplate = { tpl -> executeAiBuild(tpl.prompt) },
                            onAttachImageClick = {
                                photoPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            onClearAttachedImage = {
                                attachedBitmap = null
                                attachedLabel = null
                            },
                            onVoiceInputClick = {
                                val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                                    putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                                    putExtra(RecognizerIntent.EXTRA_PROMPT, "Describe the app or website to build")
                                }
                                runCatching { voiceLauncher.launch(intent) }
                                    .onFailure { Toast.makeText(context, "Voice input unavailable on this device", Toast.LENGTH_SHORT).show() }
                            },
                            onOpenDiff = { ckptId, prevId ->
                                val curr = activeProject.checkpoints.firstOrNull { it.id == ckptId }
                                val prev = prevId?.let { id -> activeProject.checkpoints.firstOrNull { it.id == id } }
                                if (curr != null) diffCheckpointPair = curr to prev
                            },
                            onRevertToCheckpoint = { ckptId ->
                                val idx = activeProject.checkpoints.indexOfFirst { it.id == ckptId }
                                if (idx >= 0) applyCheckpointIndex(idx, "Reverted to v${activeProject.checkpoints[idx].versionNumber}")
                            },
                            onOpenFileInCode = { fileName ->
                                selectedFileName = fileName
                                desktopShowCode = true
                            },
                            modifier = Modifier
                                .fillMaxHeight()
                                .weight(splitFraction)
                        )

                        // Draggable Split-Screen Divider
                        Box(
                            modifier = Modifier
                                .width(10.dp)
                                .fillMaxHeight()
                                .background(NexarvisSurface)
                                .pointerInput(totalWidthPx) {
                                    detectHorizontalDragGestures { _, dragAmount ->
                                        val delta = dragAmount / totalWidthPx
                                        splitFraction = (splitFraction + delta).coerceIn(0.26f, 0.55f)
                                    }
                                }
                                .testTag("builder_split_divider"),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(3.dp)
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(99.dp))
                                    .background(NexarvisCyan.copy(alpha = 0.65f))
                            )
                        }

                        // Right Studio Pane (Preview / Code + Bottom-Right Console Badge)
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .weight(1f - splitFraction)
                        ) {
                            if (desktopShowCode) {
                                BuilderCodeEditorPane(
                                    files = activeProject.files,
                                    selectedFileName = selectedFileName,
                                    draftCode = draftFileContent,
                                    showModeToggle = true,
                                    onTogglePreviewMode = { desktopShowCode = false },
                                    onSelectFile = { selectedFileName = it },
                                    onDraftChange = { draftFileContent = it },
                                    onApplyAndRun = { applyManualCodeEdit() },
                                    onCopyCode = {
                                        val cb = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                        cb.setPrimaryClip(ClipData.newPlainText(selectedFileName, draftFileContent))
                                        Toast.makeText(context, "Copied $selectedFileName", Toast.LENGTH_SHORT).show()
                                    },
                                    onAddNewFile = { newName ->
                                        if (activeProject.files.none { it.name.equals(newName, ignoreCase = true) }) {
                                            val newFile = BuilderFile(newName, NexoraAppBuilderBundler.inferLanguage(newName), "// $newName\n")
                                            persistActiveProject(activeProject.copy(files = activeProject.files + newFile))
                                            selectedFileName = newName
                                        }
                                    }
                                )
                            } else {
                                BuilderLivePreviewPane(
                                    assembledHtml = assembledHtml,
                                    reloadNonce = reloadNonce,
                                    viewport = viewportPreset,
                                    isLandscape = isLandscape,
                                    showCodeModeToggle = true,
                                    isCodeModeActive = false,
                                    onToggleCodeMode = { desktopShowCode = it },
                                    onSelectViewport = { viewportPreset = it },
                                    onToggleOrientation = { isLandscape = !isLandscape },
                                    onReload = {
                                        consoleLogs.clear()
                                        reloadNonce += 1
                                    },
                                    onOpenFullscreen = { showFullscreenPreview = true },
                                    onCaptureScreenshot = { bmp ->
                                        scope.launch {
                                            val res = DeviceMediaFileManager.saveImageToDeviceStorage(
                                                context = context,
                                                bitmap = bmp,
                                                title = "${activeProject.name}_Preview"
                                            )
                                            res.onSuccess { (_, path) ->
                                                Toast.makeText(context, "Screenshot saved: $path", Toast.LENGTH_SHORT).show()
                                            }.onFailure {
                                                Toast.makeText(context, "Screenshot failed", Toast.LENGTH_SHORT).show()
                                            }
                                        }
                                    },
                                    onConsoleLog = ::appendConsoleLog
                                )
                            }

                            BuilderConsoleStatusBadge(
                                logs = consoleLogs,
                                onClick = { showConsoleDrawer = true },
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .padding(12.dp)
                            )
                        }
                    }
                } else {
                    // MOBILE ADAPTIVE WORKSPACE: Top Switcher Tabs [Chat] | [Preview] | [Code]
                    Column(modifier = Modifier.fillMaxSize()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(NexarvisSurface)
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            BuilderWorkspaceTab.entries.forEach { tab ->
                                val selected = tab == mobileTab
                                val icon = when (tab) {
                                    BuilderWorkspaceTab.CHAT -> Icons.Default.ChatBubbleOutline
                                    BuilderWorkspaceTab.PREVIEW -> Icons.Default.Visibility
                                    BuilderWorkspaceTab.CODE -> Icons.Default.Code
                                }
                                val shape = RoundedCornerShape(12.dp)
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(42.dp)
                                        .clip(shape)
                                        .then(
                                            if (selected) Modifier.background(Nexarvis3DPrimaryGradient)
                                            else Modifier.background(NexarvisSurfaceElevated)
                                        )
                                        .border(1.dp, if (selected) NexarvisCyan else NexarvisBorder, shape)
                                        .clickable { mobileTab = tab }
                                        .testTag("builder_tab_${tab.label.lowercase()}"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = icon,
                                            contentDescription = tab.label,
                                            tint = if (selected) Color.White else NexarvisSecondaryText,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = tab.label,
                                            color = if (selected) Color.White else NexarvisSecondaryText,
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                            fontSize = 12.5.sp
                                        )
                                    }
                                }
                            }
                        }

                        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                            when (mobileTab) {
                                BuilderWorkspaceTab.CHAT -> BuilderChatPanel(
                                    messages = activeProject.messages,
                                    isBuilding = isBuilding,
                                    liveBuildSteps = liveBuildSteps,
                                    liveElapsedSeconds = liveElapsedSeconds,
                                    promptInput = promptInput,
                                    attachedImageBitmap = attachedBitmap,
                                    attachedImageLabel = attachedLabel,
                                    onPromptChange = { promptInput = it },
                                    onSendPrompt = { executeAiBuild(promptInput) },
                                    onSelectTemplate = { tpl -> executeAiBuild(tpl.prompt) },
                                    onAttachImageClick = {
                                        photoPickerLauncher.launch(
                                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                        )
                                    },
                                    onClearAttachedImage = {
                                        attachedBitmap = null
                                        attachedLabel = null
                                    },
                                    onVoiceInputClick = {
                                        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                                            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                                            putExtra(RecognizerIntent.EXTRA_PROMPT, "Describe the app or website to build")
                                        }
                                        runCatching { voiceLauncher.launch(intent) }
                                            .onFailure { Toast.makeText(context, "Voice input unavailable on this device", Toast.LENGTH_SHORT).show() }
                                    },
                                    onOpenDiff = { ckptId, prevId ->
                                        val curr = activeProject.checkpoints.firstOrNull { it.id == ckptId }
                                        val prev = prevId?.let { id -> activeProject.checkpoints.firstOrNull { it.id == id } }
                                        if (curr != null) diffCheckpointPair = curr to prev
                                    },
                                    onRevertToCheckpoint = { ckptId ->
                                        val idx = activeProject.checkpoints.indexOfFirst { it.id == ckptId }
                                        if (idx >= 0) applyCheckpointIndex(idx, "Reverted to v${activeProject.checkpoints[idx].versionNumber}")
                                    },
                                    onOpenFileInCode = { fileName ->
                                        selectedFileName = fileName
                                        mobileTab = BuilderWorkspaceTab.CODE
                                    }
                                )

                                BuilderWorkspaceTab.PREVIEW -> BuilderLivePreviewPane(
                                    assembledHtml = assembledHtml,
                                    reloadNonce = reloadNonce,
                                    viewport = viewportPreset,
                                    isLandscape = isLandscape,
                                    showCodeModeToggle = false,
                                    isCodeModeActive = false,
                                    onToggleCodeMode = { if (it) mobileTab = BuilderWorkspaceTab.CODE },
                                    onSelectViewport = { viewportPreset = it },
                                    onToggleOrientation = { isLandscape = !isLandscape },
                                    onReload = {
                                        consoleLogs.clear()
                                        reloadNonce += 1
                                    },
                                    onOpenFullscreen = { showFullscreenPreview = true },
                                    onCaptureScreenshot = { bmp ->
                                        scope.launch {
                                            val res = DeviceMediaFileManager.saveImageToDeviceStorage(
                                                context = context,
                                                bitmap = bmp,
                                                title = "${activeProject.name}_Preview"
                                            )
                                            res.onSuccess { (_, path) ->
                                                Toast.makeText(context, "Screenshot saved: $path", Toast.LENGTH_SHORT).show()
                                            }.onFailure {
                                                Toast.makeText(context, "Screenshot failed", Toast.LENGTH_SHORT).show()
                                            }
                                        }
                                    },
                                    onConsoleLog = ::appendConsoleLog
                                )

                                BuilderWorkspaceTab.CODE -> BuilderCodeEditorPane(
                                    files = activeProject.files,
                                    selectedFileName = selectedFileName,
                                    draftCode = draftFileContent,
                                    showModeToggle = false,
                                    onTogglePreviewMode = { mobileTab = BuilderWorkspaceTab.PREVIEW },
                                    onSelectFile = { selectedFileName = it },
                                    onDraftChange = { draftFileContent = it },
                                    onApplyAndRun = { applyManualCodeEdit() },
                                    onCopyCode = {
                                        val cb = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                        cb.setPrimaryClip(ClipData.newPlainText(selectedFileName, draftFileContent))
                                        Toast.makeText(context, "Copied $selectedFileName", Toast.LENGTH_SHORT).show()
                                    },
                                    onAddNewFile = { newName ->
                                        if (activeProject.files.none { it.name.equals(newName, ignoreCase = true) }) {
                                            val newFile = BuilderFile(newName, NexoraAppBuilderBundler.inferLanguage(newName), "// $newName\n")
                                            persistActiveProject(activeProject.copy(files = activeProject.files + newFile))
                                            selectedFileName = newName
                                        }
                                    }
                                )
                            }

                            if (mobileTab != BuilderWorkspaceTab.CHAT) {
                                BuilderConsoleStatusBadge(
                                    logs = consoleLogs,
                                    onClick = { showConsoleDrawer = true },
                                    modifier = Modifier
                                        .align(Alignment.BottomEnd)
                                        .padding(12.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Rename Project Dialog
    if (showRenameDialog) {
        AlertDialog(
            onDismissRequest = { showRenameDialog = false },
            containerColor = NexarvisSurface,
            title = { Text("Rename Project", color = NexarvisWhiteText, fontWeight = FontWeight.Bold) },
            text = {
                OutlinedTextField(
                    value = renameDraft,
                    onValueChange = { renameDraft = it },
                    singleLine = true,
                    label = { Text("Project Name") }
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val trimmed = renameDraft.trim()
                        if (trimmed.isNotBlank()) {
                            persistActiveProject(activeProject.copy(name = trimmed))
                        }
                        showRenameDialog = false
                    }
                ) { Text("Save", color = NexarvisCyan, fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { showRenameDialog = false }) { Text("Cancel", color = NexarvisSecondaryText) }
            }
        )
    }

    // Fullscreen Interactive Preview Modal
    if (showFullscreenPreview) {
        Dialog(
            onDismissRequest = { showFullscreenPreview = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Box(modifier = Modifier.fillMaxSize().background(Color(0xFF060A14))) {
                SandboxWebView(
                    assembledHtml = assembledHtml,
                    reloadNonce = reloadNonce,
                    onConsoleLog = ::appendConsoleLog,
                    modifier = Modifier.fillMaxSize()
                )
                Surface(
                    onClick = { showFullscreenPreview = false },
                    shape = RoundedCornerShape(99.dp),
                    color = Color.Black.copy(alpha = 0.78f),
                    border = BorderStroke(1.dp, NexarvisCyan),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Close, contentDescription = "Exit fullscreen", tint = Color.White, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Exit Fullscreen", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }

    // Console Drawer Modal with One-Click Auto-Fix
    if (showConsoleDrawer) {
        BuilderConsoleDrawerDialog(
            logs = consoleLogs,
            onClearLogs = { consoleLogs.clear() },
            onAutoFixWithAi = { errMessage ->
                mobileTab = BuilderWorkspaceTab.CHAT
                executeAiBuild("Fix this runtime error cleanly while preserving all UI and features: $errMessage")
            },
            onDismiss = { showConsoleDrawer = false }
        )
    }

    // Diff / Compare Modal
    diffCheckpointPair?.let { (currentCkpt, prevCkpt) ->
        BuilderDiffCompareDialog(
            currentCheckpoint = currentCkpt,
            previousCheckpoint = prevCkpt,
            onDismiss = { diffCheckpointPair = null }
        )
    }
}
