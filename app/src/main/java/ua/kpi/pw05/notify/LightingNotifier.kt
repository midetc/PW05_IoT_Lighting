package ua.kpi.pw05.notify

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import ua.kpi.pw05.MainActivity
import ua.kpi.pw05.R

class LightingNotifier(private val context: Context) {
    companion object {
        const val CHANNEL_ALERTS = "iot_lighting_alerts"
        const val CHANNEL_PUSH = "iot_lighting_push"
        private var nextId = 100
    }

    init {
        createChannels()
    }

    private fun createChannels() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = context.getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(
            NotificationChannel(
                CHANNEL_ALERTS,
                "Sensor threshold alerts",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Local alerts when lighting sensors exceed thresholds"
            }
        )
        manager.createNotificationChannel(
            NotificationChannel(
                CHANNEL_PUSH,
                "Simulated push messages",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Demo channel for push-style lighting updates"
            }
        )
    }

    fun showLocalAlert(title: String, body: String) {
        post(CHANNEL_ALERTS, title, body, R.drawable.ic_stat_notify)
    }

    fun showPushStyle(title: String, body: String) {
        post(CHANNEL_PUSH, title, body, R.drawable.ic_stat_notify)
    }

    private fun post(channel: String, title: String, body: String, icon: Int) {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        val pending = PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val notification = NotificationCompat.Builder(context, channel)
            .setSmallIcon(icon)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pending)
            .build()
        try {
            NotificationManagerCompat.from(context).notify(nextId++, notification)
        } catch (_: SecurityException) {
        }
    }
}
