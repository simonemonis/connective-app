package com.example.connective.services

import android.app.*
import android.content.Intent
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.example.connective.R

class MyForegroundService : Service() {

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        // Start foreground service immediately
        startForeground(NOTIFICATION_ID, createNotification())

        // Perform your background task here (use a separate thread if needed)

        return START_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? {
        return null
    }

    private fun createNotification(): Notification {
        val channelId = "my_foreground_service_channel"
        val channelName = "Foreground Service"

        val notificationManager = getSystemService(NotificationManager::class.java)

        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                channelName,
                NotificationManager.IMPORTANCE_LOW
            )
            notificationManager?.createNotificationChannel(channel)
        }

        return NotificationCompat.Builder(this, channelId)
            .setContentTitle("My App Service")
            .setContentText("Service is running...")
            .setSmallIcon(R.drawable.ic_notifications_black_24dp) // Ensure this exists
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()
    }



    companion object {
        private const val NOTIFICATION_ID = 1
    }
}
