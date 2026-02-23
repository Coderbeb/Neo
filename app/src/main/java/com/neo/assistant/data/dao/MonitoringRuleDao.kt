package com.neo.assistant.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.neo.assistant.data.entities.MonitoringRule

@Dao
interface MonitoringRuleDao {

    @Query("SELECT * FROM monitoring_rules WHERE active = 1")
    suspend fun getActive(): List<MonitoringRule>

    @Query("SELECT * FROM monitoring_rules WHERE contact_name = :contactName")
    suspend fun getByContact(contactName: String): List<MonitoringRule>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(rule: MonitoringRule)

    @Update
    suspend fun update(rule: MonitoringRule)

    @Delete
    suspend fun delete(rule: MonitoringRule)

    @Query("SELECT COUNT(*) FROM monitoring_rules WHERE active = 1")
    suspend fun getActiveCount(): Int
}
