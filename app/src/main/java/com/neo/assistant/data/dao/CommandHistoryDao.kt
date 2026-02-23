package com.neo.assistant.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.neo.assistant.data.entities.CommandHistory

@Dao
interface CommandHistoryDao {

    @Query("SELECT * FROM command_history ORDER BY timestamp DESC LIMIT :limit")
    suspend fun getRecent(limit: Int = 200): List<CommandHistory>

    @Query("SELECT * FROM command_history ORDER BY timestamp DESC LIMIT 5")
    suspend fun getLast5(): List<CommandHistory>

    @Insert
    suspend fun insert(history: CommandHistory)

    @Query("DELETE FROM command_history WHERE id NOT IN (SELECT id FROM command_history ORDER BY timestamp DESC LIMIT :keepCount)")
    suspend fun deleteOldEntries(keepCount: Int = 200)

    @Query("SELECT COUNT(*) FROM command_history")
    suspend fun getCount(): Int
}
