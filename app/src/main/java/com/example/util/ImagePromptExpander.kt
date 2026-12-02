package com.example.util

/**
 * Structured breakdown of an expanded image generation prompt
 * covering all 8 required architectural dimensions.
 */
data class ExpandedImagePrompt(
    val outputType: String,
    val mainSubject: String,
    val visualStyle: String,
    val composition: String,
    val lightingMood: String,
    val colorPalette: String,
    val background: String,
    val importantConstraints: String,
    val fullExpandedPrompt: String,
    val isUnclear: Boolean = false,
    val clarifyingQuestion: String? = null
)

object ImagePromptExpander {

    private val TRIGGER_VERBS = listOf(
        "make", "create", "generate", "draw", "design", "paint", "illustrate", "render"
    )

    private val OUTPUT_TYPE_KEYWORDS = listOf(
        "logo", "poster", "photo", "photograph", "icon", "thumbnail",
        "artwork", "art", "image", "picture", "wallpaper", "banner",
        "illustration", "drawing", "portrait", "graphic", "badge", "emblem"
    )

    /**
     * Identifies if a user prompt is requesting visual generation
     */
    fun isImageRequest(prompt: String, currentMode: String): Boolean {
        if (currentMode.equals("IMAGE", ignoreCase = true)) return true
        val lower = prompt.lowercase().trim()

        // Direct keywords
        val containsKeyword = OUTPUT_TYPE_KEYWORDS.any { kw ->
            Regex("\\b$kw\\b", RegexOption.IGNORE_CASE).containsMatchIn(lower)
        }

        // Direct verb + target patterns
        val startsWithVerb = TRIGGER_VERBS.any { verb ->
            lower.startsWith("$verb ") || lower.contains(" $verb ")
        }

        val directPhrases = listOf(
            "draw a", "draw an", "draw me", "generate image", "create image",
            "make an image", "create a picture", "generate photo", "make a photo",
            "design a logo", "make a logo", "create a poster", "make a thumbnail",
            "generate wallpaper", "create artwork"
        )

        return (startsWithVerb && containsKeyword) ||
                directPhrases.any { lower.contains(it) } ||
                lower.startsWith("photo of") || lower.startsWith("picture of") ||
                lower.startsWith("logo of") || lower.startsWith("poster of")
    }

    /**
     * Determines the specific output category from the prompt
     */
    fun identifyOutputType(prompt: String): String {
        val lower = prompt.lowercase()
        return when {
            lower.contains("logo") || lower.contains("brand mark") || lower.contains("emblem") || lower.contains("badge") -> "Logo"
            lower.contains("poster") || lower.contains("flyer") || lower.contains("playbill") -> "Poster"
            lower.contains("photo") || lower.contains("photograph") || lower.contains("portrait") || lower.contains("macro shot") -> "Photo"
            lower.contains("icon") || lower.contains("app icon") || lower.contains("glyph") || lower.contains("favicon") -> "Icon"
            lower.contains("thumbnail") || lower.contains("youtube preview") -> "Thumbnail"
            lower.contains("artwork") || lower.contains("digital art") || lower.contains("painting") || lower.contains("concept art") -> "Artwork"
            else -> "Image"
        }
    }

    /**
     * Extracts exact text if the user specified quotes or named syntax
     * (e.g. "named CreatorBot", "with text 'NEXORA'")
     */
    private fun extractExactText(prompt: String): String? {
        val quoteRegex = Regex("""["']([^"']+)["']""")
        val quoteMatch = quoteRegex.find(prompt)
        if (quoteMatch != null) return quoteMatch.groupValues[1].trim()

        val namedRegex = Regex("""(?i)\b(?:named|called|titled|with text|saying)\s+([A-Za-z0-9_-]+)""")
        val namedMatch = namedRegex.find(prompt)
        if (namedMatch != null) return namedMatch.groupValues[1].trim()

        return null
    }

    /**
     * Checks if the user's short request is unclear or missing a subject
     */
    fun isRequestUnclear(cleanPrompt: String): Boolean {
        val lower = cleanPrompt.lowercase().trim()
        val stripped = lower
            .replace(Regex("""(?i)\b(make|create|generate|draw|design|paint|an?|the|please|some|me|visual|image|picture|photo|logo|poster|icon|thumbnail|artwork)\b"""), "")
            .trim()
        return stripped.length < 3 || listOf("something", "anything", "cool", "nice", "good").contains(stripped)
    }

    /**
     * Expands a user request into the 8 architectural dimensions and full prompt
     */
    fun expand(rawPrompt: String): ExpandedImagePrompt {
        val outputType = identifyOutputType(rawPrompt)

        // Clean user subject
        val cleanSubject = rawPrompt
            .replace(Regex("""(?i)^(can you\s+)?(please\s+)?(generate|create|make|draw|design|paint|render)\s+(me\s+)?(an?\s+)?(image|photo|picture|logo|poster|icon|thumbnail|artwork|wallpaper)\s+(of|for|about)?\s*"""), "")
            .replace(Regex("""(?i)^(photo of|picture of|image of|logo of|poster of|drawing of)\s*"""), "")
            .trim()
            .ifBlank { rawPrompt.trim() }

        if (isRequestUnclear(cleanSubject)) {
            val shortQuestion = when (outputType) {
                "Logo" -> "What brand name or industry theme should I design your logo for? (e.g., 'a modern tech logo for CreatorBot')"
                "Poster" -> "What event, movie, or theme should your poster feature? (e.g., 'a futuristic cyberpunk sci-fi movie poster')"
                "Photo" -> "What subject and setting would you like in your photo? (e.g., 'a cinematic photo of a tiger wearing a royal blue jacket in Mumbai')"
                "Icon" -> "What icon subject or app function should I design? (e.g., 'a 3D glowing robot app icon')"
                "Thumbnail" -> "What video topic or focal subject should your thumbnail showcase?"
                else -> "What specific subject or scene would you like me to create? (e.g., 'a fantasy castle floating above the clouds, ultra detailed')"
            }
            return ExpandedImagePrompt(
                outputType = outputType,
                mainSubject = cleanSubject,
                visualStyle = "",
                composition = "",
                lightingMood = "",
                colorPalette = "",
                background = "",
                importantConstraints = "",
                fullExpandedPrompt = cleanSubject,
                isUnclear = true,
                clarifyingQuestion = shortQuestion
            )
        }

        val exactText = extractExactText(rawPrompt)

        return when (outputType) {
            "Logo" -> {
                val brandTextClause = if (!exactText.isNullOrBlank()) {
                    "featuring the exact brand name typography '$exactText'"
                } else {
                    "pure visual brand mark with NO random gibberish text"
                }

                val subject = "Original brand emblem for $cleanSubject, $brandTextClause"
                val style = "Modern vector brand mark, minimalist, precision geometric alignment, bold iconic silhouette, professional corporate identity"
                val composition = "Centered symmetrical framing, balanced negative space, high contrast, scalable vector aesthetic"
                val lighting = "Studio flat ambient illumination, crisp clean edges, zero optical distortion"
                val palette = "Electric cyan, deep sapphire navy, platinum white, and accent neon violet"
                val background = "Solid dark obsidian studio background, ultra clean, distraction-free"
                val constraints = "Clean, original, scalable brand mark with strong silhouette, balanced negative space, and NO random or misspelled text"

                val fullPrompt = "$outputType Design: $subject. Style: $style. Composition: $composition. Lighting: $lighting. Colors: $palette. Background: $background. Constraints: $constraints."

                ExpandedImagePrompt(
                    outputType = "Brand Logo",
                    mainSubject = subject,
                    visualStyle = style,
                    composition = composition,
                    lightingMood = lighting,
                    colorPalette = palette,
                    background = background,
                    importantConstraints = constraints,
                    fullExpandedPrompt = fullPrompt
                )
            }

            "Poster" -> {
                val subject = "High-impact visual centerpiece: $cleanSubject"
                val style = "Cinematic digital art, high dynamic range, graphic design hierarchy, 8K ultra detail"
                val composition = "Vertical poster framing, dramatic low-angle perspective, dynamic diagonal lead-in lines"
                val lighting = "Atmospheric volumetric lighting, intense rim lighting, deep chiaroscuro contrast"
                val palette = "Vibrant dual-tone color grading, neon cyan and deep amber with rich obsidian shadows"
                val background = "Multi-layered atmospheric backdrop with subtle environmental particles and smoke"
                val constraints = "Masterpiece poster quality, ultra-sharp focus, cinematic framing, no artifacts"

                val fullPrompt = "$outputType: $subject. Style: $style. Composition: $composition. Lighting: $lighting. Palette: $palette. Background: $background. Constraints: $constraints."

                ExpandedImagePrompt(
                    outputType = "Poster",
                    mainSubject = subject,
                    visualStyle = style,
                    composition = composition,
                    lightingMood = lighting,
                    colorPalette = palette,
                    background = background,
                    importantConstraints = constraints,
                    fullExpandedPrompt = fullPrompt
                )
            }

            "Photo" -> {
                val subject = "Lifelike realistic focal subject: $cleanSubject, with authentic micro-textures, intricate surface details and natural physics"
                val style = "Shot on full-frame 35mm DSLR, 85mm f/1.4 prime lens, photorealistic 8K, cinematic depth of field"
                val composition = "Centered rule-of-thirds framing, natural golden ratio eye-level perspective"
                val lighting = "Natural golden hour sunset illumination, soft ambient bounce light, realistic specular glints"
                val palette = "Rich authentic cinematic color grade, warm golden hues, deep teal shadows"
                val background = "Photorealistic environment in harmonious context with gentle creamy bokeh"
                val constraints = "Photorealistic, anatomically correct, authentic optical lens characteristics, no CGI plasticity"

                val fullPrompt = "Photorealistic Photography: $subject. Style: $style. Composition: $composition. Lighting: $lighting. Colors: $palette. Background: $background. Constraints: $constraints."

                ExpandedImagePrompt(
                    outputType = "Photorealistic Photo",
                    mainSubject = subject,
                    visualStyle = style,
                    composition = composition,
                    lightingMood = lighting,
                    colorPalette = palette,
                    background = background,
                    importantConstraints = constraints,
                    fullExpandedPrompt = fullPrompt
                )
            }

            "Icon" -> {
                val subject = "Iconic single-focus symbol representing $cleanSubject"
                val style = "Modern Material 3 / iOS app icon, subtle metallic bevel, smooth claymorphism depth"
                val composition = "Centered square glyph framing with rounded squircle geometry, high readability at small scale"
                val lighting = "Soft directional key light from top-left, gentle ambient occlusion drop shadow"
                val palette = "Vibrant gradient ramp from royal indigo to electric cyan with crisp white core"
                val background = "Clean subtle matte container, neutral dark vignette backdrop"
                val constraints = "Clean silhouette, high contrast, instantly recognizable, zero clutter"

                val fullPrompt = "App Icon: $subject. Style: $style. Composition: $composition. Lighting: $lighting. Colors: $palette. Background: $background. Constraints: $constraints."

                ExpandedImagePrompt(
                    outputType = "App Icon",
                    mainSubject = subject,
                    visualStyle = style,
                    composition = composition,
                    lightingMood = lighting,
                    colorPalette = palette,
                    background = background,
                    importantConstraints = constraints,
                    fullExpandedPrompt = fullPrompt
                )
            }

            "Thumbnail" -> {
                val subject = "High-energy expressive focal centerpiece: $cleanSubject"
                val style = "High-CTR digital creator aesthetic, vibrant punchy contrast, razor-sharp edge definition"
                val composition = "Wide 16:9 cinematic aspect ratio, prominent off-center subject with clear visual breathing room"
                val lighting = "Electrifying dual rim lights, glowing edge accents, high visual punch"
                val palette = "High-saturation electric yellow, neon cyan, deep magenta, and rich dark blues"
                val background = "Action-packed blurred background with subtle light rays and speed streaks"
                val constraints = "High-impact visual clarity, eye-catching focal point, zero visual muddying"

                val fullPrompt = "Digital Thumbnail: $subject. Style: $style. Composition: $composition. Lighting: $lighting. Colors: $palette. Background: $background. Constraints: $constraints."

                ExpandedImagePrompt(
                    outputType = "Digital Thumbnail",
                    mainSubject = subject,
                    visualStyle = style,
                    composition = composition,
                    lightingMood = lighting,
                    colorPalette = palette,
                    background = background,
                    importantConstraints = constraints,
                    fullExpandedPrompt = fullPrompt
                )
            }

            else -> { // "Artwork" / "Image"
                val subject = "Detailed conceptual visualization of $cleanSubject"
                val style = "Ultra-detailed 3D Octane render and digital concept art, 8K masterpiece"
                val composition = "Dynamic wide-angle composition, balanced foreground-to-background layering"
                val lighting = "Cinematic atmospheric volumetric lighting, mystical god rays, soft specular highlights"
                val palette = "Harmonious celestial color palette with glowing blues, warm amber highlights, and deep purples"
                val background = "Vast rich immersive environmental scenery with intricate storytelling depth"
                val constraints = "Ultra-detailed textures, anatomically accurate, zero deformation, crisp rendering"

                val fullPrompt = "Artwork: $subject. Style: $style. Composition: $composition. Lighting: $lighting. Palette: $palette. Background: $background. Constraints: $constraints."

                ExpandedImagePrompt(
                    outputType = "Digital Artwork",
                    mainSubject = subject,
                    visualStyle = style,
                    composition = composition,
                    lightingMood = lighting,
                    colorPalette = palette,
                    background = background,
                    importantConstraints = constraints,
                    fullExpandedPrompt = fullPrompt
                )
            }
        }
    }

    /**
     * Builds a structured response text showing the breakdown and prompt details
     */
    fun formatExpansionReport(expanded: ExpandedImagePrompt, modelName: String = "gemini-nano-banana-2.1"): String {
        return buildString {
            append("🎨 **Generated ${expanded.outputType} (${modelName})**\n\n")
            append("• **Output Type:** ${expanded.outputType}\n")
            append("• **Main Subject:** ${expanded.mainSubject}\n")
            append("• **Visual Style:** ${expanded.visualStyle}\n")
            append("• **Composition & Framing:** ${expanded.composition}\n")
            append("• **Lighting & Mood:** ${expanded.lightingMood}\n")
            append("• **Color Palette:** ${expanded.colorPalette}\n")
            append("• **Background:** ${expanded.background}\n")
            append("• **Important Constraints:** ${expanded.importantConstraints}\n\n")
            append("🖼️ *Resolution: 1K (1024x1024) • Aspect Ratio: 1:1 • Output Format: Base64 PNG*")
        }
    }
}
