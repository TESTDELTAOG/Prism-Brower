package com.example.ui.components

import android.view.ViewGroup
import android.webkit.WebView
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.AltRoute
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DesktopWindows
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Splitscreen
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.VisibilityOff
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
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.data.local.RoutingRuleEntity
import com.example.data.local.VaultEntryEntity
import com.example.model.ActiveModalSheet
import com.example.model.BrowserEngineId
import com.example.model.BrowserEngineState
import com.example.model.DockMode
import com.example.model.EngineStatus
import com.example.model.GestureAction
import com.example.model.PowerExtrasTab
import com.example.model.SearchEngineProvider
import com.example.model.StrictSafetyResult
import com.example.model.UiDensity
import com.example.model.WebEngineRuntimeMeta
import com.example.ui.theme.StatusCrimson
import com.example.ui.theme.StatusCyan
import com.example.ui.theme.StatusEmerald
import java.util.Locale

private val WarmSepiaPaperBg = Color(0xFFF5ECD7)
private val WarmSepiaInk = Color(0xFF3A2B1C)
private val WarmSepiaBorder = Color(0xFFD6C3A1)

@Composable
fun BrowserStage(
    isCompactWidth: Boolean,
    dockMode: DockMode,
    glassIntensity: Float,
    density: UiDensity,
    engines: List<BrowserEngineState>,
    primaryEngine: BrowserEngineState,
    secondaryEngine: BrowserEngineState,
    primaryRuntimeMeta: WebEngineRuntimeMeta,
    secondaryRuntimeMeta: WebEngineRuntimeMeta,
    isSplitViewEnabled: Boolean,
    omniboxText: String,
    matchingRoutePreview: RoutingRuleEntity?,
    selectedSearchEngine: SearchEngineProvider,
    isBurningPrivacy: Boolean,
    activeDownloadCount: Int,
    isDesktopSiteMode: Boolean,
    isIncognitoMode: Boolean,
    isReaderModeEnabled: Boolean,
    readerZoomPercent: Int,
    strictSafetyMode: Boolean,
    matchingVaultEntry: VaultEntryEntity?,
    blockedSafetyPrompt: StrictSafetyResult?,
    blockedExternalUrlPrompt: String?,
    isFindInPageOpen: Boolean,
    findInPageQuery: String,
    isOnline: Boolean,
    offlineGameHighScore: Int,
    hideTopOmnibox: Boolean = false,
    adaptiveTintColor: Color? = null,
    trueOledDarkMode: Boolean = false,
    edgeSwipeLeftAction: GestureAction = GestureAction.SCROLL_TO_TOP,
    edgeSwipeRightAction: GestureAction = GestureAction.OPEN_TAB_SWITCHER,
    onTriggerGestureAction: (GestureAction) -> Unit = {},
    getOrCreateWebView: (BrowserEngineId, String) -> WebView,
    onOmniboxChange: (String) -> Unit,
    onSubmitOmnibox: (String, Boolean) -> Unit,
    onSelectPrimaryBrowser: (BrowserEngineId) -> Unit,
    onSelectSecondaryBrowser: (BrowserEngineId) -> Unit,
    onGoBack: () -> Unit,
    onGoForward: () -> Unit,
    onReloadOrStop: () -> Unit,
    onFindNextInPage: (Boolean) -> Unit,
    onToggleSplitView: () -> Unit,
    onSwapSplitPanes: () -> Unit,
    onBurnAndSwitch: () -> Unit,
    onToggleIncognitoMode: () -> Unit,
    onToggleReaderMode: () -> Unit,
    onAdjustReaderZoom: (Int) -> Unit,
    onOpenSiteInspector: () -> Unit,
    onOpenVoiceAssistant: () -> Unit,
    onRequestVaultAutofill: (VaultEntryEntity) -> Unit,
    onOpenHomeHub: () -> Unit,
    onOpenThreeDotMenu: () -> Unit,
    onFindInPageQueryChange: (String) -> Unit,
    onCloseFindInPage: () -> Unit,
    onOpenSheet: (ActiveModalSheet, PowerExtrasTab?) -> Unit,
    onOpenAiDrawer: () -> Unit,
    onOpenCommandPalette: () -> Unit,
    onOpenCompactRail: () -> Unit,
    onSaveToClipboard: (String) -> Unit,
    onDismissBlockedSafety: () -> Unit,
    onAllowExternalRedirect: () -> Unit,
    onDismissExternalRedirect: () -> Unit,
    onSubmitOfflineGameScore: (Int) -> Unit,
    onRetryConnection: () -> Unit,
    modifier: Modifier = Modifier
) {
    val paddingUnit = if (density == UiDensity.COMPACT) 8.dp else 12.dp

    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = paddingUnit, vertical = paddingUnit),
            verticalArrangement = Arrangement.spacedBy(paddingUnit)
        ) {
            // Top Engine Quick-Switch Strip + Navigation + Omnibox
            GlassPanel(
                glassIntensity = if (trueOledDarkMode) 1.0f else glassIntensity,
                accentColor = adaptiveTintColor ?: primaryEngine.id.badgeColor,
                isHighlighted = adaptiveTintColor != null,
                cornerRadius = 16.dp
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (isCompactWidth && dockMode == DockMode.VERTICAL_RAIL) {
                            IconButton(
                                onClick = onOpenCompactRail,
                                modifier = Modifier
                                    .size(42.dp)
                                    .testTag("compact_rail_menu_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Menu,
                                    contentDescription = "Open Spaces & Engines sidebar",
                                    tint = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }

                        IconButton(
                            onClick = onOpenHomeHub,
                            modifier = Modifier
                                .size(42.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant)
                                .testTag("stage_home_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Home,
                                contentDescription = "Return to Home, News & Media",
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        }

                        // Quick Engine Switcher Row
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            engines.forEach { engine ->
                                val isActive = engine.id == primaryEngine.id
                                val isHibernated = engine.status == EngineStatus.HIBERNATED
                                Surface(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable { onSelectPrimaryBrowser(engine.id) }
                                        .testTag("dock_engine_${engine.id.name.lowercase()}"),
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (isActive) engine.id.badgeColor.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surfaceVariant,
                                    border = BorderStroke(
                                        1.dp,
                                        if (isActive) engine.id.badgeColor else MaterialTheme.colorScheme.outline
                                    )
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        BrowserEngineAvatar(
                                            engineId = engine.id,
                                            size = 20.dp,
                                            isHibernated = isHibernated
                                        )
                                        Column {
                                            Text(
                                                text = engine.id.shortCode,
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            Text(
                                                text = if (isHibernated) "ZZZ ${engine.ramMb}M" else "${engine.ramMb}M",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (engine.status == EngineStatus.HARDENED_PRIVACY) StatusCyan else MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Warm Sepia Reader Mode Toggle + Split View + AI + Menu
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(
                                onClick = onToggleReaderMode,
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(
                                        if (isReaderModeEnabled) WarmSepiaPaperBg
                                        else MaterialTheme.colorScheme.surfaceVariant
                                    )
                                    .testTag("stage_reader_mode_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AutoStories,
                                    contentDescription = "Toggle Warm Sepia Reader Mode",
                                    tint = if (isReaderModeEnabled) WarmSepiaInk else MaterialTheme.colorScheme.onSurface
                                )
                            }

                            IconButton(
                                onClick = onToggleSplitView,
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(
                                        if (isSplitViewEnabled) MaterialTheme.colorScheme.primary.copy(alpha = 0.22f)
                                        else MaterialTheme.colorScheme.surfaceVariant
                                    )
                                    .testTag("toggle_split_view_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Splitscreen,
                                    contentDescription = "Toggle Dual-Browser Split View",
                                    tint = if (isSplitViewEnabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                )
                            }

                            AnimatedVisibility(
                                visible = isSplitViewEnabled,
                                enter = fadeIn(tween(200)) + expandHorizontally(),
                                exit = fadeOut(tween(150)) + shrinkHorizontally()
                            ) {
                                IconButton(
                                    onClick = onSwapSplitPanes,
                                    modifier = Modifier
                                        .size(42.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(MaterialTheme.colorScheme.surfaceVariant)
                                        .testTag("swap_split_panes_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.SwapHoriz,
                                        contentDescription = "Swap Split Browser Panes",
                                        tint = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }

                            IconButton(
                                onClick = onOpenAiDrawer,
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.16f))
                                    .testTag("stage_ai_copilot_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AutoAwesome,
                                    contentDescription = "Open Gemini AI Co-Pilot",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }

                            IconButton(
                                onClick = onOpenThreeDotMenu,
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(MaterialTheme.colorScheme.surfaceVariant)
                                    .testTag("stage_three_dot_menu_button")
                            ) {
                                BadgedBox(
                                    badge = {
                                        if (activeDownloadCount > 0) {
                                            Badge(containerColor = MaterialTheme.colorScheme.primary) {
                                                Text(activeDownloadCount.toString(), color = Color.White)
                                            }
                                        }
                                    }
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.MoreVert,
                                        contentDescription = "Open browser menu",
                                        tint = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }

                    // WebView Back / Forward / Reload + Omnibox + Voice Mic + Burn & Switch (hidden on phones when bottom thumb bar is active)
                    if (!hideTopOmnibox) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        IconButton(
                            onClick = onGoBack,
                            enabled = primaryRuntimeMeta.canGoBack,
                            modifier = Modifier
                                .size(38.dp)
                                .testTag("webview_back_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Back",
                                tint = if (primaryRuntimeMeta.canGoBack) MaterialTheme.colorScheme.onSurface
                                else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.38f),
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        IconButton(
                            onClick = onGoForward,
                            enabled = primaryRuntimeMeta.canGoForward,
                            modifier = Modifier
                                .size(38.dp)
                                .testTag("webview_forward_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = "Forward",
                                tint = if (primaryRuntimeMeta.canGoForward) MaterialTheme.colorScheme.onSurface
                                else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.38f),
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        IconButton(
                            onClick = onReloadOrStop,
                            modifier = Modifier
                                .size(38.dp)
                                .testTag("webview_reload_button")
                        ) {
                            Icon(
                                imageVector = if (primaryRuntimeMeta.isLoading) Icons.Rounded.Close else Icons.Rounded.Refresh,
                                contentDescription = if (primaryRuntimeMeta.isLoading) "Stop loading" else "Reload page",
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        OutlinedTextField(
                            value = omniboxText,
                            onValueChange = onOmniboxChange,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("omnibox_url_input"),
                            singleLine = true,
                            textStyle = MaterialTheme.typography.labelMedium.copy(
                                color = MaterialTheme.colorScheme.onSurface
                            ),
                            placeholder = {
                                Text(
                                    "Search ${selectedSearchEngine.displayName} or enter URL...",
                                    style = MaterialTheme.typography.bodySmall,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            leadingIcon = {
                                IconButton(
                                    onClick = onOpenSiteInspector,
                                    modifier = Modifier
                                        .size(34.dp)
                                        .testTag("omnibox_site_inspector_button")
                                ) {
                                    Icon(
                                        imageVector = if (primaryRuntimeMeta.isSecureHttps) Icons.Rounded.Lock else Icons.Rounded.Warning,
                                        contentDescription = "Open Site Security Inspector",
                                        tint = when {
                                            !primaryRuntimeMeta.isSecureHttps -> StatusCrimson
                                            primaryEngine.status == EngineStatus.HARDENED_PRIVACY -> StatusCyan
                                            else -> StatusEmerald
                                        },
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            },
                            trailingIcon = {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                                    modifier = Modifier.padding(end = 4.dp)
                                ) {
                                    if (matchingRoutePreview != null) {
                                        val ruleTarget = BrowserEngineId.entries.find { it.name == matchingRoutePreview.targetBrowserId }
                                        if (ruleTarget != null) {
                                            Surface(
                                                shape = RoundedCornerShape(8.dp),
                                                color = ruleTarget.badgeColor.copy(alpha = 0.2f),
                                                modifier = Modifier.clickable {
                                                    onOpenSheet(ActiveModalSheet.ROUTING_RULES, null)
                                                }
                                            ) {
                                                Text(
                                                    text = "→ ${ruleTarget.shortCode}",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = ruleTarget.badgeColor,
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                                                )
                                            }
                                        }
                                    }
                                    IconButton(
                                        onClick = onOpenVoiceAssistant,
                                        modifier = Modifier
                                            .size(34.dp)
                                            .testTag("omnibox_voice_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Mic,
                                            contentDescription = "Voice Assistant",
                                            tint = StatusCyan,
                                            modifier = Modifier.size(17.dp)
                                        )
                                    }
                                    IconButton(
                                        onClick = { onSubmitOmnibox(omniboxText, false) },
                                        modifier = Modifier
                                            .size(34.dp)
                                            .testTag("omnibox_go_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                            contentDescription = "Navigate URL",
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                            },
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Go),
                            keyboardActions = KeyboardActions(onGo = { onSubmitOmnibox(omniboxText, false) }),
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = MaterialTheme.colorScheme.primary,
                                unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                                focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant
                            )
                        )

                        Button(
                            onClick = onBurnAndSwitch,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = StatusCrimson.copy(alpha = 0.2f),
                                contentColor = StatusCrimson
                            ),
                            border = BorderStroke(1.dp, StatusCrimson.copy(alpha = 0.6f)),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("burn_and_switch_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.LocalFireDepartment,
                                contentDescription = "Burn trackers and switch to Hardened Shield",
                                modifier = Modifier.size(18.dp)
                            )
                            if (!isCompactWidth) {
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Burn & Switch",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                    }

                    // Status, Vault Autofill & Utility Chips Row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        PrivacyShieldBadge(
                            trackersBlocked = primaryEngine.trackersBlocked,
                            cookiesCount = primaryEngine.cookiesCount,
                            isHardened = primaryEngine.status == EngineStatus.HARDENED_PRIVACY,
                            onClick = onOpenSiteInspector
                        )
                        if (matchingVaultEntry != null) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = StatusEmerald.copy(alpha = 0.16f),
                                border = BorderStroke(1.dp, StatusEmerald.copy(alpha = 0.55f)),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { onRequestVaultAutofill(matchingVaultEntry) }
                                    .testTag("stage_vault_autofill_chip")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Icon(Icons.Rounded.Key, contentDescription = "Autofill matching credential", tint = StatusEmerald, modifier = Modifier.size(14.dp))
                                    Text(
                                        text = "Autofill ${matchingVaultEntry.username}",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = StatusEmerald
                                    )
                                }
                            }
                        }
                        if (isIncognitoMode) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = StatusCyan.copy(alpha = 0.18f),
                                border = BorderStroke(1.dp, StatusCyan.copy(alpha = 0.5f)),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { onToggleIncognitoMode() }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(Icons.Rounded.VisibilityOff, contentDescription = "Incognito active", tint = StatusCyan, modifier = Modifier.size(14.dp))
                                    Text("Guest Shred", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = StatusCyan)
                                }
                            }
                        }
                        if (isDesktopSiteMode) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.primaryContainer
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(Icons.Rounded.DesktopWindows, contentDescription = "Desktop Site enabled", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(14.dp))
                                    Text("Desktop Site", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onPrimaryContainer)
                                }
                            }
                        }
                        QuickPillChip(
                            icon = Icons.Rounded.Key,
                            label = "Vault",
                            tag = "stage_vault_chip",
                            onClick = { onOpenSheet(ActiveModalSheet.PRISM_VAULT, null) }
                        )
                        QuickPillChip(
                            icon = Icons.Rounded.AltRoute,
                            label = "Rules",
                            tag = "stage_rules_chip",
                            onClick = { onOpenSheet(ActiveModalSheet.ROUTING_RULES, null) }
                        )
                        QuickPillChip(
                            icon = Icons.Rounded.Download,
                            label = if (activeDownloadCount > 0) "Downloads ($activeDownloadCount)" else "Downloads",
                            tag = "stage_downloads_chip",
                            onClick = { onOpenSheet(ActiveModalSheet.DOWNLOADS, null) }
                        )
                        QuickPillChip(
                            icon = Icons.Rounded.QrCode2,
                            label = "QR",
                            tag = "stage_qr_chip",
                            onClick = { onOpenSheet(ActiveModalSheet.POWER_EXTRAS, PowerExtrasTab.QR_HANDOFF) }
                        )
                        QuickPillChip(
                            icon = Icons.Rounded.Search,
                            label = "Cmd+K",
                            tag = "stage_cmdk_chip",
                            onClick = onOpenCommandPalette
                        )
                    }

                    // Warm Sepia Paper Reader Mode Bar
                    AnimatedVisibility(
                        visible = isReaderModeEnabled,
                        enter = fadeIn(tween(240)) + expandVertically(),
                        exit = fadeOut(tween(180)) + shrinkVertically()
                    ) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = WarmSepiaPaperBg,
                            border = BorderStroke(1.dp, WarmSepiaBorder),
                            modifier = Modifier.testTag("reader_mode_sepia_bar")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(Icons.Rounded.AutoStories, contentDescription = "Sepia Reader Mode", tint = WarmSepiaInk, modifier = Modifier.size(16.dp))
                                    Text(
                                        text = "Warm Sepia Reader • $readerZoomPercent%",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = WarmSepiaInk
                                    )
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                                    TextButton(
                                        onClick = { onAdjustReaderZoom(-10) },
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                        modifier = Modifier.height(30.dp)
                                    ) {
                                        Text("A-", color = WarmSepiaInk, fontWeight = FontWeight.Bold)
                                    }
                                    TextButton(
                                        onClick = { onAdjustReaderZoom(10) },
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                        modifier = Modifier.height(30.dp)
                                    ) {
                                        Text("A+", color = WarmSepiaInk, fontWeight = FontWeight.Bold)
                                    }
                                    TextButton(
                                        onClick = onToggleReaderMode,
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                        modifier = Modifier.height(30.dp)
                                    ) {
                                        Text("Exit", color = WarmSepiaInk, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }

                    // Inline Find-in-Page Bar
                    AnimatedVisibility(
                        visible = isFindInPageOpen,
                        enter = fadeIn(tween(220)) + expandVertically(),
                        exit = fadeOut(tween(160)) + shrinkVertically()
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = findInPageQuery,
                                onValueChange = onFindInPageQueryChange,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("find_in_page_input"),
                                singleLine = true,
                                placeholder = { Text("Find text in active page...") },
                                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = "Find in page") }
                            )
                            TextButton(onClick = { onFindNextInPage(false) }) { Text("Prev") }
                            TextButton(onClick = { onFindNextInPage(true) }) { Text("Next") }
                            IconButton(onClick = onCloseFindInPage, modifier = Modifier.minimumInteractiveComponentSize()) {
                                Icon(Icons.Rounded.Close, contentDescription = "Close Find in Page")
                            }
                        }
                    }
                }
            }

            // Live WebView Viewport(s) with smooth fade when toggling Split View
            AnimatedContent(
                targetState = isSplitViewEnabled,
                transitionSpec = { fadeIn(tween(260)) togetherWith fadeOut(tween(180)) },
                label = "splitViewFade",
                modifier = Modifier.weight(1f)
            ) { splitEnabled ->
                if (splitEnabled) {
                    if (isCompactWidth) {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(paddingUnit)
                        ) {
                            LiveBrowserViewport(
                                engine = primaryEngine,
                                runtimeMeta = primaryRuntimeMeta,
                                allEngines = engines,
                                isSecondaryPane = false,
                                isDesktopSiteMode = isDesktopSiteMode,
                                isReaderModeEnabled = isReaderModeEnabled,
                                strictSafetyMode = strictSafetyMode,
                                blockedSafetyPrompt = blockedSafetyPrompt,
                                isOnline = isOnline,
                                offlineGameHighScore = offlineGameHighScore,
                                glassIntensity = glassIntensity,
                                getOrCreateWebView = getOrCreateWebView,
                                onSwitchPaneEngine = onSelectPrimaryBrowser,
                                onOpenSiteInspector = onOpenSiteInspector,
                                onToggleReaderMode = onToggleReaderMode,
                                onSaveToClipboard = onSaveToClipboard,
                                onDismissBlockedSafety = onDismissBlockedSafety,
                                onOpenSafetySettings = { onOpenSheet(ActiveModalSheet.LAYOUT_STUDIO, null) },
                                onSubmitOfflineGameScore = onSubmitOfflineGameScore,
                                onRetryConnection = onRetryConnection,
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth()
                            )
                            LiveBrowserViewport(
                                engine = secondaryEngine,
                                runtimeMeta = secondaryRuntimeMeta,
                                allEngines = engines,
                                isSecondaryPane = true,
                                isDesktopSiteMode = isDesktopSiteMode,
                                isReaderModeEnabled = isReaderModeEnabled,
                                strictSafetyMode = strictSafetyMode,
                                blockedSafetyPrompt = null,
                                isOnline = isOnline,
                                offlineGameHighScore = offlineGameHighScore,
                                glassIntensity = glassIntensity,
                                getOrCreateWebView = getOrCreateWebView,
                                onSwitchPaneEngine = onSelectSecondaryBrowser,
                                onOpenSiteInspector = onOpenSiteInspector,
                                onToggleReaderMode = onToggleReaderMode,
                                onSaveToClipboard = onSaveToClipboard,
                                onDismissBlockedSafety = onDismissBlockedSafety,
                                onOpenSafetySettings = { onOpenSheet(ActiveModalSheet.LAYOUT_STUDIO, null) },
                                onSubmitOfflineGameScore = onSubmitOfflineGameScore,
                                onRetryConnection = onRetryConnection,
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth()
                            )
                        }
                    } else {
                        Row(
                            modifier = Modifier.fillMaxSize(),
                            horizontalArrangement = Arrangement.spacedBy(paddingUnit)
                        ) {
                            LiveBrowserViewport(
                                engine = primaryEngine,
                                runtimeMeta = primaryRuntimeMeta,
                                allEngines = engines,
                                isSecondaryPane = false,
                                isDesktopSiteMode = isDesktopSiteMode,
                                isReaderModeEnabled = isReaderModeEnabled,
                                strictSafetyMode = strictSafetyMode,
                                blockedSafetyPrompt = blockedSafetyPrompt,
                                isOnline = isOnline,
                                offlineGameHighScore = offlineGameHighScore,
                                glassIntensity = glassIntensity,
                                getOrCreateWebView = getOrCreateWebView,
                                onSwitchPaneEngine = onSelectPrimaryBrowser,
                                onOpenSiteInspector = onOpenSiteInspector,
                                onToggleReaderMode = onToggleReaderMode,
                                onSaveToClipboard = onSaveToClipboard,
                                onDismissBlockedSafety = onDismissBlockedSafety,
                                onOpenSafetySettings = { onOpenSheet(ActiveModalSheet.LAYOUT_STUDIO, null) },
                                onSubmitOfflineGameScore = onSubmitOfflineGameScore,
                                onRetryConnection = onRetryConnection,
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                            )
                            LiveBrowserViewport(
                                engine = secondaryEngine,
                                runtimeMeta = secondaryRuntimeMeta,
                                allEngines = engines,
                                isSecondaryPane = true,
                                isDesktopSiteMode = isDesktopSiteMode,
                                isReaderModeEnabled = isReaderModeEnabled,
                                strictSafetyMode = strictSafetyMode,
                                blockedSafetyPrompt = null,
                                isOnline = isOnline,
                                offlineGameHighScore = offlineGameHighScore,
                                glassIntensity = glassIntensity,
                                getOrCreateWebView = getOrCreateWebView,
                                onSwitchPaneEngine = onSelectSecondaryBrowser,
                                onOpenSiteInspector = onOpenSiteInspector,
                                onToggleReaderMode = onToggleReaderMode,
                                onSaveToClipboard = onSaveToClipboard,
                                onDismissBlockedSafety = onDismissBlockedSafety,
                                onOpenSafetySettings = { onOpenSheet(ActiveModalSheet.LAYOUT_STUDIO, null) },
                                onSubmitOfflineGameScore = onSubmitOfflineGameScore,
                                onRetryConnection = onRetryConnection,
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                            )
                        }
                    }
                } else {
                    LiveBrowserViewport(
                        engine = primaryEngine,
                        runtimeMeta = primaryRuntimeMeta,
                        allEngines = engines,
                        isSecondaryPane = false,
                        isDesktopSiteMode = isDesktopSiteMode,
                        isReaderModeEnabled = isReaderModeEnabled,
                        strictSafetyMode = strictSafetyMode,
                        blockedSafetyPrompt = blockedSafetyPrompt,
                        isOnline = isOnline,
                        offlineGameHighScore = offlineGameHighScore,
                        glassIntensity = glassIntensity,
                        getOrCreateWebView = getOrCreateWebView,
                        onSwitchPaneEngine = onSelectPrimaryBrowser,
                        onOpenSiteInspector = onOpenSiteInspector,
                        onToggleReaderMode = onToggleReaderMode,
                        onSaveToClipboard = onSaveToClipboard,
                        onDismissBlockedSafety = onDismissBlockedSafety,
                        onOpenSafetySettings = { onOpenSheet(ActiveModalSheet.LAYOUT_STUDIO, null) },
                        onSubmitOfflineGameScore = onSubmitOfflineGameScore,
                        onRetryConnection = onRetryConnection,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }

        // Optional External App Handoff Prompt Banner (never automatic)
        AnimatedVisibility(
            visible = blockedExternalUrlPrompt != null,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(16.dp)
        ) {
            if (blockedExternalUrlPrompt != null) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
                    tonalElevation = 10.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = "External scheme link", tint = MaterialTheme.colorScheme.primary)
                        Column(modifier = Modifier.weight(1f)) {
                            Text("External App Link Requested", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text(blockedExternalUrlPrompt, style = MaterialTheme.typography.labelSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        TextButton(onClick = onDismissExternalRedirect) { Text("Block") }
                        Button(onClick = onAllowExternalRedirect) { Text("Open") }
                    }
                }
            }
        }

        // Left & Right Edge Swipe Gesture Triggers
        if (edgeSwipeLeftAction != GestureAction.NONE) {
            var leftDrag by remember { mutableStateOf(0f) }
            Box(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .width(14.dp)
                    .fillMaxHeight(0.65f)
                    .pointerInput(edgeSwipeLeftAction) {
                        detectHorizontalDragGestures(
                            onDragStart = { leftDrag = 0f },
                            onHorizontalDrag = { _, dragAmount -> leftDrag += dragAmount },
                            onDragEnd = {
                                if (leftDrag > 44f) onTriggerGestureAction(edgeSwipeLeftAction)
                                leftDrag = 0f
                            }
                        )
                    }
            )
        }
        if (edgeSwipeRightAction != GestureAction.NONE) {
            var rightDrag by remember { mutableStateOf(0f) }
            Box(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .width(14.dp)
                    .fillMaxHeight(0.65f)
                    .pointerInput(edgeSwipeRightAction) {
                        detectHorizontalDragGestures(
                            onDragStart = { rightDrag = 0f },
                            onHorizontalDrag = { _, dragAmount -> rightDrag += dragAmount },
                            onDragEnd = {
                                if (rightDrag < -44f) onTriggerGestureAction(edgeSwipeRightAction)
                                rightDrag = 0f
                            }
                        )
                    }
            )
        }

        // Privacy Burn Wipe Animation Overlay
        AnimatedVisibility(
            visible = isBurningPrivacy,
            enter = fadeIn(tween(180)),
            exit = fadeOut(tween(260)),
            modifier = Modifier.fillMaxSize()
        ) {
            PrivacyBurnWipeOverlay()
        }
    }
}

@Composable
private fun QuickPillChip(
    icon: ImageVector,
    label: String,
    tag: String,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .testTag(tag),
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(icon, contentDescription = label, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(14.dp))
            Text(label, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
        }
    }
}

@Composable
fun LiveBrowserViewport(
    engine: BrowserEngineState,
    runtimeMeta: WebEngineRuntimeMeta,
    allEngines: List<BrowserEngineState>,
    isSecondaryPane: Boolean,
    isDesktopSiteMode: Boolean,
    isReaderModeEnabled: Boolean,
    strictSafetyMode: Boolean,
    blockedSafetyPrompt: StrictSafetyResult?,
    isOnline: Boolean,
    offlineGameHighScore: Int,
    glassIntensity: Float,
    getOrCreateWebView: (BrowserEngineId, String) -> WebView,
    onSwitchPaneEngine: (BrowserEngineId) -> Unit,
    onOpenSiteInspector: () -> Unit,
    onToggleReaderMode: () -> Unit,
    onSaveToClipboard: (String) -> Unit,
    onDismissBlockedSafety: () -> Unit,
    onOpenSafetySettings: () -> Unit,
    onSubmitOfflineGameScore: (Int) -> Unit,
    onRetryConnection: () -> Unit,
    modifier: Modifier = Modifier
) {
    var pickerExpanded by remember { mutableStateOf(false) }

    val headerBgColor by animateColorAsState(
        targetValue = if (isReaderModeEnabled) WarmSepiaPaperBg else engine.id.badgeColor.copy(alpha = 0.12f),
        animationSpec = tween(260),
        label = "viewportHeaderBg"
    )
    val viewportBgColor by animateColorAsState(
        targetValue = if (isReaderModeEnabled) WarmSepiaPaperBg else Color(0xFF0E1117),
        animationSpec = tween(260),
        label = "viewportBodyBg"
    )
    val isNetworkOfflineError = !isOnline || runtimeMeta.lastError?.let { err ->
        err.contains("INTERNET", true) ||
            err.contains("DISCONNECTED", true) ||
            err.contains("NAME_NOT_RESOLVED", true) ||
            err.contains("CONNECTION", true) ||
            err.contains("TIMED_OUT", true) ||
            err.contains("ERR_", true)
    } == true

    GlassPanel(
        modifier = modifier.testTag(if (isSecondaryPane) "secondary_browser_viewport" else "primary_browser_viewport"),
        glassIntensity = glassIntensity,
        isHighlighted = !isSecondaryPane,
        accentColor = if (isReaderModeEnabled) WarmSepiaBorder else engine.id.badgeColor,
        cornerRadius = 18.dp
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Browser Chrome Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(headerBgColor)
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Box {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { pickerExpanded = true }
                            .minimumInteractiveComponentSize()
                            .padding(horizontal = 6.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        BrowserEngineAvatar(
                            engineId = engine.id,
                            size = 22.dp,
                            isHibernated = engine.status == EngineStatus.HIBERNATED
                        )
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = engine.id.displayName,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isReaderModeEnabled) WarmSepiaInk else MaterialTheme.colorScheme.onSurface
                                )
                                Icon(
                                    imageVector = Icons.Rounded.KeyboardArrowDown,
                                    contentDescription = "Change viewport browser engine",
                                    tint = if (isReaderModeEnabled) WarmSepiaInk else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            Text(
                                text = "${engine.id.defaultIsolation} • ${String.format(Locale.US, "%.1f", engine.cpuPercent)}% CPU" +
                                    if (isDesktopSiteMode) " • DESKTOP" else "",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isReaderModeEnabled) WarmSepiaInk.copy(alpha = 0.78f) else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    DropdownMenu(
                        expanded = pickerExpanded,
                        onDismissRequest = { pickerExpanded = false }
                    ) {
                        allEngines.forEach { candidate ->
                            DropdownMenuItem(
                                text = { Text("${candidate.id.displayName} (${candidate.ramMb} MB)") },
                                onClick = {
                                    pickerExpanded = false
                                    onSwitchPaneEngine(candidate.id)
                                }
                            )
                        }
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    if (strictSafetyMode) {
                        Icon(
                            imageVector = Icons.Rounded.Shield,
                            contentDescription = "Strict Content Safety Active",
                            tint = StatusEmerald,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    EngineStatusChip(status = engine.status)
                    IconButton(
                        onClick = onToggleReaderMode,
                        modifier = Modifier.size(34.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoStories,
                            contentDescription = "Toggle Reader Mode",
                            tint = if (isReaderModeEnabled) WarmSepiaInk else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    IconButton(
                        onClick = { onSaveToClipboard(engine.activeUrl) },
                        modifier = Modifier.size(34.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ContentCopy,
                            contentDescription = "Copy URL to Universal Clipboard",
                            tint = if (isReaderModeEnabled) WarmSepiaInk else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                    IconButton(
                        onClick = onOpenSiteInspector,
                        modifier = Modifier.size(34.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Lock,
                            contentDescription = "Site Security Inspector",
                            tint = if (runtimeMeta.isSecureHttps) StatusEmerald else StatusCrimson,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }
            }

            if (runtimeMeta.isLoading) {
                LinearProgressIndicator(
                    progress = { (runtimeMeta.loadProgress.coerceIn(5, 100)) / 100f },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(3.dp),
                    color = engine.id.badgeColor
                )
            } else {
                HorizontalDivider(color = MaterialTheme.colorScheme.outline)
            }

            // Main Live WebView Container OR Strict Content Safety Blocked Interstitial OR Endless Offline Game
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .background(viewportBgColor)
            ) {
                val viewportMode = when {
                    blockedSafetyPrompt != null && !blockedSafetyPrompt.allowed -> "BLOCKED"
                    isNetworkOfflineError -> "OFFLINE_GAME"
                    else -> "WEB_${engine.id.name}"
                }

                AnimatedContent(
                    targetState = viewportMode,
                    transitionSpec = { fadeIn(tween(260)) togetherWith fadeOut(tween(180)) },
                    label = "viewportContentFade",
                    modifier = Modifier.fillMaxSize()
                ) { mode ->
                    when {
                        mode == "BLOCKED" && blockedSafetyPrompt != null -> {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(64.dp)
                                        .clip(CircleShape)
                                        .background(StatusCrimson.copy(alpha = 0.18f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Shield,
                                        contentDescription = "Blocked by Strict Safety Filter",
                                        tint = StatusCrimson,
                                        modifier = Modifier.size(34.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.height(14.dp))
                                Text(
                                    text = "Blocked by Prism Strict Safety Shield",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = blockedSafetyPrompt.reason
                                        ?: "This destination violated Prism's safety policy (${blockedSafetyPrompt.category ?: "Restricted Content"}).",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFFD1D5DB)
                                )
                                Spacer(modifier = Modifier.height(16.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Button(onClick = onDismissBlockedSafety) {
                                        Text("Back to Safety")
                                    }
                                    OutlinedButton(onClick = onOpenSafetySettings) {
                                        Text("Safety Settings")
                                    }
                                }
                            }
                        }

                        mode == "OFFLINE_GAME" -> {
                            OfflinePrismGamePanel(
                                isOnline = isOnline,
                                highScore = offlineGameHighScore,
                                errorReason = runtimeMeta.lastError ?: "Internet connection lost",
                                showCloseButton = false,
                                onSubmitScore = onSubmitOfflineGameScore,
                                onRetryConnection = onRetryConnection,
                                modifier = Modifier.fillMaxSize()
                            )
                        }

                        else -> {
                            key(engine.id) {
                                AndroidView(
                                    modifier = Modifier.fillMaxSize(),
                                    factory = {
                                        val wv = getOrCreateWebView(engine.id, engine.activeUrl)
                                        (wv.parent as? ViewGroup)?.removeView(wv)
                                        wv
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PrivacyBurnWipeOverlay() {
    val infiniteTransition = rememberInfiniteTransition(label = "burnScan")
    val sweep by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(850, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "sweep"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        StatusCrimson.copy(alpha = 0.35f),
                        Color(0xFF090B10).copy(alpha = 0.92f),
                        StatusCyan.copy(alpha = 0.25f + 0.15f * sweep)
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.padding(24.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(CircleShape)
                    .background(StatusCrimson.copy(alpha = 0.25f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.LocalFireDepartment,
                    contentDescription = "Burning trackers",
                    tint = StatusCrimson,
                    modifier = Modifier.size(38.dp)
                )
            }
            Text(
                text = "PURGING TRACKERS & UTM PARAMS",
                style = MaterialTheme.typography.titleMedium,
                color = Color.White
            )
            Text(
                text = "Sanitizing session cookies → Relaunching inside Hardened Shield...",
                style = MaterialTheme.typography.bodyMedium,
                color = StatusCyan
            )
        }
    }
}
