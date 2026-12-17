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
import com.example.ui.components.QuickStatusChip
import com.example.ui.components.SponsoredAdCard
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldSecondary
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.PremiumGold
import com.example.ui.theme.PremiumGoldLight
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SuccessGreen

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
    onNavigate: (String) -> Unit
) {
    val isArabic = bundle.localState.language == AppLanguage.AR

    val categories = listOf(
        MoreMenuCategory(
            number = if (isArabic) "١" else "1",
            title = if (isArabic) "العبادات والقرآن" else "Worship & Quran",
            items = listOf(
                MoreMenuEntry(
                    title = strings.prayerTimesTitle,
                    description = if (isArabic) "مواقيت الصلوات الخمس بدقة واختيار المدينة أو GPS" else "Accurate 5 daily prayers with city selector or GPS",
                    icon = Icons.Default.Mosque,
                    route = "prayer_times"
                ),
                MoreMenuEntry(
                    title = "${strings.adhkarTitle} & ${strings.tasbeehTitle}",
                    description = if (isArabic) "أذكار الصباح والمساء وبعد الصلاة والمسبحة الرقمية" else "Morning, evening & post-prayer adhkar with Tasbeeh counter",
                    icon = Icons.Default.Spa,
                    route = "adhkar"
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
            title = if (isArabic) "التخطيط والمهام" else "Planning & Tasks",
            items = listOf(
                MoreMenuEntry(
                    title = strings.customizeMyPlan,
                    description = if (isArabic) "تعديل مدينتك وساعات العمل والنوم وهدف الختمة" else "Edit your city, work/sleep routine & Khatma goal",
                    icon = Icons.Default.Tune,
                    route = "onboarding"
                ),
                MoreMenuEntry(
                    title = strings.aiAssistantTitle,
                    description = if (isArabic) "يرتب يومك ويقترح جداول العبادات بالنت وبدون نت" else "Suggests daily schedules & tips both online and offline",
                    icon = Icons.Default.AutoAwesome,
                    route = "ai_assistant"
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
                    title = strings.monthlyCalendarTitle,
                    description = if (isArabic) "عرض أيام الشهر الثلاثين وضبط بداية الهلال" else "Browse all 30 days and adjust moon-sighting offset",
                    icon = Icons.Default.CalendarMonth,
                    route = "calendar"
                )
            )
        ),
        MoreMenuCategory(
            number = if (isArabic) "٣" else "3",
            title = if (isArabic) "الصحة والوجبات والزكاة" else "Health, Meals & Charity",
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
                )
            )
        ),
        MoreMenuCategory(
            number = if (isArabic) "٤" else "4",
            title = if (isArabic) "التخصيص والإعدادات والمساعدة" else "Settings, Privacy & Help",
            items = listOf(
                MoreMenuEntry(
                    title = strings.notificationsTitle,
                    description = if (isArabic) "تخصيص تنبيهات السحور والصلوات والورد اليومي" else "Manage reminders for Suhoor, prayers & daily Quran",
                    icon = Icons.Default.Notifications,
                    route = "notifications"
                ),
                MoreMenuEntry(
                    title = strings.settingsTitle,
                    description = if (isArabic) "تغيير اللغة (عربي / إنجليزي) والوضع الليلي" else "Switch language (Arabic / English) and Dark Mode",
                    icon = Icons.Default.Settings,
                    route = "settings"
                ),
                MoreMenuEntry(
                    title = if (isArabic) "الملف الشخصي والبيانات" else "Profile & Local Backup",
                    description = if (isArabic) "عرض بياناتك وتصدير نسخة احتياطية أو حذفها" else "View profile, export JSON backup, or clear data",
                    icon = Icons.Default.Person,
                    route = "profile"
                ),
                MoreMenuEntry(
                    title = strings.privacyTitle,
                    description = if (isArabic) "معلومات حفظ بياناتك محلياً بدون حساب جوجل" else "How your data stays private locally with no login",
                    icon = Icons.Default.PrivacyTip,
                    route = "privacy"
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

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        KhutwatiHeader(
            title = if (isArabic) "دليل الأقسام الكامل" else "All Sections Guide",
            subtitle = if (isArabic) {
                if (bundle.isOnline) "كل الأدوات مرتبة وموضحة • متصل" else "كل الأدوات مرتبة وموضحة • وضع بدون نت"
            } else {
                if (bundle.isOnline) "Every tool neatly organized • Online" else "Every tool neatly organized • Offline Ready"
            }
        )

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            categories.forEach { category ->
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 6.dp, bottom = 2.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                shape = CircleShape,
                                color = EmeraldDeep,
                                border = BorderStroke(1.dp, PremiumGold),
                                modifier = Modifier.size(28.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = category.number,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = PremiumGoldLight,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                            Spacer(Modifier.width(10.dp))
                            Text(
                                text = category.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = EmeraldDeep,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                        HorizontalDivider(color = PremiumGold.copy(alpha = 0.28f))
                    }
                }

                items(category.items) { entry ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .clickable { onNavigate(entry.route) }
                            .testTag("more_menu_${entry.route}"),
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
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(EmeraldDeep),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = entry.icon,
                                    contentDescription = entry.title,
                                    tint = PremiumGold,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Spacer(Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = entry.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = entry.description,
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
            }

            item {
                SponsoredAdCard(
                    placementKey = "more_hub_footer",
                    isOnline = bundle.isOnline,
                    isArabic = isArabic,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
        }
    }
}

@Composable
fun ProfileScreen(
    bundle: DashboardUiBundle,
    strings: AppStrings,
    exportJson: String?,
    onExportData: () -> Unit,
    onDismissExport: () -> Unit,
    onDeleteAllData: () -> Unit,
    onOpenSettings: () -> Unit,
    onBack: () -> Unit
) {
    val isArabic = bundle.localState.language == AppLanguage.AR
    var showDeleteConfirm by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        KhutwatiHeader(title = bundle.localState.profile.displayName, subtitle = bundle.localState.profile.city, onBack = onBack)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    QuickStatusChip(
                        if (isArabic) "تخزين محلي آمن بدون حساب" else "Private Local Storage • No Account Needed",
                        SuccessGreen
                    )
                    Text("${strings.yourNameLabel}: ${bundle.localState.profile.displayName}", fontWeight = FontWeight.Bold)
                    Text("${strings.cityLabel}: ${bundle.localState.profile.city} (${bundle.localState.profile.country})")
                    Text("${strings.khatmaTargetLabel}: ${bundle.localState.quranProgress.khatmaTarget}")
                }
            }

            OutlinedButton(onClick = onOpenSettings, modifier = Modifier.fillMaxWidth().height(50.dp), shape = RoundedCornerShape(25.dp)) {
                Icon(Icons.Default.Settings, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(strings.settingsTitle)
            }

            OutlinedButton(onClick = onExportData, modifier = Modifier.fillMaxWidth().height(50.dp), shape = RoundedCornerShape(25.dp)) {
                Icon(Icons.Default.Download, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(if (isArabic) "تصدير بياناتي (JSON)" else "Export My Data (JSON)")
            }

            Button(
                onClick = { showDeleteConfirm = true },
                modifier = Modifier.fillMaxWidth().height(50.dp).testTag("delete_all_data_button"),
                colors = ButtonDefaults.buttonColors(containerColor = ErrorRed, contentColor = PureWhite),
                shape = RoundedCornerShape(25.dp)
            ) {
                Icon(Icons.Default.DeleteForever, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(if (isArabic) "حذف جميع البيانات" else "Delete All Data")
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

@Composable
fun SettingsScreen(
    bundle: DashboardUiBundle,
    strings: AppStrings,
    onSelectLanguage: (AppLanguage) -> Unit,
    onToggleDarkMode: (Boolean) -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenPrivacy: () -> Unit,
    onOpenHelp: () -> Unit,
    onBack: () -> Unit
) {
    val currentLang = bundle.localState.language
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        KhutwatiHeader(title = strings.settingsTitle, onBack = onBack)
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Language, contentDescription = null, tint = EmeraldDeep)
                        Spacer(Modifier.width(8.dp))
                        Text(strings.languageLabel, fontWeight = FontWeight.Bold)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        FilterChip(
                            selected = currentLang == AppLanguage.AR,
                            onClick = { onSelectLanguage(AppLanguage.AR) },
                            label = { Text("العربية (RTL)") },
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = EmeraldDeep, selectedLabelColor = PureWhite)
                        )
                        FilterChip(
                            selected = currentLang == AppLanguage.EN,
                            onClick = { onSelectLanguage(AppLanguage.EN) },
                            label = { Text("English (LTR)") },
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = EmeraldDeep, selectedLabelColor = PureWhite)
                        )
                    }
                }
            }

            Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.DarkMode, contentDescription = null, tint = EmeraldDeep)
                        Spacer(Modifier.width(8.dp))
                        Text(strings.darkModeLabel, fontWeight = FontWeight.Bold)
                    }
                    Switch(checked = bundle.localState.darkMode, onCheckedChange = onToggleDarkMode)
                }
            }

            SettingsNavRow(strings.notificationsTitle, Icons.Default.Notifications, onOpenNotifications)
            SettingsNavRow(strings.privacyTitle, Icons.Default.PrivacyTip, onOpenPrivacy)
            SettingsNavRow(strings.helpSupportTitle, Icons.AutoMirrored.Filled.HelpOutline, onOpenHelp)
        }
    }
}

@Composable
private fun SettingsNavRow(title: String, icon: ImageVector, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = title, tint = EmeraldDeep)
            Spacer(Modifier.width(12.dp))
            Text(title, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
fun PrivacyScreen(isArabic: Boolean, strings: AppStrings, onBack: () -> Unit) {
    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        KhutwatiHeader(title = strings.privacyTitle, onBack = onBack)
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = if (isArabic) "بياناتك محمية ومملوكة لك بالكامل" else "Your Data Is Private and Owned by You",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (isArabic)
                            "• جميع بيانات خطتك وصلواتك وتقدمك في القرآن تُحفظ محلياً بالكامل على جهازك دون الحاجة لأي حساب أو تسجيل دخول.\n• يمكنك تصدير نسخة JSON أو حذف كافة بياناتك في أي وقت من شاشة الملف الشخصي."
                        else
                            "• Your Ramadan schedule, prayers, tasks, and Quran progress are stored privately on your device with no account or sign-in required.\n• You can export a JSON backup or erase all local records anytime from your Profile screen.",
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            }
        }
    }
}

@Composable
fun HelpSupportScreen(isArabic: Boolean, strings: AppStrings, onBack: () -> Unit) {
    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        KhutwatiHeader(title = strings.helpSupportTitle, onBack = onBack)
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = if (isArabic) "الأسئلة الشائعة والإرشادات" else "Frequently Asked Questions",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (isArabic)
                            "1. كيف أغيّر مدينتي أو طريقة حساب الصلاة؟ افتح صفحة مواقيت الصلاة واضغط GPS أو اختر مدينتك.\n2. كيف أعدل وقت السحور أو النوم؟ افتح تنظيم النوم والراحة وسيتم إعادة بناء جدولك تلقائياً دون تعارض مع الصلوات.\n3. كيف أضبط بداية شهر رمضان؟ افتح التقويم الرمضاني لتعديل الإزاحة (-1 / 0 / +1 يوم)."
                        else
                            "1. How do I update prayer times? Open Prayer Times and tap GPS or select your city preset and calculation method.\n2. How do I adjust work or sleep hours? Update Sleep & Rest or Onboarding and your 30-day schedule automatically recalculates without overlapping prayers.\n3. How do I adjust local moon-sighting? Open Ramadan Calendar to adjust the +/- 1 day start offset.",
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            }
        }
    }
}
