package me.shadow.eclipselauncher.ui.motion

import android.app.Application
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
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
class MotionFeedbackTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun successCheckDrawsAndToastAutoDismisses() {
        var visible by mutableStateOf(true)
        var dismissed by mutableStateOf(false)
        lateinit var state: MotionSuccessState
        composeRule.mainClock.autoAdvance = false
        composeRule.setContent {
            state = rememberMotionSuccessState(visible)
            MotionSuccessToast(
                message = "Created",
                visible = visible,
                onDismiss = {
                    dismissed = true
                    visible = false
                },
                state = state,
                modifier = Modifier.testTag("success-toast"),
            )
        }

        composeRule.mainClock.advanceTimeUntil(timeoutMillis = 2_000) { state.progress == 1.0f }
        assertEquals(1.0f, state.progress, 0.001f)
        composeRule.mainClock.advanceTimeUntil(timeoutMillis = 4_000) { dismissed }
        composeRule.mainClock.advanceTimeUntil(timeoutMillis = 2_000) {
            composeRule.onAllNodesWithTag("success-toast").fetchSemanticsNodes().isEmpty()
        }
    }

    @Test
    fun reducedSuccessUsesInstantCheck() {
        lateinit var state: MotionSuccessState
        composeRule.mainClock.autoAdvance = false
        composeRule.setContent {
            TestMotionThemeProvider {
                state = rememberMotionSuccessState(visible = true)
                MotionSuccessToast(
                    message = "Created",
                    visible = true,
                    onDismiss = {},
                    state = state,
                    modifier = Modifier.testTag("success-toast"),
                )
            }
        }

        composeRule.mainClock.advanceTimeUntil(timeoutMillis = 2_000) { state.progress == 1.0f }
        assertEquals(1.0f, state.progress, 0.001f)
    }

    @Test
    fun successToastEmitsOneConfirmationHaptic() {
        val feedback = RecordingHapticFeedback()
        composeRule.mainClock.autoAdvance = false
        composeRule.setContent {
            CompositionLocalProvider(LocalHapticFeedback provides feedback) {
                MotionSuccessToast(message = "Created", visible = true, onDismiss = {})
            }
        }
        composeRule.mainClock.advanceTimeByFrame()
        assertEquals(listOf(HapticFeedbackType.Confirm), feedback.values)
        composeRule.mainClock.advanceTimeByFrame()
        assertEquals(listOf(HapticFeedbackType.Confirm), feedback.values)
    }

    @Test
    fun successToastCanSkipHaptics() {
        val feedback = RecordingHapticFeedback()
        lateinit var state: MotionSuccessState
        composeRule.mainClock.autoAdvance = false
        composeRule.setContent {
            CompositionLocalProvider(LocalHapticFeedback provides feedback) {
                state = rememberMotionSuccessState(visible = true)
                MotionSuccessToast(
                    message = "Created",
                    visible = true,
                    onDismiss = {},
                    hapticEnabled = false,
                    state = state,
                )
            }
        }
        composeRule.mainClock.advanceTimeUntil(timeoutMillis = 2_000) { state.progress == 1.0f }
        assertTrue(feedback.values.isEmpty())
    }

    @Test
    fun successPulseAndParticlesStayFiniteAndDeterministic() {
        assertEquals(1.0f, successPulseScale(0.0f), 0.0001f)
        assertEquals(1.0f, successPulseScale(1.0f), 0.0001f)
        assertTrue(successPulseScale(0.5f) > 1.0f)
        assertEquals(0.0f, successParticleAlpha(1.0f), 0.0001f)
        assertEquals(
            successParticleOffset(0.5f, 2, 14.0f),
            successParticleOffset(0.5f, 2, 14.0f),
        )
    }

    @Test
    fun disposalCancelsCheckAndAutoDismissWork() {
        var mounted by mutableStateOf(true)
        var dismissed by mutableStateOf(false)
        lateinit var state: MotionSuccessState
        composeRule.mainClock.autoAdvance = false
        composeRule.setContent {
            MotionTheme(theme = MotionTheme(speedScale = 0.1f)) {
                if (mounted) {
                    state = rememberMotionSuccessState(visible = true)
                    MotionSuccessToast(
                        message = "Created",
                        visible = true,
                        onDismiss = { dismissed = true },
                        state = state,
                        modifier = Modifier.testTag("success-toast"),
                    )
                }
            }
        }

        composeRule.mainClock.advanceTimeBy(100)
        composeRule.runOnIdle { mounted = false }
        composeRule.mainClock.autoAdvance = true
        composeRule.waitForIdle()
        composeRule.mainClock.autoAdvance = false
        assertEquals(0, composeRule.onAllNodesWithTag("success-toast").fetchSemanticsNodes().size)
        val progressAtDispose = state.progress
        composeRule.mainClock.advanceTimeBy(3_000)
        assertFalse(dismissed)
        assertEquals(
            "progressAtDispose=$progressAtDispose, current=${state.progress}, " +
                "running=${state.isRunning}, dismissed=$dismissed",
            progressAtDispose,
            state.progress,
            0.001f,
        )
    }

    private class RecordingHapticFeedback : HapticFeedback {
        val values = mutableListOf<HapticFeedbackType>()
        override fun performHapticFeedback(hapticFeedbackType: HapticFeedbackType) {
            values += hapticFeedbackType
        }
    }
}
