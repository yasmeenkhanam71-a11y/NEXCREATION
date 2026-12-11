package com.example.ui.screens.kids

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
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
import com.example.kids.OnlineGameSpec
import kotlinx.coroutines.delay
import kotlin.random.Random

@Composable
internal fun WhackGridStage(
    game: OnlineGameSpec,
    accent: Color,
    onScore: (Int) -> Unit,
    onWinStars: (Int) -> Unit
) {
    var activeCell by remember { mutableIntStateOf(Random.nextInt(9)) }
    var score by remember { mutableIntStateOf(0) }
    var streak by remember { mutableIntStateOf(0) }
    var timeLeft by remember { mutableIntStateOf(25) }
    var running by remember { mutableStateOf(true) }

    LaunchedEffect(running) {
        while (running && timeLeft > 0) {
            delay(850L)
            activeCell = Random.nextInt(9)
            timeLeft -= 1
            if (timeLeft == 0) {
                running = false
                if (score >= 40) onWinStars(5)
            }
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Score: $score  •  🔥 $streak", color = Color(0xFFFBBF24), fontWeight = FontWeight.Bold, fontSize = 13.sp)
            Text(
                text = if (running) "⏱ ${timeLeft}s" else "🏁 Time Up!",
                color = if (timeLeft <= 5 && running) Color(0xFFFB7185) else Color(0xFF93C5FD),
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp
            )
        }
        (0..2).forEach { r ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                (0..2).forEach { c ->
                    val idx = r * 3 + c
                    val isLit = running && idx == activeCell
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .height(68.dp)
                            .testTag("whack_cell_$idx")
                            .clickable(enabled = running) {
                                if (idx == activeCell) {
                                    streak += 1
                                    score += 10 + (streak.coerceAtMost(5) * 2)
                                    onScore(score)
                                    activeCell = Random.nextInt(9)
                                } else {
                                    streak = 0
                                }
                            },
                        shape = RoundedCornerShape(14.dp),
                        color = if (isLit) accent.copy(alpha = 0.28f) else Color(0xFF1E293B),
                        border = BorderStroke(1.2.dp, if (isLit) accent else Color.White.copy(alpha = 0.1f))
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(text = if (isLit) game.emoji else "•", fontSize = if (isLit) 28.sp else 18.sp, color = Color(0xFF475569))
                        }
                    }
                }
            }
        }
        if (!running) {
            Button(
                onClick = {
                    score = 0
                    streak = 0
                    timeLeft = 25
                    running = true
                    activeCell = Random.nextInt(9)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("whack_play_again"),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = accent)
            ) {
                Text("Play Again (Final: $score)", color = Color(0xFF0A1024), fontWeight = FontWeight.ExtraBold)
            }
        }
    }
}

@Composable
internal fun ReactionLightStage(
    accent: Color,
    onScore: (Int) -> Unit,
    onWinStars: (Int) -> Unit
) {
    // phase: 0 = idle, 1 = waiting (red), 2 = go (green), 3 = result
    var phase by remember { mutableIntStateOf(0) }
    var goTimeMs by remember { mutableLongStateOf(0L) }
    var message by remember { mutableStateOf("Tap the pad to start the light test!") }
    var bestMs by remember { mutableIntStateOf(0) }

    LaunchedEffect(phase) {
        if (phase == 1) {
            delay(Random.nextLong(1200L, 3200L))
            if (phase == 1) {
                goTimeMs = System.currentTimeMillis()
                phase = 2
                message = "GO! TAP NOW!"
            }
        }
    }

    val padColor = when (phase) {
        1 -> Color(0xFFEF4444).copy(alpha = 0.28f)
        2 -> Color(0xFF10B981).copy(alpha = 0.35f)
        else -> accent.copy(alpha = 0.2f)
    }
    val borderColor = when (phase) {
        1 -> Color(0xFFEF4444)
        2 -> Color(0xFF34D399)
        else -> accent
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        if (bestMs > 0) {
            Text("Fastest Reaction: ${bestMs}ms", color = Color(0xFF34D399), fontWeight = FontWeight.Bold, fontSize = 13.sp)
        }
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(140.dp)
                .testTag("reaction_pad")
                .clickable {
                    when (phase) {
                        0, 3 -> {
                            phase = 1
                            message = "WAIT FOR GREEN..."
                        }
                        1 -> {
                            phase = 3
                            message = "Too early! Tap again to retry."
                        }
                        2 -> {
                            val elapsed = (System.currentTimeMillis() - goTimeMs).toInt().coerceAtLeast(1)
                            val pts = (1000 - elapsed).coerceAtLeast(50)
                            if (bestMs == 0 || elapsed < bestMs) bestMs = elapsed
                            onScore(pts)
                            if (elapsed < 380) onWinStars(4)
                            phase = 3
                            message = "⚡ ${elapsed}ms! (+$pts pts) — Tap to try faster!"
                        }
                    }
                },
            shape = RoundedCornerShape(18.dp),
            color = padColor,
            border = BorderStroke(1.5.dp, borderColor)
        ) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(16.dp)) {
                Text(
                    text = message,
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 17.sp,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
internal fun TicTacToeStage(
    game: OnlineGameSpec,
    accent: Color,
    onScore: (Int) -> Unit,
    onWinStars: (Int) -> Unit
) {
    val playerMark = if (game.variantKey == "quantum") "🔵" else "❌"
    val aiMark = if (game.variantKey == "quantum") "🟣" else "⭕"
    var board by remember { mutableStateOf(List(9) { "" }) }
    var status by remember { mutableStateOf("Your turn ($playerMark)") }
    var wins by remember { mutableIntStateOf(0) }
    var ended by remember { mutableStateOf(false) }

    val winLines = listOf(
        listOf(0, 1, 2), listOf(3, 4, 5), listOf(6, 7, 8),
        listOf(0, 3, 6), listOf(1, 4, 7), listOf(2, 5, 8),
        listOf(0, 4, 8), listOf(2, 4, 6)
    )

    fun checkWinner(b: List<String>): String? {
        for (line in winLines) {
            val a = b[line[0]]
            if (a.isNotEmpty() && a == b[line[1]] && a == b[line[2]]) return a
        }
        return null
    }

    fun pickAiMove(b: List<String>): Int? {
        val empty = b.indices.filter { b[it].isEmpty() }
        if (empty.isEmpty()) return null
        // Win or block first
        for (mark in listOf(aiMark, playerMark)) {
            for (idx in empty) {
                val copy = b.toMutableList().apply { this[idx] = mark }
                if (checkWinner(copy) == mark) return idx
            }
        }
        return if (b[4].isEmpty()) 4 else empty.random()
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(status, color = Color(0xFFE2E8F0), fontWeight = FontWeight.Bold, fontSize = 13.sp)
            Text("Wins: $wins", color = Color(0xFFFBBF24), fontWeight = FontWeight.Bold, fontSize = 13.sp)
        }
        (0..2).forEach { r ->
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                (0..2).forEach { c ->
                    val idx = r * 3 + c
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .height(68.dp)
                            .testTag("ttt_cell_$idx")
                            .clickable(enabled = !ended && board[idx].isEmpty()) {
                                val next = board.toMutableList().apply { this[idx] = playerMark }
                                val w1 = checkWinner(next)
                                if (w1 == playerMark) {
                                    board = next
                                    ended = true
                                    wins += 1
                                    status = "🏆 You defeated NEXORA AI!"
                                    onScore(wins * 100)
                                    onWinStars(5)
                                } else if (next.none { it.isEmpty() }) {
                                    board = next
                                    ended = true
                                    status = "🤝 Draw! Well played."
                                } else {
                                    val aiIdx = pickAiMove(next)
                                    if (aiIdx != null) next[aiIdx] = aiMark
                                    board = next
                                    val w2 = checkWinner(next)
                                    when {
                                        w2 == aiMark -> {
                                            ended = true
                                            status = "🤖 AI won this round. Rematch!"
                                        }
                                        next.none { it.isEmpty() } -> {
                                            ended = true
                                            status = "🤝 Draw! Rematch!"
                                        }
                                        else -> status = "Your turn ($playerMark)"
                                    }
                                }
                            },
                        shape = RoundedCornerShape(14.dp),
                        color = if (board[idx].isNotEmpty()) accent.copy(alpha = 0.2f) else Color(0xFF1E293B),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f))
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(text = board[idx], fontSize = 26.sp)
                        }
                    }
                }
            }
        }
        if (ended) {
            OutlinedButton(
                onClick = {
                    board = List(9) { "" }
                    ended = false
                    status = "Your turn ($playerMark)"
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("ttt_rematch_btn"),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, accent)
            ) {
                Text("Play Next Round", color = Color.White, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
internal fun LightsOutStage(
    accent: Color,
    onScore: (Int) -> Unit,
    onWinStars: (Int) -> Unit
) {
    fun toggle(grid: List<Boolean>, idx: Int): List<Boolean> {
        val next = grid.toMutableList()
        val r = idx / 3
        val c = idx % 3
        listOf(r to c, r - 1 to c, r + 1 to c, r to c - 1, r to c + 1).forEach { (nr, nc) ->
            if (nr in 0..2 && nc in 0..2) {
                val nIdx = nr * 3 + nc
                next[nIdx] = !next[nIdx]
            }
        }
        return next
    }

    fun makeSolvable(): List<Boolean> {
        var g = List(9) { false }
        repeat(4) { g = toggle(g, Random.nextInt(9)) }
        if (g.none { it }) g = toggle(g, 4)
        return g
    }

    var grid by remember { mutableStateOf(makeSolvable()) }
    var moves by remember { mutableIntStateOf(0) }
    val solved = grid.none { it }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(
                text = if (solved) "🌟 Matrix Cleared in $moves moves!" else "Switch every tile OFF",
                color = if (solved) Color(0xFF34D399) else Color(0xFFE2E8F0),
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp
            )
            Text("Moves: $moves", color = Color(0xFFFBBF24), fontWeight = FontWeight.Bold, fontSize = 13.sp)
        }
        (0..2).forEach { r ->
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                (0..2).forEach { c ->
                    val idx = r * 3 + c
                    val lit = grid[idx]
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .height(64.dp)
                            .testTag("lights_cell_$idx")
                            .clickable(enabled = !solved) {
                                val next = toggle(grid, idx)
                                grid = next
                                moves += 1
                                if (next.none { it }) {
                                    onScore((200 - moves * 10).coerceAtLeast(50))
                                    onWinStars(6)
                                }
                            },
                        shape = RoundedCornerShape(14.dp),
                        color = if (lit) accent.copy(alpha = 0.35f) else Color(0xFF0F172A),
                        border = BorderStroke(1.2.dp, if (lit) accent else Color.White.copy(alpha = 0.12f))
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(text = if (lit) "💡" else "⬛", fontSize = 24.sp)
                        }
                    }
                }
            }
        }
        if (solved) {
            Button(
                onClick = {
                    grid = makeSolvable()
                    moves = 0
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = accent)
            ) {
                Text("New Matrix Puzzle", color = Color(0xFF0A1024), fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
internal fun SlidePuzzleStage(
    accent: Color,
    onScore: (Int) -> Unit,
    onWinStars: (Int) -> Unit
) {
    fun scramble(): List<Int> {
        val list = mutableListOf(1, 2, 3, 4, 5, 6, 7, 8, 0)
        var empty = 8
        repeat(28) {
            val r = empty / 3
            val c = empty % 3
            val neighbors = listOf(r - 1 to c, r + 1 to c, r to c - 1, r to c + 1)
                .filter { (nr, nc) -> nr in 0..2 && nc in 0..2 }
                .map { (nr, nc) -> nr * 3 + nc }
            val pick = neighbors.random()
            list[empty] = list[pick]
            list[pick] = 0
            empty = pick
        }
        return list
    }

    var tiles by remember { mutableStateOf(scramble()) }
    var moves by remember { mutableIntStateOf(0) }
    val solved = tiles == listOf(1, 2, 3, 4, 5, 6, 7, 8, 0)

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(
                text = if (solved) "🏆 Solved 1–8 in $moves moves!" else "Tap a tile next to the gap to slide",
                color = if (solved) Color(0xFF34D399) else Color(0xFFE2E8F0),
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp
            )
            Text("Moves: $moves", color = Color(0xFFFBBF24), fontWeight = FontWeight.Bold, fontSize = 13.sp)
        }
        (0..2).forEach { r ->
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                (0..2).forEach { c ->
                    val idx = r * 3 + c
                    val value = tiles[idx]
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .height(64.dp)
                            .testTag("slide_cell_$idx")
                            .clickable(enabled = !solved && value != 0) {
                                val empty = tiles.indexOf(0)
                                val er = empty / 3
                                val ec = empty % 3
                                if (kotlin.math.abs(r - er) + kotlin.math.abs(c - ec) == 1) {
                                    val next = tiles.toMutableList()
                                    next[empty] = value
                                    next[idx] = 0
                                    tiles = next
                                    moves += 1
                                    if (next == listOf(1, 2, 3, 4, 5, 6, 7, 8, 0)) {
                                        onScore((300 - moves * 4).coerceAtLeast(60))
                                        onWinStars(6)
                                    }
                                }
                            },
                        shape = RoundedCornerShape(14.dp),
                        color = if (value == 0) Color(0xFF0A1024) else accent.copy(alpha = 0.22f),
                        border = BorderStroke(1.2.dp, if (value == 0) Color.White.copy(alpha = 0.06f) else accent)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = if (value == 0) "" else "$value",
                                color = Color.White,
                                fontWeight = FontWeight.Black,
                                fontSize = 22.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun Merge2048Stage(
    accent: Color,
    onScore: (Int) -> Unit,
    onWinStars: (Int) -> Unit
) {
    fun spawn(board: List<Int>): List<Int> {
        val empty = board.indices.filter { board[it] == 0 }
        if (empty.isEmpty()) return board
        val next = board.toMutableList()
        next[empty.random()] = if (Random.nextFloat() < 0.85f) 2 else 4
        return next
    }

    var board by remember { mutableStateOf(spawn(spawn(List(9) { 0 }))) }
    var score by remember { mutableIntStateOf(0) }

    fun slideLine(line: List<Int>): Pair<List<Int>, Int> {
        val nonZero = line.filter { it != 0 }.toMutableList()
        val out = mutableListOf<Int>()
        var gained = 0
        var i = 0
        while (i < nonZero.size) {
            if (i + 1 < nonZero.size && nonZero[i] == nonZero[i + 1]) {
                val merged = nonZero[i] * 2
                out.add(merged)
                gained += merged
                i += 2
            } else {
                out.add(nonZero[i])
                i += 1
            }
        }
        while (out.size < 3) out.add(0)
        return out to gained
    }

    fun move(dir: String) {
        val next = board.toMutableList()
        var gained = 0
        when (dir) {
            "L" -> for (r in 0..2) {
                val (row, g) = slideLine(listOf(board[r * 3], board[r * 3 + 1], board[r * 3 + 2]))
                gained += g
                for (c in 0..2) next[r * 3 + c] = row[c]
            }
            "R" -> for (r in 0..2) {
                val (row, g) = slideLine(listOf(board[r * 3 + 2], board[r * 3 + 1], board[r * 3]))
                gained += g
                for (c in 0..2) next[r * 3 + (2 - c)] = row[c]
            }
            "U" -> for (c in 0..2) {
                val (col, g) = slideLine(listOf(board[c], board[3 + c], board[6 + c]))
                gained += g
                for (r in 0..2) next[r * 3 + c] = col[r]
            }
            "D" -> for (c in 0..2) {
                val (col, g) = slideLine(listOf(board[6 + c], board[3 + c], board[c]))
                gained += g
                for (r in 0..2) next[(2 - r) * 3 + c] = col[r]
            }
        }
        if (next != board) {
            board = spawn(next)
            score += gained
            if (gained > 0) onScore(score)
            if (board.any { it >= 64 }) onWinStars(5)
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Merge matching powers!", color = Color(0xFFE2E8F0), fontWeight = FontWeight.Bold, fontSize = 13.sp)
            Text("Score: $score", color = Color(0xFFFBBF24), fontWeight = FontWeight.Bold, fontSize = 13.sp)
        }
        (0..2).forEach { r ->
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                (0..2).forEach { c ->
                    val v = board[r * 3 + c]
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .height(60.dp),
                        shape = RoundedCornerShape(12.dp),
                        color = if (v == 0) Color(0xFF0F172A) else accent.copy(alpha = (0.18f + (v.coerceAtMost(256) / 600f)).coerceAtMost(0.6f)),
                        border = BorderStroke(1.dp, if (v == 0) Color.White.copy(alpha = 0.08f) else accent)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(text = if (v == 0) "" else "$v", color = Color.White, fontWeight = FontWeight.Black, fontSize = 20.sp)
                        }
                    }
                }
            }
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("L" to "⬅️", "U" to "⬆️", "D" to "⬇️", "R" to "➡️").forEach { (d, icon) ->
                Button(
                    onClick = { move(d) },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("merge_dir_$d"),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E293B))
                ) {
                    Text(icon, fontSize = 18.sp)
                }
            }
        }
    }
}

@Composable
internal fun SafeSweeperStage(
    accent: Color,
    onScore: (Int) -> Unit,
    onWinStars: (Int) -> Unit
) {
    var mines by remember { mutableStateOf((0..8).shuffled().take(2).toSet()) }
    var revealed by remember { mutableStateOf(setOf<Int>()) }
    var boom by remember { mutableStateOf(false) }
    val safeCleared = revealed.count { !mines.contains(it) }
    val won = !boom && safeCleared == 7

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = when {
                boom -> "💥 Hit a hidden mine! Tap Retry."
                won -> "🏆 All 7 safe tiles cleared! +5 ⭐"
                else -> "Uncover 7 safe neon tiles (2 hidden mines) — $safeCleared/7"
            },
            color = when {
                boom -> Color(0xFFFB7185)
                won -> Color(0xFF34D399)
                else -> Color(0xFFE2E8F0)
            },
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp
        )
        (0..2).forEach { r ->
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                (0..2).forEach { c ->
                    val idx = r * 3 + c
                    val isOpen = revealed.contains(idx) || boom
                    val isMine = mines.contains(idx)
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .height(62.dp)
                            .testTag("sweeper_cell_$idx")
                            .clickable(enabled = !boom && !won && !revealed.contains(idx)) {
                                val next = revealed + idx
                                revealed = next
                                if (isMine) {
                                    boom = true
                                } else {
                                    val cleared = next.count { !mines.contains(it) }
                                    onScore(cleared * 25)
                                    if (cleared == 7) onWinStars(5)
                                }
                            },
                        shape = RoundedCornerShape(14.dp),
                        color = when {
                            isOpen && isMine -> Color(0xFFE11D48).copy(alpha = 0.35f)
                            isOpen -> accent.copy(alpha = 0.25f)
                            else -> Color(0xFF1E293B)
                        },
                        border = BorderStroke(1.dp, if (isOpen) accent else Color.White.copy(alpha = 0.12f))
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = when {
                                    !isOpen -> "❔"
                                    isMine -> "💣"
                                    else -> "✅"
                                },
                                fontSize = 24.sp
                            )
                        }
                    }
                }
            }
        }
        if (boom || won) {
            OutlinedButton(
                onClick = {
                    mines = (0..8).shuffled().take(2).toSet()
                    revealed = emptySet()
                    boom = false
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, accent)
            ) {
                Text("New Minefield", color = Color.White, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
internal fun SimonEchoStage(
    game: OnlineGameSpec,
    onScore: (Int) -> Unit,
    onWinStars: (Int) -> Unit
) {
    val pads = if (game.variantKey == "digits") {
        listOf("1" to Color(0xFF38BDF8), "2" to Color(0xFFA855F7), "3" to Color(0xFF34D399), "4" to Color(0xFFF59E0B))
    } else {
        listOf("🔵" to Color(0xFF38BDF8), "🟣" to Color(0xFFA855F7), "🟢" to Color(0xFF34D399), "🟡" to Color(0xFFF59E0B))
    }

    var sequence by remember { mutableStateOf(listOf(Random.nextInt(4), Random.nextInt(4))) }
    var flashIdx by remember { mutableIntStateOf(-1) }
    var playingDemo by remember { mutableStateOf(true) }
    var inputPos by remember { mutableIntStateOf(0) }
    var level by remember { mutableIntStateOf(1) }
    var status by remember { mutableStateOf("Watch the glowing sequence...") }

    LaunchedEffect(sequence, playingDemo) {
        if (playingDemo) {
            status = "Watch pattern (Length ${sequence.size})..."
            delay(400L)
            for (step in sequence) {
                flashIdx = step
                delay(480L)
                flashIdx = -1
                delay(220L)
            }
            playingDemo = false
            inputPos = 0
            status = "Your turn! Repeat ${sequence.size} pads."
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(status, color = Color(0xFFE2E8F0), fontWeight = FontWeight.Bold, fontSize = 13.sp)
            Text("Level $level", color = Color(0xFFFBBF24), fontWeight = FontWeight.Bold, fontSize = 13.sp)
        }
        listOf(0 to 1, 2 to 3).forEach { (left, right) ->
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                listOf(left, right).forEach { idx ->
                    val (label, col) = pads[idx]
                    val lit = flashIdx == idx
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .height(74.dp)
                            .testTag("simon_pad_$idx")
                            .clickable(enabled = !playingDemo) {
                                if (sequence[inputPos] == idx) {
                                    inputPos += 1
                                    if (inputPos == sequence.size) {
                                        val nextScore = level * 40
                                        onScore(nextScore)
                                        if (level >= 2) onWinStars(4)
                                        level += 1
                                        sequence = sequence + Random.nextInt(4)
                                        playingDemo = true
                                    }
                                } else {
                                    status = "Oops! Restarting at Level 1..."
                                    level = 1
                                    sequence = listOf(Random.nextInt(4), Random.nextInt(4))
                                    playingDemo = true
                                }
                            },
                        shape = RoundedCornerShape(16.dp),
                        color = col.copy(alpha = if (lit) 0.72f else 0.22f),
                        border = BorderStroke(if (lit) 2.5.dp else 1.2.dp, col)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(text = label, color = Color.White, fontWeight = FontWeight.Black, fontSize = 24.sp)
                        }
                    }
                }
            }
        }
    }
}
