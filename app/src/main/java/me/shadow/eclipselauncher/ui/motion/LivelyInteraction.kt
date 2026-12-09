/*
 * Copyright 2026 Shadow
 * SPDX-License-Identifier: Apache-2.0
 *
 * Interaction-wide press bloom and hold-to-hover feedback. Every default
 * clickable receives this through LocalIndication. The press bloom originates
 * at the actual touch point; long-press, pointer hover, and keyboard focus
 * share one restrained highlight instead of separate ad-hoc implementations.
 */
package me.shadow.eclipselauncher.ui.motion

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.foundation.Indication
import androidx.compose.foundation.IndicationInstance
import androidx.compose.foundation.interaction.FocusInteraction
import androidx.compose.foundation.interaction.HoverInteraction
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collect

@Stable
class LivelyInteractionState internal constructor(
    pressed: State<Boolean>,
    hovered: State<Boolean>,
    focused: State<Boolean>,
    private val holding: State<Boolean>,
    internal val highlightAnimatable: Animatable<Float, AnimationVector1D>,
) {
    val isPressed: Boolean get() = pressed.value
    val isHovered: Boolean get() = hovered.value
    val isFocused: Boolean get() = focused.value
    val isHolding: Boolean get() = holding.value
    val highlight: Float get() = highlightAnimatable.value
    val isRunning: Boolean get() = highlightAnimatable.isRunning
}

/** Tracks press/hover/focus and starts a cancellable mobile hold-to-hover timer. */
@Composable
fun rememberLivelyInteractionState(
    interactionSource: InteractionSource,
): LivelyInteractionState {
    val pressed = interactionSource.collectIsPressedAsState()
    val hovered = interactionSource.collectIsHoveredAsState()
    val focused = interactionSource.collectIsFocusedAsState()
    val holding = remember(interactionSource) { mutableStateOf(false) }
    val highlightAnimatable = remember(interactionSource) { Animatable(0.0f) }
    val highlightSpec = motionSpec<Float>(MotionRole.FOCUS)
    val holdTimeout = rememberMotionTheme().durations.holdToHoverMs

    LaunchedEffect(interactionSource, pressed.value, holdTimeout) {
        if (pressed.value) {
            delay(holdTimeout.toLong())
            holding.value = true
        } else {
            holding.value = false
        }
    }
    DisposableEffect(interactionSource) {
        onDispose { holding.value = false }
    }

    val highlighted = hovered.value || focused.value || holding.value
    LaunchedEffect(highlighted, highlightSpec) {
        highlightAnimatable.animateTo(if (highlighted) 1.0f else 0.0f, highlightSpec)
    }

    return remember(interactionSource, highlightAnimatable) {
        LivelyInteractionState(pressed, hovered, focused, holding, highlightAnimatable)
    }
}

/** Shared indication: touch bloom, hover/focus/hold highlight, and focus ring. */
object LivelyIndication : Indication {
    @Composable
    override fun rememberUpdatedInstance(
        interactionSource: InteractionSource,
    ): IndicationInstance {
        val interactionState = rememberLivelyInteractionState(interactionSource)
        val rippleColor = MaterialTheme.colorScheme.primary
        val highlightColor = MaterialTheme.colorScheme.secondary
        val bloom = remember(interactionSource) { Animatable(0.0f) }
        val bloomAlpha = remember(interactionSource) { Animatable(0.0f) }
        val pressPosition = remember(interactionSource) { mutableStateOf(Offset.Zero) }
        val pressSpec = motionSpec<Float>(MotionRole.PRESS)
        val exitSpec = motionSpec<Float>(MotionRole.EXIT)

        LaunchedEffect(interactionSource, pressSpec, exitSpec) {
            interactionSource.interactions.collect { interaction ->
                when (interaction) {
                    is PressInteraction.Press -> {
                        pressPosition.value = interaction.pressPosition
                        bloom.stop()
                        bloomAlpha.stop()
                        bloom.snapTo(0.0f)
                        bloomAlpha.snapTo(0.14f)
                        bloom.animateTo(1.0f, pressSpec)
                    }
                    is PressInteraction.Release,
                    is PressInteraction.Cancel -> bloomAlpha.animateTo(0.0f, exitSpec)
                }
            }
        }

        val density = LocalDensity.current
        return remember(interactionSource, interactionState, rippleColor, highlightColor, density) {
            LivelyIndicationInstance(
                interactionState = interactionState,
                bloom = bloom,
                bloomAlpha = bloomAlpha,
                pressPosition = pressPosition,
                rippleColor = rippleColor,
                highlightColor = highlightColor,
                cornerRadius = with(density) { CornerRadius(12.dp.toPx()) },
                paddingPx = with(density) { 3.dp.toPx() },
                stroke = with(density) { Stroke(1.5.dp.toPx()) },
            )
        }
    }
}

private class LivelyIndicationInstance(
    private val interactionState: LivelyInteractionState,
    private val bloom: Animatable<Float, AnimationVector1D>,
    private val bloomAlpha: Animatable<Float, AnimationVector1D>,
    private val pressPosition: State<Offset>,
    private val rippleColor: Color,
    private val highlightColor: Color,
    private val cornerRadius: CornerRadius,
    private val paddingPx: Float,
    private val stroke: Stroke,
) : IndicationInstance {
    override fun ContentDrawScope.drawIndication() {
        if (bloomAlpha.value > 0.0f) {
            drawCircle(
                color = rippleColor.copy(alpha = bloomAlpha.value),
                radius = maxOf(size.width, size.height) * bloom.value,
                center = pressPosition.value,
            )
        }
        if (interactionState.highlight > 0.0f) {
            drawRoundRect(
                color = highlightColor.copy(alpha = 0.08f * interactionState.highlight),
                topLeft = Offset(-paddingPx, -paddingPx),
                size = Size(size.width + paddingPx * 2, size.height + paddingPx * 2),
                cornerRadius = cornerRadius,
            )
        }
        drawContent()
        if (interactionState.highlight > 0.0f) {
            drawRoundRect(
                color = highlightColor.copy(alpha = 0.45f * interactionState.highlight),
                topLeft = Offset(-paddingPx, -paddingPx),
                size = Size(size.width + paddingPx * 2, size.height + paddingPx * 2),
                cornerRadius = cornerRadius,
                style = stroke,
            )
        }
    }
}
