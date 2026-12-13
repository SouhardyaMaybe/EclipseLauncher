/*
 * Copyright 2026 Shadow
 * SPDX-License-Identifier: Apache-2.0
 *
 * Modrinth mod-market client: a thin wrapper over the public v2 search API
 * (`/v2/search` with a project_type facet). Results are parsed with the
 * shared Ktor JSON pipeline and only the fields the list needs are kept.
 */
package me.shadow.eclipselauncher.data

import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.statement.bodyAsChannel
import io.ktor.http.HttpHeaders
import io.ktor.http.isSuccess
import io.ktor.utils.io.readAvailable
import java.io.File
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.SerializationException

@Serializable
data class ModrinthHit(
    val project_id: String = "",
    val slug: String = "",
    val title: String = "",
    val author: String = "",
    val description: String = "",
    val downloads: Long = 0,
    val icon_url: String = "",
    val categories: List<String> = emptyList(),
    val versions: List<String> = emptyList(),
)

@Serializable
data class ModrinthSearchResult(
    val hits: List<ModrinthHit>,
    val totalHits: Int,
    val offset: Int,
    val limit: Int,
    val totalPages: Int,
    val pageNumber: Int,
    val isLastPage: Boolean,
    /** True when the request failed at the network/transport layer. */
    val failed: Boolean = false,
)

/** Internal response from Modrinth search API. */
@Serializable
private data class ModrinthSearchResponse(
    val hits: List<ModrinthHit> = emptyList(),
    val total_hits: Int = 0,
    val offset: Int = 0,
    val limit: Int = 0,
) {
    fun toResult(limit: Int, offset: Int): ModrinthSearchResult {
        val totalPages = (total_hits + limit - 1) / limit
        val pageNumber = offset / limit + 1
        val isLastPage = (offset + limit) >= total_hits
        return ModrinthSearchResult(
            hits = hits,
            totalHits = total_hits,
            offset = offset,
            limit = limit,
            totalPages = totalPages,
            pageNumber = pageNumber,
            isLastPage = isLastPage,
        )
    }
}

/** One downloadable file attached to a Modrinth project version. */
@Serializable
data class ModrinthVersionFile(
    val url: String = "",
    val filename: String = "",
    val primary: Boolean = false,
    val size: Long = 0,
    val file_type: String? = null,
)

/** A version's declared dependency (required, optional, incompatible or embedded). */
@Serializable
data class ModrinthDependency(
    val version_id: String? = null,
    val project_id: String? = null,
    val file_name: String? = null,
    val dependency_type: String = "required",
)

/** One published project version (mod, resource pack, shader, world...). */
@Serializable
data class ModrinthVersion(
    val id: String = "",
    val project_id: String = "",
    val name: String = "",
    val version_number: String = "",
    val game_versions: List<String> = emptyList(),
    val loaders: List<String> = emptyList(),
    val downloads: Long = 0,
    val date_published: String = "",
    val version_type: String = "release",
    val files: List<ModrinthVersionFile> = emptyList(),
    val dependencies: List<ModrinthDependency> = emptyList(),
)

/** The subset of a Modrinth project the install sheet needs. */
@Serializable
data class ModrinthProject(
    val id: String = "",
    val slug: String = "",
    val title: String = "",
    val description: String = "",
    val icon_url: String = "",
    val project_type: String = "",
)

/** Version list result; [failed] distinguishes transport errors from an empty list. */
data class ModrinthVersionsResult(
    val versions: List<ModrinthVersion> = emptyList(),
    val failed: Boolean = false,
)

/** Interface for Modrinth API client to allow test fakes. */
interface ModrinthApi {
    suspend fun searchMods(
        query: String,
        limit: Int,
        offset: Int,
        projectType: String,
        loader: String?,
        gameVersion: String?,
    ): ModrinthSearchResult

    suspend fun projectVersions(projectId: String): ModrinthVersionsResult

    suspend fun versionById(versionId: String): ModrinthVersion?

    suspend fun projectById(projectId: String): ModrinthProject?

    suspend fun downloadTo(
        url: String,
        target: File,
        onProgress: (Float) -> Unit,
    ): Boolean

    fun projectUrl(hit: ModrinthHit): String
}

@Singleton
class ModrinthClient @Inject constructor(
    private val network: NetworkClient,
) : ModrinthApi {
    /**
     * Searches Modrinth projects; empty query returns the most relevant list.
     * [projectType] restricts the facet — "mod" for the market, "modpack" for
     * the pack browser. [loader] filters the `categories` facet (mods only)
     * and [gameVersion] filters the `versions` facet. Modrinth is the only
     * provider available without a key.
     */
    override suspend fun searchMods(
        query: String,
        limit: Int,
        offset: Int,
        projectType: String,
        loader: String?,
        gameVersion: String?,
    ): ModrinthSearchResult = withContext(Dispatchers.IO) {
        try {
            val facetGroups = buildList {
                add("project_type:$projectType")
                if (!loader.isNullOrBlank()) add("categories:$loader")
                if (!gameVersion.isNullOrBlank()) add("versions:$gameVersion")
            }
            val facets = facetGroups.joinToString(prefix = "[", postfix = "]") {
                "[\"$it\"]"
            }
            val parsed: ModrinthSearchResponse = network.http.get(SEARCH_URL) {
                parameter("query", query.trim())
                parameter("limit", limit)
                parameter("offset", offset)
                parameter("facets", facets)
            }.body()
            parsed.toResult(limit, offset)
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: IOException) {
            ModrinthSearchResult(
                hits = emptyList(),
                totalHits = 0,
                offset = 0,
                limit = limit,
                totalPages = 0,
                pageNumber = 1,
                isLastPage = true,
                failed = true,
            )
        } catch (_: SerializationException) {
            ModrinthSearchResult(
                hits = emptyList(),
                totalHits = 0,
                offset = 0,
                limit = limit,
                totalPages = 0,
                pageNumber = 1,
                isLastPage = true,
                failed = true,
            )
        }
    }

    /**
     * Lists every published version of one project, newest first. Changelogs
     * are excluded because the install sheet only needs version metadata.
     */
    override suspend fun projectVersions(projectId: String): ModrinthVersionsResult =
        withContext(Dispatchers.IO) {
            try {
                val versions: List<ModrinthVersion> = network.http
                    .get("$PROJECT_URL/$projectId/version") {
                        parameter("include_changelog", false)
                    }
                    .body()
                ModrinthVersionsResult(versions = versions)
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: IOException) {
                ModrinthVersionsResult(failed = true)
            } catch (_: SerializationException) {
                ModrinthVersionsResult(failed = true)
            }
        }

    /**
     * Fetches one version by id; returns null for a transport error so the
     * dependency prompt can still show the project.
     */
    override suspend fun versionById(versionId: String): ModrinthVersion? = withContext(Dispatchers.IO) {
        try {
            network.http.get("$VERSION_URL/$versionId").body()
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: IOException) {
            null
        } catch (_: SerializationException) {
            null
        }
    }

    /** Fetches one project's display metadata; null on any failure. */
    override suspend fun projectById(projectId: String): ModrinthProject? = withContext(Dispatchers.IO) {
        try {
            network.http.get("$PROJECT_URL/$projectId").body()
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: IOException) {
            null
        } catch (_: SerializationException) {
            null
        }
    }

    /**
     * Streams [url] into [target]. [onProgress] receives 0f..1f when the
     * server provides a Content-Length, and 1f on completion. Returns false
     * for a non-2xx response or any transport/file error; the caller owns
     * cleanup of a partial file.
     */
    override suspend fun downloadTo(
        url: String,
        target: File,
        onProgress: (Float) -> Unit,
    ): Boolean = withContext(Dispatchers.IO) {
        try {
            val response = network.http.get(url)
            if (!response.status.isSuccess()) return@withContext false
            val total = response.headers[HttpHeaders.ContentLength]?.toLongOrNull() ?: -1L
            val channel = response.bodyAsChannel()
            val buffer = ByteArray(DOWNLOAD_BUFFER)
            var written = 0L
            target.outputStream().use { output ->
                while (true) {
                    val read = channel.readAvailable(buffer, 0, buffer.size)
                    if (read < 0) break
                    if (read == 0) continue
                    output.write(buffer, 0, read)
                    written += read
                    if (total > 0) {
                        onProgress((written.toFloat() / total).coerceIn(0f, 1f))
                    }
                }
            }
            onProgress(1f)
            true
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: IOException) {
            false
        }
    }

    /** Canonical project page URL for a hit, used by the "open" action. */
    override fun projectUrl(hit: ModrinthHit): String =
        LauncherEnvironment.modrinthProjectRoot + "/" + hit.slug.ifEmpty { hit.project_id }

    private companion object {
        val SEARCH_URL = LauncherEnvironment.modrinthSearchUrl
        val PROJECT_URL = LauncherEnvironment.modrinthProjectApiUrl
        val VERSION_URL = LauncherEnvironment.modrinthVersionApiUrl
        const val DOWNLOAD_BUFFER = 64 * 1024
    }
}