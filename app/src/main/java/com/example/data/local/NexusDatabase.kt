package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        WorkspaceEntity::class,
        BrowserTabEntity::class,
        RoutingRuleEntity::class,
        ClipboardEntryEntity::class,
        ScratchpadNoteEntity::class,
        BookmarkEntity::class,
        HistoryEntryEntity::class,
        DownloadItemEntity::class,
        VaultEntryEntity::class,
        ArchivedPageEntity::class,
        SiteThemeEntity::class,
        QuickDialEntity::class
    ],
    version = 5,
    exportSchema = false
)
abstract class NexusDatabase : RoomDatabase() {
    abstract fun nexusDao(): NexusDao

    companion object {
        @Volatile
        private var INSTANCE: NexusDatabase? = null

        fun getInstance(context: Context): NexusDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    NexusDatabase::class.java,
                    "nexushub.db"
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
