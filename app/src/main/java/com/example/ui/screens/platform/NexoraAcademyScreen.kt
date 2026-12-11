package com.example.ui.screens.platform

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.outlined.LibraryBooks
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material.icons.outlined.CloudDone
import androidx.compose.material.icons.outlined.CloudDownload
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Print
import androidx.compose.material.icons.outlined.Quiz
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Style
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.entity.AcademyProgressEntity
import com.example.ui.components.VoiceQuizCommand
import com.example.ui.components.VoiceQuizCommandParser
import com.example.ui.components.VoiceQuizControlBar
import com.example.ui.components.VoiceQuizFeedback
import com.example.ui.components.VoiceQuizQuestionSnapshot
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.SpaceGroteskFontFamily
import com.example.ui.theme.SwissBackground
import com.example.ui.theme.SwissBorder
import com.example.ui.theme.SwissCoral
import com.example.ui.theme.SwissCoralWash
import com.example.ui.theme.SwissEmerald
import com.example.ui.theme.SwissEmeraldWash
import com.example.ui.theme.SwissPrimaryBlue
import com.example.ui.theme.SwissSurface
import com.example.ui.theme.SwissSurfaceSubtle
import com.example.ui.theme.SwissTextMuted
import com.example.ui.theme.SwissTextPrimary
import com.example.ui.theme.SwissTextSecondary
import androidx.compose.ui.graphics.Brush
import com.example.data.repository.AiRepository
import com.example.ui.components.NexoraProUpgradeGate
import com.example.ui.screens.codeacademy.CodeAcademyScreen
import com.example.ui.theme.NexarvisBg
import com.example.ui.theme.NexarvisBorder
import com.example.ui.theme.NexarvisCyan
import com.example.ui.theme.NexarvisPrimaryBlue
import com.example.ui.theme.NexarvisSecondaryText
import com.example.ui.theme.NexarvisSurface
import com.example.ui.theme.NexarvisViolet
import com.example.ui.theme.NexarvisWhiteText
import com.example.ui.viewmodel.CodeAcademyViewModel
import com.example.ui.viewmodel.NexoraPlatformViewModel
import kotlinx.coroutines.delay
import java.util.Locale

private fun openExternalAcademicUrl(context: Context, url: String) {
    runCatching {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }.onFailure {
        Toast.makeText(context, "Unable to open link: $url", Toast.LENGTH_SHORT).show()
    }
}

@Composable
fun NexoraAcademyScreen(
    platformViewModel: NexoraPlatformViewModel,
    onNavigate: (String) -> Unit,
    onBack: () -> Unit,
    userName: String? = null,
    userEmail: String? = null,
    onStudyInFlashcards: (String) -> Unit,
    codeAcademyViewModel: CodeAcademyViewModel? = null,
    aiRepository: AiRepository? = null,
    isProUnlocked: Boolean = false,
    onReviewMistakesInChat: (String) -> Unit = onStudyInFlashcards
) {
    val context = LocalContext.current
    val progressList by platformViewModel.academyProgress.collectAsStateWithLifecycle()
    val progressMap = remember(progressList) { progressList.associateBy { it.itemKey } }

    var academyHubMode by rememberSaveable { mutableIntStateOf(0) } // 0 = Science & Maths (Class 6–PU 2), 1 = Code Academy, 2 = Open Textbooks
    var selectedTab by rememberSaveable { mutableIntStateOf(0) } // 0 = Library, 1 = Assessments, 2 = Sources
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var selectedSubject by remember { mutableStateOf<AcademySubject?>(null) }
    var selectedDifficulty by remember { mutableStateOf<AcademyDifficulty?>(null) }
    var statusFilter by rememberSaveable { mutableStateOf("All") } // All, Offline, Completed

    var activeBook by remember { mutableStateOf<AcademyBook?>(null) }
    var activeChapterIdx by remember(activeBook?.key) { mutableIntStateOf(0) }
    var readerFontSize by remember { mutableIntStateOf(15) }

    var activePaper by remember { mutableStateOf<AssessmentPaper?>(null) }
    var isTimedExamMode by remember(activePaper?.key) { mutableStateOf(true) }
    val selectedAnswers = remember(activePaper?.key) { mutableStateMapOf<Int, Int>() }
    val numericAnswers = remember(activePaper?.key) { mutableStateMapOf<Int, String>() }
    var revealPracticeHints by remember(activePaper?.key) { mutableStateOf(false) }
    var paperSubmitted by remember(activePaper?.key) { mutableStateOf(false) }
    var secondsLeft by remember(activePaper?.key) { mutableIntStateOf(600) }

    var pendingPdfTitle by remember { mutableStateOf("NEXORA Academy") }
    var pendingPdfSubtitle by remember { mutableStateOf("NEXORA Academy · Open Educational Resource") }
    var pendingPdfLines by remember { mutableStateOf<List<String>>(emptyList()) }

    val exportPdfLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/pdf")
    ) { uri ->
        if (uri != null) {
            writeLocalPdfDocument(
                context = context,
                targetUri = uri,
                title = pendingPdfTitle,
                subtitle = pendingPdfSubtitle,
                bodyLines = pendingPdfLines
            ).onSuccess {
                Toast.makeText(context, "Printable PDF exported.", Toast.LENGTH_SHORT).show()
            }.onFailure {
                Toast.makeText(context, "Export failed: ${it.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    LaunchedEffect(activePaper?.key, isTimedExamMode, paperSubmitted) {
        val paper = activePaper
        if (paper != null && isTimedExamMode && !paperSubmitted) {
            secondsLeft = paper.durationMinutes * 60
            while (secondsLeft > 0 && !paperSubmitted) {
                delay(1000)
                secondsLeft -= 1
            }
            if (secondsLeft == 0 && !paperSubmitted) {
                paperSubmitted = true
                val correct = paper.questions.indices.count { i ->
                    NexoraAcademyCatalog.isQuestionCorrect(paper.questions[i], selectedAnswers[i], numericAnswers[i])
                }
                val pct = ((correct * 100f) / paper.questions.size.coerceAtLeast(1)).toInt()
                platformViewModel.recordAcademyPaperScore(paper.key, paper.title, paper.subject.displayName, pct)
            }
        }
    }

    BackHandler(enabled = activeBook != null || activePaper != null) {
        activeBook = null
        activePaper = null
    }

    NexoraDivisionScaffold(
        title = "NEXORA Academy",
        badgeLabel = when (academyHubMode) {
            0 -> "Class 6 – PU 2 • Science & Maths Hub"
            1 -> "Code Academy • 20 Languages & Python IDE"
            else -> "${NexoraAcademyCatalog.books.size} Open Textbooks · ${NexoraAcademyCatalog.papers.size} Assessments"
        },
        currentRoute = "nexora_academy",
        onNavigate = onNavigate,
        onBack = {
            if (activeBook != null || activePaper != null) {
                activeBook = null
                activePaper = null
            } else {
                onBack()
            }
        },
        badgeColor = SwissTextSecondary,
        userName = userName,
        userEmail = userEmail,
        showBackOverride = activeBook != null || activePaper != null
    ) { contentPadding ->
        val book = activeBook
        val paper = activePaper

        when {
            book != null -> {
                AcademyBookReaderView(
                    book = book,
                    activeChapterIdx = activeChapterIdx,
                    readerFontSize = readerFontSize,
                    progress = progressMap[book.key],
                    contentPadding = contentPadding,
                    onSelectChapter = { idx ->
                        activeChapterIdx = idx
                        val pct = (((idx + 1).toFloat() / book.chapters.size.coerceAtLeast(1)) * 100).toInt()
                        platformViewModel.recordAcademyBookProgress(book.key, book.title, book.subject.displayName, pct)
                    },
                    onDecreaseFont = { readerFontSize = (readerFontSize - 1).coerceAtLeast(12) },
                    onIncreaseFont = { readerFontSize = (readerFontSize + 1).coerceAtMost(22) },
                    onToggleOffline = {
                        if (book.canRedistributeLocally) {
                            platformViewModel.toggleAcademyOffline(book.key, "BOOK", book.title, book.subject.displayName)
                        } else {
                            Toast.makeText(
                                context,
                                "This title links to the authorized publisher reader under its license.",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    },
                    onExportPdf = {
                        if (book.canRedistributeLocally) {
                            pendingPdfTitle = book.title
                            pendingPdfSubtitle = "${book.authors} · ${book.publisher} (${book.license})"
                            pendingPdfLines = listOf(
                                "Attribution: ${book.attribution}",
                                "Source: ${book.sourceUrl}",
                                ""
                            ) + book.chapters.flatMap { ch ->
                                listOf(
                                    "Chapter ${ch.number}: ${ch.title}",
                                    "Key Formula / Concept: ${ch.keyEquationOrConcept}",
                                    ch.summary,
                                    ""
                                )
                            }
                            exportPdfLauncher.launch("${book.key}.pdf")
                        } else {
                            openExternalAcademicUrl(context, book.sourceUrl)
                        }
                    },
                    onOpenSource = { openExternalAcademicUrl(context, book.sourceUrl) },
                    onGenerateFlashcards = { chapter ->
                        platformViewModel.recordAcademyBookProgress(book.key, book.title, book.subject.displayName, 100)
                        onStudyInFlashcards(
                            "Create active-recall flashcards for ${book.title} (${book.publisher}) — Chapter ${chapter.number}: ${chapter.title}. Key concept: ${chapter.keyEquationOrConcept}. Summary: ${chapter.summary}"
                        )
                    },
                    onTakeRelatedAssessment = {
                        NexoraAcademyCatalog.findPaper(book.relatedPaperKey)?.let { linkedPaper ->
                            activeBook = null
                            activePaper = linkedPaper
                        }
                    }
                )
            }

            paper != null -> {
                AcademyAssessmentRunnerView(
                    paper = paper,
                    isTimedExamMode = isTimedExamMode,
                    secondsLeft = secondsLeft,
                    paperSubmitted = paperSubmitted,
                    revealPracticeHints = revealPracticeHints,
                    selectedAnswers = selectedAnswers,
                    numericAnswers = numericAnswers,
                    contentPadding = contentPadding,
                    onSelectMode = { timed -> if (!paperSubmitted) isTimedExamMode = timed },
                    onToggleHints = { revealPracticeHints = it },
                    onSelectOption = { qIdx, optIdx -> if (!paperSubmitted) selectedAnswers[qIdx] = optIdx },
                    onUpdateNumeric = { qIdx, value -> if (!paperSubmitted) numericAnswers[qIdx] = value },
                    onSubmit = { scorePct ->
                        paperSubmitted = true
                        platformViewModel.recordAcademyPaperScore(
                            paper.key,
                            paper.title,
                            paper.subject.displayName,
                            scorePct
                        )
                    },
                    onPrintPdf = {
                        pendingPdfTitle = paper.title
                        pendingPdfSubtitle = "NEXORA Academy · ${paper.subject.displayName} (${paper.difficulty.displayName})"
                        pendingPdfLines = paper.questions.flatMapIndexed { idx, q ->
                            val opts = if (q.numericAnswer != null) {
                                listOf("  Answer: ________________ ${q.numericUnit}")
                            } else {
                                q.options.mapIndexed { oIdx, o -> "  (${('A' + oIdx)}) $o" }
                            }
                            listOf("Q${idx + 1}. ${q.prompt}") + opts + listOf("")
                        }
                        exportPdfLauncher.launch("${paper.key}.pdf")
                    }
                )
            }

            else -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(contentPadding)
                ) {
                    // Top Mode Switcher: Science & Maths (Class 6 – PU 2) vs Code Academy (+ Open Textbooks)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 6.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(NexarvisSurface)
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        val modes = listOf(
                            0 to "Science & Maths (6–PU 2)",
                            1 to "Code Academy",
                            2 to "OER Library"
                        )
                        modes.forEach { (idx, label) ->
                            val active = academyHubMode == idx
                            Box(
                                modifier = Modifier
                                    .weight(if (idx == 0) 1.45f else 1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(
                                        if (active) Brush.linearGradient(listOf(NexarvisPrimaryBlue, NexarvisViolet))
                                        else Brush.linearGradient(listOf(Color.Transparent, Color.Transparent))
                                    )
                                    .clickable {
                                        if (idx == 1 && codeAcademyViewModel == null) {
                                            onNavigate("code_academy")
                                        } else {
                                            academyHubMode = idx
                                        }
                                    }
                                    .padding(vertical = 9.dp, horizontal = 4.dp)
                                    .testTag("academy_mode_switch_$idx"),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = label,
                                    fontSize = 11.sp,
                                    fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                    color = if (active) Color.White else NexarvisSecondaryText,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    when (academyHubMode) {
                        0 -> {
                            ScienceMathsAcademyHub(
                                aiRepository = aiRepository,
                                onReviewMistakesInChat = onReviewMistakesInChat,
                                onOpenVoice = { onNavigate("voice_conversation") },
                                modifier = Modifier.weight(1f)
                            )
                        }

                        1 -> {
                            if (codeAcademyViewModel != null) {
                                Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                                    NexoraProUpgradeGate(
                                        moduleTitle = "Code Academy",
                                        moduleDescription = "Upgrade your NEXORA plan to access all 20 programming languages, live Python IDE, and Cybersecurity Labs — or log in with your Lifetime Secret VIP account.",
                                        isUnlocked = isProUnlocked,
                                        onUpgradeClick = { onNavigate("upgrade") },
                                        onBack = { academyHubMode = 0 }
                                    ) {
                                        CodeAcademyScreen(
                                            viewModel = codeAcademyViewModel,
                                            onBack = { academyHubMode = 0 }
                                        )
                                    }
                                }
                            }
                        }

                        else -> {
                            val filteredBooks = remember(searchQuery, selectedSubject, selectedDifficulty, statusFilter, progressMap) {
                                NexoraAcademyCatalog.filterBooks(
                                    query = searchQuery,
                                    subject = selectedSubject,
                                    difficulty = selectedDifficulty
                                ).filter { b ->
                                    val prog = progressMap[b.key]
                                    when (statusFilter) {
                                        "Offline" -> prog?.isSavedOffline == true
                                        "Completed" -> (prog?.progressPercent ?: 0) >= 100
                                        else -> true
                                    }
                                }
                            }

                            val indexedChaptersByBook = remember(searchQuery, selectedSubject, selectedDifficulty) {
                                if (searchQuery.isNotBlank() || selectedSubject != null) {
                                    NexoraAcademyCatalog.searchChapterIndex(
                                        query = searchQuery,
                                        subject = selectedSubject,
                                        difficulty = selectedDifficulty
                                    ).groupBy { it.book.key }
                                } else {
                                    emptyMap()
                                }
                            }

                            val filteredPapers = remember(selectedSubject, selectedDifficulty) {
                                NexoraAcademyCatalog.papers.filter { p ->
                                    val matchSubject = selectedSubject == null || p.subject == selectedSubject
                                    val matchDifficulty = selectedDifficulty == null || p.difficulty == selectedDifficulty
                                    matchSubject && matchDifficulty
                                }
                            }

                            val gradedPapers = progressList.filter { it.itemType == "PAPER" && it.lastScorePercent != null }
                            val avgMastery = if (gradedPapers.isNotEmpty()) {
                                gradedPapers.mapNotNull { it.lastScorePercent }.average().toInt()
                            } else {
                                0
                            }
                            val offlineBooksCount = progressList.count { it.itemType == "BOOK" && it.isSavedOffline }
                            val completedBooksCount = progressList.count { it.itemType == "BOOK" && it.progressPercent >= 100 }

                            LazyColumn(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth()
                                    .testTag("academy_main_list"),
                                verticalArrangement = Arrangement.spacedBy(24.dp),
                                contentPadding = PaddingValues(top = 6.dp, bottom = 28.dp)
                            ) {
                    // 1. Segmented Navigation (Library | Index | Assessments | Labs | Sources)
                    item(key = "academy_tabs") {
                        AcademySegmentedBar(
                            labels = listOf("Library", "Index", "Assessments", "Labs", "Sources"),
                            selectedIndex = selectedTab,
                            onSelect = { selectedTab = it }
                        )
                    }

                    // 2. Compact Single-Surface Progress Summary
                    item(key = "academy_overview") {
                        Surface(
                            color = SwissSurface,
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, SwissBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(IntrinsicSize.Min)
                            ) {
                                AcademyStatCell(
                                    label = "Completed",
                                    value = "$completedBooksCount/${NexoraAcademyCatalog.books.size}",
                                    modifier = Modifier.weight(1f)
                                )
                                VerticalDivider(thickness = 1.dp, color = SwissBorder, modifier = Modifier.fillMaxHeight())
                                AcademyStatCell(
                                    label = "Offline",
                                    value = "$offlineBooksCount",
                                    modifier = Modifier.weight(1f)
                                )
                                VerticalDivider(thickness = 1.dp, color = SwissBorder, modifier = Modifier.fillMaxHeight())
                                AcademyStatCell(
                                    label = "Avg score",
                                    value = if (gradedPapers.isEmpty()) "—" else "$avgMastery%",
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }

                    when (selectedTab) {
                        0 -> {
                            // Flagship 6 Starter Library (shown when not actively searching)
                            if (searchQuery.isBlank() && selectedSubject == null && selectedDifficulty == null && statusFilter == "All") {
                                item(key = "flagship_six") {
                                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                            Text(
                                                text = "Core foundation",
                                                fontFamily = SpaceGroteskFontFamily,
                                                fontSize = 16.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = SwissTextPrimary
                                            )
                                            Text(
                                                text = "Six flagship open textbooks across math, physics, chemistry, biology, and astronomy.",
                                                fontFamily = InterFontFamily,
                                                fontSize = 12.5.sp,
                                                color = SwissTextSecondary
                                            )
                                        }
                                        Surface(
                                            color = SwissSurface,
                                            shape = RoundedCornerShape(16.dp),
                                            border = BorderStroke(1.dp, SwissBorder),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .testTag("academy_flagship_section")
                                        ) {
                                            Column(modifier = Modifier.fillMaxWidth()) {
                                                NexoraAcademyCatalog.flagshipBooks.forEachIndexed { idx, bookItem ->
                                                    AcademyBookRow(
                                                        book = bookItem,
                                                        progress = progressMap[bookItem.key],
                                                        onClick = {
                                                            activeBook = bookItem
                                                            activeChapterIdx = 0
                                                            val initialPct = (100 / bookItem.chapters.size.coerceAtLeast(1)).coerceAtLeast(25)
                                                            if ((progressMap[bookItem.key]?.progressPercent ?: 0) == 0) {
                                                                platformViewModel.recordAcademyBookProgress(
                                                                    bookItem.key,
                                                                    bookItem.title,
                                                                    bookItem.subject.displayName,
                                                                    initialPct
                                                                )
                                                            }
                                                        }
                                                    )
                                                    if (idx < NexoraAcademyCatalog.flagshipBooks.lastIndex) {
                                                        HorizontalDivider(thickness = 1.dp, color = SwissBorder)
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            // Full Curated Library with Search, Subject, Difficulty & Status Filters
                            item(key = "curated_library") {
                                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "Academic catalog",
                                            fontFamily = SpaceGroteskFontFamily,
                                            fontSize = 16.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = SwissTextPrimary
                                        )
                                        Text(
                                            text = "${filteredBooks.size} titles",
                                            fontFamily = InterFontFamily,
                                            fontSize = 12.sp,
                                            color = SwissTextSecondary
                                        )
                                    }

                                    Surface(
                                        color = SwissSurface,
                                        shape = RoundedCornerShape(16.dp),
                                        border = BorderStroke(1.dp, SwissBorder),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(modifier = Modifier.fillMaxWidth()) {
                                            // Filters block (16.dp outer, 8.dp nested inner corners)
                                            Column(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(16.dp),
                                                verticalArrangement = Arrangement.spacedBy(10.dp)
                                            ) {
                                                OutlinedTextField(
                                                    value = searchQuery,
                                                    onValueChange = { searchQuery = it },
                                                    placeholder = {
                                                        Text(
                                                            text = "Search ${NexoraAcademyCatalog.books.size} books, chapters, formulas, or subjects",
                                                            fontFamily = InterFontFamily,
                                                            fontSize = 13.sp,
                                                            color = SwissTextMuted,
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis
                                                        )
                                                    },
                                                    leadingIcon = {
                                                        Icon(
                                                            imageVector = Icons.Outlined.Search,
                                                            contentDescription = "Search Textbooks",
                                                            tint = SwissTextSecondary,
                                                            modifier = Modifier.size(18.dp)
                                                        )
                                                    },
                                                    singleLine = true,
                                                    shape = RoundedCornerShape(8.dp),
                                                    colors = OutlinedTextFieldDefaults.colors(
                                                        focusedBorderColor = SwissPrimaryBlue,
                                                        unfocusedBorderColor = SwissBorder,
                                                        focusedContainerColor = SwissBackground,
                                                        unfocusedContainerColor = SwissBackground,
                                                        focusedTextColor = SwissTextPrimary,
                                                        unfocusedTextColor = SwissTextPrimary,
                                                        cursorColor = SwissPrimaryBlue
                                                    ),
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .testTag("academy_search_input")
                                                )

                                                Row(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .horizontalScroll(rememberScrollState()),
                                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                ) {
                                                    AcademyFilterChip(
                                                        label = "All subjects",
                                                        selected = selectedSubject == null,
                                                        onClick = { selectedSubject = null }
                                                    )
                                                    AcademySubject.entries.forEach { subj ->
                                                        AcademyFilterChip(
                                                            label = subj.shortLabel,
                                                            selected = selectedSubject == subj,
                                                            onClick = { selectedSubject = subj }
                                                        )
                                                    }
                                                }

                                                Row(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .horizontalScroll(rememberScrollState()),
                                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                ) {
                                                    AcademyFilterChip(
                                                        label = "All levels",
                                                        selected = selectedDifficulty == null,
                                                        onClick = { selectedDifficulty = null }
                                                    )
                                                    AcademyDifficulty.entries.forEach { diff ->
                                                        AcademyFilterChip(
                                                            label = diff.displayName,
                                                            selected = selectedDifficulty == diff,
                                                            onClick = { selectedDifficulty = diff }
                                                        )
                                                    }
                                                    listOf("Offline", "Completed").forEach { st ->
                                                        AcademyFilterChip(
                                                            label = st,
                                                            selected = statusFilter == st,
                                                            onClick = {
                                                                statusFilter = if (statusFilter == st) "All" else st
                                                            }
                                                        )
                                                    }
                                                }
                                            }

                                            HorizontalDivider(thickness = 1.dp, color = SwissBorder)

                                            if (filteredBooks.isEmpty()) {
                                                Column(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .padding(24.dp),
                                                    horizontalAlignment = Alignment.CenterHorizontally,
                                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.AutoMirrored.Outlined.LibraryBooks,
                                                        contentDescription = null,
                                                        tint = SwissTextMuted,
                                                        modifier = Modifier.size(20.dp)
                                                    )
                                                    Text(
                                                        text = "No matching textbooks",
                                                        fontFamily = InterFontFamily,
                                                        fontSize = 14.sp,
                                                        fontWeight = FontWeight.Medium,
                                                        color = SwissTextPrimary
                                                    )
                                                    Text(
                                                        text = "Clear one of the subject or level filters to view the catalog.",
                                                        fontFamily = InterFontFamily,
                                                        fontSize = 12.5.sp,
                                                        color = SwissTextSecondary
                                                    )
                                                }
                                            } else {
                                                filteredBooks.forEachIndexed { idx, bookItem ->
                                                    val relevantChapters = indexedChaptersByBook[bookItem.key].orEmpty()
                                                    AcademyBookRow(
                                                        book = bookItem,
                                                        progress = progressMap[bookItem.key],
                                                        relevantChapters = relevantChapters,
                                                        onOpenChapter = { chIdx ->
                                                            activeBook = bookItem
                                                            activeChapterIdx = chIdx
                                                            val pct = (((chIdx + 1).toFloat() / bookItem.chapters.size.coerceAtLeast(1)) * 100).toInt()
                                                            platformViewModel.recordAcademyBookProgress(
                                                                bookItem.key,
                                                                bookItem.title,
                                                                bookItem.subject.displayName,
                                                                pct
                                                            )
                                                        },
                                                        onClick = {
                                                            activeBook = bookItem
                                                            activeChapterIdx = 0
                                                            val initialPct = (100 / bookItem.chapters.size.coerceAtLeast(1)).coerceAtLeast(25)
                                                            if ((progressMap[bookItem.key]?.progressPercent ?: 0) == 0) {
                                                                platformViewModel.recordAcademyBookProgress(
                                                                    bookItem.key,
                                                                    bookItem.title,
                                                                    bookItem.subject.displayName,
                                                                    initialPct
                                                                )
                                                            }
                                                        }
                                                    )
                                                    if (idx < filteredBooks.lastIndex) {
                                                        HorizontalDivider(thickness = 1.dp, color = SwissBorder)
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        1 -> {
                            // Dedicated Searchable 54-Book & Chapter Index
                            item(key = "searchable_chapter_index") {
                                AcademySearchableIndexPanel(
                                    query = searchQuery,
                                    onQueryChange = { searchQuery = it },
                                    selectedSubject = selectedSubject,
                                    onSelectSubject = { selectedSubject = it },
                                    selectedDifficulty = selectedDifficulty,
                                    onSelectDifficulty = { selectedDifficulty = it },
                                    onOpenChapter = { bookItem, chIdx ->
                                        activeBook = bookItem
                                        activeChapterIdx = chIdx
                                        val pct = (((chIdx + 1).toFloat() / bookItem.chapters.size.coerceAtLeast(1)) * 100).toInt()
                                        platformViewModel.recordAcademyBookProgress(
                                            bookItem.key,
                                            bookItem.title,
                                            bookItem.subject.displayName,
                                            pct
                                        )
                                    }
                                )
                            }
                        }

                        2 -> {
                            item(key = "assessment_papers_section") {
                                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                    Text(
                                        text = "Assessment papers",
                                        fontFamily = SpaceGroteskFontFamily,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = SwissTextPrimary
                                    )
                                    Surface(
                                        color = SwissSurface,
                                        shape = RoundedCornerShape(16.dp),
                                        border = BorderStroke(1.dp, SwissBorder),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(modifier = Modifier.fillMaxWidth()) {
                                            filteredPapers.forEachIndexed { idx, p ->
                                                val lastScore = progressMap[p.key]?.lastScorePercent
                                                Row(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .clickable {
                                                            activePaper = p
                                                            selectedAnswers.clear()
                                                            numericAnswers.clear()
                                                            paperSubmitted = false
                                                        }
                                                        .padding(16.dp)
                                                        .testTag("academy_paper_${p.key}"),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Outlined.Quiz,
                                                        contentDescription = null,
                                                        tint = SwissPrimaryBlue,
                                                        modifier = Modifier.size(20.dp)
                                                    )
                                                    Column(
                                                        modifier = Modifier.weight(1f),
                                                        verticalArrangement = Arrangement.spacedBy(2.dp)
                                                    ) {
                                                        Text(
                                                            text = p.title,
                                                            fontFamily = InterFontFamily,
                                                            fontSize = 14.5.sp,
                                                            fontWeight = FontWeight.SemiBold,
                                                            color = SwissTextPrimary
                                                        )
                                                        Text(
                                                            text = "${p.subject.displayName} · ${p.difficulty.displayName} · ${p.questions.size} questions · ${p.durationMinutes} min",
                                                            fontFamily = InterFontFamily,
                                                            fontSize = 12.sp,
                                                            color = SwissTextSecondary
                                                        )
                                                    }
                                                    if (lastScore != null) {
                                                        Text(
                                                            text = "$lastScore%",
                                                            fontFamily = JetBrainsMonoFontFamily,
                                                            fontSize = 12.sp,
                                                            fontWeight = FontWeight.SemiBold,
                                                            color = SwissEmerald
                                                        )
                                                    }
                                                    Icon(
                                                        imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                                                        contentDescription = null,
                                                        tint = SwissTextMuted,
                                                        modifier = Modifier.size(18.dp)
                                                    )
                                                }
                                                if (idx < filteredPapers.lastIndex) {
                                                    HorizontalDivider(thickness = 1.dp, color = SwissBorder)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        3 -> {
                            item(key = "academy_interactive_labs") {
                                AcademyInteractiveLabsSection(
                                    progressList = progressList,
                                    totalBooksCount = NexoraAcademyCatalog.books.size,
                                    totalPapersCount = NexoraAcademyCatalog.papers.size
                                )
                            }
                        }

                        else -> {
                            // Academic Resource Libraries
                            item(key = "academic_sources") {
                                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text(
                                            text = "Open academic libraries",
                                            fontFamily = SpaceGroteskFontFamily,
                                            fontSize = 16.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = SwissTextPrimary
                                        )
                                        Text(
                                            text = "Peer-reviewed textbook repositories and university open courseware.",
                                            fontFamily = InterFontFamily,
                                            fontSize = 12.5.sp,
                                            color = SwissTextSecondary
                                        )
                                    }

                                    Surface(
                                        color = SwissSurface,
                                        shape = RoundedCornerShape(16.dp),
                                        border = BorderStroke(1.dp, SwissBorder),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("academy_libraries_section")
                                    ) {
                                        Column(modifier = Modifier.fillMaxWidth()) {
                                            NexoraAcademyCatalog.resourceLibraries.forEachIndexed { idx, lib ->
                                                Row(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .clickable { openExternalAcademicUrl(context, lib.url) }
                                                        .padding(16.dp)
                                                        .testTag("academy_library_${lib.id}"),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                                ) {
                                                    Column(
                                                        modifier = Modifier.weight(1f),
                                                        verticalArrangement = Arrangement.spacedBy(3.dp)
                                                    ) {
                                                        Text(
                                                            text = lib.name,
                                                            fontFamily = SpaceGroteskFontFamily,
                                                            fontSize = 15.sp,
                                                            fontWeight = FontWeight.SemiBold,
                                                            color = SwissTextPrimary
                                                        )
                                                        Text(
                                                            text = lib.summary,
                                                            fontFamily = InterFontFamily,
                                                            fontSize = 12.5.sp,
                                                            lineHeight = 18.sp,
                                                            color = SwissTextSecondary
                                                        )
                                                        Text(
                                                            text = lib.licenseNote,
                                                            fontFamily = JetBrainsMonoFontFamily,
                                                            fontSize = 11.sp,
                                                            color = SwissTextMuted
                                                        )
                                                    }
                                                    Icon(
                                                        imageVector = Icons.AutoMirrored.Outlined.OpenInNew,
                                                        contentDescription = "Open ${lib.name}",
                                                        tint = SwissTextSecondary,
                                                        modifier = Modifier.size(18.dp)
                                                    )
                                                }
                                                if (idx < NexoraAcademyCatalog.resourceLibraries.lastIndex) {
                                                    HorizontalDivider(thickness = 1.dp, color = SwissBorder)
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            // Library Organization & Expansion Targets + Licensing Policy
                            item(key = "library_roadmap") {
                                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text(
                                            text = "Library organization",
                                            fontFamily = SpaceGroteskFontFamily,
                                            fontSize = 16.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = SwissTextPrimary
                                        )
                                        Text(
                                            text = "Current curated catalog counts alongside suggested collection targets.",
                                            fontFamily = InterFontFamily,
                                            fontSize = 12.5.sp,
                                            color = SwissTextSecondary
                                        )
                                    }

                                    Surface(
                                        color = SwissSurface,
                                        shape = RoundedCornerShape(16.dp),
                                        border = BorderStroke(1.dp, SwissBorder),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(modifier = Modifier.fillMaxWidth()) {
                                            AcademySubject.entries.forEachIndexed { idx, subject ->
                                                val currentCount = NexoraAcademyCatalog.books.count { it.subject == subject }
                                                Row(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .clickable {
                                                            selectedSubject = subject
                                                            selectedTab = 0
                                                        }
                                                        .padding(horizontal = 16.dp, vertical = 12.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.SpaceBetween
                                                ) {
                                                    Column(
                                                        modifier = Modifier.weight(1f),
                                                        verticalArrangement = Arrangement.spacedBy(2.dp)
                                                    ) {
                                                        Text(
                                                            text = subject.displayName,
                                                            fontFamily = InterFontFamily,
                                                            fontSize = 14.sp,
                                                            fontWeight = FontWeight.Medium,
                                                            color = SwissTextPrimary
                                                        )
                                                        Text(
                                                            text = "Target: ${subject.targetCollectionNote}",
                                                            fontFamily = InterFontFamily,
                                                            fontSize = 12.sp,
                                                            color = SwissTextSecondary
                                                        )
                                                    }
                                                    Text(
                                                        text = "$currentCount active",
                                                        fontFamily = JetBrainsMonoFontFamily,
                                                        fontSize = 11.5.sp,
                                                        fontWeight = FontWeight.Medium,
                                                        color = SwissTextPrimary
                                                    )
                                                }
                                                if (idx < AcademySubject.entries.lastIndex) {
                                                    HorizontalDivider(thickness = 1.dp, color = SwissBorder)
                                                }
                                            }
                                            HorizontalDivider(thickness = 1.dp, color = SwissBorder)
                                            Text(
                                                text = "Licensing policy: NEXORA Academy stores offline chapter notes and PDF exports only where permitted by open license (e.g., CC BY 4.0 / CC BY-NC-SA 4.0). Restricted titles link directly to the authorized publisher or university course page.",
                                                fontFamily = InterFontFamily,
                                                fontSize = 12.sp,
                                                lineHeight = 18.sp,
                                                color = SwissTextSecondary,
                                                modifier = Modifier.padding(16.dp)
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
        }
    }
    }
}

@Composable
private fun AcademyBookRow(
    book: AcademyBook,
    progress: AcademyProgressEntity?,
    relevantChapters: List<AcademyChapterIndexEntry> = emptyList(),
    onOpenChapter: ((Int) -> Unit)? = null,
    onClick: () -> Unit
) {
    val pct = progress?.progressPercent ?: 0
    val isOffline = progress?.isSavedOffline == true

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp)
            .testTag("academy_book_${book.key}"),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Outlined.MenuBook,
                contentDescription = null,
                tint = SwissPrimaryBlue,
                modifier = Modifier
                    .padding(top = 2.dp)
                    .size(18.dp)
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = book.title,
                    fontFamily = SpaceGroteskFontFamily,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = SwissTextPrimary
                )
                Text(
                    text = "${book.authors} · ${book.publisher} (${book.publicationYear})",
                    fontFamily = InterFontFamily,
                    fontSize = 12.sp,
                    color = SwissTextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${book.subject.displayName} · ${book.difficulty.displayName} · ${book.chapters.size} chapters · ${book.license}",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 10.5.sp,
                    color = SwissTextMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                contentDescription = null,
                tint = SwissTextMuted,
                modifier = Modifier.size(18.dp)
            )
        }

        if (pct > 0 || isOffline || !book.canRedistributeLocally) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (pct > 0) {
                    LinearProgressIndicator(
                        progress = { pct / 100f },
                        color = SwissPrimaryBlue,
                        trackColor = SwissSurfaceSubtle,
                        modifier = Modifier
                            .weight(1f)
                            .height(4.dp)
                            .clip(RoundedCornerShape(2.dp))
                    )
                    Text(
                        text = "$pct%",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 10.5.sp,
                        color = SwissTextSecondary
                    )
                } else {
                    Spacer(modifier = Modifier.weight(1f))
                }
                if (isOffline) {
                    Text(
                        text = "Offline",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Medium,
                        color = SwissEmerald
                    )
                } else if (!book.canRedistributeLocally) {
                    Text(
                        text = "Publisher link",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 10.5.sp,
                        color = SwissTextMuted
                    )
                }
            }
        }

        if (relevantChapters.isNotEmpty() && onOpenChapter != null) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                relevantChapters.forEach { entry ->
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = SwissBackground,
                        border = BorderStroke(1.dp, SwissPrimaryBlue.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .clickable { onOpenChapter(entry.chapterIndex) }
                            .testTag("academy_book_chapter_chip_${book.key}_${entry.chapter.number}")
                    ) {
                        Text(
                            text = "Ch ${entry.chapter.number}: ${entry.chapter.title}",
                            fontFamily = InterFontFamily,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Medium,
                            color = SwissPrimaryBlue,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AcademyBookReaderView(
    book: AcademyBook,
    activeChapterIdx: Int,
    readerFontSize: Int,
    progress: AcademyProgressEntity?,
    contentPadding: PaddingValues,
    onSelectChapter: (Int) -> Unit,
    onDecreaseFont: () -> Unit,
    onIncreaseFont: () -> Unit,
    onToggleOffline: () -> Unit,
    onExportPdf: () -> Unit,
    onOpenSource: () -> Unit,
    onGenerateFlashcards: (AcademyChapter) -> Unit,
    onTakeRelatedAssessment: () -> Unit
) {
    val chapter = book.chapters[activeChapterIdx.coerceIn(0, book.chapters.lastIndex)]
    val isOffline = progress?.isSavedOffline == true
    val readPct = progress?.progressPercent ?: 0
    var nightReadingMode by remember { mutableStateOf(false) }
    var bookmarkedChapters by remember(book.key) { mutableStateOf(setOf<Int>()) }
    val isChapterBookmarked = chapter.number in bookmarkedChapters

    val paperBg = if (nightReadingMode) Color(0xFF0C1322) else SwissSurface
    val paperBorder = if (nightReadingMode) Color(0xFF1F2D47) else SwissBorder
    val paperHeading = if (nightReadingMode) Color(0xFFF5F7FF) else SwissTextPrimary
    val paperBody = if (nightReadingMode) Color(0xFFD9E2F5) else SwissTextPrimary
    val paperSubtle = if (nightReadingMode) Color(0xFF929DB4) else SwissTextSecondary
    val equationBg = if (nightReadingMode) Color(0xFF152036) else SwissBackground

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(contentPadding)
            .testTag("academy_book_reader"),
        verticalArrangement = Arrangement.spacedBy(24.dp),
        contentPadding = PaddingValues(top = 6.dp, bottom = 28.dp)
    ) {
        // 1. Metadata, License & Actions (Single white surface with 1dp dividers)
        item(key = "reader_metadata") {
            Surface(
                color = SwissSurface,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, SwissBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = book.title,
                            fontFamily = SpaceGroteskFontFamily,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = SwissTextPrimary
                        )
                        Text(
                            text = "${book.authors} · ${book.publisher} · ${book.edition} (${book.publicationYear})",
                            fontFamily = InterFontFamily,
                            fontSize = 13.sp,
                            color = SwissTextSecondary
                        )
                        Text(
                            text = "${book.subject.displayName} · ${book.difficulty.displayName} · ${book.readingFormat}",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 11.sp,
                            color = SwissTextMuted
                        )
                        Text(
                            text = book.description,
                            fontFamily = InterFontFamily,
                            fontSize = 13.sp,
                            lineHeight = 19.sp,
                            color = SwissTextPrimary
                        )
                    }

                    HorizontalDivider(thickness = 1.dp, color = SwissBorder)

                    // License & Attribution + Publisher Link
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(onClick = onOpenSource)
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = "License: ${book.license}",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                color = SwissTextPrimary
                            )
                            Text(
                                text = book.attribution,
                                fontFamily = InterFontFamily,
                                fontSize = 12.sp,
                                color = SwissTextSecondary
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.OpenInNew,
                            contentDescription = "Open Official Source",
                            tint = SwissPrimaryBlue,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    HorizontalDivider(thickness = 1.dp, color = SwissBorder)

                    // Reader controls row (Font size, Night Mode, Bookmark, Offline availability, Print PDF)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Box(
                                modifier = Modifier
                                    .defaultMinSize(minWidth = 44.dp, minHeight = 40.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(SwissBackground)
                                    .clickable(onClick = onDecreaseFont)
                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("A-", fontFamily = InterFontFamily, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = SwissTextPrimary)
                            }
                            Box(
                                modifier = Modifier
                                    .defaultMinSize(minWidth = 44.dp, minHeight = 40.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(SwissBackground)
                                    .clickable(onClick = onIncreaseFont)
                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("A+", fontFamily = InterFontFamily, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = SwissTextPrimary)
                            }
                            Box(
                                modifier = Modifier
                                    .defaultMinSize(minWidth = 48.dp, minHeight = 40.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (nightReadingMode) Color(0xFF0C1322) else SwissBackground)
                                    .clickable { nightReadingMode = !nightReadingMode }
                                    .padding(horizontal = 10.dp, vertical = 8.dp)
                                    .testTag("academy_night_reader_toggle"),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = if (nightReadingMode) "Night" else "Day",
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (nightReadingMode) Color(0xFF28C5F5) else SwissTextPrimary
                                )
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = "$readPct%",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 11.sp,
                                color = SwissTextSecondary
                            )
                            IconButton(
                                onClick = onToggleOffline,
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(
                                    imageVector = if (isOffline) Icons.Outlined.CloudDone else Icons.Outlined.CloudDownload,
                                    contentDescription = if (book.canRedistributeLocally) "Save Offline" else "Link Only",
                                    tint = when {
                                        isOffline -> SwissEmerald
                                        book.canRedistributeLocally -> SwissPrimaryBlue
                                        else -> SwissTextMuted
                                    },
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            IconButton(
                                onClick = onExportPdf,
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(
                                    imageVector = if (book.canRedistributeLocally) Icons.Outlined.Print else Icons.AutoMirrored.Outlined.OpenInNew,
                                    contentDescription = if (book.canRedistributeLocally) "Export Printable PDF" else "Open Authorized Reader",
                                    tint = SwissPrimaryBlue,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }

                    HorizontalDivider(thickness = 1.dp, color = SwissBorder)

                    // Chapter selector strip
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        book.chapters.forEachIndexed { idx, ch ->
                            val marked = ch.number in bookmarkedChapters
                            AcademyFilterChip(
                                label = if (marked) "★ Ch ${ch.number}" else "Ch ${ch.number}",
                                selected = activeChapterIdx == idx,
                                onClick = { onSelectChapter(idx) }
                            )
                        }
                    }
                }
            }
        }

        // 2. Chapter Reading Surface (supports Night Reading Mode & Chapter Bookmarking)
        item(key = "reader_chapter_content") {
            Surface(
                color = paperBg,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, paperBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = "Chapter ${chapter.number}${if (nightReadingMode) " · NIGHT PAPER" else ""}",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 11.sp,
                                color = paperSubtle
                            )
                            Text(
                                text = chapter.title,
                                fontFamily = SpaceGroteskFontFamily,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = paperHeading
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = if (isChapterBookmarked) Color(0xFFF59E0B).copy(alpha = 0.2f) else equationBg,
                            border = BorderStroke(
                                1.dp,
                                if (isChapterBookmarked) Color(0xFFF59E0B) else paperBorder
                            ),
                            modifier = Modifier
                                .defaultMinSize(minHeight = 36.dp)
                                .clip(RoundedCornerShape(999.dp))
                                .clickable {
                                    bookmarkedChapters = if (isChapterBookmarked) {
                                        bookmarkedChapters - chapter.number
                                    } else {
                                        bookmarkedChapters + chapter.number
                                    }
                                }
                                .testTag("academy_bookmark_chapter_btn")
                        ) {
                            Text(
                                text = if (isChapterBookmarked) "★ Highlighted" else "☆ Bookmark",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (isChapterBookmarked) Color(0xFFF59E0B) else paperSubtle,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                            )
                        }
                    }

                    Text(
                        text = chapter.keyEquationOrConcept,
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 13.sp,
                        color = if (nightReadingMode) Color(0xFF7DD3FC) else SwissTextPrimary,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(equationBg)
                            .padding(12.dp)
                    )

                    Text(
                        text = chapter.summary,
                        fontFamily = InterFontFamily,
                        fontSize = readerFontSize.sp,
                        lineHeight = (readerFontSize + 8).sp,
                        color = paperBody
                    )
                }
            }
        }

        // 2b. Interactive After-Lesson Quiz & Q&A (present after every lesson)
        item(key = "reader_lesson_quiz_qa_${book.key}_${chapter.number}") {
            AcademyLessonQuizAndQaPanel(
                book = book,
                chapter = chapter,
                hasNextChapter = activeChapterIdx < book.chapters.lastIndex,
                onAdvanceToNextChapter = {
                    val nextIdx = (activeChapterIdx + 1).coerceAtMost(book.chapters.lastIndex)
                    onSelectChapter(nextIdx)
                }
            )
        }

        // 3. Study Actions (Flashcards + Related Assessment + Open Publisher)
        item(key = "reader_study_actions") {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = { onGenerateFlashcards(chapter) },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = SwissPrimaryBlue, contentColor = Color.White),
                    elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp, 0.dp, 0.dp, 0.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("academy_generate_flashcards_btn")
                ) {
                    Icon(Icons.Outlined.Style, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Generate flashcards from chapter", fontFamily = InterFontFamily, fontWeight = FontWeight.SemiBold)
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onTakeRelatedAssessment,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, SwissBorder),
                        colors = ButtonDefaults.outlinedButtonColors(containerColor = SwissSurface, contentColor = SwissTextPrimary),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                    ) {
                        Icon(Icons.Outlined.Quiz, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Related quiz", fontFamily = InterFontFamily, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                    }

                    OutlinedButton(
                        onClick = onOpenSource,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, SwissBorder),
                        colors = ButtonDefaults.outlinedButtonColors(containerColor = SwissSurface, contentColor = SwissTextPrimary),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                    ) {
                        Icon(Icons.Outlined.Description, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Full textbook", fontFamily = InterFontFamily, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                    }
                }
            }
        }
    }
}

@Composable
private fun AcademyAssessmentRunnerView(
    paper: AssessmentPaper,
    isTimedExamMode: Boolean,
    secondsLeft: Int,
    paperSubmitted: Boolean,
    revealPracticeHints: Boolean,
    selectedAnswers: Map<Int, Int>,
    numericAnswers: Map<Int, String>,
    contentPadding: PaddingValues,
    onSelectMode: (Boolean) -> Unit,
    onToggleHints: (Boolean) -> Unit,
    onSelectOption: (Int, Int) -> Unit,
    onUpdateNumeric: (Int, String) -> Unit,
    onSubmit: (Int) -> Unit,
    onPrintPdf: () -> Unit
) {
    val mins = secondsLeft / 60
    val secs = secondsLeft % 60
    val correctCount = paper.questions.indices.count { idx ->
        NexoraAcademyCatalog.isQuestionCorrect(paper.questions[idx], selectedAnswers[idx], numericAnswers[idx])
    }
    val scorePct = ((correctCount * 100f) / paper.questions.size.coerceAtLeast(1)).toInt()
    var voiceModeEnabled by remember(paper) { mutableStateOf(false) }
    var voiceQuestionIdx by remember(paper) { mutableIntStateOf(0) }
    val safeVoiceIdx = voiceQuestionIdx.coerceIn(0, (paper.questions.lastIndex).coerceAtLeast(0))
    val activeVoiceQuestion = paper.questions.getOrNull(safeVoiceIdx)?.let { q ->
        VoiceQuizQuestionSnapshot(
            questionIndex = safeVoiceIdx,
            totalQuestions = paper.questions.size,
            prompt = q.prompt,
            options = q.options,
            expectsNumeric = q.numericAnswer != null,
            numericUnit = q.numericUnit
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(contentPadding),
        verticalArrangement = Arrangement.spacedBy(24.dp),
        contentPadding = PaddingValues(top = 6.dp, bottom = 28.dp)
    ) {
        item(key = "paper_header") {
            Surface(
                color = SwissSurface,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, SwissBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = paper.title,
                                fontFamily = SpaceGroteskFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 17.sp,
                                color = SwissTextPrimary
                            )
                            Text(
                                text = "${paper.subject.displayName} · ${paper.difficulty.displayName} · ${paper.questions.size} questions",
                                fontFamily = InterFontFamily,
                                fontSize = 12.5.sp,
                                color = SwissTextSecondary
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = when {
                                paperSubmitted -> "Score $scorePct%"
                                isTimedExamMode -> String.format(Locale.US, "%02d:%02d", mins, secs)
                                else -> "Practice"
                            },
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.sp,
                            color = if (paperSubmitted) SwissEmerald else SwissPrimaryBlue,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (paperSubmitted) SwissEmeraldWash else SwissBackground)
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }

                    HorizontalDivider(thickness = 1.dp, color = SwissBorder)

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            AcademyFilterChip(
                                label = "Practice",
                                selected = !isTimedExamMode,
                                onClick = { onSelectMode(false) }
                            )
                            AcademyFilterChip(
                                label = "Timed exam",
                                selected = isTimedExamMode,
                                onClick = { onSelectMode(true) }
                            )
                        }
                        if (!isTimedExamMode && !paperSubmitted) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("Hints", fontFamily = InterFontFamily, fontSize = 12.sp, color = SwissTextSecondary)
                                Spacer(modifier = Modifier.width(6.dp))
                                Switch(
                                    checked = revealPracticeHints,
                                    onCheckedChange = onToggleHints,
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = Color.White,
                                        checkedTrackColor = SwissPrimaryBlue,
                                        uncheckedThumbColor = SwissTextSecondary,
                                        uncheckedTrackColor = SwissSurfaceSubtle
                                    )
                                )
                            }
                        }
                    }
                }
            }
        }

        item(key = "paper_voice_quiz_bar") {
            VoiceQuizControlBar(
                activeQuestion = activeVoiceQuestion,
                isQuizSubmitted = paperSubmitted,
                isVoiceModeEnabled = voiceModeEnabled,
                onToggleVoiceMode = { enabled ->
                    voiceModeEnabled = enabled
                    if (enabled && !paperSubmitted) {
                        val firstUnanswered = paper.questions.indices.firstOrNull { idx ->
                            val qq = paper.questions[idx]
                            if (qq.numericAnswer != null) numericAnswers[idx].isNullOrBlank()
                            else selectedAnswers[idx] == null
                        }
                        voiceQuestionIdx = firstUnanswered ?: 0
                    }
                },
                onVoiceCommand = { cmd ->
                    val q = paper.questions.getOrNull(safeVoiceIdx)
                    when (cmd) {
                        is VoiceQuizCommand.SelectOption -> {
                            if (q == null || paperSubmitted) {
                                VoiceQuizFeedback("Paper already graded.", "This assessment is already graded.")
                            } else {
                                onSelectOption(safeVoiceIdx, cmd.optionIndex)
                                val isRight = NexoraAcademyCatalog.isQuestionCorrect(q, cmd.optionIndex, null)
                                val chosenLabel = "Option ${'A' + cmd.optionIndex}"
                                val correctLabel = "Option ${'A' + q.correctIndex}"
                                val speech = VoiceQuizCommandParser.buildGradingFeedbackSpeech(
                                    selectedLabel = chosenLabel,
                                    isCorrect = isRight,
                                    correctLabel = correctLabel,
                                    explanation = q.workedSolution
                                )
                                VoiceQuizFeedback(
                                    statusText = "Q${safeVoiceIdx + 1}: $chosenLabel — ${if (isRight) "Correct!" else "Incorrect ($correctLabel)"}",
                                    spokenFeedback = speech,
                                    isPositive = isRight,
                                    autoAdvanceAfterSpeech = true
                                )
                            }
                        }
                        is VoiceQuizCommand.NumericAnswer -> {
                            if (q == null || paperSubmitted) {
                                VoiceQuizFeedback("Paper already graded.", "This assessment is already graded.")
                            } else {
                                onUpdateNumeric(safeVoiceIdx, cmd.value)
                                val isRight = NexoraAcademyCatalog.isQuestionCorrect(q, null, cmd.value)
                                val expected = "${q.numericAnswer ?: ""} ${q.numericUnit}".trim()
                                val speech = VoiceQuizCommandParser.buildGradingFeedbackSpeech(
                                    selectedLabel = "Answer ${cmd.value}",
                                    isCorrect = isRight,
                                    correctLabel = expected,
                                    explanation = q.workedSolution
                                )
                                VoiceQuizFeedback(
                                    statusText = "Q${safeVoiceIdx + 1}: ${cmd.value} — ${if (isRight) "Correct!" else "Expected $expected"}",
                                    spokenFeedback = speech,
                                    isPositive = isRight,
                                    autoAdvanceAfterSpeech = true
                                )
                            }
                        }
                        is VoiceQuizCommand.NextQuestion -> {
                            if (safeVoiceIdx < paper.questions.lastIndex) {
                                voiceQuestionIdx = safeVoiceIdx + 1
                                VoiceQuizFeedback("Moving to Question ${safeVoiceIdx + 2}", "")
                            } else {
                                onSubmit(scorePct)
                                VoiceQuizFeedback(
                                    statusText = "Paper graded: $scorePct%",
                                    spokenFeedback = "Assessment submitted! You scored $scorePct percent.",
                                    isPositive = scorePct >= 70
                                )
                            }
                        }
                        is VoiceQuizCommand.PreviousQuestion -> {
                            if (safeVoiceIdx > 0) {
                                voiceQuestionIdx = safeVoiceIdx - 1
                                VoiceQuizFeedback("Back to Question $safeVoiceIdx", "")
                            } else {
                                VoiceQuizFeedback("Already on Question 1", "You are already on Question 1.")
                            }
                        }
                        is VoiceQuizCommand.SubmitQuiz -> {
                            onSubmit(scorePct)
                            VoiceQuizFeedback(
                                statusText = "Paper graded: $scorePct%",
                                spokenFeedback = "Assessment submitted! You scored $correctCount out of ${paper.questions.size}, $scorePct percent.",
                                isPositive = scorePct >= 70
                            )
                        }
                        else -> VoiceQuizFeedback("Listening for your answer…", "")
                    }
                },
                onAutoAdvance = {
                    if (safeVoiceIdx < paper.questions.lastIndex) {
                        voiceQuestionIdx = safeVoiceIdx + 1
                    } else if (!paperSubmitted) {
                        val updatedCorrect = paper.questions.indices.count { idx ->
                            NexoraAcademyCatalog.isQuestionCorrect(paper.questions[idx], selectedAnswers[idx], numericAnswers[idx])
                        }
                        val updatedPct = ((updatedCorrect * 100f) / paper.questions.size.coerceAtLeast(1)).toInt()
                        onSubmit(updatedPct)
                    }
                }
            )
        }

        // Single white surface containing all questions separated by 1dp dividers
        item(key = "paper_questions") {
            Surface(
                color = SwissSurface,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, SwissBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    paper.questions.forEachIndexed { qIdx, q ->
                        val chosen = selectedAnswers[qIdx]
                        val numericVal = numericAnswers[qIdx] ?: ""
                        val correct = NexoraAcademyCatalog.isQuestionCorrect(q, chosen, numericVal)
                        val isVoiceFocused = voiceModeEnabled && !paperSubmitted && qIdx == safeVoiceIdx

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(if (isVoiceFocused) SwissPrimaryBlue.copy(alpha = 0.08f) else Color.Transparent)
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Q${qIdx + 1}. ${q.prompt}",
                                    fontFamily = InterFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 14.5.sp,
                                    color = SwissTextPrimary,
                                    modifier = Modifier.weight(1f)
                                )
                                if (isVoiceFocused) {
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "VOICE",
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = SwissPrimaryBlue
                                    )
                                }
                            }

                            if (q.numericAnswer != null) {
                                OutlinedTextField(
                                    value = numericVal,
                                    onValueChange = { onUpdateNumeric(qIdx, it) },
                                    enabled = !paperSubmitted,
                                    label = { Text("Numeric answer ${if (q.numericUnit.isNotBlank()) "(${q.numericUnit})" else ""}") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    singleLine = true,
                                    shape = RoundedCornerShape(8.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = SwissPrimaryBlue,
                                        unfocusedBorderColor = SwissBorder,
                                        focusedContainerColor = SwissBackground,
                                        unfocusedContainerColor = SwissBackground
                                    ),
                                    modifier = Modifier.fillMaxWidth()
                                )
                                if (paperSubmitted) {
                                    Text(
                                        text = if (correct) {
                                            "Correct (${q.numericAnswer} ${q.numericUnit})".trim()
                                        } else {
                                            "Expected: ${q.numericAnswer} ${q.numericUnit}".trim()
                                        },
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (correct) SwissEmerald else SwissCoral,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(if (correct) SwissEmeraldWash else SwissCoralWash)
                                            .padding(10.dp)
                                    )
                                }
                            } else {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    q.options.forEachIndexed { optIdx, optText ->
                                        val isChosen = chosen == optIdx
                                        val bg = when {
                                            paperSubmitted && optIdx == q.correctIndex -> SwissEmeraldWash
                                            paperSubmitted && isChosen && optIdx != q.correctIndex -> SwissCoralWash
                                            isChosen -> SwissPrimaryBlue
                                            else -> SwissBackground
                                        }
                                        val fg = when {
                                            paperSubmitted && optIdx == q.correctIndex -> SwissEmerald
                                            paperSubmitted && isChosen && optIdx != q.correctIndex -> SwissCoral
                                            isChosen -> Color.White
                                            else -> SwissTextPrimary
                                        }
                                        val displayOptText = if (Regex("""^[A-Ea-e][.)]\s""").containsMatchIn(optText)) {
                                            optText
                                        } else {
                                            "${'A' + optIdx}. $optText"
                                        }
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .defaultMinSize(minHeight = 48.dp)
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(bg)
                                                .clickable(enabled = !paperSubmitted) { onSelectOption(qIdx, optIdx) }
                                                .padding(horizontal = 12.dp, vertical = 10.dp),
                                            contentAlignment = Alignment.CenterStart
                                        ) {
                                            Text(
                                                text = displayOptText,
                                                fontFamily = InterFontFamily,
                                                fontSize = 13.5.sp,
                                                fontWeight = if (isChosen) FontWeight.SemiBold else FontWeight.Normal,
                                                color = fg
                                            )
                                        }
                                    }
                                }
                            }

                            if (paperSubmitted || (!isTimedExamMode && revealPracticeHints)) {
                                Text(
                                    text = "Worked solution: ${q.workedSolution}",
                                    fontFamily = InterFontFamily,
                                    fontSize = 12.5.sp,
                                    color = SwissTextSecondary
                                )
                            }
                        }

                        if (qIdx < paper.questions.lastIndex) {
                            HorizontalDivider(thickness = 1.dp, color = SwissBorder)
                        }
                    }
                }
            }
        }

        item(key = "paper_actions") {
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Button(
                    onClick = { onSubmit(scorePct) },
                    enabled = !paperSubmitted,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = SwissPrimaryBlue, contentColor = Color.White),
                    elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp, 0.dp, 0.dp, 0.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("academy_submit_paper_button")
                ) {
                    Text(
                        text = if (paperSubmitted) "Graded ($scorePct%)" else "Submit & grade",
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                OutlinedButton(
                    onClick = onPrintPdf,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, SwissBorder),
                    colors = ButtonDefaults.outlinedButtonColors(containerColor = SwissSurface, contentColor = SwissTextPrimary),
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Icon(Icons.Outlined.Print, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Print PDF", fontFamily = InterFontFamily, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                }
            }
        }
    }
}

@Composable
private fun AcademySegmentedBar(
    labels: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit
) {
    // Outer 12.dp, padding 4.dp -> inner 8.dp
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp),
        shape = RoundedCornerShape(12.dp),
        color = SwissSurface,
        border = BorderStroke(1.dp, SwissBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            labels.forEachIndexed { idx, label ->
                val selected = idx == selectedIndex
                val bg by animateColorAsState(
                    targetValue = if (selected) SwissPrimaryBlue else Color.Transparent,
                    animationSpec = tween(200, easing = FastOutSlowInEasing),
                    label = "acad_tab_bg"
                )
                val fg by animateColorAsState(
                    targetValue = if (selected) Color.White else SwissTextSecondary,
                    animationSpec = tween(200, easing = FastOutSlowInEasing),
                    label = "acad_tab_fg"
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(8.dp))
                        .background(bg)
                        .clickable { onSelect(idx) }
                        .testTag("academy_tab_${label.lowercase(Locale.US)}"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = label,
                        fontFamily = InterFontFamily,
                        fontSize = 13.sp,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                        color = fg
                    )
                }
            }
        }
    }
}

@Composable
private fun AcademyFilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val bg by animateColorAsState(
        targetValue = if (selected) SwissPrimaryBlue else SwissBackground,
        animationSpec = tween(180, easing = FastOutSlowInEasing),
        label = "acad_chip_bg"
    )
    val fg by animateColorAsState(
        targetValue = if (selected) Color.White else SwissTextSecondary,
        animationSpec = tween(180, easing = FastOutSlowInEasing),
        label = "acad_chip_fg"
    )
    Box(
        modifier = Modifier
            .heightIn(min = 40.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(bg)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            fontFamily = InterFontFamily,
            fontSize = 12.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            color = fg
        )
    }
}

@Composable
private fun AcademyStatCell(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = value,
            fontFamily = JetBrainsMonoFontFamily,
            fontSize = 17.sp,
            fontWeight = FontWeight.SemiBold,
            color = SwissTextPrimary
        )
        Text(
            text = label,
            fontFamily = InterFontFamily,
            fontSize = 12.sp,
            color = SwissTextSecondary
        )
    }
}
