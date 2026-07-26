package com.example.data.local

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface ReminderDao {
    @Query("SELECT * FROM call_reminders WHERE isCompleted = 0 ORDER BY reminderTimeMs ASC")
    fun getPendingReminders(): Flow<List<CallReminderEntity>>

    @Query("SELECT * FROM call_reminders ORDER BY reminderTimeMs DESC")
    fun getAllReminders(): Flow<List<CallReminderEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReminder(reminder: CallReminderEntity): Long

    @Update
    suspend fun updateReminder(reminder: CallReminderEntity)

    @Query("UPDATE call_reminders SET isCompleted = 1 WHERE id = :id")
    suspend fun markCompleted(id: Long)

    @Query("DELETE FROM call_reminders WHERE id = :id")
    suspend fun deleteReminder(id: Long)
}
