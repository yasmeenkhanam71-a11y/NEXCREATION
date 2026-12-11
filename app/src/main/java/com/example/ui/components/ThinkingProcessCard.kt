package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.FuturisticCyanAccent
import com.example.ui.theme.FuturisticGoldLight
import com.example.ui.theme.FuturisticGoldPrimary
import com.example.ui.theme.FuturisticPurpleAccent
import com.example.ui.theme.JetBrainsMonoFontFamily

/**
 * Claude 3.7 Sonnet / o1 / DeepSeek R1 Extended Thinking Accordion
 * Displays transparent chain-of-thought reasoning steps live while thinking and after completion.
 */
@Composable
fun ThinkingProcessCard(
    thoughtContent: String,
    modifier: Modifier = Modifier,
    thoughtTokens: Int = 4250,
    thinkingTimeSeconds: Float = 6.8f,
    initiallyExpanded: Boolean = false,
    isThinkingInProgress: Boolean = false
) {
    var userToggled by remember { mutableStateOf(false) }
    var isExpanded by remember { mutableStateOf(initiallyExpanded || isThinkingInProgress) }

    LaunchedEffect(isThinkingInProgress) {
        if (!userToggled) {
            isExpanded = if (isThinkingInProgress) true else initiallyExpanded
        }
    }

    val pulseTransition = rememberInfiniteTransition(label = "thinking_pulse")
    val pulseAlpha by pulseTransition.animateFloat(
        initialValue = 0.35f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 750, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "thinking_pulse_alpha"
    )

    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
            .testTag("thinking_process_card"),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFF141724)
        ),
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            Brush.horizontalGradient(
                listOf(
                    FuturisticPurpleAccent.copy(alpha = if (isThinkingInProgress) 0.85f else 0.5f),
                    FuturisticCyanAccent.copy(alpha = if (isThinkingInProgress) 0.7f else 0.3f),
                    FuturisticGoldPrimary.copy(alpha = 0.45f)
                )
            )
        )
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Header Row (Clickable, 48dp+ min touch height)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .clickable {
                        userToggled = true
                        isExpanded = !isExpanded
                    }
                    .padding(horizontal = 14.dp, vertical = 10.dp)
                    .testTag("thinking_process_toggle"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .alpha(if (isThinkingInProgress) pulseAlpha else 1f)
                            .background(
                                Brush.linearGradient(
                                    listOf(FuturisticPurpleAccent, FuturisticCyanAccent)
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Psychology,
                            contentDescription = "Thinking Process",
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = if (isThinkingInProgress) "Thinking…" else "Thinking Process",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = FuturisticCyanAccent
                                )
                            )
                            if (isThinkingInProgress) {
                                Spacer(modifier = Modifier.width(6.dp))
                                Box(
                                    modifier = Modifier
                                        .size(7.dp)
                                        .alpha(pulseAlpha)
                                        .clip(CircleShape)
                                        .background(FuturisticGoldPrimary)
                                )
                            }
                        }
                        Text(
                            text = if (isThinkingInProgress) {
                                "Reasoning live • ~$thoughtTokens tokens"
                            } else {
                                "Thought for ${"%.1f".format(thinkingTimeSeconds)}s • ~$thoughtTokens tokens"
                            },
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 11.sp,
                                color = Color.LightGray.copy(alpha = 0.75f)
                            )
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Color(0xFF222638)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isExpanded) "Hide" else "Show",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = FuturisticGoldLight,
                                fontWeight = FontWeight.SemiBold
                            )
                        )
                        Spacer(modifier = Modifier.width(2.dp))
                        Icon(
                            imageVector = if (isExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                            contentDescription = if (isExpanded) "Collapse reasoning" else "Expand reasoning",
                            tint = FuturisticGoldLight,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            // Expandable Thought Content
            AnimatedVisibility(
                visible = isExpanded,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF0F111A))
                        .padding(14.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(Color(0xFF262A40))
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = com.example.util.ResponseTextCleaner
                            .cleanStarsAndHashtags(thoughtContent)
                            .ifBlank { "Analyzing prompt, verifying constraints, and structuring response…" },
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 12.sp,
                        lineHeight = 18.sp,
                        color = Color(0xFFC0CAF5)
                    )
                }
            }
        }
    }
}
