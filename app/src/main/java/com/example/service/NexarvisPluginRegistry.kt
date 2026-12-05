package com.example.service

import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.content.pm.ApplicationInfo
import android.net.Uri
import android.provider.CalendarContract
import android.provider.ContactsContract
import android.provider.MediaStore
import android.provider.Settings
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.net.URLEncoder
import java.util.Locale

enum class NexarvisPluginCategory(val displayLabel: String) {
    COMMUNICATION("Communication"),
    MEDIA("Media"),
    NAVIGATION("Navigation"),
    PRODUCTIVITY("Productivity"),
    DEVICE_SYSTEM("Device & System"),
    SMART_CLOUD("Smart & Cloud"),
    INSTALLED_APP("Installed Apps")
}

data class NexarvisPluginParam(
    val key: String,
    val label: String,
    val placeholder: String,
    val required: Boolean = true
)

data class NexarvisPluginAction(
    val id: String,
    val label: String,
    val description: String,
    val params: List<NexarvisPluginParam> = emptyList()
)

data class NexarvisAppPlugin(
    val id: String,
    val name: String,
    val description: String,
    val packageName: String,
    val category: NexarvisPluginCategory,
    val isBuiltIn: Boolean,
    val isInstalled: Boolean,
    val isEnabled: Boolean,
    val isSystemApp: Boolean = false,
    val actions: List<NexarvisPluginAction> = emptyList()
)

data class NexarvisPluginExecResult(
    val success: Boolean,
    val badge: String,
    val message: String
)

/**
 * Pure helper functions for plugin URI construction and package categorization so they are JVM-testable.
 */
object NexarvisPluginUriBuilder {

    fun buildWhatsAppUri(phoneRaw: String, message: String): String {
        val digitsOnly = phoneRaw.replace(Regex("[^0-9+]"), "").removePrefix("+")
        val encodedText = URLEncoder.encode(message.trim(), "UTF-8")
        return if (digitsOnly.isNotBlank()) {
            "https://api.whatsapp.com/send?phone=$digitsOnly&text=$encodedText"
        } else {
            "https://api.whatsapp.com/send?text=$encodedText"
        }
    }

    fun buildSmsUri(phoneRaw: String): String {
        val cleanPhone = phoneRaw.replace(Regex("[^0-9+*#]"), "")
        return "smsto:$cleanPhone"
    }

    fun buildDialUri(phoneRaw: String): String {
        val cleanPhone = phoneRaw.replace(Regex("[^0-9+*#]"), "")
        return "tel:$cleanPhone"
    }

    fun buildMapsNavigationUri(destination: String): String {
        return "google.navigation:q=${URLEncoder.encode(destination.trim(), "UTF-8")}"
    }

    fun buildMapsSearchUri(query: String): String {
        return "geo:0,0?q=${URLEncoder.encode(query.trim(), "UTF-8")}"
    }

    fun buildYouTubeSearchUri(query: String): String {
        return "https://www.youtube.com/results?search_query=${URLEncoder.encode(query.trim(), "UTF-8")}"
    }

    fun buildWebUri(rawUrlOrQuery: String): String {
        val trimmed = rawUrlOrQuery.trim()
        return when {
            trimmed.startsWith("http://", ignoreCase = true) || trimmed.startsWith("https://", ignoreCase = true) -> trimmed
            trimmed.contains(".") && !trimmed.contains(" ") -> "https://$trimmed"
            else -> "https://www.google.com/search?q=${URLEncoder.encode(trimmed, "UTF-8")}"
        }
    }

    fun buildTelegramHandleUri(usernameRaw: String): String {
        val clean = usernameRaw.trim().removePrefix("@").replace(" ", "")
        return "https://t.me/$clean"
    }

    fun inferInstalledAppCategory(packageName: String, appName: String): NexarvisPluginCategory {
        val lower = "$packageName $appName".lowercase(Locale.US)
        return when {
            listOf("whatsapp", "telegram", "messenger", "signal", "viber", "discord", "slack", "sms", "mms", "dialer", "phone", "contacts", "mail", "gmail", "outlook").any { lower.contains(it) } ->
                NexarvisPluginCategory.COMMUNICATION
            listOf("youtube", "spotify", "music", "netflix", "prime", "twitch", "podcast", "camera", "gallery", "photos", "vlc", "tiktok", "instagram").any { lower.contains(it) } ->
                NexarvisPluginCategory.MEDIA
            listOf("maps", "waze", "uber", "lyft", "transit", "gps", "navigation", "earth").any { lower.contains(it) } ->
                NexarvisPluginCategory.NAVIGATION
            listOf("calendar", "docs", "sheets", "drive", "notion", "keep", "notes", "office", "word", "excel", "pdf", "clock", "calc", "chrome", "browser", "firefox").any { lower.contains(it) } ->
                NexarvisPluginCategory.PRODUCTIVITY
            listOf("settings", "system", "bluetooth", "wifi", "files", "security").any { lower.contains(it) } ->
                NexarvisPluginCategory.DEVICE_SYSTEM
            else -> NexarvisPluginCategory.INSTALLED_APP
        }
    }
}

/**
 * Universal NEXARVIS Plugin Registry bridging built-in phone/app plugins (WhatsApp, Phone, SMS,
 * Telegram, YouTube, Spotify, Maps, Gmail, Calendar, Chrome, Camera, Settings, Webhooks) AND
 * dynamically discovering every installed launchable app on the Android device.
 */
class NexarvisPluginRegistry(
    private val context: Context,
    private val deviceControlManager: DeviceControlManager
) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _plugins = MutableStateFlow<List<NexarvisAppPlugin>>(emptyList())
    val plugins: StateFlow<List<NexarvisAppPlugin>> = _plugins.asStateFlow()

    init {
        refreshPlugins()
    }

    fun refreshPlugins() {
        val builtIns = buildCorePlugins()
        val builtInPackages = builtIns.mapNotNull { it.packageName.takeIf(String::isNotBlank) }.toSet()
        val discoveredApps = discoverInstalledDeviceApps(excludePackages = builtInPackages)
        _plugins.value = builtIns + discoveredApps
    }

    fun isPluginEnabled(pluginId: String): Boolean {
        return prefs.getBoolean("$KEY_ENABLED_PREFIX$pluginId", true)
    }

    fun setPluginEnabled(pluginId: String, enabled: Boolean) {
        prefs.edit().putBoolean("$KEY_ENABLED_PREFIX$pluginId", enabled).apply()
        _plugins.value = _plugins.value.map { plugin ->
            if (plugin.id == pluginId) plugin.copy(isEnabled = enabled) else plugin
        }
    }

    fun findPluginByQuery(query: String): NexarvisAppPlugin? {
        val clean = query.trim().lowercase(Locale.US)
        if (clean.isBlank()) return null
        val all = _plugins.value
        return all.firstOrNull { it.id.equals(clean, ignoreCase = true) || it.name.equals(clean, ignoreCase = true) }
            ?: all.firstOrNull { it.name.lowercase(Locale.US).contains(clean) }
            ?: all.firstOrNull { it.packageName.lowercase(Locale.US).contains(clean.replace(" ", "")) }
    }

    private fun isPackageInstalled(packageName: String): Boolean {
        if (packageName.isBlank()) return true
        return try {
            context.packageManager.getPackageInfo(packageName, 0)
            true
        } catch (_: Exception) {
            false
        }
    }

    private fun buildCorePlugins(): List<NexarvisAppPlugin> {
        val whatsappPkg = when {
            isPackageInstalled("com.whatsapp") -> "com.whatsapp"
            isPackageInstalled("com.whatsapp.w4b") -> "com.whatsapp.w4b"
            else -> "com.whatsapp"
        }
        val whatsappInstalled = isPackageInstalled("com.whatsapp") || isPackageInstalled("com.whatsapp.w4b")

        return listOf(
            NexarvisAppPlugin(
                id = "whatsapp",
                name = "WhatsApp",
                description = "Send direct WhatsApp messages, share updates, or launch chats hands-free.",
                packageName = whatsappPkg,
                category = NexarvisPluginCategory.COMMUNICATION,
                isBuiltIn = true,
                isInstalled = whatsappInstalled,
                isEnabled = isPluginEnabled("whatsapp"),
                actions = listOf(
                    NexarvisPluginAction(
                        id = "send_message",
                        label = "Send WhatsApp Message",
                        description = "Opens a direct chat with pre-filled message for any phone number.",
                        params = listOf(
                            NexarvisPluginParam("phone", "Phone (with country code)", "+15551234567", required = false),
                            NexarvisPluginParam("message", "Message Text", "Hello from NEXARVIS", required = true)
                        )
                    ),
                    NexarvisPluginAction(
                        id = "share_text",
                        label = "Share to WhatsApp",
                        description = "Dispatches text straight to WhatsApp contact picker.",
                        params = listOf(
                            NexarvisPluginParam("message", "Text to Share", "Status update from NEXARVIS", required = true)
                        )
                    ),
                    NexarvisPluginAction(
                        id = "launch",
                        label = "Open WhatsApp",
                        description = "Launches WhatsApp immediately."
                    )
                )
            ),
            NexarvisAppPlugin(
                id = "phone_dialer",
                name = "Phone & Dialer",
                description = "Dial phone numbers directly using the system dialer.",
                packageName = "",
                category = NexarvisPluginCategory.COMMUNICATION,
                isBuiltIn = true,
                isInstalled = true,
                isEnabled = isPluginEnabled("phone_dialer"),
                actions = listOf(
                    NexarvisPluginAction(
                        id = "dial_number",
                        label = "Dial Number",
                        description = "Pre-fills the device dialer with the target phone number.",
                        params = listOf(
                            NexarvisPluginParam("phone", "Phone Number", "+15551234567", required = true)
                        )
                    )
                )
            ),
            NexarvisAppPlugin(
                id = "sms_messages",
                name = "SMS & Messages",
                description = "Compose and dispatch SMS text messages via your default Messages app.",
                packageName = "",
                category = NexarvisPluginCategory.COMMUNICATION,
                isBuiltIn = true,
                isInstalled = true,
                isEnabled = isPluginEnabled("sms_messages"),
                actions = listOf(
                    NexarvisPluginAction(
                        id = "send_sms",
                        label = "Compose SMS",
                        description = "Opens Messages pre-filled with recipient and body.",
                        params = listOf(
                            NexarvisPluginParam("phone", "Recipient Number", "+15551234567", required = true),
                            NexarvisPluginParam("message", "SMS Body", "On my way — sent via NEXARVIS", required = true)
                        )
                    )
                )
            ),
            NexarvisAppPlugin(
                id = "telegram",
                name = "Telegram",
                description = "Open Telegram handles/channels or share messages directly.",
                packageName = "org.telegram.messenger",
                category = NexarvisPluginCategory.COMMUNICATION,
                isBuiltIn = true,
                isInstalled = isPackageInstalled("org.telegram.messenger"),
                isEnabled = isPluginEnabled("telegram"),
                actions = listOf(
                    NexarvisPluginAction(
                        id = "open_handle",
                        label = "Open Channel / Username",
                        description = "Opens a Telegram handle via t.me deep link.",
                        params = listOf(
                            NexarvisPluginParam("username", "Username or Channel", "telegram", required = true)
                        )
                    ),
                    NexarvisPluginAction(
                        id = "share_text",
                        label = "Share Text to Telegram",
                        description = "Sends text to Telegram share sheet.",
                        params = listOf(
                            NexarvisPluginParam("message", "Message Text", "NEXARVIS dispatch", required = true)
                        )
                    ),
                    NexarvisPluginAction(
                        id = "launch",
                        label = "Open Telegram",
                        description = "Brings Telegram to foreground."
                    )
                )
            ),
            NexarvisAppPlugin(
                id = "gmail",
                name = "Gmail & Email",
                description = "Draft and dispatch emails with pre-filled recipient, subject, and body.",
                packageName = "com.google.android.gm",
                category = NexarvisPluginCategory.COMMUNICATION,
                isBuiltIn = true,
                isInstalled = isPackageInstalled("com.google.android.gm"),
                isEnabled = isPluginEnabled("gmail"),
                actions = listOf(
                    NexarvisPluginAction(
                        id = "compose_email",
                        label = "Compose Email",
                        description = "Opens email composer with recipient, subject, and message.",
                        params = listOf(
                            NexarvisPluginParam("to", "Recipient Email", "team@example.com", required = true),
                            NexarvisPluginParam("subject", "Subject", "NEXARVIS Briefing", required = false),
                            NexarvisPluginParam("body", "Email Body", "Prepared via NEXARVIS Command Centre.", required = false)
                        )
                    )
                )
            ),
            NexarvisAppPlugin(
                id = "youtube",
                name = "YouTube",
                description = "Search videos, lectures, or music streams directly on YouTube.",
                packageName = "com.google.android.youtube",
                category = NexarvisPluginCategory.MEDIA,
                isBuiltIn = true,
                isInstalled = isPackageInstalled("com.google.android.youtube"),
                isEnabled = isPluginEnabled("youtube"),
                actions = listOf(
                    NexarvisPluginAction(
                        id = "search_video",
                        label = "Search & Play Video",
                        description = "Opens YouTube search results for your topic or song.",
                        params = listOf(
                            NexarvisPluginParam("query", "Search Query", "lofi focus music", required = true)
                        )
                    ),
                    NexarvisPluginAction(
                        id = "launch",
                        label = "Open YouTube",
                        description = "Launches YouTube."
                    )
                )
            ),
            NexarvisAppPlugin(
                id = "spotify",
                name = "Spotify",
                description = "Search and play tracks, artists, or playlists on Spotify.",
                packageName = "com.spotify.music",
                category = NexarvisPluginCategory.MEDIA,
                isBuiltIn = true,
                isInstalled = isPackageInstalled("com.spotify.music"),
                isEnabled = isPluginEnabled("spotify"),
                actions = listOf(
                    NexarvisPluginAction(
                        id = "play_music",
                        label = "Search & Play Track",
                        description = "Triggers Spotify media search for a song, artist, or mood.",
                        params = listOf(
                            NexarvisPluginParam("query", "Song / Artist / Playlist", "ambient focus", required = true)
                        )
                    ),
                    NexarvisPluginAction(
                        id = "launch",
                        label = "Open Spotify",
                        description = "Launches Spotify."
                    )
                )
            ),
            NexarvisAppPlugin(
                id = "instagram",
                name = "Instagram",
                description = "Jump to Instagram profiles or launch the Instagram feed.",
                packageName = "com.instagram.android",
                category = NexarvisPluginCategory.MEDIA,
                isBuiltIn = true,
                isInstalled = isPackageInstalled("com.instagram.android"),
                isEnabled = isPluginEnabled("instagram"),
                actions = listOf(
                    NexarvisPluginAction(
                        id = "open_profile",
                        label = "Open Profile",
                        description = "Opens an Instagram username directly.",
                        params = listOf(
                            NexarvisPluginParam("username", "Instagram Handle", "nasa", required = true)
                        )
                    ),
                    NexarvisPluginAction(
                        id = "launch",
                        label = "Open Instagram",
                        description = "Launches Instagram."
                    )
                )
            ),
            NexarvisAppPlugin(
                id = "google_maps",
                name = "Google Maps",
                description = "Start turn-by-turn GPS navigation or discover nearby places.",
                packageName = "com.google.android.apps.maps",
                category = NexarvisPluginCategory.NAVIGATION,
                isBuiltIn = true,
                isInstalled = isPackageInstalled("com.google.android.apps.maps"),
                isEnabled = isPluginEnabled("google_maps"),
                actions = listOf(
                    NexarvisPluginAction(
                        id = "navigate",
                        label = "Navigate To Destination",
                        description = "Launches turn-by-turn navigation in Maps.",
                        params = listOf(
                            NexarvisPluginParam("destination", "Destination / Address", "Nearest Airport", required = true)
                        )
                    ),
                    NexarvisPluginAction(
                        id = "search_nearby",
                        label = "Search Nearby",
                        description = "Searches nearby fuel, food, coffee, or landmarks.",
                        params = listOf(
                            NexarvisPluginParam("query", "Place Query", "coffee shop", required = true)
                        )
                    )
                )
            ),
            NexarvisAppPlugin(
                id = "calendar",
                name = "Calendar & Schedule",
                description = "Schedule calendar events, meetings, and study blocks.",
                packageName = "com.google.android.calendar",
                category = NexarvisPluginCategory.PRODUCTIVITY,
                isBuiltIn = true,
                isInstalled = true,
                isEnabled = isPluginEnabled("calendar"),
                actions = listOf(
                    NexarvisPluginAction(
                        id = "create_event",
                        label = "Create Calendar Event",
                        description = "Opens system calendar pre-filled with your event title and location.",
                        params = listOf(
                            NexarvisPluginParam("title", "Event Title", "Tactical Strategy Sync", required = true),
                            NexarvisPluginParam("location", "Location (Optional)", "HQ / Online", required = false)
                        )
                    )
                )
            ),
            NexarvisAppPlugin(
                id = "web_browser",
                name = "Web Browser & Search",
                description = "Open any URL or run an instant web search in Chrome/default browser.",
                packageName = "com.android.chrome",
                category = NexarvisPluginCategory.PRODUCTIVITY,
                isBuiltIn = true,
                isInstalled = true,
                isEnabled = isPluginEnabled("web_browser"),
                actions = listOf(
                    NexarvisPluginAction(
                        id = "open_web",
                        label = "Open URL or Search Web",
                        description = "Opens a website URL or executes a Google search query.",
                        params = listOf(
                            NexarvisPluginParam("query", "URL or Search Term", "spaceflight news", required = true)
                        )
                    )
                )
            ),
            NexarvisAppPlugin(
                id = "contacts",
                name = "Contacts Directory",
                description = "Jump directly into your Android Contacts book.",
                packageName = "",
                category = NexarvisPluginCategory.COMMUNICATION,
                isBuiltIn = true,
                isInstalled = true,
                isEnabled = isPluginEnabled("contacts"),
                actions = listOf(
                    NexarvisPluginAction(
                        id = "open_contacts",
                        label = "Open Contacts",
                        description = "Opens the device Contacts directory."
                    )
                )
            ),
            NexarvisAppPlugin(
                id = "system_camera",
                name = "Device Camera",
                description = "Trigger the native phone camera shutter for instant capture.",
                packageName = "",
                category = NexarvisPluginCategory.DEVICE_SYSTEM,
                isBuiltIn = true,
                isInstalled = true,
                isEnabled = isPluginEnabled("system_camera"),
                actions = listOf(
                    NexarvisPluginAction(
                        id = "launch_camera",
                        label = "Open System Camera",
                        description = "Opens the phone's default camera application."
                    )
                )
            ),
            NexarvisAppPlugin(
                id = "device_settings",
                name = "Android System Settings",
                description = "Direct jump into Wi-Fi, Bluetooth, Display, Sound, and Battery settings.",
                packageName = "",
                category = NexarvisPluginCategory.DEVICE_SYSTEM,
                isBuiltIn = true,
                isInstalled = true,
                isEnabled = isPluginEnabled("device_settings"),
                actions = listOf(
                    NexarvisPluginAction("wifi", "Wi-Fi Settings", "Open Wi-Fi networks panel"),
                    NexarvisPluginAction("bluetooth", "Bluetooth Settings", "Open paired Bluetooth devices"),
                    NexarvisPluginAction("display", "Display Settings", "Adjust screen brightness & display"),
                    NexarvisPluginAction("sound", "Sound Settings", "Open audio & vibration settings"),
                    NexarvisPluginAction("battery", "Battery Settings", "Open power management panel")
                )
            ),
            NexarvisAppPlugin(
                id = "smart_webhook",
                name = "Smart Home & IoT Webhooks",
                description = "Trigger Home Assistant, IFTTT, Slack, Discord, or smart device HTTP webhooks.",
                packageName = "",
                category = NexarvisPluginCategory.SMART_CLOUD,
                isBuiltIn = true,
                isInstalled = true,
                isEnabled = isPluginEnabled("smart_webhook"),
                actions = listOf(
                    NexarvisPluginAction(
                        id = "trigger_webhook",
                        label = "Send HTTP POST Webhook",
                        description = "Sends a JSON command payload to any IoT or cloud webhook URL.",
                        params = listOf(
                            NexarvisPluginParam("url", "Webhook URL", "https://maker.ifttt.com/trigger/...", required = true),
                            NexarvisPluginParam("payload", "JSON Payload", "{\"source\":\"NEXARVIS\",\"action\":\"trigger\"}", required = false)
                        )
                    )
                )
            )
        )
    }

    private fun discoverInstalledDeviceApps(excludePackages: Set<String>): List<NexarvisAppPlugin> {
        return try {
            val pm = context.packageManager
            val launcherIntent = Intent(Intent.ACTION_MAIN, null).apply {
                addCategory(Intent.CATEGORY_LAUNCHER)
            }
            val resolveInfos = pm.queryIntentActivities(launcherIntent, 0)
            val seenPackages = HashSet<String>(excludePackages).apply { add(context.packageName) }
            val dynamicPlugins = mutableListOf<NexarvisAppPlugin>()

            for (info in resolveInfos) {
                val pkg = info.activityInfo?.packageName ?: continue
                if (!seenPackages.add(pkg)) continue
                val appLabel = info.loadLabel(pm)?.toString()?.trim().orEmpty().ifBlank { pkg }
                val isSystem = (info.activityInfo.applicationInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0
                val pluginId = "app_$pkg"
                val category = NexarvisPluginUriBuilder.inferInstalledAppCategory(pkg, appLabel)

                dynamicPlugins.add(
                    NexarvisAppPlugin(
                        id = pluginId,
                        name = appLabel,
                        description = "Device app plugin ($pkg) — launch, share text, or inspect settings.",
                        packageName = pkg,
                        category = category,
                        isBuiltIn = false,
                        isInstalled = true,
                        isEnabled = isPluginEnabled(pluginId),
                        isSystemApp = isSystem,
                        actions = listOf(
                            NexarvisPluginAction(
                                id = "launch",
                                label = "Launch $appLabel",
                                description = "Opens $appLabel immediately."
                            ),
                            NexarvisPluginAction(
                                id = "share_text",
                                label = "Share Text to $appLabel",
                                description = "Dispatches a text payload into $appLabel.",
                                params = listOf(
                                    NexarvisPluginParam("message", "Text Payload", "Dispatched via NEXARVIS", required = true)
                                )
                            ),
                            NexarvisPluginAction(
                                id = "app_settings",
                                label = "App Info & Permissions",
                                description = "Opens Android system details for $appLabel."
                            )
                        )
                    )
                )
            }
            dynamicPlugins.sortedBy { it.name.lowercase(Locale.US) }
        } catch (_: Exception) {
            emptyList()
        }
    }

    suspend fun executePluginAction(
        pluginId: String,
        actionId: String,
        params: Map<String, String> = emptyMap()
    ): NexarvisPluginExecResult {
        val plugin = _plugins.value.firstOrNull { it.id == pluginId }
            ?: return NexarvisPluginExecResult(false, "PLUGIN MISSING", "Plugin \"$pluginId\" was not found.")

        if (!plugin.isEnabled) {
            return NexarvisPluginExecResult(
                false,
                "PLUGIN DISABLED",
                "Plugin ${plugin.name} is currently disabled. Enable it in the NEXARVIS Plugins tab to execute."
            )
        }

        return when (plugin.id) {
            "whatsapp" -> executeWhatsApp(plugin, actionId, params)
            "phone_dialer" -> executeDialer(params)
            "sms_messages" -> executeSms(params)
            "telegram" -> executeTelegram(plugin, actionId, params)
            "gmail" -> executeEmail(params)
            "youtube" -> executeYouTube(plugin, actionId, params)
            "spotify" -> executeSpotify(plugin, actionId, params)
            "instagram" -> executeInstagram(plugin, actionId, params)
            "google_maps" -> executeMaps(actionId, params)
            "calendar" -> executeCalendar(params)
            "web_browser" -> executeWebBrowser(params)
            "contacts" -> launchViewUri(ContactsContract.Contacts.CONTENT_URI, "CONTACTS OPENED", "Contacts directory opened.")
            "system_camera" -> launchIntentSafe(
                Intent(MediaStore.INTENT_ACTION_STILL_IMAGE_CAMERA),
                "CAMERA ENGAGED",
                "Native device camera launched."
            )
            "device_settings" -> executeSettings(actionId)
            "smart_webhook" -> executeWebhook(params)
            else -> executeGenericAppPlugin(plugin, actionId, params)
        }
    }

    private fun executeWhatsApp(
        plugin: NexarvisAppPlugin,
        actionId: String,
        params: Map<String, String>
    ): NexarvisPluginExecResult {
        return when (actionId) {
            "launch" -> launchAppPlugin(plugin)
            "share_text" -> {
                val msg = params["message"].orEmpty().ifBlank { "Update from NEXARVIS" }
                val sendIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT, msg)
                    if (plugin.isInstalled) setPackage(plugin.packageName)
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                launchIntentSafe(sendIntent, "WHATSAPP SHARE", "Dispatched message to WhatsApp.")
            }
            else -> {
                val phone = params["phone"].orEmpty().trim()
                val msg = params["message"].orEmpty().trim()
                if (phone.isBlank() && msg.isNotBlank()) {
                    val sendIntent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, msg)
                        if (plugin.isInstalled) setPackage(plugin.packageName)
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                    return launchIntentSafe(sendIntent, "WHATSAPP DISPATCH", "Opening WhatsApp with your prepared message.")
                }
                val uri = Uri.parse(NexarvisPluginUriBuilder.buildWhatsAppUri(phone, msg))
                val intent = Intent(Intent.ACTION_VIEW, uri).apply {
                    if (plugin.isInstalled) setPackage(plugin.packageName)
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                launchIntentSafe(
                    intent,
                    "WHATSAPP LINK",
                    "WhatsApp chat prepared${if (phone.isNotBlank()) " for $phone" else ""}."
                )
            }
        }
    }

    private fun executeDialer(params: Map<String, String>): NexarvisPluginExecResult {
        val phone = params["phone"].orEmpty().trim()
        if (phone.isBlank()) {
            return NexarvisPluginExecResult(false, "MISSING NUMBER", "Please specify a phone number to dial.")
        }
        val intent = Intent(Intent.ACTION_DIAL, Uri.parse(NexarvisPluginUriBuilder.buildDialUri(phone)))
        return launchIntentSafe(intent, "DIALER READY", "Phone dialer primed for $phone.")
    }

    private fun executeSms(params: Map<String, String>): NexarvisPluginExecResult {
        val phone = params["phone"].orEmpty().trim()
        val msg = params["message"].orEmpty().trim()
        val intent = Intent(Intent.ACTION_SENDTO, Uri.parse(NexarvisPluginUriBuilder.buildSmsUri(phone))).apply {
            if (msg.isNotBlank()) putExtra("sms_body", msg)
        }
        return launchIntentSafe(
            intent,
            "SMS PREPARED",
            "SMS composer opened${if (phone.isNotBlank()) " for $phone" else ""}."
        )
    }

    private fun executeTelegram(
        plugin: NexarvisAppPlugin,
        actionId: String,
        params: Map<String, String>
    ): NexarvisPluginExecResult {
        return when (actionId) {
            "launch" -> launchAppPlugin(plugin)
            "open_handle" -> {
                val handle = params["username"].orEmpty().trim()
                val uri = Uri.parse(NexarvisPluginUriBuilder.buildTelegramHandleUri(handle))
                launchViewUri(uri, "TELEGRAM LINK", "Opening Telegram handle @$handle.")
            }
            else -> {
                val msg = params["message"].orEmpty().ifBlank { "Update from NEXARVIS" }
                val sendIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT, msg)
                    if (plugin.isInstalled) setPackage(plugin.packageName)
                }
                launchIntentSafe(sendIntent, "TELEGRAM SHARE", "Dispatched text to Telegram.")
            }
        }
    }

    private fun executeEmail(params: Map<String, String>): NexarvisPluginExecResult {
        val to = params["to"].orEmpty().trim()
        val subject = params["subject"].orEmpty().ifBlank { "NEXARVIS Dispatch" }
        val body = params["body"].orEmpty()
        val intent = Intent(Intent.ACTION_SENDTO).apply {
            data = Uri.parse("mailto:")
            if (to.isNotBlank()) putExtra(Intent.EXTRA_EMAIL, arrayOf(to))
            putExtra(Intent.EXTRA_SUBJECT, subject)
            putExtra(Intent.EXTRA_TEXT, body)
        }
        return launchIntentSafe(
            intent,
            "EMAIL DRAFT",
            "Email draft prepared${if (to.isNotBlank()) " for $to" else ""}."
        )
    }

    private fun executeYouTube(
        plugin: NexarvisAppPlugin,
        actionId: String,
        params: Map<String, String>
    ): NexarvisPluginExecResult {
        if (actionId == "launch") return launchAppPlugin(plugin)
        val query = params["query"].orEmpty().trim()
        if (query.isBlank()) return launchAppPlugin(plugin)
        val uri = Uri.parse(NexarvisPluginUriBuilder.buildYouTubeSearchUri(query))
        return launchViewUri(uri, "YOUTUBE SEARCH", "Searching YouTube for \"$query\".")
    }

    private fun executeSpotify(
        plugin: NexarvisAppPlugin,
        actionId: String,
        params: Map<String, String>
    ): NexarvisPluginExecResult {
        if (actionId == "launch") return launchAppPlugin(plugin)
        val query = params["query"].orEmpty().trim()
        if (query.isBlank()) return launchAppPlugin(plugin)
        val intent = Intent(MediaStore.INTENT_ACTION_MEDIA_PLAY_FROM_SEARCH).apply {
            putExtra(android.app.SearchManager.QUERY, query)
            if (plugin.isInstalled) setPackage(plugin.packageName)
        }
        val launched = launchIntentSafe(intent, "SPOTIFY PLAY", "Requested Spotify playback for \"$query\".")
        if (launched.success) return launched
        val fallbackUri = Uri.parse("https://open.spotify.com/search/${URLEncoder.encode(query, "UTF-8")}")
        return launchViewUri(fallbackUri, "SPOTIFY WEB", "Opened Spotify search for \"$query\".")
    }

    private fun executeInstagram(
        plugin: NexarvisAppPlugin,
        actionId: String,
        params: Map<String, String>
    ): NexarvisPluginExecResult {
        if (actionId == "launch") return launchAppPlugin(plugin)
        val handle = params["username"].orEmpty().trim().removePrefix("@")
        if (handle.isBlank()) return launchAppPlugin(plugin)
        val uri = Uri.parse("https://instagram.com/$handle")
        return launchViewUri(uri, "INSTAGRAM LINK", "Opening Instagram profile @$handle.")
    }

    private fun executeMaps(actionId: String, params: Map<String, String>): NexarvisPluginExecResult {
        return if (actionId == "search_nearby") {
            val q = params["query"].orEmpty().ifBlank { "coffee" }
            launchViewUri(Uri.parse(NexarvisPluginUriBuilder.buildMapsSearchUri(q)), "MAPS RADAR", "Scanning Maps for nearby \"$q\".")
        } else {
            val dest = params["destination"].orEmpty().ifBlank { params["query"].orEmpty() }
            if (dest.isBlank()) {
                return NexarvisPluginExecResult(false, "MISSING DESTINATION", "Specify a destination address or landmark.")
            }
            launchViewUri(
                Uri.parse(NexarvisPluginUriBuilder.buildMapsNavigationUri(dest)),
                "GPS NAVIGATION",
                "Turn-by-turn navigation plotted for $dest."
            )
        }
    }

    private fun executeCalendar(params: Map<String, String>): NexarvisPluginExecResult {
        val title = params["title"].orEmpty().ifBlank { "NEXARVIS Mission Event" }
        val location = params["location"].orEmpty()
        val intent = Intent(Intent.ACTION_INSERT).apply {
            data = CalendarContract.Events.CONTENT_URI
            putExtra(CalendarContract.Events.TITLE, title)
            if (location.isNotBlank()) putExtra(CalendarContract.Events.EVENT_LOCATION, location)
        }
        return launchIntentSafe(intent, "CALENDAR EVENT", "Calendar entry prepared: \"$title\".")
    }

    private fun executeWebBrowser(params: Map<String, String>): NexarvisPluginExecResult {
        val q = params["query"].orEmpty().trim()
        if (q.isBlank()) {
            return launchViewUri(Uri.parse("https://www.google.com"), "WEB BROWSER", "Web browser opened.")
        }
        val uri = Uri.parse(NexarvisPluginUriBuilder.buildWebUri(q))
        return launchViewUri(uri, "WEB UPLINK", "Opening browser uplink for \"$q\".")
    }

    private fun executeSettings(actionId: String): NexarvisPluginExecResult {
        when (actionId) {
            "wifi" -> deviceControlManager.openWifiSettings()
            "bluetooth" -> deviceControlManager.openBluetoothSettings()
            "display" -> deviceControlManager.openDisplaySettings()
            "sound" -> deviceControlManager.openSoundSettings()
            "battery" -> deviceControlManager.openBatterySaverSettings()
            else -> deviceControlManager.openSystemSettings(Settings.ACTION_SETTINGS)
        }
        return NexarvisPluginExecResult(true, "SETTINGS: ${actionId.uppercase(Locale.US)}", "Opened Android $actionId settings.")
    }

    private suspend fun executeWebhook(params: Map<String, String>): NexarvisPluginExecResult {
        val url = params["url"].orEmpty().trim()
        val payload = params["payload"].orEmpty().ifBlank { "{\"source\":\"NEXARVIS\"}" }
        if (!url.startsWith("http://") && !url.startsWith("https://")) {
            return NexarvisPluginExecResult(false, "INVALID URL", "Webhook URL must start with http:// or https://.")
        }
        val result = deviceControlManager.sendSmartDeviceWebhook(url = url, method = "POST", payloadJson = payload)
        return result.fold(
            onSuccess = { NexarvisPluginExecResult(true, "WEBHOOK SENT", "Smart device webhook executed: $it") },
            onFailure = { NexarvisPluginExecResult(false, "WEBHOOK ERROR", "Webhook failed: ${it.message}") }
        )
    }

    private fun executeGenericAppPlugin(
        plugin: NexarvisAppPlugin,
        actionId: String,
        params: Map<String, String>
    ): NexarvisPluginExecResult {
        return when (actionId) {
            "app_settings" -> {
                deviceControlManager.openAppDetailsSettings(plugin.packageName)
                NexarvisPluginExecResult(true, "APP INFO", "Opened Android settings for ${plugin.name}.")
            }
            "share_text" -> {
                val msg = params["message"].orEmpty().ifBlank { "Dispatched from NEXARVIS" }
                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT, msg)
                    setPackage(plugin.packageName)
                }
                val direct = launchIntentSafe(shareIntent, "SHARED TO APP", "Dispatched payload to ${plugin.name}.")
                if (direct.success) direct else launchAppPlugin(plugin)
            }
            else -> launchAppPlugin(plugin)
        }
    }

    private fun launchAppPlugin(plugin: NexarvisAppPlugin): NexarvisPluginExecResult {
        if (plugin.packageName.isBlank()) {
            return NexarvisPluginExecResult(false, "NO PACKAGE", "${plugin.name} has no launchable package.")
        }
        val ok = deviceControlManager.launchAppByPackage(plugin.packageName)
        return if (ok) {
            NexarvisPluginExecResult(true, "PLUGIN LAUNCHED", "Launched ${plugin.name}.")
        } else {
            NexarvisPluginExecResult(false, "NOT INSTALLED", "${plugin.name} is not installed on this device.")
        }
    }

    private fun launchViewUri(uri: Uri, badge: String, successMessage: String): NexarvisPluginExecResult {
        val intent = Intent(Intent.ACTION_VIEW, uri)
        return launchIntentSafe(intent, badge, successMessage)
    }

    private fun launchIntentSafe(intent: Intent, badge: String, successMessage: String): NexarvisPluginExecResult {
        return try {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
            NexarvisPluginExecResult(true, badge, successMessage)
        } catch (_: Exception) {
            NexarvisPluginExecResult(false, "NO HANDLER", "No app on this device could handle that plugin action.")
        }
    }

    companion object {
        private const val PREFS_NAME = "nexarvis_plugin_prefs"
        private const val KEY_ENABLED_PREFIX = "plugin_enabled_"
    }
}
