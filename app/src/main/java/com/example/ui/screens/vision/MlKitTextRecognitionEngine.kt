package com.example.ui.screens.vision

import android.graphics.Bitmap
import android.graphics.Rect
import android.os.SystemClock
import androidx.annotation.OptIn
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import androidx.compose.runtime.Immutable
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.Text
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.TextRecognizer
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import kotlinx.coroutines.suspendCancellableCoroutine
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicLong
import kotlin.coroutines.resume

@Immutable
data class NormalizedTextBox(
    val left: Float,
    val top: Float,
    val right: Float,
    val bottom: Float,
    val label: String
)

@Immutable
data class OcrTextBlockInfo(
    val text: String,
    val lineCount: Int,
    val recognizedLanguage: String
)

@Immutable
data class OcrRecognitionSummary(
    val fullText: String,
    val blocks: List<OcrTextBlockInfo>,
    val normalizedBoxes: List<NormalizedTextBox>,
    val wordCount: Int,
    val lineCount: Int,
    val detectedEmails: List<String>,
    val detectedUrls: List<String>,
    val detectedNumbers: List<String>,
    val detectedEquations: List<String>,
    val processingTimeMs: Long
) {
    val hasText: Boolean get() = fullText.isNotBlank()
}

private val OCR_EMAIL_REGEX = Regex("[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}")
private val OCR_URL_REGEX = Regex("(https?://|www\\.)[A-Za-z0-9._~:/?#\\[\\]@!$&'()*+,;=%-]+", RegexOption.IGNORE_CASE)
private val OCR_NUMBER_REGEX = Regex("\\b\\d{1,3}(?:,\\d{3})*(?:\\.\\d+)?%?\\b")
private val OCR_EQUATION_REGEX = Regex(".*[0-9a-zA-Z]\\s*[+\\-*/^=×÷]\\s*[0-9a-zA-Z(].*")

/**
 * Pure Kotlin on-device text analysis helper for ML Kit OCR results.
 * Computes structural metrics and extracts actionable entities (emails, URLs, equations, numbers).
 */
fun analyzeExtractedTextMetrics(
    rawText: String,
    blocks: List<OcrTextBlockInfo> = emptyList(),
    normalizedBoxes: List<NormalizedTextBox> = emptyList(),
    processingTimeMs: Long = 0L
): OcrRecognitionSummary {
    val cleaned = rawText.trim()
    if (cleaned.isEmpty()) {
        return OcrRecognitionSummary(
            fullText = "",
            blocks = emptyList(),
            normalizedBoxes = emptyList(),
            wordCount = 0,
            lineCount = 0,
            detectedEmails = emptyList(),
            detectedUrls = emptyList(),
            detectedNumbers = emptyList(),
            detectedEquations = emptyList(),
            processingTimeMs = processingTimeMs.coerceAtLeast(0L)
        )
    }

    val lines = cleaned.lines().map { it.trim() }.filter { it.isNotEmpty() }
    val words = cleaned.split(Regex("\\s+")).filter { it.isNotEmpty() }
    val emails = OCR_EMAIL_REGEX.findAll(cleaned).map { it.value }.distinct().toList()
    val urls = OCR_URL_REGEX.findAll(cleaned)
        .map { it.value.trimEnd('.', ',', ';', ')') }
        .distinct()
        .toList()
    val numbers = OCR_NUMBER_REGEX.findAll(cleaned).map { it.value }.distinct().take(12).toList()
    val equations = lines
        .filter { line ->
            (line.contains('=') || line.contains('+') || line.contains('×') || line.contains('÷')) &&
                OCR_EQUATION_REGEX.matches(line) &&
                !emails.any { line.contains(it) } &&
                !urls.any { line.contains(it) }
        }
        .distinct()
        .take(6)

    return OcrRecognitionSummary(
        fullText = cleaned,
        blocks = blocks,
        normalizedBoxes = normalizedBoxes,
        wordCount = words.size,
        lineCount = lines.size,
        detectedEmails = emails,
        detectedUrls = urls,
        detectedNumbers = numbers,
        detectedEquations = equations,
        processingTimeMs = processingTimeMs.coerceAtLeast(0L)
    )
}

/**
 * Normalizes an ML Kit bounding box into [0f, 1f] coordinates matching the rotated frame dimensions.
 */
fun computeNormalizedTextBox(
    left: Int,
    top: Int,
    right: Int,
    bottom: Int,
    imageWidth: Int,
    imageHeight: Int,
    rotationDegrees: Int,
    isFrontCamera: Boolean = false,
    label: String = ""
): NormalizedTextBox? {
    if (imageWidth <= 0 || imageHeight <= 0) return null
    val uprightWidth = if (rotationDegrees == 90 || rotationDegrees == 270) imageHeight else imageWidth
    val uprightHeight = if (rotationDegrees == 90 || rotationDegrees == 270) imageWidth else imageHeight
    if (uprightWidth <= 0 || uprightHeight <= 0) return null

    val rawLeft = (left.toFloat() / uprightWidth.toFloat()).coerceIn(0f, 1f)
    val rawTop = (top.toFloat() / uprightHeight.toFloat()).coerceIn(0f, 1f)
    val rawRight = (right.toFloat() / uprightWidth.toFloat()).coerceIn(0f, 1f)
    val rawBottom = (bottom.toFloat() / uprightHeight.toFloat()).coerceIn(0f, 1f)

    if (rawRight <= rawLeft || rawBottom <= rawTop) return null

    return if (isFrontCamera) {
        NormalizedTextBox(
            left = (1f - rawRight).coerceIn(0f, 1f),
            top = rawTop,
            right = (1f - rawLeft).coerceIn(0f, 1f),
            bottom = rawBottom,
            label = label
        )
    } else {
        NormalizedTextBox(
            left = rawLeft,
            top = rawTop,
            right = rawRight,
            bottom = rawBottom,
            label = label
        )
    }
}

private fun mapMlKitTextToSummary(
    visionText: Text,
    imageWidth: Int,
    imageHeight: Int,
    rotationDegrees: Int,
    isFrontCamera: Boolean,
    processingTimeMs: Long
): OcrRecognitionSummary {
    val blocks = visionText.textBlocks.map { block ->
        OcrTextBlockInfo(
            text = block.text.trim(),
            lineCount = block.lines.size,
            recognizedLanguage = block.recognizedLanguage
        )
    }.filter { it.text.isNotEmpty() }

    val boxes = visionText.textBlocks.mapNotNull { block ->
        val rect: Rect = block.boundingBox ?: return@mapNotNull null
        computeNormalizedTextBox(
            left = rect.left,
            top = rect.top,
            right = rect.right,
            bottom = rect.bottom,
            imageWidth = imageWidth,
            imageHeight = imageHeight,
            rotationDegrees = rotationDegrees,
            isFrontCamera = isFrontCamera,
            label = block.lines.firstOrNull()?.text.orEmpty()
        )
    }

    return analyzeExtractedTextMetrics(
        rawText = visionText.text,
        blocks = blocks,
        normalizedBoxes = boxes,
        processingTimeMs = processingTimeMs
    )
}

/**
 * Creates an on-device Google ML Kit Latin TextRecognizer instance.
 */
fun createMlKitTextRecognizer(): TextRecognizer =
    TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)

/**
 * Runs Google ML Kit Text Recognition on a captured or gallery-picked Bitmap strictly on-device.
 */
suspend fun recognizeTextFromBitmap(
    bitmap: Bitmap,
    textRecognizer: TextRecognizer
): Result<OcrRecognitionSummary> = suspendCancellableCoroutine { continuation ->
    val startMs = SystemClock.elapsedRealtime()
    try {
        val inputImage = InputImage.fromBitmap(bitmap, 0)
        textRecognizer.process(inputImage)
            .addOnSuccessListener { visionText ->
                val elapsed = (SystemClock.elapsedRealtime() - startMs).coerceAtLeast(1L)
                val summary = mapMlKitTextToSummary(
                    visionText = visionText,
                    imageWidth = bitmap.width,
                    imageHeight = bitmap.height,
                    rotationDegrees = 0,
                    isFrontCamera = false,
                    processingTimeMs = elapsed
                )
                if (continuation.isActive) {
                    continuation.resume(Result.success(summary))
                }
            }
            .addOnFailureListener { error ->
                if (continuation.isActive) {
                    continuation.resume(Result.failure(error))
                }
            }
    } catch (t: Throwable) {
        if (continuation.isActive) {
            continuation.resume(Result.failure(t))
        }
    }
}

/**
 * CameraX ImageAnalysis.Analyzer backed by Google ML Kit Text Recognition.
 * Throttles frame processing cleanly and always releases ImageProxy to prevent camera stalls.
 */
class MlKitCameraTextAnalyzer(
    private val textRecognizer: TextRecognizer,
    private val isEnabled: () -> Boolean,
    private val isFrontCamera: () -> Boolean,
    private val throttleIntervalMs: Long = 350L,
    private val onResult: (OcrRecognitionSummary) -> Unit,
    private val onError: (Throwable) -> Unit = {}
) : ImageAnalysis.Analyzer {

    private val isBusy = AtomicBoolean(false)
    private val lastProcessedAt = AtomicLong(0L)

    @OptIn(ExperimentalGetImage::class)
    override fun analyze(imageProxy: ImageProxy) {
        if (!isEnabled()) {
            imageProxy.close()
            return
        }

        val now = SystemClock.elapsedRealtime()
        if (now - lastProcessedAt.get() < throttleIntervalMs || !isBusy.compareAndSet(false, true)) {
            imageProxy.close()
            return
        }

        val mediaImage = imageProxy.image
        if (mediaImage == null) {
            isBusy.set(false)
            imageProxy.close()
            return
        }

        val rotationDegrees = imageProxy.imageInfo.rotationDegrees
        val frameWidth = imageProxy.width
        val frameHeight = imageProxy.height
        val frontLens = isFrontCamera()
        val startMs = SystemClock.elapsedRealtime()

        try {
            val inputImage = InputImage.fromMediaImage(mediaImage, rotationDegrees)
            textRecognizer.process(inputImage)
                .addOnSuccessListener { visionText ->
                    val elapsed = (SystemClock.elapsedRealtime() - startMs).coerceAtLeast(1L)
                    lastProcessedAt.set(SystemClock.elapsedRealtime())
                    onResult(
                        mapMlKitTextToSummary(
                            visionText = visionText,
                            imageWidth = frameWidth,
                            imageHeight = frameHeight,
                            rotationDegrees = rotationDegrees,
                            isFrontCamera = frontLens,
                            processingTimeMs = elapsed
                        )
                    )
                }
                .addOnFailureListener { error ->
                    onError(error)
                }
                .addOnCompleteListener {
                    isBusy.set(false)
                    imageProxy.close()
                }
        } catch (t: Throwable) {
            isBusy.set(false)
            imageProxy.close()
            onError(t)
        }
    }
}
