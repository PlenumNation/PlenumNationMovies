package com.plenumnation.wala.service

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import com.plenumnation.wala.R
import com.plenumnation.wala.data.PlenumUserRepository
import com.plenumnation.wala.model.AppNotification
import com.plenumnation.wala.model.NotificationTarget

class PlenumMessagingService : FirebaseMessagingService() {

    override fun onMessageReceived(message: RemoteMessage) {
        super.onMessageReceived(message)
        val title = message.notification?.title ?: message.data["title"] ?: "Plenum Nation"
        val body = message.notification?.body ?: message.data["body"] ?: "New update available"
        val mediaId = message.data["mediaId"] ?: ""
        val notif = AppNotification(
            id = "fcm_${System.currentTimeMillis()}",
            title = title,
            message = body,
            target = NotificationTarget.ALL,
            mediaId = mediaId,
            isRead = false,
            createdAt = System.currentTimeMillis()
        )
        val repo = PlenumUserRepository(applicationContext)
        val updated = listOf(notif) + repo.loadNotifications()
        repo.saveNotifications(updated.distinctBy { it.id })
        showSystemNotification(title, body)
    }

    override fun onNewToken(token: String) {
        super.onNewToken(token)
    }

    private fun showSystemNotification(title: String, body: String) {
        val manager = getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
        val channelId = getString(R.string.fcm_channel_id)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                getString(R.string.fcm_channel_name),
                NotificationManager.IMPORTANCE_DEFAULT
            )
            manager.createNotificationChannel(channel)
        }
        val notification = NotificationCompat.Builder(this, channelId)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(title)
            .setContentText(body)
            .setAutoCancel(true)
            .build()
        manager.notify(System.currentTimeMillis().toInt(), notification)
    }
}
