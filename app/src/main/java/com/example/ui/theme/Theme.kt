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

private val LightColorScheme = lightColorScheme(
    primary = EmeraldDeep,
    onPrimary = PureWhite,
    primaryContainer = EmeraldLightTint,
    onPrimaryContainer = EmeraldDeep,
    secondary = EmeraldSecondary,
    onSecondary = PureWhite,
    secondaryContainer = PremiumGoldLight,
    onSecondaryContainer = EmeraldDeep,
    tertiary = PremiumGold,
    onTertiary = EmeraldDeep,
    tertiaryContainer = PremiumGoldLight,
    onTertiaryContainer = DarkText,
    background = WarmIvory,
    onBackground = DarkText,
    surface = PureWhite,
    onSurface = DarkText,
    surfaceVariant = SoftCream,
    onSurfaceVariant = SecondaryText,
    outline = DividerCream,
    error = ErrorRed,
    onError = PureWhite
)

private val DarkColorScheme = darkColorScheme(
    primary = PremiumGold,
    onPrimary = EmeraldDarkSurface,
    primaryContainer = EmeraldSecondary,
    onPrimaryContainer = PureWhite,
    secondary = EmeraldSecondary,
    onSecondary = PureWhite,
    secondaryContainer = EmeraldDarkCard,
    onSecondaryContainer = PremiumGoldLight,
    tertiary = PremiumGold,
    onTertiary = EmeraldDarkSurface,
    background = EmeraldDarkSurface,
    onBackground = WarmIvory,
    surface = EmeraldDarkCard,
    onSurface = WarmIvory,
    surfaceVariant = Color(0xFF1A463B),
    onSurfaceVariant = Color(0xFFB5C4BE),
    outline = Color(0xFF27584B),
    error = ErrorRed,
    onError = PureWhite
)

val KhutwatiShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp)
)

@Composable
fun KhutwatiTheme(
    darkTheme: Boolean = false,
    isArabic: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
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
