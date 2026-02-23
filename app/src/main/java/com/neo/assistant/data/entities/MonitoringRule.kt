package com.neo.assistant.data.entities

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "monitoring_rules")
data class MonitoringRule(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    @ColumnInfo(name = "contact_name")
    val contactName: String,        // e.g., "Rahul", "Mom"

    @ColumnInfo(name = "app_package")
    val appPackage: String? = null,  // null = all apps, or specific like "com.whatsapp"

    @ColumnInfo(name = "action")
    val action: String = "announce_immediately", // "announce_immediately" or "log_silently"

    @ColumnInfo(name = "active")
    val active: Boolean = true
)
