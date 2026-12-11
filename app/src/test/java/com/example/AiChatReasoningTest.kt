package com.example

import com.example.data.api.IntelligentAiEngine
import com.example.data.api.NexoraAiClient
import com.example.data.local.entity.ChatMessageEntity
import com.example.data.repository.AiRepository
import com.example.ui.screens.chat.parseThinkingAndContent
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AiChatReasoningTest {

    @Test
    fun resolvesModelAliasesToRealGeminiEndpoints() {
        assertEquals("gemini-2.5-flash", NexoraAiClient.resolveApiEndpointModel("nexora-reasoning"))
        assertEquals("gemini-2.5-flash", NexoraAiClient.resolveApiEndpointModel("claude-3-7-sonnet"))
        assertEquals("gemini-2.5-flash", NexoraAiClient.resolveApiEndpointModel("deepseek-r1"))
        assertEquals("gemini-2.5-flash", NexoraAiClient.resolveApiEndpointModel("gpt-4o"))
        assertEquals("gemini-2.5-flash", NexoraAiClient.resolveApiEndpointModel("nexora-smart"))
        assertEquals("gemini-2.5-flash", NexoraAiClient.resolveApiEndpointModel("gemini-3.5-flash"))
        assertEquals("gemini-2.5-flash", NexoraAiClient.resolveApiEndpointModel("gemini-2.0-flash"))
        assertEquals("gemini-2.5-flash-image", NexoraAiClient.resolveApiEndpointModel("nexora-image"))
    }

    @Test
    fun extractsRecommendedReplacementModelFrom404Error() {
        val sampleApiError = """
            {"error":{"code":404,"message":"This model models/gemini-2.0-flash is no longer available. Please update your code to use models/gemini-3.8-flash for the latest features and improvements."}}
        """.trimIndent()
        assertEquals("gemini-3.8-flash", NexoraAiClient.extractSuggestedModelFromError(sampleApiError))
    }

    @Test
    fun parsesLiveInProgressAndCompletedThinkingBlocks() {
        val inProgress = parseThinkingAndContent("<think>\nStep 1: Decomposing architecture constraints")
        assertTrue(inProgress.isThinkingInProgress)
        assertEquals("Step 1: Decomposing architecture constraints", inProgress.thought)
        assertEquals("", inProgress.answer)

        val completed = parseThinkingAndContent(
            "<think>\nChecked edge cases and complexity.\n</think>\n\n### Final Answer\nUse a priority queue."
        )
        assertFalse(completed.isThinkingInProgress)
        assertEquals("Checked edge cases and complexity.", completed.thought)
        assertEquals("### Final Answer\nUse a priority queue.", completed.answer)

        val plain = parseThinkingAndContent("Direct concise answer.")
        assertFalse(plain.isThinkingInProgress)
        assertNull(plain.thought)
        assertEquals("Direct concise answer.", plain.answer)
    }

    @Test
    fun buildsStrictlyAlternatingHistoryStrippingThinkAndSendingPlaceholders() {
        val history = listOf(
            ChatMessageEntity(id = 1, conversationId = 1, role = "user", content = "Hello"),
            ChatMessageEntity(
                id = 2,
                conversationId = 1,
                role = "model",
                content = "<think>Internal scratchpad</think>\n\nHi! How can I help?"
            ),
            ChatMessageEntity(id = 3, conversationId = 1, role = "model", content = "Extra follow-up note"),
            ChatMessageEntity(id = 4, conversationId = 1, role = "model", content = "", status = "SENDING"),
            ChatMessageEntity(id = 5, conversationId = 1, role = "user", content = "Compare SQL vs NoSQL")
        )

        val contents = AiRepository.buildAlternatingConversationContents(
            history = history,
            currentUserMessage = "Compare SQL vs NoSQL"
        )

        // Should have: user("Hello"), model(merged without <think>), user("Compare SQL vs NoSQL") without duplication
        assertEquals(3, contents.size)
        assertEquals("user", contents[0].role)
        assertEquals("model", contents[1].role)
        assertEquals("user", contents[2].role)

        val modelTexts = contents[1].parts.mapNotNull { it.text }.joinToString(" ")
        assertFalse(modelTexts.contains("Internal scratchpad"))
        assertTrue(modelTexts.contains("Hi! How can I help?"))
        assertTrue(modelTexts.contains("Extra follow-up note"))

        assertEquals(1, contents[2].parts.size)
        assertEquals("Compare SQL vs NoSQL", contents[2].parts.first().text)
    }

    @Test
    fun classifiesHighLevelReasoningLensesAccurately() {
        assertTrue(
            AiRepository.analyzePromptForHighLevelReasoning("Compare Kotlin Coroutines vs RxJava")
                .contains("COMPARATIVE DECISION ANALYSIS")
        )
        assertTrue(
            AiRepository.analyzePromptForHighLevelReasoning("Fix NullPointerException crash in RecyclerView")
                .contains("ROOT-CAUSE DIAGNOSTIC ANALYSIS")
        )
        assertTrue(
            AiRepository.analyzePromptForHighLevelReasoning("Solve 3x + 7 = 22")
                .contains("QUANTITATIVE & FORMAL DERIVATION")
        )
        assertTrue(
            AiRepository.analyzePromptForHighLevelReasoning("Architect a scalable chat backend")
                .contains("SYSTEMS & STRATEGIC ANALYSIS")
        )
    }

    @Test
    fun offlineEngineEmitsStructuredThinkingWhenDeepAnalystPromptRequestsIt() {
        val response = IntelligentAiEngine.generateAnswer(
            prompt = "Solve 2x + 4 = 12",
            systemPrompt = "Enclose internal analysis inside <think> and </think> tags."
        )
        val parsed = parseThinkingAndContent(response)
        assertFalse(parsed.isThinkingInProgress)
        assertTrue(!parsed.thought.isNullOrBlank())
        assertTrue(parsed.answer.contains("4.0"))
    }
}
