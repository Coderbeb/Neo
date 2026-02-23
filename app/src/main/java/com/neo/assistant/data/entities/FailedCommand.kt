package com.neo.assistant.data.entities

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "failed_commands_queue")
data class FailedCommand(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    @ColumnInfo(name = "input_text")
    val inputText: String,          // what the user said

    @ColumnInfo(name = "context")
    val context: String = "",       // JSON of last 3 commands for context

    @ColumnInfo(name = "foreground_app")
    val foregroundApp: String = "", // which app was in foreground

    @ColumnInfo(name = "timestamp")
    val timestamp: Long = System.currentTimeMillis(),

    @ColumnInfo(name = "resolved")
    val resolved: Boolean = false,  // true after Gemini processes it

    @ColumnInfo(name = "resolution")
    val resolution: String = ""     // resulting command_id after resolution
)
