package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

@Composable
fun OngoingCallScreen(
    callerName: String,
    phoneNumber: String,
    simSlot: Int,
    startTimeMs: Long,
    isMuted: Boolean,
    isSpeaker: Boolean,
    isOnHold: Boolean,
    isRecording: Boolean,
    callNote: String,
    onToggleMute: () -> Unit,
    onToggleSpeaker: () -> Unit,
    onToggleHold: () -> Unit,
    onToggleRecord: () -> Unit,
    onNoteChange: (String) -> Unit,
    onEndCall: () -> Unit
) {
    var elapsedSeconds by remember { mutableStateOf(0) }
    var showKeypadOverlay by remember { mutableStateOf(false) }
    var showNoteEditor by remember { mutableStateOf(false) }

    LaunchedEffect(startTimeMs) {
        while (true) {
            elapsedSeconds = ((System.currentTimeMillis() - startTimeMs) / 1000).toInt()
            delay(1000)
        }
    }

    val formattedTime = remember(elapsedSeconds) {
        val mins = elapsedSeconds / 60
        val secs = elapsedSeconds % 60
        String.format("%02d:%02d", mins, secs)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF090D16),
                        Color(0xFF131B2E),
                        Color(0xFF1E293B)
                    )
                )
            )
            .padding(24.dp)
            .testTag("ongoing_call_screen"),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Spacer(modifier = Modifier.height(20.dp))

            // Call Quality & SIM Indicator
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFF10B981).copy(alpha = 0.2f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Hd, contentDescription = null, tint = Color(0xFF10B981), modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("HD Voice • SIM $simSlot", fontSize = 11.sp, color = Color(0xFF10B981), fontWeight = FontWeight.Bold)
                    }
                }
                if (isRecording) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFFEF4444).copy(alpha = 0.2f)
                    ) {
                        Text("REC", fontSize = 11.sp, color = Color(0xFFEF4444), fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                    }
                }
            }

            // Caller Details
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                ContactAvatar(name = callerName, size = 90.dp)
                Spacer(modifier = Modifier.height(16.dp))
                Text(text = callerName, fontSize = 26.sp, fontWeight = FontWeight.Bold, color = Color.White)
                Spacer(modifier = Modifier.height(4.dp))
                Text(text = phoneNumber, fontSize = 16.sp, color = Color.White.copy(alpha = 0.7f))
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = if (isOnHold) "CALL ON HOLD" else formattedTime,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isOnHold) Color(0xFFF59E0B) else Color(0xFF00E5FF)
                )
            }

            // In-Call Note Editor Sheet
            AnimatedVisibility(visible = showNoteEditor) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color(0xFF1E293B),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("In-Call Notes & Action Items", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(6.dp))
                        OutlinedTextField(
                            value = callNote,
                            onValueChange = onNoteChange,
                            placeholder = { Text("Type key details discussed...") },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White
                            ),
                            modifier = Modifier.fillMaxWidth().height(80.dp)
                        )
                    }
                }
            }

            // Controls Grid (2 Rows of 3 Buttons)
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    // Mute
                    CallControlButton(
                        icon = if (isMuted) Icons.Default.MicOff else Icons.Default.Mic,
                        label = if (isMuted) "Unmute" else "Mute",
                        isActive = isMuted,
                        onClick = onToggleMute
                    )

                    // Keypad
                    CallControlButton(
                        icon = Icons.Default.Dialpad,
                        label = "Keypad",
                        isActive = showKeypadOverlay,
                        onClick = { showKeypadOverlay = !showKeypadOverlay }
                    )

                    // Speaker
                    CallControlButton(
                        icon = if (isSpeaker) Icons.Default.VolumeUp else Icons.Default.VolumeDown,
                        label = "Speaker",
                        isActive = isSpeaker,
                        onClick = onToggleSpeaker
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    // Hold
                    CallControlButton(
                        icon = if (isOnHold) Icons.Default.PlayArrow else Icons.Default.Pause,
                        label = if (isOnHold) "Resume" else "Hold",
                        isActive = isOnHold,
                        onClick = onToggleHold
                    )

                    // Record
                    CallControlButton(
                        icon = Icons.Default.FiberManualRecord,
                        label = if (isRecording) "Recording" else "Record",
                        isActive = isRecording,
                        activeColor = Color(0xFFEF4444),
                        onClick = onToggleRecord
                    )

                    // Notes
                    CallControlButton(
                        icon = Icons.Default.EditNote,
                        label = "Notes",
                        isActive = showNoteEditor,
                        onClick = { showNoteEditor = !showNoteEditor }
                    )
                }

                Spacer(modifier = Modifier.height(32.dp))

                // End Call Button
                FloatingActionButton(
                    onClick = onEndCall,
                    containerColor = Color(0xFFEF4444),
                    shape = CircleShape,
                    modifier = Modifier.size(72.dp).testTag("end_call_button")
                ) {
                    Icon(Icons.Default.CallEnd, contentDescription = "End Call", tint = Color.White, modifier = Modifier.size(32.dp))
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun CallControlButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    isActive: Boolean,
    activeColor: Color = MaterialTheme.colorScheme.primary,
    onClick: () -> Unit
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        IconButton(
            onClick = onClick,
            modifier = Modifier
                .size(60.dp)
                .clip(CircleShape)
                .background(if (isActive) activeColor else Color.White.copy(alpha = 0.15f))
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (isActive) Color.White else Color.White,
                modifier = Modifier.size(26.dp)
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(text = label, fontSize = 11.sp, color = Color.White.copy(alpha = 0.8f))
    }
}
