/*
 * Copyright 2026 Shadow
 * SPDX-License-Identifier: Apache-2.0
 *
 * Gesture-driven motion helpers: drag, swipe, bottom sheet, pull-to-refresh.
 * All follow the finger directly; release settles with spring physics.
 */
package me.shadow.eclipselauncher.ui.motion

import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.SnapSpec
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.Spring
import androidx.compose.foundation.gestures.DraggableState
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import kotlinx.coroutines.launch

/**
 * Creates a draggable state with an Animatable for spring-back on release.
 */
@Composable
fun rememberGestureDraggableState(
    initialOffset: Float = 0f,
    triggerDistance: Dp = rememberMotionTheme().gestures.swipeTriggerDp.toDp(),
): DraggableState {
    return rememberDraggableState(
        initialOffset = initialOffset,
        threshold = triggerDistance,
        orientation = androidx.compose.foundation.gestures.Orientation.Horizontal,
    )
}

private fun Float.toDp(): Dp = androidx.compose.ui.unit.Dp(this)

/**
 * Modifier for horizontal swipe-to-trigger (swipe to dismiss, reveal, navigate).
 * Follows finger directly; on release, springs back or triggers if past threshold.
 */
fun Modifier.swipeToTrigger(
    state: DraggableState,
    onTriggered: () -> Unit,
    enabled: Boolean = true,
    direction: SwipeDirection = SwipeDirection.Right,
): Modifier = composed(
    inspectorInfo = { name = "swipeToTrigger" },
    factory = {
        if (!enabled) return@composed this

        val theme = rememberMotionTheme()
        val reduced = isReducedMotion()

        this
            .drag(
                state = state,
                enabled = enabled,
                orientation = androidx.compose.foundation.gestures.Orientation.Horizontal,
                reverseDirection = direction == SwipeDirection.Left,
            )
            .graphicsLayer {
                translationX = state.offset.value.roundToInt()
            }
    }
)

enum class SwipeDirection {
    Left, Right;

    val sign: Float
        get() = if (this == Left) -1f else 1f
}

/**
 * Modifier for vertical drag-to-refresh / pull-to-expand.
 */
fun Modifier.pullToRefresh(
    state: DraggableState,
    onRefresh: () -> Unit,
    enabled: Boolean = true,
    maxDrag: Dp = 120.dp,
): Modifier = composed(
    inspectorInfo = { name = "pullToRefresh" },
    factory = {
        if (!enabled) return@composed this

        val theme = rememberMotionTheme()
        val reduced = isReducedMotion()

        this
            .drag(
                state = state,
                enabled = enabled,
                orientation = androidx.compose.foundation.gestures.Orientation.Vertical,
            )
            .graphicsLayer {
                translationY = state.offset.value.roundToInt()
            }
    }
)

/**
 * Bottom sheet state with snap points.
 */
class BottomSheetState(
    val offset: Animatable<Float, AnimationVector1D>,
    var isExpanded: Boolean = false,
    var isDragging: Boolean = false,
) {
    val progress: Float get() = (offset.value / -1f).coerceIn(0f, 1f)
}

/**
 * Creates bottom sheet state with spring animations for snap points.
 */
@Composable
fun rememberBottomSheetState(
    initialExpanded: Boolean = false,
    sheetHeight: Dp = 300.dp,
): BottomSheetState {
    val animatable = remember {
        Animatable(if (initialExpanded) -sheetHeight.value else 0f)
    }
    val isExpanded = remember { mutableStateOf(initialExpanded) }
    val isDragging = remember { mutableStateOf(false) }

    return BottomSheetState(
        offset = animatable,
        isExpanded = isExpanded.value,
        isDragging = isDragging.value,
    )
}

/**
 * Fling/decay animation for lists after swipe/fling gesture.
 */
@Composable
fun rememberFlingDecay(
    initialVelocity: Float = 0f,
): Animatable<Float, AnimationVector1D> {
    return remember {
        Animatable(0f)
    }
}

/**
 * Modifier for rubber-band overscroll feedback at scroll boundaries.
 */
fun Modifier.overscrollEffect(
    scrollState: androidx.compose.foundation.ScrollState,
    enabled: Boolean = true,
    maxOverscroll: Dp = 80.dp,
): Modifier = composed(
    inspectorInfo = { name = "overscrollEffect" },
    factory = {
        if (!enabled) return@composed this

        val theme = rememberMotionTheme()
        val reduced = isReducedMotion()
        val maxOverscrollPx = maxOverscroll.value

        val overscrollAmount = remember { mutableStateOf(0f) }

        LaunchedEffect(scrollState.value) {
            val maxScroll = scrollState.maxValue
            val current = scrollState.value

            if (current < 0) {
                val overscroll = (-current).coerceAtMost(maxOverscrollPx)
                overscrollAmount.value = overscroll * theme.gestures.swipeMaxDragFactor
            } else if (current > maxScroll) {
                val overscroll = (current - maxScroll).coerceAtMost(maxOverscrollPx)
                overscrollAmount.value = overscroll * theme.gestures.swipeMaxDragFactor
            } else {
                overscrollAmount.value = 0f
            }
        }

        this
    }
)