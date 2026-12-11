package com.example.ui.screens.agent

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Error
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.HelpOutline
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.prism.NexoraSentinelEngine
import com.example.prism.SentinelChain
import com.example.prism.SentinelPillarReport
import com.example.prism.SentinelRiskTier
import com.example.prism.SentinelScanReport
import com.example.prism.SentinelSignalStatus
import com.example.prism.SentinelTargetType
import com.example.ui.theme.NexarvisBg
import com.example.ui.theme.NexarvisBorder
import com.example.ui.theme.NexarvisCyan
import com.example.ui.theme.NexarvisError
import com.example.ui.theme.NexarvisMutedText
import com.example.ui.theme.NexarvisPrimaryBlue
import com.example.ui.theme.NexarvisSecondaryText
import com.example.ui.theme.NexarvisSuccess
import com.example.ui.theme.NexarvisSurface
import com.example.ui.theme.NexarvisSurfaceElevated
import com.example.ui.theme.NexarvisViolet
import com.example.ui.theme.NexarvisWarning
import com.example.ui.theme.NexarvisWhiteText
import kotlinx.coroutines.launch

private val SentinelOrange = Color(0xFFFF8A3D)

/**
 * NEXORA SENTINEL — Evidence-Backed Scam & Contract Risk Scanner Workspace
 * Embedded inside the Agents tab's NEXORA PRISM module as a dedicated sub-tab & quick-action target.
 */
@Composable
fun NexoraSentinelWorkspace(
    initialAddress: String = "",
    onSaveToInvestigationCase: (title: String, target: String, note: String, score: Int) -> Unit,
    onSetRiskAlert: (symbolOrLabel: String, note: String) -> Unit,
    onAskAgentToExplain: (prompt: String) -> Unit,
    modifier: Modifier = Modifier
) {
    val scope = rememberCoroutineScope()

    var targetType by remember { mutableStateOf(SentinelTargetType.TOKEN_CONTRACT) }
    var selectedChain by remember { mutableStateOf(SentinelChain.ETHEREUM) }
    var addressInput by remember {
        mutableStateOf(initialAddress.ifBlank { NexoraSentinelEngine.WETH_ETHEREUM_ADDRESS })
    }
    var isScanning by remember { mutableStateOf(false) }
    var activeReport by remember { mutableStateOf<SentinelScanReport?>(null) }

    val expandedPillars = remember {
        mutableStateMapOf(
            "history" to true,
            "kill_switches" to true,
            "trading" to true,
            "liquidity" to false
        )
    }

    fun triggerScan(addr: String = addressInput, type: SentinelTargetType = targetType, chain: SentinelChain = selectedChain) {
        if (addr.isBlank() || isScanning) return
        isScanning = true
        scope.launch {
            activeReport = NexoraSentinelEngine.runSentinelScan(addr, type, chain)
            isScanning = false
        }
    }

    LaunchedEffect(initialAddress) {
        if (initialAddress.isNotBlank() && initialAddress != addressInput) {
            addressInput = initialAddress
            triggerScan(addr = initialAddress)
        } else if (activeReport == null) {
            triggerScan()
        }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .animateContentSize()
            .testTag("nexora_sentinel_workspace"),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 1. Sentinel Header & Transparency Badges
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = NexarvisSurface),
            border = BorderStroke(1.dp, Brush.linearGradient(listOf(NexarvisViolet.copy(alpha = 0.6f), NexarvisCyan.copy(alpha = 0.55f))))
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(11.dp))
                            .background(Brush.linearGradient(listOf(NexarvisViolet, NexarvisPrimaryBlue))),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.Security, contentDescription = null, tint = Color.White, modifier = Modifier.size(21.dp))
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "NEXORA SENTINEL",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = NexarvisWhiteText,
                            letterSpacing = 0.6.sp
                        )
                        Text(
                            text = "Scam & Contract Risk Scanner • 22 Threat Signals",
                            fontSize = 11.sp,
                            color = NexarvisCyan
                        )
                    }
                }

                // Required Transparency Badges
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = NexarvisBg,
                    border = BorderStroke(1.dp, NexarvisBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "On-Demand Scan • No Keys in Browser • No Trade Execution • No Match Is Not a Pass",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = NexarvisSecondaryText,
                        lineHeight = 14.sp,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                    )
                }
            }
        }

        // 2. Threat Scanner Input Bar
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = NexarvisSurface),
            border = BorderStroke(1.dp, NexarvisBorder)
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Target Switcher: Token Contract vs Wallet Address
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(NexarvisBg)
                        .border(1.dp, NexarvisBorder, RoundedCornerShape(12.dp))
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    SentinelTargetType.entries.forEach { t ->
                        val selected = targetType == t
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 42.dp)
                                .clip(RoundedCornerShape(9.dp))
                                .clickable { targetType = t }
                                .testTag("sentinel_target_${t.name.lowercase()}"),
                            shape = RoundedCornerShape(9.dp),
                            color = if (selected) NexarvisPrimaryBlue else Color.Transparent
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)) {
                                Text(
                                    text = t.label,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (selected) Color.White else NexarvisSecondaryText,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }

                // Chain Selector (Ethereum, Solana, Base, BNB Chain, Polygon, Avalanche)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    SentinelChain.entries.forEach { ch ->
                        val selected = selectedChain == ch
                        Surface(
                            modifier = Modifier
                                .heightIn(min = 38.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { selectedChain = ch }
                                .testTag("sentinel_chain_${ch.id}"),
                            shape = RoundedCornerShape(10.dp),
                            color = if (selected) NexarvisViolet.copy(alpha = 0.25f) else NexarvisSurfaceElevated,
                            border = BorderStroke(1.dp, if (selected) NexarvisViolet else NexarvisBorder)
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)) {
                                Text(
                                    text = ch.label,
                                    fontSize = 11.sp,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (selected) NexarvisWhiteText else NexarvisSecondaryText
                                )
                            }
                        }
                    }
                }

                // Public Address Input
                OutlinedTextField(
                    value = addressInput,
                    onValueChange = { addressInput = it },
                    label = { Text("Public ${targetType.label} on ${selectedChain.label}", fontSize = 11.5.sp) },
                    placeholder = { Text("Paste 0x... or Solana public address...", fontSize = 11.5.sp) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("sentinel_address_input"),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = NexarvisWhiteText,
                        unfocusedTextColor = NexarvisWhiteText,
                        focusedBorderColor = NexarvisCyan,
                        unfocusedBorderColor = NexarvisBorder,
                        focusedLabelColor = NexarvisCyan,
                        unfocusedLabelColor = NexarvisMutedText,
                        cursorColor = NexarvisCyan,
                        focusedContainerColor = NexarvisBg,
                        unfocusedContainerColor = NexarvisBg
                    )
                )

                // Quick Sample Buttons (WETH, Solana USDC, High-Risk Honeypot)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    NexoraSentinelEngine.SAMPLE_PRESETS.forEach { preset ->
                        val isHoneypot = preset.address == NexoraSentinelEngine.SAMPLE_HONEYPOT_ADDRESS
                        val accent = if (isHoneypot) NexarvisError else NexarvisCyan
                        Surface(
                            modifier = Modifier
                                .heightIn(min = 38.dp)
                                .clip(RoundedCornerShape(999.dp))
                                .clickable {
                                    targetType = preset.targetType
                                    selectedChain = preset.chain
                                    addressInput = preset.address
                                    triggerScan(preset.address, preset.targetType, preset.chain)
                                }
                                .testTag("sentinel_sample_${preset.chain.id}"),
                            shape = RoundedCornerShape(999.dp),
                            color = accent.copy(alpha = 0.14f),
                            border = BorderStroke(1.dp, accent.copy(alpha = 0.55f))
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp)) {
                                Text(
                                    text = preset.buttonLabel,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = accent
                                )
                            }
                        }
                    }
                }

                // Run Sentinel Scan CTA
                Button(
                    onClick = { triggerScan() },
                    enabled = !isScanning && addressInput.isNotBlank(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("sentinel_run_scan_button"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = NexarvisPrimaryBlue)
                ) {
                    if (isScanning) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), color = Color.White, strokeWidth = 2.dp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Scanning 22 Threat Signals...", fontWeight = FontWeight.Bold)
                    } else {
                        Icon(Icons.Rounded.Shield, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Run Sentinel Scan", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }
            }
        }

        // 3. Evidence-Backed Risk Report
        activeReport?.let { report ->
            val tierColor = when (report.riskTier) {
                SentinelRiskTier.CRITICAL -> NexarvisError
                SentinelRiskTier.HIGH -> SentinelOrange
                SentinelRiskTier.CAUTION -> NexarvisWarning
                SentinelRiskTier.NO_FLAG_OBSERVED -> NexarvisSuccess
            }

            // Actionable Risk Tier Banner ("What To Do Next")
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("sentinel_action_tier_banner"),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = tierColor.copy(alpha = 0.15f)),
                border = BorderStroke(1.5.dp, tierColor)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = when (report.riskTier) {
                            SentinelRiskTier.CRITICAL -> Icons.Rounded.Error
                            SentinelRiskTier.HIGH, SentinelRiskTier.CAUTION -> Icons.Rounded.Warning
                            SentinelRiskTier.NO_FLAG_OBSERVED -> Icons.Rounded.CheckCircle
                        },
                        contentDescription = report.riskTier.label,
                        tint = tierColor,
                        modifier = Modifier.size(24.dp)
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(
                            text = "WHAT TO DO NEXT • ${report.riskTier.label}",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = tierColor,
                            letterSpacing = 0.6.sp
                        )
                        Text(
                            text = report.riskTier.actionBanner,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = NexarvisWhiteText,
                            lineHeight = 18.sp
                        )
                    }
                }
            }

            // Two Separate Top Indicators: Risk Severity Tier & Evidence Coverage %
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Card(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = NexarvisSurface),
                    border = BorderStroke(1.dp, tierColor.copy(alpha = 0.55f))
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text("RISK SEVERITY TIER", fontSize = 9.5.sp, fontWeight = FontWeight.ExtraBold, color = NexarvisMutedText)
                        Text(
                            text = report.riskTier.label,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = tierColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Threat Score: ${report.riskScore}/100 • ${report.assetLabel}",
                            fontSize = 10.sp,
                            color = NexarvisSecondaryText,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Card(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = NexarvisSurface),
                    border = BorderStroke(1.dp, NexarvisCyan.copy(alpha = 0.5f))
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text("EVIDENCE COVERAGE", fontSize = 9.5.sp, fontWeight = FontWeight.ExtraBold, color = NexarvisMutedText)
                        Text(
                            text = "${report.evidenceCoveragePct}%",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold,
                            fontFamily = FontFamily.Monospace,
                            color = NexarvisCyan
                        )
                        LinearProgressIndicator(
                            progress = { report.evidenceCoveragePct / 100f },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(5.dp)
                                .clip(RoundedCornerShape(999.dp)),
                            color = NexarvisCyan,
                            trackColor = NexarvisSurfaceElevated
                        )
                        Text(
                            text = "${report.passedCount} Pass • ${report.flaggedCount} Flag • ${report.unknownCount} Unk",
                            fontSize = 9.5.sp,
                            color = NexarvisSecondaryText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            // 4 Expandable Threat Pillar Cards (22 Threat Signals)
            report.pillars.forEach { pillar ->
                val isExpanded = expandedPillars[pillar.id] == true
                SentinelPillarCard(
                    pillar = pillar,
                    expanded = isExpanded,
                    onToggleExpand = { expandedPillars[pillar.id] = !isExpanded }
                )
            }

            // Source attribution footer
            Text(
                text = "Sources: ${report.dataSourceSummary} • ${report.scannedAtLabel}",
                fontSize = 10.sp,
                color = NexarvisMutedText
            )

            // 4. Three Quick Follow-Up Action Buttons
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            onSaveToInvestigationCase(
                                "Sentinel: ${report.assetLabel}",
                                report.targetAddress,
                                "${report.riskTier.label} (${report.riskScore}/100) • ${report.flaggedCount} flagged, ${report.evidenceCoveragePct}% coverage on ${report.chain.label}",
                                (100 - report.riskScore).coerceIn(0, 100)
                            )
                        },
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("sentinel_save_case_button"),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, NexarvisCyan.copy(alpha = 0.6f))
                    ) {
                        Icon(Icons.Rounded.BookmarkAdd, contentDescription = null, tint = NexarvisCyan, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(5.dp))
                        Text("Save Case", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = NexarvisCyan, maxLines = 1)
                    }

                    OutlinedButton(
                        onClick = {
                            onSetRiskAlert(
                                report.assetLabel.take(18),
                                "Sentinel Risk Alert (${report.riskTier.label}) on ${report.chain.label}: ${report.targetAddress.take(12)}..."
                            )
                        },
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("sentinel_set_risk_alert_button"),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, NexarvisWarning.copy(alpha = 0.65f))
                    ) {
                        Icon(Icons.Rounded.NotificationsActive, contentDescription = null, tint = NexarvisWarning, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(5.dp))
                        Text("Set Risk Alert", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = NexarvisWarning, maxLines = 1)
                    }
                }

                Button(
                    onClick = {
                        onAskAgentToExplain(NexoraSentinelEngine.buildAgentExplanationPrompt(report))
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("sentinel_ask_agent_explain_button"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = NexarvisViolet)
                ) {
                    Icon(Icons.Rounded.Psychology, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Ask Nexora Agent to Explain Findings", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun SentinelPillarCard(
    pillar: SentinelPillarReport,
    expanded: Boolean,
    onToggleExpand: () -> Unit
) {
    val accent = when {
        pillar.flaggedCount >= 2 -> NexarvisError
        pillar.flaggedCount == 1 -> SentinelOrange
        pillar.unknownCount >= 2 -> NexarvisWarning
        else -> NexarvisSuccess
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("sentinel_pillar_${pillar.id}"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = NexarvisSurface),
        border = BorderStroke(1.dp, if (pillar.flaggedCount > 0) accent.copy(alpha = 0.55f) else NexarvisBorder)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onToggleExpand)
                    .padding(14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = pillar.title,
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = NexarvisWhiteText
                    )
                    Text(
                        text = pillar.subtitle,
                        fontSize = 10.5.sp,
                        color = NexarvisSecondaryText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = accent.copy(alpha = 0.16f)
                ) {
                    Text(
                        text = if (pillar.flaggedCount > 0) "${pillar.flaggedCount} FLAG" else "${pillar.passedCount}/${pillar.signals.size}",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = accent,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }

                Spacer(modifier = Modifier.width(4.dp))

                Icon(
                    imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                    contentDescription = if (expanded) "Collapse" else "Expand",
                    tint = NexarvisCyan
                )
            }

            AnimatedVisibility(visible = expanded) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 12.dp, end = 12.dp, bottom = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    HorizontalDivider(color = NexarvisBorder)
                    pillar.signals.forEach { signal ->
                        val sigColor = when (signal.status) {
                            SentinelSignalStatus.PASS -> NexarvisSuccess
                            SentinelSignalStatus.FLAG -> NexarvisError
                            SentinelSignalStatus.UNKNOWN -> NexarvisWarning
                        }
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = NexarvisBg,
                            border = BorderStroke(1.dp, if (signal.status == SentinelSignalStatus.FLAG) NexarvisError.copy(alpha = 0.45f) else NexarvisBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(
                                            imageVector = when (signal.status) {
                                                SentinelSignalStatus.PASS -> Icons.Rounded.CheckCircle
                                                SentinelSignalStatus.FLAG -> Icons.Rounded.Error
                                                SentinelSignalStatus.UNKNOWN -> Icons.Rounded.HelpOutline
                                            },
                                            contentDescription = signal.status.label,
                                            tint = sigColor,
                                            modifier = Modifier.size(15.dp)
                                        )
                                        Text(
                                            text = signal.name,
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = NexarvisWhiteText
                                        )
                                    }
                                    Text(
                                        text = if (signal.severityPoints > 0) "+${signal.severityPoints} pts" else signal.status.label,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontFamily = FontFamily.Monospace,
                                        color = sigColor
                                    )
                                }
                                Text(
                                    text = signal.detail,
                                    fontSize = 11.sp,
                                    color = NexarvisSecondaryText,
                                    lineHeight = 15.sp
                                )
                                Text(
                                    text = "Source: ${signal.source}",
                                    fontSize = 9.5.sp,
                                    color = NexarvisMutedText
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
