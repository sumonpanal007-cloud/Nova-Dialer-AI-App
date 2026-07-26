package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// Sleek Interface Palette (Light Lavender & Deep Purple)
val SleekBackground = Color(0xFFFCF8FF)
val SleekSurface = Color(0xFFFFFFFF)
val SleekSurfaceVariant = Color(0xFFF3EDF7)
val SleekPrimary = Color(0xFF211044)
val SleekPrimaryContainer = Color(0xFFEADDFF)
val SleekOnPrimaryContainer = Color(0xFF21005D)
val SleekSecondary = Color(0xFF65558F)
val SleekSecondaryContainer = Color(0xFFE8DEF8)
val SleekTertiary = Color(0xFFD0BCFF)
val SleekAccent = Color(0xFF10B981) // Emerald green
val SleekError = Color(0xFFB3261E)

val SleekOnBackground = Color(0xFF211044)
val SleekOnSurface = Color(0xFF1D1B20)
val SleekOnSurfaceMuted = Color(0xFF625B71)

// Midnight Cyber Palette
val CyberBackground = Color(0xFF090D16)
val CyberSurface = Color(0xFF131B2E)
val CyberSurfaceVariant = Color(0xFF1E293B)
val CyberPrimary = Color(0xFF00E5FF)
val CyberSecondary = Color(0xFFA855F7)
val CyberTertiary = Color(0xFF38BDF8)
val CyberAccent = Color(0xFFF43F5E)

val CyberOnBackground = Color(0xFFF8FAFC)
val CyberOnSurface = Color(0xFFE2E8F0)
val CyberOnSurfaceMuted = Color(0xFF94A3B8)

// AMOLED Black Palette
val AmoledBackground = Color(0xFF000000)
val AmoledSurface = Color(0xFF121212)
val AmoledPrimary = Color(0xFF00F0FF)

// Radiant Sunset Palette
val SunsetPrimary = Color(0xFF8B5CF6)
val SunsetSecondary = Color(0xFFEC4899)
val SunsetTertiary = Color(0xFFF59E0B)

enum class AppThemeMode {
    SLEEK_INTERFACE,
    CYBER_DARK,
    AMOLED_BLACK,
    RADIANT_SUNSET,
    DYNAMIC_SYSTEM
}
