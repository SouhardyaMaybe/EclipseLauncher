/*
 * Copyright 2026 Shadow
 * SPDX-License-Identifier: Apache-2.0
 *
 * Pure Kotlin hold-to-hover state machine. Time is supplied by the caller so
 * JVM tests and Compose's frame clock share exactly the same transitions.
 */
package me.shadow.eclipselauncher.ui.motion

/** Semantic outcome of one input/state transition. */
enum class HoldHoverEvent {
    NONE,
    HOLD_STARTED,
    NORMAL_CLICK,
    HOVER_COMPLETE,
    CANCELLED,
}

/**
 * Holds interaction state only; animation lives in Compose.
 *
 * Click semantics: an early release is one NORMAL_CLICK and never highlights.
 * A release after HOLD_STARTED is one HOVER_COMPLETE (the button's normal
 * onClick may still fire once, but no separate long-click action is emitted).
 * Scroll, second-finger, cancellation, and disposal never emit a click.
 */
class HoldHoverStateMachine(
    private val holdTimeoutMs: Long = 350L,
) {
    var isPressed: Boolean = false
        private set
    var isHolding: Boolean = false
        private set
    var isHovered: Boolean = false
        private set
    var isFocused: Boolean = false
        private set

    val isHighlighted: Boolean
        get() = isHolding || isHovered || isFocused

    private var pressStartedAtMs: Long? = null

    init {
        require(holdTimeoutMs >= 0L) { "holdTimeoutMs must be non-negative" }
    }

    fun onPress(nowMs: Long): HoldHoverEvent {
        isPressed = true
        isHolding = false
        pressStartedAtMs = nowMs
        return HoldHoverEvent.NONE
    }

    /** Advances the explicit clock and activates exactly at the timeout. */
    fun advanceTime(nowMs: Long): HoldHoverEvent {
        val startedAt = pressStartedAtMs ?: return HoldHoverEvent.NONE
        if (!isPressed || isHolding) return HoldHoverEvent.NONE
        if (nowMs - startedAt < holdTimeoutMs) return HoldHoverEvent.NONE

        isHolding = true
        return HoldHoverEvent.HOLD_STARTED
    }

    /** Releases the active press and clears the hold, never both click kinds. */
    fun onRelease(): HoldHoverEvent {
        if (!isPressed) return HoldHoverEvent.NONE
        val wasHolding = isHolding
        isPressed = false
        isHolding = false
        pressStartedAtMs = null
        return if (wasHolding) HoldHoverEvent.HOVER_COMPLETE else HoldHoverEvent.NORMAL_CLICK
    }

    /** Scroll/cancel clears every highlight source and never emits a click. */
    fun onCancel(): HoldHoverEvent {
        val hadActiveState = isPressed || isHolding || isHovered || isFocused
        isPressed = false
        isHolding = false
        isHovered = false
        isFocused = false
        pressStartedAtMs = null
        return if (hadActiveState) HoldHoverEvent.CANCELLED else HoldHoverEvent.NONE
    }

    fun onScrollStart(): HoldHoverEvent = onCancel()

    /** A second finger cancels the gesture; primary-finger release is a no-op. */
    fun onSecondFinger(): HoldHoverEvent = onCancel()

    fun onHoverChanged(hovered: Boolean) {
        isHovered = hovered
    }

    fun onFocusChanged(focused: Boolean) {
        isFocused = focused
    }

    fun dispose() {
        isPressed = false
        isHolding = false
        isHovered = false
        isFocused = false
        pressStartedAtMs = null
    }
}
