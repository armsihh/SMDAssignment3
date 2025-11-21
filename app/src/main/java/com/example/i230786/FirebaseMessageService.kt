package com.example.i230786

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Intent
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import com.android.volley.toolbox.StringRequest
import com.android.volley.Request
import com.android.volley.toolbox.Volley

class FirebaseMessageService : FirebaseMessagingService() {

    override fun onNewToken(token: String) {
        super.onNewToken(token)

        Log.d("FCM", "New token generated: $token")

        val userId = SessionManager.getUserId()

        if (userId == 0) return

        val url = "http://192.168.10.9/smdass3/save_fcm_token.php"

        val request = object : StringRequest(
            Request.Method.POST,
            url,
            { Log.d("FCM", "Token saved on server") },
            { Log.e("FCM", "Token save error: ${it.message}") }
        ) {
            override fun getParams(): MutableMap<String, String> {
                return hashMapOf(
                    "user_id" to userId.toString(),
                    "fcm_token" to token
                )
            }
        }

        Volley.newRequestQueue(this).add(request)
    }

    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        super.onMessageReceived(remoteMessage)

        val type = remoteMessage.data["type"] ?: "message"
        val title = remoteMessage.data["title"] ?: "New Message"
        val body = remoteMessage.data["message"] ?: ""

        when (type) {
            "new_message" -> showNotification(title, body, "chat_notifications")
            "screenshot" -> showNotification(title, body, "screenshot_notifications")
            else -> showNotification(title, body, "chat_notifications")
        }
    }

    private fun showNotification(title: String, body: String, channelId: String) {

        val intent = Intent(this, chat::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP

        val pendingIntent = PendingIntent.getActivity(
            this,
            System.currentTimeMillis().toInt(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        createNotificationChannel(channelId, "Chat Alerts")

        val notification = NotificationCompat.Builder(this, channelId)
            .setSmallIcon(R.drawable.hangupicon)
            .setContentTitle(title)
            .setContentText(body)
            .setAutoCancel(true)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setContentIntent(pendingIntent)
            .build()

        val manager = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
        manager.notify(System.currentTimeMillis().toInt(), notification)
    }

    private fun createNotificationChannel(id: String, name: String) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(id, name, NotificationManager.IMPORTANCE_HIGH)
            val manager = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(channel)
        }
    }
}
