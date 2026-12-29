package com.vutx.fluxtv.core.designsystem.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow

@Immutable
data class AuraPalette(
    val rawColor: Color,
    val clampedAmbient: Color,
    val accent: Color,
    val secondaryAmbient: Color,
    val contrastWithWhite: Double
)

object AuraColorClamper {

    fun clamp(
        rawColor: Color,
        secondaryColor: Color = AuraFlowTokens.BrandViolet
    ): AuraPalette {
        val hsl = rgbToHsl(rawColor.red, rawColor.green, rawColor.blue)
        val hue = hsl[0]
        val clampedSat = min(hsl[1], AuraFlowTokens.MaxAuraSaturation)
        var clampedLight = hsl[2].coerceIn(
            AuraFlowTokens.MinAuraLightness,
            AuraFlowTokens.MaxAuraLightness
        )

        var candidate = hslToColor(hue, clampedSat, clampedLight)
        var ratio = contrastWithWhite(candidate)

        while (ratio < AuraFlowTokens.MinWhiteContrastRatio && clampedLight > 0.10f) {
            clampedLight -= 0.02f
            candidate = hslToColor(hue, clampedSat, clampedLight)
            ratio = contrastWithWhite(candidate)
        }

        val accent = hslToColor(
            h = hue,
            s = min(0.85f, clampedSat + 0.20f),
            l = 0.62f
        )

        return AuraPalette(
            rawColor = rawColor,
            clampedAmbient = candidate,
            accent = accent,
            secondaryAmbient = secondaryColor,
            contrastWithWhite = ratio
        )
    }

    fun contrastWithWhite(color: Color): Double {
        val lum = relativeLuminance(color.red.toDouble(), color.green.toDouble(), color.blue.toDouble())
        return 1.05 / (lum + 0.05)
    }

    private fun relativeLuminance(r: Double, g: Double, b: Double): Double {
        fun linearize(c: Double): Double =
            if (c <= 0.03928) c / 12.92 else ((c + 0.055) / 1.055).pow(2.4)
        return 0.2126 * linearize(r) + 0.7152 * linearize(g) + 0.0722 * linearize(b)
    }

    private fun rgbToHsl(r: Float, g: Float, b: Float): FloatArray {
        val maxC = max(r, max(g, b))
        val minC = min(r, min(g, b))
        val l = (maxC + minC) / 2f
        if (maxC == minC) return floatArrayOf(0f, 0f, l)

        val d = maxC - minC
        val s = if (l > 0.5f) d / (2f - maxC - minC) else d / (maxC + minC)
        val h = when (maxC) {
            r -> ((g - b) / d + if (g < b) 6f else 0f) / 6f
            g -> ((b - r) / d + 2f) / 6f
            else -> ((r - g) / d + 4f) / 6f
        }
        return floatArrayOf(h * 360f, s, l)
    }

    private fun hslToColor(h: Float, s: Float, l: Float): Color {
        if (s == 0f) return Color(l, l, l, 1f)
        val hNorm = ((h % 360f) + 360f) % 360f / 360f
        val q = if (l < 0.5f) l * (1f + s) else l + s - l * s
        val p = 2f * l - q
        fun hueToRgb(tRaw: Float): Float {
            var t = tRaw
            if (t < 0f) t += 1f
            if (t > 1f) t -= 1f
            return when {
                t < 1f / 6f -> p + (q - p) * 6f * t
                t < 1f / 2f -> q
                t < 2f / 3f -> p + (q - p) * (2f / 3f - t) * 6f
                else -> p
            }
        }
        return Color(
            red = hueToRgb(hNorm + 1f / 3f).coerceIn(0f, 1f),
            green = hueToRgb(hNorm).coerceIn(0f, 1f),
            blue = hueToRgb(hNorm - 1f / 3f).coerceIn(0f, 1f),
            alpha = 1f
        )
    }
}
