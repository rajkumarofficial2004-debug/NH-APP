package com.example.nhapp.presentation.chat

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.nhapp.domain.model.Message
import com.example.nhapp.domain.repository.ChatRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface ChatUiState {
    data object Loading : ChatUiState
    data class Success(val messages: List<Message>) : ChatUiState
    data class Error(val message: String) : ChatUiState
}

@HiltViewModel
class ChatViewModel @Inject constructor(
    private val repository: ChatRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {
    
    // chatId passed via navigation arguments
    val chatId: String = checkNotNull(savedStateHandle["chatId"])

    val uiState: StateFlow<ChatUiState> = repository.getMessages(chatId)
        .map { ChatUiState.Success(it) }
        .catch { emit(ChatUiState.Error(it.message ?: "Failed to load messages")) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ChatUiState.Loading)

    fun sendMessage(content: String) {
        if (content.isBlank()) return
        viewModelScope.launch {
            repository.sendMessage(chatId, content)
        }
    }
}
