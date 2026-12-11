package com.example.teacher

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import com.example.academy.NexoraAcademyCurriculum
import com.example.academy.NexoraAcademyProgressStore
import com.example.data.repository.AiRepository
import com.example.quicktools.LocalFileExport
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.util.Locale
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

enum class TeacherDifficulty(val label: String) {
    EASY("Easy"),
    BALANCED("Balanced"),
    BOARD_LEVEL("Board-Level")
}

enum class GradingStrictness(val label: String, val multiplier: Double) {
    LENIENT("Lenient", 1.08),
    STANDARD("Standard", 1.0),
    STRICT_BOARD("Strict Board", 0.90)
}

data class TeacherPaperConfig(
    val classLevel: String = "Class 10 (SSLC / Board)",
    val subject: String = "Mathematics",
    val customSubject: String = "",
    val chapterOrSyllabus: String = "Quadratic Equations & Electricity",
    val totalMarks: Int = 40,
    val difficulty: TeacherDifficulty = TeacherDifficulty.BALANCED,
    val mcqCount: Int = 5,
    val fillBlankCount: Int = 5,
    val shortAnswerCount: Int = 5,
    val longAnswerCount: Int = 3
) {
    val resolvedSubject: String
        get() = if (subject == "Custom" && customSubject.isNotBlank()) customSubject.trim() else subject
}

data class PaperQuestion(
    val number: Int,
    val section: String,
    val type: String,
    val marks: Int,
    val prompt: String,
    val options: List<String> = emptyList(),
    val answerKey: String,
    val markingScheme: String
)

data class GeneratedQuestionPaper(
    val schoolHeader: String,
    val examTitle: String,
    val classLevel: String,
    val subject: String,
    val topicFocus: String,
    val totalMarks: Int,
    val durationLabel: String,
    val difficulty: TeacherDifficulty,
    val instructions: List<String>,
    val questions: List<PaperQuestion>
) {
    fun formatQuestionPaperText(includeAnswerKey: Boolean = false): String = buildString {
        appendLine(schoolHeader)
        appendLine(examTitle)
        appendLine("Class: $classLevel   |   Subject: $subject   |   Difficulty: ${difficulty.label}")
        appendLine("Topics: $topicFocus   |   Max Marks: $totalMarks   |   Time: $durationLabel")
        appendLine("============================================================")
        appendLine("GENERAL INSTRUCTIONS:")
        instructions.forEachIndexed { idx, line -> appendLine("${idx + 1}. $line") }
        appendLine()
        questions.groupBy { it.section }.forEach { (sectionTitle, qs) ->
            val secMarks = qs.sumOf { it.marks }
            appendLine("$sectionTitle  [$secMarks Marks]")
            appendLine("------------------------------------------------------------")
            qs.forEach { q ->
                appendLine("Q${q.number}. ${q.prompt}  [${q.marks} Mark${if (q.marks > 1) "s" else ""}]")
                q.options.forEachIndexed { oIdx, opt ->
                    appendLine("    (${('A' + oIdx)}) $opt")
                }
                if (includeAnswerKey) {
                    appendLine("    Answer Key: ${q.answerKey}")
                    appendLine("    Marking Scheme: ${q.markingScheme}")
                }
                appendLine()
            }
        }
    }

    fun formatAnswerKeyOnlyText(): String = buildString {
        appendLine("OFFICIAL ANSWER KEY & MARKING SCHEME")
        appendLine("$classLevel • $subject ($topicFocus) • Max Marks: $totalMarks")
        appendLine("============================================================")
        questions.forEach { q ->
            appendLine("Q${q.number} [${q.marks}m]: ${q.answerKey} | Rubric: ${q.markingScheme}")
        }
    }
}

data class GradingRulesConfig(
    val deductSpellingGrammar: Boolean = true,
    val spellingPenaltyPerError: Double = 0.5,
    val allowPartialCredit: Boolean = true,
    val strictness: GradingStrictness = GradingStrictness.STANDARD
)

data class GradedQuestionItem(
    val questionNo: Int,
    val maxMarks: Double,
    val awardedMarks: Double,
    val spellingDeduction: Double,
    val partialCreditApplied: Boolean,
    val status: String,
    val feedback: String
)

data class AnswerSheetGradeResult(
    val totalAwarded: Double,
    val totalMax: Double,
    val percentage: Int,
    val gradeLetter: String,
    val spellingErrorCount: Int,
    val totalSpellingPenalty: Double,
    val overallSummary: String,
    val breakdown: List<GradedQuestionItem>,
    val aiVisionNotes: String? = null
)

object TeacherModeEngine {

    val CLASS_LEVELS = listOf(
        "Class 6",
        "Class 7",
        "Class 8",
        "Class 9",
        "Class 10 (SSLC / Board)",
        "PU 1",
        "PU 2"
    )

    val SUBJECTS = listOf(
        "Mathematics",
        "Science",
        "Physics",
        "Chemistry",
        "Biology",
        "English",
        "Hindi",
        "Custom"
    )

    val TOTAL_MARKS_OPTIONS = listOf(20, 40, 80)

    private val COMMON_TYPO_DICTIONARY = setOf(
        "recieve", "definately", "seperate", "occured", "untill", "becuase", "bcoz",
        "equasion", "formulla", "velosity", "aceleration", "electrisity", "molecul",
        "photosyntesis", "mitocondria", "gravitty", "resistence", "voltge", "temprature",
        "calcluate", "answeres", "grammer", "speling", "theorum", "quadretic", "triangel"
    )

    fun generateQuestionPaper(config: TeacherPaperConfig): GeneratedQuestionPaper {
        val subject = config.resolvedSubject
        val topic = config.chapterOrSyllabus.ifBlank { "$subject Core Chapters" }
        val mcqN = config.mcqCount.coerceIn(0, 20)
        val fibN = config.fillBlankCount.coerceIn(0, 15)
        val shortN = config.shortAnswerCount.coerceIn(0, 15)
        val longN = config.longAnswerCount.coerceIn(0, 10)

        val mcqMarks = 1
        val fibMarks = 1
        val remainingAfterObj = max(4, config.totalMarks - (mcqN * mcqMarks + fibN * fibMarks))
        val shortMarks = if (config.totalMarks >= 80) 3 else 2
        val longMarks = if (longN > 0) {
            max(3, ((remainingAfterObj - shortN * shortMarks).toDouble() / longN).roundToInt()).coerceIn(3, 8)
        } else 5

        val curriculumMatches = NexoraAcademyCurriculum.CHAPTERS.filter { ch ->
            ch.subject.label.equals(subject, ignoreCase = true) ||
                (subject.equals("Science", ignoreCase = true) && ch.subject.label in setOf("Physics", "Chemistry", "Biology")) ||
                topic.contains(ch.title.split(" ").first(), ignoreCase = true)
        }
        val quizPool = curriculumMatches.flatMap { it.diagnosticQuiz }
            .ifEmpty { NexoraAcademyCurriculum.CHAPTERS.flatMap { it.diagnosticQuiz } }
        val conceptPool = curriculumMatches.flatMap { ch ->
            ch.coreConcepts.map { Triple(ch.title, it.first, it.second) }
        }
        val formulaPool = curriculumMatches.flatMap { it.formulaSheet }

        val questions = mutableListOf<PaperQuestion>()
        var qNum = 1
        val isStemSubject = subject in setOf("Mathematics", "Science", "Physics", "Chemistry", "Biology")

        for (i in 0 until mcqN) {
            val src = quizPool.getOrNull(i % quizPool.size)
            val prompt = if (src != null && isStemSubject) {
                src.prompt
            } else {
                "(${config.difficulty.label}) Which key principle best applies to $topic in $subject (Item #${i + 1})?"
            }
            val options = if (src != null && isStemSubject) {
                src.options
            } else {
                listOf("Core textbook rule of $topic", "Auxiliary exception", "Inverse boundary condition", "None of the above")
            }
            val correctIdx = if (src != null && isStemSubject) src.correctIndex else 0
            val ansText = "${('A' + correctIdx)}. ${options.getOrElse(correctIdx) { options.first() }}"
            questions.add(
                PaperQuestion(
                    number = qNum++,
                    section = "SECTION A — MULTIPLE CHOICE QUESTIONS",
                    type = "MCQ",
                    marks = mcqMarks,
                    prompt = prompt,
                    options = options,
                    answerKey = ansText,
                    markingScheme = "1 mark for correct option (${('A' + correctIdx)}); 0 for incorrect."
                )
            )
        }

        for (i in 0 until fibN) {
            val formula = formulaPool.getOrNull(i)
            val (prompt, key) = if (formula != null && formula.contains("=")) {
                val lhs = formula.substringBefore("=").trim()
                val rhs = formula.substringAfter("=").trim()
                "Complete the standard relation in $topic:  $lhs = __________________." to rhs
            } else {
                "Fill in the blank: In ${config.classLevel} $subject, the primary principle governing $topic (Item ${i + 1}) is __________________." to
                    "Standard $topic Principle"
            }
            questions.add(
                PaperQuestion(
                    number = qNum++,
                    section = "SECTION B — FILL IN THE BLANKS",
                    type = "Fill-in-the-blank",
                    marks = fibMarks,
                    prompt = prompt,
                    answerKey = key,
                    markingScheme = "1 mark for exact keyword/formula; accept equivalent notation."
                )
            )
        }

        for (i in 0 until shortN) {
            val concept = conceptPool.getOrNull(i)
            val prompt = if (concept != null) {
                "State and briefly explain \"${concept.second}\" from ${concept.first} with one formula or example."
            } else {
                "Explain concept #${i + 1} of $topic for ${config.classLevel} $subject with a clear example."
            }
            val key = concept?.third ?: "Accurate definition + formula + 1 illustrative example for $topic."
            questions.add(
                PaperQuestion(
                    number = qNum++,
                    section = "SECTION C — SHORT ANSWER QUESTIONS",
                    type = "Short Answer",
                    marks = shortMarks,
                    prompt = prompt,
                    answerKey = key,
                    markingScheme = "1 mark definition/law + ${max(1, shortMarks - 1)} mark(s) for formula or supporting step."
                )
            )
        }

        for (i in 0 until longN) {
            val chapter = curriculumMatches.getOrNull(i % max(1, curriculumMatches.size))
            val example = chapter?.workedExamples?.firstOrNull()
            val prompt = if (example != null && i == 0) {
                "Derive the governing relationship for ${chapter.title} and solve: ${example.problem}"
            } else {
                "(${config.difficulty.label}) Solve and justify step-by-step an application problem on $topic (${config.classLevel} $subject, Case ${i + 1})."
            }
            val key = if (example != null && i == 0) {
                "${example.steps.joinToString(" -> ")} | Final Answer: ${example.finalAnswer}"
            } else {
                "Structured derivation/diagram + stepwise substitution + verified final answer with SI units."
            }
            questions.add(
                PaperQuestion(
                    number = qNum++,
                    section = "SECTION D — LONG ANSWER & DERIVATION QUESTIONS",
                    type = "Long Answer",
                    marks = longMarks,
                    prompt = prompt,
                    answerKey = key,
                    markingScheme = "1 mark diagram/given + ${max(1, longMarks - 2)} marks stepwise method + 1 mark final answer with units."
                )
            )
        }

        val computedTotal = questions.sumOf { it.marks }.coerceAtLeast(1)
        val duration = when {
            computedTotal >= 70 -> "3 Hours"
            computedTotal >= 35 -> "1 Hr 30 Mins"
            else -> "45 Mins"
        }

        return GeneratedQuestionPaper(
            schoolHeader = "NEXORA ACADEMIC ASSESSMENT BOARD",
            examTitle = "${config.difficulty.label.uppercase(Locale.US)} ASSESSMENT • ${subject.uppercase(Locale.US)}",
            classLevel = config.classLevel,
            subject = subject,
            topicFocus = topic,
            totalMarks = computedTotal,
            durationLabel = duration,
            difficulty = config.difficulty,
            instructions = listOf(
                "All sections are compulsory. Marks are indicated clearly against each question.",
                "Show neat step-by-step working and standard SI units where applicable.",
                "Draw clean labeled diagrams wherever required for full credit."
            ),
            questions = questions
        )
    }

    suspend fun exportQuestionPaperPdfLocally(
        context: Context,
        paper: GeneratedQuestionPaper,
        includeAnswerKey: Boolean
    ): Result<LocalFileExport> {
        val text = paper.formatQuestionPaperText(includeAnswerKey = includeAnswerKey)
        return NexoraAcademyProgressStore.exportTextLinesAsPdfLocally(
            context = context,
            title = "${paper.classLevel} • ${paper.subject} Question Paper",
            subtitle = "${paper.examTitle} | Max Marks: ${paper.totalMarks} | Time: ${paper.durationLabel}",
            lines = text.lines(),
            filePrefix = "Nexora_Paper_${paper.subject}"
        )
    }

    suspend fun exportGradedReportPdfLocally(
        context: Context,
        result: AnswerSheetGradeResult
    ): Result<LocalFileExport> {
        val lines = buildList {
            add("EVALUATION SUMMARY: ${formatHalf(result.totalAwarded)} / ${formatHalf(result.totalMax)} Marks (${result.percentage}% • Grade ${result.gradeLetter})")
            add(result.overallSummary)
            if (result.spellingErrorCount > 0) {
                add("Spelling & Grammar Deductions: ${result.spellingErrorCount} error(s) (-${formatHalf(result.totalSpellingPenalty)} marks)")
            }
            add("")
            add("QUESTION-BY-QUESTION BREAKDOWN:")
            add("------------------------------------------------------------")
            result.breakdown.forEach { item ->
                add("Q${item.questionNo}: ${formatHalf(item.awardedMarks)} / ${formatHalf(item.maxMarks)} [${item.status}] — ${item.feedback}")
            }
            result.aiVisionNotes?.takeIf { it.isNotBlank() }?.let { notes ->
                add("")
                add("NEXORA AI / VISION EXAMINER NOTES:")
                add("------------------------------------------------------------")
                addAll(notes.lines())
            }
        }
        return NexoraAcademyProgressStore.exportTextLinesAsPdfLocally(
            context = context,
            title = "NEXORA Teacher Mode — Graded Answer Sheet Report",
            subtitle = "Score: ${formatHalf(result.totalAwarded)}/${formatHalf(result.totalMax)} (${result.percentage}% • Grade ${result.gradeLetter})",
            lines = lines,
            filePrefix = "Nexora_Graded_Report"
        )
    }

    fun gradeAnswerSheetLocally(
        officialAnswerKey: String,
        studentAnswers: String,
        rules: GradingRulesConfig
    ): AnswerSheetGradeResult {
        val keyMap = parseOfficialAnswerKey(officialAnswerKey)
        val studentMap = parseStudentAnswerLines(studentAnswers)

        val effectiveKeys = if (keyMap.isNotEmpty()) {
            keyMap
        } else {
            mapOf(
                1 to ("3" to 4.0),
                2 to ("ohm law voltage current resistance v = ir" to 4.0),
                3 to ("mitochondria atp energy respiration" to 4.0)
            )
        }

        var totalSpellingErrors = 0
        var totalSpellingPenalty = 0.0
        val items = mutableListOf<GradedQuestionItem>()

        effectiveKeys.toSortedMap().forEach { (qNo, pair) ->
            val (expected, maxMarks) = pair
            val studentResp = studentMap[qNo].orEmpty().trim()
            val expectedTokens = tokenizeMeaningful(expected)
            val studentTokens = tokenizeMeaningful(studentResp)

            val overlapRatio = if (expectedTokens.isEmpty()) {
                if (studentResp.isNotBlank()) 1.0 else 0.0
            } else {
                val matched = expectedTokens.count { it in studentTokens }
                matched.toDouble() / expectedTokens.size.toDouble()
            }

            val rawRatio = (overlapRatio * rules.strictness.multiplier).coerceIn(0.0, 1.0)
            val baseAward = when {
                studentResp.isBlank() -> 0.0
                rawRatio >= 0.72 -> maxMarks
                rawRatio >= 0.25 && rules.allowPartialCredit -> roundHalf(maxMarks * rawRatio)
                else -> 0.0
            }

            val qSpellingErrs = if (rules.deductSpellingGrammar) countSpellingAndGrammarIssues(studentResp) else 0
            totalSpellingErrors += qSpellingErrs
            val penalty = if (rules.deductSpellingGrammar && baseAward > 0.0) {
                min(baseAward, roundHalf(qSpellingErrs * rules.spellingPenaltyPerError))
            } else 0.0
            totalSpellingPenalty += penalty

            val finalAward = max(0.0, roundHalf(baseAward - penalty))
            val partialApplied = baseAward > 0.0 && baseAward < maxMarks && rules.allowPartialCredit
            val status = when {
                finalAward >= maxMarks - 0.01 -> "Full"
                finalAward > 0.0 -> "Partial"
                else -> "Incorrect"
            }
            val feedback = buildString {
                when (status) {
                    "Full" -> append("Accurate concept & key steps matched.")
                    "Partial" -> append(
                        if (partialApplied) "Partial credit awarded for correct steps/keywords; refine final precision."
                        else "Core answer matched with rubric adjustment."
                    )
                    else -> append(
                        if (studentResp.isBlank()) "No answer attempted for Q$qNo."
                        else if (!rules.allowPartialCredit && rawRatio >= 0.25) "Partial credit is OFF; full rubric key required."
                        else "Key concept/answer did not match expected rubric."
                    )
                }
                if (penalty > 0.0) {
                    append(" (-${formatHalf(penalty)} spelling/grammar deduction)")
                }
            }

            items.add(
                GradedQuestionItem(
                    questionNo = qNo,
                    maxMarks = maxMarks,
                    awardedMarks = finalAward,
                    spellingDeduction = penalty,
                    partialCreditApplied = partialApplied,
                    status = status,
                    feedback = feedback
                )
            )
        }

        val totalMax = items.sumOf { it.maxMarks }.coerceAtLeast(1.0)
        val totalAwarded = roundHalf(items.sumOf { it.awardedMarks })
        val pct = ((totalAwarded / totalMax) * 100.0).roundToInt().coerceIn(0, 100)
        val grade = when {
            pct >= 90 -> "A+"
            pct >= 80 -> "A"
            pct >= 70 -> "B+"
            pct >= 60 -> "B"
            pct >= 45 -> "C"
            else -> "Needs Review"
        }

        return AnswerSheetGradeResult(
            totalAwarded = totalAwarded,
            totalMax = totalMax,
            percentage = pct,
            gradeLetter = grade,
            spellingErrorCount = totalSpellingErrors,
            totalSpellingPenalty = roundHalf(totalSpellingPenalty),
            overallSummary = "Evaluated ${items.size} questions under ${rules.strictness.label} rubric" +
                (if (rules.allowPartialCredit) " with partial credit ON" else " with partial credit OFF") +
                (if (rules.deductSpellingGrammar) " & -${rules.spellingPenaltyPerError}/error spelling check." else "."),
            breakdown = items
        )
    }

    suspend fun gradeAnswerSheetWithAi(
        context: Context,
        aiRepository: AiRepository?,
        officialAnswerKey: String,
        studentText: String,
        studentImageUri: Uri?,
        rules: GradingRulesConfig
    ): AnswerSheetGradeResult = withContext(Dispatchers.IO) {
        val baseLocal = gradeAnswerSheetLocally(
            officialAnswerKey = officialAnswerKey,
            studentAnswers = studentText.ifBlank { "Q1: Handwritten submission attached via image" },
            rules = rules
        )

        if (aiRepository == null) return@withContext baseLocal

        val rubricPrompt = """
            You are NEXORA Teacher Mode AI Examiner.
            Official Answer Key & Marking Scheme:
            $officialAnswerKey

            Grading Rules:
            - Strictness: ${rules.strictness.label}
            - Allow Partial Credit for steps/concepts: ${rules.allowPartialCredit}
            - Deduct marks for spelling & grammar mistakes: ${rules.deductSpellingGrammar} (${rules.spellingPenaltyPerError} marks per error)

            ${if (studentImageUri != null) "Read the handwritten student answer sheet image carefully." else "Student Submitted Text:\n$studentText"}

            Provide a concise, structured evaluation listing:
            1. Question-by-question marks awarded, partial credit notes, and any spelling/grammar deductions.
            2. Overall strengths and 2 actionable improvement tips.
        """.trimIndent()

        val aiNotes = if (studentImageUri != null) {
            val base64 = encodeUriToJpegBase64(context, studentImageUri)
            if (base64 != null) {
                aiRepository.analyzeImageOnce(
                    imageBase64 = base64,
                    prompt = rubricPrompt,
                    systemInstruction = "You are NEXORA Vision Academic Examiner evaluating handwritten student answer sheets fairly."
                ).getOrNull()
            } else null
        } else {
            aiRepository.generateTextOnce(
                prompt = rubricPrompt,
                systemInstruction = "You are NEXORA Teacher Mode Academic Examiner."
            ).getOrNull()
        }

        baseLocal.copy(aiVisionNotes = aiNotes)
    }

    private fun encodeUriToJpegBase64(context: Context, uri: Uri): String? {
        return try {
            val raw = context.contentResolver.openInputStream(uri)?.use { it.readBytes() } ?: return null
            val bmp = BitmapFactory.decodeByteArray(raw, 0, raw.size) ?: return null
            val scaled = if (bmp.width > 1024) {
                val h = (bmp.height * (1024.0 / bmp.width)).roundToInt().coerceAtLeast(1)
                Bitmap.createScaledBitmap(bmp, 1024, h, true)
            } else bmp
            val jpegBytes = ByteArrayOutputStream().use { out ->
                scaled.compress(Bitmap.CompressFormat.JPEG, 80, out)
                out.toByteArray()
            }
            if (scaled !== bmp) scaled.recycle()
            bmp.recycle()
            Base64.encodeToString(jpegBytes, Base64.NO_WRAP)
        } catch (_: Exception) {
            null
        }
    }

    private fun parseOfficialAnswerKey(raw: String): Map<Int, Pair<String, Double>> {
        val result = linkedMapOf<Int, Pair<String, Double>>()
        val regex = Regex("""^(?:Q|q)?\s*(\d+)\s*(?:\[(\d+(?:\.\d+)?)\s*m(?:arks?)?\])?\s*[:.)\-]\s*(.+)$""")
        var autoIdx = 1
        raw.lines().map { it.trim() }.filter { it.isNotEmpty() }.forEach { line ->
            val match = regex.find(line)
            if (match != null) {
                val qNum = match.groupValues[1].toIntOrNull() ?: autoIdx
                val marks = match.groupValues[2].toDoubleOrNull() ?: 4.0
                val body = match.groupValues[3].trim()
                result[qNum] = body to marks
                autoIdx = max(autoIdx, qNum + 1)
            } else if (line.length > 3 && !line.startsWith("=") && !line.startsWith("OFFICIAL")) {
                result[autoIdx] = line to 4.0
                autoIdx++
            }
        }
        return result
    }

    private fun parseStudentAnswerLines(raw: String): Map<Int, String> =
        parseOfficialAnswerKey(raw).mapValues { it.value.first }

    private fun tokenizeMeaningful(text: String): Set<String> {
        val stop = setOf("the", "is", "of", "and", "to", "a", "in", "for", "with", "that", "on", "as", "by", "or", "an")
        return text.lowercase(Locale.US)
            .split(Regex("[^a-z0-9.=+\\-]+"))
            .filter { it.length >= 2 && it !in stop }
            .toSet()
    }

    fun countSpellingAndGrammarIssues(text: String): Int {
        if (text.isBlank()) return 0
        val words = text.lowercase(Locale.US).split(Regex("[^a-z]+")).filter { it.isNotBlank() }
        var errors = words.count { it in COMMON_TYPO_DICTIONARY }
        for (i in 1 until words.size) {
            if (words[i] == words[i - 1] && words[i].length >= 2) errors++
        }
        return errors
    }

    private fun roundHalf(value: Double): Double = (value * 2.0).roundToInt() / 2.0

    fun formatHalf(value: Double): String =
        if (value % 1.0 == 0.0) value.roundToInt().toString() else String.format(Locale.US, "%.1f", value)
}
