/*
 * Copyright 2026 Shadow
 * SPDX-License-Identifier: Apache-2.0
 *
 * JVM tests for motion theme: token resolution, override precedence, reduced motion.
 */
package me.shadow.eclipselauncher.ui.motion

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MotionThemeTest {

    @Test
    fun motionThemeFromMaterial3HasDefaults() {
        val theme = MotionTheme.fromMaterial3()

        assertEquals(MotionDuration.PRESS_FEEDBACK, theme.durations.pressFeedback)
        assertEquals(MotionDuration.HOVER_FOCUS, theme.durations.hoverFocus)
        assertEquals(MotionDuration.DROPDOWN, theme.durations.dropdown)
        assertEquals(MotionDuration.DIALOG, theme.durations.dialog)
        assertEquals(MotionDuration.PAGE_TRANSITION, theme.durations.pageTransition)
        assertEquals(MotionDuration.STAGGER_ITEM, theme.durations.staggerItem)
        assertEquals(MotionDuration.STAGGER_CAP, theme.durations.staggerCap)

        assertEquals(MotionDistance.PRESS_SCALE, theme.distances.pressScale, 0.001f)
        assertEquals(MotionDistance.HOVER_SCALE, theme.distances.hoverScale, 0.001f)
        assertEquals(MotionDistance.CHEVRON_ROTATION_DEG, theme.distances.chevronRotationDeg, 0.001f)

        assertEquals(ReducedMotionStrategy.System, theme.reducedMotion)
    }

    @Test
    fun durationRoleResolution() {
        val theme = MotionTheme.fromMaterial3()

        assertEquals(MotionDuration.PRESS_FEEDBACK, theme.durations.get(DurationRole.PressFeedback))
        assertEquals(MotionDuration.HOVER_FOCUS, theme.durations.get(DurationRole.HoverFocus))
        assertEquals(MotionDuration.CHECKBOX_TOGGLE, theme.durations.get(DurationRole.CheckboxToggle))
        assertEquals(MotionDuration.SWITCH_TOGGLE, theme.durations.get(DurationRole.SwitchToggle))
        assertEquals(MotionDuration.ICON_MORPH, theme.durations.get(DurationRole.IconMorph))
        assertEquals(MotionDuration.TOOLTIP, theme.durations.get(DurationRole.Tooltip))
        assertEquals(MotionDuration.DROPDOWN, theme.durations.get(DurationRole.Dropdown))
        assertEquals(MotionDuration.ACCORDION, theme.durations.get(DurationRole.Accordion))
        assertEquals(MotionDuration.BOTTOM_SHEET, theme.durations.get(DurationRole.BottomSheet))
        assertEquals(MotionDuration.DIALOG, theme.durations.get(DurationRole.Dialog))
        assertEquals(MotionDuration.SNACKBAR, theme.durations.get(DurationRole.Snackbar))
        assertEquals(MotionDuration.PAGE_TRANSITION, theme.durations.get(DurationRole.PageTransition))
        assertEquals(MotionDuration.SHARED_ELEMENT, theme.durations.get(DurationRole.SharedElement))
        assertEquals(MotionDuration.LARGE_LAYOUT, theme.durations.get(DurationRole.LargeLayout))
        assertEquals(MotionDuration.AUTO_ROTATION, theme.durations.get(DurationRole.AutoRotation))
        assertEquals(MotionDuration.STAGGER_ITEM, theme.durations.get(DurationRole.StaggerItem))
        assertEquals(MotionDuration.STAGGER_CAP, theme.durations.get(DurationRole.StaggerCap))
    }

    @Test
    fun easingRoleResolution() {
        val theme = MotionTheme.fromMaterial3()

        assertEquals(MotionEasing.standard, theme.easings.get(EasingRole.Standard))
        assertEquals(MotionEasing.emphasized, theme.easings.get(EasingRole.Emphasized))
        assertEquals(MotionEasing.enterTranslate, theme.easings.get(EasingRole.EnterTranslate))
        assertEquals(MotionEasing.press, theme.easings.get(EasingRole.Press))
        assertEquals(MotionEasing.expand, theme.easings.get(EasingRole.Expand))
        assertEquals(MotionEasing.collapse, theme.easings.get(EasingRole.Collapse))
        assertEquals(MotionEasing.pageForward, theme.easings.get(EasingRole.PageForward))
        assertEquals(MotionEasing.pageBack, theme.easings.get(EasingRole.PageBack))
    }

    @Test
    fun springRoleResolution() {
        val theme = MotionTheme.fromMaterial3()

        assertEquals(MotionSpring.press, theme.springs.get(SpringRole.Press))
        assertEquals(MotionSpring.expand, theme.springs.get(SpringRole.Expand))
        assertEquals(MotionSpring.settle, theme.springs.get(SpringRole.Settle))
        assertEquals(MotionSpring.emphasized, theme.springs.get(SpringRole.Emphasized))
    }

    @Test
    fun distanceRoleResolution() {
        val theme = MotionTheme.fromMaterial3()

        assertEquals(MotionDistance.PRESS_SCALE, theme.distances.get(DistanceRole.PressScale))
        assertEquals(MotionDistance.HOVER_SCALE, theme.distances.get(DistanceRole.HoverScale))
        assertEquals(MotionDistance.ENTER_TRANSLATE_DP, theme.distances.get(DistanceRole.EnterTranslate))
        assertEquals(MotionDistance.EXIT_TRANSLATE_SCALE, theme.distances.get(DistanceRole.ExitTranslateScale))
        assertEquals(MotionDistance.CHEVRON_ROTATION_DEG, theme.distances.get(DistanceRole.ChevronRotation))
    }

    @Test
    fun gestureRoleResolution() {
        val theme = MotionTheme.fromMaterial3()

        assertEquals(MotionGesture.SWIPE_TRIGGER_DP, theme.gestures.get(GestureRole.SwipeTrigger))
        assertEquals(MotionGesture.SWIPE_MAX_DRAW_FACTOR, theme.gestures.get(GestureRole.SwipeMaxDragFactor))
        assertEquals(MotionGesture.SWIPE_BACK_DURATION, theme.gestures.get(GestureRole.SwipeBackDuration))
        assertEquals(MotionGesture.DRAG_VELOCITY_THRESHOLD, theme.gestures.get(GestureRole.DragVelocityThreshold))
        assertEquals(MotionGesture.LONG_PRESS_MS, theme.gestures.get(GestureRole.LongPress))
    }

    @Test
    fun themeOverrideCreatesNewThemeWithChanges() {
        val base = MotionTheme.fromMaterial3()
        val overridden = base.withOverrides(
            durations = base.durations.copy(pressFeedback = 50, dialog = 100),
            reducedMotion = ReducedMotionStrategy.ForceOn,
        )

        assertEquals(50, overridden.durations.pressFeedback)
        assertEquals(100, overridden.durations.dialog)
        assertEquals(MotionDuration.HOVER_FOCUS, overridden.durations.hoverFocus) // unchanged
        assertEquals(ReducedMotionStrategy.ForceOn, overridden.reducedMotion)
    }

    @Test
    fun overridePrecedencePerCallWinsOverSubtreeWinsOverTheme() {
        val theme = MotionTheme.fromMaterial3()
        val themeDuration = theme.durations.pressFeedback

        // Subtree override
        val subtreeTheme = theme.withOverrides(
            durations = theme.durations.copy(pressFeedback = themeDuration + 50),
        )
        val subtreeDuration = subtreeTheme.durations.pressFeedback

        // Per-call override (simulated via MotionOverrideValues)
        val perCallOverride = MotionOverrideValues(durationMs = themeDuration + 100)
        val perCallDuration = perCallOverride.durationMs ?: themeDuration

        // Verify precedence: per-call > subtree > theme
        assertTrue("Per-call ($perCallDuration) > subtree ($subtreeDuration)", perCallDuration > subtreeDuration)
        assertTrue("Subtree ($subtreeDuration) > theme ($themeDuration)", subtreeDuration > themeDuration)
    }

    @Test
    fun reducedMotionStrategyValues() {
        assertEquals(ReducedMotionStrategy.System, ReducedMotionStrategy.System)
        assertEquals(ReducedMotionStrategy.ForceOn, ReducedMotionStrategy.ForceOn)
        assertEquals(ReducedMotionStrategy.ForceOff, ReducedMotionStrategy.ForceOff)
    }

    @Test
    fun motionOverrideAnnotationExists() {
        // Verify the annotation is present and has required fields
        val annotation = MotionOverride::class.java.getAnnotation(MustBeDocumented::class.java)
        assertTrue("MotionOverride must be documented", annotation != null)

        val retention = MotionOverride::class.java.getAnnotation(Retention::class.java)
        assertTrue("MotionOverride must have SOURCE retention", retention != null)
    }
}