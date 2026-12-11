package com.example.ui.screens.platform

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.automirrored.filled.ShowChart
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.components.UniversalQrDialog
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.SpaceGroteskFontFamily
import com.example.ui.theme.SwissAmber
import com.example.ui.theme.SwissAmberWash
import com.example.ui.theme.SwissBlueWash
import com.example.ui.theme.SwissCoral
import com.example.ui.theme.SwissCoralWash
import com.example.ui.theme.SwissEmerald
import com.example.ui.theme.SwissEmeraldWash
import com.example.ui.theme.SwissPrimaryBlue
import com.example.ui.theme.SwissTextPrimary
import com.example.ui.theme.SwissTextSecondary
import com.example.ui.theme.SwissViolet
import com.example.ui.viewmodel.NexoraPlatformViewModel
import com.example.ui.viewmodel.SentinelScanResult
import java.util.Locale

private val portfolioPalette = listOf(
    SwissPrimaryBlue,
    SwissEmerald,
    SwissViolet,
    SwissAmber,
    SwissCoral,
    Color(0xFF0EA5E9),
    Color(0xFF14B8A6),
    Color(0xFF6366F1)
)

@Composable
fun NexoraPrismScreen(
    platformViewModel: NexoraPlatformViewModel,
    onNavigate: (String) -> Unit,
    onBack: () -> Unit,
    userName: String? = null,
    userEmail: String? = null,
    onOpenFullCryptoLab: () -> Unit
) {
    val assets by platformViewModel.prismAssets.collectAsStateWithLifecycle()
    val watchlist by platformViewModel.prismWatchlist.collectAsStateWithLifecycle()
    val isLoading by platformViewModel.isLoadingPrism.collectAsStateWithLifecycle()
    val feedStatus by platformViewModel.prismFeedStatus.collectAsStateWithLifecycle()
    val lastSyncedLabel by platformViewModel.prismLastSyncedLabel.collectAsStateWithLifecycle()
    val wallets by platformViewModel.trackedWallets.collectAsStateWithLifecycle()
    val alerts by platformViewModel.priceAlerts.collectAsStateWithLifecycle()
    val holdings by platformViewModel.portfolioHoldings.collectAsStateWithLifecycle()

    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Screener", "Analytics", "Wallets", "Sentinel", "Alerts", "Portfolio", "API Studio")

    var searchQuery by remember { mutableStateOf("") }
    var screenerFilter by remember { mutableStateOf("All") }

    val context = LocalContext.current

    val exportPrismPdfLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/pdf")
    ) { uri ->
        if (uri != null) {
            writeLocalPdfDocument(
                context = context,
                targetUri = uri,
                title = "NEXORA Prism Market Research Report",
                subtitle = "$feedStatus · $lastSyncedLabel",
                bodyLines = buildPrismPdfLines(assets, watchlist, feedStatus, lastSyncedLabel)
            ).onSuccess {
                Toast.makeText(context, "Prism PDF report exported!", Toast.LENGTH_SHORT).show()
            }.onFailure {
                Toast.makeText(context, "PDF export failed: ${it.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    val exportPrismCsvLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/csv")
    ) { uri ->
        if (uri != null) {
            runCatching {
                val csv = buildPrismCsvReport(assets, feedStatus, lastSyncedLabel)
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(csv.toByteArray(Charsets.UTF_8))
                } ?: error("Unable to open output stream")
            }.onSuccess {
                Toast.makeText(context, "Prism CSV exported!", Toast.LENGTH_SHORT).show()
            }.onFailure {
                Toast.makeText(context, "CSV export failed: ${it.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    // Global Wallet Hub form & connector state
    var walletLabel by remember { mutableStateOf("") }
    var walletAddress by remember { mutableStateOf("") }
    var walletChain by remember { mutableStateOf("ETH") }
    var walletEntityType by remember { mutableStateOf("Personal") }
    var walletProviderSearch by remember { mutableStateOf("") }
    var selectedProviderId by remember { mutableStateOf<String?>(null) }
    var qrWalletForDialog by remember { mutableStateOf<Triple<String, String, String>?>(null) }

    val selectedChainSpec = remember(walletChain) {
        PRISM_GLOBAL_CHAINS.firstOrNull { it.code == walletChain } ?: PRISM_GLOBAL_CHAINS.first()
    }
    val filteredWalletProviders = remember(walletProviderSearch) {
        if (walletProviderSearch.isBlank()) {
            PRISM_GLOBAL_WALLET_PROVIDERS
        } else {
            PRISM_GLOBAL_WALLET_PROVIDERS.filter { p ->
                p.name.contains(walletProviderSearch, ignoreCase = true) ||
                    p.ecosystem.contains(walletProviderSearch, ignoreCase = true) ||
                    p.regionNote.contains(walletProviderSearch, ignoreCase = true) ||
                    p.defaultChainCode.contains(walletProviderSearch, ignoreCase = true)
            }
        }
    }

    // Sentinel scanner state
    var sentinelInput by remember { mutableStateOf("") }
    var sentinelResult by remember { mutableStateOf<SentinelScanResult?>(null) }

    // Alert form state
    var alertSymbol by remember { mutableStateOf("BTC") }
    var alertPriceInput by remember { mutableStateOf("") }
    var alertDirection by remember { mutableStateOf("ABOVE") }

    // Portfolio form state
    var holdingSymbol by remember { mutableStateOf("BTC") }
    var holdingQtyInput by remember { mutableStateOf("") }
    var holdingAvgBuyInput by remember { mutableStateOf("") }

    val assetPriceMap = remember(assets) { assets.associate { it.symbol.uppercase() to it.priceUsd } }

    val filteredAssets = remember(assets, searchQuery, screenerFilter, watchlist) {
        assets.filter { asset ->
            val matchesQuery = searchQuery.isBlank() ||
                asset.symbol.contains(searchQuery, ignoreCase = true) ||
                asset.name.contains(searchQuery, ignoreCase = true)
            val matchesFilter = when (screenerFilter) {
                "Gainers" -> asset.change24hPct > 0
                "Losers" -> asset.change24hPct < 0
                "Watchlist" -> asset.symbol in watchlist
                else -> true
            }
            matchesQuery && matchesFilter
        }
    }

    NexoraDivisionScaffold(
        title = "NEXORA Prism",
        badgeLabel = "CRYPTO MARKET INTELLIGENCE",
        currentRoute = "nexora_prism",
        onNavigate = onNavigate,
        onBack = onBack,
        badgeColor = SwissPrimaryBlue,
        userName = userName,
        userEmail = userEmail,
        actions = {
            IconButton(
                onClick = { platformViewModel.refreshPrismMarketFeed() },
                modifier = Modifier.testTag("prism_refresh_button")
            ) {
                if (isLoading) {
                    CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = SwissPrimaryBlue)
                } else {
                    Icon(Icons.Default.Refresh, contentDescription = "Refresh Market Feed", tint = SwissPrimaryBlue)
                }
            }
        }
    ) { contentPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(contentPadding),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(bottom = 28.dp)
        ) {
            item(key = "prism_banner") {
                NexoraSectionBanner(
                    icon = Icons.AutoMirrored.Filled.ShowChart,
                    eyebrow = "${feedStatus.uppercase()} · ${lastSyncedLabel.uppercase()}",
                    title = "Global Markets, Analytics & Research",
                    subtitle = "Read-only market telemetry, dominance charts, PDF/CSV research reports, 14 worldwide wallets across 12 chains, Sentinel risk scans, alerts, and API Studio.",
                    accentColor = SwissPrimaryBlue
                )
            }

            item(key = "prism_tabs") {
                NexoraDivisionTabRow(
                    tabs = tabs,
                    selectedIndex = selectedTab,
                    onSelect = { selectedTab = it },
                    accentColor = SwissPrimaryBlue
                )
            }

            when (selectedTab) {
                0 -> {
                    item(key = "prism_search") {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            placeholder = { Text("Search BTC, ETH, SOL...", fontFamily = InterFontFamily) },
                            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = SwissPrimaryBlue) },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            colors = nexoraInputColors(),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("prism_screener_search")
                        )
                    }

                    item(key = "prism_filters") {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            listOf("All", "Watchlist", "Gainers", "Losers").forEach { chip ->
                                FilterChip(
                                    selected = screenerFilter == chip,
                                    onClick = { screenerFilter = chip },
                                    label = { Text(chip, fontSize = 12.sp, fontWeight = FontWeight.SemiBold) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = SwissBlueWash,
                                        selectedLabelColor = SwissPrimaryBlue
                                    )
                                )
                            }
                        }
                    }

                    items(filteredAssets, key = { it.id }) { asset ->
                        val isWatched = asset.symbol in watchlist
                        val positive = asset.change24hPct >= 0.0
                        NexoraSwissCard {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                IconButton(
                                    onClick = { platformViewModel.toggleWatchlist(asset.symbol) },
                                    modifier = Modifier.size(40.dp)
                                ) {
                                    Icon(
                                        imageVector = if (isWatched) Icons.Default.Star else Icons.Outlined.StarOutline,
                                        contentDescription = "Toggle Watchlist",
                                        tint = if (isWatched) SwissAmber else SwissTextSecondary
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = asset.symbol,
                                            fontFamily = SpaceGroteskFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 15.5.sp,
                                            color = SwissTextPrimary
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = asset.name,
                                            fontFamily = InterFontFamily,
                                            fontSize = 12.5.sp,
                                            color = SwissTextSecondary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Text(
                                        text = "MCap $${formatCompactUsd(asset.marketCapUsd)} · Vol $${formatCompactUsd(asset.volume24hUsd)}",
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontSize = 10.5.sp,
                                        color = SwissTextSecondary
                                    )
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = "$${formatUsdPrice(asset.priceUsd)}",
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        color = SwissTextPrimary
                                    )
                                    Surface(
                                        shape = RoundedCornerShape(999.dp),
                                        color = if (positive) SwissEmeraldWash else SwissCoralWash
                                    ) {
                                        Text(
                                            text = String.format(Locale.US, "%+.2f%%", asset.change24hPct),
                                            fontFamily = JetBrainsMonoFontFamily,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = if (positive) SwissEmerald else SwissCoral,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    item(key = "prism_full_crypto") {
                        Button(
                            onClick = onOpenFullCryptoLab,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = SwissPrimaryBlue),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                        ) {
                            Text("Open AI Crypto Analysis & Converter", fontWeight = FontWeight.Bold)
                        }
                    }
                }

                1 -> {
                    item(key = "prism_analytics_panel") {
                        PrismAnalyticsAndReportsSection(
                            assets = assets,
                            watchlist = watchlist,
                            feedStatus = feedStatus,
                            lastSyncedLabel = lastSyncedLabel,
                            onExportPdf = { exportPrismPdfLauncher.launch("NEXORA_Prism_Research_Report.pdf") },
                            onExportCsv = { exportPrismCsvLauncher.launch("NEXORA_Prism_Market_Export.csv") },
                            onRefreshFeed = { platformViewModel.refreshPrismMarketFeed() }
                        )
                    }
                }
                2 -> {
                    item(key = "prism_global_wallet_connectors") {
                        NexoraSwissCard {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(
                                            modifier = Modifier
                                                .size(34.dp)
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(SwissBlueWash),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Language,
                                                contentDescription = null,
                                                tint = SwissPrimaryBlue,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Column {
                                            Text(
                                                text = "Global Wallet Connectors",
                                                fontFamily = SpaceGroteskFontFamily,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 16.sp,
                                                color = SwissTextPrimary
                                            )
                                            Text(
                                                text = "14 WORLDWIDE WALLETS · 12 BLOCKCHAINS",
                                                fontFamily = JetBrainsMonoFontFamily,
                                                fontSize = 10.sp,
                                                color = SwissPrimaryBlue
                                            )
                                        }
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(999.dp),
                                        color = SwissEmeraldWash
                                    ) {
                                        Text(
                                            text = "LIVE RPC",
                                            fontFamily = JetBrainsMonoFontFamily,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = SwissEmerald,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }

                                Text(
                                    text = "Tap any global wallet to launch its mobile app or select its network, then paste your public address below for non-custodial multi-chain balance monitoring.",
                                    fontFamily = InterFontFamily,
                                    fontSize = 12.5.sp,
                                    color = SwissTextSecondary
                                )

                                OutlinedTextField(
                                    value = walletProviderSearch,
                                    onValueChange = { walletProviderSearch = it },
                                    placeholder = {
                                        Text(
                                            "Filter MetaMask, Phantom, OKX, Tonkeeper, Ledger...",
                                            fontFamily = InterFontFamily,
                                            fontSize = 13.sp
                                        )
                                    },
                                    leadingIcon = {
                                        Icon(Icons.Default.Search, contentDescription = null, tint = SwissPrimaryBlue)
                                    },
                                    singleLine = true,
                                    shape = RoundedCornerShape(12.dp),
                                    colors = nexoraInputColors(),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("prism_wallet_provider_search")
                                )

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    filteredWalletProviders.forEach { provider ->
                                        val isSelected = selectedProviderId == provider.id
                                        Surface(
                                            shape = RoundedCornerShape(14.dp),
                                            color = if (isSelected) SwissBlueWash else MaterialTheme.colorScheme.surface,
                                            border = BorderStroke(
                                                width = if (isSelected) 1.5.dp else 1.dp,
                                                color = if (isSelected) SwissPrimaryBlue else MaterialTheme.colorScheme.outlineVariant
                                            ),
                                            modifier = Modifier
                                                .width(156.dp)
                                                .heightIn(min = 96.dp)
                                                .clip(RoundedCornerShape(14.dp))
                                                .clickable {
                                                    selectedProviderId = provider.id
                                                    walletChain = provider.defaultChainCode
                                                    if (walletLabel.isBlank() || PRISM_GLOBAL_WALLET_PROVIDERS.any { it.name == walletLabel }) {
                                                        walletLabel = provider.name
                                                    }
                                                    launchGlobalWalletConnector(context, provider)
                                                }
                                                .testTag("prism_wallet_provider_${provider.id}")
                                        ) {
                                            Column(
                                                modifier = Modifier.padding(12.dp),
                                                verticalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Box(
                                                        modifier = Modifier
                                                            .size(10.dp)
                                                            .clip(CircleShape)
                                                            .background(provider.accent)
                                                    )
                                                    Text(
                                                        text = provider.defaultChainCode,
                                                        fontFamily = JetBrainsMonoFontFamily,
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 10.sp,
                                                        color = SwissPrimaryBlue
                                                    )
                                                }
                                                Text(
                                                    text = provider.name,
                                                    fontFamily = SpaceGroteskFontFamily,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 13.5.sp,
                                                    color = SwissTextPrimary,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Text(
                                                    text = provider.ecosystem,
                                                    fontFamily = InterFontFamily,
                                                    fontSize = 11.sp,
                                                    color = SwissTextSecondary,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Text(
                                                    text = provider.regionNote.uppercase(),
                                                    fontFamily = JetBrainsMonoFontFamily,
                                                    fontSize = 9.5.sp,
                                                    color = SwissTextSecondary
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    item(key = "prism_add_wallet") {
                        NexoraSwissCard {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = "Connect & Track Multi-Chain Wallet",
                                    fontFamily = SpaceGroteskFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp,
                                    color = SwissTextPrimary
                                )
                                Text(
                                    text = "NETWORK (${selectedChainSpec.displayName} · ${selectedChainSpec.nativeSymbol})",
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = SwissPrimaryBlue
                                )
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    PRISM_GLOBAL_CHAINS.forEach { spec ->
                                        FilterChip(
                                            selected = walletChain == spec.code,
                                            onClick = { walletChain = spec.code },
                                            label = {
                                                Text(
                                                    text = "${spec.code} · ${spec.displayName}",
                                                    fontFamily = JetBrainsMonoFontFamily,
                                                    fontSize = 11.sp
                                                )
                                            },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = SwissBlueWash,
                                                selectedLabelColor = SwissPrimaryBlue
                                            ),
                                            modifier = Modifier.testTag("prism_chain_chip_${spec.code.lowercase()}")
                                        )
                                    }
                                }
                                OutlinedTextField(
                                    value = walletLabel,
                                    onValueChange = { walletLabel = it },
                                    label = { Text("Wallet / Entity Label (e.g. MetaMask Main, Treasury)") },
                                    singleLine = true,
                                    shape = RoundedCornerShape(12.dp),
                                    colors = nexoraInputColors(),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("prism_wallet_label_input")
                                )
                                OutlinedTextField(
                                    value = walletAddress,
                                    onValueChange = { walletAddress = it },
                                    label = { Text("Public Address (${selectedChainSpec.addressHint})") },
                                    singleLine = true,
                                    shape = RoundedCornerShape(12.dp),
                                    colors = nexoraInputColors(),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("prism_wallet_address_input")
                                )
                                Row(
                                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    listOf("Personal", "Treasury", "Whale", "Exchange", "Hardware").forEach { kind ->
                                        FilterChip(
                                            selected = walletEntityType == kind,
                                            onClick = { walletEntityType = kind },
                                            label = { Text(kind, fontSize = 11.5.sp) }
                                        )
                                    }
                                }
                                Button(
                                    onClick = {
                                        if (walletAddress.isNotBlank()) {
                                            platformViewModel.addTrackedWallet(walletLabel, walletAddress, walletChain, walletEntityType)
                                            walletLabel = ""
                                            walletAddress = ""
                                        }
                                    },
                                    shape = RoundedCornerShape(999.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = SwissPrimaryBlue),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                        .testTag("prism_add_wallet_button")
                                ) {
                                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Connect & Fetch Live Balance", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }

                    if (wallets.isEmpty()) {
                        item(key = "wallets_empty") {
                            NexoraSwissCard {
                                Text(
                                    text = "No global wallets connected yet. Tap any of the 14 worldwide wallets above or paste any ETH, BTC, SOL, BNB, Polygon, Arbitrum, Optimism, Base, Avalanche, TRON, TON, or XRP address for live public RPC balance sync.",
                                    fontFamily = InterFontFamily,
                                    fontSize = 13.sp,
                                    color = SwissTextSecondary,
                                    modifier = Modifier.padding(18.dp)
                                )
                            }
                        }
                    } else {
                        item(key = "wallets_header") {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "CONNECTED WALLETS (${wallets.size})",
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp,
                                    color = SwissTextSecondary
                                )
                                OutlinedButton(
                                    onClick = { platformViewModel.refreshAllTrackedWalletBalances() },
                                    shape = RoundedCornerShape(999.dp),
                                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("prism_sync_all_wallets_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Sync,
                                        contentDescription = null,
                                        tint = SwissPrimaryBlue,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Sync All",
                                        fontFamily = InterFontFamily,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 12.sp,
                                        color = SwissPrimaryBlue
                                    )
                                }
                            }
                        }

                        items(wallets, key = { it.id }) { wallet ->
                            val verdictColor = when (wallet.riskVerdict) {
                                "LOW" -> SwissEmerald
                                "MEDIUM" -> SwissAmber
                                else -> SwissCoral
                            }
                            NexoraSwissCard {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(42.dp)
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(SwissBlueWash),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(Icons.Default.AccountBalanceWallet, contentDescription = null, tint = SwissPrimaryBlue)
                                        }
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = wallet.label,
                                                fontFamily = SpaceGroteskFontFamily,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 15.sp,
                                                color = SwissTextPrimary
                                            )
                                            Text(
                                                text = wallet.address,
                                                fontFamily = JetBrainsMonoFontFamily,
                                                fontSize = 11.sp,
                                                color = SwissTextSecondary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Spacer(modifier = Modifier.height(3.dp))
                                            Text(
                                                text = wallet.lastBalanceLabel,
                                                fontFamily = JetBrainsMonoFontFamily,
                                                fontSize = 11.5.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = SwissPrimaryBlue
                                            )
                                            Text(
                                                text = "${wallet.chain} · ${wallet.entityType} · RISK ${wallet.riskVerdict}",
                                                fontFamily = JetBrainsMonoFontFamily,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = verdictColor
                                            )
                                        }
                                    }

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.End,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        IconButton(
                                            onClick = { platformViewModel.lookupWalletBalance(wallet.id, wallet.address, wallet.chain) },
                                            modifier = Modifier.testTag("prism_wallet_sync_${wallet.id}")
                                        ) {
                                            Icon(Icons.Default.Sync, contentDescription = "Refresh On-Chain Balance", tint = SwissPrimaryBlue)
                                        }
                                        IconButton(
                                            onClick = { qrWalletForDialog = Triple(wallet.label, wallet.address, wallet.chain) },
                                            modifier = Modifier.testTag("prism_wallet_qr_${wallet.id}")
                                        ) {
                                            Icon(Icons.Default.QrCode2, contentDescription = "Show Receive QR Code", tint = SwissPrimaryBlue)
                                        }
                                        IconButton(
                                            onClick = { openPrismBlockExplorer(context, wallet.chain, wallet.address) },
                                            modifier = Modifier.testTag("prism_wallet_explorer_${wallet.id}")
                                        ) {
                                            Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = "Open Block Explorer", tint = SwissTextPrimary)
                                        }
                                        IconButton(
                                            onClick = { platformViewModel.deleteTrackedWallet(wallet.id) },
                                            modifier = Modifier.testTag("prism_wallet_delete_${wallet.id}")
                                        ) {
                                            Icon(Icons.Default.Delete, contentDescription = "Remove Wallet", tint = SwissCoral)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                3 -> {
                    item(key = "sentinel_scanner") {
                        NexoraSwissCard {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Security, contentDescription = null, tint = SwissViolet)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "NEXORA Sentinel Scam Defense",
                                        fontFamily = SpaceGroteskFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp,
                                        color = SwissTextPrimary
                                    )
                                }
                                Text(
                                    text = "Paste any EVM, BTC, SOL, TRON, TON, or XRP address, token contract, or dApp URL to run local checksum, burn-sink, honeypot checklist, and phishing heuristics.",
                                    fontFamily = InterFontFamily,
                                    fontSize = 13.sp,
                                    color = SwissTextSecondary
                                )
                                OutlinedTextField(
                                    value = sentinelInput,
                                    onValueChange = { sentinelInput = it },
                                    label = { Text("Address, contract, or URL to inspect") },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = nexoraInputColors(),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("prism_sentinel_input")
                                )
                                Button(
                                    onClick = {
                                        if (sentinelInput.isNotBlank()) {
                                            sentinelResult = platformViewModel.runSentinelScan(sentinelInput)
                                        }
                                    },
                                    shape = RoundedCornerShape(999.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = SwissViolet),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                        .testTag("prism_sentinel_scan_button")
                                ) {
                                    Text("Run Sentinel Check", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }

                    sentinelResult?.let { result ->
                        item(key = "sentinel_result") {
                            val (accent, wash) = when (result.verdict) {
                                "LOW" -> SwissEmerald to SwissEmeraldWash
                                "MEDIUM" -> SwissAmber to SwissAmberWash
                                else -> SwissCoral to SwissCoralWash
                            }
                            NexoraSwissCard(borderColor = accent.copy(alpha = 0.5f)) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = result.detectedType,
                                            fontFamily = SpaceGroteskFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 15.sp,
                                            color = SwissTextPrimary
                                        )
                                        Surface(shape = RoundedCornerShape(999.dp), color = wash) {
                                            Text(
                                                text = "RISK ${result.verdict} · ${result.score}/100",
                                                fontFamily = JetBrainsMonoFontFamily,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 11.sp,
                                                color = accent,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                            )
                                        }
                                    }
                                    result.findings.forEach { finding ->
                                        Text(
                                            text = "• $finding",
                                            fontFamily = InterFontFamily,
                                            fontSize = 13.sp,
                                            color = SwissTextSecondary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                4 -> {
                    item(key = "prism_alert_creator") {
                        NexoraSwissCard {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = "Create Price & Whale Alert",
                                    fontFamily = SpaceGroteskFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp,
                                    color = SwissTextPrimary
                                )
                                Row(
                                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    listOf("BTC", "ETH", "SOL", "BNB", "XRP", "LINK").forEach { sym ->
                                        FilterChip(
                                            selected = alertSymbol == sym,
                                            onClick = { alertSymbol = sym },
                                            label = { Text(sym, fontFamily = JetBrainsMonoFontFamily, fontSize = 11.sp) }
                                        )
                                    }
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    listOf("ABOVE", "BELOW").forEach { dir ->
                                        FilterChip(
                                            selected = alertDirection == dir,
                                            onClick = { alertDirection = dir },
                                            label = { Text(dir, fontFamily = JetBrainsMonoFontFamily, fontSize = 11.sp) }
                                        )
                                    }
                                }
                                OutlinedTextField(
                                    value = alertPriceInput,
                                    onValueChange = { alertPriceInput = it },
                                    label = { Text("Target Price (USD)") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    singleLine = true,
                                    shape = RoundedCornerShape(12.dp),
                                    colors = nexoraInputColors(),
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Button(
                                    onClick = {
                                        val parsed = alertPriceInput.toDoubleOrNull()
                                        if (parsed != null && parsed > 0.0) {
                                            platformViewModel.addPriceAlert(alertSymbol, parsed, alertDirection)
                                            alertPriceInput = ""
                                        }
                                    },
                                    shape = RoundedCornerShape(999.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = SwissPrimaryBlue),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                        .testTag("prism_add_alert_button")
                                ) {
                                    Icon(Icons.Default.NotificationsActive, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Save Alert", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }

                    items(alerts, key = { it.id }) { alert ->
                        val livePrice = assetPriceMap[alert.symbol.uppercase()] ?: 0.0
                        val isTriggered = alert.isActive && livePrice > 0.0 && (
                            (alert.direction == "ABOVE" && livePrice >= alert.targetPriceUsd) ||
                                (alert.direction == "BELOW" && livePrice <= alert.targetPriceUsd)
                            )
                        NexoraSwissCard(
                            borderColor = if (isTriggered) SwissEmerald.copy(alpha = 0.6f) else Color.Transparent
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${alert.symbol} ${alert.direction} $${formatUsdPrice(alert.targetPriceUsd)}",
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        color = SwissTextPrimary
                                    )
                                    Text(
                                        text = when {
                                            isTriggered -> "TRIGGERED · Live $${formatUsdPrice(livePrice)}"
                                            alert.isActive -> "Watching · Live $${formatUsdPrice(livePrice)}"
                                            else -> "Paused"
                                        },
                                        fontFamily = InterFontFamily,
                                        fontSize = 12.sp,
                                        color = if (isTriggered || alert.isActive) SwissEmerald else SwissTextSecondary
                                    )
                                }
                                Switch(
                                    checked = alert.isActive,
                                    onCheckedChange = { platformViewModel.togglePriceAlert(alert.id, it) }
                                )
                                IconButton(onClick = { platformViewModel.deletePriceAlert(alert.id) }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Delete Alert", tint = SwissCoral)
                                }
                            }
                        }
                    }
                }

                5 -> {
                    val valuations = holdings.map { h ->
                        val live = assetPriceMap[h.symbol.uppercase()] ?: h.avgBuyPriceUsd
                        val value = h.quantity * live
                        val cost = h.quantity * h.avgBuyPriceUsd
                        Triple(h, value, cost)
                    }
                    val totalValue = valuations.sumOf { it.second }
                    val totalCost = valuations.sumOf { it.third }
                    val totalPnl = totalValue - totalCost
                    val totalPnlPct = if (totalCost > 0.0) (totalPnl / totalCost) * 100.0 else 0.0
                    val pnlPositive = totalPnl >= 0.0

                    item(key = "portfolio_summary") {
                        NexoraSwissCard {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.PieChart, contentDescription = null, tint = SwissPrimaryBlue)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Live Portfolio Valuation & Allocation",
                                        fontFamily = SpaceGroteskFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp,
                                        color = SwissTextPrimary
                                    )
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.Bottom
                                ) {
                                    Column {
                                        Text(
                                            text = "TOTAL VALUE",
                                            fontFamily = JetBrainsMonoFontFamily,
                                            fontSize = 10.sp,
                                            color = SwissTextSecondary
                                        )
                                        Text(
                                            text = "$${String.format(Locale.US, "%,.2f", totalValue)}",
                                            fontFamily = SpaceGroteskFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 24.sp,
                                            color = SwissTextPrimary
                                        )
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(999.dp),
                                        color = if (pnlPositive) SwissEmeraldWash else SwissCoralWash
                                    ) {
                                        Text(
                                            text = "${formatSignedUsd(totalPnl)} (${String.format(Locale.US, "%+.2f%%", totalPnlPct)})",
                                            fontFamily = JetBrainsMonoFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 11.5.sp,
                                            color = if (pnlPositive) SwissEmerald else SwissCoral,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                        )
                                    }
                                }

                                if (valuations.isNotEmpty() && totalValue > 0.0) {
                                    val grouped = valuations
                                        .groupBy { it.first.symbol.uppercase() }
                                        .mapValues { entry -> entry.value.sumOf { it.second } }
                                        .entries
                                        .sortedByDescending { it.value }

                                    Canvas(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(14.dp)
                                            .clip(RoundedCornerShape(999.dp))
                                    ) {
                                        var x = 0f
                                        grouped.forEachIndexed { idx, (_, sliceVal) ->
                                            val w = ((sliceVal / totalValue).toFloat() * size.width).coerceAtLeast(4f)
                                            drawRoundRect(
                                                color = portfolioPalette[idx % portfolioPalette.size],
                                                topLeft = Offset(x, 0f),
                                                size = Size(w, size.height),
                                                cornerRadius = CornerRadius(4f, 4f)
                                            )
                                            x += w
                                        }
                                    }

                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .horizontalScroll(rememberScrollState()),
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        grouped.forEachIndexed { idx, (sym, sliceVal) ->
                                            val pct = (sliceVal / totalValue) * 100.0
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(9.dp)
                                                        .clip(CircleShape)
                                                        .background(portfolioPalette[idx % portfolioPalette.size])
                                                )
                                                Spacer(modifier = Modifier.width(5.dp))
                                                Text(
                                                    text = String.format(Locale.US, "%s %.1f%%", sym, pct),
                                                    fontFamily = JetBrainsMonoFontFamily,
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = SwissTextPrimary
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    item(key = "portfolio_add_form") {
                        NexoraSwissCard {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = "Add Manual Holding",
                                    fontFamily = SpaceGroteskFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.5.sp,
                                    color = SwissTextPrimary
                                )
                                Row(
                                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    listOf("BTC", "ETH", "SOL", "BNB", "XRP", "ADA", "AVAX", "LINK").forEach { sym ->
                                        FilterChip(
                                            selected = holdingSymbol == sym,
                                            onClick = {
                                                holdingSymbol = sym
                                                if (holdingAvgBuyInput.isBlank()) {
                                                    assetPriceMap[sym]?.let { holdingAvgBuyInput = String.format(Locale.US, "%.2f", it) }
                                                }
                                            },
                                            label = { Text(sym, fontFamily = JetBrainsMonoFontFamily, fontSize = 11.sp) }
                                        )
                                    }
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedTextField(
                                        value = holdingQtyInput,
                                        onValueChange = { holdingQtyInput = it },
                                        label = { Text("Quantity") },
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                        singleLine = true,
                                        colors = nexoraInputColors(),
                                        modifier = Modifier.weight(1f)
                                    )
                                    OutlinedTextField(
                                        value = holdingAvgBuyInput,
                                        onValueChange = { holdingAvgBuyInput = it },
                                        label = { Text("Avg Buy ($)") },
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                        singleLine = true,
                                        colors = nexoraInputColors(),
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                Button(
                                    onClick = {
                                        val qty = holdingQtyInput.toDoubleOrNull()
                                        val avg = holdingAvgBuyInput.toDoubleOrNull()
                                        if (qty != null && qty > 0.0 && avg != null && avg > 0.0) {
                                            platformViewModel.addPortfolioHolding(holdingSymbol, qty, avg)
                                            holdingQtyInput = ""
                                            holdingAvgBuyInput = ""
                                        }
                                    },
                                    shape = RoundedCornerShape(999.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = SwissPrimaryBlue),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                        .testTag("prism_add_holding_button")
                                ) {
                                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Add Holding to Portfolio", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }

                    if (valuations.isEmpty()) {
                        item(key = "portfolio_empty") {
                            NexoraSwissCard {
                                Text(
                                    text = "No holdings added yet. Record your spot positions above to calculate live P&L and portfolio allocation.",
                                    fontFamily = InterFontFamily,
                                    fontSize = 13.sp,
                                    color = SwissTextSecondary,
                                    modifier = Modifier.padding(18.dp)
                                )
                            }
                        }
                    } else {
                        items(valuations, key = { it.first.id }) { (holding, liveVal, costVal) ->
                            val pnl = liveVal - costVal
                            val pnlPct = if (costVal > 0.0) (pnl / costVal) * 100.0 else 0.0
                            val up = pnl >= 0.0
                            NexoraSwissCard {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "${holding.symbol} · ${String.format(Locale.US, "%.4f", holding.quantity)} units",
                                            fontFamily = SpaceGroteskFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 15.sp,
                                            color = SwissTextPrimary
                                        )
                                        Text(
                                            text = "Avg $${formatUsdPrice(holding.avgBuyPriceUsd)} · Live $${formatUsdPrice(assetPriceMap[holding.symbol] ?: holding.avgBuyPriceUsd)}",
                                            fontFamily = JetBrainsMonoFontFamily,
                                            fontSize = 10.5.sp,
                                            color = SwissTextSecondary
                                        )
                                    }
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(
                                            text = "$${String.format(Locale.US, "%,.2f", liveVal)}",
                                            fontFamily = JetBrainsMonoFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp,
                                            color = SwissTextPrimary
                                        )
                                        Text(
                                            text = "${formatSignedUsd(pnl)} (${String.format(Locale.US, "%+.1f%%", pnlPct)})",
                                            fontFamily = JetBrainsMonoFontFamily,
                                            fontSize = 10.5.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = if (up) SwissEmerald else SwissCoral
                                        )
                                    }
                                    IconButton(onClick = { platformViewModel.deletePortfolioHolding(holding.id) }) {
                                        Icon(Icons.Default.Delete, contentDescription = "Delete Holding", tint = SwissCoral)
                                    }
                                }
                            }
                        }
                    }
                }
                else -> {
                    item(key = "prism_api_studio_panel") {
                        PrismApiStudioSection(
                            feedStatus = feedStatus,
                            lastSyncedLabel = lastSyncedLabel,
                            onPingLiveFeed = { platformViewModel.refreshPrismMarketFeed() }
                        )
                    }
                }
            }
        }
    }

    qrWalletForDialog?.let { (label, address, chain) ->
        UniversalQrDialog(
            initialContent = address,
            initialTitle = "$label ($chain)",
            centerBadge = chain,
            onDismiss = { qrWalletForDialog = null }
        )
    }
}

private fun formatUsdPrice(value: Double): String = when {
    value >= 1000 -> String.format(Locale.US, "%,.2f", value)
    value >= 1 -> String.format(Locale.US, "%.2f", value)
    else -> String.format(Locale.US, "%.4f", value)
}

private fun formatCompactUsd(value: Double): String = when {
    value >= 1_000_000_000_000.0 -> String.format(Locale.US, "%.2fT", value / 1_000_000_000_000.0)
    value >= 1_000_000_000.0 -> String.format(Locale.US, "%.1fB", value / 1_000_000_000.0)
    value >= 1_000_000.0 -> String.format(Locale.US, "%.1fM", value / 1_000_000.0)
    else -> String.format(Locale.US, "%.0f", value)
}

private fun formatSignedUsd(value: Double): String {
    val sign = if (value >= 0.0) "+" else "-"
    return "$sign$${String.format(Locale.US, "%,.2f", kotlin.math.abs(value))}"
}
