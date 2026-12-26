package com.example.ui.screens

import android.content.Intent
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Grain
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.filled.VolunteerActivism
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.domain.model.AppLanguage
import com.example.domain.model.DailyScheduleItem
import com.example.domain.services.AdhanAudioPlayer
import com.example.domain.services.HijriCalendarService
import com.example.domain.services.MuezzinCatalog
import com.example.domain.services.PrayerTimeCalculator
import com.example.domain.services.TactileFeedback
import com.example.localization.AppStrings
import com.example.ui.DashboardUiBundle
import com.example.ui.components.EmeraldLuxuryBackdrop
import com.example.ui.components.LocalOpenDrawer
import com.example.ui.components.ThreeDEmeraldCard
import com.example.ui.theme.GoldSpecular
import com.example.ui.theme.PremiumGold
import com.example.ui.theme.PremiumGoldDark
import com.example.ui.theme.PureWhite
import com.example.ui.theme.QuranMushafFontFamily
import com.example.ui.theme.SapphireAbyss
import com.example.ui.theme.SapphireDeep
import java.util.Calendar
import java.util.TimeZone

private data class LuxuryHubGridItem(
    val title: String,
    val icon: ImageVector,
    val route: String,
    val isTasbeehBeads: Boolean = false
)

private data class PrayerRowDisplay(
    val nameEn: String,
    val nameAr: String,
    val minutes: Int,
    val formattedTime: String
)

/**
 * Fixed, non-scrolling Home Screen where Header, Sanctuary switcher, City & Countdown,
 * Date selector, all 6 Prayer Times (including Maghrib & Isha), Adhan/Salawat controls,
 * and the 6 quick-action tiles ALL fit simultaneously on one screen.
 * Settings is intentionally placed ONLY in the Side Navigation Drawer (no duplicates).
 */
@Composable
fun DashboardScreen(
    bundle: DashboardUiBundle,
    strings: AppStrings,
    onToggleLanguage: () -> Unit,
    onIncrementSalawat: () -> Unit = {},
    onTriggerBellChime: () -> Unit = {},
    onToggleSchedule: (DailyScheduleItem) -> Unit,
    onRescheduleMissed: (DailyScheduleItem) -> Unit,
    onSkipMissed: (DailyScheduleItem) -> Unit,
    onNavigate: (String) -> Unit
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val openDrawer = LocalOpenDrawer.current
    val lang = bundle.localState.language
    val isArabic = lang == AppLanguage.AR
    val soundOn = bundle.localState.notificationSettings.adhanSoundEnabled
    val selectedMuezzinId = bundle.localState.notificationSettings.selectedMuezzinId
    val activeVoice = remember(selectedMuezzinId) { MuezzinCatalog.byId(selectedMuezzinId) }
    val adhanPlayback by AdhanAudioPlayer.state.collectAsState()
    val prayerSettings = bundle.localState.prayerSettings
    val cd = bundle.countdown
    val totalTasbeeh = bundle.localState.adhkarProgress.totalTasbeeh

    var dayShift by remember { mutableIntStateOf(0) }
    var sanctuaryIdx by remember { mutableIntStateOf(0) }
    val sanctuaries = listOf(
        Triple(R.drawable.img_haram_makki, "الحرم المكي", "Makkah"),
        Triple(R.drawable.img_bait_al_maqdis, "بيت المقدس", "Al-Aqsa"),
        Triple(R.drawable.img_masjid_nabawi, "المسجد النبوي", "Madinah")
    )

    val tz = remember(prayerSettings.timeZoneId) {
        runCatching { TimeZone.getTimeZone(prayerSettings.timeZoneId) }.getOrElse { TimeZone.getDefault() }
    }
    val displayCal = remember(dayShift, tz, cd.gregorianDateEn) {
        Calendar.getInstance(tz).apply {
            if (dayShift != 0) add(Calendar.DAY_OF_MONTH, dayShift)
        }
    }
    val displayedPrayers = remember(displayCal, prayerSettings, dayShift, bundle.prayerTimes) {
        if (dayShift == 0) bundle.prayerTimes else PrayerTimeCalculator.calculate(prayerSettings, displayCal)
    }
    val displayedHijri = remember(displayCal, bundle.localState.profile.ramadanStartOffset, dayShift, cd.hijriDate) {
        if (dayShift == 0) cd.hijriDate
        else HijriCalendarService.gregorianToHijri(displayCal, bundle.localState.profile.ramadanStartOffset.toInt())
    }

    val rawHijri = HijriCalendarService.formatHijriDate(displayedHijri, isArabic)
    val hijriFormatted = if (prayerSettings.useEasternArabicNumerals) {
        PrayerTimeCalculator.toEasternArabicDigits(rawHijri)
    } else rawHijri

    val rawGreg = HijriCalendarService.formatGregorianDate(displayCal, isArabic)
    val gregFormatted = if (prayerSettings.useEasternArabicNumerals) {
        PrayerTimeCalculator.toEasternArabicDigits(rawGreg)
    } else rawGreg

    val isFriday = displayCal.get(Calendar.DAY_OF_WEEK) == Calendar.FRIDAY
    val use24 = prayerSettings.use24HourFormat
    val useEast = prayerSettings.useEasternArabicNumerals

    val prayerRows = listOf(
        PrayerRowDisplay(
            "Fajr", "الفجر", displayedPrayers.fajrMinutes,
            PrayerTimeCalculator.formatClockMinutes(displayedPrayers.fajrMinutes, isArabic, use24, useEast)
        ),
        PrayerRowDisplay(
            "Shorouq", "الشروق", displayedPrayers.sunriseMinutes,
            PrayerTimeCalculator.formatClockMinutes(displayedPrayers.sunriseMinutes, isArabic, use24, useEast)
        ),
        PrayerRowDisplay(
            if (isFriday) "Al Jumuaa" else "Dhuhr",
            if (isFriday) "الجمعة" else "الظهر",
            displayedPrayers.dhuhrMinutes,
            PrayerTimeCalculator.formatClockMinutes(displayedPrayers.dhuhrMinutes, isArabic, use24, useEast)
        ),
        PrayerRowDisplay(
            "Asr", "العصر", displayedPrayers.asrMinutes,
            PrayerTimeCalculator.formatClockMinutes(displayedPrayers.asrMinutes, isArabic, use24, useEast)
        ),
        PrayerRowDisplay(
            "Maghrib", "المغرب", displayedPrayers.maghribMinutes,
            PrayerTimeCalculator.formatClockMinutes(displayedPrayers.maghribMinutes, isArabic, use24, useEast)
        ),
        PrayerRowDisplay(
            "Isha", "العشاء", displayedPrayers.ishaMinutes,
            PrayerTimeCalculator.formatClockMinutes(displayedPrayers.ishaMinutes, isArabic, use24, useEast)
        )
    )

    val activePrayerIdx = if (dayShift == 0) {
        val nowMin = cd.currentTimeMinutes
        val nextIdx = prayerRows.indexOfFirst { it.minutes > nowMin }
        if (nextIdx >= 0) nextIdx else prayerRows.lastIndex
    } else -1

    val mistTransition = rememberInfiniteTransition(label = "hero_smoke_mist")
    val mistDrift by mistTransition.animateFloat(
        initialValue = -0.06f,
        targetValue = 0.06f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 6500, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "mist_drift"
    )

    val gridItems = listOf(
        LuxuryHubGridItem(if (isArabic) "القرآن الكريم" else "Quran", Icons.Default.MenuBook, "quran"),
        LuxuryHubGridItem(if (isArabic) "الأذكار" else "Adhkar", Icons.Default.VolunteerActivism, "adhkar"),
        LuxuryHubGridItem(if (isArabic) "السبحة" else "Tasbeeh", Icons.Default.Grain, "tasbeeh", isTasbeehBeads = true),
        LuxuryHubGridItem(if (isArabic) "القبلة" else "Qibla", Icons.Default.Explore, "qibla"),
        LuxuryHubGridItem(if (isArabic) "الإمساكية" else "Imsakiya", Icons.Default.CalendarMonth, "calendar"),
        LuxuryHubGridItem(if (isArabic) "خطتي" else "My Plan", Icons.Default.Mosque, "plan")
    )

    val cityLabel = if (isArabic) bundle.localState.profile.city else prayerSettings.cityName
    val countryLabel = if (isArabic) bundle.localState.profile.country else prayerSettings.countryName
    val isAdhanPlaying = adhanPlayback.isPlaying
    val iftarStr = "%02d:%02d:%02d".format(cd.iftarHours, cd.iftarMinutes, cd.iftarSeconds)

    EmeraldLuxuryBackdrop {
        Column(modifier = Modifier.fillMaxSize()) {
            // 1. Compact Top Frosted Header Bar: Menu | Title | Share | Bell (NO duplicate Settings!)
            Surface(
                color = SapphireAbyss.copy(alpha = 0.84f),
                shadowElevation = 5.dp
            ) {
                Column {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .padding(horizontal = 6.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        IconButton(
                            onClick = {
                                if (openDrawer != null) openDrawer() else {
                                    TactileFeedback.playMenuOpen(context, soundOn)
                                    onNavigate("more")
                                }
                            },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("dash_menu_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Menu,
                                contentDescription = if (isArabic) "القائمة الجانبية" else "Side Menu",
                                tint = GoldSpecular,
                                modifier = Modifier.size(26.dp)
                            )
                        }

                        Text(
                            text = if (isArabic) "خُطَّتي الرمضانية" else "Khutwati Ramadan",
                            fontFamily = QuranMushafFontFamily,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = PureWhite,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                            textAlign = TextAlign.Center
                        )

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = {
                                    TactileFeedback.playTap(context, soundOn)
                                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(
                                            Intent.EXTRA_TEXT,
                                            if (isArabic) "تطبيق خُطَّتي الرمضانية — مواقيت الصلاة، القرآن الكريم، القبلة، الأذكار والسبحة."
                                            else "Khutwati Ramadan — Prayer Times, Holy Quran, Qibla, Adhkar & Tasbeeh."
                                        )
                                    }
                                    context.startActivity(
                                        Intent.createChooser(shareIntent, if (isArabic) "مشاركة التطبيق" else "Share App")
                                    )
                                },
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Share,
                                    contentDescription = if (isArabic) "مشاركة التطبيق" else "Share App",
                                    tint = PureWhite,
                                    modifier = Modifier.size(21.dp)
                                )
                            }

                            IconButton(
                                onClick = {
                                    onTriggerBellChime()
                                    onNavigate("notifications")
                                },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("dash_notif_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Notifications,
                                    contentDescription = strings.notificationsTitle,
                                    tint = GoldSpecular,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                    }
                    HorizontalDivider(color = PureWhite.copy(alpha = 0.22f), thickness = 1.dp)
                }
            }

            // 2. Fixed Non-Scrolling Body Area
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                // Hero Card with Sanctuary Backdrop, Smoke/Mist, City+Countdown, Date, and ALL 6 Prayer Rows
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .clip(RoundedCornerShape(20.dp))
                        .border(
                            1.4.dp,
                            Brush.linearGradient(
                                listOf(PureWhite.copy(alpha = 0.55f), GoldSpecular.copy(alpha = 0.50f), PureWhite.copy(alpha = 0.22f))
                            ),
                            RoundedCornerShape(20.dp)
                        )
                ) {
                    val activeSanctuary = sanctuaries[sanctuaryIdx.coerceIn(sanctuaries.indices)]
                    Image(
                        painter = painterResource(activeSanctuary.first),
                        contentDescription = if (isArabic) activeSanctuary.second else activeSanctuary.third,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.matchParentSize()
                    )
                    Canvas(modifier = Modifier.matchParentSize()) {
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    GoldSpecular.copy(alpha = 0.14f),
                                    PremiumGold.copy(alpha = 0.08f),
                                    Color.Transparent
                                ),
                                center = Offset(size.width * (0.34f + mistDrift), size.height * 0.22f),
                                radius = size.width * 0.45f
                            ),
                            radius = size.width * 0.45f,
                            center = Offset(size.width * (0.34f + mistDrift), size.height * 0.22f)
                        )
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    PureWhite.copy(alpha = 0.12f),
                                    Color(0xFF4F87FF).copy(alpha = 0.12f),
                                    Color.Transparent
                                ),
                                center = Offset(size.width * (0.68f - mistDrift), size.height * 0.40f),
                                radius = size.width * 0.42f
                            ),
                            radius = size.width * 0.42f,
                            center = Offset(size.width * (0.68f - mistDrift), size.height * 0.40f)
                        )
                    }
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        SapphireAbyss.copy(alpha = 0.24f),
                                        SapphireDeep.copy(alpha = 0.40f),
                                        Color(0xFF234057).copy(alpha = 0.62f)
                                    )
                                )
                            )
                    )

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.SpaceBetween,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // A. Sanctuary Switcher Chips
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally)
                        ) {
                            sanctuaries.forEachIndexed { idx, (_, arTitle, enTitle) ->
                                val selected = sanctuaryIdx == idx
                                Surface(
                                    onClick = {
                                        TactileFeedback.playTap(context, soundOn)
                                        sanctuaryIdx = idx
                                    },
                                    shape = RoundedCornerShape(50),
                                    color = if (selected) SapphireAbyss.copy(alpha = 0.86f) else SapphireAbyss.copy(alpha = 0.44f),
                                    border = BorderStroke(
                                        1.dp,
                                        if (selected) GoldSpecular else PureWhite.copy(alpha = 0.34f)
                                    ),
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) {
                                    Text(
                                        text = if (isArabic) arTitle else enTitle,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (selected) GoldSpecular else PureWhite,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                    )
                                }
                            }
                        }

                        // B. Side-by-side City + Digital LED Countdown (saves vertical height!)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                onClick = {
                                    TactileFeedback.playTap(context, soundOn)
                                    onNavigate("prayer_times")
                                },
                                shape = RoundedCornerShape(14.dp),
                                color = SapphireAbyss.copy(alpha = 0.58f),
                                border = BorderStroke(1.2.dp, PureWhite.copy(alpha = 0.42f)),
                                modifier = Modifier
                                    .weight(0.95f)
                                    .minimumInteractiveComponentSize()
                                    .testTag("dash_city_card")
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = cityLabel,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = GoldSpecular,
                                        fontWeight = FontWeight.ExtraBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = countryLabel,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = PureWhite.copy(alpha = 0.90f),
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            Surface(
                                onClick = {
                                    TactileFeedback.playTap(context, soundOn)
                                    onNavigate("prayer_times")
                                },
                                shape = RoundedCornerShape(14.dp),
                                color = SapphireAbyss.copy(alpha = 0.68f),
                                border = BorderStroke(1.2.dp, GoldSpecular.copy(alpha = 0.55f)),
                                modifier = Modifier
                                    .weight(1.25f)
                                    .minimumInteractiveComponentSize()
                                    .testTag("iftar_countdown_card")
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = "-${cd.nextPrayerCountdown}",
                                        fontFamily = FontFamily.Monospace,
                                        fontSize = 20.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color(0xFF7BFF9C),
                                        letterSpacing = 1.sp,
                                        maxLines = 1
                                    )
                                    Text(
                                        text = if (isArabic) {
                                            "القادمة: ${cd.nextPrayerNameAr} • الإفطار $iftarStr"
                                        } else {
                                            "${cd.nextPrayerNameEn} • Iftar $iftarStr"
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = PureWhite.copy(alpha = 0.94f),
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }

                        // C. Compact Date Selector Row (< Gregorian | Hijri >)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            IconButton(
                                onClick = {
                                    TactileFeedback.playTap(context, soundOn)
                                    dayShift -= 1
                                },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("dash_prev_day_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                                    contentDescription = if (isArabic) "اليوم السابق" else "Previous Day",
                                    tint = PureWhite,
                                    modifier = Modifier.size(28.dp)
                                )
                            }

                            Surface(
                                onClick = {
                                    TactileFeedback.playTap(context, soundOn)
                                    if (dayShift != 0) dayShift = 0 else onNavigate("hijri_calendar")
                                },
                                shape = RoundedCornerShape(12.dp),
                                color = SapphireAbyss.copy(alpha = 0.56f),
                                border = BorderStroke(1.1.dp, PureWhite.copy(alpha = 0.36f)),
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .testTag("dash_date_pill")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = hijriFormatted,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = GoldSpecular,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f),
                                        textAlign = TextAlign.Center
                                    )
                                    Text(
                                        text = "•",
                                        color = PureWhite.copy(alpha = 0.6f),
                                        modifier = Modifier.padding(horizontal = 4.dp)
                                    )
                                    Text(
                                        text = gregFormatted,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = PureWhite,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f),
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }

                            IconButton(
                                onClick = {
                                    TactileFeedback.playTap(context, soundOn)
                                    dayShift += 1
                                },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("dash_next_day_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                    contentDescription = if (isArabic) "اليوم التالي" else "Next Day",
                                    tint = PureWhite,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                        }

                        // D. ALL 6 Prayer Rows (Fajr, Shorouq, Dhuhr, Asr, Maghrib, Isha) ALWAYS Visible!
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = SapphireAbyss.copy(alpha = 0.58f),
                            border = BorderStroke(1.2.dp, PureWhite.copy(alpha = 0.36f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                                .testTag("dash_prayer_table")
                        ) {
                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                Column(modifier = Modifier.fillMaxSize()) {
                                    prayerRows.forEachIndexed { index, row ->
                                        val isHighlighted = index == activePrayerIdx
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .weight(1f)
                                                .background(
                                                    if (isHighlighted) {
                                                        Brush.horizontalGradient(
                                                            listOf(
                                                                Color(0xFF4C8AA8).copy(alpha = 0.85f),
                                                                Color(0xFF2D6580).copy(alpha = 0.90f)
                                                            )
                                                        )
                                                    } else {
                                                        Brush.horizontalGradient(
                                                            listOf(
                                                                SapphireAbyss.copy(alpha = 0.44f),
                                                                SapphireDeep.copy(alpha = 0.48f)
                                                            )
                                                        )
                                                    }
                                                )
                                                .clickable {
                                                    TactileFeedback.playTap(context, soundOn)
                                                    onNavigate("prayer_times")
                                                }
                                                .padding(horizontal = 14.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = row.nameEn,
                                                style = MaterialTheme.typography.titleSmall,
                                                color = if (isHighlighted) PureWhite else GoldSpecular,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.weight(1f),
                                                textAlign = TextAlign.Start,
                                                maxLines = 1
                                            )
                                            Text(
                                                text = row.formattedTime,
                                                style = MaterialTheme.typography.titleMedium,
                                                color = PureWhite,
                                                fontWeight = FontWeight.ExtraBold,
                                                modifier = Modifier.weight(0.95f),
                                                textAlign = TextAlign.Center,
                                                maxLines = 1
                                            )
                                            Text(
                                                text = row.nameAr,
                                                style = MaterialTheme.typography.titleSmall,
                                                color = if (isHighlighted) PureWhite else GoldSpecular,
                                                fontWeight = FontWeight.ExtraBold,
                                                modifier = Modifier.weight(1f),
                                                textAlign = TextAlign.End,
                                                maxLines = 1
                                            )
                                        }
                                        if (index < prayerRows.lastIndex) {
                                            HorizontalDivider(
                                                color = PureWhite.copy(alpha = 0.16f),
                                                thickness = 0.8.dp
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // 3. Compact Action Strip: Adhan Play/Stop Pill + Salawat +1 Pill
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        onClick = {
                            TactileFeedback.playTap(context, soundOn)
                            AdhanAudioPlayer.toggle(context, activeVoice.id)
                        },
                        shape = RoundedCornerShape(14.dp),
                        color = if (isAdhanPlaying) Color(0xFF2D6580).copy(alpha = 0.94f) else SapphireAbyss.copy(alpha = 0.72f),
                        border = BorderStroke(
                            1.2.dp,
                            if (isAdhanPlaying) GoldSpecular else PureWhite.copy(alpha = 0.36f)
                        ),
                        modifier = Modifier
                            .weight(1.15f)
                            .height(48.dp)
                            .testTag("dash_makkah_adhan_btn")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = if (isAdhanPlaying) Icons.Default.Stop else Icons.Default.VolumeUp,
                                contentDescription = null,
                                tint = GoldSpecular,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = if (isAdhanPlaying) {
                                    if (isArabic) "إيقاف الأذان" else "Stop Adhan"
                                } else {
                                    if (isArabic) "استماع للأذان" else "Play Adhan"
                                },
                                style = MaterialTheme.typography.labelLarge,
                                color = PureWhite,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Surface(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            TactileFeedback.playBeadClick(context, soundOn)
                            onIncrementSalawat()
                        },
                        shape = RoundedCornerShape(14.dp),
                        color = Color.Transparent,
                        border = BorderStroke(1.2.dp, GoldSpecular),
                        modifier = Modifier
                            .weight(1.25f)
                            .height(48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Brush.horizontalGradient(listOf(PremiumGold, GoldSpecular, PremiumGoldDark)))
                            .testTag("dash_salawat_btn")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.TouchApp,
                                contentDescription = null,
                                tint = SapphireAbyss,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(5.dp))
                            Text(
                                text = if (isArabic) "صلِّ ﷺ +1 ($totalTasbeeh)" else "Salawat +1 ($totalTasbeeh)",
                                style = MaterialTheme.typography.labelLarge,
                                color = SapphireAbyss,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                // 4. Compact 3 x 2 Quick Action Grid (always visible without scrolling!)
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    for (rowIdx in 0 until 2) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            for (colIdx in 0 until 3) {
                                val item = gridItems[rowIdx * 3 + colIdx]
                                CompactThreeDGridTile(
                                    item = item,
                                    onClick = {
                                        TactileFeedback.playTap(context, soundOn)
                                        onNavigate(item.route)
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CompactThreeDGridTile(
    item: LuxuryHubGridItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    ThreeDEmeraldCard(
        onClick = onClick,
        modifier = modifier
            .height(62.dp)
            .testTag("dash_hub_${item.route}"),
        cornerRadius = 14.dp,
        borderWidth = 1.2.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 6.dp, vertical = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            if (item.isTasbeehBeads) {
                Canvas(modifier = Modifier.size(24.dp)) {
                    val cx = size.width / 2f
                    val cy = size.height * 0.45f
                    val r = size.minDimension * 0.34f
                    val count = 10
                    for (i in 0 until count) {
                        val a = (2.0 * Math.PI * i) / count
                        val bx = cx + r * kotlin.math.cos(a).toFloat()
                        val by = cy + r * kotlin.math.sin(a).toFloat()
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(GoldSpecular, PremiumGold, PremiumGoldDark),
                                center = Offset(bx - 1f, by - 1f),
                                radius = 4f
                            ),
                            radius = 2.8f,
                            center = Offset(bx, by)
                        )
                    }
                    val tasselTop = cy + r + 2f
                    drawLine(
                        brush = Brush.verticalGradient(listOf(GoldSpecular, PremiumGoldDark)),
                        start = Offset(cx, tasselTop),
                        end = Offset(cx, tasselTop + 6f),
                        strokeWidth = 2f,
                        cap = StrokeCap.Round
                    )
                }
            } else {
                Icon(
                    imageVector = item.icon,
                    contentDescription = item.title,
                    tint = GoldSpecular,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(Modifier.height(2.dp))
            Text(
                text = item.title,
                style = MaterialTheme.typography.labelMedium,
                color = PureWhite,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
