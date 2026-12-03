package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.ui.theme.PrismAmethyst
import com.example.ui.theme.StatusAmber
import com.example.ui.theme.StatusCrimson
import com.example.ui.theme.StatusCyan
import com.example.ui.theme.StatusEmerald
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private enum class RunnerPhase {
    READY,
    RUNNING,
    PAUSED,
    GAME_OVER
}

private enum class ObstacleKind {
    OBSIDIAN_SPIRE,
    TWIN_SPIRE,
    FIREWALL_DRONE
}

private data class RunnerObstacle(
    val id: Int,
    var xNorm: Float,
    val widthNorm: Float,
    val heightNorm: Float,
    val yOffsetFromGroundNorm: Float,
    val kind: ObstacleKind
)

private data class RunnerOrb(
    val id: Int,
    var xNorm: Float,
    val yAboveGroundNorm: Float,
    var collected: Boolean = false
)

private data class RunnerParticle(
    var xNorm: Float,
    var yNorm: Float,
    var vx: Float,
    var vy: Float,
    var life: Float,
    val color: Color
)

private data class RunnerStar(
    var xNorm: Float,
    val yNorm: Float,
    val speedFactor: Float,
    val radiusPx: Float,
    val alpha: Float
)

@Composable
fun OfflinePrismGameOverlay(
    visible: Boolean,
    isOnline: Boolean,
    highScore: Int,
    onSubmitScore: (Int) -> Unit,
    onRetryConnection: () -> Unit,
    onClose: () -> Unit
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(260)) + scaleIn(
            initialScale = 0.94f,
            animationSpec = spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessMediumLow)
        ),
        exit = fadeOut(tween(200)) + scaleOut(targetScale = 0.96f)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.78f))
                .clickable(onClick = onClose)
                .padding(14.dp),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                modifier = Modifier
                    .widthIn(max = 760.dp)
                    .fillMaxWidth()
                    .height(560.dp)
                    .clickable(enabled = false) {}
                    .testTag("offline_prism_game_overlay"),
                shape = RoundedCornerShape(24.dp),
                color = Color(0xFF0A0D18),
                border = BorderStroke(1.dp, StatusCyan.copy(alpha = 0.4f)),
                tonalElevation = 16.dp
            ) {
                OfflinePrismGamePanel(
                    isOnline = isOnline,
                    highScore = highScore,
                    errorReason = if (isOnline) "Arcade Practice Mode • Endless Runner" else "No internet connection detected",
                    showCloseButton = true,
                    onSubmitScore = onSubmitScore,
                    onRetryConnection = onRetryConnection,
                    onClose = onClose,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}

@Composable
fun OfflinePrismGamePanel(
    isOnline: Boolean,
    highScore: Int,
    errorReason: String? = null,
    showCloseButton: Boolean = false,
    onSubmitScore: (Int) -> Unit,
    onRetryConnection: () -> Unit,
    onClose: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    var phase by remember { mutableStateOf(RunnerPhase.READY) }
    var score by remember { mutableIntStateOf(0) }
    var bonusScore by remember { mutableIntStateOf(0) }
    var distancePoints by remember { mutableFloatStateOf(0f) }
    var sessionBest by remember(highScore) { mutableIntStateOf(highScore) }

    // Normalized physics coordinates (0f..1f across canvas width/height)
    var playerY by remember { mutableFloatStateOf(0f) } // height above ground (0 = on ground, >0 = airborne)
    var playerVy by remember { mutableFloatStateOf(0f) }
    var jumpsUsed by remember { mutableIntStateOf(0) }
    var worldScroll by remember { mutableFloatStateOf(0f) }
    var spawnCooldown by remember { mutableFloatStateOf(0.85f) }
    var orbCooldown by remember { mutableFloatStateOf(1.2f) }
    var nextEntityId by remember { mutableIntStateOf(1) }
    var trailTick by remember { mutableFloatStateOf(0f) }

    val obstacles = remember { mutableStateListOf<RunnerObstacle>() }
    val orbs = remember { mutableStateListOf<RunnerOrb>() }
    val particles = remember { mutableStateListOf<RunnerParticle>() }
    val trailPoints = remember { mutableStateListOf<Pair<Float, Float>>() }
    val stars = remember {
        mutableStateListOf<RunnerStar>().apply {
            repeat(34) {
                add(
                    RunnerStar(
                        xNorm = Random.nextFloat(),
                        yNorm = Random.nextFloat() * 0.74f,
                        speedFactor = 0.08f + Random.nextFloat() * 0.25f,
                        radiusPx = 1.6f + Random.nextFloat() * 2.4f,
                        alpha = 0.25f + Random.nextFloat() * 0.65f
                    )
                )
            }
        }
    }

    val biomeIndex = (score / 500) % 4
    val targetAccent = when (biomeIndex) {
        0 -> StatusCyan
        1 -> PrismAmethyst
        2 -> StatusEmerald
        else -> StatusAmber
    }
    val biomeAccent by animateColorAsState(
        targetValue = targetAccent,
        animationSpec = tween(durationMillis = 900),
        label = "biomeAccent"
    )
    val targetSkyBottom = when (biomeIndex) {
        0 -> Color(0xFF111834)
        1 -> Color(0xFF1E1136)
        2 -> Color(0xFF0C2426)
        else -> Color(0xFF281915)
    }
    val skyBottom by animateColorAsState(
        targetValue = targetSkyBottom,
        animationSpec = tween(durationMillis = 900),
        label = "skyBottom"
    )

    val speedMultiplier = 1f + (score / 900f).coerceAtMost(2.2f)

    fun spawnBurst(xNorm: Float, yGroundHeightNorm: Float, color: Color, count: Int) {
        repeat(count) {
            val angle = Random.nextFloat() * (2f * PI.toFloat())
            val speed = 0.14f + Random.nextFloat() * 0.32f
            particles.add(
                RunnerParticle(
                    xNorm = xNorm,
                    yNorm = yGroundHeightNorm,
                    vx = cos(angle) * speed,
                    vy = sin(angle) * speed,
                    life = 1f,
                    color = color
                )
            )
        }
    }

    fun resetAndStart() {
        obstacles.clear()
        orbs.clear()
        particles.clear()
        trailPoints.clear()
        playerY = 0f
        playerVy = 0f
        jumpsUsed = 0
        distancePoints = 0f
        bonusScore = 0
        score = 0
        spawnCooldown = 0.75f
        orbCooldown = 1.0f
        phase = RunnerPhase.RUNNING
    }

    fun triggerJump() {
        when (phase) {
            RunnerPhase.READY, RunnerPhase.GAME_OVER -> {
                resetAndStart()
                playerVy = 1.18f
                jumpsUsed = 1
                spawnBurst(0.18f, 0.03f, biomeAccent, 8)
            }
            RunnerPhase.PAUSED -> {
                phase = RunnerPhase.RUNNING
            }
            RunnerPhase.RUNNING -> {
                if (jumpsUsed < 2) {
                    playerVy = if (jumpsUsed == 0) 1.22f else 1.06f
                    jumpsUsed++
                    spawnBurst(0.18f, playerY + 0.02f, if (jumpsUsed == 2) StatusCyan else biomeAccent, 10)
                }
            }
        }
    }

    // 60 FPS Endless Simulation Loop
    LaunchedEffect(phase) {
        if (phase != RunnerPhase.RUNNING) return@LaunchedEffect
        var lastNanos = 0L
        while (phase == RunnerPhase.RUNNING) {
            withFrameNanos { frameNanos ->
                if (lastNanos == 0L) {
                    lastNanos = frameNanos
                    return@withFrameNanos
                }
                val dt = ((frameNanos - lastNanos) / 1_000_000_000f).coerceIn(0f, 0.045f)
                lastNanos = frameNanos

                val mult = 1f + (score / 900f).coerceAtMost(2.2f)
                val baseSpeed = 0.56f * mult

                // Advance stars
                for (i in stars.indices) {
                    val s = stars[i]
                    var nx = s.xNorm - s.speedFactor * mult * dt
                    if (nx < 0f) nx += 1f
                    stars[i] = s.copy(xNorm = nx)
                }

                // Advance ground grid & distance score
                worldScroll = (worldScroll + baseSpeed * dt) % 1f
                distancePoints += dt * 28f * mult
                val totalNow = distancePoints.toInt() + bonusScore
                score = totalNow
                if (totalNow > sessionBest) {
                    sessionBest = totalNow
                }

                // Player vertical physics
                val gravity = 3.55f
                if (playerY > 0f || playerVy != 0f) {
                    playerY += playerVy * dt
                    playerVy -= gravity * dt
                    if (playerY <= 0f) {
                        playerY = 0f
                        playerVy = 0f
                        jumpsUsed = 0
                    }
                }

                // Trail points
                trailTick += dt
                if (trailTick >= 0.022f) {
                    trailTick = 0f
                    trailPoints.add(0, 0.18f to playerY)
                    if (trailPoints.size > 14) {
                        trailPoints.removeAt(trailPoints.lastIndex)
                    }
                }
                for (i in trailPoints.indices) {
                    val p = trailPoints[i]
                    trailPoints[i] = (p.first - baseSpeed * dt * 0.9f) to p.second
                }

                // Spawn endless obstacles
                spawnCooldown -= dt * mult
                if (spawnCooldown <= 0f) {
                    val roll = Random.nextFloat()
                    val kind = when {
                        score > 300 && roll < 0.30f -> ObstacleKind.FIREWALL_DRONE
                        score > 160 && roll < 0.62f -> ObstacleKind.TWIN_SPIRE
                        else -> ObstacleKind.OBSIDIAN_SPIRE
                    }
                    val (w, h, yOff) = when (kind) {
                        ObstacleKind.OBSIDIAN_SPIRE -> Triple(0.045f, 0.14f + Random.nextFloat() * 0.05f, 0f)
                        ObstacleKind.TWIN_SPIRE -> Triple(0.082f, 0.13f + Random.nextFloat() * 0.04f, 0f)
                        ObstacleKind.FIREWALL_DRONE -> Triple(0.068f, 0.08f, if (Random.nextBoolean()) 0.16f else 0.05f)
                    }
                    obstacles.add(
                        RunnerObstacle(
                            id = nextEntityId++,
                            xNorm = 1.08f,
                            widthNorm = w,
                            heightNorm = h,
                            yOffsetFromGroundNorm = yOff,
                            kind = kind
                        )
                    )
                    spawnCooldown = (0.76f + Random.nextFloat() * 0.62f).coerceAtLeast(0.44f)
                }

                // Spawn bonus Photon Orbs
                orbCooldown -= dt * mult
                if (orbCooldown <= 0f) {
                    orbs.add(
                        RunnerOrb(
                            id = nextEntityId++,
                            xNorm = 1.12f,
                            yAboveGroundNorm = 0.08f + Random.nextFloat() * 0.24f
                        )
                    )
                    orbCooldown = 1.35f + Random.nextFloat() * 1.4f
                }

                // Move & collide obstacles (player box centered at x=0.18, width=0.055, height=0.085)
                val pLeft = 0.18f - 0.022f
                val pRight = 0.18f + 0.022f
                val pBottom = playerY + 0.008f
                val pTop = playerY + 0.082f

                val obsIter = obstacles.listIterator()
                var crashed = false
                while (obsIter.hasNext()) {
                    val obs = obsIter.next()
                    obs.xNorm -= baseSpeed * dt
                    if (obs.xNorm < -0.15f) {
                        obsIter.remove()
                        continue
                    }
                    val oLeft = obs.xNorm - obs.widthNorm * 0.42f
                    val oRight = obs.xNorm + obs.widthNorm * 0.42f
                    val oBottom = obs.yOffsetFromGroundNorm
                    val oTop = obs.yOffsetFromGroundNorm + obs.heightNorm * 0.88f

                    if (pRight > oLeft && pLeft < oRight && pTop > oBottom && pBottom < oTop) {
                        crashed = true
                        break
                    }
                }

                // Move & collect orbs
                val orbIter = orbs.listIterator()
                while (orbIter.hasNext()) {
                    val orb = orbIter.next()
                    orb.xNorm -= baseSpeed * dt
                    if (orb.xNorm < -0.1f) {
                        orbIter.remove()
                        continue
                    }
                    val dx = orb.xNorm - 0.18f
                    val dy = orb.yAboveGroundNorm - (playerY + 0.045f)
                    if (!orb.collected && (dx * dx + dy * dy) < 0.0038f) {
                        orb.collected = true
                        bonusScore += 25
                        score = distancePoints.toInt() + bonusScore
                        if (score > sessionBest) sessionBest = score
                        spawnBurst(orb.xNorm, orb.yAboveGroundNorm, StatusCyan, 12)
                        orbIter.remove()
                    }
                }

                // Update particles
                val partIter = particles.listIterator()
                while (partIter.hasNext()) {
                    val p = partIter.next()
                    p.xNorm += p.vx * dt
                    p.yNorm += p.vy * dt
                    p.vy -= 0.7f * dt
                    p.life -= 2.2f * dt
                    if (p.life <= 0f) {
                        partIter.remove()
                    }
                }

                if (crashed) {
                    spawnBurst(0.18f, playerY + 0.045f, StatusCrimson, 22)
                    phase = RunnerPhase.GAME_OVER
                    onSubmitScore(score)
                }
            }
        }
    }

    Column(
        modifier = modifier
            .background(Color(0xFF090C16))
            .focusable()
            .onPreviewKeyEvent { keyEvent ->
                if (keyEvent.type == KeyEventType.KeyDown &&
                    (keyEvent.key == Key.Spacebar || keyEvent.key == Key.DirectionUp || keyEvent.key == Key.W)
                ) {
                    triggerJump()
                    true
                } else {
                    false
                }
            }
            .testTag("offline_prism_game")
    ) {
        // Top HUD Strip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF101526))
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(
                            if (isOnline) StatusEmerald.copy(alpha = 0.18f)
                            else StatusAmber.copy(alpha = 0.18f)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isOnline) Icons.Rounded.Wifi else Icons.Rounded.WifiOff,
                        contentDescription = if (isOnline) "Connection restored" else "Offline mode",
                        tint = if (isOnline) StatusEmerald else StatusAmber,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Column {
                    Text(
                        text = "Prism Runner • Endless Offline",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = if (isOnline) {
                            "Connection restored! Tap Reload to resume browsing"
                        } else {
                            errorReason?.takeIf { it.isNotBlank() } ?: "No internet — play infinitely until you're back online"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isOnline) StatusEmerald else Color(0xFF94A3B8)
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = biomeAccent.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, biomeAccent.copy(alpha = 0.45f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.EmojiEvents,
                            contentDescription = "High Score",
                            tint = StatusAmber,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "SCORE $score  •  BEST $sessionBest",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }

                if (phase == RunnerPhase.RUNNING || phase == RunnerPhase.PAUSED) {
                    IconButton(
                        onClick = {
                            phase = if (phase == RunnerPhase.RUNNING) RunnerPhase.PAUSED else RunnerPhase.RUNNING
                        },
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.08f))
                            .testTag("offline_game_pause_button")
                    ) {
                        Icon(
                            imageVector = if (phase == RunnerPhase.RUNNING) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = if (phase == RunnerPhase.RUNNING) "Pause game" else "Resume game",
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                if (showCloseButton && onClose != null) {
                    IconButton(
                        onClick = onClose,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("offline_game_close_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Close mini-game",
                            tint = Color.White
                        )
                    }
                }
            }
        }

        // Interactive 60 FPS Canvas Viewport
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .pointerInput(Unit) {
                    detectTapGestures { triggerJump() }
                }
                .testTag("offline_game_canvas")
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                val groundY = h * 0.78f

                // Sky gradient
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color(0xFF070913), skyBottom, Color(0xFF0A0E1B))
                    )
                )

                // Parallax stars
                stars.forEach { star ->
                    drawCircle(
                        color = Color.White.copy(alpha = star.alpha),
                        radius = star.radiusPx,
                        center = Offset(star.xNorm * w, star.yNorm * groundY)
                    )
                }

                // Horizon glow
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color.Transparent, biomeAccent.copy(alpha = 0.22f)),
                        startY = groundY - h * 0.16f,
                        endY = groundY
                    ),
                    topLeft = Offset(0f, groundY - h * 0.16f),
                    size = Size(w, h * 0.16f)
                )

                // Ground surface + scrolling cyber grid
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color(0xFF13192D), Color(0xFF070A12)),
                        startY = groundY,
                        endY = h
                    ),
                    topLeft = Offset(0f, groundY),
                    size = Size(w, h - groundY)
                )
                drawLine(
                    color = biomeAccent,
                    start = Offset(0f, groundY),
                    end = Offset(w, groundY),
                    strokeWidth = 3f
                )

                val gridCols = 10
                for (i in 0..gridCols) {
                    val baseX = ((i.toFloat() / gridCols) - (worldScroll % (1f / gridCols))) * w
                    val xTop = if (baseX < 0f) baseX + w else baseX
                    val xBottom = (xTop - w * 0.5f) * 1.65f + w * 0.5f
                    drawLine(
                        color = biomeAccent.copy(alpha = 0.22f),
                        start = Offset(xTop, groundY),
                        end = Offset(xBottom, h),
                        strokeWidth = 1.6f
                    )
                }

                // Collectible Photon Orbs
                orbs.forEach { orb ->
                    val cx = orb.xNorm * w
                    val cy = groundY - orb.yAboveGroundNorm * h
                    drawCircle(
                        color = StatusCyan.copy(alpha = 0.25f),
                        radius = 18f,
                        center = Offset(cx, cy)
                    )
                    drawCircle(
                        color = StatusCyan,
                        radius = 9f,
                        center = Offset(cx, cy)
                    )
                    drawCircle(
                        color = Color.White,
                        radius = 4f,
                        center = Offset(cx, cy)
                    )
                }

                // Obstacles
                obstacles.forEach { obs ->
                    val ox = obs.xNorm * w
                    val ow = obs.widthNorm * w
                    val oh = obs.heightNorm * h
                    val oBottomY = groundY - obs.yOffsetFromGroundNorm * h
                    val oTopY = oBottomY - oh

                    when (obs.kind) {
                        ObstacleKind.OBSIDIAN_SPIRE -> {
                            val spire = Path().apply {
                                moveTo(ox, oTopY)
                                lineTo(ox + ow * 0.55f, oBottomY)
                                lineTo(ox - ow * 0.55f, oBottomY)
                                close()
                            }
                            drawPath(
                                path = spire,
                                brush = Brush.verticalGradient(
                                    colors = listOf(StatusCrimson, Color(0xFF6B1430))
                                )
                            )
                            drawPath(
                                path = spire,
                                color = Color(0xFFFDA4AF),
                                style = Stroke(width = 2f)
                            )
                        }
                        ObstacleKind.TWIN_SPIRE -> {
                            val leftSpire = Path().apply {
                                moveTo(ox - ow * 0.24f, oTopY)
                                lineTo(ox, oBottomY)
                                lineTo(ox - ow * 0.50f, oBottomY)
                                close()
                            }
                            val rightSpire = Path().apply {
                                moveTo(ox + ow * 0.24f, oTopY + oh * 0.12f)
                                lineTo(ox + ow * 0.50f, oBottomY)
                                lineTo(ox, oBottomY)
                                close()
                            }
                            drawPath(leftSpire, color = StatusCrimson)
                            drawPath(rightSpire, color = Color(0xFFF43F5E))
                            drawPath(leftSpire, color = Color.White.copy(alpha = 0.7f), style = Stroke(1.5f))
                            drawPath(rightSpire, color = Color.White.copy(alpha = 0.7f), style = Stroke(1.5f))
                        }
                        ObstacleKind.FIREWALL_DRONE -> {
                            drawRoundRect(
                                color = Color(0xFFFB7185),
                                topLeft = Offset(ox - ow * 0.5f, oTopY),
                                size = Size(ow, oh),
                                cornerRadius = CornerRadius(12f, 12f)
                            )
                            drawCircle(
                                color = Color.White,
                                radius = oh * 0.24f,
                                center = Offset(ox - ow * 0.18f, oTopY + oh * 0.5f)
                            )
                            drawCircle(
                                color = StatusAmber,
                                radius = oh * 0.18f,
                                center = Offset(ox + ow * 0.20f, oTopY + oh * 0.5f)
                            )
                        }
                    }
                }

                // Player Trail
                trailPoints.forEachIndexed { idx, pt ->
                    val alpha = (1f - idx / 14f) * 0.42f
                    val radius = (1f - idx / 14f) * 14f
                    drawCircle(
                        color = biomeAccent.copy(alpha = alpha),
                        radius = radius,
                        center = Offset(pt.first * w, groundY - (pt.second + 0.045f) * h)
                    )
                }

                // Particles
                particles.forEach { p ->
                    drawCircle(
                        color = p.color.copy(alpha = p.life.coerceIn(0f, 1f)),
                        radius = 5f * p.life.coerceIn(0.2f, 1f),
                        center = Offset(p.xNorm * w, groundY - p.yNorm * h)
                    )
                }

                // Prism Crystal Shard Avatar
                val px = 0.18f * w
                val py = groundY - (playerY + 0.048f) * h
                val pr = (minOf(w, h) * 0.056f).coerceIn(18f, 32f)

                drawCircle(
                    color = biomeAccent.copy(alpha = 0.28f),
                    radius = pr * 1.45f,
                    center = Offset(px, py)
                )
                val shard = Path().apply {
                    moveTo(px + pr * 0.15f, py - pr)
                    lineTo(px + pr * 0.92f, py)
                    lineTo(px, py + pr * 0.95f)
                    lineTo(px - pr * 0.85f, py + pr * 0.10f)
                    close()
                }
                drawPath(
                    path = shard,
                    brush = Brush.linearGradient(
                        colors = listOf(Color.White, biomeAccent, PrismAmethyst)
                    )
                )
                drawPath(
                    path = shard,
                    color = Color.White,
                    style = Stroke(width = 2.2f)
                )
            }

            // Speed & Double-Jump Telemetry Badge
            Surface(
                shape = RoundedCornerShape(50),
                color = Color.Black.copy(alpha = 0.45f),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f)),
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(12.dp)
            ) {
                Text(
                    text = "Speed ${String.format(Locale.US, "%.1f", speedMultiplier)}x • Tap anywhere to Jump / Double-Jump",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFFE2E8F0),
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                )
            }

            // Ready / Paused / Game Over Overlay Card with Smooth Fade + Scale
            androidx.compose.animation.AnimatedVisibility(
                visible = phase != RunnerPhase.RUNNING,
                enter = fadeIn(tween(220)) + scaleIn(initialScale = 0.92f),
                exit = fadeOut(tween(180)) + scaleOut(targetScale = 0.95f),
                modifier = Modifier.align(Alignment.Center)
            ) {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = Color(0xFF101628).copy(alpha = 0.94f),
                    border = BorderStroke(1.dp, biomeAccent.copy(alpha = 0.55f)),
                    tonalElevation = 12.dp,
                    modifier = Modifier
                        .padding(20.dp)
                        .widthIn(max = 380.dp)
                ) {
                    AnimatedContent(
                        targetState = phase,
                        transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(140)) },
                        label = "runnerCardPhase"
                    ) { currentPhase ->
                        Column(
                            modifier = Modifier.padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = when (currentPhase) {
                                    RunnerPhase.GAME_OVER -> Icons.Rounded.SportsEsports
                                    RunnerPhase.PAUSED -> Icons.Rounded.Pause
                                    else -> Icons.Rounded.SportsEsports
                                },
                                contentDescription = "Prism Runner",
                                tint = biomeAccent,
                                modifier = Modifier.size(34.dp)
                            )
                            Text(
                                text = when (currentPhase) {
                                    RunnerPhase.READY -> "Ready to Run Offline"
                                    RunnerPhase.PAUSED -> "Run Paused"
                                    RunnerPhase.GAME_OVER -> "Firewall Hit! Score: $score"
                                    RunnerPhase.RUNNING -> ""
                                },
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = when (currentPhase) {
                                    RunnerPhase.READY -> "Dodge crimson spires & firewall drones, collect cyan photon orbs (+25), and survive endlessly as speed ramps up."
                                    RunnerPhase.PAUSED -> "Current score: $score • Best: $sessionBest"
                                    RunnerPhase.GAME_OVER -> if (score >= sessionBest && score > 0) {
                                        "New High Score! Keep dashing endlessly offline."
                                    } else {
                                        "Personal Best: $sessionBest • Double-tap mid-air to double-jump!"
                                    }
                                    RunnerPhase.RUNNING -> ""
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFFCBD5E1),
                                textAlign = TextAlign.Center
                            )
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Button(
                                    onClick = {
                                        if (currentPhase == RunnerPhase.PAUSED) {
                                            phase = RunnerPhase.RUNNING
                                        } else {
                                            resetAndStart()
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = biomeAccent,
                                        contentColor = Color(0xFF060913)
                                    ),
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag("offline_game_retry_button")
                                ) {
                                    Icon(
                                        imageVector = if (currentPhase == RunnerPhase.GAME_OVER) Icons.Rounded.Refresh else Icons.Rounded.PlayArrow,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = when (currentPhase) {
                                            RunnerPhase.READY -> "Start Endless Run"
                                            RunnerPhase.PAUSED -> "Resume"
                                            else -> "Play Again"
                                        },
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                if (isOnline) {
                                    OutlinedButton(
                                        onClick = onRetryConnection,
                                        border = BorderStroke(1.dp, StatusEmerald),
                                        modifier = Modifier
                                            .height(48.dp)
                                            .testTag("offline_game_reload_browser_button")
                                    ) {
                                        Icon(Icons.Rounded.Wifi, contentDescription = "Resume browsing", tint = StatusEmerald, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(5.dp))
                                        Text("Browse", color = StatusEmerald, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Bottom Controls Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF101526))
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            OutlinedButton(
                onClick = onRetryConnection,
                border = BorderStroke(1.dp, if (isOnline) StatusEmerald else Color.White.copy(alpha = 0.25f)),
                modifier = Modifier
                    .height(48.dp)
                    .testTag("offline_game_check_connection_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Refresh,
                    contentDescription = "Check Internet & Reload",
                    tint = if (isOnline) StatusEmerald else Color.White,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (isOnline) "Reload Page" else "Check Internet",
                    color = if (isOnline) StatusEmerald else Color.White,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Button(
                onClick = { triggerJump() },
                colors = ButtonDefaults.buttonColors(
                    containerColor = biomeAccent,
                    contentColor = Color(0xFF060913)
                ),
                modifier = Modifier
                    .height(48.dp)
                    .testTag("offline_game_jump_button")
            ) {
                Text(
                    text = when {
                        phase != RunnerPhase.RUNNING -> "JUMP / START"
                        jumpsUsed == 0 -> "JUMP (TAP)"
                        jumpsUsed == 1 -> "DOUBLE JUMP!"
                        else -> "AIRBORNE"
                    },
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
