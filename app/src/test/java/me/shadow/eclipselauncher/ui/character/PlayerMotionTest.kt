/*
 * Copyright 2026 Shadow
 * SPDX-License-Identifier: Apache-2.0
 *
 * Motion regressions for the exact reference PlayerMotion.
 */
package me.shadow.eclipselauncher.ui.character

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import me.shadow.eclipselauncher.skinwalker.PlayerMotion
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.atan
import kotlin.math.roundToInt

class PlayerMotionTest {

    @Test
    fun restPoseMatchesReference() {
        val motion = PlayerMotion()
        assertEquals(-20.0, motion.bodyYaw.toDouble(), 0.0001)
        assertEquals(0.0, motion.headYaw.toDouble(), 0.0001)
        assertEquals(0.0, motion.headPitch.toDouble(), 0.0001)
        assertFalse(motion.isMoving())
    }

    @Test
    fun dragUsesReferenceSensitivity() {
        val motion = PlayerMotion()
        motion.beginDrag()
        motion.drag(100f, 0.02f)
        repeat(300) { motion.step(1f / 60f, null, null) }

        // 100 px * 0.32 deg/px moves the rest yaw from -20 to +12.
        assertEquals(12.0, motion.bodyYaw.toDouble(), 0.5)
    }

    @Test
    fun flingCarriesTheBodyPastTheDragTarget() {
        val motion = PlayerMotion()
        motion.beginDrag()
        motion.drag(100f, 0.02f)
        motion.endDrag()
        assertTrue(motion.isMoving())

        repeat(120) { motion.step(1f / 60f, null, null) }
        assertTrue("fling did not carry the body: ${motion.bodyYaw}", motion.bodyYaw > 30.0f)
    }

    @Test
    fun doubleTapResetSnapsToNearestTurnWithoutWrapping() {
        val motion = PlayerMotion()
        motion.beginDrag()
        motion.drag(2000f, 0.02f)
        repeat(300) { motion.step(1f / 60f, null, null) }
        assertTrue("body yaw was wrapped: ${motion.bodyYaw}", motion.bodyYaw > 600.0f)

        motion.reset()
        repeat(300) { motion.step(1f / 60f, null, null) }

        val turns = (motion.bodyYaw + 20.0f) / 360.0f
        assertEquals(turns.roundToInt().toDouble(), turns.toDouble(), 0.02)
        assertEquals(700.0, motion.bodyYaw.toDouble(), 0.5)
    }

    @Test
    fun lookTargetTurnsBodyAndHeadTowardThePointer() {
        val motion = PlayerMotion()
        val bounds = Rect(0f, 0f, 100f, 200f)
        val look = Offset(100f, 44f)
        repeat(600) { motion.step(1f / 60f, look, bounds) }

        val span = 200f * 0.35f
        val yaw = atan((100f - 50f) / span)
        val expectedBodyYaw = -20.0f - 20.0f * yaw
        assertEquals(expectedBodyYaw.toDouble(), motion.bodyYaw.toDouble(), 0.5)

        val expectedHeadYaw = -40.0f * yaw - expectedBodyYaw
        assertEquals(expectedHeadYaw.toDouble(), motion.headYaw.toDouble(), 0.5)
        assertEquals(0.0, motion.headPitch.toDouble(), 0.1)
    }

    @Test
    fun headPitchIsClampedToThirtyDegrees() {
        val motion = PlayerMotion()
        val bounds = Rect(0f, 0f, 100f, 200f)
        val look = Offset(50f, 10_000f)
        repeat(600) { motion.step(1f / 60f, look, bounds) }

        assertTrue("pitch exceeded the neck limit: ${motion.headPitch}", motion.headPitch <= 30.0f + 0.001f)
        assertEquals(30.0, motion.headPitch.toDouble(), 0.1)
    }

    @Test
    fun motionSettlesAndStopsRequestingFullRate() {
        val motion = PlayerMotion()
        motion.beginDrag()
        motion.drag(50f, 0.02f)
        motion.endDrag()
        repeat(600) { motion.step(1f / 60f, null, null) }

        assertFalse(motion.isMoving())
    }
}
