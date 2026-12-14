package com.devmandir.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.devmandir.app.ui.AppState
import com.devmandir.app.ui.theme.Dm
import kotlinx.coroutines.delay

/** The prototype's toast: dark pill 96dp above the bottom, 1.8 s. Text is "toast" for tests. */
@Composable
fun ToastHost(app: AppState) {
    val msg = app.toastMsg ?: return
    val id = app.toastId
    LaunchedEffect(id) { delay(app.toastMs); app.clearToastPublic(id) }
    Box(Modifier.fillMaxSize().padding(bottom = 96.dp), contentAlignment = Alignment.BottomCenter) {
        Box(
            Modifier.widthIn(max = 340.dp).clip(RoundedCornerShape(12.dp)).background(Color(0xFF2B1A12))
                .padding(horizontal = 16.dp, vertical = 10.dp).testTag("toast"),
        ) {
            Tx(msg, Dm.t.s14, color = Color(0xFFFFF1D6), maxLines = 1)
        }
    }
}
