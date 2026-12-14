/*
 * Copyright 2026 Shadow
 * SPDX-License-Identifier: Apache-2.0
 *
 * Semantic role to real Material 3 spec resolution, including speed and
 * reduced-motion behavior. This is the only place specs are selected.
 */
package me.shadow.eclipselauncher.motion

import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.TweenSpec
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable

object MotionSpecResolver {
    fun <T> specForRole(
        theme: MotionTheme,
        role: MotionRole,
        animatorDurationScale: Float = 1.0f,
    ): FiniteAnimationSpec<T> {
        if (shouldReduceMotion(theme.reduction, animatorDurationScale)) return snap()

        val spec: FiniteAnimationSpec<T> = when (role) {
            MotionRole.ENTER -> theme.scheme.defaultSpatialSpec()
            MotionRole.EXIT -> theme.scheme.fastSpatialSpec()
            MotionRole.PRESS -> theme.scheme.fastSpatialSpec()
            MotionRole.EXPAND -> theme.scheme.defaultSpatialSpec()
            MotionRole.COLLAPSE -> theme.scheme.fastSpatialSpec()
            MotionRole.EMPHASIZE -> theme.scheme.slowSpatialSpec()
            MotionRole.COLOR -> theme.scheme.defaultEffectsSpec()
            MotionRole.FOCUS -> theme.scheme.fastEffectsSpec()
            MotionRole.ICON_MORPH -> theme.scheme.defaultEffectsSpec()
            MotionRole.PROGRESS -> theme.scheme.defaultEffectsSpec()
            MotionRole.GESTURE_RELEASE -> theme.scheme.defaultSpatialSpec()
            MotionRole.THEME -> tween(
                durationMillis = theme.durations.themeSwitch,
                easing = MotionEasing.standard,
            )
            MotionRole.TOOLTIP -> tween(
                durationMillis = theme.durations.tooltipShowMs,
                easing = MotionEasing.easeOutFluent(3),
            )
            MotionRole.SHARED_ELEMENT -> tween(
                durationMillis = theme.durations.sharedElementMs,
                easing = MotionEasing.standard,
            )
            MotionRole.SKELETON -> tween(
                durationMillis = theme.durations.skeletonMs,
                easing = MotionEasing.easeOutFluent(3),
            )
            MotionRole.PARTICLE -> tween(
                durationMillis = theme.durations.particleMs,
                easing = MotionEasing.easeOutFluent(3),
            )
            MotionRole.EMPTY_STATE -> tween(
                durationMillis = theme.durations.emptyStateMs,
                easing = MotionEasing.standard,
            )
        }
        val systemScale = if (theme.reduction == ReducedMotionStrategy.System) {
            animatorDurationScale
        } else {
            1.0f
        }
        return spec.withSpeed(theme.speedScale * systemScale)
    }

    private fun <T> FiniteAnimationSpec<T>.withSpeed(speedScale: Float): FiniteAnimationSpec<T> {
        val scale = speedScale.coerceIn(0.1f, 4.0f)
        if (scale == 1.0f) return this
        return when (this) {
            is SpringSpec -> SpringSpec(
                dampingRatio = dampingRatio,
                stiffness = stiffness / scale,
                visibilityThreshold = visibilityThreshold,
            )
            is TweenSpec -> TweenSpec(
                durationMillis = (durationMillis / scale).toInt().coerceAtLeast(1),
                delay = delay,
                easing = easing,
            )
            else -> this
        }
    }
}

/** Resolves one role using app theme, subtree, and per-call values. */
@Composable
fun <T> motionSpec(
    role: MotionRole,
    values: MotionValues = MotionValues(),
): FiniteAnimationSpec<T> {
    val theme = LocalMotionTheme.current.withOverrides(values)
    return MotionSpecResolver.specForRole(
        theme = theme,
        role = role,
        animatorDurationScale = rememberAnimatorDurationScale(),
    )
}
