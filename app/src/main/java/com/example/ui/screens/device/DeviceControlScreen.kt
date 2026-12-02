package com.example.ui.screens.device

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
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
import androidx.compose.material.icons.filled.AltRoute
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.Bluetooth
import androidx.compose.material.icons.filled.BrightnessMedium
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Devices
import androidx.compose.material.icons.filled.FlashlightOff
import androidx.compose.material.icons.filled.FlashlightOn
import androidx.compose.material.icons.filled.Launch
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.filled.Power
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Sensors
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material.icons.filled.VolumeDown
import androidx.compose.material.icons.filled.VolumeMute
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.service.DeviceControlManager
import com.example.service.MasterDeviceMode
import com.example.ui.theme.FuturisticGoldPrimary
import com.example.ui.theme.PrimaryIndigo
import com.example.ui.theme.SecondaryCyan
import com.example.ui.theme.JetBrainsMonoFontFamily
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun DeviceControlScreen(
    deviceControlManager: DeviceControlManager,
    onBack: () -> Unit,
    onNavigateToAutomation: () -> Unit
) {
    BackHandler { onBack() }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val isFlashlightOn by deviceControlManager.isFlashlightOn.collectAsStateWithLifecycle()
    val isStrobeActive by deviceControlManager.isStrobeActive.collectAsStateWithLifecycle()
    val isKeepScreenAwake by deviceControlManager.isKeepScreenAwake.collectAsStateWithLifecycle()
    val currentMode by deviceControlManager.currentMode.collectAsStateWithLifecycle()
    val batteryStatus by deviceControlManager.batteryStatus.collectAsStateWithLifecycle()
    val memoryStatus by deviceControlManager.memoryStatus.collectAsStateWithLifecycle()
    val volumeStatus by deviceControlManager.volumeStatus.collectAsStateWithLifecycle()

    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Overview & Telemetry", "Hardware Controls", "Sound & Mixer", "Installed Apps", "IoT & Remote Link")

    // Installed apps search
    var appSearchQuery by remember { mutableStateOf("") }
    var installedApps by remember { mutableStateOf(emptyList<com.example.service.InstalledAppItem>()) }
    var isLoadingApps by remember { mutableStateOf(false) }

    // IoT Webhook inputs
    var iotWebhookUrl by remember { mutableStateOf("http://192.168.1.100/api/toggle") }
    var iotMethod by remember { mutableStateOf("POST") }
    var iotPayload by remember { mutableStateOf("{\"device\": \"living_room_light\", \"state\": \"toggle\"}") }
    var iotResponseText by remember { mutableStateOf("") }
    var isSendingIot by remember { mutableStateOf(false) }

    // Auto-refresh telemetry periodically
    LaunchedEffect(Unit) {
        deviceControlManager.refreshAllTelemetry()
        installedApps = deviceControlManager.getInstalledApps(60)
        while (true) {
            delay(3000)
            deviceControlManager.refreshAllTelemetry()
        }
    }

    Scaffold(
        containerColor = Color(0xFF090D16),
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "WHOLE DEVICE CONTROLLER",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White,
                                letterSpacing = 1.sp
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(PrimaryIndigo.copy(alpha = 0.3f))
                                    .border(0.8.dp, SecondaryCyan, RoundedCornerShape(4.dp))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "ROOT CONTROL",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = SecondaryCyan
                                )
                            }
                        }
                        Text(
                            text = "Centralized system automation, hardware toggles & telemetry",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.Gray,
                            fontSize = 10.sp
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("device_control_back_btn")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                actions = {
                    IconButton(
                        onClick = {
                            deviceControlManager.refreshAllTelemetry()
                            Toast.makeText(context, "Telemetry updated", Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier.testTag("device_refresh_telemetry_btn")
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = "Refresh", tint = SecondaryCyan)
                    }

                    OutlinedButton(
                        onClick = onNavigateToAutomation,
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = FuturisticGoldPrimary),
                        border = BorderStroke(1.dp, FuturisticGoldPrimary),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        modifier = Modifier.padding(end = 8.dp).testTag("device_goto_automation_btn")
                    ) {
                        Icon(Icons.Default.AltRoute, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Work Studio", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF0D1322))
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Master Modes Strip
            MasterModesBar(
                currentMode = currentMode,
                onModeSelected = { mode ->
                    deviceControlManager.applyMasterMode(mode)
                    Toast.makeText(context, "Applied ${mode.name.replace("_", " ")} Mode", Toast.LENGTH_SHORT).show()
                }
            )

            // Tabs
            ScrollableTabRow(
                selectedTabIndex = selectedTab,
                containerColor = Color(0xFF0B101E),
                contentColor = SecondaryCyan,
                edgePadding = 12.dp,
                indicator = { tabPositions ->
                    if (selectedTab < tabPositions.size) {
                        TabRowDefaults.SecondaryIndicator(
                            Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                            color = SecondaryCyan
                        )
                    }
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

            // Tab Content
            Box(modifier = Modifier.fillMaxSize().padding(14.dp)) {
                when (selectedTab) {
                    0 -> OverviewAndTelemetryTab(
                        batteryStatus = batteryStatus,
                        memoryStatus = memoryStatus,
                        onOptimizeRam = {
                            val msg = deviceControlManager.optimizeRamAndCache()
                            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                        },
                        deviceControlManager = deviceControlManager
                    )
                    1 -> HardwareControlsTab(
                        isFlashlightOn = isFlashlightOn,
                        isStrobeActive = isStrobeActive,
                        isKeepScreenAwake = isKeepScreenAwake,
                        onToggleFlashlight = { deviceControlManager.toggleFlashlight() },
                        onToggleStrobe = { deviceControlManager.toggleStrobe() },
                        onToggleKeepAwake = { deviceControlManager.toggleKeepScreenAwake() },
                        onVibrate = { pattern -> deviceControlManager.vibratePattern(pattern) },
                        deviceControlManager = deviceControlManager
                    )
                    2 -> SoundAndMixerTab(
                        volumeStatus = volumeStatus,
                        onSetMedia = { deviceControlManager.setMediaVolumePercent(it) },
                        onSetRing = { deviceControlManager.setRingVolumePercent(it) },
                        onSetAlarm = { deviceControlManager.setAlarmVolumePercent(it) },
                        onMuteAll = { deviceControlManager.muteAllAudio() },
                        onMaxAll = { deviceControlManager.maxAllAudio() },
                        onOpenSoundSettings = { deviceControlManager.openSoundSettings() }
                    )
                    3 -> InstalledAppsTab(
                        apps = installedApps,
                        searchQuery = appSearchQuery,
                        onSearchChange = { appSearchQuery = it },
                        onLaunchApp = { pkg ->
                            val ok = deviceControlManager.launchAppByPackage(pkg)
                            if (!ok) Toast.makeText(context, "Could not launch $pkg", Toast.LENGTH_SHORT).show()
                        },
                        onOpenAppSettings = { pkg -> deviceControlManager.openAppDetailsSettings(pkg) },
                        onRefreshApps = {
                            installedApps = deviceControlManager.getInstalledApps(80)
                        }
                    )
                    4 -> IotAndRemoteLinkTab(
                        webhookUrl = iotWebhookUrl,
                        onWebhookUrlChange = { iotWebhookUrl = it },
                        method = iotMethod,
                        onMethodChange = { iotMethod = it },
                        payload = iotPayload,
                        onPayloadChange = { iotPayload = it },
                        responseText = iotResponseText,
                        isSending = isSendingIot,
                        onSend = {
                            scope.launch {
                                isSendingIot = true
                                val res = deviceControlManager.sendSmartDeviceWebhook(iotWebhookUrl, iotMethod, iotPayload)
                                isSendingIot = false
                                iotResponseText = if (res.isSuccess) {
                                    "✓ ${res.getOrNull()}"
                                } else {
                                    "❌ Error: ${res.exceptionOrNull()?.message}"
                                }
                            }
                        },
                        deviceControlManager = deviceControlManager
                    )
                }
            }
        }
    }
}

@Composable
private fun MasterModesBar(
    currentMode: MasterDeviceMode,
    onModeSelected: (MasterDeviceMode) -> Unit
) {
    val modes = listOf(
        Triple(MasterDeviceMode.NORMAL, "Normal", Icons.Default.Settings),
        Triple(MasterDeviceMode.TURBO_GAMING, "Turbo Max", Icons.Default.Speed),
        Triple(MasterDeviceMode.SUPER_BATTERY_SAVER, "Power Saver", Icons.Default.BatteryChargingFull),
        Triple(MasterDeviceMode.NIGHT_LOCKDOWN, "Night Lock", Icons.Default.DarkMode),
        Triple(MasterDeviceMode.MEETING_FOCUS, "Meeting Mute", Icons.Default.NotificationsOff),
        Triple(MasterDeviceMode.EMERGENCY_SOS, "SOS Beacon", Icons.Default.Warning)
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFF0E1526))
            .padding(vertical = 10.dp, horizontal = 12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Security, contentDescription = null, tint = FuturisticGoldPrimary, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("MASTER SYSTEM PROFILES", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            modes.forEach { (mode, label, icon) ->
                val isSelected = currentMode == mode
                val bg = if (isSelected) PrimaryIndigo else Color(0xFF162137)
                val border = if (isSelected) SecondaryCyan else Color(0xFF24324D)
                val tint = if (isSelected) Color.White else Color.LightGray

                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(bg)
                        .border(1.dp, border, RoundedCornerShape(8.dp))
                        .clickable { onModeSelected(mode) }
                        .padding(horizontal = 12.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(label, fontSize = 11.sp, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal, color = tint)
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun OverviewAndTelemetryTab(
    batteryStatus: com.example.service.DeviceBatteryStatus,
    memoryStatus: com.example.service.DeviceMemoryStatus,
    onOptimizeRam: () -> Unit,
    deviceControlManager: DeviceControlManager
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Battery Telemetry HUD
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
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF10B981).copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.BatteryChargingFull, contentDescription = null, tint = Color(0xFF10B981), modifier = Modifier.size(20.dp))
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text("BATTERY TELEMETRY", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White)
                            Text(batteryStatus.chargingSource, fontSize = 11.sp, color = Color.Gray)
                        }
                    }

                    Text(
                        text = "${batteryStatus.level}%",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (batteryStatus.level > 20) Color(0xFF10B981) else Color(0xFFEF4444)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))
                LinearProgressIndicator(
                    progress = { batteryStatus.level / 100f },
                    modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                    color = if (batteryStatus.level > 20) Color(0xFF10B981) else Color(0xFFEF4444),
                    trackColor = Color(0xFF1E293B)
                )

                Spacer(modifier = Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    TelemetryMiniStat("Temperature", "${batteryStatus.temperatureCelsius}°C")
                    TelemetryMiniStat("Voltage", "${batteryStatus.voltageMv} mV")
                    TelemetryMiniStat("Health", batteryStatus.health)
                }

                Spacer(modifier = Modifier.height(10.dp))
                OutlinedButton(
                    onClick = { deviceControlManager.openBatterySaverSettings() },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF10B981)),
                    border = BorderStroke(1.dp, Color(0xFF10B981))
                ) {
                    Icon(Icons.Default.Power, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Open Android Battery Settings", fontSize = 12.sp)
                }
            }
        }

        // RAM & Storage Telemetry HUD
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
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(PrimaryIndigo.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Memory, contentDescription = null, tint = SecondaryCyan, modifier = Modifier.size(20.dp))
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text("MEMORY & CACHE HUD", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White)
                            Text("Active Heap & Virtual Storage", fontSize = 11.sp, color = Color.Gray)
                        }
                    }

                    Text(
                        text = "${memoryStatus.ramUsagePercent}% RAM",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = SecondaryCyan
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))
                LinearProgressIndicator(
                    progress = { memoryStatus.ramUsagePercent / 100f },
                    modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                    color = SecondaryCyan,
                    trackColor = Color(0xFF1E293B)
                )

                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    TelemetryMiniStat("Free RAM", String.format(java.util.Locale.US, "%.1f GB", memoryStatus.availableRamGb))
                    TelemetryMiniStat("Total RAM", String.format(java.util.Locale.US, "%.1f GB", memoryStatus.totalRamGb))
                    TelemetryMiniStat("Free Disk", String.format(java.util.Locale.US, "%.1f GB", memoryStatus.freeStorageGb))
                }

                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = onOptimizeRam,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryIndigo),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Icon(Icons.Default.CleaningServices, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Clean Cache & Optimize RAM Heap", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Quick System Settings Launchers Strip
        Text("SYSTEM SETTINGS SHORTCUTS", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            SystemShortcutChip("Wi-Fi Settings", Icons.Default.Wifi) { deviceControlManager.openWifiSettings() }
            SystemShortcutChip("Bluetooth", Icons.Default.Bluetooth) { deviceControlManager.openBluetoothSettings() }
            SystemShortcutChip("Display & Brightness", Icons.Default.BrightnessMedium) { deviceControlManager.openDisplaySettings() }
            SystemShortcutChip("Sounds & Haptics", Icons.Default.VolumeUp) { deviceControlManager.openSoundSettings() }
            SystemShortcutChip("Do Not Disturb", Icons.Default.NotificationsOff) { deviceControlManager.openNotificationSettings() }
            SystemShortcutChip("Accessibility", Icons.Default.Sensors) { deviceControlManager.openAccessibilitySettings() }
        }
    }
}

@Composable
private fun TelemetryMiniStat(title: String, value: String) {
    Column {
        Text(title, fontSize = 10.sp, color = Color.Gray)
        Text(value, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White)
    }
}

@Composable
private fun SystemShortcutChip(title: String, icon: ImageVector, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(Color(0xFF141D30))
            .border(1.dp, Color(0xFF223150), RoundedCornerShape(8.dp))
            .clickable { onClick() }
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = SecondaryCyan, modifier = Modifier.size(14.dp))
        Spacer(modifier = Modifier.width(6.dp))
        Text(title, fontSize = 11.sp, color = Color.White)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun HardwareControlsTab(
    isFlashlightOn: Boolean,
    isStrobeActive: Boolean,
    isKeepScreenAwake: Boolean,
    onToggleFlashlight: () -> Unit,
    onToggleStrobe: () -> Unit,
    onToggleKeepAwake: () -> Unit,
    onVibrate: (DeviceControlManager.VibrationType) -> Unit,
    deviceControlManager: DeviceControlManager
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Flashlight & Torch Card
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
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(if (isFlashlightOn || isStrobeActive) FuturisticGoldPrimary.copy(alpha = 0.2f) else Color(0xFF1E293B)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                if (isFlashlightOn || isStrobeActive) Icons.Default.FlashlightOn else Icons.Default.FlashlightOff,
                                contentDescription = null,
                                tint = if (isFlashlightOn || isStrobeActive) FuturisticGoldPrimary else Color.Gray,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text("FLASHLIGHT / TORCH", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White)
                            Text(if (isStrobeActive) "SOS Strobe Mode Active" else if (isFlashlightOn) "Torch ON" else "Torch OFF", fontSize = 11.sp, color = Color.Gray)
                        }
                    }

                    Switch(
                        checked = isFlashlightOn,
                        onCheckedChange = { onToggleFlashlight() },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = FuturisticGoldPrimary,
                            checkedTrackColor = FuturisticGoldPrimary.copy(alpha = 0.4f)
                        )
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = onToggleFlashlight,
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isFlashlightOn) FuturisticGoldPrimary else Color(0xFF1E293B)
                        ),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(if (isFlashlightOn) "Turn Torch OFF" else "Turn Torch ON", fontSize = 11.sp, color = if (isFlashlightOn) Color.Black else Color.White)
                    }

                    OutlinedButton(
                        onClick = onToggleStrobe,
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = if (isStrobeActive) Color(0xFFEF4444) else SecondaryCyan
                        ),
                        border = BorderStroke(1.dp, if (isStrobeActive) Color(0xFFEF4444) else SecondaryCyan),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(if (isStrobeActive) "Stop SOS Strobe" else "Start SOS Strobe", fontSize = 11.sp)
                    }
                }
            }
        }

        // Display & WakeLock Card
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
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(if (isKeepScreenAwake) SecondaryCyan.copy(alpha = 0.2f) else Color(0xFF1E293B)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.BrightnessMedium, contentDescription = null, tint = if (isKeepScreenAwake) SecondaryCyan else Color.Gray, modifier = Modifier.size(20.dp))
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text("KEEP SCREEN AWAKE", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White)
                            Text(if (isKeepScreenAwake) "WakeLock Active (Screen will stay on)" else "Normal system screen timeout", fontSize = 11.sp, color = Color.Gray)
                        }
                    }

                    Switch(
                        checked = isKeepScreenAwake,
                        onCheckedChange = { onToggleKeepAwake() },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = SecondaryCyan,
                            checkedTrackColor = SecondaryCyan.copy(alpha = 0.4f)
                        )
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))
                OutlinedButton(
                    onClick = { deviceControlManager.openDisplaySettings() },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                    border = BorderStroke(1.dp, Color(0xFF374151))
                ) {
                    Text("Open Android Display & Timeout Settings", fontSize = 11.sp)
                }
            }
        }

        // Haptic Vibration Engine Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF111827)),
            border = BorderStroke(1.dp, Color(0xFF1F2937))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF8B5CF6).copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Vibration, contentDescription = null, tint = Color(0xFF8B5CF6), modifier = Modifier.size(20.dp))
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text("HAPTIC MOTOR CONTROLLER", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        Text("Test tactile waveform feedback patterns", fontSize = 11.sp, color = Color.Gray)
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
                val vibrationPatterns = listOf(
                    Pair("Light Tick (30ms)", DeviceControlManager.VibrationType.LIGHT_TICK),
                    Pair("Double Pulse", DeviceControlManager.VibrationType.DOUBLE_PULSE),
                    Pair("Heavy Click (90ms)", DeviceControlManager.VibrationType.HEAVY_CLICK),
                    Pair("Warning Strum", DeviceControlManager.VibrationType.WARNING_STRUM),
                    Pair("SOS Morse Sequence", DeviceControlManager.VibrationType.SOS_PATTERN)
                )

                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    vibrationPatterns.forEach { (label, pattern) ->
                        OutlinedButton(
                            onClick = { onVibrate(pattern) },
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, Color(0xFF8B5CF6).copy(alpha = 0.6f)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF8B5CF6)),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Icon(Icons.Default.Vibration, contentDescription = null, modifier = Modifier.size(13.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(label, fontSize = 11.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SoundAndMixerTab(
    volumeStatus: com.example.service.DeviceVolumeStatus,
    onSetMedia: (Int) -> Unit,
    onSetRing: (Int) -> Unit,
    onSetAlarm: (Int) -> Unit,
    onMuteAll: () -> Unit,
    onMaxAll: () -> Unit,
    onOpenSoundSettings: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Master Mute / Max Actions
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Button(
                onClick = onMuteAll,
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFDC2626)),
                shape = RoundedCornerShape(10.dp)
            ) {
                Icon(Icons.Default.VolumeMute, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Mute All Audio", fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }

            Button(
                onClick = onMaxAll,
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981)),
                shape = RoundedCornerShape(10.dp)
            ) {
                Icon(Icons.Default.VolumeUp, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Max All Volume", fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }

        // Sliders Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF111827)),
            border = BorderStroke(1.dp, Color(0xFF1F2937))
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                VolumeSliderItem(
                    title = "Media Volume",
                    currentValue = volumeStatus.mediaVolume,
                    maxValue = volumeStatus.maxMediaVolume,
                    onValueChange = onSetMedia
                )

                VolumeSliderItem(
                    title = "Ringtone & Alerts",
                    currentValue = volumeStatus.ringVolume,
                    maxValue = volumeStatus.maxRingVolume,
                    onValueChange = onSetRing
                )

                VolumeSliderItem(
                    title = "Alarm Clock Volume",
                    currentValue = volumeStatus.alarmVolume,
                    maxValue = volumeStatus.maxAlarmVolume,
                    onValueChange = onSetAlarm
                )

                OutlinedButton(
                    onClick = onOpenSoundSettings,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                    border = BorderStroke(1.dp, Color(0xFF374151))
                ) {
                    Text("Open Android Audio & Vibration Settings", fontSize = 11.sp)
                }
            }
        }
    }
}

@Composable
private fun VolumeSliderItem(
    title: String,
    currentValue: Int,
    maxValue: Int,
    onValueChange: (Int) -> Unit
) {
    val pct = if (maxValue > 0) ((currentValue.toFloat() / maxValue) * 100).toInt() else 0
    var localPct by remember(currentValue, maxValue) { mutableIntStateOf(pct) }

    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(title, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
            Text("$localPct%", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = SecondaryCyan)
        }

        Slider(
            value = localPct.toFloat(),
            onValueChange = {
                localPct = it.toInt()
                onValueChange(it.toInt())
            },
            valueRange = 0f..100f,
            colors = SliderDefaults.colors(
                thumbColor = SecondaryCyan,
                activeTrackColor = PrimaryIndigo,
                inactiveTrackColor = Color(0xFF1E293B)
            )
        )
    }
}

@Composable
private fun InstalledAppsTab(
    apps: List<com.example.service.InstalledAppItem>,
    searchQuery: String,
    onSearchChange: (String) -> Unit,
    onLaunchApp: (String) -> Unit,
    onOpenAppSettings: (String) -> Unit,
    onRefreshApps: () -> Unit
) {
    val filtered = remember(apps, searchQuery) {
        if (searchQuery.isBlank()) apps else apps.filter {
            it.appName.contains(searchQuery, ignoreCase = true) ||
                    it.packageName.contains(searchQuery, ignoreCase = true)
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchChange,
                placeholder = { Text("Search installed applications...", fontSize = 12.sp, color = Color.Gray) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = Color.Gray) },
                modifier = Modifier.weight(1f),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = SecondaryCyan,
                    unfocusedBorderColor = Color(0xFF2D3748)
                )
            )

            IconButton(onClick = onRefreshApps) {
                Icon(Icons.Default.Refresh, contentDescription = "Refresh", tint = SecondaryCyan)
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
        Text("FOUND ${filtered.size} APPS ON DEVICE", fontSize = 10.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(8.dp))

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(filtered) { app ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF111827)),
                    border = BorderStroke(1.dp, Color(0xFF1F2937))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(app.appName, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White)
                            Text(app.packageName, fontSize = 10.sp, color = Color.Gray, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            OutlinedButton(
                                onClick = { onOpenAppSettings(app.packageName) },
                                shape = RoundedCornerShape(6.dp),
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.Gray),
                                border = BorderStroke(1.dp, Color(0xFF374151))
                            ) {
                                Text("Info", fontSize = 10.sp)
                            }

                            Button(
                                onClick = { onLaunchApp(app.packageName) },
                                shape = RoundedCornerShape(6.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = PrimaryIndigo)
                            ) {
                                Icon(Icons.Default.Launch, contentDescription = null, modifier = Modifier.size(12.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Launch", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun IotAndRemoteLinkTab(
    webhookUrl: String,
    onWebhookUrlChange: (String) -> Unit,
    method: String,
    onMethodChange: (String) -> Unit,
    payload: String,
    onPayloadChange: (String) -> Unit,
    responseText: String,
    isSending: Boolean,
    onSend: () -> Unit,
    deviceControlManager: DeviceControlManager
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Connected Devices Bridge Info
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF111827)),
            border = BorderStroke(1.dp, Color(0xFF1F2937))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(SecondaryCyan.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Devices, contentDescription = null, tint = SecondaryCyan, modifier = Modifier.size(20.dp))
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text("SMART HOME & IOT BRIDGE", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        Text("Control Home Assistant, ESP32, Tasmota, Shelly & LAN Devices", fontSize = 11.sp, color = Color.Gray)
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
                Text("DISPATCH COMMAND / WEBHOOK", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.LightGray)
                Spacer(modifier = Modifier.height(6.dp))

                OutlinedTextField(
                    value = webhookUrl,
                    onValueChange = onWebhookUrlChange,
                    label = { Text("Webhook URL / LAN IP") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = SecondaryCyan,
                        unfocusedBorderColor = Color(0xFF2D3748)
                    )
                )

                Spacer(modifier = Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("POST", "GET").forEach { m ->
                        FilterChip(
                            selected = method == m,
                            onClick = { onMethodChange(m) },
                            label = { Text(m, fontSize = 11.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = PrimaryIndigo,
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = payload,
                    onValueChange = onPayloadChange,
                    label = { Text("JSON Payload") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 3,
                    maxLines = 5,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = SecondaryCyan,
                        unfocusedBorderColor = Color(0xFF2D3748)
                    )
                )

                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = onSend,
                    enabled = !isSending && webhookUrl.isNotBlank(),
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryIndigo),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    if (isSending) {
                        Text("Dispatching...", fontSize = 12.sp)
                    } else {
                        Icon(Icons.Default.Launch, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Send Command to Device", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }

                if (responseText.isNotBlank()) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFF090E18))
                            .border(1.dp, Color(0xFF1E293B), RoundedCornerShape(8.dp))
                            .padding(10.dp)
                    ) {
                        Text(
                            text = responseText,
                            fontSize = 11.sp,
                            fontFamily = JetBrainsMonoFontFamily,
                            color = Color(0xFF10B981)
                        )
                    }
                }
            }
        }
    }
}
