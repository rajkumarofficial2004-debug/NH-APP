package com.example.nhapp.presentation.navigation

sealed class Screen(val route: String) {
    data object Auth : Screen("auth")
    data object ProfileSetup : Screen("profile_setup")
    data object ChatList : Screen("chat_list")
    data object Chat : Screen("chat/{chatId}") {
        fun createRoute(chatId: String) = "chat/$chatId"
    }
}
