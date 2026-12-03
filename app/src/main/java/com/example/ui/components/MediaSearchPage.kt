package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Collections
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.model.AiUiState
import com.example.model.MediaFilter
import com.example.model.MediaResultItem
import com.example.model.SearchEngineProvider
import com.example.ui.theme.PrismAmethyst
import com.example.ui.theme.AccentIndigo
import com.example.ui.theme.StatusAmber
import com.example.ui.theme.StatusCyan
import com.example.ui.theme.StatusEmerald

@Composable
fun MediaSearchPage(
    query: String,
    filter: MediaFilter,
    strictSafetyMode: Boolean,
    searchEngine: SearchEngineProvider,
    resultsState: AiUiState<List<MediaResultItem>>,
    hasCustomBackdrop: Boolean = false,
    onQueryChange: (String) -> Unit,
    onSelectFilter: (MediaFilter) -> Unit,
    onSearch: () -> Unit,
    onOpenMediaResult: (MediaResultItem) -> Unit,
    onOpenMediaEngineSearch: () -> Unit,
    onOpenSafetySettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val primaryBackdropText = if (hasCustomBackdrop) Color(0xFFF8FAFC) else MaterialTheme.colorScheme.onBackground
    val secondaryBackdropText = if (hasCustomBackdrop) Color(0xFFCBD5E1) else MaterialTheme.colorScheme.onSurfaceVariant
    val quickPrompts = listOf(
        "4K Nature Landscapes",
        "Orbital Rocket Launch",
        "Material Design UI",
        "Deep Ocean Coral Reef"
    )

    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 165.dp),
        modifier = modifier
            .fillMaxSize()
            .testTag("media_search_grid"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(span = { GridItemSpan(maxLineSpan) }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 780.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Media Search",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = primaryBackdropText
                        )
                        Text(
                            text = "Explore curated images & videos inside Prism",
                            style = MaterialTheme.typography.bodySmall,
                            color = secondaryBackdropText
                        )
                    }
                    val safetyBg by animateColorAsState(
                        targetValue = if (strictSafetyMode) StatusEmerald.copy(alpha = 0.14f) else StatusAmber.copy(alpha = 0.16f),
                        animationSpec = tween(220),
                        label = "mediaSafetyBg"
                    )
                    val safetyBorder by animateColorAsState(
                        targetValue = if (strictSafetyMode) StatusEmerald.copy(alpha = 0.45f) else StatusAmber.copy(alpha = 0.45f),
                        animationSpec = tween(220),
                        label = "mediaSafetyBorder"
                    )
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = safetyBg,
                        border = BorderStroke(1.dp, safetyBorder),
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .clickable(onClick = onOpenSafetySettings)
                            .testTag("media_safety_badge")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = if (strictSafetyMode) Icons.Rounded.Shield else Icons.Rounded.Settings,
                                contentDescription = "Safety Filter status",
                                tint = if (strictSafetyMode) StatusEmerald else StatusAmber,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = if (strictSafetyMode) "Strict SafeSearch" else "Safety Off",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (strictSafetyMode) StatusEmerald else StatusAmber
                            )
                        }
                    }
                }

                // Pill Media Search Bar
                OutlinedTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("media_search_input"),
                    singleLine = true,
                    shape = RoundedCornerShape(50),
                    placeholder = {
                        Text(
                            text = "Search safe images & videos (e.g. Webb telescope)...",
                            style = MaterialTheme.typography.bodyMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = "Search images and videos",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    },
                    trailingIcon = {
                        IconButton(
                            onClick = onSearch,
                            modifier = Modifier
                                .padding(end = 6.dp)
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary)
                                .testTag("media_search_go_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = "Search Media",
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    },
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { onSearch() }),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface
                    )
                )

                // Media Filter Chips + Open Live Engine Search
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    MediaFilter.entries.forEach { candidate ->
                        val icon = when (candidate) {
                            MediaFilter.ALL -> Icons.Rounded.Collections
                            MediaFilter.IMAGES -> Icons.Rounded.Image
                            MediaFilter.VIDEOS -> Icons.Rounded.Videocam
                        }
                        FilterChip(
                            selected = filter == candidate,
                            onClick = { onSelectFilter(candidate) },
                            leadingIcon = {
                                Icon(icon, contentDescription = candidate.label, modifier = Modifier.size(15.dp))
                            },
                            label = { Text(candidate.label, fontWeight = FontWeight.SemiBold) },
                            modifier = Modifier.testTag("media_filter_${candidate.name.lowercase()}")
                        )
                    }

                    OutlinedButton(
                        onClick = onOpenMediaEngineSearch,
                        shape = RoundedCornerShape(50),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier
                            .height(34.dp)
                            .testTag("media_open_live_engine_button")
                    ) {
                        Icon(Icons.Rounded.Public, contentDescription = "Open in WebView", modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = "Live ${searchEngine.displayName}",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                // Quick Explore Suggestions
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    quickPrompts.forEach { sample ->
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .clickable {
                                    onQueryChange(sample)
                                    onSearch()
                                }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AutoAwesome,
                                    contentDescription = sample,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(12.dp)
                                )
                                Text(
                                    text = sample,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }
        }

        when (resultsState) {
            is AiUiState.Loading -> {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 36.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        CircularProgressIndicator()
                        Text(
                            text = "Scanning & verifying safe images and videos...",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            is AiUiState.Error -> {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.25f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.5f))
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "Media Search Blocked or Unavailable",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.error
                            )
                            Text(
                                text = resultsState.message,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Button(
                                onClick = onOpenSafetySettings,
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                            ) {
                                Text("Review Safety Filter Settings")
                            }
                        }
                    }
                }
            }

            is AiUiState.Success -> {
                val items = resultsState.data
                if (items.isEmpty()) {
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        Text(
                            text = "No matching items for this filter. Try switching to All Media or searching in Live ${searchEngine.displayName}.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(vertical = 24.dp)
                        )
                    }
                } else {
                    items(items, key = { it.id }) { media ->
                        Box(modifier = Modifier.animateItem(fadeInSpec = tween(280), fadeOutSpec = tween(180))) {
                            MediaResultCard(
                                item = media,
                                onClick = { onOpenMediaResult(media) }
                            )
                        }
                    }
                }
            }

            else -> {}
        }
    }
}

@Composable
private fun MediaResultCard(
    item: MediaResultItem,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag("media_card_${item.id}"),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 10f)
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                AccentIndigo.copy(alpha = 0.35f),
                                PrismAmethyst.copy(alpha = 0.25f)
                            )
                        )
                    )
            ) {
                val localDrawableRes = when (item.previewImageUrl) {
                    "local://scenery/nebula" -> R.drawable.img_scenery_nebula
                    "local://scenery/aurora" -> R.drawable.img_scenery_aurora
                    "local://scenery/alpine" -> R.drawable.img_scenery_alpine
                    "local://scenery/coast" -> R.drawable.img_scenery_coast
                    "local://scenery/kyoto" -> R.drawable.img_scenery_kyoto
                    else -> null
                }
                AsyncImage(
                    model = localDrawableRes ?: item.previewImageUrl.ifBlank { R.drawable.img_scenery_aurora },
                    contentDescription = item.title,
                    contentScale = ContentScale.Crop,
                    error = painterResource(R.drawable.img_scenery_aurora),
                    modifier = Modifier.fillMaxSize()
                )

                // Type badge top-left
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color.Black.copy(alpha = 0.68f),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(8.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Icon(
                            imageVector = if (item.isVideo) Icons.Rounded.Videocam else Icons.Rounded.Image,
                            contentDescription = if (item.isVideo) "Video" else "Image",
                            tint = if (item.isVideo) StatusCyan else Color.White,
                            modifier = Modifier.size(12.dp)
                        )
                        Text(
                            text = item.durationOrResolution,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                if (item.isVideo) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.65f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PlayArrow,
                            contentDescription = "Open video in Prism",
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }

            Column(
                modifier = Modifier.padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = item.sourceDomain,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = item.summary,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
