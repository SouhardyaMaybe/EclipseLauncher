package me.shadow.eclipselauncher.ui.motion

import android.app.Application
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.junit4.v2.createComposeRule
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
class MotionInteractionTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun pressInterruptionReversesFromCurrentValue() {
        var pressed by mutableStateOf(false)
        lateinit var state: MotionPressState
        composeRule.mainClock.autoAdvance = false
        composeRule.setContent {
            val source = remember { MutableInteractionSource() }
            val interaction = remember { PressInteraction.Press(Offset.Zero) }
            LaunchedEffect(pressed) {
                if (pressed) {
                    source.emit(interaction)
                } else {
                    source.emit(PressInteraction.Release(interaction))
                }
            }
            state = rememberMotionPressState(source)
            Box(Modifier.size(80.dp).motionPress(state))
        }

        composeRule.runOnIdle { pressed = true }
        composeRule.mainClock.advanceTimeUntil(timeoutMillis = 2_000) { state.scale < 1.0f }
        val pressedValue = state.scale
        assertTrue(pressedValue < 1.0f)

        composeRule.runOnIdle { pressed = false }
        composeRule.mainClock.advanceTimeUntil(timeoutMillis = 2_000) {
            state.scale > pressedValue
        }
        assertTrue(state.scale > pressedValue || state.scale == 1.0f)

        composeRule.mainClock.advanceTimeUntil(timeoutMillis = 2_000) { !state.isRunning }
        assertEquals(1.0f, state.scale, 0.001f)
    }

    @Test
    fun reducedPressSnapsToSemanticState() {
        var pressed by mutableStateOf(false)
        lateinit var state: MotionPressState
        composeRule.mainClock.autoAdvance = false
        composeRule.setContent {
            TestMotionThemeProvider {
                val source = remember { MutableInteractionSource() }
                val interaction = remember { PressInteraction.Press(Offset.Zero) }
                LaunchedEffect(pressed) {
                    if (pressed) {
                        source.emit(interaction)
                    } else {
                        source.emit(PressInteraction.Release(interaction))
                    }
                }
                state = rememberMotionPressState(source)
                Box(Modifier.size(80.dp).motionPress(state))
            }
        }

        composeRule.runOnIdle { pressed = true }
        composeRule.mainClock.advanceTimeUntil(timeoutMillis = 2_000) {
            state.scale == MotionDistance.PRESS_SCALE
        }
        assertEquals(MotionDistance.PRESS_SCALE, state.scale, 0.001f)
    }

    @Test
    fun disposingPressCancelsItsAnimation() {
        var mounted by mutableStateOf(true)
        var pressed by mutableStateOf(false)
        lateinit var state: MotionPressState
        composeRule.mainClock.autoAdvance = false
        composeRule.setContent {
            MotionTheme(theme = MotionTheme(speedScale = 0.1f)) {
                if (mounted) {
                    val source = remember { MutableInteractionSource() }
                    val interaction = remember { PressInteraction.Press(Offset.Zero) }
                    LaunchedEffect(pressed) {
                        if (pressed) {
                            source.emit(interaction)
                        } else {
                            source.emit(PressInteraction.Release(interaction))
                        }
                    }
                    state = rememberMotionPressState(source)
                    Box(Modifier.size(80.dp).motionPress(state))
                }
            }
        }

        composeRule.runOnIdle { pressed = true }
        composeRule.mainClock.advanceTimeByFrame()
        composeRule.mainClock.advanceTimeBy(16)
        assertTrue(state.isRunning)

        composeRule.runOnIdle { mounted = false }
        composeRule.mainClock.advanceTimeUntil(timeoutMillis = 2_000) { !state.isRunning }
        assertFalse(state.isRunning)
    }

    @Test
    fun disclosureCanReverseAndSnapsWhenReduced() {
        var expanded by mutableStateOf(false)
        lateinit var state: MotionDisclosureState
        composeRule.mainClock.autoAdvance = false
        composeRule.setContent {
            state = rememberDisclosureRotationState(expanded)
            Box(Modifier.size(80.dp).disclosureRotation(state))
        }

        composeRule.runOnIdle { expanded = true }
        composeRule.mainClock.advanceTimeUntil(timeoutMillis = 2_000) { state.degrees > 0.0f }
        val openingValue = state.degrees
        assertTrue(openingValue > 0.0f)

        composeRule.runOnIdle { expanded = false }
        composeRule.mainClock.advanceTimeUntil(timeoutMillis = 2_000) {
            state.degrees < openingValue
        }
        assertTrue(state.degrees < openingValue || state.degrees == 0.0f)
        composeRule.mainClock.advanceTimeUntil(timeoutMillis = 2_000) { !state.isRunning }
        assertEquals(0.0f, state.degrees, 0.001f)
    }

    @Test
    fun reducedDisclosureSnapsToTarget() {
        lateinit var state: MotionDisclosureState
        composeRule.mainClock.autoAdvance = false
        composeRule.setContent {
            TestMotionThemeProvider {
                state = rememberDisclosureRotationState(expanded = true)
                Box(Modifier.size(80.dp).disclosureRotation(state))
            }
        }

        composeRule.mainClock.advanceTimeUntil(timeoutMillis = 2_000) {
            state.degrees == MotionDistance.CHEVRON_ROTATION_DEG
        }
        assertEquals(MotionDistance.CHEVRON_ROTATION_DEG, state.degrees, 0.001f)
    }
}
