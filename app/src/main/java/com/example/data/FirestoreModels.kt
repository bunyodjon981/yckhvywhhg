package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class UserProfileDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val username: String = "",
    val displayName: String = "",
    val email: String = "",
    val photoUrl: String? = null,
    val planLabel: String = "free",
    val unlockedModels: List<String> = listOf("alder-spark"),
    val role: String = "user",
    val responseStyle: String = "NORMAL",
    val extendedThinking: Boolean = false,
    val notificationsEnabled: Boolean = true,
    val customInstructions: String = "",
    val totalMessages: Long = 0L,
    val accountActive: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun hasAdminAccess(): Boolean = role == "admin"
    fun isModelUnlocked(modelId: String): Boolean =
        modelId == "alder-spark" || unlockedModels.contains(modelId)
}

@Keep
@IgnoreExtraProperties
data class ProjectDoc(
    @DocumentId val id: String = "",
    val name: String = "",
    val description: String = "",
    val instructions: String = "",
    val colorIndex: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ConversationDoc(
    @DocumentId val id: String = "",
    val title: String = "Yangi suhbat",
    val modelId: String = "alder-spark",
    val projectId: String? = null,
    val pinned: Boolean = false,
    val messageCount: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class MessageDoc(
    @DocumentId val id: String = "",
    val role: String = "user",
    val content: String = "",
    val modelName: String = "",
    val imagePath: String? = null,
    val feedback: Long = 0L,
    val errorFlag: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class NotificationDoc(
    @DocumentId val id: String = "",
    val title: String = "",
    val body: String = "",
    val kind: String = "system",
    val readFlag: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ModelRequestDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val userEmail: String = "",
    val userDisplayName: String = "",
    val modelId: String = "alder-pulse",
    val modelName: String = "Alder Pulse",
    val note: String = "",
    val status: String = "pending",
    val adminReply: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AnnouncementDoc(
    @DocumentId val id: String = "",
    val title: String = "",
    val body: String = "",
    val kind: String = "info",
    val authorEmail: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)
