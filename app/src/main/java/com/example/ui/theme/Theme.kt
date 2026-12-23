package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

private val DarkColorScheme = darkColorScheme(
    primary = EmberRedOrange,
    onPrimary = Color.White,
    primaryContainer = EmberDeepContainerDark,
    onPrimaryContainer = EmberOnContainerDark,
    secondary = EmberGlowAmber,
    onSecondary = Color(0xFF281200),
    secondaryContainer = Color(0xFF3A2411),
    onSecondaryContainer = EmberSoftPeach,
    tertiary = EmberScarlet,
    onTertiary = Color.White,
    background = ObsidianBackground,
    onBackground = ObsidianOnSurface,
    surface = ObsidianSurface,
    onSurface = ObsidianOnSurface,
    surfaceVariant = ObsidianSurfaceContainerHigh,
    onSurfaceVariant = ObsidianOnSurfaceVariant,
    surfaceContainerLowest = ObsidianBackground,
    surfaceContainerLow = ObsidianSurface,
    surfaceContainer = ObsidianSurfaceContainer,
    surfaceContainerHigh = ObsidianSurfaceContainerHigh,
    surfaceContainerHighest = ObsidianSurfaceContainerHighest,
    outline = ObsidianOutline,
    outlineVariant = ObsidianOutlineVariant,
    error = ErrorCrimson,
    onError = Color.White,
    errorContainer = Color(0xFF3A1215),
    onErrorContainer = Color(0xFFFFD1D4)
)

private val LightColorScheme = lightColorScheme(
    primary = EmberRedOrange,
    onPrimary = Color.White,
    primaryContainer = EmberDeepContainerLight,
    onPrimaryContainer = EmberOnContainerLight,
    secondary = EmberVividOrange,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFFEBD6),
    onSecondaryContainer = Color(0xFF5D2600),
    tertiary = EmberScarlet,
    onTertiary = Color.White,
    background = PorcelainBackground,
    onBackground = PorcelainOnSurface,
    surface = PorcelainSurface,
    onSurface = PorcelainOnSurface,
    surfaceVariant = PorcelainSurfaceContainerHigh,
    onSurfaceVariant = PorcelainOnSurfaceVariant,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = PorcelainSurface,
    surfaceContainer = PorcelainSurfaceContainer,
    surfaceContainerHigh = PorcelainSurfaceContainerHigh,
    surfaceContainerHighest = PorcelainSurfaceContainerHighest,
    outline = PorcelainOutline,
    outlineVariant = PorcelainOutlineVariant,
    error = EmberScarlet,
    onError = Color.White,
    errorContainer = Color(0xFFFFE4E6),
    onErrorContainer = Color(0xFF7F1D1D)
)

val RecordCallShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun RecordCallTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = RecordCallTypography,
            shapes = RecordCallShapes,
            content = content
        )
    }
}
