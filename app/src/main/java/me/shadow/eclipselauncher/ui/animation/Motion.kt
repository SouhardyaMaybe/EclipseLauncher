/*
 * Copyright 2026 Shadow
 * SPDX-License-Identifier: Apache-2.0
 *
 * Compatibility shim for existing caret call sites. The implementation lives
 * in the centralized motion package; no independent spring is kept here.
 */
package me.shadow.eclipselauncher.ui.animation

import androidx.compose.ui.Modifier
import me.shadow.eclipselauncher.ui.motion.disclosureRotation

/** Flips a caret/arrow 180° while [open] using the shared icon-morph role. */
fun Modifier.caretRotation(open: Boolean): Modifier = disclosureRotation(open)
