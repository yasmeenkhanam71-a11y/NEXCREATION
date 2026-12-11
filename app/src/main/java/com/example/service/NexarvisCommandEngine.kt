package com.example.service

import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Build
import android.provider.AlarmClock
import com.example.data.api.NexoraAiClient
import com.example.data.api.NexoraAiContent
import com.example.data.api.NexoraAiGenerationConfig
import com.example.data.api.NexoraAiPart
import com.example.data.api.NexoraAiRequest
import com.example.data.api.NexoraAiThinkingConfig
import com.example.data.api.textOrNull
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Snapshot of live Android hardware & tactical state surfaced in the NEXARVIS HUD.
 */
data class NexarvisTelemetry(
    val batteryLevel: Int = 100,
    val isCharging: Boolean = false,
    val chargingSource: String = "On Battery",
    val batteryTempC: Float = 28.5f,
    val batteryVoltageMv: Int = 4000,
    val batteryHealth: String = "Optimal",
    val ramUsagePercent: Int = 45,
    val availableRamGb: Float = 4.0f,
    val totalRamGb: Float = 8.0f,
    val storageUsagePercent: Int = 50,
    val freeStorageGb: Float = 64.0f,
    val totalStorageGb: Float = 128.0f,
    val mediaVolumePercent: Int = 50,
    val ringVolumePercent: Int = 50,
    val isMuted: Boolean = false,
    val isFlashlightOn: Boolean = false,
    val isStrobeActive: Boolean = false,
    val isKeepScreenAwake: Boolean = false,
    val networkStatus: String = "ONLINE",
    val activeProtocol: MasterDeviceMode = MasterDeviceMode.NORMAL,
    val deviceModel: String = "NEXORA UNIT",
    val androidVersion: String = "Android",
    val workflowCount: Int = 0
)

enum class NexarvisActionCategory {
    DIAGNOSTICS,
    HARDWARE,
    PROTOCOL,
    AUDIO,
    TIME_ALERT,
    NAVIGATION,
    AUTOMATION,
    PLUGIN,
    BACKGROUND,
    COMPUTE,
    AI_BRIEFING
}

/**
 * Parsed tactical intent produced by [NexarvisCommandParser].
 */
sealed class NexarvisIntent {
    data object SystemDiagnostics : NexarvisIntent()
    data object BatteryStatus : NexarvisIntent()
    data object MemoryStatus : NexarvisIntent()
    data object TimeAndDate : NexarvisIntent()
    data object HelpManifest : NexarvisIntent()

    data class SetFlashlight(val enabled: Boolean) : NexarvisIntent()
    data object ToggleFlashlight : NexarvisIntent()
    data class SetStrobe(val enabled: Boolean) : NexarvisIntent()

    data class SetVolumePercent(val percent: Int) : NexarvisIntent()
    data class AdjustVolume(val deltaPercent: Int) : NexarvisIntent()
    data object MuteAudio : NexarvisIntent()
    data object MaxAudio : NexarvisIntent()

    data object OptimizeMemory : NexarvisIntent()
    data class SetWakeLock(val enabled: Boolean) : NexarvisIntent()
    data class ApplyProtocol(val mode: MasterDeviceMode, val callsign: String) : NexarvisIntent()

    data class SetTimer(val durationSeconds: Int, val label: String) : NexarvisIntent()
    data class SetAlarm(val hour24: Int, val minute: Int, val label: String) : NexarvisIntent()

    data class SetBackgroundDaemon(val enabled: Boolean) : NexarvisIntent()
    data object ListPlugins : NexarvisIntent()
    data class TogglePlugin(val query: String, val enabled: Boolean) : NexarvisIntent()
    data class ExecutePlugin(
        val pluginId: String,
        val actionId: String,
        val params: Map<String, String> = emptyMap()
    ) : NexarvisIntent()

    data class OpenSettings(val target: String) : NexarvisIntent()
    data class OpenModule(val route: String, val moduleName: String) : NexarvisIntent()
    data class LaunchInstalledApp(val query: String) : NexarvisIntent()
    data class RunWorkflow(val query: String) : NexarvisIntent()
    data object ListWorkflows : NexarvisIntent()

    data class CalculateExpression(val expression: String) : NexarvisIntent()
    data class AiIntelligenceQuery(val query: String) : NexarvisIntent()
}

data class NexarvisExecutionResult(
    val category: NexarvisActionCategory,
    val badge: String,
    val spokenReply: String,
    val displayReply: String,
    val navigateToRoute: String? = null,
    val startedTimerSeconds: Int? = null,
    val startedTimerLabel: String? = null,
    val isAlert: Boolean = false
)

/**
 * Pure, deterministic natural-language tactical command parser & expression evaluator for NEXARVIS.
 * Separated from Android Context so all parsing and math logic is directly unit-testable on the JVM.
 */
object NexarvisCommandParser {

    private val wakePrefixRegex = Regex(
        pattern = "^(?:hey|ok|okay|yo|hello|hi)?\\s*(?:nexarvis|jarvis|nexora|nexlive|command\\s+cent(?:er|re)|system)[,:;\\-\\s]+",
        option = RegexOption.IGNORE_CASE
    )
    private val politePrefixRegex = Regex(
        pattern = "^(?:please|can you|could you|would you|will you|kindly|i want to|i want you to)\\s+",
        option = RegexOption.IGNORE_CASE
    )

    fun stripWakePhrase(raw: String): String {
        var result = raw.trim()
        repeat(2) {
            result = result.replace(wakePrefixRegex, "").trim()
            result = result.replace(politePrefixRegex, "").trim()
        }
        return result
    }

    fun parse(rawInput: String): NexarvisIntent {
        val cleaned = stripWakePhrase(rawInput)
        if (cleaned.isBlank()) return NexarvisIntent.SystemDiagnostics
        val lower = cleaned.lowercase(Locale.US)

        // 1. Help / Capabilities
        if (lower == "help" || lower.contains("what can you do") || lower.contains("list commands") || lower.contains("command list")) {
            return NexarvisIntent.HelpManifest
        }

        // 2. Tactical Protocols (JARVIS Modes)
        when {
            lower.contains("red alert") || lower.contains("mayday") || lower.contains("emergency sos") || lower.contains("protocol sos") -> {
                return NexarvisIntent.ApplyProtocol(MasterDeviceMode.EMERGENCY_SOS, "RED ALERT SOS")
            }
            lower.contains("overdrive") || lower.contains("turbo mode") || lower.contains("gaming mode") || lower.contains("combat mode") -> {
                return NexarvisIntent.ApplyProtocol(MasterDeviceMode.TURBO_GAMING, "OVERDRIVE")
            }
            lower.contains("stealth") || lower.contains("meeting mode") || lower.contains("silent mode") || lower.contains("focus protocol") -> {
                return NexarvisIntent.ApplyProtocol(MasterDeviceMode.MEETING_FOCUS, "STEALTH")
            }
            lower.contains("lockdown") || lower.contains("night mode") || lower.contains("sleep protocol") || lower.contains("good night") -> {
                return NexarvisIntent.ApplyProtocol(MasterDeviceMode.NIGHT_LOCKDOWN, "LOCKDOWN")
            }
            lower.contains("eco mode") || lower.contains("protocol eco") || lower.contains("battery saver") || lower.contains("conserve power") || lower.contains("low power") -> {
                return NexarvisIntent.ApplyProtocol(MasterDeviceMode.SUPER_BATTERY_SAVER, "ECO POWER")
            }
            lower.contains("stand down") || lower.contains("normal mode") || lower.contains("protocol standby") || lower.contains("cancel alert") || lower.contains("reset protocol") -> {
                return NexarvisIntent.ApplyProtocol(MasterDeviceMode.NORMAL, "STANDBY")
            }
        }

        // 3. Strobe & Flashlight / Torch
        if (lower.contains("strobe") || lower.contains("beacon")) {
            val disable = lower.contains("off") || lower.contains("stop") || lower.contains("disable") || lower.contains("cancel")
            return NexarvisIntent.SetStrobe(!disable)
        }
        if (lower.contains("flashlight") || lower.contains("flash light") || lower.contains("torch") || lower.contains("illumination") ||
            (Regex("\\blights?\\b").containsMatchIn(lower) && (lower.contains("turn") || lower.contains("switch") || lower.contains("on") || lower.contains("off")))
        ) {
            return when {
                lower.contains("off") || lower.contains("disable") || lower.contains("kill") || lower.contains("close") || lower.contains("stop") ->
                    NexarvisIntent.SetFlashlight(false)
                lower.contains("on") || lower.contains("enable") || lower.contains("activate") || lower.contains("engage") || lower.contains("start") ->
                    NexarvisIntent.SetFlashlight(true)
                else -> NexarvisIntent.ToggleFlashlight
            }
        }

        // 4. Audio & Volume
        if (lower.contains("unmute")) {
            return NexarvisIntent.SetVolumePercent(70)
        }
        if (lower.contains("mute") || lower.contains("silence audio") || lower == "quiet" || lower == "silence") {
            return NexarvisIntent.MuteAudio
        }
        if (lower.contains("max volume") || lower.contains("full volume") || lower.contains("volume max") || lower.contains("maximum volume")) {
            return NexarvisIntent.MaxAudio
        }
        val volumePercentMatch = Regex("(?:volume|audio|sound).*?(\\d{1,3})\\s*%?").find(lower)
            ?: Regex("(\\d{1,3})\\s*%\\s*(?:volume|audio|sound)").find(lower)
        if (volumePercentMatch != null) {
            val pct = volumePercentMatch.groupValues[1].toIntOrNull()?.coerceIn(0, 100) ?: 50
            return NexarvisIntent.SetVolumePercent(pct)
        }
        if (lower.contains("volume up") || lower.contains("louder") ||
            lower.contains("increase volume") || lower.contains("increase the volume") ||
            lower.contains("raise volume") || lower.contains("raise the volume") ||
            lower.contains("turn up volume") || lower.contains("turn up the volume") ||
            lower.contains("turn volume up") || lower.contains("turn the volume up")
        ) {
            return NexarvisIntent.AdjustVolume(+20)
        }
        if (lower.contains("volume down") || lower.contains("quieter") ||
            lower.contains("decrease volume") || lower.contains("decrease the volume") ||
            lower.contains("lower volume") || lower.contains("lower the volume") ||
            lower.contains("turn down volume") || lower.contains("turn down the volume") ||
            lower.contains("turn volume down") || lower.contains("turn the volume down")
        ) {
            return NexarvisIntent.AdjustVolume(-20)
        }

        // 5. RAM / Cache Optimization & Screen WakeLock
        if (lower.contains("optimize ram") || lower.contains("boost ram") || lower.contains("boost memory") ||
            lower.contains("clean memory") || lower.contains("clear cache") || lower.contains("memory sweep") ||
            lower.contains("purge cache") || lower.contains("free up ram")
        ) {
            return NexarvisIntent.OptimizeMemory
        }
        if (lower.contains("keep screen awake") || lower.contains("stay awake") || lower.contains("wakelock on") || lower.contains("prevent sleep")) {
            return NexarvisIntent.SetWakeLock(true)
        }
        if (lower.contains("allow sleep") || lower.contains("wakelock off") || lower.contains("screen sleep") || lower.contains("disable awake")) {
            return NexarvisIntent.SetWakeLock(false)
        }

        // 6. Timer & Alarm
        parseTimerIntent(cleaned)?.let { return it }
        parseAlarmIntent(cleaned)?.let { return it }

        // 7. System Diagnostics / Telemetry / Time
        if (lower.contains("status report") || lower.contains("diagnostic") || lower.contains("system check") ||
            lower.contains("system status") || lower.contains("telemetry") || lower.contains("sitrep") ||
            lower.contains("how are systems") || lower == "status" || lower.contains("device status")
        ) {
            return NexarvisIntent.SystemDiagnostics
        }
        if (lower.contains("battery") && !lower.contains("setting")) {
            return NexarvisIntent.BatteryStatus
        }
        if ((lower.contains("memory") || Regex("\\bram\\b").containsMatchIn(lower) || lower.contains("storage")) &&
            !lower.contains("optimize") && !lower.contains("explain") && !lower.contains("what is")
        ) {
            return NexarvisIntent.MemoryStatus
        }
        if (lower.contains("what time") || lower.contains("what's the time") || lower.contains("whats the time") ||
            lower.contains("tell me the time") || lower.contains("current time") || lower.contains("time now") ||
            lower.contains("mission clock") || lower.contains("what date") || lower.contains("what's the date") ||
            lower.contains("today's date") || lower.contains("todays date") || lower.contains("what day is") ||
            lower == "time" || lower == "date"
        ) {
            return NexarvisIntent.TimeAndDate
        }

        // 8. Background Service Daemon & Plugin Management
        if (lower.contains("background mode") || lower.contains("background service") || lower.contains("background daemon") || lower.contains("run in background")) {
            val disable = lower.contains("stop") || lower.contains("disable") || lower.contains("off") || lower.contains("kill")
            return NexarvisIntent.SetBackgroundDaemon(!disable)
        }
        if (lower.contains("list plugin") || lower.contains("show plugin") || lower.contains("installed plugin")) {
            return NexarvisIntent.ListPlugins
        }
        val togglePluginMatch = Regex("^(enable|disable|activate|deactivate)\\s+plugin\\s+(.+)$").find(lower)
        if (togglePluginMatch != null) {
            val enable = togglePluginMatch.groupValues[1] == "enable" || togglePluginMatch.groupValues[1] == "activate"
            val target = togglePluginMatch.groupValues[2].trim()
            if (target.isNotBlank()) return NexarvisIntent.TogglePlugin(target, enable)
        }

        // 8B. Deep App & Phone Plugin Intents (WhatsApp, Call, SMS, Telegram, Maps, YouTube, Spotify, Email, Calendar, Web)
        parseAppPluginIntent(cleaned, lower)?.let { return it }

        // 9. Android System Settings
        if (lower.contains("wifi") || lower.contains("wi-fi")) return NexarvisIntent.OpenSettings("wifi")
        if (lower.contains("bluetooth")) return NexarvisIntent.OpenSettings("bluetooth")
        if (lower.contains("display setting") || lower.contains("brightness")) return NexarvisIntent.OpenSettings("display")
        if (lower.contains("sound setting")) return NexarvisIntent.OpenSettings("sound")
        if (lower.contains("battery setting")) return NexarvisIntent.OpenSettings("battery")
        if (lower.contains("notification setting")) return NexarvisIntent.OpenSettings("notifications")

        // 10. Automation Workflows
        if (lower.contains("list workflow") || lower.contains("show workflow") || lower.contains("available workflow")) {
            return NexarvisIntent.ListWorkflows
        }
        val runWorkflowMatch = Regex("(?:run|execute|trigger|start)\\s+(?:automation\\s+|workflow\\s+)(.+)").find(lower)
        if (runWorkflowMatch != null) {
            val target = runWorkflowMatch.groupValues[1].trim()
            if (target.isNotBlank()) return NexarvisIntent.RunWorkflow(target)
        }

        // 11. NEXORA Internal Modules (Open / Launch / Switch To)
        parseModuleNavigation(lower)?.let { return it }

        // 12. External Android App Launch (routed through Plugin Registry)
        val launchAppMatch = Regex("^(?:launch|open|start)\\s+(?:app\\s+)?([a-z0-9][a-z0-9 ._-]{1,36})$").find(lower)
        if (launchAppMatch != null) {
            val appQuery = launchAppMatch.groupValues[1].trim()
            if (appQuery.isNotBlank()) {
                return NexarvisIntent.LaunchInstalledApp(appQuery)
            }
        }

        // 13. Quick Math / Scientific Calculation
        parseCalculation(cleaned)?.let { return it }

        // 14. General AI Intelligence Briefing (JARVIS Persona)
        return NexarvisIntent.AiIntelligenceQuery(cleaned)
    }

    private fun parseAppPluginIntent(original: String, lower: String): NexarvisIntent.ExecutePlugin? {
        // WhatsApp: "whatsapp +15551234567 Hello", "send whatsapp message hello", "open whatsapp"
        if (lower.contains("whatsapp")) {
            if (lower == "whatsapp" || lower == "open whatsapp" || lower == "launch whatsapp") {
                return NexarvisIntent.ExecutePlugin("whatsapp", "launch")
            }
            val phoneMatch = Regex("(\\+?\\d[\\d\\s-]{6,16})").find(original)
            val phone = phoneMatch?.value?.replace(Regex("[\\s-]"), "").orEmpty()
            val afterKeyword = original
                .replace(Regex("(?i)^(?:send\\s+)?(?:a\\s+)?whatsapp(?:\\s+message)?(?:\\s+to)?\\s*"), "")
                .replace(phoneMatch?.value.orEmpty(), "")
                .trim()
                .replace(Regex("(?i)^(?:saying|message|text|:|-)?\\s*"), "")
                .trim()
            return NexarvisIntent.ExecutePlugin(
                pluginId = "whatsapp",
                actionId = "send_message",
                params = mapOf("phone" to phone, "message" to afterKeyword.ifBlank { "Hello from NEXARVIS" })
            )
        }

        // Phone Dialer: "call +15551234567", "dial 9876543210"
        val callMatch = Regex("^(?:call|dial|ring|phone)\\s+(\\+?\\d[\\d\\s\\-()]{2,18})$", RegexOption.IGNORE_CASE).find(original)
        if (callMatch != null) {
            return NexarvisIntent.ExecutePlugin(
                pluginId = "phone_dialer",
                actionId = "dial_number",
                params = mapOf("phone" to callMatch.groupValues[1].trim())
            )
        }

        // SMS / Text: "sms +15551234567 On my way", "text +15551234567 Hello"
        if (lower.startsWith("sms ") || lower.startsWith("text ") || lower.startsWith("send sms ") || lower.startsWith("send text ")) {
            val phoneMatch = Regex("(\\+?\\d[\\d\\s-]{4,16})").find(original)
            val phone = phoneMatch?.value?.replace(Regex("[\\s-]"), "").orEmpty()
            val msg = original
                .replace(Regex("(?i)^(?:send\\s+)?(?:sms|text)(?:\\s+to)?\\s*"), "")
                .replace(phoneMatch?.value.orEmpty(), "")
                .trim()
                .replace(Regex("(?i)^(?:saying|message|:|-)?\\s*"), "")
                .trim()
            return NexarvisIntent.ExecutePlugin(
                pluginId = "sms_messages",
                actionId = "send_sms",
                params = mapOf("phone" to phone, "message" to msg)
            )
        }

        // Telegram: "telegram @handle", "telegram message hello"
        if (lower.startsWith("telegram") || lower.startsWith("send telegram")) {
            val handleMatch = Regex("@([A-Za-z0-9_]{3,32})").find(original)
            if (handleMatch != null) {
                return NexarvisIntent.ExecutePlugin(
                    pluginId = "telegram",
                    actionId = "open_handle",
                    params = mapOf("username" to handleMatch.groupValues[1])
                )
            }
            val msg = original.replace(Regex("(?i)^(?:send\\s+)?telegram(?:\\s+message)?\\s*"), "").trim()
            return if (msg.isNotBlank()) {
                NexarvisIntent.ExecutePlugin("telegram", "share_text", mapOf("message" to msg))
            } else {
                NexarvisIntent.ExecutePlugin("telegram", "launch")
            }
        }

        // YouTube search & play
        val ytMatch = Regex("^(?:youtube|play on youtube|search youtube(?: for)?)\\s+(.+)$", RegexOption.IGNORE_CASE).find(original)
        if (ytMatch != null) {
            return NexarvisIntent.ExecutePlugin(
                pluginId = "youtube",
                actionId = "search_video",
                params = mapOf("query" to ytMatch.groupValues[1].trim())
            )
        }

        // Spotify play / search
        val spotifyMatch = Regex("^(?:spotify|play on spotify|search spotify(?: for)?)\\s+(.+)$", RegexOption.IGNORE_CASE).find(original)
        if (spotifyMatch != null) {
            return NexarvisIntent.ExecutePlugin(
                pluginId = "spotify",
                actionId = "play_music",
                params = mapOf("query" to spotifyMatch.groupValues[1].trim())
            )
        }

        // Google Maps navigation & nearby search
        val navMatch = Regex("^(?:navigate to|directions to|route to|take me to)\\s+(.+)$", RegexOption.IGNORE_CASE).find(original)
        if (navMatch != null) {
            return NexarvisIntent.ExecutePlugin(
                pluginId = "google_maps",
                actionId = "navigate",
                params = mapOf("destination" to navMatch.groupValues[1].trim())
            )
        }
        val mapsNearbyMatch = Regex("^(?:maps|find nearby|search maps(?: for)?)\\s+(.+)$", RegexOption.IGNORE_CASE).find(original)
        if (mapsNearbyMatch != null) {
            return NexarvisIntent.ExecutePlugin(
                pluginId = "google_maps",
                actionId = "search_nearby",
                params = mapOf("query" to mapsNearbyMatch.groupValues[1].trim())
            )
        }

        // Gmail / Email compose
        if (lower.startsWith("email ") || lower.startsWith("send email ") || lower.startsWith("gmail ")) {
            val emailMatch = Regex("[A-Za-z0-9._%+\\-]+@[A-Za-z0-9.\\-]+\\.[A-Za-z]{2,}").find(original)
            val to = emailMatch?.value.orEmpty()
            val rest = original
                .replace(Regex("(?i)^(?:send\\s+)?(?:email|gmail)(?:\\s+to)?\\s*"), "")
                .replace(to, "")
                .trim()
                .replace(Regex("(?i)^(?:about|subject|:|-)?\\s*"), "")
                .trim()
            return NexarvisIntent.ExecutePlugin(
                pluginId = "gmail",
                actionId = "compose_email",
                params = mapOf("to" to to, "subject" to rest.ifBlank { "NEXARVIS Dispatch" }, "body" to rest)
            )
        }

        // Calendar Event
        val calMatch = Regex("^(?:add calendar event|create event|schedule meeting|schedule event)\\s+(.+)$", RegexOption.IGNORE_CASE).find(original)
        if (calMatch != null) {
            return NexarvisIntent.ExecutePlugin(
                pluginId = "calendar",
                actionId = "create_event",
                params = mapOf("title" to calMatch.groupValues[1].trim())
            )
        }

        // Web Browser / Search
        val webMatch = Regex("^(?:search web(?: for)?|google|browse|open url|open website)\\s+(.+)$", RegexOption.IGNORE_CASE).find(original)
        if (webMatch != null) {
            return NexarvisIntent.ExecutePlugin(
                pluginId = "web_browser",
                actionId = "open_web",
                params = mapOf("query" to webMatch.groupValues[1].trim())
            )
        }
        if (lower.startsWith("open https://") || lower.startsWith("open http://")) {
            return NexarvisIntent.ExecutePlugin(
                pluginId = "web_browser",
                actionId = "open_web",
                params = mapOf("query" to original.removePrefix("open ").removePrefix("OPEN ").trim())
            )
        }

        // Contacts & System Camera
        if (lower == "open contacts" || lower == "contacts") {
            return NexarvisIntent.ExecutePlugin("contacts", "open_contacts")
        }
        if (lower == "open system camera" || lower == "take a photo" || lower == "launch camera") {
            return NexarvisIntent.ExecutePlugin("system_camera", "launch_camera")
        }

        return null
    }

    private fun parseTimerIntent(text: String): NexarvisIntent.SetTimer? {
        val lower = text.lowercase(Locale.US)
        if (!lower.contains("timer") && !lower.contains("countdown") && !lower.contains("remind me in")) return null

        val match = Regex("(\\d+)\\s*(hour|hours|hr|hrs|minute|minutes|min|mins|second|seconds|sec|secs)").find(lower)
            ?: return null
        val amount = match.groupValues[1].toIntOrNull() ?: return null
        if (amount <= 0) return null

        val unit = match.groupValues[2]
        val seconds = when {
            unit.startsWith("h") -> amount * 3600
            unit.startsWith("m") -> amount * 60
            else -> amount
        }.coerceAtMost(24 * 3600)

        val label = "NEXARVIS Countdown ($amount $unit)"
        return NexarvisIntent.SetTimer(durationSeconds = seconds, label = label)
    }

    private fun parseAlarmIntent(text: String): NexarvisIntent.SetAlarm? {
        val lower = text.lowercase(Locale.US)
        if (!lower.contains("alarm") && !lower.contains("wake me")) return null

        val match = Regex("(\\d{1,2})(?::(\\d{2}))?\\s*(am|pm)?").find(lower) ?: return null
        var hour = match.groupValues[1].toIntOrNull() ?: return null
        val minute = match.groupValues[2].toIntOrNull() ?: 0
        val meridiem = match.groupValues[3]

        if (meridiem == "pm" && hour in 1..11) hour += 12
        if (meridiem == "am" && hour == 12) hour = 0
        if (hour !in 0..23 || minute !in 0..59) return null

        return NexarvisIntent.SetAlarm(hour24 = hour, minute = minute, label = "NEXARVIS Alert")
    }

    private fun parseModuleNavigation(lower: String): NexarvisIntent.OpenModule? {
        val hasNavVerb = lower.startsWith("open ") || lower.startsWith("go to ") ||
            lower.startsWith("switch to ") || lower.startsWith("launch ") ||
            lower.startsWith("show ") || lower.startsWith("enter ") ||
            lower.startsWith("start ") || lower.startsWith("take me to ")
        if (!hasNavVerb) return null

        val moduleMap = listOf(
            listOf("nexlive", "live voice", "voice conversation", "voice mode") to ("voice_conversation" to "NexLive Voice"),
            listOf("code academy", "coding academy", "code studio", "ide") to ("code_academy" to "Code Academy"),
            listOf("flashcard", "study deck") to ("flashcards" to "Flashcards Studio"),
            listOf("camera", "vision", "ocr", "scan text") to ("camera_vision" to "Camera & Vision OCR"),
            listOf("prism", "crypto", "wallet", "market") to ("nexora_prism" to "NEXORA Prism"),
            listOf("tools", "quick tool", "converter") to ("nexora_tools" to "NEXORA Tools"),
            listOf("solution") to ("nexora_solutions" to "NEXORA Solutions"),
            listOf("labs", "research") to ("nexora_labs" to "NEXORA Labs"),
            listOf("academy", "textbook", "science") to ("nexora_academy" to "NEXORA Academy"),
            listOf("device control", "hardware") to ("device_control" to "Device Controller"),
            listOf("automation", "workflow") to ("automation_studio" to "Automation Studio"),
            listOf("python") to ("python_system" to "Python System"),
            listOf("prompt generator", "prompt studio", "create prompt") to ("prompt_generator" to "Prompt Generator"),
            listOf("app builder", "website builder", "web builder") to ("app_web_studio" to "App & Website Builder"),
            listOf("studio", "create center") to ("create_center" to "NEXORA Studio"),
            listOf("study hub", "study mode") to ("study_mode" to "Study Hub"),
            listOf("voice tutor") to ("voice_tutor" to "Voice Tutor"),
            listOf("transcribe", "audio") to ("audio_transcribe" to "Audio Transcribe"),
            listOf("date planner", "planner") to ("date_planner" to "Date Planner"),
            listOf("agent") to ("agent_mode" to "AI Agents"),
            listOf("file analysis", "files") to ("file_analysis" to "File Analysis"),
            listOf("ai chat", "chat") to ("chat" to "AI Chat"),
            listOf("dashboard", "home") to ("dashboard" to "Home Dashboard"),
            listOf("profile", "account") to ("profile" to "Profile & Settings")
        )

        for ((keywords, target) in moduleMap) {
            if (keywords.any { lower.contains(it) }) {
                return NexarvisIntent.OpenModule(route = target.first, moduleName = target.second)
            }
        }
        return null
    }

    private fun parseCalculation(text: String): NexarvisIntent.CalculateExpression? {
        val cleaned = text.trim()
        val prefixRemoved = cleaned
            .replace(Regex("^(?:calculate|compute|evaluate|solve|what is|what's)\\s+", RegexOption.IGNORE_CASE), "")
            .replace("×", "*")
            .replace("÷", "/")
            .replace("?", "")
            .trim()

        val mathRegex = Regex("^[0-9.\\s+\\-*/^()a-zA-Z]+$")
        val hasOperatorOrFunc = prefixRemoved.any { it in listOf('+', '-', '*', '/', '^') } ||
            prefixRemoved.lowercase(Locale.US).let {
                it.contains("sqrt(") || it.contains("sin(") || it.contains("cos(")
            }
        val hasDigit = prefixRemoved.any { it.isDigit() }
        if (hasDigit && hasOperatorOrFunc && mathRegex.matches(prefixRemoved)) {
            val evaluated = evaluateMathExpression(prefixRemoved)
            if (evaluated != null) {
                return NexarvisIntent.CalculateExpression(prefixRemoved)
            }
        }
        return null
    }

    /**
     * Safe recursive-descent math expression evaluator supporting +, -, *, /, ^, parentheses, sqrt, sin, cos.
     */
    fun evaluateMathExpression(rawExpression: String): Double? {
        val expr = rawExpression.replace(" ", "").lowercase(Locale.US)
        if (expr.isEmpty()) return null
        return try {
            val parser = MathExprParser(expr)
            val result = parser.parseExpression()
            if (parser.isAtEnd() && result.isFinite()) result else null
        } catch (_: Exception) {
            null
        }
    }

    private class MathExprParser(private val s: String) {
        private var pos = 0

        fun isAtEnd(): Boolean = pos >= s.length

        fun parseExpression(): Double {
            var x = parseTerm()
            while (pos < s.length) {
                when (s[pos]) {
                    '+' -> { pos++; x += parseTerm() }
                    '-' -> { pos++; x -= parseTerm() }
                    else -> break
                }
            }
            return x
        }

        private fun parseTerm(): Double {
            var x = parsePower()
            while (pos < s.length) {
                when (s[pos]) {
                    '*' -> { pos++; x *= parsePower() }
                    '/' -> {
                        pos++
                        val denom = parsePower()
                        if (abs(denom) < 1e-12) throw ArithmeticException("Division by zero")
                        x /= denom
                    }
                    else -> break
                }
            }
            return x
        }

        private fun parsePower(): Double {
            var x = parseUnary()
            if (pos < s.length && s[pos] == '^') {
                pos++
                x = x.pow(parsePower())
            }
            return x
        }

        private fun parseUnary(): Double {
            if (pos < s.length) {
                if (s[pos] == '+') { pos++; return parseUnary() }
                if (s[pos] == '-') { pos++; return -parseUnary() }
            }
            return parsePrimary()
        }

        private fun parsePrimary(): Double {
            if (pos < s.length && s[pos] == '(') {
                pos++
                val x = parseExpression()
                if (pos >= s.length || s[pos] != ')') throw IllegalArgumentException("Unmatched parenthesis")
                pos++
                return x
            }
            if (pos < s.length && s[pos].isLetter()) {
                val start = pos
                while (pos < s.length && s[pos].isLetter()) pos++
                val fn = s.substring(start, pos)
                if (pos >= s.length || s[pos] != '(') throw IllegalArgumentException("Unknown token $fn")
                pos++
                val arg = parseExpression()
                if (pos >= s.length || s[pos] != ')') throw IllegalArgumentException("Expected )")
                pos++
                return when (fn) {
                    "sqrt" -> sqrt(arg)
                    "sin" -> sin(Math.toRadians(arg))
                    "cos" -> cos(Math.toRadians(arg))
                    else -> throw IllegalArgumentException("Unsupported function $fn")
                }
            }
            val start = pos
            while (pos < s.length && (s[pos].isDigit() || s[pos] == '.')) pos++
            if (start == pos) throw IllegalArgumentException("Expected number")
            return s.substring(start, pos).toDouble()
        }
    }
}

/**
 * Executes real Android hardware, telemetry, alarm/timer, workflow, app-launch, and AI commands
 * for the NEXARVIS Tactical Command Centre.
 */
class NexarvisCommandEngine(
    private val context: Context,
    private val deviceControlManager: DeviceControlManager,
    private val automationEngine: AutomationWorkStudioEngine,
    private val pluginRegistry: NexarvisPluginRegistry = NexarvisPluginRegistry(context, deviceControlManager)
) {

    fun collectLiveTelemetry(): NexarvisTelemetry {
        deviceControlManager.refreshAllTelemetry()
        val bat = deviceControlManager.batteryStatus.value
        val mem = deviceControlManager.memoryStatus.value
        val vol = deviceControlManager.volumeStatus.value

        val mediaPct = if (vol.maxMediaVolume > 0) {
            ((vol.mediaVolume * 100f) / vol.maxMediaVolume).toInt().coerceIn(0, 100)
        } else 0
        val ringPct = if (vol.maxRingVolume > 0) {
            ((vol.ringVolume * 100f) / vol.maxRingVolume).toInt().coerceIn(0, 100)
        } else 0

        val modelLabel = buildString {
            val man = Build.MANUFACTURER?.trim().orEmpty()
            val mod = Build.MODEL?.trim().orEmpty()
            if (mod.startsWith(man, ignoreCase = true)) {
                append(mod)
            } else {
                append("$man $mod".trim())
            }
        }.ifBlank { "NEXORA UNIT" }.uppercase(Locale.US)

        return NexarvisTelemetry(
            batteryLevel = bat.level,
            isCharging = bat.isCharging,
            chargingSource = bat.chargingSource,
            batteryTempC = bat.temperatureCelsius,
            batteryVoltageMv = bat.voltageMv,
            batteryHealth = bat.health,
            ramUsagePercent = mem.ramUsagePercent,
            availableRamGb = mem.availableRamGb,
            totalRamGb = mem.totalRamGb,
            storageUsagePercent = mem.storageUsagePercent,
            freeStorageGb = mem.freeStorageGb,
            totalStorageGb = mem.totalStorageGb,
            mediaVolumePercent = mediaPct,
            ringVolumePercent = ringPct,
            isMuted = vol.isMuted,
            isFlashlightOn = deviceControlManager.isFlashlightOn.value,
            isStrobeActive = deviceControlManager.isStrobeActive.value,
            isKeepScreenAwake = deviceControlManager.isKeepScreenAwake.value,
            networkStatus = readNetworkStatus(),
            activeProtocol = deviceControlManager.currentMode.value,
            deviceModel = modelLabel,
            androidVersion = "Android ${Build.VERSION.RELEASE ?: "OS"}",
            workflowCount = automationEngine.workflows.value.size
        )
    }

    private fun readNetworkStatus(): String {
        return try {
            val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
                ?: return "UNKNOWN"
            val network = cm.activeNetwork ?: return "OFFLINE"
            val caps = cm.getNetworkCapabilities(network) ?: return "OFFLINE"
            when {
                caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> "WI-FI LINK"
                caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> "CELLULAR"
                caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> "ETHERNET"
                else -> "ONLINE"
            }
        } catch (_: Exception) {
            "ONLINE"
        }
    }

    suspend fun executeCommand(
        rawCommand: String,
        operatorName: String?
    ): NexarvisExecutionResult {
        val address = operatorName?.trim()?.substringBefore(" ")?.takeIf { it.isNotBlank() } ?: "Sir"
        val intent = NexarvisCommandParser.parse(rawCommand)

        return when (intent) {
            is NexarvisIntent.SystemDiagnostics -> {
                val t = collectLiveTelemetry()
                deviceControlManager.vibratePattern(DeviceControlManager.VibrationType.LIGHT_TICK)
                val reply = buildString {
                    append("All primary subsystems checked, $address. ")
                    append("Power reserves at ${t.batteryLevel}% (${t.chargingSource}, ${String.format(Locale.US, "%.1f", t.batteryTempC)}°C). ")
                    append("Memory utilization at ${t.ramUsagePercent}% with ${String.format(Locale.US, "%.1f", t.availableRamGb)} GB free RAM, ")
                    append("storage ${String.format(Locale.US, "%.1f", t.freeStorageGb)} GB free. ")
                    append("Comms uplink: ${t.networkStatus}. Active protocol: ${protocolCallsign(t.activeProtocol)}.")
                }
                NexarvisExecutionResult(
                    category = NexarvisActionCategory.DIAGNOSTICS,
                    badge = "DIAGNOSTICS OK",
                    spokenReply = reply,
                    displayReply = reply
                )
            }

            is NexarvisIntent.BatteryStatus -> {
                val t = collectLiveTelemetry()
                val reply = "Power core is at ${t.batteryLevel}%, $address — ${t.chargingSource}, thermal reading ${String.format(Locale.US, "%.1f", t.batteryTempC)}°C, voltage ${t.batteryVoltageMv} mV, cell health ${t.batteryHealth}."
                NexarvisExecutionResult(
                    category = NexarvisActionCategory.DIAGNOSTICS,
                    badge = "POWER TELEMETRY",
                    spokenReply = reply,
                    displayReply = reply
                )
            }

            is NexarvisIntent.MemoryStatus -> {
                val t = collectLiveTelemetry()
                val reply = "Memory diagnostics, $address: RAM load is ${t.ramUsagePercent}% (${String.format(Locale.US, "%.2f", t.availableRamGb)} GB available of ${String.format(Locale.US, "%.1f", t.totalRamGb)} GB). Internal storage has ${String.format(Locale.US, "%.1f", t.freeStorageGb)} GB free (${100 - t.storageUsagePercent}% open)."
                NexarvisExecutionResult(
                    category = NexarvisActionCategory.DIAGNOSTICS,
                    badge = "MEMORY REPORT",
                    spokenReply = reply,
                    displayReply = reply
                )
            }

            is NexarvisIntent.TimeAndDate -> {
                val now = Date()
                val timeStr = SimpleDateFormat("h:mm a", Locale.getDefault()).format(now)
                val dateStr = SimpleDateFormat("EEEE, MMMM d, yyyy", Locale.getDefault()).format(now)
                val reply = "Local mission time is $timeStr on $dateStr, $address."
                NexarvisExecutionResult(
                    category = NexarvisActionCategory.TIME_ALERT,
                    badge = "CHRONOMETER",
                    spokenReply = reply,
                    displayReply = reply
                )
            }

            is NexarvisIntent.HelpManifest -> {
                val reply = """
                    NEXARVIS Tactical Capabilities online, $address:
                    • Telemetry: "Status report", "Battery status", "Memory report", "Mission time"
                    • Hardware: "Flashlight on/off", "Strobe on/off", "Optimize RAM", "Keep screen awake"
                    • Audio: "Set volume 75%", "Volume up/down", "Mute audio", "Max volume"
                    • Protocols: "Protocol Overdrive", "Protocol Stealth", "Protocol Eco", "Protocol Lockdown", "Red Alert", "Stand down"
                    • Alerts: "Set timer for 5 minutes", "Set alarm for 7:30 AM"
                    • Routing & Apps: "Open Flashcards", "Open Camera Vision", "Open Prism", "Launch YouTube", "Open Wi-Fi"
                    • Automations & Math: "List workflows", "Run workflow <name>", "Calculate 245 * 18"
                    • Intelligence: Ask any technical, coding, strategy, or study question.
                """.trimIndent()
                NexarvisExecutionResult(
                    category = NexarvisActionCategory.DIAGNOSTICS,
                    badge = "COMMAND MANIFEST",
                    spokenReply = "Command manifest loaded, $address. I control device telemetry, illumination, acoustics, tactical protocols, timers, workflows, app routing, calculations, and AI intelligence briefings.",
                    displayReply = reply
                )
            }

            is NexarvisIntent.SetFlashlight -> {
                val ok = deviceControlManager.setFlashlight(intent.enabled)
                deviceControlManager.vibratePattern(DeviceControlManager.VibrationType.LIGHT_TICK)
                val reply = if (ok) {
                    if (intent.enabled) "Illumination engaged, $address. Tactical torch is active."
                    else "Illumination disengaged, $address. Torch powered down."
                } else {
                    "Torch hardware is unavailable on this unit, $address."
                }
                NexarvisExecutionResult(
                    category = NexarvisActionCategory.HARDWARE,
                    badge = if (intent.enabled) "TORCH ACTIVE" else "TORCH OFF",
                    spokenReply = reply,
                    displayReply = reply
                )
            }

            is NexarvisIntent.ToggleFlashlight -> {
                val next = !deviceControlManager.isFlashlightOn.value
                val ok = deviceControlManager.setFlashlight(next)
                deviceControlManager.vibratePattern(DeviceControlManager.VibrationType.LIGHT_TICK)
                val reply = if (ok) {
                    if (next) "Torch engaged, $address." else "Torch disengaged, $address."
                } else {
                    "Unable to access camera torch on this device, $address."
                }
                NexarvisExecutionResult(
                    category = NexarvisActionCategory.HARDWARE,
                    badge = if (next) "TORCH ACTIVE" else "TORCH OFF",
                    spokenReply = reply,
                    displayReply = reply
                )
            }

            is NexarvisIntent.SetStrobe -> {
                if (intent.enabled) {
                    deviceControlManager.startStrobe(140)
                } else {
                    deviceControlManager.stopStrobe()
                }
                deviceControlManager.vibratePattern(DeviceControlManager.VibrationType.DOUBLE_PULSE)
                val reply = if (intent.enabled) {
                    "Optical beacon strobe initiated, $address."
                } else {
                    "Optical strobe terminated, $address."
                }
                NexarvisExecutionResult(
                    category = NexarvisActionCategory.HARDWARE,
                    badge = if (intent.enabled) "STROBE ACTIVE" else "STROBE OFF",
                    spokenReply = reply,
                    displayReply = reply,
                    isAlert = intent.enabled
                )
            }

            is NexarvisIntent.SetVolumePercent -> {
                deviceControlManager.setMediaVolumePercent(intent.percent)
                deviceControlManager.vibratePattern(DeviceControlManager.VibrationType.LIGHT_TICK)
                val reply = "Acoustic output calibrated to ${intent.percent}%, $address."
                NexarvisExecutionResult(
                    category = NexarvisActionCategory.AUDIO,
                    badge = "AUDIO ${intent.percent}%",
                    spokenReply = reply,
                    displayReply = reply
                )
            }

            is NexarvisIntent.AdjustVolume -> {
                val t = collectLiveTelemetry()
                val target = (t.mediaVolumePercent + intent.deltaPercent).coerceIn(0, 100)
                deviceControlManager.setMediaVolumePercent(target)
                val reply = "Media volume adjusted to $target%, $address."
                NexarvisExecutionResult(
                    category = NexarvisActionCategory.AUDIO,
                    badge = "AUDIO $target%",
                    spokenReply = reply,
                    displayReply = reply
                )
            }

            is NexarvisIntent.MuteAudio -> {
                deviceControlManager.muteAllAudio()
                val reply = "All acoustic channels muted, $address. Silent running engaged."
                NexarvisExecutionResult(
                    category = NexarvisActionCategory.AUDIO,
                    badge = "AUDIO MUTED",
                    spokenReply = reply,
                    displayReply = reply
                )
            }

            is NexarvisIntent.MaxAudio -> {
                deviceControlManager.maxAllAudio()
                val reply = "Acoustic output raised to maximum gain, $address."
                NexarvisExecutionResult(
                    category = NexarvisActionCategory.AUDIO,
                    badge = "AUDIO 100%",
                    spokenReply = reply,
                    displayReply = reply
                )
            }

            is NexarvisIntent.OptimizeMemory -> {
                val before = collectLiveTelemetry().availableRamGb
                val report = deviceControlManager.optimizeRamAndCache()
                val after = collectLiveTelemetry().availableRamGb
                val reply = "$report Available RAM: ${String.format(Locale.US, "%.2f", after)} GB (previously ${String.format(Locale.US, "%.2f", before)} GB), $address."
                NexarvisExecutionResult(
                    category = NexarvisActionCategory.HARDWARE,
                    badge = "HEAP OPTIMIZED",
                    spokenReply = "Memory sweep complete, $address. ${String.format(Locale.US, "%.2f", after)} gigabytes of RAM now available.",
                    displayReply = reply
                )
            }

            is NexarvisIntent.SetWakeLock -> {
                val ok = deviceControlManager.setKeepScreenAwake(intent.enabled)
                val reply = if (ok) {
                    if (intent.enabled) "Display wake-lock engaged, $address. HUD will remain illuminated."
                    else "Display wake-lock released, $address. Standard sleep policy restored."
                } else {
                    "Wake-lock adjustment was declined by the OS, $address."
                }
                NexarvisExecutionResult(
                    category = NexarvisActionCategory.HARDWARE,
                    badge = if (intent.enabled) "AWAKE LOCK ON" else "AWAKE LOCK OFF",
                    spokenReply = reply,
                    displayReply = reply
                )
            }

            is NexarvisIntent.ApplyProtocol -> {
                deviceControlManager.applyMasterMode(intent.mode)
                val detail = when (intent.mode) {
                    MasterDeviceMode.TURBO_GAMING -> "Wake-lock active, runtime memory purged, media audio calibrated to 90%."
                    MasterDeviceMode.MEETING_FOCUS -> "Audio channels muted, optical beacons off, haptic feedback minimized."
                    MasterDeviceMode.NIGHT_LOCKDOWN -> "All audio muted, display wake-lock released, beacons disengaged."
                    MasterDeviceMode.SUPER_BATTERY_SAVER -> "Power conservation active, media lowered to 15%, beacons disabled."
                    MasterDeviceMode.EMERGENCY_SOS -> "SOS strobe beacon active, audio maximized, Morse distress haptics triggered."
                    MasterDeviceMode.NORMAL -> "All tactical overrides cleared. Standard nominal parameters restored."
                }
                val reply = "Protocol ${intent.callsign} engaged, $address. $detail"
                NexarvisExecutionResult(
                    category = NexarvisActionCategory.PROTOCOL,
                    badge = "PROTOCOL ${intent.callsign}",
                    spokenReply = reply,
                    displayReply = reply,
                    isAlert = intent.mode == MasterDeviceMode.EMERGENCY_SOS
                )
            }

            is NexarvisIntent.SetTimer -> {
                val systemLaunched = launchSystemTimer(intent.durationSeconds, intent.label)
                deviceControlManager.vibratePattern(DeviceControlManager.VibrationType.DOUBLE_PULSE)
                val prettyDuration = formatDuration(intent.durationSeconds)
                val suffix = if (systemLaunched) "System clock synchronized and HUD countdown active."
                else "In-HUD tactical countdown active."
                val reply = "Countdown set for $prettyDuration, $address. $suffix"
                NexarvisExecutionResult(
                    category = NexarvisActionCategory.TIME_ALERT,
                    badge = "TIMER $prettyDuration",
                    spokenReply = reply,
                    displayReply = reply,
                    startedTimerSeconds = intent.durationSeconds,
                    startedTimerLabel = intent.label
                )
            }

            is NexarvisIntent.SetAlarm -> {
                val ok = launchSystemAlarm(intent.hour24, intent.minute, intent.label)
                val timeFormatted = String.format(Locale.US, "%02d:%02d", intent.hour24, intent.minute)
                val reply = if (ok) {
                    "Alarm scheduled for $timeFormatted, $address."
                } else {
                    "Prepared alarm for $timeFormatted, $address, though no system clock handler responded."
                }
                NexarvisExecutionResult(
                    category = NexarvisActionCategory.TIME_ALERT,
                    badge = "ALARM $timeFormatted",
                    spokenReply = reply,
                    displayReply = reply
                )
            }

            is NexarvisIntent.OpenSettings -> {
                when (intent.target) {
                    "wifi" -> deviceControlManager.openWifiSettings()
                    "bluetooth" -> deviceControlManager.openBluetoothSettings()
                    "display" -> deviceControlManager.openDisplaySettings()
                    "sound" -> deviceControlManager.openSoundSettings()
                    "battery" -> deviceControlManager.openBatterySaverSettings()
                    else -> deviceControlManager.openNotificationSettings()
                }
                val label = intent.target.uppercase(Locale.US)
                val reply = "Opening Android $label configuration panel, $address."
                NexarvisExecutionResult(
                    category = NexarvisActionCategory.HARDWARE,
                    badge = "SETTINGS: $label",
                    spokenReply = reply,
                    displayReply = reply
                )
            }

            is NexarvisIntent.SetBackgroundDaemon -> {
                if (intent.enabled) {
                    NexarvisRuntimeBridge.startDaemon(context)
                    deviceControlManager.vibratePattern(DeviceControlManager.VibrationType.DOUBLE_PULSE)
                    val reply = "NEXARVIS Background Core engaged, $address. I am now monitoring telemetry and ready for inline commands from your notification shade across any app."
                    NexarvisExecutionResult(
                        category = NexarvisActionCategory.BACKGROUND,
                        badge = "DAEMON ACTIVE",
                        spokenReply = reply,
                        displayReply = reply
                    )
                } else {
                    NexarvisRuntimeBridge.stopDaemon(context)
                    deviceControlManager.vibratePattern(DeviceControlManager.VibrationType.LIGHT_TICK)
                    val reply = "NEXARVIS Background Core powered down, $address."
                    NexarvisExecutionResult(
                        category = NexarvisActionCategory.BACKGROUND,
                        badge = "DAEMON STOPPED",
                        spokenReply = reply,
                        displayReply = reply
                    )
                }
            }

            is NexarvisIntent.ListPlugins -> {
                pluginRegistry.refreshPlugins()
                val all = pluginRegistry.plugins.value
                val enabledCount = all.count { it.isEnabled }
                val coreNames = all.filter { it.isBuiltIn }.take(10).joinToString(", ") { it.name }
                val appCount = all.count { !it.isBuiltIn }
                val reply = "NEXARVIS Plugin Hub has ${all.size} plugins loaded ($enabledCount enabled), $address: Core bridges ($coreNames, and more) plus $appCount auto-discovered device apps. Open the Plugins tab to trigger or toggle any app."
                NexarvisExecutionResult(
                    category = NexarvisActionCategory.PLUGIN,
                    badge = "$enabledCount/${all.size} PLUGINS",
                    spokenReply = "You have $enabledCount active plugins out of ${all.size} total phone and app integrations, $address.",
                    displayReply = reply
                )
            }

            is NexarvisIntent.TogglePlugin -> {
                val found = pluginRegistry.findPluginByQuery(intent.query)
                if (found != null) {
                    pluginRegistry.setPluginEnabled(found.id, intent.enabled)
                    val stateWord = if (intent.enabled) "enabled" else "disabled"
                    val reply = "Plugin ${found.name} is now $stateWord, $address."
                    NexarvisExecutionResult(
                        category = NexarvisActionCategory.PLUGIN,
                        badge = if (intent.enabled) "PLUGIN ON" else "PLUGIN OFF",
                        spokenReply = reply,
                        displayReply = reply
                    )
                } else {
                    val reply = "No plugin matched \"${intent.query}\", $address."
                    NexarvisExecutionResult(
                        category = NexarvisActionCategory.PLUGIN,
                        badge = "PLUGIN NOT FOUND",
                        spokenReply = reply,
                        displayReply = reply
                    )
                }
            }

            is NexarvisIntent.ExecutePlugin -> {
                val exec = pluginRegistry.executePluginAction(intent.pluginId, intent.actionId, intent.params)
                if (exec.success) {
                    deviceControlManager.vibratePattern(DeviceControlManager.VibrationType.LIGHT_TICK)
                }
                val reply = "${exec.message} $address."
                NexarvisExecutionResult(
                    category = NexarvisActionCategory.PLUGIN,
                    badge = exec.badge,
                    spokenReply = reply,
                    displayReply = reply,
                    isAlert = !exec.success
                )
            }

            is NexarvisIntent.OpenModule -> {
                deviceControlManager.vibratePattern(DeviceControlManager.VibrationType.LIGHT_TICK)
                val reply = "Routing command uplink to ${intent.moduleName}, $address."
                NexarvisExecutionResult(
                    category = NexarvisActionCategory.NAVIGATION,
                    badge = "ROUTE → ${intent.moduleName.uppercase(Locale.US)}",
                    spokenReply = reply,
                    displayReply = reply,
                    navigateToRoute = intent.route
                )
            }

            is NexarvisIntent.LaunchInstalledApp -> {
                val matchedPlugin = pluginRegistry.findPluginByQuery(intent.query)
                if (matchedPlugin != null) {
                    val exec = pluginRegistry.executePluginAction(matchedPlugin.id, "launch")
                    val reply = if (exec.success) "Launching ${matchedPlugin.name}, $address." else "${exec.message} $address."
                    NexarvisExecutionResult(
                        category = NexarvisActionCategory.PLUGIN,
                        badge = exec.badge,
                        spokenReply = reply,
                        displayReply = reply,
                        isAlert = !exec.success
                    )
                } else {
                    val reply = "I couldn't locate an installed application plugin matching \"${intent.query}\", $address."
                    NexarvisExecutionResult(
                        category = NexarvisActionCategory.PLUGIN,
                        badge = "APP NOT FOUND",
                        spokenReply = reply,
                        displayReply = reply
                    )
                }
            }

            is NexarvisIntent.ListWorkflows -> {
                val workflows = automationEngine.workflows.value
                val reply = if (workflows.isEmpty()) {
                    "No automation workflows are registered yet, $address. Open Automation Studio to assemble a sequence."
                } else {
                    buildString {
                        appendLine("Registered NEXORA Automation Workflows (${workflows.size}):")
                        workflows.take(8).forEachIndexed { i, wf ->
                            appendLine("${i + 1}. ${wf.title} (${wf.steps.size} steps)")
                        }
                        append("Say \"Run workflow <name>\" to execute immediately.")
                    }
                }
                NexarvisExecutionResult(
                    category = NexarvisActionCategory.AUTOMATION,
                    badge = "${workflows.size} WORKFLOWS",
                    spokenReply = "You have ${workflows.size} automation workflows ready, $address.",
                    displayReply = reply
                )
            }

            is NexarvisIntent.RunWorkflow -> {
                val workflows = automationEngine.workflows.value
                val match = workflows.firstOrNull { it.title.contains(intent.query, ignoreCase = true) }
                if (match != null) {
                    automationEngine.executeWorkflow(match)
                    deviceControlManager.vibratePattern(DeviceControlManager.VibrationType.DOUBLE_PULSE)
                    val reply = "Executing automation workflow \"${match.title}\" (${match.steps.size} steps), $address."
                    NexarvisExecutionResult(
                        category = NexarvisActionCategory.AUTOMATION,
                        badge = "WORKFLOW RUNNING",
                        spokenReply = reply,
                        displayReply = reply
                    )
                } else {
                    val reply = "No automation workflow matched \"${intent.query}\", $address. Say \"List workflows\" to view available sequences."
                    NexarvisExecutionResult(
                        category = NexarvisActionCategory.AUTOMATION,
                        badge = "NO MATCH",
                        spokenReply = reply,
                        displayReply = reply
                    )
                }
            }

            is NexarvisIntent.CalculateExpression -> {
                val value = NexarvisCommandParser.evaluateMathExpression(intent.expression)
                val formatted = if (value == null) {
                    "Unable to evaluate ${intent.expression}"
                } else if (value == value.toLong().toDouble()) {
                    value.toLong().toString()
                } else {
                    String.format(Locale.US, "%.6f", value).trimEnd('0').trimEnd('.')
                }
                val reply = if (value != null) {
                    "${intent.expression} = $formatted, $address."
                } else {
                    "That calculation could not be parsed cleanly, $address."
                }
                NexarvisExecutionResult(
                    category = NexarvisActionCategory.COMPUTE,
                    badge = "COMPUTE = $formatted",
                    spokenReply = reply,
                    displayReply = reply
                )
            }

            is NexarvisIntent.AiIntelligenceQuery -> {
                val telemetry = collectLiveTelemetry()
                val aiReply = queryNexarvisIntelligence(
                    prompt = intent.query,
                    operatorName = address,
                    telemetry = telemetry
                )
                val spokenSummary = aiReply
                    .replace(Regex("```[\\s\\S]*?```"), "Code block displayed on HUD.")
                    .replace(Regex("[#*_`]"), "")
                    .trim()
                    .take(420)
                NexarvisExecutionResult(
                    category = NexarvisActionCategory.AI_BRIEFING,
                    badge = "NEXARVIS INTEL",
                    spokenReply = spokenSummary,
                    displayReply = aiReply
                )
            }
        }
    }

    private suspend fun queryNexarvisIntelligence(
        prompt: String,
        operatorName: String,
        telemetry: NexarvisTelemetry
    ): String = withContext(Dispatchers.IO) {
        val systemInstruction = """
            You are NEXARVIS, a high-precision, JARVIS-inspired tactical AI command centre embedded inside the NEXORA platform.
            Address the operator as "$operatorName" naturally (without overdoing it).
            Tone: Calm, razor-sharp, intelligent, concise, mildly witty when appropriate — like an elite aerospace tactical assistant.
            Live device telemetry context: Battery ${telemetry.batteryLevel}% (${telemetry.chargingSource}), RAM ${telemetry.ramUsagePercent}% used, Network ${telemetry.networkStatus}, Active Protocol ${protocolCallsign(telemetry.activeProtocol)}.
            Respond with crisp, immediately actionable intelligence (prefer 2-5 concise sentences or tight bullet points unless deeper code/math is requested).
        """.trimIndent()

        val request = NexoraAiRequest(
            contents = listOf(
                NexoraAiContent(
                    role = "user",
                    parts = listOf(NexoraAiPart(text = prompt))
                )
            ),
            systemInstruction = NexoraAiContent(
                parts = listOf(NexoraAiPart(text = systemInstruction))
            ),
            generationConfig = NexoraAiGenerationConfig(
                temperature = 0.45f,
                topP = 0.9f,
                maxOutputTokens = 512,
                thinkingConfig = NexoraAiThinkingConfig(
                    includeThoughts = false,
                    thinkingBudget = 0
                )
            )
        )

        val result = NexoraAiClient.generate(request, model = "gemini-2.5-flash")
        result.getOrNull()?.textOrNull()?.trim()?.takeIf { it.isNotBlank() }
            ?: run {
                val errHint = result.exceptionOrNull()?.message?.take(90)
                if (!errHint.isNullOrBlank()) {
                    "NEXARVIS uplink issue ($errHint), $operatorName. All local hardware, timer, telemetry, calculation, and module commands remain 100% operational."
                } else {
                    "NEXARVIS intelligence core processed your inquiry, $operatorName, though external uplink returned no payload. Local tactical directives, telemetry, hardware controls, calculations, and module routing remain 100% operational."
                }
            }
    }

    private fun launchSystemTimer(seconds: Int, label: String): Boolean {
        return try {
            val intent = Intent(AlarmClock.ACTION_SET_TIMER).apply {
                putExtra(AlarmClock.EXTRA_LENGTH, seconds)
                putExtra(AlarmClock.EXTRA_MESSAGE, label)
                putExtra(AlarmClock.EXTRA_SKIP_UI, true)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            if (intent.resolveActivity(context.packageManager) != null) {
                context.startActivity(intent)
                true
            } else {
                false
            }
        } catch (_: Exception) {
            false
        }
    }

    private fun launchSystemAlarm(hour24: Int, minute: Int, label: String): Boolean {
        return try {
            val intent = Intent(AlarmClock.ACTION_SET_ALARM).apply {
                putExtra(AlarmClock.EXTRA_HOUR, hour24)
                putExtra(AlarmClock.EXTRA_MINUTES, minute)
                putExtra(AlarmClock.EXTRA_MESSAGE, label)
                putExtra(AlarmClock.EXTRA_SKIP_UI, false)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            if (intent.resolveActivity(context.packageManager) != null) {
                context.startActivity(intent)
                true
            } else {
                false
            }
        } catch (_: Exception) {
            false
        }
    }

    companion object {
        fun protocolCallsign(mode: MasterDeviceMode): String = when (mode) {
            MasterDeviceMode.NORMAL -> "STANDBY"
            MasterDeviceMode.TURBO_GAMING -> "OVERDRIVE"
            MasterDeviceMode.SUPER_BATTERY_SAVER -> "ECO POWER"
            MasterDeviceMode.NIGHT_LOCKDOWN -> "LOCKDOWN"
            MasterDeviceMode.MEETING_FOCUS -> "STEALTH"
            MasterDeviceMode.EMERGENCY_SOS -> "RED ALERT"
        }

        fun formatDuration(totalSeconds: Int): String {
            val hrs = totalSeconds / 3600
            val mins = (totalSeconds % 3600) / 60
            val secs = totalSeconds % 60
            return when {
                hrs > 0 -> String.format(Locale.US, "%dh %02dm %02ds", hrs, mins, secs)
                mins > 0 && secs > 0 -> String.format(Locale.US, "%dm %02ds", mins, secs)
                mins > 0 -> "$mins min"
                else -> "${secs}s"
            }
        }
    }
}
