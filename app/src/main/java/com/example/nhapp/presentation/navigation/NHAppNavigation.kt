package com.example.nhapp.presentation.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.nhapp.presentation.auth.AuthScreen
import com.example.nhapp.presentation.auth.AuthViewModel
import com.example.nhapp.presentation.chat.ChatScreen
import com.example.nhapp.presentation.chatlist.ChatListScreen
import com.example.nhapp.presentation.profile.ProfileSetupScreen

@Composable
fun NHAppNavigation(
    navController: NavHostController = rememberNavController(),
    authViewModel: AuthViewModel = hiltViewModel()
) {
    val isLoggedIn by authViewModel.isLoggedIn.collectAsStateWithLifecycle(initialValue = null)

    when (isLoggedIn) {
        null -> {
            // Loading state while checking DataStore
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        }
        else -> {
            val startDestination = if (isLoggedIn == true) Screen.ChatList.route else Screen.Auth.route

            NavHost(
                navController = navController,
                startDestination = startDestination
            ) {
                
                // Authentication Flow
                composable(Screen.Auth.route) {
                    AuthScreen(
                        onAuthSuccess = {
                            navController.navigate(Screen.ProfileSetup.route) {
                                popUpTo(Screen.Auth.route) { inclusive = true }
                            }
                        }
                    )
                }
                
                // Profile Setup Flow
                composable(Screen.ProfileSetup.route) {
                    ProfileSetupScreen(
                        onProfileComplete = {
                            navController.navigate(Screen.ChatList.route) {
                                popUpTo(Screen.ProfileSetup.route) { inclusive = true }
                            }
                        }
                    )
                }

                // Chat List Flow
                composable(Screen.ChatList.route) {
                    ChatListScreen(
                        onChatClick = { chatId ->
                            navController.navigate(Screen.Chat.createRoute(chatId))
                        }
                    )
                }

                // Individual Chat View Flow
                composable(
                    route = Screen.Chat.route,
                    arguments = listOf(navArgument("chatId") { type = NavType.StringType })
                ) {
                    ChatScreen()
                }
            }
        }
    }
}
