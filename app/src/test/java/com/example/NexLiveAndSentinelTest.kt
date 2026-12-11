package com.example

import com.example.academy.NexoraAcademyCurriculum
import com.example.prism.NexoraSentinelEngine
import com.example.prism.SentinelChain
import com.example.prism.SentinelRiskTier
import com.example.prism.SentinelSignalStatus
import com.example.prism.SentinelTargetType
import com.example.voice.HomeworkTutorMode
import com.example.voice.NexLiveBridge
import com.example.voice.NexLiveLanguageMode
import com.example.voice.NexLiveTranscriptEntry
import com.example.voice.NexLiveVoiceEngine
import com.example.voice.NexLiveVoicePersona
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class NexLiveAndSentinelTest {

    @Test
    fun nexLiveVoice_sanitizesMarkdownLatexAndUrlsForNaturalSpeech() {
        val raw = "**Ohm's Law** says $$\\frac{V}{I} = R$$ and $\\sqrt{16} = 4$. See https://example.com/physics for more `code`!"
        val clean = NexLiveVoiceEngine.sanitizeForSpeech(raw)

        assertFalse(clean.contains("**"))
        assertFalse(clean.contains("$$"))
        assertFalse(clean.contains("https://"))
        assertFalse(clean.contains("`"))
        assertTrue(clean.contains("V divided by I"))
        assertTrue(clean.contains("square root of 16"))
    }

    @Test
    fun nexLiveVoice_detectsEnglishHindiAndKannadaSpeech() {
        assertEquals(
            NexLiveLanguageMode.ENGLISH,
            NexLiveVoiceEngine.detectSpokenLanguage("Explain Newton's second law", NexLiveLanguageMode.AUTO)
        )
        assertEquals(
            NexLiveLanguageMode.HINDI,
            NexLiveVoiceEngine.detectSpokenLanguage("ओम का नियम क्या है?", NexLiveLanguageMode.AUTO)
        )
        assertEquals(
            NexLiveLanguageMode.HINDI,
            NexLiveVoiceEngine.detectSpokenLanguage("Ohm law kya hota hai batao", NexLiveLanguageMode.AUTO)
        )
        assertEquals(
            NexLiveLanguageMode.KANNADA,
            NexLiveVoiceEngine.detectSpokenLanguage("ನಮಸ್ಕಾರ, ಓಮ್ ನಿಯಮ ವಿವರಿಸಿ", NexLiveLanguageMode.AUTO)
        )
        assertEquals(
            NexLiveLanguageMode.KANNADA,
            NexLiveVoiceEngine.detectSpokenLanguage("Namaskara idu hege kelasa madutte", NexLiveLanguageMode.AUTO)
        )
    }

    @Test
    fun nexLiveVoice_injectsAcademyAndPrismContextAndBridgeHandoff() {
        val chapter = NexoraAcademyCurriculum.findChapterByCode("P10.2")
        assertNotNull(chapter)
        NexLiveBridge.setAcademyChapterContext(chapter!!)
        val (title, body) = NexLiveBridge.consumeContext()
        assertTrue(title!!.contains("P10.2"))
        assertTrue(body!!.contains("Electricity"))

        val context = NexLiveVoiceEngine.buildEcosystemContext(
            query = "How is Bitcoin doing today and explain Ohm's law?",
            pinnedContextTitle = title,
            pinnedContextBody = body
        )
        assertTrue(context.contains("NEXORA ACADEMY REFERENCE"))
        assertTrue(context.contains("NEXORA PRISM MARKET SNAPSHOT"))
        assertTrue(context.contains("PINNED ACTIVE CONTEXT"))

        val sysPrompt = NexLiveVoiceEngine.buildConversationalSystemInstruction(
            persona = NexLiveVoicePersona.SPARK,
            detectedLanguage = NexLiveLanguageMode.ENGLISH,
            ecosystemContext = context
        )
        assertTrue(sysPrompt.contains("Spark"))
        assertTrue(sysPrompt.contains("NexLive Voice"))
    }

    @Test
    fun nexLiveVoice_parsesCameraHomeworkStepsAndFormatsTutorVsFullNarration() {
        val rawVision = """
            PROBLEM: Solve 2x + 6 = 14
            STEP 1: Isolate the x term | Subtract 6 from both sides to get 2x equals 8.
            STEP 2: Solve for x | Divide both sides by 2 to get x equals 4.
            FINAL ANSWER: x = 4
        """.trimIndent()

        val tutorSession = NexLiveVoiceEngine.parseHomeworkVisionResponse(rawVision, HomeworkTutorMode.WALK_ME_THROUGH)
        assertEquals("Solve 2x + 6 = 14", tutorSession.recognizedProblem)
        assertEquals(2, tutorSession.steps.size)
        assertEquals("x = 4", tutorSession.finalAnswer)

        val step1Speech = NexLiveVoiceEngine.formatHomeworkSpokenNarration(tutorSession, 0)
        assertTrue(step1Speech.contains("Step 1"))
        assertTrue(step1Speech.contains("Does that step make sense"))

        val fullSession = tutorSession.copy(tutorMode = HomeworkTutorMode.FULL_SOLUTION)
        val fullSpeech = NexLiveVoiceEngine.formatHomeworkSpokenNarration(fullSession, 0)
        assertTrue(fullSpeech.contains("Step 1"))
        assertTrue(fullSpeech.contains("Step 2"))
        assertTrue(fullSpeech.contains("final answer"))

        val savedChat = NexLiveVoiceEngine.formatTranscriptForChatSave(
            entries = listOf(NexLiveTranscriptEntry("1", "You", "Solve this", true)),
            homeworkSession = tutorSession
        )
        assertTrue(savedChat.contains("Solve 2x + 6 = 14"))
        assertTrue(savedChat.contains("Final Answer: x = 4"))
    }

    @Test
    fun nexoraSentinel_evaluatesWethSolanaUsdcAndHighRiskHoneypotAcrossFourPillars() {
        val weth = NexoraSentinelEngine.evaluateAddressLocallyWithEvidence(
            address = NexoraSentinelEngine.WETH_ETHEREUM_ADDRESS,
            targetType = SentinelTargetType.TOKEN_CONTRACT,
            chain = SentinelChain.ETHEREUM
        )
        assertEquals(SentinelRiskTier.NO_FLAG_OBSERVED, weth.riskTier)
        assertEquals(4, weth.pillars.size)
        assertTrue("Expected 20+ signals", weth.totalSignals >= 20)
        assertEquals(100, weth.evidenceCoveragePct)
        assertTrue(weth.riskTier.actionBanner.contains("No match is not a clearance"))

        val usdc = NexoraSentinelEngine.evaluateAddressLocallyWithEvidence(
            address = NexoraSentinelEngine.SOLANA_USDC_ADDRESS,
            targetType = SentinelTargetType.TOKEN_CONTRACT,
            chain = SentinelChain.SOLANA
        )
        assertEquals(SentinelRiskTier.NO_FLAG_OBSERVED, usdc.riskTier)
        assertEquals(SentinelChain.SOLANA, usdc.chain)

        val honeypot = NexoraSentinelEngine.evaluateAddressLocallyWithEvidence(
            address = NexoraSentinelEngine.SAMPLE_HONEYPOT_ADDRESS,
            targetType = SentinelTargetType.TOKEN_CONTRACT,
            chain = SentinelChain.BNB_CHAIN
        )
        assertEquals(SentinelRiskTier.CRITICAL, honeypot.riskTier)
        assertTrue(honeypot.flaggedCount >= 15)
        assertTrue(honeypot.riskTier.actionBanner.contains("Block interaction"))

        // Unknown address offline should explicitly report CAUTION with UNKNOWN signals (never fake a PASS!)
        val unknownOffline = NexoraSentinelEngine.evaluateAddressLocallyWithEvidence(
            address = "0x1234567890abcdef1234567890abcdef12345678",
            targetType = SentinelTargetType.TOKEN_CONTRACT,
            chain = SentinelChain.BASE
        )
        assertEquals(SentinelRiskTier.CAUTION, unknownOffline.riskTier)
        assertTrue(unknownOffline.unknownCount >= 10)
        assertTrue(unknownOffline.pillars.flatMap { it.signals }.any { it.status == SentinelSignalStatus.UNKNOWN })

        val agentPrompt = NexoraSentinelEngine.buildAgentExplanationPrompt(honeypot)
        assertTrue(agentPrompt.contains("NEXORA SENTINEL"))
        assertTrue(agentPrompt.contains("CRITICAL"))
        assertTrue(agentPrompt.contains("No Match Is Not a Pass"))
    }

    @Test
    fun nexLiveVoice_recognizesVoiceControlsNavigationAndTacticalCommandsWhileRoutingQuestionsToAi() {
        val personaCmd = NexLiveVoiceEngine.parseCommand("Hey NexLive, please switch to Atlas")
        assertTrue(personaCmd is com.example.voice.NexLiveCommand.SwitchPersona)
        assertEquals(NexLiveVoicePersona.ATLAS, (personaCmd as com.example.voice.NexLiveCommand.SwitchPersona).persona)

        val speedCmd = NexLiveVoiceEngine.parseCommand("Speak faster", currentSpeed = 1.0f)
        assertTrue(speedCmd is com.example.voice.NexLiveCommand.SetSpeed)
        assertEquals(1.15f, (speedCmd as com.example.voice.NexLiveCommand.SetSpeed).speed, 0.001f)

        val langCmd = NexLiveVoiceEngine.parseCommand("Switch to Hindi")
        assertEquals(
            com.example.voice.NexLiveCommand.SetLanguage(NexLiveLanguageMode.HINDI),
            langCmd
        )

        val navAcademy = NexLiveVoiceEngine.parseCommand("Can you open Academy")
        assertTrue(navAcademy is com.example.voice.NexLiveCommand.NavigateToModule)
        assertEquals("nexora_academy", (navAcademy as com.example.voice.NexLiveCommand.NavigateToModule).route)

        val navStudio = NexLiveVoiceEngine.parseCommand("Open Studio")
        assertTrue(navStudio is com.example.voice.NexLiveCommand.NavigateToModule)
        assertEquals("create_center", (navStudio as com.example.voice.NexLiveCommand.NavigateToModule).route)

        val navNexarvis = NexLiveVoiceEngine.parseCommand("Go to Nexarvis")
        assertTrue(navNexarvis is com.example.voice.NexLiveCommand.NavigateToModule)
        assertEquals("nexarvis", (navNexarvis as com.example.voice.NexLiveCommand.NavigateToModule).route)

        val torchCmd = NexLiveVoiceEngine.parseCommand("Hey NexLive turn on the flashlight")
        assertTrue(torchCmd is com.example.voice.NexLiveCommand.DelegateTacticalCommand)

        val batteryCmd = NexLiveVoiceEngine.parseCommand("Check battery")
        assertTrue(batteryCmd is com.example.voice.NexLiveCommand.DelegateTacticalCommand)

        val timerCmd = NexLiveVoiceEngine.parseCommand("Set a timer for 5 minutes")
        assertTrue(timerCmd is com.example.voice.NexLiveCommand.DelegateTacticalCommand)

        // Open-ended questions must return null so they go straight to fast Gemini conversational AI
        val question = NexLiveVoiceEngine.parseCommand("Explain Newton's second law with an example")
        assertEquals(null, question)
    }

    @Test
    fun nexarvis_recognizesNaturalLanguageCommandsAndRoutesCleanlyThroughOrchestrator() {
        val registry = com.example.nexarvis.core.NexarvisToolRegistry()
        registry.register(
            com.example.nexarvis.core.NexarvisToolSpec(
                toolId = "core.tactical_command",
                displayName = "Tactical",
                description = "Tactical",
                capability = com.example.nexarvis.core.NexarvisCapabilityDomain.CORE,
                inputSchema = listOf(
                    com.example.nexarvis.core.NexarvisToolParameter("command", com.example.nexarvis.core.NexarvisParamType.STRING, true)
                ),
                outputSchema = "reply"
            )
        ) { com.example.nexarvis.core.NexarvisToolResult(true, "core.tactical_command", "OK") }

        val orchestrator = com.example.nexarvis.core.NexarvisIntelligenceOrchestrator(registry)

        // Wake phrase + polite prefix + hardware command
        val torchTask = orchestrator.planCommand("Hey NEXARVIS please turn on the flashlight")
        assertEquals(1, torchTask.steps.size)
        assertEquals("core.tactical_command", torchTask.steps[0].toolId)

        // Natural volume phrase
        val volTask = orchestrator.planCommand("Can you increase the volume")
        assertEquals("core.tactical_command", volTask.steps[0].toolId)

        // Android Wi-Fi settings must NOT be misrouted to Profile
        val wifiTask = orchestrator.planCommand("Open wifi settings")
        assertEquals("core.tactical_command", wifiTask.steps[0].toolId)

        // New Nexora screens: NexLive, Studio, Code Academy
        val nexLiveTask = orchestrator.planCommand("Open NexLive")
        assertEquals("core.open_screen", nexLiveTask.steps[0].toolId)
        assertEquals("voice_conversation", nexLiveTask.steps[0].arguments["route"])

        val studioTask = orchestrator.planCommand("Please open Studio")
        assertEquals("core.open_screen", studioTask.steps[0].toolId)
        assertEquals("create_center", studioTask.steps[0].arguments["route"])

        val codeAcademyTask = orchestrator.planCommand("Launch Code Academy")
        assertEquals("core.open_screen", codeAcademyTask.steps[0].toolId)
        assertEquals("code_academy", codeAcademyTask.steps[0].arguments["route"])

        // Algebra equation must go to AI instead of failing basic numeric calculator
        val algebraTask = orchestrator.planCommand("Solve x^2 - 5x + 6 = 0")
        assertEquals("nexora.ai_chat", algebraTask.steps[0].toolId)

        // Compound tactical + navigation command
        val compoundTask = orchestrator.planCommand("Turn on flashlight and open camera")
        assertEquals(2, compoundTask.steps.size)
        assertEquals("core.tactical_command", compoundTask.steps[0].toolId)
        assertEquals("core.open_screen", compoundTask.steps[1].toolId)
    }
}
