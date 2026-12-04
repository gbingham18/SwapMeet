package com.grantbingham.swapmeet

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import com.grantbingham.swapmeet.data.AuthState
import com.grantbingham.swapmeet.data.UserSession
import com.grantbingham.swapmeet.ui.AuthGate
import com.grantbingham.swapmeet.ui.theme.SwapMeetTheme
import com.google.firebase.messaging.FirebaseMessaging

class MainActivity : ComponentActivity() {

    private val notificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { _ -> }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        createNotificationChannel()
        requestNotificationPermission()
        registerFcmToken()
        setContent {
            SwapMeetTheme {
                AuthGate()
            }
        }
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                SwapMeetMessagingService.CHANNEL_ID,
                "Trade Updates",
                NotificationManager.IMPORTANCE_HIGH,
            ).apply {
                description = "Notifications for trade offers, responses, and messages"
            }
            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }
    }

    private fun requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(
                    this, Manifest.permission.POST_NOTIFICATIONS,
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    private fun registerFcmToken() {
        FirebaseMessaging.getInstance().token.addOnSuccessListener { token ->
            if (UserSession.currentUserId.isNotEmpty()) {
                UserSession.updateFcmToken(token)
            } else {
                UserSession.authState.value.let { state ->
                    if (state is AuthState.Loading) {
                        pendingFcmToken = token
                    }
                }
            }
        }
    }

    companion object {
        var pendingFcmToken: String? = null
    }
}
