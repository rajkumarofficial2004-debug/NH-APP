package com.example.nhapp.domain.model

import java.time.Instant

data class Chat(
    val id: String,
    val createdAt: Instant,
    val participants: List<User> = emptyList(),
    val messages: List<Message> = emptyList()
)
