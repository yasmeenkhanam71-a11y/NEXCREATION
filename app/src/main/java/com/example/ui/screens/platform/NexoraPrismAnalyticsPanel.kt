package com.example.ui.screens.platform

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Api
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.SpaceGroteskFontFamily
import com.example.ui.theme.SwissAmber
import com.example.ui.theme.SwissAmberWash
import com.example.ui.theme.SwissBlueWash
import com.example.ui.theme.SwissBorder
import com.example.ui.theme.SwissCoral
import com.example.ui.theme.SwissCoralWash
import com.example.ui.theme.SwissEmerald
import com.example.ui.theme.SwissEmeraldWash
import com.example.ui.theme.SwissPrimaryBlue
import com.example.ui.theme.SwissSurfaceSubtle
import com.example.ui.theme.SwissTextPrimary
import com.example.ui.theme.SwissTextSecondary
import com.example.ui.theme.SwissViolet
import com.example.ui.viewmodel.PrismMarketAsset
import java.util.Locale
import kotlin.math.abs

data class PrismMarketSnapshotMetrics(
    val totalMarketCapUsd: Double,
    val totalVolume24hUsd: Double,
    val btcDominancePct: Double,
    val ethDominancePct: Double,
    val avgChange24hPct: Double,
    val gainersCount: Int,
    val losersCount: Int,
    val sentimentLabel: String,
    val volatilityIndex: Double
)

fun computePrismMarketMetrics(assets: List<PrismMarketAsset>): PrismMarketSnapshotMetrics {
    if (assets.isEmpty()) {
        return PrismMarketSnapshotMetrics(0.0, 0.0, 0.0, 0.0, 0.0, 0, 0, "Unavailable", 0.0)
    }
    val totalMcap = assets.sumOf { it.marketCapUsd }.coerceAtLeast(1.0)
    val totalVol = assets.sumOf { it.volume24hUsd }
    val btcMcap = assets.firstOrNull { it.symbol.equals("BTC", ignoreCase = true) }?.marketCapUsd ?: 0.0
    val ethMcap = assets.firstOrNull { it.symbol.equals("ETH", ignoreCase = true) }?.marketCapUsd ?: 0.0
    val avgChange = assets.map { it.change24hPct }.average()
    val gainers = assets.count { it.change24hPct >= 0.0 }
    val losers = assets.size - gainers
    val avgAbsMove = assets.map { abs(it.change24hPct) }.average()
    val sentiment = when {
        avgChange >= 1.5 && gainers > losers -> "Constructive Breadth"
        avgChange <= -1.5 && losers > gainers -> "Cautious / Risk-Off"
        else -> "Balanced / Neutral"
    }
    return PrismMarketSnapshotMetrics(
        totalMarketCapUsd = totalMcap,
        totalVolume24hUsd = totalVol,
        btcDominancePct = (btcMcap / totalMcap) * 100.0,
        ethDominancePct = (ethMcap / totalMcap) * 100.0,
        avgChange24hPct = avgChange,
        gainersCount = gainers,
        losersCount = losers,
        sentimentLabel = sentiment,
        volatilityIndex = avgAbsMove
    )
}

fun buildPrismCsvReport(assets: List<PrismMarketAsset>, feedStatus: String, lastSynced: String): String {
    val sb = StringBuilder()
    sb.appendLine("# NEXORA Prism Market Research Export (Read-Only Educational Data)")
    sb.appendLine("# Source: $feedStatus | Timestamp: $lastSynced")
    sb.appendLine("Symbol,Name,Price_USD,Change_24h_Pct,Volume_24h_USD,Market_Cap_USD,Vol_to_Mcap_Pct")
    assets.forEach { a ->
        val turnover = if (a.marketCapUsd > 0.0) (a.volume24hUsd / a.marketCapUsd) * 100.0 else 0.0
        sb.appendLine(
            String.format(
                Locale.US,
                "%s,\"%s\",%.4f,%.2f,%.0f,%.0f,%.2f",
                a.symbol,
                a.name.replace("\"", "\"\""),
                a.priceUsd,
                a.change24hPct,
                a.volume24hUsd,
                a.marketCapUsd,
                turnover
            )
        )
    }
    return sb.toString()
}

fun buildPrismPdfLines(
    assets: List<PrismMarketAsset>,
    watchlist: Set<String>,
    feedStatus: String,
    lastSynced: String
): List<String> {
    val metrics = computePrismMarketMetrics(assets)
    val lines = mutableListOf(
        "Feed Status: $feedStatus",
        "Last Synced: $lastSynced",
        "Tracked Basket Market Cap: $${formatCompactResearchUsd(metrics.totalMarketCapUsd)}",
        "24h Combined Volume: $${formatCompactResearchUsd(metrics.totalVolume24hUsd)}",
        String.format(Locale.US, "BTC Dominance (Basket): %.1f%% | ETH Dominance: %.1f%%", metrics.btcDominancePct, metrics.ethDominancePct),
        String.format(Locale.US, "24h Breadth: %d Advancing / %d Declining (%s)", metrics.gainersCount, metrics.losersCount, metrics.sentimentLabel),
        String.format(Locale.US, "Realized 24h Volatility Index: %.2f%% avg absolute swing", metrics.volatilityIndex),
        "Active Research Watchlist: ${watchlist.sorted().joinToString(", ").ifBlank { "None" }}",
        "",
        "ASSET SNAPSHOT TABLE:"
    )
    assets.forEach { a ->
        val star = if (a.symbol in watchlist) "[WATCHLIST] " else ""
        lines += String.format(
            Locale.US,
            "%s%s (%s): $%,.2f | 24h %+.2f%% | MCap $%s | Vol $%s",
            star,
            a.symbol,
            a.name,
            a.priceUsd,
            a.change24hPct,
            formatCompactResearchUsd(a.marketCapUsd),
            formatCompactResearchUsd(a.volume24hUsd)
        )
    }
    lines += ""
    lines += "DISCLOSURE: NEXORA Prism provides read-only market observation and educational research data. Not financial or trading advice."
    return lines
}

@Composable
fun PrismAnalyticsAndReportsSection(
    assets: List<PrismMarketAsset>,
    watchlist: Set<String>,
    feedStatus: String,
    lastSyncedLabel: String,
    onExportPdf: () -> Unit,
    onExportCsv: () -> Unit,
    onRefreshFeed: () -> Unit
) {
    val metrics = remember(assets) { computePrismMarketMetrics(assets) }
    val dominanceColors = listOf(SwissPrimaryBlue, SwissViolet, SwissEmerald, SwissAmber)

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Overview KPI Card
        NexoraSwissCard {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "MARKET OVERVIEW & TELEMETRY",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = SwissPrimaryBlue,
                            letterSpacing = 0.8.sp
                        )
                        Text(
                            text = "Basket Analytics & Volatility",
                            fontFamily = SpaceGroteskFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp,
                            color = SwissTextPrimary
                        )
                    }
                    Surface(shape = RoundedCornerShape(999.dp), color = SwissBlueWash) {
                        Text(
                            text = lastSyncedLabel,
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = SwissPrimaryBlue,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PrismMetricTile(
                        label = "BASKET MCAP",
                        value = "$${formatCompactResearchUsd(metrics.totalMarketCapUsd)}",
                        accent = SwissPrimaryBlue,
                        modifier = Modifier.weight(1f)
                    )
                    PrismMetricTile(
                        label = "24H VOLUME",
                        value = "$${formatCompactResearchUsd(metrics.totalVolume24hUsd)}",
                        accent = SwissEmerald,
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PrismMetricTile(
                        label = "SENTIMENT",
                        value = metrics.sentimentLabel,
                        accent = if (metrics.avgChange24hPct >= 0) SwissEmerald else SwissCoral,
                        modifier = Modifier.weight(1f)
                    )
                    PrismMetricTile(
                        label = "24H VOLATILITY",
                        value = String.format(Locale.US, "%.2f%% avg", metrics.volatilityIndex),
                        accent = SwissAmber,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Market Dominance Bar Chart
        NexoraSwissCard {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Market Cap Dominance Distribution",
                    fontFamily = SpaceGroteskFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.5.sp,
                    color = SwissTextPrimary
                )
                val top3 = assets.sortedByDescending { it.marketCapUsd }.take(3)
                val otherMcap = (metrics.totalMarketCapUsd - top3.sumOf { it.marketCapUsd }).coerceAtLeast(0.0)
                val segments = top3.map { it.symbol to it.marketCapUsd } + listOf("OTHERS" to otherMcap)

                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(20.dp)
                        .clip(RoundedCornerShape(10.dp))
                ) {
                    var startX = 0f
                    segments.forEachIndexed { idx, (_, cap) ->
                        val frac = (cap / metrics.totalMarketCapUsd.coerceAtLeast(1.0)).toFloat().coerceIn(0f, 1f)
                        val w = size.width * frac
                        if (w > 1f) {
                            drawRect(
                                color = dominanceColors[idx % dominanceColors.size],
                                topLeft = Offset(startX, 0f),
                                size = Size(w, size.height)
                            )
                            startX += w
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    segments.forEachIndexed { idx, (sym, cap) ->
                        val pct = (cap / metrics.totalMarketCapUsd.coerceAtLeast(1.0)) * 100.0
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(dominanceColors[idx % dominanceColors.size])
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = String.format(Locale.US, "%s %.0f%%", sym, pct),
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 10.sp,
                                color = SwissTextSecondary
                            )
                        }
                    }
                }
            }
        }

        // 24h Relative Performance & Turnover Comparison Canvas
        NexoraSwissCard {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "24h Relative Momentum & Liquidity Turnover",
                    fontFamily = SpaceGroteskFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.5.sp,
                    color = SwissTextPrimary
                )
                val maxAbs = assets.maxOfOrNull { abs(it.change24hPct) }?.coerceAtLeast(1.0) ?: 1.0
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(120.dp)
                ) {
                    val midY = size.height / 2f
                    drawLine(
                        color = SwissBorder,
                        start = Offset(0f, midY),
                        end = Offset(size.width, midY),
                        strokeWidth = 2f
                    )
                    val count = assets.size.coerceAtLeast(1)
                    val slotW = size.width / count
                    val barW = (slotW * 0.56f).coerceAtLeast(10f)
                    assets.forEachIndexed { idx, asset ->
                        val norm = (asset.change24hPct / maxAbs).toFloat().coerceIn(-1f, 1f)
                        val barH = abs(norm) * (midY - 12f)
                        val left = idx * slotW + (slotW - barW) / 2f
                        val top = if (norm >= 0f) midY - barH else midY
                        drawRoundRect(
                            color = if (norm >= 0f) SwissEmerald else SwissCoral,
                            topLeft = Offset(left, top),
                            size = Size(barW, barH.coerceAtLeast(4f)),
                            cornerRadius = CornerRadius(6f, 6f)
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    assets.take(8).forEach { asset ->
                        Text(
                            text = asset.symbol,
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 9.5.sp,
                            color = SwissTextSecondary
                        )
                    }
                }
            }
        }

        // Prism Research Reports Export Card
        NexoraSwissCard {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Prism Research Reports & Data Export",
                    fontFamily = SpaceGroteskFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.5.sp,
                    color = SwissTextPrimary
                )
                Text(
                    text = "Generate timestamped market research summaries and watchlist tables locally on-device.",
                    fontFamily = InterFontFamily,
                    fontSize = 12.5.sp,
                    color = SwissTextSecondary
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = onExportPdf,
                        colors = ButtonDefaults.buttonColors(containerColor = SwissPrimaryBlue),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("prism_export_pdf_button")
                    ) {
                        Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Export PDF", fontFamily = InterFontFamily, fontWeight = FontWeight.SemiBold)
                    }
                    OutlinedButton(
                        onClick = onExportCsv,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("prism_export_csv_button")
                    ) {
                        Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Export CSV", fontFamily = InterFontFamily, fontWeight = FontWeight.SemiBold)
                    }
                }
                OutlinedButton(
                    onClick = onRefreshFeed,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Sync Live Market Snapshot", fontFamily = InterFontFamily)
                }
            }
        }

        // Read-Only Educational Risk Disclosure
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = SwissAmberWash,
            border = androidx.compose.foundation.BorderStroke(1.dp, SwissAmber.copy(alpha = 0.35f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.Top
            ) {
                Icon(Icons.Default.Info, contentDescription = null, tint = SwissAmber, modifier = Modifier.size(18.dp))
                Text(
                    text = "Educational Research Disclosure: NEXORA Prism is strictly read-only. It never executes trades, moves funds, requests private keys/seed phrases, or provides personalized investment advice. Delayed/fallback snapshots are explicitly labeled.",
                    fontFamily = InterFontFamily,
                    fontSize = 11.5.sp,
                    lineHeight = 16.5.sp,
                    color = SwissTextPrimary
                )
            }
        }
    }
}

private data class PrismApiEndpointSpec(
    val method: String,
    val name: String,
    val url: String,
    val rateLimit: String,
    val sampleJson: String
)

private val prismReadOnlyEndpoints = listOf(
    PrismApiEndpointSpec(
        method = "GET",
        name = "Market Pairs & Cap Feed",
        url = "https://api.coingecko.com/api/v3/coins/markets?vs_currency=usd",
        rateLimit = "Public · 10–30 req/min",
        sampleJson = """[{"id":"bitcoin","symbol":"btc","current_price":91450,"market_cap":1810000000000}]"""
    ),
    PrismApiEndpointSpec(
        method = "POST",
        name = "EVM Read-Only Balance (JSON-RPC)",
        url = "https://ethereum-rpc.publicnode.com (eth_getBalance)",
        rateLimit = "Public Node · Read-Only",
        sampleJson = """{"jsonrpc":"2.0","id":1,"result":"0x1bc16d674ec80000"}"""
    ),
    PrismApiEndpointSpec(
        method = "GET",
        name = "Bitcoin Public Address Stats",
        url = "https://blockstream.info/api/address/{address}",
        rateLimit = "Public Explorer · Read-Only",
        sampleJson = """{"chain_stats":{"funded_txo_sum":125000000,"spent_txo_sum":25000000,"tx_count":14}}"""
    ),
    PrismApiEndpointSpec(
        method = "POST",
        name = "Solana Mainnet Lamports Lookup",
        url = "https://api.mainnet-beta.solana.com (getBalance)",
        rateLimit = "Public RPC · Read-Only",
        sampleJson = """{"jsonrpc":"2.0","result":{"value":4250000000},"id":1}"""
    )
)

@Composable
fun PrismApiStudioSection(
    feedStatus: String,
    lastSyncedLabel: String,
    onPingLiveFeed: () -> Unit
) {
    val context = LocalContext.current

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        NexoraSwissCard {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Default.Api, contentDescription = null, tint = SwissPrimaryBlue, modifier = Modifier.size(20.dp))
                    Text(
                        text = "Prism Read-Only API Studio",
                        fontFamily = SpaceGroteskFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.5.sp,
                        color = SwissTextPrimary
                    )
                }
                Text(
                    text = "Inspect the live public market and blockchain RPC endpoints powering NEXORA Prism. All integrations are read-only and never transmit private credentials.",
                    fontFamily = InterFontFamily,
                    fontSize = 12.5.sp,
                    color = SwissTextSecondary
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(shape = RoundedCornerShape(999.dp), color = SwissEmeraldWash) {
                        Text(
                            text = "$feedStatus · $lastSyncedLabel",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = SwissEmerald,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                    OutlinedButton(
                        onClick = onPingLiveFeed,
                        modifier = Modifier.testTag("prism_api_ping_button")
                    ) {
                        Text("Ping Feed", fontFamily = InterFontFamily, fontSize = 12.sp)
                    }
                }
            }
        }

        prismReadOnlyEndpoints.forEach { ep ->
            NexoraSwissCard {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = if (ep.method == "GET") SwissEmeraldWash else SwissBlueWash
                            ) {
                                Text(
                                    text = ep.method,
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp,
                                    color = if (ep.method == "GET") SwissEmerald else SwissPrimaryBlue,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                )
                            }
                            Text(
                                text = ep.name,
                                fontFamily = SpaceGroteskFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = SwissTextPrimary
                            )
                        }
                        IconButton(
                            onClick = {
                                val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                cm.setPrimaryClip(ClipData.newPlainText("NEXORA Endpoint", "${ep.method} ${ep.url}\n${ep.sampleJson}"))
                                Toast.makeText(context, "Copied endpoint snippet", Toast.LENGTH_SHORT).show()
                            }
                        ) {
                            Icon(Icons.Default.ContentCopy, contentDescription = "Copy Endpoint", tint = SwissTextSecondary, modifier = Modifier.size(16.dp))
                        }
                    }
                    Text(
                        text = ep.url,
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 11.sp,
                        color = SwissPrimaryBlue
                    )
                    Text(
                        text = "Rate limit: ${ep.rateLimit}",
                        fontFamily = InterFontFamily,
                        fontSize = 11.sp,
                        color = SwissTextSecondary
                    )
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = SwissSurfaceSubtle,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = ep.sampleJson,
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 10.5.sp,
                            color = SwissTextPrimary,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }
            }
        }

        Surface(
            shape = RoundedCornerShape(14.dp),
            color = SwissCoralWash,
            border = androidx.compose.foundation.BorderStroke(1.dp, SwissCoral.copy(alpha = 0.3f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.Shield, contentDescription = null, tint = SwissCoral, modifier = Modifier.size(18.dp))
                Text(
                    text = "Zero-Signing Policy: Prism API Studio never requests seed phrases, private keys, or wallet signing permissions.",
                    fontFamily = InterFontFamily,
                    fontSize = 11.5.sp,
                    color = SwissTextPrimary
                )
            }
        }
    }
}

@Composable
private fun PrismMetricTile(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = SwissSurfaceSubtle,
        border = androidx.compose.foundation.BorderStroke(1.dp, SwissBorder),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = label,
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 9.5.sp,
                fontWeight = FontWeight.Bold,
                color = SwissTextSecondary
            )
            Text(
                text = value,
                fontFamily = SpaceGroteskFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 14.5.sp,
                color = accent,
                maxLines = 1
            )
        }
    }
}

private fun formatCompactResearchUsd(value: Double): String = when {
    value >= 1_000_000_000_000.0 -> String.format(Locale.US, "%.2fT", value / 1_000_000_000_000.0)
    value >= 1_000_000_000.0 -> String.format(Locale.US, "%.1fB", value / 1_000_000_000.0)
    value >= 1_000_000.0 -> String.format(Locale.US, "%.1fM", value / 1_000_000.0)
    else -> String.format(Locale.US, "%.0f", value)
}
