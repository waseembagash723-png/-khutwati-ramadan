package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

// Luxury 3D Emerald & Gold default scheme (and ultra-deep Midnight Emerald in dark mode)
private val EmeraldLuxuryScheme = lightColorScheme(
    primary = PremiumGold,
    onPrimary = EmeraldMidnight,
    primaryContainer = EmeraldSecondary,
    onPrimaryContainer = PremiumGoldLight,
    secondary = EmeraldSecondary,
    onSecondary = PureWhite,
    secondaryContainer = GoldParchmentTop,
    onSecondaryContainer = DarkText,
    tertiary = PremiumGoldLight,
    onTertiary = EmeraldDeep,
    tertiaryContainer = GoldParchmentBottom,
    onTertiaryContainer = DarkText,
    background = EmeraldDeep,
    onBackground = PureWhite,
    surface = EmeraldCardGlow,
    onSurface = PureWhite,
    surfaceVariant = Color(0xFF0E4431),
    onSurfaceVariant = PremiumGoldLight,
    outline = PremiumGold.copy(alpha = 0.55f),
    error = ErrorRed,
    onError = PureWhite
)

private val EmeraldDarkScheme = darkColorScheme(
    primary = PremiumGold,
    onPrimary = EmeraldMidnight,
    primaryContainer = EmeraldSecondary,
    onPrimaryContainer = PremiumGoldLight,
    secondary = EmeraldSecondary,
    onSecondary = PureWhite,
    secondaryContainer = GoldParchmentTop,
    onSecondaryContainer = DarkText,
    tertiary = PremiumGoldLight,
    onTertiary = EmeraldMidnight,
    background = EmeraldMidnight,
    onBackground = WarmIvory,
    surface = EmeraldDarkCard,
    onSurface = WarmIvory,
    surfaceVariant = Color(0xFF0D3D2B),
    onSurfaceVariant = PremiumGoldLight,
    outline = PremiumGold.copy(alpha = 0.45f),
    error = ErrorRed,
    onError = PureWhite
)

val KhutwatiShapes = Shapes(
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun KhutwatiTheme(
    darkTheme: Boolean = false,
    isArabic: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) EmeraldDarkScheme else EmeraldLuxuryScheme
    val layoutDirection = if (isArabic) LayoutDirection.Rtl else LayoutDirection.Ltr

    CompositionLocalProvider(LocalLayoutDirection provides layoutDirection) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = khutwatiTypography(isArabic),
            shapes = KhutwatiShapes,
            content = content
        )
    }
}
