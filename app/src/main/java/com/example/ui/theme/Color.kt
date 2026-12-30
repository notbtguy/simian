package com.example.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// Minimal Editorial Studio Palette (calm, warm, premium — zero cyberpunk neon)
val SimianMint = Color(0xFF1E6B4F)      // Deep botanical forest green (primary)
val SimianMintLight = Color(0xFF5FB592) // Calm sage for dark mode primary
val SimianCyan = Color(0xFF315E7D)      // Muted slate blue (secondary)
val SimianCyanLight = Color(0xFF7CA7C7) // Soft steel blue for dark mode
val SimianAmber = Color(0xFFB57226)     // Warm ochre (streaks / bot badge)
val SimianCoral = Color(0xFFB83E46)     // Refined brick coral (mistakes)
val SimianViolet = Color(0xFF60538A)    // Muted plum (strategy)

// Warm Alabaster Light Theme (Default)
val LightBg = Color(0xFFFAF9F6)
val LightSurface = Color(0xFFFFFFFF)
val LightSurfaceHigh = Color(0xFFF2F0EA)
val LightSurfaceHighest = Color(0xFFE8E5DD)
val LightBorder = Color(0xFFE2DFD7)
val LightText = Color(0xFF141413)
val LightTextMuted = Color(0xFF6B6A64)

// Matte Warm Charcoal Dark Theme (Optional Toggle)
val ObsidianBg = Color(0xFF111210)
val ObsidianSurface = Color(0xFF1A1B19)
val ObsidianSurfaceHigh = Color(0xFF232522)
val ObsidianSurfaceHighest = Color(0xFF2C2E2A)
val ObsidianBorder = Color(0xFF30322E)
val ObsidianText = Color(0xFFF4F3EF)
val ObsidianTextMuted = Color(0xFF9C9B94)

// Subtle monochromatic CTA fills (no gaudy neon gradients)
val SignatureGradient = Brush.linearGradient(
    colors = listOf(Color(0xFF141413), Color(0xFF242422))
)

val LightPrimaryGradient = Brush.linearGradient(
    colors = listOf(SimianMint, Color(0xFF18563F))
)

val DarkPrimaryGradient = Brush.linearGradient(
    colors = listOf(SimianMintLight, Color(0xFF4B9E7C))
)
