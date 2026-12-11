package com.example.ui.screens.platform

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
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
import java.util.Locale

private data class LabsResearchReport(
    val id: String,
    val category: String,
    val badge: String,
    val title: String,
    val readMinutes: Int,
    val summary: String,
    val metrics: List<Pair<String, String>>,
    val chartLabel: String,
    val chartSeries: List<Float>,
    val bodyParagraphs: List<String>
)

private val prismLabsReports = listOf(
    LabsResearchReport(
        id = "lab_liquidity_2026",
        category = "Market Structure",
        badge = "PRISM DATA",
        title = "Cross-Venue Liquidity Depth & Slippage Regimes",
        readMinutes = 6,
        summary = "How order-book concentration shifts during high-volatility sessions across major spot and perpetual venues.",
        metrics = listOf("MEDIAN SPREAD" to "1.4 bps", "DEPTH RATIO" to "2.8×", "RECOVERY" to "19 min"),
        chartLabel = "Normalized ±0.5% Order-Book Depth Index (7-Session Window)",
        chartSeries = listOf(0.84f, 0.78f, 0.42f, 0.56f, 0.71f, 0.88f, 0.93f),
        bodyParagraphs = listOf(
            "NEXORA Prism telemetry shows that order-book depth within ±0.5% of mid-price compresses rapidly within the first 90 seconds of macro catalysts before market makers widen quotes and replenish inventory.",
            "Splitting institutional execution into TWAP windows of 12–18 minutes reduces realized slippage by up to 41% compared to single-block market sweeps during volatile sessions.",
            "Watchlist pairs with strong stablecoin settlement liquidity recover normalized bid-ask spreads nearly 3× faster than thin mid-cap pools."
        )
    ),
    LabsResearchReport(
        id = "lab_entity_flows",
        category = "On-Chain Flows",
        badge = "BETA BRIEF",
        title = "Treasury & Exchange Netflow Divergence Signals",
        readMinutes = 5,
        summary = "Tracking labeled exchange reserves against cold-wallet accumulation to separate structural demand from short-term leverage.",
        metrics = listOf("NET FLOW" to "-14.2k BTC", "COHORTS" to "84 Active", "LAG" to "4.2 hrs"),
        chartLabel = "7-Day Cold-Storage Accumulation Momentum",
        chartSeries = listOf(0.35f, 0.44f, 0.49f, 0.62f, 0.58f, 0.76f, 0.89f),
        bodyParagraphs = listOf(
            "When labeled exchange balances decline concurrently with flat funding rates, spot accumulation typically dominates derivatives positioning.",
            "NEXORA Prism entity labeling distinguishes cold-storage consolidations from genuine external outflows, reducing false whale-alert noise.",
            "Analysts combine netflow divergence with 24-hour volume ratios to detect early trend inflection zones."
        )
    ),
    LabsResearchReport(
        id = "lab_sentinel_heuristics",
        category = "DeFi Risk",
        badge = "SENTINEL",
        title = "Anatomy of Permit2 & Approval Drainer Patterns",
        readMinutes = 7,
        summary = "Empirical breakdown of lookalike domains, unverified approval signatures, and defensive pre-sign checks.",
        metrics = listOf("VECTORS" to "6 Core", "LATENCY" to "<12 ms", "DEFENSE" to "Pre-Sign"),
        chartLabel = "Pre-Sign Heuristic Detection Rate Across Drainer Families",
        chartSeries = listOf(0.68f, 0.74f, 0.81f, 0.85f, 0.90f, 0.94f, 0.97f),
        bodyParagraphs = listOf(
            "Over 68% of retail wallet compromises stem from deceptive off-chain signature prompts or lookalike punycode domains mimicking legitimate airdrop claim portals.",
            "NEXORA Sentinel inspects address checksum integrity, zero/burn sink patterns, transport security, and phishing domain heuristics locally before any transaction leaves your device.",
            "Pairing hardware confirmation with explicit allowance caps eliminates unbounded spender exposure."
        )
    ),
    LabsResearchReport(
        id = "lab_ai_systems_routing",
        category = "AI Systems",
        badge = "LABS PAPER",
        title = "Deterministic Local Tools + Cloud LLM Routing Architecture",
        readMinutes = 6,
        summary = "Benchmarking latency, privacy, and token savings when deterministic math, PDF, and regex tasks stay on-device.",
        metrics = listOf("LOCAL SPEED" to "<4 ms", "TOKEN SAVED" to "63%", "PRIVACY" to "Zero-Upload"),
        chartLabel = "End-to-End Task Latency Reduction via Hybrid Local Offload",
        chartSeries = listOf(0.30f, 0.46f, 0.59f, 0.72f, 0.80f, 0.87f, 0.95f),
        bodyParagraphs = listOf(
            "Routing deterministic tasks—such as EMI amortization, cryptographic hashing, PDF assembly, and unit conversions—directly to local Kotlin routines eliminates network round-trips and keeps sensitive files strictly on-device.",
            "Hybrid routing reserves cloud LLM reasoning for open-ended synthesis, study flashcard extraction, and multi-document analysis, cutting average credit consumption by more than half.",
            "NEXORA's unified platform architecture applies this principle across Prism telemetry, Tools local pipelines, and Academy offline study."
        )
    ),
    LabsResearchReport(
        id = "lab_protocol_audits",
        category = "Protocol Audits",
        badge = "AUDIT BRIEF",
        title = "Smart Contract Upgradeability & Timelock Invariants",
        readMinutes = 8,
        summary = "Checklist of proxy storage collision traps, multisig threshold governance, and pause-guardian safety rails.",
        metrics = listOf("INVARIANTS" to "14 Rules", "TIMELOCK" to "48h Min", "COVERAGE" to "EVM / L2"),
        chartLabel = "Protocol Governance Resilience Score vs. Timelock Delay",
        chartSeries = listOf(0.28f, 0.45f, 0.61f, 0.73f, 0.82f, 0.91f, 0.96f),
        bodyParagraphs = listOf(
            "Unbounded admin privileges remain the single largest non-market risk in modern DeFi protocols. Enforcing a minimum 48-hour timelock gives liquidity providers a credible exit window.",
            "Storage layout collisions during UUPS or transparent proxy upgrades can silently overwrite owner slots unless automated storage-gap verification runs in CI.",
            "NEXORA Labs recommends pairing multi-party hardware signers with emergency pause-only guardians that cannot move user principal."
        )
    )
)

@Composable
fun NexoraLabsScreen(
    platformViewModel: NexoraPlatformViewModel,
    onNavigate: (String) -> Unit,
    onBack: () -> Unit,
    userName: String? = null,
    userEmail: String? = null,
    onDiscussInChat: (String) -> Unit,
    onGenerateFlashcards: (String) -> Unit
) {
    val context = LocalContext.current
    val bookmarked by platformViewModel.bookmarkedLabIds.collectAsStateWithLifecycle()
    val labsStates by platformViewModel.labsStates.collectAsStateWithLifecycle()
    val prismAssets by platformViewModel.prismAssets.collectAsStateWithLifecycle()

    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Research Papers", "Live Sandbox", "Experiment Studio", "Innovation Tracker")
    var selectedCategory by remember { mutableStateOf("All") }
    var activeReport by remember { mutableStateOf<LabsResearchReport?>(null) }

    // Experiment 1: Drawdown & Volatility Simulator
    var capitalSlider by remember { mutableFloatStateOf(10000f) }
    var drawdownSlider by remember { mutableFloatStateOf(25f) }

    // Experiment 2: Prompt & Token Cost Estimator
    var promptDraft by remember { mutableStateOf("Analyze BTC order-book liquidity and compare 24h volatility across top L1 chains.") }

    // Experiment 3: Live Regex Pattern Lab
    var regexPattern by remember { mutableStateOf("0x[a-fA-F0-9]{8,40}") }
    var regexSample by remember { mutableStateOf("Treasury wallet 0x71C7656EC7ab88b098defB751B7401B5f6d8976F transferred 12 ETH.") }

    // Experiment note drafts keyed by itemId
    val expNoteDrafts = remember { mutableStateMapOf<String, String>() }

    BackHandler(enabled = activeReport != null) {
        activeReport = null
    }

    NexoraDivisionScaffold(
        title = "NEXORA Labs",
        badgeLabel = "RESEARCH & EXPERIMENTAL SANDBOX",
        currentRoute = "nexora_labs",
        onNavigate = onNavigate,
        onBack = {
            if (activeReport != null) activeReport = null else onBack()
        },
        badgeColor = SwissAmber,
        userName = userName,
        userEmail = userEmail,
        showBackOverride = activeReport != null
    ) { contentPadding ->
        val report = activeReport
        if (report != null) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(contentPadding),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 28.dp)
            ) {
                item(key = "report_header") {
                    NexoraSwissCard {
                        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(shape = RoundedCornerShape(999.dp), color = SwissBlueWash) {
                                    Text(
                                        text = "${report.badge} · ${report.readMinutes} MIN READ",
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = SwissPrimaryBlue,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                                IconButton(onClick = { platformViewModel.toggleLabBookmark(report.id) }) {
                                    Icon(
                                        imageVector = if (report.id in bookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                                        contentDescription = "Bookmark Report",
                                        tint = SwissPrimaryBlue
                                    )
                                }
                            }
                            Text(
                                text = report.title,
                                fontFamily = SpaceGroteskFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 21.sp,
                                lineHeight = 27.sp,
                                color = SwissTextPrimary
                            )
                            Text(
                                text = report.summary,
                                fontFamily = InterFontFamily,
                                fontSize = 13.5.sp,
                                color = SwissTextSecondary
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                report.metrics.forEach { (k, v) ->
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = SwissBlueWash,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Column(modifier = Modifier.padding(10.dp)) {
                                            Text(k, fontFamily = JetBrainsMonoFontFamily, fontSize = 9.sp, color = SwissTextSecondary)
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Text(v, fontFamily = JetBrainsMonoFontFamily, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = SwissPrimaryBlue)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                item(key = "report_chart") {
                    NexoraSwissCard {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = report.chartLabel,
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = SwissPrimaryBlue
                            )
                            LabsTelemetryChart(
                                series = report.chartSeries,
                                lineColor = SwissPrimaryBlue,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(130.dp)
                            )
                        }
                    }
                }

                items(report.bodyParagraphs) { paragraph ->
                    NexoraSwissCard {
                        Text(
                            text = paragraph,
                            fontFamily = InterFontFamily,
                            fontSize = 14.5.sp,
                            lineHeight = 22.sp,
                            color = SwissTextPrimary,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }

                item(key = "report_actions") {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = {
                                onGenerateFlashcards(
                                    "Create study flashcards from NEXORA Labs report '${report.title}': ${report.summary} Key points: ${report.bodyParagraphs.joinToString(" ")}"
                                )
                            },
                            shape = RoundedCornerShape(999.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = SwissViolet),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 50.dp)
                                .testTag("labs_generate_flashcards_button")
                        ) {
                            Icon(Icons.Default.Style, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Generate Study Flashcards From Report", fontWeight = FontWeight.Bold)
                        }

                        OutlinedButton(
                            onClick = {
                                onDiscussInChat("Summarize key takeaways and actionable risk metrics from NEXORA Labs report: ${report.title}")
                            },
                            shape = RoundedCornerShape(999.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                        ) {
                            Icon(Icons.Default.ChatBubble, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Analyze Further in NEXORA AI Chat", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        } else {
            val filteredReports = remember(selectedCategory) {
                if (selectedCategory == "All") prismLabsReports
                else prismLabsReports.filter { it.category == selectedCategory }
            }
            val topPrismAsset = prismAssets.firstOrNull()

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(contentPadding),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 28.dp)
            ) {
                item(key = "labs_banner") {
                    NexoraSectionBanner(
                        icon = Icons.Default.Science,
                        eyebrow = if (topPrismAsset != null) "PRISM LIVE · ${topPrismAsset.symbol} $${String.format(Locale.US, "%,.0f", topPrismAsset.priceUsd)}" else "EARLY RESEARCH & PROTOTYPES",
                        title = "Research Reports & Live Prototypes",
                        subtitle = "Prism-backed research across 5 domains, interactive lab sandboxes, Room-saved notes & graduation votes.",
                        accentColor = SwissAmber
                    )
                }

                item(key = "labs_tabs") {
                    NexoraDivisionTabRow(
                        tabs = tabs,
                        selectedIndex = selectedTab,
                        onSelect = { selectedTab = it },
                        accentColor = SwissPrimaryBlue
                    )
                }

                when (selectedTab) {
                    0 -> {
                    item(key = "labs_cat_chips") {
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf("All", "Market Structure", "On-Chain Flows", "DeFi Risk", "AI Systems", "Protocol Audits").forEach { cat ->
                                FilterChip(
                                    selected = selectedCategory == cat,
                                    onClick = { selectedCategory = cat },
                                    label = { Text(cat, fontSize = 11.5.sp) }
                                )
                            }
                        }
                    }

                    items(filteredReports, key = { it.id }) { rep ->
                        val isSaved = rep.id in bookmarked
                        NexoraSwissCard(
                            modifier = Modifier
                                .clickable { activeReport = rep }
                                .testTag("labs_report_${rep.id}")
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(shape = RoundedCornerShape(999.dp), color = SwissAmberWash) {
                                        Text(
                                            text = "${rep.badge} · ${rep.category.uppercase()}",
                                            fontFamily = JetBrainsMonoFontFamily,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = SwissAmber,
                                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                        )
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = "${rep.readMinutes} min",
                                            fontFamily = JetBrainsMonoFontFamily,
                                            fontSize = 10.5.sp,
                                            color = SwissTextSecondary
                                        )
                                        IconButton(
                                            onClick = { platformViewModel.toggleLabBookmark(rep.id) },
                                            modifier = Modifier.size(36.dp)
                                        ) {
                                            Icon(
                                                imageVector = if (isSaved) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                                                contentDescription = "Bookmark Report",
                                                tint = if (isSaved) SwissPrimaryBlue else SwissTextSecondary,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                }
                                Text(
                                    text = rep.title,
                                    fontFamily = SpaceGroteskFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.5.sp,
                                    color = SwissTextPrimary
                                )
                                Text(
                                    text = rep.summary,
                                    fontFamily = InterFontFamily,
                                    fontSize = 13.sp,
                                    color = SwissTextSecondary
                                )
                            }
                        }
                    }
                    }
                    1 -> {
                    // Experiment 1: Drawdown & Recovery Simulator
                    item(key = "exp_drawdown") {
                        val expId = "exp_drawdown_lab"
                        val state = labsStates[expId]
                        val remaining = capitalSlider * (1f - drawdownSlider / 100f)
                        val requiredGainPct = if (drawdownSlider < 99f) (drawdownSlider / (100f - drawdownSlider)) * 100f else 999f
                        NexoraSwissCard {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("Drawdown Recovery Lab", fontFamily = SpaceGroteskFontFamily, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = SwissTextPrimary)
                                    Surface(shape = RoundedCornerShape(999.dp), color = SwissAmberWash) {
                                        Text("ALPHA", fontFamily = JetBrainsMonoFontFamily, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = SwissAmber, modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp))
                                    }
                                }
                                Text("Capital: $${String.format(Locale.US, "%,.0f", capitalSlider)}", fontFamily = JetBrainsMonoFontFamily, fontSize = 12.sp, color = SwissTextSecondary)
                                Slider(value = capitalSlider, onValueChange = { capitalSlider = it }, valueRange = 1000f..100000f)
                                Text("Drawdown Shock: -${drawdownSlider.toInt()}%", fontFamily = JetBrainsMonoFontFamily, fontSize = 12.sp, color = SwissCoral)
                                Slider(value = drawdownSlider, onValueChange = { drawdownSlider = it }, valueRange = 5f..85f)
                                Surface(shape = RoundedCornerShape(12.dp), color = SwissBlueWash, modifier = Modifier.fillMaxWidth()) {
                                    Text(
                                        text = String.format(Locale.US, "Remaining: $%,.0f · Gain needed to break even: +%.1f%%", remaining, requiredGainPct),
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.5.sp,
                                        color = SwissPrimaryBlue,
                                        modifier = Modifier.padding(12.dp)
                                    )
                                }
                                ExperimentFeedbackFooter(
                                    expId = expId,
                                    isBookmarked = state?.isBookmarked == true,
                                    votes = state?.graduationVotes ?: 0,
                                    savedNote = state?.userNotes ?: "",
                                    draftNote = expNoteDrafts[expId] ?: (state?.userNotes ?: ""),
                                    onDraftChange = { expNoteDrafts[expId] = it },
                                    onToggleBookmark = { platformViewModel.toggleLabBookmark(expId) },
                                    onVote = { platformViewModel.voteLabGraduation(expId) },
                                    onSaveNote = { note ->
                                        platformViewModel.saveLabNote(expId, note)
                                        Toast.makeText(context, "Lab note saved!", Toast.LENGTH_SHORT).show()
                                    }
                                )
                            }
                        }
                    }

                    // Experiment 2: Prompt Token & Credit Estimator
                    item(key = "exp_token_estimator") {
                        val expId = "exp_token_lab"
                        val state = labsStates[expId]
                        val words = promptDraft.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }.size
                        val estTokens = (words * 1.35).toInt().coerceAtLeast(if (promptDraft.isBlank()) 0 else 1)
                        val estCredits = ((estTokens / 250) + 1).coerceAtLeast(1)
                        NexoraSwissCard {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("Prompt Token & Credit Lab", fontFamily = SpaceGroteskFontFamily, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = SwissTextPrimary)
                                    Surface(shape = RoundedCornerShape(999.dp), color = SwissEmeraldWash) {
                                        Text("BETA", fontFamily = JetBrainsMonoFontFamily, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = SwissEmerald, modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp))
                                    }
                                }
                                OutlinedTextField(
                                    value = promptDraft,
                                    onValueChange = { promptDraft = it },
                                    label = { Text("Draft prompt to profile") },
                                    minLines = 2,
                                    colors = nexoraInputColors(),
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Text(
                                    text = "$words words · ~$estTokens tokens · Est. $estCredits CR",
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.5.sp,
                                    color = SwissEmerald
                                )
                                ExperimentFeedbackFooter(
                                    expId = expId,
                                    isBookmarked = state?.isBookmarked == true,
                                    votes = state?.graduationVotes ?: 0,
                                    savedNote = state?.userNotes ?: "",
                                    draftNote = expNoteDrafts[expId] ?: (state?.userNotes ?: ""),
                                    onDraftChange = { expNoteDrafts[expId] = it },
                                    onToggleBookmark = { platformViewModel.toggleLabBookmark(expId) },
                                    onVote = { platformViewModel.voteLabGraduation(expId) },
                                    onSaveNote = { note ->
                                        platformViewModel.saveLabNote(expId, note)
                                        Toast.makeText(context, "Lab note saved!", Toast.LENGTH_SHORT).show()
                                    }
                                )
                            }
                        }
                    }

                    // Experiment 3: Live Regex Pattern Lab
                    item(key = "exp_regex_lab") {
                        val expId = "exp_regex_sandbox"
                        val state = labsStates[expId]
                        val regexMatchReport = remember(regexPattern, regexSample) {
                            runCatching {
                                val matches = Regex(regexPattern).findAll(regexSample).map { it.value }.toList()
                                if (matches.isEmpty()) "0 matches found"
                                else "${matches.size} match(es): ${matches.joinToString(", ")}"
                            }.getOrElse { "Invalid regex: ${it.message}" }
                        }
                        NexoraSwissCard {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("Live Regex Pattern Sandbox", fontFamily = SpaceGroteskFontFamily, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = SwissTextPrimary)
                                    Surface(shape = RoundedCornerShape(999.dp), color = SwissBlueWash) {
                                        Text("GRADUATED", fontFamily = JetBrainsMonoFontFamily, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = SwissPrimaryBlue, modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp))
                                    }
                                }
                                OutlinedTextField(
                                    value = regexPattern,
                                    onValueChange = { regexPattern = it },
                                    label = { Text("Regex Pattern") },
                                    singleLine = true,
                                    colors = nexoraInputColors(),
                                    modifier = Modifier.fillMaxWidth()
                                )
                                OutlinedTextField(
                                    value = regexSample,
                                    onValueChange = { regexSample = it },
                                    label = { Text("Sample Text") },
                                    minLines = 2,
                                    colors = nexoraInputColors(),
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (regexMatchReport.startsWith("Invalid")) SwissCoralWash else SwissEmeraldWash,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = regexMatchReport,
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontSize = 12.sp,
                                        color = if (regexMatchReport.startsWith("Invalid")) SwissCoral else SwissEmerald,
                                        modifier = Modifier.padding(12.dp)
                                    )
                                }
                                ExperimentFeedbackFooter(
                                    expId = expId,
                                    isBookmarked = state?.isBookmarked == true,
                                    votes = state?.graduationVotes ?: 0,
                                    savedNote = state?.userNotes ?: "",
                                    draftNote = expNoteDrafts[expId] ?: (state?.userNotes ?: ""),
                                    onDraftChange = { expNoteDrafts[expId] = it },
                                    onToggleBookmark = { platformViewModel.toggleLabBookmark(expId) },
                                    onVote = { platformViewModel.voteLabGraduation(expId) },
                                    onSaveNote = { note ->
                                        platformViewModel.saveLabNote(expId, note)
                                        Toast.makeText(context, "Lab note saved!", Toast.LENGTH_SHORT).show()
                                    }
                                )
                            }
                        }
                    }
                    }
                    2 -> {
                        item(key = "labs_experiment_studio") {
                            LabsExperimentStudioSection(
                                savedLog = labsStates["exp_studio_log"]?.userNotes ?: "",
                                onSaveExperimentLog = { log -> platformViewModel.saveLabNote("exp_studio_log", log) },
                                onAskAiResearchAssistant = onDiscussInChat
                            )
                        }
                    }
                    else -> {
                        item(key = "labs_innovation_tracker") {
                            LabsInnovationTrackerSection(
                                labsStates = labsStates,
                                onVoteGraduation = { id -> platformViewModel.voteLabGraduation(id) },
                                onAskAiResearchAssistant = onDiscussInChat
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LabsTelemetryChart(
    series: List<Float>,
    lineColor: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        if (series.size < 2) return@Canvas
        val padH = 12f
        val padV = 12f
        val usableW = (size.width - padH * 2).coerceAtLeast(1f)
        val usableH = (size.height - padV * 2).coerceAtLeast(1f)

        // Subtle horizontal guide rules
        for (i in 0..3) {
            val y = padV + (usableH / 3f) * i
            drawLine(
                color = lineColor.copy(alpha = 0.14f),
                start = Offset(padH, y),
                end = Offset(size.width - padH, y),
                strokeWidth = 1.5f
            )
        }

        val stepX = usableW / (series.size - 1).coerceAtLeast(1)
        val path = Path()
        series.forEachIndexed { idx, v ->
            val clamped = v.coerceIn(0f, 1f)
            val x = padH + idx * stepX
            val y = padV + usableH * (1f - clamped)
            if (idx == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        drawPath(
            path = path,
            color = lineColor,
            style = Stroke(width = 5f, cap = StrokeCap.Round)
        )
        series.forEachIndexed { idx, v ->
            val clamped = v.coerceIn(0f, 1f)
            val x = padH + idx * stepX
            val y = padV + usableH * (1f - clamped)
            drawCircle(color = lineColor, radius = 7f, center = Offset(x, y))
            drawCircle(color = Color.White, radius = 3.5f, center = Offset(x, y))
        }
    }
}

@Composable
private fun ExperimentFeedbackFooter(
    expId: String,
    isBookmarked: Boolean,
    votes: Int,
    savedNote: String,
    draftNote: String,
    onDraftChange: (String) -> Unit,
    onToggleBookmark: () -> Unit,
    onVote: () -> Unit,
    onSaveNote: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedButton(
                onClick = onVote,
                shape = RoundedCornerShape(999.dp),
                modifier = Modifier.testTag("labs_vote_$expId")
            ) {
                Icon(Icons.Default.ThumbUp, contentDescription = null, modifier = Modifier.size(15.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Graduate Vote ($votes)", fontFamily = JetBrainsMonoFontFamily, fontSize = 11.sp)
            }
            IconButton(onClick = onToggleBookmark) {
                Icon(
                    imageVector = if (isBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                    contentDescription = "Bookmark Experiment",
                    tint = if (isBookmarked) SwissPrimaryBlue else SwissTextSecondary
                )
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = draftNote,
                onValueChange = onDraftChange,
                label = { Text("Lab Test Notes") },
                singleLine = true,
                colors = nexoraInputColors(),
                modifier = Modifier.weight(1f)
            )
            IconButton(
                onClick = { onSaveNote(draftNote) },
                enabled = draftNote != savedNote || draftNote.isNotBlank()
            ) {
                Icon(Icons.Default.Save, contentDescription = "Save Lab Note", tint = SwissPrimaryBlue)
            }
        }
    }
}
