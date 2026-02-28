package com.example.nhapp.presentation.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.nhapp.data.local.UserPreferencesRepository
import com.example.nhapp.domain.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface AuthUiState {
    data object Idle : AuthUiState
    data object Loading : AuthUiState
    data object OtpSent : AuthUiState
    data object Success : AuthUiState
    data class Error(val message: String) : AuthUiState
}

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val userPreferences: UserPreferencesRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<AuthUiState>(AuthUiState.Idle)
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    private var currentEmail: String = ""

    val isLoggedIn = userPreferences.isLoggedIn

    fun sendOtp(email: String) {
        if (email.isBlank()) return
        currentEmail = email
        _uiState.update { AuthUiState.Loading }
        viewModelScope.launch {
            authRepository.sendOtp(email).fold(
                onSuccess = { _uiState.update { AuthUiState.OtpSent } },
                onFailure = { err -> _uiState.update { AuthUiState.Error(err.message ?: "Failed to send OTP") } }
            )
        }
    }

    fun verifyOtp(otp: String) {
        if (otp.isBlank()) return
        _uiState.update { AuthUiState.Loading }
        viewModelScope.launch {
            authRepository.verifyOtp(currentEmail, otp).fold(
                onSuccess = { _uiState.update { AuthUiState.Success } },
                onFailure = { err -> _uiState.update { AuthUiState.Error(err.message ?: "Invalid OTP") } }
            )
        }
    }

    fun updateProfile(name: String) {
        viewModelScope.launch {
            authRepository.updateProfile(name, null)
        }
    }
}
