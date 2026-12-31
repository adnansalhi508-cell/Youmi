package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = TerracottaPrimary,
    onPrimary = TerracottaOnPrimary,
    primaryContainer = TerracottaContainer,
    onPrimaryContainer = TerracottaOnContainer,
    secondary = SageSecondary,
    onSecondary = SageOnSecondary,
    secondaryContainer = SageContainer,
    onSecondaryContainer = SageOnContainer,
    tertiary = AmberTertiary,
    onTertiary = AmberOnTertiary,
    tertiaryContainer = AmberContainer,
    onTertiaryContainer = AmberOnContainer,
    background = CreamBackground,
    onBackground = EspressoOnBackground,
    surface = CreamSurface,
    onSurface = EspressoOnBackground,
    surfaceVariant = CreamSurfaceVariant,
    onSurfaceVariant = MutedTextLight,
    surfaceContainerLowest = CardSurfaceLight,
    surfaceContainerLow = SurfaceContainerLowLight,
    surfaceContainer = SurfaceContainerLight,
    surfaceContainerHigh = SurfaceContainerHighLight,
    surfaceContainerHighest = CreamSurfaceVariant,
    outline = WarmOutline,
    outlineVariant = WarmOutlineVariant,
    error = DangerLight,
    onError = Color.White
)

private val DarkColorScheme = darkColorScheme(
    primary = TerracottaPrimaryDark,
    onPrimary = TerracottaOnPrimaryDark,
    primaryContainer = TerracottaContainerDark,
    onPrimaryContainer = TerracottaOnContainerDark,
    secondary = SageSecondaryDark,
    onSecondary = SageOnSecondaryDark,
    secondaryContainer = SageContainerDark,
    onSecondaryContainer = SageOnContainerDark,
    tertiary = AmberTertiaryDark,
    onTertiary = AmberOnTertiaryDark,
    tertiaryContainer = AmberContainerDark,
    onTertiaryContainer = AmberOnContainerDark,
    background = InkBackground,
    onBackground = CreamOnBackgroundDark,
    surface = InkBackground,
    onSurface = CreamOnBackgroundDark,
    surfaceVariant = InkSurfaceVariant,
    onSurfaceVariant = MutedTextDark,
    surfaceContainerLowest = Color(0xFF14100E),
    surfaceContainerLow = SurfaceContainerLowDark,
    surfaceContainer = SurfaceContainerDark,
    surfaceContainerHigh = SurfaceContainerHighDark,
    surfaceContainerHighest = InkSurfaceVariant,
    outline = WarmOutlineDark,
    outlineVariant = WarmOutlineVariantDark,
    error = DangerDark,
    onError = Color(0xFF601410)
)

@Immutable
data class YawmiExtraColors(
    val waterAccent: Color,
    val waterContainer: Color,
    val isDark: Boolean
)

val LocalYawmiColors = staticCompositionLocalOf {
    YawmiExtraColors(
        waterAccent = WaterBlueLight,
        waterContainer = WaterBlueContainerLight,
        isDark = false
    )
}

val YawmiShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun YawmiTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    isRtl: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val extraColors = if (darkTheme) {
        YawmiExtraColors(
            waterAccent = WaterBlueDark,
            waterContainer = WaterBlueContainerDark,
            isDark = true
        )
    } else {
        YawmiExtraColors(
            waterAccent = WaterBlueLight,
            waterContainer = WaterBlueContainerLight,
            isDark = false
        )
    }

    CompositionLocalProvider(
        LocalLayoutDirection provides if (isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr,
        LocalYawmiColors provides extraColors
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = YawmiTypography,
            shapes = YawmiShapes,
            content = content
        )
    }
}
