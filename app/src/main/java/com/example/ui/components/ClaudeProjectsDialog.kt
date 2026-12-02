package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.ui.theme.FuturisticCyanAccent
import com.example.ui.theme.FuturisticGoldLight
import com.example.ui.theme.FuturisticGoldPrimary
import com.example.ui.theme.FuturisticPurpleAccent

data class ClaudeProject(
    val id: String,
    val title: String,
    val description: String,
    val customInstructions: String,
    val attachedDocsCount: Int = 0,
    val emoji: String = "📁"
)

/**
 * Claude Projects & Knowledge Base Manager Dialog
 */
@Composable
fun ClaudeProjectsDialog(
    currentProjectId: String?,
    onSelectProject: (ClaudeProject?) -> Unit,
    onDismiss: () -> Unit
) {
    var projects by remember {
        mutableStateOf(
            listOf(
                ClaudeProject(
                    id = "proj_android",
                    title = "Android & Kotlin Architect",
                    description = "Custom workspace with Material 3, Clean Architecture, and Compose design system rules.",
                    customInstructions = "Act as Principal Android Architect. Always write production-ready Jetpack Compose, Kotlin Flow, and M3 design components.",
                    attachedDocsCount = 3,
                    emoji = "📱"
                ),
                ClaudeProject(
                    id = "proj_research",
                    title = "Academic Deep Research",
                    description = "Rigorous literature review, LaTeX mathematical proofs, and peer-reviewed scientific citations.",
                    customInstructions = "Format all explanations with empirical rigor, LaTeX equations, and structured synthesis.",
                    attachedDocsCount = 5,
                    emoji = "🔬"
                ),
                ClaudeProject(
                    id = "proj_creative",
                    title = "Novel & Screenplay Studio",
                    description = "Character arcs, world-building lore, plot outlines, and immersive narrative writing.",
                    customInstructions = "Craft rich sensory descriptions, dynamic character dialogue, and dramatic narrative pacing.",
                    attachedDocsCount = 2,
                    emoji = "✍️"
                )
            )
        )
    }

    var isCreatingNew by remember { mutableStateOf(false) }
    var newTitle by remember { mutableStateOf("") }
    var newDescription by remember { mutableStateOf("") }
    var newInstructions by remember { mutableStateOf("") }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .testTag("claude_projects_dialog"),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF0D0F18)),
            border = androidx.compose.foundation.BorderStroke(1.5.dp, FuturisticGoldPrimary.copy(alpha = 0.5f))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Claude Projects Studio",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        )
                        Text(
                            text = "Custom Workspaces & Knowledge Base Instructions",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = FuturisticGoldLight,
                                fontSize = 10.sp
                            )
                        )
                    }

                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.White)
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                if (isCreatingNew) {
                    // Create New Project Form
                    Text("Create New Project Workspace", fontWeight = FontWeight.Bold, color = FuturisticGoldPrimary, fontSize = 14.sp)
                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = newTitle,
                        onValueChange = { newTitle = it },
                        label = { Text("Project Title") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = newDescription,
                        onValueChange = { newDescription = it },
                        label = { Text("Short Description") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = newInstructions,
                        onValueChange = { newInstructions = it },
                        label = { Text("Custom System Instructions & Knowledge") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 3,
                        shape = RoundedCornerShape(12.dp)
                    )
                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        Button(
                            onClick = { isCreatingNew = false },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF242A3E))
                        ) {
                            Text("Cancel")
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = {
                                if (newTitle.isNotBlank()) {
                                    val created = ClaudeProject(
                                        id = "proj_${System.currentTimeMillis()}",
                                        title = newTitle,
                                        description = newDescription,
                                        customInstructions = newInstructions,
                                        attachedDocsCount = 1,
                                        emoji = "🚀"
                                    )
                                    projects = projects + created
                                    onSelectProject(created)
                                    onDismiss()
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = FuturisticGoldPrimary),
                            enabled = newTitle.isNotBlank()
                        ) {
                            Text("Create & Activate", color = Color.Black, fontWeight = FontWeight.Bold)
                        }
                    }
                } else {
                    // Project List
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(280.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(projects) { proj ->
                            val isSelected = proj.id == currentProjectId

                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        onSelectProject(if (isSelected) null else proj)
                                        onDismiss()
                                    },
                                shape = RoundedCornerShape(14.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isSelected) Color(0xFF222842) else Color(0xFF141826)
                                ),
                                border = androidx.compose.foundation.BorderStroke(
                                    if (isSelected) 1.5.dp else 1.dp,
                                    if (isSelected) FuturisticGoldPrimary else Color(0xFF262D42)
                                )
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                        Text(text = proj.emoji, fontSize = 24.sp)
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Column {
                                            Text(
                                                text = proj.title,
                                                style = MaterialTheme.typography.titleSmall.copy(
                                                    fontWeight = FontWeight.Bold,
                                                    color = if (isSelected) FuturisticGoldPrimary else Color.White
                                                )
                                            )
                                            Text(
                                                text = proj.description,
                                                style = MaterialTheme.typography.bodySmall.copy(
                                                    fontSize = 11.sp,
                                                    color = Color.LightGray
                                                ),
                                                maxLines = 1
                                            )
                                            Row(modifier = Modifier.padding(top = 2.dp), verticalAlignment = Alignment.CenterVertically) {
                                                Icon(Icons.Default.Description, contentDescription = null, tint = FuturisticCyanAccent, modifier = Modifier.size(12.dp))
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text("${proj.attachedDocsCount} Knowledge Files", fontSize = 10.sp, color = FuturisticCyanAccent)
                                            }
                                        }
                                    }

                                    if (isSelected) {
                                        Box(
                                            modifier = Modifier
                                                .size(24.dp)
                                                .clip(CircleShape)
                                                .background(FuturisticGoldPrimary),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(Icons.Default.Check, contentDescription = null, tint = Color.Black, modifier = Modifier.size(16.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Button(
                        onClick = { isCreatingNew = true },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = FuturisticGoldPrimary)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, tint = Color.Black)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("New Project Workspace", color = Color.Black, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
