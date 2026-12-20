package com.simgamelab.quake4.selection

/** One entry in a directory listing. Pure data so the analysis can be unit-tested on the JVM. */
data class DirEntry(val name: String, val isDirectory: Boolean)

enum class SetupKind { Installer, GameExecutable }

data class SetupFile(val name: String, val kind: SetupKind)

enum class ScanStatus {
    /** A base folder with at least one .pk4 archive was found. */
    Valid,

    /** A q4base folder exists but holds no .pk4 archives. */
    BaseFolderEmpty,

    /** No q4base folder (and no .pk4 files directly in the chosen folder). */
    NoQuake4Data,

    /** The folder could not be listed (permission or provider error). */
    Unreadable,
}

data class ScanResult(
    val status: ScanStatus,
    /** Name of the base folder as found (e.g. "q4base"), or null if the chosen folder itself is the base. */
    val baseFolder: String? = null,
    val pk4Count: Int = 0,
    val setupFiles: List<SetupFile> = emptyList(),
)

/** UI-facing scan state. */
sealed interface ScanUi {
    data object Idle : ScanUi
    data object Scanning : ScanUi
    data class Done(val result: ScanResult) : ScanUi
}

/**
 * Read-only analysis of a chosen folder: is there Quake 4 data, and are there installer/executable
 * files next to it? Only file names are inspected; no file is opened, run or copied.
 *
 * Verified so far: Quake 4's base folder is named "q4base". The exact list of .pk4 archives in a
 * retail install has NOT been verified, so this only requires that at least one .pk4 exists.
 */
object Quake4Analyzer {

    const val BASE_FOLDER = "q4base"

    private val INSTALLER_NAMES = setOf("setup.exe", "install.exe", "autorun.exe")
    private val GAME_EXECUTABLE_NAMES = setOf("quake4.exe", "quake4")

    /**
     * @param root entries of the chosen folder
     * @param listChildren lists the entries of a direct sub-folder of [root] by its name
     */
    fun analyze(root: List<DirEntry>, listChildren: (String) -> List<DirEntry>): ScanResult {
        val setupFiles = root
            .asSequence()
            .filter { !it.isDirectory }
            .mapNotNull { entry -> classify(entry.name)?.let { SetupFile(entry.name, it) } }
            .sortedBy { it.name.lowercase() }
            .toList()

        val baseDir = root.firstOrNull { it.isDirectory && it.name.equals(BASE_FOLDER, ignoreCase = true) }
        if (baseDir != null) {
            val pk4 = countPk4(listChildren(baseDir.name))
            return ScanResult(
                status = if (pk4 > 0) ScanStatus.Valid else ScanStatus.BaseFolderEmpty,
                baseFolder = baseDir.name,
                pk4Count = pk4,
                setupFiles = setupFiles,
            )
        }

        // The user may have picked q4base itself.
        val directPk4 = countPk4(root)
        if (directPk4 > 0) {
            return ScanResult(ScanStatus.Valid, baseFolder = null, pk4Count = directPk4, setupFiles = setupFiles)
        }

        return ScanResult(ScanStatus.NoQuake4Data, setupFiles = setupFiles)
    }

    internal fun classify(fileName: String): SetupKind? {
        val lower = fileName.lowercase()
        return when {
            lower in GAME_EXECUTABLE_NAMES -> SetupKind.GameExecutable
            lower in INSTALLER_NAMES -> SetupKind.Installer
            lower.endsWith(".msi") -> SetupKind.Installer
            lower.startsWith("quake4") && lower.endsWith(".run") -> SetupKind.Installer
            else -> null
        }
    }

    private fun countPk4(entries: List<DirEntry>): Int =
        entries.count { !it.isDirectory && it.name.endsWith(".pk4", ignoreCase = true) }
}
