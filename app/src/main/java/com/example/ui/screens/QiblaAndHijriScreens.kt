package com.example.ui.screens

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.model.AppLanguage
import com.example.domain.services.TactileFeedback
import com.example.ui.DashboardUiBundle
import com.example.ui.components.EmeraldLuxuryBackdrop
import com.example.ui.components.LuxuryTopHeader
import com.example.ui.components.ThreeDEmeraldCard
import com.example.ui.components.ThreeDGoldPillButton
import com.example.ui.components.ThreeDParchmentCard
import com.example.ui.theme.DarkText
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldMidnight
import com.example.ui.theme.EmeraldSecondary
import com.example.ui.theme.GoldBevelShadow
import com.example.ui.theme.GoldSpecular
import com.example.ui.theme.PremiumGold
import com.example.ui.theme.PremiumGoldDark
import com.example.ui.theme.PremiumGoldLight
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SuccessGreen
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

object QiblaMath {
    private const val KAABA_LAT = 21.422487
    private const val KAABA_LON = 39.826206

    fun bearingDegrees(lat: Double, lon: Double): Float {
        val lat1 = Math.toRadians(lat)
        val lat2 = Math.toRadians(KAABA_LAT)
        val dLon = Math.toRadians(KAABA_LON - lon)
        val y = sin(dLon) * cos(lat2)
        val x = cos(lat1) * sin(lat2) - sin(lat1) * cos(lat2) * cos(dLon)
        val brng = Math.toDegrees(atan2(y, x))
        return ((brng + 360.0) % 360.0).toFloat()
    }

    fun cardinalLabel(deg: Float, isArabic: Boolean): String {
        val d = ((deg % 360f) + 360f) % 360f
        return when {
            d < 22.5f || d >= 337.5f -> if (isArabic) "شمال" else "North"
            d < 67.5f -> if (isArabic) "شمال شرق" else "NE"
            d < 112.5f -> if (isArabic) "شرق" else "East"
            d < 157.5f -> if (isArabic) "جنوب شرق" else "SE"
            d < 202.5f -> if (isArabic) "جنوب" else "South"
            d < 247.5f -> if (isArabic) "جنوب غرب" else "SW"
            d < 292.5f -> if (isArabic) "غرب" else "West"
            else -> if (isArabic) "شمال غرب" else "NW"
        }
    }
}

@Composable
fun QiblaCompassScreen(
    bundle: DashboardUiBundle,
    onOpenCitySelector: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val isArabic = bundle.localState.language == AppLanguage.AR
    val ps = bundle.localState.prayerSettings
    val qiblaBearing = remember(ps.latitude, ps.longitude) {
        QiblaMath.bearingDegrees(ps.latitude, ps.longitude)
    }

    var sensorAzimuth by remember { mutableFloatStateOf(0f) }
    var hasSensor by remember { mutableStateOf(false) }

    DisposableEffect(context) {
        val sm = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
        val rotSensor = sm?.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
        val accelSensor = sm?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        val magSensor = sm?.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)
        val gravity = FloatArray(3)
        val geomagnetic = FloatArray(3)
        var hasG = false
        var hasM = false

        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                hasSensor = true
                when (event.sensor.type) {
                    Sensor.TYPE_ROTATION_VECTOR -> {
                        val r = FloatArray(9)
                        val o = FloatArray(3)
                        SensorManager.getRotationMatrixFromVector(r, event.values)
                        SensorManager.getOrientation(r, o)
                        val deg = ((Math.toDegrees(o[0].toDouble()) + 360.0) % 360.0).toFloat()
                        sensorAzimuth = deg
                    }
                    Sensor.TYPE_ACCELEROMETER -> {
                        System.arraycopy(event.values, 0, gravity, 0, 3)
                        hasG = true
                    }
                    Sensor.TYPE_MAGNETIC_FIELD -> {
                        System.arraycopy(event.values, 0, geomagnetic, 0, 3)
                        hasM = true
                    }
                }
                if (rotSensor == null && hasG && hasM) {
                    val r = FloatArray(9)
                    val i = FloatArray(9)
                    if (SensorManager.getRotationMatrix(r, i, gravity, geomagnetic)) {
                        val o = FloatArray(3)
                        SensorManager.getOrientation(r, o)
                        sensorAzimuth = ((Math.toDegrees(o[0].toDouble()) + 360.0) % 360.0).toFloat()
                    }
                }
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }

        if (rotSensor != null) {
            sm.registerListener(listener, rotSensor, SensorManager.SENSOR_DELAY_UI)
        } else {
            if (accelSensor != null) sm.registerListener(listener, accelSensor, SensorManager.SENSOR_DELAY_UI)
            if (magSensor != null) sm.registerListener(listener, magSensor, SensorManager.SENSOR_DELAY_UI)
        }

        onDispose {
            sm?.unregisterListener(listener)
        }
    }

    val dialAngle by animateFloatAsState(
        targetValue = -sensorAzimuth,
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "compass_dial"
    )
    val needleAngle by animateFloatAsState(
        targetValue = qiblaBearing - sensorAzimuth,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "qibla_needle"
    )
    val diff = run {
        val raw = abs(qiblaBearing - sensorAzimuth) % 360f
        if (raw > 180f) 360f - raw else raw
    }
    val aligned = diff <= 6f
    var wasAligned by remember { mutableStateOf(false) }

    LaunchedEffect(aligned) {
        if (aligned && !wasAligned) {
            TactileFeedback.playMilestoneChime(context, bundle.localState.notificationSettings.adhanSoundEnabled)
        }
        wasAligned = aligned
    }

    val bezelGlow by animateColorAsState(
        targetValue = if (aligned) SuccessGreen else PremiumGold,
        label = "qibla_bezel"
    )

    EmeraldLuxuryBackdrop {
        Column(modifier = Modifier.fillMaxSize()) {
            LuxuryTopHeader(
                title = if (isArabic) "القبلة" else "Qibla",
                subtitle = if (isArabic) "بوصلة تحديد اتجاه الكعبة المشرفة" else "3D Interactive Qibla Compass",
                onBack = onBack
            )

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Interactive 3D Qibla Dial matching Screen 07
                item {
                    Box(
                        modifier = Modifier
                            .size(300.dp)
                            .testTag("qibla_compass_dial"),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val cx = size.width / 2f
                            val cy = size.height / 2f
                            val radius = size.minDimension / 2f - 12f

                            // Outer 3D metallic halo
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(bezelGlow.copy(alpha = 0.35f), Color.Transparent),
                                    center = Offset(cx, cy),
                                    radius = radius + 16f
                                ),
                                radius = radius + 16f,
                                center = Offset(cx, cy)
                            )

                            // Metallic Gold Bezel Ring
                            drawCircle(
                                brush = Brush.linearGradient(listOf(GoldSpecular, bezelGlow, PremiumGoldDark)),
                                radius = radius,
                                center = Offset(cx, cy),
                                style = Stroke(width = 18f)
                            )

                            // Dial inner face (Deep Night Emerald sky + Kaaba ground)
                            drawCircle(
                                brush = Brush.verticalGradient(
                                    colors = listOf(
                                        Color(0xFF0A4A3A),
                                        Color(0xFF1A6B54),
                                        Color(0xFF052419)
                                    )
                                ),
                                radius = radius - 10f,
                                center = Offset(cx, cy)
                            )

                            // Rotating tick marks every 15 degrees
                            rotate(degrees = dialAngle, pivot = Offset(cx, cy)) {
                                for (deg in 0 until 360 step 15) {
                                    val rad = Math.toRadians(deg.toDouble())
                                    val isCardinal = deg % 90 == 0
                                    val innerR = radius - (if (isCardinal) 34f else 22f)
                                    val outerR = radius - 12f
                                    drawLine(
                                        color = if (deg == 0) GoldSpecular else PremiumGold.copy(alpha = 0.72f),
                                        start = Offset(cx + innerR * sin(rad).toFloat(), cy - innerR * cos(rad).toFloat()),
                                        end = Offset(cx + outerR * sin(rad).toFloat(), cy - outerR * cos(rad).toFloat()),
                                        strokeWidth = if (isCardinal) 4.5f else 2f,
                                        cap = StrokeCap.Round
                                    )
                                }
                            }

                            // 3D Kaaba cube in the center
                            val kSize = radius * 0.42f
                            val kLeft = cx - kSize / 2f
                            val kTop = cy - kSize / 2f
                            drawRoundRect(
                                brush = Brush.verticalGradient(listOf(Color(0xFF2B2B2B), Color(0xFF0B0B0B))),
                                topLeft = Offset(kLeft, kTop),
                                size = Size(kSize, kSize),
                                cornerRadius = CornerRadius(10f, 10f)
                            )
                            drawRect(
                                brush = Brush.horizontalGradient(listOf(GoldSpecular, PremiumGold, PremiumGoldDark)),
                                topLeft = Offset(kLeft, kTop + kSize * 0.22f),
                                size = Size(kSize, kSize * 0.14f)
                            )
                            drawRoundRect(
                                color = PremiumGold.copy(alpha = 0.85f),
                                topLeft = Offset(kLeft, kTop),
                                size = Size(kSize, kSize),
                                cornerRadius = CornerRadius(10f, 10f),
                                style = Stroke(width = 2.5f)
                            )

                            // Rotating Qibla Golden Needle pointing to Kaaba direction
                            rotate(degrees = needleAngle, pivot = Offset(cx, cy)) {
                                val tipY = cy - radius + 24f
                                val needlePath = Path().apply {
                                    moveTo(cx, tipY)
                                    lineTo(cx - 18f, tipY + 46f)
                                    lineTo(cx, tipY + 34f)
                                    lineTo(cx + 18f, tipY + 46f)
                                    close()
                                }
                                drawPath(
                                    path = needlePath,
                                    brush = Brush.verticalGradient(listOf(GoldSpecular, if (aligned) SuccessGreen else PremiumGold))
                                )
                                drawCircle(
                                    color = GoldSpecular,
                                    radius = 10f,
                                    center = Offset(cx, tipY + 4f)
                                )
                            }
                        }

                        // Cardinal labels around rim
                        Text(
                            text = if (isArabic) "شمال" else "N",
                            color = GoldSpecular,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 15.sp,
                            modifier = Modifier
                                .align(Alignment.TopCenter)
                                .padding(top = 24.dp)
                        )
                        Text(
                            text = if (isArabic) "جنوب" else "S",
                            color = PremiumGoldLight,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(bottom = 24.dp)
                        )
                        Text(
                            text = if (isArabic) "شرق" else "E",
                            color = PremiumGoldLight,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            modifier = Modifier
                                .align(Alignment.CenterEnd)
                                .padding(end = 22.dp)
                        )
                        Text(
                            text = if (isArabic) "غرب" else "W",
                            color = PremiumGoldLight,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            modifier = Modifier
                                .align(Alignment.CenterStart)
                                .padding(start = 22.dp)
                        )
                    }
                }

                // Exact Qibla Bearing & Status
                item {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = if (isArabic) "اتجاه القبلة" else "Qibla Direction",
                            style = MaterialTheme.typography.titleLarge,
                            color = PremiumGoldLight,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "${qiblaBearing.roundToInt()}° ${QiblaMath.cardinalLabel(qiblaBearing, isArabic)}",
                            style = MaterialTheme.typography.displayLarge.copy(fontSize = 36.sp),
                            color = if (aligned) Color(0xFF69F0AE) else GoldSpecular,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Spacer(Modifier.height(6.dp))
                        if (aligned) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = SuccessGreen.copy(alpha = 0.25f),
                                border = BorderStroke(1.2.dp, Color(0xFF69F0AE))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color(0xFF69F0AE), modifier = Modifier.size(20.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = if (isArabic) "أنت متجه الآن نحو القبلة تماماً" else "You are facing the Qibla!",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = PureWhite,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }

                // Location Pill matching Screen 07 bottom
                item {
                    val cityLabel = if (isArabic) bundle.localState.profile.city else ps.cityName
                    ThreeDEmeraldCard(
                        onClick = onOpenCitySelector,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 18.dp, vertical = 16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(Icons.Default.LocationOn, contentDescription = null, tint = PremiumGold, modifier = Modifier.size(26.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = if (isArabic) "موقعك: $cityLabel" else "Your Location: $cityLabel",
                                style = MaterialTheme.typography.titleLarge,
                                color = PureWhite,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                // Manual interactive rotation slider if sensor is absent or for quick calibration test
                item {
                    ThreeDEmeraldCard(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Explore, contentDescription = null, tint = PremiumGold, modifier = Modifier.size(22.dp))
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = if (hasSensor) {
                                        if (isArabic) "البوصلة الحية مفعّلة • يمكنك المعايرة يدوياً" else "Live sensor active • Manual test slider"
                                    } else {
                                        if (isArabic) "تدوير ومعايرة البوصلة يدوياً" else "Rotate & Test Qibla Compass"
                                    },
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = PremiumGoldLight,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            Slider(
                                value = sensorAzimuth,
                                onValueChange = { sensorAzimuth = it },
                                valueRange = 0f..359f,
                                colors = SliderDefaults.colors(
                                    thumbColor = GoldSpecular,
                                    activeTrackColor = PremiumGold,
                                    inactiveTrackColor = EmeraldSecondary
                                )
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun HijriMoonScreen(
    bundle: DashboardUiBundle,
    onOpenImsakiya: () -> Unit,
    onOpenLastTenNights: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val isArabic = bundle.localState.language == AppLanguage.AR
    val cd = bundle.countdown
    val currentDay = cd.hijriDate.day
    val hijriYear = cd.hijriDate.year
    var selectedPhaseIdx by remember { mutableIntStateOf(((currentDay - 1) / 5).coerceIn(0, 5)) }

    val phases = listOf(
        Triple(0.10f, if (isArabic) "هلال بداية الشهر" else "New Crescent", if (isArabic) "الأيام 1 - 5" else "Days 1 - 5"),
        Triple(0.28f, if (isArabic) "الهلال المتزايد" else "Waxing Crescent", if (isArabic) "الأيام 6 - 10" else "Days 6 - 10"),
        Triple(0.52f, if (isArabic) "التربيع الأول" else "First Quarter", if (isArabic) "الأيام 11 - 13" else "Days 11 - 13"),
        Triple(0.95f, if (isArabic) "البدر الكامل" else "Full Moon", if (isArabic) "الأيام 14 - 16" else "Days 14 - 16"),
        Triple(0.48f, if (isArabic) "التربيع الثاني" else "Last Quarter", if (isArabic) "الأيام 17 - 23" else "Days 17 - 23"),
        Triple(0.15f, if (isArabic) "هلال العشر الأواخر" else "Waning Crescent", if (isArabic) "الأيام 24 - 30" else "Days 24 - 30")
    )

    EmeraldLuxuryBackdrop {
        Column(modifier = Modifier.fillMaxSize()) {
            LuxuryTopHeader(
                title = if (isArabic) "التقويم الهجري" else "Hijri Calendar",
                subtitle = if (isArabic) "مراحل القمر والهلال المبارك" else "Crescent & Moon Phases",
                onBack = onBack
            )

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                // Big Golden Crescent + Ramadan Day Banner matching Screen 08
                item {
                    ThreeDEmeraldCard(
                        modifier = Modifier.fillMaxWidth(),
                        cornerRadius = 26.dp
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 22.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "$currentDay",
                                    fontSize = 60.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = GoldSpecular
                                )
                                Text(
                                    text = if (isArabic) "رمضان" else "Ramadan",
                                    style = MaterialTheme.typography.headlineLarge,
                                    color = PureWhite,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "$hijriYear ${if (isArabic) "هـ" else "AH"}",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = PremiumGoldLight,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }

                            // 3D Crescent Canvas
                            Box(
                                modifier = Modifier.size(152.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Canvas(modifier = Modifier.fillMaxSize()) {
                                    val c = Offset(size.width / 2f, size.height / 2f)
                                    val r = size.minDimension * 0.42f
                                    drawCircle(
                                        brush = Brush.radialGradient(
                                            colors = listOf(GoldSpecular.copy(alpha = 0.42f), Color.Transparent),
                                            center = c,
                                            radius = r * 1.45f
                                        ),
                                        radius = r * 1.45f,
                                        center = c
                                    )
                                    drawCircle(
                                        brush = Brush.linearGradient(listOf(GoldSpecular, PremiumGold, PremiumGoldDark)),
                                        radius = r,
                                        center = c
                                    )
                                    drawCircle(
                                        color = EmeraldDeep,
                                        radius = r * 0.88f,
                                        center = Offset(c.x - r * 0.34f, c.y - r * 0.14f)
                                    )
                                }
                            }
                        }
                    }
                }

                // Laylat al-Qadr highlight card matching Screen 08
                item {
                    ThreeDEmeraldCard(
                        onClick = onOpenLastTenNights,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Star, contentDescription = null, tint = GoldSpecular, modifier = Modifier.size(26.dp))
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = if (isArabic) "ليلة القدر" else "Laylat al-Qadr",
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = GoldSpecular,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                            Text(
                                text = if (isArabic) "في العشر الأواخر من رمضان • اضغط لبرنامج العشر" else "In the Last 10 Nights of Ramadan • Tap to open guide",
                                style = MaterialTheme.typography.titleMedium,
                                color = PureWhite,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }

                // Moon Phases Strip matching Screen 08
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .animateContentSize(spring()),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = if (isArabic) "مراحل القمر" else "Moon Phases",
                            style = MaterialTheme.typography.headlineMedium,
                            color = PremiumGoldLight,
                            fontWeight = FontWeight.Bold
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            phases.forEachIndexed { idx, (illumination, _, _) ->
                                val selected = idx == selectedPhaseIdx
                                Box(
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .size(48.dp)
                                        .clip(CircleShape)
                                        .border(
                                            width = if (selected) 2.2.dp else 1.dp,
                                            color = if (selected) GoldSpecular else PremiumGold.copy(alpha = 0.4f),
                                            shape = CircleShape
                                        )
                                        .background(if (selected) EmeraldSecondary else EmeraldMidnight)
                                        .clickable {
                                            TactileFeedback.playTap(context)
                                            selectedPhaseIdx = idx
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Canvas(modifier = Modifier.size(34.dp)) {
                                        val r = size.minDimension / 2f
                                        drawCircle(color = Color(0xFF1A2A24), radius = r)
                                        drawArc(
                                            brush = Brush.verticalGradient(listOf(GoldSpecular, PremiumGold)),
                                            startAngle = if (idx < 3) -90f else 90f,
                                            sweepAngle = 180f * illumination.coerceAtLeast(0.25f) * 2f,
                                            useCenter = true
                                        )
                                    }
                                }
                            }
                        }

                        val (_, phaseName, phaseDays) = phases[selectedPhaseIdx]
                        ThreeDParchmentCard(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.NightsStay, contentDescription = null, tint = EmeraldDeep, modifier = Modifier.size(26.dp))
                                    Spacer(Modifier.width(10.dp))
                                    Text(
                                        text = phaseName,
                                        style = MaterialTheme.typography.titleLarge,
                                        color = DarkText,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Text(
                                    text = phaseDays,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = EmeraldDeep,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                item {
                    ThreeDGoldPillButton(
                        text = if (isArabic) "فتح إمساكية رمضان الكاملة" else "Open Full Ramadan Imsakiya",
                        icon = Icons.Default.CalendarMonth,
                        onClick = onOpenImsakiya,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}
