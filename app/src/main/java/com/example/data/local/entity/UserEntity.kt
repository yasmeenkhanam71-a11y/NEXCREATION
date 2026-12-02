package com.example.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val email: String,
    val passwordHash: String,
    val name: String,
    val phone: String = "",
    val avatarUrl: String = "",
    val role: String = "user", // "user" or "admin"
    val isActive: Boolean = true,
    val preferredSubject: String = "General",
    val studyLevel: String = "High School",
    val darkMode: Boolean = false,
    val voicePitch: Float = 1.0f,
    val voiceSpeed: Float = 1.0f,
    val credits: Int = 150,
    val isUnlimited: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)
