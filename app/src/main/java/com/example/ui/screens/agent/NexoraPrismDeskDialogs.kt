package com.example.ui.screens.agent

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.prism.NexoraPrismDeskEngine
import com.example.prism.PrismPriceAlert
import com.example.prism.PrismSavedCase
import com.example.prism.PrismTokenAsset
import com.example.ui.theme.JetBrainsMonoFontFamily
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
import java.util.Locale
import kotlin.math.roundToInt

@Composable
internal fun PrismTokenResearchDrawerDialog(
    asset: PrismTokenAsset,
    isBookmarked: Boolean,
    onToggleBookmark: () -> Unit,
    onQuickAddAlert: () -> Unit,
    onAnalyzeWithAgent: (String) -> Unit,
    onDismiss: () -> Unit,
    isWatchlisted: Boolean = false,
    onToggleWatchlist: (() -> Unit)? = null
) {
    val sparkPoints = asset.sparkline7d.ifEmpty { listOf(asset.priceUsd) }
    var selectedIdx by remember(asset.id) { mutableIntStateOf(sparkPoints.lastIndex.coerceAtLeast(0)) }
    val selectedPrice = sparkPoints.getOrElse(selectedIdx) { asset.priceUsd }
    val isUp = asset.change24hPct >= 0.0
    val trendColor = if (isUp) NexarvisSuccess else NexarvisError
    val riskColor = when (asset.prismScore.riskRating) {
        "Low" -> NexarvisSuccess
        "Moderate" -> NexarvisCyan
        "Elevated" -> NexarvisWarning
        else -> NexarvisError
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 18.dp)
                .heightIn(max = 700.dp)
                .testTag("prism_token_research_drawer"),
            shape = RoundedCornerShape(24.dp),
            color = NexarvisBg,
            border = BorderStroke(
                1.dp,
                Brush.linearGradient(listOf(NexarvisCyan.copy(alpha = 0.55f), NexarvisViolet.copy(alpha = 0.55f)))
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = "#${asset.rank}",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = NexarvisCyan,
                                fontFamily = JetBrainsMonoFontFamily
                            )
                            Text(
                                text = asset.name,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold,
                                color = NexarvisWhiteText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = asset.symbol,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = NexarvisSecondaryText,
                                fontFamily = JetBrainsMonoFontFamily
                            )
                        }
                        Spacer(modifier = Modifier.height(3.dp))
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Rounded.Verified, contentDescription = null, tint = NexarvisSuccess, modifier = Modifier.size(13.dp))
                            Text(
                                text = "${asset.sourceLabel} • ${asset.category.label}",
                                fontSize = 11.sp,
                                color = NexarvisSecondaryText
                            )
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = onToggleBookmark,
                            modifier = Modifier.testTag("prism_drawer_bookmark_button")
                        ) {
                            Icon(
                                imageVector = if (isBookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                                contentDescription = "Bookmark case",
                                tint = if (isBookmarked) NexarvisCyan else NexarvisSecondaryText
                            )
                        }
                        IconButton(onClick = onDismiss) {
                            Icon(Icons.Rounded.Close, contentDescription = "Close", tint = NexarvisSecondaryText)
                        }
                    }
                }

                // Live Price + Metrics Strip
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = NexarvisSurface,
                    border = BorderStroke(1.dp, NexarvisBorder)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Live Price", fontSize = 10.sp, color = NexarvisMutedText)
                            Text(
                                text = NexoraPrismDeskEngine.formatPriceUsd(asset.priceUsd),
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold,
                                color = NexarvisWhiteText,
                                fontFamily = JetBrainsMonoFontFamily
                            )
                            Text(
                                text = "${if (isUp) "+" else ""}${String.format(Locale.US, "%.2f%%", asset.change24hPct)} (24h)",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = trendColor,
                                fontFamily = JetBrainsMonoFontFamily
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("24h Volume", fontSize = 10.sp, color = NexarvisMutedText)
                            Text(
                                text = NexoraPrismDeskEngine.formatCompactUsd(asset.volume24hUsd),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = NexarvisWhiteText,
                                fontFamily = JetBrainsMonoFontFamily
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Turnover ${String.format(Locale.US, "%.1f%%", asset.turnover24hPct)}",
                                fontSize = 11.sp,
                                color = NexarvisCyan,
                                fontFamily = JetBrainsMonoFontFamily
                            )
                        }
                    }
                }

                // Interactive 7-Day Price Trend Sparkline Chart
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = NexarvisSurface,
                    border = BorderStroke(1.dp, NexarvisBorder)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("7-DAY PRICE TREND (TAP CHART)", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = NexarvisCyan)
                            Text(
                                text = "Pt ${selectedIdx + 1}/${sparkPoints.size}: ${NexoraPrismDeskEngine.formatPriceUsd(selectedPrice)}",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = NexarvisWhiteText,
                                fontFamily = JetBrainsMonoFontFamily
                            )
                        }

                        Canvas(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(110.dp)
                                .pointerInput(sparkPoints) {
                                    detectTapGestures { offset ->
                                        if (sparkPoints.size > 1 && size.width > 0) {
                                            val ratio = (offset.x / size.width.toFloat()).coerceIn(0f, 1f)
                                            selectedIdx = (ratio * (sparkPoints.size - 1)).roundToInt()
                                        }
                                    }
                                }
                        ) {
                            val minV = sparkPoints.minOrNull() ?: 0.0
                            val maxV = sparkPoints.maxOrNull() ?: 1.0
                            val span = (maxV - minV).let { if (it <= 1e-9) 1.0 else it }
                            val padY = 12.dp.toPx()
                            val usableH = (size.height - padY * 2).coerceAtLeast(1f)
                            val stepX = if (sparkPoints.size > 1) size.width / (sparkPoints.size - 1) else size.width

                            val linePath = Path()
                            val fillPath = Path()
                            val coords = sparkPoints.mapIndexed { idx, v ->
                                val x = idx * stepX
                                val norm = ((v - minV) / span).toFloat()
                                val y = padY + (1f - norm) * usableH
                                Offset(x, y)
                            }
                            coords.forEachIndexed { idx, pt ->
                                if (idx == 0) {
                                    linePath.moveTo(pt.x, pt.y)
                                    fillPath.moveTo(pt.x, size.height)
                                    fillPath.lineTo(pt.x, pt.y)
                                } else {
                                    linePath.lineTo(pt.x, pt.y)
                                    fillPath.lineTo(pt.x, pt.y)
                                }
                            }
                            fillPath.lineTo(coords.last().x, size.height)
                            fillPath.close()

                            drawPath(
                                path = fillPath,
                                brush = Brush.verticalGradient(
                                    listOf(trendColor.copy(alpha = 0.28f), Color.Transparent)
                                )
                            )
                            drawPath(
                                path = linePath,
                                color = trendColor,
                                style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round)
                            )

                            val active = coords.getOrElse(selectedIdx) { coords.last() }
                            drawLine(
                                color = NexarvisCyan.copy(alpha = 0.45f),
                                start = Offset(active.x, 0f),
                                end = Offset(active.x, size.height),
                                strokeWidth = 1.dp.toPx()
                            )
                            drawCircle(color = Color.White, radius = 5.5.dp.toPx(), center = active)
                            drawCircle(color = trendColor, radius = 3.5.dp.toPx(), center = active)
                        }
                    }
                }

                // Multi-Factor Prism Score Breakdown
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = NexarvisSurface,
                    border = BorderStroke(1.dp, NexarvisBorder)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("PRISM SCORE BREAKDOWN", fontSize = 10.5.sp, fontWeight = FontWeight.Bold, color = NexarvisCyan)
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(riskColor.copy(alpha = 0.16f))
                                        .padding(horizontal = 8.dp, vertical = 3.dp)
                                ) {
                                    Text(
                                        text = "Risk: ${asset.prismScore.riskRating}",
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = riskColor
                                    )
                                }
                                Text(
                                    text = "${asset.prismScore.total}/100",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = NexarvisWhiteText,
                                    fontFamily = JetBrainsMonoFontFamily
                                )
                            }
                        }

                        PrismFactorBar("Size (Market Cap Depth)", asset.prismScore.sizeScore, 35, NexarvisPrimaryBlue)
                        PrismFactorBar("Liquidity & Turnover", asset.prismScore.liquidityScore, 35, NexarvisCyan)
                        PrismFactorBar("Calm / Volatility Stability", asset.prismScore.calmScore, 30, NexarvisSuccess)
                    }
                }

                // Action Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onQuickAddAlert,
                        modifier = Modifier
                            .weight(1f)
                            .height(46.dp),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, NexarvisCyan.copy(alpha = 0.6f))
                    ) {
                        Icon(Icons.Rounded.NotificationsActive, contentDescription = null, tint = NexarvisCyan, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Price Alert", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = NexarvisCyan)
                    }

                    OutlinedButton(
                        onClick = onToggleBookmark,
                        modifier = Modifier
                            .weight(1f)
                            .height(46.dp),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, NexarvisViolet.copy(alpha = 0.6f))
                    ) {
                        Icon(
                            if (isBookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                            contentDescription = null,
                            tint = NexarvisViolet,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (isBookmarked) "Pinned Case" else "Pin to Case", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = NexarvisWhiteText)
                    }
                }

                if (onToggleWatchlist != null) {
                    OutlinedButton(
                        onClick = onToggleWatchlist,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, NexarvisWarning.copy(alpha = 0.65f))
                    ) {
                        Text(
                            text = if (isWatchlisted) "★ In Watchlist (Tap to Remove)" else "☆ Add ${asset.symbol} to Watchlist",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = NexarvisWarning
                        )
                    }
                }

                Button(
                    onClick = {
                        onAnalyzeWithAgent(NexoraPrismDeskEngine.buildAgentResearchPrompt(asset))
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("prism_analyze_with_agent_button"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = NexarvisPrimaryBlue)
                ) {
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Analyze & Write Case with Nexora Agent", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun PrismFactorBar(label: String, score: Int, maxScore: Int, color: Color) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, fontSize = 11.5.sp, color = NexarvisSecondaryText)
            Text(
                text = "$score / $maxScore",
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Bold,
                color = NexarvisWhiteText,
                fontFamily = JetBrainsMonoFontFamily
            )
        }
        LinearProgressIndicator(
            progress = { (score.toFloat() / maxScore.toFloat()).coerceIn(0f, 1f) },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(999.dp)),
            color = color,
            trackColor = NexarvisSurfaceElevated
        )
    }
}

@Composable
internal fun PrismWalletLookupDialog(
    initialAddress: String,
    onBookmarkCase: (title: String, target: String, note: String, score: Int) -> Unit,
    onDismiss: () -> Unit
) {
    var addressInput by remember {
        mutableStateOf(
            initialAddress.ifBlank { "0xd8dA6BF26964aF9D7eEd9e03E53415D37aA96045" }
        )
    }
    val report = remember(addressInput) { NexoraPrismDeskEngine.inspectWalletAddress(addressInput) }

    PrismSimpleModalShell(title = "Wallet / Token Lookup", subtitle = "Inspect 0x EVM or Solana addresses", onDismiss = onDismiss) {
        OutlinedTextField(
            value = addressInput,
            onValueChange = { addressInput = it },
            label = { Text("Paste 0x or Solana Address") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            colors = prismFieldColors()
        )
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = NexarvisSurface,
            border = BorderStroke(1.dp, if (report.formatValid) NexarvisCyan.copy(alpha = 0.45f) else NexarvisWarning.copy(alpha = 0.5f))
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(report.chain, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = NexarvisCyan)
                    Text(
                        text = "Risk: ${report.riskLevel}",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (report.riskLevel == "Low") NexarvisSuccess else NexarvisWarning
                    )
                }
                Text("Estimated Balance: ${report.estimatedNativeBalance}", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = NexarvisWhiteText)
                Text("30d Activity: ${report.recentTxCount30d} transactions • ${report.riskVerdict}", fontSize = 11.5.sp, color = NexarvisSecondaryText)
                report.highlights.forEach { bullet ->
                    Text("• $bullet", fontSize = 11.sp, color = NexarvisWhiteText)
                }
            }
        }
        if (report.formatValid) {
            Button(
                onClick = {
                    onBookmarkCase(
                        "Wallet: ${report.address.take(10)}…",
                        report.address,
                        "${report.chain} • ${report.riskVerdict}",
                        if (report.riskLevel == "Low") 84 else 66
                    )
                    onDismiss()
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = NexarvisPrimaryBlue)
            ) {
                Text("Save Wallet Finding to Case List", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
internal fun PrismThreatScanDialog(
    initialQuery: String,
    assets: List<PrismTokenAsset>,
    onBookmarkCase: (title: String, target: String, note: String, score: Int) -> Unit,
    onDismiss: () -> Unit
) {
    var targetInput by remember { mutableStateOf(initialQuery.ifBlank { "SOL" }) }
    val scan = remember(targetInput, assets) { NexoraPrismDeskEngine.runContractThreatScan(targetInput, assets) }
    val scoreColor = when {
        scan.safetyScore >= 75 -> NexarvisSuccess
        scan.safetyScore >= 55 -> NexarvisWarning
        else -> NexarvisError
    }

    PrismSimpleModalShell(title = "Contract Threat Scan", subtitle = "Liquidity lock, owner authority & tax checks", onDismiss = onDismiss) {
        OutlinedTextField(
            value = targetInput,
            onValueChange = { targetInput = it },
            label = { Text("Token Ticker or 0x / Solana Contract") },
            singleLine = true,
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = NexarvisCyan) },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            colors = prismFieldColors()
        )
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = NexarvisSurface,
            border = BorderStroke(1.dp, scoreColor.copy(alpha = 0.5f))
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Shield, contentDescription = null, tint = scoreColor, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(scan.verdict, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = scoreColor)
                    }
                    Text(
                        text = "${scan.safetyScore}/100",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = NexarvisWhiteText,
                        fontFamily = JetBrainsMonoFontFamily
                    )
                }
                Text("${scan.target} • ${scan.chain}", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = NexarvisWhiteText)
                Text("Liquidity: ${scan.liquidityNote}", fontSize = 11.5.sp, color = NexarvisSecondaryText)
                Text("Owner Controls: ${scan.ownerPrivileges}", fontSize = 11.5.sp, color = NexarvisSecondaryText)
                Text(
                    text = "Buy Tax: ${scan.buyTaxPct.roundToInt()}%  •  Sell Tax: ${scan.sellTaxPct.roundToInt()}%  •  Honeypot: ${if (scan.honeypotFlag) "FLAGGED" else "Clear"}",
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (scan.honeypotFlag) NexarvisError else NexarvisSuccess,
                    fontFamily = JetBrainsMonoFontFamily
                )
            }
        }
        Button(
            onClick = {
                onBookmarkCase("Scan: ${scan.target}", scan.target, "${scan.verdict} (${scan.safetyScore}/100)", scan.safetyScore)
                onDismiss()
            },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = NexarvisViolet)
        ) {
            Text("Bookmark Scan to Saved Case List", fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
internal fun PrismSavedCasesDialog(
    cases: List<PrismSavedCase>,
    onDeleteCase: (String) -> Unit,
    onDismiss: () -> Unit
) {
    PrismSimpleModalShell(title = "Saved Case List", subtitle = "${cases.size} locally persisted research bookmarks", onDismiss = onDismiss) {
        if (cases.isEmpty()) {
            Text(
                text = "No saved cases yet. Tap any token on the board or run a Threat Scan to bookmark findings locally.",
                fontSize = 12.sp,
                color = NexarvisSecondaryText
            )
        } else {
            cases.forEach { item ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = NexarvisSurface,
                    border = BorderStroke(1.dp, NexarvisBorder)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(item.title, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = NexarvisWhiteText)
                            Text(item.note, fontSize = 11.sp, color = NexarvisSecondaryText, maxLines = 2, overflow = TextOverflow.Ellipsis)
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "${item.prismScore}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = NexarvisCyan,
                            fontFamily = JetBrainsMonoFontFamily
                        )
                        IconButton(onClick = { onDeleteCase(item.id) }) {
                            Icon(Icons.Rounded.DeleteOutline, contentDescription = "Remove case", tint = NexarvisError, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun PrismPriceAlertsDialog(
    assets: List<PrismTokenAsset>,
    alerts: List<PrismPriceAlert>,
    onAddAlert: (symbol: String, targetPrice: Double, direction: String) -> Unit,
    onToggleAlert: (String) -> Unit,
    onDeleteAlert: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var selectedSymbol by remember { mutableStateOf(assets.firstOrNull()?.symbol ?: "BTC") }
    var targetPriceInput by remember {
        mutableStateOf(
            String.format(Locale.US, "%.2f", (assets.firstOrNull()?.priceUsd ?: 90000.0) * 1.05)
        )
    }
    var direction by remember { mutableStateOf("ABOVE") }

    PrismSimpleModalShell(title = "Price Alerts", subtitle = "Local target triggers saved on device", onDismiss = onDismiss) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            assets.take(8).forEach { asset ->
                FilterChip(
                    selected = selectedSymbol == asset.symbol,
                    onClick = {
                        selectedSymbol = asset.symbol
                        targetPriceInput = String.format(Locale.US, "%.2f", asset.priceUsd * 1.05)
                    },
                    label = { Text(asset.symbol, fontSize = 11.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = NexarvisCyan,
                        selectedLabelColor = NexarvisBg
                    )
                )
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = targetPriceInput,
                onValueChange = { targetPriceInput = it },
                label = { Text("Target USD") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(14.dp),
                colors = prismFieldColors()
            )
            listOf("ABOVE", "BELOW").forEach { dir ->
                FilterChip(
                    selected = direction == dir,
                    onClick = { direction = dir },
                    label = { Text(dir, fontSize = 10.5.sp) }
                )
            }
        }

        Button(
            onClick = {
                val parsed = targetPriceInput.toDoubleOrNull()
                if (parsed != null && parsed > 0.0) {
                    onAddAlert(selectedSymbol, parsed, direction)
                }
            },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = NexarvisPrimaryBlue)
        ) {
            Text("Create Price Alert", fontWeight = FontWeight.Bold)
        }

        alerts.forEach { alert ->
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = NexarvisSurface,
                border = BorderStroke(1.dp, NexarvisBorder)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${alert.symbol} ${alert.direction} ${NexoraPrismDeskEngine.formatPriceUsd(alert.targetPriceUsd)}",
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = NexarvisWhiteText,
                            fontFamily = JetBrainsMonoFontFamily
                        )
                    }
                    Switch(
                        checked = alert.enabled,
                        onCheckedChange = { onToggleAlert(alert.id) },
                        colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = NexarvisCyan)
                    )
                    IconButton(onClick = { onDeleteAlert(alert.id) }) {
                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete alert", tint = NexarvisError, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun PrismSimpleModalShell(
    title: String,
    subtitle: String,
    onDismiss: () -> Unit,
    content: @Composable () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 20.dp)
                .heightIn(max = 640.dp),
            shape = RoundedCornerShape(22.dp),
            color = NexarvisBg,
            border = BorderStroke(1.dp, NexarvisCyan.copy(alpha = 0.45f))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(title, fontSize = 15.5.sp, fontWeight = FontWeight.Bold, color = NexarvisWhiteText)
                        Text(subtitle, fontSize = 11.sp, color = NexarvisSecondaryText)
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close", tint = NexarvisSecondaryText)
                    }
                }
                content()
            }
        }
    }
}

@Composable
internal fun prismFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = NexarvisCyan,
    unfocusedBorderColor = NexarvisBorder,
    focusedLabelColor = NexarvisCyan,
    unfocusedLabelColor = NexarvisSecondaryText,
    focusedTextColor = NexarvisWhiteText,
    unfocusedTextColor = NexarvisWhiteText,
    focusedContainerColor = NexarvisSurface,
    unfocusedContainerColor = NexarvisSurface
)
