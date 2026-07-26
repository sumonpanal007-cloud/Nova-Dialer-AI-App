package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class CallType {
    INCOMING, OUTGOING, MISSED, REJECTED, SPAM, VIDEO
}

@Entity(tableName = "call_logs")
data class CallLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val contactId: Long? = null,
    val callerName: String,
    val phoneNumber: String,
    val callType: CallType,
    val timestamp: Long = System.currentTimeMillis(),
    val durationSeconds: Int = 0,
    val simSlot: Int = 1, // 1 or 2
    val isPinned: Boolean = false,
    val isHidden: Boolean = false,
    val callNote: String = "",
    val aiSummary: String = "",
    val actionItems: String = "" // Comma or bullet separated
)
