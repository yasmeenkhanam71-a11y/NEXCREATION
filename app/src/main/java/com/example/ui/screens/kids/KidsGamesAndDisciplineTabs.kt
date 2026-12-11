package com.example.ui.screens.kids

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kids.DisciplineHabit
import com.example.kids.KidsProgressSnapshot
import com.example.kids.NexoraKidsLearningEngine
import kotlinx.coroutines.delay

@Composable
internal fun KidsGamesTab(
    progress: KidsProgressSnapshot,
    onSpeak: (String) -> Unit,
    onGameWin: (Int) -> Unit
) {
    Nexora50GamesArcadeTab(
        progress = progress,
        onSpeak = onSpeak,
        onGameWin = onGameWin
    )
}

@Composable
internal fun ColorShapePopGame(
    onSpeak: (String) -> Unit,
    onRoundWin: (Int) -> Unit
) {
    val allTargets = NexoraKidsLearningEngine.colorShapeTargets
    var roundIndex by remember { mutableIntStateOf(0) }
    var score by remember { mutableIntStateOf(0) }
    var streak by remember { mutableIntStateOf(0) }
    var feedback by remember { mutableStateOf("Tap the matching color and shape!") }

    val target = allTargets[roundIndex % allTargets.size]

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = Color(0xFF131D38),
        border = BorderStroke(1.2.dp, Color(0xFFC084FC).copy(alpha = 0.45f))
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "🎨 Color & Shape Pop",
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 17.sp
                )
                Text(
                    text = "Score: $score  •  🔥 $streak",
                    color = Color(0xFFFBBF24),
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = Color(0xFF1E293B)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Find the ${target.colorName} ${target.shapeName}!",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                    IconButton(
                        onClick = { onSpeak("Find the ${target.colorName} ${target.shapeName}") },
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                            contentDescription = "Speak prompt",
                            tint = Color(0xFF38BDF8)
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(14.dp))

            // 2 rows x 3 colorful tiles
            allTargets.chunked(3).forEach { rowItems ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 5.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    rowItems.forEach { item ->
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .height(86.dp)
                                .testTag("color_tile_${item.id}")
                                .clickable {
                                    if (item.id == target.id) {
                                        score += 10
                                        streak += 1
                                        feedback = "Yay! You found the ${item.colorName} ${item.shapeName}! +3 ⭐"
                                        onSpeak("Great job! ${item.colorName} ${item.shapeName}!")
                                        onRoundWin(3)
                                        roundIndex += 1
                                    } else {
                                        streak = 0
                                        feedback = "That's ${item.colorName} ${item.shapeName}. Try finding ${target.colorName} ${target.shapeName}!"
                                        onSpeak("Try again! Find the ${target.colorName} ${target.shapeName}")
                                    }
                                },
                            shape = RoundedCornerShape(18.dp),
                            color = Color(item.colorHex).copy(alpha = 0.24f),
                            border = BorderStroke(1.5.dp, Color(item.colorHex))
                        ) {
                            Column(
                                modifier = Modifier.fillMaxSize(),
                                verticalArrangement = Arrangement.Center,
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(text = item.emoji, fontSize = 30.sp)
                                Text(
                                    text = item.colorName,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = feedback,
                color = Color(0xFF93C5FD),
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun CountingSafariGame(
    onSpeak: (String) -> Unit,
    onRoundWin: (Int) -> Unit
) {
    var seed by remember { mutableIntStateOf(0) }
    var score by remember { mutableIntStateOf(0) }
    var feedback by remember { mutableStateOf("Count the cute pictures and tap the right number!") }
    val question = remember(seed) { NexoraKidsLearningEngine.createCountingQuestion(seed) }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = Color(0xFF131D38),
        border = BorderStroke(1.2.dp, Color(0xFF38BDF8).copy(alpha = 0.45f))
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "🐾 Counting Safari",
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 17.sp
                )
                Text(
                    text = "Score: $score",
                    color = Color(0xFFFBBF24),
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "How many ${question.itemName} do you see?",
                color = Color(0xFFBAE6FD),
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp
            )
            Spacer(modifier = Modifier.height(12.dp))
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = Color(0xFF0F172A)
            ) {
                FlowRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    repeat(question.count) {
                        Text(text = question.emoji, fontSize = 36.sp)
                    }
                }
            }
            Spacer(modifier = Modifier.height(14.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                question.options.forEach { num ->
                    Button(
                        onClick = {
                            if (num == question.count) {
                                score += 10
                                feedback = "Woohoo! There are $num ${question.itemName}! +3 ⭐"
                                onSpeak("Awesome! $num ${question.itemName}!")
                                onRoundWin(3)
                                seed += 1
                            } else {
                                feedback = "Count slowly with your finger! Try again."
                                onSpeak("Count again slowly!")
                            }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(54.dp)
                            .testTag("counting_opt_$num"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2563EB))
                    ) {
                        Text(
                            text = "$num",
                            color = Color.White,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(text = feedback, color = Color(0xFF93C5FD), fontSize = 13.sp)
        }
    }
}

@Composable
internal fun AlphabetPhonicsGame(
    onSpeak: (String) -> Unit,
    onRoundWin: (Int) -> Unit
) {
    val items = NexoraKidsLearningEngine.phonicsItems
    var index by remember { mutableIntStateOf(0) }
    var feedback by remember { mutableStateOf("Tap the picture that starts with this letter!") }
    val target = items[index % items.size]
    val choices = remember(index) {
        val distractors = items.filter { it.letter != target.letter }.shuffled().take(2)
        (distractors + target).shuffled()
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = Color(0xFF131D38),
        border = BorderStroke(1.2.dp, Color(0xFF34D399).copy(alpha = 0.45f))
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "🔤 Alphabet Phonics Match",
                color = Color.White,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 17.sp,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(12.dp))
            Surface(
                modifier = Modifier
                    .size(92.dp)
                    .clickable { onSpeak("Which word starts with the letter ${target.letter}?") },
                shape = CircleShape,
                color = Color(0xFF34D399).copy(alpha = 0.22f),
                border = BorderStroke(2.dp, Color(0xFF34D399))
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = target.letter,
                        color = Color.White,
                        fontSize = 44.sp,
                        fontWeight = FontWeight.Black
                    )
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Tap the picture for letter '${target.letter}'",
                color = Color(0xFFA7F3D0),
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp
            )
            Spacer(modifier = Modifier.height(14.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                choices.forEach { option ->
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .height(104.dp)
                            .testTag("phonics_opt_${option.letter}")
                            .clickable {
                                if (option.letter == target.letter) {
                                    feedback = "🌟 ${option.soundPhrase} +3 ⭐"
                                    onSpeak(option.soundPhrase)
                                    onRoundWin(3)
                                    index += 1
                                } else {
                                    feedback = "That's ${option.word} (${option.letter}). Look for '${target.letter}'!"
                                    onSpeak("${option.word} starts with ${option.letter}. Try again!")
                                }
                            },
                        shape = RoundedCornerShape(18.dp),
                        color = Color(0xFF1E293B),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f))
                    ) {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(text = option.emoji, fontSize = 36.sp)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = option.word,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(text = feedback, color = Color(0xFF93C5FD), fontSize = 13.sp, textAlign = TextAlign.Center)
        }
    }
}

@Composable
internal fun MemoryPairFlipGame(
    onSpeak: (String) -> Unit,
    onBoardWin: (Int) -> Unit
) {
    var deck by remember { mutableStateOf(NexoraKidsLearningEngine.createMemoryDeck()) }
    var matchedPairIds by remember { mutableStateOf(setOf<String>()) }
    var flippedUids by remember { mutableStateOf(listOf<Int>()) }
    var moves by remember { mutableIntStateOf(0) }
    var isBusy by remember { mutableStateOf(false) }

    LaunchedEffect(flippedUids) {
        if (flippedUids.size == 2) {
            isBusy = true
            val first = deck.firstOrNull { it.uid == flippedUids[0] }
            val second = deck.firstOrNull { it.uid == flippedUids[1] }
            delay(650L)
            if (first != null && second != null && first.pairId == second.pairId) {
                val updated = matchedPairIds + first.pairId
                matchedPairIds = updated
                onSpeak("You matched ${first.label}!")
                if (updated.size == deck.size / 2) {
                    onBoardWin(8)
                    onSpeak("Hooray! You matched every pair!")
                }
            }
            flippedUids = emptyList()
            isBusy = false
        }
    }

    val allMatched = matchedPairIds.size == deck.size / 2

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = Color(0xFF131D38),
        border = BorderStroke(1.2.dp, Color(0xFFF59E0B).copy(alpha = 0.45f))
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "🧠 Memory Pair Flip",
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 17.sp
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "Moves: $moves",
                        color = Color(0xFFFDE68A),
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                    IconButton(
                        onClick = {
                            deck = NexoraKidsLearningEngine.createMemoryDeck()
                            matchedPairIds = emptySet()
                            flippedUids = emptyList()
                            moves = 0
                            isBusy = false
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("memory_reset_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Restart Memory Game",
                            tint = Color.White
                        )
                    }
                }
            }

            if (allMatched) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "🏆 Champion! You found all pairs in $moves moves! +8 ⭐",
                    color = Color(0xFF34D399),
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
            }

            Spacer(modifier = Modifier.height(10.dp))
            deck.chunked(4).forEach { rowCards ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    rowCards.forEach { card ->
                        val isRevealed = matchedPairIds.contains(card.pairId) || flippedUids.contains(card.uid)
                        val isMatched = matchedPairIds.contains(card.pairId)
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .height(72.dp)
                                .testTag("memory_card_${card.uid}")
                                .clickable {
                                    if (!isBusy && !isRevealed && flippedUids.size < 2) {
                                        val next = flippedUids + card.uid
                                        flippedUids = next
                                        if (next.size == 2) moves += 1
                                    }
                                },
                            shape = RoundedCornerShape(14.dp),
                            color = when {
                                isMatched -> Color(0xFF10B981).copy(alpha = 0.25f)
                                isRevealed -> Color(0xFF38BDF8).copy(alpha = 0.25f)
                                else -> Color(0xFF1E293B)
                            },
                            border = BorderStroke(
                                width = 1.2.dp,
                                color = when {
                                    isMatched -> Color(0xFF34D399)
                                    isRevealed -> Color(0xFF38BDF8)
                                    else -> Color.White.copy(alpha = 0.14f)
                                }
                            )
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = if (isRevealed) card.emoji else "❓",
                                    fontSize = 28.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun KidsDisciplineTab(
    progress: KidsProgressSnapshot,
    onSpeak: (String) -> Unit,
    onToggleHabit: (DisciplineHabit) -> Unit,
    onScenarioCompleted: (String) -> Unit
) {
    val habits = NexoraKidsLearningEngine.disciplineHabits
    val scenarios = NexoraKidsLearningEngine.disciplineScenarios
    val completedCount = progress.completedHabitIdsToday.size
    val habitRatio = completedCount.toFloat() / habits.size.coerceAtLeast(1).toFloat()

    var scenarioIndex by remember { mutableIntStateOf(0) }
    var selectedOption by remember { mutableStateOf<Int?>(null) }
    val activeScenario = scenarios[scenarioIndex % scenarios.size]

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Daily Discipline Summary & Badges Card
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                color = Color(0xFF131D38),
                border = BorderStroke(1.2.dp, Color(0xFF34D399).copy(alpha = 0.5f))
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Today's Good Habits",
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 17.sp
                            )
                            Text(
                                text = "$completedCount of ${habits.size} habits done today",
                                color = Color(0xFF6EE7B7),
                                fontSize = 13.sp
                            )
                        }
                        Text(
                            text = "${(habitRatio * 100).toInt()}%",
                            color = Color(0xFF34D399),
                            fontWeight = FontWeight.Black,
                            fontSize = 22.sp
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    LinearProgressIndicator(
                        progress = { habitRatio.coerceIn(0f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(999.dp)),
                        color = Color(0xFF34D399),
                        trackColor = Color.White.copy(alpha = 0.12f)
                    )
                    if (progress.badges.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(12.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            progress.badges.forEach { (emoji, label) ->
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = Color(0xFFF59E0B).copy(alpha = 0.18f),
                                    border = BorderStroke(1.dp, Color(0xFFFBBF24).copy(alpha = 0.5f))
                                ) {
                                    Text(
                                        text = "$emoji $label",
                                        color = Color(0xFFFEF3C7),
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Interactive "What Would You Do?" Discipline Scenarios
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                color = Color(0xFF131D38),
                border = BorderStroke(1.2.dp, Color(0xFF60A5FA).copy(alpha = 0.5f))
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = activeScenario.emoji, fontSize = 28.sp)
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Discipline Story ${scenarioIndex + 1}/${scenarios.size}",
                                color = Color(0xFF93C5FD),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = activeScenario.title,
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 16.sp
                            )
                        }
                        IconButton(
                            onClick = { onSpeak("${activeScenario.title}. ${activeScenario.story}") },
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("discipline_speak_scenario_btn")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                contentDescription = "Read story aloud",
                                tint = Color(0xFF38BDF8)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = activeScenario.story,
                        color = Color(0xFFE2E8F0),
                        fontSize = 14.sp,
                        lineHeight = 20.sp
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    activeScenario.options.forEachIndexed { idx, optText ->
                        val isChosen = selectedOption == idx
                        val isCorrect = idx == activeScenario.correctIndex
                        val borderColor = when {
                            isChosen && isCorrect -> Color(0xFF34D399)
                            isChosen && !isCorrect -> Color(0xFFFB7185)
                            else -> Color.White.copy(alpha = 0.14f)
                        }
                        val fillColor = when {
                            isChosen && isCorrect -> Color(0xFF10B981).copy(alpha = 0.2f)
                            isChosen && !isCorrect -> Color(0xFFE11D48).copy(alpha = 0.18f)
                            else -> Color(0xFF1E293B)
                        }
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .testTag("discipline_opt_$idx")
                                .clickable {
                                    selectedOption = idx
                                    if (isCorrect) {
                                        onScenarioCompleted(activeScenario.id)
                                        onSpeak(activeScenario.praiseFeedback)
                                    } else {
                                        onSpeak(activeScenario.gentleHint)
                                    }
                                },
                            shape = RoundedCornerShape(14.dp),
                            color = fillColor,
                            border = BorderStroke(1.2.dp, borderColor)
                        ) {
                            Text(
                                text = optText,
                                color = Color.White,
                                fontSize = 13.sp,
                                lineHeight = 18.sp,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
                            )
                        }
                    }

                    selectedOption?.let { chosen ->
                        val correct = chosen == activeScenario.correctIndex
                        Spacer(modifier = Modifier.height(10.dp))
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (correct) Color(0xFF065F46).copy(alpha = 0.5f) else Color(0xFF7F1D1D).copy(alpha = 0.45f)
                        ) {
                            Text(
                                text = if (correct) "🌟 ${activeScenario.praiseFeedback}" else "💡 ${activeScenario.gentleHint}",
                                color = Color.White,
                                fontSize = 13.sp,
                                lineHeight = 18.sp,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedButton(
                        onClick = {
                            scenarioIndex = (scenarioIndex + 1) % scenarios.size
                            selectedOption = null
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("discipline_next_story_btn"),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, Color(0xFF60A5FA).copy(alpha = 0.6f))
                    ) {
                        Text(
                            text = "Next Discipline Story →",
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // Daily Good Habits Checklist Header
        item {
            Text(
                text = "Daily Good Habits Checklist (Tap to Earn ⭐)",
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp
            )
        }

        items(habits, key = { it.id }) { habit ->
            val checked = progress.completedHabitIdsToday.contains(habit.id)
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("habit_row_${habit.id}")
                    .clickable {
                        onToggleHabit(habit)
                        if (!checked) {
                            onSpeak("Great habit! ${habit.title}. ${habit.tip}")
                        }
                    },
                shape = RoundedCornerShape(18.dp),
                color = if (checked) Color(0xFF064E3B).copy(alpha = 0.48f) else Color(0xFF131D38),
                border = BorderStroke(
                    width = 1.2.dp,
                    color = if (checked) Color(0xFF34D399) else Color.White.copy(alpha = 0.08f)
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = habit.emoji, fontSize = 26.sp)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = habit.title,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                        Text(
                            text = "${habit.category} • ${habit.tip}",
                            color = Color(0xFF94A3B8),
                            fontSize = 12.sp,
                            lineHeight = 16.sp
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = if (checked) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                            contentDescription = if (checked) "Habit completed" else "Mark habit done",
                            tint = if (checked) Color(0xFF34D399) else Color(0xFF64748B),
                            modifier = Modifier.size(26.dp)
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = null,
                                tint = Color(0xFFFBBF24),
                                modifier = Modifier.size(11.dp)
                            )
                            Text(
                                text = "+${habit.starPoints}",
                                color = Color(0xFFFDE68A),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}
