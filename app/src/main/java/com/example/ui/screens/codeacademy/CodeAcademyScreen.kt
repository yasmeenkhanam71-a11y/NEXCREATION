package com.example.ui.screens.codeacademy

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.codeacademy.AcademyLesson
import com.example.codeacademy.AcademyLevel
import com.example.codeacademy.CodeAcademyCatalog
import com.example.codeacademy.CodeAcademyTab
import com.example.codeacademy.ProgrammingLanguageCourse
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.SpaceGroteskFontFamily
import com.example.ui.viewmodel.CodeAcademyUiState
import com.example.ui.viewmodel.CodeAcademyViewModel

@Composable
fun CodeAcademyScreen(
    viewModel: CodeAcademyViewModel,
    onBack: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    BackHandler {
        if (state.activeLesson != null) {
            viewModel.closeLesson()
        } else if (state.activeTab != CodeAcademyTab.DASHBOARD) {
            viewModel.selectTab(CodeAcademyTab.DASHBOARD)
        } else {
            onBack()
        }
    }

    Scaffold(
        containerColor = AcademyColors.BgCanvas,
        topBar = {
            CodeAcademyTopHeader(
                state = state,
                onBack = {
                    if (state.activeLesson != null) viewModel.closeLesson()
                    else onBack()
                }
            )
        }
    ) { innerPadding ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(AcademyColors.BgCanvas, Color(0xFF0A1022), AcademyColors.BgCanvas)
                    )
                )
        ) {
            val isExpandedLayout = maxWidth >= 720.dp

            if (isExpandedLayout) {
                Row(modifier = Modifier.fillMaxSize()) {
                    // Desktop / Tablet Navigation Sidebar
                    Column(
                        modifier = Modifier
                            .width(220.dp)
                            .fillMaxHeight()
                            .background(AcademyColors.BgSurface)
                            .border(1.dp, AcademyColors.BorderSubtle)
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "ACADEMY MODULES",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = AcademyColors.NeonBlue,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                        CodeAcademyTab.entries.forEach { tab ->
                            val selected = state.activeTab == tab
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .defaultMinSize(minHeight = 48.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(
                                        if (selected) AcademyColors.NeonBlue.copy(alpha = 0.16f)
                                        else Color.Transparent
                                    )
                                    .border(
                                        width = if (selected) 1.dp else 0.dp,
                                        color = if (selected) AcademyColors.NeonBlue else Color.Transparent,
                                        shape = RoundedCornerShape(12.dp)
                                    )
                                    .clickable { viewModel.selectTab(tab) }
                                    .padding(horizontal = 12.dp, vertical = 10.dp)
                                    .testTag("academy_nav_${tab.name.lowercase()}"),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = tabIcon(tab),
                                    contentDescription = tab.label,
                                    tint = if (selected) AcademyColors.NeonBlue else AcademyColors.TextSecondary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = tab.label,
                                    fontFamily = SpaceGroteskFontFamily,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    fontSize = 13.sp,
                                    color = if (selected) AcademyColors.TextPrimary else AcademyColors.TextSecondary
                                )
                            }
                        }
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        CodeAcademyTabContent(
                            state = state,
                            viewModel = viewModel,
                            modifier = Modifier.widthIn(max = 980.dp)
                        )
                    }
                }
            } else {
                Column(modifier = Modifier.fillMaxSize()) {
                    // Mobile Neon Tab Bar
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(AcademyColors.BgSurface.copy(alpha = 0.92f))
                            .horizontalScroll(rememberScrollState())
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CodeAcademyTab.entries.forEach { tab ->
                            AcademyNeonPill(
                                text = tab.label,
                                selected = state.activeTab == tab,
                                accent = if (tab == CodeAcademyTab.CYBER_ACADEMY) AcademyColors.NeonPurple else AcademyColors.NeonBlue,
                                leadingIcon = tabIcon(tab),
                                onClick = { viewModel.selectTab(tab) },
                                modifier = Modifier.testTag("academy_tab_${tab.name.lowercase()}")
                            )
                        }
                    }

                    Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                        CodeAcademyTabContent(
                            state = state,
                            viewModel = viewModel,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CodeAcademyTopHeader(
    state: CodeAcademyUiState,
    onBack: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(AcademyColors.BgSurface)
            .statusBarsPadding()
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("code_academy_back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = AcademyColors.TextPrimary
                )
            }
            Spacer(Modifier.width(4.dp))
            Column {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "NEXORA CODE ACADEMY",
                        fontFamily = SpaceGroteskFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 15.sp,
                        color = AcademyColors.TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = AcademyColors.NeonPurple.copy(alpha = 0.24f),
                        border = BorderStroke(1.dp, AcademyColors.NeonPurple)
                    ) {
                        Text(
                            text = "NEXORA AI",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = AcademyColors.NeonBlue,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
                Text(
                    text = "From Beginner to Brilliant Programmer.",
                    fontFamily = InterFontFamily,
                    fontSize = 11.sp,
                    color = AcademyColors.TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        // XP & Streak Pill
        Surface(
            shape = RoundedCornerShape(999.dp),
            color = AcademyColors.BgElevated,
            border = BorderStroke(1.dp, AcademyColors.NeonBlue.copy(alpha = 0.55f))
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    Icons.Default.LocalFireDepartment,
                    contentDescription = "Streak",
                    tint = AcademyColors.Warning,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = "${state.progress.dailyStreakDays}d · ${state.progress.totalXp} XP",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = AcademyColors.TextPrimary
                )
            }
        }
    }
}

@Composable
private fun CodeAcademyTabContent(
    state: CodeAcademyUiState,
    viewModel: CodeAcademyViewModel,
    modifier: Modifier = Modifier
) {
    when (state.activeTab) {
        CodeAcademyTab.DASHBOARD -> StudentProgressDashboardTab(state, viewModel, modifier)
        CodeAcademyTab.COURSES -> CoursesAndCurriculumTab(state, viewModel, modifier)
        CodeAcademyTab.PYTHON_IDE -> PythonStudioIdeTab(state, viewModel, modifier)
        CodeAcademyTab.AI_MENTOR -> AiCodingTeacherTab(state, viewModel, modifier)
        CodeAcademyTab.CYBER_ACADEMY -> EthicalCyberAcademyTab(state, viewModel, modifier)
        CodeAcademyTab.PROJECTS -> ProjectBuilderTab(state, viewModel, modifier)
        CodeAcademyTab.CHALLENGES -> CodingChallengesTab(state, viewModel, modifier)
        CodeAcademyTab.AI_GENERATOR -> AiCodeGeneratorTab(state, viewModel, modifier)
    }
}

private fun tabIcon(tab: CodeAcademyTab): ImageVector = when (tab) {
    CodeAcademyTab.DASHBOARD -> Icons.Default.Dashboard
    CodeAcademyTab.COURSES -> Icons.Default.School
    CodeAcademyTab.PYTHON_IDE -> Icons.Default.Terminal
    CodeAcademyTab.AI_MENTOR -> Icons.Default.Psychology
    CodeAcademyTab.CYBER_ACADEMY -> Icons.Default.Security
    CodeAcademyTab.PROJECTS -> Icons.Default.Build
    CodeAcademyTab.CHALLENGES -> Icons.Default.EmojiEvents
    CodeAcademyTab.AI_GENERATOR -> Icons.Default.AutoAwesome
}

// =============================================================================
// TAB 1: STUDENT PROGRESS DASHBOARD
// =============================================================================

@Composable
private fun StudentProgressDashboardTab(
    state: CodeAcademyUiState,
    viewModel: CodeAcademyViewModel,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Futuristic Hero Banner
        item {
            Academy3DCard(accentColor = AcademyColors.NeonBlue) {
                Text(
                    text = "LEARN. BUILD. INNOVATE.",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = AcademyColors.NeonBlue
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Your Programming & AI Engineering Command Center",
                    fontFamily = SpaceGroteskFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 21.sp,
                    color = AcademyColors.TextPrimary
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "20 languages, 4 skill tracks, isolated Python Studio IDE, 24/7 AI Coding Teacher, and safe ethical cybersecurity labs.",
                    fontFamily = InterFontFamily,
                    fontSize = 13.sp,
                    color = AcademyColors.TextSecondary
                )
                Spacer(Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Overall Academy Progress",
                        fontFamily = SpaceGroteskFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp,
                        color = AcademyColors.TextPrimary
                    )
                    Text(
                        text = "${state.overallProgressPercent}%",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = AcademyColors.NeonBlue
                    )
                }
                Spacer(Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = { (state.overallProgressPercent / 100f).coerceIn(0f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(999.dp)),
                    color = AcademyColors.NeonBlue,
                    trackColor = AcademyColors.BgEditor
                )
                Spacer(Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = { viewModel.selectTab(CodeAcademyTab.PYTHON_IDE) },
                        colors = ButtonDefaults.buttonColors(containerColor = AcademyColors.ElectricBlue),
                        modifier = Modifier.weight(1f).testTag("dashboard_launch_python_ide")
                    ) {
                        Icon(Icons.Default.Terminal, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Open Python IDE", fontFamily = SpaceGroteskFontFamily, fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = { viewModel.selectTab(CodeAcademyTab.AI_MENTOR) },
                        border = BorderStroke(1.dp, AcademyColors.NeonPurple),
                        modifier = Modifier.weight(1f).testTag("dashboard_launch_ai_mentor")
                    ) {
                        Icon(Icons.Default.Psychology, contentDescription = null, tint = AcademyColors.NeonPurple, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("AI Teacher", color = AcademyColors.TextPrimary, fontFamily = SpaceGroteskFontFamily, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Core Telemetry Grid
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                AcademyStatTile(
                    label = "Completed Lessons",
                    value = "${state.progress.completedLessonIds.size}",
                    accent = AcademyColors.NeonBlue,
                    icon = Icons.Default.CheckCircle,
                    modifier = Modifier.weight(1f)
                )
                AcademyStatTile(
                    label = "Coding Accuracy",
                    value = "${state.progress.codingAccuracyPercent}%",
                    accent = AcademyColors.Success,
                    icon = Icons.Default.Bolt,
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                AcademyStatTile(
                    label = "Projects & Labs",
                    value = "${state.progress.completedProjectIds.size + state.progress.completedCyberLabIds.size}",
                    accent = AcademyColors.NeonPurple,
                    icon = Icons.Default.Build,
                    modifier = Modifier.weight(1f)
                )
                AcademyStatTile(
                    label = "Daily Streak",
                    value = "${state.progress.dailyStreakDays} Days",
                    accent = AcademyColors.Warning,
                    icon = Icons.Default.LocalFireDepartment,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Skills Mastered
        item {
            AcademySectionHeader(
                title = "Skills Mastered",
                subtitle = "Automatically unlocked as you pass exercises, labs, and projects"
            )
            Spacer(Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(state.masteredSkills) { skill ->
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = AcademyColors.BgElevated,
                        border = BorderStroke(1.dp, AcademyColors.NeonBlue.copy(alpha = 0.45f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Default.Verified, contentDescription = null, tint = AcademyColors.Success, modifier = Modifier.size(14.dp))
                            Text(skill, fontFamily = SpaceGroteskFontFamily, fontSize = 12.sp, color = AcademyColors.TextPrimary)
                        }
                    }
                }
            }
        }

        // Recommended Next Lessons
        item {
            AcademySectionHeader(
                title = "Recommended Next Lessons",
                subtitle = "Personalized path from Level 1 Beginner to Level 4 Professional"
            )
            Spacer(Modifier.height(10.dp))
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                state.recommendedLessons.forEach { lesson ->
                    Academy3DCard(
                        accentColor = AcademyColors.NeonPurple,
                        onClick = { viewModel.openLesson(lesson) }
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${lesson.languageId.uppercase()} · ${lesson.level.title}",
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 10.sp,
                                    color = AcademyColors.NeonBlue
                                )
                                Spacer(Modifier.height(3.dp))
                                Text(
                                    text = lesson.title,
                                    fontFamily = SpaceGroteskFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = AcademyColors.TextPrimary
                                )
                                Text(
                                    text = lesson.summary,
                                    fontFamily = InterFontFamily,
                                    fontSize = 12.sp,
                                    color = AcademyColors.TextSecondary,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Spacer(Modifier.width(8.dp))
                            Icon(Icons.Default.PlayArrow, contentDescription = "Start Lesson", tint = AcademyColors.NeonBlue)
                        }
                    }
                }
            }
        }

        // Achievement Badges
        item {
            AcademySectionHeader(
                title = "Achievement Badges",
                subtitle = "${state.badges.count { it.unlocked }}/${state.badges.size} unlocked"
            )
            Spacer(Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(state.badges) { badge ->
                    Academy3DCard(
                        modifier = Modifier.width(190.dp),
                        accentColor = if (badge.unlocked) AcademyColors.Success else AcademyColors.BorderSubtle
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(
                                Icons.Default.EmojiEvents,
                                contentDescription = badge.title,
                                tint = if (badge.unlocked) AcademyColors.Warning else AcademyColors.TextMuted,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = if (badge.unlocked) "UNLOCKED" else "LOCKED",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 10.sp,
                                color = if (badge.unlocked) AcademyColors.Success else AcademyColors.TextMuted
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = badge.title,
                            fontFamily = SpaceGroteskFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = AcademyColors.TextPrimary
                        )
                        Spacer(Modifier.height(3.dp))
                        Text(
                            text = badge.description,
                            fontFamily = InterFontFamily,
                            fontSize = 11.sp,
                            color = AcademyColors.TextSecondary
                        )
                    }
                }
            }
        }

        // Certificates Earned
        item {
            AcademySectionHeader(
                title = "Certificates Earned",
                subtitle = "Complete track milestones to unlock NEXORA certificates"
            )
            Spacer(Modifier.height(8.dp))
            if (state.certificates.isEmpty()) {
                Academy3DCard(accentColor = AcademyColors.BorderSubtle) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Icon(Icons.Default.WorkspacePremium, contentDescription = null, tint = AcademyColors.NeonPurple, modifier = Modifier.size(28.dp))
                        Column {
                            Text(
                                text = "Your First Certificate Awaits",
                                fontFamily = SpaceGroteskFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = AcademyColors.TextPrimary
                            )
                            Text(
                                text = "Complete 2 Beginner lessons or earn 80 XP to unlock the NEXORA Certified Beginner Programmer credential.",
                                fontFamily = InterFontFamily,
                                fontSize = 12.sp,
                                color = AcademyColors.TextSecondary
                            )
                        }
                    }
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    state.certificates.forEach { cert ->
                        Academy3DCard(accentColor = AcademyColors.Warning) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                Icon(Icons.Default.WorkspacePremium, contentDescription = cert.title, tint = AcademyColors.Warning, modifier = Modifier.size(30.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(cert.title, fontFamily = SpaceGroteskFontFamily, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = AcademyColors.TextPrimary)
                                    Text("${cert.levelTitle} · Issued ${cert.earnedDate}", fontFamily = JetBrainsMonoFontFamily, fontSize = 11.sp, color = AcademyColors.NeonBlue)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// =============================================================================
// TAB 2: 20 PROGRAMMING LANGUAGES & 4-LEVEL LEARNING SYSTEM
// =============================================================================

@Composable
private fun CoursesAndCurriculumTab(
    state: CodeAcademyUiState,
    viewModel: CodeAcademyViewModel,
    modifier: Modifier = Modifier
) {
    val activeLesson = state.activeLesson
    if (activeLesson != null) {
        InteractiveLessonWorkspace(
            lesson = activeLesson,
            state = state,
            viewModel = viewModel,
            modifier = modifier
        )
        return
    }

    val filteredLanguages = CodeAcademyCatalog.languages.filter { lang ->
        val q = state.languageSearchQuery.trim()
        q.isBlank() || lang.name.contains(q, ignoreCase = true) || lang.category.contains(q, ignoreCase = true)
    }

    val roadmapTopics = CodeAcademyCatalog.fourLevelTopics.filter { topic ->
        state.selectedLevelFilter == null || topic.level == state.selectedLevelFilter
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            AcademySectionHeader(
                title = "20 Programming Languages",
                subtitle = "Python, Java, JS, TS, C/C++/C#, HTML, CSS, PHP, SQL, Kotlin, Swift, Go, Rust, Dart, Ruby, R, MATLAB & Bash"
            )
            Spacer(Modifier.height(10.dp))
            OutlinedTextField(
                value = state.languageSearchQuery,
                onValueChange = viewModel::updateLanguageSearch,
                placeholder = { Text("Search 20 languages (e.g. Python, Rust, SQL, Kotlin...)", color = AcademyColors.TextMuted, fontSize = 13.sp) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search", tint = AcademyColors.NeonBlue) },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = AcademyColors.NeonBlue,
                    unfocusedBorderColor = AcademyColors.BorderSubtle,
                    focusedTextColor = AcademyColors.TextPrimary,
                    unfocusedTextColor = AcademyColors.TextPrimary,
                    focusedContainerColor = AcademyColors.BgSurface,
                    unfocusedContainerColor = AcademyColors.BgSurface
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().testTag("courses_language_search")
            )
        }

        // Language Horizontal Cards
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(filteredLanguages, key = { it.id }) { lang ->
                    val selected = lang.id == state.selectedLanguage.id
                    val doneCount = lang.lessons.count { it.id in state.progress.completedLessonIds }
                    LanguageChipCard(
                        course = lang,
                        selected = selected,
                        completedLessons = doneCount,
                        onClick = { viewModel.selectLanguage(lang) }
                    )
                }
            }
        }

        // Selected Language Lessons across Levels 1–4
        item {
            val lang = state.selectedLanguage
            Academy3DCard(accentColor = Color(lang.accentHex)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${lang.name} Track (${lang.fileExtension})",
                            fontFamily = SpaceGroteskFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = AcademyColors.TextPrimary
                        )
                        Text(
                            text = lang.tagline,
                            fontFamily = InterFontFamily,
                            fontSize = 12.sp,
                            color = AcademyColors.TextSecondary
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = Color(lang.accentHex).copy(alpha = 0.2f),
                        border = BorderStroke(1.dp, Color(lang.accentHex))
                    ) {
                        Text(
                            text = lang.badge,
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = Color(lang.accentHex),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    lang.lessons.forEach { lesson ->
                        val completed = lesson.id in state.progress.completedLessonIds
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(AcademyColors.BgEditor)
                                .border(
                                    1.dp,
                                    if (completed) AcademyColors.Success.copy(alpha = 0.6f) else AcademyColors.BorderSubtle,
                                    RoundedCornerShape(12.dp)
                                )
                                .clickable { viewModel.openLesson(lesson) }
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${lesson.level.title} · ${lesson.durationMinutes} min",
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 10.sp,
                                    color = if (completed) AcademyColors.Success else AcademyColors.NeonBlue
                                )
                                Text(
                                    text = lesson.title,
                                    fontFamily = SpaceGroteskFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = AcademyColors.TextPrimary
                                )
                                Text(
                                    text = lesson.summary,
                                    fontFamily = InterFontFamily,
                                    fontSize = 12.sp,
                                    color = AcademyColors.TextSecondary,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Spacer(Modifier.width(8.dp))
                            Icon(
                                imageVector = if (completed) Icons.Default.CheckCircle else Icons.Default.PlayArrow,
                                contentDescription = "Open lesson",
                                tint = if (completed) AcademyColors.Success else AcademyColors.NeonBlue
                            )
                        }
                    }
                }
            }
        }

        // 4-Level Beginner to Professional Learning Roadmap
        item {
            AcademySectionHeader(
                title = "4-Level Learning System",
                subtitle = "Structured roadmap from absolute zero to production AI & Full-Stack engineering"
            )
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AcademyNeonPill(
                    text = "All Levels",
                    selected = state.selectedLevelFilter == null,
                    onClick = { viewModel.selectLevelFilter(null) }
                )
                AcademyLevel.entries.forEach { lvl ->
                    AcademyNeonPill(
                        text = lvl.title,
                        selected = state.selectedLevelFilter == lvl,
                        accent = if (lvl.number >= 3) AcademyColors.NeonPurple else AcademyColors.NeonBlue,
                        onClick = { viewModel.selectLevelFilter(lvl) }
                    )
                }
            }
        }

        items(roadmapTopics, key = { it.id }) { topic ->
            val targetCourse = CodeAcademyCatalog.languages.firstOrNull { it.id == topic.recommendedLanguageId }
                ?: CodeAcademyCatalog.languages.first()
            val targetLesson = targetCourse.lessons.firstOrNull { it.level == topic.level } ?: targetCourse.lessons.first()
            Academy3DCard(
                accentColor = if (topic.level.number >= 3) AcademyColors.NeonPurple else AcademyColors.NeonBlue,
                onClick = { viewModel.openLesson(targetLesson) }
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${topic.level.title} · Recommended: ${targetCourse.name}",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 10.sp,
                            color = AcademyColors.NeonBlue
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = topic.title,
                            fontFamily = SpaceGroteskFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = AcademyColors.TextPrimary
                        )
                        Text(
                            text = topic.description,
                            fontFamily = InterFontFamily,
                            fontSize = 12.sp,
                            color = AcademyColors.TextSecondary
                        )
                    }
                    Icon(Icons.Default.Code, contentDescription = "Launch topic", tint = AcademyColors.NeonBlue)
                }
            }
        }
    }
}

@Composable
private fun LanguageChipCard(
    course: ProgrammingLanguageCourse,
    selected: Boolean,
    completedLessons: Int,
    onClick: () -> Unit
) {
    val accent = Color(course.accentHex)
    val shape = RoundedCornerShape(14.dp)
    Column(
        modifier = Modifier
            .width(138.dp)
            .clip(shape)
            .background(if (selected) accent.copy(alpha = 0.2f) else AcademyColors.BgSurface)
            .border(if (selected) 1.5.dp else 1.dp, if (selected) accent else AcademyColors.BorderSubtle, shape)
            .clickable(onClick = onClick)
            .padding(12.dp)
            .testTag("lang_card_${course.id}")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = course.badge,
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 12.sp,
                color = accent
            )
            Text(
                text = "$completedLessons/${course.lessons.size}",
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 10.sp,
                color = AcademyColors.TextSecondary
            )
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text = course.name,
            fontFamily = SpaceGroteskFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            color = AcademyColors.TextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = course.category,
            fontFamily = InterFontFamily,
            fontSize = 10.sp,
            color = AcademyColors.TextSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun InteractiveLessonWorkspace(
    lesson: AcademyLesson,
    state: CodeAcademyUiState,
    viewModel: CodeAcademyViewModel,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = viewModel::closeLesson,
                    border = BorderStroke(1.dp, AcademyColors.BorderSubtle)
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "All Courses", tint = AcademyColors.NeonBlue, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("All Courses", color = AcademyColors.TextPrimary)
                }
                Button(
                    onClick = viewModel::askMentorAboutActiveLesson,
                    colors = ButtonDefaults.buttonColors(containerColor = AcademyColors.NeonPurple)
                ) {
                    Icon(Icons.Default.Psychology, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Ask AI Teacher", fontFamily = SpaceGroteskFontFamily, fontWeight = FontWeight.Bold)
                }
            }
        }

        item {
            Academy3DCard(accentColor = AcademyColors.NeonBlue) {
                Text(
                    text = "${lesson.languageId.uppercase()} · ${lesson.level.title} · ${lesson.durationMinutes} MIN",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 11.sp,
                    color = AcademyColors.NeonBlue
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = lesson.title,
                    fontFamily = SpaceGroteskFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    color = AcademyColors.TextPrimary
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = lesson.conceptExplanation,
                    fontFamily = InterFontFamily,
                    fontSize = 13.sp,
                    lineHeight = 20.sp,
                    color = AcademyColors.TextSecondary
                )
                Spacer(Modifier.height(12.dp))
                Text(
                    text = "EXAMPLE & LINE-BY-LINE BREAKDOWN",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = AcademyColors.NeonPurple
                )
                Spacer(Modifier.height(6.dp))
                ReadOnlySyntaxCodeBox(code = lesson.codeExample)
                Spacer(Modifier.height(10.dp))
                lesson.lineByLineNotes.forEach { note ->
                    Text(
                        text = "• $note",
                        fontFamily = InterFontFamily,
                        fontSize = 12.sp,
                        color = AcademyColors.TextPrimary,
                        modifier = Modifier.padding(vertical = 2.dp)
                    )
                }
            }
        }

        // Interactive Exercise Editor
        item {
            Academy3DCard(accentColor = AcademyColors.NeonPurple) {
                Text(
                    text = "INTERACTIVE CODING EXERCISE",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = AcademyColors.NeonBlue
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = lesson.exercisePrompt,
                    fontFamily = InterFontFamily,
                    fontSize = 13.sp,
                    color = AcademyColors.TextPrimary
                )
                Spacer(Modifier.height(10.dp))
                AcademyCodeEditor(
                    code = state.lessonCodeDraft,
                    onCodeChange = viewModel::updateLessonCodeDraft,
                    label = "${lesson.languageId.uppercase()} EXERCISE SANDBOX",
                    testTag = "lesson_exercise_editor",
                    minLines = 6
                )
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = viewModel::runLessonExercise,
                        colors = ButtonDefaults.buttonColors(containerColor = AcademyColors.Success),
                        modifier = Modifier.weight(1f).testTag("lesson_run_verify_button")
                    ) {
                        Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Run & Check", fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = viewModel::toggleLessonHint,
                        border = BorderStroke(1.dp, AcademyColors.Warning)
                    ) {
                        Icon(Icons.Default.Lightbulb, contentDescription = null, tint = AcademyColors.Warning, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Hint", color = AcademyColors.Warning)
                    }
                    OutlinedButton(
                        onClick = viewModel::revealLessonSolution,
                        border = BorderStroke(1.dp, AcademyColors.NeonBlue)
                    ) {
                        Text("Solution", color = AcademyColors.NeonBlue)
                    }
                }

                if (state.lessonHintVisible) {
                    Spacer(Modifier.height(10.dp))
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = AcademyColors.Warning.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, AcademyColors.Warning.copy(alpha = 0.5f))
                    ) {
                        Text(
                            text = "Hint: ${lesson.hint}",
                            fontFamily = InterFontFamily,
                            fontSize = 12.sp,
                            color = AcademyColors.Warning,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }

                state.lessonRunResult?.let { res ->
                    Spacer(Modifier.height(10.dp))
                    val borderClr = if (res.success) AcademyColors.Success else AcademyColors.Error
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = borderClr.copy(alpha = 0.13f),
                        border = BorderStroke(1.dp, borderClr)
                    ) {
                        Column(modifier = Modifier.fillMaxWidth().padding(10.dp)) {
                            Text(
                                text = if (res.success) "PASSED · +40 XP (${res.executionTimeMs}ms)" else "NEEDS FIX",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                color = borderClr
                            )
                            if (res.stdout.isNotBlank()) {
                                Spacer(Modifier.height(4.dp))
                                Text(res.stdout, fontFamily = JetBrainsMonoFontFamily, fontSize = 12.sp, color = AcademyColors.TextPrimary)
                            }
                            if (res.stderr.isNotBlank()) {
                                Spacer(Modifier.height(4.dp))
                                Text(res.stderr, fontFamily = JetBrainsMonoFontFamily, fontSize = 12.sp, color = AcademyColors.Error)
                            }
                        }
                    }
                }
            }
        }
    }
}
