package com.example.ui.components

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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CompareArrows
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.ui.theme.FuturisticCyanAccent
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
        name = "NEXORA Chat",
        provider = "NEXORA Core",
        badge = "GENERALIST",
        description = "Fast everyday AI Chat, explanations, writing & coding.",
        contextWindow = "1M Context",
        supportsThinking = true,
        supportsArtifacts = true,
        isFlagship = false
    ),
    AiModelInfo(
        id = "nexora-reasoning",
        name = "NEXORA Reason",
        provider = "NEXORA Pro",
        badge = "DEEP LOGIC",
        description = "Structured step-by-step analysis, proofs & planning.",
        contextWindow = "2M Context",
        supportsThinking = true,
        supportsArtifacts = true,
        isFlagship = true
    ),
    AiModelInfo(
        id = "deepseek-r1",
        name = "DeepSeek R1",
        provider = "Reasoning Profile",
        badge = "REASONING",
        description = "Analytical, mathematical & technical problem solving.",
        contextWindow = "128K Context",
        supportsThinking = true,
        supportsArtifacts = false,
        isFlagship = true
    ),
    AiModelInfo(
        id = "claude-3-7-sonnet",
        name = "Claude 3.7",
        provider = "Executive Profile",
        badge = "EXECUTIVE",
        description = "Nuanced synthesis, writing craft & architecture review.",
        contextWindow = "200K Context",
        supportsThinking = true,
        supportsArtifacts = true,
        isFlagship = true
    ),
    AiModelInfo(
        id = "gemini-2.5-flash",
        name = "Gemini 2.5 Flash",
        provider = "Google Multimodal",
        badge = "ULTRA FAST",
        description = "Ultra-low-latency multimodal & web intelligence.",
        contextWindow = "1M Context",
        supportsThinking = true,
        supportsArtifacts = true,
        isFlagship = true
    ),
    AiModelInfo(
        id = "nexora-code",
        name = "NEXORA Code",
        provider = "Principal Dev",
        badge = "ENGINEERING",
        description = "Algorithms, root-cause debugging & system design.",
        contextWindow = "1M Context",
        supportsThinking = true,
        supportsArtifacts = true,
        isFlagship = true
    ),
    AiModelInfo(
        id = "gpt-4o",
        name = "GPT-4o",
        provider = "Omni Profile",
        badge = "OMNI",
        description = "Versatile generalist for research, strategy & ideation.",
        contextWindow = "128K Context",
        supportsThinking = false,
        supportsArtifacts = true,
        isFlagship = true
    ),
    AiModelInfo(
        id = "nexora-assistant",
        name = "NEXORA Vision",
        provider = "Command Centre",
        badge = "PRODUCTIVITY",
        description = "Documents, visual analysis & executive daily briefings.",
        contextWindow = "1M Context",
        supportsThinking = false,
        supportsArtifacts = true,
        isFlagship = false
    )
)

private val SelectorBg = Color(0xFF080D18)
private val SelectorCardBg = Color(0xFF111B2D)
private val SelectorCardActiveBg = Color(0xFF15233D)
private val SelectorPrimaryBlue = Color(0xFF4778FF)
private val SelectorCyan = Color(0xFF28C5F5)
private val SelectorViolet = Color(0xFF7565FF)
private val SelectorTextPrimary = Color(0xFFF5F7FF)
private val SelectorTextSecondary = Color(0xFF929DB4)

/**
 * Futuristic 2-column dark glass AI Model Selector Dialog with flagship badges & Arena shortcut.
 */
@Composable
fun TopAiModelSelectorDialog(
    selectedModelId: String,
    onModelSelected: (String) -> Unit,
    onOpenArena: () -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .testTag("top_ai_model_selector_dialog"),
            shape = RoundedCornerShape(26.dp),
            colors = CardDefaults.cardColors(containerColor = SelectorBg),
            border = BorderStroke(1.dp, SelectorPrimaryBlue.copy(alpha = 0.45f))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "NEXORA Intelligence Matrix",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = SelectorTextPrimary
                            )
                        )
                        Text(
                            text = "Select your active reasoning or chat profile",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = SelectorTextSecondary,
                                fontSize = 11.sp
                            )
                        )
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(SelectorCardBg)
                    ) {
                        Icon(
                            Icons.Default.Close,
                            contentDescription = "Close model selector",
                            tint = SelectorTextPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Arena Mode Quick Card
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            onDismiss()
                            onOpenArena()
                        }
                        .testTag("open_model_arena_button"),
                    shape = RoundedCornerShape(16.dp),
                    color = SelectorCardActiveBg,
                    border = BorderStroke(1.dp, SelectorCyan.copy(alpha = 0.42f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 11.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(
                                        Brush.linearGradient(listOf(SelectorPrimaryBlue, SelectorCyan))
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Default.CompareArrows,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "Model Comparison Arena",
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = SelectorTextPrimary
                                    )
                                )
                                Text(
                                    text = "Benchmark AI Chat vs AI Reasoning side-by-side",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = SelectorTextSecondary,
                                        fontSize = 10.5.sp
                                    ),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        Icon(
                            Icons.Default.AutoAwesome,
                            contentDescription = null,
                            tint = FuturisticGoldPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // 2-Column Glass Model Grid
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(388.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 4.dp)
                ) {
                    items(TOP_WORLD_AI_MODELS) { model ->
                        val isSelected = model.id.equals(selectedModelId, ignoreCase = true)
                        val accentColor = when {
                            model.supportsThinking -> SelectorViolet
                            else -> SelectorCyan
                        }

                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onModelSelected(model.id)
                                    onDismiss()
                                }
                                .testTag("model_item_${model.id}"),
                            shape = RoundedCornerShape(18.dp),
                            color = if (isSelected) SelectorCardActiveBg else SelectorCardBg,
                            border = BorderStroke(
                                width = if (isSelected) 1.5.dp else 1.dp,
                                color = if (isSelected) SelectorPrimaryBlue else Color(0xFF1F2B44)
                            )
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(30.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(accentColor.copy(alpha = 0.2f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = if (model.supportsThinking) Icons.Default.Psychology else Icons.Default.Speed,
                                            contentDescription = null,
                                            tint = accentColor,
                                            modifier = Modifier.size(17.dp)
                                        )
                                    }

                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        if (model.isFlagship) {
                                            Icon(
                                                imageVector = Icons.Default.WorkspacePremium,
                                                contentDescription = "Flagship model",
                                                tint = FuturisticGoldPrimary,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                        if (isSelected) {
                                            Box(
                                                modifier = Modifier
                                                    .size(20.dp)
                                                    .clip(CircleShape)
                                                    .background(SelectorPrimaryBlue),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    Icons.Default.Check,
                                                    contentDescription = "Selected",
                                                    tint = Color.White,
                                                    modifier = Modifier.size(13.dp)
                                                )
                                            }
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(10.dp))

                                Text(
                                    text = model.name,
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSelected) SelectorCyan else SelectorTextPrimary
                                    ),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )

                                Spacer(modifier = Modifier.height(2.dp))

                                Text(
                                    text = model.provider,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = SelectorTextSecondary,
                                        fontSize = 10.sp
                                    ),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )

                                Spacer(modifier = Modifier.height(6.dp))

                                Text(
                                    text = model.description,
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontSize = 11.sp,
                                        lineHeight = 15.sp,
                                        color = SelectorTextSecondary
                                    ),
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )

                                Spacer(modifier = Modifier.height(8.dp))

                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = accentColor.copy(alpha = 0.16f)
                                    ) {
                                        Text(
                                            text = model.badge,
                                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp),
                                            fontSize = 8.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = accentColor
                                        )
                                    }
                                    Text(
                                        text = model.contextWindow,
                                        fontSize = 9.sp,
                                        color = FuturisticCyanAccent.copy(alpha = 0.85f),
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
