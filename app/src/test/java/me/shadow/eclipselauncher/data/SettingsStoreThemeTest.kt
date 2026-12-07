/* Reactive theme persistence tests for SettingsStore. */
package me.shadow.eclipselauncher.data

import android.app.Application
import com.tencent.mmkv.MMKV
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = Application::class)
class SettingsStoreThemeTest {
    private val context = RuntimeEnvironment.getApplication()

    @Before
    fun initializeMmkv() {
        MMKV.initialize(context)
    }

    @Test
    fun selectionEmitsImmediatelyAndPersists() = runTest {
        val store = SettingsStore(context)
        store.setThemeMode(ThemeMode.DYNAMIC)
        val nextEmission = async(start = CoroutineStart.UNDISPATCHED) {
            store.themeModeFlow().drop(1).first()
        }

        store.setThemeMode(ThemeMode.URBAN)

        assertEquals(ThemeMode.URBAN, nextEmission.await())
        assertEquals(ThemeMode.URBAN, store.themeMode())
        assertEquals(ThemeMode.URBAN, store.themeModeFlow().value)
    }

    @Test
    fun aNewStoreReadsThePersistedSelection() = runTest {
        val store = SettingsStore(context)
        store.setThemeMode(ThemeMode.URBAN)

        val restored = SettingsStore(context)

        assertEquals(ThemeMode.URBAN, restored.themeMode())
        assertEquals(ThemeMode.URBAN, restored.themeModeFlow().value)
        store.setThemeMode(ThemeMode.DYNAMIC)
    }
}
