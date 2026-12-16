package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.VolunteerActivism
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DashboardScreen(
    bundle: DashboardUiBundle,
    strings: AppStrings,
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
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Curved Deep Emerald Header + Date Pill
        item {
            Box(modifier = Modifier.fillMaxWidth()) {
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
                                        .size(46.dp)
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
                                        color = PremiumGoldLight
                                    )
                                }
                            }
                            Row {
                                IconButton(
                                    onClick = { onNavigate("ai_assistant") },
                                    modifier = Modifier.testTag("dash_ai_button")
                                ) {
                                    Icon(Icons.Default.AutoAwesome, contentDescription = strings.aiAssistantTitle, tint = PremiumGold)
                                }
                                IconButton(
                                    onClick = { onNavigate("notifications") },
                                    modifier = Modifier.testTag("dash_notif_button")
                                ) {
                                    Icon(Icons.Default.Notifications, contentDescription = strings.notificationsTitle, tint = PureWhite)
                                }
                            }
                        }

                        Spacer(Modifier.height(14.dp))
                        // Date Pill matching Mockup 2
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onNavigate("calendar") },
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "$hijriFormatted  |  $gregFormatted",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = EmeraldDeep,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Icon(Icons.Default.CalendarMonth, contentDescription = strings.monthlyCalendarTitle, tint = PremiumGoldDark, modifier = Modifier.size(20.dp))
                            }
                        }

                        if (!bundle.isOnline) {
                            Spacer(Modifier.height(8.dp))
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = EmeraldDeep.copy(alpha = 0.65f),
                                border = BorderStroke(1.dp, PremiumGold.copy(alpha = 0.55f))
                            ) {
                                Text(
                                    text = if (isArabic) "وضع بدون نت • كافة المزايا المحلية تعمل بكفاءة"
                                    else "Offline Mode • All local features active",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = PremiumGoldLight,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Last 10 Nights / Eid Mode Quick Banner
        if (cd.hijriDate.isLastTenNights) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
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
                        Text(
                            text = strings.lastTenNightsTitle,
                            style = MaterialTheme.typography.titleMedium,
                            color = PureWhite,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        } else if (cd.hijriDate.isEidAlFitr) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .clickable { onNavigate("eid_mode") },
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = PremiumGold)
                ) {
                    Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = EmeraldDeep)
                        Spacer(Modifier.width(10.dp))
                        Text(strings.eidModeTitle, style = MaterialTheme.typography.titleMedium, color = EmeraldDeep, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // 2. Hero Iftar Countdown Card (Matches Mockups 1 & 2!)
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .testTag("iftar_countdown_card"),
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.2.dp, PremiumGold.copy(alpha = 0.75f)),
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
                                .size(width = 92.dp, height = 118.dp)
                                .clip(RoundedCornerShape(topStart = 46.dp, topEnd = 46.dp, bottomStart = 16.dp, bottomEnd = 16.dp))
                                .background(EmeraldDeep),
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                painter = painterResource(R.drawable.img_ramadan_lantern),
                                contentDescription = "Ramadan Lantern",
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

        // 3. Next Prayer Card (Matches Mockup 1 Center Phone with Split Mosque Skyline!)
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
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
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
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
                    }
                    Image(
                        painter = painterResource(R.drawable.img_mosque_banner),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .width(126.dp)
                            .height(84.dp)
                            .clip(RoundedCornerShape(topEnd = 22.dp, bottomEnd = 22.dp))
                    )
                }
            }
        }

        // 4. Daily Progress Card (Matches Mockups 1 & 2!)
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
                        size = 78.dp,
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

        // Missed Activity Banner (if applicable)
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

        // 5. Today's Plan Timeline
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = strings.todaysPlanTitle,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                TextButton(
                    onClick = { onNavigate("plan") },
                    modifier = Modifier.testTag("view_all_plan_button")
                ) {
                    Text(strings.viewAll, color = EmeraldSecondary, fontWeight = FontWeight.SemiBold)
                }
            }
        }

        items(todayItems.take(5).size) { idx ->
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

        // 6. Quran Khatma Card (Matches Mockups 1 & 2 Right Phone with Rehal + Gold Button + Monthly Goal!)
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
                            size = 104.dp,
                            strokeWidth = 10.dp
                        )
                        Image(
                            painter = painterResource(R.drawable.img_quran_rehal),
                            contentDescription = strings.quranCardTitle,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(122.dp)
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
                        text = strings.continueReading,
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
                                text = if (isArabic) "هدفك لهذا الشهر: ${quran.khatmaTarget} ختمة (${bundle.localState.profile.ramadanDaysCount} يوم) • اليوم $dailyTarget صفحة"
                                else "Monthly Goal: ${quran.khatmaTarget} Khatma (${bundle.localState.profile.ramadanDaysCount} Days) • $dailyTarget p/day",
                                style = MaterialTheme.typography.bodyMedium,
                                color = EmeraldDeep,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }

        // 7. Quick Actions Grid
        item {
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                Text(
                    text = strings.quickActionsTitle,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(10.dp))
                val actions = listOf(
                    Triple(strings.navPlan, Icons.Default.Schedule, "plan"),
                    Triple(strings.prayerTimesTitle, Icons.Default.Mosque, "prayer_times"),
                    Triple(strings.adhkarTitle, Icons.Default.Spa, "adhkar"),
                    Triple(strings.taskManagerTitle, Icons.Default.Checklist, "tasks"),
                    Triple(strings.challengesTitle, Icons.Default.EmojiEvents, "challenges"),
                    Triple(strings.aiAssistantTitle, Icons.Default.AutoAwesome, "ai_assistant"),
                    Triple(strings.monthlyCalendarTitle, Icons.Default.CalendarMonth, "calendar"),
                    Triple(strings.mealPlannerTitle, Icons.Default.Restaurant, "meals"),
                    Triple(strings.sleepManagerTitle, Icons.Default.Bedtime, "sleep"),
                    Triple(strings.zakatCalculatorTitle, Icons.Default.VolunteerActivism, "zakat"),
                    Triple(strings.statisticsTitle, Icons.Default.BarChart, "progress"),
                    Triple(strings.lastTenNightsTitle, Icons.Default.CheckCircle, "last_ten_nights")
                )
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    maxItemsInEachRow = 3
                ) {
                    actions.forEach { (label, icon, route) ->
                        QuickActionTile(
                            label = label,
                            icon = icon,
                            onClick = { onNavigate(route) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // 8. Sponsored Ad Slot (30% balanced rate, online only)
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
private fun QuickActionTile(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .height(86.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(icon, contentDescription = label, tint = EmeraldDeep, modifier = Modifier.size(24.dp))
            Spacer(Modifier.height(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
