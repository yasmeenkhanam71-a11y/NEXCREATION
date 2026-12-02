package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.FlashcardDeck
import com.example.data.model.FlashcardItem
import com.example.data.model.FlashcardMastery
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.SpaceGroteskFontFamily
import com.example.ui.theme.SwissBlueWash
import com.example.ui.theme.SwissBlueWashBorder
import com.example.ui.theme.SwissBorder
import com.example.ui.theme.SwissCoral
import com.example.ui.theme.SwissCoralWash
import com.example.ui.theme.SwissDeepCardBackGradient
import com.example.ui.theme.SwissDeepCardGradient
import com.example.ui.theme.SwissEmerald
import com.example.ui.theme.SwissEmeraldWash
import com.example.ui.theme.SwissPrimaryBlue
import com.example.ui.theme.SwissPrimaryBlueLight
import com.example.ui.theme.SwissSkyAccent
import com.example.ui.theme.SwissSurface
import com.example.ui.theme.SwissSurfaceSubtle
import com.example.ui.theme.SwissTextMuted
import com.example.ui.theme.SwissTextPrimary
import com.example.ui.theme.SwissTextSecondary
import com.example.ui.theme.SwissViolet
import com.example.ui.theme.SwissVioletWash

@Composable
fun InteractiveFlashcardPlayer(
    deck: FlashcardDeck,
    onMarkMastery: (cardId: Int, mastery: FlashcardMastery) -> Unit,
    onUpsertCard: (FlashcardItem) -> Unit,
    onDeleteCard: (cardId: Int) -> Unit,
    onResetMastery: () -> Unit,
    onSessionCompleted: () -> Unit,
    onSpeakText: (String) -> Unit,
    onStopSpeech: () -> Unit,
    onExportCsv: () -> Unit,
    onShareText: () -> Unit,
    onGenerateNew: (() -> Unit)? = null,
    externalAddCardTrigger: Int = 0,
    externalMissedOnly: Boolean? = null,
    onMissedOnlyChanged: ((Boolean) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    var isShuffled by remember(deck.localId) { mutableStateOf(false) }
    var internalMissedOnly by remember(deck.localId) { mutableStateOf(false) }
    val missedOnly = externalMissedOnly ?: internalMissedOnly
    var shuffleSeed by remember(deck.localId) { mutableIntStateOf(0) }
    var currentIndex by remember(deck.localId, missedOnly, shuffleSeed) { mutableIntStateOf(0) }
    var isFlipped by remember(deck.localId, currentIndex) { mutableStateOf(false) }
    var showHint by remember(deck.localId, currentIndex) { mutableStateOf(false) }
    var passCompleted by remember(deck.localId, missedOnly, shuffleSeed) { mutableStateOf(false) }
    var editingCard by remember { mutableStateOf<FlashcardItem?>(null) }
    var showAddCardDialog by remember { mutableStateOf(false) }

    LaunchedEffect(externalAddCardTrigger) {
        if (externalAddCardTrigger > 0) {
            showAddCardDialog = true
        }
    }

    val setMissedOnly: (Boolean) -> Unit = { next ->
        onStopSpeech()
        internalMissedOnly = next
        onMissedOnlyChanged?.invoke(next)
        passCompleted = false
        currentIndex = 0
    }

    val activeCards = remember(deck.cards, isShuffled, missedOnly, shuffleSeed) {
        val filtered = if (missedOnly) {
            deck.cards.filter { it.masteryState != FlashcardMastery.MASTERED }
        } else {
            deck.cards
        }
        if (isShuffled) filtered.shuffled(kotlin.random.Random(shuffleSeed)) else filtered
    }

    LaunchedEffect(activeCards.size) {
        if (activeCards.isNotEmpty() && currentIndex >= activeCards.size) {
            currentIndex = activeCards.lastIndex
        }
    }

    DisposableEffect(Unit) {
        onDispose { onStopSpeech() }
    }

    val masteredCount = deck.cards.count { it.masteryState == FlashcardMastery.MASTERED }
    val totalCount = deck.cards.size
    val animatedProgress by animateFloatAsState(
        targetValue = if (totalCount > 0) masteredCount.toFloat() / totalCount.toFloat() else 0f,
        animationSpec = tween(durationMillis = 380, easing = FastOutSlowInEasing),
        label = "mastery_progress"
    )
    val masteryPercent = (animatedProgress * 100).toInt()

    Column(
        modifier = modifier
            .fillMaxWidth()
            .widthIn(max = 600.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Neo-Swiss Top White Deck Progress Card
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = SwissSurface,
            border = BorderStroke(1.dp, SwissBorder),
            shadowElevation = 4.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Stacked 3D Violet-Blue Icon Badge
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(SwissVioletWash, SwissBlueWash)
                            )
                        )
                        .border(1.dp, SwissViolet.copy(alpha = 0.16f), RoundedCornerShape(16.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Layers,
                        contentDescription = null,
                        tint = SwissViolet,
                        modifier = Modifier.size(30.dp)
                    )
                }

                Spacer(modifier = Modifier.width(14.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = deck.title,
                        fontFamily = SpaceGroteskFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp,
                        lineHeight = 22.sp,
                        color = SwissTextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "$totalCount cards · ${deck.focusLevel}",
                        fontFamily = InterFontFamily,
                        fontSize = 13.sp,
                        color = SwissTextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        LinearProgressIndicator(
                            progress = { animatedProgress },
                            modifier = Modifier
                                .weight(1f)
                                .height(7.dp)
                                .clip(RoundedCornerShape(999.dp)),
                            color = SwissPrimaryBlue,
                            trackColor = SwissSurfaceSubtle
                        )
                        Text(
                            text = "$masteryPercent% mastered",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = SwissTextSecondary
                        )
                    }
                }
            }
        }

        // Subtle Missed Filter indicator chip when active (or inline quick actions when used inside dialog)
        if (onMissedOnlyChanged == null || missedOnly) {
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilterChip(
                    selected = missedOnly,
                    onClick = { setMissedOnly(!missedOnly) },
                    label = {
                        Text(
                            text = if (missedOnly) "Missed Only (${activeCards.size})" else "Missed Only",
                            fontFamily = InterFontFamily,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    },
                    leadingIcon = {
                        Icon(Icons.Default.FilterList, contentDescription = null, modifier = Modifier.size(16.dp))
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        containerColor = SwissSurface,
                        labelColor = SwissTextSecondary,
                        selectedContainerColor = SwissCoralWash,
                        selectedLabelColor = SwissCoral,
                        selectedLeadingIconColor = SwissCoral
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = missedOnly,
                        borderColor = SwissBorder,
                        selectedBorderColor = SwissCoral.copy(alpha = 0.45f)
                    ),
                    modifier = Modifier.testTag("flashcards_missed_filter_chip")
                )

                if (onMissedOnlyChanged == null) {
                    Spacer(modifier = Modifier.weight(1f))
                    Surface(
                        onClick = { showAddCardDialog = true },
                        shape = RoundedCornerShape(12.dp),
                        color = SwissSurface,
                        border = BorderStroke(1.dp, SwissBorder),
                        modifier = Modifier
                            .size(40.dp)
                            .testTag("flashcards_add_card_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.Add, contentDescription = "Add Flashcard", tint = SwissPrimaryBlue, modifier = Modifier.size(20.dp))
                        }
                    }
                    Surface(
                        onClick = onExportCsv,
                        shape = RoundedCornerShape(12.dp),
                        color = SwissSurface,
                        border = BorderStroke(1.dp, SwissBorder),
                        modifier = Modifier
                            .size(40.dp)
                            .testTag("flashcards_export_csv_icon")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.Download, contentDescription = "Export CSV", tint = SwissTextPrimary, modifier = Modifier.size(18.dp))
                        }
                    }
                    Surface(
                        onClick = onShareText,
                        shape = RoundedCornerShape(12.dp),
                        color = SwissSurface,
                        border = BorderStroke(1.dp, SwissBorder),
                        modifier = Modifier
                            .size(40.dp)
                            .testTag("flashcards_share_icon")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.Share, contentDescription = "Share Deck", tint = SwissViolet, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        when {
            activeCards.isEmpty() -> {
                EmptyFilteredDeckCard(
                    isMissedFilterActive = missedOnly && deck.cards.isNotEmpty(),
                    onShowAll = { setMissedOnly(false) },
                    onAddCard = { showAddCardDialog = true }
                )
            }

            passCompleted -> {
                DeckCompletionSummaryCard(
                    deck = deck,
                    masteredCount = masteredCount,
                    onReviewMissed = { setMissedOnly(true) },
                    onRestartDeck = {
                        setMissedOnly(false)
                        onResetMastery()
                    },
                    onExportCsv = onExportCsv,
                    onShareText = onShareText,
                    onGenerateNew = onGenerateNew
                )
            }

            else -> {
                val safeIdx = currentIndex.coerceIn(0, activeCards.lastIndex)
                val currentCard = activeCards[safeIdx]

                // 3D Deep-Navy Layered Flip Card
                Flippable3DFlashcard(
                    card = currentCard,
                    cardIndex = safeIdx + 1,
                    totalCards = activeCards.size,
                    isFlipped = isFlipped,
                    showHint = showHint,
                    onFlip = {
                        onStopSpeech()
                        isFlipped = !isFlipped
                    },
                    onToggleHint = { showHint = !showHint }
                )

                Spacer(modifier = Modifier.height(22.dp))

                // Neo-Swiss 3 Circular Utility Controls (Shuffle · Read · Edit)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(28.dp, Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SwissCircleActionControl(
                        icon = Icons.Default.Shuffle,
                        label = "Shuffle",
                        isActive = isShuffled,
                        onClick = {
                            onStopSpeech()
                            isShuffled = !isShuffled
                            shuffleSeed += 1
                            passCompleted = false
                            currentIndex = 0
                        },
                        testTagName = "flashcards_shuffle_chip"
                    )

                    SwissCircleActionControl(
                        icon = Icons.AutoMirrored.Filled.MenuBook,
                        label = "Read",
                        isActive = false,
                        onClick = {
                            val spoken = if (isFlipped) currentCard.back else currentCard.front
                            onSpeakText(spoken)
                        },
                        testTagName = "flashcard_speak_button"
                    )

                    SwissCircleActionControl(
                        icon = Icons.Default.Edit,
                        label = "Edit",
                        isActive = false,
                        onClick = { editingCard = currentCard },
                        testTagName = "flashcard_edit_button"
                    )
                }

                Spacer(modifier = Modifier.height(22.dp))

                // Primary Active-Recall Pill Buttons (Emerald "Got It" · Coral "Study Again")
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button(
                        onClick = {
                            onStopSpeech()
                            onMarkMastery(currentCard.id, FlashcardMastery.MASTERED)
                            if (safeIdx < activeCards.lastIndex) {
                                currentIndex = safeIdx + 1
                                isFlipped = false
                                showHint = false
                            } else {
                                passCompleted = true
                                onSessionCompleted()
                            }
                        },
                        shape = RoundedCornerShape(999.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SwissEmerald,
                            contentColor = Color.White
                        ),
                        elevation = ButtonDefaults.buttonElevation(
                            defaultElevation = 4.dp,
                            pressedElevation = 1.dp
                        ),
                        contentPadding = PaddingValues(vertical = 15.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 54.dp)
                            .testTag("flashcard_got_it_button")
                    ) {
                        Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(19.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Got It",
                            fontFamily = SpaceGroteskFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                    }

                    Button(
                        onClick = {
                            onStopSpeech()
                            onMarkMastery(currentCard.id, FlashcardMastery.LEARNING)
                            if (safeIdx < activeCards.lastIndex) {
                                currentIndex = safeIdx + 1
                                isFlipped = false
                                showHint = false
                            } else {
                                passCompleted = true
                                onSessionCompleted()
                            }
                        },
                        shape = RoundedCornerShape(999.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SwissCoral,
                            contentColor = Color.White
                        ),
                        elevation = ButtonDefaults.buttonElevation(
                            defaultElevation = 4.dp,
                            pressedElevation = 1.dp
                        ),
                        contentPadding = PaddingValues(vertical = 15.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 54.dp)
                            .testTag("flashcard_study_again_button")
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(19.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Study Again",
                            fontFamily = SpaceGroteskFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Compact Previous / Card Counter / Next navigation bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(
                        onClick = {
                            onStopSpeech()
                            if (safeIdx > 0) {
                                currentIndex = safeIdx - 1
                                isFlipped = false
                                showHint = false
                            }
                        },
                        enabled = safeIdx > 0,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("flashcard_prev_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Previous Card",
                            tint = if (safeIdx > 0) SwissTextSecondary else SwissTextMuted.copy(alpha = 0.45f),
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Prev",
                            fontFamily = InterFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            color = if (safeIdx > 0) SwissTextSecondary else SwissTextMuted.copy(alpha = 0.45f)
                        )
                    }

                    TextButton(
                        onClick = {
                            onStopSpeech()
                            isFlipped = !isFlipped
                        },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("flashcard_flip_button")
                    ) {
                        Text(
                            text = "${safeIdx + 1} / ${activeCards.size}",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.sp,
                            color = SwissPrimaryBlue
                        )
                    }

                    TextButton(
                        onClick = {
                            onStopSpeech()
                            if (safeIdx < activeCards.lastIndex) {
                                currentIndex = safeIdx + 1
                                isFlipped = false
                                showHint = false
                            } else {
                                passCompleted = true
                                onSessionCompleted()
                            }
                        },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("flashcard_next_button")
                    ) {
                        Text(
                            text = if (safeIdx == activeCards.lastIndex) "Finish" else "Next",
                            fontFamily = InterFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            color = SwissPrimaryBlue
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = "Next Card",
                            tint = SwissPrimaryBlue,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }

    editingCard?.let { cardToEdit ->
        FlashcardEditorDialog(
            initialCard = cardToEdit,
            onDismiss = { editingCard = null },
            onSave = { updated ->
                onUpsertCard(updated)
                editingCard = null
            },
            onDelete = {
                onDeleteCard(cardToEdit.id)
                editingCard = null
            }
        )
    }

    if (showAddCardDialog) {
        FlashcardEditorDialog(
            initialCard = null,
            onDismiss = { showAddCardDialog = false },
            onSave = { created ->
                onUpsertCard(created)
                showAddCardDialog = false
            },
            onDelete = null
        )
    }
}

@Composable
private fun SwissCircleActionControl(
    icon: ImageVector,
    label: String,
    isActive: Boolean,
    onClick: () -> Unit,
    testTagName: String
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Surface(
            onClick = onClick,
            shape = CircleShape,
            color = if (isActive) SwissBlueWash else SwissSurface,
            border = BorderStroke(
                width = if (isActive) 1.5.dp else 1.dp,
                color = if (isActive) SwissPrimaryBlue else SwissBorder
            ),
            shadowElevation = if (isActive) 4.dp else 3.dp,
            modifier = Modifier
                .size(56.dp)
                .testTag(testTagName)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = if (isActive) SwissPrimaryBlue else SwissTextPrimary,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
        Text(
            text = label,
            fontFamily = InterFontFamily,
            fontSize = 12.5.sp,
            fontWeight = FontWeight.SemiBold,
            color = if (isActive) SwissPrimaryBlue else SwissTextPrimary
        )
    }
}

@Composable
private fun Flippable3DFlashcard(
    card: FlashcardItem,
    cardIndex: Int,
    totalCards: Int,
    isFlipped: Boolean,
    showHint: Boolean,
    onFlip: () -> Unit,
    onToggleHint: () -> Unit
) {
    val rotation by animateFloatAsState(
        targetValue = if (isFlipped) 180f else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "flashcard_3d_flip"
    )
    val showingBack = rotation > 90f

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 10.dp, vertical = 6.dp)
    ) {
        // Back-most soft translucent stack card (peeking bottom-left)
        Box(
            modifier = Modifier
                .matchParentSize()
                .offset(x = (-10).dp, y = 14.dp)
                .graphicsLayer { rotationZ = -2.6f }
                .clip(RoundedCornerShape(26.dp))
                .background(Color(0xFFDCE8FC))
                .border(1.dp, Color(0xFFC2D6FA), RoundedCornerShape(26.dp))
        )

        // Middle translucent stack card
        Box(
            modifier = Modifier
                .matchParentSize()
                .offset(x = (-5).dp, y = 7.dp)
                .graphicsLayer { rotationZ = -1.3f }
                .clip(RoundedCornerShape(26.dp))
                .background(Color(0xFFC2D7FB))
                .border(1.dp, Color(0xFFA2C2FA), RoundedCornerShape(26.dp))
        )

        // Foreground 3D Deep-Navy Card
        Surface(
            shape = RoundedCornerShape(26.dp),
            color = Color.Transparent,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 340.dp)
                .shadow(
                    elevation = 16.dp,
                    shape = RoundedCornerShape(26.dp),
                    ambientColor = SwissPrimaryBlue.copy(alpha = 0.35f),
                    spotColor = Color(0xFF0A1F5C).copy(alpha = 0.45f)
                )
                .graphicsLayer {
                    rotationY = rotation
                    cameraDistance = 14f * density
                }
                .clip(RoundedCornerShape(26.dp))
                .background(if (showingBack) SwissDeepCardBackGradient else SwissDeepCardGradient)
                .border(
                    width = 1.2.dp,
                    brush = Brush.linearGradient(
                        if (showingBack) {
                            listOf(SwissEmerald.copy(alpha = 0.65f), SwissSkyAccent.copy(alpha = 0.45f))
                        } else {
                            listOf(Color(0xFF63C5FA).copy(alpha = 0.55f), Color.White.copy(alpha = 0.14f))
                        }
                    ),
                    shape = RoundedCornerShape(26.dp)
                )
                .clickable(onClick = onFlip)
                .testTag("flashcard_3d_surface")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .graphicsLayer {
                        if (showingBack) rotationY = 180f
                    }
                    .padding(horizontal = 24.dp, vertical = 22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Top subtle metadata bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = Color.White.copy(alpha = 0.12f),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.16f))
                    ) {
                        Text(
                            text = if (showingBack) "ANSWER · $cardIndex/$totalCards" else card.concept.ifBlank { "CONCEPT" }.uppercase(),
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (showingBack) Color(0xFF6CE5BE) else Color(0xFFBFD9FF),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }

                    MasteryStatusBadge(card.masteryState)
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Luminous Quantum Orbital Emblem on Front Side
                if (!showingBack) {
                    QuantumAtomIllustration(
                        modifier = Modifier.size(116.dp)
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                } else {
                    Spacer(modifier = Modifier.height(8.dp))
                }

                // Main Question / Answer Text
                Text(
                    text = if (showingBack) card.back else card.front,
                    fontFamily = if (showingBack) InterFontFamily else SpaceGroteskFontFamily,
                    fontSize = if (showingBack) 17.sp else 23.sp,
                    lineHeight = if (showingBack) 26.sp else 30.sp,
                    fontWeight = if (showingBack) FontWeight.Medium else FontWeight.Bold,
                    color = Color.White,
                    textAlign = if (showingBack) TextAlign.Start else TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                )

                // Optional Hint toggle on Front
                if (!showingBack && card.hint.isNotBlank()) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = Color.White.copy(alpha = 0.11f),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.22f)),
                        modifier = Modifier
                            .clickable(onClick = onToggleHint)
                            .testTag("flashcard_hint_toggle")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Lightbulb,
                                contentDescription = null,
                                tint = Color(0xFF8BE2FF),
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (showHint) "Hide Hint" else "Show Hint",
                                fontFamily = InterFontFamily,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White.copy(alpha = 0.9f)
                            )
                        }
                    }

                    AnimatedVisibility(
                        visible = showHint,
                        enter = fadeIn() + expandVertically(),
                        exit = fadeOut() + shrinkVertically()
                    ) {
                        Text(
                            text = card.hint,
                            fontFamily = InterFontFamily,
                            fontSize = 12.5.sp,
                            color = Color(0xFFA9D8FF),
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(top = 8.dp, start = 6.dp, end = 6.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                // Bottom Centered Tap to Flip Hint (matching mockup)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.TouchApp,
                        contentDescription = null,
                        tint = Color.White.copy(alpha = 0.72f),
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (showingBack) "Tap to flip back" else "Tap to flip",
                        fontFamily = InterFontFamily,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color.White.copy(alpha = 0.78f)
                    )
                }
            }
        }
    }
}

@Composable
private fun QuantumAtomIllustration(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val rx = size.width * 0.44f
        val ry = size.height * 0.17f

        // Soft ambient sapphire radial glow behind the orbital rings
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0xFF42B8FF).copy(alpha = 0.34f),
                    Color(0xFF4C76F7).copy(alpha = 0.12f),
                    Color.Transparent
                ),
                center = Offset(cx, cy),
                radius = size.minDimension * 0.5f
            ),
            center = Offset(cx, cy),
            radius = size.minDimension * 0.5f
        )

        val angles = listOf(-32f, 32f, 90f)
        val colors = listOf(
            Color(0xFF63D2FF),
            Color(0xFF7B9BFF),
            Color(0xFFA28CFF)
        )

        angles.forEachIndexed { idx, deg ->
            rotate(degrees = deg, pivot = Offset(cx, cy)) {
                // Soft outer halo stroke
                drawOval(
                    color = colors[idx].copy(alpha = 0.28f),
                    topLeft = Offset(cx - rx, cy - ry),
                    size = Size(rx * 2f, ry * 2f),
                    style = Stroke(width = 6.dp.toPx())
                )
                // Crisp luminous orbital ring
                drawOval(
                    color = colors[idx].copy(alpha = 0.92f),
                    topLeft = Offset(cx - rx, cy - ry),
                    size = Size(rx * 2f, ry * 2f),
                    style = Stroke(width = 1.8.dp.toPx())
                )
            }
        }

        // Orbiting luminous electron dots
        drawCircle(color = Color(0xFF8BE2FF), radius = 3.2.dp.toPx(), center = Offset(cx + rx * 0.75f, cy - ry * 1.15f))
        drawCircle(color = Color(0xFFB5A5FF), radius = 2.8.dp.toPx(), center = Offset(cx - rx * 0.72f, cy + ry * 1.1f))
        drawCircle(color = Color.White.copy(alpha = 0.9f), radius = 2.4.dp.toPx(), center = Offset(cx, cy - rx * 0.88f))

        // Radiant nucleus core
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color.White, Color(0xFF7AD7FF), Color.Transparent),
                center = Offset(cx, cy),
                radius = 12.dp.toPx()
            ),
            radius = 12.dp.toPx(),
            center = Offset(cx, cy)
        )
        drawCircle(
            color = Color.White,
            radius = 4.2.dp.toPx(),
            center = Offset(cx, cy)
        )
    }
}

@Composable
private fun MasteryStatusBadge(state: FlashcardMastery) {
    val (label, bg, fg) = when (state) {
        FlashcardMastery.MASTERED -> Triple("MASTERED", SwissEmerald.copy(alpha = 0.25f), Color(0xFF7FF0CB))
        FlashcardMastery.LEARNING -> Triple("REVIEWING", SwissCoral.copy(alpha = 0.25f), Color(0xFFFFA3B1))
        FlashcardMastery.NEW -> Triple("NEW", Color.White.copy(alpha = 0.14f), Color(0xFFC5DCFF))
    }
    Surface(
        shape = RoundedCornerShape(999.dp),
        color = bg,
        border = BorderStroke(1.dp, fg.copy(alpha = 0.35f))
    ) {
        Text(
            text = label,
            fontFamily = JetBrainsMonoFontFamily,
            fontSize = 9.5.sp,
            fontWeight = FontWeight.Bold,
            color = fg,
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
        )
    }
}

@Composable
private fun EmptyFilteredDeckCard(
    isMissedFilterActive: Boolean,
    onShowAll: () -> Unit,
    onAddCard: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = SwissSurface,
        border = BorderStroke(1.dp, SwissBorder),
        shadowElevation = 4.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(58.dp)
                    .clip(CircleShape)
                    .background(SwissEmeraldWash),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.EmojiEvents,
                    contentDescription = null,
                    tint = SwissEmerald,
                    modifier = Modifier.size(30.dp)
                )
            }
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = if (isMissedFilterActive) "All Cards Mastered!" else "This Deck Has No Cards",
                fontFamily = SpaceGroteskFontFamily,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = SwissTextPrimary
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = if (isMissedFilterActive) {
                    "Zero missed cards left in this deck. Switch back to view all cards or export for later."
                } else {
                    "Add a custom flashcard below to start studying."
                },
                fontFamily = InterFontFamily,
                fontSize = 13.sp,
                color = SwissTextSecondary,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(18.dp))
            if (isMissedFilterActive) {
                Button(
                    onClick = onShowAll,
                    shape = RoundedCornerShape(999.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = SwissPrimaryBlue)
                ) {
                    Text("Show All Cards", fontWeight = FontWeight.Bold)
                }
            } else {
                Button(
                    onClick = onAddCard,
                    shape = RoundedCornerShape(999.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = SwissPrimaryBlue)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Add Card", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun DeckCompletionSummaryCard(
    deck: FlashcardDeck,
    masteredCount: Int,
    onReviewMissed: () -> Unit,
    onRestartDeck: () -> Unit,
    onExportCsv: () -> Unit,
    onShareText: () -> Unit,
    onGenerateNew: (() -> Unit)?
) {
    val total = deck.cards.size.coerceAtLeast(1)
    val percent = ((masteredCount * 100f) / total).toInt()
    val hasMissed = masteredCount < deck.cards.size

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = SwissSurface,
        border = BorderStroke(1.2.dp, SwissEmerald.copy(alpha = 0.4f)),
        shadowElevation = 6.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(SwissEmeraldWash),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.EmojiEvents,
                    contentDescription = "Session Complete",
                    tint = SwissEmerald,
                    modifier = Modifier.size(34.dp)
                )
            }
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = "Study Pass Complete!",
                fontFamily = SpaceGroteskFontFamily,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = SwissTextPrimary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "$masteredCount of ${deck.cards.size} concepts mastered ($percent%)",
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = SwissEmerald
            )

            Spacer(modifier = Modifier.height(20.dp))

            if (hasMissed) {
                Button(
                    onClick = onReviewMissed,
                    shape = RoundedCornerShape(999.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = SwissCoral),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 50.dp)
                        .testTag("flashcards_review_missed_button")
                ) {
                    Icon(Icons.Default.Replay, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Review ${deck.cards.size - masteredCount} Missed Cards", fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.height(10.dp))
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onExportCsv,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, SwissBlueWashBorder),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("flashcards_summary_export_csv")
                ) {
                    Icon(Icons.Default.Download, contentDescription = null, tint = SwissPrimaryBlue, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Export CSV", color = SwissPrimaryBlue, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                }

                OutlinedButton(
                    onClick = onShareText,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, SwissViolet.copy(alpha = 0.35f)),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("flashcards_summary_share")
                ) {
                    Icon(Icons.Default.Share, contentDescription = null, tint = SwissViolet, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Share", color = SwissViolet, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                TextButton(
                    onClick = onRestartDeck,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("flashcards_restart_deck_button")
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = null, tint = SwissTextSecondary, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Reset & Restart", color = SwissTextSecondary, fontWeight = FontWeight.SemiBold)
                }

                if (onGenerateNew != null) {
                    TextButton(
                        onClick = onGenerateNew,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("flashcards_generate_another_button")
                    ) {
                        Text("New Deck", color = SwissPrimaryBlue, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun FlashcardEditorDialog(
    initialCard: FlashcardItem?,
    onDismiss: () -> Unit,
    onSave: (FlashcardItem) -> Unit,
    onDelete: (() -> Unit)?
) {
    var front by remember { mutableStateOf(initialCard?.front ?: "") }
    var back by remember { mutableStateOf(initialCard?.back ?: "") }
    var hint by remember { mutableStateOf(initialCard?.hint ?: "") }
    var concept by remember { mutableStateOf(initialCard?.concept ?: "") }
    var difficulty by remember { mutableStateOf(initialCard?.difficulty ?: "Medium") }
    var validationError by remember { mutableStateOf<String?>(null) }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = SwissPrimaryBlue,
        unfocusedBorderColor = SwissBorder,
        focusedContainerColor = SwissSurface,
        unfocusedContainerColor = SwissSurfaceSubtle.copy(alpha = 0.55f),
        focusedTextColor = SwissTextPrimary,
        unfocusedTextColor = SwissTextPrimary,
        focusedLabelColor = SwissPrimaryBlue,
        unfocusedLabelColor = SwissTextSecondary
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SwissSurface,
        titleContentColor = SwissTextPrimary,
        textContentColor = SwissTextPrimary,
        shape = RoundedCornerShape(24.dp),
        title = {
            Text(
                text = if (initialCard == null) "Add Flashcard" else "Edit Flashcard",
                fontFamily = SpaceGroteskFontFamily,
                fontWeight = FontWeight.Bold,
                color = SwissTextPrimary
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = front,
                    onValueChange = {
                        front = it
                        validationError = null
                    },
                    label = { Text("Front (Question / Term)") },
                    minLines = 2,
                    shape = RoundedCornerShape(14.dp),
                    colors = fieldColors,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("flashcard_editor_front_input")
                )

                OutlinedTextField(
                    value = back,
                    onValueChange = {
                        back = it
                        validationError = null
                    },
                    label = { Text("Back (Answer / Explanation)") },
                    minLines = 3,
                    shape = RoundedCornerShape(14.dp),
                    colors = fieldColors,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("flashcard_editor_back_input")
                )

                OutlinedTextField(
                    value = hint,
                    onValueChange = { hint = it },
                    label = { Text("Hint (Optional)") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = fieldColors,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("flashcard_editor_hint_input")
                )

                OutlinedTextField(
                    value = concept,
                    onValueChange = { concept = it },
                    label = { Text("Concept Tag") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = fieldColors,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("flashcard_editor_concept_input")
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Easy", "Medium", "Hard").forEach { level ->
                        FilterChip(
                            selected = difficulty == level,
                            onClick = { difficulty = level },
                            label = { Text(level, fontSize = 12.sp, fontWeight = FontWeight.SemiBold) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = SwissBlueWash,
                                selectedLabelColor = SwissPrimaryBlue
                            )
                        )
                    }
                }

                validationError?.let { err ->
                    Text(
                        text = err,
                        color = SwissCoral,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (front.isBlank() || back.isBlank()) {
                        validationError = "Both Front and Back text are required."
                    } else {
                        onSave(
                            (initialCard ?: FlashcardItem(id = 0)).copy(
                                front = front.trim(),
                                back = back.trim(),
                                hint = hint.trim(),
                                concept = concept.trim().ifBlank { "Custom Concept" },
                                difficulty = difficulty
                            )
                        )
                    }
                },
                shape = RoundedCornerShape(999.dp),
                colors = ButtonDefaults.buttonColors(containerColor = SwissPrimaryBlue),
                modifier = Modifier.testTag("flashcard_editor_save_button")
            ) {
                Text("Save Card", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                if (onDelete != null) {
                    TextButton(
                        onClick = onDelete,
                        modifier = Modifier.testTag("flashcard_editor_delete_button")
                    ) {
                        Icon(Icons.Default.Delete, contentDescription = null, tint = SwissCoral, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Delete", color = SwissCoral, fontWeight = FontWeight.SemiBold)
                    }
                }
                TextButton(onClick = onDismiss) {
                    Text("Cancel", color = SwissTextSecondary)
                }
            }
        }
    )
}
