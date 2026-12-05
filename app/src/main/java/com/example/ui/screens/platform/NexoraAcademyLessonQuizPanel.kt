package com.example.ui.screens.platform

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.HelpOutline
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.Nexarvis3DBevelBorderGradient
import com.example.ui.theme.Nexarvis3DCardSurfaceGradient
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
import com.example.ui.theme.NexarvisWhiteText
import com.example.ui.theme.SpaceGroteskFontFamily

/**
 * Interactive After-Lesson Quiz & Question-and-Answer Panel rendered right after every
 * chapter in NEXORA Academy.
 */
@Composable
fun AcademyLessonQuizAndQaPanel(
    book: AcademyBook,
    chapter: AcademyChapter,
    hasNextChapter: Boolean,
    onAdvanceToNextChapter: () -> Unit,
    modifier: Modifier = Modifier
) {
    val quizQuestions = remember(book.key, chapter.number) {
        NexoraAcademyCatalog.lessonQuizFor(book, chapter)
    }
    val qaItems = remember(book.key, chapter.number) {
        NexoraAcademyCatalog.lessonQaFor(book, chapter)
    }

    var activeTab by remember(book.key, chapter.number) { mutableIntStateOf(0) } // 0 = Quiz, 1 = Q&A
    val mcqAnswers = remember(book.key, chapter.number) { mutableStateMapOf<Int, Int>() }
    val numericAnswers = remember(book.key, chapter.number) { mutableStateMapOf<Int, String>() }
    var submitted by remember(book.key, chapter.number) { mutableStateOf(false) }

    val expandedQa = remember(book.key, chapter.number) { mutableStateMapOf<Int, Boolean>() }
    var allRevealed by remember(book.key, chapter.number) { mutableStateOf(false) }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("academy_lesson_quiz_qa_panel"),
        shape = RoundedCornerShape(18.dp),
        color = NexarvisSurface,
        border = BorderStroke(1.2.dp, Nexarvis3DBevelBorderGradient)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Nexarvis3DCardSurfaceGradient)
                .animateContentSize(animationSpec = tween(200, easing = FastOutSlowInEasing))
        ) {
            // Header + Segmented Toggle (Lesson Quiz | Lesson Q&A)
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "AFTER-LESSON PRACTICE · CH ${chapter.number}",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = NexarvisCyan
                        )
                        Text(
                            text = "Lesson Quiz & Q&A",
                            fontFamily = SpaceGroteskFontFamily,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = NexarvisWhiteText
                        )
                    }
                    Text(
                        text = "${quizQuestions.size} Quiz · ${qaItems.size} Q&A",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 11.sp,
                        color = NexarvisSecondaryText
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (activeTab == 0) NexarvisPrimaryBlue else NexarvisSurfaceElevated,
                        border = BorderStroke(1.dp, if (activeTab == 0) NexarvisCyan else NexarvisBorder),
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { activeTab = 0 }
                            .testTag("lesson_tab_quiz")
                    ) {
                        Row(
                            modifier = Modifier.padding(vertical = 10.dp, horizontal = 12.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.Quiz, contentDescription = null, tint = if (activeTab == 0) Color.White else NexarvisCyan, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Lesson Quiz", fontFamily = InterFontFamily, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = if (activeTab == 0) Color.White else NexarvisSecondaryText)
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (activeTab == 1) NexarvisPrimaryBlue else NexarvisSurfaceElevated,
                        border = BorderStroke(1.dp, if (activeTab == 1) NexarvisCyan else NexarvisBorder),
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { activeTab = 1 }
                            .testTag("lesson_tab_qa")
                    ) {
                        Row(
                            modifier = Modifier.padding(vertical = 10.dp, horizontal = 12.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.HelpOutline, contentDescription = null, tint = if (activeTab == 1) Color.White else NexarvisCyan, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Lesson Q&A", fontFamily = InterFontFamily, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = if (activeTab == 1) Color.White else NexarvisSecondaryText)
                        }
                    }
                }
            }

            HorizontalDivider(thickness = 1.dp, color = NexarvisBorder)

            if (activeTab == 0) {
                // ==================== LESSON QUIZ ====================
                val correctCount = quizQuestions.indices.count { i ->
                    NexoraAcademyCatalog.isQuestionCorrect(quizQuestions[i], mcqAnswers[i], numericAnswers[i])
                }
                val scorePct = if (quizQuestions.isNotEmpty()) (correctCount * 100) / quizQuestions.size else 0

                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    if (submitted) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (scorePct >= 66) Color(0xFF0A2B2B) else Color(0xFF2E1422),
                            border = BorderStroke(1.dp, if (scorePct >= 66) NexarvisSuccess else NexarvisError),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        Icons.Rounded.CheckCircle,
                                        contentDescription = null,
                                        tint = if (scorePct >= 66) NexarvisSuccess else NexarvisError,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Text(
                                        text = "Lesson Score: $correctCount/${quizQuestions.size} ($scorePct%)",
                                        fontFamily = SpaceGroteskFontFamily,
                                        fontSize = 14.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = NexarvisWhiteText
                                    )
                                }
                            }
                        }
                    }

                    quizQuestions.forEachIndexed { qIdx, q ->
                        val isCorrect = NexoraAcademyCatalog.isQuestionCorrect(q, mcqAnswers[qIdx], numericAnswers[qIdx])
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "Question ${qIdx + 1}",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = NexarvisCyan
                            )
                            Text(
                                text = q.prompt,
                                fontFamily = InterFontFamily,
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.Medium,
                                color = NexarvisWhiteText,
                                lineHeight = 19.sp
                            )

                            if (q.numericAnswer != null) {
                                OutlinedTextField(
                                    value = numericAnswers[qIdx].orEmpty(),
                                    onValueChange = { if (!submitted) numericAnswers[qIdx] = it },
                                    label = {
                                        Text(
                                            text = if (q.numericUnit.isNotBlank()) "Enter numeric answer (${q.numericUnit})" else "Enter numeric answer",
                                            color = NexarvisSecondaryText
                                        )
                                    },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = NexarvisCyan,
                                        unfocusedBorderColor = NexarvisBorder,
                                        focusedContainerColor = NexarvisBg,
                                        unfocusedContainerColor = NexarvisBg,
                                        focusedTextColor = NexarvisWhiteText,
                                        unfocusedTextColor = NexarvisWhiteText
                                    ),
                                    modifier = Modifier.fillMaxWidth()
                                )
                            } else {
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    q.options.forEachIndexed { optIdx, optText ->
                                        val isSelected = mcqAnswers[qIdx] == optIdx
                                        val borderColor = when {
                                            submitted && optIdx == q.correctIndex -> NexarvisSuccess
                                            submitted && isSelected && optIdx != q.correctIndex -> NexarvisError
                                            isSelected -> NexarvisCyan
                                            else -> NexarvisBorder
                                        }
                                        val fillColor = when {
                                            submitted && optIdx == q.correctIndex -> Color(0xFF0A2B2B)
                                            submitted && isSelected && optIdx != q.correctIndex -> Color(0xFF2E1422)
                                            isSelected -> NexarvisSurfaceElevated
                                            else -> NexarvisBg
                                        }
                                        Surface(
                                            shape = RoundedCornerShape(10.dp),
                                            color = fillColor,
                                            border = BorderStroke(1.dp, borderColor),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(10.dp))
                                                .clickable(enabled = !submitted) { mcqAnswers[qIdx] = optIdx }
                                        ) {
                                            Text(
                                                text = "${('A' + optIdx)}. $optText",
                                                fontFamily = InterFontFamily,
                                                fontSize = 13.sp,
                                                color = NexarvisWhiteText,
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                                            )
                                        }
                                    }
                                }
                            }

                            if (submitted) {
                                Text(
                                    text = (if (isCorrect) "Correct — " else "Solution — ") + q.workedSolution,
                                    fontFamily = InterFontFamily,
                                    fontSize = 12.sp,
                                    color = if (isCorrect) NexarvisSuccess else NexarvisSecondaryText,
                                    lineHeight = 17.sp
                                )
                            }
                        }

                        if (qIdx < quizQuestions.lastIndex) {
                            HorizontalDivider(thickness = 1.dp, color = NexarvisBorder)
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (!submitted) {
                            Button(
                                onClick = { submitted = true },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = NexarvisPrimaryBlue, contentColor = Color.White),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("lesson_quiz_submit_btn")
                            ) {
                                Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Check Lesson Quiz", fontWeight = FontWeight.Bold)
                            }
                        } else {
                            OutlinedButton(
                                onClick = {
                                    mcqAnswers.clear()
                                    numericAnswers.clear()
                                    submitted = false
                                },
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, NexarvisBorder),
                                modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                            ) {
                                Icon(Icons.Rounded.Refresh, contentDescription = null, tint = NexarvisCyan, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Retry", color = NexarvisWhiteText, fontSize = 13.sp)
                            }
                            if (hasNextChapter) {
                                Button(
                                    onClick = onAdvanceToNextChapter,
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = NexarvisPrimaryBlue, contentColor = Color.White),
                                    modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                                ) {
                                    Text("Next Lesson", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }
                }
            } else {
                // ==================== LESSON Q&A ====================
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Tap any question to reveal model answer",
                            fontFamily = InterFontFamily,
                            fontSize = 12.sp,
                            color = NexarvisSecondaryText
                        )
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable {
                                    val next = !allRevealed
                                    allRevealed = next
                                    qaItems.indices.forEach { expandedQa[it] = next }
                                }
                                .padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = if (allRevealed) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                contentDescription = null,
                                tint = NexarvisCyan,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = if (allRevealed) "Hide all" else "Reveal all",
                                fontFamily = InterFontFamily,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = NexarvisCyan
                            )
                        }
                    }

                    HorizontalDivider(thickness = 1.dp, color = NexarvisBorder)

                    qaItems.forEachIndexed { idx, qa ->
                        val isOpen = expandedQa[idx] == true
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { expandedQa[idx] = !isOpen }
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = qa.question,
                                    fontFamily = SpaceGroteskFontFamily,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = NexarvisWhiteText,
                                    modifier = Modifier.weight(1f)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Icon(
                                    imageVector = if (isOpen) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                    contentDescription = if (isOpen) "Collapse answer" else "Reveal answer",
                                    tint = NexarvisCyan,
                                    modifier = Modifier.size(20.dp)
                                )
                            }

                            if (isOpen) {
                                Text(
                                    text = qa.answer,
                                    fontFamily = InterFontFamily,
                                    fontSize = 13.sp,
                                    lineHeight = 19.sp,
                                    color = NexarvisWhiteText.copy(alpha = 0.92f)
                                )
                                Text(
                                    text = "Key Takeaway: ${qa.keyTakeaway}",
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 11.sp,
                                    color = NexarvisCyan,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(NexarvisBg)
                                        .padding(10.dp)
                                )
                            }
                        }
                        if (idx < qaItems.lastIndex) {
                            HorizontalDivider(thickness = 1.dp, color = NexarvisBorder)
                        }
                    }
                }
            }
        }
    }
}
