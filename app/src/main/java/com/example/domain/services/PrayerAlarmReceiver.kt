package com.example.domain.services

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class PrayerAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val title = intent.getStringExtra(EXTRA_TITLE) ?: return
        val body = intent.getStringExtra(EXTRA_BODY) ?: ""
        val isPrayer = intent.getBooleanExtra(EXTRA_IS_PRAYER, false)
        val notifId = intent.getIntExtra(EXTRA_NOTIF_ID, 2001)

        NotificationScheduler.showRichNotification(
            context = context,
            title = title,
            body = body,
            isPrayer = isPrayer,
            notificationId = notifId
        )
    }

    companion object {
        const val EXTRA_TITLE = "extra_title"
        const val EXTRA_BODY = "extra_body"
        const val EXTRA_IS_PRAYER = "extra_is_prayer"
        const val EXTRA_NOTIF_ID = "extra_notif_id"
    }
}
