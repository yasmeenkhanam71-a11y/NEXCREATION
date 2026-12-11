package com.example.ui.screens.codeacademy

import android.Manifest
import android.app.Activity
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckBox
import androidx.compose.material.icons.filled.CheckBoxOutlineBlank
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.codeacademy.AcademyLevel
import com.example.codeacademy.CodeAcademyEcosystemCatalog
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.SpaceGroteskFontFamily
import com.example.ui.viewmodel.CodeAcademyUiState
import com.example.ui.viewmodel.CodeAcademyViewModel
import com.example.ui.viewmodel.GeneratorTarget

// =============================================================================
// TAB 4: AI PERSONAL CODING TEACHER (TEXT + VOICE + HINT-FIRST PEDAGOGY)
// =============================================================================

@Composable
fun AiCodingTeacherTab(
    state: CodeAcademyUiState,
    viewModel: CodeAcademyViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var voiceStatusMessage by remember { mutableStateOf<String?>(null) }

    val speechLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val spoken = viewModel.voiceManager.parseRecognizerResults(result.data).firstOrNull()
            if (!spoken.isNullOrBlank()) {
                voiceStatusMessage = null
                viewModel.sendMentorMessage(spoken)
            }
        }
    }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            voiceStatusMessage = null
            try {
                speechLauncher.launch(
                    viewModel.voiceManager.createRecognizerIntent("Ask your NEXORA AI Coding Teacher...")
                )
            } catch (_: Exception) {
                voiceStatusMessage = "Speech recognition service unavailable on this device."
            }
        } else {
            voiceStatusMessage = "Microphone permission is required for voice learning."
        }
    }

    Column(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Academy3DCard(accentColor = AcademyColors.NeonPurple) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "AI PERSONAL CODING TEACHER · 24/7",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = AcademyColors.NeonBlue
                            )
                            Text(
                                text = "Adaptive Text & Voice Programming Mentor",
                                fontFamily = SpaceGroteskFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 17.sp,
                                color = AcademyColors.TextPrimary
                            )
                        }
                        Icon(Icons.Default.Psychology, contentDescription = null, tint = AcademyColors.NeonPurple, modifier = Modifier.size(28.dp))
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AcademyLevel.entries.forEach { lvl ->
                            AcademyNeonPill(
                                text = lvl.title,
                                selected = state.mentorSkillLevel == lvl,
                                accent = AcademyColors.NeonPurple,
                                onClick = { viewModel.setMentorSkillLevel(lvl) }
                            )
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Hint-First Pedagogy",
                                fontFamily = SpaceGroteskFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp,
                                color = AcademyColors.TextPrimary
                            )
                            Text(
                                text = "Give guiding hints before revealing full solutions",
                                fontFamily = InterFontFamily,
                                fontSize = 11.sp,
                                color = AcademyColors.TextSecondary
                            )
                        }
                        Switch(
                            checked = state.mentorHintFirstMode,
                            onCheckedChange = { viewModel.toggleMentorHintFirst() },
                            colors = SwitchDefaults.colors(checkedThumbColor = AcademyColors.NeonBlue)
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AcademyNeonPill(
                            text = "Teach from Zero",
                            selected = false,
                            onClick = { viewModel.sendMentorMessage("Teach me Python from absolute zero with a tiny interactive lesson and a practice question.") }
                        )
                        AcademyNeonPill(
                            text = "Explain Line-by-Line",
                            selected = false,
                            onClick = { viewModel.sendMentorMessage("Explain how loops, functions, and lists work in Python line by line with simple analogies.") }
                        )
                        AcademyNeonPill(
                            text = "Find & Fix Bug",
                            selected = false,
                            accent = AcademyColors.Error,
                            onClick = { viewModel.sendMentorMessage("Why does `for i in range(5) print(i)` fail in Python? Give me a hint first!") }
                        )
                        AcademyNeonPill(
                            text = "Give Challenge",
                            selected = false,
                            accent = AcademyColors.Success,
                            onClick = { viewModel.sendMentorMessage("Give me a coding challenge tailored to my skill level and wait for my answer before showing the solution.") }
                        )
                    }
                }
            }

            items(state.mentorMessages, key = { it.id }) { msg ->
                val bg = if (msg.isStudent) AcademyColors.ElectricBlue.copy(alpha = 0.22f) else AcademyColors.BgSurface
                val border = if (msg.isStudent) AcademyColors.NeonBlue else AcademyColors.NeonPurple.copy(alpha = 0.45f)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(bg)
                        .border(1.dp, border, RoundedCornerShape(16.dp))
                        .padding(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (msg.isStudent) "YOU · ${msg.timestampLabel}" else "NEXORA AI TEACHER · ${msg.timestampLabel}",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (msg.isStudent) AcademyColors.NeonBlue else AcademyColors.NeonPurple
                        )
                        if (!msg.isStudent) {
                            IconButton(
                                onClick = { viewModel.speakMentorMessage(msg.content) },
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(
                                    Icons.AutoMirrored.Filled.VolumeUp,
                                    contentDescription = "Read teacher response aloud",
                                    tint = AcademyColors.NeonBlue,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = msg.content,
                        fontFamily = InterFontFamily,
                        fontSize = 13.sp,
                        lineHeight = 20.sp,
                        color = AcademyColors.TextPrimary
                    )
                }
            }

            if (state.mentorLoading) {
                item {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.padding(8.dp)
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), color = AcademyColors.NeonBlue, strokeWidth = 2.dp)
                        Text("NEXORA AI Teacher is preparing your lesson...", fontFamily = InterFontFamily, fontSize = 12.sp, color = AcademyColors.TextSecondary)
                    }
                }
            }
        }

        // Voice Status + Chat Composer Bar
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(AcademyColors.BgSurface)
                .border(1.dp, AcademyColors.BorderSubtle)
                .padding(12.dp)
        ) {
            voiceStatusMessage?.let { status ->
                Text(
                    text = status,
                    fontFamily = InterFontFamily,
                    fontSize = 11.sp,
                    color = AcademyColors.Warning,
                    modifier = Modifier.padding(bottom = 6.dp)
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IconButton(
                    onClick = {
                        val hasPerm = ContextCompat.checkSelfPermission(
                            context,
                            Manifest.permission.RECORD_AUDIO
                        ) == PackageManager.PERMISSION_GRANTED
                        if (hasPerm) {
                            try {
                                speechLauncher.launch(
                                    viewModel.voiceManager.createRecognizerIntent("Ask your NEXORA AI Coding Teacher...")
                                )
                            } catch (_: Exception) {
                                voiceStatusMessage = "Speech recognition service unavailable on this device."
                            }
                        } else {
                            micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                        }
                    },
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(AcademyColors.NeonPurple.copy(alpha = 0.25f))
                        .testTag("mentor_voice_button")
                ) {
                    Icon(Icons.Default.Mic, contentDescription = "Voice Learning Input", tint = AcademyColors.NeonBlue)
                }
                OutlinedTextField(
                    value = state.mentorInput,
                    onValueChange = viewModel::updateMentorInput,
                    placeholder = { Text("Ask any coding question or paste code...", color = AcademyColors.TextMuted, fontSize = 13.sp) },
                    singleLine = false,
                    maxLines = 3,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = AcademyColors.NeonBlue,
                        unfocusedBorderColor = AcademyColors.BorderSubtle,
                        focusedTextColor = AcademyColors.TextPrimary,
                        unfocusedTextColor = AcademyColors.TextPrimary,
                        focusedContainerColor = AcademyColors.BgEditor,
                        unfocusedContainerColor = AcademyColors.BgEditor
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f).testTag("mentor_text_input")
                )
                IconButton(
                    onClick = { viewModel.sendMentorMessage() },
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(AcademyColors.ElectricBlue)
                        .testTag("mentor_send_button")
                ) {
                    Icon(Icons.Default.Send, contentDescription = "Send to AI Teacher", tint = AcademyColors.TextPrimary)
                }
            }
        }
    }
}

// =============================================================================
// TAB 5: ETHICAL HACKING & CYBERSECURITY ACADEMY (14 MODULES + 5 ISOLATED LABS)
// =============================================================================

@Composable
fun EthicalCyberAcademyTab(
    state: CodeAcademyUiState,
    viewModel: CodeAcademyViewModel,
    modifier: Modifier = Modifier
) {
    val selectedLesson = CodeAcademyEcosystemCatalog.cyberSecurityLessons
        .firstOrNull { it.id == state.selectedCyberLessonId }
        ?: CodeAcademyEcosystemCatalog.cyberSecurityLessons.first()

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Strict Ethical & Legal Safety Banner
        item {
            Academy3DCard(accentColor = AcademyColors.Success) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Icon(Icons.Default.VerifiedUser, contentDescription = "Ethical Safety", tint = AcademyColors.Success, modifier = Modifier.size(26.dp))
                    Column {
                        Text(
                            text = "ETHICAL CYBERSECURITY & DEFENSIVE ACADEMY",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            color = AcademyColors.Success
                        )
                        Text(
                            text = "100% Isolated Educational Sandbox — Zero External Network Access",
                            fontFamily = SpaceGroteskFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = AcademyColors.TextPrimary
                        )
                    }
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "All labs run exclusively against safe, local, intentionally vulnerable training code to teach defensive engineering, OWASP Top 10 hardening, cryptography, and authorized security reporting. Never test systems without written authorization.",
                    fontFamily = InterFontFamily,
                    fontSize = 12.sp,
                    color = AcademyColors.TextSecondary
                )
            }
        }

        // 14 Security Curriculum Modules
        item {
            AcademySectionHeader(
                title = "14 Core Cybersecurity Modules",
                subtitle = "From CIA Triad & Networking to OWASP Top 10, Digital Forensics & Responsible Disclosure"
            )
            Spacer(Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(CodeAcademyEcosystemCatalog.cyberSecurityLessons, key = { it.id }) { mod ->
                    AcademyNeonPill(
                        text = mod.title,
                        selected = mod.id == selectedLesson.id,
                        accent = AcademyColors.NeonPurple,
                        leadingIcon = Icons.Default.Shield,
                        onClick = { viewModel.selectCyberLesson(mod.id) }
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            Academy3DCard(accentColor = AcademyColors.NeonPurple) {
                Text(
                    text = "${selectedLesson.category.uppercase()} MODULE",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 10.sp,
                    color = AcademyColors.NeonBlue
                )
                Spacer(Modifier.height(3.dp))
                Text(
                    text = selectedLesson.title,
                    fontFamily = SpaceGroteskFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = AcademyColors.TextPrimary
                )
                Spacer(Modifier.height(6.dp))
                Text(selectedLesson.summary, fontFamily = InterFontFamily, fontSize = 13.sp, color = AcademyColors.TextSecondary)
                Spacer(Modifier.height(10.dp))
                Text("DEFENSE CHECKLIST", fontFamily = JetBrainsMonoFontFamily, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = AcademyColors.Success)
                Spacer(Modifier.height(4.dp))
                selectedLesson.defenseChecklist.forEach { item ->
                    Text("• $item", fontFamily = InterFontFamily, fontSize = 12.sp, color = AcademyColors.TextPrimary)
                }
                Spacer(Modifier.height(10.dp))
                Text("VULNERABLE PATTERN (AVOID)", fontFamily = JetBrainsMonoFontFamily, fontSize = 10.sp, color = AcademyColors.Error)
                Spacer(Modifier.height(4.dp))
                ReadOnlySyntaxCodeBox(code = selectedLesson.vulnerableSnippet)
                Spacer(Modifier.height(8.dp))
                Text("SECURE DEFENSIVE PATTERN", fontFamily = JetBrainsMonoFontFamily, fontSize = 10.sp, color = AcademyColors.Success)
                Spacer(Modifier.height(4.dp))
                ReadOnlySyntaxCodeBox(code = selectedLesson.secureSnippet)
            }
        }

        // Isolated Practice Labs
        item {
            AcademySectionHeader(
                title = "Safe Isolated Practice Labs",
                subtitle = "${state.progress.completedCyberLabIds.size}/${CodeAcademyEcosystemCatalog.cyberSandboxLabs.size} labs remediated (+85 XP each)"
            )
            Spacer(Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(CodeAcademyEcosystemCatalog.cyberSandboxLabs, key = { it.id }) { lab ->
                    val done = lab.id in state.progress.completedCyberLabIds
                    AcademyNeonPill(
                        text = if (done) "✓ ${lab.title.substringAfter("· ")}" else lab.title.substringAfter("· "),
                        selected = lab.id == state.selectedCyberLab.id,
                        accent = if (done) AcademyColors.Success else AcademyColors.NeonBlue,
                        leadingIcon = Icons.Default.Security,
                        onClick = { viewModel.selectCyberLab(lab) }
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            val lab = state.selectedCyberLab
            Academy3DCard(accentColor = AcademyColors.NeonBlue) {
                Text(
                    text = "${lab.category} · ${lab.difficulty}",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 10.sp,
                    color = AcademyColors.NeonBlue
                )
                Spacer(Modifier.height(3.dp))
                Text(lab.title, fontFamily = SpaceGroteskFontFamily, fontWeight = FontWeight.Bold, fontSize = 17.sp, color = AcademyColors.TextPrimary)
                Spacer(Modifier.height(6.dp))
                Text(lab.briefing, fontFamily = InterFontFamily, fontSize = 13.sp, color = AcademyColors.TextSecondary)
                Spacer(Modifier.height(8.dp))
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = AcademyColors.Success.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, AcademyColors.Success.copy(alpha = 0.4f))
                ) {
                    Text(
                        text = lab.safeEnvironmentNote,
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 10.sp,
                        color = AcademyColors.Success,
                        modifier = Modifier.padding(8.dp)
                    )
                }
                Spacer(Modifier.height(8.dp))
                Text("Objective: ${lab.challengeObjective}", fontFamily = InterFontFamily, fontWeight = FontWeight.SemiBold, fontSize = 12.sp, color = AcademyColors.TextPrimary)
                Spacer(Modifier.height(8.dp))
                AcademyCodeEditor(
                    code = state.cyberLabSubmission,
                    onCodeChange = viewModel::updateCyberLabSubmission,
                    label = "DEFENSIVE PATCH EDITOR",
                    testTag = "cyber_lab_editor",
                    minLines = 5
                )
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = viewModel::verifyCyberLabPatch,
                        colors = ButtonDefaults.buttonColors(containerColor = AcademyColors.Success),
                        modifier = Modifier.weight(1f).testTag("cyber_lab_verify_button")
                    ) {
                        Text("Verify Safe Patch", fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = viewModel::revealCyberLabSolution,
                        border = BorderStroke(1.dp, AcademyColors.NeonPurple)
                    ) {
                        Text("Show Secure Fix", color = AcademyColors.TextPrimary)
                    }
                }
                state.cyberLabFeedback?.let { fb ->
                    Spacer(Modifier.height(10.dp))
                    val clr = if (state.cyberLabPassed) AcademyColors.Success else AcademyColors.Error
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = clr.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, clr)
                    ) {
                        Text(fb, fontFamily = InterFontFamily, fontSize = 12.sp, color = clr, modifier = Modifier.padding(10.dp))
                    }
                }
            }
        }
    }
}

// =============================================================================
// TAB 6: PROJECT BUILDER (11 REAL-WORLD PROJECTS)
// =============================================================================

@Composable
fun ProjectBuilderTab(
    state: CodeAcademyUiState,
    viewModel: CodeAcademyViewModel,
    modifier: Modifier = Modifier
) {
    val tpl = state.selectedProjectTemplate
    val isCompleted = tpl.id in state.progress.completedProjectIds

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            AcademySectionHeader(
                title = "Guided Project Builder (11 Real Projects)",
                subtitle = "Calculator, To-Do, Weather, Chatbot, Websites, Android, Game, Database, AI & Automation"
            )
            Spacer(Modifier.height(10.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(CodeAcademyEcosystemCatalog.projectTemplates, key = { it.id }) { proj ->
                    val done = proj.id in state.progress.completedProjectIds
                    AcademyNeonPill(
                        text = if (done) "✓ ${proj.title}" else proj.title,
                        selected = proj.id == tpl.id,
                        accent = if (done) AcademyColors.Success else AcademyColors.NeonBlue,
                        onClick = { viewModel.selectProjectTemplate(proj) }
                    )
                }
            }
        }

        item {
            Academy3DCard(accentColor = AcademyColors.NeonBlue) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${tpl.category.uppercase()} · ${tpl.language} · ${tpl.level.title}",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 10.sp,
                            color = AcademyColors.NeonBlue
                        )
                        Text(
                            text = tpl.title,
                            fontFamily = SpaceGroteskFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 19.sp,
                            color = AcademyColors.TextPrimary
                        )
                    }
                    if (isCompleted) {
                        Icon(Icons.Default.CheckCircle, contentDescription = "Completed", tint = AcademyColors.Success, modifier = Modifier.size(24.dp))
                    }
                }
                Spacer(Modifier.height(6.dp))
                Text(tpl.description, fontFamily = InterFontFamily, fontSize = 13.sp, color = AcademyColors.TextSecondary)
                Spacer(Modifier.height(10.dp))
                Text("STEP-BY-STEP MILESTONES", fontFamily = JetBrainsMonoFontFamily, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = AcademyColors.NeonPurple)
                Spacer(Modifier.height(6.dp))
                tpl.milestones.forEachIndexed { idx, milestone ->
                    val key = "${tpl.id}_$idx"
                    val checked = key in state.projectCompletedMilestones
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { viewModel.toggleProjectMilestone(key) }
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = if (checked) Icons.Default.CheckBox else Icons.Default.CheckBoxOutlineBlank,
                            contentDescription = milestone,
                            tint = if (checked) AcademyColors.Success else AcademyColors.TextSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(milestone, fontFamily = InterFontFamily, fontSize = 12.sp, color = AcademyColors.TextPrimary)
                    }
                }
                Spacer(Modifier.height(10.dp))
                AcademyCodeEditor(
                    code = state.projectCodeDraft,
                    onCodeChange = viewModel::updateProjectCodeDraft,
                    label = "${tpl.title.uppercase()} WORKSPACE",
                    testTag = "project_builder_editor",
                    minLines = 8
                )
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = viewModel::runProjectCode,
                        colors = ButtonDefaults.buttonColors(containerColor = AcademyColors.Success),
                        modifier = Modifier.testTag("project_run_button")
                    ) {
                        Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Run Project", fontWeight = FontWeight.Bold)
                    }
                    Button(
                        onClick = viewModel::requestProjectAiGuidance,
                        colors = ButtonDefaults.buttonColors(containerColor = AcademyColors.NeonPurple)
                    ) {
                        Icon(Icons.Default.Psychology, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("AI Coach")
                    }
                    OutlinedButton(
                        onClick = viewModel::loadProjectIntoPythonIde,
                        border = BorderStroke(1.dp, AcademyColors.NeonBlue)
                    ) {
                        Icon(Icons.Default.Terminal, contentDescription = null, tint = AcademyColors.NeonBlue, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Open in IDE", color = AcademyColors.TextPrimary)
                    }
                    OutlinedButton(
                        onClick = viewModel::markSelectedProjectCompleted,
                        border = BorderStroke(1.dp, AcademyColors.Success)
                    ) {
                        Text(if (isCompleted) "Completed ✓" else "Mark Done (+120 XP)", color = AcademyColors.Success)
                    }
                }

                state.projectRunResult?.let { r ->
                    Spacer(Modifier.height(10.dp))
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = AcademyColors.BgEditor,
                        border = BorderStroke(1.dp, if (r.success) AcademyColors.Success else AcademyColors.Error)
                    ) {
                        Text(
                            text = if (r.success) r.stdout.ifBlank { "Executed successfully." } else r.stderr,
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 12.sp,
                            color = if (r.success) AcademyColors.Success else AcademyColors.Error,
                            modifier = Modifier.fillMaxWidth().padding(10.dp)
                        )
                    }
                }

                if (state.projectAiLoading) {
                    Spacer(Modifier.height(10.dp))
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        CircularProgressIndicator(modifier = Modifier.size(16.dp), color = AcademyColors.NeonPurple, strokeWidth = 2.dp)
                        Text("Generating AI architectural guidance...", fontSize = 12.sp, color = AcademyColors.TextSecondary)
                    }
                } else if (state.projectAiGuidance.isNotBlank()) {
                    Spacer(Modifier.height(10.dp))
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = AcademyColors.NeonPurple.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, AcademyColors.NeonPurple)
                    ) {
                        Text(state.projectAiGuidance, fontFamily = InterFontFamily, fontSize = 12.sp, lineHeight = 18.sp, color = AcademyColors.TextPrimary, modifier = Modifier.padding(10.dp))
                    }
                }
            }
        }
    }
}

// =============================================================================
// TAB 7: CODING CHALLENGES (DAILY + TIMED PRACTICE + AUTO TEST RUNNER)
// =============================================================================

@Composable
fun CodingChallengesTab(
    state: CodeAcademyUiState,
    viewModel: CodeAcademyViewModel,
    modifier: Modifier = Modifier
) {
    val filtered = CodeAcademyEcosystemCatalog.codingChallenges.filter {
        state.challengeDifficultyFilter == null || it.difficulty == state.challengeDifficultyFilter
    }
    val ch = state.activeChallenge
    val minutes = state.challengeSecondsRemaining / 60
    val seconds = state.challengeSecondsRemaining % 60
    val timerText = "%02d:%02d".format(minutes, seconds)

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            AcademySectionHeader(
                title = "Coding Challenges & Timed Arena",
                subtitle = "Automated sandbox test evaluation, hints, explanations & badges"
            )
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AcademyNeonPill("All", state.challengeDifficultyFilter == null, onClick = { viewModel.selectChallengeDifficulty(null) })
                AcademyLevel.entries.forEach { lvl ->
                    AcademyNeonPill(
                        text = lvl.title.substringAfter("· "),
                        selected = state.challengeDifficultyFilter == lvl,
                        accent = AcademyColors.NeonPurple,
                        onClick = { viewModel.selectChallengeDifficulty(lvl) }
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(filtered, key = { it.id }) { item ->
                    val done = item.id in state.progress.completedChallengeIds
                    AcademyNeonPill(
                        text = (if (item.isDaily) "★ " else "") + item.title + (if (done) " ✓" else ""),
                        selected = item.id == ch.id,
                        accent = if (done) AcademyColors.Success else AcademyColors.NeonBlue,
                        leadingIcon = Icons.Default.EmojiEvents,
                        onClick = { viewModel.selectChallenge(item) }
                    )
                }
            }
        }

        item {
            Academy3DCard(accentColor = AcademyColors.NeonBlue) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${ch.difficulty.title} · +${ch.xpReward} XP",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 10.sp,
                            color = AcademyColors.NeonBlue
                        )
                        Text(
                            text = ch.title,
                            fontFamily = SpaceGroteskFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = AcademyColors.TextPrimary
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (state.challengeTimerRunning) AcademyColors.Warning.copy(alpha = 0.2f) else AcademyColors.BgEditor,
                        border = BorderStroke(1.dp, if (state.challengeTimerRunning) AcademyColors.Warning else AcademyColors.BorderSubtle),
                        modifier = Modifier.clickable(onClick = viewModel::toggleChallengeTimer)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Default.Timer, contentDescription = "Toggle timer", tint = AcademyColors.Warning, modifier = Modifier.size(16.dp))
                            Text(timerText, fontFamily = JetBrainsMonoFontFamily, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = AcademyColors.TextPrimary)
                        }
                    }
                }
                Spacer(Modifier.height(6.dp))
                Text(ch.description, fontFamily = InterFontFamily, fontSize = 13.sp, color = AcademyColors.TextSecondary)
                Spacer(Modifier.height(10.dp))
                AcademyCodeEditor(
                    code = state.challengeCodeDraft,
                    onCodeChange = viewModel::updateChallengeCodeDraft,
                    label = "PYTHON CHALLENGE ARENA",
                    testTag = "challenge_code_editor",
                    minLines = 8
                )
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = viewModel::submitChallengeSolution,
                        colors = ButtonDefaults.buttonColors(containerColor = AcademyColors.Success),
                        modifier = Modifier.weight(1f).testTag("challenge_submit_button")
                    ) {
                        Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Run All Tests", fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = viewModel::toggleChallengeHint,
                        border = BorderStroke(1.dp, AcademyColors.Warning)
                    ) {
                        Icon(Icons.Default.Lightbulb, contentDescription = null, tint = AcademyColors.Warning, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Hint", color = AcademyColors.Warning)
                    }
                    OutlinedButton(
                        onClick = viewModel::revealChallengeSolution,
                        border = BorderStroke(1.dp, AcademyColors.NeonPurple)
                    ) {
                        Text("Solution", color = AcademyColors.TextPrimary)
                    }
                }

                if (state.challengeShowHint) {
                    Spacer(Modifier.height(8.dp))
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = AcademyColors.Warning.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, AcademyColors.Warning)
                    ) {
                        Text("Hint: ${ch.hint}", fontFamily = InterFontFamily, fontSize = 12.sp, color = AcademyColors.Warning, modifier = Modifier.padding(10.dp))
                    }
                }

                state.challengeEvalResult?.let { eval ->
                    Spacer(Modifier.height(10.dp))
                    val clr = if (eval.allPassed) AcademyColors.Success else AcademyColors.Error
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = clr.copy(alpha = 0.13f),
                        border = BorderStroke(1.dp, clr)
                    ) {
                        Column(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = if (eval.allPassed) "ALL ${eval.passedCount}/${eval.totalCount} TESTS PASSED · +${ch.xpReward} XP (${eval.executionTimeMs}ms)"
                                else "${eval.passedCount}/${eval.totalCount} TESTS PASSED (${eval.executionTimeMs}ms)",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                color = clr
                            )
                            eval.caseDetails.forEach { detail ->
                                Text(detail, fontFamily = JetBrainsMonoFontFamily, fontSize = 11.sp, color = AcademyColors.TextPrimary)
                            }
                            if (eval.allPassed) {
                                Spacer(Modifier.height(4.dp))
                                Text("Explanation: ${ch.explanation}", fontFamily = InterFontFamily, fontSize = 12.sp, color = AcademyColors.TextSecondary)
                            }
                        }
                    }
                }
            }
        }
    }
}

// =============================================================================
// TAB 8: AI CODE GENERATOR (NATURAL LANGUAGE -> 7 REAL PROJECT TYPES)
// =============================================================================

@Composable
fun AiCodeGeneratorTab(
    state: CodeAcademyUiState,
    viewModel: CodeAcademyViewModel,
    modifier: Modifier = Modifier
) {
    val clipboard = LocalClipboardManager.current

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            AcademySectionHeader(
                title = "AI Code Generator Studio",
                subtitle = "Describe what you want in plain English — NEXORA AI generates, explains, and loads editable code"
            )
            Spacer(Modifier.height(10.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(GeneratorTarget.entries) { target ->
                    AcademyNeonPill(
                        text = target.label,
                        selected = state.generatorTarget == target,
                        accent = AcademyColors.NeonPurple,
                        leadingIcon = Icons.Default.AutoAwesome,
                        onClick = { viewModel.selectGeneratorTarget(target) }
                    )
                }
            }
        }

        item {
            Academy3DCard(accentColor = AcademyColors.NeonPurple) {
                Text(
                    text = "NATURAL LANGUAGE SPECIFICATION (${state.generatorTarget.label.uppercase()})",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = AcademyColors.NeonBlue
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = state.generatorPrompt,
                    onValueChange = viewModel::updateGeneratorPrompt,
                    placeholder = { Text("Describe the script, website, API, Android app, or database you want...", color = AcademyColors.TextMuted) },
                    minLines = 3,
                    maxLines = 5,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = AcademyColors.NeonBlue,
                        unfocusedBorderColor = AcademyColors.BorderSubtle,
                        focusedTextColor = AcademyColors.TextPrimary,
                        unfocusedTextColor = AcademyColors.TextPrimary,
                        focusedContainerColor = AcademyColors.BgEditor,
                        unfocusedContainerColor = AcademyColors.BgEditor
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().testTag("ai_generator_prompt_input")
                )
                Spacer(Modifier.height(10.dp))
                Button(
                    onClick = viewModel::generateCodeFromPrompt,
                    enabled = !state.generatorLoading,
                    colors = ButtonDefaults.buttonColors(containerColor = AcademyColors.ElectricBlue),
                    modifier = Modifier.fillMaxWidth().testTag("ai_generator_generate_button")
                ) {
                    if (state.generatorLoading) {
                        CircularProgressIndicator(modifier = Modifier.size(16.dp), color = AcademyColors.TextPrimary, strokeWidth = 2.dp)
                        Spacer(Modifier.width(8.dp))
                        Text("Generating with NEXORA AI...")
                    } else {
                        Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Generate ${state.generatorTarget.label}", fontFamily = SpaceGroteskFontFamily, fontWeight = FontWeight.Bold)
                    }
                }
                state.generatorStatus?.let { st ->
                    Spacer(Modifier.height(6.dp))
                    Text(st, fontFamily = JetBrainsMonoFontFamily, fontSize = 11.sp, color = AcademyColors.NeonBlue)
                }
            }
        }

        if (state.generatedCode.isNotBlank()) {
            item {
                Academy3DCard(accentColor = AcademyColors.NeonBlue) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "GENERATED CODE (EDITABLE)",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = AcademyColors.NeonBlue
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = { clipboard.setText(AnnotatedString(state.generatedCode)) },
                                border = BorderStroke(1.dp, AcademyColors.BorderSubtle),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Icon(Icons.Default.ContentCopy, contentDescription = "Copy code", tint = AcademyColors.NeonBlue, modifier = Modifier.size(14.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Copy", fontSize = 11.sp, color = AcademyColors.TextPrimary)
                            }
                            Button(
                                onClick = viewModel::openGeneratedCodeInPythonIde,
                                colors = ButtonDefaults.buttonColors(containerColor = AcademyColors.NeonPurple),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Icon(Icons.Default.Terminal, contentDescription = null, modifier = Modifier.size(14.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Open in IDE", fontSize = 11.sp)
                            }
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    AcademyCodeEditor(
                        code = state.generatedCode,
                        onCodeChange = viewModel::updateGeneratedCode,
                        label = "GENERATED ${state.generatorTarget.extension.uppercase()}",
                        testTag = "ai_generator_output_editor",
                        minLines = 10
                    )
                    if (state.generatedExplanation.isNotBlank()) {
                        Spacer(Modifier.height(10.dp))
                        Text("HOW IT WORKS", fontFamily = JetBrainsMonoFontFamily, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = AcademyColors.Success)
                        Spacer(Modifier.height(4.dp))
                        Text(state.generatedExplanation, fontFamily = InterFontFamily, fontSize = 12.sp, lineHeight = 18.sp, color = AcademyColors.TextSecondary)
                    }
                }
            }
        }
    }
}
