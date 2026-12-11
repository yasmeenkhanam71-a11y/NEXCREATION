package com.example.ui.components

import java.util.Locale

/**
 * Parsed intent from a spoken utterance during voice-controlled quiz mode.
 */
sealed class VoiceQuizCommand {
    data class SelectOption(val optionIndex: Int, val rawTranscript: String) : VoiceQuizCommand()
    data class NumericAnswer(val value: String, val rawTranscript: String) : VoiceQuizCommand()
    data object NextQuestion : VoiceQuizCommand()
    data object PreviousQuestion : VoiceQuizCommand()
    data object RepeatQuestion : VoiceQuizCommand()
    data object SubmitQuiz : VoiceQuizCommand()
    data object RetryQuiz : VoiceQuizCommand()
    data object StopVoiceMode : VoiceQuizCommand()
    data class Unrecognized(val rawTranscript: String) : VoiceQuizCommand()
}

/**
 * Pure Kotlin speech-to-quiz-command parser that maps natural spoken phrases such as
 * "Option A", "Answer B", "Choice 3", "First", phonetic homophones ("Bee", "Sea", "Dee"),
 * exact/fuzzy option text, numeric answers, and navigation commands ("Next", "Repeat", "Submit")
 * into deterministic [VoiceQuizCommand] actions.
 */
object VoiceQuizCommandParser {

    private val letterRegexes: List<Pair<Int, Regex>> = listOf(
        0 to Regex("""\b(?:option|answer|choice|letter|select|pick|choose|mark|number)?\s*a\b"""),
        1 to Regex("""\b(?:option|answer|choice|letter|select|pick|choose|mark|number)?\s*b\b"""),
        2 to Regex("""\b(?:option|answer|choice|letter|select|pick|choose|mark|number)?\s*c\b"""),
        3 to Regex("""\b(?:option|answer|choice|letter|select|pick|choose|mark|number)?\s*d\b"""),
        4 to Regex("""\b(?:option|answer|choice|letter|select|pick|choose|mark|number)?\s*e\b""")
    )

    private val explicitPrefixedLetterRegex =
        Regex("""\b(?:option|answer|choice|letter|select|pick|choose|mark|it'?s|is|go\s+with|i\s+choose|my\s+answer\s+is)\s+([a-e]|ay|eh|hey|be|bee|see|sea|dee|alpha|bravo|charlie|delta|echo|one|two|three|four|five|1|2|3|4|5|first|second|third|fourth|fifth)\b""")

    private val standaloneHomophoneMap = mapOf(
        "a" to 0, "ay" to 0, "eh" to 0, "hey" to 0, "alpha" to 0, "one" to 0, "1" to 0, "first" to 0, "1st" to 0,
        "b" to 1, "be" to 1, "bee" to 1, "bravo" to 1, "two" to 1, "2" to 1, "second" to 1, "2nd" to 1,
        "c" to 2, "see" to 2, "sea" to 2, "charlie" to 2, "three" to 2, "3" to 2, "third" to 2, "3rd" to 2,
        "d" to 3, "dee" to 3, "delta" to 3, "four" to 3, "4" to 3, "fourth" to 3, "4th" to 3,
        "e" to 4, "echo" to 4, "five" to 4, "5" to 4, "fifth" to 4, "5th" to 4
    )

    private val spokenWordNumbers = mapOf(
        "zero" to "0", "oh" to "0", "one" to "1", "two" to "2", "three" to "3",
        "four" to "4", "five" to "5", "six" to "6", "seven" to "7", "eight" to "8",
        "nine" to "9", "ten" to "10", "eleven" to "11", "twelve" to "12",
        "thirteen" to "13", "fourteen" to "14", "fifteen" to "15", "sixteen" to "16",
        "seventeen" to "17", "eighteen" to "18", "nineteen" to "19", "twenty" to "20",
        "thirty" to "30", "forty" to "40", "fifty" to "50", "hundred" to "100"
    )

    private val stopWords = setOf(
        "the", "a", "an", "is", "are", "of", "to", "in", "for", "on", "and", "or",
        "option", "answer", "choice", "select", "pick", "its", "it"
    )

    fun parse(
        transcript: String,
        options: List<String>,
        expectsNumeric: Boolean = false
    ): VoiceQuizCommand {
        val raw = transcript.trim()
        if (raw.isBlank()) return VoiceQuizCommand.Unrecognized(raw)

        val normalized = raw
            .lowercase(Locale.US)
            .replace(Regex("""[^\w\s.\-']"""), " ")
            .replace(Regex("""\s+"""), " ")
            .trim()

        // 1. Voice navigation & control commands (checked first so "stop voice" or "submit quiz" never misfires)
        if (matchesAny(normalized, "stop voice", "exit voice", "turn off voice", "mute voice", "cancel voice", "stop listening")) {
            return VoiceQuizCommand.StopVoiceMode
        }
        if (matchesAny(normalized, "submit", "grade quiz", "grade me", "grade my quiz", "check quiz", "check answers", "finish quiz", "finish and submit", "score me")) {
            return VoiceQuizCommand.SubmitQuiz
        }
        if (matchesAny(normalized, "retry", "retake", "restart quiz", "try again", "start over")) {
            return VoiceQuizCommand.RetryQuiz
        }
        if (matchesAny(normalized, "repeat", "read again", "read question", "say again", "what was the question")) {
            return VoiceQuizCommand.RepeatQuestion
        }
        if (matchesAny(normalized, "previous", "previous question", "go back", "last question", "back")) {
            return VoiceQuizCommand.PreviousQuestion
        }
        if (matchesAny(normalized, "next", "next question", "skip", "skip question", "continue", "move on")) {
            return VoiceQuizCommand.NextQuestion
        }

        // 2. Numeric question mode (e.g. "9.8", "answer minus 3.5", "forty two")
        if (expectsNumeric) {
            extractNumericAnswer(normalized)?.let { num ->
                return VoiceQuizCommand.NumericAnswer(num, raw)
            }
            return VoiceQuizCommand.Unrecognized(raw)
        }

        val maxOptions = options.size.coerceAtLeast(1)

        // 3. Explicit prefixed patterns ("Option A", "Answer B", "Choice 3", "Select delta", "It's C")
        explicitPrefixedLetterRegex.find(normalized)?.let { match ->
            val token = match.groupValues[1]
            val idx = standaloneHomophoneMap[token]
            if (idx != null && idx in 0 until maxOptions) {
                return VoiceQuizCommand.SelectOption(idx, raw)
            }
        }

        // 4. Standalone short utterance ("A", "B", "Bee", "Sea", "Dee", "First", "2", "Option 1")
        val words = normalized.split(" ").filter { it.isNotBlank() }
        if (words.size == 1) {
            standaloneHomophoneMap[words[0]]?.let { idx ->
                if (idx in 0 until maxOptions) {
                    return VoiceQuizCommand.SelectOption(idx, raw)
                }
            }
        } else if (words.size == 2 && (words[0] in setOf("option", "answer", "choice", "number", "letter", "the") ||
                words[1] in setOf("option", "answer", "choice", "one"))
        ) {
            val candidate = standaloneHomophoneMap[words[1]] ?: standaloneHomophoneMap[words[0]]
            if (candidate != null && candidate in 0 until maxOptions) {
                return VoiceQuizCommand.SelectOption(candidate, raw)
            }
        }

        // 5. Fallback letter regex when user says a short phrase like "I think option b please"
        for ((idx, regex) in letterRegexes) {
            if (idx in 0 until maxOptions && regex.containsMatchIn(normalized)) {
                // Guard against the English article "a" matching arbitrary sentences unless preceded by trigger word
                if (idx == 0 && !Regex("""\b(?:option|answer|choice|letter|select|pick|choose|mark)\s+a\b""").containsMatchIn(normalized)) {
                    continue
                }
                return VoiceQuizCommand.SelectOption(idx, raw)
            }
        }

        // 6. Fuzzy match spoken phrase against the option text itself (e.g. "Newton's second law")
        matchOptionByText(normalized, options)?.let { matchedIdx ->
            return VoiceQuizCommand.SelectOption(matchedIdx, raw)
        }

        return VoiceQuizCommand.Unrecognized(raw)
    }

    /**
     * Builds a clear, natural TTS script for reading a question and its options aloud.
     */
    fun buildQuestionSpeechPrompt(
        questionNumber: Int,
        totalQuestions: Int,
        prompt: String,
        options: List<String>,
        expectsNumeric: Boolean = false,
        numericUnit: String = ""
    ): String {
        val sb = StringBuilder()
        sb.append("Question $questionNumber of $totalQuestions. ")
        sb.append(prompt.trim().trimEnd('.') + ". ")
        if (expectsNumeric) {
            val unitText = if (numericUnit.isNotBlank()) " in $numericUnit" else ""
            sb.append("Speak your numeric answer$unitText.")
        } else {
            options.forEachIndexed { idx, opt ->
                val letter = ('A' + idx)
                val cleanOpt = opt.replace(Regex("""^[A-Ea-e][.)]\s*"""), "").trim()
                sb.append("Option $letter: $cleanOpt. ")
            }
            sb.append("Say Option A, B, C, or D.")
        }
        return sb.toString().trim()
    }

    /**
     * Builds spoken grading feedback right after the user answers by voice.
     */
    fun buildGradingFeedbackSpeech(
        selectedLabel: String,
        isCorrect: Boolean,
        correctLabel: String,
        explanation: String
    ): String {
        val shortExplanation = explanation
            .trim()
            .split(Regex("""(?<=[.!?])\s+"""))
            .firstOrNull()
            .orEmpty()
            .take(160)
        return if (isCorrect) {
            if (shortExplanation.isNotBlank()) {
                "$selectedLabel. Correct! $shortExplanation"
            } else {
                "$selectedLabel. Correct!"
            }
        } else {
            if (shortExplanation.isNotBlank()) {
                "$selectedLabel. Not quite. The correct answer is $correctLabel. $shortExplanation"
            } else {
                "$selectedLabel. Not quite. The correct answer is $correctLabel."
            }
        }
    }

    private fun extractNumericAnswer(normalized: String): String? {
        // Handle "negative 5" / "minus 3.2" / "point 5"
        val cleaned = normalized
            .replace("negative ", "-")
            .replace("minus ", "-")
            .replace(" point ", ".")
            .replace(" dot ", ".")

        Regex("""-?\d+(?:\.\d+)?""").find(cleaned)?.let { match ->
            return match.value
        }

        val tokens = cleaned.split(" ").filter { it.isNotBlank() }
        val isNeg = tokens.any { it == "negative" || it == "minus" || it.startsWith("-") }
        val mapped = tokens.mapNotNull { spokenWordNumbers[it.removePrefix("-")] }
        if (mapped.isNotEmpty()) {
            val combined = if (mapped.size == 2 && mapped[0].length == 2 && mapped[0].endsWith("0") && mapped[1].length == 1) {
                (mapped[0].toInt() + mapped[1].toInt()).toString()
            } else {
                mapped.joinToString("")
            }
            return if (isNeg && !combined.startsWith("-")) "-$combined" else combined
        }
        return null
    }

    private fun matchOptionByText(normalizedTranscript: String, options: List<String>): Int? {
        val spokenTokens = tokenize(normalizedTranscript)
        if (spokenTokens.isEmpty()) return null

        var bestIdx = -1
        var bestScore = 0.0
        var secondBestScore = 0.0

        options.forEachIndexed { idx, optText ->
            val cleanOpt = optText
                .lowercase(Locale.US)
                .replace(Regex("""^[a-e][.)]\s*"""), "")
            val optTokens = tokenize(cleanOpt)
            if (optTokens.isEmpty()) return@forEachIndexed

            val matches = spokenTokens.count { it in optTokens }
            val recallSpoken = matches.toDouble() / spokenTokens.size.toDouble()
            val recallOption = matches.toDouble() / optTokens.size.toDouble()
            val score = (recallSpoken * 0.65) + (recallOption * 0.35)

            if (score > bestScore) {
                secondBestScore = bestScore
                bestScore = score
                bestIdx = idx
            } else if (score > secondBestScore) {
                secondBestScore = score
            }
        }

        return if (bestIdx >= 0 && bestScore >= 0.50 && (bestScore - secondBestScore) >= 0.12) {
            bestIdx
        } else {
            null
        }
    }

    private fun tokenize(text: String): Set<String> =
        text.lowercase(Locale.US)
            .replace(Regex("""[^\w\s]"""), " ")
            .split(Regex("""\s+"""))
            .filter { it.length >= 2 && it !in stopWords }
            .toSet()

    private fun matchesAny(normalized: String, vararg phrases: String): Boolean {
        return phrases.any { phrase ->
            normalized == phrase ||
                normalized.startsWith("$phrase ") ||
                normalized.endsWith(" $phrase") ||
                normalized.contains(" $phrase ")
        }
    }
}
