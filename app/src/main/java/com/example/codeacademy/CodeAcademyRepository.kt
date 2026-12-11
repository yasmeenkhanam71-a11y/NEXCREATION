package com.example.codeacademy

import android.content.Context
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import java.io.File
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

/**
 * Atomic JSON local persistence store for NEXORA CODE ACADEMY student progress,
 * learning streaks, coding accuracy, badges, earned certificates, and multi-file Python IDE projects.
 * Strictly minSdk-24 compatible (uses Calendar / SimpleDateFormat instead of java.time).
 */
class CodeAcademyRepository(
    private val storageFile: File
) {
    constructor(context: Context) : this(File(context.filesDir, FILE_NAME))

    private val moshi: Moshi = Moshi.Builder()
        .add(KotlinJsonAdapterFactory())
        .build()

    private val adapter = moshi.adapter(StudentProgressState::class.java).indent("  ")

    fun loadState(): StudentProgressState {
        val loaded = if (!storageFile.exists()) {
            defaultInitialState()
        } else {
            try {
                adapter.fromJson(storageFile.readText(Charsets.UTF_8)) ?: defaultInitialState()
            } catch (_: Exception) {
                defaultInitialState()
            }
        }
        val ensuredProjects = if (loaded.savedProjects.isEmpty()) {
            CodeAcademyEcosystemCatalog.defaultPythonProjects
        } else {
            loaded.savedProjects
        }
        return loaded.copy(savedProjects = ensuredProjects)
    }

    fun saveState(state: StudentProgressState): StudentProgressState {
        val updated = refreshStreak(state)
        storageFile.parentFile?.mkdirs()
        storageFile.writeText(adapter.toJson(updated), Charsets.UTF_8)
        return updated
    }

    fun recordLessonAttempt(lessonId: String, passed: Boolean): StudentProgressState {
        val cur = loadState()
        val alreadyDone = lessonId in cur.completedLessonIds
        val nextDone = if (passed && !alreadyDone) cur.completedLessonIds + lessonId else cur.completedLessonIds
        val xpGain = if (passed && !alreadyDone) 40 else 0
        return saveState(
            cur.copy(
                completedLessonIds = nextDone,
                totalExerciseAttempts = cur.totalExerciseAttempts + 1,
                passedExerciseAttempts = cur.passedExerciseAttempts + if (passed) 1 else 0,
                totalXp = cur.totalXp + xpGain
            )
        )
    }

    fun recordChallengeResult(challengeId: String, passed: Boolean, xpReward: Int): StudentProgressState {
        val cur = loadState()
        val alreadyDone = challengeId in cur.completedChallengeIds
        val nextDone = if (passed && !alreadyDone) cur.completedChallengeIds + challengeId else cur.completedChallengeIds
        val xpGain = if (passed && !alreadyDone) xpReward else 0
        return saveState(
            cur.copy(
                completedChallengeIds = nextDone,
                totalExerciseAttempts = cur.totalExerciseAttempts + 1,
                passedExerciseAttempts = cur.passedExerciseAttempts + if (passed) 1 else 0,
                totalXp = cur.totalXp + xpGain
            )
        )
    }

    fun markCyberLabCompleted(labId: String): StudentProgressState {
        val cur = loadState()
        val alreadyDone = labId in cur.completedCyberLabIds
        val nextDone = if (!alreadyDone) cur.completedCyberLabIds + labId else cur.completedCyberLabIds
        val xpGain = if (!alreadyDone) 85 else 0
        return saveState(
            cur.copy(
                completedCyberLabIds = nextDone,
                totalExerciseAttempts = cur.totalExerciseAttempts + 1,
                passedExerciseAttempts = cur.passedExerciseAttempts + 1,
                totalXp = cur.totalXp + xpGain
            )
        )
    }

    fun markProjectCompleted(projectId: String): StudentProgressState {
        val cur = loadState()
        val alreadyDone = projectId in cur.completedProjectIds
        val nextDone = if (!alreadyDone) cur.completedProjectIds + projectId else cur.completedProjectIds
        val xpGain = if (!alreadyDone) 120 else 0
        return saveState(
            cur.copy(
                completedProjectIds = nextDone,
                totalXp = cur.totalXp + xpGain
            )
        )
    }

    fun savePythonProjects(projects: List<PythonIdeProject>, activeProjectId: String): StudentProgressState {
        val cur = loadState()
        return saveState(
            cur.copy(
                savedProjects = projects,
                activeProjectId = activeProjectId
            )
        )
    }

    fun updateMentorSkillLevel(level: AcademyLevel): StudentProgressState {
        val cur = loadState()
        return saveState(cur.copy(mentorSkillLevel = level.name))
    }

    // --- Derived Analytics (Badges, Certificates, Skills, Next Recommendations) ---

    fun computeBadges(state: StudentProgressState): List<AcademyBadge> = listOf(
        AcademyBadge(
            id = "badge_first_code",
            title = "First Execution",
            description = "Complete your first interactive lesson or coding challenge",
            unlocked = state.completedLessonIds.isNotEmpty() || state.completedChallengeIds.isNotEmpty()
        ),
        AcademyBadge(
            id = "badge_polyglot",
            title = "Polyglot Explorer",
            description = "Complete lessons across 3+ different programming languages",
            unlocked = masteredLanguageIds(state).size >= 3
        ),
        AcademyBadge(
            id = "badge_algo_ace",
            title = "Algorithm Ace",
            description = "Pass 2 or more automated coding challenges",
            unlocked = state.completedChallengeIds.size >= 2
        ),
        AcademyBadge(
            id = "badge_ethical_guardian",
            title = "Ethical Guardian",
            description = "Verify a defensive fix in the isolated Cyber Sandbox",
            unlocked = state.completedCyberLabIds.isNotEmpty()
        ),
        AcademyBadge(
            id = "badge_project_builder",
            title = "Real-World Builder",
            description = "Complete a guided software project in Project Builder",
            unlocked = state.completedProjectIds.isNotEmpty()
        ),
        AcademyBadge(
            id = "badge_high_accuracy",
            title = "Precision Coder",
            description = "Maintain 80%+ accuracy across 3+ coding evaluations",
            unlocked = state.totalExerciseAttempts >= 3 && state.codingAccuracyPercent >= 80
        )
    )

    fun computeCertificates(state: StudentProgressState): List<AcademyCertificate> {
        val today = currentIsoDate()
        val earned = mutableListOf<AcademyCertificate>()
        val lessonsById = CodeAcademyCatalog.languages.flatMap { it.lessons }.associateBy { it.id }

        val completedLevels = state.completedLessonIds.mapNotNull { lessonsById[it]?.level }
        if (completedLevels.count { it == AcademyLevel.BEGINNER } >= 2 || state.totalXp >= 80) {
            earned.add(
                AcademyCertificate(
                    id = "cert_beginner",
                    title = "NEXORA Certified Beginner Programmer",
                    levelTitle = AcademyLevel.BEGINNER.title,
                    earnedDate = today
                )
            )
        }
        if (completedLevels.count { it == AcademyLevel.INTERMEDIATE } >= 2 || state.completedChallengeIds.size >= 2) {
            earned.add(
                AcademyCertificate(
                    id = "cert_intermediate",
                    title = "NEXORA Certified Intermediate Developer",
                    levelTitle = AcademyLevel.INTERMEDIATE.title,
                    earnedDate = today
                )
            )
        }
        if (completedLevels.count { it == AcademyLevel.ADVANCED } >= 2 || state.completedProjectIds.size >= 2) {
            earned.add(
                AcademyCertificate(
                    id = "cert_advanced",
                    title = "NEXORA Certified Software Architect",
                    levelTitle = AcademyLevel.ADVANCED.title,
                    earnedDate = today
                )
            )
        }
        if (state.completedCyberLabIds.size >= 2) {
            earned.add(
                AcademyCertificate(
                    id = "cert_cyber",
                    title = "NEXORA Ethical Cybersecurity Defender",
                    levelTitle = "Ethical Hacking & Defense Track",
                    earnedDate = today
                )
            )
        }
        return earned
    }

    fun computeMasteredSkills(state: StudentProgressState): List<String> {
        val skills = mutableListOf<String>()
        val langs = masteredLanguageIds(state)
        CodeAcademyCatalog.languages
            .filter { it.id in langs }
            .forEach { skills.add(it.name) }

        if (state.completedChallengeIds.isNotEmpty()) skills.add("Problem Solving")
        if (state.completedCyberLabIds.isNotEmpty()) skills.add("Secure Coding & Defense")
        if (state.completedProjectIds.isNotEmpty()) skills.add("Project Architecture")
        if (skills.isEmpty()) skills.add("Ready to Start · Python Level 1")
        return skills.distinct()
    }

    fun recommendNextLessons(state: StudentProgressState, limit: Int = 4): List<AcademyLesson> {
        val allLessons = CodeAcademyCatalog.languages.flatMap { it.lessons }
        val remaining = allLessons.filterNot { it.id in state.completedLessonIds }
        // Prioritize Python beginner -> intermediate -> JS -> Kotlin -> SQL -> others
        val priorityOrder = listOf("python", "javascript", "kotlin", "sql", "java", "typescript", "cpp", "rust")
        return remaining.sortedWith(
            compareBy<AcademyLesson> { it.level.number }
                .thenBy { priorityOrder.indexOf(it.languageId).let { idx -> if (idx < 0) 99 else idx } }
        ).take(limit)
    }

    fun overallProgressPercent(state: StudentProgressState): Int {
        val totalTrackable = CodeAcademyCatalog.languages.sumOf { it.lessons.size } +
            CodeAcademyEcosystemCatalog.codingChallenges.size +
            CodeAcademyEcosystemCatalog.cyberSandboxLabs.size +
            CodeAcademyEcosystemCatalog.projectTemplates.size
        if (totalTrackable <= 0) return 0
        val completed = state.completedLessonIds.size +
            state.completedChallengeIds.size +
            state.completedCyberLabIds.size +
            state.completedProjectIds.size
        return ((completed.toFloat() / totalTrackable.toFloat()) * 100f).toInt().coerceIn(0, 100)
    }

    private fun masteredLanguageIds(state: StudentProgressState): Set<String> {
        val lessonsById = CodeAcademyCatalog.languages.flatMap { it.lessons }.associateBy { it.id }
        return state.completedLessonIds.mapNotNull { lessonsById[it]?.languageId }.toSet()
    }

    private fun defaultInitialState(): StudentProgressState = StudentProgressState(
        dailyStreakDays = 1,
        lastActiveDateIso = currentIsoDate(),
        savedProjects = CodeAcademyEcosystemCatalog.defaultPythonProjects,
        activeProjectId = CodeAcademyEcosystemCatalog.defaultPythonProjects.first().id
    )

    private fun refreshStreak(state: StudentProgressState): StudentProgressState {
        val today = currentIsoDate()
        val last = state.lastActiveDateIso
        if (last.isBlank()) {
            return state.copy(dailyStreakDays = 1, lastActiveDateIso = today)
        }
        if (last == today) return state
        val yesterday = offsetIsoDate(-1)
        val nextStreak = if (last == yesterday) state.dailyStreakDays + 1 else 1
        return state.copy(dailyStreakDays = nextStreak, lastActiveDateIso = today)
    }

    private fun currentIsoDate(): String = formatCalendar(Calendar.getInstance())

    private fun offsetIsoDate(daysOffset: Int): String {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, daysOffset)
        return formatCalendar(cal)
    }

    private fun formatCalendar(cal: Calendar): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(cal.time)

    companion object {
        const val FILE_NAME = "nexora_code_academy_state.json"
    }
}
