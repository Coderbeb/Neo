package com.neo.assistant.data.entities

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "app_profiles",
    indices = [Index(value = ["package_name"])]
)
data class AppProfile(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    @ColumnInfo(name = "package_name")
    val packageName: String,       // e.g., "com.whatsapp", "com.instagram.android"

    @ColumnInfo(name = "element_name")
    val elementName: String,       // e.g., "search_button", "send_button", "chat_input"

    @ColumnInfo(name = "find_by")
    val findBy: String,            // "id", "description", "text", "class"

    @ColumnInfo(name = "find_value")
    val findValue: String,         // e.g., "menuitem_search", "Search", "Send"

    @ColumnInfo(name = "action")
    val action: String = "click"   // "click", "type", "scroll", "long_press"
)
