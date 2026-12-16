package com.example.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface VaultDao {
    // Notes
    @Query("SELECT * FROM vault_notes ORDER BY timestamp DESC")
    fun getAllNotes(): Flow<List<VaultNoteEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNote(note: VaultNoteEntity)

    @Delete
    suspend fun deleteNote(note: VaultNoteEntity)

    // Media
    @Query("SELECT * FROM vault_media ORDER BY timestamp DESC")
    fun getAllMedia(): Flow<List<VaultMediaEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMedia(media: VaultMediaEntity)

    @Delete
    suspend fun deleteMedia(media: VaultMediaEntity)

    // Intruder Logs
    @Query("SELECT * FROM intruder_logs ORDER BY timestamp DESC")
    fun getAllIntruderLogs(): Flow<List<IntruderLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertIntruderLog(log: IntruderLogEntity)

    @Query("DELETE FROM intruder_logs")
    suspend fun clearIntruderLogs()

    // Locked Apps
    @Query("SELECT * FROM locked_apps")
    fun getAllLockedApps(): Flow<List<LockedAppEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLockedApp(app: LockedAppEntity)

    @Update
    suspend fun updateLockedApp(app: LockedAppEntity)

    // Cloned Apps (Parallel Space Virtualization)
    @Query("SELECT * FROM cloned_apps ORDER BY timestamp DESC")
    fun getAllClonedApps(): Flow<List<ClonedAppEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertClonedApp(clonedApp: ClonedAppEntity)

    @Delete
    suspend fun deleteClonedApp(clonedApp: ClonedAppEntity)
}
