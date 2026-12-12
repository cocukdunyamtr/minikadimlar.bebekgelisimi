package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val MinikLightColorScheme = lightColorScheme(
    primary = MintPrimary,
    onPrimary = MintOnPrimary,
    primaryContainer = MintContainer,
    onPrimaryContainer = MintOnContainer,
    secondary = SkyBlueSecondary,
    onSecondary = SkyBlueOnSecondary,
    secondaryContainer = SkyBlueContainer,
    onSecondaryContainer = SkyBlueOnContainer,
    tertiary = PowderRoseTertiary,
    onTertiary = PowderRoseOnTertiary,
    tertiaryContainer = PowderRoseContainer,
    onTertiaryContainer = PowderRoseOnTertiaryContainer,
    background = CreamBackground,
    onBackground = WarmTextPrimary,
    surface = SoftIvorySurface,
    onSurface = WarmTextPrimary,
    surfaceVariant = WarmLinenSurfaceVariant,
    onSurfaceVariant = WarmTextSecondary,
    outline = WarmOutline,
    outlineVariant = WarmOutline.copy(alpha = 0.65f),
    error = SoftCoralError,
    onError = MintOnPrimary,
    errorContainer = SoftCoralErrorContainer,
    onErrorContainer = PowderRoseOnTertiaryContainer
)

private val MinikWhisperDarkColorScheme = darkColorScheme(
    primary = MintDarkPrimary,
    onPrimary = MintDarkOnPrimary,
    primaryContainer = MintDarkContainer,
    onPrimaryContainer = MintDarkOnContainer,
    secondary = SkyDarkSecondary,
    onSecondary = SkyDarkOnSecondary,
    secondaryContainer = SkyDarkContainer,
    onSecondaryContainer = SkyDarkOnContainer,
    tertiary = RoseDarkTertiary,
    onTertiary = RoseDarkOnTertiary,
    tertiaryContainer = RoseDarkContainer,
    onTertiaryContainer = RoseDarkOnContainer,
    background = NightBackground,
    onBackground = NightTextPrimary,
    surface = NightSurface,
    onSurface = NightTextPrimary,
    surfaceVariant = NightSurfaceVariant,
    onSurfaceVariant = NightTextSecondary,
    outline = NightOutline,
    outlineVariant = NightOutline.copy(alpha = 0.7f),
    error = NightError,
    onError = RoseDarkOnTertiary,
    errorContainer = NightErrorContainer,
    onErrorContainer = RoseDarkOnContainer
)

val MinikShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(22.dp),
    large = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun MinikAdimlarTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) MinikWhisperDarkColorScheme else MinikLightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = MinikTypography,
        shapes = MinikShapes,
        content = content
    )
}
