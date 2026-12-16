package com.example.domain.services

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.domain.model.NotificationSettings
import java.util.Calendar

object NotificationScheduler {

    const val CHANNEL_PRAYERS = "khutwati_prayers_channel"
    const val CHANNEL_TASKS = "khutwati_tasks_channel"

    fun ensureChannels(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val prayersChannel = NotificationChannel(
                CHANNEL_PRAYERS,
                "Prayer & Suhoor Reminders",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Prayer times, Suhoor, and Iftar reminders"
            }
            val tasksChannel = NotificationChannel(
                CHANNEL_TASKS,
                "Quran, Adhkar & Tasks",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Daily Ramadan schedule, Quran, and Adhkar reminders"
            }
            nm.createNotificationChannel(prayersChannel)
            nm.createNotificationChannel(tasksChannel)
        }
    }

    fun isInQuietHours(settings: NotificationSettings, hourOfDay: Int = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)): Boolean {
        val start = settings.quietStartHour.toInt()
        val end = settings.quietEndHour.toInt()
        return if (start <= end) {
            hourOfDay in start..end
        } else {
            hourOfDay >= start || hourOfDay <= end
        }
    }

    fun sendInstantTestReminder(
        context: Context,
        settings: NotificationSettings,
        title: String,
        body: String,
        isPrayer: Boolean = false
    ): Boolean {
        ensureChannels(context)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) return false
        }
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pending = PendingIntent.getActivity(
            context,
            1001,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val channelId = if (isPrayer) CHANNEL_PRAYERS else CHANNEL_TASKS
        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(body)
            .setAutoCancel(true)
            .setContentIntent(pending)
            .setPriority(if (isPrayer) NotificationCompat.PRIORITY_HIGH else NotificationCompat.PRIORITY_DEFAULT)
            .build()

        NotificationManagerCompat.from(context).notify((System.currentTimeMillis() % 10000).toInt(), notification)
        return true
    }
}
