package com.example.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.CallLogEntity
import com.example.data.local.CallType
import com.example.ui.components.CallLogCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CallHistoryScreen(
    callLogs: List<CallLogEntity>,
    pinnedCallLogs: List<CallLogEntity>,
    onInitiateCall: (String) -> Unit,
    onPinToggle: (CallLogEntity) -> Unit,
    onDeleteLog: (CallLogEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf("All") }
    var selectedSimFilter by remember { mutableStateOf(0) } // 0 = All, 1 = SIM 1, 2 = SIM 2

    val filterOptions = listOf("All", "Missed", "Incoming", "Outgoing", "Spam", "Rejected")

    val filteredLogs = remember(callLogs, searchQuery, selectedFilter, selectedSimFilter) {
        callLogs.filter { log ->
            val matchesType = when (selectedFilter) {
                "All" -> true
                "Missed" -> log.callType == CallType.MISSED
                "Incoming" -> log.callType == CallType.INCOMING
                "Outgoing" -> log.callType == CallType.OUTGOING
                "Spam" -> log.callType == CallType.SPAM
                "Rejected" -> log.callType == CallType.REJECTED
                else -> true
            }

            val matchesSim = if (selectedSimFilter == 0) true else log.simSlot == selectedSimFilter

            val matchesQuery = if (searchQuery.isBlank()) true else {
                val q = searchQuery.lowercase()
                log.callerName.lowercase().contains(q) ||
                        log.phoneNumber.contains(q) ||
                        log.callNote.lowercase().contains(q) ||
                        log.aiSummary.lowercase().contains(q)
            }

            matchesType && matchesSim && matchesQuery
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
            .testTag("call_history_screen")
    ) {
        Spacer(modifier = Modifier.height(8.dp))

        // Search Bar
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("Search call history, notes, AI summaries...") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { searchQuery = "" }) {
                        Icon(Icons.Default.Close, contentDescription = "Clear")
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth().testTag("history_search_input")
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Filter Type & SIM Slot Selection
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            LazyRow(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(filterOptions) { opt ->
                    FilterChip(
                        selected = selectedFilter == opt,
                        onClick = { selectedFilter = opt },
                        label = { Text(opt, fontSize = 12.sp) }
                    )
                }
            }

            // SIM Filter Toggle
            FilterChip(
                selected = selectedSimFilter != 0,
                onClick = { selectedSimFilter = (selectedSimFilter + 1) % 3 },
                label = { Text(if (selectedSimFilter == 0) "All SIMs" else "SIM $selectedSimFilter", fontSize = 11.sp, fontWeight = FontWeight.Bold) }
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Call Logs List
        if (filteredLogs.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.History, contentDescription = null, modifier = Modifier.size(64.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f))
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("No call logs match selected filters", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
                items(filteredLogs, key = { it.id }) { log ->
                    CallLogCard(
                        log = log,
                        onCallClick = { onInitiateCall(log.phoneNumber) },
                        onPinToggle = { onPinToggle(log) },
                        onDeleteClick = { onDeleteLog(log) },
                        onViewDetail = {}
                    )
                }
            }
        }
    }
}
