package com.simgamelab.quake4.selection

/** A folder the user picked. [uri] is kept as a string so this type has no Android dependency. */
data class SelectedFolder(val uri: String, val displayName: String)

/**
 * Turns provider-supplied names into text that is safe and readable to show.
 * Pure Kotlin so it can be unit-tested on the JVM.
 */
object FolderLabel {

    private const val MAX_DISPLAY_LENGTH = 120
    const val FALLBACK_NAME = "Selected folder"

    /**
     * Makes a provider-supplied name safe to show: drops control characters, trims, and caps the
     * length. Returns null if nothing usable remains.
     */
    fun sanitize(raw: String?): String? {
        val cleaned = raw
            ?.filterNot { it.isISOControl() }
            ?.trim()
            .orEmpty()
        if (cleaned.isEmpty()) return null
        if (cleaned.length <= MAX_DISPLAY_LENGTH) return cleaned
        return cleaned.take(MAX_DISPLAY_LENGTH - 1) + "…"
    }

    /**
     * Best-effort folder name from a document-tree ID such as "primary:Games/Quake4" -> "Quake4".
     * A bare volume root such as "primary:" has no folder name, so this returns null for it.
     */
    fun fromTreeDocumentId(documentId: String?): String? {
        if (documentId.isNullOrBlank()) return null
        val path = documentId.substringAfter(':', missingDelimiterValue = documentId)
        val last = path.trimEnd('/').substringAfterLast('/')
        return sanitize(last)
    }

    private val SD_CARD_VOLUME = Regex("[0-9A-Fa-f]{4}-[0-9A-Fa-f]{4}")

    /**
     * Best-effort filesystem path for a document-tree ID, so the user can type it into an engine app
     * that needs a real path. Only the common cases are recognised:
     *  - "primary:Games/Quake4"      -> /storage/emulated/0/Games/Quake4
     *  - "1A2B-3C4D:Games/Quake4"    -> /storage/1A2B-3C4D/Games/Quake4   (SD card / USB volume)
     *  - "raw:/storage/.../Quake4"   -> that absolute path
     * Anything else (cloud or Downloads-provider IDs, ".." segments) returns null. It is a guess:
     * the engine app should confirm the folder.
     */
    fun guessFilePath(treeDocumentId: String?): String? {
        if (treeDocumentId.isNullOrBlank()) return null
        if (treeDocumentId.any { it.isISOControl() }) return null

        if (treeDocumentId.startsWith("raw:")) {
            val raw = treeDocumentId.removePrefix("raw:").trimEnd('/')
            return raw.takeIf { it.startsWith("/") && !hasParentSegment(it) }
        }

        val colon = treeDocumentId.indexOf(':')
        if (colon <= 0) return null
        val volume = treeDocumentId.substring(0, colon)
        val relative = treeDocumentId.substring(colon + 1).trim('/')
        if (hasParentSegment(relative)) return null

        val root = when {
            volume == "primary" -> "/storage/emulated/0"
            SD_CARD_VOLUME.matches(volume) -> "/storage/$volume"
            else -> return null
        }
        return if (relative.isEmpty()) root else "$root/$relative"
    }

    /**
     * Path to give an engine app: the folder that CONTAINS q4base. If the user picked q4base itself,
     * that is the parent of the picked folder.
     */
    fun engineDataPath(treeDocumentId: String?, pickedBaseFolderDirectly: Boolean): String? {
        val path = guessFilePath(treeDocumentId) ?: return null
        if (!pickedBaseFolderDirectly) return path
        val parent = path.substringBeforeLast('/', missingDelimiterValue = "")
        return parent.ifEmpty { null }
    }

    private fun hasParentSegment(path: String): Boolean = path.split('/').any { it == ".." }

    /** Picks the best available label: provider display name, then the tree ID, then a fallback. */
    fun resolve(providerName: String?, treeDocumentId: String?): String =
        sanitize(providerName) ?: fromTreeDocumentId(treeDocumentId) ?: FALLBACK_NAME
}
