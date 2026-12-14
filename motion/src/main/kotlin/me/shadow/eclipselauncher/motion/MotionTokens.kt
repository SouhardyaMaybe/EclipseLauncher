/*
 * Copyright 2026 Shadow
 * SPDX-License-Identifier: Apache-2.0
 *
 * Central motion vocabulary. Material 3's real MotionScheme supplies the
 * component specs; these tokens cover semantic roles and values it does not.
 */
package me.shadow.eclipselauncher.motion

import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.spring
import androidx.compose.runtime.Immutable
import kotlin.math.pow

/** Intent-based roles used by app components instead of raw animation specs. */
enum class MotionRole {
    ENTER,
    EXIT,
    PRESS,
    EXPAND,
    COLLAPSE,
    EMPHASIZE,
    COLOR,
    FOCUS,
    ICON_MORPH,
    PROGRESS,
    GESTURE_RELEASE,
    THEME,
    TOOLTIP,
    SHARED_ELEMENT,
    SKELETON,
    PARTICLE,
    EMPTY_STATE,
}

/** Durations for behavior not owned directly by Material's MotionScheme. */
@Immutable
object MotionDuration {
    const val THEME_SWITCH = 1000
    const val STAGGER_ITEM = 20
    const val STAGGER_CAP = 200
    const val AUTO_ROTATION = 10_000
    const val HOLD_TO_HOVER = 350
    const val SUCCESS_TOAST = 2_400
    const val TOOLTIP_SHOW = 150
    const val TOOLTIP_HIDE = 100
    const val SHARED_ELEMENT = 350
    const val SKELETON = 200
    const val PARTICLE = 600
    const val EMPTY_STATE = 250
}

/** Easing tokens for the small number of custom, non-Material transitions. */
@Immutable
object MotionEasing {
    val standard: Easing = FastOutSlowInEasing
    val enterTranslate: Easing = EnterTranslateEasing
    val linear: Easing = LinearEasing
    val anticipation: Easing = AnticipationEasing
    val overshoot: Easing = OvershootEasing
    val squashStretch: Easing = SquashStretchEasing

    fun easeOutFluent(power: Int = 3): Easing = EaseOutFluent(power)
}

internal object AnticipationEasing : Easing {
    override fun transform(fraction: Float): Float = when {
        fraction <= 0f -> 0f
        fraction >= 1f -> 1f
        fraction < 0.3f -> fraction * 0.5f / 0.3f
        else -> 0.5f + (fraction - 0.3f) * 0.5f / 0.7f
    }
}

internal object OvershootEasing : Easing {
    override fun transform(fraction: Float): Float = when {
        fraction <= 0f -> 0f
        fraction >= 1f -> 1f
        else -> {
            val t = fraction - 1f
            1f + t * t * (2.7f * t + 1.7f)
        }
    }
}

internal object SquashStretchEasing : Easing {
    override fun transform(fraction: Float): Float = when {
        fraction <= 0f -> 0f
        fraction >= 1f -> 1f
        fraction < 0.5f -> 2f * fraction * fraction
        else -> 1f - 2f * (1f - fraction) * (1f - fraction)
    }
}

/** Spring tokens use only constants exposed by the resolved Compose artifact. */
@Immutable
object MotionSpring {
    val press: SpringSpec<Float> = spring(
        dampingRatio = Spring.DampingRatioLowBouncy,
        stiffness = Spring.StiffnessMediumLow,
    )
    val expand: SpringSpec<Float> = spring(
        dampingRatio = Spring.DampingRatioNoBouncy,
        stiffness = Spring.StiffnessMedium,
    )
    val settle: SpringSpec<Float> = spring(
        dampingRatio = Spring.DampingRatioNoBouncy,
        stiffness = Spring.StiffnessMediumLow,
    )
    val emphasized: SpringSpec<Float> = spring(
        dampingRatio = Spring.DampingRatioLowBouncy,
        stiffness = Spring.StiffnessMedium,
    )
    val rubberBand: SpringSpec<Float> = spring(
        dampingRatio = Spring.DampingRatioLowBouncy,
        stiffness = Spring.StiffnessMediumLow,
    )
    val bouncy: SpringSpec<Float> = spring(
        dampingRatio = Spring.DampingRatioLowBouncy,
        stiffness = Spring.StiffnessMedium,
    )
    val stiff: SpringSpec<Float> = spring(
        dampingRatio = Spring.DampingRatioNoBouncy,
        stiffness = Spring.StiffnessHigh,
    )
    val snappy: SpringSpec<Float> = spring(
        dampingRatio = Spring.DampingRatioNoBouncy,
        stiffness = Spring.StiffnessHigh,
    )
}

@Immutable
object MotionDistance {
    const val PRESS_SCALE = 0.94f
    const val HOVER_SCALE = 1.02f
    const val ENTER_TRANSLATE_DP = 40f
    const val EXIT_TRANSLATE_SCALE = 0.375f
    const val CHEVRON_ROTATION_DEG = 180f
    const val DIALOG_INITIAL_SCALE = 0.96f
    const val RUBBER_BAND_MAX_OFFSET_DP = 72f
    const val PARTICLE_RADIUS_DP = 16f
    const val FOCUS_DIM_ALPHA = 0.32f
    const val TOOLTIP_SCALE = 0.9f
    const val SHARED_ELEMENT_SCALE = 1.0f
}

@Immutable
object MotionGesture {
    const val SWIPE_TRIGGER_DP = 80f
    const val SWIPE_MAX_DRAG_FACTOR = 1.5f
    const val DRAG_VELOCITY_THRESHOLD = 500f
    const val LONG_PRESS_MS = 500
    const val RUBBER_BAND_RESISTANCE = 0.45f
    const val FLING_VELOCITY_THRESHOLD = 800f
    const val SNAP_THRESHOLD_DP = 24f
    const val ELASTIC_MAX_OFFSET_DP = 120f
    const val ELASTIC_RESISTANCE = 0.35f
}

enum class DurationRole {
    ThemeSwitch,
    StaggerItem,
    StaggerCap,
    AutoRotation,
    TooltipShow,
    TooltipHide,
    SharedElement,
    Skeleton,
    Particle,
    EmptyState,
}

enum class SpringRole {
    Press,
    Expand,
    Settle,
    Emphasized,
    RubberBand,
    Bouncy,
    Stiff,
    Snappy,
}

enum class EnterExitRole {
    Default,
    Dropdown,
    Dialog,
    BottomSheet,
    Page,
    Accordion,
}

enum class AnimatedDirection {
    Auto,
    Vertical,
    Horizontal,
    VerticalReverse,
    HorizontalReverse,
}

internal object EnterTranslateEasing : Easing {
    override fun transform(fraction: Float): Float = when {
        fraction <= 0f -> 0f
        fraction >= 1f -> 1f
        else -> 1f - (1f - fraction) * (1f - fraction) * (1f - fraction)
    }
}

internal class EaseOutFluent(private val power: Int) : Easing {
    override fun transform(fraction: Float): Float = when {
        fraction <= 0f -> 0f
        fraction >= 1f -> 1f
        else -> 1f - (1f - fraction).pow(power)
    }
}
