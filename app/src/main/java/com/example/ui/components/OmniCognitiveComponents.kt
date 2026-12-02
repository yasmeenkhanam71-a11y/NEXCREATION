package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountTree
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.Hub
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.model.CognitivePerspective
import com.example.data.model.ConsensusReport
import com.example.data.model.MindGraphNode
import com.example.ui.theme.FuturisticGoldPrimary
import com.example.ui.theme.PrimaryIndigo
import com.example.ui.theme.SecondaryCyan

/**
 * 1. Deep Thinking HUD: Displays real-time cognitive trace and reasoning status
 */
@Composable
fun DeepThinkingHud(
    isThinking: Boolean,
    currentStep: String,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = isThinking,
        enter = fadeIn(),
        exit = fadeOut()
    ) {
        val infiniteTransition = rememberInfiniteTransition(label = "pulse")
        val alpha by infiniteTransition.animateFloat(
            initialValue = 0.4f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(800, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "hudAlpha"
        )

        Card(
            modifier = modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp)
                .testTag("deep_thinking_hud_card"),
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF0F1524)),
            border = BorderStroke(1.dp, SecondaryCyan.copy(alpha = alpha))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(PrimaryIndigo.copy(alpha = 0.25f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Psychology,
                        contentDescription = "Thinking",
                        tint = SecondaryCyan,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Spacer(modifier = Modifier.width(10.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Omni-Cognitive Reasoning Engine",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = SecondaryCyan
                        )
                        Surface(
                            shape = RoundedCornerShape(4.dp),
                            color = FuturisticGoldPrimary.copy(alpha = 0.2f)
                        ) {
                            Text(
                                text = "GEMINI 3.1 PRO",
                                fontSize = 8.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = FuturisticGoldPrimary,
                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(2.dp))

                    Text(
                        text = currentStep.ifBlank { "Deconstructing problem into fundamental first principles..." },
                        fontSize = 11.sp,
                        color = Color.White,
                        fontWeight = FontWeight.Medium
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    LinearProgressIndicator(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(3.dp)
                            .clip(RoundedCornerShape(1.5.dp)),
                        color = SecondaryCyan,
                        trackColor = Color(0xFF1E283E)
                    )
                }
            }
        }
    }
}

/**
 * 2. Perspective Lens Dial: 1-Tap cognitive re-articulation bar
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PerspectiveLensBar(
    currentPerspective: CognitivePerspective,
    onSelectPerspective: (CognitivePerspective) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
        ) {
            Icon(Icons.Default.Tune, contentDescription = null, tint = SecondaryCyan, modifier = Modifier.size(13.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = "Perspective Lens",
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = SecondaryCyan
            )
        }

        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            CognitivePerspective.values().forEach { perspective ->
                val isSelected = currentPerspective == perspective
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (isSelected) PrimaryIndigo else Color(0xFF141C2E),
                    border = BorderStroke(
                        1.dp,
                        if (isSelected) SecondaryCyan else Color(0xFF222E48)
                    ),
                    modifier = Modifier
                        .clickable { onSelectPerspective(perspective) }
                        .testTag("perspective_chip_${perspective.id}")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(text = perspective.iconEmoji, fontSize = 11.sp)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = perspective.label,
                            fontSize = 10.5.sp,
                            fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Medium,
                            color = if (isSelected) Color.White else Color(0xFFCBD5E1)
                        )
                    }
                }
            }
        }
    }
}

/**
 * 3. Interactive Concept Mind-Graph Dialog (Knowledge Matrix)
 */
@Composable
fun MindGraphDialog(
    topic: String,
    nodes: List<MindGraphNode>,
    onDismiss: () -> Unit,
    onDeepDiveNode: (MindGraphNode) -> Unit
) {
    var selectedNode by remember { mutableStateOf(nodes.firstOrNull()) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(540.dp)
                .testTag("mind_graph_dialog"),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF0C101D)),
            border = BorderStroke(1.5.dp, Brush.horizontalGradient(listOf(SecondaryCyan, PrimaryIndigo)))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Hub, contentDescription = null, tint = SecondaryCyan, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text("Interactive Concept Graph", fontWeight = FontWeight.ExtraBold, color = Color.White, fontSize = 14.sp)
                            Text(topic, fontSize = 10.5.sp, color = Color.Gray, maxLines = 1)
                        }
                    }

                    IconButton(onClick = onDismiss, modifier = Modifier.size(28.dp)) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.LightGray, modifier = Modifier.size(18.dp))
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Nodes Grid / Cloud
                Text("Select Node to Inspect Relationship:", fontSize = 11.sp, color = SecondaryCyan, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(6.dp))

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    nodes.forEach { node ->
                        val isSelected = selectedNode?.id == node.id
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { selectedNode = node }
                                .testTag("mind_node_${node.id}"),
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (isSelected) Color(0xFF1B243B) else Color(0xFF101626)
                            ),
                            border = BorderStroke(
                                1.dp,
                                if (isSelected) FuturisticGoldPrimary else Color(0xFF1F2B45)
                            )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(node.iconEmoji, fontSize = 18.sp)
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(node.title, fontWeight = FontWeight.Bold, color = Color.White, fontSize = 12.5.sp)
                                        Surface(
                                            shape = RoundedCornerShape(4.dp),
                                            color = when (node.category) {
                                                "CORE" -> FuturisticGoldPrimary.copy(alpha = 0.2f)
                                                "THEORY" -> SecondaryCyan.copy(alpha = 0.2f)
                                                "APPLICATION" -> Color(0xFF10B981).copy(alpha = 0.2f)
                                                "CHALLENGE" -> Color(0xFFEF4444).copy(alpha = 0.2f)
                                                else -> PrimaryIndigo.copy(alpha = 0.2f)
                                            }
                                        ) {
                                            Text(
                                                text = node.category,
                                                fontSize = 8.5.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color.White,
                                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(node.description, fontSize = 10.5.sp, color = Color(0xFF94A3B8), lineHeight = 14.sp)
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Action Bar
                Button(
                    onClick = {
                        selectedNode?.let { onDeepDiveNode(it) }
                        onDismiss()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryIndigo),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("deep_dive_node_button")
                ) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        "Deep-Dive: ${selectedNode?.title ?: "Selected Node"}",
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                }
            }
        }
    }
}

/**
 * 4. Multi-Engine AI Consensus Arena Dialog
 */
@Composable
fun ConsensusArenaDialog(
    report: ConsensusReport,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("consensus_arena_dialog"),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF0A0F1D)),
            border = BorderStroke(1.5.dp, Brush.horizontalGradient(listOf(FuturisticGoldPrimary, SecondaryCyan)))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Security, contentDescription = null, tint = FuturisticGoldPrimary, modifier = Modifier.size(22.dp))
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text("AI Consensus Arena", fontWeight = FontWeight.ExtraBold, color = Color.White, fontSize = 15.sp)
                            Text("Council of 3 Cognitive Architectures", fontSize = 10.5.sp, color = SecondaryCyan)
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Color(0xFF10B981).copy(alpha = 0.2f),
                        border = BorderStroke(1.dp, Color(0xFF10B981))
                    ) {
                        Text(
                            text = "${report.overallConsensusPercent}% UNANIMOUS",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFF10B981),
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Engines breakdown
                report.engines.forEach { engine ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        shape = RoundedCornerShape(10.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF12192C)),
                        border = BorderStroke(1.dp, Color(0xFF1D2844))
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(engine.engineName, fontWeight = FontWeight.Bold, fontSize = 11.5.sp, color = Color.White)
                                Text("${engine.scorePercent}%", fontWeight = FontWeight.ExtraBold, fontSize = 12.sp, color = FuturisticGoldPrimary)
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(engine.verdict, fontSize = 10.5.sp, color = SecondaryCyan, fontWeight = FontWeight.SemiBold)
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(engine.keyCritique, fontSize = 10.sp, color = Color(0xFF94A3B8), lineHeight = 13.sp)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Synthesis summary
                Text(
                    text = report.verifiedSynthesis,
                    fontSize = 11.sp,
                    color = Color(0xFFE2E8F0),
                    lineHeight = 15.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )

                Spacer(modifier = Modifier.height(14.dp))

                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(containerColor = FuturisticGoldPrimary, contentColor = Color.Black),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Close Consensus Matrix", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }
        }
    }
}
