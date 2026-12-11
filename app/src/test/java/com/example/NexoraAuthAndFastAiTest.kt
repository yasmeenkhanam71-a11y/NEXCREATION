package com.example

import com.example.ai.ChatEngine
import com.example.ai.ContextManager
import com.example.ai.ModelManager
import com.example.ai.ReasoningEngine
import com.example.auth.DeviceAccountRecognizer
import com.example.data.api.NexoraAiClient
import com.example.data.local.entity.ChatMessageEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class NexoraAuthAndFastAiTest {

    @Test
    fun `deriveDisplayNameFromEmail formats dotted and numbered device emails cleanly`() {
        assertEquals(
            "Alex Kumar",
            DeviceAccountRecognizer.deriveDisplayNameFromEmail("alex.kumar99@gmail.com")
        )
        assertEquals(
            "Priya Sharma",
            DeviceAccountRecognizer.deriveDisplayNameFromEmail("priya_sharma@icloud.com")
        )
        assertEquals(
            "Nexora User",
            DeviceAccountRecognizer.deriveDisplayNameFromEmail("   ")
        )
    }

    @Test
    fun `ChatEngine uses zero thinkingBudget and live gemini-2_5-flash for instant replies`() {
        val config = ModelManager.resolve("nexora-smart")
        assertEquals("gemini-2.5-flash", config.endpointModel)
        val req = ChatEngine().buildRequest(
            modelConfig = config,
            history = emptyList(),
            userPrompt = "What is the speed of light?"
        )
        val thinking = req.generationConfig?.thinkingConfig
        assertNotNull(thinking)
        assertEquals(0, thinking?.thinkingBudget)
        assertEquals(false, thinking?.includeThoughts)
    }

    @Test
    fun `ReasoningEngine caps thinkingBudget to fast 1024 tokens`() {
        val config = ModelManager.resolve("nexora-reasoning")
        assertEquals("gemini-2.5-flash", config.endpointModel)
        val req = ReasoningEngine().buildRequest(
            modelConfig = config,
            history = emptyList(),
            userPrompt = "Compare merge sort and quicksort."
        )
        assertEquals(1024, req.generationConfig?.thinkingConfig?.thinkingBudget)
    }

    @Test
    fun `ContextManager trims long histories to keep latency low while preserving current prompt`() {
        val longHistory = (1..20).map { i ->
            ChatMessageEntity(
                id = i.toLong(),
                conversationId = 1L,
                role = if (i % 2 == 1) "user" else "model",
                content = "Turn $i " + "x".repeat(3000),
                status = "SUCCESS"
            )
        }
        val currentPrompt = "Give me a 1-line summary."
        val contents = ContextManager.buildContext(longHistory, currentPrompt)
        // 12 trimmed history messages + 1 current prompt (merged or appended) <= 13 entries
        assertTrue(contents.size <= 13)
        val lastText = contents.last().parts.last().text.orEmpty()
        assertEquals(currentPrompt, lastText)
        val firstHistoryText = contents.first().parts.first().text.orEmpty()
        assertTrue(firstHistoryText.length <= 2205)
    }

    @Test
    fun `primary fast fallback chain starts directly with live gemini-2_5-flash`() {
        val fastChain = NexoraAiClient.candidateFallbackChain("gemini-2.5-flash", preferPro = false)
        assertEquals("gemini-2.5-flash", fastChain.first())
        assertTrue(fastChain.contains("gemini-2.5-flash-lite"))
    }
}
