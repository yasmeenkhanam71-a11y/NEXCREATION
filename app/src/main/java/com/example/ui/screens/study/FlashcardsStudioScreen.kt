package com.example.ui.screens.study

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Style
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.components.InteractiveFlashcardPlayer
import com.example.ui.components.NexoraBrandedBackground
import com.example.ui.components.SavedFlashcardDeckCard
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.SpaceGroteskFontFamily
import com.example.ui.theme.SwissBlueWash
import com.example.ui.theme.SwissBlueWashBorder
import com.example.ui.theme.SwissBorder
import com.example.ui.theme.SwissCoral
import com.example.ui.theme.SwissCreditsBannerGradient
import com.example.ui.theme.SwissEmerald
import com.example.ui.theme.SwissEmeraldWash
import com.example.ui.theme.SwissPrimaryBlue
import com.example.ui.theme.SwissSurface
import com.example.ui.theme.SwissTextPrimary
import com.example.ui.theme.SwissTextSecondary
import com.example.ui.theme.SwissViolet
import com.example.ui.theme.SwissVioletWash
import com.example.ui.viewmodel.ChatViewModel
import com.example.util.FlashcardExporter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FlashcardsStudioScreen(
    chatViewModel: ChatViewModel,
    onBack: () -> Unit,
    onNavigateToChat: () -> Unit
) {
    val context = LocalContext.current
    val savedDecks by chatViewModel.savedFlashcardDecks.collectAsStateWithLifecycle()

    var activeDeckId by remember { mutableStateOf<Long?>(null) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf("All") } // All, In Progress, Mastered
    var showOverflowMenu by remember { mutableStateOf(false) }
    var addCardTrigger by remember(activeDeckId) { mutableIntStateOf(0) }
    var missedOnlyFilter by remember(activeDeckId) { mutableStateOf(false) }

    val activeDeck = remember(savedDecks, activeDeckId) {
        savedDecks.firstOrNull { it.localId == activeDeckId }
    }

    val filteredDecks = remember(savedDecks, searchQuery, selectedFilter) {
        savedDecks.filter { deck ->
            val matchesQuery = searchQuery.isBlank() ||
                deck.title.contains(searchQuery, ignoreCase = true) ||
                deck.summary.contains(searchQuery, ignoreCase = true) ||
                deck.cards.any { it.concept.contains(searchQuery, ignoreCase = true) }

            val matchesFilter = when (selectedFilter) {
                "Mastered" -> deck.isFullyMastered
                "In Progress" -> !deck.isFullyMastered
                else -> true
            }
            matchesQuery && matchesFilter
        }
    }

    val totalCards = remember(savedDecks) { savedDecks.sumOf { it.cards.size } }
    val totalMastered = remember(savedDecks) { savedDecks.sumOf { it.masteredCount } }

    BackHandler(enabled = activeDeck != null) {
        chatViewModel.stopFlashcardSpeech()
        activeDeckId = null
    }

    NexoraBrandedBackground {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                CenterAlignedTopAppBar(
                    title = {
                        Text(
                            text = "Flashcards",
                            fontFamily = SpaceGroteskFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 19.sp,
                            color = SwissTextPrimary
                        )
                    },
                    navigationIcon = {
                        IconButton(
                            onClick = {
                                if (activeDeck != null) {
                                    chatViewModel.stopFlashcardSpeech()
                                    activeDeckId = null
                                } else {
                                    onBack()
                                }
                            },
                            modifier = Modifier.testTag("flashcards_studio_back_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = SwissTextPrimary
                            )
                        }
                    },
                    actions = {
                        Box {
                            IconButton(
                                onClick = { showOverflowMenu = true },
                                modifier = Modifier.testTag("flashcards_overflow_menu_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.MoreVert,
                                    contentDescription = "Flashcard Options",
                                    tint = SwissTextPrimary
                                )
                            }

                            DropdownMenu(
                                expanded = showOverflowMenu,
                                onDismissRequest = { showOverflowMenu = false },
                                containerColor = SwissSurface
                            ) {
                                if (activeDeck != null) {
                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                text = if (missedOnlyFilter) "Show All Cards" else "Missed Cards Only",
                                                color = SwissTextPrimary,
                                                fontWeight = FontWeight.Medium
                                            )
                                        },
                                        leadingIcon = {
                                            Icon(
                                                imageVector = if (missedOnlyFilter) Icons.Default.Check else Icons.Default.FilterList,
                                                contentDescription = null,
                                                tint = if (missedOnlyFilter) SwissCoral else SwissPrimaryBlue
                                            )
                                        },
                                        onClick = {
                                            missedOnlyFilter = !missedOnlyFilter
                                            showOverflowMenu = false
                                        }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("Add Flashcard", color = SwissTextPrimary, fontWeight = FontWeight.Medium) },
                                        leadingIcon = { Icon(Icons.Default.Add, contentDescription = null, tint = SwissPrimaryBlue) },
                                        onClick = {
                                            addCardTrigger += 1
                                            showOverflowMenu = false
                                        },
                                        modifier = Modifier.testTag("flashcards_add_card_button")
                                    )
                                    DropdownMenuItem(
                                        text = { Text("Export CSV", color = SwissTextPrimary, fontWeight = FontWeight.Medium) },
                                        leadingIcon = { Icon(Icons.Default.Download, contentDescription = null, tint = SwissPrimaryBlue) },
                                        onClick = {
                                            showOverflowMenu = false
                                            FlashcardExporter.exportDeckAsCsv(context, activeDeck).onSuccess {
                                                Toast.makeText(context, "CSV ready to export", Toast.LENGTH_SHORT).show()
                                            }.onFailure {
                                                Toast.makeText(context, "Export failed: ${it.message}", Toast.LENGTH_SHORT).show()
                                            }
                                        },
                                        modifier = Modifier.testTag("flashcards_export_csv_icon")
                                    )
                                    DropdownMenuItem(
                                        text = { Text("Share Deck", color = SwissTextPrimary, fontWeight = FontWeight.Medium) },
                                        leadingIcon = { Icon(Icons.Default.Share, contentDescription = null, tint = SwissViolet) },
                                        onClick = {
                                            showOverflowMenu = false
                                            FlashcardExporter.shareDeckAsText(context, activeDeck).onFailure {
                                                Toast.makeText(context, "Share failed: ${it.message}", Toast.LENGTH_SHORT).show()
                                            }
                                        },
                                        modifier = Modifier.testTag("flashcards_share_icon")
                                    )
                                    DropdownMenuItem(
                                        text = { Text("Reset Mastery", color = SwissCoral, fontWeight = FontWeight.Medium) },
                                        leadingIcon = { Icon(Icons.Default.Refresh, contentDescription = null, tint = SwissCoral) },
                                        onClick = {
                                            showOverflowMenu = false
                                            chatViewModel.resetFlashcardDeckMastery(activeDeck.localId)
                                        }
                                    )
                                } else {
                                    DropdownMenuItem(
                                        text = { Text("Generate From Chat", color = SwissPrimaryBlue, fontWeight = FontWeight.SemiBold) },
                                        leadingIcon = { Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = SwissPrimaryBlue) },
                                        onClick = {
                                            showOverflowMenu = false
                                            onNavigateToChat()
                                            chatViewModel.openFlashcardsDialog()
                                        }
                                    )
                                }
                            }
                        }
                    },
                    colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                        containerColor = Color.Transparent
                    )
                )
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(horizontal = 18.dp, vertical = 8.dp),
                contentAlignment = Alignment.TopCenter
            ) {
                if (activeDeck != null) {
                    InteractiveFlashcardPlayer(
                        deck = activeDeck,
                        onMarkMastery = { cardId, mastery ->
                            chatViewModel.markFlashcardMastery(activeDeck.localId, cardId, mastery)
                        },
                        onUpsertCard = { card ->
                            chatViewModel.upsertFlashcardInDeck(activeDeck.localId, card)
                        },
                        onDeleteCard = { cardId ->
                            chatViewModel.deleteFlashcardFromDeck(activeDeck.localId, cardId)
                        },
                        onResetMastery = {
                            chatViewModel.resetFlashcardDeckMastery(activeDeck.localId)
                        },
                        onSessionCompleted = {
                            chatViewModel.recordFlashcardSessionComplete(activeDeck.localId)
                        },
                        onSpeakText = { chatViewModel.speakFlashcardText(it) },
                        onStopSpeech = { chatViewModel.stopFlashcardSpeech() },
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
                        externalAddCardTrigger = addCardTrigger,
                        externalMissedOnly = missedOnlyFilter,
                        onMissedOnlyChanged = { missedOnlyFilter = it }
                    )
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(bottom = 28.dp),
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 640.dp)
                    ) {
                        // Neo-Swiss Mastery Overview Card
                        item(key = "vault_overview") {
                            Surface(
                                shape = RoundedCornerShape(22.dp),
                                color = Color.Transparent,
                                border = BorderStroke(1.dp, SwissBlueWashBorder),
                                shadowElevation = 3.dp,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(22.dp))
                                    .background(SwissCreditsBannerGradient)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(46.dp)
                                                .clip(RoundedCornerShape(14.dp))
                                                .background(SwissVioletWash),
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
                                        Column {
                                            Text(
                                                text = "STUDY VAULT",
                                                fontFamily = JetBrainsMonoFontFamily,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                letterSpacing = 1.sp,
                                                color = SwissPrimaryBlue
                                            )
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Text(
                                                text = "$totalMastered / $totalCards Mastered",
                                                fontFamily = SpaceGroteskFontFamily,
                                                fontSize = 17.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = SwissTextPrimary
                                            )
                                            Text(
                                                text = "${savedDecks.size} active decks",
                                                fontFamily = InterFontFamily,
                                                fontSize = 12.sp,
                                                color = SwissTextSecondary
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.width(10.dp))

                                    Button(
                                        onClick = {
                                            onNavigateToChat()
                                            chatViewModel.openFlashcardsDialog()
                                        },
                                        shape = RoundedCornerShape(999.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = SwissPrimaryBlue,
                                            contentColor = Color.White
                                        ),
                                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                                        modifier = Modifier
                                            .heightIn(min = 44.dp)
                                            .testTag("studio_generate_from_chat_button")
                                    ) {
                                        Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(15.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "From Chat",
                                            fontFamily = SpaceGroteskFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.5.sp
                                        )
                                    }
                                }
                            }
                        }

                        // Clean White Search Bar
                        item(key = "deck_search") {
                            OutlinedTextField(
                                value = searchQuery,
                                onValueChange = { searchQuery = it },
                                placeholder = {
                                    Text(
                                        "Search decks or concepts...",
                                        fontFamily = InterFontFamily,
                                        color = SwissTextSecondary
                                    )
                                },
                                leadingIcon = {
                                    Icon(Icons.Default.Search, contentDescription = null, tint = SwissPrimaryBlue)
                                },
                                trailingIcon = {
                                    if (searchQuery.isNotEmpty()) {
                                        IconButton(onClick = { searchQuery = "" }) {
                                            Icon(Icons.Default.Close, contentDescription = "Clear search", tint = SwissTextSecondary)
                                        }
                                    }
                                },
                                singleLine = true,
                                shape = RoundedCornerShape(16.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = SwissPrimaryBlue,
                                    unfocusedBorderColor = SwissBorder,
                                    focusedContainerColor = SwissSurface,
                                    unfocusedContainerColor = SwissSurface,
                                    focusedTextColor = SwissTextPrimary,
                                    unfocusedTextColor = SwissTextPrimary
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("flashcards_studio_search_input")
                            )
                        }

                        // Filter Chips
                        item(key = "deck_filters") {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf("All", "In Progress", "Mastered").forEach { filter ->
                                    val isSelected = selectedFilter == filter
                                    FilterChip(
                                        selected = isSelected,
                                        onClick = { selectedFilter = filter },
                                        label = {
                                            Text(
                                                text = filter,
                                                fontFamily = InterFontFamily,
                                                fontWeight = FontWeight.SemiBold,
                                                fontSize = 12.5.sp
                                            )
                                        },
                                        colors = FilterChipDefaults.filterChipColors(
                                            containerColor = SwissSurface,
                                            labelColor = SwissTextSecondary,
                                            selectedContainerColor = if (filter == "Mastered") SwissEmeraldWash else SwissBlueWash,
                                            selectedLabelColor = if (filter == "Mastered") SwissEmerald else SwissPrimaryBlue
                                        ),
                                        border = FilterChipDefaults.filterChipBorder(
                                            enabled = true,
                                            selected = isSelected,
                                            borderColor = SwissBorder,
                                            selectedBorderColor = if (filter == "Mastered") SwissEmerald.copy(alpha = 0.4f) else SwissPrimaryBlue.copy(alpha = 0.4f)
                                        ),
                                        modifier = Modifier.testTag("flashcards_filter_${filter.lowercase().replace(" ", "_")}")
                                    )
                                }
                            }
                        }

                        if (filteredDecks.isEmpty()) {
                            item(key = "empty_decks") {
                                Surface(
                                    shape = RoundedCornerShape(22.dp),
                                    color = SwissSurface,
                                    border = BorderStroke(1.dp, SwissBorder),
                                    shadowElevation = 2.dp,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(28.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(58.dp)
                                                .clip(RoundedCornerShape(18.dp))
                                                .background(SwissBlueWash),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Style,
                                                contentDescription = null,
                                                tint = SwissPrimaryBlue,
                                                modifier = Modifier.size(30.dp)
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(14.dp))
                                        Text(
                                            text = if (savedDecks.isEmpty()) "No Flashcard Decks Yet" else "No Matching Decks",
                                            fontFamily = SpaceGroteskFontFamily,
                                            fontSize = 18.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = SwissTextPrimary
                                        )
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(
                                            text = if (savedDecks.isEmpty()) {
                                                "Open any Chat session and tap Flashcards in the top bar to turn your conversation into an interactive 3D study deck."
                                            } else {
                                                "Try clearing your search or switching filter chips."
                                            },
                                            fontFamily = InterFontFamily,
                                            fontSize = 13.sp,
                                            color = SwissTextSecondary,
                                            textAlign = TextAlign.Center
                                        )
                                        if (savedDecks.isEmpty()) {
                                            Spacer(modifier = Modifier.height(18.dp))
                                            Button(
                                                onClick = {
                                                    onNavigateToChat()
                                                    chatViewModel.openFlashcardsDialog()
                                                },
                                                colors = ButtonDefaults.buttonColors(containerColor = SwissPrimaryBlue),
                                                shape = RoundedCornerShape(999.dp),
                                                modifier = Modifier.heightIn(min = 48.dp)
                                            ) {
                                                Text(
                                                    "Open Chat to Generate",
                                                    fontFamily = SpaceGroteskFontFamily,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        } else {
                            items(filteredDecks, key = { it.localId }) { deck ->
                                SavedFlashcardDeckCard(
                                    deck = deck,
                                    onClick = { activeDeckId = deck.localId },
                                    onExportCsv = {
                                        FlashcardExporter.exportDeckAsCsv(context, deck).onSuccess {
                                            Toast.makeText(context, "CSV ready to export", Toast.LENGTH_SHORT).show()
                                        }.onFailure {
                                            Toast.makeText(context, "Export failed: ${it.message}", Toast.LENGTH_SHORT).show()
                                        }
                                    },
                                    onShareText = {
                                        FlashcardExporter.shareDeckAsText(context, deck).onFailure {
                                            Toast.makeText(context, "Share failed: ${it.message}", Toast.LENGTH_SHORT).show()
                                        }
                                    },
                                    onDelete = {
                                        chatViewModel.deleteFlashcardDeck(deck.localId)
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
