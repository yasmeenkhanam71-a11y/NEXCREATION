package com.example.ui.screens.platform

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.academy.AcademyGrade
import com.example.academy.AcademyLocalProgressState
import com.example.academy.ChapterMasteryStatus
import com.example.academy.NexoraAcademyCurriculum
import com.example.academy.NexoraAcademyProgressStore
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
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Smooth animated circular progress indicator with luminous sweep gradient,
 * rounded stroke caps, glowing tip dot, and animated tabular percentage readout.
 */
@Composable
fun AnimatedMasteryCircularRing(
    progress: Float,
    modifier: Modifier = Modifier,
    size: Dp = 74.dp,
    strokeWidth: Dp = 7.dp,
    startColor: Color = NexarvisCyan,
    endColor: Color = NexarvisPrimaryBlue,
    trackColor: Color = NexarvisBg,
    centerLabel: String? = null,
    subLabel: String? = null,
    valueFontSize: TextUnit = 15.sp,
    subLabelFontSize: TextUnit = 8.5.sp,
    showGlowTip: Boolean = true
) {
    val clampedTarget = progress.coerceIn(0f, 1f)
    var hasAppeared by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        hasAppeared = true
    }

    val animatedProgress by animateFloatAsState(
        targetValue = if (hasAppeared) clampedTarget else 0f,
        animationSpec = tween(durationMillis = 820, easing = FastOutSlowInEasing),
        label = "mastery_ring_progress"
    )
    val animatedPct by animateIntAsState(
        targetValue = if (hasAppeared) (clampedTarget * 100f).roundToInt() else 0,
        animationSpec = tween(durationMillis = 780, easing = FastOutSlowInEasing),
        label = "mastery_ring_pct"
    )

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokePx = strokeWidth.toPx()
            val inset = strokePx / 2f + 2f
            val arcDiameter = (this.size.minDimension - inset * 2f).coerceAtLeast(1f)
            val topLeft = Offset(
                x = (this.size.width - arcDiameter) / 2f,
                y = (this.size.height - arcDiameter) / 2f
            )
            val arcSize = Size(arcDiameter, arcDiameter)

            // Recessed background track
            drawArc(
                color = trackColor,
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )
            // Subtle inner track border
            drawArc(
                color = NexarvisBorder.copy(alpha = 0.55f),
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = 1.dp.toPx())
            )

            val sweep = animatedProgress * 360f
            if (sweep > 0.5f) {
                // Soft outer halo glow
                drawArc(
                    color = startColor.copy(alpha = 0.22f),
                    startAngle = -90f,
                    sweepAngle = sweep,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokePx + 4.dp.toPx(), cap = StrokeCap.Round)
                )

                // Active luminous progress arc
                drawArc(
                    brush = Brush.linearGradient(
                        colors = listOf(startColor, endColor),
                        start = Offset(0f, 0f),
                        end = Offset(this.size.width, this.size.height)
                    ),
                    startAngle = -90f,
                    sweepAngle = sweep,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokePx, cap = StrokeCap.Round)
                )

                // Glowing leading tip highlight
                if (showGlowTip && animatedProgress in 0.03f..0.995f) {
                    val angleRad = ((-90f + sweep) * PI / 180.0)
                    val radius = arcDiameter / 2f
                    val center = Offset(this.size.width / 2f, this.size.height / 2f)
                    val tipX = center.x + (radius * cos(angleRad)).toFloat()
                    val tipY = center.y + (radius * sin(angleRad)).toFloat()
                    drawCircle(
                        color = Color.White.copy(alpha = 0.88f),
                        radius = (strokePx * 0.34f).coerceAtLeast(2f),
                        center = Offset(tipX, tipY)
                    )
                }
            }
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = centerLabel ?: "$animatedPct%",
                fontSize = valueFontSize,
                fontWeight = FontWeight.ExtraBold,
                color = NexarvisWhiteText,
                fontFamily = JetBrainsMonoFontFamily,
                maxLines = 1
            )
            if (!subLabel.isNullOrBlank()) {
                Text(
                    text = subLabel,
                    fontSize = subLabelFontSize,
                    fontWeight = FontWeight.Bold,
                    color = NexarvisSecondaryText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

/**
 * Compact circular quiz mastery ring for individual lesson cards in the Academy hub.
 */
@Composable
fun CompactLessonMasteryRing(
    status: ChapterMasteryStatus,
    bestScorePct: Int?,
    modifier: Modifier = Modifier
) {
    val fraction = when {
        bestScorePct != null -> (bestScorePct / 100f).coerceIn(0f, 1f)
        status == ChapterMasteryStatus.MASTERED -> 1f
        status == ChapterMasteryStatus.IN_PROGRESS -> 0.45f
        else -> 0f
    }
    val (startColor, endColor) = when {
        status == ChapterMasteryStatus.MASTERED || (bestScorePct ?: 0) >= 80 -> NexarvisSuccess to NexarvisCyan
        status == ChapterMasteryStatus.IN_PROGRESS || bestScorePct != null -> NexarvisCyan to NexarvisPrimaryBlue
        else -> NexarvisMutedText to NexarvisBorder
    }
    val label = when {
        bestScorePct != null -> "$bestScorePct%"
        status == ChapterMasteryStatus.MASTERED -> "100%"
        status == ChapterMasteryStatus.IN_PROGRESS -> "…"
        else -> "0%"
    }

    AnimatedMasteryCircularRing(
        progress = fraction,
        size = 42.dp,
        strokeWidth = 4.dp,
        startColor = startColor,
        endColor = endColor,
        trackColor = NexarvisSurfaceElevated,
        centerLabel = label,
        valueFontSize = 10.sp,
        showGlowTip = false,
        modifier = modifier
    )
}

/**
 * Animated Daily Study Streak + Quiz Answer Streak counter strip with breathing flame
 * and 7-day study rhythm dots.
 */
@Composable
fun AnimatedStreakCounterStrip(
    dailyStreakDays: Int,
    bestDailyStreakDays: Int,
    quizAnswerStreak: Int,
    bestQuizAnswerStreak: Int,
    totalQuizzesCompleted: Int,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "streak_flame_pulse")
    val flameScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = if (dailyStreakDays > 0) 1.15f else 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 950, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "flame_scale"
    )
    val animatedDays by animateIntAsState(
        targetValue = dailyStreakDays,
        animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing),
        label = "streak_days_count"
    )
    val animatedQuizStreak by animateIntAsState(
        targetValue = maxOf(quizAnswerStreak, bestQuizAnswerStreak),
        animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing),
        label = "quiz_streak_count"
    )

    val activeFlameColor = if (dailyStreakDays > 0) NexarvisWarning else NexarvisMutedText

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("academy_streak_counter_strip"),
        shape = RoundedCornerShape(15.dp),
        color = NexarvisSurfaceElevated,
        border = BorderStroke(
            1.dp,
            if (dailyStreakDays > 0) NexarvisWarning.copy(alpha = 0.45f) else NexarvisBorder
        )
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Daily Study Streak
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(9.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.linearGradient(
                                    listOf(
                                        activeFlameColor.copy(alpha = 0.28f),
                                        NexarvisError.copy(alpha = 0.16f)
                                    )
                                )
                            )
                            .border(1.dp, activeFlameColor.copy(alpha = 0.55f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.LocalFireDepartment,
                            contentDescription = "Study Streak",
                            tint = activeFlameColor,
                            modifier = Modifier
                                .size(22.dp)
                                .graphicsLayer {
                                    scaleX = flameScale
                                    scaleY = flameScale
                                }
                        )
                    }
                    Column {
                        Row(
                            verticalAlignment = Alignment.Bottom,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Text(
                                text = "$animatedDays",
                                fontSize = 19.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = activeFlameColor,
                                fontFamily = JetBrainsMonoFontFamily
                            )
                            Text(
                                text = if (dailyStreakDays == 1) "Day Streak" else "Days Streak",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = NexarvisWhiteText,
                                modifier = Modifier.padding(bottom = 2.dp)
                            )
                        }
                        Text(
                            text = "Best: ${maxOf(dailyStreakDays, bestDailyStreakDays)}d • $totalQuizzesCompleted quizzes logged",
                            fontSize = 10.sp,
                            color = NexarvisSecondaryText
                        )
                    }
                }

                // Quiz Answer Streak Pill
                Surface(
                    shape = RoundedCornerShape(11.dp),
                    color = NexarvisCyan.copy(alpha = 0.13f),
                    border = BorderStroke(1.dp, NexarvisCyan.copy(alpha = 0.42f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Bolt,
                            contentDescription = "Quiz Streak",
                            tint = NexarvisCyan,
                            modifier = Modifier.size(15.dp)
                        )
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "${animatedQuizStreak}x",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = NexarvisCyan,
                                fontFamily = JetBrainsMonoFontFamily
                            )
                            Text(
                                text = "Quiz Streak",
                                fontSize = 8.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = NexarvisSecondaryText
                            )
                        }
                    }
                }
            }

            // 7-Day Momentum Dots
            val activeDots = dailyStreakDays.coerceIn(0, 7)
            val dayLabels = listOf("D1", "D2", "D3", "D4", "D5", "D6", "D7")
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                dayLabels.forEachIndexed { idx, label ->
                    val lit = idx < activeDots
                    val dotColor by animateColorAsState(
                        targetValue = if (lit) NexarvisWarning else NexarvisBg,
                        animationSpec = tween(320),
                        label = "streak_dot_$idx"
                    )
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(3.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(22.dp)
                                .clip(CircleShape)
                                .background(
                                    if (lit) dotColor.copy(alpha = 0.25f) else NexarvisBg
                                )
                                .border(
                                    1.dp,
                                    if (lit) NexarvisWarning else NexarvisBorder,
                                    CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            if (lit) {
                                Icon(
                                    imageVector = Icons.Rounded.LocalFireDepartment,
                                    contentDescription = null,
                                    tint = NexarvisWarning,
                                    modifier = Modifier.size(13.dp)
                                )
                            } else {
                                Box(
                                    modifier = Modifier
                                        .size(5.dp)
                                        .clip(CircleShape)
                                        .background(NexarvisMutedText.copy(alpha = 0.45f))
                                )
                            }
                        }
                        Text(
                            text = label,
                            fontSize = 8.5.sp,
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = if (lit) FontWeight.Bold else FontWeight.Medium,
                            color = if (lit) NexarvisWarning else NexarvisMutedText
                        )
                    }
                }
            }
        }
    }
}

/**
 * Hero Quiz Mastery & Streak Telemetry Card shown at the top of Science & Maths Academy Hub.
 */
@Composable
fun AcademyMasteryDashboardCard(
    progress: AcademyLocalProgressState,
    focusStandard: AcademyGrade,
    modifier: Modifier = Modifier
) {
    val totalLessons = NexoraAcademyCurriculum.CHAPTERS.size.coerceAtLeast(1)
    val masteredTotal = NexoraAcademyProgressStore.countMasteredChapters(progress)
    val overallMasteryFraction = masteredTotal.toFloat() / totalLessons.toFloat()

    val overallAccuracyPct = NexoraAcademyProgressStore.computeOverallAccuracyPct(progress)
    val accuracyFraction = (overallAccuracyPct / 100f).coerceIn(0f, 1f)

    val standardLessons = remember(focusStandard) {
        NexoraAcademyCurriculum.chaptersForGrade(focusStandard)
    }
    val standardMastered = standardLessons.count { ch ->
        progress.chapterRecords[ch.code]?.status == ChapterMasteryStatus.MASTERED
    }
    val standardFraction = if (standardLessons.isEmpty()) 0f else standardMastered.toFloat() / standardLessons.size.toFloat()

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("academy_mastery_dashboard_card"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = NexarvisSurface),
        border = BorderStroke(
            1.dp,
            Brush.linearGradient(
                listOf(
                    NexarvisCyan.copy(alpha = 0.55f),
                    NexarvisPrimaryBlue.copy(alpha = 0.5f),
                    NexarvisViolet.copy(alpha = 0.5f)
                )
            )
        )
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "QUIZ MASTERY & STREAK TRACKER",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = NexarvisCyan,
                    letterSpacing = 0.8.sp
                )
                Text(
                    text = "$masteredTotal/$totalLessons Mastered",
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = NexarvisSuccess,
                    fontFamily = JetBrainsMonoFontFamily
                )
            }

            // 3 Smooth Animated Circular Mastery Rings
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                MasteryRingStatColumn(
                    progress = overallMasteryFraction,
                    title = "Overall Mastery",
                    subtitle = "$masteredTotal/$totalLessons lessons",
                    startColor = NexarvisSuccess,
                    endColor = NexarvisCyan,
                    modifier = Modifier.weight(1f)
                )
                MasteryRingStatColumn(
                    progress = accuracyFraction,
                    title = "Quiz Accuracy",
                    subtitle = if (overallAccuracyPct > 0) "Avg score" else "Take a quiz",
                    startColor = NexarvisCyan,
                    endColor = NexarvisPrimaryBlue,
                    modifier = Modifier.weight(1f)
                )
                MasteryRingStatColumn(
                    progress = standardFraction,
                    title = focusStandard.shortLabel,
                    subtitle = "$standardMastered/${standardLessons.size} done",
                    startColor = NexarvisViolet,
                    endColor = NexarvisCyan,
                    modifier = Modifier.weight(1f)
                )
            }

            // Animated Streak Counter Strip
            AnimatedStreakCounterStrip(
                dailyStreakDays = progress.dailyStreakDays,
                bestDailyStreakDays = progress.bestDailyStreakDays,
                quizAnswerStreak = progress.currentQuizAnswerStreak,
                bestQuizAnswerStreak = progress.bestQuizAnswerStreak,
                totalQuizzesCompleted = progress.totalQuizzesCompleted
            )
        }
    }
}

@Composable
private fun MasteryRingStatColumn(
    progress: Float,
    title: String,
    subtitle: String,
    startColor: Color,
    endColor: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        AnimatedMasteryCircularRing(
            progress = progress,
            size = 74.dp,
            strokeWidth = 6.5.dp,
            startColor = startColor,
            endColor = endColor,
            valueFontSize = 14.5.sp
        )
        Text(
            text = title,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = NexarvisWhiteText,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = subtitle,
            fontSize = 9.5.sp,
            color = NexarvisSecondaryText,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * Live Quiz Mastery Ring & Consecutive Answer Streak Bar shown inside Diagnostic & Lesson Quizzes.
 * Animates smoothly as each question is answered and pops on consecutive correct answers.
 */
@Composable
fun LiveQuizMasteryAndStreakBar(
    answeredCount: Int,
    correctCount: Int,
    totalQuestions: Int,
    currentStreak: Int,
    bestStreak: Int,
    isSubmitted: Boolean,
    modifier: Modifier = Modifier
) {
    val safeTotal = totalQuestions.coerceAtLeast(1)
    val scoreFraction = correctCount.toFloat() / safeTotal.toFloat()
    val scorePct = (scoreFraction * 100f).roundToInt()
    val isMastered = scorePct >= 80 && (isSubmitted || answeredCount == totalQuestions)

    val streakPopScale by animateFloatAsState(
        targetValue = if (currentStreak > 0) 1.06f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "live_quiz_streak_pop"
    )

    val (ringStart, ringEnd) = when {
        isMastered -> NexarvisSuccess to NexarvisCyan
        scorePct >= 60 -> NexarvisCyan to NexarvisPrimaryBlue
        answeredCount > 0 -> NexarvisWarning to NexarvisViolet
        else -> NexarvisPrimaryBlue to NexarvisCyan
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("live_quiz_mastery_streak_bar"),
        shape = RoundedCornerShape(16.dp),
        color = NexarvisSurface,
        border = BorderStroke(
            1.dp,
            if (isMastered) NexarvisSuccess.copy(alpha = 0.65f) else NexarvisCyan.copy(alpha = 0.4f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            AnimatedMasteryCircularRing(
                progress = scoreFraction,
                size = 64.dp,
                strokeWidth = 6.dp,
                startColor = ringStart,
                endColor = ringEnd,
                centerLabel = "$scorePct%",
                subLabel = "$correctCount/$totalQuestions",
                valueFontSize = 13.5.sp,
                subLabelFontSize = 8.5.sp
            )

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    if (isMastered) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = "Mastered",
                            tint = NexarvisSuccess,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                    Text(
                        text = when {
                            isMastered -> "CHAPTER MASTERED!"
                            isSubmitted -> "Quiz Graded • $scorePct%"
                            answeredCount == 0 -> "Live Mastery Tracker"
                            else -> "Answered $answeredCount of $totalQuestions"
                        },
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (isMastered) NexarvisSuccess else NexarvisWhiteText
                    )
                }

                Text(
                    text = if (isMastered) {
                        "Awesome accuracy! Mastery ring locked at $scorePct%."
                    } else {
                        "Score 80%+ to master this lesson • Best run: ${bestStreak}x"
                    },
                    fontSize = 10.5.sp,
                    color = NexarvisSecondaryText
                )
            }

            // Live Consecutive Answer Streak Pill
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = if (currentStreak > 0) NexarvisWarning.copy(alpha = 0.16f) else NexarvisSurfaceElevated,
                border = BorderStroke(
                    1.dp,
                    if (currentStreak > 0) NexarvisWarning.copy(alpha = 0.6f) else NexarvisBorder
                ),
                modifier = Modifier.graphicsLayer {
                    scaleX = streakPopScale
                    scaleY = streakPopScale
                }
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.LocalFireDepartment,
                            contentDescription = "Answer Streak",
                            tint = if (currentStreak > 0) NexarvisWarning else NexarvisMutedText,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = "${currentStreak}x",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (currentStreak > 0) NexarvisWarning else NexarvisSecondaryText,
                            fontFamily = JetBrainsMonoFontFamily
                        )
                    }
                    Text(
                        text = "Streak",
                        fontSize = 8.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = NexarvisSecondaryText
                    )
                }
            }
        }
    }
}
