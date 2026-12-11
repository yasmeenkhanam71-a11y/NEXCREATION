package com.example.ui.screens.agent

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Api
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.FilterList
import androidx.compose.material.icons.rounded.FolderSpecial
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.PieChart
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.AlertDialog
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
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.prism.ActivityEventType
import com.example.prism.NexoraPrismDeskEngine
import com.example.prism.NexoraPrismTerminalEngine
import com.example.prism.PrismActivityEvent
import com.example.prism.PrismMarketSnapshot
import com.example.prism.PrismOnChainEntity
import com.example.prism.PrismPersistedState
import com.example.prism.PrismPortfolioHolding
import com.example.prism.PrismPriceAlert
import com.example.prism.PrismProvenanceInfo
import com.example.prism.PrismSavedCase
import com.example.prism.PrismSavedRoom
import com.example.prism.PrismScreenerFilter
import com.example.prism.PrismTokenAsset
import com.example.prism.ScreenerCapTier
import com.example.prism.ScreenerChangeBand
import com.example.prism.ScreenerSortBy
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
import kotlinx.coroutines.launch
import java.util.Locale
import java.util.UUID

@Immutable
data class PrismTerminalPalette(
    val isLight: Boolean,
    val bg: Color,
    val surface: Color,
    val surfaceElevated: Color,
    val border: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textMuted: Color,
    val accentPrimary: Color,
    val accentCyan: Color,
    val accentViolet: Color,
    val success: Color,
    val warning: Color,
    val error: Color
)

@Composable
fun rememberPrismTerminalPalette(isLight: Boolean): PrismTerminalPalette = remember(isLight) {
    if (isLight) {
        PrismTerminalPalette(
            isLight = true,
            bg = Color(0xFFF5F7FB),
            surface = Color(0xFFFFFFFF),
            surfaceElevated = Color(0xFFEEF2F8),
            border = Color(0xFFD6DFEB),
            textPrimary = Color(0xFF0F172A),
            textSecondary = Color(0xFF475569),
            textMuted = Color(0xFF64748B),
            accentPrimary = Color(0xFF1D4ED8),
            accentCyan = Color(0xFF0284C7),
            accentViolet = Color(0xFF6D28D9),
            success = Color(0xFF059669),
            warning = Color(0xFFD97706),
            error = Color(0xFFDC2626)
        )
    } else {
        PrismTerminalPalette(
            isLight = false,
            bg = NexarvisBg,
            surface = NexarvisSurface,
            surfaceElevated = NexarvisSurfaceElevated,
            border = NexarvisBorder,
            textPrimary = NexarvisWhiteText,
            textSecondary = NexarvisSecondaryText,
            textMuted = NexarvisMutedText,
            accentPrimary = NexarvisPrimaryBlue,
            accentCyan = NexarvisCyan,
            accentViolet = NexarvisViolet,
            success = NexarvisSuccess,
            warning = NexarvisWarning,
            error = NexarvisError
        )
    }
}

@Composable
internal fun prismThemedFieldColors(palette: PrismTerminalPalette) = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = palette.accentCyan,
    unfocusedBorderColor = palette.border,
    focusedTextColor = palette.textPrimary,
    unfocusedTextColor = palette.textPrimary,
    focusedLabelColor = palette.accentCyan,
    unfocusedLabelColor = palette.textMuted,
    focusedPlaceholderColor = palette.textMuted,
    unfocusedPlaceholderColor = palette.textMuted,
    cursorColor = palette.accentCyan,
    focusedContainerColor = palette.surfaceElevated,
    unfocusedContainerColor = palette.surfaceElevated
)

@Composable
fun PrismProvenancePill(
    provenance: PrismProvenanceInfo,
    nowMs: Long,
    palette: PrismTerminalPalette,
    modifier: Modifier = Modifier
) {
    var showInfo by remember { mutableStateOf(false) }

    Surface(
        shape = RoundedCornerShape(999.dp),
        color = palette.accentCyan.copy(alpha = if (palette.isLight) 0.10f else 0.13f),
        border = BorderStroke(1.dp, palette.accentCyan.copy(alpha = 0.35f)),
        modifier = modifier
            .clickable { showInfo = true }
            .testTag("prism_provenance_pill")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Verified,
                contentDescription = "Source provenance",
                tint = palette.accentCyan,
                modifier = Modifier.size(12.dp)
            )
            Text(
                text = "${provenance.provider} • ${provenance.readingAgeLabel(nowMs)}",
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
                color = palette.accentCyan,
                fontFamily = JetBrainsMonoFontFamily,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Icon(
                imageVector = Icons.Rounded.Info,
                contentDescription = "Provenance invalidation criteria",
                tint = palette.textMuted,
                modifier = Modifier.size(11.dp)
            )
        }
    }

    if (showInfo) {
        AlertDialog(
            onDismissRequest = { showInfo = false },
            containerColor = palette.surface,
            title = {
                Text(
                    "Data Provenance & Invalidation",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = palette.textPrimary
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Provider: ${provenance.provider}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = palette.accentCyan,
                        fontFamily = JetBrainsMonoFontFamily
                    )
                    Text(
                        text = "Reading age: ${provenance.readingAgeLabel(nowMs)}",
                        fontSize = 12.sp,
                        color = palette.textSecondary,
                        fontFamily = JetBrainsMonoFontFamily
                    )
                    Text(
                        text = "What invalidates this reading:",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = palette.textPrimary
                    )
                    Text(
                        text = provenance.invalidationSignal,
                        fontSize = 12.sp,
                        color = palette.textSecondary,
                        lineHeight = 17.sp
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { showInfo = false }) {
                    Text("Understood", color = palette.accentCyan, fontWeight = FontWeight.Bold)
                }
            }
        )
    }
}

@Composable
fun PrismShimmerLoadingRows(
    palette: PrismTerminalPalette,
    count: Int = 4
) {
    val transition = rememberInfiniteTransition(label = "prism_shimmer")
    val alpha by transition.animateFloat(
        initialValue = 0.25f,
        targetValue = 0.65f,
        animationSpec = infiniteRepeatable(
            animation = tween(850, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "shimmer_alpha"
    )
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        repeat(count) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = palette.surface,
                border = BorderStroke(1.dp, palette.border),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Box(
                            modifier = Modifier
                                .width(110.dp)
                                .height(13.dp)
                                .alpha(alpha)
                                .clip(RoundedCornerShape(6.dp))
                                .background(palette.surfaceElevated)
                        )
                        Box(
                            modifier = Modifier
                                .width(72.dp)
                                .height(10.dp)
                                .alpha(alpha)
                                .clip(RoundedCornerShape(6.dp))
                                .background(palette.surfaceElevated)
                        )
                    }
                    Box(
                        modifier = Modifier
                            .width(64.dp)
                            .height(22.dp)
                            .alpha(alpha)
                            .clip(RoundedCornerShape(6.dp))
                            .background(palette.surfaceElevated)
                    )
                }
            }
        }
    }
}

@Composable
fun PrismInlineSparkline(
    points: List<Double>,
    isUp: Boolean,
    palette: PrismTerminalPalette,
    modifier: Modifier = Modifier
) {
    val strokeColor = if (isUp) palette.success else palette.error
    val safePoints = if (points.size >= 2) points else listOf(1.0, 1.0)
    Canvas(modifier = modifier) {
        val minV = safePoints.minOrNull() ?: 0.0
        val maxV = safePoints.maxOrNull() ?: 1.0
        val span = (maxV - minV).let { if (it <= 1e-9) 1.0 else it }
        val stepX = size.width / (safePoints.size - 1).coerceAtLeast(1)
        val padY = 3.dp.toPx()
        val usableH = (size.height - padY * 2).coerceAtLeast(1f)
        val path = Path()
        safePoints.forEachIndexed { i, v ->
            val x = i * stepX
            val y = padY + (1f - ((v - minV) / span).toFloat()) * usableH
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        drawPath(
            path = path,
            color = strokeColor,
            style = Stroke(width = 1.75.dp.toPx(), cap = StrokeCap.Round)
        )
    }
}

// =========================================================================
// WORKSPACE 3: MULTI-FILTER SCREENER
// =========================================================================
@Composable
fun PrismScreenerWorkspace(
    assets: List<PrismTokenAsset>,
    palette: PrismTerminalPalette,
    onSelectToken: (PrismTokenAsset) -> Unit
) {
    var filter by remember { mutableStateOf(PrismScreenerFilter()) }
    val results = remember(assets, filter) {
        NexoraPrismTerminalEngine.filterAndSortAssets(assets, filter)
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.testTag("prism_screener_workspace")) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = palette.surface,
            border = BorderStroke(1.dp, palette.border)
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.FilterList, contentDescription = null, tint = palette.accentCyan, modifier = Modifier.size(17.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Multi-Factor Token Screener", fontSize = 13.5.sp, fontWeight = FontWeight.Bold, color = palette.textPrimary)
                    }
                    TextButton(onClick = { filter = PrismScreenerFilter() }, modifier = Modifier.testTag("prism_screener_reset")) {
                        Text("Reset", fontSize = 11.5.sp, color = palette.accentCyan, fontWeight = FontWeight.Bold)
                    }
                }

                // Market Cap Tier
                Text("MARKET CAP TIER", fontSize = 9.5.sp, fontWeight = FontWeight.Bold, color = palette.textMuted)
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    ScreenerCapTier.entries.forEach { tier ->
                        FilterChip(
                            selected = filter.capTier == tier,
                            onClick = { filter = filter.copy(capTier = tier) },
                            label = { Text(tier.label, fontSize = 10.5.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = palette.accentPrimary,
                                selectedLabelColor = Color.White,
                                containerColor = palette.surfaceElevated,
                                labelColor = palette.textSecondary
                            )
                        )
                    }
                }

                // 24h Momentum Band
                Text("24H PERFORMANCE", fontSize = 9.5.sp, fontWeight = FontWeight.Bold, color = palette.textMuted)
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    ScreenerChangeBand.entries.forEach { band ->
                        FilterChip(
                            selected = filter.changeBand == band,
                            onClick = { filter = filter.copy(changeBand = band) },
                            label = { Text(band.label, fontSize = 10.5.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = palette.accentCyan,
                                selectedLabelColor = if (palette.isLight) Color.White else NexarvisBg,
                                containerColor = palette.surfaceElevated,
                                labelColor = palette.textSecondary
                            )
                        )
                    }
                }

                // Min Prism Score + Min Turnover
                Text("MIN PRISM SCORE & TURNOVER", fontSize = 9.5.sp, fontWeight = FontWeight.Bold, color = palette.textMuted)
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(0 to "Any Score", 60 to "Score ≥ 60", 75 to "Score ≥ 75", 85 to "Score ≥ 85").forEach { (sc, lbl) ->
                        FilterChip(
                            selected = filter.minPrismScore == sc,
                            onClick = { filter = filter.copy(minPrismScore = sc) },
                            label = { Text(lbl, fontSize = 10.5.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = palette.accentViolet,
                                selectedLabelColor = Color.White,
                                containerColor = palette.surfaceElevated,
                                labelColor = palette.textSecondary
                            )
                        )
                    }
                    listOf(0.0 to "Any Vol/Cap", 3.0 to "Turnover ≥ 3%", 8.0 to "Turnover ≥ 8%").forEach { (tv, lbl) ->
                        FilterChip(
                            selected = filter.minTurnoverPct == tv,
                            onClick = { filter = filter.copy(minTurnoverPct = tv) },
                            label = { Text(lbl, fontSize = 10.5.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = palette.success,
                                selectedLabelColor = Color.White,
                                containerColor = palette.surfaceElevated,
                                labelColor = palette.textSecondary
                            )
                        )
                    }
                }

                // Risk + Sort By
                Text("RISK RATING & SORT ORDER", fontSize = 9.5.sp, fontWeight = FontWeight.Bold, color = palette.textMuted)
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("All", "Low", "Moderate", "Elevated").forEach { rk ->
                        FilterChip(
                            selected = filter.riskLevel == rk,
                            onClick = { filter = filter.copy(riskLevel = rk) },
                            label = { Text("Risk: $rk", fontSize = 10.5.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = palette.warning,
                                selectedLabelColor = Color.White,
                                containerColor = palette.surfaceElevated,
                                labelColor = palette.textSecondary
                            )
                        )
                    }
                }
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    ScreenerSortBy.entries.forEach { sort ->
                        FilterChip(
                            selected = filter.sortBy == sort,
                            onClick = { filter = filter.copy(sortBy = sort) },
                            label = { Text("Sort: ${sort.label}", fontSize = 10.5.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = palette.accentPrimary,
                                selectedLabelColor = Color.White,
                                containerColor = palette.surfaceElevated,
                                labelColor = palette.textSecondary
                            )
                        )
                    }
                }
            }
        }

        Text(
            text = "${results.size} of ${assets.size} assets match criteria",
            fontSize = 11.5.sp,
            fontWeight = FontWeight.SemiBold,
            color = palette.textSecondary,
            fontFamily = JetBrainsMonoFontFamily
        )

        if (results.isEmpty()) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = palette.surface,
                border = BorderStroke(1.dp, palette.border),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    "No tokens match the current screener thresholds. Tap Reset to view the full ranked universe.",
                    fontSize = 12.sp,
                    color = palette.textSecondary,
                    modifier = Modifier.padding(14.dp)
                )
            }
        } else {
            results.forEach { asset ->
                val isUp = asset.change24hPct >= 0.0
                val deltaColor = if (isUp) palette.success else palette.error
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = palette.surface,
                    border = BorderStroke(1.dp, palette.border),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSelectToken(asset) }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1.1f)) {
                            Text("${asset.symbol} • #${asset.rank}", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = palette.textPrimary)
                            Text(
                                "${NexoraPrismDeskEngine.formatCompactUsd(asset.marketCapUsd)} cap • ${String.format(Locale.US, "%.1f%%", asset.turnover24hPct)} turn",
                                fontSize = 10.sp,
                                color = palette.textMuted,
                                fontFamily = JetBrainsMonoFontFamily
                            )
                        }
                        PrismInlineSparkline(
                            points = asset.sparkline7d,
                            isUp = isUp,
                            palette = palette,
                            modifier = Modifier
                                .width(52.dp)
                                .height(22.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column(horizontalAlignment = Alignment.End, modifier = Modifier.width(84.dp)) {
                            Text(
                                NexoraPrismDeskEngine.formatPriceUsd(asset.priceUsd),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = palette.textPrimary,
                                fontFamily = JetBrainsMonoFontFamily
                            )
                            Text(
                                "${if (isUp) "+" else ""}${String.format(Locale.US, "%.2f%%", asset.change24hPct)}",
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = deltaColor,
                                fontFamily = JetBrainsMonoFontFamily
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(palette.accentCyan.copy(alpha = 0.14f))
                                .padding(horizontal = 7.dp, vertical = 4.dp)
                        ) {
                            Text(
                                "${asset.prismScore.total}",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = palette.accentCyan,
                                fontFamily = JetBrainsMonoFontFamily
                            )
                        }
                    }
                }
            }
        }
    }
}

// =========================================================================
// WORKSPACE 5: WALLETS & ENTITIES EXPLORER
// =========================================================================
@Composable
fun PrismWalletsEntitiesWorkspace(
    initialAddress: String,
    assets: List<PrismTokenAsset>,
    palette: PrismTerminalPalette,
    onSendToSentinel: (String) -> Unit,
    onPinToInvestigation: (title: String, target: String, note: String, score: Int) -> Unit
) {
    var mode by remember { mutableIntStateOf(if (initialAddress.isNotBlank()) 0 else 1) } // 0 = Wallets, 1 = Entities
    var walletInput by remember(initialAddress) {
        mutableStateOf(initialAddress.ifBlank { NexoraPrismTerminalEngine.LABELED_ENTITIES.first().primaryAddress })
    }
    var entityFilter by remember { mutableStateOf("All") }

    val detail = remember(walletInput, assets) {
        NexoraPrismTerminalEngine.inspectWalletDeep(walletInput, assets)
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.testTag("prism_wallets_entities_workspace")) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(palette.surface)
                .border(1.dp, palette.border, RoundedCornerShape(12.dp))
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            listOf("Wallets Explorer" to Icons.Rounded.AccountBalanceWallet, "Entities Directory (8)" to Icons.Rounded.AccountBalance).forEachIndexed { idx, (label, icon) ->
                val selected = mode == idx
                Surface(
                    shape = RoundedCornerShape(9.dp),
                    color = if (selected) palette.accentPrimary else Color.Transparent,
                    modifier = Modifier
                        .weight(1f)
                        .clickable { mode = idx }
                ) {
                    Row(
                        modifier = Modifier.padding(vertical = 9.dp, horizontal = 8.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(icon, contentDescription = null, tint = if (selected) Color.White else palette.textSecondary, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(label, fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = if (selected) Color.White else palette.textSecondary)
                    }
                }
            }
        }

        if (mode == 0) {
            OutlinedTextField(
                value = walletInput,
                onValueChange = { walletInput = it },
                label = { Text("Inspect EVM (0x...) or Solana Address") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = prismThemedFieldColors(palette)
            )

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = palette.surface,
                border = BorderStroke(1.dp, palette.border)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(detail.inspection.chain, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = palette.accentCyan)
                            Text(
                                NexoraPrismDeskEngine.formatCompactUsd(detail.totalValueUsd),
                                fontSize = 22.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = palette.textPrimary,
                                fontFamily = JetBrainsMonoFontFamily
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = palette.accentViolet.copy(alpha = 0.14f),
                            border = BorderStroke(1.dp, palette.accentViolet.copy(alpha = 0.4f))
                        ) {
                            Text(
                                detail.sentinelTag,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = palette.accentViolet,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Text("PUBLIC TOKEN BREAKDOWN", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = palette.textMuted)
                    detail.balances.forEach { bal ->
                        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(
                                    "${bal.symbol} (${String.format(Locale.US, "%.2f", bal.amount)})",
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = palette.textPrimary,
                                    fontFamily = JetBrainsMonoFontFamily
                                )
                                Text(
                                    "${NexoraPrismDeskEngine.formatCompactUsd(bal.valueUsd)} • ${bal.sharePct}%",
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = palette.accentCyan,
                                    fontFamily = JetBrainsMonoFontFamily
                                )
                            }
                            LinearProgressIndicator(
                                progress = { (bal.sharePct / 100f).coerceIn(0f, 1f) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(5.dp)
                                    .clip(RoundedCornerShape(99.dp)),
                                color = palette.accentCyan,
                                trackColor = palette.surfaceElevated
                            )
                        }
                    }

                    Text("RECENT TRANSACTION TIMELINE", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = palette.textMuted)
                    detail.recentTxs.forEach { tx ->
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = palette.surfaceElevated,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("${tx.action} • ${tx.assetSummary}", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = palette.textPrimary)
                                    Text("${tx.counterparty} • ${tx.hashShort}", fontSize = 10.sp, color = palette.textMuted, fontFamily = JetBrainsMonoFontFamily)
                                }
                                Text(tx.timeAgo, fontSize = 10.sp, color = palette.accentCyan, fontFamily = JetBrainsMonoFontFamily)
                            }
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = { onSendToSentinel(walletInput.trim()) },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, palette.accentViolet)
                        ) {
                            Icon(Icons.Rounded.Security, contentDescription = null, tint = palette.accentViolet, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(5.dp))
                            Text("Sentinel Scan", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = palette.accentViolet)
                        }
                        Button(
                            onClick = {
                                onPinToInvestigation(
                                    "Wallet Trace (${detail.inspection.chain})",
                                    walletInput.trim().take(16) + "...",
                                    "Est. ${NexoraPrismDeskEngine.formatCompactUsd(detail.totalValueUsd)} • ${detail.sentinelTag}",
                                    if (detail.inspection.riskLevel == "Low") 82 else 55
                                )
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = palette.accentPrimary)
                        ) {
                            Icon(Icons.Rounded.Bookmark, contentDescription = null, tint = Color.White, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(5.dp))
                            Text("Pin Case", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        }
                    }
                }
            }
        } else {
            // Entities Directory
            Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("All", "Exchange", "Bridge", "Protocol", "Foundation").forEach { type ->
                    FilterChip(
                        selected = entityFilter == type,
                        onClick = { entityFilter = type },
                        label = { Text(type, fontSize = 11.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = palette.accentPrimary,
                            selectedLabelColor = Color.White,
                            containerColor = palette.surface,
                            labelColor = palette.textSecondary
                        )
                    )
                }
            }
            val shown: List<PrismOnChainEntity> = remember(entityFilter) {
                NexoraPrismTerminalEngine.LABELED_ENTITIES.filter {
                    entityFilter == "All" || it.entityType.equals(entityFilter, ignoreCase = true)
                }
            }
            shown.forEach { ent ->
                val flowPos = ent.netFlow24hUsd >= 0.0
                val flowColor = if (flowPos) palette.success else palette.error
                Surface(
                    shape = RoundedCornerShape(15.dp),
                    color = palette.surface,
                    border = BorderStroke(1.dp, palette.border),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            walletInput = ent.primaryAddress
                            mode = 0
                        }
                ) {
                    Column(modifier = Modifier.padding(13.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(ent.name, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = palette.textPrimary)
                                Text("${ent.entityType} • ${ent.chain} • ${ent.taggedWalletCount} tagged wallets", fontSize = 10.5.sp, color = palette.textMuted)
                            }
                            Surface(shape = RoundedCornerShape(7.dp), color = palette.accentCyan.copy(alpha = 0.13f)) {
                                Text(ent.riskBadge, fontSize = 9.5.sp, fontWeight = FontWeight.Bold, color = palette.accentCyan, modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp))
                            }
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Column {
                                Text("Est. Holdings", fontSize = 9.5.sp, color = palette.textMuted)
                                Text(
                                    NexoraPrismDeskEngine.formatCompactUsd(ent.estimatedHoldingsUsd),
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = palette.textPrimary,
                                    fontFamily = JetBrainsMonoFontFamily
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text("24h Net Flow", fontSize = 9.5.sp, color = palette.textMuted)
                                Text(
                                    "${if (flowPos) "+" else "-"}${NexoraPrismDeskEngine.formatCompactUsd(kotlin.math.abs(ent.netFlow24hUsd))}",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = flowColor,
                                    fontFamily = JetBrainsMonoFontFamily
                                )
                            }
                        }
                        Text(
                            "Primary: ${ent.primaryAddress.take(18)}... • Top: ${ent.topAssets.joinToString(", ")}",
                            fontSize = 10.sp,
                            color = palette.textSecondary,
                            fontFamily = JetBrainsMonoFontFamily
                        )
                    }
                }
            }
        }
    }
}

// =========================================================================
// WORKSPACE 6: LIVE ACTIVITY FEED
// =========================================================================
@Composable
fun PrismLiveActivityWorkspace(
    snapshot: PrismMarketSnapshot,
    pulseAlpha: Float,
    palette: PrismTerminalPalette,
    onOpenEventTarget: (PrismActivityEvent) -> Unit
) {
    var selectedChain by remember { mutableStateOf("All") }
    var selectedType by remember { mutableStateOf(ActivityEventType.ALL) }

    val allEvents = remember(snapshot) { NexoraPrismTerminalEngine.buildLiveActivityFeed(snapshot) }
    val filtered = remember(allEvents, selectedChain, selectedType) {
        allEvents.filter { ev ->
            (selectedChain == "All" || ev.chain.equals(selectedChain, ignoreCase = true)) &&
                (selectedType == ActivityEventType.ALL || ev.type == selectedType)
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.testTag("prism_live_activity_workspace")) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(7.dp)) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .alpha(pulseAlpha)
                    .clip(CircleShape)
                    .background(palette.success)
            )
            Text("Real-Time Multi-Chain Market & Threat Stream", fontSize = 12.5.sp, fontWeight = FontWeight.Bold, color = palette.textPrimary)
        }

        Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf("All", "Ethereum", "Solana", "BNB Chain", "Arbitrum", "Base").forEach { chain ->
                FilterChip(
                    selected = selectedChain == chain,
                    onClick = { selectedChain = chain },
                    label = { Text(chain, fontSize = 10.5.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = palette.accentPrimary,
                        selectedLabelColor = Color.White,
                        containerColor = palette.surface,
                        labelColor = palette.textSecondary
                    )
                )
            }
        }

        Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            ActivityEventType.entries.forEach { t ->
                FilterChip(
                    selected = selectedType == t,
                    onClick = { selectedType = t },
                    label = { Text(t.label, fontSize = 10.5.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = palette.accentCyan,
                        selectedLabelColor = if (palette.isLight) Color.White else NexarvisBg,
                        containerColor = palette.surface,
                        labelColor = palette.textSecondary
                    )
                )
            }
        }

        filtered.forEach { ev ->
            val badgeColor = when (ev.type) {
                ActivityEventType.SENTINEL_FLAG -> palette.error
                ActivityEventType.WHALE -> palette.accentViolet
                ActivityEventType.TURNOVER -> palette.warning
                else -> palette.success
            }
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = palette.surface,
                border = BorderStroke(1.dp, badgeColor.copy(alpha = 0.35f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenEventTarget(ev) }
            ) {
                Column(modifier = Modifier.padding(13.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Rounded.Bolt, contentDescription = null, tint = badgeColor, modifier = Modifier.size(14.dp))
                            Text("${ev.chain} • ${ev.type.label}", fontSize = 10.5.sp, fontWeight = FontWeight.Bold, color = badgeColor)
                        }
                        Surface(shape = RoundedCornerShape(6.dp), color = badgeColor.copy(alpha = 0.14f)) {
                            Text(
                                ev.metricBadge,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = badgeColor,
                                fontFamily = JetBrainsMonoFontFamily,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                    Text(ev.title, fontSize = 12.5.sp, fontWeight = FontWeight.Bold, color = palette.textPrimary)
                    Text(ev.detail, fontSize = 11.5.sp, color = palette.textSecondary, lineHeight = 16.sp)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Source: ${ev.source}", fontSize = 9.5.sp, color = palette.textMuted, fontFamily = JetBrainsMonoFontFamily)
                        Text(ev.timeAgo, fontSize = 9.5.sp, color = palette.accentCyan, fontFamily = JetBrainsMonoFontFamily)
                    }
                }
            }
        }
    }
}

// =========================================================================
// WORKSPACE 7: INVESTIGATIONS, SAVED ROOMS & REPORTS
// =========================================================================
@Composable
fun PrismInvestigationsRoomsReportsWorkspace(
    persisted: PrismPersistedState,
    snapshot: PrismMarketSnapshot,
    palette: PrismTerminalPalette,
    onSwitchRoom: (String) -> Unit,
    onCreateRoom: (String, String) -> Unit,
    onAddCaseNote: (title: String, target: String, note: String) -> Unit,
    onDeleteCase: (String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val activeRoom = persisted.savedRooms.firstOrNull { it.id == persisted.activeRoomId }
        ?: persisted.savedRooms.firstOrNull()
        ?: PrismSavedRoom("room_default", "Core Market Desk", "Primary research workspace")

    var newRoomName by remember { mutableStateOf("") }
    var newCaseTitle by remember { mutableStateOf("") }
    var newCaseTarget by remember { mutableStateOf("") }
    var newCaseNote by remember { mutableStateOf("") }
    var generatedReport by remember { mutableStateOf<String?>(null) }
    var exportingPdf by remember { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.testTag("prism_investigations_workspace")) {
        // Saved Rooms Switcher
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = palette.surface,
            border = BorderStroke(1.dp, palette.border)
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.FolderSpecial, contentDescription = null, tint = palette.accentViolet, modifier = Modifier.size(17.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Saved Research Rooms (${persisted.savedRooms.size})", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = palette.textPrimary)
                }
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    persisted.savedRooms.forEach { room ->
                        FilterChip(
                            selected = room.id == activeRoom.id,
                            onClick = { onSwitchRoom(room.id) },
                            label = { Text(room.name, fontSize = 11.sp, fontWeight = FontWeight.SemiBold) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = palette.accentViolet,
                                selectedLabelColor = Color.White,
                                containerColor = palette.surfaceElevated,
                                labelColor = palette.textSecondary
                            )
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = newRoomName,
                        onValueChange = { newRoomName = it },
                        placeholder = { Text("New room (e.g. L2 Rotation Q4)", fontSize = 11.5.sp) },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp),
                        colors = prismThemedFieldColors(palette)
                    )
                    Button(
                        onClick = {
                            if (newRoomName.isNotBlank()) {
                                onCreateRoom(newRoomName.trim(), "Custom Prism workspace")
                                newRoomName = ""
                            }
                        },
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = palette.accentViolet)
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = "Create room", tint = Color.White, modifier = Modifier.size(16.dp))
                    }
                }
            }
        }

        // Quick Add Investigation Case
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = palette.surface,
            border = BorderStroke(1.dp, palette.border)
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Pin New Investigation Evidence", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = palette.textPrimary)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = newCaseTitle,
                        onValueChange = { newCaseTitle = it },
                        placeholder = { Text("Case title", fontSize = 11.5.sp) },
                        singleLine = true,
                        modifier = Modifier.weight(1.2f),
                        shape = RoundedCornerShape(10.dp),
                        colors = prismThemedFieldColors(palette)
                    )
                    OutlinedTextField(
                        value = newCaseTarget,
                        onValueChange = { newCaseTarget = it },
                        placeholder = { Text("BTC / 0x...", fontSize = 11.5.sp) },
                        singleLine = true,
                        modifier = Modifier.weight(0.8f),
                        shape = RoundedCornerShape(10.dp),
                        colors = prismThemedFieldColors(palette)
                    )
                }
                OutlinedTextField(
                    value = newCaseNote,
                    onValueChange = { newCaseNote = it },
                    placeholder = { Text("Thesis, risk signal, or analyst note...", fontSize = 11.5.sp) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    colors = prismThemedFieldColors(palette)
                )
                Button(
                    onClick = {
                        if (newCaseTitle.isNotBlank()) {
                            onAddCaseNote(
                                newCaseTitle.trim(),
                                newCaseTarget.trim().ifBlank { "GENERAL" },
                                newCaseNote.trim().ifBlank { "Pinned inside ${activeRoom.name}" }
                            )
                            newCaseTitle = ""
                            newCaseTarget = ""
                            newCaseNote = ""
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(11.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = palette.accentPrimary)
                ) {
                    Text("Pin Evidence to Room", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
            }
        }

        // Saved Cases List
        Text("Pinned Cases (${persisted.savedCases.size})", fontSize = 12.5.sp, fontWeight = FontWeight.Bold, color = palette.textPrimary)
        if (persisted.savedCases.isEmpty()) {
            Surface(shape = RoundedCornerShape(14.dp), color = palette.surface, border = BorderStroke(1.dp, palette.border), modifier = Modifier.fillMaxWidth()) {
                Text(
                    "No investigation cases pinned yet. Bookmark tokens from Markets, scan contracts in Sentinel, or add one above.",
                    fontSize = 11.5.sp,
                    color = palette.textSecondary,
                    modifier = Modifier.padding(13.dp)
                )
            }
        } else {
            persisted.savedCases.forEach { c ->
                Surface(shape = RoundedCornerShape(13.dp), color = palette.surface, border = BorderStroke(1.dp, palette.border), modifier = Modifier.fillMaxWidth()) {
                    Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${c.title} [${c.symbolOrTarget}]", fontSize = 12.5.sp, fontWeight = FontWeight.Bold, color = palette.textPrimary)
                            Text(c.note, fontSize = 11.sp, color = palette.textSecondary)
                        }
                        Text("${c.prismScore}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = palette.accentCyan, fontFamily = JetBrainsMonoFontFamily)
                        IconButton(onClick = { onDeleteCase(c.id) }) {
                            Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete case", tint = palette.error, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }

        // One-Click Executive Report Builder + White-Paper PDF Export
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = palette.surface,
            border = BorderStroke(1.dp, palette.accentCyan.copy(alpha = 0.45f))
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Description, contentDescription = null, tint = palette.accentCyan, modifier = Modifier.size(17.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Executive Case Report & PDF Export", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = palette.textPrimary)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    Button(
                        onClick = {
                            generatedReport = NexoraPrismTerminalEngine.generateExecutiveCaseReport(
                                room = activeRoom,
                                cases = persisted.savedCases,
                                snapshot = snapshot
                            )
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("prism_generate_report_button"),
                        shape = RoundedCornerShape(11.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = palette.accentPrimary)
                    ) {
                        Text("Generate Case Report", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                    OutlinedButton(
                        enabled = !exportingPdf,
                        onClick = {
                            exportingPdf = true
                            scope.launch {
                                val res = NexoraPrismTerminalEngine.exportCaseReportPdfLocally(
                                    context = context,
                                    room = activeRoom,
                                    cases = persisted.savedCases,
                                    snapshot = snapshot
                                )
                                exportingPdf = false
                                res.onSuccess { exp ->
                                    Toast.makeText(context, "Saved PDF: ${exp.fileName}", Toast.LENGTH_LONG).show()
                                }.onFailure { err ->
                                    Toast.makeText(context, "PDF error: ${err.message}", Toast.LENGTH_SHORT).show()
                                }
                            }
                        },
                        modifier = Modifier.weight(0.85f),
                        shape = RoundedCornerShape(11.dp),
                        border = BorderStroke(1.dp, palette.accentCyan)
                    ) {
                        Icon(Icons.Rounded.PictureAsPdf, contentDescription = null, tint = palette.accentCyan, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(if (exportingPdf) "Saving..." else "Export PDF", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = palette.accentCyan)
                    }
                }

                generatedReport?.let { reportText ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = palette.surfaceElevated,
                        border = BorderStroke(1.dp, palette.border),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(11.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text("EXECUTIVE BRIEF PREVIEW", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = palette.accentCyan)
                                IconButton(
                                    onClick = {
                                        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                        cm.setPrimaryClip(ClipData.newPlainText("Nexora Prism Report", reportText))
                                        Toast.makeText(context, "Report copied", Toast.LENGTH_SHORT).show()
                                    },
                                    modifier = Modifier.size(30.dp)
                                ) {
                                    Icon(Icons.Rounded.ContentCopy, contentDescription = "Copy report", tint = palette.accentCyan, modifier = Modifier.size(15.dp))
                                }
                            }
                            Text(
                                text = reportText,
                                fontSize = 10.5.sp,
                                color = palette.textPrimary,
                                fontFamily = JetBrainsMonoFontFamily,
                                lineHeight = 15.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

// =========================================================================
// WORKSPACE 8: WATCHLIST, PORTFOLIO & ALERTS
// =========================================================================
@Composable
fun PrismWatchlistPortfolioAlertsWorkspace(
    persisted: PrismPersistedState,
    snapshot: PrismMarketSnapshot,
    palette: PrismTerminalPalette,
    onToggleWatchlist: (String) -> Unit,
    onAddHolding: (symbol: String, qty: Double, avgBuyUsd: Double) -> Unit,
    onDeleteHolding: (String) -> Unit,
    onAddAlert: (symbol: String, targetPriceUsd: Double, direction: String, note: String) -> Unit,
    onToggleAlert: (String) -> Unit,
    onDeleteAlert: (String) -> Unit,
    onSelectToken: (PrismTokenAsset) -> Unit
) {
    val summary = remember(persisted.portfolioHoldings, snapshot.assets, snapshot.fxRatesPerUsd) {
        NexoraPrismTerminalEngine.computePortfolioSummary(
            holdings = persisted.portfolioHoldings,
            assets = snapshot.assets,
            fxRatesPerUsd = snapshot.fxRatesPerUsd
        )
    }

    var holdSymbol by remember { mutableStateOf("BTC") }
    var holdQty by remember { mutableStateOf("0.1") }
    var holdAvg by remember { mutableStateOf("90000") }

    var alertSymbol by remember { mutableStateOf("ETH") }
    var alertTarget by remember { mutableStateOf("3600") }
    var alertType by remember { mutableStateOf("ABOVE") }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.testTag("prism_portfolio_watch_workspace")) {
        // 1. Portfolio Summary Card (USD + INR + 24h P&L)
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = palette.surface,
            border = BorderStroke(1.dp, palette.accentCyan.copy(alpha = 0.45f))
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.PieChart, contentDescription = null, tint = palette.accentCyan, modifier = Modifier.size(17.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Read-Only Portfolio Tracker", fontSize = 13.5.sp, fontWeight = FontWeight.Bold, color = palette.textPrimary)
                    }
                    Text("0 Keys Stored", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = palette.success)
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column {
                        Text("Total Value (USD / INR)", fontSize = 10.sp, color = palette.textMuted)
                        Text(
                            NexoraPrismDeskEngine.formatPriceUsd(summary.totalValueUsd),
                            fontSize = 22.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = palette.textPrimary,
                            fontFamily = JetBrainsMonoFontFamily
                        )
                        Text(
                            NexoraPrismTerminalEngine.formatInrCompact(summary.totalValueInr),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = palette.accentCyan,
                            fontFamily = JetBrainsMonoFontFamily
                        )
                    }
                    val up24 = summary.pnl24hUsd >= 0.0
                    val pnlColor = if (up24) palette.success else palette.error
                    Column(horizontalAlignment = Alignment.End) {
                        Text("24h P&L", fontSize = 10.sp, color = palette.textMuted)
                        Text(
                            "${if (up24) "+" else "-"}${NexoraPrismDeskEngine.formatPriceUsd(kotlin.math.abs(summary.pnl24hUsd))}",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = pnlColor,
                            fontFamily = JetBrainsMonoFontFamily
                        )
                        Text(
                            "${if (up24) "+" else ""}${String.format(Locale.US, "%.2f%%", summary.pnl24hPct)}",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = pnlColor,
                            fontFamily = JetBrainsMonoFontFamily
                        )
                    }
                }

                // Allocation Breakdown
                summary.rows.forEach { row ->
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                "${row.symbol} • ${String.format(Locale.US, "%.3f", row.quantity)} (${row.allocationPct}%)",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = palette.textPrimary,
                                fontFamily = JetBrainsMonoFontFamily
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    NexoraPrismDeskEngine.formatPriceUsd(row.currentValueUsd),
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = palette.accentCyan,
                                    fontFamily = JetBrainsMonoFontFamily
                                )
                                IconButton(onClick = { onDeleteHolding(row.holdingId) }, modifier = Modifier.size(28.dp)) {
                                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "Remove holding", tint = palette.error, modifier = Modifier.size(15.dp))
                                }
                            }
                        }
                        LinearProgressIndicator(
                            progress = { (row.allocationPct / 100f).coerceIn(0f, 1f) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(5.dp)
                                .clip(RoundedCornerShape(99.dp)),
                            color = palette.accentPrimary,
                            trackColor = palette.surfaceElevated
                        )
                    }
                }

                // Quick Add Holding
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(
                        value = holdSymbol,
                        onValueChange = { holdSymbol = it.uppercase(Locale.US) },
                        label = { Text("Asset", fontSize = 10.sp) },
                        singleLine = true,
                        modifier = Modifier.weight(0.8f),
                        shape = RoundedCornerShape(10.dp),
                        colors = prismThemedFieldColors(palette)
                    )
                    OutlinedTextField(
                        value = holdQty,
                        onValueChange = { holdQty = it },
                        label = { Text("Qty", fontSize = 10.sp) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(0.8f),
                        shape = RoundedCornerShape(10.dp),
                        colors = prismThemedFieldColors(palette)
                    )
                    OutlinedTextField(
                        value = holdAvg,
                        onValueChange = { holdAvg = it },
                        label = { Text("Avg $", fontSize = 10.sp) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp),
                        colors = prismThemedFieldColors(palette)
                    )
                }
                Button(
                    onClick = {
                        val q = holdQty.toDoubleOrNull()
                        val a = holdAvg.toDoubleOrNull()
                        if (holdSymbol.isNotBlank() && q != null && q > 0.0 && a != null && a >= 0.0) {
                            onAddHolding(holdSymbol.trim(), q, a)
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = palette.accentPrimary)
                ) {
                    Text("Add Manual Holding", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
            }
        }

        // 2. Starred Watchlist
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = palette.surface,
            border = BorderStroke(1.dp, palette.border)
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Starred Watchlist (${persisted.watchlistSymbols.size})", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = palette.textPrimary)
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    snapshot.assets.take(10).forEach { asset ->
                        val starred = persisted.watchlistSymbols.any { it.equals(asset.symbol, ignoreCase = true) }
                        FilterChip(
                            selected = starred,
                            onClick = { onToggleWatchlist(asset.symbol) },
                            leadingIcon = {
                                Icon(
                                    if (starred) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                                    contentDescription = null,
                                    modifier = Modifier.size(14.dp)
                                )
                            },
                            label = { Text(asset.symbol, fontSize = 11.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = palette.warning.copy(alpha = 0.22f),
                                selectedLabelColor = palette.warning,
                                selectedLeadingIconColor = palette.warning,
                                containerColor = palette.surfaceElevated,
                                labelColor = palette.textSecondary
                            )
                        )
                    }
                }
                val watchedAssets = snapshot.assets.filter { a ->
                    persisted.watchlistSymbols.any { it.equals(a.symbol, ignoreCase = true) }
                }
                watchedAssets.forEach { asset ->
                    val isUp = asset.change24hPct >= 0.0
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(palette.surfaceElevated)
                            .clickable { onSelectToken(asset) }
                            .padding(10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("${asset.symbol} • ${asset.name}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = palette.textPrimary)
                        Text(
                            "${NexoraPrismDeskEngine.formatPriceUsd(asset.priceUsd)} (${if (isUp) "+" else ""}${String.format(Locale.US, "%.2f%%", asset.change24hPct)})",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isUp) palette.success else palette.error,
                            fontFamily = JetBrainsMonoFontFamily
                        )
                    }
                }
            }
        }

        // 3. Custom Alerts Builder
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = palette.surface,
            border = BorderStroke(1.dp, palette.border)
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.NotificationsActive, contentDescription = null, tint = palette.success, modifier = Modifier.size(17.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Custom Market & Risk Alerts (${persisted.priceAlerts.size})", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = palette.textPrimary)
                }
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("ABOVE", "BELOW", "TURNOVER_SPIKE", "RISK_WATCH").forEach { dir ->
                        FilterChip(
                            selected = alertType == dir,
                            onClick = { alertType = dir },
                            label = { Text(dir.replace('_', ' '), fontSize = 10.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = palette.success,
                                selectedLabelColor = Color.White,
                                containerColor = palette.surfaceElevated,
                                labelColor = palette.textSecondary
                            )
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = alertSymbol,
                        onValueChange = { alertSymbol = it.uppercase(Locale.US) },
                        label = { Text("Token", fontSize = 10.sp) },
                        singleLine = true,
                        modifier = Modifier.weight(0.8f),
                        shape = RoundedCornerShape(10.dp),
                        colors = prismThemedFieldColors(palette)
                    )
                    OutlinedTextField(
                        value = alertTarget,
                        onValueChange = { alertTarget = it },
                        label = { Text(if (alertType == "TURNOVER_SPIKE") "Min %" else "Target $", fontSize = 10.sp) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1.2f),
                        shape = RoundedCornerShape(10.dp),
                        colors = prismThemedFieldColors(palette)
                    )
                }
                Button(
                    onClick = {
                        val tVal = alertTarget.toDoubleOrNull() ?: 0.0
                        if (alertSymbol.isNotBlank()) {
                            onAddAlert(alertSymbol.trim(), tVal, alertType, "$alertSymbol $alertType $tVal")
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = palette.success)
                ) {
                    Text("Create Alert Rule", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }

                persisted.priceAlerts.forEach { al ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(palette.surfaceElevated)
                            .padding(horizontal = 10.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${al.symbol} • ${al.direction}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = palette.textPrimary)
                            Text(
                                if (al.targetPriceUsd > 0.0) "Target: ${NexoraPrismDeskEngine.formatPriceUsd(al.targetPriceUsd)}" else al.note.ifBlank { "Sentinel risk monitor" },
                                fontSize = 10.5.sp,
                                color = palette.textSecondary,
                                fontFamily = JetBrainsMonoFontFamily
                            )
                        }
                        Switch(
                            checked = al.enabled,
                            onCheckedChange = { onToggleAlert(al.id) },
                            colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = palette.success)
                        )
                        IconButton(onClick = { onDeleteAlert(al.id) }) {
                            Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete alert", tint = palette.error, modifier = Modifier.size(17.dp))
                        }
                    }
                }
            }
        }
    }
}

// =========================================================================
// WORKSPACE 9: DATA COVERAGE & API INSPECTOR
// =========================================================================
@Composable
fun PrismDataCoverageApiWorkspace(
    snapshot: PrismMarketSnapshot,
    fetchedAtMs: Long,
    nowMs: Long,
    palette: PrismTerminalPalette,
    onRefreshNow: () -> Unit
) {
    val context = LocalContext.current
    var expandedFeedIdx by remember { mutableIntStateOf(0) }
    val prov = PrismProvenanceInfo(
        provider = if (snapshot.isLive) "CoinGecko + Frankfurter" else "Cached Baseline",
        fetchedAtMs = fetchedAtMs,
        invalidationSignal = "Any >1.5% spot move, API rate-limit change, or >90s reading age invalidates cached prices."
    )

    Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.testTag("prism_data_api_workspace")) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = palette.surface,
            border = BorderStroke(1.dp, palette.border)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Data Coverage & Feed Telemetry", fontSize = 13.5.sp, fontWeight = FontWeight.Bold, color = palette.textPrimary)
                    Text(
                        "Last sync: ${prov.readingAgeLabel(nowMs)} • ${snapshot.totalAssets} assets • ${snapshot.fxRatesPerUsd.size} FX pairs",
                        fontSize = 11.sp,
                        color = palette.textSecondary,
                        fontFamily = JetBrainsMonoFontFamily
                    )
                }
                IconButton(onClick = onRefreshNow) {
                    Icon(Icons.Rounded.Refresh, contentDescription = "Sync now", tint = palette.accentCyan)
                }
            }
        }

        NexoraPrismTerminalEngine.DATA_FEEDS.forEachIndexed { idx, feed ->
            val expanded = expandedFeedIdx == idx
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = palette.surface,
                border = BorderStroke(1.dp, if (expanded) palette.accentCyan.copy(alpha = 0.5f) else palette.border),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { expandedFeedIdx = if (expanded) -1 else idx }
            ) {
                Column(modifier = Modifier.padding(13.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Rounded.Api, contentDescription = null, tint = palette.accentCyan, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(feed.name, fontSize = 12.5.sp, fontWeight = FontWeight.Bold, color = palette.textPrimary)
                        }
                        Surface(shape = RoundedCornerShape(7.dp), color = palette.success.copy(alpha = 0.14f)) {
                            Row(modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = palette.success, modifier = Modifier.size(11.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(feed.statusLabel, fontSize = 9.5.sp, fontWeight = FontWeight.Bold, color = palette.success)
                            }
                        }
                    }
                    Text(feed.category, fontSize = 11.sp, color = palette.textSecondary)
                    Text(feed.endpointHint, fontSize = 10.sp, color = palette.accentCyan, fontFamily = JetBrainsMonoFontFamily)
                    Text(feed.authModel, fontSize = 10.sp, color = palette.textMuted)

                    if (expanded) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = palette.surfaceElevated,
                            border = BorderStroke(1.dp, palette.border),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Text("SAMPLE JSON PAYLOAD", fontSize = 9.5.sp, fontWeight = FontWeight.Bold, color = palette.accentViolet)
                                    IconButton(
                                        onClick = {
                                            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                            cm.setPrimaryClip(ClipData.newPlainText(feed.name, feed.sampleJson))
                                            Toast.makeText(context, "JSON payload copied", Toast.LENGTH_SHORT).show()
                                        },
                                        modifier = Modifier.size(28.dp)
                                    ) {
                                        Icon(Icons.Rounded.ContentCopy, contentDescription = "Copy JSON", tint = palette.accentCyan, modifier = Modifier.size(14.dp))
                                    }
                                }
                                Text(
                                    text = feed.sampleJson,
                                    fontSize = 10.sp,
                                    color = palette.textPrimary,
                                    fontFamily = JetBrainsMonoFontFamily,
                                    lineHeight = 14.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
