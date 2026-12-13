package me.shadow.eclipselauncher.data

import me.shadow.eclipselauncher.BuildConfig
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LauncherEnvironmentTest {
    @Test
    fun publicBuildConfigReachesOneEnvironmentAdapter() {
        assertEquals(BuildConfig.ECLIPSE_USER_AGENT, LauncherEnvironment.userAgent)
        assertEquals(BuildConfig.ECLIPSE_NETWORK_TIMEOUT_MS, LauncherEnvironment.networkTimeoutMs)
        assertEquals("${BuildConfig.ECLIPSE_MODRINTH_API_ROOT}/search", LauncherEnvironment.modrinthSearchUrl)
        assertEquals(
            "ms-xal-${BuildConfig.ECLIPSE_MICROSOFT_CLIENT_ID}://auth/",
            LauncherEnvironment.microsoftCustomSchemeRedirect,
        )
        assertEquals(LauncherEnvironment.microsoftCustomSchemeRedirect, MicrosoftAuth.CUSTOM_SCHEME_REDIRECT)
    }

    @Test
    fun defaultsKeepTheExistingPublicServiceConfiguration() {
        assertEquals(15_000L, LauncherEnvironment.networkTimeoutMs)
        assertEquals("https://api.modrinth.com/v2/search", LauncherEnvironment.modrinthSearchUrl)
        assertEquals("00000000402b5328", LauncherEnvironment.microsoftClientId)
        assertTrue(LauncherEnvironment.mojangManifestUrl.startsWith("https://"))
    }
}
