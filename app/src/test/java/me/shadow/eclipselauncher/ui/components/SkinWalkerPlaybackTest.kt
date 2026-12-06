/*
 * Copyright 2026 Shadow
 * SPDX-License-Identifier: Apache-2.0
 *
 * Playback-speed and model-framing regressions for SkinWalkerPlayer.
 */
package me.shadow.eclipselauncher.ui.components

import me.shadow.eclipselauncher.skinwalker.advanceSkinAnimationTime
import me.shadow.eclipselauncher.skinwalker.skinModelScale
import org.junit.Assert.assertEquals
import org.junit.Test

class SkinWalkerPlaybackTest {

    @Test
    fun animationTimeAdvancesAtOnePointFiveTimesRealTime() {
        assertEquals(2.375, advanceSkinAnimationTime(2.0f, 0.25f).toDouble(), 0.000001)
        assertEquals(0.025, advanceSkinAnimationTime(0.0f, 1.0f / 60.0f).toDouble(), 0.000001)
    }

    @Test
    fun modelUsesSeventyTwoPercentNormallyAndSeventyPercentFullscreen() {
        val normalHeight = skinModelScale(800.0f, NORMAL_MODEL_HEIGHT_FRACTION) * 32.0f
        val fullscreenHeight = skinModelScale(800.0f, FULLSCREEN_MODEL_HEIGHT_FRACTION) * 32.0f

        assertEquals(576.0, normalHeight.toDouble(), 0.0001)
        assertEquals(560.0, fullscreenHeight.toDouble(), 0.0001)
    }
}
