package com.example.bosta_test.ui.theme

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

private val DarkColorScheme = darkColorScheme(
    primary = GamePrimary,
    onPrimary = GameOnPrimary,
    primaryContainer = GamePrimaryVariant,
    secondary = GameSecondary,
    onSecondary = GameOnSecondary,
    secondaryContainer = GameSecondaryVariant,
    background = GameBackground,
    onBackground = GameOnBackground,
    surface = GameSurface,
    onSurface = GameOnSurface,
    surfaceVariant = GameSurfaceVariant,
    onSurfaceVariant = GameOnSurfaceVariant,
    error = GameError,
    onError = GameOnError
)

private val LightColorScheme = lightColorScheme(
    primary = GamePrimary,
    onPrimary = GameOnPrimary,
    primaryContainer = GamePrimaryVariant,
    secondary = GameSecondary,
    onSecondary = GameOnSecondary,
    secondaryContainer = GameSecondaryVariant,
    background = GameOnBackground,
    onBackground = GameBackground,
    surface = GameOnSurface,
    onSurface = GameBackground,
    surfaceVariant = GameOnSurfaceVariant,
    onSurfaceVariant = GameSurfaceVariant,
    error = GameError,
    onError = GameOnError
)

@Composable
fun Bosta_testTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false, // Disable dynamic color for consistent branding
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            WindowCompat.setDecorFitsSystemWindows(window, false)
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}