package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Collections
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Newspaper
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material.icons.rounded.Workspaces
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.local.QuickDialEntity
import com.example.data.local.RoutingRuleEntity
import com.example.data.local.ScratchpadNoteEntity
import com.example.model.ActiveHomepageWallpaper
import com.example.model.ActiveModalSheet
import com.example.model.AiUiState
import com.example.model.BrowserEngineId
import com.example.model.BrowserEngineState
import com.example.model.EngineStatus
import com.example.model.LayoutSettings
import com.example.model.MediaFilter
import com.example.model.MediaResultItem
import com.example.model.NewsArticle
import com.example.model.NewsCategory
import com.example.model.SearchEngineProvider
import com.example.model.UserSessionInfo
import com.example.ui.theme.BraveOrange
import com.example.ui.theme.ChromeBlue
import com.example.ui.theme.EdgeTeal
import com.example.ui.theme.StatusAmber
import com.example.ui.theme.StatusCrimson
import com.example.ui.theme.StatusCyan
import com.example.ui.theme.StatusEmerald
import kotlinx.coroutines.launch
import java.io.File

@Composable
fun HomeAndNewsPager(
    userSession: UserSessionInfo,
    homePagerPage: Int,
    omniboxText: String,
    matchingRoutePreview: RoutingRuleEntity?,
    engines: List<BrowserEngineState>,
    primaryBrowserId: BrowserEngineId,
    activeWorkspaceName: String,
    isIncognitoMode: Boolean,
    strictSafetyMode: Boolean,
    selectedSearchEngine: SearchEngineProvider,
    selectedNewsCategory: NewsCategory,
    newsArticles: List<NewsArticle>,
    newsRefreshState: AiUiState<Unit>,
    mediaQuery: String,
    mediaFilter: MediaFilter,
    mediaResultsState: AiUiState<List<MediaResultItem>>,
    activeDownloadCount: Int,
    isOnline: Boolean,
    offlineGameHighScore: Int,
    layoutSettings: LayoutSettings = LayoutSettings(),
    quickDials: List<QuickDialEntity> = emptyList(),
    scratchpadNotes: List<ScratchpadNoteEntity> = emptyList(),
    pomodoroSecondsLeft: Int = 25 * 60,
    pomodoroRunning: Boolean = false,
    pomodoroIsBreak: Boolean = false,
    activeHomepageWallpaper: ActiveHomepageWallpaper = ActiveHomepageWallpaper.ReactiveMood,
    onPageChanged: (Int) -> Unit,
    onOmniboxChange: (String) -> Unit,
    onSubmitOmnibox: (String) -> Unit,
    onSelectSearchEngine: (SearchEngineProvider) -> Unit,
    onSelectBrowserAndOpen: (BrowserEngineId) -> Unit,
    onEnterWorkspace: () -> Unit,
    onOpenSheet: (ActiveModalSheet) -> Unit,
    onBurnAndSwitch: () -> Unit,
    onToggleIncognitoMode: () -> Unit,
    onOpenVoiceAssistant: () -> Unit,
    onOpenAiDrawer: () -> Unit,
    onOpenThreeDotMenu: () -> Unit,
    onOpenOfflineGame: () -> Unit,
    onSelectNewsCategory: (NewsCategory) -> Unit,
    onRefreshLiveNews: () -> Unit,
    onOpenNewsArticle: (NewsArticle, BrowserEngineId?, Boolean) -> Unit,
    onSummarizeNews: (NewsArticle) -> Unit,
    onMediaQueryChange: (String) -> Unit,
    onSelectMediaFilter: (MediaFilter) -> Unit,
    onSearchMedia: () -> Unit,
    onOpenMediaResult: (MediaResultItem) -> Unit,
    onOpenMediaEngineSearch: () -> Unit,
    onAddQuickDial: (String, String, Long) -> Unit = { _, _, _ -> },
    onDeleteQuickDial: (Int) -> Unit = {},
    onSaveScratchpad: (ScratchpadNoteEntity?, String, String) -> Unit = { _, _, _ -> },
    onTogglePomodoro: () -> Unit = {},
    onResetPomodoro: () -> Unit = {},
    onSwitchPomodoroPhase: () -> Unit = {},
    onMoveHomeWidget: (Int, Int) -> Unit = { _, _ -> },
    modifier: Modifier = Modifier
) {
    val pagerState = rememberPagerState(initialPage = homePagerPage.coerceIn(0, 2), pageCount = { 3 })
    val scope = rememberCoroutineScope()

    LaunchedEffect(homePagerPage) {
        val target = homePagerPage.coerceIn(0, 2)
        if (pagerState.currentPage != target) {
            pagerState.animateScrollToPage(target)
        }
    }

    LaunchedEffect(pagerState.currentPage) {
        if (pagerState.currentPage != homePagerPage) {
            onPageChanged(pagerState.currentPage)
        }
    }

    val backdropColors = reactiveHomeBackdropColors(layoutSettings)
    val hasCustomBackdrop = !layoutSettings.trueOledDarkMode &&
        activeHomepageWallpaper !is ActiveHomepageWallpaper.ReactiveMood

    Box(modifier = modifier.fillMaxSize()) {
        if (layoutSettings.trueOledDarkMode) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black)
            )
        } else if (!hasCustomBackdrop) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Brush.verticalGradient(backdropColors))
            )
        } else {
            val applyBlur = pagerState.currentPage != 0 && layoutSettings.blurWallpaperOnNewsMedia
            val blurModifier = if (applyBlur) Modifier.blur(10.dp) else Modifier
            AnimatedContent(
                targetState = activeHomepageWallpaper,
                transitionSpec = { fadeIn(tween(650)) togetherWith fadeOut(tween(650)) },
                label = "homeWallpaperCrossfade",
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("home_wallpaper_backdrop")
            ) { wallpaper ->
                when (wallpaper) {
                    is ActiveHomepageWallpaper.BuiltInDrawable -> {
                        Image(
                            painter = painterResource(id = wallpaper.scenery.drawableResId),
                            contentDescription = wallpaper.scenery.label,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxSize()
                                .then(blurModifier)
                        )
                    }
                    is ActiveHomepageWallpaper.LocalPhoto -> {
                        AsyncImage(
                            model = remember(wallpaper.filePath) { File(wallpaper.filePath) },
                            contentDescription = "Custom Homepage Wallpaper",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxSize()
                                .then(blurModifier)
                        )
                    }
                    ActiveHomepageWallpaper.ReactiveMood -> {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Brush.verticalGradient(backdropColors))
                        )
                    }
                }
            }
            val dim = layoutSettings.wallpaperDimAlpha.coerceIn(0.20f, 0.85f)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(0xFF070910).copy(alpha = dim * 0.85f),
                                Color(0xFF070910).copy(alpha = dim),
                                Color(0xFF070910).copy(alpha = (dim + 0.14f).coerceAtMost(0.92f))
                            )
                        )
                    )
            )
        }

        Column(modifier = Modifier.fillMaxSize()) {
        // Flagship Corporate Top Action Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .clickable { onEnterWorkspace() }
                        .testTag("home_enter_workspace_chip")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Workspaces,
                            contentDescription = "Open Workspace",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = activeWorkspaceName,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .clickable { onOpenAiDrawer() }
                        .testTag("home_gemini_chip")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = "Gemini Co-Pilot",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = "Gemini",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .clickable { onOpenVoiceAssistant() }
                        .testTag("home_voice_assistant_chip")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Mic,
                            contentDescription = "Open Voice Assistant",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = "Voice",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                val incognitoBg by animateColorAsState(
                    targetValue = if (isIncognitoMode) StatusCyan.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surface,
                    animationSpec = tween(220),
                    label = "incognitoChipBg"
                )
                val incognitoBorder by animateColorAsState(
                    targetValue = if (isIncognitoMode) StatusCyan else MaterialTheme.colorScheme.outline,
                    animationSpec = tween(220),
                    label = "incognitoChipBorder"
                )

                Surface(
                    shape = RoundedCornerShape(50),
                    color = incognitoBg,
                    border = BorderStroke(1.dp, incognitoBorder),
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .clickable { onToggleIncognitoMode() }
                        .testTag("home_incognito_chip")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.VisibilityOff,
                            contentDescription = "Toggle Ephemeral Incognito Mode",
                            tint = if (isIncognitoMode) StatusCyan else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = if (isIncognitoMode) "Guest Shred" else "Incognito",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (isIncognitoMode) StatusCyan else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .clickable { onOpenSheet(ActiveModalSheet.ACCOUNT_PROFILE) }
                        .testTag("home_account_chip")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AccountCircle,
                            contentDescription = "Account Profile",
                            tint = if (userSession.isSignedIn) StatusEmerald else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = if (isIncognitoMode) "Guest" else userSession.displayName.substringBefore(" "),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            IconButton(
                onClick = onOpenThreeDotMenu,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("home_three_dot_menu_button")
            ) {
                BadgedBox(
                    badge = {
                        if (activeDownloadCount > 0) {
                            Badge(containerColor = MaterialTheme.colorScheme.primary) {
                                Text(
                                    text = activeDownloadCount.toString(),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White
                                )
                            }
                        }
                    }
                ) {
                    Icon(
                        imageVector = Icons.Rounded.MoreVert,
                        contentDescription = "Open browser menu",
                        tint = if (hasCustomBackdrop) Color(0xFFF8FAFC) else MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        // Swipeable HorizontalPager: Page 0 (Prism Home) <-> Page 1 (News / New Tab) <-> Page 2 (Media)
        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .testTag("home_news_pager")
        ) { page ->
            when (page) {
                0 -> HomeLandingPage(
                    omniboxText = omniboxText,
                    matchingRoutePreview = matchingRoutePreview,
                    engines = engines,
                    primaryBrowserId = primaryBrowserId,
                    selectedSearchEngine = selectedSearchEngine,
                    strictSafetyMode = strictSafetyMode,
                    activeDownloadCount = activeDownloadCount,
                    isOnline = isOnline,
                    offlineGameHighScore = offlineGameHighScore,
                    layoutSettings = layoutSettings,
                    quickDials = quickDials,
                    scratchpadNotes = scratchpadNotes,
                    newsArticles = newsArticles,
                    pomodoroSecondsLeft = pomodoroSecondsLeft,
                    pomodoroRunning = pomodoroRunning,
                    pomodoroIsBreak = pomodoroIsBreak,
                    onOmniboxChange = onOmniboxChange,
                    onSubmitOmnibox = onSubmitOmnibox,
                    onSelectSearchEngine = onSelectSearchEngine,
                    onSelectBrowserAndOpen = onSelectBrowserAndOpen,
                    onEnterWorkspace = onEnterWorkspace,
                    onOpenSheet = onOpenSheet,
                    onBurnAndSwitch = onBurnAndSwitch,
                    onOpenOfflineGame = onOpenOfflineGame,
                    onAddQuickDial = onAddQuickDial,
                    onDeleteQuickDial = onDeleteQuickDial,
                    onSaveScratchpad = onSaveScratchpad,
                    onTogglePomodoro = onTogglePomodoro,
                    onResetPomodoro = onResetPomodoro,
                    onSwitchPomodoroPhase = onSwitchPomodoroPhase,
                    onMoveHomeWidget = onMoveHomeWidget,
                    hasCustomBackdrop = hasCustomBackdrop,
                    onOpenArticle = { article -> onOpenNewsArticle(article, null, false) },
                    onSwipeToNews = { scope.launch { pagerState.animateScrollToPage(1) } },
                    onSwipeToMedia = { scope.launch { pagerState.animateScrollToPage(2) } }
                )
                1 -> NewTabAndNewsPage(
                    omniboxText = omniboxText,
                    engines = engines,
                    primaryBrowserId = primaryBrowserId,
                    selectedSearchEngine = selectedSearchEngine,
                    selectedCategory = selectedNewsCategory,
                    articles = newsArticles,
                    refreshState = newsRefreshState,
                    hasCustomBackdrop = hasCustomBackdrop,
                    onOmniboxChange = onOmniboxChange,
                    onSubmitOmnibox = onSubmitOmnibox,
                    onSelectSearchEngine = onSelectSearchEngine,
                    onSelectBrowserAndOpen = onSelectBrowserAndOpen,
                    onSelectCategory = onSelectNewsCategory,
                    onRefreshLiveNews = onRefreshLiveNews,
                    onOpenArticle = onOpenNewsArticle,
                    onSummarizeNews = onSummarizeNews
                )
                else -> MediaSearchPage(
                    query = mediaQuery,
                    filter = mediaFilter,
                    strictSafetyMode = strictSafetyMode,
                    searchEngine = selectedSearchEngine,
                    resultsState = mediaResultsState,
                    hasCustomBackdrop = hasCustomBackdrop,
                    onQueryChange = onMediaQueryChange,
                    onSelectFilter = onSelectMediaFilter,
                    onSearch = onSearchMedia,
                    onOpenMediaResult = onOpenMediaResult,
                    onOpenMediaEngineSearch = onOpenMediaEngineSearch,
                    onOpenSafetySettings = { onOpenSheet(ActiveModalSheet.LAYOUT_STUDIO) }
                )
            }
        }

        // Bottom Page Indicator Dots ("Home" <-> "News" <-> "Media")
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            PageIndicatorPill(
                label = "Home",
                isSelected = pagerState.currentPage == 0,
                hasCustomBackdrop = hasCustomBackdrop,
                tag = "pager_dot_home",
                onClick = { scope.launch { pagerState.animateScrollToPage(0) } }
            )
            Spacer(modifier = Modifier.width(6.dp))
            PageIndicatorPill(
                label = "News",
                isSelected = pagerState.currentPage == 1,
                hasCustomBackdrop = hasCustomBackdrop,
                tag = "pager_dot_news",
                onClick = { scope.launch { pagerState.animateScrollToPage(1) } }
            )
            Spacer(modifier = Modifier.width(6.dp))
            PageIndicatorPill(
                label = "Media",
                isSelected = pagerState.currentPage == 2,
                hasCustomBackdrop = hasCustomBackdrop,
                tag = "pager_dot_media",
                onClick = { scope.launch { pagerState.animateScrollToPage(2) } }
            )
        }
        }
    }
}

@Composable
private fun PageIndicatorPill(
    label: String,
    isSelected: Boolean,
    hasCustomBackdrop: Boolean,
    tag: String,
    onClick: () -> Unit
) {
    val dotWidth by animateDpAsState(targetValue = if (isSelected) 22.dp else 7.dp, label = "dotWidth")
    val dotColor by animateColorAsState(
        targetValue = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
        label = "dotColor"
    )

    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 6.dp)
            .testTag(tag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .width(dotWidth)
                .height(7.dp)
                .clip(CircleShape)
                .background(dotColor)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
            color = when {
                isSelected && hasCustomBackdrop -> Color(0xFFF8FAFC)
                isSelected -> MaterialTheme.colorScheme.onSurface
                hasCustomBackdrop -> Color(0xFFCBD5E1)
                else -> MaterialTheme.colorScheme.onSurfaceVariant
            }
        )
    }
}

@Composable
private fun HomeLandingPage(
    omniboxText: String,
    matchingRoutePreview: RoutingRuleEntity?,
    engines: List<BrowserEngineState>,
    primaryBrowserId: BrowserEngineId,
    selectedSearchEngine: SearchEngineProvider,
    strictSafetyMode: Boolean,
    activeDownloadCount: Int,
    isOnline: Boolean,
    offlineGameHighScore: Int,
    layoutSettings: LayoutSettings,
    quickDials: List<QuickDialEntity>,
    scratchpadNotes: List<ScratchpadNoteEntity>,
    newsArticles: List<NewsArticle>,
    pomodoroSecondsLeft: Int,
    pomodoroRunning: Boolean,
    pomodoroIsBreak: Boolean,
    onOmniboxChange: (String) -> Unit,
    onSubmitOmnibox: (String) -> Unit,
    onSelectSearchEngine: (SearchEngineProvider) -> Unit,
    onSelectBrowserAndOpen: (BrowserEngineId) -> Unit,
    onEnterWorkspace: () -> Unit,
    onOpenSheet: (ActiveModalSheet) -> Unit,
    onBurnAndSwitch: () -> Unit,
    onOpenOfflineGame: () -> Unit,
    onAddQuickDial: (String, String, Long) -> Unit,
    onDeleteQuickDial: (Int) -> Unit,
    onSaveScratchpad: (ScratchpadNoteEntity?, String, String) -> Unit,
    onTogglePomodoro: () -> Unit,
    onResetPomodoro: () -> Unit,
    onSwitchPomodoroPhase: () -> Unit,
    onMoveHomeWidget: (Int, Int) -> Unit,
    hasCustomBackdrop: Boolean,
    onOpenArticle: (NewsArticle) -> Unit,
    onSwipeToNews: () -> Unit,
    onSwipeToMedia: () -> Unit
) {
    var revealed by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { revealed = true }
    val heroAlpha by animateFloatAsState(
        targetValue = if (revealed) 1f else 0f,
        animationSpec = tween(durationMillis = 420),
        label = "homeHeroAlpha"
    )
    val heroScale by animateFloatAsState(
        targetValue = if (revealed) 1f else 0.96f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessMediumLow),
        label = "homeHeroScale"
    )
    val primaryBackdropText = if (hasCustomBackdrop) Color(0xFFF8FAFC) else MaterialTheme.colorScheme.onBackground
    val secondaryBackdropText = if (hasCustomBackdrop) Color(0xFFCBD5E1) else MaterialTheme.colorScheme.onSurfaceVariant

    Box(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 640.dp)
                .fillMaxWidth()
                .alpha(heroAlpha)
                .scale(heroScale),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Spacer(modifier = Modifier.height(6.dp))

            PrismLogo(size = 86.dp, animateGlow = true, iconStyle = layoutSettings.appIconStyle)

            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Prism",
                    style = MaterialTheme.typography.displaySmall,
                    fontWeight = FontWeight.Bold,
                    color = primaryBackdropText
                )
                Text(
                    text = "Unified Multi-Engine Command Browser",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = secondaryBackdropText
                )
                if (strictSafetyMode) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = StatusEmerald.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, StatusEmerald.copy(alpha = 0.35f)),
                        modifier = Modifier
                            .padding(top = 4.dp)
                            .clip(RoundedCornerShape(50))
                            .clickable { onOpenSheet(ActiveModalSheet.LAYOUT_STUDIO) }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(Icons.Rounded.Shield, contentDescription = "Strict Safety Shield Active", tint = StatusEmerald, modifier = Modifier.size(13.dp))
                            Text(
                                text = "Strict Content Safety Shield Active",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = StatusEmerald
                            )
                        }
                    }
                }
            }

            // Pill-shaped Omni-Search Bar with inline Search Engine Selector
            PillSearchBar(
                query = omniboxText,
                placeholder = "Search ${selectedSearchEngine.displayName} or enter URL...",
                matchingRule = matchingRoutePreview,
                selectedSearchEngine = selectedSearchEngine,
                tag = "home_omni_search_bar",
                onQueryChange = onOmniboxChange,
                onSelectSearchEngine = onSelectSearchEngine,
                onSubmit = { onSubmitOmnibox(omniboxText) }
            )

            // Quick Browser Switcher Pills
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "QUICK SWITCH ENGINE",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = secondaryBackdropText,
                    modifier = Modifier.padding(start = 4.dp)
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    engines.forEach { engine ->
                        val isSelected = engine.id == primaryBrowserId
                        val isHibernated = engine.status == EngineStatus.HIBERNATED
                        val pillBg by animateColorAsState(
                            targetValue = if (isSelected) engine.id.badgeColor.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surface,
                            animationSpec = tween(220),
                            label = "homeBrowserBg_${engine.id.name}"
                        )
                        val pillBorder by animateColorAsState(
                            targetValue = if (isSelected) engine.id.badgeColor else MaterialTheme.colorScheme.outline,
                            animationSpec = tween(220),
                            label = "homeBrowserBorder_${engine.id.name}"
                        )
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .clickable { onSelectBrowserAndOpen(engine.id) }
                                .minimumInteractiveComponentSize()
                                .testTag("home_browser_pill_${engine.id.name.lowercase()}"),
                            shape = RoundedCornerShape(50),
                            color = pillBg,
                            border = BorderStroke(1.dp, pillBorder)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                BrowserEngineAvatar(
                                    engineId = engine.id,
                                    size = 24.dp,
                                    isHibernated = isHibernated
                                )
                                Column {
                                    Text(
                                        text = engine.id.displayName,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    val domainHost = remember(engine.activeUrl) {
                                        engine.activeUrl.substringAfter("://").substringBefore("/").removePrefix("www.")
                                    }
                                    Text(
                                        text = "$domainHost • ${engine.ramMb}M",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (engine.status == EngineStatus.HARDENED_PRIVACY) StatusCyan else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Quick Command Shortcuts
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                HomeActionChip(
                    icon = Icons.Rounded.Public,
                    label = "Open Viewport",
                    tint = MaterialTheme.colorScheme.primary,
                    tag = "home_open_viewport_chip",
                    onClick = onEnterWorkspace
                )
                HomeActionChip(
                    icon = Icons.Rounded.Collections,
                    label = "Media Search",
                    tint = StatusCyan,
                    tag = "home_open_media_chip",
                    onClick = onSwipeToMedia
                )
                HomeActionChip(
                    icon = Icons.Rounded.Key,
                    label = "Prism Vault",
                    tint = StatusEmerald,
                    tag = "home_open_vault_chip",
                    onClick = { onOpenSheet(ActiveModalSheet.PRISM_VAULT) }
                )
                HomeActionChip(
                    icon = Icons.Rounded.Extension,
                    label = "Prism Forge",
                    tint = MaterialTheme.colorScheme.primary,
                    tag = "home_open_forge_chip",
                    onClick = { onOpenSheet(ActiveModalSheet.PRISM_FORGE) }
                )
                HomeActionChip(
                    icon = Icons.Rounded.GridView,
                    label = "Tab Matrix",
                    tint = MaterialTheme.colorScheme.onSurface,
                    tag = "home_tab_matrix_chip",
                    onClick = { onOpenSheet(ActiveModalSheet.TAB_MATRIX) }
                )
                HomeActionChip(
                    icon = Icons.Rounded.Download,
                    label = if (activeDownloadCount > 0) "Downloads ($activeDownloadCount)" else "Downloads",
                    tint = StatusEmerald,
                    tag = "home_downloads_chip",
                    onClick = { onOpenSheet(ActiveModalSheet.DOWNLOADS) }
                )
                HomeActionChip(
                    icon = Icons.Rounded.LocalFireDepartment,
                    label = "Burn & Switch",
                    tint = StatusCrimson,
                    tag = "home_burn_chip",
                    onClick = onBurnAndSwitch
                )
                HomeActionChip(
                    icon = Icons.Rounded.SportsEsports,
                    label = when {
                        !isOnline -> "Play Offline Game"
                        offlineGameHighScore > 0 -> "Prism Runner • $offlineGameHighScore"
                        else -> "Offline Mini-Game"
                    },
                    tint = if (!isOnline) StatusAmber else StatusCyan,
                    highlighted = !isOnline,
                    tag = "home_offline_game_chip",
                    onClick = onOpenOfflineGame
                )
                HomeActionChip(
                    icon = Icons.Rounded.Newspaper,
                    label = "Latest News →",
                    tint = MaterialTheme.colorScheme.primary,
                    tag = "home_swipe_news_chip",
                    onClick = onSwipeToNews
                )
            }

            // Modular Start-Page Widgets (Quick Dials, Pomodoro, Scratchpad, RSS Headlines)
            HomeWidgetsColumn(
                settings = layoutSettings,
                quickDials = quickDials,
                scratchpadNotes = scratchpadNotes,
                newsArticles = newsArticles,
                pomodoroSecondsLeft = pomodoroSecondsLeft,
                pomodoroRunning = pomodoroRunning,
                pomodoroIsBreak = pomodoroIsBreak,
                onOpenUrl = onSubmitOmnibox,
                onAddQuickDial = onAddQuickDial,
                onDeleteQuickDial = onDeleteQuickDial,
                onSaveScratchpad = onSaveScratchpad,
                onTogglePomodoro = onTogglePomodoro,
                onResetPomodoro = onResetPomodoro,
                onSwitchPomodoroPhase = onSwitchPomodoroPhase,
                onMoveWidget = onMoveHomeWidget,
                onOpenArticle = onOpenArticle
            )
        }
    }
}

@Composable
private fun NewTabAndNewsPage(
    omniboxText: String,
    engines: List<BrowserEngineState>,
    primaryBrowserId: BrowserEngineId,
    selectedSearchEngine: SearchEngineProvider,
    selectedCategory: NewsCategory,
    articles: List<NewsArticle>,
    refreshState: AiUiState<Unit>,
    hasCustomBackdrop: Boolean,
    onOmniboxChange: (String) -> Unit,
    onSubmitOmnibox: (String) -> Unit,
    onSelectSearchEngine: (SearchEngineProvider) -> Unit,
    onSelectBrowserAndOpen: (BrowserEngineId) -> Unit,
    onSelectCategory: (NewsCategory) -> Unit,
    onRefreshLiveNews: () -> Unit,
    onOpenArticle: (NewsArticle, BrowserEngineId?, Boolean) -> Unit,
    onSummarizeNews: (NewsArticle) -> Unit
) {
    val primaryBackdropText = if (hasCustomBackdrop) Color(0xFFF8FAFC) else MaterialTheme.colorScheme.onBackground
    val secondaryBackdropText = if (hasCustomBackdrop) Color(0xFFCBD5E1) else MaterialTheme.colorScheme.onSurfaceVariant
    val filteredArticles = if (selectedCategory == NewsCategory.ALL) {
        articles
    } else {
        articles.filter { it.category == selectedCategory }
    }

    val quickBrowsers = listOf(
        BrowserEngineId.CHROME,
        BrowserEngineId.EDGE,
        BrowserEngineId.BRAVE,
        BrowserEngineId.FIREFOX
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("news_feed_lazy_column"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 760.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                PillSearchBar(
                    query = omniboxText,
                    placeholder = "New Tab — Search ${selectedSearchEngine.displayName} or URL...",
                    matchingRule = null,
                    selectedSearchEngine = selectedSearchEngine,
                    tag = "new_tab_search_bar",
                    onQueryChange = onOmniboxChange,
                    onSelectSearchEngine = onSelectSearchEngine,
                    onSubmit = { onSubmitOmnibox(omniboxText) }
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Quick Open:",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = secondaryBackdropText
                    )
                    quickBrowsers.forEach { engineId ->
                        val engine = engines.find { it.id == engineId }
                        val isSelected = engineId == primaryBrowserId
                        val quickBg by animateColorAsState(
                            targetValue = if (isSelected) engineId.badgeColor.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surface,
                            animationSpec = tween(220),
                            label = "newsQuickBg_${engineId.name}"
                        )
                        val quickBorder by animateColorAsState(
                            targetValue = if (isSelected) engineId.badgeColor else MaterialTheme.colorScheme.outline,
                            animationSpec = tween(220),
                            label = "newsQuickBorder_${engineId.name}"
                        )
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .clickable { onSelectBrowserAndOpen(engineId) }
                                .testTag("news_quick_open_${engineId.name.lowercase()}"),
                            shape = RoundedCornerShape(50),
                            color = quickBg,
                            border = BorderStroke(1.dp, quickBorder)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                BrowserEngineAvatar(engineId = engineId, size = 18.dp)
                                Text(
                                    text = engineId.displayName.substringAfter(" "),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                if (engine != null) {
                                    Text(
                                        text = "${engine.ramMb}M",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Latest News",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = primaryBackdropText
                        )
                        Text(
                            text = "Tap to open inside Prism or route privately with one tap",
                            style = MaterialTheme.typography.bodySmall,
                            color = secondaryBackdropText
                        )
                    }
                    Button(
                        onClick = onRefreshLiveNews,
                        enabled = refreshState !is AiUiState.Loading,
                        shape = RoundedCornerShape(50),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                        ),
                        modifier = Modifier
                            .height(40.dp)
                            .testTag("refresh_live_news_button")
                    ) {
                        if (refreshState is AiUiState.Loading) {
                            CircularProgressIndicator(modifier = Modifier.size(15.dp), strokeWidth = 2.dp)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Refreshing", style = MaterialTheme.typography.labelMedium)
                        } else {
                            Icon(Icons.Rounded.Refresh, contentDescription = "Refresh live news with Gemini Search", modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Refresh News", style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    NewsCategory.entries.forEach { category ->
                        FilterChip(
                            selected = selectedCategory == category,
                            onClick = { onSelectCategory(category) },
                            label = { Text(category.label, fontWeight = FontWeight.SemiBold) },
                            modifier = Modifier.testTag("news_category_${category.name.lowercase()}")
                        )
                    }
                }
            }
        }

        items(filteredArticles, key = { it.id }) { article ->
            Box(modifier = Modifier.animateItem(fadeInSpec = tween(260), fadeOutSpec = tween(180))) {
                NewsArticleCard(
                    article = article,
                    onOpenDefault = { onOpenArticle(article, null, false) },
                    onOpenBravePrivate = { onOpenArticle(article, BrowserEngineId.BRAVE, true) },
                    onOpenChrome = { onOpenArticle(article, BrowserEngineId.CHROME, false) },
                    onOpenEdge = { onOpenArticle(article, BrowserEngineId.EDGE, false) },
                    onSummarizeWithGemini = { onSummarizeNews(article) }
                )
            }
        }
    }
}

@Composable
private fun NewsArticleCard(
    article: NewsArticle,
    onOpenDefault: () -> Unit,
    onOpenBravePrivate: () -> Unit,
    onOpenChrome: () -> Unit,
    onOpenEdge: () -> Unit,
    onSummarizeWithGemini: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onOpenDefault)
            .testTag("news_card_${article.id}"),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        tonalElevation = 1.dp
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Text(
                            text = article.category.label,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                        )
                    }
                    Text(
                        text = article.sourceName,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold
                    )
                    if (article.isLiveGrounded) {
                        Text(
                            text = "• Live",
                            style = MaterialTheme.typography.labelSmall,
                            color = StatusEmerald,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Text(
                    text = "${article.readTimeMinutes} min • ${article.publishedLabel}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Text(
                text = article.headline,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Text(
                text = article.summary,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ArticleRouteChip(
                    label = "Hardened",
                    accent = BraveOrange,
                    icon = Icons.Rounded.Shield,
                    onClick = onOpenBravePrivate
                )
                ArticleRouteChip(
                    label = "Blink Core",
                    accent = ChromeBlue,
                    icon = null,
                    onClick = onOpenChrome
                )
                ArticleRouteChip(
                    label = "Work Sandbox",
                    accent = EdgeTeal,
                    icon = null,
                    onClick = onOpenEdge
                )
                ArticleRouteChip(
                    label = "AI Summary",
                    accent = MaterialTheme.colorScheme.primary,
                    icon = Icons.Rounded.AutoAwesome,
                    onClick = onSummarizeWithGemini
                )
            }
        }
    }
}

@Composable
private fun ArticleRouteChip(
    label: String,
    accent: Color,
    icon: ImageVector?,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(50),
        color = accent.copy(alpha = 0.11f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.35f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            if (icon != null) {
                Icon(icon, contentDescription = label, tint = accent, modifier = Modifier.size(13.dp))
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = accent,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun PillSearchBar(
    query: String,
    placeholder: String,
    matchingRule: RoutingRuleEntity?,
    selectedSearchEngine: SearchEngineProvider,
    tag: String,
    onQueryChange: (String) -> Unit,
    onSelectSearchEngine: (SearchEngineProvider) -> Unit,
    onSubmit: () -> Unit
) {
    var engineMenuOpen by remember { mutableStateOf(false) }

    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = Modifier
            .fillMaxWidth()
            .testTag(tag),
        singleLine = true,
        shape = RoundedCornerShape(50),
        placeholder = {
            Text(
                text = placeholder,
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        },
        leadingIcon = {
            Box(modifier = Modifier.padding(start = 8.dp)) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = selectedSearchEngine.badgeColor.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, selectedSearchEngine.badgeColor.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .clickable { engineMenuOpen = true }
                        .testTag("${tag}_engine_picker")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = selectedSearchEngine.shortCode,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = selectedSearchEngine.badgeColor
                        )
                        Icon(
                            imageVector = Icons.Rounded.KeyboardArrowDown,
                            contentDescription = "Select Search Engine",
                            tint = selectedSearchEngine.badgeColor,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
                DropdownMenu(
                    expanded = engineMenuOpen,
                    onDismissRequest = { engineMenuOpen = false }
                ) {
                    SearchEngineProvider.entries.forEach { provider ->
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = provider.displayName,
                                    fontWeight = if (provider == selectedSearchEngine) FontWeight.Bold else FontWeight.Normal
                                )
                            },
                            onClick = {
                                engineMenuOpen = false
                                onSelectSearchEngine(provider)
                            }
                        )
                    }
                }
            }
        },
        trailingIcon = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.padding(end = 6.dp)
            ) {
                if (matchingRule != null) {
                    val target = BrowserEngineId.entries.find { it.name == matchingRule.targetBrowserId }
                    if (target != null) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = target.badgeColor.copy(alpha = 0.16f)
                        ) {
                            Text(
                                text = "→ ${target.shortCode}",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = target.badgeColor,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
                IconButton(
                    onClick = onSubmit,
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary)
                        .testTag("${tag}_go_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = "Open URL or Search",
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        },
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Go),
        keyboardActions = KeyboardActions(onGo = { onSubmit() }),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = MaterialTheme.colorScheme.primary,
            unfocusedBorderColor = MaterialTheme.colorScheme.outline,
            focusedContainerColor = MaterialTheme.colorScheme.surface,
            unfocusedContainerColor = MaterialTheme.colorScheme.surface
        )
    )
}

@Composable
private fun HomeActionChip(
    icon: ImageVector,
    label: String,
    tint: Color,
    tag: String,
    highlighted: Boolean = false,
    onClick: () -> Unit
) {
    val bgColor by animateColorAsState(
        targetValue = if (highlighted) tint.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surface,
        animationSpec = tween(220),
        label = "homeChipBg"
    )
    val borderColor by animateColorAsState(
        targetValue = if (highlighted) tint.copy(alpha = 0.65f) else MaterialTheme.colorScheme.outline,
        animationSpec = tween(220),
        label = "homeChipBorder"
    )

    Surface(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .clickable(onClick = onClick)
            .minimumInteractiveComponentSize()
            .testTag(tag),
        shape = RoundedCornerShape(50),
        color = bgColor,
        border = BorderStroke(1.dp, borderColor)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(16.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = if (highlighted) tint else MaterialTheme.colorScheme.onSurface
            )
        }
    }
}
