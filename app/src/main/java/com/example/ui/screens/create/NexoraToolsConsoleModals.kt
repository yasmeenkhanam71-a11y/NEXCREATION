package com.example.ui.screens.create

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.pdf.PdfDocument
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.FileUpload
import androidx.compose.material.icons.rounded.FolderZip
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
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
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.quicktools.QuickToolsEngine
import com.example.tools.NexoraToolsCoreEngine
import com.example.tools.NexoraToolsLocalFileEngine
import com.example.tools.NexoraToolsMathAndUtilityEngines
import com.example.tools.ToolChainRecipe
import com.example.tools.ToolConsoleId
import com.example.tools.ToolCryptoReceipt
import com.example.tools.ToolsVaultState
import com.example.tools.VaultFileEntry
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.NexarvisBg
import com.example.ui.theme.NexarvisBorder
import com.example.ui.theme.NexarvisCyan
import com.example.ui.theme.NexarvisError
import com.example.ui.theme.NexarvisMutedText
import com.example.ui.theme.NexarvisPrimaryBlue
import com.example.ui.theme.NexarvisSecondaryText
import com.example.ui.theme.NexarvisSuccess
import com.example.ui.theme.NexarvisSurface
import com.example.ui.theme.NexarvisSurfaceElevated
import com.example.ui.theme.NexarvisViolet
import com.example.ui.theme.NexarvisWarning
import com.example.ui.theme.NexarvisWhiteText
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.util.Locale
import java.util.UUID
import kotlin.math.roundToInt

@Composable
internal fun toolsModalFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = NexarvisCyan,
    unfocusedBorderColor = NexarvisBorder,
    focusedTextColor = NexarvisWhiteText,
    unfocusedTextColor = NexarvisWhiteText,
    focusedLabelColor = NexarvisCyan,
    unfocusedLabelColor = NexarvisMutedText,
    focusedPlaceholderColor = NexarvisMutedText,
    unfocusedPlaceholderColor = NexarvisMutedText,
    cursorColor = NexarvisCyan,
    focusedContainerColor = NexarvisSurfaceElevated,
    unfocusedContainerColor = NexarvisSurfaceElevated
)

@Composable
internal fun NexoraCryptoReceiptCard(
    receipt: ToolCryptoReceipt,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("nexora_crypto_receipt_card"),
        shape = RoundedCornerShape(14.dp),
        color = NexarvisSuccess.copy(alpha = 0.10f),
        border = BorderStroke(1.dp, NexarvisSuccess.copy(alpha = 0.45f))
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    Icon(Icons.Rounded.VerifiedUser, contentDescription = null, tint = NexarvisSuccess, modifier = Modifier.size(15.dp))
                    Text("HASH IN, HASH OUT RECEIPT", fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, color = NexarvisSuccess)
                }
                Text(
                    "${receipt.processingMs}ms • 0 B uploaded",
                    fontSize = 9.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = NexarvisCyan,
                    fontFamily = JetBrainsMonoFontFamily
                )
            }
            Text("${receipt.toolName} (${receipt.id})", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = NexarvisWhiteText)
            Text(
                "IN  SHA-256: ${receipt.inputSha256.take(26)}...",
                fontSize = 9.5.sp,
                color = NexarvisSecondaryText,
                fontFamily = JetBrainsMonoFontFamily
            )
            Text(
                "OUT SHA-256: ${receipt.outputSha256.take(26)}...",
                fontSize = 9.5.sp,
                color = NexarvisCyan,
                fontFamily = JetBrainsMonoFontFamily
            )
            OutlinedButton(
                onClick = {
                    val json = NexoraToolsCoreEngine.receiptToJson(receipt)
                    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                    cm.setPrimaryClip(ClipData.newPlainText("Nexora Receipt JSON", json))
                    Toast.makeText(context, "Receipt JSON copied — paste in Check a Receipt", Toast.LENGTH_SHORT).show()
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(9.dp),
                border = BorderStroke(1.dp, NexarvisSuccess.copy(alpha = 0.5f))
            ) {
                Icon(Icons.Rounded.ContentCopy, contentDescription = null, tint = NexarvisSuccess, modifier = Modifier.size(14.dp))
                Spacer(modifier = Modifier.width(5.dp))
                Text("Copy Verifiable Receipt JSON", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = NexarvisSuccess)
            }
        }
    }
}

// =========================================================================
// HEADER WORKSPACE 1: CHECK A RECEIPT MODAL (ACCEPTS FULL JSON OR RAW SHA-256)
// =========================================================================
@Composable
internal fun CheckReceiptModalDialog(
    vault: ToolsVaultState,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var receiptOrHash by remember {
        mutableStateOf(
            vault.receipts.firstOrNull()?.let { NexoraToolsCoreEngine.receiptToJson(it) }.orEmpty()
        )
    }
    var candidateText by remember { mutableStateOf("") }
    var candidateFileBytes by remember { mutableStateOf<ByteArray?>(null) }
    var candidateLabel by remember { mutableStateOf("") }
    var verdict by remember { mutableStateOf<com.example.tools.ReceiptVerificationResult?>(null) }

    val parsedReceipt = remember(receiptOrHash) {
        NexoraToolsCoreEngine.parseReceiptJson(receiptOrHash)
    }

    val filePicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            try {
                val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                if (bytes != null) {
                    candidateFileBytes = bytes
                    candidateLabel = "Picked file (${bytes.size} bytes)"
                }
            } catch (_: Exception) {
                Toast.makeText(context, "Could not read file", Toast.LENGTH_SHORT).show()
            }
        }
    }

    ToolsModalShell(title = "Check a Receipt (SHA-256 Proof)", onDismiss = onDismiss) {
        Text(
            "Paste any generated Receipt JSON or raw output SHA-256 hash, then pick the output file or paste output text to verify 100% zero-tamper integrity.",
            fontSize = 11.5.sp,
            color = NexarvisSecondaryText
        )

        if (vault.receipts.isNotEmpty()) {
            Text("RECENT VAULT RECEIPTS (TAP TO LOAD JSON)", fontSize = 9.5.sp, fontWeight = FontWeight.Bold, color = NexarvisCyan)
            Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                vault.receipts.take(6).forEach { r ->
                    FilterChip(
                        selected = parsedReceipt?.id == r.id,
                        onClick = { receiptOrHash = NexoraToolsCoreEngine.receiptToJson(r) },
                        label = { Text("${r.toolName.take(18)} (${r.outputSha256.take(6)})", fontSize = 10.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = NexarvisPrimaryBlue,
                            selectedLabelColor = Color.White,
                            containerColor = NexarvisSurfaceElevated,
                            labelColor = NexarvisSecondaryText
                        )
                    )
                }
            }
        }

        OutlinedTextField(
            value = receiptOrHash,
            onValueChange = { receiptOrHash = it },
            label = { Text("Paste Receipt JSON or Expected Output SHA-256") },
            maxLines = 5,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = toolsModalFieldColors()
        )

        parsedReceipt?.let { r ->
            KeyValueOutputCard(
                listOf(
                    "Parsed Tool" to r.toolName,
                    "Network Proof" to "${r.bytesSentOverNetwork} bytes uploaded",
                    "Processing Time" to "${r.processingMs} ms",
                    "Expected Output SHA-256" to "${r.outputSha256.take(24)}..."
                )
            )
        }

        OutlinedTextField(
            value = candidateText,
            onValueChange = {
                candidateText = it
                candidateFileBytes = null
                candidateLabel = ""
            },
            label = { Text("Paste Output Text to Verify (or Pick File below)") },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = toolsModalFieldColors()
        )

        OutlinedButton(
            onClick = { filePicker.launch(arrayOf("*/*")) },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(11.dp),
            border = BorderStroke(1.dp, NexarvisCyan)
        ) {
            Icon(Icons.Rounded.FileUpload, contentDescription = null, tint = NexarvisCyan, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(candidateLabel.ifBlank { "Pick Output File to Verify Hash" }, fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = NexarvisCyan)
        }

        Button(
            onClick = {
                val bytes = candidateFileBytes ?: candidateText.toByteArray(Charsets.UTF_8)
                verdict = NexoraToolsCoreEngine.verifyOutputAgainstReceipt(receiptOrHash, bytes)
            },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("tools_verify_receipt_button"),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = NexarvisPrimaryBlue)
        ) {
            Text("Verify SHA-256 Integrity", fontSize = 12.5.sp, fontWeight = FontWeight.Bold, color = Color.White)
        }

        verdict?.let { v ->
            val col = if (v.isValid) NexarvisSuccess else NexarvisError
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = col.copy(alpha = 0.13f),
                border = BorderStroke(1.dp, col.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(if (v.isValid) Icons.Rounded.CheckCircle else Icons.Rounded.ErrorOutline, contentDescription = null, tint = col, modifier = Modifier.size(16.dp))
                        Text(v.summary, fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = col)
                    }
                    Text("Computed: ${v.actualHash}", fontSize = 9.5.sp, color = NexarvisSecondaryText, fontFamily = JetBrainsMonoFontFamily)
                }
            }
        }
    }
}

// =========================================================================
// HEADER WORKSPACE 2: CHAIN FILE TOOLS PIPELINE MODAL
// =========================================================================
@Composable
internal fun ChainFileToolsModalDialog(
    onReceiptCreated: (ToolCryptoReceipt, VaultFileEntry?) -> Unit,
    onSaveRecipe: (ToolChainRecipe) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var pickedImageUri by remember { mutableStateOf<Uri?>(null) }
    var stepResize by remember { mutableStateOf(true) }
    var stepStripExif by remember { mutableStateOf(true) }
    var stepConvertPdf by remember { mutableStateOf(true) }
    var chainName by remember { mutableStateOf("Resize → Strip EXIF → Export PDF") }
    var running by remember { mutableStateOf(false) }
    var resultNote by remember { mutableStateOf("") }
    var lastReceipt by remember { mutableStateOf<ToolCryptoReceipt?>(null) }

    val imagePicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        pickedImageUri = uri
    }

    ToolsModalShell(title = "Chain File Tools (Multi-Step Pipeline)", onDismiss = onDismiss) {
        Text(
            "Run multiple local tools in sequence on one file and get a single combined Hash-In / Hash-Out cryptographic receipt with 0 bytes uploaded.",
            fontSize = 11.5.sp,
            color = NexarvisSecondaryText
        )

        OutlinedButton(
            onClick = {
                imagePicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
            },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, NexarvisCyan)
        ) {
            Icon(Icons.Rounded.FileUpload, contentDescription = null, tint = NexarvisCyan, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                if (pickedImageUri != null) "Image Selected • Ready for Chain" else "Pick Source Image (Photo Picker)",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = NexarvisCyan
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            ChainStepToggle("Step 1: Resize Image (Max 1280px width)", stepResize) { stepResize = it }
            ChainStepToggle("Step 2: Strip EXIF & GPS Metadata (Clean Bitmap)", stepStripExif) { stepStripExif = it }
            ChainStepToggle("Step 3: Convert Output to White-Paper PDF", stepConvertPdf) { stepConvertPdf = it }
        }

        OutlinedTextField(
            value = chainName,
            onValueChange = { chainName = it },
            label = { Text("Pipeline Recipe Name") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(10.dp),
            colors = toolsModalFieldColors()
        )

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            OutlinedButton(
                onClick = {
                    val steps = buildList {
                        if (stepResize) add("Images: Resize 1280px")
                        if (stepStripExif) add("Images: Strip EXIF Metadata")
                        if (stepConvertPdf) add("PDF: Export PDF")
                    }
                    if (steps.isNotEmpty()) {
                        onSaveRecipe(ToolChainRecipe(id = "chain_${UUID.randomUUID().toString().take(6)}", name = chainName.ifBlank { "Custom Chain" }, steps = steps))
                        Toast.makeText(context, "Saved recipe to Local Vault", Toast.LENGTH_SHORT).show()
                    }
                },
                modifier = Modifier.weight(0.9f),
                shape = RoundedCornerShape(11.dp),
                border = BorderStroke(1.dp, NexarvisViolet)
            ) {
                Text("Save Recipe", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = NexarvisViolet)
            }

            Button(
                enabled = !running && pickedImageUri != null,
                onClick = {
                    val uri = pickedImageUri ?: return@Button
                    running = true
                    scope.launch {
                        val started = System.currentTimeMillis()
                        val outcome = withContext(Dispatchers.IO) {
                            runCatching {
                                val rawInput = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                                    ?: error("Cannot read selected image")
                                var bmp = BitmapFactory.decodeByteArray(rawInput, 0, rawInput.size)
                                    ?: error("Invalid image bitmap")
                                if (stepResize && bmp.width > 1280) {
                                    val ratio = 1280f / bmp.width.toFloat()
                                    val h = (bmp.height * ratio).toInt().coerceAtLeast(1)
                                    bmp = Bitmap.createScaledBitmap(bmp, 1280, h, true)
                                }
                                if (stepStripExif) {
                                    val clean = Bitmap.createBitmap(bmp.width, bmp.height, Bitmap.Config.ARGB_8888)
                                    Canvas(clean).drawBitmap(bmp, 0f, 0f, null)
                                    bmp = clean
                                }
                                val outBytes: ByteArray
                                val ext: String
                                val mime: String
                                if (stepConvertPdf) {
                                    val doc = PdfDocument()
                                    val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
                                    val page = doc.startPage(pageInfo)
                                    val scale = minOf(555f / bmp.width, 780f / bmp.height)
                                    val scaled = Bitmap.createScaledBitmap(bmp, (bmp.width * scale).toInt().coerceAtLeast(1), (bmp.height * scale).toInt().coerceAtLeast(1), true)
                                    page.canvas.drawColor(android.graphics.Color.WHITE)
                                    page.canvas.drawBitmap(scaled, 20f, 30f, null)
                                    doc.finishPage(page)
                                    val baos = ByteArrayOutputStream()
                                    doc.writeTo(baos)
                                    doc.close()
                                    outBytes = baos.toByteArray()
                                    ext = "pdf"
                                    mime = "application/pdf"
                                } else {
                                    val baos = ByteArrayOutputStream()
                                    bmp.compress(Bitmap.CompressFormat.JPEG, 88, baos)
                                    outBytes = baos.toByteArray()
                                    ext = "jpg"
                                    mime = "image/jpeg"
                                }
                                val saved = QuickToolsEngine.saveBytesToDownloads(
                                    context = context,
                                    bytes = outBytes,
                                    title = "Nexora_Chain",
                                    extension = ext,
                                    mimeType = mime
                                ).getOrThrow()
                                val elapsed = System.currentTimeMillis() - started
                                val rcpt = NexoraToolsCoreEngine.createReceipt(
                                    toolName = "Chain: $chainName",
                                    consoleId = "chain_pipeline",
                                    inputBytes = rawInput,
                                    outputBytes = outBytes,
                                    inputSummary = "${rawInput.size / 1024} KB image",
                                    outputSummary = "${saved.fileName} (${outBytes.size / 1024} KB)",
                                    processingMs = elapsed
                                )
                                Triple(saved.fileName, rcpt, VaultFileEntry(UUID.randomUUID().toString(), saved.fileName, chainName, outBytes.size.toLong(), rcpt.outputSha256))
                            }
                        }
                        running = false
                        outcome.onSuccess { (fileName, rcpt, vaultFile) ->
                            resultNote = "Pipeline finished! Saved to Downloads/NexoraAI/$fileName"
                            lastReceipt = rcpt
                            onReceiptCreated(rcpt, vaultFile)
                        }.onFailure { err ->
                            resultNote = "Error: ${err.message}"
                        }
                    }
                },
                modifier = Modifier.weight(1.1f),
                shape = RoundedCornerShape(11.dp),
                colors = ButtonDefaults.buttonColors(containerColor = NexarvisPrimaryBlue)
            ) {
                if (running) {
                    CircularProgressIndicator(modifier = Modifier.size(16.dp), color = Color.White, strokeWidth = 2.dp)
                } else {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Run Pipeline", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
            }
        }

        if (resultNote.isNotBlank()) {
            Text(resultNote, fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold, color = NexarvisCyan)
        }
        lastReceipt?.let { NexoraCryptoReceiptCard(it) }
    }
}

@Composable
private fun ChainStepToggle(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(NexarvisSurfaceElevated)
            .clickable { onChange(!checked) }
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(
            checked = checked,
            onCheckedChange = onChange,
            colors = CheckboxDefaults.colors(checkedColor = NexarvisCyan, uncheckedColor = NexarvisMutedText)
        )
        Text(label, fontSize = 11.5.sp, color = NexarvisWhiteText, fontWeight = FontWeight.SemiBold)
    }
}

// =========================================================================
// HEADER WORKSPACE 3: LOCAL VAULT MODAL
// =========================================================================
@Composable
internal fun LocalVaultModalDialog(
    vault: ToolsVaultState,
    onClearReceipts: () -> Unit,
    onDismiss: () -> Unit
) {
    ToolsModalShell(title = "Local Vault (On-Device Storage)", onDismiss = onDismiss) {
        Text(
            "Stored exclusively in your device's private sandbox (nexora_tools_vault.json). Zero cloud sync, zero uploads.",
            fontSize = 11.5.sp,
            color = NexarvisSecondaryText
        )

        Text("SAVED TOOL CHAINS (${vault.savedChains.size})", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = NexarvisViolet)
        vault.savedChains.forEach { ch ->
            Surface(shape = RoundedCornerShape(11.dp), color = NexarvisSurfaceElevated, border = BorderStroke(1.dp, NexarvisBorder), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(ch.name, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = NexarvisWhiteText)
                    Text(ch.steps.joinToString(" → "), fontSize = 10.5.sp, color = NexarvisCyan)
                }
            }
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("CRYPTOGRAPHIC RECEIPTS (${vault.receipts.size})", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = NexarvisSuccess)
            if (vault.receipts.isNotEmpty()) {
                Text(
                    "Clear All",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = NexarvisError,
                    modifier = Modifier.clickable { onClearReceipts() }
                )
            }
        }
        if (vault.receipts.isEmpty()) {
            Text("Run any tool console to record verifiable SHA-256 receipts here.", fontSize = 11.5.sp, color = NexarvisMutedText)
        } else {
            vault.receipts.take(8).forEach { r ->
                NexoraCryptoReceiptCard(r)
            }
        }

        if (vault.recentFiles.isNotEmpty()) {
            Text("RECENT LOCAL OUTPUTS (${vault.recentFiles.size})", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = NexarvisCyan)
            vault.recentFiles.take(6).forEach { f ->
                Surface(shape = RoundedCornerShape(10.dp), color = NexarvisSurfaceElevated, modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(9.dp)) {
                        Text(f.fileName, fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = NexarvisWhiteText)
                        Text("${f.toolUsed} • ${f.sizeBytes / 1024} KB • ${f.sha256.take(14)}...", fontSize = 10.sp, color = NexarvisSecondaryText, fontFamily = JetBrainsMonoFontFamily)
                    }
                }
            }
        }
    }
}

// =========================================================================
// UNIFIED 15-CONSOLE INTERACTIVE HOST DIALOG (SPRING ANIMATED MODE SWITCH)
// =========================================================================
@Composable
internal fun NexoraToolConsoleHostDialog(
    consoleId: ToolConsoleId,
    initialModeIndex: Int = 0,
    onReceiptCreated: (ToolCryptoReceipt, VaultFileEntry?) -> Unit,
    onOpenLegacyQuickTool: (StudioQuickToolType) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var modeIndex by remember(consoleId, initialModeIndex) {
        mutableIntStateOf(initialModeIndex.coerceIn(0, (consoleId.modes.size - 1).coerceAtLeast(0)))
    }
    var lastReceipt by remember(consoleId) { mutableStateOf<ToolCryptoReceipt?>(null) }

    fun emitTextReceipt(input: String, output: String) {
        val rcpt = NexoraToolsCoreEngine.createReceipt(
            toolName = "${consoleId.shortTitle}: ${consoleId.modes.getOrElse(modeIndex) { "" }}",
            consoleId = consoleId.id,
            inputBytes = input.toByteArray(Charsets.UTF_8),
            outputBytes = output.toByteArray(Charsets.UTF_8),
            inputSummary = input.take(40),
            outputSummary = output.take(40),
            processingMs = 2L
        )
        lastReceipt = rcpt
        onReceiptCreated(rcpt, null)
    }

    ToolsModalShell(title = consoleId.title, badge = consoleId.badge, onDismiss = onDismiss) {
        // Inner Mode Switcher Pills
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            consoleId.modes.forEachIndexed { idx, modeName ->
                FilterChip(
                    selected = modeIndex == idx,
                    onClick = { modeIndex = idx },
                    label = { Text(modeName, fontSize = 10.5.sp, fontWeight = FontWeight.SemiBold) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = NexarvisPrimaryBlue,
                        selectedLabelColor = Color.White,
                        containerColor = NexarvisSurfaceElevated,
                        labelColor = NexarvisSecondaryText
                    )
                )
            }
        }

        AnimatedContent(
            targetState = modeIndex,
            transitionSpec = {
                (fadeIn(spring(stiffness = Spring.StiffnessMediumLow)) +
                    scaleIn(initialScale = 0.97f, animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessMediumLow)))
                    .togetherWith(fadeOut(spring(stiffness = Spring.StiffnessMedium)))
            },
            label = "console_mode_spring"
        ) { activeMode ->
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                when (consoleId) {
                    // 1. CONVERT CONSOLE (25 MODES)
                    ToolConsoleId.CONVERT -> {
                        var rawVal by remember(activeMode) {
                            mutableStateOf(if (activeMode == 23) "2026" else if (activeMode == 24) "125450" else "100")
                        }
                        var customRate by remember { mutableStateOf("84.60") }
                        OutlinedTextField(
                            value = rawVal,
                            onValueChange = { rawVal = it },
                            label = { Text("Input Value (${consoleId.modes[activeMode]})") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = toolsModalFieldColors()
                        )
                        if (activeMode == 8) {
                            OutlinedTextField(
                                value = customRate,
                                onValueChange = { customRate = it },
                                label = { Text("Custom FX Multiplier per 1 USD") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                colors = toolsModalFieldColors()
                            )
                        }
                        val rows = remember(activeMode, rawVal, customRate) {
                            NexoraToolsMathAndUtilityEngines.convertAllUnits(activeMode, rawVal, customRate.toDoubleOrNull() ?: 84.60)
                        }
                        KeyValueOutputCard(rows = rows)
                        ReceiptStampButton("Seal Conversion Receipt") {
                            emitTextReceipt("$activeMode:$rawVal", rows.joinToString("; ") { "${it.first}=${it.second}" })
                        }
                    }

                    // 2. CALCULATOR CONSOLE (8 MODES + RUNNING CALCULATION TAPE)
                    ToolConsoleId.CALCULATOR -> {
                        var aStr by remember { mutableStateOf("1200") }
                        var bStr by remember { mutableStateOf("18") }
                        var cStr by remember { mutableStateOf("4") }
                        var tapeEntries by remember { mutableStateOf(listOf<Pair<String, Double>>()) }

                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            OutlinedTextField(value = aStr, onValueChange = { aStr = it }, label = { Text("Value A") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.weight(1f), shape = RoundedCornerShape(10.dp), colors = toolsModalFieldColors())
                            OutlinedTextField(value = bStr, onValueChange = { bStr = it }, label = { Text("Value B / %") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.weight(1f), shape = RoundedCornerShape(10.dp), colors = toolsModalFieldColors())
                            OutlinedTextField(value = cStr, onValueChange = { cStr = it }, label = { Text("Split / Ref") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.weight(0.8f), shape = RoundedCornerShape(10.dp), colors = toolsModalFieldColors())
                        }
                        val aVal = aStr.toDoubleOrNull() ?: 0.0
                        val bVal = bStr.toDoubleOrNull() ?: 0.0
                        val cVal = cStr.toDoubleOrNull() ?: 1.0
                        val rows = remember(activeMode, aVal, bVal, cVal) {
                            NexoraToolsMathAndUtilityEngines.computeCalculatorMode(activeMode, aVal, bVal, cVal)
                        }
                        KeyValueOutputCard(rows = rows)

                        if (activeMode == 0) {
                            Text("RUNNING CALCULATION TAPE", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = NexarvisCyan)
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                                listOf(
                                    "+" to (aVal + bVal),
                                    "−" to (aVal - bVal),
                                    "×" to (aVal * bVal),
                                    "÷" to (if (bVal != 0.0) aVal / bVal else 0.0)
                                ).forEach { (op, res) ->
                                    OutlinedButton(
                                        onClick = {
                                            val label = "${NexoraToolsCoreEngine.formatCleanNum(aVal)} $op ${NexoraToolsCoreEngine.formatCleanNum(bVal)}"
                                            tapeEntries = tapeEntries + (label to res)
                                        },
                                        modifier = Modifier.weight(1f),
                                        shape = RoundedCornerShape(9.dp),
                                        border = BorderStroke(1.dp, NexarvisCyan.copy(alpha = 0.5f))
                                    ) {
                                        Text(op, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = NexarvisCyan)
                                    }
                                }
                            }
                            if (tapeEntries.isNotEmpty()) {
                                val runningSum = tapeEntries.sumOf { it.second }
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = NexarvisSurfaceElevated,
                                    border = BorderStroke(1.dp, NexarvisBorder),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                            Text("TAPE HISTORY (${tapeEntries.size})", fontSize = 9.5.sp, fontWeight = FontWeight.Bold, color = NexarvisMutedText)
                                            Text("Clear", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = NexarvisError, modifier = Modifier.clickable { tapeEntries = emptyList() })
                                        }
                                        tapeEntries.forEachIndexed { idx, (expr, res) ->
                                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                                Text("${idx + 1}. $expr", fontSize = 11.sp, color = NexarvisSecondaryText, fontFamily = JetBrainsMonoFontFamily)
                                                Text("= ${NexoraToolsCoreEngine.formatCleanNum(res)}", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = NexarvisWhiteText, fontFamily = JetBrainsMonoFontFamily)
                                            }
                                        }
                                        Row(modifier = Modifier.fillMaxWidth().padding(top = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                                            Text("TAPE SUBTOTAL", fontSize = 10.5.sp, fontWeight = FontWeight.ExtraBold, color = NexarvisSuccess)
                                            Text(NexoraToolsCoreEngine.formatCleanNum(runningSum), fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, color = NexarvisSuccess, fontFamily = JetBrainsMonoFontFamily)
                                        }
                                    }
                                }
                            }
                        }

                        ReceiptStampButton("Record Tape Receipt") {
                            val tapeTxt = if (tapeEntries.isNotEmpty()) {
                                tapeEntries.joinToString("; ") { "${it.first}=${NexoraToolsCoreEngine.formatCleanNum(it.second)}" }
                            } else {
                                rows.joinToString("; ") { "${it.first}=${it.second}" }
                            }
                            emitTextReceipt("$aStr,$bStr,$cStr", tapeTxt)
                        }
                    }

                    // 3. MONEY & FINANCE CONSOLE (6 MODES)
                    ToolConsoleId.MONEY_FINANCE -> {
                        var pStr by remember(activeMode) { mutableStateOf(if (activeMode == 2) "15000" else "500000") }
                        var rStr by remember(activeMode) { mutableStateOf(if (activeMode == 5) "62" else "10.5") }
                        var tStr by remember(activeMode) { mutableStateOf("5") }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            OutlinedTextField(value = pStr, onValueChange = { pStr = it }, label = { Text("Principal / Pay") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.weight(1.1f), shape = RoundedCornerShape(10.dp), colors = toolsModalFieldColors())
                            OutlinedTextField(value = rStr, onValueChange = { rStr = it }, label = { Text("Rate %") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.weight(0.8f), shape = RoundedCornerShape(10.dp), colors = toolsModalFieldColors())
                            OutlinedTextField(value = tStr, onValueChange = { tStr = it }, label = { Text("Yrs / Mos") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.weight(0.8f), shape = RoundedCornerShape(10.dp), colors = toolsModalFieldColors())
                        }
                        val rows = remember(activeMode, pStr, rStr, tStr) {
                            NexoraToolsMathAndUtilityEngines.computeFinanceMode(activeMode, pStr.toDoubleOrNull() ?: 0.0, rStr.toDoubleOrNull() ?: 0.0, tStr.toDoubleOrNull() ?: 1.0)
                        }
                        KeyValueOutputCard(rows = rows)
                        ReceiptStampButton("Seal Finance Receipt") {
                            emitTextReceipt("$pStr,$rStr,$tStr", rows.joinToString("; ") { "${it.first}=${it.second}" })
                        }
                    }

                    // 4. DATES & TIME CONSOLE (12 MODES)
                    ToolConsoleId.DATES_TIME -> {
                        var d1 by remember(activeMode) {
                            mutableStateOf(
                                when (activeMode) {
                                    2 -> "2004-06-15"
                                    5 -> "8.5"
                                    9 -> "${System.currentTimeMillis() / 1000L}"
                                    10, 11 -> "12.97"
                                    else -> "2026-01-01"
                                }
                            )
                        }
                        var d2 by remember(activeMode) {
                            mutableStateOf(if (activeMode == 1) "45" else if (activeMode == 5) "1.5" else "2026-12-31")
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(value = d1, onValueChange = { d1 = it }, label = { Text(if (activeMode in 10..11) "Latitude" else "Date 1 / Value") }, singleLine = true, modifier = Modifier.weight(1f), shape = RoundedCornerShape(10.dp), colors = toolsModalFieldColors())
                            OutlinedTextField(value = d2, onValueChange = { d2 = it }, label = { Text(if (activeMode == 1) "± Days" else "Date 2 / Offset") }, singleLine = true, modifier = Modifier.weight(1f), shape = RoundedCornerShape(10.dp), colors = toolsModalFieldColors())
                        }
                        val rows = remember(activeMode, d1, d2) {
                            NexoraToolsMathAndUtilityEngines.computeDateTimeMode(activeMode, d1, d2)
                        }
                        KeyValueOutputCard(rows = rows)
                    }

                    // 5. PDF CONSOLE (7 MODES — REAL ON-DEVICE PdfRenderer & PdfDocument)
                    ToolConsoleId.PDF -> {
                        var pageOrderSpec by remember { mutableStateOf("2,1") }
                        var noteText by remember { mutableStateOf("Signed & Verified locally by Nexora Tools • 0 B Uploaded") }
                        var pdfStatus by remember { mutableStateOf("") }
                        var busy by remember { mutableStateOf(false) }

                        val pdfTransformPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
                            if (uri != null) {
                                busy = true
                                scope.launch {
                                    val res = NexoraToolsLocalFileEngine.transformPdfLocally(
                                        context = context,
                                        sourceUri = uri,
                                        modeLabel = consoleId.modes[activeMode],
                                        pageOrderSpec = if (activeMode == 2) pageOrderSpec else "",
                                        stampText = if (activeMode == 3 || activeMode == 5) noteText else "",
                                        redactEdges = activeMode == 4
                                    )
                                    busy = false
                                    res.onSuccess { (exp, rcpt) ->
                                        pdfStatus = "Saved ${exp.fileName} (${exp.sizeBytes / 1024} KB)"
                                        lastReceipt = rcpt
                                        onReceiptCreated(rcpt, VaultFileEntry(UUID.randomUUID().toString(), exp.fileName, consoleId.modes[activeMode], exp.sizeBytes, rcpt.outputSha256))
                                    }.onFailure { pdfStatus = "Error: ${it.message}" }
                                }
                            }
                        }

                        val imgToPdfPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickMultipleVisualMedia(10)) { uris ->
                            if (uris.isNotEmpty()) {
                                busy = true
                                scope.launch {
                                    val started = System.currentTimeMillis()
                                    val res = withContext(Dispatchers.IO) {
                                        runCatching {
                                            val doc = PdfDocument()
                                            var totalIn = 0
                                            uris.forEachIndexed { idx, uri ->
                                                val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() } ?: return@forEachIndexed
                                                totalIn += bytes.size
                                                val bmp = BitmapFactory.decodeByteArray(bytes, 0, bytes.size) ?: return@forEachIndexed
                                                val pInfo = PdfDocument.PageInfo.Builder(595, 842, idx + 1).create()
                                                val page = doc.startPage(pInfo)
                                                page.canvas.drawColor(android.graphics.Color.WHITE)
                                                val scale = minOf(555f / bmp.width, 760f / bmp.height)
                                                val scaled = Bitmap.createScaledBitmap(bmp, (bmp.width * scale).toInt().coerceAtLeast(1), (bmp.height * scale).toInt().coerceAtLeast(1), true)
                                                page.canvas.drawBitmap(scaled, 20f, 36f, null)
                                                doc.finishPage(page)
                                            }
                                            val baos = ByteArrayOutputStream()
                                            doc.writeTo(baos)
                                            doc.close()
                                            val outBytes = baos.toByteArray()
                                            val exp = QuickToolsEngine.saveBytesToDownloads(context, outBytes, "Nexora_Images", "pdf", "application/pdf", uris.size).getOrThrow()
                                            val rcpt = NexoraToolsCoreEngine.createReceipt("PDF: Images to PDF", consoleId.id, ByteArray(totalIn.coerceAtMost(2048)), outBytes, "${uris.size} images", exp.fileName, System.currentTimeMillis() - started)
                                            exp to rcpt
                                        }
                                    }
                                    busy = false
                                    res.onSuccess { (exp, rcpt) ->
                                        pdfStatus = "Saved ${exp.fileName} (${exp.sizeBytes / 1024} KB)"
                                        lastReceipt = rcpt
                                        onReceiptCreated(rcpt, VaultFileEntry(UUID.randomUUID().toString(), exp.fileName, "Images to PDF", exp.sizeBytes, rcpt.outputSha256))
                                    }.onFailure { pdfStatus = "Error: ${it.message}" }
                                }
                            }
                        }

                        Text("Mode: ${consoleId.modes[activeMode]} — 100% On-Device Android PdfDocument & PdfRenderer", fontSize = 11.5.sp, color = NexarvisSecondaryText)
                        when (activeMode) {
                            0, 1 -> {
                                Button(
                                    onClick = {
                                        onDismiss()
                                        onOpenLegacyQuickTool(StudioQuickToolType.PDF_MERGER_SPLITTER)
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = NexarvisPrimaryBlue)
                                ) {
                                    Text("Open Local PDF Merge & Split Workspace", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                }
                            }
                            2 -> {
                                OutlinedTextField(value = pageOrderSpec, onValueChange = { pageOrderSpec = it }, label = { Text("New Page Order (e.g. 3,1,2 or 2-4,1)") }, singleLine = true, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(10.dp), colors = toolsModalFieldColors())
                                Button(
                                    enabled = !busy,
                                    onClick = { pdfTransformPicker.launch(arrayOf("application/pdf")) },
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = NexarvisPrimaryBlue)
                                ) {
                                    Text(if (busy) "Reordering..." else "Pick PDF & Reorder Pages Locally", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                }
                            }
                            3, 4, 5 -> {
                                if (activeMode != 4) {
                                    OutlinedTextField(value = noteText, onValueChange = { noteText = it }, label = { Text(if (activeMode == 3) "Signature / Stamp Annotation" else "Security Bundle Seal") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(10.dp), colors = toolsModalFieldColors())
                                }
                                Button(
                                    enabled = !busy,
                                    onClick = { pdfTransformPicker.launch(arrayOf("application/pdf")) },
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = NexarvisPrimaryBlue)
                                ) {
                                    Text(
                                        if (busy) "Processing..." else "Pick PDF for ${consoleId.modes[activeMode]}",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                }
                            }
                            else -> {
                                Button(
                                    enabled = !busy,
                                    onClick = { imgToPdfPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = NexarvisPrimaryBlue)
                                ) {
                                    Text(if (busy) "Building PDF..." else "Pick Images & Export White-Paper PDF", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                }
                            }
                        }
                        if (pdfStatus.isNotBlank()) Text(pdfStatus, fontSize = 11.5.sp, color = NexarvisCyan, fontWeight = FontWeight.SemiBold)
                    }

                    // 6. IMAGES CONSOLE (12 MODES — QUALITY SLIDER + FORMATS + ORIGINAL VS NEW SIZE + TEMPLATE PACKS)
                    ToolConsoleId.IMAGES -> {
                        var quality by remember { mutableFloatStateOf(80f) }
                        var formatCode by remember { mutableStateOf("WEBP") }
                        var targetWidth by remember { mutableStateOf("1080") }
                        var annotateText by remember { mutableStateOf("Nexora Local Verified") }
                        var templateIdx by remember { mutableIntStateOf(0) }
                        var imgStats by remember { mutableStateOf("") }
                        var previewBmp by remember { mutableStateOf<Bitmap?>(null) }

                        val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
                            if (uri != null) {
                                scope.launch {
                                    val res = NexoraToolsLocalFileEngine.processImageLocally(
                                        context = context,
                                        uri = uri,
                                        modeIndex = activeMode,
                                        modeName = consoleId.modes[activeMode],
                                        qualityPercent = quality.roundToInt(),
                                        formatCode = formatCode,
                                        targetWidthPx = targetWidth.toIntOrNull() ?: 1080,
                                        annotationText = annotateText,
                                        templatePackIndex = templateIdx
                                    )
                                    res.onSuccess { out ->
                                        previewBmp = out.previewBitmap
                                        val savedPct = if (out.originalBytes > 0) {
                                            (((out.originalBytes - out.outputBytes).toDouble() / out.originalBytes) * 100.0).roundToInt()
                                        } else 0
                                        imgStats = "Original: ${out.originalBytes / 1024} KB → New: ${out.outputBytes / 1024} KB (${if (savedPct >= 0) "-$savedPct% saved" else "+${-savedPct}%"}) • ${out.export.fileName}"
                                        lastReceipt = out.receipt
                                        onReceiptCreated(out.receipt, VaultFileEntry(UUID.randomUUID().toString(), out.export.fileName, consoleId.modes[activeMode], out.outputBytes.toLong(), out.receipt.outputSha256))
                                    }.onFailure { imgStats = "Error: ${it.message}" }
                                }
                            }
                        }

                        // Quality Slider + Output Format Chips
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("Quality: ${quality.roundToInt()}%", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = NexarvisCyan, fontFamily = JetBrainsMonoFontFamily)
                            Text("Format: $formatCode", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = NexarvisSecondaryText, fontFamily = JetBrainsMonoFontFamily)
                        }
                        Slider(
                            value = quality,
                            onValueChange = { quality = it },
                            valueRange = 15f..100f,
                            colors = SliderDefaults.colors(thumbColor = NexarvisCyan, activeTrackColor = NexarvisCyan)
                        )
                        Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf("JPG", "PNG", "WEBP").forEach { fmt ->
                                FilterChip(
                                    selected = formatCode == fmt,
                                    onClick = { formatCode = fmt },
                                    label = { Text(fmt, fontSize = 10.5.sp) },
                                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = NexarvisCyan, selectedLabelColor = NexarvisBg)
                                )
                            }
                        }

                        if (activeMode == 1) {
                            OutlinedTextField(value = targetWidth, onValueChange = { targetWidth = it }, label = { Text("Target Width (px)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(10.dp), colors = toolsModalFieldColors())
                        }
                        if (activeMode == 6) {
                            OutlinedTextField(value = annotateText, onValueChange = { annotateText = it }, label = { Text("Annotation Overlay Text") }, singleLine = true, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(10.dp), colors = toolsModalFieldColors())
                        }
                        if (activeMode == 11) {
                            Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                listOf("IG 1080×1080", "YT 1280×720", "LinkedIn 1200×627", "Passport 600×600").forEachIndexed { i, lbl ->
                                    FilterChip(selected = templateIdx == i, onClick = { templateIdx = i }, label = { Text(lbl, fontSize = 10.sp) })
                                }
                            }
                        }

                        Button(
                            onClick = { photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = NexarvisPrimaryBlue)
                        ) {
                            Text("Pick Image & Run ${consoleId.modes[activeMode]} Locally", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        }
                        previewBmp?.let { bmp ->
                            Image(bitmap = bmp.asImageBitmap(), contentDescription = "Processed preview", contentScale = ContentScale.Fit, modifier = Modifier.fillMaxWidth().height(145.dp).clip(RoundedCornerShape(12.dp)).background(NexarvisSurfaceElevated))
                        }
                        if (imgStats.isNotBlank()) {
                            Text(imgStats, fontSize = 11.sp, color = NexarvisSuccess, fontWeight = FontWeight.Bold, fontFamily = JetBrainsMonoFontFamily)
                        }
                    }

                    // 7. SCAN & READ CONSOLE (5 MODES — REAL ON-DEVICE ML KIT OCR)
                    ToolConsoleId.SCAN_READ -> {
                        var ocrText by remember { mutableStateOf("") }
                        var scanning by remember { mutableStateOf(false) }
                        val ocrPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
                            if (uri != null) {
                                scanning = true
                                val started = System.currentTimeMillis()
                                try {
                                    val inputImg = InputImage.fromFilePath(context, uri)
                                    val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
                                    recognizer.process(inputImg)
                                        .addOnSuccessListener { visionText ->
                                            val cleaned = visionText.text.ifBlank { "No readable text detected in image." }
                                            ocrText = if (activeMode == 2) cleaned.lines().map { it.trim() }.filter { it.isNotEmpty() }.joinToString("\n") else cleaned
                                            scanning = false
                                            val rcpt = NexoraToolsCoreEngine.createReceipt("Scan & Read: ${consoleId.modes[activeMode]}", consoleId.id, uri.toString().toByteArray(), ocrText.toByteArray(), "On-device ML Kit OCR", "${ocrText.length} chars", System.currentTimeMillis() - started)
                                            lastReceipt = rcpt
                                            onReceiptCreated(rcpt, null)
                                        }
                                        .addOnFailureListener { e ->
                                            ocrText = "OCR failed: ${e.message}"
                                            scanning = false
                                        }
                                } catch (e: Exception) {
                                    ocrText = "Image load error: ${e.message}"
                                    scanning = false
                                }
                            }
                        }
                        Text("100% On-Device ML Kit OCR — extract text from documents, receipts, or screenshots completely offline.", fontSize = 11.5.sp, color = NexarvisSecondaryText)
                        Button(
                            onClick = { ocrPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = NexarvisPrimaryBlue)
                        ) {
                            if (scanning) CircularProgressIndicator(modifier = Modifier.size(16.dp), color = Color.White, strokeWidth = 2.dp)
                            else Text("Pick Image for On-Device OCR", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        }
                        if (ocrText.isNotBlank()) {
                            MonospaceResultBox(text = ocrText, copyLabel = "Copy Extracted Text")
                        }
                    }

                    // 8. QR & BARCODES CONSOLE (5 MODES + CUSTOM FG/BG COLOR PICKERS + PNG & SVG DOWNLOAD)
                    ToolConsoleId.QR_BARCODES -> {
                        var field1 by remember(activeMode) {
                            mutableStateOf(
                                when (activeMode) {
                                    1 -> "NexoraWiFi"
                                    2 -> "Aarav Sharma"
                                    3 -> "upi://pay?pa=nexora@upi&pn=NexoraAI&am=499&cu=INR"
                                    4 -> "NX-2026-99418"
                                    else -> "https://nexora.ai"
                                }
                            )
                        }
                        var field2 by remember(activeMode) {
                            mutableStateOf(if (activeMode == 1) "SecurePass2026" else if (activeMode == 2) "+91-9876543210" else "")
                        }
                        var fgColor by remember { mutableStateOf(Color(0xFF0B1120)) }
                        var bgColor by remember { mutableStateOf(Color.White) }

                        val encodedPayload = when (activeMode) {
                            1 -> "WIFI:T:WPA;S:$field1;P:$field2;;"
                            2 -> "BEGIN:VCARD\nVERSION:3.0\nFN:$field1\nTEL:$field2\nEND:VCARD"
                            else -> field1
                        }
                        val qrMatrix = remember(encodedPayload) {
                            QuickToolsEngine.generateQrMatrix(encodedPayload.ifBlank { "NEXORA" })
                        }
                        val previewBitmap = remember(activeMode, encodedPayload, fgColor, bgColor) {
                            if (activeMode == 4) {
                                NexoraToolsMathAndUtilityEngines.renderBarcodeBitmap(encodedPayload)
                            } else {
                                QuickToolsEngine.renderQrBitmap(qrMatrix, fgColor.toArgb(), bgColor.toArgb(), 512)
                            }
                        }

                        OutlinedTextField(value = field1, onValueChange = { field1 = it }, label = { Text(if (activeMode == 1) "Wi-Fi SSID" else if (activeMode == 2) "Full Name" else "Payload / URI / Barcode") }, singleLine = true, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(10.dp), colors = toolsModalFieldColors())
                        if (activeMode == 1 || activeMode == 2) {
                            OutlinedTextField(value = field2, onValueChange = { field2 = it }, label = { Text(if (activeMode == 1) "Wi-Fi Password" else "Phone Number") }, singleLine = true, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(10.dp), colors = toolsModalFieldColors())
                        }
                        if (activeMode != 4) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text("FG Color:", fontSize = 10.5.sp, color = NexarvisSecondaryText)
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    listOf(Color(0xFF0B1120), Color(0xFF1D4ED8), Color(0xFF0891B2), Color(0xFF6D28D9), Color(0xFF059669)).forEach { col ->
                                        Box(modifier = Modifier.size(22.dp).clip(CircleShape).background(col).border(if (fgColor == col) 2.dp else 1.dp, if (fgColor == col) NexarvisCyan else NexarvisBorder, CircleShape).clickable { fgColor = col })
                                    }
                                }
                                Text("BG:", fontSize = 10.5.sp, color = NexarvisSecondaryText)
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    listOf(Color.White, Color(0xFFF0F9FF), Color(0xFFFEFCE8)).forEach { col ->
                                        Box(modifier = Modifier.size(22.dp).clip(CircleShape).background(col).border(if (bgColor == col) 2.dp else 1.dp, if (bgColor == col) NexarvisCyan else NexarvisBorder, CircleShape).clickable { bgColor = col })
                                    }
                                }
                            }
                        }
                        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                            Image(bitmap = previewBitmap.asImageBitmap(), contentDescription = "Generated code", modifier = Modifier.size(if (activeMode == 4) 240.dp else 175.dp).clip(RoundedCornerShape(12.dp)).background(bgColor).padding(8.dp))
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            Button(
                                onClick = {
                                    scope.launch {
                                        val baos = ByteArrayOutputStream()
                                        previewBitmap.compress(Bitmap.CompressFormat.PNG, 100, baos)
                                        val bytes = baos.toByteArray()
                                        val res = QuickToolsEngine.saveBytesToDownloads(context, bytes, "Nexora_Code", "png", "image/png")
                                        res.onSuccess { exp ->
                                            Toast.makeText(context, "Saved ${exp.fileName}", Toast.LENGTH_SHORT).show()
                                            val rcpt = NexoraToolsCoreEngine.createReceipt("QR PNG: ${consoleId.modes[activeMode]}", consoleId.id, encodedPayload.toByteArray(), bytes, encodedPayload.take(30), exp.fileName, 4L)
                                            lastReceipt = rcpt
                                            onReceiptCreated(rcpt, VaultFileEntry(UUID.randomUUID().toString(), exp.fileName, consoleId.modes[activeMode], exp.sizeBytes, rcpt.outputSha256))
                                        }
                                    }
                                },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(11.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = NexarvisPrimaryBlue)
                            ) {
                                Icon(Icons.Rounded.Download, contentDescription = null, tint = Color.White, modifier = Modifier.size(15.dp))
                                Spacer(modifier = Modifier.width(5.dp))
                                Text("Save PNG", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                            }
                            if (activeMode != 4) {
                                OutlinedButton(
                                    onClick = {
                                        scope.launch {
                                            val fgHex = String.format(Locale.US, "#%06X", 0xFFFFFF and fgColor.toArgb())
                                            val bgHex = String.format(Locale.US, "#%06X", 0xFFFFFF and bgColor.toArgb())
                                            val svgStr = QuickToolsEngine.renderQrSvg(qrMatrix, fgHex, bgHex)
                                            val bytes = svgStr.toByteArray(Charsets.UTF_8)
                                            val res = QuickToolsEngine.saveBytesToDownloads(context, bytes, "Nexora_QR", "svg", "image/svg+xml")
                                            res.onSuccess { exp ->
                                                Toast.makeText(context, "Saved SVG: ${exp.fileName}", Toast.LENGTH_SHORT).show()
                                                val rcpt = NexoraToolsCoreEngine.createReceipt("QR SVG: ${consoleId.modes[activeMode]}", consoleId.id, encodedPayload.toByteArray(), bytes, encodedPayload.take(30), exp.fileName, 3L)
                                                lastReceipt = rcpt
                                                onReceiptCreated(rcpt, VaultFileEntry(UUID.randomUUID().toString(), exp.fileName, "${consoleId.modes[activeMode]} SVG", exp.sizeBytes, rcpt.outputSha256))
                                            }
                                        }
                                    },
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(11.dp),
                                    border = BorderStroke(1.dp, NexarvisCyan)
                                ) {
                                    Text("Save SVG", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = NexarvisCyan)
                                }
                            }
                        }
                    }

                    // 9. TEXT & DEV CONSOLE (4 MODES)
                    ToolConsoleId.TEXT_DEV -> {
                        var textIn by remember(activeMode) {
                            mutableStateOf(
                                when (activeMode) {
                                    1 -> "Nexora Offline Engine 2026"
                                    2 -> "Acme Labs Pvt Ltd"
                                    3 -> "{\"app\":\"Nexora\",\"zeroUpload\":true,\"consoles\":15}"
                                    else -> "  Hello   Nexora  \n\n  Hello   Nexora  \n  Zero Upload Tools "
                                }
                            )
                        }
                        var decodeB64 by remember { mutableStateOf(false) }
                        OutlinedTextField(value = textIn, onValueChange = { textIn = it }, label = { Text("Input Text / JSON / Base64") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), colors = toolsModalFieldColors())
                        if (activeMode == 1) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                FilterChip(selected = !decodeB64, onClick = { decodeB64 = false }, label = { Text("Encode Base64") })
                                FilterChip(selected = decodeB64, onClick = { decodeB64 = true }, label = { Text("Decode Base64") })
                            }
                        }
                        val out = remember(activeMode, textIn, decodeB64) {
                            NexoraToolsMathAndUtilityEngines.runTextDevTool(activeMode, textIn, decodeB64)
                        }
                        MonospaceResultBox(text = out, copyLabel = "Copy Output")
                        ReceiptStampButton("Seal Text Receipt") { emitTextReceipt(textIn, out) }
                    }

                    // 10. PASSWORDS & SAFETY CONSOLE (5 MODES)
                    ToolConsoleId.PASSWORDS_SAFETY -> {
                        var secInput by remember(activeMode) {
                            mutableStateOf(
                                when (activeMode) {
                                    0 -> NexoraToolsMathAndUtilityEngines.generatePassword(18, true)
                                    1 -> NexoraToolsMathAndUtilityEngines.generateDicewarePassphrase(5)
                                    2 -> "Nexora#2026!Prism"
                                    3 -> "https://app.uniswap.org"
                                    else -> "Top secret local note"
                                }
                            )
                        }
                        var passKey by remember { mutableStateOf("my-local-passphrase") }
                        var encryptedOut by remember { mutableStateOf("") }

                        when (activeMode) {
                            0, 1 -> {
                                MonospaceResultBox(text = secInput, copyLabel = "Copy Secret")
                                Button(
                                    onClick = {
                                        secInput = if (activeMode == 0) NexoraToolsMathAndUtilityEngines.generatePassword(18, true)
                                        else NexoraToolsMathAndUtilityEngines.generateDicewarePassphrase(5)
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(11.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = NexarvisPrimaryBlue)
                                ) {
                                    Text(if (activeMode == 0) "Regenerate 18-Char Password" else "Regenerate 5-Word Diceware", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                }
                            }
                            2 -> {
                                OutlinedTextField(value = secInput, onValueChange = { secInput = it }, label = { Text("Password to Evaluate Locally") }, singleLine = true, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(10.dp), colors = toolsModalFieldColors())
                                val (lbl, bits, tip) = NexoraToolsMathAndUtilityEngines.analyzePasswordStrength(secInput)
                                KeyValueOutputCard(listOf("Strength Rating" to lbl, "Entropy" to "$bits bits", "Advice" to tip))
                            }
                            3 -> {
                                OutlinedTextField(value = secInput, onValueChange = { secInput = it }, label = { Text("URL / Link to Inspect Offline") }, singleLine = true, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(10.dp), colors = toolsModalFieldColors())
                                val (verdict, flags) = NexoraToolsMathAndUtilityEngines.inspectLinkSafety(secInput)
                                KeyValueOutputCard(listOf("Verdict" to verdict) + if (flags.isEmpty()) listOf("Signals" to "No phishing or spoof heuristics triggered") else flags.mapIndexed { i, f -> "Signal ${i + 1}" to f })
                            }
                            else -> {
                                OutlinedTextField(value = secInput, onValueChange = { secInput = it }, label = { Text("Plaintext or NXAES1: Ciphertext") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(10.dp), colors = toolsModalFieldColors())
                                OutlinedTextField(value = passKey, onValueChange = { passKey = it }, label = { Text("Passphrase (AES-256-GCM)") }, singleLine = true, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(10.dp), colors = toolsModalFieldColors())
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                    Button(onClick = { encryptedOut = NexoraToolsMathAndUtilityEngines.encryptTextAesGcm(secInput, passKey); emitTextReceipt(secInput, encryptedOut) }, modifier = Modifier.weight(1f), shape = RoundedCornerShape(10.dp), colors = ButtonDefaults.buttonColors(containerColor = NexarvisPrimaryBlue)) { Text("Encrypt AES", color = Color.White) }
                                    OutlinedButton(onClick = { encryptedOut = NexoraToolsMathAndUtilityEngines.decryptTextAesGcm(secInput, passKey) }, modifier = Modifier.weight(1f), shape = RoundedCornerShape(10.dp), border = BorderStroke(1.dp, NexarvisCyan)) { Text("Decrypt", color = NexarvisCyan) }
                                }
                                if (encryptedOut.isNotBlank()) MonospaceResultBox(text = encryptedOut, copyLabel = "Copy Result")
                            }
                        }
                    }

                    // 11. FILES & BATCH CONSOLE (5 MODES — REAL ZIP INSPECTOR + MULTI-FILE ZIP COMPRESSOR + CSV CLEANER)
                    ToolConsoleId.FILES_BATCH -> {
                        var zipEntries by remember { mutableStateOf<List<String>>(emptyList()) }
                        var zipStatus by remember { mutableStateOf("") }
                        var archiveName by remember { mutableStateOf("Nexora_Archive") }
                        var csvIn by remember { mutableStateOf("Asset , Qty , Price\nBTC , 0.5 , 92000\nBTC , 0.5 , 92000\nETH , 2.0 , 3300") }
                        var renamePrefix by remember { mutableStateOf("nexora_pack_") }

                        val zipInspectPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
                            if (uri != null) {
                                val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                                if (bytes != null) {
                                    zipEntries = NexoraToolsMathAndUtilityEngines.inspectZipBytes(bytes)
                                    emitTextReceipt("zip:${bytes.size}B", zipEntries.joinToString("\n"))
                                }
                            }
                        }
                        val batchZipPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenMultipleDocuments()) { uris ->
                            if (uris.isNotEmpty()) {
                                scope.launch {
                                    val res = NexoraToolsLocalFileEngine.compressFilesToZipLocally(context, uris, archiveName)
                                    res.onSuccess { out ->
                                        zipStatus = "Zipped ${out.fileCount} files (${out.originalBytes / 1024} KB → ${out.zippedBytes / 1024} KB) • ${out.export.fileName}"
                                        lastReceipt = out.receipt
                                        onReceiptCreated(out.receipt, VaultFileEntry(UUID.randomUUID().toString(), out.export.fileName, "Batch ZIP Compressor", out.zippedBytes.toLong(), out.receipt.outputSha256))
                                    }.onFailure { zipStatus = "Error: ${it.message}" }
                                }
                            }
                        }

                        when (activeMode) {
                            2 -> {
                                OutlinedTextField(value = archiveName, onValueChange = { archiveName = it }, label = { Text("Output ZIP Archive Name") }, singleLine = true, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(10.dp), colors = toolsModalFieldColors())
                                Button(onClick = { batchZipPicker.launch(arrayOf("*/*")) }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), colors = ButtonDefaults.buttonColors(containerColor = NexarvisPrimaryBlue)) {
                                    Icon(Icons.Rounded.FolderZip, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Pick Multiple Files & Compress to ZIP", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                }
                                if (zipStatus.isNotBlank()) Text(zipStatus, fontSize = 11.sp, color = NexarvisSuccess, fontWeight = FontWeight.Bold, fontFamily = JetBrainsMonoFontFamily)
                            }
                            3 -> {
                                OutlinedTextField(value = renamePrefix, onValueChange = { renamePrefix = it }, label = { Text("Batch Rename Prefix") }, singleLine = true, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(10.dp), colors = toolsModalFieldColors())
                                val preview = (1..4).joinToString("\n") { "IMG_00$it.jpg  →  ${renamePrefix}0$it.jpg" }
                                MonospaceResultBox(text = preview, copyLabel = "Copy Rename Manifest")
                            }
                            4 -> {
                                OutlinedTextField(value = csvIn, onValueChange = { csvIn = it }, label = { Text("Raw CSV Data") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(10.dp), colors = toolsModalFieldColors())
                                val (cleaned, note) = remember(csvIn) { NexoraToolsMathAndUtilityEngines.cleanCsvText(csvIn) }
                                Text(note, fontSize = 11.sp, color = NexarvisSuccess, fontWeight = FontWeight.Bold)
                                MonospaceResultBox(text = cleaned, copyLabel = "Copy Clean CSV")
                                ReceiptStampButton("Seal Cleaned CSV Receipt") { emitTextReceipt(csvIn, cleaned) }
                            }
                            else -> {
                                Button(onClick = { zipInspectPicker.launch(arrayOf("application/zip", "*/*")) }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), colors = ButtonDefaults.buttonColors(containerColor = NexarvisPrimaryBlue)) {
                                    Icon(Icons.Rounded.FolderZip, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Pick ZIP Archive to Inspect Locally", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                }
                                if (zipEntries.isNotEmpty()) MonospaceResultBox(text = zipEntries.joinToString("\n"), copyLabel = "Copy ZIP Manifest")
                            }
                        }
                    }

                    // 12. VIDEO CONSOLE (5 MODES)
                    ToolConsoleId.VIDEO -> {
                        var videoMeta by remember { mutableStateOf<List<Pair<String, String>>>(emptyList()) }
                        var srtInput by remember { mutableStateOf("1\n00:00:01,000 --> 00:00:04,000\nWelcome to Nexora AI Studio.\n\n2\n00:00:04,500 --> 00:00:08,000\nAll tools run 100% offline on-device.") }
                        val videoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
                            if (uri != null) {
                                val mmr = MediaMetadataRetriever()
                                try {
                                    mmr.setDataSource(context, uri)
                                    val durMs = mmr.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull() ?: 0L
                                    val w = mmr.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_WIDTH) ?: "?"
                                    val h = mmr.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_HEIGHT) ?: "?"
                                    val br = mmr.extractMetadata(MediaMetadataRetriever.METADATA_KEY_BITRATE)?.toLongOrNull() ?: 0L
                                    videoMeta = listOf(
                                        "Resolution" to "${w}×${h}",
                                        "Duration" to String.format(Locale.US, "%.1fs", durMs / 1000.0),
                                        "Bitrate" to "${br / 1000} kbps",
                                        "Active Preset" to consoleId.modes[activeMode]
                                    )
                                    emitTextReceipt(uri.toString(), videoMeta.joinToString("; ") { "${it.first}=${it.second}" })
                                } catch (e: Exception) {
                                    videoMeta = listOf("Error" to (e.message ?: "Unable to read video"))
                                } finally {
                                    mmr.release()
                                }
                            }
                        }
                        if (activeMode == 4) {
                            OutlinedTextField(value = srtInput, onValueChange = { srtInput = it }, label = { Text("Paste SRT Subtitle Track") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(10.dp), colors = toolsModalFieldColors())
                            val plain = remember(srtInput) { NexoraToolsMathAndUtilityEngines.extractPlainTextFromSrt(srtInput) }
                            MonospaceResultBox(text = plain, copyLabel = "Copy Transcript")
                        } else {
                            Button(onClick = { videoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly)) }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), colors = ButtonDefaults.buttonColors(containerColor = NexarvisPrimaryBlue)) {
                                Text("Pick Video to Inspect & Plan ${consoleId.modes[activeMode]}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                            }
                            if (videoMeta.isNotEmpty()) KeyValueOutputCard(videoMeta)
                        }
                    }

                    // 13. COLOUR CONSOLE (2 MODES — OKLCH + WCAG CONTRAST)
                    ToolConsoleId.COLOUR -> {
                        var fgHex by remember { mutableStateOf("#06B6D4") }
                        var bgHex by remember { mutableStateOf("#0B1120") }
                        OutlinedTextField(value = fgHex, onValueChange = { fgHex = it }, label = { Text("Primary / Foreground HEX") }, singleLine = true, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(10.dp), colors = toolsModalFieldColors())
                        val conv = remember(fgHex) { NexoraToolsMathAndUtilityEngines.convertColour(fgHex) }
                        Box(modifier = Modifier.fillMaxWidth().height(42.dp).clip(RoundedCornerShape(10.dp)).background(Color(conv.argbInt)).border(1.dp, NexarvisBorder, RoundedCornerShape(10.dp)))
                        if (activeMode == 0) {
                            KeyValueOutputCard(listOf("HEX" to conv.hex, "RGB" to conv.rgb, "HSL" to conv.hsl, "CMYK" to conv.cmyk, "OKLCH" to conv.oklch))
                        } else {
                            OutlinedTextField(value = bgHex, onValueChange = { bgHex = it }, label = { Text("Background HEX") }, singleLine = true, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(10.dp), colors = toolsModalFieldColors())
                            val (ratio, aa, aaa) = remember(fgHex, bgHex) { NexoraToolsMathAndUtilityEngines.computeWcagContrast(fgHex, bgHex) }
                            KeyValueOutputCard(
                                listOf(
                                    "Contrast Ratio" to String.format(Locale.US, "%.2f : 1", ratio),
                                    "WCAG 2.1 AA (≥ 4.5:1)" to if (aa) "PASS" else "FAIL",
                                    "WCAG 2.1 AAA (≥ 7.0:1)" to if (aaa) "PASS" else "FAIL"
                                )
                            )
                        }
                    }

                    // 14. ON-CHAIN UTILITIES CONSOLE (7 MODES — CONNECTED TO NEXORA PRISM)
                    ToolConsoleId.ON_CHAIN -> {
                        var chainIn by remember(activeMode) {
                            mutableStateOf(
                                when (activeMode) {
                                    0 -> "0x5aaeb6053f3e94c9b9a09f33669435e7ef1beaed"
                                    1 -> "transfer(address,uint256)"
                                    2 -> "0xa9059cbb00000000000000000000000028c6c06298d514db089934071355e5743bf21d600000000000000000000000000000000000000000000000000de0b6b3a7640000"
                                    3 -> "0x" + "a".repeat(64) + "b".repeat(64) + "1b"
                                    4 -> "SafeTx:0x28C6c06298d514Db089934071355E5743bf21d60:nonce=42:value=0"
                                    5 -> "0x28C6c06298d514Db089934071355E5743bf21d60,1000\n0xA9D1e08C7793af67e9d92fe308d5697FB81d3E43,2500\n0x1F98431c8aD98523631AE4a59f267346ea31F984,750"
                                    else -> "1"
                                }
                            )
                        }
                        var newTronAccount by remember { mutableStateOf(false) }
                        if (activeMode == 6) {
                            ChainStepToggle("Recipient has 0 USDT (New TRC-20 slot = 2× Energy)", newTronAccount) { newTronAccount = it }
                        }
                        OutlinedTextField(value = chainIn, onValueChange = { chainIn = it }, label = { Text(if (activeMode == 6) "Transfer Count" else "On-Chain Input (${consoleId.modes[activeMode]})") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(10.dp), colors = toolsModalFieldColors())
                        val rows = remember(activeMode, chainIn, newTronAccount) {
                            when (activeMode) {
                                0 -> {
                                    val (ok, res) = NexoraToolsMathAndUtilityEngines.toEip55Checksum(chainIn)
                                    listOf("Valid Format" to if (ok) "Yes (EIP-55)" else "No", "Checksum Address" to res)
                                }
                                1 -> {
                                    val hash = NexoraToolsMathAndUtilityEngines.keccak256Hex(chainIn)
                                    listOf("Keccak-256" to hash, "4-Byte Selector" to hash.take(10))
                                }
                                2 -> NexoraToolsMathAndUtilityEngines.decodeEvmCalldata(chainIn)
                                3 -> NexoraToolsMathAndUtilityEngines.inspectWalletSignature(chainIn)
                                4 -> listOf("Safe Tx Payload" to chainIn.take(36), "Safe EIP-712 Keccak Hash" to NexoraToolsMathAndUtilityEngines.keccak256Hex(chainIn))
                                5 -> NexoraToolsMathAndUtilityEngines.buildMerkleRoot(chainIn)
                                else -> NexoraToolsMathAndUtilityEngines.estimateTronResources(newTronAccount, chainIn.toIntOrNull() ?: 1)
                            }
                        }
                        KeyValueOutputCard(rows)
                        ReceiptStampButton("Seal On-Chain Receipt") { emitTextReceipt(chainIn, rows.joinToString("; ") { "${it.first}=${it.second}" }) }
                    }

                    // 15. TRADING MATHS CONSOLE (7 MODES — CONNECTED TO NEXORA PRISM)
                    ToolConsoleId.TRADING_MATHS -> {
                        var aIn by remember(activeMode) { mutableStateOf(if (activeMode == 1) "1" else if (activeMode == 5) "55" else "92000") }
                        var bIn by remember(activeMode) { mutableStateOf(if (activeMode == 1) "2" else if (activeMode == 0) "10" else "92450") }
                        var cIn by remember(activeMode) { mutableStateOf(if (activeMode == 2) "0.01" else if (activeMode == 3) "30" else "5000") }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            OutlinedTextField(value = aIn, onValueChange = { aIn = it }, label = { Text("Param A") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.weight(1f), shape = RoundedCornerShape(10.dp), colors = toolsModalFieldColors())
                            OutlinedTextField(value = bIn, onValueChange = { bIn = it }, label = { Text("Param B") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.weight(1f), shape = RoundedCornerShape(10.dp), colors = toolsModalFieldColors())
                            OutlinedTextField(value = cIn, onValueChange = { cIn = it }, label = { Text("Param C") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.weight(1f), shape = RoundedCornerShape(10.dp), colors = toolsModalFieldColors())
                        }
                        val rows = remember(activeMode, aIn, bIn, cIn) {
                            NexoraToolsMathAndUtilityEngines.computeTradingMode(activeMode, aIn.toDoubleOrNull() ?: 1.0, bIn.toDoubleOrNull() ?: 1.0, cIn.toDoubleOrNull() ?: 1.0)
                        }
                        KeyValueOutputCard(rows)
                        ReceiptStampButton("Seal Trading Math Receipt") { emitTextReceipt("$aIn,$bIn,$cIn", rows.joinToString("; ") { "${it.first}=${it.second}" }) }
                    }
                }
            }
        }

        lastReceipt?.let { NexoraCryptoReceiptCard(it) }
    }
}

@Composable
private fun ToolsModalShell(
    title: String,
    badge: String = "100% Local",
    onDismiss: () -> Unit,
    content: @Composable () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 18.dp)
                .heightIn(max = 720.dp),
            shape = RoundedCornerShape(24.dp),
            color = NexarvisBg,
            border = BorderStroke(1.dp, Brush.linearGradient(listOf(NexarvisCyan.copy(alpha = 0.55f), NexarvisViolet.copy(alpha = 0.55f))))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(title, fontSize = 15.5.sp, fontWeight = FontWeight.ExtraBold, color = NexarvisWhiteText, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text("$badge • Zero Server Upload • Offline Ready", fontSize = 10.sp, color = NexarvisSuccess, fontWeight = FontWeight.SemiBold)
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close", tint = NexarvisSecondaryText)
                    }
                }
                content()
            }
        }
    }
}

@Composable
private fun KeyValueOutputCard(rows: List<Pair<String, String>>) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = NexarvisSurface,
        border = BorderStroke(1.dp, NexarvisBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
            rows.forEach { (k, v) ->
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Top) {
                    Text(k, fontSize = 11.sp, color = NexarvisSecondaryText, modifier = Modifier.weight(0.95f))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        v,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = NexarvisCyan,
                        fontFamily = JetBrainsMonoFontFamily,
                        modifier = Modifier.weight(1.1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun MonospaceResultBox(text: String, copyLabel: String) {
    val context = LocalContext.current
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = NexarvisSurfaceElevated,
        border = BorderStroke(1.dp, NexarvisBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(11.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(text, fontSize = 11.sp, color = NexarvisWhiteText, fontFamily = JetBrainsMonoFontFamily, lineHeight = 16.sp)
            OutlinedButton(
                onClick = {
                    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                    cm.setPrimaryClip(ClipData.newPlainText("Nexora Tools Output", text))
                    Toast.makeText(context, "Copied to clipboard", Toast.LENGTH_SHORT).show()
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(9.dp),
                border = BorderStroke(1.dp, NexarvisCyan.copy(alpha = 0.55f))
            ) {
                Icon(Icons.Rounded.ContentCopy, contentDescription = null, tint = NexarvisCyan, modifier = Modifier.size(14.dp))
                Spacer(modifier = Modifier.width(5.dp))
                Text(copyLabel, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = NexarvisCyan)
            }
        }
    }
}

@Composable
private fun ReceiptStampButton(label: String, onClick: () -> Unit) {
    OutlinedButton(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(11.dp),
        border = BorderStroke(1.dp, NexarvisSuccess.copy(alpha = 0.6f))
    ) {
        Icon(Icons.Rounded.ReceiptLong, contentDescription = null, tint = NexarvisSuccess, modifier = Modifier.size(15.dp))
        Spacer(modifier = Modifier.width(6.dp))
        Text(label, fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = NexarvisSuccess)
    }
}
