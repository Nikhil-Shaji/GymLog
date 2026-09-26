package com.gymlog.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.gymlog.app.domain.model.ThemeMode


// Apple HIG Dark Scheme (Pure AMOLED Black background for Redmi Note 10 Pro)
private val DarkColorScheme = darkColorScheme(
    primary = IosGreenDark,
    onPrimary = Color.Black,
    primaryContainer = IosDarkSecondaryBackground,
    onPrimaryContainer = IosGreenDark,
    secondary = IosBlueDark,
    onSecondary = Color.White,
    secondaryContainer = IosDarkTertiaryBackground,
    onSecondaryContainer = IosBlueDark,
    background = IosDarkBackground,
    onBackground = IosDarkLabel,
    surface = IosDarkBackground,
    onSurface = IosDarkLabel,
    surfaceVariant = IosDarkSecondaryBackground,
    onSurfaceVariant = IosDarkSecondaryLabel,
    surfaceTint = Color.Transparent,
    outline = IosDarkSeparator,
    outlineVariant = IosDarkTertiaryBackground,
    error = IosRedDark,
    onError = Color.White
)

// Apple HIG Light Scheme (Grouped Inset Background)
private val LightColorScheme = lightColorScheme(
    primary = IosGreen,
    onPrimary = Color.White,
    primaryContainer = IosLightTertiaryBackground,
    onPrimaryContainer = IosGreen,
    secondary = IosBlue,
    onSecondary = Color.White,
    secondaryContainer = IosLightTertiaryBackground,
    onSecondaryContainer = IosBlue,
    background = IosLightBackground,
    onBackground = IosLightLabel,
    surface = IosLightBackground,
    onSurface = IosLightLabel,
    surfaceVariant = IosLightSecondaryBackground,
    onSurfaceVariant = IosLightSecondaryLabel,
    surfaceTint = Color.Transparent,
    outline = IosLightSeparator,
    outlineVariant = IosLightTertiaryBackground,
    error = IosRed,
    onError = Color.White
)

@Composable
fun GymLogTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    dynamicColor: Boolean = false, // Keep false for authentic Apple HIG design
    content: @Composable () -> Unit
) {
    val darkTheme = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
    }

    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}

