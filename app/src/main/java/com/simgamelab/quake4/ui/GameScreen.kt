package com.simgamelab.quake4.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.simgamelab.quake4.gamepad.GamepadState
import com.simgamelab.quake4.gamepad.Joystick
import com.simgamelab.quake4.gamepad.PadButton
import com.simgamelab.quake4.gamepad.PadButtonView
import com.simgamelab.quake4.selection.ScanStatus
import com.simgamelab.quake4.selection.ScanUi

/**
 * Landscape game screen with the on-screen gamepad.
 *
 * HONEST STATE: no game engine is connected yet, so nothing renders here and the pad does not
 * control a game. The pad is live and its values are shown, so the controls can be tried and tuned.
 */
@Composable
fun GameScreen(scan: ScanUi, onExit: () -> Unit) {
    val pad = remember { GamepadState() }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(QuakeColors.Navy, QuakeColors.Black)))
            .safeDrawingPadding(),
    ) {
        // Centre: status + live input readout.
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text("Quake 4", color = QuakeColors.TextPrimary, fontSize = 28.sp)
            Text(
                text = "Game engine not connected yet. Controls preview only.",
                color = QuakeColors.Cyan,
                fontSize = 14.sp,
                textAlign = TextAlign.Center,
            )
            Text(
                text = dataLine(scan),
                color = QuakeColors.TextMuted,
                fontSize = 13.sp,
                textAlign = TextAlign.Center,
            )
            Text(
                text = pad.debugLine(),
                color = QuakeColors.TextPrimary,
                fontSize = 12.sp,
                fontFamily = FontFamily.Monospace,
                textAlign = TextAlign.Center,
            )
        }

        // Top-left: leave the screen (not part of the gamepad).
        Button(
            onClick = onExit,
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(12.dp),
            shape = RoundedCornerShape(10.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = QuakeColors.Navy,
                contentColor = QuakeColors.Cyan,
            ),
        ) { Text("Exit", fontSize = 13.sp) }

        // Top-right: weapon switch.
        Row(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            PadButtonView(PadButton.PrevWeapon.label, 48.dp) { pad.setPressed(PadButton.PrevWeapon, it) }
            PadButtonView(PadButton.NextWeapon.label, 48.dp) { pad.setPressed(PadButton.NextWeapon, it) }
        }

        // Bottom-left: move stick.
        Joystick(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = 20.dp, bottom = 20.dp),
            diameter = 140.dp,
        ) { pad.move = it }

        // Bottom-right: look stick.
        Joystick(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 20.dp, bottom = 20.dp),
            diameter = 140.dp,
        ) { pad.look = it }

        // Bottom, left of the look stick: action buttons.
        Column(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 176.dp, bottom = 20.dp),
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.Bottom) {
                PadButtonView(PadButton.Reload.label, 52.dp) { pad.setPressed(PadButton.Reload, it) }
                PadButtonView(PadButton.Use.label, 52.dp) { pad.setPressed(PadButton.Use, it) }
                PadButtonView(PadButton.Jump.label, 60.dp) { pad.setPressed(PadButton.Jump, it) }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.Bottom) {
                PadButtonView(PadButton.Crouch.label, 60.dp) { pad.setPressed(PadButton.Crouch, it) }
                PadButtonView(PadButton.Fire.label, 76.dp) { pad.setPressed(PadButton.Fire, it) }
            }
        }
    }
}

private fun dataLine(scan: ScanUi): String = when (scan) {
    ScanUi.Idle -> "No folder selected."
    ScanUi.Scanning -> "Checking game files…"
    is ScanUi.Done -> when (scan.result.status) {
        ScanStatus.Valid -> "Quake 4 data found (${scan.result.pk4Count} .pk4 files)."
        ScanStatus.BaseFolderEmpty -> "q4base found but it has no .pk4 files."
        ScanStatus.NoQuake4Data -> "Quake 4 data not found in the chosen folder."
        ScanStatus.Unreadable -> "Couldn't read the chosen folder."
    }
}
