package com.example.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "chat_conversations",
    indices = [
        Index(value = ["userId"]),
        Index(value = ["userId", "updatedAt"]),
        Index(value = ["userId", "isFavorite"])
    ]
)
data class ChatConversationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: Long,
    val title: String,
    val mode: String = "CHAT", // "CHAT", "STUDY", "AGENT"
    val subject: String = "General", // English, Hindi, Kannada, Mathematics, Science, Social Science, Arabic
    val isFavorite: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)
