package com.simgamelab.quake4.gamepad

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.background
import com.simgamelab.quake4.ui.QuakeColors

/**
 * Touch joystick. Each instance tracks its own finger, so two sticks (and buttons) work at the same
 * time. Reports an [Axis] while held and [Axis.Zero] on release.
 */
@Composable
fun Joystick(
    modifier: Modifier = Modifier,
    diameter: Dp = 140.dp,
    onAxisChange: (Axis) -> Unit,
) {
    val report by rememberUpdatedState(onAxisChange)
    var knob by remember { mutableStateOf(Offset.Zero) }
    var active by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .size(diameter)
            .drawBehind {
                val radius = size.minDimension / 2f
                drawCircle(
                    color = QuakeColors.Cyan.copy(alpha = if (active) 0.22f else 0.12f),
                    radius = radius,
                )
                drawCircle(
                    color = QuakeColors.Cyan.copy(alpha = 0.55f),
                    radius = radius - 1.5.dp.toPx(),
                    style = Stroke(width = 2.dp.toPx()),
                )
                drawCircle(
                    color = QuakeColors.Cyan.copy(alpha = if (active) 0.85f else 0.5f),
                    radius = radius * 0.34f,
                    center = center + knob,
                )
            }
            .pointerInput(Unit) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    val centre = Offset(size.width / 2f, size.height / 2f)
                    val radius = size.width / 2f

                    fun update(position: Offset) {
                        val dx = position.x - centre.x
                        val dy = position.y - centre.y
                        val clamped = JoystickMath.clampToRadius(dx, dy, radius)
                        knob = Offset(clamped.x, clamped.y)
                        report(JoystickMath.normalize(dx, dy, radius))
                    }

                    active = true
                    update(down.position)
                    down.consume()

                    while (true) {
                        val event = awaitPointerEvent()
                        val change = event.changes.firstOrNull { it.id == down.id } ?: break
                        if (!change.pressed) {
                            change.consume()
                            break
                        }
                        update(change.position)
                        change.consume()
                    }

                    active = false
                    knob = Offset.Zero
                    report(Axis.Zero)
                }
            },
    )
}

/** Round hold-to-press button. [onPressedChange] is called with true on touch and false on release/cancel. */
@Composable
fun PadButtonView(
    label: String,
    diameter: Dp,
    modifier: Modifier = Modifier,
    onPressedChange: (Boolean) -> Unit,
) {
    val report by rememberUpdatedState(onPressedChange)
    var pressed by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .size(diameter)
            .clip(CircleShape)
            .background(QuakeColors.Cyan.copy(alpha = if (pressed) 0.55f else 0.16f))
            .drawBehind {
                drawCircle(
                    color = QuakeColors.Cyan.copy(alpha = 0.65f),
                    radius = size.minDimension / 2f - 1.dp.toPx(),
                    style = Stroke(width = 2.dp.toPx()),
                )
            }
            .pointerInput(Unit) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    down.consume()
                    pressed = true
                    report(true)
                    waitForUpOrCancellation()
                    pressed = false
                    report(false)
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            color = QuakeColors.TextPrimary,
            fontSize = if (diameter >= 64.dp) 13.sp else 10.sp,
            fontWeight = FontWeight.SemiBold,
        )
    }
}
