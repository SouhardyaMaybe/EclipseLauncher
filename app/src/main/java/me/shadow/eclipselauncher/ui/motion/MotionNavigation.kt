/*
 * Copyright 2026 Shadow
 * SPDX-License-Identifier: Apache-2.0
 *
 * Directional Navigation 3 transforms shared by the app and controlled-clock
 * navigation tests. Forward pushes cover from the right; pops restore from
 * the left. Reduced motion resolves to the same semantic state immediately.
 */
package me.shadow.eclipselauncher.ui.motion

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.unit.IntOffset
import androidx.navigation3.scene.Scene

@Immutable
data class MotionNavigationSpecs(
    val enterSpatial: FiniteAnimationSpec<IntOffset>,
    val exitSpatial: FiniteAnimationSpec<IntOffset>,
    val enterEffects: FiniteAnimationSpec<Float>,
    val exitEffects: FiniteAnimationSpec<Float>,
)

@Composable
fun rememberMotionNavigationSpecs(): MotionNavigationSpecs = MotionNavigationSpecs(
    enterSpatial = motionSpec(MotionRole.ENTER),
    exitSpatial = motionSpec(MotionRole.EXIT),
    enterEffects = motionSpec(MotionRole.COLOR),
    exitEffects = motionSpec(MotionRole.EXIT),
)

fun <T : Any> AnimatedContentTransitionScope<Scene<T>>.forwardMotionTransform(
    specs: MotionNavigationSpecs,
): ContentTransform =
    (slideInHorizontally(
        initialOffsetX = { it },
        animationSpec = specs.enterSpatial,
    ) + fadeIn(specs.enterEffects)) togetherWith
        (slideOutHorizontally(
            targetOffsetX = { -it / 3 },
            animationSpec = specs.exitSpatial,
        ) + fadeOut(specs.exitEffects))

fun <T : Any> AnimatedContentTransitionScope<Scene<T>>.popMotionTransform(
    specs: MotionNavigationSpecs,
): ContentTransform =
    (slideInHorizontally(
        initialOffsetX = { -it },
        animationSpec = specs.enterSpatial,
    ) + fadeIn(specs.enterEffects)) togetherWith
        (slideOutHorizontally(
            targetOffsetX = { it },
            animationSpec = specs.exitSpatial,
        ) + fadeOut(specs.exitEffects))
