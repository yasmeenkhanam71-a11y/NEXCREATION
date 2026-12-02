package com.example.ui.screens.chat

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.CurrencyBitcoin
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Engineering
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.entity.ChatConversationEntity
import com.example.data.local.entity.UserEntity
import com.example.ui.components.NexoraLogoBadge
import com.example.ui.theme.FuturisticGoldPrimary
import com.example.ui.theme.PrimaryIndigo
import com.example.ui.theme.SecondaryCyan

enum class ChatFilterCategory(val label: String, val icon: ImageVector) {
    ALL("All", Icons.Default.Chat),
    FAVORITES("Starred", Icons.Default.Star),
    CHAT("Chat", Icons.Default.AutoAwesome),
    IMAGE("Images", Icons.Default.Image),
    AGENT("Agents", Icons.Default.SmartToy),
    STUDY("Study", Icons.Default.School)
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ChatDrawerContent(
    currentUser: UserEntity?,
    conversations: List<ChatConversationEntity>,
    currentConversationId: Long?,
    onSelectConversation: (Long) -> Unit,
    onNewChat: () -> Unit,
    onToggleFavorite: (Long, Boolean) -> Unit,
    onDeleteConversation: (Long) -> Unit,
    onNavigate: (String) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var activeCategory by remember { mutableStateOf(ChatFilterCategory.ALL) }

    val filteredConversations = remember(conversations, searchQuery, activeCategory) {
        conversations.filter { conv ->
            val matchesCategory = when (activeCategory) {
                ChatFilterCategory.ALL -> true
                ChatFilterCategory.FAVORITES -> conv.isFavorite
                ChatFilterCategory.CHAT -> conv.mode.equals("CHAT", ignoreCase = true)
                ChatFilterCategory.IMAGE -> conv.mode.equals("IMAGE", ignoreCase = true) ||
                        conv.title.contains("image", ignoreCase = true) ||
                        conv.title.contains("logo", ignoreCase = true) ||
                        conv.title.contains("photo", ignoreCase = true)
                ChatFilterCategory.AGENT -> conv.mode.equals("AGENT", ignoreCase = true)
                ChatFilterCategory.STUDY -> conv.mode.equals("STUDY", ignoreCase = true) ||
                        conv.mode.equals("VOICE_TUTOR", ignoreCase = true)
            }

            val query = searchQuery.trim()
            val matchesQuery = if (query.isBlank()) {
                true
            } else {
                conv.title.contains(query, ignoreCase = true) ||
                conv.subject.contains(query, ignoreCase = true) ||
                conv.mode.contains(query, ignoreCase = true)
            }

            matchesCategory && matchesQuery
        }
    }

    val favoriteList = filteredConversations.filter { it.isFavorite }
    val regularList = filteredConversations.filter { !it.isFavorite }

    Column(
        modifier = Modifier
            .fillMaxHeight()
            .width(320.dp)
            .background(MaterialTheme.colorScheme.surface)
            .padding(16.dp)
    ) {
        // App Header & Branding
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            NexoraLogoBadge(size = 38.dp, showGlow = false)
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = "CreatorBot",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = FuturisticGoldPrimary
                )
                Text(
                    text = "AI Chatbot & Image Studio",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 11.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // New Chat Button
        Button(
            onClick = onNewChat,
            modifier = Modifier
                .fillMaxWidth()
                .height(44.dp)
                .testTag("new_chat_button"),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = PrimaryIndigo)
        ) {
            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("New Chat", fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.height(10.dp))

        // AI Feature Studios Grid
        Text(
            text = "AI FEATURE STUDIOS",
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.outline
        )
        Spacer(modifier = Modifier.height(6.dp))

        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            StudioChip(icon = Icons.Default.Code, label = "App & Website", color = Color(0xFF6366F1)) { onNavigate("app_web_studio") }
            StudioChip(icon = Icons.Default.PhotoCamera, label = "CameraX Vision", color = FuturisticGoldPrimary) { onNavigate("camera_vision") }
            StudioChip(icon = Icons.Default.MusicNote, label = "Music (Nexora Music)", color = Color(0xFFEC4899)) { onNavigate("music_studio") }
            StudioChip(icon = Icons.Default.Image, label = "Image (Flash)", color = Color(0xFF3B82F6)) { onNavigate("image_studio") }
            StudioChip(icon = Icons.Default.Movie, label = "Video (Nexora Video)", color = Color(0xFF8B5CF6)) { onNavigate("video_studio") }
            StudioChip(icon = Icons.Default.Mic, label = "Live Voice", color = Color(0xFFEF4444)) { onNavigate("voice_conversation") }
            StudioChip(icon = Icons.Default.Translate, label = "Transcribe", color = Color(0xFF10B981)) { onNavigate("audio_transcribe") }
            StudioChip(icon = Icons.Default.School, label = "Study Tutor", color = Color(0xFFF59E0B)) { onNavigate("study_mode") }
            StudioChip(icon = Icons.Default.Engineering, label = "Engineering", color = Color(0xFF0EA5E9)) { onNavigate("engineering_studies") }
            StudioChip(icon = Icons.Default.CurrencyBitcoin, label = "Crypto & QR", color = Color(0xFFF59E0B)) { onNavigate("crypto_currency") }
        }

        Spacer(modifier = Modifier.height(10.dp))
        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
        Spacer(modifier = Modifier.height(8.dp))

        // Search Bar & Filter Header
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 2.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Default.FilterList,
                    contentDescription = null,
                    tint = SecondaryCyan,
                    modifier = Modifier.size(13.dp)
                )
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                    text = "SEARCH & FILTER CHATS",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.outline,
                    letterSpacing = 0.5.sp
                )
            }

            if (searchQuery.isNotBlank() || activeCategory != ChatFilterCategory.ALL) {
                Text(
                    text = "Reset",
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryIndigo,
                    modifier = Modifier
                        .clickable {
                            searchQuery = ""
                            activeCategory = ChatFilterCategory.ALL
                        }
                        .padding(horizontal = 4.dp, vertical = 2.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Search Chat History Bar with Clear Button
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("Search by title, topic, or mode...", fontSize = 11.5.sp) },
            leadingIcon = {
                Icon(
                    Icons.Default.Search,
                    contentDescription = "Search",
                    tint = if (searchQuery.isNotBlank()) SecondaryCyan else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(16.dp)
                )
            },
            trailingIcon = {
                if (searchQuery.isNotBlank()) {
                    IconButton(
                        onClick = { searchQuery = "" },
                        modifier = Modifier.size(24.dp)
                    ) {
                        Icon(
                            Icons.Default.Close,
                            contentDescription = "Clear search",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }
            },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("search_chat_input"),
            shape = RoundedCornerShape(10.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = PrimaryIndigo,
                unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
            )
        )

        Spacer(modifier = Modifier.height(6.dp))

        // Horizontal Filter Chips Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ChatFilterCategory.values().forEach { cat ->
                val isSelected = activeCategory == cat
                val count = when (cat) {
                    ChatFilterCategory.ALL -> conversations.size
                    ChatFilterCategory.FAVORITES -> conversations.count { it.isFavorite }
                    ChatFilterCategory.CHAT -> conversations.count { it.mode.equals("CHAT", ignoreCase = true) }
                    ChatFilterCategory.IMAGE -> conversations.count {
                        it.mode.equals("IMAGE", ignoreCase = true) ||
                        it.title.contains("image", ignoreCase = true) ||
                        it.title.contains("logo", ignoreCase = true) ||
                        it.title.contains("photo", ignoreCase = true)
                    }
                    ChatFilterCategory.AGENT -> conversations.count { it.mode.equals("AGENT", ignoreCase = true) }
                    ChatFilterCategory.STUDY -> conversations.count {
                        it.mode.equals("STUDY", ignoreCase = true) || it.mode.equals("VOICE_TUTOR", ignoreCase = true)
                    }
                }

                FilterChip(
                    selected = isSelected,
                    onClick = { activeCategory = cat },
                    label = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = cat.label,
                                fontSize = 11.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                            )
                            if (count > 0) {
                                Spacer(modifier = Modifier.width(4.dp))
                                Surface(
                                    shape = CircleShape,
                                    color = if (isSelected) PrimaryIndigo else MaterialTheme.colorScheme.surfaceVariant
                                ) {
                                    Text(
                                        text = count.toString(),
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                    )
                                }
                            }
                        }
                    },
                    leadingIcon = {
                        Icon(
                            cat.icon,
                            contentDescription = null,
                            modifier = Modifier.size(12.dp),
                            tint = if (isSelected) PrimaryIndigo else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = PrimaryIndigo.copy(alpha = 0.2f),
                        selectedLabelColor = Color.White
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = isSelected,
                        borderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f),
                        selectedBorderColor = PrimaryIndigo
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        // Session count summary
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 2.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Showing ${filteredConversations.size} of ${conversations.size} saved sessions",
                fontSize = 10.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
            )
        }

        Spacer(modifier = Modifier.height(4.dp))

        // Chat History List
        LazyColumn(
            modifier = Modifier.weight(1f)
        ) {
            if (favoriteList.isNotEmpty()) {
                item {
                    Text(
                        text = "FAVORITES (${favoriteList.size})",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(vertical = 4.dp, horizontal = 4.dp)
                    )
                }
                items(favoriteList, key = { "fav_${it.id}" }) { conv ->
                    ConversationItemRow(
                        conversation = conv,
                        isSelected = conv.id == currentConversationId,
                        onSelect = { onSelectConversation(conv.id) },
                        onToggleFavorite = { onToggleFavorite(conv.id, !conv.isFavorite) },
                        onDelete = { onDeleteConversation(conv.id) }
                    )
                }
                item { Spacer(modifier = Modifier.height(6.dp)) }
            }

            if (regularList.isNotEmpty()) {
                item {
                    Text(
                        text = "RECENT CHATS (${regularList.size})",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(vertical = 4.dp, horizontal = 4.dp)
                    )
                }
                items(regularList, key = { "chat_${it.id}" }) { conv ->
                    ConversationItemRow(
                        conversation = conv,
                        isSelected = conv.id == currentConversationId,
                        onSelect = { onSelectConversation(conv.id) },
                        onToggleFavorite = { onToggleFavorite(conv.id, !conv.isFavorite) },
                        onDelete = { onDeleteConversation(conv.id) }
                    )
                }
            } else if (favoriteList.isEmpty()) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                            modifier = Modifier.size(32.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = if (searchQuery.isNotBlank() || activeCategory != ChatFilterCategory.ALL)
                                "No chats match '$searchQuery' in ${activeCategory.label}"
                            else
                                "No chat history yet.\nStart a new conversation!",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                        if (searchQuery.isNotBlank() || activeCategory != ChatFilterCategory.ALL) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Button(
                                onClick = {
                                    searchQuery = ""
                                    activeCategory = ChatFilterCategory.ALL
                                },
                                shape = RoundedCornerShape(8.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = PrimaryIndigo.copy(alpha = 0.25f))
                            ) {
                                Text("Reset Filters", fontSize = 11.sp, color = Color.White)
                            }
                        }
                    }
                }
            }
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
        Spacer(modifier = Modifier.height(6.dp))

        // Profile & Dashboard Links at Bottom
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .clickable { onNavigate("office_tools") }
                .padding(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Default.Description, contentDescription = "Office Suite", tint = Color(0xFF10B981), modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(10.dp))
            Text("Office Suite (PDF, Word, Excel)", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .clickable { onNavigate("dashboard") }
                .padding(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Default.Dashboard, contentDescription = "Dashboard", tint = PrimaryIndigo, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(10.dp))
            Text("Analytics & Progress", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .clickable { onNavigate("profile") }
                .padding(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(PrimaryIndigo.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Person, contentDescription = "Profile", tint = PrimaryIndigo, modifier = Modifier.size(16.dp))
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = currentUser?.name ?: "Guest User",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = if (currentUser?.isUnlimited == true) "⚡ Unlimited Credits" else "💎 ${currentUser?.credits ?: 150} Credits",
                    style = MaterialTheme.typography.bodySmall,
                    fontSize = 11.sp,
                    color = if (currentUser?.isUnlimited == true) Color(0xFF10B981) else FuturisticGoldPrimary,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        if (currentUser?.isUnlimited != true) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(FuturisticGoldPrimary.copy(alpha = 0.15f))
                    .clickable { onNavigate("upgrade") }
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("⚡ Upgrade VIP Access", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = FuturisticGoldPrimary)
                Text("₹1200 / 3Mo", fontSize = 10.5.sp, fontWeight = FontWeight.ExtraBold, color = FuturisticGoldPrimary)
            }
            Spacer(modifier = Modifier.height(4.dp))
        }

        if (currentUser?.role == "admin") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .clickable { onNavigate("admin") }
                    .padding(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.AdminPanelSettings, contentDescription = "Admin", tint = SecondaryCyan, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(10.dp))
                Text("Admin Dashboard", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold, color = SecondaryCyan)
            }
        }
    }
}

@Composable
fun StudioChip(
    icon: ImageVector,
    label: String,
    color: Color,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .clickable { onClick() },
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = color.copy(alpha = 0.12f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(imageVector = icon, contentDescription = label, tint = color, modifier = Modifier.size(14.dp))
            Spacer(modifier = Modifier.width(5.dp))
            Text(text = label, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = color)
        }
    }
}

@Composable
fun ConversationItemRow(
    conversation: ChatConversationEntity,
    isSelected: Boolean,
    onSelect: () -> Unit,
    onToggleFavorite: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp)
            .clickable { onSelect() },
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) PrimaryIndigo.copy(alpha = 0.12f) else Color.Transparent
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = when (conversation.mode) {
                    "STUDY" -> Icons.Default.School
                    "AGENT" -> Icons.Default.SmartToy
                    "VOICE_TUTOR" -> Icons.Default.Mic
                    else -> Icons.Default.Chat
                },
                contentDescription = null,
                tint = if (isSelected) PrimaryIndigo else MaterialTheme.colorScheme.outline,
                modifier = Modifier.size(16.dp)
            )

            Spacer(modifier = Modifier.width(6.dp))

            Text(
                text = conversation.title,
                style = MaterialTheme.typography.bodySmall,
                color = if (isSelected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )

            IconButton(
                onClick = onToggleFavorite,
                modifier = Modifier.size(22.dp)
            ) {
                Icon(
                    imageVector = if (conversation.isFavorite) Icons.Default.Star else Icons.Outlined.StarOutline,
                    contentDescription = "Favorite",
                    tint = if (conversation.isFavorite) Color(0xFFF59E0B) else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
                    modifier = Modifier.size(14.dp)
                )
            }

            IconButton(
                onClick = onDelete,
                modifier = Modifier.size(22.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Delete",
                    tint = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
                    modifier = Modifier.size(14.dp)
                )
            }
        }
    }
}
