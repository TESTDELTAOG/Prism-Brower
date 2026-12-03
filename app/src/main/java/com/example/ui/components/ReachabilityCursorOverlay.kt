package com.example.ui.components

import android.os.SystemClock
import android.view.MotionEvent
import android.view.View
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Mouse
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.model.ReachabilityCursorState
import com.example.ui.theme.StatusCyan
import kotlin.math.roundToInt

@Composable
fun ReachabilityCursorOverlay(
    state: ReachabilityCursorState,
    onMoveDelta: (Float, Float) -> Unit,
    onToggleScrollMode: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    val rootView = LocalView.current.rootView
    val density = LocalDensity.current

    AnimatedVisibility(
        visible = state.isEnabled,
        enter = fadeIn(),
        exit = fadeOut(),
        modifier = modifier.fillMaxSize()
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val containerWidthPx = with(density) { maxWidth.toPx().coerceAtLeast(1f) }
            val containerHeightPx = with(density) { maxHeight.toPx().coerceAtLeast(1f) }
            val cursorX = state.normalizedX * containerWidthPx
            val cursorY = state.normalizedY * containerHeightPx
            val pointerRadiusPx = with(density) { 14.dp.toPx() }

            // Floating Reachability Cursor Pointer
            Box(
                modifier = Modifier
                    .offset {
                        IntOffset(
                            (cursorX - pointerRadiusPx).roundToInt(),
                            (cursorY - pointerRadiusPx).roundToInt()
                        )
                    }
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(
                        if (state.scrollMode) StatusCyan.copy(alpha = 0.25f)
                        else MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)
                    )
                    .border(
                        width = 2.dp,
                        color = if (state.scrollMode) StatusCyan else MaterialTheme.colorScheme.primary,
                        shape = CircleShape
                    )
                    .testTag("reachability_cursor_pointer"),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(Color.White)
                )
            }

            // Bottom Thumb Trackpad Dock
            Surface(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(horizontal = 24.dp, vertical = 140.dp)
                    .width(260.dp)
                    .testTag("reachability_trackpad_pad"),
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                border = BorderStroke(1.5.dp, if (state.scrollMode) StatusCyan else MaterialTheme.colorScheme.primary),
                tonalElevation = 10.dp
            ) {
                Column(
                    modifier = Modifier.padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Mouse,
                                contentDescription = "Reachability Cursor",
                                tint = StatusCyan,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "One-Hand Cursor",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        IconButton(
                            onClick = onClose,
                            modifier = Modifier
                                .size(32.dp)
                                .testTag("close_reachability_btn")
                        ) {
                            Icon(Icons.Rounded.Close, contentDescription = "Exit Reachability", modifier = Modifier.size(16.dp))
                        }
                    }

                    // Interactive Trackpad Surface
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(104.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(14.dp))
                            .pointerInput(containerWidthPx, containerHeightPx, state.scrollMode, state.normalizedX, state.normalizedY) {
                                detectDragGestures { change, dragAmount ->
                                    change.consume()
                                    if (state.scrollMode) {
                                        dispatchSyntheticScroll(
                                            rootView = rootView,
                                            screenX = cursorX,
                                            screenY = cursorY,
                                            deltaY = dragAmount.y * 1.4f
                                        )
                                    } else {
                                        onMoveDelta(
                                            dragAmount.x / containerWidthPx,
                                            dragAmount.y / containerHeightPx
                                        )
                                    }
                                }
                            }
                            .pointerInput(cursorX, cursorY) {
                                detectTapGestures(
                                    onTap = {
                                        dispatchSyntheticTap(rootView, cursorX, cursorY)
                                    }
                                )
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = if (state.scrollMode) Icons.Rounded.SwapVert else Icons.Rounded.TouchApp,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = if (state.scrollMode) "Drag to scroll page • Tap to click"
                                else "Slide thumb to aim • Tap pad to click",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = !state.scrollMode,
                            onClick = { if (state.scrollMode) onToggleScrollMode() },
                            label = { Text("Aim + Click", style = MaterialTheme.typography.labelSmall) },
                            modifier = Modifier.weight(1f)
                        )
                        FilterChip(
                            selected = state.scrollMode,
                            onClick = { if (!state.scrollMode) onToggleScrollMode() },
                            label = { Text("Scroll", style = MaterialTheme.typography.labelSmall) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

private fun dispatchSyntheticTap(rootView: View, x: Float, y: Float) {
    val downTime = SystemClock.uptimeMillis()
    val loc = IntArray(2)
    rootView.getLocationOnScreen(loc)
    val targetX = x.coerceIn(1f, (rootView.width - 1).coerceAtLeast(1).toFloat())
    val targetY = y.coerceIn(1f, (rootView.height - 1).coerceAtLeast(1).toFloat())
    val downEvent = MotionEvent.obtain(downTime, downTime, MotionEvent.ACTION_DOWN, targetX, targetY, 0)
    val upEvent = MotionEvent.obtain(downTime, downTime + 45L, MotionEvent.ACTION_UP, targetX, targetY, 0)
    rootView.dispatchTouchEvent(downEvent)
    rootView.dispatchTouchEvent(upEvent)
    downEvent.recycle()
    upEvent.recycle()
}

private fun dispatchSyntheticScroll(rootView: View, screenX: Float, screenY: Float, deltaY: Float) {
    val now = SystemClock.uptimeMillis()
    val x = screenX.coerceIn(1f, (rootView.width - 1).coerceAtLeast(1).toFloat())
    val yStart = screenY.coerceIn(1f, (rootView.height - 1).coerceAtLeast(1).toFloat())
    val yEnd = (yStart + deltaY).coerceIn(1f, (rootView.height - 1).coerceAtLeast(1).toFloat())
    val down = MotionEvent.obtain(now, now, MotionEvent.ACTION_DOWN, x, yStart, 0)
    val move = MotionEvent.obtain(now, now + 16L, MotionEvent.ACTION_MOVE, x, yEnd, 0)
    val up = MotionEvent.obtain(now, now + 32L, MotionEvent.ACTION_UP, x, yEnd, 0)
    rootView.dispatchTouchEvent(down)
    rootView.dispatchTouchEvent(move)
    rootView.dispatchTouchEvent(up)
    down.recycle()
    move.recycle()
    up.recycle()
}
