package com.example.nhapp.presentation.chatlist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.nhapp.domain.model.Chat
import com.example.nhapp.domain.repository.ChatRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface ChatListUiState {
    data object Loading : ChatListUiState
    data class Success(val chats: List<Chat>) : ChatListUiState
    data class Error(val message: String) : ChatListUiState
}

@HiltViewModel
class ChatListViewModel @Inject constructor(
    private val repository: ChatRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<ChatListUiState>(ChatListUiState.Loading)
    val uiState: StateFlow<ChatListUiState> = _uiState.asStateFlow()

    init {
        fetchChats()
    }

    fun fetchChats() {
        _uiState.update { ChatListUiState.Loading }
        viewModelScope.launch {
            repository.fetchChats().fold(
                onSuccess = { chats -> _uiState.update { ChatListUiState.Success(chats) } },
                onFailure = { err -> _uiState.update { ChatListUiState.Error(err.message ?: "Failed to fetch chats") } }
            )
        }
    }
}
