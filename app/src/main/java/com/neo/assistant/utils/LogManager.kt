package com.neo.assistant.utils

import android.content.Context
import com.neo.assistant.data.dao.LogDao
import com.neo.assistant.data.entities.LogEntry
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

/**
 * LogManager — singleton accessible from anywhere in the app.
 * Logs are stored in Room database and observed via LiveData in the UI.
 * All database operations run on a background thread.
 */
@Singleton
class LogManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private var logDao: LogDao? = null
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    fun initialize(dao: LogDao) {
        this.logDao = dao
        logInfo("LogManager", "Log system initialized")
    }

    fun logInfo(tag: String, message: String) {
        log(LogEntry.CATEGORY_RUNTIME, "[$tag] $message", LogEntry.LEVEL_INFO)
    }

    fun logSuccess(tag: String, message: String) {
        log(LogEntry.CATEGORY_RUNTIME, "[$tag] $message", LogEntry.LEVEL_SUCCESS)
    }

    fun logWarning(tag: String, message: String) {
        log(LogEntry.CATEGORY_RUNTIME, "[$tag] $message", LogEntry.LEVEL_WARNING)
    }

    fun logError(tag: String, message: String) {
        log(LogEntry.CATEGORY_ERROR, "[$tag] $message", LogEntry.LEVEL_ERROR)
    }

    fun logSystem(message: String) {
        log(LogEntry.CATEGORY_SYSTEM, message, LogEntry.LEVEL_INFO)
    }

    fun logData(message: String) {
        log(LogEntry.CATEGORY_DATA, message, LogEntry.LEVEL_INFO)
    }

    fun logHeard(text: String) {
        log(LogEntry.CATEGORY_RUNTIME, "Heard: \"$text\"", LogEntry.LEVEL_INFO)
    }

    fun logCommand(command: String, phase: String) {
        log(LogEntry.CATEGORY_RUNTIME, "Resolved via $phase: $command", LogEntry.LEVEL_INFO)
    }

    fun logExecuted(action: String, success: Boolean) {
        if (success) {
            log(LogEntry.CATEGORY_RUNTIME, "Executed: $action", LogEntry.LEVEL_SUCCESS)
        } else {
            log(LogEntry.CATEGORY_ERROR, "Failed: $action", LogEntry.LEVEL_ERROR)
        }
    }

    fun logSpoke(text: String) {
        log(LogEntry.CATEGORY_RUNTIME, "Speaking: \"$text\"", LogEntry.LEVEL_INFO)
    }

    fun logStateChange(from: String, to: String) {
        log(LogEntry.CATEGORY_RUNTIME, "State: $from → $to", LogEntry.LEVEL_INFO)
    }

    private fun log(category: String, message: String, level: String) {
        val entry = LogEntry(
            timestamp = System.currentTimeMillis(),
            category = category,
            message = message,
            level = level
        )

        scope.launch {
            try {
                logDao?.insert(entry)
                // Auto-trim old entries
                logDao?.deleteOldEntries(Constants.MAX_LOG_ENTRIES)
            } catch (e: Exception) {
                // If database fails, just print to logcat — don't crash
                android.util.Log.e("LogManager", "Failed to insert log: ${e.message}")
            }
        }
    }
}
