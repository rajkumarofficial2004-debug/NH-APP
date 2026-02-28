package com.example.nhapp.data.repository

import com.example.nhapp.data.remote.dto.ChatDto
import com.example.nhapp.data.remote.dto.MessageDto
import com.example.nhapp.domain.model.Chat
import com.example.nhapp.domain.model.Message
import com.example.nhapp.domain.repository.ChatRepository
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.gotrue.auth
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.realtime.PostgresAction
import io.github.jan.supabase.realtime.createChannel
import io.github.jan.supabase.realtime.postgresChangeFlow
import io.github.jan.supabase.realtime.realtime
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import javax.inject.Inject

class ChatRepositoryImpl @Inject constructor(
    private val supabase: SupabaseClient
) : ChatRepository {

    override suspend fun fetchChats(): Result<List<Chat>> {
        return try {
            val userId = supabase.auth.currentUserOrNull()?.id ?: throw Exception("Unauthorized")
            // Query chat_members for user's chats
            val chatIds = supabase.postgrest["chat_members"]
                .select { filter { eq("user_id", userId) } }
                .decodeList<Map<String, String>>()
                .mapNotNull { it["chat_id"] }
            
            if (chatIds.isEmpty()) return Result.success(emptyList())

            val chatsDto = supabase.postgrest["chats"]
                .select { filter { isIn("id", chatIds) } }
                .decodeList<ChatDto>()

            Result.success(chatsDto.map { it.toDomain() })
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override fun getMessages(chatId: String): Flow<List<Message>> = callbackFlow {
        // Initial fetch
        try {
            val initialMessages = supabase.postgrest["messages"]
                .select { 
                    filter { eq("chat_id", chatId) }
                    order("created_at", io.github.jan.supabase.postgrest.query.Order.DESCENDING)
                }
                .decodeList<MessageDto>()
                .map { it.toDomain() }
            send(initialMessages)
        } catch (e: Exception) {
            close(e)
            return@callbackFlow
        }

        // Realtime subscription
        val channel = supabase.realtime.createChannel("public:messages:$chatId")
        
        val subscription = channel.postgresChangeFlow<PostgresAction.Insert>(schema = "public") {
            table = "messages"
            filter = "chat_id=eq.$chatId"
        }.onEach { action ->
            // Re-fetch all to maintain sort order simply (MVP)
            val messages = supabase.postgrest["messages"]
                .select { 
                    filter { eq("chat_id", chatId) }
                    order("created_at", io.github.jan.supabase.postgrest.query.Order.DESCENDING)
                }
                .decodeList<MessageDto>()
                .map { it.toDomain() }
            send(messages)
        }.launchIn(this)

        supabase.realtime.connect()
        channel.subscribe()

        awaitClose {
            channel.unsubscribe()
        }
    }

    override suspend fun sendMessage(chatId: String, content: String): Result<Unit> {
        return try {
            val userId = supabase.auth.currentUserOrNull()?.id ?: throw Exception("Unauthorized")
            val insertDto = MessageDto(
                chatId = chatId,
                senderId = userId,
                content = content
            )
            supabase.postgrest["messages"].insert(insertDto)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun createChat(userIds: List<String>): Result<String> {
        return try {
            val chatDto = supabase.postgrest["chats"].insert(emptyMap<String,String>()) {
                select()
            }.decodeSingle<ChatDto>()
            
            val chatId = chatDto.id ?: throw Exception("Failed to get chat ID")
            
            val members = userIds.map { mapOf("chat_id" to chatId, "user_id" to it) }
            supabase.postgrest["chat_members"].insert(members)
            
            Result.success(chatId)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
