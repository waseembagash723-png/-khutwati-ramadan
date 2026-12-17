package com.example.domain.services

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.RingtoneManager
import android.media.ToneGenerator
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.domain.model.NotificationSettings
import com.example.domain.model.PrayerTimesResult
import java.util.Calendar
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

object NotificationScheduler {

    const val CHANNEL_PRAYERS = "khutwati_prayers_channel"
    const val CHANNEL_TASKS = "khutwati_tasks_channel"
    const val CHANNEL_ADHKAR = "khutwati_adhkar_salawat_channel"

    fun ensureChannels(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val defaultSound = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
            val audioAttrs = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_NOTIFICATION)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()

            val prayersChannel = NotificationChannel(
                CHANNEL_PRAYERS,
                "المؤذن ومواقيت الصلاة والسحور",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "تنبيهات الأذان ومواقيت الصلاة والسحور والإفطار"
                enableVibration(true)
                setSound(defaultSound, audioAttrs)
            }
            val adhkarChannel = NotificationChannel(
                CHANNEL_ADHKAR,
                "الأذكار والصلاة على النبي ﷺ",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "تذكيرات أذكار الصباح والمساء والصلاة على النبي ﷺ"
                enableVibration(true)
                setSound(defaultSound, audioAttrs)
            }
            val tasksChannel = NotificationChannel(
                CHANNEL_TASKS,
                "الورد اليومي والمهام",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "تذكيرات الجدول الرمضاني والقرآن والمهام"
            }
            nm.createNotificationChannel(prayersChannel)
            nm.createNotificationChannel(adhkarChannel)
            nm.createNotificationChannel(tasksChannel)
        }
    }

    fun playBellChime(context: Context) {
        CoroutineScope(Dispatchers.IO).launch {
            runCatching {
                val uri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
                val ringtone = RingtoneManager.getRingtone(context.applicationContext, uri)
                if (ringtone != null) {
                    ringtone.play()
                    delay(1800L)
                    if (ringtone.isPlaying) ringtone.stop()
                } else {
                    val tg = ToneGenerator(AudioManager.STREAM_NOTIFICATION, 85)
                    tg.startTone(ToneGenerator.TONE_PROP_BEEP2, 320)
                    delay(400L)
                    tg.release()
                }
            }.onFailure {
                runCatching {
                    val tg = ToneGenerator(AudioManager.STREAM_NOTIFICATION, 80)
                    tg.startTone(ToneGenerator.TONE_PROP_ACK, 260)
                    delay(320L)
                    tg.release()
                }
            }
        }
    }

    fun showRichNotification(
        context: Context,
        title: String,
        body: String,
        isPrayer: Boolean = false,
        isAdhkar: Boolean = false,
        notificationId: Int = (System.currentTimeMillis() % 10000).toInt()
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
            notificationId,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val channelId = when {
            isPrayer -> CHANNEL_PRAYERS
            isAdhkar -> CHANNEL_ADHKAR
            else -> CHANNEL_TASKS
        }
        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setAutoCancel(true)
            .setContentIntent(pending)
            .setDefaults(NotificationCompat.DEFAULT_ALL)
            .setPriority(if (isPrayer || isAdhkar) NotificationCompat.PRIORITY_HIGH else NotificationCompat.PRIORITY_DEFAULT)
            .build()

        NotificationManagerCompat.from(context).notify(notificationId, notification)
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
            playBellChime(context)
        }
        return showRichNotification(
            context = context,
            title = title,
            body = body,
            isPrayer = isPrayer,
            isAdhkar = !isPrayer,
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
            notificationId = 1002
        )
    }

    fun sendDhikrReminderNow(context: Context, isArabic: Boolean, withSound: Boolean): Boolean {
        if (withSound) playBellChime(context)
        val title = if (isArabic) "أذكار المسلم اليومية" else "Daily Muslim Adhkar"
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

        fun scheduleSingle(reqCode: Int, triggerAt: Long, title: String, body: String, isPrayer: Boolean) {
            val intent = Intent(context, PrayerAlarmReceiver::class.java).apply {
                putExtra(PrayerAlarmReceiver.EXTRA_TITLE, title)
                putExtra(PrayerAlarmReceiver.EXTRA_BODY, body)
                putExtra(PrayerAlarmReceiver.EXTRA_IS_PRAYER, isPrayer)
                putExtra(PrayerAlarmReceiver.EXTRA_NOTIF_ID, reqCode)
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
            Triple(301, prayers.fajrMinutes, if (isArabic) "الفجر" else "Fajr"),
            Triple(302, prayers.dhuhrMinutes, if (isArabic) "الظهر" else "Dhuhr"),
            Triple(303, prayers.asrMinutes, if (isArabic) "العصر" else "Asr"),
            Triple(304, prayers.maghribMinutes, if (isArabic) "المغرب والإفطار" else "Maghrib & Iftar"),
            Triple(305, prayers.ishaMinutes, if (isArabic) "العشاء" else "Isha")
        )

        if (settings.prayersEnabled) {
            prayerSlots.forEach { (code, mins, pName) ->
                val title = if (isArabic) "حان الآن موعد أذان $pName" else "$pName Prayer Time ($cityName)"
                val body = if (isArabic) "مدينة $cityName • حيّ على الصلاة، اللهم تقبل طاعاتنا" else "Time for $pName prayer in $cityName"
                scheduleSingle(code, nextTriggerMillis(mins), title, body, isPrayer = true)
            }
        } else {
            prayerSlots.forEach { cancelAlarm(it.first) }
        }

        if (settings.suhoorEnabled) {
            val suhoorMin = (prayers.fajrMinutes - 45).coerceAtLeast(30)
            scheduleSingle(
                306,
                nextTriggerMillis(suhoorMin),
                if (isArabic) "تنبيه السحور المبارك" else "Blessed Suhoor Reminder",
                if (isArabic) "تسحروا فإن في السحور بركة • باقٍ 45 دقيقة على أذان الفجر" else "45 minutes remaining until Fajr in $cityName",
                isPrayer = true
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
                isPrayer = false
            )
            scheduleSingle(
                308,
                nextTriggerMillis((prayers.asrMinutes + 25).coerceAtMost(1200)),
                if (isArabic) "تذكير أذكار المساء" else "Evening Adhkar Reminder",
                if (isArabic) "أَمْسَيْنَا وَأَمْسَى الْمُلْكُ لِلَّهِ وَالْحَمْدُ لِلَّهِ • اقرأ أذكار المساء الآن" else "Time for your Evening Adhkar",
                isPrayer = false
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
