package com.example.ui.screens.kids

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kids.KidsProgressSnapshot
import com.example.kids.NexoraOnlineGamesCatalog
import com.example.kids.NexoraOnlineGamesScoreStore
import com.example.kids.OnlineGameCategory
import com.example.kids.OnlineGameEngineType
import com.example.kids.OnlineGameSpec
import kotlinx.coroutines.launch

@Composable
internal fun Nexora50GamesArcadeTab(
    progress: KidsProgressSnapshot,
    onSpeak: (String) -> Unit,
    onGameWin: (Int) -> Unit
) {
    val context = LocalContext.current
    val scoreStore = remember(context) { NexoraOnlineGamesScoreStore(context) }
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()

    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf(OnlineGameCategory.ALL) }
    var selectedGame by remember { mutableStateOf(NexoraOnlineGamesCatalog.games.first()) }
    var resetNonce by remember { mutableIntStateOf(0) }
    var bestScores by remember { mutableStateOf(scoreStore.getAllBestScores()) }

    val filteredGames = remember(searchQuery, selectedCategory) {
        NexoraOnlineGamesCatalog.filterGames(searchQuery, selectedCategory)
    }

    fun recordScore(gameId: String, score: Int) {
        val updatedBest = scoreStore.recordScore(gameId, score)
        if (bestScores[gameId] != updatedBest) {
            bestScores = bestScores + (gameId to updatedBest)
        }
    }

    LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Header + Stats
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "50 Online & Kids Games",
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 17.sp
                    )
                    Text(
                        text = "Instant playable arcade • Saved best scores",
                        color = Color(0xFF93C5FD),
                        fontSize = 12.sp
                    )
                }
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = Color(0xFFA855F7).copy(alpha = 0.22f),
                    border = BorderStroke(1.dp, Color(0xFFC084FC).copy(alpha = 0.55f))
                ) {
                    Text(
                        text = "🏆 ${progress.gamesWon} Wins",
                        color = Color(0xFFE9D5FF),
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }
        }

        // Live Playable Game Stage
        item {
            val accent = Color(selectedGame.accentHex)
            val currentBest = bestScores[selectedGame.id] ?: 0
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("arcade_live_stage"),
                shape = RoundedCornerShape(22.dp),
                color = Color(0xFF131D38),
                border = BorderStroke(1.4.dp, accent.copy(alpha = 0.55f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = selectedGame.emoji, fontSize = 28.sp)
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = selectedGame.title,
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 16.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${selectedGame.category.displayName} • Best: $currentBest",
                                color = accent,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.sp
                            )
                        }
                        IconButton(
                            onClick = { resetNonce += 1 },
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("arcade_stage_restart_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = "Restart current game",
                                tint = Color.White
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    key(selectedGame.id, resetNonce) {
                        val onScoreEarned: (Int) -> Unit = { pts -> recordScore(selectedGame.id, pts) }
                        when (selectedGame.engine) {
                            OnlineGameEngineType.WHACK_GRID -> WhackGridStage(selectedGame, accent, onScoreEarned, onGameWin)
                            OnlineGameEngineType.REACTION_LIGHT -> ReactionLightStage(accent, onScoreEarned, onGameWin)
                            OnlineGameEngineType.TIC_TAC_TOE -> TicTacToeStage(selectedGame, accent, onScoreEarned, onGameWin)
                            OnlineGameEngineType.LIGHTS_OUT -> LightsOutStage(accent, onScoreEarned, onGameWin)
                            OnlineGameEngineType.SLIDE_PUZZLE -> SlidePuzzleStage(accent, onScoreEarned, onGameWin)
                            OnlineGameEngineType.MERGE_2048 -> Merge2048Stage(accent, onScoreEarned, onGameWin)
                            OnlineGameEngineType.SAFE_SWEEPER -> SafeSweeperStage(accent, onScoreEarned, onGameWin)
                            OnlineGameEngineType.SIMON_ECHO -> SimonEchoStage(selectedGame, onScoreEarned, onGameWin)
                            OnlineGameEngineType.RPS_OR_PENALTY -> RpsOrPenaltyStage(selectedGame, accent, onScoreEarned, onGameWin)
                            OnlineGameEngineType.HIGH_LOW -> HighLowStage(selectedGame, accent, onScoreEarned, onGameWin)
                            OnlineGameEngineType.STROOP_COLOR -> {
                                if (selectedGame.variantKey == "kids") {
                                    ColorShapePopGame(onSpeak = onSpeak, onRoundWin = { s ->
                                        recordScore(selectedGame.id, currentBest + 10)
                                        onGameWin(s)
                                    })
                                } else {
                                    StroopColorStage(onScoreEarned, onGameWin)
                                }
                            }
                            OnlineGameEngineType.SPEED_MATH -> SpeedMathStage(selectedGame, accent, onScoreEarned, onGameWin)
                            OnlineGameEngineType.WORD_SCRAMBLE -> WordScrambleStage(selectedGame, accent, onScoreEarned, onGameWin)
                            OnlineGameEngineType.TRIVIA_QUIZ -> TriviaQuizStage(selectedGame, accent, onSpeak, onScoreEarned, onGameWin)
                            OnlineGameEngineType.MEMORY_PAIR -> MemoryPairFlipGame(onSpeak = onSpeak, onBoardWin = { s ->
                                recordScore(selectedGame.id, currentBest + 100)
                                onGameWin(s)
                            })
                            OnlineGameEngineType.COUNTING_SAFARI -> CountingSafariGame(onSpeak = onSpeak, onRoundWin = { s ->
                                recordScore(selectedGame.id, currentBest + 10)
                                onGameWin(s)
                            })
                            OnlineGameEngineType.PHONICS_MATCH -> AlphabetPhonicsGame(onSpeak = onSpeak, onRoundWin = { s ->
                                recordScore(selectedGame.id, currentBest + 10)
                                onGameWin(s)
                            })
                        }
                    }
                }
            }
        }

        // Search Bar & Category Filters
        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("arcade_search_input"),
                placeholder = { Text("Search all 50 games (chess, math, snake, trivia...)", color = Color(0xFF94A3B8), fontSize = 13.sp) },
                leadingIcon = {
                    Icon(imageVector = Icons.Default.Search, contentDescription = "Search games", tint = Color(0xFF38BDF8))
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(
                            onClick = { searchQuery = "" },
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(imageVector = Icons.Default.Close, contentDescription = "Clear search", tint = Color(0xFFCBD5E1))
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedBorderColor = Color(0xFF38BDF8),
                    unfocusedBorderColor = Color.White.copy(alpha = 0.14f),
                    focusedContainerColor = Color(0xFF131D38),
                    unfocusedContainerColor = Color(0xFF131D38)
                )
            )
            Spacer(modifier = Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(OnlineGameCategory.entries, key = { it.name }) { cat ->
                    val active = selectedCategory == cat
                    Surface(
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("arcade_cat_${cat.name.lowercase()}")
                            .clickable { selectedCategory = cat },
                        shape = RoundedCornerShape(14.dp),
                        color = if (active) Color(0xFF38BDF8).copy(alpha = 0.24f) else Color(0xFF131D38),
                        border = BorderStroke(
                            width = if (active) 1.4.dp else 1.dp,
                            color = if (active) Color(0xFF38BDF8) else Color.White.copy(alpha = 0.1f)
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = cat.emoji, fontSize = 15.sp)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = cat.displayName,
                                color = Color.White,
                                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Showing ${filteredGames.size} of ${NexoraOnlineGamesCatalog.games.size} playable games — tap any card to play",
                color = Color(0xFF94A3B8),
                fontSize = 12.sp
            )
        }

        // 2-Column Responsive 50-Game Catalog Grid
        items(filteredGames.chunked(2), key = { row -> row.joinToString("_") { it.id } }) { pair ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                pair.forEach { spec ->
                    val isPlaying = spec.id == selectedGame.id
                    val cardAccent = Color(spec.accentHex)
                    val best = bestScores[spec.id] ?: 0
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .testTag("arcade_game_${spec.id}")
                            .clickable {
                                selectedGame = spec
                                resetNonce += 1
                                scope.launch { listState.animateScrollToItem(1) }
                            },
                        shape = RoundedCornerShape(18.dp),
                        color = if (isPlaying) cardAccent.copy(alpha = 0.22f) else Color(0xFF131D38),
                        border = BorderStroke(
                            width = if (isPlaying) 1.5.dp else 1.dp,
                            color = if (isPlaying) cardAccent else Color.White.copy(alpha = 0.09f)
                        )
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(text = spec.emoji, fontSize = 24.sp)
                                Text(
                                    text = if (isPlaying) "PLAYING" else if (best > 0) "★ $best" else "PLAY",
                                    color = if (isPlaying) cardAccent else Color(0xFF94A3B8),
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 10.sp
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = spec.title,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = spec.description,
                                color = Color(0xFF94A3B8),
                                fontSize = 11.sp,
                                lineHeight = 14.sp,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
                if (pair.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}
