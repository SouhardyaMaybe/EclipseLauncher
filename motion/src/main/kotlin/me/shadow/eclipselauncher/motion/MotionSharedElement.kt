/*
 * Copyright 2026 Shadow
 * SPDX-License-Identifier: Apache-2.0
 *
 * Shared element transition: morphs bounds + crossfades between two states.
 * Used for card→detail, thumbnail→full image, tab indicator morph.
 */
package me.shadow.eclipselauncher.motion

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.VectorConverters
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import kotlin.math.max

@Stable
class MotionSharedElementState internal constructor(
    internal val progressAnimatable: Animatable<Float, AnimationVector1D>,
    internal val boundsAnimatable: Animatable<Rect, VectorConverters.RectToVector>,
) {
    val progress: Float get() = progressAnimatable.value
    val bounds: Rect get() = boundsAnimatable.value
    val isRunning: Boolean get() = progressAnimatable.isRunning || boundsAnimatable.isRunning
}

@Composable
fun rememberMotionSharedElementState(
    targetBounds: Rect,
    visible: Boolean,
): MotionSharedElementState {
    val progressAnimatable = remember { Animatable(if (visible) 1.0f else 0.0f) }
    val boundsAnimatable = remember { Animatable(targetBounds) }
    val spec = tween(durationMillis = 350, easing = androidx.compose.animation.core.FastOutSlowInEasing)

    LaunchedEffect(visible, targetBounds, spec) {
        progressAnimatable.animateTo(if (visible) 1.0f else 0.0f, spec)
        boundsAnimatable.animateTo(targetBounds, spec)
    }

    return remember(progressAnimatable, boundsAnimatable) {
        MotionSharedElementState(progressAnimatable, boundsAnimatable)
    }
}

/**
 * Morphs a shared element between two bounds + crossfades content.
 * Usage:
 *   val state = rememberMotionSharedElementState(targetBounds, isDetailVisible)
 *   Box(
 *       modifier = Modifier
 *           .size(state.bounds)
 *           .motionSharedElement(state, startContent, endContent)
 *   )
 */
fun Modifier.motionSharedElement(
    state: MotionSharedElementState,
    startContent: @Composable () -> androidx.compose.ui.Unit,
    endContent: @Composable () -> androidx.compose.ui.Unit,
): Modifier = composed {
    val bounds = state.bounds
    val progress = state.progress

    graphicsLayer {
        // Animate position and size
        translationX = bounds.left.toFloat()
        translationY = bounds.top.toFloat()
        scaleX = if (bounds.width > 0) bounds.width / max(this.size.width, 1f) else 1f
        scaleY = if (bounds.height > 0) bounds.height / max(this.size.height, 1f) else 1f
    }
    .then(
        Modifier
            .size(bounds.width.toDp(), bounds.height.toDp())
            .clip(androidx.compose.foundation.shape.RoundedCornerShape(12.dp))
    )
    .then(
        androidx.compose.ui.Modifier
            .graphicsLayer {
                // Crossfade content
                this.alpha = progress
            }
            .then(
                androidx.compose.foundation.layout.Box(
                    modifier = androidx.compose.ui.Modifier
                        .fillMaxSize()
                        .graphicsLayer { this.alpha = 1f - progress }
                ) { startContent() }
            )
            .then(
                androidx.compose.foundation.layout.Box(
                    modifier = androidx.compose.ui.Modifier
                        .fillMaxSize()
                        .graphicsLayer { this.alpha = progress }
                ) { endContent() }
            )
    )
}