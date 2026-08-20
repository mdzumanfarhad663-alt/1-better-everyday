package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val LightColorScheme = lightColorScheme(
    primary = ColorAccent,
    onPrimary = ColorBg,
    primaryContainer = ColorAccentLight,
    onPrimaryContainer = ColorAccentDark,
    secondary = ColorAccent2,
    onSecondary = Color.White,
    secondaryContainer = ColorNeutral200,
    onSecondaryContainer = ColorText,
    tertiary = ColorNeutral700,
    onTertiary = Color.White,
    background = ColorBg,
    onBackground = ColorText,
    surface = ColorSurface,
    onSurface = ColorText,
    surfaceVariant = ColorNeutral200,
    onSurfaceVariant = ColorNeutral700,
    outline = ColorDivider,
    outlineVariant = ColorNeutral400
)

private val DarkColorScheme = darkColorScheme(
    primary = ColorAccent,
    onPrimary = ColorBg,
    primaryContainer = ColorAccentDark,
    onPrimaryContainer = ColorAccentLight,
    secondary = ColorAccent2,
    onSecondary = Color.White,
    secondaryContainer = ColorNeutral800,
    onSecondaryContainer = ColorNeutral100,
    tertiary = ColorNeutral300,
    onTertiary = ColorNeutral900,
    background = ColorNeutral900,
    onBackground = ColorNeutral100,
    surface = ColorNeutral800,
    onSurface = ColorNeutral100,
    surfaceVariant = ColorNeutral800,
    onSurfaceVariant = ColorNeutral400,
    outline = ColorNeutral700,
    outlineVariant = ColorNeutral600
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = false, // Keep default high-contrast light theme matching the HTML design
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                window.statusBarColor = Color.Transparent.toArgb()
                window.navigationBarColor = Color.Transparent.toArgb()
                WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
                WindowCompat.getInsetsController(window, view).isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
