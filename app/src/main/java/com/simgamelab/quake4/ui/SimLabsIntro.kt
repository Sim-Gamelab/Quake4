package com.simgamelab.quake4.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Short "Sim Labs" title card shown when the game screen starts. Tap anywhere to skip.
 * Plain text and a line only; no logos or third-party artwork.
 */
@Composable
fun SimLabsIntro(onFinished: () -> Unit) {
    val finished by rememberUpdatedState(onFinished)
    val fade = remember { Animatable(0f) }
    val line = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        coroutineScope {
            launch { line.animateTo(1f, tween(durationMillis = 900, easing = FastOutSlowInEasing)) }
            fade.animateTo(1f, tween(durationMillis = 800))
        }
        delay(900)
        fade.animateTo(0f, tween(durationMillis = 500))
        finished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(QuakeColors.Black)
            .pointerInput(Unit) { detectTapGestures { finished() } },
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier.alpha(fade.value),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = "SIM LABS",
                color = QuakeColors.TextPrimary,
                fontSize = 44.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 10.sp,
            )
            Spacer(Modifier.height(14.dp))
            Box(
                Modifier
                    .width(160.dp * line.value)
                    .height(3.dp)
                    .background(QuakeColors.Cyan, RoundedCornerShape(2.dp)),
            )
            Spacer(Modifier.height(14.dp))
            Text(
                text = "QUAKE 4",
                color = QuakeColors.TextMuted,
                fontSize = 14.sp,
                letterSpacing = 6.sp,
            )
        }
    }
}
