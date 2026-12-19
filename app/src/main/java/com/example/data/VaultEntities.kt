package com.example.data

import androidx.room.Entity
import androidx.room.ColumnInfo
import androidx.room.PrimaryKey

@Entity(tableName = "vault_notes")
data class VaultNoteEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val content: String,
    val category: String = "General",
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "vault_media")
data class VaultMediaEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val uri: String,
    val title: String,
    val mediaType: String = "IMAGE", // IMAGE or VIDEO
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "intruder_logs")
data class IntruderLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val enteredPin: String,
    val timestamp: Long = System.currentTimeMillis(),
    val details: String = "Incorrect PIN attempt on Dialer"
)

@Entity(tableName = "locked_apps")
data class LockedAppEntity(
    @PrimaryKey val packageName: String,
    val appName: String,
    val iconName: String,
    val isLocked: Boolean = true,
    val isHidden: Boolean = false
)

@Entity(tableName = "cloned_apps")
data class ClonedAppEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val originalAppName: String,
    val packageName: String,
    val cloneIndex: Int,
    val accountName: String,
    val storageSizeMb: Int = 45,
    val timestamp: Long = System.currentTimeMillis(),
    @ColumnInfo(defaultValue = "0") val virtualUserId: Int = 0
)
