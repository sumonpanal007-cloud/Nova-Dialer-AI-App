package com.example.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.ContactEntity
import com.example.ui.components.ContactAvatar
import com.example.ui.components.T9DialPad

@Composable
fun DialPadScreen(
    digits: String,
    selectedSimSlot: Int,
    countryCode: String,
    searchResults: List<ContactEntity>,
    onDigitClick: (String) -> Unit,
    onDeleteClick: () -> Unit,
    onClearDigits: () -> Unit,
    onCallClick: (simSlot: Int) -> Unit,
    onSimSlotChange: (Int) -> Unit,
    onCountryCodeChange: (String) -> Unit,
    onVoiceDialClick: () -> Unit,
    onAddContactClick: () -> Unit,
    onContactSelect: (ContactEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .testTag("dialpad_screen")
    ) {
        // T9 Search Match Results List (if digits entered)
        if (digits.isNotEmpty()) {
            Surface(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                color = MaterialTheme.colorScheme.background
            ) {
                if (searchResults.isEmpty()) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "No contacts match \"$digits\"",
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 14.sp
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            TextButton(onClick = onAddContactClick) {
                                Icon(Icons.Default.PersonAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Create New Contact for $digits")
                            }
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        item {
                            Text(
                                text = "T9 Search Matches (${searchResults.size})",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(bottom = 4.dp)
                            )
                        }
                        items(searchResults) { contact ->
                            Card(
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { onContactSelect(contact) }
                            ) {
                                Row(
                                    modifier = Modifier
                                        .padding(12.dp)
                                        .fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        ContactAvatar(name = contact.name, colorHex = contact.avatarColorHex, size = 40.dp)
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Column {
                                            Text(contact.name, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                            Text(contact.phoneNumber, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                    }
                                    IconButton(onClick = { onContactSelect(contact) }) {
                                        Icon(Icons.Default.Call, contentDescription = "Call", tint = Color(0xFF10B981))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        } else {
            Spacer(modifier = Modifier.weight(1f))
        }

        // T9 Dial Pad Component
        T9DialPad(
            digits = digits,
            selectedSimSlot = selectedSimSlot,
            countryCode = countryCode,
            onDigitClick = onDigitClick,
            onDeleteClick = onDeleteClick,
            onClearDigits = onClearDigits,
            onCallClick = onCallClick,
            onSimSlotChange = onSimSlotChange,
            onCountryCodeChange = onCountryCodeChange,
            onVoiceDialClick = onVoiceDialClick,
            onAddContactClick = onAddContactClick
        )
    }
}
