package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val VlynciaBrutalistColorScheme = lightColorScheme(
    primary = CrimsonPrimary,
    onPrimary = BrutalWhite,
    primaryContainer = BrutalYellow,
    onPrimaryContainer = BrutalInk,
    secondary = BrutalInk,
    onSecondary = BrutalWhite,
    secondaryContainer = BrutalSand,
    onSecondaryContainer = BrutalInk,
    tertiary = BrutalMintFill,
    onTertiary = BrutalInk,
    tertiaryContainer = EmeraldContainer,
    onTertiaryContainer = BrutalInk,
    background = BrutalCanvas,
    onBackground = BrutalInk,
    surface = BrutalWhite,
    onSurface = BrutalInk,
    surfaceVariant = BrutalSand,
    onSurfaceVariant = MutedSilver,
    surfaceContainerLowest = BrutalWhite,
    surfaceContainerLow = BrutalCanvas,
    surfaceContainer = BrutalSand,
    surfaceContainerHigh = BrutalSandDark,
    surfaceContainerHighest = BrutalSandDark,
    outline = BrutalInk,
    outlineVariant = BrutalInk,
    error = RoseExpense,
    onError = BrutalWhite,
    errorContainer = RoseContainer,
    onErrorContainer = BrutalInk
)

val VlynciaShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(14.dp),
    extraLarge = RoundedCornerShape(18.dp)
)

@Composable
fun VlynciaTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = VlynciaBrutalistColorScheme,
        typography = VlynciaTypography,
        shapes = VlynciaShapes,
        content = content
    )
}
