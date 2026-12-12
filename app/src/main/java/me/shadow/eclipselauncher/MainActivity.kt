package me.shadow.eclipselauncher

import android.animation.ValueAnimator
import android.content.res.Configuration
import android.os.Bundle
import android.provider.Settings
import android.view.animation.DecelerateInterpolator
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.core.animation.doOnCancel
import androidx.core.animation.doOnEnd
import dagger.hilt.android.AndroidEntryPoint
import me.shadow.eclipselauncher.ui.EclipseApp
import me.shadow.eclipselauncher.ui.components.EclipseSplash
import me.shadow.eclipselauncher.ui.system.LocalSystemBarsOwner
import me.shadow.eclipselauncher.ui.system.SystemBarsOwner
import me.shadow.eclipselauncher.ui.system.WindowSystemBarsController

internal const val SPLASH_EXIT_DURATION_MS = 450L
private const val SPLASH_COMPLETED_KEY = "splash.completed"

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    private var splashExitAnimator: ValueAnimator? = null
    private val splashProgress = mutableFloatStateOf(0.0f)
    private val showSplash = mutableStateOf(true)
    private lateinit var systemBarsOwner: SystemBarsOwner

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        systemBarsOwner = SystemBarsOwner(WindowSystemBarsController(window))
        showSplash.value = savedInstanceState?.getBoolean(SPLASH_COMPLETED_KEY) != true

        setContent {
            if (showSplash.value) {
                LaunchedEffect(Unit) { startSplashExit() }
                EclipseSplash(splashProgress.floatValue)
            } else {
                CompositionLocalProvider(LocalSystemBarsOwner provides systemBarsOwner) {
                    EclipseApp()
                }
            }
        }
    }

    private fun startSplashExit() {
        val animatorScale = Settings.Global.getFloat(
            contentResolver,
            Settings.Global.ANIMATOR_DURATION_SCALE,
            1.0f,
        )
        if (animatorScale == 0.0f) {
            showSplash.value = false
            systemBarsOwner.onSplashExit()
            return
        }
        splashExitAnimator = ValueAnimator.ofFloat(0.0f, 1.0f).apply {
            duration = SPLASH_EXIT_DURATION_MS
            interpolator = DecelerateInterpolator()
            addUpdateListener { animator ->
                splashProgress.floatValue = animator.animatedValue as Float
            }
            doOnEnd {
                splashExitAnimator = null
                showSplash.value = false
                systemBarsOwner.onSplashExit()
            }
            doOnCancel {
                splashExitAnimator = null
                showSplash.value = false
            }
        }
        splashExitAnimator?.start()
    }

    private fun finishSplash() {
        splashExitAnimator?.cancel()
        splashProgress.floatValue = 1.0f
        showSplash.value = false
        systemBarsOwner.onSplashExit()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putBoolean(SPLASH_COMPLETED_KEY, !showSplash.value)
        super.onSaveInstanceState(outState)
    }

    override fun onResume() {
        super.onResume()
        systemBarsOwner.onResume()
    }

    override fun onPause() {
        finishSplash()
        systemBarsOwner.onPause()
        super.onPause()
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        systemBarsOwner.onWindowFocusChanged(hasFocus)
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        systemBarsOwner.onConfigurationChanged()
    }

    override fun onDestroy() {
        splashExitAnimator?.cancel()
        super.onDestroy()
    }
}
