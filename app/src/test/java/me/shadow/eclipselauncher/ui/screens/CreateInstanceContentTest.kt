package me.shadow.eclipselauncher.ui.screens

import android.app.Application
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import kotlinx.coroutines.CompletableDeferred
import me.shadow.eclipselauncher.data.McVersion
import me.shadow.eclipselauncher.data.MetaResult
import me.shadow.eclipselauncher.data.VersionCatalog
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = Application::class)
class CreateInstanceContentTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun loadingCrossfadesIntoRealVersionContent() {
        val result = CompletableDeferred<MetaResult<List<McVersion>>>()
        val catalog = FakeVersionCatalog(result)
        composeRule.mainClock.autoAdvance = false
        composeRule.setContent {
            CreateInstanceScreen(
                versions = catalog,
                onBack = {},
                onPickVersion = {},
                onModpack = {},
            )
        }
        composeRule.onNodeWithText("1.21").assertDoesNotExist()

        composeRule.runOnIdle {
            result.complete(
                MetaResult.Success(
                    listOf(McVersion("1.21", "release", 123L)),
                ),
            )
        }
        composeRule.mainClock.advanceTimeUntil(timeoutMillis = 2_000) {
            runCatching { composeRule.onNodeWithText("1.21").assertExists() }.isSuccess
        }
    }

    @Test
    fun emptyCacheFailureCrossfadesToVisibleError() {
        val result = CompletableDeferred<MetaResult<List<McVersion>>>()
        val catalog = FakeVersionCatalog(result)
        composeRule.mainClock.autoAdvance = false
        composeRule.setContent {
            CreateInstanceScreen(
                versions = catalog,
                onBack = {},
                onPickVersion = {},
                onModpack = {},
            )
        }

        composeRule.runOnIdle { result.complete(MetaResult.Error("offline")) }
        composeRule.mainClock.advanceTimeUntil(timeoutMillis = 2_000) {
            runCatching { composeRule.onNodeWithText("offline").assertExists() }.isSuccess
        }
    }

    private class FakeVersionCatalog(
        private val result: CompletableDeferred<MetaResult<List<McVersion>>>,
    ) : VersionCatalog {
        override fun getCachedVersions(): List<McVersion> = emptyList()
        override suspend fun minecraftVersions(): MetaResult<List<McVersion>> = result.await()
    }
}
