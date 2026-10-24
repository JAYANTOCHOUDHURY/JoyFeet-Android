package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val VigorPulseColorScheme = darkColorScheme(
    primary = MintPrimary,
    onPrimary = SlateBg,
    primaryContainer = MintDark,
    onPrimaryContainer = TextPrimary,
    secondary = CoralAccent,
    onSecondary = TextPrimary,
    secondaryContainer = CoralDark,
    onSecondaryContainer = TextPrimary,
    tertiary = SkyAccent,
    onTertiary = SlateBg,
    background = SlateBg,
    onBackground = TextPrimary,
    surface = SlateSurface,
    onSurface = TextPrimary,
    surfaceVariant = SlateSurfaceElevated,
    onSurfaceVariant = TextSecondary,
    outline = SlateBorder,
    outlineVariant = SlateSurfaceCard,
    error = ErrorRed,
    onError = TextPrimary
)

@Composable
fun VigorPulseTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = VigorPulseColorScheme,
        typography = Typography,
        content = content
    )
}

// Backward-compatible alias
@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = true,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    VigorPulseTheme(content = content)
}
