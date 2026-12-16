/*
 * Copyright 2026 Shadow
 * SPDX-License-Identifier: Apache-2.0
 *
 * Staggered list-item entrance: fade in while sliding upward.
 * One shared progress value drives both alpha and translation.
 */
package me.shadow.eclipselauncher.motion

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

@Stable
class MotionStaggeredItemState internal constructor(
    internal val progressState: State<Float>,
) {
    val progress: Float get() = progressState.value
    val isRunning: Boolean get() = progress < 1.0f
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
    val visible = remember { mutableStateOf(false) }
    val spec = motionSpec<Float>(MotionRole.EXPAND, values)
    val progressState = animateFloatAsState(
        targetValue = if (visible.value) 1.0f else 0.0f,
        animationSpec = spec,
        label = "staggeredItemEntrance",
    )

    LaunchedEffect(safeIndex) {
        delay((safeIndex * 35L).coerceAtMost(420L))
        visible.value = true
    }

    return remember(progressState) { MotionStaggeredItemState(progressState) }
}

/** Applies the fade-and-slide entrance without handling input. */
fun Modifier.motionStaggeredItem(state: MotionStaggeredItemState): Modifier = graphicsLayer {
    val progress = state.progress
    alpha = progress
    translationY = (1.0f - progress) * 32.dp.toPx()
}
