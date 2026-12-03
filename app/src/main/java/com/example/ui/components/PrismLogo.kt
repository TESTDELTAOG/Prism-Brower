package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.AppIconStyle
import com.example.ui.theme.PrismAmethyst
import com.example.ui.theme.PrismLavender
import com.example.ui.theme.PrismObsidianBottom
import com.example.ui.theme.PrismPurpleMid
import com.example.ui.theme.PrismPurpleTop
import com.example.ui.theme.TextPrimaryDark
import com.example.ui.theme.TextSecondaryDark
import kotlinx.coroutines.delay

@Composable
fun PrismLogo(
    size: Dp = 36.dp,
    animateGlow: Boolean = true,
    iconStyle: AppIconStyle = AppIconStyle.PRISM_AURORA,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "prismGlow")
    val glowPulse by if (animateGlow) {
        infiniteTransition.animateFloat(
            initialValue = 0.45f,
            targetValue = 0.95f,
            animationSpec = infiniteRepeatable(
                animation = tween(2200, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "glowPulse"
        )
    } else {
        remember { mutableStateOf(0.65f) }
    }

    val drawableRes = when (iconStyle) {
        AppIconStyle.PRISM_AURORA -> R.drawable.prism_pyramid_logo_1796130520842
        AppIconStyle.MINIMAL_FLAT -> R.drawable.ic_prism_icon_flat
        AppIconStyle.NEON_CYBER -> R.drawable.ic_prism_icon_neon
        AppIconStyle.RETRO_SYNTH -> R.drawable.ic_prism_icon_retro
        AppIconStyle.MONOCHROME_INK -> R.drawable.ic_prism_icon_mono
    }

    val shape = RoundedCornerShape(size * 0.26f)
    Surface(
        modifier = modifier
            .size(size)
            .clip(shape)
            .border(
                width = if (size >= 64.dp) 1.5.dp else 1.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        PrismLavender.copy(alpha = 0.75f * glowPulse),
                        PrismAmethyst.copy(alpha = 0.45f * glowPulse),
                        Color.White.copy(alpha = 0.25f)
                    )
                ),
                shape = shape
            ),
        shape = shape,
        color = Color(0xFF0D0917),
        border = BorderStroke(0.5.dp, PrismLavender.copy(alpha = 0.2f))
    ) {
        Image(
            painter = painterResource(id = drawableRes),
            contentDescription = "Prism Logo (${iconStyle.label})",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
    }
}

@Composable
fun PrismSplashOverlay(
    visible: Boolean,
    iconStyle: AppIconStyle = AppIconStyle.PRISM_AURORA,
    trueOledDarkMode: Boolean = false,
    onFinished: () -> Unit
) {
    var started by remember { mutableStateOf(false) }
    val alphaAnim by animateFloatAsState(
        targetValue = if (started) 1f else 0f,
        animationSpec = tween(420),
        label = "splashAlpha"
    )

    LaunchedEffect(visible) {
        if (visible) {
            started = true
            delay(1050L)
            onFinished()
        }
    }

    val splashGradient = if (trueOledDarkMode) {
        listOf(Color.Black, Color(0xFF050508), Color.Black)
    } else {
        when (iconStyle) {
            AppIconStyle.NEON_CYBER -> listOf(Color(0xFF061621), Color(0xFF0C2233), Color(0xFF060913))
            AppIconStyle.RETRO_SYNTH -> listOf(Color(0xFF28102D), Color(0xFF1D1135), Color(0xFF0E0819))
            AppIconStyle.MONOCHROME_INK -> listOf(Color(0xFF121215), Color(0xFF1A1A1F), Color(0xFF09090B))
            else -> listOf(PrismPurpleTop, PrismPurpleMid, PrismObsidianBottom)
        }
    }

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(150)),
        exit = fadeOut(tween(360))
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(colors = splashGradient))
                .clickable { onFinished() }
                .testTag("prism_splash_screen"),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .alpha(alphaAnim)
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                PrismLogo(size = 116.dp, animateGlow = true, iconStyle = iconStyle)
                Text(
                    text = "Prism",
                    style = MaterialTheme.typography.displaySmall.copy(
                        fontSize = 34.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.2.sp
                    ),
                    color = TextPrimaryDark
                )
                Text(
                    text = "Unified Multi-Browser Command Center",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondaryDark
                )
            }
        }
    }
}
