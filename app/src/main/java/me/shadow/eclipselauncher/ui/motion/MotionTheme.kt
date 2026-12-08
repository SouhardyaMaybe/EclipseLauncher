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
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.Spring
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Reduced-motion strategy: follow system setting, force on, or force off.
 * System reads the animator duration scale; ForceOn/ForceOff are for testing
 * and for user preference overrides in Settings.
 */
enum class ReducedMotionStrategy {
    System,      // Follow system animator duration scale
    ForceOn,     // Always reduced (for testing or user preference)
    ForceOff     // Never reduced (for testing)
}

/**
 * Semantic token holders (overrideable per-field). All values default to
 * the MotionTokens constants but can be overridden at any of the three levels.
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
    val standard: Easing = MaterialTheme.motionScheme.standard.easing,
    val emphasized: Easing = MaterialTheme.motionScheme.emphasized.easing,
    val enterTranslate: Easing = MotionEasing.enterTranslate,
    val press: Easing = MotionEasing.press,
    val expand: Easing = MotionEasing.expand,
    val collapse: Easing = MotionEasing.collapse,
    val pageForward: Easing = MotionEasing.pageForward,
    val pageBack: Easing = MotionEasing.pageBack,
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
    val enterTranslateDp: Dp = MotionDistance.ENTER_TRANSLATE_DP,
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
    val swipeTriggerDp: Dp = MotionGesture.SWIPE_TRIGGER_DP,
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
 * Complete motion theme. Construct via [fromMaterial3] for M3-aligned defaults,
 * then override individual fields at any of the three levels.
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
        /** Creates a theme aligned with Material 3 motionScheme. */
        fun fromMaterial3(): MotionTheme = MotionTheme(
            durations = MotionDurations(),
            easings = MotionEasings(),
            springs = MotionSprings(),
            distances = MotionDistances(),
            gestures = MotionGestures(),
            reducedMotion = ReducedMotionStrategy.System
        )
    }
}

/** CompositionLocal for the motion theme. */
val LocalMotionTheme: ProvidableCompositionLocal<MotionTheme> = compositionLocalOf {
    MotionTheme.fromMaterial3()
}

/** CompositionLocal for reduced-motion state (derived from system + theme). */
val LocalReducedMotion: ProvidableCompositionLocal<Boolean> = compositionLocalOf {
    false
}

/**
 * Applies the motion theme and reduced-motion state to the composition tree.
 * Wrap your app (or a subtree) with this to enable token-driven motion.
 */
@Composable
fun MotionTheme(
    theme: MotionTheme = MotionTheme.fromMaterial3(),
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

/** Check if reduced motion is active (system + theme + subtree). */
@Composable
fun isReducedMotion(): Boolean = LocalReducedMotion.current

/**
 * Per-call override marker. When you genuinely need a hard-coded value
 * (e.g., platform splash cap, accessibility requirement), wrap it with
 * @MotionOverride(reason = "..."). The CI consistency check will allow
 * raw animation specs only when this annotation is present with a non-empty reason.
 */
@MustBeDocumented
@Retention(AnnotationRetention.SOURCE)
@Target(
    AnnotationTarget.FUNCTION,
    AnnotationTarget.PROPERTY_GETTER,
    AnnotationTarget.PROPERTY_SETTER,
    AnnotationTarget.CONSTRUCTOR,
    AnnotationTarget.PROPERTY
)
annotation class MotionOverride(
    val reason: String,
    val durationMs: Int? = null,
    val easing: String? = null,
    val spring: String? = null,
)

/**
 * Three-level override helper. Creates a new theme with only the specified
 * fields changed, preserving all other tokens. Use at subtree level via
 * CompositionLocalProvider(LocalMotionTheme provides theme.withOverrides(...)).
 */
fun MotionTheme.withOverrides(
    durations: MotionDurations? = null,
    easings: MotionEasings? = null,
    springs: MotionSprings? = null,
    distances: MotionDistances? = null,
    gestures: MotionGestures? = null,
    reducedMotion: ReducedMotionStrategy? = null,
): MotionTheme = copy(
    durations = durations ?: durations,
    easings = easings ?: easings,
    springs = springs ?: springs,
    distances = distances ?: distances,
    gestures = gestures ?: gestures,
    reducedMotion = reducedMotion ?: reducedMotion,
)

/** Convenience for single-field overrides at call sites. */
@Immutable
data class MotionOverrideValues(
    val durationMs: Int? = null,
    val easing: Easing? = null,
    val spring: SpringSpec<Float>? = null,
    val scale: Float? = null,
    val translateDp: Dp? = null,
)