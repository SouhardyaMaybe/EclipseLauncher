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
import me.shadow.eclipselauncher.data.MetaResult
import me.shadow.eclipselauncher.data.VersionCatalog

/** Owns cached/fresh Minecraft versions; the screen only chooses filters. */
@Stable
class VersionListState internal constructor(
    private val catalog: VersionCatalog,
) {
    var allVersions by mutableStateOf(catalog.getCachedVersions())
        private set
    var loading by mutableStateOf(allVersions.isEmpty())
        private set
    var error by mutableStateOf<String?>(null)
        private set

    suspend fun refresh() {
        loading = allVersions.isEmpty()
        try {
            when (val result = catalog.minecraftVersions()) {
                is MetaResult.Success -> allVersions = result.value
                is MetaResult.Error -> if (allVersions.isEmpty()) error = result.message
            }
        } finally {
            loading = false
        }
    }
}

@Composable
internal fun rememberVersionListState(catalog: VersionCatalog): VersionListState =
    remember(catalog) { VersionListState(catalog) }
