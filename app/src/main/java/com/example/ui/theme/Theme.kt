package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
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
    primary = CopperPrimary,
    onPrimary = Color.White,
    primaryContainer = CopperContainerLight,
    onPrimaryContainer = OnCopperContainerLight,
    secondary = BronzeSecondary,
    onSecondary = Color.White,
    secondaryContainer = BronzeContainerLight,
    onSecondaryContainer = OnBronzeContainerLight,
    tertiary = WarmGoldTertiary,
    onTertiary = Color.White,
    tertiaryContainer = WarmGoldContainerLight,
    onTertiaryContainer = OnWarmGoldContainerLight,
    background = PageCanvas,
    onBackground = InkPrimary,
    surface = CardWhite,
    onSurface = InkPrimary,
    surfaceVariant = CreamSurface,
    onSurfaceVariant = InkSecondary,
    outline = NeutralBorder,
    error = ErrorRedLight,
    onError = Color.White
)

private val DarkColorScheme = darkColorScheme(
    primary = CopperLight,
    onPrimary = Color(0xFF2C1604),
    primaryContainer = CopperContainerDark,
    onPrimaryContainer = OnCopperContainerDark,
    secondary = Color(0xFFD5BFB0),
    onSecondary = Color(0xFF2A1D13),
    secondaryContainer = BronzeContainerDark,
    onSecondaryContainer = OnBronzeContainerDark,
    tertiary = Color(0xFFE0C58F),
    onTertiary = Color(0xFF2B2007),
    tertiaryContainer = Color(0xFF473715),
    onTertiaryContainer = Color(0xFFF9E5BD),
    background = EspressoBackground,
    onBackground = AlabasterInkLight,
    surface = EspressoSurface,
    onSurface = AlabasterInkLight,
    surfaceVariant = EspressoSurfaceVariant,
    onSurfaceVariant = WarmStoneMuted,
    outline = EspressoOutline,
    error = ErrorRedDark,
    onError = Color(0xFF690005)
)

val ElRedaShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun ElRedaPaintsTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = ElRedaTypography,
            shapes = ElRedaShapes,
            content = content
        )
    }
}
