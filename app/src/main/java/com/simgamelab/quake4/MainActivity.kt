package com.simgamelab.quake4

import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.DocumentsContract
import android.util.Log
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.simgamelab.quake4.engine.EngineApp
import com.simgamelab.quake4.engine.EngineStatus
import com.simgamelab.quake4.engine.engineStatuses
import com.simgamelab.quake4.engine.openEngine
import com.simgamelab.quake4.engine.openWebPage
import com.simgamelab.quake4.selection.FolderLabel
import com.simgamelab.quake4.selection.ScanUi
import com.simgamelab.quake4.selection.SelectedFolder
import com.simgamelab.quake4.selection.describeFolder
import com.simgamelab.quake4.selection.scanQuake4
import com.simgamelab.quake4.ui.GameScreen
import com.simgamelab.quake4.ui.Notice
import com.simgamelab.quake4.ui.Quake4Home
import com.simgamelab.quake4.ui.Quake4Theme
import com.simgamelab.quake4.ui.SimLabsIntro
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private const val TAG = "Quake4.Main"

private enum class Screen { Home, Intro, Game }

private val SelectedFolderSaver = listSaver<SelectedFolder?, String>(
    save = { folder -> if (folder == null) emptyList() else listOf(folder.uri, folder.displayName) },
    restore = { list -> if (list.size == 2) SelectedFolder(list[0], list[1]) else null },
)

class MainActivity : ComponentActivity() {

    /** Bumped every time the app returns to the foreground, so installed engine apps are re-detected. */
    private var resumeTick by mutableIntStateOf(0)

    override fun onResume() {
        super.onResume()
        resumeTick++
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Quake4Theme {
                val resolver = LocalContext.current.contentResolver

                // Persist the selected folder and Android's read grant across app restarts.
                // The SAF URI, not a guessed filesystem path, is the durable source of truth.
                val folderPrefs = remember { getSharedPreferences("quake4_folder", Context.MODE_PRIVATE) }
                var selected by rememberSaveable(stateSaver = SelectedFolderSaver) {
                    val savedUri = folderPrefs.getString("tree_uri", null)
                    val restored = savedUri?.let { raw ->
                        runCatching { resolver.describeFolder(Uri.parse(raw)) }.getOrNull()
                    }
                    mutableStateOf(restored)
                }
                var screenName by rememberSaveable { mutableStateOf(Screen.Home.name) }
                val screen = Screen.valueOf(screenName)

                var notice by remember { mutableStateOf<Notice?>(null) }
                var scan by remember { mutableStateOf<ScanUi>(ScanUi.Idle) }
                var selectedZipName by rememberSaveable { mutableStateOf(folderPrefs.getString("zip_name", null)) }
                val zipPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
                    if (uri == null) {
                        notice = Notice.Cancelled
                    } else {
                        val persisted = runCatching {
                            contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
                        }.isSuccess
                        if (persisted) {
                            val name = runCatching {
                                contentResolver.query(uri, arrayOf(android.provider.OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
                                    if (cursor.moveToFirst()) cursor.getString(0) else null
                                }
                            }.getOrNull() ?: uri.lastPathSegment ?: "Quake4.zip"
                            folderPrefs.edit().putString("zip_uri", uri.toString()).putString("zip_name", name).apply()
                            selectedZipName = name
                            notice = Notice.ZipSelected
                        } else {
                            notice = Notice.ZipAccessNotPersisted
                        }
                    }
                }

                // Re-check the files whenever a different folder is chosen. Read-only, off the main thread.
                LaunchedEffect(selected?.uri) {
                    val uri = selected?.uri
                    if (uri == null) {
                        scan = ScanUi.Idle
                    } else {
                        scan = ScanUi.Scanning
                        val result = withContext(Dispatchers.IO) { resolver.scanQuake4(Uri.parse(uri)) }
                        scan = ScanUi.Done(result)
                    }
                }

                // Which engine apps are installed. Re-checked on every return to this app.
                var engines by remember { mutableStateOf<List<EngineStatus>>(emptyList()) }
                LaunchedEffect(resumeTick) { engines = engineStatuses() }

                // Folder to give an engine app: guessed from the picked folder, adjusted by what the scan found.
                val pickedBaseDirectly = (scan as? ScanUi.Done)?.result?.let {
                    it.status == com.simgamelab.quake4.selection.ScanStatus.Valid && it.baseFolder == null
                } == true
                val dataPath = selected?.let { folder ->
                    val treeId = try {
                        DocumentsContract.getTreeDocumentId(Uri.parse(folder.uri))
                    } catch (e: Exception) {
                        Log.w(TAG, "Could not read tree id", e)
                        null
                    }
                    FolderLabel.engineDataPath(treeId, pickedBaseDirectly)
                }

                // Full-screen and awake while on the game screen.
                val inGame = screen == Screen.Game
                DisposableEffect(inGame) {
                    val controller = WindowCompat.getInsetsController(window, window.decorView)
                    if (inGame) {
                        controller.systemBarsBehavior =
                            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
                        controller.hide(WindowInsetsCompat.Type.systemBars())
                        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                    } else {
                        controller.show(WindowInsetsCompat.Type.systemBars())
                        window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                    }
                    onDispose { }
                }

                BackHandler(enabled = screen != Screen.Home) { screenName = Screen.Home.name }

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
                        // A persisted SAF grant lets the app re-scan the user's own game folder
                        // after process death/reboot without requesting broad storage permission.
                        val granted = try {
                            contentResolver.takePersistableUriPermission(
                                uri,
                                Intent.FLAG_GRANT_READ_URI_PERMISSION,
                            )
                            true
                        } catch (e: SecurityException) {
                            Log.w(TAG, "Folder provider did not offer a persistable read grant", e)
                            false
                        }
                        selected = folder
                        if (granted) {
                            folderPrefs.edit()
                                .putString("tree_uri", uri.toString())
                                .putString("display_name", folder.displayName)
                                .apply()
                        } else {
                            folderPrefs.edit().clear().apply()
                            notice = Notice.FolderAccessNotPersisted
                        }
                    }
                }

                when (screen) {
                    Screen.Home -> Quake4Home(
                        selected = selected,
                        selectedZipName = selectedZipName,
                        onSelectZipClick = { zipPicker.launch(arrayOf("application/zip", "application/x-zip-compressed", "application/octet-stream")) },
                        scan = scan,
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
                        onStartClick = { screenName = Screen.Intro.name },
                        engines = engines,
                        dataPath = dataPath,
                        onOpenEngine = { app: EngineApp ->
                            if (!openEngine(app)) notice = Notice.EngineFailed
                        },
                        onGetEngine = { app: EngineApp ->
                            val url = app.installPageUrl
                            if (url == null || !openWebPage(url)) notice = Notice.EngineFailed
                        },
                        onCopyPath = { path ->
                            val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            clipboard.setPrimaryClip(ClipData.newPlainText("Quake 4 data folder", path))
                            notice = Notice.PathCopied
                        },
                    )

                    Screen.Intro -> SimLabsIntro(onFinished = { screenName = Screen.Game.name })

                    Screen.Game -> GameScreen(scan = scan, onExit = { screenName = Screen.Home.name })
                }
            }
        }
    }
}
