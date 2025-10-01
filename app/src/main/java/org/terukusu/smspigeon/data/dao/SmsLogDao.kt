package org.terukusu.smspigeon.data.dao

import androidx.lifecycle.LiveData
import androidx.room.*
import org.terukusu.smspigeon.data.model.SmsLog

@Dao
interface SmsLogDao {
    @Insert
    suspend fun insert(log: SmsLog): Long

    @Query("SELECT * FROM sms_logs ORDER BY receivedAt DESC LIMIT :limit")
    fun getRecentLogs(limit: Int = 100): LiveData<List<SmsLog>>

    @Query("SELECT * FROM sms_logs WHERE forwarded = 1 ORDER BY forwardedAt DESC")
    fun getForwardedLogs(): LiveData<List<SmsLog>>

    @Query("SELECT * FROM sms_logs WHERE forwarded = 0 ORDER BY receivedAt ASC")
    suspend fun getUnforwardedLogs(): List<SmsLog>

    @Query("UPDATE sms_logs SET forwarded = 1, forwardedAt = :timestamp WHERE id = :id")
    suspend fun markAsForwarded(id: Long, timestamp: Long)

    @Query("UPDATE sms_logs SET errorMessage = :error WHERE id = :id")
    suspend fun setError(id: Long, error: String)

    @Query("DELETE FROM sms_logs WHERE receivedAt < :timestamp")
    suspend fun deleteOldLogs(timestamp: Long)
}