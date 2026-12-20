package com.simgamelab.quake4.gamepad

import kotlin.math.hypot
import kotlin.math.min

/** A stick position. x: right is positive. y: up (forward) is positive. Both in -1..1. */
data class Axis(val x: Float, val y: Float) {
    companion object {
        val Zero = Axis(0f, 0f)
    }
}

/** Plain offset used for drawing the knob, in the same units as the input (screen pixels, y down). */
data class Vec(val x: Float, val y: Float)

/** Pure touch-to-axis maths, kept free of Android/Compose types so it can be unit-tested on the JVM. */
object JoystickMath {

    const val DEFAULT_DEADZONE = 0.12f

    /**
     * Converts a touch offset from the stick centre (screen pixels, y pointing down) into an [Axis].
     * Inside the dead zone the result is zero; beyond it the value is rescaled so it rises smoothly
     * from 0 at the dead-zone edge to 1 at [radius]. Beyond [radius] it is clamped to length 1.
     */
    fun normalize(dx: Float, dy: Float, radius: Float, deadzone: Float = DEFAULT_DEADZONE): Axis {
        if (radius <= 0f || dx.isNaN() || dy.isNaN()) return Axis.Zero
        val length = hypot(dx, dy)
        if (length == 0f) return Axis.Zero

        val raw = min(length / radius, 1f)
        if (raw < deadzone) return Axis.Zero

        val scaled = (raw - deadzone) / (1f - deadzone)
        return Axis(
            x = dx / length * scaled,
            y = -dy / length * scaled, // screen y points down; "up" is positive in Axis
        )
    }

    /** Limits a touch offset to the stick radius so the drawn knob stays inside the base circle. */
    fun clampToRadius(dx: Float, dy: Float, radius: Float): Vec {
        if (radius <= 0f || dx.isNaN() || dy.isNaN()) return Vec(0f, 0f)
        val length = hypot(dx, dy)
        if (length <= radius) return Vec(dx, dy)
        val factor = radius / length
        return Vec(dx * factor, dy * factor)
    }
}
