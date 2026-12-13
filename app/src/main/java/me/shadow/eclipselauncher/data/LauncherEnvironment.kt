/*
 * Copyright 2026 Shadow
 * SPDX-License-Identifier: Apache-2.0
 */
package me.shadow.eclipselauncher.data

import me.shadow.eclipselauncher.BuildConfig

/** Build-time public configuration. Tokens and passwords are still not invited. */
internal object LauncherEnvironment {
    val userAgent = BuildConfig.ECLIPSE_USER_AGENT
    val networkTimeoutMs = BuildConfig.ECLIPSE_NETWORK_TIMEOUT_MS

    val modrinthApiRoot = BuildConfig.ECLIPSE_MODRINTH_API_ROOT.trimEnd('/')
    val modrinthProjectRoot = BuildConfig.ECLIPSE_MODRINTH_PROJECT_ROOT.trimEnd('/')
    val modrinthSearchUrl = "$modrinthApiRoot/search"
    val modrinthProjectApiUrl = "$modrinthApiRoot/project"
    val modrinthVersionApiUrl = "$modrinthApiRoot/version"

    val microsoftClientId = BuildConfig.ECLIPSE_MICROSOFT_CLIENT_ID
    val microsoftRedirectUrl = BuildConfig.ECLIPSE_MICROSOFT_REDIRECT_URL
    val microsoftScope = BuildConfig.ECLIPSE_MICROSOFT_SCOPE
    val microsoftAuthorizeUrl = BuildConfig.ECLIPSE_MICROSOFT_AUTHORIZE_URL
    val microsoftTokenUrl = BuildConfig.ECLIPSE_MICROSOFT_TOKEN_URL
    val xboxAuthUrl = BuildConfig.ECLIPSE_XBOX_AUTH_URL
    val xboxXstsUrl = BuildConfig.ECLIPSE_XBOX_XSTS_URL
    val minecraftLoginUrl = BuildConfig.ECLIPSE_MINECRAFT_LOGIN_URL
    val minecraftProfileUrl = BuildConfig.ECLIPSE_MINECRAFT_PROFILE_URL
    val microsoftCustomSchemeRedirect: String
        get() = "ms-xal-$microsoftClientId://auth/"

    val mojangManifestUrl = BuildConfig.ECLIPSE_MOJANG_MANIFEST_URL
    val fabricLoaderUrl = BuildConfig.ECLIPSE_FABRIC_LOADER_URL
    val fabricIntermediaryUrl = BuildConfig.ECLIPSE_FABRIC_INTERMEDIARY_URL
    val quiltLoaderUrl = BuildConfig.ECLIPSE_QUILT_LOADER_URL
    val quiltGameUrl = BuildConfig.ECLIPSE_QUILT_GAME_URL
    val forgeMetadataUrl = BuildConfig.ECLIPSE_FORGE_METADATA_URL
    val neoforgeMetadataUrl = BuildConfig.ECLIPSE_NEOFORGE_METADATA_URL
    val optifineDownloadsUrl = BuildConfig.ECLIPSE_OPTIFINE_DOWNLOADS_URL
}
