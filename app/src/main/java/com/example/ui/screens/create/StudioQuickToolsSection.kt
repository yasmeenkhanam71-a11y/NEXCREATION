package com.example.ui.screens.create

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Compress
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.FileUpload
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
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
import com.example.quicktools.CompressedImageResult
import com.example.quicktools.LocalFileExport
import com.example.quicktools.LocalImageFormat
import com.example.quicktools.PercentageCalcMode
import com.example.quicktools.QuickToolsEngine
import com.example.quicktools.QuickUnitCategory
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
import com.example.ui.theme.NexarvisWhiteText
import kotlinx.coroutines.launch
import java.util.Locale

enum class StudioQuickToolType(
    val id: String,
    val title: String,
    val subtitle: String,
    val badge: String,
    val icon: ImageVector,
    val gradient: List<Color>
) {
    PDF_MERGER_SPLITTER(
        id = "quick_tool_pdf",
        title = "PDF Merger & Splitter",
        subtitle = "Merge multiple PDFs or extract custom page ranges locally",
        badge = "PDF Engine",
        icon = Icons.Rounded.PictureAsPdf,
        gradient = listOf(NexarvisPrimaryBlue, NexarvisViolet)
    ),
    IMAGE_COMPRESSOR(
        id = "quick_tool_image",
        title = "Image Compressor & Converter",
        subtitle = "Compress JPG, PNG & WebP with live quality slider & savings",
        badge = "Canvas Studio",
        icon = Icons.Rounded.Compress,
        gradient = listOf(NexarvisCyan, NexarvisPrimaryBlue)
    ),
    QR_GENERATOR(
        id = "quick_tool_qr",
        title = "QR Code Generator",
        subtitle = "Instant PNG & SVG QR codes with custom color pickers",
        badge = "PNG + SVG",
        icon = Icons.Rounded.QrCode2,
        gradient = listOf(NexarvisViolet, NexarvisCyan)
    ),
    UNIT_PERCENT_CALC(
        id = "quick_tool_calc",
        title = "Smart Unit & % Calculator",
        subtitle = "Offline length, weight, data, temperature & discount math",
        badge = "Instant Math",
        icon = Icons.Rounded.Calculate,
        gradient = listOf(NexarvisSuccess, NexarvisCyan)
    )
}

@Composable
fun StudioQuickToolsSection(
    modifier: Modifier = Modifier
) {
    var activeTool by remember { mutableStateOf<StudioQuickToolType?>(null) }

    NexoraToolsSuiteSection(
        onOpenLegacyQuickTool = { activeTool = it },
        modifier = modifier
    )

    activeTool?.let { tool ->
        QuickToolModalDialog(
            tool = tool,
            onDismiss = { activeTool = null }
        )
    }
}

@Composable
private fun QuickToolCard(
    tool: StudioQuickToolType,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .height(148.dp)
            .clickable(onClick = onClick)
            .testTag(tool.id),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = NexarvisSurface),
        border = BorderStroke(
            width = 1.dp,
            brush = Brush.linearGradient(
                listOf(
                    tool.gradient.first().copy(alpha = 0.45f),
                    NexarvisBorder,
                    tool.gradient.last().copy(alpha = 0.35f)
                )
            )
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Brush.linearGradient(tool.gradient)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = tool.icon,
                        contentDescription = tool.title,
                        tint = Color.White,
                        modifier = Modifier.size(21.dp)
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(NexarvisSurfaceElevated)
                        .border(1.dp, NexarvisBorder, RoundedCornerShape(6.dp))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = tool.badge,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = NexarvisCyan
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Column {
                Text(
                    text = tool.title,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = NexarvisWhiteText,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    lineHeight = 16.sp
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = tool.subtitle,
                    fontSize = 10.5.sp,
                    color = NexarvisSecondaryText,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    lineHeight = 14.sp
                )
            }
        }
    }
}

@Composable
private fun QuickToolModalDialog(
    tool: StudioQuickToolType,
    onDismiss: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 20.dp)
                .heightIn(max = 680.dp),
            shape = RoundedCornerShape(24.dp),
            color = NexarvisBg,
            border = BorderStroke(
                1.dp,
                Brush.linearGradient(listOf(NexarvisCyan.copy(alpha = 0.5f), NexarvisViolet.copy(alpha = 0.5f)))
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp)
            ) {
                // Modal Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(11.dp))
                                .background(Brush.linearGradient(tool.gradient)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(tool.icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = tool.title,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = NexarvisWhiteText
                            )
                            Text(
                                text = "100% Local • Files never leave your device",
                                fontSize = 10.5.sp,
                                color = NexarvisSuccess
                            )
                        }
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("quick_tool_modal_close")
                    ) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close", tint = NexarvisSecondaryText)
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                ) {
                    when (tool) {
                        StudioQuickToolType.PDF_MERGER_SPLITTER -> PdfMergerSplitterModalContent()
                        StudioQuickToolType.IMAGE_COMPRESSOR -> ImageCompressorModalContent()
                        StudioQuickToolType.QR_GENERATOR -> QrGeneratorModalContent()
                        StudioQuickToolType.UNIT_PERCENT_CALC -> UnitPercentageModalContent()
                    }
                }
            }
        }
    }
}

@Composable
private fun PdfMergerSplitterModalContent() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var mode by remember { mutableIntStateOf(0) } // 0 = Merge, 1 = Split
    var mergeUris by remember { mutableStateOf<List<Uri>>(emptyList()) }
    var splitUri by remember { mutableStateOf<Uri?>(null) }
    var splitPageCount by remember { mutableIntStateOf(0) }
    var pageRangeInput by remember { mutableStateOf("1-2") }
    var isProcessing by remember { mutableStateOf(false) }
    var lastExport by remember { mutableStateOf<LocalFileExport?>(null) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val pickMultiplePdfs = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenMultipleDocuments()
    ) { uris ->
        if (uris.isNotEmpty()) {
            mergeUris = uris
            lastExport = null
            errorMessage = null
        }
    }

    val pickSinglePdf = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            splitUri = uri
            lastExport = null
            errorMessage = null
            scope.launch {
                val pages = QuickToolsEngine.inspectPdfPageCount(context, uri)
                splitPageCount = pages
                pageRangeInput = if (pages >= 2) "1-${minOf(pages, 3)}" else "1"
            }
        }
    }

    // Mode Toggle
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(NexarvisSurface)
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        listOf("Merge PDFs", "Split / Extract Pages").forEachIndexed { idx, label ->
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(9.dp))
                    .background(if (mode == idx) NexarvisPrimaryBlue else Color.Transparent)
                    .clickable {
                        mode = idx
                        lastExport = null
                        errorMessage = null
                    }
                    .padding(vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = label,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (mode == idx) Color.White else NexarvisSecondaryText
                )
            }
        }
    }

    Spacer(modifier = Modifier.height(14.dp))

    AnimatedContent(targetState = mode, label = "pdf_mode_anim") { currentMode ->
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            if (currentMode == 0) {
                DropzonePickerCard(
                    title = if (mergeUris.isEmpty()) "Select Multiple PDFs to Merge" else "${mergeUris.size} PDFs Ready to Merge",
                    subtitle = "Tap to choose 2 or more PDFs via Android document picker",
                    onClick = { pickMultiplePdfs.launch(arrayOf("application/pdf")) },
                    testTag = "pdf_pick_multiple_button"
                )

                if (mergeUris.isNotEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(NexarvisSurface)
                            .border(1.dp, NexarvisBorder, RoundedCornerShape(14.dp))
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        mergeUris.forEachIndexed { index, uri ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "#${index + 1}",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = NexarvisCyan,
                                    fontFamily = JetBrainsMonoFontFamily
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = QuickToolsEngine.getDisplayNameForUri(context, uri),
                                    fontSize = 12.sp,
                                    color = NexarvisWhiteText,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }

                Button(
                    onClick = {
                        isProcessing = true
                        errorMessage = null
                        scope.launch {
                            val res = QuickToolsEngine.mergePdfsLocally(context, mergeUris)
                            isProcessing = false
                            res.onSuccess {
                                lastExport = it
                                Toast.makeText(context, "Merged PDF saved locally!", Toast.LENGTH_SHORT).show()
                            }.onFailure { err ->
                                errorMessage = err.message ?: "Failed to merge PDFs."
                            }
                        }
                    },
                    enabled = mergeUris.size >= 2 && !isProcessing,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("pdf_merge_download_button"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = NexarvisPrimaryBlue)
                ) {
                    if (isProcessing) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), color = Color.White, strokeWidth = 2.dp)
                    } else {
                        Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Merge & Download PDF", fontWeight = FontWeight.Bold)
                    }
                }
            } else {
                DropzonePickerCard(
                    title = splitUri?.let { QuickToolsEngine.getDisplayNameForUri(context, it) } ?: "Select a PDF to Split",
                    subtitle = if (splitPageCount > 0) "$splitPageCount pages detected locally" else "Choose one PDF document from device storage",
                    onClick = { pickSinglePdf.launch(arrayOf("application/pdf")) },
                    testTag = "pdf_pick_single_button"
                )

                OutlinedTextField(
                    value = pageRangeInput,
                    onValueChange = { pageRangeInput = it },
                    label = { Text("Page Ranges (e.g. 1-3, 5)") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("pdf_page_range_input"),
                    shape = RoundedCornerShape(14.dp),
                    colors = nexoraTextFieldColors()
                )

                Button(
                    onClick = {
                        val uri = splitUri ?: return@Button
                        isProcessing = true
                        errorMessage = null
                        scope.launch {
                            val res = QuickToolsEngine.splitPdfLocally(context, uri, pageRangeInput)
                            isProcessing = false
                            res.onSuccess {
                                lastExport = it
                                Toast.makeText(context, "Extracted PDF saved locally!", Toast.LENGTH_SHORT).show()
                            }.onFailure { err ->
                                errorMessage = err.message ?: "Failed to split PDF."
                            }
                        }
                    },
                    enabled = splitUri != null && pageRangeInput.isNotBlank() && !isProcessing,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("pdf_split_download_button"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = NexarvisViolet)
                ) {
                    if (isProcessing) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), color = Color.White, strokeWidth = 2.dp)
                    } else {
                        Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Extract Pages & Download", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }

    ExportFeedbackBanner(export = lastExport, errorMessage = errorMessage)
}

@Composable
private fun ImageCompressorModalContent() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var selectedUri by remember { mutableStateOf<Uri?>(null) }
    var selectedFormat by remember { mutableStateOf(LocalImageFormat.JPEG) }
    var quality by remember { mutableFloatStateOf(78f) }
    var compressedResult by remember { mutableStateOf<CompressedImageResult?>(null) }
    var isProcessing by remember { mutableStateOf(false) }
    var lastExport by remember { mutableStateOf<LocalFileExport?>(null) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            selectedUri = uri
            lastExport = null
            errorMessage = null
        }
    }

    LaunchedEffect(selectedUri, selectedFormat, quality.toInt()) {
        val uri = selectedUri ?: return@LaunchedEffect
        isProcessing = true
        val res = QuickToolsEngine.compressAndConvertImageLocally(
            context = context,
            uri = uri,
            quality = quality.toInt(),
            format = selectedFormat
        )
        isProcessing = false
        res.onSuccess {
            compressedResult = it
            errorMessage = null
        }.onFailure { err ->
            errorMessage = err.message ?: "Image processing failed."
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        DropzonePickerCard(
            title = if (selectedUri == null) "Select JPG / PNG / WebP Image" else "Change Selected Image",
            subtitle = "Opens Android Photo Picker — zero storage permission required",
            onClick = {
                photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
            },
            testTag = "image_compressor_pick_button"
        )

        // Format selector
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            LocalImageFormat.entries.forEach { fmt ->
                FilterChip(
                    selected = selectedFormat == fmt,
                    onClick = { selectedFormat = fmt },
                    label = { Text(fmt.label, fontSize = 12.sp, fontWeight = FontWeight.Bold) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = NexarvisCyan,
                        selectedLabelColor = NexarvisBg
                    )
                )
            }
        }

        // Quality Slider
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(NexarvisSurface)
                .border(1.dp, NexarvisBorder, RoundedCornerShape(14.dp))
                .padding(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Compression Quality", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = NexarvisWhiteText)
                Text(
                    text = "${quality.toInt()}%",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = NexarvisCyan,
                    fontFamily = JetBrainsMonoFontFamily
                )
            }
            Slider(
                value = quality,
                onValueChange = { quality = it },
                valueRange = 15f..100f,
                colors = SliderDefaults.colors(
                    thumbColor = NexarvisCyan,
                    activeTrackColor = NexarvisCyan,
                    inactiveTrackColor = NexarvisBorder
                )
            )
        }

        // Live Preview + Size Comparison
        compressedResult?.let { result ->
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = NexarvisSurface),
                border = BorderStroke(1.dp, NexarvisBorder)
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Image(
                        bitmap = result.previewBitmap.asImageBitmap(),
                        contentDescription = "Compressed image preview",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(150.dp)
                            .clip(RoundedCornerShape(12.dp))
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("Original", fontSize = 10.sp, color = NexarvisMutedText)
                            Text(
                                QuickToolsEngine.formatByteSize(result.originalBytes),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = NexarvisWhiteText,
                                fontFamily = JetBrainsMonoFontFamily
                            )
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Compressed (${result.format.label})", fontSize = 10.sp, color = NexarvisMutedText)
                            Text(
                                QuickToolsEngine.formatByteSize(result.compressedBytes),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = NexarvisCyan,
                                fontFamily = JetBrainsMonoFontFamily
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("Saved", fontSize = 10.sp, color = NexarvisMutedText)
                            val savedText = String.format(Locale.US, "%.1f%%", result.savingsPercent)
                            Text(
                                text = if (result.savingsPercent >= 0) "-$savedText" else savedText,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (result.savingsPercent >= 0) NexarvisSuccess else NexarvisSecondaryText,
                                fontFamily = JetBrainsMonoFontFamily
                            )
                        }
                    }
                }
            }
        }

        Button(
            onClick = {
                val res = compressedResult ?: return@Button
                scope.launch {
                    val export = QuickToolsEngine.saveCompressedImageLocally(context, res)
                    export.onSuccess {
                        lastExport = it
                        Toast.makeText(context, "Saved ${res.format.label} to Pictures/NexoraAI", Toast.LENGTH_SHORT).show()
                    }.onFailure { err ->
                        errorMessage = err.message ?: "Failed to save image."
                    }
                }
            },
            enabled = compressedResult != null && !isProcessing,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("image_compressor_download_button"),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = NexarvisPrimaryBlue)
        ) {
            Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("Download ${selectedFormat.label} Image", fontWeight = FontWeight.Bold)
        }

        ExportFeedbackBanner(export = lastExport, errorMessage = errorMessage)
    }
}

@Composable
private fun QrGeneratorModalContent() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var qrText by remember { mutableStateOf("https://nexora.ai/studio") }
    var fgHex by remember { mutableStateOf("#28C5F5") }
    var bgHex by remember { mutableStateOf("#080D19") }
    var lastExport by remember { mutableStateOf<LocalFileExport?>(null) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val fgSwatches = listOf(
        "#28C5F5" to Color(0xFF28C5F5),
        "#4778FF" to Color(0xFF4778FF),
        "#7565FF" to Color(0xFF7565FF),
        "#00D6A0" to Color(0xFF00D6A0),
        "#080D19" to Color(0xFF080D19),
        "#FFFFFF" to Color(0xFFFFFFFF)
    )
    val bgSwatches = listOf(
        "#080D19" to Color(0xFF080D19),
        "#111A2B" to Color(0xFF111A2B),
        "#FFFFFF" to Color(0xFFFFFFFF),
        "#F5F7FF" to Color(0xFFF5F7FF)
    )

    val fgColor = fgSwatches.firstOrNull { it.first == fgHex }?.second ?: NexarvisCyan
    val bgColor = bgSwatches.firstOrNull { it.first == bgHex }?.second ?: NexarvisBg

    val qrMatrix = remember(qrText) { QuickToolsEngine.generateQrMatrix(qrText) }
    val qrBitmap = remember(qrMatrix, fgColor, bgColor) {
        QuickToolsEngine.renderQrBitmap(qrMatrix, fgColor.toArgb(), bgColor.toArgb(), 640)
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        OutlinedTextField(
            value = qrText,
            onValueChange = { qrText = it },
            label = { Text("URL, Text, Wi-Fi, or Wallet Address") },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("qr_generator_input"),
            shape = RoundedCornerShape(14.dp),
            colors = nexoraTextFieldColors()
        )

        // Live QR Preview
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(NexarvisSurface)
                .border(1.dp, NexarvisBorder, RoundedCornerShape(18.dp))
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            Image(
                bitmap = qrBitmap.asImageBitmap(),
                contentDescription = "Generated QR code preview",
                modifier = Modifier
                    .size(196.dp)
                    .clip(RoundedCornerShape(12.dp))
            )
        }

        // Foreground & Background Color Swatches
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Foreground Color ($fgHex)", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = NexarvisSecondaryText)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                fgSwatches.forEach { (hex, color) ->
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(color)
                            .border(
                                width = if (fgHex == hex) 2.5.dp else 1.dp,
                                color = if (fgHex == hex) Color.White else NexarvisBorder,
                                shape = CircleShape
                            )
                            .clickable { fgHex = hex }
                    )
                }
            }

            Text("Background Color ($bgHex)", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = NexarvisSecondaryText)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                bgSwatches.forEach { (hex, color) ->
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(color)
                            .border(
                                width = if (bgHex == hex) 2.5.dp else 1.dp,
                                color = if (bgHex == hex) NexarvisCyan else NexarvisBorder,
                                shape = CircleShape
                            )
                            .clickable { bgHex = hex }
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Button(
                onClick = {
                    scope.launch {
                        val res = QuickToolsEngine.saveQrPngLocally(context, qrBitmap)
                        res.onSuccess {
                            lastExport = it
                            errorMessage = null
                            Toast.makeText(context, "PNG QR saved locally!", Toast.LENGTH_SHORT).show()
                        }.onFailure { err -> errorMessage = err.message }
                    }
                },
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("qr_download_png_button"),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = NexarvisPrimaryBlue)
            ) {
                Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Download PNG", fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }

            OutlinedButton(
                onClick = {
                    scope.launch {
                        val svg = QuickToolsEngine.renderQrSvg(qrMatrix, fgHex, bgHex)
                        val res = QuickToolsEngine.saveQrSvgLocally(context, svg)
                        res.onSuccess {
                            lastExport = it
                            errorMessage = null
                            Toast.makeText(context, "SVG QR saved locally!", Toast.LENGTH_SHORT).show()
                        }.onFailure { err -> errorMessage = err.message }
                    }
                },
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("qr_download_svg_button"),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, NexarvisCyan)
            ) {
                Icon(Icons.Rounded.Download, contentDescription = null, tint = NexarvisCyan, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Download SVG", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = NexarvisCyan)
            }
        }

        ExportFeedbackBanner(export = lastExport, errorMessage = errorMessage)
    }
}

@Composable
private fun UnitPercentageModalContent() {
    var modeTab by remember { mutableIntStateOf(0) } // 0 = Units, 1 = Percentage & Discount
    var selectedCategory by remember { mutableStateOf(QuickUnitCategory.LENGTH) }
    val units = QuickToolsEngine.UNITS_BY_CATEGORY[selectedCategory].orEmpty()
    var fromIndex by remember { mutableIntStateOf(0) }
    var toIndex by remember { mutableIntStateOf(1) }
    var unitInput by remember { mutableStateOf("10") }

    var pctMode by remember { mutableStateOf(PercentageCalcMode.DISCOUNT) }
    var pctInputA by remember { mutableStateOf("120") }
    var pctInputB by remember { mutableStateOf("25") }

    // Mode Toggle
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(NexarvisSurface)
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        listOf("Unit Converter", "% & Discount Math").forEachIndexed { idx, label ->
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(9.dp))
                    .background(if (modeTab == idx) NexarvisPrimaryBlue else Color.Transparent)
                    .clickable { modeTab = idx }
                    .padding(vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = label,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (modeTab == idx) Color.White else NexarvisSecondaryText
                )
            }
        }
    }

    Spacer(modifier = Modifier.height(12.dp))

    if (modeTab == 0) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                QuickUnitCategory.entries.forEach { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = {
                            selectedCategory = cat
                            fromIndex = 0
                            toIndex = 1
                        },
                        label = { Text(cat.label, fontSize = 11.5.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = NexarvisCyan,
                            selectedLabelColor = NexarvisBg
                        )
                    )
                }
            }

            val fromUnit = units.getOrElse(fromIndex) { units.first() }
            val toUnit = units.getOrElse(toIndex) { units.last() }

            OutlinedTextField(
                value = unitInput,
                onValueChange = { unitInput = it },
                label = { Text("Enter value in ${fromUnit.label}") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("unit_calc_input"),
                shape = RoundedCornerShape(14.dp),
                colors = nexoraTextFieldColors()
            )

            // From -> Swap -> To Selector Chips
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("From:", fontSize = 11.sp, color = NexarvisMutedText)
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    units.forEachIndexed { idx, unit ->
                        FilterChip(
                            selected = fromIndex == idx,
                            onClick = { fromIndex = idx },
                            label = { Text(unit.code, fontSize = 11.sp) }
                        )
                    }
                }
                IconButton(
                    onClick = {
                        val tmp = fromIndex
                        fromIndex = toIndex
                        toIndex = tmp
                    },
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(NexarvisSurfaceElevated)
                        .testTag("unit_calc_swap_button")
                ) {
                    Icon(Icons.Rounded.SwapHoriz, contentDescription = "Swap units", tint = NexarvisCyan)
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("To:   ", fontSize = 11.sp, color = NexarvisMutedText)
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    units.forEachIndexed { idx, unit ->
                        FilterChip(
                            selected = toIndex == idx,
                            onClick = { toIndex = idx },
                            label = { Text(unit.code, fontSize = 11.sp) }
                        )
                    }
                }
            }

            val numeric = unitInput.toDoubleOrNull() ?: 0.0
            val converted = QuickToolsEngine.convertUnit(numeric, fromUnit, toUnit)

            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = NexarvisSurface),
                border = BorderStroke(1.dp, NexarvisCyan.copy(alpha = 0.45f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "${QuickToolsEngine.formatSmartNumber(numeric)} ${fromUnit.code} =",
                        fontSize = 12.sp,
                        color = NexarvisSecondaryText
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "${QuickToolsEngine.formatSmartNumber(converted)} ${toUnit.code}",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = NexarvisCyan,
                        fontFamily = JetBrainsMonoFontFamily,
                        modifier = Modifier.testTag("unit_calc_output")
                    )
                }
            }
        }
    } else {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                PercentageCalcMode.entries.forEach { mode ->
                    FilterChip(
                        selected = pctMode == mode,
                        onClick = { pctMode = mode },
                        label = { Text(mode.label, fontSize = 11.5.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = NexarvisViolet,
                            selectedLabelColor = Color.White
                        )
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = pctInputA,
                    onValueChange = { pctInputA = it },
                    label = { Text(pctMode.inputALabel) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(14.dp),
                    colors = nexoraTextFieldColors()
                )
                OutlinedTextField(
                    value = pctInputB,
                    onValueChange = { pctInputB = it },
                    label = { Text(pctMode.inputBLabel) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(14.dp),
                    colors = nexoraTextFieldColors()
                )
            }

            val calc = QuickToolsEngine.computePercentage(
                mode = pctMode,
                inputA = pctInputA.toDoubleOrNull() ?: 0.0,
                inputB = pctInputB.toDoubleOrNull() ?: 0.0
            )

            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = NexarvisSurface),
                border = BorderStroke(1.dp, NexarvisViolet.copy(alpha = 0.45f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(calc.primaryLabel, fontSize = 11.sp, color = NexarvisSecondaryText)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = calc.primaryValue,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            color = NexarvisWhiteText,
                            fontFamily = JetBrainsMonoFontFamily
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(calc.secondaryLabel, fontSize = 11.sp, color = NexarvisSecondaryText)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = calc.secondaryValue,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = NexarvisSuccess,
                            fontFamily = JetBrainsMonoFontFamily
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DropzonePickerCard(
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    testTag: String
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag(testTag),
        shape = RoundedCornerShape(16.dp),
        color = NexarvisSurface,
        border = BorderStroke(1.2.dp, NexarvisCyan.copy(alpha = 0.5f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(NexarvisCyan.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.FileUpload, contentDescription = null, tint = NexarvisCyan, modifier = Modifier.size(22.dp))
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(title, fontSize = 13.5.sp, fontWeight = FontWeight.Bold, color = NexarvisWhiteText)
            Spacer(modifier = Modifier.height(3.dp))
            Text(subtitle, fontSize = 11.sp, color = NexarvisSecondaryText)
        }
    }
}

@Composable
private fun ExportFeedbackBanner(
    export: LocalFileExport?,
    errorMessage: String?
) {
    if (errorMessage != null) {
        Spacer(modifier = Modifier.height(10.dp))
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = NexarvisError.copy(alpha = 0.14f),
            border = BorderStroke(1.dp, NexarvisError.copy(alpha = 0.45f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = errorMessage,
                fontSize = 11.5.sp,
                color = NexarvisError,
                modifier = Modifier.padding(12.dp)
            )
        }
    } else if (export != null) {
        Spacer(modifier = Modifier.height(10.dp))
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = NexarvisSuccess.copy(alpha = 0.14f),
            border = BorderStroke(1.dp, NexarvisSuccess.copy(alpha = 0.45f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = NexarvisSuccess, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = "Saved locally (${QuickToolsEngine.formatByteSize(export.sizeBytes)})",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = NexarvisSuccess
                    )
                    Text(
                        text = export.displayPath,
                        fontSize = 10.5.sp,
                        color = NexarvisWhiteText,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun nexoraTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = NexarvisCyan,
    unfocusedBorderColor = NexarvisBorder,
    focusedLabelColor = NexarvisCyan,
    unfocusedLabelColor = NexarvisSecondaryText,
    focusedTextColor = NexarvisWhiteText,
    unfocusedTextColor = NexarvisWhiteText,
    focusedContainerColor = NexarvisSurface,
    unfocusedContainerColor = NexarvisSurface
)
