package com.example.ui.theme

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

private val SleekLightColorScheme = lightColorScheme(
    primary = SleekPrimary,
    onPrimary = Color.White,
    primaryContainer = SleekPrimaryContainer,
    onPrimaryContainer = SleekOnPrimaryContainer,
    secondary = SleekSecondary,
    onSecondary = Color.White,
    secondaryContainer = SleekSecondaryContainer,
    onSecondaryContainer = Color(0xFF1D192B),
    tertiary = SleekTertiary,
    onTertiary = SleekOnPrimaryContainer,
    background = SleekBackground,
    surface = SleekSurface,
    surfaceVariant = SleekSurfaceVariant,
    onBackground = SleekOnBackground,
    onSurface = SleekOnSurface,
    onSurfaceVariant = SleekOnSurfaceMuted,
    error = SleekError
)

private val CyberDarkColorScheme = darkColorScheme(
    primary = CyberPrimary,
    secondary = CyberSecondary,
    tertiary = CyberTertiary,
    background = CyberBackground,
    surface = CyberSurface,
    surfaceVariant = CyberSurfaceVariant,
    onBackground = CyberOnBackground,
    onSurface = CyberOnSurface,
    onSurfaceVariant = CyberOnSurfaceMuted,
    error = CyberAccent
)

private val AmoledDarkColorScheme = darkColorScheme(
    primary = AmoledPrimary,
    secondary = CyberSecondary,
    tertiary = CyberPrimary,
    background = AmoledBackground,
    surface = AmoledSurface,
    surfaceVariant = Color(0xFF1E1E1E),
    onBackground = Color.White,
    onSurface = Color.White,
    onSurfaceVariant = Color(0xFFA0A0A0)
)

private val SunsetColorScheme = darkColorScheme(
    primary = SunsetPrimary,
    secondary = SunsetSecondary,
    tertiary = SunsetTertiary,
    background = Color(0xFF0F0C20),
    surface = Color(0xFF1D1736),
    surfaceVariant = Color(0xFF2A224B),
    onBackground = Color(0xFFF9FAFB),
    onSurface = Color(0xFFF3F4F6)
)

@Composable
fun NovaDialerTheme(
    themeMode: AppThemeMode = AppThemeMode.SLEEK_INTERFACE,
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val colorScheme = when (themeMode) {
        AppThemeMode.SLEEK_INTERFACE -> SleekLightColorScheme
        AppThemeMode.CYBER_DARK -> CyberDarkColorScheme
        AppThemeMode.AMOLED_BLACK -> AmoledDarkColorScheme
        AppThemeMode.RADIANT_SUNSET -> SunsetColorScheme
        AppThemeMode.DYNAMIC_SYSTEM -> {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
            } else SleekLightColorScheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
