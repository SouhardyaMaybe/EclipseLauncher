/*
 * Copyright 2026 Shadow
 * SPDX-License-Identifier: Apache-2.0
 *
 * Stage focus: dims background 32%, elevates target element.
 * "If everything is loud, nothing is." - focus staging principle.
 */
package me.shadow.eclipselauncher.motion

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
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
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp

@Stable
class StageFocusState(
    internal val dimAnimatable: Animatable<Float, AnimationVector1D>,
    internal val elevationAnimatable: Animatable<Float, AnimationVector1D>,
) {
    val dimAlpha: Float get() = dimAnimatable.value
    val elevation: Float get() = elevationAnimatable.value
    val isRunning: Boolean get() = dimAnimatable.isRunning || elevationAnimatable.isRunning
}

@Composable
fun rememberStageFocusState(
    visible: Boolean,
    spec: FiniteAnimationSpec<Float> = tween(
        durationMillis = 200,
        easing = androidx.compose.animation.core.FastOutSlowInEasing,
    ),
): StageFocusState {
    val dimAnimatable = remember { Animatable(0.0f) }
    val elevationAnimatable = remember { Animatable(0.0f) }
    LaunchedEffect(visible, spec) {
        dimAnimatable.animateTo(if (visible) 1.0f else 0.0f, spec)
        elevationAnimatable.animateTo(if (visible) 1.0f else 0.0f, spec)
    }
    return remember(dimAnimatable, elevationAnimatable) { StageFocusState(dimAnimatable, elevationAnimatable) }
}

/**
 * Stage focus: applies dim overlay + elevation to focused element.
 * Usage:
 *   val state = rememberStageFocusState(isDialogOpen)
 *   Box {
 *       content()
 *       if (state.dimAlpha > 0) {
 *           Modifier.stageFocus(state).then(Box(...))
 *       }
 *       focusedElement(modifier = Modifier.stageFocusElement(state))
 *   }
 */
fun Modifier.stageFocus(state: StageFocusState): Modifier = composed {
    graphicsLayer {
        alpha = state.dimAlpha
    }
    .background(MaterialTheme.colorScheme.scrim.copy(alpha = state.dimAlpha * 0.32f))
    .fillMaxSize()
}

/**
 * Applies elevation to the focused element so it "pops" above the dim.
 */
fun Modifier.stageFocusElement(state: StageFocusState): Modifier = graphicsLayer {
    // Note: elevation/translationZ on graphicsLayer not available in all Compose versions
    // Use Modifier.shadow for elevation effect instead
    shadowElevation = 8.dp * state.elevation
}

/**
 * Complete stage focus wrapper: dims background, elevates target.
 * Usage:
 *   StageFocus(isOpen) { targetContent() }
 *   Or:
 *   Box {
 *       backgroundContent()
 *       StageFocus(isOpen) { targetContent() }
 *   }
 */
@Composable
fun StageFocus(
    visible: Boolean,
    content: @Composable () -> androidx.compose.ui.Unit,
    onDismiss: () -> androidx.compose.ui.Unit = {},
    modifier: Modifier = Modifier,
) {
    val state = rememberStageFocusState(visible)
    val dimAlpha = state.dimAlpha

    Box(modifier = modifier.fillMaxSize()) {
        // Dim overlay
        if (dimAlpha > 0.0f) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer { alpha = dimAlpha }
                    .background(MaterialTheme.colorScheme.scrim.copy(alpha = dimAlpha * 0.32f)),
                contentAlignment = Alignment.Center,
            ) {
                // Click outside to dismiss
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .combinedClickable(
                            onClick = { onDismiss() },
                            onLongClick = null,
                        ),
                )
            }
        }

        // Focused content with elevation
        Box(
            modifier = Modifier
                .graphicsLayer {
                    // Use shadowElevation instead of elevation/translationZ
                    shadowElevation = 16.dp.toPx() * state.elevation
                }
                .align(Alignment.Center),
            contentAlignment = Alignment.Center,
        ) {
            content()
        }
    }
}