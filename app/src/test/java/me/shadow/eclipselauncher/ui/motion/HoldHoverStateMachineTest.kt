package me.shadow.eclipselauncher.ui.motion

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class HoldHoverStateMachineTest {
    @Test
    fun earlyReleaseIsNormalClickAndNeverHighlights() {
        val machine = HoldHoverStateMachine()

        machine.onPress(0L)
        assertEquals(HoldHoverEvent.NONE, machine.advanceTime(349L))
        assertFalse(machine.isHighlighted)
        assertEquals(HoldHoverEvent.NORMAL_CLICK, machine.onRelease())
        assertFalse(machine.isHolding)
        assertFalse(machine.isHighlighted)
    }

    @Test
    fun holdActivatesExactlyAtTimeoutAndCompletesWithoutSecondClick() {
        val machine = HoldHoverStateMachine()

        machine.onPress(0L)
        assertEquals(HoldHoverEvent.NONE, machine.advanceTime(349L))
        assertFalse(machine.isHolding)
        assertEquals(HoldHoverEvent.HOLD_STARTED, machine.advanceTime(350L))
        assertTrue(machine.isHolding)
        assertTrue(machine.isHighlighted)

        assertEquals(HoldHoverEvent.HOVER_COMPLETE, machine.onRelease())
        assertFalse(machine.isHolding)
        assertFalse(machine.isHighlighted)
    }

    @Test
    fun earlyReleaseAlsoCancelsPendingTimerPermanently() {
        val machine = HoldHoverStateMachine()

        machine.onPress(0L)
        machine.advanceTime(100L)
        assertEquals(HoldHoverEvent.NORMAL_CLICK, machine.onRelease())

        assertEquals(HoldHoverEvent.NONE, machine.advanceTime(1_000L))
        assertFalse(machine.isHolding)
    }

    @Test
    fun cancelClearsHighlightAndPreventsReleaseClick() {
        val machine = HoldHoverStateMachine()

        machine.onPress(0L)
        machine.advanceTime(350L)
        assertEquals(HoldHoverEvent.CANCELLED, machine.onCancel())
        assertFalse(machine.isHighlighted)
        assertEquals(HoldHoverEvent.NONE, machine.onRelease())
    }

    @Test
    fun scrollingCancelsHighlight() {
        val machine = HoldHoverStateMachine()

        machine.onPress(0L)
        machine.advanceTime(350L)
        assertEquals(HoldHoverEvent.CANCELLED, machine.onScrollStart())
        assertFalse(machine.isHighlighted)
    }

    @Test
    fun secondFingerCancelsAndPrimaryReleaseDoesNothing() {
        val machine = HoldHoverStateMachine()

        machine.onPress(0L)
        machine.advanceTime(350L)
        assertEquals(HoldHoverEvent.CANCELLED, machine.onSecondFinger())
        assertFalse(machine.isHighlighted)
        assertEquals(HoldHoverEvent.NONE, machine.onRelease())
    }

    @Test
    fun rePressDuringClearStartsANewHoldCycle() {
        val machine = HoldHoverStateMachine()

        machine.onPress(0L)
        machine.advanceTime(350L)
        assertEquals(HoldHoverEvent.HOVER_COMPLETE, machine.onRelease())

        machine.onPress(400L)
        assertEquals(HoldHoverEvent.HOLD_STARTED, machine.advanceTime(750L))
        assertTrue(machine.isHolding)
    }

    @Test
    fun disposeClearsEveryInteractionSource() {
        val machine = HoldHoverStateMachine()
        machine.onPress(0L)
        machine.advanceTime(350L)
        machine.onHoverChanged(true)
        machine.onFocusChanged(true)

        machine.dispose()

        assertFalse(machine.isPressed)
        assertFalse(machine.isHolding)
        assertFalse(machine.isHovered)
        assertFalse(machine.isFocused)
        assertFalse(machine.isHighlighted)
    }
}
