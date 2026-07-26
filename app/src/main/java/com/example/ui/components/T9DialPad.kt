package com.example.ui.components

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class T9Key(val digit: String, val letters: String)

val t9Keys = listOf(
    T9Key("1", "Voicemail"),
    T9Key("2", "A B C"),
    T9Key("3", "D E F"),
    T9Key("4", "G H I"),
    T9Key("5", "J K L"),
    T9Key("6", "M N O"),
    T9Key("7", "P Q R S"),
    T9Key("8", "T U V"),
    T9Key("9", "W X Y Z"),
    T9Key("*", "P"),
    T9Key("0", "+"),
    T9Key("#", "W")
)

@Composable
fun T9DialPad(
    digits: String,
    selectedSimSlot: Int,
    countryCode: String,
    onDigitClick: (String) -> Unit,
    onDeleteClick: () -> Unit,
    onClearDigits: () -> Unit,
    onCallClick: (simSlot: Int) -> Unit,
    onSimSlotChange: (Int) -> Unit,
    onCountryCodeChange: (String) -> Unit,
    onVoiceDialClick: () -> Unit,
    onAddContactClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showCountryMenu by remember { mutableStateOf(false) }
    val countryList = listOf("+1 (USA)", "+44 (UK)", "+91 (IN)", "+81 (JP)", "+49 (DE)", "+33 (FR)", "+61 (AU)")

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Top Toolbar Row: Country Code Selector & Add Contact / Voice Dial
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box {
                FilterChip(
                    selected = true,
                    onClick = { showCountryMenu = true },
                    label = { Text(countryCode, fontWeight = FontWeight.Bold) },
                    trailingIcon = { Icon(Icons.Default.ArrowDropDown, contentDescription = null) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                )
                DropdownMenu(
                    expanded = showCountryMenu,
                    onDismissRequest = { showCountryMenu = false }
                ) {
                    countryList.forEach { codeStr ->
                        DropdownMenuItem(
                            text = { Text(codeStr) },
                            onClick = {
                                val codeOnly = codeStr.split(" ")[0]
                                onCountryCodeChange(codeOnly)
                                showCountryMenu = false
                            }
                        )
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (digits.isNotEmpty()) {
                    IconButton(onClick = onAddContactClick) {
                        Icon(Icons.Default.PersonAdd, contentDescription = "Add Contact", tint = MaterialTheme.colorScheme.primary)
                    }
                }
                IconButton(onClick = onVoiceDialClick) {
                    Icon(Icons.Default.Mic, contentDescription = "Voice Dial", tint = MaterialTheme.colorScheme.secondary)
                }
            }
        }

        // Display Dialed Digits
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Text(
                text = digits.ifEmpty { "Enter Number or Name" },
                fontSize = if (digits.length > 12) 22.sp else 28.sp,
                fontWeight = FontWeight.Bold,
                color = if (digits.isEmpty()) MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f) else MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.testTag("dialpad_digits_text")
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // 3x4 Grid Keypad
        val rows = t9Keys.chunked(3)
        rows.forEach { rowKeys ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                rowKeys.forEach { key ->
                    T9KeyButton(
                        key = key,
                        onClick = { onDigitClick(key.digit) },
                        onLongClick = {
                            if (key.digit == "0") onDigitClick("+")
                            else if (key.digit == "1") onDigitClick("100") // Voicemail speed dial
                        }
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Action Row: SIM Slot Selector & Dual Call Buttons & Delete
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // SIM Slot Switcher Button
            IconButton(
                onClick = { onSimSlotChange(if (selectedSimSlot == 1) 2 else 1) },
                modifier = Modifier
                    .size(52.dp)
                    .clip(CircleShape)
            ) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.fillMaxSize()
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = "SIM $selectedSimSlot",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            // SIM 1 Call Button
            Button(
                onClick = { onCallClick(1) },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981)),
                shape = CircleShape,
                modifier = Modifier
                    .height(56.dp)
                    .weight(1f)
                    .padding(horizontal = 6.dp)
                    .testTag("call_sim1_button")
            ) {
                Icon(Icons.Default.Call, contentDescription = "Call SIM 1", tint = Color.White)
                Spacer(modifier = Modifier.width(4.dp))
                Text("SIM 1", color = Color.White, fontWeight = FontWeight.Bold)
            }

            // SIM 2 Call Button
            Button(
                onClick = { onCallClick(2) },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF3B82F6)),
                shape = CircleShape,
                modifier = Modifier
                    .height(56.dp)
                    .weight(1f)
                    .padding(horizontal = 6.dp)
                    .testTag("call_sim2_button")
            ) {
                Icon(Icons.Default.Call, contentDescription = "Call SIM 2", tint = Color.White)
                Spacer(modifier = Modifier.width(4.dp))
                Text("SIM 2", color = Color.White, fontWeight = FontWeight.Bold)
            }

            // Delete / Backspace Button
            IconButton(
                onClick = onDeleteClick,
                enabled = digits.isNotEmpty(),
                modifier = Modifier
                    .size(52.dp)
                    .testTag("dialpad_backspace_button")
            ) {
                Icon(
                    imageVector = Icons.Default.Backspace,
                    contentDescription = "Delete",
                    tint = if (digits.isNotEmpty()) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.3f)
                )
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun T9KeyButton(
    key: T9Key,
    onClick: () -> Unit,
    onLongClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .size(72.dp)
            .clip(CircleShape)
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick
            )
            .testTag("t9_key_${key.digit}"),
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = key.digit,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            if (key.letters.isNotEmpty()) {
                Text(
                    text = key.letters,
                    fontSize = 9.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}
