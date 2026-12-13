package me.shadow.eclipselauncher.ui.components

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = Application::class)
class EclipseLoadingIndicatorTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun indicatorHasIndeterminateSemanticsAndLeavesWithRealState() {
        var loading by mutableStateOf(true)
        composeRule.setContent {
            if (loading) EclipseLoadingIndicator(Modifier.testTag(LOADING_TAG))
        }

        val range = composeRule.onNodeWithTag(LOADING_TAG)
            .fetchSemanticsNode()
            .config[SemanticsProperties.ProgressBarRangeInfo]
        assertEquals(ProgressBarRangeInfo.Indeterminate, range)

        composeRule.runOnIdle { loading = false }
        composeRule.onNodeWithTag(LOADING_TAG).assertDoesNotExist()
    }

    @Test
    fun allIndeterminateScreensUseTheSharedM3Loader() {
        val sources = File("src/main/java").walkTopDown()
            .filter { it.extension == "kt" }
            .toList()
        val classic = sources.filter { it.readText().contains("CircularProgressIndicator") }
        assertTrue("classic circular indicators remain: $classic", classic.isEmpty())

        val direct = sources.filter {
            it.name != "EclipseLoadingIndicator.kt" &&
                it.readText().contains("androidx.compose.material3.LoadingIndicator")
        }
        assertTrue("screens bypass the shared M3 loader: $direct", direct.isEmpty())

        listOf("CreateInstanceScreen.kt", "LoaderPickerScreen.kt").forEach { name ->
            val source = sources.single { it.name == name }.readText()
            assertTrue("$name does not use the M3 loader", source.contains("EclipseLoadingIndicator("))
        }
    }

    private companion object {
        const val LOADING_TAG = "eclipse-loading-indicator"
    }
}
