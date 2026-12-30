package com.vutx.fluxtv.core.designsystem.component

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vutx.fluxtv.core.designsystem.theme.AuraFlowTokens
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

private val AuraEase = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)
private val AuraOvershoot = CubicBezierEasing(0.34f, 1.42f, 0.64f, 1f)

// Exact vector paths from Logo/FluxTX_Logo_White&FullAura.py (1120x320 lockup coordinates)
private object FluxVectorPaths {
    const val CANVAS_W = 1120f
    const val CANVAS_H = 320f

    const val NOTE_CX = 107.09f
    const val NOTE_CY = 239.01f
    const val NOTE_R = 30.99f

    const val STEM_PATH =
        "M 153.09 249.18 L 153.09 118.28 A 68.28 68.28 0 0 1 221.37 50 L 291.74 50 " +
            "A 20.66 20.66 0 0 1 291.74 91.32 L 221.37 91.32 A 26.96 26.96 0 0 0 194.41 118.28 " +
            "L 194.41 249.18 A 20.66 20.66 0 0 1 153.09 249.18 Z"

    const val BEAT_X = 210.55f
    const val BEAT_Y = 139.42f
    const val BEAT_W = 73.6f
    const val BEAT_H = 41.32f
    const val BEAT_R = 20.66f

    val WORDMARK_GLYPHS = listOf(
        // l
        "M 330.4 68.75 A 18.75 18.75 0 0 1 367.9 68.75 L 367.9 251.25 A 18.75 18.75 0 0 1 330.4 251.25 Z",
        // u
        "M 393.9 130.75 A 18.75 18.75 0 0 1 431.4 130.75 L 431.4 199 A 34.5 37 0 0 0 500.4 199 " +
            "L 500.4 130.75 A 18.75 18.75 0 0 1 537.9 130.75 L 537.9 251.25 A 18.75 18.75 0 0 1 500.4 251.25 " +
            "L 500.4 248 C 489.9 262.5 476.9 273 456.4 273 C 421.9 273 393.9 239.85 393.9 199 Z",
        // x
        "M 564.31 141.81 A 18 18 0 0 1 591.49 118.19 L 630.9 163.56 L 670.31 118.19 " +
            "A 18 18 0 0 1 697.49 141.81 L 654.75 191 L 697.49 240.19 A 18 18 0 0 1 670.31 263.81 " +
            "L 630.9 218.44 L 591.49 263.81 A 18 18 0 0 1 564.31 240.19 L 607.06 191 Z",
        // T
        "M 716.65 50 L 837.15 50 A 18.75 18.75 0 0 1 837.15 87.5 L 795.65 87.5 " +
            "L 795.65 251.25 A 18.75 18.75 0 0 1 758.15 251.25 L 758.15 87.5 L 716.65 87.5 " +
            "A 18.75 18.75 0 0 1 716.65 50 Z",
        // V
        "M 867.09 74.72 A 18.25 18.25 0 0 1 901.21 61.78 L 950.23 190.97 A 5 5 0 0 0 959.58 190.97 " +
            "L 1008.59 61.78 A 18.25 18.25 0 0 1 1042.71 74.72 L 971.96 261.22 A 18.25 18.25 0 0 1 937.84 261.22 Z"
    )
}

/**
 * Minimal 5.0-second choreographed Aura Flow Splash Screen.
 * Focuses purely on kinetic logo animation, ambient OLED lighting, and the compact copyright footer.
 */
@Composable
fun AuraSplashScreen(
    copyrightText: String,
    onSplashFinished: () -> Unit,
    modifier: Modifier = Modifier,
    durationMs: Long = 5000L,
    footerBadge: (@Composable () -> Unit)? = null
) {
    val stemPath = remember { PathParser().parsePathString(FluxVectorPaths.STEM_PATH).toPath() }
    val wordPaths = remember {
        FluxVectorPaths.WORDMARK_GLYPHS.map { PathParser().parsePathString(it).toPath() }
    }

    val ambientBloom = remember { Animatable(0f) }
    val rippleProgress = remember { Animatable(0f) }
    val notePop = remember { Animatable(0f) }
    val stemProgress = remember { Animatable(0f) }
    val beatProgress = remember { Animatable(0f) }
    val haloVisibility = remember { Animatable(0f) }
    val haloPhase = remember { Animatable(0f) }
    val lockupShift = remember { Animatable(0f) }
    val glyphReveals = remember { List(5) { Animatable(0f) } }
    val sheenProgress = remember { Animatable(-0.35f) }
    val copyrightAlpha = remember { Animatable(0f) }
    val exitProgress = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        launch {
            haloPhase.animateTo(1f, tween(durationMillis = durationMs.toInt(), easing = LinearEasing))
        }

        // Phase 1 (0..1100ms): Ambient OLED Aura glow blooms + sonic ripples + F note-head pop
        launch {
            ambientBloom.animateTo(1f, tween(durationMillis = 1200, easing = AuraEase))
        }
        launch {
            rippleProgress.animateTo(1f, tween(durationMillis = 1800, easing = FastOutSlowInEasing))
        }
        launch {
            delay(140)
            notePop.animateTo(1f, tween(durationMillis = 620, easing = AuraOvershoot))
        }

        // Phase 2 (380..1650ms): F stem sweeps up, beat pill glides out, centered 360° halo pulses & fades cleanly
        launch {
            delay(380)
            stemProgress.animateTo(1f, tween(durationMillis = 720, easing = AuraEase))
        }
        launch {
            delay(700)
            beatProgress.animateTo(1f, tween(durationMillis = 560, easing = AuraOvershoot))
        }
        launch {
            delay(440)
            haloVisibility.animateTo(1f, tween(durationMillis = 480, easing = AuraEase))
            delay(360)
            haloVisibility.animateTo(0f, tween(durationMillis = 380, easing = FastOutSlowInEasing))
        }

        // Phase 3 (1550..2750ms): F mark glides left while "luxTV" cascades into exact horizontal lockup
        launch {
            delay(1550)
            lockupShift.animateTo(1f, tween(durationMillis = 820, easing = AuraEase))
        }
        glyphReveals.forEachIndexed { index, anim ->
            launch {
                delay(1780L + index * 110L)
                anim.animateTo(1f, tween(durationMillis = 560, easing = AuraEase))
            }
        }

        // Phase 4 (2100..4400ms): Dual specular glass sheen passes + compact copyright line fades in
        launch {
            delay(2450)
            sheenProgress.animateTo(1.35f, tween(durationMillis = 920, easing = FastOutSlowInEasing))
            delay(320)
            sheenProgress.snapTo(-0.35f)
            sheenProgress.animateTo(1.35f, tween(durationMillis = 880, easing = FastOutSlowInEasing))
        }
        launch {
            delay(2050)
            copyrightAlpha.animateTo(1f, tween(durationMillis = 760, easing = AuraEase))
        }

        // Phase 5 (4550..5000ms): Seamless depth-lift exit into Main Screen
        delay((durationMs - 450L).coerceAtLeast(1800L))
        exitProgress.animateTo(1f, tween(durationMillis = 450, easing = FastOutSlowInEasing))
        onSplashFinished()
    }

    val exitAlpha = 1f - exitProgress.value
    val exitScale = 1f + exitProgress.value * 0.04f

    Box(
        modifier = modifier
            .fillMaxSize()
            .graphicsLayer {
                alpha = exitAlpha
                scaleX = exitScale
                scaleY = exitScale
            }
            .background(AuraFlowTokens.BackgroundOled)
    ) {
        // Adaptive Ambient OLED Aura Glow + Sonic Ripple Background
        Canvas(modifier = Modifier.fillMaxSize()) {
            val bloom = ambientBloom.value
            val cx = size.width * 0.5f
            val cy = size.height * 0.48f

            if (bloom > 0.001f) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            AuraFlowTokens.BrandCobalt.copy(alpha = 0.36f * bloom),
                            AuraFlowTokens.BrandSky.copy(alpha = 0.15f * bloom),
                            Color.Transparent
                        ),
                        center = Offset(cx - size.width * 0.14f, cy - size.height * 0.03f),
                        radius = size.maxDimension * (0.48f + 0.14f * bloom)
                    ),
                    radius = size.maxDimension * 0.64f,
                    center = Offset(cx - size.width * 0.14f, cy - size.height * 0.03f)
                )

                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            AuraFlowTokens.BrandViolet.copy(alpha = 0.30f * bloom),
                            Color.Transparent
                        ),
                        center = Offset(cx + size.width * 0.18f, cy + size.height * 0.05f),
                        radius = size.maxDimension * 0.54f
                    ),
                    radius = size.maxDimension * 0.56f,
                    center = Offset(cx + size.width * 0.18f, cy + size.height * 0.05f)
                )
            }

            // Expanding dual sonic ripple rings
            val rip = rippleProgress.value
            if (rip in 0.01f..0.99f) {
                drawCircle(
                    color = AuraFlowTokens.BrandSky.copy(alpha = (1f - rip) * 0.28f),
                    radius = 38.dp.toPx() + rip * size.minDimension * 0.50f,
                    center = Offset(cx, cy),
                    style = Stroke(width = 1.6.dp.toPx())
                )
                val secondRip = ((rip - 0.18f) / 0.82f).coerceIn(0f, 1f)
                if (secondRip > 0f) {
                    drawCircle(
                        color = AuraFlowTokens.BrandViolet.copy(alpha = (1f - secondRip) * 0.22f),
                        radius = 30.dp.toPx() + secondRip * size.minDimension * 0.38f,
                        center = Offset(cx, cy),
                        style = Stroke(width = 1.2.dp.toPx())
                    )
                }
            }
        }

        // Foreground: Pure Centered Kinetic Logo + Copyright Footer
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 28.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.weight(1f))

            // Animated Full Aura Vector Logo Lockup + Dead-Center 360° Halo
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(168.dp),
                contentAlignment = Alignment.Center
            ) {
                // 360-degree rounded-cap micro-visualizer halo centered precisely on the F emblem
                Canvas(modifier = Modifier.size(172.dp)) {
                    val haloAlpha = haloVisibility.value
                    if (haloAlpha > 0.01f) {
                        val bars = 36
                        val phase = haloPhase.value * 14f
                        val cx = size.width / 2f
                        val cy = size.height / 2f
                        val baseR = 58.dp.toPx()
                        for (i in 0 until bars) {
                            val theta = (i.toFloat() / bars) * (2.0 * PI) - PI / 2.0
                            val wave = 0.28f + 0.48f * abs(sin(phase + i * 0.42f)) +
                                0.24f * abs(cos(phase * 1.4f - i * 0.28f))
                            val len = 4.dp.toPx() + wave * 15.dp.toPx()
                            val cosT = cos(theta).toFloat()
                            val sinT = sin(theta).toFloat()
                            drawLine(
                                color = if (i % 2 == 0) AuraFlowTokens.BrandSky.copy(alpha = haloAlpha * (0.30f + wave * 0.55f))
                                else AuraFlowTokens.BrandViolet.copy(alpha = haloAlpha * (0.26f + wave * 0.50f)),
                                start = Offset(cx + cosT * baseR, cy + sinT * baseR),
                                end = Offset(cx + cosT * (baseR + len), cy + sinT * (baseR + len)),
                                strokeWidth = 2.6.dp.toPx(),
                                cap = StrokeCap.Round
                            )
                        }
                    }
                }

                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(104.dp)
                        .graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)
                ) {
                    val scaleFactor = minOf(
                        size.width / FluxVectorPaths.CANVAS_W,
                        size.height / FluxVectorPaths.CANVAS_H
                    )
                    val offsetX = (size.width - FluxVectorPaths.CANVAS_W * scaleFactor) / 2f
                    val offsetY = (size.height - FluxVectorPaths.CANVAS_H * scaleFactor) / 2f

                    val auraBrush = Brush.linearGradient(
                        0.0f to AuraFlowTokens.BrandCobalt,
                        0.486f to AuraFlowTokens.BrandSky,
                        1.0f to AuraFlowTokens.BrandViolet,
                        start = Offset(100.1f, 280f),
                        end = Offset(1023.9f, 40f)
                    )

                    val fCenterShiftX = (1f - lockupShift.value) * 365f

                    translate(left = offsetX, top = offsetY) {
                        scale(scale = scaleFactor, pivot = Offset.Zero) {
                            // 1. Animated Minimal Modular F Mark
                            translate(left = fCenterShiftX, top = 0f) {
                                val noteS = notePop.value.coerceAtLeast(0f)
                                if (noteS > 0.01f) {
                                    scale(
                                        scale = noteS,
                                        pivot = Offset(FluxVectorPaths.NOTE_CX, FluxVectorPaths.NOTE_CY)
                                    ) {
                                        drawCircle(
                                            brush = auraBrush,
                                            radius = FluxVectorPaths.NOTE_R,
                                            center = Offset(FluxVectorPaths.NOTE_CX, FluxVectorPaths.NOTE_CY),
                                            alpha = noteS.coerceIn(0f, 1f)
                                        )
                                    }
                                }

                                val stemP = stemProgress.value
                                if (stemP > 0.01f) {
                                    translate(left = 0f, top = (1f - stemP) * 44f) {
                                        scale(
                                            scaleX = 0.88f + 0.12f * stemP,
                                            scaleY = 0.42f + 0.58f * stemP,
                                            pivot = Offset(174f, 265f)
                                        ) {
                                            drawPath(
                                                path = stemPath,
                                                brush = auraBrush,
                                                alpha = stemP.coerceIn(0f, 1f)
                                            )
                                        }
                                    }
                                }

                                val beatP = beatProgress.value
                                if (beatP > 0.01f) {
                                    val slideX = (1f - beatP.coerceIn(0f, 1.15f)) * -48f
                                    translate(left = slideX, top = 0f) {
                                        drawRoundRect(
                                            brush = auraBrush,
                                            topLeft = Offset(FluxVectorPaths.BEAT_X, FluxVectorPaths.BEAT_Y),
                                            size = Size(
                                                width = FluxVectorPaths.BEAT_W * (0.45f + 0.55f * beatP.coerceAtLeast(0f)),
                                                height = FluxVectorPaths.BEAT_H
                                            ),
                                            cornerRadius = CornerRadius(FluxVectorPaths.BEAT_R, FluxVectorPaths.BEAT_R),
                                            alpha = beatP.coerceIn(0f, 1f)
                                        )
                                    }
                                }
                            }

                            // 2. Cascading "luxTV" Wordmark Glyphs
                            wordPaths.forEachIndexed { idx, glyphPath ->
                                val reveal = glyphReveals[idx].value
                                if (reveal > 0.01f) {
                                    translate(left = (1f - reveal) * 28f, top = (1f - reveal) * 10f) {
                                        drawPath(
                                            path = glyphPath,
                                            brush = auraBrush,
                                            alpha = reveal.coerceIn(0f, 1f)
                                        )
                                    }
                                }
                            }

                            // 3. Diagonal Specular Light Sheen Sweep across full lockup
                            val sheen = sheenProgress.value
                            if (sheen in -0.25f..1.25f) {
                                val sheenX = sheen * FluxVectorPaths.CANVAS_W
                                drawRect(
                                    brush = Brush.linearGradient(
                                        colors = listOf(
                                            Color.Transparent,
                                            Color.White.copy(alpha = 0.28f),
                                            Color.Transparent
                                        ),
                                        start = Offset(sheenX - 130f, 0f),
                                        end = Offset(sheenX + 130f, FluxVectorPaths.CANVAS_H)
                                    ),
                                    size = Size(FluxVectorPaths.CANVAS_W, FluxVectorPaths.CANVAS_H),
                                    blendMode = BlendMode.SrcAtop
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            // Compact Copyright Footer Only
            Row(
                modifier = Modifier.graphicsLayer { alpha = copyrightAlpha.value },
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                footerBadge?.invoke()
                Text(
                    text = copyrightText,
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontFamily = FontFamily.SansSerif,
                        fontWeight = FontWeight.Medium,
                        fontSize = 11.sp,
                        lineHeight = 14.sp,
                        letterSpacing = (-0.2).sp
                    ),
                    color = AuraFlowTokens.TextTertiary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
