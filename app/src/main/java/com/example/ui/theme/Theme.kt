package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.dp

val LocalReducedMotion = staticCompositionLocalOf { false }
val LocalIsDarkTheme = staticCompositionLocalOf { false }

private val LightColors = lightColorScheme(
    primary = SimianMint,
    onPrimary = LightSurface,
    primaryContainer = SimianMint.copy(alpha = 0.10f),
    onPrimaryContainer = SimianMint,
    secondary = SimianCyan,
    onSecondary = LightSurface,
    secondaryContainer = SimianCyan.copy(alpha = 0.10f),
    onSecondaryContainer = SimianCyan,
    tertiary = SimianAmber,
    onTertiary = LightSurface,
    tertiaryContainer = SimianAmber.copy(alpha = 0.10f),
    onTertiaryContainer = SimianAmber,
    error = SimianCoral,
    onError = LightSurface,
    errorContainer = SimianCoral.copy(alpha = 0.10f),
    onErrorContainer = SimianCoral,
    background = LightBg,
    onBackground = LightText,
    surface = LightSurface,
    onSurface = LightText,
    surfaceVariant = LightSurfaceHigh,
    onSurfaceVariant = LightTextMuted,
    surfaceContainerLowest = LightSurface,
    surfaceContainerLow = LightSurface,
    surfaceContainer = LightSurfaceHigh,
    surfaceContainerHigh = LightSurfaceHighest,
    surfaceContainerHighest = LightBorder,
    outline = LightBorder,
    outlineVariant = LightBorder.copy(alpha = 0.65f)
)

private val DarkColors = darkColorScheme(
    primary = SimianMintLight,
    onPrimary = ObsidianBg,
    primaryContainer = SimianMintLight.copy(alpha = 0.14f),
    onPrimaryContainer = SimianMintLight,
    secondary = SimianCyanLight,
    onSecondary = ObsidianBg,
    secondaryContainer = SimianCyanLight.copy(alpha = 0.14f),
    onSecondaryContainer = SimianCyanLight,
    tertiary = SimianAmber,
    onTertiary = ObsidianBg,
    tertiaryContainer = SimianAmber.copy(alpha = 0.16f),
    onTertiaryContainer = SimianAmber,
    error = SimianCoral,
    onError = ObsidianBg,
    errorContainer = SimianCoral.copy(alpha = 0.16f),
    onErrorContainer = SimianCoral,
    background = ObsidianBg,
    onBackground = ObsidianText,
    surface = ObsidianSurface,
    onSurface = ObsidianText,
    surfaceVariant = ObsidianSurfaceHigh,
    onSurfaceVariant = ObsidianTextMuted,
    surfaceContainerLowest = ObsidianBg,
    surfaceContainerLow = ObsidianSurface,
    surfaceContainer = ObsidianSurfaceHigh,
    surfaceContainerHigh = ObsidianSurfaceHighest,
    surfaceContainerHighest = ObsidianBorder,
    outline = ObsidianBorder,
    outlineVariant = ObsidianBorder.copy(alpha = 0.65f)
)

val SimianShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(26.dp)
)

@Composable
fun SimianTheme(
    darkTheme: Boolean = false,
    reducedMotion: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColors else LightColors
    CompositionLocalProvider(
        LocalReducedMotion provides reducedMotion,
        LocalIsDarkTheme provides darkTheme
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = SimianTypography,
            shapes = SimianShapes,
            content = content
        )
    }
}
