package me.shadow.eclipselauncher.ui.motion

import android.app.Application
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.dp
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = Application::class)
class MotionSegmentedControlTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun tapAndSwipeKeepIndicatorInsideContainer() {
        var selected by mutableStateOf(0)
        var composedSelected = -1
        lateinit var dragState: MotionSwipeState
        lateinit var indicatorState: MotionSegmentedIndicatorState
        composeRule.mainClock.autoAdvance = false
        composeRule.setContent {
            composedSelected = selected
            dragState = rememberMotionSwipeState()
            indicatorState = rememberMotionSegmentedIndicatorState(selected)
            MotionSegmentedControl(
                selectedIndex = selected,
                labels = listOf("Installed", "Browse"),
                onTabSelected = { selected = it },
                dragState = dragState,
                modifier = Modifier.width(200.dp).testTag("segmented-root"),
                indicatorModifier = Modifier.testTag("segmented-indicator"),
                indicatorState = indicatorState,
            )
        }

        fun diagnostics() = "selected=$selected, composedSelected=$composedSelected, " +
            "indicatorLeft=${indicatorLeft()}, indicatorPosition=${indicatorState.position}, " +
            "indicatorRunning=${indicatorState.isRunning}, dragOffset=${dragState.offset}, " +
            "dragRunning=${dragState.isRunning}, dragging=${dragState.isDragging}, " +
            "autoAdvance=${composeRule.mainClock.autoAdvance}, " +
            "testTime=${composeRule.mainClock.currentTime}ms"

        composeRule.onNodeWithText("Browse").performClick()
        repeat(12) {
            composeRule.mainClock.advanceTimeByFrame()
            assertIndicatorInsideContainer()
        }
        composeRule.mainClock.advanceTimeBy(2_000)
        assertTrue(diagnostics(), selected == 1)
        assertTrue(diagnostics(), indicatorLeft() == 100.dp)
        assertIndicatorInsideContainer()

        composeRule.onNodeWithText("Installed").performClick()
        composeRule.mainClock.advanceTimeUntil(timeoutMillis = 2_000) {
            selected == 0 && indicatorLeft() == 0.dp
        }

        composeRule.onNodeWithTag("segmented-root").performTouchInput {
            down(center)
            moveBy(Offset(80.0f, 0.0f))
            up()
        }
        composeRule.mainClock.scheduler.runCurrent()
        repeat(12) {
            composeRule.mainClock.advanceTimeByFrame()
            assertIndicatorInsideContainer()
        }
        composeRule.mainClock.advanceTimeUntil(timeoutMillis = 2_000) {
            selected == 1 && !dragState.isRunning && !dragState.isDragging
        }
        composeRule.mainClock.advanceTimeUntil(timeoutMillis = 2_000) { indicatorLeft() == 100.dp }
        assertTrue(selected == 1)
        assertIndicatorInsideContainer()
    }

    private fun indicatorLeft() = composeRule.onNodeWithTag("segmented-indicator")
        .getUnclippedBoundsInRoot().left

    private fun indicatorRight() = composeRule.onNodeWithTag("segmented-indicator")
        .getUnclippedBoundsInRoot().right

    private fun rootLeft() = composeRule.onNodeWithTag("segmented-root")
        .getUnclippedBoundsInRoot().left

    private fun rootRight() = composeRule.onNodeWithTag("segmented-root")
        .getUnclippedBoundsInRoot().right

    private fun assertIndicatorInsideContainer() {
        assertTrue(indicatorLeft() >= rootLeft())
        assertTrue(indicatorRight() <= rootRight())
    }
}
