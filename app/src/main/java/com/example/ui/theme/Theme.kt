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

// Luxury 3D Royal Sapphire & Glowing Gold Theme
private val SapphireLuxuryScheme = lightColorScheme(
    primary = PremiumGold,
    onPrimary = SapphireAbyss,
    primaryContainer = SapphireRoyal,
    onPrimaryContainer = PremiumGoldLight,
    secondary = SapphireRoyal,
    onSecondary = PureWhite,
    secondaryContainer = GoldParchmentTop,
    onSecondaryContainer = DarkText,
    tertiary = PremiumGoldLight,
    onTertiary = SapphireDeep,
    tertiaryContainer = GoldParchmentBottom,
    onTertiaryContainer = DarkText,
    background = SapphireDeep,
    onBackground = PureWhite,
    surface = SapphireDarkCard,
    onSurface = PureWhite,
    surfaceVariant = Color(0xFF102863),
    onSurfaceVariant = PremiumGoldLight,
    outline = PremiumGold.copy(alpha = 0.62f),
    error = ErrorRed,
    onError = PureWhite
)

private val SapphireDarkScheme = darkColorScheme(
    primary = PremiumGold,
    onPrimary = SapphireAbyss,
    primaryContainer = SapphireRoyal,
    onPrimaryContainer = PremiumGoldLight,
    secondary = SapphireRoyal,
    onSecondary = PureWhite,
    secondaryContainer = GoldParchmentTop,
    onSecondaryContainer = DarkText,
    tertiary = PremiumGoldLight,
    onTertiary = SapphireAbyss,
    background = SapphireAbyss,
    onBackground = WarmIvory,
    surface = SapphireDarkCard,
    onSurface = WarmIvory,
    surfaceVariant = Color(0xFF0E2356),
    onSurfaceVariant = PremiumGoldLight,
    outline = PremiumGold.copy(alpha = 0.52f),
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
    val colorScheme = if (darkTheme) SapphireDarkScheme else SapphireLuxuryScheme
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
