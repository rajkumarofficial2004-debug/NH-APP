package com.example.nhapp.domain.repository

interface AuthRepository {
    suspend fun sendOtp(email: String): Result<Unit>
    suspend fun verifyOtp(email: String, otp: String): Result<Unit>
    suspend fun signOut(): Result<Unit>
    suspend fun updateProfile(name: String, avatarUrl: String?): Result<Unit>
}
