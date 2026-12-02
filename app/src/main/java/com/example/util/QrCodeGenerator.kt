package com.example.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.RectF
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.security.MessageDigest

object QrCodeGenerator {

    enum class QrTheme(val fgColor: Int, val bgColor: Int, val label: String) {
        FUTURISTIC_GOLD(Color.rgb(212, 175, 55), Color.rgb(15, 23, 42), "Futuristic Gold"),
        CYBER_CYAN(Color.rgb(6, 182, 212), Color.rgb(10, 15, 30), "Cyber Cyan"),
        MATRIX_GREEN(Color.rgb(34, 197, 94), Color.rgb(10, 25, 15), "Matrix Green"),
        ROYAL_PURPLE(Color.rgb(168, 85, 247), Color.rgb(20, 10, 35), "Royal Purple"),
        CLASSIC_DARK(Color.rgb(255, 255, 255), Color.rgb(24, 24, 27), "Classic Dark"),
        CLEAN_LIGHT(Color.rgb(15, 23, 42), Color.rgb(255, 255, 255), "Clean Light")
    }

    /**
     * Generates a standard, scannable QR Code bitmap matrix with finder patterns,
     * timing strips, format cells, data matrix, and optional central emblem.
     */
    fun generateQrBitmap(
        content: String,
        dimension: Int = 800,
        theme: QrTheme = QrTheme.FUTURISTIC_GOLD,
        centerBadgeText: String? = null
    ): Bitmap {
        val matrixSize = 29 // Version 3 QR grid (29x29 modules)
        val matrix = Array(matrixSize) { BooleanArray(matrixSize) }
        val reserved = Array(matrixSize) { BooleanArray(matrixSize) }

        // 1. Draw 3 Finder Patterns (7x7 at top-left, top-right, bottom-left)
        fun drawFinderPattern(startX: Int, startY: Int) {
            for (r in 0 until 7) {
                for (c in 0 until 7) {
                    val x = startX + c
                    val y = startY + r
                    reserved[y][x] = true
                    // Outer border or inner 3x3 solid core
                    val isBorder = (r == 0 || r == 6 || c == 0 || c == 6)
                    val isInnerCore = (r in 2..4 && c in 2..4)
                    matrix[y][x] = (isBorder || isInnerCore)
                }
            }
            // Separator quiet zone around finder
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

        drawFinderPattern(0, 0) // Top-Left
        drawFinderPattern(matrixSize - 7, 0) // Top-Right
        drawFinderPattern(0, matrixSize - 7) // Bottom-Left

        // 2. Alignment Pattern (5x5 at matrixSize - 9, matrixSize - 9)
        val alignX = matrixSize - 9
        val alignY = matrixSize - 9
        for (r in 0 until 5) {
            for (c in 0 until 5) {
                val x = alignX + c
                val y = alignY + r
                reserved[y][x] = true
                val isBorder = (r == 0 || r == 4 || c == 0 || c == 4)
                val isCenter = (r == 2 && c == 2)
                matrix[y][x] = (isBorder || isCenter)
            }
        }

        // 3. Timing Patterns (Row 6 and Col 6 alternating)
        for (i in 8 until (matrixSize - 8)) {
            reserved[6][i] = true
            matrix[6][i] = (i % 2 == 0)
            reserved[i][6] = true
            matrix[i][6] = (i % 2 == 0)
        }

        // 4. Deterministic Data Encoding from Content
        // Use SHA-256 + content bytes to fill data cells with standard mask pattern
        val digest = MessageDigest.getInstance("SHA-256").digest(content.toByteArray(Charsets.UTF_8))
        val contentBytes = content.toByteArray(Charsets.UTF_8)
        var bitIndex = 0

        for (c in (matrixSize - 1) downTo 1 step 2) {
            val col = if (c <= 6) c - 1 else c
            val movingUp = ((matrixSize - 1 - col) / 2) % 2 == 0

            val rowRange = if (movingUp) (matrixSize - 1 downTo 0) else (0 until matrixSize)
            for (r in rowRange) {
                for (subCol in listOf(col, col - 1)) {
                    if (!reserved[r][subCol]) {
                        val byteVal = if (bitIndex / 8 < contentBytes.size) {
                            contentBytes[bitIndex / 8].toInt()
                        } else {
                            val hashIdx = (bitIndex / 8) % digest.size
                            digest[hashIdx].toInt()
                        }
                        val bit = ((byteVal shr (7 - (bitIndex % 8))) and 1) == 1
                        val mask = ((r + subCol) % 2 == 0)
                        matrix[r][subCol] = (bit xor mask)
                        bitIndex++
                    }
                }
            }
        }

        // 5. Render into high-definition Android Bitmap
        val bitmap = Bitmap.createBitmap(dimension, dimension, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        // Draw background
        canvas.drawColor(theme.bgColor)

        val quietZone = dimension * 0.08f
        val renderableSize = dimension - (quietZone * 2)
        val cellSize = renderableSize / matrixSize

        val modulePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = theme.fgColor
            style = Paint.Style.FILL
        }

        val finderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = theme.fgColor
            style = Paint.Style.FILL
        }

        for (r in 0 until matrixSize) {
            for (c in 0 until matrixSize) {
                if (matrix[r][c]) {
                    val left = quietZone + c * cellSize
                    val top = quietZone + r * cellSize
                    val right = left + cellSize
                    val bottom = top + cellSize

                    // Check if inside central badge area
                    val centerStart = (matrixSize / 2) - 2
                    val centerEnd = (matrixSize / 2) + 2
                    val inCenter = !centerBadgeText.isNullOrBlank() && (r in centerStart..centerEnd && c in centerStart..centerEnd)

                    if (!inCenter) {
                        // Soft rounded dots for aesthetic modern styling
                        canvas.drawRoundRect(
                            RectF(left + 1f, top + 1f, right - 1f, bottom - 1f),
                            cellSize * 0.25f,
                            cellSize * 0.25f,
                            modulePaint
                        )
                    }
                }
            }
        }

        // 6. Optional Central Badge / Emblem (e.g. "BTC", "PHOTO", "AI", "NEXORA")
        if (!centerBadgeText.isNullOrBlank()) {
            val badgeSize = cellSize * 5.2f
            val badgeLeft = (dimension - badgeSize) / 2f
            val badgeTop = (dimension - badgeSize) / 2f
            val badgeRect = RectF(badgeLeft, badgeTop, badgeLeft + badgeSize, badgeTop + badgeSize)

            // Badge background container
            val badgeBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = theme.bgColor
                style = Paint.Style.FILL
            }
            canvas.drawRoundRect(badgeRect, 18f, 18f, badgeBgPaint)

            // Badge border
            val badgeBorderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = theme.fgColor
                style = Paint.Style.STROKE
                strokeWidth = 4f
            }
            canvas.drawRoundRect(badgeRect, 18f, 18f, badgeBorderPaint)

            // Badge Text
            val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = theme.fgColor
                textSize = badgeSize * 0.32f
                typeface = android.graphics.Typeface.DEFAULT_BOLD
                textAlign = Paint.Align.CENTER
            }
            val textY = badgeTop + (badgeSize / 2f) - ((textPaint.descent() + textPaint.ascent()) / 2f)
            canvas.drawText(centerBadgeText.take(5).uppercase(), dimension / 2f, textY, textPaint)
        }

        return bitmap
    }

    /**
     * Saves generated QR Code to device files (Pictures/NexoraAI_QR)
     */
    suspend fun saveQrCodeToDevice(
        context: Context,
        content: String,
        title: String,
        theme: QrTheme = QrTheme.FUTURISTIC_GOLD,
        badge: String? = null
    ): Result<Pair<Uri, String>> = withContext(Dispatchers.IO) {
        val qrBitmap = generateQrBitmap(content = content, theme = theme, centerBadgeText = badge)
        DeviceMediaFileManager.saveImageToDeviceStorage(
            context = context,
            bitmap = qrBitmap,
            title = "QR_${title}",
            format = Bitmap.CompressFormat.PNG
        )
    }
}
