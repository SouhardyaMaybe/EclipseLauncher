/*
 * Copyright 2026 Shadow
 * SPDX-License-Identifier: Apache-2.0
 *
 * Vertical list-edge resistance. Only unconsumed user deltas stretch the
 * list; reverse input relaxes that offset before scrolling resumes. Release
 * settles through GESTURE_RELEASE, which is immediate under reduced motion.
 */
package me.shadow.eclipselauncher.ui.motion

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import kotlin.math.abs
import kotlin.math.sign
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

internal data class RubberBandRelaxation(
    val offset: Float,
    val consumed: Float,
)

/** Diminishing resistance approaches, but never crosses, the configured edge. */
internal fun rubberBandDragOffset(
    currentOffset: Float,
    availableDelta: Float,
    maxOffset: Float,
): Float {
    require(maxOffset > 0.0f) { "Rubber-band maximum must be positive" }
    val remainingFraction = (1.0f - abs(currentOffset) / maxOffset).coerceIn(0.0f, 1.0f)
    val resistedDelta = availableDelta * MotionGesture.RUBBER_BAND_RESISTANCE * remainingFraction
    return (currentOffset + resistedDelta).coerceIn(-maxOffset, maxOffset)
}

/** Returns the vertical delta consumed while relaxing an existing edge offset. */
internal fun relaxRubberBand(
    currentOffset: Float,
    availableDelta: Float,
): RubberBandRelaxation {
    if (
        currentOffset == 0.0f ||
        availableDelta == 0.0f ||
        sign(currentOffset) == sign(availableDelta)
    ) {
        return RubberBandRelaxation(currentOffset, 0.0f)
    }

    val relaxedOffset = currentOffset + availableDelta
    return if (sign(relaxedOffset) == sign(currentOffset)) {
        RubberBandRelaxation(relaxedOffset, availableDelta)
    } else {
        // Only the offset is consumed. The remaining delta reaches the list.
        RubberBandRelaxation(0.0f, -currentOffset)
    }
}

@Stable
class RubberBandState internal constructor(
    internal val animatable: Animatable<Float, AnimationVector1D>,
    internal val maxOffsetPx: Float,
) {
    private val dragOffset = mutableFloatStateOf(0.0f)

    val offset: Float get() = animatable.value
    val isRunning: Boolean get() = animatable.isRunning
    internal val hasOffset: Boolean get() = dragOffset.floatValue != 0.0f || offset != 0.0f

    internal fun prepareForDrag(): Float {
        if (isRunning) dragOffset.floatValue = offset
        return dragOffset.floatValue
    }

    internal fun snapTo(scope: CoroutineScope, target: Float) {
        dragOffset.floatValue = target
        scope.launch { animatable.snapTo(target) }
    }

    internal fun release(
        scope: CoroutineScope,
        spec: FiniteAnimationSpec<Float>,
        initialVelocity: Float,
    ) {
        scope.launch {
            animatable.animateTo(0.0f, spec, initialVelocity = initialVelocity)
            dragOffset.floatValue = 0.0f
        }
    }
}

@Composable
fun rememberRubberBandState(
    maxOffset: Dp = MotionDistance.RUBBER_BAND_MAX_OFFSET_DP.dp,
): RubberBandState {
    val maxOffsetPx = with(LocalDensity.current) { maxOffset.toPx() }
    val animatable = remember { Animatable(0.0f) }
    return remember(animatable, maxOffsetPx) { RubberBandState(animatable, maxOffsetPx) }
}

/** Convenience form that remembers one state inside composition. */
fun Modifier.rubberBandOverscroll(): Modifier = composed {
    rubberBandOverscroll(rememberRubberBandState())
}

/** Adds bounded vertical edge resistance and release settling to a scrollable list. */
fun Modifier.rubberBandOverscroll(state: RubberBandState): Modifier = composed {
    val scope = rememberCoroutineScope()
    val settleSpec = motionSpec<Float>(MotionRole.GESTURE_RELEASE)
    val connection = remember(state, scope, settleSpec) {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                if (source != NestedScrollSource.UserInput) return Offset.Zero
                val relaxation = relaxRubberBand(state.prepareForDrag(), available.y)
                if (relaxation.consumed == 0.0f) return Offset.Zero
                state.snapTo(scope, relaxation.offset)
                return Offset(0.0f, relaxation.consumed)
            }

            override fun onPostScroll(
                consumed: Offset,
                available: Offset,
                source: NestedScrollSource,
            ): Offset {
                if (source != NestedScrollSource.UserInput || available.y == 0.0f) {
                    return Offset.Zero
                }
                val target = rubberBandDragOffset(
                    currentOffset = state.prepareForDrag(),
                    availableDelta = available.y,
                    maxOffset = state.maxOffsetPx,
                )
                state.snapTo(scope, target)
                return Offset(0.0f, available.y)
            }

            override suspend fun onPostFling(consumed: Velocity, available: Velocity): Velocity {
                if (!state.hasOffset) return Velocity.Zero
                state.release(
                    scope = scope,
                    spec = settleSpec,
                    initialVelocity = available.y * MotionGesture.RUBBER_BAND_RESISTANCE,
                )
                return Velocity(0.0f, available.y)
            }
        }
    }

    nestedScroll(connection).graphicsLayer { translationY = state.offset }
}
