package com.example.ui.components

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.notification.StudyReminderScheduler
import com.example.notification.StudyReminderSettings
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.DarkSurfaceVariant
import com.example.ui.theme.FuturisticCyanAccent
import com.example.ui.theme.FuturisticGoldDark
import com.example.ui.theme.FuturisticGoldLight
import com.example.ui.theme.FuturisticGoldPrimary
import com.example.ui.theme.SecondaryCyan
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DailyStudyReminderCard(
    modifier: Modifier = Modifier,
    activeSubject: String = "",
    onReminderChanged: () -> Unit = {}
) {
    val context = LocalContext.current

    var settings by remember { mutableStateOf(StudyReminderScheduler.getSettings(context)) }
    var hasNotificationPermission by remember {
        mutableStateOf(
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED
            } else {
                true
            }
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        hasNotificationPermission = isGranted
        if (isGranted) {
            Toast.makeText(context, "Notifications enabled! Daily study alarms are active.", Toast.LENGTH_SHORT).show()
            StudyReminderScheduler.saveSettings(
                context = context,
                isEnabled = true,
                hour = settings.hour,
                minute = settings.minute,
                tone = settings.tone,
                customTopic = settings.customTopic
            )
            settings = StudyReminderScheduler.getSettings(context)
            onReminderChanged()
        } else {
            Toast.makeText(context, "Permission denied. Study reminders won't be able to alert you.", Toast.LENGTH_LONG).show()
        }
    }

    var showCustomTimeDialog by remember { mutableStateOf(false) }
    var nextScheduledText by remember { mutableStateOf(StudyReminderScheduler.getNextScheduledTimeFormatted(context)) }

    // Quick Time Presets
    val timePresets = remember {
        listOf(
            Triple("08:00 AM", 8, 0),
            Triple("01:30 PM", 13, 30),
            Triple("07:00 PM", 19, 0),
            Triple("09:30 PM", 21, 30)
        )
    }

    // Tone Options
    val toneOptions = remember {
        listOf(
            Triple("ROADMAP_PROGRESS", "Learning Roadmaps", Icons.Default.Map),
            Triple("STREAK_BUILDER", "Daily Streak", Icons.Default.LocalFireDepartment),
            Triple("SOCRATIC_CHALLENGE", "Socratic Query", Icons.Default.Psychology),
            Triple("EXAM_PREP", "Vault Revision", Icons.Default.MenuBook)
        )
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("daily_study_reminder_card"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = DarkSurface),
        border = BorderStroke(
            1.5.dp,
            Brush.horizontalGradient(
                listOf(
                    if (settings.isEnabled) FuturisticGoldPrimary else Color.DarkGray,
                    if (settings.isEnabled) SecondaryCyan else Color.Gray.copy(alpha = 0.4f)
                )
            )
        )
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header Row with Toggle Switch
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                if (settings.isEnabled) {
                                    Brush.linearGradient(listOf(FuturisticGoldPrimary, FuturisticGoldDark))
                                } else {
                                    Brush.linearGradient(listOf(Color(0xFF2A2D3A), Color(0xFF1E202B)))
                                }
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (settings.isEnabled) Icons.Default.NotificationsActive else Icons.Default.NotificationsOff,
                            contentDescription = "Notification Icon",
                            tint = if (settings.isEnabled) Color.Black else Color.Gray,
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column {
                        Text(
                            text = "Daily Study Reminders",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = Color.White
                        )
                        Text(
                            text = if (settings.isEnabled) "Automated daily notification alarm" else "Disabled • Tap switch to activate",
                            fontSize = 11.5.sp,
                            color = if (settings.isEnabled) FuturisticGoldLight else Color.Gray
                        )
                    }
                }

                Switch(
                    checked = settings.isEnabled,
                    onCheckedChange = { isChecked ->
                        if (isChecked && !hasNotificationPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        } else {
                            StudyReminderScheduler.saveSettings(
                                context = context,
                                isEnabled = isChecked,
                                hour = settings.hour,
                                minute = settings.minute,
                                tone = settings.tone,
                                customTopic = if (activeSubject.isNotBlank() && settings.customTopic.isBlank()) activeSubject else settings.customTopic
                            )
                            settings = StudyReminderScheduler.getSettings(context)
                            nextScheduledText = StudyReminderScheduler.getNextScheduledTimeFormatted(context)
                            onReminderChanged()
                        }
                    },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.Black,
                        checkedTrackColor = FuturisticGoldPrimary,
                        uncheckedThumbColor = Color.Gray,
                        uncheckedTrackColor = Color(0xFF1B2233)
                    ),
                    modifier = Modifier.testTag("study_reminder_master_switch")
                )
            }

            // Android 13 Permission Warning Banner if missing
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !hasNotificationPermission) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFFEAB308).copy(alpha = 0.15f),
                    border = BorderStroke(1.dp, Color(0xFFEAB308).copy(alpha = 0.5f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Notification Permission Needed",
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = Color(0xFFFDE047)
                            )
                            Text(
                                text = "Allow notifications so Nexora can alert you at your scheduled study time.",
                                fontSize = 10.5.sp,
                                color = Color.LightGray
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = {
                                permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            },
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFFEAB308),
                                contentColor = Color.Black
                            ),
                            contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text("Grant", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // Settings Controls (Visible when Enabled)
            AnimatedVisibility(
                visible = settings.isEnabled,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {

                    // Next Trigger Info Pill
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = Color(0xFF131826),
                        border = BorderStroke(1.dp, SecondaryCyan.copy(alpha = 0.35f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFF10B981))
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Next Study Alert:",
                                    fontSize = 11.5.sp,
                                    color = Color.LightGray
                                )
                            }
                            Text(
                                text = nextScheduledText,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = SecondaryCyan
                            )
                        }
                    }

                    // Scheduled Time Selection Section
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Reminder Time",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White
                            )

                            // Custom Time Button
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .clickable { showCustomTimeDialog = true }
                                    .padding(horizontal = 6.dp, vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Edit,
                                    contentDescription = "Custom Time",
                                    tint = FuturisticGoldPrimary,
                                    modifier = Modifier.size(13.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "Custom Time",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = FuturisticGoldPrimary
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        // Quick Preset Time Chips
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            timePresets.forEach { (label, h, m) ->
                                val isSelected = settings.hour == h && settings.minute == m
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (isSelected) FuturisticGoldPrimary.copy(alpha = 0.25f) else Color(0xFF1E2538),
                                    border = BorderStroke(
                                        1.dp,
                                        if (isSelected) FuturisticGoldPrimary else Color.DarkGray.copy(alpha = 0.5f)
                                    ),
                                    modifier = Modifier
                                        .clickable {
                                            StudyReminderScheduler.saveSettings(
                                                context = context,
                                                isEnabled = true,
                                                hour = h,
                                                minute = m,
                                                tone = settings.tone,
                                                customTopic = settings.customTopic
                                            )
                                            settings = StudyReminderScheduler.getSettings(context)
                                            nextScheduledText = StudyReminderScheduler.getNextScheduledTimeFormatted(context)
                                            onReminderChanged()
                                        }
                                        .testTag("time_preset_${h}_${m}")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.AccessTime,
                                            contentDescription = null,
                                            tint = if (isSelected) FuturisticGoldPrimary else Color.Gray,
                                            modifier = Modifier.size(13.dp)
                                        )
                                        Spacer(modifier = Modifier.width(5.dp))
                                        Text(
                                            text = label,
                                            fontSize = 11.5.sp,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                            color = if (isSelected) FuturisticGoldLight else Color.White
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Reminder Focus / Motivational Theme Section
                    Column {
                        Text(
                            text = "Reminder Focus & Notification Style",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            toneOptions.forEach { (id, label, icon) ->
                                val isSelected = settings.tone == id
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (isSelected) SecondaryCyan.copy(alpha = 0.22f) else Color(0xFF1E2538),
                                    border = BorderStroke(
                                        1.dp,
                                        if (isSelected) SecondaryCyan else Color.DarkGray.copy(alpha = 0.5f)
                                    ),
                                    modifier = Modifier
                                        .clickable {
                                            StudyReminderScheduler.saveSettings(
                                                context = context,
                                                isEnabled = true,
                                                hour = settings.hour,
                                                minute = settings.minute,
                                                tone = id,
                                                customTopic = settings.customTopic
                                            )
                                            settings = StudyReminderScheduler.getSettings(context)
                                            onReminderChanged()
                                        }
                                        .testTag("tone_chip_$id")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = icon,
                                            contentDescription = null,
                                            tint = if (isSelected) SecondaryCyan else Color.Gray,
                                            modifier = Modifier.size(13.dp)
                                        )
                                        Spacer(modifier = Modifier.width(5.dp))
                                        Text(
                                            text = label,
                                            fontSize = 11.sp,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                            color = if (isSelected) SecondaryCyan else Color.LightGray
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Test Notification & Instant Trigger Actions
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !hasNotificationPermission) {
                                    permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                } else {
                                    StudyReminderScheduler.triggerImmediateTest(
                                        context = context,
                                        customTopic = if (activeSubject.isNotBlank()) activeSubject else settings.customTopic
                                    )
                                    Toast.makeText(context, "Notification sent! Check your notification tray.", Toast.LENGTH_SHORT).show()
                                }
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF1E2538),
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, FuturisticGoldPrimary.copy(alpha = 0.5f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("test_study_reminder_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Notifications,
                                contentDescription = null,
                                tint = FuturisticGoldPrimary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Send Instant Test Notification",
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = FuturisticGoldLight
                            )
                        }
                    }
                }
            }
        }
    }

    // Custom Time Picker Dialog
    if (showCustomTimeDialog) {
        CustomTimePickerDialog(
            initialHour = settings.hour,
            initialMinute = settings.minute,
            onDismiss = { showCustomTimeDialog = false },
            onTimeSelected = { h, m ->
                StudyReminderScheduler.saveSettings(
                    context = context,
                    isEnabled = true,
                    hour = h,
                    minute = m,
                    tone = settings.tone,
                    customTopic = settings.customTopic
                )
                settings = StudyReminderScheduler.getSettings(context)
                nextScheduledText = StudyReminderScheduler.getNextScheduledTimeFormatted(context)
                showCustomTimeDialog = false
                onReminderChanged()
                Toast.makeText(context, "Reminder time updated to $h:${String.format(Locale.getDefault(), "%02d", m)}", Toast.LENGTH_SHORT).show()
            }
        )
    }
}

@Composable
fun CustomTimePickerDialog(
    initialHour: Int,
    initialMinute: Int,
    onDismiss: () -> Unit,
    onTimeSelected: (hour: Int, minute: Int) -> Unit
) {
    val isInitiallyPm = initialHour >= 12
    var currentAmPm by remember { mutableStateOf(if (isInitiallyPm) "PM" else "AM") }
    var displayHour12 by remember {
        mutableIntStateOf(
            if (initialHour == 0) 12 else if (initialHour > 12) initialHour - 12 else initialHour
        )
    }
    var selectedMinute by remember { mutableIntStateOf(initialMinute) }

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            Button(
                onClick = {
                    val final24Hour = when {
                        currentAmPm == "AM" && displayHour12 == 12 -> 0
                        currentAmPm == "PM" && displayHour12 == 12 -> 12
                        currentAmPm == "PM" -> displayHour12 + 12
                        else -> displayHour12
                    }
                    onTimeSelected(final24Hour, selectedMinute)
                },
                colors = ButtonDefaults.buttonColors(containerColor = FuturisticGoldPrimary, contentColor = Color.Black),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text("Set Daily Alarm", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = Color.LightGray)
            }
        },
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Alarm, contentDescription = null, tint = FuturisticGoldPrimary, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Set Daily Reminder Time", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color.White)
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Time Display Box
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color(0xFF131826),
                    border = BorderStroke(1.5.dp, FuturisticGoldPrimary),
                    modifier = Modifier.padding(vertical = 4.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = String.format(Locale.getDefault(), "%02d:%02d", displayHour12, selectedMinute),
                            fontSize = 32.sp,
                            fontWeight = FontWeight.Bold,
                            color = FuturisticGoldLight
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = SecondaryCyan.copy(alpha = 0.25f)
                        ) {
                            Text(
                                text = currentAmPm,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 14.sp,
                                color = SecondaryCyan,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }

                // Hour Stepper / Selector
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Hour (1-12):", fontSize = 13.sp, color = Color.White, fontWeight = FontWeight.SemiBold)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = {
                                displayHour12 = if (displayHour12 <= 1) 12 else displayHour12 - 1
                            }
                        ) {
                            Text("-", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = FuturisticGoldPrimary)
                        }
                        Text(
                            text = "$displayHour12",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            modifier = Modifier.width(30.dp),
                            textAlign = TextAlign.Center
                        )
                        IconButton(
                            onClick = {
                                displayHour12 = if (displayHour12 >= 12) 1 else displayHour12 + 1
                            }
                        ) {
                            Text("+", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = FuturisticGoldPrimary)
                        }
                    }
                }

                // Minute Stepper / Selector
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Minute (00-55):", fontSize = 13.sp, color = Color.White, fontWeight = FontWeight.SemiBold)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = {
                                selectedMinute = if (selectedMinute <= 0) 55 else selectedMinute - 5
                            }
                        ) {
                            Text("-", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = SecondaryCyan)
                        }
                        Text(
                            text = String.format(Locale.getDefault(), "%02d", selectedMinute),
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            modifier = Modifier.width(34.dp),
                            textAlign = TextAlign.Center
                        )
                        IconButton(
                            onClick = {
                                selectedMinute = if (selectedMinute >= 55) 0 else selectedMinute + 5
                            }
                        ) {
                            Text("+", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = SecondaryCyan)
                        }
                    }
                }

                // AM / PM Selector Chips
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    listOf("AM", "PM").forEach { period ->
                        val isCurrent = currentAmPm == period
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (isCurrent) FuturisticGoldPrimary else Color(0xFF1E2538),
                            modifier = Modifier
                                .padding(horizontal = 6.dp)
                                .clickable { currentAmPm = period }
                        ) {
                            Text(
                                text = period,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isCurrent) Color.Black else Color.LightGray,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                            )
                        }
                    }
                }
            }
        },
        containerColor = DarkSurface,
        shape = RoundedCornerShape(20.dp)
    )
}
