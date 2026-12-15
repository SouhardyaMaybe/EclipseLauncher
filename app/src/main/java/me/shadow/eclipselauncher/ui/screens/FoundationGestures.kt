/*
 * Copyright 2026 Shadow
 * SPDX-License-Identifier: Apache-2.0
 *
 * Helper for experimental foundation gesture APIs.
 * This file opts in to ExperimentalFoundationApi so other files can use these helpers.
 */
@file:OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
package me.shadow.eclipselauncher.ui.screens

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.pointerInput
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.runtime.Composable

/**
 * Wrapper for pointerInput that includes the required @OptIn annotation.
 * Usage: Modifier.foundationPointerInput(key) { ... }
 */
@OptIn(ExperimentalFoundationApi::class)
inline fun Modifier.foundationPointerInput(
    key: Any,
    block: androidx.compose.foundation.gestures.PointerInputScope.() -> Unit
): Modifier = pointerInput(key, block)

/**
 * Wrapper for detectTapGestures that includes the required @OptIn annotation.
 * Usage: foundationDetectTapGestures(onPress = { ... }, onRelease = { ... }, ...)
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
inline fun androidx.compose.foundation.gestures.PointerInputScope.foundationDetectTapGestures(
    onPress: (() -> Unit)? = null,
    onTap: ((Offset) -> Unit)? = null,
    onDoubleTap: ((Offset) -> Unit)? = null,
    onLongPress: ((Offset) -> Unit)? = null,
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