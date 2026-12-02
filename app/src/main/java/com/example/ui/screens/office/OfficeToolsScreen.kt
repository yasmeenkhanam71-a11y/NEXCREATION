package com.example.ui.screens.office

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material.icons.filled.Work
import androidx.compose.material.icons.filled.Slideshow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.repository.AiRepository
import com.example.service.OfficeArtifact
import com.example.service.OfficeDocType
import com.example.service.OfficeDocumentGenerator
import com.example.ui.components.UpgradeNotificationDialog
import com.example.ui.theme.FuturisticCyanAccent
import com.example.ui.theme.FuturisticGoldLight
import com.example.ui.theme.FuturisticGoldPrimary
import com.example.ui.theme.FuturisticPurpleAccent
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.viewmodel.AuthViewModel
import com.example.util.DeviceMediaFileManager
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OfficeToolsScreen(
    aiRepository: AiRepository,
    authViewModel: AuthViewModel,
    onBack: () -> Unit,
    onNavigateToUpgrade: () -> Unit
) {
    BackHandler { onBack() }

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val currentUser by authViewModel.currentUser.collectAsStateWithLifecycle()

    var selectedTabIndex by remember { mutableIntStateOf(0) }
    var userPrompt by remember { mutableStateOf("") }
    var isGenerating by remember { mutableStateOf(false) }
    var generatedArtifact by remember { mutableStateOf<OfficeArtifact?>(null) }
    var selectedBusinessType by remember { mutableStateOf(OfficeDocType.INVOICE) }
    var showUpgradeDialog by remember { mutableStateOf(false) }
    var isSaving by remember { mutableStateOf(false) }

    val isUnlimited = currentUser?.isUnlimited == true
    val remainingCredits = currentUser?.credits ?: 0

    val tabs = listOf(
        "📄 PDF & Reports",
        "📝 Word (.docx)",
        "📊 Excel & Sheets",
        "📽️ PowerPoint",
        "💼 Business Suite"
    )

    fun handleGenerate(docType: OfficeDocType) {
        if (!authViewModel.hasAvailableCredits()) {
            showUpgradeDialog = true
            return
        }

        if (userPrompt.trim().isBlank()) {
            Toast.makeText(context, "Please enter a document topic or description", Toast.LENGTH_SHORT).show()
            return
        }

        isGenerating = true
        scope.launch {
            // Deduct 1 credit for regular users
            authViewModel.deductCredit(1)

            val suiteResult = OfficeDocumentGenerator.generateComprehensiveOfficeSuite(
                aiRepository = aiRepository,
                prompt = userPrompt.trim(),
                preferredType = docType
            )

            isGenerating = false
            generatedArtifact = suiteResult.primaryArtifact
            Toast.makeText(context, "${suiteResult.primaryArtifact.type.displayName} synthesized with perfect quality!", Toast.LENGTH_SHORT).show()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth().padding(end = 12.dp)
                    ) {
                        Column {
                            Text(
                                text = "NEXORA Office Suite",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Text(
                                text = "PDF, Word, Excel, PPTX & Business Generators",
                                fontSize = 11.sp,
                                color = FuturisticCyanAccent
                            )
                        }

                        // Credits indicator
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (isUnlimited) Color(0xFF10B981).copy(alpha = 0.2f) else FuturisticGoldPrimary.copy(alpha = 0.2f),
                            border = BorderStroke(1.dp, if (isUnlimited) Color(0xFF10B981) else FuturisticGoldPrimary),
                            modifier = Modifier.clickable {
                                if (!isUnlimited) onNavigateToUpgrade()
                            }
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Icon(
                                    imageVector = if (isUnlimited) Icons.Default.FlashOn else Icons.Default.AutoAwesome,
                                    contentDescription = null,
                                    tint = if (isUnlimited) Color(0xFF10B981) else FuturisticGoldPrimary,
                                    modifier = Modifier.size(13.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = if (isUnlimited) "UNLIMITED" else "$remainingCredits CR",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isUnlimited) Color(0xFF10B981) else FuturisticGoldPrimary
                                )
                            }
                        }
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF0F121E)
                )
            )
        },
        containerColor = Color(0xFF0A0C16)
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .imePadding()
        ) {
            // Scrollable Category Tabs
            ScrollableTabRow(
                selectedTabIndex = selectedTabIndex,
                containerColor = Color(0xFF111526),
                contentColor = FuturisticGoldPrimary,
                edgePadding = 12.dp
            ) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTabIndex == index,
                        onClick = {
                            selectedTabIndex = index
                            userPrompt = ""
                        },
                        text = {
                            Text(
                                text = title,
                                fontSize = 13.sp,
                                fontWeight = if (selectedTabIndex == index) FontWeight.Bold else FontWeight.Normal,
                                color = if (selectedTabIndex == index) FuturisticGoldPrimary else Color.LightGray
                            )
                        }
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp)
            ) {
                // Category Banner Card
                val currentCategoryTitle = when (selectedTabIndex) {
                    0 -> "Native PDF Document Engine"
                    1 -> "Microsoft Word (.docx) Suite"
                    2 -> "Excel & Spreadsheet Studio (.xlsx / .csv)"
                    3 -> "PowerPoint Presentation Decks (.pptx)"
                    else -> "Business & Legal Contract Suite"
                }

                val currentCategoryDesc = when (selectedTabIndex) {
                    0 -> "Generates native, pixel-perfect PDF documents, research whitepapers, executive briefs, and study guides with real A4 layout."
                    1 -> "Outputs fully structured Word (.docx) documents compatible with Microsoft Word and LibreOffice."
                    2 -> "Synthesizes mathematical tables, quarterly budgets, inventory lists, and financial datasets with formulas."
                    3 -> "Creates professional 5-slide executive presentation decks with agenda, key metrics, and roadmap."
                    else -> "Generates itemized invoices, senior executive resumes, and mutual NDA contracts."
                }

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF13182C)),
                    border = BorderStroke(1.dp, Color(0xFF263050))
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                shape = CircleShape,
                                color = FuturisticCyanAccent.copy(alpha = 0.2f),
                                modifier = Modifier.size(28.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = when (selectedTabIndex) {
                                            0 -> Icons.Default.Description
                                            1 -> Icons.Default.Description
                                            2 -> Icons.Default.TableChart
                                            3 -> Icons.Default.Slideshow
                                            else -> Icons.Default.Work
                                        },
                                        contentDescription = null,
                                        tint = FuturisticCyanAccent,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = currentCategoryTitle,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                fontSize = 14.sp
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = currentCategoryDesc,
                            fontSize = 12.sp,
                            color = Color(0xFF94A3B8),
                            lineHeight = 17.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Business Subtype Selector (Only for Tab 4)
                if (selectedTabIndex == 4) {
                    Text(
                        text = "SELECT DOCUMENT TYPE:",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = FuturisticGoldLight,
                        letterSpacing = 0.5.sp
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(
                            Triple("🧾 Invoice & Bill", OfficeDocType.INVOICE, 0xFFD97706),
                            Triple("👔 Executive Resume", OfficeDocType.RESUME, 0xFF8B5CF6),
                            Triple("⚖️ Legal NDA / Contract", OfficeDocType.CONTRACT, 0xFF475569)
                        ).forEach { (label, docType, _) ->
                            FilterChip(
                                selected = selectedBusinessType == docType,
                                onClick = { selectedBusinessType = docType },
                                label = { Text(label, fontSize = 12.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = FuturisticGoldPrimary.copy(alpha = 0.25f),
                                    selectedLabelColor = FuturisticGoldPrimary
                                )
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                }

                // Quick Prompt Template Chips
                Text(
                    text = "QUICK TEMPLATES:",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = FuturisticCyanAccent,
                    letterSpacing = 0.5.sp
                )
                Spacer(modifier = Modifier.height(6.dp))

                val templates = when (selectedTabIndex) {
                    0 -> listOf(
                        "AI & Machine Learning Comprehensive Whitepaper 2026",
                        "Executive Project Summary & Strategic Blueprint",
                        "Quantum Computing Foundations & Architecture Overview",
                        "Comprehensive Study Guide: Advanced Thermodynamics"
                    )
                    1 -> listOf(
                        "Enterprise Software Specification & Architecture Document",
                        "Quarterly Product Roadmap & Feature Milestones",
                        "Global Market Entry & Digital Transformation Strategy",
                        "Standard Operating Procedure (SOP) for Cloud DevOps"
                    )
                    2 -> listOf(
                        "Quarterly Revenue & Expense Budget Forecast 2026",
                        "E-Commerce Inventory & Supply Chain Tracking Sheet",
                        "SaaS Subscription Revenue & Churn Analysis",
                        "Employee Payroll, Bonus & Deductions Ledger"
                    )
                    3 -> listOf(
                        "AI Startup Seed Funding Pitch Deck (10x Traction)",
                        "Enterprise Product Launch Keynote Presentation",
                        "Annual Cybersecurity & Zero-Trust Architecture Briefing",
                        "University Lecture: Neural Networks & Transformers"
                    )
                    else -> when (selectedBusinessType) {
                        OfficeDocType.INVOICE -> listOf(
                            "Full-Stack Web & Mobile App Development Invoice",
                            "AI Model Fine-Tuning & Architecture Consulting Bill",
                            "Cloud Infrastructure & DevOps Support Monthly Retainer"
                        )
                        OfficeDocType.RESUME -> listOf(
                            "Staff AI Systems Engineer & LLM Specialist Resume",
                            "Senior Full-Stack Mobile & Cloud Architect CV",
                            "Chief Technology Officer (CTO) Executive Resume"
                        )
                        else -> listOf(
                            "Mutual Non-Disclosure & Proprietary Information Agreement",
                            "Software Consulting & Intellectual Property License Agreement",
                            "Independent Contractor Master Services Agreement (MSA)"
                        )
                    }
                }

                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    templates.forEach { template ->
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Color(0xFF182038),
                            border = BorderStroke(1.dp, Color(0xFF2D3C66)),
                            modifier = Modifier.clickable { userPrompt = template }
                        ) {
                            Text(
                                text = template,
                                fontSize = 11.5.sp,
                                color = Color(0xFFE2E8F0),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // User Prompt Input
                Text(
                    text = "DESCRIBE WHAT TO GENERATE:",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.LightGray,
                    letterSpacing = 0.5.sp
                )
                Spacer(modifier = Modifier.height(6.dp))

                OutlinedTextField(
                    value = userPrompt,
                    onValueChange = { userPrompt = it },
                    placeholder = {
                        Text(
                            text = when (selectedTabIndex) {
                                0 -> "E.g. Generate a comprehensive PDF report on renewable clean energy with executive summary and key statistics..."
                                1 -> "E.g. Create a professional Word document detailing our company's cybersecurity policy and incident protocol..."
                                2 -> "E.g. Generate an Excel spreadsheet of 2026 departmental budget with Q1-Q4 allocations and totals..."
                                3 -> "E.g. Create an executive PowerPoint slide deck for an autonomous vehicle venture..."
                                else -> "E.g. Generate an itemized invoice for 40 hours of frontend development services at $85/hr..."
                            },
                            fontSize = 12.5.sp,
                            color = Color.Gray
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(120.dp)
                        .testTag("office_prompt_input"),
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color(0xFF111628),
                        unfocusedContainerColor = Color(0xFF111628),
                        focusedBorderColor = FuturisticGoldPrimary,
                        unfocusedBorderColor = Color(0xFF252F4E),
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    )
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Primary Generate Button
                val targetDocType = when (selectedTabIndex) {
                    0 -> OfficeDocType.PDF
                    1 -> OfficeDocType.WORD
                    2 -> OfficeDocType.EXCEL
                    3 -> OfficeDocType.POWERPOINT
                    else -> selectedBusinessType
                }

                Button(
                    onClick = { handleGenerate(targetDocType) },
                    enabled = !isGenerating && userPrompt.isNotBlank(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("generate_office_doc_button"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = FuturisticGoldPrimary,
                        disabledContainerColor = Color(0xFF2A2A38)
                    )
                ) {
                    if (isGenerating) {
                        CircularProgressIndicator(
                            color = Color.Black,
                            modifier = Modifier.size(22.dp),
                            strokeWidth = 2.5.dp
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Synthesizing ${targetDocType.displayName}...",
                            color = Color.Black,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = null,
                            tint = Color.Black,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Generate ${targetDocType.displayName} (1 Credit)",
                            color = Color.Black,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.5.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Render Generated Artifact Card if present
                generatedArtifact?.let { artifact ->
                    OfficeArtifactResultCard(
                        artifact = artifact,
                        onSavePdf = {
                            val pdfArt = if (artifact.type == OfficeDocType.PDF) artifact else (artifact.companionArtifact ?: OfficeDocumentGenerator.createPdfArtifact(artifact.title, artifact.fullContent.ifBlank { artifact.previewText }, OfficeDocType.PDF))
                            scope.launch {
                                val res = DeviceMediaFileManager.saveOfficeDocumentToDevice(
                                    context = context,
                                    fileBytes = pdfArt.fileBytes,
                                    fileName = pdfArt.fileName,
                                    mimeType = "application/pdf"
                                )
                                res.onSuccess { (_, path) ->
                                    Toast.makeText(context, "PDF saved to $path", Toast.LENGTH_LONG).show()
                                }.onFailure { e ->
                                    Toast.makeText(context, "Save error: ${e.message}", Toast.LENGTH_SHORT).show()
                                }
                            }
                        },
                        onSaveWord = {
                            val wordArt = if (artifact.type == OfficeDocType.WORD) artifact else (artifact.companionArtifact ?: OfficeDocumentGenerator.createWordDocxArtifact(artifact.title, artifact.fullContent.ifBlank { artifact.previewText }))
                            scope.launch {
                                val res = DeviceMediaFileManager.saveOfficeDocumentToDevice(
                                    context = context,
                                    fileBytes = wordArt.fileBytes,
                                    fileName = wordArt.fileName,
                                    mimeType = "application/vnd.openxmlformats-officedocument.wordprocessingml.document"
                                )
                                res.onSuccess { (_, path) ->
                                    Toast.makeText(context, "Word docx saved to $path", Toast.LENGTH_LONG).show()
                                }.onFailure { e ->
                                    Toast.makeText(context, "Save error: ${e.message}", Toast.LENGTH_SHORT).show()
                                }
                            }
                        },
                        onShare = {
                            DeviceMediaFileManager.shareOfficeDocument(
                                context = context,
                                fileBytes = artifact.fileBytes,
                                fileName = artifact.fileName,
                                mimeType = artifact.type.mimeType,
                                title = artifact.title
                            )
                        },
                        onCopyText = {
                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            val contentToCopy = artifact.fullContent.ifBlank { artifact.previewText }
                            clipboard.setPrimaryClip(ClipData.newPlainText("Office Document Content", contentToCopy))
                            Toast.makeText(context, "Full document copied to clipboard", Toast.LENGTH_SHORT).show()
                        }
                    )
                }
            }
        }
    }

    // Upgrade Notification Dialog when credits depleted
    if (showUpgradeDialog) {
        UpgradeNotificationDialog(
            onDismiss = { showUpgradeDialog = false },
            onUpgrade = {
                showUpgradeDialog = false
                onNavigateToUpgrade()
            },
            currentCredits = remainingCredits,
            maxCredits = 150
        )
    }
}

@Composable
fun OfficeArtifactResultCard(
    artifact: OfficeArtifact,
    onSavePdf: () -> Unit,
    onSaveWord: () -> Unit,
    onShare: () -> Unit,
    onCopyText: () -> Unit
) {
    var expandedPreview by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("office_artifact_card"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF11172A)),
        border = BorderStroke(1.5.dp, Color(artifact.type.iconColorHex).copy(alpha = 0.7f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header badge & title
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Color(0xFFEF4444).copy(alpha = 0.2f),
                        border = BorderStroke(1.dp, Color(0xFFEF4444))
                    ) {
                        Text(
                            text = "PDF READY",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFFEF4444),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Color(0xFF2563EB).copy(alpha = 0.2f),
                        border = BorderStroke(1.dp, Color(0xFF2563EB))
                    ) {
                        Text(
                            text = "WORD DOCX",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFF60A5FA),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = Color(0xFF10B981),
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Perfect Generation",
                        fontSize = 11.5.sp,
                        color = Color(0xFF10B981),
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = artifact.title,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = artifact.summary,
                fontSize = 12.sp,
                color = Color(0xFF94A3B8),
                lineHeight = 17.sp
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Metadata row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "📁 ${artifact.fileName}",
                    fontSize = 11.sp,
                    color = Color(0xFFCBD5E1),
                    fontFamily = JetBrainsMonoFontFamily
                )
                if (artifact.rowCount > 0) {
                    Text(
                        text = "📊 ${artifact.rowCount} rows",
                        fontSize = 11.sp,
                        color = FuturisticCyanAccent
                    )
                } else {
                    Text(
                        text = "📄 ${artifact.pageCount} page(s)",
                        fontSize = 11.sp,
                        color = FuturisticCyanAccent
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(color = Color(0xFF1E2844))
            Spacer(modifier = Modifier.height(12.dp))

            // Preview snippet
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (expandedPreview) "FULL DOCUMENT CONTENT:" else "DOCUMENT PREVIEW:",
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = FuturisticCyanAccent,
                    letterSpacing = 0.5.sp
                )
                Text(
                    text = if (expandedPreview) "Show Less" else "Expand Full Text",
                    fontSize = 11.sp,
                    color = FuturisticGoldLight,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.clickable { expandedPreview = !expandedPreview }
                )
            }
            Spacer(modifier = Modifier.height(6.dp))

            Surface(
                shape = RoundedCornerShape(10.dp),
                color = Color(0xFF0A0D17),
                border = BorderStroke(1.dp, Color(0xFF1E2742)),
                modifier = Modifier.fillMaxWidth()
            ) {
                val fullOrPreview = artifact.fullContent.ifBlank { artifact.previewText }
                val display = if (expandedPreview) fullOrPreview else (fullOrPreview.take(500) + if (fullOrPreview.length > 500) "..." else "")
                Text(
                    text = display,
                    fontSize = 11.sp,
                    fontFamily = JetBrainsMonoFontFamily,
                    color = Color(0xFFE2E8F0),
                    lineHeight = 16.sp,
                    modifier = Modifier.padding(10.dp)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Action Buttons: Dual PDF + Word (.docx) Downloads
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onSavePdf,
                    modifier = Modifier.weight(1f).height(44.dp),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFDC2626))
                ) {
                    Icon(Icons.Default.Download, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("PDF", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }

                Button(
                    onClick = onSaveWord,
                    modifier = Modifier.weight(1f).height(44.dp),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2563EB))
                ) {
                    Icon(Icons.Default.Download, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Word (.docx)", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }

                Button(
                    onClick = onShare,
                    modifier = Modifier.height(44.dp),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E2640)),
                    border = BorderStroke(1.dp, Color(0xFF384772))
                ) {
                    Icon(Icons.Default.Share, contentDescription = "Share", tint = Color.White, modifier = Modifier.size(16.dp))
                }

                IconButton(
                    onClick = onCopyText,
                    modifier = Modifier.size(44.dp)
                ) {
                    Icon(Icons.Default.ContentCopy, contentDescription = "Copy text", tint = Color.LightGray)
                }
            }
        }
    }
}
