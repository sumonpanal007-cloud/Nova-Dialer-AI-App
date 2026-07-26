package com.example.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.AppThemeMode

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    currentThemeMode: AppThemeMode,
    onThemeChange: (AppThemeMode) -> Unit,
    onShowNotice: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var showPremiumModal by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
            .verticalScroll(rememberScrollState())
            .testTag("settings_screen")
    ) {
        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Settings & Preferences",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Default Dialer Banner
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.PhoneInTalk, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(28.dp))
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text("Default Phone App", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Text("Nova Dialer is ready as your primary dialer.", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                TextButton(onClick = { onShowNotice("To set as system default, go to Android Settings -> Default Apps -> Phone app.") }) {
                    Text("Check")
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Appearance / Theme Section
        Text("Theme & Visual Style", fontWeight = FontWeight.Bold, fontSize = 15.sp)
        Spacer(modifier = Modifier.height(8.dp))

        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                ThemeOptionItem(
                    title = "Sleek Interface (Default)",
                    subtitle = "Soft lavender tint with deep purple accents & smooth rounded containers",
                    isSelected = currentThemeMode == AppThemeMode.SLEEK_INTERFACE,
                    onClick = { onThemeChange(AppThemeMode.SLEEK_INTERFACE) }
                )
                ThemeOptionItem(
                    title = "Cyber Dark",
                    subtitle = "High contrast futuristic neon dark theme",
                    isSelected = currentThemeMode == AppThemeMode.CYBER_DARK,
                    onClick = { onThemeChange(AppThemeMode.CYBER_DARK) }
                )
                ThemeOptionItem(
                    title = "AMOLED Black",
                    subtitle = "Pure black background for maximum battery saving",
                    isSelected = currentThemeMode == AppThemeMode.AMOLED_BLACK,
                    onClick = { onThemeChange(AppThemeMode.AMOLED_BLACK) }
                )
                ThemeOptionItem(
                    title = "Radiant Sunset",
                    subtitle = "Warm purple & sunset gold accents",
                    isSelected = currentThemeMode == AppThemeMode.RADIANT_SUNSET,
                    onClick = { onThemeChange(AppThemeMode.RADIANT_SUNSET) }
                )
                ThemeOptionItem(
                    title = "Dynamic Material You",
                    subtitle = "Adapts to system wallpaper colors (Android 12+)",
                    isSelected = currentThemeMode == AppThemeMode.DYNAMIC_SYSTEM,
                    onClick = { onThemeChange(AppThemeMode.DYNAMIC_SYSTEM) }
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Data & Backup Section
        Text("Data Management & Backup", fontWeight = FontWeight.Bold, fontSize = 15.sp)
        Spacer(modifier = Modifier.height(8.dp))

        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                TextButton(
                    onClick = { onShowNotice("Exported contacts and call logs backup to internal storage.") },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Export Backup (JSON)", fontSize = 14.sp)
                        }
                        Icon(Icons.Default.ChevronRight, contentDescription = null)
                    }
                }

                TextButton(
                    onClick = { onShowNotice("Backup database synced successfully.") },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.CloudSync, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Cloud Sync Status", fontSize = 14.sp)
                        }
                        Icon(Icons.Default.ChevronRight, contentDescription = null)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Premium Nova AI Upgrade Card
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.secondaryContainer
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.WorkspacePremium, contentDescription = null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(28.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Nova Dialer Pro", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSecondaryContainer)
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text("Unlimited Gemini Call Summaries, Smart Spam Risk Scanner, and Private Vault Encryption.", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSecondaryContainer)
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = { showPremiumModal = true },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("View Pro Features")
                }
            }
        }

        Spacer(modifier = Modifier.height(32.dp))
    }

    if (showPremiumModal) {
        AlertDialog(
            onDismissRequest = { showPremiumModal = false },
            title = { Text("Nova Dialer Pro Active") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("✓ Unlimited Gemini AI Call Summaries")
                    Text("✓ Advanced Community Spam Shield")
                    Text("✓ Pin-Protected Private Vault")
                    Text("✓ Dual SIM Auto-Rules & Analytics")
                    Text("✓ Custom AMOLED & Cyber Themes")
                }
            },
            confirmButton = {
                Button(onClick = { showPremiumModal = false }) {
                    Text("Awesome!")
                }
            }
        )
    }
}

@Composable
private fun ThemeOptionItem(
    title: String,
    subtitle: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
            Text(subtitle, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        RadioButton(selected = isSelected, onClick = onClick)
    }
}
