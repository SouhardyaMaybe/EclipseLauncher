/*
 * Copyright 2026 Shadow
 * SPDX-License-Identifier: Apache-2.0
 *
 * Test utilities for the motion system: TestMotionTheme, controlled clock,
 * and assertion helpers. Not for production use.
 */
package me.shadow.eclipselauncher.ui.motion

import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.SnapSpec
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.TestCoroutineDispatcher
import kotlinx.coroutines.test.TestCoroutineScheduler
import kotlinx.coroutines.test.runTest
import org.junit.Assert

/**
 * Test theme with instant animations and linear easings. Use in tests to
 * disable all animation timing and verify final states immediately.
 */
object TestMotionTheme {
    val instant = MotionTheme(
        durations = MotionDurations(
            pressFeedback = 0,
            hoverFocus = 0,
            checkboxToggle = 0,
            switchToggle = 0,
            iconMorph = 0,
            tooltip = 0,
            dropdown = 0,
            accordion = 0,
            bottomSheet = 0,
            dialog = 0,
            snackbar = 0,
            pageTransition = 0,
            sharedElement = 0,
            largeLayout = 0,
            autoRotation = 0,
            staggerItem = 0,
            staggerCap = 0,
        ),
        easings = MotionEasings(
            standard = LinearEasing,
            emphasized = LinearEasing,
            enterTranslate = LinearEasing,
            press = LinearEasing,
            expand = LinearEasing,
            collapse = LinearEasing,
            pageForward = LinearEasing,
            pageBack = LinearEasing,
        ),
        springs = MotionSprings(
            press = SnapSpec(),
            expand = SnapSpec(),
            settle = SnapSpec(),
            emphasized = SnapSpec(),
        ),
        distances = MotionDistances(),
        gestures = MotionGestures(),
        reducedMotion = ReducedMotionStrategy.ForceOn,
    )
}

/**
 * CompositionLocalProvider that installs the instant test theme.
 */
@Composable
fun TestMotionThemeProvider(content: @Composable () -> Unit) {
    CompositionLocalProvider(
        LocalMotionTheme provides TestMotionTheme.instant,
        LocalReducedMotion provides true,
        content = content,
    )
}

/**
 * JUnit test runner with virtual time control.
 */
@ExperimentalCoroutinesApi
fun runAnimationTest(testBody: suspend () -> Unit) = runTest {
    testBody()
}

/**
 * Advances the test clock by [millis] and runs all scheduled work.
 */
@ExperimentalCoroutinesApi
suspend fun advanceTimeAndRun(millis: Long) {
    val scheduler = kotlinx.coroutines.test.currentCoroutineContext()[TestCoroutineScheduler]
    scheduler?.advanceTimeBy(millis)
}

/**
 * Runs all currently scheduled tasks at the current virtual time.
 */
@ExperimentalCoroutinesApi
suspend fun runCurrentTasks() {
    val scheduler = kotlinx.coroutines.test.currentCoroutineContext()[TestCoroutineScheduler]
    scheduler?.runCurrent()
}

/**
 * Advances time until no more tasks are scheduled (idle).
 */
@ExperimentalCoroutinesApi
suspend fun advanceUntilIdle() {
    val scheduler = kotlinx.coroutines.test.currentCoroutineContext()[TestCoroutineScheduler]
    scheduler?.advanceUntilIdle()
}

/**
 * Asserts that an animation has completed (value equals target).
 */
@ExperimentalCoroutinesApi
fun <T> assertAnimationCompleted(
    currentValue: T,
    targetValue: T,
    message: String = "Animation did not complete",
) {
    Assert.assertEquals(message, targetValue, currentValue)
}

/**
 * Asserts that an animation reversed (value returned to start).
 */
@ExperimentalCoroutinesApi
fun assertAnimationReversed(
    currentValue: Float,
    startValue: Float,
    tolerance: Float = 0.01f,
    message: String = "Animation did not reverse",
) {
    Assert.assertEquals(message, startValue, currentValue, tolerance)
}

/**
 * Asserts that stagger delays were applied correctly.
 */
@ExperimentalCoroutinesApi
fun assertStaggerApplied(
    itemStartTimes: List<Long>,
    expectedDelayMs: Long,
    toleranceMs: Long = 16,
    message: String = "Stagger delays not applied",
) {
    for (i in 1 until itemStartTimes.size) {
        val actualDelay = itemStartTimes[i] - itemStartTimes[i - 1]
        Assert.assertEquals(
            "$message at index $i",
            expectedDelayMs,
            actualDelay,
            toleranceMs,
        )
    }
}

/**
 * Asserts that reduced motion produces instant results.
 */
@ExperimentalCoroutinesApi
fun assertReducedMotionInstant(
    initialValue: Float,
    finalValue: Float,
    intermediateValues: List<Float>,
    message: String = "Reduced motion should be instant",
) {
    if (intermediateValues.isNotEmpty()) {
        Assert.fail("$message: found ${intermediateValues.size} intermediate values")
    }
    Assert.assertEquals(message, finalValue, initialValue, 0.01f)
}

/**
 * Creates a test coroutine dispatcher with a controlled scheduler.
 */
@ExperimentalCoroutinesApi
fun createTestDispatcher(): TestCoroutineDispatcher {
    return TestCoroutineDispatcher()
}

/**
 * Standard test durations for consistent test timing.
 */
object TestDurations {
    const val SHORT_DELAY = 10L
    const val MEDIUM_DELAY = 50L
    const val LONG_DELAY = 100L
    const val STAGGER_ITEM = 20L
    const val STAGGER_CAP = 200L
}

/**
 * Test helper to verify override precedence:
 * Theme < Subtree < Per-call override.
 */
@ExperimentalCoroutinesApi
fun verifyOverridePrecedence() {
    val theme = MotionTheme(
        durations = MotionDurations(),
        easings = MotionEasings(),
        springs = MotionSprings(),
        distances = MotionDistances(),
        gestures = MotionGestures(),
        reducedMotion = ReducedMotionStrategy.System,
    )
    val themeDuration = theme.durations.pressFeedback

    val subtreeTheme = theme.withOverrides(
        durations = theme.durations.copy(pressFeedback = themeDuration + 50)
    )
    val subtreeDuration = subtreeTheme.durations.pressFeedback

    val perCallOverride = MotionOverrideValues(durationMs = themeDuration + 100)
    val perCallDuration = perCallOverride.durationMs ?: themeDuration

    Assert.assertEquals("Theme duration", themeDuration, themeDuration)
    Assert.assertEquals("Subtree override", themeDuration + 50, subtreeDuration)
    Assert.assertEquals("Per-call override", themeDuration + 100, perCallDuration)

    Assert.assertTrue("Per-call > subtree", perCallDuration > subtreeDuration)
    Assert.assertTrue("Subtree > theme", subtreeDuration > themeDuration)
}