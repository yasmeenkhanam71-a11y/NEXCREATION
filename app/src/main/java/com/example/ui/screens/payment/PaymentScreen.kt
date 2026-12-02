package com.example.ui.screens.payment

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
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
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.CurrencyRupee
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Payment
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Shield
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.repository.AuthRepository
import com.example.ui.components.NexoraLogoBadge
import com.example.ui.theme.FuturisticGoldPrimary
import com.example.ui.theme.PrimaryIndigo
import com.example.ui.theme.SecondaryCyan
import com.example.ui.viewmodel.AuthViewModel
import com.example.util.DeviceMediaFileManager
import com.example.util.QrCodeGenerator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Payment Packages and Plans
 */
sealed class PaymentOption(
    val id: String,
    val title: String,
    val priceInr: Int,
    val badge: String,
    val subtitle: String,
    val isBestValue: Boolean
) {
    object ThreeMonthsVip : PaymentOption(
        id = "vip_3_months",
        title = "3 Months VIP Pass",
        priceInr = AuthRepository.PRICE_3_MONTHS_INR,
        badge = "BEST VALUE • 50% OFF",
        subtitle = "Full unlimited models, Nexora Smart AI Image, Nexora Video & App Builder (₹400/mo)",
        isBestValue = true
    )

    object OneMonthVip : PaymentOption(
        id = "vip_1_month",
        title = "1 Month VIP Pass",
        priceInr = AuthRepository.PRICE_1_MONTH_INR,
        badge = "MONTHLY",
        subtitle = "Unlimited AI queries, Reasoning CoT & Code Studio",
        isBestValue = false
    )

    object Booster1500 : PaymentOption(
        id = "booster_1500",
        title = "1,500 Credits Pack",
        priceInr = 499,
        badge = "POPULAR BOOSTER",
        subtitle = "Adds 1,500 persistent generation credits to your account",
        isBestValue = false
    )

    object Booster500 : PaymentOption(
        id = "booster_500",
        title = "500 Credits Starter",
        priceInr = 199,
        badge = "STARTER",
        subtitle = "Adds 500 AI credits for deep reasoning and code generation",
        isBestValue = false
    )

    class CustomAmount(val customInr: Int) : PaymentOption(
        id = "custom_amount",
        title = "Custom Top-Up (₹$customInr)",
        priceInr = customInr,
        badge = "FLEXIBLE",
        subtitle = "Dynamic UPI payment for custom credits top-up",
        isBestValue = false
    )
}

/**
 * Production-ready PaymentScreen component with a dynamic QR code generator for UPI payments.
 * Replaces manual phone number entry with a modern, secure scan-to-pay interface.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun PaymentScreen(
    authViewModel: AuthViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val focusManager = LocalFocusManager.current
    val scope = rememberCoroutineScope()

    val currentUser by authViewModel.currentUser.collectAsStateWithLifecycle()
    val uiState by authViewModel.uiState.collectAsStateWithLifecycle()

    var selectedOption by remember { mutableStateOf<PaymentOption>(PaymentOption.ThreeMonthsVip) }
    var customAmountText by remember { mutableStateOf("1000") }
    var isCustomMode by remember { mutableStateOf(false) }

    var selectedQrTheme by remember { mutableStateOf(QrCodeGenerator.QrTheme.FUTURISTIC_GOLD) }
    var transactionRef by remember { mutableStateOf("") }
    var qrBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var isGeneratingQr by remember { mutableStateOf(false) }
    var isVerifying by remember { mutableStateOf(false) }
    var showSuccessBanner by remember { mutableStateOf(false) }

    val effectivePrice = if (isCustomMode) {
        customAmountText.toIntOrNull()?.coerceAtLeast(10) ?: 1000
    } else {
        selectedOption.priceInr
    }

    // Build the official NPCI UPI Deep Link URI
    val upiPayload = remember(effectivePrice) {
        "upi://pay?pa=${AuthRepository.BENEFICIARY_UPI}" +
                "&pn=NEXORA%20VIP%20AI" +
                "&am=$effectivePrice" +
                "&cu=INR" +
                "&tn=Nexora%20AI%20VIP%20Subscription"
    }

    // Dynamic QR generation whenever price, payload or theme changes
    LaunchedEffect(upiPayload, selectedQrTheme) {
        isGeneratingQr = true
        withContext(Dispatchers.Default) {
            val bmp = QrCodeGenerator.generateQrBitmap(
                content = upiPayload,
                dimension = 750,
                theme = selectedQrTheme,
                centerBadgeText = "UPI"
            )
            qrBitmap = bmp
        }
        isGeneratingQr = false
    }

    // Laser scanning animation for QR frame
    val infiniteTransition = rememberInfiniteTransition(label = "laser_transition")
    val laserOffsetY by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 220f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "laser_scan"
    )

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .testTag("payment_screen_scaffold"),
        containerColor = Color(0xFF060913),
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        NexoraLogoBadge(size = 28.dp)
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "Scan-to-Pay UPI Gateway",
                                fontWeight = FontWeight.Bold,
                                fontSize = 17.sp,
                                color = Color.White
                            )
                            Text(
                                text = "Zero Manual Phone Entry • Instant Activation",
                                fontSize = 11.sp,
                                color = SecondaryCyan
                            )
                        }
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("payment_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF0A0F1D)
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Hero Highlight Card: Replaces Manual Phone Number Entry
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("scan_to_pay_hero_card"),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFF0F172A)
                ),
                border = BorderStroke(1.5.dp, Brush.horizontalGradient(listOf(SecondaryCyan, FuturisticGoldPrimary)))
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(SecondaryCyan.copy(alpha = 0.2f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.QrCodeScanner,
                                    contentDescription = null,
                                    tint = SecondaryCyan,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "Scan & Pay Replaces Manual Typing",
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    fontSize = 13.5.sp
                                )
                                Text(
                                    text = "Seamless NPCI Scan-to-Pay Gateway",
                                    color = Color(0xFF94A3B8),
                                    fontSize = 11.sp
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = Color(0xFF10B981).copy(alpha = 0.2f),
                            border = BorderStroke(1.dp, Color(0xFF10B981))
                        ) {
                            Text(
                                text = "ACTIVE",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color(0xFF10B981),
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Comparison Badges
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Color(0xFF261820),
                            border = BorderStroke(1.dp, Color(0xFFE11D48).copy(alpha = 0.5f)),
                            modifier = Modifier.weight(1f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("❌", fontSize = 12.sp)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "Manual Phone Input",
                                    fontSize = 10.5.sp,
                                    color = Color(0xFFFDA4AF),
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Color(0xFF062E25),
                            border = BorderStroke(1.dp, Color(0xFF10B981).copy(alpha = 0.7f)),
                            modifier = Modifier.weight(1.2f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("✅", fontSize = 12.sp)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "1-Tap QR & UPI Intent",
                                    fontSize = 10.5.sp,
                                    color = Color(0xFF6EE7B7),
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Section 1: Choose Subscription Plan or Booster
            Text(
                text = "1. Select Plan or Top-Up Amount",
                fontWeight = FontWeight.Bold,
                color = Color.White,
                fontSize = 14.sp,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Plan Options Cards
            listOf(
                PaymentOption.ThreeMonthsVip,
                PaymentOption.OneMonthVip,
                PaymentOption.Booster1500,
                PaymentOption.Booster500
            ).forEach { option ->
                val isSelected = !isCustomMode && selectedOption.id == option.id
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .clickable {
                            isCustomMode = false
                            selectedOption = option
                        }
                        .testTag("plan_card_${option.id}"),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isSelected) Color(0xFF131D33) else Color(0xFF0B101D)
                    ),
                    border = BorderStroke(
                        width = if (isSelected) 1.5.dp else 1.dp,
                        color = if (isSelected) FuturisticGoldPrimary else Color(0xFF1F293D)
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = option.title,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    fontSize = 13.5.sp
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Surface(
                                    shape = RoundedCornerShape(4.dp),
                                    color = if (option.isBestValue) FuturisticGoldPrimary.copy(alpha = 0.2f) else SecondaryCyan.copy(alpha = 0.15f)
                                ) {
                                    Text(
                                        text = option.badge,
                                        fontSize = 8.5.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = if (option.isBestValue) FuturisticGoldPrimary else SecondaryCyan,
                                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = option.subtitle,
                                fontSize = 11.sp,
                                color = Color(0xFF94A3B8)
                            )
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "₹${option.priceInr}",
                                fontWeight = FontWeight.ExtraBold,
                                color = if (isSelected) FuturisticGoldPrimary else Color.White,
                                fontSize = 16.sp
                            )
                            if (isSelected) {
                                Icon(
                                    Icons.Default.CheckCircle,
                                    contentDescription = "Selected",
                                    tint = FuturisticGoldPrimary,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Custom Amount Toggle Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
                    .clickable { isCustomMode = true }
                    .testTag("plan_card_custom"),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (isCustomMode) Color(0xFF131D33) else Color(0xFF0B101D)
                ),
                border = BorderStroke(
                    width = if (isCustomMode) 1.5.dp else 1.dp,
                    color = if (isCustomMode) SecondaryCyan else Color(0xFF1F293D)
                )
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Default.CurrencyRupee,
                                contentDescription = null,
                                tint = SecondaryCyan,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Custom Top-Up Amount",
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                fontSize = 13.5.sp
                            )
                        }
                        if (isCustomMode) {
                            Icon(
                                Icons.Default.CheckCircle,
                                contentDescription = "Selected",
                                tint = SecondaryCyan,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    if (isCustomMode) {
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = customAmountText,
                            onValueChange = { customAmountText = it.filter { char -> char.isDigit() } },
                            label = { Text("Enter Amount in INR (₹)") },
                            prefix = { Text("₹ ", color = SecondaryCyan, fontWeight = FontWeight.Bold) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("custom_amount_input"),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
                            keyboardActions = KeyboardActions(onDone = {
                                keyboardController?.hide()
                                focusManager.clearFocus()
                            }),
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = SecondaryCyan,
                                unfocusedBorderColor = Color(0xFF263554),
                                focusedContainerColor = Color(0xFF0A0F1D),
                                unfocusedContainerColor = Color(0xFF0A0F1D)
                            )
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Section 2: Interactive Dynamic QR Code Scanner & Viewfinder Terminal
            Text(
                text = "2. Scan Dynamic QR Code with Any UPI App",
                fontWeight = FontWeight.Bold,
                color = Color.White,
                fontSize = 14.sp,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Supported Banking System Carousel Badges
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFF0B101D))
                    .padding(horizontal = 10.dp, vertical = 8.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.FlashOn,
                        contentDescription = null,
                        tint = FuturisticGoldPrimary,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Instant 1-Tap UPI Apps Supported",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = FuturisticGoldPrimary
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Google Pay • PhonePe • Paytm • BHIM • Cred • Amazon Pay • SBI YONO • HDFC • ICICI • Axis • All UPI Apps",
                    fontSize = 10.sp,
                    color = Color(0xFF94A3B8),
                    lineHeight = 14.sp
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // High-Definition Viewfinder QR Terminal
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
                        tint = if (selectedOption.isBestValue) FuturisticGoldPrimary else SecondaryCyan,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Official NPCI Merchant QR • ₹$effectivePrice",
                        fontWeight = FontWeight.ExtraBold,
                        color = if (selectedOption.isBestValue) FuturisticGoldPrimary else SecondaryCyan,
                        fontSize = 14.sp
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Scan with your phone's camera, Google Pay, PhonePe, or Paytm",
                    fontSize = 11.sp,
                    color = Color.Gray,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Futuristic Viewfinder Frame with animated laser scan
                Box(
                    modifier = Modifier
                        .size(240.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xFF0F1524))
                        .border(1.5.dp, Brush.linearGradient(listOf(SecondaryCyan, FuturisticGoldPrimary)), RoundedCornerShape(16.dp))
                        .padding(12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    if (isGeneratingQr || qrBitmap == null) {
                        CircularProgressIndicator(color = SecondaryCyan, modifier = Modifier.size(36.dp))
                    } else {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color.White)
                                .padding(8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                bitmap = qrBitmap!!.asImageBitmap(),
                                contentDescription = "Scan to pay ₹$effectivePrice via UPI",
                                modifier = Modifier
                                    .fillMaxSize()
                                    .testTag("qr_code_image")
                            )

                            // Subtle animated scanning laser line
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(2.5.dp)
                                    .offset(y = (laserOffsetY - 110f).dp)
                                    .background(
                                        Brush.horizontalGradient(
                                            listOf(
                                                Color.Transparent,
                                                SecondaryCyan.copy(alpha = 0.8f),
                                                Color.White,
                                                SecondaryCyan.copy(alpha = 0.8f),
                                                Color.Transparent
                                            )
                                        )
                                    )
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Action Tools: Pay in App, Share QR, Copy UPI ID
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    // Tool 1: 1-Tap Launch Installed UPI App
                    Button(
                        onClick = {
                            val upiUri = Uri.parse(upiPayload)
                            val upiIntent = Intent(Intent.ACTION_VIEW, upiUri)
                            try {
                                context.startActivity(Intent.createChooser(upiIntent, "Pay ₹$effectivePrice with UPI App"))
                            } catch (e: Exception) {
                                Toast.makeText(context, "Scan the QR code with any UPI or Banking app to complete payment.", Toast.LENGTH_LONG).show()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryIndigo),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .weight(1.1f)
                            .testTag("pay_in_upi_app_button")
                    ) {
                        Icon(Icons.Default.Payment, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Pay in App", fontWeight = FontWeight.Bold, fontSize = 11.5.sp)
                    }

                    // Tool 2: Share / Save QR Code
                    OutlinedButton(
                        onClick = {
                            qrBitmap?.let { bmp ->
                                scope.launch {
                                    try {
                                        val res = DeviceMediaFileManager.saveImageToDeviceStorage(
                                            context = context,
                                            bitmap = bmp,
                                            title = "Nexora_UPI_${effectivePrice}",
                                            format = Bitmap.CompressFormat.PNG
                                        )
                                        if (res.isSuccess) {
                                            val uri = res.getOrNull()?.first
                                            if (uri != null) {
                                                DeviceMediaFileManager.shareMediaUri(
                                                    context = context,
                                                    uri = uri,
                                                    mimeType = "image/png",
                                                    title = "Nexora UPI QR ₹$effectivePrice"
                                                )
                                            } else {
                                                Toast.makeText(context, "QR saved to device storage!", Toast.LENGTH_SHORT).show()
                                            }
                                        } else {
                                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                            val clip = ClipData.newPlainText("Merchant UPI", AuthRepository.BENEFICIARY_UPI)
                                            clipboard.setPrimaryClip(clip)
                                            Toast.makeText(context, "UPI address copied to clipboard!", Toast.LENGTH_SHORT).show()
                                        }
                                    } catch (e: Exception) {
                                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                        val clip = ClipData.newPlainText("Merchant UPI", AuthRepository.BENEFICIARY_UPI)
                                        clipboard.setPrimaryClip(clip)
                                        Toast.makeText(context, "Official payment address copied.", Toast.LENGTH_SHORT).show()
                                    }
                                }
                            }
                        },
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, FuturisticGoldPrimary),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("share_save_qr_button")
                    ) {
                        Icon(Icons.Default.Share, contentDescription = null, tint = FuturisticGoldPrimary, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Share QR", fontSize = 11.sp, color = FuturisticGoldPrimary, fontWeight = FontWeight.Bold)
                    }

                    // Tool 3: Copy Merchant UPI ID
                    OutlinedButton(
                        onClick = {
                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            val clip = ClipData.newPlainText("Merchant UPI ID", AuthRepository.BENEFICIARY_UPI)
                            clipboard.setPrimaryClip(clip)
                            Toast.makeText(context, "Merchant UPI ID copied! Paste into any payment app.", Toast.LENGTH_SHORT).show()
                        },
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, SecondaryCyan),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("copy_upi_id_button")
                    ) {
                        Icon(Icons.Default.ContentCopy, contentDescription = null, tint = SecondaryCyan, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Copy ID", fontSize = 11.sp, color = SecondaryCyan, fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // QR Color Theme Selector
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Palette, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("QR Theme:", fontSize = 11.sp, color = Color.Gray)
                    }

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        QrCodeGenerator.QrTheme.values().take(4).forEach { theme ->
                            val isThemeSelected = selectedQrTheme == theme
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = if (isThemeSelected) PrimaryIndigo else Color(0xFF131D33),
                                border = BorderStroke(1.dp, if (isThemeSelected) SecondaryCyan else Color(0xFF1F293D)),
                                modifier = Modifier
                                    .clickable { selectedQrTheme = theme }
                                    .testTag("qr_theme_chip_${theme.name.lowercase()}")
                            ) {
                                Text(
                                    text = theme.label.split(" ").first(),
                                    fontSize = 9.sp,
                                    color = if (isThemeSelected) Color.White else Color.LightGray,
                                    fontWeight = if (isThemeSelected) FontWeight.Bold else FontWeight.Normal,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Section 3: Verification & Activation
            Text(
                text = "3. Confirm & Activate VIP Status",
                fontWeight = FontWeight.Bold,
                color = Color.White,
                fontSize = 14.sp,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(8.dp))

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("verification_card"),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A)),
                border = BorderStroke(1.dp, Color(0xFF1E293B))
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "Enter 12-Digit UPI Ref / UTR Number",
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        fontSize = 12.5.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Found in your UPI receipt (GPay, PhonePe, Paytm, or SMS notification)",
                        fontSize = 10.5.sp,
                        color = Color.Gray
                    )

                    Spacer(modifier = Modifier.height(8.dp))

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
                            isVerifying = true
                            authViewModel.upgradeToUnlimited(
                                planName = if (isCustomMode) "Custom Top-Up (₹$effectivePrice)" else selectedOption.title,
                                transactionRef = refToSubmit,
                                onResult = { success, msg ->
                                    isVerifying = false
                                    if (success) {
                                        showSuccessBanner = true
                                        Toast.makeText(context, "VIP Activated! Enjoy unlimited intelligence.", Toast.LENGTH_LONG).show()
                                    } else {
                                        Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
                                    }
                                }
                            )
                        },
                        enabled = !isVerifying,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("verify_activate_button"),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = FuturisticGoldPrimary,
                            contentColor = Color.Black
                        )
                    ) {
                        if (isVerifying) {
                            CircularProgressIndicator(color = Color.Black, modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Verifying via NPCI Network...", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        } else {
                            Icon(Icons.Default.Verified, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Verify & Activate VIP Now", fontWeight = FontWeight.ExtraBold, fontSize = 13.5.sp)
                        }
                    }
                }
            }

            // Success Confirmation Banner
            AnimatedVisibility(
                visible = showSuccessBanner || (currentUser?.isUnlimited == true),
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 14.dp)
                        .testTag("vip_success_banner"),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF064E3B)),
                    border = BorderStroke(1.dp, Color(0xFF10B981))
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF10B981)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Check, contentDescription = null, tint = Color.Black)
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "VIP Status Active",
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White,
                                fontSize = 14.sp
                            )
                            Text(
                                text = "Unlimited Nexora Smart AI, Reasoning CoT, and Sandboxes Unlocked.",
                                fontSize = 11.sp,
                                color = Color(0xFFA7F3D0)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Security Guarantees & Features Checklist
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                SecurityPillarItem(icon = Icons.Default.Lock, title = "256-Bit SSL", subtitle = "NPCI Encryption")
                SecurityPillarItem(icon = Icons.Default.AutoAwesome, title = "Instant Active", subtitle = "Automated Verify")
                SecurityPillarItem(icon = Icons.Default.Shield, title = "0% Surcharge", subtitle = "Direct Bank Pay")
            }

            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

@Composable
private fun SecurityPillarItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(CircleShape)
                .background(Color(0xFF1E293B)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = SecondaryCyan, modifier = Modifier.size(16.dp))
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(text = title, fontSize = 10.5.sp, fontWeight = FontWeight.Bold, color = Color.White)
        Text(text = subtitle, fontSize = 9.sp, color = Color.Gray)
    }
}
