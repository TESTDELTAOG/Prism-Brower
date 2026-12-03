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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.AiUiState
import com.example.model.BrowserEngineId
import com.example.model.ExtensionEffectType
import com.example.model.ExtensionReviewStatus
import com.example.model.ForgeCategory
import com.example.model.ForgeExtension
import com.example.model.InstalledExtensionState
import com.example.model.UserSessionInfo
import com.example.ui.theme.StatusAmber
import com.example.ui.theme.StatusCrimson
import com.example.ui.theme.StatusCyan
import com.example.ui.theme.StatusEmerald

@Composable
fun PrismForgeSheetContent(
    session: UserSessionInfo,
    publicExtensions: List<ForgeExtension>,
    mySubmissions: List<ForgeExtension>,
    installedExtensions: List<InstalledExtensionState>,
    submitState: AiUiState<ForgeExtension>,
    onDismiss: () -> Unit,
    onInstallOrToggle: (ForgeExtension, Boolean) -> Unit,
    onToggleInstalledById: (InstalledExtensionState, Boolean) -> Unit,
    onUninstall: (String) -> Unit,
    onSubmitExtension: (
        name: String,
        summary: String,
        category: ForgeCategory,
        version: String,
        compatibleBrowsers: List<BrowserEngineId>,
        scriptBody: String,
        effectType: ExtensionEffectType
    ) -> Unit,
    onFinalizeReview: (ForgeExtension) -> Unit,
    onOpenAccountPrompt: () -> Unit
) {
    var selectedTabIndex by remember { mutableIntStateOf(0) }
    val tabs = listOf("Explore", "Installed (${installedExtensions.size})", "My Submissions", "Create Extension")

    Column(
        modifier = Modifier.padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Header with uploaded Prism logo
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
                PrismLogo(size = 32.dp, animateGlow = false)
                Column {
                    Text(
                        text = "Prism Forge",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Community Extension Hub • 7-Day AI Safety Gate",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            IconButton(
                onClick = onDismiss,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("close_prism_forge_button")
            ) {
                Icon(Icons.Rounded.Close, contentDescription = "Close Prism Forge")
            }
        }

        TabRow(
            selectedTabIndex = selectedTabIndex,
            containerColor = Color.Transparent
        ) {
            tabs.forEachIndexed { idx, label ->
                Tab(
                    selected = selectedTabIndex == idx,
                    onClick = { selectedTabIndex = idx },
                    modifier = Modifier.testTag("forge_tab_$idx"),
                    text = {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                )
            }
        }

        when (selectedTabIndex) {
            0 -> ForgeExploreTab(
                publicExtensions = publicExtensions,
                installedExtensions = installedExtensions,
                onInstallOrToggle = onInstallOrToggle,
                onUninstall = onUninstall,
                modifier = Modifier.weight(1f, fill = false)
            )
            1 -> ForgeInstalledTab(
                installedExtensions = installedExtensions,
                publicExtensions = publicExtensions,
                mySubmissions = mySubmissions,
                onToggleInstalled = onToggleInstalledById,
                onUninstall = onUninstall,
                modifier = Modifier.weight(1f, fill = false)
            )
            2 -> ForgeMySubmissionsTab(
                session = session,
                submissions = mySubmissions,
                onFinalizeReview = onFinalizeReview,
                onCreateClick = { selectedTabIndex = 3 },
                onOpenAccountPrompt = onOpenAccountPrompt,
                modifier = Modifier.weight(1f, fill = false)
            )
            3 -> ForgeCreatorStudioTab(
                session = session,
                submitState = submitState,
                onSubmitExtension = onSubmitExtension,
                onOpenAccountPrompt = onOpenAccountPrompt,
                modifier = Modifier.weight(1f, fill = false)
            )
        }
    }
}

@Composable
private fun ForgeExploreTab(
    publicExtensions: List<ForgeExtension>,
    installedExtensions: List<InstalledExtensionState>,
    onInstallOrToggle: (ForgeExtension, Boolean) -> Unit,
    onUninstall: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedCategory by remember { mutableStateOf(ForgeCategory.ALL) }
    var search by remember { mutableStateOf("") }

    val filtered = remember(publicExtensions, selectedCategory, search) {
        publicExtensions.filter { ext ->
            val catOk = selectedCategory == ForgeCategory.ALL || ext.category == selectedCategory
            val qOk = search.isBlank() ||
                ext.name.contains(search, ignoreCase = true) ||
                ext.summary.contains(search, ignoreCase = true) ||
                ext.creatorName.contains(search, ignoreCase = true)
            catOk && qOk
        }
    }

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        OutlinedTextField(
            value = search,
            onValueChange = { search = it },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("forge_search_input"),
            placeholder = { Text("Search verified extensions in Prism Forge...") },
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = "Search extensions") },
            singleLine = true
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            ForgeCategory.entries.forEach { cat ->
                FilterChip(
                    selected = selectedCategory == cat,
                    onClick = { selectedCategory = cat },
                    label = { Text(cat.label) }
                )
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f, fill = false),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(filtered, key = { it.id }) { ext ->
                val installed = installedExtensions.find { it.extensionId == ext.id }
                ForgeExtensionCard(
                    extension = ext,
                    installedState = installed,
                    onInstall = { onInstallOrToggle(ext, true) },
                    onToggleEnabled = { enabled -> onInstallOrToggle(ext, enabled) },
                    onUninstall = { onUninstall(ext.id) }
                )
            }
        }
    }
}

@Composable
private fun ForgeExtensionCard(
    extension: ForgeExtension,
    installedState: InstalledExtensionState?,
    onInstall: () -> Unit,
    onToggleEnabled: (Boolean) -> Unit,
    onUninstall: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            1.dp,
            if (installedState?.enabled == true) MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
            else MaterialTheme.colorScheme.outline
        )
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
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
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Extension,
                            contentDescription = extension.name,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Column {
                        Text(
                            text = extension.name,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "v${extension.version} • ${extension.creatorName} • ${extension.category.label}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = StatusEmerald.copy(alpha = 0.14f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.VerifiedUser,
                            contentDescription = "AI Verified",
                            tint = StatusEmerald,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = "AI Safe",
                            style = MaterialTheme.typography.labelSmall,
                            color = StatusEmerald
                        )
                    }
                }
            }

            Text(
                text = extension.summary,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            // Compatible Multi-Color Browser Icons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    extension.compatibleBrowsers.forEach { engineId ->
                        BrowserEngineAvatar(engineId = engineId, size = 20.dp)
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "${extension.installCount} installs",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                if (installedState == null) {
                    Button(
                        onClick = onInstall,
                        shape = RoundedCornerShape(50),
                        modifier = Modifier
                            .height(38.dp)
                            .testTag("install_forge_ext_${extension.id}")
                    ) {
                        Text("Install", style = MaterialTheme.typography.labelMedium)
                    }
                } else {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Switch(
                            checked = installedState.enabled,
                            onCheckedChange = onToggleEnabled
                        )
                        IconButton(
                            onClick = onUninstall,
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = "Uninstall extension",
                                tint = StatusCrimson,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ForgeInstalledTab(
    installedExtensions: List<InstalledExtensionState>,
    publicExtensions: List<ForgeExtension>,
    mySubmissions: List<ForgeExtension>,
    onToggleInstalled: (InstalledExtensionState, Boolean) -> Unit,
    onUninstall: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    if (installedExtensions.isEmpty()) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .padding(vertical = 32.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "No extensions installed yet. Browse Explore to enhance your engines.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        return
    }

    LazyColumn(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(installedExtensions, key = { it.extensionId }) { inst ->
            val meta = (publicExtensions + mySubmissions).find { it.id == inst.extensionId }
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Extension,
                        contentDescription = inst.name,
                        tint = if (inst.enabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = inst.name,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = meta?.effectType?.label ?: "Active Extension Script",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            inst.targetBrowsers.forEach { b ->
                                BrowserEngineAvatar(engineId = b, size = 18.dp)
                            }
                        }
                    }
                    Switch(
                        checked = inst.enabled,
                        onCheckedChange = { onToggleInstalled(inst, it) }
                    )
                    IconButton(onClick = { onUninstall(inst.extensionId) }) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = "Remove extension",
                            tint = StatusCrimson
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ForgeMySubmissionsTab(
    session: UserSessionInfo,
    submissions: List<ForgeExtension>,
    onFinalizeReview: (ForgeExtension) -> Unit,
    onCreateClick: () -> Unit,
    onOpenAccountPrompt: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (!session.isSignedIn) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = StatusAmber.copy(alpha = 0.14f),
                border = BorderStroke(1.dp, StatusAmber.copy(alpha = 0.45f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Sign in with Google or Apple to sync your submissions across the 7-day AI verification window.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedButton(onClick = onOpenAccountPrompt) {
                        Text("Sign In")
                    }
                }
            }
        }

        if (submissions.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "You haven't submitted any custom extensions yet.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Button(onClick = onCreateClick) {
                    Text("Create Your First Extension")
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f, fill = false),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(submissions, key = { it.id }) { ext ->
                    val now = System.currentTimeMillis()
                    val remainingMs = (ext.reviewEndsAtMs - now).coerceAtLeast(0L)
                    val remainingDays = remainingMs / (24L * 60L * 60L * 1000L)
                    val remainingHours = (remainingMs % (24L * 60L * 60L * 1000L)) / (60L * 60L * 1000L)
                    val statusColor = when (ext.reviewStatus) {
                        ExtensionReviewStatus.APPROVED -> StatusEmerald
                        ExtensionReviewStatus.PENDING_7_DAY_REVIEW -> StatusAmber
                        ExtensionReviewStatus.REJECTED -> StatusCrimson
                    }

                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, statusColor.copy(alpha = 0.4f))
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${ext.name} v${ext.version}",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = statusColor.copy(alpha = 0.16f)
                                ) {
                                    Text(
                                        text = ext.reviewStatus.label,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = statusColor,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }

                            Text(
                                text = ext.summary,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = when (ext.reviewStatus) {
                                        ExtensionReviewStatus.APPROVED -> Icons.Rounded.CheckCircle
                                        ExtensionReviewStatus.PENDING_7_DAY_REVIEW -> Icons.Rounded.Schedule
                                        ExtensionReviewStatus.REJECTED -> Icons.Rounded.Warning
                                    },
                                    contentDescription = ext.reviewStatus.label,
                                    tint = statusColor,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = when (ext.reviewStatus) {
                                        ExtensionReviewStatus.PENDING_7_DAY_REVIEW ->
                                            if (remainingMs > 0L) {
                                                "Hidden from public • ${remainingDays}d ${remainingHours}h left in 7-day AI review"
                                            } else {
                                                "7-day window elapsed! Ready to publish to Prism Forge."
                                            }
                                        ExtensionReviewStatus.APPROVED -> "Live in Prism Forge Explore"
                                        ExtensionReviewStatus.REJECTED -> ext.aiVerdictReason
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = statusColor
                                )
                            }

                            if (ext.reviewStatus == ExtensionReviewStatus.PENDING_7_DAY_REVIEW && remainingMs <= 0L) {
                                Button(
                                    onClick = { onFinalizeReview(ext) },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("Finalize Public Release")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ForgeCreatorStudioTab(
    session: UserSessionInfo,
    submitState: AiUiState<ForgeExtension>,
    onSubmitExtension: (
        name: String,
        summary: String,
        category: ForgeCategory,
        version: String,
        compatibleBrowsers: List<BrowserEngineId>,
        scriptBody: String,
        effectType: ExtensionEffectType
    ) -> Unit,
    onOpenAccountPrompt: () -> Unit,
    modifier: Modifier = Modifier
) {
    var name by remember { mutableStateOf("") }
    var summary by remember { mutableStateOf("") }
    var version by remember { mutableStateOf("1.0.0") }
    var category by remember { mutableStateOf(ForgeCategory.PRODUCTIVITY) }
    var effectType by remember { mutableStateOf(ExtensionEffectType.ZEN_FOCUS) }
    var scriptBody by remember { mutableStateOf("document.body.style.lineHeight = '1.7';") }
    var selectedBrowsers by remember { mutableStateOf(setOf(BrowserEngineId.CHROME, BrowserEngineId.ARC)) }

    Column(
        modifier = modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f))
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.Shield,
                    contentDescription = "7-Day AI Safety Gate",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = "7-Day AI Verification Gate: Gemini checks every submission for hate speech, racism, harassment, NSFW, or malicious code. Clean extensions remain hidden from public for 7 days while AI audits clear.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }

        if (!session.isSignedIn) {
            OutlinedButton(
                onClick = onOpenAccountPrompt,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Sign in with Google or Apple to Publish Extensions")
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                modifier = Modifier
                    .weight(1f)
                    .testTag("forge_create_name_input"),
                label = { Text("Extension Name") },
                singleLine = true
            )
            OutlinedTextField(
                value = version,
                onValueChange = { version = it },
                modifier = Modifier.width(96.dp),
                label = { Text("Version") },
                singleLine = true
            )
        }

        OutlinedTextField(
            value = summary,
            onValueChange = { summary = it },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("forge_create_summary_input"),
            label = { Text("What does this extension do?") },
            minLines = 2,
            maxLines = 3
        )

        Text("CATEGORY", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            ForgeCategory.entries.filter { it != ForgeCategory.ALL }.forEach { cat ->
                FilterChip(
                    selected = category == cat,
                    onClick = { category = cat },
                    label = { Text(cat.label) }
                )
            }
        }

        Text("RUNTIME EFFECT", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            ExtensionEffectType.entries.forEach { eff ->
                FilterChip(
                    selected = effectType == eff,
                    onClick = { effectType = eff },
                    label = { Text(eff.label) }
                )
            }
        }

        Text("COMPATIBLE BROWSER ENGINES", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            BrowserEngineId.entries.forEach { eng ->
                val active = eng in selectedBrowsers
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (active) eng.badgeColor.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, if (active) eng.badgeColor else MaterialTheme.colorScheme.outline),
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .clickable {
                            selectedBrowsers = if (active && selectedBrowsers.size > 1) {
                                selectedBrowsers - eng
                            } else {
                                selectedBrowsers + eng
                            }
                        }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        BrowserEngineAvatar(engineId = eng, size = 18.dp)
                        Text(
                            text = eng.shortCode,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }

        OutlinedTextField(
            value = scriptBody,
            onValueChange = { scriptBody = it },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("forge_create_script_input"),
            label = { Text("Content Script / CSS Rule") },
            minLines = 3,
            maxLines = 5
        )

        when (submitState) {
            is AiUiState.Error -> {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = StatusCrimson.copy(alpha = 0.15f),
                    border = BorderStroke(1.dp, StatusCrimson.copy(alpha = 0.5f))
                ) {
                    Text(
                        text = submitState.message,
                        style = MaterialTheme.typography.bodySmall,
                        color = StatusCrimson,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
            is AiUiState.Success -> {
                val created = submitState.data
                val isPending = created.reviewStatus == ExtensionReviewStatus.PENDING_7_DAY_REVIEW
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = (if (isPending) StatusEmerald else StatusCrimson).copy(alpha = 0.15f),
                    border = BorderStroke(1.dp, (if (isPending) StatusEmerald else StatusCrimson).copy(alpha = 0.5f))
                ) {
                    Text(
                        text = if (isPending) {
                            "AI Safety Check Passed! \"${created.name}\" entered the 7-day verification queue (hidden from public until cleared). Check My Submissions."
                        } else {
                            "Blocked by AI Safety Gate: ${created.aiVerdictReason}"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = if (isPending) StatusEmerald else StatusCrimson,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
            else -> {}
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outline)

        Button(
            onClick = {
                onSubmitExtension(
                    name,
                    summary,
                    category,
                    version,
                    selectedBrowsers.toList(),
                    scriptBody,
                    effectType
                )
            },
            enabled = submitState !is AiUiState.Loading && name.isNotBlank() && summary.isNotBlank(),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .testTag("submit_forge_extension_button"),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary
            )
        ) {
            if (submitState is AiUiState.Loading) {
                CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = Color.White)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Gemini AI Screening Extension...")
            } else {
                Icon(Icons.Rounded.AutoAwesome, contentDescription = "Submit for 7-day AI review", modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Submit for 7-Day AI Safety Review")
            }
        }
    }
}
