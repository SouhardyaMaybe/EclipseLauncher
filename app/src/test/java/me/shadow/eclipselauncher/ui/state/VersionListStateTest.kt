package me.shadow.eclipselauncher.ui.state

import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runTest
import me.shadow.eclipselauncher.data.McVersion
import me.shadow.eclipselauncher.data.MetaResult
import me.shadow.eclipselauncher.data.VersionCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class VersionListStateTest {
    private val version = McVersion("1.21", "release", 123L)

    @Test
    fun emptyCacheShowsRealLoadingUntilSuccess() = runTest {
        val result = CompletableDeferred<MetaResult<List<McVersion>>>()
        val state = VersionListState(FakeVersionCatalog(emptyList()) { result.await() })
        assertTrue(state.loading)

        val refresh = launch { state.refresh() }
        assertTrue(state.loading)
        result.complete(MetaResult.Success(listOf(version)))
        refresh.join()

        assertEquals(listOf(version), state.allVersions)
        assertFalse(state.loading)
        assertNull(state.error)
    }

    @Test
    fun failureDoesNotDiscardCachedVersions() = runTest {
        val state = VersionListState(
            FakeVersionCatalog(listOf(version)) { MetaResult.Error("offline") },
        )
        state.refresh()
        assertEquals(listOf(version), state.allVersions)
        assertNull(state.error)
        assertFalse(state.loading)
    }

    @Test
    fun emptyCacheFailureIsVisible() = runTest {
        val state = VersionListState(
            FakeVersionCatalog(emptyList()) { MetaResult.Error("offline") },
        )
        state.refresh()
        assertEquals("offline", state.error)
        assertFalse(state.loading)
    }

    private class FakeVersionCatalog(
        private val cached: List<McVersion>,
        private val fetch: suspend () -> MetaResult<List<McVersion>>,
    ) : VersionCatalog {
        override fun getCachedVersions(): List<McVersion> = cached
        override suspend fun minecraftVersions(): MetaResult<List<McVersion>> = fetch()
    }
}
