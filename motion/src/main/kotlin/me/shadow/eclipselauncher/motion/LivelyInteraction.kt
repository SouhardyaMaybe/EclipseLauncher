/*
 * Copyright 2026 Shadow
 * SPDX-License-Identifier: Apache-2.0
 *
 * Interaction-wide press bloom and hold-to-hover feedback. Every default
 * clickable receives one shared indication node through LocalIndication.
 * Timer/cancel semantics live in HoldHoverStateMachine; this file only wires
 * Compose interactions, the frame clock, animation, and drawing.
 */
@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
package me.shadow.eclipselauncher.motion

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.foundation.IndicationNodeFactory
import androidx.compose.foundation.interaction.FocusInteraction
import androidx.compose.foundation.interaction.HoverInteraction
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.node.DelegatableNode
import androidx.compose.ui.node.DrawModifierNode
import androidx.compose.ui.node.PointerInputModifierNode
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import androidx.compose.material3.ExperimentalMaterial3Api
import kotlin.OptIn

@Stable
class LivelyInteractionState internal constructor(
    private val machine: HoldHoverStateMachine,
    internal val highlightAnimatable: Animatable<Float, AnimationVector1D>,
) {
    val isPressed: Boolean get() = machine.isPressed
    val isHovered: Boolean get() = machine.isHovered
    val isFocused: Boolean get() = machine.isFocused
    val isHolding: Boolean get() = machine.isHolding
    val highlight: Float get() = highlightAnimatable.value
    val isRunning: Boolean get() = highlightAnimatable.isRunning
}

/** Compose wiring for the pure state machine and its finite highlight animation. */
@Composable
fun rememberLivelyInteractionState(
    interactionSource: InteractionSource,
): LivelyInteractionState {
    val holdTimeout = rememberMotionTheme().durations.holdToHoverMs
    val machine = remember(interactionSource, holdTimeout) {
        HoldHoverStateMachine(holdTimeout.toLong())
    }
    val highlightAnimatable = remember(interactionSource) { Animatable(0.0f) }
    val highlightSpec = motionSpec<Float>(MotionRole.FOCUS)
    var stateVersion by remember(interactionSource) { mutableIntStateOf(0) }

    LaunchedEffect(interactionSource, machine) {
        var timerJob: Job? = null
        interactionSource.interactions.collect { interaction ->
            when (interaction) {
                is PressInteraction.Press -> {
                    machine.onPress(withFrameMillis { it })
                    timerJob?.cancel()
                    timerJob = launch {
                        while (machine.isPressed && !machine.isHolding) {
                            machine.advanceTime(withFrameMillis { it })
                            stateVersion++
                        }
                    }
                }
                is PressInteraction.Release -> {
                    timerJob?.cancel()
                    machine.onRelease()
                }
                is PressInteraction.Cancel -> {
                    timerJob?.cancel()
                    machine.onCancel()
                }
                is HoverInteraction.Enter -> machine.onHoverChanged(true)
                is HoverInteraction.Exit -> machine.onHoverChanged(false)
                is FocusInteraction.Focus -> machine.onFocusChanged(true)
                is FocusInteraction.Unfocus -> machine.onFocusChanged(false)
            }
            stateVersion++
        }
    }
    DisposableEffect(interactionSource, machine) {
        onDispose { machine.dispose() }
    }

    val highlighted = machine.isHighlighted
    LaunchedEffect(highlighted, highlightSpec) {
        highlightAnimatable.animateTo(if (highlighted) 1.0f else 0.0f, highlightSpec)
    }

    return remember(stateVersion) {
        LivelyInteractionState(machine, highlightAnimatable)
    }
}

/** Resolves theme values once and creates the shared indication-node factory. */
@OptIn(ExperimentalMaterial3Api::class)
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
@ConsistentCopyVisibility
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
    holdTimeoutMs: Int,
    private val cornerRadius: CornerRadius,
    private val paddingPx: Float,
    private val stroke: Stroke,
) : Modifier.Node(), DrawModifierNode, PointerInputModifierNode {
    private val machine = HoldHoverStateMachine(holdTimeoutMs.toLong())
    private val bloom = Animatable(0.0f)
    private val bloomAlpha = Animatable(0.0f)
    private val highlight = Animatable(0.0f)
    private var pressPosition = Offset.Zero
    private var timerJob: Job? = null
    private var hoverEnter: HoverInteraction.Enter? = null
    private var focusInteraction: FocusInteraction.Focus? = null

    override fun onAttach() {
        super.onAttach()
        coroutineScope.launch {
            interactionSource.interactions.collect { interaction ->
                when (interaction) {
                    is PressInteraction.Press -> onPress(interaction)
                    is PressInteraction.Release -> onRelease()
                    is PressInteraction.Cancel -> onCancel()
                    is HoverInteraction.Enter -> {
                        hoverEnter = interaction
                        machine.onHoverChanged(true)
                        updateHighlight()
                    }
                    is HoverInteraction.Exit -> {
                        if (hoverEnter === interaction.enter) {
                            hoverEnter = null
                            machine.onHoverChanged(false)
                            updateHighlight()
                        }
                    }
                    is FocusInteraction.Focus -> {
                        focusInteraction = interaction
                        machine.onFocusChanged(true)
                        updateHighlight()
                    }
                    is FocusInteraction.Unfocus -> {
                        if (focusInteraction === interaction.focus) {
                            focusInteraction = null
                            machine.onFocusChanged(false)
                            updateHighlight()
                        }
                    }
                }
            }
        }
    }

    override fun onDetach() {
        timerJob?.cancel()
        machine.dispose()
        clearHover()
        clearFocus()
        super.onDetach()
    }

    private suspend fun onPress(interaction: PressInteraction.Press) {
        pressPosition = interaction.pressPosition
        machine.onPress(withFrameMillis { it })
        coroutineScope.launch {
            bloom.stop()
            bloomAlpha.stop()
            bloom.snapTo(0.0f)
            bloomAlpha.snapTo(0.22f)
            bloom.animateTo(1.0f, pressSpec)
        }
        timerJob?.cancel()
        timerJob = coroutineScope.launch {
            while (machine.isPressed && !machine.isHolding) {
                machine.advanceTime(withFrameMillis { it })
                if (machine.isHolding) updateHighlight()
            }
        }
    }

    private fun onRelease() {
        timerJob?.cancel()
        machine.onRelease()
        updateHighlight()
        coroutineScope.launch { bloomAlpha.animateTo(0.0f, exitSpec) }
    }

    private fun onCancel() {
        timerJob?.cancel()
        machine.onCancel()
        clearHover()
        clearFocus()
        updateHighlight()
        coroutineScope.launch { bloomAlpha.animateTo(0.0f, exitSpec) }
    }

    private fun onSecondFinger() = onCancel()

    private fun updateHighlight() {
        val target = if (machine.isHighlighted) 1.0f else 0.0f
        coroutineScope.launch { highlight.animateTo(target, focusSpec) }
    }

    private fun clearHover() {
        val enter = hoverEnter ?: return
        hoverEnter = null
        machine.onHoverChanged(false)
        (interactionSource as? MutableInteractionSource)?.let { source ->
            coroutineScope.launch { source.emit(HoverInteraction.Exit(enter)) }
        }
    }

    private fun clearFocus() {
        val focus = focusInteraction ?: return
        focusInteraction = null
        machine.onFocusChanged(false)
        (interactionSource as? MutableInteractionSource)?.let { source ->
            coroutineScope.launch { source.emit(FocusInteraction.Unfocus(focus)) }
        }
    }

    override fun onPointerEvent(
        pointerEvent: androidx.compose.ui.input.pointer.PointerEvent,
        pass: PointerEventPass,
        bounds: IntSize,
    ) {
        if (pass != PointerEventPass.Main) return
        when (pointerEvent.type) {
            PointerEventType.Press -> if (pointerEvent.changes.size > 1) onSecondFinger()
            PointerEventType.Release -> onRelease()
            PointerEventType.Move -> {
                if (machine.isPressed && pointerEvent.changes.any { change ->
                    change.position.x < 0f || change.position.y < 0f ||
                        change.position.x > bounds.width || change.position.y > bounds.height
                }) {
                    onCancel()
                }
            }
            else -> Unit
        }
    }

    override fun onCancelPointerInput() = onCancel()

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
                color = highlightColor.copy(alpha = 0.14f * highlight.value),
                topLeft = Offset(-paddingPx, -paddingPx),
                size = Size(size.width + paddingPx * 2, size.height + paddingPx * 2),
                cornerRadius = cornerRadius,
            )
        }
        drawContent()
        if (highlight.value > 0.0f) {
            drawRoundRect(
                color = highlightColor.copy(alpha = 0.70f * highlight.value),
                topLeft = Offset(-paddingPx, -paddingPx),
                size = Size(size.width + paddingPx * 2, size.height + paddingPx * 2),
                cornerRadius = cornerRadius,
                style = stroke,
            )
        }
    }
}
