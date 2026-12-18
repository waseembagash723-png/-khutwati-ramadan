package com.example.ui

import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.firebase.AiAssistantRepository
import com.example.data.local.BookmarkEntity
import com.example.data.local.ChallengeEntity
import com.example.data.local.CharityEntity
import com.example.data.local.KhutwatiDatabase
import com.example.data.local.LocalAppState
import com.example.data.local.MealEntity
import com.example.data.local.PreferencesStore
import com.example.data.local.ScheduleEntity
import com.example.data.local.ShoppingEntity
import com.example.data.local.SleepEntity
import com.example.data.local.TaskEntity
import com.example.domain.model.AdhkarProgress
import com.example.domain.model.AiChatMessage
import com.example.domain.model.AiScheduleProposal
import com.example.domain.model.AppLanguage
import com.example.domain.model.ChallengeRecord
import com.example.domain.model.CharityRecord
import com.example.domain.model.CityPreset
import com.example.domain.model.DailyScheduleItem
import com.example.domain.model.DailyTask
import com.example.domain.model.MealPlanItem
import com.example.domain.model.NotificationSettings
import com.example.domain.model.PrayerSettings
import com.example.domain.model.PrayerTimesResult
import com.example.domain.model.QuranBookmark
import com.example.domain.model.QuranProgress
import com.example.domain.model.ScheduleStatus
import com.example.domain.model.ShoppingItem
import com.example.domain.model.SleepRecord
import com.example.domain.model.UiState
import com.example.domain.model.UserPreferences
import com.example.domain.model.UserProfile
import com.example.domain.services.HijriCalendarService
import com.example.domain.services.HijriDate
import com.example.domain.services.NetworkMonitor
import com.example.domain.services.NotificationScheduler
import com.example.domain.services.PrayerTimeCalculator
import com.example.domain.services.QuranCatalog
import com.example.domain.services.RamadanSchedulingEngine
import com.example.domain.services.ReadyPlanPreset
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.content
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.TimeZone

data class CountdownState(
    val iftarHours: Int = 0,
    val iftarMinutes: Int = 0,
    val iftarSeconds: Int = 0,
    val nextPrayerNameEn: String = "Maghrib",
    val nextPrayerNameAr: String = "المغرب",
    val nextPrayerTimeEn: String = "06:20 PM",
    val nextPrayerTimeAr: String = "06:20 م",
    val nextPrayerCountdown: String = "00:00:00",
    val currentTimeMinutes: Int = 0,
    val hijriDate: HijriDate = HijriDate(1, 9, 1446),
    val ramadanDay: Int = 1,
    val gregorianDateEn: String = "",
    val gregorianDateAr: String = ""
)

data class DashboardUiBundle(
    val localState: LocalAppState = LocalAppState(),
    val schedule: List<DailyScheduleItem> = emptyList(),
    val tasks: List<DailyTask> = emptyList(),
    val bookmarks: List<QuranBookmark> = emptyList(),
    val challenges: List<ChallengeRecord> = emptyList(),
    val meals: List<MealPlanItem> = emptyList(),
    val shopping: List<ShoppingItem> = emptyList(),
    val sleepRecords: List<SleepRecord> = emptyList(),
    val charityRecords: List<CharityRecord> = emptyList(),
    val prayerTimes: PrayerTimesResult = PrayerTimeCalculator.calculate(PrayerSettings(), Calendar.getInstance()),
    val countdown: CountdownState = CountdownState(),
    val selectedDay: Int = 1,
    val syncStatusError: String? = null,
    val isOnline: Boolean = true
)

class KhutwatiViewModel(
    private val appContext: Context,
    private val prefsStore: PreferencesStore,
    private val db: KhutwatiDatabase,
    private val aiRepo: AiAssistantRepository
) : ViewModel() {

    private val dao = db.dao()
    private val activeUid: String = "local"

    private val _selectedDay = MutableStateFlow(1)
    private val _syncError = MutableStateFlow<String?>(null)

    private val tickerFlow = flow {
        while (true) {
            emit(System.currentTimeMillis())
            delay(1000L)
        }
    }

    private val _aiMessages = MutableStateFlow<List<AiChatMessage>>(emptyList())
    val aiMessages: StateFlow<List<AiChatMessage>> = _aiMessages.asStateFlow()

    private val _aiState = MutableStateFlow<UiState<String>>(UiState.Idle)
    val aiState: StateFlow<UiState<String>> = _aiState.asStateFlow()

    private val _exportJson = MutableStateFlow<String?>(null)
    val exportJson: StateFlow<String?> = _exportJson.asStateFlow()

    private val isOnlineFlow: StateFlow<Boolean> = NetworkMonitor.observeIsOnline(appContext)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = NetworkMonitor.isCurrentlyOnline(appContext)
        )

    private val aiHistory = mutableListOf<Content>()

    val bundle: StateFlow<DashboardUiBundle> = combine(
        prefsStore.stateFlow,
        dao.observeAllSchedule(),
        dao.observeTasks(),
        dao.observeBookmarks(),
        dao.observeChallenges()
    ) { local, sched, tasks, bms, chals ->
        PartialOne(local, sched, tasks, bms, chals)
    }.combine(
        combine(
            dao.observeMeals(),
            dao.observeShopping(),
            dao.observeSleep(),
            dao.observeCharity(),
            _selectedDay
        ) { meals, shop, sleep, charity, day ->
            PartialTwo(meals, shop, sleep, charity, day)
        }
    ) { p1, p2 ->
        p1 to p2
    }.combine(tickerFlow) { (p1, p2), nowMs ->
        Triple(p1, p2, nowMs)
    }.combine(isOnlineFlow) { (p1, p2, nowMs), online ->
        val tz = runCatching { TimeZone.getTimeZone(p1.local.prayerSettings.timeZoneId) }
            .getOrElse { TimeZone.getDefault() }
        val cal = Calendar.getInstance(tz).apply { timeInMillis = nowMs }
        val offset = p1.local.profile.ramadanStartOffset.toInt()
        val totalDays = p1.local.profile.ramadanDaysCount.toInt().coerceIn(29, 30)
        val hijri = HijriCalendarService.gregorianToHijri(cal, offset)
        val currentRamadanDay = HijriCalendarService.currentRamadanDay(cal, offset, totalDays)
        val prayers = PrayerTimeCalculator.calculate(p1.local.prayerSettings, cal)
        val countdown = computeCountdown(cal, prayers, hijri, currentRamadanDay, p1.local.prayerSettings)

        DashboardUiBundle(
            localState = p1.local,
            schedule = p1.sched.map { it.toDomain(activeUid) },
            tasks = p1.tasks.map { it.toDomain(activeUid) },
            bookmarks = p1.bms.map { it.toDomain(activeUid) },
            challenges = p1.chals.map { it.toDomain(activeUid) },
            meals = p2.meals.map { it.toDomain(activeUid) },
            shopping = p2.shop.map { it.toDomain(activeUid) },
            sleepRecords = p2.sleep.map { it.toDomain(activeUid) },
            charityRecords = p2.charity.map { it.toDomain(activeUid) },
            prayerTimes = prayers,
            countdown = countdown,
            selectedDay = p2.day.coerceIn(1, totalDays),
            syncStatusError = _syncError.value,
            isOnline = online
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = DashboardUiBundle(isOnline = NetworkMonitor.isCurrentlyOnline(appContext))
    )

    init {
        seedDefaultsIfNeeded()
    }

    private fun seedDefaultsIfNeeded() {
        viewModelScope.launch {
            val local = prefsStore.stateFlow.first()
            val existingSchedule = dao.observeAllSchedule().first()
            if (existingSchedule.isEmpty()) {
                val startCal = HijriCalendarService.findNextRamadanStart(
                    Calendar.getInstance(),
                    local.profile.ramadanStartOffset.toInt()
                )
                val items = RamadanSchedulingEngine.generate30DayPlan(
                    userId = activeUid,
                    preferences = local.preferences,
                    prayerSettings = local.prayerSettings,
                    ramadanStartCal = startCal,
                    totalDays = local.profile.ramadanDaysCount.toInt().coerceIn(29, 30)
                )
                dao.upsertScheduleItems(items.map { it.toEntity() })
            }
            val refreshed = prefsStore.stateFlow.first()
            val todayCal = Calendar.getInstance()
            val prayers = PrayerTimeCalculator.calculate(refreshed.prayerSettings, todayCal)
            NotificationScheduler.scheduleDailyReminders(
                appContext,
                prayers,
                refreshed.notificationSettings,
                if (refreshed.language == AppLanguage.AR) refreshed.profile.city else refreshed.prayerSettings.cityName,
                refreshed.language == AppLanguage.AR
            )
            val existingChallenges = dao.observeChallenges().first()
            if (existingChallenges.isEmpty()) {
                dao.upsertChallenges(defaultChallenges())
            }
            val existingMeals = dao.observeMeals().first()
            if (existingMeals.isEmpty()) {
                dao.upsertMeal(MealEntity("meal_suhoor_1", 1, "suhoor", "فول وزبادي وتمر وشوفان / Foul, Yogurt, Dates & Oats", 20, "Hydrating Suhoor"))
                dao.upsertMeal(MealEntity("meal_iftar_1", 1, "iftar", "تمر وماء، شوربة عدس، دجاج مشوي وسلطة / Dates, Lentil Soup, Grilled Chicken & Salad", 45, "Balanced Iftar"))
            }
            val existingShop = dao.observeShopping().first()
            if (existingShop.isEmpty()) {
                dao.upsertShopping(ShoppingEntity("shop_1", "تمر سكري / Sukkari Dates", "2 kg", false))
                dao.upsertShopping(ShoppingEntity("shop_2", "لبن وزبادي / Yogurt & Laban", "4", false))
                dao.upsertShopping(ShoppingEntity("shop_3", "شوفان وعسل / Oats & Honey", "1", false))
            }
        }
    }

    fun selectDay(day: Int) {
        _selectedDay.value = day.coerceIn(1, 30)
    }

    fun setLanguage(language: AppLanguage) {
        viewModelScope.launch {
            prefsStore.setLanguage(language, markChosen = true)
            val state = prefsStore.stateFlow.first()
            val updatedProfile = state.profile.copy(language = language.code)
            val updatedPrefs = state.preferences.copy(language = language.code)
            prefsStore.saveProfile(updatedProfile)
            prefsStore.savePreferences(updatedPrefs)
        }
    }

    fun setDarkMode(enabled: Boolean) {
        viewModelScope.launch {
            prefsStore.setDarkMode(enabled)
        }
    }

    fun completeOnboardingAndGeneratePlan(
        profile: UserProfile,
        preferences: UserPreferences,
        prayerSettings: PrayerSettings,
        approved: Boolean
    ) {
        viewModelScope.launch {
            val finalPrefs = preferences.copy(onboardingDone = true)
            prefsStore.saveProfile(profile)
            prefsStore.savePreferences(finalPrefs, approved = approved)
            prefsStore.savePrayerSettings(prayerSettings)
            regenerate30DayPlanInternal(profile, finalPrefs, prayerSettings)
        }
    }

    fun regeneratePlan() {
        viewModelScope.launch {
            val local = prefsStore.stateFlow.first()
            regenerate30DayPlanInternal(local.profile, local.preferences, local.prayerSettings)
        }
    }

    fun resetPlanToDefaults() {
        viewModelScope.launch {
            val local = prefsStore.stateFlow.first()
            val resetPrefs = UserPreferences(
                language = local.language.code,
                darkMode = local.darkMode,
                onboardingDone = true
            )
            prefsStore.savePreferences(resetPrefs, approved = true)
            regenerate30DayPlanInternal(local.profile, resetPrefs, local.prayerSettings)
        }
    }

    private suspend fun regenerate30DayPlanInternal(
        profile: UserProfile,
        preferences: UserPreferences,
        prayerSettings: PrayerSettings
    ) {
        val tasks = dao.observeTasks().first().map { it.toDomain(activeUid) }
        val startCal = HijriCalendarService.findNextRamadanStart(
            Calendar.getInstance(),
            profile.ramadanStartOffset.toInt()
        )
        val items = RamadanSchedulingEngine.generate30DayPlan(
            userId = activeUid,
            preferences = preferences,
            prayerSettings = prayerSettings,
            ramadanStartCal = startCal,
            totalDays = profile.ramadanDaysCount.toInt().coerceIn(29, 30),
            customTasks = tasks
        )
        dao.clearSchedule()
        dao.upsertScheduleItems(items.map { it.toEntity() })
        val prayers = PrayerTimeCalculator.calculate(prayerSettings, Calendar.getInstance())
        NotificationScheduler.scheduleDailyReminders(
            appContext,
            prayers,
            prefsStore.stateFlow.first().notificationSettings,
            if (profile.language == AppLanguage.AR.code) profile.city else prayerSettings.cityName,
            profile.language == AppLanguage.AR.code
        )
    }

    fun applyReadyPlan(preset: ReadyPlanPreset) {
        viewModelScope.launch {
            val local = prefsStore.stateFlow.first()
            val updatedPrefs = local.preferences.copy(
                khatmaTarget = preset.khatmaTarget.toLong(),
                intensity = preset.intensity,
                workStartMinutes = preset.workStartMinutes,
                workEndMinutes = preset.workEndMinutes,
                wakeTimeMinutes = preset.wakeTimeMinutes,
                sleepTimeMinutes = preset.sleepTimeMinutes,
                studyMode = preset.studyMode,
                workFromHome = preset.workFromHome,
                goals = preset.goals,
                onboardingDone = true
            )
            val updatedQuran = local.quranProgress.copy(khatmaTarget = preset.khatmaTarget.toLong())
            prefsStore.savePreferences(updatedPrefs, approved = true)
            prefsStore.saveQuranProgress(updatedQuran)
            regenerate30DayPlanInternal(local.profile, updatedPrefs, local.prayerSettings)
        }
    }

    fun toggleScheduleStatus(item: DailyScheduleItem, newStatus: ScheduleStatus) {
        viewModelScope.launch {
            val updated = item.copy(status = newStatus.raw)
            dao.upsertScheduleItems(listOf(updated.toEntity()))

            // If completed Quran activity, increment daily pages
            if (newStatus == ScheduleStatus.COMPLETED && item.quranPages > 0 && item.status != ScheduleStatus.COMPLETED.raw) {
                logQuranPages(item.quranPages.toInt())
            }
        }
    }

    fun rescheduleMissedActivity(item: DailyScheduleItem) {
        viewModelScope.launch {
            val dayItems = dao.observeAllSchedule().first()
                .filter { it.ramadanDay == item.ramadanDay.toInt() }
                .map { it.toDomain(activeUid) }
            val nowMin = bundle.value.countdown.currentTimeMinutes
            val moved = RamadanSchedulingEngine.rescheduleMissedActivity(item, dayItems, nowMin)
            if (moved != null) {
                dao.upsertScheduleItems(listOf(moved.toEntity()))
            }
        }
    }

    fun updateScheduleItemTimes(item: DailyScheduleItem, titleEn: String, titleAr: String, startMin: Int, endMin: Int) {
        viewModelScope.launch {
            val updated = item.copy(
                titleEn = titleEn,
                titleAr = titleAr,
                startMinutes = startMin.toLong().coerceIn(0L, 1430L),
                endMinutes = endMin.toLong().coerceIn((startMin + 10).toLong(), 1440L)
            )
            dao.upsertScheduleItems(listOf(updated.toEntity()))
        }
    }

    fun saveTask(task: DailyTask) {
        viewModelScope.launch {
            val id = task.id.ifBlank { "task_${System.currentTimeMillis()}" }
            val finalized = task.copy(id = id, userId = activeUid)
            dao.upsertTask(finalized.toEntity())
            val local = prefsStore.stateFlow.first()
            regenerate30DayPlanInternal(local.profile, local.preferences, local.prayerSettings)
        }
    }

    fun toggleTaskCompleted(task: DailyTask) {
        viewModelScope.launch {
            val updated = task.copy(completed = !task.completed)
            dao.upsertTask(updated.toEntity())
        }
    }

    fun deleteTask(taskId: String) {
        viewModelScope.launch {
            dao.deleteTask(taskId)
        }
    }

    fun selectCityPreset(preset: CityPreset) {
        viewModelScope.launch {
            val current = prefsStore.stateFlow.first().prayerSettings
            val updated = current.copy(
                cityName = preset.nameEn,
                countryName = preset.countryEn,
                latitude = preset.latitude,
                longitude = preset.longitude,
                timeZoneId = preset.timeZoneId,
                method = preset.defaultMethod
            )
            prefsStore.savePrayerSettings(updated)
            val profile = prefsStore.stateFlow.first().profile.copy(
                city = if (bundle.value.localState.language == AppLanguage.AR) preset.nameAr else preset.nameEn,
                country = if (bundle.value.localState.language == AppLanguage.AR) preset.countryAr else preset.countryEn
            )
            prefsStore.saveProfile(profile)
            regeneratePlan()
        }
    }

    fun updatePrayerCoordinates(lat: Double, lon: Double, cityName: String) {
        viewModelScope.launch {
            val current = prefsStore.stateFlow.first().prayerSettings
            val updated = current.copy(
                latitude = lat,
                longitude = lon,
                cityName = cityName,
                timeZoneId = TimeZone.getDefault().id
            )
            prefsStore.savePrayerSettings(updated)
            regeneratePlan()
        }
    }

    fun updatePrayerSettings(settings: PrayerSettings) {
        viewModelScope.launch {
            prefsStore.savePrayerSettings(settings)
            regeneratePlan()
        }
    }

    fun setHijriDayOffset(offset: Int) {
        viewModelScope.launch {
            val current = prefsStore.stateFlow.first().profile
            prefsStore.saveProfile(current.copy(ramadanStartOffset = offset.coerceIn(-2, 2).toLong()))
        }
    }

    fun logQuranPages(pagesDelta: Int, targetPage: Int? = null) {
        viewModelScope.launch {
            val current = prefsStore.stateFlow.first().quranProgress
            val newPage = (targetPage ?: (current.currentPage.toInt() + pagesDelta)).coerceIn(1, 604)
            val newTotal = (current.totalPagesRead + pagesDelta).coerceAtLeast(0L)
            val khatmas = newTotal / 604L
            val surah = QuranCatalog.surahByPage(newPage).number.toLong()
            val updated = current.copy(
                currentPage = newPage.toLong(),
                currentSurah = surah,
                pagesReadToday = (current.pagesReadToday + pagesDelta).coerceAtLeast(0L),
                totalPagesRead = newTotal,
                completedKhatmas = khatmas
            )
            prefsStore.saveQuranProgress(updated)
            // Also advance today's Quran challenge
            val chals = dao.observeChallenges().first()
            chals.firstOrNull { it.category == "Quran" && it.ramadanDay == bundle.value.countdown.ramadanDay }?.let { ch ->
                val newProg = (ch.progress + pagesDelta).coerceAtMost(ch.target)
                val updatedCh = ch.copy(progress = newProg, completed = newProg >= ch.target)
                dao.upsertChallenges(listOf(updatedCh))
            }
        }
    }

    fun jumpToQuranPage(page: Int) {
        viewModelScope.launch {
            val current = prefsStore.stateFlow.first().quranProgress
            val clamped = page.coerceIn(1, 604)
            val surah = QuranCatalog.surahByPage(clamped).number.toLong()
            val updated = current.copy(currentPage = clamped.toLong(), currentSurah = surah)
            prefsStore.saveQuranProgress(updated)
        }
    }

    fun updateKhatmaTarget(khatmaTarget: Int) {
        viewModelScope.launch {
            val target = khatmaTarget.coerceIn(1, 10).toLong()
            val local = prefsStore.stateFlow.first()
            val updatedQuran = local.quranProgress.copy(khatmaTarget = target)
            val updatedPrefs = local.preferences.copy(khatmaTarget = target)
            prefsStore.saveQuranProgress(updatedQuran)
            prefsStore.savePreferences(updatedPrefs)
            regenerate30DayPlanInternal(local.profile, updatedPrefs, local.prayerSettings)
        }
    }

    fun addBookmark(page: Int, label: String) {
        viewModelScope.launch {
            val surah = QuranCatalog.surahByPage(page).number
            val id = "bm_${page}_${System.currentTimeMillis()}"
            dao.upsertBookmark(BookmarkEntity(id, page, surah, label))
        }
    }

    fun deleteBookmark(id: String) {
        viewModelScope.launch {
            dao.deleteBookmark(id)
        }
    }

    fun incrementTasbeeh() {
        viewModelScope.launch {
            val current = prefsStore.stateFlow.first().adhkarProgress
            val updated = current.copy(
                ramadanDay = bundle.value.countdown.ramadanDay.toLong(),
                tasbeehCount = current.tasbeehCount + 1L,
                totalTasbeeh = current.totalTasbeeh + 1L
            )
            prefsStore.saveAdhkarProgress(updated)
        }
    }

    fun resetTasbeeh() {
        viewModelScope.launch {
            val current = prefsStore.stateFlow.first().adhkarProgress
            val updated = current.copy(tasbeehCount = 0L)
            prefsStore.saveAdhkarProgress(updated)
        }
    }

    fun toggleAdhkarCompleted(dhikrId: String) {
        viewModelScope.launch {
            val current = prefsStore.stateFlow.first().adhkarProgress
            val list = current.completedIds.toMutableList()
            if (dhikrId in list) list.remove(dhikrId) else list.add(dhikrId)
            val updated = current.copy(
                ramadanDay = bundle.value.countdown.ramadanDay.toLong(),
                completedIds = list
            )
            prefsStore.saveAdhkarProgress(updated)
        }
    }

    fun incrementChallenge(challenge: ChallengeRecord) {
        viewModelScope.launch {
            val next = (challenge.progress + 1L).coerceAtMost(challenge.target)
            val updated = challenge.copy(progress = next, completed = next >= challenge.target)
            dao.upsertChallenges(listOf(updated.toEntity()))
        }
    }

    fun saveMeal(meal: MealPlanItem) {
        viewModelScope.launch {
            val id = meal.id.ifBlank { "meal_${System.currentTimeMillis()}" }
            val finalized = meal.copy(id = id, userId = activeUid)
            dao.upsertMeal(finalized.toEntity())
        }
    }

    fun deleteMeal(id: String) {
        viewModelScope.launch {
            dao.deleteMeal(id)
        }
    }

    fun saveShoppingItem(item: ShoppingItem) {
        viewModelScope.launch {
            val id = item.id.ifBlank { "shop_${System.currentTimeMillis()}" }
            val finalized = item.copy(id = id, userId = activeUid)
            dao.upsertShopping(finalized.toEntity())
        }
    }

    fun deleteShoppingItem(id: String) {
        viewModelScope.launch {
            dao.deleteShopping(id)
        }
    }

    fun saveSleepRecord(bedMin: Int, wakeMin: Int, napMin: Int) {
        viewModelScope.launch {
            val day = bundle.value.countdown.ramadanDay
            val id = "sleep_$day"
            val rec = SleepRecord(id, activeUid, day.toLong(), bedMin.toLong(), wakeMin.toLong(), napMin.toLong(), 88L)
            dao.upsertSleep(rec.toEntity())

            val prefs = prefsStore.stateFlow.first().preferences.copy(
                wakeTimeMinutes = wakeMin.toLong(),
                sleepTimeMinutes = bedMin.toLong()
            )
            prefsStore.savePreferences(prefs)
            regeneratePlan()
        }
    }

    fun addCharityRecord(title: String, amount: Double, currency: String, category: String) {
        viewModelScope.launch {
            val day = bundle.value.countdown.ramadanDay
            val id = "charity_${System.currentTimeMillis()}"
            val rec = CharityRecord(id, activeUid, day.toLong(), title, amount, currency, category)
            dao.upsertCharity(rec.toEntity())
        }
    }

    fun deleteCharityRecord(id: String) {
        viewModelScope.launch {
            dao.deleteCharity(id)
        }
    }

    fun saveNotificationSettings(settings: NotificationSettings) {
        viewModelScope.launch {
            prefsStore.saveNotificationSettings(settings)
            val snap = bundle.value
            val isAr = snap.localState.language == AppLanguage.AR
            NotificationScheduler.scheduleDailyReminders(
                appContext,
                snap.prayerTimes,
                settings,
                if (isAr) snap.localState.profile.city else snap.localState.prayerSettings.cityName,
                isAr
            )
        }
    }

    fun playBellChime() {
        NotificationScheduler.playBellChime(appContext)
    }

    fun triggerTestNotification(title: String, body: String): Boolean {
        return NotificationScheduler.sendInstantTestReminder(
            appContext,
            bundle.value.localState.notificationSettings,
            title,
            body,
            isPrayer = true
        )
    }

    fun triggerSalawatNotification(): Boolean {
        val b = bundle.value
        val isAr = b.localState.language == AppLanguage.AR
        return NotificationScheduler.sendSalawatReminderNow(
            appContext,
            isArabic = isAr,
            withSound = b.localState.notificationSettings.adhanSoundEnabled
        )
    }

    fun triggerDhikrNotification(): Boolean {
        val b = bundle.value
        val isAr = b.localState.language == AppLanguage.AR
        return NotificationScheduler.sendDhikrReminderNow(
            appContext,
            isArabic = isAr,
            withSound = b.localState.notificationSettings.adhanSoundEnabled
        )
    }

    fun updateRamadanDayOffset(offset: Int, daysCount: Int) {
        viewModelScope.launch {
            val current = prefsStore.stateFlow.first().profile
            val updated = current.copy(
                ramadanStartOffset = offset.toLong().coerceIn(-2L, 2L),
                ramadanDaysCount = daysCount.toLong().coerceIn(29L, 30L)
            )
            prefsStore.saveProfile(updated)
        }
    }

    fun sendAiMessage(userText: String, proposeSchedule: Boolean = false) {
        val trimmed = userText.trim()
        if (trimmed.isEmpty()) return
        val snap = bundle.value
        val msgId = "user_${System.currentTimeMillis()}"
        _aiMessages.value = _aiMessages.value + AiChatMessage(msgId, true, trimmed)
        _aiState.value = UiState.Loading

        val todaySchedule = snap.schedule.filter { it.ramadanDay.toInt() == snap.selectedDay }
        val wantsScheduleChange = proposeSchedule ||
            listOf("schedule", "plan", "adjust", "last ten", "miss", "جدول", "خطت", "عدل", "العشر", "تنظيم").any {
                trimmed.lowercase().contains(it)
            }

        fun emitOfflineFallback(replyIdToUpdate: String? = null) {
            if (wantsScheduleChange) {
                val proposal = aiRepo.generateOfflineScheduleProposal(
                    userId = activeUid,
                    ramadanDay = snap.selectedDay,
                    language = snap.localState.language,
                    preferences = snap.localState.preferences,
                    prayers = snap.prayerTimes,
                    userMessage = trimmed
                )
                _aiMessages.value = _aiMessages.value + AiChatMessage(
                    id = "ai_${System.currentTimeMillis()}",
                    isUser = false,
                    text = proposal.summary,
                    proposal = proposal
                )
                _aiState.value = UiState.Success(proposal.summary)
            } else {
                val offlineText = aiRepo.generateOfflineReply(
                    userMessage = trimmed,
                    language = snap.localState.language,
                    ramadanDay = snap.selectedDay,
                    preferences = snap.localState.preferences,
                    prayers = snap.prayerTimes,
                    todaySchedule = todaySchedule,
                    quran = snap.localState.quranProgress
                )
                if (replyIdToUpdate != null) {
                    _aiMessages.value = _aiMessages.value.map {
                        if (it.id == replyIdToUpdate) it.copy(text = offlineText) else it
                    }
                } else {
                    _aiMessages.value = _aiMessages.value + AiChatMessage(
                        id = "ai_${System.currentTimeMillis()}",
                        isUser = false,
                        text = offlineText
                    )
                }
                _aiState.value = UiState.Success(offlineText)
            }
        }

        viewModelScope.launch {
            if (!snap.isOnline) {
                emitOfflineFallback()
                return@launch
            }

            var pendingReplyId: String? = null
            try {
                val contextPrompt = aiRepo.buildContextPrompt(
                    userMessage = trimmed,
                    language = snap.localState.language,
                    ramadanDay = snap.selectedDay,
                    preferences = snap.localState.preferences,
                    prayers = snap.prayerTimes,
                    todaySchedule = todaySchedule,
                    quran = snap.localState.quranProgress
                )

                if (wantsScheduleChange) {
                    val proposal = aiRepo.proposeScheduleAdjustment(activeUid, snap.selectedDay, contextPrompt)
                    _aiMessages.value = _aiMessages.value + AiChatMessage(
                        id = "ai_${System.currentTimeMillis()}",
                        isUser = false,
                        text = proposal.summary,
                        proposal = proposal
                    )
                    _aiState.value = UiState.Success(proposal.summary)
                } else {
                    val replyId = "ai_${System.currentTimeMillis()}"
                    pendingReplyId = replyId
                    _aiMessages.value = _aiMessages.value + AiChatMessage(replyId, false, "")
                    val fullReply = aiRepo.streamChatReply(
                        history = aiHistory.toList(),
                        contextualPrompt = contextPrompt
                    ) { partial ->
                        _aiState.value = UiState.Streaming(partial)
                        _aiMessages.value = _aiMessages.value.map {
                            if (it.id == replyId) it.copy(text = partial) else it
                        }
                    }
                    if (fullReply.isNotBlank()) {
                        aiHistory.add(content("user") { text(trimmed) })
                        aiHistory.add(content("model") { text(fullReply) })
                        _aiState.value = UiState.Success(fullReply)
                    } else {
                        emitOfflineFallback(replyId)
                    }
                }
            } catch (e: TimeoutCancellationException) {
                Log.w("KhutwatiVM", "AI timed out; falling back to offline smart planner", e)
                emitOfflineFallback(pendingReplyId)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w("KhutwatiVM", "AI call failed; falling back to offline smart planner", e)
                emitOfflineFallback(pendingReplyId)
            }
        }
    }

    fun applyAiProposal(proposal: AiScheduleProposal) {
        viewModelScope.launch {
            val targetDay = proposal.updatedItems.firstOrNull()?.ramadanDay?.toInt() ?: bundle.value.selectedDay
            val existingOtherDays = dao.observeAllSchedule().first().filter { it.ramadanDay != targetDay }
            dao.clearSchedule()
            dao.upsertScheduleItems(existingOtherDays + proposal.updatedItems.map { it.toEntity() })
        }
    }

    fun exportUserData() {
        viewModelScope.launch {
            _exportJson.value = localExportFallback()
        }
    }

    fun clearExportDialog() {
        _exportJson.value = null
    }

    fun deleteAllData() {
        viewModelScope.launch {
            dao.nukeSchedule()
            dao.nukeTasks()
            dao.nukeBookmarks()
            dao.nukeChallenges()
            dao.nukeMeals()
            dao.nukeShopping()
            dao.nukeSleep()
            dao.nukeCharity()
            prefsStore.clearAll()
            seedDefaultsIfNeeded()
        }
    }

    private fun localExportFallback(): String {
        val b = bundle.value
        return """
            {
              "name": "${b.localState.profile.displayName}",
              "city": "${b.localState.prayerSettings.cityName}",
              "quranPage": ${b.localState.quranProgress.currentPage},
              "totalPagesRead": ${b.localState.quranProgress.totalPagesRead},
              "scheduleCount": ${b.schedule.size},
              "tasksCount": ${b.tasks.size}
            }
        """.trimIndent()
    }

    private fun computeCountdown(
        cal: Calendar,
        prayers: PrayerTimesResult,
        hijri: HijriDate,
        ramadanDay: Int,
        prayerSettings: PrayerSettings
    ): CountdownState {
        val nowSec = cal.get(Calendar.HOUR_OF_DAY) * 3600 +
            cal.get(Calendar.MINUTE) * 60 +
            cal.get(Calendar.SECOND)

        val maghribSec = prayers.maghribMinutes * 60
        val iftarDiffSec = if (maghribSec >= nowSec) {
            maghribSec - nowSec
        } else {
            (86400 - nowSec) + maghribSec
        }

        val slots = listOf(
            Triple(prayers.fajrMinutes, "Fajr", "الفجر"),
            Triple(prayers.sunriseMinutes, "Sunrise", "الشروق"),
            Triple(prayers.dhuhrMinutes, "Dhuhr", "الظهر"),
            Triple(prayers.asrMinutes, "Asr", "العصر"),
            Triple(prayers.maghribMinutes, "Maghrib", "المغرب"),
            Triple(prayers.ishaMinutes, "Isha", "العشاء")
        )
        val next = slots.firstOrNull { it.first * 60 > nowSec } ?: slots.first()
        val nextDiffSec = if (next.first * 60 >= nowSec) {
            next.first * 60 - nowSec
        } else {
            (86400 - nowSec) + next.first * 60
        }
        val nh = nextDiffSec / 3600
        val nm = (nextDiffSec % 3600) / 60
        val ns = nextDiffSec % 60
        val rawCd = "%02d:%02d:%02d".format(java.util.Locale.US, nh, nm, ns)

        return CountdownState(
            iftarHours = iftarDiffSec / 3600,
            iftarMinutes = (iftarDiffSec % 3600) / 60,
            iftarSeconds = iftarDiffSec % 60,
            nextPrayerNameEn = next.second,
            nextPrayerNameAr = next.third,
            nextPrayerTimeEn = PrayerTimeCalculator.formatClockMinutes(
                next.first, false, prayerSettings.use24HourFormat, prayerSettings.useEasternArabicNumerals, includeSuffix = true
            ),
            nextPrayerTimeAr = PrayerTimeCalculator.formatClockMinutes(
                next.first, true, prayerSettings.use24HourFormat, prayerSettings.useEasternArabicNumerals, includeSuffix = true
            ),
            nextPrayerCountdown = if (prayerSettings.useEasternArabicNumerals) PrayerTimeCalculator.toEasternArabicDigits(rawCd) else rawCd,
            currentTimeMinutes = nowSec / 60,
            hijriDate = hijri,
            ramadanDay = ramadanDay,
            gregorianDateEn = HijriCalendarService.formatGregorianDate(cal, false),
            gregorianDateAr = HijriCalendarService.formatGregorianDate(cal, true)
        )
    }

    private fun defaultChallenges(): List<ChallengeEntity> = listOf(
        ChallengeEntity("ch_1", 1, "Complete 20 pages of the Quran", "أكمل قراءة 20 صفحة من القرآن", "Quran", 0, 20, false),
        ChallengeEntity("ch_2", 1, "Maintain all 5 daily prayers on time", "المحافظة على الصلوات الخمس في وقتها", "Prayer", 3, 5, false),
        ChallengeEntity("ch_3", 1, "Recite Morning & Evening Adhkar", "قراءة أذكار الصباح والمساء", "Adhkar", 1, 2, false),
        ChallengeEntity("ch_4", 1, "Give daily charity, even a small amount", "التصدق ولو بالقليل اليوم", "Charity", 0, 1, false),
        ChallengeEntity("ch_5", 1, "Connect kindly with family or parents", "صلة الرحم وبر الوالدين", "Family", 0, 1, false)
    )

    private data class PartialOne(
        val local: LocalAppState,
        val sched: List<ScheduleEntity>,
        val tasks: List<TaskEntity>,
        val bms: List<BookmarkEntity>,
        val chals: List<ChallengeEntity>
    )

    private data class PartialTwo(
        val meals: List<MealEntity>,
        val shop: List<ShoppingEntity>,
        val sleep: List<SleepEntity>,
        val charity: List<CharityEntity>,
        val day: Int
    )
}

private fun ScheduleEntity.toDomain(uid: String) = DailyScheduleItem(
    id = id, userId = uid, ramadanDay = ramadanDay.toLong(),
    titleEn = titleEn, titleAr = titleAr, category = category,
    startMinutes = startMinutes.toLong(), endMinutes = endMinutes.toLong(),
    status = status, quranPages = quranPages.toLong()
)

private fun DailyScheduleItem.toEntity() = ScheduleEntity(
    id = id, ramadanDay = ramadanDay.toInt(),
    titleEn = titleEn, titleAr = titleAr, category = category,
    startMinutes = startMinutes.toInt(), endMinutes = endMinutes.toInt(),
    status = status, quranPages = quranPages.toInt()
)

private fun TaskEntity.toDomain(uid: String) = DailyTask(
    id = id, userId = uid, title = title, notes = notes,
    category = category, priority = priority, ramadanDay = ramadanDay.toLong(),
    timeMinutes = timeMinutes.toLong(), reminderEnabled = reminderEnabled, completed = completed
)

private fun DailyTask.toEntity() = TaskEntity(
    id = id, title = title, notes = notes,
    category = category, priority = priority, ramadanDay = ramadanDay.toInt(),
    timeMinutes = timeMinutes.toInt(), reminderEnabled = reminderEnabled, completed = completed
)

private fun BookmarkEntity.toDomain(uid: String) = QuranBookmark(
    id = id, userId = uid, page = page.toLong(), surahNumber = surahNumber.toLong(), label = label
)

private fun QuranBookmark.toEntity() = BookmarkEntity(
    id = id, page = page.toInt(), surahNumber = surahNumber.toInt(), label = label
)

private fun ChallengeEntity.toDomain(uid: String) = ChallengeRecord(
    id = id, userId = uid, ramadanDay = ramadanDay.toLong(),
    titleEn = titleEn, titleAr = titleAr, category = category,
    progress = progress.toLong(), target = target.toLong(), completed = completed
)

private fun ChallengeRecord.toEntity() = ChallengeEntity(
    id = id, ramadanDay = ramadanDay.toInt(),
    titleEn = titleEn, titleAr = titleAr, category = category,
    progress = progress.toInt(), target = target.toInt(), completed = completed
)

private fun MealEntity.toDomain(uid: String) = MealPlanItem(
    id = id, userId = uid, ramadanDay = ramadanDay.toLong(),
    mealType = mealType, title = title, prepMinutes = prepMinutes.toLong(), notes = notes
)

private fun MealPlanItem.toEntity() = MealEntity(
    id = id, ramadanDay = ramadanDay.toInt(),
    mealType = mealType, title = title, prepMinutes = prepMinutes.toInt(), notes = notes
)

private fun ShoppingEntity.toDomain(uid: String) = ShoppingItem(
    id = id, userId = uid, name = name, quantity = quantity, purchased = purchased
)

private fun ShoppingItem.toEntity() = ShoppingEntity(
    id = id, name = name, quantity = quantity, purchased = purchased
)

private fun SleepEntity.toDomain(uid: String) = SleepRecord(
    id = id, userId = uid, ramadanDay = ramadanDay.toLong(),
    bedMinutes = bedMinutes.toLong(), wakeMinutes = wakeMinutes.toLong(),
    napMinutes = napMinutes.toLong(), qualityScore = qualityScore.toLong()
)

private fun SleepRecord.toEntity() = SleepEntity(
    id = id, ramadanDay = ramadanDay.toInt(),
    bedMinutes = bedMinutes.toInt(), wakeMinutes = wakeMinutes.toInt(),
    napMinutes = napMinutes.toInt(), qualityScore = qualityScore.toInt()
)

private fun CharityEntity.toDomain(uid: String) = CharityRecord(
    id = id, userId = uid, ramadanDay = ramadanDay.toLong(),
    title = title, amount = amount, currency = currency, category = category
)

private fun CharityRecord.toEntity() = CharityEntity(
    id = id, ramadanDay = ramadanDay.toInt(),
    title = title, amount = amount, currency = currency, category = category
)
