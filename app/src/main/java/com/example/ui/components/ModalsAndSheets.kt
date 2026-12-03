package com.example.ui.components

import android.app.role.RoleManager
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items as gridItems
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.local.ArchivedPageEntity
import com.example.data.local.BookmarkEntity
import com.example.data.local.BrowserTabEntity
import com.example.data.local.ClipboardEntryEntity
import com.example.data.local.DownloadItemEntity
import com.example.data.local.HistoryEntryEntity
import com.example.data.local.RoutingRuleEntity
import com.example.data.local.ScratchpadNoteEntity
import com.example.data.local.SiteThemeEntity
import com.example.data.local.VaultEntryEntity
import com.example.model.AccentPreset
import com.example.model.ActiveHomepageWallpaper
import com.example.model.ActiveModalSheet
import com.example.model.AiUiState
import com.example.model.AppIconStyle
import com.example.model.BrowserEngineId
import com.example.model.BrowserEngineState
import com.example.model.CloudStoredFileItem
import com.example.model.CloudSyncState
import com.example.model.DockMode
import com.example.model.DownloadFileType
import com.example.model.EngineStatus
import com.example.model.ExtensionEffectType
import com.example.model.ForgeCategory
import com.example.model.ForgeExtension
import com.example.model.GestureAction
import com.example.model.HomeWidgetType
import com.example.model.InstalledExtensionState
import com.example.model.LayoutSettings
import com.example.model.PowerExtrasTab
import com.example.model.QuickActionType
import com.example.model.SearchEngineProvider
import com.example.model.SiteFontOption
import com.example.model.SiteThemePreset
import com.example.model.TabSwitcherStyle
import com.example.model.ThemeMode
import com.example.model.ToolbarAlignment
import com.example.model.ToolbarButtonType
import com.example.model.UiDensity
import com.example.model.UserSessionInfo
import com.example.model.WallpaperMode
import com.example.model.WeatherMood
import com.example.ui.theme.StatusCyan
import com.example.ui.theme.StatusEmerald

@Composable
fun NexusModalHost(
    activeSheet: ActiveModalSheet,
    userSession: UserSessionInfo,
    isAuthenticating: Boolean,
    authError: String?,
    tabs: List<BrowserTabEntity>,
    engines: List<BrowserEngineState>,
    routingRules: List<RoutingRuleEntity>,
    clipboardEntries: List<ClipboardEntryEntity>,
    scratchpadNotes: List<ScratchpadNoteEntity>,
    bookmarks: List<BookmarkEntity>,
    historyEntries: List<HistoryEntryEntity>,
    downloads: List<DownloadItemEntity>,
    vaultEntries: List<VaultEntryEntity>,
    archivedPages: List<ArchivedPageEntity> = emptyList(),
    siteThemes: List<SiteThemeEntity> = emptyList(),
    exportedThemeCode: String = "",
    isVaultUnlocked: Boolean,
    hasVaultPin: Boolean,
    isDeviceLockSecure: Boolean,
    forgePublicExtensions: List<ForgeExtension>,
    forgeMySubmissions: List<ForgeExtension>,
    installedExtensions: List<InstalledExtensionState>,
    forgeSubmitState: AiUiState<ForgeExtension>,
    autoStripDownloadTrackers: Boolean,
    defaultDownloadBrowser: BrowserEngineId,
    powerExtrasTab: PowerExtrasTab,
    layoutSettings: LayoutSettings,
    activeHomepageWallpaper: ActiveHomepageWallpaper = ActiveHomepageWallpaper.ReactiveMood,
    cloudSyncState: CloudSyncState = CloudSyncState(),
    cloudFiles: List<CloudStoredFileItem> = emptyList(),
    activeUrl: String,
    onDismiss: () -> Unit,
    onFocusTab: (BrowserTabEntity) -> Unit,
    onCloseTab: (BrowserTabEntity) -> Unit,
    onHibernateInactive: () -> Unit,
    onAddRoutingRule: (String, BrowserEngineId, Boolean) -> Unit,
    onToggleRoutingRule: (RoutingRuleEntity) -> Unit,
    onDeleteRoutingRule: (Int) -> Unit,
    onTestRouteUrl: (String) -> Unit,
    onSelectPowerTab: (PowerExtrasTab) -> Unit,
    onAddClipboardEntry: (String) -> Unit,
    onDeleteClipboardEntry: (Int) -> Unit,
    onSaveScratchpadNote: (ScratchpadNoteEntity?, String, String) -> Unit,
    onDeleteScratchpadNote: (Int) -> Unit,
    onOpenVaultSheet: () -> Unit,
    onCreateVaultDeviceUnlockIntent: () -> Intent?,
    onVaultDeviceAuthSuccess: () -> Unit,
    onSetupVaultPin: (String) -> Boolean,
    onUnlockVaultWithPin: (String) -> Boolean,
    onLockVault: () -> Unit,
    onDecryptVaultSecret: (VaultEntryEntity) -> String,
    onAddVaultEntry: (String, String, String, Boolean, String) -> Unit,
    onRequestVaultAutofill: (VaultEntryEntity) -> Unit,
    onDeleteVaultEntry: (Int) -> Unit,
    onInstallOrToggleForgeExtension: (ForgeExtension, Boolean) -> Unit,
    onToggleInstalledForgeExtension: (InstalledExtensionState, Boolean) -> Unit,
    onUninstallForgeExtension: (String) -> Unit,
    onSubmitForgeExtension: (
        name: String,
        summary: String,
        category: ForgeCategory,
        version: String,
        compatibleBrowsers: List<BrowserEngineId>,
        scriptBody: String,
        effectType: ExtensionEffectType
    ) -> Unit,
    onFinalizeForgeExtension: (ForgeExtension) -> Unit,
    onOpenAccountSheet: () -> Unit,
    onConnectGoogle: () -> Unit,
    onConnectApple: () -> Unit,
    onSwitchToGuest: () -> Unit,
    onSignOut: () -> Unit,
    onSetThemeMode: (ThemeMode) -> Unit,
    onSetDockMode: (DockMode) -> Unit,
    onSetAccentPreset: (AccentPreset) -> Unit,
    onSetGlassIntensity: (Float) -> Unit,
    onSetDensity: (UiDensity) -> Unit,
    onSetSearchEngine: (SearchEngineProvider) -> Unit,
    onAdjustReaderZoom: (Int) -> Unit,
    onSetStrictSafetyMode: (Boolean) -> Unit,
    onSetBottomAddressBar: (Boolean) -> Unit = {},
    onSetQuickAction: (QuickActionType) -> Unit = {},
    onMoveToolbarButton: (Int, Int) -> Unit = { _, _ -> },
    onToggleToolbarButton: (ToolbarButtonType) -> Unit = {},
    onSetToolbarAlignment: (ToolbarAlignment) -> Unit = {},
    onSetTabSwitcherStyle: (TabSwitcherStyle) -> Unit = {},
    onSetDataSaver: (Boolean) -> Unit = {},
    onSetTrueOledDark: (Boolean) -> Unit = {},
    onSetBackgroundAudio: (Boolean) -> Unit = {},
    onSetAutoDestructIncognito: (Boolean) -> Unit = {},
    onSetWebsiteAdaptiveTint: (Boolean) -> Unit = {},
    onSetTimeWeatherHome: (Boolean) -> Unit = {},
    onSetWeatherMood: (WeatherMood) -> Unit = {},
    onSetWallpaperMode: (WallpaperMode) -> Unit = {},
    onImportCustomWallpaper: (Uri) -> Unit = {},
    onClearCustomWallpaper: () -> Unit = {},
    onAddSlideshowAlbumPhotos: (List<Uri>) -> Unit = {},
    onRemoveSlideshowAlbumPhoto: (String) -> Unit = {},
    onSetSlideshowIncludeBuiltIn: (Boolean) -> Unit = {},
    onSetSlideshowIncludeAlbum: (Boolean) -> Unit = {},
    onSetSlideshowIntervalMinutes: (Int) -> Unit = {},
    onSetWallpaperDimAlpha: (Float) -> Unit = {},
    onSetBlurWallpaperOnNewsMedia: (Boolean) -> Unit = {},
    onShuffleNextWallpaper: () -> Unit = {},
    onSetEdgeLeftGesture: (GestureAction) -> Unit = {},
    onSetEdgeRightGesture: (GestureAction) -> Unit = {},
    onSetDoubleTapGesture: (GestureAction) -> Unit = {},
    onSetLongPressGesture: (GestureAction) -> Unit = {},
    onMoveHomeWidget: (Int, Int) -> Unit = { _, _ -> },
    onToggleHomeWidget: (HomeWidgetType) -> Unit = {},
    onUpsertSiteTheme: (String, SiteThemePreset, String, String, String, SiteFontOption, String) -> Unit = { _, _, _, _, _, _, _ -> },
    onDeleteSiteTheme: (String) -> Unit = {},
    onApplyAppIcon: (AppIconStyle) -> Unit = {},
    onImportThemeCode: (String) -> Boolean = { false },
    onSyncAllToCloud: () -> Unit = {},
    onRestoreFromCloud: () -> Unit = {},
    onBackupWallpaperToCloud: () -> Unit = {},
    onBackupThemeAndArchivesToCloud: () -> Unit = {},
    onRestoreCloudFile: (CloudStoredFileItem) -> Unit = {},
    onDeleteCloudFile: (String) -> Unit = {},
    onArchiveCurrentPage: () -> Unit = {},
    onOpenArchivedPage: (ArchivedPageEntity) -> Unit = {},
    onDeleteArchivedPage: (ArchivedPageEntity) -> Unit = {},
    onScannedQrUrl: (String) -> Unit = {},
    onBookmarkCurrentPage: () -> Unit,
    onOpenBookmark: (BookmarkEntity) -> Unit,
    onDeleteBookmark: (Int) -> Unit,
    onOpenHistoryEntry: (HistoryEntryEntity) -> Unit,
    onClearHistory: () -> Unit,
    onToggleAutoStripDownloadTrackers: (Boolean) -> Unit,
    onSelectDefaultDownloadBrowser: (BrowserEngineId) -> Unit,
    onStartTestDownload: (String, String, DownloadFileType) -> Unit,
    onTogglePauseDownload: (DownloadItemEntity) -> Unit,
    onCancelDownload: (DownloadItemEntity) -> Unit,
    onRetryDownload: (DownloadItemEntity) -> Unit,
    onRouteDownloadWithBrowser: (DownloadItemEntity, BrowserEngineId) -> Unit,
    onDeleteDownload: (Int) -> Unit
) {
    if (activeSheet == ActiveModalSheet.NONE) return

    var dialogVisible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { dialogVisible = true }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 24.dp),
            contentAlignment = Alignment.Center
        ) {
            AnimatedVisibility(
                visible = dialogVisible,
                enter = fadeIn(tween(220)) + scaleIn(
                    initialScale = 0.95f,
                    animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy)
                ),
                exit = fadeOut(tween(150))
            ) {
            Surface(
                modifier = Modifier
                    .widthIn(max = 680.dp)
                    .fillMaxWidth()
                    .heightIn(max = 640.dp),
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                tonalElevation = 12.dp
            ) {
                AnimatedContent(
                    targetState = activeSheet,
                    transitionSpec = {
                        fadeIn(tween(220)) togetherWith fadeOut(tween(160))
                    },
                    label = "modalSheetCrossfade"
                ) { targetSheet ->
                when (targetSheet) {
                    ActiveModalSheet.TAB_MATRIX -> TabMatrixContent(
                        tabs = tabs,
                        engines = engines,
                        tabSwitcherStyle = layoutSettings.tabSwitcherStyle,
                        onSelectTabSwitcherStyle = onSetTabSwitcherStyle,
                        onDismiss = onDismiss,
                        onFocusTab = onFocusTab,
                        onCloseTab = onCloseTab,
                        onHibernateInactive = onHibernateInactive
                    )
                    ActiveModalSheet.ROUTING_RULES -> RoutingRulesContent(
                        rules = routingRules,
                        onDismiss = onDismiss,
                        onAddRule = onAddRoutingRule,
                        onToggleRule = onToggleRoutingRule,
                        onDeleteRule = onDeleteRoutingRule,
                        onTestRoute = {
                            onDismiss()
                            onTestRouteUrl(it)
                        }
                    )
                    ActiveModalSheet.POWER_EXTRAS -> PowerExtrasContent(
                        selectedTab = powerExtrasTab,
                        clipboardEntries = clipboardEntries,
                        scratchpadNotes = scratchpadNotes,
                        vaultCount = vaultEntries.size,
                        activeUrl = activeUrl,
                        onSelectTab = onSelectPowerTab,
                        onDismiss = onDismiss,
                        onAddClipboard = onAddClipboardEntry,
                        onDeleteClipboard = onDeleteClipboardEntry,
                        onSaveNote = onSaveScratchpadNote,
                        onDeleteNote = onDeleteScratchpadNote,
                        onOpenVault = onOpenVaultSheet
                    )
                    ActiveModalSheet.LAYOUT_STUDIO -> LayoutStudioContent(
                        settings = layoutSettings,
                        userSession = userSession,
                        activeHomepageWallpaper = activeHomepageWallpaper,
                        cloudSyncState = cloudSyncState,
                        cloudFiles = cloudFiles,
                        activeDomain = runCatching { Uri.parse(activeUrl).host?.removePrefix("www.") }.getOrNull().orEmpty(),
                        siteThemes = siteThemes,
                        exportedThemeCode = exportedThemeCode,
                        onDismiss = onDismiss,
                        onSetThemeMode = onSetThemeMode,
                        onSetDockMode = onSetDockMode,
                        onSetAccentPreset = onSetAccentPreset,
                        onSetGlassIntensity = onSetGlassIntensity,
                        onSetDensity = onSetDensity,
                        onSetSearchEngine = onSetSearchEngine,
                        onAdjustReaderZoom = onAdjustReaderZoom,
                        onSetStrictSafetyMode = onSetStrictSafetyMode,
                        onSetBottomAddressBar = onSetBottomAddressBar,
                        onSetQuickAction = onSetQuickAction,
                        onMoveToolbarButton = onMoveToolbarButton,
                        onToggleToolbarButton = onToggleToolbarButton,
                        onSetToolbarAlignment = onSetToolbarAlignment,
                        onSetTabSwitcherStyle = onSetTabSwitcherStyle,
                        onSetDataSaver = onSetDataSaver,
                        onSetTrueOledDark = onSetTrueOledDark,
                        onSetBackgroundAudio = onSetBackgroundAudio,
                        onSetAutoDestructIncognito = onSetAutoDestructIncognito,
                        onSetWebsiteAdaptiveTint = onSetWebsiteAdaptiveTint,
                        onSetTimeWeatherHome = onSetTimeWeatherHome,
                        onSetWeatherMood = onSetWeatherMood,
                        onSetWallpaperMode = onSetWallpaperMode,
                        onImportCustomWallpaper = onImportCustomWallpaper,
                        onClearCustomWallpaper = onClearCustomWallpaper,
                        onAddSlideshowAlbumPhotos = onAddSlideshowAlbumPhotos,
                        onRemoveSlideshowAlbumPhoto = onRemoveSlideshowAlbumPhoto,
                        onSetSlideshowIncludeBuiltIn = onSetSlideshowIncludeBuiltIn,
                        onSetSlideshowIncludeAlbum = onSetSlideshowIncludeAlbum,
                        onSetSlideshowIntervalMinutes = onSetSlideshowIntervalMinutes,
                        onSetWallpaperDimAlpha = onSetWallpaperDimAlpha,
                        onSetBlurWallpaperOnNewsMedia = onSetBlurWallpaperOnNewsMedia,
                        onShuffleNextWallpaper = onShuffleNextWallpaper,
                        onSetEdgeLeftGesture = onSetEdgeLeftGesture,
                        onSetEdgeRightGesture = onSetEdgeRightGesture,
                        onSetDoubleTapGesture = onSetDoubleTapGesture,
                        onSetLongPressGesture = onSetLongPressGesture,
                        onMoveHomeWidget = onMoveHomeWidget,
                        onToggleHomeWidget = onToggleHomeWidget,
                        onUpsertSiteTheme = onUpsertSiteTheme,
                        onDeleteSiteTheme = onDeleteSiteTheme,
                        onApplyAppIcon = onApplyAppIcon,
                        onImportThemeCode = onImportThemeCode,
                        onSyncAllToCloud = onSyncAllToCloud,
                        onRestoreFromCloud = onRestoreFromCloud,
                        onBackupWallpaperToCloud = onBackupWallpaperToCloud,
                        onBackupThemeAndArchivesToCloud = onBackupThemeAndArchivesToCloud,
                        onRestoreCloudFile = onRestoreCloudFile,
                        onDeleteCloudFile = onDeleteCloudFile,
                        onOpenAccountSheet = onOpenAccountSheet
                    )
                    ActiveModalSheet.BOOKMARKS -> BookmarksSheetContent(
                        bookmarks = bookmarks,
                        onDismiss = onDismiss,
                        onBookmarkCurrentPage = onBookmarkCurrentPage,
                        onOpenBookmark = onOpenBookmark,
                        onDeleteBookmark = onDeleteBookmark
                    )
                    ActiveModalSheet.HISTORY -> HistorySheetContent(
                        entries = historyEntries,
                        onDismiss = onDismiss,
                        onOpenEntry = onOpenHistoryEntry,
                        onClearHistory = onClearHistory
                    )
                    ActiveModalSheet.DOWNLOADS -> DownloadsSheetContent(
                        downloads = downloads,
                        autoStripTrackers = autoStripDownloadTrackers,
                        defaultDownloadBrowser = defaultDownloadBrowser,
                        onDismiss = onDismiss,
                        onToggleAutoStrip = onToggleAutoStripDownloadTrackers,
                        onSelectDefaultBrowser = onSelectDefaultDownloadBrowser,
                        onStartTestDownload = onStartTestDownload,
                        onTogglePause = onTogglePauseDownload,
                        onCancel = onCancelDownload,
                        onRetry = onRetryDownload,
                        onRouteWithBrowser = onRouteDownloadWithBrowser,
                        onDelete = onDeleteDownload
                    )
                    ActiveModalSheet.PRISM_FORGE -> PrismForgeSheetContent(
                        session = userSession,
                        publicExtensions = forgePublicExtensions,
                        mySubmissions = forgeMySubmissions,
                        installedExtensions = installedExtensions,
                        submitState = forgeSubmitState,
                        onDismiss = onDismiss,
                        onInstallOrToggle = onInstallOrToggleForgeExtension,
                        onToggleInstalledById = onToggleInstalledForgeExtension,
                        onUninstall = onUninstallForgeExtension,
                        onSubmitExtension = onSubmitForgeExtension,
                        onFinalizeReview = onFinalizeForgeExtension,
                        onOpenAccountPrompt = onOpenAccountSheet
                    )
                    ActiveModalSheet.PRISM_VAULT -> PrismVaultSheetContent(
                        entries = vaultEntries,
                        isVaultUnlocked = isVaultUnlocked,
                        hasVaultPin = hasVaultPin,
                        isDeviceLockSecure = isDeviceLockSecure,
                        activeUrl = activeUrl,
                        onDismiss = onDismiss,
                        onCreateDeviceUnlockIntent = onCreateVaultDeviceUnlockIntent,
                        onDeviceAuthSuccess = onVaultDeviceAuthSuccess,
                        onSetupVaultPin = onSetupVaultPin,
                        onUnlockVaultWithPin = onUnlockVaultWithPin,
                        onLockVault = onLockVault,
                        onDecryptSecret = onDecryptVaultSecret,
                        onAddVaultEntry = onAddVaultEntry,
                        onRequestAutofill = onRequestVaultAutofill,
                        onDeleteVaultEntry = onDeleteVaultEntry
                    )
                    ActiveModalSheet.ACCOUNT_PROFILE -> AccountProfileSheetContent(
                        session = userSession,
                        isAuthenticating = isAuthenticating,
                        authError = authError,
                        cloudSyncState = cloudSyncState,
                        cloudFiles = cloudFiles,
                        onDismiss = onDismiss,
                        onConnectGoogle = onConnectGoogle,
                        onConnectApple = onConnectApple,
                        onSwitchToGuest = onSwitchToGuest,
                        onSignOut = onSignOut,
                        onSyncNow = onSyncAllToCloud,
                        onRestoreNow = onRestoreFromCloud,
                        onBackupWallpaper = onBackupWallpaperToCloud,
                        onBackupThemeAndArchives = onBackupThemeAndArchivesToCloud,
                        onRestoreCloudFile = onRestoreCloudFile,
                        onDeleteCloudFile = onDeleteCloudFile
                    )
                    ActiveModalSheet.OFFLINE_ARCHIVES -> OfflineArchivesContent(
                        archives = archivedPages,
                        onArchiveCurrentPage = onArchiveCurrentPage,
                        onOpenArchive = onOpenArchivedPage,
                        onDeleteArchive = onDeleteArchivedPage
                    )
                    ActiveModalSheet.QR_SCANNER -> QrScannerSheetContent(
                        onScannedUrl = { scanned ->
                            onScannedQrUrl(scanned)
                            onDismiss()
                        },
                        onClose = onDismiss
                    )
                    ActiveModalSheet.NONE -> {}
                }
                }
            }
            }
        }
    }
}

@Composable
private fun SheetHeader(
    title: String,
    subtitle: String,
    onDismiss: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.onSurface)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        IconButton(
            onClick = onDismiss,
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .testTag("close_modal_sheet_button")
        ) {
            Icon(Icons.Rounded.Close, contentDescription = "Close dialog")
        }
    }
}

@Composable
private fun TabMatrixContent(
    tabs: List<BrowserTabEntity>,
    engines: List<BrowserEngineState>,
    tabSwitcherStyle: TabSwitcherStyle,
    onSelectTabSwitcherStyle: (TabSwitcherStyle) -> Unit,
    onDismiss: () -> Unit,
    onFocusTab: (BrowserTabEntity) -> Unit,
    onCloseTab: (BrowserTabEntity) -> Unit,
    onHibernateInactive: () -> Unit
) {
    var search by remember { mutableStateOf("") }
    val filtered = remember(search, tabs) {
        if (search.isBlank()) tabs
        else tabs.filter {
            it.title.contains(search, ignoreCase = true) ||
                it.url.contains(search, ignoreCase = true) ||
                it.browserId.contains(search, ignoreCase = true)
        }
    }
    val totalRam = engines.sumOf { it.ramMb }

    Column(
        modifier = Modifier.padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SheetHeader(
            title = "Unified Tab Matrix",
            subtitle = "${tabs.size} open tabs across ${engines.size} engines • $totalRam MB RAM",
            onDismiss = onDismiss
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                modifier = Modifier
                    .weight(1f)
                    .testTag("tab_matrix_search_input"),
                placeholder = { Text("Filter tabs across all browsers...") },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = "Filter tabs") },
                singleLine = true
            )
            Button(
                onClick = onHibernateInactive,
                colors = ButtonDefaults.buttonColors(
                    containerColor = StatusEmerald.copy(alpha = 0.2f),
                    contentColor = StatusEmerald
                ),
                border = BorderStroke(1.dp, StatusEmerald.copy(alpha = 0.55f)),
                modifier = Modifier
                    .height(52.dp)
                    .testTag("hibernate_inactive_button")
            ) {
                Icon(Icons.Rounded.Bedtime, contentDescription = "Hibernate inactive browsers", modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Hibernate", style = MaterialTheme.typography.labelMedium)
            }
        }

        // Switchable Tab-Switcher Style Selector (Compact List / Visual Card Grid / Stacked Carousel)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            TabSwitcherStyle.entries.forEach { style ->
                FilterChip(
                    selected = tabSwitcherStyle == style,
                    onClick = { onSelectTabSwitcherStyle(style) },
                    label = { Text(style.label) },
                    modifier = Modifier.testTag("tab_switcher_style_${style.name.lowercase()}")
                )
            }
        }

        // Engine RAM Summary Strip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            engines.forEach { eng ->
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        BrowserEngineAvatar(eng.id, size = 18.dp, isHibernated = eng.status == EngineStatus.HIBERNATED)
                        Text(
                            text = "${eng.id.shortCode} ${eng.ramMb} MB",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }

        when (tabSwitcherStyle) {
            TabSwitcherStyle.COMPACT_LIST -> {
                LazyColumn(
                    modifier = Modifier.weight(1f, fill = false),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(filtered, key = { it.id }) { tab ->
                        val engine = BrowserEngineId.entries.find { it.name == tab.browserId } ?: BrowserEngineId.CHROME
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onFocusTab(tab) },
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(
                                1.dp,
                                if (tab.isIncognito) StatusCyan.copy(alpha = 0.55f) else MaterialTheme.colorScheme.outline
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                BrowserEngineAvatar(engineId = engine, size = 28.dp)
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (tab.isIncognito) "🕵️ ${tab.title}" else tab.title,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Medium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${engine.displayName} • ${tab.domain} • ${tab.ramCostMb} MB",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (tab.isIncognito) StatusCyan else MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                IconButton(
                                    onClick = { onCloseTab(tab) },
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = "Close tab",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            TabSwitcherStyle.VISUAL_CARD_GRID -> {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .heightIn(max = 360.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    gridItems(filtered, key = { it.id }) { tab ->
                        val engine = BrowserEngineId.entries.find { it.name == tab.browserId } ?: BrowserEngineId.CHROME
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .clickable { onFocusTab(tab) },
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(
                                1.dp,
                                if (tab.isActiveInEngine) engine.badgeColor else MaterialTheme.colorScheme.outline
                            )
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        BrowserEngineAvatar(engineId = engine, size = 22.dp)
                                        Text(
                                            text = engine.shortCode,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = engine.badgeColor
                                        )
                                    }
                                    IconButton(
                                        onClick = { onCloseTab(tab) },
                                        modifier = Modifier.size(26.dp)
                                    ) {
                                        Icon(Icons.Rounded.Close, contentDescription = "Close tab", modifier = Modifier.size(14.dp))
                                    }
                                }
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(64.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(engine.badgeColor.copy(alpha = 0.12f))
                                        .padding(8.dp),
                                    contentAlignment = Alignment.CenterStart
                                ) {
                                    Text(
                                        text = if (tab.isIncognito) "Incognito • ${tab.title}" else tab.title,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Text(
                                    text = "${tab.domain} • ${tab.ramCostMb}M",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }

            TabSwitcherStyle.STACKED_CAROUSEL -> {
                LazyRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(230.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(filtered, key = { it.id }) { tab ->
                        val engine = BrowserEngineId.entries.find { it.name == tab.browserId } ?: BrowserEngineId.CHROME
                        Surface(
                            modifier = Modifier
                                .width(196.dp)
                                .height(220.dp)
                                .clip(RoundedCornerShape(20.dp))
                                .clickable { onFocusTab(tab) },
                            shape = RoundedCornerShape(20.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(
                                1.5.dp,
                                if (tab.isActiveInEngine) engine.badgeColor else MaterialTheme.colorScheme.outline
                            )
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = engine.displayName,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = engine.badgeColor,
                                        maxLines = 1
                                    )
                                    IconButton(
                                        onClick = { onCloseTab(tab) },
                                        modifier = Modifier.size(28.dp)
                                    ) {
                                        Icon(Icons.Rounded.Close, contentDescription = "Close tab", modifier = Modifier.size(15.dp))
                                    }
                                }
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    BrowserEngineAvatar(engineId = engine, size = 44.dp)
                                    Text(
                                        text = tab.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Text(
                                    text = "${tab.domain} • ${tab.ramCostMb} MB",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RoutingRulesContent(
    rules: List<RoutingRuleEntity>,
    onDismiss: () -> Unit,
    onAddRule: (String, BrowserEngineId, Boolean) -> Unit,
    onToggleRule: (RoutingRuleEntity) -> Unit,
    onDeleteRule: (Int) -> Unit,
    onTestRoute: (String) -> Unit
) {
    var patternInput by remember { mutableStateOf("") }
    var selectedEngine by remember { mutableStateOf(BrowserEngineId.EDGE) }
    var forcePrivate by remember { mutableStateOf(false) }
    var testUrlInput by remember { mutableStateOf("https://portal.microsoft.com/admin") }

    Column(
        modifier = Modifier
            .padding(18.dp)
            .verticalScroll(rememberScrollState())
            .animateContentSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SheetHeader(
            title = "Smart URL Routing Engine",
            subtitle = "Auto-route domains to dedicated browser engines & privacy modes",
            onDismiss = onDismiss
        )

        // Add New Rule Card
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = patternInput,
                    onValueChange = { patternInput = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("new_routing_pattern_input"),
                    label = { Text("Domain pattern (e.g. *.figma.com)") },
                    singleLine = true
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    BrowserEngineId.entries.forEach { eng ->
                        FilterChip(
                            selected = selectedEngine == eng,
                            onClick = { selectedEngine = eng },
                            label = { Text(eng.shortCode) }
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Switch(checked = forcePrivate, onCheckedChange = { forcePrivate = it })
                        Text("Force Hardened Private", style = MaterialTheme.typography.bodySmall)
                    }
                    Button(
                        onClick = {
                            if (patternInput.isNotBlank()) {
                                onAddRule(patternInput, selectedEngine, forcePrivate)
                                patternInput = ""
                            }
                        },
                        modifier = Modifier.testTag("add_routing_rule_button")
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = "Add routing rule", modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Add Rule")
                    }
                }
            }
        }

        // URL Tester
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = testUrlInput,
                onValueChange = { testUrlInput = it },
                modifier = Modifier.weight(1f),
                label = { Text("Test URL Auto-Routing") },
                singleLine = true
            )
            OutlinedButton(
                onClick = { onTestRoute(testUrlInput) },
                modifier = Modifier.height(52.dp)
            ) {
                Text("Route Now")
            }
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outline)

        // Rules List
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            rules.forEach { rule ->
                val target = BrowserEngineId.entries.find { it.name == rule.targetBrowserId } ?: BrowserEngineId.CHROME
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        BrowserEngineAvatar(engineId = target, size = 26.dp)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = rule.pattern,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "→ ${target.displayName}" + if (rule.forcePrivateMode) " (Hardened Private)" else "",
                                style = MaterialTheme.typography.bodySmall,
                                color = if (rule.forcePrivateMode) StatusCyan else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = rule.isEnabled,
                            onCheckedChange = { onToggleRule(rule) }
                        )
                        IconButton(onClick = { onDeleteRule(rule.id) }) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = "Delete routing rule",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PowerExtrasContent(
    selectedTab: PowerExtrasTab,
    clipboardEntries: List<ClipboardEntryEntity>,
    scratchpadNotes: List<ScratchpadNoteEntity>,
    vaultCount: Int,
    activeUrl: String,
    onSelectTab: (PowerExtrasTab) -> Unit,
    onDismiss: () -> Unit,
    onAddClipboard: (String) -> Unit,
    onDeleteClipboard: (Int) -> Unit,
    onSaveNote: (ScratchpadNoteEntity?, String, String) -> Unit,
    onDeleteNote: (Int) -> Unit,
    onOpenVault: () -> Unit
) {
    val context = LocalContext.current

    Column(
        modifier = Modifier.padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SheetHeader(
            title = "Power Extras",
            subtitle = "Universal clipboard, persistent markdown scratchpad & instant QR handoff",
            onDismiss = onDismiss
        )

        TabRow(
            selectedTabIndex = selectedTab.ordinal,
            containerColor = Color.Transparent
        ) {
            PowerExtrasTab.entries.forEach { tab ->
                Tab(
                    selected = selectedTab == tab,
                    onClick = { onSelectTab(tab) },
                    text = { Text(tab.label, style = MaterialTheme.typography.labelMedium) }
                )
            }
        }

        AnimatedContent(
            targetState = selectedTab,
            transitionSpec = {
                fadeIn(tween(200)) togetherWith fadeOut(tween(150))
            },
            label = "powerExtrasTabCrossfade"
        ) { currentTab ->
        when (currentTab) {
            PowerExtrasTab.CLIPBOARD -> {
                var newClip by remember { mutableStateOf("") }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = newClip,
                        onValueChange = { newClip = it },
                        modifier = Modifier.weight(1f),
                        placeholder = { Text("Save snippet or URL across browsers...") },
                        singleLine = true
                    )
                    Button(
                        onClick = {
                            if (newClip.isNotBlank()) {
                                onAddClipboard(newClip)
                                newClip = ""
                            }
                        },
                        modifier = Modifier.height(52.dp)
                    ) {
                        Text("Save")
                    }
                }
                LazyColumn(
                    modifier = Modifier.weight(1f, fill = false),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(clipboardEntries, key = { it.id }) { clip ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = clip.content,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "Source: ${clip.sourceBrowserId}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                        cm.setPrimaryClip(ClipData.newPlainText("Prism", clip.content))
                                    }
                                ) {
                                    Icon(Icons.Rounded.ContentCopy, contentDescription = "Copy to system clipboard")
                                }
                                IconButton(onClick = { onDeleteClipboard(clip.id) }) {
                                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete clip")
                                }
                            }
                        }
                    }
                }
            }

            PowerExtrasTab.SCRATCHPAD -> {
                var selectedNote by remember(scratchpadNotes) { mutableStateOf(scratchpadNotes.firstOrNull()) }
                var noteTitle by remember(selectedNote) { mutableStateOf(selectedNote?.title ?: "Research Scratchpad") }
                var noteBody by remember(selectedNote) { mutableStateOf(selectedNote?.markdownContent ?: "") }

                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        scratchpadNotes.forEach { note ->
                            FilterChip(
                                selected = selectedNote?.id == note.id,
                                onClick = {
                                    selectedNote = note
                                    noteTitle = note.title
                                    noteBody = note.markdownContent
                                },
                                label = { Text(note.title, maxLines = 1) }
                            )
                        }
                        FilterChip(
                            selected = selectedNote == null,
                            onClick = {
                                selectedNote = null
                                noteTitle = ""
                                noteBody = ""
                            },
                            label = { Text("+ New Note") }
                        )
                    }

                    OutlinedTextField(
                        value = noteTitle,
                        onValueChange = { noteTitle = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Note Title") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = noteBody,
                        onValueChange = { noteBody = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(170.dp),
                        label = { Text("Markdown Scratchpad (synced locally across Spaces)") }
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        if (selectedNote != null) {
                            OutlinedButton(onClick = {
                                selectedNote?.let { onDeleteNote(it.id) }
                                selectedNote = null
                            }) {
                                Text("Delete")
                            }
                        } else {
                            Spacer(modifier = Modifier.width(1.dp))
                        }
                        Button(onClick = { onSaveNote(selectedNote, noteTitle, noteBody) }) {
                            Icon(Icons.Rounded.Save, contentDescription = "Save scratchpad", modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Save Note")
                        }
                    }
                }
            }

            PowerExtrasTab.QR_HANDOFF -> {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Scan to Open Active Tab on Mobile",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = Color.White,
                        modifier = Modifier.size(196.dp)
                    ) {
                        DeterministicQrCanvas(
                            payload = activeUrl,
                            modifier = Modifier
                                .padding(14.dp)
                                .testTag("qr_handoff_canvas")
                        )
                    }
                    Text(
                        text = activeUrl,
                        style = MaterialTheme.typography.labelMedium,
                        color = StatusCyan,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            PowerExtrasTab.VAULT -> {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, StatusEmerald.copy(alpha = 0.4f))
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(Icons.Rounded.Key, contentDescription = "Prism Vault", tint = StatusEmerald)
                            Column {
                                Text("Prism Vault (Android Keystore)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text("$vaultCount AES-256-GCM credentials protected on-device", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        Button(
                            onClick = onOpenVault,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("power_extras_open_vault_button")
                        ) {
                            Text("Open & Unlock Prism Vault")
                        }
                    }
                }
            }
        }
        }
    }
}

@Composable
internal fun DeterministicQrCanvas(
    payload: String,
    modifier: Modifier = Modifier
) {
    val gridSize = 21
    val matrix = remember(payload) {
        Array(gridSize) { row ->
            BooleanArray(gridSize) { col ->
                val inTopLeft = row < 7 && col < 7
                val inTopRight = row < 7 && col >= gridSize - 7
                val inBottomLeft = row >= gridSize - 7 && col < 7
                when {
                    inTopLeft -> isFinderCell(row, col)
                    inTopRight -> isFinderCell(row, col - (gridSize - 7))
                    inBottomLeft -> isFinderCell(row - (gridSize - 7), col)
                    else -> {
                        val hash = (payload.hashCode() * 31 + row * 17 + col * 13) xor (row * col)
                        (hash and 1) == 0
                    }
                }
            }
        }
    }

    Canvas(modifier = modifier) {
        val cellW = size.width / gridSize
        val cellH = size.height / gridSize
        for (r in 0 until gridSize) {
            for (c in 0 until gridSize) {
                if (matrix[r][c]) {
                    drawRect(
                        color = Color(0xFF090B10),
                        topLeft = Offset(c * cellW, r * cellH),
                        size = Size(cellW + 0.5f, cellH + 0.5f)
                    )
                }
            }
        }
    }
}

private fun isFinderCell(r: Int, c: Int): Boolean {
    return r == 0 || r == 6 || c == 0 || c == 6 || (r in 2..4 && c in 2..4)
}

@Composable
private fun LayoutStudioContent(
    settings: LayoutSettings,
    userSession: UserSessionInfo,
    activeHomepageWallpaper: ActiveHomepageWallpaper,
    cloudSyncState: CloudSyncState,
    cloudFiles: List<CloudStoredFileItem>,
    activeDomain: String,
    siteThemes: List<SiteThemeEntity>,
    exportedThemeCode: String,
    onDismiss: () -> Unit,
    onSetThemeMode: (ThemeMode) -> Unit,
    onSetDockMode: (DockMode) -> Unit,
    onSetAccentPreset: (AccentPreset) -> Unit,
    onSetGlassIntensity: (Float) -> Unit,
    onSetDensity: (UiDensity) -> Unit,
    onSetSearchEngine: (SearchEngineProvider) -> Unit,
    onAdjustReaderZoom: (Int) -> Unit,
    onSetStrictSafetyMode: (Boolean) -> Unit,
    onSetBottomAddressBar: (Boolean) -> Unit,
    onSetQuickAction: (QuickActionType) -> Unit,
    onMoveToolbarButton: (Int, Int) -> Unit,
    onToggleToolbarButton: (ToolbarButtonType) -> Unit,
    onSetToolbarAlignment: (ToolbarAlignment) -> Unit,
    onSetTabSwitcherStyle: (TabSwitcherStyle) -> Unit,
    onSetDataSaver: (Boolean) -> Unit,
    onSetTrueOledDark: (Boolean) -> Unit,
    onSetBackgroundAudio: (Boolean) -> Unit,
    onSetAutoDestructIncognito: (Boolean) -> Unit,
    onSetWebsiteAdaptiveTint: (Boolean) -> Unit,
    onSetTimeWeatherHome: (Boolean) -> Unit,
    onSetWeatherMood: (WeatherMood) -> Unit,
    onSetWallpaperMode: (WallpaperMode) -> Unit,
    onImportCustomWallpaper: (Uri) -> Unit,
    onClearCustomWallpaper: () -> Unit,
    onAddSlideshowAlbumPhotos: (List<Uri>) -> Unit,
    onRemoveSlideshowAlbumPhoto: (String) -> Unit,
    onSetSlideshowIncludeBuiltIn: (Boolean) -> Unit,
    onSetSlideshowIncludeAlbum: (Boolean) -> Unit,
    onSetSlideshowIntervalMinutes: (Int) -> Unit,
    onSetWallpaperDimAlpha: (Float) -> Unit,
    onSetBlurWallpaperOnNewsMedia: (Boolean) -> Unit,
    onShuffleNextWallpaper: () -> Unit,
    onSetEdgeLeftGesture: (GestureAction) -> Unit,
    onSetEdgeRightGesture: (GestureAction) -> Unit,
    onSetDoubleTapGesture: (GestureAction) -> Unit,
    onSetLongPressGesture: (GestureAction) -> Unit,
    onMoveHomeWidget: (Int, Int) -> Unit,
    onToggleHomeWidget: (HomeWidgetType) -> Unit,
    onUpsertSiteTheme: (String, SiteThemePreset, String, String, String, SiteFontOption, String) -> Unit,
    onDeleteSiteTheme: (String) -> Unit,
    onApplyAppIcon: (AppIconStyle) -> Unit,
    onImportThemeCode: (String) -> Boolean,
    onSyncAllToCloud: () -> Unit,
    onRestoreFromCloud: () -> Unit,
    onBackupWallpaperToCloud: () -> Unit,
    onBackupThemeAndArchivesToCloud: () -> Unit,
    onRestoreCloudFile: (CloudStoredFileItem) -> Unit,
    onDeleteCloudFile: (String) -> Unit,
    onOpenAccountSheet: () -> Unit
) {
    val context = LocalContext.current
    val roleLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { }

    Column(
        modifier = Modifier
            .padding(18.dp)
            .verticalScroll(rememberScrollState())
            .animateContentSize(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        SheetHeader(
            title = "Settings & Theme Studio",
            subtitle = "Safety shield, Android defaults, search engine, & Prism visual styling",
            onDismiss = onDismiss
        )

        // Strict Content Safety Shield Toggle
        val safetyCardBorder by animateColorAsState(
            targetValue = if (settings.strictSafetyMode) StatusEmerald.copy(alpha = 0.45f) else MaterialTheme.colorScheme.outline,
            animationSpec = tween(220),
            label = "studioSafetyBorder"
        )
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, safetyCardBorder)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Shield,
                    contentDescription = "Strict Content Safety Filter",
                    tint = if (settings.strictSafetyMode) StatusEmerald else MaterialTheme.colorScheme.onSurfaceVariant
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Strict Content Safety Shield",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Enforces SafeSearch + AI + Blocklist against inappropriate content, hate speech, racism, & terrorism promotion. Can be toggled off anytime.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(
                    checked = settings.strictSafetyMode,
                    onCheckedChange = onSetStrictSafetyMode,
                    modifier = Modifier.testTag("settings_strict_safety_switch")
                )
            }
        }

        // Android System Defaults: Default Browser + Default Voice Assistant
        Text("ANDROID SYSTEM DEFAULTS", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = {
                    val intent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                        val rm = context.getSystemService(RoleManager::class.java)
                        if (rm != null && rm.isRoleAvailable(RoleManager.ROLE_BROWSER) && !rm.isRoleHeld(RoleManager.ROLE_BROWSER)) {
                            rm.createRequestRoleIntent(RoleManager.ROLE_BROWSER)
                        } else {
                            Intent(Settings.ACTION_MANAGE_DEFAULT_APPS_SETTINGS)
                        }
                    } else {
                        Intent(Settings.ACTION_MANAGE_DEFAULT_APPS_SETTINGS)
                    }
                    runCatching { roleLauncher.launch(intent) }
                },
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("settings_default_browser_button")
            ) {
                Icon(Icons.Rounded.Public, contentDescription = "Set Default Browser", modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Default Browser", style = MaterialTheme.typography.labelMedium)
            }

            OutlinedButton(
                onClick = {
                    val intent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                        val rm = context.getSystemService(RoleManager::class.java)
                        if (rm != null && rm.isRoleAvailable(RoleManager.ROLE_ASSISTANT) && !rm.isRoleHeld(RoleManager.ROLE_ASSISTANT)) {
                            rm.createRequestRoleIntent(RoleManager.ROLE_ASSISTANT)
                        } else {
                            Intent(Settings.ACTION_VOICE_INPUT_SETTINGS)
                        }
                    } else {
                        Intent(Settings.ACTION_VOICE_INPUT_SETTINGS)
                    }
                    runCatching { roleLauncher.launch(intent) }
                },
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("settings_default_assistant_button")
            ) {
                Icon(Icons.Rounded.Mic, contentDescription = "Set Default Assistant", modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Voice Assistant", style = MaterialTheme.typography.labelMedium)
            }
        }

        // Default Search Engine Selector
        Text("DEFAULT SEARCH ENGINE", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            SearchEngineProvider.entries.forEach { provider ->
                FilterChip(
                    selected = settings.searchEngine == provider,
                    onClick = { onSetSearchEngine(provider) },
                    label = { Text(provider.displayName) },
                    modifier = Modifier.testTag("settings_search_engine_${provider.name.lowercase()}")
                )
            }
        }

        // Warm Sepia Reader Mode Zoom
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("READER MODE TEXT ZOOM", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = { onAdjustReaderZoom(-10) },
                    modifier = Modifier.height(34.dp)
                ) { Text("A-") }
                Text("${settings.readerZoomPercent}%", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                OutlinedButton(
                    onClick = { onAdjustReaderZoom(10) },
                    modifier = Modifier.height(34.dp)
                ) { Text("A+") }
            }
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outline)

        Text("APPEARANCE THEME", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ThemeMode.entries.forEach { mode ->
                FilterChip(
                    selected = settings.themeMode == mode,
                    onClick = { onSetThemeMode(mode) },
                    label = { Text(mode.label) },
                    modifier = Modifier.testTag("theme_mode_${mode.name.lowercase()}")
                )
            }
        }

        Text("DOCK LAYOUT MODE", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            DockMode.entries.forEach { mode ->
                val selected = settings.dockMode == mode
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onSetDockMode(mode) }
                        .testTag("dock_mode_${mode.name.lowercase()}"),
                    shape = RoundedCornerShape(12.dp),
                    color = if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.18f) else MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(mode.label, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                            Text(mode.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        if (selected) {
                            Icon(Icons.Rounded.Check, contentDescription = "Selected dock mode", tint = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }
        }

        Text("ACCENT THEME", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            AccentPreset.entries.forEach { preset ->
                val selected = settings.accentPreset == preset
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(preset.color)
                        .clickable { onSetAccentPreset(preset) }
                        .testTag("accent_preset_${preset.name.lowercase()}"),
                    contentAlignment = Alignment.Center
                ) {
                    if (selected) {
                        Icon(Icons.Rounded.Check, contentDescription = preset.label, tint = Color.White)
                    }
                }
            }
        }

        Column {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("GLASS SURFACE INTENSITY", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("${(settings.glassIntensity * 100).toInt()}%", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
            }
            Slider(
                value = settings.glassIntensity,
                onValueChange = onSetGlassIntensity,
                valueRange = 0.45f..0.95f
            )
        }

        Text("INTERFACE DENSITY", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            UiDensity.entries.forEach { d ->
                FilterChip(
                    selected = settings.density == d,
                    onClick = { onSetDensity(d) },
                    label = { Text(d.label) },
                    modifier = Modifier.testTag("density_${d.name.lowercase()}")
                )
            }
        }

        CustomizationSettingsSection(
            settings = settings,
            userSession = userSession,
            activeHomepageWallpaper = activeHomepageWallpaper,
            cloudSyncState = cloudSyncState,
            cloudFiles = cloudFiles,
            activeDomain = activeDomain,
            siteThemes = siteThemes,
            exportedThemeCode = exportedThemeCode,
            onSetBottomAddressBar = onSetBottomAddressBar,
            onSetQuickAction = onSetQuickAction,
            onMoveToolbarButton = onMoveToolbarButton,
            onToggleToolbarButton = onToggleToolbarButton,
            onSetToolbarAlignment = onSetToolbarAlignment,
            onSetTabSwitcherStyle = onSetTabSwitcherStyle,
            onSetDataSaver = onSetDataSaver,
            onSetTrueOledDark = onSetTrueOledDark,
            onSetBackgroundAudio = onSetBackgroundAudio,
            onSetAutoDestructIncognito = onSetAutoDestructIncognito,
            onSetWebsiteAdaptiveTint = onSetWebsiteAdaptiveTint,
            onSetTimeWeatherHome = onSetTimeWeatherHome,
            onSetWeatherMood = onSetWeatherMood,
            onSetWallpaperMode = onSetWallpaperMode,
            onImportCustomWallpaper = onImportCustomWallpaper,
            onClearCustomWallpaper = onClearCustomWallpaper,
            onAddSlideshowAlbumPhotos = onAddSlideshowAlbumPhotos,
            onRemoveSlideshowAlbumPhoto = onRemoveSlideshowAlbumPhoto,
            onSetSlideshowIncludeBuiltIn = onSetSlideshowIncludeBuiltIn,
            onSetSlideshowIncludeAlbum = onSetSlideshowIncludeAlbum,
            onSetSlideshowIntervalMinutes = onSetSlideshowIntervalMinutes,
            onSetWallpaperDimAlpha = onSetWallpaperDimAlpha,
            onSetBlurWallpaperOnNewsMedia = onSetBlurWallpaperOnNewsMedia,
            onShuffleNextWallpaper = onShuffleNextWallpaper,
            onSetEdgeLeftGesture = onSetEdgeLeftGesture,
            onSetEdgeRightGesture = onSetEdgeRightGesture,
            onSetDoubleTapGesture = onSetDoubleTapGesture,
            onSetLongPressGesture = onSetLongPressGesture,
            onMoveHomeWidget = onMoveHomeWidget,
            onToggleHomeWidget = onToggleHomeWidget,
            onUpsertSiteTheme = onUpsertSiteTheme,
            onDeleteSiteTheme = onDeleteSiteTheme,
            onApplyAppIcon = onApplyAppIcon,
            onImportThemeCode = onImportThemeCode,
            onSyncAllToCloud = onSyncAllToCloud,
            onRestoreFromCloud = onRestoreFromCloud,
            onBackupWallpaperToCloud = onBackupWallpaperToCloud,
            onBackupThemeAndArchivesToCloud = onBackupThemeAndArchivesToCloud,
            onRestoreCloudFile = onRestoreCloudFile,
            onDeleteCloudFile = onDeleteCloudFile,
            onOpenAccountSheet = onOpenAccountSheet
        )
    }
}
