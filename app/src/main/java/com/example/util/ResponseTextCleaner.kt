package com.example.util

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.sp

/**
 * Utility to clean AI responses for plain-text copy/speech and build
 * ChatGPT/Claude-grade rich AnnotatedStrings with styled headings, bold,
 * italics, inline code highlights, bullets, and blockquotes without raw symbols.
 */
object ResponseTextCleaner {

    private val inlineTokenRegex = Regex("""(`[^`]+`|\*\*[^*]+\*\*|\*[^*\n]+\*)""")

    /**
     * Cleans an AI response by removing all literal stars (*) and hashtags (#)
     * while preserving code blocks enclosed in ``` ... ```.
     */
    fun cleanStarsAndHashtags(text: String): String {
        if (!text.contains("*") && !text.contains("#") && !text.contains("$$")) return text

        if (text.contains("```")) {
            val parts = text.split("```")
            val sb = StringBuilder()
            parts.forEachIndexed { index, part ->
                if (index % 2 == 1) {
                    sb.append("```").append(part).append("```")
                } else {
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
            var l = prettifyInlineLatex(line)

            // 1. Remove leading markdown heading hashtags: #, ##, ###, ####, etc.
            if (l.trimStart().startsWith("#")) {
                l = l.replace(Regex("""^\s*#{1,6}\s*"""), "")
            }

            // 2. Replace bullet list asterisks (* item) with clean bullet symbol (• item)
            if (l.trimStart().startsWith("* ") || l.trimStart().startsWith("*  ") || l.trimStart().startsWith("- ")) {
                l = l.replace(Regex("""^\s*[\*\-]\s+"""), "• ")
            }

            // 3. Remove bold/italic stars: ***text*** -> text, **text** -> text, *text* -> text
            l = l.replace(Regex("""\*{1,3}([^*]+)\*{1,3}""")) { it.groupValues[1] }

            // 4. Remove markdown backticks for plain text copy/TTS
            l = l.replace("`", "")

            // 5. Remove any remaining hashtags or stray asterisks
            l = l.replace(Regex("""#+"""), "")
            l = l.replace(Regex("""\*+"""), "")

            l
        }

        return cleanedLines.joinToString("\n")
    }

    private fun prettifyInlineLatex(line: String): String {
        if (!line.contains("$") && !line.contains("\\")) return line
        var result = line
        result = result.replace(Regex("""\\mathbf\{([^}]+)\}""")) { it.groupValues[1] }
        result = result.replace(Regex("""\\frac\{([^}]+)\}\{([^}]+)\}""")) { "(${it.groupValues[1]}) / (${it.groupValues[2]})" }
        result = result.replace("\\times", "×")
            .replace("\\implies", "⇒")
            .replace("\\approx", "≈")
            .replace("\\neq", "≠")
            .replace("\\le", "≤")
            .replace("\\ge", "≥")
            .replace("\\pm", "±")
            .replace("\\cdot", "·")
            .replace("$$", "")
        return result
    }

    /**
     * Builds an AnnotatedString for rich UI rendering:
     * - # / ## / ### headings -> larger bold typography
     * - **bold** -> FontWeight.Bold
     * - *italic* -> FontStyle.Italic
     * - `inline code` -> monospace pill highlight
     * - > quote -> clean vertical bar accent
     * - * / - bullets -> • bullets
     * All without exposing literal markdown punctuation.
     */
    fun buildCleanAnnotatedString(raw: String): AnnotatedString {
        return buildAnnotatedString {
            val lines = raw.lines()
            lines.forEachIndexed { lineIdx, originalLine ->
                val line = prettifyInlineLatex(originalLine)
                val trimmed = line.trimStart()
                val headingMatch = Regex("""^\s*(#{1,6})\s*(.*)$""").find(line)
                val isBullet = trimmed.startsWith("* ") || trimmed.startsWith("- ")
                val isQuote = trimmed.startsWith("> ")
                val isRule = trimmed == "---" || trimmed == "***" || trimmed == "___"

                when {
                    isRule -> {
                        withStyle(SpanStyle(color = Color(0xFF475569))) {
                            append("────────────────────────")
                        }
                    }
                    headingMatch != null -> {
                        val level = headingMatch.groupValues[1].length
                        val headingBody = headingMatch.groupValues[2]
                            .replace(Regex("""\*{1,3}([^*]+)\*{1,3}""")) { it.groupValues[1] }
                            .replace("*", "")
                            .replace("#", "")
                            .trim()
                        val headingSize = when (level) {
                            1 -> 18.sp
                            2 -> 17.sp
                            else -> 16.sp
                        }
                        if (headingBody.isNotBlank()) {
                            withStyle(
                                SpanStyle(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = headingSize
                                )
                            ) {
                                append(headingBody)
                            }
                        }
                    }
                    isQuote -> {
                        val quoteBody = trimmed.removePrefix("> ").trim()
                        withStyle(
                            SpanStyle(
                                color = Color(0xFF94A3B8),
                                fontStyle = FontStyle.Italic
                            )
                        ) {
                            append("▎ ")
                            appendInlineFormatted(quoteBody)
                        }
                    }
                    else -> {
                        val processedLine = if (isBullet) {
                            line.replace(Regex("""^\s*[\*\-]\s+"""), "• ")
                        } else {
                            line
                        }
                        appendInlineFormatted(processedLine)
                    }
                }

                if (lineIdx < lines.size - 1) {
                    append("\n")
                }
            }
        }
    }

    private fun AnnotatedString.Builder.appendInlineFormatted(line: String) {
        var currentIndex = 0
        val matches = inlineTokenRegex.findAll(line).toList()

        if (matches.isEmpty()) {
            append(line.replace("*", "").replace("#", ""))
            return
        }

        for (match in matches) {
            if (match.range.first > currentIndex) {
                val before = line.substring(currentIndex, match.range.first)
                    .replace("*", "")
                    .replace("#", "")
                append(before)
            }
            val token = match.value
            when {
                token.startsWith("`") && token.endsWith("`") -> {
                    val code = token.removeSurrounding("`")
                    withStyle(
                        SpanStyle(
                            fontFamily = FontFamily.Monospace,
                            fontSize = 13.5.sp,
                            color = Color(0xFF7DD3FC),
                            background = Color(0xFF1E293B)
                        )
                    ) {
                        append(" $code ")
                    }
                }
                token.startsWith("**") && token.endsWith("**") -> {
                    val boldText = token.removeSurrounding("**").replace("*", "").replace("#", "")
                    withStyle(SpanStyle(fontWeight = FontWeight.Bold)) {
                        append(boldText)
                    }
                }
                token.startsWith("*") && token.endsWith("*") -> {
                    val italicText = token.removeSurrounding("*").replace("*", "").replace("#", "")
                    withStyle(SpanStyle(fontStyle = FontStyle.Italic)) {
                        append(italicText)
                    }
                }
                else -> append(token.replace("*", "").replace("#", ""))
            }
            currentIndex = match.range.last + 1
        }

        if (currentIndex < line.length) {
            val remaining = line.substring(currentIndex)
                .replace("*", "")
                .replace("#", "")
            append(remaining)
        }
    }
}
