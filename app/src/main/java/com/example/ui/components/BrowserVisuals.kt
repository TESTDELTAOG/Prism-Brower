package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.model.BrowserEngineId
import com.example.model.EngineStatus
import com.example.model.HandoffToastEvent
import com.example.ui.theme.StatusCrimson
import com.example.ui.theme.StatusCyan
import com.example.ui.theme.StatusEmerald
import com.example.ui.theme.StatusSlate

@Composable
fun GlassPanel(
    modifier: Modifier = Modifier,
    glassIntensity: Float = 0.78f,
    isHighlighted: Boolean = false,
    accentColor: Color = MaterialTheme.colorScheme.primary,
    cornerRadius: Dp = 16.dp,
    content: @Composable () -> Unit
) {
    val surfaceColor = MaterialTheme.colorScheme.surface.copy(alpha = glassIntensity)
    val borderColor = if (isHighlighted) {
        accentColor.copy(alpha = 0.65f)
    } else {
        MaterialTheme.colorScheme.outline
    }

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(cornerRadius),
        color = surfaceColor,
        border = BorderStroke(if (isHighlighted) 1.25.dp else 1.dp, borderColor),
        tonalElevation = 2.dp
    ) {
        content()
    }
}

@Composable
fun BrowserEngineAvatar(
    engineId: BrowserEngineId,
    size: Dp = 32.dp,
    isHibernated: Boolean = false
) {
    val containerBg = when (engineId) {
        BrowserEngineId.CHROME -> Color(0xFF1A2438)
        BrowserEngineId.EDGE -> Color(0xFF0E2538)
        BrowserEngineId.BRAVE -> Color(0xFF2B1718)
        BrowserEngineId.FIREFOX -> Color(0xFF25183C)
        BrowserEngineId.ARC -> Color(0xFF211738)
        BrowserEngineId.SAFARI -> Color(0xFF10243C)
    }

    Box(
        modifier = Modifier
            .size(size)
            .alpha(if (isHibernated) 0.58f else 1f)
            .clip(RoundedCornerShape(size * 0.30f))
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        containerBg,
                        engineId.badgeColor.copy(alpha = 0.22f)
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(size * 0.74f)) {
            val w = this.size.width
            val h = this.size.height
            val center = Offset(w / 2f, h / 2f)
            val radius = minOf(w, h) * 0.44f
            val ringDiameter = radius * 1.66f
            val ringTopLeft = Offset(center.x - ringDiameter / 2f, center.y - ringDiameter / 2f)

            when (engineId) {
                BrowserEngineId.CHROME -> {
                    // Blink Core: faceted sapphire-blue hexagonal prism crystal
                    val hex = Path().apply {
                        moveTo(center.x, center.y - radius * 0.90f)
                        lineTo(center.x + radius * 0.78f, center.y - radius * 0.45f)
                        lineTo(center.x + radius * 0.78f, center.y + radius * 0.45f)
                        lineTo(center.x, center.y + radius * 0.90f)
                        lineTo(center.x - radius * 0.78f, center.y + radius * 0.45f)
                        lineTo(center.x - radius * 0.78f, center.y - radius * 0.45f)
                        close()
                    }
                    drawPath(
                        path = hex,
                        brush = Brush.linearGradient(
                            colors = listOf(Color(0xFF60A5FA), Color(0xFF2563EB))
                        )
                    )
                    drawCircle(
                        color = Color.White.copy(alpha = 0.90f),
                        radius = radius * 0.34f,
                        center = center,
                        style = Stroke(width = w * 0.11f)
                    )
                    drawCircle(color = Color(0xFFBAE6FD), radius = radius * 0.15f, center = center)
                }

                BrowserEngineId.EDGE -> {
                    // Work Sandbox: isometric nested cyan-emerald dual square grid
                    val outerSize = radius * 1.48f
                    drawRoundRect(
                        brush = Brush.linearGradient(
                            colors = listOf(Color(0xFF2DD4BF), Color(0xFF0284C7))
                        ),
                        topLeft = Offset(center.x - outerSize / 2f, center.y - outerSize / 2f),
                        size = Size(outerSize, outerSize),
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(w * 0.16f, w * 0.16f),
                        style = Stroke(width = w * 0.14f)
                    )
                    val innerSize = radius * 0.68f
                    drawRoundRect(
                        color = Color(0xFF5EEAD4),
                        topLeft = Offset(center.x - innerSize / 2f, center.y - innerSize / 2f),
                        size = Size(innerSize, innerSize),
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(w * 0.08f, w * 0.08f)
                    )
                }

                BrowserEngineId.BRAVE -> {
                    // Hardened Shield: sleek abstract inverted prism chevron visor
                    val chevron = Path().apply {
                        moveTo(center.x - radius * 0.84f, center.y - radius * 0.56f)
                        lineTo(center.x, center.y - radius * 0.88f)
                        lineTo(center.x + radius * 0.84f, center.y - radius * 0.56f)
                        lineTo(center.x, center.y + radius * 0.92f)
                        close()
                    }
                    drawPath(
                        path = chevron,
                        brush = Brush.verticalGradient(
                            colors = listOf(Color(0xFFFB7185), Color(0xFFEA580C))
                        )
                    )
                    val coreLine = Path().apply {
                        moveTo(center.x - radius * 0.42f, center.y - radius * 0.20f)
                        lineTo(center.x, center.y + radius * 0.36f)
                        lineTo(center.x + radius * 0.42f, center.y - radius * 0.20f)
                    }
                    drawPath(
                        path = coreLine,
                        color = Color.White,
                        style = Stroke(width = w * 0.13f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                    )
                }

                BrowserEngineId.FIREFOX -> {
                    // Gecko Container: coral-violet dual orbital rings around a glowing core
                    drawArc(
                        brush = Brush.sweepGradient(
                            colors = listOf(Color(0xFFFF7849), Color(0xFFA855F7), Color(0xFFFF7849))
                        ),
                        startAngle = -35f,
                        sweepAngle = 260f,
                        useCenter = false,
                        topLeft = ringTopLeft,
                        size = Size(ringDiameter, ringDiameter),
                        style = Stroke(width = w * 0.15f, cap = StrokeCap.Round)
                    )
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color(0xFFFDE047), Color(0xFFF97316))
                        ),
                        radius = radius * 0.34f,
                        center = center
                    )
                }

                BrowserEngineId.ARC -> {
                    // Spatial Studio: stacked modular iridescent workspace planes
                    val planeW = radius * 1.56f
                    val planeH = radius * 0.44f
                    drawRoundRect(
                        brush = Brush.horizontalGradient(
                            colors = listOf(Color(0xFF8B5CF6), Color(0xFFEC4899))
                        ),
                        topLeft = Offset(center.x - planeW / 2f, center.y - radius * 0.72f),
                        size = Size(planeW, planeH),
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(planeH / 2f, planeH / 2f)
                    )
                    drawRoundRect(
                        brush = Brush.horizontalGradient(
                            colors = listOf(Color(0xFF38BDF8), Color(0xFFA78BFA))
                        ),
                        topLeft = Offset(center.x - planeW * 0.42f, center.y - radius * 0.12f),
                        size = Size(planeW * 0.84f, planeH),
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(planeH / 2f, planeH / 2f)
                    )
                    drawRoundRect(
                        color = Color(0xFFF472B6),
                        topLeft = Offset(center.x - planeW * 0.28f, center.y + radius * 0.46f),
                        size = Size(planeW * 0.56f, planeH * 0.85f),
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(planeH / 2f, planeH / 2f)
                    )
                }

                BrowserEngineId.SAFARI -> {
                    // WebKit Relay: luminous sky-cobalt four-point relay star inside a prism halo
                    drawCircle(
                        brush = Brush.linearGradient(
                            colors = listOf(Color(0xFF38BDF8), Color(0xFF2563EB))
                        ),
                        radius = radius * 0.86f,
                        center = center,
                        style = Stroke(width = w * 0.13f)
                    )
                    val star = Path().apply {
                        moveTo(center.x, center.y - radius * 0.62f)
                        lineTo(center.x + radius * 0.18f, center.y - radius * 0.18f)
                        lineTo(center.x + radius * 0.62f, center.y)
                        lineTo(center.x + radius * 0.18f, center.y + radius * 0.18f)
                        lineTo(center.x, center.y + radius * 0.62f)
                        lineTo(center.x - radius * 0.18f, center.y + radius * 0.18f)
                        lineTo(center.x - radius * 0.62f, center.y)
                        lineTo(center.x - radius * 0.18f, center.y - radius * 0.18f)
                        close()
                    }
                    drawPath(path = star, color = Color(0xFF7DD3FC))
                }
            }
        }
    }
}

@Composable
fun EngineStatusChip(
    status: EngineStatus,
    modifier: Modifier = Modifier
) {
    val (color, label) = when (status) {
        EngineStatus.ACTIVE -> StatusEmerald to "Active"
        EngineStatus.HIBERNATED -> StatusSlate to "Hibernated"
        EngineStatus.HARDENED_PRIVACY -> StatusCyan to "Hardened"
    }

    Row(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(color.copy(alpha = 0.14f))
            .padding(horizontal = 8.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = color,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
fun TelemetryRamBar(
    ramMb: Int,
    maxRamMb: Int = 600,
    accentColor: Color,
    isHibernated: Boolean,
    modifier: Modifier = Modifier
) {
    val progress by animateFloatAsState(
        targetValue = (ramMb.toFloat() / maxRamMb.toFloat()).coerceIn(0.05f, 1f),
        animationSpec = spring(stiffness = 300f),
        label = "ramProgress"
    )
    val barColor = if (isHibernated) StatusSlate else accentColor

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(4.dp)
            .clip(RoundedCornerShape(50))
            .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.10f))
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(progress)
                .fillMaxHeight()
                .clip(RoundedCornerShape(50))
                .background(barColor)
        )
    }
}

@Composable
fun HandoffToastBanner(
    event: HandoffToastEvent?,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = event != null,
        enter = slideInVertically { -it } + fadeIn(),
        exit = slideOutVertically { -it } + fadeOut(),
        modifier = modifier
    ) {
        event?.let { toast ->
            val accent = if (toast.isPrivacyBurn) StatusCrimson else MaterialTheme.colorScheme.primary
            Surface(
                modifier = Modifier
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .testTag("handoff_toast_banner"),
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.96f),
                border = BorderStroke(1.dp, accent.copy(alpha = 0.55f)),
                tonalElevation = 8.dp
            ) {
                Row(
                    modifier = Modifier
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(accent.copy(alpha = 0.18f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (toast.isPrivacyBurn) Icons.Rounded.LocalFireDepartment else Icons.Rounded.AutoAwesome,
                            contentDescription = toast.title,
                            tint = accent,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = toast.title,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = toast.subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .size(36.dp)
                            .testTag("dismiss_toast_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Dismiss notification",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun PrivacyShieldBadge(
    trackersBlocked: Int,
    cookiesCount: Int,
    isHardened: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val badgeColor = if (isHardened) StatusCyan else StatusEmerald
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(badgeColor.copy(alpha = 0.13f))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 6.dp)
            .testTag("privacy_shield_badge"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Icon(
            imageVector = Icons.Rounded.Security,
            contentDescription = "Privacy shield status",
            tint = badgeColor,
            modifier = Modifier.size(15.dp)
        )
        Text(
            text = if (isHardened) "Tor Shield • $trackersBlocked blocked" else "$trackersBlocked blocked • $cookiesCount cookies",
            style = MaterialTheme.typography.labelMedium,
            color = badgeColor,
            maxLines = 1
        )
    }
}
