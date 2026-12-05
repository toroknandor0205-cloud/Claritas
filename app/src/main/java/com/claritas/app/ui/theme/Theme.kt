package com.claritas.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val ClaritasColorScheme = darkColorScheme(
    primary = Accent,
    onPrimary = Color.White,
    secondary = AccentSoft,
    onSecondary = Color.White,
    background = Background,
    onBackground = PrimaryText,
    surface = Surface,
    onSurface = PrimaryText,
    surfaceVariant = Elevated,
    onSurfaceVariant = SecondaryText,
    outline = Border,
    primaryContainer = Elevated,
    onPrimaryContainer = PrimaryText
)

@Composable
fun ClaritasTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = ClaritasColorScheme,
        typography = Typography,
        content = content
    )
}
