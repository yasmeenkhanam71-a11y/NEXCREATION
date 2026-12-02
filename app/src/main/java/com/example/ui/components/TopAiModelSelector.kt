package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CompareArrows
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import com.example.ui.theme.FuturisticGoldDark
import com.example.ui.theme.FuturisticGoldLight
import com.example.ui.theme.FuturisticGoldPrimary
import com.example.ui.theme.FuturisticPurpleAccent

data class AiModelInfo(
    val id: String,
    val name: String,
    val provider: String, // "Anthropic Claude", "Nexora Labs", "OpenAI", "DeepSeek"
    val badge: String,
    val description: String,
    val contextWindow: String,
    val supportsThinking: Boolean = false,
    val supportsArtifacts: Boolean = false,
    val isFlagship: Boolean = false
)

val TOP_WORLD_AI_MODELS = listOf(
    AiModelInfo(
        id = "nexora-smart",
        name = "NEXORA Smart",
        provider = "NEXORA OS Core",
        badge = "FLAGSHIP GENERALIST",
        description = "Advanced general intelligence, multi-step problem solving, coding and synthesis.",
        contextWindow = "1,000,000 Tokens",
        supportsThinking = true,
        supportsArtifacts = true,
        isFlagship = true
    ),
    AiModelInfo(
        id = "nexora-reasoning",
        name = "NEXORA Reasoning",
        provider = "NEXORA OS Core",
        badge = "DEEP CHAIN-OF-THOUGHT",
        description = "Rigorous scientific deduction, mathematical proofs, logic decomposition and planning.",
        contextWindow = "2,000,000 Tokens",
        supportsThinking = true,
        supportsArtifacts = true,
        isFlagship = true
    ),
    AiModelInfo(
        id = "nexora-fast",
        name = "NEXORA Fast",
        provider = "NEXORA OS Core",
        badge = "SUB-SECOND REALTIME",
        description = "Ultra low-latency generation for rapid ideation, coding assistance and instant chat.",
        contextWindow = "1,000,000 Tokens",
        supportsThinking = false,
        supportsArtifacts = true,
        isFlagship = false
    ),
    AiModelInfo(
        id = "nexora-vision",
        name = "NEXORA Vision",
        provider = "NEXORA Multimodal",
        badge = "MULTIMODAL & OCR",
        description = "Comprehensive scene analysis, math OCR, document reading, UI layouts & video frames.",
        contextWindow = "1,000,000 Tokens",
        supportsThinking = false,
        supportsArtifacts = true,
        isFlagship = false
    ),
    AiModelInfo(
        id = "nexora-creative",
        name = "NEXORA Creative",
        provider = "NEXORA Studio Engine",
        badge = "CREATIVE & AUDIO",
        description = "Evocative storytelling, screenplay drafting, musical lyrics, poetry & marketing copy.",
        contextWindow = "1,000,000 Tokens",
        supportsThinking = false,
        supportsArtifacts = true,
        isFlagship = false
    ),
    AiModelInfo(
        id = "claude-3-7-sonnet",
        name = "Claude 3.7 Sonnet (Plugin)",
        provider = "Anthropic Plugin",
        badge = "HYBRID THINKING",
        description = "Hybrid reasoning model via connected plugin adapter with dynamic thinking budget.",
        contextWindow = "200K Context",
        supportsThinking = true,
        supportsArtifacts = true,
        isFlagship = true
    ),
    AiModelInfo(
        id = "gpt-4o",
        name = "GPT-4o Omnimodal (Plugin)",
        provider = "OpenAI Plugin",
        badge = "OMNIMODAL ADAPTER",
        description = "Connected via OpenAI Plugin Adapter with integrated multimodal capabilities.",
        contextWindow = "128K Context",
        supportsThinking = false,
        supportsArtifacts = true,
        isFlagship = false
    ),
    AiModelInfo(
        id = "deepseek-r1",
        name = "DeepSeek R1 (Plugin)",
        provider = "DeepSeek Plugin",
        badge = "OPEN REASONING",
        description = "Connected via DeepSeek Plugin Adapter for open-weights chain-of-thought.",
        contextWindow = "128K Context",
        supportsThinking = true,
        supportsArtifacts = false,
        isFlagship = false
    )
)

/**
 * Top World AI Model Picker Dialog with Claude & Nexora Smart AI selection
 */
@Composable
fun TopAiModelSelectorDialog(
    selectedModelId: String,
    onModelSelected: (String) -> Unit,
    onOpenArena: () -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .testTag("top_ai_model_selector_dialog"),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF0E111C)),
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
                            text = "Select Frontier AI Model",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        )
                        Text(
                            text = "Anthropic Claude • NEXORA Neural • OpenAI • DeepSeek",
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

                // Arena Mode Banner
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            onDismiss()
                            onOpenArena()
                        },
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1B2035)),
                    border = androidx.compose.foundation.BorderStroke(1.dp, FuturisticCyanAccent.copy(alpha = 0.4f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.CompareArrows, contentDescription = null, tint = FuturisticCyanAccent)
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "Model Comparison Arena",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                )
                                Text(
                                    text = "Compare Claude 3.7 vs NEXORA 2.5 side-by-side",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = Color.LightGray,
                                        fontSize = 10.5.sp
                                    )
                                )
                            }
                        }
                        Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = FuturisticGoldPrimary, modifier = Modifier.size(18.dp))
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(380.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(TOP_WORLD_AI_MODELS) { model ->
                        val isSelected = model.id == selectedModelId

                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onModelSelected(model.id)
                                    onDismiss()
                                }
                                .testTag("model_item_${model.id}"),
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (isSelected) Color(0xFF222842) else Color(0xFF131724)
                            ),
                            border = androidx.compose.foundation.BorderStroke(
                                if (isSelected) 1.5.dp else 1.dp,
                                if (isSelected) FuturisticGoldPrimary else Color(0xFF242A3E)
                            )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = model.name,
                                            style = MaterialTheme.typography.titleSmall.copy(
                                                fontWeight = FontWeight.Bold,
                                                color = if (isSelected) FuturisticGoldPrimary else Color.White
                                            )
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Surface(
                                            shape = RoundedCornerShape(4.dp),
                                            color = when {
                                                model.provider.contains("Claude") -> FuturisticPurpleAccent.copy(alpha = 0.3f)
                                                model.provider.contains("Google") -> FuturisticCyanAccent.copy(alpha = 0.3f)
                                                else -> Color(0xFF2E3440)
                                            }
                                        ) {
                                            Text(
                                                text = model.badge,
                                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontSize = 8.5.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = when {
                                                        model.provider.contains("Claude") -> FuturisticPurpleAccent
                                                        model.provider.contains("Google") -> FuturisticCyanAccent
                                                        else -> Color.LightGray
                                                    }
                                                )
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(3.dp))

                                    Text(
                                        text = model.description,
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            fontSize = 11.5.sp,
                                            color = Color.LightGray.copy(alpha = 0.85f)
                                        ),
                                        maxLines = 2
                                    )

                                    Spacer(modifier = Modifier.height(4.dp))

                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "• ${model.contextWindow}",
                                            fontSize = 10.sp,
                                            color = FuturisticGoldLight
                                        )
                                        if (model.supportsThinking) {
                                            Text(
                                                text = "• Thinking (CoT)",
                                                fontSize = 10.sp,
                                                color = FuturisticCyanAccent
                                            )
                                        }
                                        if (model.supportsArtifacts) {
                                            Text(
                                                text = "• Artifacts 2.0",
                                                fontSize = 10.sp,
                                                color = Color(0xFFF9A8D4)
                                            )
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
            }
        }
    }
}
