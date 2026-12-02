package com.example.util

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import com.example.data.model.FlashcardDeck
import java.io.File

object FlashcardExporter {

    /**
     * Generates an RFC-4180 compliant Anki-importable CSV file in app cache and opens Android's Share Sheet.
     */
    fun exportDeckAsCsv(context: Context, deck: FlashcardDeck): Result<File> {
        return try {
            val safeName = deck.title
                .lowercase()
                .replace(Regex("[^a-z0-9]+"), "_")
                .trim('_')
                .ifBlank { "flashcard_deck" }
                .take(40)

            val exportDir = File(context.cacheDir, "flashcards").apply { mkdirs() }
            val csvFile = File(exportDir, "${safeName}_${deck.localId}.csv")

            val csvContent = buildString {
                appendLine("Front,Back,Concept,Hint,Difficulty,Mastery")
                for (card in deck.cards) {
                    append(escapeCsv(card.front)).append(',')
                    append(escapeCsv(card.back)).append(',')
                    append(escapeCsv(card.concept)).append(',')
                    append(escapeCsv(card.hint)).append(',')
                    append(escapeCsv(card.difficulty)).append(',')
                    appendLine(escapeCsv(card.mastery))
                }
            }
            csvFile.writeText(csvContent, Charsets.UTF_8)

            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                csvFile
            )

            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/csv"
                putExtra(Intent.EXTRA_SUBJECT, "${deck.title} — Study Flashcards (CSV)")
                putExtra(Intent.EXTRA_TEXT, "Anki-compatible flashcard deck exported from CreatorBot (${deck.cards.size} cards).")
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }

            val chooser = Intent.createChooser(shareIntent, "Export Flashcards CSV")
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(chooser)

            Result.success(csvFile)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Formats the flashcard deck as clean study notes and opens Android's Share Sheet.
     */
    fun shareDeckAsText(context: Context, deck: FlashcardDeck): Result<Unit> {
        return try {
            val formatted = buildString {
                appendLine("📚 ${deck.title}")
                if (deck.summary.isNotBlank()) {
                    appendLine(deck.summary)
                }
                appendLine("Focus: ${deck.focusLevel} • ${deck.cards.size} Cards (${deck.masteredCount} Mastered)")
                appendLine("────────────────────────────────")
                deck.cards.forEachIndexed { index, card ->
                    appendLine()
                    appendLine("${index + 1}. [${card.concept} • ${card.difficulty}]")
                    appendLine("Q: ${card.front}")
                    appendLine("A: ${card.back}")
                    if (card.hint.isNotBlank()) {
                        appendLine("Hint: ${card.hint}")
                    }
                }
            }.trim()

            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_SUBJECT, "${deck.title} — Study Flashcards")
                putExtra(Intent.EXTRA_TEXT, formatted)
            }

            val chooser = Intent.createChooser(sendIntent, "Share Flashcard Deck")
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(chooser)

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun escapeCsv(value: String): String {
        val normalized = value.replace("\r\n", "\n").replace("\r", "\n")
        val escaped = normalized.replace("\"", "\"\"")
        return "\"$escaped\""
    }
}
