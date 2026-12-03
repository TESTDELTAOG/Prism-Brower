package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.Contrast
import androidx.compose.material.icons.rounded.DataSaverOn
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Mouse
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.ActiveModalSheet
import com.example.model.BrowserEngineState
import com.example.model.EngineStatus
import com.example.model.GestureAction
import com.example.model.LayoutSettings
import com.example.model.PowerExtrasTab
import com.example.model.QuickActionType
import com.example.model.ToolbarAlignment
import com.example.model.ToolbarButtonType
import com.example.model.WebEngineRuntimeMeta
import com.example.ui.theme.StatusCrimson
import com.example.ui.theme.StatusCyan
import com.example.ui.theme.StatusEmerald

@Composable
fun ThumbNavigationBar(
    omniboxText: String,
    primaryEngine: BrowserEngineState,
    runtimeMeta: WebEngineRuntimeMeta,
    tabsCount: Int,
    settings: LayoutSettings,
    adaptiveTintColor: Color?,
    reachabilityEnabled: Boolean,
    isReaderModeEnabled: Boolean,
    onOmniboxChange: (String) -> Unit,
    onSubmitOmnibox: (String) -> Unit,
    onSwipeTabDirection: (Int) -> Unit,
    onGoBack: () -> Unit,
    onGoForward: () -> Unit,
    onReloadOrStop: () -> Unit,
    onTriggerQuickAction: (QuickActionType) -> Unit,
    onSelectQuickActionType: (QuickActionType) -> Unit,
    onTriggerGestureAction: (GestureAction) -> Unit,
    onOpenTabSwitcher: () -> Unit,
    onOpenSiteInspector: () -> Unit,
    onToggleOledDark: () -> Unit,
    onToggleDataSaver: () -> Unit,
    onToggleReaderMode: () -> Unit,
    onToggleReachability: () -> Unit,
    onArchivePage: () -> Unit,
    onOpenAiDrawer: () -> Unit,
    onOpenThreeDotMenu: () -> Unit,
    onOpenSheet: (ActiveModalSheet, PowerExtrasTab?) -> Unit,
    modifier: Modifier = Modifier
) {
    var swipeAccumX by remember { mutableFloatStateOf(0f) }
    var quickActionMenuOpen by remember { mutableStateOf(false) }

    val baseSurface = if (settings.trueOledDarkMode) Color.Black else MaterialTheme.colorScheme.surface
    val tintedSurface by animateColorAsState(
        targetValue = if (adaptiveTintColor != null && settings.websiteAdaptiveTintEnabled && !settings.trueOledDarkMode) {
            adaptiveTintColor.copy(alpha = 0.20f)
        } else {
            Color.Transparent
        },
        animationSpec = tween(320),
        label = "thumbBarAdaptiveTint"
    )
    val borderColor by animateColorAsState(
        targetValue = adaptiveTintColor?.takeIf { settings.websiteAdaptiveTintEnabled }?.copy(alpha = 0.65f)
            ?: MaterialTheme.colorScheme.outline,
        animationSpec = tween(320),
        label = "thumbBarBorder"
    )

    val swipeHint = when {
        swipeAccumX > 36f -> "← Previous Tab"
        swipeAccumX < -36f -> "Next Tab →"
        else -> null
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .imePadding()
            .padding(horizontal = 10.dp, vertical = 6.dp)
            .testTag("thumb_navigation_bar")
    ) {
        AnimatedVisibility(
            visible = swipeHint != null,
            enter = fadeIn(tween(120)),
            exit = fadeOut(tween(150))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.92f)
                ) {
                    Text(
                        text = swipeHint.orEmpty(),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp)
                    )
                }
            }
        }

        Surface(
            shape = RoundedCornerShape(22.dp),
            color = baseSurface.copy(alpha = if (settings.trueOledDarkMode) 1f else settings.glassIntensity.coerceAtLeast(0.88f)),
            border = BorderStroke(1.dp, borderColor),
            tonalElevation = if (settings.trueOledDarkMode) 0.dp else 6.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(tintedSurface)
            ) {
                if (runtimeMeta.isLoading) {
                    LinearProgressIndicator(
                        progress = { runtimeMeta.loadProgress.coerceIn(5, 100) / 100f },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(2.5.dp),
                        color = adaptiveTintColor ?: primaryEngine.id.badgeColor
                    )
                }

                // Swipeable Bottom URL / Omnibox Pill
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                        .pointerInput(Unit) {
                            detectHorizontalDragGestures(
                                onDragStart = { swipeAccumX = 0f },
                                onHorizontalDrag = { _, dragAmount -> swipeAccumX += dragAmount },
                                onDragEnd = {
                                    when {
                                        swipeAccumX > 72f -> onSwipeTabDirection(-1)
                                        swipeAccumX < -72f -> onSwipeTabDirection(1)
                                    }
                                    swipeAccumX = 0f
                                },
                                onDragCancel = { swipeAccumX = 0f }
                            )
                        }
                        .pointerInput(settings.toolbarDoubleTapAction, settings.toolbarLongPressAction) {
                            detectTapGestures(
                                onDoubleTap = { onTriggerGestureAction(settings.toolbarDoubleTapAction) },
                                onLongPress = { onTriggerGestureAction(settings.toolbarLongPressAction) }
                            )
                        },
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    IconButton(
                        onClick = onOpenSiteInspector,
                        modifier = Modifier
                            .size(40.dp)
                            .testTag("bottom_site_inspector_button")
                    ) {
                        Icon(
                            imageVector = if (runtimeMeta.isSecureHttps) Icons.Rounded.Lock else Icons.Rounded.Warning,
                            contentDescription = "Site security & custom theme",
                            tint = when {
                                !runtimeMeta.isSecureHttps -> StatusCrimson
                                primaryEngine.status == EngineStatus.HARDENED_PRIVACY -> StatusCyan
                                else -> StatusEmerald
                            },
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (settings.trueOledDarkMode) Color(0xFF0A0A0A) else MaterialTheme.colorScheme.surfaceVariant,
                        border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)),
                        modifier = Modifier
                            .weight(1f)
                            .height(42.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            BrowserEngineAvatar(
                                engineId = primaryEngine.id,
                                size = 18.dp,
                                isHibernated = primaryEngine.status == EngineStatus.HIBERNATED
                            )
                            BasicTextField(
                                value = omniboxText,
                                onValueChange = onOmniboxChange,
                                singleLine = true,
                                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                                textStyle = MaterialTheme.typography.bodyMedium.copy(
                                    color = MaterialTheme.colorScheme.onSurface
                                ),
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Go),
                                keyboardActions = KeyboardActions(onGo = { onSubmitOmnibox(omniboxText) }),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("bottom_omnibox_input"),
                                decorationBox = { innerTextField ->
                                    if (omniboxText.isEmpty()) {
                                        Text(
                                            text = "Swipe bar for tabs • Search or URL...",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    innerTextField()
                                }
                            )
                            if (settings.dataSaverEnabled) {
                                Icon(
                                    imageVector = Icons.Rounded.DataSaverOn,
                                    contentDescription = "Data Saver active",
                                    tint = StatusEmerald,
                                    modifier = Modifier
                                        .size(16.dp)
                                        .clickable { onToggleDataSaver() }
                                )
                            }
                        }
                    }

                    IconButton(
                        onClick = onReloadOrStop,
                        modifier = Modifier
                            .size(40.dp)
                            .testTag("bottom_reload_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = "Reload page",
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }

                // Customizable Modular Toolbar Row (supports Right/Left-Handed alignment + 4–5 chosen icons)
                val orderedButtons = if (settings.toolbarAlignment == ToolbarAlignment.LEFT_HANDED) {
                    settings.toolbarButtons.reversed()
                } else {
                    settings.toolbarButtons
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp)
                        .padding(bottom = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    if (settings.toolbarAlignment == ToolbarAlignment.LEFT_HANDED) {
                        IconButton(
                            onClick = onOpenThreeDotMenu,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("bottom_menu_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.MoreVert,
                                contentDescription = "More browser options",
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    orderedButtons.forEach { btn ->
                        when (btn) {
                            ToolbarButtonType.BACK_FORWARD -> {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(
                                        onClick = onGoBack,
                                        enabled = runtimeMeta.canGoBack,
                                        modifier = Modifier
                                            .size(44.dp)
                                            .testTag("bottom_back_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                            contentDescription = "Back",
                                            tint = if (runtimeMeta.canGoBack) MaterialTheme.colorScheme.onSurface
                                            else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f),
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                    IconButton(
                                        onClick = onGoForward,
                                        enabled = runtimeMeta.canGoForward,
                                        modifier = Modifier
                                            .size(44.dp)
                                            .testTag("bottom_forward_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                            contentDescription = "Forward",
                                            tint = if (runtimeMeta.canGoForward) MaterialTheme.colorScheme.onSurface
                                            else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f),
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }

                            ToolbarButtonType.TAB_SWITCHER -> {
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .clickable { onOpenTabSwitcher() }
                                        .minimumInteractiveComponentSize()
                                        .testTag("bottom_tab_switcher_button"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(7.dp),
                                        color = Color.Transparent,
                                        border = BorderStroke(1.8.dp, MaterialTheme.colorScheme.onSurface),
                                        modifier = Modifier.size(22.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(
                                                text = tabsCount.coerceAtMost(99).toString(),
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                        }
                                    }
                                }
                            }

                            ToolbarButtonType.QUICK_ACTION -> {
                                Box {
                                    Surface(
                                        shape = CircleShape,
                                        color = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier
                                            .size(48.dp)
                                            .clip(CircleShape)
                                            .pointerInput(settings.quickActionType) {
                                                detectTapGestures(
                                                    onTap = { onTriggerQuickAction(settings.quickActionType) },
                                                    onLongPress = { quickActionMenuOpen = true }
                                                )
                                            }
                                            .testTag("bottom_quick_action_button")
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = quickActionIcon(settings.quickActionType),
                                                contentDescription = settings.quickActionType.label,
                                                tint = Color.White,
                                                modifier = Modifier.size(22.dp)
                                            )
                                        }
                                    }
                                    DropdownMenu(
                                        expanded = quickActionMenuOpen,
                                        onDismissRequest = { quickActionMenuOpen = false }
                                    ) {
                                        QuickActionType.entries.forEach { option ->
                                            DropdownMenuItem(
                                                text = {
                                                    Text(
                                                        text = if (option == settings.quickActionType) "✓ ${option.label}" else option.label,
                                                        fontWeight = if (option == settings.quickActionType) FontWeight.Bold else FontWeight.Normal
                                                    )
                                                },
                                                leadingIcon = {
                                                    Icon(quickActionIcon(option), contentDescription = option.label)
                                                },
                                                onClick = {
                                                    quickActionMenuOpen = false
                                                    onSelectQuickActionType(option)
                                                }
                                            )
                                        }
                                    }
                                }
                            }

                            ToolbarButtonType.QR_SCANNER -> {
                                ToolbarIconBtn(
                                    icon = Icons.Rounded.QrCodeScanner,
                                    desc = "Scan QR URL",
                                    tint = MaterialTheme.colorScheme.onSurface,
                                    tag = "bottom_qr_scanner_btn",
                                    onClick = { onOpenSheet(ActiveModalSheet.QR_SCANNER, null) }
                                )
                            }

                            ToolbarButtonType.DARK_MODE -> {
                                ToolbarIconBtn(
                                    icon = Icons.Rounded.Contrast,
                                    desc = "Toggle True OLED Dark",
                                    tint = if (settings.trueOledDarkMode) StatusCyan else MaterialTheme.colorScheme.onSurface,
                                    tag = "bottom_oled_dark_btn",
                                    onClick = onToggleOledDark
                                )
                            }

                            ToolbarButtonType.SHARE -> {
                                ToolbarIconBtn(
                                    icon = Icons.Rounded.Share,
                                    desc = "Share / QR Handoff",
                                    tint = MaterialTheme.colorScheme.onSurface,
                                    tag = "bottom_share_btn",
                                    onClick = { onOpenSheet(ActiveModalSheet.POWER_EXTRAS, PowerExtrasTab.QR_HANDOFF) }
                                )
                            }

                            ToolbarButtonType.READER_MODE -> {
                                ToolbarIconBtn(
                                    icon = Icons.Rounded.AutoStories,
                                    desc = "Toggle Reader Mode",
                                    tint = if (isReaderModeEnabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                    tag = "bottom_reader_btn",
                                    onClick = onToggleReaderMode
                                )
                            }

                            ToolbarButtonType.REACHABILITY -> {
                                ToolbarIconBtn(
                                    icon = Icons.Rounded.Mouse,
                                    desc = "Reachability Cursor",
                                    tint = if (reachabilityEnabled) StatusCyan else MaterialTheme.colorScheme.onSurface,
                                    tag = "bottom_reachability_btn",
                                    onClick = onToggleReachability
                                )
                            }

                            ToolbarButtonType.ARCHIVE_PAGE -> {
                                ToolbarIconBtn(
                                    icon = Icons.Rounded.BookmarkAdd,
                                    desc = "Archive page offline",
                                    tint = MaterialTheme.colorScheme.onSurface,
                                    tag = "bottom_archive_btn",
                                    onClick = onArchivePage
                                )
                            }

                            ToolbarButtonType.AI_COPILOT -> {
                                ToolbarIconBtn(
                                    icon = Icons.Rounded.AutoAwesome,
                                    desc = "Open Gemini Co-Pilot",
                                    tint = MaterialTheme.colorScheme.primary,
                                    tag = "bottom_ai_btn",
                                    onClick = onOpenAiDrawer
                                )
                            }
                        }
                    }

                    if (settings.toolbarAlignment == ToolbarAlignment.RIGHT_HANDED) {
                        IconButton(
                            onClick = onOpenThreeDotMenu,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("bottom_menu_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.MoreVert,
                                contentDescription = "More browser options",
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ToolbarIconBtn(
    icon: ImageVector,
    desc: String,
    tint: Color,
    tag: String,
    onClick: () -> Unit
) {
    IconButton(
        onClick = onClick,
        modifier = Modifier
            .size(48.dp)
            .testTag(tag)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = desc,
            tint = tint,
            modifier = Modifier.size(21.dp)
        )
    }
}

fun quickActionIcon(type: QuickActionType): ImageVector = when (type) {
    QuickActionType.NEW_TAB -> Icons.Rounded.Add
    QuickActionType.VOICE_SEARCH -> Icons.Rounded.Mic
    QuickActionType.QR_SCANNER -> Icons.Rounded.QrCodeScanner
    QuickActionType.REACHABILITY_CURSOR -> Icons.Rounded.TouchApp
    QuickActionType.ARCHIVE_PAGE -> Icons.Rounded.BookmarkAdd
    QuickActionType.TOGGLE_OLED_DARK -> Icons.Rounded.Contrast
    QuickActionType.SHARE_PAGE -> Icons.Rounded.Share
    QuickActionType.INCOGNITO_TAB -> Icons.Rounded.VisibilityOff
}
