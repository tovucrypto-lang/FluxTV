package com.vutx.fluxtv.core.designsystem.component

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.vutx.fluxtv.core.designsystem.icon.FluxIconStyle
import com.vutx.fluxtv.core.designsystem.icon.FluxIcons
import com.vutx.fluxtv.core.designsystem.theme.AuraFlowTokens
import com.vutx.fluxtv.core.designsystem.theme.LocalAuraPalette
import kotlin.math.roundToInt

/**
 * Canonical Aura Flow section heading used across Settings ("Sleep timer", "Filter audio files"),
 * Audio Effects ("Graphic equalizer"), and Track Picker ("Tracks list can choose").
 */
@Composable
fun AuraSectionHeader(
    title: String,
    modifier: Modifier = Modifier
) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleMedium,
        color = AuraFlowTokens.TextSecondary,
        modifier = modifier.padding(start = 4.dp)
    )
}

/**
 * OLED Glass search bar with leading search icon and instant clear button.
 */
@Composable
fun AuraSearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier
) {
    val accent = LocalAuraPalette.current.accent
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = modifier.fillMaxWidth(),
        singleLine = true,
        placeholder = {
            Text(
                text = placeholder,
                style = MaterialTheme.typography.bodyMedium,
                color = AuraFlowTokens.TextTertiary
            )
        },
        leadingIcon = {
            Icon(
                imageVector = FluxIcons.search(FluxIconStyle.LINE),
                contentDescription = null,
                tint = AuraFlowTokens.TextSecondary,
                modifier = Modifier.size(20.dp)
            )
        },
        trailingIcon = if (query.isNotEmpty()) {
            {
                IconButton(onClick = { onQueryChange("") }) {
                    Text(
                        text = "✕",
                        style = MaterialTheme.typography.bodyMedium,
                        color = AuraFlowTokens.TextSecondary
                    )
                }
            }
        } else null,
        shape = RoundedCornerShape(AuraFlowTokens.RadiusCard),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = accent,
            unfocusedBorderColor = AuraFlowTokens.GlassBorder,
            focusedContainerColor = AuraFlowTokens.GlassSurface,
            unfocusedContainerColor = AuraFlowTokens.GlassSurface,
            focusedTextColor = AuraFlowTokens.TextPrimary,
            unfocusedTextColor = AuraFlowTokens.TextPrimary,
            cursorColor = accent
        )
    )
}

/**
 * Canonical Aura Flow Modal Bottom Sheet with SurfaceElevated OLED card, 24dp top radii,
 * and translucent 40x4dp pill drag handle.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AuraBottomSheet(
    onDismissRequest: () -> Unit,
    content: @Composable ColumnScope.() -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        sheetState = sheetState,
        containerColor = AuraFlowTokens.SurfaceElevated,
        contentColor = AuraFlowTokens.TextPrimary,
        shape = RoundedCornerShape(
            topStart = AuraFlowTokens.RadiusSheet,
            topEnd = AuraFlowTokens.RadiusSheet
        ),
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(top = 12.dp, bottom = 6.dp)
                    .size(width = 40.dp, height = 4.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.24f))
            )
        },
        content = content
    )
}

/**
 * Dark elevated glass overflow menu anchored to a vertical More (⋮) action button.
 */
@Composable
fun AuraMoreMenu(
    expanded: Boolean,
    onDismissRequest: () -> Unit,
    content: @Composable ColumnScope.() -> Unit
) {
    DropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismissRequest,
        containerColor = AuraFlowTokens.SurfaceElevated,
        shape = RoundedCornerShape(AuraFlowTokens.RadiusCard),
        border = BorderStroke(1.dp, AuraFlowTokens.GlassBorder),
        content = content
    )
}

/**
 * Standard icon + text row inside [AuraMoreMenu] with optional accent status badge.
 */
@Composable
fun AuraMoreMenuItem(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    iconTint: Color = AuraFlowTokens.TextPrimary,
    trailingBadge: String? = null
) {
    DropdownMenuItem(
        text = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodyMedium,
                    color = AuraFlowTokens.TextPrimary
                )
                if (!trailingBadge.isNullOrBlank()) {
                    Text(
                        text = trailingBadge,
                        style = MaterialTheme.typography.labelSmall,
                        color = LocalAuraPalette.current.accent
                    )
                }
            }
        },
        leadingIcon = {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(20.dp)
            )
        },
        onClick = onClick
    )
}

/**
 * Swipe horizontally left on a track/card row to reveal a centered icon-only coral Delete action.
 */
@Composable
fun AuraSwipeRevealDeleteRow(
    key: Any,
    onDelete: () -> Unit,
    deleteContentDescription: String,
    modifier: Modifier = Modifier,
    revealWidth: Dp = 72.dp,
    content: @Composable (isSwipedOpen: Boolean, closeSwipe: () -> Unit) -> Unit
) {
    val density = LocalDensity.current
    val revealWidthPx = with(density) { revealWidth.toPx() }
    var rawOffsetPx by remember(key) { mutableFloatStateOf(0f) }
    var isDragging by remember(key) { mutableStateOf(false) }

    val animatedOffsetPx by animateFloatAsState(
        targetValue = rawOffsetPx,
        animationSpec = tween(durationMillis = if (isDragging) 0 else 220),
        label = "auraSwipeRevealOffset"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(AuraFlowTokens.RadiusCard))
    ) {
        // Revealed Delete Action behind the right edge (icon only)
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(AuraFlowTokens.SemanticError.copy(alpha = 0.20f))
                .border(
                    width = 1.dp,
                    color = AuraFlowTokens.SemanticError.copy(alpha = 0.36f),
                    shape = RoundedCornerShape(AuraFlowTokens.RadiusCard)
                ),
            contentAlignment = Alignment.CenterEnd
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .width(revealWidth)
                    .clickable {
                        rawOffsetPx = 0f
                        onDelete()
                    },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = FluxIcons.delete(FluxIconStyle.SOLID),
                    contentDescription = deleteContentDescription,
                    tint = AuraFlowTokens.SemanticError,
                    modifier = Modifier.size(22.dp)
                )
            }
        }

        // Foreground draggable card surface
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .offset { IntOffset(animatedOffsetPx.roundToInt(), 0) }
                .background(
                    AuraFlowTokens.SurfaceElevated,
                    RoundedCornerShape(AuraFlowTokens.RadiusCard)
                )
                .pointerInput(key) {
                    detectHorizontalDragGestures(
                        onDragStart = { isDragging = true },
                        onDragEnd = {
                            isDragging = false
                            rawOffsetPx = if (rawOffsetPx < -revealWidthPx * 0.4f) -revealWidthPx else 0f
                        },
                        onDragCancel = {
                            isDragging = false
                            rawOffsetPx = if (rawOffsetPx < -revealWidthPx * 0.4f) -revealWidthPx else 0f
                        },
                        onHorizontalDrag = { change, dragAmount ->
                            change.consume()
                            rawOffsetPx = (rawOffsetPx + dragAmount).coerceIn(-revealWidthPx, 0f)
                        }
                    )
                }
        ) {
            content(rawOffsetPx < -4f) { rawOffsetPx = 0f }
        }
    }
}
