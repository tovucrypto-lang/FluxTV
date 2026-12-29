package com.vutx.fluxtv.core.designsystem.illustration

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.vutx.fluxtv.core.designsystem.component.AuraGlassCard
import com.vutx.fluxtv.core.designsystem.theme.AuraFlowTokens

enum class AuraIllustrationType {
    EMPTY_SEARCH,
    FOLDER_EMPTY,
    PLAYLISTS_EMPTY,
    FILE_ERROR,
    SAVE_CONFIRM,
    SUCCESS
}

@Composable
fun AuraIllustration(
    type: AuraIllustrationType,
    modifier: Modifier = Modifier.size(width = 180.dp, height = 128.dp)
) {
    val auraBrush = Brush.linearGradient(
        0.0f to AuraFlowTokens.BrandCobalt,
        0.486f to AuraFlowTokens.BrandSky,
        1.0f to AuraFlowTokens.BrandViolet
    )

    Canvas(modifier = modifier) {
        when (type) {
            AuraIllustrationType.EMPTY_SEARCH -> drawEmptySearch(auraBrush)
            AuraIllustrationType.FOLDER_EMPTY -> drawFolderEmpty(auraBrush)
            AuraIllustrationType.PLAYLISTS_EMPTY -> drawPlaylistsEmpty(auraBrush)
            AuraIllustrationType.FILE_ERROR -> drawFileError()
            AuraIllustrationType.SAVE_CONFIRM -> drawSaveConfirm(auraBrush)
            AuraIllustrationType.SUCCESS -> drawSuccess(auraBrush)
        }
    }
}

@Composable
fun AuraStateCard(
    type: AuraIllustrationType,
    title: String,
    description: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null
) {
    AuraGlassCard(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(AuraFlowTokens.Space4),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(AuraFlowTokens.Space2)
        ) {
            AuraIllustration(type = type)
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = AuraFlowTokens.TextPrimary,
                textAlign = TextAlign.Center
            )
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = AuraFlowTokens.TextSecondary,
                textAlign = TextAlign.Center
            )
            if (actionLabel != null && onActionClick != null) {
                Spacer(modifier = Modifier.height(AuraFlowTokens.Space1))
                Button(
                    onClick = onActionClick,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = when (type) {
                            AuraIllustrationType.FILE_ERROR -> AuraFlowTokens.SemanticError.copy(alpha = 0.22f)
                            AuraIllustrationType.SUCCESS -> AuraFlowTokens.SemanticSuccess.copy(alpha = 0.22f)
                            else -> AuraFlowTokens.BrandCobalt
                        },
                        contentColor = AuraFlowTokens.TextPrimary
                    )
                ) {
                    Text(text = actionLabel, style = MaterialTheme.typography.labelMedium)
                }
            }
        }
    }
}

private fun DrawScope.drawEmptySearch(auraBrush: Brush) {
    val cx = size.width * 0.48f
    val cy = size.height * 0.46f
    val radius = size.minDimension * 0.24f

    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(AuraFlowTokens.BrandSky.copy(alpha = 0.24f), Color.Transparent),
            center = Offset(cx, cy),
            radius = size.minDimension * 0.6f
        ),
        radius = size.minDimension * 0.6f,
        center = Offset(cx, cy)
    )

    // Muted background waveform bars
    listOf(0.16f to 0.28f, 0.23f to 0.44f, 0.77f to 0.36f, 0.84f to 0.24f).forEach { (xf, hf) ->
        val x = size.width * xf
        val half = size.height * hf * 0.5f
        drawLine(
            color = Color.White.copy(alpha = 0.16f),
            start = Offset(x, cy - half),
            end = Offset(x, cy + half),
            strokeWidth = 4.dp.toPx(),
            cap = StrokeCap.Round
        )
    }

    drawCircle(
        color = AuraFlowTokens.SurfaceElevated.copy(alpha = 0.85f),
        radius = radius,
        center = Offset(cx, cy)
    )
    drawCircle(
        brush = auraBrush,
        radius = radius,
        center = Offset(cx, cy),
        style = Stroke(width = 3.dp.toPx())
    )
    drawLine(
        color = AuraFlowTokens.TextSecondary.copy(alpha = 0.65f),
        start = Offset(cx - radius * 0.45f, cy),
        end = Offset(cx + radius * 0.45f, cy),
        strokeWidth = 2.dp.toPx(),
        cap = StrokeCap.Round,
        pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f))
    )
    drawLine(
        brush = auraBrush,
        start = Offset(cx + radius * 0.72f, cy + radius * 0.72f),
        end = Offset(cx + radius * 1.4f, cy + radius * 1.4f),
        strokeWidth = 5.5.dp.toPx(),
        cap = StrokeCap.Round
    )
}

private fun DrawScope.drawFolderEmpty(auraBrush: Brush) {
    val w = size.width * 0.56f
    val h = size.height * 0.48f
    val left = (size.width - w) / 2f
    val top = size.height * 0.32f

    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(AuraFlowTokens.BrandCobalt.copy(alpha = 0.24f), Color.Transparent),
            center = Offset(size.width / 2f, size.height * 0.54f),
            radius = size.minDimension * 0.62f
        )
    )

    drawRoundRect(
        color = AuraFlowTokens.SurfaceElevated,
        topLeft = Offset(left, top),
        size = Size(w, h),
        cornerRadius = CornerRadius(14.dp.toPx())
    )
    drawRoundRect(
        brush = auraBrush,
        topLeft = Offset(left, top),
        size = Size(w, h),
        cornerRadius = CornerRadius(14.dp.toPx()),
        style = Stroke(width = 2.dp.toPx())
    )

    // Quiet rounded wave bars rising out of empty folder
    val midX = size.width / 2f
    val waveY = top - 6.dp.toPx()
    listOf(-12f to 6f, -4f to 11f, 4f to 9f, 12f to 5f).forEach { (dx, half) ->
        drawLine(
            color = AuraFlowTokens.BrandSky.copy(alpha = 0.75f),
            start = Offset(midX + dx.dp.toPx(), waveY - half.dp.toPx()),
            end = Offset(midX + dx.dp.toPx(), waveY + half.dp.toPx()),
            strokeWidth = 2.5.dp.toPx(),
            cap = StrokeCap.Round
        )
    }

    drawRoundRect(
        color = Color.White.copy(alpha = 0.09f),
        topLeft = Offset(left - 4.dp.toPx(), top + h * 0.34f),
        size = Size(w + 8.dp.toPx(), h * 0.66f),
        cornerRadius = CornerRadius(12.dp.toPx())
    )
}

private fun DrawScope.drawPlaylistsEmpty(auraBrush: Brush) {
    val cardW = size.width * 0.56f
    val cardH = size.height * 0.62f
    val left = size.width * 0.17f
    val top = size.height * 0.20f

    // Soft Cobalt-Violet ambient glow
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                AuraFlowTokens.BrandViolet.copy(alpha = 0.24f),
                AuraFlowTokens.BrandSky.copy(alpha = 0.10f),
                Color.Transparent
            ),
            center = Offset(size.width * 0.52f, size.height * 0.50f),
            radius = size.minDimension * 0.64f
        )
    )

    // Back stacked ghost card
    drawRoundRect(
        color = Color.White.copy(alpha = 0.05f),
        topLeft = Offset(left + 10.dp.toPx(), top - 7.dp.toPx()),
        size = Size(cardW, cardH),
        cornerRadius = CornerRadius(14.dp.toPx())
    )

    // Main frosted playlist card
    drawRoundRect(
        color = AuraFlowTokens.SurfaceElevated,
        topLeft = Offset(left, top),
        size = Size(cardW, cardH),
        cornerRadius = CornerRadius(14.dp.toPx())
    )
    drawRoundRect(
        brush = auraBrush,
        topLeft = Offset(left, top),
        size = Size(cardW, cardH),
        cornerRadius = CornerRadius(14.dp.toPx()),
        alpha = 0.55f,
        style = Stroke(width = 1.8.dp.toPx())
    )

    // Empty playlist rows (3 rounded lines)
    val rowX1 = left + 14.dp.toPx()
    listOf(
        Triple(0.28f, 0.58f, 0.72f),
        Triple(0.50f, 0.44f, 0.42f),
        Triple(0.72f, 0.34f, 0.24f)
    ).forEach { (yf, wf, alphaVal) ->
        val y = top + cardH * yf
        drawLine(
            color = AuraFlowTokens.TextPrimary.copy(alpha = alphaVal),
            start = Offset(rowX1, y),
            end = Offset(rowX1 + cardW * wf, y),
            strokeWidth = 3.2.dp.toPx(),
            cap = StrokeCap.Round
        )
    }

    // Floating Aura Music Note / Create Badge orb
    val bx = left + cardW - 2.dp.toPx()
    val by = top + cardH - 12.dp.toPx()
    val br = 20.dp.toPx()
    drawCircle(color = AuraFlowTokens.BackgroundDeep, radius = br, center = Offset(bx, by))
    drawCircle(brush = auraBrush, radius = br, center = Offset(bx, by), style = Stroke(width = 2.6.dp.toPx()))

    // Crisp musical note glyph inside orb
    drawCircle(
        color = AuraFlowTokens.BrandSky,
        radius = 4.dp.toPx(),
        center = Offset(bx - 3.dp.toPx(), by + 5.dp.toPx())
    )
    val noteStem = Path().apply {
        moveTo(bx + 0.8.dp.toPx(), by + 4.5.dp.toPx())
        lineTo(bx + 0.8.dp.toPx(), by - 7.dp.toPx())
        lineTo(bx + 7.dp.toPx(), by - 9.dp.toPx())
    }
    drawPath(
        path = noteStem,
        color = Color.White,
        style = Stroke(width = 2.2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
    )

    // Subtle floating sparkles
    drawCircle(
        color = AuraFlowTokens.BrandSky.copy(alpha = 0.85f),
        radius = 2.6.dp.toPx(),
        center = Offset(left + cardW + 18.dp.toPx(), top + 8.dp.toPx())
    )
    drawCircle(
        color = AuraFlowTokens.BrandViolet.copy(alpha = 0.75f),
        radius = 2.dp.toPx(),
        center = Offset(left - 12.dp.toPx(), top + cardH * 0.68f)
    )
}

private fun DrawScope.drawFileError() {
    val cx = size.width * 0.47f
    val cy = size.height * 0.50f
    val r = size.minDimension * 0.30f

    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(AuraFlowTokens.SemanticError.copy(alpha = 0.25f), Color.Transparent),
            center = Offset(cx, cy),
            radius = size.minDimension * 0.62f
        )
    )
    drawCircle(color = AuraFlowTokens.SurfaceCard, radius = r, center = Offset(cx, cy))
    drawCircle(
        color = Color.White.copy(alpha = 0.2f),
        radius = r,
        center = Offset(cx, cy),
        style = Stroke(width = 2.dp.toPx())
    )
    drawCircle(color = AuraFlowTokens.BackgroundOled, radius = r * 0.26f, center = Offset(cx, cy))

    // Crack line
    val crack = Path().apply {
        moveTo(cx, cy - r)
        lineTo(cx - 5.dp.toPx(), cy - r * 0.55f)
        lineTo(cx + 4.dp.toPx(), cy - r * 0.35f)
        lineTo(cx - 2.dp.toPx(), cy - r * 0.22f)
    }
    drawPath(
        path = crack,
        color = AuraFlowTokens.SemanticError,
        style = Stroke(width = 2.2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
    )

    // Alert badge
    val bx = cx + r * 0.85f
    val by = cy + r * 0.62f
    val br = 15.dp.toPx()
    drawCircle(color = Color(0xFF1A1015), radius = br, center = Offset(bx, by))
    drawCircle(
        color = AuraFlowTokens.SemanticError,
        radius = br,
        center = Offset(bx, by),
        style = Stroke(width = 2.2.dp.toPx())
    )
    drawLine(
        color = AuraFlowTokens.SemanticError,
        start = Offset(bx, by - 5.dp.toPx()),
        end = Offset(bx, by + 1.5.dp.toPx()),
        strokeWidth = 2.4.dp.toPx(),
        cap = StrokeCap.Round
    )
    drawCircle(color = AuraFlowTokens.SemanticError, radius = 1.6.dp.toPx(), center = Offset(bx, by + 6.dp.toPx()))
}

private fun DrawScope.drawSaveConfirm(auraBrush: Brush) {
    val cardW = size.width * 0.56f
    val cardH = size.height * 0.58f
    val left = size.width * 0.19f
    val top = size.height * 0.21f

    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(AuraFlowTokens.BadgeLossless.copy(alpha = 0.20f), Color.Transparent),
            center = Offset(size.width * 0.5f, size.height * 0.5f),
            radius = size.minDimension * 0.62f
        )
    )
    drawRoundRect(
        color = AuraFlowTokens.SurfaceElevated,
        topLeft = Offset(left, top),
        size = Size(cardW, cardH),
        cornerRadius = CornerRadius(14.dp.toPx())
    )
    drawRoundRect(
        color = Color.White.copy(alpha = 0.16f),
        topLeft = Offset(left, top),
        size = Size(cardW, cardH),
        cornerRadius = CornerRadius(14.dp.toPx()),
        style = Stroke(width = 1.6.dp.toPx())
    )
    drawCircle(
        brush = auraBrush,
        radius = 11.dp.toPx(),
        center = Offset(left + 22.dp.toPx(), top + 24.dp.toPx()),
        alpha = 0.75f
    )
    drawLine(
        color = AuraFlowTokens.TextPrimary.copy(alpha = 0.85f),
        start = Offset(left + 40.dp.toPx(), top + 20.dp.toPx()),
        end = Offset(left + cardW - 14.dp.toPx(), top + 20.dp.toPx()),
        strokeWidth = 3.5.dp.toPx(),
        cap = StrokeCap.Round
    )
    drawLine(
        color = AuraFlowTokens.TextSecondary.copy(alpha = 0.55f),
        start = Offset(left + 40.dp.toPx(), top + 30.dp.toPx()),
        end = Offset(left + cardW - 28.dp.toPx(), top + 30.dp.toPx()),
        strokeWidth = 2.8.dp.toPx(),
        cap = StrokeCap.Round
    )

    // Save badge orb
    val bx = left + cardW - 4.dp.toPx()
    val by = top + cardH - 10.dp.toPx()
    val br = 19.dp.toPx()
    drawCircle(color = AuraFlowTokens.BackgroundDeep, radius = br, center = Offset(bx, by))
    drawCircle(brush = auraBrush, radius = br, center = Offset(bx, by), style = Stroke(width = 2.5.dp.toPx()))
    drawRoundRect(
        color = Color.White,
        topLeft = Offset(bx - 7.dp.toPx(), by - 7.dp.toPx()),
        size = Size(14.dp.toPx(), 14.dp.toPx()),
        cornerRadius = CornerRadius(2.5.dp.toPx()),
        style = Stroke(width = 1.8.dp.toPx())
    )
}

private fun DrawScope.drawSuccess(auraBrush: Brush) {
    val cx = size.width / 2f
    val cy = size.height / 2f
    val r = size.minDimension * 0.29f

    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(AuraFlowTokens.SemanticSuccess.copy(alpha = 0.25f), Color.Transparent),
            center = Offset(cx, cy),
            radius = size.minDimension * 0.64f
        )
    )
    drawCircle(
        brush = auraBrush,
        radius = r * 1.32f,
        center = Offset(cx, cy),
        alpha = 0.35f,
        style = Stroke(width = 1.5.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 10f)))
    )
    drawCircle(color = AuraFlowTokens.SurfaceElevated, radius = r, center = Offset(cx, cy))
    drawCircle(color = AuraFlowTokens.SemanticSuccess.copy(alpha = 0.14f), radius = r * 0.78f, center = Offset(cx, cy))
    drawCircle(brush = auraBrush, radius = r, center = Offset(cx, cy), style = Stroke(width = 3.dp.toPx()))

    val check = Path().apply {
        moveTo(cx - r * 0.36f, cy + r * 0.02f)
        lineTo(cx - r * 0.08f, cy + r * 0.30f)
        lineTo(cx + r * 0.40f, cy - r * 0.26f)
    }
    drawPath(
        path = check,
        color = AuraFlowTokens.SemanticSuccess,
        style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
    )
    drawCircle(color = AuraFlowTokens.SemanticSuccess, radius = 3.dp.toPx(), center = Offset(cx + r * 1.35f, cy - r * 0.85f))
    drawCircle(color = AuraFlowTokens.BrandSky, radius = 2.4.dp.toPx(), center = Offset(cx - r * 1.35f, cy - r * 0.72f))
}
