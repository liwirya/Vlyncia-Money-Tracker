package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val VlynciaDarkColorScheme = darkColorScheme(
    primary = CrimsonPrimary,
    onPrimary = SilverInk,
    primaryContainer = CrimsonContainer,
    onPrimaryContainer = CrimsonOnContainer,
    secondary = MoonlightSilver,
    onSecondary = ObsidianVoid,
    secondaryContainer = ElevatedSlateHigh,
    onSecondaryContainer = SilverInk,
    tertiary = EmeraldIncome,
    onTertiary = ObsidianVoid,
    tertiaryContainer = EmeraldContainer,
    onTertiaryContainer = EmeraldIncome,
    background = ObsidianVoid,
    onBackground = SilverInk,
    surface = VelvetSurface,
    onSurface = SilverInk,
    surfaceVariant = ElevatedSlate,
    onSurfaceVariant = MutedSilver,
    surfaceContainerLowest = ObsidianVoid,
    surfaceContainerLow = VelvetSurface,
    surfaceContainer = ElevatedSlate,
    surfaceContainerHigh = ElevatedSlateHigh,
    surfaceContainerHighest = ElevatedSlateHigh,
    outline = HairlineBorder,
    outlineVariant = HairlineBorder,
    error = RoseExpense,
    onError = SilverInk,
    errorContainer = RoseContainer,
    onErrorContainer = CrimsonOnContainer
)

val VlynciaShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun VlynciaTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = VlynciaDarkColorScheme,
        typography = VlynciaTypography,
        shapes = VlynciaShapes,
        content = content
    )
}
