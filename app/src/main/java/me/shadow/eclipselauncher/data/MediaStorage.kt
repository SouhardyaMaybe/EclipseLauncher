/*
 * Copyright 2026 Shadow
 * SPDX-License-Identifier: Apache-2.0
 */
package me.shadow.eclipselauncher.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request

/** What kind of image is being imported, which decides validation. */
enum class ImportKind {
    /** A Minecraft skin: must be 64x64, or the legacy 64x32 layout. */
    SKIN,
    CAPE,
    INSTANCE_ICON,
}

/**
 * Owns the `media/` directory: skins, capes, instance icons and imported
 * modpack archives. File names are opaque tokens persisted in the stores.
 */
class MediaStorage(context: Context) {
    private val root = File(context.filesDir, "media").apply { mkdirs() }
    // Captured once: the constructor parameter is not visible to methods, and
    // the resolver is what the import paths need off the main thread.
    private val resolver = context.contentResolver

    fun file(name: String): File {
        require(name.isNotBlank() && name != "." && name != ".." && File(name).name == name) {
            "Invalid media file name"
        }
        return File(root, name)
    }

    /** The media root directory, for the content manager page. */
    fun rootDir(): File = root

    fun resolve(name: String?): File? =
        name?.let { file(it).takeIf(File::exists) }

    fun delete(name: String) {
        file(name).delete()
    }

    /** Copies an existing media file to a fresh unique name (for duplicates). */
    fun copyForNew(sourceName: String): String? {
        val source = file(sourceName)
        if (!source.exists()) return null
        val target = newId() + "_" + sourceName.substringAfterLast('_')
        return runCatching {
            source.copyTo(file(target), overwrite = true)
            target
        }.getOrNull()
    }

    /**
     * Copies the picked image into the store under [targetName].
     * Returns null when the image cannot be decoded or fails validation.
     */
    suspend fun importImage(targetName: String, uri: Uri, kind: ImportKind): String? =
        withContext(Dispatchers.IO) {
            val decoded = runCatching {
                resolver.openInputStream(uri)?.use { input ->
                    BitmapFactory.decodeStream(input)
                }
            }.getOrNull() ?: return@withContext null

            val valid = when (kind) {
                ImportKind.SKIN ->
                    decoded.width == 64 && (decoded.height == 64 || decoded.height == 32)
                ImportKind.CAPE ->
                    CapeTextureLayout.scaleFor(decoded.width, decoded.height) != null
                ImportKind.INSTANCE_ICON -> decoded.width in 1..2048 && decoded.height in 1..2048
            }
            if (!valid) {
                decoded.recycle()
                return@withContext null
            }

            val toWrite = if (kind == ImportKind.INSTANCE_ICON) {
                scaleDown(decoded, 256f)
            } else {
                decoded
            }

            runCatching {
                file(targetName).outputStream().use { out ->
                    toWrite.compress(Bitmap.CompressFormat.PNG, 100, out)
                }
                targetName
            }.onFailure { toWrite.recycle() }.getOrNull()
        }

    /** Imports a modpack archive from its content URI; returns its file name. */
    suspend fun importArchive(targetName: String, uri: Uri): String? =
        withContext(Dispatchers.IO) {
            runCatching {
                resolver.openInputStream(uri)?.use { input ->
                    file(targetName).outputStream().use(input::copyTo)
                    targetName
                }
            }.getOrNull()
        }

    /**
     * Downloads an image from a URL, validates it, and stores it in the media directory.
     * Uses the texture hash from the URL (textures.minecraft.net/texture/<hash>) as the
     * filename for content-addressed caching. Returns the stored file name, or null if
     * download/validation fails.
     */
    suspend fun importImageFromUrl(
        url: String,
        kind: ImportKind,
        fetch: (String) -> ByteArray? = { httpImageBytes(it) },
    ): String? =
        withContext(Dispatchers.IO) {
            // Extract texture hash for content-addressed caching.
            // URL format: https://textures.minecraft.net/texture/<hash>
            val textureHash = extractTextureHash(url)
            val cachedName = textureHash?.let { "${kind.name.lowercase()}_$it.png" }
            if (cachedName != null && file(cachedName).exists()) {
                return@withContext cachedName
            }

            val bytes = fetch(url) ?: return@withContext null
            val decoded = runCatching {
                BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
            }.getOrNull() ?: return@withContext null

            val valid = when (kind) {
                ImportKind.SKIN ->
                    decoded.width == 64 && (decoded.height == 64 || decoded.height == 32)
                ImportKind.CAPE ->
                    CapeTextureLayout.scaleFor(decoded.width, decoded.height) != null
                ImportKind.INSTANCE_ICON -> decoded.width in 1..2048 && decoded.height in 1..2048
            }
            if (!valid) {
                decoded.recycle()
                return@withContext null
            }

            val toWrite = if (kind == ImportKind.INSTANCE_ICON) {
                scaleDown(decoded, 256f)
            } else {
                decoded
            }

            val targetName = cachedName ?: newId() + "_${kind.name.lowercase()}.png"
            runCatching {
                file(targetName).outputStream().use { out ->
                    toWrite.compress(Bitmap.CompressFormat.PNG, 100, out)
                }
                targetName
            }.onFailure { toWrite.recycle() }.getOrNull()
        }

    /** Extracts the texture hash from a Minecraft texture URL. */
    private fun extractTextureHash(url: String): String? {
        val prefix = "textures.minecraft.net/texture/"
        val idx = url.indexOf(prefix)
        if (idx < 0) return null
        val start = idx + prefix.length
        val end = url.indexOf('/', start)
        val hashPart = if (end >= 0) url.substring(start, end) else url.substring(start)
        // Hash should be hex, 64 chars for SHA-256
        return if (hashPart.matches(Regex("^[a-f0-9]{32,}$"))) hashPart else null
    }

    private fun scaleDown(bitmap: Bitmap, maxDimension: Float): Bitmap {
        val largest = maxOf(bitmap.width, bitmap.height)
        if (largest <= maxDimension) return bitmap
        val factor = maxDimension / largest
        val scaled = Bitmap.createScaledBitmap(
            bitmap,
            (bitmap.width * factor).toInt().coerceAtLeast(1),
            (bitmap.height * factor).toInt().coerceAtLeast(1),
            true,
        )
        if (scaled !== bitmap) bitmap.recycle()
        return scaled
    }
}

/** Real HTTP GET for [MediaStorage.importImageFromUrl]; tests inject a fake. */
private fun httpImageBytes(url: String): ByteArray? {
    val client = OkHttpClient()
    val request = Request.Builder()
        .url(url)
        .header("User-Agent", LauncherEnvironment.userAgent)
        .build()
    client.newCall(request).execute().use { response ->
        if (!response.isSuccessful) return null
        return response.body.bytes()
    }
}
