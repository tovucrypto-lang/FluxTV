package com.vutx.fluxtv.core.designsystem.component

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vutx.fluxtv.core.designsystem.theme.AuraFlowTokens
import com.vutx.fluxtv.core.designsystem.theme.LocalAuraPalette
import com.vutx.fluxtv.core.model.AudioDspConfig
import com.vutx.fluxtv.core.model.EqPreset

/**
 * 3-column grid of 9 EQ presets, each with a custom Aura OLED mini illustration and label.
 */
@Composable
fun EqPresetGrid(
    selectedPreset: EqPreset,
    onSelectPreset: (EqPreset) -> Unit,
    modifier: Modifier = Modifier
) {
    val rows = EqPreset.entries.chunked(3)
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        rows.forEach { rowPresets ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                rowPresets.forEach { preset ->
                    EqPresetTile(
                        preset = preset,
                        selected = preset == selectedPreset,
                        onClick = { onSelectPreset(preset) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun EqPresetTile(
    preset: EqPreset,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalAuraPalette.current
    val borderColor by animateColorAsState(
        targetValue = if (selected) palette.accent.copy(alpha = 0.78f) else AuraFlowTokens.GlassBorder,
        animationSpec = tween(durationMillis = 180),
        label = "presetBorder"
    )
    val bgColor by animateColorAsState(
        targetValue = if (selected) palette.clampedAmbient.copy(alpha = 0.36f) else Color.White.copy(alpha = 0.035f),
        animationSpec = tween(durationMillis = 180),
        label = "presetBg"
    )

    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = bgColor,
        border = BorderStroke(if (selected) 1.4.dp else 1.dp, borderColor)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            EqPresetIllustration(
                preset = preset,
                highlighted = selected,
                modifier = Modifier.size(44.dp)
            )
            Text(
                text = preset.displayName,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                color = if (selected) AuraFlowTokens.TextPrimary else AuraFlowTokens.TextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun EqPresetIllustration(
    preset: EqPreset,
    highlighted: Boolean,
    modifier: Modifier = Modifier
) {
    val palette = LocalAuraPalette.current
    val accent = if (highlighted) palette.accent else AuraFlowTokens.BrandSky
    val auraBrush = Brush.linearGradient(
        0.0f to AuraFlowTokens.BrandCobalt,
        0.486f to accent,
        1.0f to AuraFlowTokens.BrandViolet
    )

    Canvas(modifier = modifier) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val r = size.minDimension / 2f

        // Soft OLED ambient orb behind each genre emblem
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    (if (highlighted) accent else AuraFlowTokens.BrandCobalt).copy(alpha = if (highlighted) 0.30f else 0.16f),
                    Color.Transparent
                ),
                center = Offset(cx, cy),
                radius = r
            ),
            radius = r,
            center = Offset(cx, cy)
        )

        when (preset) {
            EqPreset.CUSTOM -> drawCustomPreset(auraBrush, accent)
            EqPreset.ROCK -> drawRockPreset(auraBrush, accent)
            EqPreset.JAZZ -> drawJazzPreset(auraBrush)
            EqPreset.POP -> drawPopPreset(auraBrush, accent)
            EqPreset.CLASSICAL -> drawClassicalPreset(auraBrush)
            EqPreset.HIP_HOP -> drawHipHopPreset(auraBrush, accent)
            EqPreset.BLUES -> drawBluesPreset(auraBrush, accent)
            EqPreset.ELECTRONIC -> drawElectronicPreset(auraBrush, accent)
            EqPreset.METAL -> drawMetalPreset(auraBrush)
        }
    }
}

private fun DrawScope.drawCustomPreset(auraBrush: Brush, accent: Color) {
    val xs = listOf(0.28f, 0.50f, 0.72f)
    val knobs = listOf(0.36f, 0.62f, 0.42f)
    xs.forEachIndexed { idx, xf ->
        val x = size.width * xf
        drawLine(
            color = Color.White.copy(alpha = 0.25f),
            start = Offset(x, size.height * 0.20f),
            end = Offset(x, size.height * 0.80f),
            strokeWidth = 2.2.dp.toPx(),
            cap = StrokeCap.Round
        )
        drawLine(
            brush = auraBrush,
            start = Offset(x, size.height * 0.80f),
            end = Offset(x, size.height * knobs[idx]),
            strokeWidth = 2.4.dp.toPx(),
            cap = StrokeCap.Round
        )
        drawCircle(color = Color.White, radius = 3.2.dp.toPx(), center = Offset(x, size.height * knobs[idx]))
        drawCircle(color = accent, radius = 1.4.dp.toPx(), center = Offset(x, size.height * knobs[idx]))
    }
}

private fun DrawScope.drawRockPreset(auraBrush: Brush, accent: Color) {
    // Stylized electric guitar pick + lightning bolt
    val pick = Path().apply {
        moveTo(size.width * 0.50f, size.height * 0.84f)
        cubicTo(size.width * 0.16f, size.height * 0.62f, size.width * 0.16f, size.height * 0.22f, size.width * 0.50f, size.height * 0.20f)
        cubicTo(size.width * 0.84f, size.height * 0.22f, size.width * 0.84f, size.height * 0.62f, size.width * 0.50f, size.height * 0.84f)
        close()
    }
    drawPath(pick, color = AuraFlowTokens.SurfaceElevated)
    drawPath(pick, brush = auraBrush, style = Stroke(width = 2.dp.toPx(), join = StrokeJoin.Round))
    val bolt = Path().apply {
        moveTo(size.width * 0.54f, size.height * 0.30f)
        lineTo(size.width * 0.40f, size.height * 0.52f)
        lineTo(size.width * 0.52f, size.height * 0.52f)
        lineTo(size.width * 0.45f, size.height * 0.72f)
    }
    drawPath(bolt, color = accent, style = Stroke(width = 2.2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
}

private fun DrawScope.drawJazzPreset(auraBrush: Brush) {
    // Smooth warm brass horn / saxophone curve + note dot
    val sax = Path().apply {
        moveTo(size.width * 0.34f, size.height * 0.22f)
        lineTo(size.width * 0.42f, size.height * 0.26f)
        lineTo(size.width * 0.42f, size.height * 0.68f)
        cubicTo(size.width * 0.42f, size.height * 0.84f, size.width * 0.68f, size.height * 0.84f, size.width * 0.68f, size.height * 0.64f)
        lineTo(size.width * 0.68f, size.height * 0.48f)
    }
    drawPath(sax, brush = auraBrush, style = Stroke(width = 2.6.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
    drawOval(
        color = AuraFlowTokens.BadgeLossless,
        topLeft = Offset(size.width * 0.58f, size.height * 0.40f),
        size = Size(size.width * 0.20f, size.height * 0.11f),
        style = Stroke(width = 2.dp.toPx())
    )
    drawCircle(color = AuraFlowTokens.BadgeLossless, radius = 2.dp.toPx(), center = Offset(size.width * 0.56f, size.height * 0.26f))
}

private fun DrawScope.drawPopPreset(auraBrush: Brush, accent: Color) {
    // Four-point radiant sparkle star + vinyl ring
    drawCircle(color = Color.White.copy(alpha = 0.14f), radius = size.minDimension * 0.34f, style = Stroke(width = 1.4.dp.toPx()))
    val star = Path().apply {
        val cx = size.width / 2f; val cy = size.height / 2f
        val rOut = size.minDimension * 0.36f; val rIn = size.minDimension * 0.12f
        moveTo(cx, cy - rOut)
        quadraticTo(cx + rIn * 0.4f, cy - rIn * 0.4f, cx + rOut, cy)
        quadraticTo(cx + rIn * 0.4f, cy + rIn * 0.4f, cx, cy + rOut)
        quadraticTo(cx - rIn * 0.4f, cy + rIn * 0.4f, cx - rOut, cy)
        quadraticTo(cx - rIn * 0.4f, cy - rIn * 0.4f, cx, cy - rOut)
        close()
    }
    drawPath(star, brush = auraBrush)
    drawCircle(color = accent, radius = 2.2.dp.toPx(), center = Offset(size.width * 0.78f, size.height * 0.24f))
}

private fun DrawScope.drawClassicalPreset(auraBrush: Brush) {
    // Graceful harp / violin frame with delicate strings
    val frame = Path().apply {
        moveTo(size.width * 0.30f, size.height * 0.78f)
        lineTo(size.width * 0.30f, size.height * 0.22f)
        cubicTo(size.width * 0.46f, size.height * 0.18f, size.width * 0.74f, size.height * 0.30f, size.width * 0.68f, size.height * 0.78f)
        close()
    }
    drawPath(frame, brush = auraBrush, style = Stroke(width = 2.2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
    listOf(0.42f, 0.52f, 0.60f).forEach { xf ->
        drawLine(
            color = Color.White.copy(alpha = 0.55f),
            start = Offset(size.width * xf, size.height * 0.32f),
            end = Offset(size.width * xf, size.height * 0.76f),
            strokeWidth = 1.2.dp.toPx(),
            cap = StrokeCap.Round
        )
    }
}

private fun DrawScope.drawHipHopPreset(auraBrush: Brush, accent: Color) {
    // Deep bass speaker cone & pulsing woofer ring
    val pad = size.minDimension * 0.18f
    drawRoundRect(
        color = AuraFlowTokens.SurfaceElevated,
        topLeft = Offset(pad, pad * 0.8f),
        size = Size(size.width - pad * 2f, size.height - pad * 1.6f),
        cornerRadius = CornerRadius(7.dp.toPx())
    )
    drawRoundRect(
        brush = auraBrush,
        topLeft = Offset(pad, pad * 0.8f),
        size = Size(size.width - pad * 2f, size.height - pad * 1.6f),
        cornerRadius = CornerRadius(7.dp.toPx()),
        style = Stroke(width = 1.8.dp.toPx())
    )
    drawCircle(color = accent, radius = size.minDimension * 0.20f, center = Offset(size.width / 2f, size.height * 0.56f), style = Stroke(width = 2.2.dp.toPx()))
    drawCircle(color = Color.White.copy(alpha = 0.85f), radius = size.minDimension * 0.07f, center = Offset(size.width / 2f, size.height * 0.56f))
    drawCircle(color = accent, radius = size.minDimension * 0.055f, center = Offset(size.width / 2f, size.height * 0.28f))
}

private fun DrawScope.drawBluesPreset(auraBrush: Brush, accent: Color) {
    // Acoustic soundhole & soulful sine wave
    drawCircle(color = AuraFlowTokens.SurfaceElevated, radius = size.minDimension * 0.34f)
    drawCircle(brush = auraBrush, radius = size.minDimension * 0.34f, style = Stroke(width = 2.dp.toPx()))
    drawCircle(color = accent.copy(alpha = 0.45f), radius = size.minDimension * 0.18f, style = Stroke(width = 1.5.dp.toPx()))
    val wave = Path().apply {
        moveTo(size.width * 0.14f, size.height * 0.52f)
        cubicTo(size.width * 0.34f, size.height * 0.28f, size.width * 0.66f, size.height * 0.76f, size.width * 0.86f, size.height * 0.48f)
    }
    drawPath(wave, color = Color.White.copy(alpha = 0.85f), style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round))
}

private fun DrawScope.drawElectronicPreset(auraBrush: Brush, accent: Color) {
    // Crisp synth pulse waveform inside neon frame
    val pulse = Path().apply {
        moveTo(size.width * 0.14f, size.height * 0.54f)
        lineTo(size.width * 0.28f, size.height * 0.54f)
        lineTo(size.width * 0.38f, size.height * 0.24f)
        lineTo(size.width * 0.52f, size.height * 0.76f)
        lineTo(size.width * 0.66f, size.height * 0.34f)
        lineTo(size.width * 0.76f, size.height * 0.54f)
        lineTo(size.width * 0.88f, size.height * 0.54f)
    }
    drawPath(pulse, brush = auraBrush, style = Stroke(width = 2.4.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
    drawCircle(color = accent, radius = 2.4.dp.toPx(), center = Offset(size.width * 0.38f, size.height * 0.24f))
    drawCircle(color = AuraFlowTokens.BrandViolet, radius = 2.4.dp.toPx(), center = Offset(size.width * 0.52f, size.height * 0.76f))
}

private fun DrawScope.drawMetalPreset(auraBrush: Brush) {
    // Twin sharp crest spikes in full Aura gradient
    val crest = Path().apply {
        moveTo(size.width * 0.18f, size.height * 0.74f)
        lineTo(size.width * 0.32f, size.height * 0.24f)
        lineTo(size.width * 0.50f, size.height * 0.54f)
        lineTo(size.width * 0.68f, size.height * 0.24f)
        lineTo(size.width * 0.82f, size.height * 0.74f)
    }
    drawPath(crest, brush = auraBrush, style = Stroke(width = 2.6.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Miter))
    drawLine(
        color = Color.White.copy(alpha = 0.65f),
        start = Offset(size.width * 0.26f, size.height * 0.76f),
        end = Offset(size.width * 0.74f, size.height * 0.76f),
        strokeWidth = 2.dp.toPx(),
        cap = StrokeCap.Round
    )
}

/**
 * Interactive 10-Band Vertical Graphic Equalizer matching the Aura Flow Design System.
 * Displays 100%, 50%, 0, -50%, -100% scale with 10 draggable vertical rounded-cap Aura sliders.
 */
@Composable
fun TenBandGraphicEqualizer(
    bands: List<Float>,
    onBandChange: (bandIndex: Int, newLevel: Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalAuraPalette.current
    val eqHeight = 176.dp
    val scaleLabels = listOf("100%", "50%", "0", "-50%", "-100%")

    // Animate each band smoothly when switching presets
    val animatedBands = List(10) { idx ->
        val target = bands.getOrElse(idx) { 0f }.coerceIn(-1f, 1f)
        animateFloatAsState(
            targetValue = target,
            animationSpec = tween(durationMillis = 220),
            label = "eqBand$idx"
        ).value
    }

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(eqHeight),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Left vertical level labels: 100%, 50%, 0, -50%, -100%
            Column(
                modifier = Modifier
                    .width(38.dp)
                    .fillMaxHeight()
                    .padding(vertical = 4.dp),
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalAlignment = Alignment.End
            ) {
                scaleLabels.forEach { label ->
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 9.sp,
                        color = if (label == "0") AuraFlowTokens.TextSecondary else AuraFlowTokens.TextTertiary
                    )
                }
            }

            Spacer(modifier = Modifier.width(6.dp))

            // Guide lines + 10 interactive vertical sliders
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            ) {
                // Horizontal reference gridlines at 100%, 50%, 0, -50%, -100%
                Canvas(modifier = Modifier.matchParentSize()) {
                    val padY = 10.dp.toPx()
                    val usableH = (size.height - padY * 2f).coerceAtLeast(1f)
                    listOf(0f, 0.25f, 0.5f, 0.75f, 1f).forEach { frac ->
                        val y = padY + usableH * frac
                        val isZero = frac == 0.5f
                        drawLine(
                            color = Color.White.copy(alpha = if (isZero) 0.18f else 0.06f),
                            start = Offset(0f, y),
                            end = Offset(size.width, y),
                            strokeWidth = if (isZero) 1.2.dp.toPx() else 0.8.dp.toPx()
                        )
                    }
                }

                // 10 interactive vertical sliders
                Row(
                    modifier = Modifier.matchParentSize(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    for (idx in 0 until 10) {
                        VerticalAuraEqBand(
                            value = animatedBands[idx],
                            accentColor = palette.accent,
                            onValueChange = { newVal -> onBandChange(idx, newVal) },
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Bottom frequency labels aligned directly below the 10 sliders
        Row(modifier = Modifier.fillMaxWidth()) {
            Spacer(modifier = Modifier.width(44.dp))
            Row(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                AudioDspConfig.BandLabels.forEach { freq ->
                    Text(
                        text = freq,
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 9.sp,
                        color = AuraFlowTokens.TextTertiary,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f),
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
private fun VerticalAuraEqBand(
    value: Float,
    accentColor: Color,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    fun updateAt(y: Float, height: Float) {
        if (height <= 0f) return
        val pad = 16f
        val usable = (height - pad * 2f).coerceAtLeast(1f)
        val fracFromTop = ((y - pad) / usable).coerceIn(0f, 1f)
        val level = (1f - fracFromTop * 2f).coerceIn(-1f, 1f) // +1 at top, 0 at center, -1 at bottom
        onValueChange(level)
    }

    Canvas(
        modifier = modifier
            .pointerInput(Unit) {
                detectTapGestures { offset -> updateAt(offset.y, size.height.toFloat()) }
            }
            .pointerInput(Unit) {
                detectVerticalDragGestures { change, _ ->
                    change.consume()
                    updateAt(change.position.y, size.height.toFloat())
                }
            }
    ) {
        val padY = 10.dp.toPx()
        val cx = size.width / 2f
        val topY = padY
        val bottomY = size.height - padY
        val midY = (topY + bottomY) / 2f
        val thumbY = midY - value * (midY - topY)
        val trackWidth = 3.2.dp.toPx()
        val thumbR = 5.5.dp.toPx()

        // Full vertical rail
        drawLine(
            color = Color.White.copy(alpha = 0.13f),
            start = Offset(cx, topY),
            end = Offset(cx, bottomY),
            strokeWidth = trackWidth,
            cap = StrokeCap.Round
        )

        // Active fill radiating from 0 centerline
        if (kotlin.math.abs(thumbY - midY) > 1f) {
            drawLine(
                brush = Brush.verticalGradient(
                    colors = if (value >= 0f) listOf(accentColor, AuraFlowTokens.BrandCobalt)
                    else listOf(AuraFlowTokens.BrandCobalt, AuraFlowTokens.BrandViolet),
                    startY = minOf(midY, thumbY),
                    endY = maxOf(midY, thumbY)
                ),
                start = Offset(cx, midY),
                end = Offset(cx, thumbY),
                strokeWidth = trackWidth,
                cap = StrokeCap.Round
            )
        }

        // Subtle thumb halo & crisp knob
        drawCircle(
            color = accentColor.copy(alpha = 0.28f),
            radius = thumbR * 1.55f,
            center = Offset(cx, thumbY)
        )
        drawCircle(
            color = Color.White,
            radius = thumbR,
            center = Offset(cx, thumbY)
        )
        drawCircle(
            color = accentColor,
            radius = thumbR * 0.44f,
            center = Offset(cx, thumbY)
        )
    }
}
