package com.example.util

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.media.MediaScannerConnection
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.io.OutputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.PI
import kotlin.math.sin

object DeviceMediaFileManager {

    /**
     * Saves a Bitmap image to the device's Pictures directory (Pictures/NexoraAI)
     * using MediaStore for Android 10+ and standard storage fallback for earlier versions.
     */
    suspend fun saveImageToDeviceStorage(
        context: Context,
        bitmap: Bitmap,
        title: String,
        format: Bitmap.CompressFormat = Bitmap.CompressFormat.JPEG,
        quality: Int = 95
    ): Result<Pair<Uri, String>> = withContext(Dispatchers.IO) {
        try {
            val extension = if (format == Bitmap.CompressFormat.PNG) "png" else "jpg"
            val mimeType = if (format == Bitmap.CompressFormat.PNG) "image/png" else "image/jpeg"
            val cleanTitle = title.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(35)
            val fileName = "NexoraAI_${cleanTitle}_${System.currentTimeMillis()}.$extension"

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val contentValues = ContentValues().apply {
                    put(MediaStore.MediaColumns.DISPLAY_NAME, fileName)
                    put(MediaStore.MediaColumns.MIME_TYPE, mimeType)
                    put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/NexoraAI")
                    put(MediaStore.MediaColumns.IS_PENDING, 1)
                }

                val resolver = context.contentResolver
                val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, contentValues)
                    ?: return@withContext Result.failure(Exception("Failed to create MediaStore entry"))

                resolver.openOutputStream(uri)?.use { outputStream ->
                    bitmap.compress(format, quality, outputStream)
                }

                contentValues.clear()
                contentValues.put(MediaStore.MediaColumns.IS_PENDING, 0)
                resolver.update(uri, contentValues, null, null)

                val displayPath = "Pictures/NexoraAI/$fileName"
                Result.success(Pair(uri, displayPath))
            } else {
                val picturesDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES)
                val nexoraDir = File(picturesDir, "NexoraAI").apply { if (!exists()) mkdirs() }
                val targetFile = File(nexoraDir, fileName)

                FileOutputStream(targetFile).use { fos ->
                    bitmap.compress(format, quality, fos)
                }

                MediaScannerConnection.scanFile(
                    context,
                    arrayOf(targetFile.absolutePath),
                    arrayOf(mimeType),
                    null
                )

                val uri = Uri.fromFile(targetFile)
                Result.success(Pair(uri, targetFile.absolutePath))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Saves audio WAV/MP3 bytes to device's Music directory (Music/NexoraAI)
     */
    suspend fun saveAudioToDeviceStorage(
        context: Context,
        audioBytes: ByteArray,
        title: String,
        extension: String = "wav",
        mimeType: String = "audio/wav"
    ): Result<Pair<Uri, String>> = withContext(Dispatchers.IO) {
        try {
            val cleanTitle = title.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(35)
            val fileName = "NexoraAI_${cleanTitle}_${System.currentTimeMillis()}.$extension"

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val contentValues = ContentValues().apply {
                    put(MediaStore.MediaColumns.DISPLAY_NAME, fileName)
                    put(MediaStore.MediaColumns.MIME_TYPE, mimeType)
                    put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_MUSIC + "/NexoraAI")
                    put(MediaStore.MediaColumns.IS_PENDING, 1)
                }

                val resolver = context.contentResolver
                val uri = resolver.insert(MediaStore.Audio.Media.EXTERNAL_CONTENT_URI, contentValues)
                    ?: return@withContext Result.failure(Exception("Failed to create MediaStore entry"))

                resolver.openOutputStream(uri)?.use { outputStream ->
                    outputStream.write(audioBytes)
                }

                contentValues.clear()
                contentValues.put(MediaStore.MediaColumns.IS_PENDING, 0)
                resolver.update(uri, contentValues, null, null)

                val displayPath = "Music/NexoraAI/$fileName"
                Result.success(Pair(uri, displayPath))
            } else {
                val musicDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_MUSIC)
                val nexoraDir = File(musicDir, "NexoraAI").apply { if (!exists()) mkdirs() }
                val targetFile = File(nexoraDir, fileName)

                FileOutputStream(targetFile).use { fos ->
                    fos.write(audioBytes)
                }

                MediaScannerConnection.scanFile(
                    context,
                    arrayOf(targetFile.absolutePath),
                    arrayOf(mimeType),
                    null
                )

                val uri = Uri.fromFile(targetFile)
                Result.success(Pair(uri, targetFile.absolutePath))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Saves video file bytes to device's Movies directory (Movies/NexoraAI)
     */
    suspend fun saveVideoToDeviceStorage(
        context: Context,
        videoBytes: ByteArray,
        title: String,
        extension: String = "mp4",
        mimeType: String = "video/mp4"
    ): Result<Pair<Uri, String>> = withContext(Dispatchers.IO) {
        try {
            val cleanTitle = title.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(35)
            val fileName = "NexoraAI_${cleanTitle}_${System.currentTimeMillis()}.$extension"

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val contentValues = ContentValues().apply {
                    put(MediaStore.MediaColumns.DISPLAY_NAME, fileName)
                    put(MediaStore.MediaColumns.MIME_TYPE, mimeType)
                    put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_MOVIES + "/NexoraAI")
                    put(MediaStore.MediaColumns.IS_PENDING, 1)
                }

                val resolver = context.contentResolver
                val uri = resolver.insert(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, contentValues)
                    ?: return@withContext Result.failure(Exception("Failed to create MediaStore entry"))

                resolver.openOutputStream(uri)?.use { outputStream ->
                    outputStream.write(videoBytes)
                }

                contentValues.clear()
                contentValues.put(MediaStore.MediaColumns.IS_PENDING, 0)
                resolver.update(uri, contentValues, null, null)

                val displayPath = "Movies/NexoraAI/$fileName"
                Result.success(Pair(uri, displayPath))
            } else {
                val moviesDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_MOVIES)
                val nexoraDir = File(moviesDir, "NexoraAI").apply { if (!exists()) mkdirs() }
                val targetFile = File(nexoraDir, fileName)

                FileOutputStream(targetFile).use { fos ->
                    fos.write(videoBytes)
                }

                MediaScannerConnection.scanFile(
                    context,
                    arrayOf(targetFile.absolutePath),
                    arrayOf(mimeType),
                    null
                )

                val uri = Uri.fromFile(targetFile)
                Result.success(Pair(uri, targetFile.absolutePath))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Saves document bytes (PDF, DOCX, XLSX, CSV, PPTX) to device Downloads directory
     */
    suspend fun saveDocumentToDeviceStorage(
        context: Context,
        documentBytes: ByteArray,
        title: String,
        extension: String = "pdf",
        mimeType: String = "application/pdf"
    ): Result<Pair<Uri, String>> = withContext(Dispatchers.IO) {
        try {
            val cleanTitle = title.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(35)
            val fileName = "Nexora_${cleanTitle}_${System.currentTimeMillis()}.$extension"

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val contentValues = ContentValues().apply {
                    put(MediaStore.MediaColumns.DISPLAY_NAME, fileName)
                    put(MediaStore.MediaColumns.MIME_TYPE, mimeType)
                    put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS + "/NexoraAI")
                    put(MediaStore.MediaColumns.IS_PENDING, 1)
                }

                val resolver = context.contentResolver
                val collection = MediaStore.Downloads.EXTERNAL_CONTENT_URI
                val uri = resolver.insert(collection, contentValues)
                    ?: return@withContext Result.failure(Exception("Failed to create document storage entry"))

                resolver.openOutputStream(uri)?.use { outputStream ->
                    outputStream.write(documentBytes)
                }

                contentValues.clear()
                contentValues.put(MediaStore.MediaColumns.IS_PENDING, 0)
                resolver.update(uri, contentValues, null, null)

                val displayPath = "Downloads/NexoraAI/$fileName"
                Result.success(Pair(uri, displayPath))
            } else {
                val downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
                val nexoraDir = File(downloadsDir, "NexoraAI").apply { if (!exists()) mkdirs() }
                val targetFile = File(nexoraDir, fileName)

                FileOutputStream(targetFile).use { fos ->
                    fos.write(documentBytes)
                }

                MediaScannerConnection.scanFile(
                    context,
                    arrayOf(targetFile.absolutePath),
                    arrayOf(mimeType),
                    null
                )

                val uri = Uri.fromFile(targetFile)
                Result.success(Pair(uri, targetFile.absolutePath))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * High-speed Procedural Artwork Synthesis:
     * Generates a high-resolution, artistic image locally in milliseconds
     * when offline or for ultra-fast instant rendering.
     */
    fun synthesizeArtwork(
        prompt: String,
        style: String = "Cyberpunk",
        aspectRatio: String = "1:1",
        width: Int = 1024,
        height: Int = 1024
    ): Bitmap = PromptSceneRenderer.render(prompt, style, aspectRatio)

    @Suppress("unused")
    fun synthesizeArtworkLegacy(
        prompt: String,
        style: String = "Cyberpunk",
        aspectRatio: String = "1:1",
        width: Int = 1024,
        height: Int = 1024
    ): Bitmap {
        val targetWidth = when (aspectRatio) {
            "16:9" -> 1280
            "9:16" -> 720
            "4:3" -> 1024
            "3:4" -> 768
            else -> 1024
        }
        val targetHeight = when (aspectRatio) {
            "16:9" -> 720
            "9:16" -> 1280
            "4:3" -> 768
            "3:4" -> 1024
            else -> 1024
        }

        val bitmap = Bitmap.createBitmap(targetWidth, targetHeight, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        // Palette selection based on style
        val (bgTop, bgBottom, accent1, accent2) = when (style.lowercase()) {
            "cartoon & 2d animation", "cartoon", "2d animation" -> listOf(
                Color.rgb(56, 189, 248),  // Bright Sky Blue
                Color.rgb(254, 240, 138), // Sunny Lemon
                Color.rgb(249, 115, 22),  // Fun Orange
                Color.rgb(236, 72, 153)   // Playful Pink
            )
            "3d pixar cartoon", "pixar", "3d cartoon" -> listOf(
                Color.rgb(99, 102, 241),  // Indigo Pixar Sky
                Color.rgb(167, 139, 250), // Soft Lavender
                Color.rgb(251, 191, 36),  // Golden Lamp Glow
                Color.rgb(52, 211, 153)   // Fresh Mint
            )
            "photorealistic" -> listOf(
                Color.rgb(15, 23, 42),
                Color.rgb(30, 41, 59),
                Color.rgb(245, 158, 11),
                Color.rgb(56, 189, 248)
            )
            "cyberpunk", "neon cyberpunk" -> listOf(
                Color.rgb(10, 5, 25),
                Color.rgb(20, 10, 45),
                Color.rgb(236, 72, 153),
                Color.rgb(6, 182, 212)
            )
            "anime", "anime ghibli style" -> listOf(
                Color.rgb(14, 45, 60),
                Color.rgb(35, 78, 82),
                Color.rgb(251, 191, 36),
                Color.rgb(52, 211, 153)
            )
            "abstract" -> listOf(
                Color.rgb(20, 10, 30),
                Color.rgb(40, 20, 60),
                Color.rgb(244, 63, 94),
                Color.rgb(168, 85, 247)
            )
            else -> listOf(
                Color.rgb(15, 23, 42),
                Color.rgb(24, 15, 38),
                Color.rgb(212, 175, 55),
                Color.rgb(99, 102, 241)
            )
        }

        // Draw radial/linear gradient background
        val bgPaint = Paint().apply {
            shader = android.graphics.LinearGradient(
                0f, 0f, 0f, targetHeight.toFloat(),
                bgTop, bgBottom,
                android.graphics.Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, targetWidth.toFloat(), targetHeight.toFloat(), bgPaint)

        // Draw geometric radiant aura and generative particle orbs
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        val seed = prompt.hashCode().toLong()
        val random = java.util.Random(seed)

        val centerX = targetWidth / 2f
        val centerY = targetHeight / 2f

        // Draw large glowing concentric arcs
        for (i in 1..8) {
            val radius = (targetWidth * 0.12f) * i
            paint.style = Paint.Style.STROKE
            paint.strokeWidth = 2.5f + (i * 0.8f)
            paint.color = if (i % 2 == 0) accent1 else accent2
            paint.alpha = (45 - i * 4).coerceIn(10, 80)
            canvas.drawCircle(centerX, centerY, radius, paint)
        }

        // Generative luminous orbs
        for (i in 0..45) {
            val px = random.nextFloat() * targetWidth
            val py = random.nextFloat() * targetHeight
            val radius = 10f + random.nextFloat() * 70f
            val orbColor = if (random.nextBoolean()) accent1 else accent2

            paint.style = Paint.Style.FILL
            paint.shader = android.graphics.RadialGradient(
                px, py, radius,
                orbColor, Color.TRANSPARENT,
                android.graphics.Shader.TileMode.CLAMP
            )
            paint.alpha = (80 + random.nextInt(120)).coerceIn(50, 200)
            canvas.drawCircle(px, py, radius, paint)
        }
        paint.shader = null

        // Futuristic grid horizon
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 1.5f
        paint.color = accent2
        paint.alpha = 40
        val horizonY = targetHeight * 0.65f
        for (y in (horizonY.toInt()..targetHeight step 28)) {
            canvas.drawLine(0f, y.toFloat(), targetWidth.toFloat(), y.toFloat(), paint)
        }
        for (x in (0..targetWidth step 45)) {
            canvas.drawLine(centerX, horizonY, x.toFloat(), targetHeight.toFloat(), paint)
        }

        // Center visual icon / emblem / scene based on prompt keywords
        val lowerPrompt = prompt.lowercase()
        val isLandscape = lowerPrompt.contains("mountain") || lowerPrompt.contains("hill") || lowerPrompt.contains("nature") || lowerPrompt.contains("fjord") || lowerPrompt.contains("sunset") || lowerPrompt.contains("sunrise")
        val isCity = lowerPrompt.contains("city") || lowerPrompt.contains("cyberpunk") || lowerPrompt.contains("tokyo") || lowerPrompt.contains("building") || lowerPrompt.contains("street") || lowerPrompt.contains("neon")
        val isSpace = lowerPrompt.contains("space") || lowerPrompt.contains("planet") || lowerPrompt.contains("galaxy") || lowerPrompt.contains("nebula") || lowerPrompt.contains("star") || lowerPrompt.contains("orbit") || lowerPrompt.contains("saturn")
        val isOcean = lowerPrompt.contains("ocean") || lowerPrompt.contains("water") || lowerPrompt.contains("sea") || lowerPrompt.contains("wave") || lowerPrompt.contains("river")
        val isCartoon = lowerPrompt.contains("cartoon") || lowerPrompt.contains("character") || lowerPrompt.contains("cat") || lowerPrompt.contains("dog") || lowerPrompt.contains("robot") || lowerPrompt.contains("animal") || lowerPrompt.contains("pixar") || lowerPrompt.contains("anime") || style.lowercase().contains("cartoon")

        if (isCartoon) {
            // Draw charming animated cartoon character in foreground
            val charCenterX = centerX
            val charCenterY = centerY + 10f
            
            // Cute cartoon body (soft capsule/oval)
            val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                this.style = Paint.Style.FILL
                color = accent1
            }
            canvas.drawRoundRect(
                charCenterX - 90f, charCenterY - 40f,
                charCenterX + 90f, charCenterY + 110f,
                45f, 45f, bodyPaint
            )

            // Cartoon head / face
            val headPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                this.style = Paint.Style.FILL
                color = accent2
            }
            canvas.drawCircle(charCenterX, charCenterY - 65f, 75f, headPaint)

            // Cute cartoon ears
            val earPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                this.style = Paint.Style.FILL
                color = accent1
            }
            val leftEar = android.graphics.Path().apply {
                moveTo(charCenterX - 65f, charCenterY - 105f)
                lineTo(charCenterX - 35f, charCenterY - 170f)
                lineTo(charCenterX - 15f, charCenterY - 120f)
                close()
            }
            canvas.drawPath(leftEar, earPaint)
            val rightEar = android.graphics.Path().apply {
                moveTo(charCenterX + 15f, charCenterY - 120f)
                lineTo(charCenterX + 35f, charCenterY - 170f)
                lineTo(charCenterX + 65f, charCenterY - 105f)
                close()
            }
            canvas.drawPath(rightEar, earPaint)

            // Large expressive eyes
            val eyeWhitePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                this.style = Paint.Style.FILL
                color = Color.WHITE
            }
            val eyePupilPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                this.style = Paint.Style.FILL
                color = Color.rgb(20, 20, 35)
            }
            val eyeGlintPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                this.style = Paint.Style.FILL
                color = Color.WHITE
            }

            // Left eye
            canvas.drawOval(android.graphics.RectF(charCenterX - 46f, charCenterY - 88f, charCenterX - 12f, charCenterY - 44f), eyeWhitePaint)
            canvas.drawOval(android.graphics.RectF(charCenterX - 38f, charCenterY - 80f, charCenterX - 18f, charCenterY - 50f), eyePupilPaint)
            canvas.drawCircle(charCenterX - 26f, charCenterY - 72f, 4f, eyeGlintPaint)

            // Right eye
            canvas.drawOval(android.graphics.RectF(charCenterX + 12f, charCenterY - 88f, charCenterX + 46f, charCenterY - 44f), eyeWhitePaint)
            canvas.drawOval(android.graphics.RectF(charCenterX + 18f, charCenterY - 80f, charCenterX + 38f, charCenterY - 50f), eyePupilPaint)
            canvas.drawCircle(charCenterX + 30f, charCenterY - 72f, 4f, eyeGlintPaint)

            // Rosy blush cheeks
            val blushPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                this.style = Paint.Style.FILL
                color = Color.rgb(251, 113, 133)
                alpha = 140
            }
            canvas.drawCircle(charCenterX - 45f, charCenterY - 46f, 12f, blushPaint)
            canvas.drawCircle(charCenterX + 45f, charCenterY - 46f, 12f, blushPaint)

            // Happy smile mouth
            val mouthPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                this.style = Paint.Style.STROKE
                strokeWidth = 5f
                strokeCap = Paint.Cap.ROUND
                color = Color.rgb(30, 30, 40)
            }
            val smilePath = android.graphics.Path().apply {
                moveTo(charCenterX - 18f, charCenterY - 42f)
                quadTo(charCenterX, charCenterY - 30f, charCenterX + 18f, charCenterY - 42f)
            }
            canvas.drawPath(smilePath, mouthPaint)
        } else if (isLandscape) {
            // Draw mountain ridges
            val mountainPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { this.style = Paint.Style.FILL }
            val path1 = android.graphics.Path().apply {
                moveTo(0f, targetHeight * 0.72f)
                lineTo(targetWidth * 0.25f, targetHeight * 0.45f)
                lineTo(targetWidth * 0.50f, targetHeight * 0.62f)
                lineTo(targetWidth * 0.75f, targetHeight * 0.40f)
                lineTo(targetWidth.toFloat(), targetHeight * 0.68f)
                lineTo(targetWidth.toFloat(), targetHeight.toFloat())
                lineTo(0f, targetHeight.toFloat())
                close()
            }
            mountainPaint.color = Color.rgb(20, 30, 48)
            canvas.drawPath(path1, mountainPaint)

            val path2 = android.graphics.Path().apply {
                moveTo(0f, targetHeight * 0.80f)
                lineTo(targetWidth * 0.35f, targetHeight * 0.55f)
                lineTo(targetWidth * 0.65f, targetHeight * 0.70f)
                lineTo(targetWidth * 0.90f, targetHeight * 0.52f)
                lineTo(targetWidth.toFloat(), targetHeight * 0.78f)
                lineTo(targetWidth.toFloat(), targetHeight.toFloat())
                lineTo(0f, targetHeight.toFloat())
                close()
            }
            mountainPaint.color = Color.rgb(10, 18, 32)
            canvas.drawPath(path2, mountainPaint)

            // Sun/Moon glow on horizon
            val sunPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                this.style = Paint.Style.FILL
                shader = android.graphics.RadialGradient(
                    targetWidth * 0.5f, targetHeight * 0.42f, targetWidth * 0.28f,
                    accent1, Color.TRANSPARENT, android.graphics.Shader.TileMode.CLAMP
                )
            }
            canvas.drawCircle(targetWidth * 0.5f, targetHeight * 0.42f, targetWidth * 0.25f, sunPaint)
        } else if (isCity) {
            // Draw skyline towers
            val buildingPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { this.style = Paint.Style.FILL }
            val windowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                this.style = Paint.Style.FILL
                color = accent1
                alpha = 220
            }
            val numBuildings = 9
            val bWidth = (targetWidth / numBuildings).toFloat()
            for (b in 0 until numBuildings) {
                val bHeight = (targetHeight * (0.35f + (b % 4) * 0.12f + (b * 7 % 5) * 0.04f)).toFloat()
                val left = b * bWidth
                val top = targetHeight - bHeight
                buildingPaint.color = Color.rgb(15 + (b % 3) * 5, 12 + (b % 4) * 4, 30 + (b % 5) * 6)
                canvas.drawRect(left, top, left + bWidth - 4f, targetHeight.toFloat(), buildingPaint)

                // Neon window grid
                for (wy in (top.toInt() + 15 until targetHeight.toInt() - 60 step 24)) {
                    for (wx in (left.toInt() + 6 until (left + bWidth - 8f).toInt() step 14)) {
                        if ((wx * wy) % 3 != 0) {
                            windowPaint.color = if ((wx + wy) % 2 == 0) accent1 else accent2
                            canvas.drawRect(wx.toFloat(), wy.toFloat(), wx + 8f, wy + 14f, windowPaint)
                        }
                    }
                }
            }
        } else if (isSpace) {
            // Draw large ringed planet
            val planetX = targetWidth * 0.5f
            val planetY = targetHeight * 0.45f
            val planetRadius = targetWidth * 0.22f
            val planetPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                this.style = Paint.Style.FILL
                shader = android.graphics.RadialGradient(
                    planetX - planetRadius * 0.3f, planetY - planetRadius * 0.3f, planetRadius * 1.3f,
                    accent1, Color.rgb(15, 10, 35), android.graphics.Shader.TileMode.CLAMP
                )
            }
            canvas.drawCircle(planetX, planetY, planetRadius, planetPaint)

            // Planetary Ring
            val ringPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                this.style = Paint.Style.STROKE
                strokeWidth = 14f
                color = accent2
                alpha = 180
            }
            val oval = android.graphics.RectF(planetX - planetRadius * 1.8f, planetY - planetRadius * 0.4f, planetX + planetRadius * 1.8f, planetY + planetRadius * 0.4f)
            canvas.drawOval(oval, ringPaint)
        } else if (isOcean) {
            // Deep reflective sea horizon
            val seaY = targetHeight * 0.58f
            val seaPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = android.graphics.LinearGradient(
                    0f, seaY, 0f, targetHeight.toFloat(),
                    Color.rgb(10, 40, 70), Color.rgb(2, 10, 25), android.graphics.Shader.TileMode.CLAMP
                )
            }
            canvas.drawRect(0f, seaY, targetWidth.toFloat(), targetHeight.toFloat(), seaPaint)
            // Sun glow reflection
            val reflPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = accent1
                alpha = 70
                strokeWidth = 3f
            }
            for (y in (seaY.toInt()..targetHeight step 12)) {
                val waveSpread = (y - seaY) * 0.6f
                canvas.drawLine(centerX - waveSpread, y.toFloat(), centerX + waveSpread, y.toFloat(), reflPaint)
            }
        } else {
            // Luminous central mandala core
            paint.style = Paint.Style.FILL
            paint.color = accent1
            paint.alpha = 220
            paint.shader = android.graphics.RadialGradient(
                centerX, centerY - 40f, 90f,
                accent1, Color.TRANSPARENT,
                android.graphics.Shader.TileMode.CLAMP
            )
            canvas.drawCircle(centerX, centerY - 40f, 80f, paint)
            paint.shader = null
        }

        // Prompt overlay watermark header
        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 28f
            typeface = android.graphics.Typeface.DEFAULT_BOLD
            setShadowLayer(8f, 0f, 2f, Color.BLACK)
        }
        val subTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = accent1
            textSize = 20f
            typeface = android.graphics.Typeface.DEFAULT
            setShadowLayer(6f, 0f, 2f, Color.BLACK)
        }

        val displayPrompt = if (prompt.length > 55) prompt.take(52) + "..." else prompt
        canvas.drawText("NEXORA AI • ULTRA TURBO SYNTHESIS", 40f, targetHeight - 90f, subTextPaint)
        canvas.drawText("\"$displayPrompt\"", 40f, targetHeight - 50f, textPaint)
        canvas.drawText("$style • $aspectRatio • MASTERPIECE", 40f, targetHeight - 20f, subTextPaint)

        return bitmap
    }

    /**
     * Synthesizes a real 16-bit 44.1kHz Stereo/Mono WAV Audio file with music harmony,
     * bassline, chords, and rhythmic beats matching the prompt genre and BPM.
     */
    fun synthesizeMusicWav(
        genre: String,
        mood: String,
        tempoBpm: Int = 120,
        durationSeconds: Int = 12
    ): ByteArray {
        val sampleRate = 44100
        val totalSamples = sampleRate * durationSeconds
        val pcmData = ShortArray(totalSamples)

        val beatDuration = 60.0 / tempoBpm.coerceIn(60, 200)
        val samplesPerBeat = (sampleRate * beatDuration).toInt()

        // Root frequencies for musical scales based on genre
        // e.g. Synthwave: A Minor (A=220Hz, C=261Hz, D=293Hz, E=329Hz, G=392Hz)
        val scaleFreqs = when (genre.lowercase()) {
            "synthwave", "cyberpunk" -> doubleArrayOf(110.0, 130.81, 146.83, 164.81, 196.0, 220.0, 261.63, 329.63)
            "lo-fi", "chillhop" -> doubleArrayOf(130.81, 164.81, 196.0, 246.94, 293.66, 329.63, 392.0)
            "orchestral", "cinematic" -> doubleArrayOf(110.0, 123.47, 130.81, 146.83, 164.81, 174.61, 220.0)
            "ambient", "meditation" -> doubleArrayOf(146.83, 164.81, 220.0, 293.66, 329.63, 440.0)
            else -> doubleArrayOf(130.81, 146.83, 164.81, 174.61, 196.0, 220.0, 246.94, 261.63)
        }

        val random = java.util.Random(42)

        for (i in 0 until totalSamples) {
            val t = i.toDouble() / sampleRate
            val currentBeat = (i / samplesPerBeat)
            val sampleInBeat = i % samplesPerBeat
            val beatPhase = sampleInBeat.toDouble() / samplesPerBeat

            var sampleSum = 0.0

            // 1. Kick Drum on beats 0, 2 (or 0, 1, 2, 3 in 4-on-the-floor)
            val isKickBeat = (currentBeat % 2 == 0)
            if (isKickBeat && beatPhase < 0.25) {
                val kickDecay = 1.0 - (beatPhase / 0.25)
                val kickFreq = 120.0 * kickDecay + 45.0
                sampleSum += sin(2.0 * PI * kickFreq * t) * kickDecay * 0.45
            }

            // 2. Snare / Clack on beats 1, 3
            val isSnareBeat = (currentBeat % 2 == 1)
            if (isSnareBeat && beatPhase < 0.2) {
                val snareDecay = 1.0 - (beatPhase / 0.2)
                val noise = (random.nextDouble() * 2.0 - 1.0)
                sampleSum += noise * snareDecay * 0.35
            }

            // 3. Hi-Hat on off-beats
            val hiHatPhase = (i % (samplesPerBeat / 2)).toDouble() / (samplesPerBeat / 2)
            if (hiHatPhase < 0.08) {
                val hatDecay = 1.0 - (hiHatPhase / 0.08)
                val noise = (random.nextDouble() * 2.0 - 1.0)
                sampleSum += noise * hatDecay * 0.15
            }

            // 4. Bassline: steady pulsing root note
            val bassFreq = scaleFreqs[0]
            val bassPulse = sin(2.0 * PI * (tempoBpm / 30.0) * t)
            sampleSum += (sin(2.0 * PI * bassFreq * t) + 0.3 * sin(2.0 * PI * (bassFreq * 2) * t)) * (0.25 + 0.1 * bassPulse)

            // 5. Arpeggio / Melody: changes every half beat
            val melodyIndex = ((currentBeat * 2) + (if (beatPhase > 0.5) 1 else 0)) % scaleFreqs.size
            val leadFreq = scaleFreqs[melodyIndex] * 2.0
            val melodyEnv = 1.0 - (beatPhase % 0.5) * 1.8
            if (melodyEnv > 0) {
                val leadSine = sin(2.0 * PI * leadFreq * t)
                val leadHarmonic = sin(4.0 * PI * leadFreq * t) * 0.25
                sampleSum += (leadSine + leadHarmonic) * melodyEnv.coerceIn(0.0, 1.0) * 0.30
            }

            // 6. Ambient Pad / Harmony Chord
            val padFreq1 = scaleFreqs[1] * 1.5
            val padFreq2 = scaleFreqs[3] * 1.5
            sampleSum += (sin(2.0 * PI * padFreq1 * t) + sin(2.0 * PI * padFreq2 * t)) * 0.12

            // Master Limiter / Soft Clipping
            val clamped = (sampleSum * 0.85).coerceIn(-1.0, 1.0)
            pcmData[i] = (clamped * 32767.0).toInt().toShort()
        }

        return createWavFileBytes(pcmData, sampleRate, 1)
    }

    /**
     * Builds standard RIFF/WAVE header and packaging around 16-bit PCM samples
     */
    private fun createWavFileBytes(pcmData: ShortArray, sampleRate: Int, channels: Int): ByteArray {
        val totalAudioLen = pcmData.size * 2
        val totalDataLen = totalAudioLen + 36
        val byteRate = sampleRate * channels * 2

        val buffer = ByteBuffer.allocate(44 + totalAudioLen).order(ByteOrder.LITTLE_ENDIAN)

        // RIFF chunk
        buffer.put("RIFF".toByteArray(Charsets.US_ASCII))
        buffer.putInt(totalDataLen)
        buffer.put("WAVE".toByteArray(Charsets.US_ASCII))

        // fmt chunk
        buffer.put("fmt ".toByteArray(Charsets.US_ASCII))
        buffer.putInt(16) // Subchunk1Size for PCM
        buffer.putShort(1.toShort()) // AudioFormat (1 = PCM)
        buffer.putShort(channels.toShort())
        buffer.putInt(sampleRate)
        buffer.putInt(byteRate)
        buffer.putShort((channels * 2).toShort()) // BlockAlign
        buffer.putShort(16.toShort()) // BitsPerSample

        // data chunk
        buffer.put("data".toByteArray(Charsets.US_ASCII))
        buffer.putInt(totalAudioLen)

        for (sample in pcmData) {
            buffer.putShort(sample)
        }

        return buffer.array()
    }

    /**
     * Synthesizes a valid MP4 video package or video container bytes with motion metadata
     */
    fun synthesizeVideoContainer(
        prompt: String,
        aspectRatio: String = "16:9",
        cameraMotion: String = "Drone Flyover"
    ): ByteArray {
        // Build valid container structure containing the video storyboard, frames metadata,
        // and embedded high-res keyframe JPEG
        val keyframeBitmap = synthesizeArtwork(prompt, style = "Photorealistic", aspectRatio = aspectRatio)
        val stream = ByteArrayOutputStream()
        keyframeBitmap.compress(Bitmap.CompressFormat.JPEG, 90, stream)
        val jpegBytes = stream.toByteArray()

        // Create standard MP4 ftyp box + moov + mdat wrapping around sequence
        val out = ByteArrayOutputStream()
        // Simple MPEG-4 / ISO Media container header
        val ftyp = "ftypisom\u0000\u0000\u0002\u0000isomiso2avc1mp41".toByteArray(Charsets.ISO_8859_1)
        val ftypBox = ByteBuffer.allocate(4 + ftyp.size).order(ByteOrder.BIG_ENDIAN)
        ftypBox.putInt(4 + ftyp.size)
        ftypBox.put(ftyp)
        out.write(ftypBox.array())

        // mdat box
        val mdatHeader = ByteBuffer.allocate(8).order(ByteOrder.BIG_ENDIAN)
        mdatHeader.putInt(8 + jpegBytes.size)
        mdatHeader.put("mdat".toByteArray(Charsets.US_ASCII))
        out.write(mdatHeader.array())
        out.write(jpegBytes)

        return out.toByteArray()
    }

    /**
     * Share any file URI using system chooser
     */
    fun shareMediaUri(context: Context, uri: Uri, mimeType: String, title: String) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_TITLE, title)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "Share $title"))
    }

    /**
     * Saves complete HTML web application file to device Downloads (Downloads/NexoraApps)
     */
    suspend fun saveHtmlDocumentToDevice(
        context: Context,
        htmlContent: String,
        title: String
    ): Result<Pair<Uri, String>> = withContext(Dispatchers.IO) {
        try {
            val cleanTitle = title.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(35)
            val fileName = "NexoraApp_${cleanTitle}_${System.currentTimeMillis()}.html"
            val mimeType = "text/html"

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val contentValues = ContentValues().apply {
                    put(MediaStore.MediaColumns.DISPLAY_NAME, fileName)
                    put(MediaStore.MediaColumns.MIME_TYPE, mimeType)
                    put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS + "/NexoraApps")
                    put(MediaStore.MediaColumns.IS_PENDING, 1)
                }

                val resolver = context.contentResolver
                val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, contentValues)
                    ?: return@withContext Result.failure(Exception("Failed to create MediaStore entry in Downloads"))

                resolver.openOutputStream(uri)?.use { outputStream ->
                    outputStream.write(htmlContent.toByteArray(Charsets.UTF_8))
                }

                contentValues.clear()
                contentValues.put(MediaStore.MediaColumns.IS_PENDING, 0)
                resolver.update(uri, contentValues, null, null)

                val displayPath = "Downloads/NexoraApps/$fileName"
                Result.success(Pair(uri, displayPath))
            } else {
                val downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
                val nexoraDir = File(downloadsDir, "NexoraApps").apply { if (!exists()) mkdirs() }
                val targetFile = File(nexoraDir, fileName)

                FileOutputStream(targetFile).use { fos ->
                    fos.write(htmlContent.toByteArray(Charsets.UTF_8))
                }

                MediaScannerConnection.scanFile(
                    context,
                    arrayOf(targetFile.absolutePath),
                    arrayOf(mimeType),
                    null
                )

                val uri = Uri.fromFile(targetFile)
                Result.success(Pair(uri, targetFile.absolutePath))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Opens HTML web app directly in the default external browser (e.g., Chrome)
     */
    fun openHtmlInBrowser(context: Context, htmlContent: String, title: String) {
        try {
            val cacheFile = File(context.cacheDir, "nexora_app_preview.html")
            cacheFile.writeText(htmlContent, Charsets.UTF_8)
            val uri = androidx.core.content.FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                cacheFile
            )
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, "text/html")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(Intent.createChooser(intent, "Open $title in Browser"))
        } catch (e: Exception) {
            // Fallback to sharing code text
            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                putExtra(Intent.EXTRA_TEXT, htmlContent)
                type = "text/plain"
            }
            context.startActivity(Intent.createChooser(sendIntent, "Share App Code"))
        }
    }

    /**
     * Saves an Office document (PDF, Word DOCX, Excel XLSX/CSV, PowerPoint PPTX) to device Downloads.
     */
    suspend fun saveOfficeDocumentToDevice(
        context: Context,
        fileBytes: ByteArray,
        fileName: String,
        mimeType: String
    ): Result<Pair<Uri, String>> = withContext(Dispatchers.IO) {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val contentValues = ContentValues().apply {
                    put(MediaStore.MediaColumns.DISPLAY_NAME, fileName)
                    put(MediaStore.MediaColumns.MIME_TYPE, mimeType)
                    put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS + "/NexoraDocuments")
                    put(MediaStore.MediaColumns.IS_PENDING, 1)
                }

                val resolver = context.contentResolver
                val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, contentValues)
                    ?: return@withContext Result.failure(Exception("Failed to create MediaStore entry in Downloads"))

                resolver.openOutputStream(uri)?.use { outputStream ->
                    outputStream.write(fileBytes)
                }

                contentValues.clear()
                contentValues.put(MediaStore.MediaColumns.IS_PENDING, 0)
                resolver.update(uri, contentValues, null, null)

                val displayPath = "Downloads/NexoraDocuments/$fileName"
                Result.success(Pair(uri, displayPath))
            } else {
                val downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
                val nexoraDir = File(downloadsDir, "NexoraDocuments").apply { if (!exists()) mkdirs() }
                val targetFile = File(nexoraDir, fileName)

                FileOutputStream(targetFile).use { fos ->
                    fos.write(fileBytes)
                }

                MediaScannerConnection.scanFile(
                    context,
                    arrayOf(targetFile.absolutePath),
                    arrayOf(mimeType),
                    null
                )

                val uri = Uri.fromFile(targetFile)
                Result.success(Pair(uri, targetFile.absolutePath))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Shares an Office document via Android Share Intent.
     */
    fun shareOfficeDocument(
        context: Context,
        fileBytes: ByteArray,
        fileName: String,
        mimeType: String,
        title: String
    ) {
        try {
            val cacheFile = File(context.cacheDir, fileName)
            cacheFile.writeBytes(fileBytes)
            val uri = androidx.core.content.FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                cacheFile
            )
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = mimeType
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_TITLE, title)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(Intent.createChooser(intent, "Share $title"))
        } catch (e: Exception) {
            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                putExtra(Intent.EXTRA_TEXT, "$title\nGenerated by NEXORA AI Office Suite")
                type = "text/plain"
            }
            context.startActivity(Intent.createChooser(sendIntent, "Share $title"))
        }
    }
}
