package com.example.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import androidx.core.app.RemoteInput
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.notification.NotificationHelper
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

data class NexarvisBackgroundStatus(
    val isRunning: Boolean = false,
    val autoStartOnBoot: Boolean = false,
    val voiceReplyInBackground: Boolean = true,
    val commandsExecutedInBackground: Int = 0,
    val lastBackgroundSummary: String = "Background daemon offline",
    val activePluginCount: Int = 0,
    val startedAtMillis: Long = 0L
)

data class NexarvisBackgroundEvent(
    val command: String,
    val result: NexarvisExecutionResult
)

/**
 * Shared state hub connecting [NexarvisBackgroundService] with [com.example.ui.viewmodel.NexarvisViewModel].
 */
object NexarvisRuntimeBridge {
    private const val PREFS_NAME = "nexarvis_daemon_prefs"
    private const val KEY_DAEMON_DESIRED = "daemon_desired_running"
    private const val KEY_AUTO_START_BOOT = "daemon_auto_start_boot"
    private const val KEY_BG_VOICE_REPLY = "daemon_bg_voice_reply"

    private val _status = MutableStateFlow(NexarvisBackgroundStatus())
    val status: StateFlow<NexarvisBackgroundStatus> = _status.asStateFlow()

    private val _backgroundEvents = MutableSharedFlow<NexarvisBackgroundEvent>(extraBufferCapacity = 16)
    val backgroundEvents: SharedFlow<NexarvisBackgroundEvent> = _backgroundEvents.asSharedFlow()

    fun loadPreferences(context: Context) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        _status.update {
            it.copy(
                autoStartOnBoot = prefs.getBoolean(KEY_AUTO_START_BOOT, false),
                voiceReplyInBackground = prefs.getBoolean(KEY_BG_VOICE_REPLY, true)
            )
        }
    }

    fun setAutoStartOnBoot(context: Context, enabled: Boolean) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_AUTO_START_BOOT, enabled)
            .apply()
        _status.update { it.copy(autoStartOnBoot = enabled) }
    }

    fun setVoiceReplyInBackground(context: Context, enabled: Boolean) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_BG_VOICE_REPLY, enabled)
            .apply()
        _status.update { it.copy(voiceReplyInBackground = enabled) }
    }

    fun shouldAutoStartOnBoot(context: Context): Boolean {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getBoolean(KEY_AUTO_START_BOOT, false) && prefs.getBoolean(KEY_DAEMON_DESIRED, false)
    }

    internal fun markDesiredRunning(context: Context, running: Boolean) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_DAEMON_DESIRED, running)
            .apply()
    }

    internal fun updateStatus(transform: (NexarvisBackgroundStatus) -> NexarvisBackgroundStatus) {
        _status.update(transform)
    }

    internal fun emitBackgroundEvent(command: String, result: NexarvisExecutionResult) {
        _backgroundEvents.tryEmit(NexarvisBackgroundEvent(command, result))
    }

    fun startDaemon(context: Context) {
        markDesiredRunning(context, true)
        val intent = Intent(context, NexarvisBackgroundService::class.java).apply {
            action = NexarvisBackgroundService.ACTION_START
        }
        ContextCompat.startForegroundService(context, intent)
    }

    fun stopDaemon(context: Context) {
        markDesiredRunning(context, false)
        val intent = Intent(context, NexarvisBackgroundService::class.java).apply {
            action = NexarvisBackgroundService.ACTION_STOP
        }
        context.startService(intent)
    }
}

/**
 * Persistent Play-policy-compliant Android Foreground Service (`dataSync`) that keeps NEXARVIS
 * operational in the background across the device with live telemetry, inline notification commands
 * (`RemoteInput`), one-tap Torch/Diagnostics actions, and universal app plugin execution.
 */
class NexarvisBackgroundService : Service() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private var monitorJob: Job? = null

    private lateinit var deviceControlManager: DeviceControlManager
    private lateinit var automationEngine: AutomationWorkStudioEngine
    private lateinit var pluginRegistry: NexarvisPluginRegistry
    private lateinit var commandEngine: NexarvisCommandEngine
    private lateinit var voiceManager: VoiceManager

    override fun onCreate() {
        super.onCreate()
        NexarvisRuntimeBridge.loadPreferences(applicationContext)
        deviceControlManager = DeviceControlManager(applicationContext)
        automationEngine = AutomationWorkStudioEngine(applicationContext, deviceControlManager, null)
        pluginRegistry = NexarvisPluginRegistry(applicationContext, deviceControlManager)
        commandEngine = NexarvisCommandEngine(
            context = applicationContext,
            deviceControlManager = deviceControlManager,
            automationEngine = automationEngine,
            pluginRegistry = pluginRegistry
        )
        voiceManager = VoiceManager(applicationContext)
        ensureChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_STOP -> {
                stopDaemonCleanly()
                return START_NOT_STICKY
            }
            ACTION_INLINE_COMMAND -> {
                val remoteInput = RemoteInput.getResultsFromIntent(intent)
                val typedCommand = remoteInput?.getCharSequence(KEY_REMOTE_INPUT_COMMAND)?.toString()?.trim()
                startForegroundWithTelemetry("Processing directive…")
                if (!typedCommand.isNullOrBlank()) {
                    handleBackgroundDirective(typedCommand)
                }
                return START_STICKY
            }
            ACTION_TOGGLE_TORCH -> {
                startForegroundWithTelemetry("Toggling illumination…")
                handleBackgroundDirective("flashlight")
                return START_STICKY
            }
            ACTION_RUN_DIAGNOSTICS -> {
                startForegroundWithTelemetry("Running system check…")
                handleBackgroundDirective("status report")
                return START_STICKY
            }
            else -> {
                val telemetry = commandEngine.collectLiveTelemetry()
                val enabledPlugins = pluginRegistry.plugins.value.count { it.isEnabled }
                val summary = formatTelemetrySummary(telemetry, enabledPlugins)
                startForegroundWithTelemetry(summary)
                NexarvisRuntimeBridge.updateStatus {
                    it.copy(
                        isRunning = true,
                        lastBackgroundSummary = summary,
                        activePluginCount = enabledPlugins,
                        startedAtMillis = if (it.startedAtMillis == 0L) System.currentTimeMillis() else it.startedAtMillis
                    )
                }
                startTelemetryMonitorLoop()
                return START_STICKY
            }
        }
    }

    private fun handleBackgroundDirective(command: String) {
        serviceScope.launch {
            val result = commandEngine.executeCommand(rawCommand = command, operatorName = null)
            val telemetry = commandEngine.collectLiveTelemetry()
            val enabledPlugins = pluginRegistry.plugins.value.count { it.isEnabled }
            val notifSummary = "${result.badge}: ${result.displayReply.take(110)}"

            NexarvisRuntimeBridge.updateStatus {
                it.copy(
                    isRunning = true,
                    commandsExecutedInBackground = it.commandsExecutedInBackground + 1,
                    lastBackgroundSummary = notifSummary,
                    activePluginCount = enabledPlugins
                )
            }
            NexarvisRuntimeBridge.emitBackgroundEvent(command, result)

            if (NexarvisRuntimeBridge.status.value.voiceReplyInBackground && result.spokenReply.isNotBlank()) {
                voiceManager.speak(result.spokenReply, pitch = 0.90f, speed = 1.04f)
            }
            updateNotification(
                headline = "NEXARVIS • ${result.badge}",
                body = result.displayReply.take(180),
                telemetryLine = formatTelemetrySummary(telemetry, enabledPlugins)
            )
        }
    }

    private fun startTelemetryMonitorLoop() {
        monitorJob?.cancel()
        monitorJob = serviceScope.launch {
            while (isActive) {
                delay(15_000L)
                val telemetry = commandEngine.collectLiveTelemetry()
                val enabledPlugins = pluginRegistry.plugins.value.count { it.isEnabled }
                val summary = formatTelemetrySummary(telemetry, enabledPlugins)
                NexarvisRuntimeBridge.updateStatus {
                    it.copy(
                        isRunning = true,
                        activePluginCount = enabledPlugins
                    )
                }
                updateNotification(
                    headline = "NEXARVIS Active • ${NexarvisCommandEngine.protocolCallsign(telemetry.activeProtocol)}",
                    body = summary,
                    telemetryLine = "Tap Command to control WhatsApp, apps & device from anywhere"
                )
            }
        }
    }

    private fun startForegroundWithTelemetry(summary: String) {
        val notification = buildNotification(
            headline = "NEXARVIS Background Core Online",
            body = summary,
            telemetryLine = "Ready for inline commands & device plugins"
        )
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            ServiceCompat.startForeground(
                this,
                NOTIFICATION_ID,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC
            )
        } else {
            startForeground(NOTIFICATION_ID, notification)
        }
    }

    private fun updateNotification(headline: String, body: String, telemetryLine: String) {
        try {
            val nm = getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
            nm.notify(NOTIFICATION_ID, buildNotification(headline, body, telemetryLine))
        } catch (_: Exception) {
        }
    }

    private fun buildNotification(headline: String, body: String, telemetryLine: String): Notification {
        val openHudIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(NotificationHelper.EXTRA_NAV_DESTINATION, "nexarvis")
        }
        val openHudPendingIntent = PendingIntent.getActivity(
            this,
            REQ_OPEN_HUD,
            openHudIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Inline RemoteInput action ("Command NEXARVIS" directly from shade over any app)
        val remoteInput = RemoteInput.Builder(KEY_REMOTE_INPUT_COMMAND)
            .setLabel("Command NEXARVIS (e.g. WhatsApp, Torch, Status)...")
            .build()
        val replyIntent = Intent(this, NexarvisBackgroundService::class.java).apply {
            action = ACTION_INLINE_COMMAND
        }
        val replyFlags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_MUTABLE
        } else {
            PendingIntent.FLAG_UPDATE_CURRENT
        }
        val replyPendingIntent = PendingIntent.getService(this, REQ_INLINE_CMD, replyIntent, replyFlags)
        val inlineCommandAction = NotificationCompat.Action.Builder(
            android.R.drawable.ic_btn_speak_now,
            "Command",
            replyPendingIntent
        ).addRemoteInput(remoteInput).build()

        // Torch toggle action
        val torchIntent = Intent(this, NexarvisBackgroundService::class.java).apply {
            action = ACTION_TOGGLE_TORCH
        }
        val torchPendingIntent = PendingIntent.getService(
            this,
            REQ_TORCH,
            torchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Diagnostics action
        val diagIntent = Intent(this, NexarvisBackgroundService::class.java).apply {
            action = ACTION_RUN_DIAGNOSTICS
        }
        val diagPendingIntent = PendingIntent.getService(
            this,
            REQ_DIAG,
            diagIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(headline)
            .setContentText(body)
            .setSubText("NEXARVIS Daemon")
            .setStyle(
                NotificationCompat.BigTextStyle()
                    .bigText("$body\n$telemetryLine")
                    .setBigContentTitle(headline)
            )
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setCategory(NotificationCompat.CATEGORY_SERVICE)
            .setContentIntent(openHudPendingIntent)
            .addAction(inlineCommandAction)
            .addAction(android.R.drawable.ic_menu_compass, "Torch", torchPendingIntent)
            .addAction(android.R.drawable.ic_menu_info_details, "Status", diagPendingIntent)
            .build()
    }

    private fun ensureChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
            val channel = NotificationChannel(
                CHANNEL_ID,
                "NEXARVIS Background Core",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Persistent NEXARVIS tactical HUD telemetry and instant background command relay."
                setShowBadge(false)
            }
            nm.createNotificationChannel(channel)
        }
    }

    private fun stopDaemonCleanly() {
        monitorJob?.cancel()
        monitorJob = null
        NexarvisRuntimeBridge.updateStatus {
            it.copy(
                isRunning = false,
                lastBackgroundSummary = "Background daemon offline",
                startedAtMillis = 0L
            )
        }
        ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    private fun formatTelemetrySummary(t: NexarvisTelemetry, enabledPlugins: Int): String {
        return "Power ${t.batteryLevel}% • RAM ${t.ramUsagePercent}% • ${t.networkStatus} • $enabledPlugins Plugins"
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        monitorJob?.cancel()
        voiceManager.destroy()
        serviceScope.cancel()
        NexarvisRuntimeBridge.updateStatus { it.copy(isRunning = false, startedAtMillis = 0L) }
        super.onDestroy()
    }

    companion object {
        const val CHANNEL_ID = "nexarvis_background_core_channel"
        const val NOTIFICATION_ID = 4099
        const val KEY_REMOTE_INPUT_COMMAND = "nexarvis_inline_command"

        const val ACTION_START = "com.example.nexarvis.ACTION_START"
        const val ACTION_STOP = "com.example.nexarvis.ACTION_STOP"
        const val ACTION_INLINE_COMMAND = "com.example.nexarvis.ACTION_INLINE_COMMAND"
        const val ACTION_TOGGLE_TORCH = "com.example.nexarvis.ACTION_TOGGLE_TORCH"
        const val ACTION_RUN_DIAGNOSTICS = "com.example.nexarvis.ACTION_RUN_DIAGNOSTICS"

        private const val REQ_OPEN_HUD = 4100
        private const val REQ_INLINE_CMD = 4101
        private const val REQ_TORCH = 4102
        private const val REQ_DIAG = 4103
    }
}

/**
 * Restores the NEXARVIS background daemon after device boot if the user opted in.
 */
class NexarvisBootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action ?: return
        if (action == Intent.ACTION_BOOT_COMPLETED || action == Intent.ACTION_MY_PACKAGE_REPLACED) {
            if (NexarvisRuntimeBridge.shouldAutoStartOnBoot(context)) {
                NexarvisRuntimeBridge.startDaemon(context)
            }
        }
    }
}
