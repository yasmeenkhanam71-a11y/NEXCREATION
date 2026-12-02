package com.example.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.local.entity.CachedStudyMaterialEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface StudyMaterialDao {

    @Query("SELECT * FROM cached_study_materials WHERE userId = :userId ORDER BY timestamp DESC")
    fun getAllCachedMaterials(userId: Long): Flow<List<CachedStudyMaterialEntity>>

    @Query("SELECT * FROM cached_study_materials WHERE userId = :userId AND subject = :subject ORDER BY timestamp DESC")
    fun getMaterialsBySubject(userId: Long, subject: String): Flow<List<CachedStudyMaterialEntity>>

    @Query("SELECT * FROM cached_study_materials WHERE userId = :userId AND (title LIKE '%' || :query || '%' OR contentMarkdown LIKE '%' || :query || '%' OR topic LIKE '%' || :query || '%') ORDER BY timestamp DESC")
    fun searchCachedMaterials(userId: Long, query: String): Flow<List<CachedStudyMaterialEntity>>

    @Query("SELECT * FROM cached_study_materials WHERE userId = :userId AND isFavorite = 1 ORDER BY timestamp DESC")
    fun getFavoriteMaterials(userId: Long): Flow<List<CachedStudyMaterialEntity>>

    @Query("SELECT * FROM cached_study_materials WHERE id = :id LIMIT 1")
    suspend fun getMaterialById(id: Long): CachedStudyMaterialEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMaterial(material: CachedStudyMaterialEntity): Long

    @Update
    suspend fun updateMaterial(material: CachedStudyMaterialEntity)

    @Query("UPDATE cached_study_materials SET isFavorite = :isFav WHERE id = :id")
    suspend fun toggleFavorite(id: Long, isFav: Boolean)

    @Query("DELETE FROM cached_study_materials WHERE id = :id")
    suspend fun deleteMaterial(id: Long)

    @Query("DELETE FROM cached_study_materials WHERE userId = :userId")
    suspend fun clearAllMaterials(userId: Long)

    @Query("SELECT COUNT(*) FROM cached_study_materials WHERE userId = :userId")
    fun getTotalCachedMaterialsCount(userId: Long): Flow<Int>
}
