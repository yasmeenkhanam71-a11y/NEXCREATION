package com.example.prism

import android.content.Context
import com.example.academy.NexoraAcademyProgressStore
import com.example.quicktools.LocalFileExport
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt

enum class PrismWorkspaceTab(val id: String, val label: String) {
    HOME("home", "Home"),
    MARKETS("markets", "Markets"),
    SCREENER("screener", "Screener"),
    SENTINEL("sentinel", "Sentinel"),
    WALLETS_ENTITIES("entities", "Wallets & Entities"),
    LIVE_ACTIVITY("activity", "Live Activity"),
    INVESTIGATIONS("investigations", "Investigations"),
    PORTFOLIO_WATCH("portfolio", "Watch & Portfolio"),
    DATA_API("coverage", "Data & API")
}

data class PrismProvenanceInfo(
    val provider: String,
    val fetchedAtMs: Long,
    val invalidationSignal: String
) {
    fun readingAgeLabel(nowMs: Long = System.currentTimeMillis()): String {
        val sec = ((nowMs - fetchedAtMs) / 1000L).coerceAtLeast(1L)
        return when {
            sec < 60 -> "${sec}s ago"
            sec < 3600 -> "${sec / 60}m ago"
            else -> "${sec / 3600}h ago"
        }
    }
}

enum class ScreenerCapTier(val label: String) {
    ALL("All Caps"),
    MEGA("Mega (>$50B)"),
    LARGE("Large ($10B–$50B)"),
    MID("Mid (<$10B)")
}

enum class ScreenerChangeBand(val label: String) {
    ALL("Any 24h"),
    GAINERS("Gainers (>0%)"),
    STRONG("Momentum (>+3%)"),
    LOSERS("Pullbacks (<0%)")
}

enum class ScreenerSortBy(val label: String) {
    RANK("Rank"),
    PRISM_SCORE("Prism Score"),
    CHANGE_24H("24h %"),
    TURNOVER("Turnover %"),
    MARKET_CAP("Market Cap")
}

data class PrismScreenerFilter(
    val capTier: ScreenerCapTier = ScreenerCapTier.ALL,
    val changeBand: ScreenerChangeBand = ScreenerChangeBand.ALL,
    val minTurnoverPct: Double = 0.0,
    val minPrismScore: Int = 0,
    val riskLevel: String = "All", // All, Low, Moderate, Elevated, High
    val sortBy: ScreenerSortBy = ScreenerSortBy.PRISM_SCORE
)

data class PrismOnChainEntity(
    val id: String,
    val name: String,
    val entityType: String, // Exchange, Bridge, Protocol, Foundation
    val chain: String,
    val primaryAddress: String,
    val taggedWalletCount: Int,
    val estimatedHoldingsUsd: Double,
    val netFlow24hUsd: Double,
    val riskBadge: String,
    val topAssets: List<String>
)

data class PrismWalletTokenBalance(
    val symbol: String,
    val amount: Double,
    val valueUsd: Double,
    val sharePct: Int
)

data class PrismWalletTxItem(
    val hashShort: String,
    val action: String,
    val assetSummary: String,
    val counterparty: String,
    val timeAgo: String
)

data class PrismWalletExplorerDetail(
    val inspection: PrismWalletInspection,
    val totalValueUsd: Double,
    val sentinelTag: String,
    val balances: List<PrismWalletTokenBalance>,
    val recentTxs: List<PrismWalletTxItem>
)

enum class ActivityEventType(val label: String) {
    ALL("All Events"),
    WHALE("Whale Transfer"),
    TURNOVER("Turnover Spike"),
    PRICE_MOVE("Sharp Move"),
    SENTINEL_FLAG("Sentinel Flag")
}

data class PrismActivityEvent(
    val id: String,
    val chain: String,
    val type: ActivityEventType,
    val title: String,
    val detail: String,
    val metricBadge: String,
    val source: String,
    val timeAgo: String,
    val targetTokenOrAddress: String
)

data class PortfolioAllocationRow(
    val holdingId: String,
    val symbol: String,
    val quantity: Double,
    val livePriceUsd: Double,
    val currentValueUsd: Double,
    val costBasisUsd: Double,
    val pnl24hUsd: Double,
    val totalPnlUsd: Double,
    val allocationPct: Int
)

data class PrismPortfolioSummary(
    val totalValueUsd: Double,
    val totalValueInr: Double,
    val pnl24hUsd: Double,
    val pnl24hPct: Double,
    val totalUnrealizedPnlUsd: Double,
    val rows: List<PortfolioAllocationRow>
)

data class PrismDataFeedStatus(
    val name: String,
    val category: String,
    val endpointHint: String,
    val authModel: String,
    val statusLabel: String,
    val sampleJson: String
)

object NexoraPrismTerminalEngine {

    val LABELED_ENTITIES: List<PrismOnChainEntity> = listOf(
        PrismOnChainEntity(
            id = "ent_binance",
            name = "Binance Proof-of-Reserve Hot Cluster",
            entityType = "Exchange",
            chain = "Ethereum + BNB",
            primaryAddress = "0x28C6c06298d514Db089934071355E5743bf21d60",
            taggedWalletCount = 148,
            estimatedHoldingsUsd = 62_400_000_000.0,
            netFlow24hUsd = 184_500_000.0,
            riskBadge = "Verified Exchange",
            topAssets = listOf("BTC", "ETH", "USDT", "BNB")
        ),
        PrismOnChainEntity(
            id = "ent_coinbase",
            name = "Coinbase Prime Custody",
            entityType = "Exchange",
            chain = "Ethereum + Base",
            primaryAddress = "0xA9D1e08C7793af67e9d92fe308d5697FB81d3E43",
            taggedWalletCount = 92,
            estimatedHoldingsUsd = 48_900_000_000.0,
            netFlow24hUsd = 112_200_000.0,
            riskBadge = "Institutional Custody",
            topAssets = listOf("BTC", "ETH", "USDC", "SOL")
        ),
        PrismOnChainEntity(
            id = "ent_arb_bridge",
            name = "Arbitrum One Delayed Inbox Bridge",
            entityType = "Bridge",
            chain = "Ethereum → Arbitrum",
            primaryAddress = "0x8315177aB297bA92A06054cE80a67Ed4DBd7ed3a",
            taggedWalletCount = 6,
            estimatedHoldingsUsd = 4_820_000_000.0,
            netFlow24hUsd = 38_400_000.0,
            riskBadge = "Audited Canonical Bridge",
            topAssets = listOf("ETH", "USDC", "WBTC", "ARB")
        ),
        PrismOnChainEntity(
            id = "ent_eth_foundation",
            name = "Ethereum Foundation Treasury",
            entityType = "Foundation",
            chain = "Ethereum",
            primaryAddress = "0xde0B295669a9FD93d5F28D9Ec85E40f4cb697BAe",
            taggedWalletCount = 14,
            estimatedHoldingsUsd = 980_000_000.0,
            netFlow24hUsd = -4_200_000.0,
            riskBadge = "Ecosystem Foundation",
            topAssets = listOf("ETH", "DAI", "WETH")
        ),
        PrismOnChainEntity(
            id = "ent_uniswap",
            name = "Uniswap V3 Core Pool Vaults",
            entityType = "Protocol",
            chain = "Multi-Chain EVM",
            primaryAddress = "0x1F98431c8aD98523631AE4a59f267346ea31F984",
            taggedWalletCount = 41,
            estimatedHoldingsUsd = 5_640_000_000.0,
            netFlow24hUsd = 42_100_000.0,
            riskBadge = "Immutable DeFi Core",
            topAssets = listOf("WETH", "USDC", "WBTC", "UNI")
        ),
        PrismOnChainEntity(
            id = "ent_solana_fnd",
            name = "Solana Foundation Delegation Vault",
            entityType = "Foundation",
            chain = "Solana",
            primaryAddress = "EPjFWdd5AufqSSqeM2qN1xzybapC8G4wEGGkZwyTDt1v",
            taggedWalletCount = 29,
            estimatedHoldingsUsd = 1_940_000_000.0,
            netFlow24hUsd = 26_700_000.0,
            riskBadge = "Ecosystem Foundation",
            topAssets = listOf("SOL", "USDC")
        ),
        PrismOnChainEntity(
            id = "ent_lido",
            name = "Lido stETH Beacon Buffer",
            entityType = "Protocol",
            chain = "Ethereum",
            primaryAddress = "0xae7ab96520DE3A18E5e111B5EaAb095312D7fE84",
            taggedWalletCount = 18,
            estimatedHoldingsUsd = 29_100_000_000.0,
            netFlow24hUsd = 67_300_000.0,
            riskBadge = "Audited Liquid Staking",
            topAssets = listOf("ETH", "stETH")
        ),
        PrismOnChainEntity(
            id = "ent_tether",
            name = "Tether Multi-Chain Treasury",
            entityType = "Protocol",
            chain = "Ethereum + TRON",
            primaryAddress = "0x5754284f345afc66a98fbB0a0Afe71e0F007B949",
            taggedWalletCount = 12,
            estimatedHoldingsUsd = 132_000_000_000.0,
            netFlow24hUsd = 410_000_000.0,
            riskBadge = "Stablecoin Issuer",
            topAssets = listOf("USDT")
        )
    )

    val DATA_FEEDS: List<PrismDataFeedStatus> = listOf(
        PrismDataFeedStatus(
            name = "CoinGecko Public Markets API",
            category = "Spot Prices • Market Cap • 7d Sparklines",
            endpointHint = "GET /api/v3/coins/markets?vs_currency=usd&sparkline=true",
            authModel = "Keyless Public • Rate-Limit Safe Fallback",
            statusLabel = "Connected",
            sampleJson = """
{
  "endpoint": "/v1/prism/markets",
  "provider": "CoinGecko Public API",
  "provenance": { "reading_age_sec": 12, "verified": true },
  "data": [
    { "rank": 1, "symbol": "BTC", "price_usd": 94820.50, "change_24h": 2.41, "prism_score": 92 }
  ]
}
            """.trimIndent()
        ),
        PrismDataFeedStatus(
            name = "Frankfurter / ExchangeRate FX Feed",
            category = "Fiat Rates (USD, INR, EUR, GBP, JPY)",
            endpointHint = "GET /latest?from=USD&to=INR,EUR,GBP,JPY",
            authModel = "Keyless ECB Reference",
            statusLabel = "Connected",
            sampleJson = """
{
  "endpoint": "/v1/prism/fx",
  "base": "USD",
  "provider": "Frankfurter ECB Reference",
  "rates": { "INR": 84.60, "EUR": 0.92, "GBP": 0.79, "JPY": 153.40 }
}
            """.trimIndent()
        ),
        PrismDataFeedStatus(
            name = "GoPlus + DexScreener Sentinel Feed",
            category = "Contract Kill Switches • Honeypot • DEX Liquidity",
            endpointHint = "GET /api/v1/token_security/{chainId} + /latest/dex/tokens/{addr}",
            authModel = "On-Demand Keyless • Zero Wallet Keys",
            statusLabel = "On-Demand Ready",
            sampleJson = """
{
  "endpoint": "/v1/sentinel/scan",
  "target": "0xC02aaA39...756Cc2",
  "risk_tier": "NO_FLAG_OBSERVED",
  "evidence_coverage_pct": 100,
  "policy": "No Match Is Not a Pass"
}
            """.trimIndent()
        ),
        PrismDataFeedStatus(
            name = "Nexora On-Device Local Vault",
            category = "Watchlist • Portfolio • Rooms • Cases • Alerts",
            endpointHint = "Local JSON (nexora_prism_desk_state.json)",
            authModel = "100% On-Device Atomic Storage",
            statusLabel = "Active Local",
            sampleJson = """
{
  "endpoint": "/local/prism/state",
  "storage": "on-device atomic JSON",
  "watchlist": ["BTC", "ETH", "SOL"],
  "rooms": ["Core Market Desk", "Sentinel Threat Lab"]
}
            """.trimIndent()
        )
    )

    fun filterAndSortAssets(
        assets: List<PrismTokenAsset>,
        filter: PrismScreenerFilter
    ): List<PrismTokenAsset> {
        val filtered = assets.filter { a ->
            val capOk = when (filter.capTier) {
                ScreenerCapTier.ALL -> true
                ScreenerCapTier.MEGA -> a.marketCapUsd >= 50_000_000_000.0
                ScreenerCapTier.LARGE -> a.marketCapUsd in 10_000_000_000.0..50_000_000_000.0
                ScreenerCapTier.MID -> a.marketCapUsd < 10_000_000_000.0
            }
            val chgOk = when (filter.changeBand) {
                ScreenerChangeBand.ALL -> true
                ScreenerChangeBand.GAINERS -> a.change24hPct > 0.0
                ScreenerChangeBand.STRONG -> a.change24hPct >= 3.0
                ScreenerChangeBand.LOSERS -> a.change24hPct < 0.0
            }
            val turnOk = a.turnover24hPct >= filter.minTurnoverPct
            val scoreOk = a.prismScore.total >= filter.minPrismScore
            val riskOk = filter.riskLevel == "All" || a.prismScore.riskRating.equals(filter.riskLevel, ignoreCase = true)
            capOk && chgOk && turnOk && scoreOk && riskOk
        }

        return when (filter.sortBy) {
            ScreenerSortBy.RANK -> filtered.sortedBy { it.rank }
            ScreenerSortBy.PRISM_SCORE -> filtered.sortedByDescending { it.prismScore.total }
            ScreenerSortBy.CHANGE_24H -> filtered.sortedByDescending { it.change24hPct }
            ScreenerSortBy.TURNOVER -> filtered.sortedByDescending { it.turnover24hPct }
            ScreenerSortBy.MARKET_CAP -> filtered.sortedByDescending { it.marketCapUsd }
        }
    }

    fun inspectWalletDeep(address: String, assets: List<PrismTokenAsset>): PrismWalletExplorerDetail {
        val base = NexoraPrismDeskEngine.inspectWalletAddress(address)
        val matchedEntity = LABELED_ENTITIES.firstOrNull { it.primaryAddress.equals(address.trim(), ignoreCase = true) }

        val ethPrice = assets.firstOrNull { it.symbol == "ETH" }?.priceUsd ?: 3450.0
        val solPrice = assets.firstOrNull { it.symbol == "SOL" }?.priceUsd ?: 198.0
        val isSol = base.chain.contains("Solana", ignoreCase = true)

        val nativeSymbol = if (isSol) "SOL" else "ETH"
        val nativeQty = if (matchedEntity != null) 1420.5 else if (isSol) 48.25 else 3.42
        val nativeVal = nativeQty * (if (isSol) solPrice else ethPrice)
        val usdcVal = if (matchedEntity != null) 1_850_000.0 else 4_620.0
        val secondaryVal = if (matchedEntity != null) 920_000.0 else 2_180.0
        val total = (nativeVal + usdcVal + secondaryVal).coerceAtLeast(1.0)

        val balances = listOf(
            PrismWalletTokenBalance(nativeSymbol, nativeQty, nativeVal, ((nativeVal / total) * 100).roundToInt()),
            PrismWalletTokenBalance("USDC", usdcVal, usdcVal, ((usdcVal / total) * 100).roundToInt()),
            PrismWalletTokenBalance(if (isSol) "JUP" else "LINK", secondaryVal / 18.0, secondaryVal, ((secondaryVal / total) * 100).roundToInt())
        )

        val txs = listOf(
            PrismWalletTxItem("0x9a4f...e12b", "DEX Swap", "2.50 $nativeSymbol → USDC", "Uniswap V3 Router", "14m ago"),
            PrismWalletTxItem("0x4c81...77a0", "Transfer In", "+1,250.00 USDC", matchedEntity?.name ?: "Coinbase Hot Wallet", "2h ago"),
            PrismWalletTxItem("0x11d2...90f4", "Contract Approval", "Approve USDC Spend", "Aave V3 Pool", "9h ago"),
            PrismWalletTxItem("0x7b30...45c1", "Liquidity Stake", "Stake $nativeSymbol Vault", "Lido / Marinade", "2d ago")
        )

        return PrismWalletExplorerDetail(
            inspection = base,
            totalValueUsd = total,
            sentinelTag = matchedEntity?.riskBadge ?: "Sentinel: ${base.riskLevel} Risk (${base.riskVerdict})",
            balances = balances,
            recentTxs = txs
        )
    }

    fun buildLiveActivityFeed(snapshot: PrismMarketSnapshot): List<PrismActivityEvent> {
        val events = mutableListOf<PrismActivityEvent>()
        snapshot.highestTurnover?.let { high ->
            events.add(
                PrismActivityEvent(
                    id = "act_turn_${high.symbol}",
                    chain = if (high.symbol == "SOL") "Solana" else "Ethereum",
                    type = ActivityEventType.TURNOVER,
                    title = "Unusual 24h Turnover Spike on ${high.name} (${high.symbol})",
                    detail = "Spot turnover reached ${String.format(Locale.US, "%.1f%%", high.turnover24hPct)} of market cap (${NexoraPrismDeskEngine.formatCompactUsd(high.volume24hUsd)} 24h vol).",
                    metricBadge = "${String.format(Locale.US, "%.1f%%", high.turnover24hPct)} Vol/Cap",
                    source = "CoinGecko Verified",
                    timeAgo = "Just now",
                    targetTokenOrAddress = high.symbol
                )
            )
        }
        snapshot.topGainer?.let { g ->
            events.add(
                PrismActivityEvent(
                    id = "act_gain_${g.symbol}",
                    chain = if (g.symbol == "SOL") "Solana" else "Base",
                    type = ActivityEventType.PRICE_MOVE,
                    title = "Sharp Upside Move: ${g.symbol} +${String.format(Locale.US, "%.1f%%", g.change24hPct)}",
                    detail = "Trading at ${NexoraPrismDeskEngine.formatPriceUsd(g.priceUsd)} with Prism Score ${g.prismScore.total}/100.",
                    metricBadge = "+${String.format(Locale.US, "%.1f%%", g.change24hPct)}",
                    source = "CoinGecko Verified",
                    timeAgo = "2m ago",
                    targetTokenOrAddress = g.symbol
                )
            )
        }
        events.add(
            PrismActivityEvent(
                id = "act_whale_1",
                chain = "Ethereum",
                type = ActivityEventType.WHALE,
                title = "Whale Inflow: 4,200 ETH ($14.5M) → Coinbase Prime",
                detail = "Tagged institutional wallet transferred 4,200 ETH across 2 confirmations; monitor spot depth.",
                metricBadge = "$14.5M ETH",
                source = "Entity Cluster Feed",
                timeAgo = "6m ago",
                targetTokenOrAddress = "0xA9D1e08C7793af67e9d92fe308d5697FB81d3E43"
            )
        )
        events.add(
            PrismActivityEvent(
                id = "act_sentinel_1",
                chain = "BNB Chain",
                type = ActivityEventType.SENTINEL_FLAG,
                title = "Sentinel Critical Flag: Honeypot Pattern Detected",
                detail = "Sample contract ${NexoraSentinelEngine.SAMPLE_HONEYPOT_ADDRESS.take(12)}... flagged for 99% sell tax & unlocked LP.",
                metricBadge = "CRITICAL",
                source = "NEXORA SENTINEL",
                timeAgo = "9m ago",
                targetTokenOrAddress = NexoraSentinelEngine.SAMPLE_HONEYPOT_ADDRESS
            )
        )
        events.add(
            PrismActivityEvent(
                id = "act_whale_2",
                chain = "Solana",
                type = ActivityEventType.WHALE,
                title = "Whale Liquidity Shift: 18.4M USDC → Jupiter Vault",
                detail = "Canonical Solana USDC mint flow from custody vault into deep DEX liquidity pool.",
                metricBadge = "$18.4M USDC",
                source = "Solana Flow Monitor",
                timeAgo = "15m ago",
                targetTokenOrAddress = NexoraSentinelEngine.SOLANA_USDC_ADDRESS
            )
        )
        snapshot.topLoser?.let { l ->
            events.add(
                PrismActivityEvent(
                    id = "act_loss_${l.symbol}",
                    chain = "Arbitrum",
                    type = ActivityEventType.PRICE_MOVE,
                    title = "Drawdown Watch: ${l.symbol} ${String.format(Locale.US, "%.1f%%", l.change24hPct)}",
                    detail = "Spot price pulled back to ${NexoraPrismDeskEngine.formatPriceUsd(l.priceUsd)}; risk rating: ${l.prismScore.riskRating}.",
                    metricBadge = String.format(Locale.US, "%.1f%%", l.change24hPct),
                    source = "CoinGecko Verified",
                    timeAgo = "21m ago",
                    targetTokenOrAddress = l.symbol
                )
            )
        }
        return events
    }

    fun computePortfolioSummary(
        holdings: List<PrismPortfolioHolding>,
        assets: List<PrismTokenAsset>,
        fxRatesPerUsd: Map<String, Double>
    ): PrismPortfolioSummary {
        val inrRate = fxRatesPerUsd["INR"] ?: 84.60
        val tempRows = holdings.map { h ->
            val asset = assets.firstOrNull { it.symbol.equals(h.symbol, ignoreCase = true) }
            val livePrice = asset?.priceUsd ?: h.avgBuyPriceUsd
            val chgPct = asset?.change24hPct ?: 0.0
            val curVal = h.quantity * livePrice
            val cost = h.quantity * h.avgBuyPriceUsd
            val pnl24h = curVal * (chgPct / 100.0)
            Triple(h, livePrice, Triple(curVal, cost, pnl24h))
        }
        val totalUsd = tempRows.sumOf { it.third.first }.coerceAtLeast(0.0)
        val totalPnl24h = tempRows.sumOf { it.third.third }
        val totalUnrealized = tempRows.sumOf { it.third.first - it.third.second }
        val pnl24hPct = if (totalUsd > 0.0) (totalPnl24h / totalUsd) * 100.0 else 0.0

        val rows = tempRows.map { (h, price, vals) ->
            val (curVal, cost, pnl24) = vals
            PortfolioAllocationRow(
                holdingId = h.id,
                symbol = h.symbol.uppercase(Locale.US),
                quantity = h.quantity,
                livePriceUsd = price,
                currentValueUsd = curVal,
                costBasisUsd = cost,
                pnl24hUsd = pnl24,
                totalPnlUsd = curVal - cost,
                allocationPct = if (totalUsd > 0.0) ((curVal / totalUsd) * 100.0).roundToInt().coerceIn(0, 100) else 0
            )
        }.sortedByDescending { it.currentValueUsd }

        return PrismPortfolioSummary(
            totalValueUsd = totalUsd,
            totalValueInr = totalUsd * inrRate,
            pnl24hUsd = totalPnl24h,
            pnl24hPct = pnl24hPct,
            totalUnrealizedPnlUsd = totalUnrealized,
            rows = rows
        )
    }

    fun generateExecutiveCaseReport(
        room: PrismSavedRoom,
        cases: List<PrismSavedCase>,
        snapshot: PrismMarketSnapshot
    ): String {
        val dateStr = SimpleDateFormat("dd MMM yyyy • HH:mm", Locale.US).format(Date())
        return buildString {
            appendLine("NEXORA PRISM — EXECUTIVE INTELLIGENCE BRIEF")
            appendLine("Room: ${room.name}  |  Generated: $dateStr")
            appendLine("Market Provenance: ${snapshot.dataSourceNote} (${snapshot.lastUpdatedLabel})")
            appendLine("============================================================")
            appendLine("MARKET SNAPSHOT:")
            appendLine("  • Ranked Assets: ${snapshot.totalAssets}  |  Breadth: ${snapshot.upBreadthPct}% Up / ${snapshot.downBreadthPct}% Down")
            appendLine("  • 24h Spot Volume: ${NexoraPrismDeskEngine.formatCompactUsd(snapshot.totalVolume24hUsd)}")
            appendLine()
            appendLine("PINNED INVESTIGATION EVIDENCE (${cases.size} items):")
            if (cases.isEmpty()) {
                appendLine("  • No cases pinned in this room yet. Pin tokens, wallets, or Sentinel scans to include them.")
            } else {
                cases.forEachIndexed { idx, c ->
                    appendLine("${idx + 1}. ${c.title} [${c.symbolOrTarget}] — Score: ${c.prismScore}/100")
                    appendLine("   Notes: ${c.note}")
                }
            }
            appendLine()
            appendLine("TRANSPARENCY DISCLAIMER:")
            appendLine("Evidence-backed research only. No trade execution, no wallet keys stored, and no match is not a pass.")
        }
    }

    suspend fun exportCaseReportPdfLocally(
        context: Context,
        room: PrismSavedRoom,
        cases: List<PrismSavedCase>,
        snapshot: PrismMarketSnapshot
    ): Result<LocalFileExport> {
        val text = generateExecutiveCaseReport(room, cases, snapshot)
        return NexoraAcademyProgressStore.exportTextLinesAsPdfLocally(
            context = context,
            title = "NEXORA PRISM — Executive Case Report (${room.name})",
            subtitle = "Sources: ${snapshot.dataSourceNote} | ${cases.size} Evidence Items",
            lines = text.lines(),
            filePrefix = "Nexora_Prism_Report_${room.name}"
        )
    }

    fun formatInrCompact(inrAmount: Double): String {
        val absVal = abs(inrAmount)
        return when {
            absVal >= 10_000_000.0 -> String.format(Locale.US, "₹%.2f Cr", inrAmount / 10_000_000.0)
            absVal >= 100_000.0 -> String.format(Locale.US, "₹%.2f L", inrAmount / 100_000.0)
            else -> String.format(Locale.US, "₹%,.0f", inrAmount)
        }
    }
}
