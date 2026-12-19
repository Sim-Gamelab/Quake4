package com.simgamelab.quake4

import android.content.ActivityNotFoundException
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import com.simgamelab.quake4.selection.SelectedZip
import com.simgamelab.quake4.selection.ZipCandidate
import com.simgamelab.quake4.selection.ZipCheck
import com.simgamelab.quake4.selection.queryDisplayName
import com.simgamelab.quake4.selection.queryMimeType
import com.simgamelab.quake4.ui.Notice
import com.simgamelab.quake4.ui.Quake4Home
import com.simgamelab.quake4.ui.Quake4Theme

private const val TAG = "Quake4.Main"

/** MIME types offered to the picker. octet-stream is included because some providers label ZIPs that way. */
private val PICKER_MIME_TYPES = arrayOf(
    "application/zip",
    "application/x-zip-compressed",
    "application/octet-stream",
)

private val SelectedZipSaver = listSaver<SelectedZip?, String>(
    save = { zip -> if (zip == null) emptyList() else listOf(zip.uri, zip.displayName) },
    restore = { list -> if (list.size == 2) SelectedZip(list[0], list[1]) else null },
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Quake4Theme {
                val resolver = LocalContext.current.contentResolver

                // Survives rotation and process death within the task. Persisting across app
                // restarts (and keeping URI access) is Phase 2 work.
                var selected by rememberSaveable(stateSaver = SelectedZipSaver) {
                    mutableStateOf<SelectedZip?>(null)
                }
                var notice by remember { mutableStateOf<Notice?>(null) }
                var errorMessage by remember { mutableStateOf<String?>(null) }

                val launcher = rememberLauncherForActivityResult(
                    ActivityResultContracts.OpenDocument(),
                ) { uri ->
                    notice = null
                    errorMessage = null

                    if (uri == null) {
                        // User backed out of the picker. Keep any earlier selection.
                        notice = Notice.Cancelled
                        return@rememberLauncherForActivityResult
                    }

                    val name = resolver.queryDisplayName(uri)
                    val mime = resolver.queryMimeType(uri)
                    when (val check = ZipCandidate.check(name, mime)) {
                        is ZipCheck.Accepted ->
                            selected = SelectedZip(uri.toString(), check.displayName)
                        is ZipCheck.Rejected ->
                            // Keep the previous valid selection (if any) untouched.
                            errorMessage = check.reason
                    }
                }

                Quake4Home(
                    selected = selected,
                    notice = notice,
                    errorMessage = errorMessage,
                    onSelectClick = {
                        notice = null
                        errorMessage = null
                        try {
                            launcher.launch(PICKER_MIME_TYPES)
                        } catch (e: ActivityNotFoundException) {
                            Log.e(TAG, "No document picker available", e)
                            notice = Notice.PickerUnavailable
                        } catch (e: RuntimeException) {
                            Log.e(TAG, "Failed to launch document picker", e)
                            notice = Notice.PickerFailed
                        }
                    },
                )
            }
        }
    }
}
