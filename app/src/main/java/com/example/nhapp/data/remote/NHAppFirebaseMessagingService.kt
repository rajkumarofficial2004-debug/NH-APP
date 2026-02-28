package com.example.nhapp.data.remote

import android.util.Log
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.gotrue.auth
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject

class NHAppFirebaseMessagingService : FirebaseMessagingService() {

    @Inject
    lateinit var supabase: SupabaseClient

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        Log.d("FCM", "New Token received: $token")
        
        // This won't work perfectly until dagger injection is established in Service Context
        // Need to set up injection logic or update token upon next Login
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val userId = supabase.auth.currentUserOrNull()?.id ?: return@launch
                val tokenData = mapOf(
                    "user_id" to userId,
                    "token" to token
                )
                supabase.postgrest["fcm_tokens"].upsert(tokenData)
            } catch (e: Exception) {
                Log.e("FCM", "Failed to upload token", e)
            }
        }
    }

    override fun onMessageReceived(message: RemoteMessage) {
        super.onMessageReceived(message)
        Log.d("FCM", "Message received from: ${message.from}")

        val title = message.notification?.title ?: "New Message"
        val body = message.notification?.body ?: ""

        // TODO: Build native local Android notification here using Android NotificationCompat
        // e.x: sendNotification(title, body)
    }
}
