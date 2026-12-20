package com.simgamelab.quake4.gamepad

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class JoystickMathTest {

    private val eps = 1e-4f

    @Test
    fun centreIsZero() {
        assertEquals(Axis.Zero, JoystickMath.normalize(0f, 0f, 100f))
    }

    @Test
    fun insideDeadzoneIsZero() {
        assertEquals(Axis.Zero, JoystickMath.normalize(5f, 5f, 100f)) // 7% of radius
    }

    @Test
    fun fullDeflectionRightIsOne() {
        val a = JoystickMath.normalize(100f, 0f, 100f)
        assertEquals(1f, a.x, eps)
        assertEquals(0f, a.y, eps)
    }

    @Test
    fun draggingUpOnScreenIsPositiveY() {
        // Screen y grows downward, so dy < 0 means the finger moved up.
        val a = JoystickMath.normalize(0f, -100f, 100f)
        assertEquals(0f, a.x, eps)
        assertEquals(1f, a.y, eps)
    }

    @Test
    fun draggingDownIsNegativeY() {
        assertEquals(-1f, JoystickMath.normalize(0f, 100f, 100f).y, eps)
    }

    @Test
    fun beyondRadiusIsClampedToLengthOne() {
        val a = JoystickMath.normalize(300f, 400f, 100f)
        assertEquals(1f, kotlin.math.hypot(a.x, a.y), eps)
        assertEquals(0.6f, a.x, eps)
        assertEquals(-0.8f, a.y, eps)
    }

    @Test
    fun valueRisesSmoothlyFromDeadzoneEdge() {
        val atEdge = JoystickMath.normalize(12f, 0f, 100f)
        val half = JoystickMath.normalize(56f, 0f, 100f)
        assertEquals(0f, atEdge.x, eps)
        assertEquals(0.5f, half.x, eps)
    }

    @Test
    fun invalidInputGivesZero() {
        assertEquals(Axis.Zero, JoystickMath.normalize(10f, 10f, 0f))
        assertEquals(Axis.Zero, JoystickMath.normalize(10f, 10f, -5f))
        assertEquals(Axis.Zero, JoystickMath.normalize(Float.NaN, 10f, 100f))
    }

    @Test
    fun clampKeepsInsideValuesAndShortensOutsideOnes() {
        assertEquals(Vec(30f, 40f), JoystickMath.clampToRadius(30f, 40f, 100f))
        val c = JoystickMath.clampToRadius(300f, 400f, 100f)
        assertEquals(60f, c.x, eps)
        assertEquals(80f, c.y, eps)
        assertTrue(kotlin.math.hypot(c.x, c.y) <= 100f + eps)
    }

    @Test
    fun clampHandlesInvalidInput() {
        assertEquals(Vec(0f, 0f), JoystickMath.clampToRadius(10f, 10f, 0f))
        assertEquals(Vec(0f, 0f), JoystickMath.clampToRadius(Float.NaN, 1f, 10f))
    }
}
