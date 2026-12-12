package me.shadow.eclipselauncher.ui.system

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SystemBarsOwnerTest {
    private class FakeController : SystemBarsController {
        val calls = mutableListOf<Boolean>()
        override fun setVisible(visible: Boolean) {
            calls += visible
        }
    }

    @Test
    fun enteringExitingDismissingAndDisposingApplyDesiredState() {
        val controller = FakeController()
        val owner = SystemBarsOwner(controller)
        owner.onResume()
        assertEquals(listOf(true), controller.calls)

        owner.enterFullscreenModel()
        assertEquals(false, controller.calls.last())
        owner.exitFullscreenModel()
        assertEquals(true, controller.calls.last())
        owner.enterFullscreenModel()
        owner.onDialogDisposed()
        assertEquals(true, controller.calls.last())
        assertFalse(systemBarsVisible(isFullscreenModel = true))
        assertTrue(systemBarsVisible(isFullscreenModel = false))
    }

    @Test
    fun configurationAndFocusGainReapplyCurrentState() {
        val controller = FakeController()
        val owner = SystemBarsOwner(controller)
        owner.onResume()
        owner.enterFullscreenModel()
        val hiddenCalls = controller.calls.size
        owner.onConfigurationChanged()
        assertEquals(hiddenCalls + 1, controller.calls.size)
        assertEquals(false, controller.calls.last())
        owner.onWindowFocusChanged(hasFocus = false)
        assertEquals(hiddenCalls + 1, controller.calls.size)
        owner.onWindowFocusChanged(hasFocus = true)
        assertEquals(false, controller.calls.last())

        owner.exitFullscreenModel()
        owner.onConfigurationChanged()
        assertEquals(true, controller.calls.last())
    }

    @Test
    fun pauseSkipsWindowWorkAndResumeReapplies() {
        val controller = FakeController()
        val owner = SystemBarsOwner(controller)
        owner.onResume()
        owner.onPause()
        val pausedCalls = controller.calls.size
        owner.onConfigurationChanged()
        owner.onWindowFocusChanged(hasFocus = true)
        owner.onSplashExit()
        assertEquals(pausedCalls, controller.calls.size)

        owner.onResume()
        assertEquals(true, controller.calls.last())
        owner.enterFullscreenModel()
        owner.onPause()
        owner.onResume()
        assertEquals(false, controller.calls.last())
    }

    @Test
    fun splashExitAlsoRestoresVisibleState() {
        val controller = FakeController()
        val owner = SystemBarsOwner(controller)
        owner.onResume()
        owner.onSplashExit()
        assertEquals(listOf(true, true), controller.calls)
    }
}
