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
import com.simgamelab.quake4.selection.SelectedFolder
import com.simgamelab.quake4.selection.describeFolder
import com.simgamelab.quake4.ui.Notice
import com.simgamelab.quake4.ui.Quake4Home
import com.simgamelab.quake4.ui.Quake4Theme

private const val TAG = "Quake4.Main"

private val SelectedFolderSaver = listSaver<SelectedFolder?, String>(
    save = { folder -> if (folder == null) emptyList() else listOf(folder.uri, folder.displayName) },
    restore = { list -> if (list.size == 2) SelectedFolder(list[0], list[1]) else null },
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
                var selected by rememberSaveable(stateSaver = SelectedFolderSaver) {
                    mutableStateOf<SelectedFolder?>(null)
                }
                var notice by remember { mutableStateOf<Notice?>(null) }

                val launcher = rememberLauncherForActivityResult(
                    ActivityResultContracts.OpenDocumentTree(),
                ) { uri ->
                    notice = null

                    if (uri == null) {
                        // User backed out of the picker. Keep any earlier selection.
                        notice = Notice.Cancelled
                        return@rememberLauncherForActivityResult
                    }

                    val folder = resolver.describeFolder(uri)
                    if (folder == null) {
                        // Keep the previous valid selection (if any) untouched.
                        notice = Notice.NotAFolder
                    } else {
                        selected = folder
                    }
                }

                Quake4Home(
                    selected = selected,
                    notice = notice,
                    onSelectClick = {
                        notice = null
                        try {
                            launcher.launch(null)
                        } catch (e: ActivityNotFoundException) {
                            Log.e(TAG, "No folder picker available", e)
                            notice = Notice.PickerUnavailable
                        } catch (e: RuntimeException) {
                            Log.e(TAG, "Failed to launch folder picker", e)
                            notice = Notice.PickerFailed
                        }
                    },
                )
            }
        }
    }
}
