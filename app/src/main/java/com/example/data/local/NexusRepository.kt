package com.example.data.local

import android.net.Uri
import com.example.browser.ContentSafetyFilter
import com.example.model.AccentPreset
import com.example.model.AppIconStyle
import com.example.model.BrowserEngineId
import com.example.model.DockMode
import com.example.model.DownloadFileType
import com.example.model.DownloadStatus
import com.example.model.GestureAction
import com.example.model.HomeWidgetType
import com.example.model.LayoutSettings
import com.example.model.QuickActionType
import com.example.model.SearchEngineProvider
import com.example.model.SiteFontOption
import com.example.model.SiteThemePreset
import com.example.model.TabSwitcherStyle
import com.example.model.ThemeMode
import com.example.model.ToolbarAlignment
import com.example.model.ToolbarButtonType
import com.example.model.UiDensity
import com.example.model.WeatherMood
import com.example.security.KeystoreCryptoManager
import kotlinx.coroutines.flow.Flow
import java.io.File

class NexusRepository(
    private val dao: NexusDao,
    private val prefsStore: LayoutPreferencesStore,
    private val cryptoManager: KeystoreCryptoManager
) {
    val workspaces: Flow<List<WorkspaceEntity>> = dao.observeWorkspaces()
    val allTabs: Flow<List<BrowserTabEntity>> = dao.observeAllTabs()
    val routingRules: Flow<List<RoutingRuleEntity>> = dao.observeRoutingRules()
    val clipboardEntries: Flow<List<ClipboardEntryEntity>> = dao.observeClipboardEntries()
    val scratchpadNotes: Flow<List<ScratchpadNoteEntity>> = dao.observeScratchpadNotes()
    val bookmarks: Flow<List<BookmarkEntity>> = dao.observeBookmarks()
    val history: Flow<List<HistoryEntryEntity>> = dao.observeHistory()
    val downloads: Flow<List<DownloadItemEntity>> = dao.observeDownloads()
    val vaultEntries: Flow<List<VaultEntryEntity>> = dao.observeVaultEntries()
    val archivedPages: Flow<List<ArchivedPageEntity>> = dao.observeArchivedPages()
    val siteThemes: Flow<List<SiteThemeEntity>> = dao.observeSiteThemes()
    val quickDials: Flow<List<QuickDialEntity>> = dao.observeQuickDials()
    val layoutSettings: Flow<LayoutSettings> = prefsStore.settingsFlow
    val offlineGameHighScore: Flow<Int> = prefsStore.offlineGameHighScoreFlow

    suspend fun ensureSeeded() {
        if (dao.workspaceCount() > 0) return

        val workspacesSeed = listOf(
            WorkspaceEntity(
                key = "deep_research",
                name = "Deep Research",
                subtitle = "Cross-engine synthesis & benchmarks",
                iconKey = "science",
                defaultBrowserId = BrowserEngineId.ARC.name,
                accentPresetKey = AccentPreset.INDIGO.name,
                sortOrder = 0
            ),
            WorkspaceEntity(
                key = "work",
                name = "Work",
                subtitle = "Enterprise SSO, M365 & Cloud Ops",
                iconKey = "work",
                defaultBrowserId = BrowserEngineId.EDGE.name,
                accentPresetKey = AccentPreset.CYAN.name,
                sortOrder = 1
            ),
            WorkspaceEntity(
                key = "dev_testing",
                name = "Dev & Testing",
                subtitle = "Multi-engine layout & WebKit QA",
                iconKey = "terminal",
                defaultBrowserId = BrowserEngineId.FIREFOX.name,
                accentPresetKey = AccentPreset.EMERALD.name,
                sortOrder = 2
            ),
            WorkspaceEntity(
                key = "personal",
                name = "Personal",
                subtitle = "Banking, private shopping & media",
                iconKey = "shield",
                defaultBrowserId = BrowserEngineId.BRAVE.name,
                accentPresetKey = AccentPreset.ROSE.name,
                sortOrder = 3
            )
        )
        dao.insertWorkspaces(workspacesSeed)

        val now = System.currentTimeMillis()
        val tabsSeed = listOf(
            BrowserTabEntity(
                workspaceKey = "deep_research",
                browserId = BrowserEngineId.CHROME.name,
                title = "Google Search — Web",
                url = "https://www.google.com",
                domain = "google.com",
                isActiveInEngine = true,
                ramCostMb = 420,
                trackersCount = 6,
                pageCategory = "Search Engine",
                summarySnippet = "Fast search engine session inside Blink Core runtime.",
                lastAccessedAt = now - 1000
            ),
            BrowserTabEntity(
                workspaceKey = "deep_research",
                browserId = BrowserEngineId.BRAVE.name,
                title = "DuckDuckGo — Hardened Privacy",
                url = "https://duckduckgo.com",
                domain = "duckduckgo.com",
                isActiveInEngine = true,
                ramCostMb = 215,
                trackersCount = 19,
                pageCategory = "Private Search",
                summarySnippet = "Hardened privacy container blocking third-party cookies and tracking beacons.",
                lastAccessedAt = now - 2000
            ),
            BrowserTabEntity(
                workspaceKey = "work",
                browserId = BrowserEngineId.EDGE.name,
                title = "Bing — Enterprise Workspace",
                url = "https://www.bing.com",
                domain = "bing.com",
                isActiveInEngine = true,
                ramCostMb = 380,
                trackersCount = 11,
                pageCategory = "Work Sandbox",
                summarySnippet = "Work Sandbox session ready for isolated SSO portals.",
                lastAccessedAt = now - 3000
            ),
            BrowserTabEntity(
                workspaceKey = "dev_testing",
                browserId = BrowserEngineId.FIREFOX.name,
                title = "MDN Web Docs — CSS Reference",
                url = "https://developer.mozilla.org/en-US/docs/Web/CSS",
                domain = "developer.mozilla.org",
                isActiveInEngine = true,
                ramCostMb = 265,
                trackersCount = 1,
                pageCategory = "Dev Docs",
                summarySnippet = "Gecko documentation session inside Developer Workspace.",
                lastAccessedAt = now - 4000
            ),
            BrowserTabEntity(
                workspaceKey = "dev_testing",
                browserId = BrowserEngineId.ARC.name,
                title = "W3C — Open Web Specifications",
                url = "https://www.w3.org/TR/",
                domain = "w3.org",
                isActiveInEngine = true,
                ramCostMb = 340,
                trackersCount = 0,
                pageCategory = "Web Standards",
                summarySnippet = "Spatial Studio profile dedicated to standards and architecture reviews.",
                lastAccessedAt = now - 5000
            ),
            BrowserTabEntity(
                workspaceKey = "dev_testing",
                browserId = BrowserEngineId.SAFARI.name,
                title = "WebKit Blog — Tracking Prevention",
                url = "https://webkit.org/blog/",
                domain = "webkit.org",
                isActiveInEngine = true,
                ramCostMb = 195,
                trackersCount = 0,
                pageCategory = "Engine Research",
                summarySnippet = "WebKit Relay profile with Intelligent Tracking Prevention.",
                lastAccessedAt = now - 6000
            )
        )
        dao.insertTabs(tabsSeed)

        dao.insertRoutingRules(
            listOf(
                RoutingRuleEntity(pattern = "*.microsoft.com", targetBrowserId = BrowserEngineId.EDGE.name, forcePrivateMode = false, isEnabled = true, priority = 1),
                RoutingRuleEntity(pattern = "*.azure.com", targetBrowserId = BrowserEngineId.EDGE.name, forcePrivateMode = false, isEnabled = true, priority = 2),
                RoutingRuleEntity(pattern = "*.bank.com", targetBrowserId = BrowserEngineId.BRAVE.name, forcePrivateMode = true, isEnabled = true, priority = 3),
                RoutingRuleEntity(pattern = "*.google.com", targetBrowserId = BrowserEngineId.CHROME.name, forcePrivateMode = false, isEnabled = true, priority = 4),
                RoutingRuleEntity(pattern = "*.github.com", targetBrowserId = BrowserEngineId.ARC.name, forcePrivateMode = false, isEnabled = true, priority = 5),
                RoutingRuleEntity(pattern = "*.mozilla.org", targetBrowserId = BrowserEngineId.FIREFOX.name, forcePrivateMode = false, isEnabled = true, priority = 6)
            )
        )

        dao.insertClipboardEntry(
            ClipboardEntryEntity(
                content = "https://developer.android.com/develop/ui/compose",
                sourceBrowserId = BrowserEngineId.CHROME.name,
                createdAt = now - 12000
            )
        )

        dao.insertScratchpadNotes(
            listOf(
                ScratchpadNoteEntity(
                    title = "Cross-Browser Research Notes",
                    markdownContent = "# Multi-Engine Session Notes\n- Keep corporate SSO isolated in Work Sandbox.\n- Use Hardened Shield for private searches and banking.",
                    updatedAt = now - 5000
                )
            )
        )

        dao.insertBookmarks(
            listOf(
                BookmarkEntity(
                    title = "Android Developers — Jetpack Compose Adaptive Guide",
                    url = "https://developer.android.com/develop/ui/compose/layouts/adaptive",
                    domain = "developer.android.com",
                    browserId = BrowserEngineId.CHROME.name,
                    folder = "Dev Docs",
                    createdAt = now - 10000
                ),
                BookmarkEntity(
                    title = "MDN Web Docs — CSS Grid & Subgrid",
                    url = "https://developer.mozilla.org/en-US/docs/Web/CSS/CSS_grid_layout/Subgrid",
                    domain = "developer.mozilla.org",
                    browserId = BrowserEngineId.FIREFOX.name,
                    folder = "Dev Docs",
                    createdAt = now - 40000
                )
            )
        )

        dao.insertHistoryEntries(
            listOf(
                HistoryEntryEntity(
                    title = "Google Search",
                    url = "https://www.google.com",
                    domain = "google.com",
                    browserId = BrowserEngineId.CHROME.name,
                    visitedAt = now - 60_000
                ),
                HistoryEntryEntity(
                    title = "MDN Web Docs",
                    url = "https://developer.mozilla.org/en-US/docs/Web/CSS",
                    domain = "developer.mozilla.org",
                    browserId = BrowserEngineId.FIREFOX.name,
                    visitedAt = now - 720_000
                )
            )
        )

        dao.insertDownloads(
            listOf(
                DownloadItemEntity(
                    fileName = "Prism_Security_Architecture.pdf",
                    sourceUrl = "https://developer.android.com/training/articles/keystore",
                    cleanUrl = "https://developer.android.com/training/articles/keystore",
                    fileType = DownloadFileType.PDF.name,
                    browserId = BrowserEngineId.CHROME.name,
                    totalKb = 4_820,
                    downloadedKb = 4_820,
                    speedKbps = 0,
                    status = DownloadStatus.COMPLETED.name,
                    trackersStripped = 2,
                    privacyVerified = true,
                    createdAt = now - 150_000
                )
            )
        )

        val (encGithub, ivGithub) = cryptoManager.encryptSecret("prism_dev_token_9821")
        val (encGoogle, ivGoogle) = cryptoManager.encryptSecret("prism_workspace_key_4410")
        dao.insertVaultEntries(
            listOf(
                VaultEntryEntity(
                    siteDomain = "git.example.org",
                    username = "prism-builder@dev",
                    passkeyEnabled = true,
                    passwordHint = "Hardware Passkey • WebAuthn FIDO2",
                    encryptedSecret = encGithub,
                    ivBase64 = ivGithub,
                    updatedAt = now - 50_000
                ),
                VaultEntryEntity(
                    siteDomain = "auth.example.org",
                    username = "workspace-member@example.org",
                    passkeyEnabled = true,
                    passwordHint = "Keystore AES-GCM Protected",
                    encryptedSecret = encGoogle,
                    ivBase64 = ivGoogle,
                    updatedAt = now - 120_000
                )
            )
        )

        dao.insertQuickDials(
            listOf(
                QuickDialEntity(title = "Wikipedia", url = "https://en.wikipedia.org", accentHex = 0xFF38BDF8, sortOrder = 0),
                QuickDialEntity(title = "W3C Specs", url = "https://www.w3.org/TR/", accentHex = 0xFFA78BFA, sortOrder = 1),
                QuickDialEntity(title = "MDN Docs", url = "https://developer.mozilla.org", accentHex = 0xFF34D399, sortOrder = 2),
                QuickDialEntity(title = "NASA Media", url = "https://images.nasa.gov", accentHex = 0xFFF43F5E, sortOrder = 3),
                QuickDialEntity(title = "Hacker News", url = "https://news.ycombinator.com", accentHex = 0xFFF59E0B, sortOrder = 4),
                QuickDialEntity(title = "DuckDuckGo", url = "https://duckduckgo.com", accentHex = 0xFFFB7185, sortOrder = 5)
            )
        )
    }

    suspend fun openOrFocusTab(
        workspaceKey: String,
        browserId: BrowserEngineId,
        url: String,
        title: String,
        pageCategory: String = "Live Session",
        summarySnippet: String = "Active routed session inside ${browserId.displayName}.",
        recordHistory: Boolean = true,
        isIncognito: Boolean = false
    ) {
        val normalizedUrl = normalizeUrl(url)
        val domain = extractDomain(normalizedUrl)
        val now = System.currentTimeMillis()
        dao.clearActiveTabForBrowser(browserId.name)
        dao.insertTab(
            BrowserTabEntity(
                workspaceKey = workspaceKey,
                browserId = browserId.name,
                title = title.ifBlank { domain },
                url = normalizedUrl,
                domain = domain,
                isActiveInEngine = true,
                ramCostMb = when (browserId) {
                    BrowserEngineId.CHROME -> 360
                    BrowserEngineId.ARC -> 325
                    BrowserEngineId.EDGE -> 305
                    BrowserEngineId.FIREFOX -> 255
                    BrowserEngineId.BRAVE -> 195
                    BrowserEngineId.SAFARI -> 185
                },
                trackersCount = if (browserId == BrowserEngineId.BRAVE) 0 else (2..14).random(),
                pageCategory = if (isIncognito) "Incognito Tab" else pageCategory,
                summarySnippet = summarySnippet,
                isIncognito = isIncognito,
                lastAccessedAt = now
            )
        )
        if (recordHistory && !isIncognito) {
            dao.insertHistoryEntry(
                HistoryEntryEntity(
                    title = title.ifBlank { domain },
                    url = normalizedUrl,
                    domain = domain,
                    browserId = browserId.name,
                    visitedAt = now
                )
            )
        }
    }

    suspend fun focusExistingTab(tab: BrowserTabEntity) {
        dao.clearActiveTabForBrowser(tab.browserId)
        dao.activateTab(tab.id, System.currentTimeMillis())
    }

    suspend fun deleteTab(tabId: Int) = dao.deleteTabById(tabId)

    suspend fun addRoutingRule(pattern: String, targetBrowser: BrowserEngineId, forcePrivate: Boolean) {
        val cleaned = pattern.trim().lowercase()
        if (cleaned.isBlank()) return
        dao.insertRoutingRule(
            RoutingRuleEntity(
                pattern = cleaned,
                targetBrowserId = targetBrowser.name,
                forcePrivateMode = forcePrivate,
                isEnabled = true,
                priority = 0
            )
        )
    }

    suspend fun toggleRoutingRule(rule: RoutingRuleEntity) {
        dao.updateRoutingRule(rule.copy(isEnabled = !rule.isEnabled))
    }

    suspend fun deleteRoutingRule(ruleId: Int) = dao.deleteRoutingRuleById(ruleId)

    suspend fun addClipboardItem(content: String, sourceBrowserId: BrowserEngineId) {
        val trimmed = content.trim()
        if (trimmed.isBlank()) return
        dao.insertClipboardEntry(
            ClipboardEntryEntity(
                content = trimmed,
                sourceBrowserId = sourceBrowserId.name,
                createdAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun deleteClipboardItem(id: Int) = dao.deleteClipboardById(id)

    suspend fun saveScratchpadNote(note: ScratchpadNoteEntity?, title: String, markdownContent: String) {
        val now = System.currentTimeMillis()
        if (note == null) {
            dao.insertScratchpadNote(
                ScratchpadNoteEntity(
                    title = title.ifBlank { "Untitled Note" },
                    markdownContent = markdownContent,
                    updatedAt = now
                )
            )
        } else {
            dao.updateScratchpadNote(
                note.copy(
                    title = title.ifBlank { "Untitled Note" },
                    markdownContent = markdownContent,
                    updatedAt = now
                )
            )
        }
    }

    suspend fun deleteScratchpadNote(id: Int) = dao.deleteScratchpadById(id)

    suspend fun addBookmark(title: String, url: String, browserId: BrowserEngineId, folder: String = "Reading List") {
        val norm = normalizeUrl(url)
        dao.insertBookmark(
            BookmarkEntity(
                title = title.ifBlank { extractDomain(norm) },
                url = norm,
                domain = extractDomain(norm),
                browserId = browserId.name,
                folder = folder,
                createdAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun deleteBookmark(id: Int) = dao.deleteBookmarkById(id)

    suspend fun clearHistory() = dao.clearHistory()

    suspend fun enqueueDownload(
        fileName: String,
        sourceUrl: String,
        fileType: DownloadFileType,
        browserId: BrowserEngineId,
        totalKb: Int,
        stripTrackers: Boolean
    ): Long {
        val (cleanUrl, stripped) = if (stripTrackers) {
            sanitizeTrackingParams(sourceUrl)
        } else {
            normalizeUrl(sourceUrl) to 0
        }
        return dao.insertDownload(
            DownloadItemEntity(
                fileName = fileName,
                sourceUrl = sourceUrl,
                cleanUrl = cleanUrl,
                fileType = fileType.name,
                browserId = browserId.name,
                totalKb = totalKb,
                downloadedKb = (totalKb * 0.08f).toInt().coerceAtLeast(120),
                speedKbps = (2_400..6_800).random(),
                status = DownloadStatus.DOWNLOADING.name,
                trackersStripped = stripped,
                privacyVerified = stripTrackers || browserId == BrowserEngineId.BRAVE,
                createdAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun getActiveDownloads(): List<DownloadItemEntity> = dao.getActiveDownloads()

    suspend fun updateDownload(item: DownloadItemEntity) = dao.updateDownload(item)

    suspend fun deleteDownload(id: Int) = dao.deleteDownloadById(id)

    // Keystore AES-GCM Encrypted Vault
    suspend fun addVaultEntry(
        siteDomain: String,
        username: String,
        rawSecret: String,
        passkeyEnabled: Boolean,
        passwordHint: String
    ) {
        val domain = extractDomain(normalizeUrl(siteDomain)).ifBlank { siteDomain.trim() }
        if (domain.isBlank() || username.isBlank()) return
        val (cipherB64, ivB64) = cryptoManager.encryptSecret(rawSecret)
        dao.insertVaultEntry(
            VaultEntryEntity(
                siteDomain = domain,
                username = username.trim(),
                passkeyEnabled = passkeyEnabled,
                passwordHint = passwordHint.trim().ifBlank { if (passkeyEnabled) "FIDO2 Passkey" else "AES-GCM Encrypted" },
                encryptedSecret = cipherB64,
                ivBase64 = ivB64,
                updatedAt = System.currentTimeMillis()
            )
        )
    }

    fun decryptVaultSecret(entry: VaultEntryEntity): String {
        return cryptoManager.decryptSecret(entry.encryptedSecret, entry.ivBase64)
            ?: entry.passwordHint
    }

    suspend fun deleteVaultEntry(id: Int) = dao.deleteVaultEntryById(id)

    suspend fun deleteAllIncognitoTabs(): Int = dao.deleteAllIncognitoTabs()

    suspend fun addArchivedPage(title: String, url: String, archivePath: String, fileSizeBytes: Long) {
        val domain = extractDomain(url)
        dao.insertArchivedPage(
            ArchivedPageEntity(
                title = title.ifBlank { domain },
                url = url,
                domain = domain,
                archivePath = archivePath,
                fileSizeBytes = fileSizeBytes,
                archivedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun deleteArchivedPage(item: ArchivedPageEntity) {
        runCatching { File(item.archivePath).delete() }
        dao.deleteArchivedPageById(item.id)
    }

    suspend fun upsertSiteTheme(
        domain: String,
        preset: SiteThemePreset,
        customBgHex: String,
        customTextHex: String,
        customAccentHex: String,
        fontOption: SiteFontOption,
        customCss: String,
        enabled: Boolean = true
    ) {
        val cleanDomain = domain.trim().lowercase().removePrefix("www.")
        if (cleanDomain.isBlank()) return
        dao.upsertSiteTheme(
            SiteThemeEntity(
                domain = cleanDomain,
                presetKey = preset.name,
                customBgHex = customBgHex.trim().ifBlank { preset.bgHex.ifBlank { "#0B1528" } },
                customTextHex = customTextHex.trim().ifBlank { preset.textHex.ifBlank { "#E2ECFF" } },
                customAccentHex = customAccentHex.trim().ifBlank { preset.accentHex.ifBlank { "#60A5FA" } },
                fontOptionKey = fontOption.name,
                customCss = customCss,
                enabled = enabled,
                updatedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun deleteSiteTheme(domain: String) = dao.deleteSiteTheme(domain)

    suspend fun addQuickDial(title: String, url: String, accentHex: Long = 0xFF6366F1) {
        val norm = normalizeUrl(url)
        val cleanTitle = title.trim().ifBlank { extractDomain(norm) }
        dao.insertQuickDial(
            QuickDialEntity(
                title = cleanTitle,
                url = norm,
                accentHex = accentHex,
                sortOrder = 99
            )
        )
    }

    suspend fun deleteQuickDial(id: Int) = dao.deleteQuickDialById(id)

    suspend fun setThemeMode(mode: ThemeMode) = prefsStore.setThemeMode(mode)
    suspend fun setDockMode(mode: DockMode) = prefsStore.setDockMode(mode)
    suspend fun setAccentPreset(preset: AccentPreset) = prefsStore.setAccentPreset(preset)
    suspend fun setGlassIntensity(intensity: Float) = prefsStore.setGlassIntensity(intensity)
    suspend fun setDensity(density: UiDensity) = prefsStore.setDensity(density)
    suspend fun setSearchEngine(provider: SearchEngineProvider) = prefsStore.setSearchEngine(provider)
    suspend fun setReaderZoomPercent(percent: Int) = prefsStore.setReaderZoomPercent(percent)
    suspend fun setStrictSafetyMode(enabled: Boolean) = prefsStore.setStrictSafetyMode(enabled)
    suspend fun setBottomAddressBarEnabled(enabled: Boolean) = prefsStore.setBottomAddressBarEnabled(enabled)
    suspend fun setQuickActionType(type: QuickActionType) = prefsStore.setQuickActionType(type)
    suspend fun setToolbarButtons(buttons: List<ToolbarButtonType>) = prefsStore.setToolbarButtons(buttons)
    suspend fun setToolbarAlignment(alignment: ToolbarAlignment) = prefsStore.setToolbarAlignment(alignment)
    suspend fun setDataSaverEnabled(enabled: Boolean) = prefsStore.setDataSaverEnabled(enabled)
    suspend fun setTrueOledDarkMode(enabled: Boolean) = prefsStore.setTrueOledDarkMode(enabled)
    suspend fun setBackgroundAudioEnabled(enabled: Boolean) = prefsStore.setBackgroundAudioEnabled(enabled)
    suspend fun setAutoDestructIncognitoEnabled(enabled: Boolean) = prefsStore.setAutoDestructIncognitoEnabled(enabled)
    suspend fun setWebsiteAdaptiveTintEnabled(enabled: Boolean) = prefsStore.setWebsiteAdaptiveTintEnabled(enabled)
    suspend fun setTimeWeatherReactiveHomeEnabled(enabled: Boolean) = prefsStore.setTimeWeatherReactiveHomeEnabled(enabled)
    suspend fun setWeatherMoodOverride(mood: WeatherMood) = prefsStore.setWeatherMoodOverride(mood)
    suspend fun setTabSwitcherStyle(style: TabSwitcherStyle) = prefsStore.setTabSwitcherStyle(style)
    suspend fun setEdgeSwipeLeftAction(action: GestureAction) = prefsStore.setEdgeSwipeLeftAction(action)
    suspend fun setEdgeSwipeRightAction(action: GestureAction) = prefsStore.setEdgeSwipeRightAction(action)
    suspend fun setToolbarDoubleTapAction(action: GestureAction) = prefsStore.setToolbarDoubleTapAction(action)
    suspend fun setToolbarLongPressAction(action: GestureAction) = prefsStore.setToolbarLongPressAction(action)
    suspend fun setHomeWidgetOrder(order: List<HomeWidgetType>) = prefsStore.setHomeWidgetOrder(order)
    suspend fun setEnabledHomeWidgets(enabled: Set<HomeWidgetType>) = prefsStore.setEnabledHomeWidgets(enabled)
    suspend fun setAppIconStyle(style: AppIconStyle) = prefsStore.setAppIconStyle(style)
    suspend fun setWallpaperMode(mode: com.example.model.WallpaperMode) = prefsStore.setWallpaperMode(mode)
    suspend fun setCustomWallpaperPath(path: String) = prefsStore.setCustomWallpaperPath(path)
    suspend fun setSlideshowAlbumPaths(paths: List<String>) = prefsStore.setSlideshowAlbumPaths(paths)
    suspend fun setSlideshowIncludeBuiltIn(enabled: Boolean) = prefsStore.setSlideshowIncludeBuiltIn(enabled)
    suspend fun setSlideshowIncludeAlbum(enabled: Boolean) = prefsStore.setSlideshowIncludeAlbum(enabled)
    suspend fun setSlideshowIntervalMinutes(minutes: Int) = prefsStore.setSlideshowIntervalMinutes(minutes)
    suspend fun setWallpaperDimAlpha(alpha: Float) = prefsStore.setWallpaperDimAlpha(alpha)
    suspend fun setBlurWallpaperOnNewsMedia(enabled: Boolean) = prefsStore.setBlurWallpaperOnNewsMedia(enabled)
    suspend fun applyImportedThemeSettings(imported: LayoutSettings) = prefsStore.applyImportedThemeSettings(imported)
    suspend fun updateOfflineGameHighScore(score: Int) = prefsStore.updateOfflineGameHighScore(score)

    data class LocalSyncSnapshot(
        val workspaces: List<WorkspaceEntity>,
        val tabs: List<BrowserTabEntity>,
        val routingRules: List<RoutingRuleEntity>,
        val bookmarks: List<BookmarkEntity>,
        val notes: List<ScratchpadNoteEntity>,
        val clipboard: List<ClipboardEntryEntity>,
        val siteThemes: List<SiteThemeEntity>,
        val quickDials: List<QuickDialEntity>,
        val vaultEntries: List<VaultEntryEntity>
    )

    suspend fun captureLocalSyncSnapshot(): LocalSyncSnapshot {
        return LocalSyncSnapshot(
            workspaces = dao.getWorkspacesOnce(),
            tabs = dao.getSyncableTabsOnce(),
            routingRules = dao.getRoutingRulesOnce(),
            bookmarks = dao.getBookmarksOnce(),
            notes = dao.getScratchpadNotesOnce(),
            clipboard = dao.getClipboardOnce(),
            siteThemes = dao.getSiteThemesOnce(),
            quickDials = dao.getQuickDialsOnce(),
            vaultEntries = dao.getVaultEntriesOnce()
        )
    }

    suspend fun getArchivedPagesOnce(): List<ArchivedPageEntity> = dao.getArchivedPagesOnce()

    suspend fun mergeCloudRestore(
        workspaces: List<WorkspaceEntity>,
        tabs: List<BrowserTabEntity>,
        routingRules: List<RoutingRuleEntity>,
        bookmarks: List<BookmarkEntity>,
        notes: List<ScratchpadNoteEntity>,
        clipboard: List<ClipboardEntryEntity>,
        siteThemes: List<SiteThemeEntity>,
        quickDials: List<QuickDialEntity>
    ): Int {
        var mergedCount = 0

        val existingWsKeys = dao.getWorkspacesOnce().map { it.key }.toSet()
        val newWorkspaces = workspaces.filter { it.key.isNotBlank() && it.key !in existingWsKeys }
        if (newWorkspaces.isNotEmpty()) {
            dao.insertWorkspaces(newWorkspaces)
            mergedCount += newWorkspaces.size
        }

        val existingTabKeys = dao.getSyncableTabsOnce().map { "${it.browserId}|${it.url}" }.toSet()
        val newTabs = tabs.filter { !it.isIncognito && "${it.browserId}|${it.url}" !in existingTabKeys }
        if (newTabs.isNotEmpty()) {
            dao.insertTabs(newTabs)
            mergedCount += newTabs.size
        }

        val existingRulePatterns = dao.getRoutingRulesOnce().map { it.pattern.lowercase() }.toSet()
        val newRules = routingRules.filter { it.pattern.lowercase() !in existingRulePatterns }
        if (newRules.isNotEmpty()) {
            dao.insertRoutingRules(newRules)
            mergedCount += newRules.size
        }

        val existingBookmarkUrls = dao.getBookmarksOnce().map { it.url }.toSet()
        val newBookmarks = bookmarks.filter { it.url !in existingBookmarkUrls }
        if (newBookmarks.isNotEmpty()) {
            dao.insertBookmarks(newBookmarks)
            mergedCount += newBookmarks.size
        }

        val existingNotesByTitle = dao.getScratchpadNotesOnce().associateBy { it.title.lowercase() }
        notes.forEach { remote ->
            val local = existingNotesByTitle[remote.title.lowercase()]
            if (local == null) {
                dao.insertScratchpadNote(remote)
                mergedCount++
            } else if (remote.updatedAt > local.updatedAt && remote.markdownContent != local.markdownContent) {
                dao.updateScratchpadNote(local.copy(markdownContent = remote.markdownContent, updatedAt = remote.updatedAt))
                mergedCount++
            }
        }

        val existingClips = dao.getClipboardOnce().map { it.content }.toSet()
        clipboard.filter { it.content !in existingClips }.forEach { clip ->
            dao.insertClipboardEntry(clip)
            mergedCount++
        }

        siteThemes.forEach { theme ->
            dao.upsertSiteTheme(theme)
            mergedCount++
        }

        val existingDialUrls = dao.getQuickDialsOnce().map { it.url }.toSet()
        val newDials = quickDials.filter { it.url !in existingDialUrls }
        if (newDials.isNotEmpty()) {
            dao.insertQuickDials(newDials)
            mergedCount += newDials.size
        }

        return mergedCount
    }

    fun matchRoutingRule(urlOrHost: String, rules: List<RoutingRuleEntity>): RoutingRuleEntity? {
        val host = extractDomain(normalizeUrl(urlOrHost)).lowercase()
        if (host.isBlank()) return null
        return rules
            .filter { it.isEnabled }
            .firstOrNull { rule ->
                val p = rule.pattern.lowercase().trim()
                when {
                    p.startsWith("*.") -> {
                        val suffix = p.removePrefix("*.")
                        host == suffix || host.endsWith(".$suffix")
                    }
                    p.contains("*") -> {
                        val regex = Regex("^" + Regex.escape(p).replace("\\*", ".*") + "$")
                        regex.matches(host)
                    }
                    else -> host.contains(p)
                }
            }
    }

    fun sanitizeTrackingParams(rawUrl: String): Pair<String, Int> {
        val normalized = normalizeUrl(rawUrl)
        return try {
            val uri = Uri.parse(normalized)
            val trackingKeys = setOf(
                "utm_source", "utm_medium", "utm_campaign", "utm_term", "utm_content",
                "fbclid", "gclid", "mc_cid", "mc_eid", "igshid", "ref_src"
            )
            val queryNames = uri.queryParameterNames
            if (queryNames.isEmpty()) {
                normalized to 0
            } else {
                var strippedCount = 0
                val builder = uri.buildUpon().clearQuery()
                for (name in queryNames) {
                    if (name.lowercase() in trackingKeys || name.lowercase().startsWith("utm_")) {
                        strippedCount++
                    } else {
                        uri.getQueryParameters(name).forEach { value ->
                            builder.appendQueryParameter(name, value)
                        }
                    }
                }
                builder.build().toString() to strippedCount
            }
        } catch (_: Exception) {
            normalized to 0
        }
    }

    fun normalizeUrl(
        raw: String,
        searchEngine: SearchEngineProvider = SearchEngineProvider.GOOGLE,
        strictSafetyMode: Boolean = true
    ): String {
        val trimmed = raw.trim()
        if (trimmed.isBlank()) return searchEngine.homeUrl
        val candidate = if (trimmed.startsWith("http://") || trimmed.startsWith("https://")) {
            trimmed
        } else if (trimmed.contains(".") && !trimmed.contains(" ") && !trimmed.startsWith(".")) {
            "https://$trimmed"
        } else {
            searchEngine.buildSearchUrl(trimmed, strictSafeSearch = strictSafetyMode)
        }
        return ContentSafetyFilter.enforceSafeSearchOnUrl(candidate, searchEngine, strictSafetyMode)
    }

    fun extractDomain(url: String): String {
        return try {
            Uri.parse(url).host?.removePrefix("www.") ?: url
        } catch (_: Exception) {
            url
        }
    }
}
