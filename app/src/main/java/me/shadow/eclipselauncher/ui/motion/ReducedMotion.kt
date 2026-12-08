/*
 * Copyright 2026 Shadow
 * SPDX-License-Identifier: Apache-2.0
 *
 * Reduced-motion detection and fallback behaviour. Every primitive checks
 * isReducedMotion() and provides an instant/snap alternative when true.
 */
package me.shadow.eclipselauncher.ui.motion

import android.content.Context
import android.provider.Settings
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.SnapSpec
import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.TweenSpec
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext

/**
 * Reads the system animator duration scale. Returns 0.0 when the user has
 * disabled animations in Accessibility settings, 1.0 for normal, and other
 * values for custom speeds.
 */
@Composable
fun rememberAnimatorDurationScale(): Float {
    val context = LocalContext.current
    val configuration = LocalConfiguration.current
    // The scale is available from API 26+ via configuration.animatorDurationScale
    // but some devices only expose it via Settings.Global.
    val fromConfig = configuration.animatorDurationScale
    return if (fromConfig > 0f) {
        fromConfig
    } else {
        // Fallback for devices where config doesn't expose it
        Settings.Global.getFloat(
            context.contentResolver,
            Settings.Global.ANIMATOR_DURATION_SCALE,
            1.0f,
        )
    }
}

/**
 * Determines if reduced motion should apply based on:
 * 1. System animator duration scale == 0 (user disabled animations)
 * 2. MotionTheme.reducedMotion == ForceOn
 * 3. ForceOff in theme overrides system setting
 */
@Composable
fun rememberReducedMotion(): Boolean {
    val theme = rememberMotionTheme()
    val systemScale = rememberAnimatorDurationScale()

    return when (theme.reducedMotion) {
        ReducedMotionStrategy.ForceOn -> true
        ReducedMotionStrategy.ForceOff -> false
        ReducedMotionStrategy.System -> systemScale == 0f
    }
}

/**
 * Reduced-motion fallbacks for each animation type.
 * Primitives use these to instantly reach the target state.
 */
object ReducedMotionFallbacks {
    /** Instant spec: no animation, immediate value. */
    val snap: SnapSpec = SnapSpec()

    /** Returns the appropriate spec based on reduced-motion state. */
    @Composable
    fun <T> specOrSnap(
        fullSpec: AnimationSpec<T>,
        reduced: Boolean = isReducedMotion(),
    ): AnimationSpec<T> = if (reduced) snap as AnimationSpec<T> else fullSpec

    /** Spring spec or instant. */
    @Composable
    fun springOrSnap(
        springSpec: SpringSpec<Float>,
        reduced: Boolean = isReducedMotion(),
    ): AnimationSpec<Float> = if (reduced) snap else springSpec

    /** Tween spec or instant. */
    @Composable
    fun tweenOrSnap(
        tweenSpec: TweenSpec,
        reduced: Boolean = isReducedMotion(),
    ): AnimationSpec<Float> = if (reduced) snap else tweenSpec

    /** Returns 0 for durations, 1f for scales, 0f for translates when reduced. */
    @Composable
    fun <T> valueOrZero(
        fullValue: T,
        zeroValue: T,
        reduced: Boolean = isReducedMotion(),
    ): T = if (reduced) zeroValue else fullValue
}

/**
 * Standard reduced-motion behaviour table (from MOTION_DESIGN.md):
 *
 * | Animation Type        | Reduced Motion Fallback              |
 * |-----------------------|--------------------------------------|
 * | Press feedback        | None (instant scale)                 |
 * | Fade in/out           | Instant (snap)                       |
 * | Slide/translate       | None (snap to position)              |
 * | Expand/collapse       | Instant height change                |
 * | Scale                 | None (snap)                          |
 * | Rotation              | None (snap)                          |
 * | Spring                | Instant (snapTo)                     |
 * | Stagger               | All simultaneous (staggerItem = 0)   |
 * | Continuous (rotation) | Paused/stopped                       |
 *
 * Use [isReducedMotion] in primitives to select the appropriate fallback.
 */
@Composable
fun isReducedMotion(): Boolean = LocalReducedMotion.current