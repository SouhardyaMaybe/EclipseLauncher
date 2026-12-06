/*
 * Copyright 2026 Shadow
 * SPDX-License-Identifier: Apache-2.0
 */
package me.shadow.eclipselauncher.ui.character

import me.shadow.eclipselauncher.skinwalker.DANCE_CIRCLE
import me.shadow.eclipselauncher.skinwalker.EMOTE_POSE_RECTS
import me.shadow.eclipselauncher.skinwalker.EmotePixelCircle
import me.shadow.eclipselauncher.skinwalker.EmotePixelRect
import me.shadow.eclipselauncher.skinwalker.Player3DAnimation
import org.junit.Assert.assertEquals
import org.junit.Test

class EmotePoseIconTest {

    @Test
    fun allEightIcons_matchReferencePixelGeometry() {
        val expected = mapOf(
            Player3DAnimation.WAVE to rects(
                10f, 2f, 4f, 4f, 9f, 7f, 6f, 7f, 6f, 7f, 2f, 7f,
                16f, 4f, 2f, 5f, 18f, 2f, 3f, 3f, 9f, 15f, 2f, 7f, 13f, 15f, 2f, 7f,
            ),
            Player3DAnimation.CLAP to rects(
                10f, 2f, 4f, 4f, 9f, 7f, 6f, 7f, 6f, 8f, 4f, 2f,
                14f, 8f, 4f, 2f, 10f, 7f, 4f, 3f, 9f, 15f, 2f, 7f, 13f, 15f, 2f, 7f,
            ),
            Player3DAnimation.CHEER to rects(
                10f, 3f, 4f, 4f, 9f, 8f, 6f, 6f, 5f, 3f, 2f, 6f, 4f, 2f, 2f, 2f,
                17f, 3f, 2f, 6f, 18f, 2f, 2f, 2f, 8f, 15f, 2f, 6f, 14f, 15f, 2f, 6f,
            ),
            Player3DAnimation.DANCE to rects(
                11f, 2f, 4f, 4f, 9f, 7f, 6f, 7f, 5f, 5f, 2f, 5f,
                16f, 9f, 2f, 5f, 8f, 15f, 2f, 6f, 14f, 14f, 2f, 7f,
                19.5f, 2f, 1f, 3f, 20.5f, 2f, 2f, 1f,
            ),
            Player3DAnimation.ZOMBIE to rects(
                10f, 2f, 4f, 4f, 9f, 7f, 6f, 7f, 6f, 8f, 12f, 2.5f,
                9f, 15f, 2f, 7f, 13f, 15f, 2f, 7f,
            ),
            Player3DAnimation.SNEAK to rects(
                10f, 6f, 4f, 4f, 8f, 11f, 7f, 4f, 6f, 11f, 2f, 4f,
                15f, 11f, 2f, 4f, 8f, 16f, 3f, 4f, 13f, 16f, 3f, 4f,
            ),
            Player3DAnimation.WALK to rects(
                10f, 2f, 4f, 4f, 9f, 7f, 6f, 7f, 6f, 6f, 2f, 6f,
                16f, 9f, 2f, 6f, 7f, 15f, 2.5f, 6f, 14f, 15f, 2.5f, 6f,
            ),
            Player3DAnimation.IDLE to rects(
                10f, 2f, 4f, 4f, 9f, 7f, 6f, 7f, 6f, 7f, 2f, 7f,
                16f, 7f, 2f, 7f, 9f, 15f, 2f, 7f, 13f, 15f, 2f, 7f,
            ),
        )

        assertEquals(Player3DAnimation.values().toSet(), EMOTE_POSE_RECTS.keys)
        assertEquals(expected, EMOTE_POSE_RECTS)
        assertEquals(EmotePixelCircle(19f, 5f, 1.5f), DANCE_CIRCLE)
    }

    private fun rects(vararg values: Float): List<EmotePixelRect> {
        require(values.size % 4 == 0)
        return values.toList().chunked(4).map { (x, y, width, height) ->
            EmotePixelRect(x, y, width, height)
        }
    }
}
