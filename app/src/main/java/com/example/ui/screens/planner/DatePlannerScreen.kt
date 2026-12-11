package com.example.ui.screens.planner

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.planner.DatePlannerEvent
import com.example.planner.DatePlannerLocalStore
import com.example.planner.PlannerDate
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.SpaceGroteskFontFamily
import com.example.ui.viewmodel.DatePlannerFilter
import com.example.ui.viewmodel.DatePlannerViewModel

private val PlannerCanvasBg = Color(0xFF080D18)
private val PlannerSurfaceCard = Color(0xFF111A2B)
private val PlannerSurfaceElevated = Color(0xFF19243A)
private val PlannerBorder = Color(0xFF23324F)
private val PlannerPrimaryBlue = Color(0xFF4778FF)
private val PlannerCyan = Color(0xFF28C5F5)
private val PlannerViolet = Color(0xFF7565FF)
private val PlannerSuccess = Color(0xFF00D6A0)
private val PlannerWarning = Color(0xFFFFB547)
private val PlannerError = Color(0xFFFF647C)
private val PlannerTextPrimary = Color(0xFFF5F7FF)
private val PlannerTextSecondary = Color(0xFF929DB4)

private val QUICK_PLANNER_COMMANDS = listOf(
    "Schedule reminder for tomorrow",
    "Remind me today at 6:30pm to review notes",
    "Plan team meeting next Monday at 10am",
    "Set deadline in 3 days at 14:00 for release"
)

@Composable
fun DatePlannerScreen(
    onBack: () -> Unit,
    viewModel: DatePlannerViewModel = viewModel(
        factory = DatePlannerViewModel.Factory(DatePlannerLocalStore(LocalContext.current.applicationContext))
    )
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var commandText by remember { mutableStateOf("") }

    val today = remember { PlannerDate.today() }
    val visibleEvents = remember(uiState.events, uiState.selectedFilter) {
        uiState.filteredEvents(today)
    }

    fun executeCommand() {
        val cmd = commandText.trim()
        if (cmd.isNotBlank()) {
            viewModel.submitCommand(cmd)
            commandText = ""
        }
    }

    BackHandler { onBack() }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF0B1325), PlannerCanvasBg, Color(0xFF060A13))
                )
            )
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
            // Top Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(PlannerSurfaceCard)
                            .testTag("date_planner_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = PlannerTextPrimary
                        )
                    }
                    Column {
                        Text(
                            text = "NEXORA Date Planner",
                            fontFamily = SpaceGroteskFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 19.sp,
                            color = PlannerTextPrimary
                        )
                        Text(
                            text = "${uiState.upcomingCount(today)} upcoming · Local JSON synced",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 11.sp,
                            color = PlannerCyan
                        )
                    }
                }

                IconButton(
                    onClick = { viewModel.toggleJsonInspector() },
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(
                            if (uiState.showJsonInspector) PlannerPrimaryBlue.copy(alpha = 0.25f)
                            else PlannerSurfaceCard
                        )
                        .testTag("date_planner_json_toggle")
                ) {
                    Icon(
                        imageVector = Icons.Default.Code,
                        contentDescription = "Toggle local JSON state inspector",
                        tint = if (uiState.showJsonInspector) PlannerCyan else PlannerTextSecondary
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Main scrollable body
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .testTag("date_planner_list"),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
                // Command Input Console Card
                item(key = "planner_command_console") {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = PlannerSurfaceCard,
                        border = BorderStroke(1.dp, PlannerPrimaryBlue.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CalendarMonth,
                                    contentDescription = null,
                                    tint = PlannerCyan,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "COMMAND SCHEDULER",
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = PlannerCyan
                                )
                            }

                            OutlinedTextField(
                                value = commandText,
                                onValueChange = { commandText = it },
                                placeholder = {
                                    Text(
                                        text = "e.g., Schedule reminder for tomorrow at 9am",
                                        color = PlannerTextSecondary,
                                        fontSize = 13.sp
                                    )
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("date_planner_command_input"),
                                shape = RoundedCornerShape(14.dp),
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                                keyboardActions = KeyboardActions(onSend = { executeCommand() }),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = PlannerCyan,
                                    unfocusedBorderColor = PlannerBorder,
                                    focusedTextColor = PlannerTextPrimary,
                                    unfocusedTextColor = PlannerTextPrimary,
                                    focusedContainerColor = PlannerSurfaceElevated,
                                    unfocusedContainerColor = PlannerSurfaceElevated
                                ),
                                trailingIcon = {
                                    IconButton(
                                        onClick = { executeCommand() },
                                        enabled = commandText.isNotBlank(),
                                        modifier = Modifier.testTag("date_planner_submit_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.Send,
                                            contentDescription = "Schedule task command",
                                            tint = if (commandText.isNotBlank()) PlannerCyan else PlannerTextSecondary
                                        )
                                    }
                                }
                            )

                            // Quick command chips
                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                items(QUICK_PLANNER_COMMANDS) { suggestion ->
                                    Surface(
                                        shape = RoundedCornerShape(999.dp),
                                        color = PlannerSurfaceElevated,
                                        border = BorderStroke(1.dp, PlannerBorder),
                                        modifier = Modifier
                                            .defaultMinSize(minHeight = 36.dp)
                                            .clip(RoundedCornerShape(999.dp))
                                            .clickable { commandText = suggestion }
                                    ) {
                                        Text(
                                            text = suggestion,
                                            fontFamily = InterFontFamily,
                                            fontSize = 11.5.sp,
                                            color = PlannerTextSecondary,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                        )
                                    }
                                }
                            }

                            AnimatedVisibility(visible = !uiState.lastParsedSummary.isNullOrBlank()) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = PlannerSuccess.copy(alpha = 0.14f),
                                    border = BorderStroke(1.dp, PlannerSuccess.copy(alpha = 0.45f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.EventAvailable,
                                            contentDescription = null,
                                            tint = PlannerSuccess,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Text(
                                            text = uiState.lastParsedSummary.orEmpty(),
                                            fontFamily = InterFontFamily,
                                            fontSize = 12.sp,
                                            color = PlannerTextPrimary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Compact Stats Row
                item(key = "planner_stats_row") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        PlannerStatTile(
                            label = "Upcoming",
                            value = uiState.upcomingCount(today).toString(),
                            accent = PlannerCyan,
                            modifier = Modifier.weight(1f)
                        )
                        PlannerStatTile(
                            label = "Today",
                            value = uiState.todayCount(today).toString(),
                            accent = PlannerPrimaryBlue,
                            modifier = Modifier.weight(1f)
                        )
                        PlannerStatTile(
                            label = "Completed",
                            value = uiState.completedCount.toString(),
                            accent = PlannerSuccess,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // Collapsible Local JSON State Inspector
                if (uiState.showJsonInspector) {
                    item(key = "planner_json_inspector") {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = Color(0xFF0A1020),
                            border = BorderStroke(1.dp, PlannerCyan.copy(alpha = 0.4f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("date_planner_json_inspector")
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(
                                            text = "LOCAL JSON STATE",
                                            fontFamily = JetBrainsMonoFontFamily,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = PlannerCyan
                                        )
                                        Text(
                                            text = uiState.storageFileName,
                                            fontFamily = JetBrainsMonoFontFamily,
                                            fontSize = 10.sp,
                                            color = PlannerTextSecondary
                                        )
                                    }
                                    Button(
                                        onClick = {
                                            clipboard.setText(AnnotatedString(uiState.rawJsonPreview))
                                            Toast.makeText(context, "Planner JSON copied", Toast.LENGTH_SHORT).show()
                                        },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = PlannerSurfaceElevated,
                                            contentColor = PlannerCyan
                                        ),
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                        modifier = Modifier.testTag("date_planner_copy_json_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.ContentCopy,
                                            contentDescription = "Copy JSON",
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Copy JSON", fontSize = 11.5.sp)
                                    }
                                }

                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(Color(0xFF060B16))
                                        .horizontalScroll(rememberScrollState())
                                        .padding(12.dp)
                                ) {
                                    Text(
                                        text = uiState.rawJsonPreview.ifBlank { "{\n  \"events\": []\n}" },
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontSize = 11.sp,
                                        lineHeight = 16.sp,
                                        color = Color(0xFFA5F3FC)
                                    )
                                }
                            }
                        }
                    }
                }

                // Filter Bar
                item(key = "planner_filters") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        LazyRow(
                            modifier = Modifier.weight(1f),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(DatePlannerFilter.entries) { filter ->
                                val selected = uiState.selectedFilter == filter
                                FilterChip(
                                    selected = selected,
                                    onClick = { viewModel.selectFilter(filter) },
                                    label = {
                                        Text(
                                            text = filter.label,
                                            fontSize = 12.sp,
                                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
                                        )
                                    },
                                    colors = FilterChipDefaults.filterChipColors(
                                        containerColor = PlannerSurfaceCard,
                                        labelColor = PlannerTextSecondary,
                                        selectedContainerColor = PlannerPrimaryBlue.copy(alpha = 0.25f),
                                        selectedLabelColor = PlannerTextPrimary
                                    ),
                                    border = FilterChipDefaults.filterChipBorder(
                                        enabled = true,
                                        selected = selected,
                                        borderColor = PlannerBorder,
                                        selectedBorderColor = PlannerCyan.copy(alpha = 0.7f)
                                    ),
                                    modifier = Modifier.testTag("planner_filter_${filter.name.lowercase()}")
                                )
                            }
                        }

                        if (uiState.completedCount > 0) {
                            TextButton(
                                onClick = { viewModel.clearCompleted() },
                                modifier = Modifier.testTag("date_planner_clear_completed")
                            ) {
                                Text("Clear done", color = PlannerError, fontSize = 12.sp)
                            }
                        }
                    }
                }

                // Event List or Empty State
                if (visibleEvents.isEmpty()) {
                    item(key = "planner_empty") {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = PlannerSurfaceCard,
                            border = BorderStroke(1.dp, PlannerBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(28.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CalendarMonth,
                                    contentDescription = null,
                                    tint = PlannerCyan.copy(alpha = 0.75f),
                                    modifier = Modifier.size(38.dp)
                                )
                                Text(
                                    text = "No scheduled events yet",
                                    fontFamily = SpaceGroteskFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp,
                                    color = PlannerTextPrimary
                                )
                                Text(
                                    text = "Type a command like \"Schedule reminder for tomorrow\" above to create your first task event.",
                                    fontFamily = InterFontFamily,
                                    fontSize = 12.5.sp,
                                    color = PlannerTextSecondary
                                )
                            }
                        }
                    }
                } else {
                    items(visibleEvents, key = { it.id }) { event ->
                        DatePlannerEventCard(
                            event = event,
                            today = today,
                            onToggleComplete = { viewModel.toggleCompleted(event.id) },
                            onDelete = { viewModel.deleteEvent(event.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PlannerStatTile(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = PlannerSurfaceCard,
        border = BorderStroke(1.dp, PlannerBorder)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = value,
                fontFamily = SpaceGroteskFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                color = accent
            )
            Text(
                text = label,
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 10.5.sp,
                color = PlannerTextSecondary
            )
        }
    }
}

@Composable
private fun DatePlannerEventCard(
    event: DatePlannerEvent,
    today: PlannerDate,
    onToggleComplete: () -> Unit,
    onDelete: () -> Unit
) {
    val parsedDate = remember(event.dateIso) { PlannerDate.parseIso(event.dateIso) }
    val dateLabel = parsedDate?.displayLabel(today) ?: event.dateIso
    val categoryColor = when (event.category) {
        "Reminder" -> PlannerCyan
        "Meeting" -> PlannerPrimaryBlue
        "Study" -> PlannerViolet
        "Deadline" -> PlannerWarning
        "Personal" -> PlannerSuccess
        else -> PlannerTextSecondary
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = if (event.isCompleted) PlannerSurfaceCard.copy(alpha = 0.65f) else PlannerSurfaceCard,
        border = BorderStroke(
            1.dp,
            if (event.isCompleted) PlannerBorder.copy(alpha = 0.55f) else categoryColor.copy(alpha = 0.38f)
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("planner_event_card_${event.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // 48dp touch-target completion toggle
            IconButton(
                onClick = onToggleComplete,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("planner_toggle_${event.id}")
            ) {
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(if (event.isCompleted) PlannerSuccess else Color.Transparent),
                    contentAlignment = Alignment.Center
                ) {
                    Surface(
                        shape = CircleShape,
                        color = if (event.isCompleted) PlannerSuccess else Color.Transparent,
                        border = BorderStroke(
                            1.5.dp,
                            if (event.isCompleted) PlannerSuccess else categoryColor
                        ),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        if (event.isCompleted) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = "Mark incomplete",
                                    tint = Color(0xFF06131C),
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                        }
                    }
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = event.title,
                        fontFamily = SpaceGroteskFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = if (event.isCompleted) PlannerTextSecondary else PlannerTextPrimary,
                        textDecoration = if (event.isCompleted) TextDecoration.LineThrough else TextDecoration.None,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = categoryColor.copy(alpha = 0.16f)
                    ) {
                        Text(
                            text = event.category,
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = categoryColor,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.CalendarMonth,
                            contentDescription = null,
                            tint = PlannerCyan,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = dateLabel,
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 11.5.sp,
                            color = PlannerTextPrimary
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Schedule,
                            contentDescription = null,
                            tint = PlannerTextSecondary,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = event.timeLabel,
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 11.5.sp,
                            color = PlannerTextSecondary
                        )
                    }
                }

                Text(
                    text = "\"${event.rawCommand}\"",
                    fontFamily = InterFontFamily,
                    fontSize = 11.sp,
                    color = PlannerTextSecondary.copy(alpha = 0.8f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            IconButton(
                onClick = onDelete,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("planner_delete_${event.id}")
            ) {
                Icon(
                    imageVector = Icons.Default.DeleteOutline,
                    contentDescription = "Delete event ${event.title}",
                    tint = PlannerTextSecondary
                )
            }
        }
    }
}
