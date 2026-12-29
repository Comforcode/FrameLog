package com.framelog.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val FrameLogDarkScheme = darkColorScheme(
    primary = AuraLime,
    onPrimary = VoidBlack,
    secondary = AuraCoral,
    onSecondary = VoidBlack,
    tertiary = AuraPink,
    onTertiary = VoidBlack,
    background = VoidBlack,
    onBackground = TextPrimary,
    surface = SurfaceDark,
    onSurface = TextPrimary,
    surfaceVariant = CardDark,
    onSurfaceVariant = TextSecondary,
    outline = BorderSubtle
)

@Composable
fun FrameLogTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = FrameLogDarkScheme,
        typography = FrameLogTypography,
        content = content
    )
}
