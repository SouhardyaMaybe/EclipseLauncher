/*
 * Copyright 2026 Shadow
 * SPDX-License-Identifier: Apache-2.0
 *
 * Motion theme system: CompositionLocal provider for motion tokens with
 * three override levels (theme, subtree, per-call) and reduced-motion support.
 */
package me.shadow.eclipselauncher.ui.motion

import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.unit.Dp

/**
 * Reduced-motion strategy: follow system setting, force on, or force off.
 */
enum class ReducedMotionStrategy {
    System, ForceOn, ForceOff
}

/**
 * Semantic token holders (overrideable per-field).
 */
@Immutable
data class MotionDurations(
    val pressFeedback: Int = MotionDuration.PRESS_FEEDBACK,
    val hoverFocus: Int = MotionDuration.HOVER_FOCUS,
    val checkboxToggle: Int = MotionDuration.CHECKBOX_TOGGLE,
    val switchToggle: Int = MotionDuration.SWITCH_TOGGLE,
    val iconMorph: Int = MotionDuration.ICON_MORPH,
    val tooltip: Int = MotionDuration.TOOLTIP,
    val dropdown: Int = MotionDuration.DROPDOWN,
    val accordion: Int = MotionDuration.ACCORDION,
    val bottomSheet: Int = MotionDuration.BOTTOM_SHEET,
    val dialog: Int = MotionDuration.DIALOG,
    val snackbar: Int = MotionDuration.SNACKBAR,
    val pageTransition: Int = MotionDuration.PAGE_TRANSITION,
    val sharedElement: Int = MotionDuration.SHARED_ELEMENT,
    val largeLayout: Int = MotionDuration.LARGE_LAYOUT,
    val autoRotation: Int = MotionDuration.AUTO_ROTATION,
    val staggerItem: Int = MotionDuration.STAGGER_ITEM,
    val staggerCap: Int = MotionDuration.STAGGER_CAP,
) {
    fun get(role: DurationRole): Int = when (role) {
        DurationRole.PressFeedback -> pressFeedback
        DurationRole.HoverFocus -> hoverFocus
        DurationRole.CheckboxToggle -> checkboxToggle
        DurationRole.SwitchToggle -> switchToggle
        DurationRole.IconMorph -> iconMorph
        DurationRole.Tooltip -> tooltip
        DurationRole.Dropdown -> dropdown
        DurationRole.Accordion -> accordion
        DurationRole.BottomSheet -> bottomSheet
        DurationRole.Dialog -> dialog
        DurationRole.Snackbar -> snackbar
        DurationRole.PageTransition -> pageTransition
        DurationRole.SharedElement -> sharedElement
        DurationRole.LargeLayout -> largeLayout
        DurationRole.AutoRotation -> autoRotation
        DurationRole.StaggerItem -> staggerItem
        DurationRole.StaggerCap -> staggerCap
    }
}

@Immutable
data class MotionEasings(
    val standard: Easing = LinearEasing,
    val emphasized: Easing = LinearEasing,
    val enterTranslate: Easing = MotionEasing.enterTranslate,
    val press: Easing = LinearEasing,
    val expand: Easing = LinearEasing,
    val collapse: Easing = LinearEasing,
    val pageForward: Easing = LinearEasing,
    val pageBack: Easing = LinearEasing,
) {
    fun get(role: EasingRole): Easing = when (role) {
        EasingRole.Standard -> standard
        EasingRole.Emphasized -> emphasized
        EasingRole.EnterTranslate -> enterTranslate
        EasingRole.Press -> press
        EasingRole.Expand -> expand
        EasingRole.Collapse -> collapse
        EasingRole.PageForward -> pageForward
        EasingRole.PageBack -> pageBack
    }
}

@Immutable
data class MotionSprings(
    val press: SpringSpec<Float> = MotionSpring.press,
    val expand: SpringSpec<Float> = MotionSpring.expand,
    val settle: SpringSpec<Float> = MotionSpring.settle,
    val emphasized: SpringSpec<Float> = MotionSpring.emphasized,
) {
    fun get(role: SpringRole): SpringSpec<Float> = when (role) {
        SpringRole.Press -> press
        SpringRole.Expand -> expand
        SpringRole.Settle -> settle
        SpringRole.Emphasized -> emphasized
    }
}

@Immutable
data class MotionDistances(
    val pressScale: Float = MotionDistance.PRESS_SCALE,
    val hoverScale: Float = MotionDistance.HOVER_SCALE,
    val enterTranslateDp: Float = MotionDistance.ENTER_TRANSLATE_DP,
    val exitTranslateScale: Float = MotionDistance.EXIT_TRANSLATE_SCALE,
    val chevronRotationDeg: Float = MotionDistance.CHEVRON_ROTATION_DEG,
) {
    fun get(role: DistanceRole): Any = when (role) {
        DistanceRole.PressScale -> pressScale
        DistanceRole.HoverScale -> hoverScale
        DistanceRole.EnterTranslate -> enterTranslateDp
        DistanceRole.ExitTranslateScale -> exitTranslateScale
        DistanceRole.ChevronRotation -> chevronRotationDeg
    }
}

@Immutable
data class MotionGestures(
    val swipeTriggerDp: Float = MotionGesture.SWIPE_TRIGGER_DP,
    val swipeMaxDragFactor: Float = MotionGesture.SWIPE_MAX_DRAG_FACTOR,
    val swipeBackDurationMs: Int = MotionGesture.SWIPE_BACK_DURATION,
    val dragVelocityThreshold: Float = MotionGesture.DRAG_VELOCITY_THRESHOLD,
    val longPressMs: Int = MotionGesture.LONG_PRESS_MS,
) {
    fun get(role: GestureRole): Any = when (role) {
        GestureRole.SwipeTrigger -> swipeTriggerDp
        GestureRole.SwipeMaxDragFactor -> swipeMaxDragFactor
        GestureRole.SwipeBackDuration -> swipeBackDurationMs
        GestureRole.DragVelocityThreshold -> dragVelocityThreshold
        GestureRole.LongPress -> longPressMs
    }
}

/**
 * Complete motion theme. Construct via [fromMaterial3] for M3-aligned defaults.
 */
@Immutable
data class MotionTheme(
    val durations: MotionDurations = MotionDurations(),
    val easings: MotionEasings = MotionEasings(),
    val springs: MotionSprings = MotionSprings(),
    val distances: MotionDistances = MotionDistances(),
    val gestures: MotionGestures = MotionGestures(),
    val reducedMotion: ReducedMotionStrategy = ReducedMotionStrategy.System,
) {
    companion object {
        @Composable
        fun fromMaterial3(): MotionTheme {
            val m3Scheme = MaterialTheme.motionScheme
            return MotionTheme(
                durations = MotionDurations(),
                easings = MotionEasings(
                    standard = m3Scheme.standard.easing,
                    emphasized = m3Scheme.emphasized.easing,
                ),
                springs = MotionSprings(),
                distances = MotionDistances(),
                gestures = MotionGestures(),
                reducedMotion = ReducedMotionStrategy.System,
            )
        }
    }
}

/** CompositionLocal for the motion theme. */
val LocalMotionTheme: ProvidableCompositionLocal<MotionTheme> = compositionLocalOf {
    // Default fallback - will be overridden by MotionTheme provider
    MotionTheme(
        durations = MotionDurations(),
        easings = MotionEasings(),
        springs = MotionSprings(),
        distances = MotionDistances(),
        gestures = MotionGestures(),
        reducedMotion = ReducedMotionStrategy.System,
    )
}

/** CompositionLocal for reduced-motion state. */
val LocalReducedMotion: ProvidableCompositionLocal<Boolean> = compositionLocalOf {
    false
}

/**
 * Applies the motion theme and reduced-motion state to the composition tree.
 */
@Composable
fun MotionTheme(
    theme: MotionTheme,
    reducedMotion: Boolean = false,
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(
        LocalMotionTheme provides theme,
        LocalReducedMotion provides reducedMotion,
        content = content,
    )
}

/** Access the current motion theme. */
@Composable
fun rememberMotionTheme(): MotionTheme = LocalMotionTheme.current

/** Check if reduced motion is active. */
@Composable
fun isReducedMotion(): Boolean = LocalReducedMotion.current

/**
 * Per-call override marker. When you genuinely need a hard-coded value,
 * wrap it with @MotionOverride(reason = "...").
 */
@MustBeDocumented
@Retention(AnnotationRetention.SOURCE)
@Target(
    AnnotationTarget.FUNCTION,
    AnnotationTarget.PROPERTY_GETTER,
    AnnotationTarget.PROPERTY_SETTER,
    AnnotationTarget.CONSTRUCTOR,
    AnnotationTarget.PROPERTY,
)
annotation class MotionOverride(
    val reason: String,
    val durationMs: Int = -1,
    val easing: String = "",
    val spring: String = "",
)

/**
 * Three-level override helper. Creates a new theme with only the specified
 * fields changed, preserving all other tokens.
 */
fun MotionTheme.withOverrides(
    durations: MotionDurations? = null,
    easings: MotionEasings? = null,
    springs: MotionSprings? = null,
    distances: MotionDistances? = null,
    gestures: MotionGestures? = null,
    reducedMotion: ReducedMotionStrategy? = null,
): MotionTheme = copy(
    durations = durations ?: this.durations,
    easings = easings ?: this.easings,
    springs = springs ?: this.springs,
    distances = distances ?: this.distances,
    gestures = gestures ?: this.gestures,
    reducedMotion = reducedMotion ?: this.reducedMotion,
)

/** Convenience for single-field overrides at call sites. */
@Immutable
data class MotionOverrideValues(
    val durationMs: Int? = null,
    val easing: Easing? = null,
    val spring: SpringSpec<Float>? = null,
    val scale: Float? = null,
    val translateDp: Float? = null,
)