package me.shadow.eclipselauncher.data

import org.junit.Assert.assertEquals
import org.junit.Test

class VersionRepositoryParsingTest {
    @Test
    fun optiFineParserReadsPreviewAndRegularBuilds() {
        val html = """
            preview_OptiFine_1.21_HD_U_K2_pre5.jar
            OptiFine_1.21_HD_U_J9.jar
        """.trimIndent()
        assertEquals(
            listOf("U_K2_pre5", "U_J9"),
            VersionRepository.parseOptiFineBuilds(html, "1.21"),
        )
    }

    @Test
    fun releaseTimestampUsesIsoOffsetAndRejectsGarbage() {
        assertEquals(1_577_934_245_000L, VersionRepository.parseReleaseTime("2020-01-02T03:04:05Z"))
        assertEquals(0L, VersionRepository.parseReleaseTime("not-a-date"))
    }
}
