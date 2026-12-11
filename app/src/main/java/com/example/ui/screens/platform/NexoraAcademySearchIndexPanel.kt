package com.example.ui.screens.platform

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.FilterList
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.NexarvisBg
import com.example.ui.theme.NexarvisBorder
import com.example.ui.theme.NexarvisCyan
import com.example.ui.theme.NexarvisPrimaryBlue
import com.example.ui.theme.NexarvisSecondaryText
import com.example.ui.theme.NexarvisSurface
import com.example.ui.theme.NexarvisSurfaceElevated
import com.example.ui.theme.NexarvisWhiteText
import com.example.ui.theme.SpaceGroteskFontFamily

private val QUICK_INDEX_TOPICS = listOf(
    "Newton",
    "Derivative",
    "Maxwell",
    "Quantum",
    "Organic",
    "DNA",
    "Matrix",
    "Thermodynamics",
    "Algorithms"
)

/**
 * Searchable Book & Chapter Index across all 54 curated NEXORA Academy textbooks.
 * Supports instant filtering by subject (Physics, Mathematics, Chemistry, Biology, etc.),
 * difficulty, and multi-keyword search across book metadata, chapter titles, formulas, and summaries.
 */
@Composable
fun AcademySearchableIndexPanel(
    query: String,
    onQueryChange: (String) -> Unit,
    selectedSubject: AcademySubject?,
    onSelectSubject: (AcademySubject?) -> Unit,
    selectedDifficulty: AcademyDifficulty?,
    onSelectDifficulty: (AcademyDifficulty?) -> Unit,
    onOpenChapter: (AcademyBook, Int) -> Unit,
    modifier: Modifier = Modifier
) {
    var groupByBook by rememberSaveable { mutableStateOf(false) }
    val expandedBooks = remember { mutableStateMapOf<String, Boolean>() }

    val subjectCounts = remember { NexoraAcademyCatalog.subjectBookAndChapterCounts() }
    val chapterResults = remember(query, selectedSubject, selectedDifficulty) {
        NexoraAcademyCatalog.searchChapterIndex(
            query = query,
            subject = selectedSubject,
            difficulty = selectedDifficulty
        )
    }
    val groupedByBook = remember(chapterResults) {
        chapterResults.groupBy { it.book }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("academy_searchable_index_panel"),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Section header with live indexed totals
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "Searchable Book & Chapter Index",
                    fontFamily = SpaceGroteskFontFamily,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = NexarvisWhiteText
                )
                Text(
                    text = "${NexoraAcademyCatalog.books.size} books · ${NexoraAcademyCatalog.totalChapterCount} chapters indexed",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 11.sp,
                    color = NexarvisCyan
                )
            }
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = NexarvisSurfaceElevated,
                border = BorderStroke(1.dp, NexarvisCyan.copy(alpha = 0.4f))
            ) {
                Text(
                    text = "${chapterResults.size} ch · ${groupedByBook.size} books",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = NexarvisWhiteText,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                )
            }
        }

        // Unified Search & Filter Card
        Surface(
            color = NexarvisSurface,
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, NexarvisBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    placeholder = {
                        Text(
                            text = "Search chapters, formulas, topics, or book titles...",
                            fontFamily = InterFontFamily,
                            fontSize = 13.sp,
                            color = NexarvisSecondaryText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = "Search Index",
                            tint = NexarvisCyan,
                            modifier = Modifier.size(18.dp)
                        )
                    },
                    trailingIcon = {
                        if (query.isNotBlank()) {
                            IconButton(
                                onClick = { onQueryChange("") },
                                modifier = Modifier.testTag("academy_index_clear_search")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Clear Search",
                                    tint = NexarvisSecondaryText,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = NexarvisCyan,
                        unfocusedBorderColor = NexarvisBorder,
                        focusedContainerColor = NexarvisBg,
                        unfocusedContainerColor = NexarvisBg,
                        focusedTextColor = NexarvisWhiteText,
                        unfocusedTextColor = NexarvisWhiteText,
                        cursorColor = NexarvisCyan
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("academy_index_search_input")
                )

                // Quick topic shortcuts
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    QUICK_INDEX_TOPICS.forEach { topic ->
                        val active = query.equals(topic, ignoreCase = true)
                        IndexChip(
                            label = topic,
                            selected = active,
                            onClick = { onQueryChange(if (active) "" else topic) },
                            testTag = "academy_index_topic_${topic.lowercase()}"
                        )
                    }
                }

                // Subject filters with book counts (Physics, Mathematics, etc.)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    IndexChip(
                        label = "All (${NexoraAcademyCatalog.books.size})",
                        selected = selectedSubject == null,
                        onClick = { onSelectSubject(null) },
                        testTag = "academy_index_subject_all"
                    )
                    AcademySubject.entries.forEach { subj ->
                        val bookCount = subjectCounts[subj]?.first ?: 0
                        IndexChip(
                            label = "${subj.shortLabel} ($bookCount)",
                            selected = selectedSubject == subj,
                            onClick = { onSelectSubject(if (selectedSubject == subj) null else subj) },
                            testTag = "academy_index_subject_${subj.name.lowercase()}"
                        )
                    }
                }

                // Difficulty filter + Chapters vs Grouped-by-Book view mode
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.FilterList,
                        contentDescription = null,
                        tint = NexarvisSecondaryText,
                        modifier = Modifier.size(16.dp)
                    )
                    IndexChip(
                        label = "All Levels",
                        selected = selectedDifficulty == null,
                        onClick = { onSelectDifficulty(null) }
                    )
                    AcademyDifficulty.entries.forEach { diff ->
                        IndexChip(
                            label = diff.displayName,
                            selected = selectedDifficulty == diff,
                            onClick = { onSelectDifficulty(if (selectedDifficulty == diff) null else diff) }
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    IndexChip(
                        label = if (groupByBook) "View: By Book" else "View: Relevant Chapters",
                        selected = true,
                        onClick = { groupByBook = !groupByBook },
                        testTag = "academy_index_view_toggle"
                    )
                }
            }
        }

        // Results surface
        Surface(
            color = NexarvisSurface,
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, NexarvisBorder),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("academy_index_results_container")
        ) {
            if (chapterResults.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoStories,
                        contentDescription = null,
                        tint = NexarvisSecondaryText,
                        modifier = Modifier.size(22.dp)
                    )
                    Text(
                        text = "No matching chapters found",
                        fontFamily = SpaceGroteskFontFamily,
                        fontSize = 14.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = NexarvisWhiteText
                    )
                    Text(
                        text = "Try a broader subject filter (like Physics or Mathematics) or search a topic such as Newton, Calculus, or DNA.",
                        fontFamily = InterFontFamily,
                        fontSize = 12.5.sp,
                        color = NexarvisSecondaryText
                    )
                }
            } else if (groupByBook) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    val bookEntries = groupedByBook.entries.toList()
                    bookEntries.forEachIndexed { idx, (book, matches) ->
                        val isExpanded = expandedBooks[book.key] ?: (query.isNotBlank() || idx < 3)
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { expandedBooks[book.key] = !isExpanded }
                                    .padding(horizontal = 16.dp, vertical = 14.dp)
                                    .testTag("academy_index_book_${book.key}"),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.MenuBook,
                                    contentDescription = null,
                                    tint = NexarvisCyan,
                                    modifier = Modifier.size(18.dp)
                                )
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = book.title,
                                        fontFamily = SpaceGroteskFontFamily,
                                        fontSize = 14.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = NexarvisWhiteText
                                    )
                                    Text(
                                        text = "${book.subject.displayName} · ${book.publisher} · ${matches.size} chapter${if (matches.size == 1) "" else "s"}",
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontSize = 10.5.sp,
                                        color = NexarvisSecondaryText
                                    )
                                }
                                Icon(
                                    imageVector = if (isExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                    contentDescription = if (isExpanded) "Collapse chapters" else "Expand chapters",
                                    tint = NexarvisCyan
                                )
                            }

                            if (isExpanded) {
                                matches.forEach { entry ->
                                    ChapterIndexRow(
                                        entry = entry,
                                        showBookHeader = false,
                                        onClick = { onOpenChapter(entry.book, entry.chapterIndex) }
                                    )
                                }
                            }
                        }
                        if (idx < bookEntries.lastIndex) {
                            HorizontalDivider(thickness = 1.dp, color = NexarvisBorder)
                        }
                    }
                }
            } else {
                Column(modifier = Modifier.fillMaxWidth()) {
                    chapterResults.forEachIndexed { idx, entry ->
                        ChapterIndexRow(
                            entry = entry,
                            showBookHeader = true,
                            onClick = { onOpenChapter(entry.book, entry.chapterIndex) }
                        )
                        if (idx < chapterResults.lastIndex) {
                            HorizontalDivider(thickness = 1.dp, color = NexarvisBorder)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ChapterIndexRow(
    entry: AcademyChapterIndexEntry,
    showBookHeader: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .testTag("academy_index_chapter_${entry.book.key}_${entry.chapter.number}"),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(8.dp),
            color = NexarvisPrimaryBlue.copy(alpha = 0.22f),
            border = BorderStroke(1.dp, NexarvisCyan.copy(alpha = 0.4f))
        ) {
            Text(
                text = "Ch ${entry.chapter.number}",
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = NexarvisCyan,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
            )
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            if (showBookHeader) {
                Text(
                    text = "${entry.book.subject.shortLabel.uppercase()} · ${entry.book.title}",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 10.5.sp,
                    color = NexarvisCyan,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Text(
                text = entry.chapter.title,
                fontFamily = SpaceGroteskFontFamily,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = NexarvisWhiteText
            )
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(NexarvisBg)
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text(
                    text = entry.chapter.keyEquationOrConcept,
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 11.sp,
                    color = NexarvisWhiteText.copy(alpha = 0.92f),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Text(
                text = entry.chapter.summary,
                fontFamily = InterFontFamily,
                fontSize = 12.sp,
                lineHeight = 17.sp,
                color = NexarvisSecondaryText,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }

        Icon(
            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = "Open Chapter",
            tint = NexarvisSecondaryText,
            modifier = Modifier
                .padding(top = 4.dp)
                .size(18.dp)
        )
    }
}

@Composable
private fun IndexChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String? = null
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = if (selected) NexarvisPrimaryBlue else NexarvisSurfaceElevated,
        border = BorderStroke(1.dp, if (selected) NexarvisCyan else NexarvisBorder),
        modifier = Modifier
            .heightIn(min = 36.dp)
            .let { if (testTag != null) it.testTag(testTag) else it }
            .clickable(onClick = onClick)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
        ) {
            Text(
                text = label,
                fontFamily = InterFontFamily,
                fontSize = 12.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = if (selected) Color.White else NexarvisSecondaryText,
                maxLines = 1
            )
        }
    }
}
