package me.shadow.eclipselauncher.ui.motion

import android.app.Application
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = Application::class)
class MotionSwipeStateTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun dragFollowsInputAndReleaseSettles() {
        lateinit var state: MotionSwipeState
        composeRule.mainClock.autoAdvance = false
        composeRule.setContent {
            state = rememberMotionSwipeState()
            Box(
                Modifier
                    .size(200.dp)
                    .testTag("swipe")
                    .motionHorizontalDrag(state) { _, _ -> 0.0f },
            )
        }

        composeRule.onNodeWithTag("swipe").performTouchInput {
            down(center)
            moveBy(Offset(120.0f, 0.0f))
        }
        composeRule.mainClock.advanceTimeUntil(timeoutMillis = 2_000) { state.offset > 0.0f }
        assertTrue(state.offset > 0.0f && state.offset <= 120.0f)
        assertTrue(state.isDragging)

        composeRule.onNodeWithTag("swipe").performTouchInput { up() }
        composeRule.mainClock.advanceTimeUntil(timeoutMillis = 2_000) {
            state.offset == 0.0f && !state.isRunning && !state.isDragging
        }
        assertEquals(0.0f, state.offset, 0.001f)
    }

    @Test
    fun releaseUsesTheSemanticTargetAndReducedMotionSnaps() {
        lateinit var state: MotionSwipeState
        composeRule.mainClock.autoAdvance = false
        composeRule.setContent {
            TestMotionThemeProvider {
                state = rememberMotionSwipeState()
                Box(
                    Modifier
                        .size(200.dp)
                        .testTag("swipe")
                        .motionHorizontalDrag(state) { offset, _ ->
                            if (offset > 50.0f) 100.0f else 0.0f
                        },
                )
            }
        }

        composeRule.onNodeWithTag("swipe").performTouchInput {
            down(center)
            moveBy(Offset(120.0f, 0.0f))
            up()
        }
        composeRule.mainClock.scheduler.runCurrent()
        advanceUntil(timeout = 5_000) { state.offset == 100.0f && !state.isRunning }
        assertEquals(100.0f, state.offset, 0.001f)
    }

    @Test
    fun dragCancellationReturnsToRest() {
        lateinit var state: MotionSwipeState
        composeRule.mainClock.autoAdvance = false
        composeRule.setContent {
            state = rememberMotionSwipeState()
            Box(
                Modifier
                    .size(200.dp)
                    .testTag("swipe")
                    .motionHorizontalDrag(state) { _, _ -> 0.0f },
            )
        }

        composeRule.onNodeWithTag("swipe").performTouchInput {
            down(center)
            moveBy(Offset(60.0f, 0.0f))
            cancel()
        }
        advanceUntil(timeout = 5_000) { state.offset == 0.0f && !state.isRunning && !state.isDragging }
        assertEquals(0.0f, state.offset, 0.001f)
    }

    @Test
    fun disposalStopsOngoingWork() {
        var mounted by mutableStateOf(true)
        lateinit var state: MotionSwipeState
        composeRule.mainClock.autoAdvance = false
        composeRule.setContent {
            MotionTheme(theme = MotionTheme(speedScale = 0.1f)) {
                if (mounted) {
                    state = rememberMotionSwipeState()
                    Box(
                        Modifier
                            .size(200.dp)
                            .testTag("swipe")
                            .motionHorizontalDrag(state) { _, _ -> 100.0f },
                    )
                }
            }
        }

        composeRule.onNodeWithTag("swipe").performTouchInput {
            down(center)
            moveBy(Offset(60.0f, 0.0f))
            up()
        }
        composeRule.mainClock.scheduler.runCurrent()
        advanceUntil(timeout = 5_000) { state.isRunning }
        // Instead of runOnIdle (which waits for idle - never happens with continuous animation),
        // manually unmount and advance time
        mounted = false
        composeRule.mainClock.scheduler.runCurrent()
        advanceUntil(timeout = 5_000) { !state.isRunning }
        assertFalse(state.isRunning)
    }

    private fun advanceUntil(timeout: Long, condition: () -> Boolean) {
        composeRule.mainClock.advanceTimeUntil(timeoutMillis = timeout, condition = condition)
    }
}
