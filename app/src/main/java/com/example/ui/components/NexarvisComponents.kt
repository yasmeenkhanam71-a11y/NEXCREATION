package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AccountTree
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.GppGood
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MicOff
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.StopCircle
import androidx.compose.material.icons.rounded.TaskAlt
import androidx.compose.material.icons.rounded.WarningAmber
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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.nexarvis.core.NexarvisActivityItemModel
import com.example.nexarvis.core.NexarvisApprovalRequest
import com.example.nexarvis.core.NexarvisTask
import com.example.nexarvis.core.NexarvisTaskStatus
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.Nexarvis3DBevelBorderGradient
import com.example.ui.theme.Nexarvis3DCardSurfaceGradient
import com.example.ui.theme.Nexarvis3DPrimaryGradient
import com.example.ui.theme.Nexarvis3DWhiteGlowHighlight
import com.example.ui.theme.NexarvisBg
import com.example.ui.theme.NexarvisBorder
import com.example.ui.theme.NexarvisCyan
import com.example.ui.theme.NexarvisError
import com.example.ui.theme.NexarvisMutedText
import com.example.ui.theme.NexarvisPrimaryBlue
import com.example.ui.theme.NexarvisSecondaryText
import com.example.ui.theme.NexarvisSuccess
import com.example.ui.theme.NexarvisSurface
import com.example.ui.theme.NexarvisSurfaceElevated
import com.example.ui.theme.NexarvisViolet
import com.example.ui.theme.NexarvisWarning
import com.example.ui.theme.NexarvisWhiteText
import com.example.ui.theme.SpaceGroteskFontFamily
import com.example.ui.viewmodel.NexarvisCoreState
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class NexarvisNavSection(val label: String, val icon: ImageVector) {
    COMMAND_CENTRE("Command Centre", Icons.Rounded.Dashboard),
    TASKS("Tasks", Icons.Rounded.TaskAlt),
    AUTOMATIONS("Automations", Icons.Rounded.AccountTree),
    CAPABILITIES("Capabilities", Icons.Rounded.Extension),
    MEMORY("Memory", Icons.Rounded.Memory),
    ACTIVITY("Activity", Icons.Rounded.History),
    SETTINGS("Settings", Icons.Rounded.Settings)
}

/**
 * Reusable 3D Dark-Blue Command Bar supporting typed commands, editable speech transcripts,
 * and instant submission to NEXARVIS Core.
 */
@Composable
fun NexarvisCommandBar(
    commandText: String,
    onCommandChange: (String) -> Unit,
    onSubmit: () -> Unit,
    isListening: Boolean,
    isSpeaking: Boolean,
    onVoiceTap: () -> Unit,
    onStopSpeaking: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .shadow(10.dp, RoundedCornerShape(18.dp), spotColor = NexarvisPrimaryBlue)
            .testTag("nexarvis_command_bar"),
        shape = RoundedCornerShape(18.dp),
        color = NexarvisSurface,
        border = BorderStroke(1.2.dp, if (isListening) NexarvisCyan else NexarvisBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Nexarvis3DCardSurfaceGradient)
                .padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                NexarvisVoiceButton(
                    isListening = isListening,
                    isSpeaking = isSpeaking,
                    onVoiceTap = onVoiceTap,
                    onStopSpeaking = onStopSpeaking
                )

                OutlinedTextField(
                    value = commandText,
                    onValueChange = onCommandChange,
                    placeholder = {
                        Text(
                            text = if (isListening) "Listening… review or edit transcript" else "Type or speak a NEXARVIS command…",
                            fontFamily = InterFontFamily,
                            fontSize = 13.5.sp,
                            color = NexarvisMutedText
                        )
                    },
                    singleLine = true,
                    textStyle = androidx.compose.ui.text.TextStyle(
                        fontFamily = InterFontFamily,
                        fontSize = 14.sp,
                        color = NexarvisWhiteText
                    ),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                    keyboardActions = KeyboardActions(onSend = { onSubmit() }),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = NexarvisCyan,
                        unfocusedBorderColor = NexarvisBorder,
                        focusedContainerColor = NexarvisBg,
                        unfocusedContainerColor = NexarvisBg,
                        cursorColor = NexarvisCyan,
                        focusedTextColor = NexarvisWhiteText,
                        unfocusedTextColor = NexarvisWhiteText
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("nexarvis_command_input")
                )

                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .shadow(6.dp, RoundedCornerShape(12.dp), spotColor = NexarvisCyan)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Nexarvis3DPrimaryGradient)
                        .border(1.dp, Color.White.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                        .clickable(onClick = onSubmit)
                        .testTag("nexarvis_send_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Send,
                        contentDescription = "Submit Command",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

/**
 * Push-to-talk and interrupt-speech button with explicit listening/speaking feedback.
 */
@Composable
fun NexarvisVoiceButton(
    isListening: Boolean,
    isSpeaking: Boolean,
    onVoiceTap: () -> Unit,
    onStopSpeaking: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bgBrush = when {
        isListening -> Brush.linearGradient(listOf(NexarvisCyan, NexarvisPrimaryBlue))
        isSpeaking -> Brush.linearGradient(listOf(NexarvisWarning, NexarvisError))
        else -> Brush.linearGradient(listOf(NexarvisSurfaceElevated, NexarvisSurface))
    }
    Box(
        modifier = modifier
            .size(48.dp)
            .shadow(if (isListening || isSpeaking) 8.dp else 4.dp, CircleShape, spotColor = NexarvisCyan)
            .clip(CircleShape)
            .background(bgBrush)
            .border(1.2.dp, if (isListening) Color.White.copy(alpha = 0.7f) else NexarvisBorder, CircleShape)
            .clickable {
                if (isSpeaking) onStopSpeaking() else onVoiceTap()
            }
            .testTag("nexarvis_voice_button"),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = when {
                isSpeaking -> Icons.Rounded.StopCircle
                isListening -> Icons.Rounded.Mic
                else -> Icons.Rounded.MicOff
            },
            contentDescription = when {
                isSpeaking -> "Stop Speaking"
                isListening -> "Stop Listening"
                else -> "Push to Talk"
            },
            tint = if (isListening || isSpeaking) Color.White else NexarvisCyan,
            modifier = Modifier.size(22.dp)
        )
    }
}

/**
 * Live NEXARVIS Status Indicator pill showing real assistant state & telemetry.
 */
@Composable
fun NexarvisStatusIndicator(
    coreState: NexarvisCoreState,
    label: String,
    modifier: Modifier = Modifier
) {
    val dotColor = when (coreState) {
        NexarvisCoreState.STANDBY -> NexarvisSuccess
        NexarvisCoreState.LISTENING -> NexarvisCyan
        NexarvisCoreState.PROCESSING, NexarvisCoreState.EXECUTING -> NexarvisViolet
        NexarvisCoreState.SPEAKING -> NexarvisPrimaryBlue
        NexarvisCoreState.ALERT -> NexarvisError
    }
    Surface(
        modifier = modifier.testTag("nexarvis_status_indicator"),
        shape = RoundedCornerShape(12.dp),
        color = NexarvisSurfaceElevated,
        border = BorderStroke(1.dp, dotColor.copy(alpha = 0.45f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(dotColor)
            )
            Text(
                text = label,
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = NexarvisWhiteText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * 3D Dark-Blue Task Card displaying task plan, step-by-step status, approval/cancel/retry controls.
 */
@Composable
fun NexarvisTaskCard(
    task: NexarvisTask,
    onApprove: (() -> Unit)? = null,
    onCancel: (() -> Unit)? = null,
    onRetry: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val statusColor = when (task.status) {
        NexarvisTaskStatus.COMPLETED -> NexarvisSuccess
        NexarvisTaskStatus.RUNNING, NexarvisTaskStatus.PLANNING -> NexarvisCyan
        NexarvisTaskStatus.AWAITING_APPROVAL -> NexarvisWarning
        NexarvisTaskStatus.FAILED -> NexarvisError
        NexarvisTaskStatus.CANCELLED -> NexarvisMutedText
        NexarvisTaskStatus.QUEUED -> NexarvisPrimaryBlue
    }
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .shadow(8.dp, RoundedCornerShape(16.dp), spotColor = statusColor.copy(alpha = 0.35f))
            .testTag("nexarvis_task_card_${task.taskId}"),
        shape = RoundedCornerShape(16.dp),
        color = NexarvisSurface,
        border = BorderStroke(1.1.dp, statusColor.copy(alpha = 0.45f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Nexarvis3DCardSurfaceGradient)
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = task.request,
                    fontFamily = SpaceGroteskFontFamily,
                    fontSize = 14.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = NexarvisWhiteText,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                QuantumTagPill(text = task.status.name.replace('_', ' '), accentColor = statusColor)
            }

            Text(
                text = "Plan: ${task.planSummary}",
                fontFamily = InterFontFamily,
                fontSize = 12.sp,
                color = NexarvisSecondaryText
            )

            task.steps.forEach { step ->
                val stepTint = when (step.status) {
                    NexarvisTaskStatus.COMPLETED -> NexarvisSuccess
                    NexarvisTaskStatus.AWAITING_APPROVAL -> NexarvisWarning
                    NexarvisTaskStatus.FAILED -> NexarvisError
                    NexarvisTaskStatus.RUNNING -> NexarvisCyan
                    else -> NexarvisMutedText
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = when (step.status) {
                            NexarvisTaskStatus.COMPLETED -> Icons.Rounded.CheckCircle
                            NexarvisTaskStatus.AWAITING_APPROVAL -> Icons.Rounded.WarningAmber
                            NexarvisTaskStatus.FAILED, NexarvisTaskStatus.CANCELLED -> Icons.Rounded.Cancel
                            else -> Icons.Rounded.TaskAlt
                        },
                        contentDescription = null,
                        tint = stepTint,
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = "${step.index + 1}. ${step.title}",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 11.sp,
                        color = NexarvisWhiteText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            if (task.resultSummary.isNotBlank()) {
                Text(
                    text = task.resultSummary,
                    fontFamily = InterFontFamily,
                    fontSize = 12.5.sp,
                    color = NexarvisWhiteText.copy(alpha = 0.92f),
                    lineHeight = 18.sp
                )
            }

            if (task.status == NexarvisTaskStatus.AWAITING_APPROVAL ||
                task.status == NexarvisTaskStatus.RUNNING ||
                task.status == NexarvisTaskStatus.FAILED
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (task.status == NexarvisTaskStatus.AWAITING_APPROVAL && onApprove != null) {
                        Button(
                            onClick = onApprove,
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = NexarvisPrimaryBlue, contentColor = Color.White),
                            modifier = Modifier.heightIn(min = 42.dp)
                        ) {
                            Icon(Icons.Rounded.GppGood, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Approve & Run", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    if (task.status == NexarvisTaskStatus.FAILED && onRetry != null) {
                        OutlinedButton(
                            onClick = onRetry,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, NexarvisCyan),
                            modifier = Modifier.heightIn(min = 42.dp)
                        ) {
                            Icon(Icons.Rounded.Refresh, contentDescription = null, tint = NexarvisCyan, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Retry", color = NexarvisCyan, fontSize = 12.sp)
                        }
                    }
                    if ((task.status == NexarvisTaskStatus.AWAITING_APPROVAL || task.status == NexarvisTaskStatus.RUNNING) && onCancel != null) {
                        OutlinedButton(
                            onClick = onCancel,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, NexarvisError.copy(alpha = 0.65f)),
                            modifier = Modifier.heightIn(min = 42.dp)
                        ) {
                            Icon(Icons.Rounded.Close, contentDescription = null, tint = NexarvisError, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Cancel", color = NexarvisError, fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    }
}

/**
 * 3D Dark-Blue Capability Card with real Material icon, tool count, live metric, and launch action.
 */
@Composable
fun NexarvisCapabilityCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accentColor: Color,
    toolCount: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .shadow(10.dp, RoundedCornerShape(16.dp), spotColor = accentColor.copy(alpha = 0.4f))
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag("nexarvis_capability_${title.lowercase().replace(" ", "_")}"),
        shape = RoundedCornerShape(16.dp),
        color = NexarvisSurface,
        border = BorderStroke(1.1.dp, Nexarvis3DBevelBorderGradient)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Nexarvis3DCardSurfaceGradient)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(26.dp)
                    .background(Nexarvis3DWhiteGlowHighlight)
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .shadow(6.dp, RoundedCornerShape(12.dp), spotColor = accentColor)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Brush.linearGradient(listOf(accentColor, NexarvisPrimaryBlue)))
                        .border(1.dp, Color.White.copy(alpha = 0.35f), RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = Color.White,
                        modifier = Modifier.size(22.dp)
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Text(
                        text = title,
                        fontFamily = SpaceGroteskFontFamily,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = NexarvisWhiteText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = subtitle,
                        fontFamily = InterFontFamily,
                        fontSize = 12.sp,
                        color = NexarvisSecondaryText,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                if (toolCount > 0) {
                    QuantumTagPill(text = "$toolCount tools", accentColor = accentColor)
                }
            }
        }
    }
}

/**
 * Auditable Activity History Item.
 */
@Composable
fun NexarvisActivityItem(
    item: NexarvisActivityItemModel,
    modifier: Modifier = Modifier
) {
    val timeStr = SimpleDateFormat("HH:mm:ss", Locale.US).format(Date(item.timestampMs))
    val statusColor = when (item.status.uppercase(Locale.US)) {
        "COMPLETED", "SUCCESS" -> NexarvisSuccess
        "AWAITING_APPROVAL" -> NexarvisWarning
        "FAILED", "ERROR", "DENIED" -> NexarvisError
        else -> NexarvisCyan
    }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .padding(top = 4.dp)
                .size(8.dp)
                .clip(CircleShape)
                .background(statusColor)
        )
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "${item.actionType} · ${item.toolId}",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = NexarvisCyan
                )
                Text(
                    text = "$timeStr · ${item.deviceOrigin}",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 10.5.sp,
                    color = NexarvisMutedText
                )
            }
            Text(
                text = item.summary,
                fontFamily = InterFontFamily,
                fontSize = 13.sp,
                color = NexarvisWhiteText,
                lineHeight = 18.sp
            )
        }
    }
}

/**
 * Expandable NEXARVIS Sidebar for tablet, foldable, and wide screens.
 */
@Composable
fun NexarvisSidebar(
    selectedSection: NexarvisNavSection,
    onSelectSection: (NexarvisNavSection) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .width(216.dp)
            .fillMaxHeight()
            .background(NexarvisSurface)
            .border(1.dp, NexarvisBorder)
            .padding(12.dp)
            .testTag("nexarvis_sidebar"),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = "NEXARVIS OS",
            fontFamily = SpaceGroteskFontFamily,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = NexarvisWhiteText,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
        )
        HorizontalDivider(thickness = 1.dp, color = NexarvisBorder)
        Spacer(modifier = Modifier.height(4.dp))
        NexarvisNavSection.entries.forEach { section ->
            val selected = section == selectedSection
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 46.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (selected) NexarvisSurfaceElevated else Color.Transparent)
                    .border(
                        width = if (selected) 1.dp else 0.dp,
                        color = if (selected) NexarvisPrimaryBlue else Color.Transparent,
                        shape = RoundedCornerShape(12.dp)
                    )
                    .clickable { onSelectSection(section) }
                    .padding(horizontal = 12.dp, vertical = 10.dp)
                    .testTag("nexarvis_sidebar_${section.name.lowercase()}"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = section.icon,
                    contentDescription = section.label,
                    tint = if (selected) NexarvisCyan else NexarvisSecondaryText,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = section.label,
                    fontFamily = InterFontFamily,
                    fontSize = 13.5.sp,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                    color = if (selected) NexarvisWhiteText else NexarvisSecondaryText
                )
            }
        }
    }
}

/**
 * Explicit Operator Approval Dialog shown before any consequential NEXARVIS tool executes.
 */
@Composable
fun NexarvisApprovalDialog(
    request: NexarvisApprovalRequest,
    onApprove: () -> Unit,
    onDeny: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDeny,
        containerColor = NexarvisSurfaceElevated,
        titleContentColor = NexarvisWhiteText,
        textContentColor = NexarvisSecondaryText,
        icon = {
            Icon(
                imageVector = Icons.Rounded.GppGood,
                contentDescription = "Approval Required",
                tint = NexarvisWarning,
                modifier = Modifier.size(28.dp)
            )
        },
        title = {
            Text(
                text = "Approve NEXARVIS Action",
                fontFamily = SpaceGroteskFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = request.reason,
                    fontFamily = InterFontFamily,
                    fontSize = 13.5.sp,
                    color = NexarvisWhiteText
                )
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = NexarvisBg,
                    border = BorderStroke(1.dp, NexarvisBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "Tool: ${request.toolDisplayName} (${request.toolId})",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 11.5.sp,
                            color = NexarvisCyan
                        )
                        Text(
                            text = "Action: ${request.actionSummary}",
                            fontFamily = InterFontFamily,
                            fontSize = 12.5.sp,
                            color = NexarvisWhiteText
                        )
                        if (request.arguments.isNotEmpty()) {
                            request.arguments.forEach { (k, v) ->
                                Text(
                                    text = "$k = $v",
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 11.sp,
                                    color = NexarvisSecondaryText
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onApprove,
                colors = ButtonDefaults.buttonColors(containerColor = NexarvisPrimaryBlue, contentColor = Color.White),
                modifier = Modifier.testTag("nexarvis_approval_confirm")
            ) {
                Text("Approve & Execute", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            OutlinedButton(
                onClick = onDeny,
                border = BorderStroke(1.dp, NexarvisError.copy(alpha = 0.7f)),
                modifier = Modifier.testTag("nexarvis_approval_deny")
            ) {
                Text("Deny", color = NexarvisError)
            }
        }
    )
}
