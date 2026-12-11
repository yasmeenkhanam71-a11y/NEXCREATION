package com.example.ui.screens.kids

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kids.NexoraOnlineGamesCatalog
import com.example.kids.OnlineGameSpec
import kotlin.random.Random

@Composable
internal fun RpsOrPenaltyStage(
    game: OnlineGameSpec,
    accent: Color,
    onScore: (Int) -> Unit,
    onWinStars: (Int) -> Unit
) {
    val choices = when (game.variantKey) {
        "penalty" -> listOf("⬅️ Left", "⬆️ Center", "➡️ Right")
        "hoops" -> listOf("🎯 Low Arc", "🏀 Swish Arc", "🚀 High Arc")
        "cricket" -> listOf("🏏 Cover Drive", "💥 Pull Shot", "🚀 Straight Six")
        else -> listOf("✊ Rock", "✋ Paper", "✌️ Scissors")
    }
    var score by remember { mutableIntStateOf(0) }
    var streak by remember { mutableIntStateOf(0) }
    var outcome by remember { mutableStateOf("Pick your move to challenge NEXORA AI!") }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Score: $score", color = Color(0xFFFBBF24), fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Text("🔥 Streak: $streak", color = Color(0xFF34D399), fontWeight = FontWeight.Bold, fontSize = 14.sp)
        }
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            color = Color(0xFF0F172A)
        ) {
            Text(
                text = outcome,
                color = Color.White,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(14.dp)
            )
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            choices.forEachIndexed { idx, label ->
                Button(
                    onClick = {
                        val ai = Random.nextInt(3)
                        if (game.variantKey == "rps") {
                            when {
                                idx == ai -> outcome = "Draw! Both chose $label."
                                (idx == 0 && ai == 2) || (idx == 1 && ai == 0) || (idx == 2 && ai == 1) -> {
                                    streak += 1
                                    score += 20
                                    onScore(score)
                                    if (streak % 2 == 0) onWinStars(3)
                                    outcome = "🏆 You Win! $label beats ${choices[ai]}!"
                                }
                                else -> {
                                    streak = 0
                                    outcome = "AI chose ${choices[ai]} — try again!"
                                }
                            }
                        } else {
                            if (idx != ai) {
                                streak += 1
                                val pts = if (game.variantKey == "cricket") 6 else 25
                                score += pts
                                onScore(score)
                                if (streak % 2 == 0) onWinStars(3)
                                outcome = when (game.variantKey) {
                                    "penalty" -> "⚽ GOAL! Keeper dove ${choices[ai]}!"
                                    "hoops" -> "🏀 SWISH! Clean bucket (+25)!"
                                    else -> "🏏 SIX RUNS! Ball sailed over the rope!"
                                }
                            } else {
                                streak = 0
                                outcome = when (game.variantKey) {
                                    "penalty" -> "🧤 Saved! Keeper guessed ${choices[ai]}."
                                    "hoops" -> "Rim bounce! Try another arc."
                                    else -> "Dot ball! Bowler read your shot."
                                }
                            }
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .testTag("rps_choice_$idx"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = accent.copy(alpha = 0.25f)),
                    border = BorderStroke(1.dp, accent)
                ) {
                    Text(label, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 11.sp, textAlign = TextAlign.Center)
                }
            }
        }
    }
}

@Composable
internal fun HighLowStage(
    game: OnlineGameSpec,
    accent: Color,
    onScore: (Int) -> Unit,
    onWinStars: (Int) -> Unit
) {
    val maxVal = if (game.variantKey == "dice") 6 else 13
    var current by remember { mutableIntStateOf(Random.nextInt(1, maxVal + 1)) }
    var score by remember { mutableIntStateOf(0) }
    var streak by remember { mutableIntStateOf(0) }
    var feedback by remember { mutableStateOf("Will the next ${if (maxVal == 6) "die" else "card"} (1–$maxVal) be Higher or Lower?") }

    fun guess(higher: Boolean) {
        val next = Random.nextInt(1, maxVal + 1)
        val ok = if (higher) next >= current else next <= current
        if (ok) {
            streak += 1
            score += 20
            onScore(score)
            if (streak % 3 == 0) onWinStars(4)
            feedback = "✅ Rolled $next! Nice call (+20)"
        } else {
            streak = 0
            feedback = "❌ Rolled $next — streak reset! Keep going."
        }
        current = next
    }

    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Score: $score", color = Color(0xFFFBBF24), fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Text("🔥 Streak: $streak", color = Color(0xFF34D399), fontWeight = FontWeight.Bold, fontSize = 14.sp)
        }
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = accent.copy(alpha = 0.2f),
            border = BorderStroke(1.5.dp, accent)
        ) {
            Text(
                text = "${game.emoji}  $current",
                color = Color.White,
                fontWeight = FontWeight.Black,
                fontSize = 36.sp,
                modifier = Modifier.padding(horizontal = 32.dp, vertical = 14.dp)
            )
        }
        Text(feedback, color = Color(0xFFCBD5E1), fontSize = 13.sp, textAlign = TextAlign.Center)
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Button(
                onClick = { guess(higher = true) },
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("highlow_higher_btn"),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981))
            ) {
                Text("⬆️ Higher", color = Color(0xFF0A1024), fontWeight = FontWeight.ExtraBold)
            }
            Button(
                onClick = { guess(higher = false) },
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("highlow_lower_btn"),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF59E0B))
            ) {
                Text("⬇️ Lower", color = Color(0xFF0A1024), fontWeight = FontWeight.ExtraBold)
            }
        }
    }
}

@Composable
internal fun StroopColorStage(
    onScore: (Int) -> Unit,
    onWinStars: (Int) -> Unit
) {
    val palette = listOf(
        "RED" to Color(0xFFEF4444),
        "BLUE" to Color(0xFF38BDF8),
        "GREEN" to Color(0xFF34D399),
        "YELLOW" to Color(0xFFFACC15)
    )
    var wordIdx by remember { mutableIntStateOf(0) }
    var inkIdx by remember { mutableIntStateOf(1) }
    var score by remember { mutableIntStateOf(0) }
    var feedback by remember { mutableStateOf("Tap the INK COLOR of the word, not the text!") }

    fun nextRound() {
        wordIdx = Random.nextInt(palette.size)
        inkIdx = Random.nextInt(palette.size)
    }

    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Match the INK color!", color = Color(0xFFCBD5E1), fontWeight = FontWeight.Bold, fontSize = 13.sp)
            Text("Score: $score", color = Color(0xFFFBBF24), fontWeight = FontWeight.Bold, fontSize = 13.sp)
        }
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = Color(0xFF0F172A)
        ) {
            Text(
                text = palette[wordIdx].first,
                color = palette[inkIdx].second,
                fontWeight = FontWeight.Black,
                fontSize = 36.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(vertical = 18.dp)
            )
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            palette.forEachIndexed { idx, (name, col) ->
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .testTag("stroop_btn_$name")
                        .clickable {
                            if (idx == inkIdx) {
                                score += 20
                                onScore(score)
                                if (score % 60 == 0) onWinStars(3)
                                feedback = "✅ Sharp eyes! +20"
                                nextRound()
                            } else {
                                feedback = "❌ That word's ink was ${palette[inkIdx].first}!"
                            }
                        },
                    shape = RoundedCornerShape(12.dp),
                    color = col.copy(alpha = 0.25f),
                    border = BorderStroke(1.2.dp, col)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(name, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                    }
                }
            }
        }
        Text(feedback, color = Color(0xFF93C5FD), fontSize = 12.sp)
    }
}

private data class MathChallenge(val prompt: String, val answer: Int, val options: List<Int>)

private fun buildMathChallenge(variant: String): MathChallenge {
    val (prompt, ans) = when (variant) {
        "mul" -> {
            val a = Random.nextInt(3, 13)
            val b = Random.nextInt(3, 12)
            "$a × $b = ?" to (a * b)
        }
        "sub" -> {
            val a = Random.nextInt(25, 89)
            val b = Random.nextInt(6, 24)
            "$a − $b = ?" to (a - b)
        }
        "sq" -> {
            val n = Random.nextInt(3, 16)
            "$n² = ?" to (n * n)
        }
        "pct" -> {
            val pct = listOf(10, 20, 25, 50).random()
            val base = listOf(40, 60, 80, 100, 120, 200).random()
            "$pct% of $base = ?" to (base * pct / 100)
        }
        "seq" -> {
            val start = Random.nextInt(2, 9)
            val step = Random.nextInt(3, 8)
            "$start, ${start + step}, ${start + step * 2}, ${start + step * 3}, ?" to (start + step * 4)
        }
        "bin" -> {
            val n = Random.nextInt(2, 16)
            val bits = n.toString(2).padStart(4, '0')
            "Binary $bits in decimal?" to n
        }
        else -> {
            val a = Random.nextInt(9, 45)
            val b = Random.nextInt(7, 39)
            "$a + $b = ?" to (a + b)
        }
    }
    val opts = mutableSetOf(ans)
    while (opts.size < 4) {
        val delta = Random.nextInt(-8, 9)
        if (delta != 0 && ans + delta > 0) opts.add(ans + delta)
    }
    return MathChallenge(prompt, ans, opts.shuffled())
}

@Composable
internal fun SpeedMathStage(
    game: OnlineGameSpec,
    accent: Color,
    onScore: (Int) -> Unit,
    onWinStars: (Int) -> Unit
) {
    var challenge by remember { mutableStateOf(buildMathChallenge(game.variantKey)) }
    var score by remember { mutableIntStateOf(0) }
    var streak by remember { mutableIntStateOf(0) }
    var feedback by remember { mutableStateOf("Solve as fast as you can!") }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Score: $score", color = Color(0xFFFBBF24), fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Text("🔥 Streak: $streak", color = Color(0xFF34D399), fontWeight = FontWeight.Bold, fontSize = 14.sp)
        }
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = Color(0xFF0F172A)
        ) {
            Text(
                text = challenge.prompt,
                color = Color.White,
                fontWeight = FontWeight.Black,
                fontSize = 26.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(vertical = 18.dp, horizontal = 12.dp)
            )
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            challenge.options.forEach { opt ->
                Button(
                    onClick = {
                        if (opt == challenge.answer) {
                            streak += 1
                            score += 20
                            onScore(score)
                            if (streak % 3 == 0) onWinStars(3)
                            feedback = "✅ Correct! ${challenge.answer} (+20)"
                            challenge = buildMathChallenge(game.variantKey)
                        } else {
                            streak = 0
                            feedback = "Try again! Hint: check your mental math."
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .testTag("math_opt_$opt"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = accent.copy(alpha = 0.24f)),
                    border = BorderStroke(1.2.dp, accent)
                ) {
                    Text("$opt", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 17.sp)
                }
            }
        }
        Text(feedback, color = Color(0xFF93C5FD), fontSize = 13.sp)
    }
}

@Composable
internal fun WordScrambleStage(
    game: OnlineGameSpec,
    accent: Color,
    onScore: (Int) -> Unit,
    onWinStars: (Int) -> Unit
) {
    val words = remember(game.variantKey) { NexoraOnlineGamesCatalog.scrambleWords(game.variantKey) }
    var idx by remember { mutableIntStateOf(0) }
    var score by remember { mutableIntStateOf(0) }
    var feedback by remember { mutableStateOf("Tap the unscrambled word!") }

    val target = words[idx % words.size]
    val scrambled = remember(target) {
        var s = target.toList().shuffled().joinToString("")
        if (s == target) s = target.reversed()
        s
    }
    val options = remember(idx) {
        (words.filter { it != target }.shuffled().take(2) + target).shuffled()
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Unscramble the word", color = Color(0xFFCBD5E1), fontWeight = FontWeight.Bold, fontSize = 13.sp)
            Text("Score: $score", color = Color(0xFFFBBF24), fontWeight = FontWeight.Bold, fontSize = 13.sp)
        }
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = Color(0xFF0F172A)
        ) {
            Text(
                text = scrambled.toCharArray().joinToString("  "),
                color = accent,
                fontWeight = FontWeight.Black,
                fontSize = 26.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(vertical = 18.dp, horizontal = 10.dp)
            )
        }
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            options.forEach { choice ->
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("scramble_opt_$choice")
                        .clickable {
                            if (choice == target) {
                                score += 25
                                onScore(score)
                                if (score % 50 == 0) onWinStars(3)
                                feedback = "🌟 Yes! $target! (+25)"
                                idx += 1
                            } else {
                                feedback = "Not quite — count the letters in $scrambled!"
                            }
                        },
                    shape = RoundedCornerShape(14.dp),
                    color = Color(0xFF1E293B),
                    border = BorderStroke(1.dp, accent.copy(alpha = 0.6f))
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(choice, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    }
                }
            }
        }
        Text(feedback, color = Color(0xFF93C5FD), fontSize = 13.sp)
    }
}

@Composable
internal fun TriviaQuizStage(
    game: OnlineGameSpec,
    accent: Color,
    onSpeak: (String) -> Unit,
    onScore: (Int) -> Unit,
    onWinStars: (Int) -> Unit
) {
    val bank = remember(game.variantKey) { NexoraOnlineGamesCatalog.triviaBank(game.variantKey) }
    var qIdx by remember { mutableIntStateOf(0) }
    var score by remember { mutableIntStateOf(0) }
    var feedback by remember { mutableStateOf("Choose the best answer!") }

    val item = bank[qIdx % bank.size]
    val shuffledOptions = remember(qIdx, game.id) {
        item.options.mapIndexed { i, text -> text to (i == item.correctIndex) }.shuffled()
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Question ${(qIdx % bank.size) + 1}/${bank.size}", color = Color(0xFF93C5FD), fontWeight = FontWeight.Bold, fontSize = 12.sp)
            Text("Score: $score", color = Color(0xFFFBBF24), fontWeight = FontWeight.Bold, fontSize = 13.sp)
        }
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            color = Color(0xFF0F172A)
        ) {
            Text(
                text = item.question,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                lineHeight = 21.sp,
                modifier = Modifier.padding(14.dp)
            )
        }
        shuffledOptions.forEachIndexed { idx, (label, isCorrect) ->
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("trivia_opt_$idx")
                    .clickable {
                        if (isCorrect) {
                            score += 25
                            onScore(score)
                            onWinStars(3)
                            feedback = "🌟 Spot on! +25 pts"
                            if (game.variantKey == "discipline") onSpeak("Great disciplined choice!")
                            qIdx += 1
                        } else {
                            feedback = "Close! Try another choice."
                        }
                    },
                shape = RoundedCornerShape(14.dp),
                color = Color(0xFF1E293B),
                border = BorderStroke(1.dp, accent.copy(alpha = 0.5f))
            ) {
                Text(
                    text = label,
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 13.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(2.dp))
        Text(feedback, color = Color(0xFF93C5FD), fontSize = 13.sp)
    }
}
