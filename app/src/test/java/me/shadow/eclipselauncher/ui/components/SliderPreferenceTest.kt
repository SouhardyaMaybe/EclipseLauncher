package me.shadow.eclipselauncher.ui.components

import android.app.Application
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.performTouchInput
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = Application::class)
class SliderPreferenceTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun sliderUpdatesLiveAndCompletesOnceOnRelease() {
        var value by mutableIntStateOf(50)
        val changes = mutableListOf<Int>()
        var completions = 0
        composeRule.setContent {
            MaterialTheme {
                SliderPreference(
                    icon = Icons.Filled.Speed,
                    title = "Scale",
                    summary = "UI scale",
                    value = value,
                    valueRange = 25..100,
                    step = 5,
                    suffix = " %",
                    onValueChange = {
                        value = it
                        changes += it
                    },
                    onValueChangeFinished = { completions++ },
                )
            }
        }

        val slider = composeRule.onNode(
            SemanticsMatcher.keyIsDefined(SemanticsProperties.ProgressBarRangeInfo),
        )
        slider.performTouchInput {
            down(center)
            moveTo(Offset(width * 0.8f, center.y))
            up()
        }
        composeRule.waitForIdle()

        assertTrue("slider did not emit live values", changes.isNotEmpty())
        assertEquals("release must complete once", 1, completions)
        val range = slider.fetchSemanticsNode().config[SemanticsProperties.ProgressBarRangeInfo]
        assertEquals(value.toFloat(), range.current, 0.001f)

        val source = File("src/main/java/me/shadow/eclipselauncher/ui/components/Preferences.kt").readText()
        assertFalse("deprecated Slider(value = ...) overload remains", Regex("Slider\\(\\s*value\\s*=").containsMatchIn(source))
        assertTrue(source.contains("SliderState"))
        assertTrue(source.contains("onValueChangeFinished = onValueChangeFinished"))
    }
}
