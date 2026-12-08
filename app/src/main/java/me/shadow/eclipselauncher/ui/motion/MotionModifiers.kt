/*
 * Copyright 2026 Shadow
 * SPDX-License-Identifier: Apache-2.0
 *
 * Small, interruptible interaction primitives. Animation state is created in
 * composition; draw lambdas only read the latest value and never invoke
 * composable functions or allocate animation specs per frame.
 */
package me.shadow.eclipselauncher.ui.motion

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.graphicsLayer

@Stable
class MotionPressState internal constructor(
    internal val animatable: Animatable<Float, AnimationVector1D>,
) {
    val scale: Float get() = animatable.value
    val isRunning: Boolean get() = animatable.isRunning
}

/** Press/release changes resume from the current value and velocity. */
@Composable
fun rememberMotionPressState(
    interactionSource: InteractionSource,
    values: MotionValues = MotionValues(),
): MotionPressState {
    val pressed by interactionSource.collectIsPressedAsState()
    val theme = rememberMotionTheme().withOverrides(values)
    val target = if (pressed) theme.distances.pressScale else 1.0f
    val spec = motionSpec<Float>(MotionRole.PRESS, values)
    val animatable = remember { Animatable(1.0f) }

    LaunchedEffect(target, spec) {
        animatable.animateTo(targetValue = target, animationSpec = spec)
    }
    return remember(animatable) { MotionPressState(animatable) }
}

/** Applies token-driven scale without consuming input or replacing ripple. */
fun Modifier.motionPress(state: MotionPressState): Modifier = graphicsLayer {
    scaleX = state.scale
    scaleY = state.scale
}

@Stable
class MotionDisclosureState internal constructor(
    internal val animatable: Animatable<Float, AnimationVector1D>,
) {
    val degrees: Float get() = animatable.value
    val isRunning: Boolean get() = animatable.isRunning
}

@Composable
fun rememberDisclosureRotationState(
    expanded: Boolean,
    values: MotionValues = MotionValues(),
): MotionDisclosureState {
    val theme = rememberMotionTheme().withOverrides(values)
    val target = if (expanded) theme.distances.chevronRotationDeg else 0.0f
    val spec = motionSpec<Float>(MotionRole.ICON_MORPH, values)
    val animatable = remember { Animatable(0.0f) }

    LaunchedEffect(target, spec) {
        animatable.animateTo(targetValue = target, animationSpec = spec)
    }
    return remember(animatable) { MotionDisclosureState(animatable) }
}

fun Modifier.disclosureRotation(state: MotionDisclosureState): Modifier = graphicsLayer {
    rotationZ = state.degrees
}

/** Convenience form for existing caret call sites. */
fun Modifier.disclosureRotation(
    expanded: Boolean,
    values: MotionValues = MotionValues(),
): Modifier = composed {
    disclosureRotation(rememberDisclosureRotationState(expanded, values))
}
