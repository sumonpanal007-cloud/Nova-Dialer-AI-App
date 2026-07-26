package com.example.data.local

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface CallLogDao {
    @Query("SELECT * FROM call_logs WHERE isHidden = 0 ORDER BY timestamp DESC")
    fun getAllCallLogs(): Flow<List<CallLogEntity>>

    @Query("SELECT * FROM call_logs WHERE isHidden = 1 ORDER BY timestamp DESC")
    fun getHiddenCallLogs(): Flow<List<CallLogEntity>>

    @Query("SELECT * FROM call_logs WHERE callType = :type AND isHidden = 0 ORDER BY timestamp DESC")
    fun getCallLogsByType(type: CallType): Flow<List<CallLogEntity>>

    @Query("SELECT * FROM call_logs WHERE simSlot = :simSlot AND isHidden = 0 ORDER BY timestamp DESC")
    fun getCallLogsBySim(simSlot: Int): Flow<List<CallLogEntity>>

    @Query("SELECT * FROM call_logs WHERE isPinned = 1 AND isHidden = 0 ORDER BY timestamp DESC")
    fun getPinnedCallLogs(): Flow<List<CallLogEntity>>

    @Query("SELECT * FROM call_logs WHERE id = :id LIMIT 1")
    suspend fun getCallLogById(id: Long): CallLogEntity?

    @Query("""
        SELECT * FROM call_logs 
        WHERE isHidden = 0 AND (
            callerName LIKE '%' || :query || '%' OR 
            phoneNumber LIKE '%' || :query || '%' OR 
            callNote LIKE '%' || :query || '%'
        ) 
        ORDER BY timestamp DESC
    """)
    fun searchCallLogs(query: String): Flow<List<CallLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCallLog(log: CallLogEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCallLogs(logs: List<CallLogEntity>)

    @Update
    suspend fun updateCallLog(log: CallLogEntity)

    @Delete
    suspend fun deleteCallLog(log: CallLogEntity)

    @Query("DELETE FROM call_logs WHERE id IN (:ids)")
    suspend fun deleteCallLogs(ids: List<Long>)

    @Query("DELETE FROM call_logs")
    suspend fun clearAll()
}
