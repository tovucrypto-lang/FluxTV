package com.vutx.fluxtv.core.designsystem.theme

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

val LocalAuraPalette = staticCompositionLocalOf {
    AuraColorClamper.clamp(AuraFlowTokens.BrandSky, AuraFlowTokens.BrandViolet)
}

val LocalAuraIntensity = staticCompositionLocalOf { 0.78f }

private val FluxTypography = Typography(
    displaySmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 26.sp,
        lineHeight = 32.sp,
        letterSpacing = (-0.5).sp
    ),
    headlineSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp,
        lineHeight = 26.sp,
        letterSpacing = (-0.3).sp
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 22.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 21.sp
    ),
    bodySmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 16.sp
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.Monospace,
        fontWeight = FontWeight.SemiBold,
        fontSize = 11.sp,
        lineHeight = 14.sp,
        letterSpacing = 0.6.sp
    ),
    labelSmall = TextStyle(
        fontFamily = FontFamily.Monospace,
        fontWeight = FontWeight.Bold,
        fontSize = 10.sp,
        lineHeight = 12.sp,
        letterSpacing = 0.8.sp
    )
)

private val FluxShapes = Shapes(
    small = RoundedCornerShape(AuraFlowTokens.RadiusVideoThumb),
    medium = RoundedCornerShape(AuraFlowTokens.RadiusCard),
    large = RoundedCornerShape(AuraFlowTokens.RadiusSheet)
)

@Composable
fun FluxTvTheme(
    seedColor: Color = AuraFlowTokens.BrandSky,
    secondaryColor: Color = AuraFlowTokens.BrandViolet,
    auraIntensity: Float = 0.78f,
    content: @Composable () -> Unit
) {
    val targetPalette = remember(seedColor, secondaryColor) {
        AuraColorClamper.clamp(seedColor, secondaryColor)
    }

    val animatedAmbient by animateColorAsState(
        targetValue = targetPalette.clampedAmbient,
        animationSpec = tween(durationMillis = 600),
        label = "auraAmbient"
    )
    val animatedAccent by animateColorAsState(
        targetValue = targetPalette.accent,
        animationSpec = tween(durationMillis = 600),
        label = "auraAccent"
    )
    val animatedSecondary by animateColorAsState(
        targetValue = targetPalette.secondaryAmbient,
        animationSpec = tween(durationMillis = 600),
        label = "auraSecondary"
    )

    val livePalette = targetPalette.copy(
        clampedAmbient = animatedAmbient,
        accent = animatedAccent,
        secondaryAmbient = animatedSecondary
    )

    val colorScheme = darkColorScheme(
        primary = animatedAccent,
        onPrimary = AuraFlowTokens.BackgroundOled,
        secondary = AuraFlowTokens.BrandViolet,
        onSecondary = AuraFlowTokens.TextPrimary,
        background = AuraFlowTokens.BackgroundOled,
        onBackground = AuraFlowTokens.TextPrimary,
        surface = AuraFlowTokens.SurfaceElevated,
        onSurface = AuraFlowTokens.TextPrimary,
        surfaceVariant = AuraFlowTokens.SurfaceCard,
        onSurfaceVariant = AuraFlowTokens.TextSecondary,
        outline = AuraFlowTokens.GlassBorder,
        error = AuraFlowTokens.SemanticError
    )

    CompositionLocalProvider(
        LocalAuraPalette provides livePalette,
        LocalAuraIntensity provides auraIntensity.coerceIn(0f, 1f)
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = FluxTypography,
            shapes = FluxShapes,
            content = content
        )
    }
}
