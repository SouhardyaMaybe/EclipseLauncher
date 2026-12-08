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

@Composable
fun LazyItemScope.motionListItem(): Modifier = animateItem(
    fadeInSpec = motionSpec(MotionRole.ENTER),
    placementSpec = motionSpec(MotionRole.ENTER),
    fadeOutSpec = motionSpec(MotionRole.EXIT),
)
