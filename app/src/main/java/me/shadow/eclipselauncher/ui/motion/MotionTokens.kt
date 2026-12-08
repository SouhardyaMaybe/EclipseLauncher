/*
 * Copyright 2026 Shadow
 * SPDX-License-Identifier: Apache-2.0
 *
 * Centralised motion tokens. Every duration, easing curve, spring config,
 * distance/scale value, and gesture threshold lives here. Components and
 * modifiers read from these tokens; no raw animation specs at call sites.
 */
package me.shadow.eclipselauncher.ui.motion

import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.runtime.Immutable
import androidx.compose.ui.unit.Dp
import kotlin.math.pow

/**
 * Duration tokens keyed by semantic role. Values are starting guidelines
 * from MOTION_MAP.md; adjust per-component where distance, frequency, or
 * complexity justify it. Frequently repeated interactions must feel immediate.
 */
@Immutable
object MotionDuration {
    // Press / immediate feedback
    const val PRESS_FEEDBACK = 100      // Button press scale, ripple
    const val HOVER_FOCUS = 150         // Hover/focus transitions

    // Selection / toggle
    const val CHECKBOX_TOGGLE = 150     // Checkbox check/uncheck
    const val SWITCH_TOGGLE = 200       // Switch thumb slide
    const val ICON_MORPH = 200          // Icon transformation (search→close)

    // Disclosure / expand
    const val TOOLTIP = 150             // Tooltip show/hide
    const val DROPDOWN = 200            // Dropdown/menu expand
    const val ACCORDION = 250           // Accordion expand/collapse

    // Overlays
    const val BOTTOM_SHEET = 300        // Bottom sheet enter/exit
    const val DIALOG = 250              // Dialog enter/exit
    const val SNACKBAR = 200            // Snackbar enter/exit

    // Navigation
    const val PAGE_TRANSITION = 300     // Screen-to-screen
    const val SHARED_ELEMENT = 350      // Shared element morph

    // Layout
    const val LARGE_LAYOUT = 400        // Major layout restructure

    // Continuous
    const val AUTO_ROTATION = 10000     // Skin model auto-rotation

    // Stagger
    const val STAGGER_ITEM = 20         // Per-item stagger delay
    const val STAGGER_CAP = 200         // Max stagger delay
}

/**
 * Easing tokens with custom curves for specific cases (ZL2 enter translate,
 * Fluent-style ease-out, slight overshoot for emphasis).
 */
@Immutable
object MotionEasing {
    // Custom for specific cases
    val enterTranslate: Easing = EnterTranslateEasing

    // Fluent-style ease-out: 1 - (1 - f)^power
    fun easeOutFluent(power: Int = 3): Easing = EaseOutFluent(power)

    // Slight overshoot for emphasis (cubic-bezier with overshoot)
    fun easeOutBack(power: Int = 3): Easing = EaseOutBack(power)

    // Semantic aliases - these will be resolved from MaterialTheme at runtime
    val press: Easing = LinearEasing  // Placeholder, resolved via theme
    val expand: Easing = LinearEasing
    val collapse: Easing = LinearEasing
    val pageForward: Easing = LinearEasing
    val pageBack: Easing = LinearEasing
}

/**
 * Spring configurations keyed by semantic role.
 */
@Immutable
object MotionSpring {
    // Gentle press feedback (button scale)
    val press = spring(
        dampingRatio = Spring.DampingRatioMediumBouncy,
        stiffness = Spring.StiffnessMediumLow
    )

    // Expand/collapse (accordion, dropdown, sheet)
    val expand = spring(
        dampingRatio = Spring.DampingRatioMedium,
        stiffness = Spring.StiffnessMedium
    )

    // Settle (drag release, swipe back)
    val settle = spring(
        dampingRatio = Spring.DampingRatioHighMedium,
        stiffness = Spring.StiffnessMedium
    )

    // Emphasized (shared element, hero)
    val emphasized = spring(
        dampingRatio = Spring.DampingRatioMedium,
        stiffness = Spring.StiffnessHigh
    )
}

/**
 * Distance, scale, and rotation tokens.
 */
@Immutable
object MotionDistance {
    const val PRESS_SCALE = 0.95f
    const val HOVER_SCALE = 1.02f
    const val ENTER_TRANSLATE_DP = 40f  // dp as Float, converted at use site
    const val EXIT_TRANSLATE_SCALE = 6f / 16f
    const val CHEVRON_ROTATION_DEG = 180f
}

/**
 * Gesture thresholds and velocity handling.
 */
@Immutable
object MotionGesture {
    const val SWIPE_TRIGGER_DP = 80f
    const val SWIPE_MAX_DRAG_FACTOR = 1.5f
    const val SWIPE_BACK_DURATION = 220
    const val DRAG_VELOCITY_THRESHOLD = 500f
    const val LONG_PRESS_MS = 500
}

/**
 * Semantic role enums for selecting the right token bundle.
 */
enum class DurationRole {
    PressFeedback, HoverFocus, CheckboxToggle, SwitchToggle, IconMorph,
    Tooltip, Dropdown, Accordion, BottomSheet, Dialog, Snackbar,
    PageTransition, SharedElement, LargeLayout, AutoRotation,
    StaggerItem, StaggerCap
}

enum class EasingRole {
    Standard, Emphasized, EnterTranslate, Press, Expand, Collapse,
    PageForward, PageBack
}

enum class SpringRole {
    Press, Expand, Settle, Emphasized
}

enum class DistanceRole {
    PressScale, HoverScale, EnterTranslate, ExitTranslateScale, ChevronRotation
}

enum class GestureRole {
    SwipeTrigger, SwipeMaxDragFactor, SwipeBackDuration,
    DragVelocityThreshold, LongPress
}

enum class EnterExitRole {
    Default, Dropdown, Dialog, BottomSheet, Tooltip, Page
}

enum class ExpandRole {
    Default, Accordion, Dropdown, BottomSheet, Dialog
}

enum class SwapRole {
    Default, Tab, Page
}

enum class ListRole {
    Default, Staggered, Reordering
}

enum class StateRole {
    Default, Button, Card, Page
}

/**
 * Custom easing: ZL2-style enter translate (fast initial, slow settle).
 */
internal object EnterTranslateEasing : Easing {
    override fun transform(fraction: Float): Float = when {
        fraction <= 0f -> 0f
        fraction >= 1f -> 1f
        else -> 1f - (1f - fraction) * (1f - fraction) * (1f - fraction)
    }
}

/**
 * Fluent-style ease-out: 1 - (1 - f)^power.
 */
internal class EaseOutFluent(private val power: Int) : Easing {
    override fun transform(fraction: Float): Float = when {
        fraction <= 0f -> 0f
        fraction >= 1f -> 1f
        else -> 1f - (1f - fraction).pow(power.toDouble()).toFloat()
    }
}

/**
 * Ease-out with slight overshoot (back easing).
 */
internal class EaseOutBack(private val power: Int) : Easing {
    override fun transform(fraction: Float): Float = when {
        fraction <= 0f -> 0f
        fraction >= 1f -> 1f
        else -> {
            val c = 1.70158 * 1.5
            val t = fraction - 1f
            1f + t * t * ((c + 1f) * t + c)
        }
    }
}