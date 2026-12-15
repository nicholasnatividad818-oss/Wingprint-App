package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val WingprintColorScheme = darkColorScheme(
    primary = BioEmerald,
    onPrimary = BioEmeraldDark,
    primaryContainer = BioEmeraldContainer,
    onPrimaryContainer = TextPrimary,
    secondary = PestAmber,
    onSecondary = PestAmberContainer,
    secondaryContainer = PestAmberContainer,
    onSecondaryContainer = PestAmber,
    tertiary = PollinatorCyan,
    onTertiary = PollinatorCyanContainer,
    tertiaryContainer = PollinatorCyanContainer,
    onTertiaryContainer = PollinatorCyan,
    error = PestCrimson,
    onError = PestCrimsonContainer,
    errorContainer = PestCrimsonContainer,
    onErrorContainer = PestCrimson,
    background = BackgroundObsidian,
    onBackground = TextPrimary,
    surface = SurfaceCanopy,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceElevated,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLowest = BackgroundObsidian,
    surfaceContainerLow = SurfaceCanopy,
    surfaceContainer = SurfaceElevated,
    surfaceContainerHigh = SurfaceHighest,
    outline = OutlineSubtle,
    outlineVariant = OutlineSubtle.copy(alpha = 0.5f)
)

private val WingprintShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(26.dp)
)

@Composable
fun WingprintTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = WingprintColorScheme,
        typography = WingprintTypography,
        shapes = WingprintShapes,
        content = content
    )
}
