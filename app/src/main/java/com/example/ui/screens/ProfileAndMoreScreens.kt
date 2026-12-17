package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Celebration
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PrivacyTip
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.VolunteerActivism
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.domain.model.AppLanguage
import com.example.localization.AppStrings
import com.example.ui.DashboardUiBundle
import com.example.ui.components.KhutwatiHeader
import android.content.Intent
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Grain
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.SwitchDefaults
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.foundation.border
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import com.example.domain.model.NotificationSettings
import com.example.domain.services.TactileFeedback
import com.example.ui.components.EmeraldLuxuryBackdrop
import com.example.ui.components.LuxuryTopHeader
import com.example.ui.components.ParchmentInfoRow
import com.example.ui.components.QuickStatusChip
import com.example.ui.components.SponsoredAdCard
import com.example.ui.components.ThreeDEmeraldCard
import com.example.ui.components.ThreeDGoldPillButton
import com.example.ui.components.ThreeDParchmentCard
import com.example.ui.theme.DarkText
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldMidnight
import com.example.ui.theme.EmeraldSecondary
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.GoldSpecular
import com.example.ui.theme.PremiumGold
import com.example.ui.theme.PremiumGoldDark
import com.example.ui.theme.PremiumGoldLight
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SapphireAbyss
import com.example.ui.theme.SapphireDeep
import com.example.ui.theme.SapphireRoyal
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.ToggleGreenTrack

private data class MoreMenuEntry(
    val title: String,
    val description: String,
    val icon: ImageVector,
    val route: String
)

private data class MoreMenuCategory(
    val number: String,
    val title: String,
    val items: List<MoreMenuEntry>
)

@Composable
fun MoreHubScreen(
    bundle: DashboardUiBundle,
    strings: AppStrings,
    onNavigate: (String) -> Unit,
    onGoHome: () -> Unit = { onNavigate("home") }
) {
    val isArabic = bundle.localState.language == AppLanguage.AR

    val categories = listOf(
        MoreMenuCategory(
            number = if (isArabic) "١" else "1",
            title = if (isArabic) "العبادات والمؤذن والتنبيهات" else "Worship, Muezzin & Alerts",
            items = listOf(
                MoreMenuEntry(
                    title = if (isArabic) "القبلة التفاعلية 3D" else "3D Qibla Compass",
                    description = if (isArabic) "تحديد اتجاه الكعبة المشرفة بالبوصلة الحية" else "Live interactive 3D Qibla bearing compass",
                    icon = Icons.Default.Explore,
                    route = "qibla"
                ),
                MoreMenuEntry(
                    title = if (isArabic) "السبحة الإلكترونية 3D" else "3D Electronic Tasbeeh",
                    description = if (isArabic) "مسبحة خرز ذهبية تفاعلية بالاهتزاز والصوت" else "Interactive 3D rosary beads with sound & vibration",
                    icon = Icons.Default.Grain,
                    route = "tasbeeh"
                ),
                MoreMenuEntry(
                    title = if (isArabic) "التقويم الهجري ومراحل القمر" else "Hijri & Moon Phases",
                    description = if (isArabic) "مراحل القمر والهلال وليلة القدر" else "Crescent illumination phases & Laylat al-Qadr",
                    icon = Icons.Default.NightsStay,
                    route = "hijri_calendar"
                ),
                MoreMenuEntry(
                    title = if (isArabic) "المؤذن ومواقيت الصلاة" else "Muezzin & Prayer Times",
                    description = if (isArabic) "مواقيت الصلوات الخمس وصوت المؤذن واختيار المدينة أو GPS" else "Accurate 5 prayers, Muezzin bell & city/GPS selector",
                    icon = Icons.Default.Mosque,
                    route = "prayer_times"
                ),
                MoreMenuEntry(
                    title = if (isArabic) "التنبيهات والجرس والصلاة على النبي ﷺ" else "Notifications, Bell & Salawat ﷺ",
                    description = if (isArabic) "تفعيل جرس التنبيهات والصلوات والأذكار والصلاة على النبي ﷺ" else "Enable prayer alerts, chime bell, Adhkar & Salawat reminders",
                    icon = Icons.Default.Notifications,
                    route = "notifications"
                ),
                MoreMenuEntry(
                    title = strings.lastTenNightsTitle,
                    description = if (isArabic) "جدول مكثف لليالي الوتر والقيام وليلة القدر" else "Focused worship guide for odd nights & Laylat al-Qadr",
                    icon = Icons.Default.NightsStay,
                    route = "last_ten_nights"
                ),
                MoreMenuEntry(
                    title = strings.eidModeTitle,
                    description = if (isArabic) "سنن وتكبيرات عيد الفطر وزكاة الفطر" else "Eid al-Fitr Sunnah checklist, Takbeerat & Zakat al-Fitr",
                    icon = Icons.Default.Celebration,
                    route = "eid_mode"
                )
            )
        ),
        MoreMenuCategory(
            number = if (isArabic) "٢" else "2",
            title = if (isArabic) "التخطيط والإحصائيات والمهام" else "Planning, Stats & Tasks",
            items = listOf(
                MoreMenuEntry(
                    title = strings.statisticsTitle,
                    description = if (isArabic) "تقارير الإنجاز الأسبوعي والشهري وتقدم الختمة" else "Weekly & monthly progress charts and Khatma stats",
                    icon = Icons.Default.BarChart,
                    route = "progress"
                ),
                MoreMenuEntry(
                    title = strings.monthlyCalendarTitle,
                    description = if (isArabic) "عرض أيام الشهر الثلاثين وضبط بداية الهلال" else "Browse all 30 days and adjust moon-sighting offset",
                    icon = Icons.Default.CalendarMonth,
                    route = "calendar"
                ),
                MoreMenuEntry(
                    title = strings.taskManagerTitle,
                    description = if (isArabic) "إضافة ومتابعة مهامك اليومية بسهولة" else "Add, edit, and complete your daily personal tasks",
                    icon = Icons.Default.Checklist,
                    route = "tasks"
                ),
                MoreMenuEntry(
                    title = strings.challengesTitle,
                    description = if (isArabic) "تحديات رمضانية يومية وأوسمة تحفيزية" else "Daily Ramadan challenges and progress achievements",
                    icon = Icons.Default.EmojiEvents,
                    route = "challenges"
                ),
                MoreMenuEntry(
                    title = strings.aiAssistantTitle,
                    description = if (isArabic) "يرتب يومك ويقترح جداول العبادات بالنت وبدون نت" else "Suggests daily schedules & tips both online and offline",
                    icon = Icons.Default.AutoAwesome,
                    route = "ai_assistant"
                ),
                MoreMenuEntry(
                    title = strings.customizeMyPlan,
                    description = if (isArabic) "تعديل مدينتك وساعات العمل والنوم وهدف الختمة" else "Edit your city, work/sleep routine & Khatma goal",
                    icon = Icons.Default.Tune,
                    route = "onboarding"
                )
            )
        ),
        MoreMenuCategory(
            number = if (isArabic) "٣" else "3",
            title = if (isArabic) "رمضان اليومي والإعدادات" else "Daily Life & Settings",
            items = listOf(
                MoreMenuEntry(
                    title = "${strings.mealPlannerTitle} & ${strings.shoppingListTitle}",
                    description = if (isArabic) "تنظيم وجبات السحور والإفطار وقائمة المشتريات" else "Plan daily Suhoor/Iftar meals and shopping items",
                    icon = Icons.Default.Restaurant,
                    route = "meals"
                ),
                MoreMenuEntry(
                    title = strings.sleepManagerTitle,
                    description = if (isArabic) "ضبط ساعات النوم والقيلولة دون تعارض مع الفجر" else "Balance sleep & naps without overlapping Fajr",
                    icon = Icons.Default.Bedtime,
                    route = "sleep"
                ),
                MoreMenuEntry(
                    title = "${strings.zakatCalculatorTitle} & ${strings.charityTrackerTitle}",
                    description = if (isArabic) "حساب الزكاة الواجبة وتسجيل صدقاتك اليومية" else "Calculate Zakat easily and log daily charity",
                    icon = Icons.Default.VolunteerActivism,
                    route = "zakat"
                ),
                MoreMenuEntry(
                    title = strings.settingsTitle,
                    description = if (isArabic) "تغيير اللغة (عربي / إنجليزي) والوضع الليلي" else "Switch language (Arabic / English) and Dark Mode",
                    icon = Icons.Default.Settings,
                    route = "settings"
                ),
                MoreMenuEntry(
                    title = if (isArabic) "الملف الشخصي والنسخ الاحتياطي" else "Profile & Local Backup",
                    description = if (isArabic) "عرض بياناتك وتصدير نسخة احتياطية أو حذفها" else "View profile, export JSON backup, or clear data",
                    icon = Icons.Default.Person,
                    route = "profile"
                ),
                MoreMenuEntry(
                    title = strings.helpSupportTitle,
                    description = if (isArabic) "شرح مبسط لكيفية استخدام كل أقسام التطبيق" else "Simple guide and FAQs for every feature",
                    icon = Icons.AutoMirrored.Filled.HelpOutline,
                    route = "help"
                )
            )
        )
    )

    EmeraldLuxuryBackdrop {
        Column(modifier = Modifier.fillMaxSize()) {
            LuxuryTopHeader(
                title = if (isArabic) "المزيد" else "More",
                subtitle = if (isArabic) {
                    if (bundle.isOnline) "كل الأدوات مرتبة وواضحة • متصل" else "كل الأدوات مرتبة وواضحة • بدون نت"
                } else {
                    if (bundle.isOnline) "Every tool organized • Online" else "Every tool organized • Offline Ready"
                },
                trailingAction = {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = SapphireDeep,
                        border = BorderStroke(1.2.dp, PremiumGold),
                        modifier = Modifier.size(40.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.GridView, contentDescription = null, tint = GoldSpecular, modifier = Modifier.size(22.dp))
                        }
                    }
                }
            )

            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                categories.forEach { category ->
                    item {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 8.dp, bottom = 2.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Surface(
                                    shape = CircleShape,
                                    color = EmeraldDeep,
                                    border = BorderStroke(1.5.dp, PremiumGold),
                                    modifier = Modifier.size(34.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = category.number,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = GoldSpecular,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                                Spacer(Modifier.width(12.dp))
                                Text(
                                    text = category.title,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = GoldSpecular,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Spacer(Modifier.height(8.dp))
                            HorizontalDivider(color = PremiumGold.copy(alpha = 0.35f))
                        }
                    }

                    items(category.items) { entry ->
                        ThreeDEmeraldCard(
                            onClick = { onNavigate(entry.route) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("more_menu_${entry.route}"),
                            cornerRadius = 20.dp
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(EmeraldMidnight),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = entry.icon,
                                        contentDescription = entry.title,
                                        tint = GoldSpecular,
                                        modifier = Modifier.size(26.dp)
                                    )
                                }
                                Spacer(Modifier.width(14.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = entry.title,
                                        style = MaterialTheme.typography.titleLarge,
                                        color = PureWhite,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(Modifier.height(2.dp))
                                    Text(
                                        text = entry.description,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = PremiumGoldLight,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Spacer(Modifier.width(8.dp))
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                    contentDescription = null,
                                    tint = GoldSpecular,
                                    modifier = Modifier.size(26.dp)
                                )
                            }
                        }
                    }
                }

                item {
                    SponsoredAdCard(
                        placementKey = "more_hub_footer",
                        isOnline = bundle.isOnline,
                        isArabic = isArabic,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }

                item {
                    ThreeDGoldPillButton(
                        text = if (isArabic) "العودة للرئيسية" else "Back to Home",
                        icon = Icons.Default.Home,
                        onClick = onGoHome,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp, bottom = 10.dp)
                            .testTag("more_back_home_btn")
                    )
                }
            }
        }
    }
}

// =========================================================================
// SCREEN 10 — حسابي (Account & Quick Personal Hub — No Google Login!)
// =========================================================================
@Composable
fun ProfileScreen(
    bundle: DashboardUiBundle,
    strings: AppStrings,
    exportJson: String?,
    onExportData: () -> Unit,
    onDismissExport: () -> Unit,
    onDeleteAllData: () -> Unit,
    onOpenSettings: () -> Unit,
    onNavigate: (String) -> Unit = {},
    onBack: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val isArabic = bundle.localState.language == AppLanguage.AR
    var showDeleteConfirm by remember { mutableStateOf(false) }

    EmeraldLuxuryBackdrop {
        Column(modifier = Modifier.fillMaxSize()) {
            LuxuryTopHeader(
                title = if (isArabic) "حسابي" else "My Account",
                subtitle = if (isArabic) "تخزين محلي آمن بدون تسجيل دخول" else "Private Local Profile • No Login",
                onBack = onBack
            )

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Avatar & Greeting Header matching Screen 10
                item {
                    ThreeDEmeraldCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 24.dp) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = EmeraldMidnight,
                                border = BorderStroke(2.5.dp, GoldSpecular),
                                modifier = Modifier.size(86.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.Person,
                                        contentDescription = null,
                                        tint = GoldSpecular,
                                        modifier = Modifier.size(48.dp)
                                    )
                                }
                            }
                            Text(
                                text = bundle.localState.profile.displayName.ifBlank { if (isArabic) "مستخدم كريم" else "Ramadan Guest" },
                                style = MaterialTheme.typography.headlineMedium,
                                color = GoldSpecular,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                text = if (isArabic) "أهلاً وسهلاً بك • ${bundle.localState.profile.city}" else "Welcome • ${bundle.localState.prayerSettings.cityName}",
                                style = MaterialTheme.typography.titleMedium,
                                color = PureWhite
                            )
                        }
                    }
                }

                // Warm Parchment Gold Menu Rows matching Screen 10!
                item {
                    ParchmentInfoRow(
                        title = if (isArabic) "مفضلتي (الأذكار والعلامات)" else "My Favorites & Bookmarks",
                        icon = Icons.Default.Star,
                        trailingIcon = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        onClick = { onNavigate("adhkar") }
                    )
                }
                item {
                    ParchmentInfoRow(
                        title = if (isArabic) "سجل القراءة والختمة (${bundle.localState.quranProgress.totalPagesRead} ص)" else "Reading Log & Khatma Stats",
                        icon = Icons.Default.MenuBook,
                        trailingIcon = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        onClick = { onNavigate("progress") }
                    )
                }
                item {
                    ParchmentInfoRow(
                        title = if (isArabic) "تعديل خطتي وموقعي" else "Customize Plan & Location",
                        icon = Icons.Default.Tune,
                        trailingIcon = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        onClick = { onNavigate("onboarding") }
                    )
                }
                item {
                    ParchmentInfoRow(
                        title = if (isArabic) "مشاركة التطبيق" else "Share App",
                        icon = Icons.Default.Share,
                        trailingIcon = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        onClick = {
                            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(
                                    Intent.EXTRA_TEXT,
                                    if (isArabic) "تطبيق خُطَّتي الرمضانية — القرآن الكريم، مواقيت الصلاة، القبلة، الأذكار والسبحة بدون نت وبواجهة سهلة."
                                    else "Khutwati Ramadan — Holy Quran, Prayer Times, Qibla, Adhkar & Tasbeeh offline-ready."
                                )
                            }
                            context.startActivity(Intent.createChooser(shareIntent, if (isArabic) "مشاركة التطبيق" else "Share App"))
                        }
                    )
                }
                item {
                    ParchmentInfoRow(
                        title = if (isArabic) "الخصوصية وحول التطبيق" else "Privacy & About App",
                        icon = Icons.Default.Info,
                        trailingIcon = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        onClick = { onNavigate("privacy") }
                    )
                }
                item {
                    ParchmentInfoRow(
                        title = strings.helpSupportTitle,
                        icon = Icons.AutoMirrored.Filled.HelpOutline,
                        trailingIcon = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        onClick = { onNavigate("help") }
                    )
                }
                item {
                    ParchmentInfoRow(
                        title = if (isArabic) "تصدير نسخة احتياطية (JSON)" else "Export Local Backup (JSON)",
                        icon = Icons.Default.Download,
                        trailingIcon = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        onClick = onExportData
                    )
                }

                item {
                    ThreeDGoldPillButton(
                        text = if (isArabic) "حذف البيانات المحلية وإعادة التعيين" else "Reset & Clear Local Data",
                        icon = Icons.Default.DeleteForever,
                        onClick = { showDeleteConfirm = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("delete_all_data_button")
                    )
                }
            }
        }
    }

    if (exportJson != null) {
        AlertDialog(
            onDismissRequest = onDismissExport,
            title = { Text(if (isArabic) "بياناتك المصدّرة" else "Exported User Data") },
            text = { Text(exportJson, style = MaterialTheme.typography.bodySmall) },
            confirmButton = { Button(onClick = onDismissExport) { Text(strings.confirm) } }
        )
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text(if (isArabic) "تأكيد الحذف" else "Confirm Deletion") },
            text = { Text(if (isArabic) "سيتم حذف جميع بياناتك وسجلاتك المحفوظة على هذا الجهاز." else "This permanently erases your local Ramadan records on this device.") },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteConfirm = false
                        onDeleteAllData()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ErrorRed)
                ) { Text(strings.delete) }
            },
            dismissButton = { TextButton(onClick = { showDeleteConfirm = false }) { Text(strings.cancel) } }
        )
    }
}

// =========================================================================
// SCREEN 09 — الإعدادات والتنبيهات (Settings & Alerts — Stacked Pearl Pills)
// =========================================================================
@Composable
fun SettingsScreen(
    bundle: DashboardUiBundle,
    strings: AppStrings,
    onSelectLanguage: (AppLanguage) -> Unit,
    onToggleDarkMode: (Boolean) -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenPrayerTimes: () -> Unit = {},
    onOpenPrivacy: () -> Unit,
    onOpenHelp: () -> Unit,
    onSaveNotificationSettings: (NotificationSettings) -> Unit = {},
    onBack: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val currentLang = bundle.localState.language
    val isArabic = currentLang == AppLanguage.AR
    val notif = bundle.localState.notificationSettings

    val notificationsEnabled = notif.prayersEnabled || notif.adhkarEnabled || notif.salawatEnabled
    val soundEnabled = notif.adhanSoundEnabled

    EmeraldLuxuryBackdrop {
        Box(modifier = Modifier.fillMaxSize()) {
            Column(modifier = Modifier.fillMaxSize()) {
                LuxuryTopHeader(
                    title = if (isArabic) "الإعدادات" else strings.settingsTitle,
                    subtitle = if (isArabic) "التنبيهات والصوت واللغة والمظهر" else "Alerts, Sound, Language & Theme",
                    onBack = onBack,
                    trailingAction = {
                        Surface(
                            shape = CircleShape,
                            color = SapphireDeep,
                            border = BorderStroke(1.3.dp, GoldSpecular),
                            modifier = Modifier.size(42.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Default.Settings, contentDescription = null, tint = GoldSpecular, modifier = Modifier.size(22.dp))
                            }
                        }
                    }
                )

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(11.dp)
                ) {
                    // 1. التنبيهات والإشعارات (Pearl-cream pill + green switch; click row -> full notifications)
                    item {
                        ThreeDParchmentCard(
                            onClick = onOpenNotifications,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("settings_notifications_row"),
                            cornerRadius = 24.dp
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(CircleShape)
                                            .background(SapphireDeep)
                                            .border(1.dp, PremiumGold, CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Default.Notifications, contentDescription = null, tint = GoldSpecular, modifier = Modifier.size(22.dp))
                                    }
                                    Spacer(Modifier.width(12.dp))
                                    Text(
                                        text = if (isArabic) "التنبيهات والإشعارات" else "Notifications & Alerts",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = DarkText,
                                        fontWeight = FontWeight.ExtraBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Switch(
                                    checked = notificationsEnabled,
                                    onCheckedChange = { checked ->
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        TactileFeedback.playTap(context, soundEnabled)
                                        onSaveNotificationSettings(
                                            notif.copy(
                                                prayersEnabled = checked,
                                                suhoorEnabled = checked,
                                                adhkarEnabled = checked,
                                                salawatEnabled = checked
                                            )
                                        )
                                    },
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = PureWhite,
                                        checkedTrackColor = ToggleGreenTrack,
                                        uncheckedThumbColor = PureWhite,
                                        uncheckedTrackColor = SapphireRoyal.copy(alpha = 0.5f)
                                    )
                                )
                            }
                        }
                    }

                    // 2. صوت التطبيق والاهتزاز (Pearl-cream pill + green switch)
                    item {
                        ThreeDParchmentCard(
                            onClick = {
                                val next = !soundEnabled
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                TactileFeedback.playTap(context, next)
                                onSaveNotificationSettings(notif.copy(adhanSoundEnabled = next))
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("settings_sound_row"),
                            cornerRadius = 24.dp
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(CircleShape)
                                            .background(SapphireDeep)
                                            .border(1.dp, PremiumGold, CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Default.VolumeUp, contentDescription = null, tint = GoldSpecular, modifier = Modifier.size(22.dp))
                                    }
                                    Spacer(Modifier.width(12.dp))
                                    Text(
                                        text = if (isArabic) "صوت التطبيق" else "App Sound & Chimes",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = DarkText,
                                        fontWeight = FontWeight.ExtraBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Switch(
                                    checked = soundEnabled,
                                    onCheckedChange = { checked ->
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        TactileFeedback.playTap(context, checked)
                                        onSaveNotificationSettings(notif.copy(adhanSoundEnabled = checked))
                                    },
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = PureWhite,
                                        checkedTrackColor = ToggleGreenTrack,
                                        uncheckedThumbColor = PureWhite,
                                        uncheckedTrackColor = SapphireRoyal.copy(alpha = 0.5f)
                                    )
                                )
                            }
                        }
                    }

                    // 3. اللغة (< العربية / English >)
                    item {
                        ThreeDParchmentCard(
                            onClick = {
                                val nextLang = if (isArabic) AppLanguage.EN else AppLanguage.AR
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                TactileFeedback.playTap(context, soundEnabled)
                                onSelectLanguage(nextLang)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("settings_language_row"),
                            cornerRadius = 24.dp
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(CircleShape)
                                            .background(SapphireDeep)
                                            .border(1.dp, PremiumGold, CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Default.Language, contentDescription = null, tint = GoldSpecular, modifier = Modifier.size(22.dp))
                                    }
                                    Spacer(Modifier.width(12.dp))
                                    Text(
                                        text = if (isArabic) "اللغة" else "Language",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = DarkText,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = SapphireDeep,
                                    border = BorderStroke(1.dp, PremiumGold)
                                ) {
                                    Text(
                                        text = if (isArabic) "< العربية" else "< English",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = GoldSpecular,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                                    )
                                }
                            }
                        }
                    }

                    // 4. المظهر (الوضع الليلي / نهاري)
                    item {
                        ThreeDParchmentCard(
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                TactileFeedback.playTap(context, soundEnabled)
                                onToggleDarkMode(!bundle.localState.darkMode)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("settings_theme_row"),
                            cornerRadius = 24.dp
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(CircleShape)
                                            .background(SapphireDeep)
                                            .border(1.dp, PremiumGold, CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Default.DarkMode, contentDescription = null, tint = GoldSpecular, modifier = Modifier.size(22.dp))
                                    }
                                    Spacer(Modifier.width(12.dp))
                                    Text(
                                        text = if (isArabic) "المظهر" else "Appearance",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = DarkText,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = SapphireDeep,
                                    border = BorderStroke(1.dp, PremiumGold)
                                ) {
                                    Text(
                                        text = if (bundle.localState.darkMode) {
                                            if (isArabic) "الوضع الليلي" else "Night Mode"
                                        } else {
                                            if (isArabic) "ملكي فاتح" else "Royal Light"
                                        },
                                        style = MaterialTheme.typography.titleSmall,
                                        color = GoldSpecular,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                                    )
                                }
                            }
                        }
                    }

                    // 5. الموقع الجغرافي
                    item {
                        ParchmentInfoRow(
                            title = if (isArabic) "الموقع الجغرافي (${bundle.localState.profile.city})" else "Location (${bundle.localState.prayerSettings.cityName})",
                            icon = Icons.Default.LocationOn,
                            trailingIcon = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            onClick = onOpenPrayerTimes
                        )
                    }

                    // 6. مشاركة التطبيق
                    item {
                        ParchmentInfoRow(
                            title = if (isArabic) "مشاركة التطبيق" else "Share App",
                            icon = Icons.Default.Share,
                            trailingIcon = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            onClick = {
                                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(
                                        Intent.EXTRA_TEXT,
                                        if (isArabic) "تطبيق خُطَّتي الرمضانية — القرآن الكريم، مواقيت الصلاة، القبلة، الأذكار والسبحة بدون نت."
                                        else "Khutwati Ramadan — Holy Quran, Prayer Times, Qibla, Adhkar & Tasbeeh."
                                    )
                                }
                                context.startActivity(Intent.createChooser(shareIntent, if (isArabic) "مشاركة التطبيق" else "Share App"))
                            }
                        )
                    }

                    // 7. حول التطبيق والخصوصية
                    item {
                        ParchmentInfoRow(
                            title = if (isArabic) "حول التطبيق والخصوصية" else strings.privacyTitle,
                            icon = Icons.Default.Info,
                            trailingIcon = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            onClick = onOpenPrivacy
                        )
                    }

                    // 8. المساعدة والدعم
                    item {
                        ParchmentInfoRow(
                            title = strings.helpSupportTitle,
                            icon = Icons.AutoMirrored.Filled.HelpOutline,
                            trailingIcon = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            onClick = onOpenHelp
                        )
                    }

                    // 9. حفظ التغييرات / إعدادات التنبيهات الكاملة
                    item {
                        Spacer(Modifier.height(4.dp))
                        ThreeDGoldPillButton(
                            text = if (isArabic) "حفظ التغييرات" else "Save Changes",
                            icon = Icons.Default.Check,
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                TactileFeedback.playMilestoneChime(context, soundEnabled)
                                onSaveNotificationSettings(notif)
                                scope.launch {
                                    snackbarHostState.showSnackbar(
                                        if (isArabic) "تم حفظ جميع التغييرات وتحديث التنبيهات" else "All settings & alerts saved"
                                    )
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("settings_save_btn")
                        )
                        Spacer(Modifier.height(8.dp))
                    }
                }
            }

            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(16.dp)
            )
        }
    }
}

@Composable
fun PrivacyScreen(isArabic: Boolean, strings: AppStrings, onBack: () -> Unit) {
    EmeraldLuxuryBackdrop {
        Column(modifier = Modifier.fillMaxSize()) {
            LuxuryTopHeader(
                title = strings.privacyTitle,
                subtitle = if (isArabic) "خُطَّتي الرمضانية • بدون تسجيل دخول" else "Khutwati Ramadan • Private & Offline",
                onBack = onBack
            )
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    ThreeDEmeraldCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 22.dp) {
                        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(
                                text = if (isArabic) "بياناتك محمية ومملوكة لك بالكامل" else "Your Data Is Private and Owned by You",
                                style = MaterialTheme.typography.titleLarge,
                                color = GoldSpecular,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                text = if (isArabic)
                                    "• جميع بيانات خطتك وصلواتك وتقدمك في القرآن تُحفظ محلياً بالكامل على جهازك دون الحاجة لأي حساب أو تسجيل دخول.\n• التطبيق يعمل بشكل كامل بدون إنترنت، ويعرض محتوى دعائياً متوازناً فقط عند توفر الاتصال لدعم التطوير.\n• يمكنك تصدير نسخة JSON أو حذف كافة بياناتك في أي وقت من شاشة حسابي."
                                else
                                    "• Your Ramadan schedule, prayers, tasks, and Quran progress are stored privately on your device with no account or sign-in required.\n• The app works completely offline and only displays balanced ad banners when connected.\n• You can export a JSON backup or erase all local records anytime from Account.",
                                style = MaterialTheme.typography.bodyLarge,
                                color = PureWhite
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun HelpSupportScreen(isArabic: Boolean, strings: AppStrings, onBack: () -> Unit) {
    EmeraldLuxuryBackdrop {
        Column(modifier = Modifier.fillMaxSize()) {
            LuxuryTopHeader(
                title = strings.helpSupportTitle,
                subtitle = if (isArabic) "دليل استخدام مبسط وسريع" else "Quick & Easy App Guide",
                onBack = onBack
            )
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    ThreeDParchmentCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 22.dp) {
                        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(
                                text = if (isArabic) "الأسئلة الشائعة والإرشادات" else "Frequently Asked Questions",
                                style = MaterialTheme.typography.titleLarge,
                                color = DarkText,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                text = if (isArabic)
                                    "1. كيف أغيّر مدينتي أو طريقة حساب الصلاة؟ افتح مواقيت الصلاة واضغط GPS أو اختر مدينتك.\n2. كيف أسمع التنبيهات والصلاة على النبي ﷺ؟ فعّل التنبيهات وصوت التطبيق من الإعدادات واضغط الجرس الذهبي في الأعلى.\n3. كيف أقرأ المصحف الشريف؟ افتح القرآن الكريم واختر (قراءة القرآن) لتصفح 604 صفحة حقيقية بدون نت."
                                else
                                    "1. How do I update prayer times? Open Prayer Times and tap GPS or pick your city preset.\n2. How do alerts and Salawat chimes work? Enable Alerts & App Sound in Settings or tap the gold bell icon.\n3. How do I read the full Mushaf? Open Holy Quran and tap Read Quran to browse all 604 pages offline.",
                                style = MaterialTheme.typography.bodyLarge,
                                color = DarkText
                            )
                        }
                    }
                }
            }
        }
    }
}
