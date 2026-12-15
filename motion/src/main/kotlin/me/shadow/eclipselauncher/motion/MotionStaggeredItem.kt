/*
 * Copyright 2026 Shadow
 * SPDX-License-Identifier: Apache-2.0
 *
 * Staggered list-item entrance: fade in while sliding upward.
 * One shared progress value drives both alpha and translation.
 */
package me.shadow.eclipselauncher.motion

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

@Stable
class MotionStaggeredItemState internal constructor(
    internal val animatable: Animatable<Float, AnimationVector1D>,
) {
    val progress: Float get() = animatable.value
    val isRunning: Boolean get() = animatable.isRunning
}

/**
 * Starts at transparent and 32dp below the final position, then fades and
 * slides into place after a capped, index-based delay.
 */
@Composable
fun rememberMotionStaggeredItemState(
    index: Int,
    values: MotionValues = MotionValues(),
): MotionStaggeredItemState {
    val safeIndex = index.coerceAtLeast(0)
    val animatable = remember { Animatable(0.0f) }
    val spec = motionSpec<Float>(MotionRole.EXPAND, values)

    LaunchedEffect(safeIndex, spec) {
        delay((safeIndex * 35L).coerceAtMost(420L))
        animatable.animateTo(1.0f, spec)
    }

    return remember(animatable) { MotionStaggeredItemState(animatable) }
}

/** Applies the fade-and-slide entrance without handling input. */
fun Modifier.motionStaggeredItem(state: MotionStaggeredItemState): Modifier = graphicsLayer {
    val progress = state.progress
    alpha = progress
    translationY = (1.0f - progress) * 32.dp.toPx()
}
