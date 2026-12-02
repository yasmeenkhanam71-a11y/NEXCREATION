package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.CachedStudyMaterial
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.DarkSurfaceVariant
import com.example.ui.theme.FuturisticCyanAccent
import com.example.ui.theme.FuturisticGoldDark
import com.example.ui.theme.FuturisticGoldLight
import com.example.ui.theme.FuturisticGoldPrimary
import com.example.ui.theme.SecondaryCyan
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OfflineStudyVaultView(
    cachedMaterials: List<CachedStudyMaterial>,
    favoriteMaterials: List<CachedStudyMaterial>,
    onToggleFavorite: (id: Long, isFav: Boolean) -> Unit,
    onDeleteMaterial: (id: Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var searchQuery by remember { mutableStateOf("") }
    var selectedFilterSubject by remember { mutableStateOf("All") }
    var onlyFavorites by remember { mutableStateOf(false) }
    var activeViewingMaterial by remember { mutableStateOf<CachedStudyMaterial?>(null) }

    val baseList = if (onlyFavorites) favoriteMaterials else cachedMaterials
    val filteredMaterials = remember(baseList, searchQuery, selectedFilterSubject) {
        baseList.filter { item ->
            val matchesSubject = selectedFilterSubject == "All" || item.subject.equals(selectedFilterSubject, ignoreCase = true)
            val matchesQuery = searchQuery.isBlank() ||
                    item.title.contains(searchQuery, ignoreCase = true) ||
                    item.contentMarkdown.contains(searchQuery, ignoreCase = true) ||
                    item.topic.contains(searchQuery, ignoreCase = true)
            matchesSubject && matchesQuery
        }
    }

    val subjectList = remember(cachedMaterials) {
        listOf("All") + cachedMaterials.map { it.subject }.distinct()
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("offline_study_vault_container"),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Vault Header Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = DarkSurface),
            border = BorderStroke(1.5.dp, Brush.horizontalGradient(listOf(SecondaryCyan, FuturisticGoldPrimary)))
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(Brush.linearGradient(listOf(SecondaryCyan, Color(0xFF0284C7)))),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Storage,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Offline Study Vault (Room DB)",
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = Color.White
                            )
                            Text(
                                text = "Instant offline access to tutor notes & derivations",
                                fontSize = 11.sp,
                                color = Color.LightGray
                            )
                        }
                    }

                    // Offline Status Badge
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Color(0xFF10B981).copy(alpha = 0.18f),
                        border = BorderStroke(1.dp, Color(0xFF10B981).copy(alpha = 0.5f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.CloudDone,
                                contentDescription = null,
                                tint = Color(0xFF10B981),
                                modifier = Modifier.size(12.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Room Cached",
                                fontWeight = FontWeight.Bold,
                                fontSize = 9.sp,
                                color = Color(0xFF10B981)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "Every tutor derivation, Socratic response, and custom study guide is safely cached locally in your SQLite Room database so you can study anytime without internet.",
                    fontSize = 11.5.sp,
                    color = Color.LightGray,
                    lineHeight = 16.sp
                )
            }
        }

        // Search & Filter Bar
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("Search cached notes, formulas, solutions...") },
            leadingIcon = {
                Icon(Icons.Default.Search, contentDescription = null, tint = Color.Gray)
            },
            trailingIcon = {
                if (searchQuery.isNotBlank()) {
                    IconButton(onClick = { searchQuery = "" }) {
                        Icon(Icons.Default.Delete, contentDescription = "Clear", tint = Color.Gray)
                    }
                }
            },
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = SecondaryCyan,
                unfocusedBorderColor = Color.DarkGray,
                focusedContainerColor = DarkSurface,
                unfocusedContainerColor = DarkSurface
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("offline_vault_search_input"),
            singleLine = true
        )

        // Filter Subject Chips & Favorites Toggle
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.weight(1f)
            ) {
                subjectList.take(6).forEach { sub ->
                    val isSelected = selectedFilterSubject == sub
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (isSelected) SecondaryCyan.copy(alpha = 0.25f) else Color(0xFF1B2233),
                        border = BorderStroke(
                            1.dp,
                            if (isSelected) SecondaryCyan else Color.DarkGray.copy(alpha = 0.4f)
                        ),
                        modifier = Modifier.clickable { selectedFilterSubject = sub }
                    ) {
                        Text(
                            text = sub,
                            fontSize = 11.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                            color = if (isSelected) SecondaryCyan else Color.White,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            // Favorites Only Toggle Chip
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = if (onlyFavorites) FuturisticGoldPrimary.copy(alpha = 0.25f) else Color(0xFF1B2233),
                border = BorderStroke(
                    1.dp,
                    if (onlyFavorites) FuturisticGoldPrimary else Color.DarkGray.copy(alpha = 0.4f)
                ),
                modifier = Modifier.clickable { onlyFavorites = !onlyFavorites }
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (onlyFavorites) Icons.Default.Star else Icons.Default.StarBorder,
                        contentDescription = null,
                        tint = if (onlyFavorites) FuturisticGoldPrimary else Color.Gray,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Favorites",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (onlyFavorites) FuturisticGoldLight else Color.LightGray
                    )
                }
            }
        }

        // Cached Materials List
        if (filteredMaterials.isEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = DarkSurface),
                border = BorderStroke(1.dp, Color.DarkGray.copy(alpha = 0.4f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Default.FolderOpen,
                        contentDescription = null,
                        tint = Color.Gray,
                        modifier = Modifier.size(40.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = if (searchQuery.isNotBlank()) "No matching materials found" else "No cached study notes yet",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Any problem you solve or tutor question you ask is automatically cached here for offline revision.",
                        fontSize = 11.5.sp,
                        color = Color.LightGray,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                filteredMaterials.forEach { item ->
                    CachedMaterialCard(
                        material = item,
                        onView = { activeViewingMaterial = item },
                        onToggleFavorite = { isFav -> onToggleFavorite(item.localId, isFav) },
                        onDelete = { onDeleteMaterial(item.localId) },
                        onCopy = {
                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            val clip = ClipData.newPlainText("Study Note", item.contentMarkdown)
                            clipboard.setPrimaryClip(clip)
                            Toast.makeText(context, "Note copied to clipboard!", Toast.LENGTH_SHORT).show()
                        }
                    )
                }
            }
        }
    }

    // Material Fullscreen Reading Dialog
    activeViewingMaterial?.let { material ->
        AlertDialog(
            onDismissRequest = { activeViewingMaterial = null },
            confirmButton = {
                Button(
                    onClick = { activeViewingMaterial = null },
                    colors = ButtonDefaults.buttonColors(containerColor = FuturisticGoldPrimary, contentColor = Color.Black)
                ) {
                    Text("Close Vault Reader", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        val clip = ClipData.newPlainText("Study Note", material.contentMarkdown)
                        clipboard.setPrimaryClip(clip)
                        Toast.makeText(context, "Copied to clipboard!", Toast.LENGTH_SHORT).show()
                    }
                ) {
                    Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Copy Markdown")
                }
            },
            title = {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = SecondaryCyan.copy(alpha = 0.2f)
                        ) {
                            Text(
                                text = material.subject.uppercase(),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = SecondaryCyan,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }

                        Text(
                            text = SimpleDateFormat("MMM dd, yyyy • HH:mm", Locale.getDefault()).format(Date(material.timestamp)),
                            fontSize = 10.sp,
                            color = Color.Gray
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = material.title,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = Color.White
                    )
                }
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp)
                ) {
                    if (material.sourcePrompt.isNotBlank()) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Color(0xFF1E2538),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Prompt: \"${material.sourcePrompt}\"",
                                fontSize = 11.sp,
                                color = FuturisticGoldLight,
                                fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
                                modifier = Modifier.padding(8.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                    }

                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = Color(0xFF131826),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(300.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp)
                        ) {
                            Text(
                                text = com.example.util.ResponseTextCleaner.cleanStarsAndHashtags(material.contentMarkdown),
                                fontSize = 12.5.sp,
                                color = Color.White,
                                lineHeight = 17.sp
                            )
                        }
                    }
                }
            },
            containerColor = DarkSurface,
            shape = RoundedCornerShape(18.dp)
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CachedMaterialCard(
    material: CachedStudyMaterial,
    onView: () -> Unit,
    onToggleFavorite: (Boolean) -> Unit,
    onDelete: () -> Unit,
    onCopy: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = DarkSurface,
        border = BorderStroke(1.dp, Color.DarkGray.copy(alpha = 0.4f)),
        modifier = modifier
            .fillMaxWidth()
            .clickable { onView() }
            .testTag("cached_material_card_${material.localId}")
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        shape = RoundedCornerShape(4.dp),
                        color = when (material.materialType) {
                            "STEP_BY_STEP_DERIVATION" -> FuturisticGoldPrimary.copy(alpha = 0.2f)
                            "SUMMARY_SHEET" -> SecondaryCyan.copy(alpha = 0.2f)
                            else -> Color(0xFF6366F1).copy(alpha = 0.2f)
                        }
                    ) {
                        Text(
                            text = material.subject.uppercase(),
                            fontSize = 9.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = when (material.materialType) {
                                "STEP_BY_STEP_DERIVATION" -> FuturisticGoldPrimary
                                "SUMMARY_SHEET" -> SecondaryCyan
                                else -> Color(0xFF818CF8)
                            },
                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(6.dp))

                    Text(
                        text = SimpleDateFormat("MMM dd", Locale.getDefault()).format(Date(material.timestamp)),
                        fontSize = 10.sp,
                        color = Color.Gray
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    // Favorite Toggle Button
                    IconButton(
                        onClick = { onToggleFavorite(!material.isFavorite) },
                        modifier = Modifier.size(28.dp)
                    ) {
                        Icon(
                            imageVector = if (material.isFavorite) Icons.Default.Star else Icons.Default.StarBorder,
                            contentDescription = "Favorite",
                            tint = if (material.isFavorite) FuturisticGoldPrimary else Color.Gray,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    // Copy Button
                    IconButton(
                        onClick = onCopy,
                        modifier = Modifier.size(28.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.ContentCopy,
                            contentDescription = "Copy",
                            tint = Color.LightGray,
                            modifier = Modifier.size(16.dp)
                        )
                    }

                    // Delete Button
                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier.size(28.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Delete",
                            tint = Color.Gray,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = material.title,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = com.example.util.ResponseTextCleaner.cleanStarsAndHashtags(material.contentMarkdown).replace("\n", " "),
                fontSize = 11.5.sp,
                color = Color.LightGray,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                lineHeight = 15.sp
            )

            if (material.tags.isNotEmpty()) {
                Spacer(modifier = Modifier.height(6.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    material.tags.forEach { tag ->
                        Surface(
                            shape = RoundedCornerShape(4.dp),
                            color = Color(0xFF1E2538)
                        ) {
                            Text(
                                text = "#$tag",
                                fontSize = 9.sp,
                                color = Color.Gray,
                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
