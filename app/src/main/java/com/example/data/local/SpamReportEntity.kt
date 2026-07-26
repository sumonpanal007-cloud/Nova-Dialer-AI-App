package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "spam_reports")
data class SpamReportEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val phoneNumber: String,
    val label: String, // e.g. "Telemarketer", "Robocall", "Scam Risk", "Debt Collector"
    val riskScore: Int = 85, // 0 - 100
    val reportCount: Int = 1,
    val isBlocked: Boolean = true,
    val category: String = "Telemarketer",
    val createdAt: Long = System.currentTimeMillis()
)
