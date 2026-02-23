package com.neo.assistant.data.repository

import com.neo.assistant.data.dao.UserSettingsDao
import com.neo.assistant.data.entities.UserSetting
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SettingsRepository @Inject constructor(
    private val settingsDao: UserSettingsDao
) {
    // In-memory cache for fast reads
    private val cache = HashMap<String, String>()

    suspend fun loadAll() {
        val settings = settingsDao.getAll()
        cache.clear()
        for (setting in settings) {
            cache[setting.key] = setting.value
        }
    }

    fun get(key: String): String? = cache[key]

    fun getBoolean(key: String, default: Boolean = false): Boolean {
        return cache[key]?.toBooleanStrictOrNull() ?: default
    }

    fun getInt(key: String, default: Int = 0): Int {
        return cache[key]?.toIntOrNull() ?: default
    }

    fun getLong(key: String, default: Long = 0L): Long {
        return cache[key]?.toLongOrNull() ?: default
    }

    fun getFloat(key: String, default: Float = 0f): Float {
        return cache[key]?.toFloatOrNull() ?: default
    }

    suspend fun set(key: String, value: String) {
        settingsDao.set(UserSetting(key = key, value = value))
        cache[key] = value
    }

    suspend fun setBoolean(key: String, value: Boolean) = set(key, value.toString())
    suspend fun setInt(key: String, value: Int) = set(key, value.toString())
    suspend fun setLong(key: String, value: Long) = set(key, value.toString())
    suspend fun setFloat(key: String, value: Float) = set(key, value.toString())

    suspend fun delete(key: String) {
        settingsDao.delete(key)
        cache.remove(key)
    }

    fun isSetupComplete(): Boolean = getBoolean(UserSetting.KEY_FIRST_SETUP_COMPLETE)
    fun getLanguagePreference(): String = get(UserSetting.KEY_LANGUAGE_PREFERENCE) ?: "en"
}
