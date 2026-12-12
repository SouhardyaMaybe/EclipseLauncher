package me.shadow.eclipselauncher

import android.animation.ValueAnimator
import android.content.res.Configuration
import android.os.Bundle
import android.provider.Settings
import android.view.View
import android.view.ViewGroup
import android.view.animation.DecelerateInterpolator
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.ui.platform.ComposeView
import androidx.core.animation.doOnCancel
import androidx.core.animation.doOnEnd
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import dagger.hilt.android.AndroidEntryPoint
import me.shadow.eclipselauncher.ui.EclipseApp
import me.shadow.eclipselauncher.ui.components.EclipseSplash
import me.shadow.eclipselauncher.ui.system.LocalSystemBarsOwner
import me.shadow.eclipselauncher.ui.system.SystemBarsOwner
import me.shadow.eclipselauncher.ui.system.WindowSystemBarsController

internal const val SPLASH_EXIT_DURATION_MS = 450L

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    private var splashExitAnimator: ValueAnimator? = null
    private lateinit var systemBarsOwner: SystemBarsOwner

    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        systemBarsOwner = SystemBarsOwner(WindowSystemBarsController(window))
        splashScreen.setOnExitAnimationListener { provider ->
            val animatorScale = Settings.Global.getFloat(
                contentResolver,
                Settings.Global.ANIMATOR_DURATION_SCALE,
                1.0f,
            )
            if (animatorScale == 0.0f) {
                provider.remove()
                systemBarsOwner.onSplashExit()
                return@setOnExitAnimationListener
            }

            val progress = mutableFloatStateOf(0.0f)
            provider.iconView.visibility = View.INVISIBLE
            val composeView = ComposeView(this).apply {
                setContent { EclipseSplash(progress.floatValue) }
            }
            (provider.view as ViewGroup).addView(
                composeView,
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT,
            )

            splashExitAnimator = ValueAnimator.ofFloat(0.0f, 1.0f).apply {
                duration = SPLASH_EXIT_DURATION_MS
                interpolator = DecelerateInterpolator()
                addUpdateListener { animator ->
                    val value = animator.animatedValue as Float
                    progress.floatValue = value
                    provider.view.alpha = 1.0f - value
                    val scale = 1.0f + value * 0.03f
                    provider.view.scaleX = scale
                    provider.view.scaleY = scale
                }
                doOnEnd {
                    splashExitAnimator = null
                    provider.remove()
                    systemBarsOwner.onSplashExit()
                }
                doOnCancel {
                    splashExitAnimator = null
                    provider.remove()
                    systemBarsOwner.onSplashExit()
                }
            }
            splashExitAnimator?.start()
        }
        setContent {
            CompositionLocalProvider(LocalSystemBarsOwner provides systemBarsOwner) {
                EclipseApp()
            }
        }
    }

    override fun onResume() {
        super.onResume()
        systemBarsOwner.onResume()
    }

    override fun onPause() {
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
