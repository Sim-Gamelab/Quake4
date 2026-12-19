package com.simgamelab.quake4.selection

/** A ZIP the user picked. [uri] is kept as a string so this type has no Android dependency. */
data class SelectedZip(val uri: String, val displayName: String)

/** Result of the Phase 1 sanity check on a picked file. */
sealed interface ZipCheck {
    data class Accepted(val displayName: String) : ZipCheck
    data class Rejected(val reason: String) : ZipCheck
}

/**
 * Phase 1 check: decides whether a picked document *looks like* a ZIP, using only its
 * display name and MIME type. It does NOT open the file or verify its contents - that is
 * Phase 2 (secure inspection and validation).
 */
object ZipCandidate {

    private const val MAX_DISPLAY_LENGTH = 120
    private const val FALLBACK_NAME = "Selected file"
    private val ZIP_MIME_TYPES = setOf("application/zip", "application/x-zip-compressed")

    fun check(displayName: String?, mimeType: String?): ZipCheck {
        val cleaned = sanitizeName(displayName)
        val hasZipExtension = cleaned?.endsWith(".zip", ignoreCase = true) == true
        val hasZipMime = mimeType?.lowercase() in ZIP_MIME_TYPES

        return when {
            hasZipExtension -> ZipCheck.Accepted(cleaned!!)
            // Some providers omit the name; trust a clear ZIP MIME type in that case only.
            cleaned == null && hasZipMime -> ZipCheck.Accepted(FALLBACK_NAME)
            else -> ZipCheck.Rejected("That file doesn't look like a ZIP. Please choose a .zip file.")
        }
    }

    /**
     * Makes a provider-supplied name safe to show: drops control characters, trims, and caps
     * the length (keeping the ".zip" ending visible). Returns null if nothing usable remains.
     */
    internal fun sanitizeName(raw: String?): String? {
        val cleaned = raw
            ?.filterNot { it.isISOControl() }
            ?.trim()
            .orEmpty()
        if (cleaned.isEmpty()) return null
        if (cleaned.length <= MAX_DISPLAY_LENGTH) return cleaned
        val tail = if (cleaned.endsWith(".zip", ignoreCase = true)) cleaned.takeLast(4) else ""
        return cleaned.take(MAX_DISPLAY_LENGTH - 1 - tail.length) + "…" + tail
    }
}
