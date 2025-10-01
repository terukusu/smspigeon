package org.terukusu.smspigeon.data.dao

import androidx.lifecycle.LiveData
import androidx.room.*
import org.terukusu.smspigeon.data.model.SmsFilter

@Dao
interface SmsFilterDao {
    @Query("SELECT * FROM sms_filters WHERE enabled = 1 ORDER BY priority ASC")
    suspend fun getActiveFilters(): List<SmsFilter>

    @Query("SELECT * FROM sms_filters ORDER BY priority ASC")
    fun getAllFilters(): LiveData<List<SmsFilter>>

    @Query("SELECT * FROM sms_filters WHERE id = :id")
    suspend fun getFilterById(id: Long): SmsFilter?

    @Insert
    suspend fun insert(filter: SmsFilter): Long

    @Update
    suspend fun update(filter: SmsFilter)

    @Delete
    suspend fun delete(filter: SmsFilter)

    @Query("UPDATE sms_filters SET enabled = :enabled WHERE id = :id")
    suspend fun setEnabled(id: Long, enabled: Boolean)

    @Query("UPDATE sms_filters SET priority = :priority WHERE id = :id")
    suspend fun updatePriority(id: Long, priority: Int)
}