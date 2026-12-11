package com.example.prompt

/**
 * Pure-Kotlin AI Prompt Engineering & Generation engine for Nexora AI.
 * Supports 7 prompt categories, 5 engineering frameworks, tone/detail/format controls,
 * Gemini prompt synthesis requests, instant offline expert fallback, and quality scoring.
 */
enum class PromptCategory(
    val label: String,
    val shortLabel: String,
    val targetModels: String,
    val placeholderIdea: String,
    val quickTemplates: List<Pair<String, String>>
) {
    IMAGE_ART(
        label = "Image & Art",
        shortLabel = "Image",
        targetModels = "Imagen • Midjourney • Flux",
        placeholderIdea = "e.g., Futuristic cyberpunk library floating above rain-lit Tokyo clouds",
        quickTemplates = listOf(
            "3D Cyber Portrait" to "A futuristic explorer in matte obsidian armor standing in a neon holographic observatory",
            "Product Hero Shot" to "Minimalist titanium smartwatch suspended over dark volcanic glass with cyan rim lighting",
            "Architectural Concept" to "Biophilic glass skyscraper spiraling upward with waterfalls and golden sunset reflections"
        )
    ),
    VIDEO_FILM(
        label = "Video & Film",
        shortLabel = "Video",
        targetModels = "Veo • Flow • Sora • Runway",
        placeholderIdea = "e.g., Slow drone orbit around an ancient lighthouse during a glowing aurora storm",
        quickTemplates = listOf(
            "Orbital Drone Reveal" to "Slow sweeping aerial drone reveal of a neon cliffside city rising out of coastal mist at dawn",
            "Anamorphic Tracking" to "Low-angle tracking shot following a sleek electric supercar carving through rain-soaked mountain hairpins",
            "Sci-Fi Macro Intro" to "Macro dolly push-in on a glowing quantum crystal activating inside a zero-gravity research chamber"
        )
    ),
    CHAT_REASONING(
        label = "Chat & Strategy",
        shortLabel = "Chat",
        targetModels = "Gemini • GPT • Claude",
        placeholderIdea = "e.g., Act as a startup CTO and create a 90-day technical roadmap for an AI SaaS",
        quickTemplates = listOf(
            "Executive Strategist" to "Design a 90-day go-to-market and product roadmap for launching a mobile productivity startup",
            "Decision Matrix" to "Compare 3 architectural options with risk trade-offs, cost impact, and a clear final recommendation",
            "Interview Coach" to "Run a realistic senior engineering system-design mock interview with adaptive follow-up questions"
        )
    ),
    CODE_APPS(
        label = "Code & Apps",
        shortLabel = "Code",
        targetModels = "Kotlin • Python • React • SQL",
        placeholderIdea = "e.g., Build an offline-first Jetpack Compose expense tracker with clean MVVM architecture",
        quickTemplates = listOf(
            "Compose MVVM Screen" to "Architect a responsive Jetpack Compose dashboard with StateFlow, Material 3 theming, and unit tests",
            "API & Security Audit" to "Review a REST API service for latency bottlenecks, authentication flaws, and edge-case error handling",
            "Python Automation" to "Write a modular Python data pipeline that cleans CSV datasets, detects anomalies, and exports summary charts"
        )
    ),
    MUSIC_AUDIO(
        label = "Music & Audio",
        shortLabel = "Music",
        targetModels = "Suno • Udio • Sound Design",
        placeholderIdea = "e.g., Uplifting synthwave focus instrumental with warm analog arpeggios at 104 BPM",
        quickTemplates = listOf(
            "Deep Focus Synthwave" to "Atmospheric night-drive synthwave instrumental at 102 BPM with lush Juno pads and crisp pulse bass",
            "Cinematic Trailer Score" to "Hybrid orchestral sci-fi score building from solitary cello harmonics to thunderous taiko brass climax",
            "Lo-Fi Rain Study Beat" to "Warm dusty vinyl lo-fi hip-hop beat at 78 BPM with mellow Rhodes chords and soft rain ambience"
        )
    ),
    WRITING_MARKETING(
        label = "Writing & Copy",
        shortLabel = "Writing",
        targetModels = "Landing Pages • Ads • Scripts",
        placeholderIdea = "e.g., High-converting launch announcement and landing page copy for a smart study app",
        quickTemplates = listOf(
            "App Launch Copy" to "Write punchy App Store & Play Store positioning copy highlighting speed, privacy, and everyday value",
            "Short-Form Video Hook" to "Create a 45-second viral product demo script with a 3-second scroll-stopping hook and clear CTA",
            "Thought Leadership Post" to "Draft an insightful founder article breaking down practical AI workflows without buzzwords"
        )
    ),
    STUDY_RESEARCH(
        label = "Study & Research",
        shortLabel = "Study",
        targetModels = "Science • Maths • Exam Prep",
        placeholderIdea = "e.g., Teach quantum tunneling intuitively from scratch with visual analogies and 5 quiz questions",
        quickTemplates = listOf(
            "Feynman Concept Guide" to "Explain electromagnetism from first principles using everyday analogies, worked equations, and self-test checks",
            "Exam Revision Sheet" to "Synthesize a high-yield revision cheat sheet covering key formulas, common traps, and 5 practice problems",
            "Literature Synthesis" to "Structure a rigorous research brief comparing methodologies, open questions, and verifiable citations"
        )
    )
}

enum class PromptFramework(
    val label: String,
    val description: String
) {
    STRUCTURED_PRO("Structured Pro", "Role, Objective, Context, Constraints & Output Format"),
    CINEMATIC_VISUAL("Visual Director", "Subject, Composition, Camera, Lighting, Texture & Mood"),
    CHAIN_OF_THOUGHT("Deep Reasoning", "Step-by-step analysis, trade-offs & verification"),
    CREATIVE_STORY("Vivid Creative", "Atmospheric storytelling, sensory detail & rhythm"),
    CONCISE_SHARP("Concise & Sharp", "Ultra-dense, high-signal single-block prompt")
}

enum class PromptDetailLevel(val label: String) {
    COMPACT("Compact"),
    BALANCED("Balanced"),
    ULTRA_DETAILED("Ultra-Detailed")
}

enum class PromptOutputFormat(val label: String) {
    READY_PROMPT("Ready-to-Paste"),
    SYSTEM_AND_USER("System + User"),
    PROMPT_WITH_NEGATIVE("Prompt + Negative"),
    JSON_SPEC("JSON Spec"),
    STEP_BLUEPRINT("Step Blueprint")
}

data class PromptGeneratorConfig(
    val category: PromptCategory = PromptCategory.CHAT_REASONING,
    val rawIdea: String = "",
    val framework: PromptFramework = PromptFramework.STRUCTURED_PRO,
    val tone: String = "Professional",
    val detailLevel: PromptDetailLevel = PromptDetailLevel.BALANCED,
    val outputFormat: PromptOutputFormat = PromptOutputFormat.READY_PROMPT,
    val customPersona: String = "",
    val avoidConstraints: String = ""
)

data class PromptQualityReport(
    val score: Int,
    val label: String,
    val checks: List<String>
)

data class GeneratedPromptItem(
    val id: String,
    val title: String,
    val category: PromptCategory,
    val framework: PromptFramework,
    val tone: String,
    val rawIdea: String,
    val generatedPrompt: String,
    val qualityScore: Int,
    val createdAtLabel: String,
    val isStarred: Boolean = false
)

object NexoraPromptGeneratorEngine {

    val TONES: List<String> = listOf(
        "Professional",
        "Cinematic",
        "Futuristic",
        "Creative",
        "Academic",
        "Minimalist",
        "Dramatic",
        "Friendly"
    )

    const val GEMINI_SYSTEM_INSTRUCTION: String =
        "You are Nexora AI's Principal Prompt Engineer. " +
            "Transform the user's rough idea and settings into an elite, immediately copy-pasteable master prompt tailored to the chosen category, framework, tone, detail level, and output format. " +
            "Do NOT answer the prompt itself — ONLY output the engineered prompt ready to paste into an AI model. " +
            "Keep it crisp, specific, unambiguous, and free of filler preamble like 'Here is your prompt:'."

    fun buildGeminiRequest(config: PromptGeneratorConfig): String {
        val cleanedIdea = config.rawIdea.trim().ifBlank {
            config.category.quickTemplates.first().second
        }
        return buildString {
            appendLine("Target Category: ${config.category.label} (${config.category.targetModels})")
            appendLine("Prompt Framework: ${config.framework.label} — ${config.framework.description}")
            appendLine("Tone & Style: ${config.tone}")
            appendLine("Detail Depth: ${config.detailLevel.label}")
            appendLine("Requested Output Format: ${config.outputFormat.label}")
            if (config.customPersona.isNotBlank()) {
                appendLine("Preferred Role / Persona: ${config.customPersona.trim()}")
            }
            if (config.avoidConstraints.isNotBlank()) {
                appendLine("Constraints / Things to Avoid: ${config.avoidConstraints.trim()}")
            }
            appendLine("User Raw Idea: $cleanedIdea")
            append("Generate ONLY the final engineered prompt ready to copy and paste.")
        }
    }

    fun sanitizeGeneratedPrompt(rawOutput: String?): String? {
        if (rawOutput.isNullOrBlank()) return null
        val cleaned = rawOutput
            .replace(Regex("^(Here(?:'s| is) (?:your|the) (?:generated |engineered |master )?prompt:?\\s*)", RegexOption.IGNORE_CASE), "")
            .replace(Regex("^```[a-zA-Z]*\\n?"), "")
            .replace(Regex("\\n?```$"), "")
            .trim()
        return cleaned.takeIf { it.length >= 28 }
    }

    /**
     * Deterministic expert prompt synthesizer used when offline or as instant zero-latency fallback.
     */
    fun buildOfflineExpertPrompt(config: PromptGeneratorConfig): String {
        val idea = config.rawIdea.trim().removeSuffix(".").ifBlank {
            config.category.quickTemplates.first().second
        }
        val persona = config.customPersona.trim().ifBlank { defaultPersonaFor(config.category) }
        val avoid = config.avoidConstraints.trim().ifBlank { defaultAvoidFor(config.category) }

        if (config.outputFormat == PromptOutputFormat.JSON_SPEC) {
            return """
                {
                  "category": "${config.category.label}",
                  "role": "$persona",
                  "objective": "$idea",
                  "framework": "${config.framework.label}",
                  "tone": "${config.tone}",
                  "detail_level": "${config.detailLevel.label}",
                  "avoid": "$avoid"
                }
            """.trimIndent()
        }

        if (config.category == PromptCategory.IMAGE_ART || config.category == PromptCategory.VIDEO_FILM) {
            val medium = if (config.category == PromptCategory.VIDEO_FILM) {
                "Cinematic 4K motion sequence, smooth stabilized camera movement, 35mm anamorphic lens, natural motion blur, volumetric depth"
            } else {
                "Ultra-crisp high-resolution still composition, 50mm prime lens, tactile micro-textures, balanced rule-of-thirds framing"
            }
            val depthClause = when (config.detailLevel) {
                PromptDetailLevel.COMPACT -> "clean composition, ${config.tone.lowercase()} lighting"
                PromptDetailLevel.BALANCED -> "$medium, ${config.tone.lowercase()} atmosphere, sculpted rim lighting, refined theatrical color grading"
                PromptDetailLevel.ULTRA_DETAILED -> "$medium, ${config.tone.lowercase()} atmosphere, dramatic key-and-rim volumetric light shafts, rich specular reflections, layered foreground-to-background depth of field, masterwork color grading"
            }
            val mainPrompt = "$idea. $depthClause."
            return if (config.outputFormat == PromptOutputFormat.PROMPT_WITH_NEGATIVE) {
                "PROMPT:\n$mainPrompt\n\nNEGATIVE PROMPT:\n$avoid"
            } else {
                mainPrompt
            }
        }

        if (config.category == PromptCategory.MUSIC_AUDIO) {
            val detailClause = when (config.detailLevel) {
                PromptDetailLevel.COMPACT -> "${config.tone} mood, balanced mix, clean dynamics"
                PromptDetailLevel.BALANCED -> "${config.tone} mood, layered instrumentation, clear intro-build-peak-outro arc, wide stereo mix, crisp mastering"
                PromptDetailLevel.ULTRA_DETAILED -> "${config.tone} mood, rich analog warmth, expressive dynamic phrasing, structured 4-part arrangement (intro, verse, soaring chorus, atmospheric outro), studio-grade spatial mix and clean headroom"
            }
            val core = "Compose an original track inspired by: $idea. Style direction: $detailClause."
            return if (config.outputFormat == PromptOutputFormat.PROMPT_WITH_NEGATIVE) {
                "MUSIC PROMPT:\n$core\n\nAVOID:\n$avoid"
            } else {
                core
            }
        }

        val reasoningDirective = when (config.framework) {
            PromptFramework.CHAIN_OF_THOUGHT -> "Think step by step, validate key assumptions before concluding, and highlight trade-offs clearly."
            PromptFramework.CREATIVE_STORY -> "Use vivid concrete imagery, natural pacing, and memorable phrasing while staying faithful to the brief."
            PromptFramework.CONCISE_SHARP -> "Maximize signal-to-noise ratio: deliver tight, actionable points with zero filler."
            PromptFramework.CINEMATIC_VISUAL -> "Paint every scene or concept with vivid spatial detail, mood, and sensory clarity."
            PromptFramework.STRUCTURED_PRO -> "Organize the response with clear headings, concrete examples, and immediately actionable next steps."
        }

        val depthInstruction = when (config.detailLevel) {
            PromptDetailLevel.COMPACT -> "Keep the response concise (under 200 words) and high-impact."
            PromptDetailLevel.BALANCED -> "Provide a thorough, well-structured answer with practical examples and clear takeaways."
            PromptDetailLevel.ULTRA_DETAILED -> "Deliver an exhaustive, publication-grade breakdown including edge cases, concrete examples, metrics, and a verification checklist."
        }

        return when (config.outputFormat) {
            PromptOutputFormat.SYSTEM_AND_USER -> buildString {
                appendLine("SYSTEM PROMPT:")
                appendLine("You are $persona. Maintain a ${config.tone.lowercase()} tone. $reasoningDirective Avoid: $avoid.")
                appendLine()
                appendLine("USER PROMPT:")
                append("$idea. $depthInstruction")
            }

            PromptOutputFormat.STEP_BLUEPRINT -> buildString {
                appendLine("Role: $persona")
                appendLine("Goal: $idea")
                appendLine("Execution Steps:")
                appendLine("1. Clarify core objectives and key constraints.")
                appendLine("2. Deliver the complete solution in a ${config.tone.lowercase()} tone ($reasoningDirective)")
                appendLine("3. Review output against constraints ($avoid) and provide a final actionable summary.")
                append("Depth: $depthInstruction")
            }

            PromptOutputFormat.PROMPT_WITH_NEGATIVE -> buildString {
                appendLine("PROMPT:")
                appendLine("Act as $persona. $idea. Tone: ${config.tone}. $reasoningDirective $depthInstruction")
                appendLine()
                appendLine("AVOID / CONSTRAINTS:")
                append(avoid)
            }

            else -> buildString {
                appendLine("Act as $persona.")
                appendLine("Objective: $idea.")
                appendLine("Style & Method: Use a ${config.tone.lowercase()} tone. $reasoningDirective $depthInstruction")
                append("Constraints: Avoid $avoid.")
            }
        }
    }

    /**
     * Scores any prompt from 0–100 across specificity, structure, style cues, and constraints.
     */
    fun scorePrompt(promptText: String): PromptQualityReport {
        val text = promptText.trim()
        if (text.isBlank()) {
            return PromptQualityReport(0, "Empty", emptyList())
        }
        var score = 35
        val checks = mutableListOf<String>()

        if (text.length >= 90) {
            score += 20
            checks += "High Specificity"
        } else if (text.length >= 45) {
            score += 12
            checks += "Clear Intent"
        }

        val lower = text.lowercase()
        if (lower.contains("act as") || lower.contains("role") || lower.contains("system prompt") || lower.contains("lens") || lower.contains("bpm") || lower.contains("camera")) {
            score += 18
            checks += "Expert Framing"
        }
        if (lower.contains("tone") || lower.contains("lighting") || lower.contains("style") || lower.contains("mood") || lower.contains("atmosphere")) {
            score += 14
            checks += "Style & Mood"
        }
        if (lower.contains("avoid") || lower.contains("constraint") || lower.contains("negative") || lower.contains("step") || lower.contains("format") || lower.contains("json")) {
            score += 13
            checks += "Guardrails"
        }

        val finalScore = score.coerceIn(0, 100)
        val label = when {
            finalScore >= 90 -> "Masterwork"
            finalScore >= 75 -> "Production Ready"
            finalScore >= 55 -> "Solid"
            else -> "Basic Draft"
        }
        return PromptQualityReport(finalScore, label, checks)
    }

    fun buildPromptTitle(category: PromptCategory, rawIdea: String): String {
        val snippet = rawIdea.trim()
            .replace(Regex("[^A-Za-z0-9\\s]"), " ")
            .split(Regex("\\s+"))
            .filter { it.isNotBlank() }
            .take(4)
            .joinToString(" ")
            .replaceFirstChar { it.uppercase() }
        return if (snippet.isNotBlank()) "${category.shortLabel} • $snippet" else "${category.label} Master Prompt"
    }

    private fun defaultPersonaFor(category: PromptCategory): String = when (category) {
        PromptCategory.IMAGE_ART -> "an Award-Winning Art Director and Visual Concept Designer"
        PromptCategory.VIDEO_FILM -> "a Master Film Director and Director of Photography"
        PromptCategory.CHAT_REASONING -> "a Principal Strategist and Senior Domain Advisor"
        PromptCategory.CODE_APPS -> "a Staff Software Architect specializing in clean, production-grade engineering"
        PromptCategory.MUSIC_AUDIO -> "a Grammy-Winning Music Producer and Sound Designer"
        PromptCategory.WRITING_MARKETING -> "a Senior Brand Copywriter and Conversion Strategist"
        PromptCategory.STUDY_RESEARCH -> "an Elite Academic Professor and Curriculum Designer"
    }

    private fun defaultAvoidFor(category: PromptCategory): String = when (category) {
        PromptCategory.IMAGE_ART -> "blurry artifacts, distorted anatomy, watermarks, text overlays, oversaturated noise"
        PromptCategory.VIDEO_FILM -> "jittery flicker, warped geometry, abrupt cuts, artificial plastic textures, watermarks"
        PromptCategory.MUSIC_AUDIO -> "muddy low-end frequencies, harsh clipping, repetitive static loops"
        PromptCategory.CODE_APPS -> "deprecated APIs, placeholder TODOs, hardcoded secrets, unhandled error paths"
        else -> "generic filler, vague clichés, unsupported assumptions, unnecessary repetition"
    }
}
