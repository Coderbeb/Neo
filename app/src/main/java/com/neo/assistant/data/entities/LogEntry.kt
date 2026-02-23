package com.neo.assistant.data.entities

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "logs_table")
data class LogEntry(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    @ColumnInfo(name = "timestamp")
    val timestamp: Long = System.currentTimeMillis(),

    @ColumnInfo(name = "category")
    val category: String,          // "SYSTEM", "DATA", "RUNTIME", "ERROR"

    @ColumnInfo(name = "message")
    val message: String,

    @ColumnInfo(name = "level")
    val level: String = "INFO"     // "INFO", "WARNING", "ERROR", "SUCCESS"
) {
    companion object {
        const val CATEGORY_SYSTEM = "SYSTEM"
        const val CATEGORY_DATA = "DATA"
        const val CATEGORY_RUNTIME = "RUNTIME"
        const val CATEGORY_ERROR = "ERROR"

        const val LEVEL_INFO = "INFO"
        const val LEVEL_WARNING = "WARNING"
        const val LEVEL_ERROR = "ERROR"
        const val LEVEL_SUCCESS = "SUCCESS"
    }
}
