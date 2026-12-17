package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.domain.model.AppLanguage
import com.example.domain.model.DailyScheduleItem
import com.example.domain.model.ScheduleStatus
import com.example.domain.services.HijriCalendarService
import com.example.localization.AppStrings
import com.example.ui.DashboardUiBundle
import com.example.ui.components.CircularProgressRing
import com.example.ui.components.GoldPrimaryButton
import com.example.ui.components.IslamicGeometricOverlay
import com.example.ui.components.MissedActivityBanner
import com.example.ui.components.ScheduleTimelineCard
import com.example.ui.components.SponsoredAdCard
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldLightTint
import com.example.ui.theme.EmeraldSecondary
import com.example.ui.theme.PremiumGold
import com.example.ui.theme.PremiumGoldDark
import com.example.ui.theme.PremiumGoldLight
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SuccessGreen
import kotlin.math.ceil

private data class OfficialToolEntry(
    val number: String,
    val title: String,
    val description: String,
    val icon: ImageVector,
    val route: String
)

@Composable
fun DashboardScreen(
    bundle: DashboardUiBundle,
    strings: AppStrings,
    onToggleLanguage: () -> Unit,
    onToggleSchedule: (DailyScheduleItem) -> Unit,
    onRescheduleMissed: (DailyScheduleItem) -> Unit,
    onSkipMissed: (DailyScheduleItem) -> Unit,
    onNavigate: (String) -> Unit
) {
    val lang = bundle.localState.language
    val isArabic = lang == AppLanguage.AR
    val cd = bundle.countdown
    val todayDay = cd.ramadanDay
    val todayItems = bundle.schedule.filter { it.ramadanDay.toInt() == todayDay }
    val completedCount = todayItems.count { it.status == ScheduleStatus.COMPLETED.raw }
    val totalCount = todayItems.size.coerceAtLeast(1)
    val completionPct = (completedCount * 100) / totalCount
    val remainingCount = (totalCount - completedCount).coerceAtLeast(0)

    val missedItem = todayItems.firstOrNull { item ->
        val status = ScheduleStatus.fromRaw(item.status)
        status == ScheduleStatus.MISSED || (status == ScheduleStatus.PENDING && item.endMinutes < cd.currentTimeMinutes - 15)
    }

    val quran = bundle.localState.quranProgress
    val targetTotalPages = (604 * quran.khatmaTarget.toInt()).coerceAtLeast(604)
    val khatmaPct = ((quran.totalPagesRead.toFloat() / targetTotalPages.toFloat()) * 100f).toInt().coerceIn(0, 100)
    val pagesRemaining = (targetTotalPages - quran.totalPagesRead.toInt()).coerceAtLeast(0)
    val dailyTarget = ceil(targetTotalPages / 30.0).toInt()

    val greeting = if (cd.currentTimeMinutes < 720) strings.greetingMorning else strings.greetingEvening
    val hijriFormatted = HijriCalendarService.formatHijriDate(cd.hijriDate, isArabic)
    val gregFormatted = if (isArabic) cd.gregorianDateAr else cd.gregorianDateEn

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Curved Official Emerald Header with 1-Tap Language Toggle & Date Bar
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(listOf(EmeraldDeep, EmeraldSecondary)),
                        RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp)
                    )
                    .statusBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 18.dp)
            ) {
                IslamicGeometricOverlay(modifier = Modifier.matchParentSize())
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(PremiumGold.copy(alpha = 0.25f))
                                    .clickable { onNavigate("profile") },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Person, contentDescription = strings.navProfile, tint = PremiumGold)
                            }
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "$greeting ${bundle.localState.profile.displayName}",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = PureWhite,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = if (isArabic) bundle.localState.profile.city else bundle.localState.prayerSettings.cityName,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = PremiumGoldLight,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Surface(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(50))
                                    .clickable(onClick = onToggleLanguage)
                                    .testTag("dash_language_toggle"),
                                shape = RoundedCornerShape(50),
                                color = EmeraldDeep.copy(alpha = 0.72f),
                                border = BorderStroke(1.dp, PremiumGold.copy(alpha = 0.75f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Language,
                                        contentDescription = strings.languageLabel,
                                        tint = PremiumGold,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = if (isArabic) "English" else "العربية",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = PureWhite,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }

                            IconButton(
                                onClick = { onNavigate("notifications") },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("dash_notif_button")
                            ) {
                                Icon(
                                    Icons.Default.Notifications,
                                    contentDescription = strings.notificationsTitle,
                                    tint = PureWhite
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(14.dp))

                    // Date Bar + Quick Hint
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { onNavigate("calendar") },
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.97f),
                        border = BorderStroke(1.dp, PremiumGold.copy(alpha = 0.45f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "$hijriFormatted  •  $gregFormatted",
                                style = MaterialTheme.typography.labelLarge,
                                color = EmeraldDeep,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(Modifier.width(8.dp))
                            Icon(
                                Icons.Default.CalendarMonth,
                                contentDescription = strings.monthlyCalendarTitle,
                                tint = PremiumGoldDark,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    if (!bundle.isOnline) {
                        Spacer(Modifier.height(8.dp))
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = EmeraldDeep.copy(alpha = 0.72f),
                            border = BorderStroke(1.dp, PremiumGold.copy(alpha = 0.55f))
                        ) {
                            Text(
                                text = if (isArabic) "وضع بدون نت • كل المزايا المحلية والمصحف تعمل بكفاءة"
                                else "Offline Ready • Schedule, Prayers & Mushaf active",
                                style = MaterialTheme.typography.labelSmall,
                                color = PremiumGoldLight,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }
        }

        // Last 10 Nights / Eid Seasonal Banner when active
        if (cd.hijriDate.isLastTenNights) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .minimumInteractiveComponentSize()
                        .clickable { onNavigate("last_ten_nights") },
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = EmeraldDeep),
                    border = BorderStroke(1.dp, PremiumGold)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Star, contentDescription = null, tint = PremiumGold)
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = strings.lastTenNightsTitle,
                                style = MaterialTheme.typography.titleMedium,
                                color = PureWhite,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (isArabic) "جدول خاص ومكثف لليالي الوتر وليلة القدر"
                                else "Special schedule for odd nights & Laylat al-Qadr",
                                style = MaterialTheme.typography.bodySmall,
                                color = PremiumGoldLight
                            )
                        }
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = PremiumGold)
                    }
                }
            }
        } else if (cd.hijriDate.isEidAlFitr) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .minimumInteractiveComponentSize()
                        .clickable { onNavigate("eid_mode") },
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = PremiumGold)
                ) {
                    Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = EmeraldDeep)
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = strings.eidModeTitle,
                            style = MaterialTheme.typography.titleMedium,
                            color = EmeraldDeep,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f)
                        )
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = EmeraldDeep)
                    }
                }
            }
        }

        // SECTION 1: Today's Key Times (Iftar Countdown + Next Prayer)
        item {
            OfficialSectionHeader(
                number = if (isArabic) "١" else "1",
                title = if (isArabic) "أوقات اليوم المهمة" else "Today's Key Times",
                subtitle = if (isArabic) "عدّاد الإفطار المباشر والصلاة القادمة حسب مدينتك"
                else "Live Iftar countdown and next prayer time for your city",
                actionLabel = strings.prayerTimesTitle,
                onAction = { onNavigate("prayer_times") }
            )
        }

        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .testTag("iftar_countdown_card"),
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.2.dp, PremiumGold.copy(alpha = 0.78f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 5.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Brush.horizontalGradient(listOf(EmeraldDeep, Color(0xFF0E3229), EmeraldSecondary)))
                ) {
                    IslamicGeometricOverlay(modifier = Modifier.matchParentSize())
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(width = 90.dp, height = 114.dp)
                                .clip(RoundedCornerShape(topStart = 45.dp, topEnd = 45.dp, bottomStart = 16.dp, bottomEnd = 16.dp))
                                .background(EmeraldDeep),
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                painter = painterResource(R.drawable.img_ramadan_lantern),
                                contentDescription = strings.timeUntilIftar,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        Spacer(Modifier.width(14.dp))
                        Column(
                            modifier = Modifier.weight(1f),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = strings.timeUntilIftar,
                                style = MaterialTheme.typography.titleMedium,
                                color = PremiumGoldLight,
                                fontWeight = FontWeight.SemiBold
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = "%02d:%02d:%02d".format(cd.iftarHours, cd.iftarMinutes, cd.iftarSeconds),
                                style = MaterialTheme.typography.displayLarge.copy(fontSize = 36.sp),
                                color = PureWhite,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(Modifier.height(4.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                                Text(strings.hours, style = MaterialTheme.typography.labelSmall, color = PremiumGold)
                                Text(strings.minutes, style = MaterialTheme.typography.labelSmall, color = PremiumGold)
                                Text(strings.seconds, style = MaterialTheme.typography.labelSmall, color = PremiumGold)
                            }
                        }
                    }
                }
            }
        }

        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .minimumInteractiveComponentSize()
                    .clickable { onNavigate("prayer_times") }
                    .testTag("next_prayer_card"),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1.1f)
                            .padding(horizontal = 16.dp, vertical = 14.dp)
                    ) {
                        Text(
                            text = "${strings.nextPrayer}: ${if (isArabic) cd.nextPrayerNameAr else cd.nextPrayerNameEn}",
                            style = MaterialTheme.typography.titleMedium,
                            color = EmeraldDeep,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(4.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = if (isArabic) cd.nextPrayerTimeAr else cd.nextPrayerTimeEn,
                                style = MaterialTheme.typography.titleLarge,
                                color = EmeraldSecondary,
                                fontWeight = FontWeight.Bold
                            )
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = EmeraldDeep
                            ) {
                                Text(
                                    text = cd.nextPrayerCountdown,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = PremiumGold,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = if (isArabic) "اضغط لعرض جميع مواقيت الصلاة أو تغيير المدينة"
                            else "Tap to view all 5 prayers or change city",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Image(
                        painter = painterResource(R.drawable.img_mosque_banner),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .width(120.dp)
                            .height(92.dp)
                            .clip(RoundedCornerShape(topEnd = 22.dp, bottomEnd = 22.dp))
                    )
                }
            }
        }

        // SECTION 2: Today's Schedule & Progress
        item {
            OfficialSectionHeader(
                number = if (isArabic) "٢" else "2",
                title = if (isArabic) "جدولك وإنجازك اليوم" else "Today's Schedule & Progress",
                subtitle = if (isArabic) "اضغط على الدائرة بجانب أي نشاط لتحديده كمكتمل فوراً"
                else "Tap the circle beside any activity to mark it completed",
                actionLabel = strings.viewAll,
                onAction = { onNavigate("plan") }
            )
        }

        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .testTag("daily_progress_card"),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CircularProgressRing(
                        progress = completionPct / 100f,
                        centerText = "$completionPct%",
                        size = 76.dp,
                        strokeWidth = 8.dp
                    )
                    Spacer(Modifier.width(16.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = strings.dailyProgressTitle,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(6.dp))
                        LinearProgressIndicator(
                            progress = { completionPct / 100f },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp)),
                            color = SuccessGreen,
                            trackColor = EmeraldLightTint
                        )
                        Spacer(Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("${strings.completedLabel}: $completedCount", style = MaterialTheme.typography.bodyMedium, color = SuccessGreen)
                            Text("${strings.remainingLabel}: $remainingCount", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }

        if (missedItem != null) {
            item {
                Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                    MissedActivityBanner(
                        item = missedItem,
                        language = lang,
                        strings = strings,
                        onReschedule = { onRescheduleMissed(missedItem) },
                        onSkip = { onSkipMissed(missedItem) },
                        onComplete = { onToggleSchedule(missedItem) }
                    )
                }
            }
        }

        items(todayItems.take(4).size) { idx ->
            val item = todayItems[idx]
            Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                ScheduleTimelineCard(
                    item = item,
                    language = lang,
                    onToggleComplete = { onToggleSchedule(item) },
                    onClick = { onNavigate("plan") }
                )
            }
        }

        item {
            OutlinedButton(
                onClick = { onNavigate("plan") },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .height(48.dp)
                    .testTag("view_all_plan_button"),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, EmeraldSecondary.copy(alpha = 0.5f))
            ) {
                Text(
                    text = if (isArabic) "عرض وتعديل جدول اليوم والـ 30 يوماً بالكامل"
                    else "Open & Edit Full 30-Day Schedule",
                    color = EmeraldDeep,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // SECTION 3: Daily Quran Reading & Khatma
        item {
            OfficialSectionHeader(
                number = if (isArabic) "٣" else "3",
                title = if (isArabic) "وردك اليومي من القرآن الكريم" else "Daily Quran & Khatma",
                subtitle = if (isArabic) "المصحف الشريف الكامل (604 صفحة) بالرسم العثماني مع تتبع الختمة"
                else "Full 604-page Mushaf offline with automatic Khatma progress",
                actionLabel = strings.continueReading,
                onAction = { onNavigate("quran") }
            )
        }

        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .testTag("dashboard_quran_card"),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceAround
                    ) {
                        CircularProgressRing(
                            progress = khatmaPct / 100f,
                            centerText = "$khatmaPct%",
                            subLabel = strings.khatmaProgressLabel,
                            size = 100.dp,
                            strokeWidth = 10.dp
                        )
                        Image(
                            painter = painterResource(R.drawable.img_quran_rehal),
                            contentDescription = strings.quranCardTitle,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(116.dp)
                                .clip(RoundedCornerShape(22.dp))
                        )
                    }
                    Spacer(Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.background,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                        ) {
                            Column(modifier = Modifier.padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(strings.pagesReadLabel, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text("${quran.totalPagesRead}", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                            }
                        }
                        Surface(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.background,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                        ) {
                            Column(modifier = Modifier.padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(strings.pagesRemainingLabel, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text("$pagesRemaining", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    GoldPrimaryButton(
                        text = if (isArabic) "افتح المصحف الشريف (604 صفحة)" else "Open Holy Quran (604 Pages)",
                        onClick = { onNavigate("quran") },
                        icon = Icons.Default.MenuBook,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("continue_quran_button")
                    )
                    Spacer(Modifier.height(10.dp))
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.background,
                        border = BorderStroke(1.dp, PremiumGold.copy(alpha = 0.5f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = PremiumGoldDark, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = if (isArabic) "هدفك لهذا الشهر: ${quran.khatmaTarget} ختمة (${bundle.localState.profile.ramadanDaysCount} يوم) • الورد اليومي $dailyTarget صفحة"
                                else "Monthly Goal: ${quran.khatmaTarget} Khatma (${bundle.localState.profile.ramadanDaysCount} Days) • $dailyTarget pages/day",
                                style = MaterialTheme.typography.bodyMedium,
                                color = EmeraldDeep,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }

        // SECTION 4: Organized, Self-Explanatory App Sections
        item {
            OfficialSectionHeader(
                number = if (isArabic) "٤" else "4",
                title = if (isArabic) "أقسام التطبيق — مرتبة وموضحة" else "Organized App Sections",
                subtitle = if (isArabic) "كل قسم موضح بوظيفته لتصل لما تريد فوراً وبسهولة"
                else "Every section clearly explained so you reach what you need fast"
            )
        }

        val orderedTools = listOf(
            OfficialToolEntry(
                number = if (isArabic) "١" else "1",
                title = if (isArabic) "مواقيت الصلاة والأذان" else "Prayer Times & City",
                description = if (isArabic) "عرض الصلوات الخمس بدقة واختيار مدينتك يدوياً أو عبر GPS"
                else "View accurate 5 daily prayers and set your city manually or via GPS",
                icon = Icons.Default.Mosque,
                route = "prayer_times"
            ),
            OfficialToolEntry(
                number = if (isArabic) "٢" else "2",
                title = if (isArabic) "الأذكار والمسبحة الرقمية" else "Adhkar & Digital Tasbeeh",
                description = if (isArabic) "أذكار الصباح والمساء وبعد الصلاة مع مسبحة سهلة للتسبيح"
                else "Morning, evening & after-prayer adhkar with an easy Tasbeeh counter",
                icon = Icons.Default.Spa,
                route = "adhkar"
            ),
            OfficialToolEntry(
                number = if (isArabic) "٣" else "3",
                title = if (isArabic) "المساعد الرمضاني الذكي" else "Smart Ramadan Assistant",
                description = if (isArabic) "يرتب يومك ويقترح جداول العبادات ويعمل بالإنترنت وبدونه"
                else "Organizes your day and ibadah plans both online and offline",
                icon = Icons.Default.AutoAwesome,
                route = "ai_assistant"
            ),
            OfficialToolEntry(
                number = if (isArabic) "٤" else "4",
                title = if (isArabic) "المهام والتحديات اليومية" else "Tasks & Daily Challenges",
                description = if (isArabic) "سجّل مهامك اليومية وتابع إنجازاتك وتحدي شهر رمضان"
                else "Manage personal tasks and complete daily Ramadan challenges",
                icon = Icons.Default.Checklist,
                route = "tasks"
            ),
            OfficialToolEntry(
                number = if (isArabic) "٥" else "5",
                title = if (isArabic) "تخصيص خطتك بسهولة" else "Customize Your Plan",
                description = if (isArabic) "عدّل اسمك ومدينتك وساعات النوم والعمل وهدف الختمة في خطوات واضحة"
                else "Adjust your name, city, sleep/work hours & Khatma goal anytime",
                icon = Icons.Default.Tune,
                route = "onboarding"
            ),
            OfficialToolEntry(
                number = if (isArabic) "٦" else "6",
                title = if (isArabic) "جميع الأقسام والأدوات" else "All Sections & Tools",
                description = if (isArabic) "التقويم، الوجبات، النوم، حاسبة الزكاة، الإحصائيات والإعدادات"
                else "Ramadan calendar, meals, sleep, zakat calculator, stats & settings",
                icon = Icons.Default.GridView,
                route = "more"
            )
        )

        items(orderedTools.size) { index ->
            val tool = orderedTools[index]
            OfficialDashboardToolCard(
                tool = tool,
                onClick = { onNavigate(tool.route) },
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }

        // Sponsored Ad Slot (30% balanced rate, online only)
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

@Composable
private fun OfficialSectionHeader(
    number: String,
    title: String,
    subtitle: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 2.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Surface(
                    shape = CircleShape,
                    color = EmeraldDeep,
                    border = BorderStroke(1.2.dp, PremiumGold),
                    modifier = Modifier.size(30.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = number,
                            style = MaterialTheme.typography.labelLarge,
                            color = PremiumGoldLight,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Spacer(Modifier.width(10.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (actionLabel != null && onAction != null) {
                TextButton(
                    onClick = onAction,
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Text(
                        text = actionLabel,
                        color = EmeraldSecondary,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
        Spacer(Modifier.height(2.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(start = 40.dp)
        )
        Spacer(Modifier.height(6.dp))
        HorizontalDivider(color = PremiumGold.copy(alpha = 0.28f), thickness = 1.dp)
    }
}

@Composable
private fun OfficialDashboardToolCard(
    tool: OfficialToolEntry,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .clickable(onClick = onClick)
            .testTag("dash_tool_${tool.route}"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(EmeraldDeep),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = tool.icon,
                    contentDescription = tool.title,
                    tint = PremiumGold,
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = PremiumGoldLight.copy(alpha = 0.55f)
                    ) {
                        Text(
                            text = tool.number,
                            style = MaterialTheme.typography.labelSmall,
                            color = EmeraldDeep,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                    Text(
                        text = tool.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(Modifier.height(3.dp))
                Text(
                    text = tool.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(Modifier.width(8.dp))
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = EmeraldSecondary
            )
        }
    }
}
