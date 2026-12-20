package com.simgamelab.quake4

import android.content.ActivityNotFoundException
import android.net.Uri
import android.os.Bundle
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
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
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Quake4Theme {
                val resolver = LocalContext.current.contentResolver

                // Survives rotation and process death within the task. Persisting across app
                // restarts (and keeping URI access) is later work.
                var selected by rememberSaveable(stateSaver = SelectedFolderSaver) {
                    mutableStateOf<SelectedFolder?>(null)
                }
                var screenName by rememberSaveable { mutableStateOf(Screen.Home.name) }
                val screen = Screen.valueOf(screenName)

                var notice by remember { mutableStateOf<Notice?>(null) }
                var scan by remember { mutableStateOf<ScanUi>(ScanUi.Idle) }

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
                        selected = folder
                    }
                }

                when (screen) {
                    Screen.Home -> Quake4Home(
                        selected = selected,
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
                    )

                    Screen.Intro -> SimLabsIntro(onFinished = { screenName = Screen.Game.name })

                    Screen.Game -> GameScreen(scan = scan, onExit = { screenName = Screen.Home.name })
                }
            }
        }
    }
}
