package com.neo.assistant.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.neo.assistant.data.entities.ContactAlias

@Dao
interface ContactAliasDao {

    @Query("SELECT * FROM contact_aliases")
    suspend fun getAll(): List<ContactAlias>

    @Query("SELECT * FROM contact_aliases WHERE alias_name = :alias LIMIT 1")
    suspend fun getByAlias(alias: String): ContactAlias?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(alias: ContactAlias)

    @Delete
    suspend fun delete(alias: ContactAlias)

    @Query("SELECT COUNT(*) FROM contact_aliases")
    suspend fun getCount(): Int
}
