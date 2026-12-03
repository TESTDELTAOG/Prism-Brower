package com.example.browser

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color as AndroidColor
import android.net.Uri
import android.os.Build
import android.util.Log
import android.view.ViewGroup
import android.webkit.CookieManager
import android.webkit.GeolocationPermissions
import android.webkit.PermissionRequest
import android.webkit.URLUtil
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebStorage
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.webkit.WebSettingsCompat
import androidx.webkit.WebViewFeature
import com.example.data.local.SiteThemeEntity
import com.example.model.BrowserEngineId
import com.example.model.ExtensionEffectType
import com.example.model.ForgeExtension
import com.example.model.InstalledExtensionState
import com.example.model.SearchEngineProvider
import com.example.model.SiteFontOption
import com.example.model.SitePermissions
import com.example.model.SiteThemePreset
import com.example.model.StrictSafetyResult
import com.example.model.WebEngineRuntimeMeta
import com.example.model.WebMediaSnapshot
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import org.json.JSONObject
import java.io.File
import java.util.EnumMap

private const val TAG = "WebViewSessionManager"

class WebViewSessionManager(
    appContext: Context,
    private val onUrlVisited: (BrowserEngineId, String, String) -> Unit,
    private val onDownloadRequested: (BrowserEngineId, String, String, String) -> Unit,
    private val onBlockedExternalRedirect: (String) -> Unit,
    private val onBlockedSafetyContent: (BrowserEngineId, String, StrictSafetyResult) -> Unit,
    private val onRequestHardwarePermissions: (PermissionRequest) -> Unit,
    private val onRequestGeolocation: (String, GeolocationPermissions.Callback) -> Unit
) {
    private val context = appContext.applicationContext
    private val archivesDir: File by lazy {
        File(context.filesDir, "archives").apply { mkdirs() }
    }
    private val webViews = EnumMap<BrowserEngineId, WebView>(BrowserEngineId::class.java)
    private val lastLoadedUrls = EnumMap<BrowserEngineId, String>(BrowserEngineId::class.java)

    private val _runtimeMeta = MutableStateFlow(
        BrowserEngineId.entries.associateWith { WebEngineRuntimeMeta() }
    )
    val runtimeMeta: StateFlow<Map<BrowserEngineId, WebEngineRuntimeMeta>> = _runtimeMeta.asStateFlow()

    private val _adaptiveBrandColors = MutableStateFlow<Map<BrowserEngineId, Int?>>(emptyMap())
    val adaptiveBrandColors: StateFlow<Map<BrowserEngineId, Int?>> = _adaptiveBrandColors.asStateFlow()

    private var currentDesktopMode: Boolean = false
    private var currentReaderMode: Boolean = false
    private var currentZoomPercent: Int = 100
    private var currentIncognitoMode: Boolean = false
    private var currentStrictSafetyMode: Boolean = true
    private var currentSearchProvider: SearchEngineProvider = SearchEngineProvider.GOOGLE
    private var currentPermissionsByDomain: Map<String, SitePermissions> = emptyMap()
    private var activeExtensions: List<Pair<ForgeExtension, InstalledExtensionState>> = emptyList()
    private var currentDataSaverEnabled: Boolean = false
    private var currentTrueOledDarkMode: Boolean = false
    private var currentBackgroundAudioEnabled: Boolean = false
    private var currentAdaptiveTintEnabled: Boolean = true
    private var currentSiteThemes: List<SiteThemeEntity> = emptyList()

    fun updateSettings(
        isDesktopMode: Boolean,
        isReaderMode: Boolean,
        zoomPercent: Int,
        isIncognitoMode: Boolean,
        strictSafetyMode: Boolean,
        searchProvider: SearchEngineProvider,
        permissionsByDomain: Map<String, SitePermissions>,
        enabledForgeEffects: List<Pair<ForgeExtension, InstalledExtensionState>>,
        dataSaverEnabled: Boolean = false,
        trueOledDarkMode: Boolean = false,
        backgroundAudioEnabled: Boolean = false,
        websiteAdaptiveTintEnabled: Boolean = true,
        siteThemes: List<SiteThemeEntity> = emptyList()
    ) {
        val uaChanged = currentDesktopMode != isDesktopMode
        val zoomChanged = currentZoomPercent != zoomPercent
        val readerChanged = currentReaderMode != isReaderMode
        val dataSaverChanged = currentDataSaverEnabled != dataSaverEnabled
        val oledChanged = currentTrueOledDarkMode != trueOledDarkMode
        val bgAudioChanged = currentBackgroundAudioEnabled != backgroundAudioEnabled
        val tintChanged = currentAdaptiveTintEnabled != websiteAdaptiveTintEnabled
        val siteThemesChanged = currentSiteThemes != siteThemes
        val extChanged = activeExtensions.map { it.first.id } != enabledForgeEffects.map { it.first.id }

        currentDesktopMode = isDesktopMode
        currentReaderMode = isReaderMode
        currentZoomPercent = zoomPercent
        currentIncognitoMode = isIncognitoMode
        currentStrictSafetyMode = strictSafetyMode
        currentSearchProvider = searchProvider
        currentPermissionsByDomain = permissionsByDomain
        activeExtensions = enabledForgeEffects
        currentDataSaverEnabled = dataSaverEnabled
        currentTrueOledDarkMode = trueOledDarkMode
        currentBackgroundAudioEnabled = backgroundAudioEnabled
        currentAdaptiveTintEnabled = websiteAdaptiveTintEnabled
        currentSiteThemes = siteThemes

        if (!websiteAdaptiveTintEnabled) {
            _adaptiveBrandColors.value = emptyMap()
        }

        val cookieManager = CookieManager.getInstance()
        cookieManager.setAcceptCookie(!isIncognitoMode)

        webViews.forEach { (engineId, wv) ->
            wv.settings.textZoom = zoomPercent
            @Suppress("DEPRECATION")
            wv.settings.saveFormData = !isIncognitoMode
            applyDataSaverToWebView(wv, dataSaverEnabled)
            applyOledDarkToWebView(wv, trueOledDarkMode)
            cookieManager.setAcceptThirdPartyCookies(
                wv,
                !isIncognitoMode && engineId != BrowserEngineId.BRAVE
            )
            val host = runCatching { Uri.parse(wv.url ?: "").host?.removePrefix("www.") }.getOrNull().orEmpty()
            val perms = currentPermissionsByDomain[host]
            if (perms != null) {
                @SuppressLint("SetJavaScriptEnabled")
                wv.settings.javaScriptEnabled = perms.jsEnabled
                wv.settings.setGeolocationEnabled(perms.locationAllowed)
            }
            if (uaChanged) {
                wv.settings.userAgentString = if (isDesktopMode) engineId.desktopUserAgent else engineId.mobileUserAgent
                wv.reload()
            } else if (zoomChanged || readerChanged || extChanged || dataSaverChanged || oledChanged || bgAudioChanged || siteThemesChanged) {
                applyExtensionsAndReaderMode(engineId, wv)
            }
            if (tintChanged && websiteAdaptiveTintEnabled) {
                samplePageBrandColor(engineId, wv)
            }
        }
    }

    @SuppressLint("SetJavaScriptEnabled")
    fun getOrCreateWebView(engineId: BrowserEngineId, initialUrl: String): WebView {
        val existing = webViews[engineId]
        if (existing != null) {
            (existing.parent as? ViewGroup)?.removeView(existing)
            return existing
        }

        val wv = WebView(context).apply {
            settings.apply {
                javaScriptEnabled = true
                domStorageEnabled = true
                databaseEnabled = !currentIncognitoMode
                @Suppress("DEPRECATION")
                saveFormData = !currentIncognitoMode
                builtInZoomControls = true
                displayZoomControls = false
                useWideViewPort = true
                loadWithOverviewMode = true
                setSupportZoom(true)
                mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
                userAgentString = if (currentDesktopMode) engineId.desktopUserAgent else engineId.mobileUserAgent
                textZoom = currentZoomPercent
                allowFileAccess = false
                allowContentAccess = true
                loadsImagesAutomatically = !currentDataSaverEnabled
                blockNetworkImage = currentDataSaverEnabled
                mediaPlaybackRequiresUserGesture = currentDataSaverEnabled
            }
            applyOledDarkToWebView(this, currentTrueOledDarkMode)

            CookieManager.getInstance().setAcceptCookie(!currentIncognitoMode)
            CookieManager.getInstance().setAcceptThirdPartyCookies(
                this,
                !currentIncognitoMode && engineId != BrowserEngineId.BRAVE
            )

            webViewClient = object : WebViewClient() {
                override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean {
                    val uri = request.url
                    val raw = uri.toString()
                    val scheme = uri.scheme?.lowercase()

                    if (scheme == "file") {
                        val isAllowedArchive = isAllowedArchivePath(uri.path)
                        view.settings.allowFileAccess = isAllowedArchive
                        return !isAllowedArchive
                    } else {
                        view.settings.allowFileAccess = false
                    }

                    if (scheme == "http" || scheme == "https") {
                        val safety = ContentSafetyFilter.evaluateInput(raw, currentStrictSafetyMode)
                        if (!safety.allowed) {
                            onBlockedSafetyContent(engineId, raw, safety)
                            return true
                        }
                        val host = uri.host?.removePrefix("www.")?.lowercase().orEmpty()
                        val perms = currentPermissionsByDomain[host]
                        val forceHttps = perms?.httpsOnly ?: true
                        if (forceHttps && scheme == "http") {
                            val upgraded = raw.replaceFirst("http://", "https://")
                            val enforced = ContentSafetyFilter.enforceSafeSearchOnUrl(upgraded, currentSearchProvider, currentStrictSafetyMode)
                            view.loadUrl(enforced)
                            return true
                        }
                        val safeSearchUrl = ContentSafetyFilter.enforceSafeSearchOnUrl(raw, currentSearchProvider, currentStrictSafetyMode)
                        if (safeSearchUrl != raw) {
                            view.loadUrl(safeSearchUrl)
                            return true
                        }
                        return false
                    }

                    if (scheme == "intent") {
                        val fallback = raw.substringAfter("S.browser_fallback_url=", "")
                            .substringBefore(";")
                            .let { Uri.decode(it) }
                        if (fallback.startsWith("http://") || fallback.startsWith("https://")) {
                            val safety = ContentSafetyFilter.evaluateInput(fallback, currentStrictSafetyMode)
                            if (!safety.allowed) {
                                onBlockedSafetyContent(engineId, fallback, safety)
                                return true
                            }
                            view.loadUrl(fallback)
                            return true
                        }
                    }

                    onBlockedExternalRedirect(raw)
                    return true
                }

                override fun onPageStarted(view: WebView, url: String?, favicon: Bitmap?) {
                    val safeUrl = url.orEmpty()
                    updateMeta(engineId) { meta ->
                        meta.copy(
                            isLoading = true,
                            loadProgress = 12,
                            liveUrl = safeUrl,
                            isSecureHttps = safeUrl.startsWith("https://") || safeUrl.startsWith("file://"),
                            lastError = null,
                            canGoBack = view.canGoBack(),
                            canGoForward = view.canGoForward()
                        )
                    }
                }

                override fun onPageFinished(view: WebView, url: String?) {
                    val safeUrl = url ?: view.url.orEmpty()
                    val safeTitle = view.title?.takeIf { it.isNotBlank() } ?: safeUrl
                    updateMeta(engineId) { meta ->
                        meta.copy(
                            isLoading = false,
                            loadProgress = 100,
                            liveUrl = safeUrl,
                            liveTitle = safeTitle,
                            isSecureHttps = safeUrl.startsWith("https://") || safeUrl.startsWith("file://"),
                            canGoBack = view.canGoBack(),
                            canGoForward = view.canGoForward()
                        )
                    }
                    if (safeUrl.startsWith("http")) {
                        onUrlVisited(engineId, safeUrl, safeTitle)
                    }
                    applyExtensionsAndReaderMode(engineId, view)
                    if (currentAdaptiveTintEnabled) {
                        samplePageBrandColor(engineId, view)
                    }
                }

                override fun doUpdateVisitedHistory(view: WebView, url: String?, isReload: Boolean) {
                    val safeUrl = url.orEmpty()
                    updateMeta(engineId) { meta ->
                        meta.copy(
                            liveUrl = safeUrl.ifBlank { meta.liveUrl },
                            isSecureHttps = (safeUrl.ifBlank { meta.liveUrl }).startsWith("https://") ||
                                (safeUrl.ifBlank { meta.liveUrl }).startsWith("file://"),
                            canGoBack = view.canGoBack(),
                            canGoForward = view.canGoForward()
                        )
                    }
                }

                override fun onReceivedError(
                    view: WebView,
                    request: WebResourceRequest,
                    error: WebResourceError
                ) {
                    if (request.isForMainFrame) {
                        val desc = error.description?.toString().orEmpty().ifBlank { "Unable to reach site" }
                        updateMeta(engineId) { meta ->
                            meta.copy(
                                isLoading = false,
                                loadProgress = 100,
                                lastError = desc
                            )
                        }
                    }
                }
            }

            webChromeClient = object : WebChromeClient() {
                override fun onProgressChanged(view: WebView, newProgress: Int) {
                    updateMeta(engineId) { meta ->
                        meta.copy(
                            loadProgress = newProgress.coerceIn(0, 100),
                            isLoading = newProgress < 100,
                            canGoBack = view.canGoBack(),
                            canGoForward = view.canGoForward()
                        )
                    }
                }

                override fun onReceivedTitle(view: WebView, title: String?) {
                    val clean = title?.trim().orEmpty()
                    if (clean.isNotBlank()) {
                        updateMeta(engineId) { meta -> meta.copy(liveTitle = clean) }
                    }
                }

                override fun onPermissionRequest(request: PermissionRequest) {
                    val host = request.origin?.host?.removePrefix("www.")?.lowercase().orEmpty()
                    val perms = currentPermissionsByDomain[host]
                    val wantsVideo = request.resources.contains(PermissionRequest.RESOURCE_VIDEO_CAPTURE)
                    val wantsAudio = request.resources.contains(PermissionRequest.RESOURCE_AUDIO_CAPTURE)
                    val allowedInInspector = (!wantsVideo || perms?.cameraAllowed == true) &&
                        (!wantsAudio || perms?.micAllowed == true)
                    if (!allowedInInspector) {
                        request.deny()
                        return
                    }
                    onRequestHardwarePermissions(request)
                }

                override fun onGeolocationPermissionsShowPrompt(
                    origin: String,
                    callback: GeolocationPermissions.Callback
                ) {
                    val host = runCatching { Uri.parse(origin).host?.removePrefix("www.")?.lowercase() }.getOrNull().orEmpty()
                    val allowed = currentPermissionsByDomain[host]?.locationAllowed ?: false
                    if (!allowed) {
                        callback.invoke(origin, false, false)
                    } else {
                        onRequestGeolocation(origin, callback)
                    }
                }
            }

            setDownloadListener { url, _, contentDisposition, mimeType, _ ->
                val guessedName = URLUtil.guessFileName(url, contentDisposition, mimeType)
                onDownloadRequested(engineId, guessedName, url, mimeType.orEmpty())
            }
        }

        webViews[engineId] = wv
        val target = initialUrl.ifBlank { currentSearchProvider.homeUrl }
        if (target.startsWith("file://")) {
            val allowed = isAllowedArchivePath(Uri.parse(target).path)
            wv.settings.allowFileAccess = allowed
            if (allowed) {
                lastLoadedUrls[engineId] = target
                wv.loadUrl(target)
            }
            return wv
        }
        val safety = ContentSafetyFilter.evaluateInput(target, currentStrictSafetyMode)
        if (!safety.allowed) {
            onBlockedSafetyContent(engineId, target, safety)
        } else {
            lastLoadedUrls[engineId] = target
            wv.loadUrl(target)
        }
        return wv
    }

    fun loadUrl(engineId: BrowserEngineId, url: String, forceReload: Boolean = false) {
        if (url.startsWith("file://")) {
            val allowed = isAllowedArchivePath(Uri.parse(url).path)
            if (!allowed) return
            val wv = webViews[engineId] ?: getOrCreateWebView(engineId, url)
            wv.settings.allowFileAccess = true
            wv.onResume()
            lastLoadedUrls[engineId] = url
            if (forceReload || wv.url != url) {
                wv.loadUrl(url)
            }
            return
        }

        val safety = ContentSafetyFilter.evaluateInput(url, currentStrictSafetyMode)
        if (!safety.allowed) {
            onBlockedSafetyContent(engineId, url, safety)
            return
        }
        val enforcedUrl = ContentSafetyFilter.enforceSafeSearchOnUrl(url, currentSearchProvider, currentStrictSafetyMode)
        val wv = webViews[engineId]
        if (wv == null) {
            lastLoadedUrls[engineId] = enforcedUrl
            val created = getOrCreateWebView(engineId, enforcedUrl)
            lastLoadedUrls[engineId] = enforcedUrl
            if (forceReload) created.loadUrl(enforcedUrl)
            return
        }
        wv.settings.allowFileAccess = false
        wv.onResume()
        val current = wv.url
        if (forceReload || current != enforcedUrl) {
            lastLoadedUrls[engineId] = enforcedUrl
            wv.loadUrl(enforcedUrl)
        }
    }

    fun archiveCurrentPage(engineId: BrowserEngineId, onComplete: (String?, Long) -> Unit) {
        val wv = webViews[engineId]
        if (wv == null) {
            onComplete(null, 0L)
            return
        }
        val targetFile = File(archivesDir, "prism_archive_${System.currentTimeMillis()}.mht")
        runCatching {
            wv.saveWebArchive(targetFile.absolutePath, false) { savedPath ->
                val size = if (!savedPath.isNullOrBlank()) {
                    runCatching { File(savedPath).length() }.getOrDefault(0L)
                } else 0L
                onComplete(savedPath, size)
            }
        }.onFailure {
            onComplete(null, 0L)
        }
    }

    fun scrollToTop(engineId: BrowserEngineId) {
        val wv = webViews[engineId] ?: return
        runCatching {
            wv.evaluateJavascript("window.scrollTo({top: 0, behavior: 'smooth'});", null)
        }
        wv.scrollTo(0, 0)
    }

    fun inspectActiveMedia(engineId: BrowserEngineId, onResult: (WebMediaSnapshot) -> Unit) {
        val wv = webViews[engineId]
        if (wv == null) {
            onResult(WebMediaSnapshot())
            return
        }
        val js = """
            (function(){
              var vids = Array.prototype.slice.call(document.querySelectorAll('video'));
              var auds = Array.prototype.slice.call(document.querySelectorAll('audio'));
              var playing = vids.concat(auds).some(function(m){ return !m.paused && !m.ended; });
              var firstVid = vids.find(function(v){ return !v.paused; }) || vids[0] || null;
              var src = firstVid ? (firstVid.currentSrc || firstVid.src || '') : '';
              return JSON.stringify({
                playing: playing,
                hasVideo: vids.length > 0,
                videoSrc: src,
                title: document.title || '',
                url: location.href || ''
              });
            })();
        """.trimIndent()
        runCatching {
            wv.evaluateJavascript(js) { raw ->
                val snapshot = parseMediaSnapshotJson(raw, wv.title.orEmpty(), wv.url.orEmpty())
                onResult(snapshot)
            }
        }.onFailure {
            onResult(WebMediaSnapshot(pageTitle = wv.title.orEmpty(), pageUrl = wv.url.orEmpty()))
        }
    }

    fun toggleWebMediaPlayback(engineId: BrowserEngineId, play: Boolean) {
        val wv = webViews[engineId] ?: return
        val js = if (play) {
            "document.querySelectorAll('video,audio').forEach(function(m){ try{ m.play(); }catch(e){} });"
        } else {
            "document.querySelectorAll('video,audio').forEach(function(m){ try{ m.pause(); }catch(e){} });"
        }
        runCatching { wv.evaluateJavascript(js, null) }
    }

    fun setAppInBackground(inBackground: Boolean, backgroundAudioEnabled: Boolean) {
        if (inBackground) {
            webViews.forEach { (_, wv) ->
                if (backgroundAudioEnabled) {
                    wv.onResume()
                    injectBackgroundAudioKeepAlive(wv)
                } else {
                    wv.onPause()
                }
            }
        } else {
            webViews.forEach { (_, wv) ->
                wv.onResume()
            }
        }
    }

    fun goBack(engineId: BrowserEngineId): Boolean {
        val wv = webViews[engineId] ?: return false
        return if (wv.canGoBack()) {
            wv.goBack()
            true
        } else {
            false
        }
    }

    fun goForward(engineId: BrowserEngineId): Boolean {
        val wv = webViews[engineId] ?: return false
        return if (wv.canGoForward()) {
            wv.goForward()
            true
        } else {
            false
        }
    }

    fun reloadOrStop(engineId: BrowserEngineId) {
        val wv = webViews[engineId] ?: return
        val loading = _runtimeMeta.value[engineId]?.isLoading == true
        if (loading) {
            wv.stopLoading()
            updateMeta(engineId) { it.copy(isLoading = false, loadProgress = 100) }
        } else {
            wv.reload()
        }
    }

    fun findInPage(engineId: BrowserEngineId, query: String) {
        val wv = webViews[engineId] ?: return
        if (query.isBlank()) {
            wv.clearMatches()
        } else {
            wv.findAllAsync(query)
        }
    }

    fun findNext(engineId: BrowserEngineId, forward: Boolean) {
        webViews[engineId]?.findNext(forward)
    }

    fun clearFindMatches(engineId: BrowserEngineId) {
        webViews[engineId]?.clearMatches()
    }

    fun hibernateInactive(activeIds: Set<BrowserEngineId>, preserveBackgroundAudio: Boolean = false) {
        webViews.forEach { (id, wv) ->
            if (id in activeIds || preserveBackgroundAudio) wv.onResume() else wv.onPause()
        }
    }

    fun burnAndPurgeEngine(engineId: BrowserEngineId) {
        webViews[engineId]?.let { wv ->
            wv.clearCache(true)
            wv.clearFormData()
            wv.clearHistory()
        }
        CookieManager.getInstance().removeSessionCookies(null)
    }

    fun purgeIncognitoData() {
        runCatching {
            val cookieManager = CookieManager.getInstance()
            cookieManager.removeSessionCookies(null)
            cookieManager.removeAllCookies(null)
            cookieManager.flush()
            cookieManager.setAcceptCookie(true)
        }
        runCatching {
            WebStorage.getInstance().deleteAllData()
        }
        webViews.values.forEach { wv ->
            runCatching {
                wv.stopLoading()
                wv.clearCache(true)
                wv.clearFormData()
                wv.clearHistory()
                @Suppress("DEPRECATION")
                wv.settings.saveFormData = true
            }
        }
        lastLoadedUrls.clear()
    }

    fun autofillCredentials(engineId: BrowserEngineId, username: String, password: String): Boolean {
        val wv = webViews[engineId] ?: return false
        val safeUser = JSONObject.quote(username)
        val safePass = JSONObject.quote(password)
        val js = """
            (function() {
              var u = $safeUser;
              var p = $safePass;
              var filled = 0;
              function setNativeValue(el, val) {
                if (!el || !val) return false;
                var setter = Object.getOwnPropertyDescriptor(window.HTMLInputElement.prototype, 'value').set;
                if (setter) setter.call(el, val); else el.value = val;
                el.dispatchEvent(new Event('input', { bubbles: true }));
                el.dispatchEvent(new Event('change', { bubbles: true }));
                return true;
              }
              var userInputs = document.querySelectorAll('input[type="email"],input[name*="user" i],input[name*="email" i],input[id*="user" i],input[id*="email" i],input[autocomplete="username"],input[type="text"]');
              for (var i = 0; i < userInputs.length; i++) {
                var el = userInputs[i];
                if (el.offsetParent !== null) {
                  if (setNativeValue(el, u)) { filled++; break; }
                }
              }
              var passInputs = document.querySelectorAll('input[type="password"]');
              for (var j = 0; j < passInputs.length; j++) {
                var pel = passInputs[j];
                if (setNativeValue(pel, p)) { filled++; break; }
              }
              return filled;
            })();
        """.trimIndent()
        runCatching { wv.evaluateJavascript(js, null) }
        return true
    }

    fun destroyAll() {
        webViews.values.forEach { wv ->
            runCatching {
                (wv.parent as? ViewGroup)?.removeView(wv)
                wv.stopLoading()
                wv.destroy()
            }
        }
        webViews.clear()
    }

    private fun isAllowedArchivePath(rawPath: String?): Boolean {
        if (rawPath.isNullOrBlank()) return false
        return runCatching {
            val fileCanonical = File(rawPath).canonicalPath
            fileCanonical.startsWith(archivesDir.canonicalPath)
        }.getOrDefault(false)
    }

    private fun applyDataSaverToWebView(wv: WebView, enabled: Boolean) {
        wv.settings.loadsImagesAutomatically = !enabled
        wv.settings.blockNetworkImage = enabled
        wv.settings.mediaPlaybackRequiresUserGesture = enabled
    }

    @Suppress("DEPRECATION")
    private fun applyOledDarkToWebView(wv: WebView, enabled: Boolean) {
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                WebViewFeature.isFeatureSupported(WebViewFeature.ALGORITHMIC_DARKENING)
            ) {
                WebSettingsCompat.setAlgorithmicDarkeningAllowed(wv.settings, enabled)
            } else if (WebViewFeature.isFeatureSupported(WebViewFeature.FORCE_DARK)) {
                WebSettingsCompat.setForceDark(
                    wv.settings,
                    if (enabled) WebSettingsCompat.FORCE_DARK_ON else WebSettingsCompat.FORCE_DARK_OFF
                )
            }
        }
    }

    private fun injectBackgroundAudioKeepAlive(wv: WebView) {
        val js = """
            (function(){
              try {
                Object.defineProperty(document, 'hidden', { get: function(){ return false; }, configurable: true });
                Object.defineProperty(document, 'visibilityState', { get: function(){ return 'visible'; }, configurable: true });
              } catch(e){}
            })();
        """.trimIndent()
        runCatching { wv.evaluateJavascript(js, null) }
    }

    private fun samplePageBrandColor(engineId: BrowserEngineId, wv: WebView) {
        val js = """
            (function(){
              try {
                var m = document.querySelector('meta[name="theme-color"]');
                if (m && m.content) return m.content;
                var h = document.querySelector('header, nav');
                var bg = h ? getComputedStyle(h).backgroundColor : getComputedStyle(document.body).backgroundColor;
                return bg || '';
              } catch(e){ return ''; }
            })();
        """.trimIndent()
        runCatching {
            wv.evaluateJavascript(js) { raw ->
                val cleaned = raw?.trim()?.removeSurrounding("\"")?.trim().orEmpty()
                val parsed = parseCssColorToInt(cleaned)
                _adaptiveBrandColors.update { map -> map + (engineId to parsed) }
            }
        }
    }

    private fun parseCssColorToInt(raw: String): Int? {
        if (raw.isBlank() || raw == "null" || raw == "transparent") return null
        return runCatching {
            when {
                raw.startsWith("#") -> {
                    val hex = raw.removePrefix("#")
                    val normalized = when (hex.length) {
                        3 -> "#${hex[0]}${hex[0]}${hex[1]}${hex[1]}${hex[2]}${hex[2]}"
                        6, 8 -> "#$hex"
                        else -> return null
                    }
                    AndroidColor.parseColor(normalized)
                }
                raw.startsWith("rgb") -> {
                    val inside = raw.substringAfter("(").substringBefore(")")
                    val parts = inside.split(",").map { it.trim() }
                    if (parts.size < 3) return null
                    val r = parts[0].toFloatOrNull()?.toInt()?.coerceIn(0, 255) ?: return null
                    val g = parts[1].toFloatOrNull()?.toInt()?.coerceIn(0, 255) ?: return null
                    val b = parts[2].toFloatOrNull()?.toInt()?.coerceIn(0, 255) ?: return null
                    val a = if (parts.size >= 4) parts[3].toFloatOrNull() ?: 1f else 1f
                    if (a <= 0.05f) return null
                    AndroidColor.rgb(r, g, b)
                }
                else -> null
            }
        }.getOrNull()
    }

    private fun parseMediaSnapshotJson(raw: String?, fallbackTitle: String, fallbackUrl: String): WebMediaSnapshot {
        val unquoted = runCatching {
            if (raw != null && raw.startsWith("\"")) JSONObject("{\"v\":$raw}").getString("v") else raw.orEmpty()
        }.getOrDefault(raw.orEmpty())
        return runCatching {
            val obj = JSONObject(unquoted)
            WebMediaSnapshot(
                isPlayingAudioOrVideo = obj.optBoolean("playing", false),
                hasVideoElement = obj.optBoolean("hasVideo", false),
                videoSrcUrl = obj.optString("videoSrc", ""),
                pageTitle = obj.optString("title", fallbackTitle),
                pageUrl = obj.optString("url", fallbackUrl)
            )
        }.getOrDefault(WebMediaSnapshot(pageTitle = fallbackTitle, pageUrl = fallbackUrl))
    }

    private fun matchingSiteThemeForUrl(url: String?): SiteThemeEntity? {
        val host = runCatching { Uri.parse(url.orEmpty()).host?.removePrefix("www.")?.lowercase() }.getOrNull().orEmpty()
        if (host.isBlank()) return null
        return currentSiteThemes.firstOrNull { theme ->
            theme.enabled && (host == theme.domain || host.endsWith(".${theme.domain}"))
        }
    }

    private fun applyExtensionsAndReaderMode(engineId: BrowserEngineId, webView: WebView) {
        val engineEffects = activeExtensions.filter { (_, inst) ->
            inst.enabled && (inst.targetBrowsers.isEmpty() || engineId in inst.targetBrowsers)
        }
        val siteTheme = matchingSiteThemeForUrl(webView.url)
        val scriptBuilder = StringBuilder()

        // Clean any prior Prism Forge / Reader Mode / Site Theme injected style nodes
        scriptBuilder.append(
            """
            (function() {
              var old = document.getElementById('prism-forge-style');
              if (old) old.remove();
              var badge = document.getElementById('prism-dom-inspector');
              if (badge) badge.remove();
              var css = '';
            """.trimIndent()
        )

        if (currentDataSaverEnabled) {
            scriptBuilder.append(
                "try{ document.querySelectorAll('video,audio').forEach(function(m){ if(!m.paused && (m.autoplay || m.muted)){ m.pause(); } }); }catch(e){} "
            )
        }

        if (currentBackgroundAudioEnabled) {
            scriptBuilder.append(
                """
                try {
                  Object.defineProperty(document, 'hidden', { get: function(){ return false; }, configurable: true });
                  Object.defineProperty(document, 'visibilityState', { get: function(){ return 'visible'; }, configurable: true });
                } catch(e){}
                """.trimIndent()
            )
        }

        if (currentReaderMode) {
            scriptBuilder.append(
                """
                css += 'header,nav,aside,footer,iframe,[class*="ad-"],[id*="ad-"],[class*="ads"],[class*="banner"],[class*="promo"],[class*="popup"],[class*="cookie"],[id*="sidebar"],[class*="newsletter"]{display:none !important;} ';
                css += 'html{background:#EDE2C9 !important;} ';
                css += 'body{background:#F5ECD7 !important;color:#3A2B1C !important;font-family:Georgia, "Times New Roman", serif !important;max-width:740px !important;margin:20px auto !important;padding:22px 24px !important;line-height:1.78 !important;font-size:${currentZoomPercent}% !important;border-radius:14px !important;box-shadow:0 4px 28px rgba(58,43,28,0.12) !important;} ';
                css += 'h1,h2,h3,h4{color:#2A1D11 !important;font-weight:700 !important;line-height:1.28 !important;margin-top:1.3em !important;} ';
                css += 'p,li,blockquote{color:#3A2B1C !important;background:transparent !important;} ';
                css += 'a{color:#6E4726 !important;text-decoration:underline !important;} ';
                css += 'img,figure{max-width:100% !important;height:auto !important;border-radius:10px !important;margin:14px 0 !important;} ';
                """.trimIndent()
            )
        } else if (siteTheme != null) {
            val preset = SiteThemePreset.entries.find { it.name == siteTheme.presetKey } ?: SiteThemePreset.NONE
            val bg = if (preset == SiteThemePreset.CUSTOM || preset == SiteThemePreset.NONE) siteTheme.customBgHex else preset.bgHex
            val fg = if (preset == SiteThemePreset.CUSTOM || preset == SiteThemePreset.NONE) siteTheme.customTextHex else preset.textHex
            val accent = if (preset == SiteThemePreset.CUSTOM || preset == SiteThemePreset.NONE) siteTheme.customAccentHex else preset.accentHex
            val font = SiteFontOption.entries.find { it.name == siteTheme.fontOptionKey } ?: SiteFontOption.SITE_DEFAULT
            if (preset != SiteThemePreset.NONE || siteTheme.customBgHex.isNotBlank()) {
                scriptBuilder.append(
                    "css += ${JSONObject.quote("html,body,main,article,section{background-color:$bg !important;color:$fg !important;} a{color:$accent !important;}")}; "
                )
            }
            if (font.cssFamily.isNotBlank()) {
                scriptBuilder.append(
                    "css += ${JSONObject.quote("body,p,li,h1,h2,h3,h4,span{font-family:${font.cssFamily} !important;}")}; "
                )
            }
            if (siteTheme.customCss.isNotBlank()) {
                scriptBuilder.append("css += ${JSONObject.quote(siteTheme.customCss.take(2500))}; ")
            }
        } else if (currentTrueOledDarkMode) {
            val hasAlgoDark = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                WebViewFeature.isFeatureSupported(WebViewFeature.ALGORITHMIC_DARKENING)
            if (hasAlgoDark) {
                scriptBuilder.append("css += 'html,body{background-color:#000000 !important;} '; ")
            } else {
                scriptBuilder.append(
                    "css += 'html{filter:invert(0.95) hue-rotate(180deg) !important;background:#000000 !important;} img,video,picture{filter:invert(1) hue-rotate(180deg) !important;} '; "
                )
            }
        }

        engineEffects.forEach { (ext, _) ->
            when (ext.effectType) {
                ExtensionEffectType.DARK_READER -> {
                    if (!currentReaderMode && !currentTrueOledDarkMode) {
                        scriptBuilder.append(
                            "css += 'html{filter:invert(0.92) hue-rotate(180deg) !important;background:#0b0714 !important;} img,video,picture{filter:invert(1) hue-rotate(180deg) !important;} '; "
                        )
                    }
                }
                ExtensionEffectType.ZEN_FOCUS -> {
                    scriptBuilder.append(
                        "css += 'aside,[class*=\"promo\"],[class*=\"popup\"],[class*=\"cookie\"]{display:none !important;} '; "
                    )
                }
                ExtensionEffectType.TRACKER_SHIELD -> {
                    scriptBuilder.append("try{navigator.sendBeacon=function(){return true;};}catch(e){} ")
                }
                ExtensionEffectType.DEV_INSPECTOR -> {
                    scriptBuilder.append(
                        """
                        try {
                          var d = document.createElement('div');
                          d.id = 'prism-dom-inspector';
                          d.style.cssText = 'position:fixed;bottom:10px;right:10px;z-index:2147483647;background:#130B22ee;color:#C48BF6;border:1px solid #9D5CE6;border-radius:10px;padding:6px 10px;font:11px monospace;pointer-events:none;';
                          d.textContent = 'DOM: ' + document.querySelectorAll('*').length + ' nodes • ' + location.hostname;
                          document.body && document.body.appendChild(d);
                        } catch(e){}
                        """.trimIndent()
                    )
                }
                ExtensionEffectType.CUSTOM_SCRIPT -> {
                    val safeQuoted = JSONObject.quote(ext.scriptBody.take(1500))
                    scriptBuilder.append("console.log('Prism Forge custom script active:', $safeQuoted); ")
                }
            }
        }

        scriptBuilder.append(
            """
              if (css.length > 0 && document.head) {
                var st = document.createElement('style');
                st.id = 'prism-forge-style';
                st.textContent = css;
                document.head.appendChild(st);
              }
            })();
            """.trimIndent()
        )

        runCatching {
            webView.evaluateJavascript(scriptBuilder.toString(), null)
        }.onFailure { err ->
            Log.w(TAG, "Script injection skipped: ${err.message}")
        }
    }

    private fun updateMeta(engineId: BrowserEngineId, transform: (WebEngineRuntimeMeta) -> WebEngineRuntimeMeta) {
        _runtimeMeta.update { map ->
            val current = map[engineId] ?: WebEngineRuntimeMeta()
            map + (engineId to transform(current))
        }
    }
}
