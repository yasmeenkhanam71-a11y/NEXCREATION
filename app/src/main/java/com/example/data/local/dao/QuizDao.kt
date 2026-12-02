package com.example.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.local.entity.QuizEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface QuizDao {

    @Query("SELECT * FROM chat_quizzes WHERE userId = :userId ORDER BY createdAt DESC")
    fun getQuizzesForUser(userId: Long): Flow<List<QuizEntity>>

    @Query("SELECT * FROM chat_quizzes WHERE conversationId = :conversationId ORDER BY createdAt DESC")
    fun getQuizzesForConversation(conversationId: Long): Flow<List<QuizEntity>>

    @Query("SELECT * FROM chat_quizzes WHERE id = :quizId LIMIT 1")
    suspend fun getQuizById(quizId: Long): QuizEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuiz(quiz: QuizEntity): Long

    @Update
    suspend fun updateQuiz(quiz: QuizEntity)

    @Query("UPDATE chat_quizzes SET bestScore = :bestScore, lastScore = :lastScore, attemptCount = attemptCount + 1 WHERE id = :quizId")
    suspend fun updateQuizScore(quizId: Long, bestScore: Int, lastScore: Int)

    @Query("DELETE FROM chat_quizzes WHERE id = :quizId")
    suspend fun deleteQuiz(quizId: Long)

    @Query("SELECT COUNT(*) FROM chat_quizzes WHERE userId = :userId")
    fun getQuizCountForUser(userId: Long): Flow<Int>
}
