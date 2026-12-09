package me.shadow.eclipselauncher.ui.motion

import android.app.Application
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = Application::class)
class MotionComponentsTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun visibilityCanBeInterruptedAndCompletesRemoval() {
        var visible by mutableStateOf(true)
        composeRule.mainClock.autoAdvance = false
        composeRule.setContent {
            MotionAnimatedVisibility(visible = visible, role = EnterExitRole.Dialog) {
                Box(Modifier.size(80.dp).testTag("motion-content"))
            }
        }

        composeRule.runOnIdle { visible = false }
        composeRule.mainClock.advanceTimeByFrame()
        composeRule.runOnIdle { visible = true }
        composeRule.mainClock.advanceTimeUntil(timeoutMillis = 2_000) {
            nodeCount("motion-content") == 1
        }
        composeRule.onNodeWithTag("motion-content").assertIsDisplayed()

        composeRule.runOnIdle { visible = false }
        composeRule.mainClock.advanceTimeUntil(timeoutMillis = 2_000) {
            nodeCount("motion-content") == 0
        }
        composeRule.onNodeWithTag("motion-content").assertDoesNotExist()
    }

    @Test
    fun reducedVisibilityUsesImmediateStateChanges() {
        var visible by mutableStateOf(false)
        composeRule.mainClock.autoAdvance = false
        composeRule.setContent {
            TestMotionThemeProvider {
                MotionAnimatedVisibility(visible = visible, role = EnterExitRole.Dropdown) {
                    Box(Modifier.size(80.dp).testTag("reduced-motion-content"))
                }
            }
        }

        composeRule.runOnIdle { visible = true }
        composeRule.mainClock.advanceTimeUntil(timeoutMillis = 2_000) {
            nodeCount("reduced-motion-content") == 1
        }
        composeRule.onNodeWithTag("reduced-motion-content").assertIsDisplayed()

        composeRule.runOnIdle { visible = false }
        composeRule.mainClock.advanceTimeUntil(timeoutMillis = 2_000) {
            nodeCount("reduced-motion-content") == 0
        }
        composeRule.onNodeWithTag("reduced-motion-content").assertDoesNotExist()
    }

    @Test
    fun accordionExpandsAndCollapses() {
        var visible by mutableStateOf(false)
        composeRule.mainClock.autoAdvance = false
        composeRule.setContent {
            MotionAnimatedVisibility(visible = visible, role = EnterExitRole.Accordion) {
                Box(Modifier.size(80.dp).testTag("accordion-content"))
            }
        }

        composeRule.runOnIdle { visible = true }
        composeRule.mainClock.advanceTimeUntil(timeoutMillis = 2_000) {
            nodeCount("accordion-content") == 1 && height("accordion-content") > 0.dp
        }
        composeRule.onNodeWithTag("accordion-content").assertIsDisplayed()

        composeRule.runOnIdle { visible = false }
        composeRule.mainClock.advanceTimeUntil(timeoutMillis = 2_000) {
            nodeCount("accordion-content") == 0
        }
        composeRule.onNodeWithTag("accordion-content").assertDoesNotExist()
    }

    private fun nodeCount(tag: String): Int =
        composeRule.onAllNodesWithTag(tag).fetchSemanticsNodes().size

    private fun height(tag: String) = composeRule.onNodeWithTag(tag)
        .getUnclippedBoundsInRoot().let { it.bottom - it.top }
}
