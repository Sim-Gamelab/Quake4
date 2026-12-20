package com.simgamelab.quake4.selection

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class FolderLabelTest {

    @Test
    fun sanitizeReturnsNullForBlank() {
        assertNull(FolderLabel.sanitize(null))
        assertNull(FolderLabel.sanitize(""))
        assertNull(FolderLabel.sanitize(" \t\n"))
    }

    @Test
    fun sanitizeStripsControlCharactersAndTrims() {
        assertEquals("Quake4", FolderLabel.sanitize("  Qu\u0000ake\n4  "))
    }

    @Test
    fun sanitizeTruncatesVeryLongNames() {
        val result = FolderLabel.sanitize("a".repeat(500))!!
        assertEquals(120, result.length)
        assertTrue(result.endsWith("…"))
    }

    @Test
    fun treeIdUsesLastPathSegment() {
        assertEquals("Quake4", FolderLabel.fromTreeDocumentId("primary:Games/Quake4"))
        assertEquals("Quake4", FolderLabel.fromTreeDocumentId("1A2B-3C4D:Quake4"))
    }

    @Test
    fun treeIdIgnoresTrailingSlash() {
        assertEquals("Quake4", FolderLabel.fromTreeDocumentId("primary:Games/Quake4/"))
    }

    @Test
    fun treeIdForVolumeRootHasNoName() {
        assertNull(FolderLabel.fromTreeDocumentId("primary:"))
        assertNull(FolderLabel.fromTreeDocumentId(""))
        assertNull(FolderLabel.fromTreeDocumentId(null))
    }

    @Test
    fun treeIdWithoutColonStillWorks() {
        assertEquals("Quake4", FolderLabel.fromTreeDocumentId("Games/Quake4"))
    }

    @Test
    fun resolvePrefersProviderName() {
        assertEquals("My Quake", FolderLabel.resolve("My Quake", "primary:Games/Quake4"))
    }

    @Test
    fun resolveFallsBackToTreeIdThenGenericName() {
        assertEquals("Quake4", FolderLabel.resolve(null, "primary:Games/Quake4"))
        assertEquals("Quake4", FolderLabel.resolve("   ", "primary:Games/Quake4"))
        assertEquals(FolderLabel.FALLBACK_NAME, FolderLabel.resolve(null, "primary:"))
        assertEquals(FolderLabel.FALLBACK_NAME, FolderLabel.resolve(null, null))
    }
}
