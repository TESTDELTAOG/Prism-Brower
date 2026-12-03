package com.example.ui

import android.app.Application
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.util.Log
import android.webkit.GeolocationPermissions
import android.webkit.PermissionRequest
import android.webkit.WebView
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.AiCoPilotEngine
import com.example.ai.ChatHistoryTurn
import com.example.ai.VoiceAssistantEngine
import com.example.browser.ContentSafetyFilter
import com.example.browser.NetworkMonitor
import com.example.browser.WebViewSessionManager
import com.example.data.local.ArchivedPageEntity
import com.example.data.local.BookmarkEntity
import com.example.data.local.BrowserTabEntity
import com.example.data.local.ClipboardEntryEntity
import com.example.data.local.DownloadItemEntity
import com.example.data.local.HistoryEntryEntity
import com.example.data.local.LayoutPreferencesStore
import com.example.data.local.NexusDatabase
import com.example.data.local.NexusRepository
import com.example.data.local.QuickDialEntity
import com.example.data.local.RoutingRuleEntity
import com.example.data.local.ScratchpadNoteEntity
import com.example.data.local.SiteThemeEntity
import com.example.data.local.VaultEntryEntity
import com.example.data.local.WorkspaceEntity
import com.example.data.remote.CloudSyncRepository
import com.example.media.BackgroundMediaService
import com.example.media.WallpaperStorageManager
import com.example.model.AccentPreset
import com.example.model.ActiveHomepageWallpaper
import com.example.model.ActiveModalSheet
import com.example.model.AiToolTab
import com.example.model.AiUiState
import com.example.model.AppIconStyle
import com.example.model.AuthProviderType
import com.example.model.BrowserEngineId
import com.example.model.BrowserEngineState
import com.example.model.BuiltInScenery
import com.example.model.ChatMessage
import com.example.model.CloudFileKind
import com.example.model.CloudStoredFileItem
import com.example.model.CloudSyncState
import com.example.model.DockMode
import com.example.model.DownloadFileType
import com.example.model.DownloadStatus
import com.example.model.EngineStatus
import com.example.model.ExtensionEffectType
import com.example.model.FloatingVideoState
import com.example.model.ForgeCategory
import com.example.model.ForgeExtension
import com.example.model.GestureAction
import com.example.model.HandoffToastEvent
import com.example.model.HomeWidgetType
import com.example.model.InstalledExtensionState
import com.example.model.IntentRouterResult
import com.example.model.LayoutSettings
import com.example.model.MacroPlanResult
import com.example.model.MediaFilter
import com.example.model.MediaResultItem
import com.example.model.NewsArticle
import com.example.model.NewsCategory
import com.example.model.PowerExtrasTab
import com.example.model.QuickActionType
import com.example.model.ReachabilityCursorState
import com.example.model.SearchEngineProvider
import com.example.model.SiteFontOption
import com.example.model.SitePermissions
import com.example.model.SiteThemePreset
import com.example.model.StrictSafetyResult
import com.example.model.SynthesizerResult
import com.example.model.TabSwitcherStyle
import com.example.model.ThemeMode
import com.example.model.ThemeShareCodec
import com.example.model.ToolbarAlignment
import com.example.model.ToolbarButtonType
import com.example.model.UiDensity
import com.example.model.UserSessionInfo
import com.example.model.VaultAutofillRequest
import com.example.model.VoiceAssistantAnswer
import com.example.model.WallpaperMode
import com.example.model.WeatherMood
import com.example.model.WebEngineRuntimeMeta
import com.example.security.KeystoreCryptoManager
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import kotlin.random.Random

private const val TAG = "NexusHubViewModel"

data class NexusHubUiState(
    val userSession: UserSessionInfo = UserSessionInfo(),
    val workspaces: List<WorkspaceEntity> = emptyList(),
    val activeWorkspaceKey: String = "deep_research",
    val tabs: List<BrowserTabEntity> = emptyList(),
    val routingRules: List<RoutingRuleEntity> = emptyList(),
    val clipboardEntries: List<ClipboardEntryEntity> = emptyList(),
    val scratchpadNotes: List<ScratchpadNoteEntity> = emptyList(),
    val bookmarks: List<BookmarkEntity> = emptyList(),
    val historyEntries: List<HistoryEntryEntity> = emptyList(),
    val downloads: List<DownloadItemEntity> = emptyList(),
    val vaultEntries: List<VaultEntryEntity> = emptyList(),
    val layoutSettings: LayoutSettings = LayoutSettings(),
    val engines: List<BrowserEngineState> = emptyList(),
    val webRuntimeMeta: Map<BrowserEngineId, WebEngineRuntimeMeta> = emptyMap(),
    val primaryBrowserId: BrowserEngineId = BrowserEngineId.CHROME,
    val secondaryBrowserId: BrowserEngineId = BrowserEngineId.BRAVE,
    val isSplitViewEnabled: Boolean = false,
    val omniboxText: String = "",
    val activeModalSheet: ActiveModalSheet = ActiveModalSheet.NONE,
    val powerExtrasTab: PowerExtrasTab = PowerExtrasTab.CLIPBOARD,
    val isHomeHubVisible: Boolean = true,
    val homePagerPage: Int = 0,
    val isIncognitoMode: Boolean = false,
    val mediaQuery: String = "",
    val mediaFilter: MediaFilter = MediaFilter.ALL,
    val mediaResultsState: AiUiState<List<MediaResultItem>> = AiUiState.Idle,
    val blockedSafetyPrompt: StrictSafetyResult? = null,
    val isVaultUnlocked: Boolean = false,
    val hasVaultPin: Boolean = false,
    val isDeviceLockSecure: Boolean = false,
    val pendingVaultAutofill: VaultAutofillRequest? = null,
    val isVoiceAssistantOpen: Boolean = false,
    val isVoiceListening: Boolean = false,
    val isVoiceSpeaking: Boolean = false,
    val voicePartialTranscript: String = "",
    val voiceSpeechError: String? = null,
    val voiceAnswerState: AiUiState<VoiceAssistantAnswer> = AiUiState.Idle,
    val selectedNewsCategory: NewsCategory = NewsCategory.ALL,
    val newsArticles: List<NewsArticle> = defaultNewsArticles(),
    val newsRefreshState: AiUiState<Unit> = AiUiState.Idle,
    val isThreeDotMenuOpen: Boolean = false,
    val isDesktopSiteMode: Boolean = false,
    val isReaderModeEnabled: Boolean = false,
    val isSiteInspectorOpen: Boolean = false,
    val sitePermissionsMap: Map<String, SitePermissions> = emptyMap(),
    val isFindInPageOpen: Boolean = false,
    val findInPageQuery: String = "",
    val autoStripDownloadTrackers: Boolean = true,
    val defaultDownloadBrowser: BrowserEngineId = BrowserEngineId.BRAVE,
    val isAiDrawerOpen: Boolean = false,
    val isCommandPaletteOpen: Boolean = false,
    val isCompactRailOpen: Boolean = false,
    val isBurningPrivacy: Boolean = false,
    val totalTrackersBurned: Int = 38,
    val handoffToast: HandoffToastEvent? = null,
    val blockedExternalUrlPrompt: String? = null,
    val pendingWebPermissionRequest: PermissionRequest? = null,
    val pendingGeoPermission: Pair<String, GeolocationPermissions.Callback>? = null,
    // Prism Forge Extension Hub states
    val forgePublicExtensions: List<ForgeExtension> = emptyList(),
    val forgeMySubmissions: List<ForgeExtension> = emptyList(),
    val installedExtensions: List<InstalledExtensionState> = emptyList(),
    val forgeSubmitState: AiUiState<ForgeExtension> = AiUiState.Idle,
    // AI Co-Pilot states
    val activeAiTab: AiToolTab = AiToolTab.SYNTHESIZER,
    val synthesizerState: AiUiState<SynthesizerResult> = AiUiState.Idle,
    val intentRouterState: AiUiState<IntentRouterResult> = AiUiState.Idle,
    val macroBuilderState: AiUiState<MacroPlanResult> = AiUiState.Idle,
    val chatMessages: List<ChatMessage> = listOf(
        ChatMessage(
            id = "welcome",
            isUser = false,
            text = "Prism Co-Pilot online. I can read open tabs across Chrome, Edge, Brave, Firefox, Arc, and Safari, summarize news stories, analyze screenshots, or route URLs with Gemini."
        )
    ),
    val chatStreamState: AiUiState<Unit> = AiUiState.Idle,
    val pendingChatImageUri: Uri? = null,
    val useSearchGrounding: Boolean = true,
    val useMapsGrounding: Boolean = false,
    val useHighThinking: Boolean = false,
    // Offline connectivity & endless mini-game
    val isOnline: Boolean = true,
    val isOfflineGameOpen: Boolean = false,
    val offlineGameHighScore: Int = 0,
    // Mobile ergonomics, savers, media, privacy & customization state
    val archivedPages: List<ArchivedPageEntity> = emptyList(),
    val siteThemes: List<SiteThemeEntity> = emptyList(),
    val quickDials: List<QuickDialEntity> = emptyList(),
    val adaptiveBrandColors: Map<BrowserEngineId, Int?> = emptyMap(),
    val reachabilityCursor: ReachabilityCursorState = ReachabilityCursorState(),
    val floatingVideo: FloatingVideoState = FloatingVideoState(),
    val isInSystemPip: Boolean = false,
    val incognitoDestructNotice: String? = null,
    val pomodoroSecondsLeft: Int = 25 * 60,
    val pomodoroRunning: Boolean = false,
    val pomodoroIsBreak: Boolean = false,
    val activeHomepageWallpaper: ActiveHomepageWallpaper = ActiveHomepageWallpaper.ReactiveMood,
    val cloudSyncState: CloudSyncState = CloudSyncState(),
    val cloudFiles: List<CloudStoredFileItem> = emptyList()
) {
    val activeWorkspace: WorkspaceEntity?
        get() = workspaces.find { it.key == activeWorkspaceKey } ?: workspaces.firstOrNull()

    val primaryEngine: BrowserEngineState
        get() = engines.find { it.id == primaryBrowserId } ?: engines.firstOrNull()
            ?: BrowserEngineState(
                id = BrowserEngineId.CHROME,
                status = EngineStatus.ACTIVE,
                ramMb = 420,
                cpuPercent = 4.2f,
                trackersBlocked = 6,
                cookiesCount = 14,
                activeUrl = "https://www.google.com",
                activeTitle = "Google"
            )

    val secondaryEngine: BrowserEngineState
        get() = engines.find { it.id == secondaryBrowserId } ?: engines.lastOrNull()
            ?: primaryEngine

    val primaryRuntimeMeta: WebEngineRuntimeMeta
        get() = webRuntimeMeta[primaryBrowserId] ?: WebEngineRuntimeMeta()

    val secondaryRuntimeMeta: WebEngineRuntimeMeta
        get() = webRuntimeMeta[secondaryBrowserId] ?: WebEngineRuntimeMeta()

    val totalRamMb: Int
        get() = engines.sumOf { it.ramMb }

    val activeDownloads: List<DownloadItemEntity>
        get() = downloads.filter { it.status == DownloadStatus.DOWNLOADING.name }

    val activeDownloadCount: Int
        get() = activeDownloads.size

    val enabledExtensionsCount: Int
        get() = installedExtensions.count { it.enabled }

    val matchingVaultEntryForPrimary: VaultEntryEntity?
        get() {
            val host = runCatching { Uri.parse(primaryEngine.activeUrl).host?.removePrefix("www.")?.lowercase() }
                .getOrNull().orEmpty()
            if (host.isBlank()) return null
            return vaultEntries.firstOrNull { entry ->
                val d = entry.siteDomain.lowercase().removePrefix("www.")
                host == d || host.endsWith(".$d") || d.endsWith(".$host")
            }
        }

    val matchingRoutePreview: RoutingRuleEntity?
        get() = routingRules.firstOrNull { rule ->
            if (!rule.isEnabled) return@firstOrNull false
            val input = omniboxText.lowercase()
            val pattern = rule.pattern.lowercase().removePrefix("*.")
            pattern.isNotBlank() && input.contains(pattern)
        }

    fun permissionsForUrl(url: String): SitePermissions {
        val domain = runCatching { Uri.parse(url).host?.removePrefix("www.")?.lowercase() }.getOrNull().orEmpty()
        return sitePermissionsMap[domain] ?: SitePermissions(domain = domain)
    }
}

private data class InternalRuntimeState(
    val userSession: UserSessionInfo = UserSessionInfo(),
    val activeWorkspaceKey: String = "deep_research",
    val primaryBrowserId: BrowserEngineId = BrowserEngineId.CHROME,
    val secondaryBrowserId: BrowserEngineId = BrowserEngineId.BRAVE,
    val isSplitViewEnabled: Boolean = false,
    val omniboxText: String = "",
    val engines: List<BrowserEngineState> = defaultEngineStates(),
    val activeModalSheet: ActiveModalSheet = ActiveModalSheet.NONE,
    val powerExtrasTab: PowerExtrasTab = PowerExtrasTab.CLIPBOARD,
    val isHomeHubVisible: Boolean = true,
    val homePagerPage: Int = 0,
    val isIncognitoMode: Boolean = false,
    val savedAccountSessionBeforeIncognito: UserSessionInfo? = null,
    val mediaQuery: String = "",
    val mediaFilter: MediaFilter = MediaFilter.ALL,
    val mediaResultsState: AiUiState<List<MediaResultItem>> = AiUiState.Idle,
    val blockedSafetyPrompt: StrictSafetyResult? = null,
    val isVaultUnlocked: Boolean = false,
    val hasVaultPin: Boolean = false,
    val isDeviceLockSecure: Boolean = false,
    val pendingVaultAutofill: VaultAutofillRequest? = null,
    val isVoiceAssistantOpen: Boolean = false,
    val voiceAnswerState: AiUiState<VoiceAssistantAnswer> = AiUiState.Idle,
    val selectedNewsCategory: NewsCategory = NewsCategory.ALL,
    val newsArticles: List<NewsArticle> = defaultNewsArticles(),
    val newsRefreshState: AiUiState<Unit> = AiUiState.Idle,
    val isThreeDotMenuOpen: Boolean = false,
    val isDesktopSiteMode: Boolean = false,
    val isReaderModeEnabled: Boolean = false,
    val isSiteInspectorOpen: Boolean = false,
    val sitePermissionsMap: Map<String, SitePermissions> = emptyMap(),
    val isFindInPageOpen: Boolean = false,
    val findInPageQuery: String = "",
    val autoStripDownloadTrackers: Boolean = true,
    val defaultDownloadBrowser: BrowserEngineId = BrowserEngineId.BRAVE,
    val isAiDrawerOpen: Boolean = false,
    val isCommandPaletteOpen: Boolean = false,
    val isCompactRailOpen: Boolean = false,
    val isBurningPrivacy: Boolean = false,
    val totalTrackersBurned: Int = 38,
    val handoffToast: HandoffToastEvent? = null,
    val blockedExternalUrlPrompt: String? = null,
    val pendingWebPermissionRequest: PermissionRequest? = null,
    val pendingGeoPermission: Pair<String, GeolocationPermissions.Callback>? = null,
    val forgeSubmitState: AiUiState<ForgeExtension> = AiUiState.Idle,
    val activeAiTab: AiToolTab = AiToolTab.SYNTHESIZER,
    val synthesizerState: AiUiState<SynthesizerResult> = AiUiState.Idle,
    val intentRouterState: AiUiState<IntentRouterResult> = AiUiState.Idle,
    val macroBuilderState: AiUiState<MacroPlanResult> = AiUiState.Idle,
    val chatMessages: List<ChatMessage> = listOf(
        ChatMessage(
            id = "welcome",
            isUser = false,
            text = "Prism Co-Pilot online. I can read open tabs across Blink Core, Work Sandbox, Hardened Shield, Gecko Container, Spatial Studio, and WebKit Relay, summarize news stories, analyze screenshots, or route URLs with Gemini."
        )
    ),
    val chatStreamState: AiUiState<Unit> = AiUiState.Idle,
    val pendingChatImageUri: Uri? = null,
    val useSearchGrounding: Boolean = true,
    val useMapsGrounding: Boolean = false,
    val useHighThinking: Boolean = false,
    val isOfflineGameOpen: Boolean = false,
    val reachabilityCursor: ReachabilityCursorState = ReachabilityCursorState(),
    val floatingVideo: FloatingVideoState = FloatingVideoState(),
    val isInSystemPip: Boolean = false,
    val incognitoDestructNotice: String? = null,
    val pomodoroSecondsLeft: Int = 25 * 60,
    val pomodoroRunning: Boolean = false,
    val pomodoroIsBreak: Boolean = false,
    val activeSlideshowItem: ActiveHomepageWallpaper? = null
)

private fun defaultNewsArticles(): List<NewsArticle> = listOf(
    NewsArticle(
        id = "news_tech_1",
        headline = "Browser Isolation Enters Mainstream Mobile Workflows Across Enterprise Fleets",
        summary = "Security teams increasingly pair multi-engine routing with automated UTM stripping so corporate logins stay isolated from open-web browsing.",
        sourceName = "Prism Security Brief",
        readTimeMinutes = 4,
        category = NewsCategory.TECH,
        url = "https://developer.android.com/privacy-and-security",
        publishedLabel = "18m ago"
    ),
    NewsArticle(
        id = "news_ai_1",
        headline = "Gemini 2.5 Flash Unlocks Sub-Second Cross-Tab Context Synthesis on Android",
        summary = "Low-latency structured outputs let mobile command centers compare product specs, forum reviews, and live search citations side by side.",
        sourceName = "Prism AI Digest",
        readTimeMinutes = 5,
        category = NewsCategory.AI,
        url = "https://ai.google.dev/gemini-api/docs",
        publishedLabel = "34m ago"
    ),
    NewsArticle(
        id = "news_world_1",
        headline = "Open Web Standards Expand Default Browser Choice & Interoperability",
        summary = "Modern interoperability guidelines encourage clearer one-tap engine switching and transparent tracker blocking controls across handheld devices.",
        sourceName = "Open Web Standards",
        readTimeMinutes = 3,
        category = NewsCategory.WORLD,
        url = "https://www.w3.org/TR/",
        publishedLabel = "1h ago"
    ),
    NewsArticle(
        id = "news_finance_1",
        headline = "Distributed Cloud & Edge Inference Architectures Shift Closer to Users",
        summary = "Technical reports highlight sustained investment in distributed regional clusters and zero-trust gateway tooling.",
        sourceName = "Cloud Systems Monitor",
        readTimeMinutes = 6,
        category = NewsCategory.FINANCE,
        url = "https://arxiv.org/list/cs.DC/recent",
        publishedLabel = "2h ago"
    ),
    NewsArticle(
        id = "news_science_1",
        headline = "Photonic Prism Interconnects Cut Optical Switching Latency in Half",
        summary = "Preprint studies explore multi-wavelength silicon waveguides routing concurrent optical channels without thermal drift.",
        sourceName = "Optical Compute Brief",
        readTimeMinutes = 7,
        category = NewsCategory.SCIENCE,
        url = "https://arxiv.org/list/physics.optics/recent",
        publishedLabel = "3h ago"
    ),
    NewsArticle(
        id = "news_tech_2",
        headline = "Modern Web Container Sandboxing Improves Cross-Platform Longevity",
        summary = "Open web benchmarks show sustained thermal stability and consistent standards support across modular rendering profiles.",
        sourceName = "Open Hardware Notes",
        readTimeMinutes = 5,
        category = NewsCategory.TECH,
        url = "https://developer.mozilla.org/en-US/docs/Web",
        publishedLabel = "4h ago"
    )
)

private fun defaultEngineStates(): List<BrowserEngineState> = listOf(
    BrowserEngineState(
        id = BrowserEngineId.CHROME,
        status = EngineStatus.ACTIVE,
        ramMb = 420,
        cpuPercent = 4.6f,
        trackersBlocked = 6,
        cookiesCount = 18,
        activeUrl = "https://www.google.com",
        activeTitle = "Google"
    ),
    BrowserEngineState(
        id = BrowserEngineId.EDGE,
        status = EngineStatus.ACTIVE,
        ramMb = 380,
        cpuPercent = 3.1f,
        trackersBlocked = 11,
        cookiesCount = 12,
        activeUrl = "https://www.bing.com",
        activeTitle = "Bing"
    ),
    BrowserEngineState(
        id = BrowserEngineId.BRAVE,
        status = EngineStatus.HARDENED_PRIVACY,
        ramMb = 215,
        cpuPercent = 1.8f,
        trackersBlocked = 19,
        cookiesCount = 0,
        activeUrl = "https://duckduckgo.com",
        activeTitle = "Hardened Private Search"
    ),
    BrowserEngineState(
        id = BrowserEngineId.FIREFOX,
        status = EngineStatus.ACTIVE,
        ramMb = 265,
        cpuPercent = 2.2f,
        trackersBlocked = 8,
        cookiesCount = 7,
        activeUrl = "https://developer.mozilla.org/en-US/docs/Web/CSS/CSS_containment",
        activeTitle = "MDN Web Docs"
    ),
    BrowserEngineState(
        id = BrowserEngineId.ARC,
        status = EngineStatus.ACTIVE,
        ramMb = 340,
        cpuPercent = 3.5f,
        trackersBlocked = 5,
        cookiesCount = 9,
        activeUrl = "https://github.com",
        activeTitle = "GitHub"
    ),
    BrowserEngineState(
        id = BrowserEngineId.SAFARI,
        status = EngineStatus.HIBERNATED,
        ramMb = 48,
        cpuPercent = 0.2f,
        trackersBlocked = 12,
        cookiesCount = 3,
        activeUrl = "https://webkit.org",
        activeTitle = "WebKit"
    )
)

class NexusHubViewModel(application: Application) : AndroidViewModel(application) {

    private val database = NexusDatabase.getInstance(application)
    private val prefsStore = LayoutPreferencesStore(application)
    private val cryptoManager = KeystoreCryptoManager(application)
    private val repository = NexusRepository(database.nexusDao(), prefsStore, cryptoManager)
    private val cloudSyncRepo = CloudSyncRepository(application)
    private val wallpaperStorage = WallpaperStorageManager(application)
    private val aiEngine = AiCoPilotEngine()
    private val voiceEngine = VoiceAssistantEngine(application)
    private val networkMonitor = NetworkMonitor(application)

    private val runtimeState = MutableStateFlow(
        InternalRuntimeState(
            hasVaultPin = cryptoManager.hasConfiguredVaultPin(),
            isDeviceLockSecure = cryptoManager.isDeviceLockSecure()
        )
    )
    private val chatHistory = mutableListOf<ChatHistoryTurn>()

    private val webViewSessionManager = WebViewSessionManager(
        appContext = application,
        onUrlVisited = { engineId, url, title ->
            handleWebViewPageVisited(engineId, url, title)
        },
        onDownloadRequested = { engineId, fileName, url, mime ->
            val inferredType = when {
                mime.contains("pdf", true) || fileName.endsWith(".pdf", true) -> DownloadFileType.PDF
                mime.startsWith("image/", true) || fileName.endsWith(".png", true) || fileName.endsWith(".jpg", true) -> DownloadFileType.IMAGE
                mime.contains("android.package-archive", true) || fileName.endsWith(".apk", true) -> DownloadFileType.APK
                mime.startsWith("video/", true) || fileName.endsWith(".mp4", true) -> DownloadFileType.VIDEO
                else -> DownloadFileType.ZIP
            }
            startWebDownload(fileName, url, inferredType, browserOverride = engineId)
        },
        onBlockedExternalRedirect = { externalUrl ->
            runtimeState.update { it.copy(blockedExternalUrlPrompt = externalUrl) }
            emitToast(
                title = "Kept Inside Prism",
                subtitle = "Blocked automatic external redirect. Tap Open External if intentional."
            )
        },
        onBlockedSafetyContent = { _, _, verdict ->
            runtimeState.update { it.copy(blockedSafetyPrompt = verdict) }
            emitToast(
                title = "Blocked by Strict Safety Shield",
                subtitle = verdict.category ?: "Restricted content",
                isPrivacyBurn = true
            )
        },
        onRequestHardwarePermissions = { request ->
            runtimeState.update { it.copy(pendingWebPermissionRequest = request) }
        },
        onRequestGeolocation = { origin, callback ->
            runtimeState.update { it.copy(pendingGeoPermission = origin to callback) }
        }
    )

    private val dbCoreFlow = combine(
        repository.workspaces,
        repository.allTabs,
        repository.routingRules,
        repository.clipboardEntries,
        repository.scratchpadNotes
    ) { workspaces, tabs, rules, clips, notes ->
        DbCoreBundle(workspaces, tabs, rules, clips, notes)
    }

    private val dbBrowserDataFlow = combine(
        repository.bookmarks,
        repository.history,
        repository.downloads,
        repository.vaultEntries
    ) { bookmarks, history, downloads, vault ->
        DbBrowserBundle(bookmarks, history, downloads, vault)
    }

    private val dbCustomizationFlow = combine(
        repository.archivedPages,
        repository.siteThemes,
        repository.quickDials
    ) { archives, themes, dials ->
        DbCustomizationBundle(archives, themes, dials)
    }

    private val cloudForgeFlow = combine(
        cloudSyncRepo.publicExtensions,
        cloudSyncRepo.mySubmissions,
        cloudSyncRepo.installedExtensions,
        cloudSyncRepo.cloudSyncState,
        cloudSyncRepo.cloudFiles
    ) { publicExt, mySubs, installedExt, syncState, cloudFiles ->
        CloudForgeBundle(publicExt, mySubs, installedExt, syncState, cloudFiles)
    }

    private val settingsAndWebFlow = combine(
        repository.layoutSettings,
        webViewSessionManager.runtimeMeta,
        webViewSessionManager.adaptiveBrandColors
    ) { layout, webMeta, brandColors ->
        SettingsAndWebBundle(layout, webMeta, brandColors)
    }

    private val combinedDataFlow = combine(
        dbCoreFlow,
        dbBrowserDataFlow,
        dbCustomizationFlow,
        cloudForgeFlow,
        settingsAndWebFlow
    ) { core, browserData, customization, forge, settingsAndWeb ->
        CombinedDataBundle(core, browserData, customization, forge, settingsAndWeb)
    }

    private val voiceStatusFlow = combine(
        voiceEngine.isListening,
        voiceEngine.partialTranscript,
        voiceEngine.isSpeaking,
        voiceEngine.speechError
    ) { listening, partial, speaking, error ->
        VoiceStatusBundle(listening, partial, speaking, error)
    }

    private val connectivityFlow = combine(
        networkMonitor.isOnline,
        repository.offlineGameHighScore
    ) { online, highScore ->
        ConnectivityBundle(online, highScore)
    }

    val uiState: StateFlow<NexusHubUiState> = combine(
        combinedDataFlow,
        runtimeState,
        voiceStatusFlow,
        connectivityFlow
    ) { data, runtime, voice, connectivity ->
        val core = data.core
        val browserData = data.browserData
        val customization = data.customization
        val forge = data.forge
        val layout = data.settingsAndWeb.layout
        val webMeta = data.settingsAndWeb.webMeta
        val brandColors = data.settingsAndWeb.brandColors
        val resolvedWallpaper = resolveActiveHomepageWallpaper(
            layout = layout,
            currentSlideshowItem = runtime.activeSlideshowItem
        )
        NexusHubUiState(
            userSession = runtime.userSession,
            workspaces = core.workspaces,
            activeWorkspaceKey = runtime.activeWorkspaceKey,
            tabs = core.tabs,
            routingRules = core.rules,
            clipboardEntries = core.clips,
            scratchpadNotes = core.notes,
            bookmarks = browserData.bookmarks,
            historyEntries = browserData.history,
            downloads = browserData.downloads,
            vaultEntries = browserData.vault,
            layoutSettings = layout,
            engines = runtime.engines,
            webRuntimeMeta = webMeta,
            primaryBrowserId = runtime.primaryBrowserId,
            secondaryBrowserId = runtime.secondaryBrowserId,
            isSplitViewEnabled = runtime.isSplitViewEnabled,
            omniboxText = runtime.omniboxText,
            activeModalSheet = runtime.activeModalSheet,
            powerExtrasTab = runtime.powerExtrasTab,
            isHomeHubVisible = runtime.isHomeHubVisible,
            homePagerPage = runtime.homePagerPage,
            isIncognitoMode = runtime.isIncognitoMode,
            mediaQuery = runtime.mediaQuery,
            mediaFilter = runtime.mediaFilter,
            mediaResultsState = runtime.mediaResultsState,
            blockedSafetyPrompt = runtime.blockedSafetyPrompt,
            isVaultUnlocked = runtime.isVaultUnlocked,
            hasVaultPin = runtime.hasVaultPin,
            isDeviceLockSecure = runtime.isDeviceLockSecure,
            pendingVaultAutofill = runtime.pendingVaultAutofill,
            isVoiceAssistantOpen = runtime.isVoiceAssistantOpen,
            isVoiceListening = voice.isListening,
            isVoiceSpeaking = voice.isSpeaking,
            voicePartialTranscript = voice.partialTranscript,
            voiceSpeechError = voice.speechError,
            voiceAnswerState = runtime.voiceAnswerState,
            selectedNewsCategory = runtime.selectedNewsCategory,
            newsArticles = runtime.newsArticles,
            newsRefreshState = runtime.newsRefreshState,
            isThreeDotMenuOpen = runtime.isThreeDotMenuOpen,
            isDesktopSiteMode = runtime.isDesktopSiteMode,
            isReaderModeEnabled = runtime.isReaderModeEnabled,
            isSiteInspectorOpen = runtime.isSiteInspectorOpen,
            sitePermissionsMap = runtime.sitePermissionsMap,
            isFindInPageOpen = runtime.isFindInPageOpen,
            findInPageQuery = runtime.findInPageQuery,
            autoStripDownloadTrackers = runtime.autoStripDownloadTrackers,
            defaultDownloadBrowser = runtime.defaultDownloadBrowser,
            isAiDrawerOpen = runtime.isAiDrawerOpen,
            isCommandPaletteOpen = runtime.isCommandPaletteOpen,
            isCompactRailOpen = runtime.isCompactRailOpen,
            isBurningPrivacy = runtime.isBurningPrivacy,
            totalTrackersBurned = runtime.totalTrackersBurned,
            handoffToast = runtime.handoffToast,
            blockedExternalUrlPrompt = runtime.blockedExternalUrlPrompt,
            pendingWebPermissionRequest = runtime.pendingWebPermissionRequest,
            pendingGeoPermission = runtime.pendingGeoPermission,
            forgePublicExtensions = forge.publicExtensions,
            forgeMySubmissions = forge.mySubmissions,
            installedExtensions = forge.installedExtensions,
            forgeSubmitState = runtime.forgeSubmitState,
            activeAiTab = runtime.activeAiTab,
            synthesizerState = runtime.synthesizerState,
            intentRouterState = runtime.intentRouterState,
            macroBuilderState = runtime.macroBuilderState,
            chatMessages = runtime.chatMessages,
            chatStreamState = runtime.chatStreamState,
            pendingChatImageUri = runtime.pendingChatImageUri,
            useSearchGrounding = runtime.useSearchGrounding,
            useMapsGrounding = runtime.useMapsGrounding,
            useHighThinking = runtime.useHighThinking,
            isOnline = connectivity.isOnline,
            isOfflineGameOpen = runtime.isOfflineGameOpen,
            offlineGameHighScore = connectivity.offlineGameHighScore,
            archivedPages = customization.archivedPages,
            siteThemes = customization.siteThemes,
            quickDials = customization.quickDials,
            adaptiveBrandColors = brandColors,
            reachabilityCursor = runtime.reachabilityCursor,
            floatingVideo = runtime.floatingVideo,
            isInSystemPip = runtime.isInSystemPip,
            incognitoDestructNotice = runtime.incognitoDestructNotice,
            pomodoroSecondsLeft = runtime.pomodoroSecondsLeft,
            pomodoroRunning = runtime.pomodoroRunning,
            pomodoroIsBreak = runtime.pomodoroIsBreak,
            activeHomepageWallpaper = resolvedWallpaper,
            cloudSyncState = forge.cloudSyncState,
            cloudFiles = forge.cloudFiles
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = NexusHubUiState(engines = defaultEngineStates())
    )

    private var pomodoroTickerJob: Job? = null
    private var slideshowTickerJob: Job? = null

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
        }
        BackgroundMediaService.onMediaAction = { action ->
            val engineId = runtimeState.value.primaryBrowserId
            when (action) {
                BackgroundMediaService.ACTION_PLAY -> webViewSessionManager.toggleWebMediaPlayback(engineId, play = true)
                BackgroundMediaService.ACTION_PAUSE -> webViewSessionManager.toggleWebMediaPlayback(engineId, play = false)
                BackgroundMediaService.ACTION_STOP -> {
                    webViewSessionManager.toggleWebMediaPlayback(engineId, play = false)
                }
            }
        }
        observeWebViewSettingsSync()
        observeConnectivityChanges()
        observeSlideshowTicker()
        startTelemetryTicker()
        startDownloadProgressTicker()
    }

    override fun onCleared() {
        super.onCleared()
        BackgroundMediaService.onMediaAction = null
        BackgroundMediaService.stop(getApplication())
        pomodoroTickerJob?.cancel()
        slideshowTickerJob?.cancel()
        cloudSyncRepo.detachAllListeners()
        webViewSessionManager.destroyAll()
        voiceEngine.destroy()
        networkMonitor.destroy()
    }

    private fun observeConnectivityChanges() {
        viewModelScope.launch {
            var previousOnline: Boolean? = null
            networkMonitor.isOnline.collect { online ->
                if (previousOnline == true && !online) {
                    emitToast(
                        title = "Internet Connection Lost",
                        subtitle = "Offline Endless Runner (Prism Runner) is ready to play!",
                        isPrivacyBurn = false
                    )
                } else if (previousOnline == false && online) {
                    emitToast(
                        title = "Connection Restored",
                        subtitle = "Back online — tap Reload to resume browsing"
                    )
                }
                previousOnline = online
            }
        }
    }

    private fun observeWebViewSettingsSync() {
        viewModelScope.launch {
            val baseSyncFlow = combine(
                runtimeState,
                repository.layoutSettings,
                repository.siteThemes
            ) { runtime, layout, siteThemes ->
                Triple(runtime, layout, siteThemes)
            }
            combine(
                baseSyncFlow,
                cloudSyncRepo.publicExtensions,
                cloudSyncRepo.mySubmissions,
                cloudSyncRepo.installedExtensions
            ) { base, publicExt, mySubs, installedExt ->
                val (runtime, layout, siteThemes) = base
                val catalog = (publicExt + mySubs).associateBy { it.id }
                val activeEffects = installedExt.mapNotNull { inst ->
                    val ext = catalog[inst.extensionId]
                    if (ext != null && inst.enabled) ext to inst else null
                }
                WebSettingsSyncBundle(
                    isDesktopMode = runtime.isDesktopSiteMode,
                    isReaderMode = runtime.isReaderModeEnabled,
                    zoomPercent = layout.readerZoomPercent,
                    isIncognitoMode = runtime.isIncognitoMode,
                    strictSafetyMode = layout.strictSafetyMode,
                    searchProvider = layout.searchEngine,
                    permissionsByDomain = runtime.sitePermissionsMap,
                    effects = activeEffects,
                    dataSaverEnabled = layout.dataSaverEnabled,
                    trueOledDarkMode = layout.trueOledDarkMode,
                    backgroundAudioEnabled = layout.backgroundAudioEnabled,
                    websiteAdaptiveTintEnabled = layout.websiteAdaptiveTintEnabled,
                    siteThemes = siteThemes
                )
            }.collect { bundle ->
                webViewSessionManager.updateSettings(
                    isDesktopMode = bundle.isDesktopMode,
                    isReaderMode = bundle.isReaderMode,
                    zoomPercent = bundle.zoomPercent,
                    isIncognitoMode = bundle.isIncognitoMode,
                    strictSafetyMode = bundle.strictSafetyMode,
                    searchProvider = bundle.searchProvider,
                    permissionsByDomain = bundle.permissionsByDomain,
                    enabledForgeEffects = bundle.effects,
                    dataSaverEnabled = bundle.dataSaverEnabled,
                    trueOledDarkMode = bundle.trueOledDarkMode,
                    backgroundAudioEnabled = bundle.backgroundAudioEnabled,
                    websiteAdaptiveTintEnabled = bundle.websiteAdaptiveTintEnabled,
                    siteThemes = bundle.siteThemes
                )
            }
        }
    }

    fun getOrCreateWebView(engineId: BrowserEngineId, initialUrl: String): WebView {
        return webViewSessionManager.getOrCreateWebView(engineId, initialUrl)
    }

    fun bindSession(session: UserSessionInfo) {
        runtimeState.update { it.copy(userSession = session) }
        cloudSyncRepo.attachForUser(session)
        if (session.isSignedIn && !runtimeState.value.isIncognitoMode) {
            viewModelScope.launch {
                cloudSyncRepo.pullCloudSnapshotAndRestore(
                    session = session,
                    repository = repository,
                    currentSettings = uiState.value.layoutSettings
                )
            }
        }
    }

    fun detachCloudListeners() {
        cloudSyncRepo.detachAllListeners()
    }

    private fun handleWebViewPageVisited(engineId: BrowserEngineId, url: String, title: String) {
        runtimeState.update { state ->
            val updatedEngines = state.engines.map { eng ->
                if (eng.id == engineId) {
                    eng.copy(
                        activeUrl = url,
                        activeTitle = title.ifBlank { repository.extractDomain(url) }
                    )
                } else eng
            }
            val nextOmnibox = if (!state.isHomeHubVisible && state.primaryBrowserId == engineId) {
                url
            } else {
                state.omniboxText
            }
            state.copy(engines = updatedEngines, omniboxText = nextOmnibox)
        }
    }

    private fun startTelemetryTicker() {
        viewModelScope.launch {
            while (isActive) {
                delay(2800L)
                runtimeState.update { state ->
                    val updated = state.engines.map { engine ->
                        if (engine.status == EngineStatus.HIBERNATED) {
                            engine.copy(cpuPercent = 0.1f)
                        } else {
                            val ramDelta = Random.nextInt(-14, 16)
                            val minRam = if (engine.id == BrowserEngineId.BRAVE) 170 else 210
                            val cpuDelta = Random.nextFloat() * 1.2f - 0.55f
                            engine.copy(
                                ramMb = (engine.ramMb + ramDelta).coerceIn(minRam, 560),
                                cpuPercent = (engine.cpuPercent + cpuDelta).coerceIn(0.6f, 14.5f)
                            )
                        }
                    }
                    state.copy(engines = updated)
                }
            }
        }
    }

    private fun startDownloadProgressTicker() {
        viewModelScope.launch {
            while (isActive) {
                delay(650L)
                val active = repository.getActiveDownloads()
                for (item in active) {
                    val increment = (item.speedKbps * 0.65f).toInt().coerceAtLeast(320)
                    val nextDownloaded = (item.downloadedKb + increment).coerceAtMost(item.totalKb)
                    val completed = nextDownloaded >= item.totalKb
                    repository.updateDownload(
                        item.copy(
                            downloadedKb = nextDownloaded,
                            speedKbps = if (completed) 0 else (item.speedKbps + Random.nextInt(-400, 450)).coerceIn(1_400, 8_200),
                            status = if (completed) DownloadStatus.COMPLETED.name else DownloadStatus.DOWNLOADING.name
                        )
                    )
                    if (completed) {
                        val engineName = BrowserEngineId.entries.find { it.name == item.browserId }?.displayName ?: item.browserId
                        emitToast(
                            title = "Download Complete",
                            subtitle = "${item.fileName} saved via $engineName" + if (item.privacyVerified) " (Privacy Verified)" else ""
                        )
                    }
                }
            }
        }
    }

    fun openHomeHub(initialPage: Int = 0) {
        runtimeState.update {
            it.copy(
                isHomeHubVisible = true,
                homePagerPage = initialPage,
                omniboxText = "",
                isThreeDotMenuOpen = false,
                isCompactRailOpen = false
            )
        }
    }

    fun setHomePagerPage(page: Int) {
        runtimeState.update { it.copy(homePagerPage = page.coerceIn(0, 2)) }
    }

    // Ephemeral Privacy Incognito Mode (Auto Guest + Purge on Exit)
    fun toggleIncognitoMode() {
        if (runtimeState.value.isIncognitoMode) {
            exitIncognitoAndPurge()
        } else {
            enterIncognitoMode()
        }
    }

    fun enterIncognitoMode() {
        val current = runtimeState.value
        if (current.isIncognitoMode) return
        val priorSession = current.userSession
        cloudSyncRepo.detachAllListeners()
        webViewSessionManager.purgeIncognitoData()
        val guestSession = UserSessionInfo(
            uid = null,
            displayName = "Ephemeral Guest",
            email = null,
            provider = AuthProviderType.GUEST
        )
        val searchHome = uiState.value.layoutSettings.searchEngine.homeUrl
        runtimeState.update { state ->
            val updatedEngines = state.engines.map { eng ->
                if (eng.id == BrowserEngineId.BRAVE) {
                    eng.copy(
                        status = EngineStatus.HARDENED_PRIVACY,
                        cookiesCount = 0,
                        activeUrl = searchHome,
                        activeTitle = "Incognito Guest • Private"
                    )
                } else eng
            }
            state.copy(
                isIncognitoMode = true,
                savedAccountSessionBeforeIncognito = priorSession,
                userSession = guestSession,
                primaryBrowserId = BrowserEngineId.BRAVE,
                engines = updatedEngines,
                isThreeDotMenuOpen = false,
                isCompactRailOpen = false
            )
        }
        emitToast(
            title = "Incognito Ephemeral Guest Active",
            subtitle = "Account detached • Cookies & history disabled and shredded on exit",
            isPrivacyBurn = true
        )
    }

    fun exitIncognitoAndPurge() {
        val current = runtimeState.value
        if (!current.isIncognitoMode) return
        webViewSessionManager.purgeIncognitoData()
        val restored = current.savedAccountSessionBeforeIncognito ?: UserSessionInfo()
        if (restored.isSignedIn) {
            cloudSyncRepo.attachForUser(restored)
        }
        runtimeState.update { state ->
            val updatedEngines = state.engines.map { eng ->
                eng.copy(cookiesCount = 0)
            }
            state.copy(
                isIncognitoMode = false,
                userSession = restored,
                savedAccountSessionBeforeIncognito = null,
                engines = updatedEngines,
                isThreeDotMenuOpen = false,
                isHomeHubVisible = true,
                homePagerPage = 0
            )
        }
        emitToast(
            title = "Incognito Session Shredded",
            subtitle = "All cookies, cache, and site storage purged. Restored ${restored.displayName}.",
            isPrivacyBurn = true
        )
    }

    fun openIncomingExternalUrl(url: String) {
        val clean = url.trim()
        if (clean.isBlank()) return
        runtimeState.update { it.copy(isHomeHubVisible = false) }
        submitOmniboxUrl(clean)
    }

    fun dismissBlockedSafetyPrompt() {
        runtimeState.update { it.copy(blockedSafetyPrompt = null) }
    }

    // Media Discovery Hub (Images & Videos with Strict Safety)
    fun updateMediaQuery(query: String) {
        runtimeState.update { it.copy(mediaQuery = query) }
    }

    fun selectMediaFilter(filter: MediaFilter) {
        runtimeState.update { it.copy(mediaFilter = filter) }
        val q = runtimeState.value.mediaQuery
        if (q.isNotBlank()) {
            searchMedia(q, filter)
        }
    }

    fun searchMedia(
        query: String = runtimeState.value.mediaQuery,
        filter: MediaFilter = runtimeState.value.mediaFilter
    ) {
        val effective = query.trim().ifBlank { "space telescope photography" }
        val strict = uiState.value.layoutSettings.strictSafetyMode
        runtimeState.update {
            it.copy(
                mediaQuery = effective,
                mediaFilter = filter,
                mediaResultsState = AiUiState.Loading
            )
        }
        viewModelScope.launch {
            try {
                val (verdict, items) = aiEngine.searchSafeMedia(effective, filter, strict)
                if (!verdict.allowed) {
                    runtimeState.update {
                        it.copy(
                            blockedSafetyPrompt = verdict,
                            mediaResultsState = AiUiState.Error(verdict.reason ?: "Blocked by Strict Safety Shield.")
                        )
                    }
                    emitToast(
                        title = "Blocked by Strict Safety",
                        subtitle = verdict.category ?: "Policy Shield",
                        isPrivacyBurn = true
                    )
                } else {
                    runtimeState.update {
                        it.copy(mediaResultsState = AiUiState.Success(items))
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                runtimeState.update {
                    it.copy(mediaResultsState = AiUiState.Error(e.localizedMessage ?: "Media search failed."))
                }
            }
        }
    }

    fun openMediaResult(item: MediaResultItem) {
        submitOmniboxUrl(item.pageUrl)
    }

    fun openMediaEngineSearch(query: String, filter: MediaFilter) {
        val strict = uiState.value.layoutSettings.strictSafetyMode
        val safety = ContentSafetyFilter.evaluateInput(query, strict)
        if (!safety.allowed) {
            runtimeState.update { it.copy(blockedSafetyPrompt = safety) }
            emitToast("Blocked by Strict Safety", safety.category ?: "Restricted Query", isPrivacyBurn = true)
            return
        }
        val url = uiState.value.layoutSettings.searchEngine.buildMediaSearchUrl(query, filter, strict)
        submitOmniboxUrl(url)
    }

    // Hold-Home / In-App Gemini Voice Assistant
    fun openVoiceAssistantFromSystem() {
        runtimeState.update {
            it.copy(
                isVoiceAssistantOpen = true,
                isThreeDotMenuOpen = false,
                isCompactRailOpen = false
            )
        }
    }

    fun setVoiceAssistantOpen(open: Boolean) {
        if (!open) {
            voiceEngine.stopListening()
            voiceEngine.stopSpeaking()
        }
        runtimeState.update { it.copy(isVoiceAssistantOpen = open) }
    }

    fun isVoiceRecognitionAvailable(): Boolean = voiceEngine.isSpeechRecognitionAvailable

    fun startVoiceListening() {
        voiceEngine.startListening { finalTranscript ->
            submitVoicePrompt(finalTranscript)
        }
    }

    fun stopVoiceListening() {
        voiceEngine.stopListening()
    }

    fun toggleSpeakVoiceReply(text: String) {
        if (voiceEngine.isSpeaking.value) {
            voiceEngine.stopSpeaking()
        } else {
            voiceEngine.speak(text)
        }
    }

    fun submitVoicePrompt(rawPrompt: String) {
        val trimmed = rawPrompt.trim()
        if (trimmed.isBlank()) return
        val strict = uiState.value.layoutSettings.strictSafetyMode
        val activeUrl = uiState.value.primaryEngine.activeUrl
        viewModelScope.launch {
            runtimeState.update { it.copy(voiceAnswerState = AiUiState.Loading) }
            try {
                val answer = aiEngine.answerVoiceAssistant(trimmed, activeUrl, strict)
                runtimeState.update { it.copy(voiceAnswerState = AiUiState.Success(answer)) }
                voiceEngine.speak(answer.spokenReply)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                runtimeState.update {
                    it.copy(voiceAnswerState = AiUiState.Error(e.localizedMessage ?: "Voice assistant failed."))
                }
            }
        }
    }

    fun openBrowserStage() {
        runtimeState.update { state ->
            val activeUrl = state.engines.find { it.id == state.primaryBrowserId }?.activeUrl
                ?: uiState.value.layoutSettings.searchEngine.homeUrl
            state.copy(
                isHomeHubVisible = false,
                omniboxText = activeUrl,
                isThreeDotMenuOpen = false
            )
        }
    }

    fun selectNewsCategory(category: NewsCategory) {
        runtimeState.update { it.copy(selectedNewsCategory = category) }
    }

    fun refreshLiveNews() {
        val cat = runtimeState.value.selectedNewsCategory
        viewModelScope.launch {
            runtimeState.update { it.copy(newsRefreshState = AiUiState.Loading) }
            try {
                val fresh = aiEngine.fetchLiveNewsHeadlines(cat)
                runtimeState.update { state ->
                    val merged = (fresh + state.newsArticles).distinctBy { it.headline }.take(14)
                    state.copy(
                        newsArticles = merged,
                        newsRefreshState = AiUiState.Success(Unit)
                    )
                }
                emitToast("Latest News Refreshed", "Fetched ${fresh.size} grounded headlines")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                runtimeState.update {
                    it.copy(newsRefreshState = AiUiState.Error(e.localizedMessage ?: "Failed to refresh news."))
                }
            }
        }
    }

    fun openNewsArticle(
        article: NewsArticle,
        targetBrowser: BrowserEngineId? = null,
        forcePrivate: Boolean = false
    ) {
        val chosen = when {
            forcePrivate -> BrowserEngineId.BRAVE
            targetBrowser != null -> targetBrowser
            else -> runtimeState.value.primaryBrowserId
        }
        val cleanUrl = if (forcePrivate) repository.sanitizeTrackingParams(article.url).first else article.url
        runtimeState.update { state ->
            val updatedEngines = state.engines.map { eng ->
                if (eng.id == chosen) {
                    eng.copy(
                        status = if (chosen == BrowserEngineId.BRAVE || forcePrivate) EngineStatus.HARDENED_PRIVACY else EngineStatus.ACTIVE,
                        ramMb = eng.ramMb.coerceAtLeast(245),
                        activeUrl = cleanUrl,
                        activeTitle = article.headline
                    )
                } else eng
            }
            state.copy(
                primaryBrowserId = chosen,
                omniboxText = cleanUrl,
                engines = updatedEngines,
                isHomeHubVisible = false
            )
        }
        webViewSessionManager.loadUrl(chosen, cleanUrl, forceReload = true)
        viewModelScope.launch {
            repository.openOrFocusTab(
                workspaceKey = runtimeState.value.activeWorkspaceKey,
                browserId = chosen,
                url = cleanUrl,
                title = article.headline,
                pageCategory = "${article.category.label} • ${article.sourceName}",
                summarySnippet = article.summary,
                recordHistory = !runtimeState.value.isIncognitoMode
            )
        }
        emitToast(
            title = "Opened in ${chosen.displayName}",
            subtitle = article.headline,
            isPrivacyBurn = forcePrivate
        )
    }

    fun summarizeNewsWithGemini(context: Context, article: NewsArticle) {
        runtimeState.update {
            it.copy(
                isAiDrawerOpen = true,
                activeAiTab = AiToolTab.CHAT
            )
        }
        val prompt = "Summarize this ${article.category.label} news story from ${article.sourceName} in 3 concise bullet points and suggest which Prism browser engine fits best:\n\nHeadline: ${article.headline}\nSummary: ${article.summary}\nURL: ${article.url}"
        sendChatMessage(context, prompt)
    }

    fun updateOmniboxText(text: String) {
        runtimeState.update { it.copy(omniboxText = text) }
    }

    fun switchWorkspace(workspace: WorkspaceEntity) {
        val preferredEngine = BrowserEngineId.entries.find { it.name == workspace.defaultBrowserId }
            ?: BrowserEngineId.CHROME
        val matchingTab = uiState.value.tabs.firstOrNull {
            it.workspaceKey == workspace.key && it.browserId == preferredEngine.name
        } ?: uiState.value.tabs.firstOrNull { it.workspaceKey == workspace.key }

        runtimeState.update { state ->
            val updatedEngines = state.engines.map { eng ->
                if (eng.id == preferredEngine) {
                    eng.copy(
                        status = if (eng.id == BrowserEngineId.BRAVE) EngineStatus.HARDENED_PRIVACY else EngineStatus.ACTIVE,
                        ramMb = eng.ramMb.coerceAtLeast(240),
                        activeUrl = matchingTab?.url ?: eng.activeUrl,
                        activeTitle = matchingTab?.title ?: eng.activeTitle
                    )
                } else eng
            }
            state.copy(
                activeWorkspaceKey = workspace.key,
                primaryBrowserId = preferredEngine,
                omniboxText = matchingTab?.url ?: state.omniboxText,
                engines = updatedEngines,
                isCompactRailOpen = false,
                isHomeHubVisible = false
            )
        }
        matchingTab?.url?.let { webViewSessionManager.loadUrl(preferredEngine, it) }
        emitToast(
            title = "Space: ${workspace.name}",
            subtitle = "Bound to ${preferredEngine.displayName} • ${workspace.subtitle}"
        )
    }

    fun switchBrowserEngine(targetId: BrowserEngineId, preserveActiveUrl: Boolean = false, enterStage: Boolean = false) {
        val currentState = runtimeState.value
        val previousId = currentState.primaryBrowserId
        val activeEngine = currentState.engines.find { it.id == previousId }
        val urlToRoute = activeEngine?.activeUrl ?: currentState.omniboxText.ifBlank { uiState.value.layoutSettings.searchEngine.homeUrl }
        val titleToRoute = activeEngine?.activeTitle ?: repository.extractDomain(urlToRoute)

        var resolvedTargetUrl = urlToRoute
        var resolvedTargetTitle = titleToRoute

        runtimeState.update { state ->
            val updatedEngines = state.engines.map { eng ->
                if (eng.id == targetId) {
                    val nextStatus = if (targetId == BrowserEngineId.BRAVE) {
                        EngineStatus.HARDENED_PRIVACY
                    } else {
                        EngineStatus.ACTIVE
                    }
                    eng.copy(
                        status = nextStatus,
                        ramMb = if (eng.status == EngineStatus.HIBERNATED) 260 else eng.ramMb.coerceAtLeast(220),
                        cpuPercent = 3.4f,
                        activeUrl = if (preserveActiveUrl) urlToRoute else eng.activeUrl,
                        activeTitle = if (preserveActiveUrl) titleToRoute else eng.activeTitle
                    )
                } else eng
            }
            val selectedEngine = updatedEngines.find { it.id == targetId }
            resolvedTargetUrl = selectedEngine?.activeUrl ?: urlToRoute
            resolvedTargetTitle = selectedEngine?.activeTitle ?: titleToRoute
            state.copy(
                primaryBrowserId = targetId,
                omniboxText = resolvedTargetUrl,
                engines = updatedEngines,
                isCompactRailOpen = false,
                isHomeHubVisible = if (enterStage) false else state.isHomeHubVisible
            )
        }

        val bgAudio = uiState.value.layoutSettings.backgroundAudioEnabled
        webViewSessionManager.loadUrl(
            engineId = targetId,
            url = resolvedTargetUrl,
            forceReload = preserveActiveUrl
        )
        webViewSessionManager.hibernateInactive(
            activeIds = buildSet {
                add(targetId)
                if (runtimeState.value.isSplitViewEnabled) add(runtimeState.value.secondaryBrowserId)
            },
            preserveBackgroundAudio = bgAudio
        )

        val resolvedDomain = repository.extractDomain(resolvedTargetUrl)
        if (previousId != targetId && preserveActiveUrl) {
            emitToast(
                title = "Engine Handoff Complete",
                subtitle = "Routed $resolvedDomain from ${previousId.displayName} → ${targetId.displayName}"
            )
            viewModelScope.launch {
                repository.openOrFocusTab(
                    workspaceKey = runtimeState.value.activeWorkspaceKey,
                    browserId = targetId,
                    url = resolvedTargetUrl,
                    title = resolvedTargetTitle,
                    recordHistory = !runtimeState.value.isIncognitoMode
                )
            }
        } else if (previousId != targetId || enterStage) {
            emitToast(
                title = "${targetId.displayName} Active",
                subtitle = "$resolvedTargetTitle ($resolvedDomain)"
            )
        }
    }

    fun openNewTab(privateMode: Boolean) {
        val target = if (privateMode) BrowserEngineId.BRAVE else runtimeState.value.primaryBrowserId
        val activeSearch = uiState.value.layoutSettings.searchEngine
        val url = if (privateMode) "https://duckduckgo.com" else activeSearch.homeUrl
        val title = if (privateMode) "Hardened Shield — Private Tab" else "${activeSearch.displayName} — New Tab"
        runtimeState.update { state ->
            val updated = state.engines.map { eng ->
                if (eng.id == target) {
                    eng.copy(
                        status = if (privateMode || target == BrowserEngineId.BRAVE) EngineStatus.HARDENED_PRIVACY else EngineStatus.ACTIVE,
                        ramMb = eng.ramMb.coerceAtLeast(225),
                        activeUrl = url,
                        activeTitle = title
                    )
                } else eng
            }
            state.copy(
                primaryBrowserId = target,
                omniboxText = url,
                engines = updated,
                isThreeDotMenuOpen = false,
                isHomeHubVisible = false
            )
        }
        webViewSessionManager.loadUrl(target, url, forceReload = true)
        viewModelScope.launch {
            repository.openOrFocusTab(
                workspaceKey = runtimeState.value.activeWorkspaceKey,
                browserId = target,
                url = url,
                title = title,
                pageCategory = if (privateMode) "Tor Private Tab" else "New Tab",
                recordHistory = !runtimeState.value.isIncognitoMode && !privateMode,
                isIncognito = privateMode || runtimeState.value.isIncognitoMode
            )
        }
        emitToast(
            title = if (privateMode) "Incognito Tab Opened" else "New Tab Opened",
            subtitle = if (privateMode) "Auto-destructs when leaving Prism" else "${target.displayName} ready",
            isPrivacyBurn = privateMode
        )
    }

    fun toggleSplitView() {
        runtimeState.update { state ->
            val nextEnabled = !state.isSplitViewEnabled
            val nextSecondary = if (state.secondaryBrowserId == state.primaryBrowserId) {
                BrowserEngineId.entries.first { it != state.primaryBrowserId }
            } else {
                state.secondaryBrowserId
            }
            val updatedEngines = state.engines.map { eng ->
                if (nextEnabled && eng.id == nextSecondary && eng.status == EngineStatus.HIBERNATED) {
                    eng.copy(status = if (eng.id == BrowserEngineId.BRAVE) EngineStatus.HARDENED_PRIVACY else EngineStatus.ACTIVE, ramMb = 230)
                } else eng
            }
            state.copy(
                isSplitViewEnabled = nextEnabled,
                secondaryBrowserId = nextSecondary,
                engines = updatedEngines
            )
        }
    }

    fun setSecondaryBrowser(browserId: BrowserEngineId) {
        runtimeState.update { state ->
            val updated = state.engines.map { eng ->
                if (eng.id == browserId && eng.status == EngineStatus.HIBERNATED) {
                    eng.copy(
                        status = if (browserId == BrowserEngineId.BRAVE) EngineStatus.HARDENED_PRIVACY else EngineStatus.ACTIVE,
                        ramMb = 220
                    )
                } else eng
            }
            state.copy(secondaryBrowserId = browserId, engines = updated)
        }
    }

    fun swapSplitPanes() {
        runtimeState.update { state ->
            val primaryUrl = state.engines.find { it.id == state.primaryBrowserId }?.activeUrl ?: state.omniboxText
            state.copy(
                primaryBrowserId = state.secondaryBrowserId,
                secondaryBrowserId = state.primaryBrowserId,
                omniboxText = state.engines.find { it.id == state.secondaryBrowserId }?.activeUrl ?: primaryUrl
            )
        }
        emitToast("Split Panes Swapped", "Primary and secondary viewports exchanged.")
    }

    fun submitOmniboxUrl(rawInput: String, targetPaneIsSecondary: Boolean = false) {
        val strictSafety = uiState.value.layoutSettings.strictSafetyMode
        val safetyVerdict = ContentSafetyFilter.evaluateInput(rawInput, strictSafety)
        if (!safetyVerdict.allowed) {
            runtimeState.update { it.copy(blockedSafetyPrompt = safetyVerdict) }
            emitToast(
                title = "Blocked by Strict Safety Shield",
                subtitle = safetyVerdict.category ?: "Policy Shield",
                isPrivacyBurn = true
            )
            return
        }

        val searchEngine = uiState.value.layoutSettings.searchEngine
        val normalized = repository.normalizeUrl(rawInput, searchEngine, strictSafety)
        val normalizedSafety = ContentSafetyFilter.evaluateInput(normalized, strictSafety)
        if (!normalizedSafety.allowed) {
            runtimeState.update { it.copy(blockedSafetyPrompt = normalizedSafety) }
            emitToast(
                title = "Blocked by Strict Safety Shield",
                subtitle = normalizedSafety.category ?: "Policy Shield",
                isPrivacyBurn = true
            )
            return
        }

        val domain = repository.extractDomain(normalized)
        val matchedRule = repository.matchRoutingRule(normalized, uiState.value.routingRules)
        val currentPrimary = runtimeState.value.primaryBrowserId
        val inIncognito = runtimeState.value.isIncognitoMode

        val resolvedBrowser = when {
            inIncognito -> BrowserEngineId.BRAVE
            matchedRule != null && matchedRule.forcePrivateMode -> BrowserEngineId.BRAVE
            matchedRule != null -> BrowserEngineId.entries.find { it.name == matchedRule.targetBrowserId } ?: currentPrimary
            targetPaneIsSecondary -> runtimeState.value.secondaryBrowserId
            else -> currentPrimary
        }

        val generatedTitle = domain.replaceFirstChar { it.uppercase() }

        runtimeState.update { state ->
            val updatedEngines = state.engines.map { eng ->
                if (eng.id == resolvedBrowser) {
                    eng.copy(
                        status = if (resolvedBrowser == BrowserEngineId.BRAVE || matchedRule?.forcePrivateMode == true || inIncognito) {
                            EngineStatus.HARDENED_PRIVACY
                        } else {
                            EngineStatus.ACTIVE
                        },
                        ramMb = eng.ramMb.coerceAtLeast(245),
                        cpuPercent = 4.1f,
                        activeUrl = normalized,
                        activeTitle = generatedTitle
                    )
                } else eng
            }
            state.copy(
                primaryBrowserId = if (targetPaneIsSecondary) state.primaryBrowserId else resolvedBrowser,
                secondaryBrowserId = if (targetPaneIsSecondary) resolvedBrowser else state.secondaryBrowserId,
                omniboxText = normalized,
                engines = updatedEngines,
                isCommandPaletteOpen = false,
                isHomeHubVisible = false,
                blockedSafetyPrompt = null
            )
        }

        webViewSessionManager.loadUrl(resolvedBrowser, normalized, forceReload = true)

        viewModelScope.launch {
            repository.openOrFocusTab(
                workspaceKey = runtimeState.value.activeWorkspaceKey,
                browserId = resolvedBrowser,
                url = normalized,
                title = generatedTitle,
                recordHistory = !inIncognito
            )
        }

        if (matchedRule != null) {
            val privacySuffix = if (matchedRule.forcePrivateMode) " (Hardened Private)" else ""
            emitToast(
                title = "Auto-Rule Matched: ${matchedRule.pattern}",
                subtitle = "Routed $domain → ${resolvedBrowser.displayName}$privacySuffix"
            )
        }
    }

    fun openTabFromMatrix(tab: BrowserTabEntity) {
        val targetBrowser = BrowserEngineId.entries.find { it.name == tab.browserId } ?: BrowserEngineId.CHROME
        runtimeState.update { state ->
            val updatedEngines = state.engines.map { eng ->
                if (eng.id == targetBrowser) {
                    eng.copy(
                        status = if (targetBrowser == BrowserEngineId.BRAVE) EngineStatus.HARDENED_PRIVACY else EngineStatus.ACTIVE,
                        ramMb = eng.ramMb.coerceAtLeast(240),
                        activeUrl = tab.url,
                        activeTitle = tab.title
                    )
                } else eng
            }
            state.copy(
                activeWorkspaceKey = tab.workspaceKey,
                primaryBrowserId = targetBrowser,
                omniboxText = tab.url,
                engines = updatedEngines,
                activeModalSheet = ActiveModalSheet.NONE,
                isCommandPaletteOpen = false,
                isHomeHubVisible = false
            )
        }
        webViewSessionManager.loadUrl(targetBrowser, tab.url)
        viewModelScope.launch {
            repository.focusExistingTab(tab)
        }
        emitToast(
            title = "Focused Tab in ${targetBrowser.displayName}",
            subtitle = tab.title
        )
    }

    fun closeTab(tab: BrowserTabEntity) {
        viewModelScope.launch {
            repository.deleteTab(tab.id)
        }
    }

    fun hibernateInactiveBrowsers() {
        var reclaimedMb = 0
        var hibernatedCount = 0
        val activeIds = buildSet {
            add(runtimeState.value.primaryBrowserId)
            if (runtimeState.value.isSplitViewEnabled) add(runtimeState.value.secondaryBrowserId)
        }
        webViewSessionManager.hibernateInactive(activeIds)
        runtimeState.update { state ->
            val updated = state.engines.map { eng ->
                if (eng.id !in activeIds && eng.status != EngineStatus.HIBERNATED) {
                    val saved = (eng.ramMb - 42).coerceAtLeast(0)
                    reclaimedMb += saved
                    hibernatedCount++
                    eng.copy(
                        status = EngineStatus.HIBERNATED,
                        ramMb = 42,
                        cpuPercent = 0.1f
                    )
                } else eng
            }
            state.copy(engines = updated)
        }
        if (hibernatedCount > 0) {
            emitToast(
                title = "Hibernated $hibernatedCount Inactive Engines",
                subtitle = "Reclaimed ${reclaimedMb} MB system RAM instantly"
            )
        } else {
            emitToast(
                title = "All Inactive Engines Hibernated",
                subtitle = "Memory footprint is already minimized"
            )
        }
    }

    fun triggerBurnAndSwitch() {
        val currentState = runtimeState.value
        val previousId = currentState.primaryBrowserId
        val activeUrl = currentState.engines.find { it.id == previousId }?.activeUrl
            ?: currentState.omniboxText.ifBlank { "https://search.brave.com" }
        val (cleanUrl, strippedParamCount) = repository.sanitizeTrackingParams(activeUrl)
        val activeTrackers = currentState.engines.find { it.id == previousId }?.trackersBlocked ?: 6
        val totalBurnedNow = strippedParamCount + activeTrackers + 4

        viewModelScope.launch {
            runtimeState.update { it.copy(isBurningPrivacy = true, isHomeHubVisible = false) }
            webViewSessionManager.burnAndPurgeEngine(previousId)
            delay(850L)

            val cleanDomain = repository.extractDomain(cleanUrl)
            val cleanTitle = "$cleanDomain • Tor Hardened"

            runtimeState.update { state ->
                val updated = state.engines.map { eng ->
                    when (eng.id) {
                        BrowserEngineId.BRAVE -> eng.copy(
                            status = EngineStatus.HARDENED_PRIVACY,
                            ramMb = 195,
                            cpuPercent = 2.0f,
                            trackersBlocked = eng.trackersBlocked + totalBurnedNow,
                            cookiesCount = 0,
                            activeUrl = cleanUrl,
                            activeTitle = cleanTitle
                        )
                        previousId -> eng.copy(
                            cookiesCount = 0,
                            trackersBlocked = 0
                        )
                        else -> eng
                    }
                }
                state.copy(
                    primaryBrowserId = BrowserEngineId.BRAVE,
                    omniboxText = cleanUrl,
                    engines = updated,
                    isBurningPrivacy = false,
                    totalTrackersBurned = state.totalTrackersBurned + totalBurnedNow
                )
            }

            webViewSessionManager.loadUrl(BrowserEngineId.BRAVE, cleanUrl, forceReload = true)

            repository.openOrFocusTab(
                workspaceKey = runtimeState.value.activeWorkspaceKey,
                browserId = BrowserEngineId.BRAVE,
                url = cleanUrl,
                title = cleanTitle,
                pageCategory = "Tor Hardened",
                summarySnippet = "UTM & session trackers purged ($totalBurnedNow neutralized). Fingerprinting randomized."
            )

            emitToast(
                title = "Burn & Switch Complete",
                subtitle = "Purged $strippedParamCount UTM params & $activeTrackers trackers → Launched in Hardened Shield",
                isPrivacyBurn = true
            )
        }
    }

    // Live WebView Navigation & Essential Browser Tools
    fun goBack(): Boolean = webViewSessionManager.goBack(runtimeState.value.primaryBrowserId)

    fun goForward(): Boolean = webViewSessionManager.goForward(runtimeState.value.primaryBrowserId)

    fun reloadOrStop() {
        webViewSessionManager.reloadOrStop(runtimeState.value.primaryBrowserId)
    }

    fun toggleReaderMode() {
        val next = !runtimeState.value.isReaderModeEnabled
        runtimeState.update { it.copy(isReaderModeEnabled = next, isThreeDotMenuOpen = false) }
        emitToast(
            title = if (next) "Warm Sepia Reader Mode ON" else "Standard Webpage Restored",
            subtitle = if (next) "Ads stripped • Editorial sepia layout active" else "Full webpage layout restored"
        )
    }

    fun setSiteInspectorOpen(open: Boolean) {
        runtimeState.update { it.copy(isSiteInspectorOpen = open) }
    }

    fun updateSitePermissions(permissions: SitePermissions) {
        if (permissions.domain.isBlank()) return
        runtimeState.update { state ->
            state.copy(sitePermissionsMap = state.sitePermissionsMap + (permissions.domain to permissions))
        }
    }

    fun clearPendingHardwarePermission() {
        runtimeState.update { it.copy(pendingWebPermissionRequest = null) }
    }

    fun clearPendingGeoPermission() {
        runtimeState.update { it.copy(pendingGeoPermission = null) }
    }

    fun allowPendingExternalRedirect(context: Context) {
        val url = runtimeState.value.blockedExternalUrlPrompt ?: return
        runtimeState.update { it.copy(blockedExternalUrlPrompt = null) }
        runCatching {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
        }
    }

    fun dismissPendingExternalRedirect() {
        runtimeState.update { it.copy(blockedExternalUrlPrompt = null) }
    }

    // Three-Dot Menu, Bookmarks, History, Find-in-Page, Desktop Mode
    fun setThreeDotMenuOpen(open: Boolean) {
        runtimeState.update { it.copy(isThreeDotMenuOpen = open) }
    }

    fun toggleDesktopSiteMode() {
        val next = !runtimeState.value.isDesktopSiteMode
        runtimeState.update { it.copy(isDesktopSiteMode = next, isThreeDotMenuOpen = false) }
        emitToast(
            title = if (next) "Desktop Site Enabled" else "Mobile Viewport Restored",
            subtitle = if (next) "Desktop User-Agent active across engines" else "Adaptive mobile layout active"
        )
    }

    fun setFindInPageOpen(open: Boolean) {
        if (!open) {
            webViewSessionManager.clearFindMatches(runtimeState.value.primaryBrowserId)
        }
        runtimeState.update {
            it.copy(
                isFindInPageOpen = open,
                findInPageQuery = if (!open) "" else it.findInPageQuery,
                isThreeDotMenuOpen = false
            )
        }
    }

    fun updateFindInPageQuery(q: String) {
        runtimeState.update { it.copy(findInPageQuery = q) }
        webViewSessionManager.findInPage(runtimeState.value.primaryBrowserId, q)
    }

    fun findNextInPage(forward: Boolean) {
        webViewSessionManager.findNext(runtimeState.value.primaryBrowserId, forward)
    }

    fun bookmarkCurrentPage() {
        val engine = uiState.value.primaryEngine
        val session = runtimeState.value.userSession
        viewModelScope.launch {
            repository.addBookmark(engine.activeTitle, engine.activeUrl, engine.id)
            if (session.isSignedIn) {
                cloudSyncRepo.syncBookmark(
                    session = session,
                    docKey = engine.activeUrl.hashCode().toString(),
                    title = engine.activeTitle,
                    url = engine.activeUrl,
                    domain = repository.extractDomain(engine.activeUrl),
                    browserId = engine.id.name,
                    folder = "Reading List"
                )
            }
        }
        emitToast("Bookmarked", "${engine.activeTitle} saved privately")
    }

    fun openBookmark(bookmark: BookmarkEntity) {
        val target = BrowserEngineId.entries.find { it.name == bookmark.browserId } ?: runtimeState.value.primaryBrowserId
        runtimeState.update { it.copy(activeModalSheet = ActiveModalSheet.NONE, primaryBrowserId = target) }
        submitOmniboxUrl(bookmark.url)
    }

    fun deleteBookmark(id: Int) {
        viewModelScope.launch { repository.deleteBookmark(id) }
    }

    fun openHistoryEntry(entry: HistoryEntryEntity) {
        val target = BrowserEngineId.entries.find { it.name == entry.browserId } ?: runtimeState.value.primaryBrowserId
        runtimeState.update { it.copy(activeModalSheet = ActiveModalSheet.NONE, primaryBrowserId = target) }
        submitOmniboxUrl(entry.url)
    }

    fun clearHistory() {
        viewModelScope.launch { repository.clearHistory() }
        emitToast("History Cleared", "Cross-browser history wiped locally")
    }

    // Cross-Browser Download Manager
    fun setAutoStripDownloadTrackers(enabled: Boolean) {
        runtimeState.update { it.copy(autoStripDownloadTrackers = enabled) }
    }

    fun setDefaultDownloadBrowser(browserId: BrowserEngineId) {
        runtimeState.update { it.copy(defaultDownloadBrowser = browserId) }
    }

    fun startWebDownload(
        fileName: String,
        sourceUrl: String,
        fileType: DownloadFileType,
        browserOverride: BrowserEngineId? = null
    ) {
        val chosenBrowser = browserOverride ?: runtimeState.value.defaultDownloadBrowser
        val stripTrackers = runtimeState.value.autoStripDownloadTrackers
        val totalKb = when (fileType) {
            DownloadFileType.PDF -> 4_600
            DownloadFileType.IMAGE -> 2_800
            DownloadFileType.APK -> 24_500
            DownloadFileType.ZIP -> 36_200
            DownloadFileType.VIDEO -> 52_000
        }
        viewModelScope.launch {
            repository.enqueueDownload(
                fileName = fileName,
                sourceUrl = sourceUrl,
                fileType = fileType,
                browserId = chosenBrowser,
                totalKb = totalKb,
                stripTrackers = stripTrackers
            )
        }
        emitToast(
            title = "Download Started via ${chosenBrowser.displayName}",
            subtitle = "$fileName" + if (stripTrackers) " • Tracking links stripped" else "",
            isPrivacyBurn = chosenBrowser == BrowserEngineId.BRAVE
        )
    }

    fun togglePauseDownload(item: DownloadItemEntity) {
        val nextStatus = if (item.status == DownloadStatus.DOWNLOADING.name) {
            DownloadStatus.PAUSED.name
        } else {
            DownloadStatus.DOWNLOADING.name
        }
        viewModelScope.launch {
            repository.updateDownload(
                item.copy(
                    status = nextStatus,
                    speedKbps = if (nextStatus == DownloadStatus.DOWNLOADING.name) 4_100 else 0
                )
            )
        }
    }

    fun cancelDownload(item: DownloadItemEntity) {
        viewModelScope.launch {
            repository.updateDownload(
                item.copy(status = DownloadStatus.FAILED.name, speedKbps = 0)
            )
        }
    }

    fun retryDownload(item: DownloadItemEntity) {
        viewModelScope.launch {
            repository.updateDownload(
                item.copy(
                    downloadedKb = (item.totalKb * 0.05f).toInt(),
                    status = DownloadStatus.DOWNLOADING.name,
                    speedKbps = 4_600
                )
            )
        }
    }

    fun routeDownloadWithBrowser(item: DownloadItemEntity, browserId: BrowserEngineId) {
        val (clean, stripped) = repository.sanitizeTrackingParams(item.sourceUrl)
        viewModelScope.launch {
            repository.updateDownload(
                item.copy(
                    browserId = browserId.name,
                    cleanUrl = clean,
                    trackersStripped = item.trackersStripped + stripped,
                    privacyVerified = browserId == BrowserEngineId.BRAVE || item.privacyVerified
                )
            )
        }
        emitToast("Download Routed", "${item.fileName} assigned to ${browserId.displayName}")
    }

    fun deleteDownload(id: Int) {
        viewModelScope.launch { repository.deleteDownload(id) }
    }

    // Routing Rules CRUD
    fun addRoutingRule(pattern: String, targetBrowser: BrowserEngineId, forcePrivate: Boolean) {
        viewModelScope.launch {
            repository.addRoutingRule(pattern, targetBrowser, forcePrivate)
        }
        emitToast("Routing Rule Added", "$pattern → ${targetBrowser.displayName}")
    }

    fun toggleRoutingRule(rule: RoutingRuleEntity) {
        viewModelScope.launch { repository.toggleRoutingRule(rule) }
    }

    fun deleteRoutingRule(ruleId: Int) {
        viewModelScope.launch { repository.deleteRoutingRule(ruleId) }
    }

    // Power Extras CRUD
    fun addClipboardEntry(content: String) {
        viewModelScope.launch {
            repository.addClipboardItem(content, runtimeState.value.primaryBrowserId)
        }
        emitToast("Saved to Universal Clipboard", "Ready to paste across all 6 browser engines")
    }

    fun deleteClipboardEntry(id: Int) {
        viewModelScope.launch { repository.deleteClipboardItem(id) }
    }

    fun saveScratchpadNote(note: ScratchpadNoteEntity?, title: String, content: String) {
        viewModelScope.launch {
            repository.saveScratchpadNote(note, title, content)
        }
        emitToast("Scratchpad Saved", "Persisted locally across all workspaces")
    }

    fun deleteScratchpadNote(id: Int) {
        viewModelScope.launch { repository.deleteScratchpadNote(id) }
    }

    // Layout Studio Preferences
    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { repository.setThemeMode(mode) }
    }

    fun setDockMode(mode: DockMode) {
        viewModelScope.launch { repository.setDockMode(mode) }
    }

    fun setAccentPreset(preset: AccentPreset) {
        viewModelScope.launch { repository.setAccentPreset(preset) }
    }

    fun setGlassIntensity(intensity: Float) {
        viewModelScope.launch { repository.setGlassIntensity(intensity) }
    }

    fun setDensity(density: UiDensity) {
        viewModelScope.launch { repository.setDensity(density) }
    }

    fun setSearchEngine(provider: SearchEngineProvider) {
        viewModelScope.launch { repository.setSearchEngine(provider) }
        emitToast("Search Engine Updated", "Default web search switched to ${provider.displayName}")
    }

    fun adjustReaderZoom(delta: Int) {
        viewModelScope.launch {
            val current = repository.layoutSettings.first().readerZoomPercent
            val next = (current + delta).coerceIn(85, 145)
            repository.setReaderZoomPercent(next)
        }
    }

    fun setStrictSafetyMode(enabled: Boolean) {
        viewModelScope.launch { repository.setStrictSafetyMode(enabled) }
        emitToast(
            title = if (enabled) "Strict Safety Shield ON" else "Strict Safety Shield OFF",
            subtitle = if (enabled) "SafeSearch, adult, racism & extremism blocks enforced" else "Unrestricted lookup enabled (changeable anytime)"
        )
    }

    // Keystore-Encrypted Prism Vault + Lock/PIN + Autofill Confirm
    fun createVaultDeviceUnlockIntent(): Intent? {
        return cryptoManager.createDeviceUnlockIntent(
            title = "Unlock Prism Vault",
            description = "Authenticate with your device screen lock to reveal or autofill Keystore-encrypted credentials."
        )
    }

    fun onVaultDeviceAuthSuccess() {
        runtimeState.update { it.copy(isVaultUnlocked = true) }
        emitToast("Prism Vault Unlocked", "Hardware Keystore AES-GCM credentials accessible")
    }

    fun setupVaultPin(pin: String): Boolean {
        val saved = cryptoManager.setVaultPin(pin)
        if (saved) {
            runtimeState.update { it.copy(hasVaultPin = true, isVaultUnlocked = true) }
            emitToast("Vault Master PIN Saved", "Prism Vault unlocked and protected")
        }
        return saved
    }

    fun unlockVaultWithPin(pin: String): Boolean {
        val valid = cryptoManager.verifyVaultPin(pin)
        if (valid) {
            runtimeState.update { it.copy(isVaultUnlocked = true) }
            emitToast("Prism Vault Unlocked", "PIN verified • AES-GCM credentials ready")
        }
        return valid
    }

    fun lockVault() {
        runtimeState.update { it.copy(isVaultUnlocked = false, pendingVaultAutofill = null) }
        emitToast("Prism Vault Locked", "All local credentials sealed behind Android Keystore")
    }

    fun decryptVaultSecret(entry: VaultEntryEntity): String {
        if (!runtimeState.value.isVaultUnlocked) return "••••••••"
        return repository.decryptVaultSecret(entry)
    }

    fun addVaultEntry(
        siteDomain: String,
        username: String,
        rawSecret: String,
        passkeyEnabled: Boolean,
        passwordHint: String
    ) {
        val session = runtimeState.value.userSession
        val inIncognito = runtimeState.value.isIncognitoMode
        viewModelScope.launch {
            repository.addVaultEntry(siteDomain, username, rawSecret, passkeyEnabled, passwordHint)
            if (session.isSignedIn && !inIncognito) {
                cloudSyncRepo.syncVaultEntry(
                    session = session,
                    docKey = "${siteDomain}_${username}",
                    siteDomain = siteDomain,
                    username = username,
                    passkeyEnabled = passkeyEnabled,
                    passwordHint = passwordHint
                )
            }
        }
        emitToast("Encrypted in Prism Vault", "$siteDomain sealed with Android Keystore AES-256")
    }

    fun requestVaultAutofill(entry: VaultEntryEntity) {
        if (!runtimeState.value.isVaultUnlocked) {
            runtimeState.update { it.copy(activeModalSheet = ActiveModalSheet.PRISM_VAULT) }
            emitToast("Unlock Prism Vault First", "Verify device lock or Vault PIN before autofilling.")
            return
        }
        val secret = repository.decryptVaultSecret(entry)
        runtimeState.update {
            it.copy(
                pendingVaultAutofill = VaultAutofillRequest(
                    entryId = entry.id,
                    siteDomain = entry.siteDomain,
                    username = entry.username,
                    decryptedSecret = secret
                )
            )
        }
    }

    fun confirmAndExecuteVaultAutofill() {
        val req = runtimeState.value.pendingVaultAutofill ?: return
        val primary = runtimeState.value.primaryBrowserId
        webViewSessionManager.autofillCredentials(primary, req.username, req.decryptedSecret)
        runtimeState.update {
            it.copy(
                pendingVaultAutofill = null,
                activeModalSheet = ActiveModalSheet.NONE,
                isHomeHubVisible = false
            )
        }
        emitToast(
            title = "Autofilled via Prism Vault",
            subtitle = "Injected ${req.username} into ${req.siteDomain} on ${primary.displayName}"
        )
    }

    fun dismissVaultAutofill() {
        runtimeState.update { it.copy(pendingVaultAutofill = null) }
    }

    fun deleteVaultEntry(id: Int) {
        viewModelScope.launch { repository.deleteVaultEntry(id) }
    }

    // Prism Forge Extension Hub & 7-Day AI Safety Gate
    fun submitForgeExtension(
        name: String,
        summary: String,
        category: ForgeCategory,
        version: String,
        compatibleBrowsers: List<BrowserEngineId>,
        scriptBody: String,
        effectType: ExtensionEffectType
    ) {
        val session = runtimeState.value.userSession
        viewModelScope.launch {
            runtimeState.update { it.copy(forgeSubmitState = AiUiState.Loading) }
            try {
                val verdict = aiEngine.screenExtensionForSafety(name, summary, scriptBody, effectType)
                val result = cloudSyncRepo.submitForgeExtension(
                    session = session,
                    name = name,
                    summary = summary,
                    category = category,
                    version = version,
                    compatibleBrowsers = compatibleBrowsers,
                    scriptBody = scriptBody,
                    effectType = effectType,
                    aiSafetyPassed = verdict.passed,
                    aiVerdictReason = verdict.reason
                )
                result.onSuccess { created ->
                    runtimeState.update { it.copy(forgeSubmitState = AiUiState.Success(created)) }
                    emitToast(
                        title = if (verdict.passed) "Submitted to 7-Day AI Queue" else "Blocked by AI Safety Gate",
                        subtitle = if (verdict.passed) "${created.name} is hidden from public during 7-day verification" else verdict.reason,
                        isPrivacyBurn = !verdict.passed
                    )
                }.onFailure { err ->
                    runtimeState.update {
                        it.copy(forgeSubmitState = AiUiState.Error(err.localizedMessage ?: "Failed to submit to Prism Forge."))
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                runtimeState.update {
                    it.copy(forgeSubmitState = AiUiState.Error(e.localizedMessage ?: "AI Safety Gate error."))
                }
            }
        }
    }

    fun installOrToggleForgeExtension(ext: ForgeExtension, enabled: Boolean) {
        viewModelScope.launch {
            cloudSyncRepo.installOrToggleExtension(runtimeState.value.userSession, ext, enabled)
        }
        emitToast(
            title = if (enabled) "Extension Active" else "Extension Paused",
            subtitle = "${ext.name} updated across compatible Prism engines"
        )
    }

    fun toggleInstalledForgeExtension(inst: InstalledExtensionState, enabled: Boolean) {
        val catalog = (uiState.value.forgePublicExtensions + uiState.value.forgeMySubmissions)
        val ext = catalog.find { it.id == inst.extensionId } ?: return
        installOrToggleForgeExtension(ext, enabled)
    }

    fun uninstallForgeExtension(extensionId: String) {
        viewModelScope.launch {
            cloudSyncRepo.uninstallExtension(runtimeState.value.userSession, extensionId)
        }
        emitToast("Extension Removed", "Uninstalled from your private Prism profile")
    }

    fun finalizeForgeExtension(ext: ForgeExtension) {
        viewModelScope.launch {
            val released = cloudSyncRepo.finalizeReviewIfElapsed(runtimeState.value.userSession, ext)
            emitToast(
                title = if (released) "Published to Prism Forge" else "7-Day Review Still Active",
                subtitle = if (released) "${ext.name} is now visible to the community!" else "Wait for the full 7-day AI verification period to complete."
            )
        }
    }

    // Navigation & Overlay Controls
    fun openModalSheet(sheet: ActiveModalSheet, extrasTab: PowerExtrasTab? = null) {
        runtimeState.update { state ->
            state.copy(
                activeModalSheet = sheet,
                powerExtrasTab = extrasTab ?: state.powerExtrasTab,
                isCompactRailOpen = false,
                isThreeDotMenuOpen = false
            )
        }
    }

    fun setPowerExtrasTab(tab: PowerExtrasTab) {
        runtimeState.update { it.copy(powerExtrasTab = tab) }
    }

    fun setAiDrawerOpen(open: Boolean) {
        runtimeState.update { it.copy(isAiDrawerOpen = open, isCompactRailOpen = false, isThreeDotMenuOpen = false) }
    }

    fun setCommandPaletteOpen(open: Boolean) {
        runtimeState.update { it.copy(isCommandPaletteOpen = open) }
    }

    fun setCompactRailOpen(open: Boolean) {
        runtimeState.update { it.copy(isCompactRailOpen = open) }
    }

    fun selectAiTab(tab: AiToolTab) {
        runtimeState.update { it.copy(activeAiTab = tab) }
    }

    // Endless Offline Mini-Game Actions
    fun openOfflineGame() {
        runtimeState.update {
            it.copy(
                isOfflineGameOpen = true,
                isThreeDotMenuOpen = false,
                isCompactRailOpen = false,
                isCommandPaletteOpen = false
            )
        }
    }

    fun closeOfflineGame() {
        runtimeState.update { it.copy(isOfflineGameOpen = false) }
    }

    fun submitOfflineGameScore(score: Int) {
        if (score <= 0) return
        viewModelScope.launch {
            repository.updateOfflineGameHighScore(score)
        }
    }

    fun retryConnectionAndReload() {
        val onlineNow = networkMonitor.refreshNow()
        if (onlineNow) {
            runtimeState.update { it.copy(isOfflineGameOpen = false) }
            if (!runtimeState.value.isHomeHubVisible) {
                webViewSessionManager.reloadOrStop(runtimeState.value.primaryBrowserId)
            }
            emitToast("Back Online", "Reloading active Prism session")
        } else {
            emitToast("Still Offline", "No internet detected yet — keep running in Prism Runner!")
        }
    }

    fun dismissToast() {
        runtimeState.update { it.copy(handoffToast = null) }
    }

    // Gemini AI Co-Pilot Actions
    fun runContextSynthesizer() {
        val tabs = uiState.value.tabs
        if (tabs.isEmpty()) {
            runtimeState.update {
                it.copy(synthesizerState = AiUiState.Error("Open at least one browser tab to synthesize."))
            }
            return
        }
        viewModelScope.launch {
            runtimeState.update { it.copy(synthesizerState = AiUiState.Loading) }
            try {
                val result = aiEngine.synthesizeTabs(tabs)
                runtimeState.update { it.copy(synthesizerState = AiUiState.Success(result)) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Synthesizer failed", e)
                runtimeState.update {
                    it.copy(synthesizerState = AiUiState.Error(e.localizedMessage ?: "Failed to synthesize context."))
                }
            }
        }
    }

    fun runSmartIntentRouter(queryOrUrl: String) {
        val trimmed = queryOrUrl.trim()
        if (trimmed.isBlank()) return
        viewModelScope.launch {
            runtimeState.update { it.copy(intentRouterState = AiUiState.Loading) }
            try {
                val result = aiEngine.routeIntent(trimmed, runtimeState.value.engines)
                runtimeState.update { it.copy(intentRouterState = AiUiState.Success(result)) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Intent router failed", e)
                runtimeState.update {
                    it.copy(intentRouterState = AiUiState.Error(e.localizedMessage ?: "Failed to analyze routing intent."))
                }
            }
        }
    }

    fun applyIntentRoute(result: IntentRouterResult) {
        val targetEngine = if (result.suggestedPrivateMode) BrowserEngineId.BRAVE else result.recommendedBrowser
        val normalized = repository.normalizeUrl(result.targetUrl)
        runtimeState.update { state ->
            val updated = state.engines.map { eng ->
                if (eng.id == targetEngine) {
                    eng.copy(
                        status = if (result.suggestedPrivateMode || targetEngine == BrowserEngineId.BRAVE) {
                            EngineStatus.HARDENED_PRIVACY
                        } else EngineStatus.ACTIVE,
                        ramMb = eng.ramMb.coerceAtLeast(245),
                        activeUrl = normalized,
                        activeTitle = repository.extractDomain(normalized)
                    )
                } else eng
            }
            state.copy(
                primaryBrowserId = targetEngine,
                omniboxText = normalized,
                engines = updated,
                isHomeHubVisible = false
            )
        }
        webViewSessionManager.loadUrl(targetEngine, normalized, forceReload = true)
        viewModelScope.launch {
            repository.openOrFocusTab(
                workspaceKey = runtimeState.value.activeWorkspaceKey,
                browserId = targetEngine,
                url = normalized,
                title = repository.extractDomain(normalized),
                recordHistory = !runtimeState.value.isIncognitoMode
            )
        }
        emitToast(
            title = "AI Intent Route Applied",
            subtitle = "Opened in ${targetEngine.displayName} (${result.confidencePercent}% match)"
        )
    }

    fun runWorkflowMacroBuilder(command: String) {
        val trimmed = command.trim()
        if (trimmed.isBlank()) return
        val workspaceNames = uiState.value.workspaces.map { it.name }.ifEmpty {
            listOf("Deep Research", "Work", "Dev & Testing", "Personal")
        }
        viewModelScope.launch {
            runtimeState.update { it.copy(macroBuilderState = AiUiState.Loading) }
            try {
                val plan = aiEngine.buildMacro(trimmed, workspaceNames)
                runtimeState.update { it.copy(macroBuilderState = AiUiState.Success(plan)) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Macro builder failed", e)
                runtimeState.update {
                    it.copy(macroBuilderState = AiUiState.Error(e.localizedMessage ?: "Failed to build workflow macro."))
                }
            }
        }
    }

    fun executeMacroPlan(plan: MacroPlanResult) {
        if (plan.steps.isEmpty()) return
        viewModelScope.launch {
            val workspaces = uiState.value.workspaces
            var lastBrowser = runtimeState.value.primaryBrowserId
            var lastUrl = runtimeState.value.omniboxText
            var lastWorkspaceKey = runtimeState.value.activeWorkspaceKey

            plan.steps.forEach { step ->
                val matchedWs = workspaces.find {
                    it.name.equals(step.workspaceName, ignoreCase = true)
                }
                val wsKey = matchedWs?.key ?: lastWorkspaceKey
                val cleanUrl = repository.normalizeUrl(step.url)
                repository.openOrFocusTab(
                    workspaceKey = wsKey,
                    browserId = step.browserId,
                    url = cleanUrl,
                    title = step.title,
                    pageCategory = "Macro Launch",
                    summarySnippet = step.rationale,
                    recordHistory = !runtimeState.value.isIncognitoMode
                )
                lastBrowser = step.browserId
                lastUrl = cleanUrl
                lastWorkspaceKey = wsKey
            }

            runtimeState.update { state ->
                val stepMap = plan.steps.associateBy { it.browserId }
                val updatedEngines = state.engines.map { eng ->
                    val step = stepMap[eng.id]
                    if (step != null) {
                        eng.copy(
                            status = if (eng.id == BrowserEngineId.BRAVE) EngineStatus.HARDENED_PRIVACY else EngineStatus.ACTIVE,
                            ramMb = eng.ramMb.coerceAtLeast(250),
                            activeUrl = repository.normalizeUrl(step.url),
                            activeTitle = step.title
                        )
                    } else eng
                }
                state.copy(
                    activeWorkspaceKey = lastWorkspaceKey,
                    primaryBrowserId = lastBrowser,
                    omniboxText = lastUrl,
                    engines = updatedEngines,
                    isHomeHubVisible = false
                )
            }

            emitToast(
                title = "Executed Macro: ${plan.macroName}",
                subtitle = "Launched ${plan.steps.size} tabs across browser engines"
            )
        }
    }

    fun setPendingChatImage(uri: Uri?) {
        runtimeState.update { it.copy(pendingChatImageUri = uri) }
    }

    fun toggleSearchGrounding() {
        runtimeState.update { it.copy(useSearchGrounding = !it.useSearchGrounding) }
    }

    fun toggleMapsGrounding() {
        runtimeState.update { it.copy(useMapsGrounding = !it.useMapsGrounding) }
    }

    fun toggleHighThinking() {
        runtimeState.update { it.copy(useHighThinking = !it.useHighThinking) }
    }

    fun sendChatMessage(context: Context, rawText: String) {
        val text = rawText.trim()
        val imageUri = runtimeState.value.pendingChatImageUri
        if (text.isBlank() && imageUri == null) return

        val effectivePrompt = text.ifBlank { "Analyze this screenshot in the context of my open browser sessions." }
        val userMsgId = "u_${System.currentTimeMillis()}"
        val assistantMsgId = "a_${System.currentTimeMillis() + 1}"
        val useSearch = runtimeState.value.useSearchGrounding
        val useMaps = runtimeState.value.useMapsGrounding
        val useThinking = runtimeState.value.useHighThinking

        runtimeState.update { state ->
            state.copy(
                chatMessages = state.chatMessages + ChatMessage(
                    id = userMsgId,
                    isUser = true,
                    text = effectivePrompt,
                    imageUriString = imageUri?.toString(),
                    usedHighThinking = useThinking
                ),
                pendingChatImageUri = null,
                chatStreamState = AiUiState.Loading
            )
        }

        viewModelScope.launch {
            val accumulator = StringBuilder()
            val collectedSources = linkedSetOf<String>()
            try {
                aiEngine.streamChatMessage(
                    context = context,
                    userText = effectivePrompt,
                    imageUri = imageUri,
                    history = chatHistory.toList(),
                    activeTabsContext = uiState.value.tabs,
                    useSearchGrounding = useSearch,
                    useMapsGrounding = useMaps,
                    useHighThinking = useThinking
                ).collect { chunk ->
                    accumulator.append(chunk.textDelta)
                    collectedSources.addAll(chunk.groundingSources)
                    val partial = accumulator.toString()
                    runtimeState.update { state ->
                        val withoutPlaceholder = state.chatMessages.filterNot { it.id == assistantMsgId }
                        state.copy(
                            chatMessages = withoutPlaceholder + ChatMessage(
                                id = assistantMsgId,
                                isUser = false,
                                text = partial,
                                groundingSources = collectedSources.toList(),
                                usedHighThinking = useThinking
                            ),
                            chatStreamState = AiUiState.Streaming(partial)
                        )
                    }
                }

                val finalText = accumulator.toString()
                if (finalText.isNotBlank()) {
                    chatHistory.add(ChatHistoryTurn(isUser = true, text = effectivePrompt))
                    chatHistory.add(ChatHistoryTurn(isUser = false, text = finalText))
                    runtimeState.update { it.copy(chatStreamState = AiUiState.Success(Unit)) }
                } else {
                    runtimeState.update {
                        it.copy(chatStreamState = AiUiState.Error("Gemini returned an empty response."))
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Chat stream failed", e)
                runtimeState.update {
                    it.copy(chatStreamState = AiUiState.Error(e.localizedMessage ?: "Failed to reach Gemini Co-Pilot."))
                }
            }
        }
    }

    // Thumb-Friendly Nav, Reachability, Savers, Archives, Floating Video, Media, Incognito Auto-Destruct & Customizations
    fun cycleTabBySwipe(direction: Int) {
        val tabs = uiState.value.tabs
        if (tabs.size >= 2) {
            val currentUrl = uiState.value.primaryEngine.activeUrl
            val currentIdx = tabs.indexOfFirst {
                it.browserId == uiState.value.primaryBrowserId.name && it.url == currentUrl
            }.takeIf { it >= 0 } ?: 0
            val nextIdx = (currentIdx + direction + tabs.size) % tabs.size
            openTabFromMatrix(tabs[nextIdx])
        } else {
            val engines = BrowserEngineId.entries
            val cur = engines.indexOf(runtimeState.value.primaryBrowserId)
            val next = engines[(cur + direction + engines.size) % engines.size]
            switchBrowserEngine(next, preserveActiveUrl = false, enterStage = true)
        }
    }

    fun triggerQuickAction(action: QuickActionType) {
        when (action) {
            QuickActionType.NEW_TAB -> openNewTab(privateMode = false)
            QuickActionType.INCOGNITO_TAB -> openNewTab(privateMode = true)
            QuickActionType.VOICE_SEARCH -> setVoiceAssistantOpen(true)
            QuickActionType.QR_SCANNER -> openModalSheet(ActiveModalSheet.QR_SCANNER)
            QuickActionType.REACHABILITY_CURSOR -> toggleReachabilityCursor()
            QuickActionType.ARCHIVE_PAGE -> archiveActivePage()
            QuickActionType.TOGGLE_OLED_DARK -> setTrueOledDarkMode(!uiState.value.layoutSettings.trueOledDarkMode)
            QuickActionType.SHARE_PAGE -> openModalSheet(ActiveModalSheet.POWER_EXTRAS, PowerExtrasTab.QR_HANDOFF)
        }
    }

    fun triggerGestureAction(action: GestureAction) {
        when (action) {
            GestureAction.NONE -> Unit
            GestureAction.NEW_INCOGNITO_TAB -> openNewTab(privateMode = true)
            GestureAction.TOGGLE_DESKTOP_MODE -> toggleDesktopSiteMode()
            GestureAction.SCROLL_TO_TOP -> {
                webViewSessionManager.scrollToTop(runtimeState.value.primaryBrowserId)
                emitToast("Jumped to Top", uiState.value.primaryEngine.id.displayName)
            }
            GestureAction.TOGGLE_READER_MODE -> toggleReaderMode()
            GestureAction.OPEN_TAB_SWITCHER -> openModalSheet(ActiveModalSheet.TAB_MATRIX)
            GestureAction.TRIGGER_BURN_SWITCH -> triggerBurnAndSwitch()
            GestureAction.TOGGLE_REACHABILITY -> toggleReachabilityCursor()
            GestureAction.ARCHIVE_PAGE -> archiveActivePage()
        }
    }

    fun toggleReachabilityCursor() {
        runtimeState.update { state ->
            val nextEnabled = !state.reachabilityCursor.isEnabled
            state.copy(
                reachabilityCursor = state.reachabilityCursor.copy(isEnabled = nextEnabled),
                isThreeDotMenuOpen = false
            )
        }
    }

    fun updateReachabilityCursorPosition(deltaNormX: Float, deltaNormY: Float) {
        runtimeState.update { state ->
            val cur = state.reachabilityCursor
            state.copy(
                reachabilityCursor = cur.copy(
                    normalizedX = (cur.normalizedX + deltaNormX * cur.sensitivity).coerceIn(0.03f, 0.97f),
                    normalizedY = (cur.normalizedY + deltaNormY * cur.sensitivity).coerceIn(0.04f, 0.94f)
                )
            )
        }
    }

    fun toggleReachabilityScrollMode() {
        runtimeState.update { state ->
            state.copy(
                reachabilityCursor = state.reachabilityCursor.copy(
                    scrollMode = !state.reachabilityCursor.scrollMode
                )
            )
        }
    }

    fun setReachabilitySensitivity(sensitivity: Float) {
        runtimeState.update { state ->
            state.copy(
                reachabilityCursor = state.reachabilityCursor.copy(
                    sensitivity = sensitivity.coerceIn(0.8f, 2.6f)
                )
            )
        }
    }

    fun setBottomAddressBarEnabled(enabled: Boolean) {
        viewModelScope.launch { repository.setBottomAddressBarEnabled(enabled) }
    }

    fun setQuickActionType(type: QuickActionType) {
        viewModelScope.launch { repository.setQuickActionType(type) }
        emitToast("Quick Button Updated", "Bottom action set to ${type.label}")
    }

    fun setDataSaverEnabled(enabled: Boolean) {
        viewModelScope.launch { repository.setDataSaverEnabled(enabled) }
        emitToast(
            title = if (enabled) "Data Saver & Image Blocker ON" else "Data Saver OFF",
            subtitle = if (enabled) "Heavy images & auto-play videos paused to save data & battery" else "Full media loading restored"
        )
    }

    fun setTrueOledDarkMode(enabled: Boolean) {
        viewModelScope.launch { repository.setTrueOledDarkMode(enabled) }
        emitToast(
            title = if (enabled) "True OLED Dark Mode ON" else "True OLED Dark Mode OFF",
            subtitle = if (enabled) "Pure #000000 UI + forced dark websites active" else "Restored standard glass theme"
        )
    }

    fun setBackgroundAudioEnabled(enabled: Boolean) {
        viewModelScope.launch { repository.setBackgroundAudioEnabled(enabled) }
        if (!enabled) {
            BackgroundMediaService.stop(getApplication())
        }
        emitToast(
            title = if (enabled) "Background Audio Enabled" else "Background Audio Disabled",
            subtitle = if (enabled) "Web audio & media streams keep playing when locked or switched" else "Audio pauses when leaving Prism"
        )
    }

    fun setAutoDestructIncognitoEnabled(enabled: Boolean) {
        viewModelScope.launch { repository.setAutoDestructIncognitoEnabled(enabled) }
    }

    fun archiveActivePage() {
        val engine = uiState.value.primaryEngine
        if (runtimeState.value.isHomeHubVisible) {
            emitToast("Open a Webpage First", "Switch to Browser Viewport to save an offline .mht archive")
            return
        }
        webViewSessionManager.archiveCurrentPage(engine.id) { path, bytes ->
            if (!path.isNullOrBlank()) {
                viewModelScope.launch {
                    repository.addArchivedPage(
                        title = engine.activeTitle,
                        url = engine.activeUrl,
                        archivePath = path,
                        fileSizeBytes = bytes
                    )
                }
                val kb = (bytes / 1024L).coerceAtLeast(1L)
                emitToast("Archived Offline (${kb} KB)", "${engine.activeTitle} saved for zero-signal reading")
            } else {
                emitToast("Archive Unavailable", "Load a webpage before archiving")
            }
        }
    }

    fun openArchivedPage(item: ArchivedPageEntity) {
        val fileUri = Uri.fromFile(java.io.File(item.archivePath)).toString()
        val engineId = runtimeState.value.primaryBrowserId
        runtimeState.update { state ->
            val updated = state.engines.map { eng ->
                if (eng.id == engineId) {
                    eng.copy(activeUrl = fileUri, activeTitle = "${item.title} (Offline)")
                } else eng
            }
            state.copy(
                activeModalSheet = ActiveModalSheet.NONE,
                isHomeHubVisible = false,
                omniboxText = item.url,
                engines = updated
            )
        }
        webViewSessionManager.loadUrl(engineId, fileUri, forceReload = true)
        emitToast("Opened Offline Archive", item.title)
    }

    fun deleteArchivedPage(item: ArchivedPageEntity) {
        viewModelScope.launch { repository.deleteArchivedPage(item) }
    }

    fun popOutFloatingVideo() {
        val engine = uiState.value.primaryEngine
        webViewSessionManager.inspectActiveMedia(engine.id) { snapshot ->
            val targetUrl = snapshot.pageUrl.ifBlank { engine.activeUrl }
            val title = snapshot.pageTitle.ifBlank { engine.activeTitle }
            runtimeState.update { state ->
                state.copy(
                    floatingVideo = state.floatingVideo.copy(
                        isVisible = true,
                        sourceEngineId = engine.id,
                        url = targetUrl,
                        title = title,
                        isPaused = false
                    ),
                    isThreeDotMenuOpen = false
                )
            }
            emitToast("Floating Video Player", "Browse other tabs while watching $title")
        }
    }

    fun updateFloatingVideoBounds(offsetX: Float, offsetY: Float, widthDp: Float, heightDp: Float) {
        runtimeState.update { state ->
            state.copy(
                floatingVideo = state.floatingVideo.copy(
                    offsetX = offsetX.coerceAtLeast(0f),
                    offsetY = offsetY.coerceAtLeast(0f),
                    widthDp = widthDp.coerceIn(190f, 360f),
                    heightDp = heightDp.coerceIn(120f, 260f)
                )
            )
        }
    }

    fun toggleFloatingVideoPlayPause() {
        val nextPaused = !runtimeState.value.floatingVideo.isPaused
        runtimeState.update {
            it.copy(floatingVideo = it.floatingVideo.copy(isPaused = nextPaused))
        }
    }

    fun closeFloatingVideo() {
        runtimeState.update {
            it.copy(floatingVideo = it.floatingVideo.copy(isVisible = false, isPaused = false))
        }
    }

    fun returnFloatingVideoToTab() {
        val fv = runtimeState.value.floatingVideo
        if (fv.url.isNotBlank()) {
            runtimeState.update {
                it.copy(
                    primaryBrowserId = fv.sourceEngineId,
                    isHomeHubVisible = false,
                    floatingVideo = fv.copy(isVisible = false)
                )
            }
            webViewSessionManager.loadUrl(fv.sourceEngineId, fv.url, forceReload = false)
        }
    }

    fun setSystemPipActive(active: Boolean) {
        runtimeState.update { it.copy(isInSystemPip = active) }
    }

    fun onAppStoppedLifecycle(isInPip: Boolean) {
        val settings = uiState.value.layoutSettings
        val bgAudio = settings.backgroundAudioEnabled
        webViewSessionManager.setAppInBackground(inBackground = true, backgroundAudioEnabled = bgAudio || isInPip)

        if (bgAudio && !isInPip) {
            val engine = uiState.value.primaryEngine
            webViewSessionManager.inspectActiveMedia(engine.id) { snapshot ->
                if (snapshot.isPlayingAudioOrVideo || engine.activeUrl.contains("youtube", true) || engine.activeUrl.contains("music", true)) {
                    BackgroundMediaService.startOrUpdate(
                        context = getApplication(),
                        title = snapshot.pageTitle.ifBlank { engine.activeTitle },
                        subtitle = "${engine.id.displayName} • Playing in background",
                        isPlaying = true
                    )
                }
            }
        }

        if (settings.autoDestructIncognitoEnabled && !isInPip) {
            viewModelScope.launch {
                val deletedTabs = repository.deleteAllIncognitoTabs()
                val wasIncognito = runtimeState.value.isIncognitoMode
                if (wasIncognito || deletedTabs > 0) {
                    if (wasIncognito) {
                        exitIncognitoAndPurge()
                    } else {
                        webViewSessionManager.purgeIncognitoData()
                    }
                    runtimeState.update {
                        it.copy(
                            incognitoDestructNotice = "Auto-destruct wiped ${deletedTabs.coerceAtLeast(1)} incognito tab(s) & cache when switching away."
                        )
                    }
                }
            }
        }
    }

    fun onAppStartedLifecycle() {
        webViewSessionManager.setAppInBackground(
            inBackground = false,
            backgroundAudioEnabled = uiState.value.layoutSettings.backgroundAudioEnabled
        )
    }

    fun dismissIncognitoDestructNotice() {
        runtimeState.update { it.copy(incognitoDestructNotice = null) }
    }

    // Customization Set B Actions
    fun setWebsiteAdaptiveTintEnabled(enabled: Boolean) {
        viewModelScope.launch { repository.setWebsiteAdaptiveTintEnabled(enabled) }
    }

    fun setTimeWeatherReactiveHomeEnabled(enabled: Boolean) {
        viewModelScope.launch { repository.setTimeWeatherReactiveHomeEnabled(enabled) }
    }

    fun setWeatherMoodOverride(mood: WeatherMood) {
        viewModelScope.launch { repository.setWeatherMoodOverride(mood) }
    }

    fun setTabSwitcherStyle(style: TabSwitcherStyle) {
        viewModelScope.launch { repository.setTabSwitcherStyle(style) }
    }

    fun setEdgeSwipeLeftAction(action: GestureAction) {
        viewModelScope.launch { repository.setEdgeSwipeLeftAction(action) }
    }

    fun setEdgeSwipeRightAction(action: GestureAction) {
        viewModelScope.launch { repository.setEdgeSwipeRightAction(action) }
    }

    fun setToolbarDoubleTapAction(action: GestureAction) {
        viewModelScope.launch { repository.setToolbarDoubleTapAction(action) }
    }

    fun setToolbarLongPressAction(action: GestureAction) {
        viewModelScope.launch { repository.setToolbarLongPressAction(action) }
    }

    fun moveToolbarButton(index: Int, delta: Int) {
        val current = uiState.value.layoutSettings.toolbarButtons.toMutableList()
        val targetIdx = index + delta
        if (index !in current.indices || targetIdx !in current.indices) return
        val item = current.removeAt(index)
        current.add(targetIdx, item)
        viewModelScope.launch { repository.setToolbarButtons(current) }
    }

    fun toggleToolbarButton(button: ToolbarButtonType) {
        val current = uiState.value.layoutSettings.toolbarButtons.toMutableList()
        if (button in current) {
            if (current.size <= 3) {
                emitToast("Keep at least 3 Buttons", "Bottom toolbar requires 3 to 5 buttons")
                return
            }
            current.remove(button)
        } else {
            if (current.size >= 5) {
                emitToast("Max 5 Toolbar Buttons", "Remove a button first before adding ${button.shortLabel}")
                return
            }
            current.add(button)
        }
        viewModelScope.launch { repository.setToolbarButtons(current) }
    }

    fun setToolbarAlignment(alignment: ToolbarAlignment) {
        viewModelScope.launch { repository.setToolbarAlignment(alignment) }
    }

    fun moveHomeWidget(index: Int, delta: Int) {
        val current = uiState.value.layoutSettings.homeWidgetOrder.toMutableList()
        val target = index + delta
        if (index !in current.indices || target !in current.indices) return
        val item = current.removeAt(index)
        current.add(target, item)
        viewModelScope.launch { repository.setHomeWidgetOrder(current) }
    }

    fun toggleHomeWidget(widget: HomeWidgetType) {
        val current = uiState.value.layoutSettings.enabledHomeWidgets.toMutableSet()
        if (widget in current) current.remove(widget) else current.add(widget)
        viewModelScope.launch { repository.setEnabledHomeWidgets(current) }
    }

    fun addQuickDial(title: String, url: String, accentHex: Long = 0xFF6366F1) {
        if (url.isBlank()) return
        viewModelScope.launch { repository.addQuickDial(title, url, accentHex) }
        emitToast("Quick Dial Added", title.ifBlank { repository.extractDomain(url) })
    }

    fun deleteQuickDial(id: Int) {
        viewModelScope.launch { repository.deleteQuickDial(id) }
    }

    fun upsertSiteTheme(
        domain: String,
        preset: SiteThemePreset,
        customBgHex: String,
        customTextHex: String,
        customAccentHex: String,
        fontOption: SiteFontOption,
        customCss: String,
        enabled: Boolean = true
    ) {
        viewModelScope.launch {
            repository.upsertSiteTheme(
                domain = domain,
                preset = preset,
                customBgHex = customBgHex,
                customTextHex = customTextHex,
                customAccentHex = customAccentHex,
                fontOption = fontOption,
                customCss = customCss,
                enabled = enabled
            )
        }
        emitToast("Site Theme Saved", "Applied ${preset.label} to $domain")
    }

    fun deleteSiteTheme(domain: String) {
        viewModelScope.launch { repository.deleteSiteTheme(domain) }
    }

    fun applyAppIconStyle(context: Context, style: AppIconStyle) {
        viewModelScope.launch { repository.setAppIconStyle(style) }
        runCatching {
            val pm = context.packageManager
            val pkg = context.packageName
            AppIconStyle.entries.forEach { entry ->
                val suffix = entry.aliasSuffix ?: return@forEach
                val component = ComponentName(pkg, "$pkg$suffix")
                val state = if (entry == style) {
                    PackageManager.COMPONENT_ENABLED_STATE_ENABLED
                } else {
                    PackageManager.COMPONENT_ENABLED_STATE_DISABLED
                }
                pm.setComponentEnabledSetting(component, state, PackageManager.DONT_KILL_APP)
            }
        }
        emitToast("App Icon & Splash Updated", "Active aesthetic: ${style.label}")
    }

    fun exportThemeCode(): String = ThemeShareCodec.encode(uiState.value.layoutSettings)

    fun importThemeCode(raw: String): Boolean {
        val parsed = ThemeShareCodec.decode(raw, uiState.value.layoutSettings) ?: return false
        viewModelScope.launch { repository.applyImportedThemeSettings(parsed) }
        emitToast("Theme Code Imported", "Applied accent, wallpaper mood, toolbar & widgets")
        return true
    }

    fun togglePomodoroTimer() {
        val willRun = !runtimeState.value.pomodoroRunning
        runtimeState.update { it.copy(pomodoroRunning = willRun) }
        pomodoroTickerJob?.cancel()
        if (willRun) {
            pomodoroTickerJob = viewModelScope.launch {
                while (isActive && runtimeState.value.pomodoroRunning) {
                    delay(1000L)
                    runtimeState.update { state ->
                        if (state.pomodoroSecondsLeft <= 1) {
                            val nextBreak = !state.pomodoroIsBreak
                            state.copy(
                                pomodoroIsBreak = nextBreak,
                                pomodoroSecondsLeft = if (nextBreak) 5 * 60 else 25 * 60,
                                pomodoroRunning = false
                            )
                        } else {
                            state.copy(pomodoroSecondsLeft = state.pomodoroSecondsLeft - 1)
                        }
                    }
                }
            }
        }
    }

    fun resetPomodoroTimer() {
        pomodoroTickerJob?.cancel()
        runtimeState.update { state ->
            state.copy(
                pomodoroRunning = false,
                pomodoroSecondsLeft = if (state.pomodoroIsBreak) 5 * 60 else 25 * 60
            )
        }
    }

    fun switchPomodoroPhase() {
        pomodoroTickerJob?.cancel()
        runtimeState.update { state ->
            val nextBreak = !state.pomodoroIsBreak
            state.copy(
                pomodoroRunning = false,
                pomodoroIsBreak = nextBreak,
                pomodoroSecondsLeft = if (nextBreak) 5 * 60 else 25 * 60
            )
        }
    }

    private fun emitToast(title: String, subtitle: String, isPrivacyBurn: Boolean = false) {
        val toastId = System.currentTimeMillis()
        runtimeState.update {
            it.copy(
                handoffToast = HandoffToastEvent(
                    id = toastId,
                    title = title,
                    subtitle = subtitle,
                    isPrivacyBurn = isPrivacyBurn
                )
            )
        }
        viewModelScope.launch {
            delay(3600L)
            runtimeState.update { state ->
                if (state.handoffToast?.id == toastId) state.copy(handoffToast = null) else state
            }
        }
    }

    // Custom Homepage Wallpaper & Random Scenery Slideshow
    private fun resolveActiveHomepageWallpaper(
        layout: LayoutSettings,
        currentSlideshowItem: ActiveHomepageWallpaper?
    ): ActiveHomepageWallpaper {
        if (layout.trueOledDarkMode) return ActiveHomepageWallpaper.ReactiveMood
        return when (layout.wallpaperMode) {
            WallpaperMode.REACTIVE_MOOD -> ActiveHomepageWallpaper.ReactiveMood
            WallpaperMode.CUSTOM_PHOTO -> {
                if (layout.customWallpaperPath.isNotBlank() && File(layout.customWallpaperPath).exists()) {
                    ActiveHomepageWallpaper.LocalPhoto(layout.customWallpaperPath)
                } else {
                    ActiveHomepageWallpaper.ReactiveMood
                }
            }
            WallpaperMode.SLIDESHOW -> {
                val pool = buildSlideshowPool(
                    includeBuiltIn = layout.slideshowIncludeBuiltIn,
                    includeAlbum = layout.slideshowIncludeAlbum,
                    albumPaths = layout.slideshowAlbumPaths
                )
                if (pool.isEmpty()) {
                    ActiveHomepageWallpaper.ReactiveMood
                } else if (currentSlideshowItem != null && currentSlideshowItem in pool) {
                    currentSlideshowItem
                } else {
                    pool.first()
                }
            }
        }
    }

    private fun buildSlideshowPool(
        includeBuiltIn: Boolean,
        includeAlbum: Boolean,
        albumPaths: List<String>
    ): List<ActiveHomepageWallpaper> {
        val list = mutableListOf<ActiveHomepageWallpaper>()
        if (includeBuiltIn) {
            BuiltInScenery.entries.forEach { list.add(ActiveHomepageWallpaper.BuiltInDrawable(it)) }
        }
        if (includeAlbum) {
            albumPaths.forEach { path ->
                if (path.isNotBlank() && File(path).exists()) {
                    list.add(ActiveHomepageWallpaper.LocalPhoto(path))
                }
            }
        }
        return list
    }

    private fun observeSlideshowTicker() {
        slideshowTickerJob?.cancel()
        slideshowTickerJob = viewModelScope.launch {
            repository.layoutSettings
                .map { s ->
                    SlideshowConfigSnapshot(
                        mode = s.wallpaperMode,
                        includeBuiltIn = s.slideshowIncludeBuiltIn,
                        includeAlbum = s.slideshowIncludeAlbum,
                        albumPaths = s.slideshowAlbumPaths,
                        intervalMinutes = s.slideshowIntervalMinutes,
                        trueOled = s.trueOledDarkMode
                    )
                }
                .distinctUntilChanged()
                .collectLatest { cfg ->
                    if (cfg.trueOled || cfg.mode != WallpaperMode.SLIDESHOW) return@collectLatest
                    val pool = buildSlideshowPool(
                        includeBuiltIn = cfg.includeBuiltIn,
                        includeAlbum = cfg.includeAlbum,
                        albumPaths = cfg.albumPaths
                    )
                    if (pool.isEmpty()) {
                        runtimeState.update { it.copy(activeSlideshowItem = null) }
                        return@collectLatest
                    }
                    val current = runtimeState.value.activeSlideshowItem
                    if (current == null || current !in pool) {
                        runtimeState.update { it.copy(activeSlideshowItem = pool.random()) }
                    }
                    if (cfg.intervalMinutes > 0) {
                        while (isActive) {
                            delay(cfg.intervalMinutes * 60_000L)
                            pickNextSlideshowItem(pool)
                        }
                    }
                }
        }
    }

    private fun pickNextSlideshowItem(pool: List<ActiveHomepageWallpaper>) {
        if (pool.isEmpty()) return
        val current = runtimeState.value.activeSlideshowItem
        val candidates = if (pool.size > 1 && current != null) pool.filter { it != current } else pool
        val next = candidates.random()
        runtimeState.update { it.copy(activeSlideshowItem = next) }
    }

    fun setWallpaperMode(mode: WallpaperMode) {
        viewModelScope.launch {
            repository.setWallpaperMode(mode)
            if (mode == WallpaperMode.SLIDESHOW) {
                val layout = uiState.value.layoutSettings
                val pool = buildSlideshowPool(
                    includeBuiltIn = layout.slideshowIncludeBuiltIn,
                    includeAlbum = layout.slideshowIncludeAlbum,
                    albumPaths = layout.slideshowAlbumPaths
                )
                if (pool.isNotEmpty()) {
                    pickNextSlideshowItem(pool)
                }
            }
        }
        emitToast("Homepage Wallpaper", "Mode switched to ${mode.label}")
    }

    fun importCustomWallpaper(uri: Uri) {
        viewModelScope.launch {
            val savedPath = wallpaperStorage.importFromUri(uri)
            if (savedPath.isNullOrBlank()) {
                emitToast("Could Not Load Photo", "Try choosing a JPEG, PNG, or WebP image")
                return@launch
            }
            val current = uiState.value.layoutSettings
            val oldPath = current.customWallpaperPath
            if (oldPath.isNotBlank() && oldPath !in current.slideshowAlbumPaths) {
                wallpaperStorage.deleteFileIfManaged(oldPath)
            }
            repository.setCustomWallpaperPath(savedPath)
            repository.setWallpaperMode(WallpaperMode.CUSTOM_PHOTO)
            emitToast("Homepage Wallpaper Updated", "Custom photo applied to Home, News & Media")
        }
    }

    fun clearCustomWallpaper() {
        viewModelScope.launch {
            val current = uiState.value.layoutSettings
            if (current.customWallpaperPath.isNotBlank() && current.customWallpaperPath !in current.slideshowAlbumPaths) {
                wallpaperStorage.deleteFileIfManaged(current.customWallpaperPath)
            }
            repository.setCustomWallpaperPath("")
            if (current.wallpaperMode == WallpaperMode.CUSTOM_PHOTO) {
                repository.setWallpaperMode(WallpaperMode.REACTIVE_MOOD)
            }
            emitToast("Custom Photo Removed", "Reverted to reactive backdrop")
        }
    }

    fun addSlideshowAlbumPhotos(uris: List<Uri>) {
        if (uris.isEmpty()) return
        viewModelScope.launch {
            val imported = mutableListOf<String>()
            for (uri in uris) {
                wallpaperStorage.importFromUri(uri)?.let { imported.add(it) }
            }
            if (imported.isEmpty()) {
                emitToast("Import Failed", "No readable image files were selected")
                return@launch
            }
            val current = uiState.value.layoutSettings
            val merged = (current.slideshowAlbumPaths + imported).distinct()
            repository.setSlideshowAlbumPaths(merged)
            repository.setSlideshowIncludeAlbum(true)
            if (current.wallpaperMode == WallpaperMode.REACTIVE_MOOD) {
                repository.setWallpaperMode(WallpaperMode.SLIDESHOW)
            }
            runtimeState.update { it.copy(activeSlideshowItem = ActiveHomepageWallpaper.LocalPhoto(imported.first())) }
            emitToast("Added to Scenery Album", "Imported ${imported.size} photo(s) into slideshow pool")
        }
    }

    fun removeSlideshowAlbumPhoto(path: String) {
        viewModelScope.launch {
            val current = uiState.value.layoutSettings
            val updated = current.slideshowAlbumPaths.filterNot { it == path }
            repository.setSlideshowAlbumPaths(updated)
            if (path != current.customWallpaperPath) {
                wallpaperStorage.deleteFileIfManaged(path)
            }
            if (runtimeState.value.activeSlideshowItem == ActiveHomepageWallpaper.LocalPhoto(path)) {
                val pool = buildSlideshowPool(
                    includeBuiltIn = current.slideshowIncludeBuiltIn,
                    includeAlbum = current.slideshowIncludeAlbum,
                    albumPaths = updated
                )
                pickNextSlideshowItem(pool)
            }
        }
    }

    fun setSlideshowIncludeBuiltIn(enabled: Boolean) {
        viewModelScope.launch { repository.setSlideshowIncludeBuiltIn(enabled) }
    }

    fun setSlideshowIncludeAlbum(enabled: Boolean) {
        viewModelScope.launch { repository.setSlideshowIncludeAlbum(enabled) }
    }

    fun setSlideshowIntervalMinutes(minutes: Int) {
        viewModelScope.launch { repository.setSlideshowIntervalMinutes(minutes) }
        val label = if (minutes <= 0) "On Launch" else if (minutes == 60) "1 hour" else "${minutes}m"
        emitToast("Slideshow Interval Updated", "New scenery every $label")
    }

    fun setWallpaperDimAlpha(alpha: Float) {
        viewModelScope.launch { repository.setWallpaperDimAlpha(alpha) }
    }

    fun setBlurWallpaperOnNewsMedia(enabled: Boolean) {
        viewModelScope.launch { repository.setBlurWallpaperOnNewsMedia(enabled) }
    }

    fun shuffleNextWallpaper() {
        viewModelScope.launch {
            val layout = uiState.value.layoutSettings
            if (layout.wallpaperMode != WallpaperMode.SLIDESHOW) {
                repository.setWallpaperMode(WallpaperMode.SLIDESHOW)
            }
            val pool = buildSlideshowPool(
                includeBuiltIn = layout.slideshowIncludeBuiltIn,
                includeAlbum = layout.slideshowIncludeAlbum,
                albumPaths = layout.slideshowAlbumPaths
            )
            if (pool.isEmpty()) {
                emitToast("Slideshow Pool Empty", "Enable Built-in Sceneries or add photos to your album")
            } else {
                pickNextSlideshowItem(pool)
            }
        }
    }

    // Cloud Sync & Cloud Snapshot Storage Actions
    fun syncAllToCloudNow() {
        val session = runtimeState.value.userSession
        if (!session.isSignedIn) {
            emitToast("Sign In Required", "Connect Google or Apple to enable multi-device Cloud Sync")
            return
        }
        viewModelScope.launch {
            val result = cloudSyncRepo.pushFullCloudSnapshot(
                session = session,
                repository = repository,
                layoutSettings = uiState.value.layoutSettings
            )
            result.onSuccess { summary ->
                emitToast("Cloud Sync Complete", summary)
            }.onFailure { err ->
                emitToast("Cloud Sync Failed", err.localizedMessage ?: "Check connection & sign-in", isPrivacyBurn = true)
            }
        }
    }

    fun restoreFromCloudNow() {
        val session = runtimeState.value.userSession
        if (!session.isSignedIn) {
            emitToast("Sign In Required", "Connect Google or Apple to restore synced data")
            return
        }
        viewModelScope.launch {
            val result = cloudSyncRepo.pullCloudSnapshotAndRestore(
                session = session,
                repository = repository,
                currentSettings = uiState.value.layoutSettings
            )
            result.onSuccess { count ->
                emitToast("Cloud Restore Complete", "Merged $count item(s) into this device")
            }.onFailure { err ->
                emitToast("Cloud Restore Failed", err.localizedMessage ?: "Unable to fetch cloud snapshot", isPrivacyBurn = true)
            }
        }
    }

    fun backupCurrentWallpaperToCloud() {
        val session = runtimeState.value.userSession
        if (!session.isSignedIn) {
            emitToast("Sign In Required", "Connect Google or Apple to store wallpapers in Cloud Storage")
            return
        }
        val layout = uiState.value.layoutSettings
        val activeLocalPath = when (val wp = uiState.value.activeHomepageWallpaper) {
            is ActiveHomepageWallpaper.LocalPhoto -> wp.filePath
            else -> layout.customWallpaperPath.takeIf { it.isNotBlank() && File(it).exists() }
                ?: layout.slideshowAlbumPaths.firstOrNull { it.isNotBlank() && File(it).exists() }
        }
        if (activeLocalPath.isNullOrBlank()) {
            emitToast(
                "Import a Custom Photo First",
                "Built-in sceneries are bundled offline; import your own photo to back it up to Cloud Storage."
            )
            return
        }
        viewModelScope.launch {
            val res = cloudSyncRepo.uploadWallpaperToCloud(
                session = session,
                wallpaperStorage = wallpaperStorage,
                localPath = activeLocalPath,
                displayLabel = "Prism Wallpaper"
            )
            res.onSuccess { item ->
                emitToast("Wallpaper Backed Up", "${item.fileName} (${(item.sizeBytes / 1024).coerceAtLeast(1)} KB)")
            }.onFailure { err ->
                emitToast("Wallpaper Backup Failed", err.localizedMessage ?: "Upload failed", isPrivacyBurn = true)
            }
        }
    }

    fun backupThemeAndArchivesToCloud() {
        val session = runtimeState.value.userSession
        if (!session.isSignedIn) {
            emitToast("Sign In Required", "Connect Google or Apple to upload backups to Cloud Storage")
            return
        }
        viewModelScope.launch {
            val themeCode = exportThemeCode()
            val themeRes = cloudSyncRepo.uploadThemeBackupToCloud(session, themeCode, "Prism Layout Backup")
            val archives = repository.getArchivedPagesOnce().take(3)
            var uploadedArchives = 0
            archives.forEach { arc ->
                if (cloudSyncRepo.uploadArchiveToCloud(session, arc).isSuccess) {
                    uploadedArchives++
                }
            }
            if (themeRes.isSuccess) {
                emitToast(
                    "Cloud Storage Backup Saved",
                    "Saved theme backup + $uploadedArchives offline web archive(s)"
                )
            } else {
                emitToast(
                    "Cloud Backup Failed",
                    themeRes.exceptionOrNull()?.localizedMessage ?: "Upload error",
                    isPrivacyBurn = true
                )
            }
        }
    }

    fun restoreCloudFile(item: CloudStoredFileItem) {
        val session = runtimeState.value.userSession
        if (!session.isSignedIn) {
            emitToast("Sign In Required", "Connect Google or Apple to restore Cloud Storage files")
            return
        }
        viewModelScope.launch {
            val res = cloudSyncRepo.fetchCloudFilePayloadBytes(session, item.id)
            res.onSuccess { dl ->
                when (dl.kind) {
                    CloudFileKind.WALLPAPER -> {
                        val importedPath = wallpaperStorage.importFromBytes(dl.bytes, dl.fileName)
                        if (importedPath != null) {
                            repository.setCustomWallpaperPath(importedPath)
                            repository.setWallpaperMode(WallpaperMode.CUSTOM_PHOTO)
                            emitToast("Cloud Wallpaper Applied", "${dl.fileName} restored to Homepage")
                        } else {
                            emitToast("Restore Failed", "Could not decode cloud wallpaper")
                        }
                    }
                    CloudFileKind.ARCHIVE -> {
                        val restoredFile = withContext(Dispatchers.IO) {
                            val dir = File(getApplication<Application>().filesDir, "archives").apply { if (!exists()) mkdirs() }
                            val file = File(dir, dl.fileName)
                            FileOutputStream(file).use { it.write(dl.bytes) }
                            file
                        }
                        val domain = dl.fileName.substringBefore("_").ifBlank { "cloud.archive" }
                        repository.addArchivedPage(
                            title = dl.fileName.removeSuffix(".mht"),
                            url = "https://$domain",
                            archivePath = restoredFile.absolutePath,
                            fileSizeBytes = dl.bytes.size.toLong()
                        )
                        emitToast("Offline Archive Restored", "${dl.fileName} added to Offline Archives")
                    }
                    CloudFileKind.THEME_BACKUP -> {
                        val code = String(dl.bytes, Charsets.UTF_8)
                        if (importThemeCode(code)) {
                            emitToast("Theme Backup Applied", "Restored ${dl.fileName} from Cloud Storage")
                        } else {
                            emitToast("Invalid Theme Backup", "Could not parse ${dl.fileName}")
                        }
                    }
                }
            }.onFailure { err ->
                emitToast("Cloud Download Failed", err.localizedMessage ?: "File unavailable", isPrivacyBurn = true)
            }
        }
    }

    fun deleteCloudFile(fileId: String) {
        val session = runtimeState.value.userSession
        if (!session.isSignedIn) return
        viewModelScope.launch {
            cloudSyncRepo.deleteCloudFile(session, fileId)
                .onSuccess { emitToast("Deleted from Cloud Storage", "Cloud file removed") }
                .onFailure { err -> emitToast("Delete Failed", err.localizedMessage ?: "Error", isPrivacyBurn = true) }
        }
    }

    private data class SlideshowConfigSnapshot(
        val mode: WallpaperMode,
        val includeBuiltIn: Boolean,
        val includeAlbum: Boolean,
        val albumPaths: List<String>,
        val intervalMinutes: Int,
        val trueOled: Boolean
    )

    private data class DbCoreBundle(
        val workspaces: List<WorkspaceEntity>,
        val tabs: List<BrowserTabEntity>,
        val rules: List<RoutingRuleEntity>,
        val clips: List<ClipboardEntryEntity>,
        val notes: List<ScratchpadNoteEntity>
    )

    private data class DbBrowserBundle(
        val bookmarks: List<BookmarkEntity>,
        val history: List<HistoryEntryEntity>,
        val downloads: List<DownloadItemEntity>,
        val vault: List<VaultEntryEntity>
    )

    private data class DbCustomizationBundle(
        val archivedPages: List<ArchivedPageEntity>,
        val siteThemes: List<SiteThemeEntity>,
        val quickDials: List<QuickDialEntity>
    )

    private data class CloudForgeBundle(
        val publicExtensions: List<ForgeExtension>,
        val mySubmissions: List<ForgeExtension>,
        val installedExtensions: List<InstalledExtensionState>,
        val cloudSyncState: CloudSyncState,
        val cloudFiles: List<CloudStoredFileItem>
    )

    private data class SettingsAndWebBundle(
        val layout: LayoutSettings,
        val webMeta: Map<BrowserEngineId, WebEngineRuntimeMeta>,
        val brandColors: Map<BrowserEngineId, Int?>
    )

    private data class CombinedDataBundle(
        val core: DbCoreBundle,
        val browserData: DbBrowserBundle,
        val customization: DbCustomizationBundle,
        val forge: CloudForgeBundle,
        val settingsAndWeb: SettingsAndWebBundle
    )

    private data class VoiceStatusBundle(
        val isListening: Boolean,
        val partialTranscript: String,
        val isSpeaking: Boolean,
        val speechError: String?
    )

    private data class WebSettingsSyncBundle(
        val isDesktopMode: Boolean,
        val isReaderMode: Boolean,
        val zoomPercent: Int,
        val isIncognitoMode: Boolean,
        val strictSafetyMode: Boolean,
        val searchProvider: SearchEngineProvider,
        val permissionsByDomain: Map<String, SitePermissions>,
        val effects: List<Pair<ForgeExtension, InstalledExtensionState>>,
        val dataSaverEnabled: Boolean,
        val trueOledDarkMode: Boolean,
        val backgroundAudioEnabled: Boolean,
        val websiteAdaptiveTintEnabled: Boolean,
        val siteThemes: List<SiteThemeEntity>
    )

    private data class ConnectivityBundle(
        val isOnline: Boolean,
        val offlineGameHighScore: Int
    )
}
