package com.example.nhapp.domain.model

import java.time.Instant

data class User(
    val id: String,
    val name: String,
    val avatarUrl: String?,
    val isOnline: Boolean,
    val createdAt: Instant
)
