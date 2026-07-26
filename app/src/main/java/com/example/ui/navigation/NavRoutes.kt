package com.example.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.ui.graphics.vector.ImageVector

sealed class Screen(
    val route: String,
    val title: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    object Home : Screen("home", "Home", Icons.Filled.Home, Icons.Outlined.Home)
    object DialPad : Screen("dialpad", "Keypad", Icons.Filled.Dialpad, Icons.Outlined.Dialpad)
    object Contacts : Screen("contacts", "Contacts", Icons.Filled.Contacts, Icons.Outlined.Contacts)
    object History : Screen("history", "Recents", Icons.Filled.History, Icons.Outlined.History)
    object Spam : Screen("spam", "Spam", Icons.Filled.Shield, Icons.Outlined.Shield)
    object Analytics : Screen("analytics", "Analytics", Icons.Filled.BarChart, Icons.Outlined.BarChart)
    object Vault : Screen("vault", "Vault", Icons.Filled.Lock, Icons.Outlined.Lock)
    object Settings : Screen("settings", "Settings", Icons.Filled.Settings, Icons.Outlined.Settings)
}

val mainBottomNavScreens = listOf(
    Screen.Home,
    Screen.DialPad,
    Screen.Contacts,
    Screen.History,
    Screen.Analytics
)
