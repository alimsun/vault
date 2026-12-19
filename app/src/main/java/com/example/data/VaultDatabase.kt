package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.migration.Migration
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [VaultNoteEntity::class, VaultMediaEntity::class, IntruderLogEntity::class, LockedAppEntity::class, ClonedAppEntity::class],
    version = 4,
    exportSchema = false
)
abstract class VaultDatabase : RoomDatabase() {
    abstract fun vaultDao(): VaultDao

    companion object {
        @Volatile
        private var INSTANCE: VaultDatabase? = null

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    DELETE FROM cloned_apps
                    WHERE (packageName = 'com.whatsapp' AND accountName = 'Work Account (+1 555-9876)')
                       OR (packageName = 'com.instagram.android' AND accountName = 'Creator Page (@vault_creator)')
                    """.trimIndent()
                )
            }
        }

        private val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE cloned_apps ADD COLUMN virtualUserId INTEGER NOT NULL DEFAULT 0")
                db.execSQL("DELETE FROM cloned_apps")
            }
        }

        fun getDatabase(context: Context): VaultDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    VaultDatabase::class.java,
                    "dialer_vault.db"
                )
                    .addMigrations(MIGRATION_2_3)
                    .addMigrations(MIGRATION_3_4)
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

            }
        }
    }
}
