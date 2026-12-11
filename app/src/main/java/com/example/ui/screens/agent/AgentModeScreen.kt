package com.example.ui.screens.agent

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.FactCheck
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.SlowMotionVideo
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.filled.ViewCarousel
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.material.icons.rounded.ShowChart
import com.example.ui.theme.NexarvisBg
import com.example.ui.theme.NexarvisCyan
import com.example.ui.theme.NexarvisPrimaryBlue
import com.example.ui.theme.NexarvisSecondaryText
import com.example.ui.theme.NexarvisSurface
import com.example.ui.theme.NexarvisSurfaceElevated
import com.example.ui.theme.NexarvisViolet
import com.example.ui.theme.NexarvisWhiteText
import com.example.ui.theme.PrimaryIndigo
import com.example.ui.theme.SecondaryCyan
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.viewmodel.ChatViewModel
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AgentModeScreen(
    chatViewModel: ChatViewModel,
    onBack: () -> Unit,
    onLaunchAgent: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) } // 0: NEXORA PRISM Desk, 1: Text-to-Video, 2: Goal Planner

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(Brush.linearGradient(listOf(NexarvisPrimaryBlue, NexarvisCyan, NexarvisViolet))),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = when (selectedTab) {
                                    0 -> Icons.Rounded.ShowChart
                                    1 -> Icons.Default.Movie
                                    else -> Icons.Default.SmartToy
                                },
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "NEXORA AI Agents",
                                fontWeight = FontWeight.Bold,
                                color = NexarvisWhiteText,
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = when (selectedTab) {
                                    0 -> "PRISM Market Intelligence Desk"
                                    1 -> "Text-to-Video Director & Nexora Video"
                                    else -> "Autonomous Multi-Step Planner"
                                },
                                fontSize = 11.sp,
                                color = NexarvisCyan
                            )
                        }
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = NexarvisWhiteText)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = NexarvisSurface
                )
            )
        },
        containerColor = NexarvisBg
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(NexarvisBg)
        ) {
            // Mode Tabs: NEXORA PRISM Desk (Primary) | Text to Video | Goal Planner
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(NexarvisSurface)
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                val tabs = listOf(
                    Triple(0, "PRISM Desk", Icons.Rounded.ShowChart),
                    Triple(1, "Video Agent", Icons.Default.Movie),
                    Triple(2, "Goal Planner", Icons.Default.SmartToy)
                )
                tabs.forEach { (idx, label, icon) ->
                    val isSelected = selectedTab == idx
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                if (isSelected) Brush.linearGradient(listOf(NexarvisPrimaryBlue, NexarvisViolet))
                                else Brush.linearGradient(listOf(Color.Transparent, Color.Transparent))
                            )
                            .clickable { selectedTab = idx }
                            .padding(vertical = 10.dp)
                            .testTag("agent_mode_tab_$idx"),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = icon,
                                contentDescription = null,
                                tint = if (isSelected) Color.White else NexarvisSecondaryText,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = label,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) Color.White else NexarvisSecondaryText,
                                fontSize = 11.5.sp,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            when (selectedTab) {
                0 -> NexoraPrismDeskModule(
                    onAnalyzeWithAgent = { prompt ->
                        chatViewModel.setMode("AGENT", "NEXORA PRISM Analyst")
                        chatViewModel.startNewChat("AGENT", "NEXORA PRISM Analyst")
                        chatViewModel.sendMessage(prompt)
                        onLaunchAgent()
                    }
                )
                1 -> TextToVideoAgentTab(
                    chatViewModel = chatViewModel,
                    onLaunchAgent = onLaunchAgent
                )
                else -> AutonomousGoalPlannerTab(
                    chatViewModel = chatViewModel,
                    onLaunchAgent = onLaunchAgent
                )
            }
        }
    }
}

@Composable
private fun TextToVideoAgentTab(
    chatViewModel: ChatViewModel,
    onLaunchAgent: () -> Unit
) {
    val context = LocalContext.current
    var videoPrompt by remember { mutableStateOf("") }
    var selectedStyle by remember { mutableStateOf("Cinematic Film (35mm)") }
    var selectedCamera by remember { mutableStateOf("Drone 360° Orbit") }
    var selectedAspect by remember { mutableStateOf("16:9 Widescreen") }
    var selectedDuration by remember { mutableStateOf("10s") }
    var selectedEngine by remember { mutableStateOf("Nexora Video Fast") }
    var showPlayerDialog by remember { mutableStateOf(false) }

    val videoStyles = listOf(
        "Cinematic Film (35mm)",
        "Cyberpunk Neon",
        "National Geographic 8K",
        "3D Disney/Pixar",
        "Anime / Makoto Shinkai",
        "Sci-Fi Interstellar",
        "Vintage 8mm Film"
    )

    val cameraMotions = listOf(
        "Drone 360° Orbit",
        "Cinematic Dolly In",
        "FPV High-Speed Tracking",
        "Panoramic Wide Pan",
        "Slow-Motion Crane",
        "Handheld Dynamic"
    )

    val aspectRatios = listOf("16:9 Widescreen", "9:16 Reels / Shorts", "1:1 Square", "21:9 Anamorphic")
    val durations = listOf("5s", "10s", "15s", "30s")

    val videoPresets = listOf(
        "A snow leopard prowling across Himalayan snowy peaks at golden sunrise with swirling volumetric mist",
        "Cyberpunk hover-taxi weaving through futuristic Tokyo rain between holographic skyscrapers with neon reflections",
        "Astronaut discovering an ancient glowing crystal temple floating inside a vibrant deep space nebula",
        "Bioluminescent jellyfish migration in deep midnight ocean with glowing coral reefs in 4K HDR"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Spacer(modifier = Modifier.height(6.dp))

        // Hero Banner
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Brush.linearGradient(listOf(Color(0xFF8B5CF6), SecondaryCyan))),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Videocam, contentDescription = null, tint = Color.White, modifier = Modifier.size(24.dp))
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        "AI Video Director & Storyboarder",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleSmall
                    )
                    Text(
                        "Transform text prompts into multi-scene cinematic videos, camera choreography & video prompts",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 11.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Text Prompt Input
        Text(
            text = "DESCRIBE YOUR VIDEO VISION / SCENE",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFFA855F7)
        )
        Spacer(modifier = Modifier.height(6.dp))

        OutlinedTextField(
            value = videoPrompt,
            onValueChange = { videoPrompt = it },
            placeholder = { Text("e.g., A futuristic electric hovercraft cruising over neon-lit ocean at dusk...") },
            modifier = Modifier
                .fillMaxWidth()
                .height(110.dp)
                .testTag("text_to_video_prompt_input"),
            shape = RoundedCornerShape(16.dp)
        )

        Spacer(modifier = Modifier.height(14.dp))

        // Cinematic Style Selector
        Text(
            text = "CINEMATIC STYLE",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(6.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(videoStyles) { style ->
                FilterChip(
                    selected = selectedStyle == style,
                    onClick = { selectedStyle = style },
                    label = { Text(style, fontSize = 12.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Color(0xFFA855F7),
                        selectedLabelColor = Color.White
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Camera Dynamics Selector
        Text(
            text = "CAMERA MOTION & CHOREOGRAPHY",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(6.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(cameraMotions) { motion ->
                FilterChip(
                    selected = selectedCamera == motion,
                    onClick = { selectedCamera = motion },
                    label = { Text(motion, fontSize = 12.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = SecondaryCyan,
                        selectedLabelColor = Color(0xFF0F172A)
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Aspect Ratio & Duration Row
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "ASPECT RATIO",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(4.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(aspectRatios) { aspect ->
                        FilterChip(
                            selected = selectedAspect == aspect,
                            onClick = { selectedAspect = aspect },
                            label = { Text(aspect.substringBefore(" "), fontSize = 11.sp) }
                        )
                    }
                }
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "DURATION",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(4.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(durations) { dur ->
                        FilterChip(
                            selected = selectedDuration == dur,
                            onClick = { selectedDuration = dur },
                            label = { Text(dur, fontSize = 11.sp) }
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Action Buttons Row (Simulate Video Scene Player & Launch Autonomous Agent in Chat)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                onClick = {
                    if (videoPrompt.isBlank()) {
                        videoPrompt = videoPresets.first()
                    }
                    showPlayerDialog = true
                },
                modifier = Modifier
                    .weight(1f)
                    .height(50.dp)
                    .testTag("preview_video_simulation_button"),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Simulate Video", fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }

            Button(
                onClick = {
                    val promptToSend = if (videoPrompt.isNotBlank()) {
                        """
                        [TEXT-TO-VIDEO GENERATION MISSION]
                        Prompt: $videoPrompt
                        Style: $selectedStyle
                        Camera Motion: $selectedCamera
                        Aspect Ratio: $selectedAspect
                        Duration: $selectedDuration
                        Engine: $selectedEngine

                        Please act as an autonomous AI Video Director:
                        1. Formulate a hyper-detailed cinematic prompt for Nexora Video with lighting, subject physics, and camera choreography.
                        2. Create an end-to-end 3-scene storyboard breakdown with durations, camera movements, soundscapes, and voiceover scripts.
                        3. Provide rendering parameters (FPS, color grading palette, lens type).
                        """.trimIndent()
                    } else {
                        "Generate a complete Text-to-Video storyboard for a futuristic cinematic space exploration film with Nexora Video prompt optimization."
                    }

                    chatViewModel.setMode("AGENT", "AI Video Director")
                    chatViewModel.startNewChat("AGENT", "AI Video Director")
                    chatViewModel.sendMessage(promptToSend)
                    onLaunchAgent()
                },
                modifier = Modifier
                    .weight(1.3f)
                    .height(50.dp)
                    .testTag("generate_video_agent_button"),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFA855F7))
            ) {
                Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Generate with Agent", fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Preset Ideas
        Text(
            text = "ONE-TAP CINEMATIC VIDEO INSPIRATIONS",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(8.dp))

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            videoPresets.forEach { preset ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { videoPrompt = preset },
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Movie,
                            contentDescription = null,
                            tint = Color(0xFFA855F7),
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = preset,
                            style = MaterialTheme.typography.bodySmall,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }

    // Video Player & Storyboard Simulation Dialog
    if (showPlayerDialog) {
        VideoSimulationDialog(
            prompt = if (videoPrompt.isNotBlank()) videoPrompt else videoPresets.first(),
            style = selectedStyle,
            cameraMotion = selectedCamera,
            duration = selectedDuration,
            aspectRatio = selectedAspect,
            onDismiss = { showPlayerDialog = false },
            onSendToChat = { fullPrompt ->
                showPlayerDialog = false
                chatViewModel.setMode("AGENT", "AI Video Director")
                chatViewModel.startNewChat("AGENT", "AI Video Director")
                chatViewModel.sendMessage(fullPrompt)
                onLaunchAgent()
            },
            onSpeakVoiceover = { script ->
                chatViewModel.voiceManager.speak(script)
            }
        )
    }
}

@Composable
private fun AutonomousGoalPlannerTab(
    chatViewModel: ChatViewModel,
    onLaunchAgent: () -> Unit
) {
    var agentGoalInput by remember { mutableStateOf("") }

    val workflowTemplates = listOf(
        "Decompose and create an end-to-end 60-day study plan for Math and Physics competitive exams",
        "Conduct a structured multi-source research report on Generative AI agent architectures",
        "Refactor this software system: analyze performance bottlenecks, security risks, and modularization",
        "Draft a complete educational startup proposal with risk analysis and market sizing"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Spacer(modifier = Modifier.height(6.dp))

        // Agent Capabilities Banner
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(Brush.linearGradient(listOf(Color(0xFFA855F7), SecondaryCyan))),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.SmartToy, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            "Autonomous Task Sequencing",
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleSmall
                        )
                        Text(
                            "Multi-step goal breakdown, safety checkpoints & confidence scores",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 11.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AgentPill(icon = Icons.AutoMirrored.Filled.Assignment, text = "Task Breakdown")
                    AgentPill(icon = Icons.Default.FactCheck, text = "Fact Verification")
                    AgentPill(icon = Icons.Default.Security, text = "Safety Checks")
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "DEFINE AGENT GOAL / MISSION",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFFA855F7)
        )
        Spacer(modifier = Modifier.height(6.dp))

        OutlinedTextField(
            value = agentGoalInput,
            onValueChange = { agentGoalInput = it },
            placeholder = { Text("What complex objective should the agent plan and execute for you?") },
            modifier = Modifier
                .fillMaxWidth()
                .height(110.dp)
                .testTag("agent_goal_input"),
            shape = RoundedCornerShape(16.dp)
        )

        Spacer(modifier = Modifier.height(14.dp))

        Button(
            onClick = {
                if (agentGoalInput.isNotBlank()) {
                    chatViewModel.setMode("AGENT", "Agent Planner")
                    chatViewModel.startNewChat("AGENT", "Agent Planner")
                    chatViewModel.sendMessage(agentGoalInput)
                    onLaunchAgent()
                }
            },
            enabled = agentGoalInput.isNotBlank(),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .testTag("launch_agent_button"),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFA855F7))
        ) {
            Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("Execute Agent Mission", fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "POPULAR AGENT WORKFLOW TEMPLATES",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(8.dp))

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            workflowTemplates.forEach { template ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { agentGoalInput = template },
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Analytics,
                            contentDescription = null,
                            tint = Color(0xFFA855F7),
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = template,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.Medium,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
fun AgentPill(icon: androidx.compose.ui.graphics.vector.ImageVector, text: String) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(MaterialTheme.colorScheme.surface)
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(imageVector = icon, contentDescription = null, modifier = Modifier.size(12.dp), tint = Color(0xFFA855F7))
        Spacer(modifier = Modifier.width(4.dp))
        Text(text = text, fontSize = 11.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun VideoSimulationDialog(
    prompt: String,
    style: String,
    cameraMotion: String,
    duration: String,
    aspectRatio: String,
    onDismiss: () -> Unit,
    onSendToChat: (String) -> Unit,
    onSpeakVoiceover: (String) -> Unit
) {
    val context = LocalContext.current
    var isPlaying by remember { mutableStateOf(true) }
    var currentSceneIndex by remember { mutableIntStateOf(0) }
    var playProgress by remember { mutableStateOf(0f) }

    val scanAnimation = remember { Animatable(0f) }

    LaunchedEffect(isPlaying) {
        if (isPlaying) {
            scanAnimation.animateTo(
                targetValue = 1f,
                animationSpec = infiniteRepeatable(
                    animation = tween(durationMillis = 3500, easing = LinearEasing),
                    repeatMode = RepeatMode.Restart
                )
            )
        }
    }

    LaunchedEffect(isPlaying) {
        while (isPlaying) {
            delay(1000)
            playProgress += 0.1f
            if (playProgress >= 1f) {
                playProgress = 0f
                currentSceneIndex = (currentSceneIndex + 1) % 3
            }
        }
    }

    val scenes = listOf(
        SceneStoryboard(
            sceneNumber = 1,
            title = "Opening Cinematic Shot",
            timecode = "00:00 - 00:03",
            camera = "$cameraMotion (Establishing)",
            visualPrompt = "Wide panoramic establishing shot of $prompt. Dynamic volumetric lighting, cinematic atmospheric haze, $style palette.",
            voiceover = "In the boundless horizon of discovery, light breaks through the mist, unveiling an extraordinary vista."
        ),
        SceneStoryboard(
            sceneNumber = 2,
            title = "Dynamic Climax Action",
            timecode = "00:03 - 00:07",
            camera = "Close Tracking & High Dynamic Orbit",
            visualPrompt = "Dynamic focal acceleration on subject motion. Intricate surface textures, particle sparks, smooth motion blur in 60fps.",
            voiceover = "Every detail surges forward with breathtaking precision and electric momentum."
        ),
        SceneStoryboard(
            sceneNumber = 3,
            title = "Grand Finale & Resolution",
            timecode = "00:07 - 00:10",
            camera = "Ascending Crane Dolly Pull-Back",
            visualPrompt = "Ascending camera tilt into dramatic golden sky, revealing the monumental scale of the environment. Fade to title card.",
            voiceover = "A timeless vision brought to life by the synergy of text and cinematic intelligence."
        )
    )

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Scaffold(
            topBar = {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF0F172A))
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Movie, contentDescription = null, tint = SecondaryCyan, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("AI Video Simulation & Storyboard", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.White)
                    }
                }
            }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .background(Color(0xFF090D16))
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                // Simulated Video Player Canvas
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    Color(0xFF1E1B4B),
                                    Color(0xFF0F172A),
                                    Color(0xFF020617)
                                )
                            )
                        )
                        .border(1.dp, Brush.linearGradient(listOf(Color(0xFFA855F7), SecondaryCyan)), RoundedCornerShape(16.dp))
                ) {
                    // Animated Scanning line & HUD
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val scanY = size.height * scanAnimation.value
                        drawLine(
                            color = Color(0xFF00F0FF).copy(alpha = 0.4f),
                            start = Offset(0f, scanY),
                            end = Offset(size.width, scanY),
                            strokeWidth = 2.dp.toPx()
                        )

                        // Reticle corners
                        val reticleLen = 20.dp.toPx()
                        val stroke = Stroke(width = 1.5.dp.toPx())
                        // Top-left
                        drawLine(Color.White.copy(alpha = 0.5f), Offset(16f, 16f), Offset(16f + reticleLen, 16f), strokeWidth = 2f)
                        drawLine(Color.White.copy(alpha = 0.5f), Offset(16f, 16f), Offset(16f, 16f + reticleLen), strokeWidth = 2f)
                        // Bottom-right
                        drawLine(Color.White.copy(alpha = 0.5f), Offset(size.width - 16f, size.height - 16f), Offset(size.width - 16f - reticleLen, size.height - 16f), strokeWidth = 2f)
                        drawLine(Color.White.copy(alpha = 0.5f), Offset(size.width - 16f, size.height - 16f), Offset(size.width - 16f, size.height - 16f - reticleLen), strokeWidth = 2f)
                    }

                    // On-screen HUD details
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(if (isPlaying) Color(0xFFEF4444) else Color.Gray)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (isPlaying) "VEO 3.1 RENDERING ENGINE" else "PAUSED",
                                    color = Color.White,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = JetBrainsMonoFontFamily
                                )
                            }
                            Text(
                                text = "SCENE ${currentSceneIndex + 1}/3 • $aspectRatio",
                                color = SecondaryCyan,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = JetBrainsMonoFontFamily
                            )
                        }

                        // Current Scene Caption
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = scenes[currentSceneIndex].title,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                            Text(
                                text = scenes[currentSceneIndex].camera,
                                color = Color.White.copy(alpha = 0.7f),
                                fontSize = 11.sp
                            )
                        }

                        // Player Controls Overlay
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(
                                onClick = { isPlaying = !isPlaying },
                                modifier = Modifier
                                    .size(32.dp)
                                    .background(Color.Black.copy(alpha = 0.6f), CircleShape)
                            ) {
                                Icon(
                                    imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            }

                            Text(
                                text = "${scenes[currentSceneIndex].timecode} / $duration",
                                color = Color.White,
                                fontSize = 10.sp,
                                fontFamily = JetBrainsMonoFontFamily
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Scene Selector Tabs
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    scenes.forEachIndexed { index, scene ->
                        Card(
                            modifier = Modifier
                                .weight(1f)
                                .clickable { currentSceneIndex = index },
                            shape = RoundedCornerShape(10.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (currentSceneIndex == index) Color(0xFFA855F7).copy(alpha = 0.3f) else Color(0xFF1E293B)
                            ),
                            border = if (currentSceneIndex == index) androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFA855F7)) else null
                        ) {
                            Column(modifier = Modifier.padding(8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("Scene ${scene.sceneNumber}", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                Text(scene.timecode, color = Color.White.copy(alpha = 0.6f), fontSize = 9.sp)
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Current Scene Details Card
                val activeScene = scenes[currentSceneIndex]
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B))
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "SCENE ${activeScene.sceneNumber}: ${activeScene.title.uppercase()}",
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFA855F7),
                                fontSize = 12.sp
                            )

                            // Read Voiceover TTS
                            IconButton(
                                onClick = { onSpeakVoiceover(activeScene.voiceover) },
                                modifier = Modifier.size(28.dp)
                            ) {
                                Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = "Hear narration", tint = SecondaryCyan, modifier = Modifier.size(16.dp))
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        Text("🎥 Camera Choreography:", color = Color.White.copy(alpha = 0.8f), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Text(activeScene.camera, color = Color.White, fontSize = 12.sp)

                        Spacer(modifier = Modifier.height(8.dp))

                        Text("🎨 Visual Prompt for Nexora Video:", color = Color.White.copy(alpha = 0.8f), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Text(activeScene.visualPrompt, color = Color.White.copy(alpha = 0.9f), fontSize = 12.sp)

                        Spacer(modifier = Modifier.height(8.dp))

                        Text("🎙️ Narration / Voiceover Script:", color = Color.White.copy(alpha = 0.8f), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Text("\"${activeScene.voiceover}\"", color = SecondaryCyan, fontSize = 12.sp, fontStyle = androidx.compose.ui.text.font.FontStyle.Italic)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Bottom Action Buttons: Copy Nexora Video Prompt & Open in Agent Chat
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(
                        onClick = {
                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            val veoPrompt = "Nexora Video Prompt: $prompt, style: $style, camera: $cameraMotion, aspect ratio: $aspectRatio, 60fps, 4K HDR photorealistic volumetric lighting"
                            clipboard.setPrimaryClip(ClipData.newPlainText("Nexora Video Prompt", veoPrompt))
                            Toast.makeText(context, "Nexora Video prompt copied!", Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White)
                    ) {
                        Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Copy Nexora Video Prompt", fontSize = 11.sp)
                    }

                    Button(
                        onClick = {
                            val chatPrompt = """
                            [AUTONOMOUS TEXT-TO-VIDEO DIRECTOR INITIATED]
                            Video Subject: $prompt
                            Cinematic Style: $style
                            Camera Motion: $cameraMotion
                            Aspect Ratio: $aspectRatio
                            Duration: $duration

                            Please execute the multi-step Text-to-Video generation plan:
                            1. Refine the Nexora Video video generation prompt with lighting and physics modifiers.
                            2. Flesh out the 3-scene storyboard with production cues and audio design.
                            3. Suggest variations (e.g. moody dusk vs golden hour, anime vs photorealistic).
                            """.trimIndent()
                            onSendToChat(chatPrompt)
                        },
                        modifier = Modifier
                            .weight(1.2f)
                            .height(48.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFA855F7))
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Open in Chat Agent", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

private data class SceneStoryboard(
    val sceneNumber: Int,
    val title: String,
    val timecode: String,
    val camera: String,
    val visualPrompt: String,
    val voiceover: String
)
