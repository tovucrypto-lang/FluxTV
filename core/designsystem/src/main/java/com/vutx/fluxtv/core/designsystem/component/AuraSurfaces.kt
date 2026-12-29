package com.vutx.fluxtv.core.designsystem.component

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.vutx.fluxtv.core.designsystem.theme.AuraFlowTokens
import com.vutx.fluxtv.core.designsystem.theme.LocalAuraIntensity
import com.vutx.fluxtv.core.designsystem.theme.LocalAuraPalette
import com.vutx.fluxtv.core.model.VideoDisplayMode

@Composable
fun AuraAmbientBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val palette = LocalAuraPalette.current
    val intensity = LocalAuraIntensity.current

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(AuraFlowTokens.BackgroundOled)
            .drawBehind {
                if (intensity > 0.01f) {
                    drawRect(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                palette.clampedAmbient.copy(alpha = 0.88f * intensity),
                                Color.Transparent
                            ),
                            center = Offset(size.width * 0.5f, size.height * 0.22f),
                            radius = size.maxDimension * 0.72f
                        )
                    )
                    drawRect(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                palette.secondaryAmbient.copy(alpha = 0.24f * intensity),
                                Color.Transparent
                            ),
                            center = Offset(size.width * 0.85f, size.height * 0.72f),
                            radius = size.maxDimension * 0.55f
                        )
                    )
                }
            },
        content = content
    )
}

@Composable
fun AuraGlassCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(AuraFlowTokens.RadiusCard),
    content: @Composable BoxScope.() -> Unit
) {
    Surface(
        modifier = modifier,
        shape = shape,
        color = AuraFlowTokens.GlassSurface,
        border = BorderStroke(1.dp, AuraFlowTokens.GlassBorder)
    ) {
        Box(content = content)
    }
}

@Composable
fun AuraFilterPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bgColor = if (selected) AuraFlowTokens.TextPrimary else AuraFlowTokens.GlassSurface
    val textColor = if (selected) AuraFlowTokens.BackgroundOled else AuraFlowTokens.TextSecondary
    val borderColor = if (selected) Color.Transparent else AuraFlowTokens.GlassBorder

    Box(
        modifier = modifier
            .clip(CircleShape)
            .background(bgColor)
            .border(1.dp, borderColor, CircleShape)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 7.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            color = textColor
        )
    }
}

enum class AuraBadgeTone {
    LOSSLESS,
    VIDEO,
    OPUS,
    NEUTRAL
}

@Composable
fun AuraFormatBadge(
    text: String,
    tone: AuraBadgeTone = AuraBadgeTone.NEUTRAL,
    modifier: Modifier = Modifier
) {
    val (bg, fg, border) = when (tone) {
        AuraBadgeTone.LOSSLESS -> Triple(
            AuraFlowTokens.BadgeLossless.copy(alpha = 0.15f),
            Color(0xFFFBD37D),
            AuraFlowTokens.BadgeLossless.copy(alpha = 0.34f)
        )
        AuraBadgeTone.VIDEO -> Triple(
            AuraFlowTokens.BadgeVideo.copy(alpha = 0.15f),
            Color(0xFF7EE0FF),
            AuraFlowTokens.BadgeVideo.copy(alpha = 0.34f)
        )
        AuraBadgeTone.OPUS -> Triple(
            AuraFlowTokens.BadgeOpus.copy(alpha = 0.16f),
            Color(0xFFC4B5FD),
            AuraFlowTokens.BadgeOpus.copy(alpha = 0.34f)
        )
        AuraBadgeTone.NEUTRAL -> Triple(
            AuraFlowTokens.GlassSurface,
            AuraFlowTokens.TextSecondary,
            AuraFlowTokens.GlassBorder
        )
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(bg)
            .border(1.dp, border, RoundedCornerShape(6.dp))
            .padding(horizontal = 7.dp, vertical = 3.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = fg
        )
    }
}

/**
 * Frosted Audio | Video mode switch.
 * Spec rule: Render strictly for VIDEO media files; never display on pure AUDIO tracks.
 */
@Composable
fun AudioVideoModeToggle(
    mode: VideoDisplayMode,
    onModeChange: (VideoDisplayMode) -> Unit,
    modifier: Modifier = Modifier,
    audioLabel: String = "Audio",
    videoLabel: String = "Video"
) {
    Row(
        modifier = modifier
            .clip(CircleShape)
            .background(AuraFlowTokens.GlassSurface)
            .border(1.dp, AuraFlowTokens.GlassBorderStrong, CircleShape)
            .padding(3.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        listOf(
            VideoDisplayMode.AUDIO_ONLY to audioLabel,
            VideoDisplayMode.VIDEO to videoLabel
        ).forEach { (itemMode, label) ->
            val selected = mode == itemMode
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .then(
                        if (selected) Modifier.background(AuraFlowTokens.BrandGradientBrush)
                        else Modifier
                    )
                    .clickable { onModeChange(itemMode) }
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.SemiBold,
                    color = if (selected) Color.White else AuraFlowTokens.TextSecondary
                )
            }
        }
    }
}

/**
 * Aura Flow slim pill slider matching `tidySlider` in DesignSystem.html:
 * 4dp rounded-cap track, subtle translucent rail, Aura accent fill, and 16dp circular glowing thumb.
 */
@Composable
fun AuraSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
    enabled: Boolean = true
) {
    val palette = LocalAuraPalette.current
    val span = (valueRange.endInclusive - valueRange.start).coerceAtLeast(0.0001f)
    val fraction = ((value - valueRange.start) / span).coerceIn(0f, 1f)

    fun updateAt(x: Float, width: Float) {
        if (!enabled || width <= 0f) return
        val pad = 10f
        val usable = (width - pad * 2f).coerceAtLeast(1f)
        val newFraction = ((x - pad) / usable).coerceIn(0f, 1f)
        onValueChange(valueRange.start + newFraction * span)
    }

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(34.dp)
            .pointerInput(enabled, valueRange) {
                detectTapGestures { offset -> updateAt(offset.x, size.width.toFloat()) }
            }
            .pointerInput(enabled, valueRange) {
                detectHorizontalDragGestures { change, _ ->
                    change.consume()
                    updateAt(change.position.x, size.width.toFloat())
                }
            }
    ) {
        val thumbR = 8.dp.toPx()
        val trackStroke = 4.dp.toPx()
        val startX = thumbR
        val endX = size.width - thumbR
        val centerY = size.height / 2f
        val activeX = startX + (endX - startX) * fraction
        val alphaMul = if (enabled) 1f else 0.4f

        // Inactive rounded track
        drawLine(
            color = Color.White.copy(alpha = 0.14f * alphaMul),
            start = Offset(startX, centerY),
            end = Offset(endX, centerY),
            strokeWidth = trackStroke,
            cap = StrokeCap.Round
        )

        // Active Aura gradient track
        if (activeX > startX) {
            drawLine(
                brush = Brush.horizontalGradient(
                    colors = listOf(AuraFlowTokens.BrandCobalt, palette.accent),
                    startX = startX,
                    endX = endX
                ),
                start = Offset(startX, centerY),
                end = Offset(activeX, centerY),
                strokeWidth = trackStroke,
                cap = StrokeCap.Round,
                alpha = alphaMul
            )
        }

        // Soft ambient halo behind thumb
        drawCircle(
            color = palette.accent.copy(alpha = 0.28f * alphaMul),
            radius = thumbR * 1.65f,
            center = Offset(activeX, centerY)
        )

        // Crisp circular thumb
        drawCircle(
            color = Color.White.copy(alpha = alphaMul),
            radius = thumbR,
            center = Offset(activeX, centerY)
        )
        drawCircle(
            color = palette.accent.copy(alpha = alphaMul),
            radius = thumbR * 0.42f,
            center = Offset(activeX, centerY)
        )
    }
}

/**
 * Aura Flow pill toggle switch matching `.toggle-switch` in DesignSystem.html (44×24dp).
 */
@Composable
fun AuraToggleSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val trackColor by animateColorAsState(
        targetValue = if (checked) AuraFlowTokens.BrandCobalt else Color.White.copy(alpha = 0.15f),
        animationSpec = tween(durationMillis = 180),
        label = "toggleTrack"
    )
    val thumbOffset by animateDpAsState(
        targetValue = if (checked) 20.dp else 0.dp,
        animationSpec = tween(durationMillis = 180),
        label = "toggleThumb"
    )

    Box(
        modifier = modifier
            .size(width = 44.dp, height = 24.dp)
            .clip(CircleShape)
            .background(trackColor)
            .border(
                width = 1.dp,
                color = if (checked) AuraFlowTokens.BrandSky.copy(alpha = 0.55f) else AuraFlowTokens.GlassBorder,
                shape = CircleShape
            )
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) { onCheckedChange(!checked) }
            .padding(3.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Box(
            modifier = Modifier
                .offset(x = thumbOffset)
                .size(18.dp)
                .clip(CircleShape)
                .background(Color.White)
        )
    }
}

/**
 * Aura Flow circular radio indicator (22dp) with glowing ring and animated inner dot.
 */
@Composable
fun AuraRadioButton(
    selected: Boolean,
    modifier: Modifier = Modifier
) {
    val palette = LocalAuraPalette.current
    val ringColor by animateColorAsState(
        targetValue = if (selected) palette.accent else AuraFlowTokens.GlassBorderStrong,
        animationSpec = tween(durationMillis = 180),
        label = "radioRing"
    )
    val fillAlpha by animateFloatAsState(
        targetValue = if (selected) 0.18f else 0f,
        animationSpec = tween(durationMillis = 180),
        label = "radioFill"
    )
    val dotSize by animateDpAsState(
        targetValue = if (selected) 10.dp else 0.dp,
        animationSpec = tween(durationMillis = 180),
        label = "radioDot"
    )

    Box(
        modifier = modifier
            .size(22.dp)
            .clip(CircleShape)
            .background(palette.accent.copy(alpha = fillAlpha))
            .border(width = 2.dp, color = ringColor, shape = CircleShape),
        contentAlignment = Alignment.Center
    ) {
        if (dotSize > 0.dp) {
            Box(
                modifier = Modifier
                    .size(dotSize)
                    .clip(CircleShape)
                    .background(palette.accent)
            )
        }
    }
}

/**
 * Selectable frosted glass option card paired with AuraRadioButton.
 */
@Composable
fun AuraRadioOptionCard(
    title: String,
    description: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalAuraPalette.current
    val borderColor by animateColorAsState(
        targetValue = if (selected) palette.accent.copy(alpha = 0.65f) else AuraFlowTokens.GlassBorder,
        animationSpec = tween(durationMillis = 180),
        label = "radioCardBorder"
    )
    val containerColor by animateColorAsState(
        targetValue = if (selected) palette.clampedAmbient.copy(alpha = 0.32f) else AuraFlowTokens.GlassSurface,
        animationSpec = tween(durationMillis = 180),
        label = "radioCardBg"
    )

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(AuraFlowTokens.RadiusCard))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(AuraFlowTokens.RadiusCard),
        color = containerColor,
        border = BorderStroke(if (selected) 1.4.dp else 1.dp, borderColor)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = AuraFlowTokens.TextPrimary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = AuraFlowTokens.TextSecondary
                )
            }
            AuraRadioButton(
                selected = selected,
                modifier = Modifier.padding(top = 2.dp)
            )
        }
    }
}
