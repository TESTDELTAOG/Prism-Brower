package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Route
import androidx.compose.material.icons.outlined.Workspaces
import androidx.compose.material.icons.rounded.AltRoute
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.NoteAlt
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material.icons.rounded.Work
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.data.local.BrowserTabEntity
import com.example.data.local.WorkspaceEntity
import com.example.model.ActiveModalSheet
import com.example.model.BrowserEngineId
import com.example.model.BrowserEngineState
import com.example.model.EngineStatus
import com.example.model.PowerExtrasTab
import com.example.model.UiDensity
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.StatusCrimson
import com.example.ui.theme.StatusCyan
import com.example.ui.theme.StatusEmerald
import com.example.ui.theme.StatusSlate

fun workspaceIcon(iconKey: String): ImageVector = when (iconKey) {
    "science" -> Icons.Rounded.Science
    "work" -> Icons.Rounded.Work
    "terminal" -> Icons.Rounded.Code
    "shield" -> Icons.Rounded.Shield
    else -> Icons.Outlined.Workspaces
}

@Composable
fun VerticalArcRail(
    workspaces: List<WorkspaceEntity>,
    activeWorkspaceKey: String,
    engines: List<BrowserEngineState>,
    primaryBrowserId: BrowserEngineId,
    totalRamMb: Int,
    glassIntensity: Float,
    density: UiDensity,
    isExpandedRail: Boolean,
    onSelectWorkspace: (WorkspaceEntity) -> Unit,
    onSelectBrowser: (BrowserEngineId) -> Unit,
    onOpenHomeHub: () -> Unit,
    onOpenSheet: (ActiveModalSheet, PowerExtrasTab?) -> Unit,
    onOpenVoiceAssistant: () -> Unit,
    onOpenAiDrawer: () -> Unit,
    onOpenCommandPalette: () -> Unit,
    onBurnAndSwitch: () -> Unit,
    modifier: Modifier = Modifier
) {
    val railWidth = if (isExpandedRail) 232.dp else 76.dp
    val verticalGap = if (density == UiDensity.COMPACT) 6.dp else 10.dp

    Surface(
        modifier = modifier
            .width(railWidth)
            .fillMaxHeight()
            .testTag("vertical_arc_rail"),
        color = MaterialTheme.colorScheme.surface.copy(alpha = glassIntensity.coerceAtLeast(0.85f)),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = if (isExpandedRail) 12.dp else 8.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(verticalGap)
        ) {
            // Brand Header + Cmd+K Trigger
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = if (isExpandedRail) Arrangement.SpaceBetween else Arrangement.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.clickable { onOpenCommandPalette() }
                ) {
                    PrismLogo(
                        size = 34.dp,
                        animateGlow = true
                    )
                    if (isExpandedRail) {
                        Column {
                            Text(
                                text = "Prism",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "${totalRamMb} MB total",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
                if (isExpandedRail) {
                    IconButton(
                        onClick = onOpenCommandPalette,
                        modifier = Modifier
                            .size(40.dp)
                            .testTag("rail_command_palette_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = "Open Command Palette",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outline)

            RailActionButton(
                icon = Icons.Rounded.Home,
                label = "Home & News",
                expanded = isExpandedRail,
                tint = MaterialTheme.colorScheme.primary,
                tag = "rail_home_hub_button",
                onClick = onOpenHomeHub
            )

            // Spaces Section
            if (isExpandedRail) {
                Text(
                    text = "SPACES",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                workspaces.forEach { ws ->
                    val selected = ws.key == activeWorkspaceKey
                    val bg by animateColorAsState(
                        targetValue = if (selected) {
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)
                        } else {
                            Color.Transparent
                        },
                        animationSpec = tween(220),
                        label = "railSpaceBg_${ws.key}"
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(bg)
                            .clickable { onSelectWorkspace(ws) }
                            .minimumInteractiveComponentSize()
                            .padding(horizontal = if (isExpandedRail) 10.dp else 0.dp, vertical = 8.dp)
                            .testTag("space_item_${ws.key}"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = if (isExpandedRail) Arrangement.spacedBy(10.dp) else Arrangement.Center
                    ) {
                        Icon(
                            imageVector = workspaceIcon(ws.iconKey),
                            contentDescription = ws.name,
                            tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                        if (isExpandedRail) {
                            Text(
                                text = ws.name,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                                color = if (selected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outline)

            // Browser Engines List
            if (isExpandedRail) {
                Text(
                    text = "BROWSER ENGINES",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                engines.forEach { engine ->
                    val isSelected = engine.id == primaryBrowserId
                    val isHibernated = engine.status == EngineStatus.HIBERNATED
                    val itemBg by animateColorAsState(
                        targetValue = if (isSelected) {
                            engine.id.badgeColor.copy(alpha = 0.14f)
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                        },
                        animationSpec = tween(220),
                        label = "railEngineBg_${engine.id.name}"
                    )
                    val itemBorder by animateColorAsState(
                        targetValue = if (isSelected) engine.id.badgeColor.copy(alpha = 0.6f) else Color.Transparent,
                        animationSpec = tween(220),
                        label = "railEngineBorder_${engine.id.name}"
                    )
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onSelectBrowser(engine.id) }
                            .testTag("rail_engine_${engine.id.name.lowercase()}"),
                        color = itemBg,
                        shape = RoundedCornerShape(12.dp),
                        border = if (isSelected) BorderStroke(1.dp, itemBorder) else null
                    ) {
                        if (isExpandedRail) {
                            Column(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    BrowserEngineAvatar(
                                        engineId = engine.id,
                                        size = 26.dp,
                                        isHibernated = isHibernated
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = engine.id.displayName,
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                                            color = if (isHibernated) StatusSlate else MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "${engine.ramMb} MB • ${engine.status.label}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (engine.status == EngineStatus.HARDENED_PRIVACY) StatusCyan else MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1
                                        )
                                    }
                                }
                                TelemetryRamBar(
                                    ramMb = engine.ramMb,
                                    accentColor = engine.id.badgeColor,
                                    isHibernated = isHibernated
                                )
                            }
                        } else {
                            Box(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                BrowserEngineAvatar(
                                    engineId = engine.id,
                                    size = 30.dp,
                                    isHibernated = isHibernated
                                )
                            }
                        }
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outline)

            // Bottom Command Actions
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                RailActionButton(
                    icon = Icons.Rounded.Key,
                    label = "Prism Vault",
                    expanded = isExpandedRail,
                    tint = StatusEmerald,
                    tag = "rail_prism_vault_button",
                    onClick = { onOpenSheet(ActiveModalSheet.PRISM_VAULT, null) }
                )
                RailActionButton(
                    icon = Icons.Rounded.Extension,
                    label = "Prism Forge",
                    expanded = isExpandedRail,
                    tint = MaterialTheme.colorScheme.onSurface,
                    tag = "rail_prism_forge_button",
                    onClick = { onOpenSheet(ActiveModalSheet.PRISM_FORGE, null) }
                )
                RailActionButton(
                    icon = Icons.Rounded.GridView,
                    label = "Tab Matrix",
                    expanded = isExpandedRail,
                    tint = MaterialTheme.colorScheme.onSurface,
                    tag = "rail_tab_matrix_button",
                    onClick = { onOpenSheet(ActiveModalSheet.TAB_MATRIX, null) }
                )
                RailActionButton(
                    icon = Icons.Outlined.Route,
                    label = "Routing Rules",
                    expanded = isExpandedRail,
                    tint = MaterialTheme.colorScheme.onSurface,
                    tag = "rail_routing_rules_button",
                    onClick = { onOpenSheet(ActiveModalSheet.ROUTING_RULES, null) }
                )
                RailActionButton(
                    icon = Icons.Rounded.NoteAlt,
                    label = "Power Extras",
                    expanded = isExpandedRail,
                    tint = MaterialTheme.colorScheme.onSurface,
                    tag = "rail_power_extras_button",
                    onClick = { onOpenSheet(ActiveModalSheet.POWER_EXTRAS, PowerExtrasTab.CLIPBOARD) }
                )
                RailActionButton(
                    icon = Icons.Outlined.Palette,
                    label = "Settings & Studio",
                    expanded = isExpandedRail,
                    tint = MaterialTheme.colorScheme.onSurface,
                    tag = "rail_layout_studio_button",
                    onClick = { onOpenSheet(ActiveModalSheet.LAYOUT_STUDIO, null) }
                )
                RailActionButton(
                    icon = Icons.Rounded.Mic,
                    label = "Voice Assistant",
                    expanded = isExpandedRail,
                    tint = StatusCyan,
                    tag = "rail_voice_assistant_button",
                    onClick = onOpenVoiceAssistant
                )
                RailActionButton(
                    icon = Icons.Rounded.AutoAwesome,
                    label = "Gemini Co-Pilot",
                    expanded = isExpandedRail,
                    tint = MaterialTheme.colorScheme.primary,
                    tag = "rail_ai_copilot_button",
                    onClick = onOpenAiDrawer
                )
                RailActionButton(
                    icon = Icons.Rounded.LocalFireDepartment,
                    label = "Burn & Switch",
                    expanded = isExpandedRail,
                    tint = StatusCrimson,
                    tag = "rail_burn_switch_button",
                    onClick = onBurnAndSwitch
                )
            }
        }
    }
}

@Composable
private fun RailActionButton(
    icon: ImageVector,
    label: String,
    expanded: Boolean,
    tint: Color,
    tag: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .minimumInteractiveComponentSize()
            .padding(horizontal = if (expanded) 10.dp else 0.dp, vertical = 6.dp)
            .testTag(tag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = if (expanded) Arrangement.spacedBy(10.dp) else Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = tint,
            modifier = Modifier.size(18.dp)
        )
        if (expanded) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = tint,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun TopMinimalBar(
    workspaces: List<WorkspaceEntity>,
    activeWorkspaceKey: String,
    engines: List<BrowserEngineState>,
    primaryBrowserId: BrowserEngineId,
    glassIntensity: Float,
    onSelectWorkspace: (WorkspaceEntity) -> Unit,
    onSelectBrowser: (BrowserEngineId) -> Unit,
    onOpenHomeHub: () -> Unit,
    onOpenSheet: (ActiveModalSheet, PowerExtrasTab?) -> Unit,
    onOpenVoiceAssistant: () -> Unit,
    onOpenAiDrawer: () -> Unit,
    onOpenCommandPalette: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("top_minimal_bar"),
        color = MaterialTheme.colorScheme.surface.copy(alpha = glassIntensity.coerceAtLeast(0.84f)),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { onOpenHomeHub() }
                        .padding(end = 8.dp)
                ) {
                    PrismLogo(size = 28.dp, animateGlow = false)
                    Text(
                        text = "Prism",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    workspaces.forEach { ws ->
                        val selected = ws.key == activeWorkspaceKey
                        val spaceBg by animateColorAsState(
                            targetValue = if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surfaceVariant,
                            animationSpec = tween(200),
                            label = "topSpaceBg_${ws.key}"
                        )
                        val spaceBorder by animateColorAsState(
                            targetValue = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                            animationSpec = tween(200),
                            label = "topSpaceBorder_${ws.key}"
                        )
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .clickable { onSelectWorkspace(ws) }
                                .testTag("topbar_space_${ws.key}"),
                            color = spaceBg,
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(1.dp, spaceBorder)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = workspaceIcon(ws.iconKey),
                                    contentDescription = ws.name,
                                    tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = ws.name,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    IconButton(onClick = onOpenCommandPalette, modifier = Modifier.size(40.dp)) {
                        Icon(Icons.Rounded.Search, contentDescription = "Command Palette", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    IconButton(onClick = { onOpenSheet(ActiveModalSheet.PRISM_VAULT, null) }, modifier = Modifier.size(40.dp)) {
                        Icon(Icons.Rounded.Key, contentDescription = "Prism Vault", tint = StatusEmerald)
                    }
                    IconButton(onClick = onOpenVoiceAssistant, modifier = Modifier.size(40.dp)) {
                        Icon(Icons.Rounded.Mic, contentDescription = "Voice Assistant", tint = StatusCyan)
                    }
                    IconButton(onClick = { onOpenSheet(ActiveModalSheet.TAB_MATRIX, null) }, modifier = Modifier.size(40.dp)) {
                        Icon(Icons.Rounded.GridView, contentDescription = "Tab Matrix", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    IconButton(onClick = { onOpenSheet(ActiveModalSheet.LAYOUT_STUDIO, null) }, modifier = Modifier.size(40.dp)) {
                        Icon(Icons.Rounded.Palette, contentDescription = "Layout Studio", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    IconButton(onClick = onOpenAiDrawer, modifier = Modifier.size(40.dp)) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = "Gemini Co-Pilot", tint = MaterialTheme.colorScheme.primary)
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                engines.forEach { engine ->
                    val selected = engine.id == primaryBrowserId
                    val pillBg by animateColorAsState(
                        targetValue = if (selected) engine.id.badgeColor.copy(alpha = 0.18f) else MaterialTheme.colorScheme.surfaceVariant,
                        animationSpec = tween(200),
                        label = "topEngineBg_${engine.id.name}"
                    )
                    val pillBorder by animateColorAsState(
                        targetValue = if (selected) engine.id.badgeColor else MaterialTheme.colorScheme.outline,
                        animationSpec = tween(200),
                        label = "topEngineBorder_${engine.id.name}"
                    )
                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { onSelectBrowser(engine.id) },
                        color = pillBg,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, pillBorder)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            BrowserEngineAvatar(
                                engineId = engine.id,
                                size = 20.dp,
                                isHibernated = engine.status == EngineStatus.HIBERNATED
                            )
                            Text(
                                text = "${engine.id.shortCode} ${engine.ramMb}M",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun FloatingCommandPaletteOverlay(
    tabs: List<BrowserTabEntity>,
    engines: List<BrowserEngineState>,
    workspaces: List<WorkspaceEntity>,
    onDismiss: () -> Unit,
    onSubmitUrl: (String) -> Unit,
    onSelectTab: (BrowserTabEntity) -> Unit,
    onSelectBrowser: (BrowserEngineId) -> Unit,
    onSelectWorkspace: (WorkspaceEntity) -> Unit,
    onHibernateInactive: () -> Unit,
    onBurnAndSwitch: () -> Unit,
    onToggleIncognitoMode: () -> Unit,
    onToggleReaderMode: () -> Unit,
    onOpenVoiceAssistant: () -> Unit,
    onOpenOfflineGame: () -> Unit,
    onOpenSheet: (ActiveModalSheet) -> Unit,
    onOpenAiDrawer: () -> Unit
) {
    var query by remember { mutableStateOf("") }
    var paletteVisible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { paletteVisible = true }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.65f))
                .clickable(onClick = onDismiss)
                .padding(horizontal = 16.dp, vertical = 40.dp),
            contentAlignment = Alignment.TopCenter
        ) {
            AnimatedVisibility(
                visible = paletteVisible,
                enter = fadeIn(tween(220)) + scaleIn(
                    initialScale = 0.96f,
                    animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy)
                ),
                exit = fadeOut(tween(150))
            ) {
            Surface(
                modifier = Modifier
                    .widthIn(max = 620.dp)
                    .fillMaxWidth()
                    .heightIn(max = 560.dp)
                    .clickable(enabled = false) {}
                    .testTag("floating_command_palette"),
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)),
                tonalElevation = 12.dp
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = query,
                            onValueChange = { query = it },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("command_palette_input"),
                            placeholder = { Text("Type URL, tab title, browser, or command...") },
                            leadingIcon = {
                                Icon(Icons.Rounded.Search, contentDescription = "Search commands")
                            },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Go),
                            keyboardActions = KeyboardActions(
                                onGo = {
                                    if (query.isNotBlank()) onSubmitUrl(query)
                                }
                            ),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = MaterialTheme.colorScheme.primary,
                                unfocusedBorderColor = MaterialTheme.colorScheme.outline
                            )
                        )
                        IconButton(onClick = onDismiss, modifier = Modifier.minimumInteractiveComponentSize()) {
                            Icon(Icons.Rounded.Close, contentDescription = "Close Command Palette")
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    val filteredTabs = remember(query, tabs) {
                        if (query.isBlank()) tabs.take(5)
                        else tabs.filter {
                            it.title.contains(query, ignoreCase = true) ||
                                it.url.contains(query, ignoreCase = true) ||
                                it.browserId.contains(query, ignoreCase = true)
                        }
                    }

                    LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        if (query.isNotBlank()) {
                            item {
                                PaletteRow(
                                    icon = Icons.Rounded.Public,
                                    title = "Route \"$query\" via Smart Rules",
                                    subtitle = "Open or search in matching browser engine",
                                    accent = MaterialTheme.colorScheme.primary,
                                    onClick = { onSubmitUrl(query) }
                                )
                            }
                        }

                        item {
                            Text(
                                text = "QUICK COMMANDS",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(top = 4.dp, bottom = 2.dp)
                            )
                        }
                        item {
                            PaletteRow(
                                icon = Icons.Rounded.LocalFireDepartment,
                                title = "Burn & Switch to Hardened Shield",
                                subtitle = "Strip UTM params, purge trackers & isolate session",
                                accent = StatusCrimson,
                                onClick = {
                                    onDismiss()
                                    onBurnAndSwitch()
                                }
                            )
                        }
                        item {
                            PaletteRow(
                                icon = Icons.Rounded.Bedtime,
                                title = "Hibernate Inactive Browsers",
                                subtitle = "Reclaim simulated RAM across idle engines",
                                accent = StatusEmerald,
                                onClick = {
                                    onDismiss()
                                    onHibernateInactive()
                                }
                            )
                        }
                        item {
                            PaletteRow(
                                icon = Icons.Rounded.AutoAwesome,
                                title = "Open Gemini AI Co-Pilot",
                                subtitle = "Synthesize open tabs, route intent, or build macro",
                                accent = MaterialTheme.colorScheme.primary,
                                onClick = {
                                    onDismiss()
                                    onOpenAiDrawer()
                                }
                            )
                        }
                        item {
                            PaletteRow(
                                icon = Icons.Rounded.Key,
                                title = "Open Prism Vault (Keystore)",
                                subtitle = "Unlock & autofill encrypted site credentials",
                                accent = StatusEmerald,
                                onClick = {
                                    onDismiss()
                                    onOpenSheet(ActiveModalSheet.PRISM_VAULT)
                                }
                            )
                        }
                        item {
                            PaletteRow(
                                icon = Icons.Rounded.Mic,
                                title = "Prism Voice Assistant",
                                subtitle = "Speak a question for spoken reply + action card",
                                accent = StatusCyan,
                                onClick = {
                                    onDismiss()
                                    onOpenVoiceAssistant()
                                }
                            )
                        }
                        item {
                            PaletteRow(
                                icon = Icons.Rounded.SportsEsports,
                                title = "Play Prism Runner (Offline Endless Game)",
                                subtitle = "Infinite arcade runner playable without internet",
                                accent = StatusCyan,
                                onClick = {
                                    onDismiss()
                                    onOpenOfflineGame()
                                }
                            )
                        }
                        item {
                            PaletteRow(
                                icon = Icons.Rounded.AutoStories,
                                title = "Toggle Warm Sepia Reader Mode",
                                subtitle = "Clean editorial view stripping ads & clutter",
                                accent = MaterialTheme.colorScheme.primary,
                                onClick = {
                                    onDismiss()
                                    onToggleReaderMode()
                                }
                            )
                        }
                        item {
                            PaletteRow(
                                icon = Icons.Rounded.VisibilityOff,
                                title = "Toggle Ephemeral Incognito Mode",
                                subtitle = "Auto-switch Guest Mode & purge cookies on exit",
                                accent = StatusCyan,
                                onClick = {
                                    onDismiss()
                                    onToggleIncognitoMode()
                                }
                            )
                        }
                        item {
                            PaletteRow(
                                icon = Icons.Rounded.Extension,
                                title = "Browse Prism Forge Extensions",
                                subtitle = "Community scripts verified by 7-day AI gate",
                                accent = MaterialTheme.colorScheme.primary,
                                onClick = {
                                    onDismiss()
                                    onOpenSheet(ActiveModalSheet.PRISM_FORGE)
                                }
                            )
                        }
                        item {
                            PaletteRow(
                                icon = Icons.Rounded.AltRoute,
                                title = "Smart URL Routing Rules",
                                subtitle = "Edit wildcard domain auto-routing policies",
                                accent = StatusCyan,
                                onClick = {
                                    onDismiss()
                                    onOpenSheet(ActiveModalSheet.ROUTING_RULES)
                                }
                            )
                        }

                        if (filteredTabs.isNotEmpty()) {
                            item {
                                Text(
                                    text = "OPEN CROSS-BROWSER TABS",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(top = 8.dp, bottom = 2.dp)
                                )
                            }
                            items(filteredTabs, key = { it.id }) { tab ->
                                val engine = BrowserEngineId.entries.find { it.name == tab.browserId } ?: BrowserEngineId.CHROME
                                PaletteRow(
                                    icon = Icons.Rounded.Public,
                                    title = tab.title,
                                    subtitle = "${engine.displayName} • ${tab.domain}",
                                    accent = engine.badgeColor,
                                    onClick = { onSelectTab(tab) }
                                )
                            }
                        }

                        item {
                            Text(
                                text = "SWITCH ENGINE",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(top = 8.dp, bottom = 2.dp)
                            )
                        }
                        items(engines, key = { it.id.name }) { engine ->
                            PaletteRow(
                                icon = Icons.Rounded.Public,
                                title = "Switch to ${engine.id.displayName}",
                                subtitle = "${engine.ramMb} MB RAM • ${engine.status.label}",
                                accent = engine.id.badgeColor,
                                onClick = {
                                    onDismiss()
                                    onSelectBrowser(engine.id)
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
private fun PaletteRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    accent: Color,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(MaterialTheme.colorScheme.surface)
            .clickable(onClick = onClick)
            .minimumInteractiveComponentSize()
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(accent.copy(alpha = 0.16f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = title, tint = accent, modifier = Modifier.size(16.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
