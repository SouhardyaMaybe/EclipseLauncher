/*
 * Copyright 2026 Shadow
 * SPDX-License-Identifier: Apache-2.0
 *
 * Elastic overscroll: full elastic snap-back at both edges.
 * More playful than rubberBand - stretches further, snaps back with bounce.
 * Platform overscroll disabled locally to avoid double glow.
 */
package me.shadow.eclipselauncher.motion

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.spring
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

internal data class ElasticOverscrollRelaxation(
    val offset: Float,
    val consumed: Float,
)

/** Elastic resistance: stretches further than rubber band, snaps back with bounce. */
internal fun elasticDragOffset(
    currentOffset: Float,
    availableDelta: Float,
    maxOffset: Float,
): Float {
    require(maxOffset > 0.0f) { "Elastic maximum must be positive" }
    // Quadratic resistance: stretches more the further you pull
    val remainingFraction = (1.0f - abs(currentOffset) / maxOffset).coerceIn(0.0f, 1.0f)
    val resistedDelta = availableDelta * MotionGesture.ELASTIC_RESISTANCE * remainingFraction * remainingFraction
    return (currentOffset + resistedDelta).coerceIn(-maxOffset, maxOffset)
}

/** Returns the vertical delta consumed while relaxing an existing edge offset. */
internal fun relaxElastic(
    currentOffset: Float,
    availableDelta: Float,
): ElasticOverscrollRelaxation {
    if (
        currentOffset == 0.0f ||
        availableDelta == 0.0f ||
        sign(currentOffset) == sign(availableDelta)
    ) {
        return ElasticOverscrollRelaxation(currentOffset, 0.0f)
    }

    val relaxedOffset = currentOffset + availableDelta
    return if (sign(relaxedOffset) == sign(currentOffset)) {
        ElasticOverscrollRelaxation(relaxedOffset, availableDelta)
    } else {
        ElasticOverscrollRelaxation(0.0f, -currentOffset)
    }
}

@Stable
class ElasticOverscrollState internal constructor(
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
fun rememberElasticOverscrollState(
    maxOffset: Dp = MotionGesture.ELASTIC_MAX_OFFSET_DP.dp,
): ElasticOverscrollState {
    val maxOffsetPx = with(LocalDensity.current) { maxOffset.toPx() }
    val animatable = remember { Animatable(0.0f) }
    return remember(animatable, maxOffsetPx) { ElasticOverscrollState(animatable, maxOffsetPx) }
}

/** Convenience form that remembers state inside composition. */
fun Modifier.elasticOverscroll(): Modifier = composed {
    elasticOverscroll(rememberElasticOverscrollState())
}

/** Adds full elastic edge resistance with bounce-back release settling. */
fun Modifier.elasticOverscroll(state: ElasticOverscrollState): Modifier = composed {
    val scope = rememberCoroutineScope()
    // Bouncy spring for elastic snap-back
    val settleSpec: FiniteAnimationSpec<Float> = spring(
        dampingRatio = 0.7f,
        stiffness = 1200f,
    )
    val connection = remember(state, scope, settleSpec) {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                if (source != NestedScrollSource.UserInput) return Offset.Zero
                val relaxation = relaxElastic(state.prepareForDrag(), available.y)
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
                val target = elasticDragOffset(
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
                    initialVelocity = available.y * MotionGesture.ELASTIC_RESISTANCE * 1.5f,
                )
                return Velocity(0.0f, available.y)
            }
        }
    }

    nestedScroll(connection).graphicsLayer { translationY = state.offset }
}

/** Bouncy spring for elastic snap-back. */
internal val ElasticSettleSpring: androidx.compose.animation.core.SpringSpec<Float> = spring(
    dampingRatio = 0.65f,  // Underdamped for bounce
    stiffness = 1500f,
)