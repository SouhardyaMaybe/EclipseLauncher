package me.shadow.eclipselauncher.ui.motion

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithContentDescription
import me.shadow.eclipselauncher.R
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
class MotionIconTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun iconMorphKeepsBothPaintersDuringTransitionAndOnlyTargetAfterward() {
        var fullscreen by mutableStateOf(false)
        composeRule.mainClock.autoAdvance = false
        composeRule.setContent {
            MotionIcon(
                painter = painterResource(
                    if (fullscreen) R.drawable.ic_fullscreen_exit_24 else R.drawable.ic_fullscreen_24,
                ),
                contentDescription = if (fullscreen) "exit" else "enter",
            )
        }
        composeRule.onNodeWithContentDescription("enter").assertExists()

        composeRule.runOnIdle { fullscreen = true }
        composeRule.mainClock.advanceTimeUntil(timeoutMillis = 2_000) {
            tagCount(MOTION_ICON_OUTGOING_TAG) == 1 &&
                tagCount(MOTION_ICON_TARGET_TAG) == 1 &&
                descriptionCount("exit") == 1
        }
        assertEquals(1, tagCount(MOTION_ICON_OUTGOING_TAG))
        assertEquals(1, tagCount(MOTION_ICON_TARGET_TAG))
        composeRule.onNodeWithContentDescription("enter").assertDoesNotExist()
        composeRule.onNodeWithContentDescription("exit").assertExists()

        composeRule.mainClock.advanceTimeUntil(timeoutMillis = 2_000) {
            tagCount(MOTION_ICON_OUTGOING_TAG) == 0 && tagCount(MOTION_ICON_TARGET_TAG) == 1
        }
    }

    @Test
    fun reducedMotionSnapsToTargetWithoutAVisibleOutgoingPainter() {
        var fullscreen by mutableStateOf(false)
        composeRule.mainClock.autoAdvance = false
        composeRule.setContent {
            MotionTheme(
                theme = MotionTheme(reduction = ReducedMotionStrategy.ForceOn),
                reducedMotion = true,
            ) {
                MotionIcon(
                    painter = painterResource(
                        if (fullscreen) R.drawable.ic_fullscreen_exit_24 else R.drawable.ic_fullscreen_24,
                    ),
                    contentDescription = if (fullscreen) "exit" else "enter",
                )
            }
        }

        composeRule.runOnIdle { fullscreen = true }
        composeRule.mainClock.advanceTimeUntil(timeoutMillis = 2_000) {
            descriptionCount("exit") == 1 && tagCount(MOTION_ICON_OUTGOING_TAG) == 0
        }
        assertEquals(0, tagCount(MOTION_ICON_OUTGOING_TAG))
        assertEquals(1, tagCount(MOTION_ICON_TARGET_TAG))
        composeRule.onNodeWithContentDescription("enter").assertDoesNotExist()
        composeRule.onNodeWithContentDescription("exit").assertExists()
    }

    @Test
    fun blurPolicyKeepsCompatibilityAndReducedMotionFallbacks() {
        assertFalse(motionIconBlurEnabled(sdkInt = 30, reducedMotion = false))
        assertTrue(motionIconBlurEnabled(sdkInt = 31, reducedMotion = false))
        assertFalse(motionIconBlurEnabled(sdkInt = 34, reducedMotion = true))
    }

    private fun tagCount(tag: String): Int =
        composeRule.onAllNodesWithTag(tag).fetchSemanticsNodes().size

    private fun descriptionCount(description: String): Int =
        composeRule.onAllNodesWithContentDescription(description).fetchSemanticsNodes().size
}
