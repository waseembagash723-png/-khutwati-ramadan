package com.example.ui.screens

import android.Manifest
import android.annotation.SuppressLint
import android.content.pm.PackageManager
import android.location.Geocoder
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.FormatListBulleted
import androidx.compose.material.icons.filled.Headset
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.filled.VolunteerActivism
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.filled.WbTwilight
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.R
import com.example.domain.model.AppLanguage
import com.example.domain.model.CityPreset
import com.example.domain.model.NotificationSettings
import com.example.domain.model.PrayerSettings
import com.example.domain.services.AdhanAudioPlayer
import com.example.domain.services.AdhkarCatalog
import com.example.domain.services.MuezzinCatalog
import com.example.domain.services.QuranAudioPlayer
import com.example.domain.services.PrayerTimeCalculator
import com.example.domain.services.QuranCatalog
import com.example.domain.services.TactileFeedback
import com.example.localization.AppStrings
import com.example.ui.DashboardUiBundle
import com.example.ui.components.CircularProgressRing
import com.example.ui.components.EmeraldLuxuryBackdrop
import com.example.ui.components.LuxuryTopHeader
import com.example.ui.components.MushafReaderSection
import com.example.ui.components.SponsoredAdCard
import com.example.ui.components.ThreeDEmeraldCard
import com.example.ui.components.ThreeDGoldPillButton
import com.example.ui.components.ThreeDParchmentCard
import com.example.ui.theme.DarkText
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldMidnight
import com.example.ui.theme.EmeraldSecondary
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.GoldBevelShadow
import com.example.ui.theme.GoldSpecular
import com.example.ui.theme.PremiumGold
import com.example.ui.theme.PremiumGoldDark
import com.example.ui.theme.PremiumGoldLight
import com.example.ui.theme.PureWhite
import com.example.ui.theme.QuranMushafFontFamily
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.ToggleGreenTrack
import com.google.android.gms.location.LocationServices
import java.util.Locale
import kotlin.math.PI
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.sin

// =========================================================================
// SCREEN 02 — مواقيت الصلاة (3D Prayer Times + City Selector + Countdown + Toggles)
// =========================================================================
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PrayerTimesScreen(
    bundle: DashboardUiBundle,
    strings: AppStrings,
    onSelectCity: (CityPreset) -> Unit,
    onUpdateGpsLocation: (Double, Double, String) -> Unit,
    onUpdatePrayerSettings: (PrayerSettings) -> Unit,
    onToggleAdhanSound: (Boolean) -> Unit = {},
    onSaveNotificationSettings: (NotificationSettings) -> Unit = {},
    onTestMuezzinBell: () -> Unit = {},
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val isArabic = bundle.localState.language == AppLanguage.AR
    val soundOn = bundle.localState.notificationSettings.adhanSoundEnabled
    val adhanPlayback by AdhanAudioPlayer.state.collectAsState()
    val settings = bundle.localState.prayerSettings
    val prayers = bundle.prayerTimes
    val cd = bundle.countdown
    var gpsStatus by remember { mutableStateOf<String?>(null) }
    var showCityPicker by remember { mutableStateOf(false) }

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

    EmeraldLuxuryBackdrop {
        Column(modifier = Modifier.fillMaxSize()) {
            LuxuryTopHeader(
                title = strings.prayerTimesTitle,
                subtitle = if (isArabic) prayers.methodNameAr else prayers.methodNameEn,
                onBack = onBack
            )

            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Crisp Al-Haram al-Makki Hero Banner + City Pill
                item {
                    ThreeDEmeraldCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 24.dp) {
                        Box(modifier = Modifier.fillMaxWidth().height(148.dp)) {
                            Image(
                                painter = painterResource(R.drawable.img_haram_makki),
                                contentDescription = strings.prayerTimesTitle,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize(),
                                alpha = 0.78f
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.verticalGradient(
                                            colors = listOf(
                                                EmeraldMidnight.copy(alpha = 0.35f),
                                                EmeraldDeep.copy(alpha = 0.55f)
                                            )
                                        )
                                    )
                            )
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(14.dp),
                                verticalArrangement = Arrangement.Center,
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = strings.prayerTimesTitle,
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = GoldSpecular,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                Spacer(Modifier.height(10.dp))
                                ThreeDParchmentCard(
                                    onClick = { showCityPicker = true },
                                    cornerRadius = 50.dp
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(Icons.Default.LocationOn, contentDescription = null, tint = EmeraldDeep, modifier = Modifier.size(22.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text(
                                            text = if (isArabic) bundle.localState.profile.city else settings.cityName,
                                            style = MaterialTheme.typography.titleLarge,
                                            color = DarkText,
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                        Spacer(Modifier.width(6.dp))
                                        Icon(Icons.Default.ArrowDropDown, contentDescription = null, tint = EmeraldDeep, modifier = Modifier.size(26.dp))
                                    }
                                }
                            }
                        }
                    }
                }

                // Sapphire & Glowing Gold 6 Prayer Timetable Rows matching Screenshot 02
                item {
                    ThreeDEmeraldCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 24.dp) {
                        Column(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            prayerRows.forEach { (name, mins, icon) ->
                                val isNext = name == (if (isArabic) cd.nextPrayerNameAr else cd.nextPrayerNameEn)
                                Surface(
                                    shape = RoundedCornerShape(18.dp),
                                    color = Color.Transparent,
                                    border = BorderStroke(
                                        1.3.dp,
                                        if (isNext) GoldSpecular else PremiumGold.copy(alpha = 0.35f)
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(18.dp))
                                        .background(
                                            if (isNext) Brush.horizontalGradient(listOf(GoldSpecular, PremiumGold, GoldSpecular))
                                            else Brush.horizontalGradient(listOf(EmeraldDeep, EmeraldSecondary.copy(alpha = 0.85f), EmeraldDeep))
                                        )
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 16.dp, vertical = 13.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                imageVector = icon,
                                                contentDescription = name,
                                                tint = if (isNext) EmeraldMidnight else GoldSpecular,
                                                modifier = Modifier.size(26.dp)
                                            )
                                            Spacer(Modifier.width(12.dp))
                                            Text(
                                                text = name,
                                                style = MaterialTheme.typography.titleLarge,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = if (isNext) EmeraldMidnight else PureWhite
                                            )
                                        }
                                        Text(
                                            text = PrayerTimeCalculator.formatClockMinutes(
                                                mins,
                                                isArabic,
                                                use24Hour = settings.use24HourFormat,
                                                useEasternDigits = settings.useEasternArabicNumerals,
                                                includeSuffix = !settings.use24HourFormat
                                            ),
                                            style = MaterialTheme.typography.titleLarge,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = if (isNext) EmeraldMidnight else GoldSpecular
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Radiant 3D Metallic Gold Countdown Box matching Screenshot 02 ("متبقي على...")
                item {
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = Color.Transparent,
                        border = BorderStroke(1.8.dp, GoldSpecular),
                        shadowElevation = 10.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(24.dp))
                            .background(
                                Brush.verticalGradient(listOf(GoldSpecular, PremiumGold, PremiumGoldDark))
                            )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (isArabic) "متبقي على صلاة ${cd.nextPrayerNameAr}" else "Remaining until ${cd.nextPrayerNameEn}",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = EmeraldMidnight,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = cd.nextPrayerCountdown,
                                    style = MaterialTheme.typography.headlineLarge,
                                    color = EmeraldMidnight,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .size(50.dp)
                                    .clip(CircleShape)
                                    .background(EmeraldMidnight)
                                    .border(1.5.dp, GoldSpecular, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Schedule, contentDescription = null, tint = GoldSpecular, modifier = Modifier.size(28.dp))
                            }
                        }
                    }
                }

                // Two Emerald/Gold Switch Rows matching Screen 02 ("إشعار الأذان" & "إشعار المواقيت")
                item {
                    val notifCfg = bundle.localState.notificationSettings
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        ThreeDEmeraldCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 18.dp) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.NotificationsActive, contentDescription = null, tint = GoldSpecular, modifier = Modifier.size(24.dp))
                                    Spacer(Modifier.width(10.dp))
                                    Text(
                                        text = if (isArabic) "إشعار الأذان والجرس" else "Adhan Sound & Bell",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = PureWhite,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Switch(
                                    checked = notifCfg.adhanSoundEnabled,
                                    onCheckedChange = {
                                        TactileFeedback.playTap(context, it)
                                        onToggleAdhanSound(it)
                                    },
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = PureWhite,
                                        checkedTrackColor = ToggleGreenTrack
                                    )
                                )
                            }
                        }

                        ThreeDEmeraldCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 18.dp) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Schedule, contentDescription = null, tint = GoldSpecular, modifier = Modifier.size(24.dp))
                                    Spacer(Modifier.width(10.dp))
                                    Text(
                                        text = if (isArabic) "إشعار المواقيت" else "Prayer Time Alerts",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = PureWhite,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Switch(
                                    checked = notifCfg.prayersEnabled,
                                    onCheckedChange = {
                                        TactileFeedback.playTap(context, soundOn)
                                        onSaveNotificationSettings(notifCfg.copy(prayersEnabled = it, suhoorEnabled = it))
                                    },
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = PureWhite,
                                        checkedTrackColor = ToggleGreenTrack
                                    )
                                )
                            }
                        }
                    }
                }

                // Al-Haram al-Makki Muezzin Voice Selector & Live Audio Player
                item {
                    val notifCfg = bundle.localState.notificationSettings
                    ThreeDEmeraldCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 20.dp) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.VolumeUp, contentDescription = null, tint = GoldSpecular, modifier = Modifier.size(24.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = if (isArabic) "أصوات المؤذن (هادئة وواضحة)" else "Calm Muezzin Voices",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = GoldSpecular,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                                if (adhanPlayback.isPlaying) {
                                    Surface(
                                        onClick = { AdhanAudioPlayer.stop() },
                                        shape = RoundedCornerShape(50),
                                        color = ErrorRed.copy(alpha = 0.85f),
                                        modifier = Modifier.minimumInteractiveComponentSize()
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(Icons.Default.Stop, contentDescription = null, tint = PureWhite, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text(
                                                text = if (isArabic) "إيقاف" else "Stop",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = PureWhite,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                            }

                            MuezzinCatalog.voices.forEach { voice ->
                                val isSelected = notifCfg.selectedMuezzinId == voice.id
                                val isThisPlaying = adhanPlayback.isPlaying && adhanPlayback.playingMuezzinId == voice.id
                                Surface(
                                    onClick = {
                                        TactileFeedback.playTap(context, soundOn)
                                        onSaveNotificationSettings(notifCfg.copy(selectedMuezzinId = voice.id))
                                    },
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (isSelected) EmeraldDeep.copy(alpha = 0.90f) else EmeraldMidnight.copy(alpha = 0.50f),
                                    border = BorderStroke(
                                        1.2.dp,
                                        if (isSelected) GoldSpecular else PureWhite.copy(alpha = 0.25f)
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .minimumInteractiveComponentSize()
                                        .testTag("muezzin_option_${voice.id}")
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Image(
                                            painter = painterResource(voice.imageResId),
                                            contentDescription = if (isArabic) voice.nameAr else voice.nameEn,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier
                                                .size(42.dp)
                                                .clip(RoundedCornerShape(10.dp))
                                                .border(1.dp, GoldSpecular.copy(alpha = 0.65f), RoundedCornerShape(10.dp))
                                        )
                                        Spacer(Modifier.width(10.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = if (isArabic) voice.nameAr else voice.nameEn,
                                                style = MaterialTheme.typography.titleSmall,
                                                color = if (isSelected) GoldSpecular else PureWhite,
                                                fontWeight = FontWeight.ExtraBold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = if (isArabic) voice.subtitleAr else voice.subtitleEn,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = PremiumGoldLight,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        IconButton(
                                            onClick = { AdhanAudioPlayer.toggle(context, voice.id) },
                                            modifier = Modifier.minimumInteractiveComponentSize()
                                        ) {
                                            Icon(
                                                imageVector = if (isThisPlaying) Icons.Default.Stop else Icons.Default.PlayArrow,
                                                contentDescription = if (isThisPlaying) (if (isArabic) "إيقاف الأذان" else "Stop Adhan") else (if (isArabic) "تشغيل الأذان" else "Play Adhan"),
                                                tint = GoldSpecular,
                                                modifier = Modifier.size(26.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Test Muezzin Bell + GPS Location Button
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        ThreeDGoldPillButton(
                            text = if (isArabic) "اختبار صوت الجرس والمؤذن الآن" else "Test Muezzin Bell Now",
                            icon = Icons.Default.NotificationsActive,
                            onClick = onTestMuezzinBell,
                            modifier = Modifier.fillMaxWidth()
                        )
                        ThreeDEmeraldCard(
                            onClick = {
                                val granted = ContextCompat.checkSelfPermission(
                                    context,
                                    Manifest.permission.ACCESS_COARSE_LOCATION
                                ) == PackageManager.PERMISSION_GRANTED
                                if (granted) fetchGps() else permLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("gps_location_button")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(Icons.Default.MyLocation, contentDescription = null, tint = GoldSpecular, modifier = Modifier.size(22.dp))
                                Spacer(Modifier.width(8.dp))
                                Text(strings.useGpsLocation, style = MaterialTheme.typography.titleMedium, color = PureWhite, fontWeight = FontWeight.Bold)
                            }
                        }
                        if (gpsStatus != null) {
                            Text(gpsStatus!!, style = MaterialTheme.typography.bodyMedium, color = GoldSpecular)
                        }
                    }
                }

                // Calculation Settings Card
                item {
                    ThreeDEmeraldCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 20.dp) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(strings.calculationMethod, style = MaterialTheme.typography.titleMedium, color = GoldSpecular, fontWeight = FontWeight.Bold)
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                PrayerTimeCalculator.methods.forEach { m ->
                                    FilterChip(
                                        selected = settings.method == m.code,
                                        onClick = { onUpdatePrayerSettings(settings.copy(method = m.code)) },
                                        label = { Text(if (isArabic) m.nameAr else m.nameEn) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = PremiumGold,
                                            selectedLabelColor = EmeraldMidnight,
                                            labelColor = PureWhite
                                        )
                                    )
                                }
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

    if (showCityPicker) {
        AlertDialog(
            onDismissRequest = { showCityPicker = false },
            title = { Text(strings.cityLabel, fontWeight = FontWeight.Bold) },
            text = {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(PrayerTimeCalculator.cityPresets) { preset ->
                        val selected = settings.cityName.equals(preset.nameEn, ignoreCase = true)
                        Surface(
                            onClick = {
                                TactileFeedback.playTap(context, soundOn)
                                onSelectCity(preset)
                                showCityPicker = false
                            },
                            shape = RoundedCornerShape(14.dp),
                            color = if (selected) EmeraldDeep else EmeraldSecondary.copy(alpha = 0.25f),
                            border = BorderStroke(1.dp, if (selected) PremiumGold else Color.Transparent),
                            modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize()
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = if (isArabic) "${preset.nameAr} — ${preset.countryAr}" else "${preset.nameEn}, ${preset.countryEn}",
                                    fontWeight = FontWeight.Bold,
                                    color = if (selected) GoldSpecular else PureWhite
                                )
                                if (selected) Icon(Icons.Default.CheckCircle, contentDescription = null, tint = GoldSpecular)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showCityPicker = false }) { Text(strings.cancel) }
            }
        )
    }
}

@Composable
private fun OffsetStepperRow(label: String, value: Int, onDelta: (Int) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = PureWhite)
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Surface(
                onClick = { onDelta(-1) },
                shape = RoundedCornerShape(10.dp),
                color = EmeraldMidnight,
                border = BorderStroke(1.dp, PremiumGold),
                modifier = Modifier.minimumInteractiveComponentSize()
            ) {
                Text("-1m", color = GoldSpecular, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp), fontWeight = FontWeight.Bold)
            }
            Text(" $value m ", fontWeight = FontWeight.Bold, color = GoldSpecular)
            Surface(
                onClick = { onDelta(1) },
                shape = RoundedCornerShape(10.dp),
                color = EmeraldMidnight,
                border = BorderStroke(1.dp, PremiumGold),
                modifier = Modifier.minimumInteractiveComponentSize()
            ) {
                Text("+1m", color = GoldSpecular, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp), fontWeight = FontWeight.Bold)
            }
        }
    }
}

// =========================================================================
// SCREEN 03 — القرآن الكريم (3D Rehal Hero + Action Pills + Index + 604-Page Reader)
// =========================================================================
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
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val isArabic = bundle.localState.language == AppLanguage.AR
    val soundOn = bundle.localState.notificationSettings.adhanSoundEnabled
    val quran = bundle.localState.quranProgress
    val currentPage = quran.currentPage.toInt().coerceIn(1, 604)
    val currentSurah = QuranCatalog.surahByPage(currentPage)
    val targetPages = (604 * quran.khatmaTarget.toInt()).coerceAtLeast(604)
    val pct = ((quran.totalPagesRead.toFloat() / targetPages.toFloat()) * 100f).toInt().coerceIn(0, 100)
    val remaining = (targetPages - quran.totalPagesRead.toInt()).coerceAtLeast(0)
    val dailyTarget = ceil(targetPages / 30.0).toInt()

    // -1 = Luxury 3D Hub (Screenshot 03), 0 = Surahs, 1 = Juz, 2 = Hizb, 3 = Saved, 4 = 604-Page Mushaf Reader, 5 = Search
    var activeTab by remember { mutableIntStateOf(-1) }
    var searchQuery by remember { mutableStateOf("") }
    val audioState by QuranAudioPlayer.state.collectAsState()
    var audioSurahNumber by remember(currentSurah.number, audioState.surahNumber, audioState.hasActiveSession) {
        mutableIntStateOf(if (audioState.hasActiveSession) audioState.surahNumber else currentSurah.number)
    }
    var showBookmarkDialog by remember { mutableStateOf(false) }

    EmeraldLuxuryBackdrop {
        Column(modifier = Modifier.fillMaxSize()) {
            LuxuryTopHeader(
                title = strings.quranCardTitle,
                subtitle = "${if (isArabic) currentSurah.nameAr else currentSurah.nameEn} • ${if (isArabic) "صفحة" else "Page"} $currentPage/604",
                onBack = if (activeTab != -1) {
                    {
                        TactileFeedback.playTap(context, soundOn)
                        activeTab = -1
                    }
                } else onBack,
                trailingAction = {
                    IconButton(
                        onClick = { showBookmarkDialog = true },
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Icon(Icons.Default.Bookmark, contentDescription = strings.addBookmark, tint = GoldSpecular, modifier = Modifier.size(26.dp))
                    }
                }
            )

            if (activeTab == 4) {
                // Full 604-Page Real Uthmani Mushaf Reader Mode
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        ThreeDGoldPillButton(
                            text = if (isArabic) "العودة إلى فهرس القرآن الكريم" else "Back to Holy Quran Hub",
                            icon = Icons.Default.MenuBook,
                            onClick = { activeTab = -1 },
                            modifier = Modifier.fillMaxWidth(),
                            height = 50.dp
                        )
                    }
                    item {
                        ThreeDEmeraldCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 20.dp) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                CircularProgressRing(
                                    progress = pct / 100f,
                                    centerText = "$pct%",
                                    subLabel = strings.khatmaProgressLabel
                                )
                                Column(horizontalAlignment = Alignment.End) {
                                    Text("${strings.pagesReadLabel}: ${quran.totalPagesRead}", fontWeight = FontWeight.Bold, color = PureWhite)
                                    Text("${strings.pagesRemainingLabel}: $remaining", color = PremiumGoldLight)
                                    Text("${if (isArabic) "هدف اليوم" else "Daily"}: $dailyTarget ${if (isArabic) "صفحة" else "p"}", color = GoldSpecular)
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    listOf(1, 2, 3).forEach { k ->
                                        FilterChip(
                                            selected = quran.khatmaTarget.toInt() == k,
                                            onClick = { onUpdateKhatmaTarget(k) },
                                            label = { Text("${k}x") },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = PremiumGold,
                                                selectedLabelColor = EmeraldMidnight,
                                                labelColor = PureWhite
                                            )
                                        )
                                    }
                                }
                            }
                        }
                    }
                    item {
                        MushafReaderSection(
                            currentPage = currentPage,
                            isArabic = isArabic,
                            isDarkMode = bundle.localState.darkMode,
                            onPageChanged = { newPage -> onJumpToPage(newPage) },
                            onMarkPageRead = { page ->
                                TactileFeedback.playBeadClick(context, soundOn)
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
            } else if (activeTab == -1) {
                // Screen 03 Luxury Hub with real ordered Quran streaming
                val activeAudioSurah = QuranCatalog.surahByNumber(audioSurahNumber)
                val activeReciter = QuranAudioPlayer.reciterById(audioState.reciterId)
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Royal Arched Rehal Quran Hero
                    item {
                        ThreeDEmeraldCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 26.dp) {
                            Box(modifier = Modifier.fillMaxWidth().height(210.dp)) {
                                Image(
                                    painter = painterResource(R.drawable.img_quran_rehal),
                                    contentDescription = strings.quranCardTitle,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(
                                            Brush.verticalGradient(
                                                listOf(
                                                    EmeraldMidnight.copy(alpha = 0.25f),
                                                    Color.Transparent,
                                                    EmeraldMidnight.copy(alpha = 0.78f)
                                                )
                                            )
                                        )
                                )
                                Row(
                                    modifier = Modifier
                                        .align(Alignment.BottomCenter)
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(
                                            text = if (isArabic) "ختمة رمضان: $pct%" else "Khatma Progress: $pct%",
                                            style = MaterialTheme.typography.titleLarge,
                                            color = GoldSpecular,
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                        Text(
                                            text = if (isArabic) "${currentSurah.nameAr} • صفحة $currentPage من 604"
                                            else "${currentSurah.nameEn} • Page $currentPage / 604",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = PureWhite,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                    Surface(
                                        shape = CircleShape,
                                        color = EmeraldMidnight.copy(alpha = 0.9f),
                                        border = BorderStroke(1.5.dp, GoldSpecular)
                                    ) {
                                        Text(
                                            text = "$currentPage",
                                            color = GoldSpecular,
                                            fontWeight = FontWeight.ExtraBold,
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Featured 3D Gold Pill: قراءة القرآن (opens full 604-page Mushaf!)
                    item {
                        ThreeDGoldPillButton(
                            text = if (isArabic) "قراءة القرآن (المصحف الكامل)" else "Read Holy Quran (604 Pages)",
                            icon = Icons.Default.MenuBook,
                            onClick = { activeTab = 4 },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("continue_quran_button"),
                            height = 58.dp
                        )
                    }

                    // Glossy Sapphire Action Pills matching Screenshot 03 ("الاستماع", "أجزاء القرآن والسور", "بحث في القرآن", "المفضلة")
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            QuranHubPillRow(
                                title = if (isArabic) {
                                    "الاستماع والتلاوة — سورة ${activeAudioSurah.nameAr} (${activeAudioSurah.number}/114)"
                                } else {
                                    "Listen & Recite — ${activeAudioSurah.nameEn} (${activeAudioSurah.number}/114)"
                                },
                                icon = Icons.Default.Headset,
                                onClick = {
                                    TactileFeedback.playTap(context, soundOn)
                                    QuranAudioPlayer.togglePlayPause(context, activeAudioSurah.number, activeReciter.id)
                                }
                            )
                            QuranHubPillRow(
                                title = if (isArabic) "فهرس السور والأجزاء والأحزاب" else "Surahs, Juz & Hizb Index",
                                icon = Icons.Default.FormatListBulleted,
                                onClick = { activeTab = 0 }
                            )
                            QuranHubPillRow(
                                title = if (isArabic) "بحث في القرآن الكريم" else "Search Surahs & Pages",
                                icon = Icons.Default.Search,
                                onClick = { activeTab = 5 }
                            )
                            QuranHubPillRow(
                                title = if (isArabic) "المفضلة والعلامات (${bundle.bookmarks.size})" else "Saved Bookmarks (${bundle.bookmarks.size})",
                                icon = Icons.Default.Star,
                                onClick = { activeTab = 3 }
                            )
                        }
                    }

                    // Real Online Quran Audio Player Bar (1..114 authentic Surah order + auto-advance)
                    item {
                        ThreeDEmeraldCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 24.dp) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = when {
                                        audioState.isBuffering -> if (isArabic) "جاري تحميل سورة ${activeAudioSurah.nameAr}..." else "Buffering Surah ${activeAudioSurah.nameEn}..."
                                        audioState.isPlaying -> if (isArabic) "تلاوة: سورة ${activeAudioSurah.nameAr} (${activeAudioSurah.number}/114)" else "Playing: ${activeAudioSurah.nameEn} (${activeAudioSurah.number}/114)"
                                        else -> if (isArabic) "مشغل القرآن المرتب: سورة ${activeAudioSurah.nameAr} (${activeAudioSurah.number}/114)" else "Ordered Quran Player: ${activeAudioSurah.nameEn} (${activeAudioSurah.number}/114)"
                                    },
                                    style = MaterialTheme.typography.titleMedium,
                                    color = GoldSpecular,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )

                                Text(
                                    text = if (isArabic) "القارئ: ${activeReciter.nameAr} • تشغيل متسلسل 1←114" else "Reciter: ${activeReciter.nameEn} • Auto order 1→114",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = PremiumGoldLight
                                )

                                // Reciter Picker Chips
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally)
                                ) {
                                    QuranAudioPlayer.reciters.forEach { reciter ->
                                        val selected = reciter.id == audioState.reciterId
                                        Surface(
                                            onClick = {
                                                TactileFeedback.playTap(context, soundOn)
                                                QuranAudioPlayer.selectReciter(context, reciter.id)
                                            },
                                            shape = RoundedCornerShape(50),
                                            color = if (selected) PremiumGold else EmeraldMidnight.copy(alpha = 0.7f),
                                            border = BorderStroke(1.dp, if (selected) GoldSpecular else PureWhite.copy(alpha = 0.25f)),
                                            modifier = Modifier.minimumInteractiveComponentSize()
                                        ) {
                                            Text(
                                                text = if (isArabic) reciter.nameAr else reciter.nameEn.substringAfterLast(' '),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (selected) EmeraldMidnight else PureWhite,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                            )
                                        }
                                    }
                                }

                                val errMsg = if (isArabic) audioState.errorMessageAr else audioState.errorMessageEn
                                if (!errMsg.isNullOrBlank()) {
                                    Text(
                                        text = errMsg,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color(0xFFFFB4AB),
                                        textAlign = TextAlign.Center
                                    )
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceEvenly,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    IconButton(
                                        onClick = {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            TactileFeedback.playTap(context, soundOn)
                                            val prevNum = QuranAudioPlayer.prevSurah(context)
                                            audioSurahNumber = prevNum
                                            onJumpToPage(QuranCatalog.surahByNumber(prevNum).startPage)
                                        },
                                        modifier = Modifier.minimumInteractiveComponentSize()
                                    ) {
                                        Icon(Icons.Default.SkipPrevious, contentDescription = "Previous Surah", tint = PureWhite, modifier = Modifier.size(32.dp))
                                    }

                                    Surface(
                                        onClick = {
                                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                            TactileFeedback.playTap(context, soundOn)
                                            QuranAudioPlayer.togglePlayPause(context, activeAudioSurah.number, activeReciter.id)
                                        },
                                        shape = CircleShape,
                                        color = Color.Transparent,
                                        border = BorderStroke(1.8.dp, GoldSpecular),
                                        shadowElevation = 8.dp,
                                        modifier = Modifier
                                            .size(56.dp)
                                            .clip(CircleShape)
                                            .background(Brush.verticalGradient(listOf(GoldSpecular, PremiumGold, PremiumGoldDark)))
                                            .testTag("quran_audio_play_btn")
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            if (audioState.isBuffering) {
                                                CircularProgressIndicator(
                                                    modifier = Modifier.size(26.dp),
                                                    color = EmeraldMidnight,
                                                    strokeWidth = 3.dp
                                                )
                                            } else {
                                                Icon(
                                                    imageVector = if (audioState.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                                    contentDescription = if (audioState.isPlaying) "Pause" else "Play",
                                                    tint = EmeraldMidnight,
                                                    modifier = Modifier.size(32.dp)
                                                )
                                            }
                                        }
                                    }

                                    IconButton(
                                        onClick = {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            TactileFeedback.playTap(context, soundOn)
                                            val nextNum = QuranAudioPlayer.nextSurah(context)
                                            audioSurahNumber = nextNum
                                            onJumpToPage(QuranCatalog.surahByNumber(nextNum).startPage)
                                        },
                                        modifier = Modifier.minimumInteractiveComponentSize()
                                    ) {
                                        Icon(Icons.Default.SkipNext, contentDescription = "Next Surah", tint = PureWhite, modifier = Modifier.size(32.dp))
                                    }

                                    if (audioState.hasActiveSession) {
                                        IconButton(
                                            onClick = {
                                                TactileFeedback.playTap(context, soundOn)
                                                QuranAudioPlayer.stop()
                                            },
                                            modifier = Modifier
                                                .minimumInteractiveComponentSize()
                                                .testTag("quran_audio_stop_btn")
                                        ) {
                                            Icon(Icons.Default.Stop, contentDescription = "Stop Recitation", tint = GoldSpecular, modifier = Modifier.size(28.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                // Index Mode ("السور", "الأجزاء", "الأحزاب", "المفضلة", "البحث")
                Column(modifier = Modifier.fillMaxSize()) {
                    val tabItems = listOf(
                        if (isArabic) "السور" else "Surahs",
                        if (isArabic) "الأجزاء" else "Juz",
                        if (isArabic) "الأحزاب" else "Hizb",
                        if (isArabic) "المفضلة" else "Saved",
                        if (isArabic) "بحث" else "Search"
                    )
                    val tabIndices = listOf(0, 1, 2, 3, 5)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        tabItems.forEachIndexed { i, label ->
                            val targetTab = tabIndices[i]
                            val selected = activeTab == targetTab
                            Surface(
                                onClick = {
                                    TactileFeedback.playTap(context, soundOn)
                                    activeTab = targetTab
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize(),
                                shape = RoundedCornerShape(50),
                                color = if (selected) PremiumGold else EmeraldDeep,
                                border = BorderStroke(1.2.dp, if (selected) GoldSpecular else PremiumGold.copy(alpha = 0.45f))
                            ) {
                                Text(
                                    text = label,
                                    textAlign = TextAlign.Center,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (selected) EmeraldMidnight else PureWhite,
                                    maxLines = 1,
                                    modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp)
                                )
                            }
                        }
                    }

                    if (activeTab == 5) {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            placeholder = {
                                Text(
                                    if (isArabic) "ابحث باسم السورة أو رقمها..." else "Search Surah name or number...",
                                    color = PremiumGoldLight
                                )
                            },
                            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = GoldSpecular) },
                            singleLine = true,
                            shape = RoundedCornerShape(18.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 4.dp)
                        )
                    }

                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        when (activeTab) {
                            0, 5 -> {
                                val list = if (activeTab == 5 && searchQuery.isNotBlank()) {
                                    val q = searchQuery.trim()
                                    QuranCatalog.allSurahs.filter {
                                        it.nameAr.contains(q) || it.nameEn.contains(q, ignoreCase = true) || "${it.number}" == q
                                    }
                                } else {
                                    QuranCatalog.allSurahs
                                }
                                items(list, key = { it.number }) { surah ->
                                    ThreeDEmeraldCard(
                                        onClick = {
                                            onJumpToPage(surah.startPage)
                                            activeTab = 4
                                        },
                                        cornerRadius = 16.dp
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 14.dp, vertical = 12.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(38.dp)
                                                        .clip(CircleShape)
                                                        .background(PremiumGold)
                                                        .border(1.2.dp, GoldSpecular, CircleShape),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Text(
                                                        text = "${surah.number}",
                                                        color = EmeraldMidnight,
                                                        fontWeight = FontWeight.ExtraBold,
                                                        fontSize = 13.sp
                                                    )
                                                }
                                                Spacer(Modifier.width(12.dp))
                                                Column {
                                                    Text(
                                                        text = if (isArabic) surah.nameAr else "${surah.nameEn} (${surah.nameAr})",
                                                        style = MaterialTheme.typography.titleLarge,
                                                        color = PureWhite,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                    Text(
                                                        text = "${surah.ayahCount} ${if (isArabic) "آية" else "Ayahs"} • ${if (isArabic) "ص" else "p."} ${surah.startPage}",
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = PremiumGoldLight
                                                    )
                                                }
                                            }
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
                            1 -> {
                                items(QuranCatalog.juzStartPages, key = { it.first }) { (juz, startPage) ->
                                    ThreeDEmeraldCard(
                                        onClick = {
                                            onJumpToPage(startPage)
                                            activeTab = 4
                                        },
                                        cornerRadius = 16.dp
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 16.dp, vertical = 14.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(36.dp)
                                                        .clip(CircleShape)
                                                        .background(PremiumGold)
                                                        .border(1.dp, GoldSpecular, CircleShape),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Text("$juz", color = EmeraldMidnight, fontWeight = FontWeight.ExtraBold)
                                                }
                                                Spacer(Modifier.width(12.dp))
                                                Text(
                                                    text = if (isArabic) "الجزء $juz" else "Juz $juz",
                                                    style = MaterialTheme.typography.titleLarge,
                                                    color = PureWhite,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                            Text(
                                                text = "${if (isArabic) "صفحة" else "Page"} $startPage",
                                                color = GoldSpecular,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                            }
                            2 -> {
                                val hizbList = (1..60).map { h ->
                                    val approxPage = (((h - 1) * 604) / 60 + 1).coerceIn(1, 604)
                                    h to approxPage
                                }
                                items(hizbList, key = { it.first }) { (hizb, page) ->
                                    ThreeDEmeraldCard(
                                        onClick = {
                                            onJumpToPage(page)
                                            activeTab = 4
                                        },
                                        cornerRadius = 16.dp
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 16.dp, vertical = 14.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = if (isArabic) "الحزب $hizb" else "Hizb $hizb",
                                                style = MaterialTheme.typography.titleLarge,
                                                color = PureWhite,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                text = "${if (isArabic) "صفحة" else "Page"} $page",
                                                color = GoldSpecular,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                            }
                            3 -> {
                                if (bundle.bookmarks.isEmpty()) {
                                    item {
                                        ThreeDParchmentCard(modifier = Modifier.fillMaxWidth()) {
                                            Text(
                                                text = if (isArabic) "لا توجد علامات مرجعية محفوظة بعد. افتح أي صفحة واضغط أيقونة العلامة لحفظها." else "No bookmarks yet. Open any page and tap the bookmark icon.",
                                                color = DarkText,
                                                modifier = Modifier.padding(18.dp),
                                                style = MaterialTheme.typography.titleMedium
                                            )
                                        }
                                    }
                                } else {
                                    items(bundle.bookmarks, key = { it.id }) { bm ->
                                        ThreeDEmeraldCard(
                                            onClick = {
                                                onJumpToPage(bm.page.toInt())
                                                activeTab = 4
                                            },
                                            cornerRadius = 16.dp
                                        ) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(14.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    Icon(Icons.Default.Bookmark, contentDescription = null, tint = GoldSpecular)
                                                    Spacer(Modifier.width(10.dp))
                                                    Column {
                                                        Text(bm.label, fontWeight = FontWeight.Bold, color = PureWhite)
                                                        Text("${if (isArabic) "صفحة" else "Page"} ${bm.page}", style = MaterialTheme.typography.bodySmall, color = PremiumGoldLight)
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

                    Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
                        ThreeDGoldPillButton(
                            text = if (isArabic) "قراءة المصحف (ص $currentPage)" else "Read Mushaf (Page $currentPage)",
                            icon = Icons.Default.MenuBook,
                            onClick = { activeTab = 4 },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }

    if (showBookmarkDialog) {
        var label by remember { mutableStateOf("${currentSurah.nameAr} - ص $currentPage") }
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
private fun QuranHubPillRow(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit
) {
    ThreeDEmeraldCard(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 24.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Icon(icon, contentDescription = null, tint = GoldSpecular, modifier = Modifier.size(26.dp))
                Spacer(Modifier.width(12.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = PureWhite,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = GoldSpecular, modifier = Modifier.size(24.dp))
        }
    }
}

// =========================================================================
// SCREEN 04 — الأذكار والأدعية (Warm Parchment Card + - / + Counter + Favorites)
// =========================================================================
@Composable
fun AdhkarAndTasbeehScreen(
    bundle: DashboardUiBundle,
    strings: AppStrings,
    onToggleAdhkar: (String) -> Unit,
    onIncrementTasbeeh: () -> Unit,
    onResetTasbeeh: () -> Unit,
    onSendSalawatTest: () -> Unit = {},
    onOpenElectronicTasbeeh: () -> Unit = {},
    onBack: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val isArabic = bundle.localState.language == AppLanguage.AR
    val soundOn = bundle.localState.notificationSettings.adhanSoundEnabled

    var selectedCategory by remember { mutableStateOf("morning") }
    var currentIndex by remember { mutableIntStateOf(0) }
    val itemCounters = remember { mutableStateMapOf<String, Int>() }

    val categories = listOf(
        "morning" to strings.morningAdhkar,
        "evening" to strings.eveningAdhkar,
        "salawat" to (if (isArabic) "الصلاة على النبي ﷺ" else "Salawat ﷺ"),
        "after_prayer" to strings.afterPrayerAdhkar,
        "sleeping" to strings.sleepingAdhkar,
        "ramadan" to strings.ramadanDua
    )

    val filtered = remember(selectedCategory) {
        AdhkarCatalog.items.filter { it.category == selectedCategory }
    }
    val safeIndex = currentIndex.coerceIn(0, (filtered.size - 1).coerceAtLeast(0))
    val activeDhikr = filtered.getOrNull(safeIndex)
    val completedIds = bundle.localState.adhkarProgress.completedIds

    EmeraldLuxuryBackdrop {
        Column(modifier = Modifier.fillMaxSize()) {
            LuxuryTopHeader(
                title = if (isArabic) "الأذكار والأدعية" else "Adhkar & Duas",
                subtitle = if (isArabic) "اختر الذكر وتابع التكرار بكل سهولة" else "Organized Adhkar with tactile counter",
                onBack = onBack,
                trailingAction = {
                    IconButton(
                        onClick = onSendSalawatTest,
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Icon(
                            Icons.Default.NotificationsActive,
                            contentDescription = "Salawat Reminder",
                            tint = GoldSpecular,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                }
            )

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Praying Hands & Lantern Twilight Hero matching Screenshot 04
                item {
                    ThreeDEmeraldCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 24.dp) {
                        Box(modifier = Modifier.fillMaxWidth().height(152.dp)) {
                            Image(
                                painter = painterResource(R.drawable.img_ramadan_lantern),
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.verticalGradient(
                                            listOf(
                                                EmeraldMidnight.copy(alpha = 0.25f),
                                                EmeraldMidnight.copy(alpha = 0.80f)
                                            )
                                        )
                                    )
                            )
                            Row(
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Text(
                                        text = if (isArabic) "الأذكار والأدعية" else "Daily Adhkar & Duas",
                                        style = MaterialTheme.typography.headlineMedium,
                                        color = GoldSpecular,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                    Text(
                                        text = if (isArabic) "حصن المسلم اليومي والصلاة على النبي ﷺ" else "Morning, Evening & Salawat ﷺ",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = PureWhite
                                    )
                                }
                                Surface(
                                    onClick = {
                                        TactileFeedback.playTap(context, soundOn)
                                        onOpenElectronicTasbeeh()
                                    },
                                    shape = RoundedCornerShape(50),
                                    color = PremiumGold,
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) {
                                    Text(
                                        text = if (isArabic) "السبحة 3D" else "3D Tasbeeh",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = EmeraldMidnight,
                                        fontWeight = FontWeight.ExtraBold,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // Pearl-Cream Stacked Category Pills matching Screenshot 04!
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        categories.forEach { (key, label) ->
                            val selected = selectedCategory == key
                            val catIcon = when (key) {
                                "morning" -> Icons.Default.WbSunny
                                "evening" -> Icons.Default.NightsStay
                                "salawat" -> Icons.Default.Star
                                "after_prayer" -> Icons.Default.Schedule
                                "sleeping" -> Icons.Default.NightsStay
                                else -> Icons.Default.VolunteerActivism
                            }
                            if (selected) {
                                Surface(
                                    onClick = {
                                        TactileFeedback.playTap(context, soundOn)
                                    },
                                    shape = RoundedCornerShape(24.dp),
                                    color = Color.Transparent,
                                    border = BorderStroke(1.6.dp, GoldSpecular),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(24.dp))
                                        .background(Brush.horizontalGradient(listOf(GoldSpecular, PremiumGold, GoldSpecular)))
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 18.dp, vertical = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(catIcon, contentDescription = null, tint = EmeraldMidnight, modifier = Modifier.size(24.dp))
                                            Spacer(Modifier.width(10.dp))
                                            Text(
                                                text = label,
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = EmeraldMidnight
                                            )
                                        }
                                        Text(
                                            text = "${filtered.size}",
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = EmeraldMidnight
                                        )
                                    }
                                }
                            } else {
                                ThreeDParchmentCard(
                                    onClick = {
                                        selectedCategory = key
                                        currentIndex = 0
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                    cornerRadius = 24.dp
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 18.dp, vertical = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(catIcon, contentDescription = null, tint = EmeraldDeep, modifier = Modifier.size(22.dp))
                                            Spacer(Modifier.width(10.dp))
                                            Text(
                                                text = label,
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = DarkText
                                            )
                                        }
                                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = EmeraldDeep, modifier = Modifier.size(22.dp))
                                    }
                                }
                            }
                        }
                    }
                }

                // Featured Parchment Dhikr Card + Stepper Counter matching Screen 04!
                if (activeDhikr != null) {
                    val countNow = itemCounters[activeDhikr.id] ?: activeDhikr.repeatCount
                    val isFav = activeDhikr.id in completedIds

                    item {
                        ThreeDParchmentCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .animateContentSize(spring(stiffness = Spring.StiffnessMediumLow)),
                            cornerRadius = 24.dp
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    IconButton(
                                        onClick = {
                                            TactileFeedback.playTap(context, soundOn)
                                            currentIndex = if (safeIndex > 0) safeIndex - 1 else (filtered.size - 1)
                                        },
                                        modifier = Modifier.minimumInteractiveComponentSize()
                                    ) {
                                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Previous", tint = EmeraldDeep, modifier = Modifier.size(30.dp))
                                    }
                                    Text(
                                        text = "${safeIndex + 1} / ${filtered.size}",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = EmeraldDeep,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                    IconButton(
                                        onClick = {
                                            TactileFeedback.playTap(context, soundOn)
                                            currentIndex = (safeIndex + 1) % filtered.size.coerceAtLeast(1)
                                        },
                                        modifier = Modifier.minimumInteractiveComponentSize()
                                    ) {
                                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Next", tint = EmeraldDeep, modifier = Modifier.size(30.dp))
                                    }
                                }

                                Text(
                                    text = activeDhikr.textAr,
                                    fontFamily = QuranMushafFontFamily,
                                    fontSize = 25.sp,
                                    lineHeight = 40.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = DarkText,
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    text = activeDhikr.translationEn,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = EmeraldDeep,
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    text = if (isArabic) activeDhikr.sourceAr else activeDhikr.sourceEn,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = PremiumGoldDark,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    // Counter Control Box ("عدد التسبيح  -  33  +" + "إضافة إلى المفضلة ★") matching Screen 04
                    item {
                        ThreeDEmeraldCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 22.dp) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Text(
                                    text = if (isArabic) "عدد التسبيح (اضغط للتكرار)" else "Dhikr Counter",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = PremiumGoldLight,
                                    fontWeight = FontWeight.Bold
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceEvenly,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(
                                        onClick = {
                                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                            TactileFeedback.playBeadClick(context, soundOn)
                                            val next = (countNow - 1).coerceAtLeast(0)
                                            itemCounters[activeDhikr.id] = next
                                            onIncrementTasbeeh()
                                            if (next == 0) {
                                                TactileFeedback.playMilestoneChime(context, soundOn)
                                                if (!isFav) onToggleAdhkar(activeDhikr.id)
                                            }
                                        },
                                        shape = CircleShape,
                                        color = PremiumGold,
                                        border = BorderStroke(1.5.dp, GoldSpecular),
                                        modifier = Modifier.size(54.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(Icons.Default.Remove, contentDescription = "Decrement", tint = EmeraldMidnight, modifier = Modifier.size(30.dp))
                                        }
                                    }

                                    Text(
                                        text = "$countNow",
                                        fontSize = 44.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = GoldSpecular
                                    )

                                    Surface(
                                        onClick = {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            TactileFeedback.playBeadClick(context, soundOn)
                                            itemCounters[activeDhikr.id] = countNow + 1
                                            onIncrementTasbeeh()
                                        },
                                        shape = CircleShape,
                                        color = PremiumGold,
                                        border = BorderStroke(1.5.dp, GoldSpecular),
                                        modifier = Modifier.size(54.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(Icons.Default.Add, contentDescription = "Increment", tint = EmeraldMidnight, modifier = Modifier.size(30.dp))
                                        }
                                    }
                                }

                                ThreeDGoldPillButton(
                                    text = if (isFav) {
                                        if (isArabic) "في المفضلة ★ (تم الحفظ)" else "Saved in Favorites ★"
                                    } else {
                                        if (isArabic) "إضافة إلى المفضلة ★" else "Add to Favorites ★"
                                    },
                                    icon = if (isFav) Icons.Default.Star else Icons.Default.StarBorder,
                                    onClick = { onToggleAdhkar(activeDhikr.id) },
                                    modifier = Modifier.fillMaxWidth(),
                                    height = 52.dp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// =========================================================================
// SCREEN 05 — السبحة الإلكترونية (3D Interactive Golden Rosary Beads!)
// =========================================================================
@Composable
fun ElectronicTasbeehScreen(
    bundle: DashboardUiBundle,
    strings: AppStrings,
    onIncrementTasbeeh: () -> Unit,
    onResetTasbeeh: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val isArabic = bundle.localState.language == AppLanguage.AR
    val soundOn = bundle.localState.notificationSettings.adhanSoundEnabled

    val count = bundle.localState.adhkarProgress.tasbeehCount.toInt()
    val totalLifetime = bundle.localState.adhkarProgress.totalTasbeeh
    var tasbeehTarget by remember { mutableIntStateOf(100) }
    var selectedPhraseIdx by remember { mutableIntStateOf(0) }

    val phrases = listOf(
        "سُبْحَانَ اللَّهِ" to "SubhanAllah",
        "الْحَمْدُ لِلَّهِ" to "Alhamdulillah",
        "اللَّهُ أَكْبَرُ" to "Allahu Akbar",
        "لَا إِلَٰهَ إِلَّا اللَّهُ" to "La ilaha illAllah",
        "اللَّهُمَّ صَلِّ عَلَى مُحَمَّدٍ ﷺ" to "Allahumma Salli 'ala Muhammad ﷺ",
        "أَسْتَغْفِرُ اللَّهَ الْعَظِيمَ" to "Astaghfirullah al-Azim"
    )

    val beadCount = 33
    val activeBeadIndex = count % beadCount
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val orbScale by animateFloatAsState(
        targetValue = if (pressed) 0.94f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMedium, dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "tasbeeh_orb_scale"
    )

    EmeraldLuxuryBackdrop {
        Column(modifier = Modifier.fillMaxSize()) {
            LuxuryTopHeader(
                title = if (isArabic) "السبحة الإلكترونية" else "Electronic Tasbeeh",
                subtitle = if (isArabic) "الإجمالي الكلي: $totalLifetime تسبيحة" else "Lifetime Total: $totalLifetime",
                onBack = onBack
            )

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // 3D Interactive Rosary Beads on Sapphire Dais with Golden Tassel matching Screenshot 05!
                item {
                    Box(
                        modifier = Modifier
                            .size(292.dp)
                            .graphicsLayer {
                                scaleX = orbScale
                                scaleY = orbScale
                            }
                            .clip(CircleShape)
                            .clickable(
                                interactionSource = interactionSource,
                                indication = androidx.compose.material3.ripple(color = GoldSpecular)
                            ) {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                if ((count + 1) % tasbeehTarget == 0) {
                                    TactileFeedback.playMilestoneChime(context, soundOn)
                                } else {
                                    TactileFeedback.playBeadClick(context, soundOn)
                                }
                                onIncrementTasbeeh()
                            }
                            .testTag("tasbeeh_tap_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val cx = size.width / 2f
                            val cy = size.height * 0.45f
                            val ringR = size.minDimension * 0.36f

                            // Soft 3D dais glow beneath rosary
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(PremiumGold.copy(alpha = 0.25f), EmeraldSecondary.copy(alpha = 0.15f), Color.Transparent),
                                    center = Offset(cx, cy),
                                    radius = ringR * 1.32f
                                ),
                                radius = ringR * 1.32f,
                                center = Offset(cx, cy)
                            )

                            // Golden cord ring under beads
                            drawCircle(
                                color = PremiumGoldDark.copy(alpha = 0.75f),
                                radius = ringR,
                                center = Offset(cx, cy),
                                style = androidx.compose.ui.graphics.drawscope.Stroke(width = 4.5f)
                            )

                            // Inner 3D dark sapphire jewel orb
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(EmeraldSecondary, EmeraldDeep, EmeraldMidnight),
                                    center = Offset(cx, cy),
                                    radius = ringR * 0.78f
                                ),
                                radius = ringR * 0.72f,
                                center = Offset(cx, cy)
                            )
                            drawCircle(
                                brush = Brush.linearGradient(listOf(GoldSpecular, PremiumGold, PremiumGoldDark)),
                                radius = ringR * 0.72f,
                                center = Offset(cx, cy),
                                style = androidx.compose.ui.graphics.drawscope.Stroke(width = 4f)
                            )

                            // Hanging 3D Golden Tassel at the bottom of the rosary
                            val tTop = cy + ringR + 12f
                            drawCircle(
                                brush = Brush.radialGradient(listOf(GoldSpecular, PremiumGold, PremiumGoldDark)),
                                radius = 11f,
                                center = Offset(cx, tTop)
                            )
                            for (strand in -3..3) {
                                drawLine(
                                    brush = Brush.verticalGradient(listOf(GoldSpecular, PremiumGold, PremiumGoldDark)),
                                    start = Offset(cx + strand * 1.8f, tTop + 6f),
                                    end = Offset(cx + strand * 5.2f, tTop + 44f),
                                    strokeWidth = 3.2f,
                                    cap = StrokeCap.Round
                                )
                            }

                            // 33 3D Golden Beads around the circle
                            for (i in 0 until beadCount) {
                                val angle = (2.0 * PI * i / beadCount) - PI / 2.0
                                val bx = cx + ringR * cos(angle).toFloat()
                                val by = cy + ringR * sin(angle).toFloat()
                                val isActive = i == activeBeadIndex
                                val isPassed = i < activeBeadIndex
                                val r = if (isActive) 15.5f else 11.5f

                                if (isActive) {
                                    drawCircle(
                                        brush = Brush.radialGradient(
                                            colors = listOf(GoldSpecular.copy(alpha = 0.8f), Color.Transparent),
                                            center = Offset(bx, by),
                                            radius = 28f
                                        ),
                                        radius = 28f,
                                        center = Offset(bx, by)
                                    )
                                }

                                drawCircle(
                                    brush = Brush.radialGradient(
                                        colors = when {
                                            isActive -> listOf(PureWhite, GoldSpecular, PremiumGold)
                                            isPassed -> listOf(GoldSpecular, PremiumGold, PremiumGoldDark)
                                            else -> listOf(PremiumGoldLight.copy(alpha = 0.65f), PremiumGoldDark, GoldBevelShadow)
                                        },
                                        center = Offset(bx - r * 0.3f, by - r * 0.3f),
                                        radius = r * 1.4f
                                    ),
                                    radius = r,
                                    center = Offset(bx, by)
                                )
                            }
                        }

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(bottom = 26.dp)
                        ) {
                            Text(
                                text = "$count",
                                fontSize = 54.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = PureWhite
                            )
                            Text(
                                text = if (isArabic) "اضغط للتسبيح" else "Tap to Count",
                                style = MaterialTheme.typography.labelLarge,
                                color = GoldSpecular,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                // Glowing (-), إعادة تعيين / تصفير, (+) Controls matching Screenshot 05!
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                TactileFeedback.playTap(context, soundOn)
                                onResetTasbeeh()
                            },
                            shape = CircleShape,
                            color = Color.Transparent,
                            border = BorderStroke(1.6.dp, GoldSpecular),
                            shadowElevation = 8.dp,
                            modifier = Modifier
                                .size(58.dp)
                                .clip(CircleShape)
                                .background(Brush.verticalGradient(listOf(GoldSpecular, PremiumGold, PremiumGoldDark)))
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Default.Remove, contentDescription = "Reset Step", tint = EmeraldMidnight, modifier = Modifier.size(30.dp))
                            }
                        }

                        ThreeDGoldPillButton(
                            text = if (isArabic) "إعادة تعيين" else "Reset",
                            icon = Icons.Default.Refresh,
                            onClick = {
                                TactileFeedback.playTap(context, soundOn)
                                onResetTasbeeh()
                            },
                            modifier = Modifier.weight(1f).padding(horizontal = 14.dp),
                            height = 54.dp
                        )

                        Surface(
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                if ((count + 1) % tasbeehTarget == 0) {
                                    TactileFeedback.playMilestoneChime(context, soundOn)
                                } else {
                                    TactileFeedback.playBeadClick(context, soundOn)
                                }
                                onIncrementTasbeeh()
                            },
                            shape = CircleShape,
                            color = Color.Transparent,
                            border = BorderStroke(1.6.dp, GoldSpecular),
                            shadowElevation = 8.dp,
                            modifier = Modifier
                                .size(58.dp)
                                .clip(CircleShape)
                                .background(Brush.verticalGradient(listOf(GoldSpecular, PremiumGold, PremiumGoldDark)))
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Default.Add, contentDescription = "Increment", tint = EmeraldMidnight, modifier = Modifier.size(30.dp))
                            }
                        }
                    }
                }

                // Suggested Adhkar Selector matching Screen 05 ("أذكار مقترحة: < سبحان الله >")
                item {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = if (isArabic) "أذكار مقترحة" else "Suggested Adhkar",
                            style = MaterialTheme.typography.titleLarge,
                            color = PremiumGoldLight,
                            fontWeight = FontWeight.Bold
                        )
                        ThreeDEmeraldCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 28.dp) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                IconButton(
                                    onClick = {
                                        TactileFeedback.playTap(context, soundOn)
                                        selectedPhraseIdx = if (selectedPhraseIdx > 0) selectedPhraseIdx - 1 else phrases.lastIndex
                                    },
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) {
                                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Previous", tint = GoldSpecular, modifier = Modifier.size(30.dp))
                                }
                                Column(
                                    modifier = Modifier.weight(1f),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = if (isArabic) phrases[selectedPhraseIdx].first else phrases[selectedPhraseIdx].second,
                                        style = MaterialTheme.typography.headlineMedium,
                                        color = PureWhite,
                                        fontWeight = FontWeight.ExtraBold,
                                        textAlign = TextAlign.Center,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        TactileFeedback.playTap(context, soundOn)
                                        selectedPhraseIdx = (selectedPhraseIdx + 1) % phrases.size
                                    },
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) {
                                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Next", tint = GoldSpecular, modifier = Modifier.size(30.dp))
                                }
                            }
                        }
                    }
                }

                // Target Chips + Glowing Progress Bar ("33 / 100") matching Screen 05
                item {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(33, 99, 100).forEach { target ->
                                Surface(
                                    onClick = {
                                        TactileFeedback.playTap(context, soundOn)
                                        tasbeehTarget = target
                                    },
                                    shape = RoundedCornerShape(50),
                                    color = if (tasbeehTarget == target) PremiumGold else EmeraldDeep,
                                    border = BorderStroke(1.2.dp, PremiumGold),
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) {
                                    Text(
                                        text = "$target",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = if (tasbeehTarget == target) EmeraldMidnight else PureWhite,
                                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp)
                                    )
                                }
                            }
                        }

                        val cycleVal = if (count > 0 && count % tasbeehTarget == 0) tasbeehTarget else count % tasbeehTarget
                        LinearProgressIndicator(
                            progress = { cycleVal.toFloat() / tasbeehTarget.toFloat() },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(14.dp)
                                .clip(RoundedCornerShape(7.dp)),
                            color = GoldSpecular,
                            trackColor = EmeraldMidnight
                        )
                        Text(
                            text = "$tasbeehTarget / $cycleVal",
                            style = MaterialTheme.typography.titleLarge,
                            color = PureWhite,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }
        }
    }
}
