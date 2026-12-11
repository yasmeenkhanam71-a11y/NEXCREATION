package com.example.ui.screens.create

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.FactCheck
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.repository.AiRepository
import com.example.teacher.AnswerSheetGradeResult
import com.example.teacher.GeneratedQuestionPaper
import com.example.teacher.GradingRulesConfig
import com.example.teacher.GradingStrictness
import com.example.teacher.TeacherDifficulty
import com.example.teacher.TeacherModeEngine
import com.example.teacher.TeacherPaperConfig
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

private const val SAMPLE_OFFICIAL_KEY =
    "Q1 [4m]: Ohm law states V = I * R where voltage is directly proportional to current at constant temperature.\n" +
        "Q2 [4m]: Discriminant D = b^2 - 4ac determines real roots; for x^2 - 5x + 6 = 0 roots are 2 and 3.\n" +
        "Q3 [4m]: Mitochondria generates ATP energy through aerobic cellular respiration."

private const val SAMPLE_STUDENT_SHEET =
    "Q1: Ohm law says V = I * R and voltage is proportional to current at constant temprature.\n" +
        "Q2: Discriminant D = b^2 - 4ac, roots are 2 and 3.\n" +
        "Q3: Mitocondria makes ATP energy during respiration."

@Composable
fun StudioTeacherModeSection(
    aiRepository: AiRepository? = null,
    modifier: Modifier = Modifier
) {
    var activeWorkspace by remember { mutableIntStateOf(0) } // 0 = Paper Generator, 1 = Answer Sheet Grader
    var generatedPaper by remember { mutableStateOf<GeneratedQuestionPaper?>(null) }
    var officialAnswerKey by remember { mutableStateOf(SAMPLE_OFFICIAL_KEY) }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .animateContentSize()
            .testTag("studio_teacher_mode_section"),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = NexarvisSurface),
        border = BorderStroke(1.dp, NexarvisViolet.copy(alpha = 0.45f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header + Badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Brush.linearGradient(listOf(NexarvisViolet, NexarvisPrimaryBlue))),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.School,
                            contentDescription = "Teacher Mode",
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "TEACHER MODE STUDIO",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = NexarvisCyan,
                            letterSpacing = 0.8.sp
                        )
                        Text(
                            text = "Exam Papers & AI Answer Grader",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = NexarvisWhiteText
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = NexarvisViolet.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, NexarvisViolet.copy(alpha = 0.45f))
                ) {
                    Text(
                        text = "Board & Vision",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = NexarvisCyan,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            // Top Workspace Switcher
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(NexarvisBg)
                    .border(1.dp, NexarvisBorder, RoundedCornerShape(14.dp))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                TeacherWorkspaceTabButton(
                    label = "Question Paper",
                    icon = Icons.Default.Assignment,
                    selected = activeWorkspace == 0,
                    onClick = { activeWorkspace = 0 },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("teacher_tab_paper_generator")
                )
                TeacherWorkspaceTabButton(
                    label = "Answer Grader",
                    icon = Icons.Default.FactCheck,
                    selected = activeWorkspace == 1,
                    onClick = { activeWorkspace = 1 },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("teacher_tab_answer_grader")
                )
            }

            if (activeWorkspace == 0) {
                QuestionPaperGeneratorWorkspace(
                    generatedPaper = generatedPaper,
                    onPaperGenerated = { generatedPaper = it },
                    onSendKeyToGrader = { keyText ->
                        officialAnswerKey = keyText
                        activeWorkspace = 1
                    }
                )
            } else {
                AnswerSheetGraderWorkspace(
                    aiRepository = aiRepository,
                    officialAnswerKey = officialAnswerKey,
                    onOfficialKeyChange = { officialAnswerKey = it },
                    lastGeneratedPaper = generatedPaper
                )
            }
        }
    }
}

@Composable
private fun TeacherWorkspaceTabButton(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(11.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(11.dp),
        color = if (selected) NexarvisPrimaryBlue else Color.Transparent
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) Color.White else NexarvisSecondaryText,
                modifier = Modifier.size(17.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                fontSize = 12.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = if (selected) Color.White else NexarvisSecondaryText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun QuestionPaperGeneratorWorkspace(
    generatedPaper: GeneratedQuestionPaper?,
    onPaperGenerated: (GeneratedQuestionPaper) -> Unit,
    onSendKeyToGrader: (String) -> Unit
) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    val scope = rememberCoroutineScope()

    var selectedClass by remember { mutableStateOf("Class 10 (SSLC / Board)") }
    var selectedSubject by remember { mutableStateOf("Mathematics") }
    var customSubject by remember { mutableStateOf("") }
    var chapterSyllabus by remember { mutableStateOf("Quadratic Equations, Triangles & Electricity") }
    var totalMarks by remember { mutableIntStateOf(40) }
    var difficulty by remember { mutableStateOf(TeacherDifficulty.BALANCED) }
    var mcqCount by remember { mutableIntStateOf(5) }
    var fillBlankCount by remember { mutableIntStateOf(5) }
    var shortAnswerCount by remember { mutableIntStateOf(5) }
    var longAnswerCount by remember { mutableIntStateOf(3) }

    var showAnswerKey by remember { mutableStateOf(false) }
    var statusBanner by remember { mutableStateOf<String?>(null) }
    var isExportingPdf by remember { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        // Class selector
        TeacherSectionLabel("CLASS / BOARD LEVEL")
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            TeacherModeEngine.CLASS_LEVELS.forEach { level ->
                TeacherSelectablePill(
                    label = level,
                    selected = selectedClass == level,
                    onClick = { selectedClass = level }
                )
            }
        }

        // Subject selector
        TeacherSectionLabel("SUBJECT")
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            TeacherModeEngine.SUBJECTS.forEach { subj ->
                TeacherSelectablePill(
                    label = subj,
                    selected = selectedSubject == subj,
                    accent = NexarvisViolet,
                    onClick = { selectedSubject = subj }
                )
            }
        }

        AnimatedVisibility(visible = selectedSubject == "Custom") {
            OutlinedTextField(
                value = customSubject,
                onValueChange = { customSubject = it },
                label = { Text("Enter Custom Subject", fontSize = 12.sp) },
                placeholder = { Text("e.g., Computer Science, Economics", fontSize = 12.sp) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("teacher_custom_subject_input"),
                colors = teacherTextFieldColors(),
                shape = RoundedCornerShape(12.dp)
            )
        }

        // Chapter / Syllabus Paste
        OutlinedTextField(
            value = chapterSyllabus,
            onValueChange = { chapterSyllabus = it },
            label = { Text("Chapter, Topic or Syllabus Outline", fontSize = 12.sp) },
            placeholder = { Text("Paste chapters, syllabus objectives, or key formulas...", fontSize = 12.sp) },
            minLines = 2,
            maxLines = 4,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("teacher_syllabus_input"),
            colors = teacherTextFieldColors(),
            shape = RoundedCornerShape(12.dp)
        )

        // Marks + Difficulty
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                TeacherSectionLabel("TOTAL MARKS")
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    TeacherModeEngine.TOTAL_MARKS_OPTIONS.forEach { marks ->
                        TeacherSelectablePill(
                            label = "$marks",
                            selected = totalMarks == marks,
                            accent = NexarvisCyan,
                            onClick = { totalMarks = marks }
                        )
                    }
                }
            }
            Column(modifier = Modifier.weight(1.3f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                TeacherSectionLabel("DIFFICULTY")
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    TeacherDifficulty.entries.forEach { diff ->
                        TeacherSelectablePill(
                            label = diff.label,
                            selected = difficulty == diff,
                            accent = NexarvisSuccess,
                            onClick = { difficulty = diff }
                        )
                    }
                }
            }
        }

        // Question Mix Steppers
        TeacherSectionLabel("QUESTION MIX COUNTS")
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(NexarvisSurfaceElevated)
                .border(1.dp, NexarvisBorder, RoundedCornerShape(14.dp))
                .padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                QuestionCountStepper(
                    label = "MCQs",
                    count = mcqCount,
                    onChange = { mcqCount = it.coerceIn(0, 20) },
                    modifier = Modifier.weight(1f)
                )
                QuestionCountStepper(
                    label = "Fill-Blanks",
                    count = fillBlankCount,
                    onChange = { fillBlankCount = it.coerceIn(0, 15) },
                    modifier = Modifier.weight(1f)
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                QuestionCountStepper(
                    label = "Short Ans",
                    count = shortAnswerCount,
                    onChange = { shortAnswerCount = it.coerceIn(0, 15) },
                    modifier = Modifier.weight(1f)
                )
                QuestionCountStepper(
                    label = "Long Ans",
                    count = longAnswerCount,
                    onChange = { longAnswerCount = it.coerceIn(0, 10) },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Generate CTA
        Button(
            onClick = {
                val config = TeacherPaperConfig(
                    classLevel = selectedClass,
                    subject = selectedSubject,
                    customSubject = customSubject,
                    chapterOrSyllabus = chapterSyllabus,
                    totalMarks = totalMarks,
                    difficulty = difficulty,
                    mcqCount = mcqCount,
                    fillBlankCount = fillBlankCount,
                    shortAnswerCount = shortAnswerCount,
                    longAnswerCount = longAnswerCount
                )
                val paper = TeacherModeEngine.generateQuestionPaper(config)
                onPaperGenerated(paper)
                statusBanner = "Generated ${paper.questions.size}-question ${paper.subject} paper (${paper.totalMarks} marks)."
            },
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .testTag("teacher_generate_paper_button"),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = NexarvisPrimaryBlue)
        ) {
            Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("Generate Question Paper", fontWeight = FontWeight.Bold, fontSize = 13.sp)
        }

        statusBanner?.let { msg ->
            Text(
                text = msg,
                fontSize = 11.sp,
                color = NexarvisSuccess,
                fontWeight = FontWeight.Medium
            )
        }

        // Formatted Question Paper Preview
        generatedPaper?.let { paper ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("teacher_generated_paper_preview"),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = NexarvisBg),
                border = BorderStroke(1.dp, NexarvisCyan.copy(alpha = 0.4f))
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = paper.schoolHeader,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = NexarvisCyan,
                            letterSpacing = 0.8.sp
                        )
                        Text(
                            text = paper.examTitle,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = NexarvisWhiteText
                        )
                        Text(
                            text = "${paper.classLevel} • Max Marks: ${paper.totalMarks} • Time: ${paper.durationLabel}",
                            fontSize = 11.sp,
                            color = NexarvisSecondaryText
                        )
                    }

                    // Show / Hide Answer Key Toggle
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(NexarvisSurfaceElevated)
                            .clickable { showAnswerKey = !showAnswerKey }
                            .padding(horizontal = 12.dp, vertical = 10.dp)
                            .testTag("teacher_toggle_answer_key_button"),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(
                                imageVector = if (showAnswerKey) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                contentDescription = "Toggle Answer Key",
                                tint = NexarvisCyan,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = if (showAnswerKey) "Hide Answer Key & Marking Scheme" else "Show Answer Key & Marking Scheme",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = NexarvisWhiteText
                            )
                        }
                        Text(
                            text = if (showAnswerKey) "ON" else "OFF",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (showAnswerKey) NexarvisSuccess else NexarvisMutedText
                        )
                    }

                    HorizontalDivider(color = NexarvisBorder)

                    // Section-wise questions preview (clean formatted list)
                    paper.questions.groupBy { it.section }.forEach { (sectionTitle, qs) ->
                        Text(
                            text = "$sectionTitle (${qs.sumOf { it.marks }}M)",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = NexarvisViolet
                        )
                        qs.forEach { q ->
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(NexarvisSurface)
                                    .padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "Q${q.number}. ${q.prompt}",
                                        fontSize = 12.sp,
                                        color = NexarvisWhiteText,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "[${q.marks}M]",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = NexarvisCyan
                                    )
                                }
                                if (q.options.isNotEmpty()) {
                                    q.options.forEachIndexed { idx, opt ->
                                        Text(
                                            text = "   (${('A' + idx)}) $opt",
                                            fontSize = 11.sp,
                                            color = NexarvisSecondaryText
                                        )
                                    }
                                }
                                AnimatedVisibility(visible = showAnswerKey) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(top = 4.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(NexarvisSuccess.copy(alpha = 0.1f))
                                            .border(1.dp, NexarvisSuccess.copy(alpha = 0.35f), RoundedCornerShape(8.dp))
                                            .padding(8.dp),
                                        verticalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        Text(
                                            text = "Key: ${q.answerKey}",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = NexarvisSuccess
                                        )
                                        Text(
                                            text = "Marking Scheme: ${q.markingScheme}",
                                            fontSize = 10.sp,
                                            color = NexarvisSecondaryText
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Action Buttons: Save PDF, Copy Text, Send Key to Grader
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                if (!isExportingPdf) {
                                    isExportingPdf = true
                                    scope.launch {
                                        val res = TeacherModeEngine.exportQuestionPaperPdfLocally(
                                            context = context,
                                            paper = paper,
                                            includeAnswerKey = showAnswerKey
                                        )
                                        isExportingPdf = false
                                        statusBanner = res.fold(
                                            onSuccess = { "Saved PDF locally: ${it.displayPath}" },
                                            onFailure = { "PDF export failed: ${it.message}" }
                                        )
                                    }
                                }
                            },
                            enabled = !isExportingPdf,
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("teacher_export_pdf_button"),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = NexarvisViolet)
                        ) {
                            Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (isExportingPdf) "Saving..." else "Print / Save PDF", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }

                        OutlinedButton(
                            onClick = {
                                clipboardManager.setText(
                                    AnnotatedString(paper.formatQuestionPaperText(includeAnswerKey = showAnswerKey))
                                )
                                statusBanner = "Question paper copied to clipboard."
                            },
                            modifier = Modifier
                                .weight(0.9f)
                                .heightIn(min = 48.dp)
                                .testTag("teacher_copy_paper_button"),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, NexarvisCyan.copy(alpha = 0.5f))
                        ) {
                            Icon(Icons.Default.ContentCopy, contentDescription = null, tint = NexarvisCyan, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(5.dp))
                            Text("Copy Text", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = NexarvisCyan)
                        }
                    }

                    OutlinedButton(
                        onClick = { onSendKeyToGrader(paper.formatAnswerKeyOnlyText()) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("teacher_send_key_to_grader_button"),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, NexarvisSuccess.copy(alpha = 0.5f))
                    ) {
                        Icon(Icons.Default.FactCheck, contentDescription = null, tint = NexarvisSuccess, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Load Official Answer Key into AI Grader", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = NexarvisSuccess)
                    }
                }
            }
        }
    }
}

@Composable
private fun AnswerSheetGraderWorkspace(
    aiRepository: AiRepository?,
    officialAnswerKey: String,
    onOfficialKeyChange: (String) -> Unit,
    lastGeneratedPaper: GeneratedQuestionPaper?
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var studentAnswerText by remember { mutableStateOf(SAMPLE_STUDENT_SHEET) }
    var selectedImageUri by remember { mutableStateOf<Uri?>(null) }

    var deductSpelling by remember { mutableStateOf(true) }
    var spellingPenalty by remember { mutableDoubleStateOf(0.5) }
    var allowPartialCredit by remember { mutableStateOf(true) }
    var strictness by remember { mutableStateOf(GradingStrictness.STANDARD) }

    var isGrading by remember { mutableStateOf(false) }
    var gradeResult by remember { mutableStateOf<AnswerSheetGradeResult?>(null) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            selectedImageUri = uri
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        // Quick Key Loaders
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            TeacherSelectablePill(
                label = "Load Sample Key",
                selected = false,
                accent = NexarvisCyan,
                onClick = {
                    onOfficialKeyChange(SAMPLE_OFFICIAL_KEY)
                    studentAnswerText = SAMPLE_STUDENT_SHEET
                }
            )
            if (lastGeneratedPaper != null) {
                TeacherSelectablePill(
                    label = "Use Generated Paper Key",
                    selected = true,
                    accent = NexarvisSuccess,
                    onClick = { onOfficialKeyChange(lastGeneratedPaper.formatAnswerKeyOnlyText()) }
                )
            }
        }

        // Official Answer Key input
        OutlinedTextField(
            value = officialAnswerKey,
            onValueChange = onOfficialKeyChange,
            label = { Text("Official Answer Key & Marking Scheme", fontSize = 12.sp) },
            placeholder = { Text("Q1 [4m]: Expected answer / rubric keywords...", fontSize = 12.sp) },
            minLines = 3,
            maxLines = 6,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("teacher_official_key_input"),
            colors = teacherTextFieldColors(),
            shape = RoundedCornerShape(12.dp)
        )

        // Handwritten Photo Upload (Zero-Permission Android Photo Picker)
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = NexarvisSurfaceElevated),
            border = BorderStroke(1.dp, if (selectedImageUri != null) NexarvisSuccess else NexarvisBorder)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (selectedImageUri != null) "Handwritten Sheet Attached" else "Handwritten Answer Sheet Photo",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (selectedImageUri != null) NexarvisSuccess else NexarvisWhiteText
                    )
                    Text(
                        text = if (selectedImageUri != null) {
                            "Ready for NEXORA Vision handwriting analysis"
                        } else {
                            "Zero-permission Photo Picker • Scans handwritten pages"
                        },
                        fontSize = 10.sp,
                        color = NexarvisSecondaryText
                    )
                }

                if (selectedImageUri != null) {
                    IconButton(
                        onClick = { selectedImageUri = null },
                        modifier = Modifier.testTag("teacher_clear_photo_button")
                    ) {
                        Icon(Icons.Default.Close, contentDescription = "Remove Photo", tint = NexarvisError)
                    }
                }

                OutlinedButton(
                    onClick = {
                        photoPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("teacher_upload_handwritten_photo_button"),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, NexarvisCyan.copy(alpha = 0.6f))
                ) {
                    Icon(Icons.Default.PhotoCamera, contentDescription = null, tint = NexarvisCyan, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (selectedImageUri != null) "Change" else "Upload Photo", fontSize = 11.sp, color = NexarvisCyan, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Student Answer Text input
        OutlinedTextField(
            value = studentAnswerText,
            onValueChange = { studentAnswerText = it },
            label = { Text("Student Answer Sheet (Typed or Pasted Text)", fontSize = 12.sp) },
            placeholder = { Text("Q1: Student response...\nQ2: Student response...", fontSize = 12.sp) },
            minLines = 3,
            maxLines = 6,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("teacher_student_answers_input"),
            colors = teacherTextFieldColors(),
            shape = RoundedCornerShape(12.dp)
        )

        // Customizable Grading Rules Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = NexarvisSurfaceElevated),
            border = BorderStroke(1.dp, NexarvisBorder)
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                TeacherSectionLabel("CUSTOMIZABLE GRADING RULES")

                // Rule 1: Deduct spelling & grammar mistakes
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Deduct marks for spelling & grammar mistakes",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = NexarvisWhiteText
                        )
                        Text(
                            text = "Automatically flags typos and repeated-word grammar errors",
                            fontSize = 10.sp,
                            color = NexarvisSecondaryText
                        )
                    }
                    Switch(
                        checked = deductSpelling,
                        onCheckedChange = { deductSpelling = it },
                        modifier = Modifier.testTag("teacher_spelling_deduction_switch"),
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = NexarvisPrimaryBlue
                        )
                    )
                }

                AnimatedVisibility(visible = deductSpelling) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("Penalty / mistake:", fontSize = 11.sp, color = NexarvisSecondaryText)
                        listOf(0.25, 0.5, 1.0).forEach { pen ->
                            TeacherSelectablePill(
                                label = "-$pen",
                                selected = spellingPenalty == pen,
                                accent = NexarvisWarning,
                                onClick = { spellingPenalty = pen }
                            )
                        }
                    }
                }

                HorizontalDivider(color = NexarvisBorder)

                // Rule 2: Allow partial credit
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Allow partial credit for correct steps/concepts",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = NexarvisWhiteText
                        )
                        Text(
                            text = "Awards stepwise marks when core method is present",
                            fontSize = 10.sp,
                            color = NexarvisSecondaryText
                        )
                    }
                    Switch(
                        checked = allowPartialCredit,
                        onCheckedChange = { allowPartialCredit = it },
                        modifier = Modifier.testTag("teacher_partial_credit_switch"),
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = NexarvisSuccess
                        )
                    )
                }

                HorizontalDivider(color = NexarvisBorder)

                // Rule 3: Strictness selector
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Evaluation Strictness",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = NexarvisWhiteText
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        GradingStrictness.entries.forEach { level ->
                            TeacherSelectablePill(
                                label = level.label,
                                selected = strictness == level,
                                accent = NexarvisViolet,
                                onClick = { strictness = level },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }

        // Grade CTA
        Button(
            onClick = {
                if (!isGrading) {
                    isGrading = true
                    scope.launch {
                        val rules = GradingRulesConfig(
                            deductSpellingGrammar = deductSpelling,
                            spellingPenaltyPerError = spellingPenalty,
                            allowPartialCredit = allowPartialCredit,
                            strictness = strictness
                        )
                        gradeResult = TeacherModeEngine.gradeAnswerSheetWithAi(
                            context = context,
                            aiRepository = aiRepository,
                            officialAnswerKey = officialAnswerKey,
                            studentText = studentAnswerText,
                            studentImageUri = selectedImageUri,
                            rules = rules
                        )
                        isGrading = false
                    }
                }
            },
            enabled = !isGrading && officialAnswerKey.isNotBlank() && (studentAnswerText.isNotBlank() || selectedImageUri != null),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .testTag("teacher_grade_sheet_button"),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = NexarvisSuccess)
        ) {
            if (isGrading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(18.dp),
                    color = NexarvisBg,
                    strokeWidth = 2.dp
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Evaluating Sheet...", fontWeight = FontWeight.Bold, color = NexarvisBg)
            } else {
                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = NexarvisBg, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Grade Answer Sheet", fontWeight = FontWeight.Bold, color = NexarvisBg)
            }
        }

        // Grading Output Card
        gradeResult?.let { result ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("teacher_grading_output_card"),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = NexarvisBg),
                border = BorderStroke(1.dp, NexarvisSuccess.copy(alpha = 0.5f))
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Total Score & Percentage Hero
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "EVALUATION SCORECARD",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = NexarvisCyan,
                                letterSpacing = 0.8.sp
                            )
                            Text(
                                text = "${TeacherModeEngine.formatHalf(result.totalAwarded)} / ${TeacherModeEngine.formatHalf(result.totalMax)} Marks",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = NexarvisWhiteText
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (result.percentage >= 75) NexarvisSuccess.copy(alpha = 0.18f) else NexarvisWarning.copy(alpha = 0.18f),
                            border = BorderStroke(1.dp, if (result.percentage >= 75) NexarvisSuccess else NexarvisWarning)
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "${result.percentage}%",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (result.percentage >= 75) NexarvisSuccess else NexarvisWarning
                                )
                                Text(
                                    text = "Grade ${result.gradeLetter}",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = NexarvisWhiteText
                                )
                            }
                        }
                    }

                    Text(
                        text = result.overallSummary,
                        fontSize = 11.sp,
                        color = NexarvisSecondaryText
                    )

                    if (result.spellingErrorCount > 0) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = NexarvisWarning.copy(alpha = 0.12f),
                            border = BorderStroke(1.dp, NexarvisWarning.copy(alpha = 0.4f))
                        ) {
                            Text(
                                text = "Spelling & Grammar Check: ${result.spellingErrorCount} issue(s) flagged • -${TeacherModeEngine.formatHalf(result.totalSpellingPenalty)} marks deducted",
                                fontSize = 11.sp,
                                color = NexarvisWarning,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }

                    HorizontalDivider(color = NexarvisBorder)

                    // Question-by-Question Breakdown Table
                    Text(
                        text = "QUESTION-BY-QUESTION BREAKDOWN",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = NexarvisCyan,
                        letterSpacing = 0.6.sp
                    )
                    result.breakdown.forEach { item ->
                        val statusColor = when (item.status) {
                            "Full" -> NexarvisSuccess
                            "Partial" -> NexarvisWarning
                            else -> NexarvisError
                        }
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(NexarvisSurface)
                                .border(1.dp, NexarvisBorder, RoundedCornerShape(10.dp))
                                .padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Question ${item.questionNo}",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = NexarvisWhiteText
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = statusColor.copy(alpha = 0.16f)
                                    ) {
                                        Text(
                                            text = item.status,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = statusColor,
                                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                        )
                                    }
                                    Text(
                                        text = "${TeacherModeEngine.formatHalf(item.awardedMarks)} / ${TeacherModeEngine.formatHalf(item.maxMarks)}",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontFamily = FontFamily.Monospace,
                                        color = statusColor
                                    )
                                }
                            }
                            Text(
                                text = item.feedback,
                                fontSize = 11.sp,
                                color = NexarvisSecondaryText
                            )
                        }
                    }

                    // NEXORA Vision / AI Detailed Evaluation Notes (when online AI responded)
                    result.aiVisionNotes?.takeIf { it.isNotBlank() }?.let { notes ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = NexarvisSurfaceElevated),
                            border = BorderStroke(1.dp, NexarvisViolet.copy(alpha = 0.45f))
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "NEXORA VISION & AI EXAMINER NOTES",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = NexarvisViolet,
                                    letterSpacing = 0.6.sp
                                )
                                Text(
                                    text = notes,
                                    fontSize = 12.sp,
                                    color = NexarvisWhiteText,
                                    lineHeight = 17.sp
                                )
                            }
                        }
                    }

                    // Ink-Friendly Print / Save Graded Report PDF
                    var gradedPdfStatus by remember(result) { mutableStateOf<String?>(null) }
                    OutlinedButton(
                        onClick = {
                            scope.launch {
                                val exportRes = TeacherModeEngine.exportGradedReportPdfLocally(context, result)
                                gradedPdfStatus = exportRes.fold(
                                    onSuccess = { "Saved ink-friendly PDF: ${it.displayPath}" },
                                    onFailure = { "Export failed: ${it.message}" }
                                )
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("teacher_export_graded_pdf_button"),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, NexarvisCyan.copy(alpha = 0.6f))
                    ) {
                        Icon(Icons.Default.PictureAsPdf, contentDescription = null, tint = NexarvisCyan, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Print / Save Graded Report PDF", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = NexarvisCyan)
                    }
                    gradedPdfStatus?.let { msg ->
                        Text(msg, fontSize = 11.sp, color = NexarvisSuccess, fontWeight = FontWeight.Medium)
                    }
                }
            }
        }
    }
}

@Composable
private fun TeacherSectionLabel(text: String) {
    Text(
        text = text,
        fontSize = 10.sp,
        fontWeight = FontWeight.ExtraBold,
        color = NexarvisMutedText,
        letterSpacing = 0.7.sp
    )
}

@Composable
private fun TeacherSelectablePill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    accent: Color = NexarvisPrimaryBlue,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .heightIn(min = 38.dp)
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(10.dp),
        color = if (selected) accent.copy(alpha = 0.22f) else NexarvisSurfaceElevated,
        border = BorderStroke(1.dp, if (selected) accent else NexarvisBorder)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
        ) {
            Text(
                text = label,
                fontSize = 11.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = if (selected) NexarvisWhiteText else NexarvisSecondaryText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun QuestionCountStepper(
    label: String,
    count: Int,
    onChange: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(NexarvisBg)
            .border(1.dp, NexarvisBorder, RoundedCornerShape(10.dp))
            .padding(horizontal = 8.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            color = NexarvisSecondaryText,
            maxLines = 1
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .clickable { onChange(count - 1) },
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Remove, contentDescription = "Decrease $label", tint = NexarvisCyan, modifier = Modifier.size(16.dp))
            }
            Text(
                text = count.toString(),
                fontSize = 13.sp,
                fontWeight = FontWeight.ExtraBold,
                fontFamily = FontFamily.Monospace,
                color = NexarvisWhiteText,
                modifier = Modifier.padding(horizontal = 4.dp)
            )
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .clickable { onChange(count + 1) },
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Add, contentDescription = "Increase $label", tint = NexarvisCyan, modifier = Modifier.size(16.dp))
            }
        }
    }
}

@Composable
private fun teacherTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedTextColor = NexarvisWhiteText,
    unfocusedTextColor = NexarvisWhiteText,
    focusedBorderColor = NexarvisCyan,
    unfocusedBorderColor = NexarvisBorder,
    focusedLabelColor = NexarvisCyan,
    unfocusedLabelColor = NexarvisMutedText,
    cursorColor = NexarvisCyan,
    focusedContainerColor = NexarvisBg,
    unfocusedContainerColor = NexarvisBg
)
