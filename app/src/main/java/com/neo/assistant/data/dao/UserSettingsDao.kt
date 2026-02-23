package com.neo.assistant.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.neo.assistant.data.entities.UserSetting

@Dao
interface UserSettingsDao {

    @Query("SELECT setting_value FROM user_settings WHERE setting_key = :key")
    suspend fun get(key: String): String?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun set(setting: UserSetting)

    @Query("SELECT * FROM user_settings")
    suspend fun getAll(): List<UserSetting>

    @Query("DELETE FROM user_settings WHERE setting_key = :key")
    suspend fun delete(key: String)
}
