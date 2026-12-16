package com.example.domain.services

import com.example.domain.model.DailyScheduleItem
import com.example.domain.model.DailyTask
import com.example.domain.model.PlanIntensity
import com.example.domain.model.PrayerSettings
import com.example.domain.model.PrayerTimesResult
import com.example.domain.model.ScheduleStatus
import com.example.domain.model.UserPreferences
import java.util.Calendar
import kotlin.math.ceil
import kotlin.math.max
import kotlin.math.min

object RamadanSchedulingEngine {

    private data class CandidateBlock(
        val idSuffix: String,
        val titleEn: String,
        val titleAr: String,
        val category: String,
        val startMin: Int,
        val endMin: Int,
        val priority: Int, // Higher = higher scheduling priority (Prayers = 100)
        val quranPages: Int = 0
    )

    fun generate30DayPlan(
        userId: String,
        preferences: UserPreferences,
        prayerSettings: PrayerSettings,
        ramadanStartCal: Calendar,
        totalDays: Int = 30,
        customTasks: List<DailyTask> = emptyList()
    ): List<DailyScheduleItem> {
        val allItems = mutableListOf<DailyScheduleItem>()
        for (day in 1..totalDays.coerceIn(29, 30)) {
            val dayCal = HijriCalendarService.ramadanDayGregorianDate(ramadanStartCal, day)
            val prayers = PrayerTimeCalculator.calculate(prayerSettings, dayCal)
            val dayTasks = customTasks.filter { it.ramadanDay.toInt() == day }
            allItems += generateSingleDay(
                userId = userId,
                ramadanDay = day,
                preferences = preferences,
                prayers = prayers,
                customTasks = dayTasks
            )
        }
        return allItems
    }

    fun generateSingleDay(
        userId: String,
        ramadanDay: Int,
        preferences: UserPreferences,
        prayers: PrayerTimesResult,
        customTasks: List<DailyTask> = emptyList()
    ): List<DailyScheduleItem> {
        val isLastTen = ramadanDay >= 21
        val dailyQuranPages = ceil((604.0 * preferences.khatmaTarget.toDouble()) / 30.0).toInt().coerceAtLeast(4)
        val sessionPages = (dailyQuranPages / 4).coerceAtLeast(1)
        val remainderPages = dailyQuranPages - sessionPages * 3
        val intensity = PlanIntensity.fromRaw(preferences.intensity)

        val candidates = mutableListOf<CandidateBlock>()

        // 1. Pre-Fajr: Wake up / Suhoor / Tahajjud
        val suhoorStart = (prayers.fajrMinutes - 50).coerceAtLeast(15)
        val suhoorEnd = (prayers.fajrMinutes - 10).coerceAtLeast(suhoorStart + 20)
        if (isLastTen || "tahajjud" in preferences.goals) {
            val tahajjudStart = (suhoorStart - 35).coerceAtLeast(5)
            candidates += CandidateBlock(
                "tahajjud",
                if (isLastTen) "Qiyam & Tahajjud (Last 10 Nights)" else "Tahajjud & Istighfar",
                if (isLastTen) "قيام الليل والتهجد (العشر الأواخر)" else "صلاة التهجد والاستغفار",
                "worship",
                tahajjudStart,
                suhoorStart - 2,
                priority = 85
            )
        }
        candidates += CandidateBlock(
            "suhoor",
            "Suhoor & Fajr Prep",
            "السحور والاستعداد لصلاة الفجر",
            "meal",
            suhoorStart,
            suhoorEnd,
            priority = 92
        )

        // 2. Five Daily Prayers (Priority 100 - Protected anchors)
        candidates += CandidateBlock(
            "fajr",
            "Fajr Prayer",
            "صلاة الفجر",
            "prayer",
            prayers.fajrMinutes,
            prayers.fajrMinutes + 20,
            priority = 100
        )
        candidates += CandidateBlock(
            "dhuhr",
            "Dhuhr Prayer",
            "صلاة الظهر",
            "prayer",
            prayers.dhuhrMinutes,
            prayers.dhuhrMinutes + 20,
            priority = 100
        )
        candidates += CandidateBlock(
            "asr",
            "Asr Prayer",
            "صلاة العصر",
            "prayer",
            prayers.asrMinutes,
            prayers.asrMinutes + 20,
            priority = 100
        )
        candidates += CandidateBlock(
            "maghrib",
            "Maghrib Prayer & Iftar",
            "صلاة المغرب والإفطار",
            "prayer",
            prayers.maghribMinutes,
            prayers.maghribMinutes + 35,
            priority = 100
        )
        candidates += CandidateBlock(
            "isha",
            "Isha & Taraweeh Prayers",
            "صلاة العشاء والتراويح",
            "prayer",
            prayers.ishaMinutes,
            (prayers.ishaMinutes + 65).coerceAtMost(1425),
            priority = 100
        )

        // 3. Adhkar & Quran Session 1 (After Fajr)
        if ("morning_evening_adhkar" in preferences.goals) {
            candidates += CandidateBlock(
                "morning_adhkar",
                "Morning Adhkar",
                "أذكار الصباح",
                "adhkar",
                prayers.fajrMinutes + 22,
                prayers.fajrMinutes + 37,
                priority = 82
            )
        }
        candidates += CandidateBlock(
            "quran_1",
            "Quran Reading ($sessionPages pages)",
            "قراءة القرآن ($sessionPages صفحات)",
            "quran",
            prayers.fajrMinutes + 40,
            prayers.fajrMinutes + 65,
            priority = 80,
            quranPages = sessionPages
        )

        // 4. Morning Work / Study / Rest
        val workStart = preferences.workStartMinutes.toInt().coerceIn(360, prayers.dhuhrMinutes - 45)
        val workEnd = preferences.workEndMinutes.toInt().coerceIn(workStart + 60, prayers.asrMinutes - 15)
        val workTitleEn = if (preferences.studyMode) "Study Session" else if (preferences.workFromHome) "Remote Work" else "Work / Productivity"
        val workTitleAr = if (preferences.studyMode) "فترة الدراسة والمذاكرة" else if (preferences.workFromHome) "العمل عن بُعد" else "العمل والإنجاز اليومي"

        // Split work around Dhuhr if work spans across Dhuhr
        if (workStart < prayers.dhuhrMinutes - 15) {
            val part1End = min(workEnd, prayers.dhuhrMinutes - 20)
            if (part1End - workStart >= 30) {
                candidates += CandidateBlock(
                    "work_1",
                    workTitleEn,
                    workTitleAr,
                    "work",
                    workStart,
                    part1End,
                    priority = 75
                )
            }
        }
        candidates += CandidateBlock(
            "quran_2",
            "Quran Reading ($sessionPages pages)",
            "ورد القرآن قبل الظهر ($sessionPages صفحات)",
            "quran",
            (prayers.dhuhrMinutes - 20).coerceAtLeast(prayers.sunriseMinutes + 30),
            prayers.dhuhrMinutes - 2,
            priority = 78,
            quranPages = sessionPages
        )

        if (workEnd > prayers.dhuhrMinutes + 25) {
            candidates += CandidateBlock(
                "work_2",
                "$workTitleEn (Afternoon)",
                "$workTitleAr (بعد الظهر)",
                "work",
                prayers.dhuhrMinutes + 25,
                min(workEnd, prayers.asrMinutes - 15),
                priority = 74
            )
        }

        // 5. Midday Rest / Power Nap (if balanced or light)
        if (intensity != PlanIntensity.INTENSIVE && prayers.asrMinutes - (prayers.dhuhrMinutes + 25) >= 60) {
            val napStart = max(workEnd + 5, prayers.dhuhrMinutes + 30)
            if (napStart + 30 <= prayers.asrMinutes - 5) {
                candidates += CandidateBlock(
                    "rest_nap",
                    "Qailulah Rest / Nap",
                    "قيلولة وراحة",
                    "sleep",
                    napStart,
                    napStart + 30,
                    priority = 65
                )
            }
        }

        // 6. After Asr: Evening Adhkar + Quran 3 + Charity / Challenge
        if ("morning_evening_adhkar" in preferences.goals) {
            candidates += CandidateBlock(
                "evening_adhkar",
                "Evening Adhkar",
                "أذكار المساء",
                "adhkar",
                prayers.asrMinutes + 22,
                prayers.asrMinutes + 37,
                priority = 82
            )
        }
        candidates += CandidateBlock(
            "quran_3",
            "Quran Reading ($sessionPages pages)",
            "ورد القرآن بعد العصر ($sessionPages صفحات)",
            "quran",
            prayers.asrMinutes + 40,
            prayers.asrMinutes + 65,
            priority = 80,
            quranPages = sessionPages
        )

        // 7. Pre-Maghrib: Iftar Prep & Dua
        val iftarPrepStart = (prayers.maghribMinutes - 45).coerceAtLeast(prayers.asrMinutes + 68)
        if (prayers.maghribMinutes - iftarPrepStart >= 20) {
            candidates += CandidateBlock(
                "iftar_prep",
                "Iftar Prep & Pre-Iftar Dua",
                "تجهيز الإفطار والدعاء قبل المغرب",
                "meal",
                iftarPrepStart,
                prayers.maghribMinutes - 2,
                priority = 86
            )
        }

        // 8. Night: Family, Quran 4, Last 10 Nights / Sleep Prep
        val afterIsha = (prayers.ishaMinutes + 70).coerceAtMost(1375)
        if (afterIsha + 25 <= 1420) {
            candidates += CandidateBlock(
                "quran_4",
                "Night Quran Session ($remainderPages pages)",
                "ختم ورد اليوم ($remainderPages صفحات)",
                "quran",
                afterIsha,
                afterIsha + 22,
                priority = 78,
                quranPages = remainderPages
            )
        }
        val familyStart = (afterIsha + 25).coerceAtMost(1385)
        if ("family_time" in preferences.goals && familyStart + 25 <= 1425) {
            candidates += CandidateBlock(
                "family",
                "Family & Quality Time",
                "جلسة عائلية وصلة رحم",
                "family",
                familyStart,
                min(familyStart + 30, 1425),
                priority = 68
            )
        }

        val sleepMin = preferences.sleepTimeMinutes.toInt().coerceIn(1320, 1430)
        if (sleepMin > familyStart + 10) {
            candidates += CandidateBlock(
                "sleep_prep",
                "Sleep & Recovery",
                "النوم والراحة",
                "sleep",
                sleepMin,
                (sleepMin + 30).coerceAtMost(1440),
                priority = 70
            )
        }

        // 9. User Custom Tasks for this day
        customTasks.forEachIndexed { idx, task ->
            val tStart = task.timeMinutes.toInt().coerceIn(0, 1400)
            candidates += CandidateBlock(
                "task_${task.id.ifBlank { idx.toString() }}",
                task.title,
                task.title,
                task.category.lowercase(),
                tStart,
                (tStart + 30).coerceAtMost(1440),
                priority = when (task.priority) {
                    "high" -> 88
                    "medium" -> 76
                    else -> 64
                }
            )
        }

        // Resolve overlaps strictly: sort by priority descending, place if slot is free, otherwise shift to next open gap
        val placed = mutableListOf<CandidateBlock>()
        for (block in candidates.sortedByDescending { it.priority }) {
            val dur = (block.endMin - block.startMin).coerceAtLeast(10)
            val resolved = placeNonOverlapping(block.startMin, dur, placed)
            if (resolved != null) {
                placed += block.copy(startMin = resolved.first, endMin = resolved.second)
            }
        }

        return placed.sortedBy { it.startMin }.map { block ->
            DailyScheduleItem(
                id = "day_${ramadanDay}_${block.idSuffix}",
                userId = userId,
                ramadanDay = ramadanDay.toLong(),
                titleEn = block.titleEn,
                titleAr = block.titleAr,
                category = block.category,
                startMinutes = block.startMin.toLong(),
                endMinutes = block.endMin.toLong(),
                status = ScheduleStatus.PENDING.raw,
                quranPages = block.quranPages.toLong()
            )
        }
    }

    private fun placeNonOverlapping(
        desiredStart: Int,
        duration: Int,
        existing: List<CandidateBlock>
    ): Pair<Int, Int>? {
        val sorted = existing.sortedBy { it.startMin }
        fun overlaps(s: Int, e: Int): CandidateBlock? =
            sorted.firstOrNull { s < it.endMin && e > it.startMin }

        val clampedStart = desiredStart.coerceIn(0, 1440 - duration)
        val firstConflict = overlaps(clampedStart, clampedStart + duration)
        if (firstConflict == null) {
            return clampedStart to (clampedStart + duration)
        }
        // Try sliding forward to the next available gap after conflict
        var probe = firstConflict.endMin + 2
        while (probe + duration <= 1438) {
            val conflict = overlaps(probe, probe + duration)
            if (conflict == null) {
                return probe to (probe + duration)
            }
            probe = conflict.endMin + 2
        }
        return null
    }

    fun rescheduleMissedActivity(
        target: DailyScheduleItem,
        daySchedule: List<DailyScheduleItem>,
        afterMinutes: Int
    ): DailyScheduleItem? {
        val others = daySchedule.filter { it.id != target.id }.map {
            CandidateBlock(
                it.id,
                it.titleEn,
                it.titleAr,
                it.category,
                it.startMinutes.toInt(),
                it.endMinutes.toInt(),
                priority = 80
            )
        }
        val duration = (target.endMinutes - target.startMinutes).toInt().coerceIn(15, 60)
        val slot = placeNonOverlapping(afterMinutes.coerceAtLeast(target.endMinutes.toInt() + 5), duration, others)
            ?: return null
        return target.copy(
            startMinutes = slot.first.toLong(),
            endMinutes = slot.second.toLong(),
            status = ScheduleStatus.RESCHEDULED.raw
        )
    }
}
