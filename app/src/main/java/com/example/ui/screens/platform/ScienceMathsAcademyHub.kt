package com.example.ui.screens.platform

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.academy.AcademyChapter
import com.example.academy.AcademyGrade
import com.example.academy.ChapterMasteryStatus
import com.example.academy.NexoraAcademyBridge
import com.example.academy.NexoraAcademyCurriculum
import com.example.academy.NexoraAcademyProgressStore
import com.example.academy.ScienceMathSubject
import com.example.data.repository.AiRepository
import com.example.ui.theme.JetBrainsMonoFontFamily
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
import com.example.ui.theme.NexarvisWhiteText

@Composable
fun ScienceMathsAcademyHub(
    aiRepository: AiRepository?,
    onReviewMistakesInChat: (String) -> Unit,
    onOpenVoice: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val store = remember(context) {
        NexoraAcademyProgressStore(NexoraAcademyProgressStore.defaultFile(context))
    }
    var progress by remember { mutableStateOf(store.load()) }

    // Null = Show every standard from Class 6 to PU 2 (+ Foundation) divided into its own section
    var selectedStandard by remember { mutableStateOf<AcademyGrade?>(null) }
    var selectedSubject by remember { mutableStateOf(ScienceMathSubject.ALL) }
    var selectedTopic by remember { mutableStateOf("All Topics") }
    var activeChapter by remember { mutableStateOf<AcademyChapter?>(null) }
    var showLevelFinder by remember { mutableStateOf(false) }
    var showWeeklyTestArena by remember { mutableStateOf(false) }

    // Track expand/collapse per standard section (all expanded by default so every standard's lessons are visible)
    val expandedStandards = remember {
        mutableStateMapOf<AcademyGrade, Boolean>().apply {
            AcademyGrade.entries.forEach { put(it, true) }
        }
    }

    // Support direct deep-links from Profile Learning Dashboard ("Open in Academy" / "Retake / Review")
    LaunchedEffect(Unit) {
        NexoraAcademyBridge.pendingChapterCode?.let { code ->
            NexoraAcademyBridge.pendingChapterCode = null
            NexoraAcademyCurriculum.findChapterByCode(code)?.let {
                selectedStandard = it.grade
                activeChapter = it
            }
        }
        NexoraAcademyBridge.pendingWeeklyTestGrade?.let { grade ->
            NexoraAcademyBridge.pendingWeeklyTestGrade = null
            progress = store.updateActiveGrade(progress, grade)
            selectedStandard = grade
            showWeeklyTestArena = true
        }
    }

    val filteredChapters = remember(selectedStandard, selectedSubject, selectedTopic) {
        NexoraAcademyCurriculum.CHAPTERS.filter { ch ->
            val gradeMatch = selectedStandard == null || ch.grade == selectedStandard
            val subjMatch = selectedSubject == ScienceMathSubject.ALL || ch.subject == selectedSubject
            val topicMatch = selectedTopic == "All Topics" || ch.topicTag.equals(selectedTopic, ignoreCase = true)
            gradeMatch && subjMatch && topicMatch
        }
    }

    val visibleStandards = remember(selectedStandard) {
        if (selectedStandard != null) listOf(selectedStandard!!) else AcademyGrade.entries.toList()
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 10.dp)
            .testTag("science_maths_academy_hub"),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Hero Header with Offline-Ready Badge & 2-Minute Level Finder CTA
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = NexarvisSurface),
            border = BorderStroke(
                1.dp,
                Brush.linearGradient(listOf(NexarvisPrimaryBlue.copy(alpha = 0.6f), NexarvisCyan.copy(alpha = 0.55f), NexarvisViolet.copy(alpha = 0.55f)))
            )
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = NexarvisCyan.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, NexarvisCyan.copy(alpha = 0.45f))
                ) {
                    Text(
                        text = "Class 6 → PU 2 • ${NexoraAcademyCurriculum.CHAPTERS.size} Structured Lessons • Offline-Ready",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = NexarvisCyan,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }

                Text(
                    text = "Class 6 to PU 2 Science & Maths Hub",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = NexarvisWhiteText
                )
                Text(
                    text = "Every standard from 6th to 2nd PUC divided into its own dedicated lesson path with notes, formulas, worked examples, YouTube lectures & diagnostic quizzes.",
                    fontSize = 12.sp,
                    color = NexarvisSecondaryText,
                    lineHeight = 17.sp
                )

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = { showLevelFinder = true },
                        modifier = Modifier
                            .weight(1f)
                            .height(46.dp)
                            .testTag("academy_level_finder_button"),
                        shape = RoundedCornerShape(13.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = NexarvisPrimaryBlue)
                    ) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("2-Min Level Finder", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }

                    Button(
                        onClick = { showWeeklyTestArena = true },
                        modifier = Modifier
                            .weight(1f)
                            .height(46.dp)
                            .testTag("academy_weekly_test_button"),
                        shape = RoundedCornerShape(13.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = NexarvisViolet)
                    ) {
                        Icon(Icons.Rounded.Timer, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Weekly Tests", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // 1b. Animated Quiz Mastery Circular Rings & Streak Counter Dashboard
        AcademyMasteryDashboardCard(
            progress = progress,
            focusStandard = selectedStandard ?: progress.activeGrade
        )

        // 2. Weekly Test Arena Promo Strip
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = NexarvisSurfaceElevated,
            border = BorderStroke(1.dp, NexarvisViolet.copy(alpha = 0.5f)),
            modifier = Modifier
                .fillMaxWidth()
                .clickable { showWeeklyTestArena = true }
                .testTag("academy_weekly_arena_banner")
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(Brush.linearGradient(listOf(NexarvisViolet, NexarvisCyan))),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Sunday / Weekly Test Arena • ${progress.activeGrade.label}",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = NexarvisWhiteText
                    )
                    Text(
                        text = "Timed 20-question mock exam • Instant topic accuracy & AI mistake review",
                        fontSize = 11.sp,
                        color = NexarvisSecondaryText
                    )
                }
            }
        }

        // 3. Dedicated Standard Selector (Class 6 -> Class 7 -> Class 8 -> Class 9 -> Class 10 -> PU 1 -> PU 2 -> Foundation)
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "SELECT STANDARD (CLASS 6 TO PU 2)",
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = NexarvisCyan,
                letterSpacing = 0.7.sp
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = selectedStandard == null,
                    onClick = { selectedStandard = null },
                    label = {
                        Text(
                            text = "All (6–PU 2)",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold
                        )
                    },
                    modifier = Modifier.testTag("academy_standard_all"),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = NexarvisCyan,
                        selectedLabelColor = NexarvisBg,
                        containerColor = NexarvisSurface,
                        labelColor = NexarvisSecondaryText
                    )
                )

                AcademyGrade.entries.forEach { grade ->
                    val count = NexoraAcademyCurriculum.chaptersForGrade(grade).size
                    val isSelected = selectedStandard == grade
                    FilterChip(
                        selected = isSelected,
                        onClick = {
                            selectedStandard = grade
                            expandedStandards[grade] = true
                            progress = store.updateActiveGrade(progress, grade)
                        },
                        label = {
                            Text(
                                text = "${grade.shortLabel} ($count)",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                        },
                        modifier = Modifier.testTag("academy_standard_${grade.name.lowercase()}"),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = NexarvisPrimaryBlue,
                            selectedLabelColor = Color.White,
                            containerColor = NexarvisSurface,
                            labelColor = NexarvisSecondaryText
                        )
                    )
                }
            }

            Text("FILTER BY SUBJECT", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = NexarvisCyan, letterSpacing = 0.7.sp)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ScienceMathSubject.entries.forEach { subj ->
                    FilterChip(
                        selected = selectedSubject == subj,
                        onClick = { selectedSubject = subj },
                        label = { Text(subj.label, fontSize = 11.5.sp, fontWeight = FontWeight.Bold) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = NexarvisPrimaryBlue,
                            selectedLabelColor = Color.White,
                            containerColor = NexarvisSurface,
                            labelColor = NexarvisSecondaryText
                        )
                    )
                }
            }

            Text("TOPIC LADDER (FOLLOW ACROSS STANDARDS)", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = NexarvisViolet, letterSpacing = 0.7.sp)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                NexoraAcademyCurriculum.TOPIC_LADDERS.forEach { topic ->
                    FilterChip(
                        selected = selectedTopic == topic,
                        onClick = { selectedTopic = topic },
                        label = { Text(topic, fontSize = 11.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = NexarvisCyan,
                            selectedLabelColor = NexarvisBg,
                            containerColor = NexarvisSurface,
                            labelColor = NexarvisSecondaryText
                        )
                    )
                }
            }
        }

        // 4. Every Individual Standard Section (6th Standard through 2nd PUC + Foundation) with its Numbered Lessons
        visibleStandards.forEach { grade ->
            val standardLessons = filteredChapters.filter { it.grade == grade }
            if (standardLessons.isNotEmpty()) {
                val masteredCount = standardLessons.count { ch ->
                    progress.chapterRecords[ch.code]?.status == ChapterMasteryStatus.MASTERED
                }
                val isExpanded = selectedStandard != null || (expandedStandards[grade] != false)
                val progressFraction = if (standardLessons.isEmpty()) 0f else masteredCount.toFloat() / standardLessons.size.toFloat()

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("academy_standard_section_${grade.name.lowercase()}"),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Standard Divider Header Card
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = NexarvisSurfaceElevated,
                        border = BorderStroke(
                            1.dp,
                            if (grade == AcademyGrade.FOUNDATION) NexarvisCyan.copy(alpha = 0.55f)
                            else NexarvisPrimaryBlue.copy(alpha = 0.5f)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                if (selectedStandard == null) {
                                    expandedStandards[grade] = !isExpanded
                                }
                            }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            AnimatedMasteryCircularRing(
                                progress = progressFraction,
                                size = 48.dp,
                                strokeWidth = 4.5.dp,
                                startColor = if (progressFraction >= 1f) NexarvisSuccess else if (grade == AcademyGrade.FOUNDATION) NexarvisCyan else NexarvisPrimaryBlue,
                                endColor = if (progressFraction >= 1f) NexarvisCyan else NexarvisViolet,
                                trackColor = NexarvisBg,
                                valueFontSize = 11.sp,
                                showGlowTip = false
                            )

                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(
                                                if (grade == AcademyGrade.FOUNDATION) NexarvisCyan.copy(alpha = 0.22f)
                                                else NexarvisPrimaryBlue.copy(alpha = 0.28f)
                                            )
                                            .padding(horizontal = 8.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = standardBadgeLabel(grade),
                                            fontSize = 9.5.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = NexarvisCyan,
                                            fontFamily = JetBrainsMonoFontFamily
                                        )
                                    }
                                    Text(
                                        text = grade.label,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = NexarvisWhiteText,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "${grade.tier.title} • $masteredCount/${standardLessons.size} mastered",
                                    fontSize = 11.sp,
                                    color = NexarvisSecondaryText,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(NexarvisSurface)
                                        .border(1.dp, NexarvisBorder, RoundedCornerShape(8.dp))
                                        .padding(horizontal = 8.dp, vertical = 3.dp)
                                ) {
                                    Text(
                                        text = "${standardLessons.size} lessons",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = NexarvisCyan
                                    )
                                }
                                if (selectedStandard == null) {
                                    Icon(
                                        imageVector = if (isExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                        contentDescription = if (isExpanded) "Collapse ${grade.label}" else "Expand ${grade.label}",
                                        tint = NexarvisSecondaryText,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }

                    AnimatedVisibility(visible = isExpanded) {
                        Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
                            standardLessons.forEachIndexed { index, chapter ->
                                val rec = progress.chapterRecords[chapter.code]
                                val status = rec?.status ?: ChapterMasteryStatus.NOT_STARTED
                                AcademyChapterCard(
                                    lessonNumber = index + 1,
                                    chapter = chapter,
                                    status = status,
                                    bestScorePct = rec?.bestQuizScorePct,
                                    onClick = { activeChapter = chapter }
                                )
                            }
                        }
                    }
                }
            }
        }

        if (filteredChapters.isEmpty()) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = NexarvisSurface,
                border = BorderStroke(1.dp, NexarvisBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "No lessons match the selected filters",
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = NexarvisWhiteText
                    )
                    Text(
                        text = "Tap 'All (6–PU 2)' or reset the subject/topic pills above to view all lessons.",
                        fontSize = 11.5.sp,
                        color = NexarvisSecondaryText
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))
    }

    activeChapter?.let { ch ->
        val rec = progress.chapterRecords[ch.code]
        ChapterStudyWorkspaceDialog(
            chapter = ch,
            currentStatus = rec?.status ?: ChapterMasteryStatus.NOT_STARTED,
            aiRepository = aiRepository,
            onUpdateStatus = { newStatus ->
                progress = store.updateChapterStatus(progress, ch.code, newStatus)
            },
            onQuizCompleted = { pct, maxStreak ->
                progress = store.recordChapterQuizAttempt(
                    current = progress,
                    chapterCode = ch.code,
                    scorePct = pct,
                    maxAnswerStreak = maxStreak
                )
            },
            onOpenVoice = onOpenVoice,
            onDismiss = { activeChapter = null }
        )
    }

    if (showLevelFinder) {
        LevelFinderModalDialog(
            onApplyRecommendation = { grade ->
                progress = store.updateActiveGrade(progress, grade)
                selectedStandard = grade
                expandedStandards[grade] = true
            },
            onDismiss = { showLevelFinder = false }
        )
    }

    if (showWeeklyTestArena) {
        WeeklyTestArenaDialog(
            initialGrade = selectedStandard ?: progress.activeGrade,
            onSaveHistory = { item ->
                progress = store.recordWeeklyTestResult(progress, item)
            },
            onReviewMistakesInChat = onReviewMistakesInChat,
            onDismiss = { showWeeklyTestArena = false }
        )
    }
}

private fun standardBadgeLabel(grade: AcademyGrade): String = when (grade) {
    AcademyGrade.CLASS_6 -> "6TH STD"
    AcademyGrade.CLASS_7 -> "7TH STD"
    AcademyGrade.CLASS_8 -> "8TH STD"
    AcademyGrade.CLASS_9 -> "9TH STD"
    AcademyGrade.CLASS_10 -> "10TH / SSLC"
    AcademyGrade.PU_1 -> "1ST PUC"
    AcademyGrade.PU_2 -> "2ND PUC"
    AcademyGrade.FOUNDATION -> "JEE / NEET"
}

@Composable
private fun AcademyChapterCard(
    lessonNumber: Int,
    chapter: AcademyChapter,
    status: ChapterMasteryStatus,
    bestScorePct: Int?,
    onClick: () -> Unit
) {
    val statusColor = when (status) {
        ChapterMasteryStatus.MASTERED -> NexarvisSuccess
        ChapterMasteryStatus.IN_PROGRESS -> NexarvisCyan
        ChapterMasteryStatus.NOT_STARTED -> NexarvisMutedText
    }
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("academy_chapter_${chapter.code}"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = NexarvisSurface),
        border = BorderStroke(
            1.dp,
            if (status == ChapterMasteryStatus.MASTERED) NexarvisSuccess.copy(alpha = 0.45f) else NexarvisBorder
        )
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(NexarvisViolet.copy(alpha = 0.22f))
                            .border(1.dp, NexarvisViolet.copy(alpha = 0.55f), RoundedCornerShape(6.dp))
                            .padding(horizontal = 7.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "Lesson $lessonNumber",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = NexarvisWhiteText
                        )
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(NexarvisPrimaryBlue.copy(alpha = 0.22f))
                            .border(1.dp, NexarvisPrimaryBlue.copy(alpha = 0.55f), RoundedCornerShape(6.dp))
                            .padding(horizontal = 7.dp, vertical = 2.dp)
                    ) {
                        Text(chapter.code, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = NexarvisCyan, fontFamily = JetBrainsMonoFontFamily)
                    }
                    Text(
                        text = chapter.subject.label,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = NexarvisSecondaryText
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    if (status == ChapterMasteryStatus.MASTERED) {
                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = NexarvisSuccess, modifier = Modifier.size(14.dp))
                    }
                    Text(
                        text = bestScorePct?.let { "${status.label} • $it%" } ?: status.label,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = statusColor
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = chapter.title,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = NexarvisWhiteText
                    )
                    Text(
                        text = chapter.summary,
                        fontSize = 11.5.sp,
                        color = NexarvisSecondaryText,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                CompactLessonMasteryRing(
                    status = status,
                    bestScorePct = bestScorePct
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                        Icon(Icons.Rounded.MenuBook, contentDescription = null, tint = NexarvisCyan, modifier = Modifier.size(13.dp))
                        Text("${chapter.formulaSheet.size} formulas", fontSize = 10.sp, color = NexarvisMutedText)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                        Icon(Icons.Rounded.PlayCircle, contentDescription = null, tint = NexarvisError, modifier = Modifier.size(13.dp))
                        Text("YouTube", fontSize = 10.sp, color = NexarvisMutedText)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                        Icon(Icons.Rounded.Quiz, contentDescription = null, tint = NexarvisViolet, modifier = Modifier.size(13.dp))
                        Text("${chapter.diagnosticQuiz.size} Qs", fontSize = 10.sp, color = NexarvisMutedText)
                    }
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(NexarvisSurfaceElevated)
                        .padding(horizontal = 7.dp, vertical = 2.dp)
                ) {
                    Text(chapter.topicTag, fontSize = 9.5.sp, fontWeight = FontWeight.Bold, color = NexarvisViolet)
                }
            }
        }
    }
}
