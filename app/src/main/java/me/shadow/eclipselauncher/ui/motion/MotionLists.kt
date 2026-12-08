/*
 * Copyright 2026 Shadow
 * SPDX-License-Identifier: Apache-2.0
 *
 * Keyed-list motion. Use only on items with stable keys: appearance,
 * disappearance, and placement all resolve through semantic roles.
 */
package me.shadow.eclipselauncher.ui.motion

import androidx.compose.foundation.lazy.LazyItemScope
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.IntOffset

@Composable
fun LazyItemScope.motionListItem(): Modifier = Modifier.animateItem(
    fadeInSpec = motionSpec<Float>(MotionRole.ENTER),
    placementSpec = motionSpec<IntOffset>(MotionRole.ENTER),
    fadeOutSpec = motionSpec<Float>(MotionRole.EXIT),
)
