package com.example.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.local.entity.LearningPathEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface LearningPathDao {

    @Query("SELECT * FROM learning_paths WHERE userId = :userId ORDER BY updatedAt DESC")
    fun getLearningPathsForUser(userId: Long): Flow<List<LearningPathEntity>>

    @Query("SELECT * FROM learning_paths WHERE subject = :subject ORDER BY updatedAt DESC")
    fun getLearningPathsForSubject(subject: String): Flow<List<LearningPathEntity>>

    @Query("SELECT * FROM learning_paths WHERE id = :pathId LIMIT 1")
    suspend fun getLearningPathById(pathId: Long): LearningPathEntity?

    @Query("SELECT * FROM learning_paths WHERE id = :pathId LIMIT 1")
    fun observeLearningPathById(pathId: Long): Flow<LearningPathEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLearningPath(path: LearningPathEntity): Long

    @Update
    suspend fun updateLearningPath(path: LearningPathEntity)

    @Query("DELETE FROM learning_paths WHERE id = :pathId")
    suspend fun deleteLearningPath(pathId: Long)

    @Query("SELECT COUNT(*) FROM learning_paths WHERE userId = :userId")
    fun getTotalLearningPathsCount(userId: Long): Flow<Int>
}
