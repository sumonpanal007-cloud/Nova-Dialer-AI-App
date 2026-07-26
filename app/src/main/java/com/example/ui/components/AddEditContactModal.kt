package com.example.ui.components

import androidx.compose.foundation.clickable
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
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.local.ContactEntity

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditContactModal(
    contactToEdit: ContactEntity? = null,
    initialPhoneNumber: String = "",
    onDismiss: () -> Unit,
    onSave: (ContactEntity) -> Unit
) {
    var name by remember { mutableStateOf(contactToEdit?.name ?: "") }
    var phone by remember { mutableStateOf(contactToEdit?.phoneNumber ?: initialPhoneNumber) }
    var secondaryPhone by remember { mutableStateOf(contactToEdit?.secondaryPhone ?: "") }
    var email by remember { mutableStateOf(contactToEdit?.email ?: "") }
    var company by remember { mutableStateOf(contactToEdit?.company ?: "") }
    var jobTitle by remember { mutableStateOf(contactToEdit?.jobTitle ?: "") }
    var category by remember { mutableStateOf(contactToEdit?.groupCategory ?: "General") }
    var storageLocation by remember { mutableStateOf(contactToEdit?.storageLocation ?: "Google Account (Gmail)") }
    var notes by remember { mutableStateOf(contactToEdit?.notes ?: "") }
    var isFavorite by remember { mutableStateOf(contactToEdit?.isFavorite ?: false) }

    val storageOptions = listOf(
        "Google Account (Gmail)" to Icons.Default.CloudSync,
        "SIM 1 (Grameenphone/Robi)" to Icons.Default.SimCard,
        "SIM 2 (Banglalink/Teletalk)" to Icons.Default.SimCard,
        "Device Storage" to Icons.Default.PhoneAndroid
    )

    val categories = listOf("General", "Family", "Business", "VIP", "Friends")

    var showStorageMenu by remember { mutableStateOf(false) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .fillMaxHeight(0.88f)
                .testTag("add_edit_contact_dialog"),
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (contactToEdit == null) "Create New Contact" else "Edit Contact",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close")
                    }
                }

                HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))

                // Scrollable Form Fields
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Storage Account Selector (Gmail / SIM 1 / SIM 2 / Device)
                    Column {
                        Text(
                            text = "Save Contact To",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { showStorageMenu = !showStorageMenu }
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    val icon = when {
                                        storageLocation.contains("Gmail", ignoreCase = true) -> Icons.Default.CloudSync
                                        storageLocation.contains("SIM", ignoreCase = true) -> Icons.Default.SimCard
                                        else -> Icons.Default.PhoneAndroid
                                    }
                                    Icon(
                                        imageVector = icon,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(
                                        text = storageLocation,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                }
                                Icon(
                                    imageVector = Icons.Default.ArrowDropDown,
                                    contentDescription = "Select Storage",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }

                        DropdownMenu(
                            expanded = showStorageMenu,
                            onDismissRequest = { showStorageMenu = false }
                        ) {
                            storageOptions.forEach { (option, iconVec) ->
                                DropdownMenuItem(
                                    text = {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(iconVec, contentDescription = null, modifier = Modifier.size(18.dp))
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(option, fontSize = 13.sp)
                                        }
                                    },
                                    onClick = {
                                        storageLocation = option
                                        showStorageMenu = false
                                    }
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Full Name *") },
                        singleLine = true,
                        leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
                        modifier = Modifier.fillMaxWidth().testTag("input_contact_name")
                    )

                    // Phone input with Bangladesh BD helper button (+880)
                    Column {
                        OutlinedTextField(
                            value = phone,
                            onValueChange = { phone = it },
                            label = { Text("Phone Number *") },
                            singleLine = true,
                            leadingIcon = { Icon(Icons.Default.Phone, contentDescription = null) },
                            trailingIcon = {
                                if (!phone.startsWith("+880")) {
                                    AssistChip(
                                        onClick = {
                                            phone = if (phone.startsWith("0")) "+880" + phone.substring(1)
                                            else "+880$phone"
                                        },
                                        label = { Text("+880 BD", fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                                    )
                                }
                            },
                            modifier = Modifier.fillMaxWidth().testTag("input_contact_phone")
                        )
                    }

                    OutlinedTextField(
                        value = secondaryPhone,
                        onValueChange = { secondaryPhone = it },
                        label = { Text("Secondary Phone / Work") },
                        singleLine = true,
                        leadingIcon = { Icon(Icons.Default.PhoneIphone, contentDescription = null) },
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = { Text("Email Address") },
                        singleLine = true,
                        leadingIcon = { Icon(Icons.Default.Email, contentDescription = null) },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = company,
                            onValueChange = { company = it },
                            label = { Text("Company") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = jobTitle,
                            onValueChange = { jobTitle = it },
                            label = { Text("Title") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    // Category Selection Chips
                    Text("Group Category", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        categories.forEach { cat ->
                            FilterChip(
                                selected = category == cat,
                                onClick = { category = cat },
                                label = { Text(cat, fontSize = 12.sp) }
                            )
                        }
                    }

                    OutlinedTextField(
                        value = notes,
                        onValueChange = { notes = it },
                        label = { Text("Notes & Address") },
                        modifier = Modifier.fillMaxWidth().height(80.dp)
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Add to Favorites", fontWeight = FontWeight.Medium)
                        Switch(
                            checked = isFavorite,
                            onCheckedChange = { isFavorite = it }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Action Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Cancel")
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            if (name.isNotBlank() && phone.isNotBlank()) {
                                onSave(
                                    ContactEntity(
                                        id = contactToEdit?.id ?: 0,
                                        name = name,
                                        phoneNumber = phone,
                                        secondaryPhone = secondaryPhone,
                                        email = email,
                                        company = company,
                                        jobTitle = jobTitle,
                                        groupCategory = category,
                                        storageLocation = storageLocation,
                                        notes = notes,
                                        isFavorite = isFavorite,
                                        avatarColorHex = contactToEdit?.avatarColorHex ?: "#3B82F6"
                                    )
                                )
                                onDismiss()
                            }
                        },
                        enabled = name.isNotBlank() && phone.isNotBlank(),
                        modifier = Modifier.testTag("save_contact_button")
                    ) {
                        Icon(Icons.Default.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Save Contact")
                    }
                }
            }
        }
    }
}

