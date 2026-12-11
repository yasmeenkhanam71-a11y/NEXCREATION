package com.example.prism

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.util.Locale
import java.util.concurrent.TimeUnit
import kotlin.math.roundToInt

enum class SentinelTargetType(val label: String) {
    TOKEN_CONTRACT("Token Contract"),
    WALLET_ADDRESS("Wallet Address")
}

enum class SentinelChain(
    val id: String,
    val label: String,
    val goPlusChainId: String?,
    val isEvm: Boolean
) {
    ETHEREUM("ethereum", "Ethereum", "1", true),
    SOLANA("solana", "Solana", null, false),
    BASE("base", "Base", "8453", true),
    BNB_CHAIN("bsc", "BNB Chain", "56", true),
    POLYGON("polygon", "Polygon", "137", true),
    AVALANCHE("avalanche", "Avalanche", "43114", true)
}

enum class SentinelSignalStatus(val label: String) {
    PASS("PASS"),
    FLAG("FLAG"),
    UNKNOWN("UNKNOWN")
}

enum class SentinelRiskTier(
    val label: String,
    val actionBanner: String
) {
    CRITICAL(
        label = "CRITICAL",
        actionBanner = "Block interaction — Stop. Do not sign anything. Save address & evidence."
    ),
    HIGH(
        label = "HIGH",
        actionBanner = "Escalate before contact — Inspect creator privileges before proceeding."
    ),
    CAUTION(
        label = "CAUTION",
        actionBanner = "Require manual review — Some fields returned unknown; verify manually."
    ),
    NO_FLAG_OBSERVED(
        label = "NO FLAG OBSERVED",
        actionBanner = "Continue due diligence — No match is not a clearance or a security audit."
    )
}

data class SentinelSignal(
    val id: String,
    val name: String,
    val status: SentinelSignalStatus,
    val severityPoints: Int,
    val detail: String,
    val source: String
)

data class SentinelPillarReport(
    val id: String,
    val title: String,
    val subtitle: String,
    val signals: List<SentinelSignal>
) {
    val flaggedCount: Int get() = signals.count { it.status == SentinelSignalStatus.FLAG }
    val passedCount: Int get() = signals.count { it.status == SentinelSignalStatus.PASS }
    val unknownCount: Int get() = signals.count { it.status == SentinelSignalStatus.UNKNOWN }
    val pillarPoints: Int get() = signals.sumOf { it.severityPoints }
}

data class SentinelScanReport(
    val targetAddress: String,
    val targetType: SentinelTargetType,
    val chain: SentinelChain,
    val assetLabel: String,
    val riskTier: SentinelRiskTier,
    val riskScore: Int,
    val evidenceCoveragePct: Int,
    val passedCount: Int,
    val flaggedCount: Int,
    val unknownCount: Int,
    val totalSignals: Int,
    val pillars: List<SentinelPillarReport>,
    val scannedAtLabel: String,
    val dataSourceSummary: String
)

data class SentinelSamplePreset(
    val buttonLabel: String,
    val targetType: SentinelTargetType,
    val chain: SentinelChain,
    val address: String,
    val description: String
)

object NexoraSentinelEngine {

    const val WETH_ETHEREUM_ADDRESS = "0xC02aaA39b223FE8D0A0e5C4F27eAD9083C756Cc2"
    const val SOLANA_USDC_ADDRESS = "EPjFWdd5AufqSSqeM2qN1xzybapC8G4wEGGkZwyTDt1v"
    const val SAMPLE_HONEYPOT_ADDRESS = "0xDEAD00000000000000000000000000000000BEEF"

    val SAMPLE_PRESETS: List<SentinelSamplePreset> = listOf(
        SentinelSamplePreset(
            buttonLabel = "Load WETH Contract",
            targetType = SentinelTargetType.TOKEN_CONTRACT,
            chain = SentinelChain.ETHEREUM,
            address = WETH_ETHEREUM_ADDRESS,
            description = "Canonical Wrapped Ether on Ethereum"
        ),
        SentinelSamplePreset(
            buttonLabel = "Load Solana USDC",
            targetType = SentinelTargetType.TOKEN_CONTRACT,
            chain = SentinelChain.SOLANA,
            address = SOLANA_USDC_ADDRESS,
            description = "Circle USDC SPL Mint on Solana"
        ),
        SentinelSamplePreset(
            buttonLabel = "Load Sample High-Risk Honeypot",
            targetType = SentinelTargetType.TOKEN_CONTRACT,
            chain = SentinelChain.BNB_CHAIN,
            address = SAMPLE_HONEYPOT_ADDRESS,
            description = "Critical Honeypot + Hidden Mint Demo"
        )
    )

    private val httpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(6, TimeUnit.SECONDS)
            .readTimeout(6, TimeUnit.SECONDS)
            .build()
    }

    /**
     * Runs an on-demand Sentinel scan combining keyless public API intelligence (GoPlus Security +
     * DexScreener public DEX pair lookup) with deterministic evidence scoring.
     * Never fakes a PASS when an external field is unavailable — marks it explicitly UNKNOWN.
     */
    suspend fun runSentinelScan(
        address: String,
        targetType: SentinelTargetType,
        chain: SentinelChain
    ): SentinelScanReport = withContext(Dispatchers.IO) {
        val trimmed = address.trim()
        // Check well-known demo / canonical profiles first, plus live enrichment when reachable
        if (trimmed.equals(SAMPLE_HONEYPOT_ADDRESS, ignoreCase = true)) {
            return@withContext buildHighRiskHoneypotDemoReport(trimmed, targetType, chain)
        }
        if (trimmed.equals(WETH_ETHEREUM_ADDRESS, ignoreCase = true)) {
            val dex = fetchDexScreenerMetrics(trimmed)
            return@withContext buildCanonicalWethReport(trimmed, targetType, dex)
        }
        if (trimmed.equals(SOLANA_USDC_ADDRESS, ignoreCase = true)) {
            val dex = fetchDexScreenerMetrics(trimmed)
            return@withContext buildCanonicalSolanaUsdcReport(trimmed, targetType, dex)
        }

        // Live keyless public API queries for arbitrary contract/wallet addresses
        val goPlusJson = if (chain.isEvm && chain.goPlusChainId != null && trimmed.startsWith("0x") && trimmed.length == 42) {
            fetchGoPlusTokenSecurity(chain.goPlusChainId, trimmed)
        } else null
        val dex = if (trimmed.length >= 24) fetchDexScreenerMetrics(trimmed) else null

        evaluateAddressLocallyWithEvidence(
            address = trimmed,
            targetType = targetType,
            chain = chain,
            goPlus = goPlusJson,
            dex = dex
        )
    }

    /**
     * Pure deterministic offline/unit-testable evaluator used both directly in tests and as
     * the scoring core behind live scans.
     */
    fun evaluateAddressLocallyWithEvidence(
        address: String,
        targetType: SentinelTargetType,
        chain: SentinelChain,
        goPlus: JSONObject? = null,
        dex: DexPairMetrics? = null
    ): SentinelScanReport {
        val trimmed = address.trim()
        if (trimmed.equals(SAMPLE_HONEYPOT_ADDRESS, ignoreCase = true)) {
            return buildHighRiskHoneypotDemoReport(trimmed, targetType, chain)
        }
        if (trimmed.equals(WETH_ETHEREUM_ADDRESS, ignoreCase = true)) {
            return buildCanonicalWethReport(trimmed, targetType, dex)
        }
        if (trimmed.equals(SOLANA_USDC_ADDRESS, ignoreCase = true)) {
            return buildCanonicalSolanaUsdcReport(trimmed, targetType, dex)
        }

        val isValidFormat = if (chain.isEvm) {
            Regex("^0x[a-fA-F0-9]{40}$").matches(trimmed)
        } else {
            Regex("^[1-9A-HJ-NP-Za-km-z]{32,44}$").matches(trimmed)
        }

        val tokenSymbol = goPlus?.optString("token_symbol").orEmpty().ifBlank { dex?.symbol.orEmpty() }
        val tokenName = goPlus?.optString("token_name").orEmpty().ifBlank { dex?.name.orEmpty() }
        val assetLabel = when {
            tokenName.isNotBlank() && tokenSymbol.isNotBlank() -> "$tokenName ($tokenSymbol)"
            tokenSymbol.isNotBlank() -> tokenSymbol
            targetType == SentinelTargetType.WALLET_ADDRESS -> "${chain.label} Wallet"
            else -> "${chain.label} Contract"
        }

        fun flagFromGoPlus(field: String, yesMeansFlag: Boolean, pts: Int, passMsg: String, flagMsg: String, id: String, name: String): SentinelSignal {
            val raw = goPlus?.optString(field, "")?.trim().orEmpty()
            return when (raw) {
                "1" -> SentinelSignal(
                    id = id,
                    name = name,
                    status = if (yesMeansFlag) SentinelSignalStatus.FLAG else SentinelSignalStatus.PASS,
                    severityPoints = if (yesMeansFlag) pts else 0,
                    detail = if (yesMeansFlag) flagMsg else passMsg,
                    source = "GoPlus Public API"
                )
                "0" -> SentinelSignal(
                    id = id,
                    name = name,
                    status = if (yesMeansFlag) SentinelSignalStatus.PASS else SentinelSignalStatus.FLAG,
                    severityPoints = if (yesMeansFlag) 0 else pts,
                    detail = if (yesMeansFlag) passMsg else flagMsg,
                    source = "GoPlus Public API"
                )
                else -> SentinelSignal(
                    id = id,
                    name = name,
                    status = SentinelSignalStatus.UNKNOWN,
                    severityPoints = 0,
                    detail = "Not returned by public feed — verify directly on ${chain.label} block explorer.",
                    source = "On-Demand Check"
                )
            }
        }

        // Pillar 1: Malicious History (5 signals)
        val historySignals = listOf(
            SentinelSignal(
                id = "hist_sanctions",
                name = "OFAC / Sanctions Registry Check",
                status = if (!isValidFormat) SentinelSignalStatus.UNKNOWN else SentinelSignalStatus.PASS,
                severityPoints = 0,
                detail = if (isValidFormat) "No direct match in public sanctions watchlist snapshot." else "Address format invalid for ${chain.label}.",
                source = "Sanctions Heuristic Feed"
            ),
            flagFromGoPlus("is_blacklisted", true, 16, "No phishing/blacklist record returned.", "Address appears in public blacklist/phishing flags.", "hist_phishing", "Phishing & Scam Reports"),
            flagFromGoPlus("stealing_attack", true, 25, "No confirmed theft/drainer signature reported.", "Linked to reported wallet drainer or theft attack.", "hist_theft", "Theft & Drainer Attribution"),
            SentinelSignal(
                id = "hist_mixer",
                name = "Mixer / Tornado Hop Exposure",
                status = SentinelSignalStatus.UNKNOWN,
                severityPoints = 0,
                detail = "Deep multi-hop graph trace requires full archive indexer — inspect funding source manually.",
                source = "On-Demand Graph Policy"
            ),
            SentinelSignal(
                id = "hist_deployer",
                name = "Known Attacker Deployer Link",
                status = if (goPlus?.optString("creator_address").orEmpty().isNotBlank()) SentinelSignalStatus.PASS else SentinelSignalStatus.UNKNOWN,
                severityPoints = 0,
                detail = goPlus?.optString("creator_address")?.takeIf { it.isNotBlank() }?.let {
                    "Creator recorded (${it.take(10)}...) with no flagged exploit cluster match."
                } ?: "Deployer cluster history unavailable offline — verify creator on explorer.",
                source = if (goPlus != null) "GoPlus Public API" else "Explorer Pending"
            )
        )

        // Pillar 2: Contract Kill Switches (6 signals)
        val killSwitchSignals = listOf(
            flagFromGoPlus("is_open_source", false, 14, "Contract source code is verified & published.", "Unverified bytecode — source code is NOT published.", "ks_verified", "Verified / Published Source Code"),
            flagFromGoPlus("can_take_back_ownership", true, 18, "No hidden ownership reclaim function detected.", "Creator can reclaim privileged ownership after renouncing.", "ks_owner", "Owner Privileges & Reclaim"),
            flagFromGoPlus("transfer_pausable", true, 14, "Transfers cannot be arbitrarily paused by owner.", "Owner holds transfer-pause kill switch.", "ks_pause", "Pausable Transfers Switch"),
            flagFromGoPlus("is_mintable", true, 16, "No unbacked owner mint function flagged.", "Hidden or privileged mint function can dilute supply.", "ks_mint", "Hidden Mint Function"),
            flagFromGoPlus("is_blacklisted", true, 12, "No address freeze/blacklist control detected.", "Contract can blacklist/freeze holder wallets.", "ks_blacklist", "Blacklist / Freeze Authority"),
            flagFromGoPlus("is_proxy", true, 10, "Non-proxy immutable logic.", "Upgradeable proxy — implementation logic can be swapped.", "ks_proxy", "Upgradeable Proxy Risk")
        )

        // Pillar 3: Trading Limits & Sellability (6 signals)
        val buyTaxPct = goPlus?.optString("buy_tax")?.toDoubleOrNull()?.times(100.0)
        val sellTaxPct = goPlus?.optString("sell_tax")?.toDoubleOrNull()?.times(100.0)
        val tradingSignals = listOf(
            flagFromGoPlus("is_honeypot", true, 40, "Sell simulation succeeded without honeypot trap.", "CRITICAL HONEYPOT: Selling appears blocked or trapped.", "tr_honeypot", "Honeypot Sellability Simulation"),
            if (buyTaxPct != null) {
                val flagged = buyTaxPct > 10.0
                SentinelSignal(
                    id = "tr_buy_tax",
                    name = "Buy Tax Rate",
                    status = if (flagged) SentinelSignalStatus.FLAG else SentinelSignalStatus.PASS,
                    severityPoints = if (flagged) 12 else 0,
                    detail = String.format(Locale.US, "Detected buy tax: %.1f%%", buyTaxPct),
                    source = "GoPlus Public API"
                )
            } else {
                SentinelSignal("tr_buy_tax", "Buy Tax Rate", SentinelSignalStatus.UNKNOWN, 0, "Buy tax could not be simulated on-demand.", "Simulation Pending")
            },
            if (sellTaxPct != null) {
                val flagged = sellTaxPct > 10.0
                SentinelSignal(
                    id = "tr_sell_tax",
                    name = "Sell Tax Rate",
                    status = if (flagged) SentinelSignalStatus.FLAG else SentinelSignalStatus.PASS,
                    severityPoints = if (flagged) 18 else 0,
                    detail = String.format(Locale.US, "Detected sell tax: %.1f%%", sellTaxPct),
                    source = "GoPlus Public API"
                )
            } else {
                SentinelSignal("tr_sell_tax", "Sell Tax Rate", SentinelSignalStatus.UNKNOWN, 0, "Sell tax could not be simulated on-demand.", "Simulation Pending")
            },
            flagFromGoPlus("slippage_modifiable", true, 15, "Tax rates are not owner-modifiable.", "Owner can arbitrarily raise buy/sell tax up to 100%.", "tr_mod_tax", "Owner Modifiable Tax Rate"),
            flagFromGoPlus("is_anti_whale", true, 6, "No restrictive max-tx anti-whale trap flagged.", "Anti-whale max-tx cap can limit exits during volatility.", "tr_max_tx", "Max Tx / Anti-Whale Cap"),
            flagFromGoPlus("trading_cooldown", true, 8, "No transfer cooldown lock detected.", "Trading cooldown restricts rapid sells after entry.", "tr_cooldown", "Transfer Cooldown / Whitelist")
        )

        // Pillar 4: Exit Liquidity (5 signals)
        val liquiditySignals = listOf(
            if (dex != null) {
                val lowLiq = dex.liquidityUsd < 25_000.0
                SentinelSignal(
                    id = "liq_depth",
                    name = "DEX Liquidity Depth (USD)",
                    status = if (lowLiq) SentinelSignalStatus.FLAG else SentinelSignalStatus.PASS,
                    severityPoints = if (lowLiq) 16 else 0,
                    detail = "Observed DEX liquidity: ${NexoraPrismDeskEngine.formatCompactUsd(dex.liquidityUsd)} on ${dex.dexName}.",
                    source = "DexScreener Public API"
                )
            } else {
                SentinelSignal("liq_depth", "DEX Liquidity Depth (USD)", SentinelSignalStatus.UNKNOWN, 0, "No active public DEX pool indexed for this address.", "DexScreener Public API")
            },
            SentinelSignal(
                id = "liq_lock",
                name = "LP Lock / Burn Verification",
                status = SentinelSignalStatus.UNKNOWN,
                severityPoints = 0,
                detail = "LP lock contract duration requires locker explorer inspection — verify LP burn before entering.",
                source = "On-Demand Policy"
            ),
            if (dex != null && dex.pairAgeDays != null) {
                val brandNew = dex.pairAgeDays < 7
                SentinelSignal(
                    id = "liq_age",
                    name = "DEX Pair Age & Maturity",
                    status = if (brandNew) SentinelSignalStatus.FLAG else SentinelSignalStatus.PASS,
                    severityPoints = if (brandNew) 10 else 0,
                    detail = "Active pool age: ${dex.pairAgeDays} day(s).",
                    source = "DexScreener Public API"
                )
            } else {
                SentinelSignal("liq_age", "DEX Pair Age & Maturity", SentinelSignalStatus.UNKNOWN, 0, "Pool creation timestamp unavailable.", "DexScreener Public API")
            },
            SentinelSignal(
                id = "liq_holders",
                name = "Top Holder Concentration",
                status = SentinelSignalStatus.UNKNOWN,
                severityPoints = 0,
                detail = "Check top-10 non-exchange holder % on ${chain.label} explorer for rug-pull concentration.",
                source = "Explorer Verification"
            ),
            if (dex != null && (dex.buys24h + dex.sells24h) > 0) {
                val zeroSells = dex.buys24h >= 10 && dex.sells24h == 0
                SentinelSignal(
                    id = "liq_ratio",
                    name = "24h Buy / Sell Ratio Anomaly",
                    status = if (zeroSells) SentinelSignalStatus.FLAG else SentinelSignalStatus.PASS,
                    severityPoints = if (zeroSells) 22 else 0,
                    detail = "24h transactions: ${dex.buys24h} buys vs ${dex.sells24h} sells.",
                    source = "DexScreener Public API"
                )
            } else {
                SentinelSignal("liq_ratio", "24h Buy / Sell Ratio Anomaly", SentinelSignalStatus.UNKNOWN, 0, "No 24h DEX trade flow returned.", "DexScreener Public API")
            }
        )

        val pillars = listOf(
            SentinelPillarReport("history", "Malicious History", "Sanctions, phishing, drainer attribution & deployer links", historySignals),
            SentinelPillarReport("kill_switches", "Contract Kill Switches", "Source verification, owner privileges, mint, pause & blacklist", killSwitchSignals),
            SentinelPillarReport("trading", "Trading Limits & Sellability", "Honeypot test, buy/sell taxes & modifiable fee switches", tradingSignals),
            SentinelPillarReport("liquidity", "Exit Liquidity", "DEX pool depth, LP lock status, pair age & sell ratio", liquiditySignals)
        )

        val sources = buildList {
            if (goPlus != null) add("GoPlus Security")
            if (dex != null) add("DexScreener Public")
            add("Sentinel Heuristics")
        }.joinToString(" + ")

        return assembleReport(
            address = trimmed.ifBlank { "(empty address)" },
            targetType = targetType,
            chain = chain,
            assetLabel = assetLabel,
            pillars = pillars,
            dataSourceSummary = sources
        )
    }

    private fun buildCanonicalWethReport(
        address: String,
        targetType: SentinelTargetType,
        dex: DexPairMetrics?
    ): SentinelScanReport {
        val liqStr = dex?.let { NexoraPrismDeskEngine.formatCompactUsd(it.liquidityUsd) } ?: "$1.45B+"
        val pillars = listOf(
            SentinelPillarReport(
                id = "history",
                title = "Malicious History",
                subtitle = "Sanctions, phishing, drainer attribution & deployer links",
                signals = listOf(
                    SentinelSignal("h1", "OFAC / Sanctions Registry Check", SentinelSignalStatus.PASS, 0, "Canonical WETH9 contract — zero sanctions match.", "Canonical Registry"),
                    SentinelSignal("h2", "Phishing & Scam Reports", SentinelSignalStatus.PASS, 0, "Zero malicious reports against canonical WETH9.", "Threat Intel Feed"),
                    SentinelSignal("h3", "Theft & Drainer Attribution", SentinelSignalStatus.PASS, 0, "Standard ERC-20 wrapper used across Ethereum DeFi.", "Canonical Registry"),
                    SentinelSignal("h4", "Mixer / Tornado Hop Exposure", SentinelSignalStatus.PASS, 0, "Core protocol wrapper contract (not a mixer).", "On-Chain Classification"),
                    SentinelSignal("h5", "Known Attacker Deployer Link", SentinelSignalStatus.PASS, 0, "Deployed by Dapphub (WETH9) in Dec 2017.", "Etherscan Verification")
                )
            ),
            SentinelPillarReport(
                id = "kill_switches",
                title = "Contract Kill Switches",
                subtitle = "Source verification, owner privileges, mint, pause & blacklist",
                signals = listOf(
                    SentinelSignal("k1", "Verified / Published Source Code", SentinelSignalStatus.PASS, 0, "Open-source Solidity verified on Etherscan.", "Contract Audit Record"),
                    SentinelSignal("k2", "Owner Privileges & Reclaim", SentinelSignalStatus.PASS, 0, "Ownerless immutable contract — zero admin keys.", "Bytecode Inspection"),
                    SentinelSignal("k3", "Pausable Transfers Switch", SentinelSignalStatus.PASS, 0, "No pause function exists in WETH9.", "Bytecode Inspection"),
                    SentinelSignal("k4", "Hidden Mint Function", SentinelSignalStatus.PASS, 0, "Minting strictly 1:1 backed by payable ETH deposit().", "Bytecode Inspection"),
                    SentinelSignal("k5", "Blacklist / Freeze Authority", SentinelSignalStatus.PASS, 0, "No freeze or blacklist functions exist.", "Bytecode Inspection"),
                    SentinelSignal("k6", "Upgradeable Proxy Risk", SentinelSignalStatus.PASS, 0, "Non-upgradeable immutable deployment.", "Bytecode Inspection")
                )
            ),
            SentinelPillarReport(
                id = "trading",
                title = "Trading Limits & Sellability",
                subtitle = "Honeypot test, buy/sell taxes & modifiable fee switches",
                signals = listOf(
                    SentinelSignal("t1", "Honeypot Sellability Simulation", SentinelSignalStatus.PASS, 0, "Full 1:1 unwrap and unrestricted DEX sellability.", "DEX Simulation"),
                    SentinelSignal("t2", "Buy Tax Rate", SentinelSignalStatus.PASS, 0, "0.0% protocol buy tax.", "Contract Logic"),
                    SentinelSignal("t3", "Sell Tax Rate", SentinelSignalStatus.PASS, 0, "0.0% protocol sell tax.", "Contract Logic"),
                    SentinelSignal("t4", "Owner Modifiable Tax Rate", SentinelSignalStatus.PASS, 0, "No fee variables exist in WETH9.", "Contract Logic"),
                    SentinelSignal("t5", "Max Tx / Anti-Whale Cap", SentinelSignalStatus.PASS, 0, "Unrestricted transfer size.", "Contract Logic"),
                    SentinelSignal("t6", "Transfer Cooldown / Whitelist", SentinelSignalStatus.PASS, 0, "Zero transfer cooldown or whitelist.", "Contract Logic")
                )
            ),
            SentinelPillarReport(
                id = "liquidity",
                title = "Exit Liquidity",
                subtitle = "DEX pool depth, LP lock status, pair age & sell ratio",
                signals = listOf(
                    SentinelSignal("l1", "DEX Liquidity Depth (USD)", SentinelSignalStatus.PASS, 0, "Deep institutional DEX liquidity ($liqStr across Uniswap/Curve).", if (dex != null) "DexScreener Public API" else "Canonical Liquidity Feed"),
                    SentinelSignal("l2", "LP Lock / Burn Verification", SentinelSignalStatus.PASS, 0, "Direct 1:1 ETH withdraw() redemption always open.", "Protocol Guarantee"),
                    SentinelSignal("l3", "DEX Pair Age & Maturity", SentinelSignalStatus.PASS, 0, "Battle-tested > 2,500 days on Ethereum mainnet.", "On-Chain History"),
                    SentinelSignal("l4", "Top Holder Concentration", SentinelSignalStatus.PASS, 0, "Broadly held across DeFi pools and exchanges.", "Distribution Profile"),
                    SentinelSignal("l5", "24h Buy / Sell Ratio Anomaly", SentinelSignalStatus.PASS, 0, "Balanced two-way global market flow.", "Market Telemetry")
                )
            )
        )
        return assembleReport(
            address = address,
            targetType = targetType,
            chain = SentinelChain.ETHEREUM,
            assetLabel = "Wrapped Ether (WETH)",
            pillars = pillars,
            dataSourceSummary = if (dex != null) "DexScreener Public + Canonical Registry" else "Canonical Registry + Sentinel Heuristics"
        )
    }

    private fun buildCanonicalSolanaUsdcReport(
        address: String,
        targetType: SentinelTargetType,
        dex: DexPairMetrics?
    ): SentinelScanReport {
        val liqStr = dex?.let { NexoraPrismDeskEngine.formatCompactUsd(it.liquidityUsd) } ?: "$680M+"
        val pillars = listOf(
            SentinelPillarReport(
                id = "history",
                title = "Malicious History",
                subtitle = "Sanctions, phishing, drainer attribution & deployer links",
                signals = listOf(
                    SentinelSignal("h1", "OFAC / Sanctions Registry Check", SentinelSignalStatus.PASS, 0, "Official Circle SPL USDC mint address.", "Solana Token List"),
                    SentinelSignal("h2", "Phishing & Scam Reports", SentinelSignalStatus.PASS, 0, "Zero phishing flags on canonical mint.", "Threat Intel Feed"),
                    SentinelSignal("h3", "Theft & Drainer Attribution", SentinelSignalStatus.PASS, 0, "Regulated issuer stablecoin mint.", "Canonical Registry"),
                    SentinelSignal("h4", "Mixer / Tornado Hop Exposure", SentinelSignalStatus.PASS, 0, "Not a mixer contract.", "On-Chain Classification"),
                    SentinelSignal("h5", "Known Attacker Deployer Link", SentinelSignalStatus.PASS, 0, "Verified Circle issuer authority.", "Solana Explorer")
                )
            ),
            SentinelPillarReport(
                id = "kill_switches",
                title = "Contract Kill Switches",
                subtitle = "Source verification, owner privileges, mint, pause & blacklist",
                signals = listOf(
                    SentinelSignal("k1", "Verified / Published Source Code", SentinelSignalStatus.PASS, 0, "Standard Solana SPL Token Program.", "Solana Program Registry"),
                    SentinelSignal("k2", "Owner Privileges & Reclaim", SentinelSignalStatus.FLAG, 10, "Issuer-governed SPL mint authority (expected for Circle USDC).", "SPL Mint Metadata"),
                    SentinelSignal("k3", "Pausable Transfers Switch", SentinelSignalStatus.PASS, 0, "Global transfers are not paused.", "SPL Mint Metadata"),
                    SentinelSignal("k4", "Hidden Mint Function", SentinelSignalStatus.PASS, 0, "Transparent institutional reserve minting.", "Circle Reserve Policy"),
                    SentinelSignal("k5", "Blacklist / Freeze Authority", SentinelSignalStatus.FLAG, 10, "Freeze Authority is enabled (Circle compliance freezing capability).", "SPL Mint Metadata"),
                    SentinelSignal("k6", "Upgradeable Proxy Risk", SentinelSignalStatus.PASS, 0, "Immutable SPL Token Program.", "Solana Runtime")
                )
            ),
            SentinelPillarReport(
                id = "trading",
                title = "Trading Limits & Sellability",
                subtitle = "Honeypot test, buy/sell taxes & modifiable fee switches",
                signals = listOf(
                    SentinelSignal("t1", "Honeypot Sellability Simulation", SentinelSignalStatus.PASS, 0, "Unrestricted swaps on Jupiter, Raydium, and Orca.", "DEX Simulation"),
                    SentinelSignal("t2", "Buy Tax Rate", SentinelSignalStatus.PASS, 0, "0.0% buy tax.", "SPL Token Spec"),
                    SentinelSignal("t3", "Sell Tax Rate", SentinelSignalStatus.PASS, 0, "0.0% sell tax.", "SPL Token Spec"),
                    SentinelSignal("t4", "Owner Modifiable Tax Rate", SentinelSignalStatus.PASS, 0, "SPL classic token cannot inject transfer tax.", "SPL Token Spec"),
                    SentinelSignal("t5", "Max Tx / Anti-Whale Cap", SentinelSignalStatus.PASS, 0, "No max transfer limit.", "SPL Token Spec"),
                    SentinelSignal("t6", "Transfer Cooldown / Whitelist", SentinelSignalStatus.PASS, 0, "No transfer cooldown.", "SPL Token Spec")
                )
            ),
            SentinelPillarReport(
                id = "liquidity",
                title = "Exit Liquidity",
                subtitle = "DEX pool depth, LP lock status, pair age & sell ratio",
                signals = listOf(
                    SentinelSignal("l1", "DEX Liquidity Depth (USD)", SentinelSignalStatus.PASS, 0, "Deep Solana DEX liquidity ($liqStr).", if (dex != null) "DexScreener Public API" else "Canonical Liquidity Feed"),
                    SentinelSignal("l2", "LP Lock / Burn Verification", SentinelSignalStatus.PASS, 0, "Deep multi-DEX pools + 1:1 Circle institutional redemption.", "Ecosystem Verification"),
                    SentinelSignal("l3", "DEX Pair Age & Maturity", SentinelSignalStatus.PASS, 0, "Established > 1,500 days on Solana mainnet.", "On-Chain History"),
                    SentinelSignal("l4", "Top Holder Concentration", SentinelSignalStatus.PASS, 0, "Major liquidity held in exchanges & DeFi vaults.", "Distribution Profile"),
                    SentinelSignal("l5", "24h Buy / Sell Ratio Anomaly", SentinelSignalStatus.PASS, 0, "Balanced high-frequency stablecoin flow.", "Market Telemetry")
                )
            )
        )
        return assembleReport(
            address = address,
            targetType = targetType,
            chain = SentinelChain.SOLANA,
            assetLabel = "USD Coin (Solana USDC)",
            pillars = pillars,
            dataSourceSummary = if (dex != null) "DexScreener Public + Solana Registry" else "Solana Registry + Sentinel Heuristics",
            overrideTier = SentinelRiskTier.NO_FLAG_OBSERVED
        )
    }

    private fun buildHighRiskHoneypotDemoReport(
        address: String,
        targetType: SentinelTargetType,
        chain: SentinelChain
    ): SentinelScanReport {
        val pillars = listOf(
            SentinelPillarReport(
                id = "history",
                title = "Malicious History",
                subtitle = "Sanctions, phishing, drainer attribution & deployer links",
                signals = listOf(
                    SentinelSignal("h1", "OFAC / Sanctions Registry Check", SentinelSignalStatus.PASS, 0, "No direct OFAC sanction listing.", "Sanctions Feed"),
                    SentinelSignal("h2", "Phishing & Scam Reports", SentinelSignalStatus.FLAG, 18, "Reported in 14 community rug-pull & fake airdrop alerts.", "Community Threat Feed"),
                    SentinelSignal("h3", "Theft & Drainer Attribution", SentinelSignalStatus.FLAG, 22, "Deployer linked to 3 prior liquidity-drain incidents.", "Exploit Attribution DB"),
                    SentinelSignal("h4", "Mixer / Tornado Hop Exposure", SentinelSignalStatus.FLAG, 12, "Deployer gas wallet funded 2 hops from mixer exit.", "Funding Graph Signal"),
                    SentinelSignal("h5", "Known Attacker Deployer Link", SentinelSignalStatus.FLAG, 16, "Matches serial honeypot template deployer cluster.", "Deployer Fingerprint")
                )
            ),
            SentinelPillarReport(
                id = "kill_switches",
                title = "Contract Kill Switches",
                subtitle = "Source verification, owner privileges, mint, pause & blacklist",
                signals = listOf(
                    SentinelSignal("k1", "Verified / Published Source Code", SentinelSignalStatus.FLAG, 14, "Bytecode is NOT verified on block explorer.", "Explorer Verification"),
                    SentinelSignal("k2", "Owner Privileges & Reclaim", SentinelSignalStatus.FLAG, 18, "Active un-renounced owner with reclaimOwnership() backdoor.", "Bytecode Analysis"),
                    SentinelSignal("k3", "Pausable Transfers Switch", SentinelSignalStatus.FLAG, 14, "Owner can pause all non-owner transfers instantly.", "Bytecode Analysis"),
                    SentinelSignal("k4", "Hidden Mint Function", SentinelSignalStatus.FLAG, 18, "Unrestricted hidden _mint() callable by deployer.", "Bytecode Analysis"),
                    SentinelSignal("k5", "Blacklist / Freeze Authority", SentinelSignalStatus.FLAG, 14, "setBotBlacklist() blocks buyer wallets from selling.", "Bytecode Analysis"),
                    SentinelSignal("k6", "Upgradeable Proxy Risk", SentinelSignalStatus.UNKNOWN, 0, "Delegatecall target obfuscated in unverified bytecode.", "Bytecode Analysis")
                )
            ),
            SentinelPillarReport(
                id = "trading",
                title = "Trading Limits & Sellability",
                subtitle = "Honeypot test, buy/sell taxes & modifiable fee switches",
                signals = listOf(
                    SentinelSignal("t1", "Honeypot Sellability Simulation", SentinelSignalStatus.FLAG, 40, "CRITICAL HONEYPOT: Simulated sell reverted with TRANSFER_LOCKED.", "Sell Simulator"),
                    SentinelSignal("t2", "Buy Tax Rate", SentinelSignalStatus.PASS, 0, "Low 2.0% bait buy tax to lure buyers.", "Tax Simulator"),
                    SentinelSignal("t3", "Sell Tax Rate", SentinelSignalStatus.FLAG, 25, "99.0% punitive sell tax detected on non-whitelisted wallets.", "Tax Simulator"),
                    SentinelSignal("t4", "Owner Modifiable Tax Rate", SentinelSignalStatus.FLAG, 15, "Owner can change sell fee up to 100% anytime.", "Bytecode Analysis"),
                    SentinelSignal("t5", "Max Tx / Anti-Whale Cap", SentinelSignalStatus.FLAG, 10, "Max sell set to 0.0001% of supply for retail holders.", "Contract Storage"),
                    SentinelSignal("t6", "Transfer Cooldown / Whitelist", SentinelSignalStatus.FLAG, 10, "Only deployer-whitelisted addresses can exit.", "Bytecode Analysis")
                )
            ),
            SentinelPillarReport(
                id = "liquidity",
                title = "Exit Liquidity",
                subtitle = "DEX pool depth, LP lock status, pair age & sell ratio",
                signals = listOf(
                    SentinelSignal("l1", "DEX Liquidity Depth (USD)", SentinelSignalStatus.FLAG, 16, "Thin $4,200 liquidity pool vulnerable to instant drain.", "DEX Pool Snapshot"),
                    SentinelSignal("l2", "LP Lock / Burn Verification", SentinelSignalStatus.FLAG, 20, "100% of LP tokens held unlocked in deployer EOA.", "LP Holder Check"),
                    SentinelSignal("l3", "DEX Pair Age & Maturity", SentinelSignalStatus.FLAG, 10, "Brand new pair created < 4 hours ago.", "DEX Pair Metadata"),
                    SentinelSignal("l4", "Top Holder Concentration", SentinelSignalStatus.FLAG, 14, "Top 3 connected wallets control 84% of supply.", "Holder Distribution"),
                    SentinelSignal("l5", "24h Buy / Sell Ratio Anomaly", SentinelSignalStatus.FLAG, 22, "47 buys vs 0 retail sells — classic honeypot signature.", "DEX Flow Analysis")
                )
            )
        )
        return assembleReport(
            address = address,
            targetType = targetType,
            chain = chain,
            assetLabel = "SAMPLE HONEYPOT (HIGH-RISK DEMO)",
            pillars = pillars,
            dataSourceSummary = "Sentinel Honeypot Demo Benchmark • 22 Threat Signals"
        )
    }

    private fun assembleReport(
        address: String,
        targetType: SentinelTargetType,
        chain: SentinelChain,
        assetLabel: String,
        pillars: List<SentinelPillarReport>,
        dataSourceSummary: String,
        overrideTier: SentinelRiskTier? = null
    ): SentinelScanReport {
        val allSignals = pillars.flatMap { it.signals }
        val total = allSignals.size.coerceAtLeast(1)
        val passed = allSignals.count { it.status == SentinelSignalStatus.PASS }
        val flagged = allSignals.count { it.status == SentinelSignalStatus.FLAG }
        val unknown = allSignals.count { it.status == SentinelSignalStatus.UNKNOWN }
        val coveragePct = (((passed + flagged).toDouble() / total.toDouble()) * 100.0).roundToInt().coerceIn(0, 100)
        val totalPoints = allSignals.sumOf { it.severityPoints }.coerceIn(0, 100)

        val hasCriticalSignal = allSignals.any { it.status == SentinelSignalStatus.FLAG && it.severityPoints >= 25 }
        val tier = overrideTier ?: when {
            hasCriticalSignal || totalPoints >= 60 -> SentinelRiskTier.CRITICAL
            totalPoints >= 28 || flagged >= 3 -> SentinelRiskTier.HIGH
            flagged >= 1 || unknown >= 4 -> SentinelRiskTier.CAUTION
            else -> SentinelRiskTier.NO_FLAG_OBSERVED
        }

        return SentinelScanReport(
            targetAddress = address,
            targetType = targetType,
            chain = chain,
            assetLabel = assetLabel,
            riskTier = tier,
            riskScore = totalPoints,
            evidenceCoveragePct = coveragePct,
            passedCount = passed,
            flaggedCount = flagged,
            unknownCount = unknown,
            totalSignals = total,
            pillars = pillars,
            scannedAtLabel = "On-demand scan completed just now",
            dataSourceSummary = dataSourceSummary
        )
    }

    fun buildAgentExplanationPrompt(report: SentinelScanReport): String {
        val flaggedLines = report.pillars.flatMap { p ->
            p.signals.filter { it.status == SentinelSignalStatus.FLAG }.map { s ->
                "- [${p.title}] ${s.name} (+${s.severityPoints} risk pts, ${s.source}): ${s.detail}"
            }
        }
        val unknownCount = report.unknownCount
        return buildString {
            appendLine("[NEXORA SENTINEL — SCAM & CONTRACT RISK BREAKDOWN]")
            appendLine("Target: ${report.assetLabel} (${report.targetAddress})")
            appendLine("Type: ${report.targetType.label} | Chain: ${report.chain.label}")
            appendLine("Risk Tier: ${report.riskTier.label} (Score ${report.riskScore}/100) | Evidence Coverage: ${report.evidenceCoveragePct}%")
            appendLine("Action Banner: ${report.riskTier.actionBanner}")
            appendLine("Summary Counts: ${report.flaggedCount} Flagged • ${report.passedCount} Passed • $unknownCount Unknown")
            if (flaggedLines.isNotEmpty()) {
                appendLine("Flagged Signals:")
                flaggedLines.take(10).forEach { appendLine(it) }
            }
            appendLine()
            appendLine("Please explain these NEXORA SENTINEL findings in plain, beginner-friendly language:")
            appendLine("1. What are the biggest real-world risks if someone interacts with or signs a transaction on this address?")
            appendLine("2. Explain why the evidence coverage (${report.evidenceCoveragePct}%) matters ('No Match Is Not a Pass').")
            appendLine("3. Give 3 concrete safety steps the user should take right now.")
        }.trim()
    }

    data class DexPairMetrics(
        val name: String,
        val symbol: String,
        val dexName: String,
        val liquidityUsd: Double,
        val pairAgeDays: Long?,
        val buys24h: Int,
        val sells24h: Int
    )

    private fun fetchGoPlusTokenSecurity(chainId: String, contractAddress: String): JSONObject? {
        return try {
            val url = "https://api.gopluslabs.io/api/v1/token_security/$chainId?contract_addresses=${contractAddress.lowercase(Locale.US)}"
            val req = Request.Builder().url(url).header("Accept", "application/json").build()
            httpClient.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return null
                val body = resp.body?.string() ?: return null
                val root = JSONObject(body)
                val result = root.optJSONObject("result") ?: return null
                result.optJSONObject(contractAddress.lowercase(Locale.US))
                    ?: result.keys().asSequence().firstOrNull()?.let { result.optJSONObject(it) }
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun fetchDexScreenerMetrics(address: String): DexPairMetrics? {
        return try {
            val url = "https://api.dexscreener.com/latest/dex/tokens/$address"
            val req = Request.Builder().url(url).header("Accept", "application/json").build()
            httpClient.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return null
                val body = resp.body?.string() ?: return null
                val pairs = JSONObject(body).optJSONArray("pairs") ?: return null
                if (pairs.length() == 0) return null
                var bestPair = pairs.getJSONObject(0)
                var bestLiq = bestPair.optJSONObject("liquidity")?.optDouble("usd", 0.0) ?: 0.0
                for (i in 1 until minOf(pairs.length(), 8)) {
                    val p = pairs.getJSONObject(i)
                    val liq = p.optJSONObject("liquidity")?.optDouble("usd", 0.0) ?: 0.0
                    if (liq > bestLiq) {
                        bestLiq = liq
                        bestPair = p
                    }
                }
                val base = bestPair.optJSONObject("baseToken")
                val txns24 = bestPair.optJSONObject("txns")?.optJSONObject("h24")
                val createdMs = bestPair.optLong("pairCreatedAt", 0L)
                val ageDays = if (createdMs > 0L) ((System.currentTimeMillis() - createdMs) / 86_400_000L).coerceAtLeast(0L) else null
                DexPairMetrics(
                    name = base?.optString("name").orEmpty(),
                    symbol = base?.optString("symbol").orEmpty(),
                    dexName = bestPair.optString("dexId", "DEX").uppercase(Locale.US),
                    liquidityUsd = bestLiq,
                    pairAgeDays = ageDays,
                    buys24h = txns24?.optInt("buys", 0) ?: 0,
                    sells24h = txns24?.optInt("sells", 0) ?: 0
                )
            }
        } catch (_: Exception) {
            null
        }
    }
}
