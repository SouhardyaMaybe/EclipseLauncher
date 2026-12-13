package me.shadow.eclipselauncher.ui.motion

import android.app.Application
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.ComposeTimeoutException
import androidx.compose.ui.test.junit4.v2.createComposeRule
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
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
class LivelyInteractionTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun holdReleaseRePressAndReducedMotionWiring() {
        var reduced by mutableStateOf(false)
        lateinit var state: LivelyInteractionState
        lateinit var source: MutableInteractionSource
        lateinit var scope: CoroutineScope
        val interaction = PressInteraction.Press(Offset.Zero)
        composeRule.mainClock.autoAdvance = false
        composeRule.setContent {
            MotionTheme(
                theme = if (reduced) TestMotionTheme.reduced else MotionTheme(),
                reducedMotion = reduced,
            ) {
                source = remember { MutableInteractionSource() }
                scope = rememberCoroutineScope()
                state = rememberLivelyInteractionState(source)
            }
        }

        composeRule.runOnIdle { scope.launch { source.emit(interaction) } }
        composeRule.mainClock.advanceTimeByFrame()
        advanceUntilWithState(state, "hold did not activate") { state.isHolding }
        assertTrue(state.isHolding)
        advanceUntilWithState(state, "highlight did not activate") { state.highlight == 1.0f }

        composeRule.runOnIdle {
            scope.launch { source.emit(PressInteraction.Release(interaction)) }
        }
        composeRule.mainClock.advanceTimeByFrame()
        advanceUntilWithState(state, "hold did not clear after release") { !state.isHolding }
        assertFalse(state.isHolding)
        advanceUntilWithState(state, "highlight did not clear after release") { state.highlight == 0.0f }

        // Re-press with reduced motion: activation is instant, with no pulse/loop.
        composeRule.runOnIdle {
            reduced = true
            scope.launch { source.emit(interaction) }
        }
        composeRule.mainClock.advanceTimeByFrame()
        advanceUntilWithState(state, "reduced hold did not activate") { state.isHolding }
        advanceUntilWithState(state, "reduced highlight was not instant") { state.highlight == 1.0f }
        assertEquals(1.0f, state.highlight, 0.001f)

        composeRule.runOnIdle {
            scope.launch { source.emit(PressInteraction.Release(interaction)) }
        }
        composeRule.mainClock.advanceTimeByFrame()
        advanceUntilWithState(state, "reduced hold did not clear") { !state.isHolding }
        advanceUntilWithState(state, "reduced highlight did not clear") { state.highlight == 0.0f }
    }

    private fun advanceUntilWithState(
        state: LivelyInteractionState,
        description: String,
        condition: () -> Boolean,
    ) {
        try {
            composeRule.mainClock.advanceTimeUntil(timeoutMillis = 2_000, condition = condition)
        } catch (error: ComposeTimeoutException) {
            val stateMessage = "$description; held=${state.isHolding}, hovered=${state.isHovered}, " +
                "focused=${state.isFocused}, highlight=${state.highlight}, running=${state.isRunning}, " +
                "autoAdvance=${composeRule.mainClock.autoAdvance}, testTime=${composeRule.mainClock.currentTime}ms"
            throw AssertionError(stateMessage, error)
        }
    }
}
