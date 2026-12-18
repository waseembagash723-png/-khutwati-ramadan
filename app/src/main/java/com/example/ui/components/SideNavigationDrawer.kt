package com.example.ui.components

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Celebration
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.EventNote
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Grain
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.VolunteerActivism
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.domain.model.AppLanguage
import com.example.domain.services.TactileFeedback
import com.example.ui.DashboardUiBundle
import com.example.ui.theme.GoldSpecular
import com.example.ui.theme.PremiumGold
import com.example.ui.theme.PremiumGoldDark
import com.example.ui.theme.PremiumGoldLight
import com.example.ui.theme.PureWhite
import com.example.ui.theme.QuranMushafFontFamily
import com.example.ui.theme.SapphireAbyss
import com.example.ui.theme.SapphireDeep
import com.example.ui.theme.SapphireRoyal

/**
 * Provides a clean callback from any top-level screen header to open the side navigation drawer.
 */
val LocalOpenDrawer = staticCompositionLocalOf<(() -> Unit)?> { null }

private data class DrawerNavItem(
    val title: String,
    val icon: ImageVector,
    val route: String
)

private data class DrawerNavGroup(
    val title: String?,
    val items: List<DrawerNavItem>
)

@Composable
fun KhutwatiSideDrawerSheet(
    bundle: DashboardUiBundle,
    currentRoute: String?,
    onSelectRoute: (String) -> Unit,
    onToggleLanguage: () -> Unit,
    onToggleDarkMode: () -> Unit,
    onCloseDrawer: () -> Unit
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val isArabic = bundle.localState.language == AppLanguage.AR
    val soundOn = bundle.localState.notificationSettings.adhanSoundEnabled
    val cityLabel = if (isArabic) bundle.localState.profile.city else bundle.localState.prayerSettings.cityName
    val countryLabel = if (isArabic) bundle.localState.profile.country else bundle.localState.prayerSettings.countryName

    // Ordered cleanly matching Screenshot 2's clean hierarchy & grouping
    val groups = listOf(
        DrawerNavGroup(
            title = null,
            items = listOf(
                DrawerNavItem(if (isArabic) "الرئيسية ومواقيت الصلاة" else "Home & Prayer Times", Icons.Default.Home, "home"),
                DrawerNavItem(if (isArabic) "اتجاه القبلة" else "Qibla Direction", Icons.Default.Explore, "qibla"),
                DrawerNavItem(if (isArabic) "القرآن الكريم" else "Holy Quran", Icons.Default.MenuBook, "quran"),
                DrawerNavItem(if (isArabic) "التقويم والإمساكية" else "Ramadan Calendar", Icons.Default.CalendarMonth, "calendar"),
                DrawerNavItem(if (isArabic) "أدعية وأذكار" else "Adhkar & Duas", Icons.Default.VolunteerActivism, "adhkar"),
                DrawerNavItem(if (isArabic) "السبحة الإلكترونية" else "Electronic Tasbeeh", Icons.Default.Grain, "tasbeeh"),
                DrawerNavItem(if (isArabic) "المؤذن والتنبيهات" else "Adhan & Alerts", Icons.Default.Notifications, "notifications")
            )
        ),
        DrawerNavGroup(
            title = if (isArabic) "الخطط والحسابات" else "Plans & Accounts",
            items = listOf(
                DrawerNavItem(if (isArabic) "خطتي اليومية والجاهزة" else "Daily & Ready Plans", Icons.Default.EventNote, "plan"),
                DrawerNavItem(if (isArabic) "التقويم الهجري والقمر" else "Hijri & Moon Phases", Icons.Default.NightsStay, "hijri_calendar"),
                DrawerNavItem(if (isArabic) "حاسبة الزكاة والصدقات" else "Zakat & Charity", Icons.Default.Calculate, "zakat"),
                DrawerNavItem(if (isArabic) "حسابي وسجلّي" else "My Account", Icons.Default.Person, "profile"),
                DrawerNavItem(if (isArabic) "مهامي اليومية" else "Daily Tasks", Icons.Default.Checklist, "tasks"),
                DrawerNavItem(if (isArabic) "التقارير والإحصائيات" else "Progress & Stats", Icons.Default.BarChart, "progress"),
                DrawerNavItem(if (isArabic) "العشر الأواخر وليلة القدر" else "Last 10 Nights", Icons.Default.AutoAwesome, "last_ten_nights"),
                DrawerNavItem(if (isArabic) "عيد الفطر والسنن" else "Eid al-Fitr Guide", Icons.Default.Celebration, "eid_mode"),
                DrawerNavItem(if (isArabic) "التحديات والأوسمة" else "Challenges & Badges", Icons.Default.EmojiEvents, "challenges"),
                DrawerNavItem(if (isArabic) "الوجبات والمشتريات" else "Meals & Shopping", Icons.Default.Restaurant, "meals"),
                DrawerNavItem(if (isArabic) "النوم والراحة" else "Sleep & Rest", Icons.Default.Bedtime, "sleep"),
                DrawerNavItem(if (isArabic) "المنظم الذكي" else "Smart Planner", Icons.Default.Mosque, "ai_assistant")
            )
        ),
        DrawerNavGroup(
            title = if (isArabic) "التواصل والإعدادات" else "Communicate & Settings",
            items = listOf(
                DrawerNavItem(if (isArabic) "شارك التطبيق" else "Share App", Icons.Default.Share, "__share__"),
                DrawerNavItem(if (isArabic) "الإعدادات" else "Settings", Icons.Default.Settings, "settings"),
                DrawerNavItem(if (isArabic) "تخصيص خطتي وموقعي" else "Customize City & Plan", Icons.Default.Tune, "onboarding"),
                DrawerNavItem(if (isArabic) "حول التطبيق والخصوصية" else "Privacy & About", Icons.Default.Info, "privacy"),
                DrawerNavItem(if (isArabic) "المساعدة والدعم" else "Help & Support", Icons.AutoMirrored.Filled.HelpOutline, "help")
            )
        )
    )

    ModalDrawerSheet(
        drawerContainerColor = SapphireAbyss.copy(alpha = 0.94f),
        drawerContentColor = PureWhite,
        modifier = Modifier
            .widthIn(min = 285.dp, max = 330.dp)
            .fillMaxHeight()
    ) {
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            SapphireAbyss.copy(alpha = 0.96f),
                            SapphireDeep.copy(alpha = 0.93f),
                            SapphireRoyal.copy(alpha = 0.90f),
                            Color(0xFF3E6784).copy(alpha = 0.88f)
                        )
                    )
                )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxHeight()
                    .navigationBarsPadding()
            ) {
                // Iconic Crisp Bait al-Maqdis Top Banner
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(176.dp)
                ) {
                    Image(
                        painter = painterResource(R.drawable.img_bait_al_maqdis),
                        contentDescription = if (isArabic) "بيت المقدس" else "Bait al-Maqdis",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.matchParentSize()
                    )
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        SapphireAbyss.copy(alpha = 0.25f),
                                        SapphireDeep.copy(alpha = 0.62f),
                                        SapphireAbyss.copy(alpha = 0.88f)
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = SapphireAbyss,
                                border = BorderStroke(2.dp, GoldSpecular),
                                modifier = Modifier.size(56.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.Mosque,
                                        contentDescription = null,
                                        tint = GoldSpecular,
                                        modifier = Modifier.size(30.dp)
                                    )
                                }
                            }
                            IconButton(
                                onClick = {
                                    TactileFeedback.playTap(context, soundOn)
                                    onCloseDrawer()
                                },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("drawer_close_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = if (isArabic) "إغلاق القائمة" else "Close Menu",
                                    tint = GoldSpecular
                                )
                            }
                        }

                        Spacer(Modifier.height(6.dp))

                        Text(
                            text = if (isArabic) "خُطَّتي الرمضانية" else "Khutwati Ramadan",
                            fontFamily = QuranMushafFontFamily,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = GoldSpecular,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (isArabic) "أوقات الصلاة • $cityLabel، $countryLabel" else "Prayer Times • $cityLabel, $countryLabel",
                                style = MaterialTheme.typography.labelLarge,
                                color = PureWhite,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Schedule, contentDescription = null, tint = GoldSpecular, modifier = Modifier.size(14.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = bundle.countdown.nextPrayerCountdown,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = GoldSpecular,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }
                    }
                }

                HorizontalDivider(color = PureWhite.copy(alpha = 0.28f), thickness = 1.dp)

                // Clean Scannable List matching Screenshot 2
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(vertical = 8.dp)
                ) {
                    groups.forEachIndexed { groupIndex, group ->
                        if (groupIndex > 0) {
                            item {
                                HorizontalDivider(
                                    color = PureWhite.copy(alpha = 0.14f),
                                    thickness = 1.dp,
                                    modifier = Modifier.padding(vertical = 8.dp)
                                )
                            }
                        }
                        if (group.title != null) {
                            item {
                                Text(
                                    text = group.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = GoldSpecular,
                                    fontWeight = FontWeight.ExtraBold,
                                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp)
                                )
                            }
                        }

                        items(group.items) { item ->
                            val isSelected = currentRoute == item.route
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 10.dp, vertical = 2.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(
                                        if (isSelected) SapphireRoyal.copy(alpha = 0.9f) else Color.Transparent
                                    )
                                    .border(
                                        width = if (isSelected) 1.dp else 0.dp,
                                        color = if (isSelected) GoldSpecular.copy(alpha = 0.7f) else Color.Transparent,
                                        shape = RoundedCornerShape(14.dp)
                                    )
                                    .minimumInteractiveComponentSize()
                                    .clickable {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        TactileFeedback.playTap(context, soundOn)
                                        if (item.route == "__share__") {
                                            onCloseDrawer()
                                            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                                type = "text/plain"
                                                putExtra(
                                                    Intent.EXTRA_TEXT,
                                                    if (isArabic) "تطبيق خُطَّتي الرمضانية — مواقيت الصلاة، القرآن الكريم، القبلة، الأذكار والسبحة بدون نت."
                                                    else "Khutwati Ramadan — Prayer Times, Holy Quran, Qibla, Adhkar & Tasbeeh."
                                                )
                                            }
                                            context.startActivity(
                                                Intent.createChooser(shareIntent, if (isArabic) "مشاركة التطبيق" else "Share App")
                                            )
                                        } else {
                                            onSelectRoute(item.route)
                                        }
                                    }
                                    .padding(horizontal = 14.dp, vertical = 12.dp)
                                    .testTag("drawer_item_${item.route}"),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = item.icon,
                                    contentDescription = item.title,
                                    tint = if (isSelected) GoldSpecular else PremiumGoldLight,
                                    modifier = Modifier.size(24.dp)
                                )
                                Spacer(Modifier.width(16.dp))
                                Text(
                                    text = item.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.SemiBold,
                                    color = if (isSelected) GoldSpecular else PureWhite,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }

                HorizontalDivider(color = PureWhite.copy(alpha = 0.25f), thickness = 1.dp)

                // Footer Quick Toggles (Language & Night/Royal Mode)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            TactileFeedback.playTap(context, soundOn)
                            onToggleLanguage()
                        },
                        shape = RoundedCornerShape(14.dp),
                        color = SapphireRoyal.copy(alpha = 0.65f),
                        border = BorderStroke(1.2.dp, PureWhite.copy(alpha = 0.42f)),
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .testTag("drawer_lang_toggle")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(Icons.Default.Language, contentDescription = null, tint = GoldSpecular, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = if (isArabic) "English" else "العربية",
                                style = MaterialTheme.typography.labelLarge,
                                color = PureWhite,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Surface(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            TactileFeedback.playTap(context, soundOn)
                            onToggleDarkMode()
                        },
                        shape = RoundedCornerShape(14.dp),
                        color = SapphireRoyal.copy(alpha = 0.65f),
                        border = BorderStroke(1.2.dp, PureWhite.copy(alpha = 0.42f)),
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .testTag("drawer_theme_toggle")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(Icons.Default.DarkMode, contentDescription = null, tint = GoldSpecular, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = if (bundle.localState.darkMode) {
                                    if (isArabic) "الوضع الليلي" else "Night Mode"
                                } else {
                                    if (isArabic) "الوضع الملكي" else "Royal Mode"
                                },
                                style = MaterialTheme.typography.labelLarge,
                                color = PureWhite,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}
