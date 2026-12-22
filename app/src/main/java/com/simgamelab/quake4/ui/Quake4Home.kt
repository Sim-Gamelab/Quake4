package com.simgamelab.quake4.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.simgamelab.quake4.engine.EngineApp
import com.simgamelab.quake4.engine.EngineStatus
import com.simgamelab.quake4.selection.ScanResult
import com.simgamelab.quake4.selection.ScanStatus
import com.simgamelab.quake4.selection.ScanUi
import com.simgamelab.quake4.selection.SelectedFolder
import com.simgamelab.quake4.selection.SetupKind

/** A short message shown under the status cards. */
enum class Notice(val text: String, val isError: Boolean) {
    Cancelled("No folder was chosen.", isError = false),
    PickerUnavailable("No folder picker is available on this device.", isError = true),
    PickerFailed("Couldn't open the folder picker. Please try again.", isError = true),
    NotAFolder("That wasn't a usable folder. Please choose another.", isError = true),
    EngineFailed("Couldn't open that. Check that the app is installed.", isError = true),
    PathCopied("Path copied.", isError = false),
    FolderAccessNotPersisted("This folder provider cannot keep access after the app closes. Choose a folder from a provider that supports persistent access.", isError = true),
    ZipSelected("ZIP selected. Import and extraction are the next step; the engine is not connected yet.", isError = false),
    ZipAccessNotPersisted("Could not keep access to this ZIP after closing the app. Choose it again when needed.", isError = true),
}

/**
 * Home screen (landscape, two panes): identity and buttons on the left, folder status and the
 * file check on the right.
 */
@Composable
fun Quake4Home(
    selected: SelectedFolder?,
    selectedZipName: String?,
    onSelectZipClick: () -> Unit,
    scan: ScanUi,
    notice: Notice?,
    engines: List<EngineStatus>,
    dataPath: String?,
    onSelectClick: () -> Unit,
    onStartClick: () -> Unit,
    onOpenEngine: (EngineApp) -> Unit,
    onGetEngine: (EngineApp) -> Unit,
    onCopyPath: (String) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(QuakeColors.Navy, QuakeColors.Black)))
            .safeDrawingPadding()
            .padding(horizontal = 24.dp, vertical = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(24.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // Left pane: identity + actions.
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight(),
            contentAlignment = Alignment.Center,
        ) {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = "Quake 4",
                    color = QuakeColors.TextPrimary,
                    fontSize = 44.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(10.dp))
                Box(
                    Modifier
                        .width(48.dp)
                        .height(3.dp)
                        .background(QuakeColors.Cyan, RoundedCornerShape(2.dp)),
                )
                Spacer(Modifier.height(28.dp))

                Button(
                    onClick = onSelectClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = QuakeColors.Cyan,
                        contentColor = QuakeColors.Navy,
                    ),
                ) {
                    Text(
                        text = if (selected == null) "Select Folder" else "Select a different folder",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                }

                Spacer(Modifier.height(10.dp))
                OutlinedButton(
                    onClick = onSelectZipClick,
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = QuakeColors.Cyan),
                ) {
                    Text(if (selectedZipName == null) "Select Quake 4 ZIP" else "ZIP: $selectedZipName", maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                Spacer(Modifier.height(12.dp))
                OutlinedButton(
                    onClick = onStartClick,
                    enabled = selected != null && scan !is ScanUi.Scanning,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = QuakeColors.Cyan),
                ) {
                    Text(text = "Start (controls preview)", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                }
                Spacer(Modifier.height(8.dp))
                if (selectedZipName != null) {
                    Text(
                        text = "Selected ZIP is saved for the next import step. It is not extracted or passed to the engine yet.",
                        color = QuakeColors.Cyan,
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(Modifier.height(4.dp))
                }
                Text(
                    text = "The game engine isn't connected yet, so the game itself can't run.",
                    color = QuakeColors.TextMuted,
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center,
                )
            }
        }

        // Right pane: folder status, file check, messages.
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight(),
            contentAlignment = Alignment.Center,
        ) {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                StatusCard(selected)
                if (selected != null) ScanCard(scan)
                if (selected != null) {
                    EnginesCard(engines, dataPath, onOpenEngine, onGetEngine, onCopyPath)
                }
                if (notice != null) {
                    Text(
                        text = notice.text,
                        color = if (notice.isError) QuakeColors.Error else QuakeColors.TextMuted,
                        fontSize = 14.sp,
                        modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                    )
                }
            }
        }
    }
}

@Composable
private fun Card(content: @Composable () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, QuakeColors.Cyan.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
            .padding(16.dp)
            .semantics { liveRegion = LiveRegionMode.Polite },
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) { content() }
}

@Composable
private fun StatusCard(selected: SelectedFolder?) {
    Card {
        if (selected == null) {
            Text(text = "No folder selected", color = QuakeColors.TextMuted, fontSize = 15.sp)
        } else {
            Text(
                text = "Folder selected",
                color = QuakeColors.Cyan,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                text = selected.displayName,
                color = QuakeColors.TextPrimary,
                fontSize = 16.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun ScanCard(scan: ScanUi) {
    Card {
        Text(
            text = "File check",
            color = QuakeColors.Cyan,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
        )
        when (scan) {
            ScanUi.Idle, ScanUi.Scanning ->
                Text("Checking files…", color = QuakeColors.TextMuted, fontSize = 15.sp)
            is ScanUi.Done -> ScanDetails(scan.result)
        }
    }
}

@Composable
private fun EnginesCard(
    engines: List<EngineStatus>,
    dataPath: String?,
    onOpen: (EngineApp) -> Unit,
    onGet: (EngineApp) -> Unit,
    onCopyPath: (String) -> Unit,
) {
    Card {
        Text(
            text = "Play with an engine app",
            color = QuakeColors.Cyan,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
        )
        Text(
            text = "This app doesn't run the game itself. It opens another app that can. Quake 4 on this phone is untested.",
            color = QuakeColors.TextMuted,
            fontSize = 12.sp,
        )
        engines.forEach { status ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(status.app.label, color = QuakeColors.TextPrimary, fontSize = 15.sp)
                    Text(status.app.note, color = QuakeColors.TextMuted, fontSize = 12.sp)
                }
                if (status.installed) {
                    OutlinedButton(
                        onClick = { onOpen(status.app) },
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = QuakeColors.Cyan),
                    ) { Text(status.app.openLabel) }
                } else if (status.app.installPageUrl != null) {
                    OutlinedButton(
                        onClick = { onGet(status.app) },
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = QuakeColors.Cyan),
                    ) { Text("Get") }
                }
            }
        }
        if (dataPath != null) {
            Text(
                text = "Game data folder to give the engine app (a guess; confirm it there):",
                color = QuakeColors.TextMuted,
                fontSize = 12.sp,
            )
            Text(
                text = dataPath,
                color = QuakeColors.TextPrimary,
                fontSize = 13.sp,
                fontFamily = FontFamily.Monospace,
            )
            TextButton(onClick = { onCopyPath(dataPath) }) {
                Text("Copy path", color = QuakeColors.Cyan)
            }
        } else {
            Text(
                text = "Couldn't work out a file path for this folder. Pick the folder again inside the engine app.",
                color = QuakeColors.TextMuted,
                fontSize = 12.sp,
            )
        }
    }
}

@Composable
private fun ScanDetails(result: ScanResult) {
    val (headline, isError) = when (result.status) {
        ScanStatus.Valid -> {
            val where = result.baseFolder ?: "the chosen folder"
            "Quake 4 data found: ${result.pk4Count} .pk4 file(s) in $where" to false
        }
        ScanStatus.BaseFolderEmpty ->
            "${result.baseFolder} was found, but it contains no .pk4 files." to true
        ScanStatus.NoQuake4Data ->
            "No q4base folder found. Choose the folder that contains q4base." to true
        ScanStatus.Unreadable ->
            "Couldn't read that folder. Try choosing it again." to true
    }
    Text(
        text = headline,
        color = if (isError) QuakeColors.Error else QuakeColors.TextPrimary,
        fontSize = 15.sp,
    )

    if (result.status != ScanStatus.Unreadable) {
        if (result.setupFiles.isEmpty()) {
            Text(
                text = "No setup or installer file found next to the data.",
                color = QuakeColors.TextMuted,
                fontSize = 13.sp,
            )
        } else {
            result.setupFiles.forEach { file ->
                val kind = if (file.kind == SetupKind.Installer) "installer" else "game executable"
                Text(text = "${file.name} ($kind)", color = QuakeColors.TextPrimary, fontSize = 14.sp)
            }
            Text(
                text = "These are PC files. Android can't run them directly; the game needs an Android engine, which is the next step.",
                color = QuakeColors.TextMuted,
                fontSize = 12.sp,
            )
        }
    }
}
