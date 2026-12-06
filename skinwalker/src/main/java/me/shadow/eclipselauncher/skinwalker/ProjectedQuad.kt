/*
 * Copyright 2026 Shadow
 * SPDX-License-Identifier: Apache-2.0
 *
 * Ported exactly from dev.obsidianreborn.android.ui.launcher.ProjectedQuad
 */
package me.shadow.eclipselauncher.skinwalker

data class ProjectedQuad(
    val x0: Float,
    val y0: Float,
    val x1: Float,
    val y1: Float,
    val x2: Float,
    val y2: Float,
    val x3: Float,
    val y3: Float,
    val u0: Float,
    val v0: Float,
    val u1: Float,
    val v1: Float,
    val u2: Float,
    val v2: Float,
    val u3: Float,
    val v3: Float,
    val depth: Float,
    val isFrontFacing: Boolean,
    val isOverlay: Boolean,
    val lightingColor: Int,
    val shadow: FloatArray? = null,
)
