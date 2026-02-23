package com.neo.assistant.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.neo.assistant.data.entities.Synonym

@Dao
interface SynonymDao {

    @Query("SELECT * FROM synonyms_table")
    suspend fun getAll(): List<Synonym>

    @Query("SELECT * FROM synonyms_table WHERE phrase = :phrase LIMIT 1")
    suspend fun getByPhrase(phrase: String): Synonym?

    @Query("SELECT * FROM synonyms_table WHERE command_id = :commandId")
    suspend fun getByCommandId(commandId: String): List<Synonym>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(synonym: Synonym)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(synonyms: List<Synonym>)

    @Query("DELETE FROM synonyms_table")
    suspend fun deleteAll()

    @Query("SELECT COUNT(*) FROM synonyms_table")
    suspend fun getCount(): Int
}
