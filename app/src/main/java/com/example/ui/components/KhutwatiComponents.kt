package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.EventRepeat
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.Work
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.model.AppLanguage
import com.example.domain.model.DailyScheduleItem
import com.example.domain.model.ScheduleStatus
import com.example.domain.services.PrayerTimeCalculator
import com.example.localization.AppStrings
import com.example.ui.theme.DarkText
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldMidnight
import com.example.ui.theme.EmeraldSecondary
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.GoldParchmentTop
import com.example.ui.theme.GoldSpecular
import com.example.ui.theme.PremiumGold
import com.example.ui.theme.PremiumGoldDark
import com.example.ui.theme.PremiumGoldLight
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SecondaryText
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.WarmIvory
import com.example.ui.theme.WarningAmber
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun IslamicGeometricOverlay(
    modifier: Modifier = Modifier,
    lineColor: Color = PremiumGold.copy(alpha = 0.14f)
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val step = 120f
        var x = 0f
        while (x <= w + step) {
            var y = 0f
            while (y <= h + step) {
                val r = 34f
                val path = Path()
                for (i in 0 until 8) {
                    val angle = Math.toRadians((i * 45).toDouble())
                    val px = x + r * cos(angle).toFloat()
                    val py = y + r * sin(angle).toFloat()
                    if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
                }
                path.close()
                drawPath(path, color = lineColor, style = Stroke(width = 1.4f))
                y += step
            }
            x += step
        }
    }
}

@Composable
fun KhutwatiHeader(
    title: String,
    subtitle: String? = null,
    onBack: (() -> Unit)? = null,
    trailingAction: (@Composable () -> Unit)? = null
) {
    LuxuryTopHeader(
        title = title,
        subtitle = subtitle,
        onBack = onBack,
        trailingAction = trailingAction
    )
}

@Composable
fun GoldPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ImageVector? = null
) {
    ThreeDGoldPillButton(
        text = text,
        onClick = onClick,
        modifier = modifier,
        icon = icon,
        enabled = enabled,
        height = 56.dp
    )
}

@Composable
fun CircularProgressRing(
    progress: Float,
    centerText: String,
    subLabel: String? = null,
    size: Dp = 92.dp,
    strokeWidth: Dp = 9.dp,
    activeColor: Color = SuccessGreen,
    accentColor: Color = PremiumGold,
    trackColor: Color = PremiumGoldLight.copy(alpha = 0.45f)
) {
    val animated by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 600),
        label = "ring"
    )
    Box(
        modifier = Modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val stroke = Stroke(width = strokeWidth.toPx(), cap = StrokeCap.Round)
            val pad = strokeWidth.toPx() / 2f
            val arcSize = Size(this.size.width - strokeWidth.toPx(), this.size.height - strokeWidth.toPx())
            drawArc(
                color = trackColor,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = Offset(pad, pad),
                size = arcSize,
                style = stroke
            )
            val totalSweep = 360f * animated
            if (totalSweep > 0f) {
                val goldSweep = (totalSweep * 0.25f).coerceAtMost(48f)
                val greenSweep = (totalSweep - goldSweep).coerceAtLeast(0f)
                drawArc(
                    brush = Brush.sweepGradient(listOf(activeColor, EmeraldSecondary, accentColor)),
                    startAngle = -90f,
                    sweepAngle = totalSweep,
                    useCenter = false,
                    topLeft = Offset(pad, pad),
                    size = arcSize,
                    style = stroke
                )
                if (greenSweep > 12f) {
                    drawArc(
                        color = accentColor,
                        startAngle = -90f,
                        sweepAngle = goldSweep,
                        useCenter = false,
                        topLeft = Offset(pad, pad),
                        size = arcSize,
                        style = stroke
                    )
                }
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = centerText,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            if (!subLabel.isNullOrBlank()) {
                Text(
                    text = subLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun ScheduleTimelineCard(
    item: DailyScheduleItem,
    language: AppLanguage,
    onToggleComplete: () -> Unit,
    onClick: () -> Unit
) {
    val status = ScheduleStatus.fromRaw(item.status)
    val isCompleted = status == ScheduleStatus.COMPLETED
    val isMissed = status == ScheduleStatus.MISSED
    val isArabic = language == AppLanguage.AR
    val title = if (isArabic) item.titleAr else item.titleEn
    val startText = PrayerTimeCalculator.formatMinutes(item.startMinutes.toInt(), isArabic)
    val endText = PrayerTimeCalculator.formatMinutes(item.endMinutes.toInt(), isArabic)

    val icon = when (item.category) {
        "prayer", "worship" -> Icons.Default.Mosque
        "quran" -> Icons.Default.MenuBook
        "adhkar" -> Icons.Default.Spa
        "meal" -> Icons.Default.Restaurant
        "work" -> Icons.Default.Work
        "sleep" -> Icons.Default.Bedtime
        "family", "charity" -> Icons.Default.Favorite
        else -> Icons.Default.Schedule
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("schedule_item_${item.id}"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isCompleted) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f)
            else MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(
            1.2.dp,
            when {
                isCompleted -> SuccessGreen.copy(alpha = 0.75f)
                isMissed -> WarningAmber.copy(alpha = 0.85f)
                else -> PremiumGold.copy(alpha = 0.55f)
            }
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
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
                    .clip(CircleShape)
                    .background(
                        if (isCompleted) SuccessGreen.copy(alpha = 0.22f)
                        else EmeraldMidnight
                    )
                    .border(1.dp, if (isCompleted) SuccessGreen else PremiumGold, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = if (isCompleted) SuccessGreen else GoldSpecular,
                    modifier = Modifier.size(25.dp)
                )
            }
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = PureWhite,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "$startText - $endText",
                    style = MaterialTheme.typography.bodyMedium,
                    color = PremiumGoldLight
                )
            }
            Spacer(Modifier.width(8.dp))
            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(if (isCompleted) SuccessGreen else Color.Transparent)
                    .border(
                        width = 2.2.dp,
                        color = if (isCompleted) SuccessGreen else if (isMissed) WarningAmber else PremiumGold,
                        shape = CircleShape
                    )
                    .clickable(onClick = onToggleComplete)
                    .testTag("toggle_schedule_${item.id}"),
                contentAlignment = Alignment.Center
            ) {
                if (isCompleted) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = "Completed",
                        tint = PureWhite,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun MissedActivityBanner(
    item: DailyScheduleItem,
    language: AppLanguage,
    strings: AppStrings,
    onReschedule: () -> Unit,
    onSkip: () -> Unit,
    onComplete: () -> Unit
) {
    val name = if (language == AppLanguage.AR) item.titleAr else item.titleEn
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = GoldParchmentTop),
        border = BorderStroke(1.2.dp, PremiumGold)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.EventRepeat, contentDescription = null, tint = PremiumGoldDark)
                Spacer(Modifier.width(8.dp))
                Text(
                    text = strings.missedActivityPrompt,
                    style = MaterialTheme.typography.titleMedium,
                    color = EmeraldDeep,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(Modifier.height(4.dp))
            Text(
                text = name,
                style = MaterialTheme.typography.bodyMedium,
                color = DarkText
            )
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = onReschedule,
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldDeep, contentColor = PureWhite),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(strings.rescheduleBtn, fontSize = 12.sp)
                }
                OutlinedButton(
                    onClick = onComplete,
                    border = BorderStroke(1.dp, EmeraldDeep),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(strings.markDoneBtn, fontSize = 12.sp, color = EmeraldDeep)
                }
                TextButton(onClick = onSkip) {
                    Text(strings.skipBtn, fontSize = 12.sp, color = SecondaryText)
                }
            }
        }
    }
}

@Composable
fun QuickStatusChip(
    text: String,
    color: Color = GoldSpecular
) {
    Surface(
        shape = RoundedCornerShape(50),
        color = color.copy(alpha = 0.16f)
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            style = MaterialTheme.typography.labelSmall,
            color = color,
            fontWeight = FontWeight.SemiBold
        )
    }
}
