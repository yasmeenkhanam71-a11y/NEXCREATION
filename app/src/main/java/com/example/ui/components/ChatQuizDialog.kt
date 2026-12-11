package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.model.GeneratedQuiz
import com.example.ui.theme.DarkBackground
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.DarkSurfaceVariant
import com.example.ui.theme.FuturisticCyanAccent
import com.example.ui.theme.FuturisticGoldDark
import com.example.ui.theme.FuturisticGoldLight
import com.example.ui.theme.FuturisticGoldPrimary
import kotlinx.coroutines.delay

@Composable
fun ChatQuizDialog(
    isGenerating: Boolean,
    quiz: GeneratedQuiz?,
    savedQuizzes: List<GeneratedQuiz>,
    onGenerateNewQuiz: () -> Unit,
    onSelectSavedQuiz: (GeneratedQuiz) -> Unit,
    onRecordQuizResult: (quizId: Long, score: Int, total: Int) -> Unit,
    onDismiss: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) } // 0: Active Quiz, 1: Quiz History
    var currentQuestionIndex by remember { mutableIntStateOf(0) }
    val userAnswers = remember { mutableStateMapOf<Int, Int>() } // questionIndex -> selectedOptionIndex
    var isSubmitted by remember { mutableStateOf(false) }
    var instantFeedbackMode by remember { mutableStateOf(true) }
    var isVoiceModeEnabled by remember { mutableStateOf(false) }
    var expandedReviewIndex by remember { mutableStateOf<Int?>(null) }
    var secondsElapsed by remember { mutableIntStateOf(0) }

    // Timer during active quiz
    LaunchedEffect(isGenerating, isSubmitted, quiz) {
        if (!isGenerating && !isSubmitted && quiz != null) {
            while (true) {
                delay(1000)
                secondsElapsed++
            }
        }
    }

    // Reset state when a new quiz is loaded
    LaunchedEffect(quiz) {
        currentQuestionIndex = 0
        userAnswers.clear()
        isSubmitted = false
        secondsElapsed = 0
        expandedReviewIndex = null
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .background(DarkBackground),
            color = DarkBackground
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                // Top Header Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    Brush.linearGradient(
                                        listOf(FuturisticGoldPrimary, FuturisticGoldDark)
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Quiz,
                                contentDescription = "Quiz Logo",
                                tint = Color.Black,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "AI Reinforcement Quiz",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 17.sp,
                                    color = Color.White
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(FuturisticGoldPrimary.copy(alpha = 0.2f))
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = "NEXORA MCQ",
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = FuturisticGoldLight
                                    )
                                }
                            }
                            Text(
                                text = quiz?.title ?: "Personalized knowledge check from your chat",
                                style = MaterialTheme.typography.bodySmall,
                                fontSize = 11.sp,
                                color = Color.Gray,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("close_quiz_dialog")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close",
                            tint = Color.LightGray
                        )
                    }
                }

                // Tabs: Current Quiz vs Saved History
                TabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = DarkSurface,
                    contentColor = FuturisticGoldPrimary,
                    indicator = { tabPositions ->
                        TabRowDefaults.SecondaryIndicator(
                            Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                            color = FuturisticGoldPrimary,
                            height = 3.dp
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                ) {
                    Tab(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        text = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.School, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Active Quiz", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                            }
                        }
                    )
                    Tab(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        text = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.History, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Quiz History (${savedQuizzes.size})", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                            }
                        }
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Content Area
                when (selectedTab) {
                    0 -> {
                        // Active Quiz Tab
                        if (isGenerating) {
                            QuizGenerationLoadingView()
                        } else if (quiz == null || quiz.questions.isEmpty()) {
                            QuizEmptyStateView(
                                onGenerate = onGenerateNewQuiz
                            )
                        } else if (isSubmitted) {
                            // Quiz Completed / Evaluation View
                            val score = quiz.questions.mapIndexed { idx, q ->
                                if (userAnswers[idx] == q.correctIndex) 1 else 0
                            }.sum()
                            val total = quiz.questions.size
                            val percentage = if (total > 0) (score * 100) / total else 0

                            QuizResultsView(
                                quiz = quiz,
                                score = score,
                                total = total,
                                percentage = percentage,
                                timeSpentSeconds = secondsElapsed,
                                userAnswers = userAnswers,
                                expandedReviewIndex = expandedReviewIndex,
                                onToggleReview = { idx ->
                                    expandedReviewIndex = if (expandedReviewIndex == idx) null else idx
                                },
                                onRetake = {
                                    userAnswers.clear()
                                    isSubmitted = false
                                    currentQuestionIndex = 0
                                    secondsElapsed = 0
                                },
                                onGenerateNew = onGenerateNewQuiz
                            )
                        } else {
                            // Active Question Player View
                            ActiveQuizPlayerView(
                                quiz = quiz,
                                currentIndex = currentQuestionIndex,
                                totalQuestions = quiz.questions.size,
                                userAnswers = userAnswers,
                                instantFeedbackMode = instantFeedbackMode,
                                isVoiceModeEnabled = isVoiceModeEnabled,
                                secondsElapsed = secondsElapsed,
                                onToggleInstantFeedback = { instantFeedbackMode = !instantFeedbackMode },
                                onToggleVoiceMode = { isVoiceModeEnabled = it },
                                onSelectOption = { questionIdx, optionIdx ->
                                    userAnswers[questionIdx] = optionIdx
                                },
                                onPreviousQuestion = {
                                    if (currentQuestionIndex > 0) currentQuestionIndex--
                                },
                                onNextQuestion = {
                                    if (currentQuestionIndex < quiz.questions.size - 1) {
                                        currentQuestionIndex++
                                    }
                                },
                                onRetakeQuiz = {
                                    userAnswers.clear()
                                    isSubmitted = false
                                    currentQuestionIndex = 0
                                    secondsElapsed = 0
                                },
                                onFinishQuiz = {
                                    isSubmitted = true
                                    val score = quiz.questions.mapIndexed { idx, q ->
                                        if (userAnswers[idx] == q.correctIndex) 1 else 0
                                    }.sum()
                                    onRecordQuizResult(quiz.localId, score, quiz.questions.size)
                                }
                            )
                        }
                    }
                    1 -> {
                        // History Tab
                        QuizHistoryListView(
                            savedQuizzes = savedQuizzes,
                            onSelectQuiz = { selected ->
                                onSelectSavedQuiz(selected)
                                selectedTab = 0
                            },
                            onGenerateNew = {
                                onGenerateNewQuiz()
                                selectedTab = 0
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun QuizGenerationLoadingView() {
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 0.95f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scale"
    )

    var loadingStep by remember { mutableIntStateOf(0) }

    LaunchedEffect(Unit) {
        while (true) {
            delay(1300)
            loadingStep = (loadingStep + 1) % 5
        }
    }

    val loadingMessages = listOf(
        "Analyzing recent chat conversation...",
        "Synthesizing core learning concepts & definitions...",
        "Formulating high-impact multiple choice questions...",
        "Validating answer choices & rationales...",
        "Assembling your personalized knowledge check..."
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = DarkSurface),
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.dp, FuturisticGoldPrimary.copy(alpha = 0.3f))
        ) {
            Column(
                modifier = Modifier
                    .padding(32.dp)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(90.dp)
                        .scale(pulseScale)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                listOf(
                                    FuturisticGoldPrimary.copy(alpha = 0.35f),
                                    Color.Transparent
                                )
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Psychology,
                        contentDescription = "AI Thinking",
                        tint = FuturisticGoldPrimary,
                        modifier = Modifier.size(48.dp)
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                Text(
                    text = "Generating Quiz from Chat",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = Color.White
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = loadingMessages[loadingStep],
                    fontSize = 13.sp,
                    color = FuturisticGoldLight,
                    textAlign = TextAlign.Center,
                    minLines = 2
                )

                Spacer(modifier = Modifier.height(24.dp))

                LinearProgressIndicator(
                    modifier = Modifier
                        .fillMaxWidth(0.7f)
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp)),
                    color = FuturisticGoldPrimary,
                    trackColor = Color.DarkGray
                )
            }
        }
    }
}

@Composable
fun QuizEmptyStateView(
    onGenerate: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = DarkSurface),
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.dp, Color.DarkGray.copy(alpha = 0.4f))
        ) {
            Column(
                modifier = Modifier.padding(28.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Default.Lightbulb,
                    contentDescription = null,
                    tint = FuturisticGoldPrimary,
                    modifier = Modifier.size(54.dp)
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Ready to Test Your Learning?",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = Color.White
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Automatically scan your recent conversation with NEXORA AI to produce an interactive 5-question multiple-choice quiz with explanations.",
                    fontSize = 13.sp,
                    color = Color.LightGray,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = onGenerate,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("generate_quiz_empty_button"),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = FuturisticGoldPrimary,
                        contentColor = Color.Black
                    )
                ) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Generate Quiz from Chat", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
            }
        }
    }
}

@Composable
fun ActiveQuizPlayerView(
    quiz: GeneratedQuiz,
    currentIndex: Int,
    totalQuestions: Int,
    userAnswers: Map<Int, Int>,
    instantFeedbackMode: Boolean,
    isVoiceModeEnabled: Boolean,
    secondsElapsed: Int,
    onToggleInstantFeedback: () -> Unit,
    onToggleVoiceMode: (Boolean) -> Unit,
    onSelectOption: (questionIndex: Int, optionIndex: Int) -> Unit,
    onPreviousQuestion: () -> Unit,
    onNextQuestion: () -> Unit,
    onRetakeQuiz: () -> Unit,
    onFinishQuiz: () -> Unit
) {
    val question = quiz.questions.getOrNull(currentIndex) ?: return
    val selectedOptionIndex = userAnswers[currentIndex]
    val isAnswered = selectedOptionIndex != null
    val isOptionCorrect = selectedOptionIndex == question.correctIndex

    val progress = (currentIndex + 1).toFloat() / totalQuestions.toFloat()
    val animatedProgress by animateFloatAsState(targetValue = progress, label = "progress")

    val minutes = secondsElapsed / 60
    val seconds = secondsElapsed % 60
    val timerString = String.format("%02d:%02d", minutes, seconds)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Hands-Free Voice-Controlled Quiz Bar
        item {
            VoiceQuizControlBar(
                activeQuestion = VoiceQuizQuestionSnapshot(
                    questionIndex = currentIndex,
                    totalQuestions = totalQuestions,
                    prompt = question.question,
                    options = question.options
                ),
                isQuizSubmitted = false,
                isVoiceModeEnabled = isVoiceModeEnabled,
                onToggleVoiceMode = onToggleVoiceMode,
                onVoiceCommand = { cmd ->
                    when (cmd) {
                        is VoiceQuizCommand.SelectOption -> {
                            onSelectOption(currentIndex, cmd.optionIndex)
                            val isRight = cmd.optionIndex == question.correctIndex
                            val chosenLabel = "Option ${'A' + cmd.optionIndex}"
                            val correctLabel = "Option ${'A' + question.correctIndex}"
                            val feedbackSpeech = VoiceQuizCommandParser.buildGradingFeedbackSpeech(
                                selectedLabel = chosenLabel,
                                isCorrect = isRight,
                                correctLabel = correctLabel,
                                explanation = question.explanation
                            )
                            val isLast = currentIndex >= totalQuestions - 1
                            val finalScoreSuffix = if (isLast) {
                                val updatedScore = quiz.questions.indices.count { i ->
                                    val ans = if (i == currentIndex) cmd.optionIndex else userAnswers[i]
                                    ans == quiz.questions[i].correctIndex
                                }
                                val pct = if (totalQuestions > 0) (updatedScore * 100) / totalQuestions else 0
                                " Quiz complete! Your final score is $updatedScore out of $totalQuestions, $pct percent."
                            } else {
                                ""
                            }
                            VoiceQuizFeedback(
                                statusText = "$chosenLabel — ${if (isRight) "Correct!" else "Incorrect ($correctLabel)"}",
                                spokenFeedback = feedbackSpeech + finalScoreSuffix,
                                isPositive = isRight,
                                autoAdvanceAfterSpeech = true
                            )
                        }
                        is VoiceQuizCommand.NextQuestion -> {
                            if (currentIndex < totalQuestions - 1) {
                                onNextQuestion()
                                VoiceQuizFeedback("Moving to Question ${currentIndex + 2}", "")
                            } else {
                                onFinishQuiz()
                                VoiceQuizFeedback("Submitting quiz…", "Submitting your quiz now.")
                            }
                        }
                        is VoiceQuizCommand.PreviousQuestion -> {
                            if (currentIndex > 0) {
                                onPreviousQuestion()
                                VoiceQuizFeedback("Back to Question $currentIndex", "")
                            } else {
                                VoiceQuizFeedback("Already on Question 1", "You are already on Question 1.")
                            }
                        }
                        is VoiceQuizCommand.SubmitQuiz -> {
                            val score = quiz.questions.indices.count { i ->
                                userAnswers[i] == quiz.questions[i].correctIndex
                            }
                            val pct = if (totalQuestions > 0) (score * 100) / totalQuestions else 0
                            onFinishQuiz()
                            VoiceQuizFeedback(
                                statusText = "Submitted: $score/$totalQuestions ($pct%)",
                                spokenFeedback = "Quiz submitted! You scored $score out of $totalQuestions, $pct percent.",
                                isPositive = pct >= 70
                            )
                        }
                        is VoiceQuizCommand.RetryQuiz -> {
                            onRetakeQuiz()
                            VoiceQuizFeedback("Restarting quiz", "Restarting quiz from Question 1.")
                        }
                        else -> VoiceQuizFeedback("Listening for your answer…", "")
                    }
                },
                onAutoAdvance = {
                    if (currentIndex < totalQuestions - 1) {
                        onNextQuestion()
                    } else {
                        onFinishQuiz()
                    }
                }
            )
        }

        // Status & Progress Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = DarkSurface),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, Color.DarkGray.copy(alpha = 0.4f))
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "Question ${currentIndex + 1} of $totalQuestions",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = FuturisticGoldLight
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(
                                        when (question.difficulty.lowercase()) {
                                            "hard", "mastery" -> Color(0xFFE53935).copy(alpha = 0.2f)
                                            "easy" -> Color(0xFF43A047).copy(alpha = 0.2f)
                                            else -> FuturisticGoldPrimary.copy(alpha = 0.2f)
                                        }
                                    )
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = question.difficulty.uppercase(),
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = when (question.difficulty.lowercase()) {
                                        "hard", "mastery" -> Color(0xFFFF8A80)
                                        "easy" -> Color(0xFFA5D6A7)
                                        else -> FuturisticGoldLight
                                    }
                                )
                            }
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Timer, contentDescription = null, tint = Color.LightGray, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(text = timerString, fontSize = 12.sp, color = Color.LightGray, fontWeight = FontWeight.Medium)
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    LinearProgressIndicator(
                        progress = { animatedProgress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp)),
                        color = FuturisticGoldPrimary,
                        trackColor = Color.DarkGray
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Concept: ${question.concept}",
                            fontSize = 11.sp,
                            color = FuturisticCyanAccent,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )

                        FilterChip(
                            selected = instantFeedbackMode,
                            onClick = onToggleInstantFeedback,
                            label = { Text("Instant Explanations", fontSize = 10.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = FuturisticGoldPrimary.copy(alpha = 0.25f),
                                selectedLabelColor = FuturisticGoldLight
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = instantFeedbackMode,
                                borderColor = if (instantFeedbackMode) FuturisticGoldPrimary else Color.DarkGray
                            )
                        )
                    }
                }
            }
        }

        // Question Statement Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = DarkSurface),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, FuturisticGoldPrimary.copy(alpha = 0.3f))
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        text = question.question,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        fontSize = 16.sp,
                        lineHeight = 22.sp
                    )
                }
            }
        }

        // Options List (A, B, C, D)
        itemsIndexed(question.options) { optionIdx, optionText ->
            val optionLetter = ('A'.code + optionIdx).toChar().toString()
            val isSelected = selectedOptionIndex == optionIdx
            val isCorrect = optionIdx == question.correctIndex

            // Color scheme based on state & instant feedback
            val (cardColor, borderColor, textColor) = if (isAnswered && instantFeedbackMode) {
                when {
                    isCorrect -> Triple(
                        Color(0xFF1B5E20).copy(alpha = 0.4f),
                        Color(0xFF4CAF50),
                        Color(0xFFA5D6A7)
                    )
                    isSelected -> Triple(
                        Color(0xFFB71C1C).copy(alpha = 0.4f),
                        Color(0xFFEF5350),
                        Color(0xFFFFCDD2)
                    )
                    else -> Triple(
                        DarkSurfaceVariant,
                        Color.DarkGray.copy(alpha = 0.5f),
                        Color.LightGray
                    )
                }
            } else if (isSelected) {
                Triple(
                    FuturisticGoldPrimary.copy(alpha = 0.2f),
                    FuturisticGoldPrimary,
                    FuturisticGoldLight
                )
            } else {
                Triple(
                    DarkSurfaceVariant,
                    Color.DarkGray.copy(alpha = 0.6f),
                    Color.White
                )
            }

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        onSelectOption(currentIndex, optionIdx)
                    }
                    .testTag("quiz_option_${currentIndex}_$optionIdx"),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = cardColor),
                border = BorderStroke(if (isSelected || (isAnswered && isCorrect && instantFeedbackMode)) 1.5.dp else 1.dp, borderColor)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Option Letter Badge
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(
                                if (isAnswered && instantFeedbackMode && isCorrect) Color(0xFF2E7D32)
                                else if (isAnswered && instantFeedbackMode && isSelected && !isCorrect) Color(0xFFC62828)
                                else if (isSelected) FuturisticGoldPrimary
                                else Color(0xFF1E2333)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = optionLetter,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = if (isSelected && (!isAnswered || !instantFeedbackMode)) Color.Black else Color.White
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Text(
                        text = optionText,
                        style = MaterialTheme.typography.bodyMedium,
                        fontSize = 14.sp,
                        color = textColor,
                        modifier = Modifier.weight(1f)
                    )

                    if (isAnswered && instantFeedbackMode) {
                        if (isCorrect) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = "Correct",
                                tint = Color(0xFF4CAF50),
                                modifier = Modifier.size(20.dp)
                            )
                        } else if (isSelected) {
                            Icon(
                                imageVector = Icons.Default.Cancel,
                                contentDescription = "Incorrect",
                                tint = Color(0xFFEF5350),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        }

        // Instant Explanation Box (if answered and feedback enabled)
        if (isAnswered && instantFeedbackMode) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isOptionCorrect) Color(0xFF1B5E20).copy(alpha = 0.25f) else Color(0xFFB71C1C).copy(alpha = 0.2f)
                    ),
                    border = BorderStroke(1.dp, if (isOptionCorrect) Color(0xFF4CAF50).copy(alpha = 0.5f) else Color(0xFFEF5350).copy(alpha = 0.5f))
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (isOptionCorrect) Icons.Default.CheckCircle else Icons.Default.Lightbulb,
                                contentDescription = null,
                                tint = if (isOptionCorrect) Color(0xFF81C784) else Color(0xFFFFB74D),
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (isOptionCorrect) "Correct! Reinforcement Note" else "Explanation & Correction",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = if (isOptionCorrect) Color(0xFF81C784) else Color(0xFFFFB74D)
                            )
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = question.explanation,
                            style = MaterialTheme.typography.bodySmall,
                            fontSize = 12.sp,
                            color = Color.LightGray,
                            lineHeight = 18.sp
                        )
                    }
                }
            }
        }

        // Navigation Action Buttons
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = onPreviousQuestion,
                    enabled = currentIndex > 0,
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                    border = BorderStroke(1.dp, if (currentIndex > 0) Color.Gray else Color.DarkGray)
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Previous", fontSize = 13.sp)
                }

                if (currentIndex < totalQuestions - 1) {
                    Button(
                        onClick = onNextQuestion,
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = FuturisticGoldPrimary,
                            contentColor = Color.Black
                        )
                    ) {
                        Text("Next", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
                    }
                } else {
                    Button(
                        onClick = onFinishQuiz,
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = FuturisticGoldPrimary,
                            contentColor = Color.Black
                        ),
                        modifier = Modifier.testTag("finish_quiz_button")
                    ) {
                        Icon(Icons.Default.DoneAll, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Finish & Submit", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }
            }
        }
    }
}

@Composable
fun QuizResultsView(
    quiz: GeneratedQuiz,
    score: Int,
    total: Int,
    percentage: Int,
    timeSpentSeconds: Int,
    userAnswers: Map<Int, Int>,
    expandedReviewIndex: Int?,
    onToggleReview: (Int) -> Unit,
    onRetake: () -> Unit,
    onGenerateNew: () -> Unit
) {
    val tierTitle = when {
        percentage >= 90 -> "Mastery Level 🏆"
        percentage >= 70 -> "Proficient Learner 🎓"
        percentage >= 50 -> "Solid Foundation 💡"
        else -> "Concepts to Review 📚"
    }

    val tierColor = when {
        percentage >= 90 -> FuturisticGoldPrimary
        percentage >= 70 -> FuturisticCyanAccent
        percentage >= 50 -> Color(0xFFFFB74D)
        else -> Color(0xFFEF5350)
    }

    val minutes = timeSpentSeconds / 60
    val seconds = timeSpentSeconds % 60
    val timeFormatted = String.format("%02d:%02d", minutes, seconds)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Score Header Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = DarkSurface),
                border = BorderStroke(1.5.dp, tierColor.copy(alpha = 0.6f))
            ) {
                Column(
                    modifier = Modifier
                        .padding(24.dp)
                        .fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(76.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.radialGradient(
                                    listOf(tierColor.copy(alpha = 0.3f), Color.Transparent)
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.EmojiEvents,
                            contentDescription = null,
                            tint = tierColor,
                            modifier = Modifier.size(42.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = tierTitle,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = tierColor
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = "Score: $score / $total ($percentage%)",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = "Completed in $timeFormatted • Topic: ${quiz.title}",
                        fontSize = 12.sp,
                        color = Color.Gray
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Action buttons
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = onRetake,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                            border = BorderStroke(1.dp, Color.Gray)
                        ) {
                            Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Retake Quiz", fontSize = 12.sp)
                        }

                        Button(
                            onClick = onGenerateNew,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = FuturisticGoldPrimary,
                                contentColor = Color.Black
                            )
                        ) {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("New Quiz", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }
                }
            }
        }

        // Section Title: Detailed Question Review
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.MenuBook, contentDescription = null, tint = FuturisticGoldLight, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Question & Answer Breakdown",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = Color.White
                )
            }
        }

        // Questions Review Accordion
        itemsIndexed(quiz.questions) { idx, q ->
            val userOptionIdx = userAnswers[idx]
            val isCorrect = userOptionIdx == q.correctIndex
            val isExpanded = expandedReviewIndex == idx

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onToggleReview(idx) },
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (isCorrect) Color(0xFF1B5E20).copy(alpha = 0.2f) else Color(0xFFB71C1C).copy(alpha = 0.15f)
                ),
                border = BorderStroke(1.dp, if (isCorrect) Color(0xFF4CAF50).copy(alpha = 0.4f) else Color(0xFFEF5350).copy(alpha = 0.4f))
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = if (isCorrect) Icons.Default.CheckCircle else Icons.Default.Cancel,
                                contentDescription = null,
                                tint = if (isCorrect) Color(0xFF4CAF50) else Color(0xFFEF5350),
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Q${idx + 1}: ${q.concept}",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Icon(
                            imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                            contentDescription = null,
                            tint = Color.Gray,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = q.question,
                        fontSize = 12.sp,
                        color = Color.LightGray,
                        maxLines = if (isExpanded) Int.MAX_VALUE else 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    AnimatedVisibility(
                        visible = isExpanded,
                        enter = expandVertically() + fadeIn(),
                        exit = shrinkVertically() + fadeOut()
                    ) {
                        Column(modifier = Modifier.padding(top = 10.dp)) {
                            // Correct Option
                            Row(verticalAlignment = Alignment.Top) {
                                Text("✓ Correct Answer: ", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color(0xFF81C784))
                                Text(q.options.getOrElse(q.correctIndex) { "" }, fontSize = 12.sp, color = Color(0xFFA5D6A7))
                            }

                            if (!isCorrect) {
                                Spacer(modifier = Modifier.height(4.dp))
                                Row(verticalAlignment = Alignment.Top) {
                                    Text("✗ Your Answer: ", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color(0xFFFF8A80))
                                    Text(
                                        userOptionIdx?.let { q.options.getOrNull(it) } ?: "Unanswered",
                                        fontSize = 12.sp,
                                        color = Color(0xFFFFCDD2)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color.Black.copy(alpha = 0.4f))
                                    .padding(10.dp)
                            ) {
                                Text(
                                    text = "💡 ${q.explanation}",
                                    fontSize = 11.sp,
                                    color = Color.LightGray,
                                    lineHeight = 16.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun QuizHistoryListView(
    savedQuizzes: List<GeneratedQuiz>,
    onSelectQuiz: (GeneratedQuiz) -> Unit,
    onGenerateNew: () -> Unit
) {
    if (savedQuizzes.isEmpty()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(Icons.Default.BookmarkBorder, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(48.dp))
            Spacer(modifier = Modifier.height(12.dp))
            Text("No Quizzes Generated Yet", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color.White)
            Spacer(modifier = Modifier.height(6.dp))
            Text("Quizzes generated from your chat conversations will appear here for review and retrieval practice.", fontSize = 12.sp, color = Color.Gray, textAlign = TextAlign.Center)
            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = onGenerateNew,
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = FuturisticGoldPrimary, contentColor = Color.Black)
            ) {
                Text("Generate First Quiz", fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }
        }
    } else {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Saved Conversation Quizzes",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = Color.White
                    )
                    Text(
                        text = "${savedQuizzes.size} Available",
                        fontSize = 11.sp,
                        color = FuturisticGoldLight
                    )
                }
            }

            items(savedQuizzes) { quizItem ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSelectQuiz(quizItem) },
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = DarkSurface),
                    border = BorderStroke(1.dp, Color.DarkGray.copy(alpha = 0.5f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = quizItem.title,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = quizItem.summary,
                                fontSize = 11.sp,
                                color = Color.Gray,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(FuturisticGoldPrimary.copy(alpha = 0.15f))
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = "${quizItem.questions.size} Questions",
                                        fontSize = 10.sp,
                                        color = FuturisticGoldLight,
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                if (quizItem.attemptCount > 0) {
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Best: ${quizItem.bestScore}/${quizItem.questions.size}",
                                        fontSize = 10.sp,
                                        color = FuturisticCyanAccent,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.width(10.dp))

                        Button(
                            onClick = { onSelectQuiz(quizItem) },
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = FuturisticGoldPrimary.copy(alpha = 0.2f),
                                contentColor = FuturisticGoldLight
                            )
                        ) {
                            Text("Play", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    }
}
