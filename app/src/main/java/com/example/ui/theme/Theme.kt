package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val StudioColorScheme = darkColorScheme(
    primary = StudioIndigoPrimary,
    onPrimary = Color(0xFF0A0E1A),
    primaryContainer = Color(0xFF0C4A6E),
    onPrimaryContainer = StudioIndigoLight,
    secondary = StudioCyanAccent,
    onSecondary = Color(0xFF0A0E1A),
    secondaryContainer = Color(0xFF1E1B4B),
    onSecondaryContainer = Color(0xFFE0E7FF),
    tertiary = StudioRosePink,
    onTertiary = Color.White,
    background = StudioBackground,
    onBackground = StudioTextPrimary,
    surface = StudioSurface,
    onSurface = StudioTextPrimary,
    surfaceVariant = StudioSurfaceVariant,
    onSurfaceVariant = StudioTextSecondary,
    outline = StudioBorderColor
)

@Composable
fun OmniStudioTheme(
    darkTheme: Boolean = true, // Default to studio dark theme
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = StudioColorScheme,
        typography = Typography,
        content = content
    )
}
