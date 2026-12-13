package me.shadow.eclipselauncher.ui.state

import java.io.IOException
import kotlinx.coroutines.test.runTest
import me.shadow.eclipselauncher.data.LoaderCatalog
import me.shadow.eclipselauncher.data.LoaderKind
import me.shadow.eclipselauncher.data.LoaderPickerData
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LoaderPickerStateTest {
    @Test
    fun loadingAndLoaderChoicesShareOneState() = runTest {
        val expected = LoaderPickerData(
            available = mapOf(LoaderKind.FABRIC to true),
            versions = emptyMap(),
        )
        val state = LoaderPickerState(FakeLoaderCatalog { expected })
        assertNull(state.data)
        state.load("1.21")
        assertEquals(expected, state.data)
        assertFalse(state.failed)

        state.toggle(LoaderKind.FABRIC)
        assertEquals(LoaderKind.FABRIC, state.selected)
        assertEquals(LoaderKind.FABRIC, state.expanded)
        state.pickVersion(LoaderKind.FABRIC, "0.18.0")
        assertEquals("0.18.0", state.selectedLoaderVersion)

        state.toggle(LoaderKind.VANILLA)
        assertEquals(LoaderKind.VANILLA, state.selected)
        assertNull(state.expanded)
        assertEquals("0.18.0", state.loaderVersions[LoaderKind.FABRIC])
    }

    @Test
    fun unexpectedFailureHasARetryStateInsteadOfForeverSpinner() = runTest {
        val state = LoaderPickerState(FakeLoaderCatalog { throw IOException("offline") })
        state.load("1.21")
        assertTrue(state.failed)
        assertNull(state.data)
    }

    private class FakeLoaderCatalog(
        private val load: suspend () -> LoaderPickerData,
    ) : LoaderCatalog {
        override suspend fun loaderPickerData(mcVersion: String): LoaderPickerData = load()
    }
}
