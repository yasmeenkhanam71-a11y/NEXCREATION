package com.example.ui.screens.platform

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.net.Uri
import android.os.Build
import android.util.Base64
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.RotateRight
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Password
import androidx.compose.material.icons.filled.Percent
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material.icons.filled.Straighten
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.UniversalQrDialog
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.SpaceGroteskFontFamily
import com.example.ui.theme.SwissAmber
import com.example.ui.theme.SwissBlueWash
import com.example.ui.theme.SwissBorder
import com.example.ui.theme.SwissCoral
import com.example.ui.theme.SwissCoralWash
import com.example.ui.theme.SwissEmerald
import com.example.ui.theme.SwissEmeraldWash
import com.example.ui.theme.SwissPrimaryBlue
import com.example.ui.theme.SwissSurface
import com.example.ui.theme.SwissTextMuted
import com.example.ui.theme.SwissTextPrimary
import com.example.ui.theme.SwissTextSecondary
import com.example.ui.theme.SwissViolet
import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.security.MessageDigest
import java.time.Instant
import java.time.LocalDate
import java.time.Period
import java.time.temporal.ChronoUnit
import java.util.Locale
import kotlin.math.ln
import kotlin.math.pow

private enum class ToolWorkspace(val title: String, val badge: String, val accent: Color) {
    UNIT_CONVERTER("Unit Converter", "LOCALIZED · ZERO-NETWORK", SwissPrimaryBlue),
    FINANCE_DATE("Finance & Date", "LOCAL CALCULATORS", SwissEmerald),
    PDF_IMAGE("PDF & Image Studio", "ZERO-UPLOAD FILES", SwissCoral),
    DEV_SECURITY("Dev & Security", "ON-DEVICE CRYPTO & QR", SwissViolet),
    ON_CHAIN("On-Chain Checks", "LOCAL WEB3 UTILITIES", SwissAmber),
    TEXT_COLOR("Text & Color WCAG", "TEXT CLEANER & CONTRAST", SwissPrimaryBlue),
    MATH_SCIENCE("Math, Stats & GST", "SCIENTIFIC & ALGEBRA LAB", SwissEmerald),
    DEV_PRO("Regex, JWT & Calldata", "DEVELOPER PRO SUITE", SwissViolet)
}

@Immutable
private data class ToolUtilityCardSpec(
    val id: String,
    val title: String,
    val subtitle: String,
    val categoryCode: String,
    val categoryName: String,
    val badge: String,
    val icon: ImageVector,
    val accent: Color,
    val keywords: String,
    val workspace: ToolWorkspace,
    val initialUnitCategory: String = "Length"
)

private val toolsHubCatalog = listOf(
    // 01 / Units & Engineering
    ToolUtilityCardSpec(
        id = "unit_converter_core",
        title = "Unit & Engineering Converter",
        subtitle = "Length, Mass, Temperature, Area, Volume, Speed, Data, Time & Energy with localized two-way formulas.",
        categoryCode = "01",
        categoryName = "Units & Engineering",
        badge = "9 DOMAINS",
        icon = Icons.Default.Straighten,
        accent = SwissPrimaryBlue,
        keywords = "unit converter length mass weight temperature area volume speed data time energy metric imperial",
        workspace = ToolWorkspace.UNIT_CONVERTER,
        initialUnitCategory = "Length"
    ),
    ToolUtilityCardSpec(
        id = "unit_temperature_quick",
        title = "Temperature & Scientific Scale",
        subtitle = "Instant °C ↔ °F ↔ Kelvin precision conversions with live reference matrix.",
        categoryCode = "01",
        categoryName = "Units & Engineering",
        badge = "LOCAL",
        icon = Icons.Default.Straighten,
        accent = SwissPrimaryBlue,
        keywords = "celsius fahrenheit kelvin temperature thermal",
        workspace = ToolWorkspace.UNIT_CONVERTER,
        initialUnitCategory = "Temperature"
    ),
    ToolUtilityCardSpec(
        id = "unit_data_storage_quick",
        title = "Data Storage & Bandwidth Units",
        subtitle = "Convert Bytes, KB, MB, GB, and TB locally with exact binary powers.",
        categoryCode = "01",
        categoryName = "Units & Engineering",
        badge = "BINARY",
        icon = Icons.Default.Straighten,
        accent = SwissPrimaryBlue,
        keywords = "bytes kb mb gb tb storage memory data",
        workspace = ToolWorkspace.UNIT_CONVERTER,
        initialUnitCategory = "Data"
    ),
    // 02 / Finance & Date
    ToolUtilityCardSpec(
        id = "finance_loan_emi",
        title = "Loan & EMI Amortization",
        subtitle = "Compute monthly installment, total interest, and full payoff schedule offline.",
        categoryCode = "02",
        categoryName = "Finance & Date",
        badge = "FINANCE",
        icon = Icons.Default.Calculate,
        accent = SwissEmerald,
        keywords = "loan emi apr mortgage interest amortization",
        workspace = ToolWorkspace.FINANCE_DATE
    ),
    ToolUtilityCardSpec(
        id = "finance_sip_compound",
        title = "Compound Interest & SIP Growth",
        subtitle = "Project monthly recurring investment returns and total wealth gained.",
        categoryCode = "02",
        categoryName = "Finance & Date",
        badge = "SIP",
        icon = Icons.Default.Savings,
        accent = SwissEmerald,
        keywords = "sip compound interest investment growth wealth",
        workspace = ToolWorkspace.FINANCE_DATE
    ),
    ToolUtilityCardSpec(
        id = "finance_pct_margin",
        title = "Percentage, Discount, Tip & Margin",
        subtitle = "Fast retail discount, hospitality tip, and gross margin calculation.",
        categoryCode = "02",
        categoryName = "Finance & Date",
        badge = "MARGIN",
        icon = Icons.Default.Percent,
        accent = SwissEmerald,
        keywords = "percentage discount tip profit margin",
        workspace = ToolWorkspace.FINANCE_DATE
    ),
    ToolUtilityCardSpec(
        id = "finance_cheque_words",
        title = "Cheque & Invoice Words Converter",
        subtitle = "Spell out amounts in International or Indian (Lakhs / Crores) formats.",
        categoryCode = "02",
        categoryName = "Finance & Date",
        badge = "INTL / IN",
        icon = Icons.Default.ReceiptLong,
        accent = SwissEmerald,
        keywords = "cheque invoice words lakh crore international indian",
        workspace = ToolWorkspace.FINANCE_DATE
    ),
    ToolUtilityCardSpec(
        id = "finance_date_age",
        title = "Date Duration, Business Days & Age",
        subtitle = "Calculate calendar days, weekday working days, and exact age.",
        categoryCode = "02",
        categoryName = "Finance & Date",
        badge = "CALENDAR",
        icon = Icons.Default.CalendarMonth,
        accent = SwissEmerald,
        keywords = "date duration business days age birthday calendar",
        workspace = ToolWorkspace.FINANCE_DATE
    ),
    // 03 / PDF & Image
    ToolUtilityCardSpec(
        id = "media_pdf_studio",
        title = "Local PDF Builder, Merge & Split",
        subtitle = "Create PDFs from text, merge multiple PDFs, or preview & extract page ranges on-device.",
        categoryCode = "03",
        categoryName = "PDF & Image",
        badge = "ZERO-UPLOAD",
        icon = Icons.Default.PictureAsPdf,
        accent = SwissCoral,
        keywords = "pdf create merge split preview document local",
        workspace = ToolWorkspace.PDF_IMAGE
    ),
    ToolUtilityCardSpec(
        id = "media_image_optimizer",
        title = "Image Resizer, Rotator & EXIF Strip",
        subtitle = "Resize, rotate 90°, compress to JPEG/WebP, and strip EXIF metadata via Photo Picker.",
        categoryCode = "03",
        categoryName = "PDF & Image",
        badge = "PHOTO PICKER",
        icon = Icons.Default.Image,
        accent = SwissCoral,
        keywords = "image photo resize compress rotate webp jpeg exif strip",
        workspace = ToolWorkspace.PDF_IMAGE
    ),
    // 04 / Dev & Security
    ToolUtilityCardSpec(
        id = "dev_password_gen",
        title = "Cryptographic Password Generator",
        subtitle = "Hardware-backed SecureRandom generator with live entropy readout.",
        categoryCode = "04",
        categoryName = "Dev & Security",
        badge = "SECURERANDOM",
        icon = Icons.Default.Password,
        accent = SwissViolet,
        keywords = "password generator entropy security random",
        workspace = ToolWorkspace.DEV_SECURITY
    ),
    ToolUtilityCardSpec(
        id = "dev_qr_generator",
        title = "Offline QR Code Studio",
        subtitle = "Generate styled QR codes for URLs, Wi-Fi, wallets, or plain text locally.",
        categoryCode = "04",
        categoryName = "Dev & Security",
        badge = "OFFLINE QR",
        icon = Icons.Default.QrCode2,
        accent = SwissViolet,
        keywords = "qr code wifi wallet url generator",
        workspace = ToolWorkspace.DEV_SECURITY
    ),
    ToolUtilityCardSpec(
        id = "dev_json_hash_case",
        title = "JSON, Base64, SHA-256 & Case Lab",
        subtitle = "Pretty-print JSON, encode/decode Base64, hash SHA-256, and transform text casing.",
        categoryCode = "04",
        categoryName = "Dev & Security",
        badge = "DEV KIT",
        icon = Icons.Default.Code,
        accent = SwissViolet,
        keywords = "json base64 sha256 hash word count case formatter",
        workspace = ToolWorkspace.DEV_SECURITY
    ),
    // 05 / On-Chain
    ToolUtilityCardSpec(
        id = "onchain_gas_validator",
        title = "Gas Estimator, Address & Unix Lab",
        subtitle = "Estimate EVM Gwei fees, validate EVM/BTC/SOL addresses, and convert Hex or Unix time.",
        categoryCode = "05",
        categoryName = "On-Chain",
        badge = "WEB3 LOCAL",
        icon = Icons.Default.Link,
        accent = SwissAmber,
        keywords = "gas gwei eth evm btc sol address validator hex decimal unix timestamp onchain",
        workspace = ToolWorkspace.ON_CHAIN
    ),
    // 06 / Everyday Text & Color
    ToolUtilityCardSpec(
        id = "everyday_text_color_wcag",
        title = "Text Cleaner, Slug & WCAG Contrast",
        subtitle = "Word/char counter, duplicate line remover, A–Z sorter, URL slugger, HEX↔RGB & WCAG AA/AAA contrast.",
        categoryCode = "06",
        categoryName = "Text & Math",
        badge = "TEXT + WCAG",
        icon = Icons.Default.Code,
        accent = SwissPrimaryBlue,
        keywords = "text cleaner word counter duplicate sort slug color hex rgb contrast wcag",
        workspace = ToolWorkspace.TEXT_COLOR
    ),
    ToolUtilityCardSpec(
        id = "math_science_stats_gst",
        title = "Scientific Math, Quadratic, Stats & GST",
        subtitle = "Trig/log calculator, quadratic solver, mean/median/std-dev stats, base/Roman numerals & GST bill splitter.",
        categoryCode = "06",
        categoryName = "Text & Math",
        badge = "MATH + GST",
        icon = Icons.Default.Calculate,
        accent = SwissEmerald,
        keywords = "scientific calculator quadratic equation statistics mean median standard deviation roman binary gst vat bill split",
        workspace = ToolWorkspace.MATH_SCIENCE
    ),
    ToolUtilityCardSpec(
        id = "dev_pro_regex_jwt_calldata",
        title = "Regex, CSV→JSON, UUID, JWT & Calldata",
        subtitle = "Live regex matcher, CSV to JSON converter, URL codec, UUID v4 batch, JWT inspector & 4-byte calldata decoder.",
        categoryCode = "04",
        categoryName = "Dev & Security",
        badge = "DEV PRO",
        icon = Icons.Default.VerifiedUser,
        accent = SwissViolet,
        keywords = "regex csv json url encode uuid jwt inspector calldata 4byte selector abi",
        workspace = ToolWorkspace.DEV_PRO
    )
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun NexoraToolsScreen(
    onNavigate: (String) -> Unit,
    onBack: () -> Unit,
    userName: String? = null,
    userEmail: String? = null
) {
    val context = LocalContext.current
    var activeWorkspace by remember { mutableStateOf<ToolWorkspace?>(null) }
    var activeUnitCategory by remember { mutableStateOf("Length") }
    var selectedCategoryFilter by remember { mutableStateOf("All") }
    var toolSearchQuery by remember { mutableStateOf("") }
    var favouriteToolIds by remember { mutableStateOf(setOf("unit_converter_core", "everyday_text_color_wcag", "dev_pro_regex_jwt_calldata")) }
    var toolReceipts by remember { mutableStateOf<List<ToolProcessingReceipt>>(emptyList()) }

    val recordReceipt: (ToolProcessingReceipt) -> Unit = { receipt ->
        toolReceipts = (listOf(receipt) + toolReceipts).take(20)
    }

    // --- Finance & Date state ---
    var loanPrincipal by remember { mutableStateOf("25000") }
    var loanRate by remember { mutableStateOf("7.5") }
    var loanMonths by remember { mutableStateOf("36") }
    var sipMonthly by remember { mutableStateOf("500") }
    var sipRate by remember { mutableStateOf("12") }
    var sipYears by remember { mutableStateOf("10") }
    var pctBase by remember { mutableStateOf("250") }
    var pctRate by remember { mutableStateOf("15") }
    var wordsAmount by remember { mutableStateOf("125400") }
    var wordsSystem by remember { mutableStateOf("International") }
    var startDateStr by remember { mutableStateOf(LocalDate.now().toString()) }
    var endDateStr by remember { mutableStateOf(LocalDate.now().plusDays(90).toString()) }
    var birthDateStr by remember { mutableStateOf("1998-06-15") }

    // --- Local PDF & Image state ---
    var pdfTitle by remember { mutableStateOf("NEXORA Local Note") }
    var pdfBody by remember { mutableStateOf("Generated 100% locally on-device with zero server uploads.") }
    var mergePdfUris by remember { mutableStateOf<List<Uri>>(emptyList()) }
    var splitSourceUri by remember { mutableStateOf<Uri?>(null) }
    var splitPageCount by remember { mutableIntStateOf(0) }
    var splitPreviewBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var splitStartPage by remember { mutableStateOf("1") }
    var splitEndPage by remember { mutableStateOf("1") }

    var selectedImageUri by remember { mutableStateOf<Uri?>(null) }
    var imageInfo by remember { mutableStateOf("No image selected yet") }
    var imageQuality by remember { mutableFloatStateOf(82f) }
    var imageScale by remember { mutableFloatStateOf(100f) }
    var imageRotation by remember { mutableIntStateOf(0) }
    var imageFormat by remember { mutableStateOf("JPEG") }

    // --- Dev & Security state ---
    var pwLength by remember { mutableFloatStateOf(16f) }
    var useUpper by remember { mutableStateOf(true) }
    var useDigits by remember { mutableStateOf(true) }
    var useSymbols by remember { mutableStateOf(true) }
    var generatedPassword by remember { mutableStateOf(generateSecurePassword(16, true, true, true)) }
    var qrPresetType by remember { mutableStateOf("URL") }
    var qrDraftInput by remember { mutableStateOf("https://nexora.app") }
    var showQrDialog by remember { mutableStateOf(false) }
    var devTextInput by remember { mutableStateOf("{\"platform\":\"NEXORA\",\"localOnly\":true}") }
    var devTextOutput by remember { mutableStateOf("") }

    // --- On-Chain Checks state ---
    var gasUnitsInput by remember { mutableStateOf("21000") }
    var gasGweiInput by remember { mutableStateOf("18") }
    var ethPriceInput by remember { mutableStateOf("3340") }
    var addressCheckInput by remember { mutableStateOf("0x71C7656EC7ab88b098defB751B7401B5f6d8976F") }
    var hexOrDecInput by remember { mutableStateOf("255") }
    var unixTimestampInput by remember { mutableStateOf(Instant.now().epochSecond.toString()) }

    // SAF & Photo Picker Launchers (zero broad storage permissions)
    val createPdfLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/pdf")
    ) { uri ->
        if (uri != null) {
            writeLocalPdfDocument(
                context = context,
                targetUri = uri,
                title = pdfTitle.ifBlank { "NEXORA Document" },
                subtitle = "NEXORA Tools · 100% Local On-Device PDF",
                bodyLines = pdfBody.lines()
            ).onSuccess {
                Toast.makeText(context, "PDF saved locally!", Toast.LENGTH_SHORT).show()
            }.onFailure {
                Toast.makeText(context, "PDF export failed: ${it.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    val pickMergePdfsLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenMultipleDocuments()
    ) { uris ->
        if (uris.isNotEmpty()) {
            mergePdfUris = uris
            Toast.makeText(context, "${uris.size} PDF(s) queued for local merge", Toast.LENGTH_SHORT).show()
        }
    }

    val saveMergedPdfLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/pdf")
    ) { outUri ->
        if (outUri != null && mergePdfUris.size >= 2) {
            mergeLocalPdfDocuments(context, mergePdfUris, outUri)
                .onSuccess { pages ->
                    Toast.makeText(context, "Merged $pages pages locally!", Toast.LENGTH_SHORT).show()
                }
                .onFailure {
                    Toast.makeText(context, "Merge failed: ${it.message}", Toast.LENGTH_SHORT).show()
                }
        }
    }

    val pickSplitPdfLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            splitSourceUri = uri
            inspectLocalPdfPreview(context, uri)
                .onSuccess { (count, preview) ->
                    splitPageCount = count
                    splitPreviewBitmap = preview
                    splitStartPage = "1"
                    splitEndPage = count.coerceAtLeast(1).toString()
                }
                .onFailure {
                    Toast.makeText(context, "Could not inspect PDF: ${it.message}", Toast.LENGTH_SHORT).show()
                }
        }
    }

    val saveSplitPdfLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/pdf")
    ) { outUri ->
        val src = splitSourceUri
        if (outUri != null && src != null) {
            val fromP = splitStartPage.toIntOrNull() ?: 1
            val toP = splitEndPage.toIntOrNull() ?: splitPageCount.coerceAtLeast(1)
            splitLocalPdfDocument(context, src, fromP, toP, outUri)
                .onSuccess { exported ->
                    Toast.makeText(context, "Extracted $exported page(s) locally!", Toast.LENGTH_SHORT).show()
                }
                .onFailure {
                    Toast.makeText(context, "Split failed: ${it.message}", Toast.LENGTH_SHORT).show()
                }
        }
    }

    val pickImageLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            selectedImageUri = uri
            imageRotation = 0
            runCatching {
                val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, opts) }
                val sizeKb = context.contentResolver.openInputStream(uri)?.use { it.readBytes().size / 1024 } ?: 0
                imageInfo = "${opts.outWidth} × ${opts.outHeight} px · $sizeKb KB"
            }.onFailure {
                imageInfo = "Image selected (metadata unavailable)"
            }
        }
    }

    val saveImageLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("image/*")
    ) { outUri ->
        val src = selectedImageUri
        if (outUri != null && src != null) {
            runCatching {
                val decoded = context.contentResolver.openInputStream(src)?.use { BitmapFactory.decodeStream(it) }
                    ?: error("Could not decode image")
                val rotated = if (imageRotation % 360 != 0) {
                    val m = Matrix().apply { postRotate(imageRotation.toFloat()) }
                    Bitmap.createBitmap(decoded, 0, 0, decoded.width, decoded.height, m, true)
                } else {
                    decoded
                }
                val factor = (imageScale / 100f).coerceIn(0.25f, 1f)
                val targetW = (rotated.width * factor).toInt().coerceAtLeast(64)
                val targetH = (rotated.height * factor).toInt().coerceAtLeast(64)
                val resized = Bitmap.createScaledBitmap(rotated, targetW, targetH, true)
                val format = if (imageFormat == "WEBP") {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) Bitmap.CompressFormat.WEBP_LOSSY
                    else @Suppress("DEPRECATION") Bitmap.CompressFormat.WEBP
                } else {
                    Bitmap.CompressFormat.JPEG
                }
                val baos = ByteArrayOutputStream()
                resized.compress(format, imageQuality.toInt().coerceIn(20, 100), baos)
                val bytes = baos.toByteArray()
                context.contentResolver.openOutputStream(outUri)?.use { it.write(bytes) }
                imageInfo = "Saved $imageFormat ${targetW}×${targetH} px (${imageRotation}°) · ${bytes.size / 1024} KB (EXIF stripped)"
                Toast.makeText(context, "Optimized $imageFormat saved locally!", Toast.LENGTH_SHORT).show()
            }.onFailure {
                Toast.makeText(context, "Image save failed: ${it.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    BackHandler(enabled = activeWorkspace != null) {
        activeWorkspace = null
    }

    if (showQrDialog) {
        UniversalQrDialog(
            initialContent = qrDraftInput.ifBlank { "https://nexora.app" },
            initialTitle = "NEXORA Local QR ($qrPresetType)",
            centerBadge = "NXR",
            onDismiss = { showQrDialog = false }
        )
    }

    val currentWorkspace = activeWorkspace
    NexoraDivisionScaffold(
        title = currentWorkspace?.title ?: "NEXORA Tools Hub",
        badgeLabel = currentWorkspace?.badge ?: "ZERO-UPLOAD · 100% ON-DEVICE",
        currentRoute = "nexora_tools",
        onNavigate = onNavigate,
        onBack = {
            if (activeWorkspace != null) activeWorkspace = null else onBack()
        },
        badgeColor = currentWorkspace?.accent ?: SwissEmerald,
        userName = userName,
        userEmail = userEmail,
        showBackOverride = currentWorkspace != null
    ) { contentPadding ->
        when (currentWorkspace) {
            null -> {
                // Categorized Neo-Swiss Tools Hub Directory
                val hubCategories = listOf("All", "Favourites", "Units & Engineering", "Finance & Date", "PDF & Image", "Dev & Security", "Text & Math", "On-Chain")
                val filteredUtilities = remember(toolSearchQuery, selectedCategoryFilter, favouriteToolIds) {
                    toolsHubCatalog.filter { spec ->
                        val matchCat = when (selectedCategoryFilter) {
                            "All" -> true
                            "Favourites" -> spec.id in favouriteToolIds
                            else -> spec.categoryName == selectedCategoryFilter
                        }
                        val matchQuery = toolSearchQuery.isBlank() ||
                            spec.title.contains(toolSearchQuery, ignoreCase = true) ||
                            spec.subtitle.contains(toolSearchQuery, ignoreCase = true) ||
                            spec.keywords.contains(toolSearchQuery, ignoreCase = true)
                        matchCat && matchQuery
                    }
                }
                val groupedUtilities = remember(filteredUtilities) {
                    filteredUtilities.groupBy { "${it.categoryCode} / ${it.categoryName.uppercase()}" }
                }

                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(contentPadding)
                        .testTag("tools_hub_directory"),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 28.dp)
                ) {
                    item(key = "tools_hub_banner") {
                        NexoraSectionBanner(
                            icon = Icons.Default.Build,
                            eyebrow = "${toolsHubCatalog.size} LOCAL UTILITIES · 6 CATEGORIES · 0 UPLOADS",
                            title = "On-Device Utility Studio",
                            subtitle = "Every calculation, converter, PDF action, regex test, and cryptographic check runs locally with verifiable SHA-256 receipts.",
                            accentColor = SwissEmerald
                        )
                    }

                    if (toolReceipts.isNotEmpty()) {
                        item(key = "tools_hub_receipts") {
                            ToolProcessingReceiptsCard(
                                receipts = toolReceipts,
                                onClearReceipts = { toolReceipts = emptyList() }
                            )
                        }
                    }

                    // Featured Primary Launch Card: Localized Unit Converter
                    item(key = "tools_featured_unit_converter") {
                        NexoraSwissCard(
                            borderColor = SwissPrimaryBlue.copy(alpha = 0.35f),
                            containerColor = SwissSurface,
                            modifier = Modifier
                                .clickable {
                                    activeUnitCategory = "Length"
                                    activeWorkspace = ToolWorkspace.UNIT_CONVERTER
                                }
                                .testTag("tools_featured_unit_converter_card")
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(shape = RoundedCornerShape(999.dp), color = SwissBlueWash) {
                                        Text(
                                            text = "FEATURED · LOCALIZED ENGINE",
                                            fontFamily = JetBrainsMonoFontFamily,
                                            fontSize = 9.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = SwissPrimaryBlue,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                        )
                                    }
                                    Surface(shape = RoundedCornerShape(999.dp), color = SwissEmeraldWash) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(Icons.Default.VerifiedUser, contentDescription = null, tint = SwissEmerald, modifier = Modifier.size(12.dp))
                                            Text("OFFLINE", fontFamily = JetBrainsMonoFontFamily, fontSize = 9.5.sp, fontWeight = FontWeight.Bold, color = SwissEmerald)
                                        }
                                    }
                                }

                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = SwissPrimaryBlue,
                                        modifier = Modifier.size(48.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(Icons.Default.Straighten, contentDescription = null, tint = Color.White, modifier = Modifier.size(24.dp))
                                        }
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "Unit & Engineering Converter",
                                            fontFamily = SpaceGroteskFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 17.sp,
                                            color = SwissTextPrimary
                                        )
                                        Text(
                                            text = "Two-way localized math across 9 domains with live all-units comparison matrix.",
                                            fontFamily = InterFontFamily,
                                            fontSize = 12.5.sp,
                                            color = SwissTextSecondary
                                        )
                                    }
                                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Open Unit Converter", tint = SwissPrimaryBlue)
                                }
                            }
                        }
                    }

                    // Search Bar
                    item(key = "tools_hub_search") {
                        OutlinedTextField(
                            value = toolSearchQuery,
                            onValueChange = { toolSearchQuery = it },
                            placeholder = { Text("Filter utilities (Unit, EMI, SIP, PDF, QR, Gas...)", fontFamily = InterFontFamily) },
                            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = SwissPrimaryBlue) },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            colors = nexoraInputColors(),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("tools_search_input")
                        )
                    }

                    // Category Filter Rail
                    item(key = "tools_hub_category_chips") {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            hubCategories.forEach { cat ->
                                val selected = selectedCategoryFilter == cat
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = if (selected) SwissPrimaryBlue else SwissSurface,
                                    border = BorderStroke(1.dp, if (selected) SwissPrimaryBlue else SwissBorder),
                                    modifier = Modifier
                                        .defaultMinSize(minHeight = 40.dp)
                                        .clip(RoundedCornerShape(999.dp))
                                        .clickable { selectedCategoryFilter = cat }
                                        .testTag("tools_cat_chip_${cat.lowercase().replace(" ", "_")}")
                                ) {
                                    Box(
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = cat,
                                            fontFamily = InterFontFamily,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = if (selected) Color.White else SwissTextSecondary
                                        )
                                    }
                                }
                            }
                        }
                    }

                    if (groupedUtilities.isEmpty()) {
                        item(key = "tools_empty_state") {
                            NexoraSwissCard {
                                Column(
                                    modifier = Modifier.padding(22.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(Icons.Default.Search, contentDescription = null, tint = SwissTextMuted, modifier = Modifier.size(28.dp))
                                    Text("No matching utilities", fontFamily = SpaceGroteskFontFamily, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = SwissTextPrimary)
                                    Text("Try searching for Units, EMI, PDF, QR, Password, or Gas.", fontFamily = InterFontFamily, fontSize = 12.5.sp, color = SwissTextSecondary)
                                }
                            }
                        }
                    } else {
                        groupedUtilities.forEach { (sectionHeader, itemsInSection) ->
                            item(key = "section_$sectionHeader") {
                                Text(
                                    text = sectionHeader,
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.8.sp,
                                    color = SwissTextMuted,
                                    modifier = Modifier.padding(start = 4.dp, top = 6.dp)
                                )
                            }

                            items(itemsInSection, key = { it.id }) { spec ->
                                NexoraSwissCard(
                                    modifier = Modifier
                                        .clickable {
                                            if (spec.workspace == ToolWorkspace.UNIT_CONVERTER) {
                                                activeUnitCategory = spec.initialUnitCategory
                                            }
                                            activeWorkspace = spec.workspace
                                        }
                                        .testTag("tool_card_${spec.id}")
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(14.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape(13.dp),
                                            color = spec.accent.copy(alpha = 0.12f),
                                            modifier = Modifier.size(44.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(spec.icon, contentDescription = null, tint = spec.accent, modifier = Modifier.size(22.dp))
                                            }
                                        }
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                Text(
                                                    text = spec.title,
                                                    fontFamily = SpaceGroteskFontFamily,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 15.sp,
                                                    color = SwissTextPrimary,
                                                    modifier = Modifier.weight(1f, fill = false)
                                                )
                                                Surface(shape = RoundedCornerShape(999.dp), color = spec.accent.copy(alpha = 0.12f)) {
                                                    Text(
                                                        text = spec.badge,
                                                        fontFamily = JetBrainsMonoFontFamily,
                                                        fontSize = 9.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = spec.accent,
                                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                                    )
                                                }
                                            }
                                            Text(
                                                text = spec.subtitle,
                                                fontFamily = InterFontFamily,
                                                fontSize = 12.sp,
                                                color = SwissTextSecondary
                                            )
                                        }
                                        val isFav = spec.id in favouriteToolIds
                                        IconButton(
                                            onClick = {
                                                favouriteToolIds = if (isFav) favouriteToolIds - spec.id else favouriteToolIds + spec.id
                                            },
                                            modifier = Modifier
                                                .size(48.dp)
                                                .testTag("tool_fav_${spec.id}")
                                        ) {
                                            Icon(
                                                imageVector = if (isFav) Icons.Default.Star else Icons.Default.StarBorder,
                                                contentDescription = if (isFav) "Remove ${spec.title} from Favourites" else "Add ${spec.title} to Favourites",
                                                tint = if (isFav) Color(0xFFF59E0B) else SwissTextMuted,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                            contentDescription = "Open ${spec.title}",
                                            tint = SwissTextMuted
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            ToolWorkspace.UNIT_CONVERTER -> {
                NexoraUnitConverterView(
                    contentPadding = contentPadding,
                    initialCategory = activeUnitCategory
                )
            }

            ToolWorkspace.FINANCE_DATE -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize().padding(contentPadding),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 28.dp)
                ) {
                    item(key = "loan_emi_calc") {
                        val p = loanPrincipal.toDoubleOrNull() ?: 0.0
                        val annualRate = loanRate.toDoubleOrNull() ?: 0.0
                        val n = (loanMonths.toIntOrNull() ?: 1).coerceAtLeast(1)
                        val r = annualRate / 12.0 / 100.0
                        val emi = if (r == 0.0) p / n else p * r * (1 + r).pow(n) / ((1 + r).pow(n) - 1)
                        val totalPayable = emi * n
                        val totalInterest = (totalPayable - p).coerceAtLeast(0.0)

                        NexoraSwissCard {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text("Loan / EMI Calculator", fontFamily = SpaceGroteskFontFamily, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = SwissTextPrimary)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedTextField(value = loanPrincipal, onValueChange = { loanPrincipal = it }, label = { Text("Principal ($)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, colors = nexoraInputColors(), modifier = Modifier.weight(1f))
                                    OutlinedTextField(value = loanRate, onValueChange = { loanRate = it }, label = { Text("APR %") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, colors = nexoraInputColors(), modifier = Modifier.weight(0.75f))
                                    OutlinedTextField(value = loanMonths, onValueChange = { loanMonths = it }, label = { Text("Months") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, colors = nexoraInputColors(), modifier = Modifier.weight(0.75f))
                                }
                                Surface(shape = RoundedCornerShape(14.dp), color = SwissBlueWash, modifier = Modifier.fillMaxWidth()) {
                                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Text("Monthly EMI: $${String.format(Locale.US, "%,.2f", emi)}", fontFamily = JetBrainsMonoFontFamily, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = SwissPrimaryBlue)
                                        Text("Total Interest: $${String.format(Locale.US, "%,.2f", totalInterest)} · Total: $${String.format(Locale.US, "%,.2f", totalPayable)}", fontFamily = JetBrainsMonoFontFamily, fontSize = 11.5.sp, color = SwissTextSecondary)
                                    }
                                }
                            }
                        }
                    }

                    item(key = "sip_compound_calc") {
                        val m = sipMonthly.toDoubleOrNull() ?: 0.0
                        val rAnnual = sipRate.toDoubleOrNull() ?: 0.0
                        val yrs = (sipYears.toIntOrNull() ?: 1).coerceAtLeast(1)
                        val months = yrs * 12
                        val r = rAnnual / 12.0 / 100.0
                        val fv = if (r == 0.0) m * months else m * (((1 + r).pow(months) - 1) / r) * (1 + r)
                        val invested = m * months
                        val gain = (fv - invested).coerceAtLeast(0.0)

                        NexoraSwissCard {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text("Compound Interest & SIP Growth", fontFamily = SpaceGroteskFontFamily, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = SwissTextPrimary)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedTextField(value = sipMonthly, onValueChange = { sipMonthly = it }, label = { Text("Monthly ($)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, colors = nexoraInputColors(), modifier = Modifier.weight(1f))
                                    OutlinedTextField(value = sipRate, onValueChange = { sipRate = it }, label = { Text("Return %") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, colors = nexoraInputColors(), modifier = Modifier.weight(0.8f))
                                    OutlinedTextField(value = sipYears, onValueChange = { sipYears = it }, label = { Text("Years") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, colors = nexoraInputColors(), modifier = Modifier.weight(0.7f))
                                }
                                Surface(shape = RoundedCornerShape(14.dp), color = SwissEmeraldWash, modifier = Modifier.fillMaxWidth()) {
                                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Text("Projected Value: $${String.format(Locale.US, "%,.2f", fv)}", fontFamily = JetBrainsMonoFontFamily, fontWeight = FontWeight.Bold, fontSize = 15.5.sp, color = SwissEmerald)
                                        Text("Invested: $${String.format(Locale.US, "%,.0f", invested)} · Est. Gain: +$${String.format(Locale.US, "%,.2f", gain)}", fontFamily = JetBrainsMonoFontFamily, fontSize = 11.5.sp, color = SwissTextSecondary)
                                    }
                                }
                            }
                        }
                    }

                    item(key = "pct_discount_margin_calc") {
                        val base = pctBase.toDoubleOrNull() ?: 0.0
                        val rate = pctRate.toDoubleOrNull() ?: 0.0
                        val delta = base * (rate / 100.0)
                        val discounted = base - delta
                        val withTip = base + delta
                        val marginPct = if (withTip > 0.0) (delta / withTip) * 100.0 else 0.0

                        NexoraSwissCard {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text("Percentage, Discount, Tip & Margin", fontFamily = SpaceGroteskFontFamily, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = SwissTextPrimary)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedTextField(value = pctBase, onValueChange = { pctBase = it }, label = { Text("Base Amount ($)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, colors = nexoraInputColors(), modifier = Modifier.weight(1f))
                                    OutlinedTextField(value = pctRate, onValueChange = { pctRate = it }, label = { Text("Rate %") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, colors = nexoraInputColors(), modifier = Modifier.weight(0.75f))
                                }
                                Text(
                                    text = String.format(
                                        Locale.US,
                                        "%s%% = $%,.2f  ·  After Discount: $%,.2f\nWith Tip/Markup: $%,.2f  ·  Gross Margin: %.1f%%",
                                        pctRate.ifBlank { "0" }, delta, discounted, withTip, marginPct
                                    ),
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 12.sp,
                                    color = SwissPrimaryBlue
                                )
                            }
                        }
                    }

                    item(key = "amount_to_words") {
                        val numberVal = wordsAmount.toLongOrNull() ?: 0L
                        val wordsOut = if (wordsSystem == "Indian") numberToIndianWords(numberVal) else numberToInternationalWords(numberVal)
                        NexoraSwissCard {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("Cheque / Invoice Amount in Words", fontFamily = SpaceGroteskFontFamily, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = SwissTextPrimary)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    listOf("International", "Indian").forEach { sys ->
                                        FilterChip(selected = wordsSystem == sys, onClick = { wordsSystem = sys }, label = { Text(sys, fontSize = 11.5.sp) })
                                    }
                                }
                                OutlinedTextField(
                                    value = wordsAmount,
                                    onValueChange = { wordsAmount = it.filter { ch -> ch.isDigit() }.take(12) },
                                    label = { Text("Numeric Amount") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    singleLine = true,
                                    colors = nexoraInputColors(),
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Text("$wordsOut Only", fontFamily = InterFontFamily, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = SwissPrimaryBlue)
                            }
                        }
                    }

                    item(key = "date_age_planner") {
                        val daysSummary = remember(startDateStr, endDateStr) {
                            runCatching {
                                val s = LocalDate.parse(startDateStr.trim())
                                val e = LocalDate.parse(endDateStr.trim())
                                val totalDays = ChronoUnit.DAYS.between(s, e)
                                val bizDays = countBusinessDays(s, e)
                                "$totalDays calendar days · $bizDays business days (~${totalDays / 7} wks)"
                            }.getOrElse { "Enter YYYY-MM-DD dates" }
                        }
                        val ageSummary = remember(birthDateStr) {
                            runCatching {
                                val dob = LocalDate.parse(birthDateStr.trim())
                                val p = Period.between(dob, LocalDate.now())
                                "Exact Age: ${p.years} yrs, ${p.months} mos, ${p.days} days"
                            }.getOrElse { "Enter YYYY-MM-DD birth date" }
                        }
                        NexoraSwissCard {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("Date, Business Days & Age Planner", fontFamily = SpaceGroteskFontFamily, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = SwissTextPrimary)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedTextField(value = startDateStr, onValueChange = { startDateStr = it }, label = { Text("Start (YYYY-MM-DD)") }, singleLine = true, colors = nexoraInputColors(), modifier = Modifier.weight(1f))
                                    OutlinedTextField(value = endDateStr, onValueChange = { endDateStr = it }, label = { Text("End (YYYY-MM-DD)") }, singleLine = true, colors = nexoraInputColors(), modifier = Modifier.weight(1f))
                                }
                                Text(daysSummary, fontFamily = JetBrainsMonoFontFamily, fontWeight = FontWeight.SemiBold, fontSize = 12.sp, color = SwissEmerald)
                                OutlinedTextField(value = birthDateStr, onValueChange = { birthDateStr = it }, label = { Text("Birth Date (YYYY-MM-DD)") }, singleLine = true, colors = nexoraInputColors(), modifier = Modifier.fillMaxWidth())
                                Text(ageSummary, fontFamily = JetBrainsMonoFontFamily, fontSize = 12.sp, color = SwissPrimaryBlue)
                            }
                        }
                    }
                }
            }

            ToolWorkspace.PDF_IMAGE -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize().padding(contentPadding),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 28.dp)
                ) {
                    item(key = "local_pdf_creator") {
                        NexoraSwissCard {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.PictureAsPdf, contentDescription = null, tint = SwissCoral)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Local PDF Builder (Text → PDF)", fontFamily = SpaceGroteskFontFamily, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = SwissTextPrimary)
                                }
                                OutlinedTextField(value = pdfTitle, onValueChange = { pdfTitle = it }, label = { Text("Document Title") }, singleLine = true, colors = nexoraInputColors(), modifier = Modifier.fillMaxWidth())
                                OutlinedTextField(value = pdfBody, onValueChange = { pdfBody = it }, label = { Text("Content to render into PDF") }, minLines = 3, colors = nexoraInputColors(), modifier = Modifier.fillMaxWidth())
                                Button(
                                    onClick = { createPdfLauncher.launch("${pdfTitle.ifBlank { "nexora_note" }.replace(" ", "_")}.pdf") },
                                    shape = RoundedCornerShape(999.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = SwissCoral),
                                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("tools_export_pdf_button")
                                ) { Text("Export Local PDF", fontWeight = FontWeight.Bold) }
                            }
                        }
                    }

                    item(key = "local_pdf_merge_split") {
                        NexoraSwissCard {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text("Local PDF Merge, Split & Page Preview", fontFamily = SpaceGroteskFontFamily, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = SwissTextPrimary)
                                Text("Uses Android PdfRenderer + Storage Access Framework — files never leave your device.", fontFamily = InterFontFamily, fontSize = 12.5.sp, color = SwissTextSecondary)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedButton(onClick = { pickMergePdfsLauncher.launch(arrayOf("application/pdf")) }, shape = RoundedCornerShape(999.dp), modifier = Modifier.weight(1f)) {
                                        Text("Select PDFs (${mergePdfUris.size})", fontSize = 12.sp)
                                    }
                                    Button(onClick = { saveMergedPdfLauncher.launch("nexora_merged.pdf") }, enabled = mergePdfUris.size >= 2, shape = RoundedCornerShape(999.dp), colors = ButtonDefaults.buttonColors(containerColor = SwissPrimaryBlue), modifier = Modifier.weight(1f)) {
                                        Text("Merge Local", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                                OutlinedButton(onClick = { pickSplitPdfLauncher.launch(arrayOf("application/pdf")) }, shape = RoundedCornerShape(999.dp), modifier = Modifier.fillMaxWidth()) {
                                    Text(if (splitPageCount > 0) "Loaded PDF ($splitPageCount pages) — Pick Another" else "Open PDF to Preview & Split Pages", fontSize = 12.5.sp)
                                }
                                splitPreviewBitmap?.let { bmp ->
                                    Image(bitmap = bmp.asImageBitmap(), contentDescription = "PDF Page 1 Preview", contentScale = ContentScale.Fit, modifier = Modifier.fillMaxWidth().height(170.dp).clip(RoundedCornerShape(12.dp)))
                                }
                                if (splitPageCount > 0) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        OutlinedTextField(value = splitStartPage, onValueChange = { splitStartPage = it.filter(Char::isDigit) }, label = { Text("From Pg") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, colors = nexoraInputColors(), modifier = Modifier.weight(1f))
                                        OutlinedTextField(value = splitEndPage, onValueChange = { splitEndPage = it.filter(Char::isDigit) }, label = { Text("To Pg (max $splitPageCount)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, colors = nexoraInputColors(), modifier = Modifier.weight(1f))
                                    }
                                    Button(onClick = { saveSplitPdfLauncher.launch("nexora_split_pages.pdf") }, shape = RoundedCornerShape(999.dp), colors = ButtonDefaults.buttonColors(containerColor = SwissEmerald), modifier = Modifier.fillMaxWidth().heightIn(min = 46.dp)) {
                                        Text("Export Extracted Page Range", fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }

                    item(key = "local_image_optimizer") {
                        NexoraSwissCard {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Image, contentDescription = null, tint = SwissPrimaryBlue)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Local Image Resizer, Rotator & EXIF Strip", fontFamily = SpaceGroteskFontFamily, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = SwissTextPrimary)
                                }
                                Text(imageInfo, fontFamily = JetBrainsMonoFontFamily, fontSize = 11.5.sp, color = SwissPrimaryBlue)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                    listOf("JPEG", "WEBP").forEach { fmt ->
                                        FilterChip(selected = imageFormat == fmt, onClick = { imageFormat = fmt }, label = { Text(fmt, fontSize = 11.5.sp) })
                                    }
                                    Spacer(modifier = Modifier.weight(1f))
                                    OutlinedButton(onClick = { imageRotation = (imageRotation + 90) % 360 }, enabled = selectedImageUri != null, shape = RoundedCornerShape(999.dp)) {
                                        Icon(Icons.AutoMirrored.Filled.RotateRight, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("${imageRotation}°", fontSize = 12.sp)
                                    }
                                }
                                Text("Scale: ${imageScale.toInt()}%", fontFamily = InterFontFamily, fontSize = 12.sp, color = SwissTextSecondary)
                                Slider(value = imageScale, onValueChange = { imageScale = it }, valueRange = 25f..100f)
                                Text("Quality ($imageFormat): ${imageQuality.toInt()}%", fontFamily = InterFontFamily, fontSize = 12.sp, color = SwissTextSecondary)
                                Slider(value = imageQuality, onValueChange = { imageQuality = it }, valueRange = 30f..100f)
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Button(onClick = { pickImageLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }, shape = RoundedCornerShape(999.dp), colors = ButtonDefaults.buttonColors(containerColor = SwissPrimaryBlue), modifier = Modifier.weight(1f).heightIn(min = 48.dp)) {
                                        Text("Pick Photo", fontWeight = FontWeight.Bold)
                                    }
                                    Button(onClick = { saveImageLauncher.launch("nexora_optimized.${if (imageFormat == "WEBP") "webp" else "jpg"}") }, enabled = selectedImageUri != null, shape = RoundedCornerShape(999.dp), colors = ButtonDefaults.buttonColors(containerColor = SwissEmerald), modifier = Modifier.weight(1f).heightIn(min = 48.dp)) {
                                        Text("Save $imageFormat", fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            ToolWorkspace.DEV_SECURITY -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize().padding(contentPadding),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 28.dp)
                ) {
                    item(key = "password_generator") {
                        val charsetSize = 26 + (if (useUpper) 26 else 0) + (if (useDigits) 10 else 0) + (if (useSymbols) 20 else 0)
                        val entropyBits = (pwLength * ln(charsetSize.toDouble()) / ln(2.0)).toInt()
                        NexoraSwissCard {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text("Cryptographic Password Generator", fontFamily = SpaceGroteskFontFamily, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = SwissTextPrimary)
                                Surface(shape = RoundedCornerShape(14.dp), color = SwissBlueWash, modifier = Modifier.fillMaxWidth()) {
                                    Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Text(generatedPassword, fontFamily = JetBrainsMonoFontFamily, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = SwissTextPrimary, modifier = Modifier.weight(1f))
                                        IconButton(onClick = { copyToClipboard(context, "Password", generatedPassword) }) {
                                            Icon(Icons.Default.ContentCopy, contentDescription = "Copy Password", tint = SwissPrimaryBlue)
                                        }
                                        IconButton(onClick = { generatedPassword = generateSecurePassword(pwLength.toInt(), useUpper, useDigits, useSymbols) }) {
                                            Icon(Icons.Default.Refresh, contentDescription = "Regenerate Password", tint = SwissPrimaryBlue)
                                        }
                                    }
                                }
                                Text("Length: ${pwLength.toInt()} chars · Entropy: ~$entropyBits bits", fontFamily = JetBrainsMonoFontFamily, fontSize = 11.5.sp, color = SwissEmerald)
                                Slider(value = pwLength, onValueChange = { pwLength = it; generatedPassword = generateSecurePassword(it.toInt(), useUpper, useDigits, useSymbols) }, valueRange = 8f..36f)
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Checkbox(checked = useUpper, onCheckedChange = { useUpper = it }); Text("A-Z", fontSize = 12.sp)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Checkbox(checked = useDigits, onCheckedChange = { useDigits = it }); Text("0-9", fontSize = 12.sp)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Checkbox(checked = useSymbols, onCheckedChange = { useSymbols = it }); Text("!@#", fontSize = 12.sp)
                                }
                            }
                        }
                    }

                    item(key = "qr_generator_card") {
                        NexoraSwissCard {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.QrCode2, contentDescription = null, tint = SwissPrimaryBlue)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Offline QR Code Generator", fontFamily = SpaceGroteskFontFamily, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = SwissTextPrimary)
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    listOf(
                                        "URL" to "https://nexora.app",
                                        "Wi-Fi" to "WIFI:T:WPA;S:NEXORA_Lab;P:StrongPass123;;",
                                        "Wallet" to "0x71C7656EC7ab88b098defB751B7401B5f6d8976F",
                                        "Text" to "NEXORA Local Verified Note"
                                    ).forEach { (preset, sample) ->
                                        FilterChip(selected = qrPresetType == preset, onClick = { qrPresetType = preset; qrDraftInput = sample }, label = { Text(preset, fontSize = 11.5.sp) })
                                    }
                                }
                                OutlinedTextField(value = qrDraftInput, onValueChange = { qrDraftInput = it }, label = { Text("QR Payload ($qrPresetType)") }, singleLine = true, colors = nexoraInputColors(), modifier = Modifier.fillMaxWidth())
                                Button(onClick = { showQrDialog = true }, shape = RoundedCornerShape(999.dp), colors = ButtonDefaults.buttonColors(containerColor = SwissPrimaryBlue), modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("tools_open_qr_button")) {
                                    Icon(Icons.Default.QrCode2, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Generate, Style & Save QR Code", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }

                    item(key = "text_hash_json_toolkit") {
                        val wordCount = devTextInput.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }.size
                        val charCount = devTextInput.length
                        val lineCount = if (devTextInput.isEmpty()) 0 else devTextInput.lines().size
                        NexoraSwissCard {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text("JSON, Base64, SHA-256 & Text Case Lab", fontFamily = SpaceGroteskFontFamily, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = SwissTextPrimary)
                                Text("$wordCount words · $charCount chars · $lineCount line(s)", fontFamily = JetBrainsMonoFontFamily, fontSize = 11.sp, color = SwissPrimaryBlue)
                                OutlinedTextField(value = devTextInput, onValueChange = { devTextInput = it }, label = { Text("Input text, Base64, or JSON") }, minLines = 3, colors = nexoraInputColors(), modifier = Modifier.fillMaxWidth())
                                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Button(onClick = { devTextOutput = runCatching { val t = devTextInput.trim(); if (t.startsWith("[")) JSONArray(t).toString(2) else JSONObject(t).toString(2) }.getOrElse { "Invalid JSON: ${it.message}" } }) { Text("Format JSON", fontSize = 11.sp) }
                                    Button(onClick = { devTextOutput = Base64.encodeToString(devTextInput.toByteArray(), Base64.NO_WRAP) }) { Text("B64 Encode", fontSize = 11.sp) }
                                    OutlinedButton(onClick = { devTextOutput = runCatching { String(Base64.decode(devTextInput.trim(), Base64.DEFAULT)) }.getOrElse { "Invalid Base64: ${it.message}" } }) { Text("B64 Decode", fontSize = 11.sp) }
                                    Button(onClick = { val digest = MessageDigest.getInstance("SHA-256").digest(devTextInput.toByteArray()); devTextOutput = digest.joinToString("") { "%02x".format(it) } }, colors = ButtonDefaults.buttonColors(containerColor = SwissViolet)) { Text("SHA-256", fontSize = 11.sp) }
                                    OutlinedButton(onClick = { devTextOutput = devTextInput.uppercase(Locale.US) }) { Text("UPPER", fontSize = 11.sp) }
                                    OutlinedButton(onClick = { devTextOutput = toTitleCase(devTextInput) }) { Text("Title Case", fontSize = 11.sp) }
                                    OutlinedButton(onClick = { devTextOutput = toCamelCase(devTextInput) }) { Text("camelCase", fontSize = 11.sp) }
                                }
                                if (devTextOutput.isNotEmpty()) {
                                    Surface(shape = RoundedCornerShape(12.dp), color = SwissEmeraldWash, modifier = Modifier.fillMaxWidth()) {
                                        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.Top) {
                                            Text(devTextOutput, fontFamily = JetBrainsMonoFontFamily, fontSize = 11.5.sp, color = SwissTextPrimary, modifier = Modifier.weight(1f))
                                            IconButton(onClick = { copyToClipboard(context, "Result", devTextOutput) }) {
                                                Icon(Icons.Default.ContentCopy, contentDescription = "Copy Result", tint = SwissEmerald)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            ToolWorkspace.ON_CHAIN -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize().padding(contentPadding),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 28.dp)
                ) {
                    item(key = "onchain_gas_calc") {
                        val units = gasUnitsInput.toDoubleOrNull() ?: 21000.0
                        val gwei = gasGweiInput.toDoubleOrNull() ?: 18.0
                        val ethPrice = ethPriceInput.toDoubleOrNull() ?: 3340.0
                        val ethCost = units * gwei * 1e-9
                        val usdCost = ethCost * ethPrice

                        NexoraSwissCard {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text("On-Chain Gas Fee Estimator", fontFamily = SpaceGroteskFontFamily, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = SwissTextPrimary)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedTextField(value = gasUnitsInput, onValueChange = { gasUnitsInput = it }, label = { Text("Gas Units") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, colors = nexoraInputColors(), modifier = Modifier.weight(1f))
                                    OutlinedTextField(value = gasGweiInput, onValueChange = { gasGweiInput = it }, label = { Text("Gwei") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, colors = nexoraInputColors(), modifier = Modifier.weight(0.8f))
                                    OutlinedTextField(value = ethPriceInput, onValueChange = { ethPriceInput = it }, label = { Text("ETH $") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, colors = nexoraInputColors(), modifier = Modifier.weight(0.9f))
                                }
                                Surface(shape = RoundedCornerShape(14.dp), color = SwissBlueWash, modifier = Modifier.fillMaxWidth()) {
                                    Text(String.format(Locale.US, "Est. Fee: %.6f ETH  (≈ $%.2f USD)", ethCost, usdCost), fontFamily = JetBrainsMonoFontFamily, fontWeight = FontWeight.Bold, fontSize = 13.5.sp, color = SwissPrimaryBlue, modifier = Modifier.padding(14.dp))
                                }
                            }
                        }
                    }

                    item(key = "address_validator_card") {
                        val (valid, statusMsg) = remember(addressCheckInput) { validateMultiChainAddress(addressCheckInput) }
                        NexoraSwissCard {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("EVM / Bitcoin / Solana Address Validator", fontFamily = SpaceGroteskFontFamily, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = SwissTextPrimary)
                                OutlinedTextField(value = addressCheckInput, onValueChange = { addressCheckInput = it }, label = { Text("Wallet / Contract Address") }, singleLine = true, colors = nexoraInputColors(), modifier = Modifier.fillMaxWidth())
                                Surface(shape = RoundedCornerShape(12.dp), color = if (valid) SwissEmeraldWash else SwissCoralWash, modifier = Modifier.fillMaxWidth()) {
                                    Text(statusMsg, fontFamily = JetBrainsMonoFontFamily, fontWeight = FontWeight.SemiBold, fontSize = 12.sp, color = if (valid) SwissEmerald else SwissCoral, modifier = Modifier.padding(12.dp))
                                }
                            }
                        }
                    }

                    item(key = "hex_decimal_converter") {
                        val trimmed = hexOrDecInput.trim()
                        val conversionText = remember(trimmed) {
                            when {
                                trimmed.startsWith("0x", ignoreCase = true) -> {
                                    val dec = trimmed.drop(2).toBigIntegerOrNull(16)
                                    if (dec != null) "Decimal: $dec" else "Invalid hexadecimal string"
                                }
                                else -> {
                                    val dec = trimmed.toBigIntegerOrNull(10)
                                    if (dec != null) "Hex: 0x${dec.toString(16).uppercase()}" else "Enter decimal or 0x hex value"
                                }
                            }
                        }
                        NexoraSwissCard {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("Hex ↔ Decimal Converter", fontFamily = SpaceGroteskFontFamily, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = SwissTextPrimary)
                                OutlinedTextField(value = hexOrDecInput, onValueChange = { hexOrDecInput = it }, label = { Text("Decimal (e.g. 255) or Hex (0xFF)") }, singleLine = true, colors = nexoraInputColors(), modifier = Modifier.fillMaxWidth())
                                Text(conversionText, fontFamily = JetBrainsMonoFontFamily, fontWeight = FontWeight.Bold, fontSize = 13.5.sp, color = SwissViolet)
                            }
                        }
                    }

                    item(key = "unix_timestamp_converter") {
                        val convertedTs = remember(unixTimestampInput) { convertUnixTimestamp(unixTimestampInput) }
                        NexoraSwissCard {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Text("Unix Timestamp Converter", fontFamily = SpaceGroteskFontFamily, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = SwissTextPrimary)
                                    OutlinedButton(onClick = { unixTimestampInput = Instant.now().epochSecond.toString() }, shape = RoundedCornerShape(999.dp)) { Text("Now", fontSize = 11.5.sp) }
                                }
                                OutlinedTextField(value = unixTimestampInput, onValueChange = { unixTimestampInput = it.filter(Char::isDigit) }, label = { Text("Unix Epoch (seconds or ms)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, colors = nexoraInputColors(), modifier = Modifier.fillMaxWidth())
                                Text(convertedTs, fontFamily = JetBrainsMonoFontFamily, fontSize = 12.sp, color = SwissPrimaryBlue)
                            }
                        }
                    }
                }
            }

            ToolWorkspace.TEXT_COLOR -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize().padding(contentPadding),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 28.dp)
                ) {
                    item(key = "text_color_workspace") {
                        TextAndColorToolsWorkspace(onRecordReceipt = recordReceipt)
                    }
                    if (toolReceipts.isNotEmpty()) {
                        item(key = "text_color_receipts") {
                            ToolProcessingReceiptsCard(receipts = toolReceipts, onClearReceipts = { toolReceipts = emptyList() })
                        }
                    }
                }
            }

            ToolWorkspace.MATH_SCIENCE -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize().padding(contentPadding),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 28.dp)
                ) {
                    item(key = "math_science_workspace") {
                        MathAndScienceToolsWorkspace(onRecordReceipt = recordReceipt)
                    }
                    if (toolReceipts.isNotEmpty()) {
                        item(key = "math_science_receipts") {
                            ToolProcessingReceiptsCard(receipts = toolReceipts, onClearReceipts = { toolReceipts = emptyList() })
                        }
                    }
                }
            }

            ToolWorkspace.DEV_PRO -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize().padding(contentPadding),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 28.dp)
                ) {
                    item(key = "dev_pro_workspace") {
                        DeveloperProToolsWorkspace(onRecordReceipt = recordReceipt)
                    }
                    if (toolReceipts.isNotEmpty()) {
                        item(key = "dev_pro_receipts") {
                            ToolProcessingReceiptsCard(receipts = toolReceipts, onClearReceipts = { toolReceipts = emptyList() })
                        }
                    }
                }
            }
        }
    }
}
