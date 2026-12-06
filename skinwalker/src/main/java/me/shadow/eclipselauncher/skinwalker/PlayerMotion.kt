/*
 * Copyright 2026 Shadow
 * SPDX-License-Identifier: Apache-2.0
 *
 * Ported exactly from dev.obsidianreborn.android.ui.launcher.PlayerMotion
 */
package me.shadow.eclipselauncher.skinwalker

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import kotlin.math.abs
import kotlin.math.atan
import kotlin.math.exp

class PlayerMotion {
    companion object {
        const val BODY_OMEGA = 8.0f
        const val DRAG_DEG_PER_PX = 0.32f
        const val FLING_FRICTION = 3.2f
        const val HEAD_OMEGA = 12.0f
        const val MAX_FLING = 540.0f
        const val NECK_LIMIT = 60.0f
        const val PITCH_OMEGA = 10.0f
        const val REST_YAW = -20.0f
    }

    private var bodyTarget: Float = REST_YAW
    private var bodyVel: Float = 0f
    var bodyYaw: Float = REST_YAW
    private var dragVelocity: Float = 0f
    private var dragging: Boolean = false
    private var fling: Float = 0f
    var headPitch: Float = 0f
    private var headPitchVel: Float = 0f
    var headYaw: Float = 0f
    private var headYawVel: Float = 0f

    private fun spring(f: Float, f2: Float, f3: Float, f4: Float, f5: Float): Float {
        return (((f2 - f) * (f4 * f4)) - ((f4 * 2.0f) * f3)) * f5 + f3
    }

    private fun wrapDegrees(f: Float): Float {
        var f2 = f % 360.0f
        if (f2 > 180.0f) {
            f2 -= 360.0f
        }
        return if (f2 < -180.0f) f2 + 360.0f else f2
    }

    fun beginDrag() {
        this.dragging = true
        this.fling = 0.0f
        this.dragVelocity = 0.0f
    }

    fun drag(f: Float, f2: Float) {
        val f3 = f * DRAG_DEG_PER_PX
        this.bodyTarget += f3
        var f2Local = f2
        if (f2Local < 0.004f) {
            f2Local = 0.004f
        }
        this.dragVelocity = ((f3 / f2Local) * 0.4f) + (this.dragVelocity * 0.6f)
    }

    fun endDrag() {
        this.dragging = false
        this.fling = this.dragVelocity.coerceIn(-MAX_FLING, MAX_FLING)
    }

    fun isMoving(): Boolean =
        dragging || fling != 0.0f ||
            abs(bodyVel) > 0.5f ||
            abs(headYawVel) > 0.5f ||
            abs(headPitchVel) > 0.5f

    fun reset() {
        this.fling = 0.0f
        this.bodyTarget = (Math.round((this.bodyYaw + 20.0f) / 360.0f) * 360.0f) - 20.0f
    }

    fun step(dt: Float, lookPos: Offset?, bounds: Rect?) {
        if (dt <= 0.0f) {
            return
        }

        var bodyOffset = 0.0f
        var headTarget = 0.0f
        var pitchTarget = 0.0f

        if (lookPos != null && bounds != null && bounds.bottom - bounds.top > 0.0f) {
            val centerX = bounds.center.x
            val anchorY = bounds.top + (bounds.bottom - bounds.top) * 0.22f
            val span = (bounds.bottom - bounds.top) * 0.35f
            val yaw = atan((lookPos.x - centerX) / span)
            val pitch = atan((lookPos.y - anchorY) / span)
            bodyOffset = -20.0f * yaw
            headTarget = -40.0f * yaw
            pitchTarget = 20.0f * pitch
        }

        if (!this.dragging && this.fling != 0.0f) {
            this.bodyTarget += this.fling * dt
            this.fling *= exp(-FLING_FRICTION * dt)
            if (abs(this.fling) < 2.0f) {
                this.fling = 0.0f
            }
        }

        this.bodyVel = spring(this.bodyYaw, this.bodyTarget + bodyOffset, this.bodyVel, BODY_OMEGA, dt)
        this.bodyYaw += this.bodyVel * dt

        val headYawTarget = wrapDegrees(headTarget - this.bodyYaw).coerceIn(-NECK_LIMIT, NECK_LIMIT)
        this.headYawVel = spring(this.headYaw, headYawTarget, this.headYawVel, HEAD_OMEGA, dt)
        this.headYaw += this.headYawVel * dt

        this.headPitchVel = spring(
            this.headPitch,
            pitchTarget.coerceIn(-30.0f, 30.0f),
            this.headPitchVel,
            PITCH_OMEGA,
            dt,
        )
        this.headPitch += this.headPitchVel * dt
    }
}
