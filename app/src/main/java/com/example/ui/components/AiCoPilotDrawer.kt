package com.example.ui.components

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.AltRoute
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CompareArrows
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.local.BrowserTabEntity
import com.example.model.AiToolTab
import com.example.model.AiUiState
import com.example.model.ChatMessage
import com.example.model.IntentRouterResult
import com.example.model.MacroPlanResult
import com.example.model.SynthesizerResult
import com.example.ui.theme.StatusCrimson
import com.example.ui.theme.StatusCyan
import com.example.ui.theme.StatusEmerald

@Composable
fun AiCoPilotDrawer(
    activeTab: AiToolTab,
    tabs: List<BrowserTabEntity>,
    synthesizerState: AiUiState<SynthesizerResult>,
    intentRouterState: AiUiState<IntentRouterResult>,
    macroBuilderState: AiUiState<MacroPlanResult>,
    chatMessages: List<ChatMessage>,
    chatStreamState: AiUiState<Unit>,
    pendingImageUri: Uri?,
    useSearchGrounding: Boolean,
    useMapsGrounding: Boolean,
    useHighThinking: Boolean,
    glassIntensity: Float,
    onSelectTab: (AiToolTab) -> Unit,
    onClose: () -> Unit,
    onRunSynthesizer: () -> Unit,
    onRunIntentRouter: (String) -> Unit,
    onApplyIntentRoute: (IntentRouterResult) -> Unit,
    onRunMacroBuilder: (String) -> Unit,
    onExecuteMacroPlan: (MacroPlanResult) -> Unit,
    onSelectImageUri: (Uri?) -> Unit,
    onToggleSearchGrounding: () -> Unit,
    onToggleMapsGrounding: () -> Unit,
    onToggleHighThinking: () -> Unit,
    onSendChatMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxHeight()
            .testTag("ai_copilot_drawer"),
        color = MaterialTheme.colorScheme.surface.copy(alpha = glassIntensity.coerceAtLeast(0.88f)),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        tonalElevation = 8.dp
    ) {
        Column(modifier = Modifier.fillMaxHeight()) {
            // Drawer Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = "Gemini AI Co-Pilot",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "Gemini Co-Pilot",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Cross-browser intelligence",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                IconButton(
                    onClick = onClose,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("close_ai_drawer_button")
                ) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close AI Co-Pilot")
                }
            }

            TabRow(
                selectedTabIndex = activeTab.ordinal,
                containerColor = Color.Transparent
            ) {
                AiToolTab.entries.forEach { tab ->
                    Tab(
                        selected = activeTab == tab,
                        onClick = { onSelectTab(tab) },
                        text = {
                            Text(
                                text = tab.label,
                                style = MaterialTheme.typography.labelSmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    )
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outline)

            when (activeTab) {
                AiToolTab.SYNTHESIZER -> SynthesizerTabContent(
                    tabs = tabs,
                    state = synthesizerState,
                    onRun = onRunSynthesizer,
                    modifier = Modifier.weight(1f)
                )
                AiToolTab.ROUTER -> IntentRouterTabContent(
                    state = intentRouterState,
                    onRun = onRunIntentRouter,
                    onApply = onApplyIntentRoute,
                    modifier = Modifier.weight(1f)
                )
                AiToolTab.MACRO -> MacroBuilderTabContent(
                    state = macroBuilderState,
                    onRun = onRunMacroBuilder,
                    onExecute = onExecuteMacroPlan,
                    modifier = Modifier.weight(1f)
                )
                AiToolTab.CHAT -> CoPilotChatTabContent(
                    messages = chatMessages,
                    streamState = chatStreamState,
                    pendingImageUri = pendingImageUri,
                    useSearchGrounding = useSearchGrounding,
                    useMapsGrounding = useMapsGrounding,
                    useHighThinking = useHighThinking,
                    onSelectImageUri = onSelectImageUri,
                    onToggleSearch = onToggleSearchGrounding,
                    onToggleMaps = onToggleMapsGrounding,
                    onToggleThinking = onToggleHighThinking,
                    onSend = onSendChatMessage,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun SynthesizerTabContent(
    tabs: List<BrowserTabEntity>,
    state: AiUiState<SynthesizerResult>,
    onRun: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .padding(14.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Reads open tabs across distinct engines (${tabs.map { it.browserId }.distinct().size} browsers, ${tabs.size} tabs) and builds a unified comparison & verdict.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Button(
            onClick = onRun,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("run_synthesizer_button")
        ) {
            Icon(Icons.Rounded.CompareArrows, contentDescription = "Synthesize tabs", modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("Synthesize All Open Tabs")
        }

        when (state) {
            AiUiState.Idle -> {
                AiHintCard("Tap above to merge open tab contexts across all Prism engines into one verdict table.")
            }
            AiUiState.Loading, is AiUiState.Streaming -> {
                AiLoadingCard("Gemini is synthesizing cross-browser tabs...")
            }
            is AiUiState.Error -> {
                AiErrorCard(message = state.message, onRetry = onRun)
            }
            is AiUiState.Success -> {
                val res = state.data
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f))
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(res.headline, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                        Text(res.verdict, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                    }
                }
                res.comparisons.forEach { row ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(row.aspect, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                                Text(row.browserSource, style = MaterialTheme.typography.labelSmall, color = StatusCyan)
                            }
                            Text(row.sourceSummary, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun IntentRouterTabContent(
    state: AiUiState<IntentRouterResult>,
    onRun: (String) -> Unit,
    onApply: (IntentRouterResult) -> Unit,
    modifier: Modifier = Modifier
) {
    var intentInput by remember { mutableStateOf("Check my bank balance privately or research corporate cloud invoices") }

    Column(
        modifier = modifier
            .padding(14.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        OutlinedTextField(
            value = intentInput,
            onValueChange = { intentInput = it },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("intent_router_input"),
            label = { Text("URL or task intent") },
            minLines = 2
        )

        Button(
            onClick = { onRun(intentInput) },
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("run_intent_router_button")
        ) {
            Icon(Icons.Rounded.AltRoute, contentDescription = "Analyze intent", modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("Recommend Best Engine")
        }

        when (state) {
            AiUiState.Idle -> AiHintCard("Gemini evaluates privacy posture, SSO logins, and live browser RAM before routing.")
            AiUiState.Loading, is AiUiState.Streaming -> AiLoadingCard("Evaluating engine telemetry & privacy...")
            is AiUiState.Error -> AiErrorCard(message = state.message, onRetry = { onRun(intentInput) })
            is AiUiState.Success -> {
                val r = state.data
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = r.recommendedBrowser.badgeColor.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, r.recommendedBrowser.badgeColor.copy(alpha = 0.5f))
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            BrowserEngineAvatar(r.recommendedBrowser, size = 32.dp)
                            Column(modifier = Modifier.weight(1f)) {
                                Text(r.recommendedBrowser.displayName, style = MaterialTheme.typography.titleSmall)
                                Text(
                                    text = "${r.confidencePercent}% confidence" + if (r.suggestedPrivateMode) " • Tor Private" else "",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = StatusCyan
                                )
                            }
                        }
                        Text(r.reason, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                        Button(
                            onClick = { onApply(r) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("apply_intent_route_button")
                        ) {
                            Text("Apply Route Now")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MacroBuilderTabContent(
    state: AiUiState<MacroPlanResult>,
    onRun: (String) -> Unit,
    onExecute: (MacroPlanResult) -> Unit,
    modifier: Modifier = Modifier
) {
    var macroPrompt by remember { mutableStateOf("Start my morning research routine") }

    Column(
        modifier = modifier
            .padding(14.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        OutlinedTextField(
            value = macroPrompt,
            onValueChange = { macroPrompt = it },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("macro_builder_input"),
            label = { Text("Describe multi-browser workflow") },
            minLines = 2
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            listOf(
                "Start my morning research routine",
                "Launch Dev QA across Gecko, Spatial & WebKit",
                "Private finance check in Hardened Shield"
            ).forEach { preset ->
                FilterChip(
                    selected = macroPrompt == preset,
                    onClick = { macroPrompt = preset },
                    label = { Text(preset, maxLines = 1) }
                )
            }
        }

        Button(
            onClick = { onRun(macroPrompt) },
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("build_macro_button")
        ) {
            Icon(Icons.Rounded.RocketLaunch, contentDescription = "Build macro", modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("Generate Macro Sequence")
        }

        when (state) {
            AiUiState.Idle -> AiHintCard("Describe any routine to build and execute a multi-browser tab launch sequence.")
            AiUiState.Loading, is AiUiState.Streaming -> AiLoadingCard("Composing multi-browser macro...")
            is AiUiState.Error -> AiErrorCard(message = state.message, onRetry = { onRun(macroPrompt) })
            is AiUiState.Success -> {
                val plan = state.data
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(plan.macroName, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                        Text(plan.summary, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        plan.steps.forEachIndexed { idx, step ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(MaterialTheme.colorScheme.surfaceVariant)
                                    .padding(8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                BrowserEngineAvatar(step.browserId, size = 24.dp)
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${idx + 1}. ${step.title}",
                                        style = MaterialTheme.typography.labelMedium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${step.workspaceName} • ${step.browserId.shortCode} • ${step.url}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                        Button(
                            onClick = { onExecute(plan) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("execute_macro_button")
                        ) {
                            Icon(Icons.Rounded.PlayArrow, contentDescription = "Execute macro", modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Execute Macro (${plan.steps.size} tabs)")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CoPilotChatTabContent(
    messages: List<ChatMessage>,
    streamState: AiUiState<Unit>,
    pendingImageUri: Uri?,
    useSearchGrounding: Boolean,
    useMapsGrounding: Boolean,
    useHighThinking: Boolean,
    onSelectImageUri: (Uri?) -> Unit,
    onToggleSearch: () -> Unit,
    onToggleMaps: () -> Unit,
    onToggleThinking: () -> Unit,
    onSend: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var input by remember { mutableStateOf("") }
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) onSelectImageUri(uri)
    }

    Column(modifier = modifier.padding(12.dp)) {
        // Grounding & Deep Thinking Toggles
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            FilterChip(
                selected = useSearchGrounding,
                onClick = onToggleSearch,
                leadingIcon = { Icon(Icons.Rounded.Public, contentDescription = "Google Search grounding", modifier = Modifier.size(14.dp)) },
                label = { Text("Search", style = MaterialTheme.typography.labelSmall) }
            )
            FilterChip(
                selected = useMapsGrounding,
                onClick = onToggleMaps,
                leadingIcon = { Icon(Icons.Rounded.Map, contentDescription = "Google Maps grounding", modifier = Modifier.size(14.dp)) },
                label = { Text("Maps", style = MaterialTheme.typography.labelSmall) }
            )
            FilterChip(
                selected = useHighThinking,
                onClick = onToggleThinking,
                leadingIcon = { Icon(Icons.Rounded.Psychology, contentDescription = "Deep Thinking mode", modifier = Modifier.size(14.dp)) },
                label = { Text("Deep Think", style = MaterialTheme.typography.labelSmall) }
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(messages, key = { it.id }) { msg ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (msg.isUser) MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)
                    else MaterialTheme.colorScheme.surfaceVariant,
                    border = BorderStroke(
                        1.dp,
                        if (msg.isUser) MaterialTheme.colorScheme.primary.copy(alpha = 0.45f) else MaterialTheme.colorScheme.outline
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = if (msg.isUser) "You" else "Prism Gemini",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (msg.isUser) MaterialTheme.colorScheme.primary else StatusCyan,
                                fontWeight = FontWeight.Bold
                            )
                            if (msg.usedHighThinking) {
                                Text("HIGH THINK", style = MaterialTheme.typography.labelSmall, color = StatusEmerald)
                            }
                        }

                        if (!msg.imageUriString.isNullOrBlank()) {
                            AsyncImage(
                                model = Uri.parse(msg.imageUriString),
                                contentDescription = "Attached screenshot for analysis",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(120.dp)
                                    .clip(RoundedCornerShape(10.dp))
                            )
                        }

                        Text(
                            text = msg.text,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        if (msg.groundingSources.isNotEmpty()) {
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = "Grounded Sources:",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = StatusEmerald
                                )
                                msg.groundingSources.take(3).forEach { src ->
                                    Text(
                                        text = "• $src",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (streamState is AiUiState.Loading) {
                item { AiLoadingCard("Gemini is thinking...") }
            } else if (streamState is AiUiState.Error) {
                item {
                    AiErrorCard(
                        message = streamState.message,
                        onRetry = {
                            val lastUser = messages.lastOrNull { it.isUser }?.text
                            if (!lastUser.isNullOrBlank()) onSend(lastUser)
                        }
                    )
                }
            }
        }

        if (pendingImageUri != null) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .padding(6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AsyncImage(
                    model = pendingImageUri,
                    contentDescription = "Pending photo attachment",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(8.dp))
                )
                Text(
                    text = "Screenshot attached for Gemini Vision",
                    style = MaterialTheme.typography.labelSmall,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = { onSelectImageUri(null) }, modifier = Modifier.size(32.dp)) {
                    Icon(Icons.Rounded.Close, contentDescription = "Remove image", modifier = Modifier.size(16.dp))
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            IconButton(
                onClick = {
                    photoPickerLauncher.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                },
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .testTag("pick_image_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.AddPhotoAlternate,
                    contentDescription = "Upload screenshot or photo via Android Photo Picker",
                    tint = MaterialTheme.colorScheme.onSurface
                )
            }

            OutlinedTextField(
                value = input,
                onValueChange = { input = it },
                modifier = Modifier
                    .weight(1f)
                    .testTag("chat_prompt_input"),
                placeholder = { Text("Ask across tabs, Search, Maps, or photo...", style = MaterialTheme.typography.bodySmall) },
                maxLines = 3
            )

            IconButton(
                onClick = {
                    if (input.isNotBlank() || pendingImageUri != null) {
                        onSend(input)
                        input = ""
                    }
                },
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary)
                    .testTag("send_chat_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.Send,
                    contentDescription = "Send prompt to Gemini",
                    tint = Color.White
                )
            }
        }
    }
}

@Composable
private fun AiHintCard(text: String) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(12.dp)
        )
    }
}

@Composable
private fun AiLoadingCard(label: String) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
            Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
        }
    }
}

@Composable
private fun AiErrorCard(message: String, onRetry: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = StatusCrimson.copy(alpha = 0.14f),
        border = BorderStroke(1.dp, StatusCrimson.copy(alpha = 0.5f))
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Rounded.ErrorOutline, contentDescription = "AI Error", tint = StatusCrimson, modifier = Modifier.size(18.dp))
                Text("Gemini Request Error", style = MaterialTheme.typography.titleSmall, color = StatusCrimson)
            }
            Text(message, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
            OutlinedButton(onClick = onRetry) {
                Text("Retry")
            }
        }
    }
}
