package com.example

import com.example.academy.AcademyGrade
import com.example.academy.AcademyTier
import com.example.academy.ChapterMasteryStatus
import com.example.academy.NexoraAcademyCurriculum
import com.example.academy.NexoraAcademyProgressStore
import com.example.academy.ScienceMathSubject
import com.example.academy.WeeklyTestHistoryItem
import com.example.teacher.GradingRulesConfig
import com.example.teacher.GradingStrictness
import com.example.teacher.TeacherDifficulty
import com.example.teacher.TeacherModeEngine
import com.example.teacher.TeacherPaperConfig
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class AcademyProfileAndTeacherModeTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    @Test
    fun academyCurriculum_populatesAllTiersAndGradesWithDiagnosticQuizzes() {
        val chapters = NexoraAcademyCurriculum.CHAPTERS
        assertTrue("Expected at least 16 structured chapters", chapters.size >= 16)

        AcademyTier.entries.forEach { tier ->
            assertTrue(
                "Missing chapters for tier $tier",
                chapters.any { it.tier == tier }
            )
        }
        AcademyGrade.entries.forEach { grade ->
            assertTrue(
                "Missing chapters for grade $grade",
                chapters.any { it.grade == grade }
            )
        }

        // Every diagnostic quiz question must align misconception feedback 1-to-1 with options
        chapters.forEach { ch ->
            assertTrue("Chapter ${ch.code} needs formulas", ch.formulaSheet.isNotEmpty())
            assertTrue("Chapter ${ch.code} needs worked examples", ch.workedExamples.isNotEmpty())
            assertTrue("Chapter ${ch.code} needs YouTube refs", ch.youtubeLessons.isNotEmpty())
            assertTrue("Chapter ${ch.code} needs diagnostic quiz", ch.diagnosticQuiz.size >= 5)
            ch.diagnosticQuiz.forEach { q ->
                assertEquals(
                    "Option diagnostics mismatch in ${ch.code}/${q.id}",
                    q.options.size,
                    q.optionDiagnostics.size
                )
                assertTrue(q.correctIndex in q.options.indices)
            }
        }
    }

    @Test
    fun academyCurriculum_dividesEveryStandardFromClass6ToPu2WithAllFourSubjects() {
        val chapters = NexoraAcademyCurriculum.CHAPTERS
        assertEquals(
            "All chapter codes must be unique",
            chapters.size,
            chapters.map { it.code }.distinct().size
        )

        val schoolStandards = listOf(
            AcademyGrade.CLASS_6,
            AcademyGrade.CLASS_7,
            AcademyGrade.CLASS_8,
            AcademyGrade.CLASS_9,
            AcademyGrade.CLASS_10,
            AcademyGrade.PU_1,
            AcademyGrade.PU_2
        )
        val coreSubjects = listOf(
            ScienceMathSubject.MATHEMATICS,
            ScienceMathSubject.PHYSICS,
            ScienceMathSubject.CHEMISTRY,
            ScienceMathSubject.BIOLOGY
        )

        schoolStandards.forEach { grade ->
            val gradeLessons = NexoraAcademyCurriculum.chaptersForGrade(grade)
            assertTrue(
                "Standard ${grade.shortLabel} should have at least 4 lessons",
                gradeLessons.size >= 4
            )
            coreSubjects.forEach { subject ->
                assertTrue(
                    "Standard ${grade.shortLabel} is missing ${subject.label} lessons",
                    gradeLessons.any { it.subject == subject }
                )
            }
        }
    }

    @Test
    fun academyCurriculum_levelFinderAndWeeklyMockTestWorkCorrectly() {
        val allRight = NexoraAcademyCurriculum.LEVEL_FINDER_QUESTIONS.associate { it.id to it.correctIndex }
        val topResult = NexoraAcademyCurriculum.evaluateLevelFinder(allRight)
        assertEquals(AcademyGrade.FOUNDATION, topResult.recommendedGrade)
        assertEquals(NexoraAcademyCurriculum.LEVEL_FINDER_QUESTIONS.size, topResult.score)

        val allWrong = NexoraAcademyCurriculum.LEVEL_FINDER_QUESTIONS.associate { it.id to ((it.correctIndex + 1) % it.options.size) }
        val starterResult = NexoraAcademyCurriculum.evaluateLevelFinder(allWrong)
        assertEquals(AcademyGrade.CLASS_6, starterResult.recommendedGrade)
        assertEquals(0, starterResult.score)

        val mockTest = NexoraAcademyCurriculum.generateWeeklyMockTest(AcademyGrade.CLASS_10)
        assertEquals(20, mockTest.questions.size)
        assertEquals(20 * 60, mockTest.durationSeconds)
        assertEquals(20, mockTest.questions.map { it.id }.distinct().size)
    }

    @Test
    fun academyProgressStore_persistsStreakMasteryFocusAreasAndLeaderboard() {
        val storeFile = tempFolder.newFile("nexora_academy_progress_test.json")
        storeFile.delete()
        val store = NexoraAcademyProgressStore(storeFile)

        var state = store.load()
        state = store.updateActiveGrade(state, AcademyGrade.CLASS_10)
        state = store.recordChapterQuizAttempt(state, "M10.1", scorePct = 100, todayIso = "2026-12-08", maxAnswerStreak = 5)
        state = store.recordChapterQuizAttempt(state, "P10.2", scorePct = 40, todayIso = "2026-12-09", maxAnswerStreak = 2)
        state = store.recordWeeklyTestResult(
            current = state,
            item = WeeklyTestHistoryItem(
                id = "wt_1",
                dateLabel = "09 Dec 2026",
                gradeName = AcademyGrade.CLASS_10.name,
                title = "Weekly Sunday Mock Test • Class 10 (SSLC)",
                score = 16,
                total = 20,
                timeTakenSeconds = 740,
                accuracyPct = 80,
                weakTopics = listOf("Electricity")
            ),
            todayIso = "2026-12-09"
        )

        // Reload from disk to verify atomic Moshi persistence
        val reloaded = store.load()
        assertEquals(AcademyGrade.CLASS_10, reloaded.activeGrade)
        assertEquals(2, reloaded.dailyStreakDays)
        assertEquals(2, reloaded.bestDailyStreakDays)
        assertEquals(5, reloaded.bestQuizAnswerStreak)
        assertEquals(3, reloaded.totalQuizzesCompleted)
        assertEquals(1, NexoraAcademyProgressStore.countMasteredChapters(reloaded))
        assertEquals(ChapterMasteryStatus.MASTERED, reloaded.chapterRecords["M10.1"]?.status)
        assertEquals(ChapterMasteryStatus.IN_PROGRESS, reloaded.chapterRecords["P10.2"]?.status)

        // Focus areas <70% should flag P10.2
        val focusAreas = NexoraAcademyProgressStore.computeFocusAreasToRevise(reloaded)
        assertTrue(focusAreas.any { it.first.code == "P10.2" && it.second == 40 })

        // Leaderboard should contain current user row and be sorted descending
        val board = NexoraAcademyProgressStore.buildLeaderboard(
            state = reloaded,
            grade = AcademyGrade.CLASS_10,
            allTime = false,
            currentUserName = "Priya"
        )
        assertTrue(board.any { it.isCurrentUser && it.studentName == "Priya" && it.score == 16 })
        assertEquals((1..board.size).toList(), board.map { it.rank })

        val report = NexoraAcademyProgressStore.formatStudyReportText(reloaded, "Priya")
        assertTrue(report.contains("Priya"))
        assertTrue(report.contains("P10.2"))

        val (mathDone, mathTotal) = NexoraAcademyProgressStore.computeSubjectProgress(
            reloaded,
            ScienceMathSubject.MATHEMATICS
        )
        assertEquals(1, mathDone)
        assertTrue(mathTotal >= 4)
    }

    @Test
    fun teacherModeEngine_generatesStructuredQuestionPaperAndAnswerKey() {
        val paper = TeacherModeEngine.generateQuestionPaper(
            TeacherPaperConfig(
                classLevel = "Class 10 (SSLC / Board)",
                subject = "Custom",
                customSubject = "Physics & Robotics",
                chapterOrSyllabus = "Electricity & Ohm Law",
                totalMarks = 40,
                difficulty = TeacherDifficulty.BOARD_LEVEL,
                mcqCount = 4,
                fillBlankCount = 3,
                shortAnswerCount = 3,
                longAnswerCount = 2
            )
        )

        assertEquals("Physics & Robotics", paper.subject)
        assertEquals(12, paper.questions.size)
        assertEquals(4, paper.questions.count { it.type == "MCQ" })
        assertEquals(3, paper.questions.count { it.type == "Fill-in-the-blank" })
        assertEquals(3, paper.questions.count { it.type == "Short Answer" })
        assertEquals(2, paper.questions.count { it.type == "Long Answer" })

        val paperOnly = paper.formatQuestionPaperText(includeAnswerKey = false)
        val withKey = paper.formatQuestionPaperText(includeAnswerKey = true)
        assertTrue(!paperOnly.contains("Marking Scheme:"))
        assertTrue(withKey.contains("Marking Scheme:"))
        assertNotNull(paper.formatAnswerKeyOnlyText())
    }

    @Test
    fun teacherModeEngine_answerSheetGraderHonorsSpellingPartialCreditAndStrictness() {
        val officialKey = """
            Q1 [4m]: Ohm law voltage current resistance constant temperature
            Q2 [4m]: Mitochondria generates ATP energy aerobic cellular respiration
        """.trimIndent()

        // Contains typos ("temprature", "mitocondria") and partial coverage on Q2
        val studentSheet = """
            Q1: Ohm law relates voltage current resistance at constant temprature
            Q2: Mitocondria makes ATP energy
        """.trimIndent()

        val withSpellingDeduction = TeacherModeEngine.gradeAnswerSheetLocally(
            officialAnswerKey = officialKey,
            studentAnswers = studentSheet,
            rules = GradingRulesConfig(
                deductSpellingGrammar = true,
                spellingPenaltyPerError = 0.5,
                allowPartialCredit = true,
                strictness = GradingStrictness.STANDARD
            )
        )

        val withoutSpellingDeduction = TeacherModeEngine.gradeAnswerSheetLocally(
            officialAnswerKey = officialKey,
            studentAnswers = studentSheet,
            rules = GradingRulesConfig(
                deductSpellingGrammar = false,
                spellingPenaltyPerError = 0.5,
                allowPartialCredit = true,
                strictness = GradingStrictness.STANDARD
            )
        )

        val withoutPartialCredit = TeacherModeEngine.gradeAnswerSheetLocally(
            officialAnswerKey = officialKey,
            studentAnswers = studentSheet,
            rules = GradingRulesConfig(
                deductSpellingGrammar = false,
                spellingPenaltyPerError = 0.5,
                allowPartialCredit = false,
                strictness = GradingStrictness.STRICT_BOARD
            )
        )

        assertEquals(2, withSpellingDeduction.spellingErrorCount)
        assertTrue(withSpellingDeduction.totalSpellingPenalty > 0.0)
        assertTrue(
            "Spelling deduction should reduce total awarded marks",
            withSpellingDeduction.totalAwarded < withoutSpellingDeduction.totalAwarded
        )
        assertTrue(
            "Turning off partial credit under Strict Board should award fewer or equal marks",
            withoutPartialCredit.totalAwarded <= withoutSpellingDeduction.totalAwarded
        )
        assertEquals(2, withSpellingDeduction.breakdown.size)
    }
}
