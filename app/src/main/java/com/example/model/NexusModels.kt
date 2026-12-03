package com.example.model

import android.net.Uri
import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color
import com.example.R
import com.example.ui.theme.AccentAmber
import com.example.ui.theme.AccentCyan
import com.example.ui.theme.AccentEmerald
import com.example.ui.theme.AccentIndigo
import com.example.ui.theme.AccentRose
import com.example.ui.theme.ArcViolet
import com.example.ui.theme.BraveOrange
import com.example.ui.theme.ChromeBlue
import com.example.ui.theme.EdgeTeal
import com.example.ui.theme.FirefoxFlame
import com.example.ui.theme.SafariSky

enum class BrowserEngineId(
    val displayName: String,
    val shortCode: String,
    val badgeColor: Color,
    val tagline: String,
    val defaultIsolation: String,
    val mobileUserAgent: String,
    val desktopUserAgent: String
) {
    CHROME(
        displayName = "Blink Core",
        shortCode = "BLK",
        badgeColor = ChromeBlue,
        tagline = "Blink Runtime • Standard Profile",
        defaultIsolation = "Standard Profile",
        mobileUserAgent = "Mozilla/5.0 (Linux; Android 15; Pixel 9 Pro) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Mobile Safari/537.36",
        desktopUserAgent = "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36"
    ),
    EDGE(
        displayName = "Work Sandbox",
        shortCode = "WRK",
        badgeColor = EdgeTeal,
        tagline = "Enterprise Workspaces & SSO Isolation",
        defaultIsolation = "Work Sandbox",
        mobileUserAgent = "Mozilla/5.0 (Linux; Android 15; Pixel 9 Pro) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Mobile Safari/537.36 EdgA/131.0.0.0",
        desktopUserAgent = "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36 Edg/131.0.0.0"
    ),
    BRAVE(
        displayName = "Hardened Shield",
        shortCode = "SHD",
        badgeColor = BraveOrange,
        tagline = "Zero-Cookie Hardened Tracker Blocker",
        defaultIsolation = "Hardened Shield",
        mobileUserAgent = "Mozilla/5.0 (Linux; Android 15; Pixel 9 Pro) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Mobile Safari/537.36",
        desktopUserAgent = "Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36"
    ),
    FIREFOX(
        displayName = "Gecko Container",
        shortCode = "GCK",
        badgeColor = FirefoxFlame,
        tagline = "Gecko Profile • Multi-Account Containers",
        defaultIsolation = "Container Isolated",
        mobileUserAgent = "Mozilla/5.0 (Android 15; Mobile; rv:133.0) Gecko/133.0 Firefox/133.0",
        desktopUserAgent = "Mozilla/5.0 (X11; Linux x86_64; rv:133.0) Gecko/20100101 Firefox/133.0"
    ),
    ARC(
        displayName = "Spatial Studio",
        shortCode = "SPT",
        badgeColor = ArcViolet,
        tagline = "Modular Boosts & Spatial Tabs",
        defaultIsolation = "Space Profile",
        mobileUserAgent = "Mozilla/5.0 (iPhone; CPU iPhone OS 18_1 like Mac OS X) AppleWebKit/605.1.15 (KHTML, like Gecko) Version/18.1 Mobile/15E148 Safari/604.1",
        desktopUserAgent = "Mozilla/5.0 (Macintosh; Intel Mac OS X 14_7) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36"
    ),
    SAFARI(
        displayName = "WebKit Relay",
        shortCode = "WBK",
        badgeColor = SafariSky,
        tagline = "WebKit • Intelligent Tracking Prevention",
        defaultIsolation = "Private Relay",
        mobileUserAgent = "Mozilla/5.0 (iPhone; CPU iPhone OS 18_1 like Mac OS X) AppleWebKit/605.1.15 (KHTML, like Gecko) Version/18.1 Mobile/15E148 Safari/604.1",
        desktopUserAgent = "Mozilla/5.0 (Macintosh; Intel Mac OS X 14_7) AppleWebKit/605.1.15 (KHTML, like Gecko) Version/18.1 Safari/605.1.15"
    )
}

enum class SearchEngineProvider(
    val displayName: String,
    val shortCode: String,
    val badgeColor: Color,
    val homeUrl: String
) {
    GOOGLE("Google", "G", ChromeBlue, "https://www.google.com"),
    DUCKDUCKGO("DuckDuckGo", "DDG", BraveOrange, "https://duckduckgo.com"),
    BRAVE_SEARCH("Brave Search", "BRV", FirefoxFlame, "https://search.brave.com"),
    BING("Bing", "BNG", EdgeTeal, "https://www.bing.com");

    fun buildSearchUrl(query: String, strictSafeSearch: Boolean = true): String {
        val encoded = Uri.encode(query.trim())
        return when (this) {
            GOOGLE -> if (strictSafeSearch) "https://www.google.com/search?q=$encoded&safe=active" else "https://www.google.com/search?q=$encoded"
            DUCKDUCKGO -> if (strictSafeSearch) "https://duckduckgo.com/?q=$encoded&kp=1" else "https://duckduckgo.com/?q=$encoded"
            BRAVE_SEARCH -> if (strictSafeSearch) "https://search.brave.com/search?q=$encoded&safesearch=strict" else "https://search.brave.com/search?q=$encoded"
            BING -> if (strictSafeSearch) "https://www.bing.com/search?q=$encoded&adlt=strict" else "https://www.bing.com/search?q=$encoded"
        }
    }

    fun buildMediaSearchUrl(query: String, filter: MediaFilter, strictSafeSearch: Boolean = true): String {
        val encoded = Uri.encode(query.trim())
        val wantVideos = filter == MediaFilter.VIDEOS
        return when (this) {
            GOOGLE -> {
                val tbm = if (wantVideos) "vid" else "isch"
                val safe = if (strictSafeSearch) "&safe=active" else ""
                "https://www.google.com/search?q=$encoded&tbm=$tbm$safe"
            }
            DUCKDUCKGO -> {
                val ia = if (wantVideos) "videos" else "images"
                val kp = if (strictSafeSearch) "&kp=1" else ""
                "https://duckduckgo.com/?q=$encoded&ia=$ia&iax=$ia$kp"
            }
            BRAVE_SEARCH -> {
                val path = if (wantVideos) "videos" else "images"
                val safe = if (strictSafeSearch) "&safesearch=strict" else ""
                "https://search.brave.com/$path?q=$encoded$safe"
            }
            BING -> {
                val path = if (wantVideos) "videos/search" else "images/search"
                val adlt = if (strictSafeSearch) "&adlt=strict" else ""
                "https://www.bing.com/$path?q=$encoded$adlt"
            }
        }
    }
}

enum class MediaFilter(val label: String) {
    ALL("All Media"),
    IMAGES("Images"),
    VIDEOS("Videos")
}

data class MediaResultItem(
    val id: String,
    val title: String,
    val sourceDomain: String,
    val pageUrl: String,
    val previewImageUrl: String,
    val isVideo: Boolean,
    val durationOrResolution: String,
    val summary: String
)

data class StrictSafetyResult(
    val allowed: Boolean,
    val category: String? = null,
    val reason: String? = null
)

data class VaultAutofillRequest(
    val entryId: Int,
    val siteDomain: String,
    val username: String,
    val decryptedSecret: String
)

data class VoiceAssistantAnswer(
    val transcript: String,
    val spokenReply: String,
    val cardTitle: String,
    val cardBody: String,
    val suggestedSearchQuery: String? = null,
    val suggestedMediaQuery: String? = null
)

enum class EngineStatus(val label: String) {
    ACTIVE("Active"),
    HIBERNATED("Hibernated"),
    HARDENED_PRIVACY("Hardened Privacy")
}

data class BrowserEngineState(
    val id: BrowserEngineId,
    val status: EngineStatus,
    val ramMb: Int,
    val cpuPercent: Float,
    val trackersBlocked: Int,
    val cookiesCount: Int,
    val activeUrl: String,
    val activeTitle: String
)

data class WebEngineRuntimeMeta(
    val canGoBack: Boolean = false,
    val canGoForward: Boolean = false,
    val isLoading: Boolean = false,
    val loadProgress: Int = 100,
    val liveUrl: String = "",
    val liveTitle: String = "",
    val isSecureHttps: Boolean = true,
    val lastError: String? = null
)

data class SitePermissions(
    val domain: String,
    val httpsOnly: Boolean = true,
    val jsEnabled: Boolean = true,
    val cameraAllowed: Boolean = false,
    val micAllowed: Boolean = false,
    val locationAllowed: Boolean = false
)

enum class ThemeMode(val label: String) {
    SYSTEM("System"),
    LIGHT("Light"),
    DARK("Dark")
}

enum class DockMode(val label: String, val subtitle: String) {
    VERTICAL_RAIL("Vertical Space Rail", "Persistent Space & Engine sidebar"),
    TOP_MINIMAL("Top Minimal Bar", "Compact top engine strip for maximum viewport"),
    COMMAND_PALETTE("Command Palette", "Floating quick-action launcher bar")
}

enum class UiDensity(val label: String) {
    COMFORTABLE("Comfortable"),
    COMPACT("Compact")
}

enum class AccentPreset(val label: String, val color: Color) {
    INDIGO("Electric Indigo", AccentIndigo),
    CYAN("Cyber Cyan", AccentCyan),
    EMERALD("Emerald Mint", AccentEmerald),
    ROSE("Crimson Pulse", AccentRose),
    AMBER("Amber Gold", AccentAmber)
}

enum class QuickActionType(val label: String, val shortLabel: String) {
    NEW_TAB("New Tab", "New Tab"),
    VOICE_SEARCH("Voice Search", "Voice"),
    QR_SCANNER("QR Scanner", "Scan QR"),
    REACHABILITY_CURSOR("Reachability Cursor", "Cursor"),
    ARCHIVE_PAGE("Archive Offline", "Archive"),
    TOGGLE_OLED_DARK("True OLED Dark", "OLED"),
    SHARE_PAGE("Share / QR URL", "Share"),
    INCOGNITO_TAB("New Incognito Tab", "Private")
}

enum class ToolbarButtonType(val label: String, val shortLabel: String) {
    BACK_FORWARD("Back / Forward", "Nav"),
    TAB_SWITCHER("Tab Switcher", "Tabs"),
    QUICK_ACTION("Custom Quick Action", "Action"),
    QR_SCANNER("QR Scanner", "Scan"),
    DARK_MODE("True OLED Toggle", "OLED"),
    SHARE("Share & QR Handoff", "Share"),
    READER_MODE("Sepia Reader Mode", "Reader"),
    REACHABILITY("Reachability Cursor", "Cursor"),
    ARCHIVE_PAGE("Save Offline Archive", "Save"),
    AI_COPILOT("Gemini AI Co-Pilot", "AI")
}

enum class ToolbarAlignment(val label: String) {
    RIGHT_HANDED("Right-Handed"),
    LEFT_HANDED("Left-Handed")
}

enum class TabSwitcherStyle(val label: String) {
    COMPACT_LIST("Compact List"),
    VISUAL_CARD_GRID("Card Grid"),
    STACKED_CAROUSEL("Stacked Carousel")
}

enum class GestureAction(val label: String) {
    NONE("Disabled"),
    NEW_INCOGNITO_TAB("New Incognito Tab"),
    TOGGLE_DESKTOP_MODE("Toggle Desktop Mode"),
    SCROLL_TO_TOP("Jump to Top"),
    TOGGLE_READER_MODE("Toggle Reader Mode"),
    OPEN_TAB_SWITCHER("Open Tab Switcher"),
    TRIGGER_BURN_SWITCH("Burn & Switch"),
    TOGGLE_REACHABILITY("Reachability Cursor"),
    ARCHIVE_PAGE("Archive Page Offline")
}

enum class HomeWidgetType(val label: String, val subtitle: String) {
    QUICK_DIAL("Quick Dials", "Pinned visual site shortcuts"),
    SCRATCHPAD("Mini Scratchpad", "Instant note synced locally"),
    POMODORO("Pomodoro Focus", "25m Focus / 5m Break timer"),
    RSS_FEED("Headlines & RSS", "Live curated tech & news strip")
}

enum class AppIconStyle(val label: String, val subtitle: String, val aliasSuffix: String?) {
    PRISM_AURORA("Prism Aurora", "3D Glass Pyramid", null),
    MINIMAL_FLAT("Minimal Flat", "Crisp Geometric", ".LauncherAliasFlat"),
    NEON_CYBER("Neon Cyber", "Electric Cyan Wireframe", ".LauncherAliasNeon"),
    RETRO_SYNTH("Retro Synth", "Sunset Horizon Grid", ".LauncherAliasRetro"),
    MONOCHROME_INK("Monochrome", "Pure OLED Ink", ".LauncherAliasMono")
}

enum class WeatherMood(val label: String) {
    AUTO("Auto Time & Weather"),
    DAWN("Golden Dawn"),
    DAYLIGHT("Crisp Daylight"),
    SUNSET("Amber Sunset"),
    MIDNIGHT("Starlight Midnight"),
    RAIN("Rainy Glass"),
    AURORA("Nordic Aurora")
}

enum class WallpaperMode(val label: String) {
    REACTIVE_MOOD("Reactive Mood"),
    CUSTOM_PHOTO("Custom Photo"),
    SLIDESHOW("Scenery Slideshow")
}

enum class BuiltInScenery(val label: String, @DrawableRes val drawableResId: Int) {
    ALPINE_DAWN("Alpine Dawn", R.drawable.img_scenery_alpine),
    NORDIC_AURORA("Nordic Aurora", R.drawable.img_scenery_aurora),
    MIDNIGHT_COAST("Midnight Coast", R.drawable.img_scenery_coast),
    KYOTO_DUSK("Kyoto Dusk", R.drawable.img_scenery_kyoto),
    DEEP_NEBULA("Deep Nebula", R.drawable.img_scenery_nebula)
}

sealed interface ActiveHomepageWallpaper {
    data object ReactiveMood : ActiveHomepageWallpaper
    data class BuiltInDrawable(val scenery: BuiltInScenery) : ActiveHomepageWallpaper
    data class LocalPhoto(val filePath: String) : ActiveHomepageWallpaper
}

enum class SiteThemePreset(
    val label: String,
    val bgHex: String,
    val textHex: String,
    val accentHex: String
) {
    NONE("Site Default", "", "", ""),
    MIDNIGHT_BLUE("Midnight Blue", "#0B1528", "#E2ECFF", "#60A5FA"),
    AMOLED_CHARCOAL("AMOLED Black", "#000000", "#F3F4F6", "#A78BFA"),
    SOLARIZED_CREAM("Solarized Cream", "#FDF6E3", "#3B3226", "#B58900"),
    EMERALD_TERMINAL("Matrix Terminal", "#06150E", "#D1FAE5", "#10B981"),
    CUSTOM("Custom CSS", "#0F172A", "#F8FAFC", "#38BDF8")
}

enum class SiteFontOption(val label: String, val cssFamily: String) {
    SITE_DEFAULT("Site Default", ""),
    GEORGIA_SERIF("Editorial Serif", "Georgia, 'Times New Roman', serif"),
    PLUS_JAKARTA("Clean Sans", "'Plus Jakarta Sans', system-ui, sans-serif"),
    JETBRAINS_MONO("Monospace", "'JetBrains Mono', monospace")
}

data class ReachabilityCursorState(
    val isEnabled: Boolean = false,
    val normalizedX: Float = 0.5f,
    val normalizedY: Float = 0.22f,
    val scrollMode: Boolean = false,
    val sensitivity: Float = 1.45f
)

data class FloatingVideoState(
    val isVisible: Boolean = false,
    val sourceEngineId: BrowserEngineId = BrowserEngineId.CHROME,
    val url: String = "",
    val title: String = "",
    val offsetX: Float = 24f,
    val offsetY: Float = 120f,
    val widthDp: Float = 250f,
    val heightDp: Float = 152f,
    val isPaused: Boolean = false
)

data class WebMediaSnapshot(
    val isPlayingAudioOrVideo: Boolean = false,
    val hasVideoElement: Boolean = false,
    val videoSrcUrl: String = "",
    val pageTitle: String = "",
    val pageUrl: String = ""
)

data class LayoutSettings(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val dockMode: DockMode = DockMode.VERTICAL_RAIL,
    val accentPreset: AccentPreset = AccentPreset.INDIGO,
    val glassIntensity: Float = 0.85f,
    val density: UiDensity = UiDensity.COMFORTABLE,
    val searchEngine: SearchEngineProvider = SearchEngineProvider.GOOGLE,
    val readerZoomPercent: Int = 100,
    val strictSafetyMode: Boolean = true,
    // Thumb-Friendly Navigation
    val bottomAddressBarEnabled: Boolean = true,
    val quickActionType: QuickActionType = QuickActionType.NEW_TAB,
    val toolbarButtons: List<ToolbarButtonType> = listOf(
        ToolbarButtonType.BACK_FORWARD,
        ToolbarButtonType.TAB_SWITCHER,
        ToolbarButtonType.DARK_MODE,
        ToolbarButtonType.SHARE,
        ToolbarButtonType.QUICK_ACTION
    ),
    val toolbarAlignment: ToolbarAlignment = ToolbarAlignment.RIGHT_HANDED,
    // Data & Battery Savers
    val dataSaverEnabled: Boolean = false,
    val trueOledDarkMode: Boolean = false,
    // Mobile Media & Privacy
    val backgroundAudioEnabled: Boolean = false,
    val autoDestructIncognitoEnabled: Boolean = true,
    // Dynamic Themes & Customizations
    val websiteAdaptiveTintEnabled: Boolean = true,
    val timeWeatherReactiveHomeEnabled: Boolean = true,
    val weatherMoodOverride: WeatherMood = WeatherMood.AUTO,
    val tabSwitcherStyle: TabSwitcherStyle = TabSwitcherStyle.VISUAL_CARD_GRID,
    val edgeSwipeLeftAction: GestureAction = GestureAction.SCROLL_TO_TOP,
    val edgeSwipeRightAction: GestureAction = GestureAction.OPEN_TAB_SWITCHER,
    val toolbarDoubleTapAction: GestureAction = GestureAction.SCROLL_TO_TOP,
    val toolbarLongPressAction: GestureAction = GestureAction.NEW_INCOGNITO_TAB,
    val homeWidgetOrder: List<HomeWidgetType> = HomeWidgetType.entries,
    val enabledHomeWidgets: Set<HomeWidgetType> = setOf(
        HomeWidgetType.QUICK_DIAL,
        HomeWidgetType.POMODORO,
        HomeWidgetType.SCRATCHPAD
    ),
    val appIconStyle: AppIconStyle = AppIconStyle.PRISM_AURORA,
    // Custom Homepage Wallpaper & Slideshow
    val wallpaperMode: WallpaperMode = WallpaperMode.REACTIVE_MOOD,
    val customWallpaperPath: String = "",
    val slideshowAlbumPaths: List<String> = emptyList(),
    val slideshowIncludeBuiltIn: Boolean = true,
    val slideshowIncludeAlbum: Boolean = true,
    val slideshowIntervalMinutes: Int = 5,
    val wallpaperDimAlpha: Float = 0.48f,
    val blurWallpaperOnNewsMedia: Boolean = true
)

enum class ActiveModalSheet {
    NONE,
    TAB_MATRIX,
    ROUTING_RULES,
    POWER_EXTRAS,
    LAYOUT_STUDIO,
    BOOKMARKS,
    HISTORY,
    DOWNLOADS,
    PRISM_FORGE,
    PRISM_VAULT,
    ACCOUNT_PROFILE,
    OFFLINE_ARCHIVES,
    QR_SCANNER
}

enum class AuthProviderType(val label: String) {
    GOOGLE("Google Account"),
    APPLE("Apple Account"),
    GUEST("Guest Mode (Device Only)")
}

data class UserSessionInfo(
    val uid: String? = null,
    val displayName: String = "Guest User",
    val email: String? = null,
    val provider: AuthProviderType = AuthProviderType.GUEST
) {
    val isSignedIn: Boolean get() = uid != null && provider != AuthProviderType.GUEST
}

enum class ForgeCategory(val label: String) {
    ALL("All"),
    PRIVACY("Privacy"),
    PRODUCTIVITY("Productivity"),
    APPEARANCE("Appearance"),
    DEVELOPER("Developer"),
    AI_TOOLS("AI Tools")
}

enum class ExtensionEffectType(val label: String) {
    DARK_READER("Adaptive Night Mode"),
    ZEN_FOCUS("Zen Focus Reader"),
    TRACKER_SHIELD("Deep Tracker Shield"),
    DEV_INSPECTOR("JSON & DOM Inspector"),
    CUSTOM_SCRIPT("Custom User Script")
}

enum class ExtensionReviewStatus(val label: String) {
    PENDING_7_DAY_REVIEW("7-Day AI Review"),
    APPROVED("Verified & Public"),
    REJECTED("Blocked by AI Safety")
}

data class ForgeExtension(
    val id: String,
    val name: String,
    val summary: String,
    val category: ForgeCategory,
    val version: String,
    val creatorUid: String,
    val creatorName: String,
    val compatibleBrowsers: List<BrowserEngineId>,
    val scriptBody: String,
    val effectType: ExtensionEffectType,
    val reviewStatus: ExtensionReviewStatus,
    val aiSafetyPassed: Boolean,
    val aiVerdictReason: String,
    val submittedAtMs: Long,
    val reviewEndsAtMs: Long,
    val installCount: Int,
    val isCuratedBuiltIn: Boolean = false
)

data class InstalledExtensionState(
    val extensionId: String,
    val name: String,
    val enabled: Boolean,
    val targetBrowsers: List<BrowserEngineId>
)

data class ExtensionSafetyVerdict(
    val passed: Boolean,
    val reason: String,
    val flaggedCategories: List<String> = emptyList()
)

enum class PowerExtrasTab(val label: String) {
    CLIPBOARD("Clipboard"),
    SCRATCHPAD("Scratchpad"),
    QR_HANDOFF("QR Handoff"),
    VAULT("Vault")
}

enum class NewsCategory(val label: String) {
    ALL("All"),
    TECH("Tech"),
    AI("AI"),
    WORLD("World"),
    FINANCE("Finance"),
    SCIENCE("Science")
}

data class NewsArticle(
    val id: String,
    val headline: String,
    val summary: String,
    val sourceName: String,
    val readTimeMinutes: Int,
    val category: NewsCategory,
    val url: String,
    val publishedLabel: String,
    val isLiveGrounded: Boolean = false
)

enum class DownloadFileType(val label: String, val extension: String) {
    PDF("PDF Document", "pdf"),
    IMAGE("Image Asset", "png"),
    APK("Android Package", "apk"),
    ZIP("Archive Bundle", "zip"),
    VIDEO("Video Stream", "mp4")
}

enum class DownloadStatus(val label: String) {
    DOWNLOADING("Downloading"),
    PAUSED("Paused"),
    COMPLETED("Completed"),
    FAILED("Cancelled")
}

enum class AiToolTab(val label: String) {
    SYNTHESIZER("Synthesizer"),
    ROUTER("Intent Router"),
    MACRO("Macro Builder"),
    CHAT("Co-Pilot Chat")
}

sealed interface AiUiState<out T> {
    data object Idle : AiUiState<Nothing>
    data object Loading : AiUiState<Nothing>
    data class Streaming(val partialText: String) : AiUiState<Nothing>
    data class Success<T>(val data: T) : AiUiState<T>
    data class Error(val message: String) : AiUiState<Nothing>
}

data class SynthesizerComparisonRow(
    val aspect: String,
    val sourceSummary: String,
    val browserSource: String
)

data class SynthesizerResult(
    val headline: String,
    val verdict: String,
    val comparisons: List<SynthesizerComparisonRow>
)

data class IntentRouterResult(
    val recommendedBrowser: BrowserEngineId,
    val confidencePercent: Int,
    val reason: String,
    val suggestedPrivateMode: Boolean,
    val targetUrl: String
)

data class MacroStep(
    val workspaceName: String,
    val browserId: BrowserEngineId,
    val url: String,
    val title: String,
    val rationale: String
)

data class MacroPlanResult(
    val macroName: String,
    val summary: String,
    val steps: List<MacroStep>
)

data class ChatMessage(
    val id: String,
    val isUser: Boolean,
    val text: String,
    val imageUriString: String? = null,
    val groundingSources: List<String> = emptyList(),
    val usedHighThinking: Boolean = false
)

data class HandoffToastEvent(
    val id: Long,
    val title: String,
    val subtitle: String,
    val isPrivacyBurn: Boolean = false
)

enum class CloudFileKind(val label: String) {
    WALLPAPER("Wallpaper"),
    ARCHIVE("Web Archive"),
    THEME_BACKUP("Theme Backup")
}

data class CloudStoredFileItem(
    val id: String,
    val fileName: String,
    val kind: CloudFileKind,
    val mimeType: String,
    val sizeBytes: Int,
    val updatedAtMs: Long
)

data class CloudSyncState(
    val isSyncing: Boolean = false,
    val lastSyncedAtMs: Long = 0L,
    val statusLabel: String = "Local device only",
    val syncedCountsSummary: String = "",
    val cloudStorageUsedBytes: Long = 0L,
    val lastError: String? = null
)

