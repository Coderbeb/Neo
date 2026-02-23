package com.neo.assistant.data.dao

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.neo.assistant.data.entities.LogEntry

@Dao
interface LogDao {

    @Query("SELECT * FROM logs_table ORDER BY timestamp DESC LIMIT 500")
    fun getAllLive(): LiveData<List<LogEntry>>

    @Query("SELECT * FROM logs_table ORDER BY timestamp DESC LIMIT :limit")
    suspend fun getRecent(limit: Int = 500): List<LogEntry>

    @Insert
    suspend fun insert(log: LogEntry)

    @Query("DELETE FROM logs_table WHERE id NOT IN (SELECT id FROM logs_table ORDER BY timestamp DESC LIMIT :keepCount)")
    suspend fun deleteOldEntries(keepCount: Int = 500)

    @Query("DELETE FROM logs_table")
    suspend fun clearAll()

    @Query("SELECT COUNT(*) FROM logs_table")
    suspend fun getCount(): Int
}
