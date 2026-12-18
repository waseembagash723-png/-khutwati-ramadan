package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.VolunteerActivism
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.domain.model.AppLanguage
import com.example.domain.model.ChallengeRecord
import com.example.domain.model.MealPlanItem
import com.example.domain.model.ScheduleStatus
import com.example.domain.model.ShoppingItem
import com.example.localization.AppStrings
import com.example.ui.DashboardUiBundle
import com.example.ui.components.CircularProgressRing
import com.example.ui.components.EmeraldLuxuryBackdrop
import com.example.ui.components.GoldPrimaryButton
import com.example.ui.components.KhutwatiHeader
import com.example.ui.components.QuickStatusChip
import com.example.ui.components.khutwatiChipColors
import com.example.ui.components.khutwatiTextFieldColors
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldLightTint
import com.example.ui.theme.EmeraldMidnight
import com.example.ui.theme.EmeraldSecondary
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.GoldParchmentTop
import com.example.ui.theme.GoldSpecular
import com.example.ui.theme.PremiumGold
import com.example.ui.theme.PremiumGoldDark
import com.example.ui.theme.PremiumGoldLight
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.ToggleGreenTrack
import com.example.ui.theme.WarningAmber

@Composable
fun ChallengesAndAchievementsScreen(
    bundle: DashboardUiBundle,
    strings: AppStrings,
    onIncrementChallenge: (ChallengeRecord) -> Unit,
    onBack: () -> Unit
) {
    val isArabic = bundle.localState.language == AppLanguage.AR
    val completedActivities = bundle.schedule.count { it.status == ScheduleStatus.COMPLETED.raw }
    val completedDays = (1..30).count { d ->
        val dayItems = bundle.schedule.filter { it.ramadanDay.toInt() == d }
        dayItems.isNotEmpty() && dayItems.count { it.status == ScheduleStatus.COMPLETED.raw } >= (dayItems.size / 2)
    }
    val quranPages = bundle.localState.quranProgress.totalPagesRead

    val badges = listOf(
        Triple(if (isArabic) "اليوم الأول" else "First Day", completedActivities >= 1, Icons.Default.Star),
        Triple(if (isArabic) "أكملت 7 أيام متتالية" else "7 Days Completed", completedDays >= 7, Icons.Default.EmojiEvents),
        Triple(if (isArabic) "قرأت 500 صفحة" else "Quran 500 Pages", quranPages >= 500, Icons.Default.Star),
        Triple(if (isArabic) "الالتزام اليومي" else "Daily Consistency", completedActivities >= 10, Icons.Default.CheckCircle),
        Triple(if (isArabic) "إتمام هدف الشهر" else "Monthly Goal Completed", quranPages >= 604, Icons.Default.EmojiEvents)
    )

    EmeraldLuxuryBackdrop {
        Column(modifier = Modifier.fillMaxSize()) {
            KhutwatiHeader(title = strings.challengesTitle, subtitle = strings.achievementsTitle, onBack = onBack)

            LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                val lead = bundle.challenges.firstOrNull()
                if (lead != null) {
                    item {
                        Card(
                            shape = RoundedCornerShape(22.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.2.dp, PremiumGold)
                        ) {
                            Column(
                                modifier = Modifier.padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                androidx.compose.material3.Surface(
                                    shape = RoundedCornerShape(50),
                                    color = PremiumGoldLight,
                                    border = BorderStroke(1.dp, PremiumGold)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(Icons.Default.Star, contentDescription = null, tint = PremiumGoldDark, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text(strings.todaysChallenge, color = EmeraldDeep, fontWeight = FontWeight.Bold)
                                    }
                                }
                                Text(
                                    text = if (isArabic) lead.titleAr else lead.titleEn,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = GoldSpecular,
                                    fontWeight = FontWeight.Bold
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    LinearProgressIndicator(
                                        progress = { (lead.progress.toFloat() / lead.target.coerceAtLeast(1L).toFloat()).coerceIn(0f, 1f) },
                                        modifier = Modifier.weight(1f).height(10.dp).clip(RoundedCornerShape(5.dp)),
                                        color = ToggleGreenTrack,
                                        trackColor = EmeraldMidnight
                                    )
                                    Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = PremiumGold, modifier = Modifier.size(22.dp))
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("${lead.progress} / ${lead.target}", color = GoldSpecular, fontWeight = FontWeight.Bold)
                                    Button(
                                        onClick = { onIncrementChallenge(lead) },
                                        colors = ButtonDefaults.buttonColors(containerColor = PremiumGold, contentColor = EmeraldMidnight),
                                        modifier = Modifier.testTag("increment_lead_challenge")
                                    ) { Text("+1", fontWeight = FontWeight.Bold) }
                                }
                            }
                        }
                    }
                }

                items(bundle.challenges, key = { it.id }) { ch ->
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, if (ch.completed) SuccessGreen else PremiumGold.copy(alpha = 0.5f))
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(if (isArabic) ch.titleAr else ch.titleEn, fontWeight = FontWeight.SemiBold, color = PureWhite)
                                Text("${ch.progress} / ${ch.target} • ${ch.category}", style = MaterialTheme.typography.bodySmall, color = PremiumGoldLight)
                            }
                            if (ch.completed) {
                                Icon(Icons.Default.CheckCircle, contentDescription = "Completed", tint = SuccessGreen)
                            } else {
                                Button(
                                    onClick = { onIncrementChallenge(ch) },
                                    colors = ButtonDefaults.buttonColors(containerColor = PremiumGold, contentColor = EmeraldMidnight)
                                ) { Text("+1", fontWeight = FontWeight.Bold) }
                            }
                        }
                    }
                }

                item {
                    Spacer(Modifier.height(4.dp))
                    Text(strings.achievementsTitle, style = MaterialTheme.typography.titleLarge, color = GoldSpecular, fontWeight = FontWeight.Bold)
                }

            items(badges) { (title, unlocked, icon) ->
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (unlocked) GoldParchmentTop else MaterialTheme.colorScheme.surface
                    )
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                if (unlocked) icon else Icons.Default.Lock,
                                contentDescription = title,
                                tint = if (unlocked) PremiumGoldDark else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.width(12.dp))
                            Text(title, fontWeight = FontWeight.Bold, color = if (unlocked) EmeraldMidnight else PureWhite)
                        }
                        QuickStatusChip(
                            if (unlocked) (if (isArabic) "مكتمل" else "Unlocked") else (if (isArabic) "مغلق" else "Locked"),
                            if (unlocked) EmeraldDeep else PremiumGoldLight
                        )
                    }
                }
            }
        }
        }
    }
}

@Composable
fun StatisticsScreen(
    bundle: DashboardUiBundle,
    strings: AppStrings,
    onBack: (() -> Unit)? = null
) {
    val isArabic = bundle.localState.language == AppLanguage.AR
    var tab by remember { mutableIntStateOf(0) } // 0=Weekly, 1=Monthly, 2=Quran

    val totalDays = bundle.localState.profile.ramadanDaysCount.toInt().coerceIn(29, 30)
    val completedDays = (1..totalDays).count { d ->
        val dayItems = bundle.schedule.filter { it.ramadanDay.toInt() == d }
        dayItems.isNotEmpty() && dayItems.count { it.status == ScheduleStatus.COMPLETED.raw } >= (dayItems.size / 2)
    }
    val remainingDays = (totalDays - completedDays).coerceAtLeast(0)
    val allItems = bundle.schedule
    val overallPct = if (allItems.isEmpty()) 0 else (allItems.count { it.status == ScheduleStatus.COMPLETED.raw } * 100) / allItems.size
    val quranPct = ((bundle.localState.quranProgress.totalPagesRead * 100L) / (604L * bundle.localState.quranProgress.khatmaTarget).coerceAtLeast(604L)).toInt().coerceIn(0, 100)

    val dayBars = (1..7).map { d ->
        val items = bundle.schedule.filter { it.ramadanDay.toInt() == d }
        if (items.isEmpty()) 0f else (items.count { it.status == ScheduleStatus.COMPLETED.raw }.toFloat() / items.size.toFloat())
    }

    EmeraldLuxuryBackdrop {
        Column(modifier = Modifier.fillMaxSize()) {
            KhutwatiHeader(
                title = strings.statisticsTitle,
                subtitle = strings.secondaryMarketing,
                onBack = onBack
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(
                    if (isArabic) "أسبوعي" else "Weekly",
                    if (isArabic) "شهري" else "Monthly",
                    strings.quranCardTitle
                ).forEachIndexed { idx, title ->
                    FilterChip(
                        selected = tab == idx,
                        onClick = { tab = idx },
                        label = { Text(title, fontWeight = FontWeight.Bold) },
                        modifier = Modifier.weight(1f),
                        colors = khutwatiChipColors()
                    )
                }
            }

        LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            item {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        CircularProgressRing(
                            progress = if (tab == 2) quranPct / 100f else overallPct / 100f,
                            centerText = "${if (tab == 2) quranPct else overallPct}%",
                            subLabel = strings.dailyProgressTitle,
                            size = 104.dp,
                            strokeWidth = 10.dp
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("${if (isArabic) "أيام مكتملة" else "Completed Days"}: $completedDays", fontWeight = FontWeight.Bold, color = Color(0xFF69F0AE))
                            Text("${if (isArabic) "أيام متبقية" else "Remaining Days"}: $remainingDays", color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("${if (isArabic) "القرآن" else "Quran"}: $quranPct%", fontWeight = FontWeight.Bold, color = GoldSpecular)
                            Text("${if (isArabic) "المهام المكتملة" else "Tasks Done"}: ${bundle.tasks.count { it.completed }}", color = PremiumGoldLight)
                        }
                    }
                }
            }

            // Custom Weekly Bar Chart matching Mockup 2 bottom right phone
            item {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = if (isArabic) "نسبة الالتزام للأيام السبعة" else "7-Day Schedule Consistency",
                            style = MaterialTheme.typography.titleMedium,
                            color = GoldSpecular,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(14.dp))
                        Canvas(modifier = Modifier.fillMaxWidth().height(150.dp)) {
                            val barCount = dayBars.size
                            val slotWidth = size.width / barCount
                            val barWidth = slotWidth * 0.52f
                            dayBars.forEachIndexed { idx, ratio ->
                                val x = idx * slotWidth + (slotWidth - barWidth) / 2f
                                // Background track
                                drawRoundRect(
                                    color = EmeraldLightTint,
                                    topLeft = Offset(x, 0f),
                                    size = Size(barWidth, size.height),
                                    cornerRadius = CornerRadius(12f, 12f)
                                )
                                val h = (size.height * ratio.coerceAtLeast(0.08f))
                                drawRoundRect(
                                    color = if (ratio >= 0.7f) SuccessGreen else PremiumGold,
                                    topLeft = Offset(x, size.height - h),
                                    size = Size(barWidth, h),
                                    cornerRadius = CornerRadius(12f, 12f)
                                )
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
                            (1..7).forEach { d ->
                                Text("${if (isArabic) "ي" else "D"}$d", style = MaterialTheme.typography.labelSmall, color = PureWhite, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
        }
    }
}

@Composable
fun SleepManagerScreen(
    bundle: DashboardUiBundle,
    strings: AppStrings,
    onSaveSleep: (Int, Int, Int) -> Unit,
    onBack: () -> Unit
) {
    val isArabic = bundle.localState.language == AppLanguage.AR
    var bedHour by remember { mutableIntStateOf((bundle.localState.preferences.sleepTimeMinutes / 60).toInt()) }
    var wakeHour by remember { mutableIntStateOf((bundle.localState.preferences.wakeTimeMinutes / 60).toInt()) }
    var napMin by remember { mutableIntStateOf(45) }

    val sleepHours = ((wakeHour - bedHour + 24) % 24) + (napMin / 60.0)

    EmeraldLuxuryBackdrop {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            KhutwatiHeader(title = strings.sleepManagerTitle, onBack = onBack)

        LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = EmeraldDeep),
                    border = BorderStroke(1.dp, PremiumGold)
                ) {
                    Row(modifier = Modifier.fillMaxWidth().padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Bedtime, contentDescription = null, tint = PremiumGold, modifier = Modifier.size(34.dp))
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "${"%.1f".format(sleepHours)} ${strings.hours}",
                                style = MaterialTheme.typography.headlineMedium,
                                color = PureWhite,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (isArabic) "مجموع النوم والراحة اليومي مع القيلولة" else "Total Daily Sleep + Qailulah Nap",
                                color = PremiumGoldLight,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }
            }

            item {
                SleepSliderCard(strings.sleepTimeLabel, bedHour, 19..23, "%02d:00") { bedHour = it }
                Spacer(Modifier.height(10.dp))
                SleepSliderCard(strings.wakeTimeLabel, wakeHour, 2..9, "%02d:00") { wakeHour = it }
                Spacer(Modifier.height(10.dp))
                SleepSliderCard(if (isArabic) "مدة القيلولة (دقيقة)" else "Qailulah Nap (min)", napMin, 0..120, "%d min") { napMin = it }
            }

            item {
                GoldPrimaryButton(
                    text = "${strings.save} & ${strings.regeneratePlan}",
                    onClick = {
                        onSaveSleep(bedHour * 60, wakeHour * 60, napMin)
                        onBack()
                    },
                    modifier = Modifier.fillMaxWidth().testTag("save_sleep_button")
                )
            }
        }
        }
    }
}

@Composable
private fun SleepSliderCard(label: String, value: Int, range: IntRange, fmt: String, onChange: (Int) -> Unit) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, PremiumGold.copy(alpha = 0.45f))
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(label, fontWeight = FontWeight.SemiBold, color = PureWhite)
                Text(fmt.format(value), color = GoldSpecular, fontWeight = FontWeight.Bold)
            }
            Slider(
                value = value.toFloat(),
                onValueChange = { onChange(it.toInt()) },
                valueRange = range.first.toFloat()..range.last.toFloat(),
                colors = SliderDefaults.colors(thumbColor = PremiumGold, activeTrackColor = PremiumGold)
            )
        }
    }
}

@Composable
fun MealAndShoppingScreen(
    bundle: DashboardUiBundle,
    strings: AppStrings,
    onSaveMeal: (MealPlanItem) -> Unit,
    onDeleteMeal: (String) -> Unit,
    onSaveShopping: (ShoppingItem) -> Unit,
    onDeleteShopping: (String) -> Unit,
    onBack: () -> Unit
) {
    val isArabic = bundle.localState.language == AppLanguage.AR
    var tab by remember { mutableIntStateOf(0) } // 0=Meals, 1=Shopping
    var showAddMeal by remember { mutableStateOf(false) }
    var showAddShop by remember { mutableStateOf(false) }

    EmeraldLuxuryBackdrop {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            KhutwatiHeader(
                title = if (tab == 0) strings.mealPlannerTitle else strings.shoppingListTitle,
                onBack = onBack,
                trailingAction = {
                    IconButton(onClick = { if (tab == 0) showAddMeal = true else showAddShop = true }) {
                        Icon(Icons.Default.Add, contentDescription = strings.add, tint = GoldSpecular)
                    }
                }
            )

            TabRow(
                selectedTabIndex = tab,
                containerColor = EmeraldMidnight,
                contentColor = GoldSpecular
            ) {
                Tab(
                    selected = tab == 0,
                    onClick = { tab = 0 },
                    text = {
                        Text(
                            strings.mealPlannerTitle,
                            color = if (tab == 0) GoldSpecular else PureWhite,
                            fontWeight = FontWeight.Bold
                        )
                    }
                )
                Tab(
                    selected = tab == 1,
                    onClick = { tab = 1 },
                    text = {
                        Text(
                            strings.shoppingListTitle,
                            color = if (tab == 1) GoldSpecular else PureWhite,
                            fontWeight = FontWeight.Bold
                        )
                    }
                )
            }

            if (tab == 0) {
                LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(bundle.meals, key = { it.id }) { meal ->
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, PremiumGold.copy(alpha = 0.45f))
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                    Icon(Icons.Default.Restaurant, contentDescription = null, tint = GoldSpecular)
                                    Spacer(Modifier.width(10.dp))
                                    Column {
                                        QuickStatusChip(
                                            if (meal.mealType == "suhoor") (if (isArabic) "سحور" else "Suhoor")
                                            else (if (isArabic) "إفطار" else "Iftar")
                                        )
                                        Text(
                                            meal.title,
                                            fontWeight = FontWeight.Bold,
                                            color = PureWhite,
                                            modifier = Modifier.padding(top = 4.dp)
                                        )
                                        Text(
                                            "${meal.prepMinutes} min • ${meal.notes}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = PremiumGoldLight
                                        )
                                    }
                                }
                                IconButton(onClick = { onDeleteMeal(meal.id) }) {
                                    Icon(Icons.Default.Delete, contentDescription = strings.delete, tint = ErrorRed)
                                }
                            }
                        }
                    }
                }
            } else {
                LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(bundle.shopping, key = { it.id }) { item ->
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, PremiumGold.copy(alpha = 0.45f))
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(
                                    checked = item.purchased,
                                    onCheckedChange = { onSaveShopping(item.copy(purchased = !item.purchased)) },
                                    colors = androidx.compose.material3.CheckboxDefaults.colors(
                                        checkedColor = GoldSpecular,
                                        uncheckedColor = PremiumGoldLight,
                                        checkmarkColor = EmeraldDeep
                                    )
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(item.name, fontWeight = FontWeight.Bold, color = PureWhite)
                                    Text(item.quantity, style = MaterialTheme.typography.bodySmall, color = PremiumGoldLight)
                                }
                                IconButton(onClick = { onDeleteShopping(item.id) }) {
                                    Icon(Icons.Default.Delete, contentDescription = strings.delete, tint = ErrorRed)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddMeal) {
        var title by remember { mutableStateOf("") }
        var notes by remember { mutableStateOf("") }
        var mealType by remember { mutableStateOf("iftar") }
        var prepMin by remember { mutableIntStateOf(35) }
        AlertDialog(
            onDismissRequest = { showAddMeal = false },
            containerColor = MaterialTheme.colorScheme.surface,
            titleContentColor = GoldSpecular,
            textContentColor = PureWhite,
            title = { Text(strings.mealPlannerTitle, color = GoldSpecular, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = mealType == "suhoor",
                            onClick = { mealType = "suhoor" },
                            colors = khutwatiChipColors(),
                            label = { Text(if (isArabic) "سحور" else "Suhoor") }
                        )
                        FilterChip(
                            selected = mealType == "iftar",
                            onClick = { mealType = "iftar" },
                            colors = khutwatiChipColors(),
                            label = { Text(if (isArabic) "إفطار" else "Iftar") }
                        )
                    }
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        colors = khutwatiTextFieldColors(),
                        label = { Text(strings.add) }
                    )
                    OutlinedTextField(
                        value = notes,
                        onValueChange = { notes = it },
                        colors = khutwatiTextFieldColors(),
                        label = { Text(if (isArabic) "ملاحظات" else "Notes") }
                    )
                    Text("${if (isArabic) "وقت التحضير" else "Prep"}: $prepMin min", color = GoldSpecular)
                    Slider(
                        value = prepMin.toFloat(),
                        onValueChange = { prepMin = it.toInt() },
                        valueRange = 5f..120f,
                        colors = SliderDefaults.colors(thumbColor = GoldSpecular, activeTrackColor = GoldSpecular)
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (title.isNotBlank()) {
                            onSaveMeal(MealPlanItem(ramadanDay = bundle.selectedDay.toLong(), mealType = mealType, title = title.trim(), prepMinutes = prepMin.toLong(), notes = notes.trim()))
                            showAddMeal = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = GoldSpecular, contentColor = EmeraldDeep)
                ) { Text(strings.save, fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { showAddMeal = false }) { Text(strings.cancel, color = GoldSpecular) }
            }
        )
    }

    if (showAddShop) {
        var name by remember { mutableStateOf("") }
        var qty by remember { mutableStateOf("1") }
        AlertDialog(
            onDismissRequest = { showAddShop = false },
            containerColor = MaterialTheme.colorScheme.surface,
            titleContentColor = GoldSpecular,
            textContentColor = PureWhite,
            title = { Text(strings.shoppingListTitle, color = GoldSpecular, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        colors = khutwatiTextFieldColors(),
                        label = { Text(strings.add) }
                    )
                    OutlinedTextField(
                        value = qty,
                        onValueChange = { qty = it },
                        colors = khutwatiTextFieldColors(),
                        label = { Text(if (isArabic) "الكمية" else "Quantity") }
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (name.isNotBlank()) {
                            onSaveShopping(ShoppingItem(name = name.trim(), quantity = qty.ifBlank { "1" }, purchased = false))
                            showAddShop = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = GoldSpecular, contentColor = EmeraldDeep)
                ) { Text(strings.save, fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { showAddShop = false }) { Text(strings.cancel, color = GoldSpecular) }
            }
        )
    }
}

@Composable
fun ZakatAndCharityScreen(
    bundle: DashboardUiBundle,
    strings: AppStrings,
    onAddCharity: (String, Double, String, String) -> Unit,
    onDeleteCharity: (String) -> Unit,
    onBack: () -> Unit
) {
    val isArabic = bundle.localState.language == AppLanguage.AR
    var tab by remember { mutableIntStateOf(0) } // 0=Zakat, 1=Charity Log

    var cashText by remember { mutableStateOf("0") }
    var goldValueText by remember { mutableStateOf("0") }
    var investmentsText by remember { mutableStateOf("0") }
    var debtsText by remember { mutableStateOf("0") }
    var goldPricePerGramText by remember { mutableStateOf("80") }

    val cash = cashText.toDoubleOrNull() ?: 0.0
    val gold = goldValueText.toDoubleOrNull() ?: 0.0
    val inv = investmentsText.toDoubleOrNull() ?: 0.0
    val debts = debtsText.toDoubleOrNull() ?: 0.0
    val goldPrice = goldPricePerGramText.toDoubleOrNull() ?: 80.0
    val nisabThreshold = 85.0 * goldPrice
    val netWealth = (cash + gold + inv - debts).coerceAtLeast(0.0)
    val zakatDue = if (netWealth >= nisabThreshold) netWealth * 0.025 else 0.0

    var showAddCharity by remember { mutableStateOf(false) }

    EmeraldLuxuryBackdrop {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            KhutwatiHeader(
                title = if (tab == 0) strings.zakatCalculatorTitle else strings.charityTrackerTitle,
                onBack = onBack,
                trailingAction = if (tab == 1) {
                    {
                        IconButton(onClick = { showAddCharity = true }) {
                            Icon(Icons.Default.Add, contentDescription = strings.add, tint = GoldSpecular)
                        }
                    }
                } else null
            )

        TabRow(selectedTabIndex = tab, containerColor = EmeraldMidnight, contentColor = GoldSpecular) {
            Tab(selected = tab == 0, onClick = { tab = 0 }, text = { Text(strings.zakatCalculatorTitle, color = if (tab == 0) GoldSpecular else PureWhite, fontWeight = FontWeight.Bold) })
            Tab(selected = tab == 1, onClick = { tab = 1 }, text = { Text(strings.charityTrackerTitle, color = if (tab == 1) GoldSpecular else PureWhite, fontWeight = FontWeight.Bold) })
        }

        if (tab == 0) {
            LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                item {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = GoldParchmentTop),
                        border = BorderStroke(1.2.dp, PremiumGold)
                    ) {
                        Text(
                            text = strings.zakatDisclaimer,
                            modifier = Modifier.padding(14.dp),
                            style = MaterialTheme.typography.bodyMedium,
                            color = EmeraldDeep
                        )
                    }
                }
                item {
                    OutlinedTextField(value = goldPricePerGramText, onValueChange = { goldPricePerGramText = it }, colors = khutwatiTextFieldColors(), label = { Text(if (isArabic) "سعر جرام الذهب (لـ 85 جرام نصاب)" else "Gold Price / Gram (85g Nisab)") }, modifier = Modifier.fillMaxWidth())
                }
                item {
                    OutlinedTextField(value = cashText, onValueChange = { cashText = it }, colors = khutwatiTextFieldColors(), label = { Text(if (isArabic) "النقد والمدخرات" else "Cash & Savings") }, modifier = Modifier.fillMaxWidth())
                }
                item {
                    OutlinedTextField(value = goldValueText, onValueChange = { goldValueText = it }, colors = khutwatiTextFieldColors(), label = { Text(if (isArabic) "قيمة الذهب والفضة" else "Gold & Silver Value") }, modifier = Modifier.fillMaxWidth())
                }
                item {
                    OutlinedTextField(value = investmentsText, onValueChange = { investmentsText = it }, colors = khutwatiTextFieldColors(), label = { Text(if (isArabic) "الاستثمارات وعروض التجارة" else "Investments & Inventory") }, modifier = Modifier.fillMaxWidth())
                }
                item {
                    OutlinedTextField(value = debtsText, onValueChange = { debtsText = it }, colors = khutwatiTextFieldColors(), label = { Text(if (isArabic) "الديون المستحقة" else "Short-Term Liabilities / Debts") }, modifier = Modifier.fillMaxWidth())
                }
                item {
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = EmeraldDeep),
                        border = BorderStroke(1.dp, PremiumGold)
                    ) {
                        Column(modifier = Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("${if (isArabic) "النصاب (85 جم)" else "Nisab Threshold"}: ${"%.2f".format(nisabThreshold)}", color = PremiumGoldLight)
                            Text("${if (isArabic) "صافي الوعاء الزكوي" else "Net Zakatable Wealth"}: ${"%.2f".format(netWealth)}", color = PureWhite)
                            Text(
                                text = "${if (isArabic) "الزكاة الواجبة (2.5%)" else "Zakat Due (2.5%)"}: ${"%.2f".format(zakatDue)}",
                                style = MaterialTheme.typography.headlineMedium,
                                color = PremiumGold,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        } else {
            val totalCharity = bundle.charityRecords.sumOf { it.amount }
            LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                item {
                    Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = EmeraldDeep)) {
                        Row(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.VolunteerActivism, contentDescription = null, tint = PremiumGold)
                                Spacer(Modifier.width(10.dp))
                                Text(if (isArabic) "إجمالي الصدقات" else "Total Charity Given", color = PureWhite, fontWeight = FontWeight.Bold)
                            }
                            Text("${"%.2f".format(totalCharity)}", style = MaterialTheme.typography.headlineMedium, color = PremiumGold, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                items(bundle.charityRecords, key = { it.id }) { rec ->
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, PremiumGold.copy(alpha = 0.45f))
                    ) {
                        Row(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                            Column {
                                Text(rec.title, fontWeight = FontWeight.Bold, color = PureWhite)
                                Text("${rec.category} • ${rec.amount} ${rec.currency}", style = MaterialTheme.typography.bodySmall, color = PremiumGoldLight)
                            }
                            IconButton(onClick = { onDeleteCharity(rec.id) }) {
                                Icon(Icons.Default.Delete, contentDescription = strings.delete, tint = ErrorRed)
                            }
                        }
                    }
                }
            }
        }
        }
    }

    if (showAddCharity) {
        var title by remember { mutableStateOf("") }
        var amount by remember { mutableStateOf("") }
        var category by remember { mutableStateOf("Sadaqah") }
        AlertDialog(
            onDismissRequest = { showAddCharity = false },
            containerColor = MaterialTheme.colorScheme.surface,
            titleContentColor = GoldSpecular,
            textContentColor = PureWhite,
            title = { Text(strings.charityTrackerTitle, color = GoldSpecular, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        colors = khutwatiTextFieldColors(),
                        label = { Text(strings.add) }
                    )
                    OutlinedTextField(
                        value = amount,
                        onValueChange = { amount = it },
                        colors = khutwatiTextFieldColors(),
                        label = { Text(if (isArabic) "المبلغ" else "Amount") }
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("Sadaqah", "Zakat", "Iftar Meal").forEach { cat ->
                            FilterChip(
                                selected = category == cat,
                                onClick = { category = cat },
                                colors = khutwatiChipColors(),
                                label = { Text(cat) }
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val amt = amount.toDoubleOrNull() ?: 0.0
                        if (title.isNotBlank() && amt > 0) {
                            onAddCharity(title.trim(), amt, "USD", category)
                            showAddCharity = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = GoldSpecular, contentColor = EmeraldDeep)
                ) { Text(strings.save, fontWeight = FontWeight.Bold) }
            },
            dismissButton = { TextButton(onClick = { showAddCharity = false }) { Text(strings.cancel, color = GoldSpecular) } }
        )
    }
}
