package com.example.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "chat_messages",
    indices = [
        Index(value = ["conversationId"]),
        Index(value = ["conversationId", "timestamp"])
    ]
)
data class ChatMessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val conversationId: Long,
    val role: String, // "user", "model", "system"
    val content: String, // Text prompt or AI response
    val imageBase64: String? = null, // Multimodal Image Prompt (Base64 JPEG/PNG)
    val fileName: String? = null, // Optional attachment filename
    val isAgentPlan: Boolean = false,
    val agentSteps: String? = null, // JSON or formatted text of agent steps
    val status: String = "SUCCESS", // "SENDING", "SUCCESS", "ERROR"
    val timestamp: Long = System.currentTimeMillis()
)
