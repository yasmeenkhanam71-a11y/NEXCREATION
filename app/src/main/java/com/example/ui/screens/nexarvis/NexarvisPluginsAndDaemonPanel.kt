package com.example.ui.screens.nexarvis

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Apps
import androidx.compose.material.icons.outlined.CloudQueue
import androidx.compose.material.icons.outlined.Extension
import androidx.compose.material.icons.outlined.Forum
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.PowerSettingsNew
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.SettingsApplications
import androidx.compose.material.icons.outlined.WorkOutline
import androidx.compose.material3.AlertDialog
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
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.service.NexarvisAppPlugin
import com.example.service.NexarvisBackgroundStatus
import com.example.service.NexarvisPluginAction
import com.example.service.NexarvisPluginCategory
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.SpaceGroteskFontFamily
import com.example.ui.theme.SwissBackground
import com.example.ui.theme.SwissBorder
import com.example.ui.theme.SwissCoral
import com.example.ui.theme.SwissCoralWash
import com.example.ui.theme.SwissEmerald
import com.example.ui.theme.SwissEmeraldWash
import com.example.ui.theme.SwissPrimaryBlue
import com.example.ui.theme.SwissSurface
import com.example.ui.theme.SwissSurfaceSubtle
import com.example.ui.theme.SwissTextMuted
import com.example.ui.theme.SwissTextPrimary
import com.example.ui.theme.SwissTextSecondary
import java.util.Locale

/**
 * Single-surface Background Daemon section.
 * Outer radius 16.dp, inner padding 8.dp/16.dp -> nested elements 8.dp.
 * Zero nested cards; items separated by 1.dp dividers.
 */
@Composable
fun NexarvisBackgroundDaemonCard(
    status: NexarvisBackgroundStatus,
    onStartDaemon: () -> Unit,
    onStopDaemon: () -> Unit,
    onToggleAutoBoot: (Boolean) -> Unit,
    onToggleBgVoiceReply: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = SwissSurface,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, SwissBorder),
        modifier = modifier
            .fillMaxWidth()
            .testTag("nexarvis_daemon_card")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Header + Actionable status
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = "Background service",
                            fontFamily = SpaceGroteskFontFamily,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = SwissTextPrimary
                        )
                        Text(
                            text = if (status.isRunning) {
                                "Active across apps · ${status.commandsExecutedInBackground} commands run"
                            } else {
                                "Standby · runs commands from notification shade"
                            },
                            fontFamily = InterFontFamily,
                            fontSize = 12.5.sp,
                            color = SwissTextSecondary
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    // Actionable status badge only (Live / Offline)
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (status.isRunning) SwissEmeraldWash else SwissSurfaceSubtle)
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(if (status.isRunning) SwissEmerald else SwissTextMuted)
                        )
                        Text(
                            text = if (status.isRunning) "Live" else "Offline",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Medium,
                            color = if (status.isRunning) SwissEmerald else SwissTextSecondary
                        )
                    }
                }

                Text(
                    text = "Keeps NEXARVIS reachable from WhatsApp or any app via a persistent notification with quick command reply, torch, and status.",
                    fontFamily = InterFontFamily,
                    fontSize = 13.sp,
                    lineHeight = 19.sp,
                    color = SwissTextSecondary
                )

                if (status.isRunning && status.lastBackgroundSummary.isNotBlank()) {
                    Text(
                        text = status.lastBackgroundSummary,
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 11.sp,
                        color = SwissTextPrimary,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(SwissBackground)
                            .padding(horizontal = 10.dp, vertical = 8.dp)
                    )
                }

                val btnBg by animateColorAsState(
                    targetValue = if (status.isRunning) SwissCoralWash else SwissPrimaryBlue,
                    animationSpec = tween(180, easing = FastOutSlowInEasing),
                    label = "daemon_btn_bg"
                )
                val btnContent by animateColorAsState(
                    targetValue = if (status.isRunning) SwissCoral else Color.White,
                    animationSpec = tween(180, easing = FastOutSlowInEasing),
                    label = "daemon_btn_fg"
                )

                Button(
                    onClick = { if (status.isRunning) onStopDaemon() else onStartDaemon() },
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = btnBg,
                        contentColor = btnContent
                    ),
                    border = if (status.isRunning) BorderStroke(1.dp, SwissCoral.copy(alpha = 0.35f)) else null,
                    elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp, 0.dp, 0.dp, 0.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("nexarvis_daemon_toggle_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.PowerSettingsNew,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (status.isRunning) "Stop background service" else "Start background service",
                        fontFamily = InterFontFamily,
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            HorizontalDivider(thickness = 1.dp, color = SwissBorder)

            DaemonPreferenceRow(
                title = "Resume after reboot",
                subtitle = "Restart background service automatically on boot",
                checked = status.autoStartOnBoot,
                onCheckedChange = onToggleAutoBoot,
                testTag = "nexarvis_autoboot_switch"
            )

            HorizontalDivider(thickness = 1.dp, color = SwissBorder)

            DaemonPreferenceRow(
                title = "Voice replies in background",
                subtitle = "Speak results when triggered from notifications",
                checked = status.voiceReplyInBackground,
                onCheckedChange = onToggleBgVoiceReply,
                testTag = "nexarvis_bg_voice_switch"
            )
        }
    }
}

@Composable
private fun DaemonPreferenceRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = title,
                fontFamily = InterFontFamily,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = SwissTextPrimary
            )
            Text(
                text = subtitle,
                fontFamily = InterFontFamily,
                fontSize = 12.sp,
                color = SwissTextSecondary
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = SwissPrimaryBlue,
                uncheckedThumbColor = SwissTextSecondary,
                uncheckedTrackColor = SwissSurfaceSubtle,
                uncheckedBorderColor = SwissBorder
            ),
            modifier = Modifier.testTag(testTag)
        )
    }
}

/**
 * Single-surface Universal App & Phone Plugin directory.
 * No cards inside cards: search, category tabs, and plugin rows live in one #FFFFFF surface
 * separated by crisp 1.dp dividers.
 */
@Composable
fun NexarvisPluginDirectorySection(
    plugins: List<NexarvisAppPlugin>,
    totalCount: Int,
    enabledCount: Int,
    searchQuery: String,
    onSearchChange: (String) -> Unit,
    selectedCategory: NexarvisPluginCategory?,
    onSelectCategory: (NexarvisPluginCategory?) -> Unit,
    onRescanApps: () -> Unit,
    onToggleEnabled: (String, Boolean) -> Unit,
    onRunAction: (NexarvisAppPlugin, NexarvisPluginAction) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = SwissSurface,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, SwissBorder),
        modifier = modifier
            .fillMaxWidth()
            .testTag("nexarvis_plugin_directory")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Section header + search + filters (16.dp outer, 8.dp inner radius)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "App & device plugins",
                            fontFamily = SpaceGroteskFontFamily,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = SwissTextPrimary
                        )
                        Text(
                            text = "$enabledCount of $totalCount enabled",
                            fontFamily = InterFontFamily,
                            fontSize = 12.5.sp,
                            color = SwissTextSecondary
                        )
                    }
                    IconButton(
                        onClick = onRescanApps,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("nexarvis_rescan_plugins")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Refresh,
                            contentDescription = "Rescan Installed Device Apps",
                            tint = SwissTextPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchChange,
                    placeholder = {
                        Text(
                            text = "Search WhatsApp, Maps, Spotify, or installed apps",
                            fontFamily = InterFontFamily,
                            fontSize = 13.sp,
                            color = SwissTextMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Outlined.Search,
                            contentDescription = "Search Plugins",
                            tint = SwissTextSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(8.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = SwissPrimaryBlue,
                        unfocusedBorderColor = SwissBorder,
                        focusedContainerColor = SwissBackground,
                        unfocusedContainerColor = SwissBackground,
                        focusedTextColor = SwissTextPrimary,
                        unfocusedTextColor = SwissTextPrimary,
                        cursorColor = SwissPrimaryBlue
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("nexarvis_plugin_search_input")
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PluginCategoryChip(
                        label = "All ($totalCount)",
                        selected = selectedCategory == null,
                        onClick = { onSelectCategory(null) }
                    )
                    NexarvisPluginCategory.entries.forEach { cat ->
                        PluginCategoryChip(
                            label = cat.displayLabel,
                            selected = selectedCategory == cat,
                            onClick = { onSelectCategory(cat) }
                        )
                    }
                }
            }

            HorizontalDivider(thickness = 1.dp, color = SwissBorder)

            if (plugins.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Extension,
                        contentDescription = null,
                        tint = SwissTextMuted,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = "No matching plugins",
                        fontFamily = InterFontFamily,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = SwissTextPrimary
                    )
                    Text(
                        text = "Try another app name or tap refresh to rescan installed apps.",
                        fontFamily = InterFontFamily,
                        fontSize = 12.5.sp,
                        color = SwissTextSecondary
                    )
                }
            } else {
                plugins.forEachIndexed { idx, plugin ->
                    NexarvisPluginRow(
                        plugin = plugin,
                        onToggleEnabled = { onToggleEnabled(plugin.id, it) },
                        onRunAction = { action -> onRunAction(plugin, action) }
                    )
                    if (idx < plugins.lastIndex) {
                        HorizontalDivider(thickness = 1.dp, color = SwissBorder)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun NexarvisPluginRow(
    plugin: NexarvisAppPlugin,
    onToggleEnabled: (Boolean) -> Unit,
    onRunAction: (NexarvisPluginAction) -> Unit
) {
    val icon = categoryIcon(plugin.category)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .testTag("nexarvis_plugin_card_${plugin.id}"),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(SwissBackground),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = plugin.name,
                    tint = if (plugin.isEnabled) SwissTextPrimary else SwissTextMuted,
                    modifier = Modifier.size(18.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = plugin.name,
                        fontFamily = InterFontFamily,
                        fontSize = 14.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (plugin.isEnabled) SwissTextPrimary else SwissTextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (plugin.isInstalled) {
                        Text(
                            text = "Installed",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Medium,
                            color = SwissEmerald
                        )
                    }
                }
                Text(
                    text = plugin.description,
                    fontFamily = InterFontFamily,
                    fontSize = 12.sp,
                    color = SwissTextSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Switch(
                checked = plugin.isEnabled,
                onCheckedChange = onToggleEnabled,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color.White,
                    checkedTrackColor = SwissPrimaryBlue,
                    uncheckedThumbColor = SwissTextSecondary,
                    uncheckedTrackColor = SwissSurfaceSubtle,
                    uncheckedBorderColor = SwissBorder
                ),
                modifier = Modifier.testTag("nexarvis_plugin_switch_${plugin.id}")
            )
        }

        if (plugin.isEnabled && plugin.actions.isNotEmpty()) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                plugin.actions.forEach { action ->
                    OutlinedButton(
                        onClick = { onRunAction(action) },
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, SwissBorder),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = SwissBackground,
                            contentColor = SwissTextPrimary
                        ),
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.PlayArrow,
                            contentDescription = null,
                            tint = SwissTextPrimary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = action.label,
                            fontFamily = InterFontFamily,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PluginCategoryChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val bg by animateColorAsState(
        targetValue = if (selected) SwissPrimaryBlue else SwissBackground,
        animationSpec = tween(180, easing = FastOutSlowInEasing),
        label = "plugin_cat_bg"
    )
    val fg by animateColorAsState(
        targetValue = if (selected) Color.White else SwissTextSecondary,
        animationSpec = tween(180, easing = FastOutSlowInEasing),
        label = "plugin_cat_fg"
    )

    Box(
        modifier = Modifier
            .heightIn(min = 40.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(bg)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            fontFamily = InterFontFamily,
            fontSize = 12.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            color = fg
        )
    }
}

@Composable
fun NexarvisPluginActionDialog(
    plugin: NexarvisAppPlugin,
    action: NexarvisPluginAction,
    onDismiss: () -> Unit,
    onExecute: (Map<String, String>) -> Unit
) {
    val paramValues = remember(plugin.id, action.id) {
        mutableStateMapOf<String, String>().apply {
            action.params.forEach { put(it.key, "") }
        }
    }
    var validationError by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SwissSurface,
        titleContentColor = SwissTextPrimary,
        textContentColor = SwissTextPrimary,
        shape = RoundedCornerShape(16.dp),
        title = {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = plugin.name,
                    fontFamily = InterFontFamily,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = SwissTextSecondary
                )
                Text(
                    text = action.label,
                    fontFamily = SpaceGroteskFontFamily,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = SwissTextPrimary
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = action.description,
                    fontFamily = InterFontFamily,
                    fontSize = 13.sp,
                    color = SwissTextSecondary
                )
                action.params.forEach { param ->
                    OutlinedTextField(
                        value = paramValues[param.key].orEmpty(),
                        onValueChange = {
                            paramValues[param.key] = it
                            validationError = null
                        },
                        label = {
                            Text(
                                text = if (param.required) "${param.label} *" else param.label,
                                fontSize = 12.sp
                            )
                        },
                        placeholder = {
                            Text(
                                text = param.placeholder,
                                color = SwissTextMuted,
                                fontSize = 12.5.sp
                            )
                        },
                        shape = RoundedCornerShape(8.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = SwissPrimaryBlue,
                            unfocusedBorderColor = SwissBorder,
                            focusedContainerColor = SwissBackground,
                            unfocusedContainerColor = SwissBackground,
                            focusedTextColor = SwissTextPrimary,
                            unfocusedTextColor = SwissTextPrimary,
                            focusedLabelColor = SwissPrimaryBlue,
                            unfocusedLabelColor = SwissTextSecondary
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                validationError?.let { err ->
                    Text(
                        text = err,
                        fontFamily = InterFontFamily,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = SwissCoral
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val missing = action.params.firstOrNull { it.required && paramValues[it.key].isNullOrBlank() }
                    if (missing != null) {
                        validationError = "${missing.label} is required."
                    } else {
                        onExecute(paramValues.toMap())
                    }
                },
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = SwissPrimaryBlue,
                    contentColor = Color.White
                ),
                elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp, 0.dp, 0.dp, 0.dp),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("nexarvis_plugin_execute_confirm")
            ) {
                Text(
                    text = "Run action",
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.SemiBold
                )
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text("Cancel", fontFamily = InterFontFamily, color = SwissTextSecondary)
            }
        }
    )
}

private fun categoryIcon(category: NexarvisPluginCategory): ImageVector = when (category) {
    NexarvisPluginCategory.COMMUNICATION -> Icons.Outlined.Forum
    NexarvisPluginCategory.MEDIA -> Icons.Outlined.PlayArrow
    NexarvisPluginCategory.NAVIGATION -> Icons.Outlined.Map
    NexarvisPluginCategory.PRODUCTIVITY -> Icons.Outlined.WorkOutline
    NexarvisPluginCategory.DEVICE_SYSTEM -> Icons.Outlined.SettingsApplications
    NexarvisPluginCategory.SMART_CLOUD -> Icons.Outlined.CloudQueue
    NexarvisPluginCategory.INSTALLED_APP -> Icons.Outlined.Apps
}
