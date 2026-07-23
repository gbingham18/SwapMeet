package com.grantbingham.swapmeet

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.grantbingham.swapmeet.data.UserSession
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage

class SwapMeetMessagingService : FirebaseMessagingService() {

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        if (UserSession.currentUserId.isNotEmpty()) {
            UserSession.updateFcmToken(token)
        }
    }

    override fun onMessageReceived(message: RemoteMessage) {
        super.onMessageReceived(message)

        val title = message.notification?.title
            ?: message.data["title"]
            ?: "SwapMeet"
        val body = message.notification?.body
            ?: message.data["body"]
            ?: return

        // Drop pushes intended for a different account than the one signed in on
        // this device. Only suppress when we can positively identify a mismatch —
        // if no user is loaded (app killed/backgrounded), fall through and show it.
        val recipientId = message.data["recipientId"]
        val currentUserId = UserSession.currentUserId
        if (recipientId != null && currentUserId.isNotEmpty() && recipientId != currentUserId) {
            return
        }

        val type = message.data["type"]
        val targetId = message.data["targetId"]

        showNotification(title, body, type, targetId)
    }

    private fun showNotification(
        title: String,
        body: String,
        type: String?,
        targetId: String?,
    ) {
        val manager = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
        ensureChannel(manager)

        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            if (type != null && targetId != null) {
                putExtra("notification_type", type)
                putExtra("notification_target_id", targetId)
            }
        }

        val pendingIntent = PendingIntent.getActivity(
            this,
            System.currentTimeMillis().toInt(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(title)
            .setContentText(body)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .build()

        manager.notify(System.currentTimeMillis().toInt(), notification)
    }

    private fun ensureChannel(manager: NotificationManager) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Trade Updates",
                NotificationManager.IMPORTANCE_HIGH,
            ).apply {
                description = "Notifications for trade offers, responses, and messages"
            }
            manager.createNotificationChannel(channel)
        }
    }

    companion object {
        const val CHANNEL_ID = "swapmeet_trades"
    }
}
