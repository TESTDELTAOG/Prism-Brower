package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.model.AccentPreset
import com.example.model.ThemeMode

private val PrismShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(26.dp)
)

@Composable
fun NexusHubTheme(
    accentPreset: AccentPreset = AccentPreset.INDIGO,
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    trueOledDarkMode: Boolean = false,
    adaptiveTintColor: Color? = null,
    content: @Composable () -> Unit
) {
    val useDarkTheme = trueOledDarkMode || when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
    }

    val primaryAccent = adaptiveTintColor ?: accentPreset.color
    val colorScheme = if (useDarkTheme) {
        val bg = if (trueOledDarkMode) OledPureBlack else ObsidianBg
        val surf = if (trueOledDarkMode) OledSurface else FrostedSurface
        val surfVar = if (trueOledDarkMode) OledElevatedSurface else ElevatedSurface
        val outlineCol = if (trueOledDarkMode) OledHairlineBorder else HairlineBorderDark

        darkColorScheme(
            primary = primaryAccent,
            onPrimary = Color.White,
            primaryContainer = primaryAccent.copy(alpha = 0.18f),
            onPrimaryContainer = primaryAccent.copy(alpha = 0.95f),
            secondary = StatusCyan,
            onSecondary = bg,
            secondaryContainer = StatusCyan.copy(alpha = 0.15f),
            onSecondaryContainer = StatusCyan,
            tertiary = StatusEmerald,
            onTertiary = bg,
            background = bg,
            onBackground = TextPrimaryDark,
            surface = surf,
            onSurface = TextPrimaryDark,
            surfaceVariant = surfVar,
            onSurfaceVariant = TextSecondaryDark,
            outline = outlineCol,
            outlineVariant = if (trueOledDarkMode) Color(0xFF16161C) else Color(0x18FFFFFF),
            error = StatusCrimson,
            onError = Color.White,
            errorContainer = StatusCrimson.copy(alpha = 0.16f),
            onErrorContainer = Color(0xFFFCA5A5)
        )
    } else {
        lightColorScheme(
            primary = primaryAccent,
            onPrimary = Color.White,
            primaryContainer = primaryAccent.copy(alpha = 0.12f),
            onPrimaryContainer = primaryAccent,
            secondary = StatusCyan,
            onSecondary = Color.White,
            secondaryContainer = StatusCyan.copy(alpha = 0.12f),
            onSecondaryContainer = Color(0xFF0E7490),
            tertiary = StatusEmerald,
            onTertiary = Color.White,
            background = LightCanvasBg,
            onBackground = TextPrimaryLight,
            surface = LightSubtleSurface,
            onSurface = TextPrimaryLight,
            surfaceVariant = LightElevatedSurface,
            onSurfaceVariant = TextSecondaryLight,
            outline = LightHairlineBorder,
            outlineVariant = Color(0xFFCBD5E1),
            error = StatusCrimson,
            onError = Color.White,
            errorContainer = StatusCrimson.copy(alpha = 0.10f),
            onErrorContainer = StatusCrimson
        )
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = NexusTypography,
        shapes = PrismShapes,
        content = content
    )
}
