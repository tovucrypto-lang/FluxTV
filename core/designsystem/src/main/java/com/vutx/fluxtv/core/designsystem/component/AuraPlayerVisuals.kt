package com.vutx.fluxtv.core.designsystem.component

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.vutx.fluxtv.core.designsystem.icon.FluxIconStyle
import com.vutx.fluxtv.core.designsystem.icon.FluxIcons
import com.vutx.fluxtv.core.designsystem.theme.AuraFlowTokens
import com.vutx.fluxtv.core.designsystem.theme.LocalAuraPalette
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

/**
 * 60/120fps spinning CD disc with concentric micro-grooves, specular light sheen,
 * frosted center hub, and 360-degree rounded-cap audio visualizer.
 * Rotation is applied inside graphicsLayer to avoid Compose recomposition per frame.
 */
@Composable
fun SpinningCdWithVisualizer(
    isPlaying: Boolean,
    modifier: Modifier = Modifier,
    stageSize: Dp = 256.dp,
    discSize: Dp = 178.dp,
    showVisualizer: Boolean = true,
    artwork: ImageBitmap? = null,
    amplitudes: FloatArray? = null
) {
    val palette = LocalAuraPalette.current
    var rotationDeg by remember { mutableFloatStateOf(0f) }
    var animTimeSec by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(isPlaying) {
        var lastNanos = 0L
        while (true) {
            withFrameNanos { frameNanos ->
                if (lastNanos != 0L) {
                    val dt = (frameNanos - lastNanos) / 1_000_000_000f
                    animTimeSec += dt
                    if (isPlaying) {
                        rotationDeg = (rotationDeg + dt * 22f) % 360f
                    }
                }
                lastNanos = frameNanos
            }
        }
    }

    Box(
        modifier = modifier.size(stageSize),
        contentAlignment = Alignment.Center
    ) {
        // 360-degree rounded-cap audio visualizer
        if (showVisualizer) {
            Canvas(modifier = Modifier.size(stageSize)) {
                val barCount = 56
                val cx = size.width / 2f
                val cy = size.height / 2f
                val baseRadius = (discSize.toPx() / 2f) + 8.dp.toPx()
                val maxBarLen = 22.dp.toPx()

                for (i in 0 until barCount) {
                    val theta = (i.toFloat() / barCount) * (2.0 * PI) - PI / 2.0
                    val amp = when {
                        !isPlaying -> 0.10f
                        amplitudes != null && amplitudes.isNotEmpty() -> amplitudes[i % amplitudes.size].coerceIn(0.08f, 1f)
                        else -> (0.24f + 0.42f * abs(sin(animTimeSec * 2.8f + i * 0.35f)) +
                            0.34f * abs(cos(animTimeSec * 4.1f - i * 0.22f))).coerceIn(0.12f, 1f)
                    }
                    val barLen = 5.dp.toPx() + amp * maxBarLen
                    val cosT = cos(theta).toFloat()
                    val sinT = sin(theta).toFloat()

                    drawLine(
                        color = if (isPlaying) palette.accent.copy(alpha = 0.45f + amp * 0.55f)
                        else Color.White.copy(alpha = 0.22f),
                        start = Offset(cx + cosT * baseRadius, cy + sinT * baseRadius),
                        end = Offset(cx + cosT * (baseRadius + barLen), cy + sinT * (baseRadius + barLen)),
                        strokeWidth = 3.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                }
            }
        }

        // Spinning CD Disc (renders real track/video artwork when available, else default Aura gradient)
        Box(
            modifier = Modifier
                .size(discSize)
                .graphicsLayer { rotationZ = rotationDeg }
                .clip(CircleShape)
                .border(1.dp, Color.White.copy(alpha = 0.22f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            if (artwork != null) {
                Image(
                    bitmap = artwork,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(CircleShape)
                )
            }
            Canvas(modifier = Modifier.size(discSize)) {
                val r = size.minDimension / 2f
                val center = Offset(r, r)

                // Default Aura artwork sweep only when no real track/video thumbnail exists
                if (artwork == null) {
                    drawCircle(
                        brush = Brush.sweepGradient(
                            colors = listOf(
                                AuraFlowTokens.BrandCobalt,
                                palette.accent,
                                AuraFlowTokens.BrandViolet,
                                palette.clampedAmbient,
                                AuraFlowTokens.BrandCobalt
                            ),
                            center = center
                        ),
                        radius = r
                    )
                }

                // Concentric micro-grooves
                var grooveR = r * 0.36f
                while (grooveR < r * 0.96f) {
                    drawCircle(
                        color = Color.White.copy(alpha = if (artwork != null) 0.045f else 0.055f),
                        radius = grooveR,
                        center = center,
                        style = Stroke(width = 0.8.dp.toPx())
                    )
                    grooveR += 4.5.dp.toPx()
                }

                // Specular diagonal sheen
                drawCircle(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color.White.copy(alpha = if (artwork != null) 0.14f else 0.22f),
                            Color.Transparent,
                            Color.Transparent,
                            Color.White.copy(alpha = if (artwork != null) 0.10f else 0.14f)
                        ),
                        start = Offset.Zero,
                        end = Offset(size.width, size.height)
                    ),
                    radius = r
                )

                // Frosted glass center hub
                drawCircle(
                    color = Color(0x9E0F131C),
                    radius = r * 0.28f,
                    center = center
                )
                drawCircle(
                    color = Color.White.copy(alpha = 0.32f),
                    radius = r * 0.28f,
                    center = center,
                    style = Stroke(width = 1.4.dp.toPx())
                )
                drawCircle(
                    color = AuraFlowTokens.BackgroundOled,
                    radius = r * 0.10f,
                    center = center
                )
            }
        }
    }
}

/**
 * Rounded-cap pill waveform scrubber with per-bar Haptic Tick feedback.
 */
@Composable
fun RoundedWaveformScrubber(
    progress: Float,
    onProgressChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    amplitudes: List<Float> = DefaultWaveformAmplitudes
) {
    val palette = LocalAuraPalette.current
    val haptic = LocalHapticFeedback.current
    var lastHapticBar by remember { mutableIntStateOf(-1) }

    fun updateAt(x: Float, width: Float) {
        if (width <= 0f) return
        val clamped = (x / width).coerceIn(0f, 1f)
        val barIdx = (clamped * amplitudes.size).toInt().coerceIn(0, amplitudes.lastIndex)
        if (barIdx != lastHapticBar) {
            lastHapticBar = barIdx
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        }
        onProgressChange(clamped)
    }

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(44.dp)
            .pointerInput(amplitudes) {
                detectTapGestures { offset -> updateAt(offset.x, size.width.toFloat()) }
            }
            .pointerInput(amplitudes) {
                detectHorizontalDragGestures { change, _ ->
                    change.consume()
                    updateAt(change.position.x, size.width.toFloat())
                }
            }
    ) {
        val count = amplitudes.size
        val step = size.width / count
        val barWidth = (step * 0.54f).coerceIn(2.dp.toPx(), 3.6.dp.toPx())
        val midY = size.height / 2f

        for (i in 0 until count) {
            val x = i * step + step / 2f
            val h = (amplitudes[i].coerceIn(0.14f, 1f) * (size.height - 8.dp.toPx())).coerceAtLeast(4.dp.toPx())
            val played = (i.toFloat() / count) <= progress

            drawLine(
                color = if (played) palette.accent else Color.White.copy(alpha = 0.22f),
                start = Offset(x, midY - h / 2f),
                end = Offset(x, midY + h / 2f),
                strokeWidth = barWidth,
                cap = StrokeCap.Round
            )
        }
    }
}

@Composable
fun FloatingAuraMiniPlayer(
    title: String,
    subtitle: String,
    isPlaying: Boolean,
    progress: Float,
    onPlayPauseClick: () -> Unit,
    onNextClick: () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    artwork: ImageBitmap? = null
) {
    val palette = LocalAuraPalette.current

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(CircleShape)
            .background(AuraFlowTokens.GlassSurfaceStrong)
            .border(1.dp, AuraFlowTokens.GlassBorderStrong, CircleShape)
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 8.dp, end = 8.dp, top = 7.dp, bottom = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            SpinningCdWithVisualizer(
                isPlaying = isPlaying,
                stageSize = 40.dp,
                discSize = 38.dp,
                showVisualizer = false,
                artwork = artwork
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = AuraFlowTokens.TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = AuraFlowTokens.TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            IconButton(onClick = onPlayPauseClick, modifier = Modifier.size(36.dp)) {
                Icon(
                    imageVector = if (isPlaying) FluxIcons.pause(FluxIconStyle.SOLID) else FluxIcons.play(FluxIconStyle.SOLID),
                    contentDescription = if (isPlaying) "Pause" else "Play",
                    tint = AuraFlowTokens.TextPrimary
                )
            }
            IconButton(onClick = onNextClick, modifier = Modifier.size(36.dp)) {
                Icon(
                    imageVector = FluxIcons.skipNext(FluxIconStyle.SOLID),
                    contentDescription = "Next",
                    tint = AuraFlowTokens.TextPrimary
                )
            }
        }

        // Thin ambient progress line
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .height(2.dp)
                .background(Color.White.copy(alpha = 0.12f))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(progress.coerceIn(0f, 1f))
                    .height(2.dp)
                    .background(
                        Brush.horizontalGradient(
                            listOf(AuraFlowTokens.BrandCobalt, palette.accent, AuraFlowTokens.BrandViolet)
                        )
                    )
            )
        }
    }
}

val DefaultWaveformAmplitudes: List<Float> = List(64) { i ->
    val wave = sin(i * 0.29) * 0.35 + cos(i * 0.67) * 0.25 + 0.52
    val env = sin((i.toDouble() / 64.0) * PI)
    (wave * (0.45 + env * 0.58)).toFloat().coerceIn(0.16f, 0.96f)
}
