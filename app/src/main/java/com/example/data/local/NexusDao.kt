package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface NexusDao {
    // Workspaces
    @Query("SELECT * FROM workspaces ORDER BY sortOrder ASC")
    fun observeWorkspaces(): Flow<List<WorkspaceEntity>>

    @Query("SELECT COUNT(*) FROM workspaces")
    suspend fun workspaceCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWorkspaces(items: List<WorkspaceEntity>)

    // Browser Tabs
    @Query("SELECT * FROM browser_tabs ORDER BY lastAccessedAt DESC")
    fun observeAllTabs(): Flow<List<BrowserTabEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTab(tab: BrowserTabEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTabs(tabs: List<BrowserTabEntity>)

    @Query("UPDATE browser_tabs SET isActiveInEngine = 0 WHERE browserId = :browserId")
    suspend fun clearActiveTabForBrowser(browserId: String)

    @Query("UPDATE browser_tabs SET isActiveInEngine = 1, lastAccessedAt = :timestamp WHERE id = :tabId")
    suspend fun activateTab(tabId: Int, timestamp: Long = System.currentTimeMillis())

    @Query("DELETE FROM browser_tabs WHERE id = :tabId")
    suspend fun deleteTabById(tabId: Int)

    // Routing Rules
    @Query("SELECT * FROM routing_rules ORDER BY priority ASC, id ASC")
    fun observeRoutingRules(): Flow<List<RoutingRuleEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRoutingRule(rule: RoutingRuleEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRoutingRules(rules: List<RoutingRuleEntity>)

    @Update
    suspend fun updateRoutingRule(rule: RoutingRuleEntity)

    @Query("DELETE FROM routing_rules WHERE id = :ruleId")
    suspend fun deleteRoutingRuleById(ruleId: Int)

    // Clipboard History
    @Query("SELECT * FROM clipboard_entries ORDER BY createdAt DESC LIMIT 30")
    fun observeClipboardEntries(): Flow<List<ClipboardEntryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertClipboardEntry(entry: ClipboardEntryEntity)

    @Query("DELETE FROM clipboard_entries WHERE id = :id")
    suspend fun deleteClipboardById(id: Int)

    // Scratchpad Notes
    @Query("SELECT * FROM scratchpad_notes ORDER BY updatedAt DESC")
    fun observeScratchpadNotes(): Flow<List<ScratchpadNoteEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertScratchpadNote(note: ScratchpadNoteEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertScratchpadNotes(notes: List<ScratchpadNoteEntity>)

    @Update
    suspend fun updateScratchpadNote(note: ScratchpadNoteEntity)

    @Query("DELETE FROM scratchpad_notes WHERE id = :id")
    suspend fun deleteScratchpadById(id: Int)

    // Bookmarks
    @Query("SELECT * FROM bookmarks ORDER BY createdAt DESC")
    fun observeBookmarks(): Flow<List<BookmarkEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBookmark(bookmark: BookmarkEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBookmarks(bookmarks: List<BookmarkEntity>)

    @Query("DELETE FROM bookmarks WHERE id = :id")
    suspend fun deleteBookmarkById(id: Int)

    // Cross-Browser History
    @Query("SELECT * FROM history_entries ORDER BY visitedAt DESC LIMIT 80")
    fun observeHistory(): Flow<List<HistoryEntryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHistoryEntry(entry: HistoryEntryEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHistoryEntries(entries: List<HistoryEntryEntity>)

    @Query("DELETE FROM history_entries")
    suspend fun clearHistory()

    // Downloads
    @Query("SELECT * FROM downloads ORDER BY createdAt DESC")
    fun observeDownloads(): Flow<List<DownloadItemEntity>>

    @Query("SELECT * FROM downloads WHERE status = 'DOWNLOADING'")
    suspend fun getActiveDownloads(): List<DownloadItemEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDownload(item: DownloadItemEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDownloads(items: List<DownloadItemEntity>)

    @Update
    suspend fun updateDownload(item: DownloadItemEntity)

    @Query("DELETE FROM downloads WHERE id = :id")
    suspend fun deleteDownloadById(id: Int)

    // Passwords & Passkeys Vault
    @Query("SELECT * FROM vault_entries ORDER BY updatedAt DESC")
    fun observeVaultEntries(): Flow<List<VaultEntryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVaultEntry(entry: VaultEntryEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVaultEntries(entries: List<VaultEntryEntity>)

    @Query("DELETE FROM vault_entries WHERE id = :id")
    suspend fun deleteVaultEntryById(id: Int)

    // Auto-Destruct Incognito Tabs
    @Query("DELETE FROM browser_tabs WHERE isIncognito = 1")
    suspend fun deleteAllIncognitoTabs(): Int

    // Offline Page Archives
    @Query("SELECT * FROM archived_pages ORDER BY archivedAt DESC")
    fun observeArchivedPages(): Flow<List<ArchivedPageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertArchivedPage(page: ArchivedPageEntity): Long

    @Query("DELETE FROM archived_pages WHERE id = :id")
    suspend fun deleteArchivedPageById(id: Int)

    // Per-Site Custom Themes & CSS
    @Query("SELECT * FROM site_themes ORDER BY updatedAt DESC")
    fun observeSiteThemes(): Flow<List<SiteThemeEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSiteTheme(theme: SiteThemeEntity)

    @Query("DELETE FROM site_themes WHERE domain = :domain")
    suspend fun deleteSiteTheme(domain: String)

    // Interactive Start-Page Quick Dials
    @Query("SELECT * FROM quick_dials ORDER BY sortOrder ASC, id ASC")
    fun observeQuickDials(): Flow<List<QuickDialEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuickDial(dial: QuickDialEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuickDials(dials: List<QuickDialEntity>)

    @Query("DELETE FROM quick_dials WHERE id = :id")
    suspend fun deleteQuickDialById(id: Int)

    // Snapshot Queries for Cloud Sync
    @Query("SELECT * FROM workspaces ORDER BY sortOrder ASC")
    suspend fun getWorkspacesOnce(): List<WorkspaceEntity>

    @Query("SELECT * FROM browser_tabs WHERE isIncognito = 0 ORDER BY lastAccessedAt DESC")
    suspend fun getSyncableTabsOnce(): List<BrowserTabEntity>

    @Query("SELECT * FROM routing_rules ORDER BY priority ASC, id ASC")
    suspend fun getRoutingRulesOnce(): List<RoutingRuleEntity>

    @Query("SELECT * FROM clipboard_entries ORDER BY createdAt DESC LIMIT 20")
    suspend fun getClipboardOnce(): List<ClipboardEntryEntity>

    @Query("SELECT * FROM scratchpad_notes ORDER BY updatedAt DESC")
    suspend fun getScratchpadNotesOnce(): List<ScratchpadNoteEntity>

    @Query("SELECT * FROM bookmarks ORDER BY createdAt DESC")
    suspend fun getBookmarksOnce(): List<BookmarkEntity>

    @Query("SELECT * FROM site_themes ORDER BY updatedAt DESC")
    suspend fun getSiteThemesOnce(): List<SiteThemeEntity>

    @Query("SELECT * FROM quick_dials ORDER BY sortOrder ASC, id ASC")
    suspend fun getQuickDialsOnce(): List<QuickDialEntity>

    @Query("SELECT * FROM archived_pages ORDER BY archivedAt DESC")
    suspend fun getArchivedPagesOnce(): List<ArchivedPageEntity>

    @Query("SELECT * FROM vault_entries ORDER BY updatedAt DESC")
    suspend fun getVaultEntriesOnce(): List<VaultEntryEntity>
}

