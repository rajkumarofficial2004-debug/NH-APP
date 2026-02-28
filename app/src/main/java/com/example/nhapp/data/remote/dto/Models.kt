package com.example.nhapp.data.remote.dto

import com.example.nhapp.domain.model.Message
import com.example.nhapp.domain.model.User
import com.example.nhapp.domain.model.Chat
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import java.time.Instant

@Serializable
data class MessageDto(
    @SerialName("id") val id: String? = null,
    @SerialName("chat_id") val chatId: String,
    @SerialName("sender_id") val senderId: String,
    @SerialName("content") val content: String,
    @SerialName("created_at") val createdAt: String? = null,
    @SerialName("read_at") val readAt: String? = null
) {
    fun toDomain() = Message(
        id = id ?: "",
        chatId = chatId,
        senderId = senderId,
        content = content,
        createdAt = createdAt?.let { Instant.parse(it) } ?: Instant.now(),
        readAt = readAt?.let { Instant.parse(it) }
    )
}

@Serializable
data class UserDto(
    @SerialName("id") val id: String,
    @SerialName("name") val name: String,
    @SerialName("avatar_url") val avatarUrl: String? = null,
    @SerialName("is_online") val isOnline: Boolean = false,
    @SerialName("created_at") val createdAt: String? = null
) {
    fun toDomain() = User(
        id = id,
        name = name,
        avatarUrl = avatarUrl,
        isOnline = isOnline,
        createdAt = createdAt?.let { Instant.parse(it) } ?: Instant.now()
    )
}

@Serializable
data class ChatDto(
    @SerialName("id") val id: String? = null,
    @SerialName("created_at") val createdAt: String? = null
) {
    fun toDomain() = Chat(
        id = id ?: "",
        createdAt = createdAt?.let { Instant.parse(it) } ?: Instant.now()
    )
}

@Serializable
data class ChatMemberDto(
    @SerialName("chat_id") val chatId: String,
    @SerialName("user_id") val userId: String
)
