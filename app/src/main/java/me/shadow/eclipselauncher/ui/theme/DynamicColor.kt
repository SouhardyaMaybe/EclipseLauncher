package me.shadow.eclipselauncher.ui.theme

import android.app.WallpaperColors
import android.app.WallpaperManager
import android.content.Context
import android.content.pm.ApplicationInfo
import android.os.Handler
import android.os.Looper
import android.util.Log
import androidx.compose.material3.ColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import me.shadow.eclipselauncher.data.ThemeMode

internal data class DynamicThemeInputs(
    val wallpaperScheme: ColorScheme?,
    val refreshVersion: Int,
)

internal data class SystemAccentSnapshot(val values: Map<String, Int>)

private val ACCENT_NAMES = listOf("accent1_500", "accent2_500", "accent3_500", "neutral1_500")

internal fun readSystemAccentSnapshot(context: Context): SystemAccentSnapshot {
    val values = ACCENT_NAMES.mapNotNull { name ->
        val id = context.resources.getIdentifier(name, "color", "android")
        if (id == 0) null else name to context.resources.getColor(id)
    }.toMap()
    return SystemAccentSnapshot(values)
}

/** Copyable logcat-only diagnostic; never creates user-facing debug UI. */
internal fun logSystemAccents(context: Context, reason: String) {
    if (context.applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE == 0) return
    val snapshot = readSystemAccentSnapshot(context)
    val values = ACCENT_NAMES.joinToString { name ->
        snapshot.values[name]?.let { "$name=#%08X".format(it) } ?: "$name=unavailable"
    }
    Log.i("DynamicColors", "$reason: $values")
}

@Composable
internal fun rememberDynamicThemeInputs(themeMode: ThemeMode): DynamicThemeInputs {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val wallpaperScheme = remember { mutableStateOf<ColorScheme?>(null) }
    val refreshVersion = remember { mutableIntStateOf(0) }
    val lastAccents = remember { mutableStateOf(readSystemAccentSnapshot(context)) }
    val lastPrimary = remember { mutableStateOf<Int?>(null) }
    var refreshWallpaper by remember { mutableStateOf<() -> Unit>({}) }

    DisposableEffect(themeMode) {
        var manager: WallpaperManager? = null
        var listener: WallpaperManager.OnColorsChangedListener? = null
        if (themeMode == ThemeMode.DYNAMIC && android.os.Build.VERSION.SDK_INT >= 27) {
            val currentManager = WallpaperManager.getInstance(context)
            manager = currentManager
            fun updateColors(colors: WallpaperColors?) {
                val primary = colors?.primaryColor?.toArgb()
                val nextAccents = readSystemAccentSnapshot(context)
                val wallpaperChanged = primary != null && primary != lastPrimary.value
                val accentsChanged = nextAccents != lastAccents.value
                wallpaperScheme.value = if (wallpaperChanged && !accentsChanged) {
                    schemeFromSeed(Color(primary), isSystemDarkMode(context))
                } else {
                    null
                }
                lastPrimary.value = primary
                lastAccents.value = nextAccents
                refreshVersion.intValue++
                logSystemAccents(context, "wallpaper-listener")
            }

            val currentListener = WallpaperManager.OnColorsChangedListener { colors, which ->
                if (which and WallpaperManager.FLAG_SYSTEM != 0) updateColors(colors)
            }
            listener = currentListener
            currentManager.addOnColorsChangedListener(currentListener, Handler(Looper.getMainLooper()))
            refreshWallpaper = {
                scope.launch(Dispatchers.IO) {
                    val colors = currentManager.getWallpaperColors(WallpaperManager.FLAG_SYSTEM)
                    withContext(Dispatchers.Main) {
                        lastPrimary.value = colors?.primaryColor?.toArgb()
                        lastAccents.value = readSystemAccentSnapshot(context)
                        refreshVersion.intValue++
                        logSystemAccents(context, "wallpaper-refresh")
                    }
                }
            }
            refreshWallpaper()
        }
        onDispose {
            listener?.let { manager?.removeOnColorsChangedListener(it) }
            refreshWallpaper = {}
            wallpaperScheme.value = null
        }
    }

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        refreshVersion.intValue++
        refreshWallpaper()
        logSystemAccents(context, "resume")
    }

    return DynamicThemeInputs(wallpaperScheme.value, refreshVersion.intValue)
}
