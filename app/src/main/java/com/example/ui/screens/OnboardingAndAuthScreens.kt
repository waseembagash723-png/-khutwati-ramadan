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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.domain.model.AppLanguage
import com.example.domain.model.CityPreset
import com.example.domain.model.PrayerSettings
import com.example.domain.model.UserPreferences
import com.example.domain.model.UserProfile
import com.example.domain.services.PrayerTimeCalculator
import com.example.domain.services.RamadanSchedulingEngine
import com.example.localization.AppStrings
import com.example.ui.components.GoldPrimaryButton
import com.example.ui.components.KhutwatiHeader
import com.example.ui.components.ScheduleTimelineCard
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldSecondary
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.GoldSpecular
import com.example.ui.theme.PremiumGold
import com.example.ui.theme.PremiumGoldLight
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SuccessGreen
import kotlinx.coroutines.delay
import java.util.Calendar

@Composable
fun SplashScreen(onFinished: () -> Unit) {
    LaunchedEffect(Unit) {
        delay(1100L)
        onFinished()
    }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(EmeraldDeep),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(R.drawable.img_welcome_hero),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
            alpha = 0.85f
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            EmeraldDeep.copy(alpha = 0.35f),
                            EmeraldDeep.copy(alpha = 0.78f)
                        )
                    )
                )
        )
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(32.dp)
        ) {
            Image(
                painter = painterResource(R.drawable.img_ic_khutwati_fg),
                contentDescription = "Khutwati Ramadan Logo",
                modifier = Modifier
                    .size(110.dp)
                    .clip(RoundedCornerShape(28.dp))
            )
            Spacer(Modifier.height(20.dp))
            Text(
                text = "خُطَّتي الرمضانية",
                style = MaterialTheme.typography.displayLarge,
                color = PremiumGold,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "KHUTWATI RAMADAN",
                style = MaterialTheme.typography.titleMedium,
                color = PremiumGoldLight,
                letterSpacing = 2.sp
            )
            Spacer(Modifier.height(24.dp))
            CircularProgressIndicator(color = PremiumGold, strokeWidth = 2.5.dp, modifier = Modifier.size(28.dp))
        }
    }
}

@Composable
fun LanguageSelectionScreen(
    currentLanguage: AppLanguage,
    strings: AppStrings,
    onSelectLanguage: (AppLanguage) -> Unit,
    onContinue: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(24.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(CircleShape)
                    .background(EmeraldDeep),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Language, contentDescription = null, tint = PremiumGold, modifier = Modifier.size(36.dp))
            }
            Spacer(Modifier.height(20.dp))
            Text(
                text = "اختر لغة التطبيق • Choose Language",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = strings.selectLanguageSubtitle,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(28.dp))

            LanguageOptionCard(
                title = "العربية",
                subtitle = "واجهة عربية متكاملة باتجاه RTL وخط Cairo",
                selected = currentLanguage == AppLanguage.AR,
                onClick = { onSelectLanguage(AppLanguage.AR) },
                modifier = Modifier.testTag("lang_ar_card")
            )
            Spacer(Modifier.height(14.dp))
            LanguageOptionCard(
                title = "English",
                subtitle = "Full English LTR interface with Inter typography",
                selected = currentLanguage == AppLanguage.EN,
                onClick = { onSelectLanguage(AppLanguage.EN) },
                modifier = Modifier.testTag("lang_en_card")
            )
            Spacer(Modifier.height(32.dp))
            GoldPrimaryButton(
                text = strings.continueBtn,
                onClick = onContinue,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("language_continue_button")
            )
        }
    }
}

@Composable
private fun LanguageOptionCard(
    title: String,
    subtitle: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (selected) EmeraldDeep else MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(2.dp, if (selected) PremiumGold else MaterialTheme.colorScheme.outline)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    color = if (selected) PureWhite else MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (selected) PremiumGoldLight else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (selected) {
                Icon(Icons.Default.CheckCircle, contentDescription = "Selected", tint = PremiumGold)
            }
        }
    }
}

@Composable
fun WelcomeScreen(
    strings: AppStrings,
    isArabic: Boolean,
    onToggleLanguage: () -> Unit,
    onStartOnboarding: () -> Unit,
    onQuickStart: () -> Unit
) {
    Box(modifier = Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(R.drawable.img_welcome_hero),
            contentDescription = "Khutwati Ramadan Welcome",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to Color.Transparent,
                        0.42f to Color.Transparent,
                        0.72f to EmeraldDeep.copy(alpha = 0.72f),
                        1.0f to EmeraldDeep.copy(alpha = 0.96f)
                    )
                )
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 20.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.End
        ) {
            Surface(
                modifier = Modifier
                    .clickable(onClick = onToggleLanguage)
                    .testTag("welcome_lang_switch"),
                shape = RoundedCornerShape(50),
                color = EmeraldDeep.copy(alpha = 0.78f),
                border = BorderStroke(1.dp, PremiumGold)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Language, contentDescription = null, tint = PremiumGold, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = if (isArabic) "English" else "العربية",
                        color = PureWhite,
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 24.dp),
            verticalArrangement = Arrangement.Bottom,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = if (isArabic) "رمضان كريم" else "RAMADAN KAREEM",
                style = MaterialTheme.typography.displayLarge.copy(fontSize = 38.sp),
                color = GoldSpecular,
                textAlign = TextAlign.Center,
                fontWeight = FontWeight.ExtraBold
            )
            Text(
                text = if (isArabic) "خُطَّتي الرمضانية • KHUTWATI RAMADAN" else "KHUTWATI RAMADAN • خُطَّتي الرمضانية",
                style = MaterialTheme.typography.titleMedium,
                color = PureWhite,
                letterSpacing = 1.4.sp
            )
            Spacer(Modifier.height(12.dp))
            Surface(
                shape = RoundedCornerShape(50),
                color = PremiumGold.copy(alpha = 0.22f),
                border = BorderStroke(1.dp, PremiumGold)
            ) {
                Text(
                    text = strings.appTagline,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    style = MaterialTheme.typography.labelLarge,
                    color = GoldSpecular,
                    textAlign = TextAlign.Center
                )
            }
            Spacer(Modifier.height(10.dp))
            Text(
                text = strings.welcomeDescription,
                style = MaterialTheme.typography.bodyLarge,
                color = PureWhite.copy(alpha = 0.92f),
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(22.dp))
            GoldPrimaryButton(
                text = strings.startNow,
                onClick = onStartOnboarding,
                icon = Icons.AutoMirrored.Filled.ArrowForward,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("welcome_start_button")
            )
            Spacer(Modifier.height(8.dp))
            TextButton(
                onClick = onQuickStart,
                modifier = Modifier.testTag("welcome_quick_start_button")
            ) {
                Text(
                    text = if (isArabic) "دخول مباشر إلى لوحة اليوم" else "Open Dashboard Directly",
                    color = PremiumGoldLight
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OnboardingWizardScreen(
    initialProfile: UserProfile,
    initialPrefs: UserPreferences,
    initialPrayer: PrayerSettings,
    language: AppLanguage,
    strings: AppStrings,
    onBack: () -> Unit,
    onGeneratePlan: (UserProfile, UserPreferences, PrayerSettings) -> Unit
) {
    val isArabic = language == AppLanguage.AR
    var step by remember { mutableIntStateOf(0) } // 0..3
    var name by remember { mutableStateOf(initialProfile.displayName) }
    var selectedCity by remember {
        mutableStateOf(
            PrayerTimeCalculator.cityPresets.firstOrNull {
                it.nameEn.equals(initialPrayer.cityName, ignoreCase = true)
            } ?: PrayerTimeCalculator.cityPresets.first()
        )
    }

    var wakeHour by remember { mutableIntStateOf((initialPrefs.wakeTimeMinutes / 60).toInt()) }
    var sleepHour by remember { mutableIntStateOf((initialPrefs.sleepTimeMinutes / 60).toInt()) }
    var workStartHour by remember { mutableIntStateOf((initialPrefs.workStartMinutes / 60).toInt()) }
    var workEndHour by remember { mutableIntStateOf((initialPrefs.workEndMinutes / 60).toInt()) }
    var studyMode by remember { mutableStateOf(initialPrefs.studyMode) }
    var flexibleWork by remember { mutableStateOf(initialPrefs.flexibleWork) }
    var workFromHome by remember { mutableStateOf(initialPrefs.workFromHome) }
    var freeHours by remember { mutableIntStateOf(initialPrefs.freeHoursPerDay.toInt()) }

    val selectedGoals = remember { mutableStateListOf<String>().apply { addAll(initialPrefs.goals) } }
    var khatmaTarget by remember { mutableIntStateOf(initialPrefs.khatmaTarget.toInt().coerceIn(1, 3)) }
    var intensity by remember { mutableStateOf(initialPrefs.intensity) }

    val goalOptions = listOf(
        "complete_quran_1" to (if (isArabic) "ختمة واحدة للقرآن" else "Complete Quran Once"),
        "complete_quran_2" to (if (isArabic) "ختمتان للقرآن" else "Complete Quran Twice"),
        "complete_quran_3" to (if (isArabic) "3 ختمات للقرآن" else "Complete Quran 3x"),
        "maintain_prayers" to (if (isArabic) "المحافظة على الصلوات الخمس" else "Maintain Daily Prayers"),
        "morning_evening_adhkar" to (if (isArabic) "أذكار الصباح والمساء" else "Morning & Evening Adhkar"),
        "taraweeh" to (if (isArabic) "صلاة التراويح" else "Perform Taraweeh"),
        "tahajjud" to (if (isArabic) "صلاة التهجد" else "Perform Tahajjud"),
        "increase_charity" to (if (isArabic) "الإكثار من الصدقة" else "Increase Charity"),
        "organize_sleep" to (if (isArabic) "تنظيم النوم" else "Organize Sleep"),
        "improve_productivity" to (if (isArabic) "تحسين الإنتاجية" else "Improve Productivity"),
        "reduce_phone" to (if (isArabic) "تقليل استخدام الهاتف" else "Reduce Phone Usage"),
        "family_time" to (if (isArabic) "وقت أطول مع العائلة" else "More Family Time")
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .navigationBarsPadding()
    ) {
        val titles = listOf(
            strings.onboardingProfileTitle,
            strings.onboardingRoutineTitle,
            strings.onboardingGoalsTitle,
            strings.onboardingPrefsTitle
        )
        KhutwatiHeader(
            title = titles[step],
            subtitle = "${step + 1} / 4",
            onBack = { if (step > 0) step-- else onBack() }
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            when (step) {
                0 -> {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text(strings.yourNameLabel) },
                        modifier = Modifier.fillMaxWidth().testTag("onboarding_name_input"),
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp)
                    )
                    Text(strings.cityLabel, style = MaterialTheme.typography.titleMedium)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        PrayerTimeCalculator.cityPresets.take(12).forEach { city ->
                            val isSelected = city.nameEn == selectedCity.nameEn
                            FilterChip(
                                selected = isSelected,
                                onClick = { selectedCity = city },
                                label = { Text(if (isArabic) city.nameAr else city.nameEn) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = EmeraldDeep,
                                    selectedLabelColor = PureWhite
                                )
                            )
                        }
                    }
                }
                1 -> {
                    HourSliderCard(strings.wakeTimeLabel, wakeHour, 2..9) { wakeHour = it }
                    HourSliderCard(strings.sleepTimeLabel, sleepHour, 20..23) { sleepHour = it }
                    HourSliderCard(strings.workStartLabel, workStartHour, 6..12) { workStartHour = it }
                    HourSliderCard(strings.workEndLabel, workEndHour, 13..20) { workEndHour = it }
                    SwitchRow(strings.studyModeLabel, studyMode) { studyMode = it }
                    SwitchRow(strings.flexibleWorkLabel, flexibleWork) { flexibleWork = it }
                    SwitchRow(strings.workFromHomeLabel, workFromHome) { workFromHome = it }
                    HourSliderCard(strings.freeHoursLabel, freeHours, 1..10, suffix = "h") { freeHours = it }
                }
                2 -> {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        goalOptions.forEach { (key, label) ->
                            val active = key in selectedGoals
                            FilterChip(
                                selected = active,
                                onClick = {
                                    if (active) selectedGoals.remove(key) else selectedGoals.add(key)
                                    when (key) {
                                        "complete_quran_1" -> khatmaTarget = 1
                                        "complete_quran_2" -> khatmaTarget = 2
                                        "complete_quran_3" -> khatmaTarget = 3
                                    }
                                },
                                label = { Text(label) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = EmeraldDeep,
                                    selectedLabelColor = PureWhite
                                )
                            )
                        }
                    }
                }
                3 -> {
                    Text(strings.khatmaTargetLabel, style = MaterialTheme.typography.titleMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        listOf(1, 2, 3).forEach { k ->
                            FilterChip(
                                selected = khatmaTarget == k,
                                onClick = { khatmaTarget = k },
                                label = { Text("$k ${if (isArabic) "ختمة" else "Khatma"}") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = EmeraldDeep,
                                    selectedLabelColor = PureWhite
                                )
                            )
                        }
                    }
                    Text(strings.intensityLabel, style = MaterialTheme.typography.titleMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        listOf(
                            "light" to (if (isArabic) "خفيف" else "Light"),
                            "balanced" to (if (isArabic) "متوازن" else "Balanced"),
                            "intensive" to (if (isArabic) "مكثف" else "Intensive")
                        ).forEach { (code, label) ->
                            FilterChip(
                                selected = intensity == code,
                                onClick = { intensity = code },
                                label = { Text(label) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = EmeraldDeep,
                                    selectedLabelColor = PureWhite
                                )
                            )
                        }
                    }
                }
            }
        }

        Surface(shadowElevation = 6.dp, color = MaterialTheme.colorScheme.surface) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (step > 0) {
                    OutlinedButton(
                        onClick = { step-- },
                        modifier = Modifier.weight(1f).height(50.dp),
                        shape = RoundedCornerShape(25.dp)
                    ) {
                        Text(strings.backBtn)
                    }
                }
                GoldPrimaryButton(
                    text = if (step < 3) strings.continueBtn else strings.approveMyPlan,
                    onClick = {
                        if (step < 3) {
                            step++
                        } else {
                            val newProfile = initialProfile.copy(
                                displayName = name.ifBlank { if (isArabic) "أحمد" else "Ahmed" },
                                country = if (isArabic) selectedCity.countryAr else selectedCity.countryEn,
                                city = if (isArabic) selectedCity.nameAr else selectedCity.nameEn,
                                language = language.code
                            )
                            val newPrefs = initialPrefs.copy(
                                language = language.code,
                                wakeTimeMinutes = (wakeHour * 60).toLong(),
                                sleepTimeMinutes = (sleepHour * 60).toLong(),
                                workStartMinutes = (workStartHour * 60).toLong(),
                                workEndMinutes = (workEndHour * 60).toLong(),
                                studyMode = studyMode,
                                flexibleWork = flexibleWork,
                                workFromHome = workFromHome,
                                freeHoursPerDay = freeHours.toLong(),
                                khatmaTarget = khatmaTarget.toLong(),
                                goals = selectedGoals.toList(),
                                intensity = intensity,
                                onboardingDone = true
                            )
                            val newPrayer = initialPrayer.copy(
                                cityName = selectedCity.nameEn,
                                countryName = selectedCity.countryEn,
                                latitude = selectedCity.latitude,
                                longitude = selectedCity.longitude,
                                timeZoneId = selectedCity.timeZoneId,
                                method = selectedCity.defaultMethod
                            )
                            onGeneratePlan(newProfile, newPrefs, newPrayer)
                        }
                    },
                    modifier = Modifier
                        .weight(1.4f)
                        .testTag("onboarding_next_button")
                )
            }
        }
    }
}

@Composable
private fun HourSliderCard(
    label: String,
    value: Int,
    range: IntRange,
    suffix: String = ":00",
    onChange: (Int) -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(label, style = MaterialTheme.typography.titleMedium)
                Text(
                    text = if (suffix == ":00") "%02d:00".format(value) else "$value $suffix",
                    style = MaterialTheme.typography.titleMedium,
                    color = GoldSpecular,
                    fontWeight = FontWeight.Bold
                )
            }
            Slider(
                value = value.toFloat(),
                onValueChange = { onChange(it.toInt()) },
                valueRange = range.first.toFloat()..range.last.toFloat(),
                steps = (range.last - range.first - 1).coerceAtLeast(0),
                colors = SliderDefaults.colors(thumbColor = PremiumGold, activeTrackColor = PremiumGold)
            )
        }
    }
}

@Composable
private fun SwitchRow(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(label, style = MaterialTheme.typography.bodyLarge)
            Switch(checked = checked, onCheckedChange = onCheckedChange)
        }
    }
}

@Composable
fun PlanPreviewScreen(
    preferences: UserPreferences,
    prayerSettings: PrayerSettings,
    language: AppLanguage,
    strings: AppStrings,
    onApprove: () -> Unit,
    onCustomize: () -> Unit
) {
    var isBuilding by remember { mutableStateOf(true) }
    LaunchedEffect(Unit) {
        delay(950L)
        isBuilding = false
    }

    if (isBuilding) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(EmeraldDeep),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(32.dp)
            ) {
                CircularProgressIndicator(color = PremiumGold, strokeWidth = 4.dp, modifier = Modifier.size(56.dp))
                Spacer(Modifier.height(24.dp))
                Text(
                    text = strings.generatingPlanTitle,
                    style = MaterialTheme.typography.titleLarge,
                    color = PureWhite,
                    textAlign = TextAlign.Center
                )
            }
        }
        return
    }

    val prayers = remember(prayerSettings) {
        PrayerTimeCalculator.calculate(prayerSettings, Calendar.getInstance())
    }
    val previewDay = remember(preferences, prayers) {
        RamadanSchedulingEngine.generateSingleDay("preview", 1, preferences, prayers)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .navigationBarsPadding()
    ) {
        KhutwatiHeader(
            title = strings.planPreviewTitle,
            subtitle = strings.secondaryMarketing
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            previewDay.forEach { item ->
                ScheduleTimelineCard(
                    item = item,
                    language = language,
                    onToggleComplete = {},
                    onClick = {}
                )
            }
        }
        Surface(shadowElevation = 6.dp, color = MaterialTheme.colorScheme.surface) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = onCustomize,
                    modifier = Modifier.weight(1f).height(50.dp),
                    shape = RoundedCornerShape(25.dp)
                ) {
                    Text(strings.customizeMyPlan)
                }
                GoldPrimaryButton(
                    text = strings.approveMyPlan,
                    onClick = onApprove,
                    modifier = Modifier.weight(1.2f).testTag("approve_plan_button")
                )
            }
        }
    }
}
