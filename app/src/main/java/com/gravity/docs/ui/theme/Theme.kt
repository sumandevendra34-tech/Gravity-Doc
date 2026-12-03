package com.gravity.docs.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColorScheme = lightColorScheme(
    primary = DocsBlue,
    onPrimary = Color.White,
    primaryContainer = DocsBlueContainer,
    onPrimaryContainer = DocsOnBlueContainer,
    secondary = Color(0xFF5F6368),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE8F0FE),
    onSecondaryContainer = Color(0xFF174EA6),
    background = BackgroundLight,
    onBackground = Color(0xFF1F1F1F),
    surface = SurfaceLight,
    onSurface = Color(0xFF1F1F1F),
    surfaceVariant = SurfaceVariantLight,
    onSurfaceVariant = Color(0xFF444746),
    outline = OutlineLight
)

private val DarkColorScheme = darkColorScheme(
    primary = DocsBlueDark,
    onPrimary = Color(0xFF062E6F),
    primaryContainer = DocsBlueContainerDark,
    onPrimaryContainer = DocsOnBlueContainerDark,
    secondary = Color(0xFF9AA0A6),
    onSecondary = Color(0xFF202124),
    secondaryContainer = Color(0xFF282A2C),
    onSecondaryContainer = Color(0xFFE3E3E3),
    background = BackgroundDark,
    onBackground = Color(0xFFE3E3E3),
    surface = SurfaceDark,
    onSurface = Color(0xFFE3E3E3),
    surfaceVariant = SurfaceVariantDark,
    onSurfaceVariant = Color(0xFFC4C7C5),
    outline = OutlineDark
)

enum class AppThemeMode { SYSTEM, LIGHT, DARK }

@Composable
fun GravityTheme(
    themeMode: AppThemeMode = AppThemeMode.SYSTEM,
    content: @Composable () -> Unit
) {
    val darkTheme = when (themeMode) {
        AppThemeMode.SYSTEM -> isSystemInDarkTheme()
        AppThemeMode.LIGHT -> false
        AppThemeMode.DARK -> true
    }

    MaterialTheme(
        colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
        typography = GravityTypography,
        content = content
    )
}
