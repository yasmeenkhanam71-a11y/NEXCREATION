package com.example.ui.screens.appbuilder

import android.graphics.Bitmap
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CompareArrows
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.builder.BuildPlanStep
import com.example.builder.BuildStepStatus
import com.example.builder.BuilderChatMessage
import com.example.builder.BuilderStarterTemplate
import com.example.builder.NexoraAppBuilderTemplates
import com.example.ui.theme.Nexarvis3DPrimaryGradient
import com.example.ui.theme.NexarvisBg
import com.example.ui.theme.NexarvisBorder
import com.example.ui.theme.NexarvisCyan
import com.example.ui.theme.NexarvisPrimaryBlue
import com.example.ui.theme.NexarvisSecondaryText
import com.example.ui.theme.NexarvisSuccess
import com.example.ui.theme.NexarvisSurface
import com.example.ui.theme.NexarvisSurfaceElevated
import com.example.ui.theme.NexarvisViolet
import com.example.ui.theme.NexarvisWhiteText

@Composable
fun BuilderChatPanel(
    messages: List<BuilderChatMessage>,
    isBuilding: Boolean,
    liveBuildSteps: List<BuildPlanStep>,
    liveElapsedSeconds: Int,
    promptInput: String,
    attachedImageBitmap: Bitmap?,
    attachedImageLabel: String?,
    onPromptChange: (String) -> Unit,
    onSendPrompt: () -> Unit,
    onSelectTemplate: (BuilderStarterTemplate) -> Unit,
    onAttachImageClick: () -> Unit,
    onClearAttachedImage: () -> Unit,
    onVoiceInputClick: () -> Unit,
    onOpenDiff: (checkpointId: String, previousCheckpointId: String?) -> Unit,
    onRevertToCheckpoint: (checkpointId: String) -> Unit,
    onOpenFileInCode: (fileName: String) -> Unit,
    modifier: Modifier = Modifier
) {
    val chatListState = rememberLazyListState()

    LaunchedEffect(messages.size, isBuilding, liveBuildSteps) {
        val targetIndex = (messages.size + if (isBuilding) 1 else 0).coerceAtLeast(1) - 1
        runCatching { chatListState.animateScrollToItem(targetIndex) }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(NexarvisBg.copy(alpha = 0.86f))
    ) {
        // Chat Message Stream
        LazyColumn(
            state = chatListState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(messages, key = { it.id }) { msg ->
                if (msg.isUser) {
                    UserBuilderBubble(msg)
                } else {
                    AiBuilderResponseCard(
                        message = msg,
                        onOpenDiff = onOpenDiff,
                        onRevertToCheckpoint = onRevertToCheckpoint,
                        onOpenFileInCode = onOpenFileInCode
                    )
                }
            }

            if (isBuilding) {
                item(key = "live_build_progress_card") {
                    LiveBuildExecutionCard(
                        steps = liveBuildSteps,
                        elapsedSeconds = liveElapsedSeconds
                    )
                }
            }
        }

        // Starter Templates Row
        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(NexoraAppBuilderTemplates.STARTER_TEMPLATES, key = { it.key }) { tpl ->
                Surface(
                    onClick = { onSelectTemplate(tpl) },
                    shape = RoundedCornerShape(10.dp),
                    color = NexarvisSurfaceElevated,
                    border = BorderStroke(1.dp, NexarvisBorder),
                    modifier = Modifier.testTag("builder_template_${tpl.key}")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = null,
                            tint = NexarvisCyan,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = tpl.title,
                            color = NexarvisWhiteText,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }

        // Attached Screenshot Preview Chip
        if (attachedImageBitmap != null) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = NexarvisSurfaceElevated,
                    border = BorderStroke(1.dp, NexarvisCyan.copy(alpha = 0.55f))
                ) {
                    Row(
                        modifier = Modifier.padding(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Image(
                            bitmap = attachedImageBitmap.asImageBitmap(),
                            contentDescription = "Attached UI reference",
                            modifier = Modifier
                                .size(34.dp)
                                .clip(RoundedCornerShape(6.dp)),
                            contentScale = ContentScale.Crop
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = attachedImageLabel ?: "UI Reference Image",
                            color = NexarvisWhiteText,
                            fontSize = 11.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        IconButton(
                            onClick = onClearAttachedImage,
                            modifier = Modifier.size(28.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Remove attachment",
                                tint = NexarvisSecondaryText,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                    }
                }
            }
        }

        // Multi-Line Prompt Input Bar with (+), Mic, and Send
        Surface(
            color = NexarvisSurface,
            border = BorderStroke(1.dp, NexarvisBorder),
            shape = RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(10.dp)) {
                OutlinedTextField(
                    value = promptInput,
                    onValueChange = onPromptChange,
                    placeholder = {
                        Text(
                            text = "Describe an app, website, or feature to build...",
                            color = NexarvisSecondaryText,
                            fontSize = 13.sp
                        )
                    },
                    minLines = 1,
                    maxLines = 4,
                    shape = RoundedCornerShape(14.dp),
                    textStyle = MaterialTheme.typography.bodyMedium.copy(
                        color = NexarvisWhiteText,
                        fontSize = 13.5.sp
                    ),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = NexarvisCyan,
                        unfocusedBorderColor = NexarvisBorder,
                        focusedContainerColor = NexarvisBg,
                        unfocusedContainerColor = NexarvisBg
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("builder_prompt_input")
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        // (+) Attach UI Screenshot / Reference Image
                        Surface(
                            onClick = onAttachImageClick,
                            shape = CircleShape,
                            color = NexarvisSurfaceElevated,
                            border = BorderStroke(1.dp, NexarvisBorder),
                            modifier = Modifier
                                .size(42.dp)
                                .testTag("builder_attach_image_button")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.Add,
                                    contentDescription = "Attach UI screenshot or reference image",
                                    tint = NexarvisCyan,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }

                        // Voice Microphone Button
                        Surface(
                            onClick = onVoiceInputClick,
                            shape = CircleShape,
                            color = NexarvisSurfaceElevated,
                            border = BorderStroke(1.dp, NexarvisBorder),
                            modifier = Modifier
                                .size(42.dp)
                                .testTag("builder_voice_button")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.Mic,
                                    contentDescription = "Voice prompt input",
                                    tint = NexarvisViolet,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                        }
                    }

                    // Send / Build CTA
                    val canSend = !isBuilding && promptInput.isNotBlank()
                    Box(
                        modifier = Modifier
                            .height(42.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                if (canSend) Nexarvis3DPrimaryGradient
                                else androidx.compose.ui.graphics.SolidColor(NexarvisSurfaceElevated)
                            )
                            .clickable(enabled = canSend) { onSendPrompt() }
                            .padding(horizontal = 16.dp)
                            .testTag("builder_send_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (isBuilding) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(15.dp),
                                    color = Color.White,
                                    strokeWidth = 2.dp
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Building...", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            } else {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.Send,
                                    contentDescription = "Build with Nexora AI",
                                    tint = if (canSend) Color.White else NexarvisSecondaryText,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Build",
                                    color = if (canSend) Color.White else NexarvisSecondaryText,
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun UserBuilderBubble(msg: BuilderChatMessage) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.End
    ) {
        Surface(
            shape = RoundedCornerShape(16.dp, 4.dp, 16.dp, 16.dp),
            color = NexarvisPrimaryBlue.copy(alpha = 0.24f),
            border = BorderStroke(1.dp, NexarvisPrimaryBlue.copy(alpha = 0.55f)),
            modifier = Modifier.fillMaxWidth(0.88f)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                if (!msg.attachedImageName.isNullOrBlank()) {
                    Text(
                        text = "📎 ${msg.attachedImageName}",
                        color = NexarvisCyan,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                }
                Text(
                    text = msg.text,
                    color = NexarvisWhiteText,
                    fontSize = 13.sp,
                    lineHeight = 18.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = msg.timestampLabel,
                    color = NexarvisSecondaryText,
                    fontSize = 9.5.sp
                )
            }
        }
    }
}

@Composable
private fun LiveBuildExecutionCard(
    steps: List<BuildPlanStep>,
    elapsedSeconds: Int
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = NexarvisSurfaceElevated,
        border = BorderStroke(1.dp, NexarvisCyan.copy(alpha = 0.55f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("builder_live_progress_card")
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(15.dp),
                        color = NexarvisCyan,
                        strokeWidth = 2.dp
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Nexora Builder Executing Plan",
                        color = NexarvisWhiteText,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.5.sp
                    )
                }
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = NexarvisBg
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Schedule,
                            contentDescription = null,
                            tint = NexarvisCyan,
                            modifier = Modifier.size(11.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "${elapsedSeconds}s",
                            color = NexarvisCyan,
                            fontSize = 10.5.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            steps.forEach { step ->
                BuildStepRow(step)
            }
        }
    }
}

@Composable
private fun AiBuilderResponseCard(
    message: BuilderChatMessage,
    onOpenDiff: (checkpointId: String, previousCheckpointId: String?) -> Unit,
    onRevertToCheckpoint: (checkpointId: String) -> Unit,
    onOpenFileInCode: (fileName: String) -> Unit
) {
    var filesExpanded by remember(message.id) { mutableStateOf(false) }
    var planExpanded by remember(message.id) { mutableStateOf(false) }

    Surface(
        shape = RoundedCornerShape(4.dp, 16.dp, 16.dp, 16.dp),
        color = NexarvisSurface,
        border = BorderStroke(1.dp, NexarvisBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = null,
                        tint = NexarvisCyan,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Nexora Builder",
                        color = NexarvisWhiteText,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.5.sp
                    )
                }
                if (message.elapsedSeconds > 0) {
                    Text(
                        text = "Worked for ${message.elapsedSeconds}s",
                        color = NexarvisCyan,
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = message.text.replace("**", ""),
                color = NexarvisWhiteText,
                fontSize = 13.sp,
                lineHeight = 18.sp
            )

            // Collapsible Build Plan Summary
            if (message.buildSteps.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(NexarvisBg.copy(alpha = 0.7f))
                        .clickable { planExpanded = !planExpanded }
                        .padding(horizontal = 10.dp, vertical = 7.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Build Plan (${message.buildSteps.size}/${message.buildSteps.size} Done)",
                        color = NexarvisSuccess,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Icon(
                        imageVector = if (planExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                        contentDescription = "Toggle build plan",
                        tint = NexarvisSecondaryText,
                        modifier = Modifier.size(16.dp)
                    )
                }
                AnimatedVisibility(visible = planExpanded) {
                    Column(modifier = Modifier.padding(top = 6.dp)) {
                        message.buildSteps.forEach { BuildStepRow(it) }
                    }
                }
            }

            // Collapsible Files Modified Drawer + Diff & Revert Controls
            if (message.modifiedFiles.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = NexarvisBg.copy(alpha = 0.75f),
                    border = BorderStroke(1.dp, NexarvisBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(8.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { filesExpanded = !filesExpanded }
                                .padding(horizontal = 4.dp, vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Description,
                                    contentDescription = null,
                                    tint = NexarvisCyan,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Files Modified (${message.modifiedFiles.size})",
                                    color = NexarvisWhiteText,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Icon(
                                imageVector = if (filesExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                contentDescription = "Toggle modified files",
                                tint = NexarvisCyan,
                                modifier = Modifier.size(17.dp)
                            )
                        }

                        AnimatedVisibility(visible = filesExpanded) {
                            Column(
                                modifier = Modifier.padding(top = 6.dp),
                                verticalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                message.modifiedFiles.forEach { fileName ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(NexarvisSurfaceElevated)
                                            .clickable { onOpenFileInCode(fileName) }
                                            .padding(horizontal = 8.dp, vertical = 6.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = fileName,
                                            color = NexarvisCyan,
                                            fontSize = 11.5.sp,
                                            fontFamily = FontFamily.Monospace,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        Text(
                                            text = "Open",
                                            color = NexarvisSecondaryText,
                                            fontSize = 10.sp
                                        )
                                    }
                                }
                            }
                        }

                        if (message.checkpointId != null) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Surface(
                                    onClick = { onOpenDiff(message.checkpointId, message.previousCheckpointId) },
                                    shape = RoundedCornerShape(8.dp),
                                    color = NexarvisSurfaceElevated,
                                    border = BorderStroke(1.dp, NexarvisBorder),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(34.dp)
                                ) {
                                    Row(
                                        horizontalArrangement = Arrangement.Center,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.CompareArrows,
                                            contentDescription = "Compare Diff",
                                            tint = NexarvisCyan,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(modifier = Modifier.width(5.dp))
                                        Text("Diff / Compare", color = NexarvisWhiteText, fontSize = 10.5.sp, fontWeight = FontWeight.SemiBold)
                                    }
                                }

                                Surface(
                                    onClick = { onRevertToCheckpoint(message.checkpointId) },
                                    shape = RoundedCornerShape(8.dp),
                                    color = NexarvisPrimaryBlue.copy(alpha = 0.2f),
                                    border = BorderStroke(1.dp, NexarvisPrimaryBlue.copy(alpha = 0.55f)),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(34.dp)
                                ) {
                                    Row(
                                        horizontalArrangement = Arrangement.Center,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.History,
                                            contentDescription = "Revert to this version",
                                            tint = NexarvisCyan,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(modifier = Modifier.width(5.dp))
                                        Text("Revert Version", color = NexarvisWhiteText, fontSize = 10.5.sp, fontWeight = FontWeight.SemiBold)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BuildStepRow(step: BuildPlanStep) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        when (step.stepStatus) {
            BuildStepStatus.DONE -> Icon(
                imageVector = Icons.Default.CheckCircle,
                contentDescription = "Done",
                tint = NexarvisSuccess,
                modifier = Modifier.size(14.dp)
            )
            BuildStepStatus.RUNNING -> CircularProgressIndicator(
                modifier = Modifier.size(13.dp),
                color = NexarvisCyan,
                strokeWidth = 2.dp
            )
            BuildStepStatus.PENDING -> Icon(
                imageVector = Icons.Default.RadioButtonUnchecked,
                contentDescription = "Pending",
                tint = NexarvisSecondaryText,
                modifier = Modifier.size(14.dp)
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = "${step.index}. ${step.title}",
            color = when (step.stepStatus) {
                BuildStepStatus.DONE -> NexarvisWhiteText
                BuildStepStatus.RUNNING -> NexarvisCyan
                BuildStepStatus.PENDING -> NexarvisSecondaryText
            },
            fontSize = 11.5.sp,
            fontWeight = if (step.stepStatus == BuildStepStatus.RUNNING) FontWeight.Bold else FontWeight.Normal,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = when (step.stepStatus) {
                BuildStepStatus.DONE -> "Done"
                BuildStepStatus.RUNNING -> "Running..."
                BuildStepStatus.PENDING -> "Queued"
            },
            color = when (step.stepStatus) {
                BuildStepStatus.DONE -> NexarvisSuccess
                BuildStepStatus.RUNNING -> NexarvisCyan
                BuildStepStatus.PENDING -> NexarvisSecondaryText
            },
            fontSize = 10.sp,
            fontFamily = FontFamily.Monospace
        )
    }
}
