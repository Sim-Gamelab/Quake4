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

    /** Picks the best available label: provider display name, then the tree ID, then a fallback. */
    fun resolve(providerName: String?, treeDocumentId: String?): String =
        sanitize(providerName) ?: fromTreeDocumentId(treeDocumentId) ?: FALLBACK_NAME
}
