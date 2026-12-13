/*
 * Copyright 2026 Shadow
 * SPDX-License-Identifier: Apache-2.0
 */
package me.shadow.eclipselauncher.ui.state

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import kotlinx.coroutines.CancellationException
import me.shadow.eclipselauncher.data.LoaderCatalog
import me.shadow.eclipselauncher.data.LoaderKind
import me.shadow.eclipselauncher.data.LoaderPickerData

/** Loader choices and async availability for one Minecraft version. */
@Stable
class LoaderPickerState internal constructor(
    private val catalog: LoaderCatalog,
) {
    var data by mutableStateOf<LoaderPickerData?>(null)
        private set
    var failed by mutableStateOf(false)
        private set
    var selected by mutableStateOf(LoaderKind.VANILLA)
        private set
    var loaderVersions by mutableStateOf(LoaderKind.entries.associateWith { "" })
        private set
    var expanded by mutableStateOf<LoaderKind?>(null)
        private set

    val selectedLoaderVersion: String
        get() = loaderVersions[selected].orEmpty()

    suspend fun load(mcVersion: String) {
        data = null
        failed = false
        try {
            data = catalog.loaderPickerData(mcVersion)
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            failed = true
        }
    }

    fun toggle(loader: LoaderKind) {
        val opens = loader.hasVersionList()
        when {
            expanded == loader -> expanded = null
            selected == loader -> expanded = if (opens) loader else null
            else -> {
                selected = loader
                expanded = if (opens) loader else null
            }
        }
    }

    fun pickVersion(loader: LoaderKind, version: String) {
        loaderVersions = loaderVersions + (loader to version)
    }
}

internal fun LoaderKind.hasVersionList(): Boolean = when (this) {
    LoaderKind.FABRIC,
    LoaderKind.QUILT,
    LoaderKind.FORGE,
    LoaderKind.NEOFORGE,
    LoaderKind.OPTIFINE,
    -> true
    else -> false
}

@Composable
internal fun rememberLoaderPickerState(catalog: LoaderCatalog): LoaderPickerState =
    remember(catalog) { LoaderPickerState(catalog) }
