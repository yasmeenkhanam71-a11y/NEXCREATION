package com.example.ui.screens.admin

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.entity.SystemLogEntity
import com.example.data.local.entity.UserEntity
import com.example.ui.screens.dashboard.MetricMiniCard
import com.example.ui.theme.PrimaryIndigo
import com.example.ui.theme.SecondaryCyan
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.viewmodel.AdminViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminScreen(
    adminViewModel: AdminViewModel,
    onBack: () -> Unit
) {
    val uiState by adminViewModel.uiState.collectAsStateWithLifecycle()
    val users by adminViewModel.users.collectAsStateWithLifecycle()
    val logs by adminViewModel.logs.collectAsStateWithLifecycle()
    val totalReqs by adminViewModel.totalRequests.collectAsStateWithLifecycle()
    val successReqs by adminViewModel.successRequests.collectAsStateWithLifecycle()
    val failedReqs by adminViewModel.failedRequests.collectAsStateWithLifecycle()
    val totalUsers by adminViewModel.totalUsersCount.collectAsStateWithLifecycle()

    val tabs = listOf("Analytics", "Users", "Logs", "Settings")

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.AdminPanelSettings,
                            contentDescription = null,
                            tint = SecondaryCyan,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Admin Control Console", fontWeight = FontWeight.Bold)
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            TabRow(
                selectedTabIndex = uiState.selectedTab,
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = PrimaryIndigo
            ) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = uiState.selectedTab == index,
                        onClick = { adminViewModel.selectTab(index) },
                        text = {
                            Text(
                                text = title,
                                fontWeight = if (uiState.selectedTab == index) FontWeight.Bold else FontWeight.Normal,
                                fontSize = 13.sp
                            )
                        }
                    )
                }
            }

            AnimatedVisibility(visible = uiState.statusMessage != null) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF10B981).copy(alpha = 0.15f))
                ) {
                    Text(
                        text = uiState.statusMessage ?: "",
                        color = Color(0xFF10B981),
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }

            when (uiState.selectedTab) {
                0 -> AdminAnalyticsTab(totalUsers, totalReqs, successReqs, failedReqs)
                1 -> AdminUsersTab(users, uiState.userSearchQuery, adminViewModel)
                2 -> AdminLogsTab(logs, uiState.logFilterLevel, adminViewModel)
                3 -> AdminSettingsTab(uiState, adminViewModel)
            }
        }
    }
}

@Composable
fun AdminAnalyticsTab(
    totalUsers: Int,
    totalReqs: Int,
    successReqs: Int,
    failedReqs: Int
) {
    val successRate = if (totalReqs > 0) (successReqs.toDouble() / totalReqs * 100).toInt() else 100

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text("SYSTEM METRICS OVERVIEW", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = PrimaryIndigo)
        }

        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MetricMiniCard(
                    title = "Total Users",
                    value = totalUsers.toString(),
                    icon = Icons.Default.People,
                    color = PrimaryIndigo,
                    modifier = Modifier.weight(1f)
                )
                MetricMiniCard(
                    title = "AI Requests",
                    value = totalReqs.toString(),
                    icon = Icons.Default.TrendingUp,
                    color = SecondaryCyan,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MetricMiniCard(
                    title = "Success Rate",
                    value = "$successRate%",
                    icon = Icons.Default.CheckCircle,
                    color = Color(0xFF10B981),
                    modifier = Modifier.weight(1f)
                )
                MetricMiniCard(
                    title = "Failed Reqs",
                    value = failedReqs.toString(),
                    icon = Icons.Default.Error,
                    color = Color(0xFFF43F5E),
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("ACTIVE MODEL ARCHITECTURE", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = PrimaryIndigo)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("• LLM Backend: NEXORA 3.5 High-Speed Neural Core (REST + SSE Streaming)", style = MaterialTheme.typography.bodySmall)
                    Text("• Offline Safety Fallback: Deterministic Multilingual Fallback Engine", style = MaterialTheme.typography.bodySmall)
                    Text("• Local Persistence: Encrypted SQLite via Room Framework", style = MaterialTheme.typography.bodySmall)
                    Text("• Voice Engine: Android System SpeechRecognizer & TextToSpeech", style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}

@Composable
fun AdminUsersTab(
    users: List<UserEntity>,
    searchQuery: String,
    adminViewModel: AdminViewModel
) {
    val filtered = remember(users, searchQuery) {
        if (searchQuery.isBlank()) users
        else users.filter { it.name.contains(searchQuery, ignoreCase = true) || it.email.contains(searchQuery, ignoreCase = true) }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { adminViewModel.setUserSearchQuery(it) },
            placeholder = { Text("Search users by name or email...") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("admin_search_users_input"),
            shape = RoundedCornerShape(12.dp)
        )

        Spacer(modifier = Modifier.height(12.dp))

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(filtered, key = { it.id }) { user ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(if (user.isActive) PrimaryIndigo.copy(alpha = 0.15f) else Color.Gray.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = (user.name.firstOrNull() ?: 'U').uppercase(),
                                fontWeight = FontWeight.Bold,
                                color = if (user.isActive) PrimaryIndigo else Color.Gray
                            )
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = user.name, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                            Text(text = user.email, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(
                                text = "Role: ${user.role} • ${if (user.isActive) "Active" else "Disabled"}",
                                fontSize = 11.sp,
                                color = if (user.isActive) Color(0xFF10B981) else Color(0xFFF43F5E)
                            )
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            Button(
                                onClick = { adminViewModel.toggleUserStatus(user.id, user.isActive) },
                                shape = RoundedCornerShape(8.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (user.isActive) Color(0xFFF43F5E).copy(alpha = 0.15f) else Color(0xFF10B981).copy(alpha = 0.15f),
                                    contentColor = if (user.isActive) Color(0xFFF43F5E) else Color(0xFF10B981)
                                ),
                                modifier = Modifier.height(34.dp)
                            ) {
                                Text(if (user.isActive) "Disable" else "Enable", fontSize = 11.sp)
                            }

                            Spacer(modifier = Modifier.height(4.dp))

                            Button(
                                onClick = { adminViewModel.toggleUserRole(user.id, user.role) },
                                shape = RoundedCornerShape(8.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = PrimaryIndigo.copy(alpha = 0.15f),
                                    contentColor = PrimaryIndigo
                                ),
                                modifier = Modifier.height(34.dp)
                            ) {
                                Text(if (user.role == "admin") "Demote" else "Make Admin", fontSize = 11.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AdminLogsTab(
    logs: List<SystemLogEntity>,
    filterLevel: String,
    adminViewModel: AdminViewModel
) {
    val dateFormat = remember { SimpleDateFormat("HH:mm:ss", Locale.getDefault()) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("SYSTEM & AUDIT LOGS (${logs.size})", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = PrimaryIndigo)
            IconButton(onClick = { adminViewModel.clearLogs() }) {
                Icon(Icons.Default.Delete, contentDescription = "Clear logs", tint = Color(0xFFF43F5E))
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        if (logs.isEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Text(
                    text = "No system error logs recorded. All systems operational.",
                    modifier = Modifier.padding(16.dp),
                    style = MaterialTheme.typography.bodySmall
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(logs, key = { it.id }) { log ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "[${log.level}] ${log.tag}",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = when (log.level) {
                                        "ERROR" -> Color(0xFFF43F5E)
                                        "SECURITY" -> Color(0xFFF59E0B)
                                        else -> PrimaryIndigo
                                    }
                                )
                                Text(
                                    text = dateFormat.format(Date(log.timestamp)),
                                    fontSize = 10.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = log.message,
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AdminSettingsTab(
    uiState: com.example.ui.viewmodel.AdminUiState,
    adminViewModel: AdminViewModel
) {
    var rateLimit by remember(uiState.rateLimitPerHour) { mutableFloatStateOf(uiState.rateLimitPerHour.toFloat()) }
    var selectedSafety by remember(uiState.safetyLevel) { mutableStateOf(uiState.safetyLevel) }
    var selectedModel by remember(uiState.defaultModel) { mutableStateOf(uiState.defaultModel) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("GLOBAL AI SYSTEM CONFIGURATION", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = PrimaryIndigo)
                Spacer(modifier = Modifier.height(14.dp))

                Text("Max AI Requests Per Hour: ${rateLimit.toInt()} reqs", style = MaterialTheme.typography.bodyMedium)
                Slider(
                    value = rateLimit,
                    onValueChange = { rateLimit = it },
                    valueRange = 20f..500f,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(14.dp))

                Text("Active Frontier Foundation Model", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                Spacer(modifier = Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = selectedModel == "gemini-3.5-flash",
                        onClick = { selectedModel = "gemini-3.5-flash" },
                        label = { Text("Nexora Ultra 3.5") }
                    )
                    FilterChip(
                        selected = selectedModel == "gemini-3.1-pro-preview",
                        onClick = { selectedModel = "gemini-3.1-pro-preview" },
                        label = { Text("Nexora Pro Reasoning") }
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text("Safety & Content Filtering Level", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                Spacer(modifier = Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = selectedSafety == "STRICT",
                        onClick = { selectedSafety = "STRICT" },
                        label = { Text("Strict Safety (K-12)") }
                    )
                    FilterChip(
                        selected = selectedSafety == "BALANCED",
                        onClick = { selectedSafety = "BALANCED" },
                        label = { Text("Standard Balanced") }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Button(
            onClick = {
                adminViewModel.updateSettings(rateLimit.toInt(), selectedSafety, selectedModel)
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .testTag("save_admin_settings_button"),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = PrimaryIndigo)
        ) {
            Icon(Icons.Default.Settings, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Apply System Settings", fontWeight = FontWeight.Bold)
        }
    }
}
