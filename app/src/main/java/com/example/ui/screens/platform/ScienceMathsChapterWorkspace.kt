package com.example.ui.screens.platform

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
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
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.academy.AcademyChapter
import com.example.academy.AcademyGrade
import com.example.academy.ChapterMasteryStatus
import com.example.academy.LevelFinderResult
import com.example.academy.NexoraAcademyCurriculum
import com.example.academy.NexoraAcademyProgressStore
import com.example.academy.WeeklyTestHistoryItem
import com.example.academy.WeeklyTestTopicStat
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
import com.example.ui.theme.NexarvisWarning
import com.example.ui.theme.NexarvisWhiteText
import com.example.voice.NexLiveBridge
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Locale
import java.util.UUID

private fun launchYouTubeUrl(context: Context, url: String) {
    runCatching {
        context.startActivity(
            Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
        )
    }.onFailure {
        Toast.makeText(context, "Unable to open YouTube link", Toast.LENGTH_SHORT).show()
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun ChapterStudyWorkspaceDialog(
    chapter: AcademyChapter,
    currentStatus: ChapterMasteryStatus,
    aiRepository: AiRepository?,
    onUpdateStatus: (ChapterMasteryStatus) -> Unit,
    onQuizCompleted: (scorePct: Int, maxAnswerStreak: Int) -> Unit,
    onOpenVoice: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var activePane by remember { mutableIntStateOf(0) } // 0: Read Book, 1: Watch Lesson, 2: Ask Tutor, 3: Diagnostic Quiz

    // YouTube embedded preview toggle
    var showEmbeddedPlayer by remember { mutableStateOf(false) }

    // Tutor state
    var tutorQuestion by remember { mutableStateOf("") }
    var tutorLoading by remember { mutableStateOf(false) }
    var tutorConversation by remember(chapter.code) {
        mutableStateOf(
            listOf(
                "NEXORA Tutor" to "Hi! I'm pre-loaded with ${chapter.code} (${chapter.title}) formulas and worked examples. Tap a quick chip below or ask any doubt!"
            )
        )
    }

    // Diagnostic quiz state
    val selectedOptions = remember(chapter.code) { mutableStateMapOf<String, Int>() }
    var quizSubmitted by remember(chapter.code) { mutableStateOf(false) }

    fun askTutor(question: String) {
        val clean = question.trim()
        if (clean.isEmpty() || tutorLoading) return
        tutorConversation = tutorConversation + ("You" to clean)
        tutorQuestion = ""
        tutorLoading = true
        scope.launch {
            val prompt = NexoraAcademyCurriculum.buildTutorContextPrompt(chapter, clean)
            val reply = aiRepository?.generateTextOnce(
                prompt = prompt,
                systemInstruction = "You are NEXORA Academy's friendly Science & Maths personal tutor for Indian Class 6 to PU 2 and Foundation students."
            )?.getOrNull() ?: buildOfflineTutorReply(chapter, clean)
            tutorConversation = tutorConversation + ("NEXORA Tutor" to reply)
            tutorLoading = false
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp)
                .testTag("academy_chapter_workspace"),
            shape = RoundedCornerShape(22.dp),
            color = NexarvisBg,
            border = BorderStroke(1.dp, NexarvisCyan.copy(alpha = 0.45f))
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(NexarvisSurface)
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(NexarvisPrimaryBlue)
                                    .padding(horizontal = 7.dp, vertical = 2.dp)
                            ) {
                                Text(chapter.code, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.White, fontFamily = JetBrainsMonoFontFamily)
                            }
                            Text(
                                text = "${chapter.grade.shortLabel} • ${chapter.subject.label}",
                                fontSize = 11.sp,
                                color = NexarvisCyan,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = chapter.title,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = NexarvisWhiteText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close chapter", tint = NexarvisSecondaryText)
                    }
                }

                // 4 Integrated Pane Switcher
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(NexarvisBg)
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val panes = listOf(
                        Triple(0, "Read Book", Icons.Rounded.MenuBook),
                        Triple(1, "Watch Lesson", Icons.Rounded.PlayCircle),
                        Triple(2, "Ask Tutor", Icons.Rounded.AutoAwesome),
                        Triple(3, "Diagnostic Quiz", Icons.Rounded.Quiz)
                    )
                    panes.forEach { (idx, label, icon) ->
                        FilterChip(
                            selected = activePane == idx,
                            onClick = { activePane = idx },
                            leadingIcon = { Icon(icon, contentDescription = null, modifier = Modifier.size(15.dp)) },
                            label = { Text(label, fontSize = 11.5.sp, fontWeight = FontWeight.Bold) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = NexarvisPrimaryBlue,
                                selectedLabelColor = Color.White,
                                selectedLeadingIconColor = Color.White,
                                containerColor = NexarvisSurface,
                                labelColor = NexarvisSecondaryText
                            )
                        )
                    }
                }

                // Body
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    when (activePane) {
                        0 -> {
                            // Status + Download Chapter Sheet row
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    ChapterMasteryStatus.entries.forEach { st ->
                                        FilterChip(
                                            selected = currentStatus == st,
                                            onClick = { onUpdateStatus(st) },
                                            label = { Text(st.label, fontSize = 10.sp) },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = when (st) {
                                                    ChapterMasteryStatus.MASTERED -> NexarvisSuccess
                                                    ChapterMasteryStatus.IN_PROGRESS -> NexarvisCyan
                                                    ChapterMasteryStatus.NOT_STARTED -> NexarvisSurfaceElevated
                                                },
                                                selectedLabelColor = if (st == ChapterMasteryStatus.NOT_STARTED) NexarvisWhiteText else NexarvisBg
                                            )
                                        )
                                    }
                                }
                            }

                            // Core Concepts
                            chapter.coreConcepts.forEach { (secTitle, body) ->
                                Card(
                                    shape = RoundedCornerShape(16.dp),
                                    colors = CardDefaults.cardColors(containerColor = NexarvisSurface),
                                    border = BorderStroke(1.dp, NexarvisBorder)
                                ) {
                                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Text(secTitle, fontSize = 13.5.sp, fontWeight = FontWeight.Bold, color = NexarvisCyan)
                                        Text(body, fontSize = 12.5.sp, color = NexarvisWhiteText, lineHeight = 19.sp)
                                    }
                                }
                            }

                            // Highlighted Formula Sheet
                            Card(
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = NexarvisSurfaceElevated),
                                border = BorderStroke(1.dp, NexarvisPrimaryBlue.copy(alpha = 0.55f))
                            ) {
                                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text("KEY FORMULA SHEET", fontSize = 10.5.sp, fontWeight = FontWeight.Bold, color = NexarvisCyan, letterSpacing = 0.7.sp)
                                    chapter.formulaSheet.forEach { formula ->
                                        Text(
                                            text = "• $formula",
                                            fontSize = 12.sp,
                                            fontFamily = JetBrainsMonoFontFamily,
                                            color = NexarvisWhiteText
                                        )
                                    }
                                }
                            }

                            // Concept Diagram Schematic
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = Color(0xFF0A1222),
                                border = BorderStroke(1.dp, NexarvisBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text("CONCEPT DIAGRAM", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = NexarvisViolet)
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = chapter.diagramSchematic,
                                        fontSize = 11.sp,
                                        fontFamily = JetBrainsMonoFontFamily,
                                        color = NexarvisCyan,
                                        lineHeight = 16.sp
                                    )
                                }
                            }

                            // Worked Examples
                            chapter.workedExamples.forEach { ex ->
                                Card(
                                    shape = RoundedCornerShape(16.dp),
                                    colors = CardDefaults.cardColors(containerColor = NexarvisSurface),
                                    border = BorderStroke(1.dp, NexarvisSuccess.copy(alpha = 0.4f))
                                ) {
                                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Text("WORKED EXAMPLE • ${ex.title}", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = NexarvisSuccess)
                                        Text(ex.problem, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = NexarvisWhiteText)
                                        ex.steps.forEachIndexed { idx, step ->
                                            Text("Step ${idx + 1}: $step", fontSize = 12.sp, color = NexarvisSecondaryText)
                                        }
                                        Text(
                                            text = "Answer: ${ex.finalAnswer}",
                                            fontSize = 12.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = NexarvisSuccess,
                                            fontFamily = JetBrainsMonoFontFamily
                                        )
                                    }
                                }
                            }

                            // Printable / Downloadable Chapter Sheet PDF
                            OutlinedButton(
                                onClick = {
                                    scope.launch {
                                        val lines = buildList {
                                            add("Chapter Summary: ${chapter.summary}")
                                            add("")
                                            add("CORE CONCEPTS:")
                                            chapter.coreConcepts.forEach { (h, b) ->
                                                add(h)
                                                add(b)
                                                add("")
                                            }
                                            add("FORMULA SHEET:")
                                            chapter.formulaSheet.forEach { add("• $it") }
                                            add("")
                                            add("WORKED EXAMPLES:")
                                            chapter.workedExamples.forEach { ex ->
                                                add("${ex.title}: ${ex.problem}")
                                                ex.steps.forEachIndexed { i, s -> add("  ${i + 1}. $s") }
                                                add("  Final Answer: ${ex.finalAnswer}")
                                                add("")
                                            }
                                        }
                                        val res = NexoraAcademyProgressStore.exportTextLinesAsPdfLocally(
                                            context = context,
                                            title = "${chapter.code} — ${chapter.title}",
                                            subtitle = "NEXORA Academy • ${chapter.grade.label} • ${chapter.subject.label}",
                                            lines = lines,
                                            filePrefix = "Chapter_${chapter.code}"
                                        )
                                        res.onSuccess {
                                            Toast.makeText(context, "Chapter sheet PDF saved to ${it.displayPath}", Toast.LENGTH_LONG).show()
                                        }.onFailure {
                                            Toast.makeText(context, "Could not save PDF: ${it.message}", Toast.LENGTH_SHORT).show()
                                        }
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("chapter_download_pdf_button"),
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, NexarvisCyan)
                            ) {
                                Icon(Icons.Rounded.Download, contentDescription = null, tint = NexarvisCyan, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Download Printable Chapter Sheet (PDF)", fontWeight = FontWeight.Bold, color = NexarvisCyan, fontSize = 12.sp)
                            }
                        }

                        1 -> {
                            // Watch Lesson (YouTube Connected)
                            val primaryLesson = chapter.youtubeLessons.first()
                            Card(
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = NexarvisSurface),
                                border = BorderStroke(1.dp, NexarvisCyan.copy(alpha = 0.45f))
                            ) {
                                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text("CONNECTED YOUTUBE LESSON", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = NexarvisCyan)
                                            Text(primaryLesson.title, fontSize = 13.5.sp, fontWeight = FontWeight.Bold, color = NexarvisWhiteText)
                                        }
                                        Button(
                                            onClick = { showEmbeddedPlayer = !showEmbeddedPlayer },
                                            shape = RoundedCornerShape(10.dp),
                                            colors = ButtonDefaults.buttonColors(containerColor = NexarvisPrimaryBlue)
                                        ) {
                                            Icon(Icons.Rounded.PlayCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(if (showEmbeddedPlayer) "Hide" else "Play Here", fontSize = 11.sp)
                                        }
                                    }

                                    if (showEmbeddedPlayer) {
                                        val embedHtml = """
                                            <!DOCTYPE html><html><body style="margin:0;background:#080D19;">
                                            <iframe width="100%" height="210"
                                              src="https://www.youtube.com/embed/${primaryLesson.embedVideoId}?rel=0"
                                              frameborder="0" allow="accelerometer; autoplay; encrypted-media; gyroscope; picture-in-picture" allowfullscreen>
                                            </iframe></body></html>
                                        """.trimIndent()
                                        AndroidView(
                                            factory = { ctx ->
                                                WebView(ctx).apply {
                                                    settings.javaScriptEnabled = true
                                                    settings.domStorageEnabled = true
                                                    webViewClient = WebViewClient()
                                                    webChromeClient = WebChromeClient()
                                                    loadDataWithBaseURL("https://www.youtube.com", embedHtml, "text/html", "utf-8", null)
                                                }
                                            },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(215.dp)
                                                .clip(RoundedCornerShape(12.dp))
                                        )
                                    } else {
                                        Text(
                                            text = "Tap 'Play Here' to watch the embedded video lesson beside your notes, or open curated YouTube playlists below matched to ${chapter.grade.label} ${chapter.title}.",
                                            fontSize = 11.5.sp,
                                            color = NexarvisSecondaryText
                                        )
                                    }
                                }
                            }

                            Text("CURATED WATCH ON YOUTUBE PLAYLISTS", fontSize = 10.5.sp, fontWeight = FontWeight.Bold, color = NexarvisCyan)
                            chapter.youtubeLessons.forEach { yt ->
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = NexarvisSurface,
                                    border = BorderStroke(1.dp, NexarvisBorder),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { launchYouTubeUrl(context, yt.watchSearchUrl) }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(14.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(40.dp)
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(Color(0xFFE11D48).copy(alpha = 0.2f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(Icons.Rounded.PlayCircle, contentDescription = null, tint = Color(0xFFFF647C), modifier = Modifier.size(22.dp))
                                        }
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(yt.title, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = NexarvisWhiteText)
                                            Text("${yt.channelHint} • ${yt.durationLabel} • \"${yt.searchQuery}\"", fontSize = 10.5.sp, color = NexarvisSecondaryText, maxLines = 2)
                                        }
                                        Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = "Watch on YouTube", tint = NexarvisCyan, modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                        }

                        2 -> {
                            // Ask Nexora Tutor
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                FilterChip(
                                    selected = false,
                                    onClick = { askTutor("Explain ${chapter.title} simply from basics with an everyday analogy.") },
                                    label = { Text("Explain Simply", fontSize = 11.5.sp) }
                                )
                                FilterChip(
                                    selected = false,
                                    onClick = { askTutor("Solve a step-by-step exam example from ${chapter.title} showing every formula.") },
                                    label = { Text("Solve a Step-by-Step Example", fontSize = 11.5.sp) }
                                )
                                FilterChip(
                                    selected = false,
                                    onClick = {
                                        NexLiveBridge.setAcademyChapterContext(chapter)
                                        onDismiss()
                                        onOpenVoice()
                                    },
                                    leadingIcon = { Icon(Icons.Rounded.Mic, contentDescription = null, modifier = Modifier.size(15.dp), tint = NexarvisCyan) },
                                    label = { Text("Ask via NexLive Voice", fontSize = 11.5.sp, color = NexarvisCyan) }
                                )
                            }

                            tutorConversation.forEach { (speaker, msg) ->
                                val isUser = speaker == "You"
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (isUser) NexarvisPrimaryBlue.copy(alpha = 0.22f) else NexarvisSurface,
                                    border = BorderStroke(1.dp, if (isUser) NexarvisPrimaryBlue else NexarvisBorder),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Text(
                                            text = speaker,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isUser) NexarvisCyan else NexarvisSuccess
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(msg, fontSize = 12.5.sp, color = NexarvisWhiteText, lineHeight = 18.sp)
                                    }
                                }
                            }

                            if (tutorLoading) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    CircularProgressIndicator(modifier = Modifier.size(16.dp), color = NexarvisCyan, strokeWidth = 2.dp)
                                    Text("NEXORA Tutor is writing a clear explanation...", fontSize = 11.5.sp, color = NexarvisSecondaryText)
                                }
                            }

                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(
                                    value = tutorQuestion,
                                    onValueChange = { tutorQuestion = it },
                                    placeholder = { Text("Ask a doubt about ${chapter.code}...") },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(14.dp),
                                    colors = academyTextFieldColors()
                                )
                                IconButton(
                                    onClick = { askTutor(tutorQuestion) },
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(NexarvisPrimaryBlue)
                                ) {
                                    Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = "Ask Tutor", tint = Color.White)
                                }
                            }
                        }

                        3 -> {
                            val answeredCount = selectedOptions.size
                            val correctCount = chapter.diagnosticQuiz.count { selectedOptions[it.id] == it.correctIndex }
                            val scorePct = if (chapter.diagnosticQuiz.isEmpty()) 0 else (correctCount * 100) / chapter.diagnosticQuiz.size

                            // Compute live consecutive correct answer streak across answered questions
                            var runningStreak = 0
                            var maxStreakInQuiz = 0
                            chapter.diagnosticQuiz.forEach { q ->
                                val pickedOpt = selectedOptions[q.id]
                                if (pickedOpt != null) {
                                    if (pickedOpt == q.correctIndex) {
                                        runningStreak += 1
                                        if (runningStreak > maxStreakInQuiz) maxStreakInQuiz = runningStreak
                                    } else {
                                        runningStreak = 0
                                    }
                                }
                            }

                            // Smooth Animated Circular Quiz Mastery Ring & Live Streak Counter
                            LiveQuizMasteryAndStreakBar(
                                answeredCount = answeredCount,
                                correctCount = correctCount,
                                totalQuestions = chapter.diagnosticQuiz.size,
                                currentStreak = runningStreak,
                                bestStreak = maxStreakInQuiz,
                                isSubmitted = quizSubmitted
                            )

                            // Diagnostic Chapter Quiz (Nexora misconception feedback!)
                            chapter.diagnosticQuiz.forEachIndexed { qIdx, q ->
                                val picked = selectedOptions[q.id]
                                Card(
                                    shape = RoundedCornerShape(16.dp),
                                    colors = CardDefaults.cardColors(containerColor = NexarvisSurface),
                                    border = BorderStroke(1.dp, NexarvisBorder)
                                ) {
                                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Text(
                                            text = "Q${qIdx + 1}. ${q.prompt}",
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = NexarvisWhiteText
                                        )
                                        q.options.forEachIndexed { optIdx, optText ->
                                            val isSelected = picked == optIdx
                                            val isCorrect = optIdx == q.correctIndex
                                            val borderColor = when {
                                                picked != null && isSelected && isCorrect -> NexarvisSuccess
                                                picked != null && isSelected && !isCorrect -> NexarvisError
                                                picked != null && isCorrect -> NexarvisSuccess.copy(alpha = 0.6f)
                                                else -> NexarvisBorder
                                            }
                                            Surface(
                                                shape = RoundedCornerShape(11.dp),
                                                color = if (isSelected) borderColor.copy(alpha = 0.16f) else NexarvisSurfaceElevated,
                                                border = BorderStroke(1.dp, borderColor),
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clickable { selectedOptions[q.id] = optIdx }
                                            ) {
                                                Text(
                                                    text = "${('A' + optIdx)}. $optText",
                                                    fontSize = 12.sp,
                                                    color = NexarvisWhiteText,
                                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                                                )
                                            }
                                        }

                                        // Immediate Diagnostic Misconception Feedback!
                                        if (picked != null) {
                                            val right = picked == q.correctIndex
                                            val diagnostic = q.optionDiagnostics.getOrElse(picked) { "" }
                                            Surface(
                                                shape = RoundedCornerShape(12.dp),
                                                color = if (right) NexarvisSuccess.copy(alpha = 0.13f) else NexarvisError.copy(alpha = 0.13f),
                                                border = BorderStroke(1.dp, if (right) NexarvisSuccess.copy(alpha = 0.5f) else NexarvisError.copy(alpha = 0.5f))
                                            ) {
                                                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                        Icon(
                                                            imageVector = if (right) Icons.Rounded.CheckCircle else Icons.Rounded.ErrorOutline,
                                                            contentDescription = null,
                                                            tint = if (right) NexarvisSuccess else NexarvisError,
                                                            modifier = Modifier.size(16.dp)
                                                        )
                                                        Text(
                                                            text = if (right) "Concept Verified!" else "Diagnostic Misconception Alert",
                                                            fontSize = 11.sp,
                                                            fontWeight = FontWeight.Bold,
                                                            color = if (right) NexarvisSuccess else NexarvisError
                                                        )
                                                    }
                                                    Text(diagnostic, fontSize = 11.5.sp, color = NexarvisWhiteText, lineHeight = 16.sp)
                                                    if (!right) {
                                                        Text(
                                                            text = "→ Fix this in Read Book: \"${q.fixSectionTitle}\" (Tap to review)",
                                                            fontSize = 11.sp,
                                                            fontWeight = FontWeight.Bold,
                                                            color = NexarvisCyan,
                                                            modifier = Modifier.clickable { activePane = 0 }
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            Button(
                                onClick = {
                                    quizSubmitted = true
                                    onQuizCompleted(scorePct, maxStreakInQuiz)
                                    Toast.makeText(
                                        context,
                                        "Saved quiz score: $correctCount/${chapter.diagnosticQuiz.size} ($scorePct%) • Streak ${maxStreakInQuiz}x",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                },
                                enabled = answeredCount == chapter.diagnosticQuiz.size,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("chapter_quiz_submit_button"),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = NexarvisPrimaryBlue)
                            ) {
                                Text(
                                    text = if (quizSubmitted) "Saved Score: $correctCount/${chapter.diagnosticQuiz.size} ($scorePct%)" else "Finish & Save Diagnostic Score ($answeredCount/${chapter.diagnosticQuiz.size})",
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }
}

private fun buildOfflineTutorReply(chapter: AcademyChapter, question: String): String {
    val firstConcept = chapter.coreConcepts.firstOrNull()
    val firstFormula = chapter.formulaSheet.firstOrNull() ?: "See chapter formula sheet"
    val firstExample = chapter.workedExamples.firstOrNull()
    return buildString {
        appendLine("Here is a structured guide for **${chapter.code}: ${chapter.title}** regarding \"$question\":")
        appendLine()
        if (firstConcept != null) {
            appendLine("• Core Idea (${firstConcept.first}): ${firstConcept.second}")
        }
        appendLine("• Key Formula: $firstFormula")
        if (firstExample != null) {
            appendLine("• Worked Example (${firstExample.title}): ${firstExample.problem}")
            firstExample.steps.forEachIndexed { idx, step -> appendLine("  ${idx + 1}. $step") }
            appendLine("  Answer: ${firstExample.finalAnswer}")
        }
        appendLine()
        append("Quick Self-Check: Try answering Q1 in the Diagnostic Quiz tab to test this formula right away!")
    }
}

@Composable
fun LevelFinderModalDialog(
    onApplyRecommendation: (AcademyGrade) -> Unit,
    onDismiss: () -> Unit
) {
    val answers = remember { mutableStateMapOf<String, Int>() }
    var result by remember { mutableStateOf<LevelFinderResult?>(null) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
                .heightIn(max = 680.dp)
                .testTag("level_finder_modal"),
            shape = RoundedCornerShape(22.dp),
            color = NexarvisBg,
            border = BorderStroke(1.dp, NexarvisCyan.copy(alpha = 0.5f))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("2-Minute Level Finder", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = NexarvisWhiteText)
                        Text("6 quick progressive checks • Class 6 to PU 2 & Foundation", fontSize = 11.sp, color = NexarvisCyan)
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close", tint = NexarvisSecondaryText)
                    }
                }

                if (result == null) {
                    NexoraAcademyCurriculum.LEVEL_FINDER_QUESTIONS.forEachIndexed { idx, q ->
                        Card(
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = NexarvisSurface),
                            border = BorderStroke(1.dp, NexarvisBorder)
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("Q${idx + 1}. ${q.prompt}", fontSize = 12.5.sp, fontWeight = FontWeight.Bold, color = NexarvisWhiteText)
                                q.options.forEachIndexed { oIdx, opt ->
                                    val selected = answers[q.id] == oIdx
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = if (selected) NexarvisPrimaryBlue.copy(alpha = 0.28f) else NexarvisSurfaceElevated,
                                        border = BorderStroke(1.dp, if (selected) NexarvisCyan else NexarvisBorder),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { answers[q.id] = oIdx }
                                    ) {
                                        Text(opt, fontSize = 12.sp, color = NexarvisWhiteText, modifier = Modifier.padding(10.dp))
                                    }
                                }
                            }
                        }
                    }

                    Button(
                        onClick = { result = NexoraAcademyCurriculum.evaluateLevelFinder(answers) },
                        enabled = answers.size == NexoraAcademyCurriculum.LEVEL_FINDER_QUESTIONS.size,
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = NexarvisPrimaryBlue)
                    ) {
                        Text("Find My Recommended Level (${answers.size}/${NexoraAcademyCurriculum.LEVEL_FINDER_QUESTIONS.size})", fontWeight = FontWeight.Bold)
                    }
                } else {
                    val res = result!!
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = NexarvisSurface),
                        border = BorderStroke(1.dp, NexarvisSuccess.copy(alpha = 0.6f))
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("RECOMMENDED STARTING TRACK", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = NexarvisSuccess)
                            Text(res.recommendedGrade.label, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = NexarvisWhiteText)
                            Text("Placement Score: ${res.score} / ${res.total}", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = NexarvisCyan, fontFamily = JetBrainsMonoFontFamily)
                            Text(res.rationale, fontSize = 12.5.sp, color = NexarvisSecondaryText)
                        }
                    }
                    Button(
                        onClick = {
                            onApplyRecommendation(res.recommendedGrade)
                            onDismiss()
                        },
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = NexarvisSuccess)
                    ) {
                        Text("Start ${res.recommendedGrade.label} Path", fontWeight = FontWeight.Bold, color = NexarvisBg)
                    }
                }
            }
        }
    }
}

@Composable
fun WeeklyTestArenaDialog(
    initialGrade: AcademyGrade,
    onSaveHistory: (WeeklyTestHistoryItem) -> Unit,
    onReviewMistakesInChat: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var selectedGrade by remember { mutableStateOf(initialGrade) }
    val test = remember(selectedGrade) { NexoraAcademyCurriculum.generateWeeklyMockTest(selectedGrade) }
    val selectedAnswers = remember(test.id) { mutableStateMapOf<String, Int>() }
    var submitted by remember(test.id) { mutableStateOf(false) }
    var secondsLeft by remember(test.id) { mutableIntStateOf(test.durationSeconds) }

    LaunchedEffect(test.id, submitted) {
        while (!submitted && secondsLeft > 0) {
            delay(1000)
            secondsLeft--
        }
    }

    val mins = secondsLeft / 60
    val secs = secondsLeft % 60
    val timerText = String.format(Locale.US, "%02d:%02d", mins, secs)

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp)
                .testTag("weekly_test_arena_dialog"),
            shape = RoundedCornerShape(22.dp),
            color = NexarvisBg,
            border = BorderStroke(1.dp, NexarvisViolet.copy(alpha = 0.55f))
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(NexarvisSurface)
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Weekly Test Arena (20 Qs)", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = NexarvisWhiteText)
                        Text(test.title, fontSize = 11.sp, color = NexarvisCyan)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = NexarvisPrimaryBlue.copy(alpha = 0.2f),
                            border = BorderStroke(1.dp, NexarvisCyan.copy(alpha = 0.5f))
                        ) {
                            Row(modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.Timer, contentDescription = null, tint = NexarvisCyan, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(timerText, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = NexarvisCyan, fontFamily = JetBrainsMonoFontFamily)
                            }
                        }
                        IconButton(onClick = onDismiss) {
                            Icon(Icons.Rounded.Close, contentDescription = "Close", tint = NexarvisSecondaryText)
                        }
                    }
                }

                // Class Filter Row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    AcademyGrade.entries.forEach { g ->
                        FilterChip(
                            selected = selectedGrade == g,
                            onClick = { selectedGrade = g },
                            label = { Text(g.shortLabel, fontSize = 11.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = NexarvisViolet,
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 14.dp, vertical = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (submitted) {
                        val correct = test.questions.count { selectedAnswers[it.id] == it.correctIndex }
                        val total = test.questions.size
                        val accuracyPct = if (total == 0) 0 else (correct * 100) / total
                        val topicStats = test.questions.groupBy { it.topicTag }.map { (topic, qs) ->
                            WeeklyTestTopicStat(
                                topic = topic,
                                correct = qs.count { selectedAnswers[it.id] == it.correctIndex },
                                total = qs.size
                            )
                        }
                        val missed = test.questions.mapNotNull { q ->
                            val chosen = selectedAnswers[q.id] ?: -1
                            if (chosen != q.correctIndex) q to chosen else null
                        }

                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = NexarvisSurface),
                            border = BorderStroke(1.dp, NexarvisSuccess.copy(alpha = 0.55f))
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text("INSTANT WEEKLY TEST SCORECARD", fontSize = 10.5.sp, fontWeight = FontWeight.Bold, color = NexarvisCyan)
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("$correct / $total", fontSize = 26.sp, fontWeight = FontWeight.ExtraBold, color = NexarvisWhiteText, fontFamily = JetBrainsMonoFontFamily)
                                    Text("$accuracyPct% Accuracy", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = if (accuracyPct >= 70) NexarvisSuccess else NexarvisWarning, fontFamily = JetBrainsMonoFontFamily)
                                }
                                Text("TOPIC ACCURACY BREAKDOWN", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = NexarvisSecondaryText)
                                topicStats.forEach { stat ->
                                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                            Text(stat.topic, fontSize = 11.5.sp, color = NexarvisWhiteText)
                                            Text("${stat.correct}/${stat.total} (${stat.accuracyPct}%)", fontSize = 11.sp, color = NexarvisCyan, fontFamily = JetBrainsMonoFontFamily)
                                        }
                                        LinearProgressIndicator(
                                            progress = { (stat.accuracyPct / 100f).coerceIn(0f, 1f) },
                                            modifier = Modifier.fillMaxWidth().height(5.dp).clip(RoundedCornerShape(999.dp)),
                                            color = if (stat.accuracyPct >= 70) NexarvisSuccess else NexarvisWarning,
                                            trackColor = NexarvisSurfaceElevated
                                        )
                                    }
                                }
                            }
                        }

                        Button(
                            onClick = {
                                val prompt = NexoraAcademyCurriculum.buildReviewMistakesPrompt(
                                    testTitle = test.title,
                                    score = correct,
                                    total = total,
                                    missedQuestions = missed
                                )
                                onDismiss()
                                onReviewMistakesInChat(prompt)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("weekly_test_review_mistakes_button"),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = NexarvisPrimaryBlue)
                        ) {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Review Mistakes with Nexora AI", fontWeight = FontWeight.Bold)
                        }
                    } else {
                        test.questions.forEachIndexed { idx, q ->
                            val picked = selectedAnswers[q.id]
                            Card(
                                shape = RoundedCornerShape(14.dp),
                                colors = CardDefaults.cardColors(containerColor = NexarvisSurface),
                                border = BorderStroke(1.dp, NexarvisBorder)
                            ) {
                                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text("Q${idx + 1} / ${test.questions.size}", fontSize = 10.5.sp, fontWeight = FontWeight.Bold, color = NexarvisCyan, fontFamily = JetBrainsMonoFontFamily)
                                        Text(q.topicTag, fontSize = 10.sp, color = NexarvisMutedText)
                                    }
                                    Text(q.prompt, fontSize = 12.5.sp, fontWeight = FontWeight.Bold, color = NexarvisWhiteText)
                                    q.options.forEachIndexed { optIdx, text ->
                                        val isSel = picked == optIdx
                                        Surface(
                                            shape = RoundedCornerShape(10.dp),
                                            color = if (isSel) NexarvisPrimaryBlue.copy(alpha = 0.25f) else NexarvisSurfaceElevated,
                                            border = BorderStroke(1.dp, if (isSel) NexarvisCyan else NexarvisBorder),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable { selectedAnswers[q.id] = optIdx }
                                        ) {
                                            Text("${('A' + optIdx)}. $text", fontSize = 12.sp, color = NexarvisWhiteText, modifier = Modifier.padding(10.dp))
                                        }
                                    }
                                }
                            }
                        }

                        Button(
                            onClick = {
                                val correct = test.questions.count { selectedAnswers[it.id] == it.correctIndex }
                                val total = test.questions.size
                                val acc = if (total == 0) 0 else (correct * 100) / total
                                val weakTopics = test.questions.groupBy { it.topicTag }
                                    .filter { (_, qs) ->
                                        val right = qs.count { selectedAnswers[it.id] == it.correctIndex }
                                        (right * 100) / qs.size < 70
                                    }.keys.toList()
                                val item = WeeklyTestHistoryItem(
                                    id = UUID.randomUUID().toString(),
                                    dateLabel = NexoraAcademyProgressStore.todayDisplayDate(),
                                    gradeName = selectedGrade.name,
                                    title = test.title,
                                    score = correct,
                                    total = total,
                                    timeTakenSeconds = (test.durationSeconds - secondsLeft).coerceAtLeast(15),
                                    accuracyPct = acc,
                                    weakTopics = weakTopics
                                )
                                onSaveHistory(item)
                                submitted = true
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("weekly_test_submit_button"),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = NexarvisViolet)
                        ) {
                            Text("Submit Weekly Test (${selectedAnswers.size}/${test.questions.size} answered)", fontWeight = FontWeight.Bold)
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }
}

@Composable
internal fun academyTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = NexarvisCyan,
    unfocusedBorderColor = NexarvisBorder,
    focusedLabelColor = NexarvisCyan,
    unfocusedLabelColor = NexarvisSecondaryText,
    focusedTextColor = NexarvisWhiteText,
    unfocusedTextColor = NexarvisWhiteText,
    focusedContainerColor = NexarvisSurface,
    unfocusedContainerColor = NexarvisSurface
)
