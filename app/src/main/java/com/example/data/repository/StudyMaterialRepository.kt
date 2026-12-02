package com.example.data.repository

import com.example.data.api.NexoraAiClient
import com.example.data.local.dao.StudyMaterialDao
import com.example.data.local.entity.CachedStudyMaterialEntity
import com.example.data.model.CachedStudyMaterial
import com.squareup.moshi.Types
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import org.json.JSONArray

class StudyMaterialRepository(
    private val studyMaterialDao: StudyMaterialDao
) {
    private val stringListType = Types.newParameterizedType(List::class.java, String::class.java)
    private val stringListAdapter = NexoraAiClient.moshi.adapter<List<String>>(stringListType)

    fun getAllCachedMaterials(userId: Long): Flow<List<CachedStudyMaterial>> {
        return studyMaterialDao.getAllCachedMaterials(userId).map { entities ->
            entities.map { it.toCachedStudyMaterial() }
        }
    }

    fun getMaterialsBySubject(userId: Long, subject: String): Flow<List<CachedStudyMaterial>> {
        return studyMaterialDao.getMaterialsBySubject(userId, subject).map { entities ->
            entities.map { it.toCachedStudyMaterial() }
        }
    }

    fun searchCachedMaterials(userId: Long, query: String): Flow<List<CachedStudyMaterial>> {
        return studyMaterialDao.searchCachedMaterials(userId, query).map { entities ->
            entities.map { it.toCachedStudyMaterial() }
        }
    }

    fun getFavoriteMaterials(userId: Long): Flow<List<CachedStudyMaterial>> {
        return studyMaterialDao.getFavoriteMaterials(userId).map { entities ->
            entities.map { it.toCachedStudyMaterial() }
        }
    }

    suspend fun cacheStudyMaterial(
        userId: Long,
        conversationId: Long? = null,
        title: String,
        subject: String,
        topic: String,
        materialType: String,
        contentMarkdown: String,
        sourcePrompt: String,
        tags: List<String> = emptyList()
    ): Long = withContext(Dispatchers.IO) {
        val tagsJson = try {
            stringListAdapter.toJson(tags)
        } catch (_: Exception) {
            val arr = JSONArray()
            tags.forEach { arr.put(it) }
            arr.toString()
        }

        val entity = CachedStudyMaterialEntity(
            userId = userId,
            conversationId = conversationId,
            title = title.ifBlank { "$subject Study Guide" },
            subject = subject,
            topic = topic.ifBlank { "General" },
            materialType = materialType,
            contentMarkdown = contentMarkdown,
            sourcePrompt = sourcePrompt,
            tagsJson = tagsJson,
            timestamp = System.currentTimeMillis()
        )
        studyMaterialDao.insertMaterial(entity)
    }

    suspend fun toggleFavorite(id: Long, isFavorite: Boolean) = withContext(Dispatchers.IO) {
        studyMaterialDao.toggleFavorite(id, isFavorite)
    }

    suspend fun deleteMaterial(id: Long) = withContext(Dispatchers.IO) {
        studyMaterialDao.deleteMaterial(id)
    }

    suspend fun clearAll(userId: Long) = withContext(Dispatchers.IO) {
        studyMaterialDao.clearAllMaterials(userId)
    }

    private fun CachedStudyMaterialEntity.toCachedStudyMaterial(): CachedStudyMaterial {
        val tagsList = try {
            stringListAdapter.fromJson(tagsJson) ?: emptyList()
        } catch (_: Exception) {
            val list = mutableListOf<String>()
            try {
                val arr = JSONArray(tagsJson)
                for (i in 0 until arr.length()) {
                    list.add(arr.getString(i))
                }
            } catch (_: Exception) {}
            list
        }

        return CachedStudyMaterial(
            localId = id,
            userId = userId,
            conversationId = conversationId,
            title = title,
            subject = subject,
            topic = topic,
            materialType = materialType,
            contentMarkdown = contentMarkdown,
            sourcePrompt = sourcePrompt,
            isFavorite = isFavorite,
            tags = tagsList,
            timestamp = timestamp
        )
    }
}
