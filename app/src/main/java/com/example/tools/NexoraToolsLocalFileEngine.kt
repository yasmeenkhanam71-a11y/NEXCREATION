package com.example.tools

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.os.Build
import com.example.quicktools.LocalFileExport
import com.example.quicktools.QuickToolsEngine
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

data class LocalImageProcessOutcome(
    val previewBitmap: Bitmap,
    val originalBytes: Int,
    val outputBytes: Int,
    val export: LocalFileExport,
    val receipt: ToolCryptoReceipt
)

data class LocalZipBuildOutcome(
    val fileCount: Int,
    val originalBytes: Int,
    val zippedBytes: Int,
    val export: LocalFileExport,
    val receipt: ToolCryptoReceipt
)

object NexoraToolsLocalFileEngine {

    /**
     * Parses 1-indexed reorder specifications such as "3,1,2" or "2-4,1" safely against totalPages.
     */
    fun parsePageOrderSpec(spec: String, totalPages: Int): List<Int> {
        if (totalPages <= 0) return emptyList()
        val out = mutableListOf<Int>()
        spec.split(",").map { it.trim() }.filter { it.isNotEmpty() }.forEach { token ->
            if (token.contains("-")) {
                val parts = token.split("-")
                val start = parts.getOrNull(0)?.trim()?.toIntOrNull()
                val end = parts.getOrNull(1)?.trim()?.toIntOrNull()
                if (start != null && end != null) {
                    val step = if (start <= end) 1 else -1
                    var cur = start
                    while (if (step > 0) cur <= end else cur >= end) {
                        if (cur in 1..totalPages) out.add(cur - 1)
                        cur += step
                    }
                }
            } else {
                val idx = token.toIntOrNull()
                if (idx != null && idx in 1..totalPages) out.add(idx - 1)
            }
        }
        return out.ifEmpty { (0 until totalPages).toList() }
    }

    /**
     * Pure-JVM helper to create an in-memory ZIP archive from named byte arrays.
     */
    fun buildZipBytes(namedFiles: List<Pair<String, ByteArray>>): ByteArray {
        val baos = ByteArrayOutputStream()
        ZipOutputStream(baos).use { zos ->
            val usedNames = mutableSetOf<String>()
            namedFiles.forEachIndexed { idx, (rawName, data) ->
                val baseName = rawName.ifBlank { "file_${idx + 1}.bin" }
                val uniqueName = if (usedNames.add(baseName)) baseName else "${idx + 1}_$baseName"
                zos.putNextEntry(ZipEntry(uniqueName))
                zos.write(data)
                zos.closeEntry()
            }
        }
        return baos.toByteArray()
    }

    /**
     * Reorders pages, stamps a signature/annotation, or draws black edge-redaction margins on a local PDF.
     */
    suspend fun transformPdfLocally(
        context: Context,
        sourceUri: Uri,
        modeLabel: String,
        pageOrderSpec: String = "",
        stampText: String = "",
        redactEdges: Boolean = false
    ): Result<Pair<LocalFileExport, ToolCryptoReceipt>> = withContext(Dispatchers.IO) {
        runCatching {
            val started = System.currentTimeMillis()
            val inputBytes = context.contentResolver.openInputStream(sourceUri)?.use { it.readBytes() }
                ?: error("Cannot read selected PDF.")
            val pfd = context.contentResolver.openFileDescriptor(sourceUri, "r")
                ?: error("Cannot open PDF descriptor.")
            val outDoc = PdfDocument()
            pfd.use { fd ->
                PdfRenderer(fd).use { renderer ->
                    val count = renderer.pageCount
                    if (count <= 0) error("PDF has no readable pages.")
                    val order = if (pageOrderSpec.isNotBlank()) {
                        parsePageOrderSpec(pageOrderSpec, count)
                    } else {
                        (0 until count).toList()
                    }
                    order.forEachIndexed { outIdx, pageIndex ->
                        val page = renderer.openPage(pageIndex)
                        val w = page.width.coerceAtLeast(300)
                        val h = page.height.coerceAtLeast(400)
                        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
                        bmp.eraseColor(Color.WHITE)
                        page.render(bmp, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                        page.close()

                        val outPageInfo = PdfDocument.PageInfo.Builder(w, h, outIdx + 1).create()
                        val outPage = outDoc.startPage(outPageInfo)
                        val canvas = outPage.canvas
                        canvas.drawBitmap(bmp, 0f, 0f, null)

                        if (redactEdges) {
                            val barPaint = Paint().apply { color = Color.BLACK; style = Paint.Style.FILL }
                            val margin = (minOf(w, h) * 0.06f).coerceAtLeast(24f)
                            canvas.drawRect(0f, 0f, w.toFloat(), margin, barPaint)
                            canvas.drawRect(0f, h - margin, w.toFloat(), h.toFloat(), barPaint)
                        }
                        if (stampText.isNotBlank()) {
                            val stampBg = Paint().apply { color = Color.argb(210, 15, 23, 42) }
                            val stampFg = Paint().apply {
                                color = Color.WHITE
                                textSize = (w * 0.025f).coerceIn(11f, 20f)
                                isAntiAlias = true
                            }
                            canvas.drawRect(18f, h - 42f, w - 18f, h - 14f, stampBg)
                            canvas.drawText(stampText.take(72), 26f, h - 23f, stampFg)
                        }
                        outDoc.finishPage(outPage)
                    }
                }
            }
            val baos = ByteArrayOutputStream()
            outDoc.writeTo(baos)
            outDoc.close()
            val outBytes = baos.toByteArray()
            val export = QuickToolsEngine.saveBytesToDownloads(
                context = context,
                bytes = outBytes,
                title = "Nexora_PDF_${modeLabel.replace(" ", "_")}",
                extension = "pdf",
                mimeType = "application/pdf"
            ).getOrThrow()
            val rcpt = NexoraToolsCoreEngine.createReceipt(
                toolName = "PDF: $modeLabel",
                consoleId = ToolConsoleId.PDF.id,
                inputBytes = inputBytes,
                outputBytes = outBytes,
                inputSummary = "${inputBytes.size / 1024} KB PDF",
                outputSummary = "${export.fileName} (${outBytes.size / 1024} KB)",
                processingMs = System.currentTimeMillis() - started
            )
            export to rcpt
        }
    }

    /**
     * Full 12-mode on-device image processor with live quality slider, format picker,
     * EXIF stripping, custom resize, blur, watermark/annotation, and template size packs.
     */
    suspend fun processImageLocally(
        context: Context,
        uri: Uri,
        modeIndex: Int,
        modeName: String,
        qualityPercent: Int,
        formatCode: String, // "JPG", "PNG", "WEBP"
        targetWidthPx: Int = 1080,
        annotationText: String = "",
        templatePackIndex: Int = 0
    ): Result<LocalImageProcessOutcome> = withContext(Dispatchers.IO) {
        runCatching {
            val started = System.currentTimeMillis()
            val raw = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                ?: error("Cannot read image.")
            val decoded = BitmapFactory.decodeByteArray(raw, 0, raw.size)
                ?: error("Unsupported image format.")
            var bmp = decoded

            bmp = when (modeIndex) {
                1 -> { // Resize
                    val tw = targetWidthPx.coerceIn(128, 4096)
                    val th = (bmp.height * (tw.toFloat() / bmp.width.coerceAtLeast(1))).toInt().coerceAtLeast(1)
                    Bitmap.createScaledBitmap(bmp, tw, th, true)
                }
                2, 9 -> { // Crop / Social Safe Crop (1:1 centered)
                    val side = minOf(bmp.width, bmp.height)
                    Bitmap.createBitmap(bmp, (bmp.width - side) / 2, (bmp.height - side) / 2, side, side)
                }
                5 -> { // Face & Detail Privacy Blur
                    val tiny = Bitmap.createScaledBitmap(bmp, (bmp.width / 18).coerceAtLeast(12), (bmp.height / 18).coerceAtLeast(12), true)
                    Bitmap.createScaledBitmap(tiny, bmp.width, bmp.height, true)
                }
                6 -> { // Annotate
                    val copy = bmp.copy(Bitmap.Config.ARGB_8888, true)
                    val canvas = Canvas(copy)
                    val bg = Paint().apply { color = Color.argb(185, 11, 17, 32) }
                    val fg = Paint().apply {
                        color = Color.CYAN
                        textSize = (copy.width * 0.045f).coerceIn(22f, 64f)
                        isAntiAlias = true
                        isFakeBoldText = true
                    }
                    val barH = fg.textSize + 32f
                    canvas.drawRect(0f, copy.height - barH, copy.width.toFloat(), copy.height.toFloat(), bg)
                    canvas.drawText(annotationText.ifBlank { "Nexora Tools • Verified Local" }, 24f, copy.height - 18f, fg)
                    copy
                }
                8 -> { // Watermark Cleaner (crops bottom 8% strip cleanly)
                    val keepH = (bmp.height * 0.92f).toInt().coerceAtLeast(64)
                    Bitmap.createBitmap(bmp, 0, 0, bmp.width, keepH)
                }
                10 -> { // Favicon / App Icon 512x512
                    val side = minOf(bmp.width, bmp.height)
                    val sq = Bitmap.createBitmap(bmp, (bmp.width - side) / 2, (bmp.height - side) / 2, side, side)
                    Bitmap.createScaledBitmap(sq, 512, 512, true)
                }
                11 -> { // Template Size Packs (0=IG 1080x1080, 1=YT 1280x720, 2=LinkedIn 1200x627, 3=Passport 600x600)
                    val (tw, th) = when (templatePackIndex) {
                        1 -> 1280 to 720
                        2 -> 1200 to 627
                        3 -> 600 to 600
                        else -> 1080 to 1080
                    }
                    Bitmap.createScaledBitmap(bmp, tw, th, true)
                }
                else -> { // Compress / Format Converter / EXIF Stripper / BG Matte (fresh bitmap strips all EXIF/GPS)
                    val clean = Bitmap.createBitmap(bmp.width, bmp.height, Bitmap.Config.ARGB_8888)
                    val c = Canvas(clean)
                    c.drawColor(Color.WHITE)
                    c.drawBitmap(bmp, 0f, 0f, null)
                    clean
                }
            }

            val baos = ByteArrayOutputStream()
            val (ext, mime) = when (formatCode.uppercase()) {
                "PNG" -> {
                    bmp.compress(Bitmap.CompressFormat.PNG, 100, baos)
                    "png" to "image/png"
                }
                "WEBP" -> {
                    @Suppress("DEPRECATION")
                    val fmt = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                        Bitmap.CompressFormat.WEBP_LOSSY
                    } else {
                        Bitmap.CompressFormat.WEBP
                    }
                    bmp.compress(fmt, qualityPercent.coerceIn(10, 100), baos)
                    "webp" to "image/webp"
                }
                else -> {
                    bmp.compress(Bitmap.CompressFormat.JPEG, qualityPercent.coerceIn(10, 100), baos)
                    "jpg" to "image/jpeg"
                }
            }
            val outBytes = baos.toByteArray()
            val exp = QuickToolsEngine.saveBytesToDownloads(
                context = context,
                bytes = outBytes,
                title = "Nexora_Img_${modeName.replace(" ", "_")}",
                extension = ext,
                mimeType = mime
            ).getOrThrow()
            val rcpt = NexoraToolsCoreEngine.createReceipt(
                toolName = "Images: $modeName ($formatCode ${qualityPercent}%)",
                consoleId = ToolConsoleId.IMAGES.id,
                inputBytes = raw,
                outputBytes = outBytes,
                inputSummary = "${raw.size / 1024} KB",
                outputSummary = "${outBytes.size / 1024} KB (${bmp.width}×${bmp.height})",
                processingMs = System.currentTimeMillis() - started
            )
            LocalImageProcessOutcome(bmp, raw.size, outBytes.size, exp, rcpt)
        }
    }

    /**
     * Real multi-file on-device ZIP bundler using ZipOutputStream.
     */
    suspend fun compressFilesToZipLocally(
        context: Context,
        uris: List<Uri>,
        archiveTitle: String
    ): Result<LocalZipBuildOutcome> = withContext(Dispatchers.IO) {
        runCatching {
            val started = System.currentTimeMillis()
            if (uris.isEmpty()) error("Select at least one file to compress.")
            val entries = mutableListOf<Pair<String, ByteArray>>()
            val inputConcat = ByteArrayOutputStream()
            var totalIn = 0
            uris.forEachIndexed { idx, uri ->
                val name = QuickToolsEngine.getDisplayNameForUri(context, uri).ifBlank { "item_${idx + 1}" }
                val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() } ?: ByteArray(0)
                totalIn += bytes.size
                inputConcat.write(bytes)
                entries.add(name to bytes)
            }
            val zipBytes = buildZipBytes(entries)
            val exp = QuickToolsEngine.saveBytesToDownloads(
                context = context,
                bytes = zipBytes,
                title = archiveTitle.ifBlank { "Nexora_Batch" },
                extension = "zip",
                mimeType = "application/zip"
            ).getOrThrow()
            val rcpt = NexoraToolsCoreEngine.createReceipt(
                toolName = "Files: Batch ZIP (${entries.size} files)",
                consoleId = ToolConsoleId.FILES_BATCH.id,
                inputBytes = inputConcat.toByteArray(),
                outputBytes = zipBytes,
                inputSummary = "${entries.size} files (${totalIn / 1024} KB)",
                outputSummary = "${exp.fileName} (${zipBytes.size / 1024} KB)",
                processingMs = System.currentTimeMillis() - started
            )
            LocalZipBuildOutcome(entries.size, totalIn, zipBytes.size, exp, rcpt)
        }
    }
}
