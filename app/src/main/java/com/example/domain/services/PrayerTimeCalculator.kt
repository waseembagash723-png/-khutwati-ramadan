package com.example.domain.services

import com.example.domain.model.CityPreset
import com.example.domain.model.PrayerSettings
import com.example.domain.model.PrayerTimesResult
import java.util.Calendar
import java.util.TimeZone
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.tan

object PrayerTimeCalculator {

    val cityPresets = listOf(
        CityPreset("Sana'a", "صنعاء", "Yemen", "اليمن", 15.3694, 44.1910, "Asia/Aden", "UMM_AL_QURA"),
        CityPreset("Makkah", "مكة المكرمة", "Saudi Arabia", "السعودية", 21.3891, 39.8579, "Asia/Riyadh", "UMM_AL_QURA"),
        CityPreset("Madinah", "المدينة المنورة", "Saudi Arabia", "السعودية", 24.5247, 39.5692, "Asia/Riyadh", "UMM_AL_QURA"),
        CityPreset("Riyadh", "الرياض", "Saudi Arabia", "السعودية", 24.7136, 46.6753, "Asia/Riyadh", "UMM_AL_QURA"),
        CityPreset("Cairo", "القاهرة", "Egypt", "مصر", 30.0444, 31.2357, "Africa/Cairo", "EGYPT"),
        CityPreset("Dubai", "دبي", "UAE", "الإمارات", 25.2048, 55.2708, "Asia/Dubai", "UMM_AL_QURA"),
        CityPreset("Abu Dhabi", "أبوظبي", "UAE", "الإمارات", 24.4539, 54.3773, "Asia/Dubai", "UMM_AL_QURA"),
        CityPreset("Doha", "الدوحة", "Qatar", "قطر", 25.2854, 51.5310, "Asia/Qatar", "QATAR"),
        CityPreset("Kuwait City", "الكويت", "Kuwait", "الكويت", 29.3759, 47.9774, "Asia/Kuwait", "KUWAIT"),
        CityPreset("Amman", "عمّان", "Jordan", "الأردن", 31.9454, 35.9284, "Asia/Amman", "MWL"),
        CityPreset("Baghdad", "بغداد", "Iraq", "العراق", 33.3152, 44.3661, "Asia/Baghdad", "MWL"),
        CityPreset("Muscat", "مسقط", "Oman", "عُمان", 23.5880, 58.3829, "Asia/Muscat", "UMM_AL_QURA"),
        CityPreset("Manama", "المنامة", "Bahrain", "البحرين", 26.2285, 50.5860, "Asia/Bahrain", "UMM_AL_QURA"),
        CityPreset("Istanbul", "إسطنبول", "Turkey", "تركيا", 41.0082, 28.9784, "Europe/Istanbul", "MWL"),
        CityPreset("Casablanca", "الدار البيضاء", "Morocco", "المغرب", 33.5731, -7.5898, "Africa/Casablanca", "MWL"),
        CityPreset("Kuala Lumpur", "كوالالمبور", "Malaysia", "ماليزيا", 3.1390, 101.6869, "Asia/Kuala_Lumpur", "MWL"),
        CityPreset("Jakarta", "جاكرتا", "Indonesia", "إندونيسيا", -6.2088, 106.8456, "Asia/Jakarta", "MWL"),
        CityPreset("London", "لندن", "UK", "بريطانيا", 51.5072, -0.1276, "Europe/London", "MWL"),
        CityPreset("Paris", "باريس", "France", "فرنسا", 48.8566, 2.3522, "Europe/Paris", "MWL"),
        CityPreset("New York", "نيويورك", "USA", "أمريكا", 40.7128, -74.0060, "America/New_York", "ISNA")
    )

    data class MethodParams(
        val code: String,
        val nameEn: String,
        val nameAr: String,
        val fajrAngle: Double,
        val ishaAngle: Double,
        val ishaMinutesAfterMaghrib: Int? = null
    )

    val methods = listOf(
        MethodParams("UMM_AL_QURA", "Umm al-Qura University", "أم القرى", 18.5, 0.0, 90),
        MethodParams("MWL", "Muslim World League", "رابطة العالم الإسلامي", 18.0, 17.0),
        MethodParams("EGYPT", "Egyptian General Authority", "الهيئة المصرية العامة للمساحة", 19.5, 17.5),
        MethodParams("ISNA", "Islamic Society of North America", "الجمعية الإسلامية بأمريكا الشمالية", 15.0, 15.0),
        MethodParams("KARACHI", "University of Islamic Sciences, Karachi", "جامعة كراتشي", 18.0, 18.0),
        MethodParams("KUWAIT", "Kuwait", "الكويت", 18.0, 17.5),
        MethodParams("QATAR", "Qatar", "قطر", 18.0, 0.0, 90)
    )

    fun methodFor(code: String): MethodParams =
        methods.firstOrNull { it.code == code } ?: methods.first()

    fun calculate(settings: PrayerSettings, calendar: Calendar): PrayerTimesResult {
        val method = methodFor(settings.method)
        val tz = runCatching { TimeZone.getTimeZone(settings.timeZoneId) }.getOrElse { TimeZone.getDefault() }
        val cal = (calendar.clone() as Calendar).apply { timeZone = tz }
        val year = cal.get(Calendar.YEAR)
        val month = cal.get(Calendar.MONTH) + 1
        val day = cal.get(Calendar.DAY_OF_MONTH)
        val tzHours = tz.getOffset(cal.timeInMillis) / 3_600_000.0

        val jd = julianDate(year, month, day) - settings.longitude / (15.0 * 24.0)

        var fajrH = 5.0
        var sunriseH = 6.0
        var dhuhrH = 12.0
        var asrH = 15.5
        var sunsetH = 18.0
        var ishaH = 19.5

        // Iterative astronomical refinement (PrayTimes standard)
        repeat(2) {
            val dFajr = sunPosition(jd + fajrH / 24.0)
            val dRise = sunPosition(jd + sunriseH / 24.0)
            val dDhuhr = sunPosition(jd + dhuhrH / 24.0)
            val dAsr = sunPosition(jd + asrH / 24.0)
            val dSet = sunPosition(jd + sunsetH / 24.0)
            val dIsha = sunPosition(jd + ishaH / 24.0)

            dhuhrH = midDay(dDhuhr.second)
            sunriseH = sunAngleTime(settings.latitude, 0.833, dRise.first, dRise.second, ccw = true)
            sunsetH = sunAngleTime(settings.latitude, 0.833, dSet.first, dSet.second, ccw = false)
            fajrH = sunAngleTime(settings.latitude, method.fajrAngle, dFajr.first, dFajr.second, ccw = true)
            val asrFactor = if (settings.asrJuristic.equals("hanafi", ignoreCase = true)) 2.0 else 1.0
            asrH = asrTime(settings.latitude, asrFactor, dAsr.first, dAsr.second)
            ishaH = if (method.ishaMinutesAfterMaghrib != null) {
                sunsetH + method.ishaMinutesAfterMaghrib / 60.0
            } else {
                sunAngleTime(settings.latitude, method.ishaAngle, dIsha.first, dIsha.second, ccw = false)
            }
        }

        val shift = tzHours - settings.longitude / 15.0
        fun toMins(h: Double, offset: Int = 0): Int {
            val raw = ((h + shift) * 60.0).roundToInt() + offset
            return ((raw % 1440) + 1440) % 1440
        }

        val dstOffset = if (settings.daylightSavingTime) 60 else 0
        val fajr = toMins(fajrH, settings.fajrOffset.toInt() + dstOffset)
        val sunrise = toMins(sunriseH, dstOffset)
        val dhuhr = toMins(dhuhrH, 1 + dstOffset)
        val asr = toMins(asrH, dstOffset)
        val maghrib = toMins(sunsetH, settings.maghribOffset.toInt() + dstOffset)
        val isha = if (method.ishaMinutesAfterMaghrib != null) {
            (maghrib + method.ishaMinutesAfterMaghrib) % 1440
        } else {
            toMins(ishaH, dstOffset)
        }

        return PrayerTimesResult(
            fajrMinutes = fajr,
            sunriseMinutes = sunrise,
            dhuhrMinutes = dhuhr,
            asrMinutes = asr,
            maghribMinutes = maghrib,
            ishaMinutes = isha,
            methodNameEn = method.nameEn,
            methodNameAr = method.nameAr
        )
    }

    private fun julianDate(year: Int, month: Int, day: Int): Double {
        var y = year
        var m = month
        if (m <= 2) {
            y -= 1
            m += 12
        }
        val a = floor(y / 100.0)
        val b = 2 - a + floor(a / 4.0)
        return floor(365.25 * (y + 4716)) + floor(30.6001 * (m + 1)) + day + b - 1524.5
    }

    // Returns Pair(declinationDeg, equationOfTimeHours)
    private fun sunPosition(jd: Double): Pair<Double, Double> {
        val d = jd - 2451545.0
        val g = fixAngle(357.529 + 0.98560028 * d)
        val q = fixAngle(280.459 + 0.98564736 * d)
        val l = fixAngle(q + 1.915 * dsin(g) + 0.020 * dsin(2 * g))
        val e = 23.439 - 0.00000036 * d
        val ra = darctan2(dcos(e) * dsin(l), dcos(l)) / 15.0
        val eqt = q / 15.0 - fixHour(ra)
        val decl = darcsin(dsin(e) * dsin(l))
        return decl to eqt
    }

    private fun midDay(eqt: Double): Double = fixHour(12.0 - eqt)

    private fun sunAngleTime(lat: Double, angle: Double, decl: Double, eqt: Double, ccw: Boolean): Double {
        val noon = midDay(eqt)
        val cosVal = (-dsin(angle) - dsin(decl) * dsin(lat)) / (dcos(decl) * dcos(lat))
        val clamped = cosVal.coerceIn(-0.9999, 0.9999)
        val t = darccos(clamped) / 15.0
        return noon + if (ccw) -t else t
    }

    private fun asrTime(lat: Double, factor: Double, decl: Double, eqt: Double): Double {
        val angle = -darccot(factor + dtan(abs(lat - decl)))
        return sunAngleTime(lat, angle, decl, eqt, ccw = false)
    }

    private fun dsin(d: Double) = sin(Math.toRadians(d))
    private fun dcos(d: Double) = cos(Math.toRadians(d))
    private fun dtan(d: Double) = tan(Math.toRadians(d))
    private fun darcsin(x: Double) = Math.toDegrees(asin(x.coerceIn(-1.0, 1.0)))
    private fun darccos(x: Double) = Math.toDegrees(acos(x.coerceIn(-1.0, 1.0)))
    private fun darctan2(y: Double, x: Double) = Math.toDegrees(atan2(y, x))
    private fun darccot(x: Double) = Math.toDegrees(atan(1.0 / x))
    private fun fixAngle(a: Double): Double {
        val res = a - 360.0 * floor(a / 360.0)
        return if (res < 0) res + 360.0 else res
    }
    private fun fixHour(h: Double): Double {
        val res = h - 24.0 * floor(h / 24.0)
        return if (res < 0) res + 24.0 else res
    }

    fun toEasternArabicDigits(input: String): String {
        val eastern = charArrayOf('٠', '١', '٢', '٣', '٤', '٥', '٦', '٧', '٨', '٩')
        return buildString(input.length) {
            for (ch in input) {
                if (ch in '0'..'9') append(eastern[ch - '0']) else append(ch)
            }
        }
    }

    fun formatClockMinutes(
        minutes: Int,
        isArabic: Boolean,
        use24Hour: Boolean = false,
        useEasternDigits: Boolean = false,
        includeSuffix: Boolean = false
    ): String {
        val m = ((minutes % 1440) + 1440) % 1440
        val h24 = m / 60
        val min = m % 60
        val base = if (use24Hour) {
            "%02d:%02d".format(java.util.Locale.US, h24, min)
        } else {
            val h12 = when {
                h24 == 0 -> 12
                h24 > 12 -> h24 - 12
                else -> h24
            }
            if (includeSuffix) {
                val suffix = if (isArabic) {
                    if (h24 < 12) "ص" else "م"
                } else {
                    if (h24 < 12) "AM" else "PM"
                }
                "%d:%02d %s".format(java.util.Locale.US, h12, min, suffix)
            } else {
                "%d:%02d".format(java.util.Locale.US, h12, min)
            }
        }
        return if (useEasternDigits) toEasternArabicDigits(base) else base
    }

    fun formatMinutes(minutes: Int, isArabic: Boolean): String =
        formatClockMinutes(minutes, isArabic, use24Hour = false, useEasternDigits = false, includeSuffix = true)
}
