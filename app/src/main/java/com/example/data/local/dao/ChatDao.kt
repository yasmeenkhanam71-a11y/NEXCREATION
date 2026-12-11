package com.example.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.local.entity.ChatConversationEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ChatDao {
    @Query("SELECT * FROM chat_conversations WHERE userId = :userId ORDER BY updatedAt DESC")
    fun getConversationsForUser(userId: Long): Flow<List<ChatConversationEntity>>

    @Query("SELECT * FROM chat_conversations WHERE userId = :userId AND mode = :mode ORDER BY updatedAt DESC")
    fun getConversationsByMode(userId: Long, mode: String): Flow<List<ChatConversationEntity>>

    @Query("SELECT * FROM chat_conversations WHERE userId = :userId AND subject = :subject ORDER BY updatedAt DESC")
    fun getConversationsBySubject(userId: Long, subject: String): Flow<List<ChatConversationEntity>>

    @Query("SELECT * FROM chat_conversations WHERE userId = :userId AND isFavorite = 1 ORDER BY updatedAt DESC")
    fun getFavoriteConversationsForUser(userId: Long): Flow<List<ChatConversationEntity>>

    @Query("SELECT * FROM chat_conversations WHERE id = :conversationId AND userId = :userId LIMIT 1")
    suspend fun getConversationById(conversationId: Long, userId: Long): ChatConversationEntity?

    @Query("SELECT * FROM chat_conversations WHERE userId = :userId AND title LIKE '%' || :query || '%' ORDER BY updatedAt DESC")
    fun searchConversations(userId: Long, query: String): Flow<List<ChatConversationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertConversation(conversation: ChatConversationEntity): Long

    @Update
    suspend fun updateConversation(conversation: ChatConversationEntity)

    @Query("UPDATE chat_conversations SET isFavorite = :isFavorite WHERE id = :conversationId AND userId = :userId")
    suspend fun toggleFavorite(conversationId: Long, userId: Long, isFavorite: Boolean)

    @Query("UPDATE chat_conversations SET title = :newTitle, updatedAt = :updatedAt WHERE id = :conversationId AND userId = :userId")
    suspend fun updateTitle(conversationId: Long, userId: Long, newTitle: String, updatedAt: Long = System.currentTimeMillis())

    @Query("UPDATE chat_conversations SET mode = :mode, updatedAt = :updatedAt WHERE id = :conversationId AND userId = :userId")
    suspend fun updateMode(conversationId: Long, userId: Long, mode: String, updatedAt: Long = System.currentTimeMillis())

    @Query("DELETE FROM chat_conversations WHERE id = :conversationId AND userId = :userId")
    suspend fun deleteConversation(conversationId: Long, userId: Long)

    @Query("DELETE FROM chat_messages WHERE conversationId = :conversationId")
    suspend fun deleteMessagesForConversation(conversationId: Long)

    @Query("SELECT COUNT(*) FROM chat_conversations WHERE userId = :userId")
    fun getConversationCount(userId: Long): Flow<Int>

    @Query("SELECT COUNT(*) FROM chat_conversations")
    fun getTotalConversationCount(): Flow<Int>
}
