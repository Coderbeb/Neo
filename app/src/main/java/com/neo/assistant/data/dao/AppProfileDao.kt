package com.neo.assistant.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.neo.assistant.data.entities.AppProfile

@Dao
interface AppProfileDao {

    @Query("SELECT * FROM app_profiles WHERE package_name = :packageName")
    suspend fun getByPackage(packageName: String): List<AppProfile>

    @Query("SELECT * FROM app_profiles WHERE package_name = :packageName AND element_name = :elementName LIMIT 1")
    suspend fun getElement(packageName: String, elementName: String): AppProfile?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(profile: AppProfile)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(profiles: List<AppProfile>)

    @Query("DELETE FROM app_profiles WHERE package_name = :packageName")
    suspend fun deleteByPackage(packageName: String)

    @Query("SELECT DISTINCT package_name FROM app_profiles")
    suspend fun getTrainedPackages(): List<String>

    @Query("SELECT COUNT(*) FROM app_profiles")
    suspend fun getCount(): Int
}
