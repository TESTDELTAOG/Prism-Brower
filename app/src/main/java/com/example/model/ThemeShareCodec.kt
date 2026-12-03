package com.example.model

import android.util.Base64
import org.json.JSONArray
import org.json.JSONObject

object ThemeShareCodec {
    private const val PREFIX = "PRISM1:"

    fun encode(settings: LayoutSettings): String {
        val obj = JSONObject().apply {
            put("v", 1)
            put("themeMode", settings.themeMode.name)
            put("dockMode", settings.dockMode.name)
            put("accent", settings.accentPreset.name)
            put("glass", settings.glassIntensity.toDouble())
            put("density", settings.density.name)
            put("bottomBar", settings.bottomAddressBarEnabled)
            put("quickAction", settings.quickActionType.name)
            put("toolbarButtons", JSONArray(settings.toolbarButtons.map { it.name }))
            put("toolbarAlign", settings.toolbarAlignment.name)
            put("oledDark", settings.trueOledDarkMode)
            put("adaptiveTint", settings.websiteAdaptiveTintEnabled)
            put("weatherReactive", settings.timeWeatherReactiveHomeEnabled)
            put("weatherMood", settings.weatherMoodOverride.name)
            put("tabStyle", settings.tabSwitcherStyle.name)
            put("widgetOrder", JSONArray(settings.homeWidgetOrder.map { it.name }))
            put("widgetsEnabled", JSONArray(settings.enabledHomeWidgets.map { it.name }))
            put("appIcon", settings.appIconStyle.name)
            put("wallpaperMode", settings.wallpaperMode.name)
            put("slideshowBuiltIn", settings.slideshowIncludeBuiltIn)
            put("slideshowInterval", settings.slideshowIntervalMinutes)
            put("wallpaperDim", settings.wallpaperDimAlpha.toDouble())
            put("wallpaperBlurNews", settings.blurWallpaperOnNewsMedia)
        }
        val bytes = obj.toString().toByteArray(Charsets.UTF_8)
        val b64 = Base64.encodeToString(bytes, Base64.URL_SAFE or Base64.NO_WRAP or Base64.NO_PADDING)
        return "$PREFIX$b64"
    }

    fun decode(rawInput: String, fallback: LayoutSettings): LayoutSettings? {
        val trimmed = rawInput.trim()
        if (trimmed.isBlank()) return null
        val jsonStr = try {
            when {
                trimmed.startsWith(PREFIX) -> {
                    val payload = trimmed.removePrefix(PREFIX)
                    String(Base64.decode(payload, Base64.URL_SAFE or Base64.NO_WRAP or Base64.NO_PADDING), Charsets.UTF_8)
                }
                trimmed.startsWith("{") -> trimmed
                else -> {
                    String(Base64.decode(trimmed, Base64.URL_SAFE or Base64.NO_WRAP or Base64.NO_PADDING), Charsets.UTF_8)
                }
            }
        } catch (_: Exception) {
            return null
        }

        return try {
            val obj = JSONObject(jsonStr)
            val themeMode = ThemeMode.entries.find { it.name == obj.optString("themeMode") } ?: fallback.themeMode
            val dockMode = DockMode.entries.find { it.name == obj.optString("dockMode") } ?: fallback.dockMode
            val accent = AccentPreset.entries.find { it.name == obj.optString("accent") } ?: fallback.accentPreset
            val glass = obj.optDouble("glass", fallback.glassIntensity.toDouble()).toFloat().coerceIn(0.45f, 0.96f)
            val density = UiDensity.entries.find { it.name == obj.optString("density") } ?: fallback.density
            val bottomBar = obj.optBoolean("bottomBar", fallback.bottomAddressBarEnabled)
            val quickAction = QuickActionType.entries.find { it.name == obj.optString("quickAction") } ?: fallback.quickActionType
            val toolbarAlign = ToolbarAlignment.entries.find { it.name == obj.optString("toolbarAlign") } ?: fallback.toolbarAlignment
            val oledDark = obj.optBoolean("oledDark", fallback.trueOledDarkMode)
            val adaptiveTint = obj.optBoolean("adaptiveTint", fallback.websiteAdaptiveTintEnabled)
            val weatherReactive = obj.optBoolean("weatherReactive", fallback.timeWeatherReactiveHomeEnabled)
            val weatherMood = WeatherMood.entries.find { it.name == obj.optString("weatherMood") } ?: fallback.weatherMoodOverride
            val tabStyle = TabSwitcherStyle.entries.find { it.name == obj.optString("tabStyle") } ?: fallback.tabSwitcherStyle
            val appIcon = AppIconStyle.entries.find { it.name == obj.optString("appIcon") } ?: fallback.appIconStyle
            val wallpaperMode = WallpaperMode.entries.find { it.name == obj.optString("wallpaperMode") } ?: fallback.wallpaperMode
            val slideshowBuiltIn = obj.optBoolean("slideshowBuiltIn", fallback.slideshowIncludeBuiltIn)
            val slideshowInterval = obj.optInt("slideshowInterval", fallback.slideshowIntervalMinutes).coerceIn(0, 60)
            val wallpaperDim = obj.optDouble("wallpaperDim", fallback.wallpaperDimAlpha.toDouble()).toFloat().coerceIn(0.20f, 0.85f)
            val wallpaperBlurNews = obj.optBoolean("wallpaperBlurNews", fallback.blurWallpaperOnNewsMedia)

            val toolbarArr = obj.optJSONArray("toolbarButtons")
            val toolbarButtons = buildList {
                if (toolbarArr != null) {
                    for (i in 0 until toolbarArr.length()) {
                        ToolbarButtonType.entries.find { it.name == toolbarArr.optString(i) }?.let { add(it) }
                    }
                }
            }.distinct().take(5).ifEmpty { fallback.toolbarButtons }

            val orderArr = obj.optJSONArray("widgetOrder")
            val parsedOrder = buildList {
                if (orderArr != null) {
                    for (i in 0 until orderArr.length()) {
                        HomeWidgetType.entries.find { it.name == orderArr.optString(i) }?.let { add(it) }
                    }
                }
            }.distinct()
            val widgetOrder = (parsedOrder + HomeWidgetType.entries.filter { it !in parsedOrder })

            val enabledArr = obj.optJSONArray("widgetsEnabled")
            val enabledWidgets = if (enabledArr != null) {
                buildSet {
                    for (i in 0 until enabledArr.length()) {
                        HomeWidgetType.entries.find { it.name == enabledArr.optString(i) }?.let { add(it) }
                    }
                }
            } else fallback.enabledHomeWidgets

            fallback.copy(
                themeMode = themeMode,
                dockMode = dockMode,
                accentPreset = accent,
                glassIntensity = glass,
                density = density,
                bottomAddressBarEnabled = bottomBar,
                quickActionType = quickAction,
                toolbarButtons = toolbarButtons,
                toolbarAlignment = toolbarAlign,
                trueOledDarkMode = oledDark,
                websiteAdaptiveTintEnabled = adaptiveTint,
                timeWeatherReactiveHomeEnabled = weatherReactive,
                weatherMoodOverride = weatherMood,
                tabSwitcherStyle = tabStyle,
                homeWidgetOrder = widgetOrder,
                enabledHomeWidgets = enabledWidgets,
                appIconStyle = appIcon,
                wallpaperMode = wallpaperMode,
                slideshowIncludeBuiltIn = slideshowBuiltIn,
                slideshowIntervalMinutes = slideshowInterval,
                wallpaperDimAlpha = wallpaperDim,
                blurWallpaperOnNewsMedia = wallpaperBlurNews
            )
        } catch (_: Exception) {
            null
        }
    }
}
