/* Reactive theme persistence tests for SettingsStore. */
package me.shadow.eclipselauncher.data

import android.app.Application
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = Application::class)
class SettingsStoreThemeTest {
    private val context = RuntimeEnvironment.getApplication()

    @Test
    fun selectionEmitsImmediatelyAndPersists() = runTest {
        val storage = InMemorySettingsStorage()
        val store = SettingsStore(context, storage)
        store.setThemeMode(ThemeMode.SYSTEM_DEFAULT)
        val nextEmission = async(start = CoroutineStart.UNDISPATCHED) {
            store.themeModeFlow().drop(1).first()
        }

        store.setThemeMode(ThemeMode.URBAN)

        assertEquals(ThemeMode.URBAN, nextEmission.await())
        assertEquals(ThemeMode.URBAN, store.themeMode())
        assertEquals(ThemeMode.URBAN, store.themeModeFlow().value)
    }

    @Test
    fun legacyDynamicSelectionMigratesToSystemDefault() {
        val storage = InMemorySettingsStorage()
        storage.put("theme_mode", "DYNAMIC")
        val store = SettingsStore(context, storage)
        assertEquals(ThemeMode.SYSTEM_DEFAULT, store.themeMode())
    }

    @Test
    fun aNewStoreReadsThePersistedSelection() = runTest {
        val storage = InMemorySettingsStorage()
        val store = SettingsStore(context, storage)
        store.setThemeMode(ThemeMode.URBAN)

        val restored = SettingsStore(context, storage)

        assertEquals(ThemeMode.URBAN, restored.themeMode())
        assertEquals(ThemeMode.URBAN, restored.themeModeFlow().value)
        store.setThemeMode(ThemeMode.SYSTEM_DEFAULT)
    }

    private class InMemorySettingsStorage : SettingsStorage {
        private val values = mutableMapOf<String, Any>()

        override fun getBoolean(key: String, defaultValue: Boolean): Boolean =
            values[key] as? Boolean ?: defaultValue

        override fun getInt(key: String, defaultValue: Int): Int =
            values[key] as? Int ?: defaultValue

        override fun getString(key: String, defaultValue: String): String =
            values[key] as? String ?: defaultValue

        override fun put(key: String, value: Any) {
            values[key] = value
        }

        override fun contains(key: String): Boolean = values.containsKey(key)
    }
}
