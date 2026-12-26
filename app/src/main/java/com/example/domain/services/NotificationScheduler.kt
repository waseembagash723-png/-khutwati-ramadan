package com.example.domain.services

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.ContentResolver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.media.AudioAttributes
import android.net.Uri
import android.os.Build
import androidx.annotation.DrawableRes
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.domain.model.NotificationSettings
import com.example.domain.model.PrayerTimesResult
import java.util.Calendar

object NotificationScheduler {

    const val CHANNEL_PRAYERS = "khutwati_prayers_channel_v2"
    const val CHANNEL_TASKS = "khutwati_tasks_channel_v2"
    const val CHANNEL_ADHKAR = "khutwati_adhkar_salawat_channel_v2"

    private fun rawThemeUri(context: Context): Uri =
        Uri.parse("${ContentResolver.SCHEME_ANDROID_RESOURCE}://${context.packageName}/${R.raw.theme_notif_chime}")

    fun ensureChannels(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val customToneUri = rawThemeUri(context)
            val audioAttrs = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_NOTIFICATION)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()

            val prayersChannel = NotificationChannel(
                CHANNEL_PRAYERS,
                "الأذان ومواقيت الصلاة",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "تنبيهات الأذان الهادئة ومواقيت الصلاة والسحور والإفطار مع أزرار الإيقاف السريع"
                enableVibration(true)
                setSound(customToneUri, audioAttrs)
            }
            val adhkarChannel = NotificationChannel(
                CHANNEL_ADHKAR,
                "الأذكار والصلاة على النبي ﷺ",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "تذكيرات أذكار الصباح والمساء والصلاة على النبي ﷺ"
                enableVibration(true)
                setSound(customToneUri, audioAttrs)
            }
            val tasksChannel = NotificationChannel(
                CHANNEL_TASKS,
                "الورد اليومي والمهام",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "تذكيرات الجدول الرمضاني والقرآن والمهام"
                setSound(customToneUri, audioAttrs)
            }
            nm.createNotificationChannel(prayersChannel)
            nm.createNotificationChannel(adhkarChannel)
            nm.createNotificationChannel(tasksChannel)
        }
    }

    fun playBellChime(context: Context) {
        TactileFeedback.playMilestoneChime(context, soundEnabled = true)
    }

    private fun decodeNotificationBitmap(context: Context, @DrawableRes resId: Int): Bitmap? {
        return runCatching {
            val opts = BitmapFactory.Options().apply {
                inPreferredConfig = Bitmap.Config.ARGB_8888
            }
            BitmapFactory.decodeResource(context.resources, resId, opts)
        }.getOrNull()
    }

    fun showRichNotification(
        context: Context,
        title: String,
        body: String,
        isPrayer: Boolean = false,
        isAdhkar: Boolean = false,
        alertType: InAppAlertType = when {
            isPrayer -> InAppAlertType.ADHAN
            isAdhkar -> InAppAlertType.ADHKAR
            else -> InAppAlertType.INFO
        },
        @DrawableRes imageResId: Int = R.drawable.img_bait_al_maqdis,
        notificationId: Int = (System.currentTimeMillis() % 10000).toInt()
    ): Boolean {
        // Always surface inside the app so users see alerts & Stop/Dismiss buttons directly
        InAppNotificationCenter.show(
            title = title,
            body = body,
            type = alertType,
            notificationId = notificationId
        )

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
            notificationId,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val dismissIntent = Intent(context, NotificationActionReceiver::class.java).apply {
            action = NotificationActionReceiver.ACTION_DISMISS
            putExtra(NotificationActionReceiver.EXTRA_NOTIF_ID, notificationId)
        }
        val dismissPending = PendingIntent.getBroadcast(
            context,
            notificationId + 5000,
            dismissIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val channelId = when {
            isPrayer -> CHANNEL_PRAYERS
            isAdhkar -> CHANNEL_ADHKAR
            else -> CHANNEL_TASKS
        }
        val picture = decodeNotificationBitmap(context, imageResId)

        val builder = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(body)
            .setSound(rawThemeUri(context))
            .setAutoCancel(true)
            .setContentIntent(pending)
            .setPriority(if (isPrayer || isAdhkar) NotificationCompat.PRIORITY_HIGH else NotificationCompat.PRIORITY_DEFAULT)

        if (isPrayer && alertType == InAppAlertType.ADHAN) {
            val stopAdhanIntent = Intent(context, NotificationActionReceiver::class.java).apply {
                action = NotificationActionReceiver.ACTION_STOP_ADHAN
                putExtra(NotificationActionReceiver.EXTRA_NOTIF_ID, notificationId)
            }
            val stopAdhanPending = PendingIntent.getBroadcast(
                context,
                notificationId + 9000,
                stopAdhanIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            builder.addAction(android.R.drawable.ic_media_pause, "إيقاف الأذان", stopAdhanPending)
            builder.addAction(android.R.drawable.ic_menu_close_clear_cancel, "إغلاق", dismissPending)
        } else {
            builder.addAction(android.R.drawable.ic_menu_close_clear_cancel, "تم / إغلاق", dismissPending)
        }

        if (picture != null) {
            builder
                .setLargeIcon(picture)
                .setStyle(
                    NotificationCompat.BigPictureStyle()
                        .bigPicture(picture)
                        .bigLargeIcon(null as Bitmap?)
                        .setBigContentTitle(title)
                        .setSummaryText(body)
                )
        } else {
            builder.setStyle(NotificationCompat.BigTextStyle().bigText(body))
        }

        NotificationManagerCompat.from(context).notify(notificationId, builder.build())
        return true
    }

    fun sendInstantTestReminder(
        context: Context,
        settings: NotificationSettings,
        title: String,
        body: String,
        isPrayer: Boolean = false
    ): Boolean {
        if (settings.adhanSoundEnabled) {
            if (isPrayer) {
                AdhanAudioPlayer.play(context, settings.selectedMuezzinId)
            } else {
                playBellChime(context)
            }
        }
        val bannerRes = if (isPrayer) R.drawable.img_haram_makki else R.drawable.img_bait_al_maqdis
        return showRichNotification(
            context = context,
            title = title,
            body = body,
            isPrayer = isPrayer,
            isAdhkar = !isPrayer,
            imageResId = bannerRes,
            notificationId = 1001
        )
    }

    fun sendSalawatReminderNow(context: Context, isArabic: Boolean, withSound: Boolean): Boolean {
        if (withSound) playBellChime(context)
        val title = if (isArabic) "تذكير بالصلاة على النبي ﷺ" else "Salawat Reminder ﷺ"
        val body = if (isArabic) {
            "اللَّهُمَّ صَلِّ وَسَلِّمْ وَبَارِكْ عَلَى نَبِيِّنَا مُحَمَّدٍ ﷺ — مَنْ صَلَّى عَلَيَّ صَلَاةً صَلَّى اللَّهُ عَلَيْهِ بِهَا عَشْرًا"
        } else {
            "Allahumma salli wa sallim 'ala Nabiyyina Muhammad ﷺ — Whoever sends one blessing upon me, Allah sends ten upon him."
        }
        return showRichNotification(
            context = context,
            title = title,
            body = body,
            isPrayer = false,
            isAdhkar = true,
            alertType = InAppAlertType.SALAWAT,
            imageResId = R.drawable.img_masjid_nabawi,
            notificationId = 1002
        )
    }

    fun sendDhikrReminderNow(context: Context, isArabic: Boolean, withSound: Boolean): Boolean {
        if (withSound) playBellChime(context)
        val title = if (isArabic) "أذكار المسلم — بيت المقدس" else "Daily Adhkar — Bait al-Maqdis"
        val body = if (isArabic) {
            "سُبْحَانَ اللَّهِ وَبِحَمْدِهِ، سُبْحَانَ اللَّهِ الْعَظِيمِ • حَسْبِيَ اللَّهُ لَا إِلَٰهَ إِلَّا هُوَ عَلَيْهِ تَوَكَّلْتُ"
        } else {
            "SubhanAllahi wa bihamdihi, SubhanAllahil-Azim • HasbiyAllahu la ilaha illa Huwa"
        }
        return showRichNotification(
            context = context,
            title = title,
            body = body,
            isPrayer = false,
            isAdhkar = true,
            alertType = InAppAlertType.ADHKAR,
            imageResId = R.drawable.img_bait_al_maqdis,
            notificationId = 1003
        )
    }

    fun scheduleDailyReminders(
        context: Context,
        prayers: PrayerTimesResult,
        settings: NotificationSettings,
        cityName: String,
        isArabic: Boolean
    ) {
        ensureChannels(context)
        val am = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return

        val now = Calendar.getInstance()

        fun nextTriggerMillis(minutesOfDay: Int): Long {
            val target = (now.clone() as Calendar).apply {
                set(Calendar.HOUR_OF_DAY, (minutesOfDay / 60).coerceIn(0, 23))
                set(Calendar.MINUTE, (minutesOfDay % 60).coerceIn(0, 59))
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            if (target.timeInMillis <= now.timeInMillis + 15_000L) {
                target.add(Calendar.DAY_OF_YEAR, 1)
            }
            return target.timeInMillis
        }

        fun scheduleSingle(
            reqCode: Int,
            triggerAt: Long,
            title: String,
            body: String,
            isPrayer: Boolean,
            @DrawableRes imageResId: Int
        ) {
            val intent = Intent(context, PrayerAlarmReceiver::class.java).apply {
                putExtra(PrayerAlarmReceiver.EXTRA_TITLE, title)
                putExtra(PrayerAlarmReceiver.EXTRA_BODY, body)
                putExtra(PrayerAlarmReceiver.EXTRA_IS_PRAYER, isPrayer)
                putExtra(PrayerAlarmReceiver.EXTRA_NOTIF_ID, reqCode)
                putExtra(PrayerAlarmReceiver.EXTRA_IMAGE_RES, imageResId)
                putExtra(PrayerAlarmReceiver.EXTRA_MUEZZIN_ID, settings.selectedMuezzinId)
                putExtra(PrayerAlarmReceiver.EXTRA_PLAY_ADHAN, isPrayer && settings.adhanSoundEnabled)
            }
            val pending = PendingIntent.getBroadcast(
                context,
                reqCode,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            runCatching {
                am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pending)
            }
        }

        fun cancelAlarm(reqCode: Int) {
            val intent = Intent(context, PrayerAlarmReceiver::class.java)
            val pending = PendingIntent.getBroadcast(
                context,
                reqCode,
                intent,
                PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
            )
            if (pending != null) {
                am.cancel(pending)
            }
        }

        val prayerSlots = listOf(
            Triple(301, prayers.fajrMinutes, if (isArabic) "الفجر" else "Fajr") to R.drawable.img_bait_al_maqdis,
            Triple(302, prayers.dhuhrMinutes, if (isArabic) "الظهر" else "Dhuhr") to R.drawable.img_haram_makki,
            Triple(303, prayers.asrMinutes, if (isArabic) "العصر" else "Asr") to R.drawable.img_masjid_nabawi,
            Triple(304, prayers.maghribMinutes, if (isArabic) "المغرب والإفطار" else "Maghrib & Iftar") to R.drawable.img_bait_al_maqdis,
            Triple(305, prayers.ishaMinutes, if (isArabic) "العشاء" else "Isha") to R.drawable.img_haram_makki
        )

        if (settings.prayersEnabled) {
            val preMin = settings.preAdhanMinutes.toInt().coerceIn(0, 60)
            val silentHint = if (settings.silentAfterAdhanMinutes > 0L) {
                if (isArabic) " • تذكير الصامت بعد الأذان ${settings.silentAfterAdhanMinutes} د" else " • Silent reminder: ${settings.silentAfterAdhanMinutes}m"
            } else ""
            prayerSlots.forEach { (slot, imgRes) ->
                val (code, mins, pName) = slot
                val title = if (isArabic) "حان الآن موعد أذان $pName" else "$pName Prayer Time ($cityName)"
                val body = if (isArabic) "مدينة $cityName • حيّ على الصلاة، اللهم تقبل طاعاتنا$silentHint" else "Time for $pName prayer in $cityName$silentHint"
                scheduleSingle(code, nextTriggerMillis(mins), title, body, isPrayer = true, imageResId = imgRes)

                if (preMin > 0) {
                    val preCode = code + 100
                    val preTime = (mins - preMin + 1440) % 1440
                    val preTitle = if (isArabic) "اقترب موعد صلاة $pName" else "$pName Prayer Soon"
                    val preBody = if (isArabic) "تبقّى $preMin دقيقة على أذان $pName في $cityName" else "$preMin minutes until $pName in $cityName"
                    scheduleSingle(preCode, nextTriggerMillis(preTime), preTitle, preBody, isPrayer = false, imageResId = imgRes)
                } else {
                    cancelAlarm(code + 100)
                }
            }
        } else {
            prayerSlots.forEach { (slot, _) ->
                cancelAlarm(slot.first)
                cancelAlarm(slot.first + 100)
            }
        }

        if (settings.suhoorEnabled) {
            val suhoorMin = (prayers.fajrMinutes - 45).coerceAtLeast(30)
            scheduleSingle(
                306,
                nextTriggerMillis(suhoorMin),
                if (isArabic) "تنبيه السحور المبارك" else "Blessed Suhoor Reminder",
                if (isArabic) "تسحروا فإن في السحور بركة • باقٍ 45 دقيقة على أذان الفجر" else "45 minutes remaining until Fajr in $cityName",
                isPrayer = true,
                imageResId = R.drawable.img_bait_al_maqdis
            )
        } else {
            cancelAlarm(306)
        }

        if (settings.adhkarEnabled) {
            scheduleSingle(
                307,
                nextTriggerMillis((prayers.fajrMinutes + 25).coerceAtMost(700)),
                if (isArabic) "تذكير أذكار الصباح" else "Morning Adhkar Reminder",
                if (isArabic) "أَصْبَحْنَا وَأَصْبَحَ الْمُلْكُ لِلَّهِ وَالْحَمْدُ لِلَّهِ • اقرأ أذكار الصباح الآن" else "Time for your Morning Adhkar",
                isPrayer = false,
                imageResId = R.drawable.img_bait_al_maqdis
            )
            scheduleSingle(
                308,
                nextTriggerMillis((prayers.asrMinutes + 25).coerceAtMost(1200)),
                if (isArabic) "تذكير أذكار المساء" else "Evening Adhkar Reminder",
                if (isArabic) "أَمْسَيْنَا وَأَمْسَى الْمُلْكُ لِلَّهِ وَالْحَمْدُ لِلَّهِ • اقرأ أذكار المساء الآن" else "Time for your Evening Adhkar",
                isPrayer = false,
                imageResId = R.drawable.img_masjid_nabawi
            )
        } else {
            cancelAlarm(307)
            cancelAlarm(308)
        }

        val salawatReqCode = 309
        val salawatIntent = Intent(context, PrayerAlarmReceiver::class.java).apply {
            putExtra(
                PrayerAlarmReceiver.EXTRA_TITLE,
                if (isArabic) "صلِّ على النبي ﷺ" else "Send Blessings Upon the Prophet ﷺ"
            )
            putExtra(
                PrayerAlarmReceiver.EXTRA_BODY,
                if (isArabic) "اللَّهُمَّ صَلِّ وَسَلِّمْ وَبَارِكْ عَلَى نَبِيِّنَا مُحَمَّدٍ ﷺ" else "Allahumma salli wa sallim 'ala Nabiyyina Muhammad ﷺ"
            )
            putExtra(PrayerAlarmReceiver.EXTRA_IS_PRAYER, false)
            putExtra(PrayerAlarmReceiver.EXTRA_NOTIF_ID, salawatReqCode)
            putExtra(PrayerAlarmReceiver.EXTRA_IMAGE_RES, R.drawable.img_masjid_nabawi)
        }
        val salawatPending = PendingIntent.getBroadcast(
            context,
            salawatReqCode,
            salawatIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        if (settings.salawatEnabled) {
            val intervalMs = settings.salawatIntervalHours.coerceIn(1L, 6L) * 3_600_000L
            runCatching {
                am.setInexactRepeating(
                    AlarmManager.RTC_WAKEUP,
                    System.currentTimeMillis() + intervalMs,
                    intervalMs,
                    salawatPending
                )
            }
        } else {
            am.cancel(salawatPending)
        }
    }
}
