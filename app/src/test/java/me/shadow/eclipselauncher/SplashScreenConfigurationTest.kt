package me.shadow.eclipselauncher

import android.app.Application
import android.content.ComponentName
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [26, 31], application = Application::class)
class SplashScreenConfigurationTest {
    @Test
    fun launcherActivityUsesSplashThemeAndReturnsToAppTheme() {
        val context = RuntimeEnvironment.getApplication()
        val activity = context.packageManager.getActivityInfo(
            ComponentName(context, MainActivity::class.java),
            0,
        )

        assertEquals(R.style.Theme_Eclipse_Starting, activity.theme)
        assertEquals(R.style.Theme_Eclipse, context.applicationInfo.theme)
    }
}
