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

// Frosted Oceanic Glassmorphism Scheme (Glass Day Mode)
private val SapphireLuxuryScheme = lightColorScheme(
    primary = GoldSpecular,
    onPrimary = SapphireAbyss,
    primaryContainer = SapphireRoyal,
    onPrimaryContainer = GoldSpecular,
    secondary = SapphireLightTint,
    onSecondary = PureWhite,
    secondaryContainer = GoldParchmentTop,
    onSecondaryContainer = DarkText,
    tertiary = PremiumGoldLight,
    onTertiary = SapphireDeep,
    tertiaryContainer = GoldParchmentBottom,
    onTertiaryContainer = DarkText,
    background = Color(0xFF1B3144),
    onBackground = PureWhite,
    surface = Color(0xFF233E54),
    onSurface = PureWhite,
    surfaceVariant = Color(0xFF2F526E),
    onSurfaceVariant = PremiumGoldLight,
    surfaceContainerLowest = Color(0xFF142433),
    surfaceContainerLow = Color(0xFF1B3144),
    surfaceContainer = Color(0xFF233E54),
    surfaceContainerHigh = Color(0xFF2D506C),
    surfaceContainerHighest = Color(0xFF396485),
    outline = PureWhite.copy(alpha = 0.36f),
    error = ErrorRed,
    onError = PureWhite
)

// Deep Smoky Night Glass Mode — ultra-crisp PureWhite & Frost highlights
private val SapphireDarkScheme = darkColorScheme(
    primary = GoldSpecular,
    onPrimary = SapphireAbyss,
    primaryContainer = SapphireRoyal,
    onPrimaryContainer = GoldSpecular,
    secondary = SapphireRoyal,
    onSecondary = PureWhite,
    secondaryContainer = GoldParchmentTop,
    onSecondaryContainer = DarkText,
    tertiary = PremiumGoldLight,
    onTertiary = SapphireAbyss,
    background = Color(0xFF0E1B26),
    onBackground = PureWhite,
    surface = Color(0xFF162939),
    onSurface = PureWhite,
    surfaceVariant = Color(0xFF213C52),
    onSurfaceVariant = GoldSpecular,
    surfaceContainerLowest = Color(0xFF0A141D),
    surfaceContainerLow = Color(0xFF11202D),
    surfaceContainer = Color(0xFF162939),
    surfaceContainerHigh = Color(0xFF1E374C),
    surfaceContainerHighest = Color(0xFF284863),
    outline = PureWhite.copy(alpha = 0.32f),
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
