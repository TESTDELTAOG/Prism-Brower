package com.example.ui.components

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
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
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import coil.compose.AsyncImage
import com.example.data.local.SiteThemeEntity
import com.example.model.ActiveHomepageWallpaper
import com.example.model.AppIconStyle
import com.example.model.BuiltInScenery
import com.example.model.CloudStoredFileItem
import com.example.model.CloudSyncState
import com.example.model.GestureAction
import com.example.model.HomeWidgetType
import com.example.model.LayoutSettings
import com.example.model.QuickActionType
import com.example.model.SiteFontOption
import com.example.model.SiteThemePreset
import com.example.model.TabSwitcherStyle
import com.example.model.ToolbarAlignment
import com.example.model.ToolbarButtonType
import com.example.model.UserSessionInfo
import com.example.model.WallpaperMode
import com.example.model.WeatherMood
import com.example.ui.theme.StatusAmber
import java.io.File

@Composable
fun CustomizationSettingsSection(
    settings: LayoutSettings,
    userSession: UserSessionInfo,
    activeHomepageWallpaper: ActiveHomepageWallpaper,
    cloudSyncState: CloudSyncState,
    cloudFiles: List<CloudStoredFileItem>,
    activeDomain: String,
    siteThemes: List<SiteThemeEntity>,
    exportedThemeCode: String,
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
    val clipboard = LocalClipboardManager.current

    val notifLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) onSetBackgroundAudio(true)
    }

    val singlePhotoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) onImportCustomWallpaper(uri)
    }

    val singleDocPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) onImportCustomWallpaper(uri)
    }

    val multiPhotoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(10)
    ) { uris ->
        if (uris.isNotEmpty()) onAddSlideshowAlbumPhotos(uris)
    }

    val multiDocPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenMultipleDocuments()
    ) { uris ->
        if (uris.isNotEmpty()) onAddSlideshowAlbumPhotos(uris)
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        HorizontalDivider(color = MaterialTheme.colorScheme.outline)

        // 1. Thumb-Friendly Navigation & Toolbar Builder
        Text("Thumb Navigation & Toolbar Builder", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        SettingSwitchRow(
            title = "Bottom Address Bar & Tab Swipes (Phones)",
            subtitle = "Swipe left/right on the URL bar to jump between open tabs",
            checked = settings.bottomAddressBarEnabled,
            tag = "setting_bottom_bar_switch",
            onCheckedChange = onSetBottomAddressBar
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ToolbarAlignment.entries.forEach { align ->
                FilterChip(
                    selected = settings.toolbarAlignment == align,
                    onClick = { onSetToolbarAlignment(align) },
                    label = { Text(align.label) },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Text("Primary Bottom Quick-Action Button", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            QuickActionType.entries.forEach { qa ->
                FilterChip(
                    selected = settings.quickActionType == qa,
                    onClick = { onSetQuickAction(qa) },
                    label = { Text(qa.shortLabel) }
                )
            }
        }

        Text("Toolbar Buttons (3–5 active • tap to toggle, arrows to reorder)", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            settings.toolbarButtons.forEachIndexed { idx, btn ->
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("${idx + 1}. ${btn.label}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                        Row {
                            IconButton(onClick = { onMoveToolbarButton(idx, -1) }, enabled = idx > 0, modifier = Modifier.size(32.dp)) {
                                Icon(Icons.Rounded.ArrowUpward, contentDescription = "Move up", modifier = Modifier.size(16.dp))
                            }
                            IconButton(
                                onClick = { onMoveToolbarButton(idx, 1) },
                                enabled = idx < settings.toolbarButtons.lastIndex,
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(Icons.Rounded.ArrowDownward, contentDescription = "Move down", modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
            }
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                ToolbarButtonType.entries.forEach { btn ->
                    FilterChip(
                        selected = btn in settings.toolbarButtons,
                        onClick = { onToggleToolbarButton(btn) },
                        label = { Text(btn.shortLabel) }
                    )
                }
            }
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outline)

        // 2. Data, Battery, Media & Privacy Savers
        Text("Data, Battery, Media & Privacy", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        SettingSwitchRow(
            title = "Data Saver & Image Blocker",
            subtitle = "Block heavy images and pause auto-playing videos on metered connections",
            checked = settings.dataSaverEnabled,
            tag = "setting_data_saver_switch",
            onCheckedChange = onSetDataSaver
        )
        SettingSwitchRow(
            title = "True OLED Dark Mode",
            subtitle = "Pure #000000 UI chrome + force-dark web pages to save battery",
            checked = settings.trueOledDarkMode,
            tag = "setting_true_oled_switch",
            onCheckedChange = onSetTrueOledDark
        )
        SettingSwitchRow(
            title = "Background Audio Playback",
            subtitle = "Keep web audio and media streams playing with screen locked or switching apps",
            checked = settings.backgroundAudioEnabled,
            tag = "setting_bg_audio_switch",
            onCheckedChange = { enable ->
                if (enable && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    val granted = ContextCompat.checkSelfPermission(
                        context,
                        Manifest.permission.POST_NOTIFICATIONS
                    ) == PackageManager.PERMISSION_GRANTED
                    if (!granted) {
                        notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    } else {
                        onSetBackgroundAudio(true)
                    }
                } else {
                    onSetBackgroundAudio(enable)
                }
            }
        )
        SettingSwitchRow(
            title = "Auto-Destruct Incognito Tabs",
            subtitle = "Wipe private tabs and cookies the moment you leave Prism",
            checked = settings.autoDestructIncognitoEnabled,
            tag = "setting_auto_destruct_switch",
            onCheckedChange = onSetAutoDestructIncognito
        )

        HorizontalDivider(color = MaterialTheme.colorScheme.outline)

        // 3. Dynamic & Reactive Themes + Tab Switcher Style
        Text("Dynamic & Reactive Themes", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        SettingSwitchRow(
            title = "Website-Adaptive Color Tinting",
            subtitle = "Sample brand color from active site and tint address bar",
            checked = settings.websiteAdaptiveTintEnabled,
            tag = "setting_adaptive_tint_switch",
            onCheckedChange = onSetWebsiteAdaptiveTint
        )
        SettingSwitchRow(
            title = "Time & Weather-Reactive Home",
            subtitle = "Shift home wallpaper and glow mood automatically",
            checked = settings.timeWeatherReactiveHomeEnabled,
            tag = "setting_weather_home_switch",
            onCheckedChange = onSetTimeWeatherHome
        )
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            WeatherMood.entries.forEach { mood ->
                FilterChip(
                    selected = settings.weatherMoodOverride == mood,
                    onClick = { onSetWeatherMood(mood) },
                    label = { Text(mood.label) }
                )
            }
        }

        Text("Tab-Switcher Layout Style", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            TabSwitcherStyle.entries.forEach { style ->
                FilterChip(
                    selected = settings.tabSwitcherStyle == style,
                    onClick = { onSetTabSwitcherStyle(style) },
                    label = { Text(style.label) }
                )
            }
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outline)

        // 3B. Homepage Wallpaper & Random Scenery Slideshow
        Text("Homepage Wallpaper & Scenery Slideshow", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Text(
            text = "Appears across Home, News, and Media with an adaptive readability scrim.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        if (settings.trueOledDarkMode) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = StatusAmber.copy(alpha = 0.14f),
                border = BorderStroke(1.dp, StatusAmber.copy(alpha = 0.45f))
            ) {
                Text(
                    text = "True OLED Dark Mode (#000000) is active and overrides wallpaper images until switched off.",
                    style = MaterialTheme.typography.labelSmall,
                    color = StatusAmber,
                    modifier = Modifier.padding(10.dp)
                )
            }
        }

        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            WallpaperMode.entries.forEach { mode ->
                FilterChip(
                    selected = settings.wallpaperMode == mode,
                    onClick = { onSetWallpaperMode(mode) },
                    label = { Text(mode.label, fontWeight = FontWeight.SemiBold) },
                    modifier = Modifier.testTag("wallpaper_mode_${mode.name.lowercase()}")
                )
            }
        }

        // Custom Photo Import (Photo Picker + Document Picker for any app)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = {
                    singlePhotoPicker.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                },
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("wallpaper_pick_photos_button")
            ) {
                Icon(Icons.Rounded.PhotoLibrary, contentDescription = "Pick from Photos", modifier = Modifier.size(17.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Pick from Photos", maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            OutlinedButton(
                onClick = { singleDocPicker.launch(arrayOf("image/*")) },
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("wallpaper_pick_any_app_button")
            ) {
                Icon(Icons.Rounded.FolderOpen, contentDescription = "Pick image from any app", modifier = Modifier.size(17.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Any App / Files", maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }

        val customFileExists = remember(settings.customWallpaperPath) {
            settings.customWallpaperPath.isNotBlank() && File(settings.customWallpaperPath).exists()
        }
        if (customFileExists) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    AsyncImage(
                        model = File(settings.customWallpaperPath),
                        contentDescription = "Selected custom wallpaper",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(width = 72.dp, height = 46.dp)
                            .clip(RoundedCornerShape(10.dp))
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Custom Homepage Photo", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                        Text(
                            text = if (activeHomepageWallpaper is ActiveHomepageWallpaper.LocalPhoto) "Active now" else "Saved locally",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    IconButton(
                        onClick = onClearCustomWallpaper,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("wallpaper_clear_custom_button")
                    ) {
                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "Remove custom photo")
                    }
                }
            }
        }

        // Scenery Slideshow Pool & Interval Controls
        SettingSwitchRow(
            title = "Include Built-In Sceneries (5)",
            subtitle = "Alpine Dawn, Nordic Aurora, Midnight Coast, Kyoto Dusk & Deep Nebula",
            checked = settings.slideshowIncludeBuiltIn,
            tag = "slideshow_include_builtin_switch",
            onCheckedChange = onSetSlideshowIncludeBuiltIn
        )
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            BuiltInScenery.entries.forEach { scenery ->
                val isActiveNow = activeHomepageWallpaper == ActiveHomepageWallpaper.BuiltInDrawable(scenery)
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(
                        width = if (isActiveNow) 2.dp else 1.dp,
                        color = if (isActiveNow) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                    ),
                    modifier = Modifier.size(width = 96.dp, height = 58.dp)
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        Image(
                            painter = painterResource(id = scenery.drawableResId),
                            contentDescription = scenery.label,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color.Black.copy(alpha = 0.34f))
                                .padding(6.dp),
                            contentAlignment = Alignment.BottomStart
                        ) {
                            Text(
                                text = scenery.label,
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        SettingSwitchRow(
            title = "Include My Photo Album (${settings.slideshowAlbumPaths.size})",
            subtitle = "Mix your imported photos into the random scenery slideshow",
            checked = settings.slideshowIncludeAlbum,
            tag = "slideshow_include_album_switch",
            onCheckedChange = onSetSlideshowIncludeAlbum
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = {
                    multiPhotoPicker.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                },
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("slideshow_add_photos_button")
            ) {
                Icon(Icons.Rounded.AddPhotoAlternate, contentDescription = "Add photos to slideshow album", modifier = Modifier.size(17.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Add Album Photos", maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            OutlinedButton(
                onClick = { multiDocPicker.launch(arrayOf("image/*")) },
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("slideshow_add_any_app_button")
            ) {
                Icon(Icons.Rounded.FolderOpen, contentDescription = "Add album photos from any app", modifier = Modifier.size(17.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("From Any App", maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }

        if (settings.slideshowAlbumPaths.isNotEmpty()) {
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                settings.slideshowAlbumPaths.forEachIndexed { idx, path ->
                    Box(modifier = Modifier.size(width = 88.dp, height = 58.dp)) {
                        AsyncImage(
                            model = File(path),
                            contentDescription = "Slideshow photo ${idx + 1}",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(RoundedCornerShape(12.dp))
                        )
                        IconButton(
                            onClick = { onRemoveSlideshowAlbumPhoto(path) },
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .minimumInteractiveComponentSize()
                                .testTag("slideshow_remove_photo_$idx")
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = Color.Black.copy(alpha = 0.72f),
                                modifier = Modifier.size(24.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = "Remove photo",
                                        tint = Color.White,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        Text("Slideshow Crossfade Interval", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
        val intervalOptions = remember {
            listOf(1 to "1m", 5 to "5m", 15 to "15m", 30 to "30m", 60 to "1h", 0 to "On Launch")
        }
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            intervalOptions.forEach { (mins, label) ->
                FilterChip(
                    selected = settings.slideshowIntervalMinutes == mins,
                    onClick = { onSetSlideshowIntervalMinutes(mins) },
                    label = { Text(label) },
                    modifier = Modifier.testTag("slideshow_interval_$mins")
                )
            }
            OutlinedButton(
                onClick = onShuffleNextWallpaper,
                modifier = Modifier
                    .height(48.dp)
                    .testTag("slideshow_shuffle_next_button")
            ) {
                Icon(Icons.Rounded.Shuffle, contentDescription = "Shuffle next scenery", modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Shuffle Next")
            }
        }

        Column {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("READABILITY DIM OVERLAY", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("${(settings.wallpaperDimAlpha * 100).toInt()}%", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
            }
            Slider(
                value = settings.wallpaperDimAlpha,
                onValueChange = onSetWallpaperDimAlpha,
                valueRange = 0.20f..0.85f,
                modifier = Modifier.testTag("wallpaper_dim_slider")
            )
        }
        SettingSwitchRow(
            title = "Subtle Blur on News & Media",
            subtitle = "Softens the wallpaper when swiped onto Latest News or Media Search",
            checked = settings.blurWallpaperOnNewsMedia,
            tag = "wallpaper_blur_news_media_switch",
            onCheckedChange = onSetBlurWallpaperOnNewsMedia
        )

        HorizontalDivider(color = MaterialTheme.colorScheme.outline)

        // 3C. Cloud Sync & Cloud Storage
        Text("Cloud Storage & Multi-Device Sync", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        CloudStorageAndSyncCard(
            session = userSession,
            cloudSyncState = cloudSyncState,
            cloudFiles = cloudFiles,
            onSyncNow = onSyncAllToCloud,
            onRestoreNow = onRestoreFromCloud,
            onBackupWallpaper = onBackupWallpaperToCloud,
            onBackupThemeAndArchives = onBackupThemeAndArchivesToCloud,
            onRestoreCloudFile = onRestoreCloudFile,
            onDeleteCloudFile = onDeleteCloudFile,
            onOpenSignIn = onOpenAccountSheet
        )

        HorizontalDivider(color = MaterialTheme.colorScheme.outline)

        // 4. Per-Site Custom Themes & CSS Overrides
        Text("Per-Site Custom Themes & CSS", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        var domainInput by remember(activeDomain) { mutableStateOf(activeDomain.ifBlank { "news.ycombinator.com" }) }
        var selectedPreset by remember { mutableStateOf(SiteThemePreset.MIDNIGHT_BLUE) }
        var selectedFont by remember { mutableStateOf(SiteFontOption.SITE_DEFAULT) }
        var customCssInput by remember { mutableStateOf("") }

        OutlinedTextField(
            value = domainInput,
            onValueChange = { domainInput = it },
            label = { Text("Domain (e.g. reddit.com)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            SiteThemePreset.entries.filter { it != SiteThemePreset.NONE }.forEach { preset ->
                FilterChip(
                    selected = selectedPreset == preset,
                    onClick = { selectedPreset = preset },
                    label = { Text(preset.label) }
                )
            }
        }
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            SiteFontOption.entries.forEach { font ->
                FilterChip(
                    selected = selectedFont == font,
                    onClick = { selectedFont = font },
                    label = { Text(font.label) }
                )
            }
        }
        OutlinedTextField(
            value = customCssInput,
            onValueChange = { customCssInput = it },
            label = { Text("Optional Custom CSS Rules") },
            placeholder = { Text("body { line-height: 1.7; }") },
            minLines = 2,
            maxLines = 3,
            modifier = Modifier.fillMaxWidth()
        )
        Button(
            onClick = {
                onUpsertSiteTheme(
                    domainInput,
                    selectedPreset,
                    selectedPreset.bgHex,
                    selectedPreset.textHex,
                    selectedPreset.accentHex,
                    selectedFont,
                    customCssInput
                )
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Apply Theme to ${domainInput.ifBlank { "Site" }}")
        }
        siteThemes.forEach { theme ->
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(theme.domain, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                        Text("${theme.presetKey} • ${theme.fontOptionKey}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    IconButton(onClick = { onDeleteSiteTheme(theme.domain) }) {
                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete site theme")
                    }
                }
            }
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outline)

        // 5. Custom Gesture Mapping
        Text("Custom Gesture Mapping", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        GestureSelectorRow("Left Edge Swipe", settings.edgeSwipeLeftAction, onSetEdgeLeftGesture)
        GestureSelectorRow("Right Edge Swipe", settings.edgeSwipeRightAction, onSetEdgeRightGesture)
        GestureSelectorRow("Address Bar Double-Tap", settings.toolbarDoubleTapAction, onSetDoubleTapGesture)
        GestureSelectorRow("Address Bar Long-Press", settings.toolbarLongPressAction, onSetLongPressGesture)

        HorizontalDivider(color = MaterialTheme.colorScheme.outline)

        // 6. Interactive Start-Page Widgets
        Text("Start-Page Home Widgets", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        settings.homeWidgetOrder.forEachIndexed { idx, widget ->
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(widget.label, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodyMedium)
                        Text(widget.subtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = { onMoveHomeWidget(idx, -1) }, enabled = idx > 0, modifier = Modifier.size(30.dp)) {
                            Icon(Icons.Rounded.ArrowUpward, contentDescription = "Move up", modifier = Modifier.size(15.dp))
                        }
                        IconButton(
                            onClick = { onMoveHomeWidget(idx, 1) },
                            enabled = idx < settings.homeWidgetOrder.lastIndex,
                            modifier = Modifier.size(30.dp)
                        ) {
                            Icon(Icons.Rounded.ArrowDownward, contentDescription = "Move down", modifier = Modifier.size(15.dp))
                        }
                        Switch(
                            checked = widget in settings.enabledHomeWidgets,
                            onCheckedChange = { onToggleHomeWidget(widget) }
                        )
                    }
                }
            }
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outline)

        // 7. Custom App Icon & Splash Screen Gallery
        Text("Custom App Icon & Splash Style", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            AppIconStyle.entries.forEach { style ->
                val selected = settings.appIconStyle == style
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surfaceVariant,
                    border = BorderStroke(1.5.dp, if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline),
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { onApplyAppIcon(style) }
                        .testTag("app_icon_choice_${style.name.lowercase()}")
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        PrismLogo(size = 44.dp, animateGlow = false, iconStyle = style)
                        Text(style.label, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                        if (selected) {
                            Icon(Icons.Rounded.Check, contentDescription = "Selected", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(15.dp))
                        }
                    }
                }
            }
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outline)

        // 8. Shareable Theme Codes & QR Export / Import
        Text("Shareable Theme Codes & QR", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surfaceVariant,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = androidx.compose.ui.graphics.Color.White,
                        modifier = Modifier.size(88.dp)
                    ) {
                        DeterministicQrCanvas(payload = exportedThemeCode, modifier = Modifier.padding(6.dp))
                    }
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = exportedThemeCode,
                            style = MaterialTheme.typography.labelSmall,
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(onClick = { clipboard.setText(AnnotatedString(exportedThemeCode)) }) {
                                Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(15.dp))
                                Text(" Copy")
                            }
                            OutlinedButton(onClick = {
                                val intent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_TEXT, exportedThemeCode)
                                }
                                context.startActivity(Intent.createChooser(intent, "Share Prism Theme Code"))
                            }) {
                                Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(15.dp))
                                Text(" Share")
                            }
                        }
                    }
                }

                var importInput by remember { mutableStateOf("") }
                var importError by remember { mutableStateOf<String?>(null) }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = importInput,
                        onValueChange = {
                            importInput = it
                            importError = null
                        },
                        label = { Text("Paste PRISM1: theme code") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    Button(
                        onClick = {
                            if (!onImportThemeCode(importInput)) {
                                importError = "Invalid theme code"
                            } else {
                                importInput = ""
                            }
                        },
                        enabled = importInput.isNotBlank()
                    ) {
                        Text("Import")
                    }
                }
                if (importError != null) {
                    Text(importError.orEmpty(), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.labelSmall)
                }
            }
        }
    }
}

@Composable
private fun SettingSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    tag: String,
    onCheckedChange: (Boolean) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
                Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                modifier = Modifier.testTag(tag)
            )
        }
    }
}

@Composable
private fun GestureSelectorRow(
    label: String,
    selected: GestureAction,
    onSelect: (GestureAction) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.surfaceVariant,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .clickable { expanded = true }
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(label, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                Text(selected.label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
            }
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            GestureAction.entries.forEach { action ->
                DropdownMenuItem(
                    text = { Text(action.label) },
                    onClick = {
                        expanded = false
                        onSelect(action)
                    }
                )
            }
        }
    }
}
