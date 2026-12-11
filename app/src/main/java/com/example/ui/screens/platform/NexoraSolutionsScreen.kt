package com.example.ui.screens.platform

import android.content.Intent
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Engineering
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.TrackChanges
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.SpaceGroteskFontFamily
import com.example.ui.theme.SwissBlueWash
import com.example.ui.theme.SwissCoral
import com.example.ui.theme.SwissEmerald
import com.example.ui.theme.SwissEmeraldWash
import com.example.ui.theme.SwissPrimaryBlue
import com.example.ui.theme.SwissSurfaceSubtle
import com.example.ui.theme.SwissTextPrimary
import com.example.ui.theme.SwissTextSecondary
import com.example.ui.theme.SwissViolet
import com.example.ui.viewmodel.NexoraPlatformViewModel
import java.util.Locale

private data class SolutionsTrackSpec(
    val title: String,
    val rangeLabel: String,
    val timelineLabel: String,
    val description: String
)

private val solutionsTracks = listOf(
    SolutionsTrackSpec(
        "Mobile App",
        "$4.8k – $18k+",
        "4–10 wks",
        "Native Android / cross-platform apps with offline Room/Firestore sync, push notifications, and Play Store release."
    ),
    SolutionsTrackSpec(
        "Web Application",
        "$3.6k – $15k+",
        "3–8 wks",
        "Responsive SaaS web apps, customer portals, and high-conversion product sites with clean Neo-Swiss UX."
    ),
    SolutionsTrackSpec(
        "Internal Portal",
        "$3.2k – $12k+",
        "3–7 wks",
        "Operations dashboards, RBAC admin panels, inventory/CRM tools, and audit trails tailored to your team."
    ),
    SolutionsTrackSpec(
        "Workflow Automation",
        "$2.2k – $8k+",
        "2–5 wks",
        "Automated pipelines connecting APIs, webhooks, AI document extraction, reporting, and scheduled alerts."
    ),
    SolutionsTrackSpec(
        "Payments & API",
        "$2.6k – $9k+",
        "2–6 wks",
        "Checkout gateways, subscription billing, webhook verification, and secure backend API integrations."
    ),
    SolutionsTrackSpec(
        "AI Development",
        "$4.2k – $16k+",
        "3–8 wks",
        "AI chat interfaces, knowledge assistants, document analysis systems, RAG search, and workflow agents."
    ),
    SolutionsTrackSpec(
        "UI/UX & Cloud",
        "$2.8k – $10k+",
        "2–6 wks",
        "Design systems, database architecture, API design, cloud deployment, security audits, and technical consulting."
    )
)

private val availableModules = listOf(
    "Auth & RBAC",
    "Payments & Billing",
    "Admin Dashboard",
    "AI Workflows",
    "Offline Sync",
    "Analytics & Reports",
    "Security Audit & QA",
    "Cloud CI/CD & SLA"
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun NexoraSolutionsScreen(
    platformViewModel: NexoraPlatformViewModel,
    onNavigate: (String) -> Unit,
    onBack: () -> Unit,
    userName: String? = null,
    userEmail: String? = null
) {
    val context = LocalContext.current
    val briefs by platformViewModel.solutionsBriefs.collectAsStateWithLifecycle()

    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Services", "Scope & Quote", "Client Portal")

    // Interactive Scoping Wizard State
    var clientName by remember { mutableStateOf("") }
    var projectTitle by remember { mutableStateOf("") }
    var selectedTrack by remember { mutableStateOf("Mobile App") }
    var selectedModules by remember { mutableStateOf(setOf("Auth & RBAC", "Admin Dashboard")) }
    var designTier by remember { mutableStateOf("Neo-Swiss Pro") }
    var accelerated by remember { mutableStateOf(false) }
    var notes by remember { mutableStateOf("") }
    var searchTrackingCode by remember { mutableStateOf("") }

    // Inline change-request editor states keyed by brief id
    val editingBriefIds = remember { mutableStateMapOf<Long, Boolean>() }
    val briefNotesDrafts = remember { mutableStateMapOf<Long, String>() }

    // Pending PDF payload
    var pendingPdfTitle by remember { mutableStateOf("NEXORA Solutions Brief") }
    var pendingPdfSubtitle by remember { mutableStateOf("NEXORA Solutions · Custom Engineering Estimate") }
    var pendingPdfLines by remember { mutableStateOf<List<String>>(emptyList()) }

    val exportBriefPdfLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/pdf")
    ) { uri ->
        if (uri != null) {
            writeLocalPdfDocument(
                context = context,
                targetUri = uri,
                title = pendingPdfTitle,
                subtitle = pendingPdfSubtitle,
                bodyLines = pendingPdfLines
            ).onSuccess {
                Toast.makeText(context, "Brief PDF saved locally!", Toast.LENGTH_SHORT).show()
            }.onFailure {
                Toast.makeText(context, "PDF export failed: ${it.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    val estimate = remember(selectedTrack, selectedModules, designTier, accelerated) {
        platformViewModel.estimateSolutionsScope(selectedTrack, selectedModules, designTier, accelerated)
    }

    val filteredBriefs = remember(briefs, searchTrackingCode) {
        if (searchTrackingCode.isBlank()) briefs
        else briefs.filter {
            it.trackingCode.contains(searchTrackingCode, ignoreCase = true) ||
                it.projectTitle.contains(searchTrackingCode, ignoreCase = true) ||
                it.clientName.contains(searchTrackingCode, ignoreCase = true)
        }
    }

    NexoraDivisionScaffold(
        title = "NEXORA Solutions",
        badgeLabel = "CUSTOM BUILDS · SCOPING & TRACKING",
        currentRoute = "nexora_solutions",
        onNavigate = onNavigate,
        onBack = onBack,
        badgeColor = SwissViolet,
        userName = userName,
        userEmail = userEmail
    ) { contentPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(contentPadding),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(bottom = 28.dp)
        ) {
            item(key = "solutions_banner") {
                NexoraSectionBanner(
                    icon = Icons.Default.Engineering,
                    eyebrow = "TRANSPARENT ENGINEERING DESK",
                    title = "Custom Software, Apps & Automation",
                    subtitle = "Explore service tracks, compute milestone quotes, export PDF briefs, and track builds by NXR-SOL code.",
                    accentColor = SwissViolet
                )
            }

            item(key = "solutions_tabs") {
                NexoraDivisionTabRow(
                    tabs = tabs,
                    selectedIndex = selectedTab,
                    onSelect = { selectedTab = it },
                    accentColor = SwissViolet
                )
            }

            when (selectedTab) {
                0 -> {
                    items(solutionsTracks, key = { it.title }) { track ->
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
                                    Text(
                                        text = track.title,
                                        fontFamily = SpaceGroteskFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.5.sp,
                                        color = SwissTextPrimary
                                    )
                                    Surface(shape = RoundedCornerShape(999.dp), color = SwissBlueWash) {
                                        Text(
                                            text = "${track.rangeLabel} · ${track.timelineLabel}",
                                            fontFamily = JetBrainsMonoFontFamily,
                                            fontSize = 10.5.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = SwissPrimaryBlue,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = track.description,
                                    fontFamily = InterFontFamily,
                                    fontSize = 13.sp,
                                    color = SwissTextSecondary
                                )
                                Button(
                                    onClick = {
                                        selectedTrack = track.title
                                        selectedTab = 1
                                    },
                                    shape = RoundedCornerShape(999.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = SwissPrimaryBlue),
                                    modifier = Modifier.heightIn(min = 44.dp)
                                ) {
                                    Text("Scope ${track.title}", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                }
                            }
                        }
                    }
                }

                1 -> {
                    item(key = "solutions_wizard") {
                        NexoraSwissCard {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Text(
                                    text = "Project Brief & Scope Estimator",
                                    fontFamily = SpaceGroteskFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 17.sp,
                                    color = SwissTextPrimary
                                )
                                OutlinedTextField(
                                    value = clientName,
                                    onValueChange = { clientName = it },
                                    label = { Text("Client / Organization Name") },
                                    singleLine = true,
                                    colors = nexoraInputColors(),
                                    modifier = Modifier.fillMaxWidth()
                                )
                                OutlinedTextField(
                                    value = projectTitle,
                                    onValueChange = { projectTitle = it },
                                    label = { Text("Project Title (e.g. Logistics Mobile Portal)") },
                                    singleLine = true,
                                    colors = nexoraInputColors(),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("solutions_project_title_input")
                                )

                                Text("Build Track", fontFamily = InterFontFamily, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = SwissTextPrimary)
                                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    solutionsTracks.forEach { t ->
                                        FilterChip(
                                            selected = selectedTrack == t.title,
                                            onClick = { selectedTrack = t.title },
                                            label = { Text(t.title, fontSize = 12.sp) }
                                        )
                                    }
                                }

                                Text("Required Modules", fontFamily = InterFontFamily, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = SwissTextPrimary)
                                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    availableModules.forEach { mod ->
                                        val active = mod in selectedModules
                                        FilterChip(
                                            selected = active,
                                            onClick = {
                                                selectedModules = if (active) selectedModules - mod else selectedModules + mod
                                            },
                                            label = { Text(mod, fontSize = 12.sp) },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = SwissBlueWash,
                                                selectedLabelColor = SwissPrimaryBlue
                                            )
                                        )
                                    }
                                }

                                Text("Design & Architecture Tier", fontFamily = InterFontFamily, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = SwissTextPrimary)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    listOf("Standard", "Neo-Swiss Pro", "Enterprise").forEach { tier ->
                                        FilterChip(
                                            selected = designTier == tier,
                                            onClick = { designTier = tier },
                                            label = { Text(tier, fontSize = 11.5.sp) }
                                        )
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("Accelerated Sprint Delivery", fontFamily = InterFontFamily, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = SwissTextPrimary)
                                        Text("Prioritized engineering squad (-25% timeline)", fontFamily = InterFontFamily, fontSize = 11.5.sp, color = SwissTextSecondary)
                                    }
                                    Switch(checked = accelerated, onCheckedChange = { accelerated = it })
                                }

                                OutlinedTextField(
                                    value = notes,
                                    onValueChange = { notes = it },
                                    label = { Text("Goals, integrations, or technical notes") },
                                    minLines = 2,
                                    colors = nexoraInputColors(),
                                    modifier = Modifier.fillMaxWidth()
                                )

                                // Transparent Quote Box
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = SwissBlueWash,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Text(
                                            text = "PRELIMINARY ESTIMATE (SUBJECT TO TECHNICAL REVIEW)",
                                            fontFamily = JetBrainsMonoFontFamily,
                                            fontSize = 9.5.sp,
                                            color = SwissPrimaryBlue
                                        )
                                        Text(
                                            text = String.format(Locale.US, "$%,d – $%,d USD  ·  ~%d weeks", estimate.minUsd, estimate.maxUsd, estimate.estimatedWeeks),
                                            fontFamily = JetBrainsMonoFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 16.sp,
                                            color = SwissTextPrimary
                                        )
                                        val monthlyMaint = (estimate.minUsd * 0.08).toInt().coerceAtLeast(250)
                                        Text(
                                            text = String.format(Locale.US, "Optional Maintenance Retainer: ~$%,d/mo (SLA, security & updates)", monthlyMaint),
                                            fontFamily = JetBrainsMonoFontFamily,
                                            fontSize = 11.sp,
                                            color = SwissEmerald
                                        )
                                        estimate.milestones.forEach { m ->
                                            Text(text = "• $m", fontFamily = InterFontFamily, fontSize = 12.sp, color = SwissTextSecondary)
                                        }
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Button(
                                        onClick = {
                                            val code = platformViewModel.submitSolutionsBrief(
                                                clientName = clientName,
                                                projectTitle = projectTitle,
                                                serviceTrack = selectedTrack,
                                                selectedModules = selectedModules,
                                                designTier = designTier,
                                                accelerated = accelerated,
                                                notes = notes
                                            )
                                            Toast.makeText(context, "Brief saved: $code", Toast.LENGTH_SHORT).show()
                                            projectTitle = ""
                                            notes = ""
                                            selectedTab = 2
                                        },
                                        shape = RoundedCornerShape(999.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = SwissViolet),
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 50.dp)
                                            .testTag("solutions_submit_brief_button")
                                    ) {
                                        Text("Save & Track Brief", fontWeight = FontWeight.Bold)
                                    }

                                    OutlinedButton(
                                        onClick = {
                                            pendingPdfTitle = projectTitle.ifBlank { "NEXORA $selectedTrack Scope" }
                                            pendingPdfSubtitle = "NEXORA Solutions · $designTier · ${if (accelerated) "Accelerated Sprint" else "Standard Cadence"}"
                                            pendingPdfLines = listOf(
                                                "Client: ${clientName.ifBlank { "Client Partner" }}",
                                                "Build Track: $selectedTrack",
                                                "Design Tier: $designTier",
                                                "Selected Modules: ${selectedModules.joinToString(", ").ifBlank { "Core Foundation" }}",
                                                String.format(Locale.US, "Estimated Range: $%,d - $%,d USD (~%d weeks)", estimate.minUsd, estimate.maxUsd, estimate.estimatedWeeks),
                                                "",
                                                "Delivery Milestones:"
                                            ) + estimate.milestones.map { "- $it" } + listOf("", "Technical Notes:", notes.ifBlank { "None provided." })
                                            exportBriefPdfLauncher.launch("nexora_solutions_quote.pdf")
                                        },
                                        shape = RoundedCornerShape(999.dp),
                                        modifier = Modifier
                                            .heightIn(min = 50.dp)
                                            .testTag("solutions_export_quote_pdf")
                                    ) {
                                        Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("PDF")
                                    }
                                }
                            }
                        }
                    }
                }

                2 -> {
                    item(key = "brief_search") {
                        OutlinedTextField(
                            value = searchTrackingCode,
                            onValueChange = { searchTrackingCode = it },
                            label = { Text("Filter by Tracking ID (NXR-SOL-...) or title") },
                            leadingIcon = { Icon(Icons.Default.TrackChanges, contentDescription = null, tint = SwissViolet) },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            colors = nexoraInputColors(),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    if (filteredBriefs.isEmpty()) {
                        item(key = "briefs_empty") {
                            NexoraSwissCard {
                                Column(
                                    modifier = Modifier.padding(20.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = "No Project Briefs Tracked Yet",
                                        fontFamily = SpaceGroteskFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp,
                                        color = SwissTextPrimary
                                    )
                                    Text(
                                        text = "Use the Scope & Quote builder to generate a transparent milestone estimate and unique NXR-SOL tracking code.",
                                        fontFamily = InterFontFamily,
                                        fontSize = 13.sp,
                                        color = SwissTextSecondary
                                    )
                                }
                            }
                        }
                    } else {
                        items(filteredBriefs, key = { it.id }) { brief ->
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
                            val stageIndex = stages.indexOf(brief.status).coerceAtLeast(0)
                            val progress = (stageIndex + 1).toFloat() / stages.size.toFloat()
                            val isEditingNotes = editingBriefIds[brief.id] == true
                            val draftNotes = briefNotesDrafts[brief.id] ?: brief.notes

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
                                        Surface(shape = RoundedCornerShape(999.dp), color = SwissBlueWash) {
                                            Text(
                                                text = brief.trackingCode,
                                                fontFamily = JetBrainsMonoFontFamily,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 11.sp,
                                                color = SwissPrimaryBlue,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                            )
                                        }
                                        Surface(shape = RoundedCornerShape(999.dp), color = SwissEmeraldWash) {
                                            Text(
                                                text = brief.status.uppercase(),
                                                fontFamily = JetBrainsMonoFontFamily,
                                                fontWeight = FontWeight.SemiBold,
                                                fontSize = 10.sp,
                                                color = SwissEmerald,
                                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                            )
                                        }
                                    }

                                    Text(
                                        text = brief.projectTitle,
                                        fontFamily = SpaceGroteskFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp,
                                        color = SwissTextPrimary
                                    )
                                    Text(
                                        text = "${brief.clientName} · ${brief.serviceTrack} · ${brief.designTier}",
                                        fontFamily = InterFontFamily,
                                        fontSize = 12.5.sp,
                                        color = SwissTextSecondary
                                    )
                                    Text(
                                        text = String.format(Locale.US, "Quote: $%,d–$%,d · Est. %d wks", brief.minBudgetUsd, brief.maxBudgetUsd, brief.estimatedWeeks),
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = SwissPrimaryBlue
                                    )
                                    if (brief.selectedModulesCsv.isNotBlank()) {
                                        Text(
                                            text = "Modules: ${brief.selectedModulesCsv}",
                                            fontFamily = InterFontFamily,
                                            fontSize = 12.sp,
                                            color = SwissTextSecondary
                                        )
                                    }

                                    LinearProgressIndicator(
                                        progress = { progress },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(7.dp)
                                            .clip(RoundedCornerShape(999.dp)),
                                        color = SwissEmerald,
                                        trackColor = SwissSurfaceSubtle
                                    )

                                    // 6-Stage Milestone Checklist Pills
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        stages.forEachIndexed { idx, st ->
                                            val done = idx <= stageIndex
                                            Surface(
                                                shape = RoundedCornerShape(999.dp),
                                                color = if (done) SwissEmeraldWash else SwissSurfaceSubtle
                                            ) {
                                                Text(
                                                    text = if (done) "✓ $st" else st,
                                                    fontFamily = JetBrainsMonoFontFamily,
                                                    fontSize = 9.5.sp,
                                                    fontWeight = if (done) FontWeight.Bold else FontWeight.Medium,
                                                    color = if (done) SwissEmerald else SwissTextSecondary,
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                                )
                                            }
                                        }
                                    }

                                    // Change-request notes viewer / inline editor
                                    if (isEditingNotes) {
                                        OutlinedTextField(
                                            value = draftNotes,
                                            onValueChange = { briefNotesDrafts[brief.id] = it },
                                            label = { Text("Change-Request & Technical Notes") },
                                            minLines = 2,
                                            colors = nexoraInputColors(),
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                        Button(
                                            onClick = {
                                                platformViewModel.updateBriefNotes(brief.id, draftNotes)
                                                editingBriefIds[brief.id] = false
                                                Toast.makeText(context, "Change notes updated!", Toast.LENGTH_SHORT).show()
                                            },
                                            shape = RoundedCornerShape(999.dp),
                                            colors = ButtonDefaults.buttonColors(containerColor = SwissPrimaryBlue),
                                            modifier = Modifier.heightIn(min = 42.dp)
                                        ) {
                                            Icon(Icons.Default.Save, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("Save Notes", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                        }
                                    } else if (brief.notes.isNotBlank()) {
                                        Surface(shape = RoundedCornerShape(10.dp), color = SwissSurfaceSubtle, modifier = Modifier.fillMaxWidth()) {
                                            Text(
                                                text = "Notes: ${brief.notes}",
                                                fontFamily = InterFontFamily,
                                                fontSize = 12.sp,
                                                color = SwissTextSecondary,
                                                modifier = Modifier.padding(10.dp)
                                            )
                                        }
                                    }

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        OutlinedButton(
                                            onClick = { platformViewModel.advanceBriefStatus(brief) },
                                            enabled = brief.status != "Maintenance",
                                            shape = RoundedCornerShape(999.dp),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(if (brief.status == "Maintenance") "In Maintenance" else "Advance Stage", fontSize = 12.sp)
                                        }
                                        IconButton(onClick = {
                                            briefNotesDrafts[brief.id] = brief.notes
                                            editingBriefIds[brief.id] = !isEditingNotes
                                        }) {
                                            Icon(Icons.Default.EditNote, contentDescription = "Edit Change Notes", tint = SwissViolet)
                                        }
                                        IconButton(onClick = {
                                            pendingPdfTitle = "${brief.trackingCode} · ${brief.projectTitle}"
                                            pendingPdfSubtitle = "NEXORA Solutions · Status: ${brief.status}"
                                            pendingPdfLines = listOf(
                                                "Tracking Code: ${brief.trackingCode}",
                                                "Client: ${brief.clientName}",
                                                "Track: ${brief.serviceTrack} (${brief.designTier})",
                                                "Modules: ${brief.selectedModulesCsv}",
                                                String.format(Locale.US, "Quote: $%,d - $%,d USD (~%d weeks)", brief.minBudgetUsd, brief.maxBudgetUsd, brief.estimatedWeeks),
                                                "Current Stage: ${brief.status}",
                                                "",
                                                "Change-Request Notes:",
                                                brief.notes.ifBlank { "No additional notes." }
                                            )
                                            exportBriefPdfLauncher.launch("${brief.trackingCode}.pdf")
                                        }) {
                                            Icon(Icons.Default.PictureAsPdf, contentDescription = "Export Brief PDF", tint = SwissCoral)
                                        }
                                        IconButton(onClick = {
                                            val shareBody = buildString {
                                                appendLine("NEXORA Solutions Project Brief")
                                                appendLine("Tracking Code: ${brief.trackingCode}")
                                                appendLine("Client: ${brief.clientName}")
                                                appendLine("Project: ${brief.projectTitle} (${brief.serviceTrack})")
                                                appendLine("Modules: ${brief.selectedModulesCsv}")
                                                appendLine("Estimate: $${brief.minBudgetUsd} - $${brief.maxBudgetUsd} (~${brief.estimatedWeeks} weeks)")
                                                appendLine("Status: ${brief.status}")
                                                if (brief.notes.isNotBlank()) appendLine("Notes: ${brief.notes}")
                                            }
                                            val intent = Intent(Intent.ACTION_SEND).apply {
                                                type = "text/plain"
                                                putExtra(Intent.EXTRA_SUBJECT, "NEXORA Brief ${brief.trackingCode}")
                                                putExtra(Intent.EXTRA_TEXT, shareBody)
                                            }
                                            context.startActivity(Intent.createChooser(intent, "Share NEXORA Brief"))
                                        }) {
                                            Icon(Icons.Default.Share, contentDescription = "Share Brief", tint = SwissPrimaryBlue)
                                        }
                                        IconButton(onClick = { platformViewModel.deleteSolutionsBrief(brief.id) }) {
                                            Icon(Icons.Default.Delete, contentDescription = "Delete Brief", tint = SwissCoral)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
