package com.example.data.local

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface SpamDao {
    @Query("SELECT * FROM spam_reports ORDER BY reportCount DESC")
    fun getAllSpamReports(): Flow<List<SpamReportEntity>>

    @Query("SELECT * FROM spam_reports WHERE phoneNumber = :phone LIMIT 1")
    suspend fun getSpamReportByPhone(phone: String): SpamReportEntity?

    @Query("SELECT * FROM spam_reports WHERE isBlocked = 1")
    fun getBlockedList(): Flow<List<SpamReportEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSpamReport(report: SpamReportEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSpamReports(reports: List<SpamReportEntity>)

    @Update
    suspend fun updateSpamReport(report: SpamReportEntity)

    @Query("DELETE FROM spam_reports WHERE id = :id")
    suspend fun deleteSpamReportById(id: Long)
}
