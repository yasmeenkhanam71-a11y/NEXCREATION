package com.example.data.repository

import com.example.data.local.dao.ChatDao
import com.example.data.local.dao.MessageDao
import com.example.data.local.entity.ChatConversationEntity
import com.example.data.local.entity.ChatMessageEntity
import kotlinx.coroutines.flow.Flow

class ChatRepository(
    private val chatDao: ChatDao,
    private val messageDao: MessageDao
) {

    fun getConversations(userId: Long): Flow<List<ChatConversationEntity>> {
        return chatDao.getConversationsForUser(userId)
    }

    fun getFavoriteConversations(userId: Long): Flow<List<ChatConversationEntity>> {
        return chatDao.getFavoriteConversationsForUser(userId)
    }

    fun searchConversations(userId: Long, query: String): Flow<List<ChatConversationEntity>> {
        return chatDao.searchConversations(userId, query)
    }

    fun getConversationsByMode(userId: Long, mode: String): Flow<List<ChatConversationEntity>> {
        return chatDao.getConversationsByMode(userId, mode)
    }

    fun getConversationsBySubject(userId: Long, subject: String): Flow<List<ChatConversationEntity>> {
        return chatDao.getConversationsBySubject(userId, subject)
    }

    fun getImagePrompts(conversationId: Long): Flow<List<ChatMessageEntity>> {
        return messageDao.getImagePromptsForConversation(conversationId)
    }

    fun searchMessages(conversationId: Long, query: String): Flow<List<ChatMessageEntity>> {
        return messageDao.searchMessagesInConversation(conversationId, query)
    }

    suspend fun getConversation(conversationId: Long, userId: Long): ChatConversationEntity? {
        return chatDao.getConversationById(conversationId, userId)
    }

    suspend fun createConversation(
        userId: Long,
        title: String,
        mode: String = "CHAT",
        subject: String = "General"
    ): Long {
        val conv = ChatConversationEntity(
            userId = userId,
            title = title.ifBlank { "New Conversation" },
            mode = mode,
            subject = subject,
            isFavorite = false,
            createdAt = System.currentTimeMillis(),
            updatedAt = System.currentTimeMillis()
        )
        return chatDao.insertConversation(conv)
    }

    fun getMessages(conversationId: Long): Flow<List<ChatMessageEntity>> {
        return messageDao.getMessagesForConversation(conversationId)
    }

    suspend fun getMessagesSync(conversationId: Long): List<ChatMessageEntity> {
        return messageDao.getMessagesForConversationSync(conversationId)
    }

    suspend fun addMessage(message: ChatMessageEntity): Long {
        val id = messageDao.insertMessage(message)
        // Update conversation timestamp
        // we can fetch conversation and update its updatedAt timestamp
        return id
    }

    suspend fun updateMessage(message: ChatMessageEntity) {
        messageDao.updateMessage(message)
    }

    suspend fun deleteMessage(messageId: Long) {
        messageDao.deleteMessage(messageId)
    }

    suspend fun deleteMessagesFrom(conversationId: Long, messageId: Long) {
        messageDao.deleteMessagesFromId(conversationId, messageId)
    }

    suspend fun toggleFavorite(conversationId: Long, userId: Long, isFavorite: Boolean) {
        chatDao.toggleFavorite(conversationId, userId, isFavorite)
    }

    suspend fun updateConversationTitle(conversationId: Long, userId: Long, newTitle: String) {
        chatDao.updateTitle(conversationId, userId, newTitle, System.currentTimeMillis())
    }

    suspend fun updateConversationMode(conversationId: Long, userId: Long, mode: String) {
        chatDao.updateMode(conversationId, userId, mode, System.currentTimeMillis())
    }

    suspend fun clearConversationMessages(conversationId: Long) {
        chatDao.deleteMessagesForConversation(conversationId)
    }

    suspend fun deleteConversation(conversationId: Long, userId: Long) {
        chatDao.deleteMessagesForConversation(conversationId)
        chatDao.deleteConversation(conversationId, userId)
    }

    fun getConversationCount(userId: Long): Flow<Int> {
        return chatDao.getConversationCount(userId)
    }

    suspend fun getAllMessages(): List<ChatMessageEntity> {
        return messageDao.getAllMessages()
    }
}
