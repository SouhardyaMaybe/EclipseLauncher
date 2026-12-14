/*
 * Copyright 2026 Shadow
 * SPDX-License-Identifier: Apache-2.0
 *
 * Progress morph: indeterminate ↔ determinate with smooth transition.
 * Real progress only, never fake.
 */
package me.shadow.eclipselauncher.motion

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.StrokeCap
import androidx.compose.ui.graphics.drawscope.drawArc
import androidx.compose.ui.graphics.drawscope.drawCircle
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.min

@Stable
class MotionProgressState internal constructor(
    internal val progressAnimatable: Animatable<Float, AnimationVector1D>,
    internal val indeterminateAnimatable: Animatable<Float, AnimationVector1D>,
) {
    val progress: Float get() = progressAnimatable.value
    val indeterminateProgress: Float get() = indeterminateAnimatable.value
    val isRunning: Boolean get() = progressAnimatable.isRunning || indeterminateAnimatable.isRunning
}

sealed interface ProgressMode {
    data class Determinate(val progress: Float) : ProgressMode // 0..1
    object Indeterminate : ProgressMode
}

@Composable
fun rememberMotionProgressState(
    mode: ProgressMode = ProgressMode.Indeterminate,
    spec: androidx.compose.animation.core.FiniteAnimationSpec<Float> = androidx.compose.animation.core.tween(
        durationMillis = 300,
        easing = androidx.compose.animation.core.FastOutSlowInEasing,
    ),
): MotionProgressState {
    val progressAnimatable = remember { Animatable(0.0f) }
    val indeterminateAnimatable = remember { Animatable(0.0f) }

    // Indeterminate animation runs continuously
    LaunchedEffect(androidx.compose.runtime.Unit) {
        val spec = androidx.compose.animation.core.infiniteRepeatable(
            animation = androidx.compose.animation.core.tween(
                durationMillis = 1500,
                easing = androidx.compose.animation.core.LinearEasing,
            ),
            repeatMode = androidx.compose.animation.core.RepeatMode.Reverse,
        )
        indeterminateAnimatable.animateTo(1f, spec)
    }

    return remember(progressAnimatable, indeterminateAnimatable) {
        MotionProgressState(progressAnimatable, indeterminateAnimatable)
    }
}

/**
 * Progress indicator that morphs between indeterminate and determinate.
 * Real progress only - caller provides actual progress value.
 */
@Composable
fun MotionProgress(
    mode: ProgressMode = ProgressMode.Indeterminate,
    state: MotionProgressState = rememberMotionProgressState(mode),
    modifier: Modifier = Modifier,
    trackColor: Color = MaterialTheme.colorScheme.surfaceVariant,
    indicatorColor: Color = MaterialTheme.colorScheme.primary,
    trackHeightDp: Float = 4f,
) {
    val isIndeterminate = mode is ProgressMode.Indeterminate
    val targetProgress = (mode as? ProgressMode.Determinate)?.progress ?: 0f

    // Animate to real progress when mode changes
    LaunchedEffect(mode, targetProgress) {
        if (mode is ProgressMode.Determinate) {
            state.progressAnimatable.animateTo(targetProgress, androidx.compose.animation.core.tween(
                durationMillis = 300,
                easing = androidx.compose.animation.core.FastOutSlowInEasing,
            ))
        } else {
            state.progressAnimatable.snapTo(0.0f)
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(trackHeightDp.dp)
            .clip(RoundedCornerShape(trackHeightDp.dp / 2)),
    ) {
        // Track
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(trackColor),
        )

        // Indicator
        if (isIndeterminate) {
            // Animated shimmer bar
            Box(
                modifier = Modifier
                    .width(40.dp)
                    .fillMaxHeight()
                    .graphicsLayer {
                        val progress = state.indeterminateProgress
                        translationX = (-0.5f + progress * 2f) * this.size.width
                    }
                    .background(indicatorColor)
                    .clip(RoundedCornerShape(trackHeightDp.dp / 2)),
            )
        } else {
            // Determinate progress bar
            Box(
                modifier = Modifier
                    .width(state.progress * 100f.dp)
                    .fillMaxHeight()
                    .background(indicatorColor)
                    .clip(RoundedCornerShape(trackHeightDp.dp / 2)),
            )
        }
    }
}

/**
 * Circular progress variant.
 */
@Composable
fun MotionCircularProgress(
    mode: ProgressMode = ProgressMode.Indeterminate,
    state: MotionProgressState = rememberMotionProgressState(mode),
    modifier: Modifier = Modifier.size(48.dp),
    strokeWidthDp: Float = 4f,
    indicatorColor: Color = MaterialTheme.colorScheme.primary,
    trackColor: Color = MaterialTheme.colorScheme.surfaceVariant,
) {
    val isIndeterminate = mode is ProgressMode.Indeterminate
    val targetProgress = (mode as? ProgressMode.Determinate)?.progress ?: 0f

    LaunchedEffect(mode, targetProgress) {
        if (mode is ProgressMode.Determinate) {
            state.progressAnimatable.animateTo(targetProgress, tween(
                durationMillis = 300,
                easing = androidx.compose.animation.core.FastOutSlowInEasing,
            ))
        }
    }

    val sweepAngle = if (isIndeterminate) {
        90f + state.indeterminateProgress * 270f
    } else {
        90f + state.progress * 360f
    }

    Canvas(
        modifier = modifier,
        onDraw = {
            val size = this.size
            val center = androidx.compose.ui.geometry.Offset(size.width / 2f, size.height / 2f)
            val radius = min(size.width, size.height) / 2f - strokeWidthDp.toPx() / 2f

            // Track
            drawCircle(
                color = trackColor,
                center = center,
                radius = radius,
                style = Stroke(strokeWidthDp.toPx()),
            )

            // Indicator
            val indicatorSweep = if (isIndeterminate) {
                if (sweepAngle > 300f) 300f else sweepAngle
            } else {
                sweepAngle - 90f
            }
            drawArc(
                color = indicatorColor,
                startAngle = -90f,
                sweepAngle = indicatorSweep,
                useCenter = false,
                style = Stroke(
                    width = strokeWidthDp.toPx(),
                    cap = StrokeCap.Round,
                ),
                center = center,
                radius = radius,
            )
        },
    )
}