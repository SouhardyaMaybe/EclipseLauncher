/*
 * Copyright 2026 Shadow
 * SPDX-License-Identifier: Apache-2.0
 *
 * System reduced-motion resolution. Direct manipulation remains direct;
 * finite spatial/state animations resolve to SnapSpec through MotionSpecs.
 */
package me.shadow.eclipselauncher.ui.motion

import android.provider.Settings
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

@Composable
fun rememberAnimatorDurationScale(): Float {
    val context = LocalContext.current
    return Settings.Global.getFloat(
        context.contentResolver,
        Settings.Global.ANIMATOR_DURATION_SCALE,
        1.0f,
    )
}

/** Pure policy kept separate from Android APIs for JVM verification. */
internal fun shouldReduceMotion(
    strategy: ReducedMotionStrategy,
    animatorDurationScale: Float,
): Boolean = when (strategy) {
    ReducedMotionStrategy.System -> animatorDurationScale == 0.0f
    ReducedMotionStrategy.ForceOn -> true
    ReducedMotionStrategy.ForceOff -> false
}

/** Resolves system settings plus the active theme before providing a subtree. */
@Composable
fun rememberReducedMotion(): Boolean = shouldReduceMotion(
    strategy = LocalMotionTheme.current.reduction,
    animatorDurationScale = rememberAnimatorDurationScale(),
)

/** Reads the value installed by [MotionTheme]. */
@Composable
fun isReducedMotion(): Boolean = LocalReducedMotion.current
