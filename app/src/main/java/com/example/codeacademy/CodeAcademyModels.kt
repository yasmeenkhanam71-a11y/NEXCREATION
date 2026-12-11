package com.example.codeacademy

enum class AcademyLevel(val number: Int, val title: String, val subtitle: String) {
    BEGINNER(1, "Level 1 · Beginner", "Foundations from absolute zero"),
    INTERMEDIATE(2, "Level 2 · Intermediate", "OOP, Data Structures, APIs & DBs"),
    ADVANCED(3, "Level 3 · Advanced", "Architecture, Full-Stack & Cloud"),
    PROFESSIONAL(4, "Level 4 · Professional", "AI/ML, Security & Production Systems")
}

enum class CodeAcademyTab(val label: String) {
    DASHBOARD("Dashboard"),
    COURSES("Courses"),
    PYTHON_IDE("Python IDE"),
    AI_MENTOR("AI Mentor"),
    CYBER_ACADEMY("Cyber Labs"),
    PROJECTS("Projects"),
    CHALLENGES("Challenges"),
    AI_GENERATOR("AI Builder")
}

data class AcademyLesson(
    val id: String,
    val languageId: String,
    val level: AcademyLevel,
    val title: String,
    val durationMinutes: Int,
    val summary: String,
    val conceptExplanation: String,
    val codeExample: String,
    val lineByLineNotes: List<String>,
    val exercisePrompt: String,
    val starterCode: String,
    val expectedOutputContains: String,
    val hint: String,
    val solutionCode: String
)

data class ProgrammingLanguageCourse(
    val id: String,
    val name: String,
    val badge: String,
    val category: String,
    val accentHex: Long,
    val tagline: String,
    val fileExtension: String,
    val lessons: List<AcademyLesson>
)

data class CurriculumTrackTopic(
    val id: String,
    val level: AcademyLevel,
    val title: String,
    val description: String,
    val recommendedLanguageId: String
)

data class CyberSecurityLesson(
    val id: String,
    val title: String,
    val category: String,
    val summary: String,
    val defenseChecklist: List<String>,
    val vulnerableSnippet: String,
    val secureSnippet: String
)

data class CyberSandboxLab(
    val id: String,
    val title: String,
    val category: String,
    val difficulty: String,
    val briefing: String,
    val safeEnvironmentNote: String,
    val vulnerableInputHint: String,
    val challengeObjective: String,
    val defaultPayload: String,
    val expectedFixKeywords: List<String>,
    val safeSolutionFix: String,
    val remediationExplanation: String
)

data class AcademyProjectTemplate(
    val id: String,
    val title: String,
    val category: String,
    val level: AcademyLevel,
    val language: String,
    val description: String,
    val milestones: List<String>,
    val starterCode: String,
    val aiCoachPrompt: String
)

data class ChallengeTestCase(
    val name: String,
    val inputSetupCode: String,
    val expectedOutputContains: String
)

data class CodingChallenge(
    val id: String,
    val title: String,
    val difficulty: AcademyLevel,
    val isDaily: Boolean,
    val timeLimitSeconds: Int,
    val description: String,
    val starterCode: String,
    val testCases: List<ChallengeTestCase>,
    val hint: String,
    val explanation: String,
    val solutionCode: String,
    val xpReward: Int
)

data class PythonIdeFile(
    val name: String,
    val content: String
)

data class PythonIdeProject(
    val id: String,
    val name: String,
    val description: String,
    val files: List<PythonIdeFile>,
    val installedPackages: List<String> = listOf("math", "json", "statistics", "hashlib", "random", "collections")
)

data class CodeDiagnostic(
    val line: Int,
    val severity: String, // "ERROR" | "WARNING"
    val message: String
)

data class DebugTraceStep(
    val lineNumber: Int,
    val statement: String,
    val variablesSnapshot: Map<String, String>
)

data class SandboxRunResult(
    val success: Boolean,
    val stdout: String,
    val stderr: String,
    val executionTimeMs: Long,
    val memoryKb: Double,
    val stepsExecuted: Int,
    val diagnostics: List<CodeDiagnostic> = emptyList(),
    val debugTrace: List<DebugTraceStep> = emptyList(),
    val blockedBySandbox: Boolean = false
)

data class ChallengeEvalResult(
    val challengeId: String,
    val passedCount: Int,
    val totalCount: Int,
    val allPassed: Boolean,
    val caseDetails: List<String>,
    val executionTimeMs: Long
)

data class MentorMessage(
    val id: String,
    val isStudent: Boolean,
    val content: String,
    val timestampLabel: String,
    val isHint: Boolean = false
)

data class AcademyBadge(
    val id: String,
    val title: String,
    val description: String,
    val unlocked: Boolean
)

data class AcademyCertificate(
    val id: String,
    val title: String,
    val levelTitle: String,
    val earnedDate: String
)

data class StudentProgressState(
    val completedLessonIds: List<String> = emptyList(),
    val completedChallengeIds: List<String> = emptyList(),
    val completedCyberLabIds: List<String> = emptyList(),
    val completedProjectIds: List<String> = emptyList(),
    val totalExerciseAttempts: Int = 0,
    val passedExerciseAttempts: Int = 0,
    val dailyStreakDays: Int = 1,
    val lastActiveDateIso: String = "",
    val totalXp: Int = 0,
    val savedProjects: List<PythonIdeProject> = emptyList(),
    val activeProjectId: String = "proj_nexora_starter",
    val mentorSkillLevel: String = "BEGINNER"
) {
    val codingAccuracyPercent: Int
        get() = if (totalExerciseAttempts <= 0) 100
        else ((passedExerciseAttempts.toFloat() / totalExerciseAttempts.toFloat()) * 100f).toInt().coerceIn(0, 100)
}
