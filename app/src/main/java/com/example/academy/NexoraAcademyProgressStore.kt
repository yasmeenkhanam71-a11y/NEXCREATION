package com.example.academy

import android.content.ContentValues
import android.content.Context
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import com.example.quicktools.LocalFileExport
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

/**
 * Lightweight in-memory handoff between Profile Learning Dashboard and Academy Hub
 * so tapping "Open in Academy" or "Retake / Review" jumps directly to the requested chapter/test.
 */
object NexoraAcademyBridge {
    @Volatile
    var pendingChapterCode: String? = null

    @Volatile
    var pendingWeeklyTestGrade: AcademyGrade? = null
}

class NexoraAcademyProgressStore(private val storageFile: File) {

    private val moshi: Moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()
    private val adapter = moshi.adapter(AcademyLocalProgressState::class.java)

    fun load(): AcademyLocalProgressState {
        return try {
            if (!storageFile.exists()) return AcademyLocalProgressState()
            adapter.fromJson(storageFile.readText(Charsets.UTF_8)) ?: AcademyLocalProgressState()
        } catch (_: Exception) {
            AcademyLocalProgressState()
        }
    }

    fun save(state: AcademyLocalProgressState) {
        try {
            storageFile.parentFile?.let { if (!it.exists()) it.mkdirs() }
            val tmp = File(storageFile.parentFile, "${storageFile.name}.tmp")
            tmp.writeText(adapter.toJson(state), Charsets.UTF_8)
            if (storageFile.exists()) storageFile.delete()
            tmp.renameTo(storageFile)
        } catch (_: Exception) {
            // Non-fatal persistence safeguard
        }
    }

    fun reset(): AcademyLocalProgressState {
        val fresh = AcademyLocalProgressState(
            activeGradeName = AcademyGrade.CLASS_10.name,
            dailyStreakDays = 0,
            bestDailyStreakDays = 0,
            currentQuizAnswerStreak = 0,
            bestQuizAnswerStreak = 0,
            totalQuizzesCompleted = 0,
            lastStudyDateIso = "",
            chapterRecords = emptyMap(),
            weeklyTestHistory = emptyList()
        )
        save(fresh)
        return fresh
    }

    fun updateActiveGrade(current: AcademyLocalProgressState, grade: AcademyGrade): AcademyLocalProgressState {
        val next = current.copy(activeGradeName = grade.name)
        save(next)
        return next
    }

    fun updateChapterStatus(
        current: AcademyLocalProgressState,
        chapterCode: String,
        status: ChapterMasteryStatus,
        todayIso: String = todayIsoDate()
    ): AcademyLocalProgressState {
        val existing = current.chapterRecords[chapterCode] ?: ChapterProgressRecord(chapterCode)
        val updated = existing.copy(
            statusName = status.name,
            lastStudiedDate = todayIso
        )
        val nextRecords = current.chapterRecords.toMutableMap().apply { put(chapterCode, updated) }
        val nextStreak = computeNextStreak(current, todayIso)
        val next = current.copy(
            dailyStreakDays = nextStreak,
            bestDailyStreakDays = maxOf(current.bestDailyStreakDays, nextStreak),
            lastStudyDateIso = todayIso,
            chapterRecords = nextRecords
        )
        save(next)
        return next
    }

    fun recordChapterQuizAttempt(
        current: AcademyLocalProgressState,
        chapterCode: String,
        scorePct: Int,
        todayIso: String = todayIsoDate(),
        maxAnswerStreak: Int = 0
    ): AcademyLocalProgressState {
        val existing = current.chapterRecords[chapterCode] ?: ChapterProgressRecord(chapterCode)
        val newStatus = when {
            scorePct >= 80 -> ChapterMasteryStatus.MASTERED
            existing.status == ChapterMasteryStatus.MASTERED -> ChapterMasteryStatus.MASTERED
            else -> ChapterMasteryStatus.IN_PROGRESS
        }
        val best = maxOf(existing.bestQuizScorePct ?: 0, scorePct)
        val updated = existing.copy(
            statusName = newStatus.name,
            bestQuizScorePct = best,
            attempts = existing.attempts + 1,
            lastStudiedDate = todayIso
        )
        val nextRecords = current.chapterRecords.toMutableMap().apply { put(chapterCode, updated) }
        val nextDailyStreak = computeNextStreak(current, todayIso)
        val nextAnswerStreak = if (scorePct >= 60) {
            current.currentQuizAnswerStreak + maxOf(1, maxAnswerStreak)
        } else {
            maxAnswerStreak
        }
        val next = current.copy(
            dailyStreakDays = nextDailyStreak,
            bestDailyStreakDays = maxOf(current.bestDailyStreakDays, nextDailyStreak),
            currentQuizAnswerStreak = nextAnswerStreak,
            bestQuizAnswerStreak = maxOf(current.bestQuizAnswerStreak, nextAnswerStreak, maxAnswerStreak),
            totalQuizzesCompleted = current.totalQuizzesCompleted + 1,
            lastStudyDateIso = todayIso,
            chapterRecords = nextRecords
        )
        save(next)
        return next
    }

    fun recordWeeklyTestResult(
        current: AcademyLocalProgressState,
        item: WeeklyTestHistoryItem,
        todayIso: String = todayIsoDate()
    ): AcademyLocalProgressState {
        val nextHistory = listOf(item) + current.weeklyTestHistory.take(29)
        val nextDailyStreak = computeNextStreak(current, todayIso)
        val next = current.copy(
            dailyStreakDays = nextDailyStreak,
            bestDailyStreakDays = maxOf(current.bestDailyStreakDays, nextDailyStreak),
            totalQuizzesCompleted = current.totalQuizzesCompleted + 1,
            lastStudyDateIso = todayIso,
            weeklyTestHistory = nextHistory
        )
        save(next)
        return next
    }

    private fun computeNextStreak(current: AcademyLocalProgressState, todayIso: String): Int {
        if (current.lastStudyDateIso == todayIso) return maxOf(1, current.dailyStreakDays)
        if (current.lastStudyDateIso.isBlank()) return 1
        return current.dailyStreakDays + 1
    }

    companion object {
        fun defaultFile(context: Context): File = File(context.filesDir, "nexora_academy_progress.json")

        fun todayIsoDate(): String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

        fun todayDisplayDate(): String = SimpleDateFormat("dd MMM yyyy", Locale.US).format(Date())

        fun countMasteredChapters(state: AcademyLocalProgressState): Int =
            state.chapterRecords.values.count { it.status == ChapterMasteryStatus.MASTERED }

        fun computeOverallAccuracyPct(state: AcademyLocalProgressState): Int {
            val quizScores = state.chapterRecords.values.mapNotNull { it.bestQuizScorePct }
            val testScores = state.weeklyTestHistory.map { it.accuracyPct }
            val all = quizScores + testScores
            return if (all.isEmpty()) 0 else all.average().roundToInt()
        }

        fun computeSubjectProgress(
            state: AcademyLocalProgressState,
            subject: ScienceMathSubject,
            tierFilter: AcademyTier? = null
        ): Pair<Int, Int> {
            val chapters = NexoraAcademyCurriculum.CHAPTERS.filter {
                it.subject == subject && (tierFilter == null || it.tier == tierFilter)
            }
            val mastered = chapters.count { ch ->
                state.chapterRecords[ch.code]?.status == ChapterMasteryStatus.MASTERED
            }
            return mastered to chapters.size
        }

        /**
         * Returns chapters where the student scored below 70% in a chapter quiz or missed in a weekly test.
         */
        fun computeFocusAreasToRevise(state: AcademyLocalProgressState): List<Pair<AcademyChapter, Int>> {
            val weakFromQuizzes = state.chapterRecords.values
                .filter { (it.bestQuizScorePct ?: 100) < 70 }
                .mapNotNull { rec ->
                    NexoraAcademyCurriculum.findChapterByCode(rec.chapterCode)?.let { ch ->
                        ch to (rec.bestQuizScorePct ?: 0)
                    }
                }
            val weakTopics = state.weeklyTestHistory
                .filter { it.accuracyPct < 70 }
                .flatMap { it.weakTopics }
                .toSet()
            val weakFromTests = if (weakTopics.isEmpty()) {
                emptyList()
            } else {
                NexoraAcademyCurriculum.CHAPTERS
                    .filter { it.topicTag in weakTopics && weakFromQuizzes.none { w -> w.first.code == it.code } }
                    .take(3)
                    .map { it to (state.chapterRecords[it.code]?.bestQuizScorePct ?: 55) }
            }
            return (weakFromQuizzes + weakFromTests).sortedBy { it.second }
        }

        /**
         * Builds the class-filtered Weekly Leaderboard ("This Week" vs "All-Time") with the
         * current student's live score & accuracy row highlighted clearly.
         */
        fun buildLeaderboard(
            state: AcademyLocalProgressState,
            grade: AcademyGrade,
            allTime: Boolean,
            currentUserName: String
        ): List<LeaderboardEntry> {
            val matchingTests = state.weeklyTestHistory.filter { it.gradeName == grade.name }
            val userScore = if (allTime) {
                matchingTests.sumOf { it.score } + countMasteredChapters(state) * 4
            } else {
                matchingTests.firstOrNull()?.score ?: minOf(20, countMasteredChapters(state) * 3)
            }
            val userMax = if (allTime) maxOf(20, matchingTests.sumOf { it.total }.coerceAtLeast(100)) else 20
            val userAcc = matchingTests.firstOrNull()?.accuracyPct ?: computeOverallAccuracyPct(state)

            val scale = if (allTime) 5 else 1
            val peers = listOf(
                Triple("Aarav Sharma", 19 * scale, 95),
                Triple("Diya Nair", 18 * scale, 90),
                Triple("Rohan Kulkarni", 17 * scale, 85),
                Triple("Meera Krishnan", 15 * scale, 75),
                Triple("Karthik Gowda", 13 * scale, 65)
            ).map { (name, sc, acc) ->
                LeaderboardEntry(
                    rank = 0,
                    studentName = name,
                    gradeLabel = grade.shortLabel,
                    score = sc,
                    maxScore = if (allTime) 100 else 20,
                    accuracyPct = acc,
                    isCurrentUser = false
                )
            }

            val currentUserEntry = LeaderboardEntry(
                rank = 0,
                studentName = currentUserName.ifBlank { "You (Student)" },
                gradeLabel = grade.shortLabel,
                score = userScore,
                maxScore = userMax,
                accuracyPct = userAcc,
                isCurrentUser = true
            )

            return (peers + currentUserEntry)
                .sortedWith(compareByDescending<LeaderboardEntry> { it.score }.thenByDescending { it.accuracyPct })
                .mapIndexed { idx, entry -> entry.copy(rank = idx + 1) }
        }

        fun formatStudyReportText(state: AcademyLocalProgressState, studentName: String): String {
            val mastered = countMasteredChapters(state)
            val total = NexoraAcademyCurriculum.CHAPTERS.size
            val acc = computeOverallAccuracyPct(state)
            val focus = computeFocusAreasToRevise(state)
            return buildString {
                appendLine("NEXORA ACADEMY — PERSONAL STUDY PROGRESS REPORT")
                appendLine("Generated: ${todayDisplayDate()}  |  100% Local On-Device Record")
                appendLine("Student: ${studentName.ifBlank { "Student" }}  |  Active Level: ${state.activeGrade.label}")
                appendLine("------------------------------------------------------------")
                appendLine("Daily Study Streak : ${state.dailyStreakDays} day(s)")
                appendLine("Chapters Mastered  : $mastered / $total")
                appendLine("Overall Accuracy   : $acc%")
                appendLine()
                appendLine("SUBJECT PROGRESS:")
                listOf(
                    ScienceMathSubject.MATHEMATICS,
                    ScienceMathSubject.PHYSICS,
                    ScienceMathSubject.CHEMISTRY,
                    ScienceMathSubject.BIOLOGY
                ).forEach { subj ->
                    val (done, cnt) = computeSubjectProgress(state, subj)
                    appendLine("  • ${subj.label}: $done / $cnt chapters mastered")
                }
                appendLine()
                appendLine("FOCUS AREAS TO REVISE (<70%):")
                if (focus.isEmpty()) {
                    appendLine("  • None flagged! Great accuracy across completed quizzes.")
                } else {
                    focus.forEach { (ch, sc) ->
                        appendLine("  • [${ch.code}] ${ch.title} (${ch.grade.shortLabel}) — Last Score: $sc%")
                    }
                }
                appendLine()
                appendLine("WEEKLY TEST HISTORY (${state.weeklyTestHistory.size} completed):")
                state.weeklyTestHistory.take(10).forEach { t ->
                    appendLine("  • ${t.dateLabel} | ${t.title} | ${t.score}/${t.total} (${t.accuracyPct}%)")
                }
            }
        }

        suspend fun exportTextLinesAsPdfLocally(
            context: Context,
            title: String,
            subtitle: String,
            lines: List<String>,
            filePrefix: String
        ): Result<LocalFileExport> = withContext(Dispatchers.IO) {
            val doc = PdfDocument()
            try {
                val pageWidth = 595
                val pageHeight = 842
                val margin = 42f
                val maxTextWidth = pageWidth - margin * 2

                val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.BLACK
                    textSize = 15.5f
                    isFakeBoldText = true
                }
                val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.rgb(55, 55, 55)
                    textSize = 10f
                    isFakeBoldText = true
                }
                val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.rgb(20, 20, 20)
                    textSize = 10.5f
                }
                val rulePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.rgb(185, 185, 185)
                    strokeWidth = 0.9f
                }
                val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.rgb(100, 100, 100)
                    textSize = 8.5f
                }

                // Word-wrap long lines cleanly
                val wrapped = mutableListOf<String>()
                for (raw in lines) {
                    if (raw.isBlank()) {
                        wrapped.add("")
                        continue
                    }
                    val words = raw.split(" ")
                    var line = ""
                    for (word in words) {
                        val candidate = if (line.isEmpty()) word else "$line $word"
                        if (bodyPaint.measureText(candidate) <= maxTextWidth) {
                            line = candidate
                        } else {
                            if (line.isNotEmpty()) wrapped.add(line)
                            line = word
                        }
                    }
                    if (line.isNotEmpty()) wrapped.add(line)
                }

                fun initWhiteInkFriendlyPage(p: PdfDocument.Page, pNum: Int) {
                    p.canvas.drawColor(Color.WHITE)
                    p.canvas.drawLine(margin, pageHeight - 36f, pageWidth - margin, pageHeight - 36f, rulePaint)
                    p.canvas.drawText("NEXORA AI • Ink-Friendly Print Edition — Page $pNum", margin, pageHeight - 22f, footerPaint)
                }

                var pageNumber = 1
                var page = doc.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create())
                initWhiteInkFriendlyPage(page, pageNumber)
                var y = 48f
                page.canvas.drawText(title, margin, y, titlePaint)
                y += 17f
                page.canvas.drawText(subtitle, margin, y, subPaint)
                y += 10f
                page.canvas.drawLine(margin, y, pageWidth - margin, y, rulePaint)
                y += 18f

                for (textLine in wrapped) {
                    if (y > pageHeight - 52f) {
                        doc.finishPage(page)
                        pageNumber++
                        page = doc.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create())
                        initWhiteInkFriendlyPage(page, pageNumber)
                        y = 48f
                    }
                    if (textLine.isNotEmpty()) {
                        page.canvas.drawText(textLine, margin, y, bodyPaint)
                    }
                    y += 15f
                }
                doc.finishPage(page)

                val bytes = ByteArrayOutputStream().use { out ->
                    doc.writeTo(out)
                    out.toByteArray()
                }
                val cleanPrefix = filePrefix.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(32).ifBlank { "Nexora_Academy" }
                val fileName = "${cleanPrefix}_${System.currentTimeMillis()}.pdf"

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    val values = ContentValues().apply {
                        put(MediaStore.MediaColumns.DISPLAY_NAME, fileName)
                        put(MediaStore.MediaColumns.MIME_TYPE, "application/pdf")
                        put(MediaStore.MediaColumns.RELATIVE_PATH, "${Environment.DIRECTORY_DOWNLOADS}/NexoraAI")
                        put(MediaStore.MediaColumns.IS_PENDING, 1)
                    }
                    val resolver = context.contentResolver
                    val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
                        ?: return@withContext Result.failure(IllegalStateException("Unable to create PDF file"))
                    resolver.openOutputStream(uri)?.use { it.write(bytes) }
                    values.clear()
                    values.put(MediaStore.MediaColumns.IS_PENDING, 0)
                    resolver.update(uri, values, null, null)
                    Result.success(
                        LocalFileExport(
                            uri = uri,
                            displayPath = "Downloads/NexoraAI/$fileName",
                            fileName = fileName,
                            sizeBytes = bytes.size.toLong(),
                            pageCount = pageNumber
                        )
                    )
                } else {
                    val dir = File(context.filesDir, "nexora_academy_exports").apply { if (!exists()) mkdirs() }
                    val target = File(dir, fileName)
                    FileOutputStream(target).use { it.write(bytes) }
                    Result.success(
                        LocalFileExport(
                            uri = Uri.fromFile(target),
                            displayPath = "App Storage/nexora_academy_exports/$fileName",
                            fileName = fileName,
                            sizeBytes = bytes.size.toLong(),
                            pageCount = pageNumber
                        )
                    )
                }
            } catch (e: Exception) {
                Result.failure(e)
            } finally {
                doc.close()
            }
        }
    }
}
