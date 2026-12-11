package me.shadow.eclipselauncher

import android.os.Bundle
import android.provider.Settings
import android.view.animation.DecelerateInterpolator
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import me.shadow.eclipselauncher.ui.EclipseApp
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        splashScreen.setOnExitAnimationListener { provider ->
            val animatorScale = Settings.Global.getFloat(
                contentResolver,
                Settings.Global.ANIMATOR_DURATION_SCALE,
                1.0f,
            )
            if (animatorScale == 0.0f) {
                provider.remove()
                return@setOnExitAnimationListener
            }
            provider.view.animate()
                .alpha(0.0f)
                .scaleX(1.03f)
                .scaleY(1.03f)
                .setDuration(180L)
                .setInterpolator(DecelerateInterpolator())
                .withEndAction { provider.remove() }
                .start()
        }
        setContent {
            EclipseApp()
        }
    }
}
