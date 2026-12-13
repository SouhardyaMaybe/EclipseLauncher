package me.shadow.eclipselauncher.data

import android.app.Application
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = Application::class)
class MediaStoragePathTest {
    private val media = MediaStorage(RuntimeEnvironment.getApplication())

    @Test
    fun opaqueFileNamesStayInsideMediaStorage() {
        assertEquals("skin.png", media.file("skin.png").name)
    }

    @Test
    fun traversalAndAbsolutePathsAreRejected() {
        listOf("../outside", "nested/file.png", "/tmp/outside", ".", "..").forEach { name ->
            assertThrows("accepted invalid name: $name", IllegalArgumentException::class.java) {
                media.file(name)
            }
        }
    }
}
