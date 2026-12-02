package com.example.ui.components

import android.widget.Toast
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.LibraryBooks
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Style
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.model.FlashcardDeck
import com.example.data.model.FlashcardItem
import com.example.data.model.FlashcardMastery
import com.example.ui.theme.DarkBackground
import com.example.ui.theme.DarkBorder
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.DarkSurfaceElevated
import com.example.ui.theme.DarkSurfaceVariant
import com.example.ui.theme.DarkTextPrimary
import com.example.ui.theme.DarkTextSecondary
import com.example.ui.theme.FuturisticCyanAccent
import com.example.ui.theme.FuturisticEmerald
import com.example.ui.theme.FuturisticGoldLight
import com.example.ui.theme.FuturisticGoldPrimary
import com.example.ui.theme.FuturisticPurpleAccent
import com.example.ui.theme.FuturisticRose
import com.example.ui.theme.NexoraCyberGradient
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.SpaceGroteskFontFamily
import com.example.ui.theme.SwissBlueWash
import com.example.ui.theme.SwissBorder
import com.example.ui.theme.SwissCoral
import com.example.ui.theme.SwissEmerald
import com.example.ui.theme.SwissPrimaryBlue
import com.example.ui.theme.SwissSurface
import com.example.ui.theme.SwissSurfaceSubtle
import com.example.ui.theme.SwissTextPrimary
import com.example.ui.theme.SwissTextSecondary
import com.example.ui.theme.SwissViolet
import com.example.ui.theme.SwissVioletWash
import com.example.util.FlashcardExporter

@Composable
fun ChatFlashcardsDialog(
    isGenerating: Boolean,
    activeDeck: FlashcardDeck?,
    savedDecks: List<FlashcardDeck>,
    errorMessage: String?,
    hasChatMessages: Boolean,
    initialCardCount: Int,
    initialFocusLevel: String,
    onGenerateDeck: (cardCount: Int, focusLevel: String) -> Unit,
    onSelectDeck: (FlashcardDeck) -> Unit,
    onClearActiveDeck: () -> Unit,
    onMarkMastery: (deckId: Long, cardId: Int, mastery: FlashcardMastery) -> Unit,
    onUpsertCard: (deckId: Long, card: FlashcardItem) -> Unit,
    onDeleteCard: (deckId: Long, cardId: Int) -> Unit,
    onResetMastery: (deckId: Long) -> Unit,
    onSessionCompleted: (deckId: Long) -> Unit,
    onDeleteDeck: (deckId: Long) -> Unit,
    onSpeakText: (String) -> Unit,
    onStopSpeech: () -> Unit,
    onOpenFullStudio: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var selectedTab by remember { mutableIntStateOf(0) } // 0: Study Deck, 1: Saved Decks
    var selectedCount by remember(initialCardCount) { mutableIntStateOf(initialCardCount) }
    var selectedFocus by remember(initialFocusLevel) { mutableStateOf(initialFocusLevel) }
    var showGeneratorPanel by remember(activeDeck) { mutableStateOf(activeDeck == null) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .background(DarkBackground)
                .statusBarsPadding()
                .navigationBarsPadding(),
            color = DarkBackground
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Top Header Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(DarkSurface)
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(NexoraCyberGradient),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Style,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(21.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Study Flashcards",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Black,
                                color = DarkTextPrimary
                            )
                            Text(
                                text = "Extract key concepts for active recall",
                                style = MaterialTheme.typography.labelSmall,
                                color = FuturisticCyanAccent
                            )
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        TextButton(
                            onClick = {
                                onDismiss()
                                onOpenFullStudio()
                            },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("flashcards_open_studio_button")
                        ) {
                            Icon(Icons.Default.LibraryBooks, contentDescription = null, tint = FuturisticGoldLight, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("All Decks", color = FuturisticGoldLight, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }

                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("flashcards_close_dialog_button")
                        ) {
                            Icon(Icons.Default.Close, contentDescription = "Close Flashcards", tint = DarkTextPrimary)
                        }
                    }
                }

                // Tabs: Study Deck | Saved Decks
                TabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = DarkSurface,
                    contentColor = FuturisticCyanAccent,
                    indicator = { tabPositions ->
                        TabRowDefaults.SecondaryIndicator(
                            modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                            color = FuturisticCyanAccent
                        )
                    }
                ) {
                    Tab(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        text = { Text("Study Deck", fontWeight = FontWeight.Bold) },
                        modifier = Modifier.testTag("flashcards_study_tab")
                    )
                    Tab(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        text = { Text("Saved Decks (${savedDecks.size})", fontWeight = FontWeight.Bold) },
                        modifier = Modifier.testTag("flashcards_saved_tab")
                    )
                }

                // Content Body
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(16.dp),
                    contentAlignment = Alignment.TopCenter
                ) {
                    when {
                        selectedTab == 1 -> {
                            SavedDecksTabList(
                                decks = savedDecks,
                                onSelectDeck = { deck ->
                                    onSelectDeck(deck)
                                    showGeneratorPanel = false
                                    selectedTab = 0
                                },
                                onExportCsv = { deck ->
                                    FlashcardExporter.exportDeckAsCsv(context, deck).onFailure {
                                        Toast.makeText(context, "Export failed: ${it.message}", Toast.LENGTH_SHORT).show()
                                    }
                                },
                                onShareText = { deck ->
                                    FlashcardExporter.shareDeckAsText(context, deck).onFailure {
                                        Toast.makeText(context, "Share failed: ${it.message}", Toast.LENGTH_SHORT).show()
                                    }
                                },
                                onDeleteDeck = onDeleteDeck,
                                onCreateNew = {
                                    onClearActiveDeck()
                                    showGeneratorPanel = true
                                    selectedTab = 0
                                }
                            )
                        }

                        isGenerating -> {
                            GeneratingFlashcardsShimmer(
                                cardCount = selectedCount,
                                focusLevel = selectedFocus
                            )
                        }

                        showGeneratorPanel || activeDeck == null -> {
                            FlashcardGeneratorConfigPanel(
                                selectedCount = selectedCount,
                                onSelectCount = { selectedCount = it },
                                selectedFocus = selectedFocus,
                                onSelectFocus = { selectedFocus = it },
                                hasChatMessages = hasChatMessages,
                                errorMessage = errorMessage,
                                hasExistingDeck = activeDeck != null,
                                onResumeExisting = { showGeneratorPanel = false },
                                onGenerate = {
                                    showGeneratorPanel = false
                                    onGenerateDeck(selectedCount, selectedFocus)
                                }
                            )
                        }

                        else -> {
                            Column(
                                modifier = Modifier.fillMaxSize(),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                if (errorMessage != null) {
                                    FlashcardErrorBanner(
                                        message = errorMessage,
                                        onRetry = { onGenerateDeck(selectedCount, selectedFocus) }
                                    )
                                    Spacer(modifier = Modifier.height(10.dp))
                                }

                                InteractiveFlashcardPlayer(
                                    deck = activeDeck,
                                    onMarkMastery = { cardId, mastery ->
                                        onMarkMastery(activeDeck.localId, cardId, mastery)
                                    },
                                    onUpsertCard = { card ->
                                        onUpsertCard(activeDeck.localId, card)
                                    },
                                    onDeleteCard = { cardId ->
                                        onDeleteCard(activeDeck.localId, cardId)
                                    },
                                    onResetMastery = { onResetMastery(activeDeck.localId) },
                                    onSessionCompleted = { onSessionCompleted(activeDeck.localId) },
                                    onSpeakText = onSpeakText,
                                    onStopSpeech = onStopSpeech,
                                    onExportCsv = {
                                        FlashcardExporter.exportDeckAsCsv(context, activeDeck).onSuccess {
                                            Toast.makeText(context, "CSV ready to export", Toast.LENGTH_SHORT).show()
                                        }.onFailure {
                                            Toast.makeText(context, "Export failed: ${it.message}", Toast.LENGTH_SHORT).show()
                                        }
                                    },
                                    onShareText = {
                                        FlashcardExporter.shareDeckAsText(context, activeDeck).onFailure {
                                            Toast.makeText(context, "Share failed: ${it.message}", Toast.LENGTH_SHORT).show()
                                        }
                                    },
                                    onGenerateNew = { showGeneratorPanel = true },
                                    modifier = Modifier.weight(1f)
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
private fun FlashcardGeneratorConfigPanel(
    selectedCount: Int,
    onSelectCount: (Int) -> Unit,
    selectedFocus: String,
    onSelectFocus: (String) -> Unit,
    hasChatMessages: Boolean,
    errorMessage: String?,
    hasExistingDeck: Boolean,
    onResumeExisting: () -> Unit,
    onGenerate: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (errorMessage != null) {
            FlashcardErrorBanner(message = errorMessage, onRetry = onGenerate)
            Spacer(modifier = Modifier.height(14.dp))
        }

        // 3D layered hero card for flashcard generation
        Box(modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp)) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .offset(y = 6.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(Color(0xFF04070F))
            )
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = DarkSurface,
                border = BorderStroke(1.5.dp, NexoraCyberGradient),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(FuturisticGoldPrimary.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = null,
                                tint = FuturisticCyanAccent,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Generate Flashcard Deck",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Black,
                                color = DarkTextPrimary
                            )
                            Text(
                                text = "Turn this chat's key concepts into 3D study cards",
                                style = MaterialTheme.typography.bodySmall,
                                color = DarkTextSecondary
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    Text(
                        text = "NUMBER OF CARDS",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.sp,
                        color = FuturisticCyanAccent
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        listOf(5, 10, 15).forEach { count ->
                            FilterChip(
                                selected = selectedCount == count,
                                onClick = { onSelectCount(count) },
                                label = {
                                    Text(
                                        "$count Cards",
                                        fontWeight = FontWeight.Black,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = FuturisticGoldPrimary.copy(alpha = 0.3f),
                                    selectedLabelColor = Color.White
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("flashcard_count_$count")
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    Text(
                        text = "STUDY FOCUS LEVEL",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.sp,
                        color = FuturisticPurpleAccent
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("Foundations", "Balanced", "Deep Mastery").forEach { focus ->
                            FilterChip(
                                selected = selectedFocus == focus,
                                onClick = { onSelectFocus(focus) },
                                label = {
                                    Text(
                                        focus,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = FuturisticPurpleAccent.copy(alpha = 0.28f),
                                    selectedLabelColor = Color.White
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("flashcard_focus_${focus.lowercase().replace(" ", "_")}")
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    if (!hasChatMessages) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = FuturisticRose.copy(alpha = 0.14f),
                            border = BorderStroke(1.dp, FuturisticRose.copy(alpha = 0.45f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Send at least one message in your chat first so CreatorBot can extract real study concepts from your session.",
                                style = MaterialTheme.typography.bodySmall,
                                color = DarkTextPrimary,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                    }

                    Button(
                        onClick = onGenerate,
                        enabled = hasChatMessages,
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = FuturisticGoldPrimary,
                            contentColor = Color.White
                        ),
                        contentPadding = PaddingValues(vertical = 15.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 54.dp)
                            .testTag("generate_flashcards_submit_button")
                    ) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Generate $selectedCount Flashcards",
                            fontWeight = FontWeight.Black,
                            fontSize = 15.sp
                        )
                    }

                    if (hasExistingDeck) {
                        Spacer(modifier = Modifier.height(10.dp))
                        TextButton(
                            onClick = onResumeExisting,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                        ) {
                            Text("Back to Current Deck", color = FuturisticCyanAccent, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GeneratingFlashcardsShimmer(
    cardCount: Int,
    focusLevel: String
) {
    val infinite = rememberInfiniteTransition(label = "shimmer")
    val pulse by infinite.animateFloat(
        initialValue = 0.4f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(800), RepeatMode.Reverse),
        label = "pulse"
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(modifier = Modifier.size(160.dp, 110.dp)) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .offset(x = 8.dp, y = 10.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(FuturisticPurpleAccent.copy(alpha = 0.18f * pulse))
                    .border(1.dp, FuturisticPurpleAccent.copy(alpha = 0.4f), RoundedCornerShape(20.dp))
            )
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .clip(RoundedCornerShape(20.dp))
                    .background(DarkSurfaceVariant)
                    .border(1.8.dp, NexoraCyberGradient, RoundedCornerShape(20.dp))
                    .alpha(pulse),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Style,
                    contentDescription = null,
                    tint = FuturisticCyanAccent,
                    modifier = Modifier.size(44.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(22.dp))
        Text(
            text = "Distilling Key Concepts...",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Black,
            color = DarkTextPrimary
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Building $cardCount $focusLevel flashcards from your chat session",
            style = MaterialTheme.typography.bodyMedium,
            color = DarkTextSecondary,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(18.dp))
        LinearProgressIndicator(
            modifier = Modifier
                .fillMaxWidth(0.7f)
                .height(6.dp)
                .clip(RoundedCornerShape(6.dp)),
            color = FuturisticCyanAccent,
            trackColor = DarkSurfaceElevated
        )
    }
}

@Composable
private fun FlashcardErrorBanner(
    message: String,
    onRetry: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = FuturisticRose.copy(alpha = 0.14f),
        border = BorderStroke(1.2.dp, FuturisticRose.copy(alpha = 0.6f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.ErrorOutline,
                contentDescription = "Error",
                tint = FuturisticRose,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = message,
                style = MaterialTheme.typography.bodySmall,
                color = DarkTextPrimary,
                modifier = Modifier.weight(1f)
            )
            TextButton(
                onClick = onRetry,
                modifier = Modifier.testTag("flashcard_error_retry_button")
            ) {
                Icon(Icons.Default.Refresh, contentDescription = null, tint = FuturisticRose, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Retry", color = FuturisticRose, fontWeight = FontWeight.Black)
            }
        }
    }
}

@Composable
private fun SavedDecksTabList(
    decks: List<FlashcardDeck>,
    onSelectDeck: (FlashcardDeck) -> Unit,
    onExportCsv: (FlashcardDeck) -> Unit,
    onShareText: (FlashcardDeck) -> Unit,
    onDeleteDeck: (Long) -> Unit,
    onCreateNew: () -> Unit
) {
    if (decks.isEmpty()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 40.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Default.Style,
                contentDescription = null,
                tint = FuturisticCyanAccent.copy(alpha = 0.7f),
                modifier = Modifier.size(54.dp)
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "No Saved Flashcard Decks Yet",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Black,
                color = DarkTextPrimary
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Generate your first deck from any chat conversation to study offline anytime.",
                style = MaterialTheme.typography.bodySmall,
                color = DarkTextSecondary,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(18.dp))
            Button(
                onClick = onCreateNew,
                colors = ButtonDefaults.buttonColors(containerColor = FuturisticGoldPrimary),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text("Generate From Chat", fontWeight = FontWeight.Bold)
            }
        }
        return
    }

    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Button(
                onClick = onCreateNew,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = FuturisticGoldPrimary.copy(alpha = 0.22f), contentColor = FuturisticGoldLight),
                border = BorderStroke(1.dp, FuturisticGoldPrimary.copy(alpha = 0.55f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("flashcards_new_deck_button")
            ) {
                Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Generate New Deck From Current Chat", fontWeight = FontWeight.Black)
            }
        }

        items(decks, key = { it.localId }) { deck ->
            SavedFlashcardDeckCard(
                deck = deck,
                onClick = { onSelectDeck(deck) },
                onExportCsv = { onExportCsv(deck) },
                onShareText = { onShareText(deck) },
                onDelete = { onDeleteDeck(deck.localId) }
            )
        }
    }
}

@Composable
fun SavedFlashcardDeckCard(
    deck: FlashcardDeck,
    onClick: () -> Unit,
    onExportCsv: () -> Unit,
    onShareText: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val masteryPct = (deck.masteryProgress * 100f).toInt()
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = SwissSurface,
        border = BorderStroke(
            width = 1.dp,
            color = if (deck.isFullyMastered) SwissEmerald.copy(alpha = 0.45f) else SwissBorder
        ),
        shadowElevation = 3.dp,
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("saved_flashcard_deck_${deck.localId}")
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(
                                Brush.linearGradient(listOf(SwissVioletWash, SwissBlueWash))
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Layers,
                            contentDescription = null,
                            tint = SwissViolet,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = deck.title,
                            fontFamily = SpaceGroteskFontFamily,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = SwissTextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "${deck.cards.size} cards · ${deck.focusLevel}",
                            fontFamily = InterFontFamily,
                            fontSize = 12.5.sp,
                            color = SwissTextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Row {
                    IconButton(onClick = onExportCsv, modifier = Modifier.size(38.dp)) {
                        Icon(Icons.Default.Download, contentDescription = "Export CSV", tint = SwissPrimaryBlue, modifier = Modifier.size(18.dp))
                    }
                    IconButton(onClick = onShareText, modifier = Modifier.size(38.dp)) {
                        Icon(Icons.Default.Share, contentDescription = "Share Deck", tint = SwissViolet, modifier = Modifier.size(18.dp))
                    }
                    IconButton(onClick = onDelete, modifier = Modifier.size(38.dp)) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete Deck", tint = SwissCoral, modifier = Modifier.size(18.dp))
                    }
                }
            }

            if (deck.summary.isNotBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = deck.summary,
                    fontFamily = InterFontFamily,
                    fontSize = 12.5.sp,
                    color = SwissTextSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                LinearProgressIndicator(
                    progress = { deck.masteryProgress },
                    modifier = Modifier
                        .weight(1f)
                        .height(7.dp)
                        .clip(RoundedCornerShape(999.dp)),
                    color = if (deck.isFullyMastered) SwissEmerald else SwissPrimaryBlue,
                    trackColor = SwissSurfaceSubtle
                )
                Text(
                    text = "$masteryPct% mastered",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (deck.isFullyMastered) SwissEmerald else SwissTextSecondary
                )
            }
        }
    }
}
