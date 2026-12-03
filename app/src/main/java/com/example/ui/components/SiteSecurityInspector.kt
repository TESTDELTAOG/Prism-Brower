package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.data.local.SiteThemeEntity
import com.example.model.BrowserEngineState
import com.example.model.SitePermissions
import com.example.model.SiteThemePreset
import com.example.ui.theme.StatusAmber
import com.example.ui.theme.StatusCyan
import com.example.ui.theme.StatusEmerald

@Composable
fun SiteSecurityInspectorDialog(
    visible: Boolean,
    engine: BrowserEngineState,
    isHttps: Boolean,
    permissions: SitePermissions,
    activeSiteTheme: SiteThemeEntity? = null,
    onSelectSiteThemePreset: (SiteThemePreset) -> Unit = {},
    onOpenThemeStudio: () -> Unit = {},
    onUpdatePermissions: (SitePermissions) -> Unit,
    onOpenVault: () -> Unit,
    onDismiss: () -> Unit
) {
    if (!visible) return

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier
                .widthIn(max = 460.dp)
                .fillMaxWidth()
                .testTag("site_security_inspector_dialog"),
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surfaceVariant,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = if (isHttps) Icons.Rounded.Lock else Icons.Rounded.Warning,
                            contentDescription = "Connection status",
                            tint = if (isHttps) StatusEmerald else StatusAmber
                        )
                        Column {
                            Text(
                                text = permissions.domain.ifBlank { "prism.browser" },
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = if (isHttps) "TLS Encrypted • ${engine.id.displayName}" else "Unencrypted HTTP • ${engine.id.displayName}",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isHttps) StatusEmerald else StatusAmber
                            )
                        }
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close Site Security Inspector")
                    }
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = StatusCyan.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, StatusCyan.copy(alpha = 0.35f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 9.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Rounded.Shield, contentDescription = "Trackers neutralized", tint = StatusCyan, modifier = Modifier.size(16.dp))
                            Text(
                                text = "${engine.trackersBlocked} trackers blocked",
                                style = MaterialTheme.typography.labelMedium,
                                color = StatusCyan,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            text = "${engine.cookiesCount} cookies",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outline)

                PermissionSwitchRow(
                    icon = Icons.Rounded.Lock,
                    label = "HTTPS-Only Mode",
                    checked = permissions.httpsOnly,
                    onCheckedChange = { onUpdatePermissions(permissions.copy(httpsOnly = it)) }
                )
                PermissionSwitchRow(
                    icon = Icons.Rounded.Code,
                    label = "JavaScript Engine",
                    checked = permissions.jsEnabled,
                    onCheckedChange = { onUpdatePermissions(permissions.copy(jsEnabled = it)) }
                )
                PermissionSwitchRow(
                    icon = Icons.Rounded.CameraAlt,
                    label = "Camera Access",
                    checked = permissions.cameraAllowed,
                    onCheckedChange = { onUpdatePermissions(permissions.copy(cameraAllowed = it)) }
                )
                PermissionSwitchRow(
                    icon = Icons.Rounded.Mic,
                    label = "Microphone Access",
                    checked = permissions.micAllowed,
                    onCheckedChange = { onUpdatePermissions(permissions.copy(micAllowed = it)) }
                )
                PermissionSwitchRow(
                    icon = Icons.Rounded.LocationOn,
                    label = "Location Access",
                    checked = permissions.locationAllowed,
                    onCheckedChange = { onUpdatePermissions(permissions.copy(locationAllowed = it)) }
                )

                HorizontalDivider(color = MaterialTheme.colorScheme.outline)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Rounded.Palette, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                        Text("Per-Site Theme & CSS", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    }
                    TextButton(onClick = {
                        onDismiss()
                        onOpenThemeStudio()
                    }) {
                        Text("Custom CSS")
                    }
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val activePreset = activeSiteTheme?.presetKey ?: SiteThemePreset.NONE.name
                    SiteThemePreset.entries.forEach { preset ->
                        FilterChip(
                            selected = activePreset == preset.name,
                            onClick = { onSelectSiteThemePreset(preset) },
                            label = { Text(preset.label) }
                        )
                    }
                }

                Button(
                    onClick = {
                        onDismiss()
                        onOpenVault()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp)
                        .testTag("inspector_open_vault_button")
                ) {
                    Icon(Icons.Rounded.Key, contentDescription = "Open Prism Vault", modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Open Prism Vault Credentials")
                }
            }
        }
    }
}

@Composable
private fun PermissionSwitchRow(
    icon: ImageVector,
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (checked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
