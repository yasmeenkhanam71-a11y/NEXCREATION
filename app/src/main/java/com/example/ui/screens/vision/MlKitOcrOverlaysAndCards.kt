package com.example.ui.screens.vision

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DocumentScanner
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.DarkBorder
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.DarkSurfaceElevated
import com.example.ui.theme.FuturisticCyanAccent
import com.example.ui.theme.FuturisticEmerald
import com.example.ui.theme.FuturisticGoldLight
import com.example.ui.theme.FuturisticGoldPrimary
import com.example.ui.theme.FuturisticRose
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.SpaceGroteskFontFamily

@Composable
fun LiveOcrBoundingBoxOverlay(
    boxes: List<NormalizedTextBox>,
    modifier: Modifier = Modifier
) {
    if (boxes.isEmpty()) return
    Canvas(modifier = modifier.fillMaxSize()) {
        val strokeWidthPx = 2.dp.toPx()
        val cornerRadiusPx = 6.dp.toPx()
        boxes.forEach { box ->
            val leftPx = box.left * size.width
            val topPx = box.top * size.height
            val boxW = ((box.right - box.left) * size.width).coerceAtLeast(8f)
            val boxH = ((box.bottom - box.top) * size.height).coerceAtLeast(8f)

            drawRoundRect(
                color = FuturisticCyanAccent.copy(alpha = 0.14f),
                topLeft = Offset(leftPx, topPx),
                size = Size(boxW, boxH),
                cornerRadius = CornerRadius(cornerRadiusPx, cornerRadiusPx)
            )
            drawRoundRect(
                color = FuturisticCyanAccent.copy(alpha = 0.85f),
                topLeft = Offset(leftPx, topPx),
                size = Size(boxW, boxH),
                cornerRadius = CornerRadius(cornerRadiusPx, cornerRadiusPx),
                style = Stroke(width = strokeWidthPx)
            )
        }
    }
}

@Composable
fun LiveOcrPreviewCard(
    summary: OcrRecognitionSummary,
    onCopy: () -> Unit,
    onCaptureAndAnalyze: () -> Unit,
    onClear: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("live_ocr_preview_card"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xE60B1020)),
        border = BorderStroke(1.dp, FuturisticCyanAccent.copy(alpha = 0.55f))
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .background(FuturisticEmerald, CircleShape)
                    )
                    Text(
                        text = "ML KIT LIVE OCR · ${summary.wordCount}W · ${summary.processingTimeMs}ms",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = FuturisticCyanAccent
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onCopy,
                        modifier = Modifier
                            .size(34.dp)
                            .testTag("live_ocr_copy_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.ContentCopy,
                            contentDescription = "Copy Live Text",
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    IconButton(
                        onClick = onClear,
                        modifier = Modifier
                            .size(34.dp)
                            .testTag("live_ocr_clear_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Clear Live OCR",
                            tint = Color.White.copy(alpha = 0.75f),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            Text(
                text = summary.fullText,
                fontFamily = InterFontFamily,
                fontSize = 12.5.sp,
                lineHeight = 17.sp,
                color = Color.White,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (summary.detectedEquations.isNotEmpty() || summary.detectedUrls.isNotEmpty() || summary.detectedEmails.isNotEmpty()) {
                    val entitySummary = buildList {
                        if (summary.detectedEquations.isNotEmpty()) add("${summary.detectedEquations.size} Eq")
                        if (summary.detectedUrls.isNotEmpty()) add("${summary.detectedUrls.size} URL")
                        if (summary.detectedEmails.isNotEmpty()) add("${summary.detectedEmails.size} Email")
                    }.joinToString(" · ")
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = FuturisticGoldPrimary.copy(alpha = 0.16f),
                        border = BorderStroke(1.dp, FuturisticGoldPrimary.copy(alpha = 0.4f))
                    ) {
                        Text(
                            text = entitySummary,
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = FuturisticGoldLight,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.weight(1f))

                Button(
                    onClick = onCaptureAndAnalyze,
                    shape = RoundedCornerShape(999.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = FuturisticCyanAccent,
                        contentColor = Color.Black
                    ),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                    modifier = Modifier
                        .heightIn(min = 34.dp)
                        .testTag("live_ocr_capture_analyze_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = null,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Capture & Analyze",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
fun CapturedImageOcrCard(
    summary: OcrRecognitionSummary?,
    isExtracting: Boolean,
    ocrError: String?,
    editableText: String,
    onTextChange: (String) -> Unit,
    onCopyText: () -> Unit,
    onSpeakText: () -> Unit,
    onAnalyzeExtractedText: () -> Unit,
    onRescanOcr: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("captured_mlkit_ocr_card"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = DarkSurfaceElevated),
        border = BorderStroke(
            width = 1.dp,
            color = if (summary?.hasText == true) FuturisticCyanAccent.copy(alpha = 0.5f) else DarkBorder
        )
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .background(FuturisticCyanAccent.copy(alpha = 0.16f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.DocumentScanner,
                            contentDescription = null,
                            tint = FuturisticCyanAccent,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "ML Kit On-Device Text Extraction",
                            fontFamily = SpaceGroteskFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = Color.White
                        )
                        val subtitle = when {
                            isExtracting -> "Scanning image pixels locally..."
                            summary?.hasText == true -> "${summary.wordCount} words · ${summary.lineCount} lines · ${summary.processingTimeMs}ms"
                            ocrError != null -> "OCR error: $ocrError"
                            else -> "No printed/handwritten text detected in frame"
                        }
                        Text(
                            text = subtitle,
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 10.5.sp,
                            color = if (ocrError != null) FuturisticRose else FuturisticCyanAccent
                        )
                    }
                }

                IconButton(
                    onClick = onRescanOcr,
                    enabled = !isExtracting,
                    modifier = Modifier.testTag("rescan_mlkit_ocr_button")
                ) {
                    if (isExtracting) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = FuturisticCyanAccent
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Re-scan Text with ML Kit",
                            tint = FuturisticCyanAccent
                        )
                    }
                }
            }

            if (summary != null && (summary.detectedEmails.isNotEmpty() || summary.detectedUrls.isNotEmpty() || summary.detectedEquations.isNotEmpty() || summary.detectedNumbers.isNotEmpty())) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    summary.detectedEquations.forEach { eq ->
                        OcrEntityPill(label = "EQ: $eq", accent = FuturisticGoldPrimary)
                    }
                    summary.detectedEmails.forEach { email ->
                        OcrEntityPill(label = email, accent = FuturisticEmerald)
                    }
                    summary.detectedUrls.forEach { url ->
                        OcrEntityPill(label = url, accent = FuturisticCyanAccent)
                    }
                }
            }

            if (editableText.isNotBlank()) {
                OutlinedTextField(
                    value = editableText,
                    onValueChange = onTextChange,
                    label = { Text("Extracted Text (Editable)", fontSize = 12.sp) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("captured_mlkit_ocr_text_field"),
                    shape = RoundedCornerShape(12.dp),
                    minLines = 3,
                    maxLines = 7,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = DarkSurface,
                        unfocusedContainerColor = DarkSurface,
                        focusedBorderColor = FuturisticCyanAccent,
                        unfocusedBorderColor = DarkBorder,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedLabelColor = FuturisticCyanAccent,
                        unfocusedLabelColor = Color.White.copy(alpha = 0.65f)
                    )
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onCopyText,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, FuturisticCyanAccent.copy(alpha = 0.5f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        modifier = Modifier
                            .heightIn(min = 44.dp)
                            .testTag("copy_mlkit_ocr_text_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.ContentCopy,
                            contentDescription = null,
                            tint = FuturisticCyanAccent,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Copy", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }

                    OutlinedButton(
                        onClick = onSpeakText,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, FuturisticGoldPrimary.copy(alpha = 0.45f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        modifier = Modifier
                            .heightIn(min = 44.dp)
                            .testTag("speak_mlkit_ocr_text_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                            contentDescription = null,
                            tint = FuturisticGoldPrimary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Read", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }

                    Button(
                        onClick = onAnalyzeExtractedText,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = FuturisticCyanAccent,
                            contentColor = Color.Black
                        ),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 44.dp)
                            .testTag("analyze_mlkit_ocr_text_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Analyze Text", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun OcrEntityPill(
    label: String,
    accent: Color
) {
    Surface(
        shape = RoundedCornerShape(999.dp),
        color = accent.copy(alpha = 0.14f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.45f))
    ) {
        Text(
            text = label,
            fontFamily = JetBrainsMonoFontFamily,
            fontSize = 10.5.sp,
            fontWeight = FontWeight.SemiBold,
            color = accent,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
        )
    }
}
