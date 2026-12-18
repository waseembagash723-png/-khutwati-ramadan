package com.example.domain.model

enum class AppLanguage(val code: String) {
    AR("ar"),
    EN("en");

    companion object {
        fun fromCode(code: String?): AppLanguage =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: AR
    }
}

enum class ScheduleStatus(val raw: String) {
    PENDING("pending"),
    COMPLETED("completed"),
    MISSED("missed"),
    RESCHEDULED("rescheduled"),
    SKIPPED("skipped");

    companion object {
        fun fromRaw(value: String?): ScheduleStatus =
            entries.firstOrNull { it.raw.equals(value, ignoreCase = true) } ?: PENDING
    }
}

enum class TaskPriority(val raw: String) {
    LOW("low"),
    MEDIUM("medium"),
    HIGH("high");

    companion object {
        fun fromRaw(value: String?): TaskPriority =
            entries.firstOrNull { it.raw.equals(value, ignoreCase = true) } ?: MEDIUM
    }
}

enum class PlanIntensity(val raw: String) {
    LIGHT("light"),
    BALANCED("balanced"),
    INTENSIVE("intensive");

    companion object {
        fun fromRaw(value: String?): PlanIntensity =
            entries.firstOrNull { it.raw.equals(value, ignoreCase = true) } ?: BALANCED
    }
}

data class UserProfile(
    val id: String = "",
    val userId: String = "",
    val displayName: String = "أحمد",
    val email: String = "",
    val language: String = "ar",
    val country: String = "اليمن",
    val city: String = "صنعاء",
    val ramadanStartOffset: Long = 0L,
    val ramadanDaysCount: Long = 30L
)

data class UserPreferences(
    val id: String = "",
    val userId: String = "",
    val language: String = "ar",
    val darkMode: Boolean = false,
    val wakeTimeMinutes: Long = 240L,      // 04:00
    val sleepTimeMinutes: Long = 1380L,    // 23:00
    val workStartMinutes: Long = 480L,     // 08:00
    val workEndMinutes: Long = 900L,       // 15:00
    val studyMode: Boolean = false,
    val flexibleWork: Boolean = false,
    val workFromHome: Boolean = false,
    val freeHoursPerDay: Long = 4L,
    val khatmaTarget: Long = 1L,
    val goals: List<String> = listOf(
        "complete_quran_1",
        "maintain_prayers",
        "morning_evening_adhkar",
        "taraweeh"
    ),
    val intensity: String = "balanced",
    val challengesEnabled: Boolean = true,
    val onboardingDone: Boolean = false
)

data class RamadanPlan(
    val id: String = "",
    val userId: String = "",
    val title: String = "Khutwati Ramadan Plan",
    val hijriYear: Long = 1446L,
    val totalDays: Long = 30L,
    val approved: Boolean = false,
    val dailyQuranPages: Long = 20L
)

data class DailyScheduleItem(
    val id: String = "",
    val userId: String = "",
    val ramadanDay: Long = 1L,
    val titleEn: String = "",
    val titleAr: String = "",
    val category: String = "worship",
    val startMinutes: Long = 0L,
    val endMinutes: Long = 30L,
    val status: String = "pending",
    val quranPages: Long = 0L
)

data class DailyTask(
    val id: String = "",
    val userId: String = "",
    val title: String = "",
    val notes: String = "",
    val category: String = "Personal",
    val priority: String = "medium",
    val ramadanDay: Long = 1L,
    val timeMinutes: Long = 960L,
    val reminderEnabled: Boolean = true,
    val completed: Boolean = false
)

data class PrayerSettings(
    val id: String = "",
    val userId: String = "",
    val cityName: String = "Sana'a",
    val countryName: String = "Yemen",
    val latitude: Double = 15.3694,
    val longitude: Double = 44.1910,
    val timeZoneId: String = "Asia/Aden",
    val method: String = "UMM_AL_QURA",
    val asrJuristic: String = "shafi",
    val fajrOffset: Long = 0L,
    val maghribOffset: Long = 0L,
    val daylightSavingTime: Boolean = false,
    val use24HourFormat: Boolean = false,
    val useEasternArabicNumerals: Boolean = false
)

data class QuranProgress(
    val id: String = "",
    val userId: String = "",
    val currentPage: Long = 1L,
    val currentSurah: Long = 1L,
    val pagesReadToday: Long = 0L,
    val totalPagesRead: Long = 0L,
    val khatmaTarget: Long = 1L,
    val completedKhatmas: Long = 0L
)

data class QuranBookmark(
    val id: String = "",
    val userId: String = "",
    val page: Long = 1L,
    val surahNumber: Long = 1L,
    val label: String = ""
)

data class AdhkarProgress(
    val id: String = "",
    val userId: String = "",
    val ramadanDay: Long = 1L,
    val tasbeehCount: Long = 0L,
    val totalTasbeeh: Long = 0L,
    val morningDone: Boolean = false,
    val eveningDone: Boolean = false,
    val completedIds: List<String> = emptyList()
)

data class ChallengeRecord(
    val id: String = "",
    val userId: String = "",
    val ramadanDay: Long = 1L,
    val titleEn: String = "",
    val titleAr: String = "",
    val category: String = "Quran",
    val progress: Long = 0L,
    val target: Long = 20L,
    val completed: Boolean = false
)

data class AchievementRecord(
    val id: String = "",
    val userId: String = "",
    val code: String = "",
    val titleEn: String = "",
    val titleAr: String = "",
    val unlocked: Boolean = false
)

data class NotificationSettings(
    val id: String = "",
    val userId: String = "",
    val suhoorEnabled: Boolean = true,
    val prayersEnabled: Boolean = true,
    val quranEnabled: Boolean = true,
    val adhkarEnabled: Boolean = true,
    val tasksEnabled: Boolean = true,
    val adhanSoundEnabled: Boolean = true,
    val salawatEnabled: Boolean = true,
    val salawatIntervalHours: Long = 2L,
    val leadMinutes: Long = 15L,
    val preAdhanMinutes: Long = 0L,
    val silentAfterAdhanMinutes: Long = 0L,
    val selectedMuezzinId: String = "makkah_mulla",
    val uiSoundVolume: Float = 0.55f,
    val quietStartHour: Long = 0L,
    val quietEndHour: Long = 3L,
    val language: String = "ar"
)

data class MealPlanItem(
    val id: String = "",
    val userId: String = "",
    val ramadanDay: Long = 1L,
    val mealType: String = "iftar",
    val title: String = "",
    val prepMinutes: Long = 45L,
    val notes: String = ""
)

data class ShoppingItem(
    val id: String = "",
    val userId: String = "",
    val name: String = "",
    val quantity: String = "1",
    val purchased: Boolean = false
)

data class SleepRecord(
    val id: String = "",
    val userId: String = "",
    val ramadanDay: Long = 1L,
    val bedMinutes: Long = 1380L,
    val wakeMinutes: Long = 240L,
    val napMinutes: Long = 45L,
    val qualityScore: Long = 85L
)

data class CharityRecord(
    val id: String = "",
    val userId: String = "",
    val ramadanDay: Long = 1L,
    val title: String = "",
    val amount: Double = 0.0,
    val currency: String = "USD",
    val category: String = "Sadaqah"
)

data class StatisticsSummary(
    val id: String = "",
    val userId: String = "",
    val completedDays: Long = 0L,
    val streakDays: Long = 0L,
    val totalActivitiesCompleted: Long = 0L,
    val totalQuranPages: Long = 0L,
    val weeklyCompletionRates: List<Long> = listOf(0, 0, 0, 0, 0, 0, 0)
)

data class CityPreset(
    val nameEn: String,
    val nameAr: String,
    val countryEn: String,
    val countryAr: String,
    val latitude: Double,
    val longitude: Double,
    val timeZoneId: String,
    val defaultMethod: String
)

data class PrayerTimesResult(
    val fajrMinutes: Int,
    val sunriseMinutes: Int,
    val dhuhrMinutes: Int,
    val asrMinutes: Int,
    val maghribMinutes: Int,
    val ishaMinutes: Int,
    val methodNameEn: String,
    val methodNameAr: String
)

data class SurahInfo(
    val number: Int,
    val nameAr: String,
    val nameEn: String,
    val ayahCount: Int,
    val startPage: Int,
    val endPage: Int,
    val juz: Int,
    val isMakki: Boolean
)

data class QuranAyah(
    val surahNumber: Int,
    val ayahNumber: Int,
    val textAr: String,
    val translationEn: String,
    val page: Int
)

data class AdhkarItem(
    val id: String,
    val category: String,
    val textAr: String,
    val translationEn: String,
    val sourceAr: String,
    val sourceEn: String,
    val repeatCount: Int
)

data class AiScheduleProposal(
    val summary: String,
    val updatedItems: List<DailyScheduleItem>
)

data class AiChatMessage(
    val id: String,
    val isUser: Boolean,
    val text: String,
    val proposal: AiScheduleProposal? = null
)

sealed interface UiState<out T> {
    data object Idle : UiState<Nothing>
    data object Loading : UiState<Nothing>
    data class Streaming<T>(val partial: T) : UiState<T>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}
