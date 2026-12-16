package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val AxiosDarkColorScheme = darkColorScheme(
    primary = RadiantCyan,
    onPrimary = ObsidianVoid,
    primaryContainer = CyanContainer,
    onPrimaryContainer = RadiantCyan,
    secondary = AmberGold,
    onSecondary = ObsidianVoid,
    secondaryContainer = AmberContainer,
    onSecondaryContainer = AmberGlow,
    tertiary = KleinViolet,
    onTertiary = ObsidianVoid,
    tertiaryContainer = KleinContainer,
    onTertiaryContainer = KleinViolet,
    background = ObsidianVoid,
    onBackground = MistText,
    surface = ObsidianSurface,
    onSurface = MistText,
    surfaceVariant = ObsidianElevated,
    onSurfaceVariant = SlateText,
    surfaceContainerLow = ObsidianSurface,
    surfaceContainer = ObsidianElevated,
    surfaceContainerHigh = ObsidianCard,
    outline = SlateBorder,
    outlineVariant = SlateBorder.copy(alpha = 0.5f),
    error = RoseAlert,
    onError = Color.White,
    errorContainer = RoseContainer,
    onErrorContainer = RoseAlert
)

private val AxiosLightColorScheme = lightColorScheme(
    primary = DeepCyan,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD9F2FE),
    onPrimaryContainer = Color(0xFF063754),
    secondary = Color(0xFFB45309),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFEF3C7),
    onSecondaryContainer = Color(0xFF451A03),
    tertiary = Color(0xFF6D28D9),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFEDE9FE),
    onTertiaryContainer = Color(0xFF2E1065),
    background = BlueprintPaper,
    onBackground = InkPrimary,
    surface = BlueprintCard,
    onSurface = InkPrimary,
    surfaceVariant = BlueprintElevated,
    onSurfaceVariant = InkSecondary,
    surfaceContainerLow = BlueprintPaper,
    surfaceContainer = BlueprintElevated,
    surfaceContainerHigh = BlueprintCard,
    outline = Color(0xFFCBD5E1),
    outlineVariant = Color(0xFFE2E8F0),
    error = Color(0xFFE11D48),
    onError = Color.White,
    errorContainer = Color(0xFFFFE4E6),
    onErrorContainer = Color(0xFF881337)
)

val AxiosShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun AxiosTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) AxiosDarkColorScheme else AxiosLightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = AxiosTypography,
        shapes = AxiosShapes,
        content = content
    )
}
