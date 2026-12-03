package com.example.ui

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.pm.PackageManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isCtrlPressed
import androidx.compose.ui.input.key.isMetaPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.auth.AuthHelper
import com.example.auth.AuthResult
import com.example.model.ActiveModalSheet
import com.example.model.DockMode
import com.example.model.SiteFontOption
import com.example.model.SiteThemePreset
import com.example.model.ThemeMode
import com.example.model.UserSessionInfo
import com.example.ui.components.AiCoPilotDrawer
import com.example.ui.components.AuthGateScreen
import com.example.ui.components.BrowserEngineAvatar
import com.example.ui.components.BrowserStage
import com.example.ui.components.FloatingCommandPaletteOverlay
import com.example.ui.components.FloatingDownloadProgressPill
import com.example.ui.components.FloatingVideoOverlay
import com.example.ui.components.HandoffToastBanner
import com.example.ui.components.HomeAndNewsPager
import com.example.ui.components.NexusModalHost
import com.example.ui.components.OfflinePrismGameOverlay
import com.example.ui.components.PrismSplashOverlay
import com.example.ui.components.ReachabilityCursorOverlay
import com.example.ui.components.SiteSecurityInspectorDialog
import com.example.ui.components.ThreeDotBrowserMenuSheet
import com.example.ui.components.ThumbNavigationBar
import com.example.ui.components.TopMinimalBar
import com.example.ui.components.VaultAutofillConfirmDialog
import com.example.ui.components.VerticalArcRail
import com.example.ui.components.VoiceAssistantOverlay
import com.example.ui.theme.StatusAmber
import com.example.ui.theme.DeepSpaceGlow
import com.example.ui.theme.LightCanvasBg
import com.example.ui.theme.LightSubtleSurface
import com.example.ui.theme.NexusHubTheme
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.OledPureBlack
import com.example.ui.theme.StatusCrimson
import com.example.ui.theme.StatusCyan
import kotlinx.coroutines.launch

@Composable
fun NexusHubApp(
    viewModel: NexusHubViewModel = viewModel(),
    onRequestSystemPip: () -> Unit = {}
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var showSplash by remember { mutableStateOf(true) }
    var hasPassedAuthGate by remember { mutableStateOf(AuthHelper.currentSessionOrNull() != null) }
    var isAuthenticating by remember { mutableStateOf(false) }
    var authError by remember { mutableStateOf<String?>(null) }

    // Keep Firebase Auth state synced into ViewModel unless Ephemeral Incognito Guest Mode is overriding
    LaunchedEffect(Unit) {
        AuthHelper.authStateFlow().collect { firebaseSession ->
            if (firebaseSession != null) {
                hasPassedAuthGate = true
                if (!viewModel.uiState.value.isIncognitoMode) {
                    viewModel.bindSession(firebaseSession)
                }
            }
        }
    }

    val connectGoogle: () -> Unit = {
        scope.launch {
            isAuthenticating = true
            authError = null
            when (val res = AuthHelper.signInWithGoogle(context, interactiveButtonClick = true)) {
                is AuthResult.Success -> {
                    hasPassedAuthGate = true
                    viewModel.bindSession(res.session)
                }
                AuthResult.Cancelled -> Unit
                is AuthResult.Error -> authError = res.message
            }
            isAuthenticating = false
        }
    }

    val connectApple: () -> Unit = {
        scope.launch {
            isAuthenticating = true
            authError = null
            when (val res = AuthHelper.signInWithApple(context.findActivity())) {
                is AuthResult.Success -> {
                    hasPassedAuthGate = true
                    viewModel.bindSession(res.session)
                }
                AuthResult.Cancelled -> Unit
                is AuthResult.Error -> authError = res.message
            }
            isAuthenticating = false
        }
    }

    val switchToGuest: () -> Unit = {
        authError = null
        hasPassedAuthGate = true
        viewModel.bindSession(UserSessionInfo())
    }

    val signOutToGate: () -> Unit = {
        scope.launch {
            isAuthenticating = true
            AuthHelper.signOut(context) {
                viewModel.detachCloudListeners()
            }
            viewModel.bindSession(UserSessionInfo())
            viewModel.openModalSheet(ActiveModalSheet.NONE)
            hasPassedAuthGate = false
            isAuthenticating = false
        }
    }

    // BackHandler for overlays, WebView back stack, and returning to Home Hub
    BackHandler(
        enabled = state.isOfflineGameOpen ||
            state.isVoiceAssistantOpen ||
            state.isSiteInspectorOpen ||
            state.isThreeDotMenuOpen ||
            state.isAiDrawerOpen ||
            state.isCommandPaletteOpen ||
            state.isCompactRailOpen ||
            state.activeModalSheet != ActiveModalSheet.NONE ||
            !state.isHomeHubVisible
    ) {
        when {
            state.isOfflineGameOpen -> viewModel.closeOfflineGame()
            state.isVoiceAssistantOpen -> viewModel.setVoiceAssistantOpen(false)
            state.isSiteInspectorOpen -> viewModel.setSiteInspectorOpen(false)
            state.isThreeDotMenuOpen -> viewModel.setThreeDotMenuOpen(false)
            state.isCommandPaletteOpen -> viewModel.setCommandPaletteOpen(false)
            state.activeModalSheet != ActiveModalSheet.NONE -> viewModel.openModalSheet(ActiveModalSheet.NONE)
            state.isAiDrawerOpen -> viewModel.setAiDrawerOpen(false)
            state.isCompactRailOpen -> viewModel.setCompactRailOpen(false)
            !state.isHomeHubVisible -> {
                if (!viewModel.goBack()) {
                    viewModel.openHomeHub()
                }
            }
        }
    }

    val adaptiveTintColor = remember(
        state.adaptiveBrandColors,
        state.primaryBrowserId,
        state.layoutSettings.websiteAdaptiveTintEnabled,
        state.isHomeHubVisible
    ) {
        if (!state.isHomeHubVisible && state.layoutSettings.websiteAdaptiveTintEnabled) {
            state.adaptiveBrandColors[state.primaryBrowserId]?.let { Color(it) }
        } else {
            null
        }
    }

    NexusHubTheme(
        accentPreset = state.layoutSettings.accentPreset,
        themeMode = state.layoutSettings.themeMode,
        trueOledDarkMode = state.layoutSettings.trueOledDarkMode,
        adaptiveTintColor = adaptiveTintColor
    ) {
        if (state.isInSystemPip && state.floatingVideo.isVisible) {
            FloatingVideoOverlay(
                state = state.floatingVideo,
                isInSystemPip = true,
                onUpdateBounds = viewModel::updateFloatingVideoBounds,
                onTogglePlayPause = viewModel::toggleFloatingVideoPlayPause,
                onEnterSystemPip = onRequestSystemPip,
                onReturnToTab = viewModel::returnFloatingVideoToTab,
                onClose = viewModel::closeFloatingVideo
            )
            return@NexusHubTheme
        }

        val isDark = state.layoutSettings.trueOledDarkMode || when (state.layoutSettings.themeMode) {
            ThemeMode.SYSTEM -> isSystemInDarkTheme()
            ThemeMode.DARK -> true
            ThemeMode.LIGHT -> false
        }

        val ambientTransition = rememberInfiniteTransition(label = "prismAmbientGlow")
        val ambientPulse by ambientTransition.animateFloat(
            initialValue = 0.08f,
            targetValue = 0.19f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 4800, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "ambientPulse"
        )

        val backgroundBrush = when {
            state.layoutSettings.trueOledDarkMode -> Brush.verticalGradient(listOf(OledPureBlack, OledPureBlack))
            isDark -> Brush.radialGradient(
                colors = listOf(
                    (adaptiveTintColor ?: state.layoutSettings.accentPreset.color).copy(alpha = ambientPulse),
                    DeepSpaceGlow,
                    ObsidianBg
                )
            )
            else -> Brush.verticalGradient(
                colors = listOf(
                    LightCanvasBg,
                    LightSubtleSurface
                )
            )
        }

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .background(backgroundBrush)
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .onPreviewKeyEvent { keyEvent ->
                    if (keyEvent.type == KeyEventType.KeyDown && (keyEvent.isCtrlPressed || keyEvent.isMetaPressed)) {
                        when (keyEvent.key) {
                            Key.K -> {
                                viewModel.setCommandPaletteOpen(!state.isCommandPaletteOpen)
                                true
                            }
                            Key.T -> {
                                viewModel.openNewTab(state.isIncognitoMode)
                                true
                            }
                            Key.L -> {
                                viewModel.setCommandPaletteOpen(true)
                                true
                            }
                            else -> false
                        }
                    } else {
                        false
                    }
                }
        ) {
            val availableWidth = maxWidth
            val isCompactWidth = availableWidth < 600.dp
            val isExpandedWidth = availableWidth >= 840.dp
            val dockMode = state.layoutSettings.dockMode
            val useThumbBottomBar = !state.isHomeHubVisible && isCompactWidth && state.layoutSettings.bottomAddressBarEnabled

            // Subtle breathing aurora orbs in the background (hidden in True OLED pure black mode)
            val accentColor = adaptiveTintColor ?: state.layoutSettings.accentPreset.color
            if (!state.layoutSettings.trueOledDarkMode) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                accentColor.copy(alpha = if (isDark) ambientPulse * 0.65f else ambientPulse * 0.25f),
                                Color.Transparent
                            )
                        ),
                        radius = size.minDimension * 0.55f,
                        center = androidx.compose.ui.geometry.Offset(size.width * 0.16f, size.height * 0.18f)
                    )
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                StatusCyan.copy(alpha = if (isDark) ambientPulse * 0.45f else ambientPulse * 0.18f),
                                Color.Transparent
                            )
                        ),
                        radius = size.minDimension * 0.50f,
                        center = androidx.compose.ui.geometry.Offset(size.width * 0.85f, size.height * 0.82f)
                    )
                }
            }

            AnimatedContent(
                targetState = hasPassedAuthGate,
                transitionSpec = {
                    fadeIn(tween(360)) togetherWith fadeOut(tween(240))
                },
                label = "authToShellFade"
            ) { passedAuth ->
                if (!passedAuth) {
                    AuthGateScreen(
                        isAuthenticating = isAuthenticating,
                        authError = authError,
                        onContinueWithGoogle = connectGoogle,
                        onContinueWithApple = connectApple,
                        onContinueAsGuest = switchToGuest,
                        onClearError = { authError = null }
                    )
                } else {
                    Column(modifier = Modifier.fillMaxSize()) {
                        // Persistent Ephemeral Incognito Guest Banner
                        AnimatedVisibility(
                            visible = state.isIncognitoMode,
                            enter = fadeIn(tween(240)) + expandVertically(),
                            exit = fadeOut(tween(180)) + shrinkVertically()
                        ) {
                        Surface(
                            color = StatusCyan.copy(alpha = 0.18f),
                            border = BorderStroke(1.dp, StatusCyan.copy(alpha = 0.45f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("incognito_status_banner")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.VisibilityOff,
                                        contentDescription = "Incognito Mode",
                                        tint = StatusCyan,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = "Incognito Guest Active • Cookies & history blocked",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = StatusCyan,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                TextButton(
                                    onClick = viewModel::exitIncognitoAndPurge,
                                    modifier = Modifier.testTag("exit_and_purge_incognito_button")
                                ) {
                                    Text(
                                        text = "Exit & Purge",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = StatusCyan
                                    )
                                }
                            }
                        }
                    }

                        // Auto-Destruct Incognito Wipe Confirmation Banner
                        AnimatedVisibility(
                            visible = state.incognitoDestructNotice != null,
                            enter = fadeIn(tween(220)) + expandVertically(),
                            exit = fadeOut(tween(180)) + shrinkVertically()
                        ) {
                            Surface(
                                color = StatusCrimson.copy(alpha = 0.16f),
                                border = BorderStroke(1.dp, StatusCrimson.copy(alpha = 0.45f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("incognito_destruct_notice_banner")
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = state.incognitoDestructNotice.orEmpty(),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = StatusCrimson,
                                        modifier = Modifier.weight(1f),
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    TextButton(onClick = viewModel::dismissIncognitoDestructNotice) {
                                        Text("Dismiss", color = StatusCrimson, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }

                        // Automatic Offline Detection Banner + Endless Mini-Game Prompt
                        AnimatedVisibility(
                            visible = !state.isOnline,
                            enter = fadeIn(tween(260)) + expandVertically(),
                            exit = fadeOut(tween(200)) + shrinkVertically()
                        ) {
                            Surface(
                                color = StatusAmber.copy(alpha = 0.16f),
                                border = BorderStroke(1.dp, StatusAmber.copy(alpha = 0.45f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("offline_status_banner")
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.WifiOff,
                                            contentDescription = "Offline",
                                            tint = StatusAmber,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = "No internet • Play Prism Runner offline!",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = StatusAmber,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        TextButton(
                                            onClick = viewModel::openOfflineGame,
                                            modifier = Modifier.testTag("offline_banner_play_button")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.SportsEsports,
                                                contentDescription = "Play Offline Mini-Game",
                                                tint = StatusAmber,
                                                modifier = Modifier.size(15.dp)
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("Play Game", fontWeight = FontWeight.Bold, color = StatusAmber)
                                        }
                                        TextButton(
                                            onClick = viewModel::retryConnectionAndReload,
                                            modifier = Modifier.testTag("offline_banner_retry_button")
                                        ) {
                                            Text("Retry", fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
                                        }
                                    }
                                }
                            }
                        }

                        // PC-Adaptive Desktop Tab Strip (>= 840.dp when inside Browser Stage)
                        AnimatedVisibility(
                            visible = isExpandedWidth && !state.isHomeHubVisible,
                            enter = fadeIn(tween(240)) + expandVertically(),
                            exit = fadeOut(tween(180)) + shrinkVertically()
                        ) {
                            Surface(
                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.88f),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("desktop_tab_strip")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState())
                                    .padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                state.tabs.take(8).forEach { tab ->
                                    val eng = com.example.model.BrowserEngineId.entries.find { it.name == tab.browserId }
                                        ?: com.example.model.BrowserEngineId.CHROME
                                    val isCurrent = tab.browserId == state.primaryBrowserId.name && tab.isActiveInEngine
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = if (isCurrent) eng.badgeColor.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surfaceVariant,
                                        border = BorderStroke(
                                            1.dp,
                                            if (isCurrent) eng.badgeColor else MaterialTheme.colorScheme.outline
                                        ),
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(10.dp))
                                            .clickable { viewModel.openTabFromMatrix(tab) }
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            BrowserEngineAvatar(engineId = eng, size = 16.dp)
                                            Text(
                                                text = tab.title,
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Medium,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Icon(
                                                imageVector = Icons.Rounded.Close,
                                                contentDescription = "Close tab",
                                                modifier = Modifier
                                                    .size(14.dp)
                                                    .clickable { viewModel.closeTab(tab) }
                                            )
                                        }
                                    }
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Ctrl+K Palette • Ctrl+T New Tab",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    Row(modifier = Modifier.weight(1f).fillMaxWidth()) {
                        AnimatedContent(
                            targetState = state.isHomeHubVisible,
                            transitionSpec = { fadeIn() togetherWith fadeOut() },
                            label = "homeToStage",
                            modifier = Modifier.weight(1f)
                        ) { showHomeHub ->
                            if (showHomeHub) {
                                HomeAndNewsPager(
                                    userSession = state.userSession,
                                    homePagerPage = state.homePagerPage,
                                    omniboxText = state.omniboxText,
                                    matchingRoutePreview = state.matchingRoutePreview,
                                    engines = state.engines,
                                    primaryBrowserId = state.primaryBrowserId,
                                    activeWorkspaceName = state.activeWorkspace?.name ?: "Deep Research",
                                    isIncognitoMode = state.isIncognitoMode,
                                    strictSafetyMode = state.layoutSettings.strictSafetyMode,
                                    selectedSearchEngine = state.layoutSettings.searchEngine,
                                    selectedNewsCategory = state.selectedNewsCategory,
                                    newsArticles = state.newsArticles,
                                    newsRefreshState = state.newsRefreshState,
                                    mediaQuery = state.mediaQuery,
                                    mediaFilter = state.mediaFilter,
                                    mediaResultsState = state.mediaResultsState,
                                    activeDownloadCount = state.activeDownloadCount,
                                    isOnline = state.isOnline,
                                    offlineGameHighScore = state.offlineGameHighScore,
                                    layoutSettings = state.layoutSettings,
                                    activeHomepageWallpaper = state.activeHomepageWallpaper,
                                    quickDials = state.quickDials,
                                    scratchpadNotes = state.scratchpadNotes,
                                    pomodoroSecondsLeft = state.pomodoroSecondsLeft,
                                    pomodoroRunning = state.pomodoroRunning,
                                    pomodoroIsBreak = state.pomodoroIsBreak,
                                    onPageChanged = viewModel::setHomePagerPage,
                                    onOmniboxChange = viewModel::updateOmniboxText,
                                    onSubmitOmnibox = { url -> viewModel.submitOmniboxUrl(url, false) },
                                    onSelectSearchEngine = viewModel::setSearchEngine,
                                    onSelectBrowserAndOpen = { browserId ->
                                        viewModel.switchBrowserEngine(browserId, preserveActiveUrl = false, enterStage = true)
                                    },
                                    onEnterWorkspace = viewModel::openBrowserStage,
                                    onOpenSheet = { sheet -> viewModel.openModalSheet(sheet) },
                                    onBurnAndSwitch = viewModel::triggerBurnAndSwitch,
                                    onToggleIncognitoMode = viewModel::toggleIncognitoMode,
                                    onOpenVoiceAssistant = { viewModel.setVoiceAssistantOpen(true) },
                                    onOpenAiDrawer = { viewModel.setAiDrawerOpen(true) },
                                    onOpenThreeDotMenu = { viewModel.setThreeDotMenuOpen(true) },
                                    onOpenOfflineGame = viewModel::openOfflineGame,
                                    onSelectNewsCategory = viewModel::selectNewsCategory,
                                    onRefreshLiveNews = viewModel::refreshLiveNews,
                                    onOpenNewsArticle = viewModel::openNewsArticle,
                                    onSummarizeNews = { article -> viewModel.summarizeNewsWithGemini(context, article) },
                                    onMediaQueryChange = viewModel::updateMediaQuery,
                                    onSelectMediaFilter = viewModel::selectMediaFilter,
                                    onSearchMedia = { viewModel.searchMedia(state.mediaQuery, state.mediaFilter) },
                                    onOpenMediaResult = viewModel::openMediaResult,
                                    onOpenMediaEngineSearch = { viewModel.openMediaEngineSearch(state.mediaQuery, state.mediaFilter) },
                                    onAddQuickDial = viewModel::addQuickDial,
                                    onDeleteQuickDial = viewModel::deleteQuickDial,
                                    onSaveScratchpad = viewModel::saveScratchpadNote,
                                    onTogglePomodoro = viewModel::togglePomodoroTimer,
                                    onResetPomodoro = viewModel::resetPomodoroTimer,
                                    onSwitchPomodoroPhase = viewModel::switchPomodoroPhase,
                                    onMoveHomeWidget = viewModel::moveHomeWidget
                                )
                            } else {
                                Column(modifier = Modifier.fillMaxSize()) {
                                    if (dockMode == DockMode.TOP_MINIMAL) {
                                        TopMinimalBar(
                                            workspaces = state.workspaces,
                                            activeWorkspaceKey = state.activeWorkspaceKey,
                                            engines = state.engines,
                                            primaryBrowserId = state.primaryBrowserId,
                                            glassIntensity = state.layoutSettings.glassIntensity,
                                            onSelectWorkspace = viewModel::switchWorkspace,
                                            onSelectBrowser = { viewModel.switchBrowserEngine(it) },
                                            onOpenHomeHub = { viewModel.openHomeHub(0) },
                                            onOpenSheet = viewModel::openModalSheet,
                                            onOpenVoiceAssistant = { viewModel.setVoiceAssistantOpen(true) },
                                            onOpenAiDrawer = { viewModel.setAiDrawerOpen(!state.isAiDrawerOpen) },
                                            onOpenCommandPalette = { viewModel.setCommandPaletteOpen(true) }
                                        )
                                    }

                                    Row(modifier = Modifier.weight(1f).fillMaxWidth()) {
                                        if (dockMode == DockMode.VERTICAL_RAIL && !isCompactWidth) {
                                            VerticalArcRail(
                                                workspaces = state.workspaces,
                                                activeWorkspaceKey = state.activeWorkspaceKey,
                                                engines = state.engines,
                                                primaryBrowserId = state.primaryBrowserId,
                                                totalRamMb = state.totalRamMb,
                                                glassIntensity = state.layoutSettings.glassIntensity,
                                                density = state.layoutSettings.density,
                                                isExpandedRail = isExpandedWidth,
                                                onSelectWorkspace = viewModel::switchWorkspace,
                                                onSelectBrowser = { viewModel.switchBrowserEngine(it) },
                                                onOpenHomeHub = { viewModel.openHomeHub(0) },
                                                onOpenSheet = viewModel::openModalSheet,
                                                onOpenVoiceAssistant = { viewModel.setVoiceAssistantOpen(true) },
                                                onOpenAiDrawer = { viewModel.setAiDrawerOpen(!state.isAiDrawerOpen) },
                                                onOpenCommandPalette = { viewModel.setCommandPaletteOpen(true) },
                                                onBurnAndSwitch = viewModel::triggerBurnAndSwitch
                                            )
                                        }

                                        BrowserStage(
                                            isCompactWidth = isCompactWidth,
                                            dockMode = dockMode,
                                            glassIntensity = state.layoutSettings.glassIntensity,
                                            density = state.layoutSettings.density,
                                            engines = state.engines,
                                            primaryEngine = state.primaryEngine,
                                            secondaryEngine = state.secondaryEngine,
                                            primaryRuntimeMeta = state.primaryRuntimeMeta,
                                            secondaryRuntimeMeta = state.secondaryRuntimeMeta,
                                            isSplitViewEnabled = state.isSplitViewEnabled,
                                            omniboxText = state.omniboxText,
                                            matchingRoutePreview = state.matchingRoutePreview,
                                            selectedSearchEngine = state.layoutSettings.searchEngine,
                                            isBurningPrivacy = state.isBurningPrivacy,
                                            activeDownloadCount = state.activeDownloadCount,
                                            isDesktopSiteMode = state.isDesktopSiteMode,
                                            isIncognitoMode = state.isIncognitoMode,
                                            isReaderModeEnabled = state.isReaderModeEnabled,
                                            readerZoomPercent = state.layoutSettings.readerZoomPercent,
                                            strictSafetyMode = state.layoutSettings.strictSafetyMode,
                                            matchingVaultEntry = state.matchingVaultEntryForPrimary,
                                            blockedSafetyPrompt = state.blockedSafetyPrompt,
                                            blockedExternalUrlPrompt = state.blockedExternalUrlPrompt,
                                            isFindInPageOpen = state.isFindInPageOpen,
                                            findInPageQuery = state.findInPageQuery,
                                            isOnline = state.isOnline,
                                            offlineGameHighScore = state.offlineGameHighScore,
                                            hideTopOmnibox = useThumbBottomBar,
                                            adaptiveTintColor = adaptiveTintColor,
                                            trueOledDarkMode = state.layoutSettings.trueOledDarkMode,
                                            edgeSwipeLeftAction = state.layoutSettings.edgeSwipeLeftAction,
                                            edgeSwipeRightAction = state.layoutSettings.edgeSwipeRightAction,
                                            onTriggerGestureAction = viewModel::triggerGestureAction,
                                            getOrCreateWebView = viewModel::getOrCreateWebView,
                                            onOmniboxChange = viewModel::updateOmniboxText,
                                            onSubmitOmnibox = viewModel::submitOmniboxUrl,
                                            onSelectPrimaryBrowser = { viewModel.switchBrowserEngine(it) },
                                            onSelectSecondaryBrowser = viewModel::setSecondaryBrowser,
                                            onGoBack = { viewModel.goBack() },
                                            onGoForward = { viewModel.goForward() },
                                            onReloadOrStop = viewModel::reloadOrStop,
                                            onFindNextInPage = viewModel::findNextInPage,
                                            onToggleSplitView = viewModel::toggleSplitView,
                                            onSwapSplitPanes = viewModel::swapSplitPanes,
                                            onBurnAndSwitch = viewModel::triggerBurnAndSwitch,
                                            onToggleIncognitoMode = viewModel::toggleIncognitoMode,
                                            onToggleReaderMode = viewModel::toggleReaderMode,
                                            onAdjustReaderZoom = viewModel::adjustReaderZoom,
                                            onOpenSiteInspector = { viewModel.setSiteInspectorOpen(true) },
                                            onOpenVoiceAssistant = { viewModel.setVoiceAssistantOpen(true) },
                                            onRequestVaultAutofill = viewModel::requestVaultAutofill,
                                            onOpenHomeHub = { viewModel.openHomeHub(0) },
                                            onOpenThreeDotMenu = { viewModel.setThreeDotMenuOpen(true) },
                                            onFindInPageQueryChange = viewModel::updateFindInPageQuery,
                                            onCloseFindInPage = { viewModel.setFindInPageOpen(false) },
                                            onOpenSheet = viewModel::openModalSheet,
                                            onOpenAiDrawer = { viewModel.setAiDrawerOpen(!state.isAiDrawerOpen) },
                                            onOpenCommandPalette = { viewModel.setCommandPaletteOpen(true) },
                                            onOpenCompactRail = { viewModel.setCompactRailOpen(true) },
                                            onSaveToClipboard = viewModel::addClipboardEntry,
                                            onDismissBlockedSafety = viewModel::dismissBlockedSafetyPrompt,
                                            onAllowExternalRedirect = { viewModel.allowPendingExternalRedirect(context) },
                                            onDismissExternalRedirect = viewModel::dismissPendingExternalRedirect,
                                            onSubmitOfflineGameScore = viewModel::submitOfflineGameScore,
                                            onRetryConnection = viewModel::retryConnectionAndReload,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }

                                    // Thumb-Friendly Bottom Address Bar & Modular Toolbar on Phones
                                    if (useThumbBottomBar) {
                                        ThumbNavigationBar(
                                            omniboxText = state.omniboxText,
                                            primaryEngine = state.primaryEngine,
                                            runtimeMeta = state.primaryRuntimeMeta,
                                            tabsCount = state.tabs.size,
                                            settings = state.layoutSettings,
                                            adaptiveTintColor = adaptiveTintColor,
                                            reachabilityEnabled = state.reachabilityCursor.isEnabled,
                                            isReaderModeEnabled = state.isReaderModeEnabled,
                                            onOmniboxChange = viewModel::updateOmniboxText,
                                            onSubmitOmnibox = { url -> viewModel.submitOmniboxUrl(url, false) },
                                            onSwipeTabDirection = viewModel::cycleTabBySwipe,
                                            onGoBack = { viewModel.goBack() },
                                            onGoForward = { viewModel.goForward() },
                                            onReloadOrStop = viewModel::reloadOrStop,
                                            onTriggerQuickAction = viewModel::triggerQuickAction,
                                            onSelectQuickActionType = viewModel::setQuickActionType,
                                            onTriggerGestureAction = viewModel::triggerGestureAction,
                                            onOpenTabSwitcher = { viewModel.openModalSheet(ActiveModalSheet.TAB_MATRIX) },
                                            onOpenSiteInspector = { viewModel.setSiteInspectorOpen(true) },
                                            onToggleOledDark = { viewModel.setTrueOledDarkMode(!state.layoutSettings.trueOledDarkMode) },
                                            onToggleDataSaver = { viewModel.setDataSaverEnabled(!state.layoutSettings.dataSaverEnabled) },
                                            onToggleReaderMode = viewModel::toggleReaderMode,
                                            onToggleReachability = viewModel::toggleReachabilityCursor,
                                            onArchivePage = viewModel::archiveActivePage,
                                            onOpenAiDrawer = { viewModel.setAiDrawerOpen(!state.isAiDrawerOpen) },
                                            onOpenThreeDotMenu = { viewModel.setThreeDotMenuOpen(true) },
                                            onOpenSheet = viewModel::openModalSheet
                                        )
                                    }
                                }
                            }
                        }

                        // Docked AI Co-Pilot Panel on Expanded Screens
                        AnimatedVisibility(
                            visible = state.isAiDrawerOpen && isExpandedWidth,
                            enter = slideInHorizontally { it } + fadeIn(),
                            exit = slideOutHorizontally { it } + fadeOut()
                        ) {
                            AiCoPilotDrawer(
                                activeTab = state.activeAiTab,
                                tabs = state.tabs,
                                synthesizerState = state.synthesizerState,
                                intentRouterState = state.intentRouterState,
                                macroBuilderState = state.macroBuilderState,
                                chatMessages = state.chatMessages,
                                chatStreamState = state.chatStreamState,
                                pendingImageUri = state.pendingChatImageUri,
                                useSearchGrounding = state.useSearchGrounding,
                                useMapsGrounding = state.useMapsGrounding,
                                useHighThinking = state.useHighThinking,
                                glassIntensity = state.layoutSettings.glassIntensity,
                                onSelectTab = viewModel::selectAiTab,
                                onClose = { viewModel.setAiDrawerOpen(false) },
                                onRunSynthesizer = viewModel::runContextSynthesizer,
                                onRunIntentRouter = viewModel::runSmartIntentRouter,
                                onApplyIntentRoute = viewModel::applyIntentRoute,
                                onRunMacroBuilder = viewModel::runWorkflowMacroBuilder,
                                onExecuteMacroPlan = viewModel::executeMacroPlan,
                                onSelectImageUri = viewModel::setPendingChatImage,
                                onToggleSearchGrounding = viewModel::toggleSearchGrounding,
                                onToggleMapsGrounding = viewModel::toggleMapsGrounding,
                                onToggleHighThinking = viewModel::toggleHighThinking,
                                onSendChatMessage = { msg -> viewModel.sendChatMessage(context, msg) },
                                modifier = Modifier.width(380.dp)
                            )
                        }
                    }
                }
            }
            }

            // Floating Command Palette Bottom Trigger when DockMode == COMMAND_PALETTE (only when thumb bottom bar is not occupying the bottom)
            AnimatedVisibility(
                visible = hasPassedAuthGate && !state.isHomeHubVisible && dockMode == DockMode.COMMAND_PALETTE && !useThumbBottomBar,
                enter = fadeIn(tween(240)) + slideInVertically { it / 2 },
                exit = fadeOut(tween(180)) + slideOutVertically { it / 2 },
                modifier = Modifier.align(Alignment.BottomCenter)
            ) {
                Surface(
                    modifier = Modifier
                        .navigationBarsPadding()
                        .padding(bottom = 12.dp)
                        .clip(RoundedCornerShape(50))
                        .clickable { viewModel.setCommandPaletteOpen(true) }
                        .testTag("floating_palette_pill"),
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.94f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.6f)),
                    tonalElevation = 10.dp
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Rounded.Search, contentDescription = "Open Command Palette", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                        Text("Command Palette (Cmd+K)", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurface)
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = "Gemini AI", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                    }
                }
            }

            // Floating Download Progress Pill (raises above Command Palette pill when needed)
            if (hasPassedAuthGate) {
                FloatingDownloadProgressPill(
                    activeDownloads = state.activeDownloads,
                    onClick = { viewModel.openModalSheet(ActiveModalSheet.DOWNLOADS) },
                    extraBottomPadding = if (!state.isHomeHubVisible && dockMode == DockMode.COMMAND_PALETTE) 76.dp else 56.dp,
                    modifier = Modifier.align(Alignment.BottomCenter)
                )
            }

            // Compact Phone Slide-Over Vertical Arc Rail
            AnimatedVisibility(
                visible = hasPassedAuthGate && !state.isHomeHubVisible && state.isCompactRailOpen && isCompactWidth,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.55f))
                        .clickable { viewModel.setCompactRailOpen(false) }
                ) {
                    VerticalArcRail(
                        workspaces = state.workspaces,
                        activeWorkspaceKey = state.activeWorkspaceKey,
                        engines = state.engines,
                        primaryBrowserId = state.primaryBrowserId,
                        totalRamMb = state.totalRamMb,
                        glassIntensity = state.layoutSettings.glassIntensity,
                        density = state.layoutSettings.density,
                        isExpandedRail = true,
                        onSelectWorkspace = viewModel::switchWorkspace,
                        onSelectBrowser = { viewModel.switchBrowserEngine(it) },
                        onOpenHomeHub = { viewModel.openHomeHub(0) },
                        onOpenSheet = viewModel::openModalSheet,
                        onOpenVoiceAssistant = {
                            viewModel.setCompactRailOpen(false)
                            viewModel.setVoiceAssistantOpen(true)
                        },
                        onOpenAiDrawer = { viewModel.setAiDrawerOpen(true) },
                        onOpenCommandPalette = {
                            viewModel.setCompactRailOpen(false)
                            viewModel.setCommandPaletteOpen(true)
                        },
                        onBurnAndSwitch = {
                            viewModel.setCompactRailOpen(false)
                            viewModel.triggerBurnAndSwitch()
                        },
                        modifier = Modifier
                            .align(Alignment.CenterStart)
                            .clickable(enabled = false) {}
                    )
                }
            }

            // Overlay AI Co-Pilot Drawer on Compact & Medium screens
            AnimatedVisibility(
                visible = hasPassedAuthGate && state.isAiDrawerOpen && !isExpandedWidth,
                enter = slideInHorizontally { it } + fadeIn(),
                exit = slideOutHorizontally { it } + fadeOut()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.55f))
                        .clickable { viewModel.setAiDrawerOpen(false) }
                ) {
                    val drawerWidth = if (isCompactWidth) availableWidth else 400.dp
                    AiCoPilotDrawer(
                        activeTab = state.activeAiTab,
                        tabs = state.tabs,
                        synthesizerState = state.synthesizerState,
                        intentRouterState = state.intentRouterState,
                        macroBuilderState = state.macroBuilderState,
                        chatMessages = state.chatMessages,
                        chatStreamState = state.chatStreamState,
                        pendingImageUri = state.pendingChatImageUri,
                        useSearchGrounding = state.useSearchGrounding,
                        useMapsGrounding = state.useMapsGrounding,
                        useHighThinking = state.useHighThinking,
                        glassIntensity = state.layoutSettings.glassIntensity,
                        onSelectTab = viewModel::selectAiTab,
                        onClose = { viewModel.setAiDrawerOpen(false) },
                        onRunSynthesizer = viewModel::runContextSynthesizer,
                        onRunIntentRouter = viewModel::runSmartIntentRouter,
                        onApplyIntentRoute = viewModel::applyIntentRoute,
                        onRunMacroBuilder = viewModel::runWorkflowMacroBuilder,
                        onExecuteMacroPlan = viewModel::executeMacroPlan,
                        onSelectImageUri = viewModel::setPendingChatImage,
                        onToggleSearchGrounding = viewModel::toggleSearchGrounding,
                        onToggleMapsGrounding = viewModel::toggleMapsGrounding,
                        onToggleHighThinking = viewModel::toggleHighThinking,
                        onSendChatMessage = { msg -> viewModel.sendChatMessage(context, msg) },
                        modifier = Modifier
                            .align(Alignment.CenterEnd)
                            .width(drawerWidth)
                            .clickable(enabled = false) {}
                    )
                }
            }

            // Animated Handoff / Privacy Burn Toast Banner
            HandoffToastBanner(
                event = state.handoffToast,
                onDismiss = viewModel::dismissToast,
                modifier = Modifier.align(Alignment.TopCenter)
            )

            // Three-Dot Browser Menu Bottom Sheet
            ThreeDotBrowserMenuSheet(
                visible = state.isThreeDotMenuOpen,
                activeDownloadCount = state.activeDownloadCount,
                bookmarksCount = state.bookmarks.size,
                archivedCount = state.archivedPages.size,
                isDesktopSiteMode = state.isDesktopSiteMode,
                isIncognitoMode = state.isIncognitoMode,
                isReaderModeEnabled = state.isReaderModeEnabled,
                isDataSaverEnabled = state.layoutSettings.dataSaverEnabled,
                isTrueOledDarkMode = state.layoutSettings.trueOledDarkMode,
                isBackgroundAudioEnabled = state.layoutSettings.backgroundAudioEnabled,
                isReachabilityEnabled = state.reachabilityCursor.isEnabled,
                onDismiss = { viewModel.setThreeDotMenuOpen(false) },
                onNewTab = { privateMode -> viewModel.openNewTab(privateMode) },
                onToggleIncognitoMode = viewModel::toggleIncognitoMode,
                onToggleReaderMode = viewModel::toggleReaderMode,
                onToggleDataSaver = { viewModel.setDataSaverEnabled(!state.layoutSettings.dataSaverEnabled) },
                onToggleTrueOledDark = { viewModel.setTrueOledDarkMode(!state.layoutSettings.trueOledDarkMode) },
                onToggleBackgroundAudio = { viewModel.setBackgroundAudioEnabled(!state.layoutSettings.backgroundAudioEnabled) },
                onToggleReachability = viewModel::toggleReachabilityCursor,
                onArchiveActivePage = viewModel::archiveActivePage,
                onPopOutFloatingVideo = viewModel::popOutFloatingVideo,
                onOpenVoiceAssistant = { viewModel.setVoiceAssistantOpen(true) },
                onOpenOfflineGame = viewModel::openOfflineGame,
                onOpenSheet = viewModel::openModalSheet,
                onToggleFindInPage = {
                    viewModel.openBrowserStage()
                    viewModel.setFindInPageOpen(true)
                },
                onToggleDesktopSite = viewModel::toggleDesktopSiteMode
            )

            // Modals (Tab Matrix, Routing Rules, Power Extras, Settings Studio, Bookmarks, History, Downloads, Offline Archives, QR Scanner, Prism Forge, Prism Vault, Account Profile)
            NexusModalHost(
                activeSheet = state.activeModalSheet,
                userSession = state.userSession,
                isAuthenticating = isAuthenticating,
                authError = authError,
                tabs = state.tabs,
                engines = state.engines,
                routingRules = state.routingRules,
                clipboardEntries = state.clipboardEntries,
                scratchpadNotes = state.scratchpadNotes,
                bookmarks = state.bookmarks,
                historyEntries = state.historyEntries,
                downloads = state.downloads,
                vaultEntries = state.vaultEntries,
                archivedPages = state.archivedPages,
                siteThemes = state.siteThemes,
                exportedThemeCode = viewModel.exportThemeCode(),
                isVaultUnlocked = state.isVaultUnlocked,
                hasVaultPin = state.hasVaultPin,
                isDeviceLockSecure = state.isDeviceLockSecure,
                forgePublicExtensions = state.forgePublicExtensions,
                forgeMySubmissions = state.forgeMySubmissions,
                installedExtensions = state.installedExtensions,
                forgeSubmitState = state.forgeSubmitState,
                autoStripDownloadTrackers = state.autoStripDownloadTrackers,
                defaultDownloadBrowser = state.defaultDownloadBrowser,
                powerExtrasTab = state.powerExtrasTab,
                layoutSettings = state.layoutSettings,
                activeHomepageWallpaper = state.activeHomepageWallpaper,
                cloudSyncState = state.cloudSyncState,
                cloudFiles = state.cloudFiles,
                activeUrl = state.primaryEngine.activeUrl,
                onDismiss = { viewModel.openModalSheet(ActiveModalSheet.NONE) },
                onFocusTab = viewModel::openTabFromMatrix,
                onCloseTab = viewModel::closeTab,
                onHibernateInactive = viewModel::hibernateInactiveBrowsers,
                onAddRoutingRule = viewModel::addRoutingRule,
                onToggleRoutingRule = viewModel::toggleRoutingRule,
                onDeleteRoutingRule = viewModel::deleteRoutingRule,
                onTestRouteUrl = { url -> viewModel.submitOmniboxUrl(url, false) },
                onSelectPowerTab = viewModel::setPowerExtrasTab,
                onAddClipboardEntry = viewModel::addClipboardEntry,
                onDeleteClipboardEntry = viewModel::deleteClipboardEntry,
                onSaveScratchpadNote = viewModel::saveScratchpadNote,
                onDeleteScratchpadNote = viewModel::deleteScratchpadNote,
                onOpenVaultSheet = { viewModel.openModalSheet(ActiveModalSheet.PRISM_VAULT) },
                onCreateVaultDeviceUnlockIntent = viewModel::createVaultDeviceUnlockIntent,
                onVaultDeviceAuthSuccess = viewModel::onVaultDeviceAuthSuccess,
                onSetupVaultPin = viewModel::setupVaultPin,
                onUnlockVaultWithPin = viewModel::unlockVaultWithPin,
                onLockVault = viewModel::lockVault,
                onDecryptVaultSecret = viewModel::decryptVaultSecret,
                onAddVaultEntry = viewModel::addVaultEntry,
                onRequestVaultAutofill = viewModel::requestVaultAutofill,
                onDeleteVaultEntry = viewModel::deleteVaultEntry,
                onInstallOrToggleForgeExtension = viewModel::installOrToggleForgeExtension,
                onToggleInstalledForgeExtension = viewModel::toggleInstalledForgeExtension,
                onUninstallForgeExtension = viewModel::uninstallForgeExtension,
                onSubmitForgeExtension = viewModel::submitForgeExtension,
                onFinalizeForgeExtension = viewModel::finalizeForgeExtension,
                onOpenAccountSheet = { viewModel.openModalSheet(ActiveModalSheet.ACCOUNT_PROFILE) },
                onConnectGoogle = connectGoogle,
                onConnectApple = connectApple,
                onSwitchToGuest = {
                    switchToGuest()
                    viewModel.openModalSheet(ActiveModalSheet.NONE)
                },
                onSignOut = signOutToGate,
                onSetThemeMode = viewModel::setThemeMode,
                onSetDockMode = viewModel::setDockMode,
                onSetAccentPreset = viewModel::setAccentPreset,
                onSetGlassIntensity = viewModel::setGlassIntensity,
                onSetDensity = viewModel::setDensity,
                onSetSearchEngine = viewModel::setSearchEngine,
                onAdjustReaderZoom = viewModel::adjustReaderZoom,
                onSetStrictSafetyMode = viewModel::setStrictSafetyMode,
                onSetBottomAddressBar = viewModel::setBottomAddressBarEnabled,
                onSetQuickAction = viewModel::setQuickActionType,
                onMoveToolbarButton = viewModel::moveToolbarButton,
                onToggleToolbarButton = viewModel::toggleToolbarButton,
                onSetToolbarAlignment = viewModel::setToolbarAlignment,
                onSetTabSwitcherStyle = viewModel::setTabSwitcherStyle,
                onSetDataSaver = viewModel::setDataSaverEnabled,
                onSetTrueOledDark = viewModel::setTrueOledDarkMode,
                onSetBackgroundAudio = viewModel::setBackgroundAudioEnabled,
                onSetAutoDestructIncognito = viewModel::setAutoDestructIncognitoEnabled,
                onSetWebsiteAdaptiveTint = viewModel::setWebsiteAdaptiveTintEnabled,
                onSetTimeWeatherHome = viewModel::setTimeWeatherReactiveHomeEnabled,
                onSetWeatherMood = viewModel::setWeatherMoodOverride,
                onSetWallpaperMode = viewModel::setWallpaperMode,
                onImportCustomWallpaper = viewModel::importCustomWallpaper,
                onClearCustomWallpaper = viewModel::clearCustomWallpaper,
                onAddSlideshowAlbumPhotos = viewModel::addSlideshowAlbumPhotos,
                onRemoveSlideshowAlbumPhoto = viewModel::removeSlideshowAlbumPhoto,
                onSetSlideshowIncludeBuiltIn = viewModel::setSlideshowIncludeBuiltIn,
                onSetSlideshowIncludeAlbum = viewModel::setSlideshowIncludeAlbum,
                onSetSlideshowIntervalMinutes = viewModel::setSlideshowIntervalMinutes,
                onSetWallpaperDimAlpha = viewModel::setWallpaperDimAlpha,
                onSetBlurWallpaperOnNewsMedia = viewModel::setBlurWallpaperOnNewsMedia,
                onShuffleNextWallpaper = viewModel::shuffleNextWallpaper,
                onSetEdgeLeftGesture = viewModel::setEdgeSwipeLeftAction,
                onSetEdgeRightGesture = viewModel::setEdgeSwipeRightAction,
                onSetDoubleTapGesture = viewModel::setToolbarDoubleTapAction,
                onSetLongPressGesture = viewModel::setToolbarLongPressAction,
                onMoveHomeWidget = viewModel::moveHomeWidget,
                onToggleHomeWidget = viewModel::toggleHomeWidget,
                onUpsertSiteTheme = viewModel::upsertSiteTheme,
                onDeleteSiteTheme = viewModel::deleteSiteTheme,
                onApplyAppIcon = { style -> viewModel.applyAppIconStyle(context, style) },
                onImportThemeCode = viewModel::importThemeCode,
                onSyncAllToCloud = viewModel::syncAllToCloudNow,
                onRestoreFromCloud = viewModel::restoreFromCloudNow,
                onBackupWallpaperToCloud = viewModel::backupCurrentWallpaperToCloud,
                onBackupThemeAndArchivesToCloud = viewModel::backupThemeAndArchivesToCloud,
                onRestoreCloudFile = viewModel::restoreCloudFile,
                onDeleteCloudFile = viewModel::deleteCloudFile,
                onArchiveCurrentPage = viewModel::archiveActivePage,
                onOpenArchivedPage = viewModel::openArchivedPage,
                onDeleteArchivedPage = viewModel::deleteArchivedPage,
                onScannedQrUrl = { url -> viewModel.submitOmniboxUrl(url, false) },
                onBookmarkCurrentPage = viewModel::bookmarkCurrentPage,
                onOpenBookmark = viewModel::openBookmark,
                onDeleteBookmark = viewModel::deleteBookmark,
                onOpenHistoryEntry = viewModel::openHistoryEntry,
                onClearHistory = viewModel::clearHistory,
                onToggleAutoStripDownloadTrackers = viewModel::setAutoStripDownloadTrackers,
                onSelectDefaultDownloadBrowser = viewModel::setDefaultDownloadBrowser,
                onStartTestDownload = { name, url, type -> viewModel.startWebDownload(name, url, type) },
                onTogglePauseDownload = viewModel::togglePauseDownload,
                onCancelDownload = viewModel::cancelDownload,
                onRetryDownload = viewModel::retryDownload,
                onRouteDownloadWithBrowser = viewModel::routeDownloadWithBrowser,
                onDeleteDownload = viewModel::deleteDownload
            )

            // Floating Command Palette (Cmd+K)
            if (state.isCommandPaletteOpen) {
                FloatingCommandPaletteOverlay(
                    tabs = state.tabs,
                    engines = state.engines,
                    workspaces = state.workspaces,
                    onDismiss = { viewModel.setCommandPaletteOpen(false) },
                    onSubmitUrl = { url -> viewModel.submitOmniboxUrl(url, false) },
                    onSelectTab = viewModel::openTabFromMatrix,
                    onSelectBrowser = { viewModel.switchBrowserEngine(it) },
                    onSelectWorkspace = viewModel::switchWorkspace,
                    onHibernateInactive = viewModel::hibernateInactiveBrowsers,
                    onBurnAndSwitch = viewModel::triggerBurnAndSwitch,
                    onToggleIncognitoMode = viewModel::toggleIncognitoMode,
                    onToggleReaderMode = viewModel::toggleReaderMode,
                    onOpenVoiceAssistant = { viewModel.setVoiceAssistantOpen(true) },
                    onOpenOfflineGame = viewModel::openOfflineGame,
                    onOpenSheet = { sheet -> viewModel.openModalSheet(sheet) },
                    onOpenAiDrawer = { viewModel.setAiDrawerOpen(true) }
                )
            }

            // Endless Offline Mini-Game Overlay (Prism Runner)
            OfflinePrismGameOverlay(
                visible = state.isOfflineGameOpen,
                isOnline = state.isOnline,
                highScore = state.offlineGameHighScore,
                onSubmitScore = viewModel::submitOfflineGameScore,
                onRetryConnection = viewModel::retryConnectionAndReload,
                onClose = viewModel::closeOfflineGame
            )

            // Voice Assistant Overlay
            VoiceAssistantOverlay(
                visible = state.isVoiceAssistantOpen,
                isListening = state.isVoiceListening,
                isSpeaking = state.isVoiceSpeaking,
                partialTranscript = state.voicePartialTranscript,
                speechError = state.voiceSpeechError,
                answerState = state.voiceAnswerState,
                isRecognitionAvailable = viewModel.isVoiceRecognitionAvailable(),
                onDismiss = { viewModel.setVoiceAssistantOpen(false) },
                onStartListening = viewModel::startVoiceListening,
                onStopListening = viewModel::stopVoiceListening,
                onToggleSpeak = viewModel::toggleSpeakVoiceReply,
                onSubmitTextPrompt = viewModel::submitVoicePrompt,
                onSearchWeb = { q ->
                    viewModel.setVoiceAssistantOpen(false)
                    viewModel.submitOmniboxUrl(q, false)
                },
                onSearchMedia = { q ->
                    viewModel.setVoiceAssistantOpen(false)
                    viewModel.updateMediaQuery(q)
                    viewModel.openHomeHub(2)
                    viewModel.searchMedia(q, state.mediaFilter)
                }
            )

            // Site Security Inspector Dialog + Per-Site Theme Selector
            val activeInspectorDomain = remember(state.primaryEngine.activeUrl) {
                runCatching { android.net.Uri.parse(state.primaryEngine.activeUrl).host?.removePrefix("www.")?.lowercase() }
                    .getOrNull().orEmpty()
            }
            SiteSecurityInspectorDialog(
                visible = state.isSiteInspectorOpen,
                engine = state.primaryEngine,
                isHttps = state.primaryRuntimeMeta.isSecureHttps,
                permissions = state.permissionsForUrl(state.primaryEngine.activeUrl),
                activeSiteTheme = state.siteThemes.firstOrNull { it.domain == activeInspectorDomain },
                onSelectSiteThemePreset = { preset ->
                    if (activeInspectorDomain.isNotBlank()) {
                        viewModel.upsertSiteTheme(
                            domain = activeInspectorDomain,
                            preset = preset,
                            customBgHex = "#0B1120",
                            customTextHex = "#E2E8F0",
                            customAccentHex = "#38BDF8",
                            fontOption = SiteFontOption.SITE_DEFAULT,
                            customCss = ""
                        )
                    }
                },
                onOpenThemeStudio = { viewModel.openModalSheet(ActiveModalSheet.LAYOUT_STUDIO) },
                onUpdatePermissions = viewModel::updateSitePermissions,
                onOpenVault = { viewModel.openModalSheet(ActiveModalSheet.PRISM_VAULT) },
                onDismiss = { viewModel.setSiteInspectorOpen(false) }
            )

            // Explicit Prism Vault Autofill Confirmation Dialog
            VaultAutofillConfirmDialog(
                request = state.pendingVaultAutofill,
                activeDomain = state.primaryEngine.activeUrl.substringAfter("://").substringBefore("/"),
                onConfirm = viewModel::confirmAndExecuteVaultAutofill,
                onDismiss = viewModel::dismissVaultAutofill
            )

            // Global Strict Safety Blocked Dialog when triggered on Home / Media
            if (state.isHomeHubVisible && state.blockedSafetyPrompt != null && !state.blockedSafetyPrompt!!.allowed) {
                AlertDialog(
                    onDismissRequest = viewModel::dismissBlockedSafetyPrompt,
                    icon = { Icon(Icons.Rounded.Shield, contentDescription = "Blocked by Safety Filter", tint = StatusCrimson) },
                    title = { Text("Blocked by Strict Safety Shield", fontWeight = FontWeight.Bold) },
                    text = {
                        Text(
                            state.blockedSafetyPrompt!!.reason
                                ?: "This query or URL was blocked to keep Prism free of inappropriate content, hate speech, and extremism."
                        )
                    },
                    confirmButton = {
                        Button(onClick = viewModel::dismissBlockedSafetyPrompt) {
                            Text("OK")
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = {
                            viewModel.dismissBlockedSafetyPrompt()
                            viewModel.openModalSheet(ActiveModalSheet.LAYOUT_STUDIO)
                        }) {
                            Text("Safety Settings")
                        }
                    }
                )
            }

            // WebView Runtime Permission Prompt (Camera / Microphone / Geolocation)
            WebViewRuntimePermissionHandler(
                pendingPermissionRequest = state.pendingWebPermissionRequest,
                pendingGeoPermission = state.pendingGeoPermission,
                onClearHardwarePermission = viewModel::clearPendingHardwarePermission,
                onClearGeoPermission = viewModel::clearPendingGeoPermission
            )

            // Draggable & Resizable Floating Video Overlay
            FloatingVideoOverlay(
                state = state.floatingVideo,
                isInSystemPip = state.isInSystemPip,
                onUpdateBounds = viewModel::updateFloatingVideoBounds,
                onTogglePlayPause = viewModel::toggleFloatingVideoPlayPause,
                onEnterSystemPip = onRequestSystemPip,
                onReturnToTab = viewModel::returnFloatingVideoToTab,
                onClose = viewModel::closeFloatingVideo
            )

            // One-Handed Reachability Virtual Thumb Trackpad & Floating Cursor
            ReachabilityCursorOverlay(
                state = state.reachabilityCursor,
                onMoveDelta = viewModel::updateReachabilityCursorPosition,
                onToggleScrollMode = viewModel::toggleReachabilityScrollMode,
                onClose = viewModel::toggleReachabilityCursor
            )

            // Launch Splash Overlay featuring glowing Prism glass emblem
            PrismSplashOverlay(
                visible = showSplash,
                iconStyle = state.layoutSettings.appIconStyle,
                trueOledDarkMode = state.layoutSettings.trueOledDarkMode,
                onFinished = { showSplash = false }
            )
        }
    }
}

@Composable
private fun WebViewRuntimePermissionHandler(
    pendingPermissionRequest: android.webkit.PermissionRequest?,
    pendingGeoPermission: Pair<String, android.webkit.GeolocationPermissions.Callback>?,
    onClearHardwarePermission: () -> Unit,
    onClearGeoPermission: () -> Unit
) {
    val context = LocalContext.current

    val hardwareLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        val req = pendingPermissionRequest
        if (req != null) {
            val allGranted = grants.values.all { it }
            if (allGranted) {
                runCatching { req.grant(req.resources) }
            } else {
                runCatching { req.deny() }
            }
        }
        onClearHardwarePermission()
    }

    val geoLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        val geo = pendingGeoPermission
        if (geo != null) {
            geo.second.invoke(geo.first, granted, false)
        }
        onClearGeoPermission()
    }

    if (pendingPermissionRequest != null) {
        val needed = buildList {
            if (android.webkit.PermissionRequest.RESOURCE_VIDEO_CAPTURE in pendingPermissionRequest.resources) {
                add(Manifest.permission.CAMERA)
            }
            if (android.webkit.PermissionRequest.RESOURCE_AUDIO_CAPTURE in pendingPermissionRequest.resources) {
                add(Manifest.permission.RECORD_AUDIO)
            }
        }
        AlertDialog(
            onDismissRequest = {
                runCatching { pendingPermissionRequest.deny() }
                onClearHardwarePermission()
            },
            title = { Text("Allow Site Hardware Access?", fontWeight = FontWeight.Bold) },
            text = {
                Text("${pendingPermissionRequest.origin} is requesting access to camera/microphone inside Prism.")
            },
            confirmButton = {
                Button(onClick = {
                    val missing = needed.filter {
                        ContextCompat.checkSelfPermission(context, it) != PackageManager.PERMISSION_GRANTED
                    }
                    if (missing.isEmpty()) {
                        runCatching { pendingPermissionRequest.grant(pendingPermissionRequest.resources) }
                        onClearHardwarePermission()
                    } else {
                        hardwareLauncher.launch(missing.toTypedArray())
                    }
                }) {
                    Text("Allow")
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    runCatching { pendingPermissionRequest.deny() }
                    onClearHardwarePermission()
                }) {
                    Text("Deny")
                }
            }
        )
    }

    if (pendingGeoPermission != null) {
        AlertDialog(
            onDismissRequest = {
                pendingGeoPermission.second.invoke(pendingGeoPermission.first, false, false)
                onClearGeoPermission()
            },
            title = { Text("Share Approximate Location?", fontWeight = FontWeight.Bold) },
            text = { Text("${pendingGeoPermission.first} wants to access your device location.") },
            confirmButton = {
                Button(onClick = {
                    if (ContextCompat.checkSelfPermission(
                            context,
                            Manifest.permission.ACCESS_COARSE_LOCATION
                        ) == PackageManager.PERMISSION_GRANTED
                    ) {
                        pendingGeoPermission.second.invoke(pendingGeoPermission.first, true, false)
                        onClearGeoPermission()
                    } else {
                        geoLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
                    }
                }) {
                    Text("Allow")
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    pendingGeoPermission.second.invoke(pendingGeoPermission.first, false, false)
                    onClearGeoPermission()
                }) {
                    Text("Deny")
                }
            }
        )
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
