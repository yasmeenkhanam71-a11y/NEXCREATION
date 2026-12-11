package com.example.voice

import com.example.academy.AcademyChapter
import com.example.academy.NexoraAcademyCurriculum
import com.example.prism.NexoraPrismDeskEngine
import java.util.Locale

/**
 * Cross-tab handoff bridge so Nexora Academy ("Ask via NexLive Voice") or other tabs
 * can launch NexLive Voice pre-loaded with exact chapter / formula / topic context.
 */
object NexLiveBridge {
    @Volatile
    var pendingContextTitle: String? = null

    @Volatile
    var pendingContextBody: String? = null

    @Volatile
    var pendingStarterPrompt: String? = null

    fun setAcademyChapterContext(chapter: AcademyChapter) {
        pendingContextTitle = "${chapter.code} • ${chapter.title} (${chapter.grade.label})"
        pendingContextBody = buildString {
            appendLine("Active Nexora Academy Chapter: ${chapter.code} — ${chapter.title}")
            appendLine("Class/Level: ${chapter.grade.label} | Subject: ${chapter.subject.label} | Topic: ${chapter.topicTag}")
            appendLine("Summary: ${chapter.summary}")
            appendLine("Key Formulas: ${chapter.formulaSheet.joinToString("; ")}")
            chapter.coreConcepts.take(3).forEach { (k, v) ->
                appendLine("$k: $v")
            }
        }.trim()
        pendingStarterPrompt = null
    }

    fun consumeContext(): Pair<String?, String?> {
        val pair = pendingContextTitle to pendingContextBody
        pendingContextTitle = null
        pendingContextBody = null
        return pair
    }
}

enum class NexLiveVoicePersona(
    val id: String,
    val displayName: String,
    val tagline: String,
    val ttsPitch: Float,
    val defaultSpeed: Float,
    val stylePrompt: String
) {
    NOVA(
        id = "nova",
        displayName = "Nova",
        tagline = "Warm & Friendly",
        ttsPitch = 1.06f,
        defaultSpeed = 1.0f,
        stylePrompt = "Speak as Nova — warm, approachable, empathetic, and encouraging like a helpful human friend."
    ),
    ATLAS(
        id = "atlas",
        displayName = "Atlas",
        tagline = "Calm & Deep",
        ttsPitch = 0.86f,
        defaultSpeed = 0.96f,
        stylePrompt = "Speak as Atlas — calm, grounded, steady, and reassuring with thoughtful clarity."
    ),
    SPARK(
        id = "spark",
        displayName = "Spark",
        tagline = "Energetic Tutor",
        ttsPitch = 1.12f,
        defaultSpeed = 1.06f,
        stylePrompt = "Speak as Spark — upbeat, motivating, clear Socratic tutor who breaks hard concepts into memorable analogies."
    ),
    SAGE(
        id = "sage",
        displayName = "Sage",
        tagline = "Concise Executive",
        ttsPitch = 0.96f,
        defaultSpeed = 1.04f,
        stylePrompt = "Speak as Sage — crisp, razor-sharp, executive-level clarity with zero fluff."
    )
}

enum class NexLiveOrbState(val statusLabel: String) {
    LISTENING("Listening..."),
    THINKING("Thinking..."),
    SPEAKING("Speaking..."),
    PAUSED_MUTED("Paused / Muted")
}

enum class NexLiveLanguageMode(val code: String, val label: String, val ttsLocaleTag: String) {
    AUTO("en-IN", "Auto (EN/HI/KN)", "en-IN"),
    ENGLISH("en-US", "English", "en-US"),
    HINDI("hi-IN", "हिन्दी (Hindi)", "hi-IN"),
    KANNADA("kn-IN", "ಕನ್ನಡ (Kannada)", "kn-IN")
}

enum class HomeworkTutorMode(val label: String) {
    WALK_ME_THROUGH("Walk Me Through (Tutor Mode)"),
    FULL_SOLUTION("Full Solution")
}

data class HomeworkStep(
    val stepNumber: Int,
    val title: String,
    val writtenExplanation: String,
    val spokenExplanation: String
)

data class HomeworkSolutionSession(
    val recognizedProblem: String,
    val steps: List<HomeworkStep>,
    val finalAnswer: String,
    val tutorMode: HomeworkTutorMode
)

data class NexLiveTranscriptEntry(
    val id: String,
    val speaker: String,
    val text: String,
    val isUser: Boolean,
    val timestampMs: Long = System.currentTimeMillis()
)

/**
 * Deterministic instant commands recognized natively inside NexLive Voice before calling cloud AI.
 */
sealed class NexLiveCommand {
    data class SwitchPersona(val persona: NexLiveVoicePersona) : NexLiveCommand()
    data class SetSpeed(val speed: Float, val description: String) : NexLiveCommand()
    data class SetLanguage(val language: NexLiveLanguageMode) : NexLiveCommand()
    data class ToggleCaptions(val enabled: Boolean) : NexLiveCommand()
    data object OpenHomeworkScanner : NexLiveCommand()
    data object SaveTranscript : NexLiveCommand()
    data object PauseOrMute : NexLiveCommand()
    data object EndSession : NexLiveCommand()
    data class NavigateToModule(val route: String, val label: String) : NexLiveCommand()
    data class DelegateTacticalCommand(val rawCommand: String) : NexLiveCommand()
}

object NexLiveVoiceEngine {

    val QUICK_STARTER_CHIPS: List<Pair<String, String>> = listOf(
        "Ask me anything" to "Hi NexLive! What are three fascinating science facts I can share today?",
        "Battery & status" to "Check battery and system status",
        "Flashlight toggle" to "Toggle flashlight",
        "Open Academy" to "Open Academy",
        "Quiz me" to "Quiz me with a quick Class 10 Science and Maths diagnostic question and wait for my answer.",
        "Market brief" to "Give me a crisp spoken brief on how Bitcoin, Ethereum, and Solana are doing today in Nexora Prism."
    )

    val SPEED_PRESETS: List<Float> = listOf(0.85f, 1.0f, 1.15f, 1.25f)

    private val wakePrefixRegex = Regex(
        pattern = "^(?:hey|ok|okay|yo|hello|hi)?\\s*(?:nexlive|nex\\s*live|nexora|nexarvis|assistant)[,:;\\-\\s]+",
        option = RegexOption.IGNORE_CASE
    )
    private val politePrefixRegex = Regex(
        pattern = "^(?:please|can you|could you|would you|will you|kindly|i want to|i want you to)\\s+",
        option = RegexOption.IGNORE_CASE
    )

    fun stripCommandPrefix(raw: String): String {
        var result = raw.trim()
        repeat(2) {
            result = result.replace(wakePrefixRegex, "").trim()
            result = result.replace(politePrefixRegex, "").trim()
        }
        return result
    }

    /**
     * Recognizes voice-control, app-navigation, and device/tactical commands spoken or typed in NexLive.
     * Returns null for open-ended questions so they go straight to fast Gemini conversational AI.
     */
    fun parseCommand(rawInput: String, currentSpeed: Float = 1.0f): NexLiveCommand? {
        val cleaned = stripCommandPrefix(rawInput)
        if (cleaned.isBlank()) return null
        val lower = cleaned.lowercase(Locale.US)

        // 1. Voice persona switching
        val personaVerb = lower.contains("switch") || lower.contains("change") || lower.contains("use ") || lower.contains("voice") || lower.contains("persona")
        if (personaVerb || lower in setOf("nova", "atlas", "spark", "sage")) {
            when {
                lower.contains("atlas") -> return NexLiveCommand.SwitchPersona(NexLiveVoicePersona.ATLAS)
                lower.contains("spark") -> return NexLiveCommand.SwitchPersona(NexLiveVoicePersona.SPARK)
                lower.contains("sage") -> return NexLiveCommand.SwitchPersona(NexLiveVoicePersona.SAGE)
                lower.contains("nova") -> return NexLiveCommand.SwitchPersona(NexLiveVoicePersona.NOVA)
            }
        }

        // 2. Voice speed control
        if (lower.contains("speak faster") || lower.contains("talk faster") || lower.contains("faster speed") || lower == "faster") {
            val next = SPEED_PRESETS.firstOrNull { it > currentSpeed + 0.01f } ?: SPEED_PRESETS.last()
            return NexLiveCommand.SetSpeed(next, "Speed increased to ${next}x.")
        }
        if (lower.contains("speak slower") || lower.contains("talk slower") || lower.contains("slower speed") || lower == "slower") {
            val next = SPEED_PRESETS.lastOrNull { it < currentSpeed - 0.01f } ?: SPEED_PRESETS.first()
            return NexLiveCommand.SetSpeed(next, "Speed lowered to ${next}x.")
        }
        if (lower.contains("normal speed") || lower.contains("reset speed") || lower.contains("default speed")) {
            return NexLiveCommand.SetSpeed(1.0f, "Speech speed reset to 1.0x.")
        }
        val explicitSpeed = Regex("(?:speed|rate).*?(0\\.85|1\\.0|1\\.15|1\\.25|0\\.9|1\\.2)").find(lower)
        if (explicitSpeed != null) {
            val requested = explicitSpeed.groupValues[1].toFloatOrNull() ?: 1.0f
            val snapped = SPEED_PRESETS.minByOrNull { kotlin.math.abs(it - requested) } ?: 1.0f
            return NexLiveCommand.SetSpeed(snapped, "Speech speed set to ${snapped}x.")
        }

        // 3. Language switching
        if (lower.contains("speak in hindi") || lower.contains("switch to hindi") || lower == "hindi mode") {
            return NexLiveCommand.SetLanguage(NexLiveLanguageMode.HINDI)
        }
        if (lower.contains("speak in kannada") || lower.contains("switch to kannada") || lower == "kannada mode") {
            return NexLiveCommand.SetLanguage(NexLiveLanguageMode.KANNADA)
        }
        if (lower.contains("speak in english") || lower.contains("switch to english") || lower == "english mode") {
            return NexLiveCommand.SetLanguage(NexLiveLanguageMode.ENGLISH)
        }
        if (lower.contains("auto language") || lower.contains("switch to auto")) {
            return NexLiveCommand.SetLanguage(NexLiveLanguageMode.AUTO)
        }

        // 4. Captions, Homework Scanner, Transcript Save, Mute, End Call
        if (lower.contains("hide caption") || lower.contains("captions off") || lower.contains("turn off caption")) {
            return NexLiveCommand.ToggleCaptions(false)
        }
        if (lower.contains("show caption") || lower.contains("captions on") || lower.contains("turn on caption")) {
            return NexLiveCommand.ToggleCaptions(true)
        }
        if (lower.contains("scan problem") || lower.contains("homework scanner") || lower.contains("homework solver") || lower.contains("scan homework")) {
            return NexLiveCommand.OpenHomeworkScanner
        }
        if (lower.contains("save to chat") || lower.contains("save transcript") || lower.contains("save conversation")) {
            return NexLiveCommand.SaveTranscript
        }
        if (lower in setOf("pause", "pause listening", "mute mic", "mute microphone", "stop listening", "hold on", "be quiet")) {
            return NexLiveCommand.PauseOrMute
        }
        if (lower in setOf("end call", "hang up", "close nexlive", "exit nexlive", "exit voice", "bye nexlive", "stop call")) {
            return NexLiveCommand.EndSession
        }

        // 5. Direct Nexora app screen navigation
        val navVerbs = listOf("open ", "go to ", "switch to ", "launch ", "show ", "take me to ", "navigate to ", "start ")
        if (navVerbs.any { lower.startsWith(it) }) {
            val target = lower.replace(Regex("^(?:open|go to|switch to|launch|show|take me to|navigate to|start)\\s+"), "").trim()
            val routePair = when {
                target.contains("code academy") || target.contains("coding academy") -> "code_academy" to "Code Academy"
                target.contains("academy") || target.contains("science") || target.contains("textbook") -> "nexora_academy" to "Nexora Academy"
                target.contains("prism") || target.contains("crypto") || target.contains("market") -> "nexora_prism" to "Nexora Prism"
                target.contains("nexarvis") || target.contains("command cent") || target.contains("jarvis") -> "nexarvis" to "NEXARVIS Command Centre"
                target.contains("tools") || target.contains("quick tool") -> "nexora_tools" to "Nexora Tools"
                target.contains("prompt generator") || target.contains("prompt studio") -> "prompt_generator" to "Prompt Generator"
                target.contains("app builder") || target.contains("website builder") -> "app_web_studio" to "App & Website Builder"
                target.contains("studio") || target.contains("create center") -> "create_center" to "Nexora Studio"
                target.contains("flashcard") -> "flashcards" to "Flashcards Studio"
                target.contains("camera") || target.contains("vision") -> "camera_vision" to "Camera Vision"
                target.contains("solution") -> "nexora_solutions" to "Nexora Solutions"
                target.contains("lab") -> "nexora_labs" to "Nexora Labs"
                target.contains("automation") || target.contains("workflow") -> "automation_studio" to "Automation Studio"
                target.contains("device control") -> "device_control" to "Device Control"
                target.contains("agent") -> "agent_mode" to "AI Agents"
                target.contains("chat") -> "chat" to "Nexora Chat"
                target.contains("profile") || target.contains("account") -> "profile" to "Profile & Settings"
                target == "home" || target.contains("dashboard") -> "dashboard" to "Home Dashboard"
                else -> null
            }
            if (routePair != null) {
                return NexLiveCommand.NavigateToModule(routePair.first, routePair.second)
            }
        }

        // 6. Delegate real device, hardware, timer, alarm, telemetry, math, & plugin commands to NEXARVIS engine
        val parsedTactical = com.example.service.NexarvisCommandParser.parse(cleaned)
        if (parsedTactical !is com.example.service.NexarvisIntent.AiIntelligenceQuery) {
            return NexLiveCommand.DelegateTacticalCommand(cleaned)
        }

        return null
    }

    /**
     * Strips raw markdown, LaTeX delimiters, asterisks, code ticks, and URLs so NexLive Voice
     * always sounds natural and conversational aloud.
     */
    fun sanitizeForSpeech(raw: String): String {
        return raw
            .replace(Regex("""<think>[\s\S]*?</think>""", RegexOption.IGNORE_CASE), "")
            .replace(Regex("""https?://\S+"""), "")
            .replace(Regex("""```[\s\S]*?```"""), "the code snippet shown on screen")
            .replace(Regex("""`([^`]+)`"""), "$1")
            .replace(Regex("""\\frac\{([^}]+)\}\{([^}]+)\}"""), "$1 divided by $2")
            .replace(Regex("""\\sqrt\{([^}]+)\}"""), "square root of $1")
            .replace("\\times", " times ")
            .replace("\\cdot", " times ")
            .replace("\\pi", " pi ")
            .replace("\\theta", " theta ")
            .replace("\\pm", " plus or minus ")
            .replace(Regex("""\$\$?"""), "")
            .replace(Regex("""\*\*([^*]+)\*\*"""), "$1")
            .replace(Regex("""\*([^*]+)\*"""), "$1")
            .replace(Regex("""__([^_]+)__"""), "$1")
            .replace(Regex("""(?m)^\s*#{1,6}\s*"""), "")
            .replace(Regex("""(?m)^\s*[-*•]\s+"""), "")
            .replace(Regex("""[\[\]{}|~^]"""), " ")
            .replace(Regex("""\s{2,}"""), " ")
            .trim()
    }

    /**
     * Automatically detects English, Hindi (Devanagari or Hinglish), or Kannada (script or Romanized)
     * so TTS locale and system prompt reply naturally in the user's spoken language.
     */
    fun detectSpokenLanguage(utterance: String, selectedMode: NexLiveLanguageMode): NexLiveLanguageMode {
        if (selectedMode != NexLiveLanguageMode.AUTO) return selectedMode
        val text = utterance.trim()
        if (text.any { it in '\u0900'..'\u097F' }) return NexLiveLanguageMode.HINDI
        if (text.any { it in '\u0C80'..'\u0CFF' }) return NexLiveLanguageMode.KANNADA

        val lower = text.lowercase(Locale.US)
        val hindiHints = listOf("kya ", "kaise ", "samjhao", "batao", "hindi", "mera ", "hai?", "kyun ", "namaste")
        if (hindiHints.any { lower.contains(it) }) return NexLiveLanguageMode.HINDI

        val kannadaHints = listOf("hege ", "yenu ", "helu", "kannada", "nanna ", "namaskara", "yakke ")
        if (kannadaHints.any { lower.contains(it) }) return NexLiveLanguageMode.KANNADA

        return NexLiveLanguageMode.ENGLISH
    }

    /**
     * Enriches any spoken question with live context from Nexora Academy chapters & formulas
     * and Nexora Prism market data when relevant.
     */
    fun buildEcosystemContext(
        query: String,
        pinnedContextTitle: String? = null,
        pinnedContextBody: String? = null
    ): String {
        val lower = query.lowercase(Locale.US)
        val sections = mutableListOf<String>()

        if (!pinnedContextBody.isNullOrBlank()) {
            sections.add("PINNED ACTIVE CONTEXT (${pinnedContextTitle ?: "Nexora Workspace"}):\n$pinnedContextBody")
        }

        // Match Nexora Academy chapters & formulas
        val matchedChapters = NexoraAcademyCurriculum.CHAPTERS.filter { ch ->
            lower.contains(ch.code.lowercase(Locale.US)) ||
                lower.contains(ch.title.lowercase(Locale.US)) ||
                lower.contains(ch.topicTag.lowercase(Locale.US)) ||
                (lower.contains("ohm") && ch.title.contains("Electricity", ignoreCase = true)) ||
                (lower.contains("trigonometr") && ch.title.contains("Trigonometr", ignoreCase = true)) ||
                (lower.contains("quadratic") && ch.title.contains("Quadratic", ignoreCase = true)) ||
                (lower.contains("calculus") && ch.topicTag.equals("Calculus", ignoreCase = true)) ||
                (lower.contains("newton") && ch.topicTag.contains("Forces", ignoreCase = true)) ||
                (lower.contains("cell") && ch.topicTag.contains("Cell", ignoreCase = true)) ||
                (lower.contains("class 10") && ch.grade.label.contains("10")) ||
                (lower.contains("pu 1") && ch.grade.label.contains("PU 1")) ||
                (lower.contains("pu 2") && ch.grade.label.contains("PU 2"))
        }.take(2)

        if (matchedChapters.isNotEmpty()) {
            val academyBlock = matchedChapters.joinToString("\n") { ch ->
                "- [${ch.code}] ${ch.title} (${ch.grade.label} ${ch.subject.label}): ${ch.summary} Formulas: ${ch.formulaSheet.take(3).joinToString("; ")}"
            }
            sections.add("NEXORA ACADEMY REFERENCE:\n$academyBlock")
        }

        // Match Nexora Prism live/cached market context
        val marketKeywords = listOf("bitcoin", "btc", "ethereum", "eth", "solana", "sol", "crypto", "market", "prism", "price", "brief", "usdc", "bnb")
        if (marketKeywords.any { lower.contains(it) }) {
            val snapshot = NexoraPrismDeskEngine.fallbackSnapshot()
            val topSummary = snapshot.assets.take(6).joinToString("; ") { a ->
                val sign = if (a.change24hPct >= 0) "+" else ""
                "${a.name} (${a.symbol}): ${NexoraPrismDeskEngine.formatPriceUsd(a.priceUsd)} (${sign}${String.format(Locale.US, "%.1f", a.change24hPct)}% 24h, Prism Score ${a.prismScore.total}/100)"
            }
            sections.add(
                "NEXORA PRISM MARKET SNAPSHOT (${snapshot.lastUpdatedLabel}): $topSummary. " +
                    "Market breadth: ${snapshot.upBreadthPct}% up. 24h spot volume: ${NexoraPrismDeskEngine.formatCompactUsd(snapshot.totalVolume24hUsd)}."
            )
        }

        return sections.joinToString("\n\n")
    }

    fun buildConversationalSystemInstruction(
        persona: NexLiveVoicePersona,
        detectedLanguage: NexLiveLanguageMode,
        ecosystemContext: String
    ): String {
        val languageDirective = when (detectedLanguage) {
            NexLiveLanguageMode.HINDI -> "Reply naturally in conversational Hindi (or natural Hinglish matching the speaker)."
            NexLiveLanguageMode.KANNADA -> "Reply naturally in conversational Kannada (or natural Kanglish matching the speaker)."
            else -> "Reply naturally in clear, conversational English (matching any mixed language spoken by the user)."
        }

        return buildString {
            appendLine("You are NexLive Voice, the real-time conversational AI inside NEXORA AI.")
            appendLine(persona.stylePrompt)
            appendLine(languageDirective)
            appendLine("UNIVERSAL VOICE RULES:")
            appendLine("1. Answer ANY topic accurately: everyday life, Class 6 to PU 2 Maths & Science, coding, creative ideas, or live crypto/market briefs.")
            appendLine("2. Speak like a natural human conversation: warm, concise (2 to 4 crisp sentences unless asked for a detailed walkthrough), zero markdown asterisks, zero raw symbols, zero URLs.")
            appendLine("3. End naturally so the user can effortlessly interrupt or ask a follow-up.")
            if (ecosystemContext.isNotBlank()) {
                appendLine()
                appendLine("USE THIS LIVE NEXORA ECOSYSTEM CONTEXT WHEN RELEVANT:")
                appendLine(ecosystemContext)
            }
        }.trim()
    }

    fun buildHomeworkVisionPrompt(tutorMode: HomeworkTutorMode): String {
        val modeNote = if (tutorMode == HomeworkTutorMode.WALK_ME_THROUGH) {
            "Break the solution into 3 to 5 clear bite-sized teaching steps suitable for one-step-at-a-time tutoring."
        } else {
            "Provide a clear, complete step-by-step solution from start to finish."
        }
        return """
            You are NexLive Voice Camera Homework Solver.
            Inspect the handwritten or printed math/science problem in this image carefully.
            $modeNote

            IMPORTANT: Use plain, spoken-friendly math wording (say "x squared", "divided by", "equals" — NO raw LaTeX backslashes or markdown asterisks).

            Format your response strictly with these labels so the app can render interactive step cards:
            PROBLEM: <exact transcribed equation or question in clean readable text>
            STEP 1: <Short title> | <Clear explanation of step 1>
            STEP 2: <Short title> | <Clear explanation of step 2>
            STEP 3: <Short title> | <Clear explanation of step 3>
            FINAL ANSWER: <concise final answer with units if applicable>
        """.trimIndent()
    }

    /**
     * Parses a structured Gemini Vision response into clean step-by-step cards for the
     * on-screen glassmorphism Homework Solver overlay & TTS narrator.
     */
    fun parseHomeworkVisionResponse(
        rawResponse: String,
        tutorMode: HomeworkTutorMode
    ): HomeworkSolutionSession {
        val cleaned = rawResponse.replace(Regex("""<think>[\s\S]*?</think>"""), "").trim()
        val lines = cleaned.lines().map { it.trim() }.filter { it.isNotEmpty() }

        var problem = ""
        var finalAnswer = ""
        val steps = mutableListOf<HomeworkStep>()

        val stepRegex = Regex("""^STEP\s*(\d+)\s*[:.\-]\s*(.+)$""", RegexOption.IGNORE_CASE)
        lines.forEach { line ->
            when {
                line.startsWith("PROBLEM:", ignoreCase = true) -> {
                    problem = sanitizeForSpeech(line.substringAfter(":"))
                }
                line.startsWith("FINAL ANSWER:", ignoreCase = true) -> {
                    finalAnswer = sanitizeForSpeech(line.substringAfter(":"))
                }
                else -> {
                    val match = stepRegex.find(line)
                    if (match != null) {
                        val num = match.groupValues[1].toIntOrNull() ?: (steps.size + 1)
                        val body = match.groupValues[2].trim()
                        val (title, expl) = if (body.contains("|")) {
                            sanitizeForSpeech(body.substringBefore("|")) to sanitizeForSpeech(body.substringAfter("|"))
                        } else {
                            "Step $num" to sanitizeForSpeech(body)
                        }
                        steps.add(
                            HomeworkStep(
                                stepNumber = num,
                                title = title.ifBlank { "Step $num" },
                                writtenExplanation = expl,
                                spokenExplanation = "Step $num, $title. $expl"
                            )
                        )
                    }
                }
            }
        }

        if (problem.isBlank()) {
            problem = sanitizeForSpeech(lines.firstOrNull() ?: "Scanned Homework Problem")
        }
        if (steps.isEmpty()) {
            val paragraphs = cleaned.split(Regex("""\n{2,}|(?<=[.!?])\s+(?=[A-Z0-9])"""))
                .map { sanitizeForSpeech(it) }
                .filter { it.length > 8 }
                .take(4)
            if (paragraphs.isNotEmpty()) {
                paragraphs.forEachIndexed { idx, para ->
                    steps.add(
                        HomeworkStep(
                            stepNumber = idx + 1,
                            title = "Step ${idx + 1}",
                            writtenExplanation = para,
                            spokenExplanation = "Step ${idx + 1}. $para"
                        )
                    )
                }
            } else {
                steps.add(
                    HomeworkStep(
                        stepNumber = 1,
                        title = "Solution Walkthrough",
                        writtenExplanation = sanitizeForSpeech(cleaned).ifBlank {
                            "Could not read the problem clearly. Try holding the camera steady in bright lighting and rescanning."
                        },
                        spokenExplanation = sanitizeForSpeech(cleaned).ifBlank {
                            "I could not read the problem clearly. Please try scanning again with brighter lighting."
                        }
                    )
                )
            }
        }
        if (finalAnswer.isBlank()) {
            finalAnswer = steps.last().writtenExplanation.take(120)
        }

        return HomeworkSolutionSession(
            recognizedProblem = problem,
            steps = steps,
            finalAnswer = finalAnswer,
            tutorMode = tutorMode
        )
    }

    fun formatHomeworkSpokenNarration(session: HomeworkSolutionSession, stepIndex: Int): String {
        return if (session.tutorMode == HomeworkTutorMode.WALK_ME_THROUGH) {
            val step = session.steps.getOrNull(stepIndex) ?: return "We finished all steps! The final answer is ${session.finalAnswer}."
            val prefix = if (stepIndex == 0) "I see the problem: ${session.recognizedProblem}. Let's walk through it together. " else ""
            val suffix = if (stepIndex == session.steps.lastIndex) {
                " That gives our final answer: ${session.finalAnswer}. Awesome work!"
            } else {
                " Does that step make sense? Tap Next Step or say continue when you are ready."
            }
            sanitizeForSpeech("$prefix${step.spokenExplanation}$suffix")
        } else {
            val allSteps = session.steps.joinToString(" ") { it.spokenExplanation }
            sanitizeForSpeech(
                "I read the problem: ${session.recognizedProblem}. Here is the full solution. $allSteps Therefore, the final answer is ${session.finalAnswer}."
            )
        }
    }

    fun formatTranscriptForChatSave(
        entries: List<NexLiveTranscriptEntry>,
        homeworkSession: HomeworkSolutionSession? = null
    ): String = buildString {
        appendLine("NexLive Voice Session Transcript")
        appendLine("----------------------------------------")
        homeworkSession?.let { hw ->
            appendLine("Camera Homework Solver:")
            appendLine("Problem: ${hw.recognizedProblem}")
            hw.steps.forEach { s ->
                appendLine("Step ${s.stepNumber} (${s.title}): ${s.writtenExplanation}")
            }
            appendLine("Final Answer: ${hw.finalAnswer}")
            appendLine()
        }
        entries.forEach { e ->
            appendLine("${e.speaker}: ${e.text}")
        }
    }.trim()
}
