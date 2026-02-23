package com.neo.assistant.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.neo.assistant.data.entities.LearnedCommand

@Dao
interface LearnedCommandDao {

    @Query("SELECT * FROM learned_commands_table WHERE input_text = :inputText LIMIT 1")
    suspend fun getByInputText(inputText: String): LearnedCommand?

    @Query("SELECT * FROM learned_commands_table ORDER BY usage_count DESC")
    suspend fun getAll(): List<LearnedCommand>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(command: LearnedCommand)

    @Query("UPDATE learned_commands_table SET usage_count = usage_count + 1, last_used_at = :timestamp WHERE input_text = :inputText")
    suspend fun updateUsageCount(inputText: String, timestamp: Long = System.currentTimeMillis())

    @Query("DELETE FROM learned_commands_table WHERE last_used_at < :threshold")
    suspend fun deleteOld(threshold: Long)

    @Query("SELECT COUNT(*) FROM learned_commands_table")
    suspend fun getCount(): Int
}
