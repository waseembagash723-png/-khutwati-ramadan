package com.example.domain.services

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationManagerCompat

/**
 * Handles direct notification action buttons (Stop Adhan / Dismiss)
 * without forcing the user to open the app.
 */
class NotificationActionReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val notifId = intent.getIntExtra(EXTRA_NOTIF_ID, -1)
        when (intent.action) {
            ACTION_STOP_ADHAN -> {
                AdhanAudioPlayer.stop()
                InAppNotificationCenter.dismissIfType(InAppAlertType.ADHAN)
                if (notifId >= 0) {
                    NotificationManagerCompat.from(context).cancel(notifId)
                } else {
                    NotificationManagerCompat.from(context).cancelAll()
                }
            }
            ACTION_DISMISS -> {
                InAppNotificationCenter.dismiss()
                if (notifId >= 0) {
                    NotificationManagerCompat.from(context).cancel(notifId)
                }
            }
        }
    }

    companion object {
        const val ACTION_STOP_ADHAN = "com.example.action.STOP_ADHAN"
        const val ACTION_DISMISS = "com.example.action.DISMISS_NOTIF"
        const val EXTRA_NOTIF_ID = "extra_notif_id"
    }
}
