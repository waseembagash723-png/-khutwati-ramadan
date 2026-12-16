package com.example.ui.screens

import android.Manifest
import android.annotation.SuppressLint
import android.content.pm.PackageManager
import android.location.Geocoder
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.filled.WbTwilight
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.R
import com.example.domain.model.AppLanguage
import com.example.domain.model.CityPreset
import com.example.domain.model.PrayerSettings
import com.example.domain.services.AdhkarCatalog
import com.example.domain.services.PrayerTimeCalculator
import com.example.domain.services.QuranCatalog
import com.example.localization.AppStrings
import com.example.ui.DashboardUiBundle
import com.example.ui.components.CircularProgressRing
import com.example.ui.components.GoldPrimaryButton
import com.example.ui.components.KhutwatiHeader
import com.example.ui.components.MushafReaderSection
import com.example.ui.components.QuickStatusChip
import com.example.ui.components.SponsoredAdCard
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldSecondary
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.PremiumGold
import com.example.ui.theme.PremiumGoldDark
import com.example.ui.theme.PremiumGoldLight
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SuccessGreen
import com.google.android.gms.location.LocationServices
import java.util.Locale
import kotlin.math.ceil

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PrayerTimesScreen(
    bundle: DashboardUiBundle,
    strings: AppStrings,
    onSelectCity: (CityPreset) -> Unit,
    onUpdateGpsLocation: (Double, Double, String) -> Unit,
    onUpdatePrayerSettings: (PrayerSettings) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val isArabic = bundle.localState.language == AppLanguage.AR
    val settings = bundle.localState.prayerSettings
    val prayers = bundle.prayerTimes
    var gpsStatus by remember { mutableStateOf<String?>(null) }

    @SuppressLint("MissingPermission")
    fun fetchGps() {
        val client = LocationServices.getFusedLocationProviderClient(context)
        client.lastLocation.addOnSuccessListener { loc ->
            if (loc != null) {
                val city = runCatching {
                    @Suppress("DEPRECATION")
                    Geocoder(context, Locale.getDefault()).getFromLocation(loc.latitude, loc.longitude, 1)
                        ?.firstOrNull()?.locality
                }.getOrNull() ?: "${"%.2f".format(loc.latitude)}, ${"%.2f".format(loc.longitude)}"
                onUpdateGpsLocation(loc.latitude, loc.longitude, city)
                gpsStatus = if (isArabic) "تم تحديث الموقع: $city" else "Location updated: $city"
            } else {
                gpsStatus = if (isArabic) "اختر مدينتك من القائمة أو فعّل الموقع" else "GPS unavailable; choose a city below"
            }
        }.addOnFailureListener {
            gpsStatus = if (isArabic) "تعذر الوصول إلى GPS" else "Could not fetch GPS location"
        }
    }

    val permLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) fetchGps()
        else gpsStatus = if (isArabic) "تم رفض إذن الموقع" else "Location permission denied"
    }

    val prayerRows = listOf(
        Triple(strings.fajr, prayers.fajrMinutes, Icons.Default.NightsStay),
        Triple(strings.sunrise, prayers.sunriseMinutes, Icons.Default.WbSunny),
        Triple(strings.dhuhr, prayers.dhuhrMinutes, Icons.Default.WbSunny),
        Triple(strings.asr, prayers.asrMinutes, Icons.Default.WbSunny),
        Triple(strings.maghrib, prayers.maghribMinutes, Icons.Default.WbTwilight),
        Triple(strings.isha, prayers.ishaMinutes, Icons.Default.NightsStay)
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        KhutwatiHeader(
            title = strings.prayerTimesTitle,
            subtitle = if (isArabic) bundle.localState.profile.city else settings.cityName,
            onBack = onBack
        )

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Mosque banner hero matching Mockup 1 left phone
            item {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = EmeraldDeep),
                    border = BorderStroke(1.dp, PremiumGold)
                ) {
                    Box(modifier = Modifier.fillMaxWidth().height(132.dp)) {
                        Image(
                            painter = painterResource(R.drawable.img_mosque_banner),
                            contentDescription = strings.prayerTimesTitle,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                            alpha = 0.45f
                        )
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.LocationOn, contentDescription = null, tint = PremiumGold)
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = if (isArabic) bundle.localState.profile.city else settings.cityName,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = PureWhite,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Text(
                                text = if (isArabic) prayers.methodNameAr else prayers.methodNameEn,
                                style = MaterialTheme.typography.bodyMedium,
                                color = PremiumGoldLight
                            )
                        }
                    }
                }
            }

            // GPS Button
            item {
                OutlinedButton(
                    onClick = {
                        val granted = ContextCompat.checkSelfPermission(
                            context,
                            Manifest.permission.ACCESS_COARSE_LOCATION
                        ) == PackageManager.PERMISSION_GRANTED
                        if (granted) fetchGps() else permLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
                    },
                    modifier = Modifier.fillMaxWidth().testTag("gps_location_button"),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Icon(Icons.Default.MyLocation, contentDescription = null, tint = EmeraldDeep)
                    Spacer(Modifier.width(8.dp))
                    Text(strings.useGpsLocation)
                }
                if (gpsStatus != null) {
                    Text(gpsStatus!!, style = MaterialTheme.typography.bodySmall, color = EmeraldSecondary, modifier = Modifier.padding(top = 4.dp))
                }
            }

            // 6 Prayer Time Rows (with Maghrib golden gradient highlight matching mockups)
            items(prayerRows) { (name, mins, icon) ->
                val isMaghrib = name == strings.maghrib
                val isNext = name == (if (isArabic) bundle.countdown.nextPrayerNameAr else bundle.countdown.nextPrayerNameEn)
                val rowBg = when {
                    isMaghrib -> Brush.horizontalGradient(listOf(PremiumGoldLight, PremiumGold))
                    isNext -> Brush.horizontalGradient(listOf(EmeraldDeep, EmeraldSecondary))
                    else -> Brush.horizontalGradient(listOf(MaterialTheme.colorScheme.surface, MaterialTheme.colorScheme.surface))
                }
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = androidx.compose.ui.graphics.Color.Transparent),
                    border = BorderStroke(1.dp, if (isMaghrib || isNext) PremiumGold else MaterialTheme.colorScheme.outline)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(rowBg)
                            .padding(horizontal = 18.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                icon,
                                contentDescription = name,
                                tint = when {
                                    isMaghrib -> EmeraldDeep
                                    isNext -> PremiumGold
                                    else -> PremiumGoldDark
                                }
                            )
                            Spacer(Modifier.width(12.dp))
                            Text(
                                text = name,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (isNext && !isMaghrib) PureWhite else EmeraldDeep
                            )
                        }
                        Text(
                            text = PrayerTimeCalculator.formatMinutes(mins, isArabic),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (isNext && !isMaghrib) PremiumGold else EmeraldDeep
                        )
                    }
                }
            }

            // City Presets
            item {
                Text(strings.cityLabel, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(6.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PrayerTimeCalculator.cityPresets.forEach { preset ->
                        FilterChip(
                            selected = settings.cityName.equals(preset.nameEn, ignoreCase = true),
                            onClick = { onSelectCity(preset) },
                            label = { Text(if (isArabic) preset.nameAr else preset.nameEn) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = EmeraldDeep,
                                selectedLabelColor = PureWhite
                            )
                        )
                    }
                }
            }

            // Calculation Method & Asr Juristic & Offsets
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(strings.calculationMethod, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            PrayerTimeCalculator.methods.forEach { m ->
                                FilterChip(
                                    selected = settings.method == m.code,
                                    onClick = { onUpdatePrayerSettings(settings.copy(method = m.code)) },
                                    label = { Text(if (isArabic) m.nameAr else m.nameEn) }
                                )
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(
                                selected = settings.asrJuristic == "shafi",
                                onClick = { onUpdatePrayerSettings(settings.copy(asrJuristic = "shafi")) },
                                label = { Text(if (isArabic) "العصر: شافعي" else "Asr: Shafi") }
                            )
                            FilterChip(
                                selected = settings.asrJuristic == "hanafi",
                                onClick = { onUpdatePrayerSettings(settings.copy(asrJuristic = "hanafi")) },
                                label = { Text(if (isArabic) "العصر: حنفي" else "Asr: Hanafi") }
                            )
                        }
                        OffsetStepperRow(
                            label = "${strings.fajr} (${if (isArabic) "تعديل الدقائق" else "Offset"})",
                            value = settings.fajrOffset.toInt()
                        ) { delta ->
                            onUpdatePrayerSettings(settings.copy(fajrOffset = (settings.fajrOffset + delta).coerceIn(-30L, 30L)))
                        }
                        OffsetStepperRow(
                            label = "${strings.maghrib} (${if (isArabic) "تعديل الدقائق" else "Offset"})",
                            value = settings.maghribOffset.toInt()
                        ) { delta ->
                            onUpdatePrayerSettings(settings.copy(maghribOffset = (settings.maghribOffset + delta).coerceIn(-30L, 30L)))
                        }
                    }
                }
            }

            item {
                SponsoredAdCard(
                    placementKey = "prayer_times_footer",
                    isOnline = bundle.isOnline,
                    isArabic = isArabic
                )
            }
        }
    }
}

@Composable
private fun OffsetStepperRow(label: String, value: Int, onDelta: (Int) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium)
        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedButton(onClick = { onDelta(-1) }, contentPadding = PaddingValues(horizontal = 10.dp)) { Text("-1m") }
            Text(" $value m ", fontWeight = FontWeight.Bold)
            OutlinedButton(onClick = { onDelta(1) }, contentPadding = PaddingValues(horizontal = 10.dp)) { Text("+1m") }
        }
    }
}

@Composable
fun QuranHubScreen(
    bundle: DashboardUiBundle,
    strings: AppStrings,
    onJumpToPage: (Int) -> Unit,
    onLogPagesRead: (Int, Int?) -> Unit,
    onAddBookmark: (Int, String) -> Unit,
    onDeleteBookmark: (String) -> Unit,
    onUpdateKhatmaTarget: (Int) -> Unit,
    onBack: (() -> Unit)? = null
) {
    val isArabic = bundle.localState.language == AppLanguage.AR
    val quran = bundle.localState.quranProgress
    val currentPage = quran.currentPage.toInt().coerceIn(1, 604)
    val currentSurah = QuranCatalog.surahByPage(currentPage)
    val currentJuz = QuranCatalog.juzForPage(currentPage)
    val targetPages = (604 * quran.khatmaTarget.toInt()).coerceAtLeast(604)
    val pct = ((quran.totalPagesRead.toFloat() / targetPages.toFloat()) * 100f).toInt().coerceIn(0, 100)
    val remaining = (targetPages - quran.totalPagesRead.toInt()).coerceAtLeast(0)
    val dailyTarget = ceil(targetPages / 30.0).toInt()

    var activeTab by remember { mutableIntStateOf(0) } // 0=Reader, 1=Surahs, 2=Juz, 3=Bookmarks
    var showBookmarkDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        KhutwatiHeader(
            title = strings.quranCardTitle,
            subtitle = "${if (isArabic) currentSurah.nameAr else currentSurah.nameEn} • ${if (isArabic) "صفحة" else "Page"} $currentPage/604",
            onBack = onBack
        )

        TabRow(selectedTabIndex = activeTab, containerColor = MaterialTheme.colorScheme.surface) {
            listOf(
                strings.quranReaderTitle,
                strings.surahsTab,
                strings.juzTab,
                strings.bookmarksTab
            ).forEachIndexed { idx, title ->
                Tab(
                    selected = activeTab == idx,
                    onClick = { activeTab = idx },
                    text = { Text(title, maxLines = 1, fontSize = 12.sp) }
                )
            }
        }

        when (activeTab) {
            0 -> {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Khatma Progress Card matching Mockup 2 Top Right Phone
                    item {
                        Card(
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    CircularProgressRing(
                                        progress = pct / 100f,
                                        centerText = "$pct%",
                                        subLabel = strings.khatmaProgressLabel
                                    )
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text("${strings.pagesReadLabel}: ${quran.totalPagesRead}", fontWeight = FontWeight.Bold)
                                        Text("${strings.pagesRemainingLabel}: $remaining", color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text("${if (isArabic) "هدف اليوم" else "Daily"}: $dailyTarget ${if (isArabic) "صفحة" else "p"}", color = EmeraldSecondary)
                                    }
                                    Image(
                                        painter = painterResource(R.drawable.img_quran_rehal),
                                        contentDescription = null,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.size(64.dp).clip(RoundedCornerShape(12.dp))
                                    )
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    listOf(1, 2, 3).forEach { k ->
                                        FilterChip(
                                            selected = quran.khatmaTarget.toInt() == k,
                                            onClick = { onUpdateKhatmaTarget(k) },
                                            label = { Text("$k ${if (isArabic) "ختمة" else "Khatma"}") },
                                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = EmeraldDeep, selectedLabelColor = PureWhite)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Real 604-Page Interactive Mushaf Reader
                    item {
                        MushafReaderSection(
                            currentPage = currentPage,
                            isArabic = isArabic,
                            isDarkMode = bundle.localState.darkMode,
                            onPageChanged = { newPage -> onJumpToPage(newPage) },
                            onMarkPageRead = { page ->
                                onLogPagesRead(1, (page + 1).coerceAtMost(604))
                            },
                            onBookmarkPage = { page ->
                                if (page != currentPage) onJumpToPage(page)
                                showBookmarkDialog = true
                            }
                        )
                    }

                    item {
                        SponsoredAdCard(
                            placementKey = "quran_footer",
                            isOnline = bundle.isOnline,
                            isArabic = isArabic
                        )
                    }
                }
            }
            1 -> {
                LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(QuranCatalog.allSurahs, key = { it.number }) { surah ->
                        Card(
                            modifier = Modifier.fillMaxWidth().clickable {
                                onJumpToPage(surah.startPage)
                                activeTab = 0
                            },
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Surface(shape = CircleShape, color = EmeraldDeep, modifier = Modifier.size(34.dp)) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text("${surah.number}", color = PremiumGold, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                        }
                                    }
                                    Spacer(Modifier.width(12.dp))
                                    Column {
                                        Text("${surah.nameAr} • ${surah.nameEn}", fontWeight = FontWeight.Bold)
                                        Text("${surah.ayahCount} ${if (isArabic) "آية" else "Ayahs"} • ${if (isArabic) "صفحة" else "p."} ${surah.startPage}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                                QuickStatusChip(if (surah.isMakki) "Makki" else "Madani")
                            }
                        }
                    }
                }
            }
            2 -> {
                LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(QuranCatalog.juzStartPages, key = { it.first }) { (juz, startPage) ->
                        Card(
                            modifier = Modifier.fillMaxWidth().clickable {
                                onJumpToPage(startPage)
                                activeTab = 0
                            },
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (isArabic) "الجزء $juz" else "Juz $juz",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${if (isArabic) "يبدأ من صفحة" else "Starts at Page"} $startPage",
                                    color = EmeraldSecondary
                                )
                            }
                        }
                    }
                }
            }
            3 -> {
                LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(bundle.bookmarks, key = { it.id }) { bm ->
                        Card(
                            modifier = Modifier.fillMaxWidth().clickable {
                                onJumpToPage(bm.page.toInt())
                                activeTab = 0
                            },
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Bookmark, contentDescription = null, tint = PremiumGoldDark)
                                    Spacer(Modifier.width(10.dp))
                                    Column {
                                        Text(bm.label, fontWeight = FontWeight.Bold)
                                        Text("${if (isArabic) "صفحة" else "Page"} ${bm.page}", style = MaterialTheme.typography.bodySmall)
                                    }
                                }
                                IconButton(onClick = { onDeleteBookmark(bm.id) }) {
                                    Icon(Icons.Default.Delete, contentDescription = strings.delete, tint = ErrorRed)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showBookmarkDialog) {
        var label by remember { mutableStateOf("${currentSurah.nameEn} - p.$currentPage") }
        AlertDialog(
            onDismissRequest = { showBookmarkDialog = false },
            title = { Text(strings.addBookmark) },
            text = {
                OutlinedTextField(
                    value = label,
                    onValueChange = { label = it },
                    label = { Text(strings.bookmarksTab) },
                    singleLine = true
                )
            },
            confirmButton = {
                Button(onClick = {
                    onAddBookmark(currentPage, label.ifBlank { "Page $currentPage" })
                    showBookmarkDialog = false
                }) { Text(strings.save) }
            },
            dismissButton = {
                TextButton(onClick = { showBookmarkDialog = false }) { Text(strings.cancel) }
            }
        )
    }
}

@Composable
fun AdhkarAndTasbeehScreen(
    bundle: DashboardUiBundle,
    strings: AppStrings,
    onToggleAdhkar: (String) -> Unit,
    onIncrementTasbeeh: () -> Unit,
    onResetTasbeeh: () -> Unit,
    onBack: () -> Unit
) {
    val isArabic = bundle.localState.language == AppLanguage.AR
    var tab by remember { mutableIntStateOf(0) } // 0=Adhkar, 1=Tasbeeh
    var selectedCategory by remember { mutableStateOf("morning") }
    var tasbeehTarget by remember { mutableIntStateOf(33) }
    var selectedPhraseIndex by remember { mutableIntStateOf(0) }

    val categories = listOf(
        "morning" to strings.morningAdhkar,
        "evening" to strings.eveningAdhkar,
        "after_prayer" to strings.afterPrayerAdhkar,
        "sleeping" to strings.sleepingAdhkar,
        "ramadan" to strings.ramadanDua,
        "general" to strings.generalDua
    )
    val dhikrPhrases = listOf(
        "سُبْحَانَ اللَّهِ" to "SubhanAllah",
        "الْحَمْدُ لِلَّهِ" to "Alhamdulillah",
        "اللَّهُ أَكْبَرُ" to "Allahu Akbar",
        "أَسْتَغْفِرُ اللَّهَ" to "Astaghfirullah",
        "لَا إِلَٰهَ إِلَّا اللَّهُ" to "La ilaha illAllah"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        KhutwatiHeader(
            title = strings.adhkarTitle,
            subtitle = strings.tasbeehTitle,
            onBack = onBack
        )

        TabRow(selectedTabIndex = tab) {
            Tab(selected = tab == 0, onClick = { tab = 0 }, text = { Text(strings.adhkarTitle) })
            Tab(selected = tab == 1, onClick = { tab = 1 }, text = { Text(strings.tasbeehTitle) })
        }

        if (tab == 0) {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(categories) { (key, label) ->
                    FilterChip(
                        selected = selectedCategory == key,
                        onClick = { selectedCategory = key },
                        label = { Text(label, fontWeight = if (selectedCategory == key) FontWeight.Bold else FontWeight.Medium) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = PremiumGold,
                            selectedLabelColor = EmeraldDeep
                        )
                    )
                }
            }

            val items = AdhkarCatalog.items.filter { it.category == selectedCategory }
            val completedIds = bundle.localState.adhkarProgress.completedIds
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(items, key = { it.id }) { item ->
                    val done = item.id in completedIds
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (done) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                            else MaterialTheme.colorScheme.surface
                        ),
                        border = BorderStroke(1.dp, if (done) SuccessGreen else MaterialTheme.colorScheme.outline)
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = item.textAr,
                                style = MaterialTheme.typography.titleLarge,
                                color = EmeraldDeep
                            )
                            Text(
                                text = item.translationEn,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                QuickStatusChip(
                                    text = "${if (isArabic) "التكرار" else "Repeat"}: ${item.repeatCount}x • ${if (isArabic) item.sourceAr else item.sourceEn}"
                                )
                                IconButton(onClick = { onToggleAdhkar(item.id) }) {
                                    Icon(
                                        Icons.Default.CheckCircle,
                                        contentDescription = strings.markDoneBtn,
                                        tint = if (done) SuccessGreen else MaterialTheme.colorScheme.outline
                                    )
                                }
                            }
                        }
                    }
                }
            }
        } else {
            val count = bundle.localState.adhkarProgress.tasbeehCount.toInt()
            val total = bundle.localState.adhkarProgress.totalTasbeeh
            val (arPhrase, enPhrase) = dhikrPhrases[selectedPhraseIndex]

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(dhikrPhrases.indices.toList()) { idx ->
                        val p = dhikrPhrases[idx]
                        FilterChip(
                            selected = selectedPhraseIndex == idx,
                            onClick = { selectedPhraseIndex = idx },
                            label = { Text(if (isArabic) p.first else p.second) },
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = EmeraldDeep, selectedLabelColor = PureWhite)
                        )
                    }
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(arPhrase, style = MaterialTheme.typography.displayLarge, color = EmeraldDeep)
                    Text(enPhrase, style = MaterialTheme.typography.titleMedium, color = EmeraldSecondary)
                    Spacer(Modifier.height(20.dp))
                    CircularProgressRing(
                        progress = ((count % tasbeehTarget).toFloat() / tasbeehTarget.toFloat()).let { if (count > 0 && count % tasbeehTarget == 0) 1f else it },
                        centerText = "$count",
                        subLabel = "/ $tasbeehTarget",
                        size = 180.dp,
                        strokeWidth = 14.dp,
                        activeColor = PremiumGold
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = if (isArabic) "الإجمالي: $total" else "Lifetime Total: $total",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        listOf(33, 99, 100).forEach { target ->
                            FilterChip(
                                selected = tasbeehTarget == target,
                                onClick = { tasbeehTarget = target },
                                label = { Text("$target") },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        IconButton(onClick = onResetTasbeeh) {
                            Icon(Icons.Default.Refresh, contentDescription = strings.resetCounter)
                        }
                    }
                    Button(
                        onClick = onIncrementTasbeeh,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(64.dp)
                            .testTag("tasbeeh_tap_button"),
                        shape = RoundedCornerShape(32.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldDeep, contentColor = PremiumGold)
                    ) {
                        Text(if (isArabic) "سبّح" else "Tap to Count", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
