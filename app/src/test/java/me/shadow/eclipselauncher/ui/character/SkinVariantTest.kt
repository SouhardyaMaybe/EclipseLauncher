/*
 * Copyright 2026 Shadow
 * SPDX-License-Identifier: Apache-2.0
 *
 * Slim/wide detection and selection regressions for the 3D skin preview.
 */
package me.shadow.eclipselauncher.ui.character

import android.app.Application
import android.graphics.Bitmap
import me.shadow.eclipselauncher.ui.components.shouldUseSlimModel
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = Application::class)
class SkinVariantTest {

    private val context = RuntimeEnvironment.getApplication()

    @Test
    fun modernSkinWithTransparentReferencePixelIsSlim() {
        assertTrue(SkinManager.isSlimSkin(skinWithMarker(height = 64, alpha = 0)))
    }

    @Test
    fun modernSkinWithOpaqueReferencePixelIsWide() {
        assertFalse(SkinManager.isSlimSkin(skinWithMarker(height = 64, alpha = 255)))
    }

    @Test
    fun legacySkinRemainsWideEvenWithTransparentReferencePixel() {
        assertFalse(SkinManager.isSlimSkin(skinWithMarker(height = 32, alpha = 0)))
    }

    @Test
    fun selectionCombinesMetadataAndDetectionLikeTheReference() {
        assertTrue("local detected Alex", shouldUseSlimModel(null, detectedSlim = true))
        assertFalse("local detected Steve", shouldUseSlimModel(null, detectedSlim = false))
        assertTrue(
            "detected Alex wins over stale classic metadata",
            shouldUseSlimModel("CLASSIC", detectedSlim = true),
        )
        assertTrue(
            "explicit Microsoft Alex metadata is retained",
            shouldUseSlimModel("SLIM", detectedSlim = false),
        )
        assertFalse("missing metadata defaults to wide", shouldUseSlimModel(null, detectedSlim = false))
    }

    @Test
    fun builtInTexturesMatchTheirSelectedModelVariants() {
        assertTrue(SkinManager.isSlimSkin(defaultSkinForVariant(context, slim = true)))
        assertFalse(SkinManager.isSlimSkin(defaultSkinForVariant(context, slim = false)))
    }

    private fun skinWithMarker(height: Int, alpha: Int): Bitmap {
        val bitmap = Bitmap.createBitmap(64, height, Bitmap.Config.ARGB_8888)
        bitmap.eraseColor(android.graphics.Color.WHITE)
        bitmap.setPixel(55, 20, android.graphics.Color.argb(alpha, 255, 255, 255))
        return bitmap
    }
}
