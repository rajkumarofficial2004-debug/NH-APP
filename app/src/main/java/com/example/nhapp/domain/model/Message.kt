package com.example.nhapp.domain.model

import java.time.Instant

data class Message(
    val id: String,
    val chatId: String,
    val senderId: String,
    val content: String,
    val createdAt: Instant,
    val readAt: Instant?
)
