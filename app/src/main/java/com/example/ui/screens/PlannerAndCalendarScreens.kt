package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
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

@Composable
fun DailyPlanScreen(
    bundle: DashboardUiBundle,
    strings: AppStrings,
    onSelectDay: (Int) -> Unit,
    onToggleSchedule: (DailyScheduleItem) -> Unit,
    onEditScheduleItem: (DailyScheduleItem, String, String, Int, Int) -> Unit,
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

        // Day Selector Strip (1..30)
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items((1..totalDays).toList()) { d ->
                val active = d == day
                val isLastTen = d >= 21
                Surface(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .clickable { onSelectDay(d) }
                        .testTag("plan_day_$d"),
                    color = when {
                        active -> EmeraldDeep
                        isLastTen -> PremiumGoldLight
                        else -> MaterialTheme.colorScheme.surface
                    },
                    border = BorderStroke(1.dp, if (active) PremiumGold else MaterialTheme.colorScheme.outline)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = "$d",
                            color = if (active) PureWhite else EmeraldDeep,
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
                modifier = Modifier.weight(1f).testTag("regenerate_plan_button"),
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(strings.regeneratePlan, style = MaterialTheme.typography.labelSmall)
            }
            OutlinedButton(
                onClick = { showResetDialog = true },
                modifier = Modifier.weight(1f).testTag("reset_plan_button"),
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(Icons.Default.RestartAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(strings.resetPlan, style = MaterialTheme.typography.labelSmall)
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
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
    val lang = bundle.localState.language
    val isArabic = lang == AppLanguage.AR
    val totalDays = bundle.localState.profile.ramadanDaysCount.toInt().coerceIn(29, 30)
    val offset = bundle.localState.profile.ramadanStartOffset.toInt()
    val startCal = remember(offset) {
        HijriCalendarService.findNextRamadanStart(Calendar.getInstance(), offset)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        KhutwatiHeader(
            title = strings.monthlyCalendarTitle,
            subtitle = if (isArabic) "$totalDays يوماً" else "$totalDays Days",
            onBack = onBack
        )

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = if (isArabic) "ضبط بداية شهر رمضان وعدد الأيام" else "Confirm Local Ramadan Start & Month Length",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(29, 30).forEach { len ->
                                FilterChip(
                                    selected = totalDays == len,
                                    onClick = { onUpdateOffsetAndLength(offset, len) },
                                    label = { Text("$len ${if (isArabic) "يوماً" else "Days"}") },
                                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = EmeraldDeep, selectedLabelColor = PureWhite)
                                )
                            }
                            Spacer(Modifier.width(8.dp))
                            listOf(-1, 0, 1).forEach { off ->
                                FilterChip(
                                    selected = offset == off,
                                    onClick = { onUpdateOffsetAndLength(off, totalDays) },
                                    label = { Text(if (off > 0) "+$off" else "$off") }
                                )
                            }
                        }
                    }
                }
            }

            item {
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    maxItemsInEachRow = 3
                ) {
                    (1..totalDays).forEach { day ->
                        val dayCal = HijriCalendarService.ramadanDayGregorianDate(startCal, day)
                        val gregStr = HijriCalendarService.formatGregorianDate(dayCal, isArabic)
                        val dayItems = bundle.schedule.filter { it.ramadanDay.toInt() == day }
                        val done = dayItems.count { it.status == ScheduleStatus.COMPLETED.raw }
                        val pct = if (dayItems.isEmpty()) 0 else (done * 100) / dayItems.size
                        val isToday = day == bundle.countdown.ramadanDay

                        Card(
                            modifier = Modifier
                                .weight(1f)
                                .clickable { onSelectDayAndOpenPlan(day) },
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = when {
                                    isToday -> EmeraldDeep
                                    day >= 21 -> PremiumGoldLight.copy(alpha = 0.55f)
                                    else -> MaterialTheme.colorScheme.surface
                                }
                            ),
                            border = BorderStroke(1.dp, if (isToday) PremiumGold else MaterialTheme.colorScheme.outline)
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = if (isArabic) "$day رمضان" else "Day $day",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = if (isToday) PremiumGold else EmeraldDeep,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = gregStr,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isToday) PureWhite else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(Modifier.height(4.dp))
                                QuickStatusChip(
                                    text = "$pct%",
                                    color = if (isToday) PremiumGold else SuccessGreen
                                )
                            }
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
                            Text(task.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                            val timeStr = PrayerTimeCalculator.formatMinutes(task.timeMinutes.toInt(), isArabic)
                            Text("${task.category} • ${if (isArabic) "يوم" else "Day"} ${task.ramadanDay} • $timeStr", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        QuickStatusChip(task.priority.uppercase(), if (task.priority == "high") ErrorRed else EmeraldSecondary)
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
            title = { Text(strings.newTask) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text(strings.newTask) },
                        singleLine = true,
                        modifier = Modifier.testTag("task_title_input")
                    )
                    OutlinedTextField(
                        value = notes,
                        onValueChange = { notes = it },
                        label = { Text(if (isArabic) "ملاحظات" else "Notes") },
                        singleLine = true
                    )
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        categories.forEach { cat ->
                            FilterChip(
                                selected = category == cat,
                                onClick = { category = cat },
                                label = { Text(cat) }
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("low", "medium", "high").forEach { p ->
                            FilterChip(
                                selected = priority == p,
                                onClick = { priority = p },
                                label = { Text(p) }
                            )
                        }
                    }
                    Text("${if (isArabic) "اليوم" else "Day"}: $day  •  %02d:00".format(hour))
                    Slider(value = day.toFloat(), onValueChange = { day = it.toInt() }, valueRange = 1f..30f)
                    Slider(value = hour.toFloat(), onValueChange = { hour = it.toInt() }, valueRange = 4f..23f)
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                        Text(if (isArabic) "تفعيل التنبيه" else "Reminder")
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
