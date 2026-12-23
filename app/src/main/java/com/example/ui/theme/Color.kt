package com.example.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// Brand Red-Orange Halo Palette
val EmberScarlet = Color(0xFFE62E2D)
val EmberRedOrange = Color(0xFFFF4B2B)
val EmberVividOrange = Color(0xFFFF6E2B)
val EmberGlowAmber = Color(0xFFFF9A3C)
val EmberSoftPeach = Color(0xFFFFC18A)

val EmberDeepContainerDark = Color(0xFF3B1510)
val EmberDeepContainerLight = Color(0xFFFFE5DB)
val EmberOnContainerDark = Color(0xFFFFD8C8)
val EmberOnContainerLight = Color(0xFF6B1508)

// Obsidian Warm Dark Surfaces
val ObsidianBackground = Color(0xFF0E0C0C)
val ObsidianSurface = Color(0xFF161313)
val ObsidianSurfaceContainer = Color(0xFF1E1A1A)
val ObsidianSurfaceContainerHigh = Color(0xFF282222)
val ObsidianSurfaceContainerHighest = Color(0xFF342C2C)
val ObsidianOutline = Color(0xFF3D3434)
val ObsidianOutlineVariant = Color(0xFF2B2424)
val ObsidianOnSurface = Color(0xFFF6F0EC)
val ObsidianOnSurfaceVariant = Color(0xFFB7AAA4)

// Warm Porcelain Light Surfaces
val PorcelainBackground = Color(0xFFFAF6F3)
val PorcelainSurface = Color(0xFFFFFFFF)
val PorcelainSurfaceContainer = Color(0xFFF3ECE7)
val PorcelainSurfaceContainerHigh = Color(0xFFEBE1DA)
val PorcelainSurfaceContainerHighest = Color(0xFFE2D5CC)
val PorcelainOutline = Color(0xFFD6C7BE)
val PorcelainOutlineVariant = Color(0xFFE7DBD3)
val PorcelainOnSurface = Color(0xFF1E1614)
val PorcelainOnSurfaceVariant = Color(0xFF6F5F58)

// Semantic Call Direction Colors
val CallIncomingGreen = Color(0xFF22C55E)
val CallIncomingContainerDark = Color(0xFF102A1B)
val CallIncomingContainerLight = Color(0xFFDCFCE7)

val CallOutgoingOrange = Color(0xFFFF7A2F)
val CallOutgoingContainerDark = Color(0xFF351D0E)
val CallOutgoingContainerLight = Color(0xFFFFEDD5)

val CallMemoCrimson = Color(0xFFE84855)
val CallMemoContainerDark = Color(0xFF33151A)
val CallMemoContainerLight = Color(0xFFFFE4E6)

val StarGold = Color(0xFFFFB020)
val WarningAmber = Color(0xFFF59E0B)
val ErrorCrimson = Color(0xFFEF4444)

// Reusable Brand Gradients
val EmberHaloBrush = Brush.linearGradient(
    colors = listOf(EmberScarlet, EmberRedOrange, EmberGlowAmber)
)

val EmberVerticalHaloBrush = Brush.verticalGradient(
    colors = listOf(EmberScarlet, EmberRedOrange, EmberGlowAmber)
)

val EmberSoftGlowBrush = Brush.radialGradient(
    colors = listOf(
        EmberRedOrange.copy(alpha = 0.35f),
        EmberGlowAmber.copy(alpha = 0.14f),
        Color.Transparent
    )
)
