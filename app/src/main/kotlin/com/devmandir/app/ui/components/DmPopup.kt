package com.devmandir.app.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties

/** Set by the Android activity: a popup is its own window, so it needs the test-tag setting again. */
object PlatformMods { var popupRoot: Modifier = Modifier }

/** Popup whose content keeps test tags visible to UI tests. */
@Composable
fun DmPopup(
    alignment: Alignment = Alignment.TopStart, offset: IntOffset = IntOffset(0, 0), onDismissRequest: (() -> Unit)? = null,
    properties: PopupProperties = PopupProperties(), content: @Composable () -> Unit,
) {
    Popup(alignment = alignment, offset = offset, onDismissRequest = onDismissRequest, properties = properties) {
        Box(PlatformMods.popupRoot) { content() }
    }
}
