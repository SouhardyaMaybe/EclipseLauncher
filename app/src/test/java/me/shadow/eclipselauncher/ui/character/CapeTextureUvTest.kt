package me.shadow.eclipselauncher.ui.character

import me.shadow.eclipselauncher.skinwalker.capeTextureUvDimensions
import org.junit.Assert.assertEquals
import org.junit.Test

class CapeTextureUvTest {
    @Test
    fun standardAndHdCapesUseTheirProportionalCanvas() {
        assertEquals(64.0f to 32.0f, capeTextureUvDimensions(64, 32))
        assertEquals(128.0f to 64.0f, capeTextureUvDimensions(128, 64))
        assertEquals(192.0f to 96.0f, capeTextureUvDimensions(192, 96))
        assertEquals(1024.0f to 512.0f, capeTextureUvDimensions(1024, 512))
    }

    @Test
    fun legacyCroppedCapeUsesTheFullUnwrap() {
        assertEquals(64.0f to 32.0f, capeTextureUvDimensions(22, 17))
    }
}
