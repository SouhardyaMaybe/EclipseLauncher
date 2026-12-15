/*
 * Copyright 2026 Shadow
 * SPDX-License-Identifier: Apache-2.0
 *
 * Tooltip: fade + scale from anchor. 150ms show, 100ms hide.
 * Positioned relative to anchor via Popup or BoxWithConstraints.
 */
@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
package me.shadow.eclipselauncher.motion

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.offset
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.toPx
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupPositionProvider
import androidx.compose.ui.window.PopupProperties
import androidx.compose.ui.window.popupPositionProvider
import androidx.compose.material3.ExperimentalMaterial3Api
import kotlin.OptIn

@Stable
class MotionTooltipState(
    val animatable: Animatable<Float, AnimationVector1D>,
) {
    val progress: Float get() = animatable.value
    val isRunning: Boolean get() = animatable.isRunning
}

@Composable
fun rememberMotionTooltipState(visible: Boolean): MotionTooltipState {
    val animatable = remember { Animatable(if (visible) 1.0f else 0.0f) }
    val showSpec = tween<Float>(durationMillis = 150, easing = androidx.compose.animation.core.FastOutSlowInEasing)
    val hideSpec = tween<Float>(durationMillis = 100, easing = androidx.compose.animation.core.FastOutSlowInEasing)
    LaunchedEffect(visible, showSpec, hideSpec) {
        animatable.animateTo(if (visible) 1.0f else 0.0f, if (visible) showSpec else hideSpec)
    }
    return remember(animatable) { MotionTooltipState(animatable) }
}

/**
 * Tooltip with fade + scale from anchor.
 * Place inside a Popup or anchored Box.
 */
@Composable
fun MotionTooltip(
    text: String,
    visible: Boolean,
    state: MotionTooltipState = rememberMotionTooltipState(visible),
    modifier: Modifier = Modifier,
) {
    val alpha = state.progress
    val scale = 0.8f + 0.2f * state.progress

    Box(
        modifier = modifier
            .graphicsLayer {
                this.alpha = alpha
                scaleX = scale
                scaleY = scale
                transformOrigin = androidx.compose.ui.graphics.TransformOrigin(0.5f, 1f)
            }
            .padding(horizontal = 12.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .background(
                    color = MaterialTheme.colorScheme.inverseSurface,
                    shape = RoundedCornerShape(8.dp),
                ),
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.labelMedium.copy(
                    color = MaterialTheme.colorScheme.inverseOnSurface,
                ),
                textAlign = TextAlign.Center,
            )
        }
    }
}

/**
 * Popup-based tooltip that positions itself relative to an anchor.
 * Uses a Popup for proper positioning above/below the anchor.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MotionTooltipPopup(
    text: String,
    visible: Boolean,
    state: MotionTooltipState = rememberMotionTooltipState(visible),
    anchorBounds: Rect,
    preferAbove: Boolean = true,
    modifier: Modifier = Modifier,
) {
    if (!visible) return

    val density = androidx.compose.ui.platform.LocalDensity.current
    val anchorCenterX = ((anchorBounds.left + anchorBounds.right) / 2).toFloat()
    val anchorTop = anchorBounds.top.toFloat()
    val anchorBottom = anchorBounds.bottom.toFloat()
    val tooltipOffsetY = if (preferAbove) {
        -anchorTop - 8.dp.toPx(density)
    } else {
        anchorBottom + 8.dp.toPx(density)
    }
    val popupWidth = 200.dp.toPx(density)

    Popup(
        onDismissRequest = {},
        popupPositionProvider = PopupPositionProvider { windowSize ->
            Offset(
                x = (anchorCenterX - popupWidth / 2).toInt(),
                y = tooltipOffsetY.toInt(),
            )
        },
        popupProperties = PopupProperties(
            focusable = false,
            clippingEnabled = false,
        ),
    ) {
        androidx.compose.foundation.layout.Box(
            modifier = Modifier
                .graphicsLayer {
                    this.alpha = state.progress
                    val scale = 0.8f + 0.2f * state.progress
                    scaleX = scale
                    scaleY = scale
                    transformOrigin = androidx.compose.ui.graphics.TransformOrigin(0.5f, 1f)
                }
                .padding(horizontal = 12.dp, vertical = 8.dp)
                .size(popupWidth, androidx.compose.ui.unit.Dp.Unspecified),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                modifier = Modifier
                    .background(
                        color = MaterialTheme.colorScheme.inverseSurface,
                        shape = RoundedCornerShape(8.dp),
                    ),
            ) {
                Text(
                    text = text,
                    style = MaterialTheme.typography.labelMedium.copy(
                        color = MaterialTheme.colorScheme.inverseOnSurface,
                    ),
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

/**
 * Convenience wrapper that creates a tooltip anchored to a composable.
 * Usage: TooltipAnchor(anchor = { MyButton(...) }) { MotionTooltip(...) }
 */
@Composable
fun TooltipAnchor(
    preferAbove: Boolean = true,
    content: @Composable () -> Unit,
    tooltip: @Composable (Rect) -> Unit,
) {
    var anchorBounds by remember { mutableStateOf(Rect.Zero) }

    Box(
        modifier = Modifier
            .onGloballyPositioned { coords ->
                val bounds = coords.boundsInRoot()
                anchorBounds = Rect(
                    left = bounds.left.toInt(),
                    top = bounds.top.toInt(),
                    right = bounds.right.toInt(),
                    bottom = bounds.bottom.toInt(),
                )
            },
    ) {
        content()
        if (anchorBounds != Rect.Zero) {
            tooltip(anchorBounds)
        }
    }
}