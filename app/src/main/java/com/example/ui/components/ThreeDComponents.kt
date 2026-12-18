package com.example.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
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
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.domain.services.TactileFeedback
import com.example.ui.theme.DarkText
import com.example.ui.theme.GoldBevelShadow
import com.example.ui.theme.GoldParchmentBottom
import com.example.ui.theme.GoldParchmentTop
import com.example.ui.theme.GoldSpecular
import com.example.ui.theme.PremiumGold
import com.example.ui.theme.PremiumGoldDark
import com.example.ui.theme.PremiumGoldLight
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SapphireAbyss
import com.example.ui.theme.SapphireCardGlow
import com.example.ui.theme.SapphireDarkCard
import com.example.ui.theme.SapphireDeep
import com.example.ui.theme.SapphireRoyal

@Composable
fun EmeraldLuxuryBackdrop(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        SapphireAbyss,
                        SapphireDeep,
                        SapphireRoyal,
                        Color(0xFF3E6784)
                    )
                )
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            // Soft smoky oceanic mist clouds & luminous horizon glow matching reference
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFF6B9EC0).copy(alpha = 0.34f),
                        Color(0xFF457291).copy(alpha = 0.18f),
                        Color.Transparent
                    ),
                    center = Offset(size.width * 0.5f, size.height * 0.92f),
                    radius = size.width * 0.95f
                ),
                radius = size.width * 0.95f,
                center = Offset(size.width * 0.5f, size.height * 0.92f)
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        PureWhite.copy(alpha = 0.12f),
                        Color(0xFF5586A6).copy(alpha = 0.16f),
                        Color.Transparent
                    ),
                    center = Offset(size.width * 0.28f, size.height * 0.34f),
                    radius = size.width * 0.72f
                ),
                radius = size.width * 0.72f,
                center = Offset(size.width * 0.28f, size.height * 0.34f)
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        PureWhite.copy(alpha = 0.10f),
                        Color.Transparent
                    ),
                    center = Offset(size.width * 0.78f, size.height * 0.58f),
                    radius = size.width * 0.65f
                ),
                radius = size.width * 0.65f,
                center = Offset(size.width * 0.78f, size.height * 0.58f)
            )
        }
        IslamicGeometricOverlay(
            modifier = Modifier.fillMaxSize(),
            lineColor = PureWhite.copy(alpha = 0.045f)
        )
        content()
    }
}

@Composable
fun ThreeDGoldPillButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    height: Dp = 56.dp
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled) 0.96f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "gold_btn_scale"
    )

    val outerShape = RoundedCornerShape(28.dp)
    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .shadow(
                elevation = if (pressed) 2.dp else 12.dp,
                shape = outerShape,
                ambientColor = PremiumGold,
                spotColor = GoldBevelShadow
            )
            .clip(outerShape)
            .background(
                Brush.verticalGradient(
                    colors = if (enabled) listOf(GoldSpecular, PremiumGold, PremiumGoldDark)
                    else listOf(PremiumGold.copy(alpha = 0.45f), PremiumGoldDark.copy(alpha = 0.45f))
                )
            )
            .border(1.6.dp, GoldSpecular.copy(alpha = 0.92f), outerShape)
            .minimumInteractiveComponentSize()
            .height(height)
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = androidx.compose.material3.ripple(color = GoldBevelShadow)
            ) {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                TactileFeedback.playTap(context)
                onClick()
            },
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = SapphireAbyss,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(Modifier.width(10.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = SapphireAbyss,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun ThreeDEmeraldCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    cornerRadius: Dp = 22.dp,
    borderWidth: Dp = 1.6.dp,
    highlightColor: Color = PremiumGold,
    content: @Composable ColumnScope.() -> Unit
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && onClick != null) 0.96f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "sapphire_card_scale"
    )

    val shape = RoundedCornerShape(cornerRadius)
    val baseModifier = modifier
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .shadow(
            elevation = if (pressed) 2.dp else 10.dp,
            shape = shape,
            ambientColor = SapphireAbyss.copy(alpha = 0.65f),
            spotColor = PureWhite.copy(alpha = 0.22f)
        )
        .clip(shape)
        .background(
            Brush.verticalGradient(
                colors = listOf(
                    SapphireCardGlow.copy(alpha = 0.48f),
                    SapphireRoyal.copy(alpha = 0.56f),
                    SapphireDarkCard.copy(alpha = 0.68f)
                )
            )
        )
        .border(
            BorderStroke(
                borderWidth,
                Brush.linearGradient(
                    colors = listOf(
                        PureWhite.copy(alpha = 0.52f),
                        highlightColor.copy(alpha = 0.55f),
                        PureWhite.copy(alpha = 0.18f)
                    )
                )
            ),
            shape
        )

    val clickModifier = if (onClick != null) {
        baseModifier
            .minimumInteractiveComponentSize()
            .clickable(
                interactionSource = interactionSource,
                indication = androidx.compose.material3.ripple(color = GoldSpecular)
            ) {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                TactileFeedback.playTap(context)
                onClick()
            }
    } else {
        baseModifier
    }

    Column(modifier = clickModifier, content = content)
}

@Composable
fun ThreeDParchmentCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    cornerRadius: Dp = 20.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && onClick != null) 0.97f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "pearl_card_scale"
    )
    val shape = RoundedCornerShape(cornerRadius)
    val baseModifier = modifier
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .shadow(
            elevation = if (pressed) 2.dp else 9.dp,
            shape = shape,
            ambientColor = SapphireAbyss,
            spotColor = PremiumGoldDark
        )
        .clip(shape)
        .background(
            Brush.verticalGradient(
                colors = listOf(
                    GoldParchmentTop.copy(alpha = 0.88f),
                    GoldParchmentBottom.copy(alpha = 0.80f)
                )
            )
        )
        .border(
            BorderStroke(
                1.4.dp,
                Brush.linearGradient(
                    listOf(PureWhite.copy(alpha = 0.82f), GoldSpecular.copy(alpha = 0.65f), PureWhite.copy(alpha = 0.30f))
                )
            ),
            shape
        )

    val finalModifier = if (onClick != null) {
        baseModifier
            .minimumInteractiveComponentSize()
            .clickable(
                interactionSource = interactionSource,
                indication = androidx.compose.material3.ripple(color = SapphireDeep)
            ) {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                TactileFeedback.playTap(context)
                onClick()
            }
    } else {
        baseModifier
    }

    Column(modifier = finalModifier, content = content)
}

@Composable
fun ThreeDCircleIconBtn(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    showBadge: Boolean = false
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    Box(modifier = modifier.minimumInteractiveComponentSize()) {
        Surface(
            onClick = {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                TactileFeedback.playTap(context)
                onClick()
            },
            shape = CircleShape,
            color = SapphireDeep.copy(alpha = 0.62f),
            border = BorderStroke(1.4.dp, Brush.linearGradient(listOf(PureWhite.copy(alpha = 0.55f), GoldSpecular.copy(alpha = 0.6f), PureWhite.copy(alpha = 0.2f)))),
            shadowElevation = 6.dp,
            modifier = Modifier.size(48.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = contentDescription,
                    tint = GoldSpecular,
                    modifier = Modifier.size(25.dp)
                )
            }
        }
        if (showBadge) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(3.dp)
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFFF4B4B))
                    .border(1.dp, GoldSpecular, CircleShape)
            )
        }
    }
}

@Composable
fun LuxuryTopHeader(
    title: String,
    subtitle: String? = null,
    onBack: (() -> Unit)? = null,
    trailingAction: (@Composable () -> Unit)? = null
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    listOf(
                        SapphireAbyss.copy(alpha = 0.88f),
                        SapphireDeep.copy(alpha = 0.80f),
                        SapphireRoyal.copy(alpha = 0.66f)
                    )
                ),
                RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp)
            )
            .border(
                width = 1.2.dp,
                brush = Brush.horizontalGradient(listOf(Color.Transparent, PureWhite.copy(alpha = 0.42f), Color.Transparent)),
                shape = RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp)
            )
            .statusBarsPadding()
            .padding(horizontal = 14.dp, vertical = 12.dp)
    ) {
        IslamicGeometricOverlay(modifier = Modifier.matchParentSize(), lineColor = PremiumGold.copy(alpha = 0.08f))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            val openDrawer = LocalOpenDrawer.current
            if (onBack != null) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = GoldSpecular,
                        modifier = Modifier.size(26.dp)
                    )
                }
            } else if (openDrawer != null) {
                ThreeDCircleIconBtn(
                    icon = Icons.Default.Menu,
                    contentDescription = "Menu",
                    onClick = openDrawer,
                    modifier = Modifier.testTag("top_drawer_menu_btn")
                )
            } else {
                Spacer(Modifier.width(48.dp))
            }

            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineMedium,
                    color = GoldSpecular,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = PureWhite.copy(alpha = 0.9f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            if (trailingAction != null) {
                trailingAction()
            } else {
                Spacer(Modifier.width(48.dp))
            }
        }
    }
}

@Composable
fun ParchmentInfoRow(
    title: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    trailingIcon: ImageVector? = null,
    subtitle: String? = null
) {
    ThreeDParchmentCard(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        cornerRadius = 24.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(SapphireDeep)
                    .border(1.dp, PremiumGold, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = GoldSpecular,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = DarkText,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = SapphireRoyal,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            if (trailingIcon != null) {
                Icon(
                    imageVector = trailingIcon,
                    contentDescription = null,
                    tint = PremiumGoldDark,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}

@Composable
fun khutwatiTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedTextColor = PureWhite,
    unfocusedTextColor = PureWhite,
    cursorColor = GoldSpecular,
    focusedBorderColor = GoldSpecular,
    unfocusedBorderColor = PremiumGold.copy(alpha = 0.65f),
    focusedLabelColor = GoldSpecular,
    unfocusedLabelColor = PremiumGoldLight,
    focusedPlaceholderColor = PremiumGoldLight.copy(alpha = 0.72f),
    unfocusedPlaceholderColor = PremiumGoldLight.copy(alpha = 0.72f),
    focusedContainerColor = SapphireDeep.copy(alpha = 0.85f),
    unfocusedContainerColor = SapphireAbyss.copy(alpha = 0.72f)
)

@Composable
fun khutwatiChipColors() = FilterChipDefaults.filterChipColors(
    containerColor = SapphireDeep.copy(alpha = 0.88f),
    labelColor = PureWhite,
    selectedContainerColor = PremiumGold,
    selectedLabelColor = SapphireAbyss,
    iconColor = GoldSpecular,
    selectedLeadingIconColor = SapphireAbyss
)

