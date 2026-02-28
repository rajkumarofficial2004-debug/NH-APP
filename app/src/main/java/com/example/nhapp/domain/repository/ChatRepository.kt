package com.example.nhapp.domain.repository

import com.example.nhapp.domain.model.Chat
import com.example.nhapp.domain.model.Message
import kotlinx.coroutines.flow.Flow

interface ChatRepository {
    suspend fun fetchChats(): Result<List<Chat>>
    fun getMessages(chatId: String): Flow<List<Message>>
    suspend fun sendMessage(chatId: String, content: String): Result<Unit>
    suspend fun createChat(userIds: List<String>): Result<String>
}
