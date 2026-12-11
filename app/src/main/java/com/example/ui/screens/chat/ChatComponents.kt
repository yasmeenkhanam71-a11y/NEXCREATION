package com.example.ui.screens.chat

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.graphics.BitmapFactory
import android.util.Base64
import android.widget.Toast
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountTree
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Hub
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.runtime.rememberCoroutineScope
import com.example.service.OfficeDocumentGenerator
import com.example.service.OfficeDocType
import com.example.util.DeviceMediaFileManager
import com.example.util.ResponseTextCleaner
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import kotlinx.coroutines.launch
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.entity.ChatMessageEntity
import com.example.data.model.CognitivePerspective
import com.example.ui.components.ClaudeArtifact
import com.example.ui.components.ClaudeArtifactBubbleCard
import com.example.ui.components.ClaudeArtifactStudioDialog
import com.example.ui.components.NexoraLogoBadge
import com.example.ui.components.PerspectiveLensBar
import com.example.ui.components.ThinkingProcessCard
import com.example.ui.theme.FuturisticCyanAccent
import com.example.ui.theme.FuturisticGoldLight
import com.example.ui.theme.FuturisticGoldPrimary
import com.example.ui.theme.PrimaryIndigo
import com.example.ui.theme.SecondaryCyan
import com.example.ui.theme.JetBrainsMonoFontFamily

@Composable
fun MessageBubble(
    message: ChatMessageEntity,
    onCopy: (String) -> Unit,
    onSpeak: (String) -> Unit,
    onRegenerate: () -> Unit,
    onEditAndResend: (Long, String) -> Unit,
    onDelete: (Long) -> Unit,
    onOpenMindGraph: ((String, String) -> Unit)? = null,
    onOpenConsensus: ((String) -> Unit)? = null,
    onBranch: ((ChatMessageEntity) -> Unit)? = null,
    onApplyPerspective: ((ChatMessageEntity, CognitivePerspective) -> Unit)? = null,
    isLastModelMessage: Boolean = false
) {
    val isUser = message.role == "user"
    var isEditing by remember { mutableStateOf(false) }
    var editedText by remember { mutableStateOf(message.content) }
    var selectedArtifactForStudio by remember { mutableStateOf<ClaudeArtifact?>(null) }
    val context = LocalContext.current

    // Extract thinking process if present (<think>...</think>, live unclosed <think>, or [Thought: ...])
    val parsedThinking = remember(message.content) {
        parseThinkingAndContent(message.content)
    }
    val thoughtText = parsedThinking.thought
    val rawContent = parsedThinking.answer
    val isThinkingInProgress = !isUser && parsedThinking.isThinkingInProgress

    // Plain-text version strictly for Copy / Speak / Knowledge actions (preserves raw markdown for RichTextRenderer)
    val cleanContent = remember(rawContent, isUser) {
        val withoutOfficeTag = rawContent.substringBefore("[OFFICE_DOC:").trim()
        if (!isUser) ResponseTextCleaner.cleanStarsAndHashtags(withoutOfficeTag) else withoutOfficeTag
    }

    // Extract artifact if present (<antArtifact> or html/react/python code blocks with headers)
    val detectedArtifacts = remember(rawContent) {
        extractClaudeArtifacts(rawContent)
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp, horizontal = 14.dp),
        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start,
        verticalAlignment = Alignment.Top
    ) {
        if (!isUser) {
            // Iconic Burgundy 4-Point Star Avatar matching nexora_ai_multimodal_workspace.html
            com.example.ui.components.NexoraFourPointStarMark(
                size = 30.dp,
                circular = true
            )
            Spacer(modifier = Modifier.width(10.dp))
        }

        Column(
            modifier = Modifier
                .weight(1f, fill = false)
                .widthIn(max = 580.dp),
            horizontalAlignment = if (isUser) Alignment.End else Alignment.Start
        ) {
            // Editorial Assistant Identity Header Row ("Nexora AI  •  Verified  •  mono tokens")
            if (!isUser) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(bottom = 6.dp)
                ) {
                    Text(
                        text = "Nexora AI",
                        fontFamily = com.example.ui.theme.SpaceGroteskFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp,
                        color = com.example.ui.theme.NexoraInk
                    )
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = com.example.ui.theme.NexoraEmeraldContainer
                    ) {
                        Text(
                            text = if (isThinkingInProgress) "Reasoning..." else "Verified",
                            fontFamily = com.example.ui.theme.SpaceMonoFontFamily,
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.Medium,
                            color = com.example.ui.theme.NexoraEmeraldOnContainer,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                    val estTokens = ((rawContent.length / 4).coerceAtLeast(8))
                    Text(
                        text = "$estTokens tok",
                        fontFamily = com.example.ui.theme.SpaceMonoFontFamily,
                        fontSize = 10.sp,
                        color = com.example.ui.theme.NexoraInkMuted
                    )
                }
            }

            // Thinking Process Accordion (Claude 3.7 / Gemini 2.5 Pro / DeepSeek CoT — supports live streaming)
            if (!isUser && (!thoughtText.isNullOrBlank() || isThinkingInProgress)) {
                val safeThought = thoughtText.orEmpty()
                val cleanThought = remember(safeThought) {
                    ResponseTextCleaner.cleanStarsAndHashtags(safeThought)
                }
                ThinkingProcessCard(
                    thoughtContent = cleanThought,
                    thoughtTokens = ((cleanThought.length / 4).coerceAtLeast(12)) + 40,
                    thinkingTimeSeconds = (cleanThought.length / 180f).coerceIn(1.2f, 18.5f),
                    initiallyExpanded = false,
                    isThinkingInProgress = isThinkingInProgress
                )
                if (rawContent.isNotBlank() || !message.imageBase64.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(4.dp))
                }
            }

            val shouldShowAnswerCard = isUser || rawContent.isNotBlank() || !message.imageBase64.isNullOrBlank() || (!isThinkingInProgress && thoughtText.isNullOrBlank())
            if (shouldShowAnswerCard) {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (isUser) {
                        com.example.ui.theme.NexoraStudioSurfaceLow
                    } else {
                        com.example.ui.theme.NexoraStudioSurfaceLowest
                    }
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = if (isUser) 0.dp else 1.dp),
                border = androidx.compose.foundation.BorderStroke(
                    1.dp,
                    com.example.ui.theme.NexoraStudioBorder
                )
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    // Attached / Generated Image rendering
                    if (!message.imageBase64.isNullOrBlank()) {
                        val bitmap = remember(message.imageBase64) {
                            try {
                                val raw = message.imageBase64
                                val clean = if (raw.contains("base64,")) {
                                    raw.substringAfter("base64,")
                                } else {
                                    raw
                                }
                                val bytes = Base64.decode(clean.trim(), Base64.DEFAULT)
                                BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
                            } catch (e: Exception) {
                                null
                            }
                        }
                        if (bitmap != null) {
                            Image(
                                bitmap = bitmap.asImageBitmap(),
                                contentDescription = "Attached Image",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(220.dp)
                                    .clip(RoundedCornerShape(12.dp))
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                        }
                    }

                    if (isEditing) {
                        OutlinedTextField(
                            value = editedText,
                            onValueChange = { editedText = it },
                            label = { Text("Edit prompt") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(
                            horizontalArrangement = Arrangement.End,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 8.dp)
                        ) {
                            TextButton(onClick = { isEditing = false }) {
                                Text("Cancel")
                            }
                            TextButton(
                                onClick = {
                                    isEditing = false
                                    onEditAndResend(message.id, editedText)
                                }
                            ) {
                                Text("Resend", fontWeight = FontWeight.Bold, color = FuturisticGoldPrimary)
                            }
                        }
                    } else {
                        val visibleMarkdown = remember(rawContent) {
                            rawContent.substringBefore("[OFFICE_DOC:").trim()
                        }
                        if (!isUser && visibleMarkdown.isBlank() && message.imageBase64.isNullOrBlank()) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(14.dp),
                                    strokeWidth = 2.dp,
                                    color = FuturisticCyanAccent
                                )
                                Text(
                                    text = "Analyzing & composing response…",
                                    fontFamily = com.example.ui.theme.GeistFontFamily,
                                    fontSize = 13.sp,
                                    color = com.example.ui.theme.NexoraInkMuted
                                )
                            }
                        } else {
                            // Render Rich Markdown (Headings, Bold, Italics, Inline Code, Code Blocks, Tables)
                            RichTextRenderer(
                                text = visibleMarkdown,
                                textColor = com.example.ui.theme.NexoraInk,
                                onOpenArtifact = { artifact ->
                                    selectedArtifactForStudio = artifact
                                }
                            )
                        }

                        // Render Claude Artifact Bubble Cards if found
                        detectedArtifacts.forEach { artifact ->
                            ClaudeArtifactBubbleCard(
                                artifact = artifact,
                                onClickOpen = { selectedArtifactForStudio = artifact }
                            )
                        }

                        // Render Office Document Suite Card if present
                        val officeDoc = remember(message.content, message.fileName) {
                            extractOfficeDocInfo(message.content, message.fileName)
                        }
                        if (officeDoc != null) {
                            OfficeDocumentBubbleCard(info = officeDoc, rawContent = message.content)
                        }
                    }
                }
            }
            }

            // Action Buttons Row (Copy, Speak, Edit, Regenerate, Delete)
            if (!isEditing && !isThinkingInProgress && rawContent.isNotBlank()) {
                Row(
                    modifier = Modifier.padding(top = 2.dp, start = 4.dp, end = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    // Copy Action
                    IconButton(
                        onClick = {
                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            clipboard.setPrimaryClip(ClipData.newPlainText("NEXORA AI Message", cleanContent))
                            Toast.makeText(context, "Copied to clipboard", Toast.LENGTH_SHORT).show()
                            onCopy(cleanContent)
                        },
                        modifier = Modifier.size(28.dp).testTag("copy_message_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.ContentCopy,
                            contentDescription = "Copy message",
                            tint = Color.LightGray.copy(alpha = 0.8f),
                            modifier = Modifier.size(15.dp)
                        )
                    }

                    // Speak Action (TTS)
                    IconButton(
                        onClick = { onSpeak(cleanContent) },
                        modifier = Modifier.size(28.dp).testTag("speak_message_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.VolumeUp,
                            contentDescription = "Read aloud",
                            tint = Color.LightGray.copy(alpha = 0.8f),
                            modifier = Modifier.size(16.dp)
                        )
                    }

                    if (isUser) {
                        // Edit & Resend Prompt
                        IconButton(
                            onClick = { isEditing = true },
                            modifier = Modifier.size(28.dp).testTag("edit_message_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = "Edit prompt",
                                tint = Color.LightGray.copy(alpha = 0.8f),
                                modifier = Modifier.size(15.dp)
                            )
                        }
                    } else if (isLastModelMessage) {
                        // Regenerate Response
                        IconButton(
                            onClick = { onRegenerate() },
                            modifier = Modifier.size(28.dp).testTag("regenerate_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = "Regenerate response",
                                tint = FuturisticGoldLight,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    // Delete Message
                    IconButton(
                        onClick = { onDelete(message.id) },
                        modifier = Modifier.size(28.dp).testTag("delete_message_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Delete message",
                            tint = Color.LightGray.copy(alpha = 0.6f),
                            modifier = Modifier.size(15.dp)
                        )
                    }

                    if (!isUser) {
                        // Interactive Concept Mind-Graph Button
                        IconButton(
                            onClick = { onOpenMindGraph?.invoke(cleanContent.take(40), cleanContent) },
                            modifier = Modifier.size(28.dp).testTag("open_mind_graph_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Hub,
                                contentDescription = "Concept Graph",
                                tint = SecondaryCyan,
                                modifier = Modifier.size(15.dp)
                            )
                        }

                        // Consensus Arena Button
                        IconButton(
                            onClick = { onOpenConsensus?.invoke(cleanContent) },
                            modifier = Modifier.size(28.dp).testTag("open_consensus_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Security,
                                contentDescription = "Consensus Arena",
                                tint = FuturisticGoldPrimary,
                                modifier = Modifier.size(15.dp)
                            )
                        }

                        // Branch Conversation Button
                        IconButton(
                            onClick = { onBranch?.invoke(message) },
                            modifier = Modifier.size(28.dp).testTag("branch_conversation_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Default.AccountTree,
                                contentDescription = "Branch Conversation",
                                tint = Color(0xFF10B981),
                                modifier = Modifier.size(15.dp)
                            )
                        }
                    }
                }

                if (!isUser && onApplyPerspective != null) {
                    var showPerspectives by remember { mutableStateOf(false) }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clickable { showPerspectives = !showPerspectives }
                            .padding(horizontal = 4.dp, vertical = 2.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Tune,
                            contentDescription = "Perspective Lens",
                            tint = SecondaryCyan.copy(alpha = 0.8f),
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (showPerspectives) "Hide Perspective Lens ▲" else "Perspective Lens (ELI5, PhD, Exec, 2050...) ▼",
                            fontSize = 9.5.sp,
                            color = SecondaryCyan,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    if (showPerspectives) {
                        PerspectiveLensBar(
                            currentPerspective = CognitivePerspective.BALANCED,
                            onSelectPerspective = { p ->
                                onApplyPerspective(message, p)
                            }
                        )
                    }
                }
            }
        }

        if (isUser) {
            Spacer(modifier = Modifier.width(8.dp))
            // Editorial Warm User Avatar Pill
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(CircleShape)
                    .background(com.example.ui.theme.NexoraStudioSurfaceHigh)
                    .border(1.dp, com.example.ui.theme.NexoraStudioBorder, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = "You",
                    tint = com.example.ui.theme.NexoraInk,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }

    // Claude Artifact Studio Fullscreen Dialog
    selectedArtifactForStudio?.let { artifact ->
        ClaudeArtifactStudioDialog(
            artifact = artifact,
            onDismiss = { selectedArtifactForStudio = null }
        )
    }
}

data class ParsedThinkingMessage(
    val thought: String?,
    val answer: String,
    val isThinkingInProgress: Boolean = false
)

/**
 * Parses completed `<think>...</think>` blocks, live in-progress unclosed `<think>` blocks
 * during streaming, and legacy `Thought:` / `[Thinking Process:` blocks.
 */
fun parseThinkingAndContent(raw: String): ParsedThinkingMessage {
    val openIdx = raw.indexOf("<think>")
    if (openIdx >= 0) {
        val contentStart = openIdx + "<think>".length
        val closeIdx = raw.indexOf("</think>", startIndex = contentStart)
        if (closeIdx >= 0) {
            val thought = raw.substring(contentStart, closeIdx).trim()
            val before = raw.substring(0, openIdx).trim()
            val after = raw.substring(closeIdx + "</think>".length).trim()
            val answer = listOf(before, after).filter { it.isNotBlank() }.joinToString("\n\n")
            return ParsedThinkingMessage(
                thought = thought.ifBlank { null },
                answer = answer,
                isThinkingInProgress = false
            )
        } else {
            val liveThought = raw.substring(contentStart).trim()
            val before = raw.substring(0, openIdx).trim()
            return ParsedThinkingMessage(
                thought = liveThought,
                answer = before,
                isThinkingInProgress = true
            )
        }
    }

    if (raw.startsWith("Thought:") || raw.startsWith("[Thinking Process:")) {
        val lines = raw.lines()
        val thoughtLines = mutableListOf<String>()
        var foundBreak = false
        val contentLines = mutableListOf<String>()

        for (line in lines) {
            if (!foundBreak && (line.isBlank() || line.startsWith("---") || line.startsWith("Answer:"))) {
                foundBreak = true
            } else if (!foundBreak) {
                thoughtLines.add(line)
            } else {
                contentLines.add(line)
            }
        }
        if (thoughtLines.isNotEmpty() && contentLines.isNotEmpty()) {
            return ParsedThinkingMessage(
                thought = thoughtLines.joinToString("\n").replace("Thought:", "").trim(),
                answer = contentLines.joinToString("\n").trim(),
                isThinkingInProgress = false
            )
        }
    }
    return ParsedThinkingMessage(thought = null, answer = raw, isThinkingInProgress = false)
}

/**
 * Backward-compatible extractor for callers needing a Pair<thought, answer>.
 */
fun extractThinkingAndContent(raw: String): Pair<String?, String> {
    val parsed = parseThinkingAndContent(raw)
    return Pair(parsed.thought, parsed.answer)
}

/**
 * Extracts Claude Artifacts from `<antArtifact>` tags or prominent HTML/React/Code blocks
 */
fun extractClaudeArtifacts(text: String): List<ClaudeArtifact> {
    val artifacts = mutableListOf<ClaudeArtifact>()

    // Check for <antArtifact ...>
    if (text.contains("<antArtifact") && text.contains("</antArtifact>")) {
        val regex = Regex("""<antArtifact\s+identifier="([^"]+)"\s+type="([^"]+)"(?:\s+language="([^"]+)")?\s+title="([^"]+)">([\s\S]*?)<\/antArtifact>""")
        val matches = regex.findAll(text)
        for (m in matches) {
            val id = m.groupValues[1]
            val type = m.groupValues[2]
            val lang = m.groupValues[3].ifBlank { if (type.contains("html")) "html" else if (type.contains("react")) "react" else "code" }
            val title = m.groupValues[4]
            val content = m.groupValues[5].trim()
            artifacts.add(ClaudeArtifact(id = id, title = title, type = type, language = lang, content = content))
        }
    }

    return artifacts
}

@Composable
fun RichTextRenderer(
    text: String,
    textColor: Color,
    onOpenArtifact: ((ClaudeArtifact) -> Unit)? = null
) {
    val context = LocalContext.current
    // Clean any residual antArtifact tags for plain text reading
    val displayableText = remember(text) {
        text.replace(Regex("""<antArtifact[\s\S]*?<\/antArtifact>"""), "").trim()
    }

    // Split by code blocks ```
    val parts = displayableText.split("```")

    Column {
        parts.forEachIndexed { index, part ->
            if (index % 2 == 1) {
                // Code block
                val lines = part.trim().lines()
                val language = if (lines.isNotEmpty() && !lines.first().contains(" ")) lines.first() else "code"
                val codeContent = if (lines.size > 1 && !lines.first().contains(" ")) {
                    lines.drop(1).joinToString("\n")
                } else {
                    part.trim()
                }

                // Editorial Code Artifact Card matching nexora_ai_multimodal_workspace.html
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = com.example.ui.theme.NexoraStudioSurfaceLowest),
                    border = androidx.compose.foundation.BorderStroke(1.dp, com.example.ui.theme.NexoraStudioBorder)
                ) {
                    Column {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(com.example.ui.theme.NexoraStudioSurfaceLow)
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = com.example.ui.theme.NexoraStudioSurfaceLowest,
                                    border = androidx.compose.foundation.BorderStroke(1.dp, com.example.ui.theme.NexoraStudioBorder)
                                ) {
                                    Text(
                                        text = language.uppercase(),
                                        fontFamily = com.example.ui.theme.SpaceMonoFontFamily,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = com.example.ui.theme.NexoraBurgundy,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                    )
                                }
                                if (language.lowercase() in listOf("html", "javascript", "react", "svg", "python", "kotlin")) {
                                    TextButton(
                                        onClick = {
                                            onOpenArtifact?.invoke(
                                                ClaudeArtifact(
                                                    id = "artifact_${System.currentTimeMillis()}",
                                                    title = "${language.uppercase()} Interactive Artifact",
                                                    type = "application/vnd.ant.code",
                                                    language = language.lowercase(),
                                                    content = codeContent
                                                )
                                            )
                                        },
                                        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Icon(Icons.Default.Layers, contentDescription = null, tint = com.example.ui.theme.NexoraOceanBlue, modifier = Modifier.size(13.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Studio Preview", fontSize = 10.5.sp, color = com.example.ui.theme.NexoraOceanBlue, fontWeight = FontWeight.SemiBold)
                                    }
                                }
                            }

                            Surface(
                                shape = RoundedCornerShape(50),
                                color = com.example.ui.theme.NexoraStudioSurfaceLowest,
                                border = androidx.compose.foundation.BorderStroke(1.dp, com.example.ui.theme.NexoraStudioBorder),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .clickable {
                                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                        clipboard.setPrimaryClip(ClipData.newPlainText("Code", codeContent))
                                        Toast.makeText(context, "Snippet copied", Toast.LENGTH_SHORT).show()
                                    }
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.ContentCopy,
                                        contentDescription = "Copy snippet",
                                        tint = com.example.ui.theme.NexoraInkSecondary,
                                        modifier = Modifier.size(12.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "Copy snippet",
                                        fontFamily = com.example.ui.theme.GeistFontFamily,
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = com.example.ui.theme.NexoraInkSecondary
                                    )
                                }
                            }
                        }
                        Text(
                            text = codeContent,
                            fontFamily = com.example.ui.theme.SpaceMonoFontFamily,
                            fontSize = 12.sp,
                            color = com.example.ui.theme.NexoraInk,
                            lineHeight = 18.sp,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
            } else {
                // Narrative + Markdown Tables rendering
                if (part.isNotBlank()) {
                    RenderMarkdownWithTables(
                        markdown = part.trim(),
                        textColor = textColor
                    )
                }
            }
        }
    }
}

private sealed class MarkdownSegment {
    data class Prose(val text: String) : MarkdownSegment()
    data class Table(val headers: List<String>, val rows: List<List<String>>) : MarkdownSegment()
}

private fun splitMarkdownIntoSegments(markdown: String): List<MarkdownSegment> {
    val lines = markdown.lines()
    val segments = mutableListOf<MarkdownSegment>()
    val proseBuffer = mutableListOf<String>()
    var i = 0

    fun flushProse() {
        val joined = proseBuffer.joinToString("\n").trim()
        if (joined.isNotBlank()) {
            segments.add(MarkdownSegment.Prose(joined))
        }
        proseBuffer.clear()
    }

    fun isTableSeparator(line: String): Boolean {
        val trimmed = line.trim()
        return trimmed.contains("|") && Regex("""^\|?[\s:\-|]+\|?$""").matches(trimmed) && trimmed.contains("-")
    }

    fun parseRowCells(line: String): List<String> {
        return line.trim()
            .removePrefix("|")
            .removeSuffix("|")
            .split("|")
            .map { ResponseTextCleaner.cleanStarsAndHashtags(it.trim()) }
    }

    while (i < lines.size) {
        val line = lines[i]
        val nextLine = lines.getOrNull(i + 1)
        if (line.contains("|") && nextLine != null && isTableSeparator(nextLine)) {
            flushProse()
            val headers = parseRowCells(line)
            i += 2
            val rows = mutableListOf<List<String>>()
            while (i < lines.size && lines[i].trim().contains("|") && lines[i].isNotBlank()) {
                rows.add(parseRowCells(lines[i]))
                i++
            }
            if (headers.isNotEmpty()) {
                segments.add(MarkdownSegment.Table(headers, rows))
            }
        } else {
            proseBuffer.add(line)
            i++
        }
    }
    flushProse()
    return segments
}

@Composable
private fun RenderMarkdownWithTables(
    markdown: String,
    textColor: Color
) {
    val segments = remember(markdown) { splitMarkdownIntoSegments(markdown) }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        segments.forEach { segment ->
            when (segment) {
                is MarkdownSegment.Prose -> {
                    val cleanAnnotatedText = remember(segment.text) {
                        ResponseTextCleaner.buildCleanAnnotatedString(segment.text)
                    }
                    Text(
                        text = cleanAnnotatedText,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontSize = 15.sp,
                            lineHeight = 22.sp
                        ),
                        color = textColor
                    )
                }
                is MarkdownSegment.Table -> {
                    val colCount = segment.headers.size.coerceAtLeast(1)
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        shape = RoundedCornerShape(10.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF0E1320)),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF28324E))
                    ) {
                        Column(
                            modifier = Modifier
                                .horizontalScroll(rememberScrollState())
                                .padding(8.dp)
                        ) {
                            // Header row
                            Row(
                                modifier = Modifier
                                    .background(Color(0xFF19223A), RoundedCornerShape(6.dp))
                                    .padding(vertical = 6.dp, horizontal = 8.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                segment.headers.forEach { header ->
                                    Text(
                                        text = header,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = FuturisticCyanAccent,
                                        modifier = Modifier.widthIn(min = 96.dp, max = 180.dp)
                                    )
                                }
                            }
                            segment.rows.forEachIndexed { rIdx, row ->
                                Row(
                                    modifier = Modifier
                                        .background(
                                            if (rIdx % 2 == 1) Color(0xFF131A2C) else Color.Transparent,
                                            RoundedCornerShape(4.dp)
                                        )
                                        .padding(vertical = 6.dp, horizontal = 8.dp),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    for (c in 0 until colCount) {
                                        Text(
                                            text = row.getOrElse(c) { "" },
                                            fontSize = 12.sp,
                                            lineHeight = 17.sp,
                                            color = Color(0xFFE2E8F0),
                                            modifier = Modifier.widthIn(min = 96.dp, max = 180.dp)
                                        )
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
fun TypingIndicator() {
    val dots = listOf(
        remember { Animatable(0f) },
        remember { Animatable(0f) },
        remember { Animatable(0f) }
    )

    dots.forEachIndexed { index, animatable ->
        LaunchedEffect(animatable) {
            kotlinx.coroutines.delay(index * 160L)
            animatable.animateTo(
                targetValue = 1f,
                animationSpec = infiniteRepeatable(
                    animation = tween(durationMillis = 600, easing = LinearEasing),
                    repeatMode = RepeatMode.Reverse
                )
            )
        }
    }

    Row(
        modifier = Modifier
            .padding(horizontal = 24.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        NexoraLogoBadge(
            size = 28.dp,
            showGlow = false
        )
        Spacer(modifier = Modifier.width(4.dp))
        dots.forEach { anim ->
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(
                        FuturisticGoldPrimary.copy(alpha = 0.3f + (anim.value * 0.7f))
                    )
            )
        }
    }
}

data class OfficeDocCardInfo(
    val id: String,
    val title: String,
    val typeName: String,
    val fileName: String,
    val wordId: String = "",
    val wordFileName: String = "",
    val pdfId: String = "",
    val pdfFileName: String = ""
)

fun extractOfficeDocInfo(content: String, fileName: String?): OfficeDocCardInfo? {
    if (content.contains("[OFFICE_DOC:")) {
        val tag = content.substringAfter("[OFFICE_DOC:").substringBefore("]")
        val pairs = tag.split(";").associate {
            val key = it.substringBefore("=").trim()
            val value = it.substringAfter("=").trim()
            key to value
        }
        val id = pairs["id"] ?: "doc_${System.currentTimeMillis()}"
        val title = pairs["title"] ?: "Office Document"
        val typeName = pairs["type"] ?: "PDF"
        val file = pairs["filename"] ?: (fileName ?: "Nexora_Document.pdf")
        val wordId = pairs["word_id"] ?: ""
        val wordFileName = pairs["word_filename"] ?: ""
        val pdfId = pairs["pdf_id"] ?: ""
        val pdfFileName = pairs["pdf_filename"] ?: ""
        return OfficeDocCardInfo(id, title, typeName, file, wordId, wordFileName, pdfId, pdfFileName)
    }
    if (!fileName.isNullOrBlank()) {
        val lower = fileName.lowercase()
        if (lower.endsWith(".pdf") || lower.endsWith(".docx") || lower.endsWith(".xlsx") || lower.endsWith(".pptx") || lower.endsWith(".csv")) {
            val typeName = when {
                lower.endsWith(".docx") -> "WORD"
                lower.endsWith(".xlsx") || lower.endsWith(".csv") -> "EXCEL"
                lower.endsWith(".pptx") -> "POWERPOINT"
                else -> "PDF"
            }
            val title = fileName.substringBeforeLast(".").replace("_", " ")
            return OfficeDocCardInfo(
                id = "doc_${System.currentTimeMillis()}",
                title = title,
                typeName = typeName,
                fileName = fileName
            )
        }
    }
    return null
}

@Composable
fun OfficeDocumentBubbleCard(
    info: OfficeDocCardInfo,
    rawContent: String
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var isSavingPdf by remember { mutableStateOf(false) }
    var isSavingWord by remember { mutableStateOf(false) }

    val docType = try {
        OfficeDocType.valueOf(info.typeName.uppercase())
    } catch (_: Exception) {
        OfficeDocType.PDF
    }

    val effectivePdfFileName = info.pdfFileName.ifBlank {
        if (info.fileName.endsWith(".pdf", ignoreCase = true)) info.fileName else info.fileName.substringBeforeLast(".") + ".pdf"
    }
    val effectiveWordFileName = info.wordFileName.ifBlank {
        if (info.fileName.endsWith(".docx", ignoreCase = true)) info.fileName else info.fileName.substringBeforeLast(".") + ".docx"
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 10.dp),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF0F1424)),
        border = androidx.compose.foundation.BorderStroke(1.2.dp, Color(docType.iconColorHex).copy(alpha = 0.6f))
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            // Header Tags
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = Color(0xFFEF4444).copy(alpha = 0.2f),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFEF4444))
                    ) {
                        Text(
                            text = "PDF READY",
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFEF4444),
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = Color(0xFF2563EB).copy(alpha = 0.2f),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF2563EB))
                    ) {
                        Text(
                            text = "WORD DOCX",
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF60A5FA),
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }

                Text(
                    text = "✓ Perfect Generation",
                    fontSize = 11.sp,
                    color = Color(0xFF10B981),
                    fontWeight = FontWeight.SemiBold
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = info.title,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )

            Text(
                text = "📁 $effectivePdfFileName  |  📁 $effectiveWordFileName",
                fontSize = 10.5.sp,
                color = Color(0xFF94A3B8),
                fontFamily = JetBrainsMonoFontFamily
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Primary Download Buttons Row: PDF + Word (.docx)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // PDF Download
                Button(
                    onClick = {
                        isSavingPdf = true
                        scope.launch {
                            val cachedPdf = if (info.pdfId.isNotBlank()) OfficeDocumentGenerator.getArtifact(info.pdfId) else null
                            val bytes = cachedPdf?.fileBytes ?: OfficeDocumentGenerator.createPdfArtifact(info.title, rawContent, OfficeDocType.PDF).fileBytes

                            val res = DeviceMediaFileManager.saveOfficeDocumentToDevice(
                                context = context,
                                fileBytes = bytes,
                                fileName = effectivePdfFileName,
                                mimeType = "application/pdf"
                            )
                            isSavingPdf = false
                            res.onSuccess { (_, path) ->
                                Toast.makeText(context, "PDF saved to $path", Toast.LENGTH_LONG).show()
                            }.onFailure { e ->
                                Toast.makeText(context, "Save error: ${e.message}", Toast.LENGTH_SHORT).show()
                            }
                        }
                    },
                    enabled = !isSavingPdf,
                    modifier = Modifier.weight(1f).height(38.dp),
                    shape = RoundedCornerShape(8.dp),
                    colors = androidx.compose.material3.ButtonDefaults.buttonColors(containerColor = Color(0xFFDC2626))
                ) {
                    if (isSavingPdf) {
                        CircularProgressIndicator(color = Color.White, modifier = Modifier.size(14.dp), strokeWidth = 2.dp)
                    } else {
                        Icon(Icons.Default.Download, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("PDF", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 11.5.sp)
                    }
                }

                // Word DOCX Download
                Button(
                    onClick = {
                        isSavingWord = true
                        scope.launch {
                            val cachedWord = if (info.wordId.isNotBlank()) OfficeDocumentGenerator.getArtifact(info.wordId) else null
                            val bytes = cachedWord?.fileBytes ?: OfficeDocumentGenerator.createWordDocxArtifact(info.title, rawContent).fileBytes

                            val res = DeviceMediaFileManager.saveOfficeDocumentToDevice(
                                context = context,
                                fileBytes = bytes,
                                fileName = effectiveWordFileName,
                                mimeType = "application/vnd.openxmlformats-officedocument.wordprocessingml.document"
                            )
                            isSavingWord = false
                            res.onSuccess { (_, path) ->
                                Toast.makeText(context, "Word docx saved to $path", Toast.LENGTH_LONG).show()
                            }.onFailure { e ->
                                Toast.makeText(context, "Save error: ${e.message}", Toast.LENGTH_SHORT).show()
                            }
                        }
                    },
                    enabled = !isSavingWord,
                    modifier = Modifier.weight(1f).height(38.dp),
                    shape = RoundedCornerShape(8.dp),
                    colors = androidx.compose.material3.ButtonDefaults.buttonColors(containerColor = Color(0xFF2563EB))
                ) {
                    if (isSavingWord) {
                        CircularProgressIndicator(color = Color.White, modifier = Modifier.size(14.dp), strokeWidth = 2.dp)
                    } else {
                        Icon(Icons.Default.Download, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Word (.docx)", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 11.5.sp)
                    }
                }

                // Share Button
                Button(
                    onClick = {
                        val cached = OfficeDocumentGenerator.getArtifact(info.id)
                        val bytes = cached?.fileBytes ?: OfficeDocumentGenerator.createPdfArtifact(info.title, rawContent, docType).fileBytes

                        DeviceMediaFileManager.shareOfficeDocument(
                            context = context,
                            fileBytes = bytes,
                            fileName = info.fileName,
                            mimeType = docType.mimeType,
                            title = info.title
                        )
                    },
                    modifier = Modifier.height(38.dp),
                    shape = RoundedCornerShape(8.dp),
                    colors = androidx.compose.material3.ButtonDefaults.buttonColors(containerColor = Color(0xFF1E2844))
                ) {
                    Icon(Icons.Default.Share, contentDescription = "Share", tint = Color.White, modifier = Modifier.size(14.dp))
                }

                // Copy Text Button
                Button(
                    onClick = {
                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        val clean = com.example.util.ResponseTextCleaner.cleanStarsAndHashtags(rawContent.substringBefore("[OFFICE_DOC:"))
                        clipboard.setPrimaryClip(ClipData.newPlainText(info.title, clean))
                        Toast.makeText(context, "Document text copied", Toast.LENGTH_SHORT).show()
                    },
                    modifier = Modifier.height(38.dp),
                    shape = RoundedCornerShape(8.dp),
                    colors = androidx.compose.material3.ButtonDefaults.buttonColors(containerColor = Color(0xFF1E2844))
                ) {
                    Icon(Icons.Default.ContentCopy, contentDescription = "Copy", tint = Color.White, modifier = Modifier.size(14.dp))
                }
            }
        }
    }
}
