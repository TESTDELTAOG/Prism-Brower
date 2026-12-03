package com.example.ui.components

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.data.local.BrowserTabEntity
import com.example.data.local.RoutingRuleEntity
import com.example.model.ActiveModalSheet
import com.example.model.BrowserEngineId
import com.example.model.BrowserEngineState
import com.example.model.EngineStatus
import com.example.model.SearchEngineProvider
import com.example.model.SitePermissions
import com.example.model.UserSessionInfo
import com.example.model.WebEngineRuntimeMeta
import com.example.ui.theme.BraveOrange
import com.example.ui.theme.StatusCrimson
import com.example.ui.theme.StatusCyan
import com.example.ui.theme.StatusEmerald

@Composable
fun DesktopTabStrip(
    tabs: List<BrowserTabEntity>,
    primaryBrowserId: BrowserEngineId,
    activeWorkspaceName: String,
    totalRamMb: Int,
    glassIntensity: Float,
    onSelectTab: (BrowserTabEntity) -> Unit,
    onCloseTab: (BrowserTabEntity) -> Unit,
    onNewTab: (Boolean) -> Unit,
    onOpenHomeHub: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("desktop_tab_strip"),
        color = MaterialTheme.colorScheme.surface.copy(alpha = glassIntensity.coerceAtLeast(0.88f)),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(onClick = onOpenHomeHub)
                    .padding(horizontal = 6.dp, vertical = 4.dp)
            ) {
                PrismLogo(size = 24.dp, animateGlow = false)
                Text(
                    text = "Prism",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            // Horizontal Browser Tabs
            Row(
                modifier = Modifier
                    .weight(1f)
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                tabs.take(10).forEach { tab ->
                    val engine = BrowserEngineId.entries.find { it.name == tab.browserId } ?: BrowserEngineId.CHROME
                    val isSelected = tab.browserId == primaryBrowserId.name && tab.isActiveInEngine
                    Surface(
                        modifier = Modifier
                            .widthIn(min = 136.dp, max = 210.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { onSelectTab(tab) }
                            .testTag("desktop_tab_${tab.id}"),
                        shape = RoundedCornerShape(10.dp),
                        color = if (isSelected) engine.badgeColor.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                        border = BorderStroke(
                            1.dp,
                            if (isSelected) engine.badgeColor.copy(alpha = 0.65f) else MaterialTheme.colorScheme.outline
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(start = 8.dp, end = 4.dp, top = 5.dp, bottom = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            BrowserEngineAvatar(engineId = engine, size = 18.dp)
                            Text(
                                text = tab.title,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(
                                onClick = { onCloseTab(tab) },
                                modifier = Modifier.size(22.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Close tab",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(13.dp)
                                )
                            }
                        }
                    }
                }

                IconButton(
                    onClick = { onNewTab(false) },
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .testTag("desktop_new_tab_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = "New Tab (Ctrl+T)",
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(18.dp)
                    )
                }

                Surface(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { onNewTab(true) }
                        .testTag("desktop_private_tab_button"),
                    shape = RoundedCornerShape(8.dp),
                    color = BraveOrange.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, BraveOrange.copy(alpha = 0.35f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.Rounded.Shield, contentDescription = "Private Tab", tint = BraveOrange, modifier = Modifier.size(14.dp))
                        Text("Private", style = MaterialTheme.typography.labelSmall, color = BraveOrange)
                    }
                }
            }

            // Right Workspace + Telemetry Pill
            Surface(
                shape = RoundedCornerShape(50),
                color = MaterialTheme.colorScheme.surfaceVariant,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Text(
                    text = "$activeWorkspaceName • ${totalRamMb}M",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                )
            }
        }
    }
}

@Composable
fun DesktopNavigationBar(
    omniboxText: String,
    searchEngine: SearchEngineProvider,
    runtimeMeta: WebEngineRuntimeMeta,
    matchingRoutePreview: RoutingRuleEntity?,
    readerModeEnabled: Boolean,
    readerZoomPercent: Int,
    enabledExtensionsCount: Int,
    activeDownloadCount: Int,
    userSession: UserSessionInfo,
    glassIntensity: Float,
    onBack: () -> Unit,
    onForward: () -> Unit,
    onReloadOrStop: () -> Unit,
    onOpenHomeHub: () -> Unit,
    onOpenSiteInspector: () -> Unit,
    onSelectSearchEngine: (SearchEngineProvider) -> Unit,
    onOmniboxChange: (String) -> Unit,
    onSubmitOmnibox: (String) -> Unit,
    onToggleReaderMode: () -> Unit,
    onAdjustZoom: (Int) -> Unit,
    onBookmarkCurrentPage: () -> Unit,
    onOpenSheet: (ActiveModalSheet) -> Unit,
    onOpenAiDrawer: () -> Unit,
    onOpenThreeDotMenu: () -> Unit,
    modifier: Modifier = Modifier
) {
    var searchMenuOpen by remember { mutableStateOf(false) }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("desktop_navigation_bar"),
        color = MaterialTheme.colorScheme.surface.copy(alpha = glassIntensity.coerceAtLeast(0.86f)),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            IconButton(
                onClick = onBack,
                enabled = runtimeMeta.canGoBack,
                modifier = Modifier.size(40.dp).testTag("desktop_back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Back",
                    tint = if (runtimeMeta.canGoBack) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                )
            }
            IconButton(
                onClick = onForward,
                enabled = runtimeMeta.canGoForward,
                modifier = Modifier.size(40.dp).testTag("desktop_forward_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                    contentDescription = "Forward",
                    tint = if (runtimeMeta.canGoForward) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                )
            }
            IconButton(
                onClick = onReloadOrStop,
                modifier = Modifier.size(40.dp).testTag("desktop_reload_button")
            ) {
                Icon(
                    imageVector = if (runtimeMeta.isLoading) Icons.Rounded.Close else Icons.Rounded.Refresh,
                    contentDescription = if (runtimeMeta.isLoading) "Stop loading" else "Reload page",
                    tint = MaterialTheme.colorScheme.onSurface
                )
            }
            IconButton(
                onClick = onOpenHomeHub,
                modifier = Modifier.size(40.dp).testTag("desktop_home_button")
            ) {
                Icon(Icons.Rounded.Home, contentDescription = "Home", tint = MaterialTheme.colorScheme.onSurface)
            }

            // Desktop Omnibox with Security Inspector + Search Engine Selector
            OutlinedTextField(
                value = omniboxText,
                onValueChange = onOmniboxChange,
                modifier = Modifier
                    .weight(1f)
                    .testTag("desktop_omnibox_input"),
                singleLine = true,
                textStyle = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurface),
                placeholder = {
                    Text(
                        text = "Search with ${searchEngine.displayName} or enter URL (Ctrl+L)...",
                        style = MaterialTheme.typography.bodySmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                leadingIcon = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                        modifier = Modifier.padding(start = 6.dp)
                    ) {
                        IconButton(
                            onClick = onOpenSiteInspector,
                            modifier = Modifier.size(32.dp).testTag("desktop_site_lock_button")
                        ) {
                            Icon(
                                imageVector = if (runtimeMeta.isSecureHttps) Icons.Rounded.Lock else Icons.Rounded.Warning,
                                contentDescription = "Site security & permissions",
                                tint = if (runtimeMeta.isSecureHttps) StatusEmerald else StatusCrimson,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        Box {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = searchEngine.badgeColor.copy(alpha = 0.16f),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .clickable { searchMenuOpen = true }
                                    .testTag("desktop_search_engine_chip")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Text(
                                        text = searchEngine.shortCode,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = searchEngine.badgeColor
                                    )
                                    Icon(
                                        imageVector = Icons.Rounded.KeyboardArrowDown,
                                        contentDescription = "Select search engine",
                                        tint = searchEngine.badgeColor,
                                        modifier = Modifier.size(13.dp)
                                    )
                                }
                            }
                            DropdownMenu(
                                expanded = searchMenuOpen,
                                onDismissRequest = { searchMenuOpen = false }
                            ) {
                                SearchEngineProvider.entries.forEach { provider ->
                                    DropdownMenuItem(
                                        text = { Text("${provider.displayName} (${provider.shortCode})") },
                                        onClick = {
                                            searchMenuOpen = false
                                            onSelectSearchEngine(provider)
                                        }
                                    )
                                }
                            }
                        }
                    }
                },
                trailingIcon = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                        modifier = Modifier.padding(end = 6.dp)
                    ) {
                        if (matchingRoutePreview != null) {
                            val target = BrowserEngineId.entries.find { it.name == matchingRoutePreview.targetBrowserId }
                            if (target != null) {
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = target.badgeColor.copy(alpha = 0.18f)
                                ) {
                                    Text(
                                        text = "→ ${target.shortCode}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = target.badgeColor,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }

                        // Zoom Pill
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.surface
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "−",
                                    style = MaterialTheme.typography.labelMedium,
                                    modifier = Modifier
                                        .clickable { onAdjustZoom(-15) }
                                        .padding(horizontal = 6.dp, vertical = 4.dp)
                                )
                                Text(
                                    text = "$readerZoomPercent%",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "+",
                                    style = MaterialTheme.typography.labelMedium,
                                    modifier = Modifier
                                        .clickable { onAdjustZoom(15) }
                                        .padding(horizontal = 6.dp, vertical = 4.dp)
                                )
                            }
                        }

                        IconButton(
                            onClick = onToggleReaderMode,
                            modifier = Modifier.size(34.dp).testTag("desktop_reader_mode_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.MenuBook,
                                contentDescription = "Toggle Reader Mode",
                                tint = if (readerModeEnabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        IconButton(
                            onClick = onBookmarkCurrentPage,
                            modifier = Modifier.size(34.dp).testTag("desktop_bookmark_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.BookmarkAdd,
                                contentDescription = "Bookmark current page",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                },
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Go),
                keyboardActions = KeyboardActions(onGo = { onSubmitOmnibox(omniboxText) }),
                shape = RoundedCornerShape(50),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                    focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant
                )
            )

            // Prism Forge Extension Hub Icon
            IconButton(
                onClick = { onOpenSheet(ActiveModalSheet.PRISM_FORGE) },
                modifier = Modifier.size(40.dp).testTag("desktop_prism_forge_button")
            ) {
                BadgedBox(
                    badge = {
                        if (enabledExtensionsCount > 0) {
                            Badge(containerColor = MaterialTheme.colorScheme.primary) {
                                Text(enabledExtensionsCount.toString(), color = Color.White)
                            }
                        }
                    }
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Extension,
                        contentDescription = "Open Prism Forge Extensions",
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            IconButton(
                onClick = { onOpenSheet(ActiveModalSheet.DOWNLOADS) },
                modifier = Modifier.size(40.dp).testTag("desktop_downloads_button")
            ) {
                BadgedBox(
                    badge = {
                        if (activeDownloadCount > 0) {
                            Badge(containerColor = StatusEmerald) {
                                Text(activeDownloadCount.toString(), color = Color.White)
                            }
                        }
                    }
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Download,
                        contentDescription = "Downloads",
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            IconButton(
                onClick = onOpenAiDrawer,
                modifier = Modifier.size(40.dp).testTag("desktop_ai_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = "Gemini Co-Pilot",
                    tint = MaterialTheme.colorScheme.primary
                )
            }

            // Account Profile Pill
            Surface(
                shape = RoundedCornerShape(50),
                color = MaterialTheme.colorScheme.surfaceVariant,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .clickable { onOpenSheet(ActiveModalSheet.ACCOUNT_PROFILE) }
                    .testTag("desktop_account_pill")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AccountCircle,
                        contentDescription = "Account Profile",
                        tint = if (userSession.isSignedIn) MaterialTheme.colorScheme.primary else StatusCyan,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = userSession.displayName.substringBefore(" "),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1
                    )
                }
            }

            IconButton(
                onClick = onOpenThreeDotMenu,
                modifier = Modifier.size(40.dp).testTag("desktop_three_dot_button")
            ) {
                Icon(Icons.Rounded.MoreVert, contentDescription = "More browser options", tint = MaterialTheme.colorScheme.onSurface)
            }
        }
    }
}

@Composable
fun SiteSecurityInspectorDialog(
    engine: BrowserEngineState,
    runtimeMeta: WebEngineRuntimeMeta,
    domain: String,
    permissions: SitePermissions,
    onDismiss: () -> Unit,
    onUpdatePermissions: (SitePermissions) -> Unit,
    onBurnSession: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier
                .widthIn(max = 460.dp)
                .fillMaxWidth()
                .testTag("site_security_inspector_dialog"),
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surfaceVariant,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            tonalElevation = 10.dp
        ) {
            Column(
                modifier = Modifier
                    .padding(18.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        BrowserEngineAvatar(engineId = engine.id, size = 32.dp)
                        Column {
                            Text(
                                text = domain.ifBlank { "Active Session" },
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (runtimeMeta.isSecureHttps) "TLS / HTTPS Connection Verified" else "Non-HTTPS Connection",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (runtimeMeta.isSecureHttps) StatusEmerald else StatusCrimson
                            )
                        }
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close Inspector")
                    }
                }

                // Privacy Metrics
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("TRACKERS BLOCKED", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("${engine.trackersBlocked}", style = MaterialTheme.typography.titleMedium, color = StatusCyan)
                        }
                        Column {
                            Text("COOKIES", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("${engine.cookiesCount} active", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                        }
                        Column {
                            Text("ENGINE", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(engine.id.shortCode, style = MaterialTheme.typography.titleMedium, color = engine.id.badgeColor)
                        }
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outline)

                Text(
                    text = "SITE PERMISSIONS (${permissions.domain.ifBlank { "default" }})",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                PermissionToggleRow(
                    title = "HTTPS-First Enforcement",
                    subtitle = "Automatically upgrade HTTP requests to HTTPS",
                    checked = permissions.httpsOnly,
                    onCheckedChange = { onUpdatePermissions(permissions.copy(httpsOnly = it)) }
                )
                PermissionToggleRow(
                    title = "JavaScript Execution",
                    subtitle = "Required for modern web apps & interactive search",
                    checked = permissions.jsEnabled,
                    onCheckedChange = { onUpdatePermissions(permissions.copy(jsEnabled = it)) }
                )
                PermissionToggleRow(
                    title = "Camera Access",
                    subtitle = "Requires Android runtime approval when requested",
                    checked = permissions.cameraAllowed,
                    onCheckedChange = { onUpdatePermissions(permissions.copy(cameraAllowed = it)) }
                )
                PermissionToggleRow(
                    title = "Microphone Access",
                    subtitle = "Requires Android runtime approval when requested",
                    checked = permissions.micAllowed,
                    onCheckedChange = { onUpdatePermissions(permissions.copy(micAllowed = it)) }
                )
                PermissionToggleRow(
                    title = "Location Access",
                    subtitle = "Share coarse location with this domain only",
                    checked = permissions.locationAllowed,
                    onCheckedChange = { onUpdatePermissions(permissions.copy(locationAllowed = it)) }
                )

                Button(
                    onClick = {
                        onDismiss()
                        onBurnSession()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = StatusCrimson.copy(alpha = 0.2f),
                        contentColor = StatusCrimson
                    ),
                    border = BorderStroke(1.dp, StatusCrimson.copy(alpha = 0.5f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Icon(Icons.Rounded.LocalFireDepartment, contentDescription = "Burn session", modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Burn Cookies & Switch to Hardened Shield")
                }
            }
        }
    }
}

@Composable
private fun PermissionToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surface)
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(
            imageVector = Icons.Rounded.Security,
            contentDescription = title,
            tint = if (checked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(18.dp)
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
            Text(subtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
