package com.example.ui.screens.agent

import android.widget.Toast
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.CurrencyExchange
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.ShowChart
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.TrendingDown
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.ViewAgenda
import androidx.compose.material.icons.rounded.ViewHeadline
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.prism.ActivityEventType
import com.example.prism.NexoraPrismDeskEngine
import com.example.prism.NexoraPrismDeskStore
import com.example.prism.NexoraPrismTerminalEngine
import com.example.prism.PrismCategory
import com.example.prism.PrismDensity
import com.example.prism.PrismPersistedState
import com.example.prism.PrismPortfolioHolding
import com.example.prism.PrismPriceAlert
import com.example.prism.PrismProvenanceInfo
import com.example.prism.PrismSavedCase
import com.example.prism.PrismSavedRoom
import com.example.prism.PrismTokenAsset
import com.example.prism.PrismWorkspaceTab
import com.example.quicktools.QuickToolsEngine
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.NexarvisBg
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.io.File
import java.util.Locale
import java.util.UUID

@Composable
fun NexoraPrismDeskModule(
    onAnalyzeWithAgent: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val store = remember(context) {
        NexoraPrismDeskStore(File(context.filesDir, "nexora_prism_desk_state.json"))
    }
    var persisted by remember { mutableStateOf(store.load()) }
    var snapshot by remember { mutableStateOf(NexoraPrismDeskEngine.fallbackSnapshot()) }
    var isRefreshing by remember { mutableStateOf(false) }
    var fetchedAtMs by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var nowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }

    var isLightTerminal by remember { mutableStateOf(false) }
    val palette = rememberPrismTerminalPalette(isLightTerminal)

    var activeTab by remember { mutableStateOf(PrismWorkspaceTab.HOME) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf(PrismCategory.ALL) }
    var density by remember { mutableStateOf(PrismDensity.COMFORTABLE) }

    var activeToken by remember { mutableStateOf<PrismTokenAsset?>(null) }
    var walletDeepLinkAddress by remember { mutableStateOf("") }
    var sentinelDeepLinkAddress by remember { mutableStateOf("") }

    var showWalletDialog by remember { mutableStateOf(false) }
    var showThreatDialog by remember { mutableStateOf(false) }
    var showSavedCasesDialog by remember { mutableStateOf(false) }
    var showAlertsDialog by remember { mutableStateOf(false) }

    // Converter state
    var convAmount by remember { mutableStateOf("1") }
    var convFrom by remember { mutableStateOf("BTC") }
    var convTo by remember { mutableStateOf("INR") }

    fun persist(next: PrismPersistedState) {
        persisted = next
        store.save(next)
    }

    fun addCase(title: String, target: String, note: String, score: Int) {
        val existing = persisted.savedCases.any { it.symbolOrTarget.equals(target, ignoreCase = true) }
        val updated = if (existing) {
            persisted.savedCases.filterNot { it.symbolOrTarget.equals(target, ignoreCase = true) }
        } else {
            listOf(
                PrismSavedCase(
                    id = UUID.randomUUID().toString(),
                    title = title,
                    symbolOrTarget = target,
                    note = note,
                    prismScore = score,
                    savedAtMs = System.currentTimeMillis()
                )
            ) + persisted.savedCases
        }
        persist(persisted.copy(savedCases = updated))
    }

    fun toggleWatchlist(symbol: String) {
        val sym = symbol.uppercase(Locale.US)
        val exists = persisted.watchlistSymbols.any { it.equals(sym, ignoreCase = true) }
        val updated = if (exists) {
            persisted.watchlistSymbols.filterNot { it.equals(sym, ignoreCase = true) }
        } else {
            listOf(sym) + persisted.watchlistSymbols
        }
        persist(persisted.copy(watchlistSymbols = updated))
    }

    fun refreshMarketData() {
        if (isRefreshing) return
        isRefreshing = true
        scope.launch {
            snapshot = NexoraPrismDeskEngine.fetchLiveMarketSnapshot()
            fetchedAtMs = System.currentTimeMillis()
            isRefreshing = false
        }
    }

    // Initial live fetch + auto-refresh every 90s
    LaunchedEffect(Unit) {
        refreshMarketData()
        while (true) {
            delay(90_000L)
            refreshMarketData()
        }
    }

    // Live 1s reading-age ticker for Provenance-First UI
    LaunchedEffect(Unit) {
        while (true) {
            delay(1_000L)
            nowMs = System.currentTimeMillis()
        }
    }

    val pulseTransition = rememberInfiniteTransition(label = "prism_live_pulse")
    val pulseAlpha by pulseTransition.animateFloat(
        initialValue = 0.4f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "prism_pulse_alpha"
    )

    val filteredAssets = remember(snapshot.assets, selectedCategory, searchQuery) {
        val q = searchQuery.trim().lowercase(Locale.US)
        snapshot.assets.filter { asset ->
            val catMatch = selectedCategory == PrismCategory.ALL || asset.category == selectedCategory
            val qMatch = q.isEmpty() ||
                asset.symbol.lowercase(Locale.US).contains(q) ||
                asset.name.lowercase(Locale.US).contains(q) ||
                asset.category.label.lowercase(Locale.US).contains(q)
            catMatch && qMatch
        }
    }

    val matchedEntities = remember(searchQuery) {
        val q = searchQuery.trim().lowercase(Locale.US)
        if (q.length < 2) emptyList()
        else NexoraPrismTerminalEngine.LABELED_ENTITIES.filter {
            it.name.lowercase(Locale.US).contains(q) ||
                it.entityType.lowercase(Locale.US).contains(q) ||
                it.primaryAddress.lowercase(Locale.US).contains(q)
        }
    }

    val provenance = remember(snapshot.isLive, fetchedAtMs) {
        PrismProvenanceInfo(
            provider = if (snapshot.isLive) "CoinGecko" else "Cached Baseline",
            fetchedAtMs = fetchedAtMs,
            invalidationSignal = "Invalidated if spot price deviates >1.5%, volume feed pauses, or reading age exceeds 90s without refresh."
        )
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(palette.bg)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 10.dp)
            .testTag("nexora_prism_desk_module"),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 1. Header Banner: NEXORA PRISM Terminal + Light/Dark Toggle + Live Refresh + Provenance Pill
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = palette.surface),
            border = BorderStroke(
                1.dp,
                Brush.linearGradient(
                    listOf(
                        palette.accentPrimary.copy(alpha = 0.55f),
                        palette.accentCyan.copy(alpha = 0.5f),
                        palette.accentViolet.copy(alpha = 0.45f)
                    )
                )
            )
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(11.dp))
                                .background(Brush.linearGradient(listOf(palette.accentPrimary, palette.accentCyan))),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.ShowChart, contentDescription = null, tint = Color.White, modifier = Modifier.size(21.dp))
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "NEXORA PRISM",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = palette.textPrimary,
                                letterSpacing = 0.5.sp
                            )
                            Text(
                                text = "Crypto Market Research & Intelligence Terminal",
                                fontSize = 10.5.sp,
                                color = palette.accentCyan,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = { isLightTerminal = !isLightTerminal },
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(palette.surfaceElevated)
                                .testTag("prism_theme_toggle_button")
                        ) {
                            Icon(
                                imageVector = if (isLightTerminal) Icons.Rounded.DarkMode else Icons.Rounded.LightMode,
                                contentDescription = "Toggle Light or Dark Terminal Theme",
                                tint = palette.accentViolet,
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        IconButton(
                            onClick = { refreshMarketData() },
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(palette.surfaceElevated)
                                .testTag("prism_refresh_button")
                        ) {
                            if (isRefreshing) {
                                CircularProgressIndicator(modifier = Modifier.size(16.dp), color = palette.accentCyan, strokeWidth = 2.dp)
                            } else {
                                Icon(Icons.Rounded.Refresh, contentDescription = "Refresh live market data", tint = palette.accentCyan, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val statusColor = if (snapshot.isLive) palette.success else palette.warning
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(statusColor.copy(alpha = 0.14f))
                            .border(1.dp, statusColor.copy(alpha = 0.4f), RoundedCornerShape(999.dp))
                            .padding(horizontal = 9.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .alpha(pulseAlpha)
                                .clip(CircleShape)
                                .background(statusColor)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (snapshot.isLive) "Live Feed" else "Offline Cache",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = statusColor
                        )
                    }

                    PrismProvenancePill(
                        provenance = provenance,
                        nowMs = nowMs,
                        palette = palette
                    )
                }
            }
        }

        // 2. Scrollable 9-Workspace Terminal Sub-Navigation Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .testTag("prism_9_workspace_nav"),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            PrismWorkspaceTab.entries.forEach { tab ->
                val selected = activeTab == tab
                val selectedBg = when (tab) {
                    PrismWorkspaceTab.SENTINEL -> palette.accentViolet
                    PrismWorkspaceTab.LIVE_ACTIVITY -> palette.success
                    else -> palette.accentPrimary
                }
                FilterChip(
                    selected = selected,
                    onClick = { activeTab = tab },
                    label = {
                        Text(
                            text = tab.label,
                            fontSize = 11.5.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = selectedBg,
                        selectedLabelColor = Color.White,
                        containerColor = palette.surface,
                        labelColor = palette.textSecondary
                    ),
                    modifier = Modifier.testTag("prism_tab_${tab.id}")
                )
            }
        }

        // 3. Smooth Animated Workspace Switcher (All 9 Workspaces)
        AnimatedContent(
            targetState = activeTab,
            transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(120)) },
            label = "prism_workspace_transition"
        ) { currentTab ->
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                when (currentTab) {
                    PrismWorkspaceTab.HOME -> {
                        // Universal Lookup (Tokens, Categories, Entities, or 0x/Solana Address)
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            placeholder = { Text("Search BTC, AI, Binance, or paste 0x / Solana address...", fontSize = 12.sp) },
                            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = palette.accentCyan, modifier = Modifier.size(18.dp)) },
                            trailingIcon = {
                                if (NexoraPrismDeskEngine.isWalletAddressQuery(searchQuery)) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.padding(end = 6.dp)) {
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = palette.accentPrimary,
                                            modifier = Modifier.clickable {
                                                walletDeepLinkAddress = searchQuery.trim()
                                                activeTab = PrismWorkspaceTab.WALLETS_ENTITIES
                                            }
                                        ) {
                                            Text("Wallet", fontSize = 10.5.sp, fontWeight = FontWeight.Bold, color = Color.White, modifier = Modifier.padding(horizontal = 7.dp, vertical = 5.dp))
                                        }
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = palette.accentViolet,
                                            modifier = Modifier.clickable {
                                                sentinelDeepLinkAddress = searchQuery.trim()
                                                activeTab = PrismWorkspaceTab.SENTINEL
                                            }
                                        ) {
                                            Text("Sentinel", fontSize = 10.5.sp, fontWeight = FontWeight.Bold, color = Color.White, modifier = Modifier.padding(horizontal = 7.dp, vertical = 5.dp))
                                        }
                                    }
                                }
                            },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("prism_universal_lookup_input"),
                            shape = RoundedCornerShape(14.dp),
                            colors = prismThemedFieldColors(palette)
                        )

                        // Quick entity matches inside universal lookup
                        if (matchedEntities.isNotEmpty()) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = palette.surface,
                                border = BorderStroke(1.dp, palette.accentCyan.copy(alpha = 0.4f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text("MATCHING LABELED ENTITIES", fontSize = 9.5.sp, fontWeight = FontWeight.Bold, color = palette.accentCyan)
                                    matchedEntities.take(3).forEach { ent ->
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable {
                                                    walletDeepLinkAddress = ent.primaryAddress
                                                    activeTab = PrismWorkspaceTab.WALLETS_ENTITIES
                                                }
                                                .padding(vertical = 3.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text("${ent.name} (${ent.entityType})", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = palette.textPrimary)
                                            Text("Inspect →", fontSize = 11.sp, color = palette.accentCyan, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }

                        // Quick Action Pills
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            PrismQuickActionPill(
                                icon = Icons.Rounded.AccountBalanceWallet,
                                label = "Wallets & Entities",
                                accent = palette.accentCyan,
                                palette = palette,
                                onClick = { activeTab = PrismWorkspaceTab.WALLETS_ENTITIES },
                                testTag = "prism_pill_wallet"
                            )
                            PrismQuickActionPill(
                                icon = Icons.Rounded.Security,
                                label = "Sentinel Threat Scan",
                                accent = palette.accentViolet,
                                palette = palette,
                                onClick = { activeTab = PrismWorkspaceTab.SENTINEL },
                                testTag = "prism_pill_threat"
                            )
                            PrismQuickActionPill(
                                icon = Icons.Rounded.Bookmark,
                                label = "Investigations (${persisted.savedCases.size})",
                                accent = palette.accentPrimary,
                                palette = palette,
                                onClick = { activeTab = PrismWorkspaceTab.INVESTIGATIONS },
                                testTag = "prism_pill_cases"
                            )
                            PrismQuickActionPill(
                                icon = Icons.Rounded.NotificationsActive,
                                label = "Watch & Alerts (${persisted.priceAlerts.size})",
                                accent = palette.success,
                                palette = palette,
                                onClick = { activeTab = PrismWorkspaceTab.PORTFOLIO_WATCH },
                                testTag = "prism_pill_alerts"
                            )
                        }

                        // 3 KPI Cards
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            PrismKpiCard(
                                label = "Ranked Assets",
                                value = "${snapshot.totalAssets}",
                                subtext = "Source verified",
                                accent = palette.accentPrimary,
                                palette = palette,
                                modifier = Modifier.weight(1f)
                            )
                            PrismKpiCard(
                                label = "Market Breadth",
                                value = "${snapshot.upBreadthPct}% Up",
                                subtext = "${snapshot.downBreadthPct}% Down",
                                accent = if (snapshot.upBreadthPct >= 50) palette.success else palette.error,
                                palette = palette,
                                modifier = Modifier.weight(1f)
                            )
                            PrismKpiCard(
                                label = "24h Volume",
                                value = NexoraPrismDeskEngine.formatCompactUsd(snapshot.totalVolume24hUsd),
                                subtext = "Aggregated spot",
                                accent = palette.accentCyan,
                                palette = palette,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        // Top Gainer / Loser / High Turnover Pills
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            snapshot.topGainer?.let { gainer ->
                                PrismMoverPill(
                                    icon = Icons.Rounded.TrendingUp,
                                    title = "Top Gainer (24h)",
                                    detail = "${gainer.symbol} +${String.format(Locale.US, "%.1f%%", gainer.change24hPct)}",
                                    color = palette.success,
                                    palette = palette,
                                    onClick = { activeToken = gainer }
                                )
                            }
                            snapshot.topLoser?.let { loser ->
                                PrismMoverPill(
                                    icon = Icons.Rounded.TrendingDown,
                                    title = "Top Loser (24h)",
                                    detail = "${loser.symbol} ${String.format(Locale.US, "%.1f%%", loser.change24hPct)}",
                                    color = palette.error,
                                    palette = palette,
                                    onClick = { activeToken = loser }
                                )
                            }
                            snapshot.highestTurnover?.let { active ->
                                PrismMoverPill(
                                    icon = Icons.Rounded.ShowChart,
                                    title = "High Turnover",
                                    detail = "${active.symbol} ${String.format(Locale.US, "%.1f%%", active.turnover24hPct)} vol/cap",
                                    color = palette.warning,
                                    palette = palette,
                                    onClick = { activeToken = active }
                                )
                            }
                        }

                        // Instant Crypto & Fiat Converter (USD, INR, EUR, GBP, JPY + Crypto)
                        PrismInstantConverterWidget(
                            amountInput = convAmount,
                            onAmountChange = { convAmount = it },
                            fromCode = convFrom,
                            toCode = convTo,
                            onSelectFrom = { convFrom = it },
                            onSelectTo = { convTo = it },
                            onSwap = {
                                val tmp = convFrom
                                convFrom = convTo
                                convTo = tmp
                            },
                            assets = snapshot.assets,
                            fxRatesPerUsd = snapshot.fxRatesPerUsd,
                            palette = palette
                        )

                        // Preview Top Ranked Assets right on Home (tap any or open full Markets Board)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Top Ranked Markets", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = palette.textPrimary)
                            Text(
                                "Open Full Board →",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = palette.accentCyan,
                                modifier = Modifier.clickable { activeTab = PrismWorkspaceTab.MARKETS }
                            )
                        }
                        if (isRefreshing) {
                            PrismShimmerLoadingRows(palette = palette, count = 3)
                        } else {
                            filteredAssets.take(6).forEach { asset ->
                                PrismMarketRowCard(
                                    asset = asset,
                                    compact = false,
                                    palette = palette,
                                    onClick = { activeToken = asset }
                                )
                            }
                        }
                    }

                    PrismWorkspaceTab.MARKETS -> {
                        // Category Chips + Density Toggle
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier
                                    .weight(1f)
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                PrismCategory.entries.forEach { cat ->
                                    FilterChip(
                                        selected = selectedCategory == cat,
                                        onClick = { selectedCategory = cat },
                                        label = { Text(cat.label, fontSize = 11.sp, fontWeight = FontWeight.SemiBold) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = palette.accentPrimary,
                                            selectedLabelColor = Color.White,
                                            containerColor = palette.surface,
                                            labelColor = palette.textSecondary
                                        )
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                            IconButton(
                                onClick = {
                                    density = if (density == PrismDensity.COMFORTABLE) PrismDensity.COMPACT else PrismDensity.COMFORTABLE
                                },
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(palette.surfaceElevated)
                                    .border(1.dp, palette.border, RoundedCornerShape(10.dp))
                                    .testTag("prism_density_toggle")
                            ) {
                                Icon(
                                    imageVector = if (density == PrismDensity.COMFORTABLE) Icons.Rounded.ViewAgenda else Icons.Rounded.ViewHeadline,
                                    contentDescription = "Toggle board density",
                                    tint = palette.accentCyan,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }

                        if (isRefreshing) {
                            PrismShimmerLoadingRows(palette = palette, count = 5)
                        } else {
                            Column(verticalArrangement = Arrangement.spacedBy(if (density == PrismDensity.COMPACT) 6.dp else 10.dp)) {
                                filteredAssets.forEach { asset ->
                                    PrismMarketRowCard(
                                        asset = asset,
                                        compact = density == PrismDensity.COMPACT,
                                        palette = palette,
                                        onClick = { activeToken = asset }
                                    )
                                }
                            }
                        }
                    }

                    PrismWorkspaceTab.SCREENER -> {
                        PrismScreenerWorkspace(
                            assets = snapshot.assets,
                            palette = palette,
                            onSelectToken = { activeToken = it }
                        )
                    }

                    PrismWorkspaceTab.SENTINEL -> {
                        NexoraSentinelWorkspace(
                            initialAddress = sentinelDeepLinkAddress.ifBlank {
                                if (NexoraPrismDeskEngine.isWalletAddressQuery(searchQuery)) searchQuery else ""
                            },
                            onSaveToInvestigationCase = { title, target, note, score ->
                                addCase(title, target, note, score)
                                Toast.makeText(context, "Saved to Investigations", Toast.LENGTH_SHORT).show()
                            },
                            onSetRiskAlert = { symbolLabel, note ->
                                val next = PrismPriceAlert(
                                    id = UUID.randomUUID().toString(),
                                    symbol = "RISK:$symbolLabel",
                                    targetPriceUsd = 0.0,
                                    direction = "RISK_WATCH",
                                    note = note
                                )
                                persist(persisted.copy(priceAlerts = listOf(next) + persisted.priceAlerts))
                                Toast.makeText(context, "Risk Alert set: $note", Toast.LENGTH_SHORT).show()
                            },
                            onAskAgentToExplain = { prompt -> onAnalyzeWithAgent(prompt) }
                        )
                    }

                    PrismWorkspaceTab.WALLETS_ENTITIES -> {
                        PrismWalletsEntitiesWorkspace(
                            initialAddress = walletDeepLinkAddress,
                            assets = snapshot.assets,
                            palette = palette,
                            onSendToSentinel = { addr ->
                                sentinelDeepLinkAddress = addr
                                activeTab = PrismWorkspaceTab.SENTINEL
                            },
                            onPinToInvestigation = { title, target, note, score ->
                                addCase(title, target, note, score)
                                Toast.makeText(context, "Pinned to Investigations", Toast.LENGTH_SHORT).show()
                            }
                        )
                    }

                    PrismWorkspaceTab.LIVE_ACTIVITY -> {
                        PrismLiveActivityWorkspace(
                            snapshot = snapshot,
                            pulseAlpha = pulseAlpha,
                            palette = palette,
                            onOpenEventTarget = { ev ->
                                when (ev.type) {
                                    ActivityEventType.SENTINEL_FLAG -> {
                                        sentinelDeepLinkAddress = ev.targetTokenOrAddress
                                        activeTab = PrismWorkspaceTab.SENTINEL
                                    }
                                    ActivityEventType.WHALE -> {
                                        walletDeepLinkAddress = ev.targetTokenOrAddress
                                        activeTab = PrismWorkspaceTab.WALLETS_ENTITIES
                                    }
                                    else -> {
                                        val token = snapshot.assets.firstOrNull {
                                            it.symbol.equals(ev.targetTokenOrAddress, ignoreCase = true)
                                        }
                                        if (token != null) activeToken = token
                                    }
                                }
                            }
                        )
                    }

                    PrismWorkspaceTab.INVESTIGATIONS -> {
                        PrismInvestigationsRoomsReportsWorkspace(
                            persisted = persisted,
                            snapshot = snapshot,
                            palette = palette,
                            onSwitchRoom = { roomId ->
                                persist(persisted.copy(activeRoomId = roomId))
                            },
                            onCreateRoom = { name, desc ->
                                val room = PrismSavedRoom(
                                    id = "room_${UUID.randomUUID().toString().take(8)}",
                                    name = name,
                                    description = desc
                                )
                                persist(
                                    persisted.copy(
                                        savedRooms = persisted.savedRooms + room,
                                        activeRoomId = room.id
                                    )
                                )
                            },
                            onAddCaseNote = { title, target, note ->
                                addCase(title, target, note, 80)
                                Toast.makeText(context, "Evidence pinned", Toast.LENGTH_SHORT).show()
                            },
                            onDeleteCase = { id ->
                                persist(persisted.copy(savedCases = persisted.savedCases.filterNot { it.id == id }))
                            }
                        )
                    }

                    PrismWorkspaceTab.PORTFOLIO_WATCH -> {
                        PrismWatchlistPortfolioAlertsWorkspace(
                            persisted = persisted,
                            snapshot = snapshot,
                            palette = palette,
                            onToggleWatchlist = { toggleWatchlist(it) },
                            onAddHolding = { sym, qty, avg ->
                                val h = PrismPortfolioHolding(
                                    id = "hold_${UUID.randomUUID().toString().take(8)}",
                                    symbol = sym,
                                    quantity = qty,
                                    avgBuyPriceUsd = avg
                                )
                                persist(persisted.copy(portfolioHoldings = listOf(h) + persisted.portfolioHoldings))
                                Toast.makeText(context, "Added $qty $sym", Toast.LENGTH_SHORT).show()
                            },
                            onDeleteHolding = { id ->
                                persist(persisted.copy(portfolioHoldings = persisted.portfolioHoldings.filterNot { it.id == id }))
                            },
                            onAddAlert = { sym, target, dir, note ->
                                val a = PrismPriceAlert(
                                    id = UUID.randomUUID().toString(),
                                    symbol = sym,
                                    targetPriceUsd = target,
                                    direction = dir,
                                    note = note
                                )
                                persist(persisted.copy(priceAlerts = listOf(a) + persisted.priceAlerts))
                                Toast.makeText(context, "Alert created", Toast.LENGTH_SHORT).show()
                            },
                            onToggleAlert = { id ->
                                persist(
                                    persisted.copy(
                                        priceAlerts = persisted.priceAlerts.map {
                                            if (it.id == id) it.copy(enabled = !it.enabled) else it
                                        }
                                    )
                                )
                            },
                            onDeleteAlert = { id ->
                                persist(persisted.copy(priceAlerts = persisted.priceAlerts.filterNot { it.id == id }))
                            },
                            onSelectToken = { activeToken = it }
                        )
                    }

                    PrismWorkspaceTab.DATA_API -> {
                        PrismDataCoverageApiWorkspace(
                            snapshot = snapshot,
                            fetchedAtMs = fetchedAtMs,
                            nowMs = nowMs,
                            palette = palette,
                            onRefreshNow = { refreshMarketData() }
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(28.dp))
    }

    // Token Research Drawer Modal (Watchlist + Pin to Investigation + Price Alert + Agent Analysis)
    activeToken?.let { token ->
        val isSaved = persisted.savedCases.any { it.symbolOrTarget.equals(token.symbol, ignoreCase = true) }
        val isWatched = persisted.watchlistSymbols.any { it.equals(token.symbol, ignoreCase = true) }
        PrismTokenResearchDrawerDialog(
            asset = token,
            isBookmarked = isSaved,
            isWatchlisted = isWatched,
            onToggleWatchlist = {
                toggleWatchlist(token.symbol)
                Toast.makeText(
                    context,
                    if (isWatched) "Removed ${token.symbol} from Watchlist" else "Added ${token.symbol} to Watchlist",
                    Toast.LENGTH_SHORT
                ).show()
            },
            onToggleBookmark = {
                addCase(
                    title = "${token.name} (${token.symbol})",
                    target = token.symbol,
                    note = "${NexoraPrismDeskEngine.formatPriceUsd(token.priceUsd)} • Prism ${token.prismScore.total}/100 (${token.prismScore.riskRating})",
                    score = token.prismScore.total
                )
            },
            onQuickAddAlert = {
                val target = token.priceUsd * 1.05
                val next = PrismPriceAlert(
                    id = UUID.randomUUID().toString(),
                    symbol = token.symbol,
                    targetPriceUsd = target,
                    direction = "ABOVE"
                )
                persist(persisted.copy(priceAlerts = listOf(next) + persisted.priceAlerts))
                Toast.makeText(
                    context,
                    "Alert added: ${token.symbol} above ${NexoraPrismDeskEngine.formatPriceUsd(target)}",
                    Toast.LENGTH_SHORT
                ).show()
            },
            onAnalyzeWithAgent = { prompt ->
                activeToken = null
                onAnalyzeWithAgent(prompt)
            },
            onDismiss = { activeToken = null }
        )
    }

    if (showWalletDialog) {
        PrismWalletLookupDialog(
            initialAddress = if (NexoraPrismDeskEngine.isWalletAddressQuery(searchQuery)) searchQuery else "",
            onBookmarkCase = { title, target, note, score ->
                addCase(title, target, note, score)
                Toast.makeText(context, "Saved to Case List", Toast.LENGTH_SHORT).show()
            },
            onDismiss = { showWalletDialog = false }
        )
    }

    if (showThreatDialog) {
        PrismThreatScanDialog(
            initialQuery = searchQuery,
            assets = snapshot.assets,
            onBookmarkCase = { title, target, note, score ->
                addCase(title, target, note, score)
                Toast.makeText(context, "Threat scan saved to Case List", Toast.LENGTH_SHORT).show()
            },
            onDismiss = { showThreatDialog = false }
        )
    }

    if (showSavedCasesDialog) {
        PrismSavedCasesDialog(
            cases = persisted.savedCases,
            onDeleteCase = { id ->
                persist(persisted.copy(savedCases = persisted.savedCases.filterNot { it.id == id }))
            },
            onDismiss = { showSavedCasesDialog = false }
        )
    }

    if (showAlertsDialog) {
        PrismPriceAlertsDialog(
            assets = snapshot.assets,
            alerts = persisted.priceAlerts,
            onAddAlert = { symbol, targetPrice, direction ->
                val alert = PrismPriceAlert(
                    id = UUID.randomUUID().toString(),
                    symbol = symbol,
                    targetPriceUsd = targetPrice,
                    direction = direction
                )
                persist(persisted.copy(priceAlerts = listOf(alert) + persisted.priceAlerts))
            },
            onToggleAlert = { id ->
                persist(
                    persisted.copy(
                        priceAlerts = persisted.priceAlerts.map {
                            if (it.id == id) it.copy(enabled = !it.enabled) else it
                        }
                    )
                )
            },
            onDeleteAlert = { id ->
                persist(persisted.copy(priceAlerts = persisted.priceAlerts.filterNot { it.id == id }))
            },
            onDismiss = { showAlertsDialog = false }
        )
    }
}

@Composable
private fun PrismQuickActionPill(
    icon: ImageVector,
    label: String,
    accent: Color,
    palette: PrismTerminalPalette,
    onClick: () -> Unit,
    testTag: String
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = palette.surface,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.42f)),
        modifier = Modifier
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 11.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(14.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(label, fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold, color = palette.textPrimary)
        }
    }
}

@Composable
private fun PrismKpiCard(
    label: String,
    value: String,
    subtext: String,
    accent: Color,
    palette: PrismTerminalPalette,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = palette.surface,
        border = BorderStroke(1.dp, palette.border)
    ) {
        Column(modifier = Modifier.padding(11.dp)) {
            Text(label, fontSize = 10.sp, color = palette.textMuted, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = value,
                fontSize = 14.sp,
                fontWeight = FontWeight.ExtraBold,
                color = accent,
                fontFamily = JetBrainsMonoFontFamily,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(subtext, fontSize = 9.5.sp, color = palette.textSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun PrismMoverPill(
    icon: ImageVector,
    title: String,
    detail: String,
    color: Color,
    palette: PrismTerminalPalette,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = color.copy(alpha = 0.11f),
        border = BorderStroke(1.dp, color.copy(alpha = 0.35f)),
        modifier = Modifier.clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(14.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Column {
                Text(title, fontSize = 9.sp, color = palette.textSecondary)
                Text(detail, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = color, fontFamily = JetBrainsMonoFontFamily)
            }
        }
    }
}

@Composable
private fun PrismMarketRowCard(
    asset: PrismTokenAsset,
    compact: Boolean,
    palette: PrismTerminalPalette,
    onClick: () -> Unit
) {
    val isUp = asset.change24hPct >= 0.0
    val deltaColor = if (isUp) palette.success else palette.error
    val scoreColor = when {
        asset.prismScore.total >= 78 -> palette.success
        asset.prismScore.total >= 62 -> palette.accentCyan
        asset.prismScore.total >= 45 -> palette.warning
        else -> palette.error
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("prism_asset_row_${asset.symbol}"),
        shape = RoundedCornerShape(if (compact) 12.dp else 16.dp),
        color = palette.surface,
        border = BorderStroke(1.dp, palette.border)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = if (compact) 9.dp else 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "#${asset.rank}",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = palette.textMuted,
                fontFamily = JetBrainsMonoFontFamily,
                modifier = Modifier.width(26.dp)
            )

            Column(modifier = Modifier.weight(1.15f)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    Text(
                        text = asset.symbol,
                        fontSize = if (compact) 13.sp else 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = palette.textPrimary
                    )
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(5.dp))
                            .background(palette.surfaceElevated)
                            .padding(horizontal = 5.dp, vertical = 1.dp)
                    ) {
                        Text(asset.category.label, fontSize = 8.5.sp, fontWeight = FontWeight.Bold, color = palette.accentCyan)
                    }
                }
                if (!compact) {
                    Text(
                        text = asset.name,
                        fontSize = 11.sp,
                        color = palette.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Turn ${String.format(Locale.US, "%.1f%%", asset.turnover24hPct)}",
                        fontSize = 9.5.sp,
                        color = palette.textMuted,
                        fontFamily = JetBrainsMonoFontFamily
                    )
                }
            }

            if (!compact) {
                PrismInlineSparkline(
                    points = asset.sparkline7d,
                    isUp = isUp,
                    palette = palette,
                    modifier = Modifier
                        .width(46.dp)
                        .height(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
            }

            Column(
                modifier = Modifier.weight(1.0f),
                horizontalAlignment = Alignment.End
            ) {
                Text(
                    text = NexoraPrismDeskEngine.formatPriceUsd(asset.priceUsd),
                    fontSize = if (compact) 12.sp else 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = palette.textPrimary,
                    fontFamily = JetBrainsMonoFontFamily
                )
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                    if (!compact && asset.sourceVerified) {
                        Icon(Icons.Rounded.Verified, contentDescription = "Source verified", tint = palette.success, modifier = Modifier.size(11.dp))
                    }
                    Text(
                        text = "${if (isUp) "+" else ""}${String.format(Locale.US, "%.2f%%", asset.change24hPct)}",
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = deltaColor,
                        fontFamily = JetBrainsMonoFontFamily
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            Column(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(scoreColor.copy(alpha = 0.14f))
                    .border(1.dp, scoreColor.copy(alpha = 0.42f), RoundedCornerShape(10.dp))
                    .padding(horizontal = 7.dp, vertical = if (compact) 4.dp else 5.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "${asset.prismScore.total}",
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = scoreColor,
                    fontFamily = JetBrainsMonoFontFamily
                )
                if (!compact) {
                    Text("PRISM", fontSize = 7.sp, fontWeight = FontWeight.Bold, color = scoreColor)
                }
            }
        }
    }
}

@Composable
private fun PrismInstantConverterWidget(
    amountInput: String,
    onAmountChange: (String) -> Unit,
    fromCode: String,
    toCode: String,
    onSelectFrom: (String) -> Unit,
    onSelectTo: (String) -> Unit,
    onSwap: () -> Unit,
    assets: List<PrismTokenAsset>,
    fxRatesPerUsd: Map<String, Double>,
    palette: PrismTerminalPalette
) {
    val numeric = amountInput.toDoubleOrNull() ?: 0.0
    val converted = NexoraPrismDeskEngine.convertCurrency(
        amount = numeric,
        fromCode = fromCode,
        toCode = toCode,
        assets = assets,
        fxRatesPerUsd = fxRatesPerUsd
    )

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = palette.surface),
        border = BorderStroke(1.dp, palette.accentCyan.copy(alpha = 0.4f)),
        modifier = Modifier.testTag("prism_converter_widget")
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.CurrencyExchange, contentDescription = null, tint = palette.accentCyan, modifier = Modifier.size(17.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Instant Crypto & Fiat Converter", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = palette.textPrimary)
                }
                IconButton(
                    onClick = onSwap,
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(palette.surfaceElevated)
                        .testTag("prism_converter_swap_button")
                ) {
                    Icon(Icons.Rounded.SwapHoriz, contentDescription = "Swap currencies", tint = palette.accentCyan, modifier = Modifier.size(18.dp))
                }
            }

            OutlinedTextField(
                value = amountInput,
                onValueChange = onAmountChange,
                label = { Text("Amount ($fromCode)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = prismThemedFieldColors(palette)
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                NexoraPrismDeskEngine.SUPPORTED_CONVERTER_CURRENCIES.forEach { code ->
                    FilterChip(
                        selected = fromCode == code,
                        onClick = { onSelectFrom(code) },
                        label = { Text(code, fontSize = 10.5.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = palette.accentPrimary,
                            selectedLabelColor = Color.White,
                            containerColor = palette.surfaceElevated,
                            labelColor = palette.textSecondary
                        )
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                NexoraPrismDeskEngine.SUPPORTED_CONVERTER_CURRENCIES.forEach { code ->
                    FilterChip(
                        selected = toCode == code,
                        onClick = { onSelectTo(code) },
                        label = { Text("→ $code", fontSize = 10.5.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = palette.accentCyan,
                            selectedLabelColor = if (palette.isLight) Color.White else NexarvisBg,
                            containerColor = palette.surfaceElevated,
                            labelColor = palette.textSecondary
                        )
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = palette.surfaceElevated,
                border = BorderStroke(1.dp, palette.border),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = "${QuickToolsEngine.formatSmartNumber(numeric)} $fromCode equals",
                        fontSize = 10.5.sp,
                        color = palette.textSecondary
                    )
                    Text(
                        text = "${QuickToolsEngine.formatSmartNumber(converted)} $toCode",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = palette.accentCyan,
                        fontFamily = JetBrainsMonoFontFamily,
                        modifier = Modifier.testTag("prism_converter_result")
                    )
                }
            }
        }
    }
}
