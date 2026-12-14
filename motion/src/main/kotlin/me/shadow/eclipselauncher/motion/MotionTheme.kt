/*
 * Copyright 2026 Shadow
 * SPDX-License-Identifier: Apache-2.0
 *
 * App, subtree, and per-call motion configuration. The Material 3 scheme is
 * stored directly; no speculative duration/easing accessors are invented.
 */
package me.shadow.eclipselauncher.motion

import androidx.compose.animation.core.SpringSpec
import androidx.compose.material3.MotionScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.compositionLocalOf

/** How reduced motion is selected for a theme or subtree. */
enum class ReducedMotionStrategy {
    System,
    ForceOn,
    ForceOff,
}

@Immutable
data class MotionDurations(
    val themeSwitch: Int = MotionDuration.THEME_SWITCH,
    val staggerItem: Int = MotionDuration.STAGGER_ITEM,
    val staggerCap: Int = MotionDuration.STAGGER_CAP,
    val autoRotation: Int = MotionDuration.AUTO_ROTATION,
    val holdToHoverMs: Int = MotionDuration.HOLD_TO_HOVER,
    val successToastMs: Int = MotionDuration.SUCCESS_TOAST,
    val tooltipShowMs: Int = MotionDuration.TOOLTIP_SHOW,
    val tooltipHideMs: Int = MotionDuration.TOOLTIP_HIDE,
    val sharedElementMs: Int = MotionDuration.SHARED_ELEMENT,
    val skeletonMs: Int = MotionDuration.SKELETON,
    val particleMs: Int = MotionDuration.PARTICLE,
    val emptyStateMs: Int = MotionDuration.EMPTY_STATE,
) {
    fun get(role: DurationRole): Int = when (role) {
        DurationRole.ThemeSwitch -> themeSwitch
        DurationRole.StaggerItem -> staggerItem
        DurationRole.StaggerCap -> staggerCap
        DurationRole.AutoRotation -> autoRotation
        DurationRole.TooltipShow -> tooltipShowMs
        DurationRole.TooltipHide -> tooltipHideMs
        DurationRole.SharedElement -> sharedElementMs
        DurationRole.Skeleton -> skeletonMs
        DurationRole.Particle -> particleMs
        DurationRole.EmptyState -> emptyStateMs
    }
}

@Immutable
data class MotionSprings(
    val press: SpringSpec<Float> = MotionSpring.press,
    val expand: SpringSpec<Float> = MotionSpring.expand,
    val settle: SpringSpec<Float> = MotionSpring.settle,
    val emphasized: SpringSpec<Float> = MotionSpring.emphasized,
    val rubberBand: SpringSpec<Float> = MotionSpring.rubberBand,
    val bouncy: SpringSpec<Float> = MotionSpring.bouncy,
    val stiff: SpringSpec<Float> = MotionSpring.stiff,
    val snappy: SpringSpec<Float> = MotionSpring.snappy,
) {
    fun get(role: SpringRole): SpringSpec<Float> = when (role) {
        SpringRole.Press -> press
        SpringRole.Expand -> expand
        SpringRole.Settle -> settle
        SpringRole.Emphasized -> emphasized
        SpringRole.RubberBand -> rubberBand
        SpringRole.Bouncy -> bouncy
        SpringRole.Stiff -> stiff
        SpringRole.Snappy -> snappy
    }
}

@Immutable
data class MotionDistances(
    val pressScale: Float = MotionDistance.PRESS_SCALE,
    val hoverScale: Float = MotionDistance.HOVER_SCALE,
    val enterTranslateDp: Float = MotionDistance.ENTER_TRANSLATE_DP,
    val exitTranslateScale: Float = MotionDistance.EXIT_TRANSLATE_SCALE,
    val chevronRotationDeg: Float = MotionDistance.CHEVRON_ROTATION_DEG,
    val dialogInitialScale: Float = MotionDistance.DIALOG_INITIAL_SCALE,
)

@Immutable
data class MotionGestures(
    val swipeTriggerDp: Float = MotionGesture.SWIPE_TRIGGER_DP,
    val swipeMaxDragFactor: Float = MotionGesture.SWIPE_MAX_DRAG_FACTOR,
    val dragVelocityThreshold: Float = MotionGesture.DRAG_VELOCITY_THRESHOLD,
    val longPressMs: Int = MotionGesture.LONG_PRESS_MS,
)

@Immutable
data class MotionTheme(
    val scheme: MotionScheme = MotionScheme.standard(),
    val reduction: ReducedMotionStrategy = ReducedMotionStrategy.System,
    val speedScale: Float = 1.0f,
    val durations: MotionDurations = MotionDurations(),
    val springs: MotionSprings = MotionSprings(),
    val distances: MotionDistances = MotionDistances(),
    val gestures: MotionGestures = MotionGestures(),
)

val LocalMotionTheme: ProvidableCompositionLocal<MotionTheme> = compositionLocalOf {
    MotionTheme()
}

val LocalReducedMotion: ProvidableCompositionLocal<Boolean> = compositionLocalOf {
    false
}

/** Installs app motion configuration and the resolved reduced-motion state. */
@Composable
fun MotionTheme(
    theme: MotionTheme = MotionTheme(),
    reducedMotion: Boolean = false,
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(
        LocalMotionTheme provides theme,
        LocalReducedMotion provides reducedMotion,
        content = content,
    )
}

/** Overrides only one subtree without mutating its parent theme. */
@Composable
fun MotionThemeScope(
    theme: MotionTheme = LocalMotionTheme.current,
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(LocalMotionTheme provides theme, content = content)
}

@Composable
fun rememberMotionTheme(): MotionTheme = LocalMotionTheme.current

/** Per-call semantic overrides. Null values inherit the subtree theme. */
@Immutable
data class MotionValues(
    val speedScale: Float? = null,
    val durations: MotionDurations? = null,
    val springs: MotionSprings? = null,
    val distances: MotionDistances? = null,
    val gestures: MotionGestures? = null,
)

fun MotionTheme.withOverrides(values: MotionValues): MotionTheme = copy(
    speedScale = values.speedScale ?: speedScale,
    durations = values.durations ?: durations,
    springs = values.springs ?: springs,
    distances = values.distances ?: distances,
    gestures = values.gestures ?: gestures,
)

/** Documented escape hatch for a genuinely exceptional hard-coded spec. */
@MustBeDocumented
@Retention(AnnotationRetention.SOURCE)
@Target(AnnotationTarget.CLASS, AnnotationTarget.FUNCTION, AnnotationTarget.PROPERTY)
annotation class MotionOverride(val reason: String)
