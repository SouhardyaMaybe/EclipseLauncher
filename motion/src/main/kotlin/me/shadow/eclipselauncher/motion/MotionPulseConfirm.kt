/*
 * Copyright 2026 Shadow
 * SPDX-License-Identifier: Apache-2.0
 *
 * Pulse confirmation feedback: scale pulse + checkmark + 6 radial particles + haptic.
 * Reduced motion: instant checkmark, no particles, haptic optional.
 */
@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
package me.shadow.eclipselauncher.motion

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.snap
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import androidx.compose.material3.ExperimentalMaterial3Api
import kotlin.OptIn

@Stable
class MotionPulseConfirmState(
    val animatable: Animatable<Float, AnimationVector1D>,
) {
    val progress: Float get() = animatable.value
    val isRunning: Boolean get() = animatable.isRunning
}

@Composable
fun rememberMotionPulseConfirmState(visible: Boolean): MotionPulseConfirmState {
    val animatable = remember { Animatable(if (visible) 0.0f else 1.0f) }
    val spec = motionSpec<Float>(MotionRole.PRESS)
    LaunchedEffect(visible, spec) {
        if (visible) animatable.animateTo(1.0f, spec) else animatable.snapTo(0.0f)
    }
    return remember(animatable) { MotionPulseConfirmState(animatable) }
}

internal fun pulseConfirmScale(progress: Float): Float =
    1.0f + kotlin.math.sin(progress * PI).toFloat() * 0.12f

internal fun pulseConfirmParticleAlpha(progress: Float): Float = (1.0f - progress).coerceIn(0.0f, 1.0f)

internal fun pulseConfirmParticleOffset(progress: Float, index: Int, distancePx: Float): Offset {
    val angle = index * (2.0 * PI / 6.0) - PI / 2.0
    val distance = progress * distancePx
    return Offset((kotlin.math.cos(angle) * distance).toFloat(), (kotlin.math.sin(angle) * distance).toFloat())
}

/**
 * Pulse confirmation: scale pulse + checkmark + 6 particles + optional haptic.
 * Auto-dismisses after [timeout]. Stops on disposal.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MotionPulseConfirm(
    message: String,
    visible: Boolean,
    onDismiss: () -> Unit,
    hapticEnabled: Boolean = true,
    state: MotionPulseConfirmState = rememberMotionPulseConfirmState(visible),
    modifier: Modifier = Modifier,
) {
    val timeout = rememberMotionTheme().durations.successToastMs
    val hapticFeedback = LocalHapticFeedback.current
    LaunchedEffect(visible, message, hapticEnabled) {
        if (visible && hapticEnabled) hapticFeedback.performHapticFeedback(HapticFeedbackType.Confirm)
    }
    LaunchedEffect(visible, message, timeout) {
        if (visible) {
            delay(timeout.toLong())
            onDismiss()
        }
    }

    MotionAnimatedVisibility(visible = visible, role = EnterExitRole.Default, modifier = modifier) {
        Surface(
            shape = MaterialTheme.shapes.large,
            color = MaterialTheme.colorScheme.secondaryContainer,
            contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
            tonalElevation = 6.dp,
            shadowElevation = 4.dp,
            modifier = Modifier.semantics {
                liveRegion = LiveRegionMode.Polite
                contentDescription = message
            },
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                PulseConfirmCheckmark(state = state)
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(start = 10.dp),
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PulseConfirmCheckmark(state: MotionPulseConfirmState) {
    val color = MaterialTheme.colorScheme.primary
    Canvas(modifier = Modifier.size(36.dp).graphicsLayer {
        val scale = pulseConfirmScale(state.progress)
        scaleX = scale
        scaleY = scale
    }) {
        val progress = state.progress
        val particleAlpha = pulseConfirmParticleAlpha(progress)
        if (particleAlpha > 0.0f) {
            repeat(6) { index ->
                val offset = pulseConfirmParticleOffset(progress, index, 16.dp.toPx())
                val particleSize = 2.5.dp.toPx()
                drawRect(
                    color = color,
                    topLeft = Offset(
                        size.width / 2.0f + offset.x - particleSize / 2.0f,
                        size.height / 2.0f + offset.y - particleSize / 2.0f,
                    ),
                    size = Size(particleSize, particleSize),
                    alpha = particleAlpha,
                )
            }
        }
        val start = Offset(10.dp.toPx(), 18.dp.toPx())
        val middle = Offset(15.dp.toPx(), 23.dp.toPx())
        val end = Offset(26.dp.toPx(), 12.dp.toPx())
        val strokeWidth = 2.5.dp.toPx()

        if (progress > 0.0f) {
            val firstFraction = (progress * 2.0f).coerceAtMost(1.0f)
            drawLine(
                color = color,
                start = start,
                end = Offset(
                    start.x + (middle.x - start.x) * firstFraction,
                    start.y + (middle.y - start.y) * firstFraction,
                ),
                strokeWidth = strokeWidth,
                cap = StrokeCap.Round,
            )
        }
        if (progress > 0.5f) {
            val secondFraction = ((progress - 0.5f) * 2.0f).coerceAtMost(1.0f)
            drawLine(
                color = color,
                start = middle,
                end = Offset(
                    middle.x + (end.x - middle.x) * secondFraction,
                    middle.y + (end.y - middle.y) * secondFraction,
                ),
                strokeWidth = strokeWidth,
                cap = StrokeCap.Round,
            )
        }
    }
}