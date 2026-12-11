package com.example.builder

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

/**
 * Local persistent storage (Android equivalent of browser localStorage) for saving
 * multiple AI App & Website Builder projects, chat histories, and version checkpoints.
 */
class NexoraAppBuilderStorage(context: Context) {

    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun loadAllProjects(): List<BuilderProject> {
        val raw = prefs.getString(KEY_PROJECTS_JSON, null) ?: return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            List(arr.length()) { idx -> projectFromJson(arr.getJSONObject(idx)) }
        }.getOrDefault(emptyList())
    }

    fun saveAllProjects(projects: List<BuilderProject>) {
        runCatching {
            val arr = JSONArray()
            projects.take(MAX_SAVED_PROJECTS).forEach { arr.put(projectToJson(it)) }
            prefs.edit().putString(KEY_PROJECTS_JSON, arr.toString()).apply()
        }
    }

    fun loadActiveProjectId(): String? = prefs.getString(KEY_ACTIVE_PROJECT_ID, null)

    fun saveActiveProjectId(projectId: String) {
        prefs.edit().putString(KEY_ACTIVE_PROJECT_ID, projectId).apply()
    }

    private fun projectToJson(p: BuilderProject): JSONObject = JSONObject().apply {
        put("id", p.id)
        put("name", p.name)
        put("templateKey", p.templateKey)
        put("updatedAtMs", p.updatedAtMs)
        put("activeCheckpointIndex", p.activeCheckpointIndex)
        put("files", filesToJson(p.files))
        put("checkpoints", JSONArray().apply {
            p.checkpoints.forEach { c ->
                put(JSONObject().apply {
                    put("id", c.id)
                    put("versionNumber", c.versionNumber)
                    put("label", c.label)
                    put("timestampLabel", c.timestampLabel)
                    put("files", filesToJson(c.files))
                })
            }
        })
        put("messages", JSONArray().apply {
            p.messages.forEach { m ->
                put(JSONObject().apply {
                    put("id", m.id)
                    put("isUser", m.isUser)
                    put("text", m.text)
                    put("timestampLabel", m.timestampLabel)
                    if (m.attachedImageName != null) put("attachedImageName", m.attachedImageName)
                    put("elapsedSeconds", m.elapsedSeconds)
                    if (m.checkpointId != null) put("checkpointId", m.checkpointId)
                    if (m.previousCheckpointId != null) put("previousCheckpointId", m.previousCheckpointId)
                    put("modifiedFiles", JSONArray().apply { m.modifiedFiles.forEach { put(it) } })
                    put("buildSteps", JSONArray().apply {
                        m.buildSteps.forEach { s ->
                            put(JSONObject().apply {
                                put("index", s.index)
                                put("title", s.title)
                                put("status", s.status)
                            })
                        }
                    })
                })
            }
        })
    }

    private fun filesToJson(files: List<BuilderFile>): JSONArray = JSONArray().apply {
        files.forEach { f ->
            put(JSONObject().apply {
                put("name", f.name)
                put("language", f.language)
                put("content", f.content)
            })
        }
    }

    private fun filesFromJson(arr: JSONArray?): List<BuilderFile> {
        if (arr == null) return emptyList()
        return List(arr.length()) { i ->
            val o = arr.getJSONObject(i)
            BuilderFile(
                name = o.optString("name", "index.html"),
                language = o.optString("language", "html"),
                content = o.optString("content", "")
            )
        }
    }

    private fun projectFromJson(o: JSONObject): BuilderProject {
        val ckptArr = o.optJSONArray("checkpoints")
        val checkpoints = if (ckptArr == null) emptyList() else List(ckptArr.length()) { i ->
            val c = ckptArr.getJSONObject(i)
            BuilderCheckpoint(
                id = c.optString("id"),
                versionNumber = c.optInt("versionNumber", i + 1),
                label = c.optString("label"),
                timestampLabel = c.optString("timestampLabel"),
                files = filesFromJson(c.optJSONArray("files"))
            )
        }
        val msgArr = o.optJSONArray("messages")
        val messages = if (msgArr == null) emptyList() else List(msgArr.length()) { i ->
            val m = msgArr.getJSONObject(i)
            val modArr = m.optJSONArray("modifiedFiles")
            val modFiles = if (modArr == null) emptyList() else List(modArr.length()) { j -> modArr.optString(j) }
            val stepsArr = m.optJSONArray("buildSteps")
            val steps = if (stepsArr == null) emptyList() else List(stepsArr.length()) { j ->
                val s = stepsArr.getJSONObject(j)
                BuildPlanStep(
                    index = s.optInt("index", j + 1),
                    title = s.optString("title"),
                    status = s.optString("status", BuildStepStatus.DONE.name)
                )
            }
            BuilderChatMessage(
                id = m.optString("id"),
                isUser = m.optBoolean("isUser", false),
                text = m.optString("text"),
                timestampLabel = m.optString("timestampLabel"),
                attachedImageName = m.optString("attachedImageName").takeIf { it.isNotBlank() },
                buildSteps = steps,
                elapsedSeconds = m.optInt("elapsedSeconds", 0),
                modifiedFiles = modFiles,
                checkpointId = m.optString("checkpointId").takeIf { it.isNotBlank() },
                previousCheckpointId = m.optString("previousCheckpointId").takeIf { it.isNotBlank() }
            )
        }
        return BuilderProject(
            id = o.optString("id"),
            name = o.optString("name", "Nexora App"),
            templateKey = o.optString("templateKey", "saas"),
            updatedAtMs = o.optLong("updatedAtMs", System.currentTimeMillis()),
            files = filesFromJson(o.optJSONArray("files")),
            messages = messages,
            checkpoints = checkpoints,
            activeCheckpointIndex = o.optInt("activeCheckpointIndex", 0)
        )
    }

    companion object {
        private const val PREFS_NAME = "nexora_ai_app_builder_local_storage"
        private const val KEY_PROJECTS_JSON = "saved_builder_projects_v1"
        private const val KEY_ACTIVE_PROJECT_ID = "active_builder_project_id_v1"
        private const val MAX_SAVED_PROJECTS = 20
    }
}
