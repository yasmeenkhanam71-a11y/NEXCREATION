package com.example

import com.example.codeacademy.AcademyLevel
import com.example.codeacademy.CodeAcademyCatalog
import com.example.codeacademy.CodeAcademyEcosystemCatalog
import com.example.codeacademy.CodeAcademyRepository
import com.example.codeacademy.CodeAcademySandboxEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class CodeAcademyEngineTest {

    @Test
    fun catalogProvidesAll20LanguagesAnd4LearningLevels() {
        assertEquals(20, CodeAcademyCatalog.languages.size)
        val required = setOf(
            "Python", "Java", "JavaScript", "TypeScript", "C", "C++", "C#",
            "HTML", "CSS", "PHP", "SQL", "Kotlin", "Swift", "Go", "Rust",
            "Dart", "Ruby", "R", "MATLAB", "Bash"
        )
        assertEquals(required, CodeAcademyCatalog.languages.map { it.name }.toSet())
        CodeAcademyCatalog.languages.forEach { lang ->
            assertEquals("Each language should have 4 level lessons", 4, lang.lessons.size)
        }
        AcademyLevel.entries.forEach { lvl ->
            assertTrue(
                "Level ${lvl.title} should have roadmap topics",
                CodeAcademyCatalog.fourLevelTopics.any { it.level == lvl }
            )
        }
        assertEquals(14, CodeAcademyEcosystemCatalog.cyberSecurityLessons.size)
        assertEquals(5, CodeAcademyEcosystemCatalog.cyberSandboxLabs.size)
        assertEquals(11, CodeAcademyEcosystemCatalog.projectTemplates.size)
        assertTrue(CodeAcademyEcosystemCatalog.codingChallenges.any { it.isDaily })
    }

    @Test
    fun pythonSandboxExecutesRealFunctionsMathAndDebugTrace() {
        val code = """
            import math
            def analyze_scores(scores):
                avg = round(sum(scores) / len(scores), 2)
                return avg, max(scores)
            avg, top = analyze_scores([84, 91, 96])
            print(f"Avg={avg} Top={top}")
            print("Sqrt:", math.sqrt(144))
            assert top == 96
        """.trimIndent()

        val result = CodeAcademySandboxEngine.runPython(code, captureDebugTrace = true)
        assertTrue("Expected sandbox run to succeed: ${result.stderr}", result.success)
        assertTrue(result.stdout.contains("Avg=90.33 Top=96"))
        assertTrue(result.stdout.contains("Sqrt: 12.0"))
        assertTrue(result.debugTrace.isNotEmpty())
    }

    @Test
    fun pythonSandboxBlocksUnauthorizedSystemAndInfiniteLoops() {
        val unsafeImport = CodeAcademySandboxEngine.runPython("import os\nprint('should block')")
        assertFalse(unsafeImport.success)
        assertTrue(unsafeImport.blockedBySandbox)

        val infiniteLoop = CodeAcademySandboxEngine.runPython("x = 0\nwhile True:\n    x += 1")
        assertFalse(infiniteLoop.success)
        assertTrue(infiniteLoop.blockedBySandbox)
    }

    @Test
    fun automatedChallengeEvaluatorValidatesAllBuiltInChallenges() {
        CodeAcademyEcosystemCatalog.codingChallenges.forEach { challenge ->
            val passEval = CodeAcademySandboxEngine.evaluateChallenge(challenge, challenge.solutionCode)
            assertTrue(
                "Challenge ${challenge.id} solution should pass all cases: ${passEval.caseDetails}",
                passEval.allPassed
            )
        }

        val daily = CodeAcademyEcosystemCatalog.codingChallenges.first()
        val brokenEval = CodeAcademySandboxEngine.evaluateChallenge(daily, "def sum_evens(nums):\n    return -1\nprint(sum_evens([2,4]))")
        assertFalse(brokenEval.allPassed)
    }

    @Test
    fun cyberSandboxLabVerifiesDefensivePatchesSafely() {
        val sqliLab = CodeAcademyEcosystemCatalog.cyberSandboxLabs.first { it.id == "lab_sqli_defense" }
        val (vulnPass, _) = CodeAcademySandboxEngine.evaluateCyberLabFix(sqliLab, sqliLab.defaultPayload)
        assertFalse("Vulnerable payload should fail verification", vulnPass)

        val (fixPass, feedback) = CodeAcademySandboxEngine.evaluateCyberLabFix(sqliLab, sqliLab.safeSolutionFix)
        assertTrue("Parameterized fix should pass verification: $feedback", fixPass)
    }

    @Test
    fun studentProgressRepositoryPersistsProgressAccuracyBadgesAndCertificates() {
        val tempFile = File.createTempFile("nexora_code_academy_test_", ".json")
        tempFile.deleteOnExit()
        tempFile.delete()

        val repo = CodeAcademyRepository(tempFile)
        repo.recordLessonAttempt("python_l1_basics", passed = true)
        repo.recordLessonAttempt("javascript_l1_basics", passed = true)
        repo.recordLessonAttempt("kotlin_l1_basics", passed = true)
        repo.recordChallengeResult("chal_daily_even_sum", passed = true, xpReward = 50)
        repo.markCyberLabCompleted("lab_sqli_defense")
        repo.markProjectCompleted("proj_calculator")

        val reloaded = CodeAcademyRepository(tempFile).loadState()
        assertEquals(3, reloaded.completedLessonIds.size)
        assertEquals(1, reloaded.completedChallengeIds.size)
        assertEquals(1, reloaded.completedCyberLabIds.size)
        assertEquals(1, reloaded.completedProjectIds.size)
        assertEquals(100, reloaded.codingAccuracyPercent)
        assertTrue(reloaded.totalXp >= 375)

        val badges = repo.computeBadges(reloaded)
        assertTrue(badges.first { it.id == "badge_polyglot" }.unlocked)
        assertTrue(badges.first { it.id == "badge_ethical_guardian" }.unlocked)
        assertTrue(badges.first { it.id == "badge_project_builder" }.unlocked)

        val certs = repo.computeCertificates(reloaded)
        assertTrue(certs.any { it.id == "cert_beginner" })
    }
}
