/*
 * Copyright 2026 Shadow
 * SPDX-License-Identifier: Apache-2.0
 *
 * Ported exactly from dev.obsidianreborn.android.ui.background.SharedVsync
 */
package me.shadow.eclipselauncher.skinwalker

internal object SharedVsync {
    private val slots = ArrayList<Slot>(2)

    fun isTick(frameTimeNanos: Long, fps: Int): Boolean {
        var slot = slots.firstOrNull { it.fps == fps }
        if (slot == null) {
            slot = Slot(fps)
            slots.add(slot)
        }

        if (slot.frame == frameTimeNanos) {
            return slot.tick
        }

        if (slot.prevFrame != 0L) {
            val delta = ((frameTimeNanos - slot.prevFrame) / 1.0E9f).coerceIn(0.0f, 0.05f)
            slot.vsync = slot.vsync + (delta - slot.vsync) * 0.1f
        }
        slot.prevFrame = frameTimeNanos
        slot.frame = frameTimeNanos

        val elapsed = (frameTimeNanos - slot.lastTick) / 1.0E9f
        slot.tick = slot.lastTick == 0L || slot.vsync * 0.5f + elapsed >= 1.0f / fps
        if (slot.tick) {
            slot.lastTick = frameTimeNanos
        }
        return slot.tick
    }

    private class Slot(val fps: Int) {
        var frame: Long = 0L
        var lastTick: Long = 0L
        var prevFrame: Long = 0L
        var tick: Boolean = false
        var vsync: Float = 0.016666668f
    }
}
