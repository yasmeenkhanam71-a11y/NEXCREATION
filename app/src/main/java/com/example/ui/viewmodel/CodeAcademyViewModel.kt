package com.example.ui.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.codeacademy.AcademyBadge
import com.example.codeacademy.AcademyCertificate
import com.example.codeacademy.AcademyLesson
import com.example.codeacademy.AcademyLevel
import com.example.codeacademy.AcademyProjectTemplate
import com.example.codeacademy.ChallengeEvalResult
import com.example.codeacademy.CodeAcademyCatalog
import com.example.codeacademy.CodeAcademyEcosystemCatalog
import com.example.codeacademy.CodeAcademyRepository
import com.example.codeacademy.CodeAcademySandboxEngine
import com.example.codeacademy.CodeAcademyTab
import com.example.codeacademy.CodeDiagnostic
import com.example.codeacademy.CodingChallenge
import com.example.codeacademy.CyberSandboxLab
import com.example.codeacademy.MentorMessage
import com.example.codeacademy.ProgrammingLanguageCourse
import com.example.codeacademy.PythonIdeFile
import com.example.codeacademy.PythonIdeProject
import com.example.codeacademy.SandboxRunResult
import com.example.codeacademy.StudentProgressState
import com.example.data.repository.AiRepository
import com.example.service.VoiceManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

enum class GeneratorTarget(val label: String, val extension: String, val defaultPrompt: String) {
    PYTHON_SCRIPT("Python Script", ".py", "Create a clean Python script that analyzes expense categories and prints a summary report"),
    WEBSITE("Modern Website", ".html", "Build a responsive futuristic portfolio landing page with HTML and CSS"),
    ANDROID_APP("Android Kotlin App", ".kt", "Create a Jetpack Compose Habit Tracker screen with ViewModel and Material 3 cards"),
    HTML_CSS_JS("HTML / CSS / JS App", ".html", "Create an interactive Pomodoro focus timer web app using HTML, CSS, and vanilla JS"),
    REST_API("REST API Backend", ".py", "Design a clean FastAPI/Python REST API for a student course platform with validation"),
    DATABASE_SQL("SQL Database Schema", ".sql", "Design a normalized PostgreSQL schema for an e-commerce store with indexes and queries"),
    AI_CHATBOT("AI Chatbot Starter", ".py", "Build a structured Python AI chatbot starter with memory window and tool routing")
}

data class CodeAcademyUiState(
    val activeTab: CodeAcademyTab = CodeAcademyTab.DASHBOARD,
    val progress: StudentProgressState = StudentProgressState(),
    val overallProgressPercent: Int = 0,
    val badges: List<AcademyBadge> = emptyList(),
    val certificates: List<AcademyCertificate> = emptyList(),
    val masteredSkills: List<String> = emptyList(),
    val recommendedLessons: List<AcademyLesson> = emptyList(),

    // Courses & 4-Level Learning System
    val languageSearchQuery: String = "",
    val selectedLevelFilter: AcademyLevel? = null,
    val selectedLanguage: ProgrammingLanguageCourse = CodeAcademyCatalog.languages.first(),
    val activeLesson: AcademyLesson? = null,
    val lessonCodeDraft: String = "",
    val lessonHintVisible: Boolean = false,
    val lessonSolutionVisible: Boolean = false,
    val lessonRunResult: SandboxRunResult? = null,

    // Professional Python Studio IDE
    val projects: List<PythonIdeProject> = CodeAcademyEcosystemCatalog.defaultPythonProjects,
    val activeProjectId: String = CodeAcademyEcosystemCatalog.defaultPythonProjects.first().id,
    val activeFileName: String = "main.py",
    val ideCode: String = CodeAcademyEcosystemCatalog.defaultPythonProjects.first().files.first().content,
    val ideDiagnostics: List<CodeDiagnostic> = emptyList(),
    val ideCompletions: List<String> = emptyList(),
    val ideRunResult: SandboxRunResult? = null,
    val ideDebugMode: Boolean = false,
    val ideTerminalInput: String = "",
    val ideTerminalHistory: List<String> = listOf("NEXORA Python 3.12 Isolated Sandbox Ready. Type any Python expression or 'help'."),
    val ideAiAssistantLoading: Boolean = false,
    val ideAiAssistantReply: String = "",
    val ideExportStatus: String? = null,

    // AI Personal Coding Teacher
    val mentorSkillLevel: AcademyLevel = AcademyLevel.BEGINNER,
    val mentorHintFirstMode: Boolean = true,
    val mentorInput: String = "",
    val mentorLoading: Boolean = false,
    val mentorMessages: List<MentorMessage> = listOf(
        MentorMessage(
            id = "welcome_mentor",
            isStudent = false,
            content = "Welcome to NEXORA CODE ACADEMY! I am your 24/7 AI Personal Coding Teacher. Whether you are writing your very first line of code or building production AI systems, tell me what you want to learn, paste code for a line-by-line walkthrough, or ask for a guided challenge.",
            timestampLabel = "Ready"
        )
    ),

    // Ethical Hacking & Cybersecurity Academy
    val selectedCyberLessonId: String = CodeAcademyEcosystemCatalog.cyberSecurityLessons.first().id,
    val selectedCyberLab: CyberSandboxLab = CodeAcademyEcosystemCatalog.cyberSandboxLabs.first(),
    val cyberLabSubmission: String = CodeAcademyEcosystemCatalog.cyberSandboxLabs.first().defaultPayload,
    val cyberLabFeedback: String? = null,
    val cyberLabPassed: Boolean = false,
    val cyberLabShowSolution: Boolean = false,

    // Project Builder
    val selectedProjectTemplate: AcademyProjectTemplate = CodeAcademyEcosystemCatalog.projectTemplates.first(),
    val projectCodeDraft: String = CodeAcademyEcosystemCatalog.projectTemplates.first().starterCode,
    val projectCompletedMilestones: Set<String> = emptySet(),
    val projectRunResult: SandboxRunResult? = null,
    val projectAiGuidance: String = "",
    val projectAiLoading: Boolean = false,

    // Coding Challenges
    val challengeDifficultyFilter: AcademyLevel? = null,
    val activeChallenge: CodingChallenge = CodeAcademyEcosystemCatalog.codingChallenges.first(),
    val challengeCodeDraft: String = CodeAcademyEcosystemCatalog.codingChallenges.first().starterCode,
    val challengeEvalResult: ChallengeEvalResult? = null,
    val challengeShowHint: Boolean = false,
    val challengeShowSolution: Boolean = false,
    val challengeTimerRunning: Boolean = false,
    val challengeSecondsRemaining: Int = CodeAcademyEcosystemCatalog.codingChallenges.first().timeLimitSeconds,

    // AI Code Generator
    val generatorTarget: GeneratorTarget = GeneratorTarget.PYTHON_SCRIPT,
    val generatorPrompt: String = GeneratorTarget.PYTHON_SCRIPT.defaultPrompt,
    val generatorLoading: Boolean = false,
    val generatedCode: String = "",
    val generatedExplanation: String = "",
    val generatorStatus: String? = null
)

class CodeAcademyViewModel(
    private val appContext: Context,
    private val aiRepository: AiRepository,
    val voiceManager: VoiceManager
) : ViewModel() {

    private val repository = CodeAcademyRepository(appContext)
    private var timerJob: Job? = null

    private val _uiState = MutableStateFlow(CodeAcademyUiState())
    val uiState: StateFlow<CodeAcademyUiState> = _uiState.asStateFlow()

    init {
        refreshFromStore()
    }

    private fun refreshFromStore() {
        val state = repository.loadState()
        val activeProj = state.savedProjects.firstOrNull { it.id == state.activeProjectId }
            ?: state.savedProjects.firstOrNull()
            ?: CodeAcademyEcosystemCatalog.defaultPythonProjects.first()
        val activeFile = activeProj.files.firstOrNull() ?: PythonIdeFile("main.py", "print('Hello NEXORA!')")
        val skill = AcademyLevel.entries.firstOrNull { it.name == state.mentorSkillLevel } ?: AcademyLevel.BEGINNER

        _uiState.update { cur ->
            cur.copy(
                progress = state,
                overallProgressPercent = repository.overallProgressPercent(state),
                badges = repository.computeBadges(state),
                certificates = repository.computeCertificates(state),
                masteredSkills = repository.computeMasteredSkills(state),
                recommendedLessons = repository.recommendNextLessons(state),
                projects = state.savedProjects,
                activeProjectId = activeProj.id,
                activeFileName = activeFile.name,
                ideCode = activeFile.content,
                ideDiagnostics = CodeAcademySandboxEngine.analyzeCode(activeFile.content),
                ideCompletions = CodeAcademySandboxEngine.suggestCompletions(activeFile.content),
                mentorSkillLevel = skill
            )
        }
    }

    private fun applyProgressUpdate(updated: StudentProgressState) {
        _uiState.update { cur ->
            cur.copy(
                progress = updated,
                overallProgressPercent = repository.overallProgressPercent(updated),
                badges = repository.computeBadges(updated),
                certificates = repository.computeCertificates(updated),
                masteredSkills = repository.computeMasteredSkills(updated),
                recommendedLessons = repository.recommendNextLessons(updated),
                projects = updated.savedProjects
            )
        }
    }

    fun selectTab(tab: CodeAcademyTab) {
        _uiState.update { it.copy(activeTab = tab) }
    }

    // =========================================================================
    // 1. COURSES & 4-LEVEL LEARNING SYSTEM
    // =========================================================================

    fun updateLanguageSearch(query: String) {
        _uiState.update { it.copy(languageSearchQuery = query) }
    }

    fun selectLevelFilter(level: AcademyLevel?) {
        _uiState.update { it.copy(selectedLevelFilter = level) }
    }

    fun selectLanguage(course: ProgrammingLanguageCourse) {
        _uiState.update {
            it.copy(
                selectedLanguage = course,
                activeLesson = null,
                lessonRunResult = null
            )
        }
    }

    fun openLesson(lesson: AcademyLesson) {
        val course = CodeAcademyCatalog.languages.firstOrNull { it.id == lesson.languageId }
            ?: _uiState.value.selectedLanguage
        _uiState.update {
            it.copy(
                activeTab = CodeAcademyTab.COURSES,
                selectedLanguage = course,
                activeLesson = lesson,
                lessonCodeDraft = lesson.starterCode,
                lessonHintVisible = false,
                lessonSolutionVisible = false,
                lessonRunResult = null
            )
        }
    }

    fun closeLesson() {
        _uiState.update { it.copy(activeLesson = null, lessonRunResult = null) }
    }

    fun updateLessonCodeDraft(code: String) {
        _uiState.update { it.copy(lessonCodeDraft = code) }
    }

    fun toggleLessonHint() {
        _uiState.update { it.copy(lessonHintVisible = !it.lessonHintVisible) }
    }

    fun revealLessonSolution() {
        val lesson = _uiState.value.activeLesson ?: return
        _uiState.update {
            it.copy(
                lessonSolutionVisible = true,
                lessonCodeDraft = lesson.solutionCode
            )
        }
    }

    fun runLessonExercise() {
        val lesson = _uiState.value.activeLesson ?: return
        val draft = _uiState.value.lessonCodeDraft
        val result = CodeAcademySandboxEngine.evaluateLessonExercise(lesson, draft)
        val updated = repository.recordLessonAttempt(lesson.id, result.success)
        applyProgressUpdate(updated)
        _uiState.update { it.copy(lessonRunResult = result) }
    }

    fun askMentorAboutActiveLesson() {
        val lesson = _uiState.value.activeLesson ?: return
        val draft = _uiState.value.lessonCodeDraft
        _uiState.update { it.copy(activeTab = CodeAcademyTab.AI_MENTOR) }
        sendMentorMessage(
            "Teach me '${lesson.title}' (${lesson.languageId.uppercase()}, ${lesson.level.title}) step by step and explain every line of my current draft:\n```\n$draft\n```"
        )
    }

    // =========================================================================
    // 2. PROFESSIONAL PYTHON STUDIO IDE
    // =========================================================================

    fun selectPythonProject(projectId: String) {
        val proj = _uiState.value.projects.firstOrNull { it.id == projectId } ?: return
        val file = proj.files.firstOrNull() ?: PythonIdeFile("main.py", "")
        repository.savePythonProjects(_uiState.value.projects, proj.id)
        _uiState.update {
            it.copy(
                activeProjectId = proj.id,
                activeFileName = file.name,
                ideCode = file.content,
                ideDiagnostics = CodeAcademySandboxEngine.analyzeCode(file.content),
                ideCompletions = CodeAcademySandboxEngine.suggestCompletions(file.content),
                ideRunResult = null
            )
        }
    }

    fun createNewPythonProject(name: String) {
        val clean = name.trim().ifBlank { "My Python Project ${_uiState.value.projects.size + 1}" }
        val newProj = PythonIdeProject(
            id = "proj_${UUID.randomUUID().toString().take(8)}",
            name = clean,
            description = "Custom NEXORA Python Studio project",
            files = listOf(
                PythonIdeFile(
                    name = "main.py",
                    content = "# $clean — Created in NEXORA Python Studio\nprint(\"Hello from $clean!\")\n"
                )
            )
        )
        val updatedList = _uiState.value.projects + newProj
        val saved = repository.savePythonProjects(updatedList, newProj.id)
        applyProgressUpdate(saved)
        selectPythonProject(newProj.id)
    }

    fun selectPythonFile(fileName: String) {
        val proj = _uiState.value.projects.firstOrNull { it.id == _uiState.value.activeProjectId } ?: return
        val file = proj.files.firstOrNull { it.name == fileName } ?: return
        _uiState.update {
            it.copy(
                activeFileName = file.name,
                ideCode = file.content,
                ideDiagnostics = CodeAcademySandboxEngine.analyzeCode(file.content),
                ideCompletions = CodeAcademySandboxEngine.suggestCompletions(file.content),
                ideRunResult = null
            )
        }
    }

    fun createNewPythonFile(fileName: String) {
        val clean = fileName.trim().let {
            if (it.isBlank()) "module_${System.currentTimeMillis() % 100}.py"
            else if (it.endsWith(".py")) it else "$it.py"
        }
        val activeId = _uiState.value.activeProjectId
        val updatedProjects = _uiState.value.projects.map { proj ->
            if (proj.id == activeId && proj.files.none { it.name == clean }) {
                proj.copy(files = proj.files + PythonIdeFile(clean, "# $clean\n"))
            } else proj
        }
        val saved = repository.savePythonProjects(updatedProjects, activeId)
        applyProgressUpdate(saved)
        selectPythonFile(clean)
    }

    fun deletePythonFile(fileName: String) {
        val activeId = _uiState.value.activeProjectId
        val updatedProjects = _uiState.value.projects.map { proj ->
            if (proj.id == activeId && proj.files.size > 1) {
                proj.copy(files = proj.files.filterNot { it.name == fileName })
            } else proj
        }
        val saved = repository.savePythonProjects(updatedProjects, activeId)
        applyProgressUpdate(saved)
        val proj = updatedProjects.firstOrNull { it.id == activeId } ?: return
        selectPythonFile(proj.files.first().name)
    }

    fun updateIdeCode(newCode: String) {
        val activeId = _uiState.value.activeProjectId
        val activeFile = _uiState.value.activeFileName
        val updatedProjects = _uiState.value.projects.map { proj ->
            if (proj.id == activeId) {
                proj.copy(files = proj.files.map { f -> if (f.name == activeFile) f.copy(content = newCode) else f })
            } else proj
        }
        _uiState.update {
            it.copy(
                projects = updatedProjects,
                ideCode = newCode,
                ideDiagnostics = CodeAcademySandboxEngine.analyzeCode(newCode),
                ideCompletions = CodeAcademySandboxEngine.suggestCompletions(newCode)
            )
        }
    }

    fun applyIdeCompletion(snippet: String) {
        val cur = _uiState.value.ideCode
        val trimmedPrefix = cur.dropLastWhile { it.isLetterOrDigit() || it == '_' || it == '.' }
        updateIdeCode(trimmedPrefix + snippet)
    }

    fun autoIndentIdeLine() {
        updateIdeCode(CodeAcademySandboxEngine.autoIndentNextLine(_uiState.value.ideCode))
    }

    fun formatIdeCode() {
        val formatted = CodeAcademySandboxEngine.formatPythonCode(_uiState.value.ideCode)
        updateIdeCode(formatted)
        saveIdeProject()
    }

    fun toggleIdeDebugMode() {
        _uiState.update { it.copy(ideDebugMode = !it.ideDebugMode) }
    }

    fun runIdeCode(runAsTestSuite: Boolean = false) {
        saveIdeProject()
        val codeToRun = if (runAsTestSuite) {
            val proj = _uiState.value.projects.firstOrNull { it.id == _uiState.value.activeProjectId }
            val testFile = proj?.files?.firstOrNull { it.name.contains("test", ignoreCase = true) }
            testFile?.content ?: _uiState.value.ideCode
        } else {
            _uiState.value.ideCode
        }
        val result = CodeAcademySandboxEngine.runPython(
            code = codeToRun,
            captureDebugTrace = _uiState.value.ideDebugMode
        )
        val logEntry = buildString {
            append(if (runAsTestSuite) "$ pytest " else "$ python3 ")
            append(_uiState.value.activeFileName)
            append("  [${result.executionTimeMs}ms, ${result.stepsExecuted} steps]\n")
            if (result.stdout.isNotBlank()) append(result.stdout)
            if (result.stderr.isNotBlank()) append("\nERROR: ${result.stderr}")
        }
        _uiState.update {
            it.copy(
                ideRunResult = result,
                ideTerminalHistory = (it.ideTerminalHistory + logEntry).takeLast(20)
            )
        }
    }

    fun saveIdeProject() {
        val saved = repository.savePythonProjects(_uiState.value.projects, _uiState.value.activeProjectId)
        applyProgressUpdate(saved)
    }

    fun installPythonPackage(pkgName: String) {
        val activeId = _uiState.value.activeProjectId
        val updatedProjects = _uiState.value.projects.map { proj ->
            if (proj.id == activeId && pkgName !in proj.installedPackages) {
                proj.copy(installedPackages = proj.installedPackages + pkgName)
            } else proj
        }
        val saved = repository.savePythonProjects(updatedProjects, activeId)
        applyProgressUpdate(saved)
        _uiState.update {
            it.copy(
                ideTerminalHistory = (it.ideTerminalHistory + "$ pip install $pkgName -> Successfully installed safe sandbox package '$pkgName'.").takeLast(20)
            )
        }
    }

    fun updateIdeTerminalInput(text: String) {
        _uiState.update { it.copy(ideTerminalInput = text) }
    }

    fun executeTerminalCommand() {
        val cmd = _uiState.value.ideTerminalInput.trim()
        if (cmd.isBlank()) return
        val output = when {
            cmd == "help" -> "Commands: help, clear, ls, pip list, or enter any Python expression (e.g. sum([2,4,6]))."
            cmd == "clear" -> {
                _uiState.update {
                    it.copy(ideTerminalInput = "", ideTerminalHistory = listOf("Terminal cleared."))
                }
                return
            }
            cmd == "ls" -> {
                val proj = _uiState.value.projects.firstOrNull { it.id == _uiState.value.activeProjectId }
                proj?.files?.joinToString("  ") { it.name } ?: "main.py"
            }
            cmd == "pip list" -> {
                val proj = _uiState.value.projects.firstOrNull { it.id == _uiState.value.activeProjectId }
                proj?.installedPackages?.joinToString(", ") ?: "math, json"
            }
            cmd.startsWith("pip install ") -> {
                val pkg = cmd.removePrefix("pip install ").trim()
                if (CodeAcademySandboxEngine.SAFE_INSTALLABLE_PACKAGES.any { it.first == pkg }) {
                    installPythonPackage(pkg)
                    "Installed '$pkg' into project sandbox."
                } else {
                    "Package '$pkg' is not in the isolated educational allow-list."
                }
            }
            else -> {
                val script = if (cmd.startsWith("print(") || cmd.contains("=")) cmd else "print($cmd)"
                val res = CodeAcademySandboxEngine.runPython(script)
                if (res.success) res.stdout.ifBlank { "(ok)" } else res.stderr
            }
        }
        _uiState.update {
            it.copy(
                ideTerminalInput = "",
                ideTerminalHistory = (it.ideTerminalHistory + ">>> $cmd\n$output").takeLast(20)
            )
        }
    }

    fun exportActivePythonProject() {
        viewModelScope.launch {
            val proj = _uiState.value.projects.firstOrNull { it.id == _uiState.value.activeProjectId } ?: return@launch
            val status = withContext(Dispatchers.IO) {
                try {
                    val exportDir = File(appContext.filesDir, "nexora_code_exports/${proj.id}").apply { mkdirs() }
                    proj.files.forEach { file ->
                        File(exportDir, file.name).writeText(file.content, Charsets.UTF_8)
                    }
                    "Saved & exported ${proj.files.size} file(s) to ${exportDir.name}/"
                } catch (e: Exception) {
                    "Export failed: ${e.message}"
                }
            }
            saveIdeProject()
            _uiState.update { it.copy(ideExportStatus = status) }
        }
    }

    fun askIdeAiAssistant(actionPrompt: String) {
        val code = _uiState.value.ideCode
        val diagSummary = _uiState.value.ideDiagnostics.joinToString("; ") { "Line ${it.line}: ${it.message}" }
        val lastErr = _uiState.value.ideRunResult?.stderr.orEmpty()
        viewModelScope.launch {
            _uiState.update { it.copy(ideAiAssistantLoading = true, ideAiAssistantReply = "") }
            val result = aiRepository.generateTextOnce(
                prompt = """
                    Action: $actionPrompt
                    File: ${_uiState.value.activeFileName}
                    Static Diagnostics: ${diagSummary.ifBlank { "None" }}
                    Last Runtime Error: ${lastErr.ifBlank { "None" }}
                    Code:
                    ```python
                    $code
                    ```
                """.trimIndent(),
                systemInstruction = "You are the NEXORA Python Studio AI Assistant. Give clear, concise, practical debugging, optimization, and line-by-line explanations for students."
            )
            val reply = result.getOrElse { "AI Assistant notice: ${it.message ?: "Unable to reach AI right now. Check API key or connectivity."}" }
            _uiState.update { it.copy(ideAiAssistantLoading = false, ideAiAssistantReply = reply) }
        }
    }

    // =========================================================================
    // 3. AI PERSONAL CODING TEACHER (TEXT + VOICE)
    // =========================================================================

    fun setMentorSkillLevel(level: AcademyLevel) {
        val saved = repository.updateMentorSkillLevel(level)
        applyProgressUpdate(saved)
        _uiState.update { it.copy(mentorSkillLevel = level) }
    }

    fun toggleMentorHintFirst() {
        _uiState.update { it.copy(mentorHintFirstMode = !it.mentorHintFirstMode) }
    }

    fun updateMentorInput(text: String) {
        _uiState.update { it.copy(mentorInput = text) }
    }

    fun speakMentorMessage(text: String) {
        voiceManager.speak(text)
    }

    fun stopVoiceSpeaking() {
        voiceManager.stopSpeaking()
    }

    fun sendMentorMessage(overridePrompt: String? = null) {
        val query = (overridePrompt ?: _uiState.value.mentorInput).trim()
        if (query.isBlank() || _uiState.value.mentorLoading) return

        val now = SimpleDateFormat("HH:mm", Locale.US).format(Date())
        val studentMsg = MentorMessage(
            id = UUID.randomUUID().toString(),
            isStudent = true,
            content = query,
            timestampLabel = now
        )
        _uiState.update {
            it.copy(
                mentorInput = if (overridePrompt == null) "" else it.mentorInput,
                mentorLoading = true,
                mentorMessages = it.mentorMessages + studentMsg
            )
        }

        val level = _uiState.value.mentorSkillLevel
        val hintFirst = _uiState.value.mentorHintFirstMode
        val recentContext = _uiState.value.mentorMessages.takeLast(6)
            .joinToString("\n") { (if (it.isStudent) "Student: " else "Teacher: ") + it.content.take(400) }

        viewModelScope.launch {
            val systemInstruction = """
                You are the NEXORA CODE ACADEMY AI Personal Coding Teacher ("From Beginner to Brilliant Programmer.").
                Student Skill Level: ${level.title} (${level.subtitle}).
                Hint-First Pedagogy: ${if (hintFirst) "ENABLED — When the student asks for a fix or challenge solution, give a clear step-by-step conceptual hint and guiding question BEFORE showing full solution code unless they explicitly ask for the full answer." else "DISABLED — Provide complete step-by-step explanations and full working code."}
                Rules:
                - Explain concepts in warm, simple, clear language tailored to the student's level.
                - Break down code examples line by line.
                - Never teach illegal hacking or unauthorized access; keep cybersecurity strictly defensive and educational.
            """.trimIndent()

            val result = aiRepository.generateTextOnce(
                prompt = "Recent conversation:\n$recentContext\n\nNew student request:\n$query",
                systemInstruction = systemInstruction
            )
            val replyText = result.getOrElse {
                "I couldn't reach the AI teacher service right now (${it.message ?: "network/API error"}). You can still run code in Python IDE or complete interactive lessons locally."
            }
            val aiMsg = MentorMessage(
                id = UUID.randomUUID().toString(),
                isStudent = false,
                content = replyText,
                timestampLabel = SimpleDateFormat("HH:mm", Locale.US).format(Date()),
                isHint = hintFirst
            )
            _uiState.update {
                it.copy(
                    mentorLoading = false,
                    mentorMessages = it.mentorMessages + aiMsg
                )
            }
        }
    }

    // =========================================================================
    // 4. ETHICAL HACKING & CYBERSECURITY ACADEMY
    // =========================================================================

    fun selectCyberLesson(lessonId: String) {
        _uiState.update { it.copy(selectedCyberLessonId = lessonId) }
    }

    fun selectCyberLab(lab: CyberSandboxLab) {
        _uiState.update {
            it.copy(
                selectedCyberLab = lab,
                cyberLabSubmission = lab.defaultPayload,
                cyberLabFeedback = null,
                cyberLabPassed = false,
                cyberLabShowSolution = false
            )
        }
    }

    fun updateCyberLabSubmission(code: String) {
        _uiState.update { it.copy(cyberLabSubmission = code) }
    }

    fun verifyCyberLabPatch() {
        val lab = _uiState.value.selectedCyberLab
        val (passed, feedback) = CodeAcademySandboxEngine.evaluateCyberLabFix(lab, _uiState.value.cyberLabSubmission)
        if (passed) {
            val saved = repository.markCyberLabCompleted(lab.id)
            applyProgressUpdate(saved)
        }
        _uiState.update {
            it.copy(
                cyberLabPassed = passed,
                cyberLabFeedback = feedback
            )
        }
    }

    fun revealCyberLabSolution() {
        val lab = _uiState.value.selectedCyberLab
        _uiState.update {
            it.copy(
                cyberLabShowSolution = true,
                cyberLabSubmission = lab.safeSolutionFix
            )
        }
    }

    // =========================================================================
    // 5. PROJECT BUILDER
    // =========================================================================

    fun selectProjectTemplate(template: AcademyProjectTemplate) {
        _uiState.update {
            it.copy(
                selectedProjectTemplate = template,
                projectCodeDraft = template.starterCode,
                projectRunResult = null,
                projectAiGuidance = ""
            )
        }
    }

    fun updateProjectCodeDraft(code: String) {
        _uiState.update { it.copy(projectCodeDraft = code) }
    }

    fun toggleProjectMilestone(milestoneKey: String) {
        _uiState.update { cur ->
            val next = if (milestoneKey in cur.projectCompletedMilestones) {
                cur.projectCompletedMilestones - milestoneKey
            } else {
                cur.projectCompletedMilestones + milestoneKey
            }
            cur.copy(projectCompletedMilestones = next)
        }
    }

    fun runProjectCode() {
        val template = _uiState.value.selectedProjectTemplate
        val code = _uiState.value.projectCodeDraft
        val result = if (template.language.contains("Python", ignoreCase = true)) {
            CodeAcademySandboxEngine.runPython(code)
        } else {
            SandboxRunResult(
                success = code.isNotBlank(),
                stdout = "[${template.language} Project Preview]\nValidated ${code.lines().size} lines of ${template.title}.\nReady for AI step-by-step guidance or export.",
                stderr = "",
                executionTimeMs = 12L,
                memoryKb = 104.0,
                stepsExecuted = code.lines().size
            )
        }
        _uiState.update { it.copy(projectRunResult = result) }
    }

    fun markSelectedProjectCompleted() {
        val saved = repository.markProjectCompleted(_uiState.value.selectedProjectTemplate.id)
        applyProgressUpdate(saved)
    }

    fun requestProjectAiGuidance() {
        val template = _uiState.value.selectedProjectTemplate
        val draft = _uiState.value.projectCodeDraft
        viewModelScope.launch {
            _uiState.update { it.copy(projectAiLoading = true, projectAiGuidance = "") }
            val result = aiRepository.generateTextOnce(
                prompt = "${template.aiCoachPrompt}\n\nCurrent project code:\n```\n$draft\n```",
                systemInstruction = "You are a Senior Software Engineer mentoring a student in NEXORA Project Builder. Give 3 concrete next implementation steps with clean code improvements."
            )
            _uiState.update {
                it.copy(
                    projectAiLoading = false,
                    projectAiGuidance = result.getOrElse { "AI guidance unavailable right now: ${it.message}" }
                )
            }
        }
    }

    fun loadProjectIntoPythonIde() {
        val template = _uiState.value.selectedProjectTemplate
        val cleanName = template.title.take(28)
        val newProj = PythonIdeProject(
            id = "proj_tpl_${template.id}",
            name = cleanName,
            description = template.description,
            files = listOf(PythonIdeFile("main.py", _uiState.value.projectCodeDraft))
        )
        val filtered = _uiState.value.projects.filterNot { it.id == newProj.id }
        val saved = repository.savePythonProjects(filtered + newProj, newProj.id)
        applyProgressUpdate(saved)
        selectPythonProject(newProj.id)
        selectTab(CodeAcademyTab.PYTHON_IDE)
    }

    // =========================================================================
    // 6. CODING CHALLENGES & TIMED PRACTICE
    // =========================================================================

    fun selectChallengeDifficulty(level: AcademyLevel?) {
        _uiState.update { it.copy(challengeDifficultyFilter = level) }
    }

    fun selectChallenge(challenge: CodingChallenge) {
        stopChallengeTimer()
        _uiState.update {
            it.copy(
                activeChallenge = challenge,
                challengeCodeDraft = challenge.starterCode,
                challengeEvalResult = null,
                challengeShowHint = false,
                challengeShowSolution = false,
                challengeSecondsRemaining = challenge.timeLimitSeconds,
                challengeTimerRunning = false
            )
        }
    }

    fun updateChallengeCodeDraft(code: String) {
        _uiState.update { it.copy(challengeCodeDraft = code) }
    }

    fun toggleChallengeHint() {
        _uiState.update { it.copy(challengeShowHint = !it.challengeShowHint) }
    }

    fun revealChallengeSolution() {
        val ch = _uiState.value.activeChallenge
        _uiState.update {
            it.copy(
                challengeShowSolution = true,
                challengeCodeDraft = ch.solutionCode
            )
        }
    }

    fun toggleChallengeTimer() {
        if (_uiState.value.challengeTimerRunning) {
            stopChallengeTimer()
        } else {
            startChallengeTimer()
        }
    }

    private fun startChallengeTimer() {
        timerJob?.cancel()
        _uiState.update { it.copy(challengeTimerRunning = true) }
        timerJob = viewModelScope.launch {
            while (_uiState.value.challengeSecondsRemaining > 0 && _uiState.value.challengeTimerRunning) {
                delay(1000L)
                _uiState.update {
                    val next = (it.challengeSecondsRemaining - 1).coerceAtLeast(0)
                    it.copy(
                        challengeSecondsRemaining = next,
                        challengeTimerRunning = next > 0 && it.challengeTimerRunning
                    )
                }
            }
        }
    }

    private fun stopChallengeTimer() {
        timerJob?.cancel()
        timerJob = null
        _uiState.update { it.copy(challengeTimerRunning = false) }
    }

    fun submitChallengeSolution() {
        val ch = _uiState.value.activeChallenge
        val eval = CodeAcademySandboxEngine.evaluateChallenge(ch, _uiState.value.challengeCodeDraft)
        val saved = repository.recordChallengeResult(ch.id, eval.allPassed, ch.xpReward)
        applyProgressUpdate(saved)
        if (eval.allPassed) stopChallengeTimer()
        _uiState.update { it.copy(challengeEvalResult = eval) }
    }

    // =========================================================================
    // 7. AI CODE GENERATOR
    // =========================================================================

    fun selectGeneratorTarget(target: GeneratorTarget) {
        _uiState.update {
            it.copy(
                generatorTarget = target,
                generatorPrompt = target.defaultPrompt,
                generatorStatus = null
            )
        }
    }

    fun updateGeneratorPrompt(prompt: String) {
        _uiState.update { it.copy(generatorPrompt = prompt) }
    }

    fun updateGeneratedCode(code: String) {
        _uiState.update { it.copy(generatedCode = code) }
    }

    fun generateCodeFromPrompt() {
        val target = _uiState.value.generatorTarget
        val prompt = _uiState.value.generatorPrompt.trim()
        if (prompt.isBlank() || _uiState.value.generatorLoading) return

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    generatorLoading = true,
                    generatorStatus = "Generating ${target.label} with NEXORA AI..."
                )
            }
            val systemInstruction = """
                You are the NEXORA CODE ACADEMY AI Code Generator.
                Generate clean, well-structured, beginner-readable production starter code for: ${target.label}.
                Format your response into exactly two clear sections:
                1. A single fenced code block containing the complete runnable code.
                2. A concise explanation starting with 'EXPLANATION:' detailing how the code works and how to customize it.
            """.trimIndent()

            val result = aiRepository.generateTextOnce(
                prompt = "Target: ${target.label}\nRequest: $prompt",
                systemInstruction = systemInstruction
            )

            result.fold(
                onSuccess = { raw ->
                    val fenceRegex = Regex("```[a-zA-Z0-9_+-]*\\n([\\s\\S]*?)```")
                    val extractedCode = fenceRegex.find(raw)?.groupValues?.getOrNull(1)?.trim() ?: raw.trim()
                    val explanation = raw.substringAfter("EXPLANATION:", "")
                        .trim()
                        .ifBlank { "Generated ${target.label} ready to edit, explain, or open directly in the studio." }
                    _uiState.update {
                        it.copy(
                            generatorLoading = false,
                            generatedCode = extractedCode,
                            generatedExplanation = explanation,
                            generatorStatus = "Generated ${extractedCode.lines().size} lines (${target.label})."
                        )
                    }
                },
                onFailure = { err ->
                    _uiState.update {
                        it.copy(
                            generatorLoading = false,
                            generatorStatus = "Generation failed: ${err.message ?: "Check API key or internet connection."}"
                        )
                    }
                }
            )
        }
    }

    fun openGeneratedCodeInPythonIde() {
        val code = _uiState.value.generatedCode
        if (code.isBlank()) return
        val target = _uiState.value.generatorTarget
        val fileName = "ai_generated${target.extension}"
        val newProj = PythonIdeProject(
            id = "proj_ai_gen_${System.currentTimeMillis() % 10_000}",
            name = "AI ${target.label}",
            description = _uiState.value.generatorPrompt.take(80),
            files = listOf(PythonIdeFile(fileName, code))
        )
        val saved = repository.savePythonProjects(_uiState.value.projects + newProj, newProj.id)
        applyProgressUpdate(saved)
        selectPythonProject(newProj.id)
        selectTab(CodeAcademyTab.PYTHON_IDE)
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
    }
}
