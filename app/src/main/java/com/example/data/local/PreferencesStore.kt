package com.example.data.local

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.domain.model.AdhkarProgress
import com.example.domain.model.AppLanguage
import com.example.domain.model.NotificationSettings
import com.example.domain.model.PrayerSettings
import com.example.domain.model.QuranProgress
import com.example.domain.model.RamadanPlan
import com.example.domain.model.UserPreferences
import com.example.domain.model.UserProfile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "khutwati_prefs")

data class LocalAppState(
    val language: AppLanguage = AppLanguage.AR,
    val darkMode: Boolean = false,
    val languageChosen: Boolean = false,
    val onboardingDone: Boolean = false,
    val planApproved: Boolean = false,
    val profile: UserProfile = UserProfile(),
    val preferences: UserPreferences = UserPreferences(),
    val prayerSettings: PrayerSettings = PrayerSettings(),
    val quranProgress: QuranProgress = QuranProgress(),
    val adhkarProgress: AdhkarProgress = AdhkarProgress(),
    val notificationSettings: NotificationSettings = NotificationSettings(),
    val ramadanPlan: RamadanPlan = RamadanPlan()
)

class PreferencesStore(private val context: Context) {

    private object Keys {
        val LANGUAGE = stringPreferencesKey("language")
        val DARK_MODE = booleanPreferencesKey("dark_mode")
        val LANGUAGE_CHOSEN = booleanPreferencesKey("language_chosen")
        val ONBOARDING_DONE = booleanPreferencesKey("onboarding_done")
        val PLAN_APPROVED = booleanPreferencesKey("plan_approved")
        val DISPLAY_NAME = stringPreferencesKey("display_name")
        val COUNTRY = stringPreferencesKey("country")
        val CITY = stringPreferencesKey("city")
        val RAMADAN_OFFSET = intPreferencesKey("ramadan_offset")
        val RAMADAN_DAYS = intPreferencesKey("ramadan_days")

        val WAKE_MIN = intPreferencesKey("wake_min")
        val SLEEP_MIN = intPreferencesKey("sleep_min")
        val WORK_START_MIN = intPreferencesKey("work_start_min")
        val WORK_END_MIN = intPreferencesKey("work_end_min")
        val STUDY_MODE = booleanPreferencesKey("study_mode")
        val FLEXIBLE_WORK = booleanPreferencesKey("flexible_work")
        val WORK_FROM_HOME = booleanPreferencesKey("work_from_home")
        val FREE_HOURS = intPreferencesKey("free_hours")
        val KHATMA_TARGET = intPreferencesKey("khatma_target")
        val GOALS_CSV = stringPreferencesKey("goals_csv")
        val INTENSITY = stringPreferencesKey("intensity")
        val CHALLENGES_ENABLED = booleanPreferencesKey("challenges_enabled")

        val PRAYER_CITY = stringPreferencesKey("prayer_city")
        val PRAYER_COUNTRY = stringPreferencesKey("prayer_country")
        val PRAYER_LAT = doublePreferencesKey("prayer_lat")
        val PRAYER_LON = doublePreferencesKey("prayer_lon")
        val PRAYER_TZ = stringPreferencesKey("prayer_tz")
        val PRAYER_METHOD = stringPreferencesKey("prayer_method")
        val PRAYER_ASR = stringPreferencesKey("prayer_asr")
        val FAJR_OFFSET = intPreferencesKey("fajr_offset")
        val MAGHRIB_OFFSET = intPreferencesKey("maghrib_offset")
        val PRAYER_DST = booleanPreferencesKey("prayer_dst")
        val USE_24H = booleanPreferencesKey("use_24h")
        val EASTERN_DIGITS = booleanPreferencesKey("eastern_digits")

        val QURAN_PAGE = intPreferencesKey("quran_page")
        val QURAN_SURAH = intPreferencesKey("quran_surah")
        val QURAN_TODAY_PAGES = intPreferencesKey("quran_today_pages")
        val QURAN_TOTAL_PAGES = intPreferencesKey("quran_total_pages")
        val QURAN_COMPLETED_KHATMAS = intPreferencesKey("quran_completed_khatmas")

        val TASBEEH_COUNT = intPreferencesKey("tasbeeh_count")
        val TOTAL_TASBEEH = intPreferencesKey("total_tasbeeh")
        val ADHKAR_COMPLETED_CSV = stringPreferencesKey("adhkar_completed_csv")

        val NOTIF_SUHOOR = booleanPreferencesKey("notif_suhoor")
        val NOTIF_PRAYERS = booleanPreferencesKey("notif_prayers")
        val NOTIF_QURAN = booleanPreferencesKey("notif_quran")
        val NOTIF_ADHKAR = booleanPreferencesKey("notif_adhkar")
        val NOTIF_TASKS = booleanPreferencesKey("notif_tasks")
        val NOTIF_ADHAN_SOUND = booleanPreferencesKey("notif_adhan_sound")
        val NOTIF_SALAWAT = booleanPreferencesKey("notif_salawat")
        val NOTIF_SALAWAT_INTERVAL = intPreferencesKey("notif_salawat_interval")
        val NOTIF_LEAD = intPreferencesKey("notif_lead")
        val NOTIF_PRE_ADHAN = intPreferencesKey("notif_pre_adhan")
        val NOTIF_SILENT_AFTER = intPreferencesKey("notif_silent_after")
        val NOTIF_MUEZZIN_ID = stringPreferencesKey("notif_muezzin_id")
        val UI_SOUND_VOLUME = floatPreferencesKey("ui_sound_volume")
        val QUIET_START = intPreferencesKey("quiet_start")
        val QUIET_END = intPreferencesKey("quiet_end")
    }

    val stateFlow: Flow<LocalAppState> = context.dataStore.data.map { p ->
        val langCode = p[Keys.LANGUAGE] ?: "ar"
        val lang = AppLanguage.fromCode(langCode)
        val goalsCsv = p[Keys.GOALS_CSV]
            ?: "complete_quran_1,maintain_prayers,morning_evening_adhkar,taraweeh"
        val goals = goalsCsv.split(",").filter { it.isNotBlank() }
        val khatma = (p[Keys.KHATMA_TARGET] ?: 1).coerceIn(1, 10)
        val totalDays = (p[Keys.RAMADAN_DAYS] ?: 30).coerceIn(29, 30)
        val completedAdhkar = p[Keys.ADHKAR_COMPLETED_CSV]
            ?.split(",")
            ?.filter { it.isNotBlank() }
            ?: emptyList()

        LocalAppState(
            language = lang,
            darkMode = p[Keys.DARK_MODE] ?: false,
            languageChosen = p[Keys.LANGUAGE_CHOSEN] ?: false,
            onboardingDone = p[Keys.ONBOARDING_DONE] ?: false,
            planApproved = p[Keys.PLAN_APPROVED] ?: false,
            profile = UserProfile(
                displayName = p[Keys.DISPLAY_NAME] ?: if (lang == AppLanguage.AR) "أحمد" else "Ahmed",
                language = lang.code,
                country = p[Keys.COUNTRY] ?: if (lang == AppLanguage.AR) "اليمن" else "Yemen",
                city = p[Keys.CITY] ?: if (lang == AppLanguage.AR) "صنعاء" else "Sana'a",
                ramadanStartOffset = (p[Keys.RAMADAN_OFFSET] ?: 0).toLong(),
                ramadanDaysCount = totalDays.toLong()
            ),
            preferences = UserPreferences(
                language = lang.code,
                darkMode = p[Keys.DARK_MODE] ?: false,
                wakeTimeMinutes = (p[Keys.WAKE_MIN] ?: 240).toLong(),
                sleepTimeMinutes = (p[Keys.SLEEP_MIN] ?: 1380).toLong(),
                workStartMinutes = (p[Keys.WORK_START_MIN] ?: 480).toLong(),
                workEndMinutes = (p[Keys.WORK_END_MIN] ?: 900).toLong(),
                studyMode = p[Keys.STUDY_MODE] ?: false,
                flexibleWork = p[Keys.FLEXIBLE_WORK] ?: false,
                workFromHome = p[Keys.WORK_FROM_HOME] ?: false,
                freeHoursPerDay = (p[Keys.FREE_HOURS] ?: 4).toLong(),
                khatmaTarget = khatma.toLong(),
                goals = goals,
                intensity = p[Keys.INTENSITY] ?: "balanced",
                challengesEnabled = p[Keys.CHALLENGES_ENABLED] ?: true,
                onboardingDone = p[Keys.ONBOARDING_DONE] ?: false
            ),
            prayerSettings = PrayerSettings(
                cityName = p[Keys.PRAYER_CITY] ?: "Sana'a",
                countryName = p[Keys.PRAYER_COUNTRY] ?: "Yemen",
                latitude = p[Keys.PRAYER_LAT] ?: 15.3694,
                longitude = p[Keys.PRAYER_LON] ?: 44.1910,
                timeZoneId = p[Keys.PRAYER_TZ] ?: "Asia/Aden",
                method = p[Keys.PRAYER_METHOD] ?: "UMM_AL_QURA",
                asrJuristic = p[Keys.PRAYER_ASR] ?: "shafi",
                fajrOffset = (p[Keys.FAJR_OFFSET] ?: 0).toLong(),
                maghribOffset = (p[Keys.MAGHRIB_OFFSET] ?: 0).toLong(),
                daylightSavingTime = p[Keys.PRAYER_DST] ?: false,
                use24HourFormat = p[Keys.USE_24H] ?: false,
                useEasternArabicNumerals = p[Keys.EASTERN_DIGITS] ?: false
            ),
            quranProgress = QuranProgress(
                currentPage = (p[Keys.QURAN_PAGE] ?: 1).toLong().coerceIn(1L, 604L),
                currentSurah = (p[Keys.QURAN_SURAH] ?: 1).toLong().coerceIn(1L, 114L),
                pagesReadToday = (p[Keys.QURAN_TODAY_PAGES] ?: 0).toLong(),
                totalPagesRead = (p[Keys.QURAN_TOTAL_PAGES] ?: 0).toLong(),
                khatmaTarget = khatma.toLong(),
                completedKhatmas = (p[Keys.QURAN_COMPLETED_KHATMAS] ?: 0).toLong()
            ),
            adhkarProgress = AdhkarProgress(
                tasbeehCount = (p[Keys.TASBEEH_COUNT] ?: 0).toLong(),
                totalTasbeeh = (p[Keys.TOTAL_TASBEEH] ?: 0).toLong(),
                completedIds = completedAdhkar
            ),
            notificationSettings = NotificationSettings(
                suhoorEnabled = p[Keys.NOTIF_SUHOOR] ?: true,
                prayersEnabled = p[Keys.NOTIF_PRAYERS] ?: true,
                quranEnabled = p[Keys.NOTIF_QURAN] ?: true,
                adhkarEnabled = p[Keys.NOTIF_ADHKAR] ?: true,
                tasksEnabled = p[Keys.NOTIF_TASKS] ?: true,
                adhanSoundEnabled = p[Keys.NOTIF_ADHAN_SOUND] ?: true,
                salawatEnabled = p[Keys.NOTIF_SALAWAT] ?: true,
                salawatIntervalHours = (p[Keys.NOTIF_SALAWAT_INTERVAL] ?: 2).toLong().coerceIn(1L, 6L),
                leadMinutes = (p[Keys.NOTIF_LEAD] ?: 15).toLong(),
                preAdhanMinutes = (p[Keys.NOTIF_PRE_ADHAN] ?: 0).toLong(),
                silentAfterAdhanMinutes = (p[Keys.NOTIF_SILENT_AFTER] ?: 0).toLong(),
                selectedMuezzinId = p[Keys.NOTIF_MUEZZIN_ID] ?: "makkah_mulla",
                uiSoundVolume = (p[Keys.UI_SOUND_VOLUME] ?: 0.55f).coerceIn(0f, 1f),
                quietStartHour = (p[Keys.QUIET_START] ?: 0).toLong(),
                quietEndHour = (p[Keys.QUIET_END] ?: 3).toLong(),
                language = lang.code
            ),
            ramadanPlan = RamadanPlan(
                title = if (lang == AppLanguage.AR) "خطتي الرمضانية" else "Khutwati Ramadan Plan",
                hijriYear = 1446L,
                totalDays = totalDays.toLong(),
                approved = p[Keys.PLAN_APPROVED] ?: false,
                dailyQuranPages = kotlin.math.ceil((604.0 * khatma) / totalDays.toDouble()).toLong()
            )
        )
    }

    suspend fun setLanguage(language: AppLanguage, markChosen: Boolean = true) {
        context.dataStore.edit { p ->
            p[Keys.LANGUAGE] = language.code
            if (markChosen) p[Keys.LANGUAGE_CHOSEN] = true
        }
    }

    suspend fun setDarkMode(enabled: Boolean) {
        context.dataStore.edit { it[Keys.DARK_MODE] = enabled }
    }

    suspend fun saveProfile(profile: UserProfile) {
        context.dataStore.edit { p ->
            p[Keys.DISPLAY_NAME] = profile.displayName
            p[Keys.COUNTRY] = profile.country
            p[Keys.CITY] = profile.city
            p[Keys.RAMADAN_OFFSET] = profile.ramadanStartOffset.toInt()
            p[Keys.RAMADAN_DAYS] = profile.ramadanDaysCount.toInt()
        }
    }

    suspend fun savePreferences(prefs: UserPreferences, approved: Boolean? = null) {
        context.dataStore.edit { p ->
            p[Keys.WAKE_MIN] = prefs.wakeTimeMinutes.toInt()
            p[Keys.SLEEP_MIN] = prefs.sleepTimeMinutes.toInt()
            p[Keys.WORK_START_MIN] = prefs.workStartMinutes.toInt()
            p[Keys.WORK_END_MIN] = prefs.workEndMinutes.toInt()
            p[Keys.STUDY_MODE] = prefs.studyMode
            p[Keys.FLEXIBLE_WORK] = prefs.flexibleWork
            p[Keys.WORK_FROM_HOME] = prefs.workFromHome
            p[Keys.FREE_HOURS] = prefs.freeHoursPerDay.toInt()
            p[Keys.KHATMA_TARGET] = prefs.khatmaTarget.toInt()
            p[Keys.GOALS_CSV] = prefs.goals.joinToString(",")
            p[Keys.INTENSITY] = prefs.intensity
            p[Keys.CHALLENGES_ENABLED] = prefs.challengesEnabled
            p[Keys.ONBOARDING_DONE] = prefs.onboardingDone
            if (approved != null) p[Keys.PLAN_APPROVED] = approved
        }
    }

    suspend fun savePrayerSettings(settings: PrayerSettings) {
        context.dataStore.edit { p ->
            p[Keys.PRAYER_CITY] = settings.cityName
            p[Keys.PRAYER_COUNTRY] = settings.countryName
            p[Keys.PRAYER_LAT] = settings.latitude
            p[Keys.PRAYER_LON] = settings.longitude
            p[Keys.PRAYER_TZ] = settings.timeZoneId
            p[Keys.PRAYER_METHOD] = settings.method
            p[Keys.PRAYER_ASR] = settings.asrJuristic
            p[Keys.FAJR_OFFSET] = settings.fajrOffset.toInt()
            p[Keys.MAGHRIB_OFFSET] = settings.maghribOffset.toInt()
            p[Keys.PRAYER_DST] = settings.daylightSavingTime
            p[Keys.USE_24H] = settings.use24HourFormat
            p[Keys.EASTERN_DIGITS] = settings.useEasternArabicNumerals
        }
    }

    suspend fun saveQuranProgress(progress: QuranProgress) {
        context.dataStore.edit { p ->
            p[Keys.QURAN_PAGE] = progress.currentPage.toInt().coerceIn(1, 604)
            p[Keys.QURAN_SURAH] = progress.currentSurah.toInt().coerceIn(1, 114)
            p[Keys.QURAN_TODAY_PAGES] = progress.pagesReadToday.toInt()
            p[Keys.QURAN_TOTAL_PAGES] = progress.totalPagesRead.toInt()
            p[Keys.QURAN_COMPLETED_KHATMAS] = progress.completedKhatmas.toInt()
        }
    }

    suspend fun saveAdhkarProgress(progress: AdhkarProgress) {
        context.dataStore.edit { p ->
            p[Keys.TASBEEH_COUNT] = progress.tasbeehCount.toInt()
            p[Keys.TOTAL_TASBEEH] = progress.totalTasbeeh.toInt()
            p[Keys.ADHKAR_COMPLETED_CSV] = progress.completedIds.joinToString(",")
        }
    }

    suspend fun saveNotificationSettings(settings: NotificationSettings) {
        context.dataStore.edit { p ->
            p[Keys.NOTIF_SUHOOR] = settings.suhoorEnabled
            p[Keys.NOTIF_PRAYERS] = settings.prayersEnabled
            p[Keys.NOTIF_QURAN] = settings.quranEnabled
            p[Keys.NOTIF_ADHKAR] = settings.adhkarEnabled
            p[Keys.NOTIF_TASKS] = settings.tasksEnabled
            p[Keys.NOTIF_ADHAN_SOUND] = settings.adhanSoundEnabled
            p[Keys.NOTIF_SALAWAT] = settings.salawatEnabled
            p[Keys.NOTIF_SALAWAT_INTERVAL] = settings.salawatIntervalHours.toInt().coerceIn(1, 6)
            p[Keys.NOTIF_LEAD] = settings.leadMinutes.toInt()
            p[Keys.NOTIF_PRE_ADHAN] = settings.preAdhanMinutes.toInt()
            p[Keys.NOTIF_SILENT_AFTER] = settings.silentAfterAdhanMinutes.toInt()
            p[Keys.NOTIF_MUEZZIN_ID] = settings.selectedMuezzinId
            p[Keys.UI_SOUND_VOLUME] = settings.uiSoundVolume.coerceIn(0f, 1f)
            p[Keys.QUIET_START] = settings.quietStartHour.toInt()
            p[Keys.QUIET_END] = settings.quietEndHour.toInt()
        }
    }

    suspend fun clearAll() {
        context.dataStore.edit { it.clear() }
    }
}
