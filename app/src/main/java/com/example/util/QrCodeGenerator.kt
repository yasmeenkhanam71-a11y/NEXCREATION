package com.example.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

/**
 * Pure-Kotlin ISO/IEC 18004 QR Code encoder (Byte mode, ECC Level M, Versions 1..10)
 * producing 100% genuine scannable QR codes for UPI / banking apps plus custom
 * merchant scanner image persistence.
 */
object QrCodeGenerator {

    enum class QrTheme(val fgColor: Int, val bgColor: Int, val label: String) {
        NEXORA_SCANNER(Color.BLACK, Color.WHITE, "Nexora Scanner"),
        MERCHANT_SCANNER(Color.BLACK, Color.WHITE, "Merchant UPI"),
        FUTURISTIC_GOLD(Color.rgb(212, 175, 55), Color.rgb(15, 23, 42), "Futuristic Gold"),
        CYBER_CYAN(Color.rgb(6, 182, 212), Color.rgb(10, 15, 30), "Cyber Cyan"),
        MATRIX_GREEN(Color.rgb(34, 197, 94), Color.rgb(10, 25, 15), "Matrix Green"),
        ROYAL_PURPLE(Color.rgb(168, 85, 247), Color.rgb(20, 10, 35), "Royal Purple"),
        CLASSIC_DARK(Color.rgb(255, 255, 255), Color.rgb(24, 24, 27), "Classic Dark"),
        CLEAN_LIGHT(Color.rgb(15, 23, 42), Color.rgb(255, 255, 255), "Clean Light")
    }

    private const val CUSTOM_SCANNER_FILENAME = "nexora_merchant_qr_scanner.png"

    fun loadCustomMerchantScanner(context: Context): Bitmap? {
        return try {
            val file = File(context.filesDir, CUSTOM_SCANNER_FILENAME)
            if (file.exists() && file.length() > 0L) {
                BitmapFactory.decodeFile(file.absolutePath)
            } else {
                null
            }
        } catch (_: Throwable) {
            null
        }
    }

    fun hasCustomMerchantScanner(context: Context): Boolean {
        val file = File(context.filesDir, CUSTOM_SCANNER_FILENAME)
        return file.exists() && file.length() > 0L
    }

    suspend fun saveCustomMerchantScannerFromUri(context: Context, uri: Uri): Bitmap? =
        withContext(Dispatchers.IO) {
            try {
                val raw = context.contentResolver.openInputStream(uri)?.use { stream ->
                    BitmapFactory.decodeStream(stream)
                } ?: return@withContext null

                val maxSide = 1024
                val scaled = if (raw.width > maxSide || raw.height > maxSide) {
                    val ratio = maxSide.toFloat() / maxOf(raw.width, raw.height).toFloat()
                    Bitmap.createScaledBitmap(
                        raw,
                        (raw.width * ratio).toInt().coerceAtLeast(1),
                        (raw.height * ratio).toInt().coerceAtLeast(1),
                        true
                    )
                } else {
                    raw
                }

                val outFile = File(context.filesDir, CUSTOM_SCANNER_FILENAME)
                FileOutputStream(outFile).use { fos ->
                    scaled.compress(Bitmap.CompressFormat.PNG, 100, fos)
                }
                scaled
            } catch (_: Throwable) {
                null
            }
        }

    fun clearCustomMerchantScanner(context: Context) {
        try {
            val file = File(context.filesDir, CUSTOM_SCANNER_FILENAME)
            if (file.exists()) file.delete()
        } catch (_: Throwable) {
        }
    }

    /**
     * Generates a genuine ISO/IEC 18004 scannable QR Code bitmap (ECC Level M).
     * Both NEXORA_SCANNER and MERCHANT_SCANNER render the exact same crisp pure
     * black-on-white scannable QR modules inside the signature split two-tone
     * rounded payment frame so every UPI app scans it identically.
     */
    fun generateQrBitmap(
        content: String,
        dimension: Int = 800,
        theme: QrTheme = QrTheme.NEXORA_SCANNER,
        centerBadgeText: String? = null
    ): Bitmap {
        val matrix = encodeIsoQrMatrix(content.ifBlank { "upi://pay?pa=7406676937@upi&pn=NEXORA%20AI&cu=INR" })
        val size = matrix.size

        val bitmap = Bitmap.createBitmap(dimension, dimension, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        if (theme == QrTheme.NEXORA_SCANNER || theme == QrTheme.MERCHANT_SCANNER) {
            val isNexora = theme == QrTheme.NEXORA_SCANNER
            val outerCorner = dimension * 0.085f
            val borderThickness = dimension * 0.046f

            canvas.drawColor(Color.WHITE)

            // Top half: Nexora Electric Cyan -> Royal Blue (or Classic Merchant Cyan #00B9F1)
            val topPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                if (isNexora) {
                    shader = android.graphics.LinearGradient(
                        0f, 0f, dimension.toFloat(), dimension * 0.5f,
                        intArrayOf(
                            Color.rgb(40, 197, 245),  // Nexora Cyan #28C5F5
                            Color.rgb(71, 120, 255)   // Nexora Electric Blue #4778FF
                        ),
                        null,
                        android.graphics.Shader.TileMode.CLAMP
                    )
                } else {
                    color = Color.rgb(0, 185, 241)
                }
            }
            canvas.save()
            canvas.clipRect(0f, 0f, dimension.toFloat(), dimension * 0.5f)
            canvas.drawRoundRect(
                RectF(0f, 0f, dimension.toFloat(), dimension.toFloat()),
                outerCorner,
                outerCorner,
                topPaint
            )
            canvas.restore()

            // Bottom half: Nexora Deep Navy -> Indigo (or Classic Merchant Navy #002970)
            val bottomPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                if (isNexora) {
                    shader = android.graphics.LinearGradient(
                        0f, dimension * 0.5f, dimension.toFloat(), dimension.toFloat(),
                        intArrayOf(
                            Color.rgb(11, 23, 54),    // Nexora Deep Obsidian Navy #0B1736
                            Color.rgb(30, 58, 138),   // Nexora Royal Navy #1E3A8A
                            Color.rgb(79, 70, 229)    // Subtle Nexora Indigo accent
                        ),
                        null,
                        android.graphics.Shader.TileMode.CLAMP
                    )
                } else {
                    color = Color.rgb(0, 41, 112)
                }
            }
            canvas.save()
            canvas.clipRect(0f, dimension * 0.5f, dimension.toFloat(), dimension.toFloat())
            canvas.drawRoundRect(
                RectF(0f, 0f, dimension.toFloat(), dimension.toFloat()),
                outerCorner,
                outerCorner,
                bottomPaint
            )
            canvas.restore()

            // Crisp white inner rounded card (same high-contrast quiet zone)
            val innerRect = RectF(
                borderThickness,
                borderThickness,
                dimension - borderThickness,
                dimension - borderThickness
            )
            val whitePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE }
            canvas.drawRoundRect(innerRect, outerCorner * 0.72f, outerCorner * 0.72f, whitePaint)

            // Subtle Nexora inner tech accent ring (purely outside the quiet zone)
            if (isNexora) {
                val innerStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    style = Paint.Style.STROKE
                    strokeWidth = dimension * 0.0045f
                    color = Color.argb(75, 40, 197, 245)
                }
                canvas.drawRoundRect(innerRect, outerCorner * 0.72f, outerCorner * 0.72f, innerStroke)
            }

            // Quiet zone + identical crisp square black QR modules for 100% instant camera recognition
            val quietZone = dimension * 0.115f
            val renderSize = dimension - (quietZone * 2f)
            val cell = renderSize / size.toFloat()
            val modulePaint = Paint().apply {
                color = Color.BLACK
                style = Paint.Style.FILL
                isAntiAlias = false
            }
            for (r in 0 until size) {
                for (c in 0 until size) {
                    if (matrix[r][c]) {
                        val left = quietZone + c * cell
                        val top = quietZone + r * cell
                        canvas.drawRect(left, top, left + cell + 0.35f, top + cell + 0.35f, modulePaint)
                    }
                }
            }
            return bitmap
        }

        // Standard themed scannable QR code (clean quiet zone, crisp modules)
        canvas.drawColor(theme.bgColor)
        val quietZone = dimension * 0.09f
        val renderSize = dimension - (quietZone * 2f)
        val cell = renderSize / size.toFloat()
        val modulePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = theme.fgColor
            style = Paint.Style.FILL
        }

        for (r in 0 until size) {
            for (c in 0 until size) {
                if (matrix[r][c]) {
                    val left = quietZone + c * cell
                    val top = quietZone + r * cell
                    canvas.drawRect(left, top, left + cell + 0.25f, top + cell + 0.25f, modulePaint)
                }
            }
        }

        // Subtle tiny badge only when explicitly requested on non-merchant themes (kept well within ECC M recovery)
        if (!centerBadgeText.isNullOrBlank()) {
            val badgeW = dimension * 0.14f
            val badgeH = dimension * 0.075f
            val badgeRect = RectF(
                (dimension - badgeW) / 2f,
                (dimension - badgeH) / 2f,
                (dimension + badgeW) / 2f,
                (dimension + badgeH) / 2f
            )
            val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = theme.bgColor }
            val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = theme.fgColor
                style = Paint.Style.STROKE
                strokeWidth = 3f
            }
            canvas.drawRoundRect(badgeRect, 10f, 10f, bgPaint)
            canvas.drawRoundRect(badgeRect, 10f, 10f, borderPaint)
            val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = theme.fgColor
                textSize = badgeH * 0.48f
                typeface = android.graphics.Typeface.DEFAULT_BOLD
                textAlign = Paint.Align.CENTER
            }
            val textY = badgeRect.centerY() - ((textPaint.descent() + textPaint.ascent()) / 2f)
            canvas.drawText(centerBadgeText.take(6).uppercase(), dimension / 2f, textY, textPaint)
        }

        return bitmap
    }

    suspend fun saveQrCodeToDevice(
        context: Context,
        content: String,
        title: String,
        theme: QrTheme = QrTheme.MERCHANT_SCANNER,
        badge: String? = null
    ): Result<Pair<Uri, String>> = withContext(Dispatchers.IO) {
        val qrBitmap = generateQrBitmap(content = content, theme = theme, centerBadgeText = badge)
        DeviceMediaFileManager.saveImageToDeviceStorage(
            context = context,
            bitmap = qrBitmap,
            title = "QR_$title",
            format = Bitmap.CompressFormat.PNG
        )
    }

    // -------------------------------------------------------------------------
    // Genuine ISO/IEC 18004 QR Code Encoder (Byte Mode, ECC Level M, V1..V10)
    // -------------------------------------------------------------------------

    private data class QrVersionSpec(
        val version: Int,
        val totalCodewords: Int,
        val ecCodewordsPerBlock: Int,
        val blocksGroup1: Int,
        val dataCodewordsGroup1: Int,
        val blocksGroup2: Int,
        val dataCodewordsGroup2: Int,
        val alignmentCenters: IntArray
    ) {
        val dataCapacityBytes: Int
            get() = blocksGroup1 * dataCodewordsGroup1 + blocksGroup2 * dataCodewordsGroup2
    }

    // Exact ISO/IEC 18004 Table 9 parameters for Error Correction Level M (Versions 1..10)
    private val VERSION_SPECS_M = listOf(
        QrVersionSpec(1, 26, 10, 1, 16, 0, 0, intArrayOf()),
        QrVersionSpec(2, 44, 16, 1, 28, 0, 0, intArrayOf(6, 18)),
        QrVersionSpec(3, 70, 26, 1, 44, 0, 0, intArrayOf(6, 22)),
        QrVersionSpec(4, 100, 18, 2, 32, 0, 0, intArrayOf(6, 26)),
        QrVersionSpec(5, 134, 24, 2, 43, 0, 0, intArrayOf(6, 30)),
        QrVersionSpec(6, 172, 16, 4, 27, 0, 0, intArrayOf(6, 34)),
        QrVersionSpec(7, 196, 18, 4, 31, 0, 0, intArrayOf(6, 22, 38)),
        QrVersionSpec(8, 242, 22, 2, 38, 2, 39, intArrayOf(6, 24, 42)),
        QrVersionSpec(9, 292, 22, 3, 36, 2, 37, intArrayOf(6, 26, 46)),
        QrVersionSpec(10, 346, 26, 4, 43, 1, 44, intArrayOf(6, 28, 50))
    )

    // Precomputed GF(256) log/exp tables with primitive polynomial 0x11D
    private val gfExp = IntArray(512)
    private val gfLog = IntArray(256)

    init {
        var x = 1
        for (i in 0 until 255) {
            gfExp[i] = x
            gfLog[x] = i
            x = x shl 1
            if (x >= 256) x = x xor 0x11D
        }
        for (i in 255 until 512) {
            gfExp[i] = gfExp[i - 255]
        }
    }

    private fun gfMul(a: Int, b: Int): Int {
        if (a == 0 || b == 0) return 0
        return gfExp[gfLog[a] + gfLog[b]]
    }

    private fun rsGeneratorPoly(ecCount: Int): IntArray {
        var poly = intArrayOf(1)
        for (i in 0 until ecCount) {
            val next = IntArray(poly.size + 1)
            val factor = gfExp[i]
            for (j in poly.indices) {
                next[j] = next[j] xor poly[j]
                next[j + 1] = next[j + 1] xor gfMul(poly[j], factor)
            }
            poly = next
        }
        return poly
    }

    private fun rsRemainder(data: IntArray, ecCount: Int): IntArray {
        val gen = rsGeneratorPoly(ecCount)
        val rem = IntArray(ecCount)
        for (b in data) {
            val factor = b xor rem[0]
            System.arraycopy(rem, 1, rem, 0, ecCount - 1)
            rem[ecCount - 1] = 0
            if (factor != 0) {
                for (i in 0 until ecCount) {
                    rem[i] = rem[i] xor gfMul(gen[i + 1], factor)
                }
            }
        }
        return rem
    }

    internal fun encodeIsoQrMatrix(text: String): Array<BooleanArray> {
        val rawBytes = text.toByteArray(Charsets.UTF_8)
        val spec = VERSION_SPECS_M.firstOrNull { s ->
            val charCountBits = if (s.version <= 9) 8 else 16
            val neededBits = 4 + charCountBits + rawBytes.size * 8
            neededBits <= s.dataCapacityBytes * 8
        } ?: VERSION_SPECS_M.last()

        val maxPayloadBytes = spec.dataCapacityBytes - if (spec.version <= 9) 2 else 3
        val payload = if (rawBytes.size > maxPayloadBytes) rawBytes.copyOf(maxPayloadBytes) else rawBytes

        // 1. Build bit buffer: Mode 0100 (Byte), length, payload, terminator, pad bytes
        val bits = ArrayList<Boolean>(spec.dataCapacityBytes * 8)
        fun appendBits(value: Int, count: Int) {
            for (i in (count - 1) downTo 0) {
                bits.add(((value ushr i) and 1) != 0)
            }
        }
        appendBits(0b0100, 4) // Byte mode
        appendBits(payload.size, if (spec.version <= 9) 8 else 16)
        for (b in payload) appendBits(b.toInt() and 0xFF, 8)

        val capacityBits = spec.dataCapacityBytes * 8
        val terminatorLen = minOf(4, capacityBits - bits.size)
        repeat(terminatorLen) { bits.add(false) }
        while (bits.size % 8 != 0) bits.add(false)

        val padBytes = intArrayOf(0xEC, 0x11)
        var padIdx = 0
        while (bits.size < capacityBits) {
            appendBits(padBytes[padIdx % 2], 8)
            padIdx++
        }

        val dataCodewords = IntArray(spec.dataCapacityBytes) { idx ->
            var v = 0
            for (b in 0 until 8) {
                v = (v shl 1) or if (bits[idx * 8 + b]) 1 else 0
            }
            v
        }

        // 2. Split into blocks & compute Reed-Solomon EC codewords
        val dataBlocks = ArrayList<IntArray>()
        val ecBlocks = ArrayList<IntArray>()
        var offset = 0
        repeat(spec.blocksGroup1) {
            val block = dataCodewords.copyOfRange(offset, offset + spec.dataCodewordsGroup1)
            offset += spec.dataCodewordsGroup1
            dataBlocks.add(block)
            ecBlocks.add(rsRemainder(block, spec.ecCodewordsPerBlock))
        }
        repeat(spec.blocksGroup2) {
            val block = dataCodewords.copyOfRange(offset, offset + spec.dataCodewordsGroup2)
            offset += spec.dataCodewordsGroup2
            dataBlocks.add(block)
            ecBlocks.add(rsRemainder(block, spec.ecCodewordsPerBlock))
        }

        // 3. Interleave data and EC codewords
        val finalCodewords = ArrayList<Int>(spec.totalCodewords)
        val maxDataLen = maxOf(spec.dataCodewordsGroup1, spec.dataCodewordsGroup2)
        for (i in 0 until maxDataLen) {
            for (block in dataBlocks) {
                if (i < block.size) finalCodewords.add(block[i])
            }
        }
        for (i in 0 until spec.ecCodewordsPerBlock) {
            for (ec in ecBlocks) {
                finalCodewords.add(ec[i])
            }
        }

        // 4. Construct module matrix & place function patterns
        val size = spec.version * 4 + 17
        val modules = Array(size) { BooleanArray(size) }
        val isFunction = Array(size) { BooleanArray(size) }

        fun setFunc(r: Int, c: Int, dark: Boolean) {
            if (r in 0 until size && c in 0 until size) {
                modules[r][c] = dark
                isFunction[r][c] = true
            }
        }

        // Finder patterns + separators
        fun placeFinder(topR: Int, topC: Int) {
            for (dr in -1..7) {
                for (dc in -1..7) {
                    val r = topR + dr
                    val c = topC + dc
                    if (r !in 0 until size || c !in 0 until size) continue
                    val dark = dr in 0..6 && dc in 0..6 && (
                        dr == 0 || dr == 6 || dc == 0 || dc == 6 || (dr in 2..4 && dc in 2..4)
                        )
                    setFunc(r, c, dark)
                }
            }
        }
        placeFinder(0, 0)
        placeFinder(0, size - 7)
        placeFinder(size - 7, 0)

        // Timing patterns
        for (i in 8 until size - 8) {
            setFunc(6, i, i % 2 == 0)
            setFunc(i, 6, i % 2 == 0)
        }

        // Alignment patterns
        val centers = spec.alignmentCenters
        for (cy in centers) {
            for (cx in centers) {
                val overlapsFinder =
                    (cy <= 8 && cx <= 8) || (cy <= 8 && cx >= size - 9) || (cy >= size - 9 && cx <= 8)
                if (overlapsFinder) continue
                for (dr in -2..2) {
                    for (dc in -2..2) {
                        val dark = maxOf(kotlin.math.abs(dr), kotlin.math.abs(dc)) != 1
                        setFunc(cy + dr, cx + dc, dark)
                    }
                }
            }
        }

        // Dark module
        setFunc(size - 8, 8, true)

        // Reserve format info strips
        for (i in 0..8) {
            if (i != 6) {
                setFunc(8, i, false)
                setFunc(i, 8, false)
            }
        }
        for (i in 0 until 8) setFunc(8, size - 1 - i, false)
        for (i in 0 until 7) setFunc(size - 1 - i, 8, false)

        // Version info blocks (Version >= 7)
        if (spec.version >= 7) {
            var rem = spec.version
            repeat(12) { rem = (rem shl 1) xor ((rem ushr 11) * 0x1F25) }
            val vBits = (spec.version shl 12) or rem
            for (i in 0 until 18) {
                val bit = ((vBits ushr i) and 1) != 0
                val a = size - 11 + (i % 3)
                val b = i / 3
                setFunc(a, b, bit)
                setFunc(b, a, bit)
            }
        }

        // 5. Place interleaved data + EC bits in zigzag columns
        var bitIdx = 0
        val totalBits = finalCodewords.size * 8
        var col = size - 1
        var upward = true
        while (col > 0) {
            if (col == 6) col-- // Skip vertical timing strip
            val rows = if (upward) (size - 1 downTo 0) else (0 until size)
            for (r in rows) {
                for (dc in 0..1) {
                    val c = col - dc
                    if (!isFunction[r][c]) {
                        val dark = if (bitIdx < totalBits) {
                            val cw = finalCodewords[bitIdx ushr 3]
                            ((cw ushr (7 - (bitIdx and 7))) and 1) != 0
                        } else {
                            false
                        }
                        modules[r][c] = dark
                        bitIdx++
                    }
                }
            }
            col -= 2
            upward = !upward
        }

        // 6. Apply best mask pattern (0..7) minimizing penalty
        fun applyMask(mask: Int): Array<BooleanArray> {
            val out = Array(size) { r -> modules[r].clone() }
            for (r in 0 until size) {
                for (c in 0 until size) {
                    if (isFunction[r][c]) continue
                    val invert = when (mask) {
                        0 -> (r + c) % 2 == 0
                        1 -> r % 2 == 0
                        2 -> c % 3 == 0
                        3 -> (r + c) % 3 == 0
                        4 -> ((r / 2) + (c / 3)) % 2 == 0
                        5 -> ((r * c) % 2) + ((r * c) % 3) == 0
                        6 -> (((r * c) % 2) + ((r * c) % 3)) % 2 == 0
                        else -> (((r + c) % 2) + ((r * c) % 3)) % 2 == 0
                    }
                    if (invert) out[r][c] = !out[r][c]
                }
            }
            // Write 15-bit BCH format info for ECC Level M (00) + mask (3 bits)
            val data = (0b00 shl 3) or mask
            var rem = data
            repeat(10) { rem = (rem shl 1) xor ((rem ushr 9) * 0x537) }
            val fmtBits = ((data shl 10) or rem) xor 0x5412

            for (i in 0..5) out[i][8] = ((fmtBits ushr i) and 1) != 0
            out[7][8] = ((fmtBits ushr 6) and 1) != 0
            out[8][8] = ((fmtBits ushr 7) and 1) != 0
            out[8][7] = ((fmtBits ushr 8) and 1) != 0
            for (i in 9..14) out[8][14 - i] = ((fmtBits ushr i) and 1) != 0

            for (i in 0..7) out[8][size - 1 - i] = ((fmtBits ushr i) and 1) != 0
            for (i in 8..14) out[size - 15 + i][8] = ((fmtBits ushr i) and 1) != 0
            out[size - 8][8] = true
            return out
        }

        fun penalty(m: Array<BooleanArray>): Int {
            var score = 0
            for (r in 0 until size) {
                var run = 1
                for (c in 1 until size) {
                    if (m[r][c] == m[r][c - 1]) run++ else {
                        if (run >= 5) score += run - 2
                        run = 1
                    }
                }
                if (run >= 5) score += run - 2
            }
            for (c in 0 until size) {
                var run = 1
                for (r in 1 until size) {
                    if (m[r][c] == m[r - 1][c]) run++ else {
                        if (run >= 5) score += run - 2
                        run = 1
                    }
                }
                if (run >= 5) score += run - 2
            }
            for (r in 0 until size - 1) {
                for (c in 0 until size - 1) {
                    val v = m[r][c]
                    if (v == m[r][c + 1] && v == m[r + 1][c] && v == m[r + 1][c + 1]) score += 3
                }
            }
            return score
        }

        var bestMatrix = applyMask(0)
        var bestPenalty = penalty(bestMatrix)
        for (mask in 1..7) {
            val cand = applyMask(mask)
            val p = penalty(cand)
            if (p < bestPenalty) {
                bestPenalty = p
                bestMatrix = cand
            }
        }
        return bestMatrix
    }
}
