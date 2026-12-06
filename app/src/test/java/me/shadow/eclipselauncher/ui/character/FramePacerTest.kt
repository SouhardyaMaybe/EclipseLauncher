/*
 * Copyright 2026 Shadow
 * SPDX-License-Identifier: Apache-2.0
 *
 * Frame pacing regressions for the exact reference FramePacer.
 */
package me.shadow.eclipselauncher.ui.character

import me.shadow.eclipselauncher.skinwalker.FramePacer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FramePacerTest {

    @Test
    fun firstFrameIsZeroAndPendingDeltaIsClamped() {
        val pacer = FramePacer()
        assertEquals(0.0, pacer.advance(1_000_000_000L, 1000).toDouble(), 0.0001)
        assertEquals(0.05, pacer.advance(1_100_000_000L, 1000).toDouble(), 0.0001)
    }

    @Test
    fun throttledFramesSkipUntilTheVsyncTick() {
        // Use an fps no other test uses so SharedVsync starts from a fresh slot.
        val pacer = FramePacer()
        assertEquals(0.0, pacer.advance(2_000_000_000L, 57).toDouble(), 0.0001)
        assertEquals(0.016666668, pacer.advance(2_016_666_668L, 57).toDouble(), 0.0001)
        assertEquals(-1.0, pacer.advance(2_017_000_000L, 57).toDouble(), 0.0001)
        val tick = pacer.advance(2_034_000_000L, 57)
        assertTrue("expected a vsync tick, got $tick", tick > 0.0f)
        assertEquals(0.017333334, tick.toDouble(), 0.0001)
    }
}
