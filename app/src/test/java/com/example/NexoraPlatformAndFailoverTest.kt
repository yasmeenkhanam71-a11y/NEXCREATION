package com.example

import com.example.ai.AIErrorHandler
import com.example.ai.ContextManager
import com.example.ai.ConversationManager
import com.example.ai.ModelManager
import com.example.ai.NexoraDedicatedAiMode
import com.example.ai.NexoraIntelligenceMode
import com.example.ai.PromptManager
import com.example.data.api.NexoraAiClient
import com.example.data.local.entity.ChatConversationEntity
import com.example.ui.screens.platform.buildPrismCsvReport
import com.example.ui.screens.platform.computeGeometryMetrics
import com.example.ui.screens.platform.computeKinematics
import com.example.ui.screens.platform.computeOhmsLaw
import com.example.ui.screens.platform.computePrismMarketMetrics
import com.example.ui.screens.platform.computeStatisticsSummary
import com.example.ui.screens.platform.computeWcagContrastRatio
import com.example.ui.screens.platform.convertCsvToJson
import com.example.ui.screens.platform.decodeEvmCalldataSelector
import com.example.ui.screens.platform.intToRomanNumeral
import com.example.ui.screens.platform.solveQuadratic
import com.example.ui.screens.search.buildNexoraGlobalSearchIndex
import com.example.ui.screens.search.filterNexoraGlobalSearch
import com.example.ui.viewmodel.PrismMarketAsset
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class NexoraPlatformAndFailoverTest {

    @Test
    fun `503 overload cooldown reroutes resolveApiEndpointModel away from overloaded primary model`() {
        val primary = "gemini-2.5-flash"
        val now = System.currentTimeMillis()
        NexoraAiClient.markModelOverloaded(primary, nowMs = now)
        assertTrue(NexoraAiClient.isModelCoolingDown(primary, nowMs = now + 1000L))
        val resolved = NexoraAiClient.resolveApiEndpointModel("nexora-smart")
        assertTrue(
            "Expected overloaded primary model to be bypassed during cooldown, got $resolved",
            resolved != primary
        )
        // After cooldown expires, model is eligible again
        assertFalse(NexoraAiClient.isModelCoolingDown(primary, nowMs = now + 120_000L))
    }

    @Test
    fun `extractSuggestedModelFromError parses replacement model from 404 body`() {
        val body = """{"error":{"code":404,"message":"This model models/gemini-2.0-flash is no longer available. Please update your code to use models/gemini-3.8-flash for the latest features."}}"""
        assertEquals("gemini-3.8-flash", NexoraAiClient.extractSuggestedModelFromError(body))
    }

    @Test
    fun `Prism analytics computes market cap dominance and valid CSV export`() {
        val assets = listOf(
            PrismMarketAsset("bitcoin", "BTC", "Bitcoin", 90000.0, 2.5, 40_000_000_000.0, 1_800_000_000_000.0),
            PrismMarketAsset("ethereum", "ETH", "Ethereum", 3000.0, 1.5, 15_000_000_000.0, 400_000_000_000.0)
        )
        val metrics = computePrismMarketMetrics(assets)
        assertEquals(2_200_000_000_000.0, metrics.totalMarketCapUsd, 1.0)
        assertEquals(2, metrics.gainersCount)
        assertTrue(metrics.btcDominancePct > 80.0)

        val csv = buildPrismCsvReport(assets, "Live CoinGecko", "Synced 12:00:00")
        assertTrue(csv.contains("Symbol,Name,Price_USD"))
        assertTrue(csv.contains("BTC,\"Bitcoin\""))
    }

    @Test
    fun `Tools deterministic engines compute WCAG contrast, Roman numerals, quadratic, stats, CSV and calldata`() {
        val contrast = computeWcagContrastRatio("#FFFFFF", "#000000")
        assertNotNull(contrast)
        assertEquals(21.0, contrast!!, 0.05)

        assertEquals("MMXXVI", intToRomanNumeral(2026))
        assertTrue(solveQuadratic(1.0, -5.0, 6.0).contains("3.0000"))
        assertTrue(computeStatisticsSummary("10, 20, 30").contains("Mean: 20.0000"))

        val json = convertCsvToJson("a,b\n1,2")
        assertTrue(json.contains("\"a\": \"1\""))

        val decoded = decodeEvmCalldataSelector("0xa9059cbb000000000000000000000000")
        assertTrue(decoded.contains("ERC-20 transfer"))
    }

    @Test
    fun `Academy physics and geometry calculators return exact results`() {
        val (v, s) = computeKinematics(initialVelocity = 10.0, acceleration = 2.0, timeSeconds = 5.0)
        assertEquals(20.0, v, 0.001)
        assertEquals(75.0, s, 0.001)

        val (i, p) = computeOhmsLaw(voltage = 12.0, resistance = 4.0)
        assertEquals(3.0, i, 0.001)
        assertEquals(36.0, p, 0.001)

        val tri = computeGeometryMetrics("Right Triangle", 3.0, 4.0)
        assertTrue(tri.contains("5.0000"))
    }

    @Test
    fun `AI architecture embeds 3-step logical reasoning protocol, 9 dedicated modes, and Global Search`() {
        val reasoningPrompt = PromptManager.buildSystemPrompt(NexoraIntelligenceMode.AI_REASONING, "Explain Raft consensus")
        assertTrue(reasoningPrompt.contains("1. **Understand the Goal:**"))
        assertTrue(reasoningPrompt.contains("2. **Step-by-Step Reasoning:**"))
        assertTrue(reasoningPrompt.contains("3. **Final Answer:**"))
        assertTrue(reasoningPrompt.contains("For simple factual questions, skip the breakdown and answer directly."))

        assertTrue(PromptManager.isSimpleFactualPrompt("Who is the prime minister of Russia?"))
        assertFalse(PromptManager.isSimpleFactualPrompt("Compare Raft vs Paxos trade-offs in distributed consensus"))

        assertEquals(9, NexoraDedicatedAiMode.entries.size)
        val mathPrompt = PromptManager.buildDedicatedModePrompt(
            NexoraDedicatedAiMode.MATHEMATICS_TUTOR,
            "Solve x^2 - 5x + 6 = 0"
        )
        assertTrue(mathPrompt.contains("Mathematics Tutor"))
        assertTrue(mathPrompt.contains("2. **Step-by-Step Reasoning:**"))

        assertTrue(ModelManager.allModels().isNotEmpty())

        val convs = listOf(
            ChatConversationEntity(id = 1, userId = 1, title = "Kotlin Coroutines", isFavorite = false, updatedAt = 200),
            ChatConversationEntity(id = 2, userId = 1, title = "Pinned Architecture", isFavorite = true, updatedAt = 100)
        )
        val filtered = ConversationManager.filterAndSort(convs, query = "")
        assertEquals(2L, filtered.first().id)

        val err = AIErrorHandler.classify(httpCode = 503, rawMessage = "503 overloaded high demand")
        assertTrue(err.isRetryable)

        val searchIndex = buildNexoraGlobalSearchIndex()
        val divisionMatches = filterNexoraGlobalSearch(searchIndex, query = "NEXORA", selectedCategory = "Divisions")
        assertEquals(5, divisionMatches.size)
        val modeMatches = filterNexoraGlobalSearch(searchIndex, query = "Mathematics Tutor", selectedCategory = "AI Modes")
        assertTrue(modeMatches.any { it.title == "Mathematics Tutor" })
    }
}
