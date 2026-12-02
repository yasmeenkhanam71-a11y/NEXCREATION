package com.example.data.model

data class ActionField(
    val key: String,
    val label: String,
    val hint: String = "",
    val defaultValue: String = "",
    val isRequired: Boolean = false,
    val fieldType: String = "text", // "text", "number", "dropdown", "multiline"
    val options: List<String> = emptyList()
)

data class PlugActionDefinition(
    val id: String,
    val plugId: String,
    val label: String,
    val description: String,
    val fields: List<ActionField> = emptyList()
)

data class AppPlugDefinition(
    val id: String,
    val name: String,
    val description: String,
    val packageName: String,
    val category: String, // "Communication", "Media", "Navigation", "System", "Cloud", "AI"
    val iconKey: String, // "whatsapp", "telegram", "youtube", "spotify", "maps", "gmail", "slack", "camera", "browser", "device", "ai"
    val actions: List<PlugActionDefinition>,
    val isInstalled: Boolean = true,
    val isConnected: Boolean = true
)

enum class TriggerType(val displayName: String, val description: String) {
    MANUAL_TAP("Manual 1-Tap", "Run immediately by tapping the trigger button or shortcut"),
    SCHEDULED_DAILY("Daily Schedule", "Triggers at a specific time every day"),
    BATTERY_LOW("Battery Drops Below Level", "Triggers when battery reaches specified percentage"),
    BATTERY_FULL("Battery Fully Charged", "Triggers when battery reaches 100% and is plugged"),
    APP_LAUNCHED("App Opened", "Triggers when specified plugged app opens"),
    WIFI_CONNECTED("Wi-Fi Connected", "Triggers when phone connects to Wi-Fi"),
    MOTION_SHAKE("Shake Gesture", "Triggers when device is shaken firmly"),
    AI_PROMPT("Autonomous AI Brain", "Triggers when AI agent initiates automated workflow")
}

data class AutomationTrigger(
    val type: TriggerType = TriggerType.MANUAL_TAP,
    val config: Map<String, String> = emptyMap()
)

data class AutomationStep(
    val id: String = java.util.UUID.randomUUID().toString(),
    val plugId: String,
    val plugName: String,
    val actionId: String,
    val actionLabel: String,
    val parameters: Map<String, String> = emptyMap(),
    val isEnabled: Boolean = true
)

data class AutomationWorkflow(
    val id: String = java.util.UUID.randomUUID().toString(),
    val title: String,
    val description: String,
    val category: String = "Productivity",
    val trigger: AutomationTrigger = AutomationTrigger(),
    val steps: List<AutomationStep> = emptyList(),
    val isEnabled: Boolean = true,
    val iconKey: String = "workflow",
    val colorHex: String = "#6366F1",
    val lastRunTimestamp: Long? = null,
    val lastRunSuccess: Boolean? = null,
    val runCount: Int = 0
)

data class AutomationExecutionLog(
    val id: String = java.util.UUID.randomUUID().toString(),
    val workflowId: String,
    val workflowTitle: String,
    val timestamp: Long = System.currentTimeMillis(),
    val isSuccess: Boolean = true,
    val durationMs: Long = 0,
    val stepLogs: List<String> = emptyList()
)
