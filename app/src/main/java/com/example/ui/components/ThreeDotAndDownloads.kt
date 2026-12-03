package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Android
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.Bookmarks
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Contrast
import androidx.compose.material.icons.rounded.DataSaverOn
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DesktopWindows
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.FindInPage
import androidx.compose.material.icons.rounded.FolderZip
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Mouse
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.OfflinePin
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.PictureInPictureAlt
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Badge
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.local.BookmarkEntity
import com.example.data.local.DownloadItemEntity
import com.example.data.local.HistoryEntryEntity
import com.example.model.ActiveModalSheet
import com.example.model.BrowserEngineId
import com.example.model.DownloadFileType
import com.example.model.DownloadStatus
import com.example.model.PowerExtrasTab
import com.example.ui.theme.BraveOrange
import com.example.ui.theme.StatusCrimson
import com.example.ui.theme.StatusCyan
import com.example.ui.theme.StatusEmerald
import java.util.Locale

@Composable
fun ThreeDotBrowserMenuSheet(
    visible: Boolean,
    activeDownloadCount: Int,
    bookmarksCount: Int,
    archivedCount: Int = 0,
    isDesktopSiteMode: Boolean,
    isIncognitoMode: Boolean,
    isReaderModeEnabled: Boolean,
    isDataSaverEnabled: Boolean = false,
    isTrueOledDarkMode: Boolean = false,
    isBackgroundAudioEnabled: Boolean = false,
    isReachabilityEnabled: Boolean = false,
    onDismiss: () -> Unit,
    onNewTab: (Boolean) -> Unit,
    onToggleIncognitoMode: () -> Unit,
    onToggleReaderMode: () -> Unit,
    onToggleDataSaver: () -> Unit = {},
    onToggleTrueOledDark: () -> Unit = {},
    onToggleBackgroundAudio: () -> Unit = {},
    onToggleReachability: () -> Unit = {},
    onArchiveActivePage: () -> Unit = {},
    onPopOutFloatingVideo: () -> Unit = {},
    onOpenVoiceAssistant: () -> Unit,
    onOpenOfflineGame: () -> Unit,
    onOpenSheet: (ActiveModalSheet, PowerExtrasTab?) -> Unit,
    onToggleFindInPage: () -> Unit,
    onToggleDesktopSite: () -> Unit
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(220)),
        exit = fadeOut(tween(180))
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.42f))
                .clickable(onClick = onDismiss)
                .testTag("three_dot_menu_scrim"),
            contentAlignment = Alignment.BottomCenter
        ) {
            AnimatedVisibility(
                visible = visible,
                enter = slideInVertically(tween(240)) { it } + fadeIn(tween(200)),
                exit = slideOutVertically(tween(180)) { it } + fadeOut(tween(160))
            ) {
                Surface(
                    modifier = Modifier
                        .widthIn(max = 540.dp)
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 12.dp, vertical = 12.dp)
                        .clickable(enabled = false) {}
                        .testTag("three_dot_menu_sheet"),
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    tonalElevation = 12.dp
                ) {
                    Column(
                        modifier = Modifier
                            .padding(16.dp)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                PrismLogo(size = 24.dp, animateGlow = false)
                                Text(
                                    text = "Prism Browser Menu",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            IconButton(
                                onClick = onDismiss,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("close_three_dot_menu_button")
                            ) {
                                Icon(Icons.Rounded.Close, contentDescription = "Close browser menu")
                            }
                        }

                        // Quick Tab Tiles: New Tab + New Private Tab (Hardened Shield)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            MenuQuickTile(
                                icon = Icons.Rounded.Add,
                                title = "New Tab",
                                subtitle = "Active engine",
                                accent = MaterialTheme.colorScheme.primary,
                                tag = "menu_new_tab_button",
                                modifier = Modifier.weight(1f),
                                onClick = { onNewTab(false) }
                            )
                            MenuQuickTile(
                                icon = Icons.Rounded.Shield,
                                title = "New Private Tab",
                                subtitle = "Hardened Shield",
                                accent = BraveOrange,
                                tag = "menu_new_private_tab_button",
                                modifier = Modifier.weight(1f),
                                onClick = { onNewTab(true) }
                            )
                        }

                        // Ephemeral Incognito Toggle
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable(onClick = {
                                    onDismiss()
                                    onToggleIncognitoMode()
                                })
                                .minimumInteractiveComponentSize()
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                                .testTag("menu_incognito_toggle"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.VisibilityOff,
                                contentDescription = "Ephemeral Incognito Mode",
                                tint = if (isIncognitoMode) StatusCyan else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Ephemeral Incognito Mode",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (isIncognitoMode) StatusCyan else MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = if (isIncognitoMode) "Guest active • Tap to exit & shred cookies" else "Switch to Guest & auto-purge on exit",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = isIncognitoMode,
                                onCheckedChange = {
                                    onDismiss()
                                    onToggleIncognitoMode()
                                }
                            )
                        }

                        // Warm Sepia Reader Mode Toggle
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable(onClick = onToggleReaderMode)
                                .minimumInteractiveComponentSize()
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                                .testTag("menu_reader_mode_toggle"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoStories,
                                contentDescription = "Warm Sepia Reader Mode",
                                tint = if (isReaderModeEnabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Warm Sepia Reader Mode", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
                                Text(
                                    text = if (isReaderModeEnabled) "Distraction-free editorial view active" else "Strip ads & clutter on active article",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = isReaderModeEnabled,
                                onCheckedChange = { onToggleReaderMode() }
                            )
                        }

                        // Data Saver & Image Blocker Toggle
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable(onClick = onToggleDataSaver)
                                .minimumInteractiveComponentSize()
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                                .testTag("menu_data_saver_toggle"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DataSaverOn,
                                contentDescription = "Data Saver & Image Blocker",
                                tint = if (isDataSaverEnabled) StatusEmerald else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Data Saver & Image Blocker", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
                                Text(
                                    text = if (isDataSaverEnabled) "Heavy images & auto-play video paused" else "Block heavy media on metered links",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(checked = isDataSaverEnabled, onCheckedChange = { onToggleDataSaver() })
                        }

                        // True OLED Dark Mode Toggle
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable(onClick = onToggleTrueOledDark)
                                .minimumInteractiveComponentSize()
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                                .testTag("menu_oled_dark_toggle"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Contrast,
                                contentDescription = "True OLED Dark Mode",
                                tint = if (isTrueOledDarkMode) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text("True OLED Dark Mode", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
                                Text(
                                    text = if (isTrueOledDarkMode) "Pure #000000 UI + force-dark pages" else "Pure black theme + darken bright sites",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(checked = isTrueOledDarkMode, onCheckedChange = { onToggleTrueOledDark() })
                        }

                        // Background Audio Playback Toggle
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable(onClick = onToggleBackgroundAudio)
                                .minimumInteractiveComponentSize()
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                                .testTag("menu_background_audio_toggle"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Headphones,
                                contentDescription = "Background Audio Playback",
                                tint = if (isBackgroundAudioEnabled) StatusCyan else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Background Audio Playback", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
                                Text(
                                    text = if (isBackgroundAudioEnabled) "Web audio & media streams continue off-screen" else "Pause web audio when screen locks",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(checked = isBackgroundAudioEnabled, onCheckedChange = { onToggleBackgroundAudio() })
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.outline)

                        MenuActionRow(
                            icon = Icons.Rounded.Mouse,
                            title = if (isReachabilityEnabled) "Disable Reachability Cursor" else "Reachability Thumb Cursor",
                            subtitle = "Virtual trackpad to tap top buttons with one thumb",
                            tag = "menu_reachability_cursor_button",
                            onClick = {
                                onDismiss()
                                onToggleReachability()
                            }
                        )
                        MenuActionRow(
                            icon = Icons.Rounded.PictureInPictureAlt,
                            title = "Pop-Out Floating Video",
                            subtitle = "Watch video in a draggable window while browsing",
                            tag = "menu_floating_video_button",
                            onClick = {
                                onDismiss()
                                onPopOutFloatingVideo()
                            }
                        )
                        MenuActionRow(
                            icon = Icons.Rounded.OfflinePin,
                            title = "Save Page Offline (.mht)",
                            subtitle = "Archive full webpage • $archivedCount saved",
                            tag = "menu_archive_offline_button",
                            onClick = {
                                onDismiss()
                                onArchiveActivePage()
                            }
                        )
                        MenuActionRow(
                            icon = Icons.Rounded.Bookmarks,
                            title = "Offline Archives Library",
                            subtitle = if (archivedCount > 0) "$archivedCount saved single-file web archives" else "Read saved pages without signal",
                            tag = "menu_offline_archives_sheet_button",
                            onClick = { onOpenSheet(ActiveModalSheet.OFFLINE_ARCHIVES, null) }
                        )
                        MenuActionRow(
                            icon = Icons.Rounded.QrCodeScanner,
                            title = "QR Code Scanner",
                            subtitle = "Scan QR links directly with CameraX",
                            tag = "menu_qr_scanner_button",
                            onClick = { onOpenSheet(ActiveModalSheet.QR_SCANNER, null) }
                        )

                        MenuActionRow(
                            icon = Icons.Rounded.Key,
                            title = "Prism Vault (Keystore)",
                            subtitle = "Hardware-encrypted passwords & passkeys",
                            tag = "menu_prism_vault_button",
                            onClick = { onOpenSheet(ActiveModalSheet.PRISM_VAULT, null) }
                        )
                        MenuActionRow(
                            icon = Icons.Rounded.Extension,
                            title = "Prism Forge Extensions",
                            subtitle = "Community add-ons with 7-day AI safety review",
                            tag = "menu_prism_forge_button",
                            onClick = { onOpenSheet(ActiveModalSheet.PRISM_FORGE, null) }
                        )
                        MenuActionRow(
                            icon = Icons.Rounded.Mic,
                            title = "Prism Voice Assistant",
                            subtitle = "Hands-free spoken answers & web actions",
                            tag = "menu_voice_assistant_button",
                            onClick = {
                                onDismiss()
                                onOpenVoiceAssistant()
                            }
                        )
                        MenuActionRow(
                            icon = Icons.Rounded.SportsEsports,
                            title = "Prism Runner (Offline Game)",
                            subtitle = "Endless arcade runner ready when internet drops",
                            tag = "menu_offline_game_button",
                            onClick = {
                                onDismiss()
                                onOpenOfflineGame()
                            }
                        )
                        MenuActionRow(
                            icon = Icons.Rounded.Bookmarks,
                            title = "Bookmarks & Reading List",
                            subtitle = "$bookmarksCount synced across browsers",
                            tag = "menu_bookmarks_button",
                            onClick = { onOpenSheet(ActiveModalSheet.BOOKMARKS, null) }
                        )
                        MenuActionRow(
                            icon = Icons.Rounded.History,
                            title = "Cross-Browser History",
                            subtitle = "Filter across all isolated Prism engines",
                            tag = "menu_history_button",
                            onClick = { onOpenSheet(ActiveModalSheet.HISTORY, null) }
                        )
                        MenuActionRow(
                            icon = Icons.Rounded.Download,
                            title = "Downloads",
                            subtitle = if (activeDownloadCount > 0) "$activeDownloadCount file(s) downloading" else "Unified Cross-Browser Download Manager",
                            badgeCount = activeDownloadCount,
                            tag = "menu_downloads_button",
                            onClick = { onOpenSheet(ActiveModalSheet.DOWNLOADS, null) }
                        )
                        MenuActionRow(
                            icon = Icons.Rounded.QrCode2,
                            title = "Share / QR Code Handoff",
                            subtitle = "Beam active tab to another device",
                            tag = "menu_qr_handoff_button",
                            onClick = { onOpenSheet(ActiveModalSheet.POWER_EXTRAS, PowerExtrasTab.QR_HANDOFF) }
                        )
                        MenuActionRow(
                            icon = Icons.Rounded.FindInPage,
                            title = "Find in Page",
                            subtitle = "Highlight text inside active viewport",
                            tag = "menu_find_in_page_button",
                            onClick = onToggleFindInPage
                        )

                        // Desktop Site Toggle
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable(onClick = onToggleDesktopSite)
                                .minimumInteractiveComponentSize()
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                                .testTag("menu_desktop_site_toggle"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DesktopWindows,
                                contentDescription = "Desktop Site",
                                tint = if (isDesktopSiteMode) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Desktop Site", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
                                Text(
                                    text = if (isDesktopSiteMode) "Desktop layout requested" else "Mobile responsive viewport",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = isDesktopSiteMode,
                                onCheckedChange = { onToggleDesktopSite() }
                            )
                        }

                        MenuActionRow(
                            icon = Icons.Rounded.AccountCircle,
                            title = "Account & Privacy Partition",
                            subtitle = "Google, Apple & Guest Mode switching",
                            tag = "menu_account_profile_button",
                            onClick = { onOpenSheet(ActiveModalSheet.ACCOUNT_PROFILE, null) }
                        )

                        MenuActionRow(
                            icon = Icons.Rounded.Settings,
                            title = "Settings & Theme Studio",
                            subtitle = "Safety shield, Default Browser/Assistant & themes",
                            tag = "menu_settings_studio_button",
                            onClick = { onOpenSheet(ActiveModalSheet.LAYOUT_STUDIO, null) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MenuQuickTile(
    icon: ImageVector,
    title: String,
    subtitle: String,
    accent: Color,
    tag: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .minimumInteractiveComponentSize()
            .testTag(tag),
        shape = RoundedCornerShape(14.dp),
        color = accent.copy(alpha = 0.11f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.35f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(icon, contentDescription = title, tint = accent, modifier = Modifier.size(20.dp))
            Column {
                Text(title, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurface, maxLines = 1)
                Text(subtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
            }
        }
    }
}

@Composable
private fun MenuActionRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    badgeCount: Int = 0,
    tag: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .minimumInteractiveComponentSize()
            .padding(horizontal = 10.dp, vertical = 8.dp)
            .testTag(tag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = title,
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        if (badgeCount > 0) {
            Badge(containerColor = MaterialTheme.colorScheme.primary) {
                Text(badgeCount.toString(), color = Color.White)
            }
        }
    }
}

@Composable
fun FloatingDownloadProgressPill(
    activeDownloads: List<DownloadItemEntity>,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    extraBottomPadding: Dp = 56.dp
) {
    var lastLead by remember { mutableStateOf<DownloadItemEntity?>(null) }
    var lastCount by remember { mutableStateOf(0) }
    val currentLead = activeDownloads.firstOrNull()
    if (currentLead != null) {
        lastLead = currentLead
        lastCount = activeDownloads.size
    }

    AnimatedVisibility(
        visible = activeDownloads.isNotEmpty() && lastLead != null,
        enter = fadeIn(tween(220)) + slideInVertically(tween(220)) { it / 2 },
        exit = fadeOut(tween(180)) + slideOutVertically(tween(180)) { it / 2 },
        modifier = modifier
    ) {
        val lead = currentLead ?: lastLead ?: return@AnimatedVisibility
        val progress = (lead.downloadedKb.toFloat() / lead.totalKb.coerceAtLeast(1)).coerceIn(0f, 1f)
        val speedMbps = lead.speedKbps / 1024f

        Surface(
            modifier = Modifier
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = extraBottomPadding)
                .clip(RoundedCornerShape(50))
                .clickable(onClick = onClick)
                .testTag("floating_download_progress_pill"),
            shape = RoundedCornerShape(50),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)),
            tonalElevation = 10.dp
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Download,
                    contentDescription = "Active download",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
                Column(modifier = Modifier.widthIn(min = 120.dp, max = 220.dp)) {
                    Text(
                        text = if (lastCount > 1) "${lead.fileName} (+${lastCount - 1})" else lead.fileName,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(4.dp)
                            .clip(CircleShape)
                    )
                }
                Text(
                    text = String.format(Locale.US, "%.1f MB/s", speedMbps),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun BookmarksSheetContent(
    bookmarks: List<BookmarkEntity>,
    onDismiss: () -> Unit,
    onBookmarkCurrentPage: () -> Unit,
    onOpenBookmark: (BookmarkEntity) -> Unit,
    onDeleteBookmark: (Int) -> Unit
) {
    Column(
        modifier = Modifier.padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        ModalSheetTitleBar(
            title = "Bookmarks & Reading List",
            subtitle = "${bookmarks.size} synced across all browser engines",
            onDismiss = onDismiss
        )

        Button(
            onClick = onBookmarkCurrentPage,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("bookmark_current_page_button")
        ) {
            Icon(Icons.Rounded.BookmarkAdd, contentDescription = "Bookmark current page", modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("Bookmark Active Page")
        }

        LazyColumn(
            modifier = Modifier.weight(1f, fill = false),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(bookmarks, key = { it.id }) { bm ->
                val engine = BrowserEngineId.entries.find { it.name == bm.browserId } ?: BrowserEngineId.CHROME
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onOpenBookmark(bm) },
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        BrowserEngineAvatar(engineId = engine, size = 26.dp)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(bm.title, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text("${bm.folder} • ${bm.domain}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        IconButton(onClick = { onDeleteBookmark(bm.id) }) {
                            Icon(Icons.Rounded.DeleteOutline, contentDescription = "Remove bookmark", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun HistorySheetContent(
    entries: List<HistoryEntryEntity>,
    onDismiss: () -> Unit,
    onOpenEntry: (HistoryEntryEntity) -> Unit,
    onClearHistory: () -> Unit
) {
    var selectedEngine by remember { mutableStateOf<BrowserEngineId?>(null) }
    var search by remember { mutableStateOf("") }

    val filtered = remember(entries, selectedEngine, search) {
        entries.filter { entry ->
            val engineOk = selectedEngine == null || entry.browserId == selectedEngine?.name
            val searchOk = search.isBlank() || entry.title.contains(search, ignoreCase = true) || entry.url.contains(search, ignoreCase = true)
            engineOk && searchOk
        }
    }

    Column(
        modifier = Modifier.padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        ModalSheetTitleBar(
            title = "Cross-Browser History",
            subtitle = "${entries.size} visited pages across all isolated Prism engines",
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
                modifier = Modifier.weight(1f),
                placeholder = { Text("Search history...") },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = "Search history") },
                singleLine = true
            )
            OutlinedButton(
                onClick = onClearHistory,
                modifier = Modifier.height(52.dp)
            ) {
                Text("Clear")
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            FilterChip(
                selected = selectedEngine == null,
                onClick = { selectedEngine = null },
                label = { Text("All") }
            )
            listOf(BrowserEngineId.CHROME, BrowserEngineId.EDGE, BrowserEngineId.BRAVE, BrowserEngineId.FIREFOX).forEach { eng ->
                FilterChip(
                    selected = selectedEngine == eng,
                    onClick = { selectedEngine = if (selectedEngine == eng) null else eng },
                    label = { Text(eng.shortCode) }
                )
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f, fill = false),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(filtered, key = { it.id }) { item ->
                val eng = BrowserEngineId.entries.find { it.name == item.browserId } ?: BrowserEngineId.CHROME
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onOpenEntry(item) },
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        BrowserEngineAvatar(engineId = eng, size = 24.dp)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(item.title, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text("${eng.displayName} • ${item.domain}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DownloadsSheetContent(
    downloads: List<DownloadItemEntity>,
    autoStripTrackers: Boolean,
    defaultDownloadBrowser: BrowserEngineId,
    onDismiss: () -> Unit,
    onToggleAutoStrip: (Boolean) -> Unit,
    onSelectDefaultBrowser: (BrowserEngineId) -> Unit,
    onStartTestDownload: (String, String, DownloadFileType) -> Unit,
    onTogglePause: (DownloadItemEntity) -> Unit,
    onCancel: (DownloadItemEntity) -> Unit,
    onRetry: (DownloadItemEntity) -> Unit,
    onRouteWithBrowser: (DownloadItemEntity, BrowserEngineId) -> Unit,
    onDelete: (Int) -> Unit
) {
    Column(
        modifier = Modifier.padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        ModalSheetTitleBar(
            title = "Cross-Browser Downloads",
            subtitle = "Route downloads across engines with automatic tracking cleanup",
            onDismiss = onDismiss
        )

        // Privacy Auto-Scan Toggle
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(Icons.Rounded.VerifiedUser, contentDescription = "Auto-Scan & Strip Tracking Links", tint = StatusEmerald)
                    Column {
                        Text("Auto-Scan & Strip Tracking Links", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurface)
                        Text("Removes UTM/fbclid redirectors before saving", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                Switch(
                    checked = autoStripTrackers,
                    onCheckedChange = onToggleAutoStrip,
                    modifier = Modifier.testTag("downloads_strip_trackers_switch")
                )
            }
        }

        // Route Download With selector
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("ROUTE NEW DOWNLOADS WITH", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                BrowserEngineId.entries.forEach { eng ->
                    FilterChip(
                        selected = defaultDownloadBrowser == eng,
                        onClick = { onSelectDefaultBrowser(eng) },
                        label = { Text(eng.displayName.substringAfter(" ")) }
                    )
                }
            }
        }

        // Quick Test Download Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            TestDownloadChip(
                label = "Test PDF",
                onClick = {
                    onStartTestDownload(
                        "prism-security-whitepaper.pdf",
                        "https://prism.browser/docs/whitepaper.pdf?utm_source=demo&fbclid=992",
                        DownloadFileType.PDF
                    )
                }
            )
            TestDownloadChip(
                label = "Test ZIP",
                onClick = {
                    onStartTestDownload(
                        "material3-design-tokens.zip",
                        "https://github.com/prism/tokens/releases/download/tokens.zip?utm_campaign=release",
                        DownloadFileType.ZIP
                    )
                }
            )
            TestDownloadChip(
                label = "Test APK",
                onClick = {
                    onStartTestDownload(
                        "prism-canary-nightly.apk",
                        "https://builds.prism.dev/android/prism-canary.apk?utm_medium=web",
                        DownloadFileType.APK
                    )
                }
            )
            TestDownloadChip(
                label = "Test Video",
                onClick = {
                    onStartTestDownload(
                        "browser-handoff-4k.mp4",
                        "https://cdn.prism.dev/media/handoff-demo.mp4",
                        DownloadFileType.VIDEO
                    )
                }
            )
        }

        LazyColumn(
            modifier = Modifier.weight(1f, fill = false),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(downloads, key = { it.id }) { item ->
                DownloadItemCard(
                    item = item,
                    onTogglePause = { onTogglePause(item) },
                    onCancel = { onCancel(item) },
                    onRetry = { onRetry(item) },
                    onRouteWithBrowser = { eng -> onRouteWithBrowser(item, eng) },
                    onDelete = { onDelete(item.id) }
                )
            }
        }
    }
}

@Composable
private fun TestDownloadChip(
    label: String,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        shape = RoundedCornerShape(50),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
        ),
        modifier = Modifier
            .height(36.dp)
            .testTag("test_download_${label.lowercase().replace(" ", "_")}")
    ) {
        Icon(Icons.Rounded.Download, contentDescription = label, modifier = Modifier.size(14.dp))
        Spacer(modifier = Modifier.width(5.dp))
        Text(label, style = MaterialTheme.typography.labelMedium)
    }
}

@Composable
private fun DownloadItemCard(
    item: DownloadItemEntity,
    onTogglePause: () -> Unit,
    onCancel: () -> Unit,
    onRetry: () -> Unit,
    onRouteWithBrowser: (BrowserEngineId) -> Unit,
    onDelete: () -> Unit
) {
    val fileType = DownloadFileType.entries.find { it.name == item.fileType } ?: DownloadFileType.PDF
    val status = DownloadStatus.entries.find { it.name == item.status } ?: DownloadStatus.COMPLETED
    val engine = BrowserEngineId.entries.find { it.name == item.browserId } ?: BrowserEngineId.CHROME
    val progress = (item.downloadedKb.toFloat() / item.totalKb.coerceAtLeast(1)).coerceIn(0f, 1f)
    var routeMenuOpen by remember { mutableStateOf(false) }

    val typeIcon = when (fileType) {
        DownloadFileType.PDF -> Icons.Rounded.PictureAsPdf
        DownloadFileType.IMAGE -> Icons.Rounded.Image
        DownloadFileType.APK -> Icons.Rounded.Android
        DownloadFileType.ZIP -> Icons.Rounded.FolderZip
        DownloadFileType.VIDEO -> Icons.Rounded.Movie
    }

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(engine.badgeColor.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(typeIcon, contentDescription = fileType.label, tint = engine.badgeColor, modifier = Modifier.size(20.dp))
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.fileName,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${engine.displayName} • ${formatMb(item.downloadedKb)} / ${formatMb(item.totalKb)}" +
                            if (status == DownloadStatus.DOWNLOADING && item.speedKbps > 0) " • ${String.format(Locale.US, "%.1f MB/s", item.speedKbps / 1024f)}" else " • ${status.label}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )
                }

                // Route Download With dropdown
                Box {
                    IconButton(onClick = { routeMenuOpen = true }, modifier = Modifier.size(36.dp)) {
                        Icon(Icons.Rounded.SwapHoriz, contentDescription = "Route download with another browser", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
                    }
                    DropdownMenu(expanded = routeMenuOpen, onDismissRequest = { routeMenuOpen = false }) {
                        BrowserEngineId.entries.forEach { candidate ->
                            DropdownMenuItem(
                                text = { Text("Route with ${candidate.displayName}") },
                                onClick = {
                                    routeMenuOpen = false
                                    onRouteWithBrowser(candidate)
                                }
                            )
                        }
                    }
                }
            }

            if (status == DownloadStatus.DOWNLOADING || status == DownloadStatus.PAUSED) {
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(5.dp)
                        .clip(CircleShape),
                    color = if (status == DownloadStatus.PAUSED) MaterialTheme.colorScheme.outline else engine.badgeColor
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    if (item.privacyVerified) {
                        Icon(Icons.Rounded.VerifiedUser, contentDescription = "Privacy Verified", tint = StatusEmerald, modifier = Modifier.size(14.dp))
                        Text(
                            text = if (item.trackersStripped > 0) "Clean URL • ${item.trackersStripped} trackers stripped" else "Privacy Verified",
                            style = MaterialTheme.typography.labelSmall,
                            color = StatusEmerald
                        )
                    } else {
                        Text(
                            text = item.cleanUrl,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.widthIn(max = 180.dp)
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    when (status) {
                        DownloadStatus.DOWNLOADING -> {
                            IconButton(onClick = onTogglePause, modifier = Modifier.size(36.dp)) {
                                Icon(Icons.Rounded.Pause, contentDescription = "Pause download", modifier = Modifier.size(18.dp))
                            }
                            IconButton(onClick = onCancel, modifier = Modifier.size(36.dp)) {
                                Icon(Icons.Rounded.Close, contentDescription = "Cancel download", tint = StatusCrimson, modifier = Modifier.size(18.dp))
                            }
                        }
                        DownloadStatus.PAUSED -> {
                            IconButton(onClick = onTogglePause, modifier = Modifier.size(36.dp)) {
                                Icon(Icons.Rounded.PlayArrow, contentDescription = "Resume download", tint = StatusCyan, modifier = Modifier.size(18.dp))
                            }
                            IconButton(onClick = onCancel, modifier = Modifier.size(36.dp)) {
                                Icon(Icons.Rounded.Close, contentDescription = "Cancel download", tint = StatusCrimson, modifier = Modifier.size(18.dp))
                            }
                        }
                        DownloadStatus.FAILED -> {
                            IconButton(onClick = onRetry, modifier = Modifier.size(36.dp)) {
                                Icon(Icons.Rounded.Refresh, contentDescription = "Retry download", modifier = Modifier.size(18.dp))
                            }
                            IconButton(onClick = onDelete, modifier = Modifier.size(36.dp)) {
                                Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete download", modifier = Modifier.size(18.dp))
                            }
                        }
                        DownloadStatus.COMPLETED -> {
                            IconButton(onClick = onDelete, modifier = Modifier.size(36.dp)) {
                                Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete download", modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ModalSheetTitleBar(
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
                .testTag("close_sheet_button")
        ) {
            Icon(Icons.Rounded.Close, contentDescription = "Close dialog")
        }
    }
}

private fun formatMb(kb: Int): String = String.format(Locale.US, "%.1f MB", kb / 1024f)
