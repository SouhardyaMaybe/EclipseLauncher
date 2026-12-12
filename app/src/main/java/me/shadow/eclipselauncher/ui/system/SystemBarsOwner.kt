package me.shadow.eclipselauncher.ui.system

/** Single desired-state policy: bars are hidden only for the fullscreen model. */
fun systemBarsVisible(isFullscreenModel: Boolean): Boolean = !isFullscreenModel

interface SystemBarsController {
    fun setVisible(visible: Boolean)
}

/** Owns desired bar state and reapplies it at every lifecycle boundary. */
class SystemBarsOwner(
    private val controller: SystemBarsController,
) {
    private var isFullscreenModel = false
    private var isForeground = false

    fun onResume() {
        isForeground = true
        reapply()
    }

    fun onPause() {
        // Do not hide bars or touch a window that may be going away.
        isForeground = false
    }

    fun onWindowFocusChanged(hasFocus: Boolean) {
        if (hasFocus) reapply()
    }

    fun onConfigurationChanged() = reapply()

    fun onSplashExit() = reapply()

    fun enterFullscreenModel() {
        isFullscreenModel = true
        reapply()
    }

    fun exitFullscreenModel() {
        isFullscreenModel = false
        reapply()
    }

    fun onDialogDisposed() {
        // Disposal is also an exit path, including rapid dismiss/navigation.
        isFullscreenModel = false
        reapply()
    }

    fun reapply() {
        if (isForeground) controller.setVisible(systemBarsVisible(isFullscreenModel))
    }
}
