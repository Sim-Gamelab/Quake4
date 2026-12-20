package com.simgamelab.quake4.selection

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class Quake4AnalyzerTest {

    private fun dir(name: String) = DirEntry(name, isDirectory = true)
    private fun file(name: String) = DirEntry(name, isDirectory = false)
    private val noChildren: (String) -> List<DirEntry> = { emptyList() }

    @Test
    fun findsBaseFolderWithPk4Files() {
        val root = listOf(dir("q4base"), file("Setup.exe"))
        val result = Quake4Analyzer.analyze(root) { name ->
            if (name == "q4base") listOf(file("a.pk4"), file("b.PK4"), file("readme.txt")) else emptyList()
        }
        assertEquals(ScanStatus.Valid, result.status)
        assertEquals("q4base", result.baseFolder)
        assertEquals(2, result.pk4Count)
    }

    @Test
    fun baseFolderMatchIsCaseInsensitiveAndKeepsRealName() {
        val result = Quake4Analyzer.analyze(listOf(dir("Q4Base"))) { listOf(file("x.pk4")) }
        assertEquals(ScanStatus.Valid, result.status)
        assertEquals("Q4Base", result.baseFolder)
    }

    @Test
    fun emptyBaseFolderIsReportedSeparately() {
        val result = Quake4Analyzer.analyze(listOf(dir("q4base"))) { listOf(file("notes.txt")) }
        assertEquals(ScanStatus.BaseFolderEmpty, result.status)
        assertEquals(0, result.pk4Count)
    }

    @Test
    fun acceptsWhenUserPickedTheBaseFolderItself() {
        val result = Quake4Analyzer.analyze(listOf(file("pak001.pk4"), file("pak002.pk4")), noChildren)
        assertEquals(ScanStatus.Valid, result.status)
        assertNull(result.baseFolder)
        assertEquals(2, result.pk4Count)
    }

    @Test
    fun reportsNoDataForUnrelatedFolder() {
        val result = Quake4Analyzer.analyze(listOf(dir("Photos"), file("notes.txt")), noChildren)
        assertEquals(ScanStatus.NoQuake4Data, result.status)
    }

    @Test
    fun emptyFolderHasNoData() {
        assertEquals(ScanStatus.NoQuake4Data, Quake4Analyzer.analyze(emptyList(), noChildren).status)
    }

    @Test
    fun pk4InsideOtherFolderDoesNotCount() {
        val result = Quake4Analyzer.analyze(listOf(dir("backup"))) { listOf(file("x.pk4")) }
        assertEquals(ScanStatus.NoQuake4Data, result.status)
    }

    @Test
    fun aDirectoryNamedLikeAPk4IsNotCounted() {
        val result = Quake4Analyzer.analyze(listOf(dir("q4base"))) { listOf(dir("fake.pk4")) }
        assertEquals(ScanStatus.BaseFolderEmpty, result.status)
    }

    @Test
    fun findsSetupAndExecutableFilesSortedByName() {
        val root = listOf(
            file("Setup.exe"), file("Quake4.exe"), file("readme.txt"), file("install.exe"),
            file("quake4-linux-1.4.2.x86.run"), file("data.msi"), dir("setup.exe"),
        )
        val result = Quake4Analyzer.analyze(root, noChildren)
        assertEquals(
            listOf(
                SetupFile("data.msi", SetupKind.Installer),
                SetupFile("install.exe", SetupKind.Installer),
                SetupFile("quake4-linux-1.4.2.x86.run", SetupKind.Installer),
                SetupFile("Quake4.exe", SetupKind.GameExecutable),
                SetupFile("Setup.exe", SetupKind.Installer),
            ),
            result.setupFiles,
        )
    }

    @Test
    fun classifyIgnoresUnrelatedFiles() {
        assertNull(Quake4Analyzer.classify("readme.txt"))
        assertNull(Quake4Analyzer.classify("pak001.pk4"))
        assertNull(Quake4Analyzer.classify("setup.exe.bak"))
        assertEquals(SetupKind.GameExecutable, Quake4Analyzer.classify("QUAKE4.EXE"))
    }

    @Test
    fun setupFilesAreReportedEvenWhenDataIsMissing() {
        val result = Quake4Analyzer.analyze(listOf(file("setup.exe")), noChildren)
        assertEquals(ScanStatus.NoQuake4Data, result.status)
        assertTrue(result.setupFiles.any { it.name == "setup.exe" })
    }
}
