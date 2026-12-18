package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Celebration
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.R
import com.example.domain.model.AiChatMessage
import com.example.domain.model.AiScheduleProposal
import com.example.domain.model.AppLanguage
import com.example.domain.model.NotificationSettings
import com.example.domain.model.ScheduleStatus
import com.example.domain.model.UiState
import com.example.domain.services.PrayerTimeCalculator
import com.example.localization.AppStrings
import com.example.ui.DashboardUiBundle
import com.example.ui.components.GoldPrimaryButton
import com.example.ui.components.KhutwatiHeader
import com.example.ui.components.QuickStatusChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.SwitchDefaults
import com.example.domain.services.AdhanAudioPlayer
import com.example.domain.services.MuezzinCatalog
import com.example.domain.services.TactileFeedback
import com.example.ui.components.EmeraldLuxuryBackdrop
import com.example.ui.components.LuxuryTopHeader
import com.example.ui.components.ThreeDEmeraldCard
import com.example.ui.components.ThreeDGoldPillButton
import com.example.ui.components.ThreeDParchmentCard
import com.example.ui.components.khutwatiChipColors
import com.example.ui.components.khutwatiTextFieldColors
import com.example.ui.theme.DarkText
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldMidnight
import com.example.ui.theme.EmeraldSecondary
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.GoldSpecular
import com.example.ui.theme.PremiumGold
import com.example.ui.theme.PremiumGoldLight
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.ToggleGreenTrack

@Composable
fun AiAssistantScreen(
    bundle: DashboardUiBundle,
    messages: List<AiChatMessage>,
    aiState: UiState<String>,
    strings: AppStrings,
    onSendMessage: (String, Boolean) -> Unit,
    onApplyProposal: (AiScheduleProposal) -> Unit,
    onBack: () -> Unit
) {
    val isArabic = bundle.localState.language == AppLanguage.AR
    var input by remember { mutableStateOf("") }
    var appliedIds by remember { mutableStateOf(setOf<String>()) }

    val quickPrompts = if (isArabic) {
        listOf(
            "عدّل جدول اليوم لتعويض القراءة الفائتة",
            "اقترح خطة العشر الأواخر",
            "كيف أوازن بين العمل والقرآن؟",
            "أنشئ جدول يومي مريح بعد الدوام"
        )
    } else {
        listOf(
            "Adjust today's schedule to catch up on Quran",
            "Build a Last 10 Nights Tahajjud plan",
            "How to balance work and Quran?",
            "Reorganize my evening after Iftar"
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .navigationBarsPadding()
    ) {
        KhutwatiHeader(
            title = strings.aiAssistantTitle,
            subtitle = when {
                bundle.isOnline && isArabic -> "متصل • ذكاء اصطناعي مرتبط بجدولك"
                bundle.isOnline -> "Online • Context-Aware Ramadan Planner"
                isArabic -> "بدون نت • المخطط الذكي المحلي"
                else -> "Offline • On-Device Smart Planner"
            },
            onBack = onBack
        )

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(quickPrompts) { prompt ->
                FilterChip(
                    selected = false,
                    onClick = { onSendMessage(prompt, prompt.contains("جدول") || prompt.contains("plan", true) || prompt.contains("schedule", true)) },
                    label = { Text(prompt, maxLines = 1, fontWeight = FontWeight.Bold) },
                    colors = khutwatiChipColors()
                )
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (messages.isEmpty()) {
                item {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = EmeraldDeep),
                        border = BorderStroke(1.dp, PremiumGold)
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = PremiumGold)
                                Spacer(Modifier.width(8.dp))
                                Text(strings.aiAssistantTitle, color = PureWhite, fontWeight = FontWeight.Bold)
                            }
                            Text(
                                text = if (isArabic)
                                    "مرحباً! أقرأ جدولك ومواقيت الصلاة لليوم ${bundle.selectedDay} وتقدمك في الختمة لأساعدك في إعادة التنظيم دون تداخل مع الصلوات."
                                else
                                    "Assalamu Alaikum! I read your Day ${bundle.selectedDay} schedule, local prayer times, and Quran progress so we can adapt your plan around prayers.",
                                color = PremiumGoldLight
                            )
                        }
                    }
                }
            }

            items(messages, key = { it.id }) { msg ->
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = if (msg.isUser) Alignment.End else Alignment.Start
                ) {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = if (msg.isUser) EmeraldDeep else MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, if (msg.isUser) PremiumGold else MaterialTheme.colorScheme.outline)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                text = msg.text.ifBlank { "..." },
                                color = if (msg.isUser) PureWhite else MaterialTheme.colorScheme.onSurface
                            )
                            val proposal = msg.proposal
                            if (proposal != null && proposal.updatedItems.isNotEmpty()) {
                                Spacer(Modifier.height(10.dp))
                                proposal.updatedItems.forEach { item ->
                                    val timeRange = "${PrayerTimeCalculator.formatMinutes(item.startMinutes.toInt(), isArabic)} - ${PrayerTimeCalculator.formatMinutes(item.endMinutes.toInt(), isArabic)}"
                                    Text(
                                        text = "• [${timeRange}] ${if (isArabic) item.titleAr else item.titleEn}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = GoldSpecular
                                    )
                                }
                                Spacer(Modifier.height(8.dp))
                                val alreadyApplied = msg.id in appliedIds
                                Button(
                                    onClick = {
                                        onApplyProposal(proposal)
                                        appliedIds = appliedIds + msg.id
                                    },
                                    enabled = !alreadyApplied,
                                    colors = ButtonDefaults.buttonColors(containerColor = PremiumGold, contentColor = EmeraldDeep)
                                ) {
                                    Text(if (alreadyApplied) strings.completedLabel else strings.aiApplySchedule)
                                }
                            }
                        }
                    }
                }
            }

            if (aiState is UiState.Loading) {
                item {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), color = GoldSpecular, strokeWidth = 2.dp)
                        Spacer(Modifier.width(8.dp))
                        Text(if (isArabic) "جارٍ التفكير..." else "Planning...", color = PremiumGoldLight)
                    }
                }
            } else if (aiState is UiState.Error) {
                item {
                    Text(aiState.message, color = ErrorRed, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }

        Surface(shadowElevation = 6.dp, color = MaterialTheme.colorScheme.surface) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = input,
                    onValueChange = { input = it },
                    placeholder = { Text(strings.aiPlaceholder) },
                    modifier = Modifier.weight(1f).testTag("ai_prompt_input"),
                    maxLines = 3,
                    shape = RoundedCornerShape(24.dp),
                    colors = khutwatiTextFieldColors()
                )
                Spacer(Modifier.width(8.dp))
                IconButton(
                    onClick = {
                        if (input.isNotBlank()) {
                            onSendMessage(input, false)
                            input = ""
                        }
                    },
                    modifier = Modifier.testTag("ai_send_button")
                ) {
                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send", tint = GoldSpecular)
                }
            }
        }
    }
}

@Composable
fun LastTenNightsScreen(
    bundle: DashboardUiBundle,
    strings: AppStrings,
    onOpenQuran: () -> Unit,
    onOpenAdhkar: () -> Unit,
    onBack: () -> Unit
) {
    val isArabic = bundle.localState.language == AppLanguage.AR
    var itikafPlanned by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        KhutwatiHeader(
            title = strings.lastTenNightsTitle,
            subtitle = if (isArabic) "الليالي المباركة 21 - 30 رمضان" else "Nights 21 - 30 • Laylat al-Qadr Focus",
            onBack = onBack
        )

        LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            item {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = EmeraldDeep),
                    border = BorderStroke(1.dp, PremiumGold)
                ) {
                    Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.NightsStay, contentDescription = null, tint = PremiumGold)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = if (isArabic) "دعاء ليلة القدر المأثور" else "Authentic Laylat al-Qadr Dua",
                                color = PremiumGoldLight,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            text = "اللَّهُمَّ إِنَّكَ عَفُوٌّ تُحِبُّ الْعَفْوَ فَاعْفُ عَنِّي",
                            style = MaterialTheme.typography.headlineMedium,
                            color = PureWhite
                        )
                        Text(
                            text = "O Allah, You are Pardoning and You love pardon, so pardon me. (At-Tirmidhi 3513)",
                            style = MaterialTheme.typography.bodyMedium,
                            color = PremiumGoldLight
                        )
                    }
                }
            }

            item {
                Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = if (isArabic) "خطة قيام الليل والتهجد" else "Tahajjud & Worship Intensification",
                            style = MaterialTheme.typography.titleMedium,
                            color = GoldSpecular,
                            fontWeight = FontWeight.Bold
                        )
                        val fajrMinus45 = PrayerTimeCalculator.formatMinutes((bundle.prayerTimes.fajrMinutes - 75).coerceAtLeast(0), isArabic)
                        val fajr = PrayerTimeCalculator.formatMinutes(bundle.prayerTimes.fajrMinutes, isArabic)
                        Text(if (isArabic) "• صلاة التهجد والوتر: $fajrMinus45 — الفجر ($fajr)" else "• Tahajjud & Witr: $fajrMinus45 — Fajr ($fajr)", color = PureWhite)
                        Text(if (isArabic) "• ورد قرآن مضاعف + استغفار بالأسحار" else "• Double Quran target + pre-dawn Istighfar", color = PremiumGoldLight)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(if (isArabic) "تخطيط الاعتكاف" else "I'tikaf Planning Mode", color = PureWhite, fontWeight = FontWeight.Bold)
                            Switch(checked = itikafPlanned, onCheckedChange = { itikafPlanned = it })
                        }
                    }
                }
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    GoldPrimaryButton(text = strings.continueReading, onClick = onOpenQuran, modifier = Modifier.weight(1f))
                    OutlinedButton(
                        onClick = onOpenAdhkar,
                        border = BorderStroke(1.2.dp, PremiumGold),
                        modifier = Modifier.weight(1f).height(52.dp),
                        shape = RoundedCornerShape(26.dp)
                    ) {
                        Text(strings.adhkarTitle, color = GoldSpecular, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun EidModeScreen(
    bundle: DashboardUiBundle,
    strings: AppStrings,
    onBack: () -> Unit
) {
    val isArabic = bundle.localState.language == AppLanguage.AR
    val completedActivities = bundle.schedule.count { it.status == ScheduleStatus.COMPLETED.raw }
    val totalQuran = bundle.localState.quranProgress.totalPagesRead
    val totalCharity = bundle.charityRecords.sumOf { it.amount }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        KhutwatiHeader(title = strings.eidModeTitle, onBack = onBack)
        LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            item {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = EmeraldDeep),
                    border = BorderStroke(2.dp, PremiumGold)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Default.Celebration, contentDescription = null, tint = PremiumGold, modifier = Modifier.size(48.dp))
                        Text(
                            text = if (isArabic) "تقبّل الله طاعاتكم وكل عام وأنتم بخير" else "TaqabbalAllahu Minna Wa Minkum! Eid Mubarak",
                            style = MaterialTheme.typography.headlineMedium,
                            color = PureWhite,
                            fontWeight = FontWeight.Bold
                        )
                        QuickStatusChip(
                            if (isArabic) "شكرًا لإتمام رحلتك الرمضانية معنا" else "Ramadan Accomplishment Summary",
                            PremiumGold
                        )
                    }
                }
            }
            item {
                Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("${strings.completedLabel}: $completedActivities", fontWeight = FontWeight.Bold, color = SuccessGreen)
                        Text("${strings.pagesReadLabel}: $totalQuran", fontWeight = FontWeight.Bold, color = PureWhite)
                        Text("${strings.charityTrackerTitle}: ${"%.2f".format(totalCharity)}", fontWeight = FontWeight.Bold, color = GoldSpecular)
                    }
                }
            }
        }
    }
}

@Composable
fun NotificationsScreen(
    bundle: DashboardUiBundle,
    strings: AppStrings,
    onSaveSettings: (NotificationSettings) -> Unit,
    onTriggerTest: (String, String) -> Boolean,
    onTriggerSalawat: () -> Boolean = { false },
    onTriggerDhikr: () -> Boolean = { false },
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val isArabic = bundle.localState.language == AppLanguage.AR
    var cfg by remember(bundle.localState.notificationSettings) { mutableStateOf(bundle.localState.notificationSettings) }
    var feedback by remember { mutableStateOf<String?>(null) }

    val notifPermLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            val sent = onTriggerTest(
                strings.appName,
                if (isArabic) "تنبيه تجريبي: حان وقت الاستعداد للصلاة وتلاوة وردك" else "Test Reminder: Stay on track with your Ramadan plan!"
            )
            feedback = if (sent) (if (isArabic) "تم إرسال الإشعار التجريبي" else "Test notification sent") else null
        } else {
            feedback = if (isArabic) "يرجى السماح بالإشعارات من إعدادات النظام" else "Notification permission denied"
        }
    }

    EmeraldLuxuryBackdrop {
        Column(modifier = Modifier.fillMaxSize()) {
            LuxuryTopHeader(
                title = if (isArabic) "التنبيهات والجرس" else strings.notificationsTitle,
                subtitle = if (isArabic) "تنبيهات الصلاة والإمساكية والصلاة على النبي ﷺ" else "Prayers, Imsakiya & Salawat Alerts",
                onBack = onBack
            )

            val adhanPlayback by AdhanAudioPlayer.state.collectAsState()
            val sanctuaryCards = listOf(
                Triple(R.drawable.img_bait_al_maqdis, if (isArabic) "بيت المقدس" else "Bait al-Maqdis", if (isArabic) "إشعارات الأذكار والصلوات" else "Adhkar & Prayer Alerts"),
                Triple(R.drawable.img_haram_makki, if (isArabic) "الحرم المكي" else "Al-Haram al-Makki", if (isArabic) "إشعارات الأذان والمواقيت" else "Makkah Adhan Alerts"),
                Triple(R.drawable.img_masjid_nabawi, if (isArabic) "المسجد النبوي" else "Al-Masjid an-Nabawi", if (isArabic) "الصلاة على النبي ﷺ" else "Salawat Reminders ﷺ")
            )

            LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                // Crisp High-Resolution Sanctuary Notification Preview Strip
                item {
                    ThreeDEmeraldCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 20.dp) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = if (isArabic) "صور الإشعارات والتنبيهات الواضحة" else "High-Resolution Notification Visuals",
                                style = MaterialTheme.typography.titleMedium,
                                color = GoldSpecular,
                                fontWeight = FontWeight.ExtraBold
                            )
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                items(sanctuaryCards) { (imgRes, label, desc) ->
                                    Box(
                                        modifier = Modifier
                                            .width(210.dp)
                                            .height(118.dp)
                                            .clip(RoundedCornerShape(16.dp))
                                            .border(1.2.dp, GoldSpecular.copy(alpha = 0.65f), RoundedCornerShape(16.dp))
                                    ) {
                                        Image(
                                            painter = painterResource(imgRes),
                                            contentDescription = label,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                        Box(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .background(
                                                    Brush.verticalGradient(
                                                        listOf(Color.Transparent, Color(0xCC0D1B2A))
                                                    )
                                                )
                                        )
                                        Column(
                                            modifier = Modifier
                                                .align(Alignment.BottomStart)
                                                .padding(10.dp)
                                        ) {
                                            Text(
                                                text = label,
                                                style = MaterialTheme.typography.titleSmall,
                                                color = GoldSpecular,
                                                fontWeight = FontWeight.ExtraBold
                                            )
                                            Text(
                                                text = desc,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = PureWhite,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                item {
                    NotifToggleCard(if (isArabic) "تنبيهات الصلاة والمؤذن" else "Prayer & Muezzin Alerts", cfg.prayersEnabled) {
                        TactileFeedback.playTap(context, cfg.adhanSoundEnabled)
                        cfg = cfg.copy(prayersEnabled = it)
                        onSaveSettings(cfg)
                    }
                }
                item {
                    NotifToggleCard(if (isArabic) "تنبيه الإمساكية والسحور" else "Imsakiya & Suhoor Alert", cfg.suhoorEnabled) {
                        TactileFeedback.playTap(context, cfg.adhanSoundEnabled)
                        cfg = cfg.copy(suhoorEnabled = it)
                        onSaveSettings(cfg)
                    }
                }
                item {
                    NotifToggleCard(if (isArabic) "تنبيه ليلة القدر والأذكار" else "Laylat al-Qadr & Adhkar Alerts", cfg.adhkarEnabled) {
                        TactileFeedback.playTap(context, cfg.adhanSoundEnabled)
                        cfg = cfg.copy(adhkarEnabled = it)
                        onSaveSettings(cfg)
                    }
                }
                item {
                    NotifToggleCard(if (isArabic) "تذكير الصلاة على النبي ﷺ" else "Salawat Reminder ﷺ", cfg.salawatEnabled) {
                        TactileFeedback.playTap(context, cfg.adhanSoundEnabled)
                        cfg = cfg.copy(salawatEnabled = it)
                        onSaveSettings(cfg)
                    }
                }
                item {
                    NotifToggleCard(if (isArabic) "صوت الجرس والتفاعل والاهتزاز" else "Sound Chime & Vibration", cfg.adhanSoundEnabled) {
                        TactileFeedback.playTap(context, it)
                        cfg = cfg.copy(adhanSoundEnabled = it)
                        onSaveSettings(cfg)
                    }
                }
                if (cfg.salawatEnabled) {
                    item {
                        ThreeDEmeraldCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 18.dp) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    text = if (isArabic) "تكرار تذكير الصلاة على النبي ﷺ:" else "Salawat Interval:",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = GoldSpecular,
                                    fontWeight = FontWeight.Bold
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    listOf(1L, 2L, 3L).forEach { hrs ->
                                        FilterChip(
                                            selected = cfg.salawatIntervalHours == hrs,
                                            onClick = {
                                                TactileFeedback.playTap(context, cfg.adhanSoundEnabled)
                                                cfg = cfg.copy(salawatIntervalHours = hrs)
                                                onSaveSettings(cfg)
                                            },
                                            modifier = Modifier.weight(1f).height(48.dp),
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = PremiumGold,
                                                selectedLabelColor = EmeraldMidnight,
                                                labelColor = PureWhite
                                            ),
                                            label = {
                                                Text(
                                                    text = if (isArabic) "كل $hrs س" else "Every ${hrs}h",
                                                    style = MaterialTheme.typography.labelLarge,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                item {
                    ThreeDEmeraldCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 18.dp) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = if (isArabic) "مستوى صوت الأزرار والنغمة الرسمية" else "Official UI & Button Sound Volume",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = GoldSpecular,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = "${(cfg.uiSoundVolume * 100).toInt()}%",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = PureWhite,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                            Slider(
                                value = cfg.uiSoundVolume,
                                onValueChange = { vol ->
                                    TactileFeedback.uiVolumeScale = vol
                                    cfg = cfg.copy(uiSoundVolume = vol)
                                },
                                onValueChangeFinished = {
                                    onSaveSettings(cfg)
                                    TactileFeedback.playTap(context, cfg.adhanSoundEnabled)
                                },
                                valueRange = 0f..1f,
                                colors = SliderDefaults.colors(
                                    thumbColor = GoldSpecular,
                                    activeTrackColor = GoldSpecular,
                                    inactiveTrackColor = PureWhite.copy(alpha = 0.25f)
                                )
                            )
                            Text(
                                text = if (isArabic) "اختر صوت المؤذن (الحرم المكي):" else "Select Al-Haram al-Makki Voice:",
                                style = MaterialTheme.typography.titleSmall,
                                color = GoldSpecular,
                                fontWeight = FontWeight.Bold
                            )
                            MuezzinCatalog.voices.forEach { voice ->
                                val selected = cfg.selectedMuezzinId == voice.id
                                val isPlayingThis = adhanPlayback.isPlaying && adhanPlayback.playingMuezzinId == voice.id
                                Surface(
                                    onClick = {
                                        TactileFeedback.playTap(context, cfg.adhanSoundEnabled)
                                        cfg = cfg.copy(selectedMuezzinId = voice.id)
                                        onSaveSettings(cfg)
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (selected) EmeraldDeep.copy(alpha = 0.85f) else EmeraldMidnight.copy(alpha = 0.45f),
                                    border = BorderStroke(1.dp, if (selected) GoldSpecular else PureWhite.copy(alpha = 0.25f)),
                                    modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = if (isArabic) voice.nameAr else voice.nameEn,
                                                style = MaterialTheme.typography.labelLarge,
                                                color = if (selected) GoldSpecular else PureWhite,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                text = if (isArabic) voice.subtitleAr else voice.subtitleEn,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = PremiumGoldLight
                                            )
                                        }
                                        IconButton(
                                            onClick = { AdhanAudioPlayer.toggle(context, voice.id) },
                                            modifier = Modifier.minimumInteractiveComponentSize()
                                        ) {
                                            Icon(
                                                imageVector = if (isPlayingThis) Icons.Default.Stop else Icons.Default.PlayArrow,
                                                contentDescription = null,
                                                tint = GoldSpecular
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                item {
                    ThreeDEmeraldCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 18.dp) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = "${if (isArabic) "التنبيه قبل الصلاة بـ" else "Lead Time"}: ${cfg.leadMinutes} ${if (isArabic) "دقيقة" else "min"}",
                                style = MaterialTheme.typography.titleMedium,
                                color = PureWhite,
                                fontWeight = FontWeight.Bold
                            )
                            Slider(
                                value = cfg.leadMinutes.toFloat(),
                                onValueChange = { cfg = cfg.copy(leadMinutes = it.toLong()) },
                                onValueChangeFinished = { onSaveSettings(cfg) },
                                valueRange = 0f..60f
                            )
                        }
                    }
                }

                item {
                    fun ensurePermissionAndRun(action: () -> Boolean, successMsgAr: String, successMsgEn: String) {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
                            if (!granted) {
                                notifPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                return
                            }
                        }
                        val ok = action()
                        feedback = if (ok) (if (isArabic) successMsgAr else successMsgEn) else (if (isArabic) "يرجى تفعيل الإشعارات" else "Please allow notifications")
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        ThreeDGoldPillButton(
                            text = if (isArabic) "حفظ الإعدادات واختبار الجرس ✓" else "Save & Test Muezzin Bell ✓",
                            icon = Icons.Default.NotificationsActive,
                            onClick = {
                                onSaveSettings(cfg)
                                ensurePermissionAndRun(
                                    {
                                        onTriggerTest(
                                            if (isArabic) "تنبيه المؤذن — ${bundle.localState.profile.city}" else "Muezzin Alert — ${bundle.localState.prayerSettings.cityName}",
                                            if (isArabic) "حان موعد الاستعداد للصلاة (${bundle.countdown.nextPrayerNameAr} ${bundle.countdown.nextPrayerTimeAr})" else "Next Prayer: ${bundle.countdown.nextPrayerNameEn} at ${bundle.countdown.nextPrayerTimeEn}"
                                        )
                                    },
                                    "تم حفظ الإعدادات وإرسال إشعار المؤذن",
                                    "Settings saved & Muezzin alert sent!"
                                )
                            },
                            modifier = Modifier.fillMaxWidth().testTag("test_notification_button")
                        )

                        ThreeDEmeraldCard(
                            onClick = {
                                ensurePermissionAndRun(
                                    onTriggerSalawat,
                                    "تم إرسال تذكير الصلاة على النبي ﷺ",
                                    "Salawat reminder sent!"
                                )
                            },
                            modifier = Modifier.fillMaxWidth(),
                            cornerRadius = 18.dp
                        ) {
                            Text(
                                text = if (isArabic) "إرسال تذكير الصلاة على النبي ﷺ الآن" else "Send Salawat Reminder ﷺ Now",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = GoldSpecular,
                                modifier = Modifier.padding(16.dp)
                            )
                        }

                        ThreeDEmeraldCard(
                            onClick = {
                                ensurePermissionAndRun(
                                    onTriggerDhikr,
                                    "تم إرسال إشعار الأذكار",
                                    "Adhkar notification sent!"
                                )
                            },
                            modifier = Modifier.fillMaxWidth(),
                            cornerRadius = 18.dp
                        ) {
                            Text(
                                text = if (isArabic) "إرسال تذكير الأذكار الآن" else "Send Adhkar Reminder Now",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = PureWhite,
                                modifier = Modifier.padding(16.dp)
                            )
                        }

                        if (feedback != null) {
                            Text(feedback!!, color = GoldSpecular, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun NotifToggleCard(title: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    ThreeDParchmentCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 18.dp) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = DarkText,
                modifier = Modifier.weight(1f).padding(end = 8.dp)
            )
            Switch(
                checked = checked,
                onCheckedChange = onChange,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = PureWhite,
                    checkedTrackColor = ToggleGreenTrack
                )
            )
        }
    }
}
