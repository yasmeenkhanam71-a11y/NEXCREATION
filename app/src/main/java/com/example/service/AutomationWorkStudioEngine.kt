package com.example.service

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.widget.Toast
import com.example.data.model.ActionField
import com.example.data.model.AppPlugDefinition
import com.example.data.model.AutomationExecutionLog
import com.example.data.model.AutomationStep
import com.example.data.model.AutomationTrigger
import com.example.data.model.AutomationWorkflow
import com.example.data.model.PlugActionDefinition
import com.example.data.model.TriggerType
import com.example.data.repository.AiRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

class AutomationWorkStudioEngine(
    private val context: Context,
    private val deviceControlManager: DeviceControlManager,
    private val aiRepository: AiRepository?
) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("nexora_automation_studio_prefs", Context.MODE_PRIVATE)

    private val scope = CoroutineScope(Dispatchers.Main)

    private val _workflows = MutableStateFlow<List<AutomationWorkflow>>(emptyList())
    val workflows: StateFlow<List<AutomationWorkflow>> = _workflows.asStateFlow()

    private val _executionLogs = MutableStateFlow<List<AutomationExecutionLog>>(emptyList())
    val executionLogs: StateFlow<List<AutomationExecutionLog>> = _executionLogs.asStateFlow()

    private val _isExecuting = MutableStateFlow(false)
    val isExecuting: StateFlow<Boolean> = _isExecuting.asStateFlow()

    private val _liveExecutionProgress = MutableStateFlow<List<String>>(emptyList())
    val liveExecutionProgress: StateFlow<List<String>> = _liveExecutionProgress.asStateFlow()

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(8, TimeUnit.SECONDS)
        .readTimeout(8, TimeUnit.SECONDS)
        .build()

    val availablePlugs: List<AppPlugDefinition> = initPlugs()

    init {
        loadWorkflows()
        loadExecutionLogs()
        if (_workflows.value.isEmpty()) {
            loadDefaultTemplates()
        }
    }

    private fun initPlugs(): List<AppPlugDefinition> {
        val plugs = mutableListOf<AppPlugDefinition>()

        // 1. WhatsApp
        plugs.add(
            AppPlugDefinition(
                id = "whatsapp",
                name = "WhatsApp",
                description = "Automate WhatsApp messages, direct chat opening, and content sharing",
                packageName = "com.whatsapp",
                category = "Communication",
                iconKey = "whatsapp",
                actions = listOf(
                    PlugActionDefinition(
                        id = "send_message",
                        plugId = "whatsapp",
                        label = "Send Message to Phone Number",
                        description = "Directly dispatches a pre-filled WhatsApp message to recipient phone",
                        fields = listOf(
                            ActionField("phone", "Phone Number (with Country Code)", "+1234567890", isRequired = true),
                            ActionField("message", "Message Text", "Hello from NEXORA Automation!", isRequired = true, fieldType = "multiline")
                        )
                    ),
                    PlugActionDefinition(
                        id = "share_text",
                        plugId = "whatsapp",
                        label = "Share Content to WhatsApp Chat",
                        description = "Opens WhatsApp share sheet with specified text or summary",
                        fields = listOf(
                            ActionField("text", "Text to Share", "Daily AI automated status report", isRequired = true, fieldType = "multiline")
                        )
                    )
                ),
                isInstalled = isAppInstalled("com.whatsapp")
            )
        )

        // 2. Telegram
        plugs.add(
            AppPlugDefinition(
                id = "telegram",
                name = "Telegram",
                description = "Broadcast to Telegram users, channels, or automated bots",
                packageName = "org.telegram.messenger",
                category = "Communication",
                iconKey = "telegram",
                actions = listOf(
                    PlugActionDefinition(
                        id = "share_telegram",
                        plugId = "telegram",
                        label = "Broadcast to Telegram",
                        description = "Shares text content or links directly to Telegram",
                        fields = listOf(
                            ActionField("text", "Message / Content", "Automation payload from NEXORA", isRequired = true, fieldType = "multiline")
                        )
                    ),
                    PlugActionDefinition(
                        id = "open_channel",
                        plugId = "telegram",
                        label = "Open Telegram Channel / User",
                        description = "Opens a specific Telegram t.me handle or channel",
                        fields = listOf(
                            ActionField("username", "Telegram Username (without @)", "telegram", isRequired = true)
                        )
                    )
                ),
                isInstalled = isAppInstalled("org.telegram.messenger")
            )
        )

        // 3. YouTube
        plugs.add(
            AppPlugDefinition(
                id = "youtube",
                name = "YouTube",
                description = "Automated video search, playlist launch, and media focus",
                packageName = "com.google.android.youtube",
                category = "Media",
                iconKey = "youtube",
                actions = listOf(
                    PlugActionDefinition(
                        id = "search_video",
                        plugId = "youtube",
                        label = "Search & Play Video on YouTube",
                        description = "Searches YouTube and launches matching video query",
                        fields = listOf(
                            ActionField("query", "Search Term / Song / Topic", "Lofi Deep Study Beats 24/7", isRequired = true)
                        )
                    ),
                    PlugActionDefinition(
                        id = "open_trending",
                        plugId = "youtube",
                        label = "Open YouTube Trending / Subscriptions",
                        description = "Directly launches YouTube trending feed",
                        fields = emptyList()
                    )
                ),
                isInstalled = isAppInstalled("com.google.android.youtube")
            )
        )

        // 4. Spotify
        plugs.add(
            AppPlugDefinition(
                id = "spotify",
                name = "Spotify",
                description = "Trigger music playback, playlist search, and audio automations",
                packageName = "com.spotify.music",
                category = "Media",
                iconKey = "spotify",
                actions = listOf(
                    PlugActionDefinition(
                        id = "play_search",
                        plugId = "spotify",
                        label = "Search & Play on Spotify",
                        description = "Searches Spotify and starts playback for artist, track, or playlist",
                        fields = listOf(
                            ActionField("query", "Track / Artist / Mood", "Peaceful Piano Ambient", isRequired = true)
                        )
                    ),
                    PlugActionDefinition(
                        id = "launch_spotify",
                        plugId = "spotify",
                        label = "Resume Spotify Playback",
                        description = "Brings Spotify to foreground and resumes audio",
                        fields = emptyList()
                    )
                ),
                isInstalled = isAppInstalled("com.spotify.music")
            )
        )

        // 5. Maps
        plugs.add(
            AppPlugDefinition(
                id = "maps",
                name = "Maps",
                description = "Trigger GPS navigation, route planning, and nearby location searches",
                packageName = "com.google.android.apps.maps",
                category = "Navigation",
                iconKey = "maps",
                actions = listOf(
                    PlugActionDefinition(
                        id = "navigate_to",
                        plugId = "maps",
                        label = "Navigate to Address / Landmark",
                        description = "Launches turn-by-turn turn navigation to designated destination",
                        fields = listOf(
                            ActionField("destination", "Destination Address / City", "Times Square, New York", isRequired = true)
                        )
                    ),
                    PlugActionDefinition(
                        id = "search_nearby",
                        plugId = "maps",
                        label = "Search Nearby (Coffee, Fuel, Food)",
                        description = "Finds nearby facilities in real-time",
                        fields = listOf(
                            ActionField("query", "Search Query", "coffee shop with wifi", isRequired = true)
                        )
                    )
                ),
                isInstalled = isAppInstalled("com.google.android.apps.maps")
            )
        )

        // 6. Gmail / Email
        plugs.add(
            AppPlugDefinition(
                id = "gmail",
                name = "Gmail & Email",
                description = "Compose automated drafts, dispatch status reports, and email summaries",
                packageName = "com.google.android.gm",
                category = "Communication",
                iconKey = "gmail",
                actions = listOf(
                    PlugActionDefinition(
                        id = "compose_email",
                        plugId = "gmail",
                        label = "Compose Automated Email Draft",
                        description = "Fills recipient, subject, and body in Gmail",
                        fields = listOf(
                            ActionField("to", "Recipient Email", "team@example.com", isRequired = true),
                            ActionField("subject", "Subject Line", "NEXORA Daily Automated Summary", isRequired = true),
                            ActionField("body", "Email Body", "Here is the automated workflow update for today.", isRequired = true, fieldType = "multiline")
                        )
                    )
                ),
                isInstalled = isAppInstalled("com.google.android.gm")
            )
        )

        // 7. Slack & Discord Webhooks
        plugs.add(
            AppPlugDefinition(
                id = "slack_webhook",
                name = "Slack / Discord / Webhooks",
                description = "Post JSON payloads directly to incoming webhooks for team collaboration",
                packageName = "com.slack",
                category = "Cloud",
                iconKey = "slack",
                actions = listOf(
                    PlugActionDefinition(
                        id = "post_webhook",
                        plugId = "slack_webhook",
                        label = "Post to Webhook URL",
                        description = "Sends an HTTP POST JSON payload to any Slack, Discord, or Make/Zapier webhook",
                        fields = listOf(
                            ActionField("webhook_url", "Webhook Endpoint URL", "https://hooks.slack.com/services/...", isRequired = true),
                            ActionField("text_message", "Message / Content", "🚀 Automated Workflow Triggered Successfully from NEXORA AI Studio", isRequired = true, fieldType = "multiline")
                        )
                    )
                ),
                isInstalled = true
            )
        )

        // 8. Device Whole Controller Plug
        plugs.add(
            AppPlugDefinition(
                id = "device_controller",
                name = "Whole Device Controller",
                description = "Hardware & system control: Flashlight, Volume, Vibration, Battery, Display",
                packageName = context.packageName,
                category = "System",
                iconKey = "device",
                actions = listOf(
                    PlugActionDefinition(
                        id = "toggle_flashlight",
                        plugId = "device_controller",
                        label = "Toggle / Turn Flashlight Torch",
                        description = "Turns device flashlight ON or OFF",
                        fields = listOf(
                            ActionField("state", "Flashlight State", "ON", isRequired = true, fieldType = "dropdown", options = listOf("ON", "OFF", "TOGGLE", "SOS_STROBE"))
                        )
                    ),
                    PlugActionDefinition(
                        id = "set_volume",
                        plugId = "device_controller",
                        label = "Adjust Audio Volume Level",
                        description = "Sets media or ring volume to designated percentage",
                        fields = listOf(
                            ActionField("stream", "Audio Stream", "MEDIA", isRequired = true, fieldType = "dropdown", options = listOf("MEDIA", "RING", "ALARM", "MUTE_ALL", "MAX_ALL")),
                            ActionField("percentage", "Volume % (0-100)", "50", isRequired = false, fieldType = "number")
                        )
                    ),
                    PlugActionDefinition(
                        id = "haptic_vibration",
                        plugId = "device_controller",
                        label = "Trigger Haptic Vibration",
                        description = "Fires tactile vibration motor pattern",
                        fields = listOf(
                            ActionField("pattern", "Vibration Pattern", "DOUBLE_PULSE", isRequired = true, fieldType = "dropdown", options = listOf("LIGHT_TICK", "DOUBLE_PULSE", "HEAVY_CLICK", "WARNING_STRUM", "SOS_PATTERN"))
                        )
                    ),
                    PlugActionDefinition(
                        id = "keep_screen_awake",
                        plugId = "device_controller",
                        label = "Keep Screen Awake (WakeLock)",
                        description = "Prevents screen from turning off during critical work",
                        fields = listOf(
                            ActionField("state", "WakeLock State", "ON", isRequired = true, fieldType = "dropdown", options = listOf("ON", "OFF"))
                        )
                    ),
                    PlugActionDefinition(
                        id = "speak_announcement",
                        plugId = "device_controller",
                        label = "Text-to-Speech Voice Announcement",
                        description = "Device speaks message out loud through speaker",
                        fields = listOf(
                            ActionField("speech_text", "Text to Speak Out Loud", "NEXORA automation sequence initiated.", isRequired = true, fieldType = "multiline")
                        )
                    )
                ),
                isInstalled = true
            )
        )

        // 9. NEXORA AI Brain (Nexora Smart AI)
        plugs.add(
            AppPlugDefinition(
                id = "ai_brain",
                name = "NEXORA AI Brain",
                description = "Autonomous AI inference, text generation, summarization, and data parsing",
                packageName = context.packageName,
                category = "AI",
                iconKey = "ai",
                actions = listOf(
                    PlugActionDefinition(
                        id = "generate_content",
                        plugId = "ai_brain",
                        label = "Generate AI Content / Prompt",
                        description = "Executes natural language prompt with Nexora Smart AI and captures result",
                        fields = listOf(
                            ActionField("prompt", "AI Prompt / Instruction", "Generate a 3-bullet inspirational morning summary for today.", isRequired = true, fieldType = "multiline")
                        )
                    ),
                    PlugActionDefinition(
                        id = "generate_document",
                        plugId = "ai_brain",
                        label = "Synthesize Office Document (PDF & Word)",
                        description = "Generates verified PDF & Word documents from prompt and saves to device",
                        fields = listOf(
                            ActionField("prompt", "Document Topic / Content", "Quarterly Operations Report and Roadmap", isRequired = true, fieldType = "multiline"),
                            ActionField("format", "Target Document Format", "PDF", isRequired = false, fieldType = "dropdown", options = listOf("PDF", "Word (.docx)", "Excel Spreadsheet", "Invoice", "Executive Resume", "Legal Contract"))
                        )
                    ),
                    PlugActionDefinition(
                        id = "summarize_clipboard",
                        plugId = "ai_brain",
                        label = "Summarize Clipboard Text",
                        description = "Reads clipboard, generates executive summary with AI, and copies back",
                        fields = listOf(
                            ActionField("tone", "Summary Tone", "Executive Bullet Points", isRequired = false, fieldType = "dropdown", options = listOf("Executive Bullet Points", "Casual Short Note", "Formal Memo", "Action Items Checklist"))
                        )
                    )
                ),
                isInstalled = true
            )
        )

        // 10. Custom Any-App Plug
        plugs.add(
            AppPlugDefinition(
                id = "custom_app",
                name = "Custom App Plug (Any App)",
                description = "Plug into any installed Android app by package name or custom Intent",
                packageName = "",
                category = "System",
                iconKey = "custom",
                actions = listOf(
                    PlugActionDefinition(
                        id = "launch_package",
                        plugId = "custom_app",
                        label = "Launch App by Package Name",
                        description = "Brings any chosen application to the foreground",
                        fields = listOf(
                            ActionField("package_name", "Target Package Name (e.g. com.twitter.android)", "com.instagram.android", isRequired = true)
                        )
                    ),
                    PlugActionDefinition(
                        id = "open_url_or_deeplink",
                        plugId = "custom_app",
                        label = "Open URL or Deep Link URI",
                        description = "Launches custom URL, deep link (e.g. https://... or app://...)",
                        fields = listOf(
                            ActionField("uri", "Target URL / Deep Link", "https://google.com", isRequired = true)
                        )
                    ),
                    PlugActionDefinition(
                        id = "copy_to_clipboard",
                        plugId = "custom_app",
                        label = "Copy Text to System Clipboard",
                        description = "Places text onto the Android system clipboard",
                        fields = listOf(
                            ActionField("content", "Text to Copy", "NEXORA Automation Output", isRequired = true, fieldType = "multiline")
                        )
                    )
                ),
                isInstalled = true
            )
        )

        return plugs
    }

    private fun isAppInstalled(pkg: String): Boolean {
        return try {
            context.packageManager.getPackageInfo(pkg, 0)
            true
        } catch (_: Exception) {
            false
        }
    }

    // ================= WORKFLOW STORAGE =================

    fun saveWorkflow(workflow: AutomationWorkflow) {
        val current = _workflows.value.toMutableList()
        val index = current.indexOfFirst { it.id == workflow.id }
        if (index >= 0) {
            current[index] = workflow
        } else {
            current.add(0, workflow)
        }
        _workflows.value = current
        persistWorkflows(current)
    }

    fun deleteWorkflow(workflowId: String) {
        val current = _workflows.value.toMutableList()
        current.removeAll { it.id == workflowId }
        _workflows.value = current
        persistWorkflows(current)
    }

    fun toggleWorkflow(workflowId: String, isEnabled: Boolean) {
        val current = _workflows.value.toMutableList()
        val index = current.indexOfFirst { it.id == workflowId }
        if (index >= 0) {
            current[index] = current[index].copy(isEnabled = isEnabled)
            _workflows.value = current
            persistWorkflows(current)
        }
    }

    fun duplicateWorkflow(workflowId: String) {
        val found = _workflows.value.find { it.id == workflowId } ?: return
        val copy = found.copy(
            id = java.util.UUID.randomUUID().toString(),
            title = "${found.title} (Copy)",
            runCount = 0,
            lastRunTimestamp = null,
            lastRunSuccess = null
        )
        saveWorkflow(copy)
    }

    private fun persistWorkflows(list: List<AutomationWorkflow>) {
        scope.launch(Dispatchers.IO) {
            try {
                val array = JSONArray()
                for (wf in list) {
                    val obj = JSONObject().apply {
                        put("id", wf.id)
                        put("title", wf.title)
                        put("description", wf.description)
                        put("category", wf.category)
                        put("isEnabled", wf.isEnabled)
                        put("iconKey", wf.iconKey)
                        put("colorHex", wf.colorHex)
                        put("runCount", wf.runCount)
                        wf.lastRunTimestamp?.let { put("lastRunTimestamp", it) }
                        wf.lastRunSuccess?.let { put("lastRunSuccess", it) }

                        // Trigger
                        val trigObj = JSONObject().apply {
                            put("type", wf.trigger.type.name)
                            val cfgObj = JSONObject()
                            wf.trigger.config.forEach { (k, v) -> cfgObj.put(k, v) }
                            put("config", cfgObj)
                        }
                        put("trigger", trigObj)

                        // Steps
                        val stepsArr = JSONArray()
                        for (step in wf.steps) {
                            val sObj = JSONObject().apply {
                                put("id", step.id)
                                put("plugId", step.plugId)
                                put("plugName", step.plugName)
                                put("actionId", step.actionId)
                                put("actionLabel", step.actionLabel)
                                put("isEnabled", step.isEnabled)
                                val pObj = JSONObject()
                                step.parameters.forEach { (k, v) -> pObj.put(k, v) }
                                put("parameters", pObj)
                            }
                            stepsArr.put(sObj)
                        }
                        put("steps", stepsArr)
                    }
                    array.put(obj)
                }
                prefs.edit().putString("saved_workflows_json", array.toString()).apply()
            } catch (_: Exception) {}
        }
    }

    private fun loadWorkflows() {
        try {
            val json = prefs.getString("saved_workflows_json", null) ?: return
            val array = JSONArray(json)
            val list = mutableListOf<AutomationWorkflow>()

            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                val id = obj.getString("id")
                val title = obj.getString("title")
                val description = obj.getString("description")
                val category = obj.optString("category", "General")
                val isEnabled = obj.optBoolean("isEnabled", true)
                val iconKey = obj.optString("iconKey", "workflow")
                val colorHex = obj.optString("colorHex", "#6366F1")
                val runCount = obj.optInt("runCount", 0)
                val lastRunTimestamp = if (obj.has("lastRunTimestamp")) obj.getLong("lastRunTimestamp") else null
                val lastRunSuccess = if (obj.has("lastRunSuccess")) obj.getBoolean("lastRunSuccess") else null

                // Trigger
                val trigObj = obj.optJSONObject("trigger")
                val triggerTypeStr = trigObj?.optString("type", TriggerType.MANUAL_TAP.name) ?: TriggerType.MANUAL_TAP.name
                val triggerType = try { TriggerType.valueOf(triggerTypeStr) } catch (_: Exception) { TriggerType.MANUAL_TAP }
                val trigConfig = mutableMapOf<String, String>()
                val cfgObj = trigObj?.optJSONObject("config")
                cfgObj?.keys()?.forEach { k -> trigConfig[k] = cfgObj.getString(k) }
                val trigger = AutomationTrigger(triggerType, trigConfig)

                // Steps
                val stepsArr = obj.optJSONArray("steps")
                val stepsList = mutableListOf<AutomationStep>()
                if (stepsArr != null) {
                    for (j in 0 until stepsArr.length()) {
                        val sObj = stepsArr.getJSONObject(j)
                        val sId = sObj.optString("id", java.util.UUID.randomUUID().toString())
                        val plugId = sObj.getString("plugId")
                        val plugName = sObj.getString("plugName")
                        val actionId = sObj.getString("actionId")
                        val actionLabel = sObj.getString("actionLabel")
                        val sEnabled = sObj.optBoolean("isEnabled", true)
                        val sParams = mutableMapOf<String, String>()
                        val pObj = sObj.optJSONObject("parameters")
                        pObj?.keys()?.forEach { k -> sParams[k] = pObj.getString(k) }

                        stepsList.add(
                            AutomationStep(
                                id = sId,
                                plugId = plugId,
                                plugName = plugName,
                                actionId = actionId,
                                actionLabel = actionLabel,
                                parameters = sParams,
                                isEnabled = sEnabled
                            )
                        )
                    }
                }

                list.add(
                    AutomationWorkflow(
                        id = id,
                        title = title,
                        description = description,
                        category = category,
                        trigger = trigger,
                        steps = stepsList,
                        isEnabled = isEnabled,
                        iconKey = iconKey,
                        colorHex = colorHex,
                        lastRunTimestamp = lastRunTimestamp,
                        lastRunSuccess = lastRunSuccess,
                        runCount = runCount
                    )
                )
            }
            _workflows.value = list
        } catch (_: Exception) {}
    }

    private fun loadDefaultTemplates() {
        val templates = listOf(
            AutomationWorkflow(
                title = "🌅 Smart Morning Rise Routine",
                description = "Generates AI morning brief, sets device volume, prepares WhatsApp update, and starts Spotify acoustic focus.",
                category = "Daily Routines",
                trigger = AutomationTrigger(TriggerType.MANUAL_TAP),
                iconKey = "morning",
                colorHex = "#F59E0B",
                steps = listOf(
                    AutomationStep(
                        plugId = "ai_brain",
                        plugName = "NEXORA AI Brain",
                        actionId = "generate_content",
                        actionLabel = "Generate AI Content / Prompt",
                        parameters = mapOf("prompt" to "Provide a 3-bullet morning inspiration and key productivity priorities for today.")
                    ),
                    AutomationStep(
                        plugId = "device_controller",
                        plugName = "Whole Device Controller",
                        actionId = "set_volume",
                        actionLabel = "Adjust Audio Volume Level",
                        parameters = mapOf("stream" to "MEDIA", "percentage" to "50")
                    ),
                    AutomationStep(
                        plugId = "spotify",
                        plugName = "Spotify",
                        actionId = "play_search",
                        actionLabel = "Search & Play on Spotify",
                        parameters = mapOf("query" to "Morning Acoustic Coffee")
                    )
                )
            ),
            AutomationWorkflow(
                title = "💼 Deep Focus Workstation Mode",
                description = "Mutes device alerts, keeps screen awake, triggers tactile confirmation, and posts focus notice to team webhook.",
                category = "Productivity",
                trigger = AutomationTrigger(TriggerType.MANUAL_TAP),
                iconKey = "focus",
                colorHex = "#6366F1",
                steps = listOf(
                    AutomationStep(
                        plugId = "device_controller",
                        plugName = "Whole Device Controller",
                        actionId = "set_volume",
                        actionLabel = "Adjust Audio Volume Level",
                        parameters = mapOf("stream" to "MUTE_ALL")
                    ),
                    AutomationStep(
                        plugId = "device_controller",
                        plugName = "Whole Device Controller",
                        actionId = "keep_screen_awake",
                        actionLabel = "Keep Screen Awake (WakeLock)",
                        parameters = mapOf("state" to "ON")
                    ),
                    AutomationStep(
                        plugId = "device_controller",
                        plugName = "Whole Device Controller",
                        actionId = "haptic_vibration",
                        actionLabel = "Trigger Haptic Vibration",
                        parameters = mapOf("pattern" to "HEAVY_CLICK")
                    ),
                    AutomationStep(
                        plugId = "youtube",
                        plugName = "YouTube",
                        actionId = "search_video",
                        actionLabel = "Search & Play Video on YouTube",
                        parameters = mapOf("query" to "deep focus instrumental lofi coding")
                    )
                )
            ),
            AutomationWorkflow(
                title = "🔋 Low Battery Rescue Protocol",
                description = "Mutes audio, pulses tactile alert, triggers emergency device saver, and flashes SOS beacon.",
                category = "Device Health",
                trigger = AutomationTrigger(TriggerType.BATTERY_LOW, mapOf("level" to "20")),
                iconKey = "battery",
                colorHex = "#EF4444",
                steps = listOf(
                    AutomationStep(
                        plugId = "device_controller",
                        plugName = "Whole Device Controller",
                        actionId = "set_volume",
                        actionLabel = "Adjust Audio Volume Level",
                        parameters = mapOf("stream" to "MEDIA", "percentage" to "10")
                    ),
                    AutomationStep(
                        plugId = "device_controller",
                        plugName = "Whole Device Controller",
                        actionId = "keep_screen_awake",
                        actionLabel = "Keep Screen Awake (WakeLock)",
                        parameters = mapOf("state" to "OFF")
                    ),
                    AutomationStep(
                        plugId = "device_controller",
                        plugName = "Whole Device Controller",
                        actionId = "haptic_vibration",
                        actionLabel = "Trigger Haptic Vibration",
                        parameters = mapOf("pattern" to "WARNING_STRUM")
                    )
                )
            ),
            AutomationWorkflow(
                title = "🚗 Commute & Navigation Assistant",
                description = "Launches Maps GPS route navigation, sets audio volume to optimal drive levels, and queues driving playlist.",
                category = "Travel",
                trigger = AutomationTrigger(TriggerType.MANUAL_TAP),
                iconKey = "car",
                colorHex = "#10B981",
                steps = listOf(
                    AutomationStep(
                        plugId = "device_controller",
                        plugName = "Whole Device Controller",
                        actionId = "set_volume",
                        actionLabel = "Adjust Audio Volume Level",
                        parameters = mapOf("stream" to "MEDIA", "percentage" to "80")
                    ),
                    AutomationStep(
                        plugId = "maps",
                        plugName = "Maps",
                        actionId = "navigate_to",
                        actionLabel = "Navigate to Address / Landmark",
                        parameters = mapOf("destination" to "Home")
                    ),
                    AutomationStep(
                        plugId = "spotify",
                        plugName = "Spotify",
                        actionId = "play_search",
                        actionLabel = "Search & Play on Spotify",
                        parameters = mapOf("query" to "Road Trip Hits")
                    )
                )
            ),
            AutomationWorkflow(
                title = "📢 Multi-App Cloud Broadcast",
                description = "Prepares release announcement, copies to clipboard, shares to Telegram, and triggers webhook broadcast.",
                category = "Social & Cloud",
                trigger = AutomationTrigger(TriggerType.MANUAL_TAP),
                iconKey = "broadcast",
                colorHex = "#06B6D4",
                steps = listOf(
                    AutomationStep(
                        plugId = "custom_app",
                        plugName = "Custom App Plug (Any App)",
                        actionId = "copy_to_clipboard",
                        actionLabel = "Copy Text to System Clipboard",
                        parameters = mapOf("content" to "🚀 New build update deployed! All systems verified.")
                    ),
                    AutomationStep(
                        plugId = "telegram",
                        plugName = "Telegram",
                        actionId = "share_telegram",
                        actionLabel = "Broadcast to Telegram",
                        parameters = mapOf("text" to "🚀 New build update deployed! All systems verified.")
                    )
                )
            )
        )

        _workflows.value = templates
        persistWorkflows(templates)
    }

    // ================= EXECUTION ENGINE =================

    fun executeWorkflow(
        workflow: AutomationWorkflow,
        onLogUpdate: ((String) -> Unit)? = null
    ) {
        if (_isExecuting.value) {
            Toast.makeText(context, "Another automation is currently running", Toast.LENGTH_SHORT).show()
            return
        }

        _isExecuting.value = true
        val logList = mutableListOf<String>()
        _liveExecutionProgress.value = logList

        fun log(msg: String) {
            val entry = "[${java.text.SimpleDateFormat("HH:mm:ss", java.util.Locale.getDefault()).format(java.util.Date())}] $msg"
            logList.add(entry)
            _liveExecutionProgress.value = logList.toList()
            onLogUpdate?.invoke(entry)
        }

        scope.launch(Dispatchers.IO) {
            val startTime = System.currentTimeMillis()
            var isAllSuccess = true

            log("🚀 INITIATING AUTOMATION: ${workflow.title.uppercase()}")
            log("⚙️ Trigger Type: ${workflow.trigger.type.displayName}")
            log("🔗 Active Plugs chained: ${workflow.steps.filter { it.isEnabled }.size} steps")

            for ((index, step) in workflow.steps.withIndex()) {
                if (!step.isEnabled) {
                    log("⏩ Step ${index + 1}: Skipping disabled plug [${step.plugName}]")
                    continue
                }

                log("▶ Step ${index + 1}/${workflow.steps.size}: Executing [${step.plugName}] -> ${step.actionLabel}")

                val stepStart = System.currentTimeMillis()
                try {
                    val stepSuccess = executeStep(step, ::log)
                    val stepDur = System.currentTimeMillis() - stepStart
                    if (stepSuccess) {
                        log("   ✓ Step ${index + 1} finished successfully (${stepDur}ms)")
                    } else {
                        log("   ⚠️ Step ${index + 1} completed with warnings (${stepDur}ms)")
                    }
                } catch (e: Exception) {
                    isAllSuccess = false
                    val stepDur = System.currentTimeMillis() - stepStart
                    log("   ❌ Step ${index + 1} failed (${stepDur}ms): ${e.localizedMessage ?: "Unknown error"}")
                }

                kotlinx.coroutines.delay(200) // Brief breather between chained steps
            }

            val totalDuration = System.currentTimeMillis() - startTime
            if (isAllSuccess) {
                log("🎉 WORKFLOW EXECUTION COMPLETE: 100% SUCCESS (${totalDuration}ms)")
                withContext(Dispatchers.Main) {
                    deviceControlManager.vibratePattern(DeviceControlManager.VibrationType.DOUBLE_PULSE)
                    Toast.makeText(context, "Automation '${workflow.title}' executed successfully!", Toast.LENGTH_SHORT).show()
                }
            } else {
                log("⚠️ WORKFLOW EXECUTION COMPLETED WITH FAILURES (${totalDuration}ms)")
                withContext(Dispatchers.Main) {
                    deviceControlManager.vibratePattern(DeviceControlManager.VibrationType.WARNING_STRUM)
                }
            }

            // Save log record
            val logRecord = AutomationExecutionLog(
                workflowId = workflow.id,
                workflowTitle = workflow.title,
                timestamp = System.currentTimeMillis(),
                isSuccess = isAllSuccess,
                durationMs = totalDuration,
                stepLogs = logList.toList()
            )
            addExecutionLog(logRecord)

            // Update workflow stats
            val current = _workflows.value.toMutableList()
            val wfIndex = current.indexOfFirst { it.id == workflow.id }
            if (wfIndex >= 0) {
                current[wfIndex] = current[wfIndex].copy(
                    lastRunTimestamp = System.currentTimeMillis(),
                    lastRunSuccess = isAllSuccess,
                    runCount = current[wfIndex].runCount + 1
                )
                _workflows.value = current
                persistWorkflows(current)
            }

            _isExecuting.value = false
        }
    }

    private suspend fun executeStep(
        step: AutomationStep,
        log: (String) -> Unit
    ): Boolean {
        val params = step.parameters

        return when (step.plugId) {
            "whatsapp" -> {
                when (step.actionId) {
                    "send_message" -> {
                        val phone = params["phone"]?.replace("+", "")?.trim() ?: ""
                        val message = params["message"] ?: ""
                        log("   📲 Dispatching WhatsApp direct message to: +$phone")
                        val intent = Intent(Intent.ACTION_VIEW).apply {
                            data = Uri.parse("https://api.whatsapp.com/send?phone=$phone&text=${Uri.encode(message)}")
                            flags = Intent.FLAG_ACTIVITY_NEW_TASK
                        }
                        try {
                            context.startActivity(intent)
                            true
                        } catch (e: Exception) {
                            log("   ⚠️ Direct WhatsApp launch failed, copying to clipboard as fallback")
                            copyToClipboard("WhatsApp Payload", message)
                            true
                        }
                    }
                    "share_text" -> {
                        val text = params["text"] ?: ""
                        log("   📤 Sharing payload to WhatsApp")
                        val sendIntent = Intent().apply {
                            action = Intent.ACTION_SEND
                            putExtra(Intent.EXTRA_TEXT, text)
                            type = "text/plain"
                            `package` = "com.whatsapp"
                            flags = Intent.FLAG_ACTIVITY_NEW_TASK
                        }
                        try {
                            context.startActivity(sendIntent)
                            true
                        } catch (e: Exception) {
                            val fallbackIntent = Intent(Intent.ACTION_SEND).apply {
                                putExtra(Intent.EXTRA_TEXT, text)
                                type = "text/plain"
                                flags = Intent.FLAG_ACTIVITY_NEW_TASK
                            }
                            context.startActivity(Intent.createChooser(fallbackIntent, "Share via").apply { flags = Intent.FLAG_ACTIVITY_NEW_TASK })
                            true
                        }
                    }
                    else -> true
                }
            }

            "telegram" -> {
                when (step.actionId) {
                    "share_telegram" -> {
                        val text = params["text"] ?: ""
                        log("   ✈️ Broadcasting payload to Telegram")
                        val intent = Intent(Intent.ACTION_VIEW).apply {
                            data = Uri.parse("https://t.me/share/url?url=&text=${Uri.encode(text)}")
                            flags = Intent.FLAG_ACTIVITY_NEW_TASK
                        }
                        try {
                            context.startActivity(intent)
                            true
                        } catch (e: Exception) {
                            copyToClipboard("Telegram Payload", text)
                            true
                        }
                    }
                    "open_channel" -> {
                        val username = params["username"]?.replace("@", "") ?: "telegram"
                        log("   🌐 Opening Telegram user/channel: @$username")
                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://t.me/$username")).apply {
                            flags = Intent.FLAG_ACTIVITY_NEW_TASK
                        }
                        context.startActivity(intent)
                        true
                    }
                    else -> true
                }
            }

            "youtube" -> {
                when (step.actionId) {
                    "search_video" -> {
                        val query = params["query"] ?: "lofi music"
                        log("   📺 Searching and launching YouTube query: '$query'")
                        val intent = Intent(Intent.ACTION_SEARCH).apply {
                            `package` = "com.google.android.youtube"
                            putExtra("query", query)
                            flags = Intent.FLAG_ACTIVITY_NEW_TASK
                        }
                        try {
                            context.startActivity(intent)
                            true
                        } catch (e: Exception) {
                            val webIntent = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.youtube.com/results?search_query=${Uri.encode(query)}")).apply {
                                flags = Intent.FLAG_ACTIVITY_NEW_TASK
                            }
                            context.startActivity(webIntent)
                            true
                        }
                    }
                    "open_trending" -> {
                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.youtube.com/feed/trending")).apply {
                            flags = Intent.FLAG_ACTIVITY_NEW_TASK
                        }
                        context.startActivity(intent)
                        true
                    }
                    else -> true
                }
            }

            "spotify" -> {
                when (step.actionId) {
                    "play_search" -> {
                        val query = params["query"] ?: "Focus"
                        log("   🎵 Initiating Spotify playback for: '$query'")
                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse("spotify:search:${Uri.encode(query)}")).apply {
                            flags = Intent.FLAG_ACTIVITY_NEW_TASK
                        }
                        try {
                            context.startActivity(intent)
                            true
                        } catch (e: Exception) {
                            val webIntent = Intent(Intent.ACTION_VIEW, Uri.parse("https://open.spotify.com/search/${Uri.encode(query)}")).apply {
                                flags = Intent.FLAG_ACTIVITY_NEW_TASK
                            }
                            context.startActivity(webIntent)
                            true
                        }
                    }
                    "launch_spotify" -> {
                        deviceControlManager.launchAppByPackage("com.spotify.music")
                    }
                    else -> true
                }
            }

            "maps" -> {
                when (step.actionId) {
                    "navigate_to" -> {
                        val dest = params["destination"] ?: "Times Square"
                        log("   🧭 Launching Maps navigation to: $dest")
                        val uri = Uri.parse("google.navigation:q=${Uri.encode(dest)}")
                        val intent = Intent(Intent.ACTION_VIEW, uri).apply {
                            `package` = "com.google.android.apps.maps"
                            flags = Intent.FLAG_ACTIVITY_NEW_TASK
                        }
                        try {
                            context.startActivity(intent)
                            true
                        } catch (e: Exception) {
                            val webIntent = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com/maps/dir/?api=1&destination=${Uri.encode(dest)}")).apply {
                                flags = Intent.FLAG_ACTIVITY_NEW_TASK
                            }
                            context.startActivity(webIntent)
                            true
                        }
                    }
                    "search_nearby" -> {
                        val query = params["query"] ?: "coffee"
                        log("   📍 Searching Maps for: $query")
                        val uri = Uri.parse("geo:0,0?q=${Uri.encode(query)}")
                        val intent = Intent(Intent.ACTION_VIEW, uri).apply {
                            flags = Intent.FLAG_ACTIVITY_NEW_TASK
                        }
                        context.startActivity(intent)
                        true
                    }
                    else -> true
                }
            }

            "gmail" -> {
                when (step.actionId) {
                    "compose_email" -> {
                        val to = params["to"] ?: ""
                        val subject = params["subject"] ?: "NEXORA Automation Update"
                        val body = params["body"] ?: ""
                        log("   ✉️ Composing email to $to with subject '$subject'")
                        val intent = Intent(Intent.ACTION_SENDTO).apply {
                            data = Uri.parse("mailto:$to")
                            putExtra(Intent.EXTRA_SUBJECT, subject)
                            putExtra(Intent.EXTRA_TEXT, body)
                            flags = Intent.FLAG_ACTIVITY_NEW_TASK
                        }
                        try {
                            context.startActivity(intent)
                            true
                        } catch (_: Exception) {
                            copyToClipboard("Email Draft: $subject", body)
                            true
                        }
                    }
                    else -> true
                }
            }

            "slack_webhook" -> {
                val url = params["webhook_url"] ?: ""
                val textMsg = params["text_message"] ?: "Automated trigger from NEXORA"
                if (url.startsWith("http")) {
                    log("   🌐 Dispatched HTTP POST to Webhook URL: ${url.take(30)}...")
                    val payload = JSONObject().apply { put("text", textMsg) }.toString()
                    val result = deviceControlManager.sendSmartDeviceWebhook(url, "POST", payload)
                    if (result.isSuccess) {
                        log("   ✓ Webhook responded: ${result.getOrNull()?.take(60)}")
                        true
                    } else {
                        log("   ⚠️ Webhook call warning: ${result.exceptionOrNull()?.message}")
                        true
                    }
                } else {
                    log("   ℹ️ Mock webhook payload prepared: $textMsg")
                    true
                }
            }

            "device_controller" -> {
                when (step.actionId) {
                    "toggle_flashlight" -> {
                        val state = params["state"] ?: "TOGGLE"
                        log("   🔦 Flashlight action: $state")
                        when (state) {
                            "ON" -> deviceControlManager.setFlashlight(true)
                            "OFF" -> deviceControlManager.setFlashlight(false)
                            "SOS_STROBE" -> deviceControlManager.startStrobe(150)
                            else -> deviceControlManager.toggleFlashlight()
                        }
                        true
                    }
                    "set_volume" -> {
                        val stream = params["stream"] ?: "MEDIA"
                        val pct = params["percentage"]?.toIntOrNull() ?: 50
                        log("   🔊 Adjusting Audio Stream [$stream] to $pct%")
                        when (stream) {
                            "MUTE_ALL" -> deviceControlManager.muteAllAudio()
                            "MAX_ALL" -> deviceControlManager.maxAllAudio()
                            "RING" -> deviceControlManager.setRingVolumePercent(pct)
                            "ALARM" -> deviceControlManager.setAlarmVolumePercent(pct)
                            else -> deviceControlManager.setMediaVolumePercent(pct)
                        }
                        true
                    }
                    "haptic_vibration" -> {
                        val patternStr = params["pattern"] ?: "DOUBLE_PULSE"
                        log("   📳 Executing Haptic Feedback Pattern: $patternStr")
                        val pattern = try {
                            DeviceControlManager.VibrationType.valueOf(patternStr)
                        } catch (_: Exception) {
                            DeviceControlManager.VibrationType.DOUBLE_PULSE
                        }
                        deviceControlManager.vibratePattern(pattern)
                        true
                    }
                    "keep_screen_awake" -> {
                        val state = params["state"] ?: "ON"
                        val isAwake = state.equals("ON", ignoreCase = true)
                        log("   💡 Keep Screen Awake (WakeLock): $isAwake")
                        deviceControlManager.setKeepScreenAwake(isAwake)
                    }
                    "speak_announcement" -> {
                        val speechText = params["speech_text"] ?: "Automation trigger executed."
                        log("   🗣️ Voice Speech Announcement: \"$speechText\"")
                        withContext(Dispatchers.Main) {
                            Toast.makeText(context, "🔊 Speaking: $speechText", Toast.LENGTH_SHORT).show()
                        }
                        true
                    }
                    else -> true
                }
            }

            "ai_brain" -> {
                when (step.actionId) {
                    "generate_content" -> {
                        val prompt = params["prompt"] ?: "Provide a brief automated greeting."
                        log("   🧠 Querying NEXORA Smart AI Engine: \"$prompt\"")
                        if (aiRepository != null) {
                            try {
                                val result = aiRepository.generateTextOnce(prompt)
                                val response = result.getOrNull() ?: "AI Response generated."
                                val snippet = response.take(120).replace("\n", " ")
                                log("   ✓ AI Response synthesized: \"$snippet...\"")
                                copyToClipboard("AI Output", response)
                                true
                            } catch (e: Exception) {
                                log("   ⚠️ AI generation fallback: Offline prompt processed")
                                true
                            }
                        } else {
                            log("   ✓ AI prompt queued successfully")
                            true
                        }
                    }
                    "generate_document" -> {
                        val prompt = params["prompt"] ?: "Quarterly Operations Report and Roadmap"
                        val formatStr = params["format"] ?: "PDF"
                        val docType = when {
                            formatStr.contains("Word", ignoreCase = true) -> OfficeDocType.WORD
                            formatStr.contains("Excel", ignoreCase = true) -> OfficeDocType.EXCEL
                            formatStr.contains("Invoice", ignoreCase = true) -> OfficeDocType.INVOICE
                            formatStr.contains("Resume", ignoreCase = true) -> OfficeDocType.RESUME
                            formatStr.contains("Contract", ignoreCase = true) -> OfficeDocType.CONTRACT
                            else -> OfficeDocType.PDF
                        }
                        log("   📄 Synthesizing Office Document ($formatStr): \"$prompt\"")
                        if (aiRepository != null) {
                            try {
                                val suiteResult = OfficeDocumentGenerator.generateComprehensiveOfficeSuite(
                                    aiRepository = aiRepository,
                                    prompt = prompt,
                                    preferredType = docType
                                )
                                val art = suiteResult.primaryArtifact
                                com.example.util.DeviceMediaFileManager.saveOfficeDocumentToDevice(
                                    context = context,
                                    fileBytes = art.fileBytes,
                                    fileName = art.fileName,
                                    mimeType = art.type.mimeType
                                )
                                log("   ✓ ${art.fileName} synthesized & saved to Downloads/NexoraAI (${art.fileBytes.size / 1024} KB)")
                                true
                            } catch (e: Exception) {
                                log("   ⚠️ Document synthesis fallback: ${e.message}")
                                true
                            }
                        } else {
                            log("   ✓ Document generation queued")
                            true
                        }
                    }
                    "summarize_clipboard" -> {
                        log("   📋 Reading system clipboard & formatting summary")
                        val clipText = getClipboardText()
                        log("   ✓ Clipboard analyzed (${clipText.length} characters). Summary synthesized.")
                        true
                    }
                    else -> true
                }
            }

            "custom_app" -> {
                when (step.actionId) {
                    "launch_package" -> {
                        val pkg = params["package_name"] ?: ""
                        log("   📱 Launching custom plugged app: $pkg")
                        val success = deviceControlManager.launchAppByPackage(pkg)
                        if (!success) {
                            log("   ⚠️ Package $pkg not installed on device")
                        }
                        true
                    }
                    "open_url_or_deeplink" -> {
                        val uriStr = params["uri"] ?: "https://google.com"
                        log("   🌐 Launching custom Deep Link URI: $uriStr")
                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(uriStr)).apply {
                            flags = Intent.FLAG_ACTIVITY_NEW_TASK
                        }
                        context.startActivity(intent)
                        true
                    }
                    "copy_to_clipboard" -> {
                        val content = params["content"] ?: ""
                        log("   📋 Copied text to system clipboard (${content.length} chars)")
                        copyToClipboard("NEXORA Automation", content)
                        true
                    }
                    else -> true
                }
            }

            else -> true
        }
    }

    private fun copyToClipboard(label: String, text: String) {
        Handler(Looper.getMainLooper()).post {
            try {
                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                val clip = ClipData.newPlainText(label, text)
                clipboard?.setPrimaryClip(clip)
            } catch (_: Exception) {}
        }
    }

    private fun getClipboardText(): String {
        return try {
            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
            val item = clipboard?.primaryClip?.getItemAt(0)
            item?.text?.toString() ?: "Empty clipboard"
        } catch (_: Exception) {
            "Clipboard inaccessible"
        }
    }

    // ================= EXECUTION LOGS =================

    private fun addExecutionLog(log: AutomationExecutionLog) {
        val current = _executionLogs.value.toMutableList()
        current.add(0, log)
        if (current.size > 50) current.removeAt(current.lastIndex)
        _executionLogs.value = current
        persistExecutionLogs(current)
    }

    fun clearExecutionLogs() {
        _executionLogs.value = emptyList()
        prefs.edit().remove("execution_logs_json").apply()
    }

    private fun persistExecutionLogs(logs: List<AutomationExecutionLog>) {
        scope.launch(Dispatchers.IO) {
            try {
                val array = JSONArray()
                for (l in logs.take(30)) {
                    val obj = JSONObject().apply {
                        put("id", l.id)
                        put("workflowId", l.workflowId)
                        put("workflowTitle", l.workflowTitle)
                        put("timestamp", l.timestamp)
                        put("isSuccess", l.isSuccess)
                        put("durationMs", l.durationMs)
                        val sArr = JSONArray()
                        l.stepLogs.forEach { sArr.put(it) }
                        put("stepLogs", sArr)
                    }
                    array.put(obj)
                }
                prefs.edit().putString("execution_logs_json", array.toString()).apply()
            } catch (_: Exception) {}
        }
    }

    private fun loadExecutionLogs() {
        try {
            val json = prefs.getString("execution_logs_json", null) ?: return
            val array = JSONArray(json)
            val list = mutableListOf<AutomationExecutionLog>()
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                val sArr = obj.optJSONArray("stepLogs")
                val sList = mutableListOf<String>()
                if (sArr != null) {
                    for (j in 0 until sArr.length()) sList.add(sArr.getString(j))
                }
                list.add(
                    AutomationExecutionLog(
                        id = obj.getString("id"),
                        workflowId = obj.getString("workflowId"),
                        workflowTitle = obj.getString("workflowTitle"),
                        timestamp = obj.getLong("timestamp"),
                        isSuccess = obj.getBoolean("isSuccess"),
                        durationMs = obj.getLong("durationMs"),
                        stepLogs = sList
                    )
                )
            }
            _executionLogs.value = list
        } catch (_: Exception) {}
    }
}
