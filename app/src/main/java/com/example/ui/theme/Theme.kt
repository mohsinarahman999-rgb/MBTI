package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = ForestTeal,
    onPrimary = IvorySurface,
    primaryContainer = ForestTealContainer,
    onPrimaryContainer = OnForestTealContainer,
    secondary = WarmTerracotta,
    onSecondary = IvorySurface,
    secondaryContainer = TerracottaContainer,
    onSecondaryContainer = OnTerracottaContainer,
    tertiary = SlateIndigo,
    onTertiary = IvorySurface,
    tertiaryContainer = SlateIndigoContainer,
    onTertiaryContainer = OnSlateIndigoContainer,
    background = AlabasterBg,
    onBackground = InkPrimary,
    surface = AlabasterBg,
    onSurface = InkPrimary,
    surfaceVariant = StoneSurface,
    onSurfaceVariant = InkSecondary,
    surfaceContainerLowest = IvorySurface,
    surfaceContainerLow = StoneSurface,
    surfaceContainer = StoneSurface,
    surfaceContainerHigh = StoneSurfaceHigh,
    outline = HairlineOutline,
    outlineVariant = HairlineOutline,
    error = SeverityCritical,
    onError = IvorySurface,
    errorContainer = SeverityCriticalContainer,
    onErrorContainer = SeverityCritical
)

private val DarkColorScheme = darkColorScheme(
    primary = ForestTealLight,
    onPrimary = OnForestTealDark,
    primaryContainer = ForestTealDarkContainer,
    onPrimaryContainer = ForestTealContainer,
    secondary = TerracottaLight,
    onSecondary = OnTerracottaDark,
    secondaryContainer = TerracottaDarkContainer,
    onSecondaryContainer = TerracottaContainer,
    tertiary = IndigoLight,
    onTertiary = OnSlateIndigoContainer,
    tertiaryContainer = IndigoDarkContainer,
    onTertiaryContainer = SlateIndigoContainer,
    background = ObsidianBg,
    onBackground = ParchmentOnDark,
    surface = ObsidianBg,
    onSurface = ParchmentOnDark,
    surfaceVariant = ObsidianSurfaceVariant,
    onSurfaceVariant = StoneOnDark,
    surfaceContainerLowest = ObsidianBg,
    surfaceContainerLow = ObsidianSurface,
    surfaceContainer = ObsidianSurface,
    surfaceContainerHigh = ObsidianSurfaceVariant,
    outline = ObsidianOutline,
    outlineVariant = ObsidianOutline,
    error = TerracottaLight,
    onError = OnTerracottaDark,
    errorContainer = TerracottaDarkContainer,
    onErrorContainer = SeverityCriticalContainer
)

val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun MindLensTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        shapes = AppShapes,
        content = content
    )
}
