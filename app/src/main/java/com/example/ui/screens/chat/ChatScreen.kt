package com.example.ui.screens.chat

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import android.speech.RecognizerIntent
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CompareArrows
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.ElectricBolt
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Hearing
import androidx.compose.material.icons.filled.Hub
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.SuggestionChipDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ai.NexoraIntelligenceMode
import com.example.data.repository.AiRepository
import com.example.data.repository.ChatbotRole
import com.example.ui.components.CameraCaptureDialog
import com.example.ui.components.ChatFlashcardsDialog
import com.example.ui.components.ChatQuizDialog
import com.example.ui.components.ClaudeArtifact
import com.example.ui.components.ClaudeArtifactStudioDialog
import com.example.ui.components.ClaudeProjectsDialog
import com.example.ui.components.ConsensusArenaDialog
import com.example.ui.components.DeepThinkingHud
import com.example.ui.components.HandsFreeVoiceQuestioningDialog
import com.example.ui.components.MindGraphDialog
import com.example.ui.components.ModelArenaDialog
import com.example.ui.components.NexoraLogoBadge
import com.example.ui.components.NexoraCosmicBrandHeader
import com.example.ui.components.TopAiModelSelectorDialog
import com.example.ui.theme.FuturisticCyanAccent
import com.example.ui.theme.FuturisticGoldPrimary
import com.example.ui.theme.FuturisticGoldLight
import com.example.ui.theme.FuturisticPurpleAccent
import com.example.ui.theme.PrimaryIndigo
import com.example.ui.theme.SecondaryCyan
import com.example.ui.viewmodel.AuthViewModel
import com.example.ui.viewmodel.ChatViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ChatScreen(
    authViewModel: AuthViewModel,
    chatViewModel: ChatViewModel,
    onNavigate: (String) -> Unit
) {
    val context = LocalContext.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val scope = rememberCoroutineScope()
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)

    val currentUser by authViewModel.currentUser.collectAsStateWithLifecycle()
    val isDarkTheme by authViewModel.appDarkMode.collectAsStateWithLifecycle()
    val uiState by chatViewModel.uiState.collectAsStateWithLifecycle()
    val messages by chatViewModel.currentMessages.collectAsStateWithLifecycle()
    val conversations by chatViewModel.conversations.collectAsStateWithLifecycle()

    val isListening by chatViewModel.voiceManager.isListening.collectAsStateWithLifecycle()
    val isSpeaking by chatViewModel.voiceManager.isSpeaking.collectAsStateWithLifecycle()

    var inputText by remember { mutableStateOf("") }
    var showCameraDialog by remember { mutableStateOf(false) }
    var showHandsFreeVoiceDialog by remember { mutableStateOf(false) }
    var showModelMenu by remember { mutableStateOf(false) }
    var showTopModelSelector by remember { mutableStateOf(false) }
    var showArenaDialog by remember { mutableStateOf(false) }
    var showProjectsDialog by remember { mutableStateOf(false) }
    var showRoleSheet by remember { mutableStateOf(false) }
    val isOnline by rememberNetworkOnlineState(context)
    var activeClaudeProject by remember { mutableStateOf<com.example.ui.components.ClaudeProject?>(null) }
    var selectedArtifactForDirectOpen by remember { mutableStateOf<com.example.ui.components.ClaudeArtifact?>(null) }
    val listState = rememberLazyListState()

    // Android RecognizerIntent Activity Result Launcher for Hands-Free Voice Questioning
    val speechRecognizerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK && result.data != null) {
            val matches = chatViewModel.voiceManager.parseRecognizerResults(result.data)
            if (matches.isNotEmpty()) {
                val recognizedQuestion = matches[0].trim()
                if (recognizedQuestion.isNotBlank()) {
                    if (chatViewModel.voiceManager.handsFreeAutoSend.value) {
                        chatViewModel.sendMessage(recognizedQuestion)
                    } else {
                        inputText = recognizedQuestion
                    }
                }
            }
        }
    }

    val audioPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            try {
                val intent = chatViewModel.voiceManager.createRecognizerIntent(
                    prompt = when {
                        uiState.selectedRole != null -> "Ask ${uiState.selectedRole!!.title} (Voice)..."
                        uiState.mode == "STUDY" -> "Ask ${uiState.subject} Tutor (Voice)..."
                        else -> "Ask Nexora AI anything (Hands-Free Voice)..."
                    }
                )
                speechRecognizerLauncher.launch(intent)
            } catch (e: Exception) {
                chatViewModel.startVoiceInput("en-US")
            }
        } else {
            Toast.makeText(context, "Microphone permission required for speech questioning", Toast.LENGTH_SHORT).show()
        }
    }

    fun startVoiceQuestioning() {
        val hasPermission = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED

        if (hasPermission) {
            try {
                val intent = chatViewModel.voiceManager.createRecognizerIntent(
                    prompt = when {
                        uiState.selectedRole != null -> "Ask ${uiState.selectedRole!!.title} (Voice)..."
                        uiState.mode == "STUDY" -> "Ask ${uiState.subject} Tutor (Voice)..."
                        else -> "Ask Nexora AI anything (Hands-Free Voice)..."
                    }
                )
                speechRecognizerLauncher.launch(intent)
            } catch (e: Exception) {
                chatViewModel.startVoiceInput("en-US")
            }
        } else {
            audioPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    // Sync input with STT recognized speech if updated
    LaunchedEffect(uiState.editingText) {
        if (uiState.editingText.isNotBlank()) {
            inputText = uiState.editingText
        }
    }

    // Auto-scroll on new message
    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    LaunchedEffect(uiState.isStreaming) {
        if (uiState.isStreaming && messages.isNotEmpty()) {
            listState.scrollToItem(messages.size - 1)
        }
    }

    // Set User ID in Chat ViewModel
    LaunchedEffect(currentUser?.id) {
        chatViewModel.setUserId(currentUser?.id)
    }

    // Image Picker Launcher
    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            try {
                val bitmap = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    ImageDecoder.decodeBitmap(ImageDecoder.createSource(context.contentResolver, uri))
                } else {
                    @Suppress("DEPRECATION")
                    MediaStore.Images.Media.getBitmap(context.contentResolver, uri)
                }
                val base64 = AiRepository.bitmapToBase64(bitmap)
                chatViewModel.attachImage(bitmap, base64, "image_${System.currentTimeMillis()}.jpg")
            } catch (e: Exception) {
                // Handle file decode exception
            }
        }
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet {
                ChatDrawerContent(
                    currentUser = currentUser,
                    conversations = conversations,
                    currentConversationId = uiState.currentConversationId,
                    onSelectConversation = { id ->
                        chatViewModel.selectConversation(id)
                        scope.launch { drawerState.close() }
                    },
                    onNewChat = {
                        chatViewModel.startNewChat()
                        scope.launch { drawerState.close() }
                    },
                    onToggleFavorite = { id, fav -> chatViewModel.toggleFavorite(id, fav) },
                    onDeleteConversation = { id -> chatViewModel.deleteConversation(id) },
                    onNavigate = { route ->
                        scope.launch { drawerState.close() }
                        onNavigate(route)
                    },
                    onRenameConversation = { id, title -> chatViewModel.renameConversation(id, title) },
                    isOnline = isOnline
                )
            }
        }
    ) {
        Scaffold(
            contentWindowInsets = WindowInsets.statusBars,
            topBar = {
                Column(modifier = Modifier.background(com.example.ui.theme.NexoraStudioSurface)) {
                    TopAppBar(
                        title = {
                            // Model Selector Pill matching nexora_ai_multimodal_workspace.html
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = com.example.ui.theme.NexoraStudioSurfaceLowest,
                                border = androidx.compose.foundation.BorderStroke(1.dp, com.example.ui.theme.NexoraStudioBorder),
                                modifier = Modifier
                                    .clickable { showTopModelSelector = true }
                                    .testTag("top_model_selector_trigger")
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(7.dp),
                                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(com.example.ui.theme.NexoraEmerald)
                                    )
                                    Text(
                                        text = when (uiState.selectedModel) {
                                            "nexora-smart" -> "Nexora Smart"
                                            "nexora-reasoning" -> "Nexora Reasoning"
                                            "nexora-fast" -> "Nexora Fast"
                                            "nexora-vision" -> "Nexora Vision"
                                            "nexora-creative" -> "Nexora Creative"
                                            "claude-3-7-sonnet" -> "Claude 3.7"
                                            "deepseek-r1" -> "DeepSeek R1"
                                            "gpt-4o" -> "GPT-4o"
                                            else -> "Nexora Smart"
                                        },
                                        fontFamily = com.example.ui.theme.GeistFontFamily,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = com.example.ui.theme.NexoraInk,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "Multimodal",
                                        fontFamily = com.example.ui.theme.SpaceMonoFontFamily,
                                        fontSize = 10.sp,
                                        color = com.example.ui.theme.NexoraInkMuted
                                    )
                                    Text(
                                        text = "▾",
                                        fontSize = 11.sp,
                                        color = com.example.ui.theme.NexoraInkMuted
                                    )
                                }
                            }
                        },
                        navigationIcon = {
                            IconButton(
                                onClick = { scope.launch { drawerState.open() } },
                                modifier = Modifier.testTag("open_drawer_button")
                            ) {
                                Icon(
                                    Icons.Default.Menu,
                                    contentDescription = "Menu",
                                    tint = com.example.ui.theme.NexoraInk
                                )
                            }
                        },
                        actions = {
                            // System Prompt Pill matching HTML header
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = if (uiState.selectedRole != null) com.example.ui.theme.NexoraOceanContainer else com.example.ui.theme.NexoraStudioSurfaceLowest,
                                border = androidx.compose.foundation.BorderStroke(1.dp, com.example.ui.theme.NexoraStudioBorder),
                                modifier = Modifier
                                    .padding(end = 2.dp)
                                    .clickable { showRoleSheet = true }
                                    .testTag("select_role_button")
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Psychology,
                                        contentDescription = "System prompt",
                                        tint = if (uiState.selectedRole != null) com.example.ui.theme.NexoraOceanOnContainer else com.example.ui.theme.NexoraInkSecondary,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "System",
                                        fontFamily = com.example.ui.theme.GeistFontFamily,
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = if (uiState.selectedRole != null) com.example.ui.theme.NexoraOceanOnContainer else com.example.ui.theme.NexoraInk
                                    )
                                }
                            }

                            IconButton(
                                onClick = { chatViewModel.openQuizDialog() },
                                modifier = Modifier.testTag("top_quiz_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Quiz,
                                    contentDescription = "AI Reinforcement Quiz",
                                    tint = com.example.ui.theme.NexoraInkSecondary,
                                    modifier = Modifier.size(19.dp)
                                )
                            }

                            IconButton(
                                onClick = { chatViewModel.openFlashcardsDialog() },
                                modifier = Modifier.testTag("top_flashcards_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Style,
                                    contentDescription = "Generate Flashcards",
                                    tint = com.example.ui.theme.NexoraInkSecondary,
                                    modifier = Modifier.size(19.dp)
                                )
                            }

                            IconButton(
                                onClick = { showArenaDialog = true },
                                modifier = Modifier.testTag("top_arena_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CompareArrows,
                                    contentDescription = "Model Arena",
                                    tint = com.example.ui.theme.NexoraInkSecondary,
                                    modifier = Modifier.size(19.dp)
                                )
                            }

                            if (isSpeaking) {
                                IconButton(onClick = { chatViewModel.stopSpeaking() }) {
                                    Icon(
                                        imageVector = Icons.Default.Stop,
                                        contentDescription = "Stop speech",
                                        tint = com.example.ui.theme.NexoraEditorialError
                                    )
                                }
                            }

                            IconButton(
                                onClick = { chatViewModel.startNewChat() },
                                modifier = Modifier.testTag("top_new_chat_button")
                            ) {
                                Icon(
                                    Icons.Default.Add,
                                    contentDescription = "New Chat",
                                    tint = com.example.ui.theme.NexoraBurgundy
                                )
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = com.example.ui.theme.NexoraStudioSurface
                        )
                    )
                    androidx.compose.material3.HorizontalDivider(
                        thickness = 1.dp,
                        color = com.example.ui.theme.NexoraStudioBorder
                    )
                }
            },
            bottomBar = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surface)
                        .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom))
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    // Primary [ AI CHAT ] [ AI REASONING ] Mode Selector
                    NexoraModeSelectorBar(
                        activeMode = uiState.intelligenceMode,
                        onSelectMode = { mode -> chatViewModel.selectIntelligenceMode(mode) },
                        modifier = Modifier.padding(bottom = 6.dp)
                    )

                    // Cognitive Reasoning Engine HUD Selector (Horizontally Scrollable)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(bottom = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = if (uiState.deepThinkingEnabled) SecondaryCyan.copy(alpha = 0.15f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                                border = androidx.compose.foundation.BorderStroke(
                                    1.dp,
                                    if (uiState.deepThinkingEnabled) SecondaryCyan else Color.Transparent
                                ),
                                modifier = Modifier
                                    .clickable { chatViewModel.toggleDeepThinking(!uiState.deepThinkingEnabled) }
                                    .testTag("toggle_deep_thinking_button")
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Psychology,
                                        contentDescription = "Toggle Deep Analyst reasoning",
                                        tint = if (uiState.deepThinkingEnabled) SecondaryCyan else Color.Gray,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = if (uiState.deepThinkingEnabled) "Deep Analyst: ON" else "Fast Mode",
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (uiState.deepThinkingEnabled) SecondaryCyan else Color.Gray
                                    )
                                }
                            }

                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = if (uiState.enableGoogleSearch) Color(0xFF10B981).copy(alpha = 0.18f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                                border = androidx.compose.foundation.BorderStroke(
                                    1.dp,
                                    if (uiState.enableGoogleSearch) Color(0xFF10B981) else Color.Transparent
                                ),
                                modifier = Modifier
                                    .clickable { chatViewModel.toggleGoogleSearch() }
                                    .testTag("toggle_web_search_button")
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Search,
                                        contentDescription = "Toggle Live Web Search",
                                        tint = if (uiState.enableGoogleSearch) Color(0xFF34D399) else Color.Gray,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = if (uiState.enableGoogleSearch) "Web Search: ON" else "Web Search",
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (uiState.enableGoogleSearch) Color(0xFF34D399) else Color.Gray
                                    )
                                }
                            }

                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = FuturisticGoldPrimary.copy(alpha = 0.12f),
                                border = androidx.compose.foundation.BorderStroke(1.dp, FuturisticGoldPrimary.copy(alpha = 0.4f)),
                                modifier = Modifier
                                    .clickable {
                                        val lastPrompt = messages.lastOrNull { it.role == "user" }?.content ?: "Deep Reasoning Consensus"
                                        chatViewModel.openConsensusArena(lastPrompt)
                                    }
                                    .testTag("bottom_consensus_arena_btn")
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Security,
                                        contentDescription = null,
                                        tint = FuturisticGoldPrimary,
                                        modifier = Modifier.size(12.dp)
                                    )
                                    Spacer(modifier = Modifier.width(3.dp))
                                    Text(
                                        text = "AI Consensus",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = FuturisticGoldPrimary
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.width(6.dp))

                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = PrimaryIndigo.copy(alpha = 0.15f),
                                border = androidx.compose.foundation.BorderStroke(1.dp, PrimaryIndigo.copy(alpha = 0.4f)),
                                modifier = Modifier
                                    .clickable {
                                        val lastMsg = messages.lastOrNull { it.role == "model" }
                                        val topic = messages.lastOrNull { it.role == "user" }?.content?.take(30) ?: "Knowledge Matrix"
                                        chatViewModel.openMindGraph(topic, lastMsg?.content ?: "Deep Knowledge Matrix")
                                    }
                                    .testTag("bottom_mind_graph_btn")
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Hub,
                                        contentDescription = null,
                                        tint = Color(0xFFA5B4FC),
                                        modifier = Modifier.size(12.dp)
                                    )
                                    Spacer(modifier = Modifier.width(3.dp))
                                    Text(
                                        text = "Concept Graph",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFFA5B4FC)
                                    )
                                }
                            }
                        }
                    }

                    // Dynamic Context-Aware AI Options (Automatically suggested and updated)
                    if (uiState.autoSuggestedOptions.isNotEmpty() && !uiState.isStreaming) {
                        LazyRow(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 6.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            items(uiState.autoSuggestedOptions) { opt ->
                                SuggestionChip(
                                    onClick = { chatViewModel.sendMessage(opt.command) },
                                    label = {
                                        Text(
                                            opt.title.removePrefix(opt.icon).trim(),
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    },
                                    icon = { Text(opt.icon, fontSize = 13.sp) },
                                    shape = RoundedCornerShape(16.dp),
                                    colors = SuggestionChipDefaults.suggestionChipColors(
                                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                                        labelColor = MaterialTheme.colorScheme.onSurface
                                    ),
                                    border = SuggestionChipDefaults.suggestionChipBorder(
                                        enabled = true,
                                        borderColor = FuturisticGoldPrimary.copy(alpha = 0.35f)
                                    )
                                )
                            }
                        }
                    }

                    // Attachment preview bar
                    AnimatedVisibility(visible = uiState.attachedImageBitmap != null) {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 8.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                uiState.attachedImageBitmap?.let { bmp ->
                                    Image(
                                        bitmap = bmp.asImageBitmap(),
                                        contentDescription = "Attachment preview",
                                        modifier = Modifier
                                            .size(50.dp)
                                            .clip(RoundedCornerShape(8.dp)),
                                        contentScale = ContentScale.Crop
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = uiState.attachedFileName ?: "Image Attached",
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = "Ready to analyze with Neural Vision",
                                        style = MaterialTheme.typography.bodySmall,
                                        fontSize = 11.sp,
                                        color = SecondaryCyan
                                    )
                                }
                                IconButton(onClick = { chatViewModel.removeAttachment() }) {
                                    Icon(Icons.Default.Close, contentDescription = "Remove attachment")
                                }
                            }
                        }
                    }

                    // Active Chat Context Strip
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = com.example.ui.theme.NexoraOceanContainer,
                            border = androidx.compose.foundation.BorderStroke(
                                1.dp,
                                com.example.ui.theme.NexoraOceanBlue.copy(alpha = 0.4f)
                            ),
                            modifier = Modifier
                                .clickable { chatViewModel.setInputMode("CHAT") }
                                .testTag("mode_chat_btn")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ChatBubble,
                                    contentDescription = null,
                                    modifier = Modifier.size(13.dp),
                                    tint = com.example.ui.theme.NexoraOceanOnContainer
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = "AI Chat",
                                    fontFamily = com.example.ui.theme.GeistFontFamily,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = com.example.ui.theme.NexoraOceanOnContainer
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(50),
                            color = com.example.ui.theme.NexoraStudioSurfaceLow,
                            border = androidx.compose.foundation.BorderStroke(
                                1.dp,
                                com.example.ui.theme.NexoraStudioBorder
                            ),
                            modifier = Modifier
                                .clickable { onNavigate("prompt_generator") }
                                .testTag("chat_open_prompt_generator_btn")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AutoAwesome,
                                    contentDescription = null,
                                    modifier = Modifier.size(13.dp),
                                    tint = com.example.ui.theme.NexarvisCyan
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = "Prompt Generator",
                                    fontFamily = com.example.ui.theme.GeistFontFamily,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = com.example.ui.theme.NexoraInkSecondary
                                )
                            }
                        }

                        Spacer(modifier = Modifier.weight(1f))

                        Text(
                            text = "1M ctx",
                            fontFamily = com.example.ui.theme.SpaceMonoFontFamily,
                            fontSize = 10.sp,
                            color = com.example.ui.theme.NexoraInkMuted,
                            fontWeight = FontWeight.Medium
                        )
                    }

                    // Docked Multimodal Prompt Composer (#FFFFFF card, #E2D9D8 border, Live voice pill + Burgundy Send prompt ↑ pill)
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = com.example.ui.theme.NexoraStudioSurfaceLowest,
                        border = androidx.compose.foundation.BorderStroke(1.dp, com.example.ui.theme.NexoraStudioBorder),
                        shadowElevation = 2.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            OutlinedTextField(
                                value = inputText,
                                onValueChange = { inputText = it },
                                placeholder = {
                                    Text(
                                        when {
                                            uiState.enableGoogleSearch -> "Search the web with live grounding..."
                                            uiState.enableGoogleMaps -> "Ask about places, routes & landmarks..."
                                            uiState.selectedRole != null -> "Ask ${uiState.selectedRole!!.title}..."
                                            uiState.mode == "STUDY" -> "Ask ${uiState.subject} tutor..."
                                            else -> "Ask anything, attach context, or drop a file..."
                                        },
                                        fontFamily = com.example.ui.theme.GeistFontFamily,
                                        fontSize = 13.5.sp,
                                        color = com.example.ui.theme.NexoraInkMuted
                                    )
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("chat_input_field"),
                                maxLines = 4,
                                shape = RoundedCornerShape(12.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    unfocusedBorderColor = Color.Transparent,
                                    focusedBorderColor = Color.Transparent,
                                    focusedContainerColor = Color.Transparent,
                                    unfocusedContainerColor = Color.Transparent,
                                    focusedTextColor = com.example.ui.theme.NexoraInk,
                                    unfocusedTextColor = com.example.ui.theme.NexoraInk
                                )
                            )

                            androidx.compose.material3.HorizontalDivider(
                                thickness = 1.dp,
                                color = com.example.ui.theme.NexoraStudioBorder.copy(alpha = 0.65f),
                                modifier = Modifier.padding(vertical = 4.dp)
                            )

                            // Composer Bottom Toolbar matching nexora_ai_multimodal_workspace.html
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    IconButton(
                                        onClick = { imagePickerLauncher.launch("image/*") },
                                        modifier = Modifier
                                            .size(38.dp)
                                            .testTag("attach_image_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.AttachFile,
                                            contentDescription = "Attach image or file",
                                            tint = com.example.ui.theme.NexoraInkSecondary,
                                            modifier = Modifier.size(19.dp)
                                        )
                                    }

                                    IconButton(
                                        onClick = { onNavigate("camera_vision") },
                                        modifier = Modifier
                                            .size(38.dp)
                                            .testTag("open_camera_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.PhotoCamera,
                                            contentDescription = "CameraX Multimodal Vision",
                                            tint = com.example.ui.theme.NexoraInkSecondary,
                                            modifier = Modifier.size(19.dp)
                                        )
                                    }

                                    // Live voice pill matching HTML toolbar
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = if (isListening) com.example.ui.theme.NexoraBurgundyTint else com.example.ui.theme.NexoraStudioSurfaceLow,
                                        border = androidx.compose.foundation.BorderStroke(1.dp, com.example.ui.theme.NexoraStudioBorder),
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(50))
                                            .clickable {
                                                if (isListening) {
                                                    chatViewModel.stopVoiceInput()
                                                } else {
                                                    startVoiceQuestioning()
                                                }
                                            }
                                            .testTag("voice_input_button")
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                        ) {
                                            Icon(
                                                imageVector = if (isListening) Icons.Default.MicOff else Icons.Default.Mic,
                                                contentDescription = "Live voice",
                                                tint = if (isListening) com.example.ui.theme.NexoraEditorialError else com.example.ui.theme.NexoraOceanBlue,
                                                modifier = Modifier.size(15.dp)
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                text = if (isListening) "Listening" else "Live voice",
                                                fontFamily = com.example.ui.theme.GeistFontFamily,
                                                fontSize = 11.5.sp,
                                                fontWeight = FontWeight.Medium,
                                                color = com.example.ui.theme.NexoraInk
                                            )
                                        }
                                    }
                                }

                                val isGenerating = uiState.isStreaming || uiState.isThinking
                                val canSend = inputText.isNotBlank() || uiState.attachedImageBase64 != null
                                if (isGenerating) {
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = com.example.ui.theme.NexoraEditorialError,
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(50))
                                            .clickable { chatViewModel.stopStreaming() }
                                            .testTag("stop_streaming_button")
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Stop,
                                                contentDescription = "Stop generating",
                                                tint = Color.White,
                                                modifier = Modifier.size(15.dp)
                                            )
                                            Spacer(modifier = Modifier.width(5.dp))
                                            Text(
                                                text = "Stop",
                                                fontFamily = com.example.ui.theme.GeistFontFamily,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = Color.White
                                            )
                                        }
                                    }
                                } else {
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = if (canSend) com.example.ui.theme.NexoraBurgundy else com.example.ui.theme.NexoraStudioSurfaceContainer,
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(50))
                                            .clickable(enabled = canSend) {
                                                val msg = inputText
                                                inputText = ""
                                                keyboardController?.hide()
                                                chatViewModel.sendMessage(msg)
                                            }
                                            .testTag("send_message_button")
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                                        ) {
                                            Text(
                                                text = "Send prompt",
                                                fontFamily = com.example.ui.theme.GeistFontFamily,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Medium,
                                                color = if (canSend) Color.White else com.example.ui.theme.NexoraInkMuted
                                            )
                                            Spacer(modifier = Modifier.width(5.dp))
                                            Icon(
                                                imageVector = Icons.Default.Send,
                                                contentDescription = "Send",
                                                tint = if (canSend) Color.White else com.example.ui.theme.NexoraInkMuted,
                                                modifier = Modifier.size(14.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        ) { paddingValues ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .consumeWindowInsets(paddingValues)
                    .background(MaterialTheme.colorScheme.background)
            ) {
                // Mode Selector Bar
                LazyRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    item {
                        FilterChip(
                            selected = uiState.mode == "CHAT",
                            onClick = { chatViewModel.setMode("CHAT", "General") },
                            label = { Text("General AI", fontSize = 11.sp) },
                            leadingIcon = { Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(13.dp)) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = PrimaryIndigo.copy(alpha = 0.2f),
                                selectedLabelColor = PrimaryIndigo
                            )
                        )
                    }

                    item {
                        FilterChip(
                            selected = uiState.mode == "STUDY",
                            onClick = { onNavigate("study_mode") },
                            label = { Text(if (uiState.mode == "STUDY") "Study: ${uiState.subject}" else "Study Mode", fontSize = 11.sp) },
                            leadingIcon = { Icon(Icons.Default.School, contentDescription = null, modifier = Modifier.size(13.dp)) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = SecondaryCyan.copy(alpha = 0.2f),
                                selectedLabelColor = SecondaryCyan
                            )
                        )
                    }

                    item {
                        FilterChip(
                            selected = false,
                            onClick = { onNavigate("voice_conversation") },
                            label = { Text("NexLive Voice", fontSize = 11.sp) },
                            leadingIcon = { Icon(Icons.Default.Mic, contentDescription = null, modifier = Modifier.size(13.dp)) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Color(0xFFEF4444).copy(alpha = 0.2f),
                                selectedLabelColor = Color(0xFFEF4444)
                            )
                        )
                    }

                    item {
                        FilterChip(
                            selected = false,
                            onClick = { onNavigate("audio_transcribe") },
                            label = { Text("Transcribe", fontSize = 11.sp) },
                            leadingIcon = { Icon(Icons.Default.Translate, contentDescription = null, modifier = Modifier.size(13.dp)) }
                        )
                    }
                }

                // Study Mode Injected Context Banner
                if (uiState.mode == "STUDY") {
                    Surface(
                        color = SecondaryCyan.copy(alpha = 0.1f),
                        border = androidx.compose.foundation.BorderStroke(1.dp, SecondaryCyan.copy(alpha = 0.35f)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 2.dp)
                            .clickable { onNavigate("study_mode") }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                Text("🎓", fontSize = 15.sp)
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(
                                        "${uiState.subject} (${uiState.studyLevel}) • ${uiState.studyMethod.replace('_', ' ')}",
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    if (uiState.customStudyGoal.isNotBlank()) {
                                        Text(
                                            "Context: ${uiState.customStudyGoal}",
                                            fontSize = 10.5.sp,
                                            color = MaterialTheme.colorScheme.outline,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = Color(0xFF10B981).copy(alpha = 0.15f)
                            ) {
                                Text(
                                    "⚡ Unlimited ∞",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color(0xFF10B981),
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                }

                // Error Banner if any
                AnimatedVisibility(visible = uiState.errorBanner != null) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 4.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = uiState.errorBanner ?: "",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(
                                onClick = { chatViewModel.dismissErrorBanner() },
                                modifier = Modifier.size(24.dp)
                            ) {
                                Icon(Icons.Default.Close, contentDescription = "Dismiss", modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }

                // Credit Loose / Deduction Notification (5 chats = 1 credit)
                AnimatedVisibility(visible = uiState.creditNotice != null) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 4.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = com.example.ui.theme.NexoraStudioSurfaceLow),
                        border = androidx.compose.foundation.BorderStroke(1.dp, com.example.ui.theme.NexoraStudioBorder)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AutoAwesome,
                                    contentDescription = null,
                                    tint = com.example.ui.theme.NexoraBurgundy,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = uiState.creditNotice ?: "",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = com.example.ui.theme.NexoraInk,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                            IconButton(
                                onClick = { chatViewModel.dismissCreditNotice() },
                                modifier = Modifier.size(24.dp)
                            ) {
                                Icon(Icons.Default.Close, contentDescription = "Dismiss", modifier = Modifier.size(14.dp), tint = com.example.ui.theme.NexoraInkMuted)
                            }
                        }
                    }
                }

                // Messages List or Welcome Empty State
                if (messages.isEmpty()) {
                    if (uiState.mode == "STUDY") {
                        WelcomeEmptyState(
                            mode = uiState.mode,
                            subject = uiState.subject,
                            onSelectSuggestion = { suggestion ->
                                chatViewModel.sendMessage(suggestion)
                            }
                        )
                    } else {
                        NexoraWelcomeHub(
                            userName = currentUser?.name,
                            isOnline = isOnline,
                            onUpgradeClick = { onNavigate("upgrade") },
                            onOpenModels = { showTopModelSelector = true },
                            onStartReasoningPrompt = { prompt ->
                                chatViewModel.selectIntelligenceMode(NexoraIntelligenceMode.AI_REASONING)
                                chatViewModel.sendMessage(prompt)
                            },
                            onStartChatPrompt = { prompt ->
                                chatViewModel.selectIntelligenceMode(NexoraIntelligenceMode.AI_CHAT)
                                chatViewModel.sendMessage(prompt)
                            },
                            onSearchByImage = { imagePickerLauncher.launch("image/*") },
                            onStartFreshChat = { chatViewModel.startNewChat() },
                            onOpenDrawer = { scope.launch { drawerState.open() } },
                            modifier = Modifier.weight(1f)
                        )
                    }
                } else {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .padding(vertical = 4.dp)
                    ) {
                        items(messages, key = { it.id }) { msg ->
                            val isLast = messages.lastOrNull()?.id == msg.id && msg.role == "model"
                            MessageBubble(
                                message = msg,
                                onCopy = {},
                                onSpeak = { text ->
                                    val pitch = currentUser?.voicePitch ?: 1.0f
                                    val speed = currentUser?.voiceSpeed ?: 1.0f
                                    chatViewModel.speakText(text, pitch, speed)
                                },
                                onRegenerate = { chatViewModel.regenerateLastResponse() },
                                onEditAndResend = { msgId, text -> chatViewModel.editAndResend(msgId, text) },
                                onDelete = { msgId -> chatViewModel.deleteMessage(msgId) },
                                onOpenMindGraph = { topic, content -> chatViewModel.openMindGraph(topic, content) },
                                onOpenConsensus = { content -> chatViewModel.openConsensusArena(content) },
                                onBranch = { message -> chatViewModel.branchConversation(message) },
                                onApplyPerspective = { message, perspective -> chatViewModel.applyPerspectiveLens(message, perspective) },
                                isLastModelMessage = isLast
                            )
                        }

                        if (uiState.isThinking) {
                            item {
                                DeepThinkingHud(
                                    isThinking = true,
                                    currentStep = uiState.currentThinkingStep
                                )
                            }
                        }

                        if (uiState.isStreaming) {
                            item {
                                TypingIndicator()
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCameraDialog) {
        CameraCaptureDialog(
            onDismiss = { showCameraDialog = false },
            onPhotoCaptured = { bitmap ->
                val base64 = AiRepository.bitmapToBase64(bitmap)
                chatViewModel.attachImage(bitmap, base64, "camera_photo_${System.currentTimeMillis()}.jpg")
            }
        )
    }

    // Role & Persona Selection Bottom Sheet
    if (showRoleSheet) {
        ModalBottomSheet(
            onDismissRequest = { showRoleSheet = false }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp)
            ) {
                Text(
                    "Select Chatbot Role & Persona",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    "Each role equips NEXORA with specialized system instructions",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.outline
                )

                Spacer(modifier = Modifier.height(14.dp))

                LazyColumn(
                    modifier = Modifier.fillMaxWidth().height(360.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    chatViewModel.selectChatbotRole(null)
                                    showRoleSheet = false
                                },
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (uiState.selectedRole == null) PrimaryIndigo.copy(alpha = 0.15f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                            )
                        ) {
                            Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = PrimaryIndigo)
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text("Default NEXORA AI", fontWeight = FontWeight.Bold)
                                    Text("Balanced, highly capable multimodal general assistant", fontSize = 12.sp, color = MaterialTheme.colorScheme.outline)
                                }
                            }
                        }
                    }

                    items(chatViewModel.aiRepository.chatbotRoles) { role ->
                        val isSelected = uiState.selectedRole?.id == role.id
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    chatViewModel.selectChatbotRole(role)
                                    showRoleSheet = false
                                },
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (isSelected) FuturisticGoldPrimary.copy(alpha = 0.15f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                            )
                        ) {
                            Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text(role.iconEmoji, fontSize = 24.sp)
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(role.title, fontWeight = FontWeight.Bold)
                                    Text(role.description, fontSize = 12.sp, color = MaterialTheme.colorScheme.outline)
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }

        // Top Frontier Model Selector Dialog
        if (showTopModelSelector) {
            TopAiModelSelectorDialog(
                selectedModelId = uiState.selectedModel,
                onModelSelected = { modelId ->
                    chatViewModel.selectModel(modelId)
                    showTopModelSelector = false
                },
                onOpenArena = {
                    showTopModelSelector = false
                    showArenaDialog = true
                },
                onDismiss = { showTopModelSelector = false }
            )
        }

        // Claude vs Nexora Smart AI Model Arena Side-by-Side Dialog
        if (showArenaDialog) {
            ModelArenaDialog(
                aiRepository = chatViewModel.aiRepository,
                userId = currentUser?.id ?: 1L,
                onDismiss = { showArenaDialog = false }
            )
        }

        // Claude Projects & Knowledge Base Dialog
        if (showProjectsDialog) {
            ClaudeProjectsDialog(
                currentProjectId = activeClaudeProject?.id,
                onSelectProject = { project ->
                    activeClaudeProject = project
                    if (project != null) {
                        chatViewModel.sendMessage("Loaded Claude Project: [${project.title}]. Custom workspace & knowledge base activated.")
                    }
                },
                onDismiss = { showProjectsDialog = false }
            )
        }

        // AI Multiple Choice Reinforcement Quiz Dialog
        val savedQuizzes by chatViewModel.savedQuizzes.collectAsStateWithLifecycle()
        if (uiState.showQuizDialog) {
            ChatQuizDialog(
                isGenerating = uiState.isGeneratingQuiz,
                quiz = uiState.activeQuiz,
                savedQuizzes = savedQuizzes,
                onGenerateNewQuiz = { chatViewModel.generateQuizFromCurrentChat() },
                onSelectSavedQuiz = { quiz -> chatViewModel.selectSavedQuiz(quiz) },
                onRecordQuizResult = { quizId, score, total -> chatViewModel.recordQuizResult(quizId, score, total) },
                onDismiss = { chatViewModel.closeQuizDialog() }
            )
        }

        // AI Interactive Study Flashcards Dialog
        val savedFlashcardDecks by chatViewModel.savedFlashcardDecks.collectAsStateWithLifecycle()
        if (uiState.showFlashcardsDialog) {
            ChatFlashcardsDialog(
                isGenerating = uiState.isGeneratingFlashcards,
                activeDeck = uiState.activeFlashcardDeck,
                savedDecks = savedFlashcardDecks,
                errorMessage = uiState.flashcardError,
                hasChatMessages = messages.isNotEmpty(),
                initialCardCount = uiState.selectedFlashcardCount,
                initialFocusLevel = uiState.selectedFlashcardFocus,
                onGenerateDeck = { count, focus ->
                    chatViewModel.generateFlashcardsFromCurrentChat(cardCount = count, focusLevel = focus)
                },
                onSelectDeck = { deck -> chatViewModel.selectFlashcardDeck(deck) },
                onClearActiveDeck = { chatViewModel.clearActiveFlashcardDeck() },
                onMarkMastery = { deckId, cardId, mastery ->
                    chatViewModel.markFlashcardMastery(deckId, cardId, mastery)
                },
                onUpsertCard = { deckId, card ->
                    chatViewModel.upsertFlashcardInDeck(deckId, card)
                },
                onDeleteCard = { deckId, cardId ->
                    chatViewModel.deleteFlashcardFromDeck(deckId, cardId)
                },
                onResetMastery = { deckId ->
                    chatViewModel.resetFlashcardDeckMastery(deckId)
                },
                onSessionCompleted = { deckId ->
                    chatViewModel.recordFlashcardSessionComplete(deckId)
                },
                onDeleteDeck = { deckId ->
                    chatViewModel.deleteFlashcardDeck(deckId)
                },
                onSpeakText = { text -> chatViewModel.speakFlashcardText(text) },
                onStopSpeech = { chatViewModel.stopFlashcardSpeech() },
                onOpenFullStudio = { onNavigate("flashcards") },
                onDismiss = { chatViewModel.closeFlashcardsDialog() }
            )
        }

        // Fullscreen Claude Artifact Studio Dialog (Direct Open)
        selectedArtifactForDirectOpen?.let { artifact ->
            ClaudeArtifactStudioDialog(
                artifact = artifact,
                onDismiss = { selectedArtifactForDirectOpen = null }
            )
        }

        // Hands-Free Voice Questioning Dialog (Android RecognizerIntent)
        if (showHandsFreeVoiceDialog) {
            HandsFreeVoiceQuestioningDialog(
                chatViewModel = chatViewModel,
                initialPrompt = when {
                    uiState.selectedRole != null -> "Ask ${uiState.selectedRole!!.title} (Voice STT)..."
                    uiState.mode == "STUDY" -> "Ask ${uiState.subject} Tutor (Voice STT)..."
                    else -> "Ask Nexora AI anything (Hands-Free Voice)..."
                },
                contextTitle = uiState.selectedRole?.title ?: if (uiState.mode == "STUDY") "${uiState.subject} Tutor" else "Nexora AI Assistant",
                onDismiss = { showHandsFreeVoiceDialog = false },
                onDirectSendQuestion = { spokenQuestion ->
                    chatViewModel.sendMessage(spokenQuestion)
                }
            )
        }

        // World-Best Cognitive Mind-Graph Knowledge Matrix
        if (uiState.showMindGraphDialog && uiState.activeMindGraphNodes != null) {
            MindGraphDialog(
                topic = uiState.activeMindGraphTopic ?: "Omni Knowledge Matrix",
                nodes = uiState.activeMindGraphNodes!!,
                onDismiss = { chatViewModel.closeMindGraph() },
                onDeepDiveNode = { node ->
                    chatViewModel.sendMessage("Deep dive into ${node.title}: ${node.description}")
                }
            )
        }

        // Multi-Engine AI Consensus Arena
        if (uiState.showConsensusDialog && uiState.activeConsensusReport != null) {
            ConsensusArenaDialog(
                report = uiState.activeConsensusReport!!,
                onDismiss = { chatViewModel.closeConsensusArena() }
            )
        }

        // Upgrade Notification Dialog when credits limit reached
        if (uiState.showUpgradeDialog) {
            com.example.ui.components.UpgradeNotificationDialog(
                onDismiss = { chatViewModel.dismissUpgradeDialog() },
                onUpgrade = {
                    chatViewModel.dismissUpgradeDialog()
                    onNavigate("upgrade")
                },
                currentCredits = currentUser?.credits ?: 0,
                maxCredits = 150,
                customReason = uiState.upgradeReason
            )
        }
    }
}

@Composable
fun WelcomeEmptyState(
    mode: String,
    subject: String,
    onSelectSuggestion: (String) -> Unit
) {
    val suggestions = remember(mode, subject) {
        when {
            mode == "STUDY" && subject.equals("kannada", ignoreCase = true) -> listOf(
                "ಕನ್ನಡ ವರ್ಣಮಾಲೆ ಮತ್ತು ವ್ಯಾಕರಣದ ಮೂಲ ನಿಯಮಗಳನ್ನು ವಿವರಿಸಿ",
                "ಕುವೆಂಪು ಅವರ 'ಜೈ ಭಾರತ ಜನನಿಯ ತನುಜಾತೆ' ಕವನದ ಸಾರಾಂಶ ತಿಳಿಸಿ",
                "ಪರಿಸರ ಸಂರಕ್ಷಣೆಯ ಮಹತ್ವದ ಬಗ್ಗೆ ಒಂದು ಪ್ರಬಂಧ ರಚಿಸಿ"
            )
            mode == "STUDY" && subject.equals("hindi", ignoreCase = true) -> listOf(
                "कबीर दास जी के दोहों का अर्थ और व्याख्या समझाएं",
                "संधि और समास के भेद उदाहरण सहित स्पष्ट करें",
                "पर्यावरण प्रदूषण पर एक प्रभावशाली निबंध लिखें"
            )
            mode == "STUDY" && subject.equals("arabic", ignoreCase = true) -> listOf(
                "اشرح قواعد المبتدأ والخبر بالتفصيل مع الأمثلة",
                "قدم تحليلاً أدبياً موجزاً لقصيدة المعلقات",
                "ما هي أهم إسهامات علماء المسلمين في علم الفلك؟"
            )
            mode == "STUDY" && subject.equals("mathematics", ignoreCase = true) -> listOf(
                "Solve step-by-step: 2x^2 + 5x - 12 = 0",
                "Explain the Pythagorean theorem with a real-world example",
                "How do derivatives and integrals connect in Calculus?"
            )
            mode == "STUDY" && subject.equals("science", ignoreCase = true) -> listOf(
                "Explain the light and dark reactions of Photosynthesis",
                "How does CRISPR gene editing work at the cellular level?",
                "Derive Einstein's mass-energy equivalence E=mc^2 conceptually"
            )
            mode == "STUDY" && subject.equals("social science", ignoreCase = true) -> listOf(
                "Analyze the key causes and global impacts of World War I",
                "Explain the fundamental structure of the United Nations",
                "How do ocean currents influence regional weather and climate?"
            )
            mode == "STUDY" -> listOf(
                "Write an essay with a strong thesis statement and arguments",
                "Analyze Shakespeare's themes of ambition in Macbeth",
                "Explain active vs passive voice with clear practice exercises"
            )
            mode == "AGENT" -> listOf(
                "Create a 4-week study roadmap to master Physics and Calculus",
                "Break down an end-to-end plan to launch an educational website",
                "Analyze this business proposal and highlight uncertain risks"
            )
            else -> listOf(
                "A cinematic photo of a tiger wearing a royal blue jacket in Mumbai",
                "A modern logo for an AI company named Nexora AI",
                "A fantasy castle floating above the clouds, ultra detailed"
            )
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        NexoraCosmicBrandHeader(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp)
        )

        Text(
            text = when (mode) {
                "STUDY" -> "$subject Study Tutor"
                "AGENT" -> "Nexora AI Agent"
                else -> "Welcome to Nexora AI"
            },
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = FuturisticGoldPrimary
        )

        Text(
            text = "Chat, solve problems, or engineer prompts with Nexora Smart AI. Tap a suggestion below to begin:",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )

        Spacer(modifier = Modifier.height(16.dp))

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            suggestions.forEach { suggestion ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSelectSuggestion(suggestion) }
                        .testTag("suggestion_card"),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = null,
                            tint = PrimaryIndigo,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = suggestion,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }
    }
}
