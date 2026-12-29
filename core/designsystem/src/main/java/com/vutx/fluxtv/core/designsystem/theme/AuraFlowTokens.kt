package com.vutx.fluxtv.core.designsystem.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

object AuraFlowTokens {
    // OLED & Elevated Surfaces
    val BackgroundOled = Color(0xFF08090C)
    val BackgroundDeep = Color(0xFF0B0E14)
    val SurfaceElevated = Color(0xFF10141D)
    val SurfaceCard = Color(0xFF161C28)
    val SurfaceHigher = Color(0xFF1E2636)

    // Glassmorphism Surfaces
    val GlassSurface = Color(0x0FFFFFFF)
    val GlassSurfaceStrong = Color(0xB8121620)
    val GlassBorder = Color(0x1EFFFFFF)
    val GlassBorderStrong = Color(0x2EFFFFFF)

    // FluxTV Official Aura Gradient (0% -> 48.6% -> 100%)
    val BrandCobalt = Color(0xFF0863F2)
    val BrandSky = Color(0xFF1FA0EF)
    val BrandViolet = Color(0xFF7D0FF0)

    val BrandGradientBrush: Brush
        get() = Brush.linearGradient(
            0.0f to BrandCobalt,
            0.486f to BrandSky,
            1.0f to BrandViolet
        )

    // Typography Colors (WCAG AA+ on OLED #08090C)
    val TextPrimary = Color(0xFFF5F7FA)
    val TextSecondary = Color(0xFF9EA8BC)
    val TextTertiary = Color(0xFF67728A)

    // Semantic & Media Badge Accents
    val BadgeLossless = Color(0xFFF5B841)
    val BadgeVideo = Color(0xFF2CC5F6)
    val BadgeOpus = Color(0xFFA78BFA)
    val SemanticSuccess = Color(0xFF34D399)
    val SemanticWarning = Color(0xFFFBBF24)
    val SemanticError = Color(0xFFF87171)

    // Adaptive Aura Clamping Rules (WCAG AA >= 4.5:1)
    const val MaxAuraSaturation = 0.65f
    const val MinAuraLightness = 0.18f
    const val MaxAuraLightness = 0.35f
    const val MinWhiteContrastRatio = 4.5

    // Corner Radii
    val RadiusVideoThumb = 8.dp
    val RadiusRow = 12.dp
    val RadiusCard = 16.dp
    val RadiusSheet = 24.dp
    val RadiusPill = 999.dp

    // Spacing Grid (4dp base)
    val Space1 = 4.dp
    val Space2 = 8.dp
    val Space3 = 12.dp
    val Space4 = 16.dp
    val Space5 = 20.dp
    val Space6 = 24.dp
    val Space8 = 32.dp
    val Space10 = 40.dp

    // Canonical Screen Layout Rhythm
    val AppBarContentSpacing = 40.dp
    val SectionTitleSpacing = 24.dp
    val PlayerInfoToCdSpacing = 32.dp
    val PlayerLyricVerticalPadding = 24.dp
}
