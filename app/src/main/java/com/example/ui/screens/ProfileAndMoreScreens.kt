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
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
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
import com.example.domain.services.AdhanAudioPlayer
import com.example.domain.services.MuezzinCatalog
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
            title = if (isArabic) "رمضان اليومي والحساب" else "Daily Life & Profile",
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
            containerColor = MaterialTheme.colorScheme.surface,
            titleContentColor = GoldSpecular,
            textContentColor = PureWhite,
            title = { Text(if (isArabic) "بياناتك المصدّرة" else "Exported User Data", color = GoldSpecular, fontWeight = FontWeight.Bold) },
            text = { Text(exportJson, style = MaterialTheme.typography.bodySmall, color = PureWhite) },
            confirmButton = {
                Button(
                    onClick = onDismissExport,
                    colors = ButtonDefaults.buttonColors(containerColor = GoldSpecular, contentColor = EmeraldDeep)
                ) { Text(strings.confirm, fontWeight = FontWeight.Bold) }
            }
        )
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            containerColor = MaterialTheme.colorScheme.surface,
            titleContentColor = GoldSpecular,
            textContentColor = PureWhite,
            title = { Text(if (isArabic) "تأكيد الحذف" else "Confirm Deletion", color = GoldSpecular, fontWeight = FontWeight.Bold) },
            text = { Text(if (isArabic) "سيتم حذف جميع بياناتك وسجلاتك المحفوظة على هذا الجهاز." else "This permanently erases your local Ramadan records on this device.", color = PureWhite) },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteConfirm = false
                        onDeleteAllData()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ErrorRed, contentColor = PureWhite)
                ) { Text(strings.delete, fontWeight = FontWeight.Bold) }
            },
            dismissButton = { TextButton(onClick = { showDeleteConfirm = false }) { Text(strings.cancel, color = GoldSpecular) } }
        )
    }
}

// =========================================================================
// SCREEN 09 — الإعدادات وإعدادات الصلوات (Reference Clean Structured Settings)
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
    onUpdatePrayerSettings: (com.example.domain.model.PrayerSettings) -> Unit = {},
    onUpdateHijriOffset: (Int) -> Unit = {},
    onBack: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val currentLang = bundle.localState.language
    val isArabic = currentLang == AppLanguage.AR
    val notif = bundle.localState.notificationSettings
    val prayerSettings = bundle.localState.prayerSettings
    val soundEnabled = notif.adhanSoundEnabled
    val currentHijri = bundle.countdown.hijriDate
    val hijriDisplay = com.example.domain.services.PrayerTimeCalculator.let { calc ->
        val base = com.example.domain.services.HijriCalendarService.formatHijriDate(currentHijri, isArabic)
        if (prayerSettings.useEasternArabicNumerals) calc.toEasternArabicDigits(base) else base
    }

    var showLanguageDialog by remember { mutableStateOf(false) }
    var showHijriDialog by remember { mutableStateOf(false) }
    var showPreAdhanDialog by remember { mutableStateOf(false) }
    var showSilentAfterDialog by remember { mutableStateOf(false) }
    var showMuezzinDialog by remember { mutableStateOf(false) }
    val adhanPlayback by AdhanAudioPlayer.state.collectAsState()
    val currentMuezzin = remember(notif.selectedMuezzinId) { MuezzinCatalog.byId(notif.selectedMuezzinId) }

    EmeraldLuxuryBackdrop {
        Box(modifier = Modifier.fillMaxSize()) {
            Column(modifier = Modifier.fillMaxSize()) {
                LuxuryTopHeader(
                    title = if (isArabic) "إعدادات" else strings.settingsTitle,
                    subtitle = if (isArabic) "التنبيهات • اللغة • التاريخ الهجري • أوقات الصلاة" else "General & Prayer Times Configuration",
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
                    contentPadding = PaddingValues(bottom = 28.dp)
                ) {
                    // Section 1 Header: إعدادات (General Settings)
                    item {
                        SettingsSectionBanner(
                            title = if (isArabic) "إعدادات" else "General Settings"
                        )
                    }

                    // 1. إختيار اللغة
                    item {
                        ReferencePreferenceRow(
                            title = if (isArabic) "إختيار اللغة" else "Select Language",
                            subtitle = if (isArabic) "العربية" else "English",
                            isDropdown = true,
                            onClick = { showLanguageDialog = true },
                            testTag = "settings_language_row"
                        )
                    }

                    // 2. اختيار الموقع
                    item {
                        ReferencePreferenceRow(
                            title = if (isArabic) "اختيار الموقع" else "Select Location",
                            subtitle = if (isArabic) {
                                "اختيار المدينة من القائمة أو تلقائياً من نظام تحديد المواقع (${bundle.localState.profile.city})"
                            } else {
                                "Choose city from list or auto via GPS (${prayerSettings.cityName})"
                            },
                            isDropdown = false,
                            onClick = onOpenPrayerTimes,
                            testTag = "settings_location_row"
                        )
                    }

                    // 3. ضبط التاريخ الهجري
                    item {
                        ReferencePreferenceRow(
                            title = if (isArabic) "ضبط التاريخ الهجري" else "Adjust Hijri Date",
                            subtitle = hijriDisplay,
                            isDropdown = true,
                            onClick = { showHijriDialog = true },
                            testTag = "settings_hijri_row"
                        )
                    }

                    // 4. التذكير بالأذكار
                    item {
                        ReferencePreferenceRow(
                            title = if (isArabic) "التذكير بالأذكار" else "Adhkar Reminders",
                            subtitle = if (isArabic) {
                                "إعدادات تذكير تلقائي بالأذكار (النوم، الصباح، المساء، والاستيقاظ)"
                            } else {
                                "Automatic Adhkar reminders (Sleep, Morning, Evening, Wake up)"
                            },
                            isDropdown = false,
                            onClick = onOpenNotifications,
                            testTag = "settings_adhkar_reminders_row"
                        )
                    }

                    // 5. التوقيت الصيفي
                    item {
                        ReferenceSwitchRow(
                            title = if (isArabic) "التوقيت الصيفي" else "Daylight Saving Time",
                            subtitle = if (isArabic) "سيتم إضافة ساعة واحدة لأوقات الصلاة" else "Adds 1 hour to calculated prayer times",
                            checked = prayerSettings.daylightSavingTime,
                            onCheckedChange = { enabled ->
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                TactileFeedback.playTap(context, soundEnabled)
                                onUpdatePrayerSettings(prayerSettings.copy(daylightSavingTime = enabled))
                            },
                            testTag = "settings_dst_row"
                        )
                    }

                    // 6. استخدام تنسيق 24 ساعة
                    item {
                        val exampleTime = if (prayerSettings.use24HourFormat) {
                            if (prayerSettings.useEasternArabicNumerals) "١٣:٠٠" else "13:00"
                        } else {
                            if (prayerSettings.useEasternArabicNumerals) "١:٠٠ م" else "1:00 PM"
                        }
                        ReferenceSwitchRow(
                            title = if (isArabic) "استخدام تنسيق 24 ساعة" else "Use 24-Hour Format",
                            subtitle = exampleTime,
                            checked = prayerSettings.use24HourFormat,
                            onCheckedChange = { enabled ->
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                TactileFeedback.playTap(context, soundEnabled)
                                onUpdatePrayerSettings(prayerSettings.copy(use24HourFormat = enabled))
                            },
                            testTag = "settings_24h_row"
                        )
                    }

                    // 7. الأرقام العربية الشرقية
                    item {
                        ReferenceSwitchRow(
                            title = if (isArabic) "الأرقام العربية الشرقية" else "Eastern Arabic Numerals",
                            subtitle = if (prayerSettings.useEasternArabicNumerals) "٠,١,٢,٣,..." else "0,1,2,3,...",
                            checked = prayerSettings.useEasternArabicNumerals,
                            onCheckedChange = { enabled ->
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                TactileFeedback.playTap(context, soundEnabled)
                                onUpdatePrayerSettings(prayerSettings.copy(useEasternArabicNumerals = enabled))
                            },
                            testTag = "settings_eastern_digits_row"
                        )
                    }

                    // Section 2 Header: إعدادات الصلوات (Prayer Settings)
                    item {
                        SettingsSectionBanner(
                            title = if (isArabic) "إعدادات الصلوات" else "Prayer Settings"
                        )
                    }

                    // 8. حساب أوقات الصلوات
                    item {
                        ReferencePreferenceRow(
                            title = if (isArabic) "حساب أوقات الصلوات" else "Prayer Time Calculation",
                            subtitle = if (isArabic) {
                                "طريقة الحساب، المذهب الفقهي، التوقيت الصيفي، ضبط أوقات الصلاة"
                            } else {
                                "Calculation method, Asr madhab, DST, manual adjustments"
                            },
                            isDropdown = false,
                            onClick = onOpenPrayerTimes,
                            testTag = "settings_prayer_calc_row"
                        )
                    }

                    // 9. تفعيل الأذان
                    item {
                        ReferenceSwitchRow(
                            title = if (isArabic) "تفعيل الأذان" else "Enable Adhan",
                            subtitle = if (notif.prayersEnabled) {
                                if (isArabic) "مفعّل للصلوات الخمس" else "Enabled for daily prayers"
                            } else {
                                if (isArabic) "متوقف مؤقتاً" else "Muted"
                            },
                            checked = notif.prayersEnabled,
                            onCheckedChange = { enabled ->
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                TactileFeedback.playTap(context, soundEnabled)
                                onSaveNotificationSettings(notif.copy(prayersEnabled = enabled, suhoorEnabled = enabled))
                            },
                            testTag = "settings_adhan_enable_row"
                        )
                    }

                    // 9b. اختيار صوت المؤذن (الحرم المكي)
                    item {
                        ReferencePreferenceRow(
                            title = if (isArabic) "صوت المؤذن — الحرمين والشيوخ" else "Muezzin Voice — Calm & Clear",
                            subtitle = if (isArabic) "${currentMuezzin.nameAr} (${currentMuezzin.subtitleAr})" else "${currentMuezzin.nameEn} (${currentMuezzin.subtitleEn})",
                            isDropdown = true,
                            onClick = { showMuezzinDialog = true },
                            testTag = "settings_muezzin_row"
                        )
                    }

                    // 10. منبه قبل الأذان
                    item {
                        val preSub = if (notif.preAdhanMinutes <= 0L) {
                            if (isArabic) "إيقاف" else "Off"
                        } else {
                            if (isArabic) "قبل الأذان بـ ${notif.preAdhanMinutes} دقيقة" else "${notif.preAdhanMinutes} min before Adhan"
                        }
                        ReferencePreferenceRow(
                            title = if (isArabic) "منبه قبل الأذان" else "Pre-Adhan Reminder",
                            subtitle = preSub,
                            isDropdown = false,
                            onClick = { showPreAdhanDialog = true },
                            testTag = "settings_pre_adhan_row"
                        )
                    }

                    // 11. وضع الصامت بعد الآذان
                    item {
                        val silentSub = if (notif.silentAfterAdhanMinutes <= 0L) {
                            if (isArabic) "إيقاف" else "Off"
                        } else {
                            if (isArabic) "صامت لمدة ${notif.silentAfterAdhanMinutes} دقيقة بعد الآذان" else "Silent for ${notif.silentAfterAdhanMinutes} min after Adhan"
                        }
                        ReferencePreferenceRow(
                            title = if (isArabic) "وضع الصامت بعد الآذان" else "Silent Mode After Adhan",
                            subtitle = silentSub,
                            isDropdown = false,
                            onClick = { showSilentAfterDialog = true },
                            testTag = "settings_silent_after_row"
                        )
                    }

                    // Section 3 Header: المظهر والتطبيق
                    item {
                        SettingsSectionBanner(
                            title = if (isArabic) "المظهر والصوت والتطبيق" else "Appearance, Sound & App"
                        )
                    }

                    // 12. المظهر (الوضع الليلي)
                    item {
                        ReferenceSwitchRow(
                            title = if (isArabic) "الوضع الليلي / الداكن" else "Night / Dark Mode",
                            subtitle = if (bundle.localState.darkMode) {
                                if (isArabic) "مفعّل (داكن مريح للعين)" else "Enabled (Deep Night Sapphire)"
                            } else {
                                if (isArabic) "الوضع الملكي الواضح" else "Royal Sapphire Mode"
                            },
                            checked = bundle.localState.darkMode,
                            onCheckedChange = { enabled ->
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                TactileFeedback.playTap(context, soundEnabled)
                                onToggleDarkMode(enabled)
                            },
                            testTag = "settings_theme_row"
                        )
                    }

                    // 13. صوت التطبيق والأزرار
                    item {
                        ReferenceSwitchRow(
                            title = if (isArabic) "صوت التطبيق والاهتزاز" else "App Sound & Chimes",
                            subtitle = if (soundEnabled) {
                                if (isArabic) "نغمة هادئة رسمية للقائمة والأزرار" else "Calm formal chimes for menu & buttons"
                            } else {
                                if (isArabic) "صامت" else "Silent"
                            },
                            checked = soundEnabled,
                            onCheckedChange = { enabled ->
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                TactileFeedback.playTap(context, enabled)
                                onSaveNotificationSettings(notif.copy(adhanSoundEnabled = enabled))
                            },
                            testTag = "settings_sound_row"
                        )
                    }

                    // 13b. خفض وضبط مستوى صوت الأزرار والنغمة
                    item {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(SapphireRoyal.copy(alpha = 0.28f))
                                .padding(horizontal = 20.dp, vertical = 10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (isArabic) "مستوى صوت الأزرار والنغمة" else "Button & Menu Sound Level",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = GoldSpecular,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${(notif.uiSoundVolume * 100).toInt()}%",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = PureWhite,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                            Slider(
                                value = notif.uiSoundVolume,
                                onValueChange = { v ->
                                    TactileFeedback.uiVolumeScale = v
                                    onSaveNotificationSettings(notif.copy(uiSoundVolume = v))
                                },
                                valueRange = 0f..1f,
                                colors = SliderDefaults.colors(
                                    thumbColor = GoldSpecular,
                                    activeTrackColor = GoldSpecular,
                                    inactiveTrackColor = PureWhite.copy(alpha = 0.25f)
                                )
                            )
                        }
                        HorizontalDivider(color = androidx.compose.ui.graphics.Color.White.copy(alpha = 0.16f), thickness = 1.dp)
                    }

                    // 14. حول التطبيق والخصوصية
                    item {
                        ReferencePreferenceRow(
                            title = if (isArabic) "حول التطبيق والخصوصية" else strings.privacyTitle,
                            subtitle = if (isArabic) "تطبيق يعمل محلياً دون الحاجة لتسجيل الدخول" else "Offline-first private data",
                            isDropdown = false,
                            onClick = onOpenPrivacy,
                            testTag = "settings_privacy_row"
                        )
                    }

                    // 15. المساعدة والدعم
                    item {
                        ReferencePreferenceRow(
                            title = strings.helpSupportTitle,
                            subtitle = if (isArabic) "الأسئلة الشائعة وطريقة الاستخدام" else "FAQ & Quick Guide",
                            isDropdown = false,
                            onClick = onOpenHelp,
                            testTag = "settings_help_row"
                        )
                    }

                    // Save Button
                    item {
                        Spacer(Modifier.height(14.dp))
                        ThreeDGoldPillButton(
                            text = if (isArabic) "حفظ الإعدادات" else "Save Settings",
                            icon = Icons.Default.Check,
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                TactileFeedback.playMilestoneChime(context, soundEnabled)
                                onSaveNotificationSettings(notif)
                                onUpdatePrayerSettings(prayerSettings)
                                scope.launch {
                                    snackbarHostState.showSnackbar(
                                        if (isArabic) "تم حفظ جميع الإعدادات وتحديث المواقيت" else "All settings & prayer times updated"
                                    )
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp)
                                .testTag("settings_save_btn")
                        )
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

    if (showLanguageDialog) {
        AlertDialog(
            onDismissRequest = { showLanguageDialog = false },
            containerColor = MaterialTheme.colorScheme.surface,
            titleContentColor = GoldSpecular,
            textContentColor = PureWhite,
            title = { Text(if (isArabic) "إختيار اللغة" else "Select Language", color = GoldSpecular, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(AppLanguage.AR to "العربية", AppLanguage.EN to "English").forEach { (langOption, label) ->
                        Surface(
                            onClick = {
                                onSelectLanguage(langOption)
                                showLanguageDialog = false
                            },
                            shape = RoundedCornerShape(14.dp),
                            color = if (currentLang == langOption) SapphireRoyal else SapphireAbyss,
                            border = BorderStroke(1.2.dp, if (currentLang == langOption) GoldSpecular else PremiumGold.copy(alpha = 0.45f)),
                            modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize()
                        ) {
                            Text(
                                text = label,
                                color = if (currentLang == langOption) GoldSpecular else PureWhite,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(14.dp)
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showLanguageDialog = false }) { Text(strings.cancel, color = GoldSpecular) }
            }
        )
    }

    if (showHijriDialog) {
        val currentOffset = bundle.localState.profile.ramadanStartOffset.toInt()
        AlertDialog(
            onDismissRequest = { showHijriDialog = false },
            containerColor = MaterialTheme.colorScheme.surface,
            titleContentColor = GoldSpecular,
            textContentColor = PureWhite,
            title = { Text(if (isArabic) "ضبط التاريخ الهجري" else "Adjust Hijri Date", color = GoldSpecular, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    (-2..2).forEach { off ->
                        val label = when {
                            off == 0 -> if (isArabic) "تلقائي (0 يوم)" else "Default (0 days)"
                            off > 0 -> if (isArabic) "+$off يوم" else "+$off day(s)"
                            else -> if (isArabic) "$off يوم" else "$off day(s)"
                        }
                        Surface(
                            onClick = {
                                onUpdateHijriOffset(off)
                                showHijriDialog = false
                            },
                            shape = RoundedCornerShape(14.dp),
                            color = if (currentOffset == off) SapphireRoyal else SapphireAbyss,
                            border = BorderStroke(1.2.dp, if (currentOffset == off) GoldSpecular else PremiumGold.copy(alpha = 0.45f)),
                            modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize()
                        ) {
                            Text(
                                text = label,
                                color = if (currentOffset == off) GoldSpecular else PureWhite,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(14.dp)
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showHijriDialog = false }) { Text(strings.cancel, color = GoldSpecular) }
            }
        )
    }

    if (showPreAdhanDialog) {
        AlertDialog(
            onDismissRequest = { showPreAdhanDialog = false },
            containerColor = MaterialTheme.colorScheme.surface,
            titleContentColor = GoldSpecular,
            textContentColor = PureWhite,
            title = { Text(if (isArabic) "منبه قبل الأذان" else "Pre-Adhan Reminder", color = GoldSpecular, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(0L, 5L, 10L, 15L, 20L).forEach { mins ->
                        val label = if (mins == 0L) (if (isArabic) "إيقاف" else "Off")
                        else if (isArabic) "قبل الأذان بـ $mins دقيقة" else "$mins minutes before Adhan"
                        val selected = notif.preAdhanMinutes == mins
                        Surface(
                            onClick = {
                                onSaveNotificationSettings(notif.copy(preAdhanMinutes = mins))
                                showPreAdhanDialog = false
                            },
                            shape = RoundedCornerShape(14.dp),
                            color = if (selected) SapphireRoyal else SapphireAbyss,
                            border = BorderStroke(1.2.dp, if (selected) GoldSpecular else PremiumGold.copy(alpha = 0.45f)),
                            modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize()
                        ) {
                            Text(
                                text = label,
                                color = if (selected) GoldSpecular else PureWhite,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(14.dp)
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showPreAdhanDialog = false }) { Text(strings.cancel, color = GoldSpecular) }
            }
        )
    }

    if (showSilentAfterDialog) {
        AlertDialog(
            onDismissRequest = { showSilentAfterDialog = false },
            containerColor = MaterialTheme.colorScheme.surface,
            titleContentColor = GoldSpecular,
            textContentColor = PureWhite,
            title = { Text(if (isArabic) "وضع الصامت بعد الآذان" else "Silent Mode After Adhan", color = GoldSpecular, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(0L, 10L, 15L, 20L, 30L).forEach { mins ->
                        val label = if (mins == 0L) (if (isArabic) "إيقاف" else "Off")
                        else if (isArabic) "صامت لمدة $mins دقيقة بعد الآذان" else "Silent for $mins min after Adhan"
                        val selected = notif.silentAfterAdhanMinutes == mins
                        Surface(
                            onClick = {
                                onSaveNotificationSettings(notif.copy(silentAfterAdhanMinutes = mins))
                                showSilentAfterDialog = false
                            },
                            shape = RoundedCornerShape(14.dp),
                            color = if (selected) SapphireRoyal else SapphireAbyss,
                            border = BorderStroke(1.2.dp, if (selected) GoldSpecular else PremiumGold.copy(alpha = 0.45f)),
                            modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize()
                        ) {
                            Text(
                                text = label,
                                color = if (selected) GoldSpecular else PureWhite,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(14.dp)
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showSilentAfterDialog = false }) { Text(strings.cancel, color = GoldSpecular) }
            }
        )
    }

    if (showMuezzinDialog) {
        AlertDialog(
            onDismissRequest = { showMuezzinDialog = false },
            containerColor = MaterialTheme.colorScheme.surface,
            titleContentColor = GoldSpecular,
            textContentColor = PureWhite,
            title = {
                Text(
                    if (isArabic) "أصوات أذان الحرم المكي" else "Al-Haram al-Makki Voices",
                    color = GoldSpecular,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    MuezzinCatalog.voices.forEach { voice ->
                        val selected = notif.selectedMuezzinId == voice.id
                        val isPlayingThis = adhanPlayback.isPlaying && adhanPlayback.playingMuezzinId == voice.id
                        Surface(
                            onClick = {
                                onSaveNotificationSettings(notif.copy(selectedMuezzinId = voice.id))
                            },
                            shape = RoundedCornerShape(14.dp),
                            color = if (selected) SapphireRoyal else SapphireAbyss,
                            border = BorderStroke(1.2.dp, if (selected) GoldSpecular else PremiumGold.copy(alpha = 0.45f)),
                            modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (isArabic) voice.nameAr else voice.nameEn,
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
            },
            confirmButton = {
                TextButton(onClick = { showMuezzinDialog = false }) { Text(strings.confirm, color = GoldSpecular) }
            }
        )
    }
}

@Composable
private fun SettingsSectionBanner(title: String) {
    Surface(
        color = SapphireAbyss.copy(alpha = 0.72f),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = GoldSpecular,
                fontWeight = FontWeight.ExtraBold,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
            )
            HorizontalDivider(color = androidx.compose.ui.graphics.Color.White.copy(alpha = 0.25f), thickness = 1.dp)
        }
    }
}

@Composable
private fun ReferencePreferenceRow(
    title: String,
    subtitle: String,
    isDropdown: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(SapphireRoyal.copy(alpha = 0.34f))
            .minimumInteractiveComponentSize()
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = PureWhite,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = PremiumGoldLight,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(Modifier.width(12.dp))
            // Translucent Frosted Glass Circular Indicator Badge
            Surface(
                shape = CircleShape,
                color = SapphireAbyss.copy(alpha = 0.56f),
                border = BorderStroke(1.3.dp, PureWhite.copy(alpha = 0.48f)),
                shadowElevation = 4.dp,
                modifier = Modifier.size(36.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = if (isDropdown) Icons.Default.KeyboardArrowDown else Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = null,
                        tint = GoldSpecular,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }
        HorizontalDivider(color = androidx.compose.ui.graphics.Color.White.copy(alpha = 0.16f), thickness = 1.dp)
    }
}

@Composable
private fun ReferenceSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(SapphireRoyal.copy(alpha = 0.34f))
            .minimumInteractiveComponentSize()
            .clickable { onCheckedChange(!checked) }
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = PureWhite,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = PremiumGoldLight,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(Modifier.width(12.dp))
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = PureWhite,
                    checkedTrackColor = ToggleGreenTrack,
                    uncheckedThumbColor = PureWhite.copy(alpha = 0.85f),
                    uncheckedTrackColor = SapphireAbyss.copy(alpha = 0.65f)
                )
            )
        }
        HorizontalDivider(color = androidx.compose.ui.graphics.Color.White.copy(alpha = 0.16f), thickness = 1.dp)
    }
}

@Composable
fun PrivacyScreen(isArabic: Boolean, strings: AppStrings, onBack: () -> Unit) {
    val context = LocalContext.current
    val policyText = if (isArabic) {
        """
        سياسة الخصوصية — خُطَّتي الرمضانية (Khutwati Ramadan)
        اسم الحزمة: com.aistudio.khutwatiramadan.qrxmzk
        آخر تحديث: 26 ديسمبر 2026

        • التخزين المحلي: جميع بيانات خطتك وصلواتك وتقدمك في القرآن والأذكار والسبحة تُحفظ محلياً على جهازك فقط دون الحاجة لأي حساب أو تسجيل دخول.
        • الموقع التقريبي: يُستخدم محلياً فقط لحساب مواقيت الصلاة واتجاه القبلة بدقة، مع إمكانية اختيار المدينة يدوياً دون منح الإذن.
        • الإشعارات والاهتزاز: لإرسال تنبيهات الأذان والأذكار والصلاة على النبي ﷺ مع أزرار الإيقاف والإغلاق السريع.
        • الاتصال بالإنترنت: يُستخدم لبث تلاوات القرآن الكريم المرتبة عبر cdn.mp3quran.net ولعرض شريط إعلانات صغير بنسبة 20% تقريباً عند توفر الإنترنت (معرف الملف التعريفي: 32841069).
        • تصدير البيانات وحذفها: يمكنك تصدير نسخة JSON أو حذف كافة بياناتك نهائياً في أي وقت من شاشة حسابي.
        • التواصل: english775128519@gmail.com
        """.trimIndent()
    } else {
        """
        Privacy Policy — Khutwati Ramadan
        Package: com.aistudio.khutwatiramadan.qrxmzk
        Last Updated: December 26, 2026

        • Local Storage: Your Ramadan schedule, prayer settings, Quran progress, Adhkar, and Tasbeeh are stored locally on your device only with no account or sign-in required.
        • Approximate Location: Used on-device only for prayer times and Qibla direction. You can also select a city manually.
        • Notifications & Vibration: Used for Adhan, Adhkar, and Salawat reminders with quick Stop and Dismiss actions.
        • Internet Access: Used to stream ordered Quran recitations from cdn.mp3quran.net and display a compact ad banner (~20% frequency when online, Zone ID: 32841069).
        • Export & Deletion: You can export a JSON backup or permanently delete all local data anytime from the Account screen.
        • Contact: english775128519@gmail.com
        """.trimIndent()
    }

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
                                text = policyText,
                                style = MaterialTheme.typography.bodyLarge,
                                color = PureWhite
                            )
                        }
                    }
                }
                item {
                    ThreeDGoldPillButton(
                        text = if (isArabic) "مشاركة / نسخ نص سياسة الخصوصية" else "Share / Copy Privacy Policy",
                        icon = Icons.Default.Share,
                        onClick = {
                            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_SUBJECT, if (isArabic) "سياسة الخصوصية — خُطَّتي الرمضانية" else "Privacy Policy — Khutwati Ramadan")
                                putExtra(Intent.EXTRA_TEXT, policyText)
                            }
                            context.startActivity(
                                Intent.createChooser(shareIntent, if (isArabic) "مشاركة سياسة الخصوصية" else "Share Privacy Policy")
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("privacy_share_btn")
                    )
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
