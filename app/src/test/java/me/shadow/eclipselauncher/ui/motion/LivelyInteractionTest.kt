package me.shadow.eclipselauncher.ui.motion

import android.app.Application
import androidx.compose.foundation.interaction.FocusInteraction
import androidx.compose.foundation.interaction.HoverInteraction
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.junit4.createComposeRule
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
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
    fun shortPressDoesNotBecomeHover() {
        var pressed by mutableStateOf(false)
        lateinit var state: LivelyInteractionState
        composeRule.mainClock.autoAdvance = false
        composeRule.setContent {
            val source = remember { MutableInteractionSource() }
            val interaction = remember { PressInteraction.Press(Offset.Zero) }
            LaunchedEffect(pressed) {
                if (pressed) source.emit(interaction)
                else source.emit(PressInteraction.Release(interaction))
            }
            state = rememberLivelyInteractionState(source)
        }

        composeRule.runOnIdle { pressed = true }
        composeRule.mainClock.advanceTimeByFrame()
        composeRule.mainClock.advanceTimeUntil(timeoutMillis = 2_000) { state.isPressed }
        composeRule.mainClock.advanceTimeBy(100)
        assertFalse(state.isHolding)

        composeRule.runOnIdle { pressed = false }
        composeRule.mainClock.advanceTimeBy(400)
        assertFalse(state.isHolding)
    }

    @Test
    fun longPressShowsHoverAndReleaseClearsIt() {
        var pressed by mutableStateOf(false)
        lateinit var state: LivelyInteractionState
        composeRule.mainClock.autoAdvance = false
        composeRule.setContent {
            val source = remember { MutableInteractionSource() }
            val interaction = remember { PressInteraction.Press(Offset.Zero) }
            LaunchedEffect(pressed) {
                if (pressed) source.emit(interaction)
                else source.emit(PressInteraction.Release(interaction))
            }
            state = rememberLivelyInteractionState(source)
        }

        composeRule.runOnIdle { pressed = true }
        composeRule.mainClock.advanceTimeByFrame()
        composeRule.mainClock.advanceTimeBy(16)
        composeRule.mainClock.advanceTimeUntil(timeoutMillis = 2_000) { state.isHolding }
        composeRule.mainClock.advanceTimeUntil(timeoutMillis = 2_000) { state.highlight == 1.0f }
        assertTrue(state.isHolding)

        composeRule.runOnIdle { pressed = false }
        composeRule.mainClock.advanceTimeUntil(timeoutMillis = 2_000) {
            !state.isHolding && state.highlight == 0.0f
        }
        assertFalse(state.isHolding)
    }

    @Test
    fun pointerHoverAndKeyboardFocusShareTheHighlight() {
        lateinit var state: LivelyInteractionState
        lateinit var scope: CoroutineScope
        lateinit var source: MutableInteractionSource
        val hoverInteraction = HoverInteraction.Enter()
        val focusInteraction = FocusInteraction.Focus()
        composeRule.mainClock.autoAdvance = false
        composeRule.setContent {
            source = remember { MutableInteractionSource() }
            scope = rememberCoroutineScope()
            state = rememberLivelyInteractionState(source)
        }

        composeRule.runOnIdle { scope.launch { source.emit(hoverInteraction) } }
        composeRule.mainClock.advanceTimeUntil(timeoutMillis = 2_000) { state.highlight == 1.0f }
        assertTrue(state.isHovered)

        composeRule.runOnIdle {
            scope.launch { source.emit(HoverInteraction.Exit(hoverInteraction)) }
        }
        composeRule.mainClock.advanceTimeUntil(timeoutMillis = 2_000) { state.highlight == 0.0f }

        composeRule.runOnIdle { scope.launch { source.emit(focusInteraction) } }
        composeRule.mainClock.advanceTimeUntil(timeoutMillis = 2_000) { state.highlight == 1.0f }
        assertTrue(state.isFocused)

        composeRule.runOnIdle {
            scope.launch { source.emit(FocusInteraction.Unfocus(focusInteraction)) }
        }
        composeRule.mainClock.advanceTimeUntil(timeoutMillis = 2_000) { state.highlight == 0.0f }
    }

    @Test
    fun disposalCancelsPendingHoldTimer() {
        var mounted by mutableStateOf(true)
        var pressed by mutableStateOf(false)
        lateinit var state: LivelyInteractionState
        composeRule.mainClock.autoAdvance = false
        composeRule.setContent {
            if (mounted) {
                val source = remember { MutableInteractionSource() }
                val interaction = remember { PressInteraction.Press(Offset.Zero) }
                LaunchedEffect(pressed) {
                    if (pressed) source.emit(interaction)
                    else source.emit(PressInteraction.Release(interaction))
                }
                state = rememberLivelyInteractionState(source)
            }
        }

        composeRule.runOnIdle { pressed = true }
        composeRule.mainClock.advanceTimeUntil(timeoutMillis = 2_000) { state.isPressed }
        composeRule.mainClock.advanceTimeBy(100)
        composeRule.runOnIdle { mounted = false }
        composeRule.mainClock.advanceTimeBy(500)
        assertFalse(state.isHolding)
    }
}
