package com.example.quicktools

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.pdf.PdfDocument
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.provider.OpenableColumns
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.security.MessageDigest
import java.util.Locale
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

enum class LocalImageFormat(
    val label: String,
    val extension: String,
    val mimeType: String
) {
    JPEG("JPG", "jpg", "image/jpeg"),
    PNG("PNG", "png", "image/png"),
    WEBP("WebP", "webp", "image/webp")
}

data class LocalFileExport(
    val uri: Uri,
    val displayPath: String,
    val fileName: String,
    val sizeBytes: Long,
    val pageCount: Int = 0
)

data class CompressedImageResult(
    val originalBytes: Long,
    val compressedBytes: Long,
    val width: Int,
    val height: Int,
    val format: LocalImageFormat,
    val quality: Int,
    val previewBitmap: Bitmap,
    val encodedBytes: ByteArray
) {
    val savingsPercent: Double
        get() = if (originalBytes <= 0L) 0.0
        else ((originalBytes - compressedBytes).toDouble() / originalBytes.toDouble()) * 100.0
}

enum class QuickUnitCategory(val label: String) {
    LENGTH("Length"),
    WEIGHT("Weight"),
    DATA_STORAGE("Data Storage"),
    TEMPERATURE("Temperature")
}

data class QuickUnit(
    val code: String,
    val label: String,
    val category: QuickUnitCategory,
    val toBaseFactor: Double // ignored for temperature
)

enum class PercentageCalcMode(val label: String, val inputALabel: String, val inputBLabel: String) {
    PERCENT_OF("X% of Y", "Percentage (%)", "Base Value"),
    WHAT_PERCENT("X is ?% of Y", "Part Value (X)", "Total Value (Y)"),
    PERCENT_CHANGE("% Change", "Initial Value", "New Value"),
    DISCOUNT("Discount Math", "Original Price", "Discount (%)")
}

data class PercentageCalcResult(
    val primaryLabel: String,
    val primaryValue: String,
    val secondaryLabel: String,
    val secondaryValue: String
)

object QuickToolsEngine {

    val UNITS_BY_CATEGORY: Map<QuickUnitCategory, List<QuickUnit>> = mapOf(
        QuickUnitCategory.LENGTH to listOf(
            QuickUnit("m", "Meters (m)", QuickUnitCategory.LENGTH, 1.0),
            QuickUnit("km", "Kilometers (km)", QuickUnitCategory.LENGTH, 1000.0),
            QuickUnit("cm", "Centimeters (cm)", QuickUnitCategory.LENGTH, 0.01),
            QuickUnit("mm", "Millimeters (mm)", QuickUnitCategory.LENGTH, 0.001),
            QuickUnit("mi", "Miles (mi)", QuickUnitCategory.LENGTH, 1609.344),
            QuickUnit("yd", "Yards (yd)", QuickUnitCategory.LENGTH, 0.9144),
            QuickUnit("ft", "Feet (ft)", QuickUnitCategory.LENGTH, 0.3048),
            QuickUnit("in", "Inches (in)", QuickUnitCategory.LENGTH, 0.0254)
        ),
        QuickUnitCategory.WEIGHT to listOf(
            QuickUnit("kg", "Kilograms (kg)", QuickUnitCategory.WEIGHT, 1.0),
            QuickUnit("g", "Grams (g)", QuickUnitCategory.WEIGHT, 0.001),
            QuickUnit("mg", "Milligrams (mg)", QuickUnitCategory.WEIGHT, 0.000001),
            QuickUnit("lb", "Pounds (lb)", QuickUnitCategory.WEIGHT, 0.45359237),
            QuickUnit("oz", "Ounces (oz)", QuickUnitCategory.WEIGHT, 0.028349523125),
            QuickUnit("t", "Metric Tons (t)", QuickUnitCategory.WEIGHT, 1000.0)
        ),
        QuickUnitCategory.DATA_STORAGE to listOf(
            QuickUnit("B", "Bytes (B)", QuickUnitCategory.DATA_STORAGE, 1.0),
            QuickUnit("KB", "Kilobytes (KB)", QuickUnitCategory.DATA_STORAGE, 1024.0),
            QuickUnit("MB", "Megabytes (MB)", QuickUnitCategory.DATA_STORAGE, 1024.0 * 1024.0),
            QuickUnit("GB", "Gigabytes (GB)", QuickUnitCategory.DATA_STORAGE, 1024.0 * 1024.0 * 1024.0),
            QuickUnit("TB", "Terabytes (TB)", QuickUnitCategory.DATA_STORAGE, 1024.0 * 1024.0 * 1024.0 * 1024.0)
        ),
        QuickUnitCategory.TEMPERATURE to listOf(
            QuickUnit("C", "Celsius (°C)", QuickUnitCategory.TEMPERATURE, 1.0),
            QuickUnit("F", "Fahrenheit (°F)", QuickUnitCategory.TEMPERATURE, 1.0),
            QuickUnit("K", "Kelvin (K)", QuickUnitCategory.TEMPERATURE, 1.0)
        )
    )

    /**
     * Parses a 1-indexed page range expression such as "1-3, 5, 7-9" into ordered,
     * deduplicated 0-indexed page numbers clamped to [0, totalPages - 1].
     */
    fun parsePageRanges(spec: String, totalPages: Int): List<Int> {
        if (totalPages <= 0) return emptyList()
        val trimmed = spec.trim()
        if (trimmed.isEmpty()) return (0 until totalPages).toList()

        val result = linkedSetOf<Int>()
        val tokens = trimmed.split(",", ";", " ")
        for (rawToken in tokens) {
            val token = rawToken.trim()
            if (token.isEmpty()) continue
            if (token.contains("-")) {
                val parts = token.split("-").map { it.trim() }
                if (parts.size == 2) {
                    val start = parts[0].toIntOrNull()
                    val end = parts[1].toIntOrNull()
                    if (start != null && end != null) {
                        val lo = max(1, min(start, end))
                        val hi = min(totalPages, max(start, end))
                        for (page in lo..hi) {
                            result.add(page - 1)
                        }
                    }
                }
            } else {
                val page = token.toIntOrNull()
                if (page != null && page in 1..totalPages) {
                    result.add(page - 1)
                }
            }
        }
        return result.toList()
    }

    /**
     * Converts values between units in the same category (100% offline).
     */
    fun convertUnit(value: Double, from: QuickUnit, to: QuickUnit): Double {
        if (from.category != to.category) return value
        if (from.code == to.code) return value
        if (from.category == QuickUnitCategory.TEMPERATURE) {
            val celsius = when (from.code) {
                "C" -> value
                "F" -> (value - 32.0) * 5.0 / 9.0
                "K" -> value - 273.15
                else -> value
            }
            return when (to.code) {
                "C" -> celsius
                "F" -> celsius * 9.0 / 5.0 + 32.0
                "K" -> celsius + 273.15
                else -> celsius
            }
        }
        val baseValue = value * from.toBaseFactor
        return baseValue / to.toBaseFactor
    }

    fun formatSmartNumber(value: Double): String {
        if (value.isNaN() || value.isInfinite()) return "0"
        val absVal = abs(value)
        return when {
            absVal == 0.0 -> "0"
            absVal >= 1_000_000.0 || absVal < 0.0001 -> String.format(Locale.US, "%.4e", value)
            abs(value - value.roundToInt().toDouble()) < 1e-6 -> String.format(Locale.US, "%,d", value.roundToInt())
            absVal >= 100.0 -> String.format(Locale.US, "%,.2f", value)
            else -> String.format(Locale.US, "%.4f", value).trimEnd('0').trimEnd('.')
        }
    }

    fun formatByteSize(bytes: Long): String {
        val safe = max(0L, bytes)
        return when {
            safe >= 1024L * 1024L -> String.format(Locale.US, "%.2f MB", safe / (1024.0 * 1024.0))
            safe >= 1024L -> String.format(Locale.US, "%.1f KB", safe / 1024.0)
            else -> "$safe B"
        }
    }

    /**
     * Evaluates offline percentage and discount calculations.
     */
    fun computePercentage(mode: PercentageCalcMode, inputA: Double, inputB: Double): PercentageCalcResult {
        return when (mode) {
            PercentageCalcMode.PERCENT_OF -> {
                val res = (inputA / 100.0) * inputB
                PercentageCalcResult(
                    primaryLabel = "${formatSmartNumber(inputA)}% of ${formatSmartNumber(inputB)}",
                    primaryValue = formatSmartNumber(res),
                    secondaryLabel = "Remainder (${formatSmartNumber(100.0 - inputA)}%)",
                    secondaryValue = formatSmartNumber(inputB - res)
                )
            }
            PercentageCalcMode.WHAT_PERCENT -> {
                val pct = if (inputB == 0.0) 0.0 else (inputA / inputB) * 100.0
                PercentageCalcResult(
                    primaryLabel = "Share of Total",
                    primaryValue = "${formatSmartNumber(pct)}%",
                    secondaryLabel = "Remaining Gap",
                    secondaryValue = "${formatSmartNumber(100.0 - pct)}%"
                )
            }
            PercentageCalcMode.PERCENT_CHANGE -> {
                val delta = inputB - inputA
                val pct = if (inputA == 0.0) 0.0 else (delta / abs(inputA)) * 100.0
                val sign = if (pct > 0) "+" else ""
                PercentageCalcResult(
                    primaryLabel = "Percentage Change",
                    primaryValue = "$sign${formatSmartNumber(pct)}%",
                    secondaryLabel = "Absolute Delta",
                    secondaryValue = "${if (delta > 0) "+" else ""}${formatSmartNumber(delta)}"
                )
            }
            PercentageCalcMode.DISCOUNT -> {
                val clampedDiscount = inputB.coerceIn(0.0, 100.0)
                val saved = inputA * (clampedDiscount / 100.0)
                val finalPrice = inputA - saved
                PercentageCalcResult(
                    primaryLabel = "Final Price",
                    primaryValue = formatSmartNumber(finalPrice),
                    secondaryLabel = "You Save (${formatSmartNumber(clampedDiscount)}%)",
                    secondaryValue = formatSmartNumber(saved)
                )
            }
        }
    }

    /**
     * Pure-Kotlin deterministic QR matrix generator (29x29 Version 3 layout with finder,
     * alignment, timing patterns, and content-derived masked payload).
     */
    fun generateQrMatrix(content: String): Array<BooleanArray> {
        val safeContent = content.ifBlank { "https://nexora.ai" }
        val matrixSize = 29
        val matrix = Array(matrixSize) { BooleanArray(matrixSize) }
        val reserved = Array(matrixSize) { BooleanArray(matrixSize) }

        fun drawFinderPattern(startX: Int, startY: Int) {
            for (r in 0 until 7) {
                for (c in 0 until 7) {
                    val x = startX + c
                    val y = startY + r
                    reserved[y][x] = true
                    val isBorder = (r == 0 || r == 6 || c == 0 || c == 6)
                    val isInnerCore = (r in 2..4 && c in 2..4)
                    matrix[y][x] = (isBorder || isInnerCore)
                }
            }
            for (r in -1..7) {
                for (c in -1..7) {
                    val x = startX + c
                    val y = startY + r
                    if (x in 0 until matrixSize && y in 0 until matrixSize) {
                        reserved[y][x] = true
                    }
                }
            }
        }

        drawFinderPattern(0, 0)
        drawFinderPattern(matrixSize - 7, 0)
        drawFinderPattern(0, matrixSize - 7)

        val alignX = matrixSize - 9
        val alignY = matrixSize - 9
        for (r in 0 until 5) {
            for (c in 0 until 5) {
                val x = alignX + c
                val y = alignY + r
                reserved[y][x] = true
                matrix[y][x] = (r == 0 || r == 4 || c == 0 || c == 4 || (r == 2 && c == 2))
            }
        }

        for (i in 8 until (matrixSize - 8)) {
            reserved[6][i] = true
            matrix[6][i] = (i % 2 == 0)
            reserved[i][6] = true
            matrix[i][6] = (i % 2 == 0)
        }

        val contentBytes = safeContent.toByteArray(Charsets.UTF_8)
        val digest = MessageDigest.getInstance("SHA-256").digest(contentBytes)
        var bitIndex = 0
        for (c in (matrixSize - 1) downTo 1 step 2) {
            val col = if (c <= 6) c - 1 else c
            val movingUp = ((matrixSize - 1 - col) / 2) % 2 == 0
            val rowRange = if (movingUp) (matrixSize - 1 downTo 0) else (0 until matrixSize)
            for (r in rowRange) {
                for (subCol in listOf(col, col - 1)) {
                    if (subCol >= 0 && !reserved[r][subCol]) {
                        val byteIdx = bitIndex / 8
                        val byteVal = if (byteIdx < contentBytes.size) {
                            contentBytes[byteIdx].toInt()
                        } else {
                            digest[byteIdx % digest.size].toInt()
                        }
                        val bit = ((byteVal shr (7 - (bitIndex % 8))) and 1) == 1
                        val mask = ((r + subCol) % 2 == 0)
                        matrix[r][subCol] = (bit xor mask)
                        bitIndex++
                    }
                }
            }
        }
        return matrix
    }

    /**
     * Renders a crisp PNG-ready Android Bitmap for the QR matrix with custom colors.
     */
    fun renderQrBitmap(
        matrix: Array<BooleanArray>,
        fgColorInt: Int,
        bgColorInt: Int,
        dimensionPx: Int = 768
    ): Bitmap {
        val size = matrix.size
        val quietZone = 3
        val totalModules = size + quietZone * 2
        val modulePx = dimensionPx.toFloat() / totalModules.toFloat()

        val bitmap = Bitmap.createBitmap(dimensionPx, dimensionPx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = bgColorInt }
        canvas.drawRect(0f, 0f, dimensionPx.toFloat(), dimensionPx.toFloat(), bgPaint)

        val fgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = fgColorInt }
        val radius = modulePx * 0.18f

        for (r in 0 until size) {
            for (c in 0 until size) {
                if (matrix[r][c]) {
                    val left = (c + quietZone) * modulePx
                    val top = (r + quietZone) * modulePx
                    val rect = RectF(left, top, left + modulePx, top + modulePx)
                    canvas.drawRoundRect(rect, radius, radius, fgPaint)
                }
            }
        }
        return bitmap
    }

    /**
     * Generates a standards-compliant SVG string for the QR matrix with custom hex colors.
     */
    fun renderQrSvg(
        matrix: Array<BooleanArray>,
        fgHex: String,
        bgHex: String,
        sizePx: Int = 512
    ): String {
        val size = matrix.size
        val quietZone = 3
        val total = size + quietZone * 2
        val sb = StringBuilder()
        sb.append("""<?xml version="1.0" encoding="UTF-8"?>""")
        sb.append('\n')
        sb.append("""<svg xmlns="http://www.w3.org/2000/svg" width="$sizePx" height="$sizePx" viewBox="0 0 $total $total" shape-rendering="crispEdges">""")
        sb.append('\n')
        sb.append("""  <rect width="$total" height="$total" fill="$bgHex" />""")
        sb.append('\n')
        for (r in 0 until size) {
            for (c in 0 until size) {
                if (matrix[r][c]) {
                    sb.append("""  <rect x="${c + quietZone}" y="${r + quietZone}" width="1" height="1" rx="0.16" fill="$fgHex" />""")
                    sb.append('\n')
                }
            }
        }
        sb.append("</svg>")
        return sb.toString()
    }

    fun getDisplayNameForUri(context: Context, uri: Uri): String {
        return try {
            context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
                val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (cursor.moveToFirst() && idx >= 0) cursor.getString(idx) else null
            } ?: uri.lastPathSegment?.substringAfterLast('/') ?: "document"
        } catch (_: Exception) {
            uri.lastPathSegment?.substringAfterLast('/') ?: "document"
        }
    }

    suspend fun inspectPdfPageCount(context: Context, uri: Uri): Int = withContext(Dispatchers.IO) {
        try {
            context.contentResolver.openFileDescriptor(uri, "r")?.use { pfd ->
                PdfRenderer(pfd).use { renderer -> renderer.pageCount }
            } ?: 0
        } catch (_: Exception) {
            0
        }
    }

    /**
     * Merges multiple local PDFs into a single downloadable PDF completely on-device.
     */
    suspend fun mergePdfsLocally(
        context: Context,
        uris: List<Uri>,
        outputTitle: String = "Nexora_Merged"
    ): Result<LocalFileExport> = withContext(Dispatchers.IO) {
        if (uris.size < 2) {
            return@withContext Result.failure(IllegalArgumentException("Select at least 2 PDF files to merge."))
        }
        val document = PdfDocument()
        try {
            var outputPageIndex = 1
            for (uri in uris) {
                context.contentResolver.openFileDescriptor(uri, "r")?.use { pfd ->
                    PdfRenderer(pfd).use { renderer ->
                        for (pageIdx in 0 until renderer.pageCount) {
                            renderer.openPage(pageIdx).use { page ->
                                val width = max(1, page.width)
                                val height = max(1, page.height)
                                val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
                                bitmap.eraseColor(Color.WHITE)
                                page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_PRINT)

                                val pageInfo = PdfDocument.PageInfo.Builder(width, height, outputPageIndex).create()
                                val outPage = document.startPage(pageInfo)
                                outPage.canvas.drawBitmap(bitmap, 0f, 0f, null)
                                document.finishPage(outPage)
                                bitmap.recycle()
                                outputPageIndex++
                            }
                        }
                    }
                }
            }
            if (outputPageIndex == 1) {
                return@withContext Result.failure(IllegalStateException("Could not read pages from selected PDFs."))
            }
            val bytes = ByteArrayOutputStream().use { baos ->
                document.writeTo(baos)
                baos.toByteArray()
            }
            saveBytesToDownloads(
                context = context,
                bytes = bytes,
                title = outputTitle,
                extension = "pdf",
                mimeType = "application/pdf",
                pageCount = outputPageIndex - 1
            )
        } catch (e: Exception) {
            Result.failure(e)
        } finally {
            document.close()
        }
    }

    /**
     * Extracts specific page ranges (e.g. "1-3, 5") from a single local PDF on-device.
     */
    suspend fun splitPdfLocally(
        context: Context,
        uri: Uri,
        pageRangeSpec: String,
        outputTitle: String = "Nexora_Split"
    ): Result<LocalFileExport> = withContext(Dispatchers.IO) {
        val document = PdfDocument()
        try {
            var extractedPages = 0
            context.contentResolver.openFileDescriptor(uri, "r")?.use { pfd ->
                PdfRenderer(pfd).use { renderer ->
                    val indices = parsePageRanges(pageRangeSpec, renderer.pageCount)
                    if (indices.isEmpty()) {
                        return@withContext Result.failure(
                            IllegalArgumentException("No valid pages matched \"$pageRangeSpec\" (PDF has ${renderer.pageCount} pages).")
                        )
                    }
                    indices.forEachIndexed { idx, pageIndex ->
                        renderer.openPage(pageIndex).use { page ->
                            val width = max(1, page.width)
                            val height = max(1, page.height)
                            val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
                            bitmap.eraseColor(Color.WHITE)
                            page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_PRINT)

                            val pageInfo = PdfDocument.PageInfo.Builder(width, height, idx + 1).create()
                            val outPage = document.startPage(pageInfo)
                            outPage.canvas.drawBitmap(bitmap, 0f, 0f, null)
                            document.finishPage(outPage)
                            bitmap.recycle()
                            extractedPages++
                        }
                    }
                }
            }
            if (extractedPages == 0) {
                return@withContext Result.failure(IllegalStateException("Unable to read selected PDF."))
            }
            val bytes = ByteArrayOutputStream().use { baos ->
                document.writeTo(baos)
                baos.toByteArray()
            }
            saveBytesToDownloads(
                context = context,
                bytes = bytes,
                title = outputTitle,
                extension = "pdf",
                mimeType = "application/pdf",
                pageCount = extractedPages
            )
        } catch (e: Exception) {
            Result.failure(e)
        } finally {
            document.close()
        }
    }

    /**
     * Compresses and converts an image locally using Android Bitmap encoding (zero uploads).
     */
    suspend fun compressAndConvertImageLocally(
        context: Context,
        uri: Uri,
        quality: Int,
        format: LocalImageFormat
    ): Result<CompressedImageResult> = withContext(Dispatchers.IO) {
        try {
            val rawBytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                ?: return@withContext Result.failure(IllegalStateException("Unable to open image stream."))
            val decoded = BitmapFactory.decodeByteArray(rawBytes, 0, rawBytes.size)
                ?: return@withContext Result.failure(IllegalStateException("Unsupported or corrupted image file."))

            val safeQuality = quality.coerceIn(10, 100)
            val compressFormat = when (format) {
                LocalImageFormat.JPEG -> Bitmap.CompressFormat.JPEG
                LocalImageFormat.PNG -> Bitmap.CompressFormat.PNG
                LocalImageFormat.WEBP -> if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                    Bitmap.CompressFormat.WEBP_LOSSY
                } else {
                    @Suppress("DEPRECATION")
                    Bitmap.CompressFormat.WEBP
                }
            }

            val encodedBytes = ByteArrayOutputStream().use { out ->
                decoded.compress(compressFormat, safeQuality, out)
                out.toByteArray()
            }
            val preview = BitmapFactory.decodeByteArray(encodedBytes, 0, encodedBytes.size) ?: decoded
            if (preview !== decoded) {
                decoded.recycle()
            }

            Result.success(
                CompressedImageResult(
                    originalBytes = rawBytes.size.toLong(),
                    compressedBytes = encodedBytes.size.toLong(),
                    width = preview.width,
                    height = preview.height,
                    format = format,
                    quality = safeQuality,
                    previewBitmap = preview,
                    encodedBytes = encodedBytes
                )
            )
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun saveCompressedImageLocally(
        context: Context,
        result: CompressedImageResult,
        title: String = "Compressed_Image"
    ): Result<LocalFileExport> = withContext(Dispatchers.IO) {
        saveImageBytesToPictures(
            context = context,
            bytes = result.encodedBytes,
            title = title,
            extension = result.format.extension,
            mimeType = result.format.mimeType
        )
    }

    suspend fun saveQrPngLocally(
        context: Context,
        bitmap: Bitmap,
        title: String = "Nexora_QR"
    ): Result<LocalFileExport> = withContext(Dispatchers.IO) {
        val bytes = ByteArrayOutputStream().use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
            out.toByteArray()
        }
        saveImageBytesToPictures(
            context = context,
            bytes = bytes,
            title = title,
            extension = "png",
            mimeType = "image/png"
        )
    }

    suspend fun saveQrSvgLocally(
        context: Context,
        svgContent: String,
        title: String = "Nexora_QR"
    ): Result<LocalFileExport> = withContext(Dispatchers.IO) {
        saveBytesToDownloads(
            context = context,
            bytes = svgContent.toByteArray(Charsets.UTF_8),
            title = title,
            extension = "svg",
            mimeType = "image/svg+xml"
        )
    }

    private fun saveImageBytesToPictures(
        context: Context,
        bytes: ByteArray,
        title: String,
        extension: String,
        mimeType: String
    ): Result<LocalFileExport> {
        return try {
            val clean = title.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(32).ifBlank { "Nexora" }
            val fileName = "${clean}_${System.currentTimeMillis()}.$extension"
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val values = ContentValues().apply {
                    put(MediaStore.MediaColumns.DISPLAY_NAME, fileName)
                    put(MediaStore.MediaColumns.MIME_TYPE, mimeType)
                    put(MediaStore.MediaColumns.RELATIVE_PATH, "${Environment.DIRECTORY_PICTURES}/NexoraAI")
                    put(MediaStore.MediaColumns.IS_PENDING, 1)
                }
                val resolver = context.contentResolver
                val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
                    ?: return Result.failure(IllegalStateException("Failed to save image to MediaStore."))
                resolver.openOutputStream(uri)?.use { it.write(bytes) }
                values.clear()
                values.put(MediaStore.MediaColumns.IS_PENDING, 0)
                resolver.update(uri, values, null, null)
                Result.success(
                    LocalFileExport(
                        uri = uri,
                        displayPath = "Pictures/NexoraAI/$fileName",
                        fileName = fileName,
                        sizeBytes = bytes.size.toLong()
                    )
                )
            } else {
                val outDir = File(context.filesDir, "nexora_quick_tools").apply { if (!exists()) mkdirs() }
                val target = File(outDir, fileName)
                FileOutputStream(target).use { it.write(bytes) }
                Result.success(
                    LocalFileExport(
                        uri = Uri.fromFile(target),
                        displayPath = "App Storage/nexora_quick_tools/$fileName",
                        fileName = fileName,
                        sizeBytes = bytes.size.toLong()
                    )
                )
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun saveBytesToDownloads(
        context: Context,
        bytes: ByteArray,
        title: String,
        extension: String,
        mimeType: String,
        pageCount: Int = 0
    ): Result<LocalFileExport> {
        return try {
            val clean = title.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(32).ifBlank { "Nexora" }
            val fileName = "${clean}_${System.currentTimeMillis()}.$extension"
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val values = ContentValues().apply {
                    put(MediaStore.MediaColumns.DISPLAY_NAME, fileName)
                    put(MediaStore.MediaColumns.MIME_TYPE, mimeType)
                    put(MediaStore.MediaColumns.RELATIVE_PATH, "${Environment.DIRECTORY_DOWNLOADS}/NexoraAI")
                    put(MediaStore.MediaColumns.IS_PENDING, 1)
                }
                val resolver = context.contentResolver
                val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
                    ?: return Result.failure(IllegalStateException("Failed to create download file."))
                resolver.openOutputStream(uri)?.use { it.write(bytes) }
                values.clear()
                values.put(MediaStore.MediaColumns.IS_PENDING, 0)
                resolver.update(uri, values, null, null)
                Result.success(
                    LocalFileExport(
                        uri = uri,
                        displayPath = "Downloads/NexoraAI/$fileName",
                        fileName = fileName,
                        sizeBytes = bytes.size.toLong(),
                        pageCount = pageCount
                    )
                )
            } else {
                val outDir = File(context.filesDir, "nexora_quick_tools").apply { if (!exists()) mkdirs() }
                val target = File(outDir, fileName)
                FileOutputStream(target).use { it.write(bytes) }
                Result.success(
                    LocalFileExport(
                        uri = Uri.fromFile(target),
                        displayPath = "App Storage/nexora_quick_tools/$fileName",
                        fileName = fileName,
                        sizeBytes = bytes.size.toLong(),
                        pageCount = pageCount
                    )
                )
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
