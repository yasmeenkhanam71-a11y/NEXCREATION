package com.example.ui.screens.profile

import android.widget.Toast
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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.academy.AcademyGrade
import com.example.academy.AcademyTier
import com.example.academy.ChapterMasteryStatus
import com.example.academy.NexoraAcademyBridge
import com.example.academy.NexoraAcademyCurriculum
import com.example.academy.NexoraAcademyProgressStore
import com.example.academy.ScienceMathSubject
import com.example.ui.screens.platform.AnimatedMasteryCircularRing
import com.example.ui.screens.platform.AnimatedStreakCounterStrip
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
import com.example.ui.theme.NexarvisWarning
import com.example.ui.theme.NexarvisWhiteText
import kotlinx.coroutines.launch

@Composable
fun ProfileLearningDashboardSection(
    studentName: String,
    onNavigateToAcademy: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val store = remember(context) {
        NexoraAcademyProgressStore(NexoraAcademyProgressStore.defaultFile(context))
    }
    var progress by remember { mutableStateOf(store.load()) }

    var selectedTier by remember { mutableStateOf(AcademyTier.HIGH_SCHOOL) }
    var leaderboardGrade by remember(progress.activeGradeName) { mutableStateOf(progress.activeGrade) }
    var leaderboardAllTime by remember { mutableStateOf(false) }
    var showResetConfirm by remember { mutableStateOf(false) }

    val masteredCount = NexoraAcademyProgressStore.countMasteredChapters(progress)
    val totalChapters = NexoraAcademyCurriculum.CHAPTERS.size
    val overallAccuracy = NexoraAcademyProgressStore.computeOverallAccuracyPct(progress)
    val focusAreas = remember(progress) { NexoraAcademyProgressStore.computeFocusAreasToRevise(progress) }
    val leaderboard = remember(progress, leaderboardGrade, leaderboardAllTime, studentName) {
        NexoraAcademyProgressStore.buildLeaderboard(
            state = progress,
            grade = leaderboardGrade,
            allTime = leaderboardAllTime,
            currentUserName = studentName
        )
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("profile_learning_dashboard_section"),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 1. Header + Local Persistence Badge
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = NexarvisSurface),
            border = BorderStroke(
                1.dp,
                Brush.linearGradient(listOf(NexarvisPrimaryBlue.copy(alpha = 0.55f), NexarvisCyan.copy(alpha = 0.5f), NexarvisViolet.copy(alpha = 0.45f)))
            )
        ) {
            Column(modifier = Modifier.padding(15.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "NEXORA LEARNING DASHBOARD",
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = NexarvisCyan,
                            letterSpacing = 0.7.sp
                        )
                        Text(
                            text = "Class 6 – PU 2 Progress & Leaderboard",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = NexarvisWhiteText
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = NexarvisSuccess.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, NexarvisSuccess.copy(alpha = 0.45f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.Lock, contentDescription = null, tint = NexarvisSuccess, modifier = Modifier.size(11.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("100% Local • Saved on Device", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = NexarvisSuccess)
                        }
                    }
                }

                // Active Class Selector
                Text("ACTIVE CLASS / LEVEL", fontSize = 9.5.sp, fontWeight = FontWeight.Bold, color = NexarvisMutedText)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    AcademyGrade.entries.forEach { grade ->
                        FilterChip(
                            selected = progress.activeGrade == grade,
                            onClick = { progress = store.updateActiveGrade(progress, grade) },
                            label = { Text(grade.shortLabel, fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = NexarvisPrimaryBlue,
                                selectedLabelColor = Color.White,
                                containerColor = NexarvisSurfaceElevated,
                                labelColor = NexarvisSecondaryText
                            )
                        )
                    }
                }

                // Smooth Animated Circular Mastery Rings + Animated Streak Counter Strip
                val masteryFraction = if (totalChapters <= 0) 0f else masteredCount.toFloat() / totalChapters.toFloat()
                val accuracyFraction = (overallAccuracy / 100f).coerceIn(0f, 1f)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        AnimatedMasteryCircularRing(
                            progress = masteryFraction,
                            size = 76.dp,
                            strokeWidth = 6.5.dp,
                            startColor = NexarvisSuccess,
                            endColor = NexarvisCyan,
                            subLabel = "$masteredCount/$totalChapters"
                        )
                        Text("Mastered", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = NexarvisWhiteText)
                    }
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        AnimatedMasteryCircularRing(
                            progress = accuracyFraction,
                            size = 76.dp,
                            strokeWidth = 6.5.dp,
                            startColor = NexarvisCyan,
                            endColor = NexarvisPrimaryBlue,
                            subLabel = "Accuracy"
                        )
                        Text("Quiz Score", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = NexarvisWhiteText)
                    }
                }

                AnimatedStreakCounterStrip(
                    dailyStreakDays = progress.dailyStreakDays,
                    bestDailyStreakDays = progress.bestDailyStreakDays,
                    quizAnswerStreak = progress.currentQuizAnswerStreak,
                    bestQuizAnswerStreak = progress.bestQuizAnswerStreak,
                    totalQuizzesCompleted = progress.totalQuizzesCompleted
                )

                // Export Study Report & Reset Progress Buttons
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = {
                            scope.launch {
                                val reportText = NexoraAcademyProgressStore.formatStudyReportText(progress, studentName)
                                val res = NexoraAcademyProgressStore.exportTextLinesAsPdfLocally(
                                    context = context,
                                    title = "NEXORA Learning Progress Report",
                                    subtitle = "$studentName • ${progress.activeGrade.label} • 100% Local Report",
                                    lines = reportText.lines(),
                                    filePrefix = "Nexora_Study_Report"
                                )
                                res.onSuccess {
                                    Toast.makeText(context, "Study report saved to ${it.displayPath}", Toast.LENGTH_LONG).show()
                                }.onFailure {
                                    Toast.makeText(context, "Export failed: ${it.message}", Toast.LENGTH_SHORT).show()
                                }
                            }
                        },
                        modifier = Modifier
                            .weight(1.3f)
                            .height(42.dp)
                            .testTag("profile_export_study_report_button"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = NexarvisPrimaryBlue)
                    ) {
                        Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Export Study Report", fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                    }

                    OutlinedButton(
                        onClick = { showResetConfirm = true },
                        modifier = Modifier
                            .weight(0.9f)
                            .height(42.dp)
                            .testTag("profile_reset_progress_button"),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, NexarvisError.copy(alpha = 0.55f))
                    ) {
                        Icon(Icons.Rounded.RestartAlt, contentDescription = null, tint = NexarvisError, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Reset", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = NexarvisError)
                    }
                }
            }
        }

        // 2. Focus Areas to Revise Card (<70% Quiz or Weekly Test Score)
        if (focusAreas.isNotEmpty()) {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = NexarvisWarning.copy(alpha = 0.1f)),
                border = BorderStroke(1.dp, NexarvisWarning.copy(alpha = 0.5f))
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Rounded.WarningAmber, contentDescription = null, tint = NexarvisWarning, modifier = Modifier.size(18.dp))
                        Text("FOCUS AREAS TO REVISE (<70%)", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = NexarvisWarning)
                    }
                    focusAreas.take(4).forEach { (ch, sc) ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(NexarvisSurface)
                                .clickable {
                                    NexoraAcademyBridge.pendingChapterCode = ch.code
                                    onNavigateToAcademy()
                                }
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("${ch.code} • ${ch.title}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = NexarvisWhiteText, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text("Score: $sc% • Tap to revise in Academy", fontSize = 10.sp, color = NexarvisWarning)
                            }
                            Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = "Open in Academy", tint = NexarvisCyan, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
        }

        // 3. Class 6 to PU 2 Chapter Progress Tracker + Subject Bars
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = NexarvisSurface),
            border = BorderStroke(1.dp, NexarvisBorder)
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("CHAPTER PROGRESS TRACKER", fontSize = 10.5.sp, fontWeight = FontWeight.Bold, color = NexarvisCyan, letterSpacing = 0.7.sp)

                // Tier Filter Pills
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    AcademyTier.entries.forEach { tier ->
                        FilterChip(
                            selected = selectedTier == tier,
                            onClick = { selectedTier = tier },
                            label = { Text(tier.shortLabel, fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = NexarvisCyan,
                                selectedLabelColor = NexarvisBg,
                                containerColor = NexarvisSurfaceElevated,
                                labelColor = NexarvisSecondaryText
                            )
                        )
                    }
                }

                // Animated Circular Subject Mastery Rings
                val subjects = listOf(
                    ScienceMathSubject.MATHEMATICS to (NexarvisPrimaryBlue to NexarvisCyan),
                    ScienceMathSubject.PHYSICS to (NexarvisCyan to NexarvisViolet),
                    ScienceMathSubject.CHEMISTRY to (NexarvisViolet to NexarvisPrimaryBlue),
                    ScienceMathSubject.BIOLOGY to (NexarvisSuccess to NexarvisCyan)
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    subjects.forEach { (subj, colors) ->
                        val (done, total) = NexoraAcademyProgressStore.computeSubjectProgress(progress, subj, selectedTier)
                        if (total > 0) {
                            val frac = (done.toFloat() / total.toFloat()).coerceIn(0f, 1f)
                            Column(
                                modifier = Modifier.weight(1f),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                AnimatedMasteryCircularRing(
                                    progress = frac,
                                    size = 56.dp,
                                    strokeWidth = 5.dp,
                                    startColor = colors.first,
                                    endColor = colors.second,
                                    centerLabel = "$done/$total",
                                    valueFontSize = 11.sp,
                                    showGlowTip = false
                                )
                                Text(
                                    text = subj.label.take(7),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = NexarvisSecondaryText,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }

                // Coded Chapter Interactive Checklist
                val tierChapters = remember(selectedTier) {
                    NexoraAcademyCurriculum.CHAPTERS.filter { it.tier == selectedTier }
                }
                tierChapters.forEach { ch ->
                    val status = progress.chapterRecords[ch.code]?.status ?: ChapterMasteryStatus.NOT_STARTED
                    val badgeColor = when (status) {
                        ChapterMasteryStatus.MASTERED -> NexarvisSuccess
                        ChapterMasteryStatus.IN_PROGRESS -> NexarvisCyan
                        ChapterMasteryStatus.NOT_STARTED -> NexarvisMutedText
                    }
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = NexarvisSurfaceElevated,
                        border = BorderStroke(1.dp, NexarvisBorder)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(ch.code, fontSize = 10.5.sp, fontWeight = FontWeight.Bold, color = NexarvisCyan, fontFamily = JetBrainsMonoFontFamily)
                                    Text(ch.grade.shortLabel, fontSize = 9.5.sp, color = NexarvisMutedText)
                                }
                                Text(ch.title, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = NexarvisWhiteText, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                            // Cycle status pill
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(badgeColor.copy(alpha = 0.16f))
                                    .border(1.dp, badgeColor.copy(alpha = 0.45f), RoundedCornerShape(8.dp))
                                    .clickable {
                                        val nextStatus = when (status) {
                                            ChapterMasteryStatus.NOT_STARTED -> ChapterMasteryStatus.IN_PROGRESS
                                            ChapterMasteryStatus.IN_PROGRESS -> ChapterMasteryStatus.MASTERED
                                            ChapterMasteryStatus.MASTERED -> ChapterMasteryStatus.NOT_STARTED
                                        }
                                        progress = store.updateChapterStatus(progress, ch.code, nextStatus)
                                    }
                                    .padding(horizontal = 7.dp, vertical = 4.dp)
                                    .testTag("profile_chapter_status_${ch.code}")
                            ) {
                                Text(status.label, fontSize = 9.5.sp, fontWeight = FontWeight.Bold, color = badgeColor)
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                            // Open in Academy button
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(NexarvisPrimaryBlue.copy(alpha = 0.2f))
                                    .clickable {
                                        NexoraAcademyBridge.pendingChapterCode = ch.code
                                        onNavigateToAcademy()
                                    }
                                    .testTag("profile_open_academy_${ch.code}"),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = "Open in Academy", tint = NexarvisCyan, modifier = Modifier.size(15.dp))
                            }
                        }
                    }
                }
            }
        }

        // 4. Weekly Test Leaderboard & Personal Score History
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = NexarvisSurface),
            border = BorderStroke(1.dp, NexarvisViolet.copy(alpha = 0.45f))
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = NexarvisWarning, modifier = Modifier.size(18.dp))
                        Text("WEEKLY TEST LEADERBOARD", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = NexarvisWhiteText)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        listOf(false to "This Week", true to "All-Time").forEach { (isAll, label) ->
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (leaderboardAllTime == isAll) NexarvisViolet else NexarvisSurfaceElevated)
                                    .clickable { leaderboardAllTime = isAll }
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(label, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.White)
                            }
                        }
                    }
                }

                // Class filter for Leaderboard
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    AcademyGrade.entries.forEach { g ->
                        FilterChip(
                            selected = leaderboardGrade == g,
                            onClick = { leaderboardGrade = g },
                            label = { Text(g.shortLabel, fontSize = 10.5.sp) }
                        )
                    }
                }

                leaderboard.forEach { entry ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (entry.isCurrentUser) NexarvisPrimaryBlue.copy(alpha = 0.24f) else NexarvisSurfaceElevated,
                        border = BorderStroke(1.dp, if (entry.isCurrentUser) NexarvisCyan else NexarvisBorder)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "#${entry.rank}",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (entry.rank <= 3) NexarvisWarning else NexarvisSecondaryText,
                                fontFamily = JetBrainsMonoFontFamily,
                                modifier = Modifier.width(28.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (entry.isCurrentUser) "${entry.studentName} (You)" else entry.studentName,
                                    fontSize = 12.5.sp,
                                    fontWeight = if (entry.isCurrentUser) FontWeight.ExtraBold else FontWeight.SemiBold,
                                    color = if (entry.isCurrentUser) NexarvisCyan else NexarvisWhiteText
                                )
                                Text(entry.gradeLabel, fontSize = 10.sp, color = NexarvisMutedText)
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "${entry.score}/${entry.maxScore}",
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = NexarvisWhiteText,
                                    fontFamily = JetBrainsMonoFontFamily
                                )
                                Text(
                                    text = "${entry.accuracyPct}% acc",
                                    fontSize = 10.sp,
                                    color = if (entry.accuracyPct >= 75) NexarvisSuccess else NexarvisSecondaryText
                                )
                            }
                        }
                    }
                }

                // Personal Test History Log
                Spacer(modifier = Modifier.height(4.dp))
                Text("PERSONAL WEEKLY TEST HISTORY", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = NexarvisCyan)
                if (progress.weeklyTestHistory.isEmpty()) {
                    Text(
                        text = "No weekly tests completed yet. Take a 20-question Sunday Mock Test in Academy to log your score here!",
                        fontSize = 11.5.sp,
                        color = NexarvisSecondaryText
                    )
                } else {
                    progress.weeklyTestHistory.take(6).forEach { hist ->
                        val mins = hist.timeTakenSeconds / 60
                        val secs = hist.timeTakenSeconds % 60
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = NexarvisSurfaceElevated,
                            border = BorderStroke(1.dp, NexarvisBorder)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 10.dp, vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(hist.title, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = NexarvisWhiteText, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text("${hist.dateLabel} • ${hist.score}/${hist.total} (${hist.accuracyPct}%) • ${mins}m ${secs}s", fontSize = 10.5.sp, color = NexarvisSecondaryText)
                                }
                                TextButton(
                                    onClick = {
                                        NexoraAcademyBridge.pendingWeeklyTestGrade =
                                            runCatching { AcademyGrade.valueOf(hist.gradeName) }.getOrDefault(progress.activeGrade)
                                        onNavigateToAcademy()
                                    }
                                ) {
                                    Icon(Icons.Rounded.Replay, contentDescription = null, tint = NexarvisCyan, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(3.dp))
                                    Text("Retake", fontSize = 11.sp, color = NexarvisCyan, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            containerColor = NexarvisSurface,
            title = { Text("Reset Local Learning Progress?", color = NexarvisWhiteText, fontWeight = FontWeight.Bold) },
            text = { Text("This clears your local chapter mastery, daily streak, and weekly test history on this device.", color = NexarvisSecondaryText) },
            confirmButton = {
                TextButton(
                    onClick = {
                        progress = store.reset()
                        showResetConfirm = false
                        Toast.makeText(context, "Local progress reset", Toast.LENGTH_SHORT).show()
                    }
                ) {
                    Text("Reset", color = NexarvisError, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirm = false }) {
                    Text("Cancel", color = NexarvisCyan)
                }
            }
        )
    }
}

@Composable
private fun DashboardStatTile(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = NexarvisSurfaceElevated,
        border = BorderStroke(1.dp, NexarvisBorder)
    ) {
        Column(modifier = Modifier.padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(value, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, color = accent, fontFamily = JetBrainsMonoFontFamily)
            Spacer(modifier = Modifier.height(2.dp))
            Text(label, fontSize = 10.sp, color = NexarvisSecondaryText, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}
