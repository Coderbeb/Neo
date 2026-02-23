package com.neo.assistant.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.neo.assistant.data.entities.FailedCommand

@Dao
interface FailedCommandDao {

    @Query("SELECT * FROM failed_commands_queue WHERE resolved = 0 ORDER BY timestamp DESC")
    suspend fun getUnresolved(): List<FailedCommand>

    @Insert
    suspend fun insert(command: FailedCommand)

    @Query("UPDATE failed_commands_queue SET resolved = 1, resolution = :resolution WHERE id = :id")
    suspend fun markResolved(id: Long, resolution: String)

    @Query("DELETE FROM failed_commands_queue WHERE resolved = 1")
    suspend fun deleteResolved()

    @Query("SELECT COUNT(*) FROM failed_commands_queue WHERE resolved = 0")
    suspend fun getUnresolvedCount(): Int
}
