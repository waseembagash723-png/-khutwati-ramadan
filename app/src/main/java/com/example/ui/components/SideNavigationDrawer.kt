package com.example.ui.components

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Celebration
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.EventNote
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Favorite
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
import androidx.compose.material.icons.filled.Settings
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
import com.example.ui.theme.SapphireCardGlow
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
    val title: String,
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

    val groups = listOf(
        DrawerNavGroup(
            title = if (isArabic) "القائمة الرئيسية والعبادات" else "Main & Worship",
            items = listOf(
                DrawerNavItem(if (isArabic) "الرئيسية" else "Home", Icons.Default.Home, "home"),
                DrawerNavItem(if (isArabic) "القرآن الكريم" else "Holy Quran", Icons.Default.MenuBook, "quran"),
                DrawerNavItem(if (isArabic) "مواقيت الصلاة والمؤذن" else "Prayer Times & Muezzin", Icons.Default.Mosque, "prayer_times"),
                DrawerNavItem(if (isArabic) "الأذكار والأدعية" else "Adhkar & Duas", Icons.Default.VolunteerActivism, "adhkar"),
                DrawerNavItem(if (isArabic) "السبحة الإلكترونية" else "Electronic Tasbeeh", Icons.Default.Grain, "tasbeeh"),
                DrawerNavItem(if (isArabic) "اتجاه القبلة" else "Qibla Direction", Icons.Default.Explore, "qibla")
            )
        ),
        DrawerNavGroup(
            title = if (isArabic) "رمضان والخطط الجاهزة" else "Ramadan & Plans",
            items = listOf(
                DrawerNavItem(if (isArabic) "إمساكية رمضان" else "Ramadan Imsakiya", Icons.Default.CalendarMonth, "calendar"),
                DrawerNavItem(if (isArabic) "خطتي اليومية والجاهزة" else "Daily & Ready Plans", Icons.Default.EventNote, "plan"),
                DrawerNavItem(if (isArabic) "التقويم الهجري والقمر" else "Hijri & Moon Phases", Icons.Default.NightsStay, "hijri_calendar"),
                DrawerNavItem(if (isArabic) "مهامي اليومية" else "Daily Tasks", Icons.Default.Checklist, "tasks"),
                DrawerNavItem(if (isArabic) "التحديات والأوسمة" else "Challenges & Badges", Icons.Default.EmojiEvents, "challenges"),
                DrawerNavItem(if (isArabic) "العشر الأواخر وليلة القدر" else "Last 10 Nights", Icons.Default.AutoAwesome, "last_ten_nights"),
                DrawerNavItem(if (isArabic) "عيد الفطر والسنن" else "Eid al-Fitr Guide", Icons.Default.Celebration, "eid_mode")
            )
        ),
        DrawerNavGroup(
            title = if (isArabic) "التنظيم اليومي والتقارير" else "Daily Routine & Stats",
            items = listOf(
                DrawerNavItem(if (isArabic) "الوجبات والمشتريات" else "Meals & Shopping", Icons.Default.Restaurant, "meals"),
                DrawerNavItem(if (isArabic) "النوم والراحة" else "Sleep & Rest", Icons.Default.Bedtime, "sleep"),
                DrawerNavItem(if (isArabic) "الزكاة والصدقات" else "Zakat & Charity", Icons.Default.Favorite, "zakat"),
                DrawerNavItem(if (isArabic) "التقارير والإحصائيات" else "Progress & Stats", Icons.Default.BarChart, "progress"),
                DrawerNavItem(if (isArabic) "المنظم الذكي" else "Smart Planner", Icons.Default.AutoAwesome, "ai_assistant")
            )
        ),
        DrawerNavGroup(
            title = if (isArabic) "التنبيهات والإعدادات" else "Alerts & Settings",
            items = listOf(
                DrawerNavItem(if (isArabic) "التنبيهات والصلاة على النبي ﷺ" else "Alerts & Salawat ﷺ", Icons.Default.Notifications, "notifications"),
                DrawerNavItem(if (isArabic) "حسابي" else "My Account", Icons.Default.Person, "profile"),
                DrawerNavItem(if (isArabic) "الإعدادات" else "Settings", Icons.Default.Settings, "settings"),
                DrawerNavItem(if (isArabic) "تخصيص خطتي وموقعي" else "Customize Plan & City", Icons.Default.Tune, "onboarding"),
                DrawerNavItem(if (isArabic) "الخصوصية وحول التطبيق" else "Privacy & About", Icons.Default.Info, "privacy"),
                DrawerNavItem(if (isArabic) "المساعدة والدعم" else "Help & Support", Icons.AutoMirrored.Filled.HelpOutline, "help")
            )
        )
    )

    ModalDrawerSheet(
        drawerContainerColor = SapphireAbyss,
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
                        colors = listOf(SapphireAbyss, SapphireDeep, SapphireAbyss)
                    )
                )
                .border(
                    width = 1.dp,
                    brush = Brush.verticalGradient(listOf(GoldSpecular.copy(alpha = 0.7f), PremiumGoldDark.copy(alpha = 0.45f))),
                    shape = RoundedCornerShape(topEnd = 18.dp, bottomEnd = 18.dp)
                )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxHeight()
                    .statusBarsPadding()
                    .navigationBarsPadding()
            ) {
                // Luxury Royal Sapphire & Gold Drawer Header
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(SapphireCardGlow.copy(alpha = 0.75f), SapphireDeep)
                            )
                        )
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = SapphireAbyss,
                                    border = BorderStroke(1.8.dp, GoldSpecular),
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Default.NightsStay,
                                            contentDescription = null,
                                            tint = GoldSpecular,
                                            modifier = Modifier.size(26.dp)
                                        )
                                    }
                                }
                                Column {
                                    Text(
                                        text = if (isArabic) "خُطَّتي الرمضانية" else "Khutwati Ramadan",
                                        fontFamily = QuranMushafFontFamily,
                                        fontSize = 21.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = GoldSpecular,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "$cityLabel • " + if (isArabic) {
                                            if (bundle.isOnline) "متصل" else "بدون نت"
                                        } else {
                                            if (bundle.isOnline) "Online" else "Offline"
                                        },
                                        style = MaterialTheme.typography.labelMedium,
                                        color = PremiumGoldLight,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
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
                    }
                }

                HorizontalDivider(color = PremiumGold.copy(alpha = 0.45f), thickness = 1.dp)

                // Organized Grouped Menu List
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    groups.forEach { group ->
                        item {
                            Text(
                                text = group.title,
                                style = MaterialTheme.typography.labelLarge,
                                color = GoldSpecular,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.padding(start = 8.dp, end = 8.dp, top = 8.dp, bottom = 4.dp)
                            )
                        }

                        items(group.items) { item ->
                            val isSelected = currentRoute == item.route
                            val rowShape = RoundedCornerShape(16.dp)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(rowShape)
                                    .background(
                                        if (isSelected) {
                                            Brush.horizontalGradient(listOf(GoldSpecular, PremiumGold))
                                        } else {
                                            Brush.horizontalGradient(listOf(SapphireRoyal.copy(alpha = 0.55f), SapphireDeep.copy(alpha = 0.72f)))
                                        }
                                    )
                                    .border(
                                        width = if (isSelected) 1.5.dp else 1.dp,
                                        color = if (isSelected) PureWhite.copy(alpha = 0.75f) else PremiumGold.copy(alpha = 0.32f),
                                        shape = rowShape
                                    )
                                    .minimumInteractiveComponentSize()
                                    .clickable {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        TactileFeedback.playTap(context, soundOn)
                                        onSelectRoute(item.route)
                                    }
                                    .padding(horizontal = 12.dp, vertical = 10.dp)
                                    .testTag("drawer_item_${item.route}"),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(if (isSelected) SapphireAbyss else SapphireAbyss.copy(alpha = 0.85f))
                                        .border(1.dp, if (isSelected) SapphireAbyss else PremiumGold.copy(alpha = 0.7f), CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = item.icon,
                                        contentDescription = item.title,
                                        tint = GoldSpecular,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Spacer(Modifier.width(12.dp))
                                Text(
                                    text = item.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) SapphireAbyss else PureWhite,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }

                HorizontalDivider(color = PremiumGold.copy(alpha = 0.4f), thickness = 1.dp)

                // Quick Drawer Footer Controls (Language + Night Mode)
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
                        color = SapphireRoyal,
                        border = BorderStroke(1.dp, PremiumGold),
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
                        color = SapphireRoyal,
                        border = BorderStroke(1.dp, PremiumGold),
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
                                    if (isArabic) "ليلي" else "Night"
                                } else {
                                    if (isArabic) "ملكي" else "Royal"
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
