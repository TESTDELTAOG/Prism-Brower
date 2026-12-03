package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "workspaces")
data class WorkspaceEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val key: String,
    val name: String,
    val subtitle: String,
    val iconKey: String,
    val defaultBrowserId: String,
    val accentPresetKey: String,
    val sortOrder: Int
)

@Entity(tableName = "browser_tabs")
data class BrowserTabEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val workspaceKey: String,
    val browserId: String,
    val title: String,
    val url: String,
    val domain: String,
    val isActiveInEngine: Boolean,
    val ramCostMb: Int,
    val trackersCount: Int,
    val pageCategory: String,
    val summarySnippet: String,
    val isIncognito: Boolean = false,
    val lastAccessedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "routing_rules")
data class RoutingRuleEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val pattern: String,
    val targetBrowserId: String,
    val forcePrivateMode: Boolean,
    val isEnabled: Boolean,
    val priority: Int
)

@Entity(tableName = "clipboard_entries")
data class ClipboardEntryEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val content: String,
    val sourceBrowserId: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "scratchpad_notes")
data class ScratchpadNoteEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val markdownContent: String,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "bookmarks")
data class BookmarkEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val url: String,
    val domain: String,
    val browserId: String,
    val folder: String = "Reading List",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "history_entries")
data class HistoryEntryEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val url: String,
    val domain: String,
    val browserId: String,
    val visitedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "downloads")
data class DownloadItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val fileName: String,
    val sourceUrl: String,
    val cleanUrl: String,
    val fileType: String,
    val browserId: String,
    val totalKb: Int,
    val downloadedKb: Int,
    val speedKbps: Int,
    val status: String,
    val trackersStripped: Int,
    val privacyVerified: Boolean,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "vault_entries")
data class VaultEntryEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val siteDomain: String,
    val username: String,
    val passkeyEnabled: Boolean = true,
    val passwordHint: String,
    val encryptedSecret: String = "",
    val ivBase64: String = "",
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "archived_pages")
data class ArchivedPageEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val url: String,
    val domain: String,
    val archivePath: String,
    val fileSizeBytes: Long,
    val archivedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "site_themes")
data class SiteThemeEntity(
    @PrimaryKey val domain: String,
    val presetKey: String,
    val customBgHex: String = "#0B1528",
    val customTextHex: String = "#E2ECFF",
    val customAccentHex: String = "#60A5FA",
    val fontOptionKey: String = "SITE_DEFAULT",
    val customCss: String = "",
    val enabled: Boolean = true,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "quick_dials")
data class QuickDialEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val url: String,
    val accentHex: Long = 0xFF6366F1,
    val sortOrder: Int = 0
)

