package com.hanumanvyayamshala.satyamassage.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val WarmColors = lightColorScheme(
    primary = Terracotta,
    onPrimary = Color.White,
    primaryContainer = TerracottaContainer,
    onPrimaryContainer = Maroon,
    secondary = Maroon,
    onSecondary = Color.White,
    secondaryContainer = TerracottaContainer,
    onSecondaryContainer = Maroon,
    tertiary = AmberIcon,
    onTertiary = Color.White,
    tertiaryContainer = AmberContainer,
    onTertiaryContainer = Charcoal,
    background = Sandalwood,
    onBackground = Charcoal,
    surface = Cream,
    onSurface = Charcoal,
    surfaceVariant = SandalwoodDeep,
    onSurfaceVariant = CharcoalSoft,
    surfaceTint = Color.Transparent,
    surfaceContainerLowest = Cream,
    surfaceContainerLow = Cream,
    surfaceContainer = Cream,
    surfaceContainerHigh = Cream,
    surfaceContainerHighest = SandalwoodDeep,
    outline = Outline,
    outlineVariant = OutlineSoft,
    error = ErrorRed,
    onError = Color.White,
)

private val AppShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
)

/** The app intentionally uses one warm, high-contrast light theme for readability. */
@Composable
fun SatyaMassageTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = WarmColors,
        typography = AppTypography,
        shapes = AppShapes,
        content = content,
    )
}
