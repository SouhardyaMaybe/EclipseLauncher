package me.shadow.eclipselauncher.ui.components

import android.app.Application
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import me.shadow.eclipselauncher.SPLASH_EXIT_DURATION_MS
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = Application::class)
class EclipseSplashTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun m3ProgressIndicatorUsesDeterminateProgress() {
        composeRule.setContent {
            EclipseSplash(progress = 0.45f)
        }

        val range = composeRule.onNodeWithTag(SPLASH_PROGRESS_TAG)
            .fetchSemanticsNode()
            .config[androidx.compose.ui.semantics.SemanticsProperties.ProgressBarRangeInfo]
        assertEquals(0.45f, range.current, 0.0f)
        assertEquals(450L, SPLASH_EXIT_DURATION_MS)
    }
}
