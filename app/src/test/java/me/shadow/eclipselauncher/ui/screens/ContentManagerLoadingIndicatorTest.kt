package me.shadow.eclipselauncher.ui.screens

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import java.io.File
import org.junit.Assert.assertFalse
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = Application::class)
class ContentManagerLoadingIndicatorTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun loadingIndicatorAppearsAndDisappearsWithRealState() {
        var loading by mutableStateOf(true)
        composeRule.setContent {
            if (loading) ListLoadingOverlay()
        }
        composeRule.onNodeWithTag(CONTENT_LOADING_TAG).assertExists()

        composeRule.runOnIdle { loading = false }
        composeRule.onNodeWithTag(CONTENT_LOADING_TAG).assertDoesNotExist()
    }

    @Test
    fun noNativeOrCustomLoadingWidgetRemains() {
        val forbidden = listOf(
            "android.widget.ProgressBar",
            "LoadingSpinner",
            "LoadingAnimation",
            "SpinningLoader",
        )
        val sources = File("src/main/java").walkTopDown()
            .filter { it.extension == "kt" }
            .map { it.readText() }
            .joinToString("\n")
        forbidden.forEach { pattern ->
            assertFalse("unexpected custom/native loading widget: $pattern", sources.contains(pattern))
        }
    }
}
