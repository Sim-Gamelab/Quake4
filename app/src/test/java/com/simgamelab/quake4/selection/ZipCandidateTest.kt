package com.simgamelab.quake4.selection

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ZipCandidateTest {

    private fun accepted(name: String?, mime: String?): String? =
        (ZipCandidate.check(name, mime) as? ZipCheck.Accepted)?.displayName

    @Test
    fun acceptsZipExtension() {
        assertEquals("quake4.zip", accepted("quake4.zip", "application/zip"))
    }

    @Test
    fun acceptsZipExtensionCaseInsensitively() {
        assertEquals("GAME.ZIP", accepted("GAME.ZIP", null))
    }

    @Test
    fun acceptsZipExtensionWhenProviderReportsOctetStream() {
        assertEquals("data.zip", accepted("data.zip", "application/octet-stream"))
    }

    @Test
    fun rejectsNonZipExtensionEvenWithZipMime() {
        // A name that clearly says it is something else is not trusted just because of the MIME type.
        assertTrue(ZipCandidate.check("notes.txt", "application/zip") is ZipCheck.Rejected)
    }

    @Test
    fun rejectsOtherFileTypes() {
        assertTrue(ZipCandidate.check("movie.mp4", "video/mp4") is ZipCheck.Rejected)
        assertTrue(ZipCandidate.check("archive.7z", "application/x-7z-compressed") is ZipCheck.Rejected)
        assertTrue(ZipCandidate.check("pak0.pk4", "application/octet-stream") is ZipCheck.Rejected)
    }

    @Test
    fun rejectsZipLikeSuffixInsideName() {
        assertTrue(ZipCandidate.check("data.zip.exe", null) is ZipCheck.Rejected)
    }

    @Test
    fun acceptsMissingNameOnlyWithZipMime() {
        assertEquals("Selected file", accepted(null, "application/zip"))
        assertEquals("Selected file", accepted("   ", "application/x-zip-compressed"))
        assertTrue(ZipCandidate.check(null, "application/octet-stream") is ZipCheck.Rejected)
        assertTrue(ZipCandidate.check(null, null) is ZipCheck.Rejected)
    }

    @Test
    fun stripsControlCharactersFromDisplayName() {
        assertEquals("evil.zip", accepted("ev\u0000il\n.zip", null))
    }

    @Test
    fun trimsWhitespace() {
        assertEquals("q4.zip", accepted("  q4.zip  ", null))
    }

    @Test
    fun truncatesVeryLongNamesButKeepsZipEnding() {
        val long = "a".repeat(500) + ".zip"
        val result = accepted(long, null)!!
        assertEquals(120, result.length)
        assertTrue(result.endsWith(".zip"))
        assertTrue(result.contains("…"))
    }

    @Test
    fun sanitizeReturnsNullForBlank() {
        assertNull(ZipCandidate.sanitizeName(null))
        assertNull(ZipCandidate.sanitizeName(""))
        assertNull(ZipCandidate.sanitizeName(" \t\n"))
    }
}
