package com.example.data.repository

import android.util.Log
import com.example.data.local.entity.ChatConversationEntity
import com.example.data.local.entity.ChatMessageEntity
import com.example.data.local.entity.UserEntity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

data class CreationItem(
    val id: String = "",
    val userId: Long = 0,
    val type: String = "", // "MUSIC", "VIDEO", "IMAGE", "TRANSCRIPT"
    val title: String = "",
    val prompt: String = "",
    val model: String = "",
    val metadata: Map<String, String> = emptyMap(),
    val dataUrl: String = "",
    val timestamp: Long = System.currentTimeMillis()
)

class FirebaseSyncRepository {

    private val auth: FirebaseAuth by lazy { FirebaseAuth.getInstance() }
    private val firestore: FirebaseFirestore by lazy { FirebaseFirestore.getInstance() }

    val currentFirebaseUser: FirebaseUser?
        get() = try { auth.currentUser } catch (e: Exception) { null }

    suspend fun syncUserToFirestore(user: UserEntity) = withContext(Dispatchers.IO) {
        try {
            val userMap = hashMapOf(
                "id" to user.id,
                "email" to user.email,
                "name" to user.name,
                "phone" to user.phone,
                "role" to user.role,
                "preferredSubject" to user.preferredSubject,
                "studyLevel" to user.studyLevel,
                "darkMode" to user.darkMode,
                "voicePitch" to user.voicePitch,
                "voiceSpeed" to user.voiceSpeed,
                "lastSync" to System.currentTimeMillis()
            )
            firestore.collection("users")
                .document(user.email.ifBlank { "user_${user.id}" })
                .set(userMap, SetOptions.merge())
                .await()
        } catch (e: Exception) {
            Log.w("FirebaseSync", "Firestore user sync fallback: ${e.message}")
        }
    }

    suspend fun syncConversationToFirestore(userId: Long, conversation: ChatConversationEntity) = withContext(Dispatchers.IO) {
        try {
            val convMap = hashMapOf(
                "conversationId" to conversation.id,
                "userId" to userId,
                "title" to conversation.title,
                "mode" to conversation.mode,
                "subject" to conversation.subject,
                "createdAt" to conversation.createdAt,
                "updatedAt" to conversation.updatedAt
            )
            firestore.collection("users")
                .document("user_$userId")
                .collection("conversations")
                .document(conversation.id.toString())
                .set(convMap, SetOptions.merge())
                .await()
        } catch (e: Exception) {
            Log.w("FirebaseSync", "Conversation sync skipped in offline/demo mode: ${e.message}")
        }
    }

    suspend fun syncMessageToFirestore(userId: Long, message: ChatMessageEntity) = withContext(Dispatchers.IO) {
        try {
            val msgMap = hashMapOf(
                "messageId" to message.id,
                "conversationId" to message.conversationId,
                "role" to message.role,
                "content" to message.content,
                "timestamp" to message.timestamp,
                "hasImage" to (!message.imageBase64.isNullOrBlank())
            )
            firestore.collection("users")
                .document("user_$userId")
                .collection("conversations")
                .document(message.conversationId.toString())
                .collection("messages")
                .document(message.id.toString())
                .set(msgMap, SetOptions.merge())
                .await()
        } catch (e: Exception) {
            Log.w("FirebaseSync", "Message sync skipped in offline/demo mode: ${e.message}")
        }
    }

    suspend fun saveCreationToFirestore(creation: CreationItem) = withContext(Dispatchers.IO) {
        try {
            val docRef = firestore.collection("users")
                .document("user_${creation.userId}")
                .collection("creations")
                .document(creation.id.ifBlank { "item_${System.currentTimeMillis()}" })
            docRef.set(creation, SetOptions.merge()).await()
        } catch (e: Exception) {
            Log.w("FirebaseSync", "Creation save to Firestore skipped: ${e.message}")
        }
    }

    suspend fun fetchCreationsFromFirestore(userId: Long): List<CreationItem> = withContext(Dispatchers.IO) {
        try {
            val snapshot = firestore.collection("users")
                .document("user_$userId")
                .collection("creations")
                .orderBy("timestamp", com.google.firebase.firestore.Query.Direction.DESCENDING)
                .get()
                .await()
            snapshot.toObjects(CreationItem::class.java)
        } catch (e: Exception) {
            emptyList()
        }
    }
}
