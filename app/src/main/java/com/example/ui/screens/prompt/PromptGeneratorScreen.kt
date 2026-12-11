package com.example.ui.screens.prompt

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.SuggestionChipDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.repository.AiRepository
import com.example.data.repository.CreationItem
import com.example.data.repository.FirebaseSyncRepository
import com.example.prompt.GeneratedPromptItem
import com.example.prompt.NexoraPromptGeneratorEngine
import com.example.prompt.PromptCategory
import com.example.prompt.PromptDetailLevel
import com.example.prompt.PromptFramework
import com.example.prompt.PromptGeneratorConfig
import com.example.prompt.PromptOutputFormat
import com.example.ui.components.NexoraBrandedBackground
import com.example.ui.components.UniversalQrDialog
import com.example.ui.theme.Nexarvis3DBevelBorderGradient
import com.example.ui.theme.Nexarvis3DCardSurfaceGradient
import com.example.ui.theme.Nexarvis3DElevatedSurfaceGradient
import com.example.ui.theme.Nexarvis3DPrimaryGradient
import com.example.ui.theme.Nexarvis3DVioletBlueGradient
import com.example.ui.theme.Nexarvis3DWhiteGlowHighlight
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
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun PromptGeneratorScreen(
    aiRepository: AiRepository,
    userId: Long,
    onBack: () -> Unit,
    onSendToChat: (String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()
    val firebaseSync = remember { FirebaseSyncRepository() }

    var selectedCategory by remember { mutableStateOf(PromptCategory.CHAT_REASONING) }
    var rawIdea by remember { mutableStateOf("") }
    var selectedFramework by remember { mutableStateOf(PromptFramework.STRUCTURED_PRO) }
    var selectedTone by remember { mutableStateOf("Professional") }
    var selectedDetail by remember { mutableStateOf(PromptDetailLevel.BALANCED) }
    var selectedOutputFormat by remember { mutableStateOf(PromptOutputFormat.READY_PROMPT) }

    var showAdvancedOptions by remember { mutableStateOf(false) }
    var customPersona by remember { mutableStateOf("") }
    var avoidConstraints by remember { mutableStateOf("") }

    var isGenerating by remember { mutableStateOf(false) }
    var generatedPromptText by remember { mutableStateOf("") }
    var generatedSourceLabel by remember { mutableStateOf("Nexora Prompt Architect") }
    var showQrDialog by remember { mutableStateOf(false) }

    val promptHistory = remember { mutableStateListOf<GeneratedPromptItem>() }
    var activeItemId by remember { mutableStateOf<String?>(null) }

    val qualityReport = remember(generatedPromptText) {
        NexoraPromptGeneratorEngine.scorePrompt(generatedPromptText)
    }
    val animatedScoreFraction by animateFloatAsState(
        targetValue = (qualityReport.score / 100f).coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 500),
        label = "promptScore"
    )

    fun copyToClipboard(text: String, label: String = "Copied prompt to clipboard") {
        if (text.isBlank()) return
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText("Nexora AI Prompt", text))
        Toast.makeText(context, label, Toast.LENGTH_SHORT).show()
    }

    fun sharePromptText(text: String) {
        if (text.isBlank()) return
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "Nexora AI Master Prompt")
            putExtra(Intent.EXTRA_TEXT, text)
        }
        context.startActivity(Intent.createChooser(intent, "Share Prompt"))
    }

    fun runPromptGeneration(useIdeaOverride: String? = null) {
        if (isGenerating) return
        val effectiveIdea = (useIdeaOverride ?: rawIdea).trim().ifBlank {
            selectedCategory.quickTemplates.first().second
        }
        if (rawIdea.isBlank()) {
            rawIdea = effectiveIdea
        }

        val config = PromptGeneratorConfig(
            category = selectedCategory,
            rawIdea = effectiveIdea,
            framework = selectedFramework,
            tone = selectedTone,
            detailLevel = selectedDetail,
            outputFormat = selectedOutputFormat,
            customPersona = customPersona,
            avoidConstraints = avoidConstraints
        )

        isGenerating = true
        scope.launch {
            val geminiResult = aiRepository.generateTextOnce(
                prompt = NexoraPromptGeneratorEngine.buildGeminiRequest(config),
                systemInstruction = NexoraPromptGeneratorEngine.GEMINI_SYSTEM_INSTRUCTION,
                maxOutputTokens = 768,
                fastMode = true
            )
            val aiPrompt = NexoraPromptGeneratorEngine.sanitizeGeneratedPrompt(geminiResult.getOrNull())
            val finalPrompt = aiPrompt ?: NexoraPromptGeneratorEngine.buildOfflineExpertPrompt(config)
            generatedSourceLabel = if (aiPrompt != null) "Gemini Prompt Architect" else "Instant Local Architect"
            generatedPromptText = finalPrompt

            val score = NexoraPromptGeneratorEngine.scorePrompt(finalPrompt).score
            val item = GeneratedPromptItem(
                id = "prompt_${System.currentTimeMillis()}",
                title = NexoraPromptGeneratorEngine.buildPromptTitle(selectedCategory, effectiveIdea),
                category = selectedCategory,
                framework = selectedFramework,
                tone = selectedTone,
                rawIdea = effectiveIdea,
                generatedPrompt = finalPrompt,
                qualityScore = score,
                createdAtLabel = SimpleDateFormat("HH:mm", Locale.US).format(Date())
            )
            promptHistory.add(0, item)
            activeItemId = item.id
            isGenerating = false

            runCatching {
                firebaseSync.saveCreationToFirestore(
                    CreationItem(
                        id = item.id,
                        userId = userId,
                        type = "PROMPT",
                        title = item.title,
                        prompt = item.generatedPrompt,
                        model = "nexora-prompt-generator",
                        metadata = mapOf(
                            "category" to selectedCategory.label,
                            "framework" to selectedFramework.label,
                            "tone" to selectedTone,
                            "score" to score.toString()
                        )
                    )
                )
            }
            listState.animateScrollToItem(1)
        }
    }

    NexoraBrandedBackground {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                TopAppBar(
                    title = {
                        Column {
                            Text(
                                text = "Nexora Prompt Generator",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 18.sp,
                                color = NexarvisWhiteText
                            )
                            Text(
                                text = "AI Prompt Architect • 7 Modes • Copy & Launch",
                                style = MaterialTheme.typography.labelSmall,
                                color = NexarvisCyan
                            )
                        }
                    },
                    navigationIcon = {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier.testTag("prompt_back_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = NexarvisWhiteText
                            )
                        }
                    },
                    actions = {
                        if (generatedPromptText.isNotBlank()) {
                            IconButton(
                                onClick = { showQrDialog = true },
                                modifier = Modifier.testTag("prompt_qr_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.QrCode2,
                                    contentDescription = "Share prompt QR",
                                    tint = NexarvisCyan
                                )
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = NexarvisBg.copy(alpha = 0.88f)
                    )
                )
            }
        ) { padding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.TopCenter
            ) {
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 720.dp)
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // 1. Category Selector Strip
                    item {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "TARGET AI CATEGORY",
                            color = NexarvisCyan,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            letterSpacing = 0.8.sp
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            contentPadding = PaddingValues(vertical = 2.dp)
                        ) {
                            items(PromptCategory.entries) { category ->
                                val selected = category == selectedCategory
                                val shape = RoundedCornerShape(14.dp)
                                Surface(
                                    onClick = {
                                        selectedCategory = category
                                        if (category == PromptCategory.IMAGE_ART || category == PromptCategory.VIDEO_FILM) {
                                            selectedFramework = PromptFramework.CINEMATIC_VISUAL
                                        }
                                    },
                                    shape = shape,
                                    color = if (selected) NexarvisPrimaryBlue else NexarvisSurface,
                                    border = BorderStroke(
                                        1.dp,
                                        if (selected) NexarvisCyan else NexarvisBorder
                                    ),
                                    modifier = Modifier
                                        .height(52.dp)
                                        .shadow(
                                            elevation = if (selected) 8.dp else 4.dp,
                                            shape = shape,
                                            ambientColor = NexarvisCyan.copy(alpha = 0.35f)
                                        )
                                        .testTag("prompt_cat_${category.name.lowercase()}")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 14.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = categoryIcon(category),
                                            contentDescription = category.label,
                                            tint = if (selected) Color.White else NexarvisCyan,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Column {
                                            Text(
                                                text = category.label,
                                                color = if (selected) Color.White else NexarvisWhiteText,
                                                fontSize = 12.5.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                text = category.targetModels,
                                                color = if (selected) Color.White.copy(alpha = 0.82f) else NexarvisSecondaryText,
                                                fontSize = 9.5.sp,
                                                maxLines = 1
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // 2. Generated Master Prompt Output Card (Shown prominently once generated)
                    if (generatedPromptText.isNotBlank() || isGenerating) {
                        item {
                            Prompt3DCard(
                                elevated = true,
                                modifier = Modifier.testTag("prompt_output_card")
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "Generated Master Prompt",
                                            color = NexarvisWhiteText,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 15.5.sp
                                        )
                                        Text(
                                            text = "$generatedSourceLabel • ${selectedCategory.label}",
                                            color = NexarvisCyan,
                                            fontSize = 11.sp
                                        )
                                    }
                                    if (!isGenerating) {
                                        Surface(
                                            shape = RoundedCornerShape(10.dp),
                                            color = NexarvisSuccess.copy(alpha = 0.16f),
                                            border = BorderStroke(1.dp, NexarvisSuccess.copy(alpha = 0.55f))
                                        ) {
                                            Text(
                                                text = "${qualityReport.score}/100 • ${qualityReport.label}",
                                                color = NexarvisSuccess,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                fontFamily = FontFamily.Monospace,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(10.dp))

                                if (isGenerating) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 20.dp),
                                        horizontalArrangement = Arrangement.Center,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(22.dp),
                                            color = NexarvisCyan,
                                            strokeWidth = 2.5.dp
                                        )
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Text(
                                            text = "Engineering high-precision master prompt...",
                                            color = NexarvisWhiteText,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 13.sp
                                        )
                                    }
                                } else {
                                    LinearProgressIndicator(
                                        progress = { animatedScoreFraction },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(5.dp)
                                            .clip(RoundedCornerShape(3.dp)),
                                        color = NexarvisSuccess,
                                        trackColor = NexarvisSurfaceElevated
                                    )

                                    if (qualityReport.checks.isNotEmpty()) {
                                        Spacer(modifier = Modifier.height(8.dp))
                                        FlowRow(
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                            verticalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            qualityReport.checks.forEach { badge ->
                                                Surface(
                                                    shape = RoundedCornerShape(8.dp),
                                                    color = NexarvisBg.copy(alpha = 0.7f),
                                                    border = BorderStroke(1.dp, NexarvisCyan.copy(alpha = 0.35f))
                                                ) {
                                                    Text(
                                                        text = "✓ $badge",
                                                        color = NexarvisCyan,
                                                        fontSize = 10.sp,
                                                        fontWeight = FontWeight.SemiBold,
                                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(10.dp))

                                    OutlinedTextField(
                                        value = generatedPromptText,
                                        onValueChange = { generatedPromptText = it },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("prompt_output_text"),
                                        shape = RoundedCornerShape(14.dp),
                                        minLines = 4,
                                        maxLines = 10,
                                        textStyle = MaterialTheme.typography.bodyMedium.copy(
                                            color = NexarvisWhiteText,
                                            lineHeight = 20.sp
                                        ),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = NexarvisCyan,
                                            unfocusedBorderColor = NexarvisBorder,
                                            focusedContainerColor = NexarvisBg.copy(alpha = 0.85f),
                                            unfocusedContainerColor = NexarvisBg.copy(alpha = 0.75f)
                                        )
                                    )

                                    Spacer(modifier = Modifier.height(12.dp))

                                    // Primary Actions: Copy & Use in AI Chat
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Button(
                                            onClick = { copyToClipboard(generatedPromptText) },
                                            shape = RoundedCornerShape(12.dp),
                                            colors = ButtonDefaults.buttonColors(containerColor = NexarvisPrimaryBlue),
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(48.dp)
                                                .testTag("prompt_copy_button")
                                        ) {
                                            Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("Copy Prompt", fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                                        }
                                        Button(
                                            onClick = { onSendToChat(generatedPromptText) },
                                            shape = RoundedCornerShape(12.dp),
                                            colors = ButtonDefaults.buttonColors(containerColor = NexarvisViolet),
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(48.dp)
                                                .testTag("prompt_send_to_chat_button")
                                        ) {
                                            Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("Run in Chat", fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(8.dp))

                                    // Secondary Actions: Regenerate & Share
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        OutlinedButton(
                                            onClick = { runPromptGeneration() },
                                            shape = RoundedCornerShape(12.dp),
                                            border = BorderStroke(1.dp, NexarvisCyan.copy(alpha = 0.5f)),
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(48.dp)
                                                .testTag("prompt_regenerate_button")
                                        ) {
                                            Icon(Icons.Default.Refresh, contentDescription = null, tint = NexarvisCyan, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("Regenerate", color = NexarvisWhiteText, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                                        }
                                        OutlinedButton(
                                            onClick = { sharePromptText(generatedPromptText) },
                                            shape = RoundedCornerShape(12.dp),
                                            border = BorderStroke(1.dp, NexarvisBorder),
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(48.dp)
                                                .testTag("prompt_share_button")
                                        ) {
                                            Icon(Icons.Default.Share, contentDescription = null, tint = NexarvisCyan, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("Share", color = NexarvisWhiteText, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // 3. Raw Idea Input & Quick Blueprints Card
                    item {
                        Prompt3DCard {
                            Text(
                                text = "Describe Your Idea",
                                color = NexarvisWhiteText,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            )
                            Text(
                                text = "Type a brief concept — Nexora transforms it into a pro-grade ${selectedCategory.label} prompt",
                                color = NexarvisSecondaryText,
                                fontSize = 11.5.sp
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            // Category Quick-Start Blueprints
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(selectedCategory.quickTemplates) { (title, idea) ->
                                    SuggestionChip(
                                        onClick = { rawIdea = idea },
                                        label = {
                                            Text(
                                                text = title,
                                                color = NexarvisWhiteText,
                                                fontSize = 11.5.sp
                                            )
                                        },
                                        colors = SuggestionChipDefaults.suggestionChipColors(
                                            containerColor = NexarvisSurfaceElevated
                                        ),
                                        border = BorderStroke(1.dp, NexarvisBorder)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            OutlinedTextField(
                                value = rawIdea,
                                onValueChange = { rawIdea = it },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("prompt_idea_input"),
                                shape = RoundedCornerShape(14.dp),
                                minLines = 3,
                                maxLines = 6,
                                placeholder = {
                                    Text(
                                        text = selectedCategory.placeholderIdea,
                                        color = NexarvisSecondaryText
                                    )
                                },
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = NexarvisCyan,
                                    unfocusedBorderColor = NexarvisBorder,
                                    focusedTextColor = NexarvisWhiteText,
                                    unfocusedTextColor = NexarvisWhiteText,
                                    focusedContainerColor = NexarvisBg.copy(alpha = 0.65f),
                                    unfocusedContainerColor = NexarvisBg.copy(alpha = 0.5f)
                                )
                            )

                            Spacer(modifier = Modifier.height(14.dp))

                            // Primary 3D Generate Prompt CTA
                            val ctaShape = RoundedCornerShape(16.dp)
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(54.dp)
                                    .shadow(
                                        elevation = 14.dp,
                                        shape = ctaShape,
                                        ambientColor = NexarvisCyan.copy(alpha = 0.45f),
                                        spotColor = NexarvisPrimaryBlue.copy(alpha = 0.6f)
                                    )
                                    .clip(ctaShape)
                                    .background(
                                        if (!isGenerating) Nexarvis3DPrimaryGradient
                                        else SolidColor(NexarvisSurfaceElevated)
                                    )
                                    .border(1.dp, Color.White.copy(alpha = 0.3f), ctaShape)
                                    .clickable(enabled = !isGenerating) { runPromptGeneration() }
                                    .testTag("prompt_generate_button"),
                                contentAlignment = Alignment.Center
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    if (isGenerating) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(18.dp),
                                            color = Color.White,
                                            strokeWidth = 2.dp
                                        )
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Text(
                                            text = "Generating Master Prompt...",
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.5.sp
                                        )
                                    } else {
                                        Icon(
                                            imageVector = Icons.Default.AutoAwesome,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = "Generate Master Prompt",
                                            color = Color.White,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 15.sp
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // 4. Prompt Engineering Controls (Framework, Tone, Detail, Output Format)
                    item {
                        Prompt3DCard {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Tune,
                                    contentDescription = null,
                                    tint = NexarvisCyan,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Prompt Architecture Controls",
                                    color = NexarvisWhiteText,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp
                                )
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            Text(
                                text = "Framework",
                                color = NexarvisSecondaryText,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                PromptFramework.entries.forEach { fw ->
                                    val sel = fw == selectedFramework
                                    FilterChip(
                                        selected = sel,
                                        onClick = { selectedFramework = fw },
                                        label = {
                                            Text(
                                                text = fw.label,
                                                fontSize = 12.sp,
                                                fontWeight = if (sel) FontWeight.Bold else FontWeight.Medium
                                            )
                                        },
                                        colors = FilterChipDefaults.filterChipColors(
                                            containerColor = NexarvisSurface,
                                            labelColor = NexarvisSecondaryText,
                                            selectedContainerColor = NexarvisPrimaryBlue.copy(alpha = 0.28f),
                                            selectedLabelColor = NexarvisWhiteText
                                        ),
                                        border = FilterChipDefaults.filterChipBorder(
                                            enabled = true,
                                            selected = sel,
                                            borderColor = NexarvisBorder,
                                            selectedBorderColor = NexarvisCyan
                                        )
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            Text(
                                text = "Tone & Style",
                                color = NexarvisSecondaryText,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                NexoraPromptGeneratorEngine.TONES.forEach { tone ->
                                    val sel = tone == selectedTone
                                    FilterChip(
                                        selected = sel,
                                        onClick = { selectedTone = tone },
                                        label = { Text(tone, fontSize = 12.sp) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            containerColor = NexarvisSurface,
                                            labelColor = NexarvisSecondaryText,
                                            selectedContainerColor = NexarvisViolet.copy(alpha = 0.28f),
                                            selectedLabelColor = NexarvisWhiteText
                                        ),
                                        border = FilterChipDefaults.filterChipBorder(
                                            enabled = true,
                                            selected = sel,
                                            borderColor = NexarvisBorder,
                                            selectedBorderColor = NexarvisViolet
                                        )
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            Text(
                                text = "Detail Depth",
                                color = NexarvisSecondaryText,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                PromptDetailLevel.entries.forEach { depth ->
                                    val sel = depth == selectedDetail
                                    Surface(
                                        onClick = { selectedDetail = depth },
                                        shape = RoundedCornerShape(12.dp),
                                        color = if (sel) NexarvisPrimaryBlue else NexarvisSurfaceElevated,
                                        border = BorderStroke(1.dp, if (sel) NexarvisCyan else NexarvisBorder),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(
                                                text = depth.label,
                                                color = Color.White,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 12.sp
                                            )
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            Text(
                                text = "Output Format",
                                color = NexarvisSecondaryText,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                PromptOutputFormat.entries.forEach { fmt ->
                                    val sel = fmt == selectedOutputFormat
                                    FilterChip(
                                        selected = sel,
                                        onClick = { selectedOutputFormat = fmt },
                                        label = { Text(fmt.label, fontSize = 11.5.sp) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            containerColor = NexarvisSurface,
                                            labelColor = NexarvisSecondaryText,
                                            selectedContainerColor = NexarvisSuccess.copy(alpha = 0.24f),
                                            selectedLabelColor = NexarvisWhiteText
                                        ),
                                        border = FilterChipDefaults.filterChipBorder(
                                            enabled = true,
                                            selected = sel,
                                            borderColor = NexarvisBorder,
                                            selectedBorderColor = NexarvisSuccess
                                        )
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            // Optional Persona & Negative / Constraints Drawer
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(NexarvisBg.copy(alpha = 0.55f))
                                    .clickable { showAdvancedOptions = !showAdvancedOptions }
                                    .padding(horizontal = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Optional Role / Persona & Negative Constraints",
                                    color = NexarvisCyan,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Icon(
                                    imageVector = if (showAdvancedOptions) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                    contentDescription = "Toggle advanced options",
                                    tint = NexarvisCyan
                                )
                            }

                            AnimatedVisibility(visible = showAdvancedOptions) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 10.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedTextField(
                                        value = customPersona,
                                        onValueChange = { customPersona = it },
                                        label = { Text("Custom Role / Persona (optional)", fontSize = 12.sp) },
                                        singleLine = true,
                                        shape = RoundedCornerShape(12.dp),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = NexarvisCyan,
                                            unfocusedBorderColor = NexarvisBorder,
                                            focusedTextColor = NexarvisWhiteText,
                                            unfocusedTextColor = NexarvisWhiteText
                                        ),
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    OutlinedTextField(
                                        value = avoidConstraints,
                                        onValueChange = { avoidConstraints = it },
                                        label = { Text("Negative Prompt / Avoid (optional)", fontSize = 12.sp) },
                                        singleLine = true,
                                        shape = RoundedCornerShape(12.dp),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = NexarvisCyan,
                                            unfocusedBorderColor = NexarvisBorder,
                                            focusedTextColor = NexarvisWhiteText,
                                            unfocusedTextColor = NexarvisWhiteText
                                        ),
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }
                        }
                    }

                    // 5. Session Prompt History Vault
                    if (promptHistory.isNotEmpty()) {
                        item {
                            Prompt3DCard(modifier = Modifier.testTag("prompt_history_vault")) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Session Prompt Vault (${promptHistory.size})",
                                        color = NexarvisWhiteText,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp
                                    )
                                    Text(
                                        text = "Tap to load",
                                        color = NexarvisCyan,
                                        fontSize = 11.sp
                                    )
                                }
                                Spacer(modifier = Modifier.height(10.dp))
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    items(promptHistory, key = { it.id }) { item ->
                                        val isSelected = item.id == activeItemId
                                        val cardShape = RoundedCornerShape(14.dp)
                                        Column(
                                            modifier = Modifier
                                                .width(230.dp)
                                                .clip(cardShape)
                                                .background(
                                                    if (isSelected) NexarvisSurfaceElevated
                                                    else NexarvisBg.copy(alpha = 0.8f)
                                                )
                                                .border(
                                                    width = if (isSelected) 1.5.dp else 1.dp,
                                                    color = if (isSelected) NexarvisCyan else NexarvisBorder,
                                                    shape = cardShape
                                                )
                                                .clickable {
                                                    activeItemId = item.id
                                                    selectedCategory = item.category
                                                    selectedFramework = item.framework
                                                    selectedTone = item.tone
                                                    rawIdea = item.rawIdea
                                                    generatedPromptText = item.generatedPrompt
                                                }
                                                .padding(12.dp)
                                        ) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = "${item.category.shortLabel.uppercase()} • ${item.qualityScore}/100",
                                                    color = NexarvisCyan,
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    fontFamily = FontFamily.Monospace
                                                )
                                                IconButton(
                                                    onClick = {
                                                        val idx = promptHistory.indexOfFirst { it.id == item.id }
                                                        if (idx >= 0) {
                                                            promptHistory[idx] = item.copy(isStarred = !item.isStarred)
                                                        }
                                                    },
                                                    modifier = Modifier.size(32.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = if (item.isStarred) Icons.Default.Star else Icons.Default.StarBorder,
                                                        contentDescription = "Star prompt",
                                                        tint = if (item.isStarred) Color(0xFFFFB547) else NexarvisSecondaryText,
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                }
                                            }
                                            Text(
                                                text = item.title,
                                                color = NexarvisWhiteText,
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                text = item.generatedPrompt,
                                                color = NexarvisSecondaryText,
                                                fontSize = 11.sp,
                                                maxLines = 3,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Spacer(modifier = Modifier.height(8.dp))
                                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                Surface(
                                                    onClick = { copyToClipboard(item.generatedPrompt) },
                                                    shape = RoundedCornerShape(8.dp),
                                                    color = NexarvisSurface,
                                                    border = BorderStroke(1.dp, NexarvisBorder),
                                                    modifier = Modifier.weight(1f).height(36.dp)
                                                ) {
                                                    Box(contentAlignment = Alignment.Center) {
                                                        Text("Copy", color = NexarvisWhiteText, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                                                    }
                                                }
                                                Surface(
                                                    onClick = { onSendToChat(item.generatedPrompt) },
                                                    shape = RoundedCornerShape(8.dp),
                                                    color = NexarvisPrimaryBlue.copy(alpha = 0.28f),
                                                    border = BorderStroke(1.dp, NexarvisCyan.copy(alpha = 0.5f)),
                                                    modifier = Modifier.weight(1f).height(36.dp)
                                                ) {
                                                    Box(contentAlignment = Alignment.Center) {
                                                        Text("Chat", color = NexarvisCyan, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    item { Spacer(modifier = Modifier.height(28.dp)) }
                }
            }
        }
    }

    if (showQrDialog && generatedPromptText.isNotBlank()) {
        UniversalQrDialog(
            initialContent = generatedPromptText,
            initialTitle = "Share Master Prompt QR",
            onDismiss = { showQrDialog = false }
        )
    }
}

private fun categoryIcon(category: PromptCategory): ImageVector = when (category) {
    PromptCategory.IMAGE_ART -> Icons.Default.Image
    PromptCategory.VIDEO_FILM -> Icons.Default.Movie
    PromptCategory.CHAT_REASONING -> Icons.Default.Forum
    PromptCategory.CODE_APPS -> Icons.Default.Code
    PromptCategory.MUSIC_AUDIO -> Icons.Default.LibraryMusic
    PromptCategory.WRITING_MARKETING -> Icons.Default.EditNote
    PromptCategory.STUDY_RESEARCH -> Icons.Default.School
}

@Composable
private fun Prompt3DCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 20.dp,
    elevated: Boolean = false,
    contentPadding: Dp = 16.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = if (elevated) 14.dp else 10.dp,
                shape = shape,
                ambientColor = NexarvisPrimaryBlue.copy(alpha = 0.24f),
                spotColor = Color.Black.copy(alpha = 0.65f)
            )
            .clip(shape)
            .background(
                if (elevated) Nexarvis3DElevatedSurfaceGradient else Nexarvis3DCardSurfaceGradient
            )
            .border(1.dp, Nexarvis3DBevelBorderGradient, shape)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(22.dp)
                .background(Nexarvis3DWhiteGlowHighlight)
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(contentPadding),
            content = content
        )
    }
}
