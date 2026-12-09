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
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.tween
import androidx.compose.foundation.IndicationNodeFactory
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
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.node.DelegatableNode
import androidx.compose.ui.node.DrawModifierNode
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch

@Stable
class LivelyInteractionState internal constructor(
    private val pressed: State<Boolean>,
    private val hovered: State<Boolean>,
    private val focused: State<Boolean>,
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

    // Hold timer driven by an Animatable so it works with the test clock.
    val holdAnimatable = remember(interactionSource) { Animatable(0.0f) }
    val holdSpec: FiniteAnimationSpec<Float> = tween(delayMillis = holdTimeout, durationMillis = 0)

    LaunchedEffect(interactionSource, pressed.value) {
        if (pressed.value) {
            holding.value = false
            holdAnimatable.animateTo(1.0f, holdSpec) {
                holding.value = true
            }
        } else {
            holdAnimatable.stop()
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

/** Resolves theme values once and creates a supported indication-node factory. */
@Composable
fun rememberLivelyIndication(): LivelyIndication {
    val rippleColor = MaterialTheme.colorScheme.primary
    val highlightColor = MaterialTheme.colorScheme.secondary
    val pressSpec = motionSpec<Float>(MotionRole.PRESS)
    val exitSpec = motionSpec<Float>(MotionRole.EXIT)
    val focusSpec = motionSpec<Float>(MotionRole.FOCUS)
    val holdTimeout = rememberMotionTheme().durations.holdToHoverMs
    val density = LocalDensity.current
    return remember(rippleColor, highlightColor, pressSpec, exitSpec, focusSpec, holdTimeout, density) {
        LivelyIndication(
            rippleColor = rippleColor,
            highlightColor = highlightColor,
            pressSpec = pressSpec,
            exitSpec = exitSpec,
            focusSpec = focusSpec,
            holdTimeoutMs = holdTimeout,
            density = density,
        )
    }
}

@Immutable
data class LivelyIndication internal constructor(
    private val rippleColor: Color,
    private val highlightColor: Color,
    private val pressSpec: FiniteAnimationSpec<Float>,
    private val exitSpec: FiniteAnimationSpec<Float>,
    private val focusSpec: FiniteAnimationSpec<Float>,
    private val holdTimeoutMs: Int,
    private val density: Density,
) : IndicationNodeFactory {
    override fun create(interactionSource: InteractionSource): DelegatableNode =
        LivelyIndicationNode(
            interactionSource = interactionSource,
            rippleColor = rippleColor,
            highlightColor = highlightColor,
            pressSpec = pressSpec,
            exitSpec = exitSpec,
            focusSpec = focusSpec,
            holdTimeoutMs = holdTimeoutMs,
            cornerRadius = with(density) { CornerRadius(12.dp.toPx()) },
            paddingPx = with(density) { 3.dp.toPx() },
            stroke = with(density) { Stroke(1.5.dp.toPx()) },
        )
}

private class LivelyIndicationNode(
    private val interactionSource: InteractionSource,
    private val rippleColor: Color,
    private val highlightColor: Color,
    private val pressSpec: FiniteAnimationSpec<Float>,
    private val exitSpec: FiniteAnimationSpec<Float>,
    private val focusSpec: FiniteAnimationSpec<Float>,
    private val holdTimeoutMs: Int,
    private val cornerRadius: CornerRadius,
    private val paddingPx: Float,
    private val stroke: Stroke,
) : Modifier.Node(), DrawModifierNode {
    private val bloom = Animatable(0.0f)
    private val bloomAlpha = Animatable(0.0f)
    private val highlight = Animatable(0.0f)
    private var pressPosition = Offset.Zero
    private var holding = false
    private var hovered = false
    private var focused = false
    private var holdJob: Job? = null

    override fun onAttach() {
        super.onAttach()
        coroutineScope.launch {
            interactionSource.interactions.collect { interaction ->
                when (interaction) {
                    is PressInteraction.Press -> onPress(interaction)
                    is PressInteraction.Release,
                    is PressInteraction.Cancel -> onRelease()
                    is HoverInteraction.Enter -> {
                        hovered = true
                        updateHighlight()
                    }
                    is HoverInteraction.Exit -> {
                        hovered = false
                        updateHighlight()
                    }
                    is FocusInteraction.Focus -> {
                        focused = true
                        updateHighlight()
                    }
                    is FocusInteraction.Unfocus -> {
                        focused = false
                        updateHighlight()
                    }
                }
            }
        }
    }

    override fun onDetach() {
        holdJob?.cancel()
        holding = false
        super.onDetach()
    }

    private fun onPress(interaction: PressInteraction.Press) {
        pressPosition = interaction.pressPosition
        coroutineScope.launch {
            bloom.stop()
            bloomAlpha.stop()
            bloom.snapTo(0.0f)
            bloomAlpha.snapTo(0.14f)
            bloom.animateTo(1.0f, pressSpec)
        }
        holdJob?.cancel()
        holdJob = coroutineScope.launch {
            delay(holdTimeoutMs.toLong())
            holding = true
            updateHighlight()
        }
    }

    private fun onRelease() {
        holdJob?.cancel()
        holding = false
        updateHighlight()
        coroutineScope.launch { bloomAlpha.animateTo(0.0f, exitSpec) }
    }

    private fun updateHighlight() {
        val target = if (holding || hovered || focused) 1.0f else 0.0f
        coroutineScope.launch { highlight.animateTo(target, focusSpec) }
    }

    override fun ContentDrawScope.draw() {
        if (bloomAlpha.value > 0.0f) {
            drawCircle(
                color = rippleColor.copy(alpha = bloomAlpha.value),
                radius = maxOf(size.width, size.height) * bloom.value,
                center = pressPosition,
            )
        }
        if (highlight.value > 0.0f) {
            drawRoundRect(
                color = highlightColor.copy(alpha = 0.08f * highlight.value),
                topLeft = Offset(-paddingPx, -paddingPx),
                size = Size(size.width + paddingPx * 2, size.height + paddingPx * 2),
                cornerRadius = cornerRadius,
            )
        }
        drawContent()
        if (highlight.value > 0.0f) {
            drawRoundRect(
                color = highlightColor.copy(alpha = 0.45f * highlight.value),
                topLeft = Offset(-paddingPx, -paddingPx),
                size = Size(size.width + paddingPx * 2, size.height + paddingPx * 2),
                cornerRadius = cornerRadius,
                style = stroke,
            )
        }
    }
}
