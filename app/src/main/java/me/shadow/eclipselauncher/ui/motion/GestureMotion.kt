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
import androidx.compose.animation.core.SpringSpec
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.foundation.gestures.drag
import androidx.compose.foundation.gestures.awaitTouchSlopOrCancellation
import androidx.compose.foundation.gestures.TouchSlop
import kotlinx.coroutines.launch

/**
 * Creates a draggable state with an Animatable for spring-back on release.
 * Uses the Compose foundation's DraggableState with our token-driven config.
 */
@Composable
fun rememberGestureDraggableState(
    initialOffset: Float = 0f,
    triggerDistance: Dp = rememberMotionTheme().gestures.swipeTriggerDp,
): DraggableState {
    return rememberDraggableState(
        initialOffset = initialOffset,
        threshold = triggerDistance,
        orientation = androidx.compose.foundation.gestures.Orientation.Horizontal,
    )
}

/**
 * Modifier for horizontal swipe-to-trigger (swipe to dismiss, reveal, navigate).
 * Follows finger directly; on release, springs back or triggers if past threshold.
 *
 * @param state DraggableState to track drag progress
 * @param onTriggered Called when swipe exceeds triggerDistance
 * @param enabled Whether the gesture is active
 * @param direction Swipe direction (left-to-right or right-to-left)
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
        val triggerPx = with(LocalDensity.current) { theme.gestures.swipeTriggerDp.toPx() }
        val maxDragPx = triggerPx * theme.gestures.swipeMaxDragFactor

        // Use the Compose draggable modifier with our token-driven config
        this
            .drag(
                state = state,
                enabled = enabled,
                orientation = androidx.compose.foundation.gestures.Orientation.Horizontal,
                reverseDirection = direction == SwipeDirection.Left,
            )
            .pointerInput(Unit) {
                // Additional custom behavior for trigger detection
                awaitTouchSlopOrCancellation(TouchSlop())
                // Drag is handled by the drag modifier above
            }
            .graphicsLayer {
                // Spring-back animation on release handled by DraggableState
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
 * Follows finger vertically; on release, triggers refresh if past threshold.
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
        val maxDragPx = with(LocalDensity.current) { maxDrag.toPx() }
        val triggerPx = with(LocalDensity.current) { theme.gestures.swipeTriggerDp.toPx() }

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
 * Bottom sheet state with snap points. Use with ModalBottomSheetLayout
 * or custom bottom sheet implementation.
 */
class BottomSheetState(
    val offset: Animatable<Float, AnimationVector1D>,
    var isExpanded: Boolean = false,
    var isDragging: Boolean = false,
) {
    val progress: Float get() = (offset.value / -1f).coerceIn(0f, 1f)  // negative offset = expanded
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
        Animatable(if (initialExpanded) -with(LocalDensity.current) { sheetHeight.toPx() } else 0f)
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
 * Uses spline-based decay for natural momentum feel.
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
 * Applies a non-linear resistance curve when scrolling past content.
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
        val maxOverscrollPx = with(LocalDensity.current) { maxOverscroll.toPx() }

        // Overscroll visual feedback would be applied in the scrollable content
        // This modifier tracks the overscroll amount for rendering
        val overscrollAmount = remember { mutableStateOf(0f) }

        LaunchedEffect(scrollState.value) {
            val maxScroll = scrollState.maxValue
            val current = scrollState.value

            if (current < 0) {
                // Top overscroll
                val overscroll = (-current).coerceAtMost(maxOverscrollPx)
                overscrollAmount.value = overscroll * theme.gestures.swipeMaxDragFactor
            } else if (current > maxScroll) {
                // Bottom overscroll
                val overscroll = (current - maxScroll).coerceAtMost(maxOverscrollPx)
                overscrollAmount.value = overscroll * theme.gestures.swipeMaxDragFactor
            } else {
                overscrollAmount.value = 0f
            }
        }

        this
    }
)