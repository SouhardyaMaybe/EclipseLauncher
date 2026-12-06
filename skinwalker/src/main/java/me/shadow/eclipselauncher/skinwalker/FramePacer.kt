/*
 * Copyright 2026 Shadow
 * SPDX-License-Identifier: Apache-2.0
 *
 * Ported exactly from dev.obsidianreborn.android.ui.background.FramePacer
 */
package me.shadow.eclipselauncher.skinwalker

class FramePacer {
    companion object {
        const val FULL_RATE = 1000
    }

    private var last: Long = 0L
    private var pending: Float = 0.0f

    fun advance(frameTimeNanos: Long, fps: Int): Float {
        val previous = this.last
        if (previous == 0L) {
            this.last = frameTimeNanos
            return 0.0f
        }

        val delta = (frameTimeNanos - previous) / 1.0E9f
        this.pending = delta.coerceIn(0.0f, 0.05f) + this.pending
        this.last = frameTimeNanos

        if (fps < FULL_RATE && !SharedVsync.isTick(frameTimeNanos, fps)) {
            return -1.0f
        }

        val result = if (this.pending > 0.05f) 0.05f else this.pending
        this.pending = 0.0f
        return result
    }
}
