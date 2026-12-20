package com.simgamelab.quake4.gamepad

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import java.util.Locale

enum class PadButton(val label: String) {
    Fire("FIRE"),
    Jump("JUMP"),
    Crouch("CROUCH"),
    Reload("RELOAD"),
    Use("USE"),
    PrevWeapon("PREV"),
    NextWeapon("NEXT"),
}

/**
 * Current on-screen gamepad input. This is the interface a future engine layer will read from.
 * Today nothing consumes it except the debug readout on the game screen.
 */
class GamepadState {
    /** Left stick: movement. */
    var move by mutableStateOf(Axis.Zero)

    /** Right stick: look. */
    var look by mutableStateOf(Axis.Zero)

    private val pressed = mutableStateMapOf<PadButton, Boolean>()

    fun setPressed(button: PadButton, isPressed: Boolean) {
        pressed[button] = isPressed
    }

    fun isPressed(button: PadButton): Boolean = pressed[button] == true

    /** One-line description of the live input, shown on the game screen. */
    fun debugLine(): String {
        val buttons = PadButton.entries.filter { isPressed(it) }.joinToString(" ") { it.label }
        return String.format(
            Locale.US,
            "Move %+.2f %+.2f   Look %+.2f %+.2f   %s",
            move.x, move.y, look.x, look.y,
            buttons.ifEmpty { "-" },
        )
    }
}
