package com.neo.assistant.data

import android.content.Context
import android.util.Log
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.neo.assistant.data.NeoDatabase
import com.neo.assistant.data.entities.AppProfile
import com.neo.assistant.data.entities.Synonym
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * DatabaseSeeder — loads synonym + app profile data from assets/
 * into Room on first launch.
 *
 * Only runs if tables are empty (fresh install).
 */
@Singleton
class DatabaseSeeder @Inject constructor(
    @ApplicationContext private val context: Context,
    private val database: NeoDatabase
) {
    companion object {
        private const val TAG = "DBSeeder"
    }

    data class SynonymEntry(
        val phrase: String,
        val commandId: String,
        val language: String,
        val category: String
    )

    data class AppProfileEntry(
        val packageName: String,
        val elementName: String,
        val findBy: String,
        val findValue: String,
        val action: String = "click"
    )

    /**
     * Seeds DB from synonyms.json + app_profiles.json if tables are empty.
     * Returns total entries inserted.
     */
    suspend fun seedIfNeeded(): Int = withContext(Dispatchers.IO) {
        var total = 0
        total += seedSynonyms()
        total += seedAppProfiles()
        total
    }

    /**
     * Seed synonyms from synonyms.json.
     */
    private suspend fun seedSynonyms(): Int {
        val dao = database.synonymDao()
        val existing = dao.getCount()

        if (existing > 0) {
            Log.i(TAG, "Synonyms already seeded ($existing entries)")
            return 0
        }

        return try {
            val json = context.assets.open("synonyms.json")
                .bufferedReader().use { it.readText() }

            val type = object : TypeToken<List<SynonymEntry>>() {}.type
            val entries: List<SynonymEntry> = Gson().fromJson(json, type)

            val synonyms = entries.map { entry ->
                Synonym(
                    phrase = entry.phrase.lowercase().trim(),
                    commandId = entry.commandId,
                    language = entry.language,
                    category = entry.category
                )
            }

            dao.insertAll(synonyms)
            Log.i(TAG, "Seeded ${synonyms.size} synonyms from JSON")
            synonyms.size
        } catch (e: Exception) {
            Log.e(TAG, "Synonym seed failed: ${e.message}")
            0
        }
    }

    /**
     * Seed app profiles from app_profiles.json.
     */
    private suspend fun seedAppProfiles(): Int {
        val dao = database.appProfileDao()

        // Check if already seeded by looking for any profile
        val existing = dao.getCount()
        if (existing > 0) {
            Log.i(TAG, "App profiles already seeded ($existing entries)")
            return 0
        }

        return try {
            val json = context.assets.open("app_profiles.json")
                .bufferedReader().use { it.readText() }

            val type = object : TypeToken<List<AppProfileEntry>>() {}.type
            val entries: List<AppProfileEntry> = Gson().fromJson(json, type)

            val profiles = entries.map { entry ->
                AppProfile(
                    packageName = entry.packageName,
                    elementName = entry.elementName,
                    findBy = entry.findBy,
                    findValue = entry.findValue,
                    action = entry.action
                )
            }

            dao.insertAll(profiles)

            // Count unique apps
            val uniqueApps = profiles.map { it.packageName }.distinct().size
            Log.i(TAG, "Seeded ${profiles.size} app profile entries for $uniqueApps apps")
            profiles.size
        } catch (e: Exception) {
            Log.e(TAG, "App profile seed failed: ${e.message}")
            0
        }
    }
}
