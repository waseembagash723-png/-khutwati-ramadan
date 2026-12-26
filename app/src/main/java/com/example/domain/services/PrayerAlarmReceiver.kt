package com.example.domain.services

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.R

class PrayerAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val title = intent.getStringExtra(EXTRA_TITLE) ?: return
        val body = intent.getStringExtra(EXTRA_BODY) ?: ""
        val isPrayer = intent.getBooleanExtra(EXTRA_IS_PRAYER, false)
        val isAdhkar = intent.getBooleanExtra(EXTRA_IS_ADHKAR, !isPrayer)
        val notifId = intent.getIntExtra(EXTRA_NOTIF_ID, 2001)
        val imageRes = intent.getIntExtra(EXTRA_IMAGE_RES, R.drawable.img_bait_al_maqdis)
        val playAdhan = intent.getBooleanExtra(EXTRA_PLAY_ADHAN, false)
        val muezzinId = intent.getStringExtra(EXTRA_MUEZZIN_ID) ?: "madinah_calm"

        if (playAdhan) {
            AdhanAudioPlayer.play(context.applicationContext, muezzinId)
        }

        NotificationScheduler.showRichNotification(
            context = context,
            title = title,
            body = body,
            isPrayer = isPrayer,
            isAdhkar = isAdhkar,
            imageResId = imageRes,
            notificationId = notifId
        )
    }

    companion object {
        const val EXTRA_TITLE = "extra_title"
        const val EXTRA_BODY = "extra_body"
        const val EXTRA_IS_PRAYER = "extra_is_prayer"
        const val EXTRA_IS_ADHKAR = "extra_is_adhkar"
        const val EXTRA_NOTIF_ID = "extra_notif_id"
        const val EXTRA_IMAGE_RES = "extra_image_res"
        const val EXTRA_PLAY_ADHAN = "extra_play_adhan"
        const val EXTRA_MUEZZIN_ID = "extra_muezzin_id"
    }
}
