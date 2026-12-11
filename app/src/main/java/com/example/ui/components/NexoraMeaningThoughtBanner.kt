package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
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
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.SpaceGroteskFontFamily

private val ThoughtSurfaceBg = Color(0xFF0E172C)
private val ThoughtPrimaryBlue = Color(0xFF4778FF)
private val ThoughtCyan = Color(0xFF28C5F5)
private val ThoughtViolet = Color(0xFF7565FF)
private val ThoughtInk = Color(0xFFF5F7FF)
private val ThoughtMuted = Color(0xFF9FB0CC)

private val NEXORA_ACROSTIC = listOf(
    "N" to "Neural Curiosity",
    "E" to "Endless Creation",
    "X" to "eXploring Beyond",
    "O" to "Open Knowledge",
    "R" to "Radiant Insight",
    "A" to "A New Era"
)

/**
 * Thought-style banner placed at the very top of the app presenting the
 * philosophical & etymological meaning of NEXORA (NEX + ORA).
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun NexoraMeaningThoughtBanner(
    modifier: Modifier = Modifier
) {
    var expanded by rememberSaveable { mutableStateOf(false) }

    val pulseTransition = rememberInfiniteTransition(label = "nexora_thought_pulse")
    val glowAlpha by pulseTransition.animateFloat(
        initialValue = 0.14f,
        targetValue = 0.28f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "thought_glow_alpha"
    )

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 48.dp)
            .clip(RoundedCornerShape(20.dp))
            .clickable { expanded = !expanded }
            .testTag("nexora_meaning_thought_card"),
        shape = RoundedCornerShape(20.dp),
        color = ThoughtSurfaceBg,
        border = BorderStroke(
            width = 1.dp,
            brush = Brush.horizontalGradient(
                listOf(
                    ThoughtCyan.copy(alpha = 0.55f),
                    ThoughtPrimaryBlue.copy(alpha = 0.38f),
                    ThoughtViolet.copy(alpha = 0.50f)
                )
            )
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .drawBehind {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                ThoughtCyan.copy(alpha = glowAlpha),
                                Color.Transparent
                            ),
                            center = Offset(size.width * 0.12f, size.height * 0.2f),
                            radius = size.maxDimension * 0.55f
                        )
                    )
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                ThoughtViolet.copy(alpha = glowAlpha * 0.85f),
                                Color.Transparent
                            ),
                            center = Offset(size.width * 0.92f, size.height * 0.85f),
                            radius = size.maxDimension * 0.5f
                        )
                    )
                }
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                // Header row with thought-cloud dots, label, and expand cue
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Mini thought-trail dots
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(4.dp)
                                    .clip(CircleShape)
                                    .background(ThoughtViolet.copy(alpha = 0.7f))
                            )
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(ThoughtPrimaryBlue.copy(alpha = 0.85f))
                            )
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(ThoughtCyan)
                            )
                        }
                        Icon(
                            imageVector = Icons.Outlined.AutoAwesome,
                            contentDescription = "Thought of Nexora",
                            tint = ThoughtCyan,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "THOUGHT  •  MEANING OF NEXORA",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 0.9.sp,
                            color = ThoughtCyan
                        )
                    }

                    Icon(
                        imageVector = if (expanded) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                        contentDescription = if (expanded) "Collapse Nexora meaning" else "Expand Nexora meaning",
                        tint = ThoughtMuted,
                        modifier = Modifier.size(18.dp)
                    )
                }

                // Poetic thought quote with luminous left accent bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Top
                ) {
                    Box(
                        modifier = Modifier
                            .padding(top = 3.dp)
                            .width(3.dp)
                            .height(44.dp)
                            .clip(RoundedCornerShape(99.dp))
                            .background(
                                Brush.verticalGradient(listOf(ThoughtCyan, ThoughtPrimaryBlue, ThoughtViolet))
                            )
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Text(
                            text = buildAnnotatedString {
                                append("“")
                                withStyle(SpanStyle(color = ThoughtCyan, fontWeight = FontWeight.Bold, fontStyle = FontStyle.Normal)) {
                                    append("NEX")
                                }
                                append(" (the Next Nexus of minds) meets ")
                                withStyle(SpanStyle(color = Color(0xFFC4B5FD), fontWeight = FontWeight.Bold, fontStyle = FontStyle.Normal)) {
                                    append("ORA")
                                }
                                append(" (a luminous Aura & new Era) — where every thought sparks tomorrow’s intelligence.”")
                            },
                            fontFamily = SpaceGroteskFontFamily,
                            fontStyle = FontStyle.Italic,
                            fontSize = 13.5.sp,
                            lineHeight = 20.sp,
                            color = ThoughtInk
                        )
                        Text(
                            text = if (expanded) "Tap to fold thought" else "NEX (Next • Connection) + ORA (Light • Era)  ·  Tap for N·E·X·O·R·A",
                            fontFamily = InterFontFamily,
                            fontSize = 11.sp,
                            color = ThoughtMuted
                        )
                    }
                }

                // Expandable N-E-X-O-R-A acrostic pills
                AnimatedVisibility(
                    visible = expanded,
                    enter = fadeIn(tween(200)) + expandVertically(tween(240)),
                    exit = fadeOut(tween(160)) + shrinkVertically(tween(200))
                ) {
                    FlowRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        NEXORA_ACROSTIC.forEach { (letter, meaning) ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = Color(0xFF16223E),
                                border = BorderStroke(1.dp, ThoughtPrimaryBlue.copy(alpha = 0.35f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = letter,
                                        fontFamily = SpaceGroteskFontFamily,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = ThoughtCyan
                                    )
                                    Text(
                                        text = meaning,
                                        fontFamily = InterFontFamily,
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = ThoughtInk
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
