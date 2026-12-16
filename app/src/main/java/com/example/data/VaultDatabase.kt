package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [VaultNoteEntity::class, VaultMediaEntity::class, IntruderLogEntity::class, LockedAppEntity::class, ClonedAppEntity::class],
    version = 2,
    exportSchema = false
)
abstract class VaultDatabase : RoomDatabase() {
    abstract fun vaultDao(): VaultDao

    companion object {
        @Volatile
        private var INSTANCE: VaultDatabase? = null

        fun getDatabase(context: Context): VaultDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    VaultDatabase::class.java,
                    "dialer_vault.db"
                )
                    .fallbackToDestructiveMigration()
                    .addCallback(VaultCallback())
                    .build()
                INSTANCE = instance
                instance
            }
        }

        private class VaultCallback : RoomDatabase.Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                INSTANCE?.let { database ->
                    CoroutineScope(Dispatchers.IO).launch {
                        populateInitialData(database.vaultDao())
                    }
                }
            }

            suspend fun populateInitialData(dao: VaultDao) {
                dao.insertNote(
                    VaultNoteEntity(
                        title = "Welcome to Dialer Vault",
                        content = "Your secret files, photos, and notes are safe here. Dial your secret PIN on the fake dialer keypad and press the call button to open this vault anytime!",
                        category = "Security"
                    )
                )
                dao.insertLockedApp(LockedAppEntity("com.whatsapp", "WhatsApp", "chat", true, false))
                dao.insertLockedApp(LockedAppEntity("com.instagram.android", "Instagram", "camera", true, false))
                dao.insertLockedApp(LockedAppEntity("org.telegram.messenger", "Telegram", "send", true, false))
                dao.insertLockedApp(LockedAppEntity("com.google.android.apps.photos", "Google Photos", "photo", true, true))

                // Initial Cloned Apps (Parallel Space Virtualization)
                dao.insertClonedApp(
                    ClonedAppEntity(
                        originalAppName = "WhatsApp",
                        packageName = "com.whatsapp",
                        cloneIndex = 1,
                        accountName = "Work Account (+1 555-9876)",
                        storageSizeMb = 128
                    )
                )
                dao.insertClonedApp(
                    ClonedAppEntity(
                        originalAppName = "Instagram",
                        packageName = "com.instagram.android",
                        cloneIndex = 2,
                        accountName = "Creator Page (@vault_creator)",
                        storageSizeMb = 210
                    )
                )
            }
        }
    }
}
