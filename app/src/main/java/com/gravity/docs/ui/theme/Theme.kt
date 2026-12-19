package com.gravity.docs.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val LightColorScheme = lightColorScheme(
    primary = DocsBlue,
    onPrimary = Color.White,
    primaryContainer = DocsBlueContainer,
    onPrimaryContainer = DocsOnBlueContainer,
    secondary = Color(0xFF5F6368),
    onSecondary = Color.White,
    secondaryContainer = DocsPillContainerLight,
    onSecondaryContainer = DocsOnPillContainerLight,
    background = BackgroundLight,
    onBackground = Color(0xFF1F1F1F),
    surface = SurfaceLight,
    onSurface = Color(0xFF1F1F1F),
    surfaceVariant = SurfaceVariantLight,
    onSurfaceVariant = Color(0xFF444746),
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = SurfaceContainerLowLight,
    surfaceContainer = SurfaceVariantLight,
    surfaceContainerHigh = SurfaceContainerHighLight,
    surfaceContainerHighest = Color(0xFFE1E6EE),
    outline = OutlineLight,
    outlineVariant = OutlineVariantLight
)

private val DarkColorScheme = darkColorScheme(
    primary = DocsBlueDark,
    onPrimary = Color(0xFF062E6F),
    primaryContainer = DocsBlueContainerDark,
    onPrimaryContainer = DocsOnBlueContainerDark,
    secondary = Color(0xFF9AA0A6),
    onSecondary = Color(0xFF202124),
    secondaryContainer = DocsPillContainerDark,
    onSecondaryContainer = DocsOnPillContainerDark,
    background = BackgroundDark,
    onBackground = Color(0xFFE3E3E3),
    surface = SurfaceDark,
    onSurface = Color(0xFFE3E3E3),
    surfaceVariant = SurfaceVariantDark,
    onSurfaceVariant = Color(0xFFC4C7C5),
    surfaceContainerLowest = Color(0xFF0E0E0F),
    surfaceContainerLow = SurfaceContainerLowDark,
    surfaceContainer = SurfaceVariantDark,
    surfaceContainerHigh = SurfaceContainerHighDark,
    surfaceContainerHighest = Color(0xFF333537),
    outline = OutlineDark,
    outlineVariant = OutlineVariantDark
)

enum class AppThemeMode { SYSTEM, LIGHT, DARK }

@Composable
fun GravityTheme(
    themeMode: AppThemeMode = AppThemeMode.SYSTEM,
    useDynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val darkTheme = when (themeMode) {
        AppThemeMode.SYSTEM -> isSystemInDarkTheme()
        AppThemeMode.LIGHT -> false
        AppThemeMode.DARK -> true
    }

    val colorScheme = when {
        useDynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val ctx = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(ctx) else dynamicLightColorScheme(ctx)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = GravityTypography,
        content = content
    )
}
