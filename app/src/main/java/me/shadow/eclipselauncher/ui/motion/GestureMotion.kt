/*
 * Copyright 2026 Shadow
 * SPDX-License-Identifier: Apache-2.0
 *
 * Direct horizontal manipulation. Every delta stops settling motion and snaps
 * to the finger; release chooses a semantic target, then uses GESTURE_RELEASE
 * (or SnapSpec under reduced motion). Draggable owns cancellation on dispose.
 */
package me.shadow.eclipselauncher.ui.motion

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.foundation.gestures.DraggableState
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import kotlinx.coroutines.launch

@Stable
class MotionSwipeState internal constructor(
    internal val animatable: Animatable<Float, AnimationVector1D>,
    internal val draggableState: DraggableState,
) {
    val offset: Float get() = animatable.value
    val isRunning: Boolean get() = animatable.isRunning
    var isDragging: Boolean by mutableStateOf(false)
        private set

    fun updateBounds(minimum: Float, maximum: Float) {
        animatable.updateBounds(minimum, maximum)
    }

    internal fun dragStarted() {
        isDragging = true
    }

    internal fun dragStopped() {
        isDragging = false
    }
}

@Composable
fun rememberMotionSwipeState(): MotionSwipeState {
    val animatable = remember { Animatable(0.0f) }
    val scope = rememberCoroutineScope()
    val draggableState = rememberDraggableState { delta ->
        scope.launch {
            animatable.stop()
            animatable.snapTo(animatable.value + delta)
        }
    }
    return remember(animatable, draggableState) {
        MotionSwipeState(animatable, draggableState)
    }
}

/**
 * Follows horizontal input directly. [onRelease] returns the target offset;
 * the helper performs the role-based settle and updates dragging state.
 */
fun Modifier.motionHorizontalDrag(
    state: MotionSwipeState,
    enabled: Boolean = true,
    onRelease: (offset: Float, velocity: Float) -> Float,
): Modifier = composed {
    val settleSpec = motionSpec<Float>(MotionRole.GESTURE_RELEASE)
    draggable(
        state = state.draggableState,
        orientation = Orientation.Horizontal,
        enabled = enabled,
        onDragStarted = { state.dragStarted() },
        onDragStopped = { velocity ->
            val target = onRelease(state.offset, velocity)
            state.animatable.animateTo(target, settleSpec)
            state.dragStopped()
        },
    )
}
