package com.example.ui.viewmodel

import android.content.Context
import android.content.Intent
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.repository.NexarvisRepository
import com.example.nexarvis.core.NexarvisActivityItemModel
import com.example.nexarvis.core.NexarvisApprovalRequest
import com.example.nexarvis.core.NexarvisIntelligenceOrchestrator
import com.example.nexarvis.core.NexarvisMemoryCategory
import com.example.nexarvis.core.NexarvisMemoryRecord
import com.example.nexarvis.core.NexarvisPermissionLevel
import com.example.nexarvis.core.NexarvisTask
import com.example.nexarvis.core.NexarvisTaskStatus
import com.example.nexarvis.core.NexarvisTaskStep
import com.example.nexarvis.core.NexarvisToolRegistry
import com.example.nexarvis.core.NexarvisToolSpec
import com.example.nexarvis.core.NexarvisWorkflowSpec
import com.example.nexarvis.core.NexarvisWorkflowStepSpec
import com.example.service.AutomationWorkStudioEngine
import com.example.service.DeviceControlManager
import com.example.service.MasterDeviceMode
import com.example.service.NexarvisActionCategory
import com.example.service.NexarvisAppPlugin
import com.example.service.NexarvisBackgroundStatus
import com.example.service.NexarvisCommandEngine
import com.example.service.NexarvisPluginAction
import com.example.service.NexarvisPluginRegistry
import com.example.service.NexarvisRuntimeBridge
import com.example.service.NexarvisTelemetry
import com.example.service.VoiceManager
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.UUID

enum class NexarvisCoreState {
    STANDBY,
    LISTENING,
    PROCESSING,
    EXECUTING,
    SPEAKING,
    ALERT
}

data class NexarvisLogEntry(
    val id: Long,
    val timestamp: String,
    val operatorCommand: String,
    val responseText: String,
    val spokenText: String,
    val category: NexarvisActionCategory,
    val badge: String,
    val navigateToRoute: String? = null,
    val isAlert: Boolean = false
)

data class NexarvisUiState(
    val coreState: NexarvisCoreState = NexarvisCoreState.STANDBY,
    val telemetry: NexarvisTelemetry = NexarvisTelemetry(),
    val commandLog: List<NexarvisLogEntry> = emptyList(),
    val activeTasks: List<NexarvisTask> = emptyList(),
    val pendingApproval: NexarvisApprovalRequest? = null,
    val liveTranscript: String = "",
    val reviewTranscriptBeforeSend: Boolean = false,
    val memoryEnabled: Boolean = true,
    val audioRms: Float = 0f,
    val voiceReplyEnabled: Boolean = true,
    val handsFreeEnabled: Boolean = false,
    val activeCountdownLabel: String? = null,
    val activeCountdownRemainingSeconds: Int = 0,
    val pendingNavigationRoute: String? = null,
    val statusBanner: String = "NEXARVIS CORE ONLINE • ALL TOOLS READY",
    val operatorName: String? = null,
    val lastVoiceError: String? = null
)

class NexarvisViewModel(
    private val appContext: Context,
    private val commandEngine: NexarvisCommandEngine,
    private val deviceControlManager: DeviceControlManager,
    private val automationEngine: AutomationWorkStudioEngine,
    private val pluginRegistry: NexarvisPluginRegistry,
    private val voiceManager: VoiceManager,
    private val toolRegistry: NexarvisToolRegistry,
    private val orchestrator: NexarvisIntelligenceOrchestrator,
    private val repository: NexarvisRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(NexarvisUiState())
    val uiState: StateFlow<NexarvisUiState> = _uiState.asStateFlow()

    val plugins: StateFlow<List<NexarvisAppPlugin>> = pluginRegistry.plugins
    val backgroundStatus: StateFlow<NexarvisBackgroundStatus> = NexarvisRuntimeBridge.status

    val memories: StateFlow<List<NexarvisMemoryRecord>> = repository.memories
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val workflows: StateFlow<List<NexarvisWorkflowSpec>> = repository.workflows
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val activities: StateFlow<List<NexarvisActivityItemModel>> = repository.activities
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val registeredTools: List<NexarvisToolSpec>
        get() = toolRegistry.listSpecs()

    private var telemetryJob: Job? = null
    private var countdownJob: Job? = null
    private var hasBootedGreeting = false
    private var logIdCounter = 1L

    private val timeFormat = SimpleDateFormat("HH:mm:ss", Locale.US)

    init {
        NexarvisRuntimeBridge.loadPreferences(appContext)
        viewModelScope.launch {
            repository.ensureDefaultWorkflowTemplates()
        }
        observeVoiceFlows()
        observeBackgroundEvents()
        refreshTelemetry()
    }

    private fun observeBackgroundEvents() {
        viewModelScope.launch {
            NexarvisRuntimeBridge.backgroundEvents.collect { event ->
                appendLog(
                    operatorCommand = "[BG] ${event.command}",
                    responseText = event.result.displayReply,
                    spokenText = event.result.spokenReply,
                    category = event.result.category,
                    badge = "BG • ${event.result.badge}",
                    navigateToRoute = event.result.navigateToRoute,
                    isAlert = event.result.isAlert
                )
                repository.recordActivity(
                    actionType = "BACKGROUND_CMD",
                    toolId = "bg.relay",
                    summary = "${event.command} -> ${event.result.displayReply}",
                    status = if (event.result.isAlert) "FAILED" else "COMPLETED"
                )
                refreshTelemetry()
            }
        }
    }

    private fun observeVoiceFlows() {
        viewModelScope.launch {
            voiceManager.isListening.collect { listening ->
                _uiState.update { state ->
                    val nextCore = when {
                        state.telemetry.activeProtocol == MasterDeviceMode.EMERGENCY_SOS -> NexarvisCoreState.ALERT
                        listening -> NexarvisCoreState.LISTENING
                        state.coreState == NexarvisCoreState.LISTENING -> NexarvisCoreState.STANDBY
                        else -> state.coreState
                    }
                    state.copy(
                        coreState = nextCore,
                        statusBanner = if (listening) "LISTENING FOR DIRECTIVE…" else state.statusBanner
                    )
                }
            }
        }

        viewModelScope.launch {
            voiceManager.isSpeaking.collect { speaking ->
                _uiState.update { state ->
                    val nextCore = when {
                        state.telemetry.activeProtocol == MasterDeviceMode.EMERGENCY_SOS -> NexarvisCoreState.ALERT
                        speaking -> NexarvisCoreState.SPEAKING
                        state.coreState == NexarvisCoreState.SPEAKING -> NexarvisCoreState.STANDBY
                        else -> state.coreState
                    }
                    state.copy(coreState = nextCore)
                }
            }
        }

        viewModelScope.launch {
            voiceManager.partialSpeechText.collect { partial ->
                if (partial.isNotBlank()) {
                    _uiState.update { it.copy(liveTranscript = partial, lastVoiceError = null) }
                }
            }
        }

        viewModelScope.launch {
            voiceManager.audioRmsLevel.collect { rms ->
                _uiState.update { it.copy(audioRms = rms) }
            }
        }
    }

    fun onScreenActivated(operatorName: String?) {
        _uiState.update { it.copy(operatorName = operatorName) }
        attachVoiceCallbacks()
        pluginRegistry.refreshPlugins()
        startTelemetryPolling()

        if (!hasBootedGreeting) {
            hasBootedGreeting = true
            val telemetry = commandEngine.collectLiveTelemetry()
            val pluginCount = pluginRegistry.plugins.value.size
            val toolCount = toolRegistry.listSpecs().size
            val salutation = timeOfDaySalutation()
            val address = operatorName?.trim()?.substringBefore(" ")?.takeIf { it.isNotBlank() } ?: "Commander"
            val greeting = "$salutation, $address. NEXARVIS Core is online with $toolCount registered capability tools and $pluginCount app plugins connected. Battery at ${telemetry.batteryLevel}%, RAM ${telemetry.ramUsagePercent}%, network ${telemetry.networkStatus}. Ready for your directive."
            appendLog(
                operatorCommand = "SYSTEM BOOT // NEXARVIS CORE",
                responseText = greeting,
                spokenText = greeting,
                category = NexarvisActionCategory.DIAGNOSTICS,
                badge = "CORE ONLINE"
            )
            _uiState.update {
                it.copy(
                    telemetry = telemetry,
                    statusBanner = "ONLINE • $toolCount TOOLS • $pluginCount PLUGINS • ${telemetry.batteryLevel}%"
                )
            }
        }
    }

    fun onScreenDeactivated() {
        telemetryJob?.cancel()
        telemetryJob = null
        if (_uiState.value.handsFreeEnabled) {
            voiceManager.stopContinuousListening()
            _uiState.update { it.copy(handsFreeEnabled = false) }
        } else {
            voiceManager.stopListening()
        }
        voiceManager.stopSpeaking()
        voiceManager.onSpeechFinalResult = null
        voiceManager.onSpeechPartialResult = null
        voiceManager.onSpeechError = null
    }

    private fun attachVoiceCallbacks() {
        voiceManager.onSpeechPartialResult = { partial ->
            _uiState.update { it.copy(liveTranscript = partial, lastVoiceError = null) }
        }
        voiceManager.onSpeechFinalResult = { recognized ->
            val trimmed = recognized.trim()
            if (trimmed.isNotBlank()) {
                _uiState.update { it.copy(liveTranscript = trimmed, lastVoiceError = null) }
                if (!_uiState.value.reviewTranscriptBeforeSend) {
                    submitCommand(trimmed)
                } else {
                    _uiState.update {
                        it.copy(statusBanner = "TRANSCRIPT READY • REVIEW OR SEND")
                    }
                }
            }
        }
        voiceManager.onSpeechError = { _, message ->
            reportVoiceError(message)
        }
    }

    fun isSpeechRecognizerAvailable(): Boolean = voiceManager.isSpeechRecognizerAvailable()

    fun createVoiceFallbackIntent(): Intent = voiceManager.createRecognizerIntent(
        prompt = "Speak a NEXARVIS command (e.g., Flashlight on, System status, Open Academy)..."
    )

    fun handleRecognizerIntentResult(data: Intent?) {
        val recognized = voiceManager.parseRecognizerResults(data)
            .firstOrNull { it.isNotBlank() }
            ?.trim()
            ?: return
        _uiState.update { it.copy(liveTranscript = recognized, lastVoiceError = null) }
        if (!_uiState.value.reviewTranscriptBeforeSend) {
            submitCommand(recognized)
        } else {
            _uiState.update { it.copy(statusBanner = "VOICE CAPTURED • TAP SEND TO EXECUTE") }
        }
    }

    private fun startTelemetryPolling() {
        telemetryJob?.cancel()
        telemetryJob = viewModelScope.launch {
            while (isActive) {
                refreshTelemetry()
                delay(2400L)
            }
        }
    }

    fun refreshTelemetry() {
        val snapshot = commandEngine.collectLiveTelemetry()
        _uiState.update { state ->
            val alertCore = if (snapshot.activeProtocol == MasterDeviceMode.EMERGENCY_SOS) {
                NexarvisCoreState.ALERT
            } else if (state.coreState == NexarvisCoreState.ALERT) {
                NexarvisCoreState.STANDBY
            } else {
                state.coreState
            }
            state.copy(
                telemetry = snapshot,
                coreState = alertCore
            )
        }
    }

    // --- Central NEXARVIS Core Command Pipeline ---

    fun submitCommand(command: String) {
        val trimmed = command.trim()
        if (trimmed.isBlank()) return

        voiceManager.notifyAiThinkingStarted()
        _uiState.update {
            it.copy(
                coreState = NexarvisCoreState.PROCESSING,
                liveTranscript = "",
                statusBanner = "PLANNING: ${trimmed.take(36).uppercase(Locale.US)}"
            )
        }

        viewModelScope.launch {
            try {
                val activeMemories = if (_uiState.value.memoryEnabled) {
                    repository.getEnabledMemories()
                } else {
                    emptyList()
                }

                val planned = orchestrator.planCommand(
                    rawInput = trimmed,
                    activeMemories = activeMemories
                )
                upsertActiveTask(planned)
                repository.persistTask(planned)

                runTaskThroughOrchestrator(planned)
            } catch (e: Exception) {
                voiceManager.notifyAiThinkingFinished()
                val errText = "Execution fault: ${e.message ?: "Unknown error"}. Standing by."
                appendLog(
                    operatorCommand = trimmed,
                    responseText = errText,
                    spokenText = errText,
                    category = NexarvisActionCategory.DIAGNOSTICS,
                    badge = "FAULT",
                    isAlert = true
                )
                _uiState.update {
                    it.copy(
                        coreState = NexarvisCoreState.STANDBY,
                        statusBanner = "RECOVERY COMPLETE • READY"
                    )
                }
            }
        }
    }

    private suspend fun runTaskThroughOrchestrator(task: NexarvisTask) {
        _uiState.update { it.copy(coreState = NexarvisCoreState.EXECUTING) }
        val completed = orchestrator.executeTask(task) { updated ->
            upsertActiveTask(updated)
        }
        upsertActiveTask(completed)
        repository.persistTask(completed)

        val latestTelemetry = commandEngine.collectLiveTelemetry()

        if (completed.status == NexarvisTaskStatus.AWAITING_APPROVAL) {
            val approvalReq = orchestrator.buildApprovalRequest(completed)
            repository.recordActivity(
                actionType = "APPROVAL_GATE",
                toolId = approvalReq?.toolId ?: "core.approval",
                summary = completed.resultSummary,
                status = "AWAITING_APPROVAL"
            )
            _uiState.update {
                it.copy(
                    telemetry = latestTelemetry,
                    coreState = NexarvisCoreState.STANDBY,
                    pendingApproval = approvalReq,
                    statusBanner = "AWAITING OPERATOR APPROVAL"
                )
            }
            voiceManager.notifyAiThinkingFinished()
            return
        }

        val isFailure = completed.status == NexarvisTaskStatus.FAILED
        val badge = when (completed.status) {
            NexarvisTaskStatus.COMPLETED -> "VERIFIED (${completed.steps.size} STEP${if (completed.steps.size == 1) "" else "S"})"
            NexarvisTaskStatus.FAILED -> "FAILED"
            NexarvisTaskStatus.CANCELLED -> "CANCELLED"
            else -> completed.status.name
        }

        appendLog(
            operatorCommand = completed.request,
            responseText = completed.resultSummary.ifBlank { "Task finished with status ${completed.status.name}." },
            spokenText = completed.resultSummary.ifBlank { "Completed." },
            category = NexarvisActionCategory.AI_BRIEFING,
            badge = badge,
            navigateToRoute = completed.navigateToRoute,
            isAlert = isFailure
        )
        repository.recordActivity(
            actionType = "TASK_${completed.status.name}",
            toolId = completed.steps.joinToString("+") { it.toolId },
            summary = completed.resultSummary.take(180),
            status = completed.status.name
        )

        _uiState.update {
            it.copy(
                telemetry = latestTelemetry,
                coreState = if (isFailure) NexarvisCoreState.ALERT else NexarvisCoreState.STANDBY,
                statusBanner = "$badge • ${latestTelemetry.networkStatus}",
                pendingNavigationRoute = completed.navigateToRoute
            )
        }

        voiceManager.notifyAiThinkingFinished()
        if (_uiState.value.voiceReplyEnabled && completed.resultSummary.isNotBlank()) {
            speakAsNexarvis(completed.resultSummary)
        }
    }

    fun approvePendingTask() {
        val req = _uiState.value.pendingApproval ?: return
        val task = _uiState.value.activeTasks.firstOrNull { it.taskId == req.taskId } ?: return
        _uiState.update { it.copy(pendingApproval = null) }
        viewModelScope.launch {
            repository.recordActivity("APPROVAL_GRANTED", req.toolId, "Operator approved: ${req.actionSummary}", "COMPLETED")
            val approvedTask = task.copy(approved = true)
            runTaskThroughOrchestrator(approvedTask)
        }
    }

    fun denyPendingTask() {
        val req = _uiState.value.pendingApproval ?: return
        val task = _uiState.value.activeTasks.firstOrNull { it.taskId == req.taskId }
        _uiState.update { it.copy(pendingApproval = null) }
        if (task != null) {
            cancelTask(task.taskId)
        }
        viewModelScope.launch {
            repository.recordActivity("APPROVAL_DENIED", req.toolId, "Operator denied: ${req.actionSummary}", "DENIED")
        }
    }

    fun approveTaskById(taskId: String) {
        val task = _uiState.value.activeTasks.firstOrNull { it.taskId == taskId } ?: return
        val req = orchestrator.buildApprovalRequest(task)
        if (req != null) {
            _uiState.update { it.copy(pendingApproval = req) }
        }
    }

    fun cancelTask(taskId: String) {
        val task = _uiState.value.activeTasks.firstOrNull { it.taskId == taskId } ?: return
        val cancelled = orchestrator.cancelTask(task)
        upsertActiveTask(cancelled)
        viewModelScope.launch {
            repository.persistTask(cancelled)
            repository.recordActivity("TASK_CANCELLED", "core.task", "Cancelled: ${task.request}", "CANCELLED")
        }
        _uiState.update { it.copy(statusBanner = "TASK CANCELLED") }
    }

    fun retryTask(taskId: String) {
        val old = _uiState.value.activeTasks.firstOrNull { it.taskId == taskId } ?: return
        val resetSteps = old.steps.map { s ->
            if (s.status == NexarvisTaskStatus.FAILED) s.copy(status = NexarvisTaskStatus.QUEUED, error = null) else s
        }
        val retried = old.copy(
            steps = resetSteps,
            status = NexarvisTaskStatus.QUEUED,
            error = null,
            idempotencyKey = UUID.randomUUID().toString(),
            updatedAt = System.currentTimeMillis()
        )
        viewModelScope.launch {
            runTaskThroughOrchestrator(retried)
        }
    }

    private fun upsertActiveTask(task: NexarvisTask) {
        _uiState.update { state ->
            val filtered = state.activeTasks.filterNot { it.taskId == task.taskId }
            state.copy(activeTasks = (listOf(task) + filtered).take(40))
        }
    }

    // --- Automation Workflows ---

    fun runWorkflow(workflow: NexarvisWorkflowSpec) {
        val now = System.currentTimeMillis()
        val taskId = "wf_run_${now}_${(100..999).random()}"
        val steps = workflow.steps.sortedBy { it.order }.mapIndexed { idx, wfStep ->
            val spec = toolRegistry.getSpec(wfStep.toolId)
            val needsApproval = wfStep.requiresApproval || spec?.permissionLevel == NexarvisPermissionLevel.REQUIRES_APPROVAL
            NexarvisTaskStep(
                stepId = "${taskId}_s$idx",
                index = idx,
                toolId = wfStep.toolId,
                title = wfStep.title,
                arguments = wfStep.arguments,
                permissionLevel = if (needsApproval) NexarvisPermissionLevel.REQUIRES_APPROVAL else NexarvisPermissionLevel.AUTO_APPROVED,
                approvalReason = spec?.approvalReason ?: if (needsApproval) "Workflow '${workflow.name}' includes a consequential step." else null
            )
        }
        val needsGate = workflow.requiresApproval || steps.any { it.permissionLevel == NexarvisPermissionLevel.REQUIRES_APPROVAL }
        val task = NexarvisTask(
            taskId = taskId,
            request = "Workflow: ${workflow.name}",
            planSummary = steps.joinToString(" -> ") { it.title },
            steps = steps,
            status = NexarvisTaskStatus.QUEUED,
            approvalRequired = needsGate,
            approvalReason = if (needsGate) "Approve execution of workflow '${workflow.name}' (${steps.size} steps)." else null,
            approved = !needsGate,
            idempotencyKey = UUID.randomUUID().toString(),
            createdAt = now,
            updatedAt = now
        )
        viewModelScope.launch {
            upsertActiveTask(task)
            repository.persistTask(task)
            runTaskThroughOrchestrator(task)
            val finalState = _uiState.value.activeTasks.firstOrNull { it.taskId == taskId }?.status?.name ?: "COMPLETED"
            repository.updateWorkflowRunResult(workflow, finalState)
        }
    }

    fun createCustomWorkflow(name: String, description: String, toolId: String, argKey: String, argVal: String) {
        if (name.isBlank()) return
        val spec = toolRegistry.getSpec(toolId)
        val reqApproval = spec?.permissionLevel == NexarvisPermissionLevel.REQUIRES_APPROVAL
        val wf = NexarvisWorkflowSpec(
            workflowId = "wf_${UUID.randomUUID().toString().take(8)}",
            name = name.trim(),
            description = description.trim().ifBlank { "Custom NEXARVIS workflow" },
            triggerLabel = "Manual",
            steps = listOf(
                NexarvisWorkflowStepSpec(
                    order = 1,
                    toolId = toolId,
                    title = spec?.displayName ?: toolId,
                    arguments = if (argKey.isNotBlank() && argVal.isNotBlank()) mapOf(argKey to argVal) else emptyMap(),
                    requiresApproval = reqApproval
                )
            ),
            requiresApproval = reqApproval
        )
        viewModelScope.launch {
            repository.saveWorkflow(wf)
        }
    }

    fun deleteWorkflow(workflowId: String) {
        viewModelScope.launch {
            repository.deleteWorkflow(workflowId)
        }
    }

    // --- Memory Controls ---

    fun setMemoryEnabled(enabled: Boolean) {
        _uiState.update {
            it.copy(
                memoryEnabled = enabled,
                statusBanner = if (enabled) "PERSISTENT MEMORY ENABLED" else "PERSISTENT MEMORY DISABLED"
            )
        }
    }

    fun saveMemory(
        category: NexarvisMemoryCategory,
        title: String,
        content: String,
        existingId: String? = null,
        existingVersion: Long = 0L
    ) {
        if (title.isBlank() || content.isBlank()) return
        viewModelScope.launch {
            repository.saveMemory(
                category = category,
                title = title,
                content = content,
                usedByTools = listOf("core.plan", "tools.create_report", "academy.create_flashcards", "nexora.ai_chat"),
                existingId = existingId,
                existingVersion = existingVersion
            )
        }
    }

    fun toggleMemoryItem(record: NexarvisMemoryRecord, enabled: Boolean) {
        viewModelScope.launch {
            repository.toggleMemoryEnabled(record, enabled)
        }
    }

    fun deleteMemory(id: String) {
        viewModelScope.launch {
            repository.deleteMemory(id)
        }
    }

    fun clearMemoryCategory(category: NexarvisMemoryCategory) {
        viewModelScope.launch {
            repository.clearMemoryCategory(category)
        }
    }

    fun clearActivityHistory() {
        viewModelScope.launch {
            repository.clearActivity()
        }
    }

    // --- Voice & Transcript Controls ---

    fun setReviewTranscriptBeforeSend(enabled: Boolean) {
        _uiState.update { it.copy(reviewTranscriptBeforeSend = enabled) }
    }

    fun updateLiveTranscript(text: String) {
        _uiState.update { it.copy(liveTranscript = text) }
    }

    fun reportVoiceError(message: String) {
        _uiState.update {
            it.copy(
                coreState = NexarvisCoreState.STANDBY,
                lastVoiceError = message,
                statusBanner = "VOICE NOTICE • TYPED INPUT READY"
            )
        }
    }

    // --- Background Daemon & Plugins ---

    fun startBackgroundDaemon() {
        NexarvisRuntimeBridge.startDaemon(appContext)
        deviceControlManager.vibratePattern(DeviceControlManager.VibrationType.DOUBLE_PULSE)
        val msg = "NEXARVIS Background Core activated. Persistent command relay is now live."
        appendLog("BACKGROUND DAEMON // START", msg, msg, NexarvisActionCategory.BACKGROUND, "DAEMON ONLINE")
        _uiState.update { it.copy(statusBanner = "BACKGROUND DAEMON ACTIVE • DEVICE-WIDE") }
        if (_uiState.value.voiceReplyEnabled) speakAsNexarvis(msg)
    }

    fun stopBackgroundDaemon() {
        NexarvisRuntimeBridge.stopDaemon(appContext)
        deviceControlManager.vibratePattern(DeviceControlManager.VibrationType.LIGHT_TICK)
        val msg = "NEXARVIS Background Core disengaged."
        appendLog("BACKGROUND DAEMON // STOP", msg, msg, NexarvisActionCategory.BACKGROUND, "DAEMON OFFLINE")
        _uiState.update { it.copy(statusBanner = "BACKGROUND DAEMON STOPPED") }
    }

    fun setAutoStartOnBoot(enabled: Boolean) {
        NexarvisRuntimeBridge.setAutoStartOnBoot(appContext, enabled)
    }

    fun setBackgroundVoiceReply(enabled: Boolean) {
        NexarvisRuntimeBridge.setVoiceReplyInBackground(appContext, enabled)
    }

    fun refreshPlugins() {
        pluginRegistry.refreshPlugins()
        val count = pluginRegistry.plugins.value.size
        _uiState.update { it.copy(statusBanner = "PLUGIN SCAN COMPLETE • $count APPS READY") }
    }

    fun togglePlugin(pluginId: String, enabled: Boolean) {
        pluginRegistry.setPluginEnabled(pluginId, enabled)
    }

    fun executePluginAction(
        plugin: NexarvisAppPlugin,
        action: NexarvisPluginAction,
        params: Map<String, String> = emptyMap()
    ) {
        _uiState.update {
            it.copy(
                coreState = NexarvisCoreState.EXECUTING,
                statusBanner = "PLUGIN: ${plugin.name.uppercase(Locale.US)} -> ${action.label.uppercase(Locale.US)}"
            )
        }
        viewModelScope.launch {
            val res = pluginRegistry.executePluginAction(plugin.id, action.id, params)
            if (res.success) {
                deviceControlManager.vibratePattern(DeviceControlManager.VibrationType.LIGHT_TICK)
            }
            appendLog(
                operatorCommand = "PLUGIN // ${plugin.name}: ${action.label}",
                responseText = res.message,
                spokenText = res.message,
                category = NexarvisActionCategory.PLUGIN,
                badge = res.badge,
                isAlert = !res.success
            )
            repository.recordActivity("PLUGIN_ACTION", "plugin.${plugin.id}", "${plugin.name}: ${action.label} -> ${res.message}", if (res.success) "COMPLETED" else "FAILED")
            _uiState.update {
                it.copy(
                    coreState = NexarvisCoreState.STANDBY,
                    statusBanner = "${res.badge} • ${plugin.name.uppercase(Locale.US)}"
                )
            }
            if (_uiState.value.voiceReplyEnabled && res.message.isNotBlank()) {
                speakAsNexarvis(res.message)
            }
        }
    }

    // --- Quick Protocols & Device Switches ---

    fun applyQuickProtocol(mode: MasterDeviceMode) {
        val callsign = NexarvisCommandEngine.protocolCallsign(mode)
        submitCommand("protocol ${callsign.lowercase(Locale.US)}")
    }

    fun toggleFlashlightQuick() {
        val next = !_uiState.value.telemetry.isFlashlightOn
        submitCommand(if (next) "flashlight on" else "flashlight off")
    }

    fun toggleStrobeQuick() {
        val next = !_uiState.value.telemetry.isStrobeActive
        submitCommand(if (next) "strobe on" else "strobe off")
    }

    fun toggleWakeLockQuick() {
        val next = !_uiState.value.telemetry.isKeepScreenAwake
        submitCommand(if (next) "keep screen awake" else "allow sleep")
    }

    fun toggleMuteQuick() {
        val muted = _uiState.value.telemetry.isMuted
        submitCommand(if (muted) "set volume 70%" else "mute audio")
    }

    fun toggleVoiceListening(): Boolean {
        if (voiceManager.isListening.value) {
            voiceManager.stopListening()
            _uiState.update { it.copy(statusBanner = "MIC STANDBY • TAP ORB TO SPEAK") }
            return true
        } else {
            voiceManager.stopSpeaking()
            attachVoiceCallbacks()
            _uiState.update { it.copy(lastVoiceError = null) }
            val started = voiceManager.startListening()
            if (started) {
                _uiState.update { it.copy(statusBanner = "LISTENING FOR DIRECTIVE…") }
            }
            return started
        }
    }

    fun toggleHandsFreeMode() {
        val next = !_uiState.value.handsFreeEnabled
        _uiState.update { it.copy(handsFreeEnabled = next) }
        if (next) {
            attachVoiceCallbacks()
            voiceManager.startContinuousListening()
            _uiState.update { it.copy(statusBanner = "HANDS-FREE VOICE LINK ACTIVE") }
        } else {
            voiceManager.stopContinuousListening()
            _uiState.update { it.copy(statusBanner = "HANDS-FREE DISENGAGED • PUSH-TO-TALK") }
        }
    }

    fun toggleVoiceReplyEnabled() {
        val next = !_uiState.value.voiceReplyEnabled
        if (!next) voiceManager.stopSpeaking()
        _uiState.update {
            it.copy(
                voiceReplyEnabled = next,
                statusBanner = if (next) "SPEECH OUTPUT ENABLED" else "SPEECH OUTPUT MUTED"
            )
        }
    }

    fun replayEntrySpeech(entry: NexarvisLogEntry) {
        speakAsNexarvis(entry.spokenText)
    }

    fun stopSpeaking() {
        voiceManager.stopSpeaking()
    }

    fun cancelHudCountdown() {
        countdownJob?.cancel()
        countdownJob = null
        _uiState.update {
            it.copy(
                activeCountdownLabel = null,
                activeCountdownRemainingSeconds = 0,
                statusBanner = "COUNTDOWN ABORTED"
            )
        }
    }

    fun consumePendingNavigation() {
        _uiState.update { it.copy(pendingNavigationRoute = null) }
    }

    fun clearCommandLog() {
        _uiState.update {
            it.copy(
                commandLog = emptyList(),
                statusBanner = "COMMAND LOG CLEARED • CORE READY"
            )
        }
    }

    private fun speakAsNexarvis(text: String) {
        voiceManager.speak(text = text, pitch = 0.92f, speed = 1.03f)
    }

    private fun appendLog(
        operatorCommand: String,
        responseText: String,
        spokenText: String,
        category: NexarvisActionCategory,
        badge: String,
        navigateToRoute: String? = null,
        isAlert: Boolean = false
    ) {
        val entry = NexarvisLogEntry(
            id = logIdCounter++,
            timestamp = timeFormat.format(Date()),
            operatorCommand = operatorCommand,
            responseText = responseText,
            spokenText = spokenText,
            category = category,
            badge = badge,
            navigateToRoute = navigateToRoute,
            isAlert = isAlert
        )
        _uiState.update { state ->
            state.copy(commandLog = (listOf(entry) + state.commandLog).take(50))
        }
    }

    private fun timeOfDaySalutation(): String {
        return when (Calendar.getInstance().get(Calendar.HOUR_OF_DAY)) {
            in 5..11 -> "Good morning"
            in 12..16 -> "Good afternoon"
            in 17..21 -> "Good evening"
            else -> "Systems active"
        }
    }

    override fun onCleared() {
        super.onCleared()
        telemetryJob?.cancel()
        countdownJob?.cancel()
    }
}
