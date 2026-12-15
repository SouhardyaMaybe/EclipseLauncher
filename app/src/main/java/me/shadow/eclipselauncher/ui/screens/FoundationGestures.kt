/*
 * Copyright 2026 Shadow
 * SPDX-License-Identifier: Apache-2.0
 *
 * Wrapper for experimental foundation gesture APIs.
 * This file opts in to ExperimentalFoundationApi so other files don't need to.
 */
@file:OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
package me.shadow.eclipselauncher.ui.screens

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.pointerInput
import androidx.compose.ui.Modifier

// Re-export pointerInput for use on Modifier
@OptIn(ExperimentalFoundationApi::class)
inline fun Modifier.pointerInputWrapper(
    key: Any,
    block: androidx.compose.foundation.gestures.PointerInputScope.() -> Unit
): Modifier = pointerInput(key, block)

// Re-export detectTapGestures
@OptIn(ExperimentalFoundationApi::class)
inline fun androidx.compose.foundation.gestures.PointerInputScope.detectTapGesturesWrapper(
    onPress: (() -> Unit)? = null,
    onTap: ((androidx.compose.ui.geometry.Offset) -> Unit)? = null,
    onDoubleTap: ((androidx.compose.ui.geometry.Offset) -> Unit)? = null,
    onLongPress: ((androidx.compose.ui.geometry.Offset) -> Unit)? = null,
    onRelease: (() -> Unit)? = null,
    onCancel: (() -> Unit)? = null,
): Unit = detectTapGestures(
    onPress = onPress,
    onTap = onTap,
    onDoubleTap = onDoubleTap,
    onLongPress = onLongPress,
    onRelease = onRelease,
    onCancel = onCancel,
)