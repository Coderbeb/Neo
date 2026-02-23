package com.neo.assistant.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.neo.assistant.data.dao.*
import com.neo.assistant.data.entities.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.io.InputStreamReader

@Database(
    entities = [
        Synonym::class,
        LearnedCommand::class,
        FailedCommand::class,
        CommandHistory::class,
        ContactAlias::class,
        UserSetting::class,
        AppProfile::class,
        MonitoringRule::class,
        LogEntry::class
    ],
    version = 1,
    exportSchema = true
)
abstract class NeoDatabase : RoomDatabase() {

    abstract fun synonymDao(): SynonymDao
    abstract fun learnedCommandDao(): LearnedCommandDao
    abstract fun failedCommandDao(): FailedCommandDao
    abstract fun commandHistoryDao(): CommandHistoryDao
    abstract fun contactAliasDao(): ContactAliasDao
    abstract fun userSettingsDao(): UserSettingsDao
    abstract fun appProfileDao(): AppProfileDao
    abstract fun monitoringRuleDao(): MonitoringRuleDao
    abstract fun logDao(): LogDao

    companion object {
        const val DATABASE_NAME = "neo_database"

        /**
         * Creates a RoomDatabase.Callback that populates synonyms from assets/synonyms.json
         * and app profiles from assets/app_profiles.json on first database creation.
         */
        fun createPopulateCallback(context: Context): Callback {
            return object : Callback() {
                override fun onCreate(db: SupportSQLiteDatabase) {
                    super.onCreate(db)
                    // Populate database on background thread after creation
                    CoroutineScope(Dispatchers.IO).launch {
                        val database = Room.databaseBuilder(
                            context.applicationContext,
                            NeoDatabase::class.java,
                            DATABASE_NAME
                        ).build()

                        // Load synonyms from assets
                        try {
                            val inputStream = context.assets.open("synonyms.json")
                            val reader = InputStreamReader(inputStream)
                            val type = object : TypeToken<List<SynonymJson>>() {}.type
                            val synonymsJson: List<SynonymJson> = Gson().fromJson(reader, type)
                            reader.close()

                            val synonyms = synonymsJson.map { json ->
                                Synonym(
                                    phrase = json.phrase.lowercase().trim(),
                                    commandId = json.commandId,
                                    language = json.language,
                                    category = json.category
                                )
                            }
                            database.synonymDao().insertAll(synonyms)
                        } catch (e: Exception) {
                            // Log error but don't crash — synonyms can be loaded later
                            e.printStackTrace()
                        }

                        // Load app profiles from assets
                        try {
                            val inputStream = context.assets.open("app_profiles.json")
                            val reader = InputStreamReader(inputStream)
                            val type = object : TypeToken<List<AppProfileJson>>() {}.type
                            val profilesJson: List<AppProfileJson> = Gson().fromJson(reader, type)
                            reader.close()

                            val profiles = profilesJson.map { json ->
                                AppProfile(
                                    packageName = json.packageName,
                                    elementName = json.elementName,
                                    findBy = json.findBy,
                                    findValue = json.findValue,
                                    action = json.action
                                )
                            }
                            database.appProfileDao().insertAll(profiles)
                        } catch (e: Exception) {
                            e.printStackTrace()
                        }
                    }
                }
            }
        }
    }

    // JSON parsing helper classes
    data class SynonymJson(
        val phrase: String,
        val commandId: String,
        val language: String = "en",
        val category: String = ""
    )

    data class AppProfileJson(
        val packageName: String,
        val elementName: String,
        val findBy: String,
        val findValue: String,
        val action: String = "click"
    )
}
