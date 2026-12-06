/*
 * Copyright 2026 Shadow
 * SPDX-License-Identifier: Apache-2.0
 *
 * Test tag constants used by the skin dialog tests.
 * These must match the tags used in SkinCustomizationDialog and the reference SkinModelView.
 */
package me.shadow.eclipselauncher.skinwalker

/** Test hook: the real dialog tests use this to read the model canvas bounds. */
const val SKIN_MODEL_CANVAS_TAG = "skinModelCanvas"

/** Test hook: the real dialog tests use this to find the full-screen toggle button. */
const val FULLSCREEN_BUTTON_TAG = "fullscreenButton"

/** Test hook: the real dialog tests use this to find the emote toggle button. */
const val EMOTE_BUTTON_TAG = "emoteButton"

/** Test hook: the horizontal emote list used to verify selected-item scrolling. */
const val EMOTE_PICKER_LIST_TAG = "emotePickerList"

/** Test hook: the read-only indicator for the selected slim/wide player model. */
const val SKIN_TYPE_PILL_TAG = "skinTypePill"
