package com.example.ui.screens.qr

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.FuturisticGoldPrimary
import com.example.util.DeviceMediaFileManager
import com.example.util.QrCodeGenerator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun QrCodeStudioScreen(
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var qrInputContent by remember { mutableStateOf("https://ai.studio") }
    var qrLabel by remember { mutableStateOf("AI Studio Link") }
    var selectedTheme by remember { mutableStateOf(QrCodeGenerator.QrTheme.FUTURISTIC_GOLD) }
    var centerBadgeText by remember { mutableStateOf("AI") }

    var selectedPhotoBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var selectedPhotoUri by remember { mutableStateOf<Uri?>(null) }

    var generatedQrBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var isSaving by remember { mutableStateOf(false) }
    var savedFilePath by remember { mutableStateOf<String?>(null) }
    var lastSavedUri by remember { mutableStateOf<Uri?>(null) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            try {
                selectedPhotoUri = uri
                val inputStream = context.contentResolver.openInputStream(uri)
                val bitmap = BitmapFactory.decodeStream(inputStream)
                selectedPhotoBitmap = bitmap
                qrInputContent = uri.toString()
                qrLabel = "Photo QR Code"
                centerBadgeText = "PHOTO"
                savedFilePath = null
            } catch (e: Exception) {
                Toast.makeText(context, "Failed to load photo", Toast.LENGTH_SHORT).show()
            }
        }
    }

    // Generate QR Code bitmap asynchronously
    LaunchedEffect(qrInputContent, selectedTheme, centerBadgeText) {
        if (qrInputContent.isNotBlank()) {
            withContext(Dispatchers.Default) {
                generatedQrBitmap = QrCodeGenerator.generateQrBitmap(
                    content = qrInputContent,
                    dimension = 900,
                    theme = selectedTheme,
                    centerBadgeText = centerBadgeText.ifBlank { null }
                )
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(FuturisticGoldPrimary.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.QrCode2, contentDescription = null, tint = FuturisticGoldPrimary)
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text("Universal QR Code Studio", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                            Text("Encode Any Photo • Link • Text • Crypto", style = MaterialTheme.typography.bodySmall, color = FuturisticGoldPrimary)
                        }
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("qr_studio_back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                // Photo Picker Card for "Which ever photo it should make QR code"
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { photoPickerLauncher.launch("image/*") },
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)),
                    border = androidx.compose.foundation.BorderStroke(1.dp, FuturisticGoldPrimary.copy(alpha = 0.3f))
                ) {
                    if (selectedPhotoBitmap != null) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Image(
                                bitmap = selectedPhotoBitmap!!.asImageBitmap(),
                                contentDescription = "Selected Photo",
                                modifier = Modifier
                                    .size(72.dp)
                                    .clip(RoundedCornerShape(10.dp)),
                                contentScale = ContentScale.Crop
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Selected Photo Encoded", fontWeight = FontWeight.Bold)
                                Text("QR Code generated for this photo", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.outline)
                            }
                            IconButton(
                                onClick = {
                                    selectedPhotoBitmap = null
                                    selectedPhotoUri = null
                                    qrInputContent = "https://ai.studio"
                                    centerBadgeText = "AI"
                                    savedFilePath = null
                                }
                            ) {
                                Icon(Icons.Default.Close, contentDescription = "Clear")
                            }
                        }
                    } else {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(CircleShape)
                                    .background(FuturisticGoldPrimary.copy(alpha = 0.15f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.AddPhotoAlternate, contentDescription = null, tint = FuturisticGoldPrimary)
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Select Any Photo from Device", fontWeight = FontWeight.Bold)
                                Text("Instantly turns photo file / link into a scannable QR code", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.outline)
                            }
                        }
                    }
                }
            }

            item {
                // Content input field
                OutlinedTextField(
                    value = qrInputContent,
                    onValueChange = {
                        qrInputContent = it
                        savedFilePath = null
                    },
                    label = { Text("Content / URL / Photo URI / Crypto Address") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("qr_studio_content_input"),
                    shape = RoundedCornerShape(14.dp),
                    minLines = 2,
                    trailingIcon = {
                        IconButton(
                            onClick = {
                                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                clipboard.setPrimaryClip(ClipData.newPlainText("QR Content", qrInputContent))
                                Toast.makeText(context, "Copied content to clipboard", Toast.LENGTH_SHORT).show()
                            }
                        ) {
                            Icon(Icons.Default.ContentCopy, contentDescription = "Copy")
                        }
                    }
                )
            }

            item {
                // Quick presets
                Text("Quick Presets", fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodySmall)
                Spacer(modifier = Modifier.height(4.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    listOf(
                        "Bitcoin Wallet" to "bitcoin:bc1qxy2kgdygjrsqtzq2n0yrf2493p83kkfjhx0wlh",
                        "Ethereum" to "ethereum:0x71C8407B6e804f32A51239B2199bEBE010F209a8",
                        "Engineering Formula" to "Ohm's Law: V = I * R, P = V * I",
                        "Nexora Smart AI" to "Nexora Smart AI"
                    ).forEach { (presetTitle, presetContent) ->
                        FilterChip(
                            selected = qrInputContent == presetContent,
                            onClick = {
                                qrInputContent = presetContent
                                qrLabel = presetTitle
                                centerBadgeText = when {
                                    presetTitle.contains("Bitcoin") -> "BTC"
                                    presetTitle.contains("Ethereum") -> "ETH"
                                    presetTitle.contains("Engineering") -> "ENG"
                                    else -> "AI"
                                }
                                savedFilePath = null
                            },
                            label = { Text(presetTitle, fontSize = 12.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = FuturisticGoldPrimary.copy(alpha = 0.25f)
                            )
                        )
                    }
                }
            }

            item {
                // Theme Style Chips
                Text("QR Theme & Colorway", fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodySmall)
                Spacer(modifier = Modifier.height(4.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    QrCodeGenerator.QrTheme.entries.forEach { theme ->
                        FilterChip(
                            selected = selectedTheme == theme,
                            onClick = {
                                selectedTheme = theme
                                savedFilePath = null
                            },
                            label = { Text(theme.label, fontSize = 12.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Color(theme.fgColor).copy(alpha = 0.25f)
                            )
                        )
                    }
                }
            }

            // QR Code Rendering Display Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)),
                    border = androidx.compose.foundation.BorderStroke(1.5.dp, FuturisticGoldPrimary.copy(alpha = 0.4f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(qrLabel, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = FuturisticGoldPrimary)
                        Spacer(modifier = Modifier.height(14.dp))

                        Box(
                            modifier = Modifier
                                .fillMaxWidth(0.85f)
                                .aspectRatio(1f)
                                .clip(RoundedCornerShape(18.dp))
                                .background(Color(selectedTheme.bgColor))
                                .border(2.dp, Color(selectedTheme.fgColor).copy(alpha = 0.4f), RoundedCornerShape(18.dp))
                                .padding(12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            if (generatedQrBitmap != null) {
                                Image(
                                    bitmap = generatedQrBitmap!!.asImageBitmap(),
                                    contentDescription = "QR Code",
                                    modifier = Modifier.fillMaxSize()
                                )
                            } else {
                                CircularProgressIndicator(color = FuturisticGoldPrimary)
                            }
                        }

                        if (savedFilePath != null) {
                            Spacer(modifier = Modifier.height(14.dp))
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Default.Check, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Saved to device: $savedFilePath", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.primary)
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = {
                                    if (generatedQrBitmap != null) {
                                        isSaving = true
                                        scope.launch {
                                            val result = DeviceMediaFileManager.saveImageToDeviceStorage(
                                                context = context,
                                                bitmap = generatedQrBitmap!!,
                                                title = "QR_${qrLabel.take(15)}",
                                                format = Bitmap.CompressFormat.PNG
                                            )
                                            isSaving = false
                                            result.onSuccess { (uri, path) ->
                                                lastSavedUri = uri
                                                savedFilePath = path
                                                Toast.makeText(context, "Saved to $path", Toast.LENGTH_LONG).show()
                                            }.onFailure { err ->
                                                Toast.makeText(context, "Save failed: ${err.message}", Toast.LENGTH_SHORT).show()
                                            }
                                        }
                                    }
                                },
                                enabled = !isSaving && generatedQrBitmap != null,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("save_qr_studio_button"),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = FuturisticGoldPrimary)
                            ) {
                                if (isSaving) {
                                    CircularProgressIndicator(modifier = Modifier.size(18.dp), color = Color.Black, strokeWidth = 2.dp)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Saving...", color = Color.Black)
                                } else {
                                    Icon(Icons.Default.Download, contentDescription = null, tint = Color.Black)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Save to Device", fontWeight = FontWeight.Bold, color = Color.Black)
                                }
                            }

                            OutlinedButton(
                                onClick = {
                                    scope.launch {
                                        if (lastSavedUri != null) {
                                            DeviceMediaFileManager.shareMediaUri(context, lastSavedUri!!, "image/png", qrLabel)
                                        } else if (generatedQrBitmap != null) {
                                            val result = DeviceMediaFileManager.saveImageToDeviceStorage(
                                                context = context,
                                                bitmap = generatedQrBitmap!!,
                                                title = "QR_Share",
                                                format = Bitmap.CompressFormat.PNG
                                            )
                                            result.onSuccess { (uri, _) ->
                                                lastSavedUri = uri
                                                DeviceMediaFileManager.shareMediaUri(context, uri, "image/png", qrLabel)
                                            }
                                        }
                                    }
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp),
                                shape = RoundedCornerShape(12.dp),
                                border = androidx.compose.foundation.BorderStroke(1.dp, FuturisticGoldPrimary)
                            ) {
                                Icon(Icons.Default.Share, contentDescription = null, tint = FuturisticGoldPrimary)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Share QR", fontWeight = FontWeight.Bold, color = FuturisticGoldPrimary)
                            }
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}
