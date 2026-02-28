package com.example.nhapp.data.repository

import com.example.nhapp.data.local.UserPreferencesRepository
import com.example.nhapp.domain.repository.AuthRepository
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.gotrue.auth
import io.github.jan.supabase.gotrue.providers.builtin.OTP
import io.github.jan.supabase.postgrest.postgrest
import javax.inject.Inject

class AuthRepositoryImpl @Inject constructor(
    private val supabase: SupabaseClient,
    private val userPrefs: UserPreferencesRepository
) : AuthRepository {

    override suspend fun sendOtp(email: String): Result<Unit> {
        return try {
            supabase.auth.signInWith(OTP) {
                this.email = email
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun verifyOtp(email: String, otp: String): Result<Unit> {
        return try {
            supabase.auth.verifyEmailOtp(
                type = io.github.jan.supabase.gotrue.OtpType.Email.MAGIC_LINK,
                email = email,
                token = otp
            )
            // Retrieve user id and save session
            val userId = supabase.auth.currentUserOrNull()?.id
                ?: throw Exception("User ID not found after login")
            
            userPrefs.saveUserSession(userId)
            
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun signOut(): Result<Unit> {
        return try {
            supabase.auth.signOut()
            userPrefs.clearSession()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun updateProfile(name: String, avatarUrl: String?): Result<Unit> {
        return try {
            val userId = supabase.auth.currentUserOrNull()?.id ?: throw Exception("Unauthorized")
            val profileData = mapOf("name" to name, "avatar_url" to avatarUrl)
            
            supabase.postgrest["users"].update(profileData) {
                filter { eq("id", userId) }
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
