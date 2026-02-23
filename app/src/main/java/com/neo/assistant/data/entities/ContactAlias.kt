package com.neo.assistant.data.entities

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "contact_aliases",
    indices = [Index(value = ["alias_name"])]
)
data class ContactAlias(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    @ColumnInfo(name = "alias_name")
    val aliasName: String,         // e.g., "Mom", "Doctor", "Boss"

    @ColumnInfo(name = "actual_name")
    val actualName: String,        // e.g., "Geeta Sharma"

    @ColumnInfo(name = "phone_number")
    val phoneNumber: String        // e.g., "+919876543210"
)
