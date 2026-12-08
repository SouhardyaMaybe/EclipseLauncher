package me.shadow.eclipselauncher.ui.motion

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ReducedMotionTest {
    @Test
    fun systemStrategyOnlyReducesAtZeroAnimatorScale() {
        assertTrue(shouldReduceMotion(ReducedMotionStrategy.System, 0.0f))
        assertFalse(shouldReduceMotion(ReducedMotionStrategy.System, 0.5f))
        assertFalse(shouldReduceMotion(ReducedMotionStrategy.System, 1.0f))
    }

    @Test
    fun explicitStrategiesOverrideTheSystemScale() {
        assertTrue(shouldReduceMotion(ReducedMotionStrategy.ForceOn, 1.0f))
        assertFalse(shouldReduceMotion(ReducedMotionStrategy.ForceOff, 0.0f))
    }
}
