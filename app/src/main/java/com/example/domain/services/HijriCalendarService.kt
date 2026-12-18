package com.example.domain.services

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import kotlin.math.floor

data class HijriDate(
    val day: Int,
    val month: Int,
    val year: Int
) {
    val isRamadan: Boolean get() = month == 9
    val isShawwal: Boolean get() = month == 10
    val isEidAlFitr: Boolean get() = month == 10 && day in 1..3
    val isLastTenNights: Boolean get() = month == 9 && day >= 21
}

object HijriCalendarService {

    private val hijriMonthsAr = listOf(
        "محرم", "صفر", "ربيع الأول", "ربيع الآخر",
        "جمادى الأولى", "جمادى الآخرة", "رجب", "شعبان",
        "رمضان", "شوال", "ذو القعدة", "ذو الحجة"
    )

    private val hijriMonthsEn = listOf(
        "Muharram", "Safar", "Rabi' al-Awwal", "Rabi' al-Thani",
        "Jumada al-Ula", "Jumada al-Akhirah", "Rajab", "Sha'ban",
        "Ramadan", "Shawwal", "Dhu al-Qi'dah", "Dhu al-Hijjah"
    )

    fun gregorianToHijri(cal: Calendar, dayOffset: Int = 0): HijriDate {
        val shifted = (cal.clone() as Calendar).apply {
            add(Calendar.DAY_OF_MONTH, dayOffset)
        }
        val d = shifted.get(Calendar.DAY_OF_MONTH)
        val m = shifted.get(Calendar.MONTH) + 1
        val y = shifted.get(Calendar.YEAR)

        var jd = if ((y > 1582) || (y == 1582 && m > 10) || (y == 1582 && m == 10 && d > 14)) {
            ((1461 * (y + 4800 + (m - 14) / 12)) / 4) +
                ((367 * (m - 2 - 12 * ((m - 14) / 12))) / 12) -
                ((3 * ((y + 4900 + (m - 14) / 12) / 100)) / 4) + d - 32075
        } else {
            367 * y - ((7 * (y + 5001 + (m - 9) / 7)) / 4) + ((275 * m) / 9) + d + 1729777
        }

        val l0 = jd - 1948440 + 10632
        val n = floor((l0 - 1) / 10631.0).toInt()
        var l = l0 - 10631 * n + 354
        val j = (floor((10985 - l) / 5316.0) * floor((50 * l) / 17719.0) +
            floor(l / 5670.0) * floor((43 * l) / 15238.0)).toInt()
        l = l - (floor((30 - j) / 15.0) * floor((17719 * j) / 50.0) +
            floor(j / 16.0) * floor((15238 * j) / 43.0)).toInt() + 29
        val hMonth = floor((24 * l) / 709.0).toInt()
        val hDay = l - floor((709 * hMonth) / 24.0).toInt()
        val hYear = 30 * n + j - 30

        return HijriDate(hDay, hMonth, hYear)
    }

    fun formatHijriDate(hijri: HijriDate, isArabic: Boolean): String {
        val monthName = if (isArabic) {
            hijriMonthsAr.getOrElse(hijri.month - 1) { "رمضان" }
        } else {
            hijriMonthsEn.getOrElse(hijri.month - 1) { "Ramadan" }
        }
        return if (isArabic) {
            "%02d %s %d".format(java.util.Locale.US, hijri.day, monthName, hijri.year)
        } else {
            "%02d %s %d AH".format(java.util.Locale.US, hijri.day, monthName, hijri.year)
        }
    }

    fun formatGregorianDate(cal: Calendar, isArabic: Boolean): String {
        val locale = if (isArabic) Locale("ar") else Locale.ENGLISH
        val fmt = SimpleDateFormat(if (isArabic) "EEEE dd MMMM yyyy" else "EEEE, dd MMM yyyy", locale)
        return fmt.format(cal.time)
    }

    /**
     * Returns the current Ramadan day (1..30) if currently in Ramadan,
     * or calculates the day for a selected Ramadan planning day (defaults to Day 1
     * when outside Ramadan so the planner works year-round!).
     */
    fun currentRamadanDay(cal: Calendar, offset: Int = 0, totalDays: Int = 30): Int {
        val hijri = gregorianToHijri(cal, offset)
        return if (hijri.isRamadan) hijri.day.coerceIn(1, totalDays) else 1
    }

    fun ramadanDayGregorianDate(ramadanStartCal: Calendar, ramadanDay: Int): Calendar {
        return (ramadanStartCal.clone() as Calendar).apply {
            add(Calendar.DAY_OF_MONTH, ramadanDay - 1)
        }
    }

    fun findNextRamadanStart(fromCal: Calendar, offset: Int = 0): Calendar {
        val probe = (fromCal.clone() as Calendar)
        val current = gregorianToHijri(probe, offset)
        if (current.isRamadan) {
            probe.add(Calendar.DAY_OF_MONTH, -(current.day - 1))
            return probe
        }
        repeat(365) {
            val h = gregorianToHijri(probe, offset)
            if (h.isRamadan && h.day == 1) return probe
            probe.add(Calendar.DAY_OF_MONTH, 1)
        }
        return fromCal
    }
}
