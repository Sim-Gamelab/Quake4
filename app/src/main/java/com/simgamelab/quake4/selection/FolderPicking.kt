package com.simgamelab.quake4.selection

import android.content.ContentResolver
import android.net.Uri
import android.provider.DocumentsContract
import android.util.Log

private const val TAG = "Quake4.FolderPicking"

/**
 * Builds a [SelectedFolder] from a URI returned by the folder picker, or null if the URI is not
 * a document-tree URI. Never throws: provider failures fall back to a generic name.
 */
fun ContentResolver.describeFolder(treeUri: Uri): SelectedFolder? {
    if (!DocumentsContract.isTreeUri(treeUri)) {
        Log.w(TAG, "Picker returned a non-tree URI")
        return null
    }

    val treeId = try {
        DocumentsContract.getTreeDocumentId(treeUri)
    } catch (e: Exception) {
        Log.w(TAG, "Could not read tree document id", e)
        null
    }

    val providerName = try {
        val documentUri = DocumentsContract.buildDocumentUriUsingTree(
            treeUri,
            DocumentsContract.getTreeDocumentId(treeUri),
        )
        query(
            documentUri,
            arrayOf(DocumentsContract.Document.COLUMN_DISPLAY_NAME),
            null,
            null,
            null,
        )?.use { cursor ->
            if (cursor.moveToFirst() && !cursor.isNull(0)) cursor.getString(0) else null
        }
    } catch (e: Exception) {
        // SecurityException, IllegalArgumentException, provider crashes, etc.
        Log.w(TAG, "Could not read folder display name", e)
        null
    }

    return SelectedFolder(
        uri = treeUri.toString(),
        displayName = FolderLabel.resolve(providerName, treeId),
    )
}
