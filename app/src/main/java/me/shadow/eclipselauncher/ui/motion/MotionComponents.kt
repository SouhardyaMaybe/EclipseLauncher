/*
 * Copyright 2026 Shadow
 * SPDX-License-Identifier: Apache-2.0
 *
 * Semantic enter/exit building blocks shared by screens and overlays.
 */
package me.shadow.eclipselauncher.ui.motion

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.Crossfade
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt

@Composable
fun MotionAnimatedVisibility(
    visible: Boolean,
    role: EnterExitRole = EnterExitRole.Default,
    modifier: Modifier = Modifier,
    content: @Composable AnimatedVisibilityScope.() -> Unit,
) {
    val theme = rememberMotionTheme()
    val fadeEnterSpec = motionSpec<Float>(MotionRole.COLOR)
    val fadeExitSpec = motionSpec<Float>(MotionRole.EXIT)
    val spatialEnterSpec = motionSpec<IntOffset>(MotionRole.ENTER)
    val spatialExitSpec = motionSpec<IntOffset>(MotionRole.EXIT)
    val sizeEnterSpec = motionSpec<IntSize>(MotionRole.EXPAND)
    val sizeExitSpec = motionSpec<IntSize>(MotionRole.COLLAPSE)
    val dialogEnterSpec = motionSpec<Float>(MotionRole.ENTER)
    val dialogExitSpec = motionSpec<Float>(MotionRole.EXIT)
    val translatePx = with(LocalDensity.current) {
        theme.distances.enterTranslateDp.dp.toPx().roundToInt()
    }

    val enter: EnterTransition
    val exit: ExitTransition
    when (role) {
        EnterExitRole.Default -> {
            enter = fadeIn(fadeEnterSpec) + slideInVertically(
                initialOffsetY = { translatePx },
                animationSpec = spatialEnterSpec,
            )
            exit = fadeOut(fadeExitSpec) + slideOutVertically(
                targetOffsetY = { translatePx },
                animationSpec = spatialExitSpec,
            )
        }
        EnterExitRole.Dropdown -> {
            enter = fadeIn(fadeEnterSpec) + slideInVertically(
                initialOffsetY = { -(translatePx / 2) },
                animationSpec = spatialEnterSpec,
            )
            exit = fadeOut(fadeExitSpec) + slideOutVertically(
                targetOffsetY = { -(translatePx / 2) },
                animationSpec = spatialExitSpec,
            )
        }
        EnterExitRole.Dialog -> {
            enter = fadeIn(fadeEnterSpec) + scaleIn(
                initialScale = theme.distances.dialogInitialScale,
                animationSpec = dialogEnterSpec,
            )
            exit = fadeOut(fadeExitSpec) + scaleOut(
                targetScale = theme.distances.dialogInitialScale,
                animationSpec = dialogExitSpec,
            )
        }
        EnterExitRole.BottomSheet -> {
            enter = fadeIn(fadeEnterSpec) + slideInVertically(
                initialOffsetY = { it },
                animationSpec = spatialEnterSpec,
            )
            exit = fadeOut(fadeExitSpec) + slideOutVertically(
                targetOffsetY = { it },
                animationSpec = spatialExitSpec,
            )
        }
        EnterExitRole.Page -> {
            enter = fadeIn(fadeEnterSpec) + slideInHorizontally(
                initialOffsetX = { it },
                animationSpec = spatialEnterSpec,
            )
            exit = fadeOut(fadeExitSpec) + slideOutHorizontally(
                targetOffsetX = { -it },
                animationSpec = spatialExitSpec,
            )
        }
        EnterExitRole.Accordion -> {
            enter = fadeIn(fadeEnterSpec) + expandVertically(
                animationSpec = sizeEnterSpec,
            )
            exit = fadeOut(fadeExitSpec) + shrinkVertically(
                animationSpec = sizeExitSpec,
            )
        }
    }

    AnimatedVisibility(
        visible = visible,
        enter = enter,
        exit = exit,
        modifier = modifier,
        label = "motion-$role",
        content = content,
    )
}

/** Crossfades related content states while preserving identity and semantics. */
@Composable
fun <T> MotionCrossfade(
    targetState: T,
    modifier: Modifier = Modifier,
    content: @Composable (T) -> Unit,
) {
    Crossfade(
        targetState = targetState,
        animationSpec = motionSpec<Float>(MotionRole.COLOR),
        modifier = modifier,
        label = "motionCrossfade",
        content = content,
    )
}
