package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val PantryDarkColorScheme = darkColorScheme(
    primary = BurntTerracotta,
    onPrimary = OnTerracottaPure,
    primaryContainer = TerracottaTintSurface,
    onPrimaryContainer = OnTerracottaTint,
    secondary = WarmAmberAccent,
    onSecondary = OnAmberDark,
    // Neutral dark charcoal with warm cream text for secondary/tonal buttons and containers
    secondaryContainer = SecondaryCharcoal,
    onSecondaryContainer = WarmCreamText,
    tertiary = FreshSageAccent,
    onTertiary = OnSageDark,
    tertiaryContainer = SageTintSurface,
    onTertiaryContainer = OnSageTint,
    background = EspressoCanvas,
    onBackground = WarmCreamText,
    surface = EspressoCanvas,
    onSurface = WarmCreamText,
    surfaceVariant = SecondaryCharcoal,
    onSurfaceVariant = MutedStoneText,
    surfaceContainerLowest = EspressoCanvas,
    surfaceContainerLow = CardCharcoal,
    surfaceContainer = SoftChipFill,
    surfaceContainerHigh = SecondaryCharcoal,
    surfaceContainerHighest = ElevatedCharcoal,
    outline = SubtleBorderCharcoal,
    outlineVariant = SubtleBorderCharcoal,
    error = SoftCoralError,
    onError = OnErrorDark,
    errorContainer = CoralTintSurface,
    onErrorContainer = OnCoralTint
)

private val PantryLightColorScheme = lightColorScheme(
    primary = DeepTerracotta,
    onPrimary = OnTerracottaLight,
    primaryContainer = TerracottaTintLight,
    onPrimaryContainer = OnTerracottaTintLight,
    secondary = OchreWarmLight,
    onSecondary = OnOchreLight,
    secondaryContainer = SecondaryWarmStone,
    onSecondaryContainer = DeepEspressoText,
    tertiary = GardenSageLight,
    onTertiary = OnGardenSageLight,
    tertiaryContainer = SageTintLight,
    onTertiaryContainer = OnSageTintLight,
    background = AlabasterCanvas,
    onBackground = DeepEspressoText,
    surface = AlabasterCanvas,
    onSurface = DeepEspressoText,
    surfaceVariant = SecondaryWarmStone,
    onSurfaceVariant = WarmMutedText,
    surfaceContainerLowest = AlabasterCanvas,
    surfaceContainerLow = CardWarmWhite,
    surfaceContainer = SoftChipLight,
    surfaceContainerHigh = SecondaryWarmStone,
    surfaceContainerHighest = ElevatedWarmStone,
    outline = SubtleBorderLight,
    outlineVariant = SubtleBorderLight,
    error = BrickErrorLight,
    onError = OnErrorLight,
    errorContainer = CoralTintLight,
    onErrorContainer = OnCoralTintLight
)

val PantryShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun PantryPulseTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) PantryDarkColorScheme else PantryLightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = PantryTypography,
        shapes = PantryShapes,
        content = content
    )
}
