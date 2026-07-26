package com.example.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.local.ContactEntity

@Composable
fun ContactDetailDialog(
    contact: ContactEntity,
    onDismiss: () -> Unit,
    onCallClick: () -> Unit,
    onSmsClick: () -> Unit,
    onFavoriteToggle: () -> Unit,
    onHideToVaultToggle: () -> Unit,
    onShareQr: () -> Unit,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier.padding(12.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Header with Close & Edit
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close")
                    }
                    Row {
                        IconButton(onClick = onShareQr) {
                            Icon(Icons.Default.QrCode, contentDescription = "Share QR")
                        }
                        IconButton(onClick = onEditClick) {
                            Icon(Icons.Default.Edit, contentDescription = "Edit")
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                ContactAvatar(name = contact.name, colorHex = contact.avatarColorHex, size = 72.dp)
                Spacer(modifier = Modifier.height(12.dp))

                Text(contact.name, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                Text(contact.phoneNumber, fontSize = 16.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)

                if (contact.company.isNotBlank() || contact.jobTitle.isNotBlank()) {
                    Text(
                        listOf(contact.jobTitle, contact.company).filter { it.isNotBlank() }.joinToString(" at "),
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Action Bar (Call, SMS, Favorite, Hide)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    IconButton(onClick = onCallClick) {
                        Icon(Icons.Default.Call, contentDescription = "Call", tint = Color(0xFF10B981))
                    }
                    IconButton(onClick = onSmsClick) {
                        Icon(Icons.Default.Message, contentDescription = "SMS", tint = Color(0xFF3B82F6))
                    }
                    IconButton(onClick = onFavoriteToggle) {
                        Icon(
                            Icons.Default.Star,
                            contentDescription = "Favorite",
                            tint = if (contact.isFavorite) Color(0xFFF59E0B) else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = onHideToVaultToggle) {
                        Icon(
                            if (contact.isHidden) Icons.Default.Visibility else Icons.Default.Lock,
                            contentDescription = "Private Vault",
                            tint = MaterialTheme.colorScheme.secondary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Detail Fields
                DetailRow(
                    icon = when {
                        contact.storageLocation.contains("Gmail", ignoreCase = true) -> Icons.Default.CloudSync
                        contact.storageLocation.contains("SIM", ignoreCase = true) -> Icons.Default.SimCard
                        else -> Icons.Default.PhoneAndroid
                    },
                    label = "Saved Location",
                    value = contact.storageLocation
                )

                if (contact.email.isNotBlank()) {
                    DetailRow(icon = Icons.Default.Email, label = "Email", value = contact.email)
                }

                if (contact.notes.isNotBlank()) {
                    DetailRow(icon = Icons.Default.Notes, label = "Notes & AI Context", value = contact.notes)
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Delete Contact Button
                TextButton(
                    onClick = {
                        onDeleteClick()
                        onDismiss()
                    }
                ) {
                    Icon(Icons.Default.Delete, contentDescription = null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Delete Contact", color = MaterialTheme.colorScheme.error, fontSize = 13.sp)
                }
            }
        }
    }
}

@Composable
private fun DetailRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(10.dp))
        Column {
            Text(label, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, fontSize = 13.sp, fontWeight = FontWeight.Medium)
        }
    }
}
