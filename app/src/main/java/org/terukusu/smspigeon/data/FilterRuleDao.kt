package org.terukusu.smspigeon.data

import androidx.room.*
import org.terukusu.smspigeon.data.model.FilterRule

@Dao
interface FilterRuleDao {
    @Query("SELECT * FROM filter_rules WHERE filterId = :filterId ORDER BY `order` ASC")
    suspend fun getRulesForFilter(filterId: Long): List<FilterRule>

    @Insert
    suspend fun insert(rule: FilterRule): Long

    @Update
    suspend fun update(rule: FilterRule)

    @Delete
    suspend fun delete(rule: FilterRule)

    @Query("DELETE FROM filter_rules WHERE filterId = :filterId")
    suspend fun deleteAllForFilter(filterId: Long)

    @Insert
    suspend fun insertAll(rules: List<FilterRule>)
}
