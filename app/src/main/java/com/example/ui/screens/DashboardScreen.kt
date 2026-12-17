package com.example.ui.screens

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.EventNote
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Grain
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.VolunteerActivism
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.domain.model.AppLanguage
import com.example.domain.model.DailyScheduleItem
import com.example.domain.model.ScheduleStatus
import com.example.domain.services.HijriCalendarService
import com.example.domain.services.TactileFeedback
import com.example.localization.AppStrings
import com.example.ui.DashboardUiBundle
import com.example.ui.components.EmeraldLuxuryBackdrop
import com.example.ui.components.LocalOpenDrawer
import com.example.ui.components.MissedActivityBanner
import com.example.ui.components.ScheduleTimelineCard
import com.example.ui.components.SponsoredAdCard
import com.example.ui.components.ThreeDCircleIconBtn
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

private data class LuxuryHubGridItem(
    val title: String,
    val icon: ImageVector,
    val route: String,
    val isTasbeehBeads: Boolean = false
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
    val lang = bundle.localState.language
    val isArabic = lang == AppLanguage.AR
    val soundOn = bundle.localState.notificationSettings.adhanSoundEnabled
    val cd = bundle.countdown
    val todayDay = cd.ramadanDay
    val todayItems = bundle.schedule.filter { it.ramadanDay.toInt() == todayDay }
    val completedCount = todayItems.count { it.status == ScheduleStatus.COMPLETED.raw }
    val totalCount = todayItems.size.coerceAtLeast(1)
    val completionPct = (completedCount * 100) / totalCount

    val missedItem = todayItems.firstOrNull { item ->
        val status = ScheduleStatus.fromRaw(item.status)
        status == ScheduleStatus.MISSED || (status == ScheduleStatus.PENDING && item.endMinutes < cd.currentTimeMinutes - 15)
    }

    val hijriFormatted = HijriCalendarService.formatHijriDate(cd.hijriDate, isArabic)
    val gregFormatted = if (isArabic) cd.gregorianDateAr else cd.gregorianDateEn

    val gridItems = listOf(
        LuxuryHubGridItem(if (isArabic) "القرآن الكريم" else "Holy Quran", Icons.Default.MenuBook, "quran"),
        LuxuryHubGridItem(if (isArabic) "مواقيت الصلاة" else "Prayer Times", Icons.Default.Mosque, "prayer_times"),
        LuxuryHubGridItem(if (isArabic) "السبحة الإلكترونية" else "Electronic Tasbeeh", Icons.Default.Grain, "tasbeeh", isTasbeehBeads = true),
        LuxuryHubGridItem(if (isArabic) "الأذكار والأدعية" else "Adhkar & Duas", Icons.Default.VolunteerActivism, "adhkar"),
        LuxuryHubGridItem(if (isArabic) "إمساكية رمضان" else "Ramadan Imsakiya", Icons.Default.CalendarMonth, "calendar"),
        LuxuryHubGridItem(if (isArabic) "اتجاه القبلة" else "Qibla Direction", Icons.Default.Explore, "qibla")
    )

    EmeraldLuxuryBackdrop {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Celestial Sapphire Mosque & Crescent Hero matching Screenshot 01
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(276.dp)
                ) {
                    Image(
                        painter = painterResource(R.drawable.img_welcome_hero),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        SapphireAbyss.copy(alpha = 0.56f),
                                        SapphireAbyss.copy(alpha = 0.22f),
                                        SapphireDeep.copy(alpha = 0.90f),
                                        SapphireDeep
                                    )
                                )
                            )
                    )

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .statusBarsPadding()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.SpaceBetween,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            val openDrawer = LocalOpenDrawer.current
                            ThreeDCircleIconBtn(
                                icon = Icons.Default.Menu,
                                contentDescription = if (isArabic) "القائمة الجانبية" else "Side Menu",
                                onClick = {
                                    if (openDrawer != null) openDrawer() else onNavigate("more")
                                },
                                modifier = Modifier.testTag("dash_menu_btn")
                            )

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Surface(
                                    onClick = {
                                        TactileFeedback.playTap(context, soundOn)
                                        onNavigate("prayer_times")
                                    },
                                    shape = RoundedCornerShape(50),
                                    color = SapphireAbyss.copy(alpha = 0.85f),
                                    border = BorderStroke(1.2.dp, PremiumGold),
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(Icons.Default.LocationOn, contentDescription = null, tint = GoldSpecular, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text(
                                            text = if (isArabic) bundle.localState.profile.city else bundle.localState.prayerSettings.cityName,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = PureWhite,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }

                                Surface(
                                    onClick = {
                                        TactileFeedback.playTap(context, soundOn)
                                        onToggleLanguage()
                                    },
                                    shape = RoundedCornerShape(50),
                                    color = SapphireAbyss.copy(alpha = 0.85f),
                                    border = BorderStroke(1.2.dp, PremiumGold),
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("dash_language_toggle")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(Icons.Default.Language, contentDescription = strings.languageLabel, tint = GoldSpecular, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text(
                                            text = if (isArabic) "EN" else "عربي",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = GoldSpecular,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }

                            ThreeDCircleIconBtn(
                                icon = Icons.Default.Notifications,
                                contentDescription = strings.notificationsTitle,
                                showBadge = true,
                                onClick = {
                                    onTriggerBellChime()
                                    onNavigate("notifications")
                                },
                                modifier = Modifier.testTag("dash_notif_button")
                            )
                        }

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(bottom = 6.dp)
                        ) {
                            Text(
                                text = if (isArabic) "رمضان كريم" else "Ramadan Kareem",
                                fontFamily = QuranMushafFontFamily,
                                fontSize = 42.sp,
                                lineHeight = 48.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = GoldSpecular,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = if (isArabic) "تقبل الله منا ومنكم • أهلاً ${bundle.localState.profile.displayName}"
                                else "TaqabbalAllahu Minna • Welcome ${bundle.localState.profile.displayName}",
                                style = MaterialTheme.typography.titleMedium,
                                color = PureWhite,
                                fontWeight = FontWeight.SemiBold,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }

            // Frosted Pearl-Cream Hijri Date Pill (tapping opens Hijri & Moon Phases Screen)
            item {
                ThreeDParchmentCard(
                    onClick = { onNavigate("hijri_calendar") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                        .testTag("dash_date_pill"),
                    cornerRadius = 22.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Icon(Icons.Default.NightsStay, contentDescription = null, tint = SapphireDeep, modifier = Modifier.size(26.dp))
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = hijriFormatted,
                                style = MaterialTheme.typography.titleLarge,
                                color = DarkText,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (isArabic) "الموافق $gregFormatted • مراحل الهلال"
                                else "$gregFormatted • Moon Phases",
                                style = MaterialTheme.typography.bodySmall,
                                color = SapphireRoyal,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = SapphireDeep, modifier = Modifier.size(24.dp))
                    }
                }
            }

            // 2 x 3 Glossy 3D Sapphire & Gold Action Grid matching Screenshot 01
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    for (rowIdx in 0 until 3) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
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

            // Live Next Prayer & Iftar 3D Countdown Card
            item {
                ThreeDEmeraldCard(
                    onClick = { onNavigate("prayer_times") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .testTag("iftar_countdown_card"),
                    cornerRadius = 22.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${strings.nextPrayer}: ${if (isArabic) cd.nextPrayerNameAr else cd.nextPrayerNameEn} • ${if (isArabic) cd.nextPrayerTimeAr else cd.nextPrayerTimeEn}",
                                style = MaterialTheme.typography.titleMedium,
                                color = GoldSpecular,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "${strings.timeUntilIftar}: %02d:%02d:%02d".format(cd.iftarHours, cd.iftarMinutes, cd.iftarSeconds),
                                style = MaterialTheme.typography.titleMedium,
                                color = PureWhite,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = SapphireAbyss,
                            border = BorderStroke(1.2.dp, PremiumGold)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.Schedule, contentDescription = null, tint = GoldSpecular, modifier = Modifier.size(20.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = cd.nextPrayerCountdown,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = GoldSpecular,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            // Salawat Upon Prophet Muhammad ﷺ Interactive 3D Reminder Card
            item {
                val totalTasbeeh = bundle.localState.adhkarProgress.totalTasbeeh
                ThreeDParchmentCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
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
                            fontSize = 23.sp,
                            lineHeight = 36.sp,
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
                            height = 52.dp
                        )
                    }
                }
            }

            if (cd.hijriDate.isLastTenNights) {
                item {
                    ThreeDEmeraldCard(
                        onClick = { onNavigate("last_ten_nights") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Star, contentDescription = null, tint = GoldSpecular, modifier = Modifier.size(28.dp))
                            Spacer(Modifier.width(12.dp))
                            Text(
                                text = strings.lastTenNightsTitle,
                                style = MaterialTheme.typography.titleLarge,
                                color = PureWhite,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.weight(1f)
                            )
                            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = GoldSpecular)
                        }
                    }
                }
            }

            // Ready-Made Plans & Today's Schedule Compact Card
            item {
                ThreeDEmeraldCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .testTag("daily_progress_card"),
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
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.EventNote, contentDescription = null, tint = GoldSpecular, modifier = Modifier.size(26.dp))
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = if (isArabic) "خطتك اليومية ($completionPct%)" else "Today's Ready Plan ($completionPct%)",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = PureWhite,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Surface(
                                onClick = {
                                    TactileFeedback.playTap(context, soundOn)
                                    onNavigate("plan")
                                },
                                shape = RoundedCornerShape(50),
                                color = PremiumGold,
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Text(
                                    text = if (isArabic) "تغيير الخطة" else "Switch Plan",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = SapphireAbyss,
                                    fontWeight = FontWeight.ExtraBold,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                                )
                            }
                        }

                        LinearProgressIndicator(
                            progress = { completionPct / 100f },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(10.dp)
                                .clip(RoundedCornerShape(5.dp)),
                            color = GoldSpecular,
                            trackColor = SapphireAbyss
                        )

                        if (missedItem != null) {
                            MissedActivityBanner(
                                item = missedItem,
                                language = lang,
                                strings = strings,
                                onReschedule = { onRescheduleMissed(missedItem) },
                                onSkip = { onSkipMissed(missedItem) },
                                onComplete = { onToggleSchedule(missedItem) }
                            )
                        }

                        todayItems.take(3).forEach { item ->
                            ScheduleTimelineCard(
                                item = item,
                                language = lang,
                                onToggleComplete = {
                                    TactileFeedback.playTap(context, soundOn)
                                    onToggleSchedule(item)
                                },
                                onClick = { onNavigate("plan") }
                            )
                        }
                    }
                }
            }

            // 30% Online Sponsored Ad Slot
            item {
                SponsoredAdCard(
                    placementKey = "dashboard_footer",
                    isOnline = bundle.isOnline,
                    isArabic = isArabic,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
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
            .height(126.dp)
            .testTag("dash_hub_${item.route}"),
        cornerRadius = 22.dp,
        borderWidth = 1.8.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            if (item.isTasbeehBeads) {
                // Draw golden 3D rosary ring with tassel matching screenshot 01
                Canvas(modifier = Modifier.size(50.dp)) {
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
                                radius = 7f
                            ),
                            radius = 5.2f,
                            center = Offset(bx, by)
                        )
                    }
                    // Golden tassel hanging below rosary
                    val tasselTop = cy + r + 3f
                    drawLine(
                        brush = Brush.verticalGradient(listOf(GoldSpecular, PremiumGoldDark)),
                        start = Offset(cx, tasselTop),
                        end = Offset(cx - 5f, tasselTop + 12f),
                        strokeWidth = 3f,
                        cap = StrokeCap.Round
                    )
                    drawLine(
                        brush = Brush.verticalGradient(listOf(GoldSpecular, PremiumGoldDark)),
                        start = Offset(cx, tasselTop),
                        end = Offset(cx, tasselTop + 14f),
                        strokeWidth = 3.2f,
                        cap = StrokeCap.Round
                    )
                    drawLine(
                        brush = Brush.verticalGradient(listOf(GoldSpecular, PremiumGoldDark)),
                        start = Offset(cx, tasselTop),
                        end = Offset(cx + 5f, tasselTop + 12f),
                        strokeWidth = 3f,
                        cap = StrokeCap.Round
                    )
                }
            } else {
                Box(
                    modifier = Modifier
                        .size(52.dp)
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
                        modifier = Modifier.size(36.dp)
                    )
                }
            }
            Spacer(Modifier.height(6.dp))
            Text(
                text = item.title,
                style = MaterialTheme.typography.titleMedium,
                color = PureWhite,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
