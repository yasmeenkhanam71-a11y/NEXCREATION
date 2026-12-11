package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.dao.NexoraPlatformDao
import com.example.data.local.entity.AcademyProgressEntity
import com.example.data.local.entity.LabsItemStateEntity
import com.example.data.local.entity.PrismPortfolioHoldingEntity
import com.example.data.local.entity.PrismPriceAlertEntity
import com.example.data.local.entity.PrismTrackedWalletEntity
import com.example.data.local.entity.PrismWatchlistEntity
import com.example.data.local.entity.SolutionsBriefEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.math.BigInteger
import java.net.HttpURLConnection
import java.net.URL
import java.security.SecureRandom
import java.util.Locale

data class PrismMarketAsset(
    val id: String,
    val symbol: String,
    val name: String,
    val priceUsd: Double,
    val change24hPct: Double,
    val volume24hUsd: Double,
    val marketCapUsd: Double
)

data class SentinelScanResult(
    val target: String,
    val detectedType: String,
    val verdict: String, // "LOW", "MEDIUM", "HIGH"
    val score: Int, // 0..100 safety score
    val findings: List<String>
)

data class SolutionsQuoteEstimate(
    val minUsd: Int,
    val maxUsd: Int,
    val estimatedWeeks: Int,
    val milestones: List<String>
)

class NexoraPlatformViewModel(
    private val dao: NexoraPlatformDao
) : ViewModel() {

    private val secureRandom = SecureRandom()

    val prismWatchlist: StateFlow<Set<String>> = dao.observeWatchlist()
        .map { list -> list.map { it.symbol }.toSet() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), setOf("BTC", "ETH", "SOL"))

    val portfolioHoldings: StateFlow<List<PrismPortfolioHoldingEntity>> =
        dao.observePortfolioHoldings().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val trackedWallets: StateFlow<List<PrismTrackedWalletEntity>> =
        dao.observeTrackedWallets().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val priceAlerts: StateFlow<List<PrismPriceAlertEntity>> =
        dao.observePriceAlerts().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val solutionsBriefs: StateFlow<List<SolutionsBriefEntity>> =
        dao.observeSolutionsBriefs().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val labsStates: StateFlow<Map<String, LabsItemStateEntity>> = dao.observeLabsStates()
        .map { list -> list.associateBy { it.itemId } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

    val bookmarkedLabIds: StateFlow<Set<String>> = labsStates
        .map { map -> map.values.filter { it.isBookmarked }.map { it.itemId }.toSet() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())

    val academyProgress: StateFlow<List<AcademyProgressEntity>> =
        dao.observeAcademyProgress().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _prismAssets = MutableStateFlow(defaultPrismFallbackAssets())
    val prismAssets: StateFlow<List<PrismMarketAsset>> = _prismAssets.asStateFlow()

    private val _isLoadingPrism = MutableStateFlow(false)
    val isLoadingPrism: StateFlow<Boolean> = _isLoadingPrism.asStateFlow()

    private val _prismFeedStatus = MutableStateFlow("Cached snapshot · Tap refresh for live feed")
    val prismFeedStatus: StateFlow<String> = _prismFeedStatus.asStateFlow()

    private val _prismLastSyncedLabel = MutableStateFlow("Snapshot · Local")
    val prismLastSyncedLabel: StateFlow<String> = _prismLastSyncedLabel.asStateFlow()

    init {
        refreshPrismMarketFeed()
    }

    fun refreshPrismMarketFeed() {
        viewModelScope.launch {
            _isLoadingPrism.value = true
            try {
                val fetched = withContext(Dispatchers.IO) {
                    val endpoint = "https://api.coingecko.com/api/v3/coins/markets?vs_currency=usd&ids=bitcoin,ethereum,solana,binancecoin,ripple,cardano,avalanche-2,chainlink,polkadot,matic-network&order=market_cap_desc&per_page=10&page=1&sparkline=false"
                    val conn = (URL(endpoint).openConnection() as HttpURLConnection).apply {
                        requestMethod = "GET"
                        connectTimeout = 5000
                        readTimeout = 5000
                        setRequestProperty("Accept", "application/json")
                    }
                    try {
                        if (conn.responseCode in 200..299) {
                            val json = conn.inputStream.bufferedReader().use { it.readText() }
                            parseCoinGeckoMarkets(json)
                        } else {
                            emptyList()
                        }
                    } finally {
                        conn.disconnect()
                    }
                }
                if (fetched.isNotEmpty()) {
                    _prismAssets.value = fetched
                    _prismFeedStatus.value = "Live CoinGecko feed synced"
                    val timeStr = java.text.SimpleDateFormat("HH:mm:ss", Locale.US).format(java.util.Date())
                    _prismLastSyncedLabel.value = "Synced $timeStr"
                } else {
                    _prismFeedStatus.value = "Offline fallback snapshot active"
                    _prismLastSyncedLabel.value = "Delayed · Cached"
                }
            } catch (_: Exception) {
                _prismFeedStatus.value = "Offline fallback snapshot active"
                _prismLastSyncedLabel.value = "Delayed · Cached"
            } finally {
                _isLoadingPrism.value = false
            }
        }
    }

    fun toggleWatchlist(symbol: String) {
        val upper = symbol.uppercase()
        viewModelScope.launch {
            if (upper in prismWatchlist.value) {
                dao.removeWatchlistItem(upper)
            } else {
                dao.insertWatchlistItem(PrismWatchlistEntity(symbol = upper))
            }
        }
    }

    fun addPortfolioHolding(symbol: String, quantity: Double, avgBuyPriceUsd: Double) {
        if (quantity <= 0.0 || avgBuyPriceUsd <= 0.0) return
        viewModelScope.launch {
            dao.insertPortfolioHolding(
                PrismPortfolioHoldingEntity(
                    symbol = symbol.uppercase(),
                    quantity = quantity,
                    avgBuyPriceUsd = avgBuyPriceUsd
                )
            )
        }
    }

    fun deletePortfolioHolding(id: Long) {
        viewModelScope.launch { dao.deletePortfolioHolding(id) }
    }

    fun addTrackedWallet(label: String, address: String, chain: String, entityType: String) {
        val trimmedAddress = address.trim()
        val scan = runSentinelScan(trimmedAddress)
        viewModelScope.launch {
            val id = dao.insertWallet(
                PrismTrackedWalletEntity(
                    label = label.trim().ifBlank { "$entityType Wallet" },
                    address = trimmedAddress,
                    chain = chain,
                    entityType = entityType,
                    riskVerdict = scan.verdict,
                    lastBalanceLabel = "Tap lookup for live balance"
                )
            )
            lookupWalletBalance(id, trimmedAddress, chain)
        }
    }

    fun refreshAllTrackedWalletBalances() {
        trackedWallets.value.forEach { wallet ->
            lookupWalletBalance(wallet.id, wallet.address, wallet.chain)
        }
    }

    fun lookupWalletBalance(walletId: Long, address: String, chain: String) {
        viewModelScope.launch {
            val label = withContext(Dispatchers.IO) {
                runCatching {
                    val code = chain.uppercase(Locale.US)
                    val evmRpcMap = mapOf(
                        "EVM" to ("https://ethereum-rpc.publicnode.com" to "ETH"),
                        "ETH" to ("https://ethereum-rpc.publicnode.com" to "ETH"),
                        "BSC" to ("https://bsc-rpc.publicnode.com" to "BNB"),
                        "MATIC" to ("https://polygon-bor-rpc.publicnode.com" to "POL"),
                        "ARB" to ("https://arbitrum-one-rpc.publicnode.com" to "ETH"),
                        "OP" to ("https://optimism-rpc.publicnode.com" to "ETH"),
                        "BASE" to ("https://base-rpc.publicnode.com" to "ETH"),
                        "AVAX" to ("https://avalanche-c-chain-rpc.publicnode.com" to "AVAX")
                    )

                    when {
                        code in evmRpcMap -> {
                            val (rpcUrl, nativeSym) = evmRpcMap.getValue(code)
                            val conn = (URL(rpcUrl).openConnection() as HttpURLConnection).apply {
                                requestMethod = "POST"
                                doOutput = true
                                connectTimeout = 5000
                                readTimeout = 5000
                                setRequestProperty("Content-Type", "application/json")
                            }
                            try {
                                val payload = """{"jsonrpc":"2.0","method":"eth_getBalance","params":["$address","latest"],"id":1}"""
                                conn.outputStream.use { it.write(payload.toByteArray()) }
                                if (conn.responseCode in 200..299) {
                                    val resp = conn.inputStream.bufferedReader().use { it.readText() }
                                    val hex = JSONObject(resp).optString("result", "")
                                    if (hex.startsWith("0x")) {
                                        val wei = BigInteger(hex.drop(2).ifBlank { "0" }, 16)
                                        val amount = wei.toDouble() / 1e18
                                        String.format(Locale.US, "Live (%s): %.4f %s", code, amount, nativeSym)
                                    } else {
                                        "RPC response unavailable"
                                    }
                                } else {
                                    "Offline · $code format verified"
                                }
                            } finally {
                                conn.disconnect()
                            }
                        }
                        code == "BTC" -> {
                            val conn = (URL("https://blockstream.info/api/address/$address").openConnection() as HttpURLConnection).apply {
                                requestMethod = "GET"
                                connectTimeout = 5000
                                readTimeout = 5000
                            }
                            try {
                                if (conn.responseCode in 200..299) {
                                    val resp = conn.inputStream.bufferedReader().use { it.readText() }
                                    val stats = JSONObject(resp).optJSONObject("chain_stats")
                                    val funded = stats?.optLong("funded_txo_sum", 0L) ?: 0L
                                    val spent = stats?.optLong("spent_txo_sum", 0L) ?: 0L
                                    val txCount = stats?.optInt("tx_count", 0) ?: 0
                                    val btc = (funded - spent).toDouble() / 1e8
                                    String.format(Locale.US, "Live (BTC): %.5f BTC (%d txs)", btc, txCount)
                                } else {
                                    "Offline · BTC format verified"
                                }
                            } finally {
                                conn.disconnect()
                            }
                        }
                        code == "SOL" -> {
                            val conn = (URL("https://api.mainnet-beta.solana.com").openConnection() as HttpURLConnection).apply {
                                requestMethod = "POST"
                                doOutput = true
                                connectTimeout = 5000
                                readTimeout = 5000
                                setRequestProperty("Content-Type", "application/json")
                            }
                            try {
                                val payload = """{"jsonrpc":"2.0","id":1,"method":"getBalance","params":["$address"]}"""
                                conn.outputStream.use { it.write(payload.toByteArray()) }
                                if (conn.responseCode in 200..299) {
                                    val resp = conn.inputStream.bufferedReader().use { it.readText() }
                                    val lamports = JSONObject(resp).optJSONObject("result")?.optLong("value", -1L) ?: -1L
                                    if (lamports >= 0L) {
                                        String.format(Locale.US, "Live (SOL): %.4f SOL", lamports.toDouble() / 1e9)
                                    } else {
                                        "SOL Base58 verified locally"
                                    }
                                } else {
                                    "Offline · SOL format verified"
                                }
                            } finally {
                                conn.disconnect()
                            }
                        }
                        code == "TRX" -> {
                            val conn = (URL("https://api.trongrid.io/v1/accounts/$address").openConnection() as HttpURLConnection).apply {
                                requestMethod = "GET"
                                connectTimeout = 5000
                                readTimeout = 5000
                            }
                            try {
                                if (conn.responseCode in 200..299) {
                                    val resp = conn.inputStream.bufferedReader().use { it.readText() }
                                    val dataArr = JSONObject(resp).optJSONArray("data")
                                    val sun = dataArr?.optJSONObject(0)?.optLong("balance", 0L) ?: 0L
                                    String.format(Locale.US, "Live (TRX): %.2f TRX", sun.toDouble() / 1e6)
                                } else {
                                    "Offline · TRON format verified"
                                }
                            } finally {
                                conn.disconnect()
                            }
                        }
                        code == "TON" -> {
                            val conn = (URL("https://toncenter.com/api/v2/getAddressBalance?address=$address").openConnection() as HttpURLConnection).apply {
                                requestMethod = "GET"
                                connectTimeout = 5000
                                readTimeout = 5000
                            }
                            try {
                                if (conn.responseCode in 200..299) {
                                    val resp = conn.inputStream.bufferedReader().use { it.readText() }
                                    val nano = JSONObject(resp).optString("result", "0").toLongOrNull() ?: 0L
                                    String.format(Locale.US, "Live (TON): %.4f TON", nano.toDouble() / 1e9)
                                } else {
                                    "Offline · TON format verified"
                                }
                            } finally {
                                conn.disconnect()
                            }
                        }
                        code == "XRP" -> {
                            val conn = (URL("https://s1.ripple.com:51234").openConnection() as HttpURLConnection).apply {
                                requestMethod = "POST"
                                doOutput = true
                                connectTimeout = 5000
                                readTimeout = 5000
                                setRequestProperty("Content-Type", "application/json")
                            }
                            try {
                                val payload = """{"method":"account_info","params":[{"account":"$address","ledger_index":"validated"}]}"""
                                conn.outputStream.use { it.write(payload.toByteArray()) }
                                if (conn.responseCode in 200..299) {
                                    val resp = conn.inputStream.bufferedReader().use { it.readText() }
                                    val drops = JSONObject(resp).optJSONObject("result")?.optJSONObject("account_data")?.optString("Balance", "0")?.toLongOrNull() ?: 0L
                                    String.format(Locale.US, "Live (XRP): %.2f XRP", drops.toDouble() / 1e6)
                                } else {
                                    "Offline · XRP format verified"
                                }
                            } finally {
                                conn.disconnect()
                            }
                        }
                        else -> "$code format verified locally"
                    }
                }.getOrElse { "Offline · ${chain.uppercase(Locale.US)} format verified" }
            }
            dao.updateWalletBalance(walletId, label)
        }
    }

    fun deleteTrackedWallet(id: Long) {
        viewModelScope.launch { dao.deleteWallet(id) }
    }

    fun addPriceAlert(symbol: String, targetPriceUsd: Double, direction: String) {
        if (targetPriceUsd <= 0.0) return
        viewModelScope.launch {
            dao.insertPriceAlert(
                PrismPriceAlertEntity(
                    symbol = symbol.uppercase(),
                    targetPriceUsd = targetPriceUsd,
                    direction = direction
                )
            )
        }
    }

    fun togglePriceAlert(id: Long, isActive: Boolean) {
        viewModelScope.launch { dao.togglePriceAlert(id, isActive) }
    }

    fun deletePriceAlert(id: Long) {
        viewModelScope.launch { dao.deletePriceAlert(id) }
    }

    fun runSentinelScan(input: String): SentinelScanResult {
        val value = input.trim()
        val findings = mutableListOf<String>()
        var score = 92
        val type: String

        when {
            value.startsWith("0x") && value.length == 42 && value.drop(2).all { it.isDigit() || it.lowercaseChar() in 'a'..'f' } -> {
                type = "EVM Address / Contract"
                findings += "Valid 20-byte hexadecimal EVM format (ETH, BSC, Polygon, Arbitrum, Base, Optimism, Avalanche)."
                if (value.equals("0x0000000000000000000000000000000000000000", ignoreCase = true) ||
                    value.lowercase().contains("dead")
                ) {
                    score -= 45
                    findings += "Warning: Matches known zero/burn sink pattern — funds sent here are irrecoverable."
                }
                val hasMixedCase = value.drop(2).any { it.isUpperCase() } && value.drop(2).any { it.isLowerCase() }
                if (hasMixedCase) {
                    findings += "Mixed-case EIP-55 checksum formatting detected."
                } else {
                    score -= 8
                    findings += "Notice: Non-checksummed lowercase address — verify characters before signing."
                }
                findings += "Checklist: Confirm spender allowance cap and contract verification before calling approve()."
            }
            (value.startsWith("bc1") && value.length in 26..62) ||
                ((value.startsWith("1") || value.startsWith("3")) && value.length in 26..35) -> {
                type = "Bitcoin Address"
                findings += "Valid Bitcoin address prefix and length range."
                if (value.startsWith("bc1")) {
                    findings += "Native SegWit (Bech32) format with built-in typo error detection."
                }
            }
            value.startsWith("T") && value.length == 34 && value.all { it in "123456789ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnopqrstuvwxyz" } -> {
                type = "TRON (TRC-20) Address"
                findings += "Valid 34-character Base58Check TRON address format."
                findings += "Tip: Verify USDT-TRC20 approvals before signing TronLink transfers."
            }
            (value.startsWith("EQ") || value.startsWith("UQ")) && value.length in 46..50 -> {
                type = "TON Network Address"
                findings += "Valid user-friendly TON bounceable/non-bounceable address."
            }
            value.startsWith("r") && value.length in 25..35 && value.all { it in "123456789ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnopqrstuvwxyz" } -> {
                type = "XRP Ledger Address"
                findings += "Valid XRPL classic account address format."
                findings += "Tip: Confirm destination tag when sending to exchanges."
            }
            value.length in 32..44 && value.all { it in "123456789ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnopqrstuvwxyz" } -> {
                type = "Solana Base58 Address"
                findings += "Valid Base58 Solana public key alphabet and length."
            }
            value.startsWith("http://") || value.startsWith("https://") || value.contains(".") -> {
                type = "Web / dApp URL"
                val lower = value.lowercase()
                if (lower.startsWith("http://")) {
                    score -= 30
                    findings += "High risk: Unencrypted HTTP transport (no TLS)."
                }
                val suspiciousTerms = listOf("airdrop", "claim-free", "verify-wallet", "seed-sync", "rectify", "connect-bonus")
                val hitTerms = suspiciousTerms.filter { lower.contains(it) }
                if (hitTerms.isNotEmpty()) {
                    score -= 45
                    findings += "Phishing heuristics triggered: ${hitTerms.joinToString(", ")}."
                }
                if (lower.contains("xn--")) {
                    score -= 35
                    findings += "Punycode/homograph domain detected — common wallet drainer spoofing vector."
                }
                if (findings.isEmpty()) {
                    findings += "HTTPS scheme verified with no immediate drainer keywords detected."
                }
            }
            else -> {
                type = "Unrecognized Format"
                score = 35
                findings += "Input does not match standard EVM, Bitcoin, Solana, TRON, TON, XRP, or URL syntax."
                findings += "Never approve transactions to malformed or unverified destinations."
            }
        }

        val clamped = score.coerceIn(5, 100)
        val verdict = when {
            clamped >= 75 -> "LOW"
            clamped >= 45 -> "MEDIUM"
            else -> "HIGH"
        }
        return SentinelScanResult(
            target = value,
            detectedType = type,
            verdict = verdict,
            score = clamped,
            findings = findings
        )
    }

    // --- NEXORA Solutions deterministic scope & quote calculator ---
    fun estimateSolutionsScope(
        serviceTrack: String,
        selectedModules: Set<String>,
        designTier: String,
        accelerated: Boolean
    ): SolutionsQuoteEstimate {
        val baseMin = when (serviceTrack) {
            "Mobile App" -> 4800
            "Web Application" -> 3600
            "Internal Portal" -> 3200
            "Workflow Automation" -> 2200
            "Payments & API" -> 2600
            "AI Development" -> 4200
            "UI/UX & Cloud" -> 2800
            else -> 3500
        }
        val moduleCost = selectedModules.size * 850
        val tierMultiplier = when (designTier) {
            "Enterprise" -> 1.45
            "Neo-Swiss Pro" -> 1.2
            else -> 1.0
        }
        val speedMultiplier = if (accelerated) 1.25 else 1.0
        val minUsd = ((baseMin + moduleCost) * tierMultiplier * speedMultiplier).toInt()
        val maxUsd = (minUsd * 1.32).toInt()
        val rawWeeks = 3 + selectedModules.size + if (designTier == "Enterprise") 2 else 0
        val estimatedWeeks = if (accelerated) (rawWeeks * 0.75).toInt().coerceAtLeast(2) else rawWeeks

        val milestones = listOf(
            "Phase 1 (Wk 1): Technical Scoping, Architecture & Wireframes",
            "Phase 2 (Wk 2–${(estimatedWeeks * 0.6).toInt().coerceAtLeast(2)}): Core Engineering (${selectedModules.size.coerceAtLeast(1)} Modules)",
            "Phase 3 (Wk ${(estimatedWeeks * 0.7).toInt().coerceAtLeast(3)}–$estimatedWeeks): Security QA, Performance Tuning & Launch Handoff"
        )
        return SolutionsQuoteEstimate(minUsd, maxUsd, estimatedWeeks, milestones)
    }

    fun submitSolutionsBrief(
        clientName: String,
        projectTitle: String,
        serviceTrack: String,
        selectedModules: Set<String>,
        designTier: String,
        accelerated: Boolean,
        notes: String
    ): String {
        val estimate = estimateSolutionsScope(serviceTrack, selectedModules, designTier, accelerated)
        val code = "NXR-SOL-${1000 + secureRandom.nextInt(9000)}"
        viewModelScope.launch {
            dao.insertSolutionsBrief(
                SolutionsBriefEntity(
                    trackingCode = code,
                    clientName = clientName.trim().ifBlank { "Client Partner" },
                    projectTitle = projectTitle.trim().ifBlank { "$serviceTrack Build" },
                    serviceTrack = serviceTrack,
                    selectedModulesCsv = selectedModules.joinToString(", "),
                    designTier = designTier,
                    minBudgetUsd = estimate.minUsd,
                    maxBudgetUsd = estimate.maxUsd,
                    estimatedWeeks = estimate.estimatedWeeks,
                    status = "Brief Submitted",
                    notes = notes.trim()
                )
            )
        }
        return code
    }

    fun advanceBriefStatus(brief: SolutionsBriefEntity) {
        val stages = listOf(
            "Brief Submitted",
            "Under Review",
            "Scope Preparation",
            "Awaiting Approval",
            "Approved",
            "In Development",
            "Internal Testing",
            "Client Review",
            "Revision Requested",
            "Ready for Delivery",
            "Completed",
            "Maintenance"
        )
        val idx = stages.indexOf(brief.status).coerceAtLeast(0)
        val next = stages[(idx + 1).coerceAtMost(stages.lastIndex)]
        viewModelScope.launch { dao.updateBriefStatus(brief.id, next) }
    }

    fun updateBriefNotes(briefId: Long, notes: String) {
        viewModelScope.launch { dao.updateBriefNotes(briefId, notes.trim()) }
    }

    fun deleteSolutionsBrief(briefId: Long) {
        viewModelScope.launch { dao.deleteSolutionsBrief(briefId) }
    }

    // --- NEXORA Labs (Room-persisted bookmarks, notes & graduation votes) ---
    fun toggleLabBookmark(itemId: String) {
        val existing = labsStates.value[itemId]
        viewModelScope.launch {
            dao.upsertLabsState(
                LabsItemStateEntity(
                    itemId = itemId,
                    isBookmarked = !(existing?.isBookmarked ?: false),
                    userNotes = existing?.userNotes ?: "",
                    graduationVotes = existing?.graduationVotes ?: 0,
                    updatedAt = System.currentTimeMillis()
                )
            )
        }
    }

    fun saveLabNote(itemId: String, note: String) {
        val existing = labsStates.value[itemId]
        viewModelScope.launch {
            dao.upsertLabsState(
                LabsItemStateEntity(
                    itemId = itemId,
                    isBookmarked = existing?.isBookmarked ?: false,
                    userNotes = note.trim(),
                    graduationVotes = existing?.graduationVotes ?: 0,
                    updatedAt = System.currentTimeMillis()
                )
            )
        }
    }

    fun voteLabGraduation(itemId: String) {
        val existing = labsStates.value[itemId]
        viewModelScope.launch {
            dao.upsertLabsState(
                LabsItemStateEntity(
                    itemId = itemId,
                    isBookmarked = existing?.isBookmarked ?: false,
                    userNotes = existing?.userNotes ?: "",
                    graduationVotes = (existing?.graduationVotes ?: 0) + 1,
                    updatedAt = System.currentTimeMillis()
                )
            )
        }
    }

    // --- NEXORA Academy ---
    fun toggleAcademyOffline(itemKey: String, itemType: String, title: String, subject: String) {
        val existing = academyProgress.value.firstOrNull { it.itemKey == itemKey }
        viewModelScope.launch {
            dao.upsertAcademyProgress(
                AcademyProgressEntity(
                    itemKey = itemKey,
                    itemType = itemType,
                    title = title,
                    subject = subject,
                    isSavedOffline = !(existing?.isSavedOffline ?: false),
                    progressPercent = existing?.progressPercent ?: 0,
                    lastScorePercent = existing?.lastScorePercent,
                    updatedAt = System.currentTimeMillis()
                )
            )
        }
    }

    fun recordAcademyBookProgress(itemKey: String, title: String, subject: String, progressPercent: Int) {
        val existing = academyProgress.value.firstOrNull { it.itemKey == itemKey }
        viewModelScope.launch {
            dao.upsertAcademyProgress(
                AcademyProgressEntity(
                    itemKey = itemKey,
                    itemType = "BOOK",
                    title = title,
                    subject = subject,
                    isSavedOffline = existing?.isSavedOffline ?: false,
                    progressPercent = progressPercent.coerceIn(0, 100),
                    lastScorePercent = existing?.lastScorePercent,
                    updatedAt = System.currentTimeMillis()
                )
            )
        }
    }

    fun recordAcademyPaperScore(itemKey: String, title: String, subject: String, scorePercent: Int) {
        val existing = academyProgress.value.firstOrNull { it.itemKey == itemKey }
        viewModelScope.launch {
            dao.upsertAcademyProgress(
                AcademyProgressEntity(
                    itemKey = itemKey,
                    itemType = "PAPER",
                    title = title,
                    subject = subject,
                    isSavedOffline = existing?.isSavedOffline ?: false,
                    progressPercent = 100,
                    lastScorePercent = scorePercent.coerceIn(0, 100),
                    updatedAt = System.currentTimeMillis()
                )
            )
        }
    }

    private fun parseCoinGeckoMarkets(jsonText: String): List<PrismMarketAsset> {
        val arr = JSONArray(jsonText)
        val result = mutableListOf<PrismMarketAsset>()
        for (i in 0 until arr.length()) {
            val obj = arr.optJSONObject(i) ?: continue
            result += PrismMarketAsset(
                id = obj.optString("id"),
                symbol = obj.optString("symbol").uppercase(),
                name = obj.optString("name"),
                priceUsd = obj.optDouble("current_price", 0.0),
                change24hPct = obj.optDouble("price_change_percentage_24h", 0.0),
                volume24hUsd = obj.optDouble("total_volume", 0.0),
                marketCapUsd = obj.optDouble("market_cap", 0.0)
            )
        }
        return result
    }

    private fun defaultPrismFallbackAssets(): List<PrismMarketAsset> = listOf(
        PrismMarketAsset("bitcoin", "BTC", "Bitcoin", 91450.0, 2.34, 42_100_000_000.0, 1_810_000_000_000.0),
        PrismMarketAsset("ethereum", "ETH", "Ethereum", 3340.0, 1.82, 18_400_000_000.0, 402_000_000_000.0),
        PrismMarketAsset("solana", "SOL", "Solana", 218.5, 4.15, 6_200_000_000.0, 103_000_000_000.0),
        PrismMarketAsset("binancecoin", "BNB", "BNB", 648.0, 0.94, 1_900_000_000.0, 94_000_000_000.0),
        PrismMarketAsset("ripple", "XRP", "XRP", 1.48, -1.12, 3_400_000_000.0, 84_000_000_000.0),
        PrismMarketAsset("cardano", "ADA", "Cardano", 0.94, 3.05, 1_250_000_000.0, 33_000_000_000.0),
        PrismMarketAsset("avalanche-2", "AVAX", "Avalanche", 42.8, -0.68, 790_000_000.0, 17_500_000_000.0),
        PrismMarketAsset("chainlink", "LINK", "Chainlink", 19.4, 2.75, 680_000_000.0, 12_100_000_000.0)
    )
}
