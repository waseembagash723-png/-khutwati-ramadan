package com.example.ui.screens

import android.content.Intent
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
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
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.material.icons.filled.Settings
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
import com.example.ui.components.SponsoredAdCard
import com.example.ui.components.ThreeDEmeraldCard
import com.example.ui.components.ThreeDGoldPillButton
import com.example.ui.components.ThreeDParchmentCard
import com.example.ui.theme.DarkText
import com.example.ui.theme.GoldSpecular
import com.example.ui.theme.PremiumGold
import com.example.ui.theme.PremiumGoldDark
import com.example.ui.theme.PremiumGoldLight
import com.example.ui.theme.PureWhite
import com.example.ui.theme.QuranMushafFontFamily
import com.example.ui.theme.SapphireAbyss
import com.example.ui.theme.SapphireDeep
import com.example.ui.theme.SapphireRoyal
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

    // Allow stepping forward/backward days directly from the date card arrows
    var dayShift by remember { mutableIntStateOf(0) }
    // Sanctuary backdrop switcher (Bait al-Maqdis / Al-Haram al-Makki / Al-Masjid an-Nabawi)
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
    } else {
        rawHijri
    }
    val rawGreg = HijriCalendarService.formatGregorianDate(displayCal, isArabic)
    val gregFormatted = if (prayerSettings.useEasternArabicNumerals) {
        PrayerTimeCalculator.toEasternArabicDigits(rawGreg)
    } else {
        rawGreg
    }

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
    } else {
        -1
    }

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
        LuxuryHubGridItem(if (isArabic) "القرآن الكريم" else "Holy Quran", Icons.Default.MenuBook, "quran"),
        LuxuryHubGridItem(if (isArabic) "أدعية وأذكار" else "Adhkar & Duas", Icons.Default.VolunteerActivism, "adhkar"),
        LuxuryHubGridItem(if (isArabic) "السبحة الإلكترونية" else "Tasbeeh", Icons.Default.Grain, "tasbeeh", isTasbeehBeads = true),
        LuxuryHubGridItem(if (isArabic) "اتجاه القبلة" else "Qibla", Icons.Default.Explore, "qibla"),
        LuxuryHubGridItem(if (isArabic) "إمساكية رمضان" else "Imsakiya", Icons.Default.CalendarMonth, "calendar"),
        LuxuryHubGridItem(if (isArabic) "خطتي والزكاة" else "Plan & Zakat", Icons.Default.Mosque, "plan")
    )

    val cityLabel = if (isArabic) bundle.localState.profile.city else prayerSettings.cityName
    val countryLabel = if (isArabic) bundle.localState.profile.country else prayerSettings.countryName

    EmeraldLuxuryBackdrop {
        Column(modifier = Modifier.fillMaxSize()) {
            // Top Frosted Glass Header Bar: Menu | Title | Share + Bell + Settings
            Surface(
                color = SapphireAbyss.copy(alpha = 0.82f),
                shadowElevation = 6.dp
            ) {
                Column {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .padding(horizontal = 8.dp, vertical = 6.dp),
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
                                modifier = Modifier.size(28.dp)
                            )
                        }

                        Text(
                            text = if (isArabic) "خُطَّتي الرمضانية" else "Khutwati Ramadan",
                            fontFamily = QuranMushafFontFamily,
                            fontSize = 22.sp,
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
                                            if (isArabic) "تطبيق خُطَّتي الرمضانية — مواقيت الصلاة، القرآن الكريم، القبلة، الأذكار والسبحة بدون نت."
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
                                    modifier = Modifier.size(22.dp)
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

                            IconButton(
                                onClick = {
                                    TactileFeedback.playTap(context, soundOn)
                                    onNavigate("settings")
                                },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("dash_settings_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Settings,
                                    contentDescription = strings.settingsTitle,
                                    tint = PureWhite,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }
                    }
                    HorizontalDivider(color = PureWhite.copy(alpha = 0.28f), thickness = 1.dp)
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Iconic Mosque + Crescent + Smoke/Mist Hero Frame with Frosted Glassmorphism Overlay
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 8.dp)
                            .clip(RoundedCornerShape(24.dp))
                            .border(
                                1.6.dp,
                                Brush.linearGradient(
                                    listOf(PureWhite.copy(alpha = 0.55f), GoldSpecular.copy(alpha = 0.50f), PureWhite.copy(alpha = 0.22f))
                                ),
                                RoundedCornerShape(24.dp)
                            )
                    ) {
                        // Crisp High-Resolution Sanctuary Mosque Image (Makkah / Bait al-Maqdis / Madinah)
                        val activeSanctuary = sanctuaries[sanctuaryIdx.coerceIn(sanctuaries.indices)]
                        Image(
                            painter = painterResource(activeSanctuary.first),
                            contentDescription = if (isArabic) activeSanctuary.second else activeSanctuary.third,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.matchParentSize()
                        )
                        // Atmospheric Animated Smoke/Mist ("السموك")
                        Canvas(modifier = Modifier.matchParentSize()) {
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(
                                        GoldSpecular.copy(alpha = 0.16f),
                                        PremiumGold.copy(alpha = 0.09f),
                                        Color.Transparent
                                    ),
                                    center = Offset(size.width * (0.34f + mistDrift), size.height * 0.25f),
                                    radius = size.width * 0.48f
                                ),
                                radius = size.width * 0.48f,
                                center = Offset(size.width * (0.34f + mistDrift), size.height * 0.25f)
                            )
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(
                                        PureWhite.copy(alpha = 0.14f),
                                        Color(0xFF4F87FF).copy(alpha = 0.14f),
                                        Color.Transparent
                                    ),
                                    center = Offset(size.width * (0.68f - mistDrift), size.height * 0.42f),
                                    radius = size.width * 0.44f
                                ),
                                radius = size.width * 0.44f,
                                center = Offset(size.width * (0.68f - mistDrift), size.height * 0.42f)
                            )
                        }
                        // Clear, Eye-Comfortable Frosted Glass Tint preserving Mosque Detail
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(
                                            SapphireAbyss.copy(alpha = 0.22f),
                                            SapphireDeep.copy(alpha = 0.36f),
                                            Color(0xFF284862).copy(alpha = 0.56f)
                                        )
                                    )
                                )
                        )

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            // Crisp Sanctuary Switcher Strip (الحرم المكي • بيت المقدس • المسجد النبوي)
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
                                        color = if (selected) SapphireAbyss.copy(alpha = 0.84f) else SapphireAbyss.copy(alpha = 0.44f),
                                        border = BorderStroke(
                                            1.dp,
                                            if (selected) GoldSpecular else PureWhite.copy(alpha = 0.35f)
                                        ),
                                        modifier = Modifier.minimumInteractiveComponentSize()
                                    ) {
                                        Text(
                                            text = if (isArabic) arTitle else enTitle,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = if (selected) GoldSpecular else PureWhite,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                        )
                                    }
                                }
                            }
                            // 1. Centered Frosted Glass City & Country Box
                            Surface(
                                onClick = {
                                    TactileFeedback.playTap(context, soundOn)
                                    onNavigate("prayer_times")
                                },
                                shape = RoundedCornerShape(16.dp),
                                color = SapphireAbyss.copy(alpha = 0.56f),
                                border = BorderStroke(
                                    1.4.dp,
                                    Brush.linearGradient(listOf(PureWhite.copy(alpha = 0.55f), PureWhite.copy(alpha = 0.18f)))
                                ),
                                shadowElevation = 4.dp,
                                modifier = Modifier
                                    .fillMaxWidth(0.76f)
                                    .minimumInteractiveComponentSize()
                                    .testTag("dash_city_card")
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = cityLabel,
                                        style = MaterialTheme.typography.headlineSmall,
                                        color = GoldSpecular,
                                        fontWeight = FontWeight.ExtraBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = countryLabel,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = PureWhite.copy(alpha = 0.90f),
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            // 2. Centered Frosted Glass Digital LED Countdown Box ("العداد")
                            Surface(
                                onClick = {
                                    TactileFeedback.playTap(context, soundOn)
                                    onNavigate("prayer_times")
                                },
                                shape = RoundedCornerShape(14.dp),
                                color = SapphireAbyss.copy(alpha = 0.64f),
                                border = BorderStroke(
                                    1.4.dp,
                                    Brush.linearGradient(listOf(PureWhite.copy(alpha = 0.52f), GoldSpecular.copy(alpha = 0.45f), PureWhite.copy(alpha = 0.18f)))
                                ),
                                shadowElevation = 4.dp,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("iftar_countdown_card")
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = "-${cd.nextPrayerCountdown}",
                                        fontFamily = FontFamily.Monospace,
                                        fontSize = 26.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color(0xFF7BFF9C),
                                        letterSpacing = 1.5.sp
                                    )
                                    val iftarStr = "%02d:%02d:%02d".format(cd.iftarHours, cd.iftarMinutes, cd.iftarSeconds)
                                    Text(
                                        text = if (isArabic) {
                                            "القادمة: ${cd.nextPrayerNameAr} • الإفطار $iftarStr"
                                        } else {
                                            "Next: ${cd.nextPrayerNameEn} • Iftar $iftarStr"
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = PureWhite.copy(alpha = 0.92f),
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }

                            // 2b. Quick Al-Haram al-Makki Adhan Voice Pill
                            val isAdhanPlaying = adhanPlayback.isPlaying
                            Surface(
                                onClick = {
                                    TactileFeedback.playTap(context, soundOn)
                                    AdhanAudioPlayer.toggle(context, activeVoice.id)
                                },
                                shape = RoundedCornerShape(50),
                                color = if (isAdhanPlaying) Color(0xFF2D6580).copy(alpha = 0.92f) else SapphireAbyss.copy(alpha = 0.62f),
                                border = BorderStroke(
                                    1.2.dp,
                                    if (isAdhanPlaying) GoldSpecular else PureWhite.copy(alpha = 0.42f)
                                ),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("dash_makkah_adhan_btn")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = if (isAdhanPlaying) Icons.Default.Stop else Icons.Default.VolumeUp,
                                        contentDescription = null,
                                        tint = GoldSpecular,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = if (isAdhanPlaying) {
                                            if (isArabic) "إيقاف الأذان • ${activeVoice.nameAr}" else "Stop Adhan • ${activeVoice.nameEn}"
                                        } else {
                                            if (isArabic) "استماع لأذان الحرم المكي • ${activeVoice.nameAr}" else "Listen: Makkah Adhan • ${activeVoice.nameEn}"
                                        },
                                        style = MaterialTheme.typography.labelLarge,
                                        color = PureWhite,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            // 3. Frosted Glass Date Selector Card with < > Arrows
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
                                        modifier = Modifier.size(34.dp)
                                    )
                                }

                                Surface(
                                    onClick = {
                                        TactileFeedback.playTap(context, soundOn)
                                        if (dayShift != 0) dayShift = 0 else onNavigate("hijri_calendar")
                                    },
                                    shape = RoundedCornerShape(16.dp),
                                    color = SapphireAbyss.copy(alpha = 0.56f),
                                    border = BorderStroke(
                                        1.4.dp,
                                        Brush.linearGradient(listOf(PureWhite.copy(alpha = 0.52f), PureWhite.copy(alpha = 0.18f)))
                                    ),
                                    shadowElevation = 4.dp,
                                    modifier = Modifier
                                        .weight(1f)
                                        .minimumInteractiveComponentSize()
                                        .testTag("dash_date_pill")
                                ) {
                                    Column(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text(
                                            text = gregFormatted,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = PureWhite,
                                            fontWeight = FontWeight.ExtraBold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            textAlign = TextAlign.Center
                                        )
                                        Text(
                                            text = hijriFormatted,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = GoldSpecular,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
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
                                        modifier = Modifier.size(34.dp)
                                    )
                                }
                            }

                            // 4. Translucent Frosted Glass 6-Row Bilingual Prayer Table
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = SapphireAbyss.copy(alpha = 0.54f),
                                border = BorderStroke(
                                    1.4.dp,
                                    Brush.linearGradient(listOf(PureWhite.copy(alpha = 0.52f), PureWhite.copy(alpha = 0.20f)))
                                ),
                                shadowElevation = 6.dp,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("dash_prayer_table")
                            ) {
                                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                    Column(modifier = Modifier.fillMaxWidth()) {
                                        prayerRows.forEachIndexed { index, row ->
                                            val isHighlighted = index == activePrayerIdx
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .background(
                                                        if (isHighlighted) {
                                                            Brush.horizontalGradient(
                                                                listOf(
                                                                    Color(0xFF4C8AA8).copy(alpha = 0.80f),
                                                                    Color(0xFF2D6580).copy(alpha = 0.85f)
                                                                )
                                                            )
                                                        } else {
                                                            Brush.horizontalGradient(
                                                                listOf(
                                                                    SapphireAbyss.copy(alpha = 0.42f),
                                                                    SapphireDeep.copy(alpha = 0.46f)
                                                                )
                                                            )
                                                        }
                                                    )
                                                    .clickable {
                                                        TactileFeedback.playTap(context, soundOn)
                                                        onNavigate("prayer_times")
                                                    }
                                                    .padding(horizontal = 16.dp, vertical = 13.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = row.nameEn,
                                                    style = MaterialTheme.typography.titleMedium,
                                                    color = if (isHighlighted) PureWhite else GoldSpecular,
                                                    fontWeight = FontWeight.Bold,
                                                    modifier = Modifier.weight(1f),
                                                    textAlign = TextAlign.Start
                                                )
                                                Text(
                                                    text = row.formattedTime,
                                                    style = MaterialTheme.typography.titleLarge,
                                                    color = PureWhite,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    modifier = Modifier.weight(0.9f),
                                                    textAlign = TextAlign.Center
                                                )
                                                Text(
                                                    text = row.nameAr,
                                                    style = MaterialTheme.typography.titleMedium,
                                                    color = if (isHighlighted) PureWhite else GoldSpecular,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    modifier = Modifier.weight(1f),
                                                    textAlign = TextAlign.End
                                                )
                                            }
                                            if (index < prayerRows.lastIndex) {
                                                HorizontalDivider(
                                                    color = PureWhite.copy(alpha = 0.18f),
                                                    thickness = 1.dp
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // 2 x 3 Quick Action Tiles below the Prayer Table
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        for (rowIdx in 0 until 3) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                for (colIdx in 0 until 2) {
                                    val item = gridItems[rowIdx * 2 + colIdx]
                                    ThreeDGridTile(
                                        item = item,
                                        onClick = { onNavigate(item.route) },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }
                }

                // Salawat Upon Prophet Muhammad ﷺ Interactive 3D Card
                item {
                    val totalTasbeeh = bundle.localState.adhkarProgress.totalTasbeeh
                    ThreeDParchmentCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp)
                            .animateContentSize(spring(stiffness = Spring.StiffnessMediumLow)),
                        cornerRadius = 22.dp
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = if (isArabic) "الصلاة على النبي ﷺ" else "Salawat Reminder ﷺ",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = SapphireDeep,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                Surface(shape = RoundedCornerShape(50), color = SapphireDeep) {
                                    Text(
                                        text = if (isArabic) "رصيدك: $totalTasbeeh" else "Total: $totalTasbeeh",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = GoldSpecular,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                                    )
                                }
                            }
                            Text(
                                text = "اللَّهُمَّ صَلِّ وَسَلِّمْ وَبَارِكْ عَلَى نَبِيِّنَا مُحَمَّدٍ ﷺ",
                                fontFamily = QuranMushafFontFamily,
                                fontSize = 22.sp,
                                lineHeight = 34.sp,
                                fontWeight = FontWeight.Bold,
                                color = DarkText
                            )
                            ThreeDGoldPillButton(
                                text = if (isArabic) "صلِّ على النبي ﷺ (+1)" else "Send Salawat ﷺ (+1)",
                                icon = Icons.Default.TouchApp,
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    TactileFeedback.playBeadClick(context, soundOn)
                                    onIncrementSalawat()
                                },
                                modifier = Modifier.fillMaxWidth(),
                                height = 50.dp
                            )
                        }
                    }
                }

                // 30% Online Sponsored Ad Slot
                item {
                    SponsoredAdCard(
                        placementKey = "dashboard_footer",
                        isOnline = bundle.isOnline,
                        isArabic = isArabic,
                        modifier = Modifier.padding(horizontal = 14.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun ThreeDGridTile(
    item: LuxuryHubGridItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    ThreeDEmeraldCard(
        onClick = onClick,
        modifier = modifier
            .height(108.dp)
            .testTag("dash_hub_${item.route}"),
        cornerRadius = 20.dp,
        borderWidth = 1.6.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            if (item.isTasbeehBeads) {
                Canvas(modifier = Modifier.size(42.dp)) {
                    val cx = size.width / 2f
                    val cy = size.height * 0.44f
                    val r = size.minDimension * 0.34f
                    val count = 12
                    for (i in 0 until count) {
                        val a = (2.0 * Math.PI * i) / count
                        val bx = cx + r * kotlin.math.cos(a).toFloat()
                        val by = cy + r * kotlin.math.sin(a).toFloat()
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(GoldSpecular, PremiumGold, PremiumGoldDark),
                                center = Offset(bx - 1.5f, by - 1.5f),
                                radius = 6f
                            ),
                            radius = 4.6f,
                            center = Offset(bx, by)
                        )
                    }
                    val tasselTop = cy + r + 3f
                    drawLine(
                        brush = Brush.verticalGradient(listOf(GoldSpecular, PremiumGoldDark)),
                        start = Offset(cx, tasselTop),
                        end = Offset(cx - 4f, tasselTop + 10f),
                        strokeWidth = 2.6f,
                        cap = StrokeCap.Round
                    )
                    drawLine(
                        brush = Brush.verticalGradient(listOf(GoldSpecular, PremiumGoldDark)),
                        start = Offset(cx, tasselTop),
                        end = Offset(cx, tasselTop + 12f),
                        strokeWidth = 2.8f,
                        cap = StrokeCap.Round
                    )
                    drawLine(
                        brush = Brush.verticalGradient(listOf(GoldSpecular, PremiumGoldDark)),
                        start = Offset(cx, tasselTop),
                        end = Offset(cx + 4f, tasselTop + 10f),
                        strokeWidth = 2.6f,
                        cap = StrokeCap.Round
                    )
                }
            } else {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                colors = listOf(PremiumGold.copy(alpha = 0.28f), Color.Transparent)
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = item.title,
                        tint = GoldSpecular,
                        modifier = Modifier.size(30.dp)
                    )
                }
            }
            Spacer(Modifier.height(4.dp))
            Text(
                text = item.title,
                style = MaterialTheme.typography.titleSmall,
                color = PureWhite,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
