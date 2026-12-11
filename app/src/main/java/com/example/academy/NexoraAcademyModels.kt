package com.example.academy

import com.squareup.moshi.JsonClass

enum class AcademyTier(
    val id: String,
    val title: String,
    val subtitle: String,
    val shortLabel: String
) {
    MIDDLE_SCHOOL("tier_1", "Tier 1: Middle School Foundation", "Classes 6, 7 & 8 • Concept clarity & visual intuition", "Class 6–8"),
    HIGH_SCHOOL("tier_2", "Tier 2: High School / SSLC Core", "Classes 9 & 10 • Board mastery & structured proofs", "Class 9–10"),
    SENIOR_SECONDARY("tier_3", "Tier 3: Senior Secondary / PU 1 & PU 2", "Classes 11 & 12 • Pre-University depth & derivations", "PU 1–2"),
    FOUNDATION("foundation", "Top Foundation Books Shelf", "IIT-JEE • NEET • KCET Foundation tracks", "Top Foundation")
}

enum class AcademyGrade(val label: String, val shortLabel: String, val tier: AcademyTier) {
    CLASS_6("Class 6", "Cls 6", AcademyTier.MIDDLE_SCHOOL),
    CLASS_7("Class 7", "Cls 7", AcademyTier.MIDDLE_SCHOOL),
    CLASS_8("Class 8", "Cls 8", AcademyTier.MIDDLE_SCHOOL),
    CLASS_9("Class 9", "Cls 9", AcademyTier.HIGH_SCHOOL),
    CLASS_10("Class 10 (SSLC)", "Cls 10", AcademyTier.HIGH_SCHOOL),
    PU_1("PU 1 (Class 11)", "PU 1", AcademyTier.SENIOR_SECONDARY),
    PU_2("PU 2 (Class 12)", "PU 2", AcademyTier.SENIOR_SECONDARY),
    FOUNDATION("Foundation (JEE/NEET)", "Found.", AcademyTier.FOUNDATION)
}

enum class ScienceMathSubject(val label: String) {
    ALL("All"),
    MATHEMATICS("Mathematics"),
    PHYSICS("Physics"),
    CHEMISTRY("Chemistry"),
    BIOLOGY("Biology")
}

enum class ChapterMasteryStatus(val label: String) {
    NOT_STARTED("Not Started"),
    IN_PROGRESS("In Progress"),
    MASTERED("Mastered")
}

data class WorkedExample(
    val title: String,
    val problem: String,
    val steps: List<String>,
    val finalAnswer: String
)

data class YouTubeLessonRef(
    val title: String,
    val channelHint: String,
    val durationLabel: String,
    val searchQuery: String,
    val embedVideoId: String
) {
    val watchSearchUrl: String
        get() = "https://www.youtube.com/results?search_query=" +
            java.net.URLEncoder.encode(searchQuery, "UTF-8")

    val watchDirectUrl: String
        get() = "https://www.youtube.com/watch?v=$embedVideoId"
}

data class DiagnosticMcqQuestion(
    val id: String,
    val prompt: String,
    val options: List<String>,
    val correctIndex: Int,
    /** Misconception/diagnostic feedback aligned 1-to-1 with [options]. */
    val optionDiagnostics: List<String>,
    val fixSectionTitle: String,
    val topicTag: String
)

data class AcademyChapter(
    val code: String, // e.g., M8.1, P10.2, C-PU1.3
    val title: String,
    val grade: AcademyGrade,
    val tier: AcademyTier,
    val subject: ScienceMathSubject,
    val topicTag: String,
    val summary: String,
    val coreConcepts: List<Pair<String, String>>, // sectionTitle -> structured notes
    val formulaSheet: List<String>,
    val diagramSchematic: String,
    val workedExamples: List<WorkedExample>,
    val youtubeLessons: List<YouTubeLessonRef>,
    val diagnosticQuiz: List<DiagnosticMcqQuestion>
)

data class LevelFinderQuestion(
    val id: String,
    val prompt: String,
    val options: List<String>,
    val correctIndex: Int,
    val weightLevel: Int // 1..4
)

data class LevelFinderResult(
    val recommendedGrade: AcademyGrade,
    val recommendedTier: AcademyTier,
    val score: Int,
    val total: Int,
    val rationale: String
)

data class WeeklyMockTest(
    val id: String,
    val title: String,
    val grade: AcademyGrade,
    val durationSeconds: Int,
    val questions: List<DiagnosticMcqQuestion>
)

data class WeeklyTestTopicStat(
    val topic: String,
    val correct: Int,
    val total: Int
) {
    val accuracyPct: Int
        get() = if (total <= 0) 0 else ((correct * 100.0) / total).toInt()
}

data class LeaderboardEntry(
    val rank: Int,
    val studentName: String,
    val gradeLabel: String,
    val score: Int,
    val maxScore: Int,
    val accuracyPct: Int,
    val isCurrentUser: Boolean
)

@JsonClass(generateAdapter = true)
data class ChapterProgressRecord(
    val chapterCode: String,
    val statusName: String = ChapterMasteryStatus.NOT_STARTED.name,
    val bestQuizScorePct: Int? = null,
    val attempts: Int = 0,
    val lastStudiedDate: String = ""
) {
    val status: ChapterMasteryStatus
        get() = runCatching { ChapterMasteryStatus.valueOf(statusName) }.getOrDefault(ChapterMasteryStatus.NOT_STARTED)
}

@JsonClass(generateAdapter = true)
data class WeeklyTestHistoryItem(
    val id: String,
    val dateLabel: String,
    val gradeName: String,
    val title: String,
    val score: Int,
    val total: Int,
    val timeTakenSeconds: Int,
    val accuracyPct: Int,
    val weakTopics: List<String> = emptyList()
)

@JsonClass(generateAdapter = true)
data class AcademyLocalProgressState(
    val activeGradeName: String = AcademyGrade.CLASS_10.name,
    val dailyStreakDays: Int = 1,
    val bestDailyStreakDays: Int = 1,
    val currentQuizAnswerStreak: Int = 0,
    val bestQuizAnswerStreak: Int = 0,
    val totalQuizzesCompleted: Int = 0,
    val lastStudyDateIso: String = "",
    val chapterRecords: Map<String, ChapterProgressRecord> = emptyMap(),
    val weeklyTestHistory: List<WeeklyTestHistoryItem> = emptyList()
) {
    val activeGrade: AcademyGrade
        get() = runCatching { AcademyGrade.valueOf(activeGradeName) }.getOrDefault(AcademyGrade.CLASS_10)
}
