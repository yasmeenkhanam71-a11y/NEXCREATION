package com.example.util

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle

/**
 * Utility to clean AI responses by removing markdown stars (*, **, ***)
 * and hashtags (#, ##, ###) while preserving code blocks and converting
 * list asterisks into clean bullet points (•).
 */
object ResponseTextCleaner {

    /**
     * Cleans an AI response by removing all literal stars (*) and hashtags (#)
     * while preserving code blocks enclosed in ``` ... ```.
     */
    fun cleanStarsAndHashtags(text: String): String {
        if (!text.contains("*") && !text.contains("#")) return text

        // If text contains code blocks, preserve code blocks intact
        if (text.contains("```")) {
            val parts = text.split("```")
            val sb = StringBuilder()
            parts.forEachIndexed { index, part ->
                if (index % 2 == 1) {
                    // Inside code block - preserve as-is
                    sb.append("```").append(part).append("```")
                } else {
                    // Narrative text - clean stars and hashtags
                    sb.append(cleanNarrativeText(part))
                }
            }
            return sb.toString()
        }

        return cleanNarrativeText(text)
    }

    private fun cleanNarrativeText(raw: String): String {
        val lines = raw.lines()
        val cleanedLines = lines.map { line ->
            var l = line

            // 1. Remove leading markdown heading hashtags: #, ##, ###, ####, etc.
            if (l.trimStart().startsWith("#")) {
                l = l.replace(Regex("""^\s*#{1,6}\s*"""), "")
            }

            // 2. Replace bullet list asterisks (* item) with clean bullet symbol (• item)
            if (l.trimStart().startsWith("* ") || l.trimStart().startsWith("*  ")) {
                l = l.replace(Regex("""^\s*\*\s+"""), "• ")
            }

            // 3. Remove bold/italic stars: ***text*** -> text, **text** -> text, *text* -> text
            l = l.replace(Regex("""\*{1,3}([^*]+)\*{1,3}""")) { it.groupValues[1] }

            // 4. Remove any remaining hashtags attached to words (e.g. #summary, #1, #AI) or standalone
            l = l.replace(Regex("""#+"""), "")

            // 5. Remove any leftover stray asterisks
            l = l.replace(Regex("""\*+"""), "")

            l
        }

        return cleanedLines.joinToString("\n")
    }

    /**
     * Builds an AnnotatedString for rich UI rendering where text formerly marked
     * with **bold** is rendered with bold styling, and lines formerly marked with #
     * are rendered with bold prominence, but WITHOUT any literal stars or hashtags.
     */
    fun buildCleanAnnotatedString(raw: String): AnnotatedString {
        return buildAnnotatedString {
            val lines = raw.lines()
            lines.forEachIndexed { lineIdx, line ->
                val trimmed = line.trimStart()
                val isHeader = trimmed.startsWith("#")
                val isBullet = trimmed.startsWith("* ") || trimmed.startsWith("- ")

                var processedLine = line
                if (isHeader) {
                    processedLine = processedLine.replace(Regex("""^\s*#{1,6}\s*"""), "")
                } else if (isBullet) {
                    processedLine = processedLine.replace(Regex("""^\s*[\*\-]\s+"""), "• ")
                }

                // If line was a header, style entire line with bold
                if (isHeader && processedLine.isNotBlank()) {
                    withStyle(SpanStyle(fontWeight = FontWeight.Bold)) {
                        val cleanHeader = processedLine
                            .replace(Regex("""\*{1,3}([^*]+)\*{1,3}""")) { it.groupValues[1] }
                            .replace("*", "")
                            .replace("#", "")
                        append(cleanHeader)
                    }
                } else {
                    // Parse bold spans: **bold**
                    var currentIndex = 0
                    val boldRegex = Regex("""\*\*([^*]+)\*\*""")
                    val matches = boldRegex.findAll(processedLine).toList()

                    if (matches.isEmpty()) {
                        val clean = processedLine
                            .replace(Regex("""\*([^*]+)\*""")) { it.groupValues[1] }
                            .replace("*", "")
                            .replace("#", "")
                        append(clean)
                    } else {
                        for (match in matches) {
                            if (match.range.first > currentIndex) {
                                val before = processedLine.substring(currentIndex, match.range.first)
                                    .replace(Regex("""\*([^*]+)\*""")) { it.groupValues[1] }
                                    .replace("*", "")
                                    .replace("#", "")
                                append(before)
                            }
                            // Bold content WITHOUT the ** stars
                            withStyle(SpanStyle(fontWeight = FontWeight.Bold)) {
                                append(match.groupValues[1].replace("*", "").replace("#", ""))
                            }
                            currentIndex = match.range.last + 1
                        }
                        if (currentIndex < processedLine.length) {
                            val remaining = processedLine.substring(currentIndex)
                                .replace(Regex("""\*([^*]+)\*""")) { it.groupValues[1] }
                                .replace("*", "")
                                .replace("#", "")
                            append(remaining)
                        }
                    }
                }

                if (lineIdx < lines.size - 1) {
                    append("\n")
                }
            }
        }
    }
}
