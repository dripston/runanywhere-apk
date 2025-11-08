package com.runanywhere.startup_hackathon20.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val MedicalDarkColorScheme = darkColorScheme(
    primary = MedicalGreen,
    onPrimary = MedicalTextPrimary,
    primaryContainer = MedicalCard,
    onPrimaryContainer = MedicalTextPrimary,
    secondary = MedicalGreenLight,
    onSecondary = MedicalBackground,
    secondaryContainer = MedicalCard,
    onSecondaryContainer = MedicalTextSecondary,
    tertiary = MedicalInfo,
    onTertiary = MedicalBackground,
    tertiaryContainer = MedicalCard,
    onTertiaryContainer = MedicalTextPrimary,
    error = MedicalError,
    onError = MedicalTextPrimary,
    errorContainer = MedicalError,
    onErrorContainer = MedicalTextPrimary,
    background = MedicalBackground,
    onBackground = MedicalTextPrimary,
    surface = MedicalSurface,
    onSurface = MedicalTextPrimary,
    surfaceVariant = MedicalCard,
    onSurfaceVariant = MedicalTextSecondary,
    outline = MedicalBorder,
    outlineVariant = MedicalBorder,
    scrim = MedicalBackground,
    inverseSurface = MedicalTextPrimary,
    inverseOnSurface = MedicalBackground,
    inversePrimary = MedicalGreen,
    surfaceDim = MedicalSurface,
    surfaceBright = MedicalCard,
    surfaceContainerLowest = MedicalBackground,
    surfaceContainerLow = MedicalSurface,
    surfaceContainer = MedicalCard,
    surfaceContainerHigh = MedicalCard,
    surfaceContainerHighest = MedicalCard
)

private val DarkColorScheme = darkColorScheme(
    primary = Purple80,
    secondary = PurpleGrey80,
    tertiary = Pink80
)

private val LightColorScheme = lightColorScheme(
    primary = Purple40,
    secondary = PurpleGrey40,
    tertiary = Pink40

    /* Other default colors to override
    background = Color(0xFFFFFBFE),
    surface = Color(0xFFFFFBFE),
    onPrimary = Color.White,
    onSecondary = Color.White,
    onTertiary = Color.White,
    onBackground = Color(0xFF1C1B1F),
    onSurface = Color(0xFF1C1B1F),
    */
)

@Composable
fun Startup_hackathon20Theme(
    darkTheme: Boolean = true, // Always use dark theme for medical app
    // Dynamic color is available on Android 12+
    dynamicColor: Boolean = false, // Disable dynamic colors for consistent medical branding
    content: @Composable () -> Unit
) {
    val colorScheme = MedicalDarkColorScheme // Always use medical dark theme

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.background.toArgb()
            window.navigationBarColor = colorScheme.background.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = false
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}