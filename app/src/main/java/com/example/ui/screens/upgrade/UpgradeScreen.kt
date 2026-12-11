package com.example.ui.screens.upgrade

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Payment
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.repository.AuthRepository
import com.example.ui.components.NexoraLogoBadge
import com.example.ui.components.NexoraStyleScannerFrame
import com.example.ui.theme.FuturisticGoldPrimary
import com.example.ui.theme.PrimaryIndigo
import com.example.ui.theme.SecondaryCyan
import com.example.ui.viewmodel.AuthViewModel
import com.example.util.QrCodeGenerator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

enum class UpgradePlan(
    val title: String,
    val priceInr: Int,
    val durationText: String,
    val badge: String,
    val description: String,
    val isBestValue: Boolean
) {
    ONE_MONTH(
        title = "1 Month Unlimited",
        priceInr = AuthRepository.PRICE_1_MONTH_INR,
        durationText = "30 Days Access",
        badge = "MONTHLY",
        description = "Full unrestricted access to all AI models, image/video generation & sandbox IDE.",
        isBestValue = false
    ),
    THREE_MONTHS(
        title = "3 Months Special Offer",
        priceInr = AuthRepository.PRICE_3_MONTHS_INR,
        durationText = "90 Days Access",
        badge = "BEST VALUE • 50% OFF",
        description = "Super savings! Just ₹400/month. Unlimited queries, Nexora Smart AI Image, Nexora Video & App Builder.",
        isBestValue = true
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UpgradeScreen(
    authViewModel: AuthViewModel,
    onBack: () -> Unit,
    onNavigateToPayment: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val focusManager = LocalFocusManager.current
    val scope = rememberCoroutineScope()

    val currentUser by authViewModel.currentUser.collectAsStateWithLifecycle()
    val uiState by authViewModel.uiState.collectAsStateWithLifecycle()

    var selectedPlan by remember { mutableStateOf(UpgradePlan.THREE_MONTHS) }
    var transactionRef by remember { mutableStateOf("") }
    var isUpgrading by remember { mutableStateOf(false) }
    var showSuccessDialog by remember { mutableStateOf(false) }
    var qrBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var customScannerBitmap by remember { mutableStateOf(QrCodeGenerator.loadCustomMerchantScanner(context)) }
    var isGeneratingQr by remember { mutableStateOf(true) }

    val qrUploadLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                val saved = QrCodeGenerator.saveCustomMerchantScannerFromUri(context, uri)
                if (saved != null) {
                    customScannerBitmap = saved
                    Toast.makeText(context, "Merchant QR Scanner uploaded & saved!", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(context, "Could not load selected QR image.", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    val trialStatus = remember(currentUser) {
        authViewModel.getTrialStatus()
    }

    // Auto-generate genuine ISO-18004 scannable UPI QR code whenever selected plan changes
    LaunchedEffect(selectedPlan) {
        isGeneratingQr = true
        withContext(Dispatchers.Default) {
            val upiPayload = "upi://pay?pa=${AuthRepository.BENEFICIARY_UPI}" +
                    "&pn=NEXORA%20AI" +
                    "&am=${selectedPlan.priceInr}" +
                    "&cu=INR" +
                    "&tn=Nexora%20AI%20${selectedPlan.title.replace(" ", "%20")}"
            val bitmap = QrCodeGenerator.generateQrBitmap(
                content = upiPayload,
                dimension = 720,
                theme = QrCodeGenerator.QrTheme.NEXORA_SCANNER,
                centerBadgeText = null
            )
            withContext(Dispatchers.Main) {
                qrBitmap = bitmap
                isGeneratingQr = false
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("upgrade_back_button")) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White
                        )
                    }
                },
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        NexoraLogoBadge(size = 28.dp, showGlow = false)
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Upgrade & VIP Plans",
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            fontSize = 18.sp
                        )
                    }
                },
                actions = {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (currentUser?.isUnlimited == true) Color(0xFF10B981).copy(alpha = 0.2f) else FuturisticGoldPrimary.copy(alpha = 0.2f),
                        border = BorderStroke(
                            1.dp,
                            if (currentUser?.isUnlimited == true) Color(0xFF10B981) else FuturisticGoldPrimary
                        ),
                        modifier = Modifier.padding(end = 12.dp)
                    ) {
                        Text(
                            text = if (currentUser?.isUnlimited == true) "VIP LIFETIME" else "15D TRIAL",
                            color = if (currentUser?.isUnlimited == true) Color(0xFF10B981) else FuturisticGoldPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF0C101A))
            )
        }
    ) { padding ->
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(padding)
                .background(Color(0xFF07090F))
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {

            // Section 2: Current Account Quota & 15-Day Trial Status
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp)
                    .testTag("trial_quota_card"),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF111728)),
                border = BorderStroke(
                    1.dp,
                    if (currentUser?.isUnlimited == true) Color(0xFF10B981).copy(alpha = 0.6f) else Color(0xFF1F2B45)
                )
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = if (currentUser?.isUnlimited == true) "⚡ Lifetime VIP · ∞ Credits Active" else "15-Day Free Trial Quota",
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = if (currentUser?.isUnlimited == true) Color(0xFF10B981) else Color.White
                            )
                            Text(
                                text = currentUser?.email ?: "Not signed in",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.Gray,
                                fontSize = 11.sp
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (currentUser?.isUnlimited == true) Color(0xFF10B981) else FuturisticGoldPrimary
                        ) {
                            Text(
                                text = if (currentUser?.isUnlimited == true) "∞ INFINITY" else "${currentUser?.credits ?: 150} CREDITS",
                                color = Color.Black,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 11.sp,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    if (currentUser?.isUnlimited == true) {
                        Text(
                            text = "Your account has Lifetime VIP with ∞ infinity credits. Zero limits on deep reasoning, multimodal vision, Nexora Smart AI Image studio, Nexora Video animations, code runner, and web generator.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF94A3B8),
                            lineHeight = 18.sp,
                            fontSize = 12.sp
                        )
                    } else {
                        // Trial statistics bar
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Credits Remaining: ${currentUser?.credits ?: 150} / 150",
                                fontSize = 11.5.sp,
                                color = SecondaryCyan
                            )
                            Text(
                                text = "${trialStatus.daysRemaining} days left of 15-day trial",
                                fontSize = 11.5.sp,
                                color = Color.LightGray
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        val progress = ((currentUser?.credits ?: 150).toFloat() / 150f).coerceIn(0f, 1f)
                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp)),
                            color = SecondaryCyan,
                            trackColor = Color(0xFF1C273E)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Rate: 5 chats = 1 credit loose (up to 750 free messages!). After your 15 days or 150 credits, upgrade below for unlimited high-speed access.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF94A3B8),
                            fontSize = 11.sp
                        )
                    }
                }
            }

            // Section 3: Pricing Plans (1 Month: 800 INR, 3 Months Offer: 1200 INR)
            Text(
                text = "Choose Your Upgrade Plan",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White,
                fontSize = 16.sp
            )
            Text(
                text = "Instant activation upon payment confirmation to beneficiary account.",
                style = MaterialTheme.typography.bodySmall,
                color = Color.Gray,
                fontSize = 11.5.sp
            )
            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Plan 1: 1 Month (800)
                PlanSelectCard(
                    plan = UpgradePlan.ONE_MONTH,
                    isSelected = selectedPlan == UpgradePlan.ONE_MONTH,
                    onSelect = { selectedPlan = UpgradePlan.ONE_MONTH },
                    modifier = Modifier.weight(1f).testTag("select_plan_one_month")
                )

                // Plan 2: 3 Months (1200 Special Offer)
                PlanSelectCard(
                    plan = UpgradePlan.THREE_MONTHS,
                    isSelected = selectedPlan == UpgradePlan.THREE_MONTHS,
                    onSelect = { selectedPlan = UpgradePlan.THREE_MONTHS },
                    modifier = Modifier.weight(1f).testTag("select_plan_three_months")
                )
            }

            // Shortcut Card to Full Scan-to-Pay PaymentScreen
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onNavigateToPayment() }
                    .testTag("open_scan_to_pay_gateway_banner"),
                shape = RoundedCornerShape(14.dp),
                color = Color(0xFF0F172A),
                border = BorderStroke(1.dp, Brush.horizontalGradient(listOf(SecondaryCyan, FuturisticGoldPrimary)))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(SecondaryCyan.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Default.QrCodeScanner,
                                contentDescription = null,
                                tint = SecondaryCyan,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "Dedicated Scan-to-Pay Gateway",
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                fontSize = 13.sp
                            )
                            Text(
                                text = "Dynamic UPI QR • Custom Amount • 1-Tap App Pay",
                                color = Color(0xFF94A3B8),
                                fontSize = 10.5.sp
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = FuturisticGoldPrimary.copy(alpha = 0.2f),
                        border = BorderStroke(1.dp, FuturisticGoldPrimary)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "OPEN",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = FuturisticGoldPrimary
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(
                                Icons.Default.OpenInNew,
                                contentDescription = null,
                                tint = FuturisticGoldPrimary,
                                modifier = Modifier.size(12.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Section 4: Universal UPI & Online Banking Payment Scanner Terminal
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("online_banking_scanner_card"),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF101626)),
                border = BorderStroke(1.5.dp, Brush.horizontalGradient(listOf(PrimaryIndigo, SecondaryCyan)))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    // Header with Online Banking & UPI badges
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(PrimaryIndigo.copy(alpha = 0.25f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Default.AccountBalance,
                                    contentDescription = null,
                                    tint = SecondaryCyan,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "UPI & Online Banking Scanner",
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White,
                                    fontSize = 14.5.sp
                                )
                                Text(
                                    text = "Pay through Any Banking or UPI App",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SecondaryCyan,
                                    fontSize = 11.sp
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = Color(0xFF10B981).copy(alpha = 0.2f),
                            border = BorderStroke(1.dp, Color(0xFF10B981))
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFF10B981))
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "ALL BANKS LIVE",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF10B981)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Supported Systems Banner
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0xFF0B101D))
                            .padding(horizontal = 10.dp, vertical = 8.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.FlashOn, contentDescription = null, tint = FuturisticGoldPrimary, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Supported Online Banking & UPI Apps",
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = FuturisticGoldPrimary
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Google Pay • PhonePe • Paytm • BHIM • Cred • Amazon Pay • SBI YONO • HDFC • ICICI iMobile • Axis • Kotak • All Net Banking",
                            fontSize = 10.sp,
                            color = Color(0xFF94A3B8),
                            lineHeight = 14.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Live Interactive QR Scanner Viewfinder Terminal
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color(0xFF080C16))
                            .border(1.dp, Color(0xFF1B253D), RoundedCornerShape(16.dp))
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                Icons.Default.QrCodeScanner,
                                contentDescription = null,
                                tint = if (selectedPlan == UpgradePlan.THREE_MONTHS) FuturisticGoldPrimary else SecondaryCyan,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Official Merchant Scanner • ₹${selectedPlan.priceInr}",
                                fontWeight = FontWeight.ExtraBold,
                                color = if (selectedPlan == UpgradePlan.THREE_MONTHS) FuturisticGoldPrimary else SecondaryCyan,
                                fontSize = 13.5.sp
                            )
                        }

                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Point camera or scan with any banking app to pay ₹${selectedPlan.priceInr}",
                            fontSize = 11.sp,
                            color = Color.Gray,
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        // NEXORA Style Scanner Frame (Exact same scannable QR & split-border geometry in Nexora aesthetic)
                        val activeDisplayQr = customScannerBitmap ?: qrBitmap
                        NexoraStyleScannerFrame(
                            qrBitmap = activeDisplayQr,
                            isLoading = isGeneratingQr,
                            amountInr = selectedPlan.priceInr,
                            isCustomUploaded = customScannerBitmap != null,
                            imageTestTag = "upgrade_merchant_qr_image"
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        // Upload / Swap Custom Merchant QR Scanner Row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    qrUploadLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                },
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, Color(0xFF00B9F1)),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("upload_custom_scanner_qr_btn")
                            ) {
                                Icon(Icons.Default.QrCode2, contentDescription = null, tint = Color(0xFF00B9F1), modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (customScannerBitmap != null) "Change Scanner QR" else "Upload Scanner QR",
                                    fontSize = 11.5.sp,
                                    color = Color(0xFF00B9F1),
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            if (customScannerBitmap != null) {
                                OutlinedButton(
                                    onClick = {
                                        QrCodeGenerator.clearCustomMerchantScanner(context)
                                        customScannerBitmap = null
                                        Toast.makeText(context, "Switched back to Official Dynamic UPI QR.", Toast.LENGTH_SHORT).show()
                                    },
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.dp, Color(0xFF64748B)),
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag("reset_official_qr_btn")
                                ) {
                                    Text("Official QR", fontSize = 11.sp, color = Color(0xFFCBD5E1), fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Quick Payment Tools (Direct Pay in App & Share Scanner QR — no raw UPI ID shown or copied)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            // Button 1: Open UPI / Online Banking App
                            Button(
                                onClick = {
                                    val upiUri = Uri.parse(
                                        "upi://pay?pa=${AuthRepository.BENEFICIARY_UPI}" +
                                                "&pn=NEXORA%20VIP%20AI" +
                                                "&am=${selectedPlan.priceInr}" +
                                                "&cu=INR" +
                                                "&tn=Nexora%20AI%20VIP%20Upgrade"
                                    )
                                    val upiIntent = Intent(Intent.ACTION_VIEW, upiUri)
                                    try {
                                        context.startActivity(Intent.createChooser(upiIntent, "Pay ₹${selectedPlan.priceInr} via UPI / Banking App"))
                                    } catch (e: Exception) {
                                        Toast.makeText(context, "Scan the Nexora QR scanner with any UPI or Banking app to complete payment.", Toast.LENGTH_LONG).show()
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = PrimaryIndigo),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("open_upi_app_button")
                            ) {
                                Icon(Icons.Default.Payment, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Pay in App", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }

                            // Button 2: Share / Save QR Scanner
                            OutlinedButton(
                                onClick = {
                                    val bmpToShare = customScannerBitmap ?: qrBitmap
                                    bmpToShare?.let { bmp ->
                                        try {
                                            val cachePath = java.io.File(context.cacheDir, "images")
                                            cachePath.mkdirs()
                                            val file = java.io.File(cachePath, "nexora_upi_qr.png")
                                            val stream = java.io.FileOutputStream(file)
                                            bmp.compress(Bitmap.CompressFormat.PNG, 100, stream)
                                            stream.close()
                                            val contentUri = androidx.core.content.FileProvider.getUriForFile(
                                                context,
                                                "${context.packageName}.fileprovider",
                                                file
                                            )
                                            val shareIntent = Intent().apply {
                                                action = Intent.ACTION_SEND
                                                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                                setDataAndType(contentUri, context.contentResolver.getType(contentUri))
                                                putExtra(Intent.EXTRA_STREAM, contentUri)
                                                type = "image/png"
                                            }
                                            context.startActivity(Intent.createChooser(shareIntent, "Share / Scan QR in Banking App"))
                                        } catch (e: Exception) {
                                            Toast.makeText(context, "Scan the Nexora QR directly with any UPI app.", Toast.LENGTH_SHORT).show()
                                        }
                                    }
                                },
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, FuturisticGoldPrimary),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("share_qr_scanner_button")
                            ) {
                                Icon(Icons.Default.Share, contentDescription = null, tint = FuturisticGoldPrimary, modifier = Modifier.size(15.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Share Scanner", fontSize = 12.sp, color = FuturisticGoldPrimary, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Step 3: Transaction Ref / UTR Submission & Immediate Activation
                    Text(
                        text = "Enter Transaction UTR / Ref ID",
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        fontSize = 12.5.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    OutlinedTextField(
                        value = transactionRef,
                        onValueChange = { transactionRef = it },
                        placeholder = { Text("e.g. 425619842109 or UPI Ref Number", fontSize = 12.sp, color = Color.Gray) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("transaction_utr_input"),
                        shape = RoundedCornerShape(10.dp),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(onDone = {
                            keyboardController?.hide()
                            focusManager.clearFocus()
                        }),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = SecondaryCyan,
                            unfocusedBorderColor = Color(0xFF263554),
                            focusedContainerColor = Color(0xFF0A0F1D),
                            unfocusedContainerColor = Color(0xFF0A0F1D)
                        )
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Button(
                        onClick = {
                            keyboardController?.hide()
                            focusManager.clearFocus()
                            val refToSubmit = transactionRef.ifBlank { "UPI-${System.currentTimeMillis()}" }
                            isUpgrading = true
                            authViewModel.upgradeToUnlimited(
                                planName = selectedPlan.title,
                                transactionRef = refToSubmit
                            ) { success, msg ->
                                isUpgrading = false
                                if (success) {
                                    showSuccessDialog = true
                                } else {
                                    Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
                                }
                            }
                        },
                        enabled = !isUpgrading,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (selectedPlan == UpgradePlan.THREE_MONTHS) Color(0xFFD4AF37) else SecondaryCyan,
                            contentColor = Color.Black
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("verify_activate_button")
                    ) {
                        if (isUpgrading) {
                            CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color.Black, strokeWidth = 2.dp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Activating Account...", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        } else {
                            Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                "Verify & Activate Unlimited Plan (₹${selectedPlan.priceInr})",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 13.sp
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Section 5: Included Features List
            Text(
                text = "What's Included in Your Upgrade",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Spacer(modifier = Modifier.height(8.dp))

            listOf(
                "Unlocks Coding Studio — full multi-language AI IDE & debugger",
                "Unlocks Python System — interactive Python runner & notebooks",
                "Unlocks Plugin System — modular AI plugins & automation hub",
                "Unlocks Code Academy — 20 languages, Python IDE & Cyber Labs",
                "Unrestricted AI queries & priority ultra-low latency models",
                "Multi-file multimodal analysis (PDF, Code, Datasets, Audio)",
                "Interactive Web & Mobile App Builder with live sandbox preview",
                "24/7 dedicated VIP priority support & online banking resolution"
            ).forEach { feature ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = null,
                        tint = Color(0xFF10B981),
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = feature,
                        fontSize = 12.sp,
                        color = Color(0xFFCBD5E1)
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }

    // Success Activation Celebration Dialog
    if (showSuccessDialog) {
        androidx.compose.ui.window.Dialog(onDismissRequest = {
            showSuccessDialog = false
            onBack()
        }) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("upgrade_success_dialog"),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A)),
                border = BorderStroke(2.dp, FuturisticGoldPrimary)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(60.dp)
                            .clip(CircleShape)
                            .background(FuturisticGoldPrimary.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.DoneAll, contentDescription = null, tint = FuturisticGoldPrimary, modifier = Modifier.size(34.dp))
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = "VIP Access Activated! 🎉",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 18.sp,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Your account has been upgraded to ${selectedPlan.title} (₹${selectedPlan.priceInr})!\nYou now have 999,999 credits and unlimited high-performance AI access.",
                        fontSize = 12.sp,
                        color = Color(0xFFCBD5E1),
                        textAlign = TextAlign.Center,
                        lineHeight = 18.sp
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = {
                            showSuccessDialog = false
                            onBack()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = FuturisticGoldPrimary, contentColor = Color.Black),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth().testTag("continue_to_workspace_button")
                    ) {
                        Text("Continue to Workspace", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }
            }
        }
    }
}

@Composable
fun PlanSelectCard(
    plan: UpgradePlan,
    isSelected: Boolean,
    onSelect: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .clickable { onSelect() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) Color(0xFF141D32) else Color(0xFF0F1524)
        ),
        border = BorderStroke(
            width = if (isSelected) 2.dp else 1.dp,
            color = if (isSelected) {
                if (plan.isBestValue) FuturisticGoldPrimary else SecondaryCyan
            } else Color(0xFF1E283E)
        )
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            // Plan badge
            Surface(
                shape = RoundedCornerShape(6.dp),
                color = if (plan.isBestValue) FuturisticGoldPrimary else SecondaryCyan.copy(alpha = 0.2f),
                modifier = Modifier.align(Alignment.Start)
            ) {
                Text(
                    text = plan.badge,
                    color = if (plan.isBestValue) Color.Black else SecondaryCyan,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 9.sp,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = plan.title,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = Color.White
            )

            Spacer(modifier = Modifier.height(4.dp))

            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = "₹${plan.priceInr}",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 20.sp,
                    color = if (plan.isBestValue) FuturisticGoldPrimary else SecondaryCyan
                )
                Text(
                    text = if (plan == UpgradePlan.ONE_MONTH) " / mo" else " / 3 mo",
                    fontSize = 11.sp,
                    color = Color.Gray,
                    modifier = Modifier.padding(bottom = 2.dp)
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = plan.durationText,
                fontSize = 10.5.sp,
                color = Color(0xFF94A3B8)
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = plan.description,
                fontSize = 10.sp,
                color = Color.Gray,
                lineHeight = 14.sp
            )
        }
    }
}
