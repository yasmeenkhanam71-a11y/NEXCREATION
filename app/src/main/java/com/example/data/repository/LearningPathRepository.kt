package com.example.data.repository

import com.example.data.api.NexoraAiClient
import com.example.data.api.textOrNull
import com.example.data.api.NexoraAiContent
import com.example.data.api.NexoraAiGenerationConfig
import com.example.data.api.NexoraAiPart
import com.example.data.api.NexoraAiRequest
import com.example.data.local.dao.LearningPathDao
import com.example.data.local.entity.LearningPathEntity
import com.example.data.model.LearningMilestone
import com.example.data.model.LearningPath
import com.example.data.model.LearningPathPayload
import com.example.data.model.LearningTask
import com.squareup.moshi.Types
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

class LearningPathRepository(
    private val learningPathDao: LearningPathDao,
    private val aiRepository: AiRepository
) {
    private val milestoneListType = Types.newParameterizedType(List::class.java, LearningMilestone::class.java)
    private val milestoneListAdapter = NexoraAiClient.moshi.adapter<List<LearningMilestone>>(milestoneListType)
    private val payloadAdapter = NexoraAiClient.moshi.adapter(LearningPathPayload::class.java)

    fun getLearningPathsForUser(userId: Long): Flow<List<LearningPath>> {
        return learningPathDao.getLearningPathsForUser(userId).map { entities ->
            entities.map { it.toLearningPath() }
        }
    }

    fun getLearningPathsForSubject(subject: String): Flow<List<LearningPath>> {
        return learningPathDao.getLearningPathsForSubject(subject).map { entities ->
            entities.map { it.toLearningPath() }
        }
    }

    suspend fun getLearningPathById(pathId: Long): LearningPath? = withContext(Dispatchers.IO) {
        learningPathDao.getLearningPathById(pathId)?.toLearningPath()
    }

    fun observeLearningPathById(pathId: Long): Flow<LearningPath?> {
        return learningPathDao.observeLearningPathById(pathId).map { it?.toLearningPath() }
    }

    suspend fun saveLearningPath(userId: Long, path: LearningPath): Long = withContext(Dispatchers.IO) {
        val milestonesJson = try {
            milestoneListAdapter.toJson(path.milestones)
        } catch (_: Exception) {
            serializeMilestonesManually(path.milestones)
        }

        val entity = LearningPathEntity(
            id = path.localId,
            userId = userId,
            subject = path.subject,
            topic = path.topic,
            targetLevel = path.targetLevel,
            summary = path.summary,
            totalMilestones = path.milestones.size,
            completedMilestones = path.milestones.count { it.isCompleted },
            totalTasks = path.milestones.sumOf { it.tasks.size },
            completedTasks = path.milestones.sumOf { m -> m.tasks.count { it.isCompleted } },
            progressPercentage = if (path.milestones.sumOf { it.tasks.size } > 0) {
                (path.milestones.sumOf { m -> m.tasks.count { it.isCompleted } } * 100) / path.milestones.sumOf { it.tasks.size }
            } else 0,
            isCompleted = path.milestones.isNotEmpty() && path.milestones.all { it.isCompleted },
            milestonesJson = milestonesJson,
            createdAt = path.createdAt,
            updatedAt = System.currentTimeMillis()
        )
        learningPathDao.insertLearningPath(entity)
    }

    suspend fun toggleTaskCompletion(
        pathId: Long,
        milestoneId: String,
        taskId: String,
        isCompleted: Boolean
    ): LearningPath? = withContext(Dispatchers.IO) {
        val entity = learningPathDao.getLearningPathById(pathId) ?: return@withContext null
        val currentPath = entity.toLearningPath()

        val updatedMilestones = currentPath.milestones.mapIndexed { index, milestone ->
            if (milestone.id == milestoneId) {
                val updatedTasks = milestone.tasks.map { task ->
                    if (task.id == taskId) task.copy(isCompleted = isCompleted) else task
                }
                val allTasksDone = updatedTasks.isNotEmpty() && updatedTasks.all { it.isCompleted }
                milestone.copy(tasks = updatedTasks, isCompleted = allTasksDone)
            } else {
                milestone
            }
        }

        // Unlock next milestone dynamically if previous milestone is completed
        val sequencedMilestones = updatedMilestones.mapIndexed { idx, milestone ->
            val prevCompleted = if (idx == 0) true else updatedMilestones[idx - 1].isCompleted
            milestone.copy(isUnlocked = prevCompleted)
        }

        val totalTasks = sequencedMilestones.sumOf { it.tasks.size }
        val completedTasks = sequencedMilestones.sumOf { m -> m.tasks.count { it.isCompleted } }
        val progress = if (totalTasks > 0) (completedTasks * 100) / totalTasks else 0
        val isAllCompleted = sequencedMilestones.isNotEmpty() && sequencedMilestones.all { it.isCompleted }

        val updatedPath = currentPath.copy(
            milestones = sequencedMilestones,
            totalMilestones = sequencedMilestones.size,
            completedMilestones = sequencedMilestones.count { it.isCompleted },
            totalTasks = totalTasks,
            completedTasks = completedTasks,
            progressPercentage = progress,
            isCompleted = isAllCompleted,
            updatedAt = System.currentTimeMillis()
        )

        saveLearningPath(currentPath.userId, updatedPath)
        updatedPath
    }

    suspend fun deleteLearningPath(pathId: Long) = withContext(Dispatchers.IO) {
        learningPathDao.deleteLearningPath(pathId)
    }

    /**
     * Generates a step-by-step learning roadmap broken into progressive milestones and actionable tasks.
     */
    suspend fun generateLearningPath(
        userId: Long,
        subject: String,
        topic: String,
        level: String = "High School (AP/IB)",
        goal: String = ""
    ): Result<LearningPath> = withContext(Dispatchers.IO) {
        try {
            val cleanTopic = topic.trim().ifBlank { "Core Foundations of $subject" }
            val prompt = """
                You are a master academic curriculum designer from A.Y.S AI TEAM.
                Design a rigorous, structured step-by-step learning roadmap for the student.
                
                Subject: $subject
                Topic: $cleanTopic
                Target Academic Level: $level
                Student Goal: ${goal.ifBlank { "Master this concept from first principles with progressive mastery" }}
                
                REQUIREMENTS:
                1. Break the subject down into 3 to 5 progressive, sequential milestones (from fundamentals to advanced application).
                2. Inside each milestone, provide 2 to 4 concrete, bite-sized tasks with estimated minutes (10-30 min each).
                3. Include actionable types: "READ" (concept study), "SOLVE" (step-by-step problem), "PRACTICE" (exercise), or "QUIZ" (mastery check).
                4. Give a clear conceptual summary and milestone descriptions.
                
                Output ONLY valid JSON matching this exact structure:
                {
                  "topic": "$cleanTopic",
                  "subject": "$subject",
                  "targetLevel": "$level",
                  "summary": "Concise 2-sentence summary of the roadmap and learning objectives.",
                  "milestones": [
                    {
                      "id": "m1",
                      "order": 1,
                      "title": "Milestone 1: Foundational Principles",
                      "description": "Clear explanation of what the student will learn in this phase.",
                      "isUnlocked": true,
                      "isCompleted": false,
                      "milestoneQuizConcept": "Core Definitions & Formulas",
                      "tasks": [
                        {
                          "id": "m1_t1",
                          "title": "Core Definitions & Terminology",
                          "description": "Review the fundamental definitions, laws, and basic notation.",
                          "estimatedMinutes": 15,
                          "actionType": "READ",
                          "keyConcepts": ["Concept A", "Concept B"]
                        },
                        {
                          "id": "m1_t2",
                          "title": "Guided Step-by-Step Proof",
                          "description": "Walk through the canonical derivation with formulas.",
                          "estimatedMinutes": 20,
                          "actionType": "SOLVE",
                          "keyConcepts": ["Derivation", "Formulas"]
                        }
                      ]
                    }
                  ]
                }
            """.trimIndent()

            val request = NexoraAiRequest(
                contents = listOf(
                    NexoraAiContent(
                        role = "user",
                        parts = listOf(NexoraAiPart(text = prompt))
                    )
                ),
                generationConfig = NexoraAiGenerationConfig(
                    temperature = 0.2f,
                    topP = 0.95f,
                    maxOutputTokens = 3500
                )
            )

            val responseResult = NexoraAiClient.generate(
                model = "gemini-3.5-flash",
                request = request
            )

            val rawResponse = responseResult.getOrNull()?.textOrNull() ?: ""

            val cleanedJson = cleanJsonString(rawResponse)
            val parsedPath = parseLearningPathJson(cleanedJson, userId, subject, cleanTopic, level)

            val savedId = saveLearningPath(userId, parsedPath)
            Result.success(parsedPath.copy(localId = savedId))
        } catch (e: Exception) {
            // Smart offline curriculum generator fallback
            val fallbackPath = createSmartFallbackLearningPath(userId, subject, topic, level)
            val savedId = saveLearningPath(userId, fallbackPath)
            Result.success(fallbackPath.copy(localId = savedId))
        }
    }

    private fun parseLearningPathJson(
        jsonString: String,
        userId: Long,
        subject: String,
        topic: String,
        level: String
    ): LearningPath {
        return try {
            val payload = payloadAdapter.fromJson(jsonString)
            if (payload != null && !payload.milestones.isNullOrEmpty()) {
                val milestones = payload.milestones.mapIndexed { idx, m ->
                    m.copy(
                        id = if (m.id.isBlank()) "m_${idx + 1}" else m.id,
                        order = idx + 1,
                        isUnlocked = idx == 0,
                        isCompleted = false,
                        tasks = m.tasks.mapIndexed { tIdx, t ->
                            t.copy(
                                id = if (t.id.isBlank()) "m_${idx + 1}_t_${tIdx + 1}" else t.id,
                                isCompleted = false
                            )
                        }
                    )
                }
                LearningPath(
                    userId = userId,
                    subject = payload.subject ?: subject,
                    topic = payload.topic ?: topic,
                    targetLevel = payload.targetLevel ?: level,
                    summary = payload.summary ?: "Structured learning roadmap for $topic",
                    milestones = milestones
                )
            } else {
                parseManuallyWithOrgJson(jsonString, userId, subject, topic, level)
            }
        } catch (_: Exception) {
            parseManuallyWithOrgJson(jsonString, userId, subject, topic, level)
        }
    }

    private fun parseManuallyWithOrgJson(
        jsonString: String,
        userId: Long,
        subject: String,
        topic: String,
        level: String
    ): LearningPath {
        val root = JSONObject(jsonString)
        val subjectParsed = root.optString("subject", subject)
        val topicParsed = root.optString("topic", topic)
        val targetLevelParsed = root.optString("targetLevel", level)
        val summaryParsed = root.optString("summary", "Structured roadmap created by A.Y.S AI TEAM for $topic")

        val milestonesArray = root.getJSONArray("milestones")
        val milestones = mutableListOf<LearningMilestone>()

        for (i in 0 until milestonesArray.length()) {
            val mObj = milestonesArray.getJSONObject(i)
            val mId = mObj.optString("id", "m_${i + 1}")
            val mTitle = mObj.optString("title", "Milestone ${i + 1}")
            val mDesc = mObj.optString("description", "")
            val quizConcept = mObj.optString("milestoneQuizConcept", null)

            val tasksArray = mObj.optJSONArray("tasks") ?: JSONArray()
            val tasks = mutableListOf<LearningTask>()

            for (j in 0 until tasksArray.length()) {
                val tObj = tasksArray.getJSONObject(j)
                val tId = tObj.optString("id", "m_${i + 1}_t_${j + 1}")
                val tTitle = tObj.optString("title", "Task ${j + 1}")
                val tDesc = tObj.optString("description", "")
                val est = tObj.optInt("estimatedMinutes", 15)
                val actionType = tObj.optString("actionType", "READ")

                val concepts = mutableListOf<String>()
                val conceptsArray = tObj.optJSONArray("keyConcepts")
                if (conceptsArray != null) {
                    for (k in 0 until conceptsArray.length()) {
                        concepts.add(conceptsArray.getString(k))
                    }
                }

                tasks.add(
                    LearningTask(
                        id = tId,
                        title = tTitle,
                        description = tDesc,
                        estimatedMinutes = est,
                        isCompleted = false,
                        actionType = actionType,
                        keyConcepts = concepts
                    )
                )
            }

            milestones.add(
                LearningMilestone(
                    id = mId,
                    order = i + 1,
                    title = mTitle,
                    description = mDesc,
                    tasks = tasks,
                    isUnlocked = i == 0,
                    isCompleted = false,
                    milestoneQuizConcept = quizConcept
                )
            )
        }

        return LearningPath(
            userId = userId,
            subject = subjectParsed,
            topic = topicParsed,
            targetLevel = targetLevelParsed,
            summary = summaryParsed,
            milestones = milestones
        )
    }

    private fun createSmartFallbackLearningPath(
        userId: Long,
        subject: String,
        topic: String,
        level: String
    ): LearningPath {
        val cleanTopic = topic.ifBlank { "Foundations of $subject" }
        val milestones = listOf(
            LearningMilestone(
                id = "m1",
                order = 1,
                title = "Stage 1: Core Fundamentals & Axioms",
                description = "Master primary terminology, fundamental theorems, and core formulas of $cleanTopic.",
                isUnlocked = true,
                isCompleted = false,
                milestoneQuizConcept = "Fundamentals & First Principles",
                tasks = listOf(
                    LearningTask(
                        id = "m1_t1",
                        title = "Concept Mapping & Terminology",
                        description = "Review the standard definitions and notation used throughout $cleanTopic.",
                        estimatedMinutes = 15,
                        actionType = "READ",
                        keyConcepts = listOf("Definitions", "Notation", "Scope")
                    ),
                    LearningTask(
                        id = "m1_t2",
                        title = "Formulas & First Principles Derivation",
                        description = "Derive the primary equations step-by-step to understand the underlying mechanics.",
                        estimatedMinutes = 20,
                        actionType = "SOLVE",
                        keyConcepts = listOf("Proofs", "Governing Equations")
                    )
                )
            ),
            LearningMilestone(
                id = "m2",
                order = 2,
                title = "Stage 2: Guided Problem Solving & Methodologies",
                description = "Work through standard canonical examples and apply analytical heuristics.",
                isUnlocked = false,
                isCompleted = false,
                milestoneQuizConcept = "Application of Methods",
                tasks = listOf(
                    LearningTask(
                        id = "m2_t1",
                        title = "Standard Worked Examples",
                        description = "Analyze 3 worked textbook problems with line-by-line justification.",
                        estimatedMinutes = 25,
                        actionType = "SOLVE",
                        keyConcepts = listOf("Worked Problems", "Verification Steps")
                    ),
                    LearningTask(
                        id = "m2_t2",
                        title = "Trap Pitfalls & Diagnostic Check",
                        description = "Identify the top 3 common misconception traps students make in this subject.",
                        estimatedMinutes = 15,
                        actionType = "PRACTICE",
                        keyConcepts = listOf("Error Analysis", "Edge Cases")
                    )
                )
            ),
            LearningMilestone(
                id = "m3",
                order = 3,
                title = "Stage 3: Advanced Synthesis & Mastery Quiz",
                description = "Tackle competitive exam-level challenges and test retention with active recall.",
                isUnlocked = false,
                isCompleted = false,
                milestoneQuizConcept = "Exam-Level Synthesis",
                tasks = listOf(
                    LearningTask(
                        id = "m3_t1",
                        title = "Multi-step Synthesis Challenge",
                        description = "Solve combined problems integrating previous milestones.",
                        estimatedMinutes = 30,
                        actionType = "SOLVE",
                        keyConcepts = listOf("Synthesis", "High-Yield Strategy")
                    ),
                    LearningTask(
                        id = "m3_t2",
                        title = "AI Reinforcement Knowledge Check",
                        description = "Complete an active recall diagnostic quiz to achieve complete mastery.",
                        estimatedMinutes = 15,
                        actionType = "QUIZ",
                        keyConcepts = listOf("Active Recall", "Retention")
                    )
                )
            )
        )

        return LearningPath(
            userId = userId,
            subject = subject,
            topic = cleanTopic,
            targetLevel = level,
            summary = "Comprehensive step-by-step mastery curriculum for $cleanTopic curated by A.Y.S AI TEAM.",
            milestones = milestones
        )
    }

    private fun cleanJsonString(raw: String): String {
        var clean = raw.trim()
        if (clean.startsWith("```json")) {
            clean = clean.removePrefix("```json").trim()
        } else if (clean.startsWith("```")) {
            clean = clean.removePrefix("```").trim()
        }
        if (clean.endsWith("```")) {
            clean = clean.removeSuffix("```").trim()
        }

        val firstBrace = clean.indexOf('{')
        val lastBrace = clean.lastIndexOf('}')
        if (firstBrace != -1 && lastBrace != -1 && lastBrace > firstBrace) {
            clean = clean.substring(firstBrace, lastBrace + 1)
        }
        return clean
    }

    private fun serializeMilestonesManually(milestones: List<LearningMilestone>): String {
        val root = JSONArray()
        for (m in milestones) {
            val mObj = JSONObject()
            mObj.put("id", m.id)
            mObj.put("order", m.order)
            mObj.put("title", m.title)
            mObj.put("description", m.description)
            mObj.put("isUnlocked", m.isUnlocked)
            mObj.put("isCompleted", m.isCompleted)
            mObj.put("milestoneQuizConcept", m.milestoneQuizConcept)

            val tasksArray = JSONArray()
            for (t in m.tasks) {
                val tObj = JSONObject()
                tObj.put("id", t.id)
                tObj.put("title", t.title)
                tObj.put("description", t.description)
                tObj.put("estimatedMinutes", t.estimatedMinutes)
                tObj.put("isCompleted", t.isCompleted)
                tObj.put("actionType", t.actionType)

                val conceptsArray = JSONArray()
                t.keyConcepts.forEach { conceptsArray.put(it) }
                tObj.put("keyConcepts", conceptsArray)
                tasksArray.put(tObj)
            }
            mObj.put("tasks", tasksArray)
            root.put(mObj)
        }
        return root.toString()
    }

    private fun LearningPathEntity.toLearningPath(): LearningPath {
        val parsedMilestones = try {
            milestoneListAdapter.fromJson(milestonesJson) ?: emptyList()
        } catch (_: Exception) {
            parseMilestonesManually(milestonesJson)
        }

        return LearningPath(
            localId = id,
            userId = userId,
            subject = subject,
            topic = topic,
            targetLevel = targetLevel,
            summary = summary,
            milestones = parsedMilestones,
            totalMilestones = totalMilestones,
            completedMilestones = completedMilestones,
            totalTasks = totalTasks,
            completedTasks = completedTasks,
            progressPercentage = progressPercentage,
            isCompleted = isCompleted,
            createdAt = createdAt,
            updatedAt = updatedAt
        )
    }

    private fun parseMilestonesManually(json: String): List<LearningMilestone> {
        val list = mutableListOf<LearningMilestone>()
        try {
            val arr = JSONArray(json)
            for (i in 0 until arr.length()) {
                val mObj = arr.getJSONObject(i)
                val mId = mObj.optString("id", "m_${i + 1}")
                val mTitle = mObj.optString("title", "Milestone ${i + 1}")
                val mDesc = mObj.optString("description", "")
                val isUnlocked = mObj.optBoolean("isUnlocked", i == 0)
                val isCompleted = mObj.optBoolean("isCompleted", false)
                val quizConcept = mObj.optString("milestoneQuizConcept", null)

                val tasksArr = mObj.optJSONArray("tasks") ?: JSONArray()
                val tasks = mutableListOf<LearningTask>()
                for (j in 0 until tasksArr.length()) {
                    val tObj = tasksArr.getJSONObject(j)
                    val tId = tObj.optString("id", "m_${i + 1}_t_${j + 1}")
                    val tTitle = tObj.optString("title", "Task ${j + 1}")
                    val tDesc = tObj.optString("description", "")
                    val est = tObj.optInt("estimatedMinutes", 15)
                    val tDone = tObj.optBoolean("isCompleted", false)
                    val actType = tObj.optString("actionType", "READ")

                    val concepts = mutableListOf<String>()
                    val cArr = tObj.optJSONArray("keyConcepts")
                    if (cArr != null) {
                        for (k in 0 until cArr.length()) {
                            concepts.add(cArr.getString(k))
                        }
                    }

                    tasks.add(
                        LearningTask(
                            id = tId,
                            title = tTitle,
                            description = tDesc,
                            estimatedMinutes = est,
                            isCompleted = tDone,
                            actionType = actType,
                            keyConcepts = concepts
                        )
                    )
                }

                list.add(
                    LearningMilestone(
                        id = mId,
                        order = i + 1,
                        title = mTitle,
                        description = mDesc,
                        tasks = tasks,
                        isUnlocked = isUnlocked,
                        isCompleted = isCompleted,
                        milestoneQuizConcept = quizConcept
                    )
                )
            }
        } catch (_: Exception) {}
        return list
    }
}
