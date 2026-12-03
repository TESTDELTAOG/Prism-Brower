package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.AccentPreset
import com.example.model.AppIconStyle
import com.example.model.DockMode
import com.example.model.GestureAction
import com.example.model.HomeWidgetType
import com.example.model.LayoutSettings
import com.example.model.QuickActionType
import com.example.model.SearchEngineProvider
import com.example.model.TabSwitcherStyle
import com.example.model.ThemeMode
import com.example.model.ToolbarAlignment
import com.example.model.ToolbarButtonType
import com.example.model.UiDensity
import com.example.model.WallpaperMode
import com.example.model.WeatherMood
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray

private val Context.layoutDataStore: DataStore<Preferences> by preferencesDataStore(name = "nexushub_layout_prefs")

class LayoutPreferencesStore(private val context: Context) {
    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val DOCK_MODE = stringPreferencesKey("dock_mode")
        val ACCENT_PRESET = stringPreferencesKey("accent_preset")
        val GLASS_INTENSITY = floatPreferencesKey("glass_intensity")
        val UI_DENSITY = stringPreferencesKey("ui_density")
        val SEARCH_ENGINE = stringPreferencesKey("search_engine")
        val READER_ZOOM_PERCENT = intPreferencesKey("reader_zoom_percent")
        val STRICT_SAFETY_MODE = booleanPreferencesKey("strict_safety_mode")
        val OFFLINE_GAME_HIGH_SCORE = intPreferencesKey("offline_game_high_score")

        val BOTTOM_ADDRESS_BAR = booleanPreferencesKey("bottom_address_bar")
        val QUICK_ACTION_TYPE = stringPreferencesKey("quick_action_type")
        val TOOLBAR_BUTTONS = stringPreferencesKey("toolbar_buttons")
        val TOOLBAR_ALIGNMENT = stringPreferencesKey("toolbar_alignment")
        val DATA_SAVER = booleanPreferencesKey("data_saver")
        val TRUE_OLED_DARK = booleanPreferencesKey("true_oled_dark")
        val BACKGROUND_AUDIO = booleanPreferencesKey("background_audio")
        val AUTO_DESTRUCT_INCOGNITO = booleanPreferencesKey("auto_destruct_incognito")

        val WEBSITE_ADAPTIVE_TINT = booleanPreferencesKey("website_adaptive_tint")
        val TIME_WEATHER_HOME = booleanPreferencesKey("time_weather_home")
        val WEATHER_MOOD = stringPreferencesKey("weather_mood")
        val TAB_SWITCHER_STYLE = stringPreferencesKey("tab_switcher_style")
        val EDGE_SWIPE_LEFT_ACTION = stringPreferencesKey("edge_swipe_left_action")
        val EDGE_SWIPE_RIGHT_ACTION = stringPreferencesKey("edge_swipe_right_action")
        val TOOLBAR_DOUBLE_TAP_ACTION = stringPreferencesKey("toolbar_double_tap_action")
        val TOOLBAR_LONG_PRESS_ACTION = stringPreferencesKey("toolbar_long_press_action")
        val HOME_WIDGET_ORDER = stringPreferencesKey("home_widget_order")
        val ENABLED_HOME_WIDGETS = stringPreferencesKey("enabled_home_widgets")
        val APP_ICON_STYLE = stringPreferencesKey("app_icon_style")
        val WALLPAPER_MODE = stringPreferencesKey("wallpaper_mode")
        val CUSTOM_WALLPAPER_PATH = stringPreferencesKey("custom_wallpaper_path")
        val SLIDESHOW_ALBUM_PATHS = stringPreferencesKey("slideshow_album_paths")
        val SLIDESHOW_INCLUDE_BUILTIN = booleanPreferencesKey("slideshow_include_builtin")
        val SLIDESHOW_INCLUDE_ALBUM = booleanPreferencesKey("slideshow_include_album")
        val SLIDESHOW_INTERVAL_MINUTES = intPreferencesKey("slideshow_interval_minutes")
        val WALLPAPER_DIM_ALPHA = floatPreferencesKey("wallpaper_dim_alpha")
        val BLUR_WALLPAPER_NEWS_MEDIA = booleanPreferencesKey("blur_wallpaper_news_media")
    }

    val settingsFlow: Flow<LayoutSettings> = context.layoutDataStore.data.map { prefs ->
        val defaultSettings = LayoutSettings()
        val themeMode = prefs[Keys.THEME_MODE]?.let { name ->
            ThemeMode.entries.find { it.name == name }
        } ?: defaultSettings.themeMode

        val dockMode = prefs[Keys.DOCK_MODE]?.let { name ->
            DockMode.entries.find { it.name == name }
        } ?: defaultSettings.dockMode

        val accentPreset = prefs[Keys.ACCENT_PRESET]?.let { name ->
            AccentPreset.entries.find { it.name == name }
        } ?: defaultSettings.accentPreset

        val glassIntensity = (prefs[Keys.GLASS_INTENSITY] ?: defaultSettings.glassIntensity).coerceIn(0.45f, 0.96f)

        val density = prefs[Keys.UI_DENSITY]?.let { name ->
            UiDensity.entries.find { it.name == name }
        } ?: defaultSettings.density

        val searchEngine = prefs[Keys.SEARCH_ENGINE]?.let { name ->
            SearchEngineProvider.entries.find { it.name == name }
        } ?: defaultSettings.searchEngine

        val readerZoom = (prefs[Keys.READER_ZOOM_PERCENT] ?: defaultSettings.readerZoomPercent).coerceIn(85, 145)
        val strictSafety = prefs[Keys.STRICT_SAFETY_MODE] ?: defaultSettings.strictSafetyMode

        val bottomBar = prefs[Keys.BOTTOM_ADDRESS_BAR] ?: defaultSettings.bottomAddressBarEnabled
        val quickAction = prefs[Keys.QUICK_ACTION_TYPE]?.let { name ->
            QuickActionType.entries.find { it.name == name }
        } ?: defaultSettings.quickActionType

        val toolbarButtons = prefs[Keys.TOOLBAR_BUTTONS]?.split(",")
            ?.mapNotNull { token -> ToolbarButtonType.entries.find { it.name == token.trim() } }
            ?.distinct()
            ?.takeIf { it.isNotEmpty() }
            ?: defaultSettings.toolbarButtons

        val toolbarAlignment = prefs[Keys.TOOLBAR_ALIGNMENT]?.let { name ->
            ToolbarAlignment.entries.find { it.name == name }
        } ?: defaultSettings.toolbarAlignment

        val dataSaver = prefs[Keys.DATA_SAVER] ?: defaultSettings.dataSaverEnabled
        val trueOledDark = prefs[Keys.TRUE_OLED_DARK] ?: defaultSettings.trueOledDarkMode
        val backgroundAudio = prefs[Keys.BACKGROUND_AUDIO] ?: defaultSettings.backgroundAudioEnabled
        val autoDestructIncognito = prefs[Keys.AUTO_DESTRUCT_INCOGNITO] ?: defaultSettings.autoDestructIncognitoEnabled

        val websiteAdaptiveTint = prefs[Keys.WEBSITE_ADAPTIVE_TINT] ?: defaultSettings.websiteAdaptiveTintEnabled
        val timeWeatherHome = prefs[Keys.TIME_WEATHER_HOME] ?: defaultSettings.timeWeatherReactiveHomeEnabled
        val weatherMood = prefs[Keys.WEATHER_MOOD]?.let { name ->
            WeatherMood.entries.find { it.name == name }
        } ?: defaultSettings.weatherMoodOverride

        val tabSwitcherStyle = prefs[Keys.TAB_SWITCHER_STYLE]?.let { name ->
            TabSwitcherStyle.entries.find { it.name == name }
        } ?: defaultSettings.tabSwitcherStyle

        val edgeLeft = prefs[Keys.EDGE_SWIPE_LEFT_ACTION]?.let { name ->
            GestureAction.entries.find { it.name == name }
        } ?: defaultSettings.edgeSwipeLeftAction

        val edgeRight = prefs[Keys.EDGE_SWIPE_RIGHT_ACTION]?.let { name ->
            GestureAction.entries.find { it.name == name }
        } ?: defaultSettings.edgeSwipeRightAction

        val doubleTap = prefs[Keys.TOOLBAR_DOUBLE_TAP_ACTION]?.let { name ->
            GestureAction.entries.find { it.name == name }
        } ?: defaultSettings.toolbarDoubleTapAction

        val longPress = prefs[Keys.TOOLBAR_LONG_PRESS_ACTION]?.let { name ->
            GestureAction.entries.find { it.name == name }
        } ?: defaultSettings.toolbarLongPressAction

        val parsedWidgetOrder = prefs[Keys.HOME_WIDGET_ORDER]?.split(",")
            ?.mapNotNull { token -> HomeWidgetType.entries.find { it.name == token.trim() } }
            ?.distinct()
            .orEmpty()
        val homeWidgetOrder = (parsedWidgetOrder + HomeWidgetType.entries.filter { it !in parsedWidgetOrder })

        val enabledWidgets = prefs[Keys.ENABLED_HOME_WIDGETS]?.let { raw ->
            if (raw == "NONE") emptySet()
            else raw.split(",").mapNotNull { token -> HomeWidgetType.entries.find { it.name == token.trim() } }.toSet()
        } ?: defaultSettings.enabledHomeWidgets

        val appIconStyle = prefs[Keys.APP_ICON_STYLE]?.let { name ->
            AppIconStyle.entries.find { it.name == name }
        } ?: defaultSettings.appIconStyle

        val wallpaperMode = prefs[Keys.WALLPAPER_MODE]?.let { name ->
            WallpaperMode.entries.find { it.name == name }
        } ?: defaultSettings.wallpaperMode

        val customWallpaperPath = prefs[Keys.CUSTOM_WALLPAPER_PATH] ?: defaultSettings.customWallpaperPath

        val slideshowAlbumPaths = prefs[Keys.SLIDESHOW_ALBUM_PATHS]?.let { raw ->
            runCatching {
                val arr = JSONArray(raw)
                buildList {
                    for (i in 0 until arr.length()) {
                        val path = arr.optString(i)
                        if (path.isNotBlank()) add(path)
                    }
                }.distinct()
            }.getOrNull()
        } ?: defaultSettings.slideshowAlbumPaths

        val slideshowIncludeBuiltIn = prefs[Keys.SLIDESHOW_INCLUDE_BUILTIN] ?: defaultSettings.slideshowIncludeBuiltIn
        val slideshowIncludeAlbum = prefs[Keys.SLIDESHOW_INCLUDE_ALBUM] ?: defaultSettings.slideshowIncludeAlbum
        val slideshowIntervalMinutes = (prefs[Keys.SLIDESHOW_INTERVAL_MINUTES] ?: defaultSettings.slideshowIntervalMinutes).coerceIn(0, 60)
        val wallpaperDimAlpha = (prefs[Keys.WALLPAPER_DIM_ALPHA] ?: defaultSettings.wallpaperDimAlpha).coerceIn(0.20f, 0.85f)
        val blurWallpaperOnNewsMedia = prefs[Keys.BLUR_WALLPAPER_NEWS_MEDIA] ?: defaultSettings.blurWallpaperOnNewsMedia

        LayoutSettings(
            themeMode = themeMode,
            dockMode = dockMode,
            accentPreset = accentPreset,
            glassIntensity = glassIntensity,
            density = density,
            searchEngine = searchEngine,
            readerZoomPercent = readerZoom,
            strictSafetyMode = strictSafety,
            bottomAddressBarEnabled = bottomBar,
            quickActionType = quickAction,
            toolbarButtons = toolbarButtons,
            toolbarAlignment = toolbarAlignment,
            dataSaverEnabled = dataSaver,
            trueOledDarkMode = trueOledDark,
            backgroundAudioEnabled = backgroundAudio,
            autoDestructIncognitoEnabled = autoDestructIncognito,
            websiteAdaptiveTintEnabled = websiteAdaptiveTint,
            timeWeatherReactiveHomeEnabled = timeWeatherHome,
            weatherMoodOverride = weatherMood,
            tabSwitcherStyle = tabSwitcherStyle,
            edgeSwipeLeftAction = edgeLeft,
            edgeSwipeRightAction = edgeRight,
            toolbarDoubleTapAction = doubleTap,
            toolbarLongPressAction = longPress,
            homeWidgetOrder = homeWidgetOrder,
            enabledHomeWidgets = enabledWidgets,
            appIconStyle = appIconStyle,
            wallpaperMode = wallpaperMode,
            customWallpaperPath = customWallpaperPath,
            slideshowAlbumPaths = slideshowAlbumPaths,
            slideshowIncludeBuiltIn = slideshowIncludeBuiltIn,
            slideshowIncludeAlbum = slideshowIncludeAlbum,
            slideshowIntervalMinutes = slideshowIntervalMinutes,
            wallpaperDimAlpha = wallpaperDimAlpha,
            blurWallpaperOnNewsMedia = blurWallpaperOnNewsMedia
        )
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.layoutDataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setDockMode(mode: DockMode) {
        context.layoutDataStore.edit { it[Keys.DOCK_MODE] = mode.name }
    }

    suspend fun setAccentPreset(preset: AccentPreset) {
        context.layoutDataStore.edit { it[Keys.ACCENT_PRESET] = preset.name }
    }

    suspend fun setGlassIntensity(intensity: Float) {
        context.layoutDataStore.edit { it[Keys.GLASS_INTENSITY] = intensity.coerceIn(0.45f, 0.96f) }
    }

    suspend fun setDensity(density: UiDensity) {
        context.layoutDataStore.edit { it[Keys.UI_DENSITY] = density.name }
    }

    suspend fun setSearchEngine(provider: SearchEngineProvider) {
        context.layoutDataStore.edit { it[Keys.SEARCH_ENGINE] = provider.name }
    }

    suspend fun setReaderZoomPercent(percent: Int) {
        context.layoutDataStore.edit { it[Keys.READER_ZOOM_PERCENT] = percent.coerceIn(85, 145) }
    }

    val offlineGameHighScoreFlow: Flow<Int> = context.layoutDataStore.data.map { prefs ->
        (prefs[Keys.OFFLINE_GAME_HIGH_SCORE] ?: 0).coerceAtLeast(0)
    }

    suspend fun setStrictSafetyMode(enabled: Boolean) {
        context.layoutDataStore.edit { it[Keys.STRICT_SAFETY_MODE] = enabled }
    }

    suspend fun setBottomAddressBarEnabled(enabled: Boolean) {
        context.layoutDataStore.edit { it[Keys.BOTTOM_ADDRESS_BAR] = enabled }
    }

    suspend fun setQuickActionType(type: QuickActionType) {
        context.layoutDataStore.edit { it[Keys.QUICK_ACTION_TYPE] = type.name }
    }

    suspend fun setToolbarButtons(buttons: List<ToolbarButtonType>) {
        val clean = buttons.distinct().take(5)
        if (clean.isEmpty()) return
        context.layoutDataStore.edit { it[Keys.TOOLBAR_BUTTONS] = clean.joinToString(",") { b -> b.name } }
    }

    suspend fun setToolbarAlignment(alignment: ToolbarAlignment) {
        context.layoutDataStore.edit { it[Keys.TOOLBAR_ALIGNMENT] = alignment.name }
    }

    suspend fun setDataSaverEnabled(enabled: Boolean) {
        context.layoutDataStore.edit { it[Keys.DATA_SAVER] = enabled }
    }

    suspend fun setTrueOledDarkMode(enabled: Boolean) {
        context.layoutDataStore.edit { it[Keys.TRUE_OLED_DARK] = enabled }
    }

    suspend fun setBackgroundAudioEnabled(enabled: Boolean) {
        context.layoutDataStore.edit { it[Keys.BACKGROUND_AUDIO] = enabled }
    }

    suspend fun setAutoDestructIncognitoEnabled(enabled: Boolean) {
        context.layoutDataStore.edit { it[Keys.AUTO_DESTRUCT_INCOGNITO] = enabled }
    }

    suspend fun setWebsiteAdaptiveTintEnabled(enabled: Boolean) {
        context.layoutDataStore.edit { it[Keys.WEBSITE_ADAPTIVE_TINT] = enabled }
    }

    suspend fun setTimeWeatherReactiveHomeEnabled(enabled: Boolean) {
        context.layoutDataStore.edit { it[Keys.TIME_WEATHER_HOME] = enabled }
    }

    suspend fun setWeatherMoodOverride(mood: WeatherMood) {
        context.layoutDataStore.edit { it[Keys.WEATHER_MOOD] = mood.name }
    }

    suspend fun setTabSwitcherStyle(style: TabSwitcherStyle) {
        context.layoutDataStore.edit { it[Keys.TAB_SWITCHER_STYLE] = style.name }
    }

    suspend fun setEdgeSwipeLeftAction(action: GestureAction) {
        context.layoutDataStore.edit { it[Keys.EDGE_SWIPE_LEFT_ACTION] = action.name }
    }

    suspend fun setEdgeSwipeRightAction(action: GestureAction) {
        context.layoutDataStore.edit { it[Keys.EDGE_SWIPE_RIGHT_ACTION] = action.name }
    }

    suspend fun setToolbarDoubleTapAction(action: GestureAction) {
        context.layoutDataStore.edit { it[Keys.TOOLBAR_DOUBLE_TAP_ACTION] = action.name }
    }

    suspend fun setToolbarLongPressAction(action: GestureAction) {
        context.layoutDataStore.edit { it[Keys.TOOLBAR_LONG_PRESS_ACTION] = action.name }
    }

    suspend fun setHomeWidgetOrder(order: List<HomeWidgetType>) {
        if (order.isEmpty()) return
        context.layoutDataStore.edit { it[Keys.HOME_WIDGET_ORDER] = order.distinct().joinToString(",") { w -> w.name } }
    }

    suspend fun setEnabledHomeWidgets(enabled: Set<HomeWidgetType>) {
        context.layoutDataStore.edit {
            it[Keys.ENABLED_HOME_WIDGETS] = if (enabled.isEmpty()) "NONE" else enabled.joinToString(",") { w -> w.name }
        }
    }

    suspend fun setAppIconStyle(style: AppIconStyle) {
        context.layoutDataStore.edit { it[Keys.APP_ICON_STYLE] = style.name }
    }

    suspend fun setWallpaperMode(mode: WallpaperMode) {
        context.layoutDataStore.edit { it[Keys.WALLPAPER_MODE] = mode.name }
    }

    suspend fun setCustomWallpaperPath(path: String) {
        context.layoutDataStore.edit { it[Keys.CUSTOM_WALLPAPER_PATH] = path }
    }

    suspend fun setSlideshowAlbumPaths(paths: List<String>) {
        context.layoutDataStore.edit {
            it[Keys.SLIDESHOW_ALBUM_PATHS] = JSONArray(paths.distinct()).toString()
        }
    }

    suspend fun setSlideshowIncludeBuiltIn(enabled: Boolean) {
        context.layoutDataStore.edit { it[Keys.SLIDESHOW_INCLUDE_BUILTIN] = enabled }
    }

    suspend fun setSlideshowIncludeAlbum(enabled: Boolean) {
        context.layoutDataStore.edit { it[Keys.SLIDESHOW_INCLUDE_ALBUM] = enabled }
    }

    suspend fun setSlideshowIntervalMinutes(minutes: Int) {
        context.layoutDataStore.edit { it[Keys.SLIDESHOW_INTERVAL_MINUTES] = minutes.coerceIn(0, 60) }
    }

    suspend fun setWallpaperDimAlpha(alpha: Float) {
        context.layoutDataStore.edit { it[Keys.WALLPAPER_DIM_ALPHA] = alpha.coerceIn(0.20f, 0.85f) }
    }

    suspend fun setBlurWallpaperOnNewsMedia(enabled: Boolean) {
        context.layoutDataStore.edit { it[Keys.BLUR_WALLPAPER_NEWS_MEDIA] = enabled }
    }

    suspend fun applyImportedThemeSettings(imported: LayoutSettings) {
        context.layoutDataStore.edit { prefs ->
            prefs[Keys.THEME_MODE] = imported.themeMode.name
            prefs[Keys.DOCK_MODE] = imported.dockMode.name
            prefs[Keys.ACCENT_PRESET] = imported.accentPreset.name
            prefs[Keys.GLASS_INTENSITY] = imported.glassIntensity.coerceIn(0.45f, 0.96f)
            prefs[Keys.UI_DENSITY] = imported.density.name
            prefs[Keys.BOTTOM_ADDRESS_BAR] = imported.bottomAddressBarEnabled
            prefs[Keys.QUICK_ACTION_TYPE] = imported.quickActionType.name
            prefs[Keys.TOOLBAR_BUTTONS] = imported.toolbarButtons.joinToString(",") { it.name }
            prefs[Keys.TOOLBAR_ALIGNMENT] = imported.toolbarAlignment.name
            prefs[Keys.TRUE_OLED_DARK] = imported.trueOledDarkMode
            prefs[Keys.WEBSITE_ADAPTIVE_TINT] = imported.websiteAdaptiveTintEnabled
            prefs[Keys.TIME_WEATHER_HOME] = imported.timeWeatherReactiveHomeEnabled
            prefs[Keys.WEATHER_MOOD] = imported.weatherMoodOverride.name
            prefs[Keys.TAB_SWITCHER_STYLE] = imported.tabSwitcherStyle.name
            prefs[Keys.HOME_WIDGET_ORDER] = imported.homeWidgetOrder.joinToString(",") { it.name }
            prefs[Keys.ENABLED_HOME_WIDGETS] = if (imported.enabledHomeWidgets.isEmpty()) {
                "NONE"
            } else {
                imported.enabledHomeWidgets.joinToString(",") { it.name }
            }
            prefs[Keys.APP_ICON_STYLE] = imported.appIconStyle.name
            prefs[Keys.WALLPAPER_MODE] = imported.wallpaperMode.name
            prefs[Keys.SLIDESHOW_INCLUDE_BUILTIN] = imported.slideshowIncludeBuiltIn
            prefs[Keys.SLIDESHOW_INTERVAL_MINUTES] = imported.slideshowIntervalMinutes.coerceIn(0, 60)
            prefs[Keys.WALLPAPER_DIM_ALPHA] = imported.wallpaperDimAlpha.coerceIn(0.20f, 0.85f)
            prefs[Keys.BLUR_WALLPAPER_NEWS_MEDIA] = imported.blurWallpaperOnNewsMedia
        }
    }

    suspend fun updateOfflineGameHighScore(score: Int) {
        if (score <= 0) return
        context.layoutDataStore.edit { prefs ->
            val current = prefs[Keys.OFFLINE_GAME_HIGH_SCORE] ?: 0
            if (score > current) {
                prefs[Keys.OFFLINE_GAME_HIGH_SCORE] = score
            }
        }
    }
}
