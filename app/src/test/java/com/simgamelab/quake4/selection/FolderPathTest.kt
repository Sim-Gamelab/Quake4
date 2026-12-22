package com.simgamelab.quake4.selection

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class FolderPathTest {

    @Test
    fun primaryVolumeMapsToEmulatedStorage() {
        assertEquals("/storage/emulated/0/Games/Quake 4", FolderLabel.guessFilePath("primary:Games/Quake 4"))
    }

    @Test
    fun primaryRootMapsToStorageRoot() {
        assertEquals("/storage/emulated/0", FolderLabel.guessFilePath("primary:"))
    }

    @Test
    fun sdCardVolumeMapsToItsMountPoint() {
        assertEquals("/storage/1A2B-3C4D/Quake4", FolderLabel.guessFilePath("1A2B-3C4D:Quake4"))
        assertEquals("/storage/1a2b-3c4d/Quake4", FolderLabel.guessFilePath("1a2b-3c4d:Quake4"))
    }

    @Test
    fun trailingSlashIsIgnored() {
        assertEquals("/storage/emulated/0/Quake4", FolderLabel.guessFilePath("primary:Quake4/"))
    }

    @Test
    fun rawIdsKeepTheirAbsolutePath() {
        assertEquals("/storage/emulated/0/Download/Q4", FolderLabel.guessFilePath("raw:/storage/emulated/0/Download/Q4"))
        assertNull(FolderLabel.guessFilePath("raw:relative/path"))
    }

    @Test
    fun unknownProvidersGiveNoGuess() {
        assertNull(FolderLabel.guessFilePath("msf:1234"))
        assertNull(FolderLabel.guessFilePath("home:Documents"))
        assertNull(FolderLabel.guessFilePath("NoColonHere"))
        assertNull(FolderLabel.guessFilePath(":x"))
    }

    @Test
    fun parentSegmentsAreRejected() {
        assertNull(FolderLabel.guessFilePath("primary:Games/../Secret"))
        assertNull(FolderLabel.guessFilePath("raw:/storage/emulated/0/../x"))
    }

    @Test
    fun blankControlCharsAndNullGiveNoGuess() {
        assertNull(FolderLabel.guessFilePath(null))
        assertNull(FolderLabel.guessFilePath("  "))
        assertNull(FolderLabel.guessFilePath("primary:Qu\u0000ake"))
    }

    @Test
    fun engineDataPathIsThePickedFolderWhenItContainsQ4base() {
        assertEquals(
            "/storage/emulated/0/Games/Quake 4",
            FolderLabel.engineDataPath("primary:Games/Quake 4", pickedBaseFolderDirectly = false),
        )
    }

    @Test
    fun engineDataPathIsTheParentWhenQ4baseWasPickedDirectly() {
        assertEquals(
            "/storage/emulated/0/Games/Quake 4",
            FolderLabel.engineDataPath("primary:Games/Quake 4/q4base", pickedBaseFolderDirectly = true),
        )
    }

    @Test
    fun engineDataPathHandlesUnknownIds() {
        assertNull(FolderLabel.engineDataPath("msf:1", pickedBaseFolderDirectly = false))
        assertNull(FolderLabel.engineDataPath(null, pickedBaseFolderDirectly = true))
    }
}
