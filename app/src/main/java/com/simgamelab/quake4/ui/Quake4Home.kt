package com.simgamelab.quake4.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.simgamelab.quake4.selection.SelectedZip

/** A short message shown under the status card. */
enum class Notice(val text: String, val isError: Boolean) {
    Cancelled("No file was chosen.", isError = false),
    PickerUnavailable("No file picker is available on this device.", isError = true),
    PickerFailed("Couldn't open the file picker. Please try again.", isError = true),
    ReadFailed("Couldn't read that file. Please choose another.", isError = true),
}

/**
 * Phase 1 home screen: identity, one button, and the selection status. Nothing else.
 * [errorMessage] carries a specific rejection reason (e.g. "not a ZIP"); [notice] covers the rest.
 */
@Composable
fun Quake4Home(
    selected: SelectedZip?,
    notice: Notice?,
    errorMessage: String?,
    onSelectClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(QuakeColors.Navy, QuakeColors.Black)))
            .safeDrawingPadding(),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 480.dp)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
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
            Spacer(Modifier.height(40.dp))

            Button(
                onClick = onSelectClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = QuakeColors.Cyan,
                    contentColor = QuakeColors.Navy,
                ),
            ) {
                Text(
                    text = if (selected == null) "Select Quake 4 ZIP" else "Select a different ZIP",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                )
            }

            Spacer(Modifier.height(24.dp))
            StatusCard(selected)

            val message = errorMessage ?: notice?.text
            if (message != null) {
                val isError = errorMessage != null || notice?.isError == true
                Spacer(Modifier.height(16.dp))
                Text(
                    text = message,
                    color = if (isError) QuakeColors.Error else QuakeColors.TextMuted,
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                )
            }
        }
    }
}

@Composable
private fun StatusCard(selected: SelectedZip?) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, QuakeColors.Cyan.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
            .padding(16.dp)
            .semantics { liveRegion = LiveRegionMode.Polite },
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        if (selected == null) {
            Text(text = "No ZIP selected", color = QuakeColors.TextMuted, fontSize = 15.sp)
        } else {
            Text(
                text = "ZIP selected",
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
            Text(
                text = "Game data isn't checked or imported yet.",
                color = QuakeColors.TextMuted,
                fontSize = 13.sp,
            )
        }
    }
}
