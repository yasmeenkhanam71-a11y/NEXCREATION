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

    // Extract thinking process if present (<think>...</think> or [Thought: ...])
    val (thoughtText, rawContent) = remember(message.content) {
        extractThinkingAndContent(message.content)
    }

    // Clean stars (*) and hashtags (#) from AI response content
    val cleanContent = remember(rawContent, isUser) {
        if (!isUser) ResponseTextCleaner.cleanStarsAndHashtags(rawContent) else rawContent
    }

    // Extract artifact if present (<antArtifact> or html/react/python code blocks with headers)
    val detectedArtifacts = remember(message.content) {
        extractClaudeArtifacts(cleanContent)
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp, horizontal = 12.dp),
        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start,
        verticalAlignment = Alignment.Top
    ) {
        if (!isUser) {
            // NEXORA AI Badge
            NexoraLogoBadge(
                size = 36.dp,
                showGlow = false
            )
            Spacer(modifier = Modifier.width(8.dp))
        }

        Column(
            modifier = Modifier.widthIn(max = 330.dp),
            horizontalAlignment = if (isUser) Alignment.End else Alignment.Start
        ) {
            // Thinking Process Accordion (Claude 3.7 / o1 / DeepSeek CoT)
            if (!isUser && !thoughtText.isNullOrBlank()) {
                val cleanThought = remember(thoughtText) {
                    ResponseTextCleaner.cleanStarsAndHashtags(thoughtText)
                }
                ThinkingProcessCard(
                    thoughtContent = cleanThought,
                    thoughtTokens = (cleanThought.length * 1.3).toInt() + 150,
                    thinkingTimeSeconds = (cleanThought.length / 180f).coerceIn(2.4f, 14.5f),
                    initiallyExpanded = false
                )
                Spacer(modifier = Modifier.height(4.dp))
            }

            Card(
                shape = RoundedCornerShape(
                    topStart = 18.dp,
                    topEnd = 18.dp,
                    bottomStart = if (isUser) 18.dp else 4.dp,
                    bottomEnd = if (isUser) 4.dp else 18.dp
                ),
                colors = CardDefaults.cardColors(
                    containerColor = if (isUser) {
                        Color(0xFF20263C)
                    } else {
                        Color(0xFF131726)
                    }
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                border = androidx.compose.foundation.BorderStroke(
                    1.dp,
                    if (isUser) FuturisticGoldPrimary.copy(alpha = 0.4f) else Color(0xFF252B44)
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
                        // Render Content (Supports Markdown Code Blocks, Headings, Math)
                        RichTextRenderer(
                            text = cleanContent,
                            textColor = if (isUser) {
                                Color.White
                            } else {
                                Color(0xFFECEFF4)
                            },
                            onOpenArtifact = { artifact ->
                                selectedArtifactForStudio = artifact
                            }
                        )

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

            // Action Buttons Row (Copy, Speak, Edit, Regenerate, Delete)
            if (!isEditing && message.content.isNotBlank()) {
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
            // User Avatar
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(FuturisticGoldPrimary),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = "You",
                    tint = Color.Black,
                    modifier = Modifier.size(20.dp)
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

/**
 * Extracts Thinking (CoT) block from response
 */
fun extractThinkingAndContent(raw: String): Pair<String?, String> {
    if (raw.contains("<think>") && raw.contains("</think>")) {
        val startIndex = raw.indexOf("<think>") + 7
        val endIndex = raw.indexOf("</think>")
        val thought = raw.substring(startIndex, endIndex).trim()
        val clean = (raw.substring(0, startIndex - 7) + raw.substring(endIndex + 8)).trim()
        return Pair(thought, clean)
    } else if (raw.startsWith("Thought:") || raw.startsWith("[Thinking Process:")) {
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
            return Pair(thoughtLines.joinToString("\n").replace("Thought:", "").trim(), contentLines.joinToString("\n").trim())
        }
    }
    return Pair(null, raw)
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

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF0F121C)),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF262E48))
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = language.uppercase(),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = FuturisticCyanAccent
                                )
                                if (language.lowercase() in listOf("html", "javascript", "react", "svg", "python", "kotlin")) {
                                    Spacer(modifier = Modifier.width(6.dp))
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
                                        Icon(Icons.Default.Layers, contentDescription = null, tint = FuturisticGoldPrimary, modifier = Modifier.size(14.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Open in Studio", fontSize = 10.5.sp, color = FuturisticGoldPrimary, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }

                            IconButton(
                                onClick = {
                                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                    clipboard.setPrimaryClip(ClipData.newPlainText("Code", codeContent))
                                    Toast.makeText(context, "Code copied", Toast.LENGTH_SHORT).show()
                                },
                                modifier = Modifier.size(24.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ContentCopy,
                                    contentDescription = "Copy code",
                                    tint = Color.LightGray,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = codeContent,
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 12.sp,
                            color = Color(0xFFCDD6F4),
                            lineHeight = 17.sp
                        )
                    }
                }
            } else {
                // Regular formatted text (all stars and hashtags removed, clean formatting preserved)
                if (part.isNotBlank()) {
                    val cleanAnnotatedText = remember(part) {
                        ResponseTextCleaner.buildCleanAnnotatedString(part.trim())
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
