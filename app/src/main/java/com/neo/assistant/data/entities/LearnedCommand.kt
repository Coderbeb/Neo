package com.neo.assistant.data.entities

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "learned_commands_table",
    indices = [Index(value = ["input_text"])]
)
data class LearnedCommand(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    @ColumnInfo(name = "input_text")
    val inputText: String,            // the phrase user spoke

    @ColumnInfo(name = "command_id")
    val commandId: String,            // resolved command identifier

    @ColumnInfo(name = "confidence")
    val confidence: Float = 0f,       // 0.0 to 1.0

    @ColumnInfo(name = "usage_count")
    val usageCount: Int = 0,          // how many times this mapping was used

    @ColumnInfo(name = "needs_verification")
    val needsVerification: Boolean = false,  // true if confidence was 60-85%

    @ColumnInfo(name = "created_at")
    val createdAt: Long = System.currentTimeMillis(),

    @ColumnInfo(name = "last_used_at")
    val lastUsedAt: Long = System.currentTimeMillis()
)
