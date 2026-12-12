package me.shadow.eclipselauncher.ui.screens

import android.app.Application
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNode
import androidx.compose.ui.semantics.SemanticsMatcher
import androidx.compose.ui.semantics.SemanticsProperties
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = Application::class)
class ModpackProgressIndicatorTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun linearProgressUsesRealFractionAndLambdaOverload() {
        composeRule.setContent {
            RealDownloadProgress(downloadProgress = 0.42f)
        }
        val range = composeRule.onNode(
            SemanticsMatcher.keyIsDefined(SemanticsProperties.ProgressBarRangeInfo),
        ).fetchSemanticsNode().config[SemanticsProperties.ProgressBarRangeInfo]
        assertEquals(0.42f, range.current, 0.0001f)

        val sources = File("src/main/java").walkTopDown()
            .filter { it.extension == "kt" }
            .map { it.readText() }
            .joinToString("\n")
        val deprecatedFloatOverload = Regex(
            "LinearProgressIndicator\\(\\s*progress\\s*=\\s*[A-Za-z_][A-Za-z0-9_]*\\s*,",
        )
        assertFalse(
            "deprecated LinearProgressIndicator Float overload remains",
            deprecatedFloatOverload.containsMatchIn(sources),
        )
    }
}
