package com.example

import com.example.ui.screens.vision.OcrTextBlockInfo
import com.example.ui.screens.vision.analyzeExtractedTextMetrics
import com.example.ui.screens.vision.computeNormalizedTextBox
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MlKitTextRecognitionEngineTest {

    @Test
    fun analyzeExtractedTextMetrics_extractsCountsAndStructuredEntities() {
        val sample = """
            Invoice #2026-44
            Contact: support@nexora.ai
            Portal: https://nexora.ai/docs/vision.
            Total: 2x + 4 = 12
            Amount Due: 1,450.50
        """.trimIndent()

        val summary = analyzeExtractedTextMetrics(
            rawText = sample,
            blocks = listOf(OcrTextBlockInfo(text = sample, lineCount = 5, recognizedLanguage = "en")),
            processingTimeMs = 42L
        )

        assertTrue(summary.hasText)
        assertEquals(5, summary.lineCount)
        assertTrue(summary.wordCount >= 12)
        assertEquals(listOf("support@nexora.ai"), summary.detectedEmails)
        assertEquals(listOf("https://nexora.ai/docs/vision"), summary.detectedUrls)
        assertTrue(summary.detectedEquations.any { it.contains("2x + 4 = 12") })
        assertTrue(summary.detectedNumbers.contains("1,450.50"))
        assertEquals(42L, summary.processingTimeMs)
    }

    @Test
    fun analyzeExtractedTextMetrics_handlesEmptyInputCleanly() {
        val empty = analyzeExtractedTextMetrics("   \n  ")
        assertFalse(empty.hasText)
        assertEquals(0, empty.wordCount)
        assertEquals(0, empty.lineCount)
        assertTrue(empty.detectedEmails.isEmpty())
        assertTrue(empty.detectedUrls.isEmpty())
        assertTrue(empty.detectedEquations.isEmpty())
    }

    @Test
    fun computeNormalizedTextBox_handlesPortraitRotationAndFrontCameraMirror() {
        // Sensor frame 1280x720 rotated 90 degrees -> upright 720x1280
        val portraitBox = computeNormalizedTextBox(
            left = 72,
            top = 128,
            right = 360,
            bottom = 256,
            imageWidth = 1280,
            imageHeight = 720,
            rotationDegrees = 90,
            isFrontCamera = false,
            label = "NEXORA"
        )
        assertNotNull(portraitBox)
        assertEquals(0.1f, portraitBox!!.left, 0.001f)
        assertEquals(0.1f, portraitBox.top, 0.001f)
        assertEquals(0.5f, portraitBox.right, 0.001f)
        assertEquals(0.2f, portraitBox.bottom, 0.001f)

        val mirroredBox = computeNormalizedTextBox(
            left = 72,
            top = 128,
            right = 360,
            bottom = 256,
            imageWidth = 1280,
            imageHeight = 720,
            rotationDegrees = 90,
            isFrontCamera = true,
            label = "NEXORA"
        )
        assertNotNull(mirroredBox)
        assertEquals(0.5f, mirroredBox!!.left, 0.001f)
        assertEquals(0.9f, mirroredBox.right, 0.001f)

        assertNull(computeNormalizedTextBox(0, 0, 10, 10, 0, 0, 0))
    }
}
