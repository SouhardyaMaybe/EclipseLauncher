/*
 * Copyright 2026 Shadow
 * SPDX-License-Identifier: Apache-2.0
 *
 * Microsoft (Xbox Live) sign-in for Minecraft, using the OAuth client ID the
 * reference launcher registers with login.live.com. The chain is the standard
 * documented one: authorize -> live token -> Xbox Live -> XSTS -> Minecraft
 * services -> profile. Deliberately free of android.* imports so the JVM unit
 * tests can exercise it.
 */
package me.shadow.eclipselauncher.data

import io.ktor.client.request.header
import io.ktor.client.request.request
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.http.contentType
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.longOrNull
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonArray
import kotlinx.serialization.json.putJsonObject

enum class MsAuthStage {
    LIVE,
    XBOX,
    XSTS,
    PROFILE,
}

enum class MsAuthError {
    DENIED,
    NETWORK,
    NO_XBOX_PROFILE,
    REGION,
    ADULT_VERIFY,
    CHILD,
    NO_MINECRAFT,
    UNKNOWN,
}

class MsAuthException(val error: MsAuthError, message: String) : Exception(message)

/** Outcome of parsing the OAuth redirect URL. */
sealed interface RedirectResult {
    data class Success(val code: String) : RedirectResult
    data class Denied(val error: String) : RedirectResult
    data class Failure(val error: String, val description: String?) : RedirectResult
}

data class MsLoginResult(
    val refreshToken: String,
    val xuid: String,
    val username: String,
    val uuid: String,
    val expiresAtEpochSeconds: Long,
    val skinUrl: String? = null,
    val skinVariant: String? = null,
    val capeUrl: String? = null,
)

sealed interface ProfileFetchResult {
    data class Success(val profile: MinecraftProfile) : ProfileFetchResult
    data object Offline : ProfileFetchResult
    data object SignInRequired : ProfileFetchResult
    data object Failed : ProfileFetchResult
}

/** One entry of the profile's `skins` array. */
data class ProfileSkin(
    val id: String,
    val state: String,
    val url: String,
    val variant: String?,
)

/** One entry of the profile's `capes` array. */
data class ProfileCape(
    val id: String,
    val state: String,
    val url: String,
    val alias: String?,
)

/** Parsed Minecraft services profile (only the fields the launcher uses). */
data class MinecraftProfile(
    val name: String,
    val uuid: String,
    val skins: List<ProfileSkin> = emptyList(),
    val capes: List<ProfileCape> = emptyList(),
) {
    val activeSkin: ProfileSkin? get() = skins.firstOrNull { it.state == "ACTIVE" }
    val activeCape: ProfileCape? get() = capes.firstOrNull { it.state == "ACTIVE" }
}

/**
 * Pure profile parsing: picks the first ACTIVE skin/cape and normalizes
 * texture URLs to HTTPS. Missing arrays and non-object entries are ignored.
 */
fun parseMinecraftProfile(response: JsonObject): MinecraftProfile {
    val skins = (response["skins"] as? JsonArray).orEmpty().mapNotNull { element ->
        (element as? JsonObject)?.let { skin ->
            ProfileSkin(
                id = skin.strOrEmpty("id"),
                state = skin.strOrEmpty("state"),
                url = normalizeTextureUrl(skin.strOrEmpty("url")),
                variant = (skin["variant"] as? JsonPrimitive)?.content?.takeIf { it.isNotBlank() },
            )
        }
    }
    val capes = (response["capes"] as? JsonArray).orEmpty().mapNotNull { element ->
        (element as? JsonObject)?.let { cape ->
            ProfileCape(
                id = cape.strOrEmpty("id"),
                state = cape.strOrEmpty("state"),
                url = normalizeTextureUrl(cape.strOrEmpty("url")),
                alias = (cape["alias"] as? JsonPrimitive)?.content?.takeIf { it.isNotBlank() },
            )
        }
    }
    return MinecraftProfile(
        name = response.requiredString("name"),
        uuid = response.requiredString("id"),
        skins = skins,
        capes = capes,
    )
}

/** Normalizes texture URLs to use HTTPS. */
fun normalizeTextureUrl(url: String): String =
    if (url.startsWith("http://")) "https://" + url.substring(7) else url

private fun JsonObject.strOrEmpty(key: String): String =
    (get(key) as? JsonPrimitive)?.content ?: ""

private fun JsonObject.requiredString(key: String): String =
    (get(key) as? JsonPrimitive)?.content
        ?: throw MsAuthException(MsAuthError.UNKNOWN, "Missing field '$key'")

fun interface ProfileFetcher {
    suspend fun fetchProfileResult(refreshToken: String): ProfileFetchResult
}

@Singleton
class MicrosoftAuth @Inject constructor(
    private val network: NetworkClient,
) : ProfileFetcher {
    private val json = network.json

    /** The authorize URL opened in the sign-in WebView. */
    fun authorizeUrl(): String = buildString {
        append(AUTHORIZE_URL)
        append("?client_id=").append(CLIENT_ID)
        append("&response_type=code")
        append("&scope=").append(java.net.URLEncoder.encode(SCOPE, "UTF-8"))
        append("&redirect_url=").append(java.net.URLEncoder.encode(REDIRECT_URL, "UTF-8"))
    }

    /** Classifies a URL the WebView lands on; null when it is not our redirect. */
    fun parseRedirect(url: String): RedirectResult? {
        val isDesktopRedirect = url.startsWith(REDIRECT_URL)
        val isCustomSchemeRedirect = url.startsWith(CUSTOM_SCHEME_REDIRECT)
        if (!isDesktopRedirect && !isCustomSchemeRedirect) return null

        // Both redirect types have the code/error in the query string after '?'
        val queryStart = url.indexOf('?')
        val fragmentStart = url.indexOf('#')
        val queryEnd = if (fragmentStart >= 0) fragmentStart else url.length
        val query = if (queryStart >= 0) url.substring(queryStart + 1, queryEnd) else ""

        val params = query.split('&').mapNotNull { part ->
            val idx = part.indexOf('=')
            if (idx <= 0) null
            else part.take(idx) to java.net.URLDecoder.decode(part.substring(idx + 1), "UTF-8")
        }.toMap()

        val error = params["error"]
        return when {
            params["code"] != null -> RedirectResult.Success(params.getValue("code"))
            error == "access_denied" -> RedirectResult.Denied(error)
            else -> RedirectResult.Failure(error ?: "unknown", params["error_description"])
        }
    }

    /** Runs the whole chain for an authorization code. */
    suspend fun login(
        code: String,
        onStage: (MsAuthStage) -> Unit = {},
    ): MsLoginResult = withContext(Dispatchers.IO) {
        onStage(MsAuthStage.LIVE)
        val live = exchangeCode(code)

        onStage(MsAuthStage.XBOX)
        val xblToken = xblAuthenticate(live.accessToken)

        onStage(MsAuthStage.XSTS)
        val (xuid, xstsToken) = xstsAuthorize(xblToken)

        onStage(MsAuthStage.PROFILE)
        val minecraft = minecraftLogin(xstsToken, xuid)
        val profile = minecraftProfile(minecraft.accessToken)

        MsLoginResult(
            refreshToken = live.refreshToken,
            xuid = xuid,
            username = profile.name,
            uuid = profile.uuid,
            expiresAtEpochSeconds = nowEpochSeconds() + minecraft.expiresIn,
            skinUrl = profile.activeSkin?.url,
            skinVariant = profile.activeSkin?.variant,
            capeUrl = profile.activeCape?.url,
        )
    }

    /** Exchanges a refresh token for a fresh access token (for future use). */
    suspend fun refreshAccessToken(refreshToken: String): String? =
        withContext(Dispatchers.IO) {
            try {
                requestAccessToken(refreshToken)
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: MsAuthException) {
                null
            }
        }

    /** Fetches a profile while preserving the failure the UI actually needs. */
    override suspend fun fetchProfileResult(refreshToken: String): ProfileFetchResult =
        withContext(Dispatchers.IO) {
            try {
                ProfileFetchResult.Success(minecraftProfile(requestAccessToken(refreshToken)))
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (error: MsAuthException) {
                when (error.error) {
                    MsAuthError.NETWORK -> ProfileFetchResult.Offline
                    MsAuthError.DENIED -> ProfileFetchResult.SignInRequired
                    else -> ProfileFetchResult.Failed
                }
            }
        }

    /**
     * Fetches the Minecraft profile using a refresh token. Refreshes the access
     * token first, then calls the profile endpoint. Returns the parsed profile
     * with active skin/cape URLs and variant, or null on failure.
     */
    suspend fun fetchProfile(refreshToken: String): MinecraftProfile? =
        when (val result = fetchProfileResult(refreshToken)) {
            is ProfileFetchResult.Success -> result.profile
            else -> null
        }

    // ------------------------------------------------------------------ steps

    private data class LiveToken(val accessToken: String, val refreshToken: String)

    private data class MinecraftToken(val accessToken: String, val expiresIn: Long)

    private suspend fun exchangeCode(code: String): LiveToken {
        val response = postForm(
            TOKEN_URL,
            tokenFields("authorization_code") + ("code" to code),
        )
        return LiveToken(
            accessToken = response.str("access_token"),
            refreshToken = response.str("refresh_token"),
        )
    }

    private suspend fun requestAccessToken(refreshToken: String): String {
        val fields = tokenFields("refresh_token") + ("refresh_token" to refreshToken)
        return postForm(TOKEN_URL, fields).str("access_token")
    }

    private fun tokenFields(grantType: String): Map<String, String> = mapOf(
        "client_id" to CLIENT_ID,
        "grant_type" to grantType,
        "redirect_url" to REDIRECT_URL,
        "scope" to SCOPE,
    )

    private suspend fun xblAuthenticate(accessToken: String): String {
        val body = buildJsonObject {
            putJsonObject("Properties") {
                put("AuthMethod", "RPS")
                put("SiteName", "user.auth.xboxlive.com")
                put("RpsTicket", accessToken)
            }
            put("RelyingParty", "http://auth.xboxlive.com")
            put("TokenType", "JWT")
        }
        return postJson(XBL_URL, body.toString()).str("Token")
    }

    private suspend fun xstsAuthorize(xblToken: String): Pair<String, String> {
        val body = buildJsonObject {
            putJsonObject("Properties") {
                put("SandboxId", "RETAIL")
                putJsonArray("UserTokens") { add(JsonPrimitive(xblToken)) }
            }
            put("RelyingParty", "rp://api.minecraftservices.com/")
            put("TokenType", "JWT")
        }
        val (code, text) = request(XSTS_URL, body.toString(), "application/json")
        if (code !in 200..299) {
            val parsed = runCatching { json.parseToJsonElement(text) as? JsonObject }.getOrNull()
            val xerr = (parsed?.get("XErr") as? JsonPrimitive)?.longOrNull
            throw MsAuthException(
                xerr.toAuthError(),
                "XSTS authorization failed (XErr=$xerr, http=$code)",
            )
        }
        val response = runCatching { json.parseToJsonElement(text) as JsonObject }.getOrNull()
            ?: throw MsAuthException(MsAuthError.UNKNOWN, "Malformed XSTS response")
        val displayClaims = response["DisplayClaims"] as? JsonObject
        val xuiArray = displayClaims?.get("xui") as? JsonArray
        val firstClaim = xuiArray?.firstOrNull() as? JsonObject
        val xuid = (firstClaim?.get("uhs") as? JsonPrimitive)?.content
            ?: throw MsAuthException(MsAuthError.UNKNOWN, "XSTS response had no user hash")
        return xuid to response.str("Token")
    }

    private suspend fun minecraftLogin(xstsToken: String, xuid: String): MinecraftToken {
        val body = buildJsonObject {
            put("identityToken", "XBL3.0 x=$xuid;$xstsToken")
        }
        val response = postJson(MC_LOGIN_URL, body.toString())
        return MinecraftToken(
            accessToken = response.str("access_token"),
            expiresIn = response.long("expires_in") ?: 86_400L,
        )
    }

    private suspend fun minecraftProfile(accessToken: String): MinecraftProfile {
        val (code, text) = request(MC_PROFILE_URL, null, null, accessToken)
        if (code == 404) {
            throw MsAuthException(
                MsAuthError.NO_MINECRAFT,
                "No Minecraft profile on this account",
            )
        }
        if (code !in 200..299) {
            throw MsAuthException(MsAuthError.UNKNOWN, "Profile fetch failed (http=$code)")
        }
        val response = runCatching { json.parseToJsonElement(text) as? JsonObject }.getOrNull()
            ?: throw MsAuthException(MsAuthError.UNKNOWN, "Malformed profile response")
        return parseMinecraftProfile(response)
    }

    private fun Long?.toAuthError(): MsAuthError = when (this) {
        2148916233L -> MsAuthError.NO_XBOX_PROFILE
        2148916235L -> MsAuthError.REGION
        2148916236L, 2148916237L -> MsAuthError.ADULT_VERIFY
        2148916238L -> MsAuthError.CHILD
        else -> MsAuthError.UNKNOWN
    }

    private fun nowEpochSeconds(): Long = System.currentTimeMillis() / 1000

    // ------------------------------------------------------------------ http

    private suspend fun postForm(url: String, fields: Map<String, String>): JsonObject {
        val body = fields.entries.joinToString("&") { (k, v) ->
            java.net.URLEncoder.encode(k, "UTF-8") + "=" + java.net.URLEncoder.encode(v, "UTF-8")
        }
        val (code, text) = request(url, body, "application/x-www-form-urlencoded")
        if (code !in 200..299) {
            val denied = text.contains("\"error\":\"invalid_grant\"") ||
                text.contains("\"error\":\"interaction_required\"")
            if (denied) throw MsAuthException(MsAuthError.DENIED, "Token exchange rejected")
            throw MsAuthException(MsAuthError.UNKNOWN, "Token exchange failed (http=$code)")
        }
        return parseObject(text, url)
    }

    private suspend fun postJson(url: String, body: String): JsonObject {
        val (code, text) = request(url, body, "application/json")
        if (code !in 200..299) {
            throw MsAuthException(MsAuthError.UNKNOWN, "Request failed (http=$code): $text")
        }
        return parseObject(text, url)
    }

    private suspend fun request(
        url: String,
        body: String?,
        bodyContentType: String?,
        bearer: String? = null,
    ): Pair<Int, String> {
        try {
            val response = network.http.request(url) {
                method = if (body != null) HttpMethod.Post else HttpMethod.Get
                header(HttpHeaders.Accept, "application/json")
                bodyContentType?.let { contentType(ContentType.parse(it)) }
                bearer?.let { header(HttpHeaders.Authorization, "Bearer $it") }
                if (body != null) setBody(body)
            }
            return response.status.value to response.bodyAsText()
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (auth: MsAuthException) {
            throw auth
        } catch (error: IOException) {
            throw MsAuthException(MsAuthError.NETWORK, error.message ?: "Network error")
        }
    }

    private fun parseObject(text: String, url: String): JsonObject =
        runCatching { json.parseToJsonElement(text) as? JsonObject }.getOrNull()
            ?: throw MsAuthException(MsAuthError.UNKNOWN, "Malformed response from $url")

    private fun JsonObject.str(key: String): String =
        (get(key) as? JsonPrimitive)?.content
            ?: throw MsAuthException(MsAuthError.UNKNOWN, "Missing field '$key'")

    private fun JsonObject.long(key: String): Long? =
        (get(key) as? JsonPrimitive)?.jsonPrimitive?.longOrNull

    companion object {
        val CLIENT_ID = LauncherEnvironment.microsoftClientId
        val REDIRECT_URL = LauncherEnvironment.microsoftRedirectUrl
        val SCOPE = LauncherEnvironment.microsoftScope

        /** Custom scheme used by Microsoft for this client ID: ms-xal-{CLIENT_ID}://auth/ */
        val CUSTOM_SCHEME_REDIRECT = LauncherEnvironment.microsoftCustomSchemeRedirect

        private val AUTHORIZE_URL = LauncherEnvironment.microsoftAuthorizeUrl
        private val TOKEN_URL = LauncherEnvironment.microsoftTokenUrl
        private val XBL_URL = LauncherEnvironment.xboxAuthUrl
        private val XSTS_URL = LauncherEnvironment.xboxXstsUrl
        private val MC_LOGIN_URL = LauncherEnvironment.minecraftLoginUrl
        private val MC_PROFILE_URL = LauncherEnvironment.minecraftProfileUrl
    }
}
