package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CallEnd
import androidx.compose.material.icons.filled.Message
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun IncomingCallOverlay(
    callerName: String,
    phoneNumber: String,
    spamRiskScore: Int = 0,
    onAnswer: () -> Unit,
    onReject: (quickSms: String?) -> Unit
) {
    var showQuickSmsOptions by remember { mutableStateOf(false) }
    val quickSmsList = listOf(
        "In a meeting. Can I call you back?",
        "On my way. Will call in 10 minutes.",
        "Please text me instead.",
        "Busy right now."
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF0F172A),
                        Color(0xFF1E1B4B),
                        Color(0xFF311B92)
                    )
                )
            )
            .padding(24.dp)
            .testTag("incoming_call_overlay"),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Spacer(modifier = Modifier.height(40.dp))

            // Spam Risk Warning Banner
            if (spamRiskScore > 50) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color(0xFFDC2626)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Shield, contentDescription = null, tint = Color.White)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "HIGH SPAM RISK ($spamRiskScore%) • Suspected Telemarketer",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }
                }
            }

            // Caller Info
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                ContactAvatar(name = callerName, size = 100.dp)
                Spacer(modifier = Modifier.height(20.dp))
                Text(
                    text = callerName,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = phoneNumber,
                    fontSize = 18.sp,
                    color = Color.White.copy(alpha = 0.7f)
                )
                Text(
                    text = "Incoming Call...",
                    fontSize = 14.sp,
                    color = Color(0xFF00E5FF),
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }

            // Quick Reply SMS menu
            AnimatedVisibility(visible = showQuickSmsOptions) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color.Black.copy(alpha = 0.8f),
                    modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("Send Quick Message Reply:", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(6.dp))
                        quickSmsList.forEach { sms ->
                            TextButton(
                                onClick = { onReject(sms) },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(sms, color = Color(0xFF38BDF8), fontSize = 13.sp)
                            }
                        }
                    }
                }
            }

            // Call Action Buttons (Answer / Quick SMS / Decline)
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                IconButton(
                    onClick = { showQuickSmsOptions = !showQuickSmsOptions },
                    modifier = Modifier.padding(bottom = 24.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Message,
                        contentDescription = "Quick Reply SMS",
                        tint = Color.White.copy(alpha = 0.8f),
                        modifier = Modifier.size(28.dp)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Reject Button
                    FloatingActionButton(
                        onClick = { onReject(null) },
                        containerColor = Color(0xFFEF4444),
                        shape = CircleShape,
                        modifier = Modifier.size(72.dp).testTag("decline_call_button")
                    ) {
                        Icon(Icons.Default.CallEnd, contentDescription = "Decline Call", tint = Color.White, modifier = Modifier.size(32.dp))
                    }

                    // Answer Button
                    FloatingActionButton(
                        onClick = onAnswer,
                        containerColor = Color(0xFF10B981),
                        shape = CircleShape,
                        modifier = Modifier.size(72.dp).testTag("answer_call_button")
                    ) {
                        Icon(Icons.Default.Call, contentDescription = "Answer Call", tint = Color.White, modifier = Modifier.size(32.dp))
                    }
                }
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}
