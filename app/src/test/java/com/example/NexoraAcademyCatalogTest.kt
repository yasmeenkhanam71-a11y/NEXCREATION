package com.example

import com.example.ui.screens.platform.AcademyDifficulty
import com.example.ui.screens.platform.AcademySubject
import com.example.ui.screens.platform.NexoraAcademyCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class NexoraAcademyCatalogTest {

    @Test
    fun flagshipBooksMatchExactSixRecommendedStarterTitles() {
        val flagships = NexoraAcademyCatalog.flagshipBooks
        assertEquals(6, flagships.size)
        val titles = flagships.map { it.title }.toSet()
        val expected = setOf(
            "Algebra and Trigonometry 2e",
            "Calculus, Volume 1",
            "Biology 2e",
            "Chemistry 2e",
            "University Physics, Volume 1",
            "Astronomy 2e"
        )
        assertEquals(expected, titles)
    }

    @Test
    fun catalogHasComprehensiveScienceAndMathCoverageAcrossAllSubjects() {
        assertTrue("Catalog should have at least 50 curated titles", NexoraAcademyCatalog.books.size >= 50)
        val mathCount = NexoraAcademyCatalog.books.count { it.subject == AcademySubject.MATHEMATICS }
        val scienceCount = NexoraAcademyCatalog.books.count {
            it.subject in setOf(
                AcademySubject.PHYSICS,
                AcademySubject.CHEMISTRY,
                AcademySubject.BIOLOGY,
                AcademySubject.ASTRONOMY_EARTH
            )
        }
        assertTrue("Expected at least 12 Mathematics textbooks, found $mathCount", mathCount >= 12)
        assertTrue("Expected at least 28 Science textbooks, found $scienceCount", scienceCount >= 28)

        val coveredSubjects = NexoraAcademyCatalog.books.map { it.subject }.toSet()
        assertEquals(AcademySubject.entries.toSet(), coveredSubjects)

        val coveredDifficulties = NexoraAcademyCatalog.books.map { it.difficulty }.toSet()
        assertEquals(AcademyDifficulty.entries.toSet(), coveredDifficulties)
    }

    @Test
    fun everyBookAndEveryChapterHasCompleteMetadataQuizAndQuestionAnswers() {
        val seenKeys = mutableSetOf<String>()
        for (book in NexoraAcademyCatalog.books) {
            assertTrue("Duplicate key: ${book.key}", seenKeys.add(book.key))
            assertTrue("Title blank for ${book.key}", book.title.isNotBlank())
            assertTrue("Authors blank for ${book.key}", book.authors.isNotBlank())
            assertTrue("Publisher blank for ${book.key}", book.publisher.isNotBlank())
            assertTrue("Edition blank for ${book.key}", book.edition.isNotBlank())
            assertTrue("Publication year invalid for ${book.key}", book.publicationYear >= 2000)
            assertTrue("Reading format blank for ${book.key}", book.readingFormat.isNotBlank())
            assertTrue("Source URL must be https for ${book.key}", book.sourceUrl.startsWith("https://"))
            assertTrue("License blank for ${book.key}", book.license.isNotBlank())
            assertTrue("Attribution blank for ${book.key}", book.attribution.isNotBlank())
            assertTrue("Chapters empty for ${book.key}", book.chapters.isNotEmpty())
            assertNotNull(
                "Related assessment paper missing for ${book.key} -> ${book.relatedPaperKey}",
                NexoraAcademyCatalog.findPaper(book.relatedPaperKey)
            )

            // Verify EVERY SINGLE LESSON (CHAPTER) has interactive Quiz Questions AND Q&A items
            for (chapter in book.chapters) {
                val lessonQuiz = NexoraAcademyCatalog.lessonQuizFor(book, chapter)
                assertTrue(
                    "Chapter ${chapter.number} of ${book.key} must have >= 3 quiz questions",
                    lessonQuiz.size >= 3
                )
                for (q in lessonQuiz) {
                    assertTrue(q.prompt.isNotBlank())
                    assertTrue(q.workedSolution.isNotBlank())
                    if (q.numericAnswer == null) {
                        assertTrue("MCQ must have >= 2 options", q.options.size >= 2)
                        assertTrue("correctIndex must be in bounds", q.correctIndex in q.options.indices)
                    }
                }

                val lessonQa = NexoraAcademyCatalog.lessonQaFor(book, chapter)
                assertTrue(
                    "Chapter ${chapter.number} of ${book.key} must have >= 3 Q&A pairs",
                    lessonQa.size >= 3
                )
                for (qa in lessonQa) {
                    assertTrue(qa.question.isNotBlank())
                    assertTrue(qa.answer.isNotBlank())
                    assertTrue(qa.keyTakeaway.isNotBlank())
                }
            }
        }
    }

    @Test
    fun resourceLibrariesIncludeAllFourRecommendedCollections() {
        val names = NexoraAcademyCatalog.resourceLibraries.map { it.name }
        assertEquals(listOf("OpenStax", "MIT OpenCourseWare", "LibreTexts", "CK-12"), names)
        for (lib in NexoraAcademyCatalog.resourceLibraries) {
            assertTrue(lib.summary.isNotBlank())
            assertTrue(lib.licenseNote.isNotBlank())
            assertTrue(lib.url.startsWith("https://"))
        }
    }

    @Test
    fun licenseComplianceGatesLocalRedistributionAppropriately() {
        val openStaxBooks = NexoraAcademyCatalog.books.filter { it.publisher == "OpenStax" }
        assertTrue(openStaxBooks.isNotEmpty())
        assertTrue("OpenStax CC BY 4.0 books allow local chapter notes", openStaxBooks.all { it.canRedistributeLocally })

        val linkOnlyCourse = NexoraAcademyCatalog.books.firstOrNull { it.key == "mit_ocw_intro_algorithms" }
        assertNotNull(linkOnlyCourse)
        assertFalse(
            "MIT 6.006 should enforce external reader link rather than local textbook redistribution",
            linkOnlyCourse!!.canRedistributeLocally
        )
    }

    @Test
    fun filterBooksSupportsQuerySubjectDifficultyAndFlagshipFilter() {
        val physicsAdvanced = NexoraAcademyCatalog.filterBooks(
            query = "",
            subject = AcademySubject.PHYSICS,
            difficulty = AcademyDifficulty.ADVANCED
        )
        assertTrue(physicsAdvanced.isNotEmpty())
        assertTrue(physicsAdvanced.all { it.subject == AcademySubject.PHYSICS && it.difficulty == AcademyDifficulty.ADVANCED })

        val mitMatches = NexoraAcademyCatalog.filterBooks(
            query = "OpenCourseWare",
            subject = null,
            difficulty = null
        )
        assertTrue(mitMatches.size >= 6)
        assertTrue(mitMatches.all { it.publisher.contains("OpenCourseWare", ignoreCase = true) })

        val flagshipChem = NexoraAcademyCatalog.filterBooks(
            query = "",
            subject = AcademySubject.CHEMISTRY,
            difficulty = null,
            flagshipOnly = true
        )
        assertEquals(listOf("Chemistry 2e"), flagshipChem.map { it.title })
    }

    @Test
    fun assessmentGradingHandlesBothMultipleChoiceAndNumericTolerance() {
        val statsPaper = NexoraAcademyCatalog.findPaper("paper_stats_cs")
        assertNotNull(statsPaper)
        val mcq = statsPaper!!.questions.first { it.numericAnswer == null }
        assertTrue(NexoraAcademyCatalog.isQuestionCorrect(mcq, mcq.correctIndex, null))
        assertFalse(NexoraAcademyCatalog.isQuestionCorrect(mcq, mcq.correctIndex + 1, null))

        val numeric = statsPaper.questions.first { it.numericAnswer != null }
        assertTrue(NexoraAcademyCatalog.isQuestionCorrect(numeric, null, "2.0"))
        assertTrue(NexoraAcademyCatalog.isQuestionCorrect(numeric, null, " 2.02 "))
        assertFalse(NexoraAcademyCatalog.isQuestionCorrect(numeric, null, "2.5"))
        assertFalse(NexoraAcademyCatalog.isQuestionCorrect(numeric, null, "abc"))
    }

    @Test
    fun searchableChapterIndexCoversAll54BooksAndFiltersBySubjectLikePhysicsAndMathematics() {
        assertTrue("Catalog must include at least 54 books", NexoraAcademyCatalog.books.size >= 54)
        val allChapters = NexoraAcademyCatalog.searchChapterIndex()
        assertEquals(NexoraAcademyCatalog.totalChapterCount, allChapters.size)
        assertTrue("Expected at least 140 indexed chapters across catalog", allChapters.size >= 140)

        val physicsChapters = NexoraAcademyCatalog.searchChapterIndex(subject = AcademySubject.PHYSICS)
        assertTrue("Physics filter must return chapters", physicsChapters.isNotEmpty())
        assertTrue(physicsChapters.all { it.book.subject == AcademySubject.PHYSICS })

        val mathChapters = NexoraAcademyCatalog.searchChapterIndex(subject = AcademySubject.MATHEMATICS)
        assertTrue("Mathematics filter must return chapters", mathChapters.isNotEmpty())
        assertTrue(mathChapters.all { it.book.subject == AcademySubject.MATHEMATICS })

        val counts = NexoraAcademyCatalog.subjectBookAndChapterCounts()
        assertEquals(NexoraAcademyCatalog.books.size, counts.values.sumOf { it.first })
        assertEquals(NexoraAcademyCatalog.totalChapterCount, counts.values.sumOf { it.second })
    }

    @Test
    fun searchableIndexFindsRelevantChaptersByTopicFormulaAndMultiWordQuery() {
        val maxwellMatches = NexoraAcademyCatalog.searchChapterIndex(
            query = "Maxwell",
            subject = AcademySubject.PHYSICS
        )
        assertTrue("Should find Physics chapters referencing Maxwell", maxwellMatches.isNotEmpty())
        assertTrue(maxwellMatches.all { it.book.subject == AcademySubject.PHYSICS })

        val derivativeMatches = NexoraAcademyCatalog.searchChapterIndex(
            query = "derivative",
            subject = AcademySubject.MATHEMATICS
        )
        assertTrue("Should find Mathematics chapters covering derivatives", derivativeMatches.isNotEmpty())
        assertTrue(derivativeMatches.all { it.book.subject == AcademySubject.MATHEMATICS })

        // Verify chapter-aware book filtering matches books via chapter topics/formulas
        val booksMatchingMaxwell = NexoraAcademyCatalog.filterBooks(
            query = "Maxwell",
            subject = AcademySubject.PHYSICS,
            difficulty = null
        )
        assertTrue("filterBooks should discover Physics textbooks containing Maxwell chapters", booksMatchingMaxwell.isNotEmpty())
    }
}
