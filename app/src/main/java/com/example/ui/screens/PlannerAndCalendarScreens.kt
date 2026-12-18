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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.model.AppLanguage
import com.example.domain.model.DailyScheduleItem
import com.example.domain.model.DailyTask
import com.example.domain.model.ScheduleStatus
import com.example.domain.services.HijriCalendarService
import com.example.domain.services.PrayerTimeCalculator
import com.example.localization.AppStrings
import com.example.ui.DashboardUiBundle
import com.example.ui.components.KhutwatiHeader
import com.example.ui.components.QuickStatusChip
import com.example.ui.components.ScheduleTimelineCard
import com.example.ui.components.SponsoredAdCard
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldSecondary
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.PremiumGold
import com.example.ui.theme.PremiumGoldLight
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SuccessGreen
import java.util.Calendar

import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.filled.WbTwilight
import androidx.compose.material3.minimumInteractiveComponentSize
import com.example.domain.model.CityPreset
import com.example.domain.services.RamadanSchedulingEngine
import com.example.domain.services.ReadyPlanPreset
import com.example.domain.services.TactileFeedback
import com.example.ui.components.EmeraldLuxuryBackdrop
import com.example.ui.components.LuxuryTopHeader
import com.example.ui.components.ThreeDEmeraldCard
import com.example.ui.components.ThreeDGoldPillButton
import com.example.ui.components.ThreeDParchmentCard
import com.example.ui.components.khutwatiChipColors
import com.example.ui.components.khutwatiTextFieldColors
import com.example.ui.theme.DarkText
import com.example.ui.theme.EmeraldMidnight
import com.example.ui.theme.GoldParchmentTop
import com.example.ui.theme.GoldSpecular
import com.example.ui.theme.PremiumGoldDark

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DailyPlanScreen(
    bundle: DashboardUiBundle,
    strings: AppStrings,
    onSelectDay: (Int) -> Unit,
    onToggleSchedule: (DailyScheduleItem) -> Unit,
    onEditScheduleItem: (DailyScheduleItem, String, String, Int, Int) -> Unit,
    onApplyReadyPlan: (ReadyPlanPreset) -> Unit = {},
    onSelectCity: (CityPreset) -> Unit = {},
    onOpenPrayerTimes: () -> Unit = {},
    onRegeneratePlan: () -> Unit,
    onResetPlan: () -> Unit,
    onOpenCalendar: () -> Unit,
    onOpenAi: () -> Unit
) {
    val lang = bundle.localState.language
    val isArabic = lang == AppLanguage.AR
    val totalDays = bundle.localState.profile.ramadanDaysCount.toInt().coerceIn(29, 30)
    val day = bundle.selectedDay.coerceIn(1, totalDays)
    val items = bundle.schedule.filter { it.ramadanDay.toInt() == day }

    var editingItem by remember { mutableStateOf<DailyScheduleItem?>(null) }
    var showResetDialog by remember { mutableStateOf(false) }
    var showCityDialog by remember { mutableStateOf(false) }
    var appliedPresetId by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        KhutwatiHeader(
            title = strings.navPlan,
            subtitle = if (isArabic) "اليوم $day من رمضان" else "Ramadan Day $day",
            trailingAction = {
                Row {
                    IconButton(onClick = onOpenCalendar) {
                        Icon(Icons.Default.CalendarMonth, contentDescription = strings.monthlyCalendarTitle, tint = PureWhite)
                    }
                    IconButton(onClick = onOpenAi) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = strings.aiAssistantTitle, tint = PremiumGold)
                    }
                }
            }
        )

        // Location Bar (Plan tailored to city/GPS prayer times)
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .minimumInteractiveComponentSize()
                .clickable { showCityDialog = true },
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = EmeraldDeep),
            border = BorderStroke(1.2.dp, PremiumGold)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Default.LocationOn, contentDescription = null, tint = PremiumGold, modifier = Modifier.size(26.dp))
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(
                            text = if (isArabic) "خطتك مضبوطة لموقع: ${bundle.localState.profile.city}" else "Location Plan: ${bundle.localState.prayerSettings.cityName}",
                            style = MaterialTheme.typography.titleMedium,
                            color = PureWhite,
                            fontWeight = FontWeight.Bold
                        )
                        val fajrStr = PrayerTimeCalculator.formatMinutes(bundle.prayerTimes.fajrMinutes, isArabic)
                        val maghribStr = PrayerTimeCalculator.formatMinutes(bundle.prayerTimes.maghribMinutes, isArabic)
                        Text(
                            text = if (isArabic) "الفجر $fajrStr • المغرب $maghribStr" else "Fajr $fajrStr • Iftar $maghribStr",
                            style = MaterialTheme.typography.bodySmall,
                            color = PremiumGoldLight
                        )
                    }
                }
                Surface(shape = RoundedCornerShape(12.dp), color = PremiumGold) {
                    Text(
                        text = if (isArabic) "تغيير" else "City",
                        style = MaterialTheme.typography.labelLarge,
                        color = EmeraldDeep,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }
        }

        // Day Selector Strip (1..30)
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items((1..totalDays).toList()) { d ->
                val active = d == day
                val isLastTen = d >= 21
                Surface(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .clickable { onSelectDay(d) }
                        .testTag("plan_day_$d"),
                    color = when {
                        active -> PremiumGold
                        isLastTen -> GoldParchmentTop
                        else -> MaterialTheme.colorScheme.surface
                    },
                    border = BorderStroke(1.2.dp, if (active) GoldSpecular else MaterialTheme.colorScheme.outline)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = "$d",
                            style = MaterialTheme.typography.titleMedium,
                            color = if (active || isLastTen) EmeraldMidnight else PureWhite,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // Actions Row: Regenerate & Reset
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                onClick = onRegeneratePlan,
                border = BorderStroke(1.2.dp, PremiumGold),
                modifier = Modifier.weight(1f).height(48.dp).testTag("regenerate_plan_button"),
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(Icons.Default.Refresh, contentDescription = null, tint = GoldSpecular, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(6.dp))
                Text(strings.regeneratePlan, color = PureWhite, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
            }
            OutlinedButton(
                onClick = { showResetDialog = true },
                border = BorderStroke(1.2.dp, PremiumGold),
                modifier = Modifier.weight(1f).height(48.dp).testTag("reset_plan_button"),
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(Icons.Default.RestartAlt, contentDescription = null, tint = GoldSpecular, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(6.dp))
                Text(strings.resetPlan, color = PureWhite, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Ready-Made Plans Carousel
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = if (isArabic) "خطط جاهزة حسب موقعك (اختر بضغطة):" else "Ready-Made Plans for Your Location:",
                        style = MaterialTheme.typography.titleMedium,
                        color = GoldSpecular,
                        fontWeight = FontWeight.Bold
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(RamadanSchedulingEngine.readyPlans, key = { it.id }) { preset ->
                            val isApplied = appliedPresetId == preset.id
                            Card(
                                modifier = Modifier
                                    .width(248.dp)
                                    .minimumInteractiveComponentSize()
                                    .clickable {
                                        onApplyReadyPlan(preset)
                                        appliedPresetId = preset.id
                                    },
                                shape = RoundedCornerShape(20.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isApplied) EmeraldMidnight else MaterialTheme.colorScheme.surface
                                ),
                                border = BorderStroke(1.5.dp, if (isApplied) GoldSpecular else MaterialTheme.colorScheme.outline),
                                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            Icons.Default.Star,
                                            contentDescription = null,
                                            tint = PremiumGold,
                                            modifier = Modifier.size(24.dp)
                                        )
                                        Spacer(Modifier.width(8.dp))
                                        Text(
                                            text = if (isArabic) preset.titleAr else preset.titleEn,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isApplied) GoldSpecular else PureWhite,
                                            maxLines = 1
                                        )
                                    }
                                    Text(
                                        text = if (isArabic) preset.subtitleAr else preset.subtitleEn,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = if (isApplied) PremiumGoldLight else MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 2
                                    )
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = if (isApplied) PremiumGold else EmeraldMidnight
                                    ) {
                                        Text(
                                            text = if (isApplied) {
                                                if (isArabic) "تم تفعيل الخطة ✓" else "Plan Active ✓"
                                            } else {
                                                if (isArabic) "تفعيل هذه الخطة" else "Apply Plan"
                                            },
                                            style = MaterialTheme.typography.labelLarge,
                                            color = if (isApplied) EmeraldMidnight else GoldSpecular,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            items(items, key = { it.id }) { item ->
                ScheduleTimelineCard(
                    item = item,
                    language = lang,
                    onToggleComplete = { onToggleSchedule(item) },
                    onClick = { editingItem = item }
                )
            }
            item {
                SponsoredAdCard(
                    placementKey = "plan_footer_day_$day",
                    isOnline = bundle.isOnline,
                    isArabic = isArabic
                )
            }
        }
    }

    if (showCityDialog) {
        AlertDialog(
            onDismissRequest = { showCityDialog = false },
            title = { Text(if (isArabic) "اختر مدينتك لتحديث أوقات الخطة" else "Select Your City for Plan Times") },
            text = {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PrayerTimeCalculator.cityPresets.take(14).forEach { preset ->
                        FilterChip(
                            selected = bundle.localState.prayerSettings.cityName.equals(preset.nameEn, ignoreCase = true),
                            onClick = {
                                onSelectCity(preset)
                                showCityDialog = false
                            },
                            modifier = Modifier.height(48.dp),
                            label = { Text(if (isArabic) preset.nameAr else preset.nameEn, style = MaterialTheme.typography.labelLarge) }
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    showCityDialog = false
                    onOpenPrayerTimes()
                }) {
                    Text(if (isArabic) "GPS والمؤذن" else "GPS & Muezzin")
                }
            },
            dismissButton = {
                TextButton(onClick = { showCityDialog = false }) { Text(strings.cancel) }
            }
        )
    }

    if (editingItem != null) {
        val target = editingItem!!
        var titleEn by remember(target.id) { mutableStateOf(target.titleEn) }
        var titleAr by remember(target.id) { mutableStateOf(target.titleAr) }
        var startHour by remember(target.id) { mutableIntStateOf((target.startMinutes / 60).toInt()) }
        var startMin by remember(target.id) { mutableIntStateOf((target.startMinutes % 60).toInt()) }

        AlertDialog(
            onDismissRequest = { editingItem = null },
            title = { Text(strings.edit) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = if (isArabic) titleAr else titleEn,
                        onValueChange = { if (isArabic) titleAr = it else titleEn = it },
                        label = { Text(strings.navPlan) },
                        singleLine = true
                    )
                    Text("${strings.edit}: %02d:%02d".format(startHour, startMin))
                    Slider(
                        value = (startHour * 60 + startMin).toFloat(),
                        onValueChange = {
                            val total = it.toInt()
                            startHour = total / 60
                            startMin = (total % 60 / 5) * 5
                        },
                        valueRange = 0f..1410f
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    val newStart = startHour * 60 + startMin
                    val dur = (target.endMinutes - target.startMinutes).toInt().coerceAtLeast(15)
                    onEditScheduleItem(target, titleEn, titleAr, newStart, newStart + dur)
                    editingItem = null
                }) { Text(strings.save) }
            },
            dismissButton = {
                TextButton(onClick = { editingItem = null }) { Text(strings.cancel) }
            }
        )
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            title = { Text(strings.confirmResetTitle) },
            text = { Text(strings.confirmResetBody) },
            confirmButton = {
                Button(
                    onClick = {
                        showResetDialog = false
                        onResetPlan()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ErrorRed)
                ) { Text(strings.confirm) }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) { Text(strings.cancel) }
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MonthlyCalendarScreen(
    bundle: DashboardUiBundle,
    strings: AppStrings,
    onSelectDayAndOpenPlan: (Int) -> Unit,
    onUpdateOffsetAndLength: (Int, Int) -> Unit,
    onBack: () -> Unit
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val isArabic = bundle.localState.language == AppLanguage.AR
    val soundOn = bundle.localState.notificationSettings.adhanSoundEnabled
    val totalDays = bundle.localState.profile.ramadanDaysCount.toInt().coerceIn(29, 30)
    val offset = bundle.localState.profile.ramadanStartOffset.toInt()
    val hijriYear = bundle.countdown.hijriDate.year
    var inspectedDay by remember(bundle.countdown.ramadanDay) {
        mutableIntStateOf(bundle.countdown.ramadanDay.coerceIn(1, totalDays))
    }

    val startCal = remember(offset) {
        HijriCalendarService.findNextRamadanStart(Calendar.getInstance(), offset)
    }
    val inspectedCal = remember(startCal, inspectedDay) {
        HijriCalendarService.ramadanDayGregorianDate(startCal, inspectedDay)
    }
    val dayPrayers = remember(bundle.localState.prayerSettings, inspectedCal) {
        PrayerTimeCalculator.calculate(bundle.localState.prayerSettings, inspectedCal)
    }
    val suhoorStr = PrayerTimeCalculator.formatMinutes((dayPrayers.fajrMinutes - 10).coerceAtLeast(10), isArabic)
    val iftarStr = PrayerTimeCalculator.formatMinutes(dayPrayers.maghribMinutes, isArabic)

    val weekHeaders = if (isArabic) {
        listOf("السبت", "الأحد", "الإثنين", "الثلاثاء", "الأربعاء", "الخميس", "الجمعة")
    } else {
        listOf("Sat", "Sun", "Mon", "Tue", "Wed", "Thu", "Fri")
    }

    var showGridView by remember { mutableStateOf(false) }

    EmeraldLuxuryBackdrop {
        Column(modifier = Modifier.fillMaxSize()) {
            LuxuryTopHeader(
                title = if (isArabic) "إمساكية رمضان" else "Ramadan Imsakiya",
                subtitle = if (isArabic) "$totalDays يوماً • ${bundle.localState.profile.city}" else "$totalDays Days • ${bundle.localState.prayerSettings.cityName}",
                onBack = onBack
            )

            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Mosque Hero + Gold Month Header Plaque matching Screenshot 06
                item {
                    ThreeDEmeraldCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 24.dp) {
                        Box(modifier = Modifier.fillMaxWidth().height(124.dp)) {
                            Image(
                                painter = painterResource(R.drawable.img_mosque_banner),
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize(),
                                alpha = 0.55f
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.verticalGradient(
                                            listOf(EmeraldMidnight.copy(alpha = 0.25f), EmeraldMidnight.copy(alpha = 0.72f))
                                        )
                                    )
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                IconButton(
                                    onClick = {
                                        TactileFeedback.playTap(context, soundOn)
                                        onUpdateOffsetAndLength((offset - 1).coerceIn(-2, 2), totalDays)
                                    },
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) {
                                    Text("‹", style = MaterialTheme.typography.headlineLarge, color = GoldSpecular, fontWeight = FontWeight.ExtraBold)
                                }
                                Surface(
                                    shape = RoundedCornerShape(18.dp),
                                    color = Color.Transparent,
                                    border = BorderStroke(1.5.dp, GoldSpecular),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(18.dp))
                                        .background(Brush.verticalGradient(listOf(GoldSpecular, PremiumGold)))
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp)
                                    ) {
                                        Text(
                                            text = if (isArabic) "رمضان $hijriYear هـ" else "Ramadan $hijriYear AH",
                                            style = MaterialTheme.typography.titleLarge,
                                            color = EmeraldMidnight,
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            listOf(29, 30).forEach { len ->
                                                Surface(
                                                    onClick = {
                                                        TactileFeedback.playTap(context, soundOn)
                                                        onUpdateOffsetAndLength(offset, len)
                                                    },
                                                    shape = RoundedCornerShape(50),
                                                    color = if (totalDays == len) EmeraldMidnight else PureWhite.copy(alpha = 0.55f),
                                                    modifier = Modifier.minimumInteractiveComponentSize()
                                                ) {
                                                    Text(
                                                        text = "$len ${if (isArabic) "يوم" else "d"}",
                                                        style = MaterialTheme.typography.labelMedium,
                                                        color = if (totalDays == len) GoldSpecular else DarkText,
                                                        fontWeight = FontWeight.Bold,
                                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                                IconButton(
                                    onClick = {
                                        TactileFeedback.playTap(context, soundOn)
                                        onUpdateOffsetAndLength((offset + 1).coerceIn(-2, 2), totalDays)
                                    },
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) {
                                    Text("›", style = MaterialTheme.typography.headlineLarge, color = GoldSpecular, fontWeight = FontWeight.ExtraBold)
                                }
                            }
                        }
                    }
                }

                // Imsakiya Timetable Table matching Screenshot 06 OR 30-Day Grid
                if (!showGridView) {
                    item {
                        ThreeDParchmentCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 22.dp) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                // Table Header
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(EmeraldDeep)
                                        .padding(horizontal = 12.dp, vertical = 12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = if (isArabic) "اليوم" else "Day",
                                        color = GoldSpecular,
                                        fontWeight = FontWeight.ExtraBold,
                                        style = MaterialTheme.typography.titleSmall,
                                        modifier = Modifier.weight(1f),
                                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                    )
                                    Text(
                                        text = if (isArabic) "التاريخ" else "Date",
                                        color = GoldSpecular,
                                        fontWeight = FontWeight.ExtraBold,
                                        style = MaterialTheme.typography.titleSmall,
                                        modifier = Modifier.weight(1.1f),
                                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                    )
                                    Text(
                                        text = if (isArabic) "السحور" else "Suhoor",
                                        color = GoldSpecular,
                                        fontWeight = FontWeight.ExtraBold,
                                        style = MaterialTheme.typography.titleSmall,
                                        modifier = Modifier.weight(1f),
                                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                    )
                                    Text(
                                        text = if (isArabic) "الإفطار" else "Iftar",
                                        color = GoldSpecular,
                                        fontWeight = FontWeight.ExtraBold,
                                        style = MaterialTheme.typography.titleSmall,
                                        modifier = Modifier.weight(1f),
                                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                    )
                                }

                                (1..totalDays).forEach { d ->
                                    val rowCal = remember(startCal, d) {
                                        HijriCalendarService.ramadanDayGregorianDate(startCal, d)
                                    }
                                    val rowPrayers = remember(bundle.localState.prayerSettings, rowCal) {
                                        PrayerTimeCalculator.calculate(bundle.localState.prayerSettings, rowCal)
                                    }
                                    val dowIdx = (rowCal.get(Calendar.DAY_OF_WEEK) % 7)
                                    val dowName = weekHeaders[dowIdx]
                                    val rowSuhoor = PrayerTimeCalculator.formatMinutes((rowPrayers.fajrMinutes - 10).coerceAtLeast(10), isArabic)
                                    val rowIftar = PrayerTimeCalculator.formatMinutes(rowPrayers.maghribMinutes, isArabic)
                                    val isSelected = d == inspectedDay

                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .background(if (isSelected) PremiumGold.copy(alpha = 0.55f) else Color.Transparent)
                                            .clickable {
                                                TactileFeedback.playTap(context, soundOn)
                                                inspectedDay = d
                                            }
                                            .padding(horizontal = 10.dp, vertical = 10.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = dowName,
                                            color = DarkText,
                                            fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.SemiBold,
                                            style = MaterialTheme.typography.bodyMedium,
                                            modifier = Modifier.weight(1f),
                                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                        )
                                        Text(
                                            text = if (isArabic) "$d رمضان" else "Ram $d",
                                            color = DarkText,
                                            fontWeight = FontWeight.Bold,
                                            style = MaterialTheme.typography.bodyMedium,
                                            modifier = Modifier.weight(1.1f),
                                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                        )
                                        Text(
                                            text = rowSuhoor,
                                            color = EmeraldDeep,
                                            fontWeight = FontWeight.Bold,
                                            style = MaterialTheme.typography.bodyMedium,
                                            modifier = Modifier.weight(1f),
                                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                        )
                                        Text(
                                            text = rowIftar,
                                            color = EmeraldDeep,
                                            fontWeight = FontWeight.ExtraBold,
                                            style = MaterialTheme.typography.bodyMedium,
                                            modifier = Modifier.weight(1f),
                                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                        )
                                    }
                                }
                            }
                        }
                    }
                } else {
                    item {
                        ThreeDEmeraldCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 22.dp) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    weekHeaders.forEach { hdr ->
                                        Text(
                                            text = hdr,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = GoldSpecular,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.weight(1f),
                                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                        )
                                    }
                                }

                                val rows = (1..totalDays).chunked(7)
                                rows.forEach { week ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        for (idx in 0 until 7) {
                                            val d = week.getOrNull(idx)
                                            if (d == null) {
                                                Spacer(Modifier.weight(1f))
                                            } else {
                                                val isSelected = d == inspectedDay
                                                val isToday = d == bundle.countdown.ramadanDay
                                                Box(
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .minimumInteractiveComponentSize()
                                                        .height(44.dp)
                                                        .clip(RoundedCornerShape(10.dp))
                                                        .background(
                                                            when {
                                                                isSelected -> PremiumGold
                                                                isToday -> EmeraldSecondary
                                                                else -> EmeraldMidnight.copy(alpha = 0.5f)
                                                            }
                                                        )
                                                        .clickable {
                                                            TactileFeedback.playTap(context, soundOn)
                                                            inspectedDay = d
                                                        },
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Text(
                                                        text = "$d",
                                                        style = MaterialTheme.typography.titleMedium,
                                                        fontWeight = FontWeight.ExtraBold,
                                                        color = if (isSelected) EmeraldMidnight else PureWhite
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                item {
                    ThreeDGoldPillButton(
                        text = if (showGridView) {
                            if (isArabic) "عرض جدول الإمساكية" else "Show Imsakiya Table"
                        } else {
                            if (isArabic) "عرض شبكة الأيام الـ $totalDays" else "Show $totalDays-Day Calendar Grid"
                        },
                        icon = Icons.Default.CalendarMonth,
                        onClick = { showGridView = !showGridView },
                        modifier = Modifier.fillMaxWidth(),
                        height = 52.dp
                    )
                }

                // Today's Imsakiya Parchment Card matching Screen 06 ("مواقيت اليوم: السحور / الإفطار")
                item {
                    ThreeDParchmentCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 22.dp) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = if (isArabic) "مواقيت يوم $inspectedDay رمضان" else "Day $inspectedDay Ramadan Times",
                                style = MaterialTheme.typography.titleLarge,
                                color = DarkText,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.fillMaxWidth(),
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceEvenly
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.NightsStay, contentDescription = null, tint = EmeraldDeep, modifier = Modifier.size(22.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text(if (isArabic) "السحور" else "Suhoor", style = MaterialTheme.typography.titleMedium, color = DarkText, fontWeight = FontWeight.Bold)
                                    }
                                    Spacer(Modifier.height(4.dp))
                                    Text(suhoorStr, style = MaterialTheme.typography.headlineMedium, color = EmeraldDeep, fontWeight = FontWeight.ExtraBold)
                                }

                                Box(
                                    modifier = Modifier
                                        .width(1.5.dp)
                                        .height(52.dp)
                                        .background(PremiumGoldDark.copy(alpha = 0.4f))
                                )

                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.WbTwilight, contentDescription = null, tint = PremiumGoldDark, modifier = Modifier.size(22.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text(if (isArabic) "الإفطار" else "Iftar", style = MaterialTheme.typography.titleMedium, color = DarkText, fontWeight = FontWeight.Bold)
                                    }
                                    Spacer(Modifier.height(4.dp))
                                    Text(iftarStr, style = MaterialTheme.typography.headlineMedium, color = EmeraldDeep, fontWeight = FontWeight.ExtraBold)
                                }
                            }

                            ThreeDGoldPillButton(
                                text = if (isArabic) "فتح جدول يوم $inspectedDay رمضان" else "Open Day $inspectedDay Schedule",
                                icon = Icons.Default.CalendarMonth,
                                onClick = { onSelectDayAndOpenPlan(inspectedDay) },
                                modifier = Modifier.fillMaxWidth(),
                                height = 52.dp
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TaskManagerScreen(
    bundle: DashboardUiBundle,
    strings: AppStrings,
    onSaveTask: (DailyTask) -> Unit,
    onToggleTask: (DailyTask) -> Unit,
    onDeleteTask: (String) -> Unit,
    onBack: () -> Unit
) {
    val isArabic = bundle.localState.language == AppLanguage.AR
    var showAddDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            KhutwatiHeader(
                title = strings.taskManagerTitle,
                subtitle = "${bundle.tasks.count { it.completed }} / ${bundle.tasks.size}",
                onBack = onBack
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = EmeraldDeep,
                contentColor = PremiumGold,
                modifier = Modifier.testTag("add_task_fab")
            ) {
                Icon(Icons.Default.Add, contentDescription = strings.newTask)
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(MaterialTheme.colorScheme.background),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (bundle.tasks.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(Icons.Default.Check, contentDescription = null, tint = PremiumGold, modifier = Modifier.size(36.dp))
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = if (isArabic) "أضف مهامك الخاصة ليتم دمجها تلقائياً في جدولك الرمضاني" else "Add personal tasks and they will integrate automatically into your Ramadan schedule.",
                                style = MaterialTheme.typography.bodyLarge
                            )
                        }
                    }
                }
            }
            items(bundle.tasks, key = { it.id }) { task ->
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(checked = task.completed, onCheckedChange = { onToggleTask(task) })
                        Column(modifier = Modifier.weight(1f)) {
                            Text(task.title, style = MaterialTheme.typography.titleMedium, color = PureWhite, fontWeight = FontWeight.SemiBold)
                            val timeStr = PrayerTimeCalculator.formatMinutes(task.timeMinutes.toInt(), isArabic)
                            Text("${task.category} • ${if (isArabic) "يوم" else "Day"} ${task.ramadanDay} • $timeStr", style = MaterialTheme.typography.bodyMedium, color = PremiumGoldLight)
                        }
                        QuickStatusChip(task.priority.uppercase(), if (task.priority == "high") ErrorRed else PremiumGoldLight)
                        IconButton(onClick = { onDeleteTask(task.id) }) {
                            Icon(Icons.Default.Delete, contentDescription = strings.delete, tint = ErrorRed)
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        var title by remember { mutableStateOf("") }
        var notes by remember { mutableStateOf("") }
        var category by remember { mutableStateOf("Worship") }
        var priority by remember { mutableStateOf("medium") }
        var day by remember { mutableIntStateOf(bundle.countdown.ramadanDay) }
        var hour by remember { mutableIntStateOf(16) }
        var reminder by remember { mutableStateOf(true) }

        val categories = listOf("Worship", "Work", "Study", "Family", "Shopping", "Personal", "Health")

        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text(strings.newTask, color = GoldSpecular, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text(strings.newTask) },
                        singleLine = true,
                        colors = khutwatiTextFieldColors(),
                        modifier = Modifier.testTag("task_title_input")
                    )
                    OutlinedTextField(
                        value = notes,
                        onValueChange = { notes = it },
                        label = { Text(if (isArabic) "ملاحظات" else "Notes") },
                        singleLine = true,
                        colors = khutwatiTextFieldColors()
                    )
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        categories.forEach { cat ->
                            FilterChip(
                                selected = category == cat,
                                onClick = { category = cat },
                                label = { Text(cat) },
                                colors = khutwatiChipColors()
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("low", "medium", "high").forEach { p ->
                            FilterChip(
                                selected = priority == p,
                                onClick = { priority = p },
                                label = { Text(p) },
                                colors = khutwatiChipColors()
                            )
                        }
                    }
                    Text("${if (isArabic) "اليوم" else "Day"}: $day  •  %02d:00".format(hour), color = GoldSpecular, fontWeight = FontWeight.Bold)
                    Slider(value = day.toFloat(), onValueChange = { day = it.toInt() }, valueRange = 1f..30f)
                    Slider(value = hour.toFloat(), onValueChange = { hour = it.toInt() }, valueRange = 4f..23f)
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                        Text(if (isArabic) "تفعيل التنبيه" else "Reminder", color = PureWhite)
                        Switch(checked = reminder, onCheckedChange = { reminder = it })
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (title.isNotBlank()) {
                            onSaveTask(
                                DailyTask(
                                    title = title.trim(),
                                    notes = notes.trim(),
                                    category = category,
                                    priority = priority,
                                    ramadanDay = day.toLong(),
                                    timeMinutes = (hour * 60).toLong(),
                                    reminderEnabled = reminder,
                                    completed = false
                                )
                            )
                            showAddDialog = false
                        }
                    },
                    modifier = Modifier.testTag("save_task_button")
                ) { Text(strings.save) }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) { Text(strings.cancel) }
            }
        )
    }
}
