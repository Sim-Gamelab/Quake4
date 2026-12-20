package com.simgamelab.quake4.selection

import android.content.ContentResolver
import android.net.Uri
import android.provider.DocumentsContract
import android.util.Log

private const val TAG = "Quake4.FolderScanner"

/** Safety cap so a huge or hostile folder cannot make the scan run forever. */
private const val MAX_ENTRIES_PER_DIRECTORY = 5000

private data class ChildInfo(val documentId: String, val entry: DirEntry)

/**
 * Lists the chosen folder (and its q4base sub-folder, if any) and analyses the names.
 * Read-only. Blocking: call from a background dispatcher. Never throws.
 */
fun ContentResolver.scanQuake4(treeUri: Uri): ScanResult = try {
    val rootChildren = listChildren(treeUri, DocumentsContract.getTreeDocumentId(treeUri))
    val idsByName = rootChildren.associate { it.entry.name to it.documentId }

    Quake4Analyzer.analyze(rootChildren.map { it.entry }) { directoryName ->
        val id = idsByName[directoryName]
        if (id == null) emptyList() else listChildren(treeUri, id).map { it.entry }
    }
} catch (e: Exception) {
    // SecurityException, IllegalArgumentException, provider crashes, etc.
    Log.w(TAG, "Folder scan failed", e)
    ScanResult(ScanStatus.Unreadable)
}

private fun ContentResolver.listChildren(treeUri: Uri, parentDocumentId: String): List<ChildInfo> {
    val childrenUri = DocumentsContract.buildChildDocumentsUriUsingTree(treeUri, parentDocumentId)
    val projection = arrayOf(
        DocumentsContract.Document.COLUMN_DOCUMENT_ID,
        DocumentsContract.Document.COLUMN_DISPLAY_NAME,
        DocumentsContract.Document.COLUMN_MIME_TYPE,
    )
    val result = ArrayList<ChildInfo>()
    query(childrenUri, projection, null, null, null)?.use { cursor ->
        while (cursor.moveToNext() && result.size < MAX_ENTRIES_PER_DIRECTORY) {
            if (cursor.isNull(0) || cursor.isNull(1)) continue
            val isDirectory = cursor.getString(2) == DocumentsContract.Document.MIME_TYPE_DIR
            result.add(ChildInfo(cursor.getString(0), DirEntry(cursor.getString(1), isDirectory)))
        }
    }
    return result
}
