/*
 * Copyright 2026 Shadow
 * SPDX-License-Identifier: Apache-2.0
 *
 * SETTINGS STORE: typed MMKV access for every launcher preference, plus the
 * renderer id/name tables shared between the settings screens and the instance
 * editor. Keys mirror the reference launcher so values survive a migration.
 */
package me.shadow.eclipselauncher.data

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Local persistence for the settings screens. Every accessor reads straight
 * through to MMKV so a switch or slider survives a restart; writes are
 * synchronous and visible to the next read immediately.
 *
 * Additionally, each setting exposes a StateFlow so UI can observe changes
 * reactively. When a value is written, both MMKV and the corresponding
 * StateFlow are updated.
 */

/** UI theme: system default follows system dark mode, LIGHT is forced light,
 *  and URBAN is the fixed gray palette copied from Zalith Launcher 2. */
enum class ThemeMode { SYSTEM_DEFAULT, LIGHT, URBAN }

class SettingsStore(
    context: Context,
    private val storage: SettingsStorage = defaultSettingsStorage(),
) {
    private val appContext = context.applicationContext

    // Maps of observable flows for each setting key
    private val booleanFlows = mutableMapOf<String, MutableStateFlow<Boolean>>()
    private val intFlows = mutableMapOf<String, MutableStateFlow<Int>>()
    private val stringFlows = mutableMapOf<String, MutableStateFlow<String>>()

    init {
        migrateLegacyPreferences()
    }

    // Initialized after legacy migration so the first emitted value is accurate.
    private val themeModeState = MutableStateFlow(themeMode())

    private fun booleanFlow(key: String, defaultValue: Boolean): MutableStateFlow<Boolean> =
        booleanFlows.getOrPut(key) {
            MutableStateFlow(boolean(key, defaultValue))
        }

    private fun intFlow(key: String, defaultValue: Int): MutableStateFlow<Int> =
        intFlows.getOrPut(key) {
            MutableStateFlow(int(key, defaultValue))
        }

    private fun stringFlow(key: String, defaultValue: String): MutableStateFlow<String> =
        stringFlows.getOrPut(key) {
            MutableStateFlow(string(key, defaultValue))
        }

    fun boolean(key: String, defaultValue: Boolean): Boolean = storage.getBoolean(key, defaultValue)

    fun setBoolean(key: String, value: Boolean) {
        storage.put(key, value)
        booleanFlow(key, false).value = value
    }

    fun string(key: String, defaultValue: String): String = storage.getString(key, defaultValue)

    fun setString(key: String, value: String) {
        storage.put(key, value)
        stringFlow(key, "").value = value
    }

    fun int(key: String, defaultValue: Int): Int = storage.getInt(key, defaultValue)

    fun setInt(key: String, value: Int) {
        storage.put(key, value)
        intFlow(key, 0).value = value
    }

    // Observable flows for reactive UI
    fun getBooleanFlow(key: String, defaultValue: Boolean): StateFlow<Boolean> =
        booleanFlow(key, defaultValue).asStateFlow()

    fun getIntFlow(key: String, defaultValue: Int): StateFlow<Int> =
        intFlow(key, defaultValue).asStateFlow()

    fun getStringFlow(key: String, defaultValue: String): StateFlow<String> =
        stringFlow(key, defaultValue).asStateFlow()

    /**
     * Settings used to live in SharedPreferences. Copy them once so an
     * in-place update keeps every choice the user already made.
     */
    private fun migrateLegacyPreferences() {
        if (storage.getBoolean(KEY_MIGRATED, false)) return
        val legacy = appContext.getSharedPreferences(LEGACY_PREFS, Context.MODE_PRIVATE)
        legacy.all.forEach { (key, value) ->
            if (!storage.contains(key)) {
                when (value) {
                    is Boolean -> storage.put(key, value)
                    is Int -> storage.put(key, value)
                    is Long -> storage.put(key, value)
                    is Float -> storage.put(key, value)
                    is String -> storage.put(key, value)
                }
            }
        }
        storage.put(KEY_MIGRATED, true)
        legacy.edit().clear().apply()
    }

    companion object {
        private const val LEGACY_PREFS = "eclipse_settings"
        private const val KEY_MIGRATED = "_migrated_from_prefs"
        private const val THEME_MODE = "theme_mode"

        const val RENDERER = "renderer"
        const val ALTERNATE_SURFACE = "alternate_surface"
        const val SYSTEM_VULKAN = "zinkPreferSystemDriver"
        const val IGNORE_NOTCH = "ignoreNotch"
        const val RESOLUTION = "resolutionRatio"
        const val SUSTAINED_PERFORMANCE = "sustainedPerformance"
        const val FORCE_VSYNC = "force_vsync"
        const val USE_ANGLE = "use_angle"
        const val DISABLE_GESTURES = "disableGestures"
        const val DISABLE_DOUBLE_TAP = "disableDoubleTap"
        const val LONG_PRESS = "timeLongPressTrigger"
        const val BUTTON_SCALE = "buttonscale"
        const val BUTTON_TRANSPARENCY = "buttonTransparency"
        const val BUTTON_ALL_CAPS = "buttonAllCaps"
        const val MOUSE_SCALE = "mousescale"
        const val MOUSE_SPEED = "mousespeed"
        const val MOUSE_START = "mouse_start"
        const val ENABLE_GYRO = "enableGyro"
        const val GYRO_SENSITIVITY = "gyroSensitivity"
        const val GYRO_SAMPLE_RATE = "gyroSampleRate"
        const val GYRO_SMOOTHING = "gyroSmoothing"
        const val GYRO_INVERT_X = "gyroInvertX"
        const val GYRO_INVERT_Y = "gyroInvertY"
        const val DEADZONE = "gamepad_deadzone_scale"
        const val KEYBOARD_AUTOPAN = "keyboardAutoPanning"
        const val JAVA_ARGS = "javaArgs"
        const val ALLOCATION = "allocation"
        const val CHECK_GAME_FILES = "checkGameFiles"
        const val FAST_STARTUP = "fastStartupCheck"
        const val VERIFY_MANIFEST = "verifyManifest"
        const val SHOW_MEMORY_WARNING = "showMemoryWarning"
        const val SHADER_DUMP = "dump_shaders"
        const val BIG_CORE = "bigCoreAffinity"
        const val FREEDRENO_SYSMEM = "freedrenoSysmem"
        const val CURSEFORGE_KEY = "curseforge.key"

        const val DEFAULT_RENDERER = "opengles2"
    }

    /** Reads the persisted theme mode, migrating legacy dynamic selections. */
    fun themeMode(): ThemeMode {
        val stored = storage.getString(THEME_MODE, ThemeMode.SYSTEM_DEFAULT.name)
        if (stored == "DYNAMIC") return ThemeMode.SYSTEM_DEFAULT
        return runCatching { ThemeMode.valueOf(stored) }.getOrDefault(ThemeMode.SYSTEM_DEFAULT)
    }

    /** Observes the active theme without requiring an app restart. */
    fun themeModeFlow(): StateFlow<ThemeMode> = themeModeState.asStateFlow()

    /** Persists the chosen theme mode and notifies active UI immediately. */
    fun setThemeMode(mode: ThemeMode) {
        storage.put(THEME_MODE, mode.name)
        themeModeState.value = mode
    }
}

object Renderers {
    val IDS = listOf(
        "opengles2",
        "opengles3_ltw",
        "vulkan_zink",
        "freedreno_kgsl",
        "mesa_desktop",
        "mesa_desktop_ext",
        "vulkan_legacyzink",
    )

    val NAMES = listOf(
        "GL4ES (OpenGL ES 2) - 1.21.4 and lower",
        "LTW (OpenGL ES 3) - 1.17+ only",
        "Zink (Vulkan) - all versions",
        "Freedreno (KGSL) - all versions",
        "Mesa (DRM) - all versions",
        "Mesa (DRM, external) - all versions",
        "Legacy Zink (Vulkan) - all versions, low performance",
    )

    fun displayName(id: String): String {
        val index = IDS.indexOf(id)
        return if (index >= 0) NAMES[index] else NAMES.first()
    }
}
