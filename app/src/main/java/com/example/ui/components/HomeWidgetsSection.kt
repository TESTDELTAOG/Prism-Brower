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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.RssFeed
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.QuickDialEntity
import com.example.data.local.ScratchpadNoteEntity
import com.example.model.HomeWidgetType
import com.example.model.LayoutSettings
import com.example.model.NewsArticle
import com.example.model.WeatherMood
import com.example.ui.theme.AccentIndigo
import com.example.ui.theme.StatusCyan
import com.example.ui.theme.StatusEmerald
import java.util.Calendar
import java.util.Locale

@Composable
fun reactiveHomeBackdropColors(settings: LayoutSettings): List<Color> {
    if (settings.trueOledDarkMode) {
        return listOf(Color.Black, Color.Black, Color.Black)
    }
    if (!settings.timeWeatherReactiveHomeEnabled) {
        return listOf(
            MaterialTheme.colorScheme.background,
            MaterialTheme.colorScheme.background,
            MaterialTheme.colorScheme.surface.copy(alpha = 0.55f)
        )
    }
    val effectiveMood = if (settings.weatherMoodOverride != WeatherMood.AUTO) {
        settings.weatherMoodOverride
    } else {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        when (hour) {
            in 5..8 -> WeatherMood.DAWN
            in 9..16 -> WeatherMood.DAYLIGHT
            in 17..19 -> WeatherMood.SUNSET
            else -> WeatherMood.MIDNIGHT
        }
    }
    return when (effectiveMood) {
        WeatherMood.DAWN -> listOf(Color(0xFF1D132B), Color(0xFF2D1938), Color(0xFF13111C))
        WeatherMood.DAYLIGHT -> listOf(Color(0xFF0E1B2E), Color(0xFF152740), Color(0xFF0B111C))
        WeatherMood.SUNSET -> listOf(Color(0xFF2B121F), Color(0xFF26162E), Color(0xFF120C18))
        WeatherMood.RAIN -> listOf(Color(0xFF0F1824), Color(0xFF172638), Color(0xFF0B0F17))
        WeatherMood.AURORA -> listOf(Color(0xFF0A1D24), Color(0xFF13293D), Color(0xFF1A142D))
        else -> listOf(Color(0xFF0B0A16), Color(0xFF151226), Color(0xFF0A0912))
    }
}

@Composable
fun HomeWidgetsColumn(
    settings: LayoutSettings,
    quickDials: List<QuickDialEntity>,
    scratchpadNotes: List<ScratchpadNoteEntity>,
    newsArticles: List<NewsArticle>,
    pomodoroSecondsLeft: Int,
    pomodoroRunning: Boolean,
    pomodoroIsBreak: Boolean,
    onOpenUrl: (String) -> Unit,
    onAddQuickDial: (String, String, Long) -> Unit,
    onDeleteQuickDial: (Int) -> Unit,
    onSaveScratchpad: (ScratchpadNoteEntity?, String, String) -> Unit,
    onTogglePomodoro: () -> Unit,
    onResetPomodoro: () -> Unit,
    onSwitchPomodoroPhase: () -> Unit,
    onMoveWidget: (Int, Int) -> Unit,
    onOpenArticle: (NewsArticle) -> Unit,
    modifier: Modifier = Modifier
) {
    val activeOrder = settings.homeWidgetOrder.filter { it in settings.enabledHomeWidgets }
    if (activeOrder.isEmpty()) return

    var showAddDialDialog by remember { mutableStateOf(false) }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        activeOrder.forEachIndexed { _, widgetType ->
            val rawIndex = settings.homeWidgetOrder.indexOf(widgetType)
            when (widgetType) {
                HomeWidgetType.QUICK_DIAL -> {
                    WidgetCardFrame(
                        title = "QUICK DIALS",
                        canMoveUp = rawIndex > 0,
                        canMoveDown = rawIndex < settings.homeWidgetOrder.lastIndex,
                        onMoveUp = { onMoveWidget(rawIndex, -1) },
                        onMoveDown = { onMoveWidget(rawIndex, 1) },
                        trailingAction = {
                            TextButton(onClick = { showAddDialDialog = true }) {
                                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                Text("Add")
                            }
                        }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            quickDials.forEach { dial ->
                                Box {
                                    Surface(
                                        shape = RoundedCornerShape(16.dp),
                                        color = Color(dial.accentHex).copy(alpha = 0.14f),
                                        border = BorderStroke(1.dp, Color(dial.accentHex).copy(alpha = 0.45f)),
                                        modifier = Modifier
                                            .width(96.dp)
                                            .clip(RoundedCornerShape(16.dp))
                                            .clickable { onOpenUrl(dial.url) }
                                            .testTag("quick_dial_${dial.id}")
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(10.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(34.dp)
                                                    .clip(CircleShape)
                                                    .background(Color(dial.accentHex)),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = dial.title.take(1).uppercase(),
                                                    style = MaterialTheme.typography.titleSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Color.White
                                                )
                                            }
                                            Text(
                                                text = dial.title,
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.SemiBold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                    IconButton(
                                        onClick = { onDeleteQuickDial(dial.id) },
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .size(22.dp)
                                    ) {
                                        Icon(
                                            Icons.Rounded.Close,
                                            contentDescription = "Remove dial",
                                            modifier = Modifier.size(12.dp),
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                HomeWidgetType.POMODORO -> {
                    val mins = pomodoroSecondsLeft / 60
                    val secs = pomodoroSecondsLeft % 60
                    val formatted = String.format(Locale.US, "%02d:%02d", mins, secs)
                    WidgetCardFrame(
                        title = if (pomodoroIsBreak) "POMODORO • BREAK" else "POMODORO • FOCUS",
                        canMoveUp = rawIndex > 0,
                        canMoveDown = rawIndex < settings.homeWidgetOrder.lastIndex,
                        onMoveUp = { onMoveWidget(rawIndex, -1) },
                        onMoveDown = { onMoveWidget(rawIndex, 1) },
                        trailingAction = {
                            TextButton(onClick = onSwitchPomodoroPhase) {
                                Text(if (pomodoroIsBreak) "Focus" else "Break")
                            }
                        }
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    Icons.Rounded.Timer,
                                    contentDescription = null,
                                    tint = if (pomodoroIsBreak) StatusEmerald else StatusCyan
                                )
                                Text(
                                    text = formatted,
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(onClick = onResetPomodoro) {
                                    Icon(Icons.Rounded.Refresh, contentDescription = "Reset", modifier = Modifier.size(16.dp))
                                }
                                Button(
                                    onClick = onTogglePomodoro,
                                    modifier = Modifier.testTag("widget_pomodoro_toggle")
                                ) {
                                    Icon(
                                        if (pomodoroRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(if (pomodoroRunning) " Pause" else " Start")
                                }
                            }
                        }
                    }
                }

                HomeWidgetType.SCRATCHPAD -> {
                    val existing = scratchpadNotes.firstOrNull()
                    var draft by remember(existing?.id, existing?.markdownContent) {
                        mutableStateOf(existing?.markdownContent ?: "")
                    }
                    WidgetCardFrame(
                        title = "MINI SCRATCHPAD",
                        canMoveUp = rawIndex > 0,
                        canMoveDown = rawIndex < settings.homeWidgetOrder.lastIndex,
                        onMoveUp = { onMoveWidget(rawIndex, -1) },
                        onMoveDown = { onMoveWidget(rawIndex, 1) },
                        trailingAction = {
                            TextButton(onClick = {
                                onSaveScratchpad(existing, existing?.title ?: "Quick Start Note", draft)
                            }) {
                                Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(15.dp))
                                Text(" Save")
                            }
                        }
                    ) {
                        OutlinedTextField(
                            value = draft,
                            onValueChange = { draft = it },
                            placeholder = { Text("Jot quick links, todos, or thoughts...") },
                            minLines = 2,
                            maxLines = 4,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("widget_scratchpad_input")
                        )
                    }
                }

                HomeWidgetType.RSS_FEED -> {
                    WidgetCardFrame(
                        title = "RSS & LIVE HEADLINES",
                        canMoveUp = rawIndex > 0,
                        canMoveDown = rawIndex < settings.homeWidgetOrder.lastIndex,
                        onMoveUp = { onMoveWidget(rawIndex, -1) },
                        onMoveDown = { onMoveWidget(rawIndex, 1) }
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            newsArticles.take(3).forEach { article ->
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable { onOpenArticle(article) }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(Icons.Rounded.RssFeed, contentDescription = null, tint = AccentIndigo, modifier = Modifier.size(16.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = article.headline,
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.SemiBold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = "${article.sourceName} • ${article.publishedLabel}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddDialDialog) {
        var titleInput by remember { mutableStateOf("") }
        var urlInput by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAddDialDialog = false },
            title = { Text("Add Quick Dial Shortcut") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = titleInput,
                        onValueChange = { titleInput = it },
                        label = { Text("Name") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = urlInput,
                        onValueChange = { urlInput = it },
                        label = { Text("URL (e.g. wikipedia.org)") },
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (urlInput.isNotBlank()) {
                            onAddQuickDial(titleInput, urlInput, 0xFF6366F1)
                            showAddDialDialog = false
                        }
                    }
                ) { Text("Add") }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun WidgetCardFrame(
    title: String,
    canMoveUp: Boolean,
    canMoveDown: Boolean,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    trailingAction: @Composable () -> Unit = {},
    content: @Composable () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.86f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    trailingAction()
                    IconButton(onClick = onMoveUp, enabled = canMoveUp, modifier = Modifier.size(28.dp)) {
                        Icon(Icons.Rounded.ArrowUpward, contentDescription = "Move up", modifier = Modifier.size(15.dp))
                    }
                    IconButton(onClick = onMoveDown, enabled = canMoveDown, modifier = Modifier.size(28.dp)) {
                        Icon(Icons.Rounded.ArrowDownward, contentDescription = "Move down", modifier = Modifier.size(15.dp))
                    }
                }
            }
            content()
        }
    }
}
