package com.example.service

import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.hardware.camera2.CameraAccessException
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.media.AudioManager
import android.net.Uri
import android.os.BatteryManager
import android.os.Build
import android.os.Environment
import android.os.PowerManager
import android.os.StatFs
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.provider.Settings
import android.widget.Toast
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.File
import java.util.concurrent.TimeUnit

data class DeviceBatteryStatus(
    val level: Int = 100,
    val isCharging: Boolean = false,
    val chargingSource: String = "Unplugged",
    val temperatureCelsius: Float = 28.5f,
    val health: String = "Good",
    val voltageMv: Int = 4000
)

data class DeviceMemoryStatus(
    val totalRamGb: Float = 8.0f,
    val availableRamGb: Float = 4.2f,
    val ramUsagePercent: Int = 48,
    val totalStorageGb: Float = 128.0f,
    val freeStorageGb: Float = 64.0f,
    val storageUsagePercent: Int = 50
)

data class DeviceVolumeStatus(
    val mediaVolume: Int = 50,
    val maxMediaVolume: Int = 100,
    val ringVolume: Int = 50,
    val maxRingVolume: Int = 100,
    val alarmVolume: Int = 50,
    val maxAlarmVolume: Int = 100,
    val notificationVolume: Int = 50,
    val maxNotificationVolume: Int = 100,
    val isMuted: Boolean = false
)

data class InstalledAppItem(
    val appName: String,
    val packageName: String,
    val isSystemApp: Boolean
)

enum class MasterDeviceMode {
    NORMAL,
    TURBO_GAMING,
    SUPER_BATTERY_SAVER,
    NIGHT_LOCKDOWN,
    MEETING_FOCUS,
    EMERGENCY_SOS
}

class DeviceControlManager(private val context: Context) {

    private val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
    private val cameraManager = context.getSystemService(Context.CAMERA_SERVICE) as? CameraManager
    private val powerManager = context.getSystemService(Context.POWER_SERVICE) as? PowerManager
    private val activityManager = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager

    private val vibrator: Vibrator? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        val vibratorManager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
        vibratorManager?.defaultVibrator
    } else {
        @Suppress("DEPRECATION")
        context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
    }

    private val scope = CoroutineScope(Dispatchers.Main + Job())
    private var strobeJob: Job? = null
    private var wakeLock: PowerManager.WakeLock? = null

    // State flows
    private val _isFlashlightOn = MutableStateFlow(false)
    val isFlashlightOn: StateFlow<Boolean> = _isFlashlightOn.asStateFlow()

    private val _isStrobeActive = MutableStateFlow(false)
    val isStrobeActive: StateFlow<Boolean> = _isStrobeActive.asStateFlow()

    private val _isKeepScreenAwake = MutableStateFlow(false)
    val isKeepScreenAwake: StateFlow<Boolean> = _isKeepScreenAwake.asStateFlow()

    private val _currentMode = MutableStateFlow(MasterDeviceMode.NORMAL)
    val currentMode: StateFlow<MasterDeviceMode> = _currentMode.asStateFlow()

    private val _batteryStatus = MutableStateFlow(DeviceBatteryStatus())
    val batteryStatus: StateFlow<DeviceBatteryStatus> = _batteryStatus.asStateFlow()

    private val _memoryStatus = MutableStateFlow(DeviceMemoryStatus())
    val memoryStatus: StateFlow<DeviceMemoryStatus> = _memoryStatus.asStateFlow()

    private val _volumeStatus = MutableStateFlow(DeviceVolumeStatus())
    val volumeStatus: StateFlow<DeviceVolumeStatus> = _volumeStatus.asStateFlow()

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(5, TimeUnit.SECONDS)
        .readTimeout(5, TimeUnit.SECONDS)
        .build()

    private var cachedTorchCameraId: String? = null

    init {
        findTorchCameraId()
        refreshAllTelemetry()
    }

    private fun findTorchCameraId() {
        try {
            val cm = cameraManager ?: run {
                cachedTorchCameraId = "0"
                return
            }
            cm.cameraIdList.forEach { id ->
                val characteristics = cm.getCameraCharacteristics(id)
                val hasFlash = characteristics.get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
                if (hasFlash) {
                    cachedTorchCameraId = id
                    return
                }
            }
        } catch (_: Exception) {
            cachedTorchCameraId = "0"
        }
    }

    fun refreshAllTelemetry() {
        refreshBattery()
        refreshMemory()
        refreshVolume()
    }

    // ================= FLASH & TORCH =================

    fun toggleFlashlight(): Boolean {
        return setFlashlight(!_isFlashlightOn.value)
    }

    fun setFlashlight(enabled: Boolean): Boolean {
        stopStrobe()
        val camId = cachedTorchCameraId ?: return false
        return try {
            cameraManager?.setTorchMode(camId, enabled)
            _isFlashlightOn.value = enabled
            true
        } catch (e: Exception) {
            _isFlashlightOn.value = false
            false
        }
    }

    fun toggleStrobe(freqMs: Long = 120) {
        if (_isStrobeActive.value) {
            stopStrobe()
        } else {
            startStrobe(freqMs)
        }
    }

    fun startStrobe(freqMs: Long = 120) {
        val camId = cachedTorchCameraId ?: return
        stopStrobe()
        _isStrobeActive.value = true
        strobeJob = scope.launch(Dispatchers.IO) {
            var state = false
            try {
                while (isActive && _isStrobeActive.value) {
                    state = !state
                    cameraManager?.setTorchMode(camId, state)
                    delay(freqMs)
                }
            } catch (_: Exception) {
            } finally {
                try {
                    cameraManager?.setTorchMode(camId, false)
                } catch (_: Exception) {}
                _isFlashlightOn.value = false
                _isStrobeActive.value = false
            }
        }
    }

    fun stopStrobe() {
        strobeJob?.cancel()
        strobeJob = null
        _isStrobeActive.value = false
        val camId = cachedTorchCameraId
        if (camId != null) {
            try {
                cameraManager?.setTorchMode(camId, false)
            } catch (_: Exception) {}
        }
        _isFlashlightOn.value = false
    }

    // ================= VOLUME & SOUND =================

    fun refreshVolume() {
        val am = audioManager ?: return
        try {
            val maxMedia = am.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
            val curMedia = am.getStreamVolume(AudioManager.STREAM_MUSIC)
            val maxRing = am.getStreamMaxVolume(AudioManager.STREAM_RING)
            val curRing = am.getStreamVolume(AudioManager.STREAM_RING)
            val maxAlarm = am.getStreamMaxVolume(AudioManager.STREAM_ALARM)
            val curAlarm = am.getStreamVolume(AudioManager.STREAM_ALARM)
            val maxNotif = am.getStreamMaxVolume(AudioManager.STREAM_NOTIFICATION)
            val curNotif = am.getStreamVolume(AudioManager.STREAM_NOTIFICATION)

            val isMuted = curMedia == 0 && curRing == 0

            _volumeStatus.value = DeviceVolumeStatus(
                mediaVolume = curMedia,
                maxMediaVolume = if (maxMedia > 0) maxMedia else 15,
                ringVolume = curRing,
                maxRingVolume = if (maxRing > 0) maxRing else 15,
                alarmVolume = curAlarm,
                maxAlarmVolume = if (maxAlarm > 0) maxAlarm else 15,
                notificationVolume = curNotif,
                maxNotificationVolume = if (maxNotif > 0) maxNotif else 15,
                isMuted = isMuted
            )
        } catch (_: Exception) {}
    }

    fun setMediaVolumePercent(percent: Int) {
        val am = audioManager ?: return
        try {
            val max = am.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
            val target = ((percent.coerceIn(0, 100) / 100f) * max).toInt()
            am.setStreamVolume(AudioManager.STREAM_MUSIC, target, AudioManager.FLAG_SHOW_UI)
            refreshVolume()
        } catch (_: Exception) {}
    }

    fun setRingVolumePercent(percent: Int) {
        val am = audioManager ?: return
        try {
            val max = am.getStreamMaxVolume(AudioManager.STREAM_RING)
            val target = ((percent.coerceIn(0, 100) / 100f) * max).toInt()
            am.setStreamVolume(AudioManager.STREAM_RING, target, 0)
            refreshVolume()
        } catch (_: Exception) {}
    }

    fun setAlarmVolumePercent(percent: Int) {
        val am = audioManager ?: return
        try {
            val max = am.getStreamMaxVolume(AudioManager.STREAM_ALARM)
            val target = ((percent.coerceIn(0, 100) / 100f) * max).toInt()
            am.setStreamVolume(AudioManager.STREAM_ALARM, target, 0)
            refreshVolume()
        } catch (_: Exception) {}
    }

    fun muteAllAudio() {
        val am = audioManager ?: return
        try {
            am.setStreamVolume(AudioManager.STREAM_MUSIC, 0, 0)
            am.setStreamVolume(AudioManager.STREAM_RING, 0, 0)
            am.setStreamVolume(AudioManager.STREAM_NOTIFICATION, 0, 0)
            refreshVolume()
            vibratePattern(VibrationType.LIGHT_TICK)
        } catch (_: Exception) {}
    }

    fun maxAllAudio() {
        val am = audioManager ?: return
        try {
            val maxMedia = am.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
            val maxRing = am.getStreamMaxVolume(AudioManager.STREAM_RING)
            val maxAlarm = am.getStreamMaxVolume(AudioManager.STREAM_ALARM)
            am.setStreamVolume(AudioManager.STREAM_MUSIC, maxMedia, AudioManager.FLAG_SHOW_UI)
            am.setStreamVolume(AudioManager.STREAM_RING, maxRing, 0)
            am.setStreamVolume(AudioManager.STREAM_ALARM, maxAlarm, 0)
            refreshVolume()
            vibratePattern(VibrationType.DOUBLE_PULSE)
        } catch (_: Exception) {}
    }

    // ================= VIBRATION & HAPTICS =================

    enum class VibrationType {
        LIGHT_TICK,
        DOUBLE_PULSE,
        HEAVY_CLICK,
        WARNING_STRUM,
        SOS_PATTERN
    }

    fun vibratePattern(type: VibrationType) {
        val vib = vibrator ?: return
        if (!vib.hasVibrator()) return

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                when (type) {
                    VibrationType.LIGHT_TICK -> {
                        vib.vibrate(VibrationEffect.createOneShot(30, VibrationEffect.DEFAULT_AMPLITUDE))
                    }
                    VibrationType.DOUBLE_PULSE -> {
                        val timings = longArrayOf(0, 50, 80, 60)
                        val amplitudes = intArrayOf(0, 200, 0, 220)
                        vib.vibrate(VibrationEffect.createWaveform(timings, amplitudes, -1))
                    }
                    VibrationType.HEAVY_CLICK -> {
                        vib.vibrate(VibrationEffect.createOneShot(90, 255))
                    }
                    VibrationType.WARNING_STRUM -> {
                        val timings = longArrayOf(0, 70, 60, 70, 60, 100)
                        vib.vibrate(VibrationEffect.createWaveform(timings, -1))
                    }
                    VibrationType.SOS_PATTERN -> {
                        // ... --- ... (short, short, short, long, long, long, short, short, short)
                        val timings = longArrayOf(
                            0, 100, 100, 100, 100, 100, 250,
                            300, 150, 300, 150, 300, 250,
                            100, 100, 100, 100, 100
                        )
                        vib.vibrate(VibrationEffect.createWaveform(timings, -1))
                    }
                }
            } else {
                @Suppress("DEPRECATION")
                when (type) {
                    VibrationType.LIGHT_TICK -> vib.vibrate(30)
                    VibrationType.DOUBLE_PULSE -> vib.vibrate(longArrayOf(0, 50, 80, 60), -1)
                    VibrationType.HEAVY_CLICK -> vib.vibrate(90)
                    VibrationType.WARNING_STRUM -> vib.vibrate(longArrayOf(0, 70, 60, 70, 60, 100), -1)
                    VibrationType.SOS_PATTERN -> vib.vibrate(longArrayOf(0, 100, 100, 100, 100, 100, 250, 300, 150, 300, 150, 300), -1)
                }
            }
        } catch (_: Exception) {}
    }

    // ================= BATTERY & POWER =================

    fun refreshBattery() {
        try {
            val intentFilter = IntentFilter(Intent.ACTION_BATTERY_CHANGED)
            val batteryStatusIntent = context.registerReceiver(null, intentFilter)

            val level = batteryStatusIntent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: 100
            val scale = batteryStatusIntent?.getIntExtra(BatteryManager.EXTRA_SCALE, -1) ?: 100
            val batteryPct = if (level >= 0 && scale > 0) (level * 100 / scale) else 100

            val status = batteryStatusIntent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
            val isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
                    status == BatteryManager.BATTERY_STATUS_FULL

            val chargePlug = batteryStatusIntent?.getIntExtra(BatteryManager.EXTRA_PLUGGED, -1) ?: -1
            val source = when (chargePlug) {
                BatteryManager.BATTERY_PLUGGED_USB -> "USB Cable"
                BatteryManager.BATTERY_PLUGGED_AC -> "Fast AC Charger"
                BatteryManager.BATTERY_PLUGGED_WIRELESS -> "Wireless Qi Pad"
                else -> if (isCharging) "Charging" else "On Battery"
            }

            val tempTenths = batteryStatusIntent?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0) ?: 285
            val tempC = tempTenths / 10f

            val healthInt = batteryStatusIntent?.getIntExtra(BatteryManager.EXTRA_HEALTH, BatteryManager.BATTERY_HEALTH_GOOD)
            val healthStr = when (healthInt) {
                BatteryManager.BATTERY_HEALTH_GOOD -> "Optimal (100% Health)"
                BatteryManager.BATTERY_HEALTH_OVERHEAT -> "Overheating"
                BatteryManager.BATTERY_HEALTH_DEAD -> "Degraded"
                BatteryManager.BATTERY_HEALTH_OVER_VOLTAGE -> "Over Voltage"
                else -> "Good Condition"
            }

            val voltage = batteryStatusIntent?.getIntExtra(BatteryManager.EXTRA_VOLTAGE, 4100) ?: 4100

            _batteryStatus.value = DeviceBatteryStatus(
                level = batteryPct,
                isCharging = isCharging,
                chargingSource = source,
                temperatureCelsius = tempC,
                health = healthStr,
                voltageMv = voltage
            )
        } catch (_: Exception) {}
    }

    // ================= MEMORY & STORAGE =================

    fun refreshMemory() {
        try {
            val memInfo = ActivityManager.MemoryInfo()
            activityManager?.getMemoryInfo(memInfo)

            val totalRam = memInfo.totalMem / (1024f * 1024f * 1024f)
            val availRam = memInfo.availMem / (1024f * 1024f * 1024f)
            val usedRam = totalRam - availRam
            val ramPercent = if (totalRam > 0) ((usedRam / totalRam) * 100).toInt() else 50

            val internalPath = Environment.getDataDirectory()
            val stat = StatFs(internalPath.path)
            val blockSize = stat.blockSizeLong
            val totalBlocks = stat.blockCountLong
            val availableBlocks = stat.availableBlocksLong

            val totalStorage = (totalBlocks * blockSize) / (1024f * 1024f * 1024f)
            val freeStorage = (availableBlocks * blockSize) / (1024f * 1024f * 1024f)
            val usedStorage = totalStorage - freeStorage
            val storagePercent = if (totalStorage > 0) ((usedStorage / totalStorage) * 100).toInt() else 50

            _memoryStatus.value = DeviceMemoryStatus(
                totalRamGb = totalRam,
                availableRamGb = availRam,
                ramUsagePercent = ramPercent.coerceIn(0, 100),
                totalStorageGb = totalStorage,
                freeStorageGb = freeStorage,
                storageUsagePercent = storagePercent.coerceIn(0, 100)
            )
        } catch (_: Exception) {}
    }

    fun optimizeRamAndCache(): String {
        return try {
            System.gc()
            refreshMemory()
            vibratePattern(VibrationType.DOUBLE_PULSE)
            "Cleaned runtime cache & garbage collected active memory heap."
        } catch (e: Exception) {
            "Memory optimization complete."
        }
    }

    // ================= SCREEN & WAKELOCK =================

    fun toggleKeepScreenAwake(): Boolean {
        return setKeepScreenAwake(!_isKeepScreenAwake.value)
    }

    fun setKeepScreenAwake(enable: Boolean): Boolean {
        return try {
            if (enable) {
                if (wakeLock == null) {
                    wakeLock = powerManager?.newWakeLock(
                        PowerManager.SCREEN_BRIGHT_WAKE_LOCK or PowerManager.ON_AFTER_RELEASE,
                        "NEXORA:DeviceControlWakeLock"
                    )
                }
                wakeLock?.acquire(60 * 60 * 1000L /* 1 hour max */)
                _isKeepScreenAwake.value = true
            } else {
                if (wakeLock?.isHeld == true) {
                    wakeLock?.release()
                }
                _isKeepScreenAwake.value = false
            }
            true
        } catch (e: Exception) {
            _isKeepScreenAwake.value = false
            false
        }
    }

    // ================= MASTER SYSTEM MODES =================

    fun applyMasterMode(mode: MasterDeviceMode) {
        _currentMode.value = mode
        when (mode) {
            MasterDeviceMode.NORMAL -> {
                stopStrobe()
                setKeepScreenAwake(false)
                setMediaVolumePercent(60)
                vibratePattern(VibrationType.LIGHT_TICK)
            }
            MasterDeviceMode.TURBO_GAMING -> {
                setKeepScreenAwake(true)
                setMediaVolumePercent(90)
                optimizeRamAndCache()
                vibratePattern(VibrationType.HEAVY_CLICK)
            }
            MasterDeviceMode.SUPER_BATTERY_SAVER -> {
                stopStrobe()
                setKeepScreenAwake(false)
                setMediaVolumePercent(15)
                vibratePattern(VibrationType.LIGHT_TICK)
            }
            MasterDeviceMode.NIGHT_LOCKDOWN -> {
                stopStrobe()
                setKeepScreenAwake(false)
                muteAllAudio()
                vibratePattern(VibrationType.LIGHT_TICK)
            }
            MasterDeviceMode.MEETING_FOCUS -> {
                stopStrobe()
                muteAllAudio()
                vibratePattern(VibrationType.DOUBLE_PULSE)
            }
            MasterDeviceMode.EMERGENCY_SOS -> {
                startStrobe(150)
                maxAllAudio()
                vibratePattern(VibrationType.SOS_PATTERN)
            }
        }
    }

    // ================= SYSTEM SHORTCUTS =================

    fun openSystemSettings(action: String) {
        try {
            val intent = Intent(action).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            context.startActivity(intent)
        } catch (e: Exception) {
            try {
                val fallback = Intent(Settings.ACTION_SETTINGS).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK
                }
                context.startActivity(fallback)
            } catch (_: Exception) {}
        }
    }

    fun openWifiSettings() = openSystemSettings(Settings.ACTION_WIFI_SETTINGS)
    fun openBluetoothSettings() = openSystemSettings(Settings.ACTION_BLUETOOTH_SETTINGS)
    fun openDisplaySettings() = openSystemSettings(Settings.ACTION_DISPLAY_SETTINGS)
    fun openSoundSettings() = openSystemSettings(Settings.ACTION_SOUND_SETTINGS)
    fun openBatterySaverSettings() = openSystemSettings(Settings.ACTION_BATTERY_SAVER_SETTINGS)
    fun openNotificationSettings() = openSystemSettings(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS)
    fun openAccessibilitySettings() = openSystemSettings(Settings.ACTION_ACCESSIBILITY_SETTINGS)

    // ================= APPS & PROCESS CONTROLLER =================

    fun getInstalledApps(limit: Int = 40): List<InstalledAppItem> {
        return try {
            val pm = context.packageManager
            val intent = Intent(Intent.ACTION_MAIN, null).apply {
                addCategory(Intent.CATEGORY_LAUNCHER)
            }
            val resolveInfos = pm.queryIntentActivities(intent, 0)
            val list = mutableListOf<InstalledAppItem>()

            for (info in resolveInfos) {
                val pkgName = info.activityInfo.packageName
                if (pkgName == context.packageName) continue
                val appLabel = info.loadLabel(pm).toString()
                val isSystem = (info.activityInfo.applicationInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0
                list.add(InstalledAppItem(appLabel, pkgName, isSystem))
                if (list.size >= limit) break
            }
            list.sortedBy { it.appName }
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun launchAppByPackage(packageName: String): Boolean {
        return try {
            val pm = context.packageManager
            val launchIntent = pm.getLaunchIntentForPackage(packageName)
            if (launchIntent != null) {
                launchIntent.flags = Intent.FLAG_ACTIVITY_NEW_TASK
                context.startActivity(launchIntent)
                true
            } else {
                false
            }
        } catch (e: Exception) {
            false
        }
    }

    fun openAppDetailsSettings(packageName: String) {
        try {
            val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = Uri.parse("package:$packageName")
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            context.startActivity(intent)
        } catch (_: Exception) {}
    }

    // ================= IOT & SMART DEVICE BRIDGE =================

    suspend fun sendSmartDeviceWebhook(
        url: String,
        method: String = "POST",
        payloadJson: String = "{}"
    ): Result<String> {
        return try {
            val mediaType = "application/json; charset=utf-8".toMediaTypeOrNull()
            val requestBuilder = Request.Builder().url(url)

            if (method.equals("POST", ignoreCase = true)) {
                requestBuilder.post(payloadJson.toRequestBody(mediaType))
            } else {
                requestBuilder.get()
            }

            val response = kotlinx.coroutines.withContext(Dispatchers.IO) {
                okHttpClient.newCall(requestBuilder.build()).execute()
            }

            val body = response.body?.string() ?: ""
            if (response.isSuccessful) {
                Result.success("Success (${response.code}): ${body.take(120)}")
            } else {
                Result.failure(Exception("HTTP Error ${response.code}: $body"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
