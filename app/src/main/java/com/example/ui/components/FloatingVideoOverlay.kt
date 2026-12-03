package com.example.ui.components

import android.annotation.SuppressLint
import android.view.ViewGroup
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.OpenInFull
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PictureInPictureAlt
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.ZoomOutMap
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.model.FloatingVideoState
import kotlin.math.roundToInt

@Composable
fun FloatingVideoOverlay(
    state: FloatingVideoState,
    isInSystemPip: Boolean,
    onUpdateBounds: (Float, Float, Float, Float) -> Unit,
    onTogglePlayPause: () -> Unit,
    onEnterSystemPip: () -> Unit,
    onReturnToTab: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val density = LocalDensity.current

    AnimatedVisibility(
        visible = state.isVisible && state.url.isNotBlank(),
        enter = fadeIn(),
        exit = fadeOut(),
        modifier = modifier
    ) {
        val floatingWebView = remember(state.url) {
            @SuppressLint("SetJavaScriptEnabled")
            WebView(context).apply {
                settings.javaScriptEnabled = true
                settings.domStorageEnabled = true
                settings.mediaPlaybackRequiresUserGesture = false
                settings.loadWithOverviewMode = true
                settings.useWideViewPort = true
                webViewClient = WebViewClient()
                webChromeClient = WebChromeClient()
                loadUrl(state.url)
            }
        }

        LaunchedEffect(state.isPaused) {
            val js = if (state.isPaused) {
                "document.querySelectorAll('video,audio').forEach(function(m){ try{ m.pause(); }catch(e){} });"
            } else {
                "document.querySelectorAll('video,audio').forEach(function(m){ try{ m.play(); }catch(e){} });"
            }
            runCatching { floatingWebView.evaluateJavascript(js, null) }
        }

        DisposableEffect(floatingWebView) {
            onDispose {
                runCatching {
                    (floatingWebView.parent as? ViewGroup)?.removeView(floatingWebView)
                    floatingWebView.stopLoading()
                    floatingWebView.destroy()
                }
            }
        }

        if (isInSystemPip) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black)
            ) {
                AndroidView(
                    modifier = Modifier.fillMaxSize(),
                    factory = {
                        (floatingWebView.parent as? ViewGroup)?.removeView(floatingWebView)
                        floatingWebView
                    }
                )
            }
        } else {
            var posX by remember(state.url) { mutableFloatStateOf(state.offsetX) }
            var posY by remember(state.url) { mutableFloatStateOf(state.offsetY) }
            var wDp by remember(state.url) { mutableFloatStateOf(state.widthDp) }
            var hDp by remember(state.url) { mutableFloatStateOf(state.heightDp) }

            Box(modifier = Modifier.fillMaxSize()) {
                Surface(
                    modifier = Modifier
                        .offset { IntOffset(posX.roundToInt(), posY.roundToInt()) }
                        .width(wDp.dp)
                        .height(hDp.dp)
                        .testTag("floating_video_player"),
                    shape = RoundedCornerShape(18.dp),
                    color = Color.Black,
                    border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary),
                    tonalElevation = 12.dp
                ) {
                    Column(modifier = Modifier.fillMaxSize()) {
                        // Drag Handle Header
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0xFF141824))
                                .pointerInput(Unit) {
                                    detectDragGestures(
                                        onDrag = { change, drag ->
                                            change.consume()
                                            posX = (posX + drag.x).coerceAtLeast(0f)
                                            posY = (posY + drag.y).coerceAtLeast(0f)
                                        },
                                        onDragEnd = { onUpdateBounds(posX, posY, wDp, hDp) }
                                    )
                                }
                                .padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = state.title.ifBlank { "Floating Player" },
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                IconButton(
                                    onClick = onTogglePlayPause,
                                    modifier = Modifier.size(28.dp)
                                ) {
                                    Icon(
                                        imageVector = if (state.isPaused) Icons.Rounded.PlayArrow else Icons.Rounded.Pause,
                                        contentDescription = if (state.isPaused) "Play" else "Pause",
                                        tint = Color.White,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                                IconButton(
                                    onClick = onEnterSystemPip,
                                    modifier = Modifier.size(28.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.PictureInPictureAlt,
                                        contentDescription = "System PiP",
                                        tint = Color.White,
                                        modifier = Modifier.size(15.dp)
                                    )
                                }
                                IconButton(
                                    onClick = onReturnToTab,
                                    modifier = Modifier.size(28.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.OpenInFull,
                                        contentDescription = "Return to tab",
                                        tint = Color.White,
                                        modifier = Modifier.size(15.dp)
                                    )
                                }
                                IconButton(
                                    onClick = onClose,
                                    modifier = Modifier
                                        .size(28.dp)
                                        .testTag("close_floating_video_btn")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = "Close floating video",
                                        tint = Color.White,
                                        modifier = Modifier.size(15.dp)
                                    )
                                }
                            }
                        }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                        ) {
                            AndroidView(
                                modifier = Modifier.fillMaxSize(),
                                factory = {
                                    (floatingWebView.parent as? ViewGroup)?.removeView(floatingWebView)
                                    floatingWebView
                                }
                            )

                            // Bottom-Right Resize Grip
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .padding(4.dp)
                                    .size(26.dp)
                                    .clip(CircleShape)
                                    .background(Color.Black.copy(alpha = 0.65f))
                                    .pointerInput(Unit) {
                                        detectDragGestures(
                                            onDrag = { change, drag ->
                                                change.consume()
                                                val dxDp = drag.x / density.density
                                                val dyDp = drag.y / density.density
                                                wDp = (wDp + dxDp).coerceIn(190f, 360f)
                                                hDp = (hDp + dyDp).coerceIn(120f, 260f)
                                            },
                                            onDragEnd = { onUpdateBounds(posX, posY, wDp, hDp) }
                                        )
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.ZoomOutMap,
                                    contentDescription = "Resize player",
                                    tint = Color.White,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
