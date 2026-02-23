package com.neo.assistant.data.entities

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "synonyms_table",
    indices = [Index(value = ["phrase"], unique = true)]
)
data class Synonym(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    @ColumnInfo(name = "phrase")
    val phrase: String,           // e.g., "wifi on karo", "turn on wifi", "wifi chalu kar"

    @ColumnInfo(name = "command_id")
    val commandId: String,        // e.g., "WIFI_ON", "MAKE_CALL", "OPEN_APP"

    @ColumnInfo(name = "language")
    val language: String = "en",  // "hi", "en", "hinglish"

    @ColumnInfo(name = "category")
    val category: String = ""     // "hardware", "navigation", "app", "call", etc.
)
