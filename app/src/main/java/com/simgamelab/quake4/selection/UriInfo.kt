package com.simgamelab.quake4.selection

import android.content.ContentResolver
import android.net.Uri
import android.provider.OpenableColumns
import android.util.Log

private const val TAG = "Quake4.UriInfo"

/** Display name reported by the document provider, or null if unavailable. Never throws. */
fun ContentResolver.queryDisplayName(uri: Uri): String? = try {
    query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
        if (cursor.moveToFirst()) {
            val index = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            if (index >= 0 && !cursor.isNull(index)) cursor.getString(index) else null
        } else {
            null
        }
    }
} catch (e: Exception) {
    // SecurityException, IllegalArgumentException, provider crashes, etc.
    Log.w(TAG, "Could not read display name", e)
    null
}

/** MIME type reported by the provider, or null if unavailable. Never throws. */
fun ContentResolver.queryMimeType(uri: Uri): String? = try {
    getType(uri)
} catch (e: Exception) {
    Log.w(TAG, "Could not read MIME type", e)
    null
}
