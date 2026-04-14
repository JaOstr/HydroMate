package com.jaostr.hydromate.presentation.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val LightColorScheme = lightColorScheme(
    primary = HydroBlue,
    onPrimary = HydroOnPrimary,
    primaryContainer = HydroBlueLight,
    onPrimaryContainer = HydroBlueDark,
    secondary = StreakGold,
    surface = HydroOnPrimary,
    surfaceVariant = HydroBlueSurface,
    background = HydroOnPrimary,
    onBackground = HydroBlueDarkSurface,
    onSurface = HydroBlueDarkSurface
)

private val DarkColorScheme = darkColorScheme(
    primary = HydroBlueDarkTheme,
    onPrimary = HydroBlueDarkOnPrimary,
    primaryContainer = HydroBlueDarkContainer,
    onPrimaryContainer = HydroBlueDarkTheme,
    secondary = StreakGold,
    surface = HydroBlueDarkSurface,
    surfaceVariant = HydroBlueDarkContainer,
    background = HydroBlueDarkSurface,
    onBackground = HydroBlueDarkTheme,
    onSurface = HydroBlueDarkTheme
)

@Composable
fun HydroMateTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context)
            else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = HydroTypography,
        content = content
    )
}
