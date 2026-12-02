package com.example.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "usage_stats")
data class UsageStatEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: Long,
    val timestamp: Long = System.currentTimeMillis(),
    val actionType: String, // "CHAT", "VISION", "AGENT", "STUDY"
    val subject: String = "",
    val promptTokensEstimate: Int = 0,
    val responseTokensEstimate: Int = 0,
    val isSuccess: Boolean = true
)
