/*
 * Copyright 2026 Shadow
 * SPDX-License-Identifier: Apache-2.0
 *
 * Expand-in-place: grows the same element instead of swapping.
 * Uses EXPAND role with spring for natural feel.
 */
package me.shadow.eclipselauncher.motion

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.spring
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.graphicsLayer
import kotlin.math.sqrt

@Stable
class MotionExpandState internal constructor(
    internal val animatable: Animatable<Float, AnimationVector1D>,
) {
    val scale: Float get() = animatable.value
    val isRunning: Boolean get() = animatable.isRunning
}

/**
 * Expands an element in place from 0 to 1 (or custom range).
 * Unlike crossfade, the SAME element grows - user's eye never loses it.
 */
@Composable
fun rememberMotionExpandState(
    expanded: Boolean,
    values: MotionValues = MotionValues(),
): MotionExpandState {
    val animatable = remember { Animatable(if (expanded) 1.0f else 0.0f) }
    val spec = motionSpec<Float>(MotionRole.EXPAND, values)
    LaunchedEffect(expanded, spec) {
        animatable.animateTo(if (expanded) 1.0f else 0.0f, spec)
    }
    return remember(animatable) { MotionExpandState(animatable) }
}

/**
 * Applies scale transform for expand-in-place animation.
 * Use with [Modifier.clip] if content shouldn't overflow during expansion.
 */
fun Modifier.motionExpand(state: MotionExpandState): Modifier = graphicsLayer {
    scaleX = state.scale
    scaleY = state.scale
    transformOrigin = androidx.compose.ui.graphics.TransformOrigin.Center
}

/**
 * Convenience modifier that remembers state internally.
 */
@Composable
fun Modifier.motionExpand(
    expanded: Boolean,
    values: MotionValues = MotionValues(),
): Modifier = composed {
    val state = rememberMotionExpandState(expanded)
    motionExpand(state)
}

/**
 * Spring spec for expand with overshoot (anticipation + settle).
 * Squash-stretch feel: slight overshoot past 1.0 then settle.
 */
internal val MotionExpandSpring: androidx.compose.animation.core.SpringSpec<Float> = spring(
    dampingRatio = 0.85f,  // Slightly underdamped for life
    stiffness = 1800f,     // Snappy but not stiff
)