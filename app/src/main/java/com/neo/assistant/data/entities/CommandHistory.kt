package com.neo.assistant.data.entities

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "command_history")
data class CommandHistory(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    @ColumnInfo(name = "input_text")
    val inputText: String,            // what the user said

    @ColumnInfo(name = "resolved_command")
    val resolvedCommand: String,      // which command was resolved

    @ColumnInfo(name = "was_successful")
    val wasSuccessful: Boolean = true, // did the action succeed

    @ColumnInfo(name = "response_text")
    val responseText: String = "",    // what Neo said back

    @ColumnInfo(name = "timestamp")
    val timestamp: Long = System.currentTimeMillis()
)
