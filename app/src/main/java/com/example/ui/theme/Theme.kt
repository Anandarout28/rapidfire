package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val RapidFireDarkColorScheme = darkColorScheme(
    primary = ElectricViolet,
    onPrimary = Color.White,
    primaryContainer = ElectricVioletContainer,
    onPrimaryContainer = ElectricVioletLight,
    secondary = StudioAmber,
    onSecondary = Color.White,
    secondaryContainer = StudioAmberContainer,
    onSecondaryContainer = StudioAmberLight,
    tertiary = BroadcastCyan,
    onTertiary = StudioBlack,
    tertiaryContainer = BroadcastCyanContainer,
    onTertiaryContainer = BroadcastCyan,
    background = StudioBlack,
    onBackground = TextPrimary,
    surface = StudioCharcoal,
    onSurface = TextPrimary,
    surfaceVariant = StudioSurface,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLowest = StudioBlack,
    surfaceContainerLow = StudioCharcoal,
    surfaceContainer = StudioSurface,
    surfaceContainerHigh = StudioSurfaceElevated,
    outline = StudioBorder,
    outlineVariant = Color(0xFF241E36),
    error = OnAirRed,
    onError = Color.White
)

val RapidFireShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp)
)

@Composable
fun RapidFireTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = RapidFireDarkColorScheme,
        typography = RapidFireTypography,
        shapes = RapidFireShapes,
        content = content
    )
}
