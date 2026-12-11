package com.example.ui.screens.search

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Engineering
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShowChart
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.ai.NexoraDedicatedAiMode
import com.example.ui.screens.platform.NexoraAcademyCatalog

data class GlobalSearchResult(
    val title: String,
    val subtitle: String,
    val category: String, // "Divisions", "AI Modes", "Academy", "Workspace"
    val route: String,
    val icon: ImageVector,
    val keywords: String = ""
)

val DEFAULT_SEARCH_ITEMS: List<GlobalSearchResult> = listOf(
    GlobalSearchResult(
        title = "NEXORA Kids Learning Hub",
        subtitle = "Nursery rhymes audio player, kids mini-games & discipline habits",
        category = "Academy",
        route = "kids_learning",
        icon = Icons.Default.School,
        keywords = "kids rhyme rhymes song audio music game games counting phonics memory discipline habits manners"
    ),
    GlobalSearchResult(
        title = "NEXORA Code Academy",
        subtitle = "20 languages, Python Studio IDE, AI Coding Teacher & Ethical Cyber Labs",
        category = "Academy",
        route = "code_academy",
        icon = Icons.Default.Code,
        keywords = "code academy python java javascript kotlin rust sql cyber hacking mentor ide challenge project builder"
    ),
    // 5 Core Platform Divisions
    GlobalSearchResult(
        title = "NEXORA Prism",
        subtitle = "Crypto analytics, live markets, PDF/CSV reports & API Studio",
        category = "Divisions",
        route = "nexora_prism",
        icon = Icons.Default.ShowChart,
        keywords = "crypto bitcoin market dominance chart portfolio alerts api report"
    ),
    GlobalSearchResult(
        title = "NEXORA Tools",
        subtitle = "30+ utilities: PDF, image, WCAG color, quadratic, JWT & EVM decoder",
        category = "Divisions",
        route = "nexora_tools",
        icon = Icons.Default.Build,
        keywords = "utilities converter calculator regex json csv jwt wcag pdf image"
    ),
    GlobalSearchResult(
        title = "NEXORA Solutions",
        subtitle = "Enterprise software, AI engineering, UI/UX & 12-stage Client Portal",
        category = "Divisions",
        route = "nexora_solutions",
        icon = Icons.Default.Engineering,
        keywords = "software agency consulting quote client portal enterprise cloud"
    ),
    GlobalSearchResult(
        title = "NEXORA Labs",
        subtitle = "Research papers, Live Sandbox, Experiment Studio & Innovation Tracker",
        category = "Divisions",
        route = "nexora_labs",
        icon = Icons.Default.Science,
        keywords = "research papers experiments hypothesis prototypes innovation sandbox"
    ),
    GlobalSearchResult(
        title = "NEXORA Academy",
        subtitle = "Open textbooks, Interactive Periodic Table, Physics & Geometry Labs",
        category = "Divisions",
        route = "nexora_academy",
        icon = Icons.Default.School,
        keywords = "textbooks openstax mit periodic table physics geometry quiz courses"
    ),

    // Core Workspace Command Destinations
    GlobalSearchResult(
        title = "AI Chat & Reasoning",
        subtitle = "Dual-mode Chat & Step-by-Step Logical Reasoning Command Centre",
        category = "Workspace",
        route = "chat",
        icon = Icons.Default.Chat,
        keywords = "chat ai reasoning claude gemini assistant prompt conversation"
    ),
    GlobalSearchResult(
        title = "Date Planner",
        subtitle = "Schedule reminders & upcoming tasks with local JSON state",
        category = "Workspace",
        route = "date_planner",
        icon = Icons.Default.CalendarMonth,
        keywords = "date planner schedule reminder tomorrow calendar tasks json events"
    ),
    GlobalSearchResult(
        title = "NexLive Voice",
        subtitle = "Hands-free live AI voice, personas & Camera Homework Solver",
        category = "Workspace",
        route = "voice_conversation",
        icon = Icons.Default.GraphicEq,
        keywords = "nexlive voice speak microphone live audio talk homework solver assistant"
    ),
    GlobalSearchResult(
        title = "NEXARVIS Command Centre",
        subtitle = "Autonomous orchestration, system intelligence & quick workflows",
        category = "Workspace",
        route = "nexarvis",
        icon = Icons.Default.SmartToy,
        keywords = "nexarvis jarvis automation command orchestrator"
    ),
    GlobalSearchResult(
        title = "Study Mode & Quiz",
        subtitle = "Voice-controlled quiz mode, Socratic tutor & exam prep",
        category = "Workspace",
        route = "study_mode",
        icon = Icons.Default.Psychology,
        keywords = "study quiz voice option socratic exam"
    ),
    GlobalSearchResult(
        title = "Flashcard Decks",
        subtitle = "Spaced-repetition decks & active recall practice",
        category = "Workspace",
        route = "flashcards",
        icon = Icons.Default.Style,
        keywords = "flashcards memory cards revision"
    ),
    GlobalSearchResult(
        title = "Code Studio",
        subtitle = "Algorithm workspace, debugging & architecture prototyping",
        category = "Workspace",
        route = "code_studio",
        icon = Icons.Default.Code,
        keywords = "code kotlin python programming ide studio"
    ),
    GlobalSearchResult(
        title = "File & Document Analysis",
        subtitle = "Multimodal document reading, tables & structured extraction",
        category = "Workspace",
        route = "file_analysis",
        icon = Icons.Default.Description,
        keywords = "file pdf excel document analyze summary"
    ),
    GlobalSearchResult(
        title = "AI App & Website Builder",
        subtitle = "Split-screen AI builder, live preview sandbox, code editor & ZIP export",
        category = "Workspace",
        route = "app_web_studio",
        icon = Icons.Default.Layers,
        keywords = "web app html css js react builder preview sandbox"
    ),
    GlobalSearchResult(
        title = "AI Prompt Generator",
        subtitle = "Craft pro prompts for Image, Video, Code, Music, Chat & Study",
        category = "Workspace",
        route = "prompt_generator",
        icon = Icons.Default.AutoAwesome,
        keywords = "prompt generator architect midjourney veo gemini chat code"
    ),
    GlobalSearchResult(
        title = "Plans & Credits",
        subtitle = "Manage NEXORA intelligence tiers and usage",
        category = "Workspace",
        route = "upgrade",
        icon = Icons.Default.WorkspacePremium,
        keywords = "upgrade pro plan credits subscription"
    )
)

/**
 * Pure-Kotlin searchable ecosystem index spanning Divisions, 9 Dedicated AI Modes,
 * Workspace hubs, and real Academy textbooks.
 */
fun buildNexoraGlobalSearchIndex(): List<GlobalSearchResult> {
    val dedicatedAiModeResults = NexoraDedicatedAiMode.entries.map { mode ->
        GlobalSearchResult(
            title = mode.title,
            subtitle = mode.subtitle,
            category = "AI Modes",
            route = "chat",
            icon = Icons.Default.AutoAwesome,
            keywords = "${mode.id} ${mode.defaultMode.label} ai specialist"
        )
    }
    val academyBookResults = NexoraAcademyCatalog.books.map { book ->
        GlobalSearchResult(
            title = book.title,
            subtitle = "${book.subject.displayName} • ${book.authors} (${book.publicationYear})",
            category = "Academy",
            route = "nexora_academy",
            icon = Icons.Default.MenuBook,
            keywords = "${book.subject.displayName} ${book.publisher} ${book.difficulty.displayName} textbook"
        )
    }
    return DEFAULT_SEARCH_ITEMS + dedicatedAiModeResults + academyBookResults
}

fun filterNexoraGlobalSearch(
    items: List<GlobalSearchResult>,
    query: String,
    selectedCategory: String = "All"
): List<GlobalSearchResult> {
    val q = query.trim()
    val byCategory = if (selectedCategory.equals("All", ignoreCase = true)) {
        items
    } else {
        items.filter { it.category.equals(selectedCategory, ignoreCase = true) }
    }
    if (q.isEmpty()) {
        return byCategory.take(18)
    }
    return byCategory.filter { item ->
        item.title.contains(q, ignoreCase = true) ||
            item.subtitle.contains(q, ignoreCase = true) ||
            item.category.contains(q, ignoreCase = true) ||
            item.keywords.contains(q, ignoreCase = true)
    }.take(30)
}

private val SearchDialogBg = Color(0xFF080D18)
private val SearchCardBg = Color(0xFF111A2B)
private val SearchCardBorder = Color(0xFF1E2B44)
private val SearchPrimaryBlue = Color(0xFF4778FF)
private val SearchCyan = Color(0xFF28C5F5)
private val SearchViolet = Color(0xFF7565FF)
private val SearchTextPrimary = Color(0xFFF5F7FF)
private val SearchTextSecondary = Color(0xFF929DB4)

@Composable
fun GlobalSearchDialog(
    onNavigate: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var query by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("All") }
    val categories = remember { listOf("All", "Divisions", "AI Modes", "Academy", "Workspace") }
    val recentSearches = remember {
        mutableStateListOf("NEXORA Prism", "Periodic Table", "Mathematics Tutor", "WCAG Color")
    }

    val fullIndex = remember { buildNexoraGlobalSearchIndex() }
    val filteredResults = remember(query, selectedCategory, fullIndex) {
        filterNexoraGlobalSearch(fullIndex, query, selectedCategory)
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .height(600.dp)
                .testTag("global_search_dialog"),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = SearchDialogBg),
            border = BorderStroke(1.dp, SearchPrimaryBlue.copy(alpha = 0.45f))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                // Search Bar Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = query,
                        onValueChange = { query = it },
                        placeholder = {
                            Text(
                                "Search Divisions, AI Modes, Textbooks, Tools...",
                                color = SearchTextSecondary,
                                fontSize = 13.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("global_search_input"),
                        shape = RoundedCornerShape(16.dp),
                        leadingIcon = {
                            Icon(Icons.Default.Search, contentDescription = null, tint = SearchCyan)
                        },
                        trailingIcon = {
                            if (query.isNotBlank()) {
                                IconButton(onClick = { query = "" }) {
                                    Icon(
                                        Icons.Default.Close,
                                        contentDescription = "Clear search",
                                        tint = SearchTextSecondary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = SearchCyan,
                            unfocusedBorderColor = SearchCardBorder,
                            focusedTextColor = SearchTextPrimary,
                            unfocusedTextColor = SearchTextPrimary,
                            focusedContainerColor = SearchCardBg,
                            unfocusedContainerColor = SearchCardBg
                        ),
                        singleLine = true
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(SearchCardBg)
                            .testTag("global_search_close")
                    ) {
                        Icon(Icons.Default.Close, contentDescription = "Close search", tint = SearchTextPrimary)
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Category Filter Chips
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(horizontal = 2.dp)
                ) {
                    items(categories) { category ->
                        val selected = selectedCategory == category
                        FilterChip(
                            selected = selected,
                            onClick = { selectedCategory = category },
                            label = {
                                Text(
                                    category,
                                    fontSize = 12.sp,
                                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = SearchCardBg,
                                labelColor = SearchTextSecondary,
                                selectedContainerColor = SearchPrimaryBlue.copy(alpha = 0.24f),
                                selectedLabelColor = SearchTextPrimary
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selected,
                                borderColor = SearchCardBorder,
                                selectedBorderColor = SearchCyan.copy(alpha = 0.7f)
                            )
                        )
                    }
                }

                // Recent Quick Searches when input is blank
                if (query.isBlank() && recentSearches.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        items(recentSearches) { recent ->
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = SearchCardBg,
                                border = BorderStroke(1.dp, SearchCardBorder),
                                modifier = Modifier.clickable { query = recent }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Icon(
                                        Icons.Default.History,
                                        contentDescription = null,
                                        tint = SearchTextSecondary,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Text(recent, fontSize = 11.sp, color = SearchTextSecondary)
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = if (query.isBlank()) {
                        "NEXORA ECOSYSTEM (${filteredResults.size} SHOWN • ${fullIndex.size} INDEXED)"
                    } else {
                        "MATCHING RESULTS (${filteredResults.size})"
                    },
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = SearchTextSecondary
                )

                Spacer(modifier = Modifier.height(8.dp))

                if (filteredResults.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                Icons.Default.Search,
                                contentDescription = null,
                                tint = SearchTextSecondary,
                                modifier = Modifier.size(36.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "No matches for \"$query\"",
                                color = SearchTextPrimary,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "Try searching Prism, Tools, Calculus, or Coding Assistant.",
                                color = SearchTextSecondary,
                                fontSize = 12.sp
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(filteredResults) { item ->
                            val badgeColor = when (item.category) {
                                "Divisions" -> SearchCyan
                                "AI Modes" -> SearchViolet
                                "Academy" -> Color(0xFF00D6A0)
                                else -> SearchPrimaryBlue
                            }
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        if (query.isNotBlank() && !recentSearches.contains(query.trim())) {
                                            recentSearches.add(0, query.trim())
                                            if (recentSearches.size > 6) recentSearches.removeAt(recentSearches.lastIndex)
                                        }
                                        onDismiss()
                                        onNavigate(item.route)
                                    }
                                    .testTag("search_result_${item.route}"),
                                shape = RoundedCornerShape(14.dp),
                                color = SearchCardBg,
                                border = BorderStroke(1.dp, SearchCardBorder)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(38.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(badgeColor.copy(alpha = 0.18f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            item.icon,
                                            contentDescription = null,
                                            tint = badgeColor,
                                            modifier = Modifier.size(19.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                text = item.title,
                                                fontWeight = FontWeight.Bold,
                                                color = SearchTextPrimary,
                                                fontSize = 13.5.sp,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.weight(1f, fill = false)
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Surface(
                                                shape = RoundedCornerShape(5.dp),
                                                color = badgeColor.copy(alpha = 0.16f)
                                            ) {
                                                Text(
                                                    text = item.category,
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                                    fontSize = 9.sp,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = badgeColor
                                                )
                                            }
                                        }
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = item.subtitle,
                                            fontSize = 11.5.sp,
                                            color = SearchTextSecondary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
