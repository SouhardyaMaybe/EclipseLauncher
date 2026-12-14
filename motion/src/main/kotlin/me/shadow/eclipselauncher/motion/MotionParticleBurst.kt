/*
 * Copyright 2026 Shadow
 * SPDX-License-Identifier: Apache-2.0
 *
 * Particle burst: radial emission of 6-12 particles, 600ms.
 * Used for success, delete, favorite actions.
 */
package me.shadow.eclipselauncher.motion

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Stable
class MotionParticleBurstState internal constructor(
    internal val animatable: Animatable<Float, AnimationVector1D>,
) {
    val progress: Float get() = animatable.value
    val isRunning: Boolean get() = animatable.isRunning
}

@Composable
fun rememberMotionParticleBurstState(
    trigger: Boolean,
    spec: FiniteAnimationSpec<Float> = androidx.compose.animation.core.tween(
        durationMillis = 600,
        easing = androidx.compose.animation.core.EaseOut,
    ),
): MotionParticleBurstState {
    val animatable = remember { Animatable(0.0f) }
    LaunchedEffect(trigger, spec) {
        if (trigger) {
            animatable.snapTo(0.0f)
            animatable.animateTo(1.0f, spec)
        }
    }
    return remember(animatable) { MotionParticleBurstState(animatable) }
}

internal fun particleBurstAlpha(progress: Float): Float = (1.0f - progress).coerceIn(0.0f, 1.0f)

internal fun particleBurstOffset(progress: Float, index: Int, count: Int, distancePx: Float): Offset {
    val angle = index * (2.0 * PI / count) - PI / 2.0
    val distance = progress * distancePx
    return Offset((kotlin.math.cos(angle) * distance).toFloat(), (kotlin.math.sin(angle) * distance).toFloat())
}

internal fun particleBurstScale(progress: Float): Float = 1.0f - progress * 0.8f

/**
 * Particle burst: emits 8-12 particles radially, fades out.
 * Call with trigger = true to fire.
 */
@Composable
fun MotionParticleBurst(
    trigger: Boolean,
    state: MotionParticleBurstState = rememberMotionParticleBurstState(trigger),
    particleCount: Int = 8,
    color: androidx.compose.ui.graphics.Color = androidx.compose.material3.MaterialTheme.colorScheme.primary,
    particleSizeDp: androidx.compose.ui.unit.Dp = 3.dp,
    maxDistanceDp: androidx.compose.ui.unit.Dp = 32.dp,
    modifier: Modifier = Modifier,
) {
    val progress = state.progress
    val alpha = particleBurstAlpha(progress)

    if (alpha > 0.0f) {
        Box(modifier = modifier.size(64.dp)) {
            Canvas(modifier = Modifier.size(64.dp).graphicsLayer {
                scaleX = 1.0f
                scaleY = 1.0f
            }) {
                val particleSize = particleSizeDp.toPx()
                val distancePx = maxDistanceDp.toPx()
                val centerX = size.width / 2f
                val centerY = size.height / 2f

                repeat(particleCount) { index ->
                    val offset = particleBurstOffset(progress, index, particleCount, distancePx)
                    val particleAlpha = alpha * particleBurstScale(progress)
                    val particleScale = particleBurstScale(progress)

                    drawRect(
                        color = color.copy(alpha = particleAlpha),
                        topLeft = Offset(
                            centerX + offset.x - particleSize * particleScale / 2f,
                            centerY + offset.y - particleSize * particleScale / 2f,
                        ),
                        size = Size(particleSize * particleScale, particleSize * particleScale),
                    )
                }
            }
        }
    }
}

/**
 * Convenience: fire-and-forget particle burst with callback.
 */
@Composable
fun ParticleBurst(
    trigger: Boolean,
    onComplete: () -> Unit = {},
    color: androidx.compose.ui.graphics.Color = androidx.compose.material3.MaterialTheme.colorScheme.primary,
) {
    val state = rememberMotionParticleBurstState(trigger)
    LaunchedEffect(trigger) {
        if (trigger) {
            // Wait for animation to complete
            kotlinx.coroutines.delay(600L)
            onComplete()
        }
    }
    MotionParticleBurst(trigger = trigger, state = state, color = color)
}